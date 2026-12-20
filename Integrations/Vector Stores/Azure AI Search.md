---
title: Azure AI 搜索
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/azure.html
source_title: Azure AI Search
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Azure AI 搜索（Azure AI Search）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节将逐步介绍如何设置 `AzureVectorStore`，以便存储文档嵌入并使用 Azure AI Search Service 执行相似度搜索。

> [!quote]- 英文原文
> This section will walk you through setting up the `AzureVectorStore` to store document embeddings and perform similarity searches using the Azure AI Search Service.

[Azure AI Search](https://azure.microsoft.com/en-us/products/ai-services/ai-search/) 是一个多功能的云端托管信息检索系统，属于 Microsoft 更大规模 AI 平台的一部分。除其他功能外，它还允许用户使用基于向量的存储与检索来查询信息。

> [!quote]- 英文原文
> [Azure AI Search](https://azure.microsoft.com/en-us/products/ai-services/ai-search/) is a versatile cloud-hosted cloud information retrieval system that is part of Microsoft’s larger AI platform. Among other features, it allows users to query information using vector-based storage and retrieval.

## 先决条件（Prerequisites）

1. Azure 订阅：使用任何 Azure 服务都需要 [Azure 订阅](https://azure.microsoft.com/en-us/free/)。

2. Azure AI Search 服务：创建一个 [AI Search 服务](https://portal.azure.com/#create/Microsoft.Search)。创建服务后，从 `Settings` 下的 `Keys` 部分获取管理员 apiKey，并从 `Overview` 部分的 `Url` 字段获取终结点。

3. （可选）Azure OpenAI 服务：创建一个 Azure [OpenAI 服务](https://portal.azure.com/#create/Microsoft.AIServicesOpenAI)。**注意：** 你可能需要填写单独的表格才能获得 Azure Open AI 服务的访问权限。创建服务后，从 `Resource Management` 下的 `Keys and Endpoint` 部分获取终结点和 apiKey。

> [!quote]- 英文原文
> 1. Azure Subscription: You will need an [Azure subscription](https://azure.microsoft.com/en-us/free/) to use any Azure service.
>
> 2. Azure AI Search Service: Create an [AI Search service](https://portal.azure.com/#create/Microsoft.Search). Once the service is created, obtain the admin apiKey from the `Keys` section under `Settings` and retrieve the endpoint from the `Url` field under the `Overview` section.
>
> 3. (Optional) Azure OpenAI Service: Create an Azure [OpenAI service](https://portal.azure.com/#create/Microsoft.AIServicesOpenAI). **NOTE:** You may have to fill out a separate form to gain access to Azure Open AI services. Once the service is created, obtain the endpoint and apiKey from the `Keys and Endpoint` section under `Resource Management`.

## 配置（Configuration）

启动时，如果你在构造函数中将相关的 `initialize-schema` `boolean` 属性设置为 `true`，或者在使用 Spring Boot 时于 `application.properties` 文件中设置 `…initialize-schema=true`，从而选择启用该功能，那么 `AzureVectorStore` 可以尝试在你的 AI Search 服务实例中创建一个新索引。

> [!quote]- 英文原文
> On startup, the `AzureVectorStore` can attempt to create a new index within your AI Search service instance if you’ve opted in by setting the relevant `initialize-schema` `boolean` property to `true` in the constructor or, if using Spring Boot, setting `…​initialize-schema=true` in your `application.properties` file.

> [!note] 说明
> 架构初始化需要主动启用。`initialize-schema` 属性和 `initializeSchema` 构建器选项的默认值都是 `false`。

> [!quote]- 英文原文
> Schema initialization is opt-in. The `initialize-schema` property and the `initializeSchema` builder option both default to `false`.

或者，你也可以手动创建索引。

> [!quote]- 英文原文
> Alternatively, you can create the index manually.

要设置 `AzureVectorStore`，你需要使用从上述先决条件中获取的设置以及你的索引名称：

- Azure AI Search 终结点

- Azure AI Search 密钥

- （可选）Azure OpenAI API 终结点

- （可选）Azure OpenAI API 密钥

> [!quote]- 英文原文
> To set up an AzureVectorStore, you will need the settings retrieved from the prerequisites above along with your index name:
>
> - Azure AI Search Endpoint
>
> - Azure AI Search Key
>
> - (optional) Azure OpenAI API Endpoint
>
> - (optional) Azure OpenAI API Key

你可以将这些值作为操作系统环境变量提供。

> [!quote]- 英文原文
> You can provide these values as OS environment variables.

```bash
export AZURE_AI_SEARCH_API_KEY=<My AI Search API Key>
export AZURE_AI_SEARCH_ENDPOINT=<My AI Search Index>
export OPENAI_API_KEY=<My Azure AI API Key> (Optional)
```

> [!note] 说明
> 嵌入模型可以是任何 `EmbeddingModel` 实现。例如，你可以使用由 OpenAI 或 Azure OpenAI 提供的 OpenAI 嵌入，也可以使用本地的 `TransformersEmbeddingModel`。

> [!quote]- 英文原文
> The embedding model can be any `EmbeddingModel` implementation. For example, you can use OpenAI embeddings, served by OpenAI or by Azure OpenAI, or the local `TransformersEmbeddingModel`.

## 依赖项（Dependencies）

将这些依赖项添加到你的项目：

> [!quote]- 英文原文
> Add these dependencies to your project:

### 1. 选择 Embeddings 接口实现。你可以选择：（1. Select an Embeddings interface implementation. You can choose between:）

**OpenAI 嵌入（OpenAI Embedding）**

```xml
<dependency>
   <groupId>org.springframework.ai</groupId>
   <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

**Azure OpenAI 嵌入（Azure OpenAI Embedding）**

Azure OpenAI 由 OpenAI 模块提供，因此依赖项与 OpenAI 相同。请按照 [[Azure and Microsoft Foundry|Azure 和 Microsoft Foundry]] 中的说明，针对你的 Azure 部署进行配置。

> [!quote]- 英文原文
> Azure OpenAI is served by the OpenAI module, so the dependency is the same as for OpenAI. Configure it for your Azure deployment as described in [[Azure and Microsoft Foundry]].

```xml
<dependency>
 <groupId>org.springframework.ai</groupId>
 <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

**本地 Sentence Transformers 嵌入（Local Sentence Transformers Embedding）**

```xml
<dependency>
 <groupId>org.springframework.ai</groupId>
 <artifactId>spring-ai-starter-model-transformers</artifactId>
</dependency>
```

### 2. Azure（AI 搜索）向量存储（2. Azure (AI Search) Vector Store）

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-azure-store</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 配置属性（Configuration Properties）

你可以在 Spring Boot 配置中使用以下属性来自定义 Azure 向量存储。

> [!quote]- 英文原文
> You can use the following properties in your Spring Boot configuration to customize the Azure vector store.

| 属性 | 默认值 |
| --- | --- |
| `spring.ai.vectorstore.azure.url` |  |
| `spring.ai.vectorstore.azure.api-key` |  |
| `spring.ai.vectorstore.azure.use-keyless-auth` | false |
| `spring.ai.vectorstore.azure.initialize-schema` | false |
| `spring.ai.vectorstore.azure.index-name` | spring_ai_azure_vector_store |
| `spring.ai.vectorstore.azure.default-top-k` | 4 |
| `spring.ai.vectorstore.azure.default-similarity-threshold` | 0.0 |
| `spring.ai.vectorstore.azure.content-field-name` | content |
| `spring.ai.vectorstore.azure.embedding-field-name` | embedding |
| `spring.ai.vectorstore.azure.metadata-field-name` | metadata |

> [!quote]- 英文原文
> | Property | Default value |
> | --- | --- |
> | `spring.ai.vectorstore.azure.url` |  |
> | `spring.ai.vectorstore.azure.api-key` |  |
> | `spring.ai.vectorstore.azure.use-keyless-auth` | false |
> | `spring.ai.vectorstore.azure.initialize-schema` | false |
> | `spring.ai.vectorstore.azure.index-name` | spring_ai_azure_vector_store |
> | `spring.ai.vectorstore.azure.default-top-k` | 4 |
> | `spring.ai.vectorstore.azure.default-similarity-threshold` | 0.0 |
> | `spring.ai.vectorstore.azure.content-field-name` | content |
> | `spring.ai.vectorstore.azure.embedding-field-name` | embedding |
> | `spring.ai.vectorstore.azure.metadata-field-name` | metadata |

## 示例代码（Sample Code）

要在你的应用中配置 Azure `SearchIndexClient`，可以使用以下代码：

> [!quote]- 英文原文
> To configure an Azure `SearchIndexClient` in your application, you can use the following code:

```java
@Bean
public SearchIndexClient searchIndexClient() {
  return new SearchIndexClientBuilder().endpoint(System.getenv("AZURE_AI_SEARCH_ENDPOINT"))
    .credential(new AzureKeyCredential(System.getenv("AZURE_AI_SEARCH_API_KEY")))
    .buildClient();
}
```

要创建向量存储，可以使用以下代码：注入上例中创建的 `SearchIndexClient` bean，以及由 Spring AI 库提供、实现了所需 Embeddings 接口的 `EmbeddingModel`。

> [!quote]- 英文原文
> To create a vector store, you can use the following code by injecting the `SearchIndexClient` bean created in the above sample along with an `EmbeddingModel` provided by the Spring AI library that implements the desired Embeddings interface.

```java
@Bean
public VectorStore vectorStore(SearchIndexClient searchIndexClient, EmbeddingModel embeddingModel) {

  return AzureVectorStore.builder(searchIndexClient, embeddingModel)
    .initializeSchema(true)
    // Define the metadata fields to be used
    // in the similarity search filters.
    .filterMetadataFields(List.of(MetadataField.text("country"), MetadataField.int64("year"),
            MetadataField.date("activationDate")))
    .defaultTopK(5)
    .defaultSimilarityThreshold(0.7)
    .indexName("spring-ai-document-index")
    .build();
}
```

> [!note] 说明
> 对于过滤表达式中使用的任何元数据键，都必须显式列出其所有元数据字段名称和类型。上面的列表注册了可过滤的元数据字段：类型为 `TEXT` 的 `country`、类型为 `INT64` 的 `year`，以及类型为 `DATE` 的 `activationDate`。
>
> 如果向可过滤的元数据字段中新增了条目，则必须使用这些元数据（重新）上传或更新文档。

> [!quote]- 英文原文
> You must list explicitly all metadata field names and types for any metadata key used in the filter expression. The list above registers filterable metadata fields: `country` of type `TEXT`, `year` of type `INT64`, and `activationDate` of type `DATE`.
>
> If the filterable metadata fields are expanded with new entries, you have to (re)upload/update the documents with this metadata.

在你的主代码中，创建一些文档：

> [!quote]- 英文原文
> In your main code, create some documents:

```java
List<Document> documents = List.of(
	new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("country", "BG", "year", 2020)),
	new Document("The World is Big and Salvation Lurks Around the Corner"),
	new Document("You walk forward facing the past and you turn back toward the future.", Map.of("country", "NL", "year", 2023)));
```

将这些文档添加到你的向量存储中：

> [!quote]- 英文原文
> Add the documents to your vector store:

```java
vectorStore.add(documents);
```

最后，检索与查询相似的文档：

> [!quote]- 英文原文
> And finally, retrieve documents similar to a query:

```java
List<Document> results = vectorStore.similaritySearch(
    SearchRequest.builder()
      .query("Spring")
      .topK(5).build());
```

如果一切顺利，你应该能够检索到包含文本 "Spring AI rocks!!" 的文档。

> [!quote]- 英文原文
> If all goes well, you should retrieve the document containing the text "Spring AI rocks!!".

### 元数据过滤（Metadata filtering）

你也可以在 AzureVectorStore 中使用通用的、可移植的[[Metadata Filters|元数据过滤器]]。

> [!quote]- 英文原文
> You can leverage the generic, portable [[Metadata Filters|metadata filters]] with AzureVectorStore as well.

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

或者以编程方式使用表达式 DSL：

> [!quote]- 英文原文
> or programmatically using the expression DSL:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();

vectorStore.similaritySearch(
    SearchRequest.builder()
      .query("The World")
      .topK(TOP_K)
      .similarityThreshold(SIMILARITY_THRESHOLD)
      .filterExpression(b.and(
         b.in("country", "UK", "NL"),
         b.gte("year", 2020)).build()).build());
```

可移植的过滤表达式会自动转换为 Azure 搜索专有的 [OData 过滤器](https://learn.microsoft.com/en-us/azure/search/search-query-odata-filter)。例如，以下可移植过滤表达式：

> [!quote]- 英文原文
> The portable filter expressions get automatically converted into the proprietary Azure Search [OData filters](https://learn.microsoft.com/en-us/azure/search/search-query-odata-filter). For example, the following portable filter expression:

```sql
country in ['UK', 'NL'] && year >= 2020
```

会被转换为以下 Azure OData [过滤表达式](https://learn.microsoft.com/en-us/azure/search/search-query-odata-filter)：

> [!quote]- 英文原文
> is converted into the following Azure OData [filter expression](https://learn.microsoft.com/en-us/azure/search/search-query-odata-filter):

```graphql
$filter search.in(meta_country, 'UK,NL', ',') and meta_year ge 2020
```

## 自定义字段名称（Custom Field Names）

默认情况下，Azure 向量存储会在 Azure AI Search 索引中使用以下字段名称：

> [!quote]- 英文原文
> By default, the Azure Vector Store uses the following field names in the Azure AI Search index:

- `content` —— 用于文档文本

- `embedding` —— 用于向量嵌入

- `metadata` —— 用于文档元数据

> [!quote]- 英文原文
> - `content` - for document text
>
> - `embedding` - for vector embeddings
>
> - `metadata` - for document metadata

不过，当使用字段名称不同的现有 Azure AI Search 索引时，你可以配置自定义字段名称，使其与索引架构匹配。这样，你就可以将 Spring AI 与已有的索引集成，而无需修改它们。

> [!quote]- 英文原文
> However, when working with existing Azure AI Search indexes that use different field names, you can configure custom field names to match your index schema. This allows you to integrate Spring AI with pre-existing indexes without needing to modify them.

### 使用场景（Use Cases）

自定义字段名称在以下情况下特别有用：

- **集成现有索引**：你的组织已经有采用既定字段命名约定的 Azure AI Search 索引（例如 `chunk_text`、`vector`、`meta_data`）。

- **遵循命名标准**：你的团队遵循与默认约定不同的特定命名约定。

- **从其他系统迁移**：你正从其他向量数据库或搜索系统迁移，并希望保持一致的字段名称。

> [!quote]- 英文原文
> Custom field names are particularly useful when:
>
> - **Integrating with existing indexes**: Your organization already has Azure AI Search indexes with established field naming conventions (e.g., `chunk_text`, `vector`, `meta_data`).
>
> - **Following naming standards**: Your team follows specific naming conventions that differ from the defaults.
>
> - **Migrating from other systems**: You’re migrating from another vector database or search system and want to maintain consistent field names.

### 通过属性配置（Configuration via Properties）

你可以使用 Spring Boot 应用属性配置自定义字段名称：

> [!quote]- 英文原文
> You can configure custom field names using Spring Boot application properties:

```properties
spring.ai.vectorstore.azure.url=${AZURE_AI_SEARCH_ENDPOINT}
spring.ai.vectorstore.azure.api-key=${AZURE_AI_SEARCH_API_KEY}
spring.ai.vectorstore.azure.index-name=my-existing-index
spring.ai.vectorstore.azure.initialize-schema=false

# Custom field names to match existing index schema
spring.ai.vectorstore.azure.content-field-name=chunk_text
spring.ai.vectorstore.azure.embedding-field-name=vector
spring.ai.vectorstore.azure.metadata-field-name=meta_data
```

> [!important] 重要
> 使用具有自定义字段名称的现有索引时，请设置 `initialize-schema=false`，以防止 Spring AI 尝试使用默认架构创建新索引。

> [!quote]- 英文原文
> When using an existing index with custom field names, set `initialize-schema=false` to prevent Spring AI from trying to create a new index with the default schema.

### 通过 Builder API 配置（Configuration via Builder API）

或者，你可以使用 builder API 以编程方式配置自定义字段名称：

> [!quote]- 英文原文
> Alternatively, you can configure custom field names programmatically using the builder API:

```java
@Bean
public VectorStore vectorStore(SearchIndexClient searchIndexClient, EmbeddingModel embeddingModel) {

	return AzureVectorStore.builder(searchIndexClient, embeddingModel)
		.indexName("my-existing-index")
		.initializeSchema(false) // Don't create schema - use existing index
		// Configure custom field names to match existing index
		.contentFieldName("chunk_text")
		.embeddingFieldName("vector")
		.metadataFieldName("meta_data")
		.filterMetadataFields(List.of(
			MetadataField.text("category"),
			MetadataField.text("source")))
		.build();
}
```

### 完整示例：使用现有索引（Complete Example: Working with Existing Index）

下面是一个完整示例，演示如何将 Spring AI 与一个使用自定义字段名称的现有 Azure AI Search 索引配合使用：

> [!quote]- 英文原文
> Here’s a complete example showing how to use Spring AI with an existing Azure AI Search index that has custom field names:

```java
@Configuration
public class VectorStoreConfig {

	@Bean
	public SearchIndexClient searchIndexClient() {
		return new SearchIndexClientBuilder()
			.endpoint(System.getenv("AZURE_AI_SEARCH_ENDPOINT"))
			.credential(new AzureKeyCredential(System.getenv("AZURE_AI_SEARCH_API_KEY")))
			.buildClient();
	}

	@Bean
	public VectorStore vectorStore(SearchIndexClient searchIndexClient,
			EmbeddingModel embeddingModel) {

		return AzureVectorStore.builder(searchIndexClient, embeddingModel)
			.indexName("production-documents-index")
			.initializeSchema(false) // Use existing index
			// Map to existing index field names
			.contentFieldName("document_text")
			.embeddingFieldName("text_vector")
			.metadataFieldName("document_metadata")
			// Define filterable metadata fields from existing schema
			.filterMetadataFields(List.of(
				MetadataField.text("department"),
				MetadataField.int64("year"),
				MetadataField.date("created_date")))
			.defaultTopK(10)
			.defaultSimilarityThreshold(0.75)
			.build();
	}
}
```

之后，你可以像平常一样使用该向量存储：

> [!quote]- 英文原文
> You can then use the vector store as normal:

```java
// Search using the existing index with custom field names
List<Document> results = vectorStore.similaritySearch(
	SearchRequest.builder()
		.query("artificial intelligence")
		.topK(5)
		.filterExpression("department == 'Engineering' && year >= 2023")
		.build());

// The results contain documents with text from the 'document_text' field
results.forEach(doc -> System.out.println(doc.getText()));
```

### 使用自定义字段名称创建新索引（Creating New Index with Custom Field Names）

你也可以通过设置 `initializeSchema=true`，使用自定义字段名称创建新索引：

> [!quote]- 英文原文
> You can also create a new index with custom field names by setting `initializeSchema=true`:

```java
@Bean
public VectorStore vectorStore(SearchIndexClient searchIndexClient,
		EmbeddingModel embeddingModel) {

	return AzureVectorStore.builder(searchIndexClient, embeddingModel)
		.indexName("new-custom-index")
		.initializeSchema(true) // Create new index with custom field names
		.contentFieldName("text_content")
		.embeddingFieldName("content_vector")
		.metadataFieldName("doc_metadata")
		.filterMetadataFields(List.of(
			MetadataField.text("category"),
			MetadataField.text("author")))
		.build();
}
```

这将使用你的自定义字段名称创建一个新的 Azure AI Search 索引，让你从一开始就能建立自己的命名约定。

> [!quote]- 英文原文
> This will create a new Azure AI Search index with your custom field names, allowing you to establish your own naming conventions from the start.

## 访问原生客户端（Accessing the Native Client）

Azure 向量存储实现通过 `getNativeClient()` 方法，提供对底层原生 Azure 搜索客户端（`SearchClient`）的访问：

> [!quote]- 英文原文
> The Azure Vector Store implementation provides access to the underlying native Azure Search client (`SearchClient`) through the `getNativeClient()` method:

```java
AzureVectorStore vectorStore = context.getBean(AzureVectorStore.class);
Optional<SearchClient> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    SearchClient client = nativeClient.get();
    // Use the native client for Azure Search-specific operations
}
```

原生客户端让你能够使用 Azure 搜索特有的特性和操作，这些可能未通过 `VectorStore` 接口公开。

> [!quote]- 英文原文
> The native client gives you access to Azure Search-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Azure AI Search](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/azure.html) · Spring AI 2.1.1 · 译于 2026-12-20
