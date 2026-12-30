---
title: 音频模型
source: https://docs.spring.io/spring-ai/reference/models/audio/index.html
source_title: Audio Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 音频模型（Audio Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 有两种音频模型类型：转写将语音转换为文本，文本转语音则将文本转换为语音。两者都支持流式传输。

> [!quote]- 英文原文
> Spring AI has two audio model types: transcription turns speech into text, and text-to-speech turns text into speech. Both can stream.

| 模型类型 | 接口与主要方法 | 实现 |
| --- | --- | --- |
| [[Audio Models Transcription]] | `TranscriptionModel`：`transcribe(Resource)` 返回 `String`；`streamTranscribe(Resource)` 返回 `Flux<String>`。 | [[OpenAI Transcription]]、[[Google GenAI Transcription]]、[[Quixotic AI Jinfer (Community) Transcription]]（Community） |
| [[Audio Models Text to Speech]] | `TextToSpeechModel`：`call(String)` 以 `byte[]` 形式返回音频；`stream(String)` 返回 `Flux<byte[]>`。 | [[OpenAI Text to Speech]]、[[ElevenLabs]]、[[Google GenAI Text to Speech]]、[[Quixotic AI Jinfer (Community) Text to Speech]]（Community） |

> [!quote]- 英文原文
> | Model type | Interface and main methods | Implementations |
> | --- | --- | --- |
> | [[Audio Models Transcription]] | `TranscriptionModel`: `transcribe(Resource)` returns a `String`; `streamTranscribe(Resource)` returns a `Flux<String>`. | [[OpenAI Transcription]], [[Google GenAI Transcription]], [[Quixotic AI Jinfer (Community) Transcription]] (Community) |
> | [[Audio Models Text to Speech]] | `TextToSpeechModel`: `call(String)` returns the audio as a `byte[]`; `stream(String)` returns a `Flux<byte[]>`. | [[OpenAI Text to Speech]], [[ElevenLabs]], [[Google GenAI Text to Speech]], [[Quixotic AI Jinfer (Community) Text to Speech]] (Community) |

每种模型还都有一个方法，接收带选项的提示词并返回带元数据的响应：`call(AudioTranscriptionPrompt)` 和 `call(TextToSpeechPrompt)`。这两种模型类型的页面会介绍这些方法，以及如何编写可适用于任何提供方的代码。

> [!quote]- 英文原文
> Each model also has a method that takes a prompt with options and returns a response with metadata: `call(AudioTranscriptionPrompt)` and `call(TextToSpeechPrompt)`. The pages of the two model types describe these, and how to write code that works with any provider.

接受音频输入的[[Chat Models|聊天模型]]也可以回答关于录音的问题，请参阅[[Multimodality|多模态]]。

> [!quote]- 英文原文
> A [[Chat Models|chat model]] that accepts audio input can also answer questions about a recording, see [[Multimodality]].

**来源**：[Audio Models](https://docs.spring.io/spring-ai/reference/models/audio/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
