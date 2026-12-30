---
title: Mistral AI 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/mistral-ai/embeddings.html
source_title: Mistral AI Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Mistral AI 嵌入（Mistral AI Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 Mistral AI 的文本嵌入模型。嵌入是文本的向量表示，通过文本在高维向量空间中的位置来捕捉段落的语义。Mistral AI 嵌入 API 提供前沿、最先进的文本嵌入，可用于许多 NLP 任务。

> [!quote]- 英文原文
> Spring AI supports the Mistral AI’s text embeddings models. Embeddings are vectorial representations of text that capture the semantic meaning of paragraphs through their position in a high dimensional vector space. Mistral AI Embeddings API offers cutting-edge, state-of-the-art embeddings for text, which can be used for many NLP tasks.

## 可用模型（Available Models）

Mistral AI 提供两个嵌入模型，分别针对不同的用例进行了优化：

> [!quote]- 英文原文
> Mistral AI provides two embedding models, each optimized for different use cases:

| 模型 | 维度 | 用例 | 描述 |
| --- | --- | --- | --- |
| `mistral-embed` | 1024 | 通用文本 | 通用嵌入模型，适用于语义搜索、聚类和文本相似度任务。非常适合自然语言内容。 |
| `codestral-embed` | 1536 | 代码 | 专用嵌入模型，针对代码相似度、代码搜索以及基于代码存储库的检索增强生成（RAG）进行了优化。提供专为理解代码语义而设计的更高维嵌入。 |

> [!quote]- 英文原文
> | Model | Dimensions | Use Case | Description |
> | --- | --- | --- | --- |
> | `mistral-embed` | 1024 | General text | General-purpose embedding model suitable for semantic search, clustering, and text similarity tasks. Ideal for natural language content. |
> | `codestral-embed` | 1536 | Code | Specialized embedding model optimized for code similarity, code search, and retrieval-augmented generation (RAG) with code repositories. Provides higher-dimensional embeddings specifically designed for understanding code semantics. |

选择模型时：

- 对于文档、文章或用户查询等通用文本内容，使用 `mistral-embed`。

- 处理代码、技术文档或构建能感知代码的 RAG 系统时，使用 `codestral-embed`。

> [!quote]- 英文原文
> When choosing a model:
>
> - Use `mistral-embed` for general text content such as documents, articles, or user queries
>
> - Use `codestral-embed` when working with code, technical documentation, or building code-aware RAG systems

## 先决条件（Prerequisites）

你需要创建一个 MistralAI API，才能访问 MistralAI 的嵌入模型。

> [!quote]- 英文原文
> You will need to create an API with MistralAI to access MistralAI embeddings models.

请在 [MistralAI 注册页面](https://auth.mistral.ai/ui/registration) 创建账户，并在 [API Keys 页面](https://console.mistral.ai/api-keys/) 生成令牌。

> [!quote]- 英文原文
> Create an account at [MistralAI registration page](https://auth.mistral.ai/ui/registration) and generate the token on the [API Keys page](https://console.mistral.ai/api-keys/).

Spring AI 项目定义了一个名为 `spring.ai.mistralai.api-key` 的配置属性，你应该将其设置为从 console.mistral.ai 获取的 `API Key` 的值。

> [!quote]- 英文原文
> The Spring AI project defines a configuration property named `spring.ai.mistralai.api-key` that you should set to the value of the `API Key` obtained from console.mistral.ai.

你可以在 `application.properties` 文件中设置此配置属性：

> [!quote]- 英文原文
> You can set this configuration property in your `application.properties` file:

```properties
spring.ai.mistralai.api-key=<your-mistralai-api-key>
```

处理 API 密钥等敏感信息时，为了增强安全性，你可以使用 Spring 表达式语言（SpEL）引用环境变量：

> [!quote]- 英文原文
> For enhanced security when handling sensitive information like API keys, you can use Spring Expression Language (SpEL) to reference an environment variable:

 ```yaml
 # In application.yml
 spring:
   ai:
     mistralai:
       api-key: ${MISTRALAI_API_KEY}
 ```

 ```bash
 # In your environment or .env file
 export MISTRALAI_API_KEY=<your-mistralai-api-key>
 ```

你也可以在应用代码中以编程方式设置此配置：

> [!quote]- 英文原文
> You can also set this configuration programmatically in your application code:

```java
// Retrieve API key from a secure source or environment variable
String apiKey = System.getenv("MISTRALAI_API_KEY");
```

### 添加仓库与 BOM（Add Repositories and BOM）

Spring AI 的制品发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为了帮助管理依赖，Spring AI 提供了 BOM（物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 MistralAI 嵌入模型提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the MistralAI Embedding Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-mistral-ai</artifactId>
</dependency>
```

或添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-mistral-ai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 嵌入属性（Embedding Properties）

#### 重试属性（Retry Properties）

前缀 `spring.ai.retry` 用作属性前缀，让你可以配置 Mistral AI 嵌入模型的重试机制。

> [!quote]- 英文原文
> The prefix `spring.ai.retry` is used as the property prefix that lets you configure the retry mechanism for the Mistral AI Embedding model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.retry.max-attempts | 最大重试次数。 | 10 |
| spring.ai.retry.backoff.initial-interval | 指数退避策略的初始休眠时长。 | 2 秒 |
| spring.ai.retry.backoff.multiplier | 退避间隔乘数。 | 5 |
| spring.ai.retry.backoff.max-interval | 最大退避时长。 | 3 分钟 |
| spring.ai.retry.on-client-errors | 如果为 false，则抛出 NonTransientAiException，并且对 `4xx` 客户端错误码不尝试重试。 | false |
| spring.ai.retry.exclude-on-http-codes | 不应触发重试的 HTTP 状态码列表（例如用于抛出 NonTransientAiException）。 | 空 |
| spring.ai.retry.on-http-codes | 应触发重试的 HTTP 状态码列表（例如用于抛出 TransientAiException）。 | 空 |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.retry.max-attempts | Maximum number of retry attempts. | 10 |
> | spring.ai.retry.backoff.initial-interval | Initial sleep duration for the exponential backoff policy. | 2 sec. |
> | spring.ai.retry.backoff.multiplier | Backoff interval multiplier. | 5 |
> | spring.ai.retry.backoff.max-interval | Maximum backoff duration. | 3 min. |
> | spring.ai.retry.on-client-errors | If false, throw a NonTransientAiException, and do not attempt retry for `4xx` client error codes | false |
> | spring.ai.retry.exclude-on-http-codes | List of HTTP status codes that should not trigger a retry (e.g. to throw NonTransientAiException). | empty |
> | spring.ai.retry.on-http-codes | List of HTTP status codes that should trigger a retry (e.g. to throw TransientAiException). | empty |

#### 连接属性（Connection Properties）

前缀 `spring.ai.mistralai` 用作属性前缀，让你可以连接到 MistralAI。

> [!quote]- 英文原文
> The prefix `spring.ai.mistralai` is used as the property prefix that lets you connect to MistralAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.mistralai.base-url | 要连接的 URL | [api.mistral.ai](https://api.mistral.ai) |
| spring.ai.mistralai.api-key | API 密钥 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.mistralai.base-url | The URL to connect to | [api.mistral.ai](https://api.mistral.ai) |
> | spring.ai.mistralai.api-key | The API Key | - |

#### 配置属性（Configuration Properties）

> [!note] 说明
> 嵌入自动配置的启用和禁用，现在通过前缀为 `spring.ai.model.embedding` 的顶层属性进行配置。
>
> 要启用，请使用 `spring.ai.model.embedding=mistral`（默认已启用）
>
> 要禁用，请使用 `spring.ai.model.embedding=none`（或任何与 mistral 不匹配的值）
>
> 此更改旨在允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding=mistral (It is enabled by default)
>
> To disable, spring.ai.model.embedding=none (or any value which doesn’t match mistral)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.mistralai.embedding` 是用于配置 MistralAI 的 `EmbeddingModel` 实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.mistralai.embedding` is property prefix that configures the `EmbeddingModel` implementation for MistralAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.embedding | 启用 OpenAI 嵌入模型。 | mistral |
| spring.ai.mistralai.embedding.base-url | 可选，覆盖 spring.ai.mistralai.base-url，以提供嵌入专用的 URL | - |
| spring.ai.mistralai.embedding.api-key | 可选，覆盖 spring.ai.mistralai.api-key，以提供嵌入专用的 API 密钥 | - |
| spring.ai.mistralai.embedding.metadata-mode | 文档内容提取模式。 | EMBED |
| spring.ai.mistralai.embedding.model | 要使用的模型。 | mistral-embed |
| spring.ai.mistralai.embedding.encoding-format | 返回嵌入的格式。可以是 float 或 base64。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding | Enable OpenAI embedding model. | mistral |
> | spring.ai.mistralai.embedding.base-url | Optional overrides the spring.ai.mistralai.base-url to provide embedding specific url | - |
> | spring.ai.mistralai.embedding.api-key | Optional overrides the spring.ai.mistralai.api-key to provide embedding specific api-key | - |
> | spring.ai.mistralai.embedding.metadata-mode | Document content extraction mode. | EMBED |
> | spring.ai.mistralai.embedding.model | The model to use | mistral-embed |
> | spring.ai.mistralai.embedding.encoding-format | The format to return the embeddings in. Can be either float or base64. | - |

> [!note] 说明
> 你可以覆盖 `ChatModel` 和 `EmbeddingModel` 实现共用的 `spring.ai.mistralai.base-url` 与 `spring.ai.mistralai.api-key`。如果设置了 `spring.ai.mistralai.embedding.base-url` 和 `spring.ai.mistralai.embedding.api-key` 属性，它们会优先于公共属性。同样，如果设置了 `spring.ai.mistralai.chat.base-url` 和 `spring.ai.mistralai.chat.api-key` 属性，它们也会优先于公共属性。当你希望为不同模型和不同模型端点使用不同的 MistralAI 账户时，这一点很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.mistralai.base-url` and `spring.ai.mistralai.api-key` for the `ChatModel` and `EmbeddingModel` implementations. The `spring.ai.mistralai.embedding.base-url` and `spring.ai.mistralai.embedding.api-key` properties if set take precedence over the common properties. Similarly, the `spring.ai.mistralai.chat.base-url` and `spring.ai.mistralai.chat.api-key` properties if set take precedence over the common properties. This is useful if you want to use different MistralAI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.mistralai.embedding` 为前缀的属性，都可以在运行时通过在 `EmbeddingRequest` 调用中添加请求特定的[[Mistral AI Embeddings#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.mistralai.embedding` can be overridden at runtime by adding a request specific [[Mistral AI Embeddings#运行时选项（Runtime Options）|Runtime Options]] to the `EmbeddingRequest` call.

## 运行时选项（Runtime Options）

[MistralAiEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiEmbeddingOptions.java) 提供了 MistralAI 配置，例如要使用的模型等。

> [!quote]- 英文原文
> The [MistralAiEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiEmbeddingOptions.java) provides the MistralAI configurations, such as the model to use and etc.

默认选项也可以通过 `spring.ai.mistralai.embedding` 属性进行配置。

> [!quote]- 英文原文
> The default options can be configured using the `spring.ai.mistralai.embedding` properties as well.

在启动时，使用 `MistralAiEmbeddingModel` 构造函数设置所有嵌入请求所用的默认选项。在运行时，你可以使用 `MistralAiEmbeddingOptions` 实例作为 `EmbeddingRequest` 的一部分来覆盖这些默认选项。

> [!quote]- 英文原文
> At start-time use the `MistralAiEmbeddingModel` constructor to set the  default options used for all embedding requests. At run-time you can override the default options, using a `MistralAiEmbeddingOptions` instance as part of your `EmbeddingRequest`.

例如，要覆盖某个特定请求的默认模型名称：

> [!quote]- 英文原文
> For example to override the default model name for a specific request:

```java
// Using mistral-embed for general text
EmbeddingResponse textEmbeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
        MistralAiEmbeddingOptions.builder()
            .model("mistral-embed")
        .build()));

// Using codestral-embed for code
EmbeddingResponse codeEmbeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("public class HelloWorld {}", "def hello_world():"),
        MistralAiEmbeddingOptions.builder()
            .model("codestral-embed")
        .build()));
```

## 示例控制器（Sample Controller）

这将创建一个 `EmbeddingModel` 实现，你可以将其注入到自己的类中。下面是一个简单的 `@Controller` 类示例，它使用了该 `EmbeddingModel` 实现。

> [!quote]- 英文原文
> This will create a `EmbeddingModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the `EmbeddingModel` implementation.

```application.properties
spring.ai.mistralai.api-key=YOUR_API_KEY
spring.ai.mistralai.embedding.model=mistral-embed
```

```java
@RestController
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    @Autowired
    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/ai/embedding")
    public Map embed(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        var embeddingResponse = this.embeddingModel.embedForResponse(List.of(message));
        return Map.of("embedding", embeddingResponse);
    }
}
```

## 手动配置（Manual Configuration）

如果你不使用 Spring Boot，可以手动配置 OpenAI 嵌入模型。为此，请将 `spring-ai-mistral-ai` 依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> If you are not using Spring Boot, you can manually configure the OpenAI Embedding Model. For this add the `spring-ai-mistral-ai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mistral-ai</artifactId>
</dependency>
```

或添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-mistral-ai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!note] 说明
> `spring-ai-mistral-ai` 依赖还提供了对 `MistralAiChatModel` 的访问。有关 `MistralAiChatModel` 的更多信息，请参阅 [[Mistral AI Chat|MistralAI Chat Client]] 一节。

> [!quote]- 英文原文
> The `spring-ai-mistral-ai` dependency provides access also to the `MistralAiChatModel`. For more information about the `MistralAiChatModel` refer to the [[Mistral AI Chat|MistralAI Chat Client]] section.

接下来，创建一个 `MistralAiEmbeddingModel` 实例，并用它计算两段输入文本之间的相似度：

> [!quote]- 英文原文
> Next, create an `MistralAiEmbeddingModel` instance and use it to compute the similarity between two input texts:

```java
var mistralAiApi = MistralAiApi.builder()
        .apiKey(System.getenv("MISTRAL_AI_API_KEY"))
        .build();

var embeddingModel = MistralAiEmbeddingModel.builder()
        .mistralAiApi(mistralAiApi)
        .options(MistralAiEmbeddingOptions.builder()
                .model("mistral-embed")
                .encodingFormat("float")
                .build())
        .build();

EmbeddingResponse embeddingResponse = embeddingModel
        .embedForResponse(List.of("Hello World", "World is big and salvation is near"));
```

`MistralAiEmbeddingOptions` 提供了嵌入请求的配置信息。该选项类提供了 `builder()`，便于创建选项。

> [!quote]- 英文原文
> The `MistralAiEmbeddingOptions` provides the configuration information for the embedding requests. The options class offers a `builder()` for easy options creation.

**来源**：[Mistral AI Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/mistral-ai/embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
