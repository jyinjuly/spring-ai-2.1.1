---
title: Agent<I, O>（孵化中）
source: https://docs.spring.io/spring-ai/reference/agents/foundations.html
source_title: Agent<I, O> (Incubating)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Agent<I, O>（孵化中）（Agent<I, O> (Incubating)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!important] 重要
> **孵化中**
>
> `Agent<I, O>` 以及基于它构建的各个智能体在 [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) 仓库中孵化，并计划成为 Spring AI 3.0 的一部分。在此之前，它们按自己的节奏发布，group id 为 `org.springframework.experimental.ai`，参见[[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|依赖]]。它们的 API 仍可能变化，欢迎通过 [issues](https://github.com/spring-projects-experimental/spring-ai-agent/issues) 对其设计提出反馈。

> [!quote]- 英文原文
> **Incubating**
>
> `Agent<I, O>` and the agents built on it incubate in the [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) repository, and are planned to become part of Spring AI 3.0. Until then, they are released on their own schedule, with the `org.springframework.experimental.ai` group id, see [[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|Dependencies]]. Their API can still change, and feedback on their design is welcome as [issues](https://github.com/spring-projects-experimental/spring-ai-agent/issues).

`Agent<I, O>` 是一种面向任意类型智能体的类型安全抽象，适用于 Java 和 Kotlin，以输入和输出作为类型参数，例如 Java record、Kotlin data class 或 `String`：

> [!quote]- 英文原文
> `Agent<I, O>` is a type-safe abstraction for any kind of agent, for Java and Kotlin, typed by its input and its output, like Java records, Kotlin data classes or `String`:

**Java**

```java
AgentRunResult<O> result(I input);                                      // synchronous run
AgentRun<O> run(I input);                                               // asynchronous run
<R> AgentRunResult<O> resumeResult(RunIdentification runId, R value);   // resume an interrupted run
<R> AgentRun<O> resumeRun(RunIdentification runId, R value);
```

**Kotlin**

```kotlin
fun result(input: I): AgentRunResult<O>                                             // synchronous run
fun run(input: I): AgentRun<O>                                                      // asynchronous run
fun <R : Any> resumeResult(runId: RunIdentification, value: R): AgentRunResult<O>   // resume an interrupted run
fun <R : Any> resumeRun(runId: RunIdentification, value: R): AgentRun<O>
```

由于每个智能体都是 `Agent<I, O>`，智能体可以相互组合：[[Subagents#GraphAgent 图智能体（GraphAgent）|图]]把智能体作为节点来运行，模型把它们作为[[Subagents#作为工具的智能体（Agent as a Tool）|工具]]来调用，而通过 [[Protocols#智能体间协议 A2A（A2A）|A2A]] 调用的远程智能体也与任何其他智能体一样。[[Agent with ChatClient|`ChatClient`]] 仍然是构建智能体的稳定方式，`Agent<I, O>` 与它协同工作，而不是取代它。

> [!quote]- 英文原文
> Since every agent is an `Agent<I, O>`, agents compose: a [[Subagents#GraphAgent 图智能体（GraphAgent）|graph]] runs agents as nodes, a model calls them as [[Subagents#作为工具的智能体（Agent as a Tool）|tools]], and a remote agent called through [[Protocols#智能体间协议 A2A（A2A）|A2A]] is an agent like any other. The [[Agent with ChatClient|`ChatClient`]] remains a stable way to build agents, and `Agent<I, O>` works with it rather than replacing it.

以下智能体实现了 `Agent<I, O>`：

| 智能体 | 用途 |
| --- | --- |
| `ModelGraphAgent` | 以图的方式构建一个拥有模型和工具的智能体，参见 [[Agent as a Graph#模型图 Agent（ModelGraphAgent）\|模型图 Agent]]。 |
| `GraphAgent` | 用图来编排其他智能体，自身不带模型，参见 [[Subagents#GraphAgent 图智能体（GraphAgent）\|GraphAgent 图智能体]]。 |
| `ChatClientAgent` | 把一个 `ChatClient`（连同它的工具和 advisor）暴露为 `Agent<String, O>`，其中 `O` 是其结构化输出类型，若为文本则为 `String`。 |
| `A2ARemoteAgent` | 通过 A2A 协议调用远程智能体，参见 [[Protocols#智能体间协议 A2A（A2A）\|智能体间协议 A2A]]。 |

> [!quote]- 英文原文
> The following agents implement `Agent<I, O>`:
>
> | Agent | Use it to |
> | --- | --- |
> | `ModelGraphAgent` | Build an agent as a graph that owns a model and tools, see [[Agent as a Graph#模型图 Agent（ModelGraphAgent）\|ModelGraphAgent]]. |
> | `GraphAgent` | Orchestrate other agents with a graph, without a model of its own, see [[Subagents#GraphAgent 图智能体（GraphAgent）\|GraphAgent]]. |
> | `ChatClientAgent` | Expose a `ChatClient`, with its tools and advisors, as an `Agent<String, O>`, `O` being its structured output type, or `String` for text. |
> | `A2ARemoteAgent` | Call a remote agent through the A2A protocol, see [[Protocols#智能体间协议 A2A（A2A）\|A2A]]. |

每个智能体的行为都可以用[[Agent＜I, O＞ (Incubating)#特性（Features）|特性]]来扩展，例如对话记忆、持久化执行或人在回路。概览请参见[发布公告博客](https://spring.io/blog/2026/12/03/spring-ai-agent-announcement)，各项特性的细节请参见[设计文档](https://github.com/spring-projects-experimental/spring-ai-agent/blob/main/DESIGN.md)。

> [!quote]- 英文原文
> The behavior of each agent is extended with [[Agent＜I, O＞ (Incubating)#特性（Features）|features]], like conversation memory, durable execution or a person in the loop. See the [announcement blog post](https://spring.io/blog/2026/12/03/spring-ai-agent-announcement) for an overview, and the [design document](https://github.com/spring-projects-experimental/spring-ai-agent/blob/main/DESIGN.md) for the details of each feature.

## 依赖（Dependencies）

开始一个新项目最简单的方式是使用 [start.spring.io](https://start.spring.io/#!jvmVersion=25&dependencies=spring-ai-agent)。否则，请把 `spring-ai-agent` 依赖添加到 Spring AI 2.1 项目中：

> [!quote]- 英文原文
> The simplest way to start a project is [start.spring.io](https://start.spring.io/#!jvmVersion=25&dependencies=spring-ai-agent). Otherwise, add the `spring-ai-agent` dependency to a Spring AI 2.1 project:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.experimental.ai</groupId>
    <artifactId>spring-ai-agent</artifactId>
    <version>0.8.0</version>
</dependency>
```

**Gradle**

```gradle
dependencies {
    implementation 'org.springframework.experimental.ai:spring-ai-agent:0.8.0'
}
```

其他模块使用相同的 group id，添加各项特性以及对 A2A 的支持：

| 模块 | 内容 |
| --- | --- |
| `spring-ai-agent` | 智能体、图、执行上下文、事件和特性，适用于同步和异步运行。 |
| `spring-ai-agent-checkpoint` | `CheckpointFeature`，用于在崩溃或中断之后恢复运行。 |
| `spring-ai-agent-session` | `SessionFeature`，用于在[[Session API]]中保存对话。 |
| `spring-ai-agent-a2a-client` | `A2ARemoteAgent`，用于把远程 A2A 智能体作为 `Agent<I, O>` 调用。 |
| `spring-ai-agent-a2a-server` | `ConvertingAgent` 和 `AgentExecutorAdapter`，用于把 `Agent<I, O>` 暴露为 A2A 智能体。 |

> [!quote]- 英文原文
> The other modules, with the same group id, add features and the A2A support:
>
> | Module | Contents |
> | --- | --- |
> | `spring-ai-agent` | The agents, graphs, execution contexts, events and features, for synchronous and asynchronous runs. |
> | `spring-ai-agent-checkpoint` | `CheckpointFeature`, to resume a run after a crash or an interruption. |
> | `spring-ai-agent-session` | `SessionFeature`, to keep the conversation in a [[Session API]]. |
> | `spring-ai-agent-a2a-client` | `A2ARemoteAgent`, to call a remote A2A agent as an `Agent<I, O>`. |
> | `spring-ai-agent-a2a-server` | `ConvertingAgent` and `AgentExecutorAdapter`, to expose an `Agent<I, O>` as an A2A agent. |

## 运行智能体（Running an Agent）

`result(..)` 在调用者的线程上运行智能体，并返回其输出，同时附带该次运行的消息和 token 用量。`run(..)` 则在一个独立线程（在 Java 21 及更高版本上为虚拟线程）上运行同一个智能体，并返回一个 `AgentRun`；它的事件（例如模型流式输出的文本增量）需要在一个循环中读取：

> [!quote]- 英文原文
> `result(..)` runs the agent on the caller’s thread and returns its output, with the messages and the token usage of the run. `run(..)` runs the same agent on a thread of its own, virtual on Java 21 and later, and returns an `AgentRun`, whose events, like the text deltas streamed by the model, are read in a loop:

**Java**

```java
try (AgentRun<String> run = agent.run("Weather in Paris?")) {
    Source<AgentEvent> events = run.events();
    while (events.receiveNext()) {
        if (events.next() instanceof ModelFrameEvent event && event.frame() instanceof TextDelta delta) {
            System.out.print(delta.text());
        }
    }
}
```

**Kotlin**

```kotlin
agent.run("Weather in Paris?").use { run ->
    val events = run.events()
    while (events.receiveNext()) {
        val frame = (events.next() as? ModelFrameEvent)?.frame()
        if (frame is TextDelta) {
            print(frame.text())
        }
    }
}
```

`Source` 来自 [stream-source](https://github.com/spring-projects-experimental/stream-source) 库：读取它会阻塞消费线程，因此最好使用虚拟线程；而停止读取的消费者最终会让智能体暂停。增量只是预览：它们在模型写出内容时即发布，早于拦截器或后续节点处理响应的时刻。经过护栏检查的内容才是该次运行的输出，而不是它的增量。

> [!quote]- 英文原文
> `Source` comes from the [stream-source](https://github.com/spring-projects-experimental/stream-source) library: reading it blocks the consumer thread, so prefer a virtual thread, and a consumer that stops reading eventually pauses the agent. The deltas are a preview: they are published as the model writes them, before an interceptor or a later node has processed the response. Content that a guardrail has checked is the output of the run, not its deltas.

`resumeResult(..)` 和 `resumeRun(..)` 用于恢复因等待人员而暂停的运行，参见[[Agent＜I, O＞ (Incubating)#人在回路（Human in the Loop）|人在回路]]。

> [!quote]- 英文原文
> `resumeResult(..)` and `resumeRun(..)` resume a run that paused for a person, see [[Agent＜I, O＞ (Incubating)#人在回路（Human in the Loop）|Human in the Loop]].

## 特性（Features）

`Feature` 为智能体的运行添加一项横切关注点，例如持久性、对话记忆、审计或护栏，而无需修改其图。它在智能体的 builder 上通过 `enable(..)` 启用，并通过三种机制参与运行：

| 机制 | 目的 | 执行方式 |
| --- | --- | --- |
| 钩子（Hooks） | 在运行或智能体的边界处参与：启动、完成、失败和中断。 | 同步执行，并且可以修改运行的上下文。 |
| 拦截器（Interceptors） | 包装模型调用、工具调用、节点和对话更新，以修改其参数或结果，或重试、跳过它们。 | 同步。 |
| 监听器（Listeners） | 观察运行中的带类型事件，用于日志、追踪、指标或用户界面。 | 异步，且不能干扰运行。 |

> [!quote]- 英文原文
> A `Feature` adds a cross-cutting concern to the runs of an agent, like durability, conversation memory, auditing or guardrails, without changing its graph. It is enabled with `enable(..)` on the builder of the agent, and takes part in the run with three mechanisms:
>
> | Mechanism | Purpose | Execution |
> | --- | --- | --- |
> | Hooks | Take part at the boundaries of a run or of an agent: its start, completion, failure and interruption. | Synchronous, and can change the context of the run. |
> | Interceptors | Wrap model calls, tool calls, nodes and conversation updates, to change their arguments or result, retry or skip them. | Synchronous. |
> | Listeners | Observe the typed events of the run, for logging, tracing, metrics or user interfaces. | Asynchronous, and cannot disturb the run. |

顶层智能体的特性同样适用于它的[[Subagents|子智能体]]。builder 的 `hook(..)`、`interceptor(..)` 和 `listener(..)` 方法分别安装单个 hook、拦截器或监听器：

> [!quote]- 英文原文
> The features of the top-level agent also apply to its [[Subagents|subagents]]. The `hook(..)`, `interceptor(..)` and `listener(..)` methods of a builder install a single hook, interceptor or listener:

**Java**

```java
Agent<String, List<Option>> agent = GraphAgent.builder(graph)
    .enable(new SessionFeature(sessionService))
    .enable(new CheckpointFeature(checkpointStore))
    .interceptor(piiRedaction)
    .listener(auditTrail)
    .build();
```

**Kotlin**

```kotlin
val agent = GraphAgent.builder(graph)
    .enable(SessionFeature(sessionService))
    .enable(CheckpointFeature(checkpointStore))
    .interceptor(piiRedaction)
    .listener(auditTrail)
    .build()
```

### 内置特性（Built-in Features）

内置提供了两项特性：

- `SessionFeature` 位于 `spring-ai-agent-session` 模块，它把对话保存在一个[[Session API|会话]]中，以该次运行的 session id 为键；如果进行了配置，还会对其进行[[Compaction|压缩]]。

- `CheckpointFeature` 位于 `spring-ai-agent-checkpoint` 模块，它在每个节点之后、以及 `ChatClientAgent` 的每一轮工具调用之后（任意深度）保存检查点，可存入 `InMemoryCheckpointStore` 或 `FileCheckpointStore`。崩溃后，用相同的 `RunIdentification` 再次运行智能体，就会从最后一个已完成的步骤之后恢复运行，而不会再次调用已完成步骤的模型或工具。

> [!quote]- 英文原文
> Two features are provided:
>
> - `SessionFeature`, in the `spring-ai-agent-session` module, keeps the conversation in a [[Session API|session]], keyed by the session id of the run, and [[Compaction|compacts]] it if configured.
>
> - `CheckpointFeature`, in the `spring-ai-agent-checkpoint` module, saves a checkpoint after each node, and after each tool round of a `ChatClientAgent`, at any depth, in an `InMemoryCheckpointStore` or a `FileCheckpointStore`. Running an agent again with the same `RunIdentification` after a crash resumes the run after its last completed step, without calling the model or the tools of the completed steps again.

### 人在回路（Human in the Loop）

`AgentNodes.interrupt(..)` 以一个向人员提出的问题暂停运行，例如在某个操作执行前请求批准。此时 `result(..)` 会抛出 `InteractionRequiredException`，其 payload 就是这个提问；而 `resumeResult(..)` 用答案恢复运行。智能体等待期间不会执行任何操作；配合像 `FileCheckpointStore` 这样的持久化存储，即使应用重启之后，运行也能恢复：

> [!quote]- 英文原文
> `AgentNodes.interrupt(..)` pauses a run with a question for a person, for example to approve an action before it runs. `result(..)` then throws an `InteractionRequiredException`, whose payload is the question, and `resumeResult(..)` resumes the run with the answer. Nothing runs while the agent waits, and with a durable store like the `FileCheckpointStore`, the run resumes even after a restart of the application:

**Java**

```java
record Approval(boolean approved, String comment) {}

Node<String, AssistantMessage> draft = AgentNodes.callModel("draft");
Node<String, Approval> approve = AgentNodes.interrupt("approve", String.class, Approval.class,
        text -> "Publish '%s'?".formatted(text));

Graph<String, Approval> graph = Graph.sequence()
    .inputType(String.class)
    .transform(topic -> "Write a short poem about " + topic)
    .then(draft)
    .transform(AssistantMessage::getText)
    .then(approve)
    .build();

Agent<String, Approval> agent = ModelGraphAgent.builder(graph, chatModel)
    .enable(new CheckpointFeature(new FileCheckpointStore(checkpointDirectory)))
    .build();

try {
    agent.result("spring");
}
catch (InteractionRequiredException ex) {
    Object question = ex.getPayload();    // "Publish '...'?"
    Approval approval = agent.resumeResult(ex.getRunId(), new Approval(true, "Lovely")).output();
}
```

**Kotlin**

```kotlin
data class Approval(val approved: Boolean, val comment: String)

val agent = modelGraphAgent<String, Approval>(chatModel) {
    enable(CheckpointFeature(FileCheckpointStore(checkpointDirectory)))
    val draft = callModel("draft")
    val approve = interrupt<String, Approval>("approve") { text -> "Publish '$text'?" }
    transformingEdge(start, draft) { topic -> "Write a short poem about $topic" }
    transformingEdge(draft, approve) { it.text.orEmpty() }
    approve then end
}

try {
    agent.result("spring")
}
catch (ex: InteractionRequiredException) {
    val question = ex.payload    // "Publish '...'?"
    val approval = agent.resumeResult(ex.runId, Approval(true, "Lovely")).output()
}
```

运行会从最后一个检查点恢复，因此那首诗不会被重新起草。工具也可以通过抛出 `InteractionRequiredException` 来暂停运行。对于 `ChatClient`，[[Tool Call Confirmation|工具调用确认]]会暂停循环，以便由人员审批工具调用。

> [!quote]- 英文原文
> The run resumes from its last checkpoint, so the poem is not drafted again. A tool can also pause the run, by throwing an `InteractionRequiredException`. With a `ChatClient`, [[Tool Call Confirmation|tool call confirmation]] pauses the loop so that a person can approve a tool call.

**来源**：[Agent<I, O> (Incubating)](https://docs.spring.io/spring-ai/reference/agents/foundations.html) · Spring AI 2.1.1 · 译于 2026-12-20
