package com.vtuproject.exampapersystem.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    public record StoredFile(String storedFilename, String filePath) { }

    private final Path questionPaperDir;

    public FileStorageService(@Value("${app.upload.question-papers-dir}") String dir) throws IOException {
        this.questionPaperDir = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(questionPaperDir);   // creates the folder if it does not exist
    }

    public StoredFile storeQuestionPaper(MultipartFile file) throws IOException {
        String storedName = UUID.randomUUID() + ".pdf";
        Path target = questionPaperDir.resolve(storedName).normalize();

        // Safety check: the final path must stay inside the upload folder
        if (!target.startsWith(questionPaperDir)) {
            throw new IOException("Invalid storage path");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target);
        }
        return new StoredFile(storedName, target.toString());
    }

    public void deleteQuietly(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException ignored) {
            // nothing more we can do
        }
    }
        public Resource loadQuestionPaper(String storedFilename) throws IOException {
        Path file = questionPaperDir.resolve(storedFilename).normalize();

        // Same safety rule as when saving: the path must stay inside the upload folder
        if (!file.startsWith(questionPaperDir) || !Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new FileNotFoundException("File not found");
        }
        return new FileSystemResource(file);
    }
}