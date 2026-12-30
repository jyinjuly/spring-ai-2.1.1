---
title: 提供方原生结构化输出
source: https://docs.spring.io/spring-ai/reference/structured-output/native.html
source_title: Provider-Native Structured Output
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 提供方原生结构化输出（Provider-Native Structured Output）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

默认情况下，[[Structured Output|`.entity(…)`]] 会把 JSON schema 作为文本指令追加到提示词中。这是一种*响应侧*方法：要求模型遵守指令，随后再解析响应。

> [!quote]- 英文原文
> By default, [[Structured Output|`.entity(…)`]] appends the JSON schema to the prompt as text instructions. That is a *response-side* approach: the model is asked to comply, and the response is parsed afterward.

与之互补的是*请求侧*约束：在 API 层面告诉模型提供方，响应必须符合某个 schema。大多数现代提供方都支持这种方式（OpenAI 的 Structured Outputs、Anthropic 的结构化输出扩展、Gemini 的 `responseSchema`、Mistral 的 `response_format`）。

> [!quote]- 英文原文
> The complementary approach is a *request-side* constraint: tell the model’s provider, at the API level, that the response must conform to a schema. Most modern providers support this (OpenAI’s Structured Outputs, Anthropic’s structured output extension, Gemini’s `responseSchema`, Mistral’s `response_format`).

Spring AI 通过在 `EntityParamSpec` consumer 上提供一个开关，以可移植的方式暴露这一能力：

> [!quote]- 英文原文
> Spring AI exposes it portably with a switch on the `EntityParamSpec` consumer:

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class, spec -> spec.useProviderStructuredOutput());
```

在传输层面会发生以下变化：

- 用户消息不再携带 JSON 格式指令（更简洁，token 更少）。

- schema 会作为 API 层字段发送给提供方。

- 提供方的运行时会强制执行一致性——无效响应根本无法生成。

> [!quote]- 英文原文
> What changes at the wire level:
>
> - The user message no longer carries a JSON format instruction (cleaner, fewer tokens).
>
> - The schema is sent to the provider as an API-level field.
>
> - The provider’s runtime enforces conformance — invalid responses cannot be emitted at all.

这样做带来以下好处：

- **更高的可靠性**：模型保证输出符合 schema。

- **更简洁的提示词**：无需追加格式指令。

- **更好的性能**：模型可以在内部针对结构化输出进行优化。

> [!quote]- 英文原文
> This provides:
>
> - **Higher reliability**: the model guarantees output conforming to the schema.
>
> - **Cleaner prompts**: no need to append format instructions.
>
> - **Better performance**: models can optimize for structured output internally.

## Spring AI 如何检测支持（How Spring AI Detects Support）

Spring AI 通过检查模型的聊天选项是否实现了 `StructuredOutputChatOptions` 接口来检测原生支持。如果不支持，该标志会被静默忽略，调用会回退到基于提示词的默认方式。

> [!quote]- 英文原文
> Spring AI detects native support by checking whether the model’s chat options implement the `StructuredOutputChatOptions` interface. If not, the flag is silently ignored and the call falls back to the prompt-based default.

## 支持的模型（Supported Models）

截至 Spring AI 2.1，以下提供方支持原生结构化输出。无论接入的是哪一个提供方，同一个 `.useProviderStructuredOutput()` 调用都能工作：

- **OpenAI**：支持 JSON Schema 的 GPT-4o 及更高版本模型，同时可通过 Chat Completions API 和 [[Responses API]] 使用。

- **Anthropic**：Claude 3.5 Sonnet 及更高版本模型。

- **Amazon Bedrock Converse**：通过 Converse API 支持结构化输出的模型（参见 [[Converse (Chat)#结构化输出（Structured Output）|Bedrock Converse 结构化输出]]）。

- **Google GenAI**：Gemini 1.5 Pro 及更高版本模型。

- **Mistral AI**：支持 JSON Schema 的 Mistral Small 及更高版本模型。

- **Ollama**：支持 JSON Schema 的模型（视模型而定；参见[[Provider-Native Structured Output#已知限制（Known Limitations）|已知限制]]）。

- **Quixotic AI Jinfer**：所有聊天模型。schema 会被编译为文法，并在 token 采样过程中强制执行（参见 [[Quixotic AI Jinfer (Community) Chat#结构化输出（Structured Output）|jinfer 结构化输出]]）。

> [!quote]- 英文原文
> The following providers support native structured output as of Spring AI 2.1. The same `.useProviderStructuredOutput()` call works regardless of which is wired in:
>
> - **OpenAI**: GPT-4o and later models with JSON Schema support, through both the Chat Completions API and the [[Responses API]].
>
> - **Anthropic**: Claude 3.5 Sonnet and later models.
>
> - **Amazon Bedrock Converse**: models that support structured output through the Converse API (see [[Converse (Chat)#结构化输出（Structured Output）|Bedrock Converse Structured Output]]).
>
> - **Google GenAI**: Gemini 1.5 Pro and later models.
>
> - **Mistral AI**: Mistral Small and later models with JSON Schema support.
>
> - **Ollama**: models with JSON Schema support (model-specific; see [[Provider-Native Structured Output#已知限制（Known Limitations）|Known Limitations]]).
>
> - **Quixotic AI Jinfer**: all chat models. The schema is compiled to a grammar and enforced during token sampling (see [[Quixotic AI Jinfer (Community) Chat#结构化输出（Structured Output）|jinfer Structured Output]]).

## 为什么默认关闭（Why It’s Off by Default）

兼容性。较旧或不支持该功能的模型会拒绝这种请求，而基于提示词的默认方式在任何地方都能工作。

> [!quote]- 英文原文
> Compatibility. Older or non-supporting models would reject the request, and the prompt-based default works everywhere.

> [!warning] 注意
> 原生结构化输出**默认不启用**，因为不同模型和提供方之间的支持差异很大。只有当你需要它提供的更强 API 层 schema 强制时，才应启用它，并且务必用你具体的模型版本进行测试。

> [!quote]- 英文原文
> Native structured output is **not enabled by default** because support varies significantly across models and providers. Enable it only when you need the stronger API-level schema enforcement it provides, and always test with your specific model version.

## 已知限制（Known Limitations）

即使在宣称支持该功能的提供方上，原生结构化输出的支持也往往是*部分的*——可接受的 JSON Schema 范围各不相同。`$ref`、深层嵌套数组、`allOf`/`anyOf`/`oneOf`、正则模式和递归类型都是常见的限制。由此可能造成的结构漂移，正是 [[Schema Validation and Self-Correction|`validateSchema()`]] 所擅长捕获的问题。

> [!quote]- 英文原文
> Even on providers that advertise the feature, native structured output support is often *partial* — the accepted JSON Schema surface varies. `$ref`, deeply nested arrays, `allOf`/`anyOf`/`oneOf`, regex patterns, and recursive types are common limitations. The shape drift this can cause is exactly what [[Schema Validation and Self-Correction|`validateSchema()`]] is good at catching.

### Ollama：模型特定的不稳定性（Ollama: Model-Specific Instability）

并非所有 Ollama 模型都能可靠遵守结构化输出的 schema 约束。尤其是带有内置推理或“思考”模式的模型（例如 `qwen3:8b`、`qwen3.5:9b`，以及其他较新的 Qwen 变体），可能会把内部推理过程作为纯文本而不是结构化 JSON 返回，从而导致 `BeanOutputConverter` 中出现如下反序列化错误：

> [!quote]- 英文原文
> Not all Ollama models reliably honor the structured output schema constraint. In particular, models with a built-in reasoning or "thinking" mode (for example `qwen3:8b`, `qwen3.5:9b`, and other newer Qwen variants) may return their internal reasoning trace as plain text rather than structured JSON, causing a deserialization error in `BeanOutputConverter` such as:

```
StreamReadException: Unrecognized token 'The': was expecting (JSON String, Number, Array, Object or token 'null', 'true' or 'false')
```

如果在 Ollama 上遇到这种情况，请尝试换一个模型（例如 `llama3.1:latest`），或者回退到默认的基于提示词的方式。你也可以将 `useProviderStructuredOutput()` 与 `validateSchema()` 结合使用，让格式错误的响应自动重试：

> [!quote]- 英文原文
> If you encounter this with Ollama, try a different model (for example `llama3.1:latest`) or fall back to the default prompt-based approach. You can also combine `useProviderStructuredOutput()` with `validateSchema()` so that malformed responses are automatically retried:

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class, spec -> spec
        .useProviderStructuredOutput()
        .validateSchema());
```

### OpenAI：不支持顶层数组（OpenAI: No Top-Level Array Support）

OpenAI Structured Outputs API 不接受顶层 JSON 数组作为响应 schema（参见 [OpenAI 社区讨论](https://community.openai.com/t/support-top-level-array-in-json-schema/896048)）。在启用原生结构化输出的情况下请求 `List<T>` 会导致 API 错误。

> [!quote]- 英文原文
> The OpenAI Structured Outputs API does not accept a top-level JSON array as the response schema (see the [OpenAI community discussion](https://community.openai.com/t/support-top-level-array-in-json-schema/896048)). Requesting a `List<T>` with native structured output enabled will result in an API error.

```java
// Does NOT work with OpenAI native structured output:
List<ActorsFilms> films = chatClient.prompt()
    .user("Generate filmographies for Tom Hanks and Bill Murray.")
    .call()
    .entity(new ParameterizedTypeReference<List<ActorsFilms>>() {},
            spec -> spec.useProviderStructuredOutput()); // fails with OpenAI
```

请改用以下备选方案之一：

> [!quote]- 英文原文
> Use one of these alternatives instead:

```java
// Option 1: wrap the list in a container record
record FilmographyList(List<ActorsFilms> films) {}

FilmographyList result = chatClient.prompt()
    .user("Generate filmographies for Tom Hanks and Bill Murray.")
    .call()
    .entity(FilmographyList.class, spec -> spec.useProviderStructuredOutput());
List<ActorsFilms> films = result.films();

// Option 2: use the default prompt-based approach (no native output required)
List<ActorsFilms> films = chatClient.prompt()
    .user("Generate filmographies for Tom Hanks and Bill Murray.")
    .call()
    .entity(new ParameterizedTypeReference<List<ActorsFilms>>() {});
```

基于提示词的默认流程没有这一限制——不使用 `useProviderStructuredOutput()` 时，顶层数组完全可以正常工作。

> [!quote]- 英文原文
> The default prompt-based flow has no such restriction — top-level arrays work fine without `useProviderStructuredOutput()`.

## 全局启用（Enabling Globally）

`useProviderStructuredOutput()` 是单次调用的开关。要为 `ChatClient` 上的每一次调用启用原生结构化输出，可以设置 `AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT` advisor 参数——既可以作为 builder 上的默认值，也可以按请求设置：

> [!quote]- 英文原文
> `useProviderStructuredOutput()` is a per-call switch. To enable native structured output for every call on a `ChatClient`, set the `AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT` advisor parameter — as a default on the builder, or per request:

```java
// Per request
ActorsFilms films = chatClient.prompt()
    .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class);

// Globally on the builder
@Bean
ChatClient chatClient(ChatClient.Builder builder) {
    return builder
        .defaultAdvisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
        .build();
}
```

## 提供方内置的 JSON 模式（Provider Built-in JSON Mode）

与 `useProviderStructuredOutput()` 无关，一些 AI 模型提供了专门的配置选项，可直接生成结构化（通常是 JSON）输出：

- [[OpenAI Chat#结构化输出（Structured Outputs）|OpenAI Structured Outputs]] 可以确保模型生成的响应严格符合你提供的 JSON Schema。可以在 `JSON_OBJECT`（有效 JSON）与附带所提供 schema 的 `JSON_SCHEMA` 之间选择（`spring.ai.openai.chat.response-format` 选项）。

- [[Ollama Chat|Ollama]] 提供 `spring.ai.ollama.chat.format` 选项来指定响应格式：`json` 表示任意 JSON 结构，也可以是一个响应必须遵循的 JSON schema。

- [[Quixotic AI Jinfer (Community) Chat#结构化输出（Structured Output）|Quixotic AI Jinfer]] 提供 `JinferChatOptions.grammar(…)` 选项，可将回复约束为任意的 [GBNF 文法](https://github.com/ggml-org/llama.cpp/blob/master/grammars/README.md)。

- [[Mistral AI Chat|Mistral AI]] 提供 `spring.ai.mistralai.chat.response-format` 选项。将其设为 `{ "type": "json_object" }` 可启用 JSON 模式；将其设为 `{ "type": "json_schema" }` 并提供 schema，可启用与你的 schema 匹配的原生结构化输出。

> [!quote]- 英文原文
> Independently of `useProviderStructuredOutput()`, some AI models expose dedicated configuration options to generate structured (usually JSON) output directly:
>
> - [[OpenAI Chat#结构化输出（Structured Outputs）|OpenAI Structured Outputs]] can ensure the model generates responses conforming strictly to your provided JSON Schema. Choose between `JSON_OBJECT` (valid JSON) or `JSON_SCHEMA` with a supplied schema (`spring.ai.openai.chat.response-format` option).
>
> - [[Ollama Chat|Ollama]] provides a `spring.ai.ollama.chat.format` option to specify the response format: `json` for any JSON structure, or a JSON schema that the response must follow.
>
> - [[Quixotic AI Jinfer (Community) Chat#结构化输出（Structured Output）|Quixotic AI Jinfer]] provides a `JinferChatOptions.grammar(…)` option that constrains the reply to an arbitrary [GBNF grammar](https://github.com/ggml-org/llama.cpp/blob/master/grammars/README.md).
>
> - [[Mistral AI Chat|Mistral AI]] provides a `spring.ai.mistralai.chat.response-format` option. Setting it to `{ "type": "json_object" }` enables JSON mode; setting it to `{ "type": "json_schema" }` with a supplied schema enables native structured output that matches your schema.

**来源**：[Provider-Native Structured Output](https://docs.spring.io/spring-ai/reference/structured-output/native.html) · Spring AI 2.1.1 · 译于 2026-12-20
