---
title: 模型提供方
source: https://docs.spring.io/spring-ai/reference/integrations/models/index.html
source_title: Model Providers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 模型提供方（Model Providers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

下表展示每个提供方集成实现了哪些[[Overview|模型类型]]。点击链接可查看依赖、配置属性以及各提供方特有的功能。

> [!quote]- 英文原文
> The table shows which [[Overview|model types]] each provider integration implements. Follow a link for the dependency, configuration properties and provider-specific features.

| 提供方 | 聊天 | 嵌入 | 图像 | 文本转语音 | 转录 | 审核 | 决策 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [[OpenAI]] | [[OpenAI Chat]] | [[OpenAI Embeddings]] | [[OpenAI Image Generation]] | [[OpenAI Text to Speech]] | [[OpenAI Transcription]] | [[OpenAI Moderation]] | [[OpenAI Decision]] |
| [[Anthropic]] | [[Anthropic Chat]] |  |  |  |  |  |  |
| [[Google GenAI]] | [[Google GenAI Chat]] | [[Google GenAI Text Embeddings]] | [[Google GenAI Image Generation]] | [[Google GenAI Text to Speech]] | [[Google GenAI Transcription]] |  | [[Google GenAI Decision]] |
| [[Google Vertex AI]] |  | [[Google Vertex AI Text Embeddings]] |  |  |  |  |  |
| [[Amazon Bedrock]] | [[Converse (Chat)]] | [[Cohere Embeddings]]、[[Titan Embeddings]] |  |  |  |  |  |
| [[Mistral AI]] | [[Mistral AI Chat]] | [[Mistral AI Embeddings]] |  |  |  | [[Mistral AI Moderation]] |  |
| [[Ollama]] | [[Ollama Chat]] | [[Ollama Embeddings]] |  |  |  |  | [[Ollama Decision]] |
| [[DeepSeek]] | [[DeepSeek]] |  |  |  |  |  |  |
| [[ElevenLabs]] |  |  |  | [[ElevenLabs]] |  |  |  |
| [[Stability AI]] |  |  | [[Stability AI]] |  |  |  |  |
| [[System One]] |  |  |  |  |  |  | [[System One]] |
| [[Transformers (ONNX)]] |  | [[Transformers (ONNX)]] |  |  |  |  |  |
| [[PostgresML]] |  | [[PostgresML]] |  |  |  |  |  |
| [[Quixotic AI Jinfer (Community)]]（社区） | [[Quixotic AI Jinfer (Community) Chat]] | [[Quixotic AI Jinfer (Community) Embeddings]] |  | [[Quixotic AI Jinfer (Community) Text to Speech]] | [[Quixotic AI Jinfer (Community) Transcription]] |  | [[Quixotic AI Jinfer (Community) Decision]] |
| [[jitLLM (Community)]]（社区） | [[jitLLM (Community) Chat]] |  |  |  |  |  |  |

> [!quote]- 英文原文
> | Provider | Chat | Embedding | Image | Text to speech | Transcription | Moderation | Decision |
> | --- | --- | --- | --- | --- | --- | --- | --- |
> | [[OpenAI]] | [[OpenAI Chat]] | [[OpenAI Embeddings]] | [[OpenAI Image Generation]] | [[OpenAI Text to Speech]] | [[OpenAI Transcription]] | [[OpenAI Moderation]] | [[OpenAI Decision]] |
> | [[Anthropic]] | [[Anthropic Chat]] |  |  |  |  |  |  |
> | [[Google GenAI]] | [[Google GenAI Chat]] | [[Google GenAI Text Embeddings]] | [[Google GenAI Image Generation]] | [[Google GenAI Text to Speech]] | [[Google GenAI Transcription]] |  | [[Google GenAI Decision]] |
> | [[Google Vertex AI]] |  | [[Google Vertex AI Text Embeddings]] |  |  |  |  |  |
> | [[Amazon Bedrock]] | [[Converse (Chat)]] | [[Cohere Embeddings]], [[Titan Embeddings]] |  |  |  |  |  |
> | [[Mistral AI]] | [[Mistral AI Chat]] | [[Mistral AI Embeddings]] |  |  |  | [[Mistral AI Moderation]] |  |
> | [[Ollama]] | [[Ollama Chat]] | [[Ollama Embeddings]] |  |  |  |  | [[Ollama Decision]] |
> | [[DeepSeek]] | [[DeepSeek]] |  |  |  |  |  |  |
> | [[ElevenLabs]] |  |  |  | [[ElevenLabs]] |  |  |  |
> | [[Stability AI]] |  |  | [[Stability AI]] |  |  |  |  |
> | [[System One]] |  |  |  |  |  |  | [[System One]] |
> | [[Transformers (ONNX)]] |  | [[Transformers (ONNX)]] |  |  |  |  |  |
> | [[PostgresML]] |  | [[PostgresML]] |  |  |  |  |  |
> | [[Quixotic AI Jinfer (Community)]] (Community) | [[Quixotic AI Jinfer (Community) Chat]] | [[Quixotic AI Jinfer (Community) Embeddings]] |  | [[Quixotic AI Jinfer (Community) Text to Speech]] | [[Quixotic AI Jinfer (Community) Transcription]] |  | [[Quixotic AI Jinfer (Community) Decision]] |
> | [[jitLLM (Community)]] (Community) | [[jitLLM (Community) Chat]] |  |  |  |  |  |  |

要逐项比较各聊天模型的功能，请参阅[[Chat Model Comparison|聊天模型对比]]。

> [!quote]- 英文原文
> For a feature-by-feature comparison of the chat models, see [[Chat Model Comparison]].

## 访问模型的其他方式（Other Ways to Reach a Model）

- 提供 OpenAI 兼容 API 的服务和本地服务器（例如 Groq、NVIDIA、Perplexity 和 Docker Model Runner）都通过 OpenAI 模块来使用。请参阅 [[OpenAI-Compatible Endpoints|OpenAI 兼容端点]]。

- 部署在 Azure 上的 OpenAI 模型通过 OpenAI 模块来使用。请参阅 [[Azure and Microsoft Foundry|Azure 与 Microsoft Foundry]]。

- 在 Spring AI 仓库之外维护的集成列在[[Community-Maintained|社区维护的集成]]之下。

> [!quote]- 英文原文
> - Services and local servers that expose an OpenAI-compatible API, such as Groq, NVIDIA, Perplexity and Docker Model Runner, are used through the OpenAI module. See [[OpenAI-Compatible Endpoints]].
>
> - OpenAI models deployed on Azure are used through the OpenAI module. See [[Azure and Microsoft Foundry]].
>
> - Integrations maintained outside the Spring AI repository are listed under [[Community-Maintained|Community-Maintained Integrations]].

**来源**：[Model Providers](https://docs.spring.io/spring-ai/reference/integrations/models/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
