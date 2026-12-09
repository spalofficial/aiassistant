package com.souvik.aiassistant.controller;


import java.net.URI;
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
    private final String accountId;
    private final String apiToken;
    private final String imageModel;

    public AIImageController(
            @Value("${cloudflare.account-id}") String accountId,
            @Value("${cloudflare.api-token}") String apiToken,
            @Value("${cloudflare.image.model}") String imageModel,
            RestClient.Builder builder) {

        this.accountId = accountId;
        this.apiToken = apiToken;
        this.imageModel = imageModel;

        this.restClient = builder
                .baseUrl("https://api.cloudflare.com/client/v4")
                .build();
    }

    @GetMapping
    public String genImage(@RequestParam String text) {

        JsonNode response = restClient.post()
        		.uri(URI.create(
        			    "https://api.cloudflare.com/client/v4/accounts/"
        			    + accountId
        			    + "/ai/run/"
        			    + imageModel
        			))
                .header("Authorization", "Bearer " + apiToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "prompt", text
                ))
                .retrieve()
                .body(JsonNode.class);

        String image = response.path("result")
                .path("image")
                .asText();

        return "data:image/jpeg;base64," + image;
    }
}
