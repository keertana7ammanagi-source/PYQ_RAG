package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.model.ApprovalStatus;
import com.vtuproject.exampapersystem.model.ExtractionStatus;
import com.vtuproject.exampapersystem.model.QuestionPaper;
import com.vtuproject.exampapersystem.service.PaperService;
import com.vtuproject.exampapersystem.service.QuestionExtractionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Optional;

@Controller
@RequestMapping("/admin/analysis")
public class AdminAnalysisController {

    private final PaperService paperService;
    private final QuestionExtractionService extractionService;

    public AdminAnalysisController(PaperService paperService,
                                   QuestionExtractionService extractionService) {
        this.paperService = paperService;
        this.extractionService = extractionService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("papers", paperService.findByStatus(ApprovalStatus.APPROVED));
        model.addAttribute("counts", extractionService.questionCounts());
        return "admin/analysis";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<QuestionPaper> paperOpt = paperService.findVisibleTo(id, true);
        if (paperOpt.isEmpty() || paperOpt.get().getApprovalStatus() != ApprovalStatus.APPROVED) {
            redirectAttributes.addFlashAttribute("error", "Approved paper not found");
            return "redirect:/admin/analysis";
        }
        model.addAttribute("paper", paperOpt.get());
        model.addAttribute("questions", extractionService.questionsOf(id));
        return "admin/analysis-detail";
    }

    @PostMapping("/{id}/extract")
    public String extract(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ExtractionStatus status = extractionService.extract(id);
            redirectAttributes.addFlashAttribute("success", "Extraction finished with status: " + status);
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/analysis";
    }

    @PostMapping("/extract-all")
    public String extractAll(RedirectAttributes redirectAttributes) {
        int done = 0;
        int needAttention = 0;
        for (QuestionPaper paper : paperService.findByStatus(ApprovalStatus.APPROVED)) {
            if (paper.getExtractionStatus() == ExtractionStatus.NOT_STARTED) {
                ExtractionStatus status = extractionService.extract(paper.getId());
                if (status == ExtractionStatus.DONE) {
                    done++;
                } else {
                    needAttention++;
                }
            }
        }
        redirectAttributes.addFlashAttribute("success",
                done + " paper(s) extracted, " + needAttention + " need attention.");
        return "redirect:/admin/analysis";
    }

    @GetMapping("/{id}/raw")
    public ResponseEntity<String> raw(@PathVariable Long id) {
        try {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
                    .body(extractionService.rawText(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Could not read the PDF");
        }
    }
}