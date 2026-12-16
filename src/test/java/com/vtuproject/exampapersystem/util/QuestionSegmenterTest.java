package com.vtuproject.exampapersystem.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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

    // Real layout: BCS502 (first paper). Marks come before the level and outcome.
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

    // Real layout: BCS515C. Level, outcome (a plain number) and marks come right after "Q.01 a",
    // and the question text starts on the next line.
    private static final String BCS515C_PAGE1 = String.join("\n",
            "BCS515C",
            "Model Question Paper-2 with effect from 2022(CBCS Scheme)",
            "USN",
            "Fifth Semester B. Tech Degree Examination",
            "UNIX System Programming",
            "TIME: 03 Hours Max.Marks:100",
            "Note: Answer any FIVE full questions, choosing at least ONE question from each MODULE",
            "*Bloom\u2019s COs",
            "Module-1 Taxonomy Marks",
            "Level",
            "Q.01 a L1 1 10",
            "With the example, explain the following commands. i)man ii)pwd iii)od",
            "iv) cal v)date",
            " b L2 1 10",
            "With a neat diagram, explain the kernel and shell relationship in UNIX",
            "operating System.",
            "OR",
            "Q.02 a L2 1 10",
            "Explain the salient features of Unix Operating System",
            "Module-3",
            "Q.05 a Explain the following functions with their prototypes and examples: L2 3 10",
            "i) mkdir() ii) rmdir() iii)fcntl()",
            " b L2 3 10",
            "Discuss the various UNIX system implementation.");

    // Real layout: BCS502 (second paper). Levels and outcomes are comma lists: "L1,L2 1, 2 7".
    private static final String BCS502B_PAGE1 = String.join("\n",
            "BCS502",
            "Model Question Paper-1 with effect from 2022-23 (CBCS Scheme)",
            "USN",
            "Fifth Semester B.E. Degree Examination",
            "Subject Title:Computer Networks",
            "TIME: 03 Hours Max. Marks: 100",
            "Note: 01. Answer any FIVE full questions, choosing at least ONE question from each MODULE.",
            "*Bloom\u2019s",
            "Module -1 Taxonomy COs Marks",
            "Level",
            "Q.01 a Describe the operation of connectionless packet-switched network",
            "L1,L2 1, 2 7",
            "with the help of neat diagram.",
            " b Describe TCP/IP reference model with diagram? L1,L2 1, 2 7",
            " c Compare OSI and TCP/IP Models. What are the reasons for OSI",
            "L1,L2 1, 2 6",
            "model to fail?",
            "OR",
            "Q. 03 a Solve using Cyclic Redundancy Check. Dataword:1001, Divisor-",
            "L1,L2,L3 2, 3 7",
            "1011.",
            "Q. 05 a Explain classful addressing system with a neat diagram. L1,L2,L3 2, 3 7",
            " b Show, how to form the least cost tree using Dijkstra Algorithm with",
            "L1,L2,L3 2, 3 7",
            "an example.",
            " c An ISP is granted the block 16.12.64.0/20. The ISP needs to allocate L1,L2,L3 2, 3 6",
            "addresses for 8 organizations, each with 256 addresses.",
            "a. Find the number and range of addresses in the ISP block.",
            "b. Find the range of addresses for each organization.",
            "c. Show the outline of the address distribution.",
            "Page 01 of 02");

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

    @Test
    void readsMarksColumnsThatComeBeforeTheQuestionText() {
        List<ParsedQuestion> questions =
                QuestionSegmenter.segment(List.of(new PageText(1, BCS515C_PAGE1)), "BCS515C");

        assertEquals(5, questions.size());

        ParsedQuestion first = questions.get(0);
        assertEquals("1a", first.label());
        assertEquals("With the example, explain the following commands. i)man ii)pwd iii)od iv) cal v)date",
                first.text());
        assertEquals(Integer.valueOf(10), first.marks());
        assertEquals(Integer.valueOf(1), first.moduleNumber());
        assertFalse(first.text().contains("L1"));

        assertEquals("1b", questions.get(1).label());
        assertEquals("With a neat diagram, explain the kernel and shell relationship in UNIX operating System.",
                questions.get(1).text());
        assertEquals(Integer.valueOf(10), questions.get(1).marks());

        assertEquals("2a", questions.get(2).label());
        assertEquals(Integer.valueOf(10), questions.get(2).marks());

        ParsedQuestion fifthA = questions.get(3);
        assertEquals("5a", fifthA.label());
        assertEquals("Explain the following functions with their prototypes and examples: i) mkdir() ii) rmdir() iii)fcntl()",
                fifthA.text());
        assertEquals(Integer.valueOf(3), fifthA.moduleNumber());

        assertEquals("5b", questions.get(4).label());
        assertEquals("Discuss the various UNIX system implementation.", questions.get(4).text());
    }

    @Test
    void readsCommaSeparatedLevelsAndOutcomesAndKeepsInnerLists() {
        List<ParsedQuestion> questions =
                QuestionSegmenter.segment(List.of(new PageText(1, BCS502B_PAGE1)), "BCS502");

        List<String> labels = questions.stream().map(ParsedQuestion::label).toList();
        assertEquals(List.of("1a", "1b", "1c", "3a", "5a", "5b", "5c"), labels);
        questions.forEach(q -> assertNotNull(q.marks()));

        assertEquals("Describe the operation of connectionless packet-switched network with the help of neat diagram.",
                questions.get(0).text());
        assertEquals(Integer.valueOf(7), questions.get(0).marks());
        assertEquals(Integer.valueOf(1), questions.get(0).moduleNumber());

        assertEquals("Describe TCP/IP reference model with diagram?", questions.get(1).text());
        assertEquals(Integer.valueOf(6), questions.get(2).marks());

        // A number after a line-ending hyphen keeps the hyphen
        assertEquals("Solve using Cyclic Redundancy Check. Dataword:1001, Divisor-1011.", questions.get(3).text());

        // The inner list a. b. c. stays inside question 5c
        ParsedQuestion fifthC = questions.get(6);
        assertEquals(Integer.valueOf(6), fifthC.marks());
        assertTrue(fifthC.text().startsWith("An ISP is granted the block"));
        assertTrue(fifthC.text().contains("b. Find the range of addresses for each organization."));
        assertFalse(fifthC.text().contains("L1,L2"));
    }
}