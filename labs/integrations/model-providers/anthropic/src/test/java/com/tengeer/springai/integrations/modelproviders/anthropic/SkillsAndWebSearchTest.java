package com.tengeer.springai.integrations.modelproviders.anthropic;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Skills and Web Search](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FModel%20Providers%2FAnthropic%2FSkills%20and%20Web%20Search.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SkillsAndWebSearchTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
