---
title: 模型 API 概述
source: https://docs.spring.io/spring-ai/reference/models/index.html
source_title: Model APIs
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 模型 API 概述（Model APIs）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 为每种 AI 模型定义了一个可移植接口。每个提供方集成都会实现这些接口，因此应用代码可以在不修改调用模型的代码的情况下更换提供方。聊天、转录和文本转语音模型还可以流式输出，并且每个实现都会公开其提供方特有的选项。

> [!quote]- 英文原文
> Spring AI defines a portable interface for each type of AI model. Every provider integration implements these interfaces, so application code can change provider without changing the code that calls the model. Chat, transcription and text-to-speech models can also stream their output, and each implementation exposes its provider-specific options.

![Spring AI 的模型接口](<assets/Overview 01.svg>)

*图 1 — Spring AI 的模型接口（The model interfaces of Spring AI）*

| 模型类型 | 接口 | 用途 |
| --- | --- | --- |
| [[Chat Models]] | `ChatModel` | 为由消息组成的提示词生成响应。 |
| [[Embedding Models]] | `EmbeddingModel` | 将文本转换为向量，用于相似度搜索。 |
| [[Image Models]] | `ImageModel` | 根据文本生成图像。 |
| [[Audio Models Transcription]] | `TranscriptionModel` | 将语音转换为文本。 |
| [[Audio Models Text to Speech]] | `TextToSpeechModel` | 将文本转换为语音。 |
| [[Moderation Models]] | `ModerationModel` | 检查文本中可能有害的内容。 |
| [[Decision Models]] | `DecisionModel` | 回答是/否问题、选择题和评分问题。 |

> [!quote]- 英文原文
> | Model type | Interface | Purpose |
> | --- | --- | --- |
> | [[Chat Models]] | `ChatModel` | Generates a response to a prompt made of messages. |
> | [[Embedding Models]] | `EmbeddingModel` | Turns text into vectors for similarity search. |
> | [[Image Models]] | `ImageModel` | Generates images from text. |
> | [[Audio Models Transcription]] | `TranscriptionModel` | Converts speech to text. |
> | [[Audio Models Text to Speech]] | `TextToSpeechModel` | Converts text to speech. |
> | [[Moderation Models]] | `ModerationModel` | Checks text for potentially harmful content. |
> | [[Decision Models]] | `DecisionModel` | Answers yes/no, choice and score questions. |

它们都构建在[[Generic Model API|通用模型 API]] 之上。

> [!quote]- 英文原文
> All of them build on the [[Generic Model API]].

大多数应用通过 [[ChatClient]] 与聊天模型交互，而不是直接使用 `ChatModel`。

> [!quote]- 英文原文
> Most applications talk to a chat model through the [[ChatClient]] instead of using `ChatModel` directly.

要查看哪个提供方实现了哪种模型类型，请前往[[Model Providers|模型提供方]]。

> [!quote]- 英文原文
> To see which provider implements which model type, go to [[Model Providers]].

**来源**：[Model APIs](https://docs.spring.io/spring-ai/reference/models/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
