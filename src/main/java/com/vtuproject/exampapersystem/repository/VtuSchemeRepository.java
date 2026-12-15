package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.VtuScheme;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VtuSchemeRepository extends JpaRepository<VtuScheme, Long> {

    List<VtuScheme> findAllByOrderByNameDesc();
}