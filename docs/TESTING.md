# Test Report

Tester: ______   Date: ______   Version/commit: ______

## 1. Automated unit tests

Run: `.\mvnw.cmd clean test "-Dtest=*Test"`

| Test class | Tests | What it checks |
|---|---|---|
| SubjectCodeValidatorTest | 2 | Subject code format (regular expression) |
| QuestionSegmenterTest | 10 | Splitting real paper layouts into questions, marks, modules, pages |
| TextPreprocessorTest | 5 | Stop words, plural trimming, tokenizing |
| QuestionAnalysisTest | 6 | TF-IDF, cosine similarity, grouping, counting papers once |
| ChartBuilderTest | 5 | Chart data and label shortening |
| PdfUploadValidatorTest | 6 | PDF type, content, page count, fingerprint |
| TextChunkerTest | 6 | Overlapping chunks, page tracking, hyphen joining |
| EmbeddingCodecTest | 4 | Storing embeddings as bytes |
| VectorSimilarityTest | 7 | Cosine similarity on embeddings |
| SemanticRankerTest | 4 | Sorting by score, minimum score, limit |
| PasswordRulesTest | 6 | Password length, content and byte limit |
| **Total** | **61** | Result: ____ passed, ____ failed |

## 2. Manual functional tests

Each milestone had a numbered checklist. Record the result of each here.

| Area | Checks | Result |
|---|---|---|
| Login, registration, roles (M1) | 10 | |
| Schemes, branches, semesters, subjects (M2) | 10 | |
| Question paper upload and validation (M3) | 13 | |
| Approval, search, secure download (M4) | 14 | |
| Question extraction (M5) | 9 | |
| Frequent questions analysis (M6) | 12 | |
| Student insights and charts (M7) | 10 | |
| Study material upload (M8) | 16 | |
| Chunking and embeddings (M9) | 10 | |
| Semantic search (M10) | 12 | |

## 3. Security tests

Run the security checklist (S1 to S13) and record each result.

| ID | Test | Result |
|---|---|---|
| S1 | Logged-out user is sent to the login page | |
| S2 | Student cannot open admin pages (403 page) | |
| S3 | Student cannot open a pending paper's file (404 page) | |
| S4 | Students only see their own uploads and search history | |
| S5 | Passwords are stored as BCrypt hashes | |
| S6 | Fake, oversized and non-PDF uploads are rejected | |
| S7 | A form without its CSRF token is rejected | |
| S8 | HTML typed into a name is shown as text, not run | |
| S9 | SQL text typed into a search is harmless | |
| S10 | A bad id in a URL gives a friendly error | |
| S11 | No secrets are tracked by Git | |
| S12 | The old admin password no longer works after a change | |
| S13 | After logout, the Back button does not show private pages | |

## 4. Known limitations

See the Limitations section of the README.