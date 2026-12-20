---
title: 使用 ChatClient 的智能体
source: https://docs.spring.io/spring-ai/reference/agents/chat-client.html
source_title: Agent with ChatClient
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 使用 ChatClient 的智能体（Agent with ChatClient）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[[ChatClient|`ChatClient`]] 是 Spring AI 稳定的流畅 API，本身就是一个智能体：它的[[The Tool Calling Loop|工具调用循环]]让模型可以调用工具直到任务完成，而它的 advisor 构成智能体的[[Agents#智能体的承载层（The Agent Harness）|承载层]]。

> [!quote]- 英文原文
> The [[ChatClient|`ChatClient`]] is the stable fluent API of Spring AI, and an agent in its own right: its [[The Tool Calling Loop|tool calling loop]] lets the model call tools until the task is done, and its advisors form the [[Agents#智能体的承载层（The Agent Harness）|harness]] of the agent.

对于基于 `ChatClient` 构建的智能体，承载层的骨干是客户端的 [[Advisors|advisor 链]]。每次调用都会经过这条链，并且只有链中的最后一个 advisor 会调用模型：其他所有 advisor 都是承载层的一部分。这条链还把承载层与它外部的组件连接起来，例如工具、MCP 服务器、会话存储和向量存储。

> [!quote]- 英文原文
> For an agent built on a `ChatClient`, the backbone of the harness is the client’s [[Advisors|advisor chain]]. Every call runs through the chain, and only its last advisor calls the model: every other advisor is part of the harness. The chain also connects the harness to what lies outside it, such as tools, MCP servers, the session store and vector stores.

![智能体 = 模型 + 承载层](<assets/Agent with ChatClient 01.svg>)

*图 1 — 智能体 = 模型 + 承载层（Agent = Model + Harness）*

因此，基于 `ChatClient` 构建智能体就意味着选择它的 advisor 和工具。下表将承载层的各项职责对应到 Spring AI：

| 承载层职责 | Spring AI 中的实现 |
| --- | --- |
| 循环 | 由 `ToolCallingAdvisor` 运行的[[The Tool Calling Loop]]，执行模型请求的工具并把结果送回，直到模型不再请求工具而直接作答。 |
| 工具 | 定义为 Java 方法的[[Defining Tools]]，以及由 MCP 服务器提供的 [[Using MCP Tools]]。当智能体拥有很多工具时，[[Tool Search]]可让提示词保持精简。 |
| 上下文与记忆 | [[Session API]]跨请求保存对话（包括工具调用），在它增长时进行[[Compaction]]，并让模型可以[[Recall]]它。 |
| 钩子 | [[Writing an Advisor]]，它们围绕每次调用运行，或根据其顺序围绕循环的每一轮运行。 |
| 权限 | [[Tool Call Confirmation]]会暂停循环，以便由人员审批工具调用。配合社区 [[Community-Maintained#^community-integrations\|Session Extensions]] 的轮次 advisor，暂停状态会保留在会话中，并可在任意实例上恢复；使用持久化的会话存储库重启之后也能恢复。 |
| 护栏与校验 | [[Guardrails]]可用 `SafeGuardAdvisor` 检查输入，或用决策模型或审核模型检查输入和回答。[[Schema Validation and Self-Correction]]在回答不符合其 schema 时再次调用模型。[[Recursive Advisors]]是 schema 校验背后的机制，也可用于你自己需要自我纠正的循环。 |
| 步骤之间的交接 | [[Structured Output]]让一个步骤把带类型的数据交给下一个步骤。 |
| 记录 | [[Observability]]：每个 advisor 和每次工具调用都是该次调用追踪中的一个 span。 |
| Agent Skills、文件系统、shell、沙箱、向用户提问、长期记忆 | **社区：** [[Agent Utils (Community)]]。 |

> [!quote]- 英文原文
> Building an agent on a `ChatClient` therefore means choosing its advisors and its tools. The following table maps the responsibilities of a harness to Spring AI:
>
> | Harness responsibility | In Spring AI |
> | --- | --- |
> | The loop | The [[The Tool Calling Loop]], run by `ToolCallingAdvisor`, executes the tools the model asks for and sends the results back, until the model answers without asking for a tool. |
> | Tools | [[Defining Tools]] defined as Java methods, and [[Using MCP Tools]] provided by MCP servers. [[Tool Search]] keeps the prompt small when an agent has many tools. |
> | Context and memory | [[Session API]] keeps the conversation, including tool calls, across requests, [[Compaction]] it when it grows, and lets the model [[Recall]] it. |
> | Hooks | [[Writing an Advisor]], which run around every call, or around every round of the loop, depending on their order. |
> | Permissions | [[Tool Call Confirmation]] pauses the loop so that a person can approve a tool call. With the turn advisors of the community [[Community-Maintained#^community-integrations\|Session Extensions]], the pause is kept in the session and resumed on any instance, also after a restart with a durable session repository. |
> | Guardrails and verification | [[Guardrails]] check the input with `SafeGuardAdvisor`, or the input and the answer with a decision or moderation model. [[Schema Validation and Self-Correction]] calls the model again when an answer does not match its schema. [[Recursive Advisors]], the mechanism behind schema validation, are available for your own self-correcting loops. |
> | Hand-off between steps | [[Structured Output]] lets one step hand typed data to the next. |
> | Recording | [[Observability]]: each advisor and each tool call is a span in the trace of the call. |
> | Agent Skills, file system, shell, sandbox, questions to the user, long-term memory | **Community:** [[Agent Utils (Community)]]. |

`ChatClient` 还可以与其他智能体组合：

- 它可以把任何 `Agent<I, O>` 作为工具来调用，参见[[Subagents#作为工具的智能体（Agent as a Tool）|作为工具的智能体]]。

- `ChatClientAgent` 将其暴露为 `Agent<String, O>`，从而可以作为图的步骤运行，参见 [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]]；也可以作为 A2A 智能体运行，参见 [[Protocols#智能体间协议 A2A（A2A）|A2A]]。

> [!quote]- 英文原文
> A `ChatClient` also composes with other agents:
>
> - It calls any `Agent<I, O>` as a tool, see [[Subagents#作为工具的智能体（Agent as a Tool）|Agent as a Tool]].
>
> - `ChatClientAgent` exposes it as an `Agent<String, O>`, so that it runs as a step of a graph, see [[Subagents#GraphAgent 图智能体（GraphAgent）|GraphAgent]], or as an A2A agent, see [[Protocols#智能体间协议 A2A（A2A）|A2A]].

**来源**：[Agent with ChatClient](https://docs.spring.io/spring-ai/reference/agents/chat-client.html) · Spring AI 2.1.1 · 译于 2026-12-20
