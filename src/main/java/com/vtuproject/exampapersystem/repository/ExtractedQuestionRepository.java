package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.ExtractedQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ExtractedQuestionRepository extends JpaRepository<ExtractedQuestion, Long> {

    List<ExtractedQuestion> findByPaperIdOrderBySequenceNoAsc(Long paperId);

    void deleteByPaperId(Long paperId);

    // One row per paper: [paperId, number of questions]
    @Query("SELECT q.paper.id, COUNT(q) FROM ExtractedQuestion q GROUP BY q.paper.id")
    List<Object[]> countGroupedByPaper();
}