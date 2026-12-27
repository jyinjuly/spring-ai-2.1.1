package com.tengeer.springai.corefeatures.toolcalling;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 对应文档：[Using MCP Tools](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FUsing%20MCP%20Tools.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UsingMCPToolsTest {

    @LocalServerPort
    private int port;

    @Autowired
    private SyncMcpToolCallbackProvider mcpTools;

    private final ChatClient chatClient;

    @Autowired
    public UsingMCPToolsTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Using MCP Tools](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FUsing%20MCP%20Tools.md&block=254oh9)
     */
    @Test
    void mcpTools() {
        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("你可以帮我查询一下北京今天的天气吗？")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(mcpTools)
                .call()
                .content();

        log.info(response);
    }

    /**
     * [Using MCP Tools](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FUsing%20MCP%20Tools.md&block=gqju5v)
     * {@link com.tengeer.springai.corefeatures.toolcalling.mcp.McpDateTimeTools}
     */
    @Test
    void localMcpServer() {
        // 1. 创建 RestClient，并显式配置 UTF-8 的 StringHttpMessageConverter
        RestClient restClient = RestClient.builder()
                .baseUrl("http://localhost:" + port)
                .configureMessageConverters(client -> {
                    client.registerDefaults();
                    client.addCustomConverter(new StringHttpMessageConverter(StandardCharsets.UTF_8));
                })
                .build();

        // ========== 1. initialize，获取 Session ID ==========
        String initBody = """
            {
              "jsonrpc": "2.0",
              "id": 1,
              "method": "initialize",
              "params": {
                "protocolVersion": "2025-03-26",
                "capabilities": {},
                "clientInfo": { "name": "restclient-test", "version": "1.0" }
              }
            }
            """;

        ResponseEntity<String> initResp = restClient.post()
                .uri("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .body(initBody)
                .retrieve()
                .toEntity(String.class);

        assertThat(initResp.getStatusCode().is2xxSuccessful()).isTrue();
        String sessionId = initResp.getHeaders().getFirst("Mcp-Session-Id");
        assertThat(sessionId).as("initialize 必须返回 Mcp-Session-Id").isNotBlank();
        log.info("Session ID = {}", sessionId);

        // ========== 2. tools/list ==========
        String listBody = """
            {"jsonrpc":"2.0","id":2,"method":"tools/list","params":{}}
           """;

        ResponseEntity<String> listResp = restClient.post()
                .uri("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .header("Mcp-Session-Id", sessionId)
                .body(listBody)
                .retrieve()
                .toEntity(String.class);

        assertThat(listResp.getStatusCode().is2xxSuccessful()).isTrue();
        String listResult = listResp.getBody();
        log.info("tools/list = {}", listResult);
        assertThat(listResult).contains("getCurrentDatetime").contains("setAlarm");

        // ========== 3. tools/call（调用 setAlarm） ==========
        String callBody = """
            {
              "jsonrpc": "2.0",
              "id": 3,
              "method": "tools/call",
              "params": {
                "name": "setAlarm",
                "arguments": {
                  "time": "2026-12-17T18:34:04+08:00"
                }
              }
            }
            """;

        ResponseEntity<String> callResp = restClient.post()
                .uri("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .header("Mcp-Session-Id", sessionId)
                .body(callBody)
                .retrieve()
                .toEntity(String.class);

        assertThat(callResp.getStatusCode().is2xxSuccessful()).isTrue();
        String callResult = callResp.getBody();
        log.info("tools/call = {}", callResult);
        assertThat(callResult).contains("Done");
    }

}
