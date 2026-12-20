---
title: Google GenAI 文本嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/embeddings.html
source_title: Google GenAI Text Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google GenAI 文本嵌入（Google GenAI Text Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Google GenAI 嵌入 API](https://ai.google.dev/gemini-api/docs/embeddings) 通过 Gemini Developer API 或 Vertex AI，使用 Google 的嵌入模型生成文本嵌入。本文档介绍如何使用 Google GenAI 文本嵌入 API 创建文本嵌入。

> [!quote]- 英文原文
> The [Google GenAI Embeddings API](https://ai.google.dev/gemini-api/docs/embeddings) provides text embedding generation using Google’s embedding models through either the Gemini Developer API or Vertex AI. This document describes how to create text embeddings using the Google GenAI Text embeddings API.

Google GenAI 文本嵌入 API 使用稠密向量表示。稀疏向量往往直接将词语映射为数字，而稠密向量则旨在更好地表示一段文本的含义。在生成式 AI 中使用稠密向量嵌入的好处在于：你无需搜索字面或语法上的直接匹配，而是可以更好地检索与查询含义相符的段落，即使这些段落并不使用相同的语言。

> [!quote]- 英文原文
> Google GenAI text embeddings API uses dense vector representations. Unlike sparse vectors, which tend to directly map words to numbers, dense vectors are designed to better represent the meaning of a piece of text. The benefit of using dense vector embeddings in generative AI is that instead of searching for direct word or syntax matches, you can better search for passages that align to the meaning of the query, even if the passages don’t use the same language.

> [!note] 说明
> 目前，Google GenAI SDK 仅支持文本嵌入。多模态嵌入支持尚待提供，待 SDK 可用时将补充。

> [!quote]- 英文原文
> Currently, the Google GenAI SDK supports text embeddings only. Multimodal embeddings support is pending and will be added when available in the SDK.

此实现提供两种身份验证模式：

- **Gemini Developer API**：使用 API 密钥进行快速原型设计和开发。

- **Vertex AI**：使用 Google Cloud 凭据进行生产部署，并享有企业级功能。

> [!quote]- 英文原文
> This implementation provides two authentication modes:
>
> - **Gemini Developer API**: Use an API key for quick prototyping and development
>
> - **Vertex AI**: Use Google Cloud credentials for production deployments with enterprise features

## 前置条件（Prerequisites）

选择以下身份验证方法之一：

> [!quote]- 英文原文
> Choose one of the following authentication methods:

### 选项 1：Gemini Developer API（API Key）（Option 1: Gemini Developer API (API Key)）

- 从 [Google AI Studio](https://aistudio.google.com/app/apikey) 获取 API 密钥。

- 将 API 密钥设置为环境变量，或在应用程序属性中设置。

> [!quote]- 英文原文
> - Obtain an API key from the [Google AI Studio](https://aistudio.google.com/app/apikey)
>
> - Set the API key as an environment variable or in your application properties

### 选项 2：Vertex AI（Google Cloud）（Option 2: Vertex AI (Google Cloud)）

- 安装适合你所使用操作系统的 [gcloud](https://cloud.google.com/sdk/docs/install) CLI。

- 运行以下命令进行身份验证。将 `PROJECT_ID` 替换为你的 Google Cloud 项目 ID，将 `ACCOUNT` 替换为你的 Google Cloud 用户名。

> [!quote]- 英文原文
> - Install the [gcloud](https://cloud.google.com/sdk/docs/install) CLI, appropriate for your OS.
>
> - Authenticate by running the following command. Replace `PROJECT_ID` with your Google Cloud project ID and `ACCOUNT` with your Google Cloud username.

```none
gcloud config set project <PROJECT_ID> &&
gcloud auth application-default login <ACCOUNT>
```

### 添加仓库与 BOM（Add Repositories and BOM）

Spring AI 构件发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将这些仓库添加到你的构建系统中。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为帮助管理依赖，Spring AI 提供了一份 BOM（bill of materials，物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统中。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 Google GenAI 嵌入模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Google GenAI Embedding Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-embedding</artifactId>
</dependency>
```

或添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-google-genai-embedding'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 嵌入属性（Embedding Properties）

#### 连接属性（Connection Properties）

前缀 `spring.ai.google.genai.embedding` 用作属性前缀，让你连接到 Google GenAI 嵌入 API。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.embedding` is used as the property prefix that lets you connect to Google GenAI Embedding API.

> [!note] 说明
> 嵌入模型不共享聊天连接：它只读取 `spring.ai.google.genai.embedding.*` 连接属性。如果你同时使用聊天和嵌入，请在两个前缀下都配置连接。

> [!quote]- 英文原文
> The embedding model does not share the chat connection: it reads only the `spring.ai.google.genai.embedding.*` connection properties. If you use both chat and embeddings, configure the connection under both prefixes.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.google.genai.embedding.api-key` | Gemini Developer API 的 API 密钥。提供后，客户端将使用 Gemini Developer API 而非 Vertex AI。 | - |
| `spring.ai.google.genai.embedding.project-id` | Google Cloud Platform 项目 ID（Vertex AI 模式必需） | - |
| `spring.ai.google.genai.embedding.location` | Google Cloud 区域（Vertex AI 模式必需） | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.google.genai.embedding.api-key | API key for Gemini Developer API. When provided, the client uses the Gemini Developer API instead of Vertex AI. | - |
> | spring.ai.google.genai.embedding.project-id | Google Cloud Platform project ID (required for Vertex AI mode) | - |
> | spring.ai.google.genai.embedding.location | Google Cloud region (required for Vertex AI mode) | - |

> [!note] 说明
> `spring.ai.google.genai.embedding.credentials-uri` 和 `spring.ai.google.genai.embedding.vertex-ai` 会被接受，但目前还没有效果。设置了 `api-key` 时，嵌入模型使用 Gemini Developer API；否则使用 Vertex AI，并采用 Google Application Default Credentials。

> [!quote]- 英文原文
> `spring.ai.google.genai.embedding.credentials-uri` and `spring.ai.google.genai.embedding.vertex-ai` are accepted but have no effect yet. The embedding model uses the Gemini Developer API when `api-key` is set, and otherwise Vertex AI with the Google Application Default Credentials.

> [!note] 说明
> 嵌入自动配置的启用与禁用现在通过前缀为 `spring.ai.model.embedding` 的顶层属性进行配置。
>
> 要启用，请设置 spring.ai.model.embedding.text=google-genai（默认已启用）。
>
> 要禁用，请设置 spring.ai.model.embedding.text=none（或任何与 google-genai 不匹配的值）。
>
> 此更改是为了允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding.text=google-genai (It is enabled by default)
>
> To disable, spring.ai.model.embedding.text=none (or any value which doesn’t match google-genai)
>
> This change is done to allow configuration of multiple models.

#### 文本嵌入属性（Text Embedding Properties）

前缀 `spring.ai.google.genai.embedding.text` 是属性前缀，用于配置 Google GenAI 文本嵌入的嵌入模型实现。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding.text` | 启用 Google GenAI 嵌入 API 模型。 | google-genai |
| `spring.ai.google.genai.embedding.text.model` | 要使用的 [Google GenAI 文本嵌入模型](https://ai.google.dev/gemini-api/docs/models/gemini#text-embedding)。支持的模型包括 `gemini-embedding-001`、`text-embedding-004` 和 `text-multilingual-embedding-002`。 | `gemini-embedding-001` |
| `spring.ai.google.genai.embedding.text.task-type` | 预期的下游应用，用于帮助模型生成更高质量的嵌入。可用的[任务类型](https://ai.google.dev/api/embeddings#tasktype)：`RETRIEVAL_QUERY`、`RETRIEVAL_DOCUMENT`、`SEMANTIC_SIMILARITY`、`CLASSIFICATION`、`CLUSTERING`、`QUESTION_ANSWERING`、`FACT_VERIFICATION` | `RETRIEVAL_DOCUMENT` |
| `spring.ai.google.genai.embedding.text.title` | 可选标题，仅当 task_type=RETRIEVAL_DOCUMENT 时有效。 | - |
| `spring.ai.google.genai.embedding.text.dimensions` | 输出嵌入应具有的维度数。支持模型版本 004 及更高版本。你可以使用此参数来减小嵌入大小，例如用于优化存储。 | - |

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.embedding.text` is the property prefix that lets you configure the embedding model implementation for Google GenAI Text Embedding.
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding.text | Enable Google GenAI Embedding API model. | google-genai |
> | spring.ai.google.genai.embedding.text.model | The [Google GenAI Text Embedding model](https://ai.google.dev/gemini-api/docs/models/gemini#text-embedding) to use. Supported models include `gemini-embedding-001`, `text-embedding-004` and `text-multilingual-embedding-002`. | `gemini-embedding-001` |
> | spring.ai.google.genai.embedding.text.task-type | The intended downstream application to help the model produce better quality embeddings. Available [task-types](https://ai.google.dev/api/embeddings#tasktype): `RETRIEVAL_QUERY`, `RETRIEVAL_DOCUMENT`, `SEMANTIC_SIMILARITY`, `CLASSIFICATION`, `CLUSTERING`, `QUESTION_ANSWERING`, `FACT_VERIFICATION` | `RETRIEVAL_DOCUMENT` |
> | spring.ai.google.genai.embedding.text.title | Optional title, only valid with task_type=RETRIEVAL_DOCUMENT. | - |
> | spring.ai.google.genai.embedding.text.dimensions | The number of dimensions the resulting output embeddings should have. Supported for model version 004 and later. You can use this parameter to reduce the embedding size, for example, for storage optimization. | - |

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-google-genai-embedding` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-google-genai-embedding` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加 `application.properties` 文件，以启用并配置 Google GenAI 嵌入模型：

> [!quote]- 英文原文
> Add a `application.properties` file, under the `src/main/resources` directory, to enable and configure the Google GenAI embedding model:

### 使用 Gemini Developer API（API Key）（Using Gemini Developer API (API Key)）

```application.properties
spring.ai.google.genai.embedding.api-key=YOUR_API_KEY
spring.ai.google.genai.embedding.text.model=gemini-embedding-001
```

### 使用 Vertex AI（Using Vertex AI）

```application.properties
spring.ai.google.genai.embedding.project-id=YOUR_PROJECT_ID
spring.ai.google.genai.embedding.location=YOUR_PROJECT_LOCATION
spring.ai.google.genai.embedding.text.model=gemini-embedding-001
```

这将创建一个可注入到你的类中的 `GoogleGenAiTextEmbeddingModel` 实现。下面是一个简单的 `@Controller` 类示例，它使用该嵌入模型生成嵌入。

> [!quote]- 英文原文
> This will create a `GoogleGenAiTextEmbeddingModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the embedding model for embeddings generations.

```java
@RestController
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    @Autowired
    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/ai/embedding")
    public Map embed(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        EmbeddingResponse embeddingResponse = this.embeddingModel.embedForResponse(List.of(message));
        return Map.of("embedding", embeddingResponse);
    }
}
```

## 手动配置（Manual Configuration）

[GoogleGenAiTextEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai-embedding/src/main/java/org/springframework/ai/google/genai/text/GoogleGenAiTextEmbeddingModel.java) 实现了 `EmbeddingModel`。

> [!quote]- 英文原文
> The [GoogleGenAiTextEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai-embedding/src/main/java/org/springframework/ai/google/genai/text/GoogleGenAiTextEmbeddingModel.java) implements the `EmbeddingModel`.

将 `spring-ai-google-genai-embedding` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-google-genai-embedding` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-google-genai-embedding</artifactId>
</dependency>
```

或添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-google-genai-embedding'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `GoogleGenAiTextEmbeddingModel` 并将其用于文本嵌入：

> [!quote]- 英文原文
> Next, create a `GoogleGenAiTextEmbeddingModel` and use it for text embeddings:

### 使用 API Key（Using API Key）

```java
GoogleGenAiEmbeddingConnectionDetails connectionDetails =
    GoogleGenAiEmbeddingConnectionDetails.builder()
        .apiKey(System.getenv("GOOGLE_API_KEY"))
        .build();

GoogleGenAiTextEmbeddingOptions options = GoogleGenAiTextEmbeddingOptions.builder()
    .model(GoogleGenAiTextEmbeddingOptions.DEFAULT_MODEL_NAME)
    .taskType(TaskType.RETRIEVAL_DOCUMENT)
    .build();

var embeddingModel = new GoogleGenAiTextEmbeddingModel(connectionDetails, options);

EmbeddingResponse embeddingResponse = embeddingModel
	.embedForResponse(List.of("Hello World", "World is big and salvation is near"));
```

### 使用 Vertex AI（Using Vertex AI）

```java
GoogleGenAiEmbeddingConnectionDetails connectionDetails =
    GoogleGenAiEmbeddingConnectionDetails.builder()
        .projectId(System.getenv("GOOGLE_CLOUD_PROJECT"))
        .location(System.getenv("GOOGLE_CLOUD_LOCATION"))
        .build();

GoogleGenAiTextEmbeddingOptions options = GoogleGenAiTextEmbeddingOptions.builder()
    .model(GoogleGenAiTextEmbeddingOptions.DEFAULT_MODEL_NAME)
    .taskType(TaskType.RETRIEVAL_DOCUMENT)
    .build();

var embeddingModel = new GoogleGenAiTextEmbeddingModel(connectionDetails, options);

EmbeddingResponse embeddingResponse = embeddingModel
	.embedForResponse(List.of("Hello World", "World is big and salvation is near"));
```

## 任务类型（Task Types）

Google GenAI 嵌入 API 支持不同的任务类型，以针对特定用例优化嵌入：

- `RETRIEVAL_QUERY`：针对检索系统中的搜索查询进行优化。

- `RETRIEVAL_DOCUMENT`：针对检索系统中的文档进行优化。

- `SEMANTIC_SIMILARITY`：针对衡量文本之间的语义相似度进行优化。

- `CLASSIFICATION`：针对文本分类任务进行优化。

- `CLUSTERING`：针对相似文本的聚类进行优化。

- `QUESTION_ANSWERING`：针对问答系统进行优化。

- `FACT_VERIFICATION`：针对事实核查任务进行优化。

> [!quote]- 英文原文
> The Google GenAI embeddings API supports different task types to optimize embeddings for specific use cases:
>
> - `RETRIEVAL_QUERY`: Optimized for search queries in retrieval systems
>
> - `RETRIEVAL_DOCUMENT`: Optimized for documents in retrieval systems
>
> - `SEMANTIC_SIMILARITY`: Optimized for measuring semantic similarity between texts
>
> - `CLASSIFICATION`: Optimized for text classification tasks
>
> - `CLUSTERING`: Optimized for clustering similar texts
>
> - `QUESTION_ANSWERING`: Optimized for question-answering systems
>
> - `FACT_VERIFICATION`: Optimized for fact verification tasks

使用不同任务类型的示例：

> [!quote]- 英文原文
> Example of using different task types:

```java
// For indexing documents
GoogleGenAiTextEmbeddingOptions docOptions = GoogleGenAiTextEmbeddingOptions.builder()
    .model("gemini-embedding-001")
    .taskType(TaskType.RETRIEVAL_DOCUMENT)
    .title("Product Documentation")  // Optional title for documents
    .build();

// For search queries
GoogleGenAiTextEmbeddingOptions queryOptions = GoogleGenAiTextEmbeddingOptions.builder()
    .model("gemini-embedding-001")
    .taskType(TaskType.RETRIEVAL_QUERY)
    .build();
```

## 维度缩减（Dimension Reduction）

对于模型版本 004 及更高版本，你可以减小嵌入维度以优化存储：

> [!quote]- 英文原文
> For model version 004 and later, you can reduce the embedding dimensions for storage optimization:

```java
GoogleGenAiTextEmbeddingOptions options = GoogleGenAiTextEmbeddingOptions.builder()
    .model("gemini-embedding-001")
    .dimensions(256)  // Reduce from the default 3072 to 256 dimensions
    .build();
```

## 从 Vertex AI 文本嵌入迁移（Migration from Vertex AI Text Embeddings）

如果你目前正在使用 Vertex AI 文本嵌入实现（`spring-ai-vertex-ai-embedding`），只需做极少改动即可迁移到 Google GenAI：

> [!quote]- 英文原文
> If you’re currently using the Vertex AI Text Embeddings implementation (`spring-ai-vertex-ai-embedding`), you can migrate to Google GenAI with minimal changes:

主要区别：

1. **SDK**：Google GenAI 使用新的 `com.google.genai.Client`，而不是 Vertex AI SDK。

2. **身份验证**：同时支持 API 密钥和 Google Cloud 凭据（Vertex AI 模式）。

3. **包名**：类位于 `org.springframework.ai.google.genai.text` 中，而不是 `org.springframework.ai.vertexai.embedding`。

4. **属性前缀**：使用 `spring.ai.google.genai.embedding`，而不是 `spring.ai.vertex.ai.embedding`。

5. **连接详情**：使用 `GoogleGenAiEmbeddingConnectionDetails`，而不是 `VertexAiEmbeddingConnectionDetails`。

> [!quote]- 英文原文
> Key Differences:
>
> 1. **SDK**: Google GenAI uses the new `com.google.genai.Client` instead of Vertex AI SDK
>
> 2. **Authentication**: Supports both API key and Google Cloud credentials (Vertex AI mode)
>
> 3. **Package Names**: Classes are in `org.springframework.ai.google.genai.text` instead of `org.springframework.ai.vertexai.embedding`
>
> 4. **Property Prefix**: Uses `spring.ai.google.genai.embedding` instead of `spring.ai.vertex.ai.embedding`
>
> 5. **Connection Details**: Uses `GoogleGenAiEmbeddingConnectionDetails` instead of `VertexAiEmbeddingConnectionDetails`

Google GenAI 既支持使用 API 密钥进行快速原型设计，也支持通过 Google Cloud 凭据使用 Vertex AI 进行生产部署。

> [!quote]- 英文原文
> Google GenAI supports both quick prototyping with API keys and production deployments using Vertex AI through Google Cloud credentials.

**来源**：[Google GenAI Text Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
