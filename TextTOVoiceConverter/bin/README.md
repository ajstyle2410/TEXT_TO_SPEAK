# Text to Voice Converter

A complete Spring Boot application that converts text to speech using the open-source FreeTTS library.

## Features

- ✅ **Offline Text-to-Speech**: Uses FreeTTS - no paid APIs required
- ✅ **Web Interface**: Clean Thymeleaf-based UI with modern design
- ✅ **Audio Playback**: Play generated speech directly in the browser
- ✅ **Download Option**: Download audio files as WAV format
- ✅ **Responsive Design**: Beautiful gradient UI with smooth animations

## Technology Stack

- **Backend**: Spring Boot 3.2.0
- **Frontend**: Thymeleaf + HTML/CSS/JavaScript
- **TTS Engine**: FreeTTS 1.2.2 (open-source, offline)
- **Build Tool**: Maven
- **Java Version**: 17

## Project Structure

```
TextTOVoiceConverter/
├── src/
│   └── main/
│       ├── java/com/texttospeech/
│       │   ├── TextToVoiceConverterApplication.java  # Main Spring Boot class
│       │   ├── controller/
│       │   │   └── TextToSpeechController.java       # REST endpoints
│       │   └── service/
│       │       └── TextToSpeechService.java          # FreeTTS integration
│       └── resources/
│           ├── templates/
│           │   └── index.html                        # Thymeleaf UI
│           ├── static/
│           │   └── audio/                            # Generated audio files
│           └── application.properties                # Spring configuration
└── pom.xml                                           # Maven dependencies
```

## Installation & Setup

### Prerequisites

- Java JDK 17 or higher
- Maven 3.6 or higher

### Steps to Run

1. **Navigate to the project directory**:
   ```bash
   cd TextTOVoiceConverter
   ```

2. **Clean and build the project**:
   ```bash
   mvn clean install
   ```

3. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**:
   Open your browser and navigate to: `http://localhost:8080`

## Usage

1. Enter your text in the textarea (up to 5000 characters)
2. Click **"Convert to Voice"** button
3. Wait for the audio to be generated
4. The audio player will appear automatically
5. You can:
   - **Play** the audio directly in the browser
   - **Download** the audio file as WAV format

## API Endpoints

### GET `/`
- Returns the main HTML page

### POST `/convert`
- **Parameters**: `text` (form-data)
- **Returns**: JSON with audio URL
- **Example Response**:
  ```json
  {
    "audioUrl": "/audio/speech_abc123.wav",
    "message": "Audio generated successfully"
  }
  ```

### POST `/convert/download`
- **Parameters**: `text` (form-data)
- **Returns**: WAV audio file for direct download
- **Content-Type**: `audio/wav`

## Service Layer

### TextToSpeechService

#### Methods:

1. **`byte[] convertTextToAudio(String text)`**
   - Converts text to audio and returns byte array
   - Used for direct downloads

2. **`String convertTextToAudioFile(String text, String fileName)`**
   - Converts text to audio and saves to file
   - Returns the relative path to the audio file
   - Used for playback in the browser

## Configuration

The application can be configured via `application.properties`:

```properties
server.port=8080
spring.thymeleaf.cache=false
logging.level.com.texttospeech=DEBUG
```

## FreeTTS Voice

The application uses the **Kevin16** voice from FreeTTS, which is a free, open-source TTS engine. The voice is suitable for English language text-to-speech conversion.

## Troubleshooting

### Issue: Voice not found
- **Solution**: Ensure FreeTTS dependencies are correctly added in `pom.xml`

### Issue: Audio directory not created
- **Solution**: The application automatically creates the `static/audio` directory on first run

### Issue: Port 8080 already in use
- **Solution**: Change the port in `application.properties`:
  ```properties
  server.port=8081
  ```

## Future Enhancements

- Support for multiple voices
- Language selection
- Speech rate and pitch control
- MP3 format support
- Batch text processing

## License

This project uses FreeTTS which is licensed under a BSD-style license.

---

**Enjoy converting text to speech! 🎙️**
