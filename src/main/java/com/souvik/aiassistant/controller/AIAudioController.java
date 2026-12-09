package com.souvik.aiassistant.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/audio")
public class AIAudioController {

    @Value("${assemblyai.api-key}")
    private String apiKey;

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://api.assemblyai.com/v2")
            .defaultHeader(HttpHeaders.AUTHORIZATION, "")
            .build();
    private final RestClient client = RestClient.builder()
    		.baseUrl("https://tts.us.assemblyai.com")
            .build();

    // Step 1: Upload audio to AssemblyAI
    private String uploadAudio(MultipartFile file) throws Exception {

        ByteArrayResource resource =
                new ByteArrayResource(file.getBytes()) {
                    @Override
                    public String getFilename() {
                        return file.getOriginalFilename() != null
                                ? file.getOriginalFilename()
                                : "audio.wav";
                    }
                };

        MultiValueMap<String, Object> body =
                new LinkedMultiValueMap<>();

        body.add("file", resource);

        Map<?, ?> response = restClient.post()
                .uri("/upload")
                .header(HttpHeaders.AUTHORIZATION, apiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("upload_url") == null) {
            throw new IllegalStateException("Audio upload failed");
        }

        return response.get("upload_url").toString();
    }

    // Step 2: Request transcription

private String requestTranscription(String audioUrl) {

    Map<String, Object> request = Map.of(
            "audio_url", audioUrl,
            "speech_models", List.of(
                    "universal-3-5-pro",
                    "universal-2"
            ),
            "language_detection", true
    );

    Map<?, ?> response = restClient.post()
            .uri("/transcript")
            .header("Authorization", apiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .retrieve()
            .body(Map.class);

    if (response == null || response.get("id") == null) {
        throw new RuntimeException(
                "Failed to create transcription request");
    }

    return response.get("id").toString();
}

    // Step 3: Wait for transcription completion
    private String getTranscription(String transcriptId)
            throws InterruptedException {

        for (int i = 0; i < 60; i++) {

            Map<?, ?> response = restClient.get()
                    .uri("/transcript/{id}", transcriptId)
                    .header(HttpHeaders.AUTHORIZATION, apiKey)
                    .retrieve()
                    .body(Map.class);

            if (response == null) {
                throw new IllegalStateException(
                        "Empty transcription response");
            }

            String status = response.get("status").toString();

            if ("completed".equals(status)) {
                return response.get("text") != null
                        ? response.get("text").toString()
                        : "";
            }

            if ("error".equals(status)) {
                throw new IllegalStateException(
                        "Transcription failed: "
                        + response.get("error"));
            }

            Thread.sleep(2000);
        }

        throw new IllegalStateException(
                "Transcription timed out");
    }

    // Main API endpoint
    @PostMapping("/transcribe")
    public Map<String, String> transcribe(
            @RequestParam("file") MultipartFile file)
            throws Exception {

        if (file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload an audio file");
        }

        String audioUrl = uploadAudio(file);

        String transcriptId =
                requestTranscription(audioUrl);

        String text = getTranscription(transcriptId);

        return Map.of(
                "status", "success",
                "transcription", text
        );
    }
    

@PostMapping("/generate")
public ResponseEntity<byte[]> generateAudio(
        @RequestBody Map<String, String> request) {

    String text = request.get("text");

    if (text == null || text.isBlank()) {
        throw new IllegalArgumentException("Text cannot be empty");
    }

    if (text.length() > 5000) {
        throw new IllegalArgumentException("Text too long");
    }

    Map<String, Object> body = Map.of(
            "text", text,
            "model_id", "assemblyai-tts-1",
            "voice_id", "aai-kyla",
            "container", "wav"
    );

    byte[] audio = client.post()
            .uri("/v1/speech")
            .header(HttpHeaders.AUTHORIZATION, apiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .retrieve()
            .body(byte[].class);

    if (audio == null || audio.length < 44) {
        throw new RuntimeException("Invalid audio response");
    }

    // Validate WAV file signature
    String riff = new String(audio, 0, 4);
    String wave = new String(audio, 8, 4);

    if (!"RIFF".equals(riff) || !"WAVE".equals(wave)) {
        throw new RuntimeException(
                "Response is not a valid WAV file");
    }

    return ResponseEntity.ok()
            .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=speech.wav")
            .contentType(MediaType.parseMediaType("audio/wav"))
            .contentLength(audio.length)
            .body(audio);
}

}
