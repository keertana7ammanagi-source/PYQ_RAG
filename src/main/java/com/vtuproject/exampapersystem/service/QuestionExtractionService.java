package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.model.ApprovalStatus;
import com.vtuproject.exampapersystem.model.ExtractedQuestion;
import com.vtuproject.exampapersystem.model.ExtractionStatus;
import com.vtuproject.exampapersystem.model.QuestionPaper;
import com.vtuproject.exampapersystem.repository.ExtractedQuestionRepository;
import com.vtuproject.exampapersystem.repository.QuestionPaperRepository;
import com.vtuproject.exampapersystem.util.PageText;
import com.vtuproject.exampapersystem.util.ParsedQuestion;
import com.vtuproject.exampapersystem.util.PdfTextExtractor;
import com.vtuproject.exampapersystem.util.QuestionSegmenter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuestionExtractionService {

    private static final Logger log = LoggerFactory.getLogger(QuestionExtractionService.class);

    // Fewer non-space characters than this in the whole PDF = probably a scanned image
    private static final int MIN_TEXT_CHARACTERS = 100;

    private final QuestionPaperRepository paperRepository;
    private final ExtractedQuestionRepository questionRepository;
    private final FileStorageService fileStorageService;

    public QuestionExtractionService(QuestionPaperRepository paperRepository,
                                     ExtractedQuestionRepository questionRepository,
                                     FileStorageService fileStorageService) {
        this.paperRepository = paperRepository;
        this.questionRepository = questionRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public ExtractionStatus extract(Long paperId) {
        QuestionPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("Paper not found"));
        if (paper.getApprovalStatus() != ApprovalStatus.APPROVED) {
            throw new IllegalStateException("Only approved papers can be analysed");
        }

        questionRepository.deleteByPaperId(paperId);   // makes re-extraction safe

        List<ParsedQuestion> parsed = List.of();
        ExtractionStatus status;
        try {
            List<PageText> pages = readPages(paper);
            int characters = pages.stream()
                    .mapToInt(p -> p.text().replaceAll("\\s+", "").length())
                    .sum();

            if (characters < MIN_TEXT_CHARACTERS) {
                status = ExtractionStatus.NEEDS_OCR;
            } else {
                parsed = QuestionSegmenter.segment(pages, paper.getSubject().getSubjectCode());
                status = parsed.isEmpty() ? ExtractionStatus.NO_QUESTIONS : ExtractionStatus.DONE;
            }
        } catch (IOException | RuntimeException e) {
            log.warn("Extraction failed for paper {}", paperId, e);
            status = ExtractionStatus.FAILED;
        }

        List<ExtractedQuestion> entities = new ArrayList<>();
        for (ParsedQuestion q : parsed) {
            ExtractedQuestion entity = new ExtractedQuestion();
            entity.setPaper(paper);
            entity.setSequenceNo(q.sequenceNo());
            entity.setQuestionLabel(q.label());
            entity.setModuleNumber(q.moduleNumber());
            entity.setMarks(q.marks());
            entity.setPageNumber(q.pageNumber());
            entity.setQuestionText(q.text());
            entities.add(entity);
        }
        questionRepository.saveAll(entities);

        paper.setExtractionStatus(status);
        paperRepository.save(paper);
        return status;
    }

    public List<ExtractedQuestion> questionsOf(Long paperId) {
        return questionRepository.findByPaperIdOrderBySequenceNoAsc(paperId);
    }

    /** paperId -> number of extracted questions, built with a HashMap. */
    public Map<Long, Long> questionCounts() {
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : questionRepository.countGroupedByPaper()) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        return counts;
    }

    /** The text exactly as PDFBox reads it. Used to debug bad question splitting. */
    public String rawText(Long paperId) throws IOException {
        QuestionPaper paper = paperRepository.findById(paperId)
                .orElseThrow(() -> new IllegalArgumentException("Paper not found"));
        StringBuilder sb = new StringBuilder();
        for (PageText page : readPages(paper)) {
            sb.append("===== Page ").append(page.pageNumber()).append(" =====\n");
            sb.append(page.text()).append("\n");
        }
        return sb.toString();
    }

    private List<PageText> readPages(QuestionPaper paper) throws IOException {
        File file = fileStorageService.loadQuestionPaper(paper.getStoredFilename()).getFile();
        return PdfTextExtractor.extractPages(file);
    }
}