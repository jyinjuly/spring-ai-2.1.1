---
title: Anthropic 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/chat.html
source_title: Anthropic Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Anthropic 聊天（Anthropic Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过官方 [Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java) 支持 Anthropic 的 Claude 模型，让你可以通过 Anthropic 的 API 访问 Claude。

> [!quote]- 英文原文
> Spring AI supports Anthropic’s Claude models through the official [Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java), providing access to Claude through Anthropic’s API.

## 前提条件（Prerequisites）

在 [Anthropic Console](https://console.anthropic.com/) 创建账户，并在 [API 密钥页面](https://console.anthropic.com/settings/keys) 生成 API 密钥。

> [!quote]- 英文原文
> Create an account at the [Anthropic Console](https://console.anthropic.com/) and generate an API key on the [API Keys page](https://console.anthropic.com/settings/keys).

### 添加存储库和 BOM（Add Repositories and BOM）

Spring AI 制品发布在 Maven Central 和 Spring Snapshot 存储库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品存储库]]一节，将这些存储库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为了便于管理依赖，Spring AI 提供了 BOM（物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-Configuration）

Spring Boot 自动配置可通过 `spring-ai-starter-model-anthropic` starter 获得。

> [!quote]- 英文原文
> Spring Boot auto-configuration is available via the `spring-ai-starter-model-anthropic` starter.

**Maven**

将其添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add it to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-anthropic</artifactId>
</dependency>
```

**Gradle**

或者添加到 Gradle 的 `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-anthropic'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 配置属性（Configuration Properties）

使用 `spring.ai.anthropic.*` 属性配置 Anthropic 连接和聊天选项：

> [!quote]- 英文原文
> Use the `spring.ai.anthropic.*` properties to configure the Anthropic connection and chat options:

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.anthropic.api-key` | Anthropic API 密钥 | - |
| `spring.ai.anthropic.base-url` | API 基础 URL | [api.anthropic.com](https://api.anthropic.com) |
| `spring.ai.anthropic.timeout` | 在启动时固化到共享 HTTP 客户端中的构造期默认超时。可通过在 `ChatClient` 上设置的 `AnthropicChatOptions.timeout()` 或按请求的提示词选项，在每次调用时覆盖。 | `60s` |
| `spring.ai.anthropic.max-retries` | 失败请求的最大重试次数 | `2` |
| `spring.ai.anthropic.custom-headers.*` | 添加到所有 Anthropic 客户端请求的自定义 HTTP 标头 | - |
| `spring.ai.anthropic.chat.model` | 模型名称 | `claude-haiku-4-5` |
| `spring.ai.anthropic.chat.max-tokens` | 最大 token 数 | `4096` |
| `spring.ai.anthropic.chat.temperature` | 已弃用，会记录 `WARN` 日志并被忽略；请移除该属性。 | - |
| `spring.ai.anthropic.chat.top-p` | 已弃用，会记录 `WARN` 日志并被忽略；请移除该属性。 | - |
| `spring.ai.anthropic.chat.top-k` | 已弃用，会记录 `WARN` 日志并被忽略；请移除该属性。 | - |
| `spring.ai.anthropic.chat.cache-options.strategy` | 要使用的缓存策略 | `NONE` |
| `spring.ai.anthropic.chat.cache-options.multi-block-system-caching` | 为每条系统消息使用单独的块 | `false` |
| `spring.ai.anthropic.chat.http-headers` | 传递给单个 API 调用的按请求 HTTP 标头。 | - |
| `spring.ai.anthropic.chat.inference-geo` | 处理请求的地理区域（`us` 或 `eu`） | - |
| `spring.ai.anthropic.chat.web-search-tool.max-uses` | 每次请求的最大网页搜索次数 | - |
| `spring.ai.anthropic.chat.web-search-tool.allowed-domains` | 以逗号分隔的域名列表，用于限制搜索结果 | - |
| `spring.ai.anthropic.chat.web-search-tool.blocked-domains` | 以逗号分隔的域名列表，用于从搜索结果中排除 | - |
| `spring.ai.anthropic.chat.web-search-tool.user-location.city` | 用于本地化搜索结果的城市 | - |
| `spring.ai.anthropic.chat.web-search-tool.user-location.country` | ISO 3166-1 alpha-2 国家/地区代码 | - |
| `spring.ai.anthropic.chat.web-search-tool.user-location.region` | 地区或州 | - |
| `spring.ai.anthropic.chat.web-search-tool.user-location.timezone` | IANA 时区标识符 | - |
| `spring.ai.anthropic.chat.service-tier` | 容量路由：`auto`（如果可用则使用优先级容量）或 `standard_only`（始终使用标准容量）。请参阅[服务层级](https://docs.claude.com/en/api/service-tiers)。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.anthropic.api-key` | Anthropic API key | - |
> | `spring.ai.anthropic.base-url` | API base URL | [api.anthropic.com](https://api.anthropic.com) |
> | `spring.ai.anthropic.timeout` | Construction-time default timeout baked into the shared HTTP client at startup. Can be overridden per call via `AnthropicChatOptions.timeout()` set on a `ChatClient` or per-request prompt options. | `60s` |
> | `spring.ai.anthropic.max-retries` | Maximum number of retries for failed requests | `2` |
> | `spring.ai.anthropic.custom-headers.*` | Custom HTTP headers to add to all Anthropic client requests | - |
> | `spring.ai.anthropic.chat.model` | Model name | `claude-haiku-4-5` |
> | `spring.ai.anthropic.chat.max-tokens` | Maximum tokens | `4096` |
> | `spring.ai.anthropic.chat.temperature` | Deprecated and ignored with a `WARN` log; remove this property. | - |
> | `spring.ai.anthropic.chat.top-p` | Deprecated and ignored with a `WARN` log; remove this property. | - |
> | `spring.ai.anthropic.chat.top-k` | Deprecated and ignored with a `WARN` log; remove this property. | - |
> | `spring.ai.anthropic.chat.cache-options.strategy` | Caching strategy to use | `NONE` |
> | `spring.ai.anthropic.chat.cache-options.multi-block-system-caching` | Use separate blocks for each system message | `false` |
> | `spring.ai.anthropic.chat.http-headers` | Per-request HTTP headers to pass to individual API calls. | - |
> | `spring.ai.anthropic.chat.inference-geo` | Geographic region where the request is processed (`us` or `eu`) | - |
> | `spring.ai.anthropic.chat.web-search-tool.max-uses` | Maximum number of web searches per request | - |
> | `spring.ai.anthropic.chat.web-search-tool.allowed-domains` | Comma-separated list of domains to restrict search results to | - |
> | `spring.ai.anthropic.chat.web-search-tool.blocked-domains` | Comma-separated list of domains to exclude from search results | - |
> | `spring.ai.anthropic.chat.web-search-tool.user-location.city` | City for localizing search results | - |
> | `spring.ai.anthropic.chat.web-search-tool.user-location.country` | ISO 3166-1 alpha-2 country code | - |
> | `spring.ai.anthropic.chat.web-search-tool.user-location.region` | Region or state | - |
> | `spring.ai.anthropic.chat.web-search-tool.user-location.timezone` | IANA timezone identifier | - |
> | `spring.ai.anthropic.chat.service-tier` | Capacity routing: `auto` (use priority if available) or `standard_only` (always standard). See [Service Tiers](https://docs.claude.com/en/api/service-tiers). | - |

## 手动配置（Manual Configuration）

[AnthropicChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-anthropic/src/main/java/org/springframework/ai/anthropic/AnthropicChatModel.java) 实现了 `ChatModel` 接口，并使用官方 Anthropic Java SDK 连接 Claude。

> [!quote]- 英文原文
> The [AnthropicChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-anthropic/src/main/java/org/springframework/ai/anthropic/AnthropicChatModel.java) implements the `ChatModel` interface and uses the official Anthropic Java SDK to connect to Claude.

**Maven**

将 `spring-ai-anthropic` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-anthropic` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-anthropic</artifactId>
</dependency>
```

**Gradle**

或者添加到 Gradle 的 `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-anthropic'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 身份验证（Authentication）

你可以通过编程方式或环境变量配置 API 密钥：

> [!quote]- 英文原文
> Configure your API key either programmatically or via environment variable:

```java
var chatOptions = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(1024)
    .apiKey(System.getenv("ANTHROPIC_API_KEY"))
    .build();

var chatModel = AnthropicChatModel.builder()
    .options(chatOptions)
    .build();
```

或者设置环境变量，让 SDK 自动检测它：

> [!quote]- 英文原文
> Or set the environment variable and let the SDK auto-detect it:

```bash
export ANTHROPIC_API_KEY=<your-api-key>
```

```java
// API key will be detected from ANTHROPIC_API_KEY environment variable
var chatModel = AnthropicChatModel.builder()
    .options(AnthropicChatOptions.builder()
        .model("claude-sonnet-4-6")
        .maxTokens(1024)
        .build())
    .build();
```

### 基本用法（Basic Usage）

```java
ChatResponse response = chatModel.call(
    new Prompt("Generate the names of 5 famous pirates."));

// Or with streaming responses
Flux<ChatResponse> stream = chatModel.stream(
    new Prompt("Generate the names of 5 famous pirates."));
```

## 运行时选项（Runtime Options）

[AnthropicChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-anthropic/src/main/java/org/springframework/ai/anthropic/AnthropicChatOptions.java) 类提供模型配置，例如要使用的模型、最大 token 数和停止序列。

> [!quote]- 英文原文
> The [AnthropicChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-anthropic/src/main/java/org/springframework/ai/anthropic/AnthropicChatOptions.java) class provides model configurations such as the model to use, max tokens and stop sequences.

在启动时，使用 `AnthropicChatModel.builder().options(options).build()` 配置默认选项。

> [!quote]- 英文原文
> On start-up, configure default options with `AnthropicChatModel.builder().options(options).build()`.

在运行时，你可以通过向 `Prompt` 调用添加新的、特定于请求的选项来覆盖默认选项。例如，为特定请求覆盖默认模型和最大 token 数：

> [!quote]- 英文原文
> At run-time, you can override the default options by adding new, request-specific options to the `Prompt` call. For example, to override the default model and maximum token count for a specific request:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the names of 5 famous pirates.",
        AnthropicChatOptions.builder()
            .model("claude-sonnet-4-6")
            .maxTokens(2048)
        .build()
    ));
```

### 聊天选项（Chat Options）

| 选项 | 描述 | 默认值 |
| --- | --- | --- |
| model | 要使用的 Claude 模型名称。模型包括：`claude-opus-5-5`、`claude-sonnet-5-5`、`claude-haiku-5-5`、`claude-sonnet-4-6`、`claude-haiku-4-5` 等。请参阅 [Claude 模型](https://docs.anthropic.com/en/docs/about-claude/models)。 | `claude-haiku-4-5` |
| maxTokens | 响应中生成的最大 token 数。 | 4096 |
| temperature | 已弃用，会记录 `WARN` 日志并被忽略；请移除该选项。 | - |
| topP | 已弃用，会记录 `WARN` 日志并被忽略；请移除该选项。 | - |
| topK | 已弃用，会记录 `WARN` 日志并被忽略；请移除该选项。 | - |
| stopSequences | 使模型停止生成的自定义序列。 | - |
| apiKey | 用于身份验证的 API 密钥。如果未设置，则自动从 `ANTHROPIC_API_KEY` 环境变量检测。 | - |
| baseUrl | Anthropic API 的基础 URL。 | [api.anthropic.com](https://api.anthropic.com) |
| timeout | 按调用覆盖超时。通过 `ChatClient.Builder.defaultOptions()` 或按请求的 `ChatClient.prompt().options(…)` 设置时，它只约束该次调用，并覆盖 `spring.ai.anthropic.timeout` 的构造期默认值。 | 60 秒 |
| maxRetries | 失败请求的最大重试次数。 | 2 |
| proxy | HTTP 客户端的代理设置。 | - |
| customHeaders | 在所有请求上包含的自定义 HTTP 标头（客户端级别）。 | - |
| httpHeaders | 按请求的 HTTP 标头。它们通过 `MessageCreateParams.putAdditionalHeader()` 添加到单个 API 调用。适用于请求级追踪、beta API 标头或路由。 | - |
| cacheOptions | 用于配置提示词缓存行为的选项。包括缓存策略、多块缓存、TTL 以及内容长度要求。 | - |
| thinking | 思考配置。可使用便捷构建器 `thinkingEnabled(budgetTokens)`、`thinkingEnabled(budgetTokens, display)`、`thinkingAdaptive()`、`thinkingAdaptive(display)` 或 `thinkingDisabled()`，或者传入原始的 `ThinkingConfigParam`。`display` 参数控制思考内容在响应中的呈现方式：`SUMMARIZED`（精简摘要）或 `OMITTED`（已脱敏，仅保留签名）。 | - |
| outputConfig | 用于结构化输出（JSON schema）和工作量控制的输出配置。使用 `outputConfig(OutputConfig)` 获得完全控制，或使用便捷方法 `outputSchema(String)` 和 `effort(OutputConfig.Effort)`。需要 `claude-sonnet-4-6` 或更新版本的模型。 | - |
| inferenceGeo | 控制处理请求的地理区域。支持的值：`us`、`eu`。用于满足数据驻留合规要求。可通过 `spring.ai.anthropic.chat.inference-geo` 配置。 | - |
| serviceTier | 控制请求的容量路由。使用 `AnthropicServiceTier.AUTO` 择机使用优先级容量，或 `STANDARD_ONLY` 始终使用标准容量。请参阅[服务层级](https://docs.claude.com/en/api/service-tiers)。 | - |

> [!quote]- 英文原文
> | Option | Description | Default |
> | --- | --- | --- |
> | model | Name of the Claude model to use. Models include: `claude-opus-5-5`, `claude-sonnet-5-5`, `claude-haiku-5-5`, `claude-sonnet-4-6`, `claude-haiku-4-5`, etc. See [Claude Models](https://docs.anthropic.com/en/docs/about-claude/models). | `claude-haiku-4-5` |
> | maxTokens | The maximum number of tokens to generate in the response. | 4096 |
> | temperature | Deprecated and ignored with a `WARN` log; remove this option. | - |
> | topP | Deprecated and ignored with a `WARN` log; remove this option. | - |
> | topK | Deprecated and ignored with a `WARN` log; remove this option. | - |
> | stopSequences | Custom sequences that will cause the model to stop generating. | - |
> | apiKey | The API key for authentication. Auto-detects from `ANTHROPIC_API_KEY` environment variable if not set. | - |
> | baseUrl | The base URL for the Anthropic API. | [api.anthropic.com](https://api.anthropic.com) |
> | timeout | Per-call timeout override. When set via `ChatClient.Builder.defaultOptions()` or a per-request `ChatClient.prompt().options(…​)`, it bounds only that call and overrides the `spring.ai.anthropic.timeout` construction-time default. | 60 seconds |
> | maxRetries | Maximum number of retry attempts for failed requests. | 2 |
> | proxy | Proxy settings for the HTTP client. | - |
> | customHeaders | Custom HTTP headers to include on all requests (client-level). | - |
> | httpHeaders | Per-request HTTP headers. These are added to individual API calls via `MessageCreateParams.putAdditionalHeader()`. Useful for request-level tracking, beta API headers, or routing. | - |
> | cacheOptions | Options for configuring prompt caching behavior. Includes caching strategy, multi-block caching, TTL, and content length requirements. | - |
> | thinking | Thinking configuration. Use the convenience builders `thinkingEnabled(budgetTokens)`, `thinkingEnabled(budgetTokens, display)`, `thinkingAdaptive()`, `thinkingAdaptive(display)`, or `thinkingDisabled()`, or pass a raw `ThinkingConfigParam`. The `display` parameter controls how thinking content appears in the response: `SUMMARIZED` (condensed summary) or `OMITTED` (redacted, signature only). | - |
> | outputConfig | Output configuration for structured output (JSON schema) and effort control. Use `outputConfig(OutputConfig)` for full control, or the convenience methods `outputSchema(String)` and `effort(OutputConfig.Effort)`. Requires `claude-sonnet-4-6` or newer. | - |
> | inferenceGeo | Controls the geographic region where the request is processed. Supported values: `us`, `eu`. Used for data residency compliance. Configurable via `spring.ai.anthropic.chat.inference-geo`. | - |
> | serviceTier | Controls capacity routing for the request. Use `AnthropicServiceTier.AUTO` to opportunistically use priority capacity, or `STANDARD_ONLY` to always use standard capacity. See [Service Tiers](https://docs.claude.com/en/api/service-tiers). | - |

### 工具调用选项（Tool Calling Options）

| 选项 | 描述 | 默认值 |
| --- | --- | --- |
| toolChoice | 控制模型调用哪个工具（如果有）。可使用 `ToolChoiceAuto`、`ToolChoiceAny`、`ToolChoiceTool` 或 `ToolChoiceNone`。 | AUTO |
| toolCallbacks | 要向模型注册的工具回调列表。 | - |
| disableParallelToolUse | 为 true 时，模型每次响应最多使用一个工具。 | false |

> [!quote]- 英文原文
> | Option | Description | Default |
> | --- | --- | --- |
> | toolChoice | Controls which tool (if any) is called by the model. Use `ToolChoiceAuto`, `ToolChoiceAny`, `ToolChoiceTool`, or `ToolChoiceNone`. | AUTO |
> | toolCallbacks | List of tool callbacks to register with the model. | - |
> | disableParallelToolUse | When true, the model will use at most one tool per response. | false |

> [!tip] 提示
> 除了特定于模型的 [AnthropicChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-anthropic/src/main/java/org/springframework/ai/anthropic/AnthropicChatOptions.java) 之外，你还可以使用可移植的 [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) 实例，它通过 [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java) 创建。

> [!quote]- 英文原文
> In addition to the model-specific [AnthropicChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-anthropic/src/main/java/org/springframework/ai/anthropic/AnthropicChatOptions.java), you can use a portable [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) instance, created with [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java).

## 速率限制元数据（Rate Limit Metadata）

Anthropic API 会在每个响应中包含[速率限制标头](https://docs.anthropic.com/en/api/rate-limits#response-headers)，报告你当前的请求和 token 预算以及每个窗口的重置时间。Spring AI 通过标准的 `ChatResponseMetadata#getRateLimit()` 访问器公开这些数据，它返回一个由响应标头填充的 `AnthropicRateLimit`。

> [!quote]- 英文原文
> The Anthropic API includes [rate limit headers](https://docs.anthropic.com/en/api/rate-limits#response-headers) on every response that report your current request and token budgets along with when each window resets. Spring AI exposes this data through the standard `ChatResponseMetadata#getRateLimit()` accessor, which returns an `AnthropicRateLimit` populated from the response headers.

可移植的 `RateLimit` 接口公开请求和 token 两个系列：

> [!quote]- 英文原文
> The portable `RateLimit` interface exposes the request and token families:

```java
ChatResponse response = chatModel.call(prompt);

RateLimit rateLimit = response.getMetadata().getRateLimit();
rateLimit.getRequestsLimit();      // overall request ceiling
rateLimit.getRequestsRemaining();  // requests left in the current window
rateLimit.getRequestsReset();      // time until the request window resets

rateLimit.getTokensLimit();        // overall token ceiling
rateLimit.getTokensRemaining();    // tokens left in the current window
rateLimit.getTokensReset();        // time until the token window resets
```

Anthropic 还分别报告输入 token 和输出 token 的独立桶。这些由 `AnthropicRateLimit` 具体类型公开：

> [!quote]- 英文原文
> Anthropic also reports separate buckets for input tokens and output tokens. These are exposed by the `AnthropicRateLimit` concrete type:

```java
if (response.getMetadata().getRateLimit() instanceof AnthropicRateLimit anthropic) {
    anthropic.getInputTokensLimit();
    anthropic.getInputTokensRemaining();
    anthropic.getInputTokensReset();

    anthropic.getOutputTokensLimit();
    anthropic.getOutputTokensRemaining();
    anthropic.getOutputTokensReset();
}
```

如果 Anthropic 在某个响应中没有返回任何速率限制标头，`getRateLimit()` 会改为返回一个 `EmptyRateLimit` 实例，这与其他 Spring AI 提供方使用的约定一致。

> [!quote]- 英文原文
> If Anthropic does not return any rate-limit headers on a given response, `getRateLimit()` returns an `EmptyRateLimit` instance instead, matching the convention used by other Spring AI providers.

速率限制元数据会在同步的 `call(Prompt)` 和流式的 `stream(Prompt)` 两条路径上填充。对于流式响应，标头在流开始时读取一次，并附加到携带最终用量的响应数据块上，因此在流式路径上 `getRateLimit()` 会解析为一个已填充的 `AnthropicRateLimit`。

> [!quote]- 英文原文
> Rate-limit metadata is populated on both the synchronous `call(Prompt)` and the streaming `stream(Prompt)` paths. For streaming responses the headers are read once at stream start and attached to the response chunk that carries the final usage, so `getRateLimit()` resolves to a populated `AnthropicRateLimit` there.

> [!note] 说明
> 为了读取响应标头，流式路径会在 `Schedulers.boundedElastic()` 工作线程上消费 Anthropic SDK 的阻塞式流，因此一次流式调用会在整个流期间占用一个工作线程。

> [!quote]- 英文原文
> To read the response headers, the streaming path consumes the Anthropic SDK’s blocking stream on a `Schedulers.boundedElastic()` worker, so a streaming call holds a worker thread for the duration of the stream.

## 工具调用（Tool Calling）

`AnthropicChatModel` 支持工具调用。Claude 可以请求执行工具，但它本身并不运行工具——执行由 Spring AI 处理。

> [!quote]- 英文原文
> `AnthropicChatModel` supports tool calling. Claude can request tool execution but does not run tools itself — Spring AI handles execution.

对大多数应用来说，请将 `ChatClient` 与自动注册的 `ToolCallingAdvisor` 一起使用——参见[[Tool Calling|工具调用]]。如果你需要自行驱动循环的底层控制（例如将工具调用与[[Prompt Caching|提示词缓存]]结合使用），请参阅 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor` — see [[Tool Calling]]. For low-level control where you drive the loop yourself (for example, when combining tool calling with [[Prompt Caching|prompt caching]]), see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

### 工具选择选项（Tool Choice Options）

使用 `toolChoice` 选项控制 Claude 选择哪个工具：

> [!quote]- 英文原文
> Control which tool Claude selects with the `toolChoice` option:

```java
import com.anthropic.models.messages.ToolChoiceAny;
import com.anthropic.models.messages.ToolChoiceTool;
import com.anthropic.models.messages.ToolChoiceNone;

// Force Claude to use any available tool
var options = AnthropicChatOptions.builder()
    .toolChoice(ToolChoiceAny.builder().build())
    .toolCallbacks(...)
    .build();

// Force Claude to use a specific tool
var options = AnthropicChatOptions.builder()
    .toolChoice(ToolChoiceTool.builder().name("getCurrentWeather").build())
    .toolCallbacks(...)
    .build();

// Prevent tool use entirely
var options = AnthropicChatOptions.builder()
    .toolChoice(ToolChoiceNone.builder().build())
    .toolCallbacks(...)
    .build();
```

> [!tip] 提示
> Anthropic Java SDK 为常见的工具选择提供了便捷的静态工厂方法，可以让你的代码更简洁：
>
> - `ToolChoice.auto()` 可用于替代 `ToolChoice.ofAuto(…)`。
>
> - `ToolChoice.any()` 可用于替代 `ToolChoice.ofAny(…)`。
>
> - `ToolChoice.none()` 可用于替代 `ToolChoice.ofNone(…)`。

> [!quote]- 英文原文
> The Anthropic Java SDK provides convenient static factory methods for common tool choices, which can make your code more concise:
>
> - `ToolChoice.auto()` can be used instead of `ToolChoice.ofAuto(…​)`.
>
> - `ToolChoice.any()` can be used instead of `ToolChoice.ofAny(…​)`.
>
> - `ToolChoice.none()` can be used instead of `ToolChoice.ofNone(…​)`.

## 流式输出（Streaming）

Anthropic SDK 模块同时支持同步和流式响应。流式输出允许 Claude 在生成响应的同时逐步返回。

> [!quote]- 英文原文
> The Anthropic SDK module supports both synchronous and streaming responses. Streaming allows Claude to return responses incrementally as they’re generated.

```java
Flux<ChatResponse> stream = chatModel.stream(new Prompt("Tell me a story"));

stream.subscribe(response -> {
    String content = response.getResult().getOutput().getText();
    if (content != null) {
        System.out.print(content);
    }
});
```

## 扩展思考（Extended Thinking）

Anthropic Claude 模型支持“思考”（thinking）功能，让模型在给出最终答案之前展示其推理过程。这对于需要逐步推理的复杂问题特别有用，例如数学、逻辑和分析任务。

> [!quote]- 英文原文
> Anthropic Claude models support a "thinking" feature that allows the model to show its reasoning process before providing a final answer. This is especially useful for complex questions that require step-by-step reasoning, such as math, logic, and analysis tasks.

> [!note] 说明
> **支持的模型**
>
> 当前所有 Claude 模型都支持思考，但各模型接受的配置取决于模型本身：
>
> - **Claude Sonnet 4.6 和 Claude Opus 4.6**：自适应思考（`thinkingAdaptive()`）。思考预算（`thinkingEnabled(budget)`）仍然可用，但已弃用。
>
> - **Claude Opus 4.7 及更高版本，以及 Claude 5 模型**：仅支持自适应思考。设置思考预算会被拒绝并返回 400 错误。
>
> - **Claude Haiku 4.5**（默认模型）：仅支持思考预算。自适应思考会被拒绝并返回 400 错误。
>
> 在 Claude 5 模型上，思考默认开启，其中一些模型会拒绝 `thinkingDisabled()`。每个模型的配置请参阅 Anthropic 文档中的[思考](https://platform.claude.com/docs/en/build-with-claude/thinking)一节。

> [!quote]- 英文原文
> **Supported Models**
>
> All current Claude models support thinking, but the configuration that a model accepts depends on the model:
>
> - **Claude Sonnet 4.6 and Claude Opus 4.6**: adaptive thinking (`thinkingAdaptive()`). A thinking budget (`thinkingEnabled(budget)`) still works, but is deprecated.
>
> - **Claude Opus 4.7 and later, and the Claude 5 models**: adaptive thinking only. A thinking budget is rejected with a 400 error.
>
> - **Claude Haiku 4.5**, the default model: a thinking budget only. Adaptive thinking is rejected with a 400 error.
>
> On the Claude 5 models, thinking is on by default, and some of them reject `thinkingDisabled()`. See [Thinking](https://platform.claude.com/docs/en/build-with-claude/thinking) in the Anthropic documentation for the configuration of each model.

### 思考配置（Thinking Configuration）

要启用思考，请根据模型使用自适应思考或设置思考预算。思考预算的 `budgetTokens` 必须 >= 1024 且小于 `maxTokens`。

> [!quote]- 英文原文
> To enable thinking, use adaptive thinking or set a thinking budget, depending on the model. The `budgetTokens` of a thinking budget must be >= 1024 and less than `maxTokens`.

### 便捷构建器方法（Convenience Builder Methods）

`AnthropicChatOptions.Builder` 提供了用于思考配置的便捷方法：

> [!quote]- 英文原文
> `AnthropicChatOptions.Builder` provides convenience methods for thinking configuration:

```java
// Enable thinking with a specific token budget
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(16000)
    .thinkingEnabled(10000L)    // budget must be >= 1024 and < maxTokens
    .build();

// Let Claude adaptively decide whether to think
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .thinkingAdaptive()
    .build();

// Explicitly disable thinking
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .thinkingDisabled()
    .build();
```

你也可以直接使用 SDK 原始的 `ThinkingConfigParam`：

> [!quote]- 英文原文
> You can also use the raw SDK `ThinkingConfigParam` directly:

```java
import com.anthropic.models.messages.ThinkingConfigParam;
import com.anthropic.models.messages.ThinkingConfigEnabled;

var options = AnthropicChatOptions.builder()
    .thinking(ThinkingConfigParam.ofEnabled(
        ThinkingConfigEnabled.builder().budgetTokens(10000L).build()))
    .build();
```

### 思考显示设置（Thinking Display Setting）

默认值取决于模型：Claude Sonnet 4.6、Claude Opus 4.6 及更早的模型返回摘要化的思考内容，之后的模型则省略它。你可以用 `display` 参数控制这一点，以降低 token 开销：

> [!quote]- 英文原文
> The default depends on the model: Claude Sonnet 4.6, Claude Opus 4.6 and earlier models return summarized thinking, and later models omit it. You can control this with the `display` parameter to reduce token costs:

- **`SUMMARIZED`** —— Claude 仍会完整地思考，但返回精简的摘要，而非原始的思维链。可减少输出 token，同时仍提供对推理的洞见。

- **`OMITTED`** —— 会执行思考，但它会被从响应中完全脱敏。只返回一个加密签名（多轮连续性需要它）。输出 token 开销最低。

> [!quote]- 英文原文
> - **`SUMMARIZED`** — Claude still thinks fully, but returns a condensed summary instead of the raw chain-of-thought. Reduces output tokens while still providing insight into the reasoning.
>
> - **`OMITTED`** — Thinking is performed but completely redacted from the response. Only a cryptographic signature is returned (needed for multi-turn continuity). Lowest output token cost.

```java
import com.anthropic.models.messages.ThinkingConfigEnabled;
import com.anthropic.models.messages.ThinkingConfigAdaptive;

// Enabled thinking with summarized display
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(16000)
    .thinkingEnabled(10000L, ThinkingConfigEnabled.Display.SUMMARIZED)
    .build();

// Enabled thinking with omitted display
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(16000)
    .thinkingEnabled(10000L, ThinkingConfigEnabled.Display.OMITTED)
    .build();

// Adaptive thinking with summarized display
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(16000)
    .thinkingAdaptive(ThinkingConfigAdaptive.Display.SUMMARIZED)
    .build();
```

> [!note] 说明
> 显示设置不会影响最终答案的质量——无论怎样设置，Claude 的思考量都相同。它只控制响应中返回哪些思考内容。

> [!quote]- 英文原文
> The display setting does not affect the quality of the final answer — Claude performs the same amount of thinking regardless. It only controls what thinking content is returned in the response.

### 非流式示例（Non-streaming Example）

```java
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(16000)
    .thinkingEnabled(10000L)
    .build();

ChatResponse response = chatModel.call(
    new Prompt("Are there an infinite number of prime numbers such that n mod 4 == 3?", options));

// The response is a single generation whose message holds the content blocks in
// order: ReasoningPart (thinking or redacted thinking), TextPart, ToolCallPart, ...
AssistantMessage message = response.getResult().getOutput();
for (MessagePart part : message.getParts()) {
    if (part instanceof ReasoningPart reasoning) {
        if (AnthropicChatModel.PAYLOAD_REDACTED_THINKING.equals(reasoning.payload().kind())) {
            // Safety-redacted reasoning: no text, only the opaque payload to replay
            System.out.println("Redacted thinking");
        }
        else {
            // Claude's reasoning; the signature is in reasoning.payload().data()
            System.out.println("Thinking: " + reasoning.text());
        }
    }
    else if (part instanceof TextPart text) {
        System.out.println("Answer: " + text.text());
    }
}
// Convenience views
System.out.println(message.getReasoning());  // the ReasoningParts
System.out.println(message.getText());       // the TextParts joined
```

### 流式示例（Streaming Example）

流式模式完全支持思考。每个流式数据块都携带一个标记了所属内容块索引的部分（参见 `StreamingParts`）：思考增量以部分 `ReasoningPart` 的形式到达，签名以只携带 payload 的部分 `ReasoningPart` 到达，文本增量则以部分 `TextPart` 到达。被脱敏的思考块，以及任何 Spring AI 尚未建模的块（例如服务器工具使用或其结果），会在该块完成后作为一个完整部分到达。工具使用在其块开始时被宣告，随后是它的每个输入增量，作为并非工具调用的部分 `ToolCallPart`（参见[[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|流式工具调用参数]]）。完整的工具调用会像以前一样在响应的最后一个数据块中到达。`MessageAggregator`（供 `ChatClient` 和 advisor 使用）会根据这些数据块重建有序的各个部分。

> [!quote]- 英文原文
> Thinking is fully supported in streaming mode. Every streamed chunk carries one part stamped with the content block index it belongs to (see `StreamingParts`): thinking deltas arrive as partial `ReasoningPart`s, the signature as a partial `ReasoningPart` carrying only the payload, and text deltas as partial `TextPart`s. A redacted thinking block, and any block Spring AI does not model yet (such as a server tool use or its result), arrives as one complete part once the block is done. A tool use is announced when its block starts and each of its input deltas follows, as partial `ToolCallPart`s that are not tool calls (see [[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|Streaming Tool Call Arguments]]). The complete tool calls arrive in the final chunk of the response, exactly as before. `MessageAggregator` (used by `ChatClient` and the advisors) rebuilds the ordered parts from these chunks.

```java
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(16000)
    .thinkingEnabled(10000L)
    .build();

Flux<ChatResponse> stream = chatModel.stream(
    new Prompt("Are there an infinite number of prime numbers such that n mod 4 == 3?", options));

stream.subscribe(response -> {
    AssistantMessage message = response.getResult().getOutput();
    for (MessagePart part : message.getParts()) {
        if (part instanceof ReasoningPart reasoning && reasoning.text() != null) {
            // Thinking delta; getText() is empty on these chunks
            System.out.print(reasoning.text());
        }
        else if (part instanceof TextPart text) {
            // Answer delta
            System.out.print(text.text());
        }
    }
});
```

流结束时聚合得到的消息与上面的非流式响应形状相同：`getParts()` 按内容块顺序保存完整的 `ReasoningPart`（文本加签名）、各个 `TextPart` 以及任何 `ToolCallPart`。

> [!quote]- 英文原文
> The aggregated message at the end of the stream is the same shape as the non-streaming response above: `getParts()` holds the complete `ReasoningPart` (text plus signature), the `TextPart`s and any `ToolCallPart`s in block order.

> [!note] 说明
> 在之前的某个版本中，流式数据块还会携带元数据键 `thinking`（`AnthropicChatModel.THINKING_METADATA_KEY`，在思考增量上为 `true`）、`thinkingText`（`AnthropicChatModel.THINKING_TEXT_METADATA_KEY`，即思考增量）、`signature` 和 `data`。它们已被弃用；请改为读取各个部分。

> [!quote]- 英文原文
> For one release the streamed chunks also carry the metadata keys `thinking` (`AnthropicChatModel.THINKING_METADATA_KEY`, `true` on thinking deltas), `thinkingText` (`AnthropicChatModel.THINKING_TEXT_METADATA_KEY`, the thinking delta), `signature` and `data` from earlier versions. They are deprecated; read the parts instead.

### 响应结构（Response Structure）

启用思考时，响应消息包含以下部分：

> [!quote]- 英文原文
> When thinking is enabled, the response message holds these parts:

| 部分 | Payload | 描述 |
| --- | --- | --- |
| **`ReasoningPart`** | `OpaquePayload("anthropic", "signature", …​)` | `text()` 中为 Claude 的推理内容。payload 是必须原样重放的加密签名。 |
| **`ReasoningPart`（已脱敏）** | `OpaquePayload("anthropic", "redacted_thinking", …​)` | 出于安全考虑被脱敏的推理，通过 `AnthropicChatModel.PAYLOAD_REDACTED_THINKING` payload 类型识别。`text()` 为 `null`。 |
| **`TextPart`** | *（无）* | 答案文本，也可通过 `getText()` 以拼接形式获取。 |
| **`ToolCallPart`** | *（无）* | 一次工具调用，也可通过 `getToolCalls()` 获取。 |
| **`UnknownPart`** | *（无）* | Spring AI 尚未建模的块（服务器工具使用、网页搜索和代码执行结果、容器上传），以原始 JSON 保留。它会按原样重放给 Anthropic，例如用于继续因 `pause_turn` 而暂停的轮次，或保留对网页搜索结果的引用。来自其他提供方的部分不会被重放。 |

> [!quote]- 英文原文
> | Part | Payload | Description |
> | --- | --- | --- |
> | **`ReasoningPart`** | `OpaquePayload("anthropic", "signature", …​)` | Claude’s reasoning in `text()`. The payload is the cryptographic signature that must be replayed unchanged. |
> | **`ReasoningPart` (redacted)** | `OpaquePayload("anthropic", "redacted_thinking", …​)` | Safety-redacted reasoning, identified by the `AnthropicChatModel.PAYLOAD_REDACTED_THINKING` payload kind. `text()` is `null`. |
> | **`TextPart`** | *(none)* | The answer text, also available joined through `getText()`. |
> | **`ToolCallPart`** | *(none)* | A tool call, also available through `getToolCalls()`. |
> | **`UnknownPart`** | *(none)* | A block Spring AI does not model yet (server tool use, web search and code execution results, container upload), kept as raw JSON. It is replayed to Anthropic as is, for example to continue a turn paused with `pause_turn`, or to keep citing web search results. A part from another provider is not replayed. |

### 带工具调用的思考（Thinking with Tool Calls）

启用思考且 Claude 决定调用工具时，该响应中的思考块会自动保留，并在后续请求中与工具结果一起重放。重放时省略思考块不会导致请求失败，但 Anthropic 随后会在没有扩展思考的情况下静默回答；发生这种情况时，Spring AI 会记录一条警告。

> [!quote]- 英文原文
> When thinking is enabled and Claude decides to call a tool, the thinking blocks from that response are automatically preserved and replayed in the follow-up request alongside the tool results. Omitting the thinking blocks from the replay does not fail the request, but Anthropic then silently answers it without extended thinking; Spring AI logs a warning when this happens.

无需特殊配置。无论你使用自动管理的工具循环（配合 `ToolCallingAdvisor` 的 `ChatClient`），还是通过 `ToolCallingManager` 手动驱动循环，Spring AI 都会透明地处理重放。

> [!quote]- 英文原文
> No special configuration is needed. Spring AI handles the replay transparently whether you use the auto-managed tool loop (`ChatClient` with `ToolCallingAdvisor`) or drive the loop manually via `ToolCallingManager`.

## 多模态支持（Multi-Modal Support）

Anthropic SDK 模块支持多模态输入，允许你在提示词中将图像和 PDF 文档与文本一起发送。

> [!quote]- 英文原文
> The Anthropic SDK module supports multi-modal inputs, allowing you to send images and PDF documents alongside text in your prompts.

### 图像输入（Image Input）

使用 `Media` 类将图像发送给 Claude 进行分析：

> [!quote]- 英文原文
> Send images to Claude for analysis using the `Media` class:

**MediaPart**

```java
var imageResource = new ClassPathResource("/test-image.png");

var userMessage = UserMessage.builder()
    .part(TextPart.of("What do you see in this image?"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, imageResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

**media(…​)**

```java
var imageResource = new ClassPathResource("/test-image.png");

var userMessage = UserMessage.builder()
    .text("What do you see in this image?")
    .media(List.of(new Media(MimeTypeUtils.IMAGE_PNG, imageResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

支持的图像格式：PNG、JPEG、GIF、WebP。图像可以通过以下形式提供：

> [!quote]- 英文原文
> Supported image formats: PNG, JPEG, GIF, WebP. Images can be provided as:

- 字节数组（自动进行 base64 编码）

- HTTPS URL（直接传给 API）

> [!quote]- 英文原文
> - Byte arrays (automatically base64-encoded)
>
> - HTTPS URLs (passed directly to the API)

### PDF 文档输入（PDF Document Input）

发送 PDF 文档供 Claude 分析：

> [!quote]- 英文原文
> Send PDF documents for Claude to analyze:

**MediaPart**

```java
var pdfResource = new ClassPathResource("/document.pdf");

var userMessage = UserMessage.builder()
    .part(TextPart.of("Please summarize this document."))
    .part(MediaPart.of(new Media(new MimeType("application", "pdf"), pdfResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

**media(…​)**

```java
var pdfResource = new ClassPathResource("/document.pdf");

var userMessage = UserMessage.builder()
    .text("Please summarize this document.")
    .media(List.of(new Media(new MimeType("application", "pdf"), pdfResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

### 多个媒体项（Multiple Media Items）

你可以在一条消息中包含多个图像或文档：

> [!quote]- 英文原文
> You can include multiple images or documents in a single message:

**MediaPart**

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("Compare these two images."))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, image1Resource)))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, image2Resource)))
    .build();
```

**media(…​)**

```java
var userMessage = UserMessage.builder()
    .text("Compare these two images.")
    .media(List.of(
        new Media(MimeTypeUtils.IMAGE_PNG, image1Resource),
        new Media(MimeTypeUtils.IMAGE_PNG, image2Resource)))
    .build();
```

文本会先发送，随后是媒体，每个各占一个内容块。

> [!quote]- 英文原文
> The text is sent first, followed by the media, one content block each.

### 交错排列文本与媒体（Interleaving Text and Media）

要控制每张图像相对于文本的位置，可以按部分构建消息。每个 `MessagePart` 按添加顺序成为一个内容块：

> [!quote]- 英文原文
> To control where each image sits relative to the text, build the message from parts. Each `MessagePart` becomes one content block, in the order the parts were added:

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("The first chart:"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, image1Resource)))
    .part(TextPart.of("The second chart:"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, image2Resource)))
    .part(TextPart.of("Which one shows the larger growth?"))
    .build();
```

当提示词缓存应用于用户消息时，缓存断点会落在最后一个文本块上。

> [!quote]- 英文原文
> When prompt caching applies to the user message, the cache breakpoint goes on the last text block.

## 结构化输出（Structured Output）

结构化输出会约束 Claude 生成符合 JSON schema 的响应。Anthropic SDK 模块还支持 Anthropic 的工作量控制，用于在响应质量与速度之间进行调节。

> [!quote]- 英文原文
> Structured output constrains Claude to produce responses conforming to a JSON schema. The Anthropic SDK module also supports Anthropic’s effort control for tuning response quality vs speed.

> [!note] 说明
> **模型要求**
>
> 每个 Claude 模型都支持结构化输出。工作量控制需要支持该功能的模型，例如 `claude-sonnet-4-6`；默认模型 `claude-haiku-4-5` 则不支持。支持的模型列表请参阅 Anthropic 文档中的[工作量](https://platform.claude.com/docs/en/build-with-claude/effort)（Effort）一节。
>
> **Schema 要求**
>
> 使用 JSON schema 输出时，Anthropic 要求 schema 中所有对象类型都设置 `"additionalProperties": false`。

> [!quote]- 英文原文
> **Model Requirement**
>
> Structured output is available on every Claude model. Effort control needs a model that supports it, such as `claude-sonnet-4-6`; the default model, `claude-haiku-4-5`, does not. See [Effort](https://platform.claude.com/docs/en/build-with-claude/effort) in the Anthropic documentation for the supported models.
>
> **Schema Requirements**
>
> When using JSON schema output, Anthropic requires `"additionalProperties": false` for all object types in the schema.

### JSON Schema 输出（JSON Schema Output）

使用 `outputSchema` 便捷方法将 Claude 的响应约束到特定的 JSON schema：

> [!quote]- 英文原文
> Constrain Claude’s responses to a specific JSON schema using the `outputSchema` convenience method:

```java
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .outputSchema("""
        {
            "type": "object",
            "properties": {
                "name": {"type": "string"},
                "capital": {"type": "string"},
                "population": {"type": "integer"}
            },
            "required": ["name", "capital"],
            "additionalProperties": false
        }
        """)
    .build();

ChatResponse response = chatModel.call(new Prompt("Tell me about France.", options));
// Response text will be valid JSON conforming to the schema
```

### 工作量控制（Effort Control）

控制 Claude 在响应上投入的计算量。较低的工作量意味着更快、更便宜的响应；较高的工作量意味着更周全的推理。

> [!quote]- 英文原文
> Control how much compute Claude spends on its response. Lower effort means faster, cheaper responses; higher effort means more thorough reasoning.

| 工作量级别 | 描述 |
| --- | --- |
| `LOW` | 快速而简洁的响应，推理量最少 |
| `MEDIUM` | 在速度与周全性之间取得平衡 |
| `HIGH` | 更周全的推理和更详细的响应 |
| `MAX` | 最大计算量，提供尽可能最周全的响应 |

> [!quote]- 英文原文
> | Effort Level | Description |
> | --- | --- |
> | `LOW` | Fast and concise responses with minimal reasoning |
> | `MEDIUM` | Balanced trade-off between speed and thoroughness |
> | `HIGH` | More thorough reasoning and detailed responses |
> | `MAX` | Maximum compute for the most thorough possible responses |

```java
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .effort(OutputConfig.Effort.LOW)
    .build();

ChatResponse response = chatModel.call(new Prompt("What is the capital of France?", options));
```

### 组合 Schema 与工作量（Combined Schema and Effort）

你可以将 JSON schema 输出与工作量控制组合使用：

> [!quote]- 英文原文
> You can combine JSON schema output with effort control:

```java
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .outputSchema("""
        {
            "type": "object",
            "properties": {
                "answer": {"type": "integer"},
                "explanation": {"type": "string"}
            },
            "required": ["answer", "explanation"],
            "additionalProperties": false
        }
        """)
    .effort(OutputConfig.Effort.HIGH)
    .build();

ChatResponse response = chatModel.call(
    new Prompt("What is 15 * 23? Show your reasoning.", options));
```

### 直接使用 OutputConfig（Direct OutputConfig）

要获得完全的控制，请直接使用 SDK 的 `OutputConfig`：

> [!quote]- 英文原文
> For full control, use the SDK’s `OutputConfig` directly:

```java
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.JsonOutputFormat;
import com.anthropic.core.JsonValue;

var outputConfig = OutputConfig.builder()
    .effort(OutputConfig.Effort.HIGH)
    .format(JsonOutputFormat.builder()
        .schema(JsonOutputFormat.Schema.builder()
            .putAdditionalProperty("type", JsonValue.from("object"))
            .putAdditionalProperty("properties", JsonValue.from(Map.of(
                "name", Map.of("type", "string"))))
            .putAdditionalProperty("additionalProperties", JsonValue.from(false))
            .build())
        .build())
    .build();

var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .outputConfig(outputConfig)
    .build();

ChatResponse response = chatModel.call(new Prompt("Tell me about France.", options));
```

### StructuredOutputChatOptions 接口（StructuredOutputChatOptions Interface）

`AnthropicChatOptions` 实现了 `StructuredOutputChatOptions` 接口，该接口提供可移植的 `getOutputSchema()` 方法。这使得结构化输出可以与 Spring AI 的通用结构化输出基础设施配合工作。

> [!quote]- 英文原文
> `AnthropicChatOptions` implements the `StructuredOutputChatOptions` interface, which provides portable `getOutputSchema()` method. This allows structured output to work with Spring AI’s generic structured output infrastructure.

## 服务层级（Service Tier）

Anthropic 提供不同的[服务层级](https://docs.claude.com/en/api/service-tiers)，用于控制 API 请求的容量路由。你可以使用 `AnthropicServiceTier.AUTO` 在优先级容量可用时择机使用（延迟更低），或使用 `STANDARD_ONLY` 始终使用标准容量。

> [!quote]- 英文原文
> Anthropic offers different [service tiers](https://docs.claude.com/en/api/service-tiers) that control capacity routing for API requests. You can use `AnthropicServiceTier.AUTO` to opportunistically use priority capacity (lower latency) when available, or `STANDARD_ONLY` to always use standard capacity.

通过 Spring Boot 属性：

> [!quote]- 英文原文
> Via Spring Boot properties:

```properties
spring.ai.anthropic.chat.service-tier=auto
```

或者在每次请求时以编程方式设置：

> [!quote]- 英文原文
> Or programmatically per-request:

```java
var options = AnthropicChatOptions.builder()
    .serviceTier(AnthropicServiceTier.AUTO)
    .build();

ChatResponse response = chatModel.call(new Prompt("Hello", options));
```

## 按请求的 HTTP 标头（Per-Request HTTP Headers）

Anthropic SDK 模块支持按请求设置的 HTTP 标头，它们会被注入到单个 API 调用中。这与 `customHeaders` 不同（后者在客户端级别设置，适用于所有请求）。

> [!quote]- 英文原文
> The Anthropic SDK module supports per-request HTTP headers, which are injected into individual API calls. This is distinct from `customHeaders` (which are set at the client level for all requests).

按请求设置的标头适用于：

> [!quote]- 英文原文
> Per-request headers are useful for:

- **请求追踪**：为每次请求添加关联 ID 或追踪标头

- **Beta API 访问**：为特定请求包含 beta 功能标头

- **路由**：为负载均衡添加路由或优先级标头

> [!quote]- 英文原文
> - **Request tracking**: Adding correlation IDs or trace headers per request
>
> - **Beta API access**: Including beta feature headers for specific requests
>
> - **Routing**: Adding routing or priority headers for load balancing

```java
var options = AnthropicChatOptions.builder()
    .httpHeaders(Map.of(
        "X-Request-Id", "req-12345",
        "X-Custom-Tracking", "my-tracking-value"))
    .build();

ChatResponse response = chatModel.call(new Prompt("Hello", options));
```

> [!note] 说明
> `httpHeaders` 是按请求设置的，通过 `MessageCreateParams.putAdditionalHeader()` 设置。它们不会影响其他请求。对于应适用于所有请求的标头，请改用 `customHeaders`。

> [!quote]- 英文原文
> `httpHeaders` are per-request and set via `MessageCreateParams.putAdditionalHeader()`. They do not affect other requests. For headers that should apply to all requests, use `customHeaders` instead.

## 示例控制器（Sample Controller）

下面是一个简单的 `@RestController` 类示例，它使用聊天模型生成文本：

> [!quote]- 英文原文
> Here is an example of a simple `@RestController` class that uses the chat model for text generations:

```java
@RestController
public class ChatController {

    private final AnthropicChatModel chatModel;

    public ChatController() {
        var options = AnthropicChatOptions.builder()
            .model("claude-sonnet-4-6")
            .maxTokens(1024)
            .apiKey(System.getenv("ANTHROPIC_API_KEY"))
            .build();
        this.chatModel = AnthropicChatModel.builder()
            .options(options)
            .build();
    }

    @GetMapping("/ai/generate")
    public Map<String, String> generate(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }
}
```

## 访问原始响应（Accessing the Raw Response）

完整的 Anthropic SDK `Message` 对象可通过响应元数据中的 `"anthropic-response"` 键获取。这样可以访问 Spring AI 抽象未显式映射的任何字段：

> [!quote]- 英文原文
> The full Anthropic SDK `Message` object is available in the response metadata under the `"anthropic-response"` key. This provides access to any fields not explicitly mapped by Spring AI’s abstraction:

```java
ChatResponse response = chatModel.call(new Prompt("Hello"));

com.anthropic.models.messages.Message rawMessage =
    (com.anthropic.models.messages.Message) response.getMetadata().get("anthropic-response");

// Access native SDK fields
rawMessage.stopReason();    // Optional<StopReason>
rawMessage.content();       // List<ContentBlock>
rawMessage.usage();         // Usage with cache token details
```

> [!note] 说明
> 原始响应仅适用于同步调用。流式响应不包含它。

> [!quote]- 英文原文
> The raw response is available for synchronous calls only. Streaming responses do not include it.

## 可观测性（Observability）

Spring AI 会为每次 Anthropic 调用在两个层面发出 Micrometer 观测：

> [!quote]- 英文原文
> Spring AI emits Micrometer observations at two layers for every Anthropic call:

- **聊天模型层。** 一个 `gen_ai.client.operation` 观测包裹每次对 `AnthropicChatModel.call(…)` 或 `.stream(…)` 的调用，携带请求参数、响应元数据和 token 用量。完整的标签和指标集合请参阅[[Observability|可观测性参考]]。

- **HTTP 层。** 一个 `okhttp.requests` 观测包裹对 Anthropic API 的每次 HTTP 尝试，携带 HTTP 方法、URI、状态码和异常标签。每个请求还会在传输中向下游服务（AI 网关、OpenAI 兼容推理服务器、代理）传播 `traceparent`。

> [!quote]- 英文原文
> - **Chat-model layer.** A `gen_ai.client.operation` observation wraps every call to `AnthropicChatModel.call(…​)` or `.stream(…​)`, carrying request parameters, response metadata, and token usage. See the [[Observability|observability reference]] for the full set of tags and metrics.
>
> - **HTTP layer.** An `okhttp.requests` observation wraps every HTTP attempt to the Anthropic API, carrying HTTP method, URI, status code, and exception tags. Each request also propagates `traceparent` on the wire to any downstream services (AI gateways, OpenAI-compatible inference servers, proxies).

对于 `call(…)` 和 `stream(…)` 两者，`okhttp.requests` 观测都嵌套在 `gen_ai.client.operation` 观测之下，因此发送给 Anthropic 的 `traceparent` 会携带调用方的追踪信息。唯一的例外是通过 `AnthropicChatModel.builder().anthropicClientAsync(…)` 设置自己的异步客户端进行流式调用：Spring AI 会继续使用该客户端，但其 HTTP 观测不会嵌套在聊天模型观测之下。

> [!quote]- 英文原文
> For both `call(…​)` and `stream(…​)`, the `okhttp.requests` observation is nested under the `gen_ai.client.operation` observation, so the `traceparent` sent to Anthropic carries the caller’s trace. The one exception is streaming with your own async client set through `AnthropicChatModel.builder().anthropicClientAsync(…​)`: Spring AI keeps using that client, but its HTTP observations are not nested under the chat-model observation.

Anthropic Java SDK 还可以发出自己的 OpenTelemetry span。Spring AI 会在它构建的客户端中关闭这些 span，因为上面的观测已经覆盖了每个请求。你自行构建并传给 `AnthropicChatModel.builder()` 的客户端会保留你为其设置的任何 SDK 追踪配置。

> [!quote]- 英文原文
> The Anthropic Java SDK can also emit its own OpenTelemetry spans. Spring AI turns them off in the clients it builds, because the observations above already cover every request. A client that you build yourself and pass to `AnthropicChatModel.builder()` keeps whatever SDK tracing settings you gave it.

在带有 `spring-boot-starter-actuator` 和追踪桥接（`micrometer-tracing-bridge-otel` 或 `micrometer-tracing-bridge-brave`）的 Spring Boot 应用中，这两个层面都会自动装配——无需手动启用。对于非 Boot 应用，请将 `ObservationRegistry` 传给 `AnthropicChatModel.builder()`：

> [!quote]- 英文原文
> In a Spring Boot application with `spring-boot-starter-actuator` and a tracing bridge (`micrometer-tracing-bridge-otel` or `micrometer-tracing-bridge-brave`), both layers are wired automatically — no opt-in required. For non-Boot applications, pass an `ObservationRegistry` to `AnthropicChatModel.builder()`:

```java
AnthropicChatModel chatModel = AnthropicChatModel.builder()
    .options(...)
    .observationRegistry(observationRegistry)
    .build();
```

### Anthropic 服务器端 span（Anthropic server-side spans）

Claude API 还可以为每个请求向你的可观测性平台导出自己的 span，例如 `anthropic.messages.create`。由于 Spring AI 会为每个请求发送 `traceparent` 标头，这些 span 会加入你的应用追踪，位于该请求的 `okhttp.requests` span 之下。这不需要任何代码或 Spring AI 配置；你只需在 Anthropic 一侧进行设置。

> [!quote]- 英文原文
> The Claude API can also export its own spans for each request, such as `anthropic.messages.create`, to your observability platform. Because Spring AI sends a `traceparent` header with every request, these spans join your application’s trace, under the `okhttp.requests` span of that request. This needs no code or Spring AI configuration; you set it up on the Anthropic side.

1. 在 Claude Console 中，组织管理员添加一个遥测目标：你的可观测性平台的 OTLP/HTTP 端点及其凭据。该目标必须覆盖你的应用所用 API 密钥的工作区。具体步骤请参阅[将 OpenTelemetry 与 Claude API 配合使用](https://platform.claude.com/docs/en/manage-claude/opentelemetry/api)。

2. 将应用的追踪导出到同一个可观测性平台，以便它可以将两端显示为一条追踪。

3. 要找到 Anthropic 的 span，按 `service.name` = `claude-platform` 过滤。

> [!quote]- 英文原文
> 1. In the Claude Console, an organization admin adds a telemetry destination: the OTLP/HTTP endpoint of your observability platform and its credentials. The destination must cover the workspace of the API key that your application uses. See [Use OpenTelemetry with the Claude API](https://platform.claude.com/docs/en/manage-claude/opentelemetry/api) for the steps.
>
> 2. Export your application’s traces to the same observability platform, so that it can show both sides as one trace.
>
> 3. To find the Anthropic spans, filter on `service.name` = `claude-platform`.

请注意：

> [!quote]- 英文原文
> Keep in mind:

- Claude API 遵循 `traceparent` 中的 sampled 标志：当你的应用不对某个请求采样时，API 也不会为它发出 span。Spring Boot 默认对 10% 的请求采样，可以通过 `management.tracing.sampling.probability` 更改。

- Claude API 只读取 W3C `traceparent` 标头，这也是 Spring Boot 的默认值。如果你使用 B3 传播，请同时添加 W3C，例如设置 `management.tracing.propagation.type=w3c,b3`。

- AWS 上的 Claude Platform 目前还不读取 `traceparent`，因此发送给它的请求的 span 总是开启自己的追踪。

> [!quote]- 英文原文
> - The Claude API follows the sampled flag in `traceparent`: when your application doesn’t sample a request, the API doesn’t emit spans for it either. Spring Boot samples 10% of requests by default, which you can change with `management.tracing.sampling.probability`.
>
> - The Claude API reads only the W3C `traceparent` header, which is Spring Boot’s default. If you use B3 propagation, add W3C as well, for example with `management.tracing.propagation.type=w3c,b3`.
>
> - Claude Platform on AWS doesn’t read `traceparent` yet, so the spans of requests sent to it always start their own trace.

### 连接池指标（可选启用）（Connection-pool metrics (opt-in)）

Spring AI 还可以将 OkHttp 连接池 gauge（`okhttp.pool.connection.count`，带有 `state=active|idle` 和 `client.kind=sync|async`）绑定到应用的 `MeterRegistry`。这些是辅助遥测——有助于容量调优，但并非追踪或单请求延迟所必需——因此默认禁用。

> [!quote]- 英文原文
> Spring AI can additionally bind OkHttp connection-pool gauges (`okhttp.pool.connection.count` with `state=active|idle` and `client.kind=sync|async`) to the application’s `MeterRegistry`. These are secondary telemetry — useful for capacity tuning but not required for tracing or per-request latency — so they’re disabled by default.

要在 Spring Boot 应用中启用它们：

> [!quote]- 英文原文
> To enable them in a Spring Boot application:

```properties
spring.ai.anthropic.chat.connection-pool-metrics-enabled=true
```

对于非 Boot 应用，请将 `MeterRegistry` 直接传给构建器；只要提供了注册表，这些 gauge 就会绑定：

> [!quote]- 英文原文
> For non-Boot applications, pass a `MeterRegistry` directly to the builder; the gauges bind whenever a registry is supplied:

```java
AnthropicChatModel chatModel = AnthropicChatModel.builder()
    .options(...)
    .observationRegistry(observationRegistry)
    .meterRegistry(meterRegistry)
    .build();
```

### HTTP dispatcher 执行器（高级）（HTTP dispatcher executor (advanced)）

默认情况下，Spring AI 管理 OkHttp dispatcher 的执行器——一个无界的平台线程池，复刻了 SDK 的默认行为。对于 HTTP 并发很高的工作负载，或为了利用 Java 21+ 的虚拟线程，你可以提供自己的 `ExecutorService`：

> [!quote]- 英文原文
> By default Spring AI manages the OkHttp dispatcher’s executor — an unbounded pool of platform threads, replicating the SDK’s stock behavior. For workloads with high HTTP concurrency, or to take advantage of Java 21+ virtual threads, you can supply your own `ExecutorService`:

```java
AnthropicChatModel chatModel = AnthropicChatModel.builder()
    .options(...)
    .dispatcherExecutor(Executors.newVirtualThreadPerTaskExecutor())
    .build();
```

同一个执行器同时支撑同步和异步客户端。当你提供自己的执行器时，你负责它的生命周期——Spring AI 绝不会对它调用 `shutdown()`。如果省略，则内部执行器会被自动创建和清理。

> [!quote]- 英文原文
> The same executor backs both the sync and async clients. When you supply your own executor, you own its lifecycle — Spring AI will never call `shutdown()` on it. When omitted, the internal executor is created and cleaned up automatically.

## 日志（Logging）

通过设置以下环境变量启用 SDK 日志：

> [!quote]- 英文原文
> Enable SDK logging by setting the environment variable:

```bash
export ANTHROPIC_LOG=debug
```

## 限制（Limitations）

以下功能尚未支持：

> [!quote]- 英文原文
> The following features are not yet supported:

- Amazon Bedrock 后端

- Google Vertex AI 后端

> [!quote]- 英文原文
> - Amazon Bedrock backend
>
> - Google Vertex AI backend

这些功能计划在未来的版本中提供。

> [!quote]- 英文原文
> These features are planned for future releases.

## 自定义 HTTP 客户端（Customizing the HTTP Client）

Spring AI 在底层使用官方 `anthropic-java` SDK，并用由 `SpringAiAnthropicHttpClient.Builder` 构建的自定义 OkHttp 客户端配置其 HTTP 传输。你可以通过暴露一个或多个 `AnthropicHttpClientBuilderCustomizer` bean，在底层 `OkHttpClient` 创建之前拦截该构建器。

> [!quote]- 英文原文
> Spring AI uses the official `anthropic-java` SDK under the hood and configures its HTTP transport with a custom OkHttp client built by `SpringAiAnthropicHttpClient.Builder`. You can intercept that builder before the underlying `OkHttpClient` is created by exposing one or more `AnthropicHttpClientBuilderCustomizer` beans.

```java
@FunctionalInterface
public interface AnthropicHttpClientBuilderCustomizer {
    void customize(SpringAiAnthropicHttpClient.Builder builder);
}
```

典型用例包括：

> [!quote]- 英文原文
> Typical use cases include:

- 注册 OkHttp `Interceptor` 实例（认证、传播标头、自定义日志）；

- 替换 dispatcher 的 `ExecutorService`（例如将异步 I/O 路由到虚拟线程）；

- 配置代理、SSL、主机名验证，或构建器公开的连接池大小。

> [!quote]- 英文原文
> - registering OkHttp `Interceptor` instances (authentication, propagation headers, custom logging);
>
> - swapping the dispatcher `ExecutorService` (for example, to route async I/O through virtual threads);
>
> - configuring proxy, SSL, hostname verification, or the connection-pool sizing exposed by the builder.

当应用上下文中存在多个 customizer bean 时，它们会按 `@Order` / `@Priority` 顺序在 Spring AI 自身的默认配置之后应用，因此用户代码会生效。

> [!quote]- 英文原文
> When several customizer beans are present in the application context, they are applied in `@Order` / `@Priority` order, after Spring AI’s own defaults, so user code wins.

> [!note] 说明
> 每个 customizer 对每个 `AnthropicChatModel` 都会被调用**两次**——一次用于同步客户端，一次用于支撑该模型的异步客户端。实现应当是幂等的（即多次调用也安全）。

> [!quote]- 英文原文
> Each customizer is called **twice** per `AnthropicChatModel` — once for the synchronous client and once for the asynchronous client that back the model. Implementations should be idempotent (i.e. safe to call more than once).

通过 `AnthropicChatModel.Builder` 手动装配模型时，同样可以使用这个钩子。在这种情况下，customizer 按注册顺序应用；在 Spring 的 bean 容器之外，`@Order` 注解不起作用：

> [!quote]- 英文原文
> The same hook is available when wiring the model manually via `AnthropicChatModel.Builder`. In that case the customizers are applied in registration order; `@Order` annotations have no effect outside of Spring’s bean container:

```java
var chatModel = AnthropicChatModel.builder()
    .options(AnthropicChatOptions.builder().model("claude-sonnet-4-20250514").build())
    .httpClientBuilderCustomizer(myCustomizer)
    .build();
```

## 其他资源（Additional Resources）

- [官方 Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java)

- [Anthropic API 文档](https://docs.anthropic.com/)

- [Claude 模型](https://docs.anthropic.com/en/docs/about-claude/models)

> [!quote]- 英文原文
> - [Official Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java)
>
> - [Anthropic API Documentation](https://docs.anthropic.com/)
>
> - [Claude Models](https://docs.anthropic.com/en/docs/about-claude/models)

**来源**：[Anthropic Chat](https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20
