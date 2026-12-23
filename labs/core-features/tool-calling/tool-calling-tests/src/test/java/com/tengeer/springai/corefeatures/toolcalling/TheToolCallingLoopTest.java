package com.tengeer.springai.corefeatures.toolcalling;

import com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;
import java.util.UUID;

/**
 * 对应文档：[The Tool Calling Loop](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FThe%20Tool%20Calling%20Loop.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TheToolCallingLoopTest {

    @LocalServerPort
    private int port;

    private final ChatClient chatClient;

    @Autowired
    public TheToolCallingLoopTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [The Tool Calling Loop](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FThe%20Tool%20Calling%20Loop.md&block=32ibap)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools}
     */
    @Test
    void userControlledToolExecution() {
        ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();
        ToolCallback[] tools = ToolCallbacks.from(new WeatherTools());
        ToolCallingChatOptions.Builder<?> chatOptionsBuilder = ToolCallingChatOptions.builder().toolCallbacks(tools);

        String userMessage = "你可以帮我查询一下北京的天气吗？";

        String sessionId = UUID.randomUUID().toString();

        ChatClientResponse response = chatClient.prompt()
                .user(userMessage)
                .options(chatOptionsBuilder)
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false)) // 关闭工具循环顾问自动注册，需要手动处理工具循环
                .call()
                .chatClientResponse();

        ToolCallingChatOptions chatOptions = chatOptionsBuilder.build();
        Prompt prompt = new Prompt(List.of(new UserMessage(userMessage)), chatOptions);
        while (response.chatResponse() != null && response.chatResponse().hasToolCalls()) { // 手动处理工具循环
            ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response.chatResponse());
            prompt = new Prompt(result.conversationHistory(), chatOptions);
            response = chatClient.prompt()
                    .messages(result.conversationHistory())
                    .options(chatOptionsBuilder)
                    .advisors(SessionAdvisors.session(sessionId))
                    .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
                    .call()
                    .chatClientResponse();
        }

    }

}
