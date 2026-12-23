package com.tengeer.springai.corefeatures.toolcalling;

import com.alibaba.fastjson.JSONObject;
import com.tengeer.springai.corefeatures.toolcalling.advisor.ToolCallObservingAdvisor;
import com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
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
import java.util.concurrent.atomic.AtomicReference;

/**
 * 对应文档：[ToolCallingAdvisor](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FToolCallingAdvisor.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ToolCallingAdvisorTest {

    @LocalServerPort
    private int port;

    private final ChatClient chatClient;

    @Autowired
    public ToolCallingAdvisorTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [ToolCallingAdvisor](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FToolCallingAdvisor.md&block=grsquq)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools}
     */
    @Test
    void userControlledStreaming() {
        ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();
        ToolCallback[] tools = ToolCallbacks.from(new WeatherTools());
        ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder().toolCallbacks(tools).build();

        String userMessage = "你可以帮我查询一下北京的天气吗？";
        String sessionId = UUID.randomUUID().toString();
        Prompt prompt = new Prompt(List.of(new UserMessage(userMessage)), chatOptions);

        AtomicReference<ChatClientResponse> ref = new AtomicReference<>();
        new ChatClientMessageAggregator().aggregateChatClientResponse(
                chatClient.prompt()
                        .messages(prompt.getInstructions())
                        .tools(tools)
                        .advisors(SessionAdvisors.session(sessionId))
                        .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
                        .stream()
                        .chatClientResponse()
                        .doOnNext(chunk -> log.info(JSONObject.toJSONString(chunk.chatResponse()))),  // side-channel emission
                ref::set
        ).blockLast();

        ChatClientResponse response = ref.get();

        while (response.chatResponse() != null && response.chatResponse().hasToolCalls()) {
            ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response.chatResponse());
            prompt = new Prompt(result.conversationHistory(), chatOptions);

            AtomicReference<ChatClientResponse> nextRef = new AtomicReference<>();
            new ChatClientMessageAggregator().aggregateChatClientResponse(
                    chatClient.prompt()
                            .messages(result.conversationHistory())
                            .tools(tools)
                            .advisors(SessionAdvisors.session(sessionId))
                            .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
                            .stream()
                            .chatClientResponse()
                            .doOnNext(chunk -> log.info(JSONObject.toJSONString(chunk.chatResponse()))),
                    nextRef::set
            ).blockLast();

            response = nextRef.get();
        }
    }

    /**
     * [ToolCallingAdvisor](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FToolCallingAdvisor.md&block=x5hmd0)
     * {@link com.tengeer.springai.corefeatures.toolcalling.advisor.ToolCallObservingAdvisor}
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools}
     */
    @Test
    void customizedAdvisorInsideLoop() {
        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("你可以帮我查询一下北京的天气吗？")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(new ToolCallObservingAdvisor(chatClientResponse -> log.info(JSONObject.toJSONString(chatClientResponse.chatResponse()))))
                .tools(new WeatherTools())
                .call()
                .content();

        log.info(response);
    }

}
