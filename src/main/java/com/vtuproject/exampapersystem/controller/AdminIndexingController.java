package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.model.ProcessingStatus;
import com.vtuproject.exampapersystem.model.StudyMaterial;
import com.vtuproject.exampapersystem.service.EmbeddingClient;
import com.vtuproject.exampapersystem.service.EmbeddingServiceException;
import com.vtuproject.exampapersystem.service.MaterialProcessingService;
import com.vtuproject.exampapersystem.service.StudyMaterialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/indexing")
public class AdminIndexingController {

    private final StudyMaterialService materialService;
    private final MaterialProcessingService processingService;
    private final EmbeddingClient embeddingClient;

    public AdminIndexingController(StudyMaterialService materialService,
                                   MaterialProcessingService processingService,
                                   EmbeddingClient embeddingClient) {
        this.materialService = materialService;
        this.processingService = processingService;
        this.embeddingClient = embeddingClient;
    }

    @GetMapping
    public String list(Model model) {
        EmbeddingClient.Health health = embeddingClient.health();
        model.addAttribute("materials", materialService.findAll());
        model.addAttribute("counts", processingService.chunkCounts());
        model.addAttribute("health", health);
        model.addAttribute("chunkWords", processingService.getChunkWords());
        model.addAttribute("overlapWords", processingService.getOverlapWords());
        // The model reads about 0.75 words per word piece, so a longer chunk would be cut short
        model.addAttribute("chunkTooLong",
                health.isUp() && processingService.getChunkWords() > health.getMaxSeqLength() * 0.75);
        return "admin/indexing";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<StudyMaterial> materialOpt = materialService.findById(id);
        if (materialOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Study material not found");
            return "redirect:/admin/indexing";
        }
        model.addAttribute("material", materialOpt.get());
        model.addAttribute("chunks", processingService.chunksOf(id));
        return "admin/indexing-detail";
    }

    @PostMapping("/{id}/process")
    public String process(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ProcessingStatus status = processingService.process(id);
            redirectAttributes.addFlashAttribute("success", "Processing finished with status: " + status);
        } catch (EmbeddingServiceException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/indexing";
    }

    @PostMapping("/process-all")
    public String processAll(RedirectAttributes redirectAttributes) {
        int done = 0;
        int needAttention = 0;
        for (StudyMaterial material : materialService.findAll()) {
            if (material.getProcessingStatus() != ProcessingStatus.NOT_STARTED) {
                continue;
            }
            try {
                ProcessingStatus status = processingService.process(material.getId());
                if (status == ProcessingStatus.DONE) {
                    done++;
                } else {
                    needAttention++;
                }
            } catch (EmbeddingServiceException e) {
                redirectAttributes.addFlashAttribute("error",
                        e.getMessage() + " (" + done + " material(s) were processed before it stopped.)");
                return "redirect:/admin/indexing";
            }
        }
        redirectAttributes.addFlashAttribute("success",
                done + " material(s) processed, " + needAttention + " need attention.");
        return "redirect:/admin/indexing";
    }
}