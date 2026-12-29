---
title: Markdown 文档读取器
source: https://docs.spring.io/spring-ai/reference/integrations/document-readers/markdown.html
source_title: Markdown Document Reader
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Markdown 文档读取器（Markdown Document Reader）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`MarkdownDocumentReader` 处理 Markdown 文档，将其转换为 `Document` 对象列表。

> [!quote]- 英文原文
> The `MarkdownDocumentReader` processes Markdown documents, converting them into a list of `Document` objects.

## 依赖（Dependencies）

使用 Maven 或 Gradle 将依赖添加到项目中。

> [!quote]- 英文原文
> Add the dependency to your project using Maven or Gradle.

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-markdown-document-reader</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-markdown-document-reader'
}
```

## 示例（Example）

[markdownReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.MarkdownTest.markdownReader)  ^7h92am

```java
@Component
class MyMarkdownReader {

    private final Resource resource;

    MyMarkdownReader(@Value("classpath:code.md") Resource resource) {
        this.resource = resource;
    }

    List<Document> loadMarkdown() {
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
            .withHorizontalRuleCreateDocument(true)
            .withIncludeCodeBlock(false)
            .withIncludeBlockquote(false)
            .withAdditionalMetadata("filename", "code.md")
            .build();

        MarkdownDocumentReader reader = new MarkdownDocumentReader(this.resource, config);
        return reader.get();
    }
}
```

`MarkdownDocumentReaderConfig` 允许你自定义 MarkdownDocumentReader 的行为：

- `horizontalRuleCreateDocument`：设置为 `true` 时，Markdown 中的水平分隔线会创建新的 `Document` 对象。

- `includeCodeBlock`：设置为 `true` 时，代码块会包含在与周围文本相同的 `Document` 中。设置为 `false` 时，代码块会创建单独的 `Document` 对象。

- `includeBlockquote`：设置为 `true` 时，引用块会包含在与周围文本相同的 `Document` 中。设置为 `false` 时，引用块会创建单独的 `Document` 对象。

- `additionalMetadata`：允许你向所有创建的 `Document` 对象添加自定义元数据。

> [!quote]- 英文原文
> The `MarkdownDocumentReaderConfig` allows you to customize the behavior of the MarkdownDocumentReader:
>
> - `horizontalRuleCreateDocument`: When set to `true`, horizontal rules in the Markdown will create new `Document` objects.
>
> - `includeCodeBlock`: When set to `true`, code blocks will be included in the same `Document` as the surrounding text. When `false`, code blocks create separate `Document` objects.
>
> - `includeBlockquote`: When set to `true`, blockquotes will be included in the same `Document` as the surrounding text. When `false`, blockquotes create separate `Document` objects.
>
> - `additionalMetadata`: Allows you to add custom metadata to all created `Document` objects.

## 读取多个文件（Reading Multiple Files）

`MarkdownDocumentReader` 的 `String` 构造函数读取单个资源，该资源像其他文档读取器一样使用 `DefaultResourceLoader` 解析。它们会拒绝位置模式，例如 `classpath:docs/*.md`，或以 `classpath*:` 开头的位置。

> [!quote]- 英文原文
> The `String` constructors of `MarkdownDocumentReader` read a single resource, which is resolved with a `DefaultResourceLoader`, like the other document readers. They reject location patterns, such as `classpath:docs/*.md` or locations that start with `classpath*:`.

要读取与某个模式匹配的所有资源，请使用 `ResourcePatternResolver` 解析它们，并将它们传递给接受 `List<Resource>` 的构造函数：

> [!quote]- 英文原文
> To read all the resources that match a pattern, resolve them with a `ResourcePatternResolver` and pass them to the constructor that accepts a `List<Resource>`:

[readingMultipleFiles](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.MarkdownTest.readingMultipleFiles)  ^upidor

```java
Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath:docs/*.md");
MarkdownDocumentReader reader = new MarkdownDocumentReader(List.of(resources), config);
List<Document> documents = reader.get();
```

在 Spring 应用中，`ApplicationContext` 就是一个 `ResourcePatternResolver`，而通过 `@Value("classpath:docs/*.md")` 注入的 `Resource[]` 也会以同样的方式解析。

> [!quote]- 英文原文
> In a Spring application, the `ApplicationContext` is a `ResourcePatternResolver`, and a `Resource[]` injected with `@Value("classpath:docs/*.md")` is resolved the same way.

> [!note] 说明
> 传递给 `MarkdownDocumentReader` 的位置，无论是单个位置还是模式，都应由你的应用定义，而不应来自不受信任的输入。

> [!quote]- 英文原文
> The location passed to `MarkdownDocumentReader`, whether a single location or a pattern, should be defined by your application and not derived from untrusted input.

## 示例文档：code.md（Sample Document: code.md）

````markdown
This is a Java sample application:

```java
package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

Markdown also provides the possibility to `use inline code formatting throughout` the entire sentence.

---

Another possibility is to set block code without specific highlighting:

```
./mvnw spring-javaformat:apply
```
````

行为：MarkdownDocumentReader 处理 Markdown 内容，并根据配置创建 Document 对象：

- 标题会成为 Document 对象中的元数据。

- 段落会成为 Document 对象的内容。

- 代码块可以分离到各自的 Document 对象中，也可以与周围的文本放在一起。

- 引用块可以分离到各自的 Document 对象中，也可以与周围的文本放在一起。

- 可以使用水平分隔线将内容拆分为单独的 Document 对象。

> [!quote]- 英文原文
> Behavior: The MarkdownDocumentReader processes the Markdown content and creates Document objects based on the configuration:
>
> - Headers become metadata in the Document objects.
>
> - Paragraphs become the content of Document objects.
>
> - Code blocks can be separated into their own Document objects or included with surrounding text.
>
> - Blockquotes can be separated into their own Document objects or included with surrounding text.
>
> - Horizontal rules can be used to split the content into separate Document objects.

读取器会保留 Document 对象内容中的格式，例如行内代码、列表和文本样式。

> [!quote]- 英文原文
> The reader preserves formatting like inline code, lists, and text styling within the content of the Document objects.

**来源**：[Markdown Document Reader](https://docs.spring.io/spring-ai/reference/integrations/document-readers/markdown.html) · Spring AI 2.1.1 · 译于 2026-12-20
