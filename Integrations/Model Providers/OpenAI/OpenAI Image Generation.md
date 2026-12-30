---
title: OpenAI 图像生成
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/image.html
source_title: OpenAI Image Generation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI 图像生成（OpenAI Image Generation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 OpenAI 的图像生成模型，例如 GPT Image 模型。

> [!quote]- 英文原文
> Spring AI supports the image generation models from OpenAI, such as the GPT Image models.

> [!note] 说明
> Spring AI 对所有 OpenAI 模型都使用官方 `openai-java` SDK。如果你要从使用 Spring AI OpenAI 客户端的版本升级，请参阅 [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK 迁移]]。如有任何问题，请在 [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues) 上报告。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK for all OpenAI models. If you are upgrading from a version that used the Spring AI OpenAI client, see [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK Transition]]. Report any issues at [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues).

## 先决条件（Prerequisites）

你需要创建一个 OpenAI API 密钥，才能访问 ChatGPT 模型。

> [!quote]- 英文原文
> You will need to create an API key with OpenAI to access ChatGPT models.

请在 [OpenAI 注册页面](https://platform.openai.com/signup) 创建账户，并在 [API 密钥页面](https://platform.openai.com/account/api-keys) 生成令牌。

> [!quote]- 英文原文
> Create an account at [OpenAI signup page](https://platform.openai.com/signup) and generate the token on the [API Keys page](https://platform.openai.com/account/api-keys).

Spring AI 项目定义了一个名为 `spring.ai.openai.api-key` 的配置属性，你应将其设置为从 openai.com 获取的 `API Key` 的值。

> [!quote]- 英文原文
> The Spring AI project defines a configuration property named `spring.ai.openai.api-key` that you should set to the value of the `API Key` obtained from openai.com.

你可以在 `application.properties` 文件中设置此配置属性：

> [!quote]- 英文原文
> You can set this configuration property in your `application.properties` file:

```properties
spring.ai.openai.api-key=<your-openai-api-key>
```

为了在处理 API 密钥等敏感信息时增强安全性，你可以使用 Spring 表达式语言（SpEL）引用自定义环境变量：

> [!quote]- 英文原文
> For enhanced security when handling sensitive information like API keys, you can use Spring Expression Language (SpEL) to reference a custom environment variable:

> ```yaml
> # In application.yml
> spring:
>   ai:
>     openai:
>       api-key: ${OPENAI_API_KEY}
> ```

> ```bash
> # In your environment or .env file
> export OPENAI_API_KEY=<your-openai-api-key>
> ```

你也可以在应用程序代码中以编程方式设置此配置：

> [!quote]- 英文原文
> You can also set this configuration programmatically in your application code:

```java
// Retrieve API key from a secure source or environment variable
String apiKey = System.getenv("OPENAI_API_KEY");
```

## 自动配置（Auto-configuration）

Spring AI 为 OpenAI 图像生成客户端提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenAI Image Generation Client. To enable it add the following dependency to your project’s Maven `pom.xml` file:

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
> 请参阅 [[Project Setup#依赖管理（Dependency Management）|依赖管理]] 一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 图像生成属性（Image Generation Properties）

#### 连接属性（Connection Properties）

前缀 `spring.ai.openai` 用作用于连接 OpenAI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai` is used as the property prefix that lets you connect to OpenAI.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.openai.base-url` | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| `spring.ai.openai.api-key` | API 密钥 | - |
| `spring.ai.openai.organization-id` | 可选，用于指定 API 请求所使用的组织。 | - |
| `spring.ai.openai.timeout` | OpenAI 客户端的请求超时时间。 | 60 秒 |
| `spring.ai.openai.max-retries` | OpenAI 客户端的最大重试次数。 | 3 |
| `spring.ai.openai.proxy` | OpenAI 客户端的代理设置。 | - |
| `spring.ai.openai.custom-headers` | 要添加到 OpenAI 客户端请求的自定义 HTTP 头。 | 空 |
| `spring.ai.openai.connection-pool-metrics-enabled` | 是否为底层的 OkHttp 客户端启用连接池指标。 | false |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.openai.base-url | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | spring.ai.openai.api-key | The API Key | - |
> | spring.ai.openai.organization-id | Optionally you can specify which organization used for an API request. | - |
> | spring.ai.openai.timeout | Request timeout for the OpenAI client. | 60 sec. |
> | spring.ai.openai.max-retries | Maximum number of retries for the OpenAI client. | 3 |
> | spring.ai.openai.proxy | Proxy settings for the OpenAI client. | - |
> | spring.ai.openai.custom-headers | Custom HTTP headers to add to OpenAI client requests. | empty |
> | spring.ai.openai.connection-pool-metrics-enabled | Whether to enable connection pool metrics for the underlying OkHttp client. | false |

> [!tip] 提示
> 对于属于多个组织（或通过旧版用户 API 密钥访问其项目）的用户，可以选择指定某个 API 请求所使用的组织和项目。这些 API 请求的用量将计入所指定组织和项目的用量。

> [!quote]- 英文原文
> For users that belong to multiple organizations (or are accessing their projects through their legacy user API key), optionally, you can specify which organization and project is used for an API request. Usage from these API requests will count as usage for the specified organization and project.

#### 重试属性（Retry Properties）

OpenAI 模块不使用 `spring.ai.retry` 属性。OpenAI Java SDK 会自行重试失败的请求：对所有 OpenAI 模型设置 `spring.ai.openai.max-retries`（默认 `3`），或仅对此模型设置 `spring.ai.openai.image.max-retries`。有关使用 Spring AI 重试机制的提供方，请参阅[[Retry|重试]]。

> [!quote]- 英文原文
> The OpenAI module does not use the `spring.ai.retry` properties. The OpenAI Java SDK retries failed requests itself: set `spring.ai.openai.max-retries` (default `3`) for all OpenAI models, or `spring.ai.openai.image.max-retries` for this model only. See [[Retry]] for the providers that use the Spring AI retry.

#### 配置属性（Configuration Properties）

> [!note] 说明
> 图像自动配置的启用和禁用现在通过前缀为 `spring.ai.model.image` 的顶层属性来配置。
>
> 启用：`spring.ai.model.image=openai`（默认即启用）
>
> 禁用：`spring.ai.model.image=none`（或任何与 openai 不匹配的值）
>
> 此更改是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the image auto-configurations are now configured via top level properties with the prefix `spring.ai.model.image`.
>
> To enable, spring.ai.model.image=openai (It is enabled by default)
>
> To disable, spring.ai.model.image=none (or any value which doesn’t match openai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.openai.image` 是用于配置 OpenAI 的 `ImageModel` 实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai.image` is the property prefix that lets you configure the `ImageModel` implementation for OpenAI.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.image` | 启用 OpenAI 图像模型。 | openai |
| `spring.ai.openai.image.base-url` | 可选，覆盖 `spring.ai.openai.base-url`，以提供聊天专用的 URL | - |
| `spring.ai.openai.image.api-key` | 可选，覆盖 `spring.ai.openai.api-key`，以提供聊天专用的 API 密钥 | - |
| `spring.ai.openai.image.organization-id` | 可选，用于指定 API 请求所使用的组织。 | - |
| `spring.ai.openai.image.n` | 要生成的图像数量。必须介于 1 和 10 之间。 | - |
| `spring.ai.openai.image.model` | 用于图像生成的模型。 | `gpt-image-2.6-flare` |
| `spring.ai.openai.image.quality` | 所生成图像的质量：对于 GPT Image 模型，可选 `auto`（API 的默认值）、`low`、`medium` 或 `high`。 | - |
| `spring.ai.openai.image.response_format` | 已退役的 DALL-E 模型的旧参数：`url` 或 `b64_json`。GPT Image 模型不支持该参数，并且始终返回 base64 编码的图像。 | - |
| `spring.ai.openai.image.size` | 生成图像的尺寸，例如 `1024x1024`、`1536x1024`、`1024x1536` 或 `auto`。支持的尺寸取决于模型。 | - |
| `spring.ai.openai.image.width` | 生成图像的宽度。它与 `height` 一起设置 `size`。 | - |
| `spring.ai.openai.image.height` | 生成图像的高度。它与 `width` 一起设置 `size`。 | - |
| `spring.ai.openai.image.style` | 已退役的 DALL-E 模型的旧参数：`vivid` 或 `natural`。GPT Image 模型不支持该参数：请在提示词中描述风格。 | - |
| `spring.ai.openai.image.user` | 表示最终用户的唯一标识符，可帮助 OpenAI 监控和检测滥用行为。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.image | Enable OpenAI image model. | openai |
> | spring.ai.openai.image.base-url | Optional overrides the spring.ai.openai.base-url to provide chat specific url | - |
> | spring.ai.openai.image.api-key | Optional overrides the spring.ai.openai.api-key to provide chat specific api-key | - |
> | spring.ai.openai.image.organization-id | Optionally you can specify which organization used for an API request. | - |
> | spring.ai.openai.image.n | The number of images to generate. Must be between 1 and 10. | - |
> | spring.ai.openai.image.model | The model to use for image generation. | `gpt-image-2.6-flare` |
> | spring.ai.openai.image.quality | The quality of the image that will be generated: `auto` (the default of the API), `low`, `medium` or `high` for the GPT Image models. | - |
> | spring.ai.openai.image.response_format | Legacy parameter of the retired DALL-E models: `url` or `b64_json`. The GPT Image models do not support it and always return base64-encoded images. | - |
> | `spring.ai.openai.image.size` | The size of the generated images, for example `1024x1024`, `1536x1024`, `1024x1536` or `auto`. The sizes that are supported depend on the model. | - |
> | `spring.ai.openai.image.width` | The width of the generated images. Together with `height` it sets the `size`. | - |
> | `spring.ai.openai.image.height` | The height of the generated images. Together with `width` it sets the `size`. | - |
> | `spring.ai.openai.image.style` | Legacy parameter of the retired DALL-E models: `vivid` or `natural`. The GPT Image models do not support it: describe the style in the prompt. | - |
> | `spring.ai.openai.image.user` | A unique identifier representing your end-user, which can help OpenAI to monitor and detect abuse. | - |

> [!note] 说明
> 你可以覆盖通用的 `spring.ai.openai.base-url`、`spring.ai.openai.api-key`、`spring.ai.openai.organization-id` 属性。如果设置了 `spring.ai.openai.image.base-url`、`spring.ai.openai.image.api-key` 和 `spring.ai.openai.image.organization-id` 属性，它们将优先于通用属性。如果你想为不同的模型和不同的模型端点使用不同的 OpenAI 账户，这会很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.openai.base-url`, `spring.ai.openai.api-key`, `spring.ai.openai.organization-id` properties. The `spring.ai.openai.image.base-url`, `spring.ai.openai.image.api-key` and `spring.ai.openai.image.organization-id` properties if set take precedence over the common properties. This is useful if you want to use different OpenAI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.openai.image` 为前缀的属性都可以在运行时覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.openai.image` can be overridden at runtime.

## 运行时选项（Runtime Options）

[OpenAiImageOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiImageOptions.java) 提供了模型配置，例如要使用的模型、质量、尺寸等。

> [!quote]- 英文原文
> The [OpenAiImageOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiImageOptions.java) provides model configurations, such as the model to use, the quality, the size, etc.

在启动时，可以通过将 `OpenAiImageOptions` 传递给 `OpenAiImageModel.builder().options(…)` 来配置默认选项。或者，使用前面描述的 `spring.ai.openai.image.*` 属性。

> [!quote]- 英文原文
> On start-up, the default options can be configured by passing `OpenAiImageOptions` to `OpenAiImageModel.builder().options(…)`. Alternatively, use the `spring.ai.openai.image.*` properties described previously.

在运行时，你可以通过向 `ImagePrompt` 调用添加新的、特定于请求的选项来覆盖默认选项。例如，要覆盖质量和要创建的图像数量等 OpenAI 特有的选项，请使用以下代码示例：

> [!quote]- 英文原文
> At runtime you can override the default options by adding new, request specific, options to the `ImagePrompt` call. For example to override the OpenAI specific options such as quality and the number of images to create, use the following code example:

```java
ImageResponse response = openaiImageModel.call(
        new ImagePrompt("A light cream colored mini golden doodle",
        OpenAiImageOptions.builder()
                .quality("high")
                .n(4)
                .height(1024)
                .width(1024).build())

);
```

> [!tip] 提示
> 除了特定于模型的 [OpenAiImageOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiImageOptions.java) 之外，你还可以使用可移植的 [ImageOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptions.java) 实例，它通过 [ImageOptionsBuilder#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptionsBuilder.java) 创建。

> [!quote]- 英文原文
> In addition to the model specific [OpenAiImageOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiImageOptions.java) you can use a portable [ImageOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptions.java) instance, created with the [ImageOptionsBuilder#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptionsBuilder.java).

## 自定义 HTTP 客户端（Customizing the HTTP Client）

Spring AI 底层使用官方 `openai-java` SDK，并通过由 `SpringAiOpenAiHttpClient.Builder` 构建的自定义 OkHttp 客户端来配置其 HTTP 传输。你可以通过暴露一个或多个 `OpenAiHttpClientBuilderCustomizer` bean，在底层 `OkHttpClient` 创建之前拦截该 builder。每个 customizer 接收的都是所有 OpenAI 模型（聊天、嵌入、图像、音频、审核）所使用的同一个 builder，因此定制会统一生效。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK under the hood and configures its HTTP transport with a custom OkHttp client built by `SpringAiOpenAiHttpClient.Builder`. You can intercept that builder before the underlying `OkHttpClient` is created by exposing one or more `OpenAiHttpClientBuilderCustomizer` beans. Each customizer receives the same builder used by every OpenAI model (chat, embedding, image, audio, moderation), so the customization applies uniformly.

```java
@FunctionalInterface
public interface OpenAiHttpClientBuilderCustomizer {
    void customize(SpringAiOpenAiHttpClient.Builder builder);
}
```

典型用例包括：

- 注册 OkHttp 的 `Interceptor` 实例（认证、传播头、自定义日志记录）；

- 替换调度器的 `ExecutorService`（例如，将异步 I/O 路由到虚拟线程）；

- 配置代理、SSL、主机名验证，或 builder 所暴露的连接池大小。

> [!quote]- 英文原文
> Typical use cases include:
>
> - registering OkHttp `Interceptor` instances (authentication, propagation headers, custom logging);
>
> - swapping the dispatcher `ExecutorService` (for example, to route async I/O through virtual threads);
>
> - configuring proxy, SSL, hostname verification, or the connection-pool sizing exposed by the builder.

当存在多个 customizer 时，它们会按 `@Order` / `Ordered` 顺序、在 Spring AI 自身的默认值之后应用，因此用户代码优先。

> [!quote]- 英文原文
> When several customizers are present, they are applied in `@Order` / `Ordered` order, after Spring AI’s own defaults, so user code wins.

通过 `OpenAi*Model.Builder` 手动接入模型时，也可以使用相同的钩子：

> [!quote]- 英文原文
> The same hook is available when wiring a model manually via the `OpenAi*Model.Builder`:

```java
var chatModel = OpenAiChatModel.builder()
    .options(OpenAiChatOptions.builder().model("gpt-4o").build())
    .httpClientBuilderCustomizer(myCustomizer)
    .build();
```

**来源**：[OpenAI Image Generation](https://docs.spring.io/spring-ai/reference/integrations/models/openai/image.html) · Spring AI 2.1.1 · 译于 2026-12-20
