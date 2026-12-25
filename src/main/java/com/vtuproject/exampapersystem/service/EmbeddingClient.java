package com.vtuproject.exampapersystem.service;

import com.vtuproject.exampapersystem.util.EmbeddingCodec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
public class EmbeddingClient {

    private static final int BATCH_SIZE = 16;

    // What we send to Python and what comes back (names match the JSON keys)
    public record BatchRequest(List<String> texts) { }
    public record BatchResponse(String model, List<List<Double>> embeddings) { }
    public record EmbedRequest(String text) { }
    public record EmbedResponse(String model, List<Double> embedding) { }
    public record HealthResponse(String status, String model, int dimension, int maxSeqLength) { }

    /** The embeddings of all texts, in the same order, plus the name of the model that made them. */
    public record EmbeddingBatch(String model, List<float[]> vectors) { }

    /** The embedding of one text, plus the name of the model that made it. */
    public record EmbeddingResult(String model, float[] vector) { }

    /** Used by the admin page to show whether the Python service is running. */
    public static class Health {
        private final boolean up;
        private final String model;
        private final int dimension;
        private final int maxSeqLength;
        private final String message;

        public Health(boolean up, String model, int dimension, int maxSeqLength, String message) {
            this.up = up;
            this.model = model;
            this.dimension = dimension;
            this.maxSeqLength = maxSeqLength;
            this.message = message;
        }

        public boolean isUp() { return up; }
        public String getModel() { return model; }
        public int getDimension() { return dimension; }
        public int getMaxSeqLength() { return maxSeqLength; }
        public String getMessage() { return message; }
    }

    private final RestClient restClient;
    private final String baseUrl;

    public EmbeddingClient(@Value("${app.embedding.url:http://127.0.0.1:8000}") String baseUrl) {
        this.baseUrl = baseUrl;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(180));
        this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public Health health() {
        try {
            HealthResponse response = restClient.get().uri("/health").retrieve().body(HealthResponse.class);
            if (response == null) {
                return new Health(false, "", 0, 0, "The embedding service gave no answer.");
            }
            return new Health(true, response.model(), response.dimension(), response.maxSeqLength(), "Running");
        } catch (RestClientException e) {
            return new Health(false, "", 0, 0, "Not running: nothing answered at " + baseUrl);
        }
    }

    /** Sends the texts in small batches. Throws EmbeddingServiceException if Python cannot be used. */
    public EmbeddingBatch embedAll(List<String> texts) {
        List<float[]> vectors = new ArrayList<>();
        String model = "";

        for (int start = 0; start < texts.size(); start += BATCH_SIZE) {
            List<String> batch = new ArrayList<>(texts.subList(start, Math.min(start + BATCH_SIZE, texts.size())));

            BatchResponse response;
            try {
                response = restClient.post()
                        .uri("/embed-batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(new BatchRequest(batch))
                        .retrieve()
                        .body(BatchResponse.class);
            } catch (RestClientException e) {
                throw new EmbeddingServiceException(
                        "The embedding service could not be used (is it running at " + baseUrl + "?).", e);
            }

            if (response == null || response.embeddings() == null
                    || response.embeddings().size() != batch.size()) {
                throw new EmbeddingServiceException("The embedding service gave an unexpected answer.");
            }
            model = response.model();
            for (List<Double> values : response.embeddings()) {
                if (values == null || values.isEmpty()) {
                    throw new EmbeddingServiceException("The embedding service returned an empty embedding.");
                }
                vectors.add(EmbeddingCodec.toFloats(values));
            }
        }
        return new EmbeddingBatch(model, vectors);
    }

    /** The embedding of a single text, such as a student's question. */
    public EmbeddingResult embedOne(String text) {
        EmbedResponse response;
        try {
            response = restClient.post()
                    .uri("/embed")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new EmbedRequest(text))
                    .retrieve()
                    .body(EmbedResponse.class);
        } catch (RestClientException e) {
            throw new EmbeddingServiceException(
                    "The embedding service could not be used (is it running at " + baseUrl + "?).", e);
        }

        if (response == null || response.embedding() == null || response.embedding().isEmpty()) {
            throw new EmbeddingServiceException("The embedding service gave an unexpected answer.");
        }
        return new EmbeddingResult(response.model(), EmbeddingCodec.toFloats(response.embedding()));
    }
}