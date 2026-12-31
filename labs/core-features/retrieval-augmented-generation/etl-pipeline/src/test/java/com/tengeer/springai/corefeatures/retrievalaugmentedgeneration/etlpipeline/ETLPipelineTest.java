package com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.etlpipeline;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;

/**
 * 对应文档：[ETL Pipeline](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FETL%20Pipeline%2FETL%20Pipeline.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ETLPipelineTest {

    @LocalServerPort
    private int port;

    @Autowired
    private VectorStore vectorStore;

    /**
     * [ETL Pipeline](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FETL%20Pipeline%2FETL%20Pipeline.md&block=s9hvox)
     */
    @Test
    void documentReader() {
        PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(
                "pdf/生涯发展报告_护理_李芊昊.pdf",
                PdfDocumentReaderConfig.builder()
                        .withPagesPerDocument(PdfDocumentReaderConfig.ALL_PAGES)
                        .withPageTopMargin(0)
                        .withPageBottomMargin(0)
                        .build());

        List<Document> documentList = pagePdfDocumentReader.read();
        log.info(JSONObject.toJSONString(documentList));
    }

    /**
     * [ETL Pipeline](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FETL%20Pipeline%2FETL%20Pipeline.md&block=0unmw7)
     */
    @Test
    void documentTransformer() {
        PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(
                "pdf/生涯发展报告_护理_李芊昊.pdf",
                PdfDocumentReaderConfig.builder()
                        .withPagesPerDocument(PdfDocumentReaderConfig.ALL_PAGES)
                        .withPageTopMargin(0)
                        .withPageBottomMargin(0)
                        .build());

        List<Document> originalDocumentList = pagePdfDocumentReader.read();

        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkOverlap(200)
                .build();

        List<Document> splitedDocumentList = tokenTextSplitter.apply(originalDocumentList);
        log.info(JSONObject.toJSONString(splitedDocumentList));
    }

    /**
     * [ETL Pipeline](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FETL%20Pipeline%2FETL%20Pipeline.md&block=4e4di0)
     */
    @Test
    void documentWriter() {
        FilterExpressionBuilder expressionBuilder = new FilterExpressionBuilder();
        Filter.Expression expression = expressionBuilder.eq("file_name", "生涯发展报告_护理_李芊昊.pdf").build();
        vectorStore.delete(expression);

        PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(
                "pdf/生涯发展报告_护理_李芊昊.pdf",
                PdfDocumentReaderConfig.builder()
                        .withPagesPerDocument(PdfDocumentReaderConfig.ALL_PAGES)
                        .withPageTopMargin(0)
                        .withPageBottomMargin(0)
                        .build());

        List<Document> originalDocumentList = pagePdfDocumentReader.read();

        TokenTextSplitter tokenTextSplitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build();

        List<Document> splitedDocumentList = tokenTextSplitter.apply(originalDocumentList);

        vectorStore.add(splitedDocumentList);
    }
}
