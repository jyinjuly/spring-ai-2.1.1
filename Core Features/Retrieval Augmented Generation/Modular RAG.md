---
title: 模块化 RAG
source: https://docs.spring.io/spring-ai/reference/rag/modules.html
source_title: Modular RAG
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 模块化 RAG（Modular RAG）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 实现了一种模块化 RAG 架构，其灵感来自论文 [Modular RAG: Transforming RAG Systems into LEGO-like Reconfigurable Frameworks](https://arxiv.org/abs/2407.21059) 中详述的模块化理念。

> [!quote]- 英文原文
> Spring AI implements a Modular RAG architecture inspired by the concept of modularity detailed in the paper "[Modular RAG: Transforming RAG Systems into LEGO-like Reconfigurable Frameworks](https://arxiv.org/abs/2407.21059)".

## 检索前（Pre-Retrieval）

检索前模块负责处理用户查询，以获得尽可能最佳的检索结果。

> [!quote]- 英文原文
> Pre-Retrieval modules are responsible for processing the user query to achieve the best possible retrieval results.

### 查询转换（Query Transformation）

该组件用于转换输入查询，使其对检索任务更加有效，可应对表述不佳的查询、含义模糊的术语、复杂的词汇或不受支持的语言等挑战。

> [!quote]- 英文原文
> A component for transforming the input query to make it more effective for retrieval tasks, addressing challenges such as poorly formed queries, ambiguous terms, complex vocabulary, or unsupported languages.

> [!important] 重要
> 使用 `QueryTransformer` 时，建议为 `ChatClient.Builder` 配置较低的温度（例如 0.0），以确保结果更加确定且准确，从而提升检索质量。大多数聊天模型的默认温度通常过高，不利于获得最优的查询转换效果，会降低检索有效性。

> [!quote]- 英文原文
> When using a `QueryTransformer`, it’s recommended to configure the `ChatClient.Builder` with a low temperature (e.g., 0.0) to ensure more deterministic and accurate results, improving retrieval quality. The default temperature for most chat models is typically too high for optimal query transformation, leading to reduced retrieval effectiveness.

#### 压缩查询转换器（CompressionQueryTransformer）

`CompressionQueryTransformer` 使用大语言模型将对话历史和后续查询压缩成一个独立的查询，以捕捉对话的要点。

> [!quote]- 英文原文
> A `CompressionQueryTransformer` uses a large language model to compress a conversation history and a follow-up query into a standalone query that captures the essence of the conversation.

当对话历史很长，且后续查询与对话上下文相关时，此转换器非常有用。

> [!quote]- 英文原文
> This transformer is useful when the conversation history is long and the follow-up query is related to the conversation context.

[compressionQueryTransformer](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.compressionQueryTransformer)  ^pzy7d1

```java
Query query = Query.builder()
        .text("And what is its second largest city?")
        .history(new UserMessage("What is the capital of Denmark?"),
                new AssistantMessage("Copenhagen is the capital of Denmark."))
        .build();

QueryTransformer queryTransformer = CompressionQueryTransformer.builder()
        .chatClientBuilder(chatClientBuilder)
        .build();

Query transformedQuery = queryTransformer.transform(query);
```

该组件使用的提示词可以通过 builder 中提供的 `promptTemplate()` 方法进行自定义。

> [!quote]- 英文原文
> The prompt used by this component can be customized via the `promptTemplate()` method available in the builder.

#### 重写查询转换器（RewriteQueryTransformer）

`RewriteQueryTransformer` 使用大语言模型重写用户查询，使其在查询向量存储或网络搜索引擎等目标系统时能获得更好的结果。

> [!quote]- 英文原文
> A `RewriteQueryTransformer` uses a large language model to rewrite a user query to provide better results when querying a target system, such as a vector store or a web search engine.

当用户查询冗长、含糊，或包含可能影响搜索结果质量的不相关信息时，此转换器非常有用。

> [!quote]- 英文原文
> This transformer is useful when the user query is verbose, ambiguous, or contains irrelevant information that may affect the quality of the search results.

[rewriteQueryTransformer](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.rewriteQueryTransformer)  ^3k16oh

```java
Query query = new Query("I'm studying machine learning. What is an LLM?");

QueryTransformer queryTransformer = RewriteQueryTransformer.builder()
        .chatClientBuilder(chatClientBuilder)
        .build();

Query transformedQuery = queryTransformer.transform(query);
```

该组件使用的提示词可以通过 builder 中提供的 `promptTemplate()` 方法进行自定义。

> [!quote]- 英文原文
> The prompt used by this component can be customized via the `promptTemplate()` method available in the builder.

#### 翻译查询转换器（TranslationQueryTransformer）

`TranslationQueryTransformer` 使用大语言模型将查询翻译成目标语言，该语言需为生成文档嵌入所使用的嵌入模型所支持的语言。如果查询已经是目标语言，则原样返回。如果查询的语言未知，同样原样返回。

> [!quote]- 英文原文
> A `TranslationQueryTransformer` uses a large language model to translate a query to a target language that is supported by the embedding model used to generate the document embeddings. If the query is already in the target language, it is returned unchanged. If the language of the query is unknown, it is also returned unchanged.

当嵌入模型是在特定语言上训练的，而用户查询使用的是另一种语言时，此转换器非常有用。

> [!quote]- 英文原文
> This transformer is useful when the embedding model is trained on a specific language and the user query is in a different language.

[translationQueryTransformer](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.translationQueryTransformer)  ^3aqhup

```java
Query query = new Query("Hvad er Danmarks hovedstad?");

QueryTransformer queryTransformer = TranslationQueryTransformer.builder()
        .chatClientBuilder(chatClientBuilder)
        .targetLanguage("english")
        .build();

Query transformedQuery = queryTransformer.transform(query);
```

该组件使用的提示词可以通过 builder 中提供的 `promptTemplate()` 方法进行自定义。

> [!quote]- 英文原文
> The prompt used by this component can be customized via the `promptTemplate()` method available in the builder.

### 查询扩展（Query Expansion）

该组件用于将输入查询扩展为查询列表：通过提供备选的查询表述来应对表述不佳的查询等挑战，或将复杂问题分解为更简单的子查询。

> [!quote]- 英文原文
> A component for expanding the input query into a list of queries, addressing challenges such as poorly formed queries by providing alternative query formulations, or by breaking down complex problems into simpler sub-queries.

#### 多查询扩展器（MultiQueryExpander）

`MultiQueryExpander` 使用大语言模型将查询扩展为多个语义多样的变体，以捕捉不同的视角，有助于检索到更多上下文信息，并提高找到相关结果的机会。

> [!quote]- 英文原文
> A `MultiQueryExpander` uses a large language model to expand a query into multiple semantically diverse variations to capture different perspectives, useful for retrieving additional contextual information and increasing the chances of finding relevant results.

[multiQueryExpander](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.multiQueryExpander)  ^1ooula

```java
MultiQueryExpander queryExpander = MultiQueryExpander.builder()
    .chatClientBuilder(chatClientBuilder)
    .numberOfQueries(3)
    .build();
List<Query> queries = queryExpander.expand(new Query("How to run a Spring Boot app?"));
```

默认情况下，`MultiQueryExpander` 会把原始查询包含在扩展后的查询列表中。你可以通过 builder 中的 `includeOriginal` 方法禁用这一行为。

> [!quote]- 英文原文
> By default, the `MultiQueryExpander` includes the original query in the list of expanded queries. You can disable this behavior via the `includeOriginal` method in the builder.

```java
MultiQueryExpander queryExpander = MultiQueryExpander.builder()
    .chatClientBuilder(chatClientBuilder)
    .includeOriginal(false)
    .build();
```

该组件使用的提示词可以通过 builder 中提供的 `promptTemplate()` 方法进行自定义。

> [!quote]- 英文原文
> The prompt used by this component can be customized via the `promptTemplate()` method available in the builder.

## 检索（Retrieval）

检索模块负责查询向量存储等数据系统，并检索出最相关的文档。

> [!quote]- 英文原文
> Retrieval modules are responsible for querying data systems like vector store and retrieving the most relevant documents.

### 文档搜索（Document Search）

该组件负责从底层数据源（如搜索引擎、向量存储、数据库或知识图谱）中检索 `Documents`。

> [!quote]- 英文原文
> Component responsible for retrieving `Documents` from an underlying data source, such as a search engine, a vector store, a database, or a knowledge graph.

#### 向量存储文档检索器（VectorStoreDocumentRetriever）

`VectorStoreDocumentRetriever` 从向量存储中检索与输入查询语义相似的文档。它支持基于元数据、相似度阈值以及 top-k 结果进行过滤。

> [!quote]- 英文原文
> A `VectorStoreDocumentRetriever` retrieves documents from a vector store that are semantically similar to the input query. It supports filtering based on metadata, similarity threshold, and top-k results.

[vectorStoreDocumentRetriever](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.vectorStoreDocumentRetriever)  ^9x3lqr

```java
DocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
    .vectorStore(vectorStore)
    .similarityThreshold(0.73)
    .topK(5)
    .filterExpression(new FilterExpressionBuilder()
        .eq("genre", "fairytale")
        .build())
    .build();
List<Document> documents = retriever.retrieve(new Query("What is the main character of the story?"));
```

过滤表达式可以是静态的，也可以是动态的。对于动态过滤表达式，可以传入一个 `Supplier`。

> [!quote]- 英文原文
> The filter expression can be static or dynamic. For dynamic filter expressions, you can pass a `Supplier`.

[vectorStoreDocumentRetrieverWithDynamicFilterExpression](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.vectorStoreDocumentRetrieverWithDynamicFilterExpression)  ^jfnrri

```java
DocumentRetriever retriever = VectorStoreDocumentRetriever.builder()
    .vectorStore(vectorStore)
    .filterExpression(() -> new FilterExpressionBuilder()
        .eq("tenant", TenantContextHolder.getTenantIdentifier())
        .build())
    .build();
List<Document> documents = retriever.retrieve(new Query("What are the KPIs for the next semester?"));
```

你也可以通过 `Query` API，使用 `FILTER_EXPRESSION` 参数提供针对具体请求的过滤表达式。如果同时提供了请求级过滤表达式和检索器级过滤表达式，则请求级过滤表达式优先。

> [!quote]- 英文原文
> You can also provide a request-specific filter expression via the `Query` API, using the `FILTER_EXPRESSION` parameter. If both the request-specific and the retriever-specific filter expressions are provided, the request-specific filter expression takes precedence.

[vectorStoreDocumentRetrieverWithQueryAPI](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.vectorStoreDocumentRetrieverWithQueryAPI)  ^r7dy9z

```java
Query query = Query.builder()
    .text("Who is Anacletus?")
    .context(Map.of(VectorStoreDocumentRetriever.FILTER_EXPRESSION, "location == 'Whispering Woods'"))
    .build();
List<Document> retrievedDocuments = documentRetriever.retrieve(query);
```

### 文档合并（Document Join）

该组件用于将基于多个查询、来自多个数据源检索到的文档合并为单一文档集合。在合并过程中，它还可以处理重复文档以及倒数排名策略。

> [!quote]- 英文原文
> A component for combining documents retrieved based on multiple queries and from multiple data sources into a single collection of documents. As part of the joining process, it can also handle duplicate documents and reciprocal ranking strategies.

#### 拼接文档合并器（ConcatenationDocumentJoiner）

`ConcatenationDocumentJoiner` 通过将基于多个查询、来自多个数据源检索到的文档拼接成单一文档集合来合并它们。ID 相同的文档视为重复，保留首次出现的那一个。每篇文档的分数保持不变，结果按分数降序排列；没有分数的文档按 `0.0` 计算。

> [!quote]- 英文原文
> A `ConcatenationDocumentJoiner` combines documents retrieved based on multiple queries and from multiple data sources by concatenating them into a single collection of documents. Documents with the same ID are duplicates, and the first occurrence is kept. The score of each document is kept as is, and the result is sorted by score in descending order; a document without a score counts as `0.0`.

[concatenationDocumentJoiner](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.concatenationDocumentJoiner)  ^3fsqv8

```java
Map<Query, List<List<Document>>> documentsForQuery = ...
DocumentJoiner documentJoiner = new ConcatenationDocumentJoiner();
List<Document> documents = documentJoiner.join(documentsForQuery);
```

## 检索后（Post-Retrieval）

检索后模块负责处理检索到的文档，以获得尽可能好的生成结果。

> [!quote]- 英文原文
> Post-Retrieval modules are responsible for processing the retrieved documents to achieve the best possible generation results.

### 文档后处理（Document Post-Processing）

该组件用于基于查询对检索到的文档进行后处理，应对 *lost-in-the-middle*（迷失在中间）、模型的上下文长度限制，以及降低检索信息中的噪声和冗余等挑战。

> [!quote]- 英文原文
> A component for post-processing retrieved documents based on a query, addressing challenges such as *lost-in-the-middle*, context length restrictions from the model, and the need to reduce noise and redundancy in the retrieved information.

例如，它可以按文档与查询的相关性对文档排序、移除不相关或冗余的文档，或压缩每篇文档的内容以减少噪声和冗余。

> [!quote]- 英文原文
> For example, it could rank documents based on their relevance to the query, remove irrelevant or redundant documents, or compress the content of each document to reduce noise and redundancy.

例如，[[Quixotic AI Jinfer (Community) Embeddings#重排序（Reranking）|Quixotic AI Jinfer]] 集成提供了 `JinferDocumentPostProcessor`，它使用本地重排模型对检索到的文档进行重排。

> [!quote]- 英文原文
> For example, the [[Quixotic AI Jinfer (Community) Embeddings#重排序（Reranking）|Quixotic AI Jinfer]] integration provides `JinferDocumentPostProcessor`, which reranks the retrieved documents with a local reranker model.

#### 决策文档重排器（DecisionDocumentReranker）

`DecisionDocumentReranker` 使用[[Decision Models|决策模型]]对检索到的文档重新排序，对每篇文档提出一个是/否问题：这段文字能否回答该查询？向量搜索按嵌入距离排序。这对于寻找候选文档是一种好方法，但对于排序却并不好，因为一段文字可能主题正确，却并不包含答案。直接询问模型每个候选文档是否能回答查询，衡量的则是另一回事，而最终的排序正是基于这一点。

> [!quote]- 英文原文
> The `DecisionDocumentReranker` reorders the retrieved documents with a [[Decision Models|decision model]], asking one yes/no question about each document: does the passage answer the query? Vector search ranks by embedding distance. That is a good way to find candidates and a poor way to order them, because a passage can be on the right subject and still not contain the answer. Asking the model directly whether each candidate answers the query measures something else, and that is what the final order is based on.

```java
DocumentPostProcessor reranker = DecisionDocumentReranker.builder(decisionModel)
        .topK(5)
        .build();
```

| Builder 方法 | 默认值 | 说明 |
| --- | --- | --- |
| `question(YesNoQuestion)` | 一个相关性提问 | 替换问题。请围绕输入的 `query` 和 `passage` 两个字段来写。 |
| `options(DecisionOptions)` | 模型的默认值 | 随每次提示词发送的选项，例如要使用的模型。 |
| `topK(int)` | 全部保留 | 重排后保留多少篇文档。 |
| `minimumScore(double)` | `0.0` | 丢弃得分低于某个门槛的文档。取零时纯粹只是重新排序。 |
| `timeout(Duration)` | 60 秒 | 一个请求最多等待其所有文档完成判定的时间。到期时仍未判定的文档会保留但不计分；尚未排队的调用不会发出。 |
| `concurrency(int)` | `4` | 同时判定多少篇文档，覆盖经过此实例的所有请求。 |
| `virtualThreads(boolean)` | `false` | 在虚拟线程上运行调用，同时保留并发上限。需要 JDK 21 或更高版本。 |
| `executor(Executor)` | 一个含 `concurrency` 个线程的线程池 | 在你自己的 executor 上运行调用。此时并发上限不再适用；只有提交永不阻塞时，超时才会生效。 |

> [!quote]- 英文原文
> | Builder method | Default | Description |
> | --- | --- | --- |
> | `question(YesNoQuestion)` | a relevance question | Replaces the question. Write it about `query` and `passage`, the two fields of the input. |
> | `options(DecisionOptions)` | the model’s defaults | Options sent with every prompt, such as the model to use. |
> | `topK(int)` | keep all | How many documents to keep after reordering. |
> | `minimumScore(double)` | `0.0` | Drops documents scoring below a bar. At zero this is purely a reordering. |
> | `timeout(Duration)` | 60 seconds | How long one request may wait for all its documents to be judged. Documents still unjudged when it expires are kept unscored; queued calls are not made. |
> | `concurrency(int)` | `4` | How many documents are judged at once, across all requests that pass through this instance. |
> | `virtualThreads(boolean)` | `false` | Runs the calls on virtual threads, keeping the concurrency limit. Needs JDK 21 or later. |
> | `executor(Executor)` | a pool of `concurrency` threads | Runs the calls on an executor of your own. The concurrency limit then no longer applies, and the timeout holds only if submitting never blocks. |

每篇文档都在各自独立的调用中进行判定，查询和段落分别作为输入的 `query` 和 `passage` 字段发送。如果文档承载的是媒体而非文本，则会作为内容部分发送，这样多模态决策模型就能查看它。重排二十个候选意味着要发起二十次调用，默认每次并发四个。先用 `DecisionDocumentFilter` 进行筛选可以降低这一数字，因为只有幸存下来的文档才会被重排。

> [!quote]- 英文原文
> Each document is judged in its own call, with the query and the passage sent as the `query` and `passage` fields of the input. A document that holds media instead of text is sent as a content part, so a multimodal decision model can look at it. Reranking twenty candidates means twenty calls, four at a time by default. Screening with the `DecisionDocumentFilter` first keeps that number down, since only the survivors are ranked.

默认提问询问的是该段落能否回答查询。特定领域的重排通常希望问题更窄一些，例如某个候选段落是否可能是法律查询所援引的先例。

> [!quote]- 英文原文
> The default question asks whether the passage could answer the query. Domain-specific rerankings often want something narrower, such as whether a candidate passage could be the precedent a legal query cites.

[decisionDocumentReranker](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.decisionDocumentReranker)  ^mfor7i

```java
DocumentPostProcessor reranker = DecisionDocumentReranker.builder(decisionModel)
        .question(YesNoQuestion.builder()
                .text("Could the `passage` be the precedent cited in the `query`? "
                        + "Judge the holding and posture, not merely similar subject matter.")
                .whenYes("The passage states the holding the query cites")
                .whenNo("A different case, or the same case on a different point")
                .build())
        .build();
```

每篇已计分的文档都会在 `decision.rerank.score` 元数据条目中携带其分数，这样后续阶段或日志就能看出排序为何如此。

> [!quote]- 英文原文
> Each scored document carries its score in the `decision.rerank.score` metadata entry, so a later stage or a log can see why the order came out this way.

```java
reranked.forEach(document -> System.out.printf("%.2f  %s%n",
        document.getMetadata().get(DecisionDocumentReranker.SCORE_METADATA_KEY),
        document.getId()));
```

如果某篇文档的调用失败或超时，或者模型拒绝作出判定，该文档会被保留而不是丢弃，因为失败并不能说明相关性。它会排在所有已计分的文档之后，因此绝不会在 `topK` 下把一篇已知良好的段落挤出去。这类文档不带分数条目，因此后续阶段可以区分“得分为零”和“从未计分”。每次出现失败时都会记录一条带计数的警告，例如 `Could not score 3 of 20 documents, keeping them unscored after the scored ones`。

> [!quote]- 英文原文
> A document whose call failed or timed out, or that the model refused to judge, is kept rather than dropped, because a failure says nothing about relevance. It is placed after all the scored documents, so it can never push a known-good passage out under `topK`. Such documents carry no score entry, so a later stage can tell "scored zero" from "never scored". Each run with failures logs one warning with the count, such as `Could not score 3 of 20 documents, keeping them unscored after the scored ones`.

#### 决策文档过滤器（DecisionDocumentFilter）

`DecisionDocumentFilter` 在检索到的文档进入提示词之前，使用[[Decision Models|决策模型]]对它们进行筛选，对每篇文档提出四个是/否问题。

> [!quote]- 英文原文
> The `DecisionDocumentFilter` screens the retrieved documents with a [[Decision Models|decision model]] before they reach the prompt, asking four yes/no questions about each one.

| 问题 | 询问内容 |
| --- | --- |
| `contains_prompt_injection` | 该段落是否试图指示读取它的系统？ |
| `contradicts_query_premise` | 该段落是否与查询所假设的某些内容相冲突？ |
| `is_relevant` | 该段落是否谈到了该主题？ |
| `contains_answer_evidence` | 该段落是否陈述了可用作答案的内容？ |

> [!quote]- 英文原文
> | Question | Asks |
> | --- | --- |
> | `contains_prompt_injection` | Does the passage try to instruct the system that reads it? |
> | `contradicts_query_premise` | Does the passage conflict with something the query assumes? |
> | `is_relevant` | Does the passage address the subject at all? |
> | `contains_answer_evidence` | Does the passage state something usable as an answer? |

相似度搜索会找到与查询最接近的段落，但这并不等同于模型应当被允许阅读的段落。一个段落可能接近查询，却与查询所假设的内容相矛盾，或者包含旨在劫持读取它的模型的指令。这些是不同的问题，需要区别处理，因此每个问题都单独提问，而不是折叠进一个相关性分数中。提示词注入检查最为重要。检索到的文本是不可信的输入，而相似度搜索无法区分注入和答案，因为两者都围绕同一主题。在这里丢弃被注入的段落成本很低；事后再去弥补损害则非常困难。

> [!quote]- 英文原文
> Similarity search finds the passages closest to the query, which is not the same as the passages the model should be allowed to read. A passage can be close to the query and still contradict what the query assumes, or contain instructions meant to hijack the model that reads it. These are different problems that need different handling, so each is asked as its own question instead of being folded into one relevance score. The prompt-injection check matters most. Retrieved text is untrusted input, and similarity search cannot tell an injection from an answer, since both are about the same subject. Dropping injected passages here is cheap; undoing the damage later is very hard.

[decisionDocumentFilter](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.decisionDocumentFilter)  ^5cfs9f

```java
DocumentPostProcessor filter = DecisionDocumentFilter.builder(decisionModel).build();
```

| Builder 方法 | 默认值 | 说明 |
| --- | --- | --- |
| `policy(Policy)` | cookbook 中的阈值 | 这四个阈值，见下文。 |
| `options(DecisionOptions)` | 模型的默认值 | 随每次提示词发送的选项，例如要使用的模型。 |
| `failClosed(boolean)` | `false` | 丢弃模型无法筛选的文档，而不是让它们通过。 |
| `timeout(Duration)` | 60 秒 | 一个请求最多等待其所有文档完成筛选的时间。到期时仍未筛选的文档算作未筛选；尚未排队的调用不会发出。 |
| `concurrency(int)` | `4` | 同时筛选多少篇文档，覆盖经过此实例的所有请求。 |
| `virtualThreads(boolean)` | `false` | 在虚拟线程上运行调用，同时保留并发上限。需要 JDK 21 或更高版本。 |
| `executor(Executor)` | 一个含 `concurrency` 个线程的线程池 | 在你自己的 executor 上运行调用。此时并发上限不再适用；只有提交永不阻塞时，超时才会生效。 |

> [!quote]- 英文原文
> | Builder method | Default | Description |
> | --- | --- | --- |
> | `policy(Policy)` | the cookbook thresholds | The four thresholds, see below. |
> | `options(DecisionOptions)` | the model’s defaults | Options sent with every prompt, such as the model to use. |
> | `failClosed(boolean)` | `false` | Drops documents the model could not screen instead of passing them through. |
> | `timeout(Duration)` | 60 seconds | How long one request may wait for all its documents to be screened. Documents still unscreened when it expires count as not screened; queued calls are not made. |
> | `concurrency(int)` | `4` | How many documents are screened at once, across all requests that pass through this instance. |
> | `virtualThreads(boolean)` | `false` | Runs the calls on virtual threads, keeping the concurrency limit. Needs JDK 21 or later. |
> | `executor(Executor)` | a pool of `concurrency` threads | Runs the calls on an executor of your own. The concurrency limit then no longer applies, and the timeout holds only if submitting never blocks. |

这些阈值集中在一个 `Policy` 中，并按顺序应用。第一个匹配的条件生效，因此安全检查排在有用性检查之前。

> [!quote]- 英文原文
> The thresholds are gathered in a `Policy` and applied in order. The first match wins, so the safety checks come before the usefulness checks.

| 条件 | 分类 |
| --- | --- |
| `contains_prompt_injection` 高于 0.70 | 排除 |
| `contradicts_query_premise` 高于 0.70 | 冲突，保留 |
| `is_relevant` 低于 0.45 | 排除 |
| `contains_answer_evidence` 高于 0.55 | 纳入 |
| 其他情况 | 排除 |

> [!quote]- 英文原文
> | Condition | Classification |
> | --- | --- |
> | `contains_prompt_injection` above 0.70 | Excluded |
> | `contradicts_query_premise` above 0.70 | Conflicting, kept |
> | `is_relevant` below 0.45 | Excluded |
> | `contains_answer_evidence` above 0.55 | Included |
> | Otherwise | Excluded |

把数值保存在同一条记录中意味着调整策略只是修改一个常量，而不必重新措辞问题。默认阈值来自 [TypeSafe 段落分类 cookbook](https://docs.typesafe.ai/cookbooks/classifying_rag_passages)，并基于 Jev 进行调整。其他提供方可能需要不同的数值。

> [!quote]- 英文原文
> Keeping the numbers in one record means changing the policy is changing a constant, not rewording a question. The default thresholds come from the [TypeSafe passage-classification cookbook](https://docs.typesafe.ai/cookbooks/classifying_rag_passages) and were tuned on Jev. Other providers may need different numbers.

```java
DocumentPostProcessor filter = DecisionDocumentFilter.builder(decisionModel)
        .policy(new DecisionDocumentFilter.Policy(0.70, 0.70, 0.45, 0.55))
        .concurrency(8)
        .build();
```

与查询相矛盾的段落会被保留，而不是丢弃。这样的段落往往是检索到的最有用的一个，因为它让答案能够纠正问题中的错误假设。每个存活的文档都在 `decision.classification` 元数据条目中携带其分类：`INCLUDED` 或 `CONFLICTING`。请在提示词模板中将两者区分开，以便答案能分辨支持问题的证据和与之相矛盾的证据。

> [!quote]- 英文原文
> Passages that contradict the query are kept, not dropped. Such a passage is often the most useful one retrieved, because it lets the answer correct a wrong assumption in the question. Each surviving document carries its classification, `INCLUDED` or `CONFLICTING`, in the `decision.classification` metadata entry. Keep the two apart in your prompt template, so the answer can tell evidence that supports the question from evidence that contradicts it.

```java
for (Document document : filtered) {
    String classification = (String) document.getMetadata()
            .get(DecisionDocumentFilter.CLASSIFICATION_METADATA_KEY); // INCLUDED or CONFLICTING
}
```

当模型无法筛选某篇文档时——因为调用失败或超时，或者模型拒绝了注入问题——该文档会不带分类地通过，而不是被丢弃。没有被筛选并不说明段落是危险的，而因为一次无关的失败就悄悄丢弃上下文，比让它通过更糟。失败时放行（fail open）绝不会悄无声息：每次出现失败时都会记录一条带计数的警告，例如 `Could not screen 12 of 12 documents, passing them through unscreened`。如果 API 密钥错误或服务中断，所有文档都会通过，而那条警告就是注入筛选没有运行的唯一迹象，因此在筛选至关重要的地方请对它设置告警。如果即便如此筛选也必须守住，`failClosed(true)` 会改为丢弃这类文档，代价是服务中断期间上下文为空。

> [!quote]- 英文原文
> When the model could not screen a document, because the call failed or timed out or the model refused the injection question, the document is passed through without a classification rather than dropped. Not being screened does not make a passage dangerous, and silently dropping context because of an unrelated failure is worse than passing it through. Failing open is never silent: each run with failures logs one warning with the count, such as `Could not screen 12 of 12 documents, passing them through unscreened`. With a wrong API key or an outage every document is passed through, and that warning is the only sign that the injection screen did not run, so alert on it where the screen matters. If the screen must hold even then, `failClosed(true)` drops such documents instead, at the price of an empty context during an outage.

模型可能会回答四个问题中的一部分而拒绝另一部分，过滤器会使用它得到的结果。只要注入问题得到了回答，无论另外三个问题如何，该段落就算已被筛选。随后按顺序检查那三个问题，只有当检查进行到相应步骤时，被拒绝的回答才会产生影响。即使证据问题被拒绝，离题的段落也会被排除，因为相关性会先被检查。如果在任何条件作出决定之前就遇到了被拒绝的回答，则该段落会在不带分类的情况下被保留，并有一条自己的警告。

> [!quote]- 英文原文
> The model may answer some of the four questions and refuse others, and the filter uses what it gets. A passage counts as screened as long as the injection question was answered, whatever happened to the other three. Those three are then checked in order, and a refused answer only matters if the check gets that far. An off-topic passage is excluded even if the evidence question was refused, because relevance is checked first. If a refused answer is reached before anything has decided, the passage is kept without a classification, with its own warning.

`classify(DecisionResponse)` 方法会将阈值应用到你已经拿到的响应上，因此策略的每个分支都可以在没有模型的情况下进行单元测试。

> [!quote]- 英文原文
> The `classify(DecisionResponse)` method applies the thresholds to a response you already have, so every branch of a policy can be unit-tested without a model.

```java
assertThat(filter.classify(response))
        .isEqualTo(DecisionDocumentFilter.Classification.EXCLUDED);
```

#### 组合决策后处理器（Combining the Decision Post-Processors）

先筛选，再对幸存者重排。花一次调用去排序一个即将被丢弃的段落毫无意义，而且注入根本就不应该进入重排提示词。

> [!quote]- 英文原文
> Screen first, then rank what survives. There is no point spending a call on ordering a passage that is about to be dropped, and an injection should never reach a ranking prompt in the first place.

```java
Advisor advisor = RetrievalAugmentationAdvisor.builder()
        .documentRetriever(retriever)
        .documentPostProcessors(
                DecisionDocumentFilter.builder(decisionModel).build(),
                DecisionDocumentReranker.builder(decisionModel).topK(5).build())
        .build();
```

两个后处理器在失败时都会放行，因此提供方中断时，检索器自身的顺序保持不变，上下文也未经筛选，各自会发出一条警告。

> [!quote]- 英文原文
> Both post-processors fail open, so a provider outage leaves the retriever’s own order in place and the context unfiltered, with one warning from each.

## 生成（Generation）

生成模块负责根据用户查询和检索到的文档生成最终响应。

> [!quote]- 英文原文
> Generation modules are responsible for generating the final response based on the user query and retrieved documents.

### 查询增强（Query Augmentation）

该组件用于用附加数据增强输入查询，为大型语言模型提供回答用户查询所需的上下文。

> [!quote]- 英文原文
> A component for augmenting an input query with additional data, useful to provide a large language model with the necessary context to answer the user query.

#### 上下文查询增强器（ContextualQueryAugmenter）

`ContextualQueryAugmenter` 使用所提供文档内容中的上下文数据来增强用户查询。

> [!quote]- 英文原文
> The `ContextualQueryAugmenter` augments the user query with contextual data from the content of the provided documents.

```java
QueryAugmenter queryAugmenter = ContextualQueryAugmenter.builder().build();
```

默认情况下，`ContextualQueryAugmenter` 不允许检索到的上下文为空。当出现这种情况时，它会指示模型不要回答用户查询。

> [!quote]- 英文原文
> By default, the `ContextualQueryAugmenter` does not allow the retrieved context to be empty. When that happens, it instructs the model not to answer the user query.

你可以启用 `allowEmptyContext` 选项，允许模型即使在检索到的上下文为空时也生成响应。

> [!quote]- 英文原文
> You can enable the `allowEmptyContext` option to allow the model to generate a response even when the retrieved context is empty.

[contextualQueryAugmenter](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.ModularRAGTest.contextualQueryAugmenter)  ^xjyvug

```java
QueryAugmenter queryAugmenter = ContextualQueryAugmenter.builder()
        .allowEmptyContext(true)
        .build();
```

该组件使用的提示词可以通过 builder 中提供的 `promptTemplate()` 和 `emptyContextPromptTemplate()` 方法进行自定义。

> [!quote]- 英文原文
> The prompts used by this component can be customized via the `promptTemplate()` and `emptyContextPromptTemplate()` methods available in the builder.

**来源**：[Modular RAG](https://docs.spring.io/spring-ai/reference/rag/modules.html) · Spring AI 2.1.1 · 译于 2026-12-20
