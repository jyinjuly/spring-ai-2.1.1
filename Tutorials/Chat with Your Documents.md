---
title: 与你的文档对话
source: https://docs.spring.io/spring-ai/reference/tutorials/rag.html
source_title: Chat with Your Documents
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 与你的文档对话（Chat with Your Documents）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本教程构建一个应用，使用检索增强生成（RAG）来根据你自己的文档回答问题。你只需将文档加载到向量存储一次；之后每提出一个问题，Spring AI 都会检索相关段落并将其添加到提示词中。

> [!quote]- 英文原文
> This tutorial builds an application that answers questions from a document of your own, using retrieval augmented generation (RAG).
> You load the document into a vector store once, and for every question Spring AI retrieves the relevant passages and adds them to the prompt.

它基于[[Quickstart|快速开始]]中的应用构建。

> [!quote]- 英文原文
> It builds on the application from the [[Quickstart]].

## 添加依赖（Add the Dependencies）

快速开始中的 OpenAI starter 同时提供聊天模型和嵌入模型。添加包含 `QuestionAnswerAdvisor` 的模块：

> [!quote]- 英文原文
> The OpenAI starter from the quickstart provides both a chat model and an embedding model.
> Add the module that contains the `QuestionAnswerAdvisor`:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vector-store-advisor</artifactId>
</dependency>
```

## 创建向量存储（Create a Vector Store）

向量存储保存文档的嵌入，并找出与问题最相似的嵌入。本教程使用内存中的 `SimpleVectorStore`，它不需要任何基础设施：

> [!quote]- 英文原文
> A vector store keeps the embeddings of your documents and finds the ones most similar to a question.
> This tutorial uses the in-memory `SimpleVectorStore`, which needs no infrastructure:

```java
@Configuration
class RagConfiguration {

    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore.builder(embeddingModel).build();
    }
}
```

> [!warning] 注意
> `SimpleVectorStore` 仅用于测试和演示。除此之外的任何场景，请选择一种[[Vector Stores|向量存储集成]]。本教程中其余代码无需更改。

> [!quote]- 英文原文
> `SimpleVectorStore` is meant for testing and demonstration.
> For anything else, choose one of the [[Vector Stores|vector store integrations]].
> The rest of the code in this tutorial does not change.

## 加载文档（Load a Document）

将一个文本文件（例如 `handbook.txt`）放入 `src/main/resources`。然后读取它，将其切分为数据块，并在应用启动时把这些数据块添加到向量存储中：

> [!quote]- 英文原文
> Put a text file, for example `handbook.txt`, in `src/main/resources`.
> Then read it, split it into chunks and add the chunks to the vector store when the application starts:

[loadDocuments](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.tutorials.ChatWithYourDocumentsTest.loadDocuments)  ^ub36qg

```java
@Bean
ApplicationRunner loadDocuments(VectorStore vectorStore,
        @Value("classpath:handbook.txt") Resource handbook) {
    return args -> {
        List<Document> documents = new TextReader(handbook).read();
        List<Document> chunks = TokenTextSplitter.builder().build().apply(documents);
        vectorStore.add(chunks);
    };
}
```

`add` 方法会计算每个数据块的嵌入并将其存储。切分很重要，因为问题是与数据块进行匹配的，而且每个数据块都必须能放进提示词中。

> [!quote]- 英文原文
> The `add` method computes the embedding of each chunk and stores it.
> Splitting matters because a question is matched against chunks, and a chunk has to fit in the prompt.

要读取其他格式（如 PDF 或 Markdown），请参阅[[Document Readers|文档读取器]]。

> [!quote]- 英文原文
> To read other formats, such as PDF or Markdown, see [[Document Readers]].

## 根据文档回答问题（Answer Questions from the Document）

将 `QuestionAnswerAdvisor` 添加到 `ChatClient`。对于每次请求，它都会在向量存储中搜索与问题相关的数据块，并把它们追加到用户文本中：

> [!quote]- 英文原文
> Add the `QuestionAnswerAdvisor` to the `ChatClient`.
> For each request it searches the vector store for chunks related to the question and appends them to the user text:

[answerQuestionsFromTheDocument](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.tutorials.ChatWithYourDocumentsTest.answerQuestionsFromTheDocument)  ^ajqphi

```java
@RestController
class HandbookController {

    private final ChatClient chatClient;

    HandbookController(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder
            .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build())
            .build();
    }

    @GetMapping("/ask")
    String ask(@RequestParam String question) {
        return this.chatClient.prompt()
            .user(question)
            .call()
            .content();
    }
}
```

## 运行并测试（Run and Test）

启动应用，并询问一些只有你的文档才能回答的问题：

> [!quote]- 英文原文
> Start the application and ask something that only your document can answer:

```shell
curl 'http://localhost:8080/ask?question=How+many+vacation+days+do+I+get'
```

## 调整检索设置（Tune the Retrieval）

该 advisor 接受一个 `SearchRequest`，用于控制检索多少个数据块以及它们的相似度必须达到多高：

> [!quote]- 英文原文
> The advisor accepts a `SearchRequest` that controls how many chunks are retrieved and how similar they have to be:

```java
var qaAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
    .searchRequest(SearchRequest.builder().similarityThreshold(0.8d).topK(6).build())
    .build();
```

## 后续步骤（Next Steps）

- [[Retrieval Augmented Generation|检索增强生成]]详细介绍了这些 advisor，包括按元数据过滤。

- [[Modular RAG|模块化 RAG]]展示了如何重写查询、组合检索器并对结果进行后处理。

- [[ETL Pipeline|ETL 管道]]涵盖文档的读取、转换和写入。

- [[Metadata Filters|元数据过滤器]]可以把搜索限制在你的部分数据范围内。

> [!quote]- 英文原文
> - [[Retrieval Augmented Generation]] describes the advisors in detail, including filtering by metadata.
>
> - [[Modular RAG]] shows how to rewrite queries, combine retrievers and post-process results.
>
> - [[ETL Pipeline]] covers reading, transforming and writing documents.
>
> - [[Metadata Filters]] restrict a search to part of your data.

**来源**：[Chat with Your Documents](https://docs.spring.io/spring-ai/reference/tutorials/rag.html) · Spring AI 2.1.1 · 译于 2026-12-20
