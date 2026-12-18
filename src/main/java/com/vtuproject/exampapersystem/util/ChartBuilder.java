package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.List;

public final class ChartBuilder {

    private static final int LABEL_LIMIT = 45;

    private ChartBuilder() { }

    public static ChartData topicChart(List<TopicCount> topics, int limit) {
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < topics.size() && i < limit; i++) {
            labels.add(topics.get(i).getTerm());
            values.add(topics.get(i).getPaperCount());
        }
        return new ChartData(labels, values);
    }

    public static ChartData repeatedChart(List<QuestionGroup> groups, int limit) {
        List<String> labels = new ArrayList<>();
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < groups.size() && i < limit; i++) {
            QuestionGroup group = groups.get(i);
            labels.add("#" + (i + 1) + " " + shorten(group.getRepresentative().getText()));
            values.add(group.getPaperCount());
        }
        return new ChartData(labels, values);
    }

    static String shorten(String text) {
        if (text == null) {
            return "";
        }
        if (text.length() <= LABEL_LIMIT) {
            return text;
        }
        int cut = text.lastIndexOf(' ', LABEL_LIMIT);
        if (cut < LABEL_LIMIT / 2) {
            cut = LABEL_LIMIT;   // no good place to cut, so cut at the limit
        }
        return text.substring(0, cut).trim() + "...";
    }
}