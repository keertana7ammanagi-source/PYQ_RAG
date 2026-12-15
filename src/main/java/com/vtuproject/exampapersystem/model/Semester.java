package com.vtuproject.exampapersystem.model;

import jakarta.persistence.*;

@Entity
@Table(name = "semesters")
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 1 to 8
    @Column(nullable = false, unique = true)
    private int semesterNumber;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getSemesterNumber() { return semesterNumber; }
    public void setSemesterNumber(int semesterNumber) { this.semesterNumber = semesterNumber; }
}