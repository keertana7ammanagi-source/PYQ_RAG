package com.vtuproject.exampapersystem.util;

public class TopicCount {

    private final String term;
    private final int paperCount;

    public TopicCount(String term, int paperCount) {
        this.term = term;
        this.paperCount = paperCount;
    }

    public String getTerm() { return term; }
    public int getPaperCount() { return paperCount; }
}