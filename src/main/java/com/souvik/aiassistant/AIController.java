package com.souvik.aiassistant;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.chat.model.ChatModel;
<<<<<<< HEAD
import org.springframework.http.ResponseEntity;
=======
>>>>>>> 129de422ce7454d95242050c67993086d0fa29c9
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;


@RestController
@RequestMapping("api/chat")
public class AIController {
	
	 private final ChatModel chatModel;

	    public AIController(ChatModel chatModel) {
	        this.chatModel = chatModel;
	    }

	    @GetMapping("/{message}")
<<<<<<< HEAD
	    public ResponseEntity<String> AIChatReply(@PathVariable String message) {

	        String response= chatModel.call(message);
	        
	        return ResponseEntity.ok(response);
=======
	    public String AIChatReply(@PathVariable String message) {

	        return chatModel.call(message);
>>>>>>> 129de422ce7454d95242050c67993086d0fa29c9
	
	    }
}
