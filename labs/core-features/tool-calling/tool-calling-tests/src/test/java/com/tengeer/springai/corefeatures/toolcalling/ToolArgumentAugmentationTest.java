package com.tengeer.springai.corefeatures.toolcalling;

import com.tengeer.springai.corefeatures.toolcalling.augmentation.AgentThinking;
import com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.augment.AugmentedToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.UUID;

/**
 * 对应文档：[Tool Argument Augmentation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Argument%20Augmentation.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ToolArgumentAugmentationTest {

    @LocalServerPort
    private int port;

    private final ChatClient chatClient;

    @Autowired
    public ToolArgumentAugmentationTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Tool Argument Augmentation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Argument%20Augmentation.md&block=8fm8r1)
     * {@link com.tengeer.springai.corefeatures.toolcalling.augmentation.AgentThinking}
     */
    @Test
    void augmentedToolCallbackProvider() {
        AugmentedToolCallbackProvider<AgentThinking> callbackProvider = AugmentedToolCallbackProvider.<AgentThinking>builder()
                .toolObject(new WeatherTools())             // 包装原始工具
                .argumentType(AgentThinking.class)          // 增强模式类型
                .argumentConsumer(event -> { // 增强内容的可选消费者
                    AgentThinking thinking = event.arguments();
                    log.info("Tool: {} | Confidence: {} | Reasoning: {}", event.toolDefinition().name(), thinking.confidence(), thinking.innerThought());
                })
                .removeExtraArgumentsAfterProcessing(true)
                .build();

        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("你可以帮我查询一下北京的天气吗？")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(callbackProvider)
                .call()
                .content();

        log.info(response);
    }

}
