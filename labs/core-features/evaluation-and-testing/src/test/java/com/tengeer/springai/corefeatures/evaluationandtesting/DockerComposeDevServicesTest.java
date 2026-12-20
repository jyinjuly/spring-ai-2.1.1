package com.tengeer.springai.corefeatures.evaluationandtesting;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Docker Compose Dev Services](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FEvaluation%20and%20Testing%2FDocker%20Compose%20Dev%20Services.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DockerComposeDevServicesTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
