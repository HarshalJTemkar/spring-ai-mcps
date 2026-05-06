package com.example.mcps;

import com.example.mcps.tools.WebTools;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Full-context smoke test. Verifies that:
 *  - Spring Boot auto-configuration succeeds with all 4 starters loaded
 *    (web, openai, mcp-server-webmvc, mcp-client)
 *  - WebTools is component-scanned
 *  - McpServerConfig produces a ToolCallbackProvider bean
 *
 * A dummy OpenAI key is injected so the OpenAI auto-config can build its
 * beans without trying to talk to the network at startup.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestPropertySource(properties = {
        "spring.ai.openai.api-key=test-key",
        "spring.ai.openai.chat.options.model=gpt-4o-mini"
})
class McpsApplicationContextTest {

    @Autowired private WebTools webTools;
    @Autowired private ToolCallbackProvider[] toolProviders;

    @Test
    void contextLoads() {
        assertNotNull(webTools);
        assertNotNull(toolProviders);
        assertTrue(toolProviders.length >= 1,
                "expected at least the local MethodToolCallbackProvider, found: " + toolProviders.length);
    }
}
