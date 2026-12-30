---
title: Google Vertex AI 多模态嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/vertex-ai/multimodal-embeddings.html
source_title: Google Vertex AI Multimodal Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google Vertex AI 多模态嵌入（Google Vertex AI Multimodal Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!note] 说明
> 实验性功能。仅用于实验目的。尚未与 `VectorStores` 兼容。

> [!quote]- 英文原文
> EXPERIMENTAL. Used for experimental purposes only. Not compatible yet with the `VectorStores`.

Vertex AI 支持两种类型的嵌入模型：文本嵌入和多模态嵌入。本文介绍如何使用 Vertex AI 的[多模态嵌入 API](https://cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-multimodal-embeddings) 创建多模态嵌入。

> [!quote]- 英文原文
> Vertex AI supports two types of embeddings models, text and multimodal. This document describes how to create a multimodal embedding using the Vertex AI [Multimodal embeddings API](https://cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-multimodal-embeddings).

多模态嵌入模型根据你提供的输入生成 1408 维向量，输入可以包括图像、文本和视频数据的组合。这些嵌入向量随后可用于图像分类或视频内容审核等后续任务。

> [!quote]- 英文原文
> The multimodal embeddings model generates 1408-dimension vectors based on the input you provide, which can include a combination of image, text, and video data. The embedding vectors can then be used for subsequent tasks like image classification or video content moderation.

图像嵌入向量与文本嵌入向量位于相同的语义空间，并具有相同的维度。因此，这些向量可以互换使用，适用于以文搜图或以图搜视频等用例。

> [!quote]- 英文原文
> The image embedding vector and text embedding vector are in the same semantic space with the same dimensionality. Consequently, these vectors can be used interchangeably for use cases like searching image by text, or searching video by image.

> [!note] 说明
> VertexAI 多模态 API 有以下[限制](https://cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-multimodal-embeddings#api-limits)。

> [!quote]- 英文原文
> The VertexAI Multimodal API imposes the [following limits](https://cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-multimodal-embeddings#api-limits).

> [!tip] 提示
> 对于仅文本的嵌入用例，我们建议改用 [[Google Vertex AI Text Embeddings|Vertex AI 文本嵌入模型]]。

> [!quote]- 英文原文
> For text-only embedding use cases, we recommend using the [[Google Vertex AI Text Embeddings|Vertex AI text-embeddings model]] instead.

## 前置条件（Prerequisites）

- 安装适用于你的操作系统的 [gcloud](https://cloud.google.com/sdk/docs/install) CLI。

- 运行以下命令进行身份验证。将 `PROJECT_ID` 替换为你的 Google Cloud 项目 ID，将 `ACCOUNT` 替换为你的 Google Cloud 用户名。

> [!quote]- 英文原文
> - Install the [gcloud](https://cloud.google.com/sdk/docs/install) CLI, appropriate for you OS.
>
> - Authenticate by running the following command. Replace `PROJECT_ID` with your Google Cloud project ID and `ACCOUNT` with your Google Cloud username.

```none
gcloud config set project <PROJECT_ID> &&
gcloud auth application-default login <ACCOUNT>
```

### 添加仓库和 BOM（Add Repositories and BOM）

Spring AI 制品发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为便于依赖管理，Spring AI 提供了 BOM（bill of materials，物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 VertexAI Embedding Model 提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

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
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 嵌入属性（Embedding Properties）

前缀 `spring.ai.vertex.ai.embedding` 用作属性前缀，让你可以连接到 VertexAI Embedding API。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vertex.ai.embedding.project-id` | Google Cloud Platform 项目 ID | - |
| `spring.ai.vertex.ai.embedding.location` | 区域 | - |
| `spring.ai.vertex.ai.embedding.api-endpoint` | Vertex AI Embedding API 端点。 | - |

> [!quote]- 英文原文
> The prefix `spring.ai.vertex.ai.embedding` is used as the property prefix that lets you connect to VertexAI Embedding API.
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.vertex.ai.embedding.project-id` | Google Cloud Platform project ID | - |
> | `spring.ai.vertex.ai.embedding.location` | Region | - |
> | `spring.ai.vertex.ai.embedding.api-endpoint` | Vertex AI Embedding API endpoint. | - |

> [!note] 说明
> 现在通过前缀为 `spring.ai.model.embedding` 的顶层属性来启用和禁用嵌入自动配置。
>
> 要启用，设置 spring.ai.model.embedding.multimodal=vertexai（默认即为启用）
>
> 要禁用，设置 spring.ai.model.embedding.multimodal=none（或任何与 vertexai 不匹配的值）
>
> 此变更是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding.multimodal=vertexai (It is enabled by default)
>
> To disable, spring.ai.model.embedding.multimodal=none (or any value which doesn’t match vertexai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.vertex.ai.embedding.multimodal` 是属性前缀，让你可以为 VertexAI Multimodal Embedding 配置嵌入模型实现。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding.multimodal=vertexai` | 启用 Vertex AI Embedding API 模型。 | vertexai |
| `spring.ai.vertex.ai.embedding.multimodal.model` | 你可以使用以下模型获取多模态嵌入： | multimodalembedding@001 |
| `spring.ai.vertex.ai.embedding.multimodal.output-dimensionality` | 指定较低维度的嵌入。默认情况下，一次嵌入请求会为每种数据类型返回 1408 维浮点向量。你也可以为文本和图像数据指定较低维度的嵌入（128、256 或 512 维浮点向量）。 | 1408 |

> [!quote]- 英文原文
> The prefix `spring.ai.vertex.ai.embedding.multimodal` is the property prefix that lets you configure the embedding model implementation for VertexAI Multimodal Embedding.
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.model.embedding.multimodal=vertexai` | Enable Vertex AI Embedding API model. | vertexai |
> | `spring.ai.vertex.ai.embedding.multimodal.model` | You can get multimodal embeddings by using the following model: | multimodalembedding@001 |
> | `spring.ai.vertex.ai.embedding.multimodal.output-dimensionality` | Specify lower-dimension embeddings. By default, an embedding request returns a 1408 float vector for a data type. You can also specify lower-dimension embeddings (128, 256, or 512 float vectors) for text and image data. | 1408 |

## 手动配置（Manual Configuration）

[VertexAiMultimodalEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-vertex-ai-embedding/src/main/java/org/springframework/ai/vertexai/embedding/multimodal/VertexAiMultimodalEmbeddingModel.java) 实现了 `DocumentEmbeddingModel`。

> [!quote]- 英文原文
> The [VertexAiMultimodalEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-vertex-ai-embedding/src/main/java/org/springframework/ai/vertexai/embedding/multimodal/VertexAiMultimodalEmbeddingModel.java) implements the `DocumentEmbeddingModel`.

请将 `spring-ai-vertex-ai-embedding` 依赖添加到项目的 Maven `pom.xml` 文件中：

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
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `VertexAiMultimodalEmbeddingModel`，并将其用于生成嵌入：

> [!quote]- 英文原文
> Next, create a `VertexAiMultimodalEmbeddingModel` and use it for embeddings generations:

```java
VertexAiEmbeddingConnectionDetails connectionDetails =
    VertexAiEmbeddingConnectionDetails.builder()
        .projectId(System.getenv(<VERTEX_AI_GEMINI_PROJECT_ID>))
        .location(System.getenv(<VERTEX_AI_GEMINI_LOCATION>))
        .build();

VertexAiMultimodalEmbeddingOptions options = VertexAiMultimodalEmbeddingOptions.builder()
    .model(VertexAiMultimodalEmbeddingOptions.DEFAULT_MODEL_NAME)
    .build();

var embeddingModel = new VertexAiMultimodalEmbeddingModel(connectionDetails, options);

// A document holds either text or one media item: embed one document per input
var textDocument = Document.builder().text("Hello World").build();

var imageDocument = Document.builder()
    .media(new Media(MimeTypeUtils.IMAGE_PNG, new ClassPathResource("/test.image.png")))
    .build();

var videoDocument = Document.builder()
    .media(new Media(new MimeType("video", "mp4"), new ClassPathResource("/test.video.mp4")))
    .build();

DocumentEmbeddingRequest embeddingRequest = new DocumentEmbeddingRequest(
        List.of(textDocument, imageDocument, videoDocument));

// One result per document, in the same order: text, image, video
EmbeddingResponse embeddingResponse = embeddingModel.call(embeddingRequest);
```

**来源**：[Google Vertex AI Multimodal Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/vertex-ai/multimodal-embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
