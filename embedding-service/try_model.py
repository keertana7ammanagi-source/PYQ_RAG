from sentence_transformers import SentenceTransformer, util

model = SentenceTransformer("all-MiniLM-L6-v2")
sentences = [
    "What are the advantages of normalization in a database?",
    "Normalization reduces data redundancy and improves integrity.",
    "The TCP three-way handshake establishes a connection.",
]
embeddings = model.encode(sentences)

print("question vs normalization notes:", round(float(util.cos_sim(embeddings[0], embeddings[1])), 3))
print("question vs TCP text           :", round(float(util.cos_sim(embeddings[0], embeddings[2])), 3))