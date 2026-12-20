---
title: Schema 校验与自我纠正
source: https://docs.spring.io/spring-ai/reference/structured-output/validation.html
source_title: Schema Validation & Self-Correction
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Schema 校验与自我纠正（Schema Validation & Self-Correction）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

默认的 [[Structured Output|`.entity(…)`]] 调用只是*请求*模型生成符合 schema 的 JSON，而无法*强制*它这样做。当模型返回多余字段、遗漏必需字段，或用散文把 JSON 包裹起来时，解析器就会抛出异常。

> [!quote]- 英文原文
> The default [[Structured Output|`.entity(…)`]] call *asks* the model to produce JSON matching the schema but cannot *force* it. When the model returns an extra field, omits a required one, or wraps the JSON in prose, the parser throws.

处理格式错误输出的最简单方法是检测到它并重试。Spring AI 通过在 `EntityParamSpec` consumer 上提供一个开关来自动完成这件事：

> [!quote]- 英文原文
> The simplest way to handle malformed output is to detect it and retry. Spring AI does this automatically with a single switch on the `EntityParamSpec` consumer:

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class, spec -> spec.validateSchema());
```

## 自我纠正循环如何工作（How the Self-Correcting Loop Works）

`spec → spec.validateSchema()` consumer 会启动一个自我纠正的重试循环：

1. 模型作出响应。

2. Spring AI 按照目标类型的 JSON schema 校验响应。

3. 如果校验通过，你就会取回类型化的记录。

4. 如果校验失败，校验错误（例如“缺少必需字段 `actor`”“期望 `array`，实际得到 `string`”）会被追加到用户提示词中，并重新发起调用。默认情况下，调用最多重复 3 次，因此模型最多被调用 4 次。

> [!quote]- 英文原文
> The `spec → spec.validateSchema()` consumer turns on a self-correcting retry loop:
>
> 1. The model responds.
>
> 2. Spring AI validates the response against the JSON schema for the target type.
>
> 3. If validation passes, you get your typed record back.
>
> 4. If it fails, the validation error (for example, "missing required field `actor`", "expected `array`, got `string`") is appended to the user prompt, and the call is re-issued. By default, the call is repeated up to 3 times, so the model is called at most 4 times.

模型在每次重试时都会看到*具体的*错误，因此第二次尝试不是盲目的重试：模型知道错在哪里，并且能够加以纠正。

> [!quote]- 英文原文
> The model sees the *specific* error on each retry, so the second attempt is not a blind re-try: the model knows what was wrong and can correct it.

![结构化输出自我纠正循环](<assets/Schema Validation and Self-Correction 01.png>)

*图 1 — 结构化输出自我纠正循环（Structured Output Self-Correction Loop）*

这由 `StructuredOutputValidationAdvisor` 提供支持，它是一个[[Recursive Advisors|递归 advisor]]，会在你调用 `validateSchema()` 时自动注册。你无需接入任何东西；这个开关就是全部配置。

> [!quote]- 英文原文
> This is powered by `StructuredOutputValidationAdvisor`, a [[Recursive Advisors|recursive advisor]] that is auto-registered when you call `validateSchema()`. You do not have to wire anything; the switch is the entire configuration.

> [!note] 说明
> 当 `validateSchema()` 启用时，不支持流式输出。该 advisor 需要完整的响应才能进行校验。

> [!quote]- 英文原文
> Streaming is not supported when `validateSchema()` is active. The advisor needs the complete response to validate it.

## 自定义 advisor（Customizing the Advisor）

`StructuredOutputValidationAdvisor` 在首次调用之后默认重试 **3 次**，并使用 Spring AI 默认的 `JsonMapper`。如需自定义——例如更多尝试次数、预先提供的 schema 或不同的 mapper——请构建你自己的实例并将其注册到 `ChatClient` 上。

> [!quote]- 英文原文
> `StructuredOutputValidationAdvisor` defaults to **3 repeat attempts** after the first call and uses Spring AI’s default `JsonMapper`. To customize — for example, more attempts, a pre-supplied schema, or a different mapper — build your own instance and register it on the `ChatClient`.

显式注册的 advisor 并不会取代 `validateSchema()` 添加的那个：两者同时存在时，会运行两个校验器，各自拥有自己的重试次数。请**改为**注册你自己的 advisor，而不要调用 `validateSchema()`，并在调用 `entity(…)` 时不带它。

> [!quote]- 英文原文
> An explicitly registered advisor does not replace the one that `validateSchema()` adds: with both, two validators run, each with its own repeat attempts. Register your own advisor **instead of** calling `validateSchema()`, and call `entity(…)` without it.

默认 advisor 会校验通过该 `ChatClient` 发出的每一次调用，包括并不请求该类型的调用，例如 `content()`。只有在专门用于该类型的 `ChatClient` 上，才像下面这个示例那样用 `defaultAdvisors(…)` 注册它。否则，请通过 `.advisors(validationAdvisor)` 将它添加到单次调用中。

> [!quote]- 英文原文
> A default advisor validates every call made through the `ChatClient`, including calls that do not ask for this type, such as `content()`. Register it with `defaultAdvisors(…)` only on a `ChatClient` that is used for this type alone, as in the following example. Otherwise, add it to a single call with `.advisors(validationAdvisor)`.

```java
var validationAdvisor = StructuredOutputValidationAdvisor.builder()
    .outputType(ActorsFilms.class)
    .maxRepeatAttempts(5)
    .build();

ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(validationAdvisor)
    .build();
```

该 advisor 可以通过 `outputType`（自动派生 schema）或 `outputJsonSchema`（预先提供的 schema 字符串）进行配置；这两个选项互斥。

> [!quote]- 英文原文
> The advisor can be configured via `outputType` (schema derived automatically) or `outputJsonSchema` (a pre-supplied schema string); the two options are mutually exclusive.

```java
var validationAdvisor = StructuredOutputValidationAdvisor.builder()
    .outputJsonSchema(myConverter.getJsonSchema())
    .build();
```

关键行为：

- 根据期望的输出类型派生 JSON schema，或接受预先提供的 schema 字符串。

- 使用 JSON Schema `DRAFT_2020_12` 按照 schema 校验 LLM 响应。

- 校验失败时重试调用（默认最多重复 3 次，因此最多调用 4 次）。

- 重试时把校验错误消息附加到提示词中，帮助模型自我纠正。

- 对于并非模型输出本身的响应——工具调用，以及 guardrail advisor 的拒绝——不进行校验，也不再尝试，而是原样返回。guardrail 用 `GuardrailRefusal.FINISH_REASON` 结束原因来标记它的拒绝。随后 `entity(…)` 会抛出携带该拒绝的 `GuardrailRefusalException`，而不是在转换时失败。

- 不会重试被安全过滤器或模型拒绝所终止的响应，因为响应无效的原因并不是校验错误（参见[[Responses and Streaming#结束原因类别（Finish Reason Categories）|结束原因类别]]）。

- 在每次校验尝试中累计 token 用量，因此返回的 `ChatResponse` 报告的是所有重试的累计用量，而不仅仅是最后一次尝试（参见[[Response Metadata and Token Usage#多步骤流程中的累计用量（Cumulative Usage Across Multi-Step Flows）|多步流程中的累计用量]]）。

- 可选地支持自定义 `JsonMapper`。

> [!quote]- 英文原文
> Key behaviors:
>
> - Derives a JSON schema from the expected output type, or accepts a pre-supplied schema string.
>
> - Validates the LLM response against the schema using JSON Schema `DRAFT_2020_12`.
>
> - Retries the call when validation fails (default: up to 3 repeats, so at most 4 calls).
>
> - Augments the prompt with the validation error message on retry attempts to help the model self-correct.
>
> - Returns a response that is not the model’s output as it is, without validation or another attempt: a tool call, and the refusal of a guardrail advisor. A guardrail marks its refusal with the `GuardrailRefusal.FINISH_REASON` finish reason. `entity(…)` then throws a `GuardrailRefusalException` that carries the refusal, instead of failing to convert it.
>
> - Does not retry a response that a safety filter or a refusal of the model stopped, as the validation error is not why it is invalid (see [[Responses and Streaming#结束原因类别（Finish Reason Categories）|Finish Reason Categories]]).
>
> - Accumulates token usage across every validation attempt, so the returned `ChatResponse` reports the cumulative usage of all retries rather than only the final attempt (see [[Response Metadata and Token Usage#多步骤流程中的累计用量（Cumulative Usage Across Multi-Step Flows）|Cumulative Usage Across Multi-Step Flows]]).
>
> - Optionally supports a custom `JsonMapper`.

有关该 advisor 背后的递归 advisor 机制，请参见 [[Recursive Advisors#结构化输出校验 advisor（StructuredOutputValidationAdvisor）|`StructuredOutputValidationAdvisor`]]。

> [!quote]- 英文原文
> For details on the recursive-advisor mechanics behind this advisor, see [[Recursive Advisors#结构化输出校验 advisor（StructuredOutputValidationAdvisor）|`StructuredOutputValidationAdvisor`]].

## 与提供方原生输出结合（Combining with Provider-Native Output）

`validateSchema()` 是*响应侧*的安全网——它在事后捕获不良输出并重试。[[Provider-Native Structured Output|`useProviderStructuredOutput()`]] 是与之互补的*请求侧*约束。两者自然地组合在一起：

> [!quote]- 英文原文
> `validateSchema()` is a *response-side* safety net — it catches bad output after the fact and retries. [[Provider-Native Structured Output|`useProviderStructuredOutput()`]] is a complementary *request-side* constraint. The two compose naturally:

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class, spec -> spec
        .useProviderStructuredOutput()
        .validateSchema());
```

这对于原生强制只是部分有效的提供方边界情况尤其有用——例如，Ollama 推理模型可能会输出纯文本的推理过程而不是 JSON。参见[[Provider-Native Structured Output#已知限制（Known Limitations）|已知限制]]。

> [!quote]- 英文原文
> This is especially useful for provider edge cases where native enforcement is only partial — for example, Ollama reasoning models that may emit a plain-text reasoning trace instead of JSON. See [[Provider-Native Structured Output#已知限制（Known Limitations）|Known Limitations]].

**来源**：[Schema Validation & Self-Correction](https://docs.spring.io/spring-ai/reference/structured-output/validation.html) · Spring AI 2.1.1 · 译于 2026-12-20
