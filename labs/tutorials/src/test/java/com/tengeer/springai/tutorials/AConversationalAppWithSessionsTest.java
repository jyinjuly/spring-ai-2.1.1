package com.tengeer.springai.tutorials;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[A Conversational App with Sessions](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Tutorials%2FA%20Conversational%20App%20with%20Sessions.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AConversationalAppWithSessionsTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
