package com.souvik.aiassistant.controller;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("api/chat")
public class AIChatController {

    private final VectorStore vectorStore;

	 private final ChatModel chatModel;
	 private final ChatClient chatClient;
	 private final ChatClient chatClientbuilder;
	 //@Qualifier("openAiChatModel")
	 private final EmbeddingModel embeddingModel;
	 
	    @SuppressWarnings("removal")
		public AIChatController(ChatModel chatModel, ChatClient.Builder builder, EmbeddingModel embeddingModel, VectorStore vectorStore) {
	        this.chatModel = chatModel;
	        this.chatClient= ChatClient.create(chatModel);
	        ChatMemory chatmemory= MessageWindowChatMemory.builder().build();
	        this.chatClientbuilder= builder
	        		.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatmemory).build())
	        		.build();
	        this.embeddingModel= embeddingModel;
	        this.vectorStore = vectorStore;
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
	    
	    @SuppressWarnings("removal")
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
	    public ResponseEntity<String> AiMovieRecommend(@RequestParam String year, @RequestParam String lang, @RequestParam String genre) {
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
	    
	    @PostMapping("embedding")
	    public float[] getembedding(@RequestParam String text) {
	    	return embeddingModel.embed(text);		
	    }
	    
	    @PostMapping("cosinesimilarity")
	    public double getsimilarity(@RequestParam String text1, @RequestParam String text2) {
	    	float num=0l;
	    	float a2=0l,b2=0l;
	    	float[] a=getembedding(text1);
	    	float[] b=getembedding(text2);
	    	
	    	for(int i=0;i<a.length; i++) {
	    		num+=a[i]*b[i];
	    		 a2+= Math.pow(a[i],2);
	    		 b2+= Math.pow(b[i],2);
	    	}
	    	
	    	return num/ Math.sqrt(a2)*Math.sqrt(b2);
	    }
	    
	    @PostMapping("productsemanticsimilarity")
	    public List<Document> getproductsimilarity(@RequestParam String text1) {
	    	return vectorStore.similaritySearch(text1);
	    }
	    
		@PostMapping("rag")
	    public ResponseEntity<String> AIRagReply(@RequestParam String message) {
	    	ChatResponse chatresponse= chatClient
	    			.prompt(message)
	    			.advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
	    			.call()
	    			.chatResponse();
	    	String response=chatresponse.getResult().getOutput().getText();
	        return ResponseEntity.ok(response);
	    }
}
