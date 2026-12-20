---
title: Typesense 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/typesense.html
source_title: Typesense
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Typesense 向量存储（Typesense）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `TypesenseVectorStore`，以存储文档嵌入并执行相似性搜索。

> [!quote]- 英文原文
> This section walks you through setting up `TypesenseVectorStore` to store document embeddings and perform similarity searches.

[Typesense](https://typesense.org) 是一个开源、容许拼写错误（typo tolerant）的搜索引擎，专为即时、50 毫秒以内的搜索而优化，同时提供直观的开发者体验。它具备向量搜索能力，让你可以存储和查询高维向量，并与常规搜索数据并存。

> [!quote]- 英文原文
> [Typesense](https://typesense.org) is an open source typo tolerant search engine that is optimized for instant sub-50ms searches while providing an intuitive developer experience. It provides vector search capabilities that allow you to store and query high-dimensional vectors alongside your regular search data.

## 前提条件（Prerequisites）

- 一个正在运行的 Typesense 实例。以下选项可供使用：

  - [Typesense Cloud](https://typesense.org/docs/guide/install-typesense.html)（推荐）

  - [Docker](https://hub.docker.com/r/typesense/typesense/) 镜像 *typesense/typesense:latest*

- 如果需要，还需提供 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 的 API 密钥，用于生成由 `TypesenseVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> - A running Typesense instance. The following options are available:
>
>   - [Typesense Cloud](https://typesense.org/docs/guide/install-typesense.html) (recommended)
>
>   - [Docker](https://hub.docker.com/r/typesense/typesense/) image *typesense/typesense:latest*
>
> - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `TypesenseVectorStore`.

## 自动配置（Auto-configuration）

Spring AI 为 Typesense 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Typesense Vector Store. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-typesense</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-typesense'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

请查看向量存储的[[Typesense#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Typesense#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或 Snapshot 仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

该向量存储实现可以为你初始化所需的 schema，但你必须通过在 `application.properties` 文件中设置 `…​initialize-schema=true` 来显式启用。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you but you must opt-in by setting `…​initialize-schema=true` in the `application.properties` file.

此外，你还需要一个已配置好的 `EmbeddingModel` bean。更多信息请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在，你可以在应用中自动注入 `TypesenseVectorStore` 作为向量存储：

> [!quote]- 英文原文
> Now you can auto-wire the `TypesenseVectorStore` as a vector store in your application:

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Typesense
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接 Typesense 并使用 `TypesenseVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.yml` 提供简单的配置：

> [!quote]- 英文原文
> To connect to Typesense and use the `TypesenseVectorStore` you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`:

```yaml
spring:
  ai:
    vectorstore:
      typesense:
        initialize-schema: true
        collection-name: vector_store
        embedding-dimension: 1536
        client:
          protocol: http
          host: localhost
          port: 8108
          api-key: xyz
```

以 `spring.ai.vectorstore.typesense.*` 开头的属性用于配置 `TypesenseVectorStore`：

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.typesense.*` are used to configure the `TypesenseVectorStore`:

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.typesense.initialize-schema` | 是否初始化所需的 schema | `false` |
| `spring.ai.vectorstore.typesense.collection-name` | 用于存储向量的集合名称 | `vector_store` |
| `spring.ai.vectorstore.typesense.embedding-dimension` | 向量中的维度数。未设置时，从集合 schema 读取；对于新集合，则从嵌入模型读取。如果嵌入模型无法报告其大小，新集合将使用大小 `1536`。 | - |
| `spring.ai.vectorstore.typesense.client.protocol` | HTTP 协议 | `http` |
| `spring.ai.vectorstore.typesense.client.host` | 主机名 | `localhost` |
| `spring.ai.vectorstore.typesense.client.port` | 端口 | `8108` |
| `spring.ai.vectorstore.typesense.client.api-key` | API 密钥 | `xyz` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.typesense.initialize-schema` | Whether to initialize the required schema | `false` |
> | `spring.ai.vectorstore.typesense.collection-name` | The name of the collection to store vectors | `vector_store` |
> | `spring.ai.vectorstore.typesense.embedding-dimension` | The number of dimensions in the vector. When not set, it is read from the collection schema or, for a new collection, from the embedding model. If the embedding model cannot report its size, a new collection gets size `1536`. | - |
> | `spring.ai.vectorstore.typesense.client.protocol` | HTTP Protocol | `http` |
> | `spring.ai.vectorstore.typesense.client.host` | Hostname | `localhost` |
> | `spring.ai.vectorstore.typesense.client.port` | Port | `8108` |
> | `spring.ai.vectorstore.typesense.client.api-key` | API Key | `xyz` |

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 Typesense 向量存储。为此，你需要将 `spring-ai-typesense-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration you can manually configure the Typesense vector store. For this you need to add the `spring-ai-typesense-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-typesense-store</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-typesense-store'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

创建一个 Typesense `Client` bean：

> [!quote]- 英文原文
> Create a Typesense `Client` bean:

```java
@Bean
public Client typesenseClient() {
    List<Node> nodes = new ArrayList<>();
    nodes.add(new Node("http", "localhost", "8108"));
    Configuration configuration = new Configuration(nodes, Duration.ofSeconds(5), "xyz");
    return new Client(configuration);
}
```

然后使用构建器模式创建 `TypesenseVectorStore` bean：

> [!quote]- 英文原文
> Then create the `TypesenseVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(Client client, EmbeddingModel embeddingModel) {
    return TypesenseVectorStore.builder(client, embeddingModel)
        .collectionName("custom_vectors")     // Optional: defaults to "vector_store"
        .embeddingDimension(1536)            // Optional: defaults to the schema or model size
        .initializeSchema(true)              // Optional: defaults to false
        .batchingStrategy(new TokenCountBatchingStrategy()) // Optional: defaults to TokenCountBatchingStrategy
        .build();
}

// This can be any EmbeddingModel implementation
@Bean
public EmbeddingModel embeddingModel() {
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

## Upsert 支持（Upsert support）

`TypesenseVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以将文档连同你在别处计算好的嵌入一起写入，而不必让存储为你生成嵌入。再次写入相同的 id 会替换整个文档，也就是说内容、元数据和嵌入都会被替换，而你未提供的元数据键会被移除。向量大小取自配置的 `embeddingDimension`，或从集合 schema 中嵌入字段的 `num_dim` 读取，因此不会调用嵌入模型。Typesense 一次写入批处理中的一个文档，因此被它拒绝的文档不会阻止其他文档写入。当存储知道向量大小时，它会在写入任何内容之前检查整个批次；否则，被拒绝的文档会在其他文档写入后导致 upsert 失败。对于无法序列化为 JSON 的文档（例如带有 `java.time.Instant` 元数据值的文档），Typesense 客户端会将其略过，随后 upsert 会在其他文档写入后失败。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `TypesenseVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the whole document, so the content, the metadata and the embedding are replaced and metadata keys you leave out are removed. The vector size is taken from the configured `embeddingDimension` or read from the `num_dim` of the embedding field in the collection schema, so the embedding model is not called. Typesense writes a batch one document at a time, so a document it rejects does not stop the others from being written. When the store knows the vector size it checks the whole batch before writing anything; otherwise a rejected document fails the upsert after the others are written. The Typesense client leaves out a document it cannot serialize to JSON, for example one with a `java.time.Instant` metadata value, and the upsert then fails after the others are written. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 元数据过滤（Metadata Filtering）

你也可以在 Typesense 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic portable [[Metadata Filters|metadata filters]] with Typesense store as well.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example you can use either the text expression language:

```java
vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("The World")
        .topK(TOP_K)
        .similarityThreshold(SIMILARITY_THRESHOLD)
        .filterExpression("country in ['UK', 'NL'] && year >= 2020").build());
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
        b.in("country", "UK", "NL"),
        b.gte("year", 2020)).build()).build());
```

> [!note] 说明
> 这些（可移植的）过滤表达式会自动转换为 [Typesense 搜索过滤器](https://typesense.org/docs/27.1/api/search.html#filter-parameters)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into [Typesense Search Filters](https://typesense.org/docs/27.1/api/search.html#filter-parameters).

例如，这个可移植的过滤表达式：

> [!quote]- 英文原文
> For example this portable filter expression:

```sql
country in ['UK', 'NL'] && year >= 2020
```

会被转换为 Typesense 专有的过滤格式：

> [!quote]- 英文原文
> is converted into the proprietary Typesense filter format:

```text
metadata.country: ["UK","NL"] && metadata.year: >= 2020
```

> [!note] 说明
> 如果你检索到的文档顺序不符合预期，或者搜索结果与预期不符，请检查你正在使用的嵌入模型。
>
> 嵌入模型会对搜索结果产生重大影响（例如，如果你的数据是西班牙语，请务必使用西班牙语或多语言嵌入模型）。

> [!quote]- 英文原文
> If you are not retrieving the documents in the expected order or the search results are not as expected, check the embedding model you are using.
>
> Embedding models can have a significant impact on the search results (i.e. make sure if your data is in Spanish to use a Spanish or multilingual embedding model).

## 访问原生客户端（Accessing the Native Client）

Typesense 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Typesense 客户端（`Client`）的访问：

> [!quote]- 英文原文
> The Typesense Vector Store implementation provides access to the underlying native Typesense client (`Client`) through the `getNativeClient()` method:

```java
TypesenseVectorStore vectorStore = context.getBean(TypesenseVectorStore.class);
Optional<Client> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    Client client = nativeClient.get();
    // Use the native client for Typesense-specific operations
}
```

原生客户端让你可以访问 `VectorStore` 接口可能未暴露的 Typesense 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to Typesense-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Typesense](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/typesense.html) · Spring AI 2.1.1 · 译于 2026-12-20
