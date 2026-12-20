package com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.vectorstoreapi;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Batching and Schema Initialization](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FVector%20Store%20API%2FBatching%20and%20Schema%20Initialization.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BatchingAndSchemaInitializationTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
