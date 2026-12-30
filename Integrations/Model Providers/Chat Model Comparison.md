---
title: 聊天模型对比
source: https://docs.spring.io/spring-ai/reference/integrations/models/comparison.html
source_title: Chat Model Comparison
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 聊天模型对比（Chat Model Comparison）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

下表比较了 Spring AI 的聊天模型集成：

> [!quote]- 英文原文
> The table compares the chat model integrations of Spring AI:

- **输入**：模型除文本外还接受哪些输入，见[[Multimodality|多模态]]。

- **工具调用**：模型能否调用[[Tool Calling|工具]]。

- **流式**：模型能否以流式方式返回答案。

- **重试**：调用失败时是否会重试，见[[Retry|重试]]。

- **可观测性**：模型是否报告指标和追踪数据，见[[Observability|可观测性]]。

- **原生结构化输出**：聊天选项是否支持[[Provider-Native Structured Output|提供方原生的结构化输出]]。

- **本地**：模型能否在你自己的机器上运行。

- **兼容 OpenAI**：该服务是否也提供兼容 OpenAI 的 API。

> [!quote]- 英文原文
> - **Input**: what the model accepts besides text, see [[Multimodality]].
>
> - **Tool calling**: whether the model can call [[Tool Calling|tools]].
>
> - **Streaming**: whether the model can stream its answer.
>
> - **Retry**: whether failed calls are retried, see [[Retry]].
>
> - **Observability**: whether the model reports metrics and traces, see [[Observability]].
>
> - **Native structured output**: whether the chat options support [[Provider-Native Structured Output|provider-native structured output]].
>
> - **Local**: whether the model can run on your own machine.
>
> - **OpenAI-compatible**: whether the service also offers an OpenAI-compatible API.

| 提供方 | 输入 | 工具调用 | 流式 | 重试 | 可观测性 | 原生结构化输出 | 本地 | 兼容 OpenAI |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| [[Anthropic Chat]] | 文本、PDF、图像 | 是 | 是 | 是 | 是 | 是 | 否 | 否 |
| [[Converse (Chat)]] | 文本、图像、视频、文档 | 是 | 是 | 是 | 是 | 是 | 否 | 否 |
| [[DeepSeek]] | 文本 | 是 | 是 | 是 | 是 | 否 | 否 | 是 |
| [[Google GenAI Chat]] | 文本、PDF、图像、音频、视频 | 是 | 是 | 是 | 是 | 是 | 否 | 否 |
| [[Mistral AI Chat]] | 文本、图像 | 是 | 是 | 是 | 是 | 是 | 否 | 是 |
| [[Ollama Chat]] | 文本、图像 | 是 | 是 | 是 | 是 | 是 | 是 | 是 |
| [[OpenAI Chat]] | 文本、图像、音频；以文本或音频作答 | 是 | 是 | 是 | 是 | 是 | 否 | 是 |
| [[Responses API]] | 文本、图像、PDF；以文本或图像作答 | 是 | 是 | 是 | 是 | 是 | 否 | - |
| [[Anthropic#兼容 Anthropic 的端点（Anthropic-Compatible Endpoints）\|兼容 Anthropic 的端点]]，通过 Anthropic 模块 | 文本、图像 | 是 | 是 | 是 | 是 | 取决于服务 | 否 | 是 |
| [[Groq]]，通过 OpenAI 模块 | 文本、图像 | 是 | 是 | 是 | 是 | 取决于服务 | 否 | 是 |
| [[NVIDIA]]，通过 OpenAI 模块 | 文本、图像 | 是 | 是 | 是 | 是 | 取决于服务 | 否 | 是 |
| [[Perplexity]]，通过 OpenAI 模块 | 文本 | 否 | 是 | 是 | 是 | 取决于服务 | 否 | 是 |
| [[Docker Model Runner]]，通过 OpenAI 模块 | 取决于模型 | 取决于模型 | 是 | 是 | 是 | 取决于模型 | 是 | 是 |
| [[Quixotic AI Jinfer (Community) Chat]]（社区） | 文本、图像、音频、视频，具体取决于模型 | 是 | 是 | 否 | 是 | 是 | 是 | 否 |
| [[jitLLM (Community) Chat]]（社区） | 文本 | 是 | 是 | 否 | 是 | 否 | 是 | 否 |

> [!quote]- 英文原文
> | Provider | Input | Tool calling | Streaming | Retry | Observability | Native structured output | Local | OpenAI-compatible |
> | --- | --- | --- | --- | --- | --- | --- | --- | --- |
> | [[Anthropic Chat]] | text, PDF, image | Yes | Yes | Yes | Yes | Yes | No | No |
> | [[Converse (Chat)]] | text, image, video, documents | Yes | Yes | Yes | Yes | Yes | No | No |
> | [[DeepSeek]] | text | Yes | Yes | Yes | Yes | No | No | Yes |
> | [[Google GenAI Chat]] | text, PDF, image, audio, video | Yes | Yes | Yes | Yes | Yes | No | No |
> | [[Mistral AI Chat]] | text, image | Yes | Yes | Yes | Yes | Yes | No | Yes |
> | [[Ollama Chat]] | text, image | Yes | Yes | Yes | Yes | Yes | Yes | Yes |
> | [[OpenAI Chat]] | text, image, audio; answers with text or audio | Yes | Yes | Yes | Yes | Yes | No | Yes |
> | [[Responses API]] | text, image, PDF; answers with text or images | Yes | Yes | Yes | Yes | Yes | No | - |
> | [[Anthropic#兼容 Anthropic 的端点（Anthropic-Compatible Endpoints）\|Anthropic-Compatible Endpoints]], through the Anthropic module | text, image | Yes | Yes | Yes | Yes | Depends on the service | No | Yes |
> | [[Groq]], through the OpenAI module | text, image | Yes | Yes | Yes | Yes | Depends on the service | No | Yes |
> | [[NVIDIA]], through the OpenAI module | text, image | Yes | Yes | Yes | Yes | Depends on the service | No | Yes |
> | [[Perplexity]], through the OpenAI module | text | No | Yes | Yes | Yes | Depends on the service | No | Yes |
> | [[Docker Model Runner]], through the OpenAI module | depends on the model | Depends on the model | Yes | Yes | Yes | Depends on the model | Yes | Yes |
> | [[Quixotic AI Jinfer (Community) Chat]] (Community) | text, image, audio, video, depending on the model | Yes | Yes | No | Yes | Yes | Yes | No |
> | [[jitLLM (Community) Chat]] (Community) | text | Yes | Yes | No | Yes | No | Yes | No |

通过其他模块（例如 OpenAI 模块）使用的服务，采用该模块的聊天选项。它们是否遵循原生结构化输出，或是否采用原始提供方的某个选项，取决于具体服务。

> [!quote]- 英文原文
> Services that are used through another module, such as the OpenAI module, use the chat options of that module. Whether they honor native structured output, or an option of the original provider, depends on the service.

**来源**：[Chat Model Comparison](https://docs.spring.io/spring-ai/reference/integrations/models/comparison.html) · Spring AI 2.1.1 · 译于 2026-12-20
