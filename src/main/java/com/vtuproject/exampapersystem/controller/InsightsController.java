package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.OverviewRow;
import com.vtuproject.exampapersystem.dto.SubjectAnalysis;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.service.AcademicService;
import com.vtuproject.exampapersystem.service.InsightsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/insights")
public class InsightsController {

    private final InsightsService insightsService;
    private final AcademicService academicService;

    public InsightsController(InsightsService insightsService, AcademicService academicService) {
        this.insightsService = insightsService;
        this.academicService = academicService;
    }

    @GetMapping
    public String show(@RequestParam(required = false) Long schemeId,
                       @RequestParam(required = false) Long branchId,
                       @RequestParam(required = false) Long semesterId,
                       @RequestParam(required = false) Long subjectId,
                       Model model) {

        model.addAttribute("schemes", academicService.getSchemes());
        model.addAttribute("branches", academicService.getBranches());
        model.addAttribute("semesters", academicService.getSemesters());
        model.addAttribute("selSchemeId", schemeId);
        model.addAttribute("selBranchId", branchId);
        model.addAttribute("selSemesterId", semesterId);
        model.addAttribute("selSubjectId", subjectId);

        List<Subject> subjects = insightsService.subjectsFor(schemeId, branchId, semesterId);
        model.addAttribute("subjects", subjects);

        if (subjectId != null) {
            Optional<SubjectAnalysis> analysisOpt = insightsService.analyseSubject(subjectId);
            if (analysisOpt.isPresent()) {
                SubjectAnalysis analysis = analysisOpt.get();
                model.addAttribute("analysis", analysis);
                model.addAttribute("topicChart", insightsService.topicChart(analysis));
                model.addAttribute("questionChart", insightsService.repeatedChart(analysis));
                return "insights/view";
            }
            model.addAttribute("error", "Subject not found");
        }

        List<OverviewRow> rows = insightsService.overview(subjects);
        model.addAttribute("rows", rows);
        model.addAttribute("subjectChart", insightsService.subjectChart(rows));
        model.addAttribute("semesterChart", insightsService.semesterChart(rows));
        return "insights/view";
    }
}