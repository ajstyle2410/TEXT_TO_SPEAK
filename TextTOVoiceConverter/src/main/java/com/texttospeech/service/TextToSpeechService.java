package com.texttospeech.service;

import com.sun.speech.freetts.Voice;
import com.sun.speech.freetts.VoiceManager;
import com.sun.speech.freetts.audio.AudioPlayer;
import com.sun.speech.freetts.audio.SingleFileAudioPlayer;
import org.springframework.stereotype.Service;

import javax.sound.sampled.AudioFileFormat;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class TextToSpeechService {

    private static final String VOICE_NAME = "kevin16";
    // Use an external directory for audio files (not inside resources)
    private static final String AUDIO_DIR = "audio-output/";

    /**
     * Returns the audio directory path
     */
    public String getAudioDirectory() {
        return AUDIO_DIR;
    }

    /**
     * Converts text to audio and returns the audio file as byte array
     * 
     * @param text The text to convert to speech
     * @return byte array containing the WAV audio data
     */
    public byte[] convertTextToAudio(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }

        // Ensure audio directory exists
        createAudioDirectoryIfNotExists();

        // Generate unique filename (without .wav - SingleFileAudioPlayer adds it)
        String baseFileName = "speech_" + UUID.randomUUID().toString();
        String filePath = AUDIO_DIR + baseFileName;

        try {
            // Set FreeTTS properties
            System.setProperty("freetts.voices", "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");

            // Get voice from VoiceManager
            VoiceManager voiceManager = VoiceManager.getInstance();
            Voice voice = voiceManager.getVoice(VOICE_NAME);

            if (voice == null) {
                throw new RuntimeException("Voice '" + VOICE_NAME + "' not found. Available voices: " +
                        java.util.Arrays.toString(voiceManager.getVoices()));
            }

            // Allocate the voice
            voice.allocate();

            // Set higher pitch for feminine voice
            voice.setPitch(180f); // Higher pitch (default ~100)
            voice.setPitchRange(20f); // More variation
            voice.setRate(150f); // Slightly faster

            // Create audio player for WAV file (SingleFileAudioPlayer adds .wav
            // automatically)
            AudioPlayer audioPlayer = new SingleFileAudioPlayer(filePath, AudioFileFormat.Type.WAVE);
            voice.setAudioPlayer(audioPlayer);

            // Speak the text
            voice.speak(text);

            // Close audio player and deallocate voice
            audioPlayer.close();
            voice.deallocate();

            // Read the generated file and return as byte array
            File audioFile = new File(filePath + ".wav");
            byte[] audioBytes = Files.readAllBytes(audioFile.toPath());

            return audioBytes;

        } catch (Exception e) {
            throw new RuntimeException("Error converting text to speech: " + e.getMessage(), e);
        }
    }

    /**
     * Converts text to audio and saves to a specific file
     * 
     * @param text     The text to convert
     * @param fileName The name of the output file (with .wav extension)
     * @return The relative path to the audio file
     */
    public String convertTextToAudioFile(String text, String fileName) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Text cannot be null or empty");
        }

        // Ensure audio directory exists
        createAudioDirectoryIfNotExists();

        // Generate filename if not provided
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = "speech_" + UUID.randomUUID().toString() + ".wav";
        }

        // Remove .wav extension for SingleFileAudioPlayer (it adds .wav automatically)
        String baseFileName = fileName;
        if (baseFileName.endsWith(".wav")) {
            baseFileName = baseFileName.substring(0, baseFileName.length() - 4);
        }

        String filePath = AUDIO_DIR + baseFileName;

        try {
            // Set FreeTTS properties
            System.setProperty("freetts.voices", "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");

            // Get voice from VoiceManager
            VoiceManager voiceManager = VoiceManager.getInstance();
            Voice voice = voiceManager.getVoice(VOICE_NAME);

            if (voice == null) {
                throw new RuntimeException("Voice '" + VOICE_NAME + "' not found");
            }

            // Allocate the voice
            voice.allocate();

            // Set higher pitch for feminine voice
            voice.setPitch(180f); // Higher pitch (default ~100)
            voice.setPitchRange(20f); // More variation
            voice.setRate(150f); // Slightly faster

            // Create audio player for WAV file (SingleFileAudioPlayer adds .wav
            // automatically)
            AudioPlayer audioPlayer = new SingleFileAudioPlayer(filePath, AudioFileFormat.Type.WAVE);
            voice.setAudioPlayer(audioPlayer);

            // Speak the text
            voice.speak(text);

            // Close audio player and deallocate voice
            audioPlayer.close();
            voice.deallocate();

            // Return relative path for web access
            return "/audio/" + fileName;

        } catch (Exception e) {
            throw new RuntimeException("Error converting text to speech: " + e.getMessage(), e);
        }
    }

    /**
     * Creates audio directory if it doesn't exist
     */
    private void createAudioDirectoryIfNotExists() {
        try {
            Path audioPath = Paths.get(AUDIO_DIR);
            if (!Files.exists(audioPath)) {
                Files.createDirectories(audioPath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to create audio directory: " + e.getMessage(), e);
        }
    }
}
