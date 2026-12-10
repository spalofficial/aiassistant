package com.souvik.aiassistant.controller;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.souvik.aiassistant.controller.model.Movie;

@RestController
@RequestMapping("api/structured")
public class AIChatStructuredOutputController {
	
	private ChatClient chatClient;
	
	
	AIChatStructuredOutputController(ChatClient.Builder builder){
		this.chatClient= builder.build();
	}
	
	@PostMapping("listofmovies")
	public List<String> getmovies(@RequestParam String name){
		
		String template= """
				Find me 5 best movies of {name}
				{format} 
				""";
		ListOutputConverter converter = new ListOutputConverter(new DefaultConversionService());
		PromptTemplate promptTemplate = new PromptTemplate(template);
		Prompt prompt= promptTemplate.create(Map.of("name",name, "format", converter.getFormat()));
		
		List<String> movies=converter.convert(chatClient.prompt(prompt).call().content());
		return movies;
	}
	
	@PostMapping("moviedetails")
	public Movie getmoviedetails(@RequestParam String name){
		
		String template= """
				Find me the best movies with details of {name}
				{format} 
				""";
		BeanOutputConverter<Movie> converter = new BeanOutputConverter<>(Movie.class);
		PromptTemplate promptTemplate = new PromptTemplate(template);
		Prompt prompt= promptTemplate.create(Map.of("name",name, "format", converter.getFormat()));
		
		Movie movie=converter.convert(chatClient.prompt(prompt).call().content());
		return movie;
	}
	
	@PostMapping("fivemoviedetails")
	public List<Movie> getfivemoviedetails(@RequestParam String name){
		
		String template= """
				Find me the best 5 movies with details of {name}
				{format} 
				""";
		BeanOutputConverter<List<Movie>> converter = new BeanOutputConverter<>(new ParameterizedTypeReference<List<Movie>>(){});
		PromptTemplate promptTemplate = new PromptTemplate(template);
		Prompt prompt= promptTemplate.create(Map.of("name",name, "format", converter.getFormat()));
		
		List<Movie> movies=converter.convert(chatClient.prompt(prompt).call().content());
		return movies;
	}

	
	@PostMapping("fivemoviedetails2")
	public Map<String, Object> getfivemoviedetails2(@RequestParam String name){
		
		String template= """
				Find me the best 5 movies with details of {name}
				{format} 
				""";
		MapOutputConverter converter= new MapOutputConverter();
		//BeanOutputConverter<List<Movie>> converter = new BeanOutputConverter<>(new ParameterizedTypeReference<List<Movie>>(){});
		PromptTemplate promptTemplate = new PromptTemplate(template);
		Prompt prompt= promptTemplate.create(Map.of("name",name, "format", converter.getFormat()));
		
		return converter.convert(chatClient.prompt(prompt).call().content());
	}
}
