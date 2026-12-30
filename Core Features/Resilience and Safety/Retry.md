---
title: 重试
source: https://docs.spring.io/spring-ai/reference/resilience/retry.html
source_title: Retry
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 重试（Retry）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

对模型提供方的调用可能因限流或临时中断等会自行恢复的原因而失败。Spring AI 会以指数退避的方式重试这类调用。调用如何重试取决于具体的模型集成：有些集成使用 Spring AI 的重试支持，另一些则使用它们所基于的提供方 SDK 的重试支持。

> [!quote]- 英文原文
> Calls to a model provider can fail for reasons that go away on their own, such as rate limiting or a temporary outage. Spring AI retries such calls with an exponential backoff. How a call is retried depends on the model integration: some integrations use the retry support of Spring AI, and others use the retry support of the provider SDK they are built on.

## 哪些集成使用它（Which Integrations Use It）

Spring AI 的重试支持由 Spring Framework 的 `RetryTemplate`（`org.springframework.core.retry.RetryTemplate`）和一个把 HTTP 错误响应转换为异常的 `ResponseErrorHandler` 组成。以下集成使用它，`spring.ai.retry` 属性对它们生效：

- [[DeepSeek]] 聊天。

- [[ElevenLabs]] 文本转语音。

- [[Google GenAI]] 的聊天、嵌入、图像、语音和转录模型。

- [[Mistral AI]] 的聊天、嵌入和审核模型。

- [[Ollama]] 聊天。

- [[Google Vertex AI Text Embeddings|Google Vertex AI]] 文本嵌入。

> [!quote]- 英文原文
> The retry support of Spring AI is a Spring Framework `RetryTemplate` (`org.springframework.core.retry.RetryTemplate`) together with a `ResponseErrorHandler` that turns HTTP error responses into exceptions. The following integrations use it, and the `spring.ai.retry` properties apply to them:
>
> - [[DeepSeek]] chat.
>
> - [[ElevenLabs]] text-to-speech.
>
> - [[Google GenAI]] chat, embedding, image, speech and transcription models.
>
> - [[Mistral AI]] chat, embedding and moderation models.
>
> - [[Ollama]] chat.
>
> - [[Google Vertex AI Text Embeddings|Google Vertex AI]] text embeddings.

Google GenAI 和 Google Vertex AI 集成通过 Google SDK 调用提供方，因此它们只使用 `RetryTemplate`，不使用 `ResponseErrorHandler`。`RetryTemplate` 只重试[[Retry#异常（Exceptions）|异常]]下列出的异常，而这些集成不会把 Google SDK 的错误转换成这些异常，所以 `RetryTemplate` 不会重试失败的 Google SDK 调用。下面关于 HTTP 状态码的属性只适用于通过 Spring 的 `RestClient` 或 `WebClient` 调用提供方的集成：DeepSeek、ElevenLabs、Mistral AI 和 Ollama。

> [!quote]- 英文原文
> The Google GenAI and Google Vertex AI integrations call the provider through the Google SDK, so they use only the `RetryTemplate` and not the `ResponseErrorHandler`. The `RetryTemplate` retries only the exceptions listed under [[Retry#异常（Exceptions）|Exceptions]], and these integrations do not translate the errors of the Google SDK into them, so the `RetryTemplate` does not retry a failed Google SDK call. The HTTP status code properties below apply only to the integrations that call the provider over Spring’s `RestClient` or `WebClient`: DeepSeek, ElevenLabs, Mistral AI and Ollama.

其他集成不使用 `spring.ai.retry` 属性：

- [[OpenAI]] 使用 OpenAI Java SDK 的重试支持。可通过 `spring.ai.openai.max-retries` 设置重试次数，默认值为 `3`；也可以按模型设置，例如 `spring.ai.openai.chat.max-retries`。

- [[Anthropic]] 使用 Anthropic Java SDK 的重试支持。可通过 `spring.ai.anthropic.max-retries` 设置重试次数。未设置时，采用 SDK 的默认值 `2`。

- [[Amazon Bedrock]] 使用 AWS SDK 的重试策略。

- [[System One]] 在 `spring.ai.systemone.retry` 下有自己的一套重试设置。

> [!quote]- 英文原文
> The other integrations do not use the `spring.ai.retry` properties:
>
> - [[OpenAI]] uses the retry support of the OpenAI Java SDK. Set the number of retries with `spring.ai.openai.max-retries`, which defaults to `3`, or per model, for example with `spring.ai.openai.chat.max-retries`.
>
> - [[Anthropic]] uses the retry support of the Anthropic Java SDK. Set the number of retries with `spring.ai.anthropic.max-retries`. When it is not set, the SDK default of `2` applies.
>
> - [[Amazon Bedrock]] uses the retry strategy of the AWS SDK.
>
> - [[System One]] has its own retry settings under `spring.ai.systemone.retry`.

## 异常（Exceptions）

`ResponseErrorHandler` 会把失败的 HTTP 调用报告为以下两种异常之一：

- `TransientAiException`：值得重试的错误。

- `NonTransientAiException`：重试也无法修复的错误，例如无效的请求。

> [!quote]- 英文原文
> The `ResponseErrorHandler` reports a failed HTTP call as one of two exceptions:
>
> - `TransientAiException` for an error that is worth retrying.
>
> - `NonTransientAiException` for an error that will not be fixed by retrying, such as an invalid request.

`RetryTemplate` 会重试以 `TransientAiException` 或 `ResourceAccessException` 失败的调用。对于 I/O 错误，例如连接被拒绝或读取超时，Spring 会抛出 `ResourceAccessException`。任何其他异常（包括 `NonTransientAiException`）都会立即终止调用。

> [!quote]- 英文原文
> The `RetryTemplate` retries a call that fails with a `TransientAiException` or a `ResourceAccessException`. Spring throws a `ResourceAccessException` for an I/O error, such as a refused connection or a read timeout. Any other exception, including a `NonTransientAiException`, ends the call at once.

## 配置属性（Configuration Properties）

`spring-ai-autoconfigure-retry` 模块使用以 `spring.ai.retry` 为前缀的属性来配置 `RetryTemplate` 和 `ResponseErrorHandler`。使用它的模型集成会在各自的页面上列出相同的属性。

> [!quote]- 英文原文
> The `spring-ai-autoconfigure-retry` module configures the `RetryTemplate` and the `ResponseErrorHandler` from properties with the `spring.ai.retry` prefix. The model integrations that use it list the same properties on their own page.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.retry.max-attempts` | 首次调用之后的最大重试次数。使用默认值时，一次调用最多进行 11 次。 | 10 |
| `spring.ai.retry.backoff.initial-interval` | 指数退避策略的初始休眠时长。 | 2 秒 |
| `spring.ai.retry.backoff.multiplier` | 退避间隔的乘数。 | 5 |
| `spring.ai.retry.backoff.max-interval` | 最大退避时长。 | 3 分钟 |
| `spring.ai.retry.on-client-errors` | 如果为 `false`，对于 `4xx` 客户端错误码抛出 `NonTransientAiException` 并且不重试。如果为 `true`，抛出 `TransientAiException` 并重试。 | false |
| `spring.ai.retry.exclude-on-http-codes` | 不应触发重试的 HTTP 状态码列表。 | 空 |
| `spring.ai.retry.on-http-codes` | 应触发重试的 HTTP 状态码列表。即使某个状态码是 `4xx`，只要它在此列表中，也会重试。 | 空 |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.retry.max-attempts` | Maximum number of retries after the first call. With the default, a call is made at most 11 times. | 10 |
> | `spring.ai.retry.backoff.initial-interval` | Initial sleep duration for the exponential backoff policy. | 2 sec. |
> | `spring.ai.retry.backoff.multiplier` | Backoff interval multiplier. | 5 |
> | `spring.ai.retry.backoff.max-interval` | Maximum backoff duration. | 3 min. |
> | `spring.ai.retry.on-client-errors` | If `false`, throw a `NonTransientAiException` and do not retry for `4xx` client error codes. If `true`, throw a `TransientAiException` and retry. | false |
> | `spring.ai.retry.exclude-on-http-codes` | List of HTTP status codes that should not trigger a retry. | empty |
> | `spring.ai.retry.on-http-codes` | List of HTTP status codes that should trigger a retry. A code in this list is retried even when it is a `4xx` code. | empty |

## 示例（Example）

若想更快放弃并减少两次尝试之间的等待时间：

> [!quote]- 英文原文
> To give up sooner and wait less between attempts:

```properties
spring.ai.retry.max-attempts=3
spring.ai.retry.backoff.initial-interval=1s
spring.ai.retry.backoff.multiplier=2
spring.ai.retry.backoff.max-interval=10s
```

## 替换 Bean（Replacing the Beans）

如果应用程序定义了自己的 `RetryTemplate` 或 `ResponseErrorHandler` bean，自动配置的对应 bean 就会退让。定义其中任一类型的 bean 即可替换默认实现，例如为了重试其他异常或以不同方式处理某些状态码：

> [!quote]- 英文原文
> The auto-configured `RetryTemplate` and `ResponseErrorHandler` beans back off when the application defines its own. Define a bean of either type to replace the default, for example to retry other exceptions or to treat some status codes differently:

```java
@Bean
RetryTemplate retryTemplate() {
    RetryPolicy retryPolicy = RetryPolicy.builder()
        .maxRetries(3)
        .includes(TransientAiException.class)
        .includes(ResourceAccessException.class)
        .delay(Duration.ofSeconds(1))
        .multiplier(2)
        .maxDelay(Duration.ofSeconds(10))
        .build();
    return new RetryTemplate(retryPolicy);
}
```

`spring.ai.retry` 属性不适用于你自己定义的 bean。在不使用 Spring Boot 构建模型时，可以把 `RetryTemplate` 传给模型的构建器，例如 `OllamaChatModel.builder().retryTemplate(…​)`。如果不提供，模型会使用 `RetryUtils.DEFAULT_RETRY_TEMPLATE`，它的默认值与上述属性相同。

> [!quote]- 英文原文
> The `spring.ai.retry` properties do not apply to a bean you define yourself. When you build a model without Spring Boot, pass a `RetryTemplate` to its builder, for example with `OllamaChatModel.builder().retryTemplate(…​)`. Without one, the model uses `RetryUtils.DEFAULT_RETRY_TEMPLATE`, which has the same defaults as the properties.

**来源**：[Retry](https://docs.spring.io/spring-ai/reference/resilience/retry.html) · Spring AI 2.1.1 · 译于 2026-12-20
