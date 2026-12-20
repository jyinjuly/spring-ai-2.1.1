---
title: 删除文档
source: https://docs.spring.io/spring-ai/reference/rag/vector-store/delete.html
source_title: Deleting Documents
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 删除文档（Deleting Documents）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Vector Store 接口提供了多种删除文档的方法，你可以按特定的文档 ID 删除数据，也可以使用过滤表达式删除数据。

> [!quote]- 英文原文
> The Vector Store interface provides multiple methods for deleting documents, allowing you to remove data either by specific document IDs or using filter expressions.

## 按文档 ID 删除（Delete by Document IDs）

删除文档最简单的方式是提供一个文档 ID 列表：

> [!quote]- 英文原文
> The simplest way to delete documents is by providing a list of document IDs:

```java
void delete(List<String> idList);
```

该方法会删除所有 ID 与所提供列表中某个 ID 匹配的文档。如果列表中的某个 ID 在存储中不存在，它将被忽略。

> [!quote]- 英文原文
> This method removes all documents whose IDs match those in the provided list. If any ID in the list doesn’t exist in the store, it will be ignored.

用法示例

> [!quote]- 英文原文
> Example usage

```java
// Create and add document
Document document = new Document("The World is Big",
    Map.of("country", "Netherlands"));
vectorStore.add(List.of(document));

// Delete document by ID
vectorStore.delete(List.of(document.getId()));
```

## 按过滤表达式删除（Delete by Filter Expression）

对于更复杂的删除条件，可以使用过滤表达式：

> [!quote]- 英文原文
> For more complex deletion criteria, you can use filter expressions:

```java
void delete(Filter.Expression filterExpression);
```

该方法接受一个 `Filter.Expression` 对象，它定义了应删除哪些文档的条件。当你需要根据文档的元数据属性来删除文档时，它尤其有用。

> [!quote]- 英文原文
> This method accepts a `Filter.Expression` object that defines the criteria for which documents should be deleted. It’s particularly useful when you need to delete documents based on their metadata properties.

用法示例

> [!quote]- 英文原文
> Example usage

```java
// Create test documents with different metadata
Document bgDocument = new Document("The World is Big",
    Map.of("country", "Bulgaria"));
Document nlDocument = new Document("The World is Big",
    Map.of("country", "Netherlands"));

// Add documents to the store
vectorStore.add(List.of(bgDocument, nlDocument));

// Delete documents from Bulgaria using filter expression
Filter.Expression filterExpression = new Filter.Expression(
    Filter.ExpressionType.EQ,
    new Filter.Key("country"),
    new Filter.Value("Bulgaria")
);
vectorStore.delete(filterExpression);

// Verify deletion with search
SearchRequest request = SearchRequest.builder()
    .query("World")
    .filterExpression("country == 'Bulgaria'")
    .build();
List<Document> results = vectorStore.similaritySearch(request);
// results will be empty as Bulgarian document was deleted
```

## 按字符串过滤表达式删除（Delete by String Filter Expression）

为方便起见，你也可以使用基于字符串的过滤表达式来删除文档：

> [!quote]- 英文原文
> For convenience, you can also delete documents using a string-based filter expression:

```java
void delete(String filterExpression);
```

该方法会在内部将提供的字符串过滤器转换为 `Filter.Expression` 对象。当你以字符串形式拥有过滤条件时，它很有用。

> [!quote]- 英文原文
> This method converts the provided string filter into a `Filter.Expression` object internally. It’s useful when you have filter criteria in string format.

用法示例

> [!quote]- 英文原文
> Example usage

```java
// Create and add documents
Document bgDocument = new Document("The World is Big",
    Map.of("country", "Bulgaria"));
Document nlDocument = new Document("The World is Big",
    Map.of("country", "Netherlands"));
vectorStore.add(List.of(bgDocument, nlDocument));

// Delete Bulgarian documents using string filter
vectorStore.delete("country == 'Bulgaria'");

// Verify remaining documents
SearchRequest request = SearchRequest.builder()
    .query("World")
    .topK(5)
    .build();
List<Document> results = vectorStore.similaritySearch(request);
// results will only contain the Netherlands document
```

## 调用删除 API 时的错误处理（Error Handling When Calling the Delete API）

所有删除方法在发生错误时都可能抛出异常：

> [!quote]- 英文原文
> All deletion methods may throw exceptions in case of errors:

最佳实践是将删除操作包裹在 try-catch 块中：

> [!quote]- 英文原文
> The best practice is to wrap delete operations in try-catch blocks:

用法示例

> [!quote]- 英文原文
> Example usage

```java
try {
    vectorStore.delete("country == 'Bulgaria'");
}
catch (Exception  e) {
    logger.error("Invalid filter expression", e);
}
```

## 文档版本管理用例（Document Versioning Use Case）

一个常见的场景是管理文档版本：你需要上传文档的新版本，同时删除旧版本。下面介绍如何使用过滤表达式处理这种情况：

> [!quote]- 英文原文
> A common scenario is managing document versions where you need to upload a new version of a document while removing the old version. Here’s how to handle this using filter expressions:

用法示例

> [!quote]- 英文原文
> Example usage

```java
// Create initial document (v1) with version metadata
Document documentV1 = new Document(
    "AI and Machine Learning Best Practices",
    Map.of(
        "docId", "AIML-001",
        "version", "1.0",
        "lastUpdated", "2024-01-01"
    )
);

// Add v1 to the vector store
vectorStore.add(List.of(documentV1));

// Create updated version (v2) of the same document
Document documentV2 = new Document(
    "AI and Machine Learning Best Practices - Updated",
    Map.of(
        "docId", "AIML-001",
        "version", "2.0",
        "lastUpdated", "2024-02-01"
    )
);

// First, delete the old version using filter expression
Filter.Expression deleteOldVersion = new Filter.Expression(
    Filter.ExpressionType.AND,
    new Filter.Expression(
        Filter.ExpressionType.EQ,
        new Filter.Key("docId"),
        new Filter.Value("AIML-001")
    ),
    new Filter.Expression(
        Filter.ExpressionType.EQ,
        new Filter.Key("version"),
        new Filter.Value("1.0")
    )
);
vectorStore.delete(deleteOldVersion);

// Add the new version
vectorStore.add(List.of(documentV2));

// Verify only v2 exists
SearchRequest request = SearchRequest.builder()
    .query("AI and Machine Learning")
    .filterExpression("docId == 'AIML-001'")
    .build();
List<Document> results = vectorStore.similaritySearch(request);
// results will contain only v2 of the document
```

你也可以使用字符串过滤表达式完成同样的操作：

> [!quote]- 英文原文
> You can also accomplish the same using the string filter expression:

用法示例

> [!quote]- 英文原文
> Example usage

```java
// Delete old version using string filter
vectorStore.delete("docId == 'AIML-001' AND version == '1.0'");

// Add new version
vectorStore.add(List.of(documentV2));
```

## 删除文档时的性能注意事项（Performance Considerations While Deleting Documents）

- 当你确切知道要删除哪些文档时，按 ID 列表删除通常更快。

- 基于过滤器的删除可能需要扫描索引以查找匹配的文档；不过，这取决于具体的向量存储实现。

- 大批量删除操作应分批执行，以免使系统不堪重负。

- 如果要根据文档属性删除文档，请考虑使用过滤表达式，而不是先收集 ID。

> [!quote]- 英文原文
> - Deleting by ID list is generally faster when you know exactly which documents to remove.
>
> - Filter-based deletion may require scanning the index to find matching documents; however, this is vector store implementation-specific.
>
> - Large deletion operations should be batched to avoid overwhelming the system.
>
> - Consider using filter expressions when deleting based on document properties rather than collecting IDs first.

**来源**：[Deleting Documents](https://docs.spring.io/spring-ai/reference/rag/vector-store/delete.html) · Spring AI 2.1.1 · 译于 2026-12-20
