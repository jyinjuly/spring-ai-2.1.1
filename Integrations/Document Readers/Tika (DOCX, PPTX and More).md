---
title: Tika（DOCX、PPTX、HTML 等）
source: https://docs.spring.io/spring-ai/reference/integrations/document-readers/tika.html
source_title: Tika (DOCX, PPTX, HTML…)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Tika（DOCX、PPTX、HTML 等）（Tika (DOCX, PPTX, HTML…)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 依赖（Dependencies）

使用 Maven 或 Gradle 将依赖添加到项目中。

> [!quote]- 英文原文
> Add the dependency to your project using Maven or Gradle.

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-tika-document-reader</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-tika-document-reader'
}
```

## 示例（Example）

[tikaDocumentReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.TikaDOCXPPTXAndMoreTest.tikaDocumentReader)  ^hp2oeo

```java
@Component
class MyTikaDocumentReader {

    private final Resource resource;

    MyTikaDocumentReader(@Value("classpath:/word-sample.docx")
                            Resource resource) {
        this.resource = resource;
    }

    List<Document> loadText() {
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(this.resource);
        return tikaDocumentReader.read();
    }
}
```

## 限制提取的文本（Limiting the extracted text）

提取的文本保存在内存中，因此读取器每个文档最多提取 `TikaDocumentReader.DEFAULT_MAX_CHARACTERS`（10,000,000）个字符；如果某个文档超出该限制，就会抛出 `IllegalStateException`。这可以防止大型文档耗尽 JVM 堆内存。

> [!quote]- 英文原文
> The extracted text is held in memory, so the reader extracts at most `TikaDocumentReader.DEFAULT_MAX_CHARACTERS` (10,000,000) characters per document and throws an `IllegalStateException` if a document exceeds that limit. This prevents a large document from exhausting the JVM heap.

该限制是一个绝对上限，与 Apache Tika 自身施加的防护互为补充。Tika 会拒绝提取文本与输入相比不成比例的文档，但这一防护是相对于输入大小而定的，因此只要输入足够大，仍可能扩展出任意数量的文本而不触发该防护。

> [!quote]- 英文原文
> The limit is an absolute ceiling and complements the guard Apache Tika applies on its own. Tika rejects a document whose extracted text is disproportionate to its input, but that guard is relative to the size of the input, so a large enough input can still expand to an arbitrary amount of text without tripping it.

要读取更大的文档，可以传入一个显式上限；传入 `-1` 则完全禁用限制。由于提取的文本保存在内存中，只有在文档来自可信来源时，禁用限制才是安全的。

> [!quote]- 英文原文
> Pass an explicit limit to read larger documents, or `-1` to disable the limit altogether. Because the extracted text is held in memory, disabling the limit is only safe for documents from trusted sources.

```java
List<Document> loadText() {
    TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(this.resource, 20_000_000,
            ExtractedTextFormatter.defaults());
    return tikaDocumentReader.read();
}
```

该限制约束的是提取出的文本，而不是输入的大小。当文档来自不受信任的来源时，还应限制输入本身的大小，例如对上传使用 `spring.servlet.multipart.max-file-size` 属性。

> [!quote]- 英文原文
> The limit bounds the extracted text, not the size of the input. When documents come from untrusted sources, also bound the size of the input itself, for example with the `spring.servlet.multipart.max-file-size` property for uploads.

**来源**：[Tika (DOCX, PPTX, HTML…)](https://docs.spring.io/spring-ai/reference/integrations/document-readers/tika.html) · Spring AI 2.1.1 · 译于 2026-12-20
