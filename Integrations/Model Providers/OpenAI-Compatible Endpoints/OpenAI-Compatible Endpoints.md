---
title: OpenAI 兼容端点
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/index.html
source_title: OpenAI-Compatible Endpoints
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI 兼容端点（OpenAI-Compatible Endpoints）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

像 vLLM、Ollama 等 OpenAI 兼容的推理服务器，通常支持 OpenAI 标准 API 所定义参数之外的附加参数。例如，这些服务器可能接受 `top_k`、`repetition_penalty` 或其他采样控制参数，而官方 OpenAI API 并不识别这些参数。

> [!quote]- 英文原文
> OpenAI-compatible inference servers like vLLM, Ollama, and others often support additional parameters beyond those defined in OpenAI’s standard API.
> For example, these servers may accept parameters such as `top_k`, `repetition_penalty`, or other sampling controls that the official OpenAI API does not recognize.

`extraBody` 选项允许你向这些服务器传递任意参数。在 `extraBody` 中提供的任何键值对都会包含在 JSON 请求的顶层，让你在使用 Spring AI 的 OpenAI 客户端的同时，能够利用特定于服务器的功能。

> [!quote]- 英文原文
> The `extraBody` option allows you to pass arbitrary parameters to these servers.
> Any key-value pairs provided in `extraBody` are included at the top level of the JSON request, enabling you to leverage server-specific features while using Spring AI’s OpenAI client.

> [!important] 重要
> `extraBody` 参数用于 OpenAI 兼容服务器，而不是官方 OpenAI API。官方 OpenAI API 会执行严格校验，遇到无法识别的字段时将返回 HTTP 400 错误（`"Unknown parameter: 'extra_body'"`）。
>
> 如果你与官方 OpenAI API 通信，**绝对不要**填充 `extraBody` 参数。
>
> 另请注意，在序列化过程中，`extraBody` Map 会被有意扁平化到 JSON 请求的顶层。因此，设置 `extraBody(Map.of("custom_flag", true))` 会在 JSON 载荷的根层级得到 `{"custom_flag": true}`，这与官方 SDK 的行为一致。

> [!quote]- 英文原文
> The `extraBody` parameter is intended for use with OpenAI-compatible servers, not the official OpenAI API.
> The official OpenAI API applies strict validation and will return an HTTP 400 error (`"Unknown parameter: 'extra_body'"`) if unrecognized fields are encountered.
>
> If you are communicating with the official OpenAI API, you should **never** populate the `extraBody` parameter.
>
> Also note that the `extraBody` Map is intentionally flattened into the top-level of the JSON request during serialization.
> So setting `extraBody(Map.of("custom_flag", true))` results in `{"custom_flag": true}` at the root of the JSON payload, matching the behavior of official SDKs.

## 使用属性进行配置（Configuration with Properties）

你可以使用 Spring Boot 属性配置额外参数。`spring.ai.openai.chat.extra-body` 下的每个属性都会成为请求中的一个顶层参数：

> [!quote]- 英文原文
> You can configure extra parameters using Spring Boot properties.
> Each property under `spring.ai.openai.chat.extra-body` becomes a top-level parameter in the request:

```properties
spring.ai.openai.base-url=http://localhost:8000/v1
spring.ai.openai.chat.model=meta-llama/Llama-3-8B-Instruct
spring.ai.openai.chat.temperature=0.7
spring.ai.openai.chat.extra-body.top_k=50
spring.ai.openai.chat.extra-body.repetition_penalty=1.1
```

这种配置会生成类似下面的 JSON 请求：

> [!quote]- 英文原文
> This configuration would produce a JSON request like:

```json
{
  "model": "meta-llama/Llama-3-8B-Instruct",
  "temperature": 0.7,
  "top_k": 50,
  "repetition_penalty": 1.1,
  "messages": [...]
}
```

## 使用构建器进行运行时配置（Runtime Configuration with Builder）

你也可以在运行时通过 options 构建器指定额外参数：

> [!quote]- 英文原文
> You can also specify extra parameters at runtime using the options builder:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Tell me a creative story",
        OpenAiChatOptions.builder()
            .model("meta-llama/Llama-3-8B-Instruct")
            .temperature(0.7)
            .extraBody(Map.of(
                "top_k", 50,
                "repetition_penalty", 1.1,
                "frequency_penalty", 0.5
            ))
            .build()
    ));
```

## 示例：vLLM 服务器（Example: vLLM Server）

使用 Llama 模型运行 vLLM 时，你可能想使用 vLLM 特有的采样参数：

> [!quote]- 英文原文
> When running vLLM with a Llama model, you might want to use sampling parameters specific to vLLM:

```properties
spring.ai.openai.base-url=http://localhost:8000/v1
spring.ai.openai.chat.model=meta-llama/Llama-3-70B-Instruct
spring.ai.openai.chat.extra-body.top_k=40
spring.ai.openai.chat.extra-body.top_p=0.95
spring.ai.openai.chat.extra-body.repetition_penalty=1.05
spring.ai.openai.chat.extra-body.min_p=0.05
```

有关受支持的采样参数的完整列表，请参阅 [vLLM 文档](https://docs.vllm.ai/en/latest/)。

> [!quote]- 英文原文
> Refer to the [vLLM documentation](https://docs.vllm.ai/en/latest/) for a complete list of supported sampling parameters.

## 示例：Ollama 服务器（Example: Ollama Server）

通过 OpenAI 兼容端点使用 Ollama 时，你可以传递 Ollama 特有的参数：

> [!quote]- 英文原文
> When using Ollama through the OpenAI-compatible endpoint, you can pass Ollama-specific parameters:

```java
OpenAiChatOptions options = OpenAiChatOptions.builder()
    .model("llama3.2")
    .extraBody(Map.of(
        "num_predict", 100,
        "top_k", 40,
        "repeat_penalty", 1.1
    ))
    .build();

ChatResponse response = chatModel.call(new Prompt("Generate text", options));
```

可用参数请查阅 [Ollama API 文档](https://github.com/ollama/ollama/blob/main/docs/api.md)。

> [!quote]- 英文原文
> Consult the [Ollama API documentation](https://github.com/ollama/ollama/blob/main/docs/api.md) for available parameters.

> [!note] 说明
> `extraBody` 参数接受任意 `Map<String, Object>`，允许你传递目标服务器支持的任意参数。Spring AI 不会校验这些参数——它们会被直接传给服务器。这种设计为使用各种不同的 OpenAI 兼容实现提供了最大的灵活性。

> [!quote]- 英文原文
> The `extraBody` parameter accepts any `Map<String, Object>`, allowing you to pass whatever parameters your target server supports.
> Spring AI does not validate these parameters—they are passed directly to the server.
> This design provides maximum flexibility for working with diverse OpenAI-compatible implementations.

## 来自推理模型的推理内容（Reasoning Content from Reasoning Models）

一些支持推理模型的 OpenAI 兼容服务器（例如 DeepSeek R1、带推理解析器的 vLLM）会通过 API 响应中的 `reasoning_content` 字段暴露模型的内部思维链。该字段包含模型为得出最终答案所经历的逐步推理过程。

> [!quote]- 英文原文
> Some OpenAI-compatible servers that support reasoning models (such as DeepSeek R1, vLLM with reasoning parsers) expose the model’s internal chain of thought via a `reasoning_content` field in their API responses.
> This field contains the step-by-step reasoning process the model used to arrive at its final answer.

Spring AI 会将该字段映射为 `AssistantMessage` 的一个 `ReasoningPart`，可通过 `getReasoning()` 获取。同样的文本也会写入 `AssistantMessage` 元数据的 `reasoningContent` 键。该元数据键已弃用，并将在未来版本中移除；新代码应当读取 parts。

> [!quote]- 英文原文
> Spring AI maps this field to a `ReasoningPart` of the `AssistantMessage`, available through `getReasoning()`.
> The same text is also written to the `reasoningContent` key of the `AssistantMessage` metadata.
> That metadata key is deprecated and will be removed in a future release; new code should read the parts.

> [!important] 重要
> **关于 `reasoning_content` 是否可用的重要区别：**
>
> - **OpenAI 兼容服务器**（DeepSeek、vLLM）：在 Chat Completions API 响应中暴露 `reasoning_content` ✅
>
> - **官方 OpenAI 模型**（GPT-5 和 GPT-6 模型）：在 Chat Completions API 响应中**不**暴露推理文本 ❌
>
> 官方 OpenAI 推理模型在使用 Chat Completions API 时会隐藏思维链内容。它们只在使用量统计中暴露 `reasoning_tokens` 计数。要从官方 OpenAI 模型获得推理摘要，请通过 [[Responses API|OpenAiResponsesChatModel]] 使用 OpenAI 的 Responses API。该端点也是唯一一个在 GPT-5.4 及更高版本上支持将推理与工具调用一起使用的端点。
>
> **回退行为：** 当服务器不提供 `reasoning_content`（例如官方 OpenAI Chat Completions）时，`getReasoning()` 为空，且已弃用的 `reasoningContent` 元数据字段为空字符串。

> [!quote]- 英文原文
> **Important distinction about `reasoning_content` availability:**
>
> - **OpenAI-compatible servers** (DeepSeek, vLLM): Expose `reasoning_content` in Chat Completions API responses ✅
>
> - **Official OpenAI models** (the GPT-5 and GPT-6 models): Do **NOT** expose reasoning text in Chat Completions API responses ❌
>
> Official OpenAI reasoning models hide the chain-of-thought content when using the Chat Completions API.
> They only expose `reasoning_tokens` count in usage statistics.
> To get reasoning summaries from official OpenAI models, use OpenAI’s Responses API through [[Responses API|OpenAiResponsesChatModel]].
> That endpoint is also the only one that supports reasoning together with tool calling on GPT-5.4 and later.
>
> **Fallback behavior:** When `reasoning_content` is not provided by the server (e.g., official OpenAI Chat Completions), `getReasoning()` is empty and the deprecated `reasoningContent` metadata field is an empty string.

### 访问推理内容（Accessing Reasoning Content）

使用兼容服务器时，你可以从消息的 parts 中访问推理内容。

> [!quote]- 英文原文
> When using a compatible server, you can access the reasoning content from the message parts.

**直接使用 ChatModel：**

> [!quote]- 英文原文
> **Using ChatModel directly:**

```java
// Configure to use DeepSeek R1 or vLLM with a reasoning model
ChatResponse response = chatModel.call(
    new Prompt("Which number is larger: 9.11 or 9.8?")
);

// Get the assistant message
AssistantMessage message = response.getResult().getOutput();

// Access the reasoning content from the parts
for (ReasoningPart reasoning : message.getReasoning()) {
    System.out.println("Model's reasoning process:");
    System.out.println(reasoning.text());
}

// The final answer is in the regular text
System.out.println("\nFinal answer:");
System.out.println(message.getText());
```

**使用 ChatClient：**

> [!quote]- 英文原文
> **Using ChatClient:**

```java
ChatClient chatClient = ChatClient.create(chatModel);

String result = chatClient.prompt()
    .user("Which number is larger: 9.11 or 9.8?")
    .call()
    .chatResponse()
    .getResult()
    .getOutput()
    .getText();

// To access reasoning content with ChatClient, retrieve the full response
ChatResponse response = chatClient.prompt()
    .user("Which number is larger: 9.11 or 9.8?")
    .call()
    .chatResponse();

AssistantMessage message = response.getResult().getOutput();
List<ReasoningPart> reasoning = message.getReasoning();
```

当助手消息成为后续请求历史的一部分时，它的推理 parts 会作为 `reasoning_content` 发送回去；在思考模式下，DeepSeek 要求助手工具调用消息中包含该内容。

> [!quote]- 英文原文
> When the assistant message is part of the history of a later request, its reasoning parts are sent back as `reasoning_content`, which DeepSeek requires on assistant tool-call messages in thinking mode.

### 流式推理内容（Streaming Reasoning Content）

进行流式传输时，每个数据块（chunk）都以部分 `ReasoningPart` 携带其推理增量、以部分 `TextPart` 携带其文本增量，因此你可以在它们到达时追加：

> [!quote]- 英文原文
> When streaming, each chunk carries its reasoning delta as a partial `ReasoningPart` and its text delta as a partial `TextPart`, so you can append them as they arrive:

```java
Flux<ChatResponse> responseFlux = chatModel.stream(
    new Prompt("Solve this logic puzzle...")
);

StringBuilder reasoning = new StringBuilder();
StringBuilder answer = new StringBuilder();

responseFlux.subscribe(chunk -> {
    AssistantMessage message = chunk.getResult().getOutput();

    // Accumulate the reasoning deltas
    for (ReasoningPart part : message.getReasoning()) {
        reasoning.append(part.text());
    }

    // Accumulate the final answer
    answer.append(message.getText());
});
```

由 `ChatClient` 或 `MessageAggregator` 生成的聚合响应包含完整的 `ReasoningPart`，随后是完整的 `TextPart`。

> [!quote]- 英文原文
> The aggregated response produced by `ChatClient` or `MessageAggregator` contains the complete `ReasoningPart` followed by the complete `TextPart`.

> [!note] 说明
> 流式数据块中已弃用的 `reasoningContent` 元数据键保存的是到目前为止累积的推理内容，而不是增量，因此绝不能对它进行追加。它还会保留一个版本，以便“最后写入者胜出”的元数据聚合仍能产出完整文本。

> [!quote]- 英文原文
> The deprecated `reasoningContent` metadata key of a streamed chunk holds the reasoning accumulated so far, not the delta, so it must not be appended.
> It is kept for one release so that last-wins metadata aggregation still yields the full text.

### 示例：DeepSeek R1（Example: DeepSeek R1）

DeepSeek R1 是一个推理模型，会暴露其内部推理过程：

> [!quote]- 英文原文
> DeepSeek R1 is a reasoning model that exposes its internal reasoning process:

```properties
spring.ai.openai.api-key=${DEEPSEEK_API_KEY}
spring.ai.openai.base-url=https://api.deepseek.com
spring.ai.openai.chat.model=deepseek-reasoner
```

当你向 DeepSeek R1 发出请求时，响应会同时包含推理内容（模型的思考过程）和最终答案。

> [!quote]- 英文原文
> When you make requests to DeepSeek R1, responses will include both the reasoning content (the model’s thought process) and the final answer.

有关推理模型的更多细节，请参阅 [DeepSeek API 文档](https://api-docs.deepseek.com/guides/reasoning_model)。

> [!quote]- 英文原文
> Refer to the [DeepSeek API documentation](https://api-docs.deepseek.com/guides/reasoning_model) for more details on reasoning models.

### 示例：带推理解析器的 vLLM（Example: vLLM with Reasoning Parser）

vLLM 在配置了推理解析器后即支持推理模型：

> [!quote]- 英文原文
> vLLM supports reasoning models when configured with a reasoning parser:

```bash
vllm serve deepseek-ai/DeepSeek-R1-Distill-Qwen-1.5B \
    --enable-reasoning \
    --reasoning-parser deepseek_r1
```

```properties
spring.ai.openai.base-url=http://localhost:8000/v1
spring.ai.openai.chat.model=deepseek-ai/DeepSeek-R1-Distill-Qwen-1.5B
```

受支持的推理模型和解析器请参阅 [vLLM 推理输出文档](https://docs.vllm.ai/en/latest/features/reasoning_outputs.html)。

> [!quote]- 英文原文
> Consult the [vLLM reasoning outputs documentation](https://docs.vllm.ai/en/latest/features/reasoning_outputs.html) for supported reasoning models and parsers.

> [!note] 说明
> `reasoning_content` 是否可用完全取决于你所使用的推理服务器。即使使用的是具备推理能力的模型，也并非所有 OpenAI 兼容服务器都会暴露推理内容。请务必查阅你所使用服务器的 API 文档，了解响应中可用的字段。

> [!quote]- 英文原文
> The availability of `reasoning_content` depends entirely on the inference server you’re using.
> Not all OpenAI-compatible servers expose reasoning content, even when using reasoning-capable models.
> Always refer to your server’s API documentation to understand what fields are available in responses.

### 在多轮对话中重放推理内容（Replaying Reasoning Content in Multi-Turn Conversations）

当携带推理内容的助手消息被包含在后续请求中时，Spring AI 会将该推理内容作为下一个请求的 `reasoning_content` 属性重放（有关哪些推理 parts 会被重放，请参阅 [[OpenAI Chat#消息部分（Message Parts）|Message Parts]]）。某些 OpenAI 兼容的推理端点——例如 DeepSeek 的思考模式——要求这样做，如果缺少该属性就会返回 HTTP 400。其他端点（如 Groq）则会直接拒绝该属性。

> [!quote]- 英文原文
> When an assistant message that carries reasoning is included in a subsequent request, Spring AI replays that reasoning as the `reasoning_content` property of the next request (see [[OpenAI Chat#消息部分（Message Parts）|Message Parts]] for which reasoning parts are replayed).
> Some OpenAI-compatible reasoning endpoints — such as DeepSeek’s thinking mode — require this and return HTTP 400 if the property is absent.
> Other endpoints, such as Groq, reject the property outright.

你可以使用 `spring.ai.openai.chat.replay-reasoning-content`（或 `OpenAiChatOptions.replayReasoningContent`）控制这一行为。未设置时（默认），只要存在推理内容就会被重放。将其设为 `false` 可以禁止重放：

> [!quote]- 英文原文
> You can control this behavior with `spring.ai.openai.chat.replay-reasoning-content` (or `OpenAiChatOptions.replayReasoningContent`).
> When unset (the default), the content is replayed whenever it is present.
> Set to `false` to suppress the replay:

 ```properties
 # Disable reasoning content replay (e.g. for Groq)
 spring.ai.openai.chat.replay-reasoning-content=false
 ```

也可以通过 options 按请求设置：

> [!quote]- 英文原文
> Or per-request via options:

```java
OpenAiChatOptions options = OpenAiChatOptions.builder()
    .replayReasoningContent(false)
    .build();

ChatResponse response = chatModel.call(new Prompt(messages, options));
```

## OpenAI 兼容提供方的工具调用附加属性（Tool Call Additional Properties for OpenAI-Compatible Providers）

一些 OpenAI 兼容提供方会在其响应的工具调用对象上附加额外字段。一个常见的例子是 Google Gemini 的 OpenAI 兼容端点，它返回的 `thought_signature` 字段是多轮工具调用所必需的：

> [!quote]- 英文原文
> Some OpenAI-compatible providers attach extra fields to tool-call objects in their responses.
> A common example is Google Gemini’s OpenAI-compatible endpoint, which returns a `thought_signature` field required for multi-turn tool calling:

```json
{
  "tool_calls": [
    {
      "id": "call_1",
      "type": "function",
      "function": { "name": "get_weather", "arguments": "{\"location\":\"Seoul\"}" },
      "extra_content": { "google": { "thought_signature": "..." } }
    }
  ]
}
```

如果后续请求中缺少这些提供方特有的字段，一些模型会拒绝该工具调用历史。

> [!quote]- 英文原文
> Without these provider-specific fields present in the follow-up request, some models reject the tool-call history.

Spring AI 会自动捕获提供方响应中工具调用对象上出现的任何额外字段，并在助手消息被包含在后续请求中时原样重放它们。无需任何配置——无论阻塞式还是流式流程，这种行为都是透明的。

> [!quote]- 英文原文
> Spring AI automatically captures any extra fields present on tool-call objects in the provider response and replays them verbatim when the assistant message is included in a subsequent request.
> No configuration is required — the behavior is transparent for both blocking and streaming flows.

这些额外字段会以 JSON 对象字符串的形式存储在对应 `ToolCallPart` 的 `OpaquePayload` 中，其提供方为 `OpenAiChatModel.CHAT_COMPLETIONS_PROVIDER`，类型为 `OpenAiChatModel.PAYLOAD_TOOL_CALL_ADDITIONAL_PROPERTIES`，因此它们会随消息 parts 一同保留：

> [!quote]- 英文原文
> The extra fields are stored as a JSON object string in the `OpaquePayload` of the corresponding `ToolCallPart`, with provider `OpenAiChatModel.CHAT_COMPLETIONS_PROVIDER` and kind `OpenAiChatModel.PAYLOAD_TOOL_CALL_ADDITIONAL_PROPERTIES`, so they survive with the message parts:

```java
AssistantMessage message = response.getResult().getOutput();
for (MessagePart part : message.getParts()) {
    if (part instanceof ToolCallPart toolCallPart && toolCallPart.payload() != null
            && OpenAiChatModel.CHAT_COMPLETIONS_PROVIDER.equals(toolCallPart.payload().provider())) {
        String extraFields = toolCallPart.payload().data(); // {"extra_content":{"google":{...}}}
    }
}
```

在一个版本周期内，它们也会被写入 `openai.tool_calls.additional_properties` 消息元数据键，该键是从工具调用 id 映射到同一 JSON 字符串的映射。该键已弃用：重放时会优先使用 part 的 payload，仅当工具调用 part 没有该 payload 时才读取元数据映射，例如从早期版本写入的聊天记忆恢复而来的 part。

> [!quote]- 英文原文
> For one release they are also written to the `openai.tool_calls.additional_properties` message metadata key, a map from tool call id to the same JSON string.
> That key is deprecated: on replay the part payload is used first, and the metadata map is only read for a tool call part without that payload, such as one restored from a chat memory written by an earlier version.

> [!note] 说明
> 这仅适用于工具调用对象本身的额外字段。嵌套在 `function` 对象内部的额外字段不会被保留。

> [!quote]- 英文原文
> This applies only to extra fields on the tool-call object itself.
> Extra fields inside the nested `function` object are not preserved.

**来源**：[OpenAI-Compatible Endpoints](https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
