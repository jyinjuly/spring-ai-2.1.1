---
title: Neo4j 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/neo4j.html
source_title: Neo4j
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Neo4j 向量存储（Neo4j）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `Neo4jVectorStore`，以存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up `Neo4jVectorStore` to store document embeddings and perform similarity searches.

[Neo4j](https://neo4j.com) 是一个开源的 NoSQL 图数据库。它是一个完全事务性的数据库（ACID），以图的形式存储数据，图由节点以及连接节点的关系组成。它受到现实世界结构的启发，能够对复杂数据进行高性能查询，同时对开发者而言仍然直观而简单。

> [!quote]- 英文原文
> [Neo4j](https://neo4j.com) is an open-source NoSQL graph database. It is a fully transactional database (ACID) that stores data structured as graphs consisting of nodes, connected by relationships. Inspired by the structure of the real world, it allows for high query performance on complex data while remaining intuitive and simple for the developer.

[Neo4j 的向量搜索](https://neo4j.com/docs/cypher-manual/current/indexes-for-vector-search/)允许用户从大型数据集中查询向量嵌入。嵌入是数据对象（如文本、图像、音频或文档）的数值表示。嵌入可以存储在 *节点* 属性上，并可以使用 `db.index.vector.queryNodes()` 函数进行查询。这些索引由 Lucene 提供支持，使用分层可导航小世界图（HNSW）在向量字段上执行 k 近似最近邻（k-ANN）查询。

> [!quote]- 英文原文
> The [Neo4j’s Vector Search](https://neo4j.com/docs/cypher-manual/current/indexes-for-vector-search/) allows users to query vector embeddings from large datasets. An embedding is a numerical representation of a data object, such as text, image, audio, or document. Embeddings can be stored on *Node* properties and can be queried with the `db.index.vector.queryNodes()` function. Those indexes are powered by Lucene using a Hierarchical Navigable Small World Graph (HNSW) to perform a k approximate nearest neighbors (k-ANN) query over the vector fields.

## 前提条件（Prerequisites）

- 一个正在运行的 Neo4j（5.15+）实例。以下选项可供选择：

  - [Docker](https://hub.docker.com/_/neo4j) 镜像

  - [Neo4j Desktop](https://neo4j.com/download/)

  - [Neo4j Aura](https://neo4j.com/cloud/aura-free/)

  - [Neo4j Server](https://neo4j.com/deployment-center/) 实例

- 如有需要，还需要为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API 密钥，用于生成由 `Neo4jVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> - A running Neo4j (5.15+) instance. The following options are available:
>   - [Docker](https://hub.docker.com/_/neo4j) image
>
>   - [Neo4j Desktop](https://neo4j.com/download/)
>
>   - [Neo4j Aura](https://neo4j.com/cloud/aura-free/)
>
>   - [Neo4j Server](https://neo4j.com/deployment-center/) instance
>
> - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `Neo4jVectorStore`.

## 自动配置（Auto-configuration）

Spring AI 为 Neo4j 向量存储提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Neo4j Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-neo4j</artifactId>
</dependency>
```

或将其添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-neo4j'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

请查看该向量存储的[[Neo4j#配置属性（Configuration Properties）|配置属性]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Neo4j#配置属性（Configuration Properties）|Configuration Properties]] for the vector store to learn about the default values and configuration options.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或快照仓库添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

该向量存储实现可以为你初始化所需的 schema，但你必须显式启用：在相应的构造函数中指定 `initializeSchema` 布尔值，或在 `application.properties` 文件中设置 `…initialize-schema=true`。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor or by setting `…initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> schema 初始化需要显式启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

此外，你还需要一个已配置的 `EmbeddingModel` bean。更多信息请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在，你可以在应用中自动注入 `Neo4jVectorStore` 作为向量存储。

> [!quote]- 英文原文
> Now you can auto-wire the `Neo4jVectorStore` as a vector store in your application.

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Neo4j
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接到 Neo4j 并使用 `Neo4jVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.yml` 提供简单配置：

> [!quote]- 英文原文
> To connect to Neo4j and use the `Neo4jVectorStore`, you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`:

```yaml
spring:
  neo4j:
    uri: <neo4j instance URI>
    authentication:
      username: <neo4j username>
      password: <neo4j password>
  ai:
    vectorstore:
      neo4j:
        initialize-schema: true
        database-name: neo4j
        index-name: custom-index
        embedding-dimension: 1536
        distance-type: cosine
```

以 `spring.neo4j.*` 开头的 Spring Boot 属性用于配置 Neo4j 客户端：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.neo4j.uri` | 用于连接 Neo4j 实例的 URI | `neo4j://localhost:7687` |
| `spring.neo4j.authentication.username` | 用于 Neo4j 身份验证的用户名 | `neo4j` |
| `spring.neo4j.authentication.password` | 用于 Neo4j 身份验证的密码 | - |

> [!quote]- 英文原文
> The Spring Boot properties starting with `spring.neo4j.*` are used to configure the Neo4j client:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.neo4j.uri` | URI for connecting to the Neo4j instance | `neo4j://localhost:7687` |
> | `spring.neo4j.authentication.username` | Username for authentication with Neo4j | `neo4j` |
> | `spring.neo4j.authentication.password` | Password for authentication with Neo4j | - |

以 `spring.ai.vectorstore.neo4j.*` 开头的属性用于配置 `Neo4jVectorStore`：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.neo4j.initialize-schema` | 是否初始化所需的 schema | `false` |
| `spring.ai.vectorstore.neo4j.database-name` | 要使用的 Neo4j 数据库名称 | `neo4j` |
| `spring.ai.vectorstore.neo4j.index-name` | 用于存储向量的索引名称 | `spring-ai-document-index` |
| `spring.ai.vectorstore.neo4j.embedding-dimension` | 向量中的维度数。未设置时，会从向量索引读取；对于新索引，则从嵌入模型读取。 | - |
| `spring.ai.vectorstore.neo4j.distance-type` | 要使用的距离函数 | `cosine` |
| `spring.ai.vectorstore.neo4j.label` | 用于文档节点的标签 | `Document` |
| `spring.ai.vectorstore.neo4j.embedding-property` | 用于存储嵌入的属性名称 | `embedding` |

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.neo4j.*` are used to configure the `Neo4jVectorStore`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.neo4j.initialize-schema` | Whether to initialize the required schema | `false` |
> | `spring.ai.vectorstore.neo4j.database-name` | The name of the Neo4j database to use | `neo4j` |
> | `spring.ai.vectorstore.neo4j.index-name` | The name of the index to store the vectors | `spring-ai-document-index` |
> | `spring.ai.vectorstore.neo4j.embedding-dimension` | The number of dimensions in the vector. When not set, it is read from the vector index or, for a new index, from the embedding model. | - |
> | `spring.ai.vectorstore.neo4j.distance-type` | The distance function to use | `cosine` |
> | `spring.ai.vectorstore.neo4j.label` | The label used for document nodes | `Document` |
> | `spring.ai.vectorstore.neo4j.embedding-property` | The property name used to store embeddings | `embedding` |

以下距离函数可用：

- `cosine` - 默认，适用于大多数用例。度量向量之间的余弦相似度。

- `euclidean` - 向量之间的欧氏距离。值越小表示相似度越高。

> [!quote]- 英文原文
> The following distance functions are available:
>
> - `cosine` - Default, suitable for most use cases. Measures cosine similarity between vectors.
>
> - `euclidean` - Euclidean distance between vectors. Lower values indicate higher similarity.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 Neo4j 向量存储。为此，你需要将 `spring-ai-neo4j-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the Neo4j vector store. For this you need to add the `spring-ai-neo4j-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-neo4j-store</artifactId>
</dependency>
```

或将其添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-neo4j-store'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

创建一个 Neo4j `Driver` bean。如需更深入地了解自定义驱动的配置，请阅读 [Neo4j 文档](https://neo4j.com/docs/java-manual/current/client-applications/)。

> [!quote]- 英文原文
> Create a Neo4j `Driver` bean. Read the [Neo4j Documentation](https://neo4j.com/docs/java-manual/current/client-applications/) for more in-depth information about the configuration of a custom driver.

```java
@Bean
public Driver driver() {
    return GraphDatabase.driver("neo4j://<host>:<bolt-port>",
            AuthTokens.basic("<username>", "<password>"));
}
```

然后使用构建器模式创建 `Neo4jVectorStore` bean：

> [!quote]- 英文原文
> Then create the `Neo4jVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(Driver driver, EmbeddingModel embeddingModel) {
    return Neo4jVectorStore.builder(driver, embeddingModel)
        .databaseName("neo4j")                // Optional: defaults to "neo4j"
        .distanceType(Neo4jDistanceType.COSINE) // Optional: defaults to COSINE
        .embeddingDimension(1536)              // Optional: read from the index or the embedding model
        .label("Document")                     // Optional: defaults to "Document"
        .embeddingProperty("embedding")        // Optional: defaults to "embedding"
        .indexName("custom-index")             // Optional: defaults to "spring-ai-document-index"
        .initializeSchema(true)                // Optional: defaults to false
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

`Neo4jVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以把文档与在别处计算好的嵌入一起写入，而不必让向量存储替你生成嵌入。再次写入相同的 id 会替换文本、嵌入和元数据，而你未提供的元数据键会被移除。节点的其他属性、标签和关系都会保留。向量大小取自配置的 `embeddingDimension`，或从向量索引的 `vector.dimensions` 选项中读取，因此不会调用嵌入模型。Neo4j 会不加报错地存储大小不正确的向量，并将其排除在索引之外，因此存储在写入任何内容之前会检查整批数据，并在无法读取索引时拒绝这次 upsert。一批数据会在一个事务中写入。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `Neo4jVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the text, the embedding and the metadata, and metadata keys you leave out are removed. Other properties, labels and relationships of the node are kept. The vector size is taken from the configured `embeddingDimension` or read from the `vector.dimensions` option of the vector index, so the embedding model is not called. Neo4j stores a vector of the wrong size without complaint and leaves the node out of the index, so the store checks the whole batch before writing anything and refuses the upsert when it cannot read the index. A batch is written in one transaction. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 元数据过滤（Metadata Filtering）

你也可以在 Neo4j 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with Neo4j store as well.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("The World")
        .topK(TOP_K)
        .similarityThreshold(SIMILARITY_THRESHOLD)
        .filterExpression("author in ['john', 'jill'] && 'article_type' == 'blog'").build());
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
> 这些（可移植的）过滤表达式会被自动转换为 Neo4j 专有的 `WHERE` [过滤表达式](https://neo4j.com/developer/cypher/filtering-query-results/)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into the proprietary Neo4j `WHERE` [filter expressions](https://neo4j.com/developer/cypher/filtering-query-results/).

例如，下面这个可移植的过滤表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
author in ['john', 'jill'] && 'article_type' == 'blog'
```

会被转换为 Neo4j 专有的过滤格式：

> [!quote]- 英文原文
> is converted into the proprietary Neo4j filter format:

```text
node.`metadata.author` IN ["john","jill"] AND node.`metadata.'article_type'` = "blog"
```

## 访问原生客户端（Accessing the Native Client）

Neo4j 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Neo4j 客户端（`Driver`）的访问：

> [!quote]- 英文原文
> The Neo4j Vector Store implementation provides access to the underlying native Neo4j client (`Driver`) through the `getNativeClient()` method:

```java
Neo4jVectorStore vectorStore = context.getBean(Neo4jVectorStore.class);
Optional<Driver> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    Driver driver = nativeClient.get();
    // Use the native client for Neo4j-specific operations
}
```

原生客户端让你可以使用 Neo4j 特有的功能和操作，这些可能无法通过 `VectorStore` 接口获得。

> [!quote]- 英文原文
> The native client gives you access to Neo4j-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Neo4j](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/neo4j.html) · Spring AI 2.1.1 · 译于 2026-12-20
