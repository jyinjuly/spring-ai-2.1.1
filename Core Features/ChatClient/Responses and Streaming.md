---
title: 响应与流式传输
source: https://docs.spring.io/spring-ai/reference/chatclient/responses.html
source_title: Responses and Streaming
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 响应与流式传输（Responses and Streaming）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## ChatClient 响应（ChatClient Responses）

`ChatClient` API 提供了多种使用流畅 API 格式化 AI 模型响应的方法。

> [!quote]- 英文原文
> The `ChatClient` API offers several ways to format the response from the AI Model using the fluent API.

### 返回 ChatResponse（Returning a ChatResponse）

AI 模型的响应是一个由 [[Chat Models#聊天响应（ChatResponse）|`ChatResponse`]] 类型定义的丰富结构。它包含关于响应如何生成的元数据，还可以包含多个响应，称为[[Chat Models#生成结果（Generation）|生成结果（Generation）]]，每个都有自己的元数据。元数据包含用于生成响应的 token 数量（每个 token 大约相当于一个单词的 3/4）。这些信息很重要，因为托管的 AI 模型根据每次请求所用的 token 数量收费。

> [!quote]- 英文原文
> The response from the AI model is a rich structure defined by the type [[Chat Models#聊天响应（ChatResponse）|`ChatResponse`]]. It includes metadata about how the response was generated and can also contain multiple responses, known as [[Chat Models#生成结果（Generation）|Generation]]s, each with its own metadata. The metadata includes the number of tokens (each token is approximately 3/4 of a word) used to create the response. This information is important because hosted AI models charge based on the number of tokens used per request.

下面的示例在 `call()` 方法之后调用 `chatResponse()`，返回一个包含元数据的 `ChatResponse` 对象。

> [!quote]- 英文原文
> An example to return the `ChatResponse` object that contains the metadata is shown below by invoking `chatResponse()` after the `call()` method.

```java
ChatResponse chatResponse = chatClient.prompt()
    .user("Tell me a joke")
    .call()
    .chatResponse();
```

#### 结束原因类别（Finish Reason Categories）

每个 `Generation` 都会报告模型停止的原因，所用名称是该提供方自己的名称：`stop`、`end_turn`、`STOP`、`content_filter`、`refusal`、`SAFETY` 等。`getFinishReason()` 返回该原始名称。`getFinishReasonCategory()` 将其映射到对所有提供方都一致的 `FinishReasonCategory`：

| 类别 | 含义 |
| --- | --- |
| `COMPLETED` | 模型完成了回答。 |
| `TRUNCATED` | 长度或 token 限制截断了回答。 |
| `TOOL_CALL` | 模型请求调用一个工具。 |
| `FILTERED` | 安全过滤器终止了回答，或模型拒绝回答。 |
| `OTHER` | 提供方之间没有共同含义的原因，或 Spring AI 无法识别的原因。 |
| `UNSPECIFIED` | 提供方没有给出原因。 |

> [!quote]- 英文原文
> Each `Generation` reports why the model stopped, under the name its provider uses: `stop`, `end_turn`, `STOP`, `content_filter`, `refusal`, `SAFETY` and so on. `getFinishReason()` returns that raw name. `getFinishReasonCategory()` maps it onto a `FinishReasonCategory` that is the same for every provider:
>
> | Category | Meaning |
> | --- | --- |
> | `COMPLETED` | The model finished its answer. |
> | `TRUNCATED` | A length or token limit cut the answer short. |
> | `TOOL_CALL` | The model asked for a tool to be called. |
> | `FILTERED` | A safety filter stopped the answer, or the model refused to answer. |
> | `OTHER` | A reason with no meaning that providers share, or one that Spring AI does not know. |
> | `UNSPECIFIED` | The provider gave no reason. |

类别与原始结束原因一起读取：

> [!quote]- 英文原文
> The category is read next to the raw finish reason:

```java
ChatResponse chatResponse = chatClient.prompt()
    .user("Tell me a joke")
    .call()
    .chatResponse();

ChatGenerationMetadata metadata = chatResponse.getResult().getMetadata();
if (metadata.getFinishReasonCategory() == FinishReasonCategory.FILTERED) {
    // A safety filter stopped the answer, or the model refused to answer.
    String reason = metadata.getFinishReason();
}
```

`ChatResponse.hasFinishReasonCategory(…​)` 用于判断响应中是否有任何一次生成以某个类别结束。

> [!quote]- 英文原文
> `ChatResponse.hasFinishReasonCategory(…​)` tells whether any generation of the response finished in a category.

每个聊天模型都会对自己的结束原因进行分类，因为它知道其提供方名称的含义，并能看到完整的提供方响应。这也涵盖了仅凭结束原因无法判断的停止情形：

- OpenAI 用一个单独的字段报告模型拒绝回答，同时给出普通的 `stop`。该生成结果被归为 `FILTERED`，拒绝信息位于消息的 `refusal` 元数据中。

- Gemini 和 Ollama 在模型请求工具时报告普通的停止。该生成结果被归为 `TOOL_CALL`。

> [!quote]- 英文原文
> Each chat model classifies its own finish reasons, as it knows what the names of its provider mean and sees the whole provider response. This also covers a stop that the finish reason alone does not tell:
>
> - OpenAI reports a refusal of the model in a field of its own, with an ordinary `stop`. The generation is `FILTERED`, and the refusal is in the `refusal` metadata of the message.
>
> - Gemini and Ollama report an ordinary stop when the model asks for a tool. The generation is `TOOL_CALL`.

自定义 `ChatModel` 通过 `ChatGenerationMetadata.builder().finishReasonCategory(…​)` 设置类别。对于不带类别的生成结果，会根据原始结束原因的常见名称（如 `stop`、`length` 和 `content_filter`）推导出类别。

> [!quote]- 英文原文
> A custom `ChatModel` sets the category with `ChatGenerationMetadata.builder().finishReasonCategory(…​)`. For a generation that carries no category, it is derived from the raw finish reason by its common names, such as `stop`, `length` and `content_filter`.

在流上，每个数据块按其自身包含的内容进行分类。因此，提供方分散在多个数据块中的停止——例如 OpenAI 的拒绝，或 Gemini 的工具调用后跟一个带结束原因的数据块——既不是最后一个数据块的类别，也不是聚合响应的类别。

> [!quote]- 英文原文
> On a stream, each chunk is classified by what that chunk holds. A stop that the provider spreads over several chunks, such as a refusal of OpenAI or a tool call of Gemini that is followed by a chunk with the finish reason, is therefore not the category of the last chunk, nor of the aggregated response.

### 返回实体（Returning an Entity）

你常常希望返回一个由返回的 `String` 映射而来的实体类。`entity()` 方法提供了这一功能。

> [!quote]- 英文原文
> You often want to return an entity class that is mapped from the returned `String`. The `entity()` method provides this functionality.

例如，给定下面的 Java record：

> [!quote]- 英文原文
> For example, given the Java record:

```java
record ActorFilms(String actor, List<String> movies) {}
```

如下所示，你可以使用 `entity()` 方法轻松地将 AI 模型的输出映射到此 record：

> [!quote]- 英文原文
> You can easily map the AI model’s output to this record using the `entity()` method, as shown below:

```java
ActorFilms actorFilms = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorFilms.class);
```

还有一个重载的 `entity` 方法，其签名为 `entity(ParameterizedTypeReference<T> type)`，可用于指定泛型 `List` 等类型：

> [!quote]- 英文原文
> There is also an overloaded `entity` method with the signature `entity(ParameterizedTypeReference<T> type)` that lets you specify types such as generic Lists:

```java
List<ActorFilms> actorFilms = chatClient.prompt()
    .user("Generate the filmography of 5 movies for Tom Hanks and Bill Murray.")
    .call()
    .entity(new ParameterizedTypeReference<List<ActorFilms>>() {});
```

#### 可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）

所有 `entity()` 重载都接受一个可选的 `Consumer<EntityParamSpec>`，它启用两种相互独立、可组合的行为：

- `validateSchema()` — 根据实体 schema 校验 JSON 响应，并在失败时自动重试并附带错误反馈。

- `useProviderStructuredOutput()` — 将 schema 作为 API 级约束发送给提供方，而不是放在提示词文本中。

> [!quote]- 英文原文
> All `entity()` overloads accept an optional `Consumer<EntityParamSpec>` that enables two independent, composable behaviors:
>
> - `validateSchema()` — validate the JSON response against the entity schema and automatically retry with error feedback on failure.
>
> - `useProviderStructuredOutput()` — send the schema to the provider as an API-level constraint instead of prompt text.

```java
ActorFilms actorFilms = chatClient.prompt()
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorFilms.class, spec -> spec
        .useProviderStructuredOutput()
        .validateSchema());
```

有关这些开关、支持的提供方、限制以及底层转换器 API 的完整细节，请参阅[[Structured Output|结构化输出]]参考文档。

> [!quote]- 英文原文
> For full details on these switches, supported providers, limitations, and the lower-level converter API, see the [[Structured Output]] reference.

#### 当安全过滤器终止响应时（When a Safety Filter Stops the Response）

被安全过滤器终止的响应，或模型在其中拒绝回答的响应，通常是空的、被截断的，或者是用直白语言表达的拒绝。它不是所请求的实体，解析它只会得到一个无法说明原因的错误。当 `entity()` 所转换的生成结果以 `FILTERED` [[Responses and Streaming#结束原因类别（Finish Reason Categories）|类别]]结束，并且其文本为空或无法转换时，`entity()` 会抛出 `ContentFilteredException`：

> [!quote]- 英文原文
> A response that a safety filter stopped, or in which the model refused to answer, is usually empty, cut short, or a refusal in plain words. It is not the entity that was asked for, and parsing it would fail with an error that does not tell why. When the generation that `entity()` converts finished in the `FILTERED` [[Responses and Streaming#结束原因类别（Finish Reason Categories）|category]], and its text is empty or cannot be converted, `entity()` throws a `ContentFilteredException`:

```java
try {
    ActorFilms actorFilms = chatClient.prompt()
        .user("Generate the filmography for a random actor.")
        .call()
        .entity(ActorFilms.class);
}
catch (ContentFilteredException ex) {
    String reason = ex.getFinishReason(); // as the provider named it, for example "content_filter"
    String text = ex.getText();           // what the provider returned, possibly empty
}
```

解析错误（如果存在）是该异常的原因。如果被过滤的响应仍然能够转换，则照常作为实体返回。

> [!quote]- 英文原文
> The parsing error, if there was one, is the cause of the exception. A filtered response that converts all the same is returned as an entity.

护栏 advisor 的拒绝也以相同的方式报告，抛出的是 `GuardrailRefusalException`，它是 `ContentFilteredException`（参见 [[Advisors]]）。

> [!quote]- 英文原文
> The refusal of a guardrail advisor is reported the same way, with a `GuardrailRefusalException`, which is a `ContentFilteredException` (see [[Advisors]]).

对于已过滤的响应，`responseEntity()` 不会抛出异常。它返回的响应中实体为 `null`，结束原因则从响应中读取。`content()`、`chatResponse()` 以及流式方法则按提供方原本返回的样子返回响应。

> [!quote]- 英文原文
> `responseEntity()` does not throw for a filtered response. It returns the response with a `null` entity, and the finish reason is read from the response. `content()`, `chatResponse()` and streaming return the response as the provider left it.

### 流式响应（Streaming Responses）

如下所示，`stream()` 方法让你可以获得异步响应：

> [!quote]- 英文原文
> The `stream()` method lets you get an asynchronous response as shown below:

```java
Flux<String> output = chatClient.prompt()
    .user("Tell me a joke")
    .stream()
    .content();
```

也可以使用方法 `Flux<ChatResponse> chatResponse()` 对 `ChatResponse` 进行流式传输。

> [!quote]- 英文原文
> You can also stream the `ChatResponse` using the method `Flux<ChatResponse> chatResponse()`.

`stream()` 方法没有 `entity()` 方法。要从流中获取实体，需要先聚合响应，再使用[[Output Converters|结构化输出转换器]]进行转换，如下所示。这里还演示了流畅 API 中参数的使用，文档后面的章节会更详细地讨论这些内容。

> [!quote]- 英文原文
> The `stream()` method has no `entity()` method. To get an entity from a stream, aggregate the response and convert it with a [[Output Converters|Structured Output Converter]], as shown below. This also demonstrates the use of parameters in the fluent API that will be discussed in more detail in a later section of the documentation.

```java
var converter = new BeanOutputConverter<>(new ParameterizedTypeReference<List<ActorFilms>>() {});

Flux<String> flux = chatClient.prompt()
    .user(u -> u.text("""
                        Generate the filmography for a random actor.
                        {format}
                      """)
            .param("format", converter.getFormat()))
    .stream()
    .content();

String content = flux.collectList().block().stream().collect(Collectors.joining());

List<ActorFilms> actorFilms = converter.convert(content);
```

## call() 返回值（call() return values）

在 `ChatClient` 上指定 `call()` 方法后，响应类型有几种不同的选择。

- `String content()`：返回响应的 String 内容

- `ChatResponse chatResponse()`：返回 `ChatResponse` 对象，其中包含多个生成结果以及关于响应的元数据，例如生成响应使用了多少个 token。

- `ChatClientResponse chatClientResponse()`：返回 `ChatClientResponse` 对象，其中包含 `ChatResponse` 对象和 ChatClient 执行上下文，让你可以访问 advisor 执行期间使用的其他数据（例如 RAG 流程中检索到的相关文档）。

- `entity()`：返回 Java 类型
  - `entity(ParameterizedTypeReference<T> type)`：用于返回实体类型的 `Collection`。
  - `entity(Class<T> type)`：用于返回特定的实体类型。
  - `entity(StructuredOutputConverter<T> structuredOutputConverter)`：用于指定一个 `StructuredOutputConverter` 实例，将 `String` 转换为实体类型。
  - `entity(ParameterizedTypeReference<T> type, Consumer<EntityParamSpec> spec)`：同上，可带可选的 [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] 配置。
  - `entity(Class<T> type, Consumer<EntityParamSpec> spec)`：同上，可带可选的 [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] 配置。
  - `entity(StructuredOutputConverter<T> converter, Consumer<EntityParamSpec> spec)`：同上，可带可选的 [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] 配置。

- `responseEntity()`：同时返回 `ChatResponse` 和 Java 类型。当你需要在一次调用中同时访问完整的 AI 模型响应（包含元数据和生成结果）以及结构化输出实体时，这很有用。
  - `responseEntity(Class<T> type)`：用于返回同时包含完整 `ChatResponse` 对象和特定实体类型的 `ResponseEntity`。
  - `responseEntity(Class<T> type, Consumer<EntityParamSpec> spec)`：同上，可带可选的 [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] 配置。
  - `responseEntity(ParameterizedTypeReference<T> type)`：用于返回同时包含完整 `ChatResponse` 对象和实体类型 `Collection` 的 `ResponseEntity`。
  - `responseEntity(ParameterizedTypeReference<T> type, Consumer<EntityParamSpec> spec)`：同上，可带可选的 [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] 配置。
  - `responseEntity(StructuredOutputConverter<T> structuredOutputConverter)`：用于返回同时包含完整 `ChatResponse` 对象和使用指定 `StructuredOutputConverter` 转换的实体的 `ResponseEntity`。
  - `responseEntity(StructuredOutputConverter<T> converter, Consumer<EntityParamSpec> spec)`：同上，可带可选的 [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] 配置。

> [!quote]- 英文原文
> After specifying the `call()` method on `ChatClient`, there are a few different options for the response type.
>
> - `String content()`: returns the String content of the response
>
> - `ChatResponse chatResponse()`: returns the `ChatResponse` object that contains multiple generations and also metadata about the response, for example how many token were used to create the response.
>
> - `ChatClientResponse chatClientResponse()`: returns a `ChatClientResponse` object that contains the `ChatResponse` object and the ChatClient execution context, giving you access to additional data used during the execution of advisors (e.g. the relevant documents retrieved in a RAG flow).
>
> - `entity()` to return a Java type
>   - `entity(ParameterizedTypeReference<T> type)`: used to return a `Collection` of entity types.
>   - `entity(Class<T> type)`:  used to return a specific entity type.
>   - `entity(StructuredOutputConverter<T> structuredOutputConverter)`: used to specify an instance of a `StructuredOutputConverter` to convert a `String` to an entity type.
>   - `entity(ParameterizedTypeReference<T> type, Consumer<EntityParamSpec> spec)`: like above, with optional [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] configuration.
>   - `entity(Class<T> type, Consumer<EntityParamSpec> spec)`: like above, with optional [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] configuration.
>   - `entity(StructuredOutputConverter<T> converter, Consumer<EntityParamSpec> spec)`: like above, with optional [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] configuration.
>
> - `responseEntity()` to return both the `ChatResponse` and a Java type. This is useful when you need access to both the complete AI model response (with metadata and generations) and the structured output entity in a single call.
>   - `responseEntity(Class<T> type)`: used to return a `ResponseEntity` containing both the complete `ChatResponse` object and a specific entity type.
>   - `responseEntity(Class<T> type, Consumer<EntityParamSpec> spec)`: like above, with optional [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] configuration.
>   - `responseEntity(ParameterizedTypeReference<T> type)`: used to return a `ResponseEntity` containing both the complete `ChatResponse` object and a `Collection` of entity types.
>   - `responseEntity(ParameterizedTypeReference<T> type, Consumer<EntityParamSpec> spec)`: like above, with optional [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] configuration.
>   - `responseEntity(StructuredOutputConverter<T> structuredOutputConverter)`: used to return a `ResponseEntity` containing both the complete `ChatResponse` object and an entity converted using a specified `StructuredOutputConverter`.
>   - `responseEntity(StructuredOutputConverter<T> converter, Consumer<EntityParamSpec> spec)`: like above, with optional [[Responses and Streaming#可靠性开关：EntityParamSpec（Reliability Switches: EntityParamSpec）|EntityParamSpec]] configuration.

你也可以调用 `stream()` 方法代替 `call()`。

> [!quote]- 英文原文
> You can also invoke the `stream()` method instead of `call()`.

> [!note] 说明
> 调用 `call()` 方法实际上并不会触发 AI 模型的执行。相反，它只是指示 Spring AI 使用同步调用还是流式调用。真正的 AI 模型调用发生在调用 `content()`、`chatResponse()` 和 `responseEntity()` 等方法时。

> [!quote]- 英文原文
> Calling the `call()` method does not actually trigger the AI model execution. Instead, it only instructs Spring AI whether to use synchronous or streaming calls. The actual AI model invocation occurs when methods such as `content()`, `chatResponse()`, and `responseEntity()` are called.

## stream() 返回值（stream() return values）

在 `ChatClient` 上指定 `stream()` 方法后，响应类型有几种选择：

- `Flux<String> content()`：返回 AI 模型正在生成的字符串的 `Flux`。

- `Flux<ChatResponse> chatResponse()`：返回 `ChatResponse` 对象的 `Flux`，其中包含关于响应的额外元数据。

- `Flux<ChatClientResponse> chatClientResponse()`：返回 `ChatClientResponse` 对象的 `Flux`，其中包含 `ChatResponse` 对象和 ChatClient 执行上下文，让你可以访问 advisor 执行期间使用的其他数据（例如 RAG 流程中检索到的相关文档）。

> [!quote]- 英文原文
> After specifying the `stream()` method on `ChatClient`, there are a few options for the response type:
>
> - `Flux<String> content()`: Returns a `Flux` of the string being generated by the AI model.
>
> - `Flux<ChatResponse> chatResponse()`: Returns a `Flux` of the `ChatResponse` object, which contains additional metadata about the response.
>
> - `Flux<ChatClientResponse> chatClientResponse()`: returns a `Flux` of the `ChatClientResponse` object that contains the `ChatResponse` object and the ChatClient execution context, giving you access to additional data used during the execution of advisors (e.g. the relevant documents retrieved in a RAG flow).

**来源**：[Responses and Streaming](https://docs.spring.io/spring-ai/reference/chatclient/responses.html) · Spring AI 2.1.1 · 译于 2026-12-20
