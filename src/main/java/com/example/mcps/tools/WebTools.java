package com.example.mcps.tools;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * Tool methods exposed to MCP clients (and to the local ChatClient).
 *
 * Each @Tool-annotated method becomes a discoverable MCP tool when the
 * spring-ai-starter-mcp-server-webmvc starter scans the registered
 * ToolCallbackProvider (see McpServerConfig).
 */
@Component
public class WebTools {

    @Tool(name = "webSearch",
          description = "Search the web for a topic and return a short factual summary")
    public String webSearch(String query) {
        // TODO: integrate a real search API (Bing, Tavily, SerpAPI, ...)
        return "Mock search results for '" + query + "': "
                + "Tesla leads global EV market share; "
                + "BYD dominates Asia with low-cost models; "
                + "Rivian focuses on electric trucks and SUVs; "
                + "Hyundai/Kia are gaining ground in Europe.";
    }

    @Tool(name = "currentTime",
          description = "Return the current date and time in the given IANA zone (e.g. UTC, Asia/Kolkata)")
    public String currentTime(String zone) {
        ZoneId z = (zone == null || zone.isBlank()) ? ZoneId.of("UTC") : ZoneId.of(zone);
        return LocalDateTime.now(z).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + " " + z;
    }

    @Tool(name = "addNumbers",
          description = "Add two integers and return the sum")
    public int addNumbers(int a, int b) {
        return a + b;
    }
}
