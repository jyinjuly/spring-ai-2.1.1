package com.tengeer.springai.integrations.sessionandmemorystores;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Chat Memory Repositories (Legacy)](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FSession%20and%20Memory%20Stores%2FChat%20Memory%20Repositories%20%28Legacy%29.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatMemoryRepositoriesLegacyTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
