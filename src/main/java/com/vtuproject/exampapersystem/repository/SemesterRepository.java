package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.Semester;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SemesterRepository extends JpaRepository<Semester, Long> {

    List<Semester> findAllByOrderBySemesterNumberAsc();
}