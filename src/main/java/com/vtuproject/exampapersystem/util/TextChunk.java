package com.vtuproject.exampapersystem.util;

/** A piece of a document. pageStart is the page of its first word, pageEnd the page of its last word. */
public record TextChunk(int chunkIndex, int pageStart, int pageEnd, String text, int wordCount) { }