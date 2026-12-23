package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.ChunkEmbedding;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChunkEmbeddingRepository extends JpaRepository<ChunkEmbedding, Long> {
}