---
title: Weaviate 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/weaviate.html
source_title: Weaviate
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Weaviate 向量存储（Weaviate）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 Weaviate VectorStore，以存储文档嵌入并执行相似性搜索。

> [!quote]- 英文原文
> This section walks you through setting up the Weaviate VectorStore to store document embeddings and perform similarity searches.

[Weaviate](https://weaviate.io/) 是一个开源向量数据库，让你可以存储数据对象以及来自你喜爱的 ML 模型的向量嵌入，并无缝扩展至数十亿个数据对象。它提供工具来存储文档嵌入、内容和元数据，并搜索这些嵌入，包括元数据过滤。

> [!quote]- 英文原文
> [Weaviate](https://weaviate.io/) is an open-source vector database that allows you to store data objects and vector embeddings from your favorite ML-models and scale seamlessly into billions of data objects. It provides tools to store document embeddings, content, and metadata and to search through those embeddings, including metadata filtering.

## 前提条件（Prerequisites）

- 一个正在运行的 Weaviate 实例。以下选项可供使用：

  - [Weaviate Cloud Service](https://console.weaviate.cloud/)（需要创建账户和 API 密钥）

  - [Docker container](https://weaviate.io/developers/weaviate/installation/docker)

- 如果需要，还需提供 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 的 API 密钥，用于生成由 `WeaviateVectorStore` 存储的嵌入。

> [!quote]- 英文原文
> - A running Weaviate instance. The following options are available:
>
>   - [Weaviate Cloud Service](https://console.weaviate.cloud/) (requires account creation and API key)
>
>   - [Docker container](https://weaviate.io/developers/weaviate/installation/docker)
>
> - If required, an API key for the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] to generate the embeddings stored by the `WeaviateVectorStore`.

## 依赖（Dependencies）

将 Weaviate 向量存储依赖添加到项目中：

> [!quote]- 英文原文
> Add the Weaviate Vector Store dependency to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-weaviate-store</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-weaviate-store'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 配置（Configuration）

要连接 Weaviate 并使用 `WeaviateVectorStore`，你需要提供实例的访问详情。可以通过 Spring Boot 的 *application.properties* 提供配置：

> [!quote]- 英文原文
> To connect to Weaviate and use the `WeaviateVectorStore`, you need to provide access details for your instance. Configuration can be provided via Spring Boot’s *application.properties*:

 ```properties
 spring.ai.vectorstore.weaviate.host=<host_of_your_weaviate_instance>
 spring.ai.vectorstore.weaviate.scheme=<http_or_https>
 spring.ai.vectorstore.weaviate.api-key=<your_api_key>
 # API key if needed, e.g. OpenAI
 spring.ai.openai.api-key=<api-key>
 ```

如果你更愿意用环境变量来保存 API 密钥之类的敏感信息，有多种选择：

> [!quote]- 英文原文
> If you prefer to use environment variables for sensitive information like API keys, you have multiple options:

### 选项 1：使用 Spring 表达式语言（SpEL）（Option 1: Using Spring Expression Language (SpEL)）

你可以使用自定义的环境变量名称，并在应用配置中引用它们：

> [!quote]- 英文原文
> You can use custom environment variable names and reference them in your application configuration:

 ```yaml
 # In application.yml
 spring:
   ai:
     vectorstore:
       weaviate:
         host: ${WEAVIATE_HOST}
         scheme: ${WEAVIATE_SCHEME}
         api-key: ${WEAVIATE_API_KEY}
     openai:
       api-key: ${OPENAI_API_KEY}
 ```

 ```bash
 # In your environment or .env file
 export WEAVIATE_HOST=<host_of_your_weaviate_instance>
 export WEAVIATE_SCHEME=<http_or_https>
 export WEAVIATE_API_KEY=<your_api_key>
 export OPENAI_API_KEY=<api-key>
 ```

### 选项 2：以编程方式访问环境变量（Option 2: Accessing Environment Variables Programmatically）

或者，你也可以在 Java 代码中访问环境变量：

> [!quote]- 英文原文
> Alternatively, you can access environment variables in your Java code:

```java
String weaviateApiKey = System.getenv("WEAVIATE_API_KEY");
String openAiApiKey = System.getenv("OPENAI_API_KEY");
```

> [!note] 说明
> 如果你选择创建一个 shell 脚本管理环境变量，请务必在启动应用之前通过“source”该文件来运行它，即 `source <your_script_name>.sh`。

> [!quote]- 英文原文
> If you choose to create a shell script to manage your environment variables, be sure to run it prior to starting your application by "sourcing" the file, i.e. `source <your_script_name>.sh`.

## 自动配置（Auto-configuration）

Spring AI 为 Weaviate 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Weaviate Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-weaviate</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-weaviate'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

请查看向量存储的[[Weaviate#WeaviateVectorStore 属性（WeaviateVectorStore properties）|配置参数]]列表，了解默认值和配置选项。

> [!quote]- 英文原文
> Please have a look at the list of [[Weaviate#WeaviateVectorStore 属性（WeaviateVectorStore properties）|configuration parameters]] for the vector store to learn about the default values and configuration options.

> [!tip] 提示
> 请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将 Maven Central 和/或 Snapshot 仓库添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add Maven Central and/or Snapshot Repositories to your build file.

此外，你还需要一个已配置好的 `EmbeddingModel` bean。更多信息请参阅 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。

> [!quote]- 英文原文
> Additionally, you will need a configured `EmbeddingModel` bean. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information.

以下是所需 bean 的示例：

> [!quote]- 英文原文
> Here is an example of the required bean:

```java
@Bean
public EmbeddingModel embeddingModel() {
    // Retrieve API key from a secure source or environment variable
    String apiKey = System.getenv("OPENAI_API_KEY");

    // Can be any other EmbeddingModel implementation
    return new OpenAiEmbeddingModel(OpenAiEmbeddingOptions.builder().apiKey(apiKey).build());
}
```

现在，你可以在应用中自动注入 `WeaviateVectorStore` 作为向量存储。

> [!quote]- 英文原文
> Now you can auto-wire the `WeaviateVectorStore` as a vector store in your application.

## 手动配置（Manual Configuration）

除了使用 Spring Boot 自动配置，你也可以使用构建器模式手动配置 `WeaviateVectorStore`：

> [!quote]- 英文原文
> Instead of using Spring Boot auto-configuration, you can manually configure the `WeaviateVectorStore` using the builder pattern:

```java
@Bean
public WeaviateClient weaviateClient() {
    return new WeaviateClient(new Config("http", "localhost:8080"));
}

@Bean
public VectorStore vectorStore(WeaviateClient weaviateClient, EmbeddingModel embeddingModel) {
    return WeaviateVectorStore.builder(weaviateClient, embeddingModel)
        .options(options)                              // Optional: use custom options
        .consistencyLevel(ConsistentLevel.QUORUM)      // Optional: defaults to ConsistentLevel.ONE
        .filterMetadataFields(List.of(                 // Optional: fields that can be used in filters
            MetadataField.text("country"),
            MetadataField.number("year")))
        .build();
}
```

## 元数据过滤（Metadata filtering）

你也可以在 Weaviate 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with Weaviate store as well.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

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
> 这些（可移植的）过滤表达式会自动转换为 Weaviate 专有的 [where 过滤器](https://weaviate.io/developers/weaviate/api/graphql/filters)。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into the proprietary Weaviate [where filters](https://weaviate.io/developers/weaviate/api/graphql/filters).

例如，这个可移植的过滤表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
country in ['UK', 'NL'] && year >= 2020
```

会被转换为 Weaviate 专有的 GraphQL 过滤格式：

> [!quote]- 英文原文
> is converted into the proprietary Weaviate GraphQL filter format:

```graphql
operator: And
operands:
    [{
        operator: Or
        operands:
            [{
                path: ["meta_country"]
                operator: Equal
                valueText: "UK"
            },
            {
                path: ["meta_country"]
                operator: Equal
                valueText: "NL"
            }]
    },
    {
        path: ["meta_year"]
        operator: GreaterThanEqual
        valueNumber: 2020
    }]
```

## 在 Docker 中运行 Weaviate（Run Weaviate in Docker）

要快速开始使用本地 Weaviate 实例，你可以在 Docker 中运行它：

> [!quote]- 英文原文
> To quickly get started with a local Weaviate instance, you can run it in Docker:

```bash
docker run -it --rm --name weaviate \
    -e AUTHENTICATION_ANONYMOUS_ACCESS_ENABLED=true \
    -e PERSISTENCE_DATA_PATH=/var/lib/weaviate \
    -e QUERY_DEFAULTS_LIMIT=25 \
    -e DEFAULT_VECTORIZER_MODULE=none \
    -e CLUSTER_HOSTNAME=node1 \
    -p 8080:8080 \
    semitechnologies/weaviate:1.31.22
```

这会启动一个可通过 [localhost:8080](http://localhost:8080) 访问的 Weaviate 实例。

> [!quote]- 英文原文
> This starts a Weaviate instance accessible at [localhost:8080](http://localhost:8080).

## WeaviateVectorStore 属性（WeaviateVectorStore properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 Weaviate 向量存储。

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the Weaviate vector store.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.weaviate.host` | Weaviate 服务器的主机 | localhost:8080 |
| `spring.ai.vectorstore.weaviate.scheme` | 连接协议（schema） | http |
| `spring.ai.vectorstore.weaviate.api-key` | 用于认证的 API 密钥 |  |
| `spring.ai.vectorstore.weaviate.object-class` | 用于存储文档的类名。 | SpringAiWeaviate |
| `spring.ai.vectorstore.weaviate.content-field-name` | 内容字段的名称 | content |
| `spring.ai.vectorstore.weaviate.meta-field-prefix` | 元数据的字段前缀 | meta_ |
| `spring.ai.vectorstore.weaviate.consistency-level` | 在一致性与速度之间期望的权衡 | ConsistentLevel.ONE |
| `spring.ai.vectorstore.weaviate.filter-field` | 配置可用于过滤器的元数据字段。格式：`spring.ai.vectorstore.weaviate.filter-field.<field-name>=<field-type>` |  |

> [!quote]- 英文原文
> | Property | Description | Default value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.weaviate.host` | The host of the Weaviate server | localhost:8080 |
> | `spring.ai.vectorstore.weaviate.scheme` | Connection schema | http |
> | `spring.ai.vectorstore.weaviate.api-key` | The API key for authentication |  |
> | `spring.ai.vectorstore.weaviate.object-class` | The class name for storing documents. | SpringAiWeaviate |
> | `spring.ai.vectorstore.weaviate.content-field-name` | The field name for content | content |
> | `spring.ai.vectorstore.weaviate.meta-field-prefix` | The field prefix for metadata | meta_ |
> | `spring.ai.vectorstore.weaviate.consistency-level` | Desired tradeoff between consistency and speed | ConsistentLevel.ONE |
> | `spring.ai.vectorstore.weaviate.filter-field` | Configures metadata fields that can be used in filters. Format: `spring.ai.vectorstore.weaviate.filter-field.<field-name>=<field-type>` |  |

> [!tip] 提示
> 对象类名应以大写字母开头，字段名应以小写字母开头。
> 请参阅 [data-object-concepts](https://weaviate.io/developers/weaviate/concepts/data#data-object-concepts)。

> [!quote]- 英文原文
> Object class names should start with an uppercase letter, and field names should start with a lowercase letter.
> See [data-object-concepts](https://weaviate.io/developers/weaviate/concepts/data#data-object-concepts)

## 访问原生客户端（Accessing the Native Client）

Weaviate 向量存储实现通过 `getNativeClient()` 方法提供对底层原生 Weaviate 客户端（`WeaviateClient`）的访问：

> [!quote]- 英文原文
> The Weaviate Vector Store implementation provides access to the underlying native Weaviate client (`WeaviateClient`) through the `getNativeClient()` method:

```java
WeaviateVectorStore vectorStore = context.getBean(WeaviateVectorStore.class);
Optional<WeaviateClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    WeaviateClient client = nativeClient.get();
    // Use the native client for Weaviate-specific operations
}
```

原生客户端让你可以访问 `VectorStore` 接口可能未暴露的 Weaviate 特有功能和操作。

> [!quote]- 英文原文
> The native client gives you access to Weaviate-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Weaviate](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/weaviate.html) · Spring AI 2.1.1 · 译于 2026-12-20
