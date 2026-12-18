package com.vtuproject.exampapersystem.dto;

import com.vtuproject.exampapersystem.model.MaterialType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public class MaterialUploadForm {

    @NotNull(message = "Select a scheme")
    private Long schemeId;

    @NotNull(message = "Select a branch")
    private Long branchId;

    @NotNull(message = "Select a semester")
    private Long semesterId;

    @NotBlank(message = "Subject code is required")
    private String subjectCode;

    @NotNull(message = "Select the type of material")
    private MaterialType materialType;

    // Optional: 1 to 5
    private Integer moduleNumber;

    @NotBlank(message = "Give the document a name")
    @Size(max = 150, message = "The name is too long (maximum 150 characters)")
    private String title;

    // Checked by StudyMaterialService
    private boolean permissionConfirmed;

    private MultipartFile file;

    public Long getSchemeId() { return schemeId; }
    public void setSchemeId(Long schemeId) { this.schemeId = schemeId; }

    public Long getBranchId() { return branchId; }
    public void setBranchId(Long branchId) { this.branchId = branchId; }

    public Long getSemesterId() { return semesterId; }
    public void setSemesterId(Long semesterId) { this.semesterId = semesterId; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public MaterialType getMaterialType() { return materialType; }
    public void setMaterialType(MaterialType materialType) { this.materialType = materialType; }

    public Integer getModuleNumber() { return moduleNumber; }
    public void setModuleNumber(Integer moduleNumber) { this.moduleNumber = moduleNumber; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public boolean isPermissionConfirmed() { return permissionConfirmed; }
    public void setPermissionConfirmed(boolean permissionConfirmed) { this.permissionConfirmed = permissionConfirmed; }

    public MultipartFile getFile() { return file; }
    public void setFile(MultipartFile file) { this.file = file; }
}