package com.tengeer.springai.corefeatures.toolcalling;

import com.alibaba.fastjson.JSONObject;
import com.tengeer.springai.corefeatures.toolcalling.tools.DateTimeTools;
import com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.MessageAggregator;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 对应文档：[Tool Calling with ChatModel](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Calling%20with%20ChatModel.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ToolCallingWithChatModelTest {

    @LocalServerPort
    private int port;

    @Value("${spring.ai.deepseek.api-key}")
    private String deepseekApiKey;

    @Autowired
    private SyncMcpToolCallbackProvider mcpTools;

    private final ChatClient chatClient;
    private final ChatModel chatModel;

    @Autowired
    public ToolCallingWithChatModelTest(ChatClient.Builder chatClientBuilder, SessionService sessionService, ChatModel chatModel) {
        this.chatModel = chatModel;
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Tool Calling with ChatModel](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Calling%20with%20ChatModel.md&block=klieos)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.DateTimeTools}
     */
    @Test
    void perRequestTools() {
        ToolCallback[] tools = ToolCallbacks.from(new DateTimeTools());

        DeepSeekChatOptions deepSeekChatOptions = DeepSeekChatOptions.builder()
                .toolCallbacks(tools)
                .build();

        ChatResponse response = this.chatModel.call(new Prompt("明天是星期几？", deepSeekChatOptions));
        log.info("需要调用工具：{}，是否允许？", response.getResults().getFirst().getOutput().getToolCalls().getFirst().name());
    }

    /**
     * [Tool Calling with ChatModel](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Calling%20with%20ChatModel.md&block=nl77mf)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.DateTimeTools}
     */
    @Test
    void defaultTools() {
        DeepSeekApi deepSeekApi = DeepSeekApi.builder()
                .apiKey(deepseekApiKey)
                .build();

        ChatModel chatModel = DeepSeekChatModel.builder()
                .deepSeekApi(deepSeekApi)
                .options(DeepSeekChatOptions.builder()
                        .model("deepseek-flash")
                        .toolCallbacks(ToolCallbacks.from(new DateTimeTools()))
                        .build())
                .build();

        ChatResponse response = chatModel.call(new Prompt("明天是星期几？"));
        log.info("需要调用工具：{}，是否允许？", response.getResults().getFirst().getOutput().getToolCalls().getFirst().name());
    }

    /**
     * [Tool Calling with ChatModel](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Calling%20with%20ChatModel.md&block=bft9i9)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.DateTimeTools}
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools}
     */
    @Test
    void requestOptionsReplaceTheDefaultOptions() {
        DeepSeekApi deepSeekApi = DeepSeekApi.builder()
                .apiKey(deepseekApiKey)
                .build();

        ChatModel chatModel = DeepSeekChatModel.builder()
                .deepSeekApi(deepSeekApi)
                .options(DeepSeekChatOptions.builder()
                        .model("deepseek-flash")
                        .toolCallbacks(ToolCallbacks.from(new DateTimeTools()))
                        .build())
                .build();

        DeepSeekChatOptions defaultOptions = (DeepSeekChatOptions) chatModel.getOptions();

        List<ToolCallback> tools = new ArrayList<>();
        if (defaultOptions.getToolCallbacks() != null) {
            tools.addAll(defaultOptions.getToolCallbacks());
        }
        tools.addAll(List.of(ToolCallbacks.from(new WeatherTools())));

        DeepSeekChatOptions perRequestOptions = defaultOptions.mutate()
                .toolCallbacks(tools)
                .build();
        ChatResponse response = chatModel.call(new Prompt("明天是星期几？", perRequestOptions));
        log.info("需要调用工具：{}，是否允许？", response.getResults().getFirst().getOutput().getToolCalls().getFirst().name());
    }

    /**
     * [Tool Calling with ChatModel](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Calling%20with%20ChatModel.md&block=g6dagh)
     */
    @Test
    void drivingTheLoopManuallyBlocking() {
        DefaultToolCallingManager toolCallingManager = ToolCallingManager.builder().build();
        DeepSeekChatOptions deepSeekChatOptions = DeepSeekChatOptions.builder()
                .toolCallbacks(mcpTools.getToolCallbacks())
                .build();

        Prompt prompt = new Prompt("北京和石家庄明天的天气怎么样？", deepSeekChatOptions);
        ChatResponse response = this.chatModel.call(prompt);

        while (response.hasToolCalls()) {
            ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response);
            if (result.returnDirect()) {
                break; // the tool results are the answer, see Return Direct
            }
            prompt = new Prompt(result.conversationHistory(), deepSeekChatOptions);
            response = chatModel.call(prompt);
        }

        log.info(response.getResult().getOutput().getText());
    }

    /**
     * [Tool Calling with ChatModel](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Calling%20with%20ChatModel.md&block=09g1mo)
     */
    @Test
    void drivingTheLoopManuallyStreaming() {
        DefaultToolCallingManager toolCallingManager = ToolCallingManager.builder().build();
        DeepSeekChatOptions deepSeekChatOptions = DeepSeekChatOptions.builder()
                .toolCallbacks(mcpTools.getToolCallbacks())
                .build();

        Prompt prompt = new Prompt("北京和石家庄明天的天气怎么样？", deepSeekChatOptions);

        while (true) {
            AtomicReference<ChatResponse> aggregated = new AtomicReference<>();
            new MessageAggregator()
                    .aggregate(chatModel.stream(prompt).doOnNext(chunk -> log.info(JSONObject.toJSONString(chunk))), aggregated::set)
                    .blockLast();

            ChatResponse response = aggregated.get();
            log.info(response.getResult().getOutput().getText());

            if (!response.hasToolCalls()) {
                break;
            }
            ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response);
            if (result.returnDirect()) {
                break;
            }
            prompt = new Prompt(result.conversationHistory(), deepSeekChatOptions);
        }
    }

}