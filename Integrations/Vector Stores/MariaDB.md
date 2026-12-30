---
title: MariaDB 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/mariadb.html
source_title: MariaDB Vector Store
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MariaDB 向量存储（MariaDB Vector Store）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `MariaDBVectorStore`，以存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up `MariaDBVectorStore` to store document embeddings and perform similarity searches.

[MariaDB Vector](https://mariadb.org/projects/mariadb-vector/) 是 MariaDB 11.7 的一部分，可存储和搜索由机器学习生成的嵌入。它使用向量索引提供高效的向量相似度搜索能力，同时支持余弦相似度和欧氏距离度量。

> [!quote]- 英文原文
> [MariaDB Vector](https://mariadb.org/projects/mariadb-vector/) is part of MariaDB 11.7 and enables storing and searching over machine learning-generated embeddings. It provides efficient vector similarity search capabilities using vector indexes, supporting both cosine similarity and Euclidean distance metrics.

## 前提条件（Prerequisites）

- 一个正在运行的 MariaDB（11.7+）实例。可选以下方式：

  - [Docker](https://hub.docker.com/_/mariadb) 镜像

  - [MariaDB Server](https://mariadb.org/download/)

  - [MariaDB SkySQL](https://mariadb.com/products/skysql/)

- 如有需要，还需要为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API 密钥，用于生成由 `MariaDBVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> - A running MariaDB (11.7+) instance. The following options are available:
>   - [Docker](https://hub.docker.com/_/mariadb) image
>   - [MariaDB Server](https://mariadb.org/download/)
>   - [MariaDB SkySQL](https://mariadb.com/products/skysql/)
>
> - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `MariaDBVectorStore`.

## 自动配置（Auto-Configuration）

Spring AI 为 MariaDB Vector Store 提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the MariaDB Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-mariadb</artifactId>
</dependency>
```

或将其添加到你的 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-mariadb'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

该向量存储实现可以为你初始化所需的 schema，但你必须显式启用：在相应的构造函数中指定 `initializeSchema` 布尔值，或在 `application.properties` 文件中设置 `…initialize-schema=true`。

> [!quote]- 英文原文
> The vector store implementation can initialize the required schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor or by setting `…initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> schema 初始化需要显式启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

此外，你还需要一个已配置的 `EmbeddingModel` bean。更多信息请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

例如，要使用 [[OpenAI Embeddings|OpenAI EmbeddingModel]]，请添加以下依赖：

> [!quote]- 英文原文
> For example, to use the [[OpenAI Embeddings|OpenAI EmbeddingModel]], add the following dependency:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或快照仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

现在你可以在应用中自动注入 `MariaDBVectorStore`：

> [!quote]- 英文原文
> Now you can auto-wire the `MariaDBVectorStore` in your application:

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to MariaDB
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接到 MariaDB 并使用 `MariaDBVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.yml` 提供简单配置：

> [!quote]- 英文原文
> To connect to MariaDB and use the `MariaDBVectorStore`, you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mariadb://localhost/db
    username: myUser
    password: myPassword
  ai:
    vectorstore:
      mariadb:
        initialize-schema: true
        distance-type: COSINE
        dimensions: 1536
```

> [!tip] 提示
> 如果你通过 [Docker Compose](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.docker-compose) 或 [Testcontainers](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.testcontainers) 将 MariaDB Vector 作为 Spring Boot 开发服务运行，则无需配置 URL、用户名和密码，因为它们由 Spring Boot 自动配置。

> [!quote]- 英文原文
> If you run MariaDB Vector as a Spring Boot dev service via [Docker Compose](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.docker-compose) or [Testcontainers](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.testcontainers), you don’t need to configure URL, username and password since they are autoconfigured by Spring Boot.

以 `spring.ai.vectorstore.mariadb.*` 开头的属性用于配置 `MariaDBVectorStore`：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.mariadb.initialize-schema` | 是否初始化所需的 schema | `false` |
| `spring.ai.vectorstore.mariadb.distance-type` | 搜索的距离类型。使用 `COSINE`（默认）或 `EUCLIDEAN`。如果向量已归一化为长度 1，可以使用 `EUCLIDEAN` 以获得最佳性能。 | `COSINE` |
| `spring.ai.vectorstore.mariadb.dimensions` | 嵌入维度。如果未显式指定，将从提供的 `EmbeddingModel` 中获取维度。 | `1536` |
| `spring.ai.vectorstore.mariadb.remove-existing-vector-store-table` | 启动时删除现有的向量存储表。 | `false` |
| `spring.ai.vectorstore.mariadb.schema-name` | 向量存储的 schema 名称 | `null` |
| `spring.ai.vectorstore.mariadb.table-name` | 向量存储的表名 | `vector_store` |
| `spring.ai.vectorstore.mariadb.schema-validation` | 启用 schema 名称和表名校验，以确保它们是合法且已存在的对象。 | `false` |

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.mariadb.*` are used to configure the `MariaDBVectorStore`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.mariadb.initialize-schema` | Whether to initialize the required schema | `false` |
> | `spring.ai.vectorstore.mariadb.distance-type` | Search distance type. Use `COSINE` (default) or `EUCLIDEAN`. If vectors are normalized to length 1, you can use `EUCLIDEAN` for best performance. | `COSINE` |
> | `spring.ai.vectorstore.mariadb.dimensions` | Embeddings dimension. If not specified explicitly, will retrieve dimensions from the provided `EmbeddingModel`. | `1536` |
> | `spring.ai.vectorstore.mariadb.remove-existing-vector-store-table` | Deletes the existing vector store table on startup. | `false` |
> | `spring.ai.vectorstore.mariadb.schema-name` | Vector store schema name | `null` |
> | `spring.ai.vectorstore.mariadb.table-name` | Vector store table name | `vector_store` |
> | `spring.ai.vectorstore.mariadb.schema-validation` | Enables schema and table name validation to ensure they are valid and existing objects. | `false` |

> [!tip] 提示
> 如果你配置了自定义 schema 和/或表名，建议通过设置 `spring.ai.vectorstore.mariadb.schema-validation=true` 来启用 schema 校验。这可以确保名称的正确性，并降低 SQL 注入攻击的风险。

> [!quote]- 英文原文
> If you configure a custom schema and/or table name, consider enabling schema validation by setting `spring.ai.vectorstore.mariadb.schema-validation=true`. This ensures the correctness of the names and reduces the risk of SQL injection attacks.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 MariaDB 向量存储。为此，你需要将以下依赖添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the MariaDB vector store. For this you need to add the following dependencies to your project:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>

<dependency>
    <groupId>org.mariadb.jdbc</groupId>
    <artifactId>mariadb-java-client</artifactId>
    <scope>runtime</scope>
</dependency>

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mariadb-store</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

然后，使用构建器模式创建 `MariaDBVectorStore` bean：

> [!quote]- 英文原文
> Then create the `MariaDBVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
    return MariaDBVectorStore.builder(jdbcTemplate, embeddingModel)
        .dimensions(1536)                      // Optional: defaults to 1536
        .distanceType(MariaDBDistanceType.COSINE) // Optional: defaults to COSINE
        .schemaName("mydb")                    // Optional: defaults to null
        .vectorTableName("custom_vectors")     // Optional: defaults to "vector_store"
        .contentFieldName("text")             // Optional: defaults to "content"
        .embeddingFieldName("embedding")      // Optional: defaults to "embedding"
        .idFieldName("doc_id")                // Optional: defaults to "id"
        .metadataFieldName("meta")           // Optional: defaults to "metadata"
        .initializeSchema(true)               // Optional: defaults to false
        .schemaValidation(true)              // Optional: defaults to false
        .removeExistingVectorStoreTable(false) // Optional: defaults to false
        .maxDocumentBatchSize(10000)         // Optional: defaults to 10000
        .build();
}

// This can be any EmbeddingModel implementation
@Bean
public EmbeddingModel embeddingModel() {
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

## Upsert 支持（Upsert support）

`MariaDBVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以将文档与在别处计算好的嵌入一起写入，而无需由存储来生成嵌入。再次写入相同的 id 会替换现有行的内容、元数据和嵌入，因此使用稳定 id 重新运行不会产生重复项。id 列是 `UUID`，所以 id 必须是 UUID。向量大小取自配置的 `dimensions`，或从现有嵌入列的 `VECTOR(n)` 类型中读取，因此不会调用嵌入模型。对带有向量索引的表的并发写入可能因 MariaDB 死锁错误而失败，即使 id 不同也是如此，因此遇到此类失败的写入应重试。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `MariaDBVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the content, the metadata and the embedding of the existing row, so a re-run with stable ids does not create duplicates. The id column is a `UUID`, so ids must be UUIDs. The vector size is taken from the configured `dimensions` or read from the `VECTOR(n)` type of the existing embedding column, so the embedding model is not called. Concurrent writes to a table with a vector index can fail with a MariaDB deadlock error, even for different ids, so retry a write that fails this way. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 元数据过滤（Metadata Filtering）

你可以在 MariaDB Vector store 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with MariaDB Vector store.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("The World")
        .topK(TOP_K)
        .similarityThreshold(SIMILARITY_THRESHOLD)
        .filterExpression("author in ['john', 'jill'] && article_type == 'blog'").build());
```

或者以编程方式使用 `Filter.Expression` DSL：

> [!quote]- 英文原文
> or programmatically using the `Filter.Expression` DSL:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();

vectorStore.similaritySearch(SearchRequest.builder()
    .query("The World")
    .topK(TOP_K)
    .similarityThreshold(SIMILARITY_THRESHOLD)
    .filterExpression(b.and(
        b.in("author", "john", "jill"),
        b.eq("article_type", "blog")).build()).build());
```

> [!note] 说明
> 这些过滤表达式会自动转换为等效的 MariaDB JSON 路径表达式。

> [!quote]- 英文原文
> These filter expressions are automatically converted into the equivalent MariaDB JSON path expressions.

## 相似度分数（Similarity Scores）

MariaDB Vector Store 会为相似度搜索返回的文档自动计算相似度分数。这些分数提供了一个归一化的度量，表示每篇文档与搜索查询的匹配程度。

> [!quote]- 英文原文
> The MariaDB Vector Store automatically calculates similarity scores for documents returned from similarity searches. These scores provide a normalized measure of how closely each document matches your search query.

### 分数计算（Score Calculation）

相似度分数使用公式 `score = 1.0 - distance` 计算，其中：

- 分数：介于 `0.0` 和 `1.0` 之间的值，其中 `1.0` 表示完全相似，`0.0` 表示没有相似度。

- 距离：使用所配置的距离类型（`COSINE` 或 `EUCLIDEAN`）计算出的原始距离值。

> [!quote]- 英文原文
> Similarity scores are calculated using the formula `score = 1.0 - distance`, where:
>
> - Score: A value between `0.0` and `1.0`, where `1.0` indicates perfect similarity and `0.0` indicates no similarity
>
> - Distance: The raw distance value calculated using the configured distance type (`COSINE` or `EUCLIDEAN`)

这意味着距离更小（更相似）的文档将获得更高的分数，使结果更易于直观地解读。

> [!quote]- 英文原文
> This means that documents with smaller distances (more similar) will have higher scores, making the results more intuitive to interpret.

### 访问分数（Accessing Scores）

你可以通过 `getScore()` 方法访问每篇文档的相似度分数：

> [!quote]- 英文原文
> You can access the similarity score for each document through the `getScore()` method:

```java
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("Spring AI")
        .topK(5)
        .build());

for (Document doc : results) {
    double score = doc.getScore();  // Value between 0.0 and 1.0
    System.out.println("Document: " + doc.getText());
    System.out.println("Similarity Score: " + score);
}
```

### 搜索结果排序（Search Results Ordering）

搜索结果会自动按相似度分数降序排列（分数最高者在前）。这确保最相关的文档出现在结果的顶部。

> [!quote]- 英文原文
> Search results are automatically ordered by similarity score in descending order (highest score first). This ensures that the most relevant documents appear at the top of your results.

### 距离元数据（Distance Metadata）

除了相似度分数之外，原始距离值仍然可以在文档元数据中获取：

> [!quote]- 英文原文
> In addition to the similarity score, the raw distance value is still available in the document metadata:

```java
for (Document doc : results) {
    double score = doc.getScore();
    float distance = (Float) doc.getMetadata().get("distance");

    System.out.println("Score: " + score + ", Distance: " + distance);
}
```

### 相似度阈值（Similarity Threshold）

在搜索请求中使用相似度阈值时，请将阈值指定为分数值（`0.0` 到 `1.0`），而不是距离：

> [!quote]- 英文原文
> When using similarity thresholds in your search requests, specify the threshold as a score value (`0.0` to `1.0`) rather than a distance:

```java
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("Spring AI")
        .topK(10)
        .similarityThreshold(0.8)  // Only return documents with score >= 0.8
        .build());
```

这使阈值保持一致且直观——值越高，搜索限制越严格，只返回高度相似的文档。

> [!quote]- 英文原文
> This makes threshold values consistent and intuitive - higher values mean more restrictive searches that only return highly similar documents.

## 访问原生客户端（Accessing the Native Client）

MariaDB Vector Store 实现通过 `getNativeClient()` 方法提供对底层原生 JDBC 客户端（`JdbcTemplate`）的访问：

> [!quote]- 英文原文
> The MariaDB Vector Store implementation provides access to the underlying native JDBC client (`JdbcTemplate`) through the `getNativeClient()` method:

```java
MariaDBVectorStore vectorStore = context.getBean(MariaDBVectorStore.class);
Optional<JdbcTemplate> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    JdbcTemplate jdbc = nativeClient.get();
    // Use the native client for MariaDB-specific operations
}
```

原生客户端让你能够使用 MariaDB 特有的功能与操作，这些功能可能未通过 `VectorStore` 接口公开。

> [!quote]- 英文原文
> The native client gives you access to MariaDB-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[MariaDB Vector Store](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/mariadb.html) · Spring AI 2.1.1 · 译于 2026-12-20
