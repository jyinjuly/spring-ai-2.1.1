package com.tengeer.springai.integrations.documentreaders;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.util.List;

/**
 * 对应文档：[Markdown](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FMarkdown.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MarkdownTest {

    @LocalServerPort
    private int port;

    /**
     * [Markdown](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FMarkdown.md&block=7h92am)
     */
    @Test
    void markdownReader() {
        MarkdownDocumentReaderConfig readerConfig = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)
                .withIncludeCodeBlock(false)
                .withIncludeBlockquote(false)
                .withAdditionalMetadata("filename", "code.md")
                .build();

        MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader("markdown/code.md", readerConfig);
        List<Document> documentList = markdownDocumentReader.read();
        log.info(JSONObject.toJSONString(documentList));
    }

    /**
     * [Markdown](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Integrations%2FDocument%20Readers%2FMarkdown.md&block=upidor)
     * @throws IOException
     */
    @Test
    void readingMultipleFiles() throws IOException {
        Resource[] resources = new PathMatchingResourcePatternResolver().getResources("markdown/*.md");

        MarkdownDocumentReaderConfig readerConfig = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)
                .withIncludeCodeBlock(false)
                .withIncludeBlockquote(false)
                .withAdditionalMetadata("filename", "code.md")
                .build();

        MarkdownDocumentReader markdownDocumentReader = new MarkdownDocumentReader(List.of(resources), readerConfig);
        List<Document> documentList = markdownDocumentReader.read();
        log.info(JSONObject.toJSONString(documentList));
    }

}
