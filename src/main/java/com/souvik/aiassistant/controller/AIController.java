package com.souvik.aiassistant.controller;

import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("api")
public class AIController {

	 private final ChatModel chatModel;
	 private final ChatClient chatClient;
	 private final ChatClient chatClientbuilder;
	 
	    public AIController(ChatModel chatModel, ChatClient.Builder builder) {
	        this.chatModel = chatModel;
	        this.chatClient= ChatClient.create(chatModel);
	        ChatMemory chatmemory= MessageWindowChatMemory.builder().build();
	        this.chatClientbuilder= builder
	        		.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatmemory).build())
	        		.build();
	    }
	    
	    @GetMapping("chatmodel/{message}")
	    public ResponseEntity<String> AIChatModelReply(@PathVariable String message) {
	        String response= chatModel.call(message);
	        return ResponseEntity.ok(response);
	    }
	    
	    @GetMapping("chatclient/{message}")
	    public ResponseEntity<String> AIChatClientReply(@PathVariable String message) {
	    	ChatResponse chatresponse= chatClient.prompt(message).call().chatResponse();
	    	//String response=chatClient.prompt(message).call().content();
	    	String response=chatresponse.getResult().getOutput().getText();
	        return ResponseEntity.ok(response);
	    }
	    
	    @GetMapping("chatclientbuilder/{message}")
	    public ResponseEntity<String> AIChatClientBuilderReply(@PathVariable String message) {
	    	ChatResponse chatresponse= chatClientbuilder
	    			.prompt(message)
	    			 .advisors(a -> a.param(
	    	                    ChatMemory.CONVERSATION_ID,
	    	                    "conversation-1"
	    	            ))
	    			.call()
	    			.chatResponse();
	    	String response=chatresponse.getResult().getOutput().getText();
	        return ResponseEntity.ok(response);
	    }
	    
	    @PostMapping("chatclient/movierecommend")
	    public ResponseEntity<String> aimovierecommend(@RequestParam String year, @RequestParam String lang, @RequestParam String genre) {
	    	String response=null;
	    	String template = """
	    			I want to watch a move around the year {year}, movie should be in {lang} language. It should be of {genre} genre.
	    			Suggest me a single movie only.
	    			Output should be :
	    			1. Movie name
	    			2. Rating
	    			3. Cast
	    			4. Story summary
	    			5. Year
	    			6. Producer/Director name
	    			7. Amount of revenue collected after launch
	    			""";
	    	PromptTemplate promptTemplate= new PromptTemplate(template);
	    	Prompt prompt= promptTemplate.create(Map.of("lang", lang, "year", year, "genre", genre));
	    	
	    	response = chatClient
	    			.prompt(prompt)
	    			.call()
	    			.chatResponse()
	    			.getResult()
	    			.getOutput()
	    			.getText();
	    	
	    	return ResponseEntity.ok(response);
	    }
	    
}
