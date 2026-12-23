package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.MaterialChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterialChunkRepository extends JpaRepository<MaterialChunk, Long> {

    List<MaterialChunk> findByMaterialIdOrderByChunkIndexAsc(Long materialId);

    // The database removes the matching chunk_embeddings rows itself (ON DELETE CASCADE)
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("DELETE FROM MaterialChunk c WHERE c.material.id = :materialId")
    void deleteByMaterialId(@Param("materialId") Long materialId);

    // One row per material: [materialId, number of chunks]
    @Query("SELECT c.material.id, COUNT(c) FROM MaterialChunk c GROUP BY c.material.id")
    List<Object[]> countGroupedByMaterial();
}