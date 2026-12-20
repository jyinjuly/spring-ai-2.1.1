---
title: 文档写入器
source: https://docs.spring.io/spring-ai/reference/rag/etl/writers.html
source_title: Document Writers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 文档写入器（Document Writers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 文件（File）

`FileDocumentWriter` 是一个 `DocumentWriter` 实现，用于将一组 `Document` 对象的内容写入文件。

> [!quote]- 英文原文
> The `FileDocumentWriter` is a `DocumentWriter` implementation that writes the content of a list of `Document` objects into a file.

### 用法（Usage）

```java
@Component
class MyDocumentWriter {

    public void writeDocuments(List<Document> documents) {
        FileDocumentWriter writer = new FileDocumentWriter("output.txt", true, MetadataMode.ALL, false);
        writer.accept(documents);
    }
}
```

### 构造函数（Constructors）

`FileDocumentWriter` 提供了三个构造函数：

1. `FileDocumentWriter(String fileName)`

2. `FileDocumentWriter(String fileName, boolean withDocumentMarkers)`

3. `FileDocumentWriter(String fileName, boolean withDocumentMarkers, MetadataMode metadataMode, boolean append)`

> [!quote]- 英文原文
> The `FileDocumentWriter` provides three constructors:
>
> 1. `FileDocumentWriter(String fileName)`
>
> 2. `FileDocumentWriter(String fileName, boolean withDocumentMarkers)`
>
> 3. `FileDocumentWriter(String fileName, boolean withDocumentMarkers, MetadataMode metadataMode, boolean append)`

### 参数（Parameters）

- `fileName`：要写入文档的文件的名称。

- `withDocumentMarkers`：是否在输出中包含文档标记（默认值：false）。

- `metadataMode`：指定将哪些文档内容写入文件（默认值：MetadataMode.NONE）。

- `append`：若为 true，数据将写入文件的末尾而不是开头（默认值：false）。

> [!quote]- 英文原文
> - `fileName`: The name of the file to write the documents to.
>
> - `withDocumentMarkers`: Whether to include document markers in the output (default: false).
>
> - `metadataMode`: Specifies what document content to be written to the file (default: MetadataMode.NONE).
>
> - `append`: If true, data will be written to the end of the file rather than the beginning (default: false).

### 行为（Behavior）

`FileDocumentWriter` 处理文档的流程如下：

1. 它会为指定的文件名打开一个 FileWriter。

2. 对输入列表中的每个文档：

   - 如果 `withDocumentMarkers` 为 true，则写入一个包含文档索引和页码的文档标记。

   - 它根据指定的 `metadataMode` 写入文档的格式化内容。

3. 所有文档写入完成后，文件会被关闭。

> [!quote]- 英文原文
> The `FileDocumentWriter` processes documents as follows:
>
> 1. It opens a FileWriter for the specified file name.
>
> 2. For each document in the input list:
>
>    - If `withDocumentMarkers` is true, it writes a document marker including the document index and page numbers.
>
>    - It writes the formatted content of the document based on the specified `metadataMode`.
>
> 3. The file is closed after all documents have been written.

### 文档标记（Document Markers）

当 `withDocumentMarkers` 设置为 true 时，写入器会按以下格式为每个文档包含标记：

> [!quote]- 英文原文
> When `withDocumentMarkers` is set to true, the writer includes markers for each document in the following format:

```none
### Doc: [index], pages:[start_page_number,end_page_number]
```

### 元数据处理（Metadata Handling）

写入器使用两个特定的元数据键：

- `page_number`：表示文档的起始页码。

- `end_page_number`：表示文档的结束页码。

> [!quote]- 英文原文
> The writer uses two specific metadata keys:
>
> - `page_number`: Represents the starting page number of the document.
>
> - `end_page_number`: Represents the ending page number of the document.

这些键在写入文档标记时使用。

> [!quote]- 英文原文
> These are used when writing document markers.

### 示例（Example）

```java
List<Document> documents = // initialize your documents
FileDocumentWriter writer = new FileDocumentWriter("output.txt", true, MetadataMode.ALL, true);
writer.accept(documents);
```

这会将所有文档写入 "output.txt"，包括文档标记，使用所有可用的元数据，并在文件已存在时追加到文件末尾。

> [!quote]- 英文原文
> This will write all documents to "output.txt", including document markers, using all available metadata, and appending to the file if it already exists.

### 说明（Notes）

- 写入器使用 `FileWriter`，因此它使用操作系统的默认字符编码写入文本文件。

- 如果写入过程中发生错误，会抛出一个 `RuntimeException`，其原因为原始异常。

- `metadataMode` 参数允许控制如何将现有元数据纳入写入的内容中。

- 此写入器对于调试或创建文档集合的易读输出特别有用。

> [!quote]- 英文原文
> - The writer uses `FileWriter`, so it writes text files with the default character encoding of the operating system.
>
> - If an error occurs during writing, a `RuntimeException` is thrown with the original exception as its cause.
>
> - The `metadataMode` parameter allows control over how existing metadata is incorporated into the written content.
>
> - This writer is particularly useful for debugging or creating human-readable outputs of document collections.

## 向量存储（VectorStore）

提供与各种向量存储的集成。完整列表请参阅[[Vector Store API|向量数据库文档]]。

> [!quote]- 英文原文
> Provides integration with various vector stores. See [[Vector Store API|Vector DB Documentation]] for a full listing.

**来源**：[Document Writers](https://docs.spring.io/spring-ai/reference/rag/etl/writers.html) · Spring AI 2.1.1 · 译于 2026-12-20
