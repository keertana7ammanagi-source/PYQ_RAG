package com.vtuproject.exampapersystem.model;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(
    name = "material_chunks",
    indexes = @Index(name = "idx_chunk_material", columnList = "material_id")
)
public class MaterialChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "material_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private StudyMaterial material;

    // Order of the chunk inside the document: 0, 1, 2...
    @Column(nullable = false)
    private int chunkIndex;

    // Page of the first and of the last word of the chunk
    @Column(nullable = false)
    private int pageStart;

    @Column(nullable = false)
    private int pageEnd;

    @Column(nullable = false)
    private int wordCount;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String chunkText;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudyMaterial getMaterial() { return material; }
    public void setMaterial(StudyMaterial material) { this.material = material; }

    public int getChunkIndex() { return chunkIndex; }
    public void setChunkIndex(int chunkIndex) { this.chunkIndex = chunkIndex; }

    public int getPageStart() { return pageStart; }
    public void setPageStart(int pageStart) { this.pageStart = pageStart; }

    public int getPageEnd() { return pageEnd; }
    public void setPageEnd(int pageEnd) { this.pageEnd = pageEnd; }

    public int getWordCount() { return wordCount; }
    public void setWordCount(int wordCount) { this.wordCount = wordCount; }

    public String getChunkText() { return chunkText; }
    public void setChunkText(String chunkText) { this.chunkText = chunkText; }
}