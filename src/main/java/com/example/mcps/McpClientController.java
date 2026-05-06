package com.example.mcps;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Demo controller showing the ChatClient calling MCP-exposed tools.
 *
 * The auto-configured ToolCallbackProvider beans (both our local
 * MethodToolCallbackProvider AND any from spring-ai-starter-mcp-client)
 * are wired into the ChatClient as default tool callbacks, so the LLM
 * can choose between local tools and remote MCP tools transparently.
 *
 *   POST /chat
 *   { "prompt": "What time is it in Asia/Kolkata?" }
 */
@Configuration
class ChatClientConfig {
    @Bean
    ChatClient chatClient(ChatClient.Builder builder, ToolCallbackProvider[] toolProviders) {
        return builder
                .defaultSystem("You are a helpful assistant. Prefer using the available tools when relevant.")
                .defaultToolCallbacks(toolProviders)
                .build();
    }
}

@RestController
@RequestMapping("/chat")
class McpClientController {

    private final ChatClient chat;

    McpClientController(ChatClient chat) {
        this.chat = chat;
    }

    @PostMapping
    public Response ask(@RequestBody Request req) {
        String answer = chat.prompt()
                .user(req.prompt())
                .call()
                .content();
        return new Response(req.prompt(), answer);
    }

    public record Request(String prompt) {}
    public record Response(String prompt, String answer) {}
}
