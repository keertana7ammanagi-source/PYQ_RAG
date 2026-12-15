package com.vtuproject.exampapersystem.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.multipart.MultipartFile;

public class PaperUploadForm {

    @NotNull(message = "Select a scheme")
    private Long schemeId;

    @NotNull(message = "Select a branch")
    private Long branchId;

    @NotNull(message = "Select a semester")
    private Long semesterId;

    @NotBlank(message = "Subject code is required")
    private String subjectCode;

    @NotNull(message = "Exam year is required")
    @Min(value = 2010, message = "Year must be 2010 or later")
    private Integer examYear;

    @NotBlank(message = "Select an exam session")
    private String examSession;

    // Checked by PaperService, not by annotations
    private MultipartFile file;

    public Long getSchemeId() { return schemeId; }
    public void setSchemeId(Long schemeId) { this.schemeId = schemeId; }

    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }

    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public Integer getExamYear() { return examYear; }
    public void setExamYear(Integer examYear) { this.examYear = examYear; }

    public String getExamSession() { return examSession; }
    public void setExamSession(String examSession) { this.examSession = examSession; }

    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }
}