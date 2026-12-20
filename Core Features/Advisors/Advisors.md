---
title: Advisor 概述
source: https://docs.spring.io/spring-ai/reference/advisors/index.html
source_title: Advisors
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Advisor 概述（Advisors）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

每次 `ChatClient` 调用都由一条 advisor 链执行。advisor 是围绕模型调用运行的一个组件：它可以在模型看到请求之前修改请求，在你的代码看到响应之前修改响应，可以多次调用模型，或者完全不调用模型就给出回答。advisor 之于 `ChatClient`，正如过滤器之于 servlet 容器。

> [!quote]- 英文原文
> Every `ChatClient` call is executed by a chain of advisors. An advisor is a component that runs around the call to the model: it can change the request before the model sees it, change the response before your code sees it, call the model more than once, or answer without calling it at all. Advisors are to `ChatClient` what filters are to a servlet container.

`ChatClient` 的大多数功能都由 advisor 实现：[[ChatClient Integration|会话记忆]]、[[Retrieval Augmented Generation|检索增强生成]]、[[The Tool Calling Loop|工具调用循环]]、[[Schema Validation and Self-Correction|schema 校验]]、[[Guardrails|护栏]]以及日志记录。甚至对模型的调用也是由一个 advisor —— 链中的最后一个 —— 完成的。要理解一次 `ChatClient` 调用做了什么，就看它的 advisor 链。对于建立在 `ChatClient` 之上的 agent，这条链就是其[[Agents#智能体的承载层（The Agent Harness）|编排框架]]的骨干，也就是 agent 中不属于模型的那一部分。

> [!quote]- 英文原文
> Most features of `ChatClient` are advisors: [[ChatClient Integration|session memory]], [[Retrieval Augmented Generation|retrieval augmented generation]], the [[The Tool Calling Loop|tool calling loop]], [[Schema Validation and Self-Correction|schema validation]], [[Guardrails|guardrails]] and logging. Even the call to the model is made by an advisor, the last one in the chain. To understand what a `ChatClient` call does, look at its advisor chain. For an agent built on a `ChatClient`, this chain is the backbone of its [[Agents#智能体的承载层（The Agent Harness）|harness]], the part of an agent that isn’t the model.

## 四条规则中的模型（The Model in Four Rules）

1. **一次调用就是沿一个已排序的栈下行一遍。** `ChatClient` 按顺序对一次调用的 advisor 排序，并从第一个执行到最后一个，由最后一个调用模型。请求以 `ChatClientRequest` 的形式沿链向下传递，响应则以 `ChatClientResponse` 的形式沿链向上返回。

2. **每个 advisor 都围绕链中其余部分运行。** 它有一些代码在调用下一个 advisor 之前运行，还有一些代码在下一个 advisor 返回之后运行。两者都可以读写比本次调用更长生命周期的状态，例如一个[[Session API|会话]]。

3. **advisor 决定链中其余部分会发生什么。** 它可以把请求继续传下去，可以多次运行链中其余部分，或者完全不运行就给出回答。

4. **递归 advisor 会把它之后的部分乘以多倍。** 位于每个递归 advisor 之前的 advisor 每次调用运行一次。位于递归 advisor 之后的 advisor 则在该 advisor 的每一轮都运行一次。

> [!quote]- 英文原文
> 1. **A call is one pass down a sorted stack.** `ChatClient` sorts the advisors of a call by their order and runs them from the first to the last, which calls the model. The request travels down the chain as a `ChatClientRequest`, and the response travels back up as a `ChatClientResponse`.
>
> 2. **Every advisor runs around the rest of the chain.** It has code that runs before it calls the next advisor, and code that runs after the next advisor returns. Both can read and write state that outlives the call, such as a [[Session API|session]].
>
> 3. **An advisor decides what happens to the rest of the chain.** It can pass the request on, run the rest of the chain more than once, or answer without running it at all.
>
> 4. **A recursive advisor multiplies what follows it.** An advisor before every recursive advisor runs once per call. An advisor after a recursive advisor runs once for every round of it.

下文将解释每一条规则。

> [!quote]- 英文原文
> The sections below explain each rule.

## Advisor 链（The Advisor Chain）

对于每次调用，`ChatClient` 都会构建一条链：

1. 它取出在 builder 上通过 `defaultAdvisors(…)` 注册的 advisor，以及通过 `advisors(…)` 添加到本次调用的 advisor。

2. 它添加一个 `ToolCallingAdvisor`，除非链中已经有一个，或者禁用了自动注册。即使调用没有工具，它也会这样做，因为其他 advisor 可能在调用运行期间添加工具。

3. 它在末尾添加 `ChatModelCallAdvisor` 和 `ChatModelStreamAdvisor`。它们把 `.entity(…)` 的格式说明或[[Provider-Native Structured Output|原生结构化输出]]的 schema 加入提示词，然后调用聊天模型。

4. 它按顺序排列 advisor。

> [!quote]- 英文原文
> For each call, `ChatClient` builds a chain:
>
> 1. It takes the advisors registered on the builder with `defaultAdvisors(…)` and those added to the call with `advisors(…)`.
>
> 2. It adds a `ToolCallingAdvisor`, unless the chain already has one, or auto-registration is disabled. It does this even when the call has no tools, because another advisor can add tools while the call runs.
>
> 3. It adds `ChatModelCallAdvisor` and `ChatModelStreamAdvisor` at the end. They add the format instructions of `.entity(…)` to the prompt, or the schema for [[Provider-Native Structured Output|native structured output]], and call the chat model.
>
> 4. It sorts the advisors by their order.

下面的链使用了会话记忆、检索和 schema 校验：

> [!quote]- 英文原文
> The following chain uses session memory, retrieval and schema validation:

![ChatClient 调用的 advisor 链](<assets/Advisors 01.svg>)

*图 1 — 一次 ChatClient 调用的 advisor 链（The advisor chain of a ChatClient call）*

链在使用过程中会被消耗：每个 advisor 都会从链中取走下一个 advisor。因此，`ChatClient` 会为每次调用构建一条新链。

> [!quote]- 英文原文
> A chain is used up as it runs: each advisor takes the next one from it. `ChatClient` therefore builds a new chain for every call.

每个 advisor 决定要做什么：

- **把请求传递下去，并修改请求或响应。** `QuestionAnswerAdvisor` 向提示词添加文档，`SessionMemoryAdvisor` 则在模型调用前存储请求的最后一条消息，并在调用后存储回复。

- **多次运行链中其余部分。** `ToolCallingAdvisor` 会在每个工具轮次再次运行它之后的所有内容，而 `StructuredOutputValidationAdvisor` 在回答与 schema 不匹配时会这样做。参见[[Recursive Advisors|递归 Advisor]]。

- **不调用链中其余部分就给出回答。** 当输入包含被屏蔽的词时，`SafeGuardAdvisor` 返回拒绝回答；`SemanticCacheAdvisor` 返回缓存的答案。

> [!quote]- 英文原文
> Each advisor decides what to do:
>
> - **Pass the request on, and change it or the response.** `QuestionAnswerAdvisor` adds documents to the prompt, and `SessionMemoryAdvisor` stores the request’s last message before the model call and the reply after it.
>
> - **Run the rest of the chain more than once.** `ToolCallingAdvisor` runs everything after it again for each tool round, and `StructuredOutputValidationAdvisor` does so when an answer does not match its schema. See [[Recursive Advisors]].
>
> - **Answer without calling the rest of the chain.** `SafeGuardAdvisor` returns a refusal when the input contains a blocked word, and `SemanticCacheAdvisor` returns a cached answer.

## 顺序（Order）

advisor 的顺序（由 `getOrder()` 给出）决定了它在链中的位置：

- 顺序值最低的 advisor 在去往模型的路上最先运行，在返回的路上最后运行。这条链的工作方式就像一个栈。

- `Ordered.HIGHEST_PRECEDENCE` 是最低值，`Ordered.LOWEST_PRECEDENCE` 是最高值。

- 顺序相同的 advisor 以未定义的顺序运行。

> [!quote]- 英文原文
> An advisor’s order, from `getOrder()`, decides its place in the chain:
>
> - The advisor with the lowest order runs first on the way to the model, and last on the way back. The chain works like a stack.
>
> - `Ordered.HIGHEST_PRECEDENCE` is the lowest value and `Ordered.LOWEST_PRECEDENCE` the highest.
>
> - Advisors with the same order run in an undefined order.

相对于递归 advisor 的位置最为重要，而工具循环是每条链都有的递归 advisor。位于 `ToolCallingAdvisor` 之前的 advisor 每次调用运行一次。位于它之后的 advisor 则会在每个工具轮次再次运行，并看到每一次中间请求和响应。例如，`SessionTurnAdvisor` 被放在循环之前，以便它每个轮次只记录一次；而 `SessionMemoryAdvisor` 放在循环之后，以便每一轮都能看到对话，包括之前轮次的工具调用。

> [!quote]- 英文原文
> The position relative to the recursive advisors matters most, and the tool loop is the one that every chain has. An advisor before `ToolCallingAdvisor` runs once per call. An advisor after it runs again for every tool round, and sees each intermediate request and response. For example, `SessionTurnAdvisor` is placed before the loop so that it records each turn once, and `SessionMemoryAdvisor` after it so that every round sees the conversation, including the tool calls of earlier rounds.

对于任何其他递归 advisor 也是如此，而且轮次会相乘：位于两个递归 advisor 之后的 advisor，会在这两个 advisor 的每一轮都运行。

> [!quote]- 英文原文
> The same holds for any other recursive advisor, and the rounds multiply: an advisor after two recursive advisors runs for every round of both.

| Advisor | 默认顺序 | 位置 |
| --- | --- | --- |
| `SessionTurnAdvisor`, `MessageChatMemoryAdvisor`, `VectorStoreChatMemoryAdvisor`, `SemanticCacheAdvisor` | `HIGHEST_PRECEDENCE + 200` | 工具循环之前 |
| `ToolCallingAdvisor`, `ToolSearchToolCallingAdvisor` | `HIGHEST_PRECEDENCE + 300` | 工具循环 |
| `SessionMemoryAdvisor` | `HIGHEST_PRECEDENCE + 1000` | 工具循环内部 |
| `QuestionAnswerAdvisor`, `RetrievalAugmentationAdvisor`, `SafeGuardAdvisor`, `SimpleLoggerAdvisor` | `0` | 工具循环内部 |
| `StructuredOutputValidationAdvisor` | `LOWEST_PRECEDENCE - 2000` | 靠近模型，以便重试时只重复模型调用 |
| `ChatModelCallAdvisor`, `ChatModelStreamAdvisor` | `LOWEST_PRECEDENCE` | 最后：调用模型 |

> [!quote]- 英文原文
> | Advisor | Default order | Position |
> | --- | --- | --- |
> | `SessionTurnAdvisor`, `MessageChatMemoryAdvisor`, `VectorStoreChatMemoryAdvisor`, `SemanticCacheAdvisor` | `HIGHEST_PRECEDENCE + 200` | Before the tool loop |
> | `ToolCallingAdvisor`, `ToolSearchToolCallingAdvisor` | `HIGHEST_PRECEDENCE + 300` | The tool loop |
> | `SessionMemoryAdvisor` | `HIGHEST_PRECEDENCE + 1000` | Inside the tool loop |
> | `QuestionAnswerAdvisor`, `RetrievalAugmentationAdvisor`, `SafeGuardAdvisor`, `SimpleLoggerAdvisor` | `0` | Inside the tool loop |
> | `StructuredOutputValidationAdvisor` | `LOWEST_PRECEDENCE - 2000` | Close to the model, so that a retry repeats only the model call |
> | `ChatModelCallAdvisor`, `ChatModelStreamAdvisor` | `LOWEST_PRECEDENCE` | Last: call the model |

内置 advisor 允许你通过其 builder 更改顺序。当 `ChatClient` 自动注册 `ToolCallingAdvisor`，并在链中发现它之后有一个 `MemoryAdvisor`（例如 `SessionMemoryAdvisor`）时，它会关闭该 advisor 内部的对话历史，把工具轮次的历史交给那个记忆 advisor 处理。如果你自己注册 `ToolCallingAdvisor`，请在其 builder 上调用 `disableInternalConversationHistory()` 以获得相同的行为。

> [!quote]- 英文原文
> The built-in advisors let you change their order through their builders. When `ChatClient` auto-registers the `ToolCallingAdvisor` and finds a `MemoryAdvisor` after it in the chain, such as `SessionMemoryAdvisor`, it turns off the advisor’s internal conversation history and leaves the history of the tool rounds to that memory advisor. If you register the `ToolCallingAdvisor` yourself, call `disableInternalConversationHistory()` on its builder to get the same behavior.

## Advisor 会运行不止一次（Advisors Run More Than Once）

对于同一个用户请求，advisor 可能运行不止一次：

- **位于其之前的每个递归 advisor 的每一轮各运行一次。** 在默认链中，`ToolCallingAdvisor` 之后的每个 advisor 都会在每个工具轮次再次运行。

- **当你的应用再次发送请求时，会再次运行。** 失败后的重试会从第一个 advisor 开始运行整条链。在工具调用等待确认之后[[Tool Call Confirmation#恢复对话（Resuming the Conversation）|恢复对话]]的调用也是如此。

> [!quote]- 英文原文
> An advisor can run more than once for the same user request:
>
> - **Once for every round of a recursive advisor before it.** In the default chain, every advisor after the `ToolCallingAdvisor` runs again for each tool round.
>
> - **Again when your application sends the request again.** A retry after a failure runs the whole chain from the first advisor. So does the call that [[Tool Call Confirmation#恢复对话（Resuming the Conversation）|resumes a conversation]] after a tool call waited for confirmation.

因此，advisor 必须是可重复的：当它再次运行时，结果应与它只运行过一次时相同。

> [!quote]- 英文原文
> An advisor must therefore be repeatable: when it runs again, the outcome is the same as if it had run once.

- **只修改请求或响应的 advisor，只要根据它收到的请求计算修改，就是可重复的。** 递归 advisor 会自己构建每一轮的请求。某个 advisor 在上一轮所做的修改不会出现在下一轮的请求中，因此该 advisor 会再次进行修改。

- **每次调用必须只发生一次的工作，应放在递归 advisor 之前。** 出于这个原因，`SessionTurnAdvisor` 在工具循环之前运行。

- **绝不能发生两次的工作需要留下记录。** 发送通知或向账户收费的 advisor，会先在一个生命周期长于本次调用的存储中检查自己是否已经执行过。当你的应用再次发送请求时，advisor 保存在内存中的任何东西都已不存在。

> [!quote]- 英文原文
> - **An advisor that only changes the request or the response is repeatable when it computes the change from the request it receives.** A recursive advisor builds the request of every round itself. A change that an advisor made in one round is not in the request of the next round, so the advisor makes it again.
>
> - **Work that must happen once per call belongs before the recursive advisors.** `SessionTurnAdvisor` runs before the tool loop for this reason.
>
> - **Work that must not happen twice needs a record.** An advisor that sends a notification or charges an account checks first whether it has already done so, in a store that outlives the call. Nothing that an advisor keeps in memory is there when your application sends the request again.

[[Writing an Advisor#让 advisor 可重复执行（Making an Advisor Repeatable）|编写 Advisor]]展示了如何在自己的 advisor 中遵循这一规则。

> [!quote]- 英文原文
> [[Writing an Advisor#让 advisor 可重复执行（Making an Advisor Repeatable）|Writing an Advisor]] shows how to follow this rule in an advisor of your own.

## 注册 Advisor（Registering Advisors）

把每次调用都需要的 advisor 一次性注册到 builder 上。只在单次调用中需要的 advisor，则添加到该次调用：

> [!quote]- 英文原文
> Register the advisors that every call needs once, on the builder. Add the ones that a single call needs to that call:

```java
ChatClient chatClient = ChatClient.builder(chatModel)
	.defaultAdvisors(SessionAdvisors.builder(sessionService).build()) // the session memory advisors
	.defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build()) // retrieval
	.build();

String answer = chatClient.prompt()
	.user(userText)
	.advisors(SessionAdvisors.session(sessionId)) // a parameter for the session advisors
	.advisors(new SimpleLoggerAdvisor()) // an advisor for this call only
	.call()
	.content();
```

`advisors(…)` 还会向链中的 advisor 传递参数。`SessionAdvisors.session(sessionId)` 是 `advisors(a → a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, sessionId))` 的快捷方式，其键与 `MemoryAdvisor.CONVERSATION_ID` 相同。每个 advisor 都会记录它读取的参数。

> [!quote]- 英文原文
> `advisors(…)` also passes parameters to the advisors of the chain. `SessionAdvisors.session(sessionId)` is a shortcut for `advisors(a → a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, sessionId))`, whose key is the same as `MemoryAdvisor.CONVERSATION_ID`. Each advisor documents the parameters it reads.

[[Advisors and Memory|ChatClient 中的 Advisor 与记忆]]展示了更多配置，例如日志记录以及工具调用 advisor 的选项。

> [!quote]- 英文原文
> [[Advisors and Memory|Advisors and Memory in ChatClient]] shows more configuration, such as logging and the options of the tool calling advisor.

## 请求、响应与上下文（The Request, the Response and the Context）

`ChatClientRequest` 保存 `Prompt` 和一个上下文 map，`ChatClientResponse` 保存 `ChatResponse` 和同一个上下文。`ChatClient` 根据通过 `advisors(…)` 给出的参数为每次调用创建上下文，并添加自己的条目，例如 `.entity(…)` 的输出格式。

> [!quote]- 英文原文
> A `ChatClientRequest` holds the `Prompt` and a context map, and a `ChatClientResponse` holds the `ChatResponse` and the same context. `ChatClient` creates the context for each call from the parameters given with `advisors(…)`, and adds its own entries, such as the output format of `.entity(…)`.

advisor 使用上下文在彼此之间以及向自己传递信息：advisor 可以在下行途中把条目放入上下文，并在返回上行的途中读取它。请求和响应的 `mutate()` 方法会创建一份修改后的副本，例如带有增强提示词的副本。

> [!quote]- 英文原文
> Advisors use the context to pass information to each other and to themselves: an advisor can put an entry into the context on the way down and read it on the way back up. The `mutate()` method of the request and of the response creates a changed copy, for example with an augmented prompt.

## 工具调用 Advisor（The Tool Calling Advisor）

`ToolCallingAdvisor` 是 `ChatClient` 除了调用模型的 advisor 之外，唯一会自行添加的 advisor。一条链最多只能有一个实现 `ToolAdvisor` 的 advisor，因此添加你自己的 `ToolCallingAdvisor`，或添加其子类（如 `ToolSearchToolCallingAdvisor`），会替换默认的那个。

> [!quote]- 英文原文
> `ToolCallingAdvisor` is the only advisor that `ChatClient` adds on its own, apart from the advisors that call the model. A chain can have at most one advisor that implements `ToolAdvisor`, so adding your own `ToolCallingAdvisor`, or a subclass such as `ToolSearchToolCallingAdvisor`, replaces the default one.

要禁用自动注册（例如，由你自己运行工具循环）：

- 对于自动配置的 `ChatClient` 的每次调用，设置 `spring.ai.chat.client.tool-calling.enabled=false`；

- 对于单次调用，添加 `.advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))`。

> [!quote]- 英文原文
> To disable the automatic registration, for example to run the tool loop yourself:
>
> - for every call of the auto-configured `ChatClient`, set `spring.ai.chat.client.tool-calling.enabled=false`;
>
> - for one call, add `.advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))`.

请参阅 [[ToolCallingAdvisor]] 和[[The Tool Calling Loop|工具调用循环]]。

> [!quote]- 英文原文
> See [[ToolCallingAdvisor]] and [[The Tool Calling Loop]].

## 可观测性（Observability）

链中的每个 advisor 都会被观测：`spring.ai.advisor` 观测会度量在该 advisor 中花费的时间（包括其后的 advisor），并携带它的名称和顺序。在追踪中，一次调用的 advisor 链会显示为嵌套的 span。请参阅[[Observability#Chat 客户端 Advisor（Chat Client Advisors）|可观测性]]。

> [!quote]- 英文原文
> Each advisor in the chain is observed: a `spring.ai.advisor` observation measures the time spent in the advisor, including the advisors after it, and carries its name and order. In a trace, the advisor chain of a call appears as nested spans. See [[Observability#Chat 客户端 Advisor（Chat Client Advisors）|Observability]].

## Advisor API（The Advisor API）

advisor 接口位于 `org.springframework.ai.chat.client.advisor.api` 包中：

> [!quote]- 英文原文
> The advisor interfaces are in the `org.springframework.ai.chat.client.advisor.api` package:

![Advisor API 的接口与数据类](<assets/Advisors 02.svg>)

*图 2 — Advisor API（The Advisor API）*

- `CallAdvisor` 为 `call()` 提供增强，`StreamAdvisor` 为 `stream()` 提供增强。需要同时适用于两者的 advisor 同时实现这两个接口。

- `BaseAdvisor` 通过 `before(…)` 和 `after(…)` 两个方法同时实现两者，适用于会修改请求和响应、但不需要控制链中其余部分调用的 advisor。

- `CallAdvisorChain` 和 `StreamAdvisorChain` 调用下一个 advisor。它们的 `copy(after)` 方法会创建一条由给定 advisor 之后的 advisor 组成的链，递归 advisor 会多次调用这条链。

- `ToolAdvisor` 和 `MemoryAdvisor` 是标记接口。`ChatClient` 使用它们在链中查找工具调用 advisor 和记忆 advisor。

> [!quote]- 英文原文
> - `CallAdvisor` advises `call()`, and `StreamAdvisor` advises `stream()`. An advisor that should work for both implements both.
>
> - `BaseAdvisor` implements both from two methods, `before(…)` and `after(…)`, for advisors that change the request and the response but do not need to control the call of the rest of the chain.
>
> - `CallAdvisorChain` and `StreamAdvisorChain` call the next advisor. Their `copy(after)` method creates a chain of the advisors that follow a given advisor, which recursive advisors call more than once.
>
> - `ToolAdvisor` and `MemoryAdvisor` are marker interfaces. `ChatClient` uses them to find the tool calling advisor and the memory advisors in a chain.

[[Writing an Advisor|编写 Advisor]]展示了如何实现它们。

> [!quote]- 英文原文
> [[Writing an Advisor]] shows how to implement them.

## 本节内容（In This Section）

- [[Built-in Advisors|内置 Advisor]]

- [[Writing an Advisor|编写 Advisor]]

- [[Recursive Advisors|递归 Advisor]]

> [!quote]- 英文原文
> - [[Built-in Advisors]]
>
> - [[Writing an Advisor]]
>
> - [[Recursive Advisors]]

**来源**：[Advisors](https://docs.spring.io/spring-ai/reference/advisors/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
