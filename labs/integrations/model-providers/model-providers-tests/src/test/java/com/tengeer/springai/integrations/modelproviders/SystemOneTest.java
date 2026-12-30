package com.tengeer.springai.integrations.modelproviders;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.DecisionPrompt;
import org.springframework.ai.decision.DecisionResponse;
import org.springframework.ai.decision.question.ChoiceQuestion;
import org.springframework.ai.decision.question.ScoreQuestion;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.Map;

/**
 * 对应文档：[System One](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FModel%20Providers%2FSystem%20One.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SystemOneTest {

    @LocalServerPort
    private int port;

    @Autowired
    private DecisionModel decisionModel;

    /**
     * [System One](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FModel%20Providers%2FSystem%20One.md&block=1b61b0)
     */
    @Test
    void triage() {
        Map<String, String> options = Map.of(
                "delivery", "订单在哪里，或者何时送达", "product", "客户收到的物品有问题",
                "account", "登录、地址或支付详情", "other", "以上都不是");

        String[] labels = {"unhappy", "neutral", "happy"};

        DecisionResponse response = decisionModel.call(DecisionPrompt.builder()
                .text("我的新耳机昨天到了，但是左边坏了。我可以退款吗？")
                .question("defect", YesNoQuestion.builder()
                        .text("客户是否报告了缺陷/故障？")
                        .whenYes("物品的一部分无法正常工作")
                        .whenNo("物品工作正常，消息是关于其他事情的")
                        .build())
                .question("topic", ChoiceQuestion.builder()
                        .text("这条消息是关于什么的？")
                        .options()
                        .option("delivery", "订单在哪里，或者何时送达")
                        .option("product", "客户收到的物品有问题")
                        .option("account", "登录、地址或支付详情")
                        .option("other", "以上都不是")
                        .build())
                .question("satisfaction", ScoreQuestion.of("客户有多满意？", labels))
                .build());

        boolean defect = response.getYesNo("defect").isYes();
        String topic = response.getChoice("topic").getValue();
        int satisfaction = response.getScore("satisfaction").getNearestLevel();

        log.info("客户是否报告了缺陷/故障？{}", defect ? "是" : "否");
        log.info("这条消息是关于什么的？{}", options.get(topic));
        log.info("客户有多满意？{}", labels[satisfaction]);
    }
}
