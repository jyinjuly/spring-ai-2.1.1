package com.tengeer.springai.corefeatures.retrievalaugmentedgeneration;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.decision.DecisionModel;
import org.springframework.ai.decision.question.YesNoQuestion;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.postretrieval.document.DecisionDocumentFilter;
import org.springframework.ai.rag.postretrieval.document.DecisionDocumentReranker;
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
import java.util.UUID;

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

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=mfor7i)
     */
    @Test
    void decisionDocumentReranker() {
        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(10)
                .build();

        Query query = new Query("帮我查询一下李芊昊在哪所学校就读。");
        List<Document> candidates = documentRetriever.retrieve(query);
        log.info("Retrieved {} candidates before reranking", candidates.size());

        DecisionDocumentReranker documentReranker = DecisionDocumentReranker.builder(decisionModel)
                .topK(3)
                .minimumScore(0.5)
                .question(YesNoQuestion.builder() // 可选项，DecisionDocumentReranker 包含默认的 YesNoQuestion
                        .text("""
                                Does the following passage answer the query?
                                Query: {query}
                                Passage: {passage}
                                Answer yes only if the passage contains the direct answer.
                                """)
                        .whenYes("The passage directly answers the query")
                        .whenNo("The passage does not directly answer the query")
                        .build())
                .build();

        List<Document> reranked = documentReranker.process(query, candidates);
        log.info("Reranked result ({} docs): {}", reranked.size(), JSONObject.toJSONString(reranked));
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=5cfs9f)
     */
    @Test
    void decisionDocumentFilter() {
        DocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(10)
                .build();

        Query query = new Query("帮我查询一下李芊昊在哪所学校就读。");
        List<Document> candidates = documentRetriever.retrieve(query);
        log.info("Retrieved {} candidates before filtering", candidates.size());

        DecisionDocumentFilter documentFilter = DecisionDocumentFilter.builder(decisionModel)
                .policy(new DecisionDocumentFilter.Policy(0.70d, 0.70d, 0.45d, 0.55d))
                .failClosed(true) // 模型筛不了就丢弃，宁可不用也不放行
                .build();

        List<Document> filtered = documentFilter.process(query, candidates);
        log.info("Filtered result ({} docs): {}", filtered.size(), JSONObject.toJSONString(filtered));
    }

    /**
     * [Modular RAG](obsidian://adv-uri?vault=spring-ai-2.1.1&filepath=Core%20Features%2FRetrieval%20Augmented%20Generation%2FModular%20RAG.md&block=xjyvug)
     */
    @Test
    void contextualQueryAugmenter() {
        String sessionId = UUID.randomUUID().toString();

        RetrievalAugmentationAdvisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.5)
                        .vectorStore(vectorStore)
                        .build())
                .queryAugmenter(ContextualQueryAugmenter.builder()
                        .allowEmptyContext(false) // false: 当检索不到文档时，用户查询被替换为 emptyContextPromptTemplate; true: 当检索不到文档时，用户查询保持不变。
                        .emptyContextPromptTemplate(new PromptTemplate("""
                                The user query is outside your knowledge base.
                                Politely inform the user that you can't answer it.
                                """))
                        .documentFormatter(documents -> "李芊昊就读于清华大学计算机专业。") // 当检索不到文档时不会执行
                        .promptTemplate(new PromptTemplate( // 当检索不到文档时不会执行
                                """
                                Context information is below.
                    
                                ---------------------
                                {context}
                                ---------------------
                    
                                Given the context information and no prior knowledge, answer the query.
                    
                                Follow these rules:
                    
                                1. If the answer is not in the context, just say that you don't know.
                                2. Avoid statements like "Based on the context..." or "The provided information...".
                    
                                Query: {query}
                    
                                Answer:
                                """))
                        .build())
                .build();

        ChatResponse chatResponse = this.chatClient.prompt("帮我查询一下李芊昊在哪所学校就读。")
                .advisors(SessionAdvisors.session(sessionId))
                .advisors(retrievalAugmentationAdvisor)
                .call()
                .chatResponse();

        log.info(JSONObject.toJSONString(chatResponse.getMetadata().get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT)));
        log.info(chatResponse.getResult().getOutput().getText());
    }

}
