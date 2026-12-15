package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findAllByOrderByCodeAsc();
}