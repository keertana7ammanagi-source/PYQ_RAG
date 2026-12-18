package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.MaterialUploadForm;
import com.vtuproject.exampapersystem.model.MaterialType;
import com.vtuproject.exampapersystem.model.StudyMaterial;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.StudyMaterialRepository;
import com.vtuproject.exampapersystem.util.PdfUploadValidator;
import com.vtuproject.exampapersystem.util.SubjectCodeValidator;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class StudyMaterialService {

    private final StudyMaterialRepository materialRepository;
    private final AcademicService academicService;
    private final FileStorageService fileStorageService;

    public StudyMaterialService(StudyMaterialRepository materialRepository,
                                AcademicService academicService,
                                FileStorageService fileStorageService) {
        this.materialRepository = materialRepository;
        this.academicService = academicService;
        this.fileStorageService = fileStorageService;
    }

    /** Returns a map of field name -> error message. Empty map means everything is valid. */
    public Map<String, String> validate(MaterialUploadForm form) {
        Map<String, String> errors = new LinkedHashMap<>();

        // 1. The file
        PdfUploadValidator.Result check = PdfUploadValidator.inspect(form.getFile());
        if (!check.isValid()) {
            errors.put("file", check.error());
        } else if (materialRepository.existsByFileHash(check.hash())) {
            errors.put("file", "This exact file has already been uploaded");
        }

        // 2. Module rules (a dropdown can be tampered with, so check on the server)
        Integer module = form.getModuleNumber();
        if (module != null && (module < 1 || module > 5)) {
            errors.put("moduleNumber", "Module must be between 1 and 5");
        } else if (form.getMaterialType() == MaterialType.MODULE_NOTES && module == null) {
            errors.put("moduleNumber", "Choose the module for module notes");
        }

        // 3. Permission to share
        if (!form.isPermissionConfirmed()) {
            errors.put("permissionConfirmed", "Please confirm you are allowed to share this material");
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
    public StudyMaterial save(MaterialUploadForm form, User uploader) throws IOException {
        String code = form.getSubjectCode().trim().toUpperCase();
        Subject subject = academicService
                .findSubject(code, form.getSchemeId(), form.getBranchId(), form.getSemesterId())
                .orElseThrow(() -> new IllegalStateException("Subject not found"));

        PdfUploadValidator.Result check = PdfUploadValidator.inspect(form.getFile());
        if (!check.isValid()) {
            throw new IllegalStateException(check.error());
        }

        FileStorageService.StoredFile stored = fileStorageService.storeStudyMaterial(form.getFile());
        try {
            StudyMaterial material = new StudyMaterial();
            material.setTitle(form.getTitle().trim());
            material.setMaterialType(form.getMaterialType());
            material.setModuleNumber(form.getModuleNumber());
            material.setSubject(subject);
            material.setOriginalFilename(safeDisplayName(form.getFile().getOriginalFilename()));
            material.setStoredFilename(stored.storedFilename());
            material.setFilePath(stored.filePath());
            material.setFileSize(form.getFile().getSize());
            material.setPageCount(check.pageCount());
            material.setFileHash(check.hash());
            material.setUploadedBy(uploader);
            material.setUploadedAt(LocalDateTime.now());
            return materialRepository.save(material);
        } catch (RuntimeException e) {
            // Database failed: remove the file so no orphan PDF is left behind
            fileStorageService.deleteQuietly(stored.filePath());
            throw e;
        }
    }

    public List<StudyMaterial> findAll() {
        return materialRepository.findAllByOrderByUploadedAtDesc();
    }

    public List<StudyMaterial> search(Long schemeId, Long branchId, Long semesterId,
                                      String subjectCode, Integer moduleNumber) {
        String code = (subjectCode == null || subjectCode.isBlank())
                ? null : subjectCode.trim().toUpperCase();
        return materialRepository.search(schemeId, branchId, semesterId, code, moduleNumber);
    }

    public Optional<StudyMaterial> findById(Long id) {
        return materialRepository.findById(id);
    }

    /** Returns false if no material has this id. */
    public boolean delete(Long id) {
        Optional<StudyMaterial> materialOpt = materialRepository.findById(id);
        if (materialOpt.isEmpty()) {
            return false;
        }
        StudyMaterial material = materialOpt.get();
        materialRepository.delete(material);
        fileStorageService.deleteStudyMaterialQuietly(material.getStoredFilename());
        return true;
    }

    private String safeDisplayName(String name) {
        if (name == null || name.isBlank()) {
            return "material.pdf";
        }
        String cleaned = name.replace("\\", "/");
        cleaned = cleaned.substring(cleaned.lastIndexOf('/') + 1);
        return cleaned.length() > 255 ? cleaned.substring(cleaned.length() - 255) : cleaned;
    }
}