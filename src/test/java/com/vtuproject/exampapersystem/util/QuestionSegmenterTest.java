package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QuestionSegmenterTest {

    private static final String PAGE1 = String.join("\n",
            "USN",
            "BCS401",
            "Fourth Semester B.E. Degree Examination, June/July 2024",
            "Analysis and Design of Algorithms",
            "Time: 3 hrs. Max. Marks: 100",
            "Note: Answer any FIVE full questions, choosing ONE full question from each module.",
            "Module-1",
            "Q.01 a. Explain the asymptotic notations Big O, Omega and Theta with examples. (10 Marks)",
            "b. Write an algorithm for selection sort and",
            "analyse its time complexity. (10 Marks)",
            "OR",
            "Q.02 a. Define an algorithm. Explain the steps in designing and analysing an algorithm. (10 Marks)",
            "b. Explain the general plan for analysing recursive algorithms. (10 Marks)",
            "Module-2",
            "Q.03 a. Explain the divide and conquer technique with merge sort. (10 Marks)",
            "***** ");

    private static final String PAGE2 = String.join("\n",
            "Page 2 of 2",
            "BCS401",
            "Q.04 a. Explain the working of Dijkstra's algorithm with an example. (10 Marks)",
            "Important Note: 1. On completing your answers, compulsorily draw diagonal cross lines on the remaining blank pages.",
            "2. Any revealing of identification, appeal to evaluator and /or equations written eg, 42+8 = 50, will be treated as malpractice.");

    // Real layout: BCS501 model paper. Letter has no dot, marks are in table columns.
    private static final String BCS501_PAGE1 = String.join("\n",
            "BCS501",
            "Model Question Paper-1 with effect from 2022(CBCS Scheme)",
            "USN",
            "Fifth Semester B.E. Degree Examination",
            "Software Engineering and Project Management",
            "TIME: 03 Hours Max.Marks:100",
            "Note:1. Answer any FIVE full questions, choosing at least ONE question from each MODULE.",
            "*Bloom\u2019s",
            "Module-1 Taxonomy COs Marks",
            "Level",
            "Q.01 a Define process and explain generic process framework for software engineering. L1 CO1 10",
            " b Explain the different attributes are encountered in the vast majority of WebApps.",
            "L2 CO1 10",
            "OR",
            "Q.02 a Compare and contrast Waterfall model and spiral model L1 CO1 10",
            " b How can you develop an effective use case? Develop a UML use case diagram for",
            "L1 CO2 10",
            "home security function.",
            "Page 01 of 02");

    private static final String BCS501_PAGE2 = String.join("\n",
            "BCS501",
            "OR",
            "Q.10 a Explain Quality Management Systems with Principles of BSENISO",
            "L1 CO5 10",
            "9001:2000",
            " b List and Explain the Techniques to enhance Software Quality and Software",
            "L3 CO5 10",
            "Reliability.",
            "Bloom\u2019s Taxonomy Level: Indicate as L1, L2, L3, L4, etc. It is also desirable to indicate the COs and POs to be",
            "attained by every bit of questions.",
            "Page 02 of 02");

    // Real layout: BCS502. Marks come before the level and outcome.
    private static final String BCS502_PAGE1 = String.join("\n",
            "USN",
            "BCS502",
            "Computer Networks",
            "Time: 3 hrs. Max. Marks: 100",
            "Note: 1. Answer any FIVE full questions, choosing ONE full question from each module.",
            "2. M : Marks , L: Bloom\u2019s level , C: Course outcomes.",
            "Module \u2013 1 M L C",
            "Q.1 a. Define Data Communications.  Explain the characteristics and components 10 L2 CO1",
            "of Data communication with neat diagram.",
            " b. With neat diagram explain the Layers in the TCP /IP protocol suite.  10 L2 CO1",
            "OR",
            "Q.2 a. Explain in detail the guided and unguided Media transmission with suitable 12 L2 CO1",
            "diagram.",
            " b. Describe the working of Datagram network with suitable sketches 08 L2 CO1");

    @Test
    void splitsSubQuestionsAndReadsMarksAndModules() {
        List<ParsedQuestion> questions =
                QuestionSegmenter.segment(List.of(new PageText(1, PAGE1)), "BCS401");

        assertEquals(5, questions.size());
        assertEquals("1a", questions.get(0).label());
        assertEquals(Integer.valueOf(1), questions.get(0).moduleNumber());
        assertEquals(Integer.valueOf(10), questions.get(0).marks());
        assertEquals("Write an algorithm for selection sort and analyse its time complexity.",
                questions.get(1).text());
        assertEquals("3a", questions.get(4).label());
        assertEquals(Integer.valueOf(2), questions.get(4).moduleNumber());
    }

    @Test
    void ignoresBoilerplateAndKeepsPageNumbers() {
        List<ParsedQuestion> questions = QuestionSegmenter.segment(
                List.of(new PageText(1, PAGE1), new PageText(2, PAGE2)), "BCS401");

        assertEquals(6, questions.size());
        ParsedQuestion last = questions.get(5);
        assertEquals("4a", last.label());
        assertEquals(2, last.pageNumber());
        assertEquals(Integer.valueOf(2), last.moduleNumber());
        assertEquals("Explain the working of Dijkstra's algorithm with an example.", last.text());
        assertFalse(last.text().toLowerCase().contains("malpractice"));
    }

    @Test
    void joinsWordsSplitAcrossLines() {
        String text = String.join("\n",
                "Module-3",
                "Q.06 a. Explain the divide and con-",
                "quer technique with merge sort. (08 Marks)");
        List<ParsedQuestion> questions =
                QuestionSegmenter.segment(List.of(new PageText(1, text)), "BCS401");

        assertEquals(1, questions.size());
        assertEquals("Explain the divide and conquer technique with merge sort.", questions.get(0).text());
        assertEquals(Integer.valueOf(8), questions.get(0).marks());
    }

    @Test
    void handlesQuestionNumberOnItsOwnLine() {
        String text = String.join("\n",
                "Module-1",
                "Q.05",
                "a. Explain Floyd's algorithm for the all pairs shortest path problem. (10 Marks)",
                "b. Explain the knapsack problem using dynamic programming. (10 Marks)");
        List<ParsedQuestion> questions =
                QuestionSegmenter.segment(List.of(new PageText(1, text)), "BCS401");

        assertEquals(2, questions.size());
        assertEquals("5a", questions.get(0).label());
        assertEquals("5b", questions.get(1).label());
    }

    @Test
    void returnsNothingWhenThereAreNoQuestions() {
        List<ParsedQuestion> questions = QuestionSegmenter.segment(
                List.of(new PageText(1, "Just some text without any question numbers.")), "BCS401");
        assertTrue(questions.isEmpty());
    }

    @Test
    void readsLettersWithoutDotAndMarksColumnsOnTheirOwnLine() {
        List<ParsedQuestion> questions =
                QuestionSegmenter.segment(List.of(new PageText(1, BCS501_PAGE1)), "BCS501");

        assertEquals(4, questions.size());
        assertEquals("1a", questions.get(0).label());
        assertEquals("1b", questions.get(1).label());
        assertEquals("2a", questions.get(2).label());
        assertEquals("2b", questions.get(3).label());

        assertEquals("Define process and explain generic process framework for software engineering.",
                questions.get(0).text());
        assertEquals(Integer.valueOf(10), questions.get(0).marks());
        assertEquals(Integer.valueOf(1), questions.get(0).moduleNumber());

        assertEquals("Explain the different attributes are encountered in the vast majority of WebApps.",
                questions.get(1).text());
        assertEquals(Integer.valueOf(10), questions.get(1).marks());

        // The text that follows the "L1 CO2 10" line still belongs to the same question
        assertEquals("How can you develop an effective use case? Develop a UML use case diagram for home security function.",
                questions.get(3).text());
        assertEquals(Integer.valueOf(10), questions.get(3).marks());
        assertFalse(questions.get(3).text().contains("CO2"));
    }

    @Test
    void ignoresFooterNoteAfterTheLastQuestion() {
        List<ParsedQuestion> questions = QuestionSegmenter.segment(
                List.of(new PageText(1, BCS501_PAGE1), new PageText(2, BCS501_PAGE2)), "BCS501");

        assertEquals(6, questions.size());
        assertEquals("Explain Quality Management Systems with Principles of BSENISO 9001:2000",
                questions.get(4).text());
        assertEquals(2, questions.get(4).pageNumber());

        ParsedQuestion last = questions.get(5);
        assertEquals("10b", last.label());
        assertEquals("List and Explain the Techniques to enhance Software Quality and Software Reliability.",
                last.text());
        assertEquals(Integer.valueOf(10), last.marks());
        assertFalse(last.text().contains("Taxonomy"));
    }

    @Test
    void readsMarksThatComeBeforeLevelAndOutcome() {
        List<ParsedQuestion> questions =
                QuestionSegmenter.segment(List.of(new PageText(1, BCS502_PAGE1)), "BCS502");

        assertEquals(4, questions.size());
        assertEquals("Define Data Communications. Explain the characteristics and components of Data communication with neat diagram.",
                questions.get(0).text());
        assertEquals(Integer.valueOf(10), questions.get(0).marks());
        assertEquals(Integer.valueOf(10), questions.get(1).marks());
        assertEquals("Explain in detail the guided and unguided Media transmission with suitable diagram.",
                questions.get(2).text());
        assertEquals(Integer.valueOf(12), questions.get(2).marks());
        assertEquals(Integer.valueOf(8), questions.get(3).marks());
        assertEquals(Integer.valueOf(1), questions.get(3).moduleNumber());
    }
}