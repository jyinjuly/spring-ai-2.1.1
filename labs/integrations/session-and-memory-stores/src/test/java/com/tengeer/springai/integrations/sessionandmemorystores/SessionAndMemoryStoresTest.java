package com.tengeer.springai.integrations.sessionandmemorystores;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Session and Memory Stores](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FSession%20and%20Memory%20Stores%2FSession%20and%20Memory%20Stores.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SessionAndMemoryStoresTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
