package com.tengeer.springai.upgrading.upgradenotes;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Pre-1.0 Archive](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Upgrading%2FUpgrade%20Notes%2FPre-1.0%20Archive.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class Pre10ArchiveTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
