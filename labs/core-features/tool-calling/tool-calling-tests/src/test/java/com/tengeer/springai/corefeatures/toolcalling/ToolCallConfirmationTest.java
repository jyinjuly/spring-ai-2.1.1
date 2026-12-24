package com.tengeer.springai.corefeatures.toolcalling;

import com.tengeer.springai.corefeatures.toolcalling.tools.BookingTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.*;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 对应文档：[Tool Call Confirmation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Call%20Confirmation.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ToolCallConfirmationTest {

    @LocalServerPort
    private int port;

    private final ChatClient chatClient;
    private final ToolCallingManager toolCallingManager;

    @Autowired
    public ToolCallConfirmationTest(ChatClient.Builder chatClientBuilder, SessionService sessionService, ToolCallingManager toolCallingManager) {
        this.toolCallingManager = toolCallingManager;

        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Tool Call Confirmation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Call%20Confirmation.md&block=1yapy2)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.BookingTools}
     */
    @Test
    void recognizingAPausedReply() {
        String sessionId = UUID.randomUUID().toString();

        ChatResponse chatResponse = this.chatClient
                .prompt()
                .user("帮我预定一个明天的 VX205 航班")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(new BookingTools())
                .call()
                .chatResponse();

        List<String> awaiting = ToolCallDecisions.awaitingDecision(chatResponse); // 工具调用键
        if (!awaiting.isEmpty()) {
            List<AssistantMessage.ToolCall> toolCalls = chatResponse.getResult().getOutput().getToolCalls();
            toolCalls.forEach(toolCall -> log.info("需要调用工具：{}，是否允许？", toolCall.name()));
        }

    }

    /**
     * [Tool Call Confirmation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Call%20Confirmation.md&block=nhewew)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.BookingTools}
     */
    @Test
    void recognizingAPausedReplyStreaming() {
        String sessionId = UUID.randomUUID().toString();

        List<ChatResponse> chatResponseList = this.chatClient
                .prompt()
                .user("帮我预定一个明天的 VX205 航班")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(new BookingTools())
                .stream()
                .chatResponse()
                .collectList()
                .block();

        ChatResponse chatResponse = chatResponseList.getLast();
        List<String> awaiting = ToolCallDecisions.awaitingDecision(chatResponse);  // 工具调用键
        if (!awaiting.isEmpty()) {
            List<AssistantMessage.ToolCall> toolCalls = chatResponse.getResult().getOutput().getToolCalls();
            toolCalls.forEach(toolCall -> log.info("需要调用工具：{}，是否允许？", toolCall.name()));
        }
    }

    /**
     * [Tool Call Confirmation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Call%20Confirmation.md&block=2pa6v6)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.BookingTools}
     */
    @Test
    void resumingTheConversationBySessionMemoryAdvisor() {
        String sessionId = UUID.randomUUID().toString();

        ChatResponse chatResponse = this.chatClient
                .prompt()
                .user("帮我预定一个明天的 VX205 航班")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(new BookingTools())
                .call()
                .chatResponse();

        List<String> awaiting = ToolCallDecisions.awaitingDecision(chatResponse); // 工具调用键

        if (!awaiting.isEmpty()) {
            List<ToolCallDecision> toolCallDecisionList = new ArrayList<>();
            List<AssistantMessage.ToolCall> toolCalls = chatResponse.getResult().getOutput().getToolCalls();
            toolCalls.forEach(toolCall -> { // 模拟用户授权过程
                log.info("需要调用工具：{}，是否允许？", toolCall.name());
                log.info("允许！");
                toolCallDecisionList.add(ToolCallDecision.allow(toolCall.id()));
            });
            ToolCallDecisions toolCallDecisions = new ToolCallDecisions(toolCallDecisionList);

            ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder().toolCallbacks(ToolCallbacks.from(new BookingTools())).build();
            ToolExecutionResult result = toolCallingManager.executeToolCalls(new Prompt(List.of(), chatOptions), chatResponse, toolCallDecisions);

            String answer = chatClient.prompt()
                    .messages(result.conversationHistory().getLast())
                    .advisors(SessionAdvisors.session(sessionId))
                    .call()
                    .content();

            log.info(answer);
        }
    }

}
