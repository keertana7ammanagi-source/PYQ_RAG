package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.SubjectAnalysis;
import com.vtuproject.exampapersystem.model.ApprovalStatus;
import com.vtuproject.exampapersystem.model.ExtractedQuestion;
import com.vtuproject.exampapersystem.model.ExtractionStatus;
import com.vtuproject.exampapersystem.model.QuestionPaper;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.repository.ExtractedQuestionRepository;
import com.vtuproject.exampapersystem.repository.QuestionPaperRepository;
import com.vtuproject.exampapersystem.repository.SubjectRepository;
import com.vtuproject.exampapersystem.util.AnalysisQuestion;
import com.vtuproject.exampapersystem.util.QuestionGroup;
import com.vtuproject.exampapersystem.util.QuestionGrouper;
import com.vtuproject.exampapersystem.util.TopicCount;
import com.vtuproject.exampapersystem.util.TopicCounter;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
public class QuestionAnalysisService {

    private static final int MAX_TOPICS = 20;

    private final SubjectRepository subjectRepository;
    private final QuestionPaperRepository paperRepository;
    private final ExtractedQuestionRepository questionRepository;

    public QuestionAnalysisService(SubjectRepository subjectRepository,
                                   QuestionPaperRepository paperRepository,
                                   ExtractedQuestionRepository questionRepository) {
        this.subjectRepository = subjectRepository;
        this.paperRepository = paperRepository;
        this.questionRepository = questionRepository;
    }

    public List<Subject> subjectsWithApprovedPapers() {
        List<Subject> subjects = new ArrayList<>(paperRepository.findSubjectsWithPapers(ApprovalStatus.APPROVED));
        subjects.sort(Comparator.comparing(Subject::getSubjectCode)
                .thenComparing(subject -> subject.getScheme().getName()));
        return subjects;
    }

    public Optional<SubjectAnalysis> analyse(Long subjectId, double threshold) {
        Optional<Subject> subjectOpt = subjectRepository.findById(subjectId);
        if (subjectOpt.isEmpty()) {
            return Optional.empty();
        }

        List<QuestionPaper> approved = new ArrayList<>(
                paperRepository.findBySubjectIdAndApprovalStatus(subjectId, ApprovalStatus.APPROVED));
        // Oldest first, so the order of groups and members is always the same
        approved.sort(Comparator.comparingInt(QuestionPaper::getExamYear)
                .thenComparing(QuestionPaper::getExamSession)
                .thenComparing(QuestionPaper::getId));

        Set<String> seenHashes = new HashSet<>();
        List<QuestionPaper> analysed = new ArrayList<>();
        List<QuestionPaper> skipped = new ArrayList<>();
        List<AnalysisQuestion> questions = new ArrayList<>();
        Map<Long, List<String>> textsByPaper = new LinkedHashMap<>();
        int duplicates = 0;

        for (QuestionPaper paper : approved) {
            if (paper.getExtractionStatus() != ExtractionStatus.DONE) {
                skipped.add(paper);
                continue;
            }
            // The same PDF uploaded twice must not count as two papers
            String hash = paper.getFileHash();
            if (hash != null && !seenHashes.add(hash)) {
                duplicates++;
                continue;
            }

            analysed.add(paper);
            String paperLabel = paper.getExamYear() + " " + paper.getExamSession();
            List<String> texts = new ArrayList<>();
            for (ExtractedQuestion q : questionRepository.findByPaperIdOrderBySequenceNoAsc(paper.getId())) {
                questions.add(new AnalysisQuestion(q.getId(), paper.getId(), paperLabel,
                        q.getQuestionLabel(), q.getQuestionText(), q.getMarks(), q.getModuleNumber()));
                texts.add(q.getQuestionText());
            }
            textsByPaper.put(paper.getId(), texts);
        }

        List<QuestionGroup> groups = QuestionGrouper.group(questions, threshold);
        int minPapers = analysed.size() >= 2 ? 2 : 1;
        List<TopicCount> topics = TopicCounter.count(textsByPaper, minPapers, MAX_TOPICS);

        return Optional.of(new SubjectAnalysis(subjectOpt.get(), analysed, skipped,
                duplicates, questions.size(), groups, topics, threshold));
    }
}