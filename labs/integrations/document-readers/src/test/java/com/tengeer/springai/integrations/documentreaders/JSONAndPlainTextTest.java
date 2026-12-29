package com.tengeer.springai.integrations.documentreaders;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.util.List;

/**
 * 对应文档：[JSON and Plain Text](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FJSON%20and%20Plain%20Text.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class JSONAndPlainTextTest {

    @LocalServerPort
    private int port;

    /**
     * [JSON and Plain Text](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FJSON%20and%20Plain%20Text.md&block=v24exe)
     */
    @Test
    void jsonReader() {
        Resource resource = new ClassPathResource("json/bikes.json");
        JsonReader jsonReader = new JsonReader(resource, "description");
        List<Document> documentList = jsonReader.read();
        log.info(JSONObject.toJSONString(documentList));
    }

    /**
     * [JSON and Plain Text](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FJSON%20and%20Plain%20Text.md&block=3jkzt6)
     */
    @Test
    void usingJsonPointers() {
        Resource resource = new ClassPathResource("json/bikes.json");
        JsonReader jsonReader = new JsonReader(resource);
        List<Document> documentList = jsonReader.get("/0");
        log.info(JSONObject.toJSONString(documentList));
    }

    /**
     * [JSON and Plain Text](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FJSON%20and%20Plain%20Text.md&block=rch6w0)
     */
    @Test
    void textReader() {
        TextReader textReader = new TextReader("text/红楼梦节选.txt");
        textReader.getCustomMetadata().put("filename", "红楼梦节选.txt");
        List<Document> documentList = textReader.read();
        log.info(JSONObject.toJSONString(documentList));
        List<Document> splitDocuments = TokenTextSplitter.builder()
                .withChunkSize(50)
                .build().apply(documentList);
        log.info(JSONObject.toJSONString(splitDocuments));
    }
}
