package com.tengeer.springai.corefeatures.retrievalaugmentedgeneration;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.template.st.StTemplateRenderer;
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
 * 对应文档：[Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RetrievalAugmentedGenerationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private VectorStore vectorStore;

    private final ChatClient chatClient;

    private final ChatClient.Builder pureChatClientBuilder;

    @Autowired
    public RetrievalAugmentedGenerationTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
        this.pureChatClientBuilder = chatClientBuilder.build().mutate();

        chatClient = chatClientBuilder
                .defaultAdvisors(SessionAdvisors
                        .builder(sessionService).sessionIdInToolContext(true)
                        .build())
                .build();
    }

    /**
     *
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
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=raft9m)
     */
    @Test
    void questionAnswerAdvisor() {
        String sessionId = UUID.randomUUID().toString();

        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=60fjyz)
     */
    @Test
    void questionAnswerAdvisorWithSearchRequest() {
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

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=bsyslk)
     */
    @Test
    void questionAnswerAdvisorWithDynamicFilterExpressions() {
        String sessionId = UUID.randomUUID().toString();

        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder().build())
                .build();

        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(questionAnswerAdvisor)
                .advisors(advisorSpec -> advisorSpec.param(QuestionAnswerAdvisor.FILTER_EXPRESSION, "file_name == '生涯发展报告_护理_李芊昊.pdf'"))
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=vm4n5i)
     */
    @Test
    void questionAnswerAdvisorWithCustomTemplate() {
        String sessionId = UUID.randomUUID().toString();

        PromptTemplate promptTemplate = PromptTemplate.builder()
                .renderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .template("""
                <query>
    
                Context information is below, surrounded by ---------------------
    
                ---------------------
                <question_answer_context>
                ---------------------
    
                Given the context and provided history information and not prior knowledge,
                reply to the user comment. If the answer is not in the context, inform
                the user that you can't answer the question.
                """)
                .build();

        QuestionAnswerAdvisor questionAnswerAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .promptTemplate(promptTemplate)
                .build();

        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(questionAnswerAdvisor)
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=ezwshy)
     */
    @Test
    void naiveRAG() {
        String sessionId = UUID.randomUUID().toString();

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.50)
                        .vectorStore(vectorStore)
                        .build())
                .build();

        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=ok23qv)
     */
    @Test
    void naiveRAGWithQueryAugmenter() {
        String sessionId = UUID.randomUUID().toString();

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.50)
                        .vectorStore(vectorStore)
                        .build())
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(true)
                        .build())
                .build();

        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=88jd1d)
     */
    @Test
    void naiveRAGWithFilterExpression() {
        String sessionId = UUID.randomUUID().toString();

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.50)
                        .vectorStore(vectorStore)
                        .build())
                .build();

        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(retrievalAugmentationAdvisor)
                .advisors(advisorSpec -> advisorSpec.param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, "file_name == '生涯发展报告_护理_李芊昊.pdf'"))
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=lf7qex)
     */
    @Test
    void advancedRAGQueryTransformation() {
        String sessionId = UUID.randomUUID().toString();

        RewriteQueryTransformer rewriteQueryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(this.pureChatClientBuilder).build(); // 原始 ChatClient.Builder 已经配置 SessionAdvisors，但这里无法传入 sessionId

        Query originalQuery = new Query("帮我查询一下李芊昊在哪所学校就读。");
        Query rewrittenQuery = rewriteQueryTransformer.transform(originalQuery);

        log.info("Original query: {}", originalQuery.text());
        log.info("Rewritten query: {}", rewrittenQuery.text());

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .queryTransformers(rewriteQueryTransformer)
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.50)
                        .vectorStore(vectorStore)
                        .build())
                .build();

        String content = this.chatClient.prompt(originalQuery.text())
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=5j1ust)
     */
    @Test
    void advancedRAGQueryExpansion() {
        String sessionId = UUID.randomUUID().toString();

        MultiQueryExpander multiQueryExpander = MultiQueryExpander.builder()
                .chatClientBuilder(this.pureChatClientBuilder)  // 原始 ChatClient.Builder 已经配置 SessionAdvisors，但这里无法传入 sessionId
                .numberOfQueries(3)
                .build();

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .queryExpander(multiQueryExpander)
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.50)
                        .vectorStore(vectorStore)
                        .build())
                .build();

        String content = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .content();

        log.info(content);
    }

    /**
     * [Retrieval Augmented Generation](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FRetrieval%20Augmented%20Generation.md&block=cr7tun)
     */
    @Test
    void retrievedDocumentsInTheResponse() {
        String sessionId = UUID.randomUUID().toString();

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.50)
                        .vectorStore(vectorStore)
                        .build())
                .build();

        ChatResponse chatResponse = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .chatResponse();

        log.info(JSONObject.toJSONString(chatResponse.getMetadata().get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT)));
    }

}
