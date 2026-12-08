package com.souvik.aiassistant;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;


@Configuration
public class AppConfig {
 
    @Bean
    VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
    	
    	return PgVectorStore.builder(jdbcTemplate, embeddingModel)
    			.dimensions(1536)
    			.build(); // using pgvectorstore
    	
		//return SimpleVectorStore.builder(embeddingModel).build();
	}

}
