package com.souvik.aiassistant.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import tools.jackson.databind.JsonNode;




@RestController
@RequestMapping("api/image")
public class AIImageController {
	

    private final RestClient restClient;
    private final String apiKey;
    private final String imageModel;

    public AIImageController(
            @Value("${spring.ai.openai.api-key}") String apiKey,
            @Value("${openrouter.image.model}") String imageModel,
            RestClient.Builder builder) {

        this.apiKey = apiKey;
        this.imageModel = imageModel;

        this.restClient = builder
                .baseUrl("https://openrouter.ai/api/v1")
                .build();
    }

    @GetMapping
    public String genImage(@RequestParam String text) {

        JsonNode response = restClient.post()
                .uri("/images")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "model", imageModel,
                        "prompt", text,
                        "response_format", "url"
                ))
                .retrieve()
                .body(JsonNode.class);

        return response.path("data")
                .path(0)
                .path("url")
                .asText();
    }
}
