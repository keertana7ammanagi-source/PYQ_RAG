package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.dto.SearchOutcome;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.UserRepository;
import com.vtuproject.exampapersystem.service.AcademicService;
import com.vtuproject.exampapersystem.service.EmbeddingServiceException;
import com.vtuproject.exampapersystem.service.SemanticSearchService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/study-search")
public class SemanticSearchController {

    private final SemanticSearchService searchService;
    private final AcademicService academicService;
    private final UserRepository userRepository;

    public SemanticSearchController(SemanticSearchService searchService,
                                    AcademicService academicService,
                                    UserRepository userRepository) {
        this.searchService = searchService;
        this.academicService = academicService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String show(@RequestParam(required = false) Long schemeId,
                       @RequestParam(required = false) Long branchId,
                       @RequestParam(required = false) Long semesterId,
                       @RequestParam(required = false) Long subjectId,
                       @RequestParam(required = false) Integer moduleNumber,
                       @RequestParam(required = false) String q,
                       Authentication authentication,
                       Model model) {

        User user = userRepository.findByEmail(authentication.getName()).orElseThrow();

        model.addAttribute("schemes", academicService.getSchemes());
        model.addAttribute("branches", academicService.getBranches());
        model.addAttribute("semesters", academicService.getSemesters());
        model.addAttribute("subjects", searchService.searchableSubjects());
        model.addAttribute("selSchemeId", schemeId);
        model.addAttribute("selBranchId", branchId);
        model.addAttribute("selSemesterId", semesterId);
        model.addAttribute("selSubjectId", subjectId);
        model.addAttribute("selModule", moduleNumber);
        model.addAttribute("query", q);

        // A search is run only when a question was typed
        if (q != null && !q.isBlank()) {
            if (subjectId == null) {
                model.addAttribute("error", "Please choose a subject.");
            } else {
                try {
                    SearchOutcome outcome = searchService.search(user, subjectId, moduleNumber, q);
                    model.addAttribute("outcome", outcome);
                } catch (EmbeddingServiceException e) {
                    model.addAttribute("error",
                            "Search is not available right now because the embedding service is not running. "
                            + "Please tell the admin.");
                } catch (IllegalArgumentException e) {
                    model.addAttribute("error", e.getMessage());
                }
            }
        }

        // Loaded after the search, so the new search is included
        model.addAttribute("recent", searchService.recentSearches(user.getId()));
        return "semantic/search";
    }
}