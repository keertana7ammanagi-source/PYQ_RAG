package com.vtuproject.exampapersystem.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "chunk_embeddings")
public class ChunkEmbedding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // One embedding per chunk
    @OneToOne(optional = false)
    @JoinColumn(name = "chunk_id", unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private MaterialChunk chunk;

    @Column(nullable = false, length = 60)
    private String modelName;

    @Column(nullable = false)
    private int dimension;

    // 384 numbers x 4 bytes = 1536 bytes, written by EmbeddingCodec
    @Column(nullable = false, columnDefinition = "BLOB")
    private byte[] embeddingBytes;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public MaterialChunk getChunk() { return chunk; }
    public void setChunk(MaterialChunk chunk) { this.chunk = chunk; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public int getDimension() { return dimension; }
    public void setDimension(int dimension) { this.dimension = dimension; }

    public byte[] getEmbeddingBytes() { return embeddingBytes; }
    public void setEmbeddingBytes(byte[] embeddingBytes) { this.embeddingBytes = embeddingBytes; }
}