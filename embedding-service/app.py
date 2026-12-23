"""Local embedding service for the VTU exam paper project.

Its only job: turn text into embeddings (lists of numbers) with all-MiniLM-L6-v2.
Spring Boot does everything else: chunking, storing, similarity and sorting.
"""
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from sentence_transformers import SentenceTransformer

MODEL_NAME = "all-MiniLM-L6-v2"

app = FastAPI(title="VTU embedding service")

# Loaded ONCE when the service starts, not on every request
model = SentenceTransformer(MODEL_NAME)


class TextRequest(BaseModel):
    text: str = Field(min_length=1, max_length=20000)


class BatchRequest(BaseModel):
    texts: list[str] = Field(min_length=1, max_length=64)


@app.get("/health")
def health():
    return {
        "status": "ok",
        "model": MODEL_NAME,
        "dimension": model.get_sentence_embedding_dimension(),
        "maxSeqLength": model.max_seq_length,
    }


@app.post("/embed")
def embed(request: TextRequest):
    if not request.text.strip():
        raise HTTPException(status_code=422, detail="text must not be blank")
    vector = model.encode(request.text)
    return {"model": MODEL_NAME, "embedding": vector.tolist()}


@app.post("/embed-batch")
def embed_batch(request: BatchRequest):
    if any(not text.strip() for text in request.texts):
        raise HTTPException(status_code=422, detail="texts must not contain blank items")
    vectors = model.encode(request.texts, batch_size=16)
    return {"model": MODEL_NAME, "embeddings": [vector.tolist() for vector in vectors]}