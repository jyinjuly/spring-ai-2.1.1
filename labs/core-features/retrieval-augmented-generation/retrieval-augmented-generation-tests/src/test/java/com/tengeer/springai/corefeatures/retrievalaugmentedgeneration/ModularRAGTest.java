package com.tengeer.springai.corefeatures.retrievalaugmentedgeneration;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.TranslationQueryTransformer;
import org.springframework.ai.rag.retrieval.join.ConcatenationDocumentJoiner;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;
import java.util.Map;

/**
 * 对应文档：[Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md)
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ModularRAGTest {

    @LocalServerPort
    private int port;

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    private DecisionModel decisionModel;

    private final ChatClient chatClient;

    private final ChatClient.Builder pureChatClientBuilder;

    @Autowired
    public ModularRAGTest(ChatClient.Builder chatClientBuilder, SessionService sessionService) {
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
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=pzy7d1)
     */
    @Test
    void compressionQueryTransformer() {
        Query originalQuery = Query.builder()
                .text("And what is its second largest city?")
                .history(new UserMessage("What is the capital of Denmark?"),
                        new AssistantMessage("Copenhagen is the capital of Denmark."))
                .build();

        QueryTransformer queryTransformer = CompressionQueryTransformer.builder()
                .chatClientBuilder(this.pureChatClientBuilder)
                .build();

        Query transformedQuery = queryTransformer.transform(originalQuery);

        log.info("Original query: {}", originalQuery.text());
        log.info("Transformed query: {}", transformedQuery.text());
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=3k16oh)
     */
    @Test
    void rewriteQueryTransformer() {
        Query originalQuery = new Query("I'm studying machine learning. What is an LLM?");

        QueryTransformer queryTransformer = RewriteQueryTransformer.builder()
                .chatClientBuilder(this.pureChatClientBuilder)
                .build();

        Query transformedQuery = queryTransformer.transform(originalQuery);

        log.info("Original query: {}", originalQuery.text());
        log.info("Transformed query: {}", transformedQuery.text());
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=3aqhup)
     */
    @Test
    void translationQueryTransformer() {
        Query originalQuery = new Query("Hvad er Danmarks hovedstad?");

        QueryTransformer queryTransformer = TranslationQueryTransformer.builder()
                .chatClientBuilder(this.pureChatClientBuilder)
                .targetLanguage("english")
                .build();

        Query transformedQuery = queryTransformer.transform(originalQuery);

        log.info("Original query: {}", originalQuery.text());
        log.info("Transformed query: {}", transformedQuery.text());
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=1ooula)
     */
    @Test
    void multiQueryExpander() {
        Query originalQuery = new Query("How to run a Spring Boot app?");

        MultiQueryExpander multiQueryExpander = MultiQueryExpander.builder()
                .chatClientBuilder(this.pureChatClientBuilder)
                .numberOfQueries(3)
                .includeOriginal(false)
                .build();

        List<Query> transformedQueryList = multiQueryExpander.expand(originalQuery);

        log.info("Original query: {}", originalQuery.text());
        transformedQueryList.forEach(transformedQuery -> log.info("Transformed query: {}", transformedQuery.text()));
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=9x3lqr)
     */
    @Test
    void vectorStoreDocumentRetriever() {
        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(5)
                .filterExpression(new FilterExpressionBuilder().eq("file_name", "生涯发展报告_护理_李芊昊.pdf").build()) // 执行时机为 VectorStoreDocumentRetriever.builder().build()
                .build();

        List<Document> documents = documentRetriever.retrieve(new Query("帮我查询一下李芊昊在哪所学校就读。"));
        log.info(JSONObject.toJSONString(documents));
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=jfnrri)
     */
    @Test
    void vectorStoreDocumentRetrieverWithDynamicFilterExpression() {
        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .topK(5)
                .filterExpression(() -> { // 执行时机为 documentRetriever.retrieve(...)
                    log.info("Dynamic filter expression execution timing anchor.");
                    return new FilterExpressionBuilder().eq("file_name", "生涯发展报告_护理_李芊昊.pdf").build();
                })
                .build();

        List<Document> documents = documentRetriever.retrieve(new Query("帮我查询一下李芊昊在哪所学校就读。"));
        log.info(JSONObject.toJSONString(documents));
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=r7dy9z)
     */
    @Test
    void vectorStoreDocumentRetrieverWithQueryAPI() {
        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .similarityThreshold(0.5)
                .filterExpression(new FilterExpressionBuilder().eq("file_name", "生涯发展报告_护理_李芊昊.txt").build()) // 检索器级过滤表达式
                .topK(5)
                .build();

        Query query = Query.builder()
                .text("帮我查询一下李芊昊在哪所学校就读。")
                .context(Map.of(VectorStoreDocumentRetriever.FILTER_EXPRESSION, "file_name == '生涯发展报告_护理_李芊昊.pdf'")) // 请求级过滤表达式
                .build();

        List<Document> documents = documentRetriever.retrieve(query); // 如果同时提供了请求级过滤表达式和检索器级过滤表达式，则请求级过滤表达式优先。
        log.info(JSONObject.toJSONString(documents));
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=3fsqv8)
     */
    @Test
    void concatenationDocumentJoiner() {
        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(5)
                .build();

        List<Document> documents1 = documentRetriever.retrieve(new Query("帮我查询一下李芊昊在哪所学校就读。"));
        List<Document> documents2 = documentRetriever.retrieve(new Query("帮我查询一下李芊昊就读的是什么专业。"));

        Map<Query, List<List<Document>>> aggregationQuery = Map.of(new Query("帮我查询一下李芊昊的学历信息。"), List.of(documents1, documents2));
        List<Document> documents = new ConcatenationDocumentJoiner().join(aggregationQuery);
        log.info(JSONObject.toJSONString(documents));
    }



}
