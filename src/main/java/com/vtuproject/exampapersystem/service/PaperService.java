package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.PaperUploadForm;
import com.vtuproject.exampapersystem.model.ApprovalStatus;
import com.vtuproject.exampapersystem.model.QuestionPaper;
import com.vtuproject.exampapersystem.model.Role;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.QuestionPaperRepository;
import com.vtuproject.exampapersystem.util.FileHasher;
import com.vtuproject.exampapersystem.util.SubjectCodeValidator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PaperService {

    public static final List<String> SESSIONS = List.of("Jun/Jul", "Dec/Jan", "Makeup");
    private static final long MAX_SIZE_BYTES = 20L * 1024 * 1024;   // 20 MB

    private final QuestionPaperRepository paperRepository;
    private final AcademicService academicService;
    private final FileStorageService fileStorageService;

    public PaperService(QuestionPaperRepository paperRepository,
                        AcademicService academicService,
                        FileStorageService fileStorageService) {
        this.paperRepository = paperRepository;
        this.academicService = academicService;
        this.fileStorageService = fileStorageService;
    }

    /** Returns a map of field name -> error message. Empty map means everything is valid. */
    public Map<String, String> validate(PaperUploadForm form) {
        Map<String, String> errors = new LinkedHashMap<>();

        // 1. The file
        String fileError = checkPdf(form.getFile());
        if (fileError != null) {
            errors.put("file", fileError);
        } else if (isDuplicateFile(form.getFile())) {
            errors.put("file", "This exact file has already been uploaded");
        }

        // 2. Exam year
        Integer year = form.getExamYear();
        int currentYear = Year.now().getValue();
        if (year != null && (year < 2010 || year > currentYear)) {
            errors.put("examYear", "Enter a year between 2010 and " + currentYear);
        }

        // 3. Exam session (a dropdown can be tampered with, so check on the server)
        if (form.getExamSession() != null && !form.getExamSession().isBlank()
                && !SESSIONS.contains(form.getExamSession())) {
            errors.put("examSession", "Select a valid exam session");
        }

        // 4. Subject code, in two stages
        String code = form.getSubjectCode() == null ? "" : form.getSubjectCode().trim().toUpperCase();
        if (!code.isEmpty()) {
            if (!SubjectCodeValidator.isValidFormat(code)) {
                // Stage 1: regex
                errors.put("subjectCode", "Invalid subject code format (examples: 21CS51, BCS401)");
            } else if (form.getSchemeId() != null && form.getBranchId() != null && form.getSemesterId() != null
                    && !academicService.subjectExists(code, form.getSchemeId(), form.getBranchId(), form.getSemesterId())) {
                // Stage 2: MySQL
                errors.put("subjectCode", "Subject " + code
                        + " does not exist for the selected scheme, branch and semester");
            }
        }
        return errors;
    }

    /** Saves the PDF on disk and the details in MySQL. Call only after validate() found no errors. */
    public QuestionPaper save(PaperUploadForm form, User uploader) throws IOException {
        String code = form.getSubjectCode().trim().toUpperCase();
        Subject subject = academicService
                .findSubject(code, form.getSchemeId(), form.getBranchId(), form.getSemesterId())
                .orElseThrow(() -> new IllegalStateException("Subject not found"));

        String hash;
        try (InputStream in = form.getFile().getInputStream()) {
            hash = FileHasher.sha256(in);
        }

        FileStorageService.StoredFile stored = fileStorageService.storeQuestionPaper(form.getFile());
        try {
            QuestionPaper paper = new QuestionPaper();
            paper.setOriginalFilename(safeDisplayName(form.getFile().getOriginalFilename()));
            paper.setStoredFilename(stored.storedFilename());
            paper.setFilePath(stored.filePath());
            paper.setFileSize(form.getFile().getSize());
            paper.setFileHash(hash);
            paper.setSubject(subject);
            paper.setExamYear(form.getExamYear());
            paper.setExamSession(form.getExamSession());
            paper.setUploadedBy(uploader);
            paper.setUploadedAt(LocalDateTime.now());
            paper.setApprovalStatus(uploader.getRole() == Role.ADMIN
                    ? ApprovalStatus.APPROVED : ApprovalStatus.PENDING);
            return paperRepository.save(paper);
        } catch (RuntimeException e) {
            // Database failed: remove the file so no orphan PDF is left behind
            fileStorageService.deleteQuietly(stored.filePath());
            throw e;
        }
    }

    public List<QuestionPaper> findUploadsOf(Long userId) {
        return paperRepository.findByUploadedByIdOrderByUploadedAtDesc(userId);
    }

    public List<QuestionPaper> searchApproved(Long schemeId, Long branchId, Long semesterId,
                                              String subjectCode, Integer examYear) {
        String code = (subjectCode == null || subjectCode.isBlank())
                ? null : subjectCode.trim().toUpperCase();
        return paperRepository.search(ApprovalStatus.APPROVED, schemeId, branchId, semesterId, code, examYear);
    }

    public List<QuestionPaper> findByStatus(ApprovalStatus status) {
        return paperRepository.findByApprovalStatusOrderByUploadedAtDesc(status);
    }

    /** Returns false if no paper has this id. */
    public boolean changeStatus(Long id, ApprovalStatus newStatus) {
        Optional<QuestionPaper> paperOpt = paperRepository.findById(id);
        if (paperOpt.isEmpty()) {
            return false;
        }
        QuestionPaper paper = paperOpt.get();
        paper.setApprovalStatus(newStatus);
        paperRepository.save(paper);
        return true;
    }

    /** The access rule: everyone sees APPROVED papers; only admins see the rest. */
    public Optional<QuestionPaper> findVisibleTo(Long id, boolean isAdmin) {
        return paperRepository.findById(id)
                .filter(p -> isAdmin || p.getApprovalStatus() == ApprovalStatus.APPROVED);
    }

    private boolean isDuplicateFile(MultipartFile file) {
        try (InputStream in = file.getInputStream()) {
            return paperRepository.existsByFileHash(FileHasher.sha256(in));
        } catch (IOException e) {
            return false;   // checkPdf already reports unreadable files
        }
    }

    private String checkPdf(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return "Please choose a PDF file";
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            return "File is too large (maximum 20 MB)";
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".pdf")) {
            return "Only .pdf files are allowed";
        }
        // Content check: every real PDF starts with the five characters %PDF-
        try (InputStream in = file.getInputStream()) {
            byte[] header = in.readNBytes(5);
            String text = new String(header, StandardCharsets.US_ASCII);
            if (!text.equals("%PDF-")) {
                return "This file is not a valid PDF";
            }
        } catch (IOException e) {
            return "Could not read the uploaded file";
        }
        return null;
    }

    private String safeDisplayName(String name) {
        if (name == null || name.isBlank()) {
            return "paper.pdf";
        }
        String cleaned = name.replace("\\", "/");
        cleaned = cleaned.substring(cleaned.lastIndexOf('/') + 1);
        return cleaned.length() > 255 ? cleaned.substring(cleaned.length() - 255) : cleaned;
    }
}