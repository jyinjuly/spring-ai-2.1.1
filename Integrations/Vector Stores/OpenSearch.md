---
title: OpenSearch 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/opensearch.html
source_title: OpenSearch
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenSearch 向量存储（OpenSearch）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `OpenSearchVectorStore`，以存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up `OpenSearchVectorStore` to store document embeddings and perform similarity searches.

[OpenSearch](https://opensearch.org) 是一个开源的搜索与分析引擎，最初从 Elasticsearch 分叉而来，依据 Apache License 2.0 分发。它通过简化 AI 生成资产的集成与管理，增强了 AI 应用开发。OpenSearch 支持向量、词法与混合搜索能力，利用先进的向量数据库功能实现低延迟查询与相似度搜索，详见[向量数据库页面](https://opensearch.org/platform/search/vector-database.html)。

> [!quote]- 英文原文
> [OpenSearch](https://opensearch.org) is an open-source search and analytics engine originally forked from Elasticsearch, distributed under the Apache License 2.0. It enhances AI application development by simplifying the integration and management of AI-generated assets. OpenSearch supports vector, lexical, and hybrid search capabilities, leveraging advanced vector database functionalities to facilitate low-latency queries and similarity searches as detailed on the [vector database page](https://opensearch.org/platform/search/vector-database.html).

[OpenSearch k-NN](https://opensearch.org/docs/latest/search-plugins/knn/index/) 功能允许用户从大型数据集中查询向量嵌入。嵌入是数据对象（如文本、图像、音频或文档）的数值表示。嵌入可以存储在索引中，并使用各种相似度函数进行查询。

> [!quote]- 英文原文
> The [OpenSearch k-NN](https://opensearch.org/docs/latest/search-plugins/knn/index/) functionality allows users to query vector embeddings from large datasets. An embedding is a numerical representation of a data object, such as text, image, audio, or document. Embeddings can be stored in the index and queried using various similarity functions.

## 前置条件（Prerequisites）

- 一个正在运行的 OpenSearch 实例。以下选项可供选择：

  - [自托管 OpenSearch](https://opensearch.org/docs/latest/opensearch/install/index/)

  - [Amazon OpenSearch Service](https://docs.aws.amazon.com/opensearch-service/)

- 如有需要，还需要 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 的 API 密钥，用于生成由 `OpenSearchVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> - A running OpenSearch instance. The following options are available:
>
>   - [Self-Managed OpenSearch](https://opensearch.org/docs/latest/opensearch/install/index/)
>
>   - [Amazon OpenSearch Service](https://docs.aws.amazon.com/opensearch-service/)
>
> - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `OpenSearchVectorStore`.

## 自动配置（Auto-configuration）

Spring AI 为 OpenSearch 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenSearch Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-opensearch</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-opensearch'
}
```

> [!tip] 提示
> 请参考[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

该 starter 引入了 AWS SDK 模块 `apache-client`、`auth` 和 `regions`，因此 Amazon OpenSearch Service 配置默认处于启用状态。要连接到自管理的 OpenSearch 集群，请将其关闭并设置集群 URI：

> [!quote]- 英文原文
> The starter brings the AWS SDK modules `apache-client`, `auth` and `regions`, so the Amazon OpenSearch Service configuration is active by default. To connect to a self-managed OpenSearch cluster, turn it off and set the cluster URIs:

```properties
spring.ai.vectorstore.opensearch.aws.enabled=false
spring.ai.vectorstore.opensearch.uris=http://localhost:9200
```

如果不设置 `aws.enabled=false`，自动配置会根据 `aws.****` 属性构建 AWS 客户端，并忽略 `uris`、`username` 和 `password`。如果未设置 `aws.` 属性，应用将无法启动。

> [!quote]- 英文原文
> Without `aws.enabled=false`, the auto-configuration builds an AWS client from the `aws.****` properties and ignores `uris`, `username` and `password`. If the `aws.` properties are not set, the application fails to start.

> [!note] 说明
> `spring-ai-starter-vector-store-aws-opensearch` starter 只添加 AWS SDK 的 `apache-client` 模块，不包含 `auth` 和 `regions`。因此，它自身不会启用 Amazon OpenSearch Service 配置，存储会通过 `uris` 进行连接。若要使用 Amazon OpenSearch Service，请使用 `spring-ai-starter-vector-store-opensearch`，或者在 AWS starter 旁边添加 `software.amazon.awssdk:auth` 模块（它会引入 `regions`）。

> [!quote]- 英文原文
> The `spring-ai-starter-vector-store-aws-opensearch` starter adds only the AWS SDK `apache-client` module, without `auth` and `regions`. On its own, it therefore does not activate the Amazon OpenSearch Service configuration, and the store connects through `uris`. For Amazon OpenSearch Service, use `spring-ai-starter-vector-store-opensearch`, or add the `software.amazon.awssdk:auth` module (which brings `regions`) next to the AWS starter.

请查看向量存储的[[OpenSearch#配置属性（Configuration Properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[OpenSearch#配置属性（Configuration Properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

此外，你还需要一个已配置的 `EmbeddingModel` bean。更多信息请参考 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

现在你可以在应用中自动注入 `OpenSearchVectorStore`，将其作为向量存储使用：

> [!quote]- 英文原文
> Now you can auto-wire the `OpenSearchVectorStore` as a vector store in your application:

```java
@Autowired VectorStore vectorStore;

// ...

List<Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to OpenSearch
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 配置属性（Configuration Properties）

要连接 OpenSearch 并使用 `OpenSearchVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 `application.yml` 提供一份简单配置：

> [!quote]- 英文原文
> To connect to OpenSearch and use the `OpenSearchVectorStore`, you need to provide access details for your instance. A simple configuration can be provided via Spring Boot’s `application.yml`:

```yaml
spring:
  ai:
    vectorstore:
      opensearch:
        uris: <opensearch instance URIs>
        username: <opensearch username>
        password: <opensearch password>
        index-name: spring-ai-document-index
        initialize-schema: true
        similarity: cosinesimil
        read-timeout: <time to wait for response>
        connection-timeout: <time to wait until connection established>
        path-prefix: <custom path prefix>
        ssl-bundle: <name of SSL bundle>
        aws:  # Only for Amazon OpenSearch Service; set enabled: false for a self-managed cluster
          enabled: true
          domain-name: <optional domain name, prepended to the host>
          host: <aws opensearch host>
          service-name: <aws service name>
          access-key: <aws access key>
          secret-key: <aws secret key>
          region: <aws region>
```

以 `spring.ai.vectorstore.opensearch.*` 开头的属性用于配置 `OpenSearchVectorStore`：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.opensearch.uris` | OpenSearch 集群各端点的 URI | - |
| `spring.ai.vectorstore.opensearch.username` | 访问 OpenSearch 集群的用户名 | - |
| `spring.ai.vectorstore.opensearch.password` | 指定用户名对应的密码 | - |
| `spring.ai.vectorstore.opensearch.index-name` | 用于存储向量的索引名称 | `spring-ai-document-index` |
| `spring.ai.vectorstore.opensearch.initialize-schema` | 是否初始化所需的 schema | `false` |
| `spring.ai.vectorstore.opensearch.similarity` | 要使用的相似度函数（k-NN 空间类型）（`cosinesimil`、`l1`、`l2`、`linf`、`innerproduct`） | `cosinesimil` |
| `spring.ai.vectorstore.opensearch.use-approximate-knn` | 是否使用近似 k-NN 以加快搜索。若为 true，则使用基于 HNSW 的近似搜索；若为 false，则使用精确的暴力 k-NN。参见[近似 k-NN](https://opensearch.org/docs/latest/search-plugins/knn/approximate-knn/)和[精确 k-NN](https://opensearch.org/docs/latest/search-plugins/knn/knn-score-script/) | `false` |
| `spring.ai.vectorstore.opensearch.dimensions` | 用于校验、内置索引映射以及自定义映射中维度占位符的向量大小。未设置时，新的内置近似映射使用 1536；精确映射和自定义映射占位符使用嵌入模型的大小。自定义映射中硬编码的维度会保留。对于已有索引，未设置的大小会从其映射中读取。 | - |
| `spring.ai.vectorstore.opensearch.mapping-json` | 索引的自定义 JSON 映射。覆盖默认的映射生成。 | - |
| `spring.ai.vectorstore.opensearch.read-timeout` | 等待对端端点响应的时间。0 - 表示无限。 | - |
| `spring.ai.vectorstore.opensearch.connection-timeout` | 等待连接建立的时间。0 - 表示无限。 | - |
| `spring.ai.vectorstore.opensearch.path-prefix` | OpenSearch API 端点的路径前缀。当 OpenSearch 位于使用非根路径的反向代理之后时很有用。 | - |
| `spring.ai.vectorstore.opensearch.ssl-bundle` | 在需要 SSL 连接时使用的 SSL Bundle 名称 | - |
| `spring.ai.vectorstore.opensearch.aws.enabled` | 当类路径上存在 AWS SDK 时，是否使用 Amazon OpenSearch Service 客户端。对于自管理集群，请将其设置为 `false`。 | `true` |
| `spring.ai.vectorstore.opensearch.aws.domain-name` | 可选的域名。设置后，客户端连接到 `<domain-name>.<host>`。 | - |
| `spring.ai.vectorstore.opensearch.aws.host` | Amazon OpenSearch Service 端点的主机名 | - |
| `spring.ai.vectorstore.opensearch.aws.service-name` | 用于签署请求的 AWS 服务名称，例如托管域使用 `es`，OpenSearch Serverless 使用 `aoss` | - |
| `spring.ai.vectorstore.opensearch.aws.access-key` | AWS 访问密钥 | - |
| `spring.ai.vectorstore.opensearch.aws.secret-key` | AWS 密钥 | - |
| `spring.ai.vectorstore.opensearch.aws.region` | AWS 区域 | - |

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.opensearch.*` are used to configure the `OpenSearchVectorStore`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.opensearch.uris` | URIs of the OpenSearch cluster endpoints | - |
> | `spring.ai.vectorstore.opensearch.username` | Username for accessing the OpenSearch cluster | - |
> | `spring.ai.vectorstore.opensearch.password` | Password for the specified username | - |
> | `spring.ai.vectorstore.opensearch.index-name` | Name of the index to store vectors | `spring-ai-document-index` |
> | `spring.ai.vectorstore.opensearch.initialize-schema` | Whether to initialize the required schema | `false` |
> | `spring.ai.vectorstore.opensearch.similarity` | The similarity function (k-NN space type) to use (cosinesimil, l1, l2, linf, innerproduct) | `cosinesimil` |
> | `spring.ai.vectorstore.opensearch.use-approximate-knn` | Whether to use approximate k-NN for faster searches. If true, uses HNSW-based approximate search. If false, uses exact brute-force k-NN. See [Approximate k-NN](https://opensearch.org/docs/latest/search-plugins/knn/approximate-knn/) and [Exact k-NN](https://opensearch.org/docs/latest/search-plugins/knn/knn-score-script/) | `false` |
> | `spring.ai.vectorstore.opensearch.dimensions` | Vector size used for validation, built-in index mappings, and dimension placeholders in custom mappings. When unset, new built-in approximate mappings use 1536; exact mappings and custom-mapping placeholders use the embedding model’s size. A hard-coded dimension in a custom mapping is preserved. For an existing index, an unset size is read from its mapping. | - |
> | `spring.ai.vectorstore.opensearch.mapping-json` | Custom JSON mapping for the index. Overrides default mapping generation. | - |
> | `spring.ai.vectorstore.opensearch.read-timeout` | Time to wait for response from the opposite endpoint. 0 - infinity. | - |
> | `spring.ai.vectorstore.opensearch.connection-timeout` | Time to wait until connection established. 0 - infinity. | - |
> | `spring.ai.vectorstore.opensearch.path-prefix` | Path prefix for OpenSearch API endpoints. Useful when OpenSearch is behind a reverse proxy with a non-root path. | - |
> | `spring.ai.vectorstore.opensearch.ssl-bundle` | Name of the SSL Bundle to use in case of SSL connection | - |
> | `spring.ai.vectorstore.opensearch.aws.enabled` | Whether to use the Amazon OpenSearch Service client when the AWS SDK is on the classpath. Set it to `false` for a self-managed cluster. | `true` |
> | `spring.ai.vectorstore.opensearch.aws.domain-name` | Optional domain name. When set, the client connects to `<domain-name>.<host>`. | - |
> | `spring.ai.vectorstore.opensearch.aws.host` | Hostname of the Amazon OpenSearch Service endpoint | - |
> | `spring.ai.vectorstore.opensearch.aws.service-name` | AWS service name used to sign requests, for example `es` for a managed domain or `aoss` for OpenSearch Serverless | - |
> | `spring.ai.vectorstore.opensearch.aws.access-key` | AWS access key | - |
> | `spring.ai.vectorstore.opensearch.aws.secret-key` | AWS secret key | - |
> | `spring.ai.vectorstore.opensearch.aws.region` | AWS region | - |

> [!note] 说明
> 自动配置会创建一个 `OpenSearchClient`，由 `spring.ai.vectorstore.opensearch.aws.enabled` 决定使用哪一个。该属性只会被自动配置条件读取，因此它没有配置元数据，你的 IDE 也不会为它提供补全。
>
> - 如果类路径上存在 AWS SDK 的 `auth`、`regions` 和 `apache-client` 模块，且 `aws.enabled` 不为 `false`，则客户端会为 Amazon OpenSearch Service 签署请求，并使用 `aws.*` 属性。`spring-ai-starter-vector-store-opensearch` starter 会将这些模块放入类路径。
>
> - 如果 `aws.enabled` 为 `false`，或者缺少其中一个模块，则客户端会使用 `username`、`password` 和 `path-prefix` 连接到 `uris`。
>
> 在这两种情况下，`connection-timeout`、`read-timeout` 和 `ssl-bundle` 都适用。因此，当你使用 `spring-ai-starter-vector-store-opensearch` starter，或者因为其他服务而将 AWS SDK 放在类路径上时，自管理集群需要设置 `aws.enabled=false`。

> [!quote]- 英文原文
> The auto-configuration creates one `OpenSearchClient`, and `spring.ai.vectorstore.opensearch.aws.enabled` decides which one. The property is read only by the auto-configuration conditions, so it has no configuration metadata and your IDE does not complete it.
>
> - If the AWS SDK `auth`, `regions` and `apache-client` modules are on the classpath and `aws.enabled` is not `false`, the client signs requests for Amazon OpenSearch Service and uses the `aws.*` properties. The `spring-ai-starter-vector-store-opensearch` starter puts these modules on the classpath.
>
> - If `aws.enabled` is `false`, or one of these modules is missing, the client connects to `uris` with `username`, `password` and `path-prefix`.
>
> In both cases, `connection-timeout`, `read-timeout` and `ssl-bundle` apply. A self-managed cluster therefore needs `aws.enabled=false` when you use the `spring-ai-starter-vector-store-opensearch` starter, or when the AWS SDK is on the classpath for other services.

> [!note] 说明
> 当 OpenSearch 运行在采用非根路径的反向代理之后时，`path-prefix` 属性允许你指定自定义路径前缀。例如，如果你的 OpenSearch 实例通过 [`example.com/opensearch/`](https://example.com/opensearch/) 而不是 [`example.com/`](https://example.com/) 访问，则应设置 `path-prefix: /opensearch`。

> [!quote]- 英文原文
> The `path-prefix` property allows you to specify a custom path prefix when OpenSearch is running behind a reverse proxy that uses a non-root path. For example, if your OpenSearch instance is accessible at [`example.com/opensearch/`](https://example.com/opensearch/) instead of [`example.com/`](https://example.com/), you would set `path-prefix: /opensearch`.

可用的相似度函数如下：

- `cosinesimil` - 默认值，适用于大多数用例。度量向量之间的余弦相似度。

- `l1` - 向量之间的曼哈顿距离。

- `l2` - 向量之间的欧几里得距离。

- `linf` - 向量之间的切比雪夫距离。

> [!quote]- 英文原文
> The following similarity functions are available:
>
> - `cosinesimil` - Default, suitable for most use cases. Measures cosine similarity between vectors.
>
> - `l1` - Manhattan distance between vectors.
>
> - `l2` - Euclidean distance between vectors.
>
> - `linf` - Chebyshev distance between vectors.

## Upsert 支持（Upsert support）

`OpenSearchVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以写入文档以及你在别处计算好的嵌入，而不必让存储去生成嵌入。再次写入相同的 id 会替换现有文档，因此使用稳定 id 重新运行不会产生重复项。Upsert 需要 `manageDocumentIds` 为 `true`（默认值），因为关闭它时 OpenSearch 会生成自己的 id，无法按 id 替换文档。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `OpenSearchVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the existing document, so a re-run with stable ids does not create duplicates. Upsert needs `manageDocumentIds` to be `true`, the default, because with it off OpenSearch generates its own ids and cannot replace a document by id. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以手动配置 OpenSearch 向量存储。为此，你需要将 `spring-ai-opensearch-store` 添加到项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the OpenSearch vector store. For this you need to add the `spring-ai-opensearch-store` to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-opensearch-store</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-opensearch-store'
}
```

> [!tip] 提示
> 请参考[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

创建一个 OpenSearch 客户端 bean：

> [!quote]- 英文原文
> Create an OpenSearch client bean:

```java
// org.apache.hc.core5.http.HttpHost
// org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder
@Bean
public OpenSearchClient openSearchClient() throws URISyntaxException {
    HttpHost host = HttpHost.create("http://localhost:9200");
    OpenSearchTransport transport = ApacheHttpClient5TransportBuilder.builder(host).build();
    return new OpenSearchClient(transport);
}
```

然后使用构建器模式创建 `OpenSearchVectorStore` bean：

> [!quote]- 英文原文
> Then create the `OpenSearchVectorStore` bean using the builder pattern:

```java
@Bean
public VectorStore vectorStore(OpenSearchClient openSearchClient, EmbeddingModel embeddingModel) {
    return OpenSearchVectorStore.builder(openSearchClient, embeddingModel)
        .index("custom-index")                // Optional: defaults to "spring-ai-document-index"
        .similarityFunction("l2")             // Optional: defaults to "cosinesimil"
        .useApproximateKnn(true)              // Optional: defaults to false (exact k-NN)
        .dimensions(1536)                     // Optional: explicit vector size, see the defaults above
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

### 自定义映射（Custom Mappings）

通过 `mappingJson` 或 `spring.ai.vectorstore.opensearch.mapping-json` 设置的自定义映射仅在存储创建索引时使用；它不会修改已有索引。映射中固定的大小（例如 `"dimension": 4`）会创建一个接受四维向量的字段。如果你还配置了 `dimensions`，请将其设为相同的值：它控制校验，但不会重写映射中固定的大小。若要让存储填入大小，请写入 `"dimension": %s`，它会被替换为配置的 `dimensions`；如果未配置，则使用嵌入模型的大小。若要在不调用嵌入模型的情况下创建索引，请显式配置 `dimensions`。

> [!quote]- 英文原文
> A custom mapping, set with `mappingJson` or `spring.ai.vectorstore.opensearch.mapping-json`, is used only when the store creates the index; it does not change an existing index. A fixed size in the mapping, such as `"dimension": 4`, creates a field that accepts four-dimensional vectors. If you also configure `dimensions`, set it to the same value: it controls validation but does not rewrite a fixed size in the mapping. To have the store fill in the size, write `"dimension": %s`, which becomes the configured `dimensions`, or the embedding model’s size when none is configured. To create the index without calling the embedding model, configure `dimensions` explicitly.

## 元数据过滤（Metadata Filtering）

你也可以在 OpenSearch 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with OpenSearch as well.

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
> 这些（可移植的）过滤器表达式会自动转换为 OpenSearch 专有的[查询字符串查询](https://opensearch.org/docs/latest/query-dsl/full-text/query-string/)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into the proprietary OpenSearch [Query string query](https://opensearch.org/docs/latest/query-dsl/full-text/query-string/).

例如，下面这个可移植的过滤器表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
author in ['john', 'jill'] && 'article_type' == 'blog'
```

会被转换为 OpenSearch 专有的过滤器格式：

> [!quote]- 英文原文
> is converted into the proprietary OpenSearch filter format:

```text
metadata.author:(john OR jill) AND metadata.article_type:blog
```

## 访问原生客户端（Accessing the Native Client）

OpenSearch 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 OpenSearch 客户端（`OpenSearchClient`）的访问：

> [!quote]- 英文原文
> The OpenSearch Vector Store implementation provides access to the underlying native OpenSearch client (`OpenSearchClient`) through the `getNativeClient()` method:

```java
OpenSearchVectorStore vectorStore = context.getBean(OpenSearchVectorStore.class);
Optional<OpenSearchClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    OpenSearchClient client = nativeClient.get();
    // Use the native client for OpenSearch-specific operations
}
```

原生客户端让你能够访问可能未通过 `VectorStore` 接口公开的 OpenSearch 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to OpenSearch-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[OpenSearch](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/opensearch.html) · Spring AI 2.1.1 · 译于 2026-12-20
