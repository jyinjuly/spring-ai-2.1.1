---
title: Anthropic 引用
source: https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/citations.html
source_title: Anthropic Citations
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Anthropic 引用（Anthropic Citations）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Anthropic 的[引用 API](https://docs.anthropic.com/en/docs/build-with-claude/citations)允许 Claude 在生成响应时引用所提供文档中的特定部分。当提示词中包含引用文档时，Claude 可以引用源材料，并且响应元数据中会返回引用元数据（字符范围、页码或内容块）。

> [!quote]- 英文原文
> Anthropic’s [Citations API](https://docs.anthropic.com/en/docs/build-with-claude/citations) allows Claude to reference specific parts of provided documents when generating responses. When citation documents are included in a prompt, Claude can cite the source material, and citation metadata (character ranges, page numbers, or content blocks) is returned in the response metadata.

引用有助于改进：

- **准确性验证**：用户可以将 Claude 的响应与源材料进行核对

- **透明度**：准确了解文档的哪些部分影响了响应

- **合规性**：满足受监管行业对来源署名的要求

- **信任**：通过展示信息出处来建立信心

> [!quote]- 英文原文
> Citations help improve:
>
> - **Accuracy verification**: Users can verify Claude’s responses against source material
>
> - **Transparency**: See exactly which parts of documents informed the response
>
> - **Compliance**: Meet requirements for source attribution in regulated industries
>
> - **Trust**: Build confidence by showing where information came from

> [!note] 说明
> **支持的模型**
>
> 所有当前可用的 Claude 模型都支持引用。
>
> **文档类型**
>
> 支持三种类型的引用文档：
>
> - **纯文本**：带字符级引用的文本内容
>
> - **PDF**：带页面级引用的 PDF 文档
>
> - **自定义内容**：带块级引用的用户定义内容块

> [!quote]- 英文原文
> **Supported Models**
>
> All active Claude models support citations.
>
> **Document Types**
>
> Three types of citation documents are supported:
>
> - **Plain Text**: Text content with character-level citations
>
> - **PDF**: PDF documents with page-level citations
>
> - **Custom Content**: User-defined content blocks with block-level citations

## 创建引用文档（Creating Citation Documents）

使用 `AnthropicCitationDocument` 构建器创建可被引用的文档：

> [!quote]- 英文原文
> Use the `AnthropicCitationDocument` builder to create documents that can be cited:

### 纯文本文档（Plain Text Documents）

```java
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .plainText("The Eiffel Tower was completed in 1889 in Paris, France. " +
               "It stands 330 meters tall and was designed by Gustave Eiffel.")
    .title("Eiffel Tower Facts")
    .citationsEnabled(true)
    .build();
```

### PDF 文档（PDF Documents）

```java
// From file path
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .pdfFile("path/to/document.pdf")
    .title("Technical Specification")
    .citationsEnabled(true)
    .build();

// From byte array
byte[] pdfBytes = loadPdfBytes();
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .pdf(pdfBytes)
    .title("Product Manual")
    .citationsEnabled(true)
    .build();
```

### 自定义内容块（Custom Content Blocks）

如需细粒度的引用控制，请使用自定义内容块：

> [!quote]- 英文原文
> For fine-grained citation control, use custom content blocks:

```java
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .customContent(
        "The Great Wall of China is approximately 21,196 kilometers long.",
        "It was built over many centuries, starting in the 7th century BC.",
        "The wall was constructed to protect Chinese states from invasions."
    )
    .title("Great Wall Facts")
    .citationsEnabled(true)
    .build();
```

## 在请求中使用引用（Using Citations in Requests）

在聊天选项中包含引用文档：

> [!quote]- 英文原文
> Include citation documents in your chat options:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "When was the Eiffel Tower built and how tall is it?",
        AnthropicChatOptions.builder()
            .model("claude-sonnet-4-6")
            .maxTokens(1024)
            .citationDocuments(document)
            .build()
    )
);
```

### 多个文档（Multiple Documents）

你可以提供多个文档供 Claude 引用：

> [!quote]- 英文原文
> You can provide multiple documents for Claude to reference:

```java
AnthropicCitationDocument parisDoc = AnthropicCitationDocument.builder()
    .plainText("Paris is the capital city of France with a population of 2.1 million.")
    .title("Paris Information")
    .citationsEnabled(true)
    .build();

AnthropicCitationDocument eiffelDoc = AnthropicCitationDocument.builder()
    .plainText("The Eiffel Tower was designed by Gustave Eiffel for the 1889 World's Fair.")
    .title("Eiffel Tower History")
    .citationsEnabled(true)
    .build();

ChatResponse response = chatModel.call(
    new Prompt(
        "What is the capital of France and who designed the Eiffel Tower?",
        AnthropicChatOptions.builder()
            .model("claude-sonnet-4-6")
            .citationDocuments(parisDoc, eiffelDoc)
            .build()
    )
);
```

## 缓存引用文档（Caching Citation Documents）

引用文档会作为第一条用户消息的一部分发送，通常较大且在各次请求之间完全相同，因此非常适合[[Prompt Caching|提示词缓存]]。当启用的缓存策略不是 `NONE` 或 `TOOLS_ONLY` 时，会在最后一个引用文档块上放置一个缓存断点。该断点覆盖请求中的所有文档，Anthropic 会在发送相同文档的后续请求中从缓存读取它们。

> [!quote]- 英文原文
> Citation documents are sent as part of the first user message and are typically large and identical across requests, which makes them a natural fit for [[Prompt Caching|prompt caching]]. When a cache strategy other than `NONE` or `TOOLS_ONLY` is active, a cache breakpoint is placed on the last citation document block. The breakpoint covers all documents in the request, and Anthropic reads them from cache on subsequent requests that send the same documents.

```java
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .pdf(pdfBytes)
    .title("Annual Report")
    .citationsEnabled(true)
    .build();

AnthropicChatOptions options = AnthropicChatOptions.builder()
    .citationDocuments(document)
    .cacheOptions(AnthropicCacheOptions.builder()
        .strategy(AnthropicCacheStrategy.SYSTEM_ONLY)
        .build())
    .build();
```

文档断点使用 `MessageType.SYSTEM` 的 TTL，并占用每次请求允许的四个缓存断点之一。`TOOLS_ONLY` 不会缓存文档，因为若在文档块上放置断点，还会缓存位于它之前的系统提示词。

> [!quote]- 英文原文
> The document breakpoint uses the `MessageType.SYSTEM` TTL and consumes one of the four cache breakpoints allowed per request. `TOOLS_ONLY` does not cache documents, because a breakpoint on a document block would also cache the system prompt that precedes it.

在多轮对话中，文档只会附加到第一条用户消息上，因此随着对话增长，已缓存的前缀保持稳定。

> [!quote]- 英文原文
> In a multi-turn conversation the documents are attached only to the first user message, so the cached prefix stays stable as the conversation grows.

## 访问引用（Accessing Citations）

引用通过响应元数据返回：

> [!quote]- 英文原文
> Citations are returned in the response metadata:

```java
ChatResponse response = chatModel.call(prompt);

// Get citations from metadata
List<Citation> citations = (List<Citation>) response.getMetadata().get("citations");

// Optional: Get citation count directly from metadata
Integer citationCount = (Integer) response.getMetadata().get("citationCount");
System.out.println("Total citations: " + citationCount);

// Process each citation
for (Citation citation : citations) {
    System.out.println("Document: " + citation.getDocumentTitle());
    System.out.println("Location: " + citation.getLocationDescription());
    System.out.println("Cited text: " + citation.getCitedText());
    System.out.println("Document index: " + citation.getDocumentIndex());
    System.out.println();
}
```

## 引用类型（Citation Types）

引用所包含的位置信息因文档类型而异：

> [!quote]- 英文原文
> Citations contain different location information depending on the document type:

### 字符位置（纯文本）（Character Location (Plain Text)）

对于纯文本文档，引用包含字符索引：

> [!quote]- 英文原文
> For plain text documents, citations include character indices:

```java
Citation citation = citations.get(0);
if (citation.getType() == Citation.LocationType.CHAR_LOCATION) {
    int start = citation.getStartCharIndex();
    int end = citation.getEndCharIndex();
    String text = citation.getCitedText();
    System.out.println("Characters " + start + "-" + end + ": " + text);
}
```

### 页面位置（PDF）（Page Location (PDF)）

对于 PDF 文档，引用包含页码：

> [!quote]- 英文原文
> For PDF documents, citations include page numbers:

```java
Citation citation = citations.get(0);
if (citation.getType() == Citation.LocationType.PAGE_LOCATION) {
    int startPage = citation.getStartPageNumber();
    int endPage = citation.getEndPageNumber();
    System.out.println("Pages " + startPage + "-" + endPage);
}
```

### 内容块位置（自定义内容）（Content Block Location (Custom Content)）

对于自定义内容，引用会指向特定的内容块：

> [!quote]- 英文原文
> For custom content, citations reference specific content blocks:

```java
Citation citation = citations.get(0);
if (citation.getType() == Citation.LocationType.CONTENT_BLOCK_LOCATION) {
    int startBlock = citation.getStartBlockIndex();
    int endBlock = citation.getEndBlockIndex();
    System.out.println("Content blocks " + startBlock + "-" + endBlock);
}
```

## 完整示例（Complete Example）

下面是一个演示引用用法的完整示例：

> [!quote]- 英文原文
> Here’s a complete example demonstrating citation usage:

```java
// Create a citation document
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .plainText("Spring AI is an application framework for AI engineering. " +
               "It provides a Spring-friendly API for developing AI applications. " +
               "The framework includes abstractions for chat models, embedding models, " +
               "and vector databases.")
    .title("Spring AI Overview")
    .citationsEnabled(true)
    .build();

// Call the model with the document
ChatResponse response = chatModel.call(
    new Prompt(
        "What is Spring AI?",
        AnthropicChatOptions.builder()
            .model("claude-sonnet-4-6")
            .maxTokens(1024)
            .citationDocuments(document)
            .build()
    )
);

// Display the response
System.out.println("Response: " + response.getResult().getOutput().getText());
System.out.println("\nCitations:");

// Process citations
List<Citation> citations = (List<Citation>) response.getMetadata().get("citations");

if (citations != null && !citations.isEmpty()) {
    for (int i = 0; i < citations.size(); i++) {
        Citation citation = citations.get(i);
        System.out.println("\n[" + (i + 1) + "] " + citation.getDocumentTitle());
        System.out.println("    Location: " + citation.getLocationDescription());
        System.out.println("    Text: " + citation.getCitedText());
    }
} else {
    System.out.println("No citations were provided in the response.");
}
```

## 最佳实践（Best Practices）

1. **使用描述性标题**：为引用文档提供有意义的标题，以帮助用户在引用中识别来源。

2. **检查引用是否为空**：并非所有响应都会包含引用，因此访问前应始终验证引用元数据是否存在。

3. **考虑文档大小**：较大的文档提供更多上下文，但会消耗更多输入令牌，并可能影响响应时间。

4. **利用多个文档**：当回答涉及多个来源的问题时，应在单个请求中提供所有相关文档，而不是进行多次调用。

5. **使用合适的文档类型**：简单内容选择纯文本，现有文档选择 PDF；当需要细粒度控制引用粒度时，选择自定义内容块。

> [!quote]- 英文原文
> 1. **Use descriptive titles**: Provide meaningful titles for citation documents to help users identify sources in the citations.
>
> 2. **Check for null citations**: Not all responses will include citations, so always validate the citations metadata exists before accessing it.
>
> 3. **Consider document size**: Larger documents provide more context but consume more input tokens and may affect response time.
>
> 4. **Leverage multiple documents**: When answering questions that span multiple sources, provide all relevant documents in a single request rather than making multiple calls.
>
> 5. **Use appropriate document types**: Choose plain text for simple content, PDF for existing documents, and custom content blocks when you need fine-grained control over citation granularity.

## 引用文档选项（Citation Document Options）

### 上下文字段（Context Field）

可以选择提供有关文档的上下文；这些上下文不会被引用，但可以引导 Claude 的理解：

> [!quote]- 英文原文
> Optionally provide context about the document that won’t be cited but can guide Claude’s understanding:

```java
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .plainText("...")
    .title("Legal Contract")
    .context("This is a merger agreement dated January 2024 between Company A and Company B")
    .build();
```

### 控制引用（Controlling Citations）

默认情况下，所有文档均禁用引用（选择加入行为）。要启用引用，请显式设置 `citationsEnabled(true)`：

> [!quote]- 英文原文
> By default, citations are disabled for all documents (opt-in behavior). To enable citations, explicitly set `citationsEnabled(true)`:

```java
AnthropicCitationDocument document = AnthropicCitationDocument.builder()
    .plainText("The Eiffel Tower was completed in 1889...")
    .title("Historical Facts")
    .citationsEnabled(true)  // Explicitly enable citations for this document
    .build();
```

你也可以提供不带引用的文档作为背景上下文：

> [!quote]- 英文原文
> You can also provide documents without citations for background context:

```java
AnthropicCitationDocument backgroundDoc = AnthropicCitationDocument.builder()
    .plainText("Background information about the industry...")
    .title("Context Document")
    // citationsEnabled defaults to false - Claude will use this but not cite it
    .build();
```

> [!note] 说明
> Anthropic 要求同一请求中所有文档的引用设置保持一致。你不能在同一请求中混用启用引用和禁用引用的文档。

> [!quote]- 英文原文
> Anthropic requires consistent citation settings across all documents in a request. You cannot mix citation-enabled and citation-disabled documents in the same request.

**来源**：[Anthropic Citations](https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/citations.html) · Spring AI 2.1.1 · 译于 2026-12-20
