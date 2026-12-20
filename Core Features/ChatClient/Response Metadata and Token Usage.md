---
title: 聊天响应元数据
source: https://docs.spring.io/spring-ai/reference/chatclient/response-metadata.html
source_title: Chat Response Metadata
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 聊天响应元数据（Chat Response Metadata）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

使用 AI（例如 OpenAI 的 ChatGPT）会消耗资源，并基于通过 API 向 AI 发出的使用量和请求，生成由 AI 提供方返回的各项指标。消耗通常以给定时间范围（例如每月）内发出的请求数或使用的 token 数来衡量，AI 提供方用这些数据来计量消耗并重置限额。你的速率限制直接取决于你注册 AI 提供方时所选的套餐。例如，你可以通过以下链接查看 OpenAI 的[速率限制](https://platform.openai.com/docs/guides/rate-limits?context=tier-free)和[套餐](https://openai.com/pricing#language-models)的详细信息。

> [!quote]- 英文原文
> Use of an AI, such as OpenAI’s ChatGPT, consumes resources and generates metrics returned by the AI provider based on the usage and requests made to the AI through the API. Consumption is typically in the form of requests made or tokens used in a given timeframe, such as monthly, that AI providers use to measure this consumption and reset limits. Your rate limits are directly determined by your plan when you signed up with your AI provider. For instance, you can review details on OpenAI’s [rate limits](https://platform.openai.com/docs/guides/rate-limits?context=tier-free) and [plans](https://openai.com/pricing#language-models) by following the links.

为帮助你深入了解 AI（模型）的消耗和总体使用情况，Spring AI 提供了一个 API，用于检视 AI 提供方在其各自的 API 中返回的元数据。

> [!quote]- 英文原文
> To help garner insight into your AI (model) consumption and general usage, Spring AI provides an API to introspect the metadata that is returned by AI providers in their APIs.

Spring AI 定义了 3 种主要类型来考察这些指标：`ChatResponseMetadata`、`RateLimit` 和 `Usage`。这些类型都可以通过编程方式，从由 AI 请求发起并返回的 `ChatResponse` 中访问。

> [!quote]- 英文原文
> Spring AI defines 3 primary types to examine these metrics: `ChatResponseMetadata`, `RateLimit` and `Usage`. All of these types can be accessed programmatically from the `ChatResponse` returned and initiated by an AI request.

## 聊天响应元数据（ChatResponseMetadata）

当通过 AI 提供方的 API 发出 AI 请求并返回 AI 响应时，Spring AI 会自动创建一个 `ChatResponseMetadata` 实例。你可以使用以下方式从 `ChatResponse` 访问 AI 提供方元数据：

> [!quote]- 英文原文
> An instance of `ChatResponseMetadata` is automatically created by Spring AI when an AI request is made through the AI provider’s API and an AI response is returned. You can get access to the AI provider metadata from the `ChatResponse` using:

从 `ChatResponse` 获取 `ChatResponseMetadata`：

> [!quote]- 英文原文
> Get access to `ChatResponseMetadata` from `ChatResponse`

```java
ChatResponse response = chatModel.call(prompt);

ChatResponseMetadata metadata = response.getMetadata();

String id = metadata.getId();
String model = metadata.getModel();
RateLimit rateLimit = metadata.getRateLimit();
Usage usage = metadata.getUsage();
PromptMetadata promptMetadata = metadata.getPromptMetadata();
```

你可以设想，以自动化、智能化且实时的方式，利用 AI 对自己的 Spring 应用进行速率限制，或者限制 `Prompt` 的大小——这会影响你的 token 用量。而最起码，你可以简单地收集这些指标，用于监控和报告你的消耗情况。

> [!quote]- 英文原文
> You might imagine that you can rate limit your own Spring applications using AI, or restrict `Prompt` sizes, which affect your token usage, in an automated, intelligent and realtime manner. Minimally, you can simply gather these metrics to monitor and report on your consumption.

## 速率限制（Rate Limit）

`RateLimit` 接口提供了对 AI 提供方在发出 AI 请求时就你的 API 使用情况所返回的实际信息的访问。

> [!quote]- 英文原文
> The `RateLimit` interface provides access to actual information returned by an AI provider on your API usage when making AI requests.

`RateLimit` 接口：

> [!quote]- 英文原文
> `RateLimit` interface

```java
interface RateLimit {

	Long getRequestsLimit();

	Long getRequestsRemaining();

	Duration getRequestsReset();

	Long getTokensLimit();

	Long getTokensRemaining();

	Duration getTokensReset();

}
```

`requestsLimit` 和 `requestsRemaining` 让你了解：根据你注册时选择的 AI 提供方套餐，你在给定时间范围内总共可以发出多少次 AI 请求，以及还剩多少请求额度。`requestsReset` 返回一个 `Duration`，表示在该时间范围到期、限额根据你所选套餐重置之前所剩的时间。`tokensLimit`、`tokensRemaining` 和 `tokensReset` 这几个方法与之类似，但关注的是 token 限额、余额和重置。

> [!quote]- 英文原文
> `requestsLimit` and `requestsRemaining` let you know how many AI requests, based on the AI provider plan you chose when you signed up, that you can make in total along with your remaining balance within the given timeframe. `requestsReset` returns a `Duration` of time before the timeframe expires and your limits reset based on your chosen plan. The methods for `tokensLimit`, `tokensRemaining` and `tokensReset` are similar, but focus on token limits, balance and resets instead.

从 `ChatResponseMetadata` 获取 `RateLimit`：

> [!quote]- 英文原文
> Get access to `RateLimit` from `ChatResponseMetadata`

```java
RateLimit rateLimit = metadata.getRateLimit();

Long tokensRemaining = rateLimit.getTokensRemaining();

// do something interesting with the RateLimit metadata
```

诸如 [OpenAI](https://developers.openai.com/api/docs/guides/rate-limits#rate-limits-in-headers) 之类的 AI 提供方会在其 REST API 响应的 HTTP 头部中返回速率限制信息。如果某个模型实现对这些头部进行了映射，它们就会通过 `RateLimit` 暴露出来。

> [!quote]- 英文原文
> AI providers such as [OpenAI](https://developers.openai.com/api/docs/guides/rate-limits#rate-limits-in-headers) return rate limit information in the HTTP headers of their REST API responses. Where a model implementation maps those headers, they are exposed through `RateLimit`.

支持程度因模型实现而异。当速率限制信息不可用时，`getRateLimit()` 会返回一个 `EmptyRateLimit`，其访问器返回零而不是 `null`。可以使用 `instanceof EmptyRateLimit` 来区分速率限制缺失与真实的零值。

> [!quote]- 英文原文
> Support varies by model implementation. When rate limit information is not available, `getRateLimit()` returns an `EmptyRateLimit` whose accessors return zero rather than `null`. Use `instanceof EmptyRateLimit` to distinguish an absent rate limit from a real zero value.

## 用量（Usage）

`Usage` 数据可以从 `ChatResponseMetadata` 对象中获取。`Usage` 接口定义如下：

> [!quote]- 英文原文
> `Usage` data can be obtained from the `ChatResponseMetadata` object. The `Usage` interface is defined as:

`Usage` 接口：

> [!quote]- 英文原文
> `Usage` interface

```java
interface Usage {

	Integer getPromptTokens();

	Integer getCompletionTokens();

	default Integer getTotalTokens() { ... }

	Object getNativeUsage();

}
```

这些方法名本身就说明了含义：它们告诉你 AI 处理 `Prompt` 并生成响应所需的 token 数。`totalTokens` 是 `promptTokens` 与 `completionTokens` 之和。Spring AI 默认会计算该值，不过像 OpenAI 这样的提供方也会在 AI 响应中返回这一信息。

> [!quote]- 英文原文
> The method names are self-explanatory: they tell you the tokens that the AI required to process the `Prompt` and generate a response. `totalTokens` is the sum of `promptTokens` and `completionTokens`. Spring AI computes this by default, but the information is also returned in the AI response from providers like OpenAI.

### 与 ChatModel 配合使用（Using with ChatModel）

下面是一个完整的示例，展示如何借助 OpenAI 的 ChatModel 跟踪用量：

> [!quote]- 英文原文
> Here’s a complete example showing how to track usage with OpenAI’s ChatModel:

```java
@SpringBootConfiguration
public class Configuration {

	@Bean
	public OpenAiChatModel openAiChatModel() {
		return OpenAiChatModel.builder()
			.options(OpenAiChatOptions.builder()
				.apiKey(System.getenv("OPENAI_API_KEY"))
				.build())
			.build();
	}

}

@Service
public class ChatService {

	private final OpenAiChatModel chatModel;

	public ChatService(OpenAiChatModel chatModel) {
		this.chatModel = chatModel;
	}

	public void demonstrateUsage() {
		// Create a chat prompt
		Prompt prompt = new Prompt("What is the weather like today?");

		// Get the chat response
		ChatResponse response = this.chatModel.call(prompt);

		// Access the usage information
		Usage usage = response.getMetadata().getUsage();

		// Get standard usage metrics
		System.out.println("Prompt Tokens: " + usage.getPromptTokens());
		System.out.println("Completion Tokens: " + usage.getCompletionTokens());
		System.out.println("Total Tokens: " + usage.getTotalTokens());

		// Access native OpenAI usage data with detailed token information
		if (usage.getNativeUsage() instanceof com.openai.models.completions.CompletionUsage nativeUsage) {

			// Detailed prompt token information
			nativeUsage.promptTokensDetails().ifPresent(details -> {
				System.out.println("Prompt Tokens Details:");
				details.audioTokens().ifPresent(tokens -> System.out.println("- Audio Tokens: " + tokens));
				details.cachedTokens().ifPresent(tokens -> System.out.println("- Cached Tokens: " + tokens));
			});

			// Detailed completion token information
			nativeUsage.completionTokensDetails().ifPresent(details -> {
				System.out.println("Completion Tokens Details:");
				details.reasoningTokens().ifPresent(tokens -> System.out.println("- Reasoning Tokens: " + tokens));
				details.acceptedPredictionTokens().ifPresent(tokens -> System.out.println("- Accepted Prediction Tokens: " + tokens));
				details.audioTokens().ifPresent(tokens -> System.out.println("- Audio Tokens: " + tokens));
				details.rejectedPredictionTokens().ifPresent(tokens -> System.out.println("- Rejected Prediction Tokens: " + tokens));
			});
		}
	}
}
```

### 与 ChatClient 配合使用（Using with ChatClient）

如果你使用的是 `ChatClient`，可以通过 `ChatResponse` 对象访问用量信息：

> [!quote]- 英文原文
> If you are using the `ChatClient`, you can access the usage information using the `ChatResponse` object:

```java
ChatResponse response = chatClient.prompt("What is the weather like today?")
		.call()
		.chatResponse();

Usage usage = response.getMetadata().getUsage();
```

## 提示词缓存用量指标（Prompt Cache Usage Metrics）

对于支持提示词缓存的提供方，`Usage` 接口提供了对缓存指标的统一访问方式，无需进行针对特定提供方的类型转换：

> [!quote]- 英文原文
> For providers that support prompt caching, the `Usage` interface provides unified access to cache metrics without requiring provider-specific casting:

```java
Usage usage = response.getMetadata().getUsage();

// Unified cache metrics — works across all providers
Long cacheReadTokens = usage.getCacheReadInputTokens();
Long cacheWriteTokens = usage.getCacheWriteInputTokens();

if (cacheReadTokens != null && cacheReadTokens > 0) {
	System.out.println("Cache hit: " + cacheReadTokens + " tokens read from cache");
}
if (cacheWriteTokens != null && cacheWriteTokens > 0) {
	System.out.println("Cache write: " + cacheWriteTokens + " tokens written to cache");
}
```

对于不支持提示词缓存的提供方，这些方法返回 `null`。

> [!quote]- 英文原文
> These methods return `null` for providers that do not support prompt caching.

下表列出了各提供方对提示词缓存指标的支持情况：

| 提供方 | 缓存读取 Token | 缓存写入 Token |
| --- | --- | --- |
| Anthropic | 是 | 是（`cacheCreationInputTokens`） |
| AWS Bedrock | 是 | 是 |
| OpenAI | 是（`cachedTokens`） | 否 |
| Google Gemini | 是（`cachedContentTokenCount`） | 否 |
| DeepSeek | 否 | 否 |
| Mistral | 否 | 否 |
| Ollama | 否 | 否 |
| Quixotic AI Jinfer | 是 | 否 |

> [!quote]- 英文原文
> The following table shows prompt cache metrics availability by provider:
>
> | Provider | Cache Read Tokens | Cache Write Tokens |
> | --- | --- | --- |
> | Anthropic | Yes | Yes (`cacheCreationInputTokens`) |
> | AWS Bedrock | Yes | Yes |
> | OpenAI | Yes (`cachedTokens`) | No |
> | Google Gemini | Yes (`cachedContentTokenCount`) | No |
> | DeepSeek | No | No |
> | Mistral | No | No |
> | Ollama | No | No |
> | Quixotic AI Jinfer | Yes | No |

> [!note] 说明
> 如需了解特定提供方更详细的缓存指标（例如 Gemini 中按模态划分的缓存明细），可使用 `getNativeUsage()` 访问提供方的原生用量对象。

> [!quote]- 英文原文
> For detailed provider-specific cache metrics (such as per-modality cache breakdowns in Gemini), use `getNativeUsage()` to access the provider’s native usage object.

## 多步骤流程中的累计用量（Cumulative Usage Across Multi-Step Flows）

当响应是通过多步骤流程（例如工具调用循环）生成时，`getUsage()` 报告的是该次交互中每一次模型调用的**累计** token 用量，而不仅仅是最后一次调用。例如，一个触发了一次工具调用的 `ChatClient` 对话至少会执行两次模型调用，返回的 `getUsage()` 反映的是两次调用的总和。

> [!quote]- 英文原文
> When a response is produced through a multi-step flow such as a tool-calling loop, `getUsage()` reports the **cumulative** token usage across every model call in that exchange, not just the last call. For example, a `ChatClient` conversation that triggers one tool call performs at least two model calls, and the returned `getUsage()` reflects the sum of both.

```java
ChatResponse response = chatClient.prompt("What is the weather in Paris?")
		.tools(new WeatherTools())
		.call()
		.chatResponse();

// Cumulative across all model calls in the tool-calling loop
Usage usage = response.getMetadata().getUsage();
int totalTokens = usage.getTotalTokens();
```

累计总量由 `org.springframework.ai.support.UsageCalculator` 计算，它会对标准 token 计数和统一的缓存指标（`getCacheReadInputTokens()` / `getCacheWriteInputTokens()`）求和。

> [!quote]- 英文原文
> The cumulative total is computed via `org.springframework.ai.support.UsageCalculator`, which sums the standard token counts and the unified cache metrics (`getCacheReadInputTokens()` / `getCacheWriteInputTokens()`).

> [!warning] 注意
> 特定提供方的原生用量对象无法跨响应合并。因此，一旦用量在多次模型调用之间聚合（例如经过工具调用循环之后），`getNativeUsage()` 就会返回 `null`；它仅在单次调用的响应中保留。如果你需要提供方的原生用量对象，请从单次 `ChatModel` 调用中读取，而不是从多步骤的 `ChatClient` 交互中读取。

> [!quote]- 英文原文
> Provider-specific native usage objects cannot be merged across responses. As a result, `getNativeUsage()` returns `null` once usage has been aggregated across more than one model call (for example after a tool-calling loop); it is preserved only for single-call responses. If you need the provider’s native usage object, read it from an individual `ChatModel` call rather than from a multi-step `ChatClient` exchange.

**来源**：[Chat Response Metadata](https://docs.spring.io/spring-ai/reference/chatclient/response-metadata.html) · Spring AI 2.1.1 · 译于 2026-12-20
