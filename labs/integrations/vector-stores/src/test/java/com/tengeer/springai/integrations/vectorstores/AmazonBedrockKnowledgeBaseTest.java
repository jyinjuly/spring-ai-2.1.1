package com.tengeer.springai.integrations.vectorstores;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Amazon Bedrock Knowledge Base](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FVector%20Stores%2FAmazon%20Bedrock%20Knowledge%20Base.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AmazonBedrockKnowledgeBaseTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
