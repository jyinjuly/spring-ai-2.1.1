---
title: Quixotic AI Jinfer
source: https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/index.html
source_title: Quixotic AI Jinfer
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Quixotic AI Jinfer（Quixotic AI Jinfer）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!note] 社区维护（Community-maintained）
> jinfer Spring AI 集成由社区维护，位于 Spring AI 项目之外，并按自己的计划发布。其[文档](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-spring-ai)是权威依据，问题和议题请提交至其[问题跟踪器](https://github.com/qxoticai/qxotic/issues)。与所有社区项目一样，它不在 Spring AI 的支持与安全政策覆盖范围内：请参阅[[Community-Maintained#支持与安全（Support and Security）|支持与安全]]。

> [!quote]- 英文原文
> **Community-maintained**
>
> The jinfer Spring AI integration is maintained by the community, outside the Spring AI project, and is released on its own schedule. Its [documentation](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-spring-ai) is the source of truth, and questions and issues go to its [issue tracker](https://github.com/qxoticai/qxotic/issues). Like all community projects, it is not covered by the Spring AI support and security policies: see [[Community-Maintained#支持与安全（Support and Security）|Support and Security]].

[jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer)（“JVM inference”，JVM 推理）是来自 [Quixotic AI](https://qxotic.ai) 项目的一个纯 JVM 推理引擎。它可以在你的应用 JVM 内运行 GGUF 模型，而无需单独的推理服务器。

> [!quote]- 英文原文
> [jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) ("JVM inference") is a pure-JVM inference engine from the [Quixotic AI](https://qxotic.ai) project. It runs GGUF models inside your application’s JVM, without a separate inference server.

该集成由 Quixotic AI 项目维护，其制品以 `com.qxotic` group 发布到 Maven Central。

> [!quote]- 英文原文
> The integration is maintained by the Quixotic AI project, and its artifacts are published to Maven Central under the `com.qxotic` group.

| 模型类型 | 涵盖内容 |
| --- | --- |
| [[Quixotic AI Jinfer (Community) Chat]] | 支持图像、音频和视频输入的聊天、语音回复、工具调用、语法约束的结构化输出、推理、提示词缓存以及推测解码。从这里开始：本页还介绍了前提条件、模型参考，以及其他页面共享的设置。 |
| [[Quixotic AI Jinfer (Community) Embeddings]] | 文本与媒体嵌入，自动为你应用查询提示词和文档提示词，并支持针对 RAG 管道的重排序。 |
| [[Quixotic AI Jinfer (Community) Text to Speech]] | 使用 Inflect 和 Kokoro 进行语音合成，输出 WAV 文件或流式 PCM。 |
| [[Quixotic AI Jinfer (Community) Transcription]] | 使用 NVIDIA Parakeet 进行语音识别，提供词级时间信息和置信度。 |
| [[Quixotic AI Jinfer (Community) Decision]] | 使用 Liquid AI d1 和 vLLM Semantic Router d3 进行决策：给出是或否、选项和评分答案及其概率，而无需生成文本。 |

> [!quote]- 英文原文
> | Model type | What it covers |
> | --- | --- |
> | [[Quixotic AI Jinfer (Community) Chat]] | Chat with image, audio and video input, spoken replies, tool calling, grammar-constrained structured output, reasoning, prompt caching and speculative decoding. Start here: this page also covers the prerequisites, the model references and the setup that the other pages share. |
> | [[Quixotic AI Jinfer (Community) Embeddings]] | Text and media embeddings, with query and document prompts applied for you, and reranking for RAG pipelines. |
> | [[Quixotic AI Jinfer (Community) Text to Speech]] | Speech synthesis with Inflect and Kokoro, as WAV files or streamed PCM. |
> | [[Quixotic AI Jinfer (Community) Transcription]] | Speech recognition with NVIDIA Parakeet, with word timings and confidences. |
> | [[Quixotic AI Jinfer (Community) Decision]] | Decisions with Liquid AI d1 and vLLM Semantic Router d3: yes or no, choice and score answers with their probabilities, without generating text. |

**来源**：[Quixotic AI Jinfer](https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
