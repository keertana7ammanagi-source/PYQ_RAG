package com.vtuproject.exampapersystem.model;

import jakarta.persistence.*;

@Entity
@Table(
    name = "subjects",
    uniqueConstraints = @UniqueConstraint(columnNames = {"subject_code", "scheme_id", "branch_id"}),
    indexes = @Index(name = "idx_subject_lookup", columnList = "scheme_id, branch_id, semester_id")
)
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String subjectCode;

    @Column(nullable = false, length = 150)
    private String subjectName;

    @ManyToOne(optional = false)
    @JoinColumn(name = "scheme_id")
    private VtuScheme scheme;

    @ManyToOne(optional = false)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @ManyToOne(optional = false)
    @JoinColumn(name = "semester_id")
    private Semester semester;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSubjectCode() { return subjectCode; }
    public void setSubjectCode(String subjectCode) { this.subjectCode = subjectCode; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public VtuScheme getScheme() { return scheme; }
    public void setScheme(VtuScheme scheme) { this.scheme = scheme; }

    public Branch getBranch() { return branch; }
    public void setBranch(Branch branch) { this.branch = branch; }

    public Semester getSemester() { return semester; }
    public void setSemester(Semester semester) { this.semester = semester; }
}