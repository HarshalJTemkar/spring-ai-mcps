package com.example.mcps;

import com.example.mcps.tools.WebTools;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers @Tool methods on WebTools as a ToolCallbackProvider.
 *
 * The Spring AI MCP server starter automatically picks up every
 * ToolCallbackProvider bean and exposes its tools to MCP clients
 * over the configured transport (SSE by default).
 */
@Configuration
public class McpServerConfig {

    @Bean
    public ToolCallbackProvider mcpTools(WebTools webTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(webTools)
                .build();
    }
}
