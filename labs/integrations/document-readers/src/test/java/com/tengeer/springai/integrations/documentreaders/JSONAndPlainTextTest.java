package com.tengeer.springai.integrations.documentreaders;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[JSON and Plain Text](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FJSON%20and%20Plain%20Text.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class JSONAndPlainTextTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
