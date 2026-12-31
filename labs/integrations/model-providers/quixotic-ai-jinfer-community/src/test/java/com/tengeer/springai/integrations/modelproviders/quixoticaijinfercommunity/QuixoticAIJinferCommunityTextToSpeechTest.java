package com.tengeer.springai.integrations.modelproviders.quixoticaijinfercommunity;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * 对应文档：[Quixotic AI Jinfer (Community) Text to Speech](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FModel%20Providers%2FQuixotic%20AI%20Jinfer%20%28Community%29%2FQuixotic%20AI%20Jinfer%20%28Community%29%20Text%20to%20Speech.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class QuixoticAIJinferCommunityTextToSpeechTest {

    @LocalServerPort
    private int port;

    @Test
    void contextLoads() {
        // TODO: 根据对应文档补充测试实现。
    }
}
