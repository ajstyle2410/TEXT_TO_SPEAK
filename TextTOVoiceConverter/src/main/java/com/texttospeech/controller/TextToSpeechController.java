package com.texttospeech.controller;

import com.texttospeech.service.TextToSpeechService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
public class TextToSpeechController {

    @Autowired
    private TextToSpeechService textToSpeechService;

    /**
     * Display the main page
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * Convert text to speech and return audio file path
     */
    @PostMapping("/convert")
    @ResponseBody
    public ResponseEntity<Map<String, String>> convertTextToSpeech(@RequestParam("text") String text) {
        try {
            if (text == null || text.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Text cannot be empty");
                return ResponseEntity.badRequest().body(error);
            }

            // Generate unique filename
            String fileName = "speech_" + UUID.randomUUID().toString() + ".wav";

            // Convert text to speech and get file path
            String audioFilePath = textToSpeechService.convertTextToAudioFile(text, fileName);

            // Return the audio file path - use our custom endpoint
            Map<String, String> response = new HashMap<>();
            response.put("audioUrl", "/audio/" + fileName);
            response.put("message", "Audio generated successfully");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to convert text to speech: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/audio/{fileName:.+}")
    public ResponseEntity<Resource> getAudioFile(@PathVariable String fileName) {
        try {
            File audioFile = new File(textToSpeechService.getAudioDirectory() + fileName);

            if (!audioFile.exists()) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(audioFile);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("audio/wav"));
            headers.setContentLength(audioFile.length());

            return new ResponseEntity<>(resource, headers, HttpStatus.OK);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
