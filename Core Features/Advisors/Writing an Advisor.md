---
title: 编写 advisor
source: https://docs.spring.io/spring-ai/reference/advisors/custom.html
source_title: Writing an Advisor
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 编写 advisor（Writing an Advisor）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

你自己编写的 advisor 与内置 advisor 一样，会参与它注册到的每一次 `ChatClient` 调用。本页介绍如何编写这样的 advisor。请先阅读 [[Advisors|Advisor]]：其中解释了 advisor 链、顺序和上下文。

> [!quote]- 英文原文
> An advisor of your own takes part in every `ChatClient` call that it is registered for, like the built-in advisors do.
> This page shows how to write one.
> Read [[Advisors]] first: it explains the advisor chain, the order and the context.

## 选择接口（Choosing an Interface）

| 接口 | 适用情形 |
| --- | --- |
| `BaseAdvisor` | advisor 在模型调用前修改或检查请求，并在调用后修改或检查响应。<br>你实现 `before(…​)` 和 `after(…​)`，`BaseAdvisor` 基于这两个方法同时实现 `call()` 和 `stream()`。 |
| `CallAdvisor` 和 `StreamAdvisor` | advisor 需要控制对链中其余部分的调用：它可以不调用其余部分直接作答、多次调用其余部分，或转换流式响应的数据流。<br>同时实现这两个接口，即可支持 `call()` 和 `stream()`。 |

> [!quote]- 英文原文
> | Interface | Use it when |
> | --- | --- |
> | `BaseAdvisor` | The advisor changes or inspects the request before the model call and the response after it. You implement `before(…​)` and `after(…​)`, and `BaseAdvisor` implements both `call()` and `stream()` from them. |
> | `CallAdvisor` and `StreamAdvisor` | The advisor needs control over the call of the rest of the chain: it answers without calling it, calls it more than once, or transforms the stream of a streaming response. Implement both interfaces to support both `call()` and `stream()`. |

每个 advisor 还有一个名称（来自 `getName()`，会出现在日志和观测中）和一个顺序（来自 `getOrder()`）。

> [!quote]- 英文原文
> Every advisor also has a name, from `getName()`, which appears in logs and observations, and an order, from `getOrder()`.

## 选择顺序（Choosing an Order）

顺序决定 advisor 在哪里运行，见 [[Advisors#顺序（Order）|顺序]]：

- 低于 `ToolCallingAdvisor.DEFAULT_ORDER`（`HIGHEST_PRECEDENCE + 300`）的顺序会把该 advisor 放在工具循环之前：它每次调用运行一次，并且只会看到最初的请求和最终的响应。

- 更高的顺序会把它放在工具循环内部：它会在每一轮工具调用中运行，并看到每次中间请求和响应。

- 接近 `LOWEST_PRECEDENCE` 的顺序会把它放在紧邻模型调用的位置。

> [!quote]- 英文原文
> The order decides where the advisor runs, see [[Advisors#顺序（Order）|Order]]:
>
> - An order lower than `ToolCallingAdvisor.DEFAULT_ORDER` (`HIGHEST_PRECEDENCE + 300`) puts the advisor before the tool loop: it runs once per call and sees only the first request and the final response.
>
> - A higher order puts it inside the tool loop: it runs for every tool round and sees each intermediate request and response.
>
> - An order close to `LOWEST_PRECEDENCE` puts it next to the model call.

链中的任何其他递归 advisor 也是如此：位于它之后的 advisor 会在它的每一轮中运行。

> [!quote]- 英文原文
> The same holds for any other recursive advisor in the chain: an advisor after it runs for every one of its rounds.

让用户可以通过构造函数或构建器更改顺序，因为他们可能会将你的 advisor 与其他 advisor 组合使用。

> [!quote]- 英文原文
> Let users change the order, through a constructor or a builder, because they may combine your advisor with others.

## 更改请求：重读 advisor（Changing the Request: a Re-Reading Advisor）

[重读](https://arxiv.org/pdf/2309.06275) 技术通过重复问题来提升模型的推理能力：

> [!quote]- 英文原文
> The [Re-Reading](https://arxiv.org/pdf/2309.06275) technique improves the reasoning of a model by repeating the question:

```
{Input_Query}
Read the question again: {Input_Query}
```

`BaseAdvisor` 在 `before(…​)` 中应用这一技术：

> [!quote]- 英文原文
> A `BaseAdvisor` applies it in `before(…​)`:

```java
public class ReReadingAdvisor implements BaseAdvisor {

	private static final String TEMPLATE = """
			{query}
			Read the question again: {query}
			""";

	private final int order;

	public ReReadingAdvisor(int order) {
		this.order = order;
	}

	@Override
	public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
		String augmentedText = PromptTemplate.builder()
			.template(TEMPLATE)
			.variables(Map.of("query", request.prompt().getUserMessage().getText()))
			.build()
			.render();
		return request.mutate()
			.prompt(request.prompt().augmentUserMessage(augmentedText))
			.build();
	}

	@Override
	public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
		return response;
	}

	@Override
	public int getOrder() {
		return this.order;
	}
}
```

`BaseAdvisor` 提供 `getName()`，它返回简单类名。

> [!quote]- 英文原文
> `BaseAdvisor` provides `getName()`, which returns the simple class name.

## 通过上下文共享状态（Sharing State through the Context）

advisor 可以在 `before(…​)` 中向请求的上下文放入一个条目，并在 `after(…​)` 中从响应中读取它，因为上下文会随请求沿链向下传递，并随响应向上返回。下面的 advisor 会测量链中其余部分耗费的时间：

> [!quote]- 英文原文
> An advisor can put an entry into the context of the request in `before(…​)` and read it from the response in `after(…​)`, because the context travels down the chain with the request and back up with the response.
> This advisor measures how long the rest of the chain takes:

```java
public class TimingAdvisor implements BaseAdvisor {

	private static final Logger logger = LoggerFactory.getLogger(TimingAdvisor.class);

	private static final String START = TimingAdvisor.class.getName() + ".start";

	@Override
	public ChatClientRequest before(ChatClientRequest request, AdvisorChain chain) {
		return request.mutate().context(START, System.nanoTime()).build();
	}

	@Override
	public ChatClientResponse after(ChatClientResponse response, AdvisorChain chain) {
		long start = (Long) response.context().get(START);
		logger.info("Model call took {} ms", (System.nanoTime() - start) / 1_000_000);
		return response;
	}

	@Override
	public int getOrder() {
		return Ordered.LOWEST_PRECEDENCE - 1000;
	}
}
```

使用的键应确保其他 advisor 不会意外用到，例如以你的类名开头的名称。用户通过 `.advisors(a → a.param(key, value))` 传入的参数，也同样从 `request.context()` 读取。

> [!quote]- 英文原文
> Use keys that other advisors will not use by accident, such as names that start with your class name.
> Read the parameters that users pass with `.advisors(a → a.param(key, value))` the same way, from `request.context()`.

把一次调用的状态保存在上下文中，而不是 advisor 的字段中。一个 advisor 实例会服务于它注册到的 `ChatClient` 的所有调用，包括同时运行的调用。

> [!quote]- 英文原文
> Keep the state of a call in the context, not in the fields of the advisor.
> One advisor instance serves every call of the `ChatClient` it is registered on, also calls that run at the same time.

循环内的 advisor 添加的条目在该轮余下的过程中沿链向下传递并向上返回时都存在。不要依赖它在下一轮仍然存在：递归 advisor 会自行构建每一轮的请求。

> [!quote]- 英文原文
> An entry that an advisor inside a loop adds is there for the rest of that round, down the chain and back up.
> Do not rely on it in the next round: a recursive advisor builds the request of every round itself.

## 让 advisor 可重复执行（Making an Advisor Repeatable）

对于同一个用户请求，advisor 可能运行不止一次：它之前的递归 advisor 每进行一轮，它都会运行一次；应用程序再次发送该请求时，它也会再次运行。它产生的结果必须与只运行一次时相同，见 [[Advisors#Advisor 会运行不止一次（Advisors Run More Than Once）|advisor 运行不止一次]]。

> [!quote]- 英文原文
> An advisor can run more than once for the same user request: for every round of a recursive advisor before it, and again when the application sends the request again.
> It must give the same outcome as if it had run once, see [[Advisors#Advisor 会运行不止一次（Advisors Run More Than Once）|Advisors Run More Than Once]].

| advisor 做什么 | 如何保持可重复性 |
| --- | --- |
| 修改请求或响应 | 根据收到的请求计算改动。不要假设最后一条消息是用户消息，也不要假设请求中一定包含用户消息：在工具循环内部，后续轮次的请求以工具结果结尾；而处于保留各轮历史的记忆 advisor 之前时，请求中可能几乎没有别的内容。 |
| 执行每次调用必须只发生一次的工作，例如启动计时器或统计调用次数 | 给 advisor 指定一个位于递归 advisor 之前的顺序，即低于 `ToolCallingAdvisor.DEFAULT_ORDER`。 |
| 执行绝不能发生两次的工作，例如发送通知或写入存储 | 在生命周期长于本次调用的存储中记录该工作已完成，例如在[[Session API]]中记录一个事件，并在执行工作前检查该记录。仅靠上下文不够：它不会从一轮延续到下一轮，而且当应用程序再次发送请求时就不存在了。 |

> [!quote]- 英文原文
> | What the advisor does | How to keep it repeatable |
> | --- | --- |
> | Changes the request or the response | Compute the change from the request you receive. Do not assume that the last message is the user message, or that the request holds one: inside the tool loop, the request of a later round ends with the tool results, and before a memory advisor that keeps the history of the rounds it may hold little else. |
> | Does work that must happen once per call, such as starting a timer or counting the call | Give the advisor an order before the recursive advisors, lower than `ToolCallingAdvisor.DEFAULT_ORDER`. |
> | Does work that must not happen twice, such as sending a notification or writing to a store | Record that the work is done in a store that outlives the call, for example as an event in the [[Session API]], and check the record before doing the work. The context is not enough: it does not carry from one round to the next, and it is gone when the application sends the request again. |

## 双向观测：日志记录 advisor（Observing Both Directions: a Logging Advisor）

当 advisor 需要流式调用的完整响应时，它可以用 `ChatClientMessageAggregator` 聚合该流；该聚合器会以聚合后的响应进行回调，并将数据块原样向下传递：

> [!quote]- 英文原文
> When an advisor needs the complete response of a streaming call, it can aggregate the stream with `ChatClientMessageAggregator`, which calls back with the aggregated response and passes the chunks on unchanged:

```java
public class LoggingAdvisor implements CallAdvisor, StreamAdvisor {

	private static final Logger logger = LoggerFactory.getLogger(LoggingAdvisor.class);

	@Override
	public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
		logger.debug("request: {}", request);
		ChatClientResponse response = chain.nextCall(request);
		logger.debug("response: {}", response);
		return response;
	}

	@Override
	public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
		logger.debug("request: {}", request);
		return new ChatClientMessageAggregator().aggregateChatClientResponse(chain.nextStream(request),
				response -> logger.debug("response: {}", response));
	}

	@Override
	public String getName() {
		return "LoggingAdvisor";
	}

	@Override
	public int getOrder() {
		return 0;
	}
}
```

Spring AI 包含一个与此类似的可配置 advisor，即 `SimpleLoggerAdvisor`，见 [[Advisors and Memory#日志记录（Logging）|日志记录]]。

> [!quote]- 英文原文
> Spring AI includes a configurable advisor like this one, `SimpleLoggerAdvisor`, see [[Advisors and Memory#日志记录（Logging）|Logging]].

## 不调用模型直接作答（Answering without the Model）

`CallAdvisor` 可以在不调用链中其余部分的情况下返回响应，例如用于拦截某个请求。护栏应当用 `GuardrailRefusal.generation(text)` 构建自己的回答，以便 `ChatClient` 和其他 advisor 将其识别为拒绝，见 [[Guardrails|护栏]]：

> [!quote]- 英文原文
> A `CallAdvisor` can return a response without calling the rest of the chain, for example to block a request.
> A guardrail should build its answer with `GuardrailRefusal.generation(text)`, so that `ChatClient` and the other advisors recognize it as a refusal, see [[Guardrails]]:

```java
@Override
public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
	if (isBlocked(request.prompt().getUserMessage().getText())) {
		ChatResponse refusal = ChatResponse.builder()
			.generations(List.of(GuardrailRefusal.generation("I can't help with that request.")))
			.build();
		return ChatClientResponse.builder().chatResponse(refusal).context(request.context()).build();
	}
	return chain.nextCall(request);
}
```

给这样的 advisor 一个较低的顺序值，使它先于其他 advisor 和模型运行。

> [!quote]- 英文原文
> Give such an advisor a low order, so that it runs before the other advisors and the model.

## 再次调用链中其余部分（Calling the Rest of the Chain Again）

advisor 可以多次调用链中其余部分，例如用于重试或循环。它必须调用一个从它之后开始的链副本，该副本通过 `chain.copy(this)` 创建。参见 [[Recursive Advisors|递归 advisor]]。

> [!quote]- 英文原文
> An advisor can call the rest of the chain more than once, for example to retry or to loop.
> It must call a copy of the chain that starts after it, made with `chain.copy(this)`.
> See [[Recursive Advisors]].

## 流式处理（Streaming）

`BaseAdvisor` 会替你处理流式调用，如下图所示：

> [!quote]- 英文原文
> `BaseAdvisor` handles streaming for you, as the following diagram shows:

![BaseAdvisor 如何运行 before() 和 after()](<assets/Writing an Advisor 01.svg>)

*图 1 — BaseAdvisor 如何运行 before() 和 after()（How BaseAdvisor runs before() and after()）*

- `before(…​)` 会在 `getScheduler()` 返回的调度器上运行，默认是 `Schedulers.boundedElastic()`，因此它可能阻塞。

- `after(…​)` 只对携带结束原因的数据块运行，通常那就是最后一个数据块。其他所有数据块都会原样通过。

> [!quote]- 英文原文
> - `before(…​)` runs on the scheduler returned by `getScheduler()`, `Schedulers.boundedElastic()` by default, so it may block.
>
> - `after(…​)` runs only for the chunk that carries the finish reason, usually the last one. All other chunks pass through unchanged.

当你自己实现 `StreamAdvisor` 时，不要阻塞交付数据块的线程。请把阻塞性工作移到另一个调度器上：

> [!quote]- 英文原文
> When you implement `StreamAdvisor` yourself, do not block the thread that delivers the chunks.
> Move blocking work to another scheduler:

```java
@Override
public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
	return Mono.just(request)
		.publishOn(Schedulers.boundedElastic())
		.map(this::augment) // may block, for example to query a database
		.flatMapMany(chain::nextStream)
		.map(this::inspect); // runs for every chunk
}
```

## 最佳实践（Best Practices）

- 让每个 advisor 只承担一项任务，并在链中组合多个 advisor。

- 相对于工具循环和记忆，仔细选择顺序，并允许用户更改它。

- 同时支持 `call()` 和 `stream()`，或说明你的 advisor 支持其中哪一个。

- 使用上下文共享状态，键应避免与其他 advisor 的键冲突，并且不要在 advisor 的字段中保存任何调用状态。

- 让 advisor 可重复执行：它可能在一个循环的每一轮中运行，并在应用程序再次发送请求时再次运行。

- 当 advisor 拦截请求时，返回用 `GuardrailRefusal` 构建的拒绝。

> [!quote]- 英文原文
> - Give each advisor one task, and combine advisors in the chain.
>
> - Choose the order deliberately, relative to the tool loop and to memory, and let users change it.
>
> - Support both `call()` and `stream()`, or document which one your advisor supports.
>
> - Use the context to share state, with keys that will not collide with those of other advisors, and keep no state of a call in the fields of the advisor.
>
> - Make the advisor repeatable: it may run for every round of a loop, and again when the application sends the request again.
>
> - Return a refusal built with `GuardrailRefusal` when an advisor blocks a request.

**来源**：[Writing an Advisor](https://docs.spring.io/spring-ai/reference/advisors/custom.html) · Spring AI 2.1.1 · 译于 2026-12-20
