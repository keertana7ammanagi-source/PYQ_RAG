package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.ChunkEmbedding;
import com.vtuproject.exampapersystem.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChunkEmbeddingRepository extends JpaRepository<ChunkEmbedding, Long> {

    // Subjects that have at least one embedded chunk, i.e. the subjects a student can search
    @Query("SELECT DISTINCT m.subject FROM ChunkEmbedding e JOIN e.chunk c JOIN c.material m")
    List<Subject> findSearchableSubjects();

    // The candidates for one search: embeddings of one subject made by the same model as the question.
    // Material that covers the whole subject (no module) is always included.
    @Query("SELECT e FROM ChunkEmbedding e JOIN FETCH e.chunk c JOIN FETCH c.material m "
         + "WHERE m.subject.id = :subjectId AND e.modelName = :modelName "
         + "AND (:moduleNumber IS NULL OR m.moduleNumber = :moduleNumber OR m.moduleNumber IS NULL)")
    List<ChunkEmbedding> findForSearch(@Param("subjectId") Long subjectId,
                                       @Param("modelName") String modelName,
                                       @Param("moduleNumber") Integer moduleNumber);
}