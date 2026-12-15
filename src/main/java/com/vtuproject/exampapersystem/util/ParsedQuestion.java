package com.vtuproject.exampapersystem.util;

public record ParsedQuestion(int sequenceNo,
                             String label,
                             Integer moduleNumber,
                             Integer marks,
                             int pageNumber,
                             String text) { }