---
title: Anthropic
source: https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/index.html
source_title: Anthropic
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Anthropic（Anthropic）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`spring-ai-anthropic` 模块集成了 Anthropic Claude 模型。添加 `spring-ai-starter-model-anthropic` starter 即可自动配置它。

> [!quote]- 英文原文
> The `spring-ai-anthropic` module integrates the Anthropic Claude models. Add the `spring-ai-starter-model-anthropic` starter to auto-configure it.

- [[Anthropic Chat|聊天]] 涵盖设置、身份验证、聊天选项、工具调用、流式传输、扩展思考、多模态输入和结构化输出。

- [[Prompt Caching|提示词缓存]] 涵盖缓存策略和缓存 token 使用量。

- [[Citations|引用]] 涵盖引用文档以及从响应中读取引用。

- [[Skills and Web Search|技能与网络搜索]] 涵盖 Anthropic 技能和网络搜索工具。

> [!quote]- 英文原文
> - [[Anthropic Chat]] covers setup, authentication, chat options, tool calling, streaming, extended thinking, multimodal input and structured output.
>
> - [[Prompt Caching]] covers caching strategies and cache token usage.
>
> - [[Citations]] covers citation documents and reading citations from a response.
>
> - [[Skills and Web Search]] covers Anthropic skills and the web search tool.

如果你正在从该模块的早期实现迁移，请参阅[[Anthropic Module to the Official SDK|将 Anthropic 模块迁移到官方 Java SDK]]。

> [!quote]- 英文原文
> If you are moving from the earlier implementation of this module, see [[Anthropic Module to the Official SDK|Migrating the Anthropic Module to the Official Java SDK]].

## 兼容 Anthropic 的端点（Anthropic-Compatible Endpoints）

### MiniMax（MiniMax）

自 Spring AI 2.0 起，且按照 [MiniMax 文档中的建议](https://platform.minimax.io/docs/api-reference/text-anthropic-api)，应通过 Anthropic 支持来访问 MiniMax 模型。设置 `spring.ai.anthropic.base-url=https://api.minimax.io/anthropic` 并选择一个 MiniMax 模型，例如 `spring.ai.anthropic.chat.model=MiniMax-M3`。

> [!quote]- 英文原文
> As of Spring AI 2.0 and [as recommended in the MiniMax documentation](https://platform.minimax.io/docs/api-reference/text-anthropic-api), MiniMax models should be accessed via the Anthropic support. Set `spring.ai.anthropic.base-url=https://api.minimax.io/anthropic` and select one of the MiniMax models, for example `spring.ai.anthropic.chat.model=MiniMax-M3`.

**来源**：[Anthropic](https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
