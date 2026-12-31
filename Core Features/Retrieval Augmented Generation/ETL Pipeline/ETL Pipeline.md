---
title: ETL 管道
source: https://docs.spring.io/spring-ai/reference/rag/etl/index.html
source_title: ETL Pipeline
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# ETL 管道（ETL Pipeline）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

提取、转换和加载（ETL）框架是检索增强生成（RAG）用例中数据处理的骨干。

> [!quote]- 英文原文
> The Extract, Transform, and Load (ETL) framework serves as the backbone of data processing within the Retrieval Augmented Generation (RAG) use case.

ETL 管道编排从原始数据源到结构化向量存储的流转，确保数据处于可供 AI 模型检索的最佳格式。

> [!quote]- 英文原文
> The ETL pipeline orchestrates the flow from raw data sources to a structured vector store, ensuring data is in the optimal format for retrieval by the AI model.

RAG 用例旨在通过从大量数据中检索相关信息来增强生成模型的能力，从而提升生成输出的质量和相关性。

> [!quote]- 英文原文
> The RAG use case is text to augment the capabilities of generative models by retrieving relevant information from a body of data to enhance the quality and relevance of the generated output.

## API 概览（API Overview）

ETL 管道负责创建、转换和存储 `Document` 实例。

> [!quote]- 英文原文
> The ETL pipelines creates, transforms and stores `Document` instances.

![Spring AI 消息 API](<assets/ETL Pipeline 01.jpg>)

*图 1 — Spring AI 消息 API（Spring AI Message API）*

`Document` 类包含文本、元数据，并可选择性地包含图像、音频和视频等附加媒体类型。

> [!quote]- 英文原文
> The `Document` class contains text, metadata and optionally additional media types like images, audio and video.

ETL 管道有三个主要组件：

- `DocumentReader`，实现 `Supplier<List<Document>>`

- `DocumentTransformer`，实现 `Function<List<Document>, List<Document>>`

- `DocumentWriter`，实现 `Consumer<List<Document>>`

> [!quote]- 英文原文
> There are three main components of the ETL pipeline,
>
> - `DocumentReader` that implements `Supplier<List<Document>>`
>
> - `DocumentTransformer` that implements `Function<List<Document>, List<Document>>`
>
> - `DocumentWriter` that implements `Consumer<List<Document>>`

`Document` 类的内容是借助 `DocumentReader` 从 PDF、文本文件及其他文档类型创建而来的。

> [!quote]- 英文原文
> The `Document` class content is created from PDFs, text files and other document types with the help of `DocumentReader`.

要构建一个简单的 ETL 管道，你可以将每种类型的一个实例串联起来。

> [!quote]- 英文原文
> To construct a simple ETL pipeline, you can chain together an instance of each type.

![ETL 管道](<assets/ETL Pipeline 02.jpg>)

*图 2 — ETL 管道（etl pipeline）*

假设我们有以下三个 ETL 类型的实例：

- `PagePdfDocumentReader`，`DocumentReader` 的一种实现

- `TokenTextSplitter`，`DocumentTransformer` 的一种实现

- `VectorStore`，`DocumentWriter` 的一种实现

> [!quote]- 英文原文
> Let’s say we have the following instances of those three ETL types
>
> - `PagePdfDocumentReader` an implementation of `DocumentReader`
>
> - `TokenTextSplitter` an implementation of `DocumentTransformer`
>
> - `VectorStore` an implementation of `DocumentWriter`

要按照检索增强生成模式将数据基本加载到向量数据库，请使用以下 Java 函数式风格语法的代码。

> [!quote]- 英文原文
> To perform the basic loading of data into a Vector Database for use with the Retrieval Augmented Generation pattern, use the following code in Java function style syntax.

```java
vectorStore.accept(tokenTextSplitter.apply(pdfReader.get()));
```

或者，你也可以使用方法名，它们对该领域而言更自然而富有表达力

> [!quote]- 英文原文
> Alternatively, you can use method names that are more naturally expressive for the domain

```java
vectorStore.write(tokenTextSplitter.split(pdfReader.read()));
```

## ETL 接口（ETL Interfaces）

ETL 管道由以下接口和实现组成。详细的 ETL 类图见 [[ETL Pipeline#ETL 类图（ETL Class Diagram）|ETL 类图]] 一节。

> [!quote]- 英文原文
> The ETL pipeline is composed of the following interfaces and implementations. Detailed ETL class diagram is shown in the [[ETL Pipeline#ETL 类图（ETL Class Diagram）|ETL Class Diagram]] section.

### 文档读取器（DocumentReader）

提供来自多种来源的文档。

> [!quote]- 英文原文
> Provides a source of documents from diverse origins.

[documentReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.etlpipeline.ETLPipelineTest.documentReader)  ^s9hvox

```java
public interface DocumentReader extends Supplier<List<Document>> {

    default List<Document> read() {
		return get();
	}
}
```

### 文档转换器（DocumentTransformer）

作为处理工作流的一部分，转换一批文档。

> [!quote]- 英文原文
> Transforms a batch of documents as part of the processing workflow.

[documentTransformer](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.etlpipeline.ETLPipelineTest.documentTransformer)  ^0unmw7

```java
public interface DocumentTransformer extends Function<List<Document>, List<Document>> {

    default List<Document> transform(List<Document> transform) {
		return apply(transform);
	}
}
```

### 文档写入器（DocumentWriter）

管理 ETL 流程的最后阶段，为文档存储做好准备。

> [!quote]- 英文原文
> Manages the final stage of the ETL process, preparing documents for storage.

[documentWriter](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.retrievalaugmentedgeneration.etlpipeline.ETLPipelineTest.documentWriter)  ^4e4di0

```java
public interface DocumentWriter extends Consumer<List<Document>> {

    default void write(List<Document> documents) {
		accept(documents);
	}
}
```

### ETL 类图（ETL Class Diagram）

以下类图展示了 ETL 的接口与实现。

> [!quote]- 英文原文
> The following class diagram illustrates the ETL interfaces and implementations.

![ETL 类图](<assets/ETL Pipeline 03.jpg>)

*图 3 — ETL 类图（etl class diagram）*

## 本节内容（In This Section）

- [[Transformers|转换器]]

- [[Writers|写入器]]

> [!quote]- 英文原文
> - [[Transformers]]
>
> - [[Writers]]

**来源**：[ETL Pipeline](https://docs.spring.io/spring-ai/reference/rag/etl/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
