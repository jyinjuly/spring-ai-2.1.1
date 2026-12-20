package com.tengeer.springai.upgrading;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Anthropic Module to the Official SDK](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Upgrading%2FAnthropic%20Module%20to%20the%20Official%20SDK.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AnthropicModuleToTheOfficialSDKTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
