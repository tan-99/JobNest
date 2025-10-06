package com.shailendra.spring_ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import io.netty.handler.ssl.SslContextBuilder;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import javax.annotation.PostConstruct;
import javax.net.ssl.SSLException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GeminiService {

    private WebClient webClient;

    private final String geminiApiKey = "AIzaSyA8Bv-Qbsx1IHZxLHsvMLnNmGm6T1k6EF0";

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void init() {
        HttpClient httpClient = HttpClient.create()
                .secure(t -> {
                    try {
                        t.sslContext(SslContextBuilder.forClient()
                                .trustManager(InsecureTrustManagerFactory.INSTANCE).build());
                    } catch (SSLException e) {
                        throw new RuntimeException(e);
                    }
                });

        this.webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
    }

    public Mono<String> getGeminiResponse(String prompt) {
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.7,
                        "candidateCount", 1,
                        "maxOutputTokens", 1024
                )
        );

        return webClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/v1beta/models/gemini-2.0-flash:generateContent")
                        .queryParam("key", geminiApiKey)
                        .build())
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .map(responseString -> {
                    try {
                        JsonNode json = objectMapper.readTree(responseString);
                        return json
                                .path("candidates")
                                .get(0)
                                .path("content")
                                .path("parts")
                                .get(0)
                                .path("text")
                                .asText()
                                .trim();
                    } catch (Exception e) {
                        e.printStackTrace();
                        return "Error parsing response";
                    }
                });
    }

    // Extract text from file (PDF only for now)
    public String extractTextFromFile(MultipartFile file) throws Exception {
        String filename = file.getOriginalFilename().toLowerCase();
        if (filename.endsWith(".pdf")) {
            try (InputStream is = file.getInputStream()) {
                org.apache.pdfbox.pdmodel.PDDocument document = org.apache.pdfbox.pdmodel.PDDocument.load(is);
                org.apache.pdfbox.text.PDFTextStripper pdfStripper = new org.apache.pdfbox.text.PDFTextStripper();
                String text = pdfStripper.getText(document);
                document.close();
                return text;
            }
        }
        throw new UnsupportedOperationException("Only PDF resumes supported for now");
    }

    // Fetch jobs from Muse API pages 1 to 25 reactively, then aggregate
    public Mono<String> getJobsSummaryFromMuse() {
        WebClient museClient = WebClient.create("https://www.themuse.com/api/public/jobs");

        return Flux.range(1, 25)
                .flatMap(page -> museClient.get()
                        .uri(uriBuilder -> uriBuilder.queryParam("page", page).build())
                        .retrieve()
                        .bodyToMono(String.class)
                )
                .collectList()
                .map(pagesJsonList -> {
                    StringBuilder jobsSummary = new StringBuilder();
                    for (String pageJson : pagesJsonList) {
                        try {
                            JsonNode root = objectMapper.readTree(pageJson);
                            JsonNode results = root.path("results");
                            if (results.isArray()) {
                                for (JsonNode job : results) {
                                    String title = job.path("name").asText("");
                                    String location = "";
                                    if (job.has("locations") && job.path("locations").isArray() && job.path("locations").size() > 0) {
                                        location = job.path("locations").get(0).path("name").asText("");
                                    }
                                    String shortDesc = job.path("contents").asText("");
                                    if (shortDesc.length() > 200) {
                                        shortDesc = shortDesc.substring(0, 200) + "..."; // limit length
                                    }
                                    jobsSummary.append("Job: ").append(title)
                                            .append(", Location: ").append(location)
                                            .append("\nDescription: ").append(shortDesc)
                                            .append("\n\n");
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    return jobsSummary.toString();
                });
    }

    // Main method to process resume, extract skills, get jobs from Muse API, then send prompt to Gemini
    public Mono<String> processResume(MultipartFile file) {
        try {
            String resumeText = extractTextFromFile(file);
            System.out.println("Extracted Resume Text: " + resumeText);

            String skillExtractionPrompt = "Extract a comma-separated list of relevant skills and job titles from the following resume text:\n\n" + resumeText;

            return getGeminiResponse(skillExtractionPrompt)
                    .flatMap(skillsString -> {
                        System.out.println("Parsed skills from Gemini: " + skillsString);

                        // Get Muse jobs summary (all 25 pages)
                        return getJobsSummaryFromMuse()
                                .flatMap(jobsSummary -> {
                                    String fullPrompt = "Resume Summary:\n" + resumeText + "\n\n"
                                            + "Extracted Skills:\n" + skillsString + "\n\n"
                                            + "Available Jobs from Muse API:\n" + jobsSummary + "\n\n"
                                            + "Based on the resume and these jobs, recommend the best job matches.";

                                    return getGeminiResponse(fullPrompt);
                                });
                    });
        } catch (Exception e) {
            e.printStackTrace();
            return Mono.just("Error processing resume");
        }
    }
}
