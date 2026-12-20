package com.tengeer.springai.corefeatures.agents;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Agent＜I, O＞ (Incubating)](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FAgents%2FAgent%EF%BC%9CI%2C%20O%EF%BC%9E%20%28Incubating%29.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AgentIOIncubatingTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
