package com.tengeer.springai.corefeatures.modelcontextprotocol;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Model Context Protocol](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FModel%20Context%20Protocol%2FModel%20Context%20Protocol.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ModelContextProtocolTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
