---
title: Quixotic AI 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/embeddings.html
source_title: Quixotic AI Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Quixotic AI 嵌入（Quixotic AI Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) 是来自 [Quixotic AI](https://qxotic.ai) 项目的一个纯 JVM 推理引擎。它直接在应用程序的 JVM 中运行 GGUF 嵌入和重排序模型，无需单独的推理服务器或外部服务。

> [!quote]- 英文原文
> [jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) is a pure-JVM inference engine from the [Quixotic AI](https://qxotic.ai) project. It runs GGUF embedding and reranking models inside your application’s JVM, without a separate inference server or external service.

Spring AI 应用程序通过两个类来使用 jinfer：

- `JinferEmbeddingModel` 实现 Spring AI 的 `EmbeddingModel`。

- `JinferDocumentPostProcessor` 实现 RAG 的 `DocumentPostProcessor`，并使用本地重排序模型对检索到的文档进行重排序。参见[[Quixotic AI Jinfer (Community) Embeddings#重排序（Reranking）|重排序]]。

> [!quote]- 英文原文
> Spring AI applications use jinfer through two classes:
>
> - `JinferEmbeddingModel` implements Spring AI’s `EmbeddingModel`.
>
> - `JinferDocumentPostProcessor` implements the RAG `DocumentPostProcessor` and reranks retrieved documents with a local reranker model. See [[Quixotic AI Jinfer (Community) Embeddings#重排序（Reranking）|Reranking]].

> [!note] 说明
> jinfer Spring AI 集成是由 Quixotic AI 项目维护的外部模块，不属于 Spring AI 仓库。其构件以 `com.qxotic` 组名发布到 Maven Central。

> [!quote]- 英文原文
> The jinfer Spring AI integration is an external module maintained by the Quixotic AI project, not part of the Spring AI repository. Its artifacts are published to Maven Central under the `com.qxotic` group.

## 前置条件（Prerequisites）

- 需要与 [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI 聊天]]相同的 Java 25、JVM 参数和 Spring Boot 版本要求。

- 类路径上需要一个嵌入或重排序模型系列，如[[Quixotic AI Jinfer (Community) Embeddings#受支持的模型（Supported Models）|受支持的模型]]中所列。

> [!quote]- 英文原文
> - The same Java 25, JVM flags and Spring Boot requirements as [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI Chat]].
>
> - An embedding or reranking model family on the classpath, as listed in [[Quixotic AI Jinfer (Community) Embeddings#受支持的模型（Supported Models）|Supported Models]].

模型既可以配置为本地 `.gguf` 路径，也可以配置为[[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）|模型引用]]，例如 `Qwen/Qwen3-Embedding-0.6B-GGUF:Q8_0`。模型引用会在应用程序启动时，或在你自行构建模型时下载，随后被缓存。

> [!quote]- 英文原文
> Models are configured as a local `.gguf` path or as a [[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）|model reference]], such as `Qwen/Qwen3-Embedding-0.6B-GGUF:Q8_0`. A model reference is downloaded when the application starts, or when you build the model yourself, and then cached.

### 受支持的模型（Supported Models）

| 模型 | 构件 | 说明 |
| --- | --- | --- |
| [EmbeddingGemma 2](https://huggingface.co/unsloth/embeddinggemma-2-GGUF) | `jinfer-gemma-embedding2` | 文本，以及通过其 `media` 投影器处理的图像、音频和视频。参见[[Quixotic AI Jinfer (Community) Embeddings#媒体嵌入（Media Embeddings）\|媒体嵌入]]。768 维，采用 Matryoshka 训练，可降至 128 维。 |
| [Qwen3-Embedding](https://huggingface.co/Qwen/Qwen3-Embedding-0.6B-GGUF)（0.6B、4B、8B） | `jinfer-qwen3` | 采用 Matryoshka 训练：可针对每次请求减小输出维度。 |
| [LFM2.5-Embedding-350M](https://huggingface.co/LiquidAI/LFM2.5-Embedding-350M-GGUF) | `jinfer-lfm2` | 固定输出维度。 |
| [Qwen3-Reranker](https://huggingface.co/mradermacher/Qwen3-Reranker-0.6B-GGUF) | `jinfer-qwen3` | 重排序器。分数是 `[0, 1]` 内的概率。 |
| [LFM2.5-ColBERT-350M](https://huggingface.co/LiquidAI/LFM2.5-ColBERT-350M-GGUF) | `jinfer-lfm2` | 重排序器。分数是 32 个逐 token MaxSim 余弦值之和，并非概率，且可能为负。 |

> [!quote]- 英文原文
> | Model | Artifact | Notes |
> | --- | --- | --- |
> | [EmbeddingGemma 2](https://huggingface.co/unsloth/embeddinggemma-2-GGUF) | `jinfer-gemma-embedding2` | Text, plus images, audio and video with its `media` projector. See [[Quixotic AI Jinfer (Community) Embeddings#媒体嵌入（Media Embeddings）\|Media Embeddings]]. 768 dimensions, Matryoshka-trained down to 128. |
> | [Qwen3-Embedding](https://huggingface.co/Qwen/Qwen3-Embedding-0.6B-GGUF) (0.6B, 4B, 8B) | `jinfer-qwen3` | Matryoshka-trained: the output dimension can be reduced per request. |
> | [LFM2.5-Embedding-350M](https://huggingface.co/LiquidAI/LFM2.5-Embedding-350M-GGUF) | `jinfer-lfm2` | Fixed output dimension. |
> | [Qwen3-Reranker](https://huggingface.co/mradermacher/Qwen3-Reranker-0.6B-GGUF) | `jinfer-qwen3` | Reranker. Scores are probabilities in `[0, 1]`. |
> | [LFM2.5-ColBERT-350M](https://huggingface.co/LiquidAI/LFM2.5-ColBERT-350M-GGUF) | `jinfer-lfm2` | Reranker. Scores are sums of 32 per-token MaxSim cosines, not probabilities, and can be negative. |

`jinfer-models-all` 包含所有模型系列。

> [!quote]- 英文原文
> `jinfer-models-all` includes all model families.

## 自动配置（Auto-configuration）

添加 jinfer Spring Boot starter 以及所需的模型系列。如 [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI 聊天]]所示，导入两个 BOM。

> [!quote]- 英文原文
> Add the jinfer Spring Boot starter and the model families you need. Import both BOMs as shown in [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI Chat]].

**Maven**

```xml
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-spring-ai-spring-boot-starter</artifactId>
</dependency>
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-qwen3</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'com.qxotic:jinfer-spring-ai-spring-boot-starter'
    implementation 'com.qxotic:jinfer-qwen3'
}
```

可选的 `jam-native` 和 `jam-vector` 运行时依赖可加速推理。参见[[Quixotic AI Jinfer (Community) Chat#可选的矩阵乘法后端（Optional Matrix-Multiplication Backends）|可选的矩阵乘法后端]]。

> [!quote]- 英文原文
> The optional `jam-native` and `jam-vector` runtime dependencies speed up inference. See [[Quixotic AI Jinfer (Community) Chat#可选的矩阵乘法后端（Optional Matrix-Multiplication Backends）|Optional Matrix-Multiplication Backends]].

### 嵌入属性（Embedding Properties）

> [!note] 说明
> 与聊天模型不同，jinfer 嵌入模型必须通过 `spring.ai.model.embedding=jinfer` 显式选择。仅配置 `spring.ai.jinfer.embedding.model` 并不能启用它。

> [!quote]- 英文原文
> Unlike the chat model, the jinfer embedding model must be selected explicitly with `spring.ai.model.embedding=jinfer`. A configured `spring.ai.jinfer.embedding.model` alone does not enable it.

前缀 `spring.ai.jinfer.embedding` 是 jinfer 嵌入模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.jinfer.embedding` is the property prefix for the jinfer embedding model.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding` | 选择嵌入提供方。将其设置为 `jinfer`。 | - |
| `spring.ai.jinfer.embedding.model` | **必需。** 本地 GGUF 路径或模型引用，例如 `Qwen/Qwen3-Embedding-0.6B-GGUF:Q8_0`。 | - |
| `spring.ai.jinfer.embedding.companions.media` | 多模态嵌入器（例如 EmbeddingGemma 2）的多模态投影器（`mmproj`），以本地路径或模型引用指定。它启用[[Quixotic AI Jinfer (Community) Embeddings#媒体嵌入（Media Embeddings）\|媒体嵌入]]。 | - |
| `spring.ai.jinfer.embedding.context-capacity` | 批处理窗口，也是每个被嵌入文本的最大长度（以 token 计）。图像、音频和视频输入也会计入其位置。较大的值可在一次前向传播中容纳更多文本并接受更长的文本，但会占用更多内存。`0` 使用 4096 个 token，若模型的最大上下文长度更小则使用该长度。`-1` 使用模型的最大上下文长度。 | `0` |
| `spring.ai.jinfer.embedding.dimensions` | 用于每个未显式设置宽度的调用的嵌入宽度，同时也是 `dimensions()` 向向量存储报告的宽度。`0` 使用模型的原生宽度。Matryoshka 模型接受其范围内的任意宽度（EmbeddingGemma 2：128 到 768，Qwen3-Embedding：32 到其原生宽度）。固定宽度模型仅接受其原生宽度。其他任何值都会在启动时失败。 | `0` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.model.embedding` | Selects the embedding provider. Set it to `jinfer`. | - |
> | `spring.ai.jinfer.embedding.model` | **Required.** A local GGUF path or a model reference, for example `Qwen/Qwen3-Embedding-0.6B-GGUF:Q8_0`. | - |
> | `spring.ai.jinfer.embedding.companions.media` | The multimodal projector (`mmproj`) of a multimodal embedder, such as EmbeddingGemma 2, given as a local path or a model reference. It enables [[Quixotic AI Jinfer (Community) Embeddings#媒体嵌入（Media Embeddings）\|Media Embeddings]]. | - |
> | `spring.ai.jinfer.embedding.context-capacity` | The batching window, and the maximum length of each embedded text, in tokens. Image, audio and video inputs count their positions too. A larger value fits more texts into one forward pass and accepts longer texts, but uses more memory. `0` uses 4096 tokens, or the model’s maximum context length when that is smaller. `-1` uses the model’s maximum context length. | `0` |
> | `spring.ai.jinfer.embedding.dimensions` | The embedding width for every call that does not set one, and the width that `dimensions()` reports to vector stores. `0` uses the model’s native width. A Matryoshka model accepts any width in its range (EmbeddingGemma 2: 128 to 768, Qwen3-Embedding: 32 to its native width). A fixed-width model accepts only its native width. Any other value fails at startup. | `0` |

```yaml
spring:
  ai:
    model:
      embedding: jinfer
    jinfer:
      embedding:
        model: Qwen/Qwen3-Embedding-0.6B-GGUF:Q8_0
        context-capacity: 2048
```

聊天模型和嵌入模型可以并列配置。例如，RAG 应用可以在单个 JVM 中运行它的聊天模型、嵌入模型以及一个内存中的 `SimpleVectorStore`。

> [!quote]- 英文原文
> The chat and embedding models can be configured side by side. For example, a RAG application can run its chat model, embedding model and an in-memory `SimpleVectorStore` in a single JVM.

## 运行时选项（Runtime Options）

`JinferEmbeddingModel` 接受 Spring AI 标准的 `EmbeddingOptions`：

- `dimensions` 会把向量截断为更小的尺寸，并重新进行 L2 归一化。这仅适用于经 Matryoshka 训练的模型：EmbeddingGemma 2 接受从 128 到 768 的任意尺寸，Qwen3-Embedding 接受从 32 到其原生维度的任意尺寸。输出维度固定的模型会拒绝此选项，而不会返回截断后的前缀。

- `model` 必须是已加载的模型，或者不设置。每个实例都绑定到一个 GGUF 文件。

> [!quote]- 英文原文
> `JinferEmbeddingModel` accepts the standard Spring AI `EmbeddingOptions`:
>
> - `dimensions` truncates the vectors to a smaller size and L2-normalizes them again. This works only for Matryoshka-trained models: EmbeddingGemma 2 accepts any size from 128 to 768, and Qwen3-Embedding any size from 32 up to its native dimension. Models with a fixed output dimension reject this option instead of returning a truncated prefix.
>
> - `model` must be the loaded model, or unset. Each instance is bound to one GGUF file.

```java
EmbeddingResponse response = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
        EmbeddingOptions.builder().dimensions(256).build()));
```

`dimensions(int)` 构建器方法或 `spring.ai.jinfer.embedding.dimensions` 属性会为每个未设置宽度的调用设置宽度，而 `dimensions()` 会报告该宽度。向量存储在不带选项的情况下执行嵌入，其中一些还会根据 `dimensions()` 确定表的大小，因此这就是存储较短 Matryoshka 向量的方式。单个请求中的 `dimensions` 值在该请求中仍然优先。

> [!quote]- 英文原文
> The `dimensions(int)` builder method, or the `spring.ai.jinfer.embedding.dimensions` property, sets the width for every call that does not set one, and `dimensions()` reports that width. Vector stores embed without options, and some size their tables from `dimensions()`, so this is the way to store shorter Matryoshka vectors. A per-request `dimensions` value still takes precedence for that request.

`JinferEmbeddingModel` 会分批处理输入：一次前向传播可同时嵌入多个文本。因此，摄取数百个 RAG 数据块只需少量传播，而不是每个数据块一次传播。返回的使用量中的 token 计数来自模型的真实分词器，而非估算值。

> [!quote]- 英文原文
> `JinferEmbeddingModel` processes inputs in batches: one forward pass embeds many texts at once. Ingesting hundreds of RAG chunks therefore takes a handful of passes, not one pass per chunk. The token counts in the returned usage come from the model’s real tokenizer, not an estimate.

### 查询与文档提示框架（Query and Document Framing）

检索嵌入模型在训练时会为查询、文档或两者加上任务提示词。`JinferEmbeddingModel` 会根据你所调用的方法，应用模型卡片中的提示词：

- `embed(String)` 嵌入搜索查询，因此会添加查询提示词。`VectorStore.similaritySearch` 使用此方法。

- `embed(Document)` 和 `embed(List<Document>, EmbeddingOptions, BatchingStrategy)` 嵌入文档，因此会添加文档提示词。向量存储在 `add` 中使用这些方法。

- `call(EmbeddingRequest)`、`embed(List<String>)` 和 `embedForResponse(List<String>)` 会完全按原样嵌入文本。

> [!quote]- 英文原文
> Retrieval embedding models are trained with a task prompt in front of queries, documents or both. `JinferEmbeddingModel` applies the prompts from the model card according to the method you call:
>
> - `embed(String)` embeds a search query, so it adds the query prompt. `VectorStore.similaritySearch` uses this method.
>
> - `embed(Document)` and `embed(List<Document>, EmbeddingOptions, BatchingStrategy)` embed documents, so they add the document prompt. Vector stores use these methods in `add`.
>
> - `call(EmbeddingRequest)`, `embed(List<String>)` and `embedForResponse(List<String>)` embed the text exactly as given.

例如，LFM2.5-Embedding 会在查询前加上 `query:`，在文档前加上 `document:`，两者后面都跟一个空格；Qwen3-Embedding 会在查询前加上一条指令，而文档保持原样；EmbeddingGemma 2 则使用其搜索查询提示词和文档提示词。因此，向量存储只需一个 `JinferEmbeddingModel` bean，就能正确嵌入查询和文档两侧。在构建索引和搜索索引时，请保持模型文件、量化方式、宽度和提示框架一致。

> [!quote]- 英文原文
> For example, LFM2.5-Embedding prefixes queries with `query:` and documents with `document:`, each followed by a space; Qwen3-Embedding prefixes queries with an instruction and leaves documents as they are; and EmbeddingGemma 2 uses its search query and document prompts. A vector store therefore embeds both sides correctly with a single `JinferEmbeddingModel` bean. Keep the model file, quantization, width and framing the same when you build an index and when you search it.

## 媒体嵌入（Media Embeddings）

当 EmbeddingGemma 2 的多模态投影器配置为 `media` 伴随组件时，它可以将图像、音频和视频嵌入到与文本相同的向量空间中。设置 `spring.ai.jinfer.embedding.companions.media`，或者在构建器上调用 `companion("media", …)` 或 `companionPath("media", …)`。

> [!quote]- 英文原文
> EmbeddingGemma 2 embeds images, audio and video into the same vector space as text, when its multimodal projector is configured as the `media` companion. Set `spring.ai.jinfer.embedding.companions.media`, or call `companion("media", …​)` or `companionPath("media", …​)` on the builder.

```yaml
spring:
  ai:
    model:
      embedding: jinfer
    jinfer:
      embedding:
        model: unsloth/embeddinggemma-2-GGUF:Q8_0
        companions:
          media: unsloth/embeddinggemma-2-GGUF/mmproj-BF16.gguf
        context-capacity: 8192
        dimensions: 256
```

携带图像、音频或视频 `Media` 而不是文本的 `Document`，会从该媒体进行嵌入，且不添加任务提示词，具体按模型卡片的规定执行。文本文档和查询保留各自的提示词，因此文本查询能够找到匹配的媒体文档。

> [!quote]- 英文原文
> A `Document` that carries an image, audio or video `Media` instead of text is embedded from that media, without a task prompt, as the model card prescribes. Text documents and queries keep their prompts, so a text query finds matching media documents.

```java
float[] photo = embeddingModel.embed(Document.builder()
        .media(new Media(MimeTypeUtils.IMAGE_PNG, Path.of("photo.png").toUri()))
        .build());
float[] query = embeddingModel.embed("a photo of a cat");
```

`embed(List<Document>, EmbeddingOptions, BatchingStrategy)` 接受文本和媒体文档的混合输入，并按文档顺序返回向量。每个媒体文档都在单独的一次前向传播中嵌入。

> [!quote]- 英文原文
> `embed(List<Document>, EmbeddingOptions, BatchingStrategy)` accepts a mix of text and media documents, and returns the vectors in document order. Each media document is embedded in a forward pass of its own.

媒体从内联字节数据或本地文件读取，远程 URL 会被拒绝。视频必须以 `file:` URI 传入，并使用 `PATH` 上的 `ffmpeg` 以每秒一帧、最多 32 帧进行采样。其他媒体类型（例如 PDF）会被拒绝。未加载投影器的模型会拒绝媒体文档。

> [!quote]- 英文原文
> Media is read from inline bytes or a local file, and remote URLs are rejected. Video must be passed as a `file:` URI, and is sampled with `ffmpeg` (on the `PATH`) at one frame per second, up to 32 frames. Other media types, such as PDF, are rejected. A model loaded without a projector rejects media documents.

> [!note] 说明
> Spring AI 向量存储在 `add` 中只接受文本文档，因此请自行存储来自 `EmbeddingModel` 的媒体向量。

> [!quote]- 英文原文
> Spring AI vector stores accept only text documents in `add`, so store the media vectors from the `EmbeddingModel` yourself.

## 可观测性（Observability）

`JinferEmbeddingModel` 使用提供方名称 `jinfer` 记录 Spring AI 标准的嵌入模型观测数据。自动配置使用应用程序的 `ObservationRegistry` 以及一个可选的 `EmbeddingModelObservationConvention` bean。参见[[Observability#嵌入模型（EmbeddingModel）|EmbeddingModel 可观测性]]。

> [!quote]- 英文原文
> `JinferEmbeddingModel` records Spring AI’s standard embedding model observations, using the `jinfer` provider name. The auto-configuration uses the application’s `ObservationRegistry` and an optional `EmbeddingModelObservationConvention` bean. See [[Observability#嵌入模型（EmbeddingModel）|EmbeddingModel observability]].

## 重排序（Reranking）

重排序器根据每个检索到的文档是否确实回答了查询来评分，而不是根据嵌入相似度评分。`JinferDocumentPostProcessor` 实现 RAG 的 `DocumentPostProcessor` 接口，并运行本地重排序模型。

> [!quote]- 英文原文
> A reranker scores each retrieved document by whether it actually answers the query, rather than by embedding similarity. `JinferDocumentPostProcessor` implements the RAG `DocumentPostProcessor` interface and runs a local reranker model.

### 重排序属性（Reranking Properties）

当设置了 `spring.ai.jinfer.rerank.model` 时，会创建重排序器 bean。

> [!quote]- 英文原文
> The reranker bean is created when `spring.ai.jinfer.rerank.model` is set.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.jinfer.rerank.model` | 重排序器使用的本地 GGUF 路径或模型引用，例如 `mradermacher/Qwen3-Reranker-0.6B-GGUF:Q8_0`。设置该属性会创建 bean。 | - |
| `spring.ai.jinfer.rerank.context-capacity` | 查询与文档合计的最大长度（以 token 计）。`0` 使用 4096 个 token，若模型的最大上下文长度更小则使用该长度。`-1` 使用模型的最大上下文长度。 | `0` |
| `spring.ai.jinfer.rerank.instruction` | 提供给重排序器的任务指令。未设置时，使用模型卡片中的措辞。 | - |
| `spring.ai.jinfer.rerank.top-k` | 仅保留最好的 `top-k` 个文档。`0` 保留全部文档。 | `0` |
| `spring.ai.jinfer.rerank.min-score` | 丢弃评分低于此值的文档。Qwen3-Reranker 的分数为概率，其中 `0.5` 表示模型会回答“是”。LFM2.5-ColBERT 的分数可能为负，并且不是概率，因此只能用于排序或设置相对阈值。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.jinfer.rerank.model` | A local GGUF path or a model reference for a reranker, for example `mradermacher/Qwen3-Reranker-0.6B-GGUF:Q8_0`. Setting it creates the bean. | - |
> | `spring.ai.jinfer.rerank.context-capacity` | The maximum length of the query and document together, in tokens. `0` uses 4096 tokens, or the model’s maximum context length when that is smaller. `-1` uses the model’s maximum context length. | `0` |
> | `spring.ai.jinfer.rerank.instruction` | The task instruction given to the reranker. When unset, the wording from the model card is used. | - |
> | `spring.ai.jinfer.rerank.top-k` | Keeps only the `top-k` best documents. `0` keeps all of them. | `0` |
> | `spring.ai.jinfer.rerank.min-score` | Drops documents that score below this value. Qwen3-Reranker scores are probabilities, where `0.5` means the model would answer "yes". LFM2.5-ColBERT scores can be negative and are not probabilities, so only use them to rank or for relative thresholds. | - |

### 在 RAG 管道中使用重排序器（Using the Reranker in a RAG Pipeline）

将自动配置的 `DocumentPostProcessor` 添加到 `RetrievalAugmentationAdvisor`：

> [!quote]- 英文原文
> Add the auto-configured `DocumentPostProcessor` to a `RetrievalAugmentationAdvisor`:

```java
@Bean
RetrievalAugmentationAdvisor ragAdvisor(VectorStore vectorStore, DocumentPostProcessor reranker) {
    return RetrievalAugmentationAdvisor.builder()
        .documentRetriever(VectorStoreDocumentRetriever.builder()
            .vectorStore(vectorStore)
            .topK(20)                       // retrieve generously ...
            .build())
        .documentPostProcessors(reranker)   // ... then let the reranker keep the best ones
        .build();
}
```

返回的文档按最佳优先排序。每个文档的 `getScore()` 保存重排序器的相关性分数，该分数会替换来自向量存储的相似度分数。得分相同的文档保持原有顺序。同一次调用中的所有文档共享处理后的查询前缀，因此查询只处理一次，而不是每个文档处理一次。

> [!quote]- 英文原文
> The returned documents are sorted best first. Each document’s `getScore()` holds the reranker’s relevance score, which replaces the similarity score from the vector store. Documents with equal scores keep their original order. All documents in one call share the processed query prefix, so the query is processed once rather than once per document.

## 手动配置（Manual Configuration）

要在不使用 Spring Boot 自动配置的情况下使用 jinfer，请依赖 `com.qxotic:jinfer-spring-ai` 以及所需的模型系列。如需重排序，还要添加 `org.springframework.ai:spring-ai-rag`。

> [!quote]- 英文原文
> To use jinfer without Spring Boot auto-configuration, depend on `com.qxotic:jinfer-spring-ai` and the model families you need. For reranking, also add `org.springframework.ai:spring-ai-rag`.

```java
try (var embeddingModel = JinferEmbeddingModel.builder()
            .model("Qwen/Qwen3-Embedding-0.6B-GGUF:Q8_0")   // or .modelPath(Path.of("embed.gguf"))
            .contextCapacity(2048)
            .build();
     var reranker = JinferDocumentPostProcessor.builder()
            .model("mradermacher/Qwen3-Reranker-0.6B-GGUF:Q8_0")
            .topK(1)
            .build()) {

    float[] vector = embeddingModel.embed("How do I reset my password?");
    System.out.println("Dimensions: " + vector.length);

    List<Document> ranked = reranker.process(new Query("How do I reset my password?"), List.of(
            new Document("Use the password reset link on the sign-in page."),
            new Document("Standard shipping takes three business days.")));
}
```

当你自行构建模型时，由你的应用程序负责管理它们：请使用 try-with-resources，或在关闭时关闭它们。

> [!quote]- 英文原文
> When you build the models yourself, your application owns them: use try-with-resources or close them at shutdown.

## 并发与资源（Concurrency and Resources）

每个实例一次只处理一个请求。如需并行处理，请构建多个实例：操作系统的页缓存会在它们之间共享内存映射的权重。另一种方式是使用 `Models.loadEmbedder(…​)` 或 `Models.loadReranker(…​)` 将权重一次性加载到由你的代码管理的 arena 中，然后用 `model(loaded)` 构建每个实例。只有在基于该 arena 构建的所有实例都关闭之后，才能关闭该 arena。

> [!quote]- 英文原文
> Each instance processes requests one at a time. For parallel processing, build several instances: the operating system’s page cache shares the memory-mapped weights between them. Alternatively, load the weights once with `Models.loadEmbedder(…​)` or `Models.loadReranker(…​)` into an arena that your code manages, and build each instance with `model(loaded)`. Close the arena only after every instance built on it is closed.

## 相关页面（Related Pages）

- [[Quixotic AI Jinfer (Community) Chat|Quixotic AI 聊天]]

- [[Quixotic AI Jinfer (Community) Decision|Quixotic AI 决策模型]]

- [[Embedding Models|嵌入模型 API]]

- [[Retrieval Augmented Generation|检索增强生成]]

- [示例：单个 JVM 中的本地 RAG](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-example-local-rag)

> [!quote]- 英文原文
> - [[Quixotic AI Jinfer (Community) Chat|Quixotic AI Chat]]
>
> - [[Quixotic AI Jinfer (Community) Decision|Quixotic AI Decision Models]]
>
> - [[Embedding Models|Embeddings Model API]]
>
> - [[Retrieval Augmented Generation]]
>
> - [Example: local RAG in a single JVM](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-example-local-rag)

**来源**：[Quixotic AI Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
