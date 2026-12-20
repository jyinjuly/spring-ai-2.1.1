---
title: Pinecone
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/pinecone.html
source_title: Pinecone
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Pinecone（Pinecone）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 Pinecone 的 `VectorStore`，用来存储文档嵌入并执行相似性搜索。

> [!quote]- 英文原文
> This section walks you through setting up the Pinecone `VectorStore` to store document embeddings and perform similarity searches.

[Pinecone](https://www.pinecone.io/) 是一个流行的云端向量数据库，可让你高效地存储和搜索向量。

> [!quote]- 英文原文
> [Pinecone](https://www.pinecone.io/) is a popular cloud-based vector database, which allows you to store and search vectors efficiently.

## 前提条件（Prerequisites）

1. Pinecone 账户：开始之前，先注册一个 [Pinecone 账户](https://app.pinecone.io/)。

2. Pinecone 项目：注册后，生成 API 密钥并创建一个索引。配置时需要这些详细信息。

3. `EmbeddingModel` 实例，用于计算文档嵌入。有多种可选方案：

   - 如有需要，为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API 密钥，用来生成由 `PineconeVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> 1. Pinecone Account: Before you start, sign up for a [Pinecone account](https://app.pinecone.io/).
>
> 2. Pinecone Project: Once registered, generate an API key and create and index. You’ll need these details for configuration.
>
> 3. `EmbeddingModel` instance to compute the document embeddings. Several options are available:
>
>    - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `PineconeVectorStore`.

要设置 `PineconeVectorStore`，请从你的 Pinecone 账户中收集以下详细信息：

> [!quote]- 英文原文
> To set up `PineconeVectorStore`, gather the following details from your Pinecone account:

- Pinecone API 密钥

- Pinecone 索引名称

- Pinecone 命名空间

> [!quote]- 英文原文
> - Pinecone API Key
>
> - Pinecone Index Name
>
> - Pinecone Namespace

> [!note] 说明
> 此信息可在 Pinecone UI 门户中获取。当前所有 Pinecone 套餐（包括免费的 Starter 套餐）都支持命名空间；每个 serverless 索引可拥有的命名空间数量上限取决于你的套餐。

> [!quote]- 英文原文
> This information is available to you in the Pinecone UI portal. Namespaces are supported on all current Pinecone plans, including the free Starter plan; the maximum number of namespaces per serverless index depends on your plan.

## 自动配置（Auto-configuration）

Spring AI 为 Pinecone 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Pinecone Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-pinecone</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-pinecone'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将 Maven Central 和/或快照仓库添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

此外，你还需要一个已配置的 `EmbeddingModel` bean。有关更多信息，请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

下面是一个所需 bean 的示例：

> [!quote]- 英文原文
> Here is an example of the needed bean:

```java
@Bean
public EmbeddingModel embeddingModel() {
    // Can be any other EmbeddingModel implementation.
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

要连接到 Pinecone，你需要提供实例的访问详情。简单配置可以通过 Spring Boot 的 *application.properties* 提供，

> [!quote]- 英文原文
> To connect to Pinecone you need to provide access details for your instance. A simple configuration can either be provided via Spring Boot’s *application.properties*,

  ```properties
  spring.ai.vectorstore.pinecone.api-key=<your api key>
  spring.ai.vectorstore.pinecone.index-name=<your index name>

  # API key if needed, e.g. OpenAI
  spring.ai.openai.api-key=<api-key>
  ```

请查看向量存储的[[Pinecone#配置属性（Configuration properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Pinecone#配置属性（Configuration properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

现在，你可以在应用中自动装配 Pinecone 向量存储并使用它

> [!quote]- 英文原文
> Now you can Auto-wire the Pinecone Vector Store in your application and use it

```java
@Autowired VectorStore vectorStore;

// ...

List <Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 Pinecone 向量存储。

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the Pinecone vector store.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.pinecone.api-key` | Pinecone API 密钥 | - |
| `spring.ai.vectorstore.pinecone.index-name` | Pinecone 索引名称 | - |
| `spring.ai.vectorstore.pinecone.namespace` | Pinecone 命名空间 | - |
| `spring.ai.vectorstore.pinecone.content-field-name` | 用于存储原始文本内容的 Pinecone 元数据字段名称。 | `document_content` |
| `spring.ai.vectorstore.pinecone.distance-metadata-field-name` | 用于存储计算所得距离的 Pinecone 元数据字段名称。 | `distance` |
| `spring.ai.vectorstore.pinecone.server-side-timeout` |  | 20 sec. |

> [!quote]- 英文原文
> | Property | Description | Default value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.pinecone.api-key` | Pinecone API Key | - |
> | `spring.ai.vectorstore.pinecone.index-name` | Pinecone index name | - |
> | `spring.ai.vectorstore.pinecone.namespace` | Pinecone namespace | - |
> | `spring.ai.vectorstore.pinecone.content-field-name` | Pinecone metadata field name used to store the original text content. | `document_content` |
> | `spring.ai.vectorstore.pinecone.distance-metadata-field-name` | Pinecone metadata field name used to store the computed distance. | `distance` |
> | `spring.ai.vectorstore.pinecone.server-side-timeout` |  | 20 sec. |

## 元数据过滤（Metadata filtering）

你可以在 Pinecone 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with the Pinecone store.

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
> 这些过滤表达式会被转换为等价的 Pinecone 过滤器。

> [!quote]- 英文原文
> These filter expressions are converted into the equivalent Pinecone filters.

## 手动配置（Manual Configuration）

如果你更愿意手动配置 `PineconeVectorStore`，可以使用 `PineconeVectorStore#Builder` 来完成。

> [!quote]- 英文原文
> If you prefer to configure `PineconeVectorStore` manually, you can do so by using the `PineconeVectorStore#Builder`.

将以下依赖添加到你的项目中：

> [!quote]- 英文原文
> Add these dependencies to your project:

- OpenAI：计算嵌入所必需。

> [!quote]- 英文原文
> - OpenAI: Required for calculating embeddings.

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

- Pinecone

> [!quote]- 英文原文
> - Pinecone

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pinecone-store</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 示例代码（Sample Code）

要在应用中配置 Pinecone，你可以使用以下设置：

> [!quote]- 英文原文
> To configure Pinecone in your application, you can use the following setup:

```java
@Bean
public VectorStore pineconeVectorStore(EmbeddingModel embeddingModel) {
    return PineconeVectorStore.builder(embeddingModel)
            .apiKey(PINECONE_API_KEY)
            .indexName(PINECONE_INDEX_NAME)
            .namespace(PINECONE_NAMESPACE)
            .contentFieldName(CUSTOM_CONTENT_FIELD_NAME) // optional field to store the original content. Defaults to `document_content`
            .build();
}
```

在你的主代码中，创建一些文档：

> [!quote]- 英文原文
> In your main code, create some documents:

```java
List<Document> documents = List.of(
	new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
	new Document("The World is Big and Salvation Lurks Around the Corner"),
	new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));
```

将文档添加到 Pinecone：

> [!quote]- 英文原文
> Add the documents to Pinecone:

```java
vectorStore.add(documents);
```

最后，检索与查询相似的文档：

> [!quote]- 英文原文
> And finally, retrieve documents similar to a query:

```java
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

如果一切顺利，你应该能检索到包含文本 "Spring AI rocks!!" 的文档。

> [!quote]- 英文原文
> If all goes well, you should retrieve the document containing the text "Spring AI rocks!!".

## 访问原生客户端（Accessing the Native Client）

Pinecone 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Pinecone 客户端（`Pinecone`）的访问：

> [!quote]- 英文原文
> The Pinecone Vector Store implementation provides access to the underlying native Pinecone client (`Pinecone`) through the `getNativeClient()` method:

```java
PineconeVectorStore vectorStore = context.getBean(PineconeVectorStore.class);
Optional<Pinecone> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    Pinecone client = nativeClient.get();
    // Use the native client for Pinecone-specific operations
}
```

该原生客户端让你可以访问 `VectorStore` 接口可能未暴露的 Pinecone 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to Pinecone-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Pinecone](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/pinecone.html) · Spring AI 2.1.1 · 译于 2026-12-20
