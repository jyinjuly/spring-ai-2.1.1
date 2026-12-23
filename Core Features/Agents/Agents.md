---
title: 智能体
source: https://docs.spring.io/spring-ai/reference/agents/index.html
source_title: Agents
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 智能体（Agents）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

![智能体循环示意图](<assets/Agents 01.svg>)

*图 1 — 智能体循环示意图（The agentic loop）*

智能体是一种应用：在其中，由模型决定下一步做什么——它调用工具、读取结果，并持续执行直到任务完成。按照 [Simon Willison 的定义](https://simonwillison.net/2025/Sep/18/agents/)，LLM 智能体在一个循环中运行工具，以实现某个目标。

> [!quote]- 英文原文
> An agent is an application in which the model decides what to do next: it calls tools, reads the results, and continues until the task is done. In [Simon Willison’s definition](https://simonwillison.net/2025/Sep/18/agents/), an LLM agent runs tools in a loop to achieve a goal.

循环中的每一步都会组装上下文、让模型选择一项动作、观察结果，再为下一步组装上下文。在 Spring AI 中，大脑是[[Chat Models|聊天模型]]，身体是它的[[Tool Calling|工具]]和 [[Using MCP Tools|MCP 工具]]，而[[Session API|会话记忆]]负责在多次请求之间保留上下文。

> [!quote]- 英文原文
> Each step of the loop assembles the context, lets the model choose an action, observes the result, and assembles the context for the next step. In Spring AI, the brain is a [[Chat Models|chat model]], the body is its [[Tool Calling|tools]] and [[Using MCP Tools|MCP tools]], and [[Session API|session memory]] keeps the context across requests.

Spring AI 提供两种构建智能体的方式，它们共享相同的模型、工具、MCP 客户端和会话记忆，并且可以协同工作：

- Spring AI 稳定的流畅 API [[ChatClient|`ChatClient`]]：它的工具调用循环和 advisor 构成智能体，参见[[Agent with ChatClient|使用 ChatClient 的智能体]]。

- `Agent<I, O>`，一种面向任意类型智能体的类型安全抽象，正在孵化并计划纳入 Spring AI 3.0：`ModelGraphAgent` 以图的方式构建智能体，`GraphAgent` 则用于组合智能体，参见 [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]]。

> [!quote]- 英文原文
> Spring AI provides two ways to build an agent, which share the same models, tools, MCP clients and session memory, and work together:
>
> - The [[ChatClient|`ChatClient`]], the stable fluent API of Spring AI: its tool calling loop and its advisors form the agent, see [[Agent with ChatClient]].
>
> - `Agent<I, O>`, a type-safe abstraction for any kind of agent, incubating and planned for Spring AI 3.0: a `ModelGraphAgent` builds an agent as a graph, and a `GraphAgent` composes agents, see [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]].

## 智能体的承载层（The Agent Harness）

单独一个模型只能预测文本。把它变成智能体的，是环绕它的*承载层*（harness）：用 LangChain [《智能体承载层的剖析》](https://www.langchain.com/blog/the-anatomy-of-an-agent-harness)的话说，就是除模型本身之外的每一段代码、每一项配置和每一条执行逻辑。简言之，Agent = Model + Harness。承载层运行循环、把工具交给模型、管理其上下文与记忆、检查进出的内容，并记录发生了什么。

> [!quote]- 英文原文
> A model on its own only predicts text. What turns it into an agent is the *harness* around it: in the words of LangChain’s [The Anatomy of an Agent Harness](https://www.langchain.com/blog/the-anatomy-of-an-agent-harness), every piece of code, configuration and execution logic that isn’t the model itself. In short, Agent = Model + Harness. The harness runs the loop, gives the model its tools, manages its context and memory, checks what goes in and out, and records what happened.

Spring AI 允许你用 `ChatClient` 或 `ModelGraphAgent` 来构建智能体的承载层：

|  | `ChatClient` | `ModelGraphAgent` |
| --- | --- | --- |
| 状态 | 稳定。 | 孵化中，计划纳入 Spring AI 3.0。 |
| 承载层 | 客户端的 [[Advisors]]，围绕着由模型驱动的[[The Tool Calling Loop]]。 | 一张图，每次模型调用和每次工具执行都是一个步骤，此外还有确定性步骤和等待人员处理的暂停。 |
| 输入与输出 | 以提示词作为输入，输出文本或带类型的[[Structured Output]]。 | 带类型的输入与输出，例如 Java record 或 Kotlin data class，图内各步骤之间也是如此。 |
| 扩展方式 | advisor。 | 图的节点，以及[[Agent＜I, O＞ (Incubating)#特性（Features）\|特性]]。 |
| 持久性 | [[Session API]]保存对话（包括工具调用）。因[[Tool Call Confirmation]]而暂停的状态保存在会话中，并可在任意实例上恢复；配合社区 [[Community-Maintained#^community-integrations\|Session Extensions]] 的轮次 advisor，即使使用持久化的会话存储库重启之后也能恢复。崩溃的调用不会恢复。 | 借助 [[Agent＜I, O＞ (Incubating)#内置特性（Built-in Features）\|内置特性]]，因等待人员处理而暂停或已经崩溃的运行，在以相同 run id 再次运行时，会从最后一个已完成的步骤之后恢复；配合持久化的检查点存储，重启后也能恢复。 |
| 适用场景 | 循环由模型驱动的智能体，从助手到编码智能体，可借助 [[Guardrails]] 之类的 advisor 以及[[Tool Call Confirmation]]进行扩展。 | 步骤由你掌控的智能体：必须执行的第一步、对最终答案的检查、由人员批准某项操作，或为每个阶段使用不同的提示词。 |
| 了解更多 | [[Agent with ChatClient]] | [[Agent as a Graph]] |

> [!quote]- 英文原文
> Spring AI lets you build the harness of an agent with either a `ChatClient` or a `ModelGraphAgent`:
>
> |  | `ChatClient` | `ModelGraphAgent` |
> | --- | --- | --- |
> | Status | Stable. | Incubating, planned for Spring AI 3.0. |
> | The harness | The [[Advisors]] of the client, around a [[The Tool Calling Loop]] driven by the model. | A graph in which each model call and each tool execution is a step, next to deterministic steps and pauses for a person. |
> | Input and output | A prompt as input, and text or typed [[Structured Output]]. | Typed input and output, like Java records or Kotlin data classes, also between the steps of the graph. |
> | Extended with | Advisors. | Nodes of the graph, and [[Agent＜I, O＞ (Incubating)#特性（Features）\|Features]]. |
> | Durability | [[Session API]] keeps the conversation, including tool calls. A pause for a [[Tool Call Confirmation]] is kept in the session and resumed on any instance, also after a restart with a durable session repository, with the turn advisors of the community [[Community-Maintained#^community-integrations\|Session Extensions]]. A crashed call is not resumed. | With the [[Agent＜I, O＞ (Incubating)#内置特性（Built-in Features）\|Built-in Features]], a run that paused for a person, or that crashed, resumes after its last completed step when it is run again with the same run id, also after a restart with a durable checkpoint store. |
> | Choose it for | An agent whose loop is driven by the model, from an assistant to a coding agent, extended with advisors like [[Guardrails]], and with [[Tool Call Confirmation]]. | An agent whose steps you control: a required first step, a check of the final answer, a person approving an action, or a different prompt for each stage. |
> | Learn more | [[Agent with ChatClient]] | [[Agent as a Graph]] |

`Agent<I, O>` 并不会取代 `ChatClient`：后者仍然是构建智能体的稳定方式，而 `ChatClientAgent` 把 `ChatClient` 暴露为 `Agent<I, O>`，从而可以与其他智能体组合。社区的 [[Agent Utils (Community)|Spring AI Agent Utils]] 库为 `ChatClient` 提供了现成的工具（例如文件、shell 和 Agent Skills 工具）以及 advisor。

> [!quote]- 英文原文
> The `ChatClient` is not replaced by `Agent<I, O>`: it remains the stable way to build an agent, and `ChatClientAgent` exposes it as an `Agent<I, O>`, so that it composes with other agents. The community [[Agent Utils (Community)|Spring AI Agent Utils]] library adds ready-made tools, like file, shell and Agent Skills tools, and advisors for a `ChatClient`.

## 组合智能体（Composing Agents）

智能体可以把任务的一部分交给子智能体，子智能体使用自己的模型、工具和指令来工作，并返回其输出：

- `GraphAgent` 把子智能体作为图的步骤来运行，就像把 `ChatClient` 包装在 `ChatClientAgent` 中，再交给 `ModelGraphAgent`。它适用于步骤可预先确定的场景，因为步骤顺序是确定性的，而且每一步都有类型，参见 [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]]。

- 任何 `Agent<I, O>` 也可以作为工具被调用——无论是 `ChatClient` 还是 `ModelGraphAgent`，都由模型决定何时委派，参见[[Subagents#作为工具的智能体（Agent as a Tool）|作为工具的智能体]]。

> [!quote]- 英文原文
> An agent can hand a part of its task to a subagent, which works with its own model, tools and instructions, and returns its output:
>
> - A `GraphAgent` runs subagents as the steps of a graph, like a `ChatClient` wrapped in a `ChatClientAgent` followed by a `ModelGraphAgent`. It fits when the steps are known in advance, since the order of the steps is deterministic and each step is typed, see [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]].
>
> - Any `Agent<I, O>` can also be called as a tool, by a `ChatClient` as well as by a `ModelGraphAgent`, when the model decides when to delegate, see [[Subagents#作为工具的智能体（Agent as a Tool）|Agent as a Tool]].

智能体还能通过开放协议与用其他框架或语言构建的智能体协作：MCP 用于它们的工具，A2A 用于其他智能体，ACP 用于驱动它们的编辑器和命令行客户端，参见[[Protocols|协议]]。

> [!quote]- 英文原文
> Agents also work with agents built with other frameworks or languages, through open protocols: MCP for their tools, A2A for other agents, and ACP for the editors and command-line clients that drive them, see [[Protocols]].

## 工作流模式示例（Workflow Pattern Examples）

Anthropic 的[《构建高效的智能体》](https://www.anthropic.com/research/building-effective-agents)描述了五种工作流模式：链式、路由、并行化、编排者-工作者以及评估者-优化者。[[Workflow Pattern Examples|工作流模式示例]]展示了如何用 `ChatClient` 应用其中的每一种。这些示例只是学习这些模式的起点，其代码位于 [spring-ai-examples](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns) 仓库中，并不是可以添加到应用中的库。

> [!quote]- 英文原文
> Anthropic’s [Building Effective Agents](https://www.anthropic.com/research/building-effective-agents) describes five workflow patterns: chain, routing, parallelization, orchestrator-workers and evaluator-optimizer. [[Workflow Pattern Examples]] shows how to apply each of them with a `ChatClient`. The examples are a starting point for learning the patterns, with their code in the [spring-ai-examples](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns) repository, not a library to add to an application.

## 本节内容（In This Section）

- [[Agent with ChatClient|使用 ChatClient 的智能体]]

- [[Agent＜I, O＞ (Incubating)|Agent<I, O>（孵化中）]]

- [[Agent as a Graph|以图方式构建的智能体]]

- [[Subagents|子智能体]]

- [[Protocols|协议]]

- [[Agent Utils (Community)|Agent Utils（社区）]]

- [[Workflow Pattern Examples|工作流模式示例]]

> [!quote]- 英文原文
> - [[Agent with ChatClient]]
>
> - [[Agent＜I, O＞ (Incubating)|Agent<I, O> (Incubating)]]
>
> - [[Agent as a Graph]]
>
> - [[Subagents]]
>
> - [[Protocols]]
>
> - [[Agent Utils (Community)]]
>
> - [[Workflow Pattern Examples]]

## 工作坊（Workshops）

AWS 维护着两个逐步使用 Spring AI 构建智能体的工作坊，其中一个基于 Amazon Bedrock AgentCore。它们与其他工作坊一起列在[[Samples and Workshops#工作坊（Workshops）|示例与工作坊]]中。

> [!quote]- 英文原文
> AWS maintains two workshops that build agents with Spring AI step by step, one of them with Amazon Bedrock AgentCore. They are listed, with other workshops, in [[Samples and Workshops#工作坊（Workshops）|Samples and Workshops]].

**来源**：[Agents](https://docs.spring.io/spring-ai/reference/agents/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
