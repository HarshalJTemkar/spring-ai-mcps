package com.example.mcps;

import com.example.mcps.tools.WebTools;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies that McpServerConfig produces a ToolCallbackProvider that
 * exposes every @Tool method on WebTools. This is the bridge that the
 * spring-ai-starter-mcp-server-webmvc starter consumes to publish tools
 * over MCP.
 */
class McpServerConfigTest {

    @Test
    void mcpTools_exposesAllWebToolMethods() {
        ToolCallbackProvider provider = new McpServerConfig().mcpTools(new WebTools());
        ToolCallback[] callbacks = provider.getToolCallbacks();

        assertNotNull(callbacks);
        assertEquals(3, callbacks.length, "expected 3 @Tool methods on WebTools");

        Set<String> names = Arrays.stream(callbacks)
                .map(cb -> cb.getToolDefinition().name())
                .collect(Collectors.toSet());
        assertTrue(names.contains("webSearch"),  () -> "missing webSearch in " + names);
        assertTrue(names.contains("currentTime"), () -> "missing currentTime in " + names);
        assertTrue(names.contains("addNumbers"),  () -> "missing addNumbers in " + names);
    }

    @Test
    void mcpTools_addNumbersCallback_returnsSum() {
        ToolCallbackProvider provider = new McpServerConfig().mcpTools(new WebTools());
        ToolCallback add = Arrays.stream(provider.getToolCallbacks())
                .filter(cb -> "addNumbers".equals(cb.getToolDefinition().name()))
                .findFirst()
                .orElseThrow();

        String result = add.call("{\"a\":2,\"b\":5}");
        assertNotNull(result);
        assertTrue(result.contains("7"), () -> "expected 7, got: " + result);
    }
}
