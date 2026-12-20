---
title: Couchbase 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/couchbase.html
source_title: Couchbase
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Couchbase 向量存储（Couchbase）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `CouchbaseSearchVectorStore`，以存储文档嵌入并使用 Couchbase 执行相似度搜索。

> [!quote]- 英文原文
> This section will walk you through setting up the `CouchbaseSearchVectorStore` to store document embeddings and perform similarity searches using Couchbase.

[Couchbase](https://docs.couchbase.com/server/current/vector-search/vector-search.html) 是一个分布式的 JSON 文档数据库，具备关系型 DBMS 所期望的全部能力。除其他特性外，它还允许用户利用基于向量的存储与检索来查询信息。

> [!quote]- 英文原文
> [Couchbase](https://docs.couchbase.com/server/current/vector-search/vector-search.html) is a distributed, JSON document database, with all the desired capabilities of a relational DBMS. Among other features, it allows users to query information using vector-based storage and retrieval.

## 前置条件（Prerequisites）

需要一个正在运行的 Couchbase 实例。有以下几种可选方式：

- [Docker](https://hub.docker.com/_/couchbase/)

- [Capella - Couchbase as a Service](https://cloud.couchbase.com/)

- [在本地安装 Couchbase](https://www.couchbase.com/downloads/?family=couchbase-server)

- [Couchbase Kubernetes Operator](https://www.couchbase.com/downloads/?family=open-source-kubernetes)

> [!quote]- 英文原文
> A running Couchbase instance. The following options are available: Couchbase
>
> - [Docker](https://hub.docker.com/_/couchbase/)
>
> - [Capella - Couchbase as a Service](https://cloud.couchbase.com/)
>
> - [Install Couchbase locally](https://www.couchbase.com/downloads/?family=couchbase-server)
>
> - [Couchbase Kubernetes Operator](https://www.couchbase.com/downloads/?family=open-source-kubernetes)

## 自动配置（Auto-configuration）

Spring AI 为 Couchbase 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Couchbase Vector Store. To enable it, add the following dependency to your project's Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-couchbase</artifactId>
</dependency>
```

或者将其添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-couchbase'
}
```

> [!note] 说明
> Couchbase 向量搜索需要 Couchbase Server 7.6 或更高版本以及 Java SDK 3.6.0 或更高版本。

> [!quote]- 英文原文
> Couchbase Vector search requires Couchbase Server 7.6 or later and Java SDK 3.6.0 or later.

> [!tip] 提示
> 请参考[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> 请参考[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将 Milestone 和/或 Snapshot 仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Milestone and/or Snapshot Repositories to your build file.

向量存储实现可以以默认选项为你初始化已配置的 bucket、scope、collection 和搜索索引，但你必须通过在相应的构造函数中指定 `initializeSchema` 布尔值来选择启用。

> [!quote]- 英文原文
> The vector store implementation can initialize the configured bucket, scope, collection and search index for you, with default options, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor.

> [!note] 说明
> Schema 初始化需要主动启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值都是 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

请查看向量存储的[[Couchbase#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Couchbase#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

此外，你还需要一个已配置好的 `EmbeddingModel` bean。更多信息请参考 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在你可以在应用中自动装配 `CouchbaseSearchVectorStore` 作为向量存储。

> [!quote]- 英文原文
> Now you can auto-wire the `CouchbaseSearchVectorStore` as a vector store in your application.

```java
@Autowired VectorStore vectorStore;

// ...

List <Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Couchbase
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接到 Couchbase 并使用 `CouchbaseSearchVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.properties` 提供配置：

> [!quote]- 英文原文
> To connect to Couchbase and use the `CouchbaseSearchVectorStore`, you need to provide access details for your instance. Configuration can be provided via Spring Boot's `application.properties`:

```properties
spring.ai.openai.api-key=<key>
spring.couchbase.connection-string=<conn_string>
spring.couchbase.username=<username>
spring.couchbase.password=<password>
```

如果你更愿意用环境变量保存密码或 API 密钥等敏感信息，你有多种选择：

> [!quote]- 英文原文
> If you prefer to use environment variables for sensitive information like passwords or API keys, you have multiple options:

#### 选项 1：使用 Spring 表达式语言（SpEL）（Option 1: Using Spring Expression Language (SpEL)）

你可以使用自定义的环境变量名，并在应用配置中用 SpEL 引用它们：

> [!quote]- 英文原文
> You can use custom environment variable names and reference them in your application configuration using SpEL:

  ```yaml
  # In application.yml
  spring:
    ai:
      openai:
        api-key: ${OPENAI_API_KEY}
    couchbase:
      connection-string: ${COUCHBASE_CONN_STRING}
      username: ${COUCHBASE_USER}
      password: ${COUCHBASE_PASSWORD}
  ```

  ```bash
  # In your environment or .env file
  export OPENAI_API_KEY=<api-key>
  export COUCHBASE_CONN_STRING=<couchbase connection string like couchbase://localhost>
  export COUCHBASE_USER=<couchbase username>
  export COUCHBASE_PASSWORD=<couchbase password>
  ```

#### 选项 2：以编程方式访问环境变量（Option 2: Accessing Environment Variables Programmatically）

或者，你可以在 Java 代码中访问环境变量：

> [!quote]- 英文原文
> Alternatively, you can access environment variables in your Java code:

```java
String apiKey = System.getenv("OPENAI_API_KEY");
```

这种方式让你可以灵活地命名环境变量，同时避免把敏感信息留在应用配置文件中。

> [!quote]- 英文原文
> This approach gives you flexibility in naming your environment variables while keeping sensitive information out of your application configuration files.

> [!note] 说明
> 如果你为了方便以后的工作而创建了一个 shell 脚本，请务必在启动应用之前通过“source”该文件来运行它，即 `source <your_script_name>.sh`。

> [!quote]- 英文原文
> If you choose to create a shell script for ease in future work, be sure to run it prior to starting your application by "sourcing" the file, i.e. `source <your_script_name>.sh`.

Spring Boot 针对 Couchbase Cluster 的自动配置功能会创建一个 bean 实例，供 `CouchbaseSearchVectorStore` 使用。

> [!quote]- 英文原文
> Spring Boot's auto-configuration feature for the Couchbase Cluster will create a bean instance that will be used by the `CouchbaseSearchVectorStore`.

以 `spring.couchbase.*` 开头的 Spring Boot 属性用于配置 Couchbase cluster 实例：

> [!quote]- 英文原文
> The Spring Boot properties starting with `spring.couchbase.*` are used to configure the Couchbase cluster instance:

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.couchbase.connection-string` | Couchbase 连接字符串 | `couchbase://localhost` |
| `spring.couchbase.password` | 用于向 Couchbase 认证的密码。 | - |
| `spring.couchbase.username` | 用于向 Couchbase 认证的用户名。 | - |
| `spring.couchbase.env.io.minEndpoints` | 每个节点的最小 socket 数量。 | 1 |
| `spring.couchbase.env.io.maxEndpoints` | 每个节点的最大 socket 数量。 | 12 |
| `spring.couchbase.env.io.idleHttpConnectionTimeout` | HTTP 连接在被关闭并从池中移除之前可以保持空闲的时长。 | 1s |
| `spring.couchbase.env.ssl.enabled` | 是否启用 SSL 支持。如果提供了 "bundle"，则会自动启用，除非另有指定。 | - |
| `spring.couchbase.env.ssl.bundle` | SSL bundle 名称。 | - |
| `spring.couchbase.env.timeouts.connect` | Bucket 连接超时。 | 10s |
| `spring.couchbase.env.timeouts.disconnect` | Bucket 断开连接超时。 | 10s |
| `spring.couchbase.env.timeouts.key-value` | 针对特定 key-value 的操作超时。 | 2500ms |
| `spring.couchbase.env.timeouts.key-value` | 针对具有持久性级别的特定 key-value 的操作超时。 | 10s |
| `spring.couchbase.env.timeouts.key-value-durable` | 针对具有持久性级别的特定 key-value 的操作超时。 | 10s |
| `spring.couchbase.env.timeouts.query` | SQL++ 查询操作超时。 | 75s |
| `spring.couchbase.env.timeouts.view` | 常规与地理空间视图操作超时。 | 75s |
| `spring.couchbase.env.timeouts.search` | 搜索服务的超时。 | 75s |
| `spring.couchbase.env.timeouts.analytics` | 分析服务的超时。 | 75s |
| `spring.couchbase.env.timeouts.management` | 管理操作的超时。 | 75s |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.couchbase.connection-string` | A couchbase connection string | `couchbase://localhost` |
> | `spring.couchbase.password` | Password for authentication with Couchbase. | - |
> | `spring.couchbase.username` | Username for authentication with Couchbase. | - |
> | `spring.couchbase.env.io.minEndpoints` | Minimum number of sockets per node. | 1 |
> | `spring.couchbase.env.io.maxEndpoints` | Maximum number of sockets per node. | 12 |
> | `spring.couchbase.env.io.idleHttpConnectionTimeout` | Length of time an HTTP connection may remain idle before it is closed and removed from the pool. | 1s |
> | `spring.couchbase.env.ssl.enabled` | Whether to enable SSL support. Enabled automatically if a "bundle" is provided unless specified otherwise. | - |
> | `spring.couchbase.env.ssl.bundle` | SSL bundle name. | - |
> | `spring.couchbase.env.timeouts.connect` | Bucket connect timeout. | 10s |
> | `spring.couchbase.env.timeouts.disconnect` | Bucket disconnect timeout. | 10s |
> | `spring.couchbase.env.timeouts.key-value` | Timeout for operations on a specific key-value. | 2500ms |
> | `spring.couchbase.env.timeouts.key-value` | Timeout for operations on a specific key-value with a durability level. | 10s |
> | `spring.couchbase.env.timeouts.key-value-durable` | Timeout for operations on a specific key-value with a durability level. | 10s |
> | `spring.couchbase.env.timeouts.query` | SQL++ query operations timeout. | 75s |
> | `spring.couchbase.env.timeouts.view` | Regular and geospatial view operations timeout. | 75s |
> | `spring.couchbase.env.timeouts.search` | Timeout for the search service. | 75s |
> | `spring.couchbase.env.timeouts.analytics` | Timeout for the analytics service. | 75s |
> | `spring.couchbase.env.timeouts.management` | Timeout for the management operations. | 75s |

以 `spring.ai.vectorstore.couchbase.*` 前缀开头的属性用于配置 `CouchbaseSearchVectorStore`。

> [!quote]- 英文原文
> Properties starting with the `spring.ai.vectorstore.couchbase.*` prefix are used to configure `CouchbaseSearchVectorStore`.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.couchbase.index-name` | 用于存储向量的索引名称。 | spring-ai-document-index |
| `spring.ai.vectorstore.couchbase.bucket-name` | Couchbase Bucket 的名称，它是 scope 的父级。 | default |
| `spring.ai.vectorstore.couchbase.scope-name` | Couchbase scope 的名称，它是 collection 的父级。搜索查询将在该 scope 上下文中执行。 | *default* |
| `spring.ai.vectorstore.couchbase.collection-name` | 用于存储 Document 的 Couchbase collection 名称。 | *default* |
| `spring.ai.vectorstore.couchbase.dimensions` | 向量中的维度数量。如果未设置，则从现有搜索索引读取大小，或在存储创建索引时从嵌入模型获取。 | - |
| `spring.ai.vectorstore.couchbase.similarity` | 要使用的相似度函数。 | `dot_product` |
| `spring.ai.vectorstore.couchbase.optimization` | 要使用的相似度函数。 | `recall` |
| `spring.ai.vectorstore.couchbase.initialize-schema` | 是否初始化所需的 schema | `false` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.couchbase.index-name` | The name of the index to store the vectors. | spring-ai-document-index |
> | `spring.ai.vectorstore.couchbase.bucket-name` | The name of the Couchbase Bucket, parent of the scope. | default |
> | `spring.ai.vectorstore.couchbase.scope-name` | The name of the Couchbase scope, parent of the collection. Search queries will be executed in the scope context. | *default* |
> | `spring.ai.vectorstore.couchbase.collection-name` | The name of the Couchbase collection to store the Documents. | *default* |
> | `spring.ai.vectorstore.couchbase.dimensions` | The number of dimensions in the vector. If not set, the size is read from the existing search index, or taken from the embedding model when the store creates the index. | - |
> | `spring.ai.vectorstore.couchbase.similarity` | The similarity function to use. | `dot_product` |
> | `spring.ai.vectorstore.couchbase.optimization` | The similarity function to use. | `recall` |
> | `spring.ai.vectorstore.couchbase.initialize-schema` | whether to initialize the required schema | `false` |

以下相似度函数可用：

- `l2_norm`

- `dot_product`

> [!quote]- 英文原文
> The following similarity functions are available:
>
> - l2_norm
>
> - dot_product

以下索引优化可用：

- `recall`

- `latency`

> [!quote]- 英文原文
> The following index optimizations are available:
>
> - recall
>
> - latency

更多细节请参阅 [Couchbase 文档](https://docs.couchbase.com/server/current/search/child-field-options-reference.html)中关于向量搜索的内容。

> [!quote]- 英文原文
> More details about each in the [Couchbase Documentation](https://docs.couchbase.com/server/current/search/child-field-options-reference.html) on vector searches.

## Upsert 支持（Upsert support）

`CouchbaseSearchVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以将文档与在其他地方计算好的嵌入一起写入，而不必让存储来生成嵌入。再次写入相同的 id 会替换整个文档，因此你省略的元数据键也会被移除。向量大小取自配置的 `dimensions`，或从搜索索引中 `embedding` 字段的 `dims` 读取，因此不会调用嵌入模型。Couchbase 会毫无怨言地存储尺寸错误的向量，并把该文档排除在搜索索引之外，所以存储会在写入任何内容之前检查整批数据，若大小既未配置也无法从索引中读取，则拒绝本次 upsert。启用 `initializeSchema` 时，如果配置的 `dimensions` 与现有索引的大小不匹配，启动就会失败。文档是逐个写入的，因此中途失败时，之前写入的文档会保留。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `CouchbaseSearchVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the whole document, so metadata keys you leave out are removed. The vector size is taken from the configured `dimensions` or read from the `dims` of the `embedding` field in the search index, so the embedding model is not called. Couchbase stores a vector of the wrong size without complaint and leaves the document out of the search index, so the store checks the whole batch before writing anything and refuses the upsert when the size is neither configured nor readable from the index. With `initializeSchema` enabled, startup fails when a configured `dimensions` does not match the size of an existing index. Documents are written one at a time, so a failure part way through leaves the earlier ones written. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 元数据过滤（Metadata Filtering）

你可以在 Couchbase 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with the Couchbase store.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(
    SearchRequest.builder()
    .query("The World")
    .topK(TOP_K)
    .filterExpression("author in ['john', 'jill'] && article_type == 'blog'")
    .build());
```

或者以编程方式使用 `Filter.Expression` DSL：

> [!quote]- 英文原文
> or programmatically using the `Filter.Expression` DSL:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();

vectorStore.similaritySearch(SearchRequest.builder()
    .query("The World")
    .topK(TOP_K)
    .filterExpression(b.and(
        b.in("author","john", "jill"),
        b.eq("article_type", "blog")).build())
    .build());
```

> [!note] 说明
> 这些过滤表达式会被转换为等效的 Couchbase SQL++ 过滤器。

> [!quote]- 英文原文
> These filter expressions are converted into the equivalent Couchbase SQL++ filters.

## 手动配置（Manual Configuration）

你也可以不使用 Spring Boot 自动配置，而是手动配置 Couchbase 向量存储。为此，你需要将 `spring-ai-couchbase-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the Couchbase vector store. For this you need to add the `spring-ai-couchbase-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-couchbase-store</artifactId>
</dependency>
```

或者将其添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-couchbase-store'
}
```

创建一个 Couchbase `Cluster` bean。有关自定义 Cluster 实例配置的更深入信息，请阅读 [Couchbase 文档](https://docs.couchbase.com/java-sdk/current/hello-world/start-using-sdk.html)。

> [!quote]- 英文原文
> Create a Couchbase `Cluster` bean. Read the [Couchbase Documentation](https://docs.couchbase.com/java-sdk/current/hello-world/start-using-sdk.html) for more in-depth information about the configuration of a custom Cluster instance.

```java
@Bean
public Cluster cluster() {
    return Cluster.connect("couchbase://localhost", "username", "password");
}
```

然后使用构建器模式创建 `CouchbaseSearchVectorStore` bean：

> [!quote]- 英文原文
> and then create the `CouchbaseSearchVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore couchbaseSearchVectorStore(Cluster cluster,
                                              EmbeddingModel embeddingModel,
                                              Boolean initializeSchema) {
    return CouchbaseSearchVectorStore
            .builder(cluster, embeddingModel)
            .bucketName("test")
            .scopeName("test")
            .collectionName("test")
            .initializeSchema(initializeSchema)
            .build();
}

// This can be any EmbeddingModel implementation.
@Bean
public EmbeddingModel embeddingModel() {
    return OpenAiEmbeddingModel.builder()
            .options(OpenAiEmbeddingOptions.builder().apiKey(this.openaiKey).build())
            .build();
}
```

## 限制（Limitations）

> [!note] 说明
> 必须激活以下 Couchbase 服务：Data、Query、Index、Search。虽然 Data 和 Search 可能已经足够，但 Query 和 Index 是支持完整元数据过滤机制所必需的。

> [!quote]- 英文原文
> It is mandatory to have the following Couchbase services activated: Data, Query, Index, Search. While Data and Search could be enough, Query and Index are necessary to support the complete metadata filtering mechanism.

**来源**：[Couchbase](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/couchbase.html) · Spring AI 2.1.1 · 译于 2026-12-20
