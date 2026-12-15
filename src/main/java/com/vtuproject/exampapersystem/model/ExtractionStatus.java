package com.vtuproject.exampapersystem.model;

public enum ExtractionStatus {
    NOT_STARTED,
    DONE,
    NO_QUESTIONS,   // text was read but no questions were recognised
    NEEDS_OCR,      // almost no text: probably a scanned PDF
    FAILED          // the PDF could not be read
}