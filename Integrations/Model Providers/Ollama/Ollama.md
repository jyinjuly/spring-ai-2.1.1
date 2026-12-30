---
title: Ollama
source: https://docs.spring.io/spring-ai/reference/integrations/models/ollama/index.html
source_title: Ollama
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Ollama（Ollama）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`spring-ai-ollama` 模块集成了 [Ollama](https://ollama.com)，后者在你自己的机器上运行模型，并通过本地 HTTP API 提供模型服务。添加 `spring-ai-starter-model-ollama` starter 即可自动配置它。无需 API 密钥。

> [!quote]- 英文原文
> The `spring-ai-ollama` module integrates [Ollama](https://ollama.com), which runs models on your own machine and serves them over a local HTTP API. Add the `spring-ai-starter-model-ollama` starter to auto-configure it. No API key is needed.

- [[Ollama Chat|对话]]

- [[Ollama Embeddings|嵌入]]

- [[Ollama Decision|决策]]

> [!quote]- 英文原文
> - [[Ollama Chat]]
>
> - [[Ollama Embeddings]]
>
> - [[Ollama Decision]]

要在测试或开发时启动 Ollama 容器，请参阅 [[Testcontainers]] 和 [[Docker Compose Dev Services]]。

> [!quote]- 英文原文
> To start an Ollama container for tests or at development time, see [[Testcontainers]] and [[Docker Compose Dev Services]].

**来源**：[Ollama](https://docs.spring.io/spring-ai/reference/integrations/models/ollama/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
