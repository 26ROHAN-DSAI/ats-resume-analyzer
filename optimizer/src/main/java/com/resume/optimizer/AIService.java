package com.resume.optimizer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class AIService {

    @Value("${huggingface.api.key}")
    private String apiKey;

    private final WebClient webClient;

    public AIService() {
        this.webClient = WebClient.builder()
                .baseUrl("https://api-inference.huggingface.co/models/google/flan-t5-base")
                .build();
    }

    public String rewriteResume(String resumeText, String jd) {

        try {

            String prompt = "Rewrite this resume to better match the job description.\n\nResume:\n"
                    + resumeText + "\n\nJob Description:\n" + jd;

            Map<String, String> requestBody = Map.of(
                    "inputs", prompt
            );

            String response = webClient.post()
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return response;

        } catch (Exception e) {
            e.printStackTrace();
            return "AI rewrite failed.";
        }
    }
}