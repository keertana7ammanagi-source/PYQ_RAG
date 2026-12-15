package com.vtuproject.exampapersystem.repository;

import com.vtuproject.exampapersystem.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    boolean existsBySubjectCodeAndSchemeIdAndBranchId(String subjectCode, Long schemeId, Long branchId);

    boolean existsBySubjectCodeAndSchemeIdAndBranchIdAndSemesterId(
            String subjectCode, Long schemeId, Long branchId, Long semesterId);

    Optional<Subject> findBySubjectCodeAndSchemeIdAndBranchIdAndSemesterId(
            String subjectCode, Long schemeId, Long branchId, Long semesterId);

    @Query("SELECT s FROM Subject s "
         + "WHERE (:schemeId IS NULL OR s.scheme.id = :schemeId) "
         + "AND (:branchId IS NULL OR s.branch.id = :branchId) "
         + "AND (:semesterId IS NULL OR s.semester.id = :semesterId) "
         + "ORDER BY s.scheme.name DESC, s.branch.code, s.semester.semesterNumber, s.subjectCode")
    List<Subject> search(@Param("schemeId") Long schemeId,
                         @Param("branchId") Long branchId,
                         @Param("semesterId") Long semesterId);
}