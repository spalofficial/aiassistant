"# aiassistant" 
Creating a spring ai assistant using sping ai and connect it with LLM models with the following functionality:

1. Interacts with online LLM Models via api keys generated through open-router ( LLM - llama, deepseek, gpt) using chatmodel/chatclient. Using deekseek here.
2. Interacts with locally run LLM model using ollama (Mistral) using chatmodel/chatclient.
3. Prompting LLM for better response using prompt template.
4. Using advisors to keep track of chat history.
5. Converting text to embedding
6. Creating custom cosine similarity function for semantic search.
7. Using vector store (Simple vector Store , PGVector via Docker) to store and doing similarity search of embedding in vector database.
8. Implementing RAG to generate accurate information from a document and minimize hallucination. 
9. Interacts with online LLM model via api keys generated with Cloudflare Workers AI for generating images as per imageprompt.
10. Interact with openai=gpt model to analysis image uploaded and prompt sent to LLM model.
11. Text to Audio using AI LLM audio speech model of assemblyai.
12. Audio to Text using AI LLM audio transcription model of assemblyai.