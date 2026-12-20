package com.tengeer.springai.upgrading.upgradenotes;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Upgrading to 2.0](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Upgrading%2FUpgrade%20Notes%2FUpgrading%20to%202.0.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UpgradingTo20Test {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
