package id.komdigi.nunggalai.config;

import com.google.genai.Client;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {

    // The Gemini client is expected to pick up credentials from the environment directly.
    // No explicit API key injection into the Client constructor is needed.

    @Bean
    public Client geminiClient() {
        return new Client(); // Attempt to instantiate without arguments
    }
}
