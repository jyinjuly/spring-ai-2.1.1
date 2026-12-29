---
title: HTML（JSoup）
source: https://docs.spring.io/spring-ai/reference/integrations/document-readers/html.html
source_title: HTML (JSoup)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# HTML（JSoup）（HTML (JSoup)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`JsoupDocumentReader` 使用 JSoup 库处理 HTML 文档，将其转换为 `Document` 对象列表。

> [!quote]- 英文原文
> The `JsoupDocumentReader` processes HTML documents, converting them into a list of `Document` objects using the JSoup library.

## 依赖（Dependencies）

使用 Maven 或 Gradle 将依赖添加到项目中。

> [!quote]- 英文原文
> Add the dependency to your project using Maven or Gradle.

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-jsoup-document-reader</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-jsoup-document-reader'
}
```

## 示例（Example）

[htmlReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.HTMLJsoupTest.htmlReader)  ^lmatnq

```java
@Component
class MyHtmlReader {

    private final Resource resource;

    MyHtmlReader(@Value("classpath:/my-page.html") Resource resource) {
        this.resource = resource;
    }

    List<Document> loadHtml() {
        JsoupDocumentReaderConfig config = JsoupDocumentReaderConfig.builder()
            .selector("article p") // Extract paragraphs within <article> tags
            .charset("ISO-8859-1")  // Use ISO-8859-1 encoding
            .includeLinkUrls(true) // Include link URLs in metadata
            .metadataTags(List.of("author", "date")) // Extract author and date meta tags
            .additionalMetadata("source", "my-page.html") // Add custom metadata
            .build();

        JsoupDocumentReader reader = new JsoupDocumentReader(this.resource, config);
        return reader.get();
    }
}
```

`JsoupDocumentReaderConfig` 允许你自定义 `JsoupDocumentReader` 的行为：

- `charset`：指定 HTML 文档的字符编码（默认为 "UTF-8"）。

- `selector`：一个 JSoup CSS 选择器，用于指定从哪些元素中提取文本（默认为 "body"）。

- `separator`：用于连接多个所选元素文本的字符串（默认为 "\n"）。

- `allElements`：如果为 `true`，则提取 `<body>` 元素中的所有文本，并忽略 `selector`（默认为 `false`）。

- `groupByElement`：如果为 `true`，则为 `selector` 匹配到的每个元素分别创建一个 `Document`（默认为 `false`）。

- `includeLinkUrls`：如果为 `true`，则提取绝对链接 URL 并将其添加到元数据中（默认为 `false`）。

- `metadataTags`：要从中提取内容的 `<meta>` 标签名称列表（默认为 `["description", "keywords"]`）。

- `additionalMetadata`：允许你向所有创建的 `Document` 对象添加自定义元数据。

> [!quote]- 英文原文
> The `JsoupDocumentReaderConfig` allows you to customize the behavior of the `JsoupDocumentReader`:
>
> - `charset`: Specifies the character encoding of the HTML document (defaults to "UTF-8").
>
> - `selector`: A JSoup CSS selector to specify which elements to extract text from (defaults to "body").
>
> - `separator`: The string used to join text from multiple selected elements (defaults to "\n").
>
> - `allElements`: If `true`, extracts all text from the `<body>` element, ignoring the `selector` (defaults to `false`).
>
> - `groupByElement`: If `true`, creates a separate `Document` for each element matched by the `selector` (defaults to `false`).
>
> - `includeLinkUrls`: If `true`, extracts absolute link URLs and adds them to the metadata (defaults to `false`).
>
> - `metadataTags`: A list of `<meta>` tag names to extract content from (defaults to `["description", "keywords"]`).
>
> - `additionalMetadata`: Allows you to add custom metadata to all created `Document` objects.

## 示例文档：my-page.html（Sample Document: my-page.html）

```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Web Page</title>
    <meta name="description" content="A sample web page for Spring AI">
    <meta name="keywords" content="spring, ai, html, example">
    <meta name="author" content="John Doe">
    <meta name="date" content="2024-01-15">
    <link rel="stylesheet" href="style.css">
</head>
<body>
    <header>
        <h1>Welcome to My Page</h1>
    </header>
    <nav>
        <ul>
            <li><a href="/">Home</a></li>
            <li><a href="/about">About</a></li>
        </ul>
    </nav>
    <article>
        <h2>Main Content</h2>
        <p>This is the main content of my web page.</p>
        <p>It contains multiple paragraphs.</p>
        <a href="https://www.example.com">External Link</a>
    </article>
    <footer>
        <p>&copy; 2024 John Doe</p>
    </footer>
</body>
</html>
```

行为：`JsoupDocumentReader` 处理 HTML 内容，并根据配置创建 `Document` 对象：

- `selector` 决定使用哪些元素进行文本提取。

- 如果 `allElements` 为 `true`，则会把 `<body>` 内的所有文本提取到单个 `Document` 中。

- 如果 `groupByElement` 为 `true`，则每个匹配 `selector` 的元素都会创建一个单独的 `Document`。

- 如果 `allElements` 和 `groupByElement` 都不为 `true`，则所有匹配 `selector` 的元素中的文本会使用 `separator` 连接起来。

- 文档标题、指定 `<meta>` 标签的内容以及（可选的）链接 URL 会被添加到 `Document` 的元数据中。

- 用于解析相对链接的基准 URI 将从 URL 资源中提取。

> [!quote]- 英文原文
> Behavior: The `JsoupDocumentReader` processes the HTML content and creates `Document` objects based on the configuration:
>
> - The `selector` determines which elements are used for text extraction.
>
> - If `allElements` is `true`, all text within the `<body>` is extracted into a single `Document`.
>
> - If `groupByElement` is `true`, each element matching the `selector` creates a separate `Document`.
>
> - If neither `allElements` nor `groupByElement` is `true`, text from all elements matching the `selector` is joined using the `separator`.
>
> - The document title, content from specified `<meta>` tags, and (optionally) link URLs are added to the `Document` metadata.
>
> - The base URI, for resolving relative links, will be extracted from URL resources.

读取器会保留所选元素的文本内容，但会移除其中的所有 HTML 标签。

> [!quote]- 英文原文
> The reader preserves the text content of the selected elements, but removes any HTML tags within them.

**来源**：[HTML (JSoup)](https://docs.spring.io/spring-ai/reference/integrations/document-readers/html.html) · Spring AI 2.1.1 · 译于 2026-12-20
