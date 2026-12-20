---
title: S3 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/s3-vector-store.html
source_title: S3 Vector Store
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# S3 向量存储（S3 Vector Store）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `S3VectorStore`，以存储文档嵌入并执行相似性搜索。

> [!quote]- 英文原文
> This section walks you through setting up `S3VectorStore` to store document embeddings and perform similarity searches.

[AWS S3 Vector Store](https://aws.amazon.com/s3/features/vectors/) 是一种无服务器对象存储，支持大规模存储和查询向量。

> [!quote]- 英文原文
> [AWS S3 Vector Store](https://aws.amazon.com/s3/features/vectors/) is a serverless object storage which supports storing and querying vector at scale.

[S3 Vector Store API](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-vectors.html) 扩展了 AWS S3 Bucket 的核心功能，使你可以将 S3 用作向量数据库：

- 在向量存储桶内的向量索引中存储向量及其元数据

- 按键检索和删除向量

- 使用元数据过滤器执行相似性搜索

> [!quote]- 英文原文
> [S3 Vector Store API](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-vectors.html) extends the core features of AWS S3 Bucket and allows you to use S3 as a vector database:
>
> - Store vectors and their metadata in vector indexes inside a vector bucket
>
> - Retrieve and delete vectors by key
>
> - Perform similarity searches with metadata filters

## 先决条件（Prerequisites）

1. 一个 S3 Vector Store 存储桶
   - [如何创建 S3 Vector 存储桶](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-vectors-buckets-create.html)

2. 用于计算文档嵌入的 `EmbeddingModel` 实例。有多种可用选项：
   - 如果需要，为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API key，以生成由 `S3VectorStore` 存储的嵌入。

> [!quote]- 英文原文
> 1. A S3 Vector Store Bucket
>    - [How to create S3 Vector Bucket](https://docs.aws.amazon.com/AmazonS3/latest/userguide/s3-vectors-buckets-create.html)
>
> 2. `EmbeddingModel` instance to compute the document embeddings. Several options are available:
>    - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `S3VectorStore`.

## 自动配置（Auto-configuration）

Spring AI 为 S3 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the S3 Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-s3</artifactId>
</dependency>
```

或添加到 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-s3'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]部分，将 Spring AI BOM 添加到构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]部分，将 Maven Central 和/或 Snapshot 仓库添加到构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

请查看向量存储的[[Amazon S3 Vectors#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Amazon S3 Vectors#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

此外，你还需要一个已配置的 `EmbeddingModel` bean。有关更多信息，请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 部分。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在，你可以在应用中将 `S3VectorStore` 作为向量存储自动注入。

> [!quote]- 英文原文
> Now you can auto-wire the `S3VectorStore` as a vector store in your application.

```java
@Autowired VectorStore vectorStore;

// ...

List <Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to S3 Vector Store Bucket
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接 AWS S3 Vector Store 并使用 `S3VectorStore`，你需要创建一个 `S3VectorsClient` 的 `Bean`，并为其提供正确的凭证和区域。

> [!quote]- 英文原文
> To connect to AWS S3 Vector Store and use the `S3VectorStore`, you will need to create a `Bean` of `S3VectorsClient` which needs to be supplied with correct Credentials and Region.

以 `spring.ai.vectorstore.s3.*` 开头的属性用于配置 `S3VectorStore`：

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.s3.index-name` | 存储向量的索引名称（必填） | - |
| `spring.ai.vectorstore.s3.vector-bucket-name` | 索引所在的向量存储桶名称（必填） | - |

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.s3.*` are used to configure the `S3VectorStore`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.s3.index-name` | The name of the index to store the vectors (required) | - |
> | `spring.ai.vectorstore.s3.vector-bucket-name` | The name of the vector bucket where the index is located (required) | - |

## 元数据过滤（Metadata Filtering）

你也可以在 S3 向量存储中使用通用的可移植[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with S3 Vector Store as well.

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
> 这些（可移植的）过滤器表达式会自动转换为 [AWS SDK Java V2 Filter Document 对象](https://sdk.amazonaws.com/java/api/latest/software/amazon/awssdk/core/document/Document.html)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into [AWS SDK Java V2 Filter Document object](https://sdk.amazonaws.com/java/api/latest/software/amazon/awssdk/core/document/Document.html).

例如，这个可移植的过滤器表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
country in ['UK', 'NL'] && year >= 2020
```

会被转换为 S3 向量存储的过滤器格式：

> [!quote]- 英文原文
> is converted into the S3 Vector Store filter format:

```json
{"$and": [{"country": {"$in": ["UK", "NL"]}}, {"year": {"$gte": 2020}}]}
```

### 基于过滤器的删除（Filter-based Deletion）

你还可以按过滤器表达式删除文档：

> [!quote]- 英文原文
> You can also delete documents by filter expression:

```java
vectorStore.delete("country in ['UK', 'NL'] && year >= 2020");
```

或以编程方式：

> [!quote]- 英文原文
> or programmatically:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();

vectorStore.delete(b.and(
        b.in("country", "UK", "NL"),
        b.gte("year", 2020)).build());
```

> [!note] 说明
> S3 Vectors 不提供服务器端的过滤器删除 API。基于过滤器的删除会列出索引中的所有向量（分页，每页 500 个），并在本地计算过滤器表达式。对于大型索引，此操作的开销与已存储向量的总数成正比。

> [!quote]- 英文原文
> S3 Vectors does not provide a server-side filter-delete API. Filter-based deletion lists all vectors in the index (paginated, 500 per page) and evaluates the filter expression locally. For large indexes this operation is proportional to the total number of stored vectors.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你还可以手动配置 S3 向量存储。为此，你需要将 `spring-ai-s3-vector-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the S3 Vector Store. For this you need to add the `spring-ai-s3-vector-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-s3-vector-store</artifactId>
</dependency>
```

或添加到 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-s3-vector-store'
}
```

然后使用构建器模式创建 `S3VectorStore` bean：

> [!quote]- 英文原文
> Then create the `S3VectorStore` bean using the builder pattern:

```java
@Bean
VectorStore s3VectorStore(S3VectorsClient s3VectorsClient, EmbeddingModel embeddingModel) {
    S3VectorStore.Builder builder = new S3VectorStore.Builder(s3VectorsClient, embeddingModel); // Required a must
    builder.indexName(properties.getIndexName()) // Required indexName must be specified
            .vectorBucketName(properties.getVectorBucketName()) // Required vectorBucketName must be specified
            .filterExpressionConverter(yourConverter);  // Optional if you want to override default filterConverter
    return builder.build();
	}

// This can be any EmbeddingModel implementation
@Bean
public EmbeddingModel embeddingModel() {
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

## 访问原生客户端（Accessing the Native Client）

S3 向量存储实现提供对底层原生 `S3VectorsClient` 客户端的访问：

> [!quote]- 英文原文
> The S3 Vector Store implementation provides access to the underlying native S3VectorsClient client:

```java
S3VectorStore vectorStore = context.getBean(S3VectorStore.class);
Optional<S3VectorsClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    S3VectorsClient s3Client = nativeClient.get();
    // Use the native client for S3-Vector-Store-specific operations
}
```

通过原生客户端，你可以访问 `VectorStore` 接口可能未暴露的 S3 向量存储特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to S3-Vector-Store-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[S3 向量存储](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/s3-vector-store.html) · Spring AI 2.1.1 · 译于 2026-12-20
