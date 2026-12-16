package com.vtuproject.exampapersystem.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class QuestionSegmenter {

    // Bloom levels such as "L2" or "L1,L2,L3"
    private static final String LEVELS = "L[1-6](?:\\s*,\\s*L[1-6])*";
    // Course outcomes such as "CO1", "1" or "2, 3"
    private static final String COS = "(?:CO?\\s*)?[1-9](?:\\s*,\\s*(?:CO?\\s*)?[1-9])*";

    // "Q.01 a. text", "Q.01 a text", "Q. 03 a text", "Q.01 a" (text on the next lines)
    private static final Pattern Q_MAIN_AND_SUB = Pattern.compile(
            "^Q\\.?\\s*0?(\\d{1,2})\\s*[.)]?\\s*([a-zA-Z])\\s*[.)]?(?:\\s+(.*))?$",
            Pattern.CASE_INSENSITIVE);

    // "1 a) text", "1. a. text"  (no Q: the dot or bracket after the letter is required)
    private static final Pattern PLAIN_MAIN_AND_SUB = Pattern.compile(
            "^0?(\\d{1,2})\\s*[.)]?\\s*([a-zA-Z])\\s*[.)](?:\\s+(.*))?$");

    // "Q.05" alone on a line (the sub-part starts on the next line)
    private static final Pattern MAIN_ONLY = Pattern.compile(
            "^Q\\.?\\s*0?(\\d{1,2})\\s*[.):]?\\s*$", Pattern.CASE_INSENSITIVE);

    // "b. text" or "b) text"
    private static final Pattern SUB_WITH_DELIMITER = Pattern.compile(
            "^([a-zA-Z])\\s*[.)](?:\\s+(.*))?$");

    // "b text", or just "b" on its own line (lowercase letter)
    private static final Pattern SUB_PLAIN = Pattern.compile("^([a-z])(?:\\s+(.*))?$");

    // "Module-1", "Module -1", "Module \u2013 3 M L C", "Module-1 Taxonomy COs Marks"
    private static final Pattern MODULE = Pattern.compile(
            "^Module\\s*[-\u2013\u2014:.]?\\s*(\\d)\\b.*$", Pattern.CASE_INSENSITIVE);

    // "(10 Marks)" or "[06 Marks]"
    private static final Pattern MARKS = Pattern.compile(
            "[\\(\\[]\\s*(\\d{1,2})\\s*Marks?\\s*[\\)\\]]", Pattern.CASE_INSENSITIVE);

    // Table columns at the end of a line.
    // Level, outcome, marks:  "L1 CO1 10", "L2 3 10", "L1,L2 1, 2 7"
    private static final Pattern TAIL_LEVEL_CO_MARKS = Pattern.compile(
            "\\b" + LEVELS + "\\s+" + COS + "\\s+(\\d{1,3})\\s*$", Pattern.CASE_INSENSITIVE);
    // Marks, level, outcome:  "10 L2 CO1"
    private static final Pattern TAIL_MARKS_LEVEL_CO = Pattern.compile(
            "\\b(\\d{1,3})\\s+" + LEVELS + "\\s+" + COS + "\\s*$", Pattern.CASE_INSENSITIVE);

    private static final Pattern PAGE_NUMBER = Pattern.compile(
            "^(page\\s*)?\\d{1,3}(\\s*of\\s*\\d{1,3})?$", Pattern.CASE_INSENSITIVE);

    private static final Pattern DECORATION = Pattern.compile("^[\\s*_=.\\-]{3,}$");

    private static final Pattern USN_LINE = Pattern.compile("^usn\\b.*", Pattern.CASE_INSENSITIVE);

    private static final String[] BOILERPLATE = {
            "important note", "revealing of identification", "appeal to evaluator",
            "compulsorily draw", "diagonal cross lines", "treated as malpractice",
            "max. marks", "max marks", "max.marks",
            "taxonomy level: indicate", "desirable to indicate the cos",
            "attained by every bit of questions"
    };

    private static final int MIN_QUESTION_LENGTH = 15;

    private QuestionSegmenter() { }

    // A question while we are still collecting its lines
    private static final class Draft {
        int main;
        char sub;
        Integer module;
        int page;
        Integer marks;
        final StringBuilder text = new StringBuilder();
    }

    // A recognised question start: question number, sub-part letter, and the text after it (may be null)
    private record Start(int main, char sub, String text) { }

    public static List<ParsedQuestion> segment(List<PageText> pages, String subjectCode) {
        List<Draft> drafts = new ArrayList<>();
        Draft current = null;
        boolean started = false;
        int main = 0;
        char lastSub = 0;
        Integer module = null;

        for (PageText page : pages) {
            for (String rawLine : page.text().split("\\R")) {
                String line = normalise(rawLine);
                if (line.isEmpty() || isNoise(line, subjectCode)) {
                    continue;
                }

                Matcher moduleMatcher = MODULE.matcher(line);
                if (moduleMatcher.matches()) {
                    module = Integer.parseInt(moduleMatcher.group(1));
                    started = true;
                    current = null;
                    continue;
                }

                if (line.equalsIgnoreCase("OR")) {
                    continue;
                }

                // Marks columns at the end of the line: read them, then remove them from the text
                Integer lineMarks = null;
                Matcher tail = TAIL_LEVEL_CO_MARKS.matcher(line);
                if (tail.find()) {
                    lineMarks = Integer.parseInt(tail.group(1));
                    line = line.substring(0, tail.start()).trim();
                } else {
                    tail = TAIL_MARKS_LEVEL_CO.matcher(line);
                    if (tail.find()) {
                        lineMarks = Integer.parseInt(tail.group(1));
                        line = line.substring(0, tail.start()).trim();
                    }
                }

                if (line.isEmpty()) {
                    // The line held only the marks columns, e.g. "L2 CO1 10"
                    if (lineMarks != null && current != null) {
                        current.marks = lineMarks;
                    }
                    continue;
                }

                Start mainAndSub = matchMainAndSub(line);
                Integer mainOnly = (mainAndSub == null) ? matchMainOnly(line) : null;
                Start subOnly = (mainAndSub == null && mainOnly == null && started)
                        ? matchSubOnly(line, main, lastSub) : null;

                if (mainAndSub != null) {
                    main = mainAndSub.main();
                    lastSub = mainAndSub.sub();
                    current = newDraft(drafts, main, lastSub, module, page.pageNumber());
                    append(current, mainAndSub.text());
                    started = true;
                } else if (mainOnly != null) {
                    main = mainOnly;
                    lastSub = 0;
                    current = null;
                    started = true;
                } else if (!started) {
                    continue;   // still in the paper header
                } else if (subOnly != null) {
                    lastSub = subOnly.sub();
                    current = newDraft(drafts, main, lastSub, module, page.pageNumber());
                    append(current, subOnly.text());
                } else if (current != null) {
                    append(current, line);   // continuation of the current question
                }

                if (lineMarks != null && current != null) {
                    current.marks = lineMarks;
                }
            }
        }
        return finish(drafts);
    }

    private static List<ParsedQuestion> finish(List<Draft> drafts) {
        List<ParsedQuestion> result = new ArrayList<>();
        int sequence = 0;

        for (Draft draft : drafts) {
            String text = draft.text.toString();

            // Marks written inside the text as "(10 Marks)" are used only if no marks column was found
            Integer inlineMarks = null;
            Matcher marksMatcher = MARKS.matcher(text);
            while (marksMatcher.find()) {
                inlineMarks = Integer.parseInt(marksMatcher.group(1));
            }
            Integer marks = (draft.marks != null) ? draft.marks : inlineMarks;
            text = MARKS.matcher(text).replaceAll(" ").replaceAll("\\s+", " ").trim();

            if (text.length() < MIN_QUESTION_LENGTH) {
                continue;   // too short, probably noise
            }
            sequence++;
            String label = draft.main + String.valueOf(draft.sub);
            result.add(new ParsedQuestion(sequence, label, draft.module, marks, draft.page, text));
        }
        return result;
    }

    private static Start matchMainAndSub(String line) {
        Matcher m = Q_MAIN_AND_SUB.matcher(line);
        if (!m.matches()) {
            m = PLAIN_MAIN_AND_SUB.matcher(line);
        }
        if (!m.matches()) {
            return null;
        }
        return new Start(Integer.parseInt(m.group(1)),
                Character.toLowerCase(m.group(2).charAt(0)),
                m.group(3));
    }

    private static Integer matchMainOnly(String line) {
        Matcher m = MAIN_ONLY.matcher(line);
        return m.matches() ? Integer.valueOf(m.group(1)) : null;
    }

    // A sub-part line is accepted only if its letter is the NEXT expected one (a, then b, then c...).
    // This stops lines such as "e.g. ..." or an inner list "a. b. c." from being taken as questions.
    private static Start matchSubOnly(String line, int main, char lastSub) {
        if (main == 0) {
            return null;
        }
        char expected = (lastSub == 0) ? 'a' : (char) (lastSub + 1);

        Matcher m = SUB_WITH_DELIMITER.matcher(line);
        if (m.matches()) {
            char letter = Character.toLowerCase(m.group(1).charAt(0));
            return letter == expected ? new Start(main, letter, m.group(2)) : null;
        }
        m = SUB_PLAIN.matcher(line);
        if (m.matches()) {
            char letter = m.group(1).charAt(0);
            return letter == expected ? new Start(main, letter, m.group(2)) : null;
        }
        return null;
    }

    private static Draft newDraft(List<Draft> drafts, int main, char sub, Integer module, int page) {
        Draft draft = new Draft();
        draft.main = main;
        draft.sub = sub;
        draft.module = module;
        draft.page = page;
        drafts.add(draft);
        return draft;
    }

    private static void append(Draft draft, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        String piece = text.trim();
        StringBuilder sb = draft.text;
        if (sb.length() > 0) {
            char last = sb.charAt(sb.length() - 1);
            char first = piece.charAt(0);
            if (last == '-' && Character.isLowerCase(first)) {
                sb.setLength(sb.length() - 1);   // "con-" + "quer" -> "conquer"
            } else if (last != '-' || !Character.isDigit(first)) {
                sb.append(' ');                  // normal case: a space between lines
            }
            // else: "Divisor-" + "1011." -> "Divisor-1011." (keep the hyphen, no space)
        }
        sb.append(piece);
    }

    // Turns every kind of space (including non-breaking and zero-width ones) into one normal space
    private static String normalise(String raw) {
        return raw.replaceAll("[\\p{Z}\\s\\u200B\\u200C\\u200D\\uFEFF]+", " ").trim();
    }

    private static boolean isNoise(String line, String subjectCode) {
        if (DECORATION.matcher(line).matches()
                || PAGE_NUMBER.matcher(line).matches()
                || USN_LINE.matcher(line).matches()) {
            return true;
        }
        if (subjectCode != null && line.equalsIgnoreCase(subjectCode.trim())) {
            return true;
        }
        String lower = line.toLowerCase();
        for (String key : BOILERPLATE) {
            if (lower.contains(key)) {
                return true;
            }
        }
        return false;
    }
}