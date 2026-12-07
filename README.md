"# aiassistant" 
Creating a spring ai assistant using sping ai and connect it with LLM models with the following functionality:

1. Interacts with online LLM Models via api keys generated through open-router ( LLM - llama, deepseek, gpt) using chatmodel/chatclient.
2. Interacts with locally run LLM model using ollama (Mistral) using chatmodel/chatclient.
3. Prompting LLM for better response using prompt template.
4. Converting text to embedding
5. Creating custom cosine similarity function for semantic search.
6. Using vector store (Simple vector Store , PGVector via Docker) to store and doing similarity search of embedding in vector database.