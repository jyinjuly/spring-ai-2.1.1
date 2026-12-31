package com.tengeer.springai.integrations.modelproviders.googlegenai;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Google GenAI Image Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FModel%20Providers%2FGoogle%20GenAI%2FGoogle%20GenAI%20Image%20Generation.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GoogleGenAIImageGenerationTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
