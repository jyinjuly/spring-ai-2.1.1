package com.tengeer.springai.corefeatures.toolcalling;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Tool Argument Augmentation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FTool%20Calling%2FTool%20Argument%20Augmentation.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ToolArgumentAugmentationTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
