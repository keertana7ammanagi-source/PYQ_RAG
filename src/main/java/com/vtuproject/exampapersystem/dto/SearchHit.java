package com.vtuproject.exampapersystem.dto;

import com.vtuproject.exampapersystem.model.MaterialChunk;

import java.util.Locale;

public class SearchHit {

    private final MaterialChunk chunk;
    private final double score;

    public SearchHit(MaterialChunk chunk, double score) {
        this.chunk = chunk;
        this.score = score;
    }

    public MaterialChunk getChunk() { return chunk; }
    public double getScore() { return score; }

    /** For the bar on the page: the score as a whole number from 0 to 100. */
    public int getScorePercent() {
        double clamped = Math.max(0.0, Math.min(1.0, score));
        return (int) Math.round(clamped * 100);
    }

    public String getScoreText() {
        return String.format(Locale.ROOT, "%.2f", score);
    }

    public String getPageLabel() {
        return chunk.getPageStart() == chunk.getPageEnd()
                ? "page " + chunk.getPageStart()
                : "pages " + chunk.getPageStart() + "-" + chunk.getPageEnd();
    }

    /** Opens the original PDF at the page where the chunk starts (browsers with a built-in PDF viewer). */
    public String getPdfUrl() {
        return "/materials/" + chunk.getMaterial().getId() + "/file#page=" + chunk.getPageStart();
    }

    public String getDownloadUrl() {
        return "/materials/" + chunk.getMaterial().getId() + "/file?download=true";
    }
}