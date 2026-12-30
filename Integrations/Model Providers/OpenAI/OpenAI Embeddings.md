---
title: OpenAI 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/embeddings.html
source_title: OpenAI Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI 嵌入（OpenAI Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 OpenAI 的文本嵌入模型。OpenAI 的文本嵌入用于衡量文本字符串之间的关联程度。嵌入是由浮点数组成的向量（列表）。两个向量之间的距离衡量它们的关联程度：距离小表示关联度高，距离大表示关联度低。

> [!quote]- 英文原文
> Spring AI supports the OpenAI’s text embeddings models. OpenAI’s text embeddings measure the relatedness of text strings. An embedding is a vector (list) of floating point numbers. The distance between two vectors measures their relatedness. Small distances suggest high relatedness and large distances suggest low relatedness.

> [!note] 说明
> Spring AI 的所有 OpenAI 模型均使用官方 `openai-java` SDK。如果你要从使用 Spring AI OpenAI 客户端的版本升级，请参阅 [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK 迁移]]。如有问题，请在 [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues) 中报告。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK for all OpenAI models. If you are upgrading from a version that used the Spring AI OpenAI client, see [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK Transition]]. Report any issues at [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues).

## 先决条件（Prerequisites）

你需要通过 OpenAI 创建 API，以便访问 OpenAI 嵌入模型。

> [!quote]- 英文原文
> You will need to create an API with OpenAI to access OpenAI embeddings models.

在 [OpenAI 注册页面](https://platform.openai.com/signup) 创建账号，并在 [API 密钥页面](https://platform.openai.com/account/api-keys) 生成令牌。

> [!quote]- 英文原文
> Create an account at [OpenAI signup page](https://platform.openai.com/signup) and generate the token on the [API Keys page](https://platform.openai.com/account/api-keys).

Spring AI 项目定义了一个名为 `spring.ai.openai.api-key` 的配置属性，你应将其设置为从 openai.com 获取的 `API Key` 的值。

> [!quote]- 英文原文
> The Spring AI project defines a configuration property named `spring.ai.openai.api-key` that you should set to the value of the `API Key` obtained from openai.com.

你可以在 `application.properties` 文件中设置该配置属性：

> [!quote]- 英文原文
> You can set this configuration property in your `application.properties` file:

```properties
spring.ai.openai.api-key=<your-openai-api-key>
```

为了在处理 API 密钥等敏感信息时提高安全性，你可以使用 Spring 表达式语言（SpEL）引用环境变量：

> [!quote]- 英文原文
> For enhanced security when handling sensitive information like API keys, you can use Spring Expression Language (SpEL) to reference an environment variable:

  ```yaml
  # In application.yml
  spring:
    ai:
      openai:
        api-key: ${OPENAI_API_KEY}
  ```

  ```bash
  # In your environment or .env file
  export OPENAI_API_KEY=<your-openai-api-key>
  ```

你也可以在应用代码中以编程方式设置该配置：

> [!quote]- 英文原文
> You can also set this configuration programmatically in your application code:

```java
// Retrieve API key from a secure source or environment variable
String apiKey = System.getenv("OPENAI_API_KEY");
```

### 添加存储库和 BOM（Add Repositories and BOM）

Spring AI 的制品发布在 Maven Central 和 Spring Snapshot 存储库中。请参阅 [[Project Setup#构件仓库（Artifact Repositories）|制品存储库]] 一节，将这些存储库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为帮助管理依赖，Spring AI 提供了 BOM（物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅 [[Project Setup#依赖管理（Dependency Management）|依赖管理]] 一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 OpenAI 嵌入模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenAI Embedding Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

> [!tip] 提示
> 请参阅 [[Project Setup#依赖管理（Dependency Management）|依赖管理]] 一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 嵌入属性（Embedding Properties）

#### 重试属性（Retry Properties）

OpenAI 模块不使用 `spring.ai.retry` 属性。OpenAI Java SDK 会自行重试失败的请求：对所有 OpenAI 模型，可设置 `spring.ai.openai.max-retries`（默认 `3`）；也可仅为该模型设置 `spring.ai.openai.embedding.max-retries`。使用 Spring AI 重试的提供方请参阅[[Retry|重试]]。

> [!quote]- 英文原文
> The OpenAI module does not use the `spring.ai.retry` properties. The OpenAI Java SDK retries failed requests itself: set `spring.ai.openai.max-retries` (default `3`) for all OpenAI models, or `spring.ai.openai.embedding.max-retries` for this model only. See [[Retry]] for the providers that use the Spring AI retry.

#### 连接属性（Connection Properties）

前缀 `spring.ai.openai` 用作连接 OpenAI 的属性前缀。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.openai.base-url` | 要连接的 URL | https://api.openai.com |
| `spring.ai.openai.api-key` | API 密钥 | - |
| `spring.ai.openai.organization-id` | 可选，指定 API 请求使用的组织。 | - |
| `spring.ai.openai.timeout` | OpenAI 客户端的请求超时时间。 | 60 秒 |
| `spring.ai.openai.max-retries` | OpenAI 客户端的最大重试次数。 | 3 |
| `spring.ai.openai.proxy` | OpenAI 客户端的代理设置。 | - |
| `spring.ai.openai.custom-headers` | 添加到 OpenAI 客户端请求的自定义 HTTP 标头。 | 空 |
| `spring.ai.openai.connection-pool-metrics-enabled` | 是否为底层 OkHttp 客户端启用连接池指标。 | false |

> [!quote]- 英文原文
> The prefix `spring.ai.openai` is used as the property prefix that lets you connect to OpenAI.
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.openai.base-url | The URL to connect to | https://api.openai.com |
> | spring.ai.openai.api-key | The API Key | - |
> | spring.ai.openai.organization-id | Optionally you can specify which organization used for an API request. | - |
> | spring.ai.openai.timeout | Request timeout for the OpenAI client. | 60 sec. |
> | spring.ai.openai.max-retries | Maximum number of retries for the OpenAI client. | 3 |
> | spring.ai.openai.proxy | Proxy settings for the OpenAI client. | - |
> | spring.ai.openai.custom-headers | Custom HTTP headers to add to OpenAI client requests. | empty |
> | spring.ai.openai.connection-pool-metrics-enabled | Whether to enable connection pool metrics for the underlying OkHttp client. | false |

> [!tip] 提示
> 对于属于多个组织（或通过旧版用户 API 密钥访问项目）的用户，可以选择指定 API 请求所使用的组织和项目。这些 API 请求的用量将计入所指定组织和项目的用量。

> [!quote]- 英文原文
> For users that belong to multiple organizations (or are accessing their projects through their legacy user API key), optionally, you can specify which organization and project is used for an API request. Usage from these API requests will count as usage for the specified organization and project.

#### 配置属性（Configuration Properties）

> [!note] 说明
> 嵌入自动配置的启用和禁用现在通过前缀为 `spring.ai.model.embedding` 的顶级属性进行配置。
>
> 要启用，请设置 spring.ai.model.embedding=openai（默认已启用）。
>
> 要禁用，请设置 spring.ai.model.embedding=none（或任何与 openai 不匹配的值）。
>
> 做出这一更改是为了允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding=openai (It is enabled by default)
>
> To disable, spring.ai.model.embedding=none (or any value which doesn’t match openai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.openai.embedding` 是用于配置 OpenAI 的 `EmbeddingModel` 实现的属性前缀。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding` | 启用 OpenAI 嵌入模型。 | openai |
| `spring.ai.openai.embedding.base-url` | 可选，覆盖 spring.ai.openai.base-url，以提供嵌入专用的 URL | - |
| `spring.ai.openai.embedding.api-key` | 可选，覆盖 spring.ai.openai.api-key，以提供嵌入专用的 api-key | - |
| `spring.ai.openai.embedding.organization-id` | 可选，指定 API 请求使用的组织。 | - |
| `spring.ai.openai.embedding.metadata-mode` | 文档内容提取模式。 | EMBED |
| `spring.ai.openai.embedding.model` | 要使用的模型 | text-embedding-ada-002（其他选项：text-embedding-3-large、text-embedding-3-small） |
| `spring.ai.openai.embedding.encoding-format` | 返回嵌入的格式，可以是 float 或 base64。 | - |
| `spring.ai.openai.embedding.user` | 代表最终用户的唯一标识符，可帮助 OpenAI 监控和检测滥用行为。 | - |
| `spring.ai.openai.embedding.dimensions` | 输出嵌入应具有的维数。仅在 `text-embedding-3` 及更高版本的模型中受支持。 | - |
| `spring.ai.openai.embedding.extra-body` | 发送给 OpenAI 兼容提供方的额外请求体属性。 | - |

> [!quote]- 英文原文
> The prefix `spring.ai.openai.embedding` is property prefix that configures the `EmbeddingModel` implementation for OpenAI.
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding | Enable OpenAI embedding model. | openai |
> | spring.ai.openai.embedding.base-url | Optional overrides the spring.ai.openai.base-url to provide embedding specific url | - |
> | spring.ai.openai.embedding.api-key | Optional overrides the spring.ai.openai.api-key to provide embedding specific api-key | - |
> | spring.ai.openai.embedding.organization-id | Optionally you can specify which organization used for an API request. | - |
> | spring.ai.openai.embedding.metadata-mode | Document content extraction mode. | EMBED |
> | spring.ai.openai.embedding.model | The model to use | text-embedding-ada-002 (other options: text-embedding-3-large, text-embedding-3-small) |
> | spring.ai.openai.embedding.encoding-format | The format to return the embeddings in. Can be either float or base64. | - |
> | spring.ai.openai.embedding.user | A unique identifier representing your end-user, which can help OpenAI to monitor and detect abuse. | - |
> | spring.ai.openai.embedding.dimensions | The number of dimensions the resulting output embeddings should have. Only supported in `text-embedding-3` and later models. | - |
> | spring.ai.openai.embedding.extra-body | Additional body properties to send to the OpenAI-compatible provider. | - |

> [!note] 说明
> 你可以为 `ChatModel` 和 `EmbeddingModel` 实现覆盖通用的 `spring.ai.openai.base-url` 和 `spring.ai.openai.api-key`。如果设置了 `spring.ai.openai.embedding.base-url` 和 `spring.ai.openai.embedding.api-key` 属性，它们优先于通用属性。同样，如果设置了 `spring.ai.openai.chat.base-url` 和 `spring.ai.openai.chat.api-key` 属性，它们优先于通用属性。当你希望为不同的模型和不同的模型端点使用不同的 OpenAI 账号时，这很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.openai.base-url` and `spring.ai.openai.api-key` for the `ChatModel` and `EmbeddingModel` implementations. The `spring.ai.openai.embedding.base-url` and `spring.ai.openai.embedding.api-key` properties if set take precedence over the common properties. Similarly, the `spring.ai.openai.chat.base-url` and `spring.ai.openai.chat.api-key` properties if set take precedence over the common properties. This is useful if you want to use different OpenAI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.openai.embedding` 为前缀的属性都可以在运行时覆盖：只需在 `EmbeddingRequest` 调用中添加请求特定的[[OpenAI Embeddings#运行时选项（Runtime Options）|运行时选项]]。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.openai.embedding` can be overridden at runtime by adding a request specific [[OpenAI Embeddings#运行时选项（Runtime Options）|Runtime Options]] to the `EmbeddingRequest` call.

## 运行时选项（Runtime Options）

[OpenAiEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiEmbeddingOptions.java) 提供 OpenAI 配置，例如要使用的模型等。

> [!quote]- 英文原文
> The [OpenAiEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiEmbeddingOptions.java) provides the OpenAI configurations, such as the model to use and etc.

默认选项也可以通过 `spring.ai.openai.embedding.*` 属性进行配置。

> [!quote]- 英文原文
> The default options can be configured using the `spring.ai.openai.embedding.*` properties as well.

启动时，使用 `OpenAiEmbeddingModel.builder().options(…​)` 设置所有嵌入请求使用的默认选项。运行时，你可以使用 `OpenAiEmbeddingOptions` 实例作为 `EmbeddingRequest` 的一部分来覆盖默认选项。

> [!quote]- 英文原文
> At start-time, use `OpenAiEmbeddingModel.builder().options(…​)` to set the default options used for all embedding requests. At run-time you can override the default options, using a `OpenAiEmbeddingOptions` instance as part of your `EmbeddingRequest`.

例如，要为特定请求覆盖默认模型名称：

> [!quote]- 英文原文
> For example to override the default model name for a specific request:

```java
EmbeddingResponse embeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
        OpenAiEmbeddingOptions.builder()
            .model("Different-Embedding-Model-Deployment-Name")
        .build()));
```

## 示例控制器（Sample Controller）

这将创建一个可以注入到你的类中的 `EmbeddingModel` 实现。下面是一个使用该 `EmbeddingModel` 实现的简单 `@Controller` 类示例。

> [!quote]- 英文原文
> This will create a `EmbeddingModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the `EmbeddingModel` implementation.

```application.properties
spring.ai.openai.api-key=YOUR_API_KEY
spring.ai.openai.embedding.model=text-embedding-ada-002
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
        EmbeddingResponse embeddingResponse = this.embeddingModel.embedForResponse(List.of(message));
        return Map.of("embedding", embeddingResponse);
    }
}
```

## 手动配置（Manual Configuration）

如果不使用 Spring Boot，你可以手动配置 OpenAI 嵌入模型。为此，请将 `spring-ai-openai` 依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> If you are not using Spring Boot, you can manually configure the OpenAI Embedding Model. For this add the `spring-ai-openai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-openai'
}
```

> [!tip] 提示
> 请参阅 [[Project Setup#依赖管理（Dependency Management）|依赖管理]] 一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!note] 说明
> `spring-ai-openai` 依赖还提供对 `OpenAiChatModel` 的访问。有关 `OpenAiChatModel` 的更多信息，请参阅 [[OpenAI Chat|OpenAI 聊天客户端]] 一节。

> [!quote]- 英文原文
> The `spring-ai-openai` dependency provides access also to the `OpenAiChatModel`. For more information about the `OpenAiChatModel` refer to the [[OpenAI Chat|OpenAI Chat Client]] section.

接下来，创建一个 `OpenAiEmbeddingModel` 实例，并用它计算两段输入文本之间的相似度：

> [!quote]- 英文原文
> Next, create an `OpenAiEmbeddingModel` instance and use it to compute the similarity between two input texts:

```java
var embeddingModel = OpenAiEmbeddingModel.builder()
        .metadataMode(MetadataMode.EMBED)
        .options(OpenAiEmbeddingOptions.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .model("text-embedding-ada-002")
                .user("user-6")
                .build())
        .build();

EmbeddingResponse embeddingResponse = embeddingModel
        .embedForResponse(List.of("Hello World", "World is big and salvation is near"));
```

`OpenAiEmbeddingOptions` 提供嵌入请求的配置信息。该 API 与选项类提供了 `builder()`，便于轻松创建选项。

> [!quote]- 英文原文
> The `OpenAiEmbeddingOptions` provides the configuration information for the embedding requests. The api and options class offers a `builder()` for easy options creation.

## 自定义 HTTP 客户端（Customizing the HTTP Client）

Spring AI 在底层使用官方 `openai-java` SDK，并使用由 `SpringAiOpenAiHttpClient.Builder` 构建的自定义 OkHttp 客户端来配置其 HTTP 传输。你可以通过暴露一个或多个 `OpenAiHttpClientBuilderCustomizer` bean，在创建底层 `OkHttpClient` 之前拦截该构建器。每个 customizer 接收的都是所有 OpenAI 模型（聊天、嵌入、图像、音频、审核）共用的同一个构建器，因此自定义会统一生效。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK under the hood and configures its HTTP transport with a custom OkHttp client built by `SpringAiOpenAiHttpClient.Builder`. You can intercept that builder before the underlying `OkHttpClient` is created by exposing one or more `OpenAiHttpClientBuilderCustomizer` beans. Each customizer receives the same builder used by every OpenAI model (chat, embedding, image, audio, moderation), so the customization applies uniformly.

```java
@FunctionalInterface
public interface OpenAiHttpClientBuilderCustomizer {
    void customize(SpringAiOpenAiHttpClient.Builder builder);
}
```

典型用例包括：

- 注册 OkHttp `Interceptor` 实例（身份验证、传播标头、自定义日志记录）；

- 替换调度器的 `ExecutorService`（例如，将异步 I/O 路由到虚拟线程）；

- 配置构建器公开的代理、SSL、主机名验证或连接池大小。

> [!quote]- 英文原文
> Typical use cases include:
>
> - registering OkHttp `Interceptor` instances (authentication, propagation headers, custom logging);
>
> - swapping the dispatcher `ExecutorService` (for example, to route async I/O through virtual threads);
>
> - configuring proxy, SSL, hostname verification, or the connection-pool sizing exposed by the builder.

当存在多个 customizer 时，它们按照 `@Order` / `Ordered` 的顺序在 Spring AI 自身的默认设置之后应用，因此用户代码优先生效。

> [!quote]- 英文原文
> When several customizers are present, they are applied in `@Order` / `Ordered` order, after Spring AI’s own defaults, so user code wins.

通过 `OpenAi*Model.Builder` 手动装配模型时，也可以使用同一个钩子：

> [!quote]- 英文原文
> The same hook is available when wiring a model manually via the `OpenAi*Model.Builder`:

```java
var chatModel = OpenAiChatModel.builder()
    .options(OpenAiChatOptions.builder().model("gpt-4o").build())
    .httpClientBuilderCustomizer(myCustomizer)
    .build();
```

**来源**：[OpenAI Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/openai/embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
