---
title: Oracle Database 23ai - AI 向量搜索
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/oracle.html
source_title: Oracle Database 23ai - AI Vector Search
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Oracle Database 23ai - AI 向量搜索（Oracle Database 23ai - AI Vector Search）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Oracle Database 23ai（23.4+）的 [AI 向量搜索](https://docs.oracle.com/en/database/oracle/oracle-database/23/vecse/overview-ai-vector-search.html) 功能以 Spring AI `VectorStore` 的形式提供，可帮助你存储文档嵌入并执行相似度搜索。当然，其他所有功能也同样可用。

> [!quote]- 英文原文
> The [AI Vector Search](https://docs.oracle.com/en/database/oracle/oracle-database/23/vecse/overview-ai-vector-search.html) capabilities of the Oracle Database 23ai (23.4+) are available as a Spring AI `VectorStore` to help you to store document embeddings and perform similarity searches. Of course, all other features are also available.

> [!tip] 提示
> [[Oracle Database#在本地运行 Oracle Database 23ai（Run Oracle Database 23ai locally）|在本地运行 Oracle Database 23ai]] 附录展示了如何用轻量级 Docker 容器启动数据库。

> [!quote]- 英文原文
> The [[Oracle Database#在本地运行 Oracle Database 23ai（Run Oracle Database 23ai locally）|Run Oracle Database 23ai locally]] appendix shows how to start a database with a lightweight Docker container.

## 自动配置（Auto-Configuration）

首先，将 Oracle Vector Store 的 boot starter 依赖添加到项目中：

> [!quote]- 英文原文
> Start by adding the Oracle Vector Store boot starter dependency to your project:

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-starter-vector-store-oracle</artifactId>
</dependency>
```

或者将其添加到你的 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-oracle'
}
```

如果你需要该向量存储为你初始化 schema，则需要在相应的构造函数中将 `initializeSchema` 布尔参数设为 true，或者在 `application.properties` 文件中设置 `…​initialize-schema=true`。

> [!quote]- 英文原文
> If you need this vector store to initialize the schema for you then you’ll need to pass true for the `initializeSchema` boolean parameter in the appropriate constructor or by setting `…​initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> schema 初始化需要显式启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

该向量存储还需要一个 `EmbeddingModel` 实例来计算文档的嵌入。你可以从可用的 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel 实现]] 中选择一个。

> [!quote]- 英文原文
> The Vector Store, also requires an `EmbeddingModel` instance to calculate embeddings for the documents. You can pick one of the available [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel Implementations]].

例如，要使用 [[OpenAI Embeddings|OpenAI EmbeddingModel]]，请将以下依赖添加到项目中：

> [!quote]- 英文原文
> For example to use the [[OpenAI Embeddings|OpenAI EmbeddingModel]] add the following dependency to your project:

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

要连接并配置 `OracleVectorStore`，你需要提供数据库的访问详情。可以通过 Spring Boot 的 `application.yml` 提供简单配置：

> [!quote]- 英文原文
> To connect to and configure the `OracleVectorStore`, you need to provide access details for your database. A simple configuration can either be provided via Spring Boot’s `application.yml`

```
spring:
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/freepdb1
    username: mlops
    password: mlops
  ai:
	vectorstore:
	  oracle:
		index-type: IVF
		distance-type: COSINE
		dimensions: 1536
```

> [!tip] 提示
> 查看[[Oracle Database#配置属性（Configuration properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Check the list of [[Oracle Database#配置属性（Configuration properties）|configuration parameters]] to learn about the default values and configuration options.

现在你可以在应用中自动注入 `OracleVectorStore` 并使用它：

> [!quote]- 英文原文
> Now you can Auto-wire the `OracleVectorStore` in your application and use it:

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Oracle Vector Store
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 `OracleVectorStore`。

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the `OracleVectorStore`.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.oracle.index-type` | 最近邻搜索索引类型。可选项包括 `NONE`——精确最近邻搜索，`IVF`——倒排平坦文件索引，其构建速度比 HNSW 更快、内存占用更少，但查询性能较低（在速度与召回之间的权衡）。`HNSW`——构建多层图，其构建速度比 IVF 更慢、内存占用更多，但查询性能更好（在速度与召回之间的权衡）。 | IVF |
| `spring.ai.vectorstore.oracle.distance-type` | 搜索距离类型，可选 `COSINE`（默认）、`DOT`、`EUCLIDEAN`、`EUCLIDEAN_SQUARED` 和 `MANHATTAN`。<br>注意：如果向量已归一化，可以使用 `DOT` 或 `COSINE` 以获得最佳性能。 | COSINE |
| `spring.ai.vectorstore.oracle.forced-normalization` | 允许在插入前以及相似度搜索时启用向量归一化（若为 true）。<br>谨慎：将其设为 true 是使用[[Vector Store API#API 概览（API Overview）\|API 概览]]的前提条件。<br>注意：如果向量已归一化，可以使用 `DOT` 或 `COSINE` 以获得最佳性能。 | false |
| `spring.ai.vectorstore.oracle.dimensions` | 嵌入维度。默认值 `-1` 会创建一个没有固定大小的嵌入列（`VECTOR(*, FLOAT64)`），最多接受 65535 个维度。维度在创建表时设置到嵌入列上。如果更改维度，还必须重新创建表。 | -1 |
| `spring.ai.vectorstore.oracle.remove-existing-vector-store-table` | 启动时删除现有的表。 | false |
| `spring.ai.vectorstore.oracle.initialize-schema` | 是否初始化所需的 schema。 | false |
| `spring.ai.vectorstore.oracle.search-accuracy` | 表示存在索引时请求的准确度目标。默认禁用。需要提供 [1,100] 范围内的整数，以覆盖默认索引准确度（95）。使用较低的准确度会执行近似相似度搜索，在速度与准确度之间进行权衡。 | -1（`DEFAULT_SEARCH_ACCURACY`） |

> [!quote]- 英文原文
> | Property | Description | Default value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.oracle.index-type` | Nearest neighbor search index type. Options are `NONE` - exact nearest neighbor search, `IVF` - Inverted Flat File index. It has faster build times and uses less memory than HNSW, but has lower query performance (in terms of speed-recall tradeoff). `HNSW` - creates a multilayer graph. It has slower build times and uses more memory than IVF, but has better query performance (in terms of speed-recall tradeoff). | IVF |
> | `spring.ai.vectorstore.oracle.distance-type` | Search distance type among `COSINE` (default), `DOT`, `EUCLIDEAN`, `EUCLIDEAN_SQUARED`, and `MANHATTAN`.<br>NOTE: If vectors are normalized, you can use `DOT` or `COSINE` for best performance. | COSINE |
> | `spring.ai.vectorstore.oracle.forced-normalization` | Allows enabling vector normalization (if true) before insertion and for similarity search.<br>CAUTION: Setting this to true is a requirement to allow for [[Vector Store API#API 概览（API Overview）\|API Overview]].<br>NOTE: If vectors are normalized, you can use `DOT` or `COSINE` for best performance. | false |
> | `spring.ai.vectorstore.oracle.dimensions` | Embeddings dimension.<br>The default, `-1`, creates the embedding column without a fixed size (`VECTOR(*, FLOAT64)`), which accepts up to 65535 dimensions.<br>Dimensions are set to the embedding column on table creation.<br>If you change the dimensions, you have to re-create the table as well. | -1 |
> | `spring.ai.vectorstore.oracle.remove-existing-vector-store-table` | Drops the existing table on start up. | false |
> | `spring.ai.vectorstore.oracle.initialize-schema` | Whether to initialize the required schema. | false |
> | `spring.ai.vectorstore.oracle.search-accuracy` | Denote the requested accuracy target in the presence of index. Disabled by default. You need to provide an integer in the range [1,100] to override the default index accuracy (95). Using lower accuracy provides approximate similarity search trading off speed versus accuracy. | -1 (`DEFAULT_SEARCH_ACCURACY`) |

## 元数据过滤（Metadata filtering）

你可以在 `OracleVectorStore` 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with the `OracleVectorStore`.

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
> 这些过滤表达式会被转换为等价的 `OracleVectorStore` 过滤器。

> [!quote]- 英文原文
> These filter expressions are converted into the equivalent `OracleVectorStore` filters.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 `OracleVectorStore`。为此，你需要将 Oracle JDBC 驱动和 `JdbcTemplate` 自动配置依赖添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the `OracleVectorStore`. For this you need to add the Oracle JDBC driver and `JdbcTemplate` auto-configuration dependencies to your project:

```xml
<dependency>
	<groupId>org.springframework.boot</groupId>
	<artifactId>spring-boot-starter-jdbc</artifactId>
</dependency>

<dependency>
	<groupId>com.oracle.database.jdbc</groupId>
	<artifactId>ojdbc11</artifactId>
	<scope>runtime</scope>
</dependency>

<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-oracle-store</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

要在应用中配置 `OracleVectorStore`，可以使用以下设置：

> [!quote]- 英文原文
> To configure the `OracleVectorStore` in your application, you can use the following setup:

```java
@Bean
public VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel) {
    return OracleVectorStore.builder(jdbcTemplate, embeddingModel)
        .tableName("my_vectors")
        .indexType(OracleVectorStoreIndexType.IVF)
        .distanceType(OracleVectorStoreDistanceType.COSINE)
        .dimensions(1536)
        .searchAccuracy(95)
        .initializeSchema(true)
        .build();
}
```

## 在本地运行 Oracle Database 23ai（Run Oracle Database 23ai locally）

```
docker run --rm --name oracle23ai -p 1521:1521 -e APP_USER=mlops -e APP_USER_PASSWORD=mlops -e ORACLE_PASSWORD=mlops gvenzl/oracle-free:23-slim
```

然后你可以使用以下命令连接到数据库：

> [!quote]- 英文原文
> You can then connect to the database using:

```
sql mlops/mlops@localhost/freepdb1
```

## 访问原生客户端（Accessing the Native Client）

Oracle Vector Store 实现通过 `getNativeClient()` 方法提供对底层 `JdbcTemplate` 的访问：

> [!quote]- 英文原文
> The Oracle Vector Store implementation provides access to the underlying `JdbcTemplate` through the `getNativeClient()` method:

```java
OracleVectorStore vectorStore = context.getBean(OracleVectorStore.class);
Optional<JdbcTemplate> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    JdbcTemplate jdbcTemplate = nativeClient.get();
    // Use the native client for Oracle-specific operations
}
```

原生客户端让你可以访问 `VectorStore` 接口可能未暴露的 Oracle 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to Oracle-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Oracle Database 23ai - AI Vector Search](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/oracle.html) · Spring AI 2.1.1 · 译于 2026-12-20
