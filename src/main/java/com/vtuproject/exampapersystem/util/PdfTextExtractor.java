package com.vtuproject.exampapersystem.util;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class PdfTextExtractor {

    private PdfTextExtractor() { }

    public static List<PageText> extractPages(File pdfFile) throws IOException {
        List<PageText> pages = new ArrayList<>();

        try (PDDocument document = Loader.loadPDF(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);

            int totalPages = document.getNumberOfPages();
            for (int i = 1; i <= totalPages; i++) {
                stripper.setStartPage(i);
                stripper.setEndPage(i);
                pages.add(new PageText(i, stripper.getText(document)));
            }
        }
        return pages;
    }
}