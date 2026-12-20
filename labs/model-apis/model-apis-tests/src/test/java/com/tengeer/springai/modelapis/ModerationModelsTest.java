package com.tengeer.springai.modelapis;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Moderation Models](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Model%20APIs%2FModeration%20Models.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ModerationModelsTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
