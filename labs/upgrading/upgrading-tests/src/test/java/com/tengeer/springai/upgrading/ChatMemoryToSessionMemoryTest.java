package com.tengeer.springai.upgrading;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Chat Memory to Session Memory](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Upgrading%2FChat%20Memory%20to%20Session%20Memory.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatMemoryToSessionMemoryTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
