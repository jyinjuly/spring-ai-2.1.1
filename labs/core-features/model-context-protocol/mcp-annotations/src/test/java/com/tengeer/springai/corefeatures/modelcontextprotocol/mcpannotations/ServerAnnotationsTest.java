package com.tengeer.springai.corefeatures.modelcontextprotocol.mcpannotations;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Server Annotations](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FModel%20Context%20Protocol%2FMCP%20Annotations%2FServer%20Annotations.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ServerAnnotationsTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
