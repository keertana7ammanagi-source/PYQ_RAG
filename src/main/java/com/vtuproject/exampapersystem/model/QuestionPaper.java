package com.vtuproject.exampapersystem.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
    name = "question_papers",
    indexes = {
        @Index(name = "idx_paper_subject", columnList = "subject_id"),
        @Index(name = "idx_paper_status", columnList = "approval_status"),
        @Index(name = "idx_paper_hash", columnList = "file_hash")
    }
)
public class QuestionPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Name of the file on the student's computer (for display only)
    @Column(nullable = false, length = 255)
    private String originalFilename;

    // Random name used on the server, e.g. 3f2a...c9.pdf
    @Column(nullable = false, unique = true, length = 100)
    private String storedFilename;

    @Column(nullable = false, length = 500)
    private String filePath;

    @Column(nullable = false)
    private long fileSize;

    @Column(nullable = false)
    private int examYear;

    @Column(nullable = false, length = 30)
    private String examSession;

    @ManyToOne(optional = false)
    @JoinColumn(name = "subject_id")
    private Subject subject;

    @ManyToOne(optional = false)
    @JoinColumn(name = "uploaded_by")
    private User uploadedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApprovalStatus approvalStatus;

    @Column(nullable = false)
    private LocalDateTime uploadedAt;

    // Added in Milestone 5. Empty (null) in the database means "not extracted yet".
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ExtractionStatus extractionStatus;

    // Added in Milestone 6: SHA-256 fingerprint of the PDF, used to detect duplicate uploads
    @Column(length = 64)
    private String fileHash;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

    public String getStoredFilename() { return storedFilename; }
    public void setStoredFilename(String storedFilename) { this.storedFilename = storedFilename; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public int getExamYear() { return examYear; }
    public void setExamYear(int examYear) { this.examYear = examYear; }

    public String getExamSession() { return examSession; }
    public void setExamSession(String examSession) { this.examSession = examSession; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }

    public User getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(User uploadedBy) { this.uploadedBy = uploadedBy; }

    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(ApprovalStatus approvalStatus) { this.approvalStatus = approvalStatus; }

    public LocalDateTime getUploadedAt() { return uploadedAt; }
    public void setUploadedAt(LocalDateTime uploadedAt) { this.uploadedAt = uploadedAt; }

    public ExtractionStatus getExtractionStatus() {
        return extractionStatus == null ? ExtractionStatus.NOT_STARTED : extractionStatus;
    }

    public void setExtractionStatus(ExtractionStatus extractionStatus) {
        this.extractionStatus = extractionStatus;
    }
    
    public String getFileHash() { return fileHash; }
    public void setFileHash(String fileHash) { this.fileHash = fileHash; }
}