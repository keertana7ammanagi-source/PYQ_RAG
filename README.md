# Smart Exam Paper Collection and Retrieval System (VTU)

A web application for VTU students to upload, search and download previous-year question papers,
see historically frequent questions and topics, and search admin-uploaded study material by meaning.

**Important:** results show what appeared often in past papers. They are not predictions of future
exam questions. The study material search finds existing passages; it does not write answers.

## Features

- Student and admin accounts (Spring Security, BCrypt passwords)
- VTU schemes, branches, semesters and subjects, with a two-stage subject code check
  (format by regular expression, then existence in MySQL)
- Question paper upload (PDF validation, real file storage), admin approval, search and secure download
- Question extraction with PDFBox, then TF-IDF and cosine similarity to find repeated questions,
  with topic counts and Chart.js charts
- Admin upload of syllabus and study material PDFs
- Semantic search over study material with Sentence Transformers (all-MiniLM-L6-v2),
  showing the source document and page

## Technology

Java 21, Spring Boot 4, Spring MVC, Thymeleaf, Spring Data JPA, Spring Security, MySQL 8,
Apache PDFBox, Chart.js, Python (FastAPI + Sentence Transformers) for embeddings only, Maven.

## Setup

### 1. Install

JDK 21, MySQL 8, Python 3.12 or newer, Git. Maven is not needed (the project has `mvnw`).

### 2. Get the code

```powershell
git clone <repository-url>
cd <project-folder>
```

### 3. Create the database

Run in MySQL Workbench:

```sql
CREATE DATABASE exam_paper_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'examapp'@'localhost' IDENTIFIED BY 'choose-a-password';
GRANT ALL PRIVILEGES ON exam_paper_db.* TO 'examapp'@'localhost';
FLUSH PRIVILEGES;
```

### 4. Create `local.properties` in the project root

Copy `local.properties.example` to `local.properties` and fill it in. This file is never committed.

```properties
DB_PASSWORD=the-password-you-chose-above
ADMIN_PASSWORD=a-strong-admin-password
```

### 5. Start the embedding service (needed for study material search)

```powershell
cd embedding-service
python -m venv venv
.\venv\Scripts\Activate.ps1
pip install -r requirements.txt
uvicorn app:app --host 127.0.0.1 --port 8000
```

The first start downloads the model (about 90 MB). Check `http://127.0.0.1:8000/health`.

### 6. Start the application (in another terminal, in the project folder)

```powershell
.\mvnw.cmd spring-boot:run
```

Open `http://localhost:8080`. Log in as `admin@vtu.local` with the `ADMIN_PASSWORD` you chose,
then change it under **Change password**.

### 7. Add data

1. Admin: **Manage Subjects** and add the subjects you need (the database starts with schemes, branches and semesters only).
2. Upload question papers, approve them, then use **Question extraction**.
3. Upload study material, then use **Process study material** (the embedding service must be running).

Uploaded PDFs are stored in `uploads/` and are not part of the repository, and neither is the database.
Each developer has their own copy.

## Tests

```powershell
.\mvnw.cmd clean test "-Dtest=*Test"
```

61 unit tests cover validation, question splitting, TF-IDF, similarity, chunking, ranking and
password rules. See `docs/TESTING.md`.

## Project structure

```
src/main/java/com/vtuproject/exampapersystem/
  config/       security setup and data seeders
  controller/   web request handling (MVC)
  dto/          form and result objects
  model/        database entities
  repository/   database access (Spring Data JPA)
  service/      business logic
  util/         pure logic with unit tests (regex, TF-IDF, chunking, ranking)
src/main/resources/templates/   Thymeleaf pages
src/main/resources/static/      CSS and JavaScript
embedding-service/              Python service for embeddings
docs/                           test report
```

## Limitations

- Scanned PDFs are detected but not read (no OCR yet).
- Repeated questions are found by shared words (TF-IDF), so differently worded questions are not grouped.
- Question splitting uses pattern rules and may need adjusting for new paper layouts.
- Semantic search retrieves passages only, and its minimum score (0.30) must be tuned on real material.
- Processing study material runs while the page waits; large files take longer.
- Passwords are checked for length and content only: there is no login lockout, and HTTPS is not set up.
- Search results are compared in memory, which suits thousands of chunks, not millions.