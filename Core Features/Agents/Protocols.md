---
title: 协议
source: https://docs.spring.io/spring-ai/reference/agents/protocols.html
source_title: Protocols
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 协议（Protocols）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

智能体很少单独工作。有三种开放协议将它连接到系统的其余部分：连接它的工具、连接其他智能体，以及连接人员使用的编辑器或命令行。

> [!quote]- 英文原文
> An agent rarely works alone. Three open protocols connect it to the rest of the system: to its tools, to other agents, and to the editor or command line that a person works in.

![一个 agent 客户端通过 ACP 与多个智能体通信；智能体之间通过 A2A 通信，并通过 MCP 与各自的 MCP 服务器通信](<assets/Protocols 01.svg>)

*图 1 — 一个 agent 客户端通过 ACP 与多个智能体通信；智能体之间通过 A2A 通信，并通过 MCP 与各自的 MCP 服务器通信（An agent client talks ACP to several agents; the agents talk A2A to each other and MCP to their MCP servers）*

| 协议 | 连接对象 | 在 Spring AI 中 |
| --- | --- | --- |
| [[Model Context Protocol]] | 智能体与其工具、资源和提示词。 | Spring AI 的一部分：同时支持两代协议的 MCP 客户端和服务器。 |
| [Agent2Agent (A2A)](https://a2a-protocol.org/) | 智能体与其他智能体，无论它们用什么框架或语言构建。 | 孵化中：一个 [[Agent＜I, O＞ (Incubating)]] 将远程 A2A 智能体作为智能体调用，并且任何智能体（包括 `ChatClient`）都可以暴露为 A2A 智能体，见 [[Protocols#智能体间协议 A2A（A2A）\|智能体间协议 A2A]]。 |
| [Agent Client Protocol (ACP)](https://agentclientprotocol.com) | 编辑器或命令行客户端与其驱动的智能体。 | 社区项目：[[Community-Maintained#^community-integrations\|ACP Spring Boot 自动配置]] 让 Spring AI 智能体成为 ACP 服务器，而 [[Community-Maintained#^community-integrations\|Spring AI ACP Harness Client]] 让 Spring 应用能够驱动说 ACP 的编码智能体。 |

> [!quote]- 英文原文
> | Protocol | Connects | In Spring AI |
> | --- | --- | --- |
> | [[Model Context Protocol]] | An agent and its tools, resources and prompts. | Part of Spring AI: MCP clients and servers, for both generations of the protocol. |
> | [Agent2Agent (A2A)](https://a2a-protocol.org/) | An agent and other agents, whatever framework or language they are built with. | Incubating: an [[Agent＜I, O＞ (Incubating)]] calls remote A2A agents as agents, and any agent, including a `ChatClient`, is exposed as an A2A agent, see [[Protocols#智能体间协议 A2A（A2A）\|A2A]]. |
> | [Agent Client Protocol (ACP)](https://agentclientprotocol.com) | An editor or command-line client and the agents it drives. | Community projects: [[Community-Maintained#^community-integrations\|ACP Spring Boot Autoconfiguration]] makes a Spring AI agent an ACP server, and the [[Community-Maintained#^community-integrations\|Spring AI ACP Harness Client]] lets a Spring application drive coding agents that speak ACP. |

图中的智能体可以是 Spring AI 应用，也可以是用其他技术栈构建的智能体：协议让它们能够协同工作。

> [!quote]- 英文原文
> The agents in the diagram can be Spring AI applications or agents built with other stacks: the protocols are what lets them work together.

## 智能体间协议 A2A（A2A）

> [!important] 重要
> **孵化中**
>
> `Agent<I, O>` 及基于它构建的智能体孵化于 [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) 仓库，并计划成为 Spring AI 3.0 的一部分。在此之前，它们按自己的时间表发布，使用 `org.springframework.experimental.ai` group id，见[[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|依赖项]]。它们的 API 仍可能发生变化，欢迎通过 [issues](https://github.com/spring-projects-experimental/spring-ai-agent/issues) 对其设计提出反馈。

> [!quote]- 英文原文
> **Incubating**
>
> `Agent<I, O>` and the agents built on it incubate in the [spring-projects-experimental/spring-ai-agent](https://github.com/spring-projects-experimental/spring-ai-agent) repository, and are planned to become part of Spring AI 3.0. Until then, they are released on their own schedule, with the `org.springframework.experimental.ai` group id, see [[Agent＜I, O＞ (Incubating)#依赖（Dependencies）|Dependencies]]. Their API can still change, and feedback on their design is welcome as [issues](https://github.com/spring-projects-experimental/spring-ai-agent/issues).

Spring AI 在 A2A Java SDK 之上，将 [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]] 双向映射为 A2A 智能体。

> [!quote]- 英文原文
> Spring AI maps an [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]] to an A2A agent in both directions, on top of the A2A Java SDK.

### 调用远程智能体（Calling a Remote Agent）

`spring-ai-agent-a2a-client` 模块中的 `A2ARemoteAgent` 将 `AgentCard` 所描述的远程智能体暴露为 `Agent<I, O>`，其名称和描述来自该卡片。它像本地智能体一样，可以作为[[Subagents|子智能体]]、图节点或工具运行：

> [!quote]- 英文原文
> `A2ARemoteAgent`, in the `spring-ai-agent-a2a-client` module, exposes the remote agent of an `AgentCard` as an `Agent<I, O>`, named and described by its card. It runs as a [[Subagents|subagent]], a graph node or a tool, next to local agents:

```java
Agent<Trip, String> planner = A2ARemoteAgent.builder(agentCard)
    .inputType(Trip.class)       // sent as a data part
    .outputType(String.class)    // the text of the artifact of the task
    .build();

Graph<Trip, String> graph = Graph.sequence(AgentNodes.subAgent("plan", planner))
    .then(AgentNodes.subAgent("review", reviewer))
    .build();
```

A2A 任务就是一次运行：要求输入的任务会中断该运行，而恢复运行会把答案发送到同一个任务，这需要在顶层智能体上启用 `CheckpointFeature`，见[[Agent＜I, O＞ (Incubating)#人在回路（Human in the Loop）|人在回路]]。

> [!quote]- 英文原文
> An A2A task is a run: a task asking for input interrupts the run, and resuming the run sends the answer to the same task, which requires the `CheckpointFeature` on the top-level agent, see [[Agent＜I, O＞ (Incubating)#人在回路（Human in the Loop）|Human in the Loop]].

### 暴露智能体（Exposing an Agent）

`spring-ai-agent-a2a-server` 模块中的 `ConvertingAgent` 和 `AgentExecutorAdapter` 可将任意智能体（包括包装在 `ChatClientAgent` 中的 [[Agent with ChatClient|`ChatClient`]]）暴露为 A2A 智能体：

> [!quote]- 英文原文
> `ConvertingAgent` and `AgentExecutorAdapter`, in the `spring-ai-agent-a2a-server` module, expose any agent, including a [[Agent with ChatClient|`ChatClient`]] wrapped in a `ChatClientAgent`, as an A2A agent:

```java
Agent<List<Part<?>>, List<Artifact>> a2aTripPlanner = ConvertingAgent.builder(tripPlanner)  // any Agent<I, O>
    .enable(new CheckpointFeature())                 // tasks asking for input are resumed
    .enable(new SessionFeature(sessionService))      // the conversation is kept per A2A context id
    .build();

AgentExecutor executor = new AgentExecutorAdapter(a2aTripPlanner);  // given to the A2A SDK request handler
```

**来源**：[Protocols](https://docs.spring.io/spring-ai/reference/agents/protocols.html) · Spring AI 2.1.1 · 译于 2026-12-20
