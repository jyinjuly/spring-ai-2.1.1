package com.tengeer.springai.corefeatures.toolcalling;

import com.tengeer.springai.corefeatures.toolcalling.tools.CurrencyExchangeTools;
import com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.method.MethodToolCallback;
import org.springframework.ai.tool.support.ToolDefinitions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.client.RestClient;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * 对应文档：[Defining Tools](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FDefining%20Tools.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DefiningToolsTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ToolCallback getWeather;

    private final ChatClient chatClient;

    @Autowired
    public DefiningToolsTest(ChatClient.Builder chatClientBuilder, SessionService sessionService, RestClient.Builder restClientBuilder) {
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Defining Tools](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FDefining%20Tools.md&block=1vpt8f)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.WeatherTools}
     */
    @Test
    void methodToolCallback() {
        Method method = ReflectionUtils.findMethod(WeatherTools.class, "getWeather", String.class);
        MethodToolCallback toolCallback = MethodToolCallback.builder()
                .toolDefinition(ToolDefinitions.builder(method)
                        .description("获取某个城市的天气")
                        .build())
                .toolMethod(method)
                .toolObject(new WeatherTools()) // toolObject 对实例方法是必需的，对静态方法是可选的。
                .build();

        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("你可以帮我查询一下北京的天气吗？")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(toolCallback)
                .call()
                .content();

        log.info(response);
    }

    /**
     * [Defining Tools](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FDefining%20Tools.md&block=j89kro)
     * {@link com.tengeer.springai.corefeatures.toolcalling.tools.CurrencyExchangeTools}
     */
    @Test
    void functionToolCallback() {
        CurrencyExchangeTools currencyExchangeTools = new CurrencyExchangeTools();
        FunctionToolCallback<CurrencyExchangeTools.CurrentExchangeRequest, String> toolCallback = FunctionToolCallback
                .builder("exchangeCurrency", currencyExchangeTools::exchange)
                .description("计算两种货币之间的汇率换算")
                .inputType(CurrencyExchangeTools.CurrentExchangeRequest.class)
                .build();

        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("帮我算一下 1000 人民币能换多少美元？")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(toolCallback)
                .call()
                .content();

        log.info(response);
    }

    /**
     * [Defining Tools](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FDefining%20Tools.md&block=9hmxlc)
     * {@link com.tengeer.springai.corefeatures.toolcalling.config.WeatherToolsConfig}
     */
    @Test
    void toolCallbackBean() {
        String sessionId = UUID.randomUUID().toString();

        String response = this.chatClient
                .prompt("你可以帮我查询一下北京的天气吗？")
                .advisors(SessionAdvisors.session(sessionId))
                .tools(getWeather)
                .call()
                .content();

        log.info(response);
    }

}
