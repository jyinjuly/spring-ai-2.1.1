---
title: 审核
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/moderation.html
source_title: Moderation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 审核（Moderation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 简介（Introduction）

Spring AI 支持 OpenAI 的审核（Moderation）模型，你可以用它检测文本中可能有害或敏感的内容。有关 OpenAI 审核模型的更多信息，请参阅此[指南](https://platform.openai.com/docs/guides/moderation)。

> [!quote]- 英文原文
> Spring AI supports OpenAI’s Moderation model, which allows you to detect potentially harmful or sensitive content in text. Follow this [guide](https://platform.openai.com/docs/guides/moderation) to for more information on OpenAI’s moderation model.

> [!note] 说明
> Spring AI 为所有 OpenAI 模型使用官方 `openai-java` SDK。如果你是从使用 Spring AI OpenAI 客户端的版本升级而来，请参阅 [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK 过渡]]。如有任何问题，请在 [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues) 报告。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK for all OpenAI models. If you are upgrading from a version that used the Spring AI OpenAI client, see [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK Transition]]. Report any issues at [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues).

## 前置条件（Prerequisites）

1. 创建 OpenAI 账号并获取 API 密钥。你可以在 [OpenAI 注册页面](https://platform.openai.com/signup) 注册，并在 [API 密钥页面](https://platform.openai.com/account/api-keys) 生成 API 密钥。

2. 将 `spring-ai-openai` 依赖添加到项目的构建文件中。更多信息请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> 1. Create an OpenAI account and obtain an API key. You can sign up at the [OpenAI signup page](https://platform.openai.com/signup) and generate an API key on the [API Keys page](https://platform.openai.com/account/api-keys).
>
> 2. Add the `spring-ai-openai` dependency to your project’s build file. For more information, refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section.

## 自动配置（Auto-configuration）

Spring AI 为 OpenAI 审核模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenAI Moderation Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 审核属性（Moderation Properties）

### 连接属性（Connection Properties）

前缀 `spring.ai.openai` 用作连接 OpenAI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai` is used as the property prefix that lets you connect to OpenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.openai.base-url` | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| `spring.ai.openai.api-key` | API 密钥 | - |
| `spring.ai.openai.organization-id` | 可选地，你可以指定用于 API 请求的组织。 | - |
| `spring.ai.openai.timeout` | OpenAI 客户端的请求超时时间。 | 60 秒。 |
| `spring.ai.openai.max-retries` | OpenAI 客户端的最大重试次数。 | 3 |
| `spring.ai.openai.proxy` | OpenAI 客户端的代理设置。 | - |
| `spring.ai.openai.custom-headers` | 添加到 OpenAI 客户端请求的自定义 HTTP 头。 | 空 |
| `spring.ai.openai.connection-pool-metrics-enabled` | 是否为底层 OkHttp 客户端启用连接池指标。 | false |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.openai.base-url | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | spring.ai.openai.api-key | The API Key | - |
> | spring.ai.openai.organization-id | Optionally you can specify which organization is used for an API request. | - |
> | spring.ai.openai.timeout | Request timeout for the OpenAI client. | 60 sec. |
> | spring.ai.openai.max-retries | Maximum number of retries for the OpenAI client. | 3 |
> | spring.ai.openai.proxy | Proxy settings for the OpenAI client. | - |
> | spring.ai.openai.custom-headers | Custom HTTP headers to add to OpenAI client requests. | empty |
> | spring.ai.openai.connection-pool-metrics-enabled | Whether to enable connection pool metrics for the underlying OkHttp client. | false |

> [!tip] 提示
> 对于属于多个组织（或通过其旧版用户 API 密钥访问项目）的用户，可以选择指定 API 请求所使用的组织和项目。这些 API 请求的用量将计入所指定组织和项目的用量。

> [!quote]- 英文原文
> For users that belong to multiple organizations (or are accessing their projects through their legacy user API key), optionally, you can specify which organization and project is used for an API request. Usage from these API requests will count as usage for the specified organization and project.

### 配置属性（Configuration Properties）

> [!note] 说明
> 嵌入自动配置的启用和禁用现在通过前缀为 `spring.ai.model.moderation` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.moderation=openai`（默认已启用）
>
> 要禁用，请设置 `spring.ai.model.moderation=none`（或任何与 `openai` 不匹配的值）
>
> 作出这项改动是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.moderation`.
>
> To enable, spring.ai.model.moderation=openai (It is enabled by default)
>
> To disable, spring.ai.model.moderation=none (or any value which doesn’t match openai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.openai.moderation` 用作配置 OpenAI 审核模型的属性前缀。

> [!quote]- 英文原文
> The prefix spring.ai.openai.moderation is used as the property prefix for configuring the OpenAI moderation model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.moderation` | 启用审核模型 | `openai` |
| `spring.ai.openai.moderation.base-url` | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| `spring.ai.openai.moderation.api-key` | API 密钥 | - |
| `spring.ai.openai.moderation.organization-id` | 可选地，你可以指定用于 API 请求的组织。 | - |
| `spring.ai.openai.moderation.model` | 用于审核的模型 ID。 | omni-moderation-latest |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.moderation | Enable Moderation model | openai |
> | spring.ai.openai.moderation.base-url | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | spring.ai.openai.moderation.api-key | The API Key | - |
> | spring.ai.openai.moderation.organization-id | Optionally you can specify which organization is used for an API request. | - |
> | spring.ai.openai.moderation.model | ID of the model to use for moderation. | omni-moderation-latest |

> [!note] 说明
> 你可以覆盖通用的 `spring.ai.openai.base-url`、`spring.ai.openai.api-key`、`spring.ai.openai.organization-id` 属性。如果设置了 `spring.ai.openai.moderation.base-url`、`spring.ai.openai.moderation.api-key` 和 `spring.ai.openai.moderation.organization-id` 属性，它们将优先于通用属性。如果你想为不同的模型和不同的模型端点使用不同的 OpenAI 账户，这会很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.openai.base-url`, `spring.ai.openai.api-key`, `spring.ai.openai.organization-id` properties. The `spring.ai.openai.moderation.base-url`, `spring.ai.openai.moderation.api-key` and `spring.ai.openai.moderation.organization-id` properties, if set, take precedence over the common properties. This is useful if you want to use different OpenAI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.openai.moderation` 为前缀的属性都可以在运行时覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.openai.moderation` can be overridden at runtime.

## 运行时选项（Runtime Options）

`OpenAiModerationOptions` 类提供了发出审核请求时可用的选项。启动时会使用 `spring.ai.openai.moderation` 指定的选项，但你可以在运行时覆盖这些选项。

> [!quote]- 英文原文
> The OpenAiModerationOptions class provides the options to use when making a moderation request. On start-up, the options specified by spring.ai.openai.moderation are used, but you can override these at runtime.

例如：

> [!quote]- 英文原文
> For example:

```java
OpenAiModerationOptions moderationOptions = OpenAiModerationOptions.builder()
    .model("omni-moderation-latest")
    .build();

ModerationPrompt moderationPrompt = new ModerationPrompt("Text to be moderated", moderationOptions);
ModerationResponse response = openAiModerationModel.call(moderationPrompt);

// Access the moderation results
Moderation moderation = response.getResult().getOutput();

// Print general information
System.out.println("Moderation ID: " + moderation.getId());
System.out.println("Model used: " + moderation.getModel());

// Access the moderation results (there's usually only one, but it's a list)
for (ModerationResult result : moderation.getResults()) {
    System.out.println("\nModeration Result:");
    System.out.println("Flagged: " + result.isFlagged());

    // Access categories
    Categories categories = result.getCategories();
    System.out.println("\nCategories:");
    System.out.println("Sexual: " + categories.isSexual());
    System.out.println("Hate: " + categories.isHate());
    System.out.println("Harassment: " + categories.isHarassment());
    System.out.println("Self-Harm: " + categories.isSelfHarm());
    System.out.println("Sexual/Minors: " + categories.isSexualMinors());
    System.out.println("Hate/Threatening: " + categories.isHateThreatening());
    System.out.println("Violence/Graphic: " + categories.isViolenceGraphic());
    System.out.println("Self-Harm/Intent: " + categories.isSelfHarmIntent());
    System.out.println("Self-Harm/Instructions: " + categories.isSelfHarmInstructions());
    System.out.println("Harassment/Threatening: " + categories.isHarassmentThreatening());
    System.out.println("Violence: " + categories.isViolence());

    // Access category scores
    CategoryScores scores = result.getCategoryScores();
    System.out.println("\nCategory Scores:");
    System.out.println("Sexual: " + scores.getSexual());
    System.out.println("Hate: " + scores.getHate());
    System.out.println("Harassment: " + scores.getHarassment());
    System.out.println("Self-Harm: " + scores.getSelfHarm());
    System.out.println("Sexual/Minors: " + scores.getSexualMinors());
    System.out.println("Hate/Threatening: " + scores.getHateThreatening());
    System.out.println("Violence/Graphic: " + scores.getViolenceGraphic());
    System.out.println("Self-Harm/Intent: " + scores.getSelfHarmIntent());
    System.out.println("Self-Harm/Instructions: " + scores.getSelfHarmInstructions());
    System.out.println("Harassment/Threatening: " + scores.getHarassmentThreatening());
    System.out.println("Violence: " + scores.getViolence());
}
```

## 手动配置（Manual Configuration）

将 `spring-ai-openai` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-openai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `OpenAiModerationModel`：

> [!quote]- 英文原文
> Next, create an OpenAiModerationModel:

```java
OpenAiModerationOptions moderationOptions = OpenAiModerationOptions.builder()
    .apiKey(System.getenv("OPENAI_API_KEY"))
    .model("omni-moderation-latest")
    .build();

OpenAiModerationModel openAiModerationModel = OpenAiModerationModel.builder()
    .options(moderationOptions)
    .build();

ModerationPrompt moderationPrompt = new ModerationPrompt("Text to be moderated", moderationOptions);
ModerationResponse response = openAiModerationModel.call(moderationPrompt);
```

## 自定义 HTTP 客户端（Customizing the HTTP Client）

Spring AI 在底层使用官方 `openai-java` SDK，并用由 `SpringAiOpenAiHttpClient.Builder` 构建的自定义 OkHttp 客户端配置其 HTTP 传输。你可以通过暴露一个或多个 `OpenAiHttpClientBuilderCustomizer` bean，在底层 `OkHttpClient` 创建之前拦截该 builder。每个 customizer 都会收到所有 OpenAI 模型（聊天、嵌入、图像、音频、审核）共用的同一个 builder，因此自定义会统一生效。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK under the hood and configures its HTTP transport with a custom OkHttp client built by `SpringAiOpenAiHttpClient.Builder`. You can intercept that builder before the underlying `OkHttpClient` is created by exposing one or more `OpenAiHttpClientBuilderCustomizer` beans. Each customizer receives the same builder used by every OpenAI model (chat, embedding, image, audio, moderation), so the customization applies uniformly.

```java
@FunctionalInterface
public interface OpenAiHttpClientBuilderCustomizer {
    void customize(SpringAiOpenAiHttpClient.Builder builder);
}
```

典型用例包括：

- 注册 OkHttp `Interceptor` 实例（身份验证、传播头、自定义日志记录）；

- 替换 dispatcher 的 `ExecutorService`（例如，将异步 I/O 路由到虚拟线程）；

- 配置 builder 提供的代理、SSL、主机名验证或连接池大小。

> [!quote]- 英文原文
> Typical use cases include:
>
> - registering OkHttp `Interceptor` instances (authentication, propagation headers, custom logging);
>
> - swapping the dispatcher `ExecutorService` (for example, to route async I/O through virtual threads);
>
> - configuring proxy, SSL, hostname verification, or the connection-pool sizing exposed by the builder.

当存在多个 customizer 时，它们会按 `@Order` / `Ordered` 顺序在 Spring AI 自身的默认值之后应用，因此用户代码会胜出。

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

## 示例代码（Example Code）

`OpenAiModerationModelIT` 测试提供了一些使用该库的通用示例。你可以参考该测试获取更详细的使用示例。

> [!quote]- 英文原文
> The `OpenAiModerationModelIT` test provides some general examples of how to use the library. You can refer to this test for more detailed usage examples.

**来源**：[Moderation](https://docs.spring.io/spring-ai/reference/integrations/models/openai/moderation.html) · Spring AI 2.1.1 · 译于 2026-12-20
