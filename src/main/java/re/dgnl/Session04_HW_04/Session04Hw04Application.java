package re.dgnl.Session04_HW_04;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.model.StreamingChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;

@SpringBootApplication
public class Session04Hw04Application {

    public static void main(String[] args) {
        SpringApplication.run(Session04Hw04Application.class, args);
    }

    // Mock StreamingChatModel để Test API
    @Bean
    public StreamingChatModel streamingChatModel() {
        return new StreamingChatModel() {
            @Override
            public Flux<ChatResponse> stream(Prompt prompt) {
                // Giả lập phát luồng token từ từ mỗi 500ms
                String[] tokens = {"Phân", " tích", " sự", " cố:", " Xe", " bị", " xịt", " lốp."};
                return Flux.fromArray(tokens)
                        .delayElements(Duration.ofMillis(500))
                        .map(token -> new ChatResponse(List.of(new Generation(token))));
            }
        };
    }
}
