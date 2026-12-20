package com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.vectorstoreapi;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Understanding Vectors](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FVector%20Store%20API%2FUnderstanding%20Vectors.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UnderstandingVectorsTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
