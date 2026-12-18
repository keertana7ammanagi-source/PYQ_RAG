package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class QuestionGroup {

    private final List<AnalysisQuestion> members = new ArrayList<>();

    // HashSet: a paper is counted once, even if it holds several similar questions
    private final Set<Long> paperIds = new HashSet<>();

    void add(AnalysisQuestion question) {
        members.add(question);
        paperIds.add(question.getPaperId());
    }

    /** The first question that started this group. */
    public AnalysisQuestion getRepresentative() { return members.get(0); }

    public List<AnalysisQuestion> getMembers() { return members; }

    /** In how many DIFFERENT papers this question (or a similar one) appeared. */
    public int getPaperCount() { return paperIds.size(); }

    public List<String> getPaperLabels() {
        Set<String> labels = new TreeSet<>();
        for (AnalysisQuestion member : members) {
            labels.add(member.getPaperLabel());
        }
        return new ArrayList<>(labels);
    }
}