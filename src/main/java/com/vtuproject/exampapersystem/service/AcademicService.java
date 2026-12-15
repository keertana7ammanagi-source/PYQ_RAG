package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.SubjectForm;
import com.vtuproject.exampapersystem.model.Branch;
import com.vtuproject.exampapersystem.model.Semester;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.model.VtuScheme;
import com.vtuproject.exampapersystem.repository.BranchRepository;
import com.vtuproject.exampapersystem.repository.SemesterRepository;
import com.vtuproject.exampapersystem.repository.SubjectRepository;
import com.vtuproject.exampapersystem.repository.VtuSchemeRepository;
import com.vtuproject.exampapersystem.util.SubjectCodeValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import java.util.List;

@Service
public class AcademicService {

    private final VtuSchemeRepository schemeRepository;
    private final BranchRepository branchRepository;
    private final SemesterRepository semesterRepository;
    private final SubjectRepository subjectRepository;

    public AcademicService(VtuSchemeRepository schemeRepository,
                           BranchRepository branchRepository,
                           SemesterRepository semesterRepository,
                           SubjectRepository subjectRepository) {
        this.schemeRepository = schemeRepository;
        this.branchRepository = branchRepository;
        this.semesterRepository = semesterRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<VtuScheme> getSchemes() {
        return schemeRepository.findAllByOrderByNameDesc();
    }

    public List<Branch> getBranches() {
        return branchRepository.findAllByOrderByCodeAsc();
    }

    public List<Semester> getSemesters() {
        return semesterRepository.findAllByOrderBySemesterNumberAsc();
    }

    public List<Subject> searchSubjects(Long schemeId, Long branchId, Long semesterId) {
        return subjectRepository.search(schemeId, branchId, semesterId);
    }

    /**
     * Checks a new subject before saving.
     * Returns an error message, or null if everything is fine.
     */
    public String checkNewSubject(SubjectForm form) {
        String code = form.getSubjectCode().trim().toUpperCase();

        if (!SubjectCodeValidator.isValidFormat(code)) {
            return "Invalid subject code format (examples: 21CS51, BCS401)";
        }
        if (subjectRepository.existsBySubjectCodeAndSchemeIdAndBranchId(
                code, form.getSchemeId(), form.getBranchId())) {
            return "This subject code already exists for the selected scheme and branch";
        }
        return null;
    }

    @Transactional
    public void addSubject(SubjectForm form) {
        Subject subject = new Subject();
        subject.setSubjectCode(form.getSubjectCode().trim().toUpperCase());
        subject.setSubjectName(form.getSubjectName().trim());
        subject.setScheme(schemeRepository.findById(form.getSchemeId()).orElseThrow());
        subject.setBranch(branchRepository.findById(form.getBranchId()).orElseThrow());
        subject.setSemester(semesterRepository.findById(form.getSemesterId()).orElseThrow());
        subjectRepository.save(subject);
    }

    @Transactional
    public void deleteSubject(Long id) {
        subjectRepository.deleteById(id);
    }

    /**
     * The DATABASE check for paper upload (used in Milestone 3):
     * does this subject really exist under this scheme, branch and semester?
     */
    public boolean subjectExists(String code, Long schemeId, Long branchId, Long semesterId) {
        return subjectRepository.existsBySubjectCodeAndSchemeIdAndBranchIdAndSemesterId(
                code.trim().toUpperCase(), schemeId, branchId, semesterId);
    }
        public Optional<Subject> findSubject(String code, Long schemeId, Long branchId, Long semesterId) {
        return subjectRepository.findBySubjectCodeAndSchemeIdAndBranchIdAndSemesterId(
                code.trim().toUpperCase(), schemeId, branchId, semesterId);
    }
}