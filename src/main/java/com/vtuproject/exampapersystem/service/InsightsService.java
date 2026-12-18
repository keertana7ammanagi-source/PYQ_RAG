package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.OverviewRow;
import com.vtuproject.exampapersystem.dto.SubjectAnalysis;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.util.ChartBuilder;
import com.vtuproject.exampapersystem.util.ChartData;
import com.vtuproject.exampapersystem.util.TopicCount;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class InsightsService {

    public static final double DEFAULT_THRESHOLD = 0.60;
    private static final int TOPIC_CHART_LIMIT = 10;
    private static final int QUESTION_CHART_LIMIT = 8;

    private final QuestionAnalysisService analysisService;

    public InsightsService(QuestionAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    /** Subjects that have approved papers, narrowed by the chosen filters. */
    public List<Subject> subjectsFor(Long schemeId, Long branchId, Long semesterId) {
        List<Subject> result = new ArrayList<>();
        for (Subject subject : analysisService.subjectsWithApprovedPapers()) {
            if (matches(schemeId, subject.getScheme().getId())
                    && matches(branchId, subject.getBranch().getId())
                    && matches(semesterId, subject.getSemester().getId())) {
                result.add(subject);
            }
        }
        return result;
    }

    public Optional<SubjectAnalysis> analyseSubject(Long subjectId) {
        return analysisService.analyse(subjectId, DEFAULT_THRESHOLD);
    }

    /** One summary row per subject. Subjects with no analysed paper yet are left out. */
    public List<OverviewRow> overview(List<Subject> subjects) {
        List<OverviewRow> rows = new ArrayList<>();
        for (Subject subject : subjects) {
            Optional<SubjectAnalysis> analysisOpt = analysisService.analyse(subject.getId(), DEFAULT_THRESHOLD);
            if (analysisOpt.isEmpty() || analysisOpt.get().getPapers().isEmpty()) {
                continue;
            }
            SubjectAnalysis analysis = analysisOpt.get();
            String topTopics = analysis.getTopics().stream()
                    .limit(3)
                    .map(TopicCount::getTerm)
                    .collect(Collectors.joining(", "));
            rows.add(new OverviewRow(subject, analysis.getPapers().size(), analysis.getQuestionCount(),
                    analysis.getRepeatedGroups().size(), topTopics));
        }
        rows.sort(Comparator
                .comparingInt((OverviewRow row) -> row.getSubject().getSemester().getSemesterNumber())
                .thenComparing(row -> row.getSubject().getSubjectCode()));
        return rows;
    }

    public ChartData subjectChart(List<OverviewRow> rows) {
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (OverviewRow row : rows) {
            labels.add(row.getSubject().getSubjectCode() + " (" + row.getSubject().getScheme().getName() + ")");
            values.add(row.getRepeatedGroups());
        }
        return new ChartData(labels, values);
    }

    public ChartData semesterChart(List<OverviewRow> rows) {
        // TreeMap keeps the semesters in order: 1, 2, 3...
        Map<Integer, Integer> totals = new TreeMap<>();
        for (OverviewRow row : rows) {
            totals.merge(row.getSubject().getSemester().getSemesterNumber(), row.getRepeatedGroups(), Integer::sum);
        }
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : totals.entrySet()) {
            labels.add("Sem " + entry.getKey());
            values.add(entry.getValue());
        }
        return new ChartData(labels, values);
    }

    public ChartData topicChart(SubjectAnalysis analysis) {
        return ChartBuilder.topicChart(analysis.getTopics(), TOPIC_CHART_LIMIT);
    }

    public ChartData repeatedChart(SubjectAnalysis analysis) {
        return ChartBuilder.repeatedChart(analysis.getRepeatedGroups(), QUESTION_CHART_LIMIT);
    }

    private boolean matches(Long wanted, Long actual) {
        return wanted == null || wanted.equals(actual);
    }
}