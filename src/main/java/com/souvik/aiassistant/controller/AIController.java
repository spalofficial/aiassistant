package com.souvik.aiassistant.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@RequestMapping("api")
public class AIController {
	
	 private final ChatModel chatModel;
	 
	 private final ChatClient chatClient;

	    public AIController(ChatModel chatModel) {
	        this.chatModel = chatModel;
	        this.chatClient= ChatClient.create(chatModel);
	    }

	    @GetMapping("chatmodel/{message}")
	    public ResponseEntity<String> AIChatModelReply(@PathVariable String message) {

	        String response= chatModel.call(message);
	        
	        return ResponseEntity.ok(response);
	    }
	    
	    @GetMapping("chatclient/{message}")
	    public ResponseEntity<String> AIChatClientReply(@PathVariable String message) {

	        System.out.println("1. Controller started");
	       // String response= chatClient.prompt(message).call().content();
	    	
	    	ChatResponse chatresponse= chatClient.prompt(message).call().chatResponse();
	    	String response=chatresponse.getResult().getOutput().getText();
	    	System.out.println("Hello"+chatresponse.getMetadata().getModel());
	        
	        return ResponseEntity.ok(response);
	    }
}
