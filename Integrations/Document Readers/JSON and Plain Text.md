---
title: JSON 与文本文档读取器
source: https://docs.spring.io/spring-ai/reference/integrations/document-readers/json-text.html
source_title: JSON and Text Document Readers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# JSON 与文本文档读取器（JSON and Text Document Readers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## JSON（JSON）

`JsonReader` 处理 JSON 文档，将其转换为 `Document` 对象列表。

> [!quote]- 英文原文
> The `JsonReader` processes JSON documents, converting them into a list of `Document` objects.

### 示例（Example）

[jsonReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.JSONAndPlainTextTest.jsonReader)  ^v24exe

```java
@Component
class MyJsonReader {

	private final Resource resource;

    MyJsonReader(@Value("classpath:bikes.json") Resource resource) {
        this.resource = resource;
    }

	List<Document> loadJsonAsDocuments() {
        JsonReader jsonReader = new JsonReader(this.resource, "description", "content");
        return jsonReader.get();
	}
}
```

### 构造函数选项（Constructor Options）

`JsonReader` 提供了几种构造函数选项：

1. `JsonReader(Resource resource)`

2. `JsonReader(Resource resource, String… jsonKeysToUse)`

3. `JsonReader(Resource resource, JsonMetadataGenerator jsonMetadataGenerator, String… jsonKeysToUse)`

> [!quote]- 英文原文
> The `JsonReader` provides several constructor options:
>
> 1. `JsonReader(Resource resource)`
>
> 2. `JsonReader(Resource resource, String…​ jsonKeysToUse)`
>
> 3. `JsonReader(Resource resource, JsonMetadataGenerator jsonMetadataGenerator, String…​ jsonKeysToUse)`

### 参数（Parameters）

- `resource`：指向 JSON 文件的 Spring `Resource` 对象。

- `jsonKeysToUse`：JSON 中的键数组，这些键的值应作为生成的 `Document` 对象的文本内容。

- `jsonMetadataGenerator`：可选的 `JsonMetadataGenerator`，用于为每个 `Document` 创建元数据。

> [!quote]- 英文原文
> - `resource`: A Spring `Resource` object pointing to the JSON file.
>
> - `jsonKeysToUse`: An array of keys from the JSON that should be used as the text content in the resulting `Document` objects.
>
> - `jsonMetadataGenerator`: An optional `JsonMetadataGenerator` to create metadata for each `Document`.

### 行为（Behavior）

`JsonReader` 按如下方式处理 JSON 内容：

- 它既能处理 JSON 数组，也能处理单个 JSON 对象。

- 对于每个 JSON 对象（无论是在数组中还是单个对象）：

  - 对于 `jsonKeysToUse` 中该对象包含的每个键，它会向内容添加一行 `key: value`。

  - 如果未指定任何键，或该对象不包含其中任何键，则内容为整个对象渲染成的 Java `Map` 字符串，例如 `{id=1, brand=Trek, description=…}`。

  - 它使用提供的 `JsonMetadataGenerator`（如果未提供，则使用空的生成器）生成元数据。

  - 它使用提取的内容和元数据创建一个 `Document` 对象。

> [!quote]- 英文原文
> The `JsonReader` processes JSON content as follows:
>
> - It can handle both JSON arrays and single JSON objects.
>
> - For each JSON object (either in an array or a single object):
>
>   - For each key in `jsonKeysToUse` that the object contains, it adds a `key: value` line to the content.
>
>   - If no keys are specified, or the object contains none of them, the content is the whole object rendered as a Java `Map` string, such as `{id=1, brand=Trek, description=…​}`.
>
>   - It generates metadata using the provided `JsonMetadataGenerator` (or an empty one if not provided).
>
>   - It creates a `Document` object with the extracted content and metadata.

### 使用 JSON 指针（Using JSON Pointers）

`JsonReader` 现在支持使用 JSON 指针（JSON Pointer）检索 JSON 文档的特定部分。此功能让你可以轻松地从复杂的 JSON 结构中提取嵌套数据。

> [!quote]- 英文原文
> The `JsonReader` now supports retrieving specific parts of a JSON document using JSON Pointers. This feature allows you to easily extract nested data from complex JSON structures.

#### `get(String pointer)` 方法（The `get(String pointer)` method）

```java
public List<Document> get(String pointer)
```

该方法允许你使用 JSON 指针检索 JSON 文档的特定部分。

> [!quote]- 英文原文
> This method allows you to use a JSON Pointer to retrieve a specific part of the JSON document.

##### 参数（Parameters）

- `pointer`：一个 JSON 指针字符串（如 RFC 6901 中所定义），用于定位 JSON 结构中所需的元素。

> [!quote]- 英文原文
> - `pointer`: A JSON Pointer string (as defined in RFC 6901) to locate the desired element within the JSON structure.

##### 返回值（Return Value）

- 返回一个 `List<Document>`，其中包含从该指针所定位的 JSON 元素解析出的文档。

> [!quote]- 英文原文
> - Returns a `List<Document>` containing the documents parsed from the JSON element located by the pointer.

##### 行为（Behavior）

- 该方法使用提供的 JSON 指针导航到 JSON 结构中的特定位置。

- 如果指针有效并指向一个存在的元素：

  - 对于 JSON 对象：返回一个只包含单个 Document 的列表。

  - 对于 JSON 数组：返回一个 Document 列表，数组中的每个元素对应一个 Document。

- 如果指针无效或指向不存在的元素，则抛出 `IllegalArgumentException`。

> [!quote]- 英文原文
> - The method uses the provided JSON Pointer to navigate to a specific location in the JSON structure.
>
> - If the pointer is valid and points to an existing element:
>
>   - For a JSON object: it returns a list with a single Document.
>
>   - For a JSON array: it returns a list of Documents, one for each element in the array.
>
> - If the pointer is invalid or points to a non-existent element, it throws an `IllegalArgumentException`.

##### 示例（Example）

[usingJsonPointers](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.JSONAndPlainTextTest.usingJsonPointers)  ^3jkzt6

```java
JsonReader jsonReader = new JsonReader(resource, "description");
List<Document> documents = this.jsonReader.get("/store/books/0");
```

### 示例 JSON 结构（Example JSON Structure）

```json
[
  {
    "id": 1,
    "brand": "Trek",
    "description": "A high-performance mountain bike for trail riding."
  },
  {
    "id": 2,
    "brand": "Cannondale",
    "description": "An aerodynamic road bike for racing enthusiasts."
  }
]
```

在此示例中，如果 `JsonReader` 将 `"description"` 配置为 `jsonKeysToUse`，它会为数组中的每辆自行车创建一个 `Document`。第一个文档的内容是 `description: A high-performance mountain bike for trail riding.`，后跟一个行分隔符。

> [!quote]- 英文原文
> In this example, if the `JsonReader` is configured with `"description"` as the `jsonKeysToUse`, it creates one `Document` per bike in the array. The content of the first one is `description: A high-performance mountain bike for trail riding.`, followed by a line separator.

### 注意事项（Notes）

- `JsonReader` 使用 Jackson 进行 JSON 解析。

- 在创建文档之前，它会把整个 JSON 资源读入内存。

- 如果在 `jsonKeysToUse` 中指定了多个键，则内容中每个键对应一行 `key: value`，顺序与 `jsonKeysToUse` 一致。

- 该读取器很灵活，可以通过自定义 `jsonKeysToUse` 和 `JsonMetadataGenerator` 来适应各种 JSON 结构。

> [!quote]- 英文原文
> - The `JsonReader` uses Jackson for JSON parsing.
>
> - It reads the whole JSON resource into memory before it creates the documents.
>
> - If multiple keys are specified in `jsonKeysToUse`, the content has one `key: value` line per key, in the order of `jsonKeysToUse`.
>
> - The reader is flexible and can be adapted to various JSON structures by customizing the `jsonKeysToUse` and `JsonMetadataGenerator`.

## 文本（Text）

`TextReader` 处理纯文本文档，将其转换为 `Document` 对象列表。

> [!quote]- 英文原文
> The `TextReader` processes plain text documents, converting them into a list of `Document` objects.

### 示例（Example）

[textReader](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.documentreaders.JSONAndPlainTextTest.textReader)  ^rch6w0

```java
@Component
class MyTextReader {

    private final Resource resource;

    MyTextReader(@Value("classpath:text-source.txt") Resource resource) {
        this.resource = resource;
    }

	List<Document> loadText() {
		TextReader textReader = new TextReader(this.resource);
		textReader.getCustomMetadata().put("filename", "text-source.txt");

		return textReader.read();
    }
}
```

### 构造函数选项（Constructor Options）

`TextReader` 提供两种构造函数选项：

1. `TextReader(String resourceUrl)`

2. `TextReader(Resource resource)`

> [!quote]- 英文原文
> The `TextReader` provides two constructor options:
>
> 1. `TextReader(String resourceUrl)`
>
> 2. `TextReader(Resource resource)`

### 参数（Parameters）

- `resourceUrl`：表示要读取的资源 URL 的字符串。

- `resource`：指向文本文件的 Spring `Resource` 对象。

> [!quote]- 英文原文
> - `resourceUrl`: A string representing the URL of the resource to be read.
>
> - `resource`: A Spring `Resource` object pointing to the text file.

### 配置（Configuration）

- `setCharset(Charset charset)`：设置读取文本文件时使用的字符集。默认为 UTF-8。

- `getCustomMetadata()`：返回一个可变映射，你可以在其中为文档添加自定义元数据。

> [!quote]- 英文原文
> - `setCharset(Charset charset)`: Sets the character set used for reading the text file. Default is UTF-8.
>
> - `getCustomMetadata()`: Returns a mutable map where you can add custom metadata for the documents.

### 行为（Behavior）

`TextReader` 按如下方式处理文本内容：

- 它把文本文件的全部内容读入单个 `Document` 对象。

- 文件的内容会成为 `Document` 的内容。

- 元数据会自动添加到 `Document`：

  - `charset`：读取文件所用的字符集（默认："UTF-8"）。

  - `source`：源文本文件的文件名。

- 通过 `getCustomMetadata()` 添加的任何自定义元数据都会包含在 `Document` 中。

> [!quote]- 英文原文
> The `TextReader` processes text content as follows:
>
> - It reads the entire content of the text file into a single `Document` object.
>
> - The content of the file becomes the content of the `Document`.
>
> - Metadata is automatically added to the `Document`:
>
>   - `charset`: The character set used to read the file (default: "UTF-8").
>
>   - `source`: The filename of the source text file.
>
> - Any custom metadata added via `getCustomMetadata()` is included in the `Document`.

### 注意事项（Notes）

- `TextReader` 会把整个文件内容读入内存，因此可能不适合非常大的文件。

- 如果需要把文本拆分成更小的数据块，可以在读取文档后使用类似 `TokenTextSplitter` 的文本拆分器：

> [!quote]- 英文原文
> - The `TextReader` reads the entire file content into memory, so it may not be suitable for very large files.
>
> - If you need to split the text into smaller chunks, you can use a text splitter like `TokenTextSplitter` after reading the document:

```java
List<Document> documents = textReader.get();
List<Document> splitDocuments = TokenTextSplitter.builder().build().apply(this.documents);
```

- 该读取器使用 Spring 的 `Resource` 抽象，因此可以从各种来源（classpath、文件系统、URL 等）读取内容。

- 可以使用 `getCustomMetadata()` 方法为读取器创建的所有文档添加自定义元数据。

> [!quote]- 英文原文
> - The reader uses Spring’s `Resource` abstraction, allowing it to read from various sources (classpath, file system, URL, etc.).
>
> - Custom metadata can be added to all documents created by the reader using the `getCustomMetadata()` method.

**来源**：[JSON and Text Document Readers](https://docs.spring.io/spring-ai/reference/integrations/document-readers/json-text.html) · Spring AI 2.1.1 · 译于 2026-12-20
