---
title: 子智能体
source: https://docs.spring.io/spring-ai/reference/agents/subagents.html
source_title: Subagents
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 子智能体（Subagents）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!important] 重要
> **孵化中**
>
> `Agent<I, O>` 及基于它构建的智能体孵化于 [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) 仓库，并计划成为 Spring AI 3.0 的一部分。在此之前，它们按自己的时间表发布，使用 `org.springframework.experimental.ai` group id，见[[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|依赖项]]。它们的 API 仍可能发生变化，欢迎通过 [issues](https://github.com/spring-projects-experimental/spring-ai-agent/issues) 对其设计提出反馈。

> [!quote]- 英文原文
> **Incubating**
>
> `Agent<I, O>` and the agents built on it incubate in the [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) repository, and are planned to become part of Spring AI 3.0. Until then, they are released on their own schedule, with the `org.springframework.experimental.ai` group id, see [[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|Dependencies]]. Their API can still change, and feedback on their design is welcome as [issues](https://github.com/spring-projects-experimental/spring-ai-agent/issues).

子智能体是另一个 [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]]，它使用自己的模型、工具、指令和对话来处理任务的一部分，然后返回其输出。这让每个智能体的上下文保持聚焦，并让每个智能体只拥有其任务所需的工具和权限。

> [!quote]- 英文原文
> A subagent is another [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]], which works on a part of the task with its own model, tools, instructions and conversation, then returns its output. This keeps the context of each agent focused, and gives each one only the tools and permissions its task needs.

一个智能体以两种方式运行子智能体：

|  | 作为节点 | 作为工具 |
| --- | --- | --- |
| 创建方式 | `AgentNodes.subAgent(name, agent)` | `AgentTools.asToolCallback(agent)` |
| 运行时机 | 父智能体的图运行到该节点时。 | 父智能体的模型调用该工具时。 |
| 输入与输出 | 该智能体带类型的输入与输出。 | 由模型选择的参数，以及序列化为 JSON 的输出。 |
| 对话 | 默认是父智能体对话的副本。 | 为空：子智能体只知道模型传给它的内容。 |
| 适用场景 | 步骤可预先确定，例如先分诊再搜索，见 [[Subagents#GraphAgent 图智能体（GraphAgent）\|GraphAgent 图智能体]]。 | 由模型决定是否委派，例如助手在需要时把任务的一部分交给专门的智能体，见[[Subagents#作为工具的智能体（Agent as a Tool）\|作为工具的智能体]]。 |

> [!quote]- 英文原文
> An agent runs a subagent in two ways:
>
> |  | As a node | As a tool |
> | --- | --- | --- |
> | Created with | `AgentNodes.subAgent(name, agent)` | `AgentTools.asToolCallback(agent)` |
> | Run when | The graph of the parent agent reaches the node. | The model of the parent agent calls the tool. |
> | Input and output | The typed input and output of the agent. | Arguments chosen by the model, and the output serialized as JSON. |
> | Conversation | A copy of the conversation of the parent, by default. | Empty: the subagent only knows what the model passes to it. |
> | Choose it for | Steps known in advance, like a triage followed by a search, see [[Subagents#GraphAgent 图智能体（GraphAgent）\|GraphAgent]]. | Delegation decided by the model, like an assistant that hands a part of the task to a specialized agent when it needs to, see [[Subagents#作为工具的智能体（Agent as a Tool）\|Agent as a Tool]]. |

## GraphAgent 图智能体（GraphAgent）

`GraphAgent` 没有模型、工具或指令：它的节点运行子智能体（由 `AgentNodes.subAgent(..)` 创建），并由它的图决定接下来运行哪一个。它适用于步骤可以预先确定的场景，因为步骤的顺序是确定的，而且每一步都是带类型的。它的图使用与 [[Agent as a Graph|`ModelGraphAgent`]] 相同的节点和边构建，后者也可以运行子智能体节点来委派其任务的一部分。与作为同一个智能体片段的子图不同，子智能体带有自己的模型、工具和指令。

> [!quote]- 英文原文
> A `GraphAgent` has no model, tools or instructions: its nodes run subagents, created with `AgentNodes.subAgent(..)`, and its graph decides which one runs next. It fits when the steps are known in advance, since the order of the steps is deterministic and each step is typed. Its graph is built with the same nodes and edges as the one of a [[Agent as a Graph|`ModelGraphAgent`]], which can also run subagent nodes to delegate a part of its task. Unlike a subgraph, which is a fragment of the same agent, a subagent brings its own model, tools and instructions.

`ChatClientAgent` 将现有的 [[Agent with ChatClient|`ChatClient`]] 引入图中，并带有它自己的模型、工具和 advisor。下面的智能体处理航班取消：一个 `ChatClient` 将乘客的消息分诊为一个 `Disruption`，然后两个智能体同时搜索改签选项，各自拥有自己的指令和工具，最先找到的选项获胜：

> [!quote]- 英文原文
> `ChatClientAgent` brings an existing [[Agent with ChatClient|`ChatClient`]] into the graph, with its own model, tools and advisors. The following agent handles a cancelled flight: a `ChatClient` triages the message of the passenger into a `Disruption`, then two agents search for rebooking options at once, each with its own instructions and tools, and the first option found wins:

![运行一个 ChatClientAgent 的 GraphAgent](<assets/Subagents 01.svg>)

*图 1 — 运行一个 ChatClientAgent 的 GraphAgent（A GraphAgent running a ChatClientAgent）*

**Java**

```java
Agent<String, Disruption> triage = ChatClientAgent.of(triageClient, Disruption.class);

Graph<Disruption, Option> search = ToolCallLoop.builder()
    .inputType(Disruption.class)
    .outputType(Option.class)
    .build();
Agent<Disruption, Option> flights = ModelGraphAgent.builder(search, chatModel)
    .instructions("Find a seat on another flight of our airline")
    .tools(flightTools)
    .build();
Agent<Disruption, Option> rail = ModelGraphAgent.builder(search, chatModel)
    .instructions("Find a train to the destination")
    .tools(railTools)
    .build();

Node<Disruption, List<Option>> rebook = AgentNodes.parallel("rebook",
        List.of(AgentNodes.subAgent("flights", flights), AgentNodes.subAgent("rail", rail)),
        SelectionPolicy.<Option>first().withTimeout(Duration.ofSeconds(30)));

Graph<String, List<Option>> graph = Graph.sequence(AgentNodes.subAgent("triage", triage))
    .then(rebook)
    .build();
Agent<String, List<Option>> agent = GraphAgent.builder(graph).build();

List<Option> options = agent.result("My flight to Lyon is cancelled").output();
```

**Kotlin**

```kotlin
val triage = ChatClientAgent.of(triageClient, Disruption::class.java)

val search = toolCallLoop<Disruption, Option>()
val flights = modelGraphAgent<Disruption, Option>(chatModel) {
    instructions("Find a seat on another flight of our airline")
    tools(flightTools)
    start then subgraph("search", search) then end
}
val rail = modelGraphAgent<Disruption, Option>(chatModel) {
    instructions("Find a train to the destination")
    tools(railTools)
    start then subgraph("search", search) then end
}

val agent = graphAgent<String, List<Option>> {
    val rebook = parallel("rebook", SelectionPolicy.first<Option>().withTimeout(Duration.ofSeconds(30)),
            subAgent("flights", flights), subAgent("rail", rail))
    start then subAgent("triage", triage) then rebook then end
}

val options = agent.result("My flight to Lyon is cancelled").output()
```

`AgentNodes.parallel(..)` 会同时运行它的各个节点，每个节点在自己的线程上运行，在 Java 21 及更高版本中是虚拟线程。`SelectionPolicy` 决定该节点返回哪些输出，以及何时停止等待其他分支（这些分支随后会被取消）：`all()`、第一个成功的 `first()`，或者用于凑足法定人数的 `atLeast(n, timeout)`。

> [!quote]- 英文原文
> `AgentNodes.parallel(..)` runs its nodes at once, each on its own thread, virtual on Java 21 and later. A `SelectionPolicy` decides which outputs the node returns, and when to stop waiting for the other branches, which are then cancelled: `all()`, the `first()` to succeed, or `atLeast(n, timeout)` for a quorum.

> [!note] 说明
> `ChatClientAgent` 从本次运行的对话中获取历史记录，因此它的 `ChatClient` 不应带有记忆 advisor：请改为在顶层智能体上启用 `SessionFeature`，见[[Agent＜I, O＞ (Incubating)#内置特性（Built-in Features）|内置特性]]。

> [!quote]- 英文原文
> A `ChatClientAgent` gets the history from the conversation of the run, so its `ChatClient` should not have a memory advisor: enable the `SessionFeature` on the top-level agent instead, see [[Agent＜I, O＞ (Incubating)#内置特性（Built-in Features）|Built-in Features]].

### 子智能体的对话（Conversation of a Subagent）

传给 `AgentNodes.subAgent(..)` 的 `ExecutionContextPropagation` 决定子智能体的对话从什么开始：

| 传播方式 | 子智能体的对话 |
| --- | --- |
| `DELEGATED`，默认 | 从父智能体对话的副本开始。完成后，只有它的请求和最终答案会追加到父智能体的对话中，不包含它的工具调用。 |
| `FORKED`，并行分支的默认值 | 从父智能体对话的副本开始，不会向父智能体回传任何内容。 |
| `ISOLATED` | 从空对话开始。 |

> [!quote]- 英文原文
> An `ExecutionContextPropagation`, given to `AgentNodes.subAgent(..)`, decides what the conversation of the subagent starts from:
>
> | Propagation | Conversation of the subagent |
> | --- | --- |
> | `DELEGATED`, the default | Starts from a copy of the conversation of the parent. On completion, only its request and final answer are appended to the conversation of the parent, not its tool calls. |
> | `FORKED`, the default for parallel branches | Starts from a copy of the conversation of the parent, and nothing goes back to the parent. |
> | `ISOLATED` | Starts empty. |

`ExecutionContextPropagation.builder()` 创建自定义的传播方式，它可以以选定的消息开始子智能体的对话，或者降低它的迭代预算。

> [!quote]- 英文原文
> `ExecutionContextPropagation.builder()` creates a custom propagation, which can start the conversation of the subagent with chosen messages, or lower its iteration budget.

## 作为工具的智能体（Agent as a Tool）

`AgentTools.asToolCallback(agent)` 将任意 `Agent<I, O>` 转换为一个[[Tool Calling|工具]]，其名称和描述来自该智能体的 `name(..)` 和 `description(..)`，其参数即为该智能体的输入。父智能体的模型像调用其他任何工具一样决定何时调用它，因此它既适用于 `ChatClient`，也适用于 `ModelGraphAgent`。

> [!quote]- 英文原文
> `AgentTools.asToolCallback(agent)` turns any `Agent<I, O>` into a [[Tool Calling|tool]], named and described by the `name(..)` and `description(..)` of the agent, whose arguments are the input of the agent. The model of the parent decides when to call it, like any other tool, so it works with a `ChatClient` as well as with a `ModelGraphAgent`.

下面的这些助手分别用 `ChatClient` 和 `ModelGraphAgent` 构建，它们把由独立智能体运行的 [[Agent as a Graph#模型图 Agent（ModelGraphAgent）|`ModelGraphAgent`]] 预测图作为一个工具来调用：

> [!quote]- 英文原文
> The following assistants, built with a `ChatClient` and with a `ModelGraphAgent`, call the forecasting graph of [[Agent as a Graph#模型图 Agent（ModelGraphAgent）|`ModelGraphAgent`]], run by an agent of its own, as a tool:

**Java**

```java
Agent<Trip, Forecast> forecaster = ModelGraphAgent.builder(forecast, chatModel)
    .name("forecaster")
    .description("Forecasts the weather of a trip")
    .tools(new WeatherTools())
    .build();

// With a ChatClient
ChatClient chatClientAssistant = chatClientBuilder
    .defaultSystem("You help travelers plan trips")
    .defaultTools(AgentTools.asToolCallback(forecaster))
    .build();

// With a ModelGraphAgent
Agent<String, String> modelGraphAssistant = ModelGraphAgent.builder(ToolCallLoop.create(), chatModel)
    .instructions("You help travelers plan trips")
    .toolCallbacks(AgentTools.asToolCallback(forecaster))
    .build();
```

**Kotlin**

```kotlin
val forecaster = modelGraphAgent<Trip, Forecast>(chatModel) {
    name("forecaster")
    description("Forecasts the weather of a trip")
    tools(WeatherTools())
    start then subgraph("forecast", forecast) then end
}

// With a ChatClient
val chatClientAssistant = chatClientBuilder
    .defaultSystem("You help travelers plan trips")
    .defaultTools(AgentTools.asToolCallback(forecaster))
    .build()

// With a ModelGraphAgent
val modelGraphAssistant = modelGraphAgent<String, String>(chatModel) {
    instructions("You help travelers plan trips")
    toolCallbacks(AgentTools.asToolCallback(forecaster))
    start then subgraph("loop", toolCallLoop<String, String>()) then end
}
```

子智能体从空对话开始，只有它的输出作为工具调用的结果返回给父智能体，这使子智能体自己的工具调用不会进入父智能体的上下文。由 `Agent<I, O>` 调用时，子智能体嵌套在其父智能体的运行中执行：它继承该运行的属性，例如已认证的调用者（模型既看不到也无法伪造它），并且父智能体的各项特性会观察它的步骤。由普通的 `ChatClient` 调用时，它在自己独立的运行中执行。

> [!quote]- 英文原文
> The subagent starts with an empty conversation, and only its output goes back to the parent, as the result of the tool call, which keeps its own tool calls out of the context of the parent. Called by an `Agent<I, O>`, the subagent runs nested in the run of its parent: it inherits the attributes of the run, like the authenticated caller, which the model can neither see nor forge, and the features of the parent observe its steps. Called by a plain `ChatClient`, it runs in a run of its own.

**来源**：[Subagents](https://docs.spring.io/spring-ai/reference/agents/subagents.html) · Spring AI 2.1.1 · 译于 2026-12-20
