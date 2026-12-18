package com.vtuproject.exampapersystem.model;

public enum MaterialType {
    SYLLABUS("Syllabus"),
    NOTES("Subject notes"),
    MODULE_NOTES("Module notes"),
    FACULTY_MATERIAL("Faculty material"),
    OTHER("Other");

    private final String label;

    MaterialType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}