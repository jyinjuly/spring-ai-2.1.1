---
title: Redis
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/redis.html
source_title: Redis
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Redis（Redis）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `RedisVectorStore`，以存储文档嵌入并执行相似性搜索。

> [!quote]- 英文原文
> This section walks you through setting up `RedisVectorStore` to store document embeddings and perform similarity searches.

[Redis](https://redis.io) 是一个开源（BSD 许可）、基于内存的数据结构存储，可用作数据库、缓存、消息代理和流式引擎。Redis 提供字符串、哈希、列表、集合、带范围查询的有序集合、位图、HyperLogLog、地理空间索引和流等数据结构。

> [!quote]- 英文原文
> [Redis](https://redis.io) is an open source (BSD licensed), in-memory data structure store used as a database, cache, message broker, and streaming engine. Redis provides data structures such as strings, hashes, lists, sets, sorted sets with range queries, bitmaps, hyperloglogs, geospatial indexes, and streams.

[Redis Search and Query](https://redis.io/docs/interact/search-and-query/) 扩展了 Redis OSS 的核心功能，使你可以将 Redis 用作向量数据库：

- 在哈希或 JSON 文档中存储向量及其关联元数据

- 检索向量

- 执行向量相似性搜索（KNN）

- 执行带半径阈值的范围向量搜索

- 对 TEXT 字段执行全文搜索

- 支持多种距离度量（COSINE、L2、IP）和向量算法（HNSW、FLAT）

> [!quote]- 英文原文
> [Redis Search and Query](https://redis.io/docs/interact/search-and-query/) extends the core features of Redis OSS and allows you to use Redis as a vector database:
>
> - Store vectors and the associated metadata within hashes or JSON documents
>
> - Retrieve vectors
>
> - Perform vector similarity searches (KNN)
>
> - Perform range-based vector searches with radius threshold
>
> - Perform full-text searches on TEXT fields
>
> - Support for multiple distance metrics (COSINE, L2, IP) and vector algorithms (HNSW, FLAT)

## 先决条件（Prerequisites）

1. 一个 Redis Stack 实例
   - [Redis Cloud](https://app.redislabs.com/#/)（推荐）

   - [Docker](https://hub.docker.com/r/redis/redis-stack) 镜像 *redis/redis-stack:latest*

2. 用于计算文档嵌入的 `EmbeddingModel` 实例。有多种可用选项：
   - 如果需要，为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API key，以生成由 `RedisVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> 1. A Redis Stack instance
>    - [Redis Cloud](https://app.redislabs.com/#/) (recommended)
>
>    - [Docker](https://hub.docker.com/r/redis/redis-stack) image *redis/redis-stack:latest*
>
> 2. `EmbeddingModel` instance to compute the document embeddings. Several options are available:
>    - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `RedisVectorStore`.

## 自动配置（Auto-configuration）

Spring AI 为 Redis 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Redis Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-redis</artifactId>
</dependency>
```

或添加到 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-redis'
}
```

> [!important] 重要
> 自动配置的 `RedisVectorStore` 从 `JedisConnectionFactory` 读取连接。该启动器同时引入 Jedis 和 Lettuce，而当两者都存在时，Spring Boot 会创建一个 Lettuce 连接工厂。请设置 `spring.data.redis.client-type=jedis`，否则无法创建 `RedisVectorStore` bean。

> [!quote]- 英文原文
> The auto-configured `RedisVectorStore` reads its connection from a `JedisConnectionFactory`. The starter brings both Jedis and Lettuce, and Spring Boot creates a Lettuce connection factory when both are present. Set `spring.data.redis.client-type=jedis`, or the `RedisVectorStore` bean cannot be created.

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]部分，将 Spring AI BOM 添加到构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]部分，将 Maven Central 和/或 Snapshot 仓库添加到构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

向量存储实现可以为你初始化所需的模式，但你必须通过在适当的构造器中指定 `initializeSchema` 布尔值，或在 `application.properties` 文件中设置 `…​initialize-schema=true` 来显式启用。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor or by setting `…​initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> 模式初始化需要显式启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

请查看向量存储的[[Redis#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Redis#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

此外，你还需要一个已配置的 `EmbeddingModel` bean。有关更多信息，请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 部分。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在，你可以在应用中将 `RedisVectorStore` 作为向量存储自动注入。

> [!quote]- 英文原文
> Now you can auto-wire the `RedisVectorStore` as a vector store in your application.

```java
@Autowired VectorStore vectorStore;

// ...

List <Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Redis
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

要在自动配置的 Redis 模式中包含自定义元数据字段，请定义一个 `List<RedisVectorStore.MetadataField>` bean：

> [!quote]- 英文原文
> To include custom metadata fields in the auto-configured Redis schema, define a `List<RedisVectorStore.MetadataField>` bean:

```java
@Bean
List<RedisVectorStore.MetadataField> redisMetadataFields() {
    return List.of(RedisVectorStore.MetadataField.tag("conversationId"));
}
```

### 配置属性（Configuration Properties）

要连接 Redis 并使用 `RedisVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.yml` 提供简单配置，

> [!quote]- 英文原文
> To connect to Redis and use the `RedisVectorStore`, you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`,

```yaml
spring:
  data:
    redis:
      client-type: jedis
      url: <redis instance url>
  ai:
    vectorstore:
      redis:
        initialize-schema: true
        index-name: custom-index
        prefix: custom-prefix
```

或者，可以通过 Spring Boot 的 *application.properties* 提供 Redis 连接配置的简单配置。

> [!quote]- 英文原文
> For redis connection configuration, alternatively, a simple configuration can be provided via Spring Boot’s *application.properties*.

```properties
spring.data.redis.client-type=jedis
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.username=default
spring.data.redis.password=
```

以 `spring.ai.vectorstore.redis.*` 开头的属性用于配置 `RedisVectorStore`：

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.redis.initialize-schema` | 是否初始化所需的模式 | `false` |
| `spring.ai.vectorstore.redis.index-name` | 存储向量的索引名称 | `default-index` |
| `spring.ai.vectorstore.redis.prefix` | Redis 键的前缀 | `default:` |
| `spring.ai.vectorstore.redis.dimensions` | 索引的向量大小。为 `initialize-schema` 创建的索引指定大小，也是 `upsert` 用来校验向量的大小。如果未设置，则从现有索引读取，或从 `EmbeddingModel` 获取。 | - |
| `spring.ai.vectorstore.redis.hnsw.m` | HNSW：最大出向连接数 | `16` |
| `spring.ai.vectorstore.redis.hnsw.ef-construction` | HNSW：建立索引期间的最大连接数 | `200` |
| `spring.ai.vectorstore.redis.hnsw.ef-runtime` | HNSW：搜索期间考虑的连接数 | `10` |

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.redis.*` are used to configure the `RedisVectorStore`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.redis.initialize-schema` | Whether to initialize the required schema | `false` |
> | `spring.ai.vectorstore.redis.index-name` | The name of the index to store the vectors | `default-index` |
> | `spring.ai.vectorstore.redis.prefix` | The prefix for Redis keys | `default:` |
> | `spring.ai.vectorstore.redis.dimensions` | The vector size of the index. Sizes an index created by `initialize-schema` and is the size `upsert` checks vectors against. If not set, it is read from the existing index, or taken from the `EmbeddingModel`. | - |
> | `spring.ai.vectorstore.redis.hnsw.m` | HNSW: Number of maximum outgoing connections | `16` |
> | `spring.ai.vectorstore.redis.hnsw.ef-construction` | HNSW: Number of maximum connections during index building | `200` |
> | `spring.ai.vectorstore.redis.hnsw.ef-runtime` | HNSW: Number of connections to consider during search | `10` |

距离度量、向量算法、文本评分器和默认范围阈值没有对应属性。要更改它们，请定义你自己的 `RedisVectorStore` bean，并在 `RedisVectorStore.builder()` 上设置这些选项，如“手动配置”一节所述。

> [!quote]- 英文原文
> The distance metric, the vector algorithm, the text scorer and the default range threshold have no properties. To change them, define your own `RedisVectorStore` bean and set them on `RedisVectorStore.builder()`, as described in the Manual Configuration section.

## 元数据过滤（Metadata Filtering）

你也可以在 Redis 中使用通用的可移植[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with Redis as well.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(SearchRequest.builder()
        .query("The World")
        .topK(TOP_K)
        .similarityThreshold(SIMILARITY_THRESHOLD)
        .filterExpression("country in ['UK', 'NL'] && year >= 2020").build());
```

或者使用 `Filter.Expression` DSL 以编程方式实现：

> [!quote]- 英文原文
> or programmatically using the `Filter.Expression` DSL:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();

vectorStore.similaritySearch(SearchRequest.builder()
        .query("The World")
        .topK(TOP_K)
        .similarityThreshold(SIMILARITY_THRESHOLD)
        .filterExpression(b.and(
                b.in("country", "UK", "NL"),
                b.gte("year", 2020)).build()).build());
```

> [!note] 说明
> 这些（可移植的）过滤器表达式会自动转换为 [Redis 搜索查询](https://redis.io/docs/interact/search-and-query/query/)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into [Redis search queries](https://redis.io/docs/interact/search-and-query/query/).

例如，这个可移植的过滤器表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
country in ['UK', 'NL'] && year >= 2020
```

会被转换为 Redis 专有的过滤器格式：

> [!quote]- 英文原文
> is converted into the proprietary Redis filter format:

```text
@country:{UK | NL} @year:[2020 inf]
```

## Upsert 支持（Upsert support）

`RedisVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以写入文档以及在其他地方计算好的嵌入，而不必由存储来生成嵌入。再次写入同一个 id 会替换现有行，因此使用稳定 id 重新运行不会产生重复项。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `RedisVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the existing row, so a re-run with stable ids does not create duplicates. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

Redis 会存储你写入的每个元数据键，但搜索只返回通过 `metadataFields` 声明的字段，因此其他字段返回时都会缺失。请声明你需要返回的键，而不只是用于过滤的键：

> [!quote]- 英文原文
> Redis stores every metadata key you write, but a search returns only the fields declared through `metadataFields`, so anything else comes back missing. Declare the keys you need returned, not just the ones you filter on:

```java
RedisVectorStore.builder(jedisClient, embeddingModel)
    .metadataFields(MetadataField.tag(DocumentMetadata.CONTENT_REF.value()))
    .initializeSchema(true)
    .build();
```

当存储第一次写入携带未声明字段的文档时，会记录一条警告。

> [!quote]- 英文原文
> The store logs a warning the first time it writes a document carrying an undeclared field.

> [!caution] 谨慎
> 宽度与索引不匹配的向量会成功写入，但随后永远不会被索引，因此该行存在，却没有任何搜索会返回它。唯一的线索是 `FT.INFO` 中的 `hash_indexing_failures` 计数器。要向已有索引的存储添加字段，必须重建索引。

> [!quote]- 英文原文
> A vector whose width does not match the index is written successfully and then never indexed, so the row exists but no search returns it. The only trace is the `hash_indexing_failures` counter in `FT.INFO`. Adding a field to a store that already has an index means recreating the index.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你还可以手动配置 Redis 向量存储。为此，你需要将 `spring-ai-redis-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the Redis vector store. For this you need to add the `spring-ai-redis-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-redis-store</artifactId>
</dependency>
```

或添加到 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-redis-store'
}
```

创建一个 `RedisClient` bean：

> [!quote]- 英文原文
> Create a `RedisClient` bean:

```java
@Bean
public RedisClient jedisClient() {
    return RedisClient.builder().hostAndPort("<host>", 6379).build();
}
```

然后使用构建器模式创建 `RedisVectorStore` bean：

> [!quote]- 英文原文
> Then create the `RedisVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(RedisClient jedisClient, EmbeddingModel embeddingModel) {
    return RedisVectorStore.builder(jedisClient, embeddingModel)
        .indexName("custom-index")                // Optional: defaults to "spring-ai-index"
        .prefix("custom-prefix")                  // Optional: defaults to "embedding:"
        .contentFieldName("content")              // Optional: field for document content
        .embeddingFieldName("embedding")          // Optional: field for vector embeddings
        .vectorAlgorithm(Algorithm.HNSW)          // Optional: HNSW or FLAT (defaults to HNSW)
        .distanceMetric(DistanceMetric.COSINE)    // Optional: COSINE, L2, or IP (defaults to COSINE)
        .hnswM(16)                                // Optional: HNSW connections (defaults to 16)
        .hnswEfConstruction(200)                  // Optional: HNSW build parameter (defaults to 200)
        .hnswEfRuntime(10)                        // Optional: HNSW search parameter (defaults to 10)
        .defaultRangeThreshold(0.8)               // Optional: default radius for range searches
        .textScorer(TextScorer.BM25)              // Optional: text scoring algorithm (defaults to BM25)
        .metadataFields(                          // Optional: define metadata fields for filtering
            MetadataField.tag("country"),
            MetadataField.numeric("year"),
            MetadataField.text("description"))
        .initializeSchema(true)                   // Optional: defaults to false
        .batchingStrategy(new TokenCountBatchingStrategy()) // Optional: defaults to TokenCountBatchingStrategy
        .build();
}

// This can be any EmbeddingModel implementation
@Bean
public EmbeddingModel embeddingModel() {
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

> [!note] 说明
> 你必须为过滤表达式中使用的任何元数据字段明确列出所有元数据字段名称和类型（`TAG`、`TEXT` 或 `NUMERIC`）。上面的 `metadataFields` 注册了可过滤的元数据字段：类型为 `TAG` 的 `country`，以及类型为 `NUMERIC` 的 `year`。

> [!quote]- 英文原文
> You must list explicitly all metadata field names and types (`TAG`, `TEXT`, or `NUMERIC`) for any metadata field used in filter expressions. The `metadataFields` above registers filterable metadata fields: `country` of type `TAG`, `year` of type `NUMERIC`.

## 访问原生客户端（Accessing the Native Client）

Redis 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Redis 客户端（`RedisClient`）的访问：

> [!quote]- 英文原文
> The Redis Vector Store implementation provides access to the underlying native Redis client (`RedisClient`) through the `getNativeClient()` method:

```java
RedisVectorStore vectorStore = context.getBean(RedisVectorStore.class);
Optional<RedisClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    RedisClient jedisClient = nativeClient.get();
    // Use the native client for Redis-specific operations
}
```

通过原生客户端，你可以访问 `VectorStore` 接口可能未暴露的 Redis 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to Redis-specific features and operations that might not be exposed through the `VectorStore` interface.

## 距离度量（Distance Metrics）

Redis 向量存储支持三种用于向量相似性的距离度量：

- **COSINE**：余弦相似度（默认）——衡量向量之间夹角的余弦值

- **L2**：欧几里得距离——衡量向量之间的直线距离

- **IP**：内积——衡量向量之间的点积

> [!quote]- 英文原文
> The Redis Vector Store supports three distance metrics for vector similarity:
>
> - **COSINE**: Cosine similarity (default) - measures the cosine of the angle between vectors
>
> - **L2**: Euclidean distance - measures the straight-line distance between vectors
>
> - **IP**: Inner Product - measures the dot product between vectors

每个度量都会自动归一化为 0-1 的相似性分数，其中 1 表示最相似。

> [!quote]- 英文原文
> Each metric is automatically normalized to a 0-1 similarity score, where 1 is most similar.

```java
RedisVectorStore vectorStore = RedisVectorStore.builder(jedisClient, embeddingModel)
    .distanceMetric(DistanceMetric.COSINE)  // or L2, IP
    .build();
```

## HNSW 算法配置（HNSW Algorithm Configuration）

Redis 向量存储默认使用 HNSW（Hierarchical Navigable Small World，分层可导航小世界）算法来高效执行近似最近邻搜索。你可以针对具体用例调整 HNSW 参数：

> [!quote]- 英文原文
> The Redis Vector Store uses the HNSW (Hierarchical Navigable Small World) algorithm by default for efficient approximate nearest neighbor search. You can tune the HNSW parameters for your specific use case:

```java
RedisVectorStore vectorStore = RedisVectorStore.builder(jedisClient, embeddingModel)
    .vectorAlgorithm(Algorithm.HNSW)
    .hnswM(32)                    // Maximum outgoing connections per node (default: 16)
    .hnswEfConstruction(100)      // Connections during index building (default: 200)
    .hnswEfRuntime(50)            // Connections during search (default: 10)
    .build();
```

参数指南：

- **M**：值越高，召回率越好，但会增加内存占用和索引时间。典型值：12-48。

- **EF_CONSTRUCTION**：值越高，索引质量越好，但会增加构建时间。典型值：100-500。

- **EF_RUNTIME**：值越高，搜索准确性越好，但会增加延迟。典型值：10-100。

> [!quote]- 英文原文
> Parameter guidelines:
>
> - **M**: Higher values improve recall but increase memory usage and index time. Typical values: 12-48.
>
> - **EF_CONSTRUCTION**: Higher values improve index quality but increase build time. Typical values: 100-500.
>
> - **EF_RUNTIME**: Higher values improve search accuracy but increase latency. Typical values: 10-100.

对于较小的数据集，或需要精确结果时，请改用 FLAT 算法：

> [!quote]- 英文原文
> For smaller datasets or when exact results are required, use the FLAT algorithm instead:

```java
RedisVectorStore vectorStore = RedisVectorStore.builder(jedisClient, embeddingModel)
    .vectorAlgorithm(Algorithm.FLAT)
    .build();
```

## 文本搜索（Text Search）

Redis 向量存储使用 Redis Query Engine 的全文搜索功能提供文本搜索能力。这使你可以根据 TEXT 字段中的关键词和短语查找文档：

> [!quote]- 英文原文
> The Redis Vector Store provides text search capabilities using Redis Query Engine’s full-text search features. This allows you to find documents based on keywords and phrases in TEXT fields:

```java
// Search for documents containing specific text
List<Document> textResults = vectorStore.searchByText(
    "machine learning",   // search query
    "content",            // field to search (must be TEXT type)
    10,                   // limit
    "category == 'AI'"    // optional filter expression
);
```

文本搜索支持：

- 单词搜索

- 当 `inOrder` 为 true 时，执行精确匹配的短语搜索

- 当 `inOrder` 为 false 时，执行具有 OR 语义的基于词的搜索

- 停用词过滤，以忽略常见词

- 多种文本评分算法

> [!quote]- 英文原文
> Text search supports:
>
> - Single word searches
>
> - Phrase searches with exact matching when `inOrder` is true
>
> - Term-based searches with OR semantics when `inOrder` is false
>
> - Stopword filtering to ignore common words
>
> - Multiple text scoring algorithms

在构建时配置文本搜索行为：

> [!quote]- 英文原文
> Configure text search behavior at construction time:

```java
RedisVectorStore vectorStore = RedisVectorStore.builder(jedisClient, embeddingModel)
    .textScorer(TextScorer.TFIDF)                    // Text scoring algorithm
    .inOrder(true)                                   // Match terms in order
    .stopwords(Set.of("is", "a", "the", "and"))      // Ignore common words
    .metadataFields(MetadataField.text("description")) // Define TEXT fields
    .build();
```

### 文本评分算法（Text Scoring Algorithms）

提供以下几种文本评分算法：

- **BM25**：带词项饱和度的现代版 TF-IDF（默认）

- **TFIDF**：经典的词频-逆文档频率

- **BM25STD**：标准化 BM25

- **DISMAX**：析取最大值（Disjunction max）

- **DOCSCORE**：文档分数

> [!quote]- 英文原文
> Several text scoring algorithms are available:
>
> - **BM25**: Modern version of TF-IDF with term saturation (default)
>
> - **TFIDF**: Classic term frequency-inverse document frequency
>
> - **BM25STD**: Standardized BM25
>
> - **DISMAX**: Disjunction max
>
> - **DOCSCORE**: Document score

分数会归一化到 0-1 范围，以与向量相似性分数保持一致。

> [!quote]- 英文原文
> Scores are normalized to a 0-1 range for consistency with vector similarity scores.

## 范围搜索（Range Search）

范围搜索返回指定半径阈值内的所有文档，而不是固定数量的最近邻：

> [!quote]- 英文原文
> The range search returns all documents within a specified radius threshold, rather than a fixed number of nearest neighbors:

```java
// Search with explicit radius
List<Document> rangeResults = vectorStore.searchByRange(
    "AI and machine learning",  // query
    0.8,                        // radius (similarity threshold)
    "category == 'AI'"          // optional filter expression
);
```

你还可以在构建时设置默认范围阈值：

> [!quote]- 英文原文
> You can also set a default range threshold at construction time:

```java
RedisVectorStore vectorStore = RedisVectorStore.builder(jedisClient, embeddingModel)
    .defaultRangeThreshold(0.8)  // Set default threshold
    .build();

// Use default threshold
List<Document> results = vectorStore.searchByRange("query");
```

当你想检索相似性阈值以上的所有相关文档，而不想限制为特定数量时，范围搜索非常有用。

> [!quote]- 英文原文
> Range search is useful when you want to retrieve all relevant documents above a similarity threshold, rather than limiting to a specific count.

**来源**：[Redis](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/redis.html) · Spring AI 2.1.1 · 译于 2026-12-20
