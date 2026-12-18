package com.vtuproject.exampapersystem.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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
    private final Path studyMaterialDir;

    public FileStorageService(@Value("${app.upload.question-papers-dir}") String paperDir,
                              @Value("${app.upload.study-materials-dir}") String materialDir) throws IOException {
        this.questionPaperDir = prepare(paperDir);
        this.studyMaterialDir = prepare(materialDir);
    }

    private static Path prepare(String dir) throws IOException {
        Path path = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(path);   // creates the folder if it does not exist
        return path;
    }

    public StoredFile storeQuestionPaper(MultipartFile file) throws IOException {
        return store(file, questionPaperDir);
    }

    public StoredFile storeStudyMaterial(MultipartFile file) throws IOException {
        return store(file, studyMaterialDir);
    }

    public Resource loadQuestionPaper(String storedFilename) throws IOException {
        return load(storedFilename, questionPaperDir);
    }

    public Resource loadStudyMaterial(String storedFilename) throws IOException {
        return load(storedFilename, studyMaterialDir);
    }

    /** Used to clean up right after a failed save. The path comes from our own store() call. */
    public void deleteQuietly(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (IOException ignored) {
            // nothing more we can do
        }
    }

    /** Deletes a study material by its stored name, only inside the study material folder. */
    public void deleteStudyMaterialQuietly(String storedFilename) {
        try {
            Path file = studyMaterialDir.resolve(storedFilename).normalize();
            if (file.startsWith(studyMaterialDir)) {
                Files.deleteIfExists(file);
            }
        } catch (IOException ignored) {
            // nothing more we can do
        }
    }

    private StoredFile store(MultipartFile file, Path directory) throws IOException {
        String storedName = UUID.randomUUID() + ".pdf";
        Path target = directory.resolve(storedName).normalize();

        // Safety check: the final path must stay inside the upload folder
        if (!target.startsWith(directory)) {
            throw new IOException("Invalid storage path");
        }

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target);
        }
        return new StoredFile(storedName, target.toString());
    }

    private Resource load(String storedFilename, Path directory) throws IOException {
        Path file = directory.resolve(storedFilename).normalize();

        // Same safety rule as when saving: the path must stay inside the upload folder
        if (!file.startsWith(directory) || !Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new FileNotFoundException("File not found");
        }
        return new FileSystemResource(file);
    }
}