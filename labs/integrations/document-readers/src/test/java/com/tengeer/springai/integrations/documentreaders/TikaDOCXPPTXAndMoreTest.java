package com.tengeer.springai.integrations.documentreaders;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Tika (DOCX, PPTX and More)](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FTika%20%28DOCX%2C%20PPTX%20and%20More%29.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TikaDOCXPPTXAndMoreTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
