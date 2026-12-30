---
title: OpenAI Responses API
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/responses.html
source_title: OpenAI Responses API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI Responses API（OpenAI Responses API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过 `OpenAiResponsesChatModel` 支持 OpenAI 的 Responses API（`/v1/responses`）。它是继 [[OpenAI Chat|OpenAI Chat]] 中所述的 Chat Completions 之后的第二个 OpenAI `ChatModel`。

> [!quote]- 英文原文
> Spring AI supports OpenAI’s Responses API (`/v1/responses`) through `OpenAiResponsesChatModel`, a second OpenAI `ChatModel` alongside the Chat Completions one described in [[OpenAI Chat|OpenAI Chat]].

Responses API 是 OpenAI 新能力率先落地的端点。选择它有两个原因：

- **推理与工具调用并存。** 从 GPT-5.4 开始，Chat Completions 不支持在推理强度不为 `none` 时调用工具，而 Responses 支持。如果你要在当前的旗舰模型上构建 agent，这是正确性上的缺口，而不是缺少某项功能。

- **推理摘要与服务器端执行的工具。** Web 搜索、文件搜索、代码解释器、远程 MCP 和图像生成都在 OpenAI 自己的请求内运行，而且会返回推理摘要，而不是将其隐藏。

> [!quote]- 英文原文
> The Responses API is the endpoint where new OpenAI capability lands. Two reasons to choose it:
>
> - **Reasoning together with tool calling.** Starting with GPT-5.4, Chat Completions does not support tool calling with a reasoning effort other than `none`. Responses does. If you are building an agent on a current flagship model, this is a correctness gap rather than a missing feature.
>
> - **Reasoning summaries and server-executed tools.** Web search, file search, code interpreter, remote MCP and image generation run inside OpenAI’s own request, and reasoning summaries are returned rather than hidden.

> [!important] 重要
> `OpenAiResponsesChatModel` 是**无状态**的。每次调用都会发送整个 `Prompt`；从不会要求 OpenAI 记住你的对话。在这里，“Responses API”并不意味着“OpenAI 会替你存储线程”——请参阅[[Responses API#无状态性（Statelessness）|无状态性]]。

> [!quote]- 英文原文
> `OpenAiResponsesChatModel` is **stateless**. Every call sends the whole `Prompt`; OpenAI is never asked to remember your conversation. "Responses API" does not mean "OpenAI stores the thread for you" here - see [[Responses API#无状态性（Statelessness）|Statelessness]].

> [!important] 重要
> 在聊天记忆存储库中，只有 `InMemoryChatMemoryRepository` 会保留完整对话，包括推理内容。[[Session API|会话记忆]]会存储每条消息的各个部分，因此它的存储库（例如 [[JDBC Session Repository|JDBC 存储库]]）也会保留推理内容。
>
> 在连续性丢失的地方，对话仍然可以进行，答案也仍然正确；模型每一轮都会从头推理。在单个工具循环内部，连续性始终得以保留，因为聊天记忆位于循环之外。

> [!quote]- 英文原文
> Of the chat memory repositories, only `InMemoryChatMemoryRepository` preserves the full conversation, including reasoning. [[Session API|Session memory]] stores the parts of every message, so its repositories, such as the [[JDBC Session Repository|JDBC repository]], preserve the reasoning as well.
>
> Where continuity is lost the conversation still works and answers are still correct; the model reasons from scratch each turn. Within a single tool loop continuity is always preserved, because chat memory sits outside the loop.

## 前置条件（Prerequisites）

与 [[OpenAI Chat|OpenAI Chat]] 相同：通过 `spring.ai.openai.api-key` 设置 API 密钥，并在类路径上引入 `spring-ai-starter-model-openai` starter。

> [!quote]- 英文原文
> The same as for [[OpenAI Chat|OpenAI Chat]]: an API key set through `spring.ai.openai.api-key`, and the `spring-ai-starter-model-openai` starter on the classpath.

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

## 选择端点（Selecting the endpoint）

OpenAI 是 Spring AI 的默认聊天提供方，而 `ChatClient` 自动配置要求恰好有一个 `ChatModel` bean，因此这两个 OpenAI 端点是互斥的，不能同时配置。只需一个属性就能决定得到哪一个：

> [!quote]- 英文原文
> OpenAI is Spring AI’s default chat provider, and `ChatClient` auto-configuration requires exactly one `ChatModel` bean, so the two OpenAI endpoints are mutually exclusive rather than both configured. One property picks which one you get:

> ```properties
> # chat-completions (default) | responses
> spring.ai.openai.chat.api=responses
> ```

使用 `responses` 时，自动配置会创建单个 `OpenAiResponsesChatModel` bean，而不会创建 `OpenAiChatModel` bean。连接设置保持原位，仍位于 `spring.ai.openai` 下。

> [!quote]- 英文原文
> With `responses`, the auto-configuration creates a single `OpenAiResponsesChatModel` bean and no `OpenAiChatModel` bean. Connection settings stay where they are, under `spring.ai.openai`.

如果你确实想同时使用两者——例如用 Chat Completions 做低成本分类，用 Responses 驱动 agent——请让该属性保持默认值，并自行声明第二个模型：

> [!quote]- 英文原文
> If you genuinely want both - say Chat Completions for cheap classification and Responses for an agent - leave the property at its default and declare the second model yourself:

```java
@Bean
OpenAiResponsesChatModel agentChatModel() {
	return OpenAiResponsesChatModel.builder()
		.options(OpenAiResponsesChatOptions.builder()
			.model("gpt-5.4-mini")
			.reasoningEffort("medium")
			.build())
		.build();
}
```

请注意，第二个 `ChatModel` bean 会使 `ChatClient` 自动配置产生歧义，因此请将其中一个标记为 `@Primary`，或者显式构建你的 `ChatClient` 实例。

> [!quote]- 英文原文
> Note that a second `ChatModel` bean makes `ChatClient` auto-configuration ambiguous, so mark one `@Primary` or build your `ChatClient` instances explicitly.

## 聊天属性（Chat properties）

`spring.ai.openai.responses` 前缀用于配置该模型。

> [!quote]- 英文原文
> The `spring.ai.openai.responses` prefix configures the model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.openai.responses.model` | 要使用的模型。 | `gpt-5.4-mini` |
| `spring.ai.openai.responses.max-output-tokens` | 生成 token 数的上限，包含推理 token。 | - |
| `spring.ai.openai.responses.temperature` | 采样温度。 | - |
| `spring.ai.openai.responses.top-p` | 核采样（nucleus sampling）。 | - |
| `spring.ai.openai.responses.reasoning-effort` | `none`、`minimal`、`low`、`medium` 或 `high`。 | - |
| `spring.ai.openai.responses.reasoning-summary` | `auto`、`concise` 或 `detailed`。 | - |
| `spring.ai.openai.responses.verbosity` | `low`、`medium` 或 `high`。 | - |
| `spring.ai.openai.responses.strict` | 工具 schema 是否以严格模式发送。 | false |
| `spring.ai.openai.responses.parallel-tool-calls` | 模型是否可以一次请求多个工具。 | - |
| `spring.ai.openai.responses.max-tool-calls` | 单个响应中工具调用的上限。 | - |
| `spring.ai.openai.responses.tool-choice` | `auto`、`none`、`required`，或一个指定函数或托管工具类型的 JSON 对象。 | - |
| `spring.ai.openai.responses.include` | 额外的响应字段，例如 `web_search_call.results`。 | - |
| `spring.ai.openai.responses.truncation` | `auto` 表示在上下文溢出时丢弃项，`disabled` 表示失败。 | - |
| `spring.ai.openai.responses.service-tier` | 处理层级。 | - |
| `spring.ai.openai.responses.prompt-cache-key` | 用于提示词缓存的缓存键。 | - |
| `spring.ai.openai.responses.safety-identifier` | 稳定的、不具身份识别性的最终用户 id。 | - |
| `spring.ai.openai.responses.metadata` | 附加到响应上的任意键/值对。 | - |
| `spring.ai.openai.responses.extra-body` | 额外的请求体属性。 | - |
| `spring.ai.openai.responses.hosted-tools.web-search.enabled` | 启用服务器端 Web 搜索。 | false |
| `spring.ai.openai.responses.hosted-tools.web-search.search-context-size` | `low`、`medium` 或 `high`。 | - |
| `spring.ai.openai.responses.hosted-tools.web-search.allowed-domains` | 将结果限制在这些域名内。 | - |
| `spring.ai.openai.responses.hosted-tools.file-search.vector-store-ids` | 要搜索的向量存储；设置其中一个即启用该工具。 | - |
| `spring.ai.openai.responses.hosted-tools.file-search.max-num-results` | 最大结果数。 | - |
| `spring.ai.openai.responses.hosted-tools.code-interpreter.enabled` | 启用服务器端 Python 执行。 | false |
| `spring.ai.openai.responses.hosted-tools.image-generation.enabled` | 启用服务器端图像生成。 | false |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.openai.responses.model | The model to use. | `gpt-5.4-mini` |
> | spring.ai.openai.responses.max-output-tokens | Upper bound on generated tokens, reasoning tokens included. | - |
> | spring.ai.openai.responses.temperature | Sampling temperature. | - |
> | spring.ai.openai.responses.top-p | Nucleus sampling. | - |
> | spring.ai.openai.responses.reasoning-effort | `none`, `minimal`, `low`, `medium` or `high`. | - |
> | spring.ai.openai.responses.reasoning-summary | `auto`, `concise` or `detailed`. | - |
> | spring.ai.openai.responses.verbosity | `low`, `medium` or `high`. | - |
> | spring.ai.openai.responses.strict | Whether tool schemas are sent as strict. | false |
> | spring.ai.openai.responses.parallel-tool-calls | Whether the model may request several tools at once. | - |
> | spring.ai.openai.responses.max-tool-calls | Upper bound on tool calls in one response. | - |
> | spring.ai.openai.responses.tool-choice | `auto`, `none`, `required`, or a JSON object naming a function or a hosted tool type. | - |
> | spring.ai.openai.responses.include | Extra response fields, e.g. `web_search_call.results`. | - |
> | spring.ai.openai.responses.truncation | `auto` to drop items on context overflow, `disabled` to fail. | - |
> | spring.ai.openai.responses.service-tier | Processing tier. | - |
> | spring.ai.openai.responses.prompt-cache-key | Cache key for prompt caching. | - |
> | spring.ai.openai.responses.safety-identifier | Stable, non-identifying end-user id. | - |
> | spring.ai.openai.responses.metadata | Arbitrary key/value pairs attached to the response. | - |
> | spring.ai.openai.responses.extra-body | Extra request body properties. | - |
> | spring.ai.openai.responses.hosted-tools.web-search.enabled | Enable server-side web search. | false |
> | spring.ai.openai.responses.hosted-tools.web-search.search-context-size | `low`, `medium` or `high`. | - |
> | spring.ai.openai.responses.hosted-tools.web-search.allowed-domains | Restrict results to these domains. | - |
> | spring.ai.openai.responses.hosted-tools.file-search.vector-store-ids | Vector stores to search; setting one enables the tool. | - |
> | spring.ai.openai.responses.hosted-tools.file-search.max-num-results | Maximum results. | - |
> | spring.ai.openai.responses.hosted-tools.code-interpreter.enabled | Enable server-side Python execution. | false |
> | spring.ai.openai.responses.hosted-tools.image-generation.enabled | Enable server-side image generation. | false |

> [!note] 说明
> 默认模型 `gpt-5.4-mini` 只有在推理强度为 `none` 时才接受 `temperature` 和 `top-p`，而 `none` 正是它的默认值。

> [!quote]- 英文原文
> The default model, `gpt-5.4-mini`, accepts `temperature` and `top-p` only with reasoning effort `none`, which is its default.

连接属性（`api-key`、`base-url`、`timeout`、`max-retries`、`proxy`、`custom-headers`，以及 Microsoft Foundry 和 GitHub Models 的标志）与其他 OpenAI 模型共用，位于 `spring.ai.openai` 下，并且可以在 `spring.ai.openai.responses` 下按模型覆盖。

> [!quote]- 英文原文
> Connection properties (`api-key`, `base-url`, `timeout`, `max-retries`, `proxy`, `custom-headers`, Microsoft Foundry and GitHub Models flags) are shared with the other OpenAI models under `spring.ai.openai`, and can be overridden per model under `spring.ai.openai.responses`.

所有这些也都可以在每次请求时通过 `OpenAiResponsesChatOptions` 设置：

> [!quote]- 英文原文
> All of these can also be set per request through `OpenAiResponsesChatOptions`:

```java
ChatResponse response = chatModel.call(new Prompt("Plan a two-day trip to Rome.",
		OpenAiResponsesChatOptions.builder()
			.model("gpt-5.4-mini")
			.reasoningEffort("medium")
			.reasoningSummary("auto")
			.maxOutputTokens(1024)
			.build()));
```

## 无状态性（Statelessness）

Spring AI 目前只实现了 Responses API 的无状态模式。

> [!quote]- 英文原文
> Spring AI currently implements only the stateless mode of Responses API

因此，每个请求都会发送 `store: false`，且不可配置。这样做有两个原因，都属于正确性考量而非个人偏好：

- 对 OpenAI 来说没有任何东西需要保留。对话存在于 `Prompt` 中，而且既不支持 `previous_response_id`，也不支持服务器端会话，因此存储的响应只不过是一份无人读取的副本。

- 正是这一点让推理重放真正可行。使用 `store: true` 时，OpenAI 会把推理保留在服务器端，留给 `previous_response_id` 引用，而不会返回任何可交回的推理内容；于是 `include: ["reasoning.encrypted_content"]` 什么也得不到，连续性悄然丢失。

> [!quote]- 英文原文
> Consequently `store: false` is sent on every request, and is not configurable. Two reasons, both correctness rather than preference:
>
> - There is nothing for OpenAI to retain. The conversation lives in the `Prompt`, and neither `previous_response_id` nor server-side conversations are supported, so a stored response would only be a copy nobody reads.
>
> - It is what makes reasoning replay work at all. With `store: true` OpenAI keeps the reasoning server-side for `previous_response_id` to address and returns no reasoning to hand back, so `include: ["reasoning.encrypted_content"]` yields nothing and continuity is silently lost.

因此，OpenAI 不会代表 Spring AI 保留响应；你所在组织的数据保留设置仍然适用于请求本身。

> [!quote]- 英文原文
> Responses are therefore not retained by OpenAI on Spring AI’s behalf; your organization’s data-retention settings still apply to the request itself.

## 助手轮次的无损重放（Lossless replay of assistant turns）

推理模型会以**不透明的加密 blob** 的形式返回其思维链，你无法读取其内容。要在一次工具调用或后续轮次之间保留模型的思路，就必须在下一次请求中原样交回这个 blob。丢弃它不会报错——只会得到更差的答案、消耗更多 token，并重复先前的工作。

> [!quote]- 英文原文
> A reasoning model returns its chain of thought as an **opaque encrypted blob**, that you cannot read. To keep the model’s train of thought across a tool call or a follow-up turn, that exact blob has to be handed back on the next request. Dropping it produces no error - just worse answers, more tokens and repeated work.

因此，一个完整的助手轮次并不是一条消息，而是一份由带类型的项组成的记录——先是一个推理项，然后是它产生的函数调用，最后是一条文本消息。这份记录就是助手消息有序的 `List<MessagePart>`，每一项对应一个部分，因此交错顺序得以保留，加密 blob 也随它所归属的推理一起传递：

> [!quote]- 英文原文
> A whole assistant turn is therefore not one message but a transcript of typed items - a reasoning item, then the function calls it produced, then a text message. That transcript is the assistant message’s ordered `List<MessagePart>`, one part per item, so the interleaving survives and the encrypted blob travels with the reasoning it belongs to:

| 输出项 | 消息部分 |
| --- | --- |
| `reasoning` | `ReasoningPart`，其 `payload()` 是 `OpaquePayload("openai.responses", "encrypted_content", <blob>)` |
| `message` | `TextPart` |
| `function_call` | `ToolCallPart`，其 `ToolCall.id()` 是 `call_id` |
| `image_generation_call` 且带有结果 | `MediaPart`，也可通过 `getMedia()` 访问 |
| 其他任何内容，包括 SDK 尚未建模的项类型 | `UnknownPart`，原样保存该项 |

> [!quote]- 英文原文
> | Output item | Message part |
> | --- | --- |
> | `reasoning` | `ReasoningPart`, whose `payload()` is an `OpaquePayload("openai.responses", "encrypted_content", <blob>)` |
> | `message` | `TextPart` |
> | `function_call` | `ToolCallPart`, whose `ToolCall.id()` is the `call_id` |
> | `image_generation_call` with a result | `MediaPart`, also visible through `getMedia()` |
> | anything else, including an item type the SDK does not model yet | `UnknownPart`, holding the item verbatim |

在下一次请求中，每个部分都会按部分顺序转换回它来自的项。项 id、项状态以及助手消息的 `phase` 都会随该部分的 `attributes()` 一起保留，因为缺少它们就无法重建项。

> [!quote]- 英文原文
> On the next request each part is turned back into the item it came from, in part order. The item id, the item status and the assistant message `phase` ride along in the part’s `attributes()`, because an item cannot be rebuilt without them.

有两样东西被刻意排除在重放之外：上一助手轮次中的引用 `annotations`，它们仍可在生成元数据中读取，但对模型没有用处；以及生成的媒体，API 没有对应的输入项可用于传回它们。

> [!quote]- 英文原文
> Two things are deliberately not replayed: citation `annotations` on a previous assistant turn, which stay readable on the generation metadata but are of no use to the model, and generated media, for which the API has no input item.

只有当推理部分的载荷来自本提供方时才会重放它，这由 `ReasoningPart.replayableTo("openai.responses")` 报告。Responses API 会拒绝没有自身加密内容的推理，因此由 Anthropic 或 Bedrock 产生的推理部分，或载荷在传递途中丢失的推理部分，会被跳过并记录一条 `DEBUG` 日志，而不是发送后被拒绝。该轮次仍会完成；模型只是从头重新推理。

> [!quote]- 英文原文
> A reasoning part is replayed only when its payload came from this provider, which `ReasoningPart.replayableTo("openai.responses")` reports. The Responses API rejects reasoning without its own encrypted content, so a reasoning part produced by Anthropic or Bedrock, or one whose payload was lost on the way through, is skipped with a `DEBUG` log rather than sent and refused. The turn still goes through; the model simply reasons from scratch.

## 工具调用（Tool calling）

应用侧工具的工作方式与 `OpenAiChatModel` 完全相同，都是通过 `ToolCallingAdvisor` 实现。模型自身不运行任何工具循环。

> [!quote]- 英文原文
> Application-side tools work exactly as they do with `OpenAiChatModel`, through `ToolCallingAdvisor`. The model runs no tool loop of its own.

```java
String answer = ChatClient.create(chatModel)
	.prompt()
	.advisors(ToolCallingAdvisor.builder().build())
	.tools(new WeatherTools())
	.user("What is the weather in Paris?")
	.call()
	.content();
```

有两种行为是该端点特有的：

- **工具 schema 以非严格模式发送**，除非你设置 `strict`。当该标志被省略时，Responses API 会尝试使用严格模式，而 Spring AI 生成的 schema 常常无法满足其要求；因此显式发送该标志可以让工具在两个 OpenAI 模型上的行为保持一致。

- **服务器端执行的工具绝不会显示为工具调用。** 它们改为在生成元数据的 `openai.responses.hosted_tool_calls` 键下报告，因此 `ToolCallingAdvisor` 永远不会去寻找名为 `web_search` 的本地回调。

> [!quote]- 英文原文
> Two behaviours are specific to this endpoint:
>
> - **Tool schemas are sent as non-strict** unless you set `strict`. The Responses API attempts strict mode when the flag is omitted, and Spring AI’s generated schemas frequently do not satisfy it, so sending it explicitly keeps a tool behaving the same across both OpenAI models.
>
> - **Server-executed tools never appear as tool calls.** They are reported under the `openai.responses.hosted_tool_calls` key on the generation metadata instead, so `ToolCallingAdvisor` never looks for a local callback named `web_search`.

## 服务器端执行的工具（Server-executed tools）

这些工具在 OpenAI 的请求内部运行；你的应用无需执行任何操作。

> [!quote]- 英文原文
> These run inside OpenAI’s request; there is nothing for your application to execute.

```java
var options = OpenAiResponsesChatOptions.builder()
	.model("gpt-5.4-mini")
	.hostedTools(
			new HostedTool.WebSearch("high", List.of("spring.io")),
			HostedTool.FileSearch.of("vs_abc123"),
			HostedTool.CodeInterpreter.of(),
			HostedTool.Mcp.of("my-server", "https://mcp.example.com"),
			HostedTool.ImageGeneration.of())
	.build();
```

对于 OpenAI 先于 Spring AI 提供类型定义而发布的工具，`HostedTool.Raw` 是一种应急变通方式：

> [!quote]- 英文原文
> `HostedTool.Raw` is the escape hatch for tools OpenAI ships before Spring AI types them:

```java
new HostedTool.Raw(Map.of("type", "local_shell"))
```

来自 Web 搜索和文件搜索的引用会出现在生成元数据的 `annotations` 键下。生成的图像会以 `Media` 的形式出现在助手消息中，并带有该项所报告的 `output_format` 标记。

> [!quote]- 英文原文
> Citations from web and file search land under the `annotations` key on the generation metadata. Generated images arrive as `Media` on the assistant message, labelled with the `output_format` the item reports.

目前没有实现 MCP 审批往返流程，因此 `HostedTool.Mcp` 在构造时会拒绝 `requireApproval = "always"`：`mcp_approval_request` 会让该轮次结束，而工具不会运行。请使用 `never`。

> [!quote]- 英文原文
> The MCP approval round-trip is not implemented, so `HostedTool.Mcp` rejects `requireApproval = "always"` at construction: an `mcp_approval_request` would end the turn without the tool running. Use `never`.

## 推理（Reasoning）

```java
var options = OpenAiResponsesChatOptions.builder()
	.model("gpt-5.4-mini")
	.reasoningEffort("medium")
	.reasoningSummary("auto")
	.build();

ChatResponse response = chatModel.call(new Prompt("...", options));
String summary = response.getResult().getMetadata().get(OpenAiResponsesMetadata.REASONING_CONTENT);
```

OpenAI 从不返回原始推理文本——只返回摘要和加密 blob。推理 token 数量可通过原生用量对象 `response.getMetadata().getUsage().getNativeUsage()` 获取。

> [!quote]- 英文原文
> OpenAI never returns raw reasoning text - only summaries and the encrypted blob. Reasoning token counts are available through the native usage object, `response.getMetadata().getUsage().getNativeUsage()`.

Spring AI 总会向请求中添加 `include: ["reasoning.encrypted_content"]`。这是该模型仅有的两个框架级默认设置之一，它的存在是为了保证正确性：如果 blob 没有返回，重放推理轮次就不可能，而不仅仅是效果变差。另一个默认设置是上文所述的非严格工具 schema。

> [!quote]- 英文原文
> Spring AI always adds `include: ["reasoning.encrypted_content"]` to the request. This is one of only two framework-level defaults on this model, and it is there for correctness: without the blob coming back, replaying a reasoning turn is impossible rather than merely degraded. The other is the non-strict tool schema described above.

## 结构化输出（Structured output）

`ChatClient.entity()` 的用法保持不变。在底层，`response_format` 会变成 `text.format`。

> [!quote]- 英文原文
> `ChatClient.entity()` works unchanged. Underneath, `response_format` becomes `text.format`.

```java
ActorFilms films = ChatClient.create(chatModel)
	.prompt("Generate the filmography for a random actor.")
	.call()
	.entity(ActorFilms.class);
```

## 多模态输入（Multimodal input）

支持图像（通过 URL 或字节）和 PDF。

> [!quote]- 英文原文
> Images (by URL or bytes) and PDFs are supported.

**`MediaPart` 选项卡**

```java
var media = Media.builder()
    .mimeType(MimeTypeUtils.IMAGE_PNG)
    .data(new ClassPathResource("/chart.png"))
    .build();

var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain this chart."))
    .part(MediaPart.of(media))
    .build();

String description = ChatClient.create(chatModel)
    .prompt()
    .messages(userMessage)
    .call()
    .content();
```

**`media(…)` 选项卡**

```java
var media = Media.builder()
    .mimeType(MimeTypeUtils.IMAGE_PNG)
    .data(new ClassPathResource("/chart.png"))
    .build();

String description = ChatClient.create(chatModel)
    .prompt()
    .user(user -> user.text("Explain this chart.").media(media))
    .call()
    .content();
```

该端点不支持音频输入和输出，并会给出明确的错误消息拒绝这类请求；如需音频功能，请使用 `OpenAiChatModel`。

> [!quote]- 英文原文
> Audio input and output are not supported by this endpoint and are rejected with a clear message; use `OpenAiChatModel` for audio.

## 以类型化方式访问轮次记录（Typed access to the turn transcript）

如果你需要的是轮次记录而不是展平后的消息，可以读取各个部分：

> [!quote]- 英文原文
> For the cases where you want the transcript rather than the flattened message, read the parts:

```java
ChatResponse response = chatModel.call(new Prompt("..."));
AssistantMessage message = response.getResult().getOutput();

for (MessagePart part : message.getParts()) {
	if (part instanceof ReasoningPart reasoning) {
		System.out.println("thought: " + reasoning.summary());
	}
	else if (part instanceof ToolCallPart toolCall) {
		System.out.println("calls: " + toolCall.toolCall().name());
	}
	else if (part instanceof UnknownPart hostedTool) {
		System.out.println("ran server-side: " + hostedTool.kind());
	}
}
```

`getReasoning()`、`getToolCalls()`、`getMedia()` 和 `getText()` 都是对同一列表的视图，因此熟悉的方法依然可用。不存在 OpenAI 专属的 `AssistantMessage` 子类：这些部分是与提供方无关的，正因如此，重放才能在流式聚合或聊天记忆往返之后继续工作。

> [!quote]- 英文原文
> `getReasoning()`, `getToolCalls()`, `getMedia()` and `getText()` are views over the same list, so the familiar accessors keep working. There is no OpenAI-specific `AssistantMessage` subclass: the parts are provider-neutral, which is what lets replay keep working after streaming aggregation or a chat memory round-trip.

## 元数据参考（Metadata reference）

助手消息不携带任何元数据。一个轮次在消息部分之外报告的所有内容描述的都是某一次响应，而不是消息本身，因此它们位于生成元数据和响应元数据中；消息元数据会被某些聊天记忆存储库持久化，而被另一些丢弃，这使它不适合承载任何重要的信息。这一点与 `OpenAiChatModel` 不同，后者在消息上发布 `id`、`role`、`finishReason`、`refusal`、`annotations` 和 `reasoningContent`。下面的键在适用之处沿用这些名称，因此更换 bean 只会改变读取它们的位置。

> [!quote]- 英文原文
> The assistant message carries no metadata. Everything a turn reports beyond its parts describes one response rather than the message, so it lives on the generation and response metadata; message metadata is persisted by some chat memory repositories and dropped by others, which makes it the wrong place for anything that matters. This differs from `OpenAiChatModel`, which publishes `id`, `role`, `finishReason`, `refusal`, `annotations` and `reasoningContent` on the message. The keys below keep those names where they apply, so swapping the bean only changes where you read them.

在生成元数据上，用 `response.getResult().getMetadata()` 读取：

| 键 | 含义 |
| --- | --- |
| `getFinishReason()` | `STOP`、`TOOL_CALLS`、`LENGTH` 或 `CONTENT_FILTER`，通过类型化访问器而不是某个键读取 |
| `openai.responses.status` | `completed`、`incomplete`、`failed`、… |
| `openai.responses.incomplete_reason` | `max_output_tokens` 或 `content_filter` |
| `openai.responses.hosted_tool_calls` | 服务器端执行的工具调用，以 `{type, id, status}` 条目表示 |
| `refusal` | 模型的拒答文本，或空字符串 |
| `annotations` | 附加到生成文本上的引用 |
| `reasoningContent` | 推理摘要：推理项之间用一个换行符分隔，同一项的各个摘要条目之间用一个空行分隔 |

> [!quote]- 英文原文
> On the generation metadata, read with `response.getResult().getMetadata()`:
>
> | Key | Meaning |
> | --- | --- |
> | `getFinishReason()` | `STOP`, `TOOL_CALLS`, `LENGTH` or `CONTENT_FILTER`, through the typed accessor rather than a key |
> | `openai.responses.status` | `completed`, `incomplete`, `failed`, … |
> | `openai.responses.incomplete_reason` | `max_output_tokens` or `content_filter` |
> | `openai.responses.hosted_tool_calls` | Server-executed tool calls, as `{type, id, status}` entries |
> | `refusal` | The model’s refusal text, or an empty string |
> | `annotations` | Citations attached to the generated text |
> | `reasoningContent` | The reasoning summaries: a line break between reasoning items, and a blank line between the summary entries of one item |

`reasoningContent` 是展平后的视图，发布在 `OpenAiChatModel` 和 DeepSeek 所使用的同一个键下。具有权威性的形式是多个 `ReasoningPart`，它们让每个推理项保持独立，并位于由其证明合理的工具调用之间的相应位置，同时携带重放所需的加密内容。

> [!quote]- 英文原文
> `reasoningContent` is a flattened view, published under the key `OpenAiChatModel` and DeepSeek use. The authoritative form is the `ReasoningPart`s, which keep each reasoning item separate, in place among the tool calls it justified, and carry the encrypted content needed to replay it.

`openai.responses.hosted_tool_calls` 总结的是单个请求内部的活动，因此下一轮没有任何内容可重放；每个项的权威副本是它映射到的 `UnknownPart`，其中原样保存着该项。

> [!quote]- 英文原文
> `openai.responses.hosted_tool_calls` summarizes activity inside a single request, so there is nothing to replay on the next turn; the authoritative copy of each item is the `UnknownPart` it was mapped to, which holds the item verbatim.

`annotations` 键仅在名称上与 `OpenAiChatModel` 相同。该模型发布的是 `List<Map<String, Object>>`；而 `OpenAiChatModel` 发布的是 OpenAI SDK 自己的注解对象。当你把其中一个 bean 换成另一个时，对条目做强制类型转换的代码需要调整。

> [!quote]- 英文原文
> The `annotations` key matches `OpenAiChatModel` by name only. This model publishes `List<Map<String, Object>>`; `OpenAiChatModel` publishes the OpenAI SDK’s own annotation objects. Code that casts the entries needs adjusting when you swap one bean for the other.

在响应元数据上，用 `response.getMetadata()` 读取：

| 键 | 含义 |
| --- | --- |
| `getId()` | 响应的 `resp_…` id，通过类型化访问器读取 |
| `openai.responses.created_at` | 响应创建时间，以自 epoch 起的秒数表示 |
| `openai.responses.status` | `completed`、`incomplete`、`failed`、… |
| `openai.responses.incomplete_reason` | `max_output_tokens` 或 `content_filter` |

> [!quote]- 英文原文
> On the response metadata, read with `response.getMetadata()`:
>
> | Key | Meaning |
> | --- | --- |
> | `getId()` | The `resp_…` id of the response, through the typed accessor |
> | `openai.responses.created_at` | Response creation time, in seconds since the epoch |
> | `openai.responses.status` | `completed`, `incomplete`, `failed`, … |
> | `openai.responses.incomplete_reason` | `max_output_tokens` or `content_filter` |

请注意，在流式聚合期间，`response.getMetadata()` 会由一组固定的字段重新构建，因此 `openai.responses.*` 键会出现在每个流式数据块上，但不会出现在聚合后的响应上。`getId()`、`getModel()` 和 `getUsage()` 在聚合后仍然保留。

> [!quote]- 英文原文
> Note that `response.getMetadata()` is rebuilt from a fixed field set during streaming aggregation, so the `openai.responses.*` keys are present on each streamed chunk but not on the aggregated response. `getId()`, `getModel()` and `getUsage()` survive aggregation.

结束原因包括：`STOP`、`TOOL_CALLS`、`LENGTH`（因 `max_output_tokens` 而不完整）以及 `CONTENT_FILTER`。`failed` 的响应会抛出 `OpenAiResponsesException`，而不是返回空答案。

> [!quote]- 英文原文
> Finish reasons: `STOP`, `TOOL_CALLS`, `LENGTH` (incomplete because of `max_output_tokens`) and `CONTENT_FILTER`. A `failed` response raises `OpenAiResponsesException` rather than returning an empty answer.

## 限制（Limitations）

| 领域 | 行为 |
| --- | --- |
| `n`、停止序列、频率与存在惩罚、`seed`、`logit_bias`、`topK` | 没有对应的 Responses 设置。每个选项只警告一次，随后被忽略。 |
| 音频输入与输出 | 该端点不支持，并会以明确的错误消息拒绝。 |
| 服务器端会话状态 | 未实现；请参阅[[Responses API#无状态性（Statelessness）\|无状态性]]。 |
| `store` | 始终按 `false` 发送且不可配置，因为存储的响应不会返回可用于重放的推理内容。请参阅[[Responses API#无状态性（Statelessness）\|无状态性]]。 |
| 后台执行、上下文压缩、MCP 审批、WebSocket 模式 | 未实现。 |
| 跨轮次的推理连续性 | 除 `InMemoryChatMemoryRepository` 之外的聊天记忆存储库会丢失该连续性，因为它们不持久化消息部分。使用 `InMemoryChatMemoryRepository`、[[Session API]]的存储库时，以及在工具循环内，连续性会得以保留。请参阅[[Responses API#助手轮次的无损重放（Lossless replay of assistant turns）\|助手轮次的无损重放]]。 |
| OpenAI 兼容后端（vLLM、Ollama、LiteLLM、网关） | 它们通常实现了 `/v1/chat/completions` 而未实现 `/v1/responses`。因此 Chat Completions 仍是默认选项。 |
| GitHub Models | GitHub Models 不支持 Responses API |

> [!quote]- 英文原文
> | Area | Behaviour |
> | --- | --- |
> | `n`, stop sequences, frequency and presence penalties, `seed`, `logit_bias`, `topK` | No Responses equivalent. Warned about once per option and ignored. |
> | Audio in and out | Not supported by the endpoint. Rejected with a clear message. |
> | Server-side conversation state | Not implemented; see [[Responses API#无状态性（Statelessness）\|Statelessness]]. |
> | `store` | Always sent as `false` and not configurable, because a stored response returns no reasoning to replay. See [[Responses API#无状态性（Statelessness）\|Statelessness]]. |
> | Background execution, context compaction, MCP approvals, WebSocket mode | Not implemented. |
> | Reasoning continuity across turns | Lost with the chat memory repositories other than `InMemoryChatMemoryRepository`, because they do not persist message parts. Preserved with `InMemoryChatMemoryRepository`, with the [[Session API]] repositories, and within a tool loop. See [[Responses API#助手轮次的无损重放（Lossless replay of assistant turns）\|Lossless replay of assistant turns]]. |
> | OpenAI-compatible backends (vLLM, Ollama, LiteLLM, gateways) | Frequently implement `/v1/chat/completions` but not `/v1/responses`. Chat Completions remains the default for that reason. |
> | GitHub Models | GitHub Models do not support the Responses API |

## 从 Chat Completions 迁移（Migrating from Chat Completions）

1. 设置 `spring.ai.openai.chat.api=responses`。

2. 将选项属性从 `spring.ai.openai.chat.` 移到 `spring.ai.openai.responses.`。大多数名称沿用不变；`max-tokens` 变为 `max-output-tokens`，而 `response-format`/`verbosity` 从你的角度看没有变化。

3. 删除任何 `n`、停止序列、惩罚、`seed` 或 `logit_bias` 设置——它们在这里会被忽略。

4. 将对 `id`、`role`、`finishReason`、`refusal`、`annotations` 或 `reasoningContent` 的读取从助手消息的元数据移到 `response.getResult().getMetadata()`。该模型不在消息上发布任何内容；请参阅[[Responses API#元数据参考（Metadata reference）|元数据参考]]。

5. 如果你依赖跨轮次的推理连续性，请使用 `InMemoryChatMemoryRepository` 或[[Session API|会话记忆]]。其他聊天记忆存储库不会持久化消息部分，因此会丢失该连续性。

6. 删除任何 `store` 设置。该端点始终发送 `store=false`；如果你之前依赖 OpenAI 保留 Chat Completions 的输出，那么在这里不再如此。

7. 将任何请求时的 `OpenAiChatOptions` 替换为 `OpenAiResponsesChatOptions`。`OpenAiChatOptions` builder 会像任何其他提供方的选项一样合并到此模型中：`model`、`temperature`、`top-p`、`max-tokens` 和工具会沿用，但 `reasoningEffort`、`responseFormat` 和 `toolChoice` 等 OpenAI 专属设置不会。

8. `ChatClient` 代码、advisors、`.tools()` 和 `.entity()` 无需改动。

> [!quote]- 英文原文
> 1. Set `spring.ai.openai.chat.api=responses`.
>
> 2. Move option properties from `spring.ai.openai.chat.` to `spring.ai.openai.responses.`. Most names carry over; `max-tokens` becomes `max-output-tokens`, and `response-format`/`verbosity` are unchanged from your point of view.
>
> 3. Drop any `n`, stop-sequence, penalty, `seed` or `logit_bias` settings - they are ignored here.
>
> 4. Move any read of `id`, `role`, `finishReason`, `refusal`, `annotations` or `reasoningContent` from the assistant message’s metadata to `response.getResult().getMetadata()`. This model publishes nothing on the message; see [[Responses API#元数据参考（Metadata reference）|Metadata reference]].
>
> 5. If you rely on reasoning continuity across turns, use `InMemoryChatMemoryRepository` or [[Session API|session memory]]. The other chat memory repositories do not persist message parts, so they lose it.
>
> 6. Drop any `store` setting. This endpoint always sends `store=false`; if you depended on OpenAI retaining Chat Completions output, that no longer happens here.
>
> 7. Replace any request-time `OpenAiChatOptions` with `OpenAiResponsesChatOptions`. An `OpenAiChatOptions` builder merges into this model like any other provider’s options: `model`, `temperature`, `top-p`, `max-tokens` and tools carry over, but OpenAI-specific settings such as `reasoningEffort`, `responseFormat` and `toolChoice` do not.
>
> 8. `ChatClient` code, advisors, `.tools()` and `.entity()` need no changes.

**来源**：[OpenAI Responses API](https://docs.spring.io/spring-ai/reference/integrations/models/openai/responses.html) · Spring AI 2.1.1 · 译于 2026-12-20
