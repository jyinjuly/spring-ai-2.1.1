---
title: 弹性与安全
source: https://docs.spring.io/spring-ai/reference/resilience/index.html
source_title: Resilience and Safety
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 弹性与安全（Resilience and Safety）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

模型提供方可能发生故障、限流或超时，用户与模型也都会产生你未必想继续传递的内容。本节介绍帮助应用程序应对这些情况的特性。

> [!quote]- 英文原文
> Model providers fail, throttle and time out, and both users and models produce content you may not want to pass on. This section covers the features that help an application cope.

- [[Retry|重试]]介绍失败的模型调用如何重试，以及如何调整重试行为。

- [[Guardrails|护栏]]介绍如何在不需要的输入到达模型之前将其拦截，以及如何用审核模型检查内容。

> [!quote]- 英文原文
> - [[Retry]] describes how failed model calls are retried and how to tune it.
>
> - [[Guardrails]] describes how to block unwanted input before it reaches the model, and how to check content with a moderation model.

相关主题：

- [[Schema Validation and Self-Correction|Schema 校验与自我纠正]]在模型返回的输出与预期 schema 不匹配时进行重试。

- [[Tool Call Confirmation|工具调用确认]]在工具调用运行前请人批准。

- [[Observability|可观测性]]展示应用程序和模型正在做什么。

- [[Agent Utils (Community)|Spring AI Agent Utils]]（社区）在 Docker 容器中运行智能体的 shell 命令，并可在收到信号时停止正在运行的智能体。

> [!quote]- 英文原文
> Related topics:
>
> - [[Schema Validation and Self-Correction]] retries when the model returns output that does not match the expected schema.
>
> - [[Tool Call Confirmation]] asks a person to approve a tool call before it runs.
>
> - [[Observability]] shows what the application and the model are doing.
>
> - [[Agent Utils (Community)|Spring AI Agent Utils]] (Community) runs the shell commands of an agent in a Docker container, and stops a running agent on a signal.

**来源**：[Resilience and Safety](https://docs.spring.io/spring-ai/reference/resilience/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
