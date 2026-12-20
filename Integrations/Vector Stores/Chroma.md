---
title: Chroma 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/chroma.html
source_title: Chroma
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Chroma 向量存储（Chroma）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 Chroma VectorStore，以存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section will walk you through setting up the Chroma VectorStore to store document embeddings and perform similarity searches.

[Chroma](https://docs.trychroma.com/) 是开源的嵌入数据库。它为你提供存储文档嵌入、内容和元数据，并在这些嵌入中进行搜索（包括元数据过滤）的工具。

> [!quote]- 英文原文
> [Chroma](https://docs.trychroma.com/) is the open-source embedding database. It gives you the tools to store document embeddings, content, and metadata and to search through those embeddings, including metadata filtering.

## 前置条件（Prerequisites）

1. 可访问的 ChromaDB。它兼容 [Chroma Cloud](https://trychroma.com/signup)；附录中的[[Chroma#在本地运行 Chroma（Run Chroma Locally）|在本地搭建 ChromaDB]] 展示了如何用 Docker 容器在本地搭建数据库。

   - 对于 Chroma Cloud：你需要从 Chroma Cloud 仪表板获取 API 密钥、租户名和数据库名。

   - 对于本地 ChromaDB：除启动容器之外，无需额外配置。

2. 用于计算文档嵌入的 `EmbeddingModel` 实例。有多种可选方案：

   - 如有需要，为 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 提供 API 密钥，以生成由 `ChromaVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> 1. Access to ChromaDB. Compatible with [Chroma Cloud](https://trychroma.com/signup), or [[Chroma#在本地运行 Chroma（Run Chroma Locally）|setup local ChromaDB]] in the appendix shows how to set up a DB locally with a Docker container.
>
>    - For Chroma Cloud: You’ll need your API key, tenant name, and database name from your Chroma Cloud dashboard.
>    - For local ChromaDB: No additional configuration required beyond starting the container.
>
> 2. `EmbeddingModel` instance to compute the document embeddings. Several options are available:
>
>    - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `ChromaVectorStore`.

启动时，`ChromaVectorStore` 会查找它的 collection。将 `initialize-schema` 设为 `true` 时，如果租户、数据库和 collection 缺失，它就会创建它们。否则，缺少 collection 会导致启动失败。

> [!quote]- 英文原文
> On startup, the `ChromaVectorStore` looks up its collection. With `initialize-schema` set to `true`, it creates the tenant, the database and the collection when they are missing. Otherwise, a missing collection makes the startup fail.

## 自动配置（Auto-configuration）

Spring AI 为 Chroma 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Chroma Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-chroma</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-chroma'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或 Snapshot 仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

该向量存储实现可以为你初始化所需的模式，但你必须主动开启：在相应的构造函数中指定 `initializeSchema` 布尔值，或在 `application.properties` 文件中设置 `…initialize-schema=true`。

> [!quote]- 英文原文
> The vector store implementation can initialize the requisite schema for you, but you must opt-in by specifying the `initializeSchema` boolean in the appropriate constructor or by setting `…initialize-schema=true` in the `application.properties` file.

> [!note] 说明
> 模式初始化需要主动开启。`initialize-schema` 属性和 `initializeSchema` builder 选项的默认值均为 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

此外，你还需要一个已配置好的 `EmbeddingModel` Bean。更多信息请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

以下是所需 Bean 的示例：

> [!quote]- 英文原文
> Here is an example of the needed bean:

```java
@Bean
public EmbeddingModel embeddingModel() {
    // Can be any other EmbeddingModel implementation.
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(System.getenv("OPENAI_API_KEY")).build());
}
```

要连接到 Chroma，你需要提供实例的访问详情。可以通过 Spring Boot 的 *application.properties* 提供简单配置，

> [!quote]- 英文原文
> To connect to Chroma you need to provide access details for your instance. A simple configuration can either be provided via Spring Boot’s *application.properties*,

 ```properties
 # Chroma Vector Store connection properties
 spring.ai.vectorstore.chroma.client.host=<your Chroma instance host>  // for Chroma Cloud: api.trychroma.com
 spring.ai.vectorstore.chroma.client.port=<your Chroma instance port> // for Chroma Cloud: 443
 spring.ai.vectorstore.chroma.client.key-token=<your access token (if configure)> // for Chroma Cloud: use the API key
 spring.ai.vectorstore.chroma.client.username=<your username (if configure)>
 spring.ai.vectorstore.chroma.client.password=<your password (if configure)>

 # Chroma Vector Store tenant and database properties (required for Chroma Cloud)
 spring.ai.vectorstore.chroma.tenant-name=<your tenant name> // default: SpringAiTenant
 spring.ai.vectorstore.chroma.database-name=<your database name> // default: SpringAiDatabase

 # Chroma Vector Store collection properties
 spring.ai.vectorstore.chroma.initialize-schema=<true or false>
 spring.ai.vectorstore.chroma.collection-name=<your collection name>

 # Chroma Vector Store configuration properties

 # OpenAI API key if the OpenAI auto-configuration is used.
 spring.ai.openai.api-key=<OpenAI Api-key>
 ```

请查看该向量存储的[[Chroma#配置属性（Configuration properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Chroma#配置属性（Configuration properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

现在，你可以在应用中自动装配 Chroma 向量存储并使用它

> [!quote]- 英文原文
> Now you can auto-wire the Chroma Vector Store in your application and use it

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

你可以在 Spring Boot 配置中使用以下属性来自定义该向量存储。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.chroma.client.host` | 服务器连接主机 | [http://localhost](http://localhost) |
| `spring.ai.vectorstore.chroma.client.port` | 服务器连接端口 | `8000` |
| `spring.ai.vectorstore.chroma.client.key-token` | 访问令牌（如果已配置） | - |
| `spring.ai.vectorstore.chroma.client.username` | 访问用户名（如果已配置） | - |
| `spring.ai.vectorstore.chroma.client.password` | 访问密码（如果已配置） | - |
| `spring.ai.vectorstore.chroma.tenant-name` | 租户（Chroma Cloud 必填） | `SpringAiTenant` |
| `spring.ai.vectorstore.chroma.database-name` | 数据库名（Chroma Cloud 必填） | `SpringAiDatabase` |
| `spring.ai.vectorstore.chroma.collection-name` | collection 名称 | `SpringAiCollection` |
| `spring.ai.vectorstore.chroma.initialize-schema` | 是否初始化所需的模式（若不存在则创建租户/数据库/collection） | `false` |

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the vector store.
>
> | Property | Description | Default value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.chroma.client.host` | Server connection host | [http://localhost](http://localhost) |
> | `spring.ai.vectorstore.chroma.client.port` | Server connection port | `8000` |
> | `spring.ai.vectorstore.chroma.client.key-token` | Access token (if configured) | - |
> | `spring.ai.vectorstore.chroma.client.username` | Access username (if configured) | - |
> | `spring.ai.vectorstore.chroma.client.password` | Access password (if configured) | - |
> | `spring.ai.vectorstore.chroma.tenant-name` | Tenant (required for Chroma Cloud) | `SpringAiTenant` |
> | `spring.ai.vectorstore.chroma.database-name` | Database name (required for Chroma Cloud) | `SpringAiDatabase` |
> | `spring.ai.vectorstore.chroma.collection-name` | Collection name | `SpringAiCollection` |
> | `spring.ai.vectorstore.chroma.initialize-schema` | Whether to initialize the required schema (creates tenant/database/collection if they don’t exist) | `false` |

> [!note] 说明
> 对于使用静态 API 令牌认证保护的 ChromaDB，使用 `ChromaApi#withKeyToken(<Your Token Credentials>)` 方法设置凭据。示例可参阅 `TokenSecuredChromaWhereIT`。
>
> 对于使用基本认证保护的 ChromaDB，使用 `ChromaApi#withBasicAuthCredentials(<your user>, <your password>)` 方法设置凭据。示例可参阅 `BasicAuthChromaWhereIT`。

> [!quote]- 英文原文
> For ChromaDB secured with Static API Token Authentication use the `ChromaApi#withKeyToken(<Your Token Credentials>)` method to set your credentials. Check the `TokenSecuredChromaWhereIT` for an example.
>
> For ChromaDB secured with Basic Authentication use the `ChromaApi#withBasicAuthCredentials(<your user>, <your password>)` method to set your credentials. Check the `BasicAuthChromaWhereIT` for an example.

### Chroma Cloud 配置（Chroma Cloud Configuration）

对于 Chroma Cloud，你需要提供 Chroma Cloud 实例中的租户名和数据库名。以下是一个配置示例：

> [!quote]- 英文原文
> For Chroma Cloud, you need to provide the tenant and database names from your Chroma Cloud instance. Here’s an example configuration:

 ```properties
 # Chroma Cloud connection
 spring.ai.vectorstore.chroma.client.host=api.trychroma.com
 spring.ai.vectorstore.chroma.client.port=443
 spring.ai.vectorstore.chroma.client.key-token=<your-chroma-cloud-api-key>

 # Chroma Cloud tenant and database (required)
 spring.ai.vectorstore.chroma.tenant-name=<your-tenant-id>
 spring.ai.vectorstore.chroma.database-name=<your-database-name>

 # Collection configuration
 spring.ai.vectorstore.chroma.collection-name=my-collection
 spring.ai.vectorstore.chroma.initialize-schema=true
 ```

> [!note] 说明
> 对于 Chroma Cloud：
>
> - 主机应为 `api.trychroma.com`
>
> - 端口应为 `443`（HTTPS）
>
> - 必须通过 `key-token` 提供 API 密钥
>
> - 租户名和数据库名必须与你的 Chroma Cloud 配置一致
>
> - 设置 `initialize-schema=true`，以便在 collection 不存在时自动创建它（它不会重新创建已有的租户/数据库）

> [!quote]- 英文原文
> For Chroma Cloud: - The host should be `api.trychroma.com` - The port should be `443` (HTTPS) - You must provide your API key via `key-token` - The tenant and database names must match your Chroma Cloud configuration - Set `initialize-schema=true` to automatically create the collection if it doesn’t exist (it won’t recreate existing tenant/database)

## 元数据过滤（Metadata filtering）

你同样可以在 ChromaVector store 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with ChromaVector store as well.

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
> 这些（可移植的）过滤表达式会自动转换为 Chroma 专有的 `where` [过滤表达式](https://docs.trychroma.com/docs/querying-collections/metadata-filtering)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into the proprietary Chroma `where` [filter expressions](https://docs.trychroma.com/docs/querying-collections/metadata-filtering).

例如，这个可移植的过滤表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
author in ['john', 'jill'] && article_type == 'blog'
```

会被转换为 Chroma 专有的格式

> [!quote]- 英文原文
> is converted into the proprietary Chroma format

```json
{"$and":[
	{"author": {"$in": ["john", "jill"]}},
	{"article_type":{"$eq":"blog"}}]
}
```

## Upsert 支持（Upsert support）

`ChromaVectorStore` 实现了 `upsert(List<EmbeddedDocument>)`，因此你可以写入文档以及你在别处计算好的嵌入，而无需由该存储来生成嵌入。再次写入相同的 id 会替换已有文档，因此使用稳定 id 重跑不会产生重复项。Chroma 会依据它看到的第一个嵌入（无论是写入的还是用作搜索查询的）确定新 collection 的向量大小。该存储从 collection 中读取该大小，因此只能在第一次写入或搜索之后才能检查向量大小。请确保发送到空 collection 的第一个向量大小正确，因为 Chroma 会保留该大小，此后再拒绝其他大小。详情请参阅[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> `ChromaVectorStore` implements `upsert(List<EmbeddedDocument>)`, so you can write documents together with embeddings you computed elsewhere instead of having the store embed them. Writing the same id again replaces the existing document, so a re-run with stable ids does not create duplicates. Chroma fixes the vector size of a new collection from the first embedding it sees, whether written or used as a search query. The store reads that size from the collection, so it can check vector sizes only after that first write or search. Make sure the first vector sent to an empty collection has the right size, because Chroma keeps it and rejects other sizes afterwards. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]] for details.

Chroma 无法在一次写入中替换文档的元数据。该存储会先读取每个 id 已经存储的键，然后作为写入的一部分移除新元数据中未包含的键。如果两个写入者同时 upsert 同一个 id，则文本和嵌入以最后写入者为准，但另一个写入者添加的元数据键可能仍然保留。不同 id 的 upsert 不受影响。

> [!quote]- 英文原文
> Chroma cannot replace a document’s metadata in a single write. The store first reads the keys already stored for each id, then removes the ones the new metadata leaves out as part of the write. If two writers upsert the same id at the same time, the last write wins for the text and the embedding, but a metadata key added by the other writer can remain. Upserts of different ids are not affected.

## 手动配置（Manual Configuration）

如果你更愿意手动配置 Chroma 向量存储，可以在 Spring Boot 应用中创建一个 `ChromaVectorStore` Bean 来完成。

> [!quote]- 英文原文
> If you prefer to configure the Chroma Vector Store manually, you can do so by creating a `ChromaVectorStore` bean in your Spring Boot application.

将这些依赖添加到你的项目中：* Chroma VectorStore。

> [!quote]- 英文原文
> Add these dependencies to your project: * Chroma VectorStore.

```xml
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-chroma-store</artifactId>
</dependency>
```

- OpenAI：计算嵌入所必需。你也可以使用任何其他嵌入模型实现。

> [!quote]- 英文原文
> - OpenAI: Required for calculating embeddings. You can use any other embedding model implementation.

```xml
<dependency>
 <groupId>org.springframework.ai</groupId>
 <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 示例代码（Sample Code）

创建一个带有适当 ChromaDB 授权配置的 `RestClient.Builder` 实例，并用它创建 `ChromaApi` 实例：

> [!quote]- 英文原文
> Create a `RestClient.Builder` instance with proper ChromaDB authorization configurations and Use it to create a `ChromaApi` instance:

```java
@Bean
public RestClient.Builder builder() {
    return RestClient.builder().requestFactory(new SimpleClientHttpRequestFactory());
}


@Bean
public ChromaApi chromaApi(RestClient.Builder restClientBuilder) {
   return ChromaApi.builder()
       .baseUrl("http://localhost:8000")
       .restClientBuilder(restClientBuilder)
       .build();
}
```

通过将 Spring Boot OpenAI starter 添加到项目中来集成 OpenAI 的嵌入。它为你提供了一个 Embeddings 客户端的实现：

> [!quote]- 英文原文
> Integrate with OpenAI’s embeddings by adding the Spring Boot OpenAI starter to your project. This provides you with an implementation of the Embeddings client:

```java
@Bean
public VectorStore chromaVectorStore(EmbeddingModel embeddingModel, ChromaApi chromaApi) {
 return ChromaVectorStore.builder(chromaApi, embeddingModel)
    .tenantName("your-tenant-name") // default: SpringAiTenant
    .databaseName("your-database-name") // default: SpringAiDatabase
    .collectionName("TestCollection")
    .initializeSchema(true)
    .build();
}
```

在你的主要代码中，创建一些文档：

> [!quote]- 英文原文
> In your main code, create some documents:

```java
List<Document> documents = List.of(
 new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
 new Document("The World is Big and Salvation Lurks Around the Corner"),
 new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));
```

将这些文档添加到你的向量存储：

> [!quote]- 英文原文
> Add the documents to your vector store:

```java
vectorStore.add(documents);
```

最后，检索与查询相似的文档：

> [!quote]- 英文原文
> And finally, retrieve documents similar to a query:

```java
List<Document> results = vectorStore.similaritySearch("Spring");
```

如果一切顺利，你应该会检索到包含文本 "Spring AI rocks!!" 的文档。

> [!quote]- 英文原文
> If all goes well, you should retrieve the document containing the text "Spring AI rocks!!".

### 在本地运行 Chroma（Run Chroma Locally）

```shell
docker run -it --rm --name chroma -p 8000:8000 ghcr.io/chroma-core/chroma:1.0.0
```

这会在 [localhost:8000](http://localhost:8000) 启动一个 Chroma 服务器。`ChromaApi` 会调用它的 `/api/v2` 端点。

> [!quote]- 英文原文
> This starts a Chroma server at [localhost:8000](http://localhost:8000). The `ChromaApi` calls its `/api/v2` endpoints.

**来源**：[Chroma](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/chroma.html) · Spring AI 2.1.1 · 译于 2026-12-20
