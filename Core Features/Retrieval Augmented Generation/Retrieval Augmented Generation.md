---
title: 检索增强生成
source: https://docs.spring.io/spring-ai/reference/rag/index.html
source_title: Retrieval Augmented Generation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 检索增强生成（Retrieval Augmented Generation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

检索增强生成（Retrieval Augmented Generation，RAG）是一种技术，用于克服大语言模型在长篇内容、事实准确性和上下文感知方面的局限。

> [!quote]- 英文原文
> Retrieval Augmented Generation (RAG) is a technique useful to overcome the limitations of large language models that struggle with long-form content, factual accuracy, and context-awareness.

Spring AI 通过提供模块化架构来支持 RAG：你既可以自行构建自定义 RAG 流程，也可以使用 `Advisor` API 提供的开箱即用 RAG 流程。

> [!quote]- 英文原文
> Spring AI supports RAG by providing a modular architecture that allows you to build custom RAG flows yourself or use out-of-the-box RAG flows using the `Advisor` API.

> [!note] 说明
> 在[[AI Concepts#检索增强生成（Retrieval Augmented Generation）|概念]]章节中进一步了解检索增强生成。

> [!quote]- 英文原文
> Learn more about Retrieval Augmented Generation in the [[AI Concepts#检索增强生成（Retrieval Augmented Generation）|concepts]] section.

## Advisor（Advisors）

Spring AI 使用 `Advisor` API 为常见的 RAG 流程提供开箱即用的支持。

> [!quote]- 英文原文
> Spring AI provides out-of-the-box support for common RAG flows using the `Advisor` API.

要使用 `QuestionAnswerAdvisor` 或 `VectorStoreChatMemoryAdvisor`，需要向项目添加 `spring-ai-vector-store-advisor` 依赖：

> [!quote]- 英文原文
> To use the `QuestionAnswerAdvisor` or `VectorStoreChatMemoryAdvisor`, you need to add the `spring-ai-vector-store-advisor` dependency to your project:

```xml
<dependency>
   <groupId>org.springframework.ai</groupId>
   <artifactId>spring-ai-vector-store-advisor</artifactId>
</dependency>
```

### 问答 advisor（QuestionAnswerAdvisor）

向量数据库存储着 AI 模型并不知道的数据。当用户问题被发送给 AI 模型时，`QuestionAnswerAdvisor` 会查询向量数据库，查找与该用户问题相关的文档。

> [!quote]- 英文原文
> A vector database stores data that the AI model is unaware of. When a user question is sent to the AI model, a `QuestionAnswerAdvisor` queries the vector database for documents related to the user question.

来自向量数据库的响应会被追加到用户文本中，为 AI 模型生成响应提供上下文。

> [!quote]- 英文原文
> The response from the vector database is appended to the user text to provide context for the AI model to generate a response.

假设你已经把数据加载到 `VectorStore` 中，那么只需向 `ChatClient` 提供一个 `QuestionAnswerAdvisor` 实例，就可以执行检索增强生成（RAG）。

> [!quote]- 英文原文
> Assuming you have already loaded data into a `VectorStore`, you can perform Retrieval Augmented Generation (RAG) by providing an instance of `QuestionAnswerAdvisor` to the `ChatClient`.

[questionAnswerAdvisor](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.questionAnswerAdvisor)  ^raft9m

```java
ChatResponse response = ChatClient.builder(chatModel)
        .build().prompt()
        .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
        .user(userText)
        .call()
        .chatResponse();
```

在这个示例中，`QuestionAnswerAdvisor` 会对向量数据库中的所有文档执行相似度搜索。要限定所搜索的文档类型，可以向 `SearchRequest` 传入一个类似 SQL 的过滤表达式，该表达式在所有 `VectorStores` 之间可移植。

> [!quote]- 英文原文
> In this example, the `QuestionAnswerAdvisor` will perform a similarity search over all documents in the Vector Database. To restrict the types of documents that are searched, the `SearchRequest` takes an SQL like filter expression that is portable across all `VectorStores`.

这个过滤表达式可以在创建 `QuestionAnswerAdvisor` 时配置，从而始终应用于所有 `ChatClient` 请求；也可以在运行时按请求提供。

> [!quote]- 英文原文
> This filter expression can be configured when creating the `QuestionAnswerAdvisor` and hence will always apply to all `ChatClient` requests, or it can be provided at runtime per request.

以下演示如何创建一个 `QuestionAnswerAdvisor` 实例，使其阈值为 `0.8`，并返回前 `6` 条结果。

> [!quote]- 英文原文
> Here is how to create an instance of `QuestionAnswerAdvisor` where the threshold is `0.8` and to return the top `6` results.

[questionAnswerAdvisorWithSearchRequest](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.questionAnswerAdvisorWithSearchRequest)  ^60fjyz

```java
var qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
        .searchRequest(SearchRequest.builder().similarityThreshold(0.8d).topK(6).build())
        .build();
```

#### 动态过滤表达式（Dynamic Filter Expressions）

使用 `FILTER_EXPRESSION` advisor 上下文参数，在运行时更新 `SearchRequest` 的过滤表达式：

> [!quote]- 英文原文
> Update the `SearchRequest` filter expression at runtime using the `FILTER_EXPRESSION` advisor context parameter:

[questionAnswerAdvisorWithDynamicFilterExpressions](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.questionAnswerAdvisorWithDynamicFilterExpressions)  ^bsyslk

```java
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore)
        .searchRequest(SearchRequest.builder().build())
        .build())
    .build();

// Update filter expression at runtime
String content = this.chatClient.prompt()
    .user("Please answer my question XYZ")
    .advisors(a -> a.param(QuestionAnswerAdvisor.FILTER_EXPRESSION, "type == 'Spring'"))
    .call()
    .content();
```

`FILTER_EXPRESSION` 参数让你可以根据所提供的表达式动态过滤搜索结果。

> [!quote]- 英文原文
> The `FILTER_EXPRESSION` parameter allows you to dynamically filter the search results based on the provided expression.

#### 自定义模板（Custom Template）

`QuestionAnswerAdvisor` 使用一个默认模板，把检索到的文档与用户问题合并以增强问题。你可以通过 `.promptTemplate()` 构建器方法提供自己的 `PromptTemplate` 对象，来自定义这一行为。

> [!quote]- 英文原文
> The `QuestionAnswerAdvisor` uses a default template to augment the user question with the retrieved documents. You can customize this behavior by providing your own `PromptTemplate` object via the `.promptTemplate()` builder method.

> [!note] 说明
> 这里提供的 `PromptTemplate` 用于定制 advisor 如何将检索到的上下文与用户查询合并。这与在 `ChatClient` 自身上配置 `TemplateRenderer`（使用 `.templateRenderer()`）不同：后者影响的是 advisor 运行**之前**对初始用户/系统提示词内容的渲染。关于客户端级模板渲染的更多细节，请参阅 [[Creating and Calling a Client#提示词模板（Prompt Templates）|ChatClient 提示词模板]]。

> [!quote]- 英文原文
> The `PromptTemplate` provided here customizes how the advisor merges retrieved context with the user query. This is distinct from configuring a `TemplateRenderer` on the `ChatClient` itself (using `.templateRenderer()`), which affects the rendering of the initial user/system prompt content **before** the advisor runs. See [[Creating and Calling a Client#提示词模板（Prompt Templates）|ChatClient Prompt Templates]] for more details on client-level template rendering.

自定义的 `PromptTemplate` 可以使用任何 `TemplateRenderer` 实现。默认情况下，它使用基于 [StringTemplate](https://www.stringtemplate.org/) 引擎的 `StTemplateRenderer`。该模板必须包含以下两个占位符：

- 一个 `query` 占位符，用于接收用户问题。

- 一个 `question_answer_context` 占位符，用于接收检索到的上下文。

> [!quote]- 英文原文
> The custom `PromptTemplate` can use any `TemplateRenderer` implementation. By default, it uses `StTemplateRenderer`, which is based on the [StringTemplate](https://www.stringtemplate.org/) engine. The template must contain the following two placeholders:
>
> - a `query` placeholder to receive the user question.
>
> - a `question_answer_context` placeholder to receive the retrieved context.

[questionAnswerAdvisorWithCustomTemplate](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.questionAnswerAdvisorWithCustomTemplate)  ^vm4n5i

```java
PromptTemplate customPromptTemplate = PromptTemplate.builder()
    .renderer(StTemplateRenderer.builder().startDelimiterToken('<').endDelimiterToken('>').build())
    .template("""
            <query>

            Context information is below.

			---------------------
			<question_answer_context>
			---------------------

			Given the context information and no prior knowledge, answer the query.

			Follow these rules:

			1. If the answer is not in the context, just say that you don't know.
			2. Avoid statements like "Based on the context..." or "The provided information...".
            """)
    .build();

    String question = "Where does the adventure of Anacletus and Birba take place?";

    QuestionAnswerAdvisor qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
        .promptTemplate(customPromptTemplate)
        .build();

    String response = ChatClient.builder(chatModel).build()
        .prompt(question)
        .advisors(qaAdvisor)
        .call()
        .content();
```

> [!note] 说明
> `QuestionAnswerAdvisor.Builder.userTextAdvise()` 方法已被移除。请改用 `.promptTemplate()`。

> [!quote]- 英文原文
> The `QuestionAnswerAdvisor.Builder.userTextAdvise()` method has been removed. Use `.promptTemplate()` instead.

### 检索增强 advisor（RetrievalAugmentationAdvisor）

Spring AI 包含一个 [[Modular RAG|RAG 模块库]]，你可以用它来构建自己的 RAG 流程。`RetrievalAugmentationAdvisor` 是一个 `Advisor`，基于模块化架构，为最常见的 RAG 流程提供开箱即用的实现。

> [!quote]- 英文原文
> Spring AI includes a [[Modular RAG|library of RAG modules]] that you can use to build your own RAG flows. The `RetrievalAugmentationAdvisor` is an `Advisor` providing an out-of-the-box implementation for the most common RAG flows, based on a modular architecture.

要使用 `RetrievalAugmentationAdvisor`，需要向项目添加 `spring-ai-rag` 依赖：

> [!quote]- 英文原文
> To use the `RetrievalAugmentationAdvisor`, you need to add the `spring-ai-rag` dependency to your project:

```xml
<dependency>
   <groupId>org.springframework.ai</groupId>
   <artifactId>spring-ai-rag</artifactId>
</dependency>
```

#### 顺序 RAG 流程（Sequential RAG Flows）

##### 朴素 RAG（Naive RAG）

[naiveRAG](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.naiveRAG)  ^ezwshy

```java
Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
        .documentRetriever(VectorStoreDocumentRetriever.builder()
                .similarityThreshold(0.50)
                .vectorStore(vectorStore)
                .build())
        .build();

String answer = chatClient.prompt()
        .advisors(retrievalAugmentationAdvisor)
        .user(question)
        .call()
        .content();
```

默认情况下，`RetrievalAugmentationAdvisor` 不允许检索到的上下文为空。当上下文为空时，它会指示模型不要回答用户查询。你可以按如下方式允许空上下文。

> [!quote]- 英文原文
> By default, the `RetrievalAugmentationAdvisor` does not allow the retrieved context to be empty. When that happens, it instructs the model not to answer the user query. You can allow empty context as follows.

[naiveRAGWithQueryAugmenter](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.naiveRAGWithQueryAugmenter)  ^ok23qv

```java
Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
        .documentRetriever(VectorStoreDocumentRetriever.builder()
                .similarityThreshold(0.50)
                .vectorStore(vectorStore)
                .build())
        .queryAugmenter(ContextualQueryAugmenter.builder()
                .allowEmptyContext(true)
                .build())
        .build();

String answer = chatClient.prompt()
        .advisors(retrievalAugmentationAdvisor)
        .user(question)
        .call()
        .content();
```

`VectorStoreDocumentRetriever` 接受一个 `Filter.Expression`，用于根据元数据过滤搜索结果。你可以在实例化 `VectorStoreDocumentRetriever` 时提供它，也可以在运行时按请求通过 `FILTER_EXPRESSION` advisor 上下文参数提供。

> [!quote]- 英文原文
> The `VectorStoreDocumentRetriever` accepts a `Filter.Expression` to filter the search results based on metadata. You can provide one when instantiating the `VectorStoreDocumentRetriever` or at runtime per request, using the `FILTER_EXPRESSION` advisor context parameter.

[naiveRAGWithFilterExpression](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.naiveRAGWithFilterExpression)  ^88jd1d

```java
Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
        .documentRetriever(VectorStoreDocumentRetriever.builder()
                .similarityThreshold(0.50)
                .vectorStore(vectorStore)
                .build())
        .build();

String answer = chatClient.prompt()
        .advisors(retrievalAugmentationAdvisor)
        .advisors(a -> a.param(VectorStoreDocumentRetriever.FILTER_EXPRESSION, "type == 'Spring'"))
        .user(question)
        .call()
        .content();
```

更多信息请参阅 [[Modular RAG#向量存储文档检索器（VectorStoreDocumentRetriever）|VectorStoreDocumentRetriever]]。

> [!quote]- 英文原文
> See [[Modular RAG#向量存储文档检索器（VectorStoreDocumentRetriever）|VectorStoreDocumentRetriever]] for more information.

##### 高级 RAG（Advanced RAG）

[advancedRAGQueryTransformation](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.advancedRAGQueryTransformation)  ^lf7qex

```java
Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
        .queryTransformers(RewriteQueryTransformer.builder()
                .chatClientBuilder(chatClientBuilder.build().mutate())
                .build())
        .documentRetriever(VectorStoreDocumentRetriever.builder()
                .similarityThreshold(0.50)
                .vectorStore(vectorStore)
                .build())
        .build();

String answer = chatClient.prompt()
        .advisors(retrievalAugmentationAdvisor)
        .user(question)
        .call()
        .content();
```

`QueryExpander` 会把查询转换为多个查询。advisor 会在其 `TaskExecutor` 上并行检索每个查询对应的文档，然后由 `DocumentJoiner` 将结果合并为一个列表：

> [!quote]- 英文原文
> A `QueryExpander` turns the query into several queries. The advisor retrieves the documents for each of them in parallel on its `TaskExecutor`, and a `DocumentJoiner` merges the results into a single list:

[advancedRAGQueryExpansion](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.advancedRAGQueryExpansion)  ^5j1ust

```java
Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
        .queryExpander(MultiQueryExpander.builder()
                .chatClientBuilder(chatClientBuilder.build().mutate())
                .numberOfQueries(3)
                .build())
        .documentRetriever(VectorStoreDocumentRetriever.builder()
                .similarityThreshold(0.50)
                .vectorStore(vectorStore)
                .build())
        .documentJoiner(new ConcatenationDocumentJoiner())
        .taskExecutor(taskExecutor)
        .build();
```

如果没有查询扩展器，advisor 只运行单个查询。默认的合并器是 `ConcatenationDocumentJoiner`，它会去除重复项并按分数对文档排序。默认的任务执行器是一个拥有 4 到 16 个线程的 `ThreadPoolTaskExecutor`，它会把调用线程的线程本地上下文（例如当前的观测）传播到各个检索任务。可用模块请参阅[[Modular RAG#查询扩展（Query Expansion）|查询扩展]]和[[Modular RAG#文档合并（Document Join）|文档合并]]。

> [!quote]- 英文原文
> Without a query expander, the advisor runs a single query. The default joiner is a `ConcatenationDocumentJoiner`, which removes duplicates and sorts the documents by score. The default task executor is a `ThreadPoolTaskExecutor` with 4 to 16 threads that propagates the thread-local context of the calling thread, such as the current observation, to the retrieval tasks. See [[Modular RAG#查询扩展（Query Expansion）|Query Expansion]] and [[Modular RAG#文档合并（Document Join）|Document Join]] for the available modules.

你还可以使用 `DocumentPostProcessor` API，在把检索到的文档传给模型之前对其进行后处理。例如，可以用这类接口根据文档与查询的相关性对检索到的文档重新排序，移除无关或冗余的文档，或者压缩每个文档的内容，以减少噪声和冗余。

> [!quote]- 英文原文
> You can also use the `DocumentPostProcessor` API to post-process the retrieved documents before passing them to the model. For example, you can use such an interface to perform re-ranking of the retrieved documents based on their relevance to the query, remove irrelevant or redundant documents, or compress the content of each document to reduce noise and redundancy.

### Advisor 顺序与工具调用循环（Advisor Order and the Tool Calling Loop）

`QuestionAnswerAdvisor` 和 `RetrievalAugmentationAdvisor` 的默认顺序都是 `0`。`ToolCallingAdvisor` 的顺序是 `Ordered.HIGHEST_PRECEDENCE + 300`（即 `ToolCallingAdvisor.DEFAULT_ORDER`），因此默认情况下两个 RAG advisor 都在[[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|工具调用循环]]内部运行。当模型调用工具时，循环会在每轮工具调用之后沿 advisor 链向下发送一个新请求。随后，RAG advisor 会再次搜索，并为每一个这样的请求增强用户消息。没有工具调用时，循环只执行一轮，advisor 也只运行一次。

> [!quote]- 英文原文
> The default order of both `QuestionAnswerAdvisor` and `RetrievalAugmentationAdvisor` is `0`. `ToolCallingAdvisor` has the order `Ordered.HIGHEST_PRECEDENCE + 300` (`ToolCallingAdvisor.DEFAULT_ORDER`), so by default both RAG advisors run inside the [[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|tool calling loop]]. When the model calls tools, the loop sends a new request down the advisor chain after each round of tool calls. The RAG advisor then searches again and augments the user message of each of these requests. Without tool calls, the loop makes a single round and the advisor runs once.

如果希望每次 `ChatClient` 调用只检索一次，可以用任一构建器的 `order()` 方法设置一个低于 `ToolCallingAdvisor.DEFAULT_ORDER` 的顺序，这样就会把 advisor 放在循环之外：

> [!quote]- 英文原文
> To retrieve once per `ChatClient` call, set an order lower than `ToolCallingAdvisor.DEFAULT_ORDER` with the `order()` method of either builder, which places the advisor outside the loop:

```java
var qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
        .order(ToolCallingAdvisor.DEFAULT_ORDER - 50)
        .build();
```

顺序更高的 advisor（例如会话记忆 advisor，其顺序为 `Ordered.HIGHEST_PRECEDENCE + 1000`）随后会收到增强后的用户消息。关于顺序如何影响记忆，请参阅[[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|记忆与工具循环]]。

> [!quote]- 英文原文
> Advisors with a higher order, such as the session memory advisor (`Ordered.HIGHEST_PRECEDENCE + 1000`), then receive the augmented user message. See [[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|Memory and the Tool Loop]] for how the order affects memory.

### 响应中的已检索文档（Retrieved Documents in the Response）

两个 advisor 都会将它们所使用的文档添加到 `ChatResponse` 的元数据中：

| Advisor | 元数据键 | 值 |
| --- | --- | --- |
| `QuestionAnswerAdvisor` | `QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS` (`"qa_retrieved_documents"`) | 向量存储搜索返回的 `List<Document>`。 |
| `RetrievalAugmentationAdvisor` | `RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT` (`"rag_document_context"`) | 经过合并和后处理后、传给查询增强器的 `List<Document>`。 |

> [!quote]- 英文原文
> Both advisors add the documents they used to the metadata of the `ChatResponse`:
>
> | Advisor | Metadata key | Value |
> | --- | --- | --- |
> | `QuestionAnswerAdvisor` | `QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS` (`"qa_retrieved_documents"`) | The `List<Document>` returned by the vector store search. |
> | `RetrievalAugmentationAdvisor` | `RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT` (`"rag_document_context"`) | The `List<Document>` after joining and post-processing, as passed to the query augmenter. |

[retrievedDocumentsInTheResponse](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.RetrievalAugmentedGenerationTest.retrievedDocumentsInTheResponse)  ^cr7tun

```java
ChatResponse response = chatClient.prompt()
        .advisors(qaAdvisor)
        .user(question)
        .call()
        .chatResponse();

List<Document> documents = response.getMetadata().get(QuestionAnswerAdvisor.RETRIEVED_DOCUMENTS);
```

`ChatClientResponse` 的 advisor 上下文（`.call().chatClientResponse().context()`）在同一个键下保存着同一个列表。使用流式处理时，只有携带结束原因（finish reason）的响应才有该元数据。

> [!quote]- 英文原文
> The advisor context of the `ChatClientResponse` (`.call().chatClientResponse().context()`) holds the same list under the same key. When streaming, only the response that carries the finish reason has the metadata.

## 本节内容（In This Section）

- [[Modular RAG|模块化 RAG]]

- [[ETL Pipeline|ETL 管道]]

- [[Vector Store API|向量存储 API]]

- [[Semantic Caching|语义缓存]]

> [!quote]- 英文原文
> - [[Modular RAG]]
>
> - [[ETL Pipeline]]
>
> - [[Vector Store API]]
>
> - [[Semantic Caching]]

**来源**：[Retrieval Augmented Generation](https://docs.spring.io/spring-ai/reference/rag/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
