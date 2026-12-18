package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.StudyMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudyMaterialRepository extends JpaRepository<StudyMaterial, Long> {

    boolean existsByFileHash(String fileHash);

    List<StudyMaterial> findAllByOrderByUploadedAtDesc();

    @Query("SELECT m FROM StudyMaterial m "
         + "WHERE (:schemeId IS NULL OR m.subject.scheme.id = :schemeId) "
         + "AND (:branchId IS NULL OR m.subject.branch.id = :branchId) "
         + "AND (:semesterId IS NULL OR m.subject.semester.id = :semesterId) "
         + "AND (:subjectCode IS NULL OR m.subject.subjectCode = :subjectCode) "
         + "AND (:moduleNumber IS NULL OR m.moduleNumber = :moduleNumber OR m.moduleNumber IS NULL) "
         + "ORDER BY m.subject.subjectCode, m.moduleNumber, m.title")
    List<StudyMaterial> search(@Param("schemeId") Long schemeId,
                               @Param("branchId") Long branchId,
                               @Param("semesterId") Long semesterId,
                               @Param("subjectCode") String subjectCode,
                               @Param("moduleNumber") Integer moduleNumber);
}