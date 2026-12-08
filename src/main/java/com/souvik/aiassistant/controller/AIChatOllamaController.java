//package com.souvik.aiassistant.controller;
//
//import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.ai.chat.model.ChatResponse;
//import org.springframework.ai.ollama.OllamaChatModel;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("ollama")
//public class OllamaController {
//	
//	private ChatClient ollamachatClient;
//	
//	 public OllamaController(OllamaChatModel ollamaChatModel) {
//	        this.ollamachatClient=ChatClient.create(ollamaChatModel);
//	      
//	    }
//	    
//	    @GetMapping("ollamachatclient/{message}")
//	    public ResponseEntity<String> AIOllamaChatClientReply(@PathVariable String message) {
//	    	ChatResponse chatresponse= ollamachatClient.prompt(message).call().chatResponse();
//	    	//String response=chatClient.prompt(message).call().content();
//	    	String response=chatresponse.getResult().getOutput().getText();
//	        return ResponseEntity.ok(response);
//	    }
//
//}
package com.souvik.aiassistant.controller;


