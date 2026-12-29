package com.tengeer.springai.integrations.documentreaders;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.jsoup.JsoupDocumentReader;
import org.springframework.ai.reader.jsoup.config.JsoupDocumentReaderConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;

/**
 * 对应文档：[HTML (jsoup)](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FHTML%20%28jsoup%29.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class HTMLJsoupTest {

    @LocalServerPort
    private int port;

    /**
     * [HTML (jsoup)](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FHTML%20(jsoup).md&block=lmatnq)
     */
    @Test
    void htmlReader() {
        JsoupDocumentReaderConfig readerConfig = JsoupDocumentReaderConfig.builder()
                .selector("article p")
                .charset("ISO-8859-1")
                .includeLinkUrls(true)
                .metadataTags(List.of("author", "date"))
                .additionalMetadata("source", "my-page.html")
                .build();

        JsoupDocumentReader jsoupDocumentReader = new JsoupDocumentReader("html/my-page.html", readerConfig);
        List<Document> documentList = jsoupDocumentReader.read();
        log.info(JSONObject.toJSONString(documentList));
    }
}
