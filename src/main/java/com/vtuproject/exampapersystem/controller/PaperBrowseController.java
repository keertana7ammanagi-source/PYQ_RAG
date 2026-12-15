package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.model.QuestionPaper;
import com.vtuproject.exampapersystem.service.AcademicService;
import com.vtuproject.exampapersystem.service.FileStorageService;
import com.vtuproject.exampapersystem.service.PaperService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Controller
@RequestMapping("/papers")
public class PaperBrowseController {

    private final PaperService paperService;
    private final AcademicService academicService;
    private final FileStorageService fileStorageService;

    public PaperBrowseController(PaperService paperService,
                                 AcademicService academicService,
                                 FileStorageService fileStorageService) {
        this.paperService = paperService;
        this.academicService = academicService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/search")
    public String search(@RequestParam(required = false) Long schemeId,
                         @RequestParam(required = false) Long branchId,
                         @RequestParam(required = false) Long semesterId,
                         @RequestParam(required = false) String subjectCode,
                         @RequestParam(required = false) Integer examYear,
                         Model model) {

        model.addAttribute("schemes", academicService.getSchemes());
        model.addAttribute("branches", academicService.getBranches());
        model.addAttribute("semesters", academicService.getSemesters());
        model.addAttribute("papers",
                paperService.searchApproved(schemeId, branchId, semesterId, subjectCode, examYear));

        model.addAttribute("selSchemeId", schemeId);
        model.addAttribute("selBranchId", branchId);
        model.addAttribute("selSemesterId", semesterId);
        model.addAttribute("selSubjectCode", subjectCode);
        model.addAttribute("selExamYear", examYear);
        return "papers/search";
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> file(@PathVariable Long id,
                                         @RequestParam(defaultValue = "false") boolean download,
                                         Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Optional<QuestionPaper> paperOpt = paperService.findVisibleTo(id, isAdmin);
        if (paperOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        QuestionPaper paper = paperOpt.get();

        try {
            Resource resource = fileStorageService.loadQuestionPaper(paper.getStoredFilename());

            // inline = open in the browser, attachment = save to disk
            ContentDisposition disposition = (download
                    ? ContentDisposition.attachment()
                    : ContentDisposition.inline())
                    .filename(paper.getOriginalFilename(), StandardCharsets.UTF_8)
                    .build();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }
}