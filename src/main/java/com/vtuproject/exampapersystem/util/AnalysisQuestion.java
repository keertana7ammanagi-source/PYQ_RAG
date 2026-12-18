package com.vtuproject.exampapersystem.util;

public class AnalysisQuestion {

    private final long questionId;
    private final long paperId;
    private final String paperLabel;   // e.g. "2022 Jun/Jul"
    private final String label;        // e.g. "1a"
    private final String text;
    private final Integer marks;
    private final Integer module;

    public AnalysisQuestion(long questionId, long paperId, String paperLabel, String label,
                            String text, Integer marks, Integer module) {
        this.questionId = questionId;
        this.paperId = paperId;
        this.paperLabel = paperLabel;
        this.label = label;
        this.text = text;
        this.marks = marks;
        this.module = module;
    }

    public long getQuestionId() { return questionId; }
    public long getPaperId() { return paperId; }
    public String getPaperLabel() { return paperLabel; }
    public String getLabel() { return label; }
    public String getText() { return text; }
    public Integer getMarks() { return marks; }
    public Integer getModule() { return module; }
}