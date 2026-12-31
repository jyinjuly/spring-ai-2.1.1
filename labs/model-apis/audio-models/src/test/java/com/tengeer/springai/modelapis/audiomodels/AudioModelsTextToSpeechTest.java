package com.tengeer.springai.modelapis.audiomodels;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Audio Models Text to Speech](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Model%20APIs%2FAudio%20Models%2FAudio%20Models%20Text%20to%20Speech.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AudioModelsTextToSpeechTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
