package ma.enset.chatbotservice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {
    private final ChatClient chatClient;
    private final List<ToolCallbackProvider> mcpTools;

    public record ChatRequest(String conversationId, String message) {}
    public record ChatResponse(String conversationId, String answer) {}

    /** Omit conversationId to start a conversation; send it back to continue the same one. */
    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest r) {
        if (r.message() == null || r.message().isBlank()) throw new IllegalArgumentException("message is required");
        String conversationId = r.conversationId() == null || r.conversationId().isBlank() ? UUID.randomUUID().toString() : r.conversationId();
        String answer = chatClient.prompt().user(r.message())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call().content();
        return new ChatResponse(conversationId, answer);
    }

    /** Names of the tools discovered on the MCP server. */
    @GetMapping("/tools")
    public List<String> tools() {
        return mcpTools.stream().flatMap(p -> Arrays.stream(p.getToolCallbacks()))
                .map(t -> t.getToolDefinition().name()).sorted().toList();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail badRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** LLM or MCP failures (missing API key, quota, MCP server down) are reported as 502. */
    @ExceptionHandler(RuntimeException.class)
    public ProblemDetail agentFailure(RuntimeException e) {
        log.error("Assistant call failed", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "Assistant indisponible : " + e.getMessage());
    }
}
