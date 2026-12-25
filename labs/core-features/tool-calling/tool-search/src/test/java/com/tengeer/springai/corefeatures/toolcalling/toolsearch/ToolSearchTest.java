package com.tengeer.springai.corefeatures.toolcalling.toolsearch;

import com.tengeer.springai.corefeatures.toolcalling.toolsearch.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.toolsearch.ToolSearchToolCallingAdvisor;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.toolsearch.index.vectorstore.VectorToolIndex;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.UUID;

/**
 * 对应文档：[Tool Search](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Search%2FTool%20Search.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ToolSearchTest {

    @LocalServerPort
    private int port;

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Autowired
    public ToolSearchTest(ChatClient.Builder chatClientBuilder, SessionService sessionService, VectorStore vectorStore) {
        this.vectorStore = vectorStore;

        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Tool Search](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Search%2FTool%20Search.md&block=mah24j)
     * {@link com.tengeer.springai.corefeatures.toolcalling.toolsearch.tools.WeatherTools}
     */
    @Test
    void toolSearchQuickStart() {
        ToolSearchToolCallingAdvisor toolCallingAdvisor = ToolSearchToolCallingAdvisor.builder()
                .toolIndex(new VectorToolIndex(vectorStore))
                .maxResults(5)
                .build();

        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("你可以帮我查询一下北京的天气吗？")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(toolCallingAdvisor)
                .tools(new WeatherTools())
                .call()
                .content();

        log.info(response);
    }

    /**
     * [Tool Search](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Search%2FTool%20Search.md&block=8me2xs)
     * {@link com.tengeer.springai.corefeatures.toolcalling.toolsearch.tools.WeatherTools}
     */
    @Test
    void toolSearchAutoConfiguration() {
        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("你可以帮我查询一下北京的天气吗？")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(new WeatherTools())
                .call()
                .content();

        log.info(response);
    }

}
