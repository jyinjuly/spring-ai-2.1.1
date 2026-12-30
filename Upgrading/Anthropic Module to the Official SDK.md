---
title: 将 Anthropic 模块迁移到官方 Java SDK
source: https://docs.spring.io/spring-ai/reference/upgrading/anthropic-sdk.html
source_title: Migrating the Anthropic Module to the Official Java SDK
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 将 Anthropic 模块迁移到官方 Java SDK（Migrating the Anthropic Module to the Official Java SDK）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

在 `2.0.0-M3` 中，`spring-ai-anthropic` 已基于官方 `com.anthropic:anthropic-java` SDK 重写，取代了原先手写的 `RestClient` / `WebClient` 实现。此前的 `AnthropicApi` 类是一个 2,300 行的文件，包含 47 个嵌套的 DTO record。

> [!quote]- 英文原文
> In `2.0.0-M3`, `spring-ai-anthropic` was rewritten on top of the official `com.anthropic:anthropic-java` SDK, replacing the hand-rolled `RestClient` / `WebClient` implementation. The previous `AnthropicApi` class was a 2,300-line file with 47 nested DTO records.

新模块是 SDK 之上的一层薄适配器，而不是一套并行的 API。Spring AI 的价值在于它自己的抽象——`ChatModel`、`ChatClient`、advisors、可观测性、自动配置——以及跨模型提供方通行的特性。凡是 SDK 已经涵盖的关注点（缓存控制建模、流式、速率限制处理），原模块中的包装就不再保留，因此应用可以直接使用 SDK 的类型。这让公开面更小，也避免了在 Anthropic 发布新版 SDK 时产生偏差。

> [!quote]- 英文原文
> The new module is a thin adapter over the SDK rather than a parallel API. Spring AI’s value is in its own abstractions — `ChatModel`, `ChatClient`, advisors, observability, auto-config — and in features that work across providers. Where the SDK already covers a concern (cache-control modeling, streaming, rate-limit handling), the previous module’s wrapper was dropped instead of carried forward, so applications use the SDK’s type directly. This keeps the surface area small and avoids drift as Anthropic ships new SDK releases.

Maven 坐标、`spring-ai-starter-model-anthropic` Boot starter 以及 `spring.ai.anthropic.*` 配置属性均未变化。`ChatClient` API 未变化。`ChatModel.call(Prompt)` 和 `ChatModel.stream(Prompt)` 的签名保持不变。`AnthropicChatOptions` 保留所有现有字段，并为 skills、web search、service tier、inference geo 和结构化输出新增了字段。

> [!quote]- 英文原文
> The Maven coordinates, the `spring-ai-starter-model-anthropic` Boot starter, and the `spring.ai.anthropic.*` configuration properties are all unchanged. The `ChatClient` API is unchanged. `ChatModel.call(Prompt)` and `ChatModel.stream(Prompt)` keep their signatures. `AnthropicChatOptions` keeps all existing fields, adding new ones for skills, web search, service tier, inference geo, and structured output.

## Anthropic Java SDK 3.x（Anthropic Java SDK 3.x）

Spring AI 现在使用 Anthropic Java SDK `3.8.0`，API 版本为 `2026-10-21`。此次升级不需要额外的依赖版本变更。

> [!quote]- 英文原文
> Spring AI now uses Anthropic Java SDK `3.8.0` with API version `2026-10-21`. The upgrade does not require additional dependency version changes.

请从 Java 配置和提示词选项中移除 `temperature`、`topP` 和 `topK`，包括显式设置的默认值。移除对应的 `spring.ai.anthropic.chat.temperature`、`spring.ai.anthropic.chat.top-p` 和 `spring.ai.anthropic.chat.top-k` 属性，包括它们旧版的 `.options` 别名。为保持兼容，Java 方法和 Boot 属性仍然保留，但已标记为废弃。非空的采样值——无论作为模型默认值还是请求级覆盖——都会被丢弃，绝不会发送给 API。构造模型时以及处理每个携带这些值的请求时，都会记录一条列出所丢弃值的 `WARN` 消息。扩展思考不再需要设置 `temperature(1.0)`。

> [!quote]- 英文原文
> Remove `temperature`, `topP` and `topK` from Java configuration and prompt options, including explicit default values. Remove the corresponding `spring.ai.anthropic.chat.temperature`, `spring.ai.anthropic.chat.top-p` and `spring.ai.anthropic.chat.top-k` properties, including their legacy `.options` aliases. The Java methods and Boot properties are retained and deprecated for compatibility. Non-null sampling values, whether set as model defaults or as request overrides, are discarded and never sent to the API. A `WARN` message that lists the discarded values is logged when the model is constructed and for each request that carries them. Extended thinking no longer requires setting `temperature(1.0)`.

API 密钥现在使用 `Authorization: Bearer` 请求头，而不是 `X-Api-Key`。请更新依赖旧请求头的代理、请求拦截器和请求头白名单。覆盖身份验证的自定义拦截器现在必须替换 `Authorization` 请求头。

> [!quote]- 英文原文
> API keys now use the `Authorization: Bearer` header instead of `X-Api-Key`. Update proxies, request interceptors and header allowlists that depend on the previous header. Custom interceptors that override authentication must now replace `Authorization`.

直接调用 SDK 的代码必须使用 `addUserMessageOfContentBlockParams` 和 `addAssistantMessageOfContentBlockParams`，而不是它们对应的 `OfBlockParams` 版本。`MessageParam` 现在是按角色区分的消息类型的联合类型，其内容访问器使用 `contentBlockParams`、`asContentBlockParams` 和 `isContentBlockParams`。`HttpRequest.body()` 以及重命名后的 `RequestOptions.timeout()` 和 `RequestOptions.followRedirects()` 访问器返回 `Optional`。`HttpRequest` 构建器现在要求提供基础 URL。

> [!quote]- 英文原文
> Direct SDK callers must use `addUserMessageOfContentBlockParams` and `addAssistantMessageOfContentBlockParams` instead of their `OfBlockParams` equivalents. `MessageParam` is now a union of role-specific message types and its content accessors use `contentBlockParams`, `asContentBlockParams` and `isContentBlockParams`. `HttpRequest.body()` and the renamed `RequestOptions.timeout()` and `RequestOptions.followRedirects()` accessors return `Optional`. `HttpRequest` builders require a base URL.

有关上游变更，请参阅 [Anthropic API 迁移指南](https://platform.claude.com/docs/en/api/migration-2026-10-21#java)。

> [!quote]- 英文原文
> See the [Anthropic API migration guide](https://platform.claude.com/docs/en/api/migration-2026-10-21#java) for the upstream changes.

## 变更内容（What Changed）

| 领域 | 变更 |
| --- | --- |
| `AnthropicChatModel` 的构造 | 公共构造器已移除。请使用 `AnthropicChatModel.builder()`。 |
| `org.springframework.ai.anthropic.api.AnthropicApi` 及其嵌套 DTO | 已移除。如需直接访问 API，请使用 SDK 的 `com.anthropic.client.AnthropicClient`。 |
| `AnthropicCacheOptions`、`AnthropicCacheStrategy`、`AnthropicCacheTtl`、`CacheBreakpointTracker`、`CacheEligibilityResolver` | 已从 `org.springframework.ai.anthropic.api`（以及 `api.utils`）移出，放入根包 `org.springframework.ai.anthropic`。枚举值未变。 |
| `CitationDocument` | 重命名为 `AnthropicCitationDocument`。 |
| `AnthropicCacheType`、`StreamHelper`、`metadata.AnthropicRateLimit` | 已移除，没有直接替代。 |
| 默认 `maxTokens` | 从 `500` 改为 `4096`。 |
| 传递依赖 `com.squareup.okhttp3:okhttp` | 新增，由 `com.anthropic:anthropic-java` 引入。 |

> [!quote]- 英文原文
> | Area | Change |
> | --- | --- |
> | `AnthropicChatModel` construction | Public constructors removed. Use `AnthropicChatModel.builder()`. |
> | `org.springframework.ai.anthropic.api.AnthropicApi` and its nested DTOs | Removed. For direct API access, use the SDK’s `com.anthropic.client.AnthropicClient`. |
> | `AnthropicCacheOptions`, `AnthropicCacheStrategy`, `AnthropicCacheTtl`, `CacheBreakpointTracker`, `CacheEligibilityResolver` | Moved out of `org.springframework.ai.anthropic.api` (and `api.utils`) into the root `org.springframework.ai.anthropic` package. Enum values unchanged. |
> | `CitationDocument` | Renamed to `AnthropicCitationDocument`. |
> | `AnthropicCacheType`, `StreamHelper`, `metadata.AnthropicRateLimit` | Removed without direct replacement. |
> | Default `maxTokens` | Changed from `500` to `4096`. |
> | Transitive `com.squareup.okhttp3:okhttp` | New, pulled in by `com.anthropic:anthropic-java`. |

## 如果只使用 ChatClient 或 ChatModel（If You Use Only ChatClient or ChatModel）

如果你的代码像下面这样，则无需迁移：

> [!quote]- 英文原文
> If your code looks like this, no migration is needed:

```java
@Autowired ChatClient.Builder builder;

String response = builder.build()
    .prompt("Tell me a joke")
    .call()
    .content();
```

自动配置会生成一个 `AnthropicChatModel` bean，其底层接入新的基于 SDK 的实现。调用方代码不受影响。

> [!quote]- 英文原文
> The auto-configuration produces an `AnthropicChatModel` bean wired to the new SDK-based implementation. Calling code is unaffected.

需要留意的唯一行为变化是新的默认 `maxTokens` 值（参见[[Anthropic Module to the Official SDK#默认 maxTokens 现在为 4096（Default maxTokens is now 4096）|默认 maxTokens 现在为 4096]]）。

> [!quote]- 英文原文
> The one behavioral change to watch for is the new default `maxTokens` value (see [[Anthropic Module to the Official SDK#默认 maxTokens 现在为 4096（Default maxTokens is now 4096）|Default `maxTokens` is now 4096]]).

## 如果以编程方式构造 AnthropicChatModel（If You Construct AnthropicChatModel Programmatically）

请用构建器替代直接使用构造器的方式：

> [!quote]- 英文原文
> Replace direct constructor usage with the builder:

```java
// Before
AnthropicApi anthropicApi = new AnthropicApi(apiKey);
AnthropicChatModel chatModel = new AnthropicChatModel(anthropicApi,
    AnthropicChatOptions.builder().model("claude-haiku-4-5").maxTokens(2048).build(),
    retryTemplate,
    toolCallingManager);

// After
AnthropicChatModel chatModel = AnthropicChatModel.builder()
    .options(AnthropicChatOptions.builder()
        .apiKey(apiKey)
        .model("claude-haiku-4-5")
        .maxTokens(2048)
        .build())
    .toolCallingManager(toolCallingManager)
    .build();
```

选项构建器还接受 `baseUrl`、`timeout`、`maxRetries`、`proxy` 和 `customHeaders`。模型构建器接受 `observationRegistry`，而在模型上调用 `setObservationConvention(…​)` 可设置自定义的观测约定。构建器不再提供 `retryTemplate` 方法；重试现在由 SDK 处理（参见[[Anthropic Module to the Official SDK#重试使用 SDK 的 maxRetries，而不是 RetryTemplate（Retry uses SDK maxRetries, not RetryTemplate）|重试使用 SDK 的 maxRetries，而不是 RetryTemplate]]）。

> [!quote]- 英文原文
> The options builder also accepts `baseUrl`, `timeout`, `maxRetries`, `proxy` and `customHeaders`. The model builder accepts an `observationRegistry`, and `setObservationConvention(…​)` on the model sets a custom observation convention. There is no `retryTemplate` builder method; retry is now handled by the SDK (see [[Anthropic Module to the Official SDK#重试使用 SDK 的 maxRetries，而不是 RetryTemplate（Retry uses SDK maxRetries, not RetryTemplate）|Retry uses SDK `maxRetries`, not `RetryTemplate`]]).

## 如果你导入了缓存或引用类型（If You Imported Cache or Citation Types）

缓存和引用相关的辅助类已从 `api`（以及 `api.utils`）子包移到根包 `org.springframework.ai.anthropic`。请按如下方式更新导入：

| 旧导入 | 新导入 |
| --- | --- |
| `org.springframework.ai.anthropic.api.AnthropicCacheOptions` | `org.springframework.ai.anthropic.AnthropicCacheOptions` |
| `org.springframework.ai.anthropic.api.AnthropicCacheStrategy` | `org.springframework.ai.anthropic.AnthropicCacheStrategy` |
| `org.springframework.ai.anthropic.api.AnthropicCacheTtl` | `org.springframework.ai.anthropic.AnthropicCacheTtl` |
| `org.springframework.ai.anthropic.api.utils.CacheBreakpointTracker` | `org.springframework.ai.anthropic.CacheBreakpointTracker` |
| `org.springframework.ai.anthropic.api.utils.CacheEligibilityResolver` | `org.springframework.ai.anthropic.CacheEligibilityResolver` |
| `org.springframework.ai.anthropic.api.CitationDocument` | `org.springframework.ai.anthropic.AnthropicCitationDocument` |

> [!quote]- 英文原文
> The cache and citation helper classes moved out of the `api` (and `api.utils`) subpackage into the root `org.springframework.ai.anthropic` package. Update imports as follows:
>
> | Old import | New import |
> | --- | --- |
> | `org.springframework.ai.anthropic.api.AnthropicCacheOptions` | `org.springframework.ai.anthropic.AnthropicCacheOptions` |
> | `org.springframework.ai.anthropic.api.AnthropicCacheStrategy` | `org.springframework.ai.anthropic.AnthropicCacheStrategy` |
> | `org.springframework.ai.anthropic.api.AnthropicCacheTtl` | `org.springframework.ai.anthropic.AnthropicCacheTtl` |
> | `org.springframework.ai.anthropic.api.utils.CacheBreakpointTracker` | `org.springframework.ai.anthropic.CacheBreakpointTracker` |
> | `org.springframework.ai.anthropic.api.utils.CacheEligibilityResolver` | `org.springframework.ai.anthropic.CacheEligibilityResolver` |
> | `org.springframework.ai.anthropic.api.CitationDocument` | `org.springframework.ai.anthropic.AnthropicCitationDocument` |

`AnthropicCacheStrategy` 的枚举值（`NONE`、`TOOLS_ONLY`、`SYSTEM_ONLY`、`SYSTEM_AND_TOOLS`、`CONVERSATION_HISTORY`）和 `AnthropicCacheTtl` 的枚举值（`FIVE_MINUTES`、`ONE_HOUR`）均未变化。重命名后的 `AnthropicCitationDocument` 上仍然保留 `plainText(…​)`、`pdf(…​)` 和 `customContent(…​)` 工厂方法。

> [!quote]- 英文原文
> Enum values of `AnthropicCacheStrategy` (`NONE`, `TOOLS_ONLY`, `SYSTEM_ONLY`, `SYSTEM_AND_TOOLS`, `CONVERSATION_HISTORY`) and `AnthropicCacheTtl` (`FIVE_MINUTES`, `ONE_HOUR`) are unchanged. The `plainText(…​)`, `pdf(…​)`, and `customContent(…​)` factory methods still exist on the renamed `AnthropicCitationDocument`.

## 如果你直接使用过 AnthropicApi（If You Used AnthropicApi Directly）

`AnthropicApi`、其嵌套的 DTO record 以及 `AnthropicCacheType` 都已移除。在改用 SDK 客户端之前，先考虑 `AnthropicChatModel` 是否已经覆盖了你原来的需求。通常它都能覆盖，而且你还能保留框架集成。

> [!quote]- 英文原文
> `AnthropicApi`, its nested DTO records, and `AnthropicCacheType` are gone. Before reaching for the SDK client, consider whether `AnthropicChatModel` covers what you were doing. It usually does, and you keep the framework integration.

相比直接使用 `AnthropicClient`，`AnthropicChatModel` 还额外提供以下能力：

- 与提供方无关的请求和响应类型（`Prompt`、`ChatResponse`、`Generation`、`Usage`），因此应用代码不依赖 `com.anthropic.*`。

- 与 `ToolCallback` 和 `ToolCallingManager` 循环集成的工具调用，包括自动的多轮执行。

- 以 Reactor `Flux<ChatResponse>` 形式提供的流式，而不是 SDK 基于回调的 `AsyncStreamResponse`。

- 带策略建模、TTL 控制和 4 个断点强制限制的提示词缓存（`AnthropicCacheOptions`）。

- 在 `ChatResponseMetadata` 下暴露的、带四种位置变体的 `Citation`。

- 作为 `AnthropicChatOptions` 字段提供的 skills、内置 web search、service tier、inference geo 和结构化输出，全部可从 `spring.ai.anthropic.chat.*` 绑定。

- Spring Boot 自动配置和 Micrometer 观测。

- 模型之上的 `ChatClient` 管道（advisors、消息模板、RAG、对话记忆、结构化输出转换器）。

- 提供方可移植性：同一份 `ChatClient` 代码可运行于 OpenAI、Bedrock、Google GenAI 及其他提供方之上。

> [!quote]- 英文原文
> `AnthropicChatModel` adds the following on top of a raw `AnthropicClient`:
>
> - Provider-neutral request and response types (`Prompt`, `ChatResponse`, `Generation`, `Usage`), so application code doesn’t depend on `com.anthropic.*`.
>
> - Tool calling integrated with `ToolCallback` and the `ToolCallingManager` loop, including automatic multi-turn execution.
>
> - Streaming as a Reactor `Flux<ChatResponse>` rather than the SDK’s callback-based `AsyncStreamResponse`.
>
> - Prompt caching with strategy modeling, TTL controls, and 4-breakpoint enforcement (`AnthropicCacheOptions`).
>
> - `Citation` with four location variants surfaced under `ChatResponseMetadata`.
>
> - Skills, built-in web search, service tier, inference geo, and structured output as `AnthropicChatOptions` fields, all bindable from `spring.ai.anthropic.chat.*`.
>
> - Spring Boot auto-config and Micrometer observation.
>
> - The `ChatClient` pipeline above the model (advisors, message templates, RAG, conversation memory, structured-output converter).
>
> - Provider portability: the same `ChatClient` code runs against OpenAI, Bedrock, Google GenAI, and others.

对于典型的聊天用法，请改用 `AnthropicChatModel.builder()`（参见[[Anthropic Module to the Official SDK#如果以编程方式构造 AnthropicChatModel（If You Construct AnthropicChatModel Programmatically）|如果以编程方式构造 AnthropicChatModel]]）：

> [!quote]- 英文原文
> For typical chat usage, switch to `AnthropicChatModel.builder()` (see [[Anthropic Module to the Official SDK#如果以编程方式构造 AnthropicChatModel（If You Construct AnthropicChatModel Programmatically）|If You Construct `AnthropicChatModel` Programmatically]]):

```java
// Before
AnthropicApi api = new AnthropicApi(apiKey);
AnthropicApi.ChatCompletionRequest req = new AnthropicApi.ChatCompletionRequest(
    AnthropicApi.ChatModel.CLAUDE_HAIKU_4_5.getValue(),
    List.of(new AnthropicApi.AnthropicMessage(List.of(new AnthropicApi.ContentBlock("hello")), AnthropicApi.Role.USER)),
    null, 1024, null, 0.7, null, null, null, null, false);
ResponseEntity<AnthropicApi.ChatCompletionResponse> resp = api.chatCompletionEntity(req);

// After
AnthropicChatModel chatModel = AnthropicChatModel.builder()
    .options(AnthropicChatOptions.builder()
        .apiKey(apiKey)
        .model("claude-haiku-4-5")
        .maxTokens(1024)
        .build())
    .build();
ChatResponse response = chatModel.call(new Prompt("hello"));
```

如果你确实需要 `AnthropicChatModel` 未暴露的 Anthropic API 接口（beta 端点、files API、自定义 skills 的 CRUD），可以降到 SDK 客户端。此时你已处于框架之外——没有可观测性，没有提供方中立性，也没有 `ChatClient` 管道：

> [!quote]- 英文原文
> If you genuinely need an Anthropic API surface that `AnthropicChatModel` doesn’t expose (a beta endpoint, files API, custom skills CRUD), drop to the SDK client. You’re outside the framework at that point — no observability, no provider neutrality, no `ChatClient` pipeline:

```java
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.Model;

AnthropicClient client = AnthropicOkHttpClient.builder().apiKey(apiKey).build();
MessageCreateParams params = MessageCreateParams.builder()
    .model(Model.CLAUDE_HAIKU_4_5)
    .maxTokens(1024)
    .addUserMessage("hello")
    .build();
com.anthropic.models.messages.Message message = client.messages().create(params);
```

原先手写的 record 类型在 SDK 的 `com.anthropic.models.messages.*` 下都有直接对应的类型：

| 移除的类型（旧的 `AnthropicApi.*`） | SDK 替代类型（`com.anthropic.models.messages.*`） |
| --- | --- |
| `ChatCompletionRequest` | `MessageCreateParams` |
| `ChatCompletionResponse` | `Message` |
| `AnthropicMessage` | `MessageParam` |
| `ContentBlock` | `ContentBlock`（sealed 联合类型：`TextBlock`、`ToolUseBlock`、`ThinkingBlock`、`RedactedThinkingBlock`、`ServerToolUseBlock`、`WebSearchToolResultBlock`、`ContainerUploadBlock`、…​） |
| `Tool` | `Tool` |
| `ToolChoiceAuto` / `ToolChoiceAny` / `ToolChoiceTool` / `ToolChoiceNone` | `ToolChoice`（包含 `ToolChoiceAuto`、`ToolChoiceAny`、`ToolChoiceTool`、`ToolChoiceNone` 变体的 sealed 联合类型） |
| `Source`（图像 / PDF 媒体） | `Base64ImageSource`、`UrlImageSource`、`Base64PdfSource`、`UrlPdfSource` |
| `MessageStartEvent`、`ContentBlockStartEvent`、`ContentBlockDeltaEvent`、`MessageDeltaEvent`、…​ | `RawMessageStreamEvent`（sealed 联合类型） |

> [!quote]- 英文原文
> The hand-rolled record types have direct analogues in the SDK under `com.anthropic.models.messages.*`:
>
> | Removed type (old `AnthropicApi.*`) | SDK replacement (`com.anthropic.models.messages.*`) |
> | --- | --- |
> | `ChatCompletionRequest` | `MessageCreateParams` |
> | `ChatCompletionResponse` | `Message` |
> | `AnthropicMessage` | `MessageParam` |
> | `ContentBlock` | `ContentBlock` (sealed union: `TextBlock`, `ToolUseBlock`, `ThinkingBlock`, `RedactedThinkingBlock`, `ServerToolUseBlock`, `WebSearchToolResultBlock`, `ContainerUploadBlock`, …​) |
> | `Tool` | `Tool` |
> | `ToolChoiceAuto` / `ToolChoiceAny` / `ToolChoiceTool` / `ToolChoiceNone` | `ToolChoice` (sealed union with `ToolChoiceAuto`, `ToolChoiceAny`, `ToolChoiceTool`, `ToolChoiceNone` variants) |
> | `Source` (image / PDF media) | `Base64ImageSource`, `UrlImageSource`, `Base64PdfSource`, `UrlPdfSource` |
> | `MessageStartEvent`, `ContentBlockStartEvent`, `ContentBlockDeltaEvent`, `MessageDeltaEvent`, …​ | `RawMessageStreamEvent` (sealed union) |

> [!note] 说明
> `ToolUseBlock.input()` 返回的是 SDK 的 `JsonValue`，而不是 JSON 字符串。对 `JsonValue` 调用 `.toString()` 会生成 Java map 语法（`{key=value}`），它看起来像 JSON，但并不是。请用 `JsonValue.Visitor<T>` 遍历它，或通过 Jackson 序列化，得到真正的 JSON 字符串。

> [!quote]- 英文原文
> `ToolUseBlock.input()` returns the SDK’s `JsonValue`, not a JSON string. Calling `.toString()` on a `JsonValue` produces Java map syntax (`{key=value}`) that looks like JSON but is not. Walk it with `JsonValue.Visitor<T>` or serialize via Jackson to get a real JSON string.

## 为采用 SDK 等价类型而移除（Removed in Favor of SDK Equivalents）

这些类型被移除，是因为 SDK 已经暴露了相同的概念。请直接使用 SDK 的类型。

| 已移除 | 改用 |
| --- | --- |
| `org.springframework.ai.anthropic.api.AnthropicCacheType` | `com.anthropic.models.messages.CacheControlEphemeral`。旧枚举只携带字面量 `ephemeral` 这一个值，而这也是 API 唯一支持的缓存控制类型。 |
| `org.springframework.ai.anthropic.api.StreamHelper` | `com.anthropic.core.http.AsyncStreamResponse<RawMessageStreamEvent>`。`StreamHelper` 是旧 `WebClient` 流式路径内部用于合并 SSE 的辅助类；SDK 现在原生交付流事件，Spring AI 在内部将它们桥接为 Reactor `Flux`。调用 `ChatModel.stream(Prompt)` 的代码不受影响。 |
| `org.springframework.ai.anthropic.metadata.AnthropicRateLimit` | `com.anthropic.errors.RateLimitException`（重试耗尽后由 SDK 抛出），以及 SDK 响应对象上的响应头。请把从 `ChatResponseMetadata` 读取速率限制元数据的代码改为异常处理。 |

> [!quote]- 英文原文
> These types were dropped because the SDK already exposes the same concept. Use the SDK type directly.
>
> | Removed | Use instead |
> | --- | --- |
> | `org.springframework.ai.anthropic.api.AnthropicCacheType` | `com.anthropic.models.messages.CacheControlEphemeral`. The old enum carried only the literal `ephemeral` value, which is also the only cache-control type the API supports. |
> | `org.springframework.ai.anthropic.api.StreamHelper` | `com.anthropic.core.http.AsyncStreamResponse<RawMessageStreamEvent>`. `StreamHelper` was the internal SSE-merging helper for the old `WebClient` streaming path; the SDK now delivers stream events natively, and Spring AI bridges them to a Reactor `Flux` internally. Code calling `ChatModel.stream(Prompt)` is unaffected. |
> | `org.springframework.ai.anthropic.metadata.AnthropicRateLimit` | `com.anthropic.errors.RateLimitException` (thrown by the SDK after retries are exhausted), plus the headers on the SDK’s response objects. Replace code that read rate-limit metadata off `ChatResponseMetadata` with exception handling. |

## 行为变更（Behavior Changes）

### 提示词级选项不再与模型默认值合并（Prompt-level options no longer merge with model defaults）

之前的模块会通过 `ModelOptionsUtils.copyToTarget(…​)` 和 `ModelOptionsUtils.merge(…​)` 把提示词级的 `AnthropicChatOptions` 合并进模型级默认值，因此 `model`、`stopSequences` 以及其他所有未设置的字段都会由模型默认值补齐：

> [!quote]- 英文原文
> The previous module merged prompt-level `AnthropicChatOptions` into the model-level defaults via `ModelOptionsUtils.copyToTarget(…​)` and `ModelOptionsUtils.merge(…​)`, so `model`, `stopSequences` and any other unset fields were filled in from the model’s defaults:

```java
// Before: only maxTokens set; model + stopSequences inherited from defaults.
Prompt prompt = new Prompt(
    "Tell me a joke",
    AnthropicChatOptions.builder().maxTokens(2048).build());
chatModel.call(prompt);
```

新模块不会合并。提示词级的选项实例会按原样使用；如果提示词没有选项，则使用模型默认值。

> [!quote]- 英文原文
> The new module does not merge. A prompt-level options instance is used as-is; if the prompt has no options, the model defaults are used.

```java
// After: prompt-level options must be "full", or null.
Prompt prompt = new Prompt(
    "Tell me a joke",
    chatModel.getOptions().mutate().maxTokens(2048).build());
chatModel.call(prompt);
```

这是对[[Upgrading to 2.0|升级到 2.0.0-M5 — ChatOptions 处理]]中更广泛变更的提前移植，已率先落地到 Anthropic。`ChatClient` 会在到达模型之前自行合并，因此使用 `ChatClient` 的调用方不受影响。

> [!quote]- 英文原文
> This is a forward port of the broader change in [[Upgrading to 2.0|Upgrading to 2.0.0-M5 — ChatOptions Handling]], landed early for Anthropic. `ChatClient` performs its own merging before reaching the model, so callers using `ChatClient` are not affected.

### 默认 maxTokens 现在为 4096（Default maxTokens is now 4096）

`AnthropicChatOptions` 将 `maxTokens` 的默认值从 `500` 改为 `4096`。旧默认值经常导致响应被截断；新值与其他 Spring AI 聊天模块保持一致。

> [!quote]- 英文原文
> `AnthropicChatOptions` defaults `maxTokens` to `4096` instead of `500`. The previous default routinely truncated responses; the new value matches the other Spring AI chat modules.

如果你依靠 `500` 来限制成本，请显式设置：

> [!quote]- 英文原文
> If you relied on `500` to bound costs, set it explicitly:

```properties
spring.ai.anthropic.chat.max-tokens=500
```

### 重试使用 SDK 的 maxRetries，而不是 RetryTemplate（Retry uses SDK maxRetries, not RetryTemplate）

之前的模块在其构造器中接收一个 Spring Retry 的 `RetryTemplate`。重试现在由 SDK 处理，并通过 `maxRetries` 配置（默认 `2`）：

> [!quote]- 英文原文
> The previous module took a Spring Retry `RetryTemplate` in its constructor. Retries are now handled by the SDK and configured through `maxRetries` (default `2`):

```properties
spring.ai.anthropic.max-retries=5
```

任何专门为 Anthropic 模块接入的 `RetryTemplate` bean 都可以移除。如需更精细的控制，可通过自定义 `AnthropicSetup` 来配置 SDK 客户端。

> [!quote]- 英文原文
> Any `RetryTemplate` bean wired specifically for the Anthropic module can be removed. For finer control, configure the SDK client through a custom `AnthropicSetup`.

### 流式思考事件（Streaming thinking events）

有两项变更会影响所有直接订阅原始 `Flux<ChatResponse>` 流（而不是让 `ChatClient` 或 `MessageAggregator` 将其合并）的人。

> [!quote]- 英文原文
> Two changes affect anyone subscribed to the raw `Flux<ChatResponse>` stream (rather than letting `ChatClient` or `MessageAggregator` collapse it).

现在每个流式数据块都携带一个 `MessagePart`，并标记它所属内容块的索引（`StreamingParts.partIndex`）；对于增量，还会标记 `StreamingParts.isPartial`。SDK 将思考文本及其签名作为独立事件交付，模块也按这种方式转发：先是带思考文本的部分 `ReasoningPart`，接着是仅携带签名载荷的部分 `ReasoningPart`，然后是作为部分 `TextPart` 的文本增量。`MessageAggregator` 与 `ChatClient` 的内置聚合会合并每个块的所有部分，并按块顺序重建消息。

> [!quote]- 英文原文
> Every streamed chunk now carries one `MessagePart` stamped with the index of the content block it belongs to (`StreamingParts.partIndex`) and, for deltas, `StreamingParts.isPartial`. The SDK delivers thinking text and its signature as separate events, and the module forwards them that way: partial `ReasoningPart`s with the thinking text, then a partial `ReasoningPart` carrying only the signature payload, then the text deltas as partial `TextPart`s. `MessageAggregator` and `ChatClient`’s built-in aggregation merge the parts of each block and rebuild the message in block order.

流式数据块的全部形态如下：

| 块 | 数据块消息携带的内容 |
| --- | --- |
| 思考文本增量 | 位于该块索引处的部分 `ReasoningPart(text)`；`getText()` 为空 |
| 思考签名增量 | 文本为空、带有 `OpaquePayload("anthropic", "signature", …​)` 的部分 `ReasoningPart` |
| 脱敏思考块 | 不含文本、带有 `OpaquePayload("anthropic", "redacted_thinking", …​)` 的完整 `ReasoningPart` |
| 服务器端工具调用或结果、容器上传 | 持有该块 JSON 的完整 `UnknownPart`，在块停止时发出 |
| 文本增量 | 位于该块索引处的部分 `TextPart`；`getText()` 返回增量文本 |
| 最终数据块（`message_delta`） | 位于各自块索引处的完整 `ToolCallPart`、结束原因和用量；`getText()` 为空 |
| 同步思考块（非流式） | 一个 `Generation`，其消息按块顺序持有 `ReasoningPart`、`TextPart` 和 `ToolCallPart` |

> [!quote]- 英文原文
> The full set of streamed chunk shapes:
>
> | Block | Chunk message carries |
> | --- | --- |
> | Thinking text delta | partial `ReasoningPart(text)` at the block index; `getText()` is empty |
> | Thinking signature delta | partial `ReasoningPart` with empty text and `OpaquePayload("anthropic", "signature", …​)` |
> | Redacted thinking block | complete `ReasoningPart` without text and with `OpaquePayload("anthropic", "redacted_thinking", …​)` |
> | Server tool use or result, container upload | complete `UnknownPart` holding the block JSON, emitted when the block stops |
> | Text delta | partial `TextPart` at the block index; `getText()` returns the delta |
> | Final chunk (`message_delta`) | complete `ToolCallPart`s at their block indices, finish reason and usage; `getText()` is empty |
> | Sync thinking block (non-streaming) | one `Generation` whose message holds `ReasoningPart`, `TextPart` and `ToolCallPart` in block order |

在接下来的一个发布版本中，思考、签名和脱敏数据块仍会携带旧的元数据键 `properties.thinking = true`、`properties.thinkingText`、`properties.signature` 和 `properties.data`。它们已被废弃并将被移除；请改为读取各个 part。非流式响应不再为每个思考块单独发出一个 `Generation`，也不再发出 `signature` 和 `data` 元数据键。

> [!quote]- 英文原文
> For one release the thinking, signature and redacted chunks also carry the previous metadata keys `properties.thinking = true`, `properties.thinkingText`, `properties.signature` and `properties.data`. They are deprecated and will be removed; read the parts instead. The non-streaming response no longer emits one `Generation` per thinking block or the `signature` and `data` metadata keys.

### 提示词缓存变更（Prompt caching changes）

如果你配置过 `AnthropicCacheOptions`，需要了解以下三种行为：

- **4 个断点的上限现在由 Spring AI 强制执行，而不是由 API 执行。** Anthropic 每个请求最多允许 4 个缓存断点。之前的模块会把标记原样传递，让 API 拒绝超出的部分。现在 `CacheBreakpointTracker` 会进行计数，并静默跳过第 4 个之后的添加，同时记录一次 `WARN`。最可能触达上限的情形是 `SYSTEM_AND_TOOLS` 与多块系统缓存及引用文档同时使用。之前因 API 错误而失败的请求，现在可能以较少的缓存成功返回，因此升级后请检查你的缓存命中率。

- **`AnthropicCacheStrategy.NONE` 表示“未设置”，而不是“禁用”。** 在提示词级设置 `NONE` 会回退到模型默认值。当模型默认已开启缓存而你想关闭时，请构建第二个 `AnthropicChatModel`，并将 `AnthropicCacheOptions.disabled()` 作为其默认值。

- **工具缓存的 TTL 取自 `MessageType.SYSTEM`。** 无论采用哪种策略，`resolveToolCacheControl` 都会查找 `messageTypeTtl(MessageType.SYSTEM)`。设置 `messageTypeTtl(MessageType.USER, ONE_HOUR)` 对工具缓存没有效果。

> [!quote]- 英文原文
> Three behaviors to know about if you configured `AnthropicCacheOptions`:
>
> - **The 4-breakpoint limit is enforced in Spring AI, not at the API.** Anthropic permits at most 4 cache breakpoints per request. The previous module passed markers through and let the API reject excess. `CacheBreakpointTracker` now keeps count and silently skips additions past 4, logging a one-time `WARN`. The most likely way to hit the cap is `SYSTEM_AND_TOOLS` combined with multi-block system caching and citation documents. Requests that previously failed with an API error can now succeed with reduced caching, so check your cache hit rate after the upgrade.
>
> - **`AnthropicCacheStrategy.NONE` means "unset", not "disabled".** Setting `NONE` at the prompt level falls back to the model default. To turn caching off when the model default has it on, build a second `AnthropicChatModel` with `AnthropicCacheOptions.disabled()` as its default.
>
> - **Tool cache TTL is taken from `MessageType.SYSTEM`.** `resolveToolCacheControl` looks up `messageTypeTtl(MessageType.SYSTEM)` regardless of strategy. Setting `messageTypeTtl(MessageType.USER, ONE_HOUR)` has no effect on tool caching.

### 引用文档一致性在客户端校验（Citation document consistency is validated client-side）

Anthropic API 要求单个请求中每个带引用配置的 `DocumentBlockParam` 共享相同的 `citations.enabled` 值。`AnthropicChatOptions.validateCitationConsistency()` 现在会强制执行这一要求，并在请求发送前抛出 `IllegalArgumentException`。之前的模块会让 API 返回 HTTP 400。混用启用和禁用引用文档的测试或调用点，现在会在构建阶段而不是网络调用时失败。

> [!quote]- 英文原文
> The Anthropic API requires every `DocumentBlockParam` with citation configuration in a single request to share the same `citations.enabled` value. `AnthropicChatOptions.validateCitationConsistency()` now enforces this and throws `IllegalArgumentException` before the request is sent. The previous module let the API return an HTTP 400. Tests or call sites that mixed enabled and disabled citation documents will now fail at build time instead of on the network call.

## 新增 OkHttp 传递依赖（New OkHttp Transitive Dependency）

`com.anthropic:anthropic-java` 会引入 `com.squareup.okhttp3:okhttp`。大多数应用不会察觉；如果你有严格的依赖收敛规则或已有的 OkHttp 版本锁定，可能需要添加一条 `<dependencyManagement>` 条目。

> [!quote]- 英文原文
> `com.anthropic:anthropic-java` pulls in `com.squareup.okhttp3:okhttp`. Most applications will not notice; if you have strict dependency-convergence rules or an existing OkHttp pin, you may need a `<dependencyManagement>` entry.

## 新能力（New Capabilities）

此次迁移还启用了多项 Anthropic 功能。完整说明请参阅 [[Anthropic Chat|Anthropic Chat]]。

> [!quote]- 英文原文
> The migration also enables several Anthropic features. See [[Anthropic Chat|Anthropic Chat]] for the full reference.

- 原生 skills（`AnthropicSkill`、`AnthropicSkillContainer`）。

- 内置 web search 工具（`AnthropicWebSearchTool`）。

- service tier 选择（`AnthropicServiceTier`）。

- 用于数据驻留的 inference geo（`us`、`eu`）。

- 通过 `JsonOutputFormat` 和 `Effort` 提供的原生结构化输出（需要 `claude-sonnet-4-6` 或更新版本）。

- 扩展思考的显示模式（summarized / omitted）。

- 带四种位置变体的 `Citation` 类型（`CHAR_LOCATION`、`PAGE_LOCATION`、`CONTENT_BLOCK_LOCATION`、`WEB_SEARCH_RESULT_LOCATION`）。

- `AnthropicChatOptions#httpHeaders` 上的每请求 HTTP 请求头，不同于 `AbstractAnthropicOptions` 上的客户端级 `customHeaders`。`customHeaders` 在客户端上设置一次，适用于每个请求；`httpHeaders` 按 `Prompt` 设置，并在构建请求时合并进来。适用于请求追踪、beta API 开关和路由。

> [!quote]- 英文原文
> - Native skills (`AnthropicSkill`, `AnthropicSkillContainer`).
>
> - Built-in web search tool (`AnthropicWebSearchTool`).
>
> - Service tier selection (`AnthropicServiceTier`).
>
> - Inference geo for data residency (`us`, `eu`).
>
> - Native structured output through `JsonOutputFormat` and `Effort` (requires `claude-sonnet-4-6` or newer).
>
> - Extended-thinking display modes (summarized / omitted).
>
> - `Citation` type with four location variants (`CHAR_LOCATION`, `PAGE_LOCATION`, `CONTENT_BLOCK_LOCATION`, `WEB_SEARCH_RESULT_LOCATION`).
>
> - Per-request HTTP headers on `AnthropicChatOptions#httpHeaders`, distinct from client-level `customHeaders` on `AbstractAnthropicOptions`. `customHeaders` is set once on the client and applies to every request; `httpHeaders` is set per `Prompt` and merged in at request-build time. Useful for request tracing, beta-API toggles, and routing.

## 会静默失败的事项（Things That Fail Silently）

编译错误容易发现。而下面这些不会抛出异常，却会产生不同的输出。

- **不完整的提示词级选项。** `new Prompt(text, AnthropicChatOptions.builder().maxTokens(2048).build())` 不再从模型默认值继承 `model`、`stopSequences` 等字段（参见[[Anthropic Module to the Official SDK#提示词级选项不再与模型默认值合并（Prompt-level options no longer merge with model defaults）|提示词级选项不再与模型默认值合并]]）。没有编译错误，也没有异常；请求会以不同的值运行。如果升级后输出出现漂移且你直接调用 `ChatModel`，请先检查这里。

- 如果升级后成本上升，请检查你是否依赖旧的 `500` token 的 `maxTokens` 默认值来限制响应长度。

- **超出四个的缓存断点会被丢弃。** 将多块系统缓存与工具、引用文档叠加使用，可能超出 Anthropic 的 4 个断点上限。`CacheBreakpointTracker` 会跳过多余的部分并记录一次 `WARN`。缓存命中率会下降，但不会报错。

- 过时的 `org.springframework.ai.anthropic.api.AnthropicCache*` 导入是升级后大多数编译错误的来源。在整个项目中做一次查找替换即可修复。

> [!quote]- 英文原文
> The compile errors are easy. These don’t throw; they produce different output instead.
>
> - **Partial prompt-level options.** `new Prompt(text, AnthropicChatOptions.builder().maxTokens(2048).build())` no longer inherits `model`, `stopSequences`, etc. from the model’s defaults (see [[Anthropic Module to the Official SDK#提示词级选项不再与模型默认值合并（Prompt-level options no longer merge with model defaults）|Prompt-level options no longer merge with model defaults]]). No compile error, no exception; the request runs with different values. If output drifts after the upgrade and you call `ChatModel` directly, look here first.
>
> - If costs climb after the upgrade, check whether you were relying on the old `500`-token `maxTokens` default to cap responses.
>
> - **Cache breakpoints dropped past four.** Stacking multi-block system caching with tools and citation documents can push past Anthropic’s 4-breakpoint cap. `CacheBreakpointTracker` skips the extras and logs `WARN` once. Cache hit rate drops without an error.
>
> - Stale `org.springframework.ai.anthropic.api.AnthropicCache*` imports are the source of most compile errors after the upgrade. A project-wide find-and-replace fixes them.

**来源**：[Migrating the Anthropic Module to the Official Java SDK](https://docs.spring.io/spring-ai/reference/upgrading/anthropic-sdk.html) · Spring AI 2.1.1 · 译于 2026-12-20
