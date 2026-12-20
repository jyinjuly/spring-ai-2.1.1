---
title: Google Vertex AI 文本嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/vertex-ai/text-embeddings.html
source_title: Google Vertex AI Text Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google Vertex AI 文本嵌入（Google Vertex AI Text Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Vertex AI 支持两类嵌入模型：文本嵌入和多模态嵌入。本文档介绍如何使用 Vertex AI 的[文本嵌入 API](https://cloud.google.com/vertex-ai/generative-ai/docs/model-reference/text-embeddings-api) 创建文本嵌入。

> [!quote]- 英文原文
> Vertex AI supports two types of embeddings models, text and multimodal. This document describes how to create a text embedding using the Vertex AI [Text embeddings API](https://cloud.google.com/vertex-ai/generative-ai/docs/model-reference/text-embeddings-api).

Vertex AI 文本嵌入 API 使用稠密向量表示。稀疏向量往往直接把单词映射为数字，与此不同，稠密向量旨在更好地表达一段文本的含义。在生成式 AI 中使用稠密向量嵌入的好处在于：你不必再搜索词或语法的直接匹配，而是可以更好地搜索与查询含义相符的段落，即使这些段落没有使用相同的语言。

> [!quote]- 英文原文
> Vertex AI text embeddings API uses dense vector representations. Unlike sparse vectors, which tend to directly map words to numbers, dense vectors are designed to better represent the meaning of a piece of text. The benefit of using dense vector embeddings in generative AI is that instead of searching for direct word or syntax matches, you can better search for passages that align to the meaning of the query, even if the passages don’t use the same language.

## 前提条件（Prerequisites）

- 安装适合你操作系统的 [gcloud](https://cloud.google.com/sdk/docs/install) CLI。

- 运行以下命令进行身份验证。将 `PROJECT_ID` 替换为你的 Google Cloud 项目 ID，将 `ACCOUNT` 替换为你的 Google Cloud 用户名。

> [!quote]- 英文原文
> - Install the [gcloud](https://cloud.google.com/sdk/docs/install) CLI, appropriate for you OS.
>
> - Authenticate by running the following command. Replace `PROJECT_ID` with your Google Cloud project ID and `ACCOUNT` with your Google Cloud username.

```none
gcloud config set project <PROJECT_ID> &&
gcloud auth application-default login <ACCOUNT>
```

### 添加仓库与 BOM（Add Repositories and BOM）

Spring AI 构件发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为便于依赖管理，Spring AI 提供了 BOM（bill of materials，物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 VertexAI Embedding Model 提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到你的项目 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the VertexAI Embedding Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-vertex-ai-embedding</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-vertex-ai-embedding'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 嵌入属性（Embedding Properties）

前缀 `spring.ai.vertex.ai.embedding` 用作属性前缀，让你可以连接到 VertexAI Embedding API。

> [!quote]- 英文原文
> The prefix `spring.ai.vertex.ai.embedding` is used as the property prefix that lets you connect to VertexAI Embedding API.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.vertex.ai.embedding.project-id | Google Cloud Platform 项目 ID | - |
| spring.ai.vertex.ai.embedding.location | 区域 | - |
| spring.ai.vertex.ai.embedding.api-endpoint | Vertex AI Embedding API 端点。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.vertex.ai.embedding.project-id | Google Cloud Platform project ID | - |
> | spring.ai.vertex.ai.embedding.location | Region | - |
> | spring.ai.vertex.ai.embedding.api-endpoint | Vertex AI Embedding API endpoint. | - |

> [!note] 说明
> 嵌入自动配置的启用和禁用，现在通过前缀为 `spring.ai.model.embedding` 的顶层属性进行配置。
>
> 要启用，请设置 spring.ai.model.embedding.text=vertexai（默认已启用）
>
> 要禁用，请设置 spring.ai.model.embedding.text=none（或任何与 vertexai 不匹配的值）
>
> 这一变更旨在支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding.text=vertexai (It is enabled by default)
>
> To disable, spring.ai.model.embedding.text=none (or any value which doesn’t match vertexai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.vertex.ai.embedding.text` 是用于配置 VertexAI 文本嵌入的嵌入模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.vertex.ai.embedding.text` is the property prefix that lets you configure the embedding model implementation for VertexAI Text Embedding.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.embedding.text | 启用 Vertex AI Embedding API 模型。 | vertexai |
| spring.ai.vertex.ai.embedding.text.model | 这是要使用的 [Vertex 文本嵌入模型](https://cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-text-embeddings#supported-models)。 | text-embedding-004 |
| spring.ai.vertex.ai.embedding.text.task-type | 预期的下游应用，用于帮助模型生成质量更好的嵌入。可用的[任务类型](https://cloud.google.com/vertex-ai/generative-ai/docs/model-reference/text-embeddings-api#request_body) | `RETRIEVAL_DOCUMENT` |
| spring.ai.vertex.ai.embedding.text.title | 可选的标题，仅在使用 task_type=RETRIEVAL_DOCUMENT 时有效。 | - |
| spring.ai.vertex.ai.embedding.text.output-dimensionality | 生成的输出嵌入应具有的维度数。模型版本 004 及更高版本支持此参数。你可以使用该参数来减小嵌入的大小，例如用于优化存储。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding.text | Enable Vertex AI Embedding API model. | vertexai |
> | spring.ai.vertex.ai.embedding.text.model | This is the [Vertex Text Embedding model](https://cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-text-embeddings#supported-models) to use | text-embedding-004 |
> | spring.ai.vertex.ai.embedding.text.task-type | The intended downstream application to help the model produce better quality embeddings. Available [task-types](https://cloud.google.com/vertex-ai/generative-ai/docs/model-reference/text-embeddings-api#request_body) | `RETRIEVAL_DOCUMENT` |
> | spring.ai.vertex.ai.embedding.text.title | Optional title, only valid with task_type=RETRIEVAL_DOCUMENT. | - |
> | spring.ai.vertex.ai.embedding.text.output-dimensionality | The number of dimensions the resulting output embeddings should have. Supported for model version 004 and later. You can use this parameter to reduce the embedding size, for example, for storage optimization. | - |

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-vertex-ai-embedding` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-vertex-ai-embedding` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加一个 `application.properties` 文件，以启用并配置 VertexAi 聊天模型：

> [!quote]- 英文原文
> Add a `application.properties` file, under the `src/main/resources` directory, to enable and configure the VertexAi chat model:

```application
spring.ai.vertex.ai.embedding.project-id=<YOUR_PROJECT_ID>
spring.ai.vertex.ai.embedding.location=<YOUR_PROJECT_LOCATION>
spring.ai.vertex.ai.embedding.text.model=text-embedding-004
```

这将创建一个 `VertexAiTextEmbeddingModel` 实现，你可以将其注入到你的类中。下面是一个简单的 `@Controller` 类示例，它使用该嵌入模型生成嵌入。

> [!quote]- 英文原文
> This will create a `VertexAiTextEmbeddingModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the embedding model for embeddings generations.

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

[VertexAiTextEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-vertex-ai-embedding/src/main/java/org/springframework/ai/vertexai/embedding/text/VertexAiTextEmbeddingModel.java) 实现了 `EmbeddingModel`。

> [!quote]- 英文原文
> The [VertexAiTextEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-vertex-ai-embedding/src/main/java/org/springframework/ai/vertexai/embedding/text/VertexAiTextEmbeddingModel.java) implements the `EmbeddingModel`.

将 `spring-ai-vertex-ai-embedding` 依赖添加到你的项目 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-vertex-ai-embedding` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vertex-ai-embedding</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-vertex-ai-embedding'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `VertexAiTextEmbeddingModel`，并用它生成文本的嵌入：

> [!quote]- 英文原文
> Next, create a `VertexAiTextEmbeddingModel` and use it for text generations:

```java
VertexAiEmbeddingConnectionDetails connectionDetails =
    VertexAiEmbeddingConnectionDetails.builder()
        .projectId(System.getenv(<VERTEX_AI_GEMINI_PROJECT_ID>))
        .location(System.getenv(<VERTEX_AI_GEMINI_LOCATION>))
        .build();

VertexAiTextEmbeddingOptions options = VertexAiTextEmbeddingOptions.builder()
    .model(VertexAiTextEmbeddingOptions.DEFAULT_MODEL_NAME)
    .build();

var embeddingModel = new VertexAiTextEmbeddingModel(connectionDetails, options);

EmbeddingResponse embeddingResponse = embeddingModel
	.embedForResponse(List.of("Hello World", "World is big and salvation is near"));
```

### 从 Google 服务账户加载凭据（Load credentials from a Google Service Account）

要以编程方式从服务账户的 JSON 文件加载 GoogleCredentials，可以使用以下代码：

> [!quote]- 英文原文
> To programmatically load the GoogleCredentials from a Service Account json file, you can use the following:

```java
GoogleCredentials credentials = GoogleCredentials.fromStream(<INPUT_STREAM_TO_CREDENTIALS_JSON>)
        .createScoped("https://www.googleapis.com/auth/cloud-platform");
credentials.refreshIfExpired();

VertexAiEmbeddingConnectionDetails connectionDetails =
    VertexAiEmbeddingConnectionDetails.builder()
        .projectId(System.getenv(<VERTEX_AI_GEMINI_PROJECT_ID>))
        .location(System.getenv(<VERTEX_AI_GEMINI_LOCATION>))
        .apiEndpoint(endpoint)
        .predictionServiceSettings(
            PredictionServiceSettings.newBuilder()
                .setEndpoint(endpoint)
                .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
                .build())
        .build();
```

**来源**：[Google Vertex AI Text Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/vertex-ai/text-embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
