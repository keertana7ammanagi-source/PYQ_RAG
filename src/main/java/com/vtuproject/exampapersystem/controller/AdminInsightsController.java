package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.SubjectAnalysis;
import com.vtuproject.exampapersystem.service.QuestionAnalysisService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
@RequestMapping("/admin/insights")
public class AdminInsightsController {

    private static final double DEFAULT_THRESHOLD = 0.60;

    private final QuestionAnalysisService analysisService;

    public AdminInsightsController(QuestionAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping
    public String show(@RequestParam(required = false) Long subjectId,
                       @RequestParam(required = false) Double threshold,
                       Model model) {

        double safeThreshold = (threshold == null || threshold.isNaN())
                ? DEFAULT_THRESHOLD
                : Math.max(0.30, Math.min(0.95, threshold));

        model.addAttribute("subjects", analysisService.subjectsWithApprovedPapers());
        model.addAttribute("selSubjectId", subjectId);
        model.addAttribute("threshold", safeThreshold);

        if (subjectId != null) {
            Optional<SubjectAnalysis> analysis = analysisService.analyse(subjectId, safeThreshold);
            if (analysis.isPresent()) {
                model.addAttribute("analysis", analysis.get());
            } else {
                model.addAttribute("error", "Subject not found");
            }
        }
        return "admin/insights";
    }
}