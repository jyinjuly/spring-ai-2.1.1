---
title: Qdrant
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/qdrant.html
source_title: Qdrant
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Qdrant（Qdrant）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 Qdrant 的 `VectorStore`，用来存储文档嵌入并执行相似性搜索。

> [!quote]- 英文原文
> This section walks you through setting up the Qdrant `VectorStore` to store document embeddings and perform similarity searches.

[Qdrant](https://www.qdrant.tech/) 是一个开源、高性能的向量搜索引擎/数据库。它使用 HNSW（Hierarchical Navigable Small World，分层可导航小世界）算法来高效执行 k-NN 搜索操作，并为基于元数据的查询提供高级过滤能力。

> [!quote]- 英文原文
> [Qdrant](https://www.qdrant.tech/) is an open-source, high-performance vector search engine/database. It uses HNSW (Hierarchical Navigable Small World) algorithm for efficient k-NN search operations and provides advanced filtering capabilities for metadata-based queries.

## 前提条件（Prerequisites）

- Qdrant 实例：按照 Qdrant 文档中的[安装说明](https://qdrant.tech/documentation/guides/installation/)设置一个 Qdrant 实例。

- 如有需要，为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API 密钥，用来生成由 `QdrantVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> - Qdrant Instance: Set up a Qdrant instance by following the [installation instructions](https://qdrant.tech/documentation/guides/installation/) in the Qdrant documentation.
>
> - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `QdrantVectorStore`.

> [!note] 说明
> 建议提前[创建](https://qdrant.tech/documentation/concepts/collections/#create-a-collection) Qdrant 集合，并设置合适的维度和配置。
> 如果集合不存在且 `initialize-schema` 为 `true`，则 `QdrantVectorStore` 会使用 `Cosine` 相似度和已配置的 `dimensions` 创建一个集合；如果未设置 `dimensions`，则使用所配置 `EmbeddingModel` 的维度。
> 当 `initialize-schema` 保持为 `false` 时，存储不会创建该集合。

> [!quote]- 英文原文
> It is recommended that the Qdrant collection is [created](https://qdrant.tech/documentation/concepts/collections/#create-a-collection) in advance with the appropriate dimensions and configurations.
> If the collection does not exist and `initialize-schema` is `true`, the `QdrantVectorStore` creates one using the `Cosine` similarity and the configured `dimensions`, or the dimension of the configured `EmbeddingModel` if none is set.
> With `initialize-schema` left at `false`, the store does not create the collection.

## 自动配置（Auto-configuration）

Spring AI 为 Qdrant 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Qdrant Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-qdrant</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-qdrant'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

请查看向量存储的[[Qdrant#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Qdrant#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将 Maven Central 和/或快照仓库添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

向量存储实现可以为你初始化所需的 schema，但你必须显式启用：在 builder 中指定 `initializeSchema` 布尔值，或在 `application.properties` 文件中设置 `…​initialize-schema=true`。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the builder or by setting `…​initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> Schema 初始化是选择启用的。
> `initialize-schema` 属性和 `initializeSchema` builder 选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in.
> The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

此外，你还需要一个已配置的 `EmbeddingModel` bean。有关更多信息，请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在，你可以在应用中自动装配 `QdrantVectorStore`，将其作为向量存储使用。

> [!quote]- 英文原文
> Now you can auto-wire the `QdrantVectorStore` as a vector store in your application.

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Qdrant
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接 Qdrant 并使用 `QdrantVectorStore`，你需要提供实例的访问详情。简单配置可以通过 Spring Boot 的 `application.yml` 提供：

> [!quote]- 英文原文
> To connect to Qdrant and use the `QdrantVectorStore`, you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`:

```yaml
spring:
  ai:
    vectorstore:
      qdrant:
        host: <qdrant host>
        port: <qdrant grpc port>
        api-key: <qdrant api key>
        collection-name: <collection name>
        content-field-name: <content field name>
        use-tls: false
        initialize-schema: true
```

以 `spring.ai.vectorstore.qdrant.*` 开头的属性用于配置 `QdrantVectorStore`：

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.qdrant.*` are used to configure the `QdrantVectorStore`:

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.qdrant.host` | Qdrant 服务器的主机 | `localhost` |
| `spring.ai.vectorstore.qdrant.port` | Qdrant 服务器的 gRPC 端口 | `6334` |
| `spring.ai.vectorstore.qdrant.api-key` | 用于身份验证的 API 密钥 | - |
| `spring.ai.vectorstore.qdrant.collection-name` | 要使用的集合名称 | `vector_store` |
| `spring.ai.vectorstore.qdrant.content-field-name` | 在 Qdrant payload 中存储文档内容的字段名称。与使用不同字段名称（例如 "page_content"、"text"、"content"）的现有集合集成时很有用。 | `doc_content` |
| `spring.ai.vectorstore.qdrant.use-tls` | 是否使用 TLS(HTTPS) | `false` |
| `spring.ai.vectorstore.qdrant.initialize-schema` | 是否初始化 schema | `false` |
| `spring.ai.vectorstore.qdrant.dimensions` | 集合的向量大小。用于确定由 `initialize-schema` 创建的集合的大小，也是 `upsert` 检查向量时所对照的大小。如果未设置，则从现有集合中读取，或取自 `EmbeddingModel`。 | - |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.qdrant.host` | The host of the Qdrant server | `localhost` |
> | `spring.ai.vectorstore.qdrant.port` | The gRPC port of the Qdrant server | `6334` |
> | `spring.ai.vectorstore.qdrant.api-key` | The API key to use for authentication | - |
> | `spring.ai.vectorstore.qdrant.collection-name` | The name of the collection to use | `vector_store` |
> | `spring.ai.vectorstore.qdrant.content-field-name` | The name of the field storing document content in Qdrant payloads. Useful when integrating with existing collections that use different field names (e.g., "page_content", "text", "content"). | `doc_content` |
> | `spring.ai.vectorstore.qdrant.use-tls` | Whether to use TLS(HTTPS) | `false` |
> | `spring.ai.vectorstore.qdrant.initialize-schema` | Whether to initialize the schema | `false` |
> | `spring.ai.vectorstore.qdrant.dimensions` | The vector size of the collection. Sizes a collection created by `initialize-schema` and is the size `upsert` checks vectors against. If not set, it is read from the existing collection, or taken from the `EmbeddingModel`. | - |

## 更新插入支持（Upsert support）

`QdrantVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以将文档连同你在别处计算好的嵌入一起写入，而不必让存储来计算嵌入。再次写入相同的 id 会替换现有行，因此使用稳定 id 重新运行不会产生重复项。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `QdrantVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the existing row, so a re-run with stable ids does not create duplicates. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置之外，你也可以手动配置 Qdrant 向量存储。为此，你需要将 `spring-ai-qdrant-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the Qdrant vector store. For this you need to add the `spring-ai-qdrant-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-qdrant-store</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-qdrant-store'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

创建一个 Qdrant 客户端 bean：

> [!quote]- 英文原文
> Create a Qdrant client bean:

```java
@Bean
public QdrantClient qdrantClient() {
    QdrantGrpcClient.Builder grpcClientBuilder =
        QdrantGrpcClient.newBuilder(
            "<QDRANT_HOSTNAME>",
            <QDRANT_GRPC_PORT>,
            <IS_TLS>);
    grpcClientBuilder.withApiKey("<QDRANT_API_KEY>");

    return new QdrantClient(grpcClientBuilder.build());
}
```

然后使用 builder 模式创建 `QdrantVectorStore` bean：

> [!quote]- 英文原文
> Then create the `QdrantVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(QdrantClient qdrantClient, EmbeddingModel embeddingModel) {
    return QdrantVectorStore.builder(qdrantClient, embeddingModel)
        .collectionName("custom-collection")     // Optional: defaults to "vector_store"
        .contentFieldName("page_content")        // Optional: defaults to "doc_content"
        .initializeSchema(true)                  // Optional: defaults to false
        .batchingStrategy(new TokenCountBatchingStrategy()) // Optional: defaults to TokenCountBatchingStrategy
        .build();
}

// This can be any EmbeddingModel implementation
@Bean
public EmbeddingModel embeddingModel() {
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

## 使用现有集合（Working with Existing Collections）

将 Spring AI 与已有的 Qdrant 集合集成时，你可能需要配置内容字段名称，以匹配正在使用的 schema。

> [!quote]- 英文原文
> When integrating Spring AI with pre-existing Qdrant collections, you may need to configure the content field name to match the schema already in use.

默认情况下，`QdrantVectorStore` 将文档内容存储在名为 `doc_content` 的字段中。不过，现有集合可能使用不同的命名约定，例如 `page_content`、`text`、`content` 或其他自定义名称。

> [!quote]- 英文原文
> By default, `QdrantVectorStore` stores document content in a field named `doc_content`. However, existing collections might use different naming conventions such as `page_content`, `text`, `content`, or other custom names.

### 使用自定义内容字段名称（Using Custom Content Field Names）

你可以配置内容字段名称，以匹配现有集合的 schema：

> [!quote]- 英文原文
> You can configure the content field name to match your existing collection schema:

**通过属性配置：**

> [!quote]- 英文原文
> **Via Properties:**

```yaml
spring:
  ai:
    vectorstore:
      qdrant:
        collection-name: my_existing_collection
        content-field-name: page_content  # Match existing schema
```

**以编程方式：**

> [!quote]- 英文原文
> **Programmatically:**

```java
@Bean
public VectorStore vectorStore(QdrantClient qdrantClient, EmbeddingModel embeddingModel) {
    return QdrantVectorStore.builder(qdrantClient, embeddingModel)
        .collectionName("my_existing_collection")
        .contentFieldName("text")  // Use existing field name
        .initializeSchema(false)   // Don't recreate existing schema
        .build();
}
```

## 元数据过滤（Metadata Filtering）

你同样可以在 Qdrant 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with Qdrant store as well.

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
> 这些（可移植的）过滤表达式会自动转换为 Qdrant 专有的[过滤表达式](https://qdrant.tech/documentation/concepts/filtering/)。

> [!quote]- 英文原文
> These (portable) filter expressions get automatically converted into the proprietary Qdrant [filter expressions](https://qdrant.tech/documentation/concepts/filtering/).

## 访问原生客户端（Accessing the Native Client）

Qdrant 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Qdrant 客户端（`QdrantClient`）的访问：

> [!quote]- 英文原文
> The Qdrant Vector Store implementation provides access to the underlying native Qdrant client (`QdrantClient`) through the `getNativeClient()` method:

```java
QdrantVectorStore vectorStore = context.getBean(QdrantVectorStore.class);
Optional<QdrantClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    QdrantClient client = nativeClient.get();
    // Use the native client for Qdrant-specific operations
}
```

该原生客户端让你可以访问 `VectorStore` 接口可能未暴露的 Qdrant 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to Qdrant-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Qdrant](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/qdrant.html) · Spring AI 2.1.1 · 译于 2026-12-20
