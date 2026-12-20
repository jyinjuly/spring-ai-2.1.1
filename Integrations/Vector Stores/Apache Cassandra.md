---
title: Apache Cassandra 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/apache-cassandra.html
source_title: Apache Cassandra Vector Store
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Apache Cassandra 向量存储（Apache Cassandra Vector Store）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `CassandraVectorStore`，以存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up `CassandraVectorStore` to store document embeddings and perform similarity searches.

## 什么是 Apache Cassandra？（What is Apache Cassandra?）

[Apache Cassandra®](https://cassandra.apache.org) 是一个真正的开源分布式数据库，以线性可扩展性、久经考验的容错能力和低延迟而闻名，是承载关键任务事务数据的理想平台。

> [!quote]- 英文原文
> [Apache Cassandra®](https://cassandra.apache.org) is a true open source distributed database renowned for linear scalability, proven fault-tolerance and low latency, making it the perfect platform for mission-critical transactional data.

它的向量相似度搜索（VSS）基于 JVector 库，可确保一流的性能与相关性。

> [!quote]- 英文原文
> Its Vector Similarity Search (VSS) is based on the JVector library that ensures best-in-class performance and relevancy.

在 Apache Cassandra 中，一次向量搜索就像下面这样简单：

> [!quote]- 英文原文
> A vector search in Apache Cassandra is done as simply as:

```sql
SELECT content FROM table ORDER BY content_vector ANN OF query_embedding;
```

更多文档可参阅[此处](https://cassandra.apache.org/doc/latest/cassandra/getting-started/vector-search-quickstart.html)。

> [!quote]- 英文原文
> More docs on this can be read [here](https://cassandra.apache.org/doc/latest/cassandra/getting-started/vector-search-quickstart.html).

此 Spring AI 向量存储既适用于全新的 RAG 应用，也能改造并复用到已有的数据与表之上。

> [!quote]- 英文原文
> This Spring AI Vector Store is designed to work for both brand-new RAG applications and be able to be retrofitted on top of existing data and tables.

该存储还可用于现有数据库中的非 RAG 场景，例如语义搜索、地理邻近搜索等。

> [!quote]- 英文原文
> The store can also be used for non-RAG use-cases in an existing database, e.g. semantic searches, geo-proximity searches, etc.

该存储会根据其配置自动按需创建或增强模式（schema）。如果你不希望修改模式，请使用 `initializeSchema` 配置该存储。

> [!quote]- 英文原文
> The store will automatically create, or enhance, the schema as needed according to its configuration. If you don’t want the schema modifications, configure the store with `initializeSchema`.

使用 spring-boot-autoconfigure 时，按照 Spring Boot 的惯例，`initializeSchema` 默认为 `false`；你必须通过在 `application.properties` 文件中设置 `…initialize-schema=true` 来主动开启模式的创建或修改。

> [!quote]- 英文原文
> When using spring-boot-autoconfigure `initializeSchema` defaults to `false`, per Spring Boot standards, and you must opt-in to schema creation/modifications by setting `…initialize-schema=true` in the `application.properties` file.

## 什么是 JVector？（What is JVector?）

[JVector](https://github.com/jbellis/jvector) 是一个纯 Java 的嵌入式向量搜索引擎。

> [!quote]- 英文原文
> [JVector](https://github.com/jbellis/jvector) is a pure Java embedded vector search engine.

与其他 HNSW 向量相似度搜索实现相比，它的突出之处在于：

- 算法快。JVector 使用受 DiskANN 及相关研究启发的最先进图算法，提供高召回率与低延迟。

- 实现快。JVector 使用 Panama SIMD API 加速索引构建和查询。

- 内存高效。JVector 使用乘积量化压缩向量，使它们在搜索时可以留在内存中。

- 磁盘感知。JVector 的磁盘布局旨在让查询时只需最少的必要 IOPS。

- 并发。索引构建可线性扩展到至少 32 个线程。线程数翻倍，构建时间减半。

- 增量。构建索引的同时即可查询索引。添加向量与在搜索结果中找到它之间没有延迟。

- 易于嵌入。API 的设计便于嵌入，出自在生产中使用它的人之手。

> [!quote]- 英文原文
> It stands out from other HNSW Vector Similarity Search implementations by being:
>
> - Algorithmic-fast. JVector uses state of the art graph algorithms inspired by DiskANN and related research that offer high recall and low latency.
>
> - Implementation-fast. JVector uses the Panama SIMD API to accelerate index build and queries.
>
> - Memory efficient. JVector compresses vectors using product quantization so they can stay in memory during searches.
>
> - Disk-aware. JVector’s disk layout is designed to do the minimum necessary iops at query time.
>
> - Concurrent. Index builds scale linearly to at least 32 threads. Double the threads, half the build time.
>
> - Incremental. Query your index as you build it. No delay between adding a vector and being able to find it in search results.
>
> - Easy to embed. API designed for easy embedding, by people using it in production.

## 前置条件（Prerequisites）

1. 一个用于计算文档嵌入的 `EmbeddingModel` 实例。它通常被配置为一个 Spring Bean。有多种可选方案：

   - `Transformers Embedding`：在你的本地环境中计算嵌入。默认通过 ONNX 和 all-MiniLM-L6-v2 Sentence Transformers 实现。开箱即用。

   - 如果想使用 OpenAI 的嵌入：使用 OpenAI 嵌入端点。你需要在 [OpenAI Signup](https://platform.openai.com/signup) 创建账户，并在 [API Keys](https://platform.openai.com/account/api-keys) 生成 api-key 令牌。

   - 还有更多选择，请参阅 `Embeddings API` 文档。

2. 一个 Apache Cassandra 实例，版本从 5.0-beta1 起

   1. [DIY 快速开始](https://cassandra.apache.org/_/quickstart.html)

   2. 对于托管服务，[Astra DB](https://astra.datastax.com/) 提供了相当宽裕的免费套餐。

> [!quote]- 英文原文
> 1. A `EmbeddingModel` instance to compute the document embeddings. This is usually configured as a Spring Bean. Several options are available:
>
>    - `Transformers Embedding` - computes the embedding in your local environment. The default is via ONNX and the all-MiniLM-L6-v2 Sentence Transformers. This just works.
>    - If you want to use OpenAI’s Embeddings - uses the OpenAI embedding endpoint. You need to create an account at [OpenAI Signup](https://platform.openai.com/signup) and generate the api-key token at [API Keys](https://platform.openai.com/account/api-keys).
>    - There are many more choices, see `Embeddings API` docs.
>
> 2. An Apache Cassandra instance, from version 5.0-beta1
>
>    1. [DIY Quick Start](https://cassandra.apache.org/_/quickstart.html)
>    2. For a managed offering [Astra DB](https://astra.datastax.com/) offers a healthy free tier offering.

## 依赖（Dependencies）

> [!tip] 提示
> 对于依赖管理，我们建议使用 Spring AI BOM，如[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节所述。

> [!quote]- 英文原文
> For dependency management, we recommend using the Spring AI BOM as explained in the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section.

将这些依赖添加到你的项目中：

- 仅使用 Cassandra 向量存储：

> [!quote]- 英文原文
> Add these dependencies to your project:
>
> - For just the Cassandra Vector Store:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-cassandra-store</artifactId>
</dependency>
```

- 或者，使用该存储及其 `CqlSession` 的 Spring Boot 自动配置：

> [!quote]- 英文原文
> - Or, for the Spring Boot auto-configuration of the store and its `CqlSession`:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-cassandra</artifactId>
</dependency>
```

该 starter 不包含嵌入模型。请添加一个 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 实现，例如用于本地 ONNX all-MiniLM-L6-v2 模型的 `spring-ai-starter-model-transformers`。

> [!quote]- 英文原文
> The starter does not include an embedding model. Add one of the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] implementations, for example `spring-ai-starter-model-transformers` for the local ONNX all-MiniLM-L6-v2 model.

## 配置属性（Configuration Properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 Apache Cassandra 向量存储。

| 属性 | 默认值 |
| --- | --- |
| `spring.ai.vectorstore.cassandra.keyspace` | springframework |
| `spring.ai.vectorstore.cassandra.table` | ai_vector_store |
| `spring.ai.vectorstore.cassandra.initialize-schema` | false |
| `spring.ai.vectorstore.cassandra.index-name` |  |
| `spring.ai.vectorstore.cassandra.content-column-name` | content |
| `spring.ai.vectorstore.cassandra.embedding-column-name` | embedding |
| `spring.ai.vectorstore.cassandra.fixed-thread-pool-executor-size` | 16 |

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the Apache Cassandra vector store.
>
> | Property | Default Value |
> | --- | --- |
> | `spring.ai.vectorstore.cassandra.keyspace` | springframework |
> | `spring.ai.vectorstore.cassandra.table` | ai_vector_store |
> | `spring.ai.vectorstore.cassandra.initialize-schema` | false |
> | `spring.ai.vectorstore.cassandra.index-name` |  |
> | `spring.ai.vectorstore.cassandra.content-column-name` | content |
> | `spring.ai.vectorstore.cassandra.embedding-column-name` | embedding |
> | `spring.ai.vectorstore.cassandra.fixed-thread-pool-executor-size` | 16 |

## 用法（Usage）

### 基本用法（Basic Usage）

将 `CassandraVectorStore` 实例创建为 Spring Bean：

> [!quote]- 英文原文
> Create a CassandraVectorStore instance as a Spring Bean:

```java
@Bean
public VectorStore vectorStore(CqlSession session, EmbeddingModel embeddingModel) {
    return CassandraVectorStore.builder(embeddingModel)
        .session(session)
        .keyspace("my_keyspace")
        .table("my_vectors")
        // metadata keys are stored and filterable only when they are configured as columns
        .addMetadataColumns(new SchemaColumn("key1", DataTypes.TEXT, SchemaColumnTags.INDEXED))
        .build();
}
```

获得向量存储实例后，你就可以添加文档并执行搜索：

> [!quote]- 英文原文
> Once you have the vector store instance, you can add documents and perform searches:

```java
// Add documents
vectorStore.add(List.of(
    new Document("1", "content1", Map.of("key1", "value1")),
    new Document("2", "content2", Map.of("key2", "value2"))
));

// Search with filters
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder().query("search text")
        .topK(5)
        .similarityThreshold(0.7)
        .filterExpression("key1 == 'value1'")
        .build()
);
```

### 高级配置（Advanced Configuration）

对于更复杂的用例，你可以在 Spring Bean 中配置其他设置：

> [!quote]- 英文原文
> For more complex use cases, you can configure additional settings in your Spring Bean:

```java
@Bean
public VectorStore vectorStore(CqlSession session, EmbeddingModel embeddingModel) {
    return CassandraVectorStore.builder(embeddingModel)
        .session(session)
        .keyspace("my_keyspace")
        .table("my_vectors")
        // Configure primary keys
        .partitionKeys(List.of(
            new SchemaColumn("id", DataTypes.TEXT),
            new SchemaColumn("category", DataTypes.TEXT)
        ))
        .clusteringKeys(List.of(
            new SchemaColumn("timestamp", DataTypes.TIMESTAMP)
        ))
        // Add metadata columns with optional indexing
        .addMetadataColumns(
            new SchemaColumn("category", DataTypes.TEXT, SchemaColumnTags.INDEXED),
            new SchemaColumn("score", DataTypes.DOUBLE)
        )
        // Customize column names
        .contentColumnName("text")
        .embeddingColumnName("vector")
        // Performance tuning
        .fixedThreadPoolExecutorSize(32)
        // Schema management
        .initializeSchema(true)
        // Custom batching strategy
        .batchingStrategy(new TokenCountBatchingStrategy())
        .build();
}
```

### 连接配置（Connection Configuration）

配置与 Cassandra 的连接有两种方式：

- 使用注入的 `CqlSession`（推荐）：

> [!quote]- 英文原文
> There are two ways to configure the connection to Cassandra:
>
> - Using an injected CqlSession (recommended):

```java
@Bean
public VectorStore vectorStore(CqlSession session, EmbeddingModel embeddingModel) {
    return CassandraVectorStore.builder(embeddingModel)
        .session(session)
        .keyspace("my_keyspace")
        .table("my_vectors")
        .build();
}
```

- 在 builder 中直接使用连接详情：

> [!quote]- 英文原文
> - Using connection details directly in the builder:

```java
@Bean
public VectorStore vectorStore(EmbeddingModel embeddingModel) {
    return CassandraVectorStore.builder(embeddingModel)
        .contactPoint(new InetSocketAddress("localhost", 9042))
        .localDatacenter("datacenter1")
        .keyspace("my_keyspace")
        .build();
}
```

### 元数据过滤（Metadata Filtering）

你可以在 `CassandraVectorStore` 中使用通用且可移植的元数据过滤器。元数据列要可搜索，必须是主键或已建立 SAI 索引。要让非主键列建立索引，请使用 `SchemaColumnTags.INDEXED` 配置该元数据列。

> [!quote]- 英文原文
> You can leverage the generic, portable metadata filters with the CassandraVectorStore. For metadata columns to be searchable they must be either primary keys or SAI indexed. To make non-primary-key columns indexed, configure the metadata column with the `SchemaColumnTags.INDEXED`.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(
    SearchRequest.builder().query("The World")
        .topK(5)
        .filterExpression("country in ['UK', 'NL'] && year >= 2020").build());
```

或者以编程方式使用表达式 DSL：

> [!quote]- 英文原文
> or programmatically using the expression DSL:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();
Filter.Expression f = b.and(
        b.in("country", "UK", "NL"),
        b.gte("year", 2020)
    ).build();

vectorStore.similaritySearch(
    SearchRequest.builder().query("The World")
        .topK(5)
        .filterExpression(f).build());
```

这些可移植的过滤表达式会自动转换为 [CQL 查询](https://cassandra.apache.org/doc/latest/cassandra/developing/cql/index.html)。

> [!quote]- 英文原文
> The portable filter expressions get automatically converted into [CQL queries](https://cassandra.apache.org/doc/latest/cassandra/developing/cql/index.html).

支持的运算符有 `==`、`!=`、`>`、`>=`、`<`、`⇐` 和 `in`，可与 `&&` 及 `||` 组合使用。其他运算符（如 `nin` 和 `not`）会抛出 `UnsupportedOperationException`。

> [!quote]- 英文原文
> The supported operators are `==`, `!=`, `>`, `>=`, `<`, `⇐` and `in`, combined with `&&` and `||`. Other operators, such as `nin` and `not`, throw an `UnsupportedOperationException`.

## 高级示例：基于 Wikipedia 数据集的向量存储（Advanced Example: Vector Store on top of Wikipedia Dataset）

以下示例演示如何在已有模式上使用该存储。这里我们使用 [github.com/datastax-labs/colbert-wikipedia-data](https://github.com/datastax-labs/colbert-wikipedia-data) 项目中的模式，该项目附带了完整的、已为你向量化好的 Wikipedia 数据集。

> [!quote]- 英文原文
> The following example demonstrates how to use the store on an existing schema. Here we use the schema from the [github.com/datastax-labs/colbert-wikipedia-data](https://github.com/datastax-labs/colbert-wikipedia-data) project which comes with the full wikipedia dataset ready vectorized for you.

首先，在 Cassandra 数据库中创建模式：

> [!quote]- 英文原文
> First, create the schema in the Cassandra database:

```bash
wget https://s.apache.org/colbert-wikipedia-schema-cql -O colbert-wikipedia-schema.cql
cqlsh -f colbert-wikipedia-schema.cql
```

然后使用 builder 模式配置该存储：

> [!quote]- 英文原文
> Then configure the store using the builder pattern:

```java
@Bean
public VectorStore vectorStore(CqlSession session, EmbeddingModel embeddingModel) {
    List<SchemaColumn> partitionColumns = List.of(
        new SchemaColumn("wiki", DataTypes.TEXT),
        new SchemaColumn("language", DataTypes.TEXT),
        new SchemaColumn("title", DataTypes.TEXT)
    );

    List<SchemaColumn> clusteringColumns = List.of(
        new SchemaColumn("chunk_no", DataTypes.INT),
        new SchemaColumn("bert_embedding_no", DataTypes.INT)
    );

    List<SchemaColumn> extraColumns = List.of(
        new SchemaColumn("revision", DataTypes.INT),
        new SchemaColumn("id", DataTypes.INT)
    );

    return CassandraVectorStore.builder(embeddingModel)
        .session(session)
        .keyspace("wikidata")
        .table("articles")
        .partitionKeys(partitionColumns)
        .clusteringKeys(clusteringColumns)
        .contentColumnName("body")
        .embeddingColumnName("all_minilm_l6_v2_embedding")
        .indexName("all_minilm_l6_v2_ann")
        .initializeSchema(false)
        .addMetadataColumns(extraColumns)
        .primaryKeyTranslator((List<Object> primaryKeys) -> {
            if (primaryKeys.isEmpty()) {
                return "test§¶0";
            }
            return String.format("%s§¶%s", primaryKeys.get(2), primaryKeys.get(3));
        })
        .documentIdTranslator((id) -> {
            String[] parts = id.split("§¶");
            String title = parts[0];
            int chunk_no = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            return List.of("simplewiki", "en", title, chunk_no, 0);
        })
        .build();
}

@Bean
public EmbeddingModel embeddingModel() {
    // default is ONNX all-MiniLM-L6-v2 which is what we want
    return new TransformersEmbeddingModel();
}
```

### 加载完整的 Wikipedia 数据集（Loading the Complete Wikipedia Dataset）

要加载完整的 Wikipedia 数据集：

1. 从 [s.apache.org/simplewiki-sstable-tar](https://s.apache.org/simplewiki-sstable-tar) 下载 `simplewiki-sstable.tar`（这需要一些时间，该文件有数十 GB）

2. 加载数据：

> [!quote]- 英文原文
> To load the full wikipedia dataset:
>
> 1. Download `simplewiki-sstable.tar` from [s.apache.org/simplewiki-sstable-tar](https://s.apache.org/simplewiki-sstable-tar) (this will take a while, the file is tens of GBs)
>
> 2. Load the data:

```
tar -xf simplewiki-sstable.tar -C ${CASSANDRA_DATA}/data/wikidata/articles-*/
nodetool import wikidata articles ${CASSANDRA_DATA}/data/wikidata/articles-*/
```

> [!note] 说明
> - 如果该表中已有数据，请检查 tarball 中的文件，确保在执行 `tar` 时不会覆盖现有的 sstable。
>
> - `nodetool import` 的替代方案是直接重启 Cassandra。
>
> - 如果索引出现任何失败，它们会被自动重建。

> [!quote]- 英文原文
> - If you have existing data in this table, check the tarball’s files don’t clobber existing sstables when doing the `tar`.
>
> - An alternative to `nodetool import` is to just restart Cassandra.
>
> - If there are any failures in the indexes they will be rebuilt automatically.

## 访问原生客户端（Accessing the Native Client）

Cassandra 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Cassandra 客户端（`CqlSession`）的访问：

> [!quote]- 英文原文
> The Cassandra Vector Store implementation provides access to the underlying native Cassandra client (`CqlSession`) through the `getNativeClient()` method:

```java
CassandraVectorStore vectorStore = context.getBean(CassandraVectorStore.class);
Optional<CqlSession> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    CqlSession session = nativeClient.get();
    // Use the native client for Cassandra-specific operations
}
```

原生客户端让你能够使用 `VectorStore` 接口可能未暴露的 Cassandra 特有功能与操作。

> [!quote]- 英文原文
> The native client gives you access to Cassandra-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Apache Cassandra Vector Store](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/apache-cassandra.html) · Spring AI 2.1.1 · 译于 2026-12-20
