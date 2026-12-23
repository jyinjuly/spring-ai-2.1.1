---
title: 工具调用循环
source: https://docs.spring.io/spring-ai/reference/tools/loop.html
source_title: The Tool Calling Loop
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工具调用循环（The Tool Calling Loop）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 工具调用循环（The Tool Calling Loop）

当你对 `ChatClient` 请求调用 `.call()` 或 `.stream()` 时，请求会流经 advisor 链。由 `DefaultChatClient` 自动注册的 `ToolCallingAdvisor` 负责工具执行的生命周期：

> [!quote]- 英文原文
> When you call `.call()` or `.stream()` on a `ChatClient` request, the request flows through the advisor chain.
> `ToolCallingAdvisor` — auto-registered by `DefaultChatClient` — owns the tool execution lifecycle:

![工具调用 advisor 流程](<assets/The Tool Calling Loop 01.png>)

*图 1 — 工具调用 advisor 流程（Tool Calling Advisor Flow）*

1. advisor 将请求发送给模型，并附带所有已注册的工具定义。

2. 模型决定是否调用任何工具，并返回响应。

3. 如果响应中包含工具调用，advisor 会：

    1. 把它们交给 `ToolCallingManager`，后者找到匹配的 `ToolCallback` 并执行它。

    2. 将工具结果追加到对话历史中。

    3. 将更新后的历史发送回模型。

4. 第 2–3 步重复执行，直到模型产生一个不含工具调用的响应；该响应会返回给调用方。

> [!quote]- 英文原文
> 1. The advisor sends the request to the model with all registered tool definitions included.
>
> 2. The model decides whether to call any tools and returns a response.
>
> 3. If the response contains tool calls, the advisor:
>
>     1. Hands them to `ToolCallingManager`, which finds the matching `ToolCallback` and executes it.
>
>     2. Appends the tool results to the conversation history.
>
>     3. Sends the updated history back to the model.
>
> 4. Steps 2–3 repeat until the model produces a response without tool calls; that response is returned to the caller.

阻塞（`.call()`）和流式（`.stream()`）两种模式都得到完全支持。

> [!quote]- 英文原文
> Both blocking (`.call()`) and streaming (`.stream()`) modes are fully supported.

`ToolCallingAdvisor` 是一个**递归 advisor**——它在循环的每一次迭代中重新进入下游 advisor 链。同一机制也驱动结构化输出的校验重试以及任何其他循环型 advisor 模式。关于底层模式，请参阅[[Recursive Advisors|递归 advisor]]。

> [!quote]- 英文原文
> `ToolCallingAdvisor` is a **recursive advisor** — it re-enters the downstream advisor chain on each iteration of the loop.
> The same mechanism drives structured-output validation retries and any other looped advisor pattern.
> See [[Recursive Advisors]] for the underlying pattern.

`DefaultChatClient` 强制要求链中**至多只能存在一个 `ToolAdvisor`**。尝试注册第二个会以明确的错误失败。

> [!quote]- 英文原文
> `DefaultChatClient` enforces that **at most one `ToolAdvisor` is present** in the chain.
> Attempting to register a second one fails with an explicit error.

关于 `ToolCallingAdvisor` 完整的 builder API、钩子方法和配置选项，请参阅 [[ToolCallingAdvisor]]。

> [!quote]- 英文原文
> For the full `ToolCallingAdvisor` builder API, hook methods, and configuration options, see [[ToolCallingAdvisor]].

### 流式工具调用参数（Streaming Tool Call Arguments）

进行流式传输时，如果聊天模型的 API 会流式传输工具调用参数（Anthropic、OpenAI Chat Completions 与 Responses、Amazon Bedrock Converse、DeepSeek），它们也会将这些参数流式传输给调用方，这样 UI 就能在模型仍在书写参数的同时，显示模型正在调用哪个工具以及它的参数。每个参数增量都以一个数据块的形式到达，该数据块包含一个被标记为部分（partial）的 `ToolCallPart`（参见 `StreamingParts`），其中带有该调用的 id 和 name，以及仅包含新增部分的参数片段。一个调用的第一个增量可能已经携带参数，也可能尚未携带。把各个片段拼接起来就是该调用的参数，而单个片段通常不是有效的 JSON。完整的工具调用仍可能略有差异：例如 Bedrock 会把不带参数的调用补全为 `{}`。如果某个调用的 id 和 name 分别在两个增量中到达——某些 OpenAI 兼容的服务器会这样发送——那么 OpenAI Chat Completions 或 DeepSeek 不会流出任何增量，只有完整的工具调用会到达。

> [!quote]- 英文原文
> When streaming, the chat models whose API streams tool call arguments (Anthropic, OpenAI Chat Completions and Responses, Amazon Bedrock Converse, DeepSeek) also stream them to the caller, so that a UI can show which tool the model is calling, and its arguments, while the model is still writing them.
> Each argument delta arrives as a chunk holding a `ToolCallPart` marked partial (see `StreamingParts`), with the id and name of the call and only the new arguments fragment.
> The first delta of a call may already carry arguments, or none yet.
> Joined, the fragments of a call are its arguments, while a single fragment is usually not valid JSON.
> The complete tool call can still differ slightly: Bedrock, for instance, completes a call without arguments to `{}`.
> A call whose id and name arrive on separate deltas, as some OpenAI-compatible servers send them, streams no deltas from OpenAI Chat Completions or DeepSeek, and only its complete tool call arrives.

部分的 `ToolCallPart` 并不是工具调用：`AssistantMessage.getToolCalls()` 和 `hasToolCalls()` 会跳过它，因此 `ToolCallingManager` 永远不会执行它；`MessageAggregator` 也不会聚合它，因此记忆 advisor 永远不会持久化它。聊天模型会在同一响应的稍后部分发出完整的工具调用，`ToolCallingAdvisor` 会执行它，并像之前一样将该数据块排除在流之外。

> [!quote]- 英文原文
> A partial `ToolCallPart` is not a tool call: `AssistantMessage.getToolCalls()` and `hasToolCalls()` skip it, so `ToolCallingManager` never executes it, and `MessageAggregator` does not aggregate it, so a memory advisor never persists it.
> The chat model emits the complete tool call later in the same response, and `ToolCallingAdvisor` executes it and keeps that chunk out of the stream as before.

```java
chatClient.prompt("Write a hello world script to hello.py")
    .tools(new FileTools())
    .stream()
    .chatResponse()
    .subscribe(response -> response.getResults().forEach(generation -> {
        for (MessagePart part : generation.getOutput().getParts()) {
            if (part instanceof ToolCallPart toolCallPart && StreamingParts.isPartial(part)) {
                ToolCall delta = toolCallPart.toolCall();
                ui.showToolCallProgress(delta.id(), delta.name(), delta.arguments());
            }
        }
    }));
```

`.stream().content()` 不受影响：参数增量的数据块不携带任何文本。

> [!quote]- 英文原文
> `.stream().content()` is not affected: the argument delta chunks carry no text.

## 记忆与工具循环（Memory and the Tool Loop）

> [!note] 说明
> `MessageChatMemoryAdvisor` 和 `ChatMemory` API 自 2.1.0 起已废弃，将在 3.0.0 中移除，请改用[[Session API|会话记忆]]；参见[[Chat Memory to Session Memory|迁移到会话记忆]]。会话记忆 advisor 默认位于循环内部；参见 [[ChatClient Integration|ChatClient 集成]]。

> [!quote]- 英文原文
> `MessageChatMemoryAdvisor` and the `ChatMemory` API are deprecated since 2.1.0, for removal in 3.0.0, in favor of [[Session API|session memory]]; see [[Chat Memory to Session Memory|Migrating to Session Memory]].
> The session memory advisor sits inside the loop by default; see [[ChatClient Integration]].

你将 `MessageChatMemoryAdvisor` 相对于 `ToolCallingAdvisor` 放在什么位置（默认 order 为 `HIGHEST_PRECEDENCE + 300`），决定了记忆存储能捕获多少对话上下文。

> [!quote]- 英文原文
> Where you place `MessageChatMemoryAdvisor` relative to `ToolCallingAdvisor` (default order `HIGHEST_PRECEDENCE + 300`) determines how much conversation context the memory store captures.

### 循环之外（默认）（Outside the Loop (default)）

`MessageChatMemoryAdvisor` 的默认 order 是 `HIGHEST_PRECEDENCE + 200`——低于 `ToolCallingAdvisor`，这使记忆 advisor 位于循环**之外**。该记忆 advisor 会：

> [!quote]- 英文原文
> `MessageChatMemoryAdvisor`’s default order is `HIGHEST_PRECEDENCE + 200` — lower than `ToolCallingAdvisor`, which places it **outside** the loop.
> The memory advisor:

- 在循环开始前加载一次历史记录。

- 循环完成后，只持久化最终的用户消息和最终的助手消息。

- 从不查看工具调用请求或工具响应消息。

> [!quote]- 英文原文
> - Loads history once before the loop starts.
>
> - Persists only the final user message and the final assistant message after the loop completes.
>
> - Never sees tool call requests or tool response messages.

这是安全的默认行为，适用于每一种 `ChatMemoryRepository` 实现。它也与 Spring AI 1.x 的行为一致：在 1.x 中，工具循环位于每个 `ChatModel` 内部，记忆无法观察工具消息。

> [!quote]- 英文原文
> This is the safe default and works with every `ChatMemoryRepository` implementation.
> It also matches the behavior of Spring AI 1.x, where the tool loop was internal to each `ChatModel` and memory could not observe tool messages.

```java
var chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())  // outside the loop by default
    .build();
```

### 循环之内（Inside the Loop）

为了让模型在后续轮次中获得完整的工具对话记录——从而能够推演已经尝试过什么、调用了哪些工具以及它们返回了什么——请给记忆 advisor 一个大于 `ToolCallingAdvisor.DEFAULT_ORDER` 的 order，把它放在循环**内部**：

> [!quote]- 英文原文
> To give the model the full tool transcript on subsequent turns — so it can reason about what was already tried, which tools were called, and what they returned — place the memory advisor **inside** the loop by giving it an order greater than `ToolCallingAdvisor.DEFAULT_ORDER`:

```java
var chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory)
    .order(BaseAdvisor.HIGHEST_PRECEDENCE + 400)  // inside (after) ToolCallingAdvisor
    .build();

var chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(chatMemoryAdvisor)
    .build();
```

为避免重复写入，当记忆 advisor 位于循环内部时，必须禁用 `ToolCallingAdvisor` 内部的对话历史。对于自动注册的 `ToolCallingAdvisor`，这是自动完成的——`DefaultChatClient` 会检测循环内部的任何 `MemoryAdvisor`，并在无需额外配置的情况下禁用内部历史。如果你手动构造 `ToolCallingAdvisor`，请自行在 builder 上调用 `.disableInternalConversationHistory()`。

> [!quote]- 英文原文
> To avoid duplicate writes, `ToolCallingAdvisor`’s internal conversation history must be disabled when a memory advisor sits inside the loop.
> **With the auto-registered `ToolCallingAdvisor`**, this is automatic — `DefaultChatClient` detects any `MemoryAdvisor` inside the loop and disables internal history with no additional configuration.
> If you construct a `ToolCallingAdvisor` manually, call `.disableInternalConversationHistory()` on the builder yourself.

> [!note] 说明
> 禁用内部历史只会改变每一轮转发给链中其余部分的内容——[[Tool Specification Reference#工具调用限制（Tool Call Limits）|工具调用上限]]仍然会看到当前轮次的完整历史，因此即使记忆 advisor 嵌套在循环内部，上限也能正常工作。

> [!quote]- 英文原文
> Disabling internal history only changes what’s forwarded to the rest of the chain each round — [[Tool Specification Reference#工具调用限制（Tool Call Limits）|tool call limits]] still see the complete history for the current turn regardless, so limits keep working correctly with a memory advisor nested inside the loop.

![ToolCallingAdvisor 循环内部的 ChatMemoryAdvisor](<assets/The Tool Calling Loop 02.png>)

*图 2 — ToolCallingAdvisor 循环内部的 ChatMemoryAdvisor（ChatMemoryAdvisor inside the ToolCallingAdvisor loop）*

### 后端兼容性（Backend Compatibility）

并非每个 `ChatMemoryRepository` 都能持久化工具消息。该存储库必须知道如何将 `ToolResponseMessage` 和工具调用请求消息与普通的用户轮次和助手轮次一起序列化——而目前大多数实现只对后者建模。

> [!quote]- 英文原文
> Not every `ChatMemoryRepository` can persist tool messages.
> The repository has to know how to serialize `ToolResponseMessage` and tool call request messages alongside ordinary user and assistant turns — and most current implementations only model the latter.

截至 2.0，支持完整消息集合的内置存储库有：

- [[Chat Memory Repositories (Legacy)#内存存储库（In-Memory Repository）|InMemoryChatMemoryRepository]]

- [[Chat Memory Repositories (Legacy)#Redis 聊天记忆存储库（RedisChatMemoryRepository）|RedisChatMemoryRepository]]

- [[Chat Memory Repositories (Legacy)#Neo4j 聊天记忆存储库（Neo4j ChatMemoryRepository）|Neo4jChatMemoryRepository]]

> [!quote]- 英文原文
> As of 2.0, the built-in repositories that support the full message set are:
>
> - [[Chat Memory Repositories (Legacy)#内存存储库（In-Memory Repository）|InMemoryChatMemoryRepository]]
>
> - [[Chat Memory Repositories (Legacy)#Redis 聊天记忆存储库（RedisChatMemoryRepository）|RedisChatMemoryRepository]]
>
> - [[Chat Memory Repositories (Legacy)#Neo4j 聊天记忆存储库（Neo4j ChatMemoryRepository）|Neo4jChatMemoryRepository]]

它们中的任何一个都可以安全地用在循环内部。

> [!quote]- 英文原文
> Any of them is safe inside the loop.

> [!tip] 提示
> 如需具备完整工具消息支持、事件日志和感知轮次的压缩的 JDBC 持久化，请使用[[Session API|会话记忆]]及其 [[JDBC Session Repository|JDBC 存储库]]。

> [!quote]- 英文原文
> For JDBC-backed persistence with full tool-message support, an event log and turn-aware compaction, use [[Session API|Session Memory]] with its [[JDBC Session Repository|JDBC repository]].

## 用户控制的工具执行（User-Controlled Tool Execution）

自动注册的循环覆盖了大多数情况，但有些场景确实需要你自己掌控每一次迭代：

- 将工具执行置于外部批准步骤的门控之下。对于需要由人批准单个工具调用的情况，[[Tool Call Confirmation|工具调用确认]]会保留循环，只是将其暂停。

- 将中间进度转发到 SSE 或 WebSocket 端点。

- 在轮次之间应用条件逻辑。

- 根据侧信道信号停止循环。

> [!quote]- 英文原文
> The auto-registered loop covers most cases, but some scenarios genuinely need you to own each iteration:
>
> - Gating tool execution on an external approval step.
> For a person approving individual tool calls, [[Tool Call Confirmation]] keeps the loop and only pauses it.
>
> - Forwarding intermediate progress to an SSE or WebSocket endpoint.
>
> - Applying conditional logic between turns.
>
> - Stopping the loop based on a side-channel signal.

通过在请求上设置 `AdvisorParams.toolCallingAdvisorAutoRegister(false)` 来按调用选择退出。此后你需要负责检测 `ChatResponse` 中的工具调用，并通过 `ToolCallingManager` 执行它们：

> [!quote]- 英文原文
> Opt out per call by setting `AdvisorParams.toolCallingAdvisorAutoRegister(false)` on the request.
> You become responsible for detecting tool calls in the `ChatResponse` and executing them via `ToolCallingManager`:

[userControlledToolExecution](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.TheToolCallingLoopTest.userControlledToolExecution)  ^32ibap

```java
ChatClient chatClient = ...
ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();

ToolCallback[] tools = ToolCallbacks.from(new WeatherTools());
ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder().toolCallbacks(tools).build();

String question = "What is the weather in Amsterdam and Paris?";

// ToolCallingAdvisor disabled — no tool loop runs automatically
ChatClientResponse response = chatClient.prompt()
    .user(question)
    .tools(tools)
    .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
    .call()
    .chatClientResponse();

Prompt prompt = new Prompt(List.of(new UserMessage(question)), chatOptions);

// Drive the loop yourself — each iteration is observable and interruptible
while (response.chatResponse() != null && response.chatResponse().hasToolCalls()) {
    ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response.chatResponse());
    prompt = new Prompt(result.conversationHistory(), chatOptions);
    response = chatClient.prompt()
        .messages(result.conversationHistory())
        .tools(tools)
        .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
        .call()
        .chatClientResponse();
}
```

同样的模式也适用于流式 API：每一轮迭代的数据块 `Flux` 可以在被 `ChatClientMessageAggregator` 聚合的同时转发给订阅者。完整的流式版本请参阅[[ToolCallingAdvisor#用户控制的流式处理（User-Controlled Streaming）|用户控制的流式处理]]。

> [!quote]- 英文原文
> The same pattern applies to the streaming API, where each iteration’s chunk `Flux` can be forwarded to a subscriber while being aggregated with `ChatClientMessageAggregator`.
> See [[ToolCallingAdvisor#用户控制的流式处理（User-Controlled Streaming）|User-Controlled Streaming]] for the full streaming variant.

要为自动配置的 `ChatClient` 的所有调用全局禁用自动注册，请设置：

> [!quote]- 英文原文
> To disable auto-registration globally for every call from an auto-configured `ChatClient`, set:

```properties
spring.ai.chat.client.tool-calling.enabled=false
```

> [!note] 说明
> 在框架之外自己驱动循环，也会绕过对每一轮的观测，以及原本会在循环内部运行的 advisor。对于大多数需求——包括将中间进度流式传输到 UI——在循环**内部**放置一个自定义 advisor（参见[[The Tool Calling Loop#扩展循环：自定义 ToolAdvisor（Extending the Loop: Custom ToolAdvisor）|扩展循环]]）比完全选择退出更简单，也更可组合。

> [!quote]- 英文原文
> Driving the loop yourself outside the framework also bypasses the observation of each round and the advisors that would run inside the loop.
> For most needs — including streaming intermediate progress to a UI — placing a custom advisor **inside** the loop (see [[The Tool Calling Loop#扩展循环：自定义 ToolAdvisor（Extending the Loop: Custom ToolAdvisor）|Extending the Loop]]) is simpler and more composable than full opt-out.

## 扩展循环：自定义 ToolAdvisor（Extending the Loop: Custom ToolAdvisor）

工具循环并非黑盒。`ToolCallingAdvisor` 在定义明确的点上暴露了钩子方法，而 `DefaultChatClient` 的自动配置会透明地接受自定义实现。`ToolSearchToolCallingAdvisor` 正是使用这个扩展点来实现渐进式工具公开（progressive tool disclosure）的。

> [!quote]- 英文原文
> The tool loop is not a black box.
> `ToolCallingAdvisor` exposes hook methods at well-defined points, and `DefaultChatClient`’s auto-configuration accepts custom implementations transparently.
> This is the same extension point that `ToolSearchToolCallingAdvisor` uses to implement progressive tool disclosure.

`ToolAdvisor` 是一个标记接口：任何自定义的工具调用 advisor 都必须实现它，这样 `DefaultChatClient` 才能识别它、强制单一 advisor 约束，并注册它来替代默认实现。

> [!quote]- 英文原文
> `ToolAdvisor` is a marker interface: any custom tool call advisor must implement it so that `DefaultChatClient` recognizes it, enforces the single-advisor constraint, and registers it in place of the default.

### 钩子方法（Hook Methods）

基类 `ToolCallingAdvisor` 公开了五对受保护的钩子方法（call 和 stream 两条路径各一个）：

| 钩子 | 何时触发 |
| --- | --- |
| `doInitializeLoop` / `doInitializeLoopStream` | 一次，在第一次迭代之前 |
| `doBeforeCall` / `doBeforeStream` | 每次迭代之前 |
| `doAfterCall` / `doAfterStream` | 每次迭代之后 |
| `doFinalizeLoop` / `doFinalizeLoopStream` | 一次，在循环结束之后 |
| `doGetNextInstructionsForToolCall` / `doGetNextInstructionsForToolCallStream` | 工具执行后，用于构建下一次迭代的消息 |

> [!quote]- 英文原文
> The base `ToolCallingAdvisor` exposes five pairs of protected hook methods (one each for the call and stream paths):
>
> | Hook | When it fires |
> | --- | --- |
> | `doInitializeLoop` / `doInitializeLoopStream` | Once, before the first iteration |
> | `doBeforeCall` / `doBeforeStream` | Before each iteration |
> | `doAfterCall` / `doAfterStream` | After each iteration |
> | `doFinalizeLoop` / `doFinalizeLoopStream` | Once, after the loop ends |
> | `doGetNextInstructionsForToolCall` / `doGetNextInstructionsForToolCallStream` | After the tools ran, to build the messages of the next iteration |

`ToolSearchToolCallingAdvisor` 使用 `doInitializeLoop` 为工具集建立索引并增强系统消息，使用 `doBeforeCall` 仅注入目前已经发现的工具。任何自定义子类都遵循相同的模式。

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor` uses `doInitializeLoop` to index the tool set and augment the system message, and `doBeforeCall` to inject only the tools discovered so far.
> Any custom subclass follows the same pattern.

自定义循环的常见用例：

- **批准门控** — 在执行破坏性工具之前暂停，并等待人工确认。

- **可观测性** — 为每次工具调用向侧信道发出结构化事件。

- **预算控制** — 统计每个会话的 token 或 LLM 调用次数，并在超出限制时中止。

- **自定义工具解析** — 从启动时不可用的动态来源解析工具。

> [!quote]- 英文原文
> Common use cases for a custom loop:
>
> - **Approval gate** — pause before executing a destructive tool and wait for human confirmation.
>
> - **Observability** — emit structured events for each tool call to a side channel.
>
> - **Budget enforcement** — count tokens or LLM calls per session and abort if limits are exceeded.
>
> - **Custom tool resolution** — resolve tools from a dynamic source not available at startup.

### 自动配置集成（Auto-Configuration Integration）

自定义 `ToolAdvisor` 实现可以接入自动配置系统，而无需任何手动的 `ChatClient` 装配。扩展点是 `ToolCallingAdvisor.Builder<?>` bean。

> [!quote]- 英文原文
> Custom `ToolAdvisor` implementations plug into the auto-configuration system without requiring any manual `ChatClient` wiring.
> The extension point is the `ToolCallingAdvisor.Builder<?>` bean.

`ChatClientAutoConfiguration` 声明了一个由 `@ConditionalOnMissingBean` 保护的默认 `ToolCallingAdvisor.Builder<?>` bean。要替换它，请在一个**先于** `ChatClientAutoConfiguration` 运行的自动配置中注册你自己的 `ToolCallingAdvisor.Builder<?>` bean——类型声明为基类 `ToolCallingAdvisor.Builder<?>`：

> [!quote]- 英文原文
> `ChatClientAutoConfiguration` declares a default `ToolCallingAdvisor.Builder<?>` bean guarded by `@ConditionalOnMissingBean`.
> To replace it, register your own `ToolCallingAdvisor.Builder<?>` bean — typed as the base `ToolCallingAdvisor.Builder<?>` — in an auto-configuration that runs **before** `ChatClientAutoConfiguration`:

```java
@AutoConfiguration(beforeName = "org.springframework.ai.model.chat.client.autoconfigure.ChatClientAutoConfiguration")
@ConditionalOnProperty(prefix = "my.advisor", name = "enabled", havingValue = "true")
public class MyToolAdvisorAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    ToolCallingAdvisor.Builder<?> toolCallingAdvisorBuilder(ToolCallingManager toolCallingManager) {
        return MyCustomToolCallingAdvisor.builder()
            .toolCallingManager(toolCallingManager);
    }
}
```

随后，`ChatClient.Builder` 会使用你的自定义 builder 透明地自动注册你的 advisor。`ToolSearchToolCallingAdvisor` 的自动配置正是使用这一机制。你的 builder 必须重写 `newCopy()` 和 `copy()`，就像[[ToolCallingAdvisor#子类示例（Subclass Example）|子类示例]]中那样。`ChatClient` 会为每个请求在 builder 上调用 `copy()`；如果没有这些重写，它自动注册的会是一个普通的 `ToolCallingAdvisor`，而不是你的子类。

> [!quote]- 英文原文
> `ChatClient.Builder` then uses your custom builder to auto-register your advisor transparently.
> `ToolSearchToolCallingAdvisor`’s auto-configuration uses exactly this mechanism.
> Your builder must override `newCopy()` and `copy()`, as in the [[ToolCallingAdvisor#子类示例（Subclass Example）|subclass example]].
> `ChatClient` calls `copy()` on the builder for every request; without the overrides, it auto-registers a plain `ToolCallingAdvisor` instead of your subclass.

关于 `ToolCallingAdvisor` 完整的 builder API 和钩子签名，请参阅 [[ToolCallingAdvisor]]。

> [!quote]- 英文原文
> For the full `ToolCallingAdvisor` builder API and hook signatures, see [[ToolCallingAdvisor]].

## 停止与观测循环（Stopping and Observing the Loop）

循环会一直运行，直到模型给出最终答案。要提前结束它——例如通过停止按钮，或在预算耗尽时——循环内部的 advisor 可以在每次模型请求之前检查一个信号。

> [!quote]- 英文原文
> The loop runs until the model produces a final answer.
> To end it early, for example from a stop button or when a budget is used up, an advisor inside the loop can check a signal before each model request.

> [!tip] 提示 — 社区：Spring AI Agent Utils
> [[Agent Utils (Community)#停止并观察循环（Stopping and Observing the Loop）|Spring AI Agent Utils]] 提供了 `InterruptAdvisor`，它可以做到这一点，还提供了观测每次工具调用的 `ToolCallListener`。

> [!quote]- 英文原文
> Community: Spring AI Agent Utils
>
> [[Agent Utils (Community)#停止并观察循环（Stopping and Observing the Loop）|Spring AI Agent Utils]] provides `InterruptAdvisor`, which does this, and `ToolCallListener`, which observes every tool call.

**来源**：[The Tool Calling Loop](https://docs.spring.io/spring-ai/reference/tools/loop.html) · Spring AI 2.1.1 · 译于 2026-12-20
