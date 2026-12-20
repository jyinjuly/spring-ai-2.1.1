---
title: Milvus 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/milvus.html
source_title: Milvus
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Milvus 向量存储（Milvus）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Milvus](https://milvus.io/) 是一个开源向量数据库，在数据科学和机器学习领域备受关注。它的一大突出特点是对向量索引和查询的强大支持。Milvus 采用最先进的前沿算法来加速搜索过程，使其在检索相似向量时效率极高，即使处理大规模数据集也是如此。

> [!quote]- 英文原文
> [Milvus](https://milvus.io/) is an open-source vector database that has garnered significant attention in the fields of data science and machine learning. One of its standout features lies in its robust support for vector indexing and querying. Milvus employs state-of-the-art, cutting-edge algorithms to accelerate the search process, making it exceptionally efficient at retrieving similar vectors, even when handling extensive datasets.

## 前提条件（Prerequisites）

- 一个正在运行的 Milvus 实例。以下选项可供选择：

  - [Milvus Standalone](https://milvus.io/docs/install_standalone-docker.md)：Docker、Operator、Helm、DEB/RPM、Docker Compose。

  - [Milvus Cluster](https://milvus.io/docs/install_cluster-milvusoperator.md)：Operator、Helm。

- 如有需要，为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API 密钥，用于生成由 `MilvusVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> - A running Milvus instance. The following options are available:
>
>   - [Milvus Standalone](https://milvus.io/docs/install_standalone-docker.md): Docker, Operator, Helm,DEB/RPM, Docker Compose.
>
>   - [Milvus Cluster](https://milvus.io/docs/install_cluster-milvusoperator.md): Operator, Helm.
>
> - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `MilvusVectorStore`.

## 依赖项（Dependencies）

然后，将 Milvus VectorStore 的 Boot starter 依赖项添加到项目中：

> [!quote]- 英文原文
> Then add the Milvus VectorStore boot starter dependency to your project:

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-starter-vector-store-milvus</artifactId>
</dependency>
```

或者将其添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-milvus'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将 Maven Central 和/或快照仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

向量存储实现可以为你初始化所需的模式，但你必须主动启用：在合适的构造函数中指定 `initializeSchema` 布尔值，或在 `application.properties` 文件中设置 `…initialize-schema=true`。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor or by setting `…initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> 模式初始化需要主动启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

向量存储还需要一个 `EmbeddingModel` 实例来计算文档的嵌入。你可以从可用的 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel 实现]]中选择一个。

> [!quote]- 英文原文
> The Vector Store, also requires an `EmbeddingModel` instance to calculate embeddings for the documents. You can pick one of the available [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel Implementations]].

要连接并配置 `MilvusVectorStore`，你需要提供实例的访问详细信息。可以通过 Spring Boot 的 `application.yml` 提供简单配置：

> [!quote]- 英文原文
> To connect to and configure the `MilvusVectorStore`, you need to provide access details for your instance. A simple configuration can either be provided via Spring Boot’s `application.yml`

```
spring:
	ai:
		vectorstore:
			milvus:
				client:
					host: "localhost"
					port: 19530
					username: "root"
					password: "milvus"
				databaseName: "default"
				collectionName: "vector_store"
				embeddingDimension: 1536
				indexType: IVF_FLAT
				metricType: COSINE
```

> [!tip] 提示
> 查阅[[Milvus#Milvus 向量存储属性（Milvus VectorStore properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Check the list of [[Milvus#Milvus 向量存储属性（Milvus VectorStore properties）|configuration parameters]] to learn about the default values and configuration options.

现在，你可以在应用中自动装配 Milvus 向量存储并使用它。

> [!quote]- 英文原文
> Now you can Auto-wire the Milvus Vector Store in your application and use it

```java
@Autowired VectorStore vectorStore;

// ...

List <Document> documents = List.of(
    new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
    new Document("The World is Big and Salvation Lurks Around the Corner"),
    new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to Milvus Vector Store
vectorStore.add(documents);

// Retrieve documents similar to a query
List<Document> results = this.vectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
```

### 手动配置（Manual Configuration）

你可以不使用 Spring Boot 自动配置，而是手动配置 `MilvusVectorStore`。请将以下依赖项添加到你的项目中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can manually configure the `MilvusVectorStore`. To add the following dependencies to your project:

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-milvus-store</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

要在应用中配置 `MilvusVectorStore`，可以使用以下设置：

> [!quote]- 英文原文
> To configure MilvusVectorStore in your application, you can use the following setup:

```java
	@Bean
	public VectorStore vectorStore(MilvusServiceClient milvusClient, EmbeddingModel embeddingModel) {
		return MilvusVectorStore.builder(milvusClient, embeddingModel)
				.collectionName("test_vector_store")
				.databaseName("default")
				.indexType(IndexType.IVF_FLAT)
				.metricType(MetricType.COSINE)
				.batchingStrategy(new TokenCountBatchingStrategy())
				.initializeSchema(true)
				.build();
	}

	@Bean
	public MilvusServiceClient milvusClient() {
		return new MilvusServiceClient(ConnectParam.newBuilder()
			.withAuthorization("minioadmin", "minioadmin")
			.withUri(milvusContainer.getEndpoint())
			.build());
	}
```

## 元数据过滤（Metadata filtering）

你可以在 Milvus 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with the Milvus store.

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

或使用 `Filter.Expression` DSL 以编程方式实现：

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
> 这些过滤表达式会被转换为等价的 Milvus 过滤器。

> [!quote]- 英文原文
> These filter expressions are converted into the equivalent Milvus filters.

> [!note] 说明
> 从搜索结果读回元数据时，数值会使用 Gson 反序列化。整数值会以 `Long` 返回，小数值会以 `Double` 返回。如果代码将整数元数据字段直接强制转换为 `Double`，应改为使用 `Long` 或超类型 `Number`。

> [!quote]- 英文原文
> When reading back metadata from search results, numeric values are deserialized using Gson. Integer values are returned as `Long` and decimal values as `Double`. Code that casts integer metadata fields directly to `Double` should be updated to use `Long` or the `Number` supertype instead.

## 使用 MilvusSearchRequest（Using MilvusSearchRequest）

`MilvusSearchRequest` 继承自 `SearchRequest`，允许你使用 Milvus 特有的搜索参数，例如原生表达式和搜索参数 JSON。

> [!quote]- 英文原文
> MilvusSearchRequest extends SearchRequest, allowing you to use Milvus-specific search parameters such as native expressions and search parameter JSON.

```java
MilvusSearchRequest request = MilvusSearchRequest.milvusBuilder()
    .query("sample query")
    .topK(5)
    .similarityThreshold(0.7)
    .nativeExpression("metadata[\"age\"] > 30") // Overrides filterExpression if both are set
    .filterExpression("age <= 30") // Ignored if nativeExpression is set
    .searchParamsJson("{\"nprobe\":128}")
    .build();
List results = vectorStore.similaritySearch(request);
```

这样，在使用 Milvus 特有的搜索功能时便具有更大的灵活性。

> [!quote]- 英文原文
> This allows greater flexibility when using Milvus-specific search features.

## nativeExpression 与 searchParamsJson 在 MilvusSearchRequest 中的重要性（Importance of nativeExpression and searchParamsJson in MilvusSearchRequest）

这两个参数可提高 Milvus 的搜索精度，并确保最佳的查询性能：

> [!quote]- 英文原文
> These two parameters enhance Milvus search precision and ensure optimal query performance:

**nativeExpression**：使用 Milvus 的原生过滤表达式来提供额外的过滤能力。[Milvus 过滤](https://milvus.io/docs/boolean.md)

> [!quote]- 英文原文
> **nativeExpression**: Enables additional filtering capabilities using Milvus' native filtering expressions. [Milvus Filtering](https://milvus.io/docs/boolean.md)

示例：

> [!quote]- 英文原文
> Example:

```java
MilvusSearchRequest request = MilvusSearchRequest.milvusBuilder()
    .query("sample query")
    .topK(5)
    .nativeExpression("metadata['category'] == 'science'")
    .build();
```

**searchParamsJson**：在使用 Milvus 的默认索引 IVF_FLAT 时，它对于调整搜索行为至关重要。[Milvus 向量索引](https://milvus.io/docs/index.md?tab=floating)

> [!quote]- 英文原文
> **searchParamsJson**: Essential for tuning search behavior when using IVF_FLAT, Milvus' default index. [Milvus Vector Index](https://milvus.io/docs/index.md?tab=floating)

默认情况下，`IVF_FLAT` 需要设置 `nprobe` 才能获得准确结果。如果未指定，`nprobe` 默认为 `1`，这可能导致召回率偏低，甚至搜索不到任何结果。

> [!quote]- 英文原文
> By default, `IVF_FLAT` requires `nprobe` to be set for accurate results. If not specified, `nprobe` defaults to `1`, which can lead to poor recall or even zero search results.

示例：

> [!quote]- 英文原文
> Example:

```java
MilvusSearchRequest request = MilvusSearchRequest.milvusBuilder()
    .query("sample query")
    .topK(5)
    .searchParamsJson("{\"nprobe\":128}")
    .build();
```

使用 `nativeExpression` 可确保实现高级过滤，而 `searchParamsJson` 可避免因默认 `nprobe` 值过低而导致的无效搜索。

> [!quote]- 英文原文
> Using `nativeExpression` ensures advanced filtering, while `searchParamsJson` prevents ineffective searches caused by a low default `nprobe` value.

## Milvus 向量存储属性（Milvus VectorStore properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 Milvus 向量存储。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.vectorstore.milvus.database-name | 要使用的 Milvus 数据库名称。 | default |
| spring.ai.vectorstore.milvus.collection-name | 用于存储向量的 Milvus 集合名称。 | vector_store |
| spring.ai.vectorstore.milvus.partition-name | 用于限定插入、删除和搜索操作范围的现有 Milvus 分区名称。未设置或为空时，使用 Milvus 的默认行为。 | - |
| spring.ai.vectorstore.milvus.initialize-schema | 是否初始化 Milvus 后端。 | false |
| spring.ai.vectorstore.milvus.embedding-dimension | 要存储在 Milvus 集合中的向量维度。 | 1536 |
| spring.ai.vectorstore.milvus.index-type | 要为 Milvus 集合创建的索引类型。 | IVF_FLAT |
| spring.ai.vectorstore.milvus.metric-type | 要用于 Milvus 集合的度量类型。 | COSINE |
| spring.ai.vectorstore.milvus.index-parameters | 要用于 Milvus 集合的索引参数。 | {"nlist":1024} |
| spring.ai.vectorstore.milvus.id-field-name | 集合的 ID 字段名称。 | doc_id |
| spring.ai.vectorstore.milvus.auto-id | 指示 ID 字段是否使用自动 ID 的布尔标志。 | false |
| spring.ai.vectorstore.milvus.content-field-name | 集合的内容字段名称。 | content |
| spring.ai.vectorstore.milvus.metadata-field-name | 集合的元数据字段名称。 | metadata |
| spring.ai.vectorstore.milvus.embedding-field-name | 集合的嵌入字段名称。 | embedding |
| spring.ai.vectorstore.milvus.client.host | 主机名称或地址。 | localhost |
| spring.ai.vectorstore.milvus.client.port | 连接端口。 | 19530 |
| spring.ai.vectorstore.milvus.client.uri | Milvus 实例的 URI。 | - |
| spring.ai.vectorstore.milvus.client.token | 用作身份标识和身份验证密钥的令牌。 | - |
| spring.ai.vectorstore.milvus.client.connect-timeout-ms | 客户端通道的连接超时值。超时值必须大于零。 | 10000 |
| spring.ai.vectorstore.milvus.client.keep-alive-time-ms | 客户端通道的保活时间值。保活值必须大于零。 | 55000 |
| spring.ai.vectorstore.milvus.client.keep-alive-timeout-ms | 客户端通道的保活超时值。超时值必须大于零。 | 20000 |
| spring.ai.vectorstore.milvus.client.rpc-deadline-ms | 愿意等待服务器回复的截止时间。设置截止时间后，当遇到由网络波动导致的快速 RPC 失败时，客户端会等待。截止时间的值必须大于或等于零。 | 0 |
| spring.ai.vectorstore.milvus.client.client-key-path | 用于 TLS 双向认证的 client.key 路径，仅在 "secure" 为 true 时生效。 | - |
| spring.ai.vectorstore.milvus.client.client-pem-path | 用于 TLS 双向认证的 client.pem 路径，仅在 "secure" 为 true 时生效。 | - |
| spring.ai.vectorstore.milvus.client.ca-pem-path | 用于 TLS 双向认证的 ca.pem 路径，仅在 "secure" 为 true 时生效。 | - |
| spring.ai.vectorstore.milvus.client.server-pem-path | 用于 TLS 单向认证的 server.pem 路径，仅在 "secure" 为 true 时生效。 | - |
| spring.ai.vectorstore.milvus.client.server-name | 设置用于 SSL 主机名检查的目标名称覆盖值，仅在 "secure" 为 True 时生效。注意：此值会传递给 grpc.ssl_target_name_override。 | - |
| spring.ai.vectorstore.milvus.client.secure | 为此连接启用安全授权，设置为 True 可启用 TLS。 | false |
| spring.ai.vectorstore.milvus.client.idle-timeout-ms | 客户端通道的空闲超时值。超时值必须大于零。 | 24h |
| spring.ai.vectorstore.milvus.client.username | 此连接的用户名和密码。 | root |
| spring.ai.vectorstore.milvus.client.password | 此连接的密码。 | milvus |

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the Milvus vector store.
>
> | Property | Description | Default value |
> | --- | --- | --- |
> | spring.ai.vectorstore.milvus.database-name | The name of the Milvus database to use. | default |
> | spring.ai.vectorstore.milvus.collection-name | Milvus collection name to store the vectors | vector_store |
> | spring.ai.vectorstore.milvus.partition-name | Existing Milvus partition name used to scope insert, delete, and search operations. When unset or blank, Milvus default behavior is used. | - |
> | spring.ai.vectorstore.milvus.initialize-schema | whether to initialize Milvus' backend | false |
> | spring.ai.vectorstore.milvus.embedding-dimension | The dimension of the vectors to be stored in the Milvus collection. | 1536 |
> | spring.ai.vectorstore.milvus.index-type | The type of the index to be created for the Milvus collection. | IVF_FLAT |
> | spring.ai.vectorstore.milvus.metric-type | The metric type to be used for the Milvus collection. | COSINE |
> | spring.ai.vectorstore.milvus.index-parameters | The index parameters to be used for the Milvus collection. | {"nlist":1024} |
> | spring.ai.vectorstore.milvus.id-field-name | The ID field name for the collection | doc_id |
> | spring.ai.vectorstore.milvus.auto-id | Boolean flag to indicate if the auto-id is used for the ID field | false |
> | spring.ai.vectorstore.milvus.content-field-name | The content field name for the collection | content |
> | spring.ai.vectorstore.milvus.metadata-field-name | The metadata field name for the collection | metadata |
> | spring.ai.vectorstore.milvus.embedding-field-name | The embedding field name for the collection | embedding |
> | spring.ai.vectorstore.milvus.client.host | The name or address of the host. | localhost |
> | spring.ai.vectorstore.milvus.client.port | The connection port. | 19530 |
> | spring.ai.vectorstore.milvus.client.uri | The uri of Milvus instance | - |
> | spring.ai.vectorstore.milvus.client.token | Token serving as the key for identification and authentication purposes. | - |
> | spring.ai.vectorstore.milvus.client.connect-timeout-ms | Connection timeout value of client channel. The timeout value must be greater than zero . | 10000 |
> | spring.ai.vectorstore.milvus.client.keep-alive-time-ms | Keep-alive time value of client channel. The keep-alive value must be greater than zero. | 55000 |
> | spring.ai.vectorstore.milvus.client.keep-alive-timeout-ms | The keep-alive timeout value of client channel. The timeout value must be greater than zero. | 20000 |
> | spring.ai.vectorstore.milvus.client.rpc-deadline-ms | Deadline for how long you are willing to wait for a reply from the server. With a deadline setting, the client will wait when encounter fast RPC fail caused by network fluctuations. The deadline value must be larger than or equal to zero. | 0 |
> | spring.ai.vectorstore.milvus.client.client-key-path | The client.key path for tls two-way authentication, only takes effect when "secure" is true | - |
> | spring.ai.vectorstore.milvus.client.client-pem-path | The client.pem path for tls two-way authentication, only takes effect when "secure" is true | - |
> | spring.ai.vectorstore.milvus.client.ca-pem-path | The ca.pem path for tls two-way authentication, only takes effect when "secure" is true | - |
> | spring.ai.vectorstore.milvus.client.server-pem-path | server.pem path for tls one-way authentication, only takes effect when "secure" is true. | - |
> | spring.ai.vectorstore.milvus.client.server-name | Sets the target name override for SSL host name checking, only takes effect when "secure" is True. Note: this value is passed to grpc.ssl_target_name_override | - |
> | spring.ai.vectorstore.milvus.client.secure | Secure the authorization for this connection, set to True to enable TLS. | false |
> | spring.ai.vectorstore.milvus.client.idle-timeout-ms | Idle timeout value of client channel. The timeout value must be larger than zero. | 24h |
> | spring.ai.vectorstore.milvus.client.username | The username and password for this connection. | root |
> | spring.ai.vectorstore.milvus.client.password | The password for this connection. | milvus |

## 启动 Milvus 存储（Starting Milvus Store）

要在本地运行 Milvus，请遵循 Milvus 文档中的[使用 Docker Compose 运行 Milvus](https://milvus.io/docs/install_standalone-docker-compose.md)指南。随后 Milvus 会监听端口 `19530`，这也是 `spring.ai.vectorstore.milvus.client.port` 的默认值。

> [!quote]- 英文原文
> To run Milvus locally, follow the [Run Milvus with Docker Compose](https://milvus.io/docs/install_standalone-docker-compose.md) guide in the Milvus documentation. Milvus then listens on port `19530`, which is the default of `spring.ai.vectorstore.milvus.client.port`.

## 故障排查（Troubleshooting）

如果 Docker 报告资源不足，请执行：

> [!quote]- 英文原文
> If Docker complains about resources, then execute:

```bash
docker system prune --all --force --volumes
```

## 访问原生客户端（Accessing the Native Client）

Milvus 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Milvus 客户端（`MilvusServiceClient`）的访问：

> [!quote]- 英文原文
> The Milvus Vector Store implementation provides access to the underlying native Milvus client (`MilvusServiceClient`) through the `getNativeClient()` method:

```java
MilvusVectorStore vectorStore = context.getBean(MilvusVectorStore.class);
Optional<MilvusServiceClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    MilvusServiceClient client = nativeClient.get();
    // Use the native client for Milvus-specific operations
}
```

原生客户端让你可以访问 `VectorStore` 接口可能未暴露的 Milvus 特有功能与操作。

> [!quote]- 英文原文
> The native client gives you access to Milvus-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Milvus](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/milvus.html) · Spring AI 2.1.1 · 译于 2026-12-20
