---
title: 社区维护的集成
source: https://docs.spring.io/spring-ai/reference/integrations/community/index.html
source_title: Community-Maintained Integrations
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 社区维护的集成（Community-Maintained Integrations）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本页列出的集成都在 Spring AI 存储库之外维护。关于设置与配置，以它们各自的文档为准。

> [!quote]- 英文原文
> The integrations on this page are maintained outside the Spring AI repository. Their own documentation is the source of truth for setup and configuration.

| 集成 | 提供的能力 | 文档 |
| --- | --- | --- |
| Quixotic AI Jinfer | 在 JVM 内运行的聊天、嵌入、文本转语音、转录和决策模型 | [[Quixotic AI Jinfer (Community)]] |
| jitLLM | 在 JVM 内通过 TornadoVM 在 CPU 或 GPU（CUDA、OpenCL、Metal）上运行 GGUF 模型的聊天模型 | [[jitLLM (Community)]] |
| Oracle Cloud Infrastructure Generative AI | 聊天与嵌入模型 | [Spring Cloud Oracle](https://github.com/oracle/spring-cloud-oracle/tree/main/spring-ai-oracle) |
| Azure Cosmos DB | 向量存储 | [Azure Cosmos DB for Spring AI](https://azurecosmosdb.github.io/spring-ai/docs/index.html) |
| Spring AI Agent Utils | Agent 工具、Agent 技能（Agent Skills）、长期记忆、子 Agent 以及沙箱化执行 | [[Agent Utils (Community)]] |
| MCP Security | 面向 MCP 服务器与客户端的 OAuth 2.0 和 API 密钥安全 | [[MCP Security (Community)]] |
| Spring AI A2A | 将基于 `ChatClient` 构建的 Spring AI agent 作为 [Agent2Agent（A2A）协议](https://a2a-protocol.org/)的服务器对外提供 | [spring-ai-a2a](https://github.com/spring-ai-community/spring-ai-a2a) |
| ACP Spring Boot Autoconfiguration | 为 [Agent Client Protocol（ACP）](https://agentclientprotocol.com) Java SDK 提供自动配置的客户端、agent 和传输层 | [acp-autoconfig](https://github.com/spring-ai-community/acp-autoconfig) |
| Spring AI ACP Harness Client | 为使用 ACP 的编码 agent（例如 Goose、Codex 和 OpenCode）提供统一的编程模型和配置 | [spring-ai-acp-harness-client](https://spring-ai-community.github.io/spring-ai-acp-harness-client/) |
| Spring AI Decision Extensions | 评委模型（model-as-a-judge）、自我修正（self-refine）和护栏 advisor，以及基于 [[Decision Models]] API 构建的模式 | [[Decision Models#基于决策模型构建（Building on Decision Models）\|基于决策模型构建]] |
| Spring AI Session Extensions | 为[[Session API]]提供的附加组件：为每个会话提供轮次状态，以及保存在会话日志中并可在任意实例上恢复的工具调用确认 | [spring-ai-session-extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/) |
| Spring AI AgentCore | 适用于 Spring AI 的 Amazon Bedrock AgentCore：运行时端点、身份、记忆、浏览器、代码解释器等 | [spring-ai-agentcore](https://github.com/spring-ai-community/spring-ai-agentcore) |

^community-integrations

> [!quote]- 英文原文
> | Integration | Provides | Documentation |
> | --- | --- | --- |
> | Quixotic AI Jinfer | Chat, embedding, text-to-speech, transcription and decision models that run inside the JVM | [[Quixotic AI Jinfer (Community)]] |
> | jitLLM | Chat models that run GGUF models inside the JVM, on the CPU or on a GPU (CUDA, OpenCL, Metal) through TornadoVM | [[jitLLM (Community)]] |
> | Oracle Cloud Infrastructure Generative AI | Chat and embedding models | [Spring Cloud Oracle](https://github.com/oracle/spring-cloud-oracle/tree/main/spring-ai-oracle) |
> | Azure Cosmos DB | Vector store | [Azure Cosmos DB for Spring AI](https://azurecosmosdb.github.io/spring-ai/docs/index.html) |
> | Spring AI Agent Utils | Agent tools, Agent Skills, long-term memory, sub-agents and sandboxed execution | [[Agent Utils (Community)]] |
> | MCP Security | OAuth 2.0 and API key security for MCP servers and clients | [[MCP Security (Community)]] |
> | Spring AI A2A | Exposes a Spring AI agent, built on `ChatClient`, as a server of the [Agent2Agent (A2A) protocol](https://a2a-protocol.org/) | [spring-ai-a2a](https://github.com/spring-ai-community/spring-ai-a2a) |
> | ACP Spring Boot Autoconfiguration | Auto-configured clients, agents and transports for the [Agent Client Protocol (ACP)](https://agentclientprotocol.com) Java SDK | [acp-autoconfig](https://github.com/spring-ai-community/acp-autoconfig) |
> | Spring AI ACP Harness Client | One programming model and configuration for coding agents that speak ACP, such as Goose, Codex and OpenCode | [spring-ai-acp-harness-client](https://spring-ai-community.github.io/spring-ai-acp-harness-client/) |
> | Spring AI Decision Extensions | Model-as-a-judge, self-refine and guardrail advisors, and patterns built on the [[Decision Models]] API | [[Decision Models#基于决策模型构建（Building on Decision Models）\|Building on Decision Models]] |
> | Spring AI Session Extensions | Add-ons for [[Session API]]: a turn status for each session, and tool call confirmations that are kept in the session log and resumed on any instance | [spring-ai-session-extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/) |
> | Spring AI AgentCore | Amazon Bedrock AgentCore for Spring AI: runtime endpoints, identity, memory, browser, code interpreter and more | [spring-ai-agentcore](https://github.com/spring-ai-community/spring-ai-agentcore) |

本节之外关于社区维护项目的页面会在导航中标记为“(Community)”。每个项目的主页都以一条“Community-maintained”（社区维护）说明开头，其中链接到该项目自己的文档和问题跟踪器。

> [!quote]- 英文原文
> Pages about a community-maintained project outside this section are marked "(Community)" in the navigation. The main page of each project starts with a "Community-maintained" note that links to the project’s own documentation and issue tracker.

## 支持与安全（Support and Security）

社区项目以核心项目之外的集成和功能扩展了 Spring AI，其中许多都非常值得使用。它们由各自的作者维护，而不是 Spring AI 团队，并且附带不同的条款：

- **支持。**它们不在 Spring AI [支持政策](https://spring.io/support-policy)或商业支持的覆盖范围内，Spring AI BOM 也不管理它们的版本。

- **安全。**它们不属于 [Spring 安全政策](https://spring.io/security-policy)的范围：每个项目自行处理漏洞报告、修复和披露，并按照自己的时间安排进行。

- **版本。**每个项目遵循自己的发布计划和版本策略；0.x 版本可能会在两次发布之间更改其 API。

- **兼容性。**每个版本都针对特定的 Spring AI 版本：在升级任何一方之前，请查阅该项目的文档。

> [!quote]- 英文原文
> Community projects extend Spring AI with integrations and features beyond the core project, and many of them are well worth using. They are maintained by their own authors, not by the Spring AI team, and come with different terms:
>
> - **Support.** They are not covered by the Spring AI [support policy](https://spring.io/support-policy) or by commercial support, and the Spring AI BOM does not manage their versions.
>
> - **Security.** They are outside the [Spring security policy](https://spring.io/security-policy): each project handles vulnerability reports, fixes and disclosure itself, on its own schedule.
>
> - **Versions.** Each project follows its own release schedule and versioning; a 0.x version can change its API between releases.
>
> - **Compatibility.** Each release targets specific Spring AI versions: check the project’s documentation before you upgrade either one.

在生产环境使用社区项目之前，请像评估任何其他第三方依赖一样评估它：它的发布历史、问题跟踪器的活跃程度，以及它处理安全报告的方式。

> [!quote]- 英文原文
> Before you use a community project in production, evaluate it as you would any other third-party dependency: its release history, how active its issue tracker is, and how it handles security reports.

**来源**：[Community-Maintained Integrations](https://docs.spring.io/spring-ai/reference/integrations/community/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
