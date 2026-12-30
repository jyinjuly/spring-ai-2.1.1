---
title: 嵌入模型 API
source: https://docs.spring.io/spring-ai/reference/models/embeddings.html
source_title: Embeddings Model API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 嵌入模型 API（Embeddings Model API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

嵌入是文本、图像或视频的数值表示，能够捕捉输入之间的关系。

> [!quote]- 英文原文
> Embeddings are numerical representations of text, images, or videos that capture relationships between inputs.

嵌入的工作方式是把文本、图像和视频转换为浮点数数组，这些数组称为向量。这些向量旨在捕捉文本、图像和视频的含义。嵌入数组的长度称为向量的维度（dimensionality）。

> [!quote]- 英文原文
> Embeddings work by converting text, image, and video into arrays of floating point numbers, called vectors. These vectors are designed to capture the meaning of the text, images, and videos. The length of the embedding array is called the vector’s dimensionality.

通过计算两段文本的向量表示之间的数值距离，应用可以判断用于生成嵌入向量的对象之间的相似性。

> [!quote]- 英文原文
> By calculating the numerical distance between the vector representations of two pieces of text, an application can determine the similarity between the objects used to generate the embedding vectors.

`EmbeddingModel` 接口旨在实现与 AI 和机器学习中嵌入模型的直接集成。它的主要功能是将文本转换为数值向量，通常称为嵌入。这些嵌入对于语义分析、文本分类等各种任务至关重要。

> [!quote]- 英文原文
> The `EmbeddingModel` interface is designed for straightforward integration with embedding models in AI and machine learning. Its primary function is to convert text into numerical vectors, commonly referred to as embeddings. These embeddings are crucial for various tasks such as semantic analysis and text classification.

`EmbeddingModel` 接口的设计围绕两个主要目标：

- **可移植性**：该接口确保可以轻松适配各种嵌入模型。开发者只需极少的代码改动，就能在不同的嵌入技术或模型之间切换。这一设计契合 Spring 模块化与可互换的理念。

- **简单性**：`EmbeddingModel` 简化了将文本转换为嵌入的过程。通过提供 `embed(String text)` 和 `embed(Document document)` 等简单直接的方法，它免去了处理原始文本数据和嵌入算法的复杂性。这一设计选择让开发者（尤其是刚接触 AI 的开发者）无需深入了解底层机制，就能在应用中使用嵌入。

> [!quote]- 英文原文
> The design of the EmbeddingModel interface centers around two primary goals:
>
> - **Portability**: This interface ensures easy adaptability across various embedding models. It allows developers to switch between different embedding techniques or models with minimal code changes. This design aligns with Spring’s philosophy of modularity and interchangeability.
>
> - **Simplicity**: EmbeddingModel simplifies the process of converting text to embeddings. By providing straightforward methods like `embed(String text)` and `embed(Document document)`, it takes the complexity out of dealing with raw text data and embedding algorithms. This design choice makes it easier for developers, especially those new to AI, to utilize embeddings in their applications without delving deep into the underlying mechanics.

## API 概览（API Overview）

嵌入模型 API 构建在通用的 [Spring AI Model API](https://github.com/spring-projects/spring-ai/tree/main/spring-ai-model/src/main/java/org/springframework/ai/model) 之上，后者是 Spring AI 库的一部分。因此，`EmbeddingModel` 接口扩展了 `Model` 接口，`Model` 接口提供了一组用于与 AI 模型交互的标准方法。`EmbeddingRequest` 和 `EmbeddingResponse` 类分别扩展自 `ModelRequest` 和 `ModelResponse`，用于封装嵌入模型的输入和输出。

> [!quote]- 英文原文
> The Embedding Model API is built on top of the generic [Spring AI Model API](https://github.com/spring-projects/spring-ai/tree/main/spring-ai-model/src/main/java/org/springframework/ai/model), which is a part of the Spring AI library. As such, the EmbeddingModel interface extends the `Model` interface, which provides a standard set of methods for interacting with AI models. The `EmbeddingRequest` and `EmbeddingResponse` classes extend from the `ModelRequest` and `ModelResponse` are used to encapsulate the input and output of the embedding models, respectively.

而更高层的组件则使用嵌入 API，为特定的嵌入模型（例如 OpenAI、Amazon Bedrock Titan、Ollama 等）实现 Embedding Model。

> [!quote]- 英文原文
> The Embedding API in turn is used by higher-level components to implement Embedding Models for specific embedding models, such as OpenAI, Amazon Bedrock Titan, Ollama, and others.

下图展示了嵌入 API 及其与 Spring AI Model API 和嵌入模型之间的关系：

> [!quote]- 英文原文
> Following diagram illustrates the Embedding API and its relationship with the Spring AI Model API and the Embedding Models:

![嵌入模型 API 与通用模型 API 的关系](<assets/Embedding Models 01.svg>)

*图 1 — 嵌入模型 API 与通用模型 API 的关系（The Embedding Model API and the generic Model API）*

### EmbeddingModel（EmbeddingModel）

本节介绍 `EmbeddingModel` 接口及相关类的使用指南。

> [!quote]- 英文原文
> This section provides a guide to the `EmbeddingModel` interface and associated classes.

```java
public interface EmbeddingModel extends Model<EmbeddingRequest, EmbeddingResponse> {

	@Override
	EmbeddingResponse call(EmbeddingRequest request);


	/**
	 * Embeds the given document's content into a vector.
	 * @param document the document to embed.
	 * @return the embedded vector.
	 */
	float[] embed(Document document);

	/**
	 * Extracts the text content from a Document to be used for embedding.
	 * By default, returns Document.getText(). Implementations that support
	 * MetadataMode should override this to return
	 * Document.getFormattedContent(MetadataMode) so that metadata is
	 * included in the text sent to the embedding API.
	 */
	default @Nullable String getEmbeddingContent(Document document) {
		return document.getText();
	}

	/**
	 * Embeds the given text into a vector.
	 * @param text the text to embed.
	 * @return the embedded vector.
	 */
	default float[] embed(String text) {
		Assert.notNull(text, "Text must not be null");
		return this.embed(List.of(text)).iterator().next();
	}

	/**
	 * Embeds a batch of texts into vectors.
	 * @param texts list of texts to embed.
	 * @return list of list of embedded vectors.
	 */
	default List<float[]> embed(List<String> texts) {
		Assert.notNull(texts, "Texts must not be null");
		return this.call(new EmbeddingRequest(texts, EmbeddingOptions.builder().build()))
			.getResults()
			.stream()
			.map(Embedding::getOutput)
			.toList();
	}

	/**
	 * Embeds a batch of texts into vectors and returns the {@link EmbeddingResponse}.
	 * @param texts list of texts to embed.
	 * @return the embedding response.
	 */
	default EmbeddingResponse embedForResponse(List<String> texts) {
		Assert.notNull(texts, "Texts must not be null");
		return this.call(new EmbeddingRequest(texts, EmbeddingOptions.builder().build()));
	}

	/**
	 * Embeds a batch of documents into vectors, in batches chosen by the batching strategy.
	 */
	default List<float[]> embed(List<Document> documents, @Nullable EmbeddingOptions options,
			BatchingStrategy batchingStrategy) {...}

	/**
	 * @return the number of dimensions of the embedded vectors.
	 */
	default int dimensions() {
		return embed("Test String").length;
	}

}
```

`embed` 方法提供了多种将文本转换为嵌入的方式，可处理单个字符串、结构化的 `Document` 对象或文本批次。

> [!quote]- 英文原文
> The embed methods offer various options for converting text into embeddings, accommodating single strings, structured `Document` objects, or batches of text.

提供了多个用于嵌入文本的快捷方法，包括 `embed(String text)` 方法，它接收单个字符串并返回对应的嵌入向量。所有快捷方法都围绕 `call` 方法实现，`call` 是调用嵌入模型的主要方法。

> [!quote]- 英文原文
> Multiple shortcut methods are provided for embedding text, including the `embed(String text)` method, which takes a single string and returns the corresponding embedding vector. All shortcuts are implemented around the `call` method, which is the primary method for invoking the embedding model.

`getEmbeddingContent(Document)` 方法控制嵌入之前如何从 `Document` 中提取文本。默认情况下它返回 `Document.getText()`，但支持 `MetadataMode` 的嵌入模型实现（例如 OpenAI 或 Mistral AI）会重写此方法，改为返回 `Document.getFormattedContent(MetadataMode)`，从而在配置了元数据时确保文档元数据被包含在发送给嵌入 API 的文本中。向量存储所依赖的批量嵌入路径会使用此方法。

> [!quote]- 英文原文
> The `getEmbeddingContent(Document)` method controls how text is extracted from a `Document` before embedding. By default it returns `Document.getText()`, but embedding model implementations that support `MetadataMode` (such as OpenAI or Mistral AI) override this method to return `Document.getFormattedContent(MetadataMode)`, ensuring that document metadata is included in the text sent to the embedding API when configured. This method is used by the batched embedding path that vector stores rely on.

嵌入以 `float[]`（数值向量）的形式返回。

> [!quote]- 英文原文
> An embedding is returned as a `float[]`, the numerical vector.

`embedForResponse` 方法提供更全面的输出，可能包含有关嵌入的额外信息。

> [!quote]- 英文原文
> The `embedForResponse` method provides a more comprehensive output, potentially including additional information about the embeddings.

`embed(List<Document>, EmbeddingOptions, BatchingStrategy)` 方法是向量存储使用的批量路径：`BatchingStrategy` 会把文档拆分成符合嵌入 API 限制的批次。

> [!quote]- 英文原文
> The `embed(List<Document>, EmbeddingOptions, BatchingStrategy)` method is the batched path that vector stores use: the `BatchingStrategy` splits the documents into batches that fit the limits of the embedding API.

`dimensions()` 方法返回嵌入向量的大小。默认情况下它会嵌入一个测试字符串，因此会调用嵌入模型；知道自身维度的实现可以重写它。

> [!quote]- 英文原文
> The `dimensions()` method returns the size of the embedding vectors. By default it embeds a test string, so it calls the embedding model; implementations that know their dimensions override it.

#### EmbeddingRequest（EmbeddingRequest）

`EmbeddingRequest` 是一个 `ModelRequest`，接收文本对象列表和可选的嵌入请求选项。以下清单展示了 `EmbeddingRequest` 类的精简版本，省略了构造函数和其他工具方法：

> [!quote]- 英文原文
> The `EmbeddingRequest` is a `ModelRequest` that takes a list of text objects and optional embedding request options. The following listing shows a truncated version of the EmbeddingRequest class, excluding constructors and other utility methods:

```java
public class EmbeddingRequest implements ModelRequest<List<String>> {
	private final List<String> inputs;
	private final EmbeddingOptions options;
	// other methods omitted
}
```

#### EmbeddingResponse（EmbeddingResponse）

`EmbeddingResponse` 类的结构如下：

> [!quote]- 英文原文
> The structure of the `EmbeddingResponse` class is as follows:

```java
public class EmbeddingResponse implements ModelResponse<Embedding> {

	private List<Embedding> embeddings;
	private EmbeddingResponseMetadata metadata = new EmbeddingResponseMetadata();
	// other methods omitted
}
```

`EmbeddingResponse` 类保存 AI 模型的输出，其中每个 `Embedding` 实例包含来自单个文本输入的结果向量数据。

> [!quote]- 英文原文
> The `EmbeddingResponse` class holds the AI Model’s output, with each `Embedding` instance containing the result vector data from a single text input.

`EmbeddingResponse` 类还携带一个 `EmbeddingResponseMetadata`，用于描述 AI 模型响应的元数据。

> [!quote]- 英文原文
> The `EmbeddingResponse` class also carries a `EmbeddingResponseMetadata` metadata about the AI Model’s response.

#### Embedding（Embedding）

`Embedding` 表示单个嵌入向量。

> [!quote]- 英文原文
> The `Embedding` represents a single embedding vector.

```java
public class Embedding implements ModelResult<float[]> {
	private float[] embedding;
	private Integer index;
	private EmbeddingResultMetadata metadata;
	// other methods omitted
}
```

## 可用的实现（Available Implementations）

[[Model Providers|模型提供方]] 页面列出了实现了嵌入模型的提供方。其中一些无需托管服务即可运行：[[Transformers (ONNX)]] 和社区维护的 [[Quixotic AI Jinfer (Community) Embeddings|Quixotic AI Jinfer]] 在 JVM 内部计算嵌入，而 [[Ollama Embeddings|Ollama]] 则可在你自己的机器上运行。

> [!quote]- 英文原文
> The [[Model Providers]] page lists the providers that implement an embedding model. Some of them run without a hosted service: [[Transformers (ONNX)]] and the community-maintained [[Quixotic AI Jinfer (Community) Embeddings|Quixotic AI Jinfer]] compute embeddings inside the JVM, and [[Ollama Embeddings|Ollama]] on your own machine.

**来源**：[Embeddings Model API](https://docs.spring.io/spring-ai/reference/models/embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
