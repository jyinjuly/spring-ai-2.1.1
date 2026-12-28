package com.tengeer.springai.corefeatures.toolcalling;

import com.tengeer.springai.corefeatures.toolcalling.tools.CustomerTools;
import com.tengeer.springai.corefeatures.toolcalling.tools.UserTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;
import java.util.UUID;

/**
 * 对应文档：[Tool Specification Reference](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Specification%20Reference.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ToolSpecificationReferenceTest {

    @LocalServerPort
    private int port;

    private final ChatClient chatClient;

    @Autowired
    public ToolSpecificationReferenceTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Tool Specification Reference](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Specification%20Reference.md&block=6khpug)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.CustomerTools}
     */
    @Test
    void toolContext() {
        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("Tell me more about the customer with ID 42")
                .tools(new CustomerTools())
                .advisors(SessionAdvisors.session(sessionId))
                .toolContext(Map.of("tenantId", "acme"))
                .call()
                .content();

        log.info(response);
    }

    /**
     * [Tool Specification Reference](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Specification%20Reference.md&block=2safbi)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.UserTools}
     */
    @Test
    void returnDirect() {
        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("Tell me more about the user with ID 42")
                .tools(new UserTools())
                .advisors(SessionAdvisors.session(sessionId))
                .call()
                .content();

        log.info(response);
    }

}
