package com.tengeer.springai.integrations.modelproviders.ollama;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Ollama Embeddings](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FModel%20Providers%2FOllama%2FOllama%20Embeddings.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OllamaEmbeddingsTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
