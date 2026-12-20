---
title: 向量存储 API
source: https://docs.spring.io/spring-ai/reference/rag/vector-store/index.html
source_title: Vector Store API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 向量存储 API（Vector Store API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

向量数据库是一种专用数据库，在 AI 应用中扮演着至关重要的角色。

> [!quote]- 英文原文
> A vector database is a specialized type of database that plays an essential role in AI applications.

在向量数据库中，查询方式与传统关系型数据库不同。它们不进行精确匹配，而是执行相似度搜索。当以向量作为查询时，向量数据库会返回与查询向量“相似”的向量。关于这种相似度在高层面上如何计算的更多细节，请参阅[[Understanding Vectors#相似度（Similarity）|向量相似度]]。

> [!quote]- 英文原文
> In vector databases, queries differ from traditional relational databases. Instead of exact matches, they perform similarity searches. When given a vector as a query, a vector database returns vectors that are “similar” to the query vector. Further details on how this similarity is calculated at a high-level is provided in a [[Understanding Vectors#相似度（Similarity）|Vector Similarity]].

向量数据库用于将你的数据与 AI 模型集成。使用向量数据库的第一步是将数据加载到向量数据库。随后，当准备把用户查询发送给 AI 模型时，会先检索出一组相似的文档。这些文档随后作为用户问题的上下文，与用户查询一同发送给 AI 模型。这种技术被称为[[AI Concepts#检索增强生成（Retrieval Augmented Generation）|检索增强生成（Retrieval Augmented Generation，RAG）]]。

> [!quote]- 英文原文
> Vector databases are used to integrate your data with AI models. The first step in their usage is to load your data into a vector database. Then, when a user query is to be sent to the AI model, a set of similar documents is first retrieved. These documents then serve as the context for the user’s question and are sent to the AI model, along with the user’s query. This technique is known as [[AI Concepts#检索增强生成（Retrieval Augmented Generation）|Retrieval Augmented Generation (RAG)]].

以下各节介绍 Spring AI 中用于使用多种向量数据库实现的接口，以及一些高层次的示例用法。

> [!quote]- 英文原文
> The following sections describe the Spring AI interface for using multiple vector database implementations and some high-level sample usage.

最后一节旨在揭开向量数据库中相似度搜索底层方法的神秘面纱。

> [!quote]- 英文原文
> The last section is intended to demystify the underlying approach of similarity searching in vector databases.

## API 概览（API Overview）

本节是 Spring AI 框架中 `VectorStore` 接口及其相关类的指南。

> [!quote]- 英文原文
> This section serves as a guide to the `VectorStore` interface and its associated classes within the Spring AI framework.

Spring AI 通过 `VectorStore` 接口及其只读对应接口 `VectorStoreRetriever`，提供了一个与向量数据库交互的抽象 API。

> [!quote]- 英文原文
> Spring AI offers an abstracted API for interacting with vector databases through the `VectorStore` interface and its read-only counterpart, the `VectorStoreRetriever` interface.

### VectorStoreRetriever 接口（VectorStoreRetriever Interface）

Spring AI 提供了一个名为 `VectorStoreRetriever` 的只读接口，它仅暴露文档检索功能：

> [!quote]- 英文原文
> Spring AI provides a read-only interface called `VectorStoreRetriever` that exposes only the document retrieval functionality:

```java
@FunctionalInterface
public interface VectorStoreRetriever {

    List<Document> similaritySearch(SearchRequest request);

    default List<Document> similaritySearch(String query) {
        return this.similaritySearch(SearchRequest.builder().query(query).build());
    }

    default List<Document> similaritySearch(float[] queryEmbedding, SearchRequest request) { ... }
}
```

这个函数式接口面向这样的用例：你只需要从向量存储中检索文档，而不执行任何变更操作。它遵循最小权限原则，只暴露文档检索所必需的功能。

> [!quote]- 英文原文
> This functional interface is designed for use cases where you only need to retrieve documents from a vector store without performing any mutation operations. It follows the principle of least privilege by exposing only the necessary functionality for document retrieval.

### VectorStore 接口（VectorStore Interface）

`VectorStore` 接口扩展了 `VectorStoreRetriever`，并增加了变更能力：

> [!quote]- 英文原文
> The `VectorStore` interface extends `VectorStoreRetriever` and adds mutation capabilities:

```java
public interface VectorStore extends DocumentWriter, VectorStoreRetriever {

    default String getName() {
		return this.getClass().getSimpleName();
	}

    void add(List<Document> documents);

    default void upsert(List<EmbeddedDocument> entries) { ... }

    void delete(List<String> idList);

    void delete(Filter.Expression filterExpression);

    default void delete(String filterExpression) { ... }

    default <T> Optional<T> getNativeClient() {
		return Optional.empty();
	}
}
```

`VectorStore` 接口结合了读和写两种操作，允许你在向量数据库中添加、删除和搜索文档。`add` 会为你计算嵌入，而 `upsert` 写入的是你自己提供的嵌入；请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> The `VectorStore` interface combines both read and write operations, allowing you to add, delete, and search for documents in a vector database. While `add` computes the embeddings for you, `upsert` writes ones you supply yourself; see [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]].

### SearchRequest 构建器（SearchRequest Builder）

```java
public class SearchRequest {

	public static final double SIMILARITY_THRESHOLD_ACCEPT_ALL = 0.0;

	public static final int DEFAULT_TOP_K = 4;

	private String query = "";

	private int topK = DEFAULT_TOP_K;

	private double similarityThreshold = SIMILARITY_THRESHOLD_ACCEPT_ALL;

	@Nullable
	private Filter.Expression filterExpression;

    public static Builder from(SearchRequest originalSearchRequest) {
		return builder().query(originalSearchRequest.getQuery())
			.topK(originalSearchRequest.getTopK())
			.similarityThreshold(originalSearchRequest.getSimilarityThreshold())
			.filterExpression(originalSearchRequest.getFilterExpression());
	}

	public static class Builder {

		private final SearchRequest searchRequest = new SearchRequest();

		public Builder query(String query) {
			Assert.notNull(query, "Query can not be null.");
			this.searchRequest.query = query;
			return this;
		}

		public Builder topK(int topK) {
			Assert.isTrue(topK >= 0, "TopK should be positive.");
			this.searchRequest.topK = topK;
			return this;
		}

		public Builder similarityThreshold(double threshold) {
			Assert.isTrue(threshold >= 0 && threshold <= 1, "Similarity threshold must be in [0,1] range.");
			this.searchRequest.similarityThreshold = threshold;
			return this;
		}

		public Builder similarityThresholdAll() {
			this.searchRequest.similarityThreshold = 0.0;
			return this;
		}

		public Builder filterExpression(@Nullable Filter.Expression expression) {
			this.searchRequest.filterExpression = expression;
			return this;
		}

		public Builder filterExpression(@Nullable String textExpression) {
			this.searchRequest.filterExpression = (textExpression != null)
					? new FilterExpressionTextParser().parse(textExpression) : null;
			return this;
		}

		public SearchRequest build() {
			return this.searchRequest;
		}

	}

	public String getQuery() {...}
	public int getTopK() {...}
	public double getSimilarityThreshold() {...}
	public Filter.Expression getFilterExpression() {...}
}
```

要将数据插入向量数据库，请将其封装在 `Document` 对象中。`Document` 类封装来自数据源（例如 PDF 或 Word 文档）的内容，并包含以字符串表示的文本。它还包含键值对形式的元数据，其中包括文件名等细节。

> [!quote]- 英文原文
> To insert data into the vector database, encapsulate it within a `Document` object. The `Document` class encapsulates content from a data source, such as a PDF or Word document, and includes text represented as a string. It also contains metadata in the form of key-value pairs, including details such as the filename.

插入向量数据库后，文本内容会使用嵌入模型转换为一个数值数组，即 `float[]`，称为向量嵌入。诸如 [Word2Vec](https://en.wikipedia.org/wiki/Word2vec)、[GLoVE](https://en.wikipedia.org/wiki/GloVe_(machine_learning)) 和 [BERT](https://en.wikipedia.org/wiki/BERT_(language_model)) 等嵌入模型，或 OpenAI 的 `text-embedding-ada-002`，都可用于将单词、句子或段落转换为这些向量嵌入。

> [!quote]- 英文原文
> Upon insertion into the vector database, the text content is transformed into a numerical array, or a `float[]`, known as vector embeddings, using an embedding model. Embedding models, such as [Word2Vec](https://en.wikipedia.org/wiki/Word2vec), [GLoVE](https://en.wikipedia.org/wiki/GloVe_(machine_learning)), and [BERT](https://en.wikipedia.org/wiki/BERT_(language_model)), or OpenAI’s `text-embedding-ada-002`, are used to convert words, sentences, or paragraphs into these vector embeddings.

向量数据库的作用是存储这些嵌入并为其提供相似度搜索。它本身并不生成嵌入。要创建向量嵌入，应使用 `EmbeddingModel`。

> [!quote]- 英文原文
> The vector database’s role is to store and facilitate similarity searches for these embeddings. It does not generate the embeddings itself. For creating vector embeddings, the `EmbeddingModel` should be utilized.

接口中的 `similaritySearch` 方法可用于检索与给定查询字符串相似的文档。这些方法可以使用以下参数进行微调：

> [!quote]- 英文原文
> The `similaritySearch` methods in the interface allow for retrieving documents similar to a given query string. These methods can be fine-tuned by using the following parameters:

- `k`：一个整数，指定最多返回多少个相似文档。这通常称为“top K”搜索，或“K 最近邻”（KNN）。

- `threshold`：一个 0 到 1 之间的 double 值，越接近 1 表示相似度越高。例如，默认情况下如果你设置阈值为 0.75，那么只返回相似度高于该值的文档。

- `Filter.Expression`：一个类，用于传递流式的 DSL（领域特定语言）表达式，其作用类似于 SQL 中的 `where` 子句，但它仅作用于 `Document` 的元数据键值对。

- `filterExpression`：一种基于 ANTLR4 的外部 DSL，接受字符串形式的过滤表达式。例如，对于 country、year 和 `isActive` 等元数据键，你可以使用类似这样的表达式：`country == 'UK' && year >= 2020 && isActive == true.`

> [!quote]- 英文原文
> - `k`: An integer that specifies the maximum number of similar documents to return. This is often referred to as a 'top K' search, or 'K nearest neighbors' (KNN).
>
> - `threshold`: A double value ranging from 0 to 1, where values closer to 1 indicate higher similarity. By default, if you set a threshold of 0.75, for instance, only documents with a similarity above this value are returned.
>
> - `Filter.Expression`: A class used for passing a fluent DSL (Domain-Specific Language) expression that functions similarly to a 'where' clause in SQL, but it applies exclusively to the metadata key-value pairs of a `Document`.
>
> - `filterExpression`: An external DSL based on ANTLR4 that accepts filter expressions as strings. For example, with metadata keys like country, year, and `isActive`, you could use an expression such as: `country == 'UK' && year >= 2020 && isActive == true.`

关于 `Filter.Expression` 的更多信息，请参阅[[Metadata Filters|元数据过滤器]]一节。

> [!quote]- 英文原文
> Find more information on the `Filter.Expression` in the [[Metadata Filters]] section.

## 示例用法（Example Usage）

要为向量数据库计算嵌入，你需要选择一个与所用的上层 AI 模型相匹配的嵌入模型。

> [!quote]- 英文原文
> To compute the embeddings for a vector database, you need to pick an embedding model that matches the higher-level AI model being used.

例如，使用 OpenAI 的 ChatGPT 时，我们使用 `OpenAiEmbeddingModel` 以及名为 `text-embedding-ada-002` 的模型。

> [!quote]- 英文原文
> For example, with OpenAI’s ChatGPT, we use the `OpenAiEmbeddingModel` and a model named `text-embedding-ada-002`.

Spring Boot 的 OpenAI starter 自动配置会在 Spring 应用上下文中提供一个 `EmbeddingModel` 实现，以供依赖注入。

> [!quote]- 英文原文
> The Spring Boot starter’s auto-configuration for OpenAI makes an implementation of `EmbeddingModel` available in the Spring application context for dependency injection.

### 写入向量存储（Writing to a Vector Store）

向向量存储加载数据的一般用法类似于批处理作业：先把数据加载到 Spring AI 的 `Document` 类中，然后调用 `VectorStore` 接口上的 `add` 方法。

> [!quote]- 英文原文
> The general usage of loading data into a vector store is something you would do in a batch-like job, by first loading data into Spring AI’s `Document` class and then calling the `add` method on the `VectorStore` interface.

给定一个指向源文件的 `String` 引用，该文件是一个包含我们想加载到向量数据库中的数据的 JSON 文件，我们使用 Spring AI 的 `JsonReader` 加载 JSON 中的特定字段；它会将这些字段拆分成小块，然后把小块传递给向量存储实现。`VectorStore` 实现会计算嵌入，并将 JSON 和嵌入存储到向量数据库中：

> [!quote]- 英文原文
> Given a `String` reference to a source file that represents a JSON file with data we want to load into the vector database, we use Spring AI’s `JsonReader` to load specific fields in the JSON, which splits them up into small pieces and then passes those small pieces to the vector store implementation. The `VectorStore` implementation computes the embeddings and stores the JSON and the embedding in the vector database:

```java
@Autowired
VectorStore vectorStore;

void load(String sourceFile) {
    JsonReader jsonReader = new JsonReader(new FileSystemResource(sourceFile),
            "price", "name", "shortDescription", "description", "tags");
    List<Document> documents = jsonReader.get();
    this.vectorStore.add(documents);
}
```

`add` 会为你计算嵌入。如果你已经有向量，请改用 `upsert` 按原样写入；请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `add` computes the embeddings for you. If you already have the vectors, write them as they are with `upsert` instead; see [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]].

### 写入用户提供的嵌入（Writing User-Supplied Embeddings）

`add` 会使用存储自身的嵌入模型，为存储内的每个文档计算嵌入。有时你已经拥有向量，希望无需再次嵌入任何内容就能写入它们：例如某个提供方的批处理 API 夜间以半价计算好了这些向量、另一个团队负责嵌入流水线，或者你正在从某个同时导出文本和向量的系统迁移。对于这些情况，`VectorStore` 接口提供了 `upsert`，它接收把文档及其向量配对在一起的 `EmbeddedDocument`，并且自身从不执行任何嵌入：

> [!quote]- 英文原文
> `add` computes an embedding for every document inside the store, using the store’s embedding model. Sometimes you already have the vectors and want to write them without embedding anything again: a provider’s batch API computed them overnight at half price, another team owns the embedding pipeline, or you are migrating from a system that exports text and vectors together. For those cases the `VectorStore` interface offers `upsert`, which takes the document and its vector paired together in an `EmbeddedDocument` and never embeds anything itself:

```java
public record EmbeddedDocument(Document document, float[] embedding) {
}
```

顾名思义，`upsert` 按 id 替换：再次写入相同的 id 会覆盖已有的行，而不会添加重复项。这使得使用稳定 id 重新运行是安全的，这对于可能在失败后重试的数据摄取任务很有用。

> [!quote]- 英文原文
> As the name says, `upsert` replaces by id: writing the same id again overwrites the existing row rather than adding a duplicate. That makes a re-run with stable ids safe, which is useful for an ingestion job that may be retried after a failure.

```java
@Autowired
VectorStore vectorStore;

// a vector you computed elsewhere
float[] embedding = ...;
Document document = new Document("8f14e45f-ceea-467a-9a3e-5b1c2d6f7a90", "some text",
        Map.of("source", "manual"));

this.vectorStore.upsert(List.of(new EmbeddedDocument(document, embedding)));
```

> [!note] 说明
> 有些存储会约束文档 id。Qdrant 要求提供 UUID，而 `PgVectorStore` 除非你配置 `idType`，否则会把 id 存储在 UUID 列中，因此在这些存储上任意字符串都会失败。从你自己的键派生 UUID（例如 `UUID.nameUUIDFromBytes(key.getBytes(UTF_8))`），可以让 id 在多次运行之间保持稳定，这正是让重新运行替换该行而不是新增第二行的原因。

> [!quote]- 英文原文
> Some stores constrain the document id. Qdrant requires a UUID, and `PgVectorStore` stores the id in a UUID column unless you configure `idType`, so an arbitrary string fails on those. Deriving the UUID from a key of your own, for example `UUID.nameUUIDFromBytes(key.getBytes(UTF_8))`, keeps the id stable across runs, which is what makes a re-run replace the row rather than add a second one.

要通过 `upsert` 写入纯文本，请先对它进行嵌入，然后传入结果：

> [!quote]- 英文原文
> To write plain text through `upsert`, embed it first and hand over the result:

```java
@Autowired
EmbeddingModel embeddingModel;

float[] vector = this.embeddingModel.embed(document);
this.vectorStore.upsert(List.of(new EmbeddedDocument(document, vector)));
```

`upsert` 是按存储选择性启用的：默认实现会抛出 `UnsupportedOperationException`，因此只有实现之后，某个存储才支持它。它在 pgvector、Redis、Elasticsearch、Qdrant、OpenSearch、Chroma、MariaDB、MongoDB Atlas、Typesense、Neo4j 和 Couchbase 上可用，后续还会有更多存储加入。扩展 `AbstractObservationVectorStore` 的自定义存储可以通过实现 `doUpsert` 并重写 `supportsUpsert()` 使其返回 `true` 来选择启用；对于使用查询嵌入的搜索，对应的一组方法是 `doSimilaritySearch(float[], SearchRequest)` 和 `supportsQueryEmbeddingSearch()`。`EmbeddedDocument` 会拒绝空向量或包含 `NaN` 或无穷大的向量；当向量来自你无法控制的流水线时，这一点值得注意：否则 `NaN` 会破坏距离计算，而不是直接失败。有些存储会为余弦相似度对向量做归一化，Redis 和 Qdrant 就是其中的例子，因此存储保存的向量长度可能与你写入时不同，但方向相同。搜索不受影响，但不要指望从存储的原生客户端读回完全原始的向量。当存储知道其索引维度时，它会在写入任何内容之前先用该维度检查批次中的每个向量，因此尺寸错误的向量会快速失败，并且不会部分写入。存储会根据你配置的 `dimensions` 值推算该维度，否则从已有的索引、表或集合中读取它。只有当存储必须自己创建索引时，它才会向嵌入模型询问宽度；而对于已经存在的索引，它绝不会用模型去检查向量，因为模型的宽度并不能说明已有索引的宽度。因此，如果应用只向已有索引执行 upsert，或者配置了 `dimensions`，它就永远不会联系嵌入模型，也不需要能够访问该模型。如果无法确定维度（例如因为当前无法读取索引），检查就留给数据库，由数据库用自己的错误拒绝该向量。存储会在下一次调用时再次尝试读取维度。以普通 `vector` 声明且未指定大小的 pgvector 列接受任意宽度，因此在那里也不会进行检查。Redis 无法把检查留给数据库：它会毫无怨言地存储尺寸错误的向量，并且再也找不到它，因此 `RedisVectorStore` 会拒绝写入。一旦维度已知，存储就会记住它，所以在以不同宽度重建索引之后，请创建新的存储实例。

> [!quote]- 英文原文
> `upsert` is opt-in per store: the default implementation throws `UnsupportedOperationException`, so a store supports it only once it has been implemented. It is available on pgvector, Redis, Elasticsearch, Qdrant, OpenSearch, Chroma, MariaDB, MongoDB Atlas, Typesense, Neo4j, and Couchbase, with more stores to follow. A custom store that extends `AbstractObservationVectorStore` opts in by implementing `doUpsert` and overriding `supportsUpsert()` to return `true`; for search with a query embedding, the pair is `doSimilaritySearch(float[], SearchRequest)` and `supportsQueryEmbeddingSearch()`. `EmbeddedDocument` rejects a vector that is empty or holds `NaN` or an infinity, which is worth knowing when the vectors come from a pipeline you do not control: a `NaN` would otherwise corrupt distance maths rather than fail. Some stores normalize vectors for cosine similarity, Redis and Qdrant among them, so what a store keeps may differ in length from what you wrote while pointing the same way. Searching is unaffected, but do not rely on reading the exact original vector back from the store’s native client. When a store knows its index dimension, it checks every vector in the batch against it before writing anything, so a wrong-sized vector fails fast and cannot partially write. The store works out that dimension from a `dimensions` value you configured, or otherwise reads it from the existing index, table, or collection. It asks the embedding model for a width only when it has to create the index itself, and never to check vectors against an index that already exists, because the model’s width says nothing about the width of an existing index. So an application that only upserts into an existing index, or that configures `dimensions`, never contacts the embedding model and does not need to be able to reach it. Where the dimension cannot be determined, for example because the index cannot be read right now, the check is left to the database, which rejects the vector with its own error. The store tries to read the dimension again on the next call. A pgvector column declared as a plain `vector`, without a size, accepts any width, so nothing is checked there either. Redis cannot leave the check to the database: it stores a wrong-sized vector without complaint and never finds it again, so `RedisVectorStore` refuses the write instead. Once the dimension is known, the store remembers it, so create a new store instance after you recreate an index with a different width.

由于向量来自存储之外，让它们与索引对齐是你自己的责任。有三件事必须保持一致，而只有第一件会替你检查：

> [!quote]- 英文原文
> Because the vectors come from outside the store, lining them up with the index is yours to get right. Three things have to agree, and only the first is checked for you:

- **宽度**：你的嵌入模型决定宽度，索引必须以相同的宽度创建，例如在存储构建器上使用 `dimensions(1024)`，或者使用映射中标明为 1024 的预创建索引。不匹配会在第一次写入时失败。

- **向量空间**：没有任何记录标明某一行是由哪个模型生成的，因此用一个模型写入的向量、再用另一个处于不同嵌入空间的模型进行搜索，返回的结果看似合理却毫无意义，而且不会报任何错误。把模型名称和版本写入元数据没有任何代价，还能告诉后来的读者这一行实际存储的是什么。

- **查询侧**：使用查询文本的 `similaritySearch` 会用存储自身的 `EmbeddingModel` 嵌入查询，因此该模型必须生成与所 upsert 的向量处于同一空间、同一宽度的向量。若不想让存储的模型参与，请自己用同一模型嵌入查询，并用该向量进行搜索；请参阅[[Vector Store API#使用用户提供的查询嵌入进行搜索（Searching with a User-Supplied Query Embedding）|使用用户提供的查询嵌入进行搜索]]。

> [!quote]- 英文原文
> - **Width**: Your embedding model decides the width, and the index has to be created with that same width, for example `dimensions(1024)` on the store builder or a pre-created index whose mapping says 1024. A mismatch fails on the first write.
>
> - **Vector space**: Nothing records which model produced a row, so vectors written by one model and searched with a model from a different embedding space come back plausible but meaningless, with no error anywhere. Writing the model name and version into metadata costs nothing and tells a later reader what a row actually holds.
>
> - **The query side**: `similaritySearch` with query text embeds the query with the store’s own `EmbeddingModel`, so that model has to produce vectors in the same space and of the same width as the ones you upserted. To keep the store’s model out of it, embed the query yourself with the same model and search with the vector; see [[Vector Store API#使用用户提供的查询嵌入进行搜索（Searching with a User-Supplied Query Embedding）|Searching with a User-Supplied Query Embedding]].

### 为非文本或超大内容建立索引（Indexing Non-Text or Oversized Content）

对于文本，存储会把文档及其向量保存在同一行中：搜索在向量上进行匹配，并返回文本。多模态模型打破了这一假设。它可以为图像、视频片段或音频剪辑提供一个可搜索的向量，但内容本身位于 S3、CDN 或数据库中，没有文本可以放进该行。对于大到无法放进该行的文本也是如此，例如其数据块已被索引的整篇文章。

> [!quote]- 英文原文
> With text, the store keeps the document and its vector together in one row: search matches on the vector and hands back the text. A multimodal model breaks that assumption. It gives you a searchable vector for an image, a video segment, or an audio clip, but the content itself lives in S3, a CDN, or a database, and there is no text to put in the row. The same applies to text that is simply too large for the row, such as a full article whose chunks were indexed.

这时，该行会保留除内容之外的一切：id、元数据、向量，以及指向内容所在位置的指针。该指针放在元数据中 `DocumentMetadata.CONTENT_REF` 之下，存储从不解释它：它可以是 S3 URI、CDN URL，或只有你的应用才能解析的数据库键。这样的行通过 `upsert` 写入，因为向量是由你从多模态模型自行提供的：

> [!quote]- 英文原文
> The row then keeps everything except the content: id, metadata, vector, and a pointer to where the content lives. The pointer goes in metadata under `DocumentMetadata.CONTENT_REF`, and the store never interprets it: it is an S3 URI, a CDN URL, or a database key that only your application resolves. Such a row is written with `upsert`, because you supply the vector from the multimodal model yourself:

```java
byte[] frame = ...;                                 // the image/video/audio bytes
float[] embedding = multimodalModel.embed(frame);   // your multimodal model

String key = "video-42/frame-4711";

Document reference = Document.builder()
    // Stable and UUID-shaped, so a re-run replaces this row
    .id(UUID.nameUUIDFromBytes(key.getBytes(UTF_8)).toString())
    .text("")                                       // empty: the content lives elsewhere
    .metadata(DocumentMetadata.CONTENT_REF.value(), "s3://media/video-42.mp4#t=4711")
    .metadata("camera", "north-gate")               // still filterable like any row
    .build();

this.vectorStore.upsert(List.of(new EmbeddedDocument(reference, embedding)));
```

> [!note] 说明
> 空文本是让该文档有效的原因，它并不是内容。带有 `CONTENT_REF` 的文档就是引用行，即使 `isText()` 报告为 true。正是这个原因，`upsert` 要求非空文本：任何存储都无法持久化不含文本的行，因此媒体文档会被拒绝，而不会被半途写入。

> [!quote]- 英文原文
> The empty text is what makes the document valid; it is not content. A document carrying `CONTENT_REF` is a reference row even though `isText()` reports true. `upsert` requires text for this reason: no store can persist a row that carries none, so a media document is rejected rather than half-written.

该指针只是一个普通的元数据条目。框架中没有任何代码会读取或校验它，因此保持其非空由你负责。如果某一行本身仍有真实文本，则可以用 `add` 写入，摘要或数据块正是以这种方式保留指向完整文章的指针：

> [!quote]- 英文原文
> The pointer is an ordinary metadata entry. Nothing in the framework reads or validates it, so keeping it non-empty is up to you. A row that still has real text of its own can be written with `add`, which is how a summary or a chunk keeps a pointer back to the full article:

```java
Document chunk = Document.builder()
    .text(chunkText)                                                  // real text, so add can embed it
    .metadata(DocumentMetadata.CONTENT_REF.value(), "articles/1042")  // where the full article lives
    .build();

this.vectorStore.add(List.of(chunk));
```

只有文本为空的行才必须通过 `upsert` 写入，因为 `add` 会对文本进行嵌入，而空文本没有任何可嵌入的内容。

> [!quote]- 英文原文
> Only a row with empty text has to go through `upsert`, because `add` embeds the text and there would be nothing to embed.

搜索方式保持不变。`similaritySearch` 照常基于向量进行匹配并返回 `Document`，而对于这些行，调用方会沿着指针去取内容：

> [!quote]- 英文原文
> Search is unchanged. `similaritySearch` matches on vectors and returns `Document` s as always, and for these rows the caller follows the pointer:

```java
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder()
    .query("a truck at the north gate after dark")   // embedded by the same multimodal model
    .filterExpression("camera == 'north-gate'")
    .build());

for (Document doc : results) {
    String ref = (String) doc.getMetadata().get(DocumentMetadata.CONTENT_REF.value());
    byte[] frame = mediaStorage.fetch(ref);           // S3, CDN, wherever the pointer leads
}
```

> [!warning] 注意
> 这里涉及两个模型，它们必须生成处于同一空间、同一宽度的向量：一个是你用来嵌入内容的模型，另一个是存储自身的 `EmbeddingModel`，后者在 `similaritySearch` 内部嵌入查询。Spring AI 的 `VertexAiMultimodalEmbeddingModel` 将文本和图像放在同一个 1408 维空间中，但它实现的是 `DocumentEmbeddingModel` 而不是 `EmbeddingModel`，因此若要两侧都用它，就需要为存储对它进行包装。如果改接一个普通的文本模型，你的查询就会落在完全不同的位置：宽度不同会报错，而如果宽度恰好相同，则会静默地返回毫无意义的结果。

> [!quote]- 英文原文
> Two models are in play here and they have to produce vectors in the same space and of the same width: the one you embed the content with, and the store’s own `EmbeddingModel`, which embeds the query inside `similaritySearch`. Spring AI’s `VertexAiMultimodalEmbeddingModel` puts text and images in one 1408-dimension space, but it implements `DocumentEmbeddingModel` rather than `EmbeddingModel`, so using it on both sides means wrapping it for the store. Wire an ordinary text model instead and your queries land somewhere else entirely: an error if the widths differ, and quietly meaningless results if they happen to match.

> [!note] 说明
> Redis 只返回在构建存储时声明的元数据字段，因此必须声明 `content_ref`，指针才能在读取后保留下来：`.metadataFields(MetadataField.tag(DocumentMetadata.CONTENT_REF.value()))`。对于你用于过滤的任何字段（例如上面的 `camera`）也是如此。向已有索引的存储添加字段意味着重建索引。

> [!quote]- 英文原文
> Redis returns only the metadata fields declared when the store is built, so `content_ref` has to be declared for the pointer to survive a read: `.metadataFields(MetadataField.tag(DocumentMetadata.CONTENT_REF.value()))`. The same goes for any field you filter on, such as `camera` above. Adding a field to a store that already has an index means recreating the index.

### 从向量存储读取（Reading from a Vector Store）

之后，当用户问题被传给 AI 模型时，会执行一次相似度搜索来检索相似的文档，然后这些文档会被“塞入”提示词，作为用户问题的上下文。

> [!quote]- 英文原文
> Later, when a user question is passed into the AI model, a similarity search is done to retrieve similar documents, which are then "stuffed" into the prompt as context for the user’s question.

对于只读操作，你可以使用 `VectorStore` 接口，也可以使用更专注的 `VectorStoreRetriever` 接口：

> [!quote]- 英文原文
> For read-only operations, you can use either the `VectorStore` interface or the more focused `VectorStoreRetriever` interface:

```java
@Autowired
VectorStoreRetriever retriever; // Could also use VectorStore here

String question = "<question from user>";
List<Document> similarDocuments = retriever.similaritySearch(question);

// Or with more specific search parameters
SearchRequest request = SearchRequest.builder()
    .query(question)
    .topK(5)                       // Return top 5 results
    .similarityThreshold(0.7)      // Only return results with similarity score >= 0.7
    .build();

List<Document> filteredDocuments = retriever.similaritySearch(request);
```

可以向 `similaritySearch` 方法传入更多选项，以定义要检索多少文档以及相似度搜索的阈值。

> [!quote]- 英文原文
> Additional options can be passed into the `similaritySearch` method to define how many documents to retrieve and a threshold of the similarity search.

### 使用用户提供的查询嵌入进行搜索（Searching with a User-Supplied Query Embedding）

用文本搜索时，会使用存储自身的 `EmbeddingModel` 来嵌入查询。如果你的应用自行计算嵌入（例如向量是通过 `upsert` 写入的），它可以用同样的方式嵌入查询，并用该向量进行搜索：

> [!quote]- 英文原文
> Searching with text embeds the query with the store’s own `EmbeddingModel`. If your application computes its embeddings itself, for example because the vectors were written with `upsert`, it can embed the query the same way and search with the vector:

```java
float[] queryEmbedding = myEmbeddingPipeline.embed(question);

SearchRequest request = SearchRequest.builder()
    .topK(5)
    .similarityThreshold(0.7)
    .filterExpression("tenant == 'acme'")
    .build();

List<Document> documents = retriever.similaritySearch(queryEmbedding, request);
```

该请求提供了除查询之外的一切：`topK`、相似度阈值和过滤表达式。其中设置的查询文本会被忽略。存储的 `EmbeddingModel` 完全不会被使用，因此以 `upsert` 写入并按这种方式搜索的应用不需要能够访问它。

> [!quote]- 英文原文
> The request supplies everything except the query: `topK`, the similarity threshold, and the filter expression. Its query text, if set, is ignored. The store’s `EmbeddingModel` is never used, so an application that writes with `upsert` and searches this way does not need to be able to reach it.

查询嵌入必须来自一个兼容的编码器，并处于与其所比较的向量相同的嵌入空间中。通常这就是同一个模型，但有些提供方对文档和查询期望不同的设置，例如各自使用单独的输入类型，因此请使用面向查询的设置。当查询向量来自不同的嵌入空间时，只要宽度恰好相同就不会被拒绝；搜索只会返回看起来合理但毫无意义的结果。系统会替你检查的是：向量不能为空，也不能包含 `NaN` 或无穷大；并且当存储知道其维度时，向量的宽度必须与存储的维度一致。

> [!quote]- 英文原文
> The query embedding has to come from a compatible encoder in the same embedding space as the vectors it is compared against. That is usually the same model, but some providers expect different settings for documents and for queries, such as a separate input type for each, so use the setting that is meant for queries. A query vector from a different embedding space is not rejected when its width happens to match; the search simply returns results that look plausible and mean nothing. What is checked for you: the vector must not be empty or contain `NaN` or infinity, and its width must match the store’s dimension when the store knows it.

与 `upsert` 一样，使用查询嵌入进行搜索是按存储选择性启用的：默认实现会抛出 `UnsupportedOperationException`。它在 pgvector、Redis、Elasticsearch、Qdrant、OpenSearch、Chroma、MariaDB、MongoDB Atlas、Typesense、Neo4j 和 Couchbase 上可用。

> [!quote]- 英文原文
> Searching with a query embedding is opt-in per store, like `upsert`: the default implementation throws `UnsupportedOperationException`. It is available on pgvector, Redis, Elasticsearch, Qdrant, OpenSearch, Chroma, MariaDB, MongoDB Atlas, Typesense, Neo4j, and Couchbase.

### 读写操作分离（Separation of Read and Write Operations）

使用分离的接口，可以清楚地界定哪些组件需要写访问权限，哪些只需要读访问权限：

> [!quote]- 英文原文
> Using the separate interfaces allows you to clearly define which components need write access and which only need read access:

```java
// Write operations in a service that needs full access
@Service
class DocumentIndexer {
    private final VectorStore vectorStore;

    DocumentIndexer(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public void indexDocuments(List<Document> documents) {
        vectorStore.add(documents);
    }
}

// Read-only operations in a service that only needs retrieval
@Service
class DocumentRetriever {
    private final VectorStoreRetriever retriever;

    DocumentRetriever(VectorStoreRetriever retriever) {
        this.retriever = retriever;
    }

    public List<Document> findSimilar(String query) {
        return retriever.similaritySearch(query);
    }
}
```

这种关注点分离将变更操作的访问权限仅限给真正需要它们的组件，有助于构建更易维护、更安全的应用。

> [!quote]- 英文原文
> This separation of concerns helps create more maintainable and secure applications by limiting access to mutation operations only to components that truly need them.

## 使用 VectorStoreRetriever 的检索操作（Retrieval Operations with VectorStoreRetriever）

`VectorStoreRetriever` 接口提供向量存储的只读视图，只暴露相似度搜索功能。这遵循最小权限原则，在 RAG（检索增强生成）应用中尤其有用，因为这类应用只需要检索文档，而无需修改底层数据。

> [!quote]- 英文原文
> The `VectorStoreRetriever` interface provides a read-only view of a vector store, exposing only the similarity search functionality. This follows the principle of least privilege and is particularly useful in RAG (Retrieval-Augmented Generation) applications where you only need to retrieve documents without modifying the underlying data.

### 使用 VectorStoreRetriever 的好处（Benefits of Using VectorStoreRetriever）

1. **关注点分离**：清楚地将读操作与写操作分开。

2. **接口隔离**：只需要检索功能的客户端不会接触到变更方法。

3. **函数式接口**：对于简单的用例，可以用 lambda 表达式或方法引用来实现。

4. **减少依赖**：只需要执行搜索的组件无需依赖完整的 `VectorStore` 接口。

> [!quote]- 英文原文
> 1. **Separation of Concerns**: Clearly separates read operations from write operations.
>
> 2. **Interface Segregation**: Clients that only need retrieval functionality aren’t exposed to mutation methods.
>
> 3. **Functional Interface**: Can be implemented with lambda expressions or method references for simple use cases.
>
> 4. **Reduced Dependencies**: Components that only need to perform searches don’t need to depend on the full `VectorStore` interface.

### 示例用法（Example Usage）

当你只需要执行相似度搜索时，可以直接使用 `VectorStoreRetriever`：

> [!quote]- 英文原文
> You can use `VectorStoreRetriever` directly when you only need to perform similarity searches:

```java
@Service
public class DocumentRetrievalService {

    private final VectorStoreRetriever retriever;

    public DocumentRetrievalService(VectorStoreRetriever retriever) {
        this.retriever = retriever;
    }

    public List<Document> findSimilarDocuments(String query) {
        return retriever.similaritySearch(query);
    }

    public List<Document> findSimilarDocumentsWithFilters(String query, String country) {
        SearchRequest request = SearchRequest.builder()
            .query(query)
            .topK(5)
            .filterExpression("country == '" + country + "'")
            .build();

        return retriever.similaritySearch(request);
    }
}
```

在这个示例中，该服务只依赖 `VectorStoreRetriever` 接口，清楚地表明它只执行检索操作，不会修改向量存储。

> [!quote]- 英文原文
> In this example, the service only depends on the `VectorStoreRetriever` interface, making it clear that it only performs retrieval operations and doesn’t modify the vector store.

### 与 RAG 应用集成（Integration with RAG Applications）

`VectorStoreRetriever` 接口在 RAG 应用中特别有用，因为这类应用需要检索相关文档来为 AI 模型提供上下文：

> [!quote]- 英文原文
> The `VectorStoreRetriever` interface is particularly useful in RAG applications, where you need to retrieve relevant documents to provide context for an AI model:

```java
@Service
public class RagService {

    private final VectorStoreRetriever retriever;
    private final ChatModel chatModel;

    public RagService(VectorStoreRetriever retriever, ChatModel chatModel) {
        this.retriever = retriever;
        this.chatModel = chatModel;
    }

    public String generateResponse(String userQuery) {
        // Retrieve relevant documents
        List<Document> relevantDocs = retriever.similaritySearch(userQuery);

        // Extract content from documents to use as context
        String context = relevantDocs.stream()
            .map(Document::getText)
            .collect(Collectors.joining("\n\n"));

        // Generate response using the retrieved context
        String prompt = "Context information:\n" + context + "\n\nUser query: " + userQuery;
        return chatModel.call(prompt);
    }
}
```

这种模式使 RAG 应用中的检索组件与生成组件能够清晰分离。

> [!quote]- 英文原文
> This pattern allows for a clean separation between the retrieval component and the generation component in RAG applications.

## 理解向量（Understanding Vectors）

[[Understanding Vectors|理解向量]]

> [!quote]- 英文原文
> [[Understanding Vectors]]

## 本节内容（In This Section）

- [[Metadata Filters|元数据过滤器]]

- [[Batching and Schema Initialization|批处理与模式初始化]]

- [[Deleting Documents|删除文档]]

- [[Understanding Vectors|理解向量]]

> [!quote]- 英文原文
> - [[Metadata Filters]]
>
> - [[Batching and Schema Initialization]]
>
> - [[Deleting Documents]]
>
> - [[Understanding Vectors]]

**来源**：[Vector Store API](https://docs.spring.io/spring-ai/reference/rag/vector-store/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
