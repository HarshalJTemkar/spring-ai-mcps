package com.example.mcps;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Standalone MockMvc slice test for McpClientController. The ChatClient
 * fluent chain is mocked so this test runs without OpenAI / MCP infra.
 */
class McpClientControllerTest {

    private MockMvc mockMvc;
    private ChatClient chatClient;

    @BeforeEach
    void setUp() {
        chatClient = mock(ChatClient.class, RETURNS_DEEP_STUBS);
        when(chatClient.prompt().user(anyString()).call().content())
                .thenReturn("The current time in Asia/Kolkata is 12:34.");

        McpClientController controller = new McpClientController(chatClient);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void chat_returnsAnswerFromChatClient() throws Exception {
        String body = "{\"prompt\":\"What time is it in Asia/Kolkata?\"}";

        mockMvc.perform(post("/chat")
                        .contentType("application/json")
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.prompt").value("What time is it in Asia/Kolkata?"))
                .andExpect(jsonPath("$.answer").value("The current time in Asia/Kolkata is 12:34."));
    }

    @Test
    void chat_invokesChatClient() throws Exception {
        mockMvc.perform(post("/chat")
                        .contentType("application/json")
                        .content("{\"prompt\":\"hi\"}"))
                .andExpect(status().isOk());

        verify(chatClient, atLeastOnce()).prompt();
    }
}
