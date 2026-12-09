package com.souvik.aiassistant.controller;


import java.net.URI;
import java.util.Map;

import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("api/image")
public class AIImageController {

    private final RestClient restClient;
    private final String accountId;
    private final String apiToken;
    private final String imageModel;
    private final ChatClient chatClient;

    public AIImageController(
            @Value("${cloudflare.account-id}") String accountId,
            @Value("${cloudflare.api-token}") String apiToken,
            @Value("${cloudflare.image.model}") String imageModel,
            RestClient.Builder builder , ChatClient.Builder chatbuilder) {

        this.accountId = accountId;
        this.apiToken = apiToken;
        this.imageModel = imageModel;

        this.restClient = builder
                .baseUrl("https://api.cloudflare.com/client/v4")
                .build();
        this.chatClient= chatbuilder.build();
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
    
    @PostMapping("analyse")
    public String analyseimage(@RequestParam String text, @RequestBody MultipartFile file) {
    	return chatClient
    	        .prompt()
    	        .user(us -> us
    	                .text(text)
    	                .media(MimeTypeUtils.IMAGE_JPEG, file.getResource()))
    	        .options(OpenAiChatOptions.builder()
    	                .model("openai/gpt-4o-mini"))
    	        .call()
    	        .chatResponse()
    	        .getResult()
    	        .getOutput()
    	        .getText();
    }
}
