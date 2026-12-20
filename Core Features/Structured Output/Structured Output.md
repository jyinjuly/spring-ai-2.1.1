---
title: 结构化输出
source: https://docs.spring.io/spring-ai/reference/structured-output/index.html
source_title: Structured Output
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 结构化输出（Structured Output）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

大语言模型是文本输入、文本输出的系统。一旦下游代码需要根据某个字段进行路由、保存某个值或根据结果分支，这些文本就必须变成类型化的记录。**结构化输出**弥合了这一差距：模型被引导生成符合 schema 的文本，应用再将其解析回类型化对象，代码库的其余部分就可以像对待任何其他领域类型一样对待它。

> [!quote]- 英文原文
> Large language models are text-in, text-out systems. The moment downstream code needs to route on a field, persist a value, or branch on a result, that text has to become a typed record. **Structured output** bridges that gap: the model is steered to produce text conforming to a schema, and the application parses it back into a typed object the rest of the codebase can treat like any other domain type.

Spring AI 通过 `.entity(…)` 直接在 [[ChatClient|`ChatClient`]] 的链式（fluent）API 上提供结构化输出。你只需为期望的返回结构定义一个 Java 类型，其余工作由 Spring AI 完成：根据你的类型生成 JSON schema，指示模型遵循它，并把响应反序列化为你的类型。

> [!quote]- 英文原文
> Spring AI exposes structured output directly on the [[ChatClient|`ChatClient`]] fluent API through `.entity(…)`. You define a Java type for the shape you want back, and Spring AI takes care of the rest: a JSON schema is generated from your type, the model is instructed to honor it, and the response is deserialized into your type.

本页介绍高层的 `ChatClient` 用法。关于可靠性开关和底层 API，请参阅：

- [[Schema Validation and Self-Correction|Schema 校验与自我纠正]] — 检测格式错误的输出，并通过 `validateSchema()` 自动重试。

- [[Provider-Native Structured Output|提供方原生结构化输出]] — 通过 `useProviderStructuredOutput()` 在提供方 API 层面强制执行 schema。

- [[Output Converters|输出转换器]] — 底层的 `StructuredOutputConverter` API、内置转换器，以及自定义/非 JSON 转换器。

> [!quote]- 英文原文
> This page covers the high-level `ChatClient` path. For reliability switches and lower-level APIs, see:
>
> - [[Schema Validation and Self-Correction|Schema Validation & Self-Correction]] — detect malformed output and retry automatically with `validateSchema()`.
>
> - [[Provider-Native Structured Output]] — enforce the schema at the provider API level with `useProviderStructuredOutput()`.
>
> - [[Output Converters]] — the lower-level `StructuredOutputConverter` API, the built-in converters, and custom/non-JSON converters.

## 类型化响应（Typed Response）

为期望的返回结构定义一个 Java record：

> [!quote]- 英文原文
> Define a Java record for the shape you want back:

```java
record ActorsFilms(String actor, List<String> movies) {}
```

让 `ChatClient` 来填充它。不要用 `.content()` 结束调用——它返回原始文本回复——而要用 `.entity(…)` 结束调用并传入目标类型：

> [!quote]- 英文原文
> Ask `ChatClient` to populate it. Instead of finishing the call with `.content()` — which returns the raw text reply — finish with `.entity(…)` and pass your target type:

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class);
```

结果是一个类型化的 `ActorsFilms`，你可以把它传给代码的其余部分：

> [!quote]- 英文原文
> The result is a typed `ActorsFilms` you can pass to the rest of your code:

```java
films.actor();     // "Tom Hanks"
films.movies();    // ["Forrest Gump", "Cast Away", ...]
```

在幕后，Spring AI 做了三件事。schema 生成器把你的 `ActorsFilms` record 转换成了 JSON schema。包含该 schema 的格式指令被追加到提示词的用户消息中。模型返回的 JSON 答案被交给类型转换器，由它解析回你的 record。

> [!quote]- 英文原文
> Behind the scenes, Spring AI did three things. A schema generator turned your `ActorsFilms` record into a JSON schema. Format instructions with that schema were appended to the user message of the prompt. The model’s JSON answer was handed to a type converter that parsed it back into your record.

![结构化输出的基本流程](<assets/Structured Output 01.png>)

*图 1 — 结构化输出的基本流程（Structured Output Basic Flow）*

这在 Spring AI 支持的每个模型上都能工作——其中没有任何与特定提供方相关的内容。

> [!quote]- 英文原文
> This works on every model Spring AI supports — there is nothing provider-specific about it.

> [!note] 说明
> `.entity(…)` 仅适用于 `.call()`。类型化解析需要完整响应，因此在流式路径上不可用（`.stream()` 返回的是文本数据块，而不是类型化对象）。这适用于本页的每一种变体——`Class`、`ParameterizedTypeReference`、自定义转换器，无论是否启用可靠性开关。

> [!quote]- 英文原文
> `.entity(…)` is `.call()`-only. Typed parsing requires the complete response, so it is not available on the streaming path (`.stream()` returns text chunks, not typed objects). This applies to every variant on this page — `Class`, `ParameterizedTypeReference`, custom converter, with or without the reliability switches.

默认的 `.entity(…)` 调用没有任何保证。模型只是被*要求*生成与 schema 匹配的 JSON，而不是被*强制*如此。大多数时候它会遵从；有时它会返回额外的字段、遗漏必需的字段，或用说明文字把 JSON 包起来，于是解析器抛出异常。下面两个开关正是为了解决这一问题。

> [!quote]- 英文原文
> The default `.entity(…)` call has no guarantees. The model is *asked* to produce JSON matching the schema, not *forced* to. Most of the time it complies; sometimes it returns an extra field, omits a required one, or wraps the JSON in prose, and the parser throws. The two switches below address this.

## 泛型：列表、映射及其他（Generic Types: Lists, Maps, and Beyond）

`.entity(Class)` 用于具体类。对于泛型类型——`List<ActorsFilms>`、`Map<String, ActorsFilms>`——请使用 `ParameterizedTypeReference`：

> [!quote]- 英文原文
> `.entity(Class)` is for concrete classes. For generic types — `List<ActorsFilms>`, `Map<String, ActorsFilms>` — use `ParameterizedTypeReference`:

```java
List<ActorsFilms> films = chatClient.prompt()
    .user("Generate filmographies for three random actors.")
    .call()
    .entity(new ParameterizedTypeReference<List<ActorsFilms>>() {});
```

## 可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）

所有 `.entity(…)`（以及 `.responseEntity(…)`）重载都接受一个可选的 `Consumer<EntityParamSpec>`，它可启用两种相互独立、可组合的行为。

> [!quote]- 英文原文
> All `.entity(…)` (and `.responseEntity(…)`) overloads accept an optional `Consumer<EntityParamSpec>` that enables two independent, composable behaviors.

### 输出格式有误时也不失败：validateSchema()（Don’t Fail on Malformed Output: validateSchema()）

`validateSchema()` 会开启一个自我纠正的重试循环。Spring AI 根据实体的 schema 校验响应。如果校验失败，具体的错误会被追加到提示词中，并重新发起调用。默认情况下，调用最多重复 3 次，因此模型最多被调用 4 次。

> [!quote]- 英文原文
> `validateSchema()` turns on a self-correcting retry loop. Spring AI validates the response against the entity’s schema. If validation fails, the specific error is appended to the prompt and the call is re-issued. By default, the call is repeated up to 3 times, so the model is called at most 4 times.

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class, spec -> spec.validateSchema());
```

有关重试循环如何工作以及如何自定义，请参阅 [[Schema Validation and Self-Correction|Schema 校验与自我纠正]]。

> [!quote]- 英文原文
> See [[Schema Validation and Self-Correction|Schema Validation & Self-Correction]] for how the retry loop works and how to customize it.

### 更强的上游保证：useProviderStructuredOutput()（Stronger Upstream Guarantees: useProviderStructuredOutput()）

`useProviderStructuredOutput()` 把 schema 作为 API 层面的约束发送给提供方，因此由提供方的运行时来强制保证遵从，而不是依赖提示词指令。

> [!quote]- 英文原文
> `useProviderStructuredOutput()` sends the schema to the provider as an API-level constraint, so the provider’s runtime enforces conformance rather than relying on prompt instructions.

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class, spec -> spec.useProviderStructuredOutput());
```

这要求底层模型支持原生结构化输出。有关支持的提供方与限制，请参阅[[Provider-Native Structured Output|提供方原生结构化输出]]。

> [!quote]- 英文原文
> This requires the underlying model to support native structured output. See [[Provider-Native Structured Output]] for supported providers and limitations.

### 两者结合（Combining Both）

这两个开关解决的是不同的问题，并且可以自然地组合使用：

> [!quote]- 英文原文
> The two switches solve different problems and compose naturally:

```java
ActorsFilms films = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class, spec -> spec
        .useProviderStructuredOutput()
        .validateSchema());
```

`useProviderStructuredOutput()` 通过在 API 层面约束模型，最大限度地降低输出格式错误的机会。`validateSchema()` 则捕获剩余的情况——提供方的边界情况、推理模型的异常行为——并自动加以纠正。当下游代码无法容忍结构漂移时，请两者并用。

> [!quote]- 英文原文
> `useProviderStructuredOutput()` minimizes the chance of malformed output by constraining the model at the API level. `validateSchema()` catches the residual cases — provider edge cases, reasoning-model quirks — and corrects them automatically. Reach for both when downstream code cannot tolerate shape drift.

## 获取完整响应（Getting the Full Response）

`.entity(…)` 只返回解析后的对象。如果你还需要底层的 `ChatResponse`——用于获取 token 用量、可观测性元数据，或实体之外的任何内容——请使用 `.responseEntity(…)`：

> [!quote]- 英文原文
> `.entity(…)` returns only the parsed object. If you also need the underlying `ChatResponse` — for token usage, observability metadata, or anything beyond the entity — use `.responseEntity(…)`:

```java
ResponseEntity<ChatResponse, ActorsFilms> result = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .responseEntity(ActorsFilms.class);

ActorsFilms films = result.entity();
ChatResponse raw = result.response();
long totalTokens = raw.getMetadata().getUsage().getTotalTokens();
```

它与 `.entity(…)` 具有相同的重载集合——`Class`、`ParameterizedTypeReference`、自定义 `StructuredOutputConverter` 以及 `EntityParamSpec` 消费者都适用。

> [!quote]- 英文原文
> It has the same overload set as `.entity(…)` — `Class`, `ParameterizedTypeReference`, custom `StructuredOutputConverter`, and the `EntityParamSpec` consumer all apply.

## 自定义与非 JSON 输出（Custom and Non-JSON Output）

当内置的 JSON 解析不够用时——模型用 Markdown 围栏包住 JSON，或者你需要 YAML、CSV 等非 JSON 格式——请将自己的 `StructuredOutputConverter<T>` 传给 `.entity(…)`。请参阅[[Output Converters|输出转换器]]。

> [!quote]- 英文原文
> When the built-in JSON parsing is not enough — the model wraps JSON in markdown fences, or you need a non-JSON format such as YAML or CSV — pass your own `StructuredOutputConverter<T>` to `.entity(…)`. See [[Output Converters]].

## 速查表（Cheat Sheet）

| 你需要 | 使用 |
| --- | --- |
| 默认方式——在所有提供方上都可用 | `.entity(Type.class)` |
| `List<T>`、`Map<K,V>` 等泛型类型 | `.entity(new ParameterizedTypeReference<…>() {})` |
| 输出格式有误时不失败 | `.entity(Type.class, spec → spec.validateSchema())` |
| 来自提供方的更强上游保证 | `.entity(Type.class, spec → spec.useProviderStructuredOutput())` |
| 两者并用——请求约束 + 响应重试 | `.entity(Type.class, spec → spec.useProviderStructuredOutput().validateSchema())` |
| 在实体之外同时获取 token 用量 / 元数据 | `.responseEntity(…)`（相同的重载） |
| 模型用 Markdown 围栏包住 JSON，或使用非 JSON 格式 | 实现 [[Output Converters]] 并将其传给 `.entity(…)` |
| 流式响应 | 不支持——`.entity(…)` 仅适用于 `.call()`；`.stream()` 返回文本数据块，而不是类型化对象 |

> [!quote]- 英文原文
> | You need | Use |
> | --- | --- |
> | Default — works on every provider | `.entity(Type.class)` |
> | Generic types like `List<T>`, `Map<K,V>` | `.entity(new ParameterizedTypeReference<…>() {})` |
> | Don’t fail on malformed output | `.entity(Type.class, spec → spec.validateSchema())` |
> | Stronger upstream guarantees from the provider | `.entity(Type.class, spec → spec.useProviderStructuredOutput())` |
> | Both — request constraint + response retry | `.entity(Type.class, spec → spec.useProviderStructuredOutput().validateSchema())` |
> | Token usage / metadata alongside the entity | `.responseEntity(…)` (same overloads) |
> | Model wraps JSON in markdown fences, or non-JSON format | Implement [[Output Converters]] and pass it to `.entity(…)` |
> | Streaming responses | Not supported — `.entity(…)` is `.call()`-only; `.stream()` returns text chunks, not typed objects |

> [!tip] 提示
> 结构化输出是尽最大努力把模型输出转换为结构化类型。并不保证模型一定会返回所请求的结构。当正确性至关重要时，请使用 `validateSchema()` 和/或 `useProviderStructuredOutput()`。

> [!quote]- 英文原文
> Structured output is a best effort to convert the model output into a structured type. The model is not guaranteed to return the requested structure. Use `validateSchema()` and/or `useProviderStructuredOutput()` when correctness matters.

> [!note] 说明
> `StructuredOutputConverter` 不会用于 LLM [[Tool Calling|工具调用]]，因为该功能默认就天然提供结构化输出。

> [!quote]- 英文原文
> The `StructuredOutputConverter` is not used for LLM [[Tool Calling]], as this feature inherently provides structured outputs by default.

**来源**：[Structured Output](https://docs.spring.io/spring-ai/reference/structured-output/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
