---
title: 使用 ChatModel 进行工具调用
source: https://docs.spring.io/spring-ai/reference/tools/chatmodel.html
source_title: Tool Calling with ChatModel
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 使用 ChatModel 进行工具调用（Tool Calling with ChatModel）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`ChatModel` 是聊天提供方的底层接口。它会将工具定义发送给模型并返回模型的响应，但不会执行响应中的工具调用：那是调用方的职责。

> [!quote]- 英文原文
> `ChatModel` is the low-level interface to a chat provider. It sends tool definitions to the model and returns the model’s response, but it does not execute the tool calls in that response: that is the caller’s job.

对大多数应用来说，[[Tool Calling|`ChatClient`]] 是更好的入口。它的 [[ToolCallingAdvisor|`ToolCallingAdvisor`]] 负责运行工具调用循环，并且可以与记忆、检索和其他 [[Advisors|advisor]] 协同工作。本页面向有意使用底层 API 的代码。

> [!quote]- 英文原文
> For most applications, [[Tool Calling|`ChatClient`]] is the better entry point. Its [[ToolCallingAdvisor|`ToolCallingAdvisor`]] runs the tool calling loop, and it works together with memory, retrieval and the other [[Advisors|advisors]]. This page is for code that deliberately uses the lower-level API.

## 何时直接使用 ChatModel（When to Use ChatModel Directly）

在以下情况下直接使用 `ChatModel`：

- 你将工具调用集成到自己的编排器中，例如工作流引擎或其他 agent 框架，并由它运行自己的循环；

- 你在 Spring AI 之上构建基础设施，例如一个拥有自己高层 API 的库。

> [!quote]- 英文原文
> Use `ChatModel` directly when:
>
> - you integrate tool calling into an orchestrator of your own, such as a workflow engine or another agent framework, that runs its own loop;
>
> - you build infrastructure on top of Spring AI, such as a library with its own higher-level API.

对于聊天应用、检索、agent 和助手，请使用 `ChatClient`。

> [!quote]- 英文原文
> For chat applications, retrieval, agents and assistants, use `ChatClient`.

## 不进行内部工具执行（No Internal Tool Execution）

`ChatModel.call(prompt)` 和 `ChatModel.stream(prompt)` 会返回模型的响应（包括其中的任何工具调用请求），但不会执行它们。要执行这些工具并再次调用模型，请参阅[[Tool Calling with ChatModel#手动驱动循环（Driving the Loop Manually）|手动驱动循环]]。

> [!quote]- 英文原文
> `ChatModel.call(prompt)` and `ChatModel.stream(prompt)` return the model’s response, including any tool call requests, without executing them. To execute the tools and call the model again, see [[Tool Calling with ChatModel#手动驱动循环（Driving the Loop Manually）|Driving the Loop Manually]].

> [!note] 说明
> 在 Spring AI 1.x 中，每个 `ChatModel` 都会运行自己的工具执行循环。有关具体变化，请参阅[[Upgrading to 2.0#工具调用（Tool Calling）|将工具调用从 1.x 升级到 2.0]]。

> [!quote]- 英文原文
> In Spring AI 1.x, each `ChatModel` ran its own tool execution loop. See [[Upgrading to 2.0#工具调用（Tool Calling）|Upgrading Tool Calling from 1.x to 2.0]] for what changed.

## 将工具传递给 ChatModel（Passing Tools to ChatModel）

工具通过提供方的聊天选项传递，这些选项都实现了 `ToolCallingChatOptions`。请使用你所选提供方的选项类，例如 `OpenAiChatOptions`、`AnthropicChatOptions` 或 `OllamaChatOptions`：聊天模型期望接收自己的选项类型，有些模型会拒绝或忽略其他类型。

> [!quote]- 英文原文
> Tools are passed in the chat options of the provider, which all implement `ToolCallingChatOptions`. Use the options class of your provider, such as `OpenAiChatOptions`, `AnthropicChatOptions` or `OllamaChatOptions`: the chat models expect their own options type, and some reject or ignore other types.

`ToolCallbacks.from(…)` 将带有 `@Tool` 方法的对象转换为回调。

> [!quote]- 英文原文
> `ToolCallbacks.from(…​)` turns objects with `@Tool` methods into callbacks.

### 每次请求的工具（Per-Request Tools）

[perRequestTools](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingWithChatModelTest.perRequestTools)  ^klieos

```java
ToolCallback[] tools = ToolCallbacks.from(new DateTimeTools());

OpenAiChatOptions options = OpenAiChatOptions.builder()
	.model("gpt-5.4-mini")
	.toolCallbacks(tools)
	.build();

ChatResponse response = chatModel.call(new Prompt("What day is tomorrow?", options));
```

如果模型决定调用工具，响应中会包含该调用请求，你需要自己执行它。

> [!quote]- 英文原文
> If the model decides to call a tool, the response contains the call request, and you execute it yourself.

### 默认工具（Default Tools）

在聊天模型的选项中设置的工具，会随每个没有自带选项的请求一起发送：

> [!quote]- 英文原文
> Tools set in the options of the chat model are sent with every request that has no options of its own:

[defaultTools](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingWithChatModelTest.defaultTools)  ^nl77mf

```java
ChatModel chatModel = OpenAiChatModel.builder()
	.options(OpenAiChatOptions.builder()
		.model("gpt-5.4-mini")
		.toolCallbacks(ToolCallbacks.from(new DateTimeTools()))
		.build())
	.build();
```

> [!warning] 注意
> 默认工具会在每次请求时都提供给模型。对于会修改数据或具有其他风险的工具，请改为在每次请求时单独添加。

> [!quote]- 英文原文
> Default tools are offered to the model on every request. Add tools that change data or have other risks per request instead.

### 请求选项替换默认选项（Request Options Replace the Default Options）

当 `Prompt` 携带选项时，聊天模型会整体使用这些选项，而不是其默认选项。不会进行任何合并：模型名称、温度、工具和工具上下文全部来自请求选项。默认选项只适用于没有选项的 `Prompt`。

> [!quote]- 英文原文
> When a `Prompt` carries options, the chat model uses them instead of its default options, as a whole. Nothing is merged: the model name, the temperature, the tools and the tool context all come from the request options. The default options apply only to a `Prompt` without options.

若要使用默认工具再加上一个额外的工具，请基于默认选项构建请求选项：

> [!quote]- 英文原文
> To use the default tools plus one more, build the request options from the defaults:

[requestOptionsReplaceTheDefaultOptions](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingWithChatModelTest.requestOptionsReplaceTheDefaultOptions)  ^bft9i9

```java
OpenAiChatOptions defaults = (OpenAiChatOptions) chatModel.getOptions();

List<ToolCallback> tools = new ArrayList<>();
if (defaults.getToolCallbacks() != null) {
	tools.addAll(defaults.getToolCallbacks());
}
tools.add(otherTool);

OpenAiChatOptions options = defaults.mutate()
	.toolCallbacks(tools)
	.build();
```

> [!note] 说明
> OpenAI Responses API 模型是一个例外：当请求选项不是 `OpenAiResponsesChatOptions` 时，它会将这些选项与其默认选项合并。`ChatClient` 的行为也不同：它每次调用时的 `.tools(…)` 会追加到 `.defaultTools(…)` 之上，参见[[Defining Tools|定义工具]]。

> [!quote]- 英文原文
> The OpenAI Responses API model is an exception: when the request options are not `OpenAiResponsesChatOptions`, it combines them with its default options. `ChatClient` is different too: its per-call `.tools(…​)` add to its `.defaultTools(…​)`, see [[Defining Tools]].

## 手动驱动循环（Driving the Loop Manually）

当响应包含工具调用时，执行这些工具调用，并把结果带回再次调用模型，直到模型不再发起工具调用而直接给出回答。这就是 `ToolCallingAdvisor` 为 `ChatClient` 运行的循环。

> [!quote]- 英文原文
> When the response contains tool calls, execute them and call the model again with the results, until the model answers without tool calls. This is the loop that `ToolCallingAdvisor` runs for `ChatClient`.

### 阻塞式（Blocking）

[drivingTheLoopManuallyBlocking](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingWithChatModelTest.drivingTheLoopManuallyBlocking)  ^g6dagh

```java
ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();

OpenAiChatOptions options = OpenAiChatOptions.builder()
	.model("gpt-5.4-mini")
	.toolCallbacks(ToolCallbacks.from(new WeatherTools()))
	.build();

Prompt prompt = new Prompt("What is the weather in Amsterdam and Paris?", options);
ChatResponse response = chatModel.call(prompt);

while (response.hasToolCalls()) {
	ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response);
	if (result.returnDirect()) {
		break; // the tool results are the answer, see Return Direct
	}
	prompt = new Prompt(result.conversationHistory(), options);
	response = chatModel.call(prompt);
}
```

- `ToolCallingManager` 负责执行工具调用。Spring Boot 会自动配置一个 `DefaultToolCallingManager`；如果不使用 Spring Boot，请用 `ToolCallingManager.builder().build()` 构建一个。

- `executeToolCalls(prompt, response)` 执行模型请求的工具，并返回一个 `ToolExecutionResult`。

- `result.conversationHistory()` 保存了提示词的消息、模型的工具调用请求以及工具结果。可以把它用作下一次提示词的消息。

- 当所有被调用的工具都直接返回其结果时，`result.returnDirect()` 为 `true`，参见[[Tool Calling with ChatModel#直接返回（Return Direct）|直接返回]]。

> [!quote]- 英文原文
> - `ToolCallingManager` executes the tool calls. Spring Boot auto-configures a `DefaultToolCallingManager`; without Spring Boot, build one with `ToolCallingManager.builder().build()`.
>
> - `executeToolCalls(prompt, response)` executes the tools that the model asked for and returns a `ToolExecutionResult`.
>
> - `result.conversationHistory()` holds the messages of the prompt, the model’s tool call request and the tool results. Use it as the messages of the next prompt.
>
> - `result.returnDirect()` is `true` when all the called tools return their result directly, see [[Tool Calling with ChatModel#直接返回（Return Direct）|Return Direct]].

### 流式处理（Streaming）

使用 `stream()` 时，请先用 `MessageAggregator` 聚合每一轮的各个数据块，然后再检查是否有工具调用。在聚合的同时，你可以把这些数据块转发出去，例如转发到服务器发送事件（SSE）端点：

> [!quote]- 英文原文
> With `stream()`, aggregate the chunks of each round with `MessageAggregator` before you check for tool calls. You can pass the chunks on, for example to a server-sent events endpoint, while they are aggregated:

[drivingTheLoopManuallyStreaming](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingWithChatModelTest.drivingTheLoopManuallyStreaming)  ^09g1mo

```java
Prompt prompt = new Prompt("What is the weather in Amsterdam and Paris?", options);

while (true) {
	AtomicReference<ChatResponse> aggregated = new AtomicReference<>();
	new MessageAggregator()
		.aggregate(chatModel.stream(prompt).doOnNext(chunk -> forwardToClient(chunk)), aggregated::set)
		.blockLast();

	ChatResponse response = aggregated.get();
	if (!response.hasToolCalls()) {
		break;
	}
	ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response);
	if (result.returnDirect()) {
		break;
	}
	prompt = new Prompt(result.conversationHistory(), options);
}
```

关于在 `ChatClient` 及其 advisor 中使用相同模式，请参阅 [[ToolCallingAdvisor#用户控制的流式处理（User-Controlled Streaming）|ToolCallingAdvisor：用户控制的流式处理]]。

> [!quote]- 英文原文
> For the same pattern with `ChatClient` and its advisors, see [[ToolCallingAdvisor#用户控制的流式处理（User-Controlled Streaming）|ToolCallingAdvisor: User-Controlled Streaming]].

## 工具上下文（Tool Context）

工具上下文会将不面向模型的数据（例如租户 id）传递给工具。请在选项中设置它：

> [!quote]- 英文原文
> Tool context passes data that is not meant for the model, such as a tenant id, to the tools. Set it in the options:

```java
OpenAiChatOptions options = OpenAiChatOptions.builder()
	.model("gpt-5.4-mini")
	.toolCallbacks(ToolCallbacks.from(new CustomerTools()))
	.toolContext(Map.of("tenantId", "acme"))
	.build();

chatModel.call(new Prompt("Tell me about customer 42", options));
```

与工具一样，请求选项中的工具上下文会替换默认的工具上下文。有关工具如何读取它，请参阅[[Tool Specification Reference#工具上下文（Tool Context）|工具上下文]]。

> [!quote]- 英文原文
> Like the tools, the tool context of request options replaces the default one. See [[Tool Specification Reference#工具上下文（Tool Context）|Tool Context]] for how a tool reads it.

## 直接返回（Return Direct）

`executeToolCalls(…)` 会遵循工具的 `returnDirect` 标志。只有当该轮中调用的每个工具都设置了 `returnDirect = true` 时，`ToolExecutionResult.returnDirect()` 才为 `true`。此时工具结果就是答案，你可以跳过下一次模型调用。有关如何在工具上设置这个标志，请参阅[[Tool Specification Reference#直接返回（Return Direct）|直接返回]]。

> [!quote]- 英文原文
> `executeToolCalls(…​)` honors the `returnDirect` flag of the tools. `ToolExecutionResult.returnDirect()` is `true` only when every tool called in that round has `returnDirect = true`. The tool results are then the answer, and you skip the next model call. See [[Tool Specification Reference#直接返回（Return Direct）|Return Direct]] for how to set the flag on a tool.

## 另请参阅（See Also）

- [[Tool Calling|工具调用]]，即 `ChatClient` 路径

- [[ToolCallingAdvisor|`ToolCallingAdvisor`]]，它为 `ChatClient` 运行循环

- [[Upgrading to 2.0#工具调用（Tool Calling）|将工具调用从 1.x 升级到 2.0]]

> [!quote]- 英文原文
> - [[Tool Calling]], the `ChatClient` path
>
> - [[ToolCallingAdvisor|`ToolCallingAdvisor`]], which runs the loop for `ChatClient`
>
> - [[Upgrading to 2.0#工具调用（Tool Calling）|Upgrading Tool Calling from 1.x to 2.0]]

**来源**：[Tool Calling with ChatModel](https://docs.spring.io/spring-ai/reference/tools/chatmodel.html) · Spring AI 2.1.1 · 译于 2026-12-20
