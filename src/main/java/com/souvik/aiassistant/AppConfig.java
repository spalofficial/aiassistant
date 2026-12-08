package com.souvik.aiassistant;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;




@Configuration
public class AppConfig {

    @Bean
//    VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel, RedisClient redisClient) {
        VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
//    	For PGVector
    	return PgVectorStore.builder(jdbcTemplate, embeddingModel)
    			.dimensions(1536)
    			.build(); 
    	
//      For SimpleVector    	
//      return SimpleVectorStore.builder(embeddingModel).build();
    	
//		For RedisVector
//    	return RedisVectorStore.builder(
//                RedisClient.create(),
//                embeddingModel
//            )
//            .indexName("product-index")
//            .prefix("product-prefix")
//            .initializeSchema(true)
//            .build();
	}

}
