---
title: 工具调用 Advisor
source: https://docs.spring.io/spring-ai/reference/tools/tool-calling-advisor.html
source_title: ToolCallingAdvisor
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工具调用 Advisor（ToolCallingAdvisor）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`ToolCallingAdvisor` 是递归 advisor，负责管理 Spring AI 2.0 中工具执行的整个生命周期。它由 `DefaultChatClient` 自动注册，并驱动请求/响应循环，直到模型产生一个不含工具调用的响应。

> [!quote]- 英文原文
> `ToolCallingAdvisor` is the recursive advisor that owns the tool execution lifecycle in Spring AI 2.0. It is auto-registered by `DefaultChatClient` and drives the request/response loop until the model produces a response without tool calls.

本页是 builder API、配置选项、钩子方法和扩展模式的参考。关于该循环的概念性概述，参见[[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|工具调用循环]]。关于更广泛的递归 advisor 模式，参见[[Recursive Advisors|递归 Advisor]]。

> [!quote]- 英文原文
> This page is the reference for the builder API, configuration options, hook methods, and extension patterns. For the conceptual overview of the loop, see [[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|The Tool Calling Loop]]. For the broader recursive-advisor pattern, see [[Recursive Advisors]].

## 概述（Overview）

`ToolCallingAdvisor` 同时实现了 `CallAdvisor` 和 `StreamAdvisor`，以及 `ToolAdvisor` 标记接口。`DefaultChatClient` 正是借助该标记接口来确保 advisor 链中至多只有一个工具 advisor——参见[[ToolCallingAdvisor#单一 ToolAdvisor 不变量（Single-ToolAdvisor Invariant）|单一 ToolAdvisor 不变量]]。

> [!quote]- 英文原文
> `ToolCallingAdvisor` implements both `CallAdvisor` and `StreamAdvisor`, plus the `ToolAdvisor` marker interface. The marker interface is what `DefaultChatClient` uses to enforce that at most one tool advisor is present in the chain — see [[ToolCallingAdvisor#单一 ToolAdvisor 不变量（Single-ToolAdvisor Invariant）|Single-ToolAdvisor Invariant]].

默认的 `ToolCallingAdvisor.DEFAULT_ORDER` 是 `Ordered.HIGHEST_PRECEDENCE + 300`。这高于 `MessageChatMemoryAdvisor` 的默认顺序（`HIGHEST_PRECEDENCE + 200`），因此默认情况下记忆 advisor 位于工具循环**外部**。参见[[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|记忆与工具循环]]。

> [!quote]- 英文原文
> The default `ToolCallingAdvisor.DEFAULT_ORDER` is `Ordered.HIGHEST_PRECEDENCE + 300`. This is higher than the default `MessageChatMemoryAdvisor` order (`HIGHEST_PRECEDENCE + 200`), which places memory advisors **outside** the tool loop by default. See [[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|Memory and the Tool Loop]].

> [!note] 说明
> `MessageChatMemoryAdvisor` 和 `ChatMemory` API 自 2.1.0 起已弃用，将在 3.0.0 中移除，建议改用[[Session API|会话记忆]]；另见[[Chat Memory to Session Memory|迁移到会话记忆]]。

> [!quote]- 英文原文
> `MessageChatMemoryAdvisor` and the `ChatMemory` API are deprecated since 2.1.0, for removal in 3.0.0, in favor of [[Session API|session memory]]; see [[Chat Memory to Session Memory|Migrating to Session Memory]].

## 构建器（Builder）

通过 `ToolCallingAdvisor.builder()` 构造一个 `ToolCallingAdvisor`：

> [!quote]- 英文原文
> Construct a `ToolCallingAdvisor` via `ToolCallingAdvisor.builder()`:

```java
var toolCallingAdvisor = ToolCallingAdvisor.builder()
    .toolCallingManager(toolCallingManager)
    .advisorOrder(BaseAdvisor.HIGHEST_PRECEDENCE + 300)
    .build();

var chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(toolCallingAdvisor)
    .build();
```

> [!note] 说明
> 大多数应用不会直接构造 `ToolCallingAdvisor`——`DefaultChatClient` 会自动注册一个带有合理默认值的实例。只有需要非默认设置，或者要用自定义子类替换它时，才需要手动构造。

> [!quote]- 英文原文
> Most applications don’t construct `ToolCallingAdvisor` directly — `DefaultChatClient` auto-registers one with sensible defaults. Construct it manually only when you need non-default settings or you’re replacing it with a custom subclass.

### Builder 选项（Builder Options）

| 选项                                                                 | 描述                                                                                                                                                              | 默认值                                                                  |
| ------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------- |
| `toolCallingManager(ToolCallingManager)`                           | 用于执行工具调用的 `ToolCallingManager` 实例。                                                                                                                              | 自动构建的实例                                                              |
| `toolExecutionEligibilityChecker(ToolExecutionEligibilityChecker)` | 判断某个模型响应是否应触发另一次工具调用迭代的谓词。默认检查 `chatResponse.hasToolCalls()`。可覆盖它来应用提供方特定的停止原因逻辑（例如除是否存在工具调用之外，再检查 finish-reason 字段）。                                           | `chatResponse → chatResponse != null && chatResponse.hasToolCalls()` |
| `advisorOrder(int)`                                                | 该 advisor 在链中被应用的顺序。必须大于 `BaseAdvisor.HIGHEST_PRECEDENCE` 且小于 `BaseAdvisor.LOWEST_PRECEDENCE`。它决定了哪些其他 advisor 运行在循环内部、哪些运行在外部。                                 | `HIGHEST_PRECEDENCE + 300`                                           |
| `conversationHistoryEnabled(boolean)`                              | 该 advisor 是否在内部跨迭代维护对话历史。为 `true`（默认值）时，循环内的每次 LLM 调用都会收到此前所有工具调用与响应的完整历史，这些历史由 advisor 自身管理。为 `false` 时，advisor 只转发最新一条消息——当循环内有 `MemoryAdvisor` 接管历史管理时，这很有用。 | `true`                                                               |
| `disableInternalConversationHistory()`                             | `conversationHistoryEnabled(false)` 的快捷方式。                                                                                                                      | —                                                                    |

> [!quote]- 英文原文
> | Option | Description | Default |
> | --- | --- | --- |
> | `toolCallingManager(ToolCallingManager)` | The `ToolCallingManager` instance used to execute tool calls. | Auto-built instance |
> | `toolExecutionEligibilityChecker(ToolExecutionEligibilityChecker)` | Predicate that decides whether a model response should trigger another tool-call iteration. The default checks `chatResponse.hasToolCalls()`. Override to apply provider-specific stop-reason logic (e.g. checking a finish-reason field in addition to tool-call presence). | `chatResponse → chatResponse != null && chatResponse.hasToolCalls()` |
> | `advisorOrder(int)` | Order in which the advisor is applied in the chain. Must be greater than `BaseAdvisor.HIGHEST_PRECEDENCE` and less than `BaseAdvisor.LOWEST_PRECEDENCE`. Determines which other advisors run inside vs. outside the loop. | `HIGHEST_PRECEDENCE + 300` |
> | `conversationHistoryEnabled(boolean)` | Whether the advisor maintains conversation history internally across iterations. When `true` (the default), each LLM call inside the loop receives the full history of previous tool calls and responses, managed by the advisor itself. When `false`, the advisor only forwards the latest message — useful when a `MemoryAdvisor` inside the loop is taking over history management. | `true` |
> | `disableInternalConversationHistory()` | Shortcut for `conversationHistoryEnabled(false)`. | — |

### 工具执行资格检查器（ToolExecutionEligibilityChecker）

`ToolExecutionEligibilityChecker` 是一个 `Function<ChatResponse, Boolean>`，因此可以用 lambda 实现它的 `apply` 方法：

> [!quote]- 英文原文
> `ToolExecutionEligibilityChecker` is a `Function<ChatResponse, Boolean>`, so a lambda implements its `apply` method:

```java
public interface ToolExecutionEligibilityChecker extends Function<ChatResponse, Boolean> {

    default boolean isToolCallResponse(@Nullable ChatResponse chatResponse) {
        return chatResponse != null && apply(chatResponse);
    }
}
```

`isToolCallResponse` 对 `null` 响应返回 `false`，因此该函数永远不会收到 `null`。

> [!quote]- 英文原文
> `isToolCallResponse` returns `false` for a `null` response, so the function never receives `null`.

默认检查器会在响应带有工具调用时触发下一次迭代。可以覆盖它来实现提供方特定的行为：

> [!quote]- 英文原文
> The default checker fires the next iteration whenever the response carries tool calls. Override it for provider-specific behavior:

```java
ToolExecutionEligibilityChecker strictChecker = response ->
    response.hasToolCalls()
        && response.getResult().getMetadata().getFinishReasonCategory() == FinishReasonCategory.TOOL_CALL;

var advisor = ToolCallingAdvisor.builder()
    .toolExecutionEligibilityChecker(strictChecker)
    .build();
```

### 对话历史行为（Conversation History Behavior）

默认情况下，`ToolCallingAdvisor` 会在其循环内部保留完整的对话历史（用户消息、模型响应、工具调用请求、工具响应）。之后的每次迭代都会把完整历史发送给模型。

> [!quote]- 英文原文
> By default, `ToolCallingAdvisor` keeps the full conversation history (user message, model responses, tool call requests, tool responses) inside its loop. Each subsequent iteration sends the model the complete history.

当记忆位于循环**外部**时，这是正确的行为，因为外层记忆 advisor 只会看到最终的 user/assistant 交互——每次迭代的历史是 ToolCallingAdvisor 自己的内部事务。

> [!quote]- 英文原文
> This is the right behavior when memory sits **outside** the loop, because the outer memory advisor only ever sees the final user/assistant exchange — the per-iteration history is `ToolCallingAdvisor’s private concern.

在以下情况下，请设置 `disableInternalConversationHistory()`：

- 你要把一个 `MemoryAdvisor` 放在循环**内部**（它将自行管理每次迭代的历史）。

- 你正在自己驱动循环，并且只希望转发最新的消息。

> [!quote]- 英文原文
> Set `disableInternalConversationHistory()` when:
>
> - You’re placing a `MemoryAdvisor` **inside** the loop (it will manage per-iteration history itself).
>
> - You’re driving the loop yourself and want only the latest message forwarded.

```java
var toolCallingAdvisor = ToolCallingAdvisor.builder()
    .disableInternalConversationHistory()  // memory advisor inside the loop handles history
    .advisorOrder(BaseAdvisor.HIGHEST_PRECEDENCE + 300)
    .build();

var chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory)
    .order(BaseAdvisor.HIGHEST_PRECEDENCE + 400)  // inside the loop
    .build();

var chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(chatMemoryAdvisor, toolCallingAdvisor)
    .build();
```

> [!tip] 提示
> 使用自动注册的 `ToolCallingAdvisor` 时，`DefaultChatClient` 会检测到任何放在循环内部的 `MemoryAdvisor`，并自动禁用内部历史——你不需要自己调用 `disableInternalConversationHistory()`。只有直接构造 `ToolCallingAdvisor` 时，才需要手动调用。参见[[The Tool Calling Loop#循环之内（Inside the Loop）|记忆：位于循环内部]]。

> [!quote]- 英文原文
> With the auto-registered `ToolCallingAdvisor`, `DefaultChatClient` detects any `MemoryAdvisor` placed inside the loop and disables internal history automatically — you don’t need to call `disableInternalConversationHistory()` yourself. The manual call is only needed when constructing `ToolCallingAdvisor` directly. See [[The Tool Calling Loop#循环之内（Inside the Loop）|Memory: Inside the Loop]].

## 钩子方法（Hook Methods）

`ToolCallingAdvisor` 在循环中定义良好的位置暴露了受保护的钩子方法。子类可以覆盖这些钩子来自定义行为，而无需重新实现整个循环。

> [!quote]- 英文原文
> `ToolCallingAdvisor` exposes protected hook methods at well-defined points in the loop. Subclasses override these hooks to customize behavior without re-implementing the loop itself.

这些钩子分为平行的两个系列——一个用于调用（阻塞）路径，另一个用于流式（响应式）路径。自定义子类应覆盖相应的一对钩子，以同时处理两种模式。

> [!quote]- 英文原文
> There are two parallel families — one for the call (blocking) path and one for the stream (reactive) path. A custom subclass should override the relevant pair to handle both modes.

### 调用路径钩子（Call-Path Hooks）

```java
protected ChatClientRequest doInitializeLoop(
        ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain);

protected ChatClientRequest doBeforeCall(
        ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain);

protected ChatClientResponse doAfterCall(
        ChatClientResponse chatClientResponse, CallAdvisorChain callAdvisorChain);

protected ChatClientResponse doFinalizeLoop(
        ChatClientResponse chatClientResponse, CallAdvisorChain callAdvisorChain);

protected List<Message> doGetNextInstructionsForToolCall(
        ChatClientRequest chatClientRequest,
        ChatClientResponse chatClientResponse,
        ToolExecutionResult toolExecutionResult);
```

| 钩子                                 | 作用与调用时机                                                                                                                                                                                                          |
| ---------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `doInitializeLoop`                 | 在第一次迭代之前调用一次。用于设置会话作用域的状态（索引、缓存、增强的提示词）。                                                                                                                                                                         |
| `doBeforeCall`                     | 每次迭代之前调用。用于注入或移除工具、修改选项，或添加每次迭代的上下文。返回的请求就是发送给模型的请求。                                                                                                                                                             |
| `doAfterCall`                      | 每次迭代的模型响应之后调用。用于记录每次迭代的观测信息，或在循环决定是否继续之前转换响应。                                                                                                                                                                    |
| `doFinalizeLoop`                   | 循环结束后调用一次。用于上报汇总指标、清理会话状态，或附加最终转换。                                                                                                                                                                               |
| `doGetNextInstructionsForToolCall` | 决定下一次迭代向模型发送哪些消息。默认行为取决于 `conversationHistoryEnabled`：为 `true` 时返回完整对话历史；为 `false` 时只返回系统消息和最新的工具响应。这只影响转发给链中其余部分的内容——[[Tool Specification Reference#工具调用限制（Tool Call Limits）\| 工具调用限制]]始终基于当前轮次的完整历史来评估，与此设置无关。 |

> [!quote]- 英文原文
> | Hook | When and what for |
> | --- | --- |
> | `doInitializeLoop` | Once, before the first iteration. Use to set up session-scoped state (indexes, caches, augmented prompts). |
> | `doBeforeCall` | Before each iteration. Use to inject or remove tools, mutate options, or add per-iteration context. The returned request is what gets sent to the model. |
> | `doAfterCall` | After each iteration’s model response. Use to record per-iteration observations or transform the response before the loop decides whether to continue. |
> | `doFinalizeLoop` | Once, after the loop ends. Use to emit aggregate metrics, clean up session state, or attach a final transformation. |
> | `doGetNextInstructionsForToolCall` | Decides what messages the next iteration sends to the model. The default behavior depends on `conversationHistoryEnabled`: when `true`, returns the full conversation history; when `false`, returns only the system message and the latest tool response. This only affects what’s forwarded to the rest of the chain — [[Tool Specification Reference#工具调用限制（Tool Call Limits）\| tool call limit]] are always evaluated against the complete history for the current turn, independent of this setting. |

### 流式路径钩子（Stream-Path Hooks）

```java
protected ChatClientRequest doInitializeLoopStream(
        ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain);

protected ChatClientRequest doBeforeStream(
        ChatClientRequest chatClientRequest, StreamAdvisorChain streamAdvisorChain);

protected ChatClientResponse doAfterStream(
        ChatClientResponse chatClientResponse, StreamAdvisorChain streamAdvisorChain);

protected Flux<ChatClientResponse> doFinalizeLoopStream(
        Flux<ChatClientResponse> chatClientResponseFlux, StreamAdvisorChain streamAdvisorChain);

protected List<Message> doGetNextInstructionsForToolCallStream(
        ChatClientRequest chatClientRequest,
        ChatClientResponse chatClientResponse,
        ToolExecutionResult toolExecutionResult);
```

流式变体与调用变体语义相同。`doAfterStream` 作用于该次迭代各数据块聚合后的响应。`doFinalizeLoopStream` 只接收流式数据块之后发出的内容（例如用量修正或暂停的回复），因为数据块已经传递出去了；当工具直接返回结果或超过工具调用限制时，不会调用它。

> [!quote]- 英文原文
> The stream variants follow the same semantics as the call variants. `doAfterStream` operates on the response aggregated across the iteration’s chunks. `doFinalizeLoopStream` receives only the emissions that follow the streamed chunks, such as a usage correction or a paused reply, because the chunks have already been passed on; it is not called when a tool returns its result directly or a tool call limit is exceeded.

### 子类示例（Subclass Example）

`ToolSearchToolCallingAdvisor` 是 `ToolCallingAdvisor` 子类的一个具体例子。它覆盖 `doInitializeLoop` 和 `doInitializeLoopStream`，在会话开始时为工具集建立索引并增强系统消息；覆盖 `doBeforeCall` 和 `doBeforeStream`，在每次迭代时只注入目前已经发现的工具。循环的其余部分继承自基类。

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor` is a concrete example of a `ToolCallingAdvisor` subclass. It overrides `doInitializeLoop` and `doInitializeLoopStream` to index the tool set at session start and augment the system message, and `doBeforeCall` and `doBeforeStream` to inject only the tools discovered so far on each iteration. The rest of the loop is inherited from the base class.

```java
public class MyAuditingToolCallingAdvisor extends ToolCallingAdvisor {

    private final AuditService audit;

    protected MyAuditingToolCallingAdvisor(ToolCallingManager toolCallingManager,
            ToolExecutionEligibilityChecker toolExecutionEligibilityChecker, int advisorOrder,
            boolean conversationHistoryEnabled, AuditService audit) {
        super(toolCallingManager, toolExecutionEligibilityChecker, advisorOrder, conversationHistoryEnabled);
        this.audit = audit;
    }

    @Override
    protected ChatClientResponse doAfterCall(
            ChatClientResponse response, CallAdvisorChain chain) {
        var toolCalls = response.chatResponse().getResult().getOutput().getToolCalls();
        for (var call : toolCalls) {
            audit.recordIntent(call.name(), call.arguments());
        }
        return response;
    }

    public static Builder<?> builder() {
        return new Builder<>();
    }

    public static class Builder<T extends Builder<T>> extends ToolCallingAdvisor.Builder<T> {

        private AuditService audit;

        public T audit(AuditService audit) {
            this.audit = audit;
            return self();
        }

        @Override
        public MyAuditingToolCallingAdvisor build() {
            // Use the inherited fields from ToolCallingAdvisor.Builder via the protected getters.
            return new MyAuditingToolCallingAdvisor(
                getToolCallingManager(),
                getToolExecutionEligibilityChecker(),
                getAdvisorOrder(),
                isConversationHistoryEnabled(),
                audit);
        }

        @Override
        protected ToolCallingAdvisor.Builder<?> newCopy() {
            return new Builder<>();
        }

        @Override
        public ToolCallingAdvisor.Builder<?> copy() {
            Builder<?> copy = (Builder<?>) super.copy();
            copy.audit = this.audit;
            return copy;
        }
    }
}
```

自引用泛型模式（`Builder<T extends Builder<T>>`）让子类 builder 能链式调用继承来的 setter，而不会丢失子类类型。该 builder 覆盖了 `newCopy()` 和 `copy()`，因此它的副本仍然是带有相同 `audit` 值的 `MyAuditingToolCallingAdvisor.Builder`。当你为自动注册而注册该 builder 时，这是必需的，参见[[The Tool Calling Loop#自动配置集成（Auto-Configuration Integration）|自动配置集成]]。`ChatClient` 会为每个请求在 builder 上调用 `copy()`；如果没有这些覆盖，副本就是一个普通的 `ToolCallingAdvisor.Builder`，自动注册的 advisor 也就是普通的 `ToolCallingAdvisor`。

> [!quote]- 英文原文
> The self-referential generic pattern (`Builder<T extends Builder<T>>`) lets subclass builders chain inherited setters without losing the subclass type. The builder overrides `newCopy()` and `copy()`, so that a copy of it is still a `MyAuditingToolCallingAdvisor.Builder` with the same `audit` value. This is required when you register the builder for auto-registration, see [[The Tool Calling Loop#自动配置集成（Auto-Configuration Integration）|Auto-Configuration Integration]]. `ChatClient` calls `copy()` on the builder for every request; without the overrides, the copy is a plain `ToolCallingAdvisor.Builder`, and the auto-registered advisor is a plain `ToolCallingAdvisor`.

## 单一 ToolAdvisor 不变量（Single-ToolAdvisor Invariant）

`ToolAdvisor` 是一个标记接口。`DefaultChatClient` 用它来强制要求任意一条 advisor 链中至多只有一个工具 advisor。这一不变量可防止两个工具调用 advisor 叠加时产生的隐蔽重复执行缺陷。

> [!quote]- 英文原文
> `ToolAdvisor` is a marker interface. `DefaultChatClient` uses it to enforce that at most one tool advisor is present in any given advisor chain. The invariant prevents subtle double-execution bugs from stacking two tool-calling advisors.

具体来说：

- 自动注册的 `ToolCallingAdvisor` 就算作那一个。

- 如果你注册了一个实现 `ToolAdvisor` 的 advisor（例如自定义子类），`DefaultChatClient` 会跳过默认注册并使用你的那个——不变量得以保持。

- 如果你同时注册两个自定义的实现 `ToolAdvisor` 的 advisor，链的构建会快速失败，并给出明确的错误。

> [!quote]- 英文原文
> Practically:
>
> - The auto-registered `ToolCallingAdvisor` counts as the one.
>
> - If you register an advisor that implements `ToolAdvisor` (for example, a custom subclass), `DefaultChatClient` skips the default registration and uses yours — the invariant is preserved.
>
> - If you register two custom `ToolAdvisor`-implementing advisors at the same time, the chain construction fails fast with a clear error.

要在 Spring Boot 应用中替换默认实例，请通过自动配置注册你的子类——参见[[The Tool Calling Loop#自动配置集成（Auto-Configuration Integration）|自定义 ToolAdvisor：自动配置集成]]。

> [!quote]- 英文原文
> To replace the default in a Spring Boot application, register your subclass via auto-configuration — see [[The Tool Calling Loop#自动配置集成（Auto-Configuration Integration）|Custom ToolAdvisor: Auto-Configuration Integration]].

## 用户控制的流式处理（User-Controlled Streaming）

[[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|用户控制的工具执行]]介绍的是阻塞式变体；本节介绍流式。

> [!quote]- 英文原文
> [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|User-controlled tool execution]] covers the blocking variant; this section covers streaming.

用 `.stream()` 手动驱动循环时，每次迭代都会产生一个数据块 `Flux`。你可以使用 `ChatClientMessageAggregator` 聚合数据块以检测工具调用，同时仍然把原始流转发给下游订阅者（例如 SSE 端点）：

> [!quote]- 英文原文
> When driving the loop manually with `.stream()`, each iteration produces a chunk `Flux`. You aggregate the chunks for tool-call detection using `ChatClientMessageAggregator`, while still forwarding the raw stream to your downstream subscriber (e.g. an SSE endpoint):

[userControlledStreaming](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingAdvisorTest.userControlledStreaming)  ^grsquq

```java
ChatClient chatClient = ...
ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();

ToolCallback[] tools = ToolCallbacks.from(new WeatherTools());
ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder().toolCallbacks(tools).build();

String question = "What is the weather in Amsterdam and Paris?";
Prompt prompt = new Prompt(List.of(new UserMessage(question)), chatOptions);

AtomicReference<ChatClientResponse> ref = new AtomicReference<>();

new ChatClientMessageAggregator().aggregateChatClientResponse(
    chatClient.prompt()
        .messages(prompt.getInstructions())
        .tools(tools)
        .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
        .stream()
        .chatClientResponse()
        .doOnNext(chunk -> forwardToSse(chunk)),  // side-channel emission
    ref::set
).blockLast();

ChatClientResponse response = ref.get();

while (response.chatResponse() != null && response.chatResponse().hasToolCalls()) {
    ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response.chatResponse());
    prompt = new Prompt(result.conversationHistory(), chatOptions);

    AtomicReference<ChatClientResponse> nextRef = new AtomicReference<>();
    new ChatClientMessageAggregator().aggregateChatClientResponse(
        chatClient.prompt()
            .messages(result.conversationHistory())
            .tools(tools)
            .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
            .stream()
            .chatClientResponse()
            .doOnNext(chunk -> forwardToSse(chunk)),
        nextRef::set
    ).blockLast();

    response = nextRef.get();
}
```

这种模式很冗长。大多数情况下，你应当优先选择[[ToolCallingAdvisor#观测工具调用循环（Observing the Tool-Calling Loop）|在循环中放置自定义 advisor]]——这样可以保留框架的循环，只拦截数据块流。

> [!quote]- 英文原文
> This pattern is verbose. In most cases you should prefer [[ToolCallingAdvisor#观测工具调用循环（Observing the Tool-Calling Loop）|placing a custom advisor inside the loop]] — you keep the framework’s loop and only intercept the chunk stream.

## 观测工具调用循环（Observing the Tool-Calling Loop）

对于大多数观测类用例——把中间进度流式发送到 UI、把工具调用事件转发到审计日志、记录每次迭代的指标——都不需要禁用自动注册或自己驱动循环。只要给你的自定义 advisor 一个大于 `ToolCallingAdvisor.DEFAULT_ORDER` 的顺序，就能把它放在循环**内部**：

> [!quote]- 英文原文
> For most observation use cases — streaming intermediate progress to a UI, forwarding tool-call events to an audit log, recording per-iteration metrics — there’s no need to disable auto-registration or drive the loop yourself. Place your custom advisor **inside** the loop by giving it an order greater than `ToolCallingAdvisor.DEFAULT_ORDER`:

```java
public class ToolCallObservingAdvisor implements CallAdvisor, StreamAdvisor {

    private static final Logger logger = LoggerFactory.getLogger(ToolCallObservingAdvisor.class);

    private final Consumer<ChatClientResponse> observer;

    public ToolCallObservingAdvisor(Consumer<ChatClientResponse> observer) {
        this.observer = observer;
    }

    @Override
    public String getName() {
        return "ToolCallObservingAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 400;  // inside ToolCallingAdvisor (HIGHEST_PRECEDENCE + 300)
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        // Each iteration's request includes ToolResponseMessages from prior iterations
        request.prompt().getInstructions().forEach(msg -> logger.debug("Message: {}", msg));
        ChatClientResponse response = chain.nextCall(request);
        observer.accept(response);
        return response;
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
        // Observe every chunk including tool-call request chunks
        return chain.nextStream(request).doOnNext(observer);
    }
}
```

把观测 advisor 与自动注册的 `ToolCallingAdvisor` 一起注册：

> [!quote]- 英文原文
> Register the observing advisor alongside the auto-registered `ToolCallingAdvisor`:

[customizedAdvisorInsideLoop](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingAdvisorTest.customizedAdvisorInsideLoop)  ^x5hmd0

```java
var chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(new ToolCallObservingAdvisor(chunk -> forwardToSse(chunk)))
    .build();

String response = chatClient.prompt()
    .user("What is the weather in Amsterdam and Paris?")
    .tools(new WeatherTools())
    .call()
    .content();
```

`ToolCallObservingAdvisor` 在每次迭代时都会运行；主调用方收不到工具调用的数据块，因为 `ToolCallingAdvisor` 会把它们从返回的流中过滤掉，只有因[[Tool Call Confirmation|确认]]而暂停的回复例外。流式调用方仍然会收到工具调用的参数增量（argument delta），它们不算工具调用（参见[[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|流式工具调用参数]]）。

> [!quote]- 英文原文
> `ToolCallObservingAdvisor` runs on every iteration; the main caller does not receive the tool-call chunks because `ToolCallingAdvisor` filters them out of its returned stream, except a reply that is paused for [[Tool Call Confirmation|confirmation]]. A streaming caller still receives the tool call argument deltas, which are not tool calls (see [[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|Streaming Tool Call Arguments]]).

## 直接返回（Return Direct）

当工具的 `ToolMetadata` 中 `returnDirect = true` 时，`ToolCallingAdvisor` 会：

1. 照常执行工具调用。

2. 在 `ToolExecutionResult` 中检测到 `returnDirect` 标志。

3. 跳出循环。

4. 将工具执行结果直接作为 `ChatResponse` 返回给调用方，其 generation 的内容就是工具的输出。

> [!quote]- 英文原文
> When a tool’s `ToolMetadata` has `returnDirect = true`, `ToolCallingAdvisor`:
>
> 1. Executes the tool call as normal.
>
> 2. Detects the `returnDirect` flag in the `ToolExecutionResult`.
>
> 3. Breaks out of the loop.
>
> 4. Returns the tool execution result directly to the caller as a `ChatResponse` whose generation content is the tool’s output.

模型永远看不到工具结果——这一往返被跳过。当工具的输出就是最终答案（例如 RAG 检索），或者工具应当终止 agent 的推理循环时，这很有用。

> [!quote]- 英文原文
> The model never sees the tool result — the round-trip is skipped. This is useful when the tool’s output is the final answer (e.g. a RAG retrieval) or when the tool should terminate the agent’s reasoning loop.

> [!note] 说明
> 如果模型在单次迭代中请求多个工具调用，只有当**所有**被调用的工具都设置了 `returnDirect = true` 时，才会遵循 `returnDirect`。否则，结果会发送回模型，循环继续。关于如何在工具定义上声明该标志，参见[[Tool Specification Reference#直接返回（Return Direct）|直接返回]]。

> [!quote]- 英文原文
> If the model requests multiple tool calls in a single iteration, `returnDirect` is only honored if **all** the called tools have `returnDirect = true`. Otherwise the results are sent back to the model and the loop continues. See [[Tool Specification Reference#直接返回（Return Direct）|Return Direct]] for declaring the flag on tool definitions.

## 暂停等待确认（Pausing for Confirmation）

当 `ToolCallingManager` 通过抛出 `ToolCallConfirmationRequiredException` 报告某个工具调用需要人工确认时，`ToolCallingAdvisor` 会停止循环，不执行该回复中的任何调用。它把该回复返回给调用方，并在响应元数据的 `ToolCallDecisions.AWAITING_DECISION_METADATA_KEY` 下放入那些等待决定的调用的键。在流式模式下，最后一个数据块会携带工具调用和这些键，并保留该回复的结束原因（finish reason）。

> [!quote]- 英文原文
> When the `ToolCallingManager` reports that a tool call needs a person’s confirmation, by throwing `ToolCallConfirmationRequiredException`, `ToolCallingAdvisor` stops the loop without running any call of the reply. It returns the reply to the caller, with the keys of the calls that wait for a decision under `ToolCallDecisions.AWAITING_DECISION_METADATA_KEY` in the response metadata. When streaming, a last chunk carries the tool calls and the keys, and keeps the reply’s finish reason.

循环暂停期间，该 advisor 不保留任何状态。应用通过 `ToolCallingManager` 执行这些决定，并把工具结果作为下一次请求发送，从而启动一个新的循环。哪些调用需要确认是在 manager 上配置的，而不是在 advisor 上。参见[[Tool Call Confirmation|工具调用确认]]。

> [!quote]- 英文原文
> The advisor keeps no state while the loop is paused. The application runs the decisions through the `ToolCallingManager` and sends the tool results as its next request, which starts a new loop. Which calls need confirmation is configured on the manager, not on the advisor. See [[Tool Call Confirmation]].

## 退出自动注册（Opting Out of Auto-Registration）

要全局禁用 `ToolCallingAdvisor` 自动注册（对来自自动配置的 `ChatClient` 的每次调用都禁用）：

> [!quote]- 英文原文
> To disable `ToolCallingAdvisor` auto-registration globally (for every call from an auto-configured `ChatClient`):

```properties
spring.ai.chat.client.tool-calling.enabled=false
```

只对单次调用禁用它：

> [!quote]- 英文原文
> To disable it for a single call only:

```java
chatClient.prompt("What day is tomorrow?")
    .tools(new DateTimeTools())
    .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
    .call()
    .content();
```

关闭自动注册后，通过 `.tools(…)` 传入的工具仍会发送给模型，但响应中的工具调用**不会**被自动执行。此时你处于[[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|用户控制模式]]。

> [!quote]- 英文原文
> With auto-registration off, tools passed via `.tools(…​)` are sent to the model but tool calls in the response are **not** executed automatically. You’re then in [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|user-controlled mode]].

## 另请参阅（See Also）

- [[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|工具调用：工具调用循环]] — 概念性概述

- [[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|工具调用：记忆与工具循环]] — 循环内部/外部的顺序

- [[The Tool Calling Loop#扩展循环：自定义 ToolAdvisor（Extending the Loop: Custom ToolAdvisor）|工具调用：扩展循环]] — 自定义子类的自动配置扩展点

- [[Tool Search|工具搜索工具]] — `ToolSearchToolCallingAdvisor`，实现渐进式工具披露的具体子类

- [[Tool Call Confirmation|工具调用确认]] — 暂停循环，直到人工允许或拒绝工具调用

- [[Recursive Advisors|递归 Advisor]] — 底层的递归 advisor 模式

- [[Advisors|Advisor]] — 更广泛的 advisor 体系

> [!quote]- 英文原文
> - [[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|Tool Calling: The Tool Calling Loop]] — conceptual overview
>
> - [[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|Tool Calling: Memory and the Tool Loop]] — inside/outside ordering
>
> - [[The Tool Calling Loop#扩展循环：自定义 ToolAdvisor（Extending the Loop: Custom ToolAdvisor）|Tool Calling: Extending the Loop]] — auto-configuration extension point for custom subclasses
>
> - [[Tool Search|Tool Search Tool]] — `ToolSearchToolCallingAdvisor`, a concrete subclass implementing progressive tool disclosure
>
> - [[Tool Call Confirmation]] — pausing the loop until a person allows or denies tool calls
>
> - [[Recursive Advisors]] — the underlying recursive advisor pattern
>
> - [[Advisors]] — the broader advisor system

**来源**：[ToolCallingAdvisor](https://docs.spring.io/spring-ai/reference/tools/tool-calling-advisor.html) · Spring AI 2.1.1 · 译于 2026-12-20
