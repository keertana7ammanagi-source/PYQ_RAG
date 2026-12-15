package com.vtuproject.exampapersystem.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "extracted_questions",
    indexes = @Index(name = "idx_eq_paper", columnList = "paper_id")
)
public class ExtractedQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paper_id")
    private QuestionPaper paper;

    // Order of the question inside the paper (1, 2, 3...)
    @Column(nullable = false)
    private int sequenceNo;

    // Example: "1a", "2b"
    @Column(nullable = false, length = 10)
    private String questionLabel;

    private Integer moduleNumber;

    private Integer marks;

    @Column(nullable = false)
    private int pageNumber;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionText;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public QuestionPaper getPaper() { return paper; }
    public void setPaper(QuestionPaper paper) { this.paper = paper; }

    public int getSequenceNo() { return sequenceNo; }
    public void setSequenceNo(int sequenceNo) { this.sequenceNo = sequenceNo; }

    public String getQuestionLabel() { return questionLabel; }
    public void setQuestionLabel(String questionLabel) { this.questionLabel = questionLabel; }

    public Integer getModuleNumber() { return moduleNumber; }
    public void setModuleNumber(Integer moduleNumber) { this.moduleNumber = moduleNumber; }

    public Integer getMarks() { return marks; }
    public void setMarks(Integer marks) { this.marks = marks; }

    public int getPageNumber() { return pageNumber; }
    public void setPageNumber(int pageNumber) { this.pageNumber = pageNumber; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
}