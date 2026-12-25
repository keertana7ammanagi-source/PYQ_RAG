package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.dto.SearchHit;
import com.vtuproject.exampapersystem.dto.SearchOutcome;
import com.vtuproject.exampapersystem.model.ChunkEmbedding;
import com.vtuproject.exampapersystem.model.SearchHistory;
import com.vtuproject.exampapersystem.model.Subject;
import com.vtuproject.exampapersystem.model.User;
import com.vtuproject.exampapersystem.repository.ChunkEmbeddingRepository;
import com.vtuproject.exampapersystem.repository.SearchHistoryRepository;
import com.vtuproject.exampapersystem.repository.SubjectRepository;
import com.vtuproject.exampapersystem.util.EmbeddingCodec;
import com.vtuproject.exampapersystem.util.SemanticRanker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class SemanticSearchService {

    private static final int MAX_QUERY_LENGTH = 500;

    private final EmbeddingClient embeddingClient;
    private final ChunkEmbeddingRepository embeddingRepository;
    private final SubjectRepository subjectRepository;
    private final SearchHistoryRepository historyRepository;
    private final double minScore;
    private final int maxResults;

    public SemanticSearchService(EmbeddingClient embeddingClient,
                                 ChunkEmbeddingRepository embeddingRepository,
                                 SubjectRepository subjectRepository,
                                 SearchHistoryRepository historyRepository,
                                 @Value("${app.search.min-score:0.30}") double minScore,
                                 @Value("${app.search.max-results:5}") int maxResults) {
        this.embeddingClient = embeddingClient;
        this.embeddingRepository = embeddingRepository;
        this.subjectRepository = subjectRepository;
        this.historyRepository = historyRepository;
        this.minScore = minScore;
        this.maxResults = maxResults;
    }

    /** Subjects that have processed study material, in a stable order. */
    public List<Subject> searchableSubjects() {
        List<Subject> subjects = new ArrayList<>(embeddingRepository.findSearchableSubjects());
        subjects.sort(Comparator
                .comparing((Subject s) -> s.getScheme().getName(), Comparator.reverseOrder())
                .thenComparing(s -> s.getBranch().getCode())
                .thenComparingInt(s -> s.getSemester().getSemesterNumber())
                .thenComparing(Subject::getSubjectCode));
        return subjects;
    }

    public List<SearchHistory> recentSearches(Long userId) {
        return historyRepository.findTop10ByUserIdOrderBySearchedAtDesc(userId);
    }

    /**
     * Finds the chunks of one subject (and optionally one module) that are closest in meaning to the question.
     * Throws IllegalArgumentException for bad input, and EmbeddingServiceException if Python cannot be used.
     */
    public SearchOutcome search(User user, Long subjectId, Integer moduleNumber, String query) {
        String text = query == null ? "" : query.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Please type a question.");
        }
        if (text.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException("The question is too long (maximum " + MAX_QUERY_LENGTH + " characters).");
        }
        if (moduleNumber != null && (moduleNumber < 1 || moduleNumber > 5)) {
            throw new IllegalArgumentException("Module must be between 1 and 5.");
        }
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new IllegalArgumentException("Subject not found."));

        // 1. The question becomes numbers, using the same model as the stored chunks
        EmbeddingClient.EmbeddingResult question = embeddingClient.embedOne(text);

        // 2. The candidate chunks: this subject, made by the same model
        List<ChunkEmbedding> candidates =
                embeddingRepository.findForSearch(subjectId, question.model(), moduleNumber);

        // 3. Score every candidate, best first
        List<SemanticRanker.Scored<ChunkEmbedding>> scored = SemanticRanker.scoreAll(
                question.vector(), candidates, e -> EmbeddingCodec.fromBytes(e.getEmbeddingBytes()));
        Double best = scored.isEmpty() ? null : scored.get(0).score();

        // 4. Keep only the good ones
        List<SearchHit> hits = new ArrayList<>();
        for (SemanticRanker.Scored<ChunkEmbedding> entry : SemanticRanker.top(scored, minScore, maxResults)) {
            hits.add(new SearchHit(entry.item().getChunk(), entry.score()));
        }

        // 5. Remember the search for this student
        SearchHistory history = new SearchHistory();
        history.setUser(user);
        history.setSubject(subject);
        history.setModuleNumber(moduleNumber);
        history.setQueryText(text);
        history.setResultCount(hits.size());
        history.setTopScore(best);
        history.setSearchedAt(LocalDateTime.now());
        historyRepository.save(history);

        return new SearchOutcome(subject, text, moduleNumber, hits, scored.size(), best, minScore);
    }
}