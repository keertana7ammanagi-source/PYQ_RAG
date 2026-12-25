package com.vtuproject.exampapersystem.dto;

import com.vtuproject.exampapersystem.model.Subject;

import java.util.List;
import java.util.Locale;

public class SearchOutcome {

    private final Subject subject;
    private final String query;
    private final Integer moduleNumber;
    private final List<SearchHit> hits;
    private final int candidateCount;     // how many chunks were compared
    private final Double bestScore;       // best score seen, even if it was below the minimum
    private final double minScore;

    public SearchOutcome(Subject subject, String query, Integer moduleNumber, List<SearchHit> hits,
                         int candidateCount, Double bestScore, double minScore) {
        this.subject = subject;
        this.query = query;
        this.moduleNumber = moduleNumber;
        this.hits = hits;
        this.candidateCount = candidateCount;
        this.bestScore = bestScore;
        this.minScore = minScore;
    }

    public Subject getSubject() { return subject; }
    public String getQuery() { return query; }
    public Integer getModuleNumber() { return moduleNumber; }
    public List<SearchHit> getHits() { return hits; }
    public int getCandidateCount() { return candidateCount; }
    public Double getBestScore() { return bestScore; }
    public double getMinScore() { return minScore; }

    public String getBestScoreText() {
        return bestScore == null ? "" : String.format(Locale.ROOT, "%.2f", bestScore);
    }

    public String getMinScoreText() {
        return String.format(Locale.ROOT, "%.2f", minScore);
    }
}