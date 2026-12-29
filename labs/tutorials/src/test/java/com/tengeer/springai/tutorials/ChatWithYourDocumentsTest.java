package com.tengeer.springai.tutorials;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;
import java.util.UUID;

/**
 * 对应文档：[Chat with Your Documents](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Tutorials%2FChat%20with%20Your%20Documents.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatWithYourDocumentsTest {

    @LocalServerPort
    private int port;

    @Autowired
    private VectorStore vectorStore;

    private final ChatClient chatClient;

    @Autowired
    public ChatWithYourDocumentsTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     * [Chat with Your Documents](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Tutorials%2FChat%20with%20Your%20Documents.md&block=ub36qg)
     */
    @BeforeEach
    void loadDocuments() {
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

        List<Document> documentList = pagePdfDocumentReader.read();
        List<Document> chunks = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build().apply(documentList);

        vectorStore.add(chunks);
    }

    /**
     * [Chat with Your Documents](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Tutorials%2FChat%20with%20Your%20Documents.md&block=ajqphi)
     */
    @Test
    void answerQuestionsFromTheDocument() {
        String sessionId = UUID.randomUUID().toString();

        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .filterExpression("file_name == '生涯发展报告_护理_李芊昊.pdf'")
                        .build())
                .build();
        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(questionAnswerAdvisor)
                .call()
                .content();

        log.info(content);
    }
}
