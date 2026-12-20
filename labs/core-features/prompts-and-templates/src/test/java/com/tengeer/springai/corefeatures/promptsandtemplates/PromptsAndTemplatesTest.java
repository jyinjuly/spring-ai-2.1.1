package com.tengeer.springai.corefeatures.promptsandtemplates;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Prompts and Templates](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FPrompts%20and%20Templates%2FPrompts%20and%20Templates.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PromptsAndTemplatesTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
