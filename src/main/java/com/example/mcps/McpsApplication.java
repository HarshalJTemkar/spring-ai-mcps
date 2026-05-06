package com.example.mcps;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring AI + MCP demo application.
 *
 * Acts as both:
 *  - an MCP server exposing @Tool methods (SSE on /sse, messages on /mcp/messages)
 *  - an MCP client whose ChatClient can call other MCP servers configured in
 *    application.properties (spring.ai.mcp.client.*)
 */
@SpringBootApplication
public class McpsApplication {
    public static void main(String[] args) {
        SpringApplication.run(McpsApplication.class, args);
    }
}
