---
title: Amazon Bedrock 知识库
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/bedrock-knowledge-base.html
source_title: Amazon Bedrock Knowledge Base
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Amazon Bedrock 知识库（Amazon Bedrock Knowledge Base）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将逐步介绍如何设置 Amazon Bedrock Knowledge Base `VectorStore`，以便针对预先配置的知识库执行相似度搜索。

> [!quote]- 英文原文
> This section walks you through setting up the Amazon Bedrock Knowledge Base `VectorStore` to perform similarity searches against a pre-configured Knowledge Base.

[Amazon Bedrock Knowledge Bases](https://docs.aws.amazon.com/bedrock/latest/userguide/knowledge-base.html) 是一项完全托管的 RAG（检索增强生成）能力，可让你将基础模型连接到数据源。与其他向量存储不同，Bedrock Knowledge Base 在内部处理文档的摄取、分块和嵌入。

> [!quote]- 英文原文
> [Amazon Bedrock Knowledge Bases](https://docs.aws.amazon.com/bedrock/latest/userguide/knowledge-base.html) is a fully managed RAG (Retrieval-Augmented Generation) capability that allows you to connect foundation models to your data sources. Unlike other vector stores, Bedrock Knowledge Base handles document ingestion, chunking, and embedding internally.

## 先决条件（Prerequisites）

1. 已启用 Bedrock 访问权限的 AWS 账户

2. 已配置好的 Bedrock 知识库，且至少有一个数据源已完成同步

3. 已配置 AWS 凭证（通过环境变量、AWS 配置文件或 IAM 角色）

> [!quote]- 英文原文
> 1. AWS Account with Bedrock access enabled
>
> 2. A configured Bedrock Knowledge Base with at least one data source synced
>
> 3. AWS credentials configured (via environment variables, AWS config file, or IAM role)

> [!note] 说明
> 此向量存储是只读的。文档通过知识库的数据源同步过程管理，而不是通过 `add()` 或 `delete()` 方法管理。

> [!quote]- 英文原文
> This vector store is read-only. Documents are managed through the Knowledge Base’s data source sync process, not through the `add()` or `delete()` methods.

## 自动配置（Auto-configuration）

Spring AI 为 Bedrock Knowledge Base 向量存储提供 Spring Boot 自动配置。要启用它，请将以下依赖项添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Bedrock Knowledge Base Vector Store. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-vector-store-bedrock-knowledgebase</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-vector-store-bedrock-knowledgebase'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!note] 说明
> 与其他向量存储不同，Bedrock Knowledge Base 不需要 `EmbeddingModel` bean。知识库会在数据源同步期间在内部处理嵌入。

> [!quote]- 英文原文
> Unlike other vector stores, Bedrock Knowledge Base does not require an `EmbeddingModel` bean. The Knowledge Base handles embeddings internally during data source synchronization.

要连接到你的知识库，请通过 Spring Boot 的 `application.properties` 提供知识库 ID：

> [!quote]- 英文原文
> To connect to your Knowledge Base, provide the Knowledge Base ID via Spring Boot’s `application.properties`:

```properties
spring.ai.vectorstore.bedrock-knowledge-base.knowledge-base-id=YOUR_KNOWLEDGE_BASE_ID
spring.ai.vectorstore.bedrock-knowledge-base.region=us-east-1
```

或者通过环境变量：

> [!quote]- 英文原文
> Or via environment variables:

```bash
export SPRING_AI_VECTORSTORE_BEDROCK_KNOWLEDGE_BASE_KNOWLEDGE_BASE_ID=YOUR_KNOWLEDGE_BASE_ID
```

现在你可以在应用中自动装配该向量存储：

> [!quote]- 英文原文
> Now you can auto-wire the Vector Store in your application:

```java
@Autowired VectorStore vectorStore;

// ...

// Retrieve documents similar to a query
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("What is the return policy?")
        .topK(5)
        .build());
```

### 配置属性（Configuration Properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 Bedrock Knowledge Base 向量存储。

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the Bedrock Knowledge Base vector store.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.bedrock-knowledge-base.knowledge-base-id` | 要查询的 Bedrock Knowledge Base 的 ID | - |
| `spring.ai.vectorstore.bedrock-knowledge-base.region` | Bedrock 服务的 AWS 区域 | SDK 默认值 |
| `spring.ai.vectorstore.bedrock-knowledge-base.top-k` | 要返回的结果数量 | 5 |
| `spring.ai.vectorstore.bedrock-knowledge-base.similarity-threshold` | 最小相似度分数（0.0 到 1.0） | 0.0 |
| `spring.ai.vectorstore.bedrock-knowledge-base.search-type` | 搜索类型：SEMANTIC 或 HYBRID | null（知识库默认值） |
| `spring.ai.vectorstore.bedrock-knowledge-base.reranking-model-arn` | Bedrock 重排序模型的 ARN | null（已禁用） |

> [!quote]- 英文原文
> | Property | Description | Default value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.bedrock-knowledge-base.knowledge-base-id` | The ID of the Bedrock Knowledge Base to query | - |
> | `spring.ai.vectorstore.bedrock-knowledge-base.region` | AWS region for the Bedrock service | SDK default |
> | `spring.ai.vectorstore.bedrock-knowledge-base.top-k` | Number of results to return | 5 |
> | `spring.ai.vectorstore.bedrock-knowledge-base.similarity-threshold` | Minimum similarity score (0.0 to 1.0) | 0.0 |
> | `spring.ai.vectorstore.bedrock-knowledge-base.search-type` | Search type: SEMANTIC or HYBRID | null (KB default) |
> | `spring.ai.vectorstore.bedrock-knowledge-base.reranking-model-arn` | ARN of Bedrock reranking model | null (disabled) |

## 搜索类型（Search Types）

Bedrock 知识库支持两种搜索类型：

- `SEMANTIC` —— 仅进行向量相似度搜索（默认）

- `HYBRID` —— 将语义搜索与关键词搜索相结合

> [!quote]- 英文原文
> Bedrock Knowledge Base supports two search types:
>
> - `SEMANTIC` - Vector similarity search only (default)
>
> - `HYBRID` - Combines semantic search with keyword search

> [!note] 说明
> HYBRID 搜索仅适用于基于 OpenSearch 的向量存储。S3 Vectors、Aurora PostgreSQL 以及其他向量存储类型仅支持 SEMANTIC 搜索。

> [!quote]- 英文原文
> HYBRID search is only available with OpenSearch-based vector stores. S3 Vectors, Aurora PostgreSQL, and other vector store types only support SEMANTIC search.

```properties
spring.ai.vectorstore.bedrock-knowledge-base.search-type=HYBRID
```

## 重排序（Reranking）

你可以通过启用 Bedrock 重排序模型来提高搜索相关性：

> [!quote]- 英文原文
> You can improve search relevance by enabling a Bedrock reranking model:

```properties
spring.ai.vectorstore.bedrock-knowledge-base.reranking-model-arn=arn:aws:bedrock:us-west-2::foundation-model/amazon.rerank-v1:0
```

可用的重排序模型：

- Amazon Rerank 1.0 —— 在 us-west-2、ap-northeast-1、ca-central-1、eu-central-1 可用

- Cohere Rerank 3.5 —— 需要 AWS Marketplace 订阅

> [!quote]- 英文原文
> Available reranking models:
>
> - Amazon Rerank 1.0 - Available in us-west-2, ap-northeast-1, ca-central-1, eu-central-1
>
> - Cohere Rerank 3.5 - Requires AWS Marketplace subscription

## 元数据过滤（Metadata Filtering）

你也可以在 Bedrock Knowledge Base 存储中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with the Bedrock Knowledge Base store.

例如，你可以使用文本表达式语言：

> [!quote]- 英文原文
> For example, you can use the text expression language:

```java
vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("travel policy")
        .topK(5)
        .similarityThreshold(0.5)
        .filterExpression("department == 'HR' && year >= 2024")
        .build());
```

或者以编程方式使用 `Filter.Expression` DSL：

> [!quote]- 英文原文
> or programmatically using the `Filter.Expression` DSL:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();

vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("travel policy")
        .topK(5)
        .filterExpression(b.and(
            b.eq("department", "HR"),
            b.gte("year", 2024)).build())
        .build());
```

### 支持的过滤运算符（Supported Filter Operators）

| Spring AI | Bedrock | 说明 |
| --- | --- | --- |
| EQ | equals | 等于 |
| NE | notEquals | 不等于 |
| GT | greaterThan | 大于 |
| GTE | greaterThanOrEquals | 大于或等于 |
| LT | lessThan | 小于 |
| LTE | lessThanOrEquals | 小于或等于 |
| IN | in | 值在列表中 |
| NIN | notIn | 值不在列表中 |
| AND | andAll | 逻辑与 |
| OR | orAll | 逻辑或 |
| NOT | (negation) | 逻辑非 |

> [!quote]- 英文原文
> | Spring AI | Bedrock | Description |
> | --- | --- | --- |
> | EQ | equals | Equal to |
> | NE | notEquals | Not equal to |
> | GT | greaterThan | Greater than |
> | GTE | greaterThanOrEquals | Greater than or equal |
> | LT | lessThan | Less than |
> | LTE | lessThanOrEquals | Less than or equal |
> | IN | in | Value in list |
> | NIN | notIn | Value not in list |
> | AND | andAll | Logical AND |
> | OR | orAll | Logical OR |
> | NOT | (negation) | Logical NOT |

> [!note] 说明
> 元数据过滤要求知识库中的文档具有元数据属性。对于 S3 数据源，请在文档旁边创建 `.metadata.json` 文件。

> [!quote]- 英文原文
> Metadata filtering requires documents in your Knowledge Base to have metadata attributes. For S3 data sources, create `.metadata.json` files alongside your documents.

## 手动配置（Manual Configuration）

如果你更愿意手动配置向量存储，可以直接创建相应的 bean。

> [!quote]- 英文原文
> If you prefer to configure the vector store manually, you can do so by creating the beans directly.

将此依赖项添加到你的项目：

> [!quote]- 英文原文
> Add this dependency to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-bedrock-knowledgebase-store</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 示例代码（Sample Code）

```java
@Bean
public BedrockAgentRuntimeClient bedrockAgentRuntimeClient() {
    return BedrockAgentRuntimeClient.builder()
        .region(Region.US_EAST_1)
        .build();
}

@Bean
public VectorStore vectorStore(BedrockAgentRuntimeClient client) {
    return BedrockKnowledgeBaseVectorStore.builder(client, "YOUR_KNOWLEDGE_BASE_ID")
        .topK(10)
        .similarityThreshold(0.5)
        .searchType(SearchType.SEMANTIC)
        .build();
}
```

然后使用该向量存储：

> [!quote]- 英文原文
> Then use the vector store:

```java
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
        .query("What are the company holidays?")
        .topK(3)
        .build());

for (Document doc : results) {
    System.out.println("Content: " + doc.getText());
    System.out.println("Score: " + doc.getScore());
    System.out.println("Source: " + doc.getMetadata().get("source"));
}
```

## 访问原生客户端（Accessing the Native Client）

Bedrock Knowledge Base 向量存储通过 `getNativeClient()` 方法提供对底层原生客户端的访问：

> [!quote]- 英文原文
> The Bedrock Knowledge Base Vector Store provides access to the underlying native client through the `getNativeClient()` method:

```java
BedrockKnowledgeBaseVectorStore vectorStore = context.getBean(BedrockKnowledgeBaseVectorStore.class);
Optional<BedrockAgentRuntimeClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    BedrockAgentRuntimeClient client = nativeClient.get();
    // Use the native client for Bedrock-specific operations
}
```

## 限制（Limitations）

- **只读**：`add()` 和 `delete()` 方法会抛出 `UnsupportedOperationException`。文档通过知识库的数据源同步过程管理。

- **HYBRID 搜索**：仅适用于基于 OpenSearch 的向量存储。

- **重排序可用性**：模型可用性因 AWS 区域而异。

> [!quote]- 英文原文
> - **Read-only**: The `add()` and `delete()` methods throw `UnsupportedOperationException`. Documents are managed through the Knowledge Base’s data source sync process.
>
> - **HYBRID search**: Only available with OpenSearch-based vector stores.
>
> - **Reranking availability**: Model availability varies by AWS region.

## 支持的数据源（Supported Data Sources）

Bedrock Knowledge Base 支持多种数据源类型。源位置会包含在文档元数据中：

| 数据源 | 元数据字段 | 示例 |
| --- | --- | --- |
| S3 | `source` | `s3://bucket/path/document.pdf` |
| Confluence | `source` | [`confluence.example.com/page/123`](https://confluence.example.com/page/123) |
| SharePoint | `source` | [`sharepoint.example.com/doc/456`](https://sharepoint.example.com/doc/456) |
| Salesforce | `source` | [`salesforce.example.com/record/789`](https://salesforce.example.com/record/789) |
| Web 爬虫 | `source` | [`example.com/page`](https://example.com/page) |
| 自定义 | `source` | 自定义文档 ID |

> [!quote]- 英文原文
> Bedrock Knowledge Base supports multiple data source types. The source location is included in document metadata:
>
> | Data Source | Metadata Field | Example |
> | --- | --- | --- |
> | S3 | `source` | `s3://bucket/path/document.pdf` |
> | Confluence | `source` | [`confluence.example.com/page/123`](https://confluence.example.com/page/123) |
> | SharePoint | `source` | [`sharepoint.example.com/doc/456`](https://sharepoint.example.com/doc/456) |
> | Salesforce | `source` | [`salesforce.example.com/record/789`](https://salesforce.example.com/record/789) |
> | Web Crawler | `source` | [`example.com/page`](https://example.com/page) |
> | Custom | `source` | Custom document ID |

**来源**：[Amazon Bedrock Knowledge Base](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/bedrock-knowledge-base.html) · Spring AI 2.1.1 · 译于 2026-12-20
