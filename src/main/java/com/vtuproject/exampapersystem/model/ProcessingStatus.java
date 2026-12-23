package com.vtuproject.exampapersystem.model;

public enum ProcessingStatus {
    NOT_STARTED,
    DONE,
    NEEDS_OCR,   // almost no text: probably a scanned PDF
    FAILED       // the PDF could not be read
}