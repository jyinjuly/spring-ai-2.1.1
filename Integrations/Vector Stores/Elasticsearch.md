---
title: Elasticsearch 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/elasticsearch.html
source_title: Elasticsearch
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Elasticsearch 向量存储（Elasticsearch）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 Elasticsearch 的 `VectorStore`，用于存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up the Elasticsearch `VectorStore` to store document embeddings and perform similarity searches.

[Elasticsearch](https://www.elastic.co/elasticsearch) 是一个基于 Apache Lucene 库的开源搜索与分析引擎。

> [!quote]- 英文原文
> [Elasticsearch](https://www.elastic.co/elasticsearch) is an open source search and analytics engine based on the Apache Lucene library.

## 前置条件（Prerequisites）

需要一个正在运行的 Elasticsearch 实例。以下选项可供选择：

- [Docker](https://hub.docker.com/_/elasticsearch/)

- [自托管 Elasticsearch](https://www.elastic.co/guide/en/elasticsearch/reference/current/install-elasticsearch.html#elasticsearch-install-packages)

- [Elastic Cloud](https://www.elastic.co/cloud/elasticsearch-service/signup?page=docs&placement=docs-body)

> [!quote]- 英文原文
> A running Elasticsearch instance. The following options are available:
>
> - [Docker](https://hub.docker.com/_/elasticsearch/)
>
> - [Self-Managed Elasticsearch](https://www.elastic.co/guide/en/elasticsearch/reference/current/install-elasticsearch.html#elasticsearch-install-packages)
>
> - [Elastic Cloud](https://www.elastic.co/cloud/elasticsearch-service/signup?page=docs&placement=docs-body)

## 自动配置（Auto-configuration）

Spring AI 为 Elasticsearch 向量存储提供了 Spring Boot 自动配置。要启用它，请将以下依赖项添加到项目的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Elasticsearch Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-elasticsearch</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-elasticsearch'
}
```

> [!tip] 提示
> 请参考[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> 请参考[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或 Snapshot 仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

向量存储实现可以为你初始化所需的 schema，但你必须显式启用：在合适的构造函数中指定 `initializeSchema` 布尔值，或在 `application.properties` 文件中设置 `…​initialize-schema=true`。你也可以选择不做初始化，而是使用 Elasticsearch 客户端手动创建索引；当索引需要高级映射或额外配置时，这样做会很有用。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor or by setting `…​initialize-schema=true` in the `application.properties` file. Alternatively you can opt-out the initialization and create the index manually using the Elasticsearch client, which can be useful if the index needs advanced mapping or additional configuration.

> [!note] 说明
> Schema 初始化需要显式启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值都是 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

请查看向量存储的[[Elasticsearch#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。自动配置会根据这些属性构建 `ElasticsearchVectorStoreOptions`，而不会使用 `ElasticsearchVectorStoreOptions` bean。若要在代码中设置这些选项，请按“手动配置”一节的说明定义你自己的 `ElasticsearchVectorStore` bean。

> [!quote]- 英文原文
> Please have a look at the list of [[Elasticsearch#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options. The auto-configuration builds the `ElasticsearchVectorStoreOptions` from these properties and does not use an `ElasticsearchVectorStoreOptions` bean. To set the options in code, define your own `ElasticsearchVectorStore` bean, as described in the Manual Configuration section.

此外，你还需要一个已配置的 `EmbeddingModel` bean。更多信息请参考 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在你可以在应用中自动注入 `ElasticsearchVectorStore`，将其作为向量存储使用。

> [!quote]- 英文原文
> Now you can auto-wire the `ElasticsearchVectorStore` as a vector store in your application.

```java
@Autowired VectorStore vectorStore;

// ...

List <Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Elasticsearch
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接 Elasticsearch 并使用 `ElasticsearchVectorStore`，你需要提供实例的访问凭据。可以通过 Spring Boot 的 `application.yml` 提供一个简单配置，如下所示：

> [!quote]- 英文原文
> To connect to Elasticsearch and use the `ElasticsearchVectorStore`, you need to provide access details for your instance. A simple configuration can either be provided via Spring Boot’s `application.yml`,

```yaml
spring:
  elasticsearch:
    uris: <elasticsearch instance URIs>
    username: <elasticsearch username>
    password: <elasticsearch password>
  ai:
    vectorstore:
      elasticsearch:
        initialize-schema: true
        index-name: custom-index
        dimensions: 1536
        similarity: cosine
```

以 `spring.elasticsearch.*` 开头的 Spring Boot 属性用于配置 Elasticsearch 客户端：

> [!quote]- 英文原文
> The Spring Boot properties starting with `spring.elasticsearch.*` are used to configure the Elasticsearch client:

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.elasticsearch.connection-timeout` | 与 Elasticsearch 通信时使用的连接超时时间。 | `1s` |
| `spring.elasticsearch.password` | 用于 Elasticsearch 身份验证的密码。 | - |
| `spring.elasticsearch.username` | 用于 Elasticsearch 身份验证的用户名。 | - |
| `spring.elasticsearch.uris` | 要使用的 Elasticsearch 实例的逗号分隔列表。 | `http://localhost:9200` |
| `spring.elasticsearch.path-prefix` | 添加到发往 Elasticsearch 的每个请求路径前面的前缀。 | - |
| `spring.elasticsearch.restclient.sniffer.delay-after-failure` | 失败后计划执行嗅探的延迟时间。 | `1m` |
| `spring.elasticsearch.restclient.sniffer.interval` | 连续两次普通嗅探执行之间的间隔。 | `5m` |
| `spring.elasticsearch.restclient.ssl.bundle` | SSL bundle 名称。 | - |
| `spring.elasticsearch.socket-keep-alive` | 是否在客户端与 Elasticsearch 之间启用 socket keep-alive。 | `false` |
| `spring.elasticsearch.socket-timeout` | 与 Elasticsearch 通信时使用的 socket 超时时间。 | `30s` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.elasticsearch.connection-timeout` | Connection timeout used when communicating with Elasticsearch. | `1s` |
> | `spring.elasticsearch.password` | Password for authentication with Elasticsearch. | - |
> | `spring.elasticsearch.username` | Username for authentication with Elasticsearch. | - |
> | `spring.elasticsearch.uris` | Comma-separated list of the Elasticsearch instances to use. | `http://localhost:9200` |
> | `spring.elasticsearch.path-prefix` | Prefix added to the path of every request sent to Elasticsearch. | - |
> | `spring.elasticsearch.restclient.sniffer.delay-after-failure` | Delay of a sniff execution scheduled after a failure. | `1m` |
> | `spring.elasticsearch.restclient.sniffer.interval` | Interval between consecutive ordinary sniff executions. | `5m` |
> | `spring.elasticsearch.restclient.ssl.bundle` | SSL bundle name. | - |
> | `spring.elasticsearch.socket-keep-alive` | Whether to enable socket keep alive between client and Elasticsearch. | `false` |
> | `spring.elasticsearch.socket-timeout` | Socket timeout used when communicating with Elasticsearch. | `30s` |

以 `spring.ai.vectorstore.elasticsearch.*` 开头的属性用于配置 `ElasticsearchVectorStore`：

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.elasticsearch.*` are used to configure the `ElasticsearchVectorStore`:

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.elasticsearch.initialize-schema` | 是否初始化所需的 schema | `false` |
| `spring.ai.vectorstore.elasticsearch.index-name` | 用于存储向量的索引名称 | `spring-ai-document-index` |
| `spring.ai.vectorstore.elasticsearch.dimensions` | 向量中的维度数量 | `1536` |
| `spring.ai.vectorstore.elasticsearch.similarity` | 要使用的相似度函数 | `cosine` |
| `spring.ai.vectorstore.elasticsearch.embedding-field-name` | 要对其执行搜索的向量字段名称 | `embedding` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.elasticsearch.initialize-schema` | Whether to initialize the required schema | `false` |
> | `spring.ai.vectorstore.elasticsearch.index-name` | The name of the index to store the vectors | `spring-ai-document-index` |
> | `spring.ai.vectorstore.elasticsearch.dimensions` | The number of dimensions in the vector | `1536` |
> | `spring.ai.vectorstore.elasticsearch.similarity` | The similarity function to use | `cosine` |
> | `spring.ai.vectorstore.elasticsearch.embedding-field-name` | The name of the vector field to search against | `embedding` |

以下相似度函数可供使用：

- `cosine` - 默认值，适用于大多数用例。度量向量之间的余弦相似度。

- `l2_norm` - 向量之间的欧几里得距离。值越小表示相似度越高。

- `dot_product` - 对归一化向量（例如 OpenAI embeddings）性能最佳。

> [!quote]- 英文原文
> The following similarity functions are available:
>
> - `cosine` - Default, suitable for most use cases. Measures cosine similarity between vectors.
>
> - `l2_norm` - Euclidean distance between vectors. Lower values indicate higher similarity.
>
> - `dot_product` - Best performance for normalized vectors (e.g., OpenAI embeddings).

关于每种函数的更多细节，请参阅 Elasticsearch 文档中有关[稠密向量](https://www.elastic.co/guide/en/elasticsearch/reference/master/dense-vector.html#dense-vector-params)的内容。

> [!quote]- 英文原文
> More details about each in the [Elasticsearch Documentation](https://www.elastic.co/guide/en/elasticsearch/reference/master/dense-vector.html#dense-vector-params) on dense vectors.

## 元数据过滤（Metadata Filtering）

你也可以在 Elasticsearch 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with Elasticsearch as well.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(SearchRequest.builder()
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
> 这些（可移植的）过滤表达式会自动转换为 Elasticsearch 专有的[查询字符串查询](https://www.elastic.co/guide/en/elasticsearch/reference/current/query-dsl-query-string-query.html)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into the proprietary Elasticsearch [Query string query](https://www.elastic.co/guide/en/elasticsearch/reference/current/query-dsl-query-string-query.html).

例如，下面这个可移植的过滤表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
author in ['john', 'jill'] && 'article_type' == 'blog'
```

会被转换为 Elasticsearch 专有的过滤格式：

> [!quote]- 英文原文
> is converted into the proprietary Elasticsearch filter format:

```text
metadata.author:("john" OR "jill") AND metadata.article_type:"blog"
```

## Upsert 支持（Upsert support）

`ElasticsearchVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以将文档与在别处计算好的嵌入一起写入，而不必让存储来为它们生成嵌入。再次写入相同的 id 会替换现有行，因此使用稳定 id 的重复运行不会产生重复项。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `ElasticsearchVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the existing row, so a re-run with stable ids does not create duplicates. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 Elasticsearch 向量存储。为此，需要将 `spring-ai-elasticsearch-store` 添加到你的项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the Elasticsearch vector store. For this you need to add the `spring-ai-elasticsearch-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-elasticsearch-store</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-elasticsearch-store'
}
```

创建一个 Elasticsearch `Rest5Client` bean。有关自定义 Rest5Client 配置的更深入信息，请阅读 [Elasticsearch 文档](https://www.elastic.co/guide/en/elasticsearch/client/java-api-client/current/java-rest-low-usage-initialization.html)。

> [!quote]- 英文原文
> Create an Elasticsearch `Rest5Client` bean. Read the [Elasticsearch Documentation](https://www.elastic.co/guide/en/elasticsearch/client/java-api-client/current/java-rest-low-usage-initialization.html) for more in-depth information about the configuration of a custom Rest5Client.

```java
// org.apache.hc.core5.http.HttpHost, org.apache.hc.core5.http.Header, org.apache.hc.core5.http.message.BasicHeader
@Bean
public Rest5Client restClient() {
    return Rest5Client.builder(new HttpHost("http", "<host>", 9200))
        .setDefaultHeaders(new Header[]{
            new BasicHeader("Authorization", "Basic <encoded username and password>")
        })
        .build();
}
```

然后使用构建器模式创建 `ElasticsearchVectorStore` bean：

> [!quote]- 英文原文
> Then create the `ElasticsearchVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(Rest5Client restClient, EmbeddingModel embeddingModel) {
    ElasticsearchVectorStoreOptions options = new ElasticsearchVectorStoreOptions();
    options.setIndexName("custom-index");    // Optional: defaults to "spring-ai-document-index"
    options.setSimilarity(SimilarityFunction.cosine); // Optional: defaults to cosine
    options.setDimensions(1536);             // Optional: defaults to model dimensions or 1536

    return ElasticsearchVectorStore.builder(restClient, embeddingModel)
        .options(options)                     // Optional: use custom options
        .initializeSchema(true)               // Optional: defaults to false
        .batchingStrategy(new TokenCountBatchingStrategy()) // Optional: defaults to TokenCountBatchingStrategy
        .build();
}

// This can be any EmbeddingModel implementation
@Bean
public EmbeddingModel embeddingModel() {
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

## 访问原生客户端（Accessing the Native Client）

Elasticsearch 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Elasticsearch 客户端（`ElasticsearchClient`）的访问：

> [!quote]- 英文原文
> The Elasticsearch Vector Store implementation provides access to the underlying native Elasticsearch client (`ElasticsearchClient`) through the `getNativeClient()` method:

```java
ElasticsearchVectorStore vectorStore = context.getBean(ElasticsearchVectorStore.class);
Optional<ElasticsearchClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    ElasticsearchClient client = nativeClient.get();
    // Use the native client for Elasticsearch-specific operations
}
```

原生客户端让你能够访问特定于 Elasticsearch 的功能和操作，这些功能和操作可能并未通过 `VectorStore` 接口公开。

> [!quote]- 英文原文
> The native client gives you access to Elasticsearch-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Elasticsearch 向量存储](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/elasticsearch.html) · Spring AI 2.1.1 · 译于 2026-12-20
