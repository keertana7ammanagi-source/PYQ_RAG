package com.vtuproject.exampapersystem.controller;

import com.vtuproject.exampapersystem.model.StudyMaterial;
import com.vtuproject.exampapersystem.service.AcademicService;
import com.vtuproject.exampapersystem.service.FileStorageService;
import com.vtuproject.exampapersystem.service.StudyMaterialService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/materials")
public class MaterialBrowseController {

    private final StudyMaterialService materialService;
    private final AcademicService academicService;
    private final FileStorageService fileStorageService;

    public MaterialBrowseController(StudyMaterialService materialService,
                                    AcademicService academicService,
                                    FileStorageService fileStorageService) {
        this.materialService = materialService;
        this.academicService = academicService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long schemeId,
                       @RequestParam(required = false) Long branchId,
                       @RequestParam(required = false) Long semesterId,
                       @RequestParam(required = false) String subjectCode,
                       @RequestParam(required = false) Integer moduleNumber,
                       Model model) {

        model.addAttribute("schemes", academicService.getSchemes());
        model.addAttribute("branches", academicService.getBranches());
        model.addAttribute("semesters", academicService.getSemesters());
        model.addAttribute("materials",
                materialService.search(schemeId, branchId, semesterId, subjectCode, moduleNumber));

        model.addAttribute("selSchemeId", schemeId);
        model.addAttribute("selBranchId", branchId);
        model.addAttribute("selSemesterId", semesterId);
        model.addAttribute("selSubjectCode", subjectCode);
        model.addAttribute("selModule", moduleNumber);
        return "materials/list";
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<Resource> file(@PathVariable Long id,
                                         @RequestParam(defaultValue = "false") boolean download) {

        Optional<StudyMaterial> materialOpt = materialService.findById(id);
        if (materialOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        StudyMaterial material = materialOpt.get();

        try {
            Resource resource = fileStorageService.loadStudyMaterial(material.getStoredFilename());

            // inline = open in the browser, attachment = save to disk
            ContentDisposition disposition = (download
                    ? ContentDisposition.attachment()
                    : ContentDisposition.inline())
                    .filename(material.getOriginalFilename(), StandardCharsets.UTF_8)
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