---
title: GemFire 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/gemfire.html
source_title: GemFire Vector Store
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# GemFire 向量存储（GemFire Vector Store）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将引导你设置 `GemFireVectorStore`，用于存储文档嵌入并执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up the `GemFireVectorStore` to store document embeddings and perform similarity searches.

[GemFire](https://tanzu.vmware.com/gemfire) 是一个分布式的内存键值存储，能以极快的速度执行读写操作。它提供高可用的并行消息队列、持续可用性，以及可动态扩展且无需停机的基于事件的架构。随着为支持高性能、实时应用而增长的数据规模需求，GemFire 可以轻松地线性扩展。

> [!quote]- 英文原文
> [GemFire](https://tanzu.vmware.com/gemfire) is a distributed, in-memory, key-value store performing read and write operations at blazingly fast speeds. It offers highly available parallel message queues, continuous availability, and an event-driven architecture you can scale dynamically without downtime. As your data size requirements increase to support high-performance, real-time apps, GemFire can easily scale linearly.

[GemFire VectorDB](https://docs.vmware.com/en/VMware-GemFire-VectorDB/1.0/gemfire-vectordb/overview.html) 扩展了 GemFire 的能力，是一个多功能的向量数据库，可以高效地存储、检索并执行向量相似度搜索。

> [!quote]- 英文原文
> [GemFire VectorDB](https://docs.vmware.com/en/VMware-GemFire-VectorDB/1.0/gemfire-vectordb/overview.html) extends GemFire’s capabilities, serving as a versatile vector database that efficiently stores, retrieves, and performs vector similarity searches.

## 前置条件（Prerequisites）

1. 已启用 GemFire VectorDB 扩展的 GemFire 集群

   - [安装 GemFire VectorDB 扩展](https://docs.vmware.com/en/VMware-GemFire-VectorDB/1.0/gemfire-vectordb/install.html)

2. 一个用于计算文档嵌入的 `EmbeddingModel` bean。更多信息请参考 [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] 一节。可在本机运行的选项是 [[Transformers (ONNX)|ONNX]] 以及 all-MiniLM-L6-v2 Sentence Transformers。

> [!quote]- 英文原文
> 1. A GemFire cluster with the GemFire VectorDB extension enabled
>
>    - [Install GemFire VectorDB extension](https://docs.vmware.com/en/VMware-GemFire-VectorDB/1.0/gemfire-vectordb/install.html)
>
> 2. An `EmbeddingModel` bean to compute the document embeddings. Refer to the [[Embedding Models#可用的实现（Available Implementations）|EmbeddingModel]] section for more information. An option that runs locally on your machine is [[Transformers (ONNX)|ONNX]] and the all-MiniLM-L6-v2 Sentence Transformers.

## 自动配置（Auto-configuration）

将 GemFire VectorStore 的 Spring Boot starter 添加到项目 Maven 构建文件 `pom.xml` 中：

> [!quote]- 英文原文
> Add the GemFire VectorStore Spring Boot starter to you project’s Maven build file `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-gemfire</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 文件中

> [!quote]- 英文原文
> or to your Gradle `build.gradle` file

```xml
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-gemfire'
}
```

### 配置属性（Configuration properties）

你可以在 Spring Boot 配置中使用以下属性来进一步配置 `GemFireVectorStore`。

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to further configure the `GemFireVectorStore`.

| 属性 | 默认值 |
| --- | --- |
| `spring.ai.vectorstore.gemfire.host` | localhost |
| `spring.ai.vectorstore.gemfire.port` | 8080 |
| `spring.ai.vectorstore.gemfire.initialize-schema` | `false` |
| `spring.ai.vectorstore.gemfire.index-name` | spring-ai-gemfire-index |
| `spring.ai.vectorstore.gemfire.beam-width` | 100 |
| `spring.ai.vectorstore.gemfire.max-connections` | 16 |
| `spring.ai.vectorstore.gemfire.vector-similarity-function` | COSINE |
| `spring.ai.vectorstore.gemfire.fields` | [] |
| `spring.ai.vectorstore.gemfire.buckets` | 0 |
| `spring.ai.vectorstore.gemfire.username` | null |
| `spring.ai.vectorstore.gemfire.password` | null |
| `spring.ai.vectorstore.gemfire.token` | null |

> [!quote]- 英文原文
> | Property | Default value |
> | --- | --- |
> | `spring.ai.vectorstore.gemfire.host` | localhost |
> | `spring.ai.vectorstore.gemfire.port` | 8080 |
> | `spring.ai.vectorstore.gemfire.initialize-schema` | `false` |
> | `spring.ai.vectorstore.gemfire.index-name` | spring-ai-gemfire-index |
> | `spring.ai.vectorstore.gemfire.beam-width` | 100 |
> | `spring.ai.vectorstore.gemfire.max-connections` | 16 |
> | `spring.ai.vectorstore.gemfire.vector-similarity-function` | COSINE |
> | `spring.ai.vectorstore.gemfire.fields` | [] |
> | `spring.ai.vectorstore.gemfire.buckets` | 0 |
> | `spring.ai.vectorstore.gemfire.username` | null |
> | `spring.ai.vectorstore.gemfire.password` | null |
> | `spring.ai.vectorstore.gemfire.token` | null |

## 手动配置（Manual Configuration）

如果只想使用 `GemFireVectorStore`，而不使用 Spring Boot 自动配置，请将以下依赖项添加到项目的 Maven `pom.xml` 中：

> [!quote]- 英文原文
> To use just the `GemFireVectorStore`, without Spring Boot’s Auto-configuration add the following dependency to your project’s Maven `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-gemfire-store</artifactId>
</dependency>
```

对于 Gradle 用户，如果只想使用 `GemFireVectorStore`，请将以下内容添加到 `build.gradle` 文件的 dependencies 块中：

> [!quote]- 英文原文
> For Gradle users, add the following to your `build.gradle` file under the dependencies block to use just the `GemFireVectorStore`:

```
dependencies {
    implementation 'org.springframework.ai:spring-ai-gemfire-store'
}
```

## 用法（Usage）

下面是一个示例，它创建 `GemFireVectorStore` 的实例，而不是使用 AutoConfiguration

> [!quote]- 英文原文
> Here is a sample that creates an instance of the `GemFireVectorStore` instead of using AutoConfiguration

```java
@Bean
public GemFireVectorStore vectorStore(EmbeddingModel embeddingModel) {
    return GemFireVectorStore.builder(embeddingModel)
        .host("localhost")
        .port(7071)
        .username("my-user-name")
        .password("my-password")
        .indexName("my-vector-index")
        .fields(new String[] {"country", "year", "activationDate"}) // Optional: fields for metadata filtering
        .initializeSchema(true)
        .build();
}
```

> [!note] 说明
> 默认配置连接到位于 `localhost:8080` 的 GemFire 集群

> [!quote]- 英文原文
> The default configuration connects to a GemFire cluster at `localhost:8080`

- 在你的应用中创建一些文档：

> [!quote]- 英文原文
> - In your application, create a few documents:

```java
List<Document> documents = List.of(
   new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("country", "UK", "year", 2020)),
   new Document("The World is Big and Salvation Lurks Around the Corner", Map.of()),
   new Document("You walk forward facing the past and you turn back toward the future.", Map.of("country", "NL", "year", 2023)));
```

- 将文档添加到向量存储：

> [!quote]- 英文原文
> - Add the documents to the vector store:

```java
vectorStore.add(documents);
```

- 然后使用相似度搜索检索文档：

> [!quote]- 英文原文
> - And to retrieve documents using similarity search:

```java
List<Document> results = vectorStore.similaritySearch(
   SearchRequest.builder().query("Spring").topK(5).build());
```

你应该会检索到包含文本“Spring AI rocks!!”的文档。

> [!quote]- 英文原文
> You should retrieve the document containing the text "Spring AI rocks!!".

你也可以使用相似度阈值来限制结果的数量：

> [!quote]- 英文原文
> You can also limit the number of results using a similarity threshold:

```java
List<Document> results = vectorStore.similaritySearch(
   SearchRequest.builder().query("Spring").topK(5)
      .similarityThreshold(0.5d).build());
```

## 元数据过滤（Metadata Filtering）

你也可以在 GemFire VectorStore 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with GemFire VectorStore as well.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use either the text expression language:

```java
vectorStore.similaritySearch(SearchRequest.builder()
        .query("The World")
        .topK(5)
        .similarityThreshold(0.7)
        .filterExpression("country == 'BG' && year >= 2020").build());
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
                b.eq("country", "BG"),
                b.gte("year", 2020)).build()).build());
```

> [!note] 说明
> 这些（可移植的）过滤表达式会自动转换为 GemFire VectorDB 专有的查询格式。

> [!quote]- 英文原文
> Those (portable) filter expressions get automatically converted into the proprietary GemFire VectorDB query format.

例如，下面这个可移植的过滤表达式：

> [!quote]- 英文原文
> For example, this portable filter expression:

```sql
country == 'BG' && year >= 2020
```

会被转换为 GemFire VectorDB 专有的过滤格式：

> [!quote]- 英文原文
> is converted into the proprietary GemFire VectorDB filter format:

```
country:BG AND year:[2020 TO *]
```

GemFire VectorStore 支持广泛的过滤操作：

- **相等**：`country == 'BG'` → `country:BG`

- **不相等**：`city != 'Sofia'` → `city: NOT Sofia`

- **大于**：`year > 2020` → `year:{2020 TO *]`

- **大于或等于**：`year >= 2020` → `year:[2020 TO *]`

- **小于**：`year < 2025` → `year:[* TO 2025}`

- **小于或等于**：`year ⇐ 2025` → `year:[* TO 2025]`

- **IN**：`country in ['BG', 'NL']` → `country:(BG OR NL)`

- **NOT IN**：`country nin ['BG', 'NL']` → `NOT country:(BG OR NL)`

- **AND/OR**：用于组合条件的逻辑运算符

- **分组**：对复杂表达式使用括号

- **日期过滤**：使用 ISO 8601 格式的日期值（例如 `2024-01-07T14:29:12Z`）

> [!quote]- 英文原文
> The GemFire VectorStore supports a wide range of filter operations:
>
> - **Equality**: `country == 'BG'` → `country:BG`
>
> - **Inequality**: `city != 'Sofia'` → `city: NOT Sofia`
>
> - **Greater Than**: `year > 2020` → `year:{2020 TO *]`
>
> - **Greater Than or Equal**: `year >= 2020` → `year:[2020 TO *]`
>
> - **Less Than**: `year < 2025` → `year:[* TO 2025}`
>
> - **Less Than or Equal**: `year ⇐ 2025` → `year:[* TO 2025]`
>
> - **IN**: `country in ['BG', 'NL']` → `country:(BG OR NL)`
>
> - **NOT IN**: `country nin ['BG', 'NL']` → `NOT country:(BG OR NL)`
>
> - **AND/OR**: Logical operators for combining conditions
>
> - **Grouping**: Use parentheses for complex expressions
>
> - **Date Filtering**: Date values in ISO 8601 format (e.g., `2024-01-07T14:29:12Z`)

> [!important] 重要
> 要在 GemFire VectorStore 中使用元数据过滤，你必须在创建向量存储时指定可以过滤的元数据字段。这通过构建器中的 `fields` 参数完成：
>
> ```java
> GemFireVectorStore.builder(embeddingModel)
>     .fields(new String[] {"country", "year", "activationDate"})
>     .build();
> ```
>
> 或者通过配置属性：
>
> ```properties
> spring.ai.vectorstore.gemfire.fields=country,year,activationDate
> ```

> [!quote]- 英文原文
> To use metadata filtering with GemFire VectorStore, you must specify the metadata fields that can be filtered when creating the vector store. This is done using the `fields` parameter in the builder:
>
> Or via configuration properties:

**来源**：[GemFire 向量存储](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/gemfire.html) · Spring AI 2.1.1 · 译于 2026-12-20
