package re.dgnl.Session04_HW_04.controller;

import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.StreamingChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/incident")
public class IncidentStreamController {

    private final StreamingChatModel streamingChatModel;

    public IncidentStreamController(StreamingChatModel streamingChatModel) {
        this.streamingChatModel = streamingChatModel;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<Flux<String>> streamIncident(
            @RequestParam String rawMessage,
            @RequestParam(defaultValue = "0.5") Float temp,
            @RequestParam(defaultValue = "1000") Integer maxTokens) {

        // Cấu hình tham số động ghi đè cấp Request (Dynamic ChatOptions)
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .withTemperature(temp)
                .withMaxTokens(maxTokens)
                .build();

        Prompt prompt = new Prompt(rawMessage, options);

        // Trả về luồng SSE bằng Flux
        Flux<String> stream = streamingChatModel.stream(prompt)
                .map(chatResponse -> {
                    String content = chatResponse.getResult().getOutput().getContent();
                    return content != null ? content : "";
                });

        // Bổ sung header X-Accel-Buffering: no để tránh Nginx reverse proxy đệm dữ liệu làm trôi luồng stream
        return ResponseEntity.ok()
                .header("X-Accel-Buffering", "no")
                .body(stream);
    }
}
