package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.ApprovalStatus;
import com.vtuproject.exampapersystem.model.QuestionPaper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionPaperRepository extends JpaRepository<QuestionPaper, Long> {

    List<QuestionPaper> findByUploadedByIdOrderByUploadedAtDesc(Long userId);

    List<QuestionPaper> findByApprovalStatusOrderByUploadedAtDesc(ApprovalStatus status);

    @Query("SELECT p FROM QuestionPaper p "
         + "WHERE p.approvalStatus = :status "
         + "AND (:schemeId IS NULL OR p.subject.scheme.id = :schemeId) "
         + "AND (:branchId IS NULL OR p.subject.branch.id = :branchId) "
         + "AND (:semesterId IS NULL OR p.subject.semester.id = :semesterId) "
         + "AND (:subjectCode IS NULL OR p.subject.subjectCode = :subjectCode) "
         + "AND (:examYear IS NULL OR p.examYear = :examYear) "
         + "ORDER BY p.examYear DESC, p.subject.subjectCode, p.uploadedAt DESC")
    List<QuestionPaper> search(@Param("status") ApprovalStatus status,
                               @Param("schemeId") Long schemeId,
                               @Param("branchId") Long branchId,
                               @Param("semesterId") Long semesterId,
                               @Param("subjectCode") String subjectCode,
                               @Param("examYear") Integer examYear);
}