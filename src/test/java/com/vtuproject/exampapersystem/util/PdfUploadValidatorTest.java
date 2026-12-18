package com.vtuproject.exampapersystem.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PdfUploadValidatorTest {

    private static byte[] pdfWithPages(int pages) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (int i = 0; i < pages; i++) {
                document.addPage(new PDPage());
            }
            document.save(out);
            return out.toByteArray();
        }
    }

    private static MockMultipartFile upload(String filename, byte[] content) {
        return new MockMultipartFile("file", filename, "application/pdf", content);
    }

    @Test
    void acceptsRealPdfAndCountsPages() throws IOException {
        PdfUploadValidator.Result result = PdfUploadValidator.inspect(upload("notes.pdf", pdfWithPages(3)));

        assertTrue(result.isValid());
        assertNull(result.error());
        assertEquals(3, result.pageCount());
        assertEquals(64, result.hash().length());
    }

    @Test
    void rejectsEmptyFile() {
        PdfUploadValidator.Result result = PdfUploadValidator.inspect(upload("notes.pdf", new byte[0]));

        assertFalse(result.isValid());
        assertEquals("Please choose a PDF file", result.error());
    }

    @Test
    void rejectsWrongExtension() throws IOException {
        PdfUploadValidator.Result result = PdfUploadValidator.inspect(upload("notes.txt", pdfWithPages(1)));

        assertEquals("Only .pdf files are allowed", result.error());
    }

    @Test
    void rejectsTextFileRenamedToPdf() {
        PdfUploadValidator.Result result = PdfUploadValidator.inspect(
                upload("notes.pdf", "hello, I am not a pdf".getBytes(StandardCharsets.UTF_8)));

        assertEquals("This file is not a valid PDF", result.error());
    }

    @Test
    void rejectsDamagedPdf() {
        PdfUploadValidator.Result result = PdfUploadValidator.inspect(
                upload("notes.pdf", "%PDF-1.4 this is not a real pdf body".getBytes(StandardCharsets.US_ASCII)));

        assertFalse(result.isValid());
    }

    @Test
    void sameContentGivesSameFingerprint() throws IOException {
        byte[] first = pdfWithPages(1);

        String hashA = PdfUploadValidator.inspect(upload("a.pdf", first)).hash();
        String hashB = PdfUploadValidator.inspect(upload("renamed.pdf", first.clone())).hash();
        String hashC = PdfUploadValidator.inspect(upload("other.pdf", pdfWithPages(2))).hash();

        assertEquals(hashA, hashB);
        assertNotEquals(hashA, hashC);
    }
}