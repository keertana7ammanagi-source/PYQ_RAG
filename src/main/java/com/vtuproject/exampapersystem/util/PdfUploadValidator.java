package com.vtuproject.exampapersystem.util;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class PdfUploadValidator {

    public static final long MAX_SIZE_BYTES = 20L * 1024 * 1024;   // 20 MB

    /** error is null when the PDF is fine. */
    public record Result(String error, int pageCount, String hash) {
        public boolean isValid() {
            return error == null;
        }
    }

    private PdfUploadValidator() { }

    public static Result inspect(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return fail("Please choose a PDF file");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            return fail("File is too large (maximum 20 MB)");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".pdf")) {
            return fail("Only .pdf files are allowed");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            return fail("Could not read the uploaded file");
        }

        // Every real PDF starts with the five characters %PDF-
        if (bytes.length < 5 || !new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-")) {
            return fail("This file is not a valid PDF");
        }

        // A real PDF reader must be able to open it
        int pages;
        try (PDDocument document = Loader.loadPDF(bytes)) {
            pages = document.getNumberOfPages();
        } catch (IOException | RuntimeException e) {
            return fail("This PDF is damaged or password-protected");
        }
        if (pages == 0) {
            return fail("This PDF has no pages");
        }

        String hash;
        try {
            hash = FileHasher.sha256(new ByteArrayInputStream(bytes));
        } catch (IOException e) {
            return fail("Could not read the uploaded file");
        }
        return new Result(null, pages, hash);
    }

    private static Result fail(String message) {
        return new Result(message, 0, null);
    }
}