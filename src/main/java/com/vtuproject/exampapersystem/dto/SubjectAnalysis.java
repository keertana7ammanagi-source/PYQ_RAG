package com.vtuproject.exampapersystem.dto;

import com.vtuproject.exampapersystem.model.QuestionPaper;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.util.QuestionGroup;
import com.vtuproject.exampapersystem.util.TopicCount;

import java.util.ArrayList;
import java.util.List;

public class SubjectAnalysis {

    private final Subject subject;
    private final List<QuestionPaper> papers;          // papers that were analysed
    private final List<QuestionPaper> skippedPapers;   // approved, but questions not extracted yet
    private final int duplicatesIgnored;
    private final int questionCount;
    private final List<QuestionGroup> repeatedGroups = new ArrayList<>();   // in 2 or more papers
    private final List<QuestionGroup> singleGroups = new ArrayList<>();     // in only 1 paper
    private final List<TopicCount> topics;
    private final double threshold;

    public SubjectAnalysis(Subject subject, List<QuestionPaper> papers, List<QuestionPaper> skippedPapers,
                           int duplicatesIgnored, int questionCount, List<QuestionGroup> groups,
                           List<TopicCount> topics, double threshold) {
        this.subject = subject;
        this.papers = papers;
        this.skippedPapers = skippedPapers;
        this.duplicatesIgnored = duplicatesIgnored;
        this.questionCount = questionCount;
        this.topics = topics;
        this.threshold = threshold;

        for (QuestionGroup group : groups) {
            if (group.getPaperCount() >= 2) {
                repeatedGroups.add(group);
            } else {
                singleGroups.add(group);
            }
        }
    }

    public Subject getSubject() { return subject; }
    public List<QuestionPaper> getPapers() { return papers; }
    public List<QuestionPaper> getSkippedPapers() { return skippedPapers; }
    public int getDuplicatesIgnored() { return duplicatesIgnored; }
    public int getQuestionCount() { return questionCount; }
    public List<QuestionGroup> getRepeatedGroups() { return repeatedGroups; }
    public List<QuestionGroup> getSingleGroups() { return singleGroups; }
    public List<TopicCount> getTopics() { return topics; }
    public double getThreshold() { return threshold; }
}