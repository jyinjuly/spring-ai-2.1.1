---
title: 文档转换器
source: https://docs.spring.io/spring-ai/reference/rag/etl/transformers.html
source_title: Document Transformers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 文档转换器（Document Transformers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 文本拆分器（TextSplitter）

`TextSplitter` 是一个抽象基类，用于帮助将文档拆分，以适配 AI 模型的上下文窗口。

> [!quote]- 英文原文
> The `TextSplitter` an abstract base class that helps divides documents to fit the AI model’s context window.

## Token 文本拆分器（TokenTextSplitter）

`TokenTextSplitter` 是 `TextSplitter` 的一种实现，它根据 token 数量将文本拆分为数据块（chunk）。
它支持可配置的编码类型（例如 `CL100K_BASE`、`P50K_BASE`、`O200K_BASE`），默认为 `CL100K_BASE`。

> [!quote]- 英文原文
> The `TokenTextSplitter` is an implementation of `TextSplitter` that splits text into chunks based on token count.
> It supports configurable encoding types (e.g., `CL100K_BASE`, `P50K_BASE`, `O200K_BASE`) and defaults to `CL100K_BASE`.

### 用法（Usage）

#### 基本用法（Basic Usage）

```java
@Component
class MyTokenTextSplitter {

    public List<Document> splitDocuments(List<Document> documents) {
        TokenTextSplitter splitter = TokenTextSplitter.builder().build();
        return splitter.apply(documents);
    }

    public List<Document> splitCustomized(List<Document> documents) {
        TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(1000)
            .withMinChunkSizeChars(400)
            .withMinChunkLengthToEmbed(10)
            .withMaxNumChunks(5000)
            .withKeepSeparator(true)
            .build();
        return splitter.apply(documents);
    }
}
```

#### 自定义编码类型（Custom Encoding Type）

你可以配置用于分词的编码类型。
这在处理使用不同分词器的模型时很有用：

> [!quote]- 英文原文
> You can configure the encoding type used for tokenization.
> This is useful when working with models that use different tokenizers:

```java
TokenTextSplitter splitter = TokenTextSplitter.builder()
    .withEncodingType(EncodingType.O200K_BASE)
    .withChunkSize(1000)
    .build();
```

#### 自定义标点符号（Custom Punctuation Marks）

你可以自定义用于将文本拆分为具有语义意义的数据块的标点符号。
这对于国际化特别有用：

> [!quote]- 英文原文
> You can customize the punctuation marks used for splitting text into semantically meaningful chunks.
> This is particularly useful for internationalization:

```java
@Component
class MyInternationalTextSplitter {

    public List<Document> splitChineseText(List<Document> documents) {
        // Use Chinese punctuation marks
        TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(800)
            .withMinChunkSizeChars(350)
            .withPunctuationMarks(List.of('。', '？', '！', '；'))  // Chinese punctuation
            .build();

        return splitter.apply(documents);
    }

    public List<Document> splitWithCustomMarks(List<Document> documents) {
        // Mix of English and other punctuation marks
        TokenTextSplitter splitter = TokenTextSplitter.builder()
            .withChunkSize(800)
            .withPunctuationMarks(List.of('.', '?', '!', '\n', ';', ':', '。'))
            .build();

        return splitter.apply(documents);
    }
}
```

#### 数据块重叠（Chunk Overlap）

默认情况下，相邻数据块不共享任何文本。
落在数据块边界上的句子会被拆到两个数据块中，两个数据块都无法完整包含它。
设置数据块重叠，可以让每个数据块都以它前一个数据块末尾的若干 token 开头：

> [!quote]- 英文原文
> By default, consecutive chunks share no text.
> A sentence that falls on a chunk boundary is then split across two chunks, and neither chunk holds it whole.
> Set a chunk overlap to have each chunk start with the last tokens of the chunk before it:

```java
TokenTextSplitter splitter = TokenTextSplitter.builder()
    .withChunkSize(800)
    .withChunkOverlap(100)
    .build();
```

有了重叠后，靠近边界处的文本（例如 "set the timeout to 30 seconds"）会完整地出现在至少一个数据块中，因此搜索可以找到它。
重叠部分计入数据块大小，因此数据块永远不会大于 `chunkSize`。
共享的 token 在它出现的每个数据块中都会被存储和嵌入一次，这会增加存储和嵌入成本。
重叠必须大于或等于零，且小于 `chunkSize`。

> [!quote]- 英文原文
> With overlap, text near a boundary, such as "set the timeout to 30 seconds", appears whole in at least one chunk, so a search can find it.
> The overlap counts toward the chunk size, so chunks never grow larger than `chunkSize`.
> The shared tokens are stored and embedded once per chunk they appear in, which adds to storage and embedding cost.
> The overlap must be zero or more and less than `chunkSize`.

### 配置（Configuration）

使用 `TokenTextSplitter.builder()` 创建实例。
所有构造函数均已弃用，建议改用 builder。

> [!quote]- 英文原文
> Use `TokenTextSplitter.builder()` to create instances.
> All constructors are deprecated in favor of the builder.

### 参数（Parameters）

- `encodingType`：要使用的分词器编码类型（默认：`CL100K_BASE`）。支持的取值包括 `CL100K_BASE`、`P50K_BASE` 和 `O200K_BASE`。

- `chunkSize`：每个文本数据块的目标大小，以 token 为单位（默认：800）。

- `chunkOverlap`：每个数据块从它前一个数据块末尾重复的 token 数量（默认：0，不重叠）。

- `minChunkSizeChars`：每个文本数据块的最小大小，以字符为单位（默认：350）。

- `minChunkLengthToEmbed`：要包含的数据块的最小长度（默认：5）。

- `maxNumChunks`：从一段文本中生成的最大数据块数量（默认：10000）。

- `keepSeparator`：是否在数据块中保留分隔符（如换行符）（默认：true）。

- `punctuationMarks`：用作拆分句子边界的字符列表（默认：`.`、`?`、`!`、`\n`）。

> [!quote]- 英文原文
> - `encodingType`: The tokenizer encoding type to use (default: `CL100K_BASE`).
>   Supported values include `CL100K_BASE`, `P50K_BASE`, and `O200K_BASE`.
>
> - `chunkSize`: The target size of each text chunk in tokens (default: 800).
>
> - `chunkOverlap`: The number of tokens each chunk repeats from the end of the chunk before it (default: 0, no overlap).
>
> - `minChunkSizeChars`: The minimum size of each text chunk in characters (default: 350).
>
> - `minChunkLengthToEmbed`: The minimum length of a chunk to be included (default: 5).
>
> - `maxNumChunks`: The maximum number of chunks to generate from a text (default: 10000).
>
> - `keepSeparator`: Whether to keep separators (like newlines) in the chunks (default: true).
>
> - `punctuationMarks`: List of characters to use as sentence boundaries for splitting (default: `.`, `?`, `!`, `\n`).

### 行为（Behavior）

`TokenTextSplitter` 按以下方式处理文本内容：

1. 它使用配置的 `encodingType`（默认为 `CL100K_BASE`）将输入文本编码为 token。

2. 它根据 `chunkSize` 将编码后的文本拆分为数据块。

3. 对于每个数据块：

    a. 它将数据块解码回文本。

    b. **仅当 token 总数超过数据块大小时**，它才会在 `minChunkSizeChars` 之后尝试寻找合适的断点（使用配置的 `punctuationMarks`）。

    c. 如果找到断点，它会在该处截断数据块。

    d. 它会对数据块进行修剪，并根据 `keepSeparator` 设置选择性地移除换行符。

    e. 如果得到的数据块长于 `minChunkLengthToEmbed`，就把它加入输出。

    f. 下一个数据块从当前数据块结束处开始；如果设置了重叠，则从 `chunkOverlap` 个 token 之前开始。

4. 此过程持续进行，直到所有 token 都被处理完或达到 `maxNumChunks`。

5. 如果剩余文本长于 `minChunkLengthToEmbed`，则将其作为最后一个数据块加入。

> [!quote]- 英文原文
> The `TokenTextSplitter` processes text content as follows:
>
> 1. It encodes the input text into tokens using the configured `encodingType` (`CL100K_BASE` by default).
>
> 2. It splits the encoded text into chunks based on the `chunkSize`.
>
> 3. For each chunk:
>
>     a. It decodes the chunk back into text.
>
>     b. **Only if the total token count exceeds the chunk size**, it attempts to find a suitable break point (using the configured `punctuationMarks`) after the `minChunkSizeChars`.
>
>     c. If a break point is found, it truncates the chunk at that point.
>
>     d. It trims the chunk and optionally removes newline characters based on the `keepSeparator` setting.
>
>     e. If the resulting chunk is longer than `minChunkLengthToEmbed`, it’s added to the output.
>
>     f. The next chunk starts where this one ended, or `chunkOverlap` tokens earlier when an overlap is set.
>
> 4. This process continues until all tokens are processed or `maxNumChunks` is reached.
>
> 5. Any remaining text is added as a final chunk if it’s longer than `minChunkLengthToEmbed`.

> [!important] 重要
> 基于标点的拆分仅在 token 数量超过数据块大小时适用。
> 与数据块大小完全相等或更小的文本会作为单个数据块返回，不会基于标点进行截断。
> 这样可以避免对短文本进行不必要的拆分。

> [!quote]- 英文原文
> Punctuation-based splitting only applies when the token count exceeds the chunk size.
> Text that exactly matches or is smaller than the chunk size is returned as a single chunk without punctuation-based truncation.
> This prevents unnecessary splitting of small texts.

### 示例（Example）

```java
Document doc1 = new Document("This is a long piece of text that needs to be split into smaller chunks for processing.",
        Map.of("source", "example.txt"));
Document doc2 = new Document("Another document with content that will be split based on token count.",
        Map.of("source", "example2.txt"));

TokenTextSplitter splitter = TokenTextSplitter.builder().build();
List<Document> splitDocuments = splitter.apply(List.of(doc1, doc2));

for (Document doc : splitDocuments) {
    System.out.println("Chunk: " + doc.getText());
    System.out.println("Metadata: " + doc.getMetadata());
}
```

### 说明（Notes）

- `TokenTextSplitter` 使用 `jtokkit` 库和配置的编码（默认为 `CL100K_BASE`）来统计 token；可通过 builder 的 `withEncodingType()` 方法设置另一种编码。

- 拆分器会尽可能在句子边界处断开，以创建具有语义意义的数据块。

- 原始文档的元数据会被保留，并复制到由该文档派生的所有数据块中。

- 如果 `copyContentFormatter` 设为 `true`（默认行为），原始文档的内容格式化器（如果已设置）也会被复制到派生出的数据块中。

- 这个拆分器特别适用于为有 token 限制的大语言模型准备文本，确保每个数据块都在模型的处理能力范围内。

- **自定义标点符号**：默认标点符号（`.`、`?`、`!`、`\n`）对英文文本效果很好。
  对于其他语言或专业内容，可使用 builder 的 `withPunctuationMarks()` 方法自定义标点符号。

- **性能考虑**：虽然拆分器可以处理任意数量的标点符号，但为了获得最佳性能，建议将列表保持得尽可能小（20 个字符以下），因为每个数据块都会检查每个标记。

- **可扩展性**：`getLastPunctuationIndex(String)` 方法是 `protected` 的，允许子类为专门的用例覆盖标点检测逻辑。

- **小文本处理**：从 2.0 版开始，小文本（token 数量等于或小于数据块大小）不再在标点处拆分，避免对已经符合大小限制的内容进行不必要的切分。

> [!quote]- 英文原文
> - The `TokenTextSplitter` counts tokens with the `jtokkit` library and the configured encoding, `CL100K_BASE` by default; set another one with the builder’s `withEncodingType()` method.
>
> - The splitter attempts to create semantically meaningful chunks by breaking at sentence boundaries where possible.
>
> - Metadata from the original documents is preserved and copied to all chunks derived from that document.
>
> - The content formatter (if set) from the original document is also copied to the derived chunks if `copyContentFormatter` is set to `true` (default behavior).
>
> - This splitter is particularly useful for preparing text for large language models that have token limits, ensuring that each chunk is within the model’s processing capacity.
>
> - **Custom Punctuation Marks**: The default punctuation marks (`.`, `?`, `!`, `\n`) work well for English text.
>   For other languages or specialized content, customize the punctuation marks using the builder’s `withPunctuationMarks()` method.
>
> - **Performance Consideration**: While the splitter can handle any number of punctuation marks, it’s recommended to keep the list reasonably small (under 20 characters) for optimal performance, as each mark is checked for every chunk.
>
> - **Extensibility**: The `getLastPunctuationIndex(String)` method is `protected`, allowing subclasses to override the punctuation detection logic for specialized use cases.
>
> - **Small Text Handling**: As of version 2.0, small texts (with token count at or below the chunk size) are no longer split at punctuation marks, preventing unnecessary fragmentation of content that already fits within the size limits.

## 内容格式转换器（ContentFormatTransformer）

确保所有文档的内容格式统一。

> [!quote]- 英文原文
> Ensures uniform content formats across all documents.

## 关键词元数据增强器（KeywordMetadataEnricher）

`KeywordMetadataEnricher` 是一个 `DocumentTransformer`，它使用生成式 AI 模型从文档内容中提取关键词，并将它们添加为元数据。

> [!quote]- 英文原文
> The `KeywordMetadataEnricher` is a `DocumentTransformer` that uses a generative AI model to extract keywords from document content and add them as metadata.

### 用法（Usage）

```java
@Component
class MyKeywordEnricher {

    private final ChatModel chatModel;

    MyKeywordEnricher(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    List<Document> enrichDocuments(List<Document> documents) {
        KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
                .keywordCount(5)
                .build();

        // Or use custom templates
        KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
               .keywordsTemplate(YOUR_CUSTOM_TEMPLATE)
               .build();

        return enricher.apply(documents);
    }
}
```

### 构造函数选项（Constructor Options）

`KeywordMetadataEnricher` 提供两种构造函数选项：

1. `KeywordMetadataEnricher(ChatModel chatModel, int keywordCount)`：使用默认模板并提取指定数量的关键词。

2. `KeywordMetadataEnricher(ChatModel chatModel, PromptTemplate keywordsTemplate)`：使用自定义模板提取关键词。

> [!quote]- 英文原文
> The `KeywordMetadataEnricher` provides two constructor options:
>
> 1. `KeywordMetadataEnricher(ChatModel chatModel, int keywordCount)`: To use the default template and extract a specified number of keywords.
>
> 2. `KeywordMetadataEnricher(ChatModel chatModel, PromptTemplate keywordsTemplate)`: To use a custom template for keyword extraction.

### 行为（Behavior）

`KeywordMetadataEnricher` 按以下方式处理文档：

1. 对于每个输入文档，它使用文档内容创建提示词。

2. 它将此提示词发送给提供的 `ChatModel` 以生成关键词。

3. 生成的关键词会以键 "excerpt_keywords" 添加到文档的元数据中。

4. 返回增强后的文档。

> [!quote]- 英文原文
> The `KeywordMetadataEnricher` processes documents as follows:
>
> 1. For each input document, it creates a prompt using the document’s content.
>
> 2. It sends this prompt to the provided `ChatModel` to generate keywords.
>
> 3. The generated keywords are added to the document’s metadata under the key "excerpt_keywords".
>
> 4. The enriched documents are returned.

### 自定义（Customization）

你可以使用默认模板，也可以通过 `keywordsTemplate` 参数自定义模板。
默认模板为：

> [!quote]- 英文原文
> You can use the default template or customize the template through the keywordsTemplate parameter.
> The default template is:

```java
\{context_str}. Give %s unique keywords for this document. Format as comma separated. Keywords:
```

其中 `{context_str}` 会被替换为文档内容，`%s` 会被替换为指定的关键词数量。

> [!quote]- 英文原文
> Where `{context_str}` is replaced with the document content, and `%s` is replaced with the specified keyword count.

### 示例（Example）

```java
ChatModel chatModel = // initialize your chat model
KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
                .keywordCount(5)
                .build();

// Or use custom templates
KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
                .keywordsTemplate(new PromptTemplate("Extract 5 important keywords from the following text and separate them with commas:\n{context_str}"))
                .build();

Document doc = new Document("This is a document about artificial intelligence and its applications in modern technology.");

List<Document> enrichedDocs = enricher.apply(List.of(this.doc));

Document enrichedDoc = this.enrichedDocs.get(0);
String keywords = (String) this.enrichedDoc.getMetadata().get("excerpt_keywords");
System.out.println("Extracted keywords: " + keywords);
```

### 说明（Notes）

- `KeywordMetadataEnricher` 需要可正常工作的 `ChatModel` 来生成关键词。

- 关键词数量必须为 1 或更大。

- 该增强器会为每个处理过的文档添加 "excerpt_keywords" 元数据字段。

- 生成的关键词以逗号分隔的字符串返回。

- 该增强器特别适用于提高文档的可搜索性，以及为文档生成标签或类别。

- 在 Builder 模式中，如果设置了 `keywordsTemplate` 参数，则 `keywordCount` 参数将被忽略。

> [!quote]- 英文原文
> - The `KeywordMetadataEnricher` requires a functioning `ChatModel` to generate keywords.
>
> - The keyword count must be 1 or greater.
>
> - The enricher adds the "excerpt_keywords" metadata field to each processed document.
>
> - The generated keywords are returned as a comma-separated string.
>
> - This enricher is particularly useful for improving document searchability and for generating tags or categories for documents.
>
> - In the Builder pattern, if the `keywordsTemplate` parameter is set, the `keywordCount` parameter will be ignored.

## 摘要元数据增强器（SummaryMetadataEnricher）

`SummaryMetadataEnricher` 是一个 `DocumentTransformer`，它使用生成式 AI 模型为文档创建摘要，并将它们添加为元数据。
它既可以生成当前文档的摘要，也可以生成相邻文档（前一个和后一个）的摘要。

> [!quote]- 英文原文
> The `SummaryMetadataEnricher` is a `DocumentTransformer` that uses a generative AI model to create summaries for documents and add them as metadata.
> It can generate summaries for the current document, as well as adjacent documents (previous and next).

### 用法（Usage）

```java
@Configuration
class EnricherConfig {

    @Bean
    public SummaryMetadataEnricher summaryMetadata(OpenAiChatModel aiClient) {
        return new SummaryMetadataEnricher(aiClient,
            List.of(SummaryType.PREVIOUS, SummaryType.CURRENT, SummaryType.NEXT));
    }
}

@Component
class MySummaryEnricher {

    private final SummaryMetadataEnricher enricher;

    MySummaryEnricher(SummaryMetadataEnricher enricher) {
        this.enricher = enricher;
    }

    List<Document> enrichDocuments(List<Document> documents) {
        return this.enricher.apply(documents);
    }
}
```

### 构造函数（Constructor）

`SummaryMetadataEnricher` 提供两个构造函数：

1. `SummaryMetadataEnricher(ChatModel chatModel, List<SummaryType> summaryTypes)`

2. `SummaryMetadataEnricher(ChatModel chatModel, List<SummaryType> summaryTypes, String summaryTemplate, MetadataMode metadataMode)`

> [!quote]- 英文原文
> The `SummaryMetadataEnricher` provides two constructors:
>
> 1. `SummaryMetadataEnricher(ChatModel chatModel, List<SummaryType> summaryTypes)`
>
> 2. `SummaryMetadataEnricher(ChatModel chatModel, List<SummaryType> summaryTypes, String summaryTemplate, MetadataMode metadataMode)`

### 参数（Parameters）

- `chatModel`：用于生成摘要的 AI 模型。

- `summaryTypes`：一组 `SummaryType` 枚举值，指示要生成哪些摘要（PREVIOUS、CURRENT、NEXT）。

- `summaryTemplate`：用于生成摘要的自定义模板（可选）。

- `metadataMode`：指定在生成摘要时如何处理文档元数据（可选）。

> [!quote]- 英文原文
> - `chatModel`: The AI model used for generating summaries.
>
> - `summaryTypes`: A list of `SummaryType` enum values indicating which summaries to generate (PREVIOUS, CURRENT, NEXT).
>
> - `summaryTemplate`: A custom template for summary generation (optional).
>
> - `metadataMode`: Specifies how to handle document metadata when generating summaries (optional).

### 行为（Behavior）

`SummaryMetadataEnricher` 按以下方式处理文档：

1. 对于每个输入文档，它使用文档内容以及指定的摘要模板创建提示词。

2. 它将此提示词发送给提供的 `ChatModel` 以生成摘要。

3. 根据指定的 `summaryTypes`，它会为每个文档添加以下元数据：

    - `section_summary`：当前文档的摘要。

    - `prev_section_summary`：前一个文档的摘要（如果可用且已请求）。

    - `next_section_summary`：后一个文档的摘要（如果可用且已请求）。

4. 返回增强后的文档。

> [!quote]- 英文原文
> The `SummaryMetadataEnricher` processes documents as follows:
>
> 1. For each input document, it creates a prompt using the document’s content and the specified summary template.
>
> 2. It sends this prompt to the provided `ChatModel` to generate a summary.
>
> 3. Depending on the specified `summaryTypes`, it adds the following metadata to each document:
>
>     - `section_summary`: Summary of the current document.
>
>     - `prev_section_summary`: Summary of the previous document (if available and requested).
>
>     - `next_section_summary`: Summary of the next document (if available and requested).
>
> 4. The enriched documents are returned.

### 自定义（Customization）

可以通过提供自定义的 `summaryTemplate` 来自定义摘要生成提示词。
默认模板为：

> [!quote]- 英文原文
> The summary generation prompt can be customized by providing a custom `summaryTemplate`.
> The default template is:

```java
"""
Here is the content of the section:
{context_str}

Summarize the key topics and entities of the section.

Summary:
"""
```

### 示例（Example）

```java
ChatModel chatModel = // initialize your chat model
SummaryMetadataEnricher enricher = new SummaryMetadataEnricher(chatModel,
    List.of(SummaryType.PREVIOUS, SummaryType.CURRENT, SummaryType.NEXT));

Document doc1 = new Document("Content of document 1");
Document doc2 = new Document("Content of document 2");

List<Document> enrichedDocs = enricher.apply(List.of(this.doc1, this.doc2));

// Check the metadata of the enriched documents
for (Document doc : enrichedDocs) {
    System.out.println("Current summary: " + doc.getMetadata().get("section_summary"));
    System.out.println("Previous summary: " + doc.getMetadata().get("prev_section_summary"));
    System.out.println("Next summary: " + doc.getMetadata().get("next_section_summary"));
}
```

提供的示例演示了预期行为：

- 对于包含两个文档的列表，两个文档都会收到 `section_summary`。

- 第一个文档会收到 `next_section_summary`，但没有 `prev_section_summary`。

- 第二个文档会收到 `prev_section_summary`，但没有 `next_section_summary`。

- 第一个文档的 `section_summary` 与第二个文档的 `prev_section_summary` 相匹配。

- 第一个文档的 `next_section_summary` 与第二个文档的 `section_summary` 相匹配。

> [!quote]- 英文原文
> The provided example demonstrates the expected behavior:
>
> - For a list of two documents, both documents receive a `section_summary`.
>
> - The first document receives a `next_section_summary` but no `prev_section_summary`.
>
> - The second document receives a `prev_section_summary` but no `next_section_summary`.
>
> - The `section_summary` of the first document matches the `prev_section_summary` of the second document.
>
> - The `next_section_summary` of the first document matches the `section_summary` of the second document.

### 说明（Notes）

- `SummaryMetadataEnricher` 需要可正常工作的 `ChatModel` 来生成摘要。

- 该增强器可以处理任意大小的文档列表，并妥善处理第一个和最后一个文档的边界情况。

- 这个增强器特别适用于创建上下文感知的摘要，有助于更好地理解序列中文档之间的关联。

- `MetadataMode` 参数允许控制如何将现有元数据纳入摘要生成过程。

> [!quote]- 英文原文
> - The `SummaryMetadataEnricher` requires a functioning `ChatModel` to generate summaries.
>
> - The enricher can handle document lists of any size, properly handling edge cases for the first and last documents.
>
> - This enricher is particularly useful for creating context-aware summaries, allowing for better understanding of document relationships in a sequence.
>
> - The `MetadataMode` parameter allows control over how existing metadata is incorporated into the summary generation process.

**来源**：[Document Transformers](https://docs.spring.io/spring-ai/reference/rag/etl/transformers.html) · Spring AI 2.1.1 · 译于 2026-12-20
