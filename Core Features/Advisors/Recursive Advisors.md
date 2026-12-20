---
title: 递归 advisor
source: https://docs.spring.io/spring-ai/reference/advisors/recursive.html
source_title: Recursive Advisors
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 递归 advisor（Recursive Advisors）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

递归 advisor 在一次 `ChatClient` 调用中会多次调用 advisor 链的其余部分。它是围绕模型的任何循环所采用的模式：

- 运行工具，直到模型不再请求使用工具；

- 校验结构化输出，并在输出无效时再次询问；

- 评估答案，并请求给出更好的答案；

- 使用修改后的请求重试。

> [!quote]- 英文原文
> A recursive advisor calls the rest of the advisor chain more than once in a single `ChatClient` call.
> It is the pattern for any loop around the model:
>
> - running tools until the model stops asking for them;
>
> - validating structured output and asking again when it is invalid;
>
> - evaluating an answer and asking for a better one;
>
> - retrying with a changed request.

![递归 advisor](<assets/Recursive Advisors 01.svg>)

*图 1 — 递归 advisor（A recursive advisor）*

## 工作原理（How It Works）

`CallAdvisorChain.copy(CallAdvisor after)` 会返回一条新链，由当前链中位于 `after` 之后的 advisor 组成。递归 advisor 会在每一轮调用这样一个副本，该副本通过 `copy(this)` 创建：

- 位于递归 advisor 之前的 advisor 每次调用只运行一次。

- 位于它之后的 advisor 以及模型会在每一轮运行，并且能够观察和更改每一轮。

- 递归 advisor 可以嵌套：位于两个递归 advisor 之后的 advisor 会在两者的每一轮中运行。

- 每一轮都从递归 advisor 传给该副本的请求开始。后续 advisor 对更早一轮的请求所做的更改不会包含在其中。

- 每一轮都会像链中的其他任何调用一样被观测。

> [!quote]- 英文原文
> `CallAdvisorChain.copy(CallAdvisor after)` returns a new chain made of the advisors that follow `after` in the current chain.
> A recursive advisor calls such a copy, made with `copy(this)`, once for every round:
>
> - The advisors before the recursive advisor run once per call.
>
> - The advisors after it, and the model, run on every round, and can observe and change each one.
>
> - Recursive advisors nest: an advisor after two of them runs for every round of both.
>
> - Each round starts from the request that the recursive advisor passes to the copy. A change that a following advisor made to the request of an earlier round is not in it.
>
> - Each round is observed like any other call of the chain.

位于递归 advisor 之后的 advisor 必须可重复执行，见 [[Advisors#Advisor 会运行不止一次（Advisors Run More Than Once）|advisor 运行不止一次]]。

> [!quote]- 英文原文
> The advisors after a recursive advisor must be repeatable, see [[Advisors#Advisor 会运行不止一次（Advisors Run More Than Once）|Advisors Run More Than Once]].

每一轮都要创建一个新副本。链在运行过程中会被耗尽：每个 advisor 都从中取下一个 advisor，因此已经运行过的链无法再次运行。

> [!quote]- 英文原文
> Make a new copy for every round.
> A chain is used up as it runs: each advisor takes the next one from it, so a chain that has run cannot run again.

对于流式调用，`StreamAdvisorChain.copy(StreamAdvisor after)` 起同样的作用。

> [!quote]- 英文原文
> For streaming, `StreamAdvisorChain.copy(StreamAdvisor after)` does the same.

由于顺序决定哪些 advisor 会重复运行，请谨慎选择，见 [[Advisors#顺序（Order）|顺序]]。例如，`ToolCallingAdvisor` 在 `HIGHEST_PRECEDENCE + 300` 处运行，因此放在它之后的记忆能看到每一轮工具调用。

> [!quote]- 英文原文
> Because the order decides which advisors repeat, choose it carefully, see [[Advisors#顺序（Order）|Order]].
> For example, `ToolCallingAdvisor` runs at `HIGHEST_PRECEDENCE + 300`, so that memory placed after it sees every tool round.

## 编写递归 advisor（Writing a Recursive Advisor）

下面的 advisor 会在模型返回空答案时再次询问模型，最多询问给定的次数：

> [!quote]- 英文原文
> The following advisor asks the model again when it returns an empty answer, at most a given number of times:

```java
public class RetryOnEmptyAnswerAdvisor implements CallAdvisor {

	private final int maxRetries;

	public RetryOnEmptyAnswerAdvisor(int maxRetries) {
		this.maxRetries = maxRetries;
	}

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		UsageAccumulator usage = new UsageAccumulator();
		ChatClientResponse response = chain.copy(this).nextCall(request);
		usage.addRoundResponse(response.chatResponse());

		for (int retry = 0; retry < this.maxRetries && isEmpty(response); retry++) {
			response = chain.copy(this).nextCall(request);
			usage.addRoundResponse(response.chatResponse());
		}
		return usage.applyAccumulatedUsage(response);
	}

	private boolean isEmpty(ChatClientResponse response) {
		ChatResponse chatResponse = response.chatResponse();
		return chatResponse == null || chatResponse.getResult() == null
				|| !StringUtils.hasText(chatResponse.getResult().getOutput().getText());
	}

	@Override
	public String getName() {
		return "RetryOnEmptyAnswerAdvisor";
	}

	@Override
	public int getOrder() {
		return Ordered.LOWEST_PRECEDENCE - 1000;
	}
}
```

### 累计 token 用量（Accumulating Token Usage）

递归 advisor 会多次调用模型，但它返回的响应来自最后一轮。要报告所有轮次的用量，请像示例那样用 `UsageAccumulator` 进行收集：

- 为每次 `adviseCall(…​)` 调用创建一个 `UsageAccumulator`。对于流式调用，请在 `Flux.defer(…​)` 内部创建它，以便每次订阅都有自己独立的实例。

- 用 `addRoundResponse(…​)` 添加每一轮的响应。

- 通过 `applyAccumulatedUsage(…​)` 返回应用了总用量的最后一个响应。

> [!quote]- 英文原文
> A recursive advisor calls the model more than once, but the response it returns comes from the last round.
> To report the usage of all rounds, collect it with `UsageAccumulator`, as the example does:
>
> - Create one `UsageAccumulator` for each call of `adviseCall(…​)`. For streaming, create it inside `Flux.defer(…​)`, so that each subscription has its own.
>
> - Add the response of each round with `addRoundResponse(…​)`.
>
> - Return the last response with the total usage applied, from `applyAccumulatedUsage(…​)`.

`UsageAccumulator` 使用 `org.springframework.ai.support` 包中的 `UsageCalculator`（`accumulateResponseUsage` 和 `withUsage`）。参见 [[Response Metadata and Token Usage#多步骤流程中的累计用量（Cumulative Usage Across Multi-Step Flows）|多步骤流程中的累计用量]]。

> [!quote]- 英文原文
> `UsageAccumulator` uses `UsageCalculator` (`accumulateResponseUsage` and `withUsage`) from the `org.springframework.ai.support` package.
> See [[Response Metadata and Token Usage#多步骤流程中的累计用量（Cumulative Usage Across Multi-Step Flows）|Cumulative Usage Across Multi-Step Flows]].

## 内置递归 advisor（Built-in Recursive Advisors）

### 工具调用 advisor（ToolCallingAdvisor）

`ToolCallingAdvisor` 负责运行工具调用循环。`ChatClient` 会在每次调用时注册它，除非它被禁用，或者链中已经有一个 `ToolAdvisor`。

> [!quote]- 英文原文
> `ToolCallingAdvisor` runs the tool calling loop.
> `ChatClient` registers it on every call, unless it is disabled or the chain already has a `ToolAdvisor`.

- 它调用链的其余部分，执行模型请求的工具，然后带着工具结果再次调用链的其余部分，直到 `ToolExecutionEligibilityChecker` 找不到更多工具调用为止。

- 当某个工具被标记为直接返回其结果时，它会结束循环并返回该工具结果，而不把它发送给模型。

- 它同时支持 `call()` 和 `stream()`。

- 它会累计所有轮次的 token 用量。

- 它实现了 `ToolAdvisor` 标记接口，因此你注册的子类会替换默认的那个实现。

> [!quote]- 英文原文
> - It calls the rest of the chain, executes the tools that the model asks for, and calls the rest of the chain again with the results, until the `ToolExecutionEligibilityChecker` finds no more tool calls.
>
> - When a tool is marked to return its result directly, it ends the loop and returns the tool result without sending it to the model.
>
> - It supports both `call()` and `stream()`.
>
> - It accumulates the token usage of all rounds.
>
> - It implements the `ToolAdvisor` marker interface, so a subclass that you register replaces the default one.

要自行配置它，请注册你自己的实例：

> [!quote]- 英文原文
> To configure it yourself, register your own instance:

```java
var toolCallingAdvisor = ToolCallingAdvisor.builder()
	.toolCallingManager(toolCallingManager)
	.build();

var chatClient = ChatClient.builder(chatModel)
	.defaultAdvisors(toolCallingAdvisor)
	.build();
```

有关其选项和扩展点，请参见 [[ToolCallingAdvisor]]；有关相关概念，请参见 [[The Tool Calling Loop|工具调用循环]]；有关子类示例，请参见 [[Tool Search|工具搜索]]。

> [!quote]- 英文原文
> See [[ToolCallingAdvisor]] for its options and extension points, [[The Tool Calling Loop]] for the concepts, and [[Tool Search]] for a subclass.

### 结构化输出校验 advisor（StructuredOutputValidationAdvisor）

`StructuredOutputValidationAdvisor` 会根据 JSON schema 校验答案，并在答案不匹配时再次询问。

> [!quote]- 英文原文
> `StructuredOutputValidationAdvisor` validates the answer against a JSON schema, and asks again when it does not match.

- 它通过 `outputType(…​)` 从类型派生 schema，或通过 `outputJsonSchema(…​)` 接收一个 schema。这两个选项互斥。

- 当答案不匹配时，它会把校验错误添加到用户消息中，并再次调用链的其余部分。

- `maxRepeatAttempts(…​)` 设置首次调用之后再次询问的次数，默认值为 3，因此模型最多会被调用四次。

- 如果模型在某一轮中请求使用工具，它不会校验这一轮，而是将其返回给工具调用 advisor。

- 当答案是[[Guardrails#拒绝（Refusals）|护栏拒绝]]，或答案被提供方的安全过滤器终止时，它会停止，不再询问。

- 它会累计所有尝试的 token 用量。

- 它只支持 `call()`：用于 `stream()` 时会失败，并抛出 `UnsupportedOperationException`。

> [!quote]- 英文原文
> - It derives the schema from a type, with `outputType(…​)`, or takes a schema, with `outputJsonSchema(…​)`. The two options exclude each other.
>
> - When the answer does not match, it adds the validation error to the user message and calls the rest of the chain again.
>
> - `maxRepeatAttempts(…​)` sets how many times it asks again after the first call, 3 by default, so the model is called up to four times.
>
> - It does not validate a round in which the model asks for tools, but returns it to the tool calling advisor.
>
> - It stops without asking again when the answer is a [[Guardrails#拒绝（Refusals）|guardrail refusal]], or when a safety filter of the provider stopped the answer.
>
> - It accumulates the token usage of all attempts.
>
> - It supports only `call()`: with `stream()`, it fails with an `UnsupportedOperationException`.

它的默认顺序 `LOWEST_PRECEDENCE - 2000` 使它紧邻模型调用，因此一次重试只会重复模型调用。

> [!quote]- 英文原文
> Its default order, `LOWEST_PRECEDENCE - 2000`, places it next to the model call, so that a retry repeats only the model call.

```java
var validationAdvisor = StructuredOutputValidationAdvisor.builder()
	.outputType(ActorFilms.class)
	.maxRepeatAttempts(3)
	.build();

var chatClient = ChatClient.builder(chatModel)
	.defaultAdvisors(validationAdvisor)
	.build();
```

大多数应用程序不会自行注册它，而是为一次 `entity(…​)` 调用开启它：

> [!quote]- 英文原文
> Most applications do not register it themselves, but turn it on for one `entity(…​)` call:

```java
ActorFilms actorFilms = chatClient.prompt()
	.user("Generate the filmography for a random actor.")
	.call()
	.entity(ActorFilms.class, spec -> spec.validateSchema());
```

参见 [[Schema Validation and Self-Correction|Schema 校验与自我纠正]]。

> [!quote]- 英文原文
> See [[Schema Validation and Self-Correction]].

**来源**：[Recursive Advisors](https://docs.spring.io/spring-ai/reference/advisors/recursive.html) · Spring AI 2.1.1 · 译于 2026-12-20
