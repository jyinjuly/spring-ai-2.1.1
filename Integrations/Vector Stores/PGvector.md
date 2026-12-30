---
title: PGvector 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/pgvector.html
source_title: PGvector
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# PGvector 向量存储（PGvector）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 PGvector `VectorStore`，以存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up the PGvector `VectorStore` to store document embeddings and perform similarity searches.

[PGvector](https://github.com/pgvector/pgvector) 是 PostgreSQL 的一个开源扩展，支持存储和搜索由机器学习生成的嵌入。它提供了多种能力，使用户能够识别精确和近似的最近邻。它被设计为可与其他 PostgreSQL 功能（包括索引和查询）无缝协作。

> [!quote]- 英文原文
> [PGvector](https://github.com/pgvector/pgvector) is an open-source extension for PostgreSQL that enables storing and searching over machine learning-generated embeddings. It provides different capabilities that let users identify both exact and approximate nearest neighbors. It is designed to work seamlessly with other PostgreSQL features, including indexing and querying.

## 前提条件（Prerequisites）

首先，你需要能够访问一个已启用 `vector`、`hstore` 和 `uuid-ossp` 扩展的 PostgreSQL 实例。

> [!quote]- 英文原文
> First you need access to PostgreSQL instance with enabled `vector`, `hstore` and `uuid-ossp` extensions.

> [!tip] 提示
> 你可以通过 [[Docker Compose Dev Services|Docker Compose]] 或 [[Testcontainers]] 将 PGvector 数据库作为 Spring Boot 开发服务运行。或者，[[PGvector#在本地运行 Postgres 与 PGVector 数据库（Run Postgres & PGVector DB locally）|在本地设置 Postgres/PGVector]] 附录展示了如何用 Docker 容器在本地设置数据库。

> [!quote]- 英文原文
> You can run a PGvector database as a Spring Boot dev service via [[Docker Compose Dev Services|Docker Compose]] or [[Testcontainers]]. In alternative, the [[PGvector#在本地运行 Postgres 与 PGVector 数据库（Run Postgres & PGVector DB locally）|setup local Postgres/PGVector]] appendix shows how to set up a DB locally with a Docker container.

在显式启用 schema 初始化功能的情况下启动时，`PgVectorStore` 会尝试安装所需的数据库扩展，并在不存在时创建所需的 `vector_store` 表及其索引。

> [!quote]- 英文原文
> On startup with the schema initialization feature explicitly enabled, the `PgVectorStore` will attempt to install the required database extensions and create the required `vector_store` table with an index if not existing.

你也可以选择手动执行，如下所示：

> [!quote]- 英文原文
> Optionally, you can do this manually like so:

```
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS hstore;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS vector_store (
	id uuid DEFAULT uuid_generate_v4() PRIMARY KEY,
	content text,
	metadata json,
	embedding vector(1536) // 1536 is the default embedding dimension
);

CREATE INDEX ON vector_store USING HNSW (embedding vector_cosine_ops);
```

> [!tip] 提示
> 如果你使用的是其他维度，请将 `1536` 替换为实际的嵌入维度。PGvector 的 HNSW 索引最多支持 2000 个维度。

> [!quote]- 英文原文
> replace the `1536` with the actual embedding dimension if you are using a different dimension. PGvector supports at most 2000 dimensions for HNSW indexes.

接下来，如果需要，还需要为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API 密钥，以生成由 `PgVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> Next, if required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `PgVectorStore`.

## 自动配置（Auto-Configuration）

然后，将 PgVectorStore 的 boot starter 依赖添加到项目中：

> [!quote]- 英文原文
> Then add the PgVectorStore boot starter dependency to your project:

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-starter-vector-store-pgvector</artifactId>
</dependency>
```

或者将其添加到你的 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-pgvector'
}
```

该向量存储实现可以为你初始化所需的 schema，但你必须显式启用：在相应的构造函数中指定 `initializeSchema` 布尔值，或者在 `application.properties` 文件中设置 `…​initialize-schema=true`。

> [!quote]- 英文原文
> The vector store implementation can initialize the required schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor or by setting `…​initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> schema 初始化需要显式启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

该向量存储还需要一个 `EmbeddingModel` 实例来计算文档的嵌入。你可以从可用的 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel 实现]] 中选择一个。

> [!quote]- 英文原文
> The Vector Store also requires an `EmbeddingModel` instance to calculate embeddings for the documents. You can pick one of the available [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel Implementations]].

例如，要使用 [[OpenAI Embeddings|OpenAI EmbeddingModel]]，请将以下依赖添加到项目中：

> [!quote]- 英文原文
> For example, to use the [[OpenAI Embeddings|OpenAI EmbeddingModel]], add the following dependency to your project:

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

或者将其添加到你的 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或快照仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

要连接并配置 `PgVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.yml` 提供简单配置。

> [!quote]- 英文原文
> To connect to and configure the `PgVectorStore`, you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`.

```
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/postgres
    username: postgres
    password: postgres
  ai:
	vectorstore:
	  pgvector:
		index-type: HNSW
		distance-type: COSINE_DISTANCE
		dimensions: 1536
		max-document-batch-size: 10000 # Optional: Maximum number of documents per batch
```

> [!tip] 提示
> 如果你通过 [Docker Compose](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.docker-compose) 或 [Testcontainers](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.testcontainers) 将 PGvector 作为 Spring Boot 开发服务运行，则无需配置 URL、用户名和密码，因为它们由 Spring Boot 自动配置。

> [!quote]- 英文原文
> If you run PGvector as a Spring Boot dev service via [Docker Compose](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.docker-compose) or [Testcontainers](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.testcontainers), you don’t need to configure URL, username and password since they are autoconfigured by Spring Boot.

> [!tip] 提示
> 查看[[PGvector#配置属性（Configuration properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Check the list of [[PGvector#配置属性（Configuration properties）|configuration parameters]] to learn about the default values and configuration options.

现在你可以在应用中自动注入 `VectorStore` 并使用它：

> [!quote]- 英文原文
> Now you can auto-wire the `VectorStore` in your application and use it

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to PGVector
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 PGVector 向量存储。

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the PGVector vector store.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.pgvector.index-type` | 最近邻搜索索引类型。可选项包括 `NONE`——精确最近邻搜索，`IVFFlat`——索引将向量划分为多个列表，然后搜索这些列表中最接近查询向量的子集；其构建速度比 HNSW 更快、内存占用更少，但查询性能较低（在速度与召回之间的权衡）。`HNSW`——构建多层图；其构建速度比 IVFFlat 更慢、内存占用更多，但查询性能更好（在速度与召回之间的权衡）。它没有类似 IVFFlat 的训练步骤，因此即使表中没有任何数据也可以创建索引。 | HNSW |
| `spring.ai.vectorstore.pgvector.distance-type` | 搜索距离类型。默认值为 `COSINE_DISTANCE`。但如果向量已归一化为长度 1，可以使用 `EUCLIDEAN_DISTANCE` 或 `NEGATIVE_INNER_PRODUCT` 以获得最佳性能。 | COSINE_DISTANCE |
| `spring.ai.vectorstore.pgvector.dimensions` | 嵌入维度。如果未显式指定，PgVectorStore 将从提供的 `EmbeddingModel` 中获取维度。维度会在创建表时设置到嵌入列上。如果更改维度，你还需要重新创建 vector_store 表。 | - |
| `spring.ai.vectorstore.pgvector.remove-existing-vector-store-table` | 启动时删除现有的 `vector_store` 表。 | false |
| `spring.ai.vectorstore.pgvector.initialize-schema` | 是否初始化所需的 schema | false |
| `spring.ai.vectorstore.pgvector.schema-name` | 向量存储的 schema 名称 | `public` |
| `spring.ai.vectorstore.pgvector.table-name` | 向量存储的表名 | `vector_store` |
| `spring.ai.vectorstore.pgvector.schema-validation` | 启用 schema 名称和表名校验，以确保它们是合法且已存在的对象。 | false |
| `spring.ai.vectorstore.pgvector.max-document-batch-size` | 单个批次中可处理的最大文档数。 | 10000 |
| `spring.ai.vectorstore.pgvector.content-field-name` | 存储文档文本的列名。 | `content` |
| `spring.ai.vectorstore.pgvector.metadata-field-name` | 存储文档元数据的列名。 | `metadata` |
| `spring.ai.vectorstore.pgvector.embedding-field-name` | 存储嵌入向量的列名。 | `embedding` |

> [!quote]- 英文原文
> | Property | Description | Default value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.pgvector.index-type` | Nearest neighbor search index type. Options are `NONE` - exact nearest neighbor search, `IVFFlat` - index divides vectors into lists, and then searches a subset of those lists that are closest to the query vector. It has faster build times and uses less memory than HNSW, but has lower query performance (in terms of speed-recall tradeoff). `HNSW` - creates a multilayer graph. It has slower build times and uses more memory than IVFFlat, but has better query performance (in terms of speed-recall tradeoff). There’s no training step like IVFFlat, so the index can be created without any data in the table. | HNSW |
> | `spring.ai.vectorstore.pgvector.distance-type` | Search distance type. Defaults to `COSINE_DISTANCE`. But if vectors are normalized to length 1, you can use `EUCLIDEAN_DISTANCE` or `NEGATIVE_INNER_PRODUCT` for best performance. | COSINE_DISTANCE |
> | `spring.ai.vectorstore.pgvector.dimensions` | Embeddings dimension. If not specified explicitly the PgVectorStore will retrieve the dimensions form the provided `EmbeddingModel`. Dimensions are set to the embedding column the on table creation. If you change the dimensions your would have to re-create the vector_store table as well. | - |
> | `spring.ai.vectorstore.pgvector.remove-existing-vector-store-table` | Deletes the existing `vector_store` table on start up. | false |
> | `spring.ai.vectorstore.pgvector.initialize-schema` | Whether to initialize the required schema | false |
> | `spring.ai.vectorstore.pgvector.schema-name` | Vector store schema name | `public` |
> | `spring.ai.vectorstore.pgvector.table-name` | Vector store table name | `vector_store` |
> | `spring.ai.vectorstore.pgvector.schema-validation` | Enables schema and table name validation to ensure they are valid and existing objects. | false |
> | `spring.ai.vectorstore.pgvector.max-document-batch-size` | Maximum number of documents to process in a single batch. | 10000 |
> | `spring.ai.vectorstore.pgvector.content-field-name` | Name of the column that stores the document text. | `content` |
> | `spring.ai.vectorstore.pgvector.metadata-field-name` | Name of the column that stores the document metadata. | `metadata` |
> | `spring.ai.vectorstore.pgvector.embedding-field-name` | Name of the column that stores the embedding vector. | `embedding` |

> [!tip] 提示
> 如果你配置了自定义 schema 和/或表名，建议通过设置 `spring.ai.vectorstore.pgvector.schema-validation=true` 来启用 schema 校验。这可以确保名称的正确性，并降低 SQL 注入攻击的风险。

> [!quote]- 英文原文
> If you configure a custom schema and/or table name, consider enabling schema validation by setting `spring.ai.vectorstore.pgvector.schema-validation=true`. This ensures the correctness of the names and reduces the risk of SQL injection attacks.

> [!tip] 提示
> 要使用列名不同的现有表，请设置 `content-field-name`、`metadata-field-name` 和 `embedding-field-name`。`id` 列名无法更改。列名不会被加引号，因此 PostgreSQL 将它们视为小写，并且不支持使用带引号的混合大小写名称创建的列。

> [!quote]- 英文原文
> To use an existing table whose columns have different names, set `content-field-name`, `metadata-field-name` and `embedding-field-name`. The `id` column name cannot be changed. Column names are not quoted, so PostgreSQL treats them as lowercase, and columns created with quoted mixed-case names are not supported.

## 元数据过滤（Metadata filtering）

你可以在 PgVector 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with the PgVector store.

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
        b.in("author","john", "jill"),
        b.eq("article_type", "blog")).build()).build());
```

> [!note] 说明
> 这些过滤表达式会被转换为 PostgreSQL JSON 路径表达式，以实现高效的元数据过滤。

> [!quote]- 英文原文
> These filter expressions are converted into PostgreSQL JSON path expressions for efficient metadata filtering.

## Upsert 支持（Upsert support）

`PgVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以将文档与在别处计算好的嵌入一起写入，而无需由存储来生成嵌入。再次写入相同的 id 会替换现有行，因此使用稳定 id 重新运行不会产生重复项。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `PgVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the existing row, so a re-run with stable ids does not create duplicates. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 `PgVectorStore`。为此，你需要将 PostgreSQL 连接和 `JdbcTemplate` 自动配置依赖添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the `PgVectorStore`. For this you need to add the PostgreSQL connection and `JdbcTemplate` auto-configuration dependencies to your project:

```xml
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>

<dependency>
	<groupId>org.postgresql</groupId>
	<artifactId>postgresql</artifactId>
	<scope>runtime</scope>
</dependency>

<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-pgvector-store</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

要在应用中配置 PgVector，可以使用以下设置：

> [!quote]- 英文原文
> To configure PgVector in your application, you can use the following setup:

```java
@Bean
public VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
    return PgVectorStore.builder(jdbcTemplate, embeddingModel)
        .dimensions(1536)                    // Optional: defaults to model dimensions or 1536
        .distanceType(COSINE_DISTANCE)       // Optional: defaults to COSINE_DISTANCE
        .indexType(HNSW)                     // Optional: defaults to HNSW
        .initializeSchema(true)              // Optional: defaults to false
        .schemaName("public")                // Optional: defaults to "public"
        .vectorTableName("vector_store")     // Optional: defaults to "vector_store"
        .maxDocumentBatchSize(10000)         // Optional: defaults to 10000
        .contentFieldName("content")       // Optional: defaults to "content"
        .metadataFieldName("metadata")     // Optional: defaults to "metadata"
        .embeddingFieldName("embedding")   // Optional: defaults to "embedding"
        .build();
}
```

## 在本地运行 Postgres 与 PGVector 数据库（Run Postgres & PGVector DB locally）

```
docker run -it --rm --name postgres -p 5432:5432 -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres pgvector/pgvector
```

你可以像这样连接到该服务器：

> [!quote]- 英文原文
> You can connect to this server like this:

```
psql -U postgres -h localhost -p 5432
```

## 访问原生客户端（Accessing the Native Client）

PGVector Store 实现通过 `getNativeClient()` 方法提供对底层原生 JDBC 客户端（`JdbcTemplate`）的访问：

> [!quote]- 英文原文
> The PGVector Store implementation provides access to the underlying native JDBC client (`JdbcTemplate`) through the `getNativeClient()` method:

```java
PgVectorStore vectorStore = context.getBean(PgVectorStore.class);
Optional<JdbcTemplate> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    JdbcTemplate jdbc = nativeClient.get();
    // Use the native client for PostgreSQL-specific operations
}
```

原生客户端让你可以访问 `VectorStore` 接口可能未暴露的 PostgreSQL 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to PostgreSQL-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[PGvector](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/pgvector.html) · Spring AI 2.1.1 · 译于 2026-12-20
