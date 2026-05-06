# spring-ai-mcps

Spring AI 1.0.0 + Model Context Protocol (MCP) demo. The application is
simultaneously an MCP **server** and an MCP **client**.

## What it does

- Exposes three @Tool methods (`webSearch`, `currentTime`, `addNumbers`)
  via `spring-ai-starter-mcp-server-webmvc` over Server-Sent Events.
- Auto-wires every `ToolCallbackProvider` (local + remote MCP) into a
  `ChatClient`, so `POST /chat` can invoke them transparently.

## Project layout

```
src/main/java/com/example/mcps/
  McpsApplication.java          # @SpringBootApplication entry point
  McpServerConfig.java          # Wraps WebTools as a ToolCallbackProvider
  McpClientController.java      # ChatClient bean + POST /chat endpoint
  tools/WebTools.java           # @Tool methods: webSearch, currentTime, addNumbers
src/main/resources/
  application.properties        # OpenAI + MCP server + (commented) MCP client
src/test/java/com/example/mcps/
  WebToolsTest.java             # 7 unit tests for the @Tool methods
  McpServerConfigTest.java      # 2 tests verifying ToolCallbackProvider wiring
  McpClientControllerTest.java  # 2 MockMvc slice tests with mocked ChatClient
```

## Endpoints

| Purpose                  | URL                                       |
|--------------------------|-------------------------------------------|
| MCP SSE stream           | `GET  http://localhost:8080/sse`          |
| MCP JSON-RPC messages    | `POST http://localhost:8080/mcp/messages` |
| ChatClient demo          | `POST http://localhost:8080/chat`         |

## Workflow

### 1. High-level architecture

```
+--------------------+         MCP/SSE        +--------------------+
|  External MCP      | <--------------------> |  spring-ai-mcps    |
|  client            |     /sse + /mcp/messages|  (this app)        |
|  (Claude Desktop,  |                        |                    |
|   Cursor, Cline,   |                        |  +-------------+   |
|   another agent)   |                        |  | WebTools    |   |
+--------------------+                        |  |  @Tool ...  |   |
                                              |  +------+------+   |
+--------------------+    HTTP POST /chat     |         |          |
|  curl / browser /  | <--------------------> |  ChatClient        |
|  any HTTP client   |                        |   uses tools       |
+--------------------+                        |   (local + remote) |
                                              |         |          |
                                              +---------|----------+
                                                        | MCP client SSE/stdio
                                                        v
                                              +--------------------+
                                              | Other MCP servers  |
                                              | (filesystem, web,  |
                                              |  database, ...)    |
                                              +--------------------+
```

### 2. Server-side request flow (incoming MCP call)

```
MCP client --(JSON-RPC over SSE)--> /mcp/messages
                                          |
                                          v
                              MCP server auto-config
                                          |
                                          v
                               ToolCallbackProvider
                                  (McpServerConfig.mcpTools)
                                          |
                                          v
                                  WebTools.@Tool method
                                          |
                                          v
                              JSON result --> SSE event --> client
```

### 3. Client-side request flow (POST /chat)

```
POST /chat {prompt}
        |
        v
McpClientController.ask(req)
        |
        v
ChatClient.prompt().user(prompt).call().content()
        |
        |---- LLM decides a tool is needed ----> ToolCallback (local or remote MCP)
        |                                              |
        |<--- tool result ----------------------------+
        |
        v
JSON response {prompt, answer}
```

### 4. Adding a remote MCP server (extends the same ChatClient)

```
application.properties
  spring.ai.mcp.client.stdio.connections.fs.command=npx
  spring.ai.mcp.client.stdio.connections.fs.args[0]=-y
  spring.ai.mcp.client.stdio.connections.fs.args[1]=@modelcontextprotocol/server-filesystem
  spring.ai.mcp.client.stdio.connections.fs.args[2]=C:/work
        |
        v
spring-ai-starter-mcp-client auto-config
        |
        v
Extra ToolCallbackProvider beans
        |
        v
Injected into ChatClient (via ToolCallbackProvider[] in ChatClientConfig)
        |
        v
LLM may now call BOTH local @Tool methods AND remote MCP tools
```

## Run

```cmd
set OPENAI_API_KEY=sk-...
mvnw.cmd spring-boot:run
```

Then either:

1. Connect any MCP-aware client (Claude Desktop, Cursor, Cline, ...) to
   `http://localhost:8080/sse`, or
2. Drive it through the local ChatClient:

```cmd
curl -X POST http://localhost:8080/chat -H "Content-Type: application/json" -d "{\"prompt\":\"What time is it in Asia/Kolkata?\"}"
```

## Test

Tests do not require an OpenAI key (the ChatClient is mocked in slice tests).

```cmd
mvnw.cmd test
```

Expected: `Tests run: 11, Failures: 0, Errors: 0, Skipped: 0`.

| Test class                  | What it covers                                                  |
|-----------------------------|-----------------------------------------------------------------|
| `WebToolsTest`              | Each @Tool method (happy path + edge cases like blank/invalid zone) |
| `McpServerConfigTest`       | The `ToolCallbackProvider` exposes all 3 tools and they are callable |
| `McpClientControllerTest`   | `POST /chat` returns the ChatClient response via standalone MockMvc |

## Add a remote MCP server

Uncomment the relevant block in `application.properties`. Example
(filesystem MCP server via stdio):

```properties
spring.ai.mcp.client.stdio.connections.fs.command=npx
spring.ai.mcp.client.stdio.connections.fs.args[0]=-y
spring.ai.mcp.client.stdio.connections.fs.args[1]=@modelcontextprotocol/server-filesystem
spring.ai.mcp.client.stdio.connections.fs.args[2]=C:/work
```

Its tools become callbacks on the same ChatClient automatically.
