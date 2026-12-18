package com.vtuproject.exampapersystem.util;

import java.util.List;
import java.util.stream.Collectors;

public class ChartData {

    private final List<String> labels;
    private final List<Integer> values;

    public ChartData(List<String> labels, List<Integer> values) {
        this.labels = labels;
        this.values = values;
    }

    public List<String> getLabels() { return labels; }
    public List<Integer> getValues() { return values; }

    // The page hands these two strings to the chart script as plain text
    public String getLabelsText() {
        return labels.stream().map(label -> label.replace("||", "|")).collect(Collectors.joining("||"));
    }

    public String getValuesText() {
        return values.stream().map(String::valueOf).collect(Collectors.joining(","));
    }

    public boolean isEmpty() {
        return labels.isEmpty();
    }
}