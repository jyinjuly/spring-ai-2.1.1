---
title: 工具调用
source: https://docs.spring.io/spring-ai/reference/tools/index.html
source_title: Tool Calling
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工具调用（Tool Calling）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

**工具调用**——AI 模型调用应用定义的函数并对其结果采取行动的能力——是智能体式 AI 系统的基本构建块。只能生成文本的模型是聊天机器人；能够发现信息、采取行动并循环直到达成目标的模型才是智能体。

> [!quote]- 英文原文
> *Tool calling* — the ability for an AI model to invoke application-defined functions and act on their results — is the essential building block of agentic AI systems.
> A model that can only generate text is a chatbot; a model that can discover information, take action, and loop until a goal is reached is an agent.

![智能体循环](<assets/Tool Calling 01.png>)

*图 1 — 智能体循环（The agent loop）*

工具用于两大类用途：

- **信息检索**——用来自数据库、Web 服务、文件系统或搜索引擎的数据增强模型的知识。例如：获取当前天气、查询客户记录、查找最新新闻。

- **采取行动**——在你的系统中执行操作。例如：发送电子邮件、预订航班、更新记录、触发工作流。

> [!quote]- 英文原文
> Tools are used for two broad purposes:
>
> - **Information retrieval** — augmenting the model’s knowledge with data from databases, web services, file systems, or search engines.
> Examples: fetching the current weather, querying customer records, looking up the latest news.
>
> - **Taking action** — executing operations in your system.
> Examples: sending an email, booking a flight, updating a record, triggering a workflow.

尽管我们把“工具调用”说成一种模型能力，但拥有工具调用逻辑的是应用程序。模型可以请求一次工具调用并提供输入参数；应用程序负责执行工具并返回结果。模型永远不会直接访问你工具背后的 API——这是一个至关重要的安全考虑。

> [!quote]- 英文原文
> Although we speak of "tool calling" as a model capability, it is the application that owns the tool calling logic.
> The model can request a tool call and provide input arguments; the application is responsible for executing the tool and returning the result.
> The model never receives direct access to the APIs behind your tools — a critical security consideration.

## 架构概览（Architecture Overview）

Spring AI 2.0 把工具调用循环变成了 `ChatClient` 的 advisor 链中一个一等公民、可组合的组件。整体流程如下：

1. 你定义工具（[[Defining Tools#定义工具（Defining Tools）|定义工具]]），并把它们传给 `ChatClient`。

2. `ChatClient` 会自动注册一个 `ToolCallingAdvisor`（[[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|工具调用循环]]），由它驱动循环。

3. 模型决定要调用哪些工具；`ToolCallingManager` 执行这些调用；循环持续进行，直到模型给出不含工具调用的响应。

4. 链中的其他 advisor——记忆、可观测性、重试、自定义逻辑——通过一个旋钮与循环组合：**advisor 顺序**（[[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|记忆与工具循环]]）。

> [!quote]- 英文原文
> Spring AI 2.0 makes the tool calling loop a first-class, composable component of the \`ChatClient’s advisor chain.
> The flow at a glance:
>
> 1. You define tools ([[Defining Tools#定义工具（Defining Tools）|Defining Tools]]) and pass them to `ChatClient`.
>
> 2. `ChatClient` auto-registers a `ToolCallingAdvisor` ([[The Tool Calling Loop#工具调用循环（The Tool Calling Loop）|The Tool Calling Loop]]) that drives the loop.
>
> 3. The model decides which tools to call; `ToolCallingManager` executes them; the loop continues until the model produces a response without tool calls.
>
> 4. Other advisors in the chain — memory, observability, retries, custom logic — compose with the loop through a single dial: **advisor ordering** ([[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|Memory and the Tool Loop]]).

> [!note] 说明
> 这种架构取代了 Spring AI 1.x 中每个 `ChatModel` 各自的工具执行循环。对于底层用例，仍然支持直接调用 `ChatModel`——参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> This architecture replaces the per-`ChatModel` tool execution loops of Spring AI 1.x.
> Calling `ChatModel` directly is still supported for low-level use cases — see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

> [!tip] 提示
> 查看 [[Chat Model Comparison|聊天模型对比]]，了解哪些模型支持工具调用。

> [!quote]- 英文原文
> Check the [[Chat Model Comparison|Chat Model Comparisons]] to see which models support tool calling.

## 快速开始（Quick Start）

通过用 `@Tool` 注解一个方法来定义工具：

> [!quote]- 英文原文
> Define a tool by annotating a method with `@Tool`:

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;

class DateTimeTools {

    @Tool(description = "Get the current date and time in the user's timezone")
    String getCurrentDateTime() {
        return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }

    @Tool(description = "Set a user alarm for the given time, provided in ISO-8601 format")
    void setAlarm(String time) {
        LocalDateTime alarmTime = LocalDateTime.parse(time, DateTimeFormatter.ISO_DATE_TIME);
        System.out.println("Alarm set for " + alarmTime);
    }
}
```

通过 `.tools()` 把工具传给 `ChatClient`，并提出一个需要用到它们的问题：

> [!quote]- 英文原文
> Pass the tools to `ChatClient` via `.tools()` and ask a question that requires them:

[setAlarm](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallingTest.setAlarm)  ^lsz28u

```java
ChatModel chatModel = ...

String response = ChatClient.create(chatModel)
        .prompt("Can you set an alarm 10 minutes from now?")
        .tools(new DateTimeTools())
        .call()
        .content();
```

模型决定调用 `getCurrentDateTime()`，然后使用计算出的时间调用 `setAlarm(…)`。Spring AI 会自动处理整个往返过程。

> [!quote]- 英文原文
> The model decides to call `getCurrentDateTime()`, then `setAlarm(…)` with the computed time.
> Spring AI handles the full round-trip automatically.

## 扩展到数百个工具（Scaling to Hundreds of Tools）

默认的 `ToolCallingAdvisor` 会在每次请求时把所有已注册的工具定义发送给模型。工具库较小时这没有问题。但达到 30 个以上工具时——或者在多服务器 MCP 环境中，一个会话可能聚合数百个工具定义——就会造成上下文膨胀、准确度下降以及不必要的 token 成本。

> [!quote]- 英文原文
> The default `ToolCallingAdvisor` sends all registered tool definitions to the model on every request.
> With a small tool library this is fine.
> At 30+ tools — or in multi-server MCP setups where a session may aggregate hundreds of tool definitions — it creates context bloat, accuracy degradation, and unnecessary token cost.

`ToolSearchToolCallingAdvisor` 是一个即插即用的替代品，它实现了**渐进式工具披露**模式：它在每个会话中为完整的工具集建立一次索引，并且只注入一个内置的 `toolSearchTool`，由模型用自然语言查询来检索相关工具。只有已发现的工具才会被包含在后续请求中。

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor` is a drop-in replacement that implements the **progressive tool disclosure** pattern: it indexes the full tool set once per session and injects only a built-in `toolSearchTool` the model uses to retrieve relevant tools by natural language query.
> Only discovered tools are included in subsequent requests.

只需设置一个属性即可启用它：

> [!quote]- 英文原文
> Enable it with a single property:

```properties
spring.ai.chat.client.tool-search-advisor.enabled=true
```

有关完整配置、索引策略、会话 ID 语义以及调优选项，请参见 [[Tool Search|工具搜索工具]]。

> [!quote]- 英文原文
> See [[Tool Search|Tool Search Tool]] for the full configuration, indexing strategies, session-ID semantics, and tuning options.

## ChatModel 工具调用（ChatModel Tool Calling）

对于想要直接驱动 `ChatModel` 的用户——不使用 `ChatClient`，也不使用 `ToolCallingAdvisor`——Spring AI 支持底层工具调用路径。当你需要完全掌控请求/响应周期，并且不需要 advisor 链的组合特性时，这是正确的选择。

> [!quote]- 英文原文
> For users who want to drive `ChatModel` directly — without `ChatClient` and without `ToolCallingAdvisor` — Spring AI supports a low-level tool calling path.
> This is the right choice when you need full control over the request/response cycle and don’t need the advisor chain’s composition features.

有关 API、默认工具与运行时工具之间的优先级规则以及完整示例，请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> See [[Tool Calling with ChatModel|ChatModel Tool Calling]] for the API, precedence rules between default and runtime tools, and worked examples.

> [!note] 说明
> Spring AI 1.x 中每个 `ChatModel` 内部的工具执行循环已被移除。携带工具定义调用 `ChatModel` 时，只是把工具定义发送给模型并返回模型的响应——响应中的工具调用**不会**被自动执行。你需要自行驱动循环，或者使用 `ChatClient`（它会为你自动注册 `ToolCallingAdvisor`）。

> [!quote]- 英文原文
> The per-`ChatModel` internal tool execution loop of Spring AI 1.x has been removed.
> Calling `ChatModel` with tools sends the tool definitions to the model and returns the model’s response — tool calls in that response are **not** executed automatically.
> You drive the loop yourself, or use `ChatClient` (which auto-registers `ToolCallingAdvisor` for you).

## 现成可用的工具（Ready-Made Tools）

> [!tip] 提示
> **社区：Spring AI Agent Utils**
> [[Agent Utils (Community)|Spring AI Agent Utils]] 为智能体提供现成的工具：文件系统、grep、glob、shell、Web 获取和 Web 搜索工具、任务列表以及 Agent Skills。

> [!quote]- 英文原文
> **Community: Spring AI Agent Utils**
> [[Agent Utils (Community)|Spring AI Agent Utils]] provides ready-made tools for agents: file system, grep, glob, shell, web fetch and web search tools, task lists and Agent Skills.

## 本节内容（In This Section）

- [[Defining Tools|定义工具]]

- [[The Tool Calling Loop|工具调用循环]]

- [[ToolCallingAdvisor]]

- [[Tool Call Confirmation|工具调用确认]]

- [[Tool Search|工具搜索]]

- [[Tool Argument Augmentation|工具参数增强]]

- [[Using MCP Tools|使用 MCP 工具]]

- [[Tool Calling with ChatModel|使用 ChatModel 进行工具调用]]

- [[Tool Specification Reference|工具规范参考]]

> [!quote]- 英文原文
> - [[Defining Tools]]
>
> - [[The Tool Calling Loop]]
>
> - [[ToolCallingAdvisor]]
>
> - [[Tool Call Confirmation]]
>
> - [[Tool Search]]
>
> - [[Tool Argument Augmentation]]
>
> - [[Using MCP Tools]]
>
> - [[Tool Calling with ChatModel]]
>
> - [[Tool Specification Reference]]

**来源**：[Tool Calling](https://docs.spring.io/spring-ai/reference/tools/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
