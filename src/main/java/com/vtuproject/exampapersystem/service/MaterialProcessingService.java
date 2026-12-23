package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.model.MaterialChunk;
import com.vtuproject.exampapersystem.model.ProcessingStatus;
import com.vtuproject.exampapersystem.model.StudyMaterial;
import com.vtuproject.exampapersystem.repository.MaterialChunkRepository;
import com.vtuproject.exampapersystem.repository.StudyMaterialRepository;
import com.vtuproject.exampapersystem.util.PageText;
import com.vtuproject.exampapersystem.util.PdfTextExtractor;
import com.vtuproject.exampapersystem.util.TextChunk;
import com.vtuproject.exampapersystem.util.TextChunker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MaterialProcessingService {

    private static final Logger log = LoggerFactory.getLogger(MaterialProcessingService.class);

    // Fewer non-space characters than this in the whole PDF = probably a scanned image
    private static final int MIN_TEXT_CHARACTERS = 100;

    private final StudyMaterialRepository materialRepository;
    private final MaterialChunkRepository chunkRepository;
    private final FileStorageService fileStorageService;
    private final EmbeddingClient embeddingClient;
    private final MaterialIndexWriter indexWriter;
    private final int chunkWords;
    private final int overlapWords;

    public MaterialProcessingService(StudyMaterialRepository materialRepository,
                                     MaterialChunkRepository chunkRepository,
                                     FileStorageService fileStorageService,
                                     EmbeddingClient embeddingClient,
                                     MaterialIndexWriter indexWriter,
                                     @Value("${app.chunk.words:150}") int chunkWords,
                                     @Value("${app.chunk.overlap-words:30}") int overlapWords) {
        this.materialRepository = materialRepository;
        this.chunkRepository = chunkRepository;
        this.fileStorageService = fileStorageService;
        this.embeddingClient = embeddingClient;
        this.indexWriter = indexWriter;
        this.chunkWords = chunkWords;
        this.overlapWords = overlapWords;
    }

    public int getChunkWords() { return chunkWords; }
    public int getOverlapWords() { return overlapWords; }

    /**
     * Reads the PDF, splits it into chunks, gets an embedding for each chunk and saves everything.
     * Throws EmbeddingServiceException if the Python service cannot be used (nothing is changed then).
     */
    public ProcessingStatus process(Long materialId) {
        StudyMaterial material = materialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Study material not found"));

        // 1. Read the text, page by page
        List<PageText> pages;
        try {
            File file = fileStorageService.loadStudyMaterial(material.getStoredFilename()).getFile();
            pages = PdfTextExtractor.extractPages(file);
        } catch (IOException | RuntimeException e) {
            log.warn("Could not read study material {}", materialId, e);
            indexWriter.replaceChunks(materialId, List.of(), List.of(), "", ProcessingStatus.FAILED);
            return ProcessingStatus.FAILED;
        }

        // 2. Split into chunks (a scanned PDF has almost no text)
        int characters = pages.stream().mapToInt(page -> page.text().replaceAll("\\s+", "").length()).sum();
        List<TextChunk> chunks = (characters < MIN_TEXT_CHARACTERS)
                ? List.of()
                : TextChunker.chunk(pages, chunkWords, overlapWords);
        if (chunks.isEmpty()) {
            indexWriter.replaceChunks(materialId, List.of(), List.of(), "", ProcessingStatus.NEEDS_OCR);
            return ProcessingStatus.NEEDS_OCR;
        }

        // 3. Ask the Python service for the embeddings. The database is not touched yet.
        List<String> texts = chunks.stream().map(TextChunk::text).toList();
        EmbeddingClient.EmbeddingBatch batch = embeddingClient.embedAll(texts);

        // 4. Save chunks, embeddings and status in one transaction
        indexWriter.replaceChunks(materialId, chunks, batch.vectors(), batch.model(), ProcessingStatus.DONE);
        return ProcessingStatus.DONE;
    }

    public List<MaterialChunk> chunksOf(Long materialId) {
        return chunkRepository.findByMaterialIdOrderByChunkIndexAsc(materialId);
    }

    /** materialId -> number of chunks, built with a HashMap. */
    public Map<Long, Long> chunkCounts() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : chunkRepository.countGroupedByMaterial()) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }
}