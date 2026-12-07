package com.souvik.aiassistant;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;


@Component
public class DataInitializer {
	
	@Autowired
	private VectorStore vectorStore;
	
	@SuppressWarnings("removal")
	@PostConstruct
	public void initData() {
		
		TextReader reader= new TextReader(new ClassPathResource("product.txt"));
		TokenTextSplitter splitter = new TokenTextSplitter(500, 30, 20, 500, false, List.of('.', '?', '!', '\n') );
		List<Document> document = splitter.split(reader.get());
		vectorStore.add(document);
		
	}

}
