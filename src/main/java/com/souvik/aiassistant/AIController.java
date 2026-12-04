package com.souvik.aiassistant;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.ai.chat.model.ChatModel;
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
	    public String AIChatReply(@PathVariable String message) {

	        return chatModel.call(message);
	
	    }
}
