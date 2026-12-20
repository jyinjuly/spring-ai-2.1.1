---
title: 图形式的 Agent
source: https://docs.spring.io/spring-ai/reference/agents/graph.html
source_title: Agent as a Graph
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 图形式的 Agent（Agent as a Graph）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!important] 重要：孵化中
> `Agent<I, O>` 以及构建在它之上的各类 agent 正在 [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) 仓库中孵化，计划成为 Spring AI 3.0 的一部分。在此之前，它们按照自己的发布节奏发布，group id 为 `org.springframework.experimental.ai`，参见[[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|依赖项]]。它们的 API 仍可能发生变化，我们也欢迎通过 [issue](https://github.com/spring-projects-experimental/spring-ai-agent/issues) 提供设计反馈。

> [!quote]- 英文原文
> **Incubating**
>
> `Agent<I, O>` and the agents built on it incubate in the [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) repository, and are planned to become part of Spring AI 3.0. Until then, they are released on their own schedule, with the `org.springframework.experimental.ai` group id, see [[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|Dependencies]]. Their API can still change, and feedback on their design is welcome as [issues](https://github.com/spring-projects-experimental/spring-ai-agent/issues).

`ModelGraphAgent` 是一种 [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]]，它的编排框架是一张图。本页会从单个带类型的节点开始，逐步构建出这样一个 agent，直到一次运行能够经受崩溃，并等待数天以取得某人的答复。

> [!quote]- 英文原文
> A `ModelGraphAgent` is an [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]] whose harness is a graph. This page builds one piece by piece, from a single typed node up to a run that survives a crash and waits days for the answer of a person.

它的示例是一个旅行助手：给定一个 `Trip`，它会借助工具预测天气，询问一个人是否继续，然后写出一个 `PackingList`：

> [!quote]- 英文原文
> Its example is a trip assistant: given a `Trip`, it forecasts the weather with the help of tools, asks a person whether to go ahead, then writes a `PackingList`:

**Java**

```java
record Trip(String city, int days) {}
record Forecast(String summary, boolean rainExpected) {}
record Approval(boolean approved, String comment) {}
record PackingList(List<String> items) {}
```

**Kotlin**

```kotlin
data class Trip(val city: String, val days: Int)
data class Forecast(val summary: String, val rainExpected: Boolean)
data class Approval(val approved: Boolean, val comment: String)
data class PackingList(val items: List<String>)
```

## 为什么用图（Why a Graph）

最简单的 agent 就是循环中的一个模型。模型给出回答或请求调用工具，工具执行后，结果会返回给模型，循环随即重新开始，直到模型不需要请求任何工具就能作答。这种模式的能力极强；对于没人能预测步骤的开放性问题，它正是你所需要的。

> [!quote]- 英文原文
> The simplest agent is a model in a loop. The model answers or asks for tools, the tools run and their results go back to the model, and the loop starts over until the model answers without asking for any tool. This is remarkably capable, and for open-ended problems where nobody can predict the steps, it is exactly what you want.

![循环中的模型与图](<assets/Agent as a Graph 01.svg>)

*图 1 — 循环中的模型与图（A model in a loop versus a graph）*

当应用需要比这更多的控制时，问题就出现了：

- 第一步应始终调用某个指定的工具，因为跳过它永远是不对的。

- 最终答案在离开系统之前应当经过检查。

- 任何会产生副作用的操作发生之前，都应当由人来批准。

- 一个阶段应使用更便宜的模型，另一个阶段则应使用更严格的提示词。

> [!quote]- 英文原文
> The trouble starts when an application needs more control than that:
>
> - The first step should always be a given tool call, because skipping it is never right.
>
> - The final answer should be checked before it leaves the system.
>
> - A person should approve before anything with side effects happens.
>
> - One stage should use a cheaper model, and another one a stricter prompt.

在普通的循环中，上述每一项都是向模型提出的请求，只能寄希望于模型遵从。图则把工作的结构变成你可以明确写下来的东西。节点负责执行工作：一次模型调用、一次工具执行、一个普通的 Java 函数，或者一个完整的其他 agent。边决定下一步发生什么，并且可以为此查看前一个节点的输出。循环是允许的，因为工具调用循环本身就是一张带有一个环的图；循环由迭代预算加以限制。模型仍会在你邀请它发挥作用的节点内，做自己擅长的事。

> [!quote]- 英文原文
> In a plain loop, each of those is a request made to the model, in the hope that it follows it. A graph turns the shape of the work into something you write down. Nodes do the work: a model call, a tool execution, a plain Java function, or a whole other agent. Edges decide what happens next, and can look at the output of the previous node to do so. Cycles are allowed, since the tool calling loop itself is a graph with one cycle, and are bounded by an iteration budget. The model still does what it is good at, inside the nodes where you invite it to.

图带来了几项很难通过其他方式获得的好处：

- 连线由编译器检查：节点和边都是有类型的，因此把两个不匹配的东西连接起来会得到编译错误，而不是在生产环境中遭遇意外。

- 自然的进度单元：两个节点之间的边界是一个定义明确的位置，可以用来保存状态、暂停等待人工输入、发出事件，或在失败后恢复。

- 看得见的结构：图既是数据，也是代码，因此可以被绘制、审查和讨论。

> [!quote]- 英文原文
> A graph brings a few things that are hard to get otherwise:
>
> - Wiring checked by the compiler: since nodes and edges are typed, connecting two things that don’t fit is a compile error rather than a surprise in production.
>
> - A natural unit of progress: the boundary between two nodes is a well-defined place to save state, to pause for a person, to emit an event, or to resume after a failure.
>
> - A structure you can see: a graph is data as much as code, so it can be drawn, reviewed and discussed.

> [!tip] 提示
> 图并不总是答案。如果你要解决的问题难点不在控制流，那么[[Agent with ChatClient|配有 `ChatClient` 的 agent]]会更简单，因为它的循环由模型驱动；你应该优先选用它。

> [!quote]- 英文原文
> A graph is not always the answer. If the control flow is not the hard part of your problem, an [[Agent with ChatClient|agent with a `ChatClient`]], whose loop is driven by the model, is simpler, and you should prefer it.

## 各个规模下的同一个模型（One Model at Every Scale）

图在两种截然不同的规模上都能提供帮助。

> [!quote]- 英文原文
> A graph helps at two very different scales.

在较大规模上，工作流负责协调多个 agent：对请求进行分类、预测、预订。每一步都是一个拥有自身模型和工具的 agent，而图决定顺序、分支以及哪些任务并行运行。`GraphAgent` 就是承担这类工作的 agent：它自身没有模型，只有节点，参见 [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]]。

> [!quote]- 英文原文
> At the large scale, a workflow orchestrates several agents: triage a request, forecast, book. Each step is an agent with its own model and tools, and the graph decides the order, the branches and what runs in parallel. A `GraphAgent` is the agent for this job: it has no model of its own, only nodes, see [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]].

在较小规模上，图是围绕单个模型的编排框架：工具调用循环、对答案的校验、向人提出的问题。`ModelGraphAgent` 正是如此：它拥有一个模型及其工具，而它的图决定每一次模型调用和每一次工具执行。

> [!quote]- 英文原文
> At the small scale, the graph is the harness around a single model: the tool calling loop, a validation of the answer, a question to a person. This is what a `ModelGraphAgent` is: it owns a model and its tools, and its graph decides every model call and every tool execution.

![三种规模下的同一图模型](<assets/Agent as a Graph 02.svg>)

*图 2 — 三种规模下的同一图模型（The same graph model at three scales）*

这并不是两种不同的技术：它们使用同一套 `Node`、`Graph`、执行上下文和特性。一个工作流步骤可以是一个子 agent，而它自身就是一张图；它自己的步骤中又可能包含一个子图，而这也是一张图，例如工具调用循环。你在一个层面上学到的知识同样适用于另一个层面。本页余下部分将通过一个用到所有这些概念的 `ModelGraphAgent`，介绍它们背后的概念。

> [!quote]- 英文原文
> These are not two different technologies: they use the same `Node`, `Graph`, execution context and features. A workflow step can be a subagent, which is itself a graph, whose own steps include a subgraph, which is again a graph, like the tool calling loop. What you learn at one level applies to the other. The rest of this page is about the concepts underneath, through a `ModelGraphAgent`, which uses all of them.

## 模型图 Agent（ModelGraphAgent）

agent 就是一个 `Agent<I, O>`：它接收一个 `I`，产生一个 `O`，这些类型通常应当是内容丰富的领域类型。不是字符串或聊天消息列表，而是一个 `Trip` 和一个 `Forecast`。

> [!quote]- 英文原文
> An agent is an `Agent<I, O>`: it takes an `I` and produces an `O`, which should typically be rich domain types. Not a string or a list of chat messages, but a `Trip` and a `Forecast`.

`ModelGraphAgent` 拥有一个模型、若干工具和指令，它的图通过需要这些内容的节点来使用它们。`ToolCallLoop` 是一张现成的图，它运行工具调用循环，并在最后把模型的答案转换为输出类型：

> [!quote]- 英文原文
> A `ModelGraphAgent` owns a model, tools and instructions, which its graph uses through the nodes that need them. `ToolCallLoop` is a ready-made graph that runs the tool calling loop, and ends with the answer of the model converted to the output type:

**Java**

```java
Graph<Trip, Forecast> forecast = ToolCallLoop.builder()
    .inputType(Trip.class, trip -> "Forecast the weather in %s for %d days".formatted(trip.city(), trip.days()))
    .outputType(Forecast.class)
    .build();

Agent<Trip, Forecast> forecaster = ModelGraphAgent.builder(forecast, chatModel)
    .instructions("You are a weather forecaster")
    .tools(new WeatherTools())
    .build();
```

**Kotlin**

```kotlin
val forecast = toolCallLoop<Trip, Forecast> { "Forecast the weather in ${it.city} for ${it.days} days" }

val forecaster = modelGraphAgent<Trip, Forecast>(chatModel) {
    instructions("You are a weather forecaster")
    tools(WeatherTools())
    start then subgraph("forecast", forecast) then end
}
```

`forecaster` 的调用者从不需要接触提示词。与模型的对话仍然存在，但它保存在这次运行的一条侧通道中，即 `ExecutionContext.getConversation()`。与模型交互的节点会读取并扩展它，而沿着边流动的数据则始终是你自己的类型。图的边承载的是你可以测试、序列化并对其推理的业务数据，而对话则是模型的工作记忆。

> [!quote]- 英文原文
> Callers of `forecaster` never see a prompt. The conversation with the model still exists, but it is kept in a side channel of the run, `ExecutionContext.getConversation()`. Nodes that talk to the model read and extend it, while the data flowing along the edges stays your own types. The edges of the graph carry business data that you can test, serialize and reason about, while the conversation is the working memory of the model.

## 图的构成（Anatomy of a Graph）

图由节点以及节点之间的边构成，从一个 `start` 到 `end`。`Node<I, O>` 把一个 `I` 变成 `O`；`Graph<I, O>` 本身也有类型，其类型由从 `start` 进入的内容和从 `end` 输出的内容确定。

> [!quote]- 英文原文
> A graph is made of nodes and of edges between them, from a `start` to an `end`. A `Node<I, O>` turns an `I` into an `O`, and a `Graph<I, O>` is itself typed by what enters at `start` and what comes out at `end`.

![类型化图的构成](<assets/Agent as a Graph 03.svg>)

*图 3 — 类型化图的构成（Anatomy of a typed graph）*

边同样具有类型：一个节点的输出只有在类型匹配时，才能连接到另一个节点的输入。把 `forecast` 直接连接到 `pack` 无法通过编译，因为 `Forecast` 不是 `Approval`。当两个节点并不完全契合时，一条转换边会在传递过程中转换该值。

> [!quote]- 英文原文
> Edges are typed too: the output of a node connects to the input of another one only if the types fit. Connecting `forecast` straight to `pack` doesn’t compile, since a `Forecast` is not an `Approval`. When two nodes don’t quite fit, a transforming edge converts the value on the way.

节点会声明自己需要什么上下文，而运行这张图的 agent 会提供它：

- 普通节点不需要任何上下文。

- 读取或写入这次运行数据的节点会要求一个 `ExecutionContext`。

- 与模型交互的节点会要求一个 `ModelExecutionContext`。

> [!quote]- 英文原文
> A node declares the context it needs, and the agent running the graph provides it:
>
> - A plain node needs nothing.
>
> - A node that reads or writes the data of the run asks for an `ExecutionContext`.
>
> - A node that talks to the model asks for a `ModelExecutionContext`.

没有模型的 `GraphAgent` 如果发现某个节点需要 `ModelExecutionContext`，会拒绝构建，因此这个错误会在构建 agent 时暴露，而不是等到运行到一半才出现。

> [!quote]- 英文原文
> A `GraphAgent`, which has no model, refuses to be built if one of its nodes needs a `ModelExecutionContext`, so the mistake shows up when you build the agent, not in the middle of a run.

## 连接节点（Wiring Nodes）

对于直线流程，只需要 `Graph.sequence(..)`。旅行助手的图依次运行作为子图的工具调用循环、记住预测结果的节点、一个批准步骤，然后是生成打包清单的节点：

> [!quote]- 英文原文
> For a straight line, `Graph.sequence(..)` is all it takes. The graph of the trip assistant runs the tool calling loop as a subgraph, a node that remembers the forecast, an approval step, then the packing list:

**Java**

```java
Graph<Trip, PackingList> graph = Graph.sequence(AgentNodes.subgraph("forecast", forecast))
    .then(remember)
    .then(approve)
    .then(pack)
    .build();
```

**Kotlin**

```kotlin
val graph = graph<Trip, PackingList> {
    start then AgentNodes.subgraph("forecast", forecast) then remember then approve then pack then end
}
```

对于任何带有分支或循环的流程，`Graph.builder()` 会显式添加每一条边。普通边总是会被采用，条件边仅在其节点的输出匹配时才会被采用，而一个节点的出边会按照添加顺序依次测试。这已经足以表达“如果答案被拒绝，就返回重新起草”，而 `ToolCallLoop` 正是这样构建的。

> [!quote]- 英文原文
> For anything with branches or cycles, `Graph.builder()` adds each edge explicitly. A plain edge is always taken, a conditional edge is taken only when the output of its node matches, and the outgoing edges of a node are tested in the order they were added. That is enough to say "if the answer is rejected, go back and draft again", and `ToolCallLoop` is built exactly like that.

循环由迭代预算加以限制：默认情况下，agent 在 100 次节点执行之后停止，子图和子 agent 也计入其中，因此失控的循环会以错误结束，而不是带来一张账单。可以为某个 agent 调整预算，也可以为子 agent 调低预算。

> [!quote]- 英文原文
> Cycles are bounded by the iteration budget: by default, an agent stops after 100 node executions, subgraphs and subagents included, so a runaway loop ends with an error rather than a bill. The budget can be tuned for an agent, or lowered for a subagent.

## 传递数据（Passing Data Around）

大多数时候，数据从一个节点流向另一个节点，一个节点的输出就是另一个节点的输入。这是更受推崇的方式：它有类型、在图中清晰可见，并且易于测试。

> [!quote]- 英文原文
> Most of the time, data flows from one node to the next, the output of one being the input of the other. That is the preferred way: it is typed, visible in the graph and easy to test.

有时，在更靠后的位置还需要某个值，而中间隔着几个与它无关的节点；例如预测结果在批准步骤之后还要再次用于编写打包清单。为此，每个上下文都有一个带类型的存储，由带类型的键来索引：

> [!quote]- 英文原文
> Sometimes a value is needed further down, past a few nodes that have nothing to do with it, like the forecast, needed again to write the packing list after the approval step. For this, every context has a typed storage, indexed by typed keys:

**Java**

```java
static final Key<Forecast> FORECAST = Key.of("forecast", Forecast.class);

Node<Forecast, Forecast> remember = AgentNodes.builder("remember")
    .inputType(Forecast.class)
    .outputType(Forecast.class)
    .action((weather, ctx) -> {
        ctx.getStorage().set(FORECAST, weather);
        return weather;
    })
    .build();
```

**Kotlin**

```kotlin
val FORECAST = storageKey<Forecast>("forecast")

val remember = AgentNodes.builder("remember")
    .inputType<Forecast>()
    .outputType<Forecast>()
    .action { weather, ctx ->
        ctx.storage.set(FORECAST, weather)
        weather
    }
    .build()
```

存储保存这次运行自身产生的数据，并且是运行状态的一部分：它会随检查点一起保存，并在恢复时还原，因此其中的值必须能够序列化为 JSON。

> [!quote]- 英文原文
> Storage holds what the run itself produces, and is part of the state of the run: it is saved with the checkpoints and restored on resume, which is why its values must be serializable to JSON.

与之对应的是属性（attributes）：即交给这次运行的对象，例如租户、已认证的调用者或追踪 ID。属性会被嵌套上下文继承，一旦设置便不可变，并且不会被序列化，因为恢复时会重新设置它们，所以它们可以持有存活对象。一个经验法则是：如果某个值由节点产生，就把它放进存储；如果它是从外部交给这次运行的，它就是属性。

> [!quote]- 英文原文
> Its counterpart is attributes: objects given to the run, like a tenant, the authenticated caller or a trace id. Attributes are inherited by nested contexts, immutable once set, and not serialized, since they are set again on resume, so they can hold live objects. As a rule of thumb, if a node produced it, it goes in storage, and if it was handed to the run, it is an attribute.

## 与模型交互（Talking to the Model）

`ModelGraphAgent` 为图增加的能力主要只有一点：它的节点可以要求一个 `ModelExecutionContext`，从而能够调用模型并执行工具，同时完全不必直接暴露模型或工具本身：

> [!quote]- 英文原文
> What a `ModelGraphAgent` adds to a graph is mostly one thing: its nodes can ask for a `ModelExecutionContext`, which lets them call the model and execute tools, without ever exposing the model or the tools themselves:

**Java**

```java
Node<Approval, PackingList> pack = AgentNodes.builder("pack")
    .inputType(Approval.class)
    .outputType(PackingList.class)
    .actionWithModel((approval, ctx) -> ctx.callStructured(
            new UserMessage("Packing list for " + ctx.getStorage().get(FORECAST)), PackingList.class).value())
    .build();
```

**Kotlin**

```kotlin
val pack = AgentNodes.builder("pack")
    .inputType<Approval>()
    .outputType<PackingList>()
    .actionWithModel { _, ctx ->
        ctx.callStructured<PackingList>(UserMessage("Packing list for ${ctx.storage.get(FORECAST)}")).value()
    }
    .build()
```

一次模型调用会把 agent 的指令作为系统消息发送，随后附上对话的一个快照。该调用在不持有对话上任何锁的情况下进行；当模型作答时，请求和回复会在一次更新中一起追加。这样，即使图中的多个分支同时使用这段对话，也能保持其一致性。

> [!quote]- 英文原文
> A model call sends the instructions of the agent as a system message, followed by a snapshot of the conversation. The call happens outside of any lock on the conversation, and when the model answers, the request and the reply are appended together in a single update. That keeps the conversation consistent, even when several branches of a graph work with it at the same time.

同一个上下文还提供 `call(..)` 用于普通的模型调用，`callStructured(..)` 用于取回带类型的答案，以及 `executeToolCalls(..)` 用于执行模型请求的工具调用。因运行时异常而失败的工具不会导致整次运行失败：它的消息会作为这次调用的结果交还给模型，以便模型恢复。

> [!quote]- 英文原文
> The same context offers `call(..)` for a plain model call, `callStructured(..)` to get a typed answer back, and `executeToolCalls(..)` to run the tool calls the model asked for. A tool that fails with a runtime exception does not fail the run: its message is handed back to the model as the result of the call, so that the model can recover.

`AgentNodes` 提供了一些现成的节点，大多数图会把它们与自己的逻辑组合起来：

- `builder(..)` 由函数创建节点，例如 `remember` 和 `pack`。

- `callModel(..)`、`callModelStructured(..)` 和 `executeToolCalls(..)` 是自定义循环的构建模块。

- `subgraph(..)` 嵌入一张图，它共享该 agent 的模型、工具和对话。

- `interrupt(..)` 暂停运行，直到有人作答，参见[[Agent as a Graph#持久性与人工参与循环（Durability and Human in the Loop）|持久性与人工参与循环]]。

- `subAgent(..)` 和 `parallel(..)` 用于运行其他 agent 和分支，参见[[Agent as a Graph#三种组合方式（Three Ways to Compose）|三种组合方式]]和[[Agent as a Graph#并行分支（Parallel Branches）|并行分支]]。

> [!quote]- 英文原文
> `AgentNodes` provides ready-made nodes, which most graphs combine with their own logic:
>
> - `builder(..)` creates a node from a function, like `remember` and `pack`.
>
> - `callModel(..)`, `callModelStructured(..)` and `executeToolCalls(..)` are the building blocks of custom loops.
>
> - `subgraph(..)` embeds a graph, which shares the model, tools and conversation of the agent.
>
> - `interrupt(..)` pauses the run until a person answers, see [[Agent as a Graph#持久性与人工参与循环（Durability and Human in the Loop）|Durability and Human in the Loop]].
>
> - `subAgent(..)` and `parallel(..)` run other agents and branches, see [[Agent as a Graph#三种组合方式（Three Ways to Compose）|Three Ways to Compose]] and [[Agent as a Graph#并行分支（Parallel Branches）|Parallel Branches]].

## 工具调用循环就是一张图（The Tool Calling Loop Is a Graph）

上文使用的 `ToolCallLoop` 并不是 agent 内部的特殊机制：它是一张普通的图，由三个现成的节点构建而成。

> [!quote]- 英文原文
> The `ToolCallLoop` used above is not special machinery inside the agent: it is a plain graph, built from three ready-made nodes.

![作为图的工具调用循环](<assets/Agent as a Graph 04.svg>)

*图 4 — 作为图的工具调用循环（The tool call loop as a graph）*

`nodeSendInput` 用输入调用模型。如果模型请求调用工具，`nodeExecuteTool` 会运行它们，`nodeSendToolResult` 则把结果送回去；模型随后可能请求更多工具，如此反复。当模型不请求工具而直接作答时，图会以该答案结束，并把它转换为输出类型。

> [!quote]- 英文原文
> `nodeSendInput` calls the model with the input. If the model asks for tools, `nodeExecuteTool` runs them and `nodeSendToolResult` sends their results back, which may ask for more tools, and so on. When the model answers without asking for tools, the graph ends with that answer, converted to the output type.

因为它是图，所以它也是一个构建模块：

- 用作一个 agent 的图时，它提供的就是经典的循环。

- 像旅行助手中那样作为子图嵌入时，它只是众多步骤中的一步。

- 由于下一个节点会看到前一个节点的完整输出，循环之后的护栏可以是一个节点，在最终答案成为本次运行的输出之前对它进行检查。使用模型流式输出时，事件的消费者已经收到了增量，但这些只是预览。

> [!quote]- 英文原文
> Because it is a graph, it is a building block:
>
> - Used as the graph of an agent, it gives the classic loop.
>
> - Embedded as a subgraph, as in the trip assistant, it is one step among others.
>
> - Since the next node sees the complete output of the previous one, a guardrail after the loop is a node that checks the final answer before it becomes the output of the run. With model streaming, the consumer of the events has already received its deltas, which are a preview.

如果你需要循环没有实现的功能，可以用 `call(..)` 和 `executeToolCalls(..)` 把它写进一个节点，再以同样的方式组合起来。

> [!quote]- 英文原文
> If you need something the loop doesn’t do, write it in a node with `call(..)` and `executeToolCalls(..)`, and compose it the same way.

## 执行上下文（Execution Contexts）

`ExecutionContext` 在开始尝试运行一个 agent 时创建，并在这次尝试结束时结束。它保存一次运行所共享的一切：运行标识、对话、存储、属性，以及用于发布事件并运行[[Agent as a Graph#持久性与人工参与循环（Durability and Human in the Loop）|特性]]的管道。

> [!quote]- 英文原文
> An `ExecutionContext` is created when an attempt to run an agent starts, and ends with that attempt. It holds everything a run shares: the run identification, the conversation, the storage, the attributes, and the pipeline that publishes events and runs the [[Agent as a Graph#持久性与人工参与循环（Durability and Human in the Loop）|features]].

上下文构成一棵树：

> [!quote]- 英文原文
> Contexts form a tree:

![执行上下文树](<assets/Agent as a Graph 05.svg>)

*图 5 — 执行上下文树（Tree of execution contexts）*

- 根上下文属于顶层 agent。

- 子图会得到一个嵌套上下文：作为同一个 agent 的一个片段，它共享父级的对话，但拥有自己的存储。

- 子 agent 也会得到一个嵌套上下文，但它的对话是独立的，会按照它的[[Subagents#子智能体的对话（Conversation of a Subagent）|传播]]从父级的对话派生。

- 每个并行分支都在自己的线程上、一个嵌套上下文中运行；其对话默认从父级对话分叉而来，也可以是隔离的，并且永远不会合并回去。

> [!quote]- 英文原文
> - The root context belongs to the top-level agent.
>
> - A subgraph gets a nested context: as a fragment of the same agent, it shares the conversation of its parent, with a storage of its own.
>
> - A subagent also gets a nested context, but its conversation is its own, derived from the one of its parent according to its [[Subagents#子智能体的对话（Conversation of a Subagent）|propagation]].
>
> - Each parallel branch runs in a nested context on its own thread, with a conversation forked from the one of its parent by default, or isolated, and never merged back.

每个上下文都知道自己的父级，以及从根开始的路径，例如 `forecast/` 或 `reviews[security]/`。事件会携带这条路径，因此你总能判断某件事发生在树中的什么位置。

> [!quote]- 英文原文
> Each context knows its parent and its path from the root, like `forecast/` or `reviews[security]/`. Events carry that path, so you can always tell where in the tree something happened.

## 三种组合方式（Three Ways to Compose）

图与其他图和 agent 组合的方式恰好有三种。

> [!quote]- 英文原文
> Graphs compose with other graphs and agents in exactly three ways.

![三种组合方式](<assets/Agent as a Graph 06.svg>)

*图 6 — 三种组合方式（Three ways to compose）*

- 将图作为子图：`AgentNodes.subgraph(name, graph)` 把一个 `Graph<A, B>` 嵌入为另一张图的一个节点。它属于同一个 agent，并使用该 agent 的模型、工具、指令和对话，例如旅行助手中的工具调用循环。

- 将 agent 作为子 agent：`AgentNodes.subAgent(name, agent)` 把一个 `Agent<A, B>` 嵌入为一个节点。它是另一个 agent，有自己的模型、工具和指令，其对话由它的传播设置决定，参见 [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]]。

- 将 agent 作为工具：`AgentTools.asToolCallback(agent)` 把一个 `Agent<A, B>` 暴露给模型，由模型决定是否调用它以及何时调用，并使用模型选择的参数，参见[[Subagents#作为工具的智能体（Agent as a Tool）|将 Agent 作为工具]]。

> [!quote]- 英文原文
> - A graph as a subgraph: `AgentNodes.subgraph(name, graph)` embeds a `Graph<A, B>` as a node of another graph. It is part of the same agent, and uses its model, tools, instructions and conversation, like the tool calling loop of the trip assistant.
>
> - An agent as a subagent: `AgentNodes.subAgent(name, agent)` embeds an `Agent<A, B>` as a node. It is another agent, with its own model, tools and instructions, and its conversation is set by its propagation, see [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]].
>
> - An agent as a tool: `AgentTools.asToolCallback(agent)` exposes an `Agent<A, B>` to a model, which decides whether and when to call it, with the arguments it chooses, see [[Subagents#作为工具的智能体（Agent as a Tool）|Agent as a Tool]].

**Java**

```java
Node<Trip, Forecast> viaSubgraph = AgentNodes.subgraph("forecast", forecast);
Node<Trip, Forecast> viaSubagent = AgentNodes.subAgent("forecast", forecaster);
ToolCallback asTool = AgentTools.asToolCallback(forecaster);
```

**Kotlin**

```kotlin
val viaSubgraph: Node<Trip, Forecast> = AgentNodes.subgraph("forecast", forecast)
val viaSubagent: Node<Trip, Forecast> = AgentNodes.subAgent("forecast", forecaster)
val asTool: ToolCallback = AgentTools.asToolCallback(forecaster)
```

## 并行分支（Parallel Branches）

图只有一个游标，所以并行节点也只是与其他节点一样的一个节点。`AgentNodes.parallel(..)` 会同时运行多个节点，并在其各分支完成后返回。分支可以是任意节点，包括子图或子 agent。

> [!quote]- 英文原文
> A graph has a single cursor, so parallelism is a node like any other. `AgentNodes.parallel(..)` runs several nodes at once, and returns when its branches are done. A branch can be any node, including a subgraph or a subagent.

什么算作完成由 `SelectionPolicy` 决定：等待所有分支、取第一个成功的结果并取消其他分支、要求在超时时间内达到规定数量，或者使用你自己的策略。随后，组合器可以把各个输出（即使来自不同类型的分支）合并为该节点的单个输出。

> [!quote]- 英文原文
> What counts as done is decided by a `SelectionPolicy`: wait for all branches, take the first success and cancel the others, require a quorum within a timeout, or a policy of your own. A combiner can then turn the outputs, even of branches of different types, into the single output of the node.

每个分支都在各自的线程上、一个嵌套上下文中运行；在 Java 21 及更高版本中，这些是虚拟线程。分支的对话默认从父级对话分叉而来，也可以是隔离的。为了保证持久性，一个并行节点是原子的：如果在它执行到一半时运行被中断，恢复时会把这个节点作为一个整体重新执行。

> [!quote]- 英文原文
> Each branch runs on its own thread, virtual on Java 21 and later, in a nested context, with a forked conversation by default, or an isolated one. For durability, a parallel node is atomic: a run interrupted in the middle of one resumes by executing it again as a whole.

## 持久性与人工参与循环（Durability and Human in the Loop）

所有不属于图本身职责的事情，都通过[[Agent＜I, O＞ (Incubating)#特性（Features）|特性]]进入上下文的管道：钩子、拦截器和监听器。图并不知道它们的存在，而在顶层 agent 上启用的一项特性也会观察它的子 agent。

> [!quote]- 英文原文
> Everything that is not the business of the graph goes into the pipeline of the context, through [[Agent＜I, O＞ (Incubating)#特性（Features）|features]]: hooks, interceptors and listeners. The graph doesn’t know about them, and a feature enabled on the top-level agent also observes its subagents.

`CheckpointFeature` 会在节点上安装一个拦截器：每个节点完成后，它会保存一个检查点，其中记录运行进行到了哪里、对话以及存储。正是这一点让一次运行具备持久性。如果进程崩溃，使用同一个运行标识再次运行该 agent，它就会从最后完成的节点之后继续，而不会重新执行已完成节点的模型调用和工具。它适用于任意深度，包括子图和子 agent 内部；一次运行完成后，它的检查点会被删除。

> [!quote]- 英文原文
> The `CheckpointFeature` installs an interceptor on nodes: after each node completes, it saves a checkpoint, with where the run is, its conversation and its storage. This is what makes a run durable. If the process crashes, running the agent again with the same run identification picks it up after the last completed node, without executing again the model calls and tools of the finished nodes. It works at any depth, inside subgraphs and subagents, and the checkpoints of a run are deleted once it completes.

![通过检查点从崩溃中恢复](<assets/Agent as a Graph 07.svg>)

*图 7 — 通过检查点从崩溃中恢复（Crash recovery with checkpoints）*

也正是这一点使人工参与循环成为可能，而无需额外的机制。`AgentNodes.interrupt(..)` 会用一个问题暂停运行。在问题等待答案期间，不会有任何东西运行；这段等待可能持续数分钟甚至数天，即使应用使用 `FileCheckpointStore` 这样的持久化存储重启也依然如此。回答之后，运行会从暂停处恢复。

> [!quote]- 英文原文
> It is also what makes human in the loop possible, with no further machinery. `AgentNodes.interrupt(..)` pauses the run with a question. Nothing runs while the question waits for an answer, which can take minutes or days, even across a restart of the application with a durable store like the `FileCheckpointStore`. Answering resumes the run where it left off.

![人工参与循环](<assets/Agent as a Graph 08.svg>)

*图 8 — 人工参与循环（Human in the loop）*

完整的旅行助手，包含批准步骤并使用 `CheckpointFeature`：

> [!quote]- 英文原文
> The complete trip assistant, with its approval step and the `CheckpointFeature`:

**Java**

```java
static final Key<Forecast> FORECAST = Key.of("forecast", Forecast.class);

Graph<Trip, Forecast> forecast = ToolCallLoop.builder()
    .inputType(Trip.class, trip -> "Forecast the weather in %s for %d days".formatted(trip.city(), trip.days()))
    .outputType(Forecast.class)
    .build();

Node<Forecast, Forecast> remember = AgentNodes.builder("remember")
    .inputType(Forecast.class)
    .outputType(Forecast.class)
    .action((weather, ctx) -> {
        ctx.getStorage().set(FORECAST, weather);
        return weather;
    })
    .build();

Node<Forecast, Approval> approve = AgentNodes.interrupt("approve", Forecast.class, Approval.class,
        weather -> "Go ahead with this forecast: %s?".formatted(weather.summary()));

Node<Approval, PackingList> pack = AgentNodes.builder("pack")
    .inputType(Approval.class)
    .outputType(PackingList.class)
    .actionWithModel((approval, ctx) -> ctx.callStructured(
            new UserMessage("Packing list for " + ctx.getStorage().get(FORECAST)), PackingList.class).value())
    .build();

Graph<Trip, PackingList> graph = Graph.sequence(AgentNodes.subgraph("forecast", forecast))
    .then(remember)
    .then(approve)
    .then(pack)
    .build();

Agent<Trip, PackingList> agent = ModelGraphAgent.builder(graph, chatModel)
    .instructions("You help travelers plan trips")
    .tools(new WeatherTools())
    .enable(new CheckpointFeature(checkpointStore))
    .build();

try {
    agent.result(new Trip("Lisbon", 4));
}
catch (InteractionRequiredException ex) {
    // ex.getPayload() is the question, shown to a person whenever it suits them
    PackingList packingList = agent.resumeResult(ex.getRunId(), new Approval(true, "Looks good")).output();
}
```

**Kotlin**

```kotlin
val FORECAST = storageKey<Forecast>("forecast")

val agent = modelGraphAgent<Trip, PackingList>(chatModel) {
    instructions("You help travelers plan trips")
    tools(WeatherTools())
    enable(CheckpointFeature(checkpointStore))
    val forecast = subgraph("forecast", toolCallLoop<Trip, Forecast> { "Forecast the weather in ${it.city} for ${it.days} days" })
    val remember = node<Forecast, Forecast>("remember") { weather, ctx ->
        ctx.storage.set(FORECAST, weather)
        weather
    }
    val approve = interrupt<Forecast, Approval>("approve") { weather -> "Go ahead with this forecast: ${weather.summary}?" }
    val pack = node<Approval, PackingList>("pack") { _, ctx ->
        ctx.callStructured<PackingList>(UserMessage("Packing list for ${ctx.storage.get(FORECAST)}")).value()
    }
    start then forecast then remember then approve then pack then end
}

try {
    agent.result(Trip("Lisbon", 4))
}
catch (ex: InteractionRequiredException) {
    // ex.payload is the question, shown to a person whenever it suits them
    val packingList = agent.resumeResult(ex.runId, Approval(true, "Looks good")).output()
}
```

当运行恢复时，不会再次为预测结果调用模型：运行会从最后一个检查点继续，再次运行 `approve` 步骤，而这一次它会收到答案。由于图恢复时会从最后一个已完成节点的输出开始重新沿边前进，所以其边的条件必须是该输出的纯函数。

> [!quote]- 英文原文
> When the run resumes, the model is not called again for the forecast: the run continues from its last checkpoint, running the `approve` step again, which this time receives the answer. Since a graph follows its edges again from the output of the last completed node when it resumes, the conditions of its edges must be pure functions of that output.

## 延伸阅读（Learn More）

- [深入 ModelGraphAgent：将你的 agent 表示为图](https://spring.io/blog/2026/12/09/spring-ai-modelgraphagent)，这是本页所依据的博客文章。

- `Agent<I, O>` 的[设计文档](https://github.com/spring-projects-experimental/spring-ai-agent/blob/main/DESIGN.md)。

- [代码仓库](https://github.com/spring-projects-experimental/spring-ai-agent)的集成测试，它们全都使用脚本化的模型离线运行，例如 `HumanInTheLoopTests`、`ParallelTests` 和 `TripPlannerTests`。

> [!quote]- 英文原文
> - [Inside ModelGraphAgent: your agent as a graph](https://spring.io/blog/2026/12/09/spring-ai-modelgraphagent), the blog post this page is based on.
>
> - The [design document](https://github.com/spring-projects-experimental/spring-ai-agent/blob/main/DESIGN.md) of `Agent<I, O>`.
>
> - The integration tests of the [repository](https://github.com/spring-projects-experimental/spring-ai-agent), which all run offline with a scripted model, like `HumanInTheLoopTests`, `ParallelTests` and `TripPlannerTests`.

**来源**：[Agent as a Graph](https://docs.spring.io/spring-ai/reference/agents/graph.html) · Spring AI 2.1.1 · 译于 2026-12-20
