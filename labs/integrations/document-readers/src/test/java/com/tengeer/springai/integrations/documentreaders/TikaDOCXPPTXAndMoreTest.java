package com.tengeer.springai.integrations.documentreaders;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;

/**
 * 对应文档：[Tika (DOCX, PPTX and More)](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FTika%20%28DOCX%2C%20PPTX%20and%20More%29.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TikaDOCXPPTXAndMoreTest {

    @LocalServerPort
    private int port;

    /**
     * [Tika (DOCX, PPTX and More)](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FTika%20(DOCX%2C%20PPTX%20and%20More).md&block=hp2oeo)
     */
    @Test
    void tikaDocumentReader() {
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader("docx/生涯发展报告_护理.docx");
        List<Document> documentList = tikaDocumentReader.read();
        log.info(JSONObject.toJSONString(documentList));
    }
}
