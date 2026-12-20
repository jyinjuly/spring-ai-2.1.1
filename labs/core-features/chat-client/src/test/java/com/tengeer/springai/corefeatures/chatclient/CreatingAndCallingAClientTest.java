package com.tengeer.springai.corefeatures.chatclient;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Creating and Calling a Client](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FChatClient%2FCreating%20and%20Calling%20a%20Client.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreatingAndCallingAClientTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
