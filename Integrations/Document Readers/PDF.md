---
title: PDF 文档读取器
source: https://docs.spring.io/spring-ai/reference/integrations/document-readers/pdf.html
source_title: PDF Document Readers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# PDF 文档读取器（PDF Document Readers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## PDF 页面（PDF Page）

`PagePdfDocumentReader` 使用 Apache PdfBox 库解析 PDF 文档。

> [!quote]- 英文原文
> The `PagePdfDocumentReader` uses Apache PdfBox library to parse PDF documents.

### 依赖（Dependencies）

使用 Maven 或 Gradle 将依赖添加到项目中。

> [!quote]- 英文原文
> Add the dependency to your project using Maven or Gradle.

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pdf-document-reader</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-pdf-document-reader'
}
```

### 示例（Example）

[pagePdfDocumentReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.PDFTest.pagePdfDocumentReader)  ^hcj0li

```java
@Component
public class MyPagePdfDocumentReader {

	List<Document> getDocsFromPdf() {

		PagePdfDocumentReader pdfReader = new PagePdfDocumentReader("classpath:/sample1.pdf",
				PdfDocumentReaderConfig.builder()
					.withPageTopMargin(0)
					.withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
						.withNumberOfTopTextLinesToDelete(0)
						.build())
					.withPagesPerDocument(1)
					.build());

		return pdfReader.read();
    }

}
```

### 配置（Configuration）

`PdfDocumentReaderConfig.builder()` 提供以下选项：

- `withPagesPerDocument(int)`：放入一个 `Document` 中的页数（默认 `1`）。`0`（`PdfDocumentReaderConfig.ALL_PAGES`）会把所有页面放入单个 `Document`。

- `withPageTopMargin(int)` 和 `withPageBottomMargin(int)`：每页顶部和底部要留出的高度，单位为磅（1/72 英寸），例如用于丢弃页眉和页脚（默认 `0`）。

- `addPageRange(int startPage, int endPage)`：只读取从 1 开始计数的闭区间范围内的页面。可多次调用以读取多个范围；如果未指定范围，则读取整个文档。结束页超出最后一页时，会被截断到最后一页。一个 `Document` 永远不会跨越范围之外的页面，因此当范围不连续时，`pagesPerDocument` 只是一个最大值。

- `withPageExtractedTextFormatter(ExtractedTextFormatter)`：对每一页的文本进行后处理。`ExtractedTextFormatter.builder()` 可以删除页面顶部和底部的文本行（`withNumberOfTopTextLinesToDelete`、`withNumberOfBottomTextLinesToDelete`、`withNumberOfTopPagesToSkipBeforeDelete`），将文本左对齐（`withLeftAlignment`），并设置行分隔符（`overrideLineSeparator`）。

- `withReversedParagraphPosition(boolean)`：保留在配置中，但两个读取器都不使用它。

> [!quote]- 英文原文
> `PdfDocumentReaderConfig.builder()` provides the following options:
>
> - `withPagesPerDocument(int)`: the number of pages to put into one `Document` (default `1`). `0` (`PdfDocumentReaderConfig.ALL_PAGES`) puts all pages into a single `Document`.
>
> - `withPageTopMargin(int)` and `withPageBottomMargin(int)`: the height, in points (1/72 inch), to leave out at the top and at the bottom of each page, for example to drop headers and footers (default `0`).
>
> - `addPageRange(int startPage, int endPage)`: reads only the pages of the inclusive, one-based range. Call it several times to read several ranges; with no range, the whole document is read. An end page beyond the last page is clamped to the last page. A `Document` never spans pages outside the ranges, so with disjoint ranges `pagesPerDocument` is a maximum.
>
> - `withPageExtractedTextFormatter(ExtractedTextFormatter)`: post-processes the text of each page. `ExtractedTextFormatter.builder()` can delete text lines at the top and bottom of a page (`withNumberOfTopTextLinesToDelete`, `withNumberOfBottomTextLinesToDelete`, `withNumberOfTopPagesToSkipBeforeDelete`), align the text to the left (`withLeftAlignment`) and set the line separator (`overrideLineSeparator`).
>
> - `withReversedParagraphPosition(boolean)`: kept in the configuration, but neither reader uses it.

```java
PagePdfDocumentReader pdfReader = new PagePdfDocumentReader("classpath:/sample1.pdf",
        PdfDocumentReaderConfig.builder()
            .addPageRange(3, 10)       // skip the cover and the table of contents
            .addPageRange(15, 20)
            .withPageBottomMargin(50)  // leave out the footer
            .build());
```

## PDF 段落（PDF Paragraph）

`ParagraphPdfDocumentReader` 使用 PDF 目录（catalog，例如 TOC）信息，将输入的 PDF 拆分为文本段落，并为每个段落输出单个 `Document`。

> [!quote]- 英文原文
> The `ParagraphPdfDocumentReader` uses the PDF catalog (e.g. TOC) information to split the input PDF into text paragraphs and output a single `Document` per paragraph.

> [!note] 说明
> 并非所有 PDF 文档都包含 PDF 目录。

> [!quote]- 英文原文
> Not all PDF documents contain the PDF catalog.

`ParagraphPdfDocumentReader` 只使用[[PDF#配置（Configuration）|配置]]中的文本格式化器。它会忽略边距和 `pagesPerDocument`，并且对于带有页面范围的配置，会以 `IllegalArgumentException` 拒绝。

> [!quote]- 英文原文
> The `ParagraphPdfDocumentReader` uses only the text formatter of the [[PDF#配置（Configuration）|configuration]]. It ignores the margins and `pagesPerDocument`, and it rejects a configuration with page ranges with an `IllegalArgumentException`.

### 依赖（Dependencies）

使用 Maven 或 Gradle 将依赖添加到项目中。

> [!quote]- 英文原文
> Add the dependency to your project using Maven or Gradle.

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pdf-document-reader</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-pdf-document-reader'
}
```

### 示例（Example）

[paragraphPdfDocumentReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.PDFTest.paragraphPdfDocumentReader)  ^2sof1a

```java
@Component
public class MyPagePdfDocumentReader {

	List<Document> getDocsFromPdfWithCatalog() {

        ParagraphPdfDocumentReader pdfReader = new ParagraphPdfDocumentReader("classpath:/sample1.pdf",
                PdfDocumentReaderConfig.builder()
                    .withPageTopMargin(0)
                    .withPageExtractedTextFormatter(ExtractedTextFormatter.builder()
                        .withNumberOfTopTextLinesToDelete(0)
                        .build())
                    .withPagesPerDocument(1)
                    .build());

	    return pdfReader.read();
    }
}
```

**来源**：[PDF Document Readers](https://docs.spring.io/spring-ai/reference/integrations/document-readers/pdf.html) · Spring AI 2.1.1 · 译于 2026-12-20
