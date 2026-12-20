---
title: MongoDB Atlas 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/mongodb.html
source_title: MongoDB Atlas
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MongoDB Atlas 向量存储（MongoDB Atlas）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你完成将 MongoDB Atlas 配置为与 Spring AI 配合使用的向量存储。

> [!quote]- 英文原文
> This section walks you through setting up MongoDB Atlas as a vector store to use with Spring AI.

## 什么是 MongoDB Atlas？（What is MongoDB Atlas?）

[MongoDB Atlas](https://www.mongodb.com/products/platform/atlas-database) 是 MongoDB 提供的全托管云数据库，可在 AWS、Azure 和 GCP 上使用。Atlas 支持对 MongoDB 文档数据执行原生的向量搜索和全文搜索。

> [!quote]- 英文原文
> [MongoDB Atlas](https://www.mongodb.com/products/platform/atlas-database) is the fully-managed cloud database from MongoDB available in AWS, Azure, and GCP. Atlas supports native Vector Search and full text search on your MongoDB document data.

[MongoDB Atlas Vector Search](https://www.mongodb.com/products/platform/atlas-vector-search) 允许你将嵌入存储在 MongoDB 文档中、创建向量搜索索引，并使用近似最近邻算法（Hierarchical Navigable Small Worlds，分层可导航小世界）执行 KNN 搜索。你可以在 MongoDB 聚合阶段中使用 `$vectorSearch` 聚合运算符，对向量嵌入执行搜索。

> [!quote]- 英文原文
> [MongoDB Atlas Vector Search](https://www.mongodb.com/products/platform/atlas-vector-search) allows you to store your embeddings in MongoDB documents, create vector search indexes, and perform KNN searches with an approximate nearest neighbor algorithm (Hierarchical Navigable Small Worlds). You can use the `$vectorSearch` aggregation operator in a MongoDB aggregation stage to perform a search on your vector embeddings.

## 前提条件（Prerequisites）

- 一个运行 MongoDB 6.0.11、7.0.2 或更高版本的 Atlas 集群。要开始使用 MongoDB Atlas，你可以按照[此处](https://www.mongodb.com/docs/atlas/getting-started/)的说明操作。确保你的 IP 地址已加入 Atlas 项目的[访问列表](https://www.mongodb.com/docs/atlas/security/ip-access-list/#std-label-access-list)。

- 一个正在运行且已启用 Vector Search 的 MongoDB Atlas 实例。

- 已配置向量搜索索引的集合。

- 包含 id（string）、content（string）、metadata（document）和 embedding（vector）字段的集合 schema。

- 对索引和集合操作具有适当的访问权限。

> [!quote]- 英文原文
> - An Atlas cluster running MongoDB version 6.0.11, 7.0.2, or later. To get started with MongoDB Atlas, you can follow the instructions [here](https://www.mongodb.com/docs/atlas/getting-started/). Ensure that your IP address is included in your Atlas project’s [access list](https://www.mongodb.com/docs/atlas/security/ip-access-list/#std-label-access-list).
>
> - A running MongoDB Atlas instance with Vector Search enabled
>
> - Collection with vector search index configured
>
> - Collection schema with id (string), content (string), metadata (document), and embedding (vector) fields
>
> - Proper access permissions for index and collection operations

## 自动配置（Auto-configuration）

Spring AI 为 MongoDB Atlas 向量存储提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the MongoDB Atlas Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-mongodb-atlas</artifactId>
</dependency>
```

或将其添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-mongodb-atlas'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或快照仓库添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

该向量存储实现可以为你初始化所需的 schema，但你必须显式启用：在 `application.properties` 文件中设置 `spring.ai.vectorstore.mongodb.initialize-schema=true`。或者，你也可以选择不自动初始化，改用 MongoDB Atlas UI、Atlas Administration API 或 Atlas CLI 手动创建索引；当索引需要高级映射或额外配置时，这种方式会很有用。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you, but you must opt-in by setting `spring.ai.vectorstore.mongodb.initialize-schema=true` in the `application.properties` file. Alternatively you can opt-out the initialization and create the index manually using the MongoDB Atlas UI, Atlas Administration API, or Atlas CLI, which can be useful if the index needs advanced mapping or additional configuration.

> [!note] 说明
> schema 初始化需要显式启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

请查看该向量存储的[[MongoDB Atlas#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[MongoDB Atlas#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

此外，你还需要一个已配置的 `EmbeddingModel` bean。更多信息请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在，你可以在应用中自动注入 `MongoDBAtlasVectorStore` 作为向量存储：

> [!quote]- 英文原文
> Now you can auto-wire the `MongoDBAtlasVectorStore` as a vector store in your application:

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to MongoDB Atlas
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接到 MongoDB Atlas 并使用 `MongoDBAtlasVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.yml` 提供简单配置：

> [!quote]- 英文原文
> To connect to MongoDB Atlas and use the `MongoDBAtlasVectorStore`, you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`:

```yaml
spring:
  data:
    mongodb:
      uri: <mongodb atlas connection string>
      database: <database name>
  ai:
    vectorstore:
      mongodb:
        initialize-schema: true
        collection-name: custom_vector_store
        index-name: custom_vector_index
        path-name: custom_embedding
        metadata-fields-to-filter: author,year
```

以 `spring.ai.vectorstore.mongodb.*` 开头的属性用于配置 `MongoDBAtlasVectorStore`：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.mongodb.initialize-schema` | 是否初始化所需的 schema | `false` |
| `spring.ai.vectorstore.mongodb.collection-name` | 用于存储向量的集合名称 | `vector_store` |
| `spring.ai.vectorstore.mongodb.index-name` | 向量搜索索引的名称 | `vector_index` |
| `spring.ai.vectorstore.mongodb.path-name` | 存储向量的路径 | `embedding` |
| `spring.ai.vectorstore.mongodb.metadata-fields-to-filter` | 可用于过滤的元数据字段列表，以逗号分隔 | 空列表 |

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.mongodb.*` are used to configure the `MongoDBAtlasVectorStore`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.mongodb.initialize-schema` | Whether to initialize the required schema | `false` |
> | `spring.ai.vectorstore.mongodb.collection-name` | The name of the collection to store the vectors | `vector_store` |
> | `spring.ai.vectorstore.mongodb.index-name` | The name of the vector search index | `vector_index` |
> | `spring.ai.vectorstore.mongodb.path-name` | The path where vectors are stored | `embedding` |
> | `spring.ai.vectorstore.mongodb.metadata-fields-to-filter` | Comma-separated list of metadata fields that can be used for filtering | empty list |

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 MongoDB Atlas 向量存储。为此，你需要将 `spring-ai-mongodb-atlas-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the MongoDB Atlas vector store. For this you need to add the `spring-ai-mongodb-atlas-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mongodb-atlas-store</artifactId>
</dependency>
```

或将其添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-mongodb-atlas-store'
}
```

创建一个 `MongoTemplate` bean：

> [!quote]- 英文原文
> Create a `MongoTemplate` bean:

```java
@Bean
public MongoTemplate mongoTemplate() {
    return new MongoTemplate(MongoClients.create("<mongodb atlas connection string>"), "<database name>");
}
```

然后使用构建器模式创建 `MongoDBAtlasVectorStore` bean：

> [!quote]- 英文原文
> Then create the `MongoDBAtlasVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(MongoTemplate mongoTemplate, EmbeddingModel embeddingModel) {
    return MongoDBAtlasVectorStore.builder(mongoTemplate, embeddingModel)
        .collectionName("custom_vector_store")           // Optional: defaults to "vector_store"
        .vectorIndexName("custom_vector_index")          // Optional: defaults to "vector_index"
        .pathName("custom_embedding")                    // Optional: defaults to "embedding"
        .numCandidates(500)                             // Optional: defaults to 200
        .metadataFieldsToFilter(List.of("author", "year")) // Optional: defaults to empty list
        .initializeSchema(true)                         // Optional: defaults to false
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

`MongoDBAtlasVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以把文档与在别处计算好的嵌入一起写入，而不必让向量存储替你生成嵌入。再次写入相同的 id 会替换整个文档，因此内容、元数据和嵌入都会被替换，而你未提供的元数据键会被移除。向量大小从搜索索引的向量字段中读取，因此不会调用嵌入模型。Atlas 会不加报错地存储大小不正确的向量，但搜索索引随后会跳过它，导致该文档再也无法被检索到。因此，存储在写入前会检查每个嵌入的大小；当因为无法读取索引而不知道大小时，它会完全拒绝写入。一旦知道了大小，它就会被保留下来，因此之后读取索引失败也不会阻止写入。Atlas 会在写入后不久更新搜索索引，因此文档可能需要过一会儿才会出现在搜索结果中。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `MongoDBAtlasVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the whole document, so the content, the metadata and the embedding are replaced and metadata keys you leave out are removed. The vector size is read from the vector field of the search index, so the embedding model is not called. Atlas stores a vector of the wrong size without complaint, but the search index then skips it, so the document can no longer be found. For that reason the store checks the size of every embedding before it writes, and refuses to write at all while it does not know the size because the index cannot be read. Once the size is known it is kept, so a later failure to read the index does not stop writes. Atlas updates the search index shortly after a write, so a document can take a moment to show up in a search. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

默认情况下，每个文档会单独保存。为减少较大批次的数据库请求数量，可以在构建器上设置 `bulkUpsertBatchSize`，它会按顺序执行批量替换，每次最多写入该数量的文档。文档仍按给定顺序写入，因此当 id 重复时最后一条生效；写入失败时，先前的文档保持不变，后续文档则被跳过。此时单个写入错误（例如重复键）会被报告为 `BulkOperationException`，而不是 `DuplicateKeyException`。批量写入会使用 `MongoTemplate` 的写关注（write concern），但不会经过自定义的 `WriteConcernResolver`，因此如果你依赖自定义的解析器，请不要设置这个选项。

> [!quote]- 英文原文
> By default each document is saved on its own. To reduce the number of database requests for larger batches, set `bulkUpsertBatchSize` on the builder, which writes ordered bulk replacements of at most that many documents. Documents are still written in the order given, so the last entry wins when an id repeats, and a failed write leaves the earlier documents in place and skips the later ones. An individual write error, such as a duplicate key, is then reported as a `BulkOperationException` rather than a `DuplicateKeyException`. A bulk write uses the write concern of the `MongoTemplate` but does not go through a custom `WriteConcernResolver`, so leave this option unset if you rely on one.

## 元数据过滤（Metadata Filtering）

你也可以在 MongoDB Atlas 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with MongoDB Atlas as well.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(SearchRequest.builder()
        .query("The World")
        .topK(5)
        .similarityThreshold(0.7)
        .filterExpression("author in ['john', 'jill'] && article_type == 'blog'").build());
```

或者以编程方式使用 `Filter.Expression` DSL：

> [!quote]- 英文原文
> or programmatically using the `Filter.Expression` DSL:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();

vectorStore.similaritySearch(SearchRequest.builder()
        .query("The World")
        .topK(5)
        .similarityThreshold(0.7)
        .filterExpression(b.and(
                b.in("author", "john", "jill"),
                b.eq("article_type", "blog")).build()).build());
```

> [!note] 说明
> 这些（可移植的）过滤表达式会被自动转换为 MongoDB Atlas 专有的过滤表达式。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into the proprietary MongoDB Atlas filter expressions.

例如，下面这个可移植的过滤表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
author in ['john', 'jill'] && article_type == 'blog'
```

会被转换为 MongoDB Atlas 专有的过滤格式：

> [!quote]- 英文原文
> is converted into the proprietary MongoDB Atlas filter format:

```text
{$and:[{"metadata.author":{$in:["john","jill"]}},{"metadata.article_type":{$eq:"blog"}}]}
```

## 教程与代码示例（Tutorials and Code Examples）

要开始使用 Spring AI 与 MongoDB：

- 请参阅 [Spring AI 集成的入门指南](https://www.mongodb.com/docs/atlas/atlas-vector-search/ai-integrations/spring-ai/#std-label-spring-ai)。

- 关于 Spring AI 与 MongoDB Vector Search 的教程，请参阅 MongoDB 文档中的[开始使用 Spring AI 集成](https://www.mongodb.com/docs/atlas/ai-integrations/spring-ai/)。

> [!quote]- 英文原文
> To get started with Spring AI and MongoDB:
>
> - See the [Getting Started guide for Spring AI Integration](https://www.mongodb.com/docs/atlas/atlas-vector-search/ai-integrations/spring-ai/#std-label-spring-ai).
>
> - For a tutorial on Spring AI with MongoDB Vector Search, see [Get Started with the Spring AI Integration](https://www.mongodb.com/docs/atlas/ai-integrations/spring-ai/) in the MongoDB documentation.

## 访问原生客户端（Accessing the Native Client）

MongoDB Atlas 向量存储实现通过 `getNativeClient()` 方法提供对底层 `MongoTemplate` 的访问：

> [!quote]- 英文原文
> The MongoDB Atlas Vector Store implementation provides access to the underlying `MongoTemplate` through the `getNativeClient()` method:

```java
MongoDBAtlasVectorStore vectorStore = context.getBean(MongoDBAtlasVectorStore.class);
Optional<MongoTemplate> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    MongoTemplate mongoTemplate = nativeClient.get();
    // Use the native client for MongoDB-specific operations
}
```

原生客户端让你可以使用 MongoDB 特有的功能和操作，这些可能无法通过 `VectorStore` 接口获得。

> [!quote]- 英文原文
> The native client gives you access to MongoDB-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[MongoDB Atlas](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/mongodb.html) · Spring AI 2.1.1 · 译于 2026-12-20
