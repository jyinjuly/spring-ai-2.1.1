---
title: OpenAI
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/index.html
source_title: OpenAI
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI（OpenAI）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`spring-ai-openai` 模块集成了 OpenAI 平台。添加 `spring-ai-starter-model-openai` starter 即可自动配置它。

> [!quote]- 英文原文
> The `spring-ai-openai` module integrates the OpenAI platform. Add the `spring-ai-starter-model-openai` starter to auto-configure it.

所有 OpenAI 模型类型共享相同的连接属性：`spring.ai.openai.api-key` 和 `spring.ai.openai.base-url`。[[OpenAI Chat|OpenAI Chat]] 介绍了如何获取 API 密钥以及如何管理它。

> [!quote]- 英文原文
> All OpenAI model types share the same connection properties, `spring.ai.openai.api-key` and `spring.ai.openai.base-url`. [[OpenAI Chat|OpenAI Chat]] describes how to obtain an API key and how to manage it.

| 模型类型 | 页面 |
| --- | --- |
| 聊天 | [[OpenAI Chat]]，或 [[Responses API]] |
| 嵌入 | [[OpenAI Embeddings]] |
| 图像 | [[OpenAI Image Generation]] |
| 文本转语音 | [[OpenAI Text to Speech]] |
| 转录 | [[OpenAI Transcription]] |
| 审核 | [[OpenAI Moderation]] |
| 决策 | [[OpenAI Decision]] |

> [!quote]- 英文原文
> | Model type | Page |
> | --- | --- |
> | Chat | [[OpenAI Chat]], or the [[Responses API]] |
> | Embedding | [[OpenAI Embeddings]] |
> | Image | [[OpenAI Image Generation]] |
> | Text to speech | [[OpenAI Text to Speech]] |
> | Transcription | [[OpenAI Transcription]] |
> | Moderation | [[OpenAI Moderation]] |
> | Decision | [[OpenAI Decision]] |

同一模块还可以连接：

- 部署在 Azure 上的 OpenAI 模型，见 [[Azure and Microsoft Foundry|Azure 与 Microsoft Foundry]]。

- 实现 OpenAI API 的其他服务器，见 [[OpenAI-Compatible Endpoints|OpenAI 兼容端点]]。

> [!quote]- 英文原文
> The same module also reaches:
>
> - OpenAI models deployed on Azure, see [[Azure and Microsoft Foundry]].
>
> - Other servers that implement the OpenAI API, see [[OpenAI-Compatible Endpoints]].

**来源**：[OpenAI](https://docs.spring.io/spring-ai/reference/integrations/models/openai/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
