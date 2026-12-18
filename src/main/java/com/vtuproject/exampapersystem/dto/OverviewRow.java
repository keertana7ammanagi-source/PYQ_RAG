package com.vtuproject.exampapersystem.dto;

import com.vtuproject.exampapersystem.model.Subject;

public class OverviewRow {

    private final Subject subject;
    private final int papers;
    private final int questions;
    private final int repeatedGroups;
    private final String topTopics;

    public OverviewRow(Subject subject, int papers, int questions, int repeatedGroups, String topTopics) {
        this.subject = subject;
        this.papers = papers;
        this.questions = questions;
        this.repeatedGroups = repeatedGroups;
        this.topTopics = topTopics;
    }

    public Subject getSubject() { return subject; }
    public int getPapers() { return papers; }
    public int getQuestions() { return questions; }
    public int getRepeatedGroups() { return repeatedGroups; }
    public String getTopTopics() { return topTopics; }
}