package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.model.ChunkEmbedding;
import com.vtuproject.exampapersystem.model.MaterialChunk;
import com.vtuproject.exampapersystem.model.ProcessingStatus;
import com.vtuproject.exampapersystem.model.StudyMaterial;
import com.vtuproject.exampapersystem.repository.ChunkEmbeddingRepository;
import com.vtuproject.exampapersystem.repository.MaterialChunkRepository;
import com.vtuproject.exampapersystem.repository.StudyMaterialRepository;
import com.vtuproject.exampapersystem.util.EmbeddingCodec;
import com.vtuproject.exampapersystem.util.TextChunk;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MaterialIndexWriter {

    private final StudyMaterialRepository materialRepository;
    private final MaterialChunkRepository chunkRepository;
    private final ChunkEmbeddingRepository embeddingRepository;

    public MaterialIndexWriter(StudyMaterialRepository materialRepository,
                               MaterialChunkRepository chunkRepository,
                               ChunkEmbeddingRepository embeddingRepository) {
        this.materialRepository = materialRepository;
        this.chunkRepository = chunkRepository;
        this.embeddingRepository = embeddingRepository;
    }

    /** Replaces everything stored for this material. Pass empty lists to just set a status. */
    @Transactional
    public void replaceChunks(Long materialId, List<TextChunk> chunks, List<float[]> vectors,
                              String modelName, ProcessingStatus status) {
        StudyMaterial material = materialRepository.findById(materialId)
                .orElseThrow(() -> new IllegalArgumentException("Study material not found"));

        chunkRepository.deleteByMaterialId(materialId);   // makes re-processing safe

        List<MaterialChunk> chunkEntities = new ArrayList<>();
        for (TextChunk chunk : chunks) {
            MaterialChunk entity = new MaterialChunk();
            entity.setMaterial(material);
            entity.setChunkIndex(chunk.chunkIndex());
            entity.setPageStart(chunk.pageStart());
            entity.setPageEnd(chunk.pageEnd());
            entity.setWordCount(chunk.wordCount());
            entity.setChunkText(chunk.text());
            chunkEntities.add(entity);
        }
        chunkRepository.saveAll(chunkEntities);

        List<ChunkEmbedding> embeddings = new ArrayList<>();
        for (int i = 0; i < chunkEntities.size(); i++) {
            ChunkEmbedding embedding = new ChunkEmbedding();
            embedding.setChunk(chunkEntities.get(i));
            embedding.setModelName(modelName);
            embedding.setDimension(vectors.get(i).length);
            embedding.setEmbeddingBytes(EmbeddingCodec.toBytes(vectors.get(i)));
            embeddings.add(embedding);
        }
        embeddingRepository.saveAll(embeddings);

        material.setProcessingStatus(status);
        materialRepository.save(material);
    }
}