package com.vtuproject.exampapersystem.config;

import com.vtuproject.exampapersystem.model.QuestionPaper;
import com.vtuproject.exampapersystem.repository.QuestionPaperRepository;
import com.vtuproject.exampapersystem.service.FileStorageService;
import com.vtuproject.exampapersystem.util.FileHasher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class PaperHashBackfill implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PaperHashBackfill.class);

    private final QuestionPaperRepository paperRepository;
    private final FileStorageService fileStorageService;

    public PaperHashBackfill(QuestionPaperRepository paperRepository,
                             FileStorageService fileStorageService) {
        this.paperRepository = paperRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public void run(String... args) {
        int done = 0;
        for (QuestionPaper paper : paperRepository.findByFileHashIsNull()) {
            try (InputStream in = fileStorageService
                    .loadQuestionPaper(paper.getStoredFilename()).getInputStream()) {
                paper.setFileHash(FileHasher.sha256(in));
                paperRepository.save(paper);
                done++;
            } catch (IOException e) {
                log.warn("Could not fingerprint paper {} (file missing?)", paper.getId());
            }
        }
        if (done > 0) {
            System.out.println("Fingerprinted " + done + " existing paper(s).");
        }
    }
}