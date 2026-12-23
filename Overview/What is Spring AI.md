---
title: 什么是 Spring AI
source: https://docs.spring.io/spring-ai/reference/index.html
source_title: What is Spring AI
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 什么是 Spring AI（What is Spring AI）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 是一个使用 Spring 构建 AI 驱动应用的应用程序框架。它为 AI 模型、向量存储和工具提供了可移植的抽象，因此你编写的代码不依赖于任何单一提供方。

> [!quote]- 英文原文
> Spring AI is an application framework for building AI-powered applications with Spring. It provides portable abstractions for AI models, vector stores and tools, so the code you write does not depend on one provider.

> [!note] 说明
> Spring AI 解决了 AI 集成的根本挑战：将你的企业数据与 API 与 AI 模型连接起来。

> [!quote]- 英文原文
> Spring AI addresses the fundamental challenge of AI integration: connecting your enterprise data and APIs with AI models.

![Spring AI 位于你的应用与 AI 模型之间](<assets/What is Spring AI 01.svg>)

*图 1 — Spring AI 连接你的应用与 AI 模型（Spring AI connects your application to AI models）*

Spring AI 位于你的应用与模型之间。在一个方向上，它为模型提供所需的上下文：你的提示词、你的文档以及对话记忆。在另一个方向上，它把模型的工作成果带入你的应用：以 Java 类型表示的答案，以及对你自己方法和服务的调用。

> [!quote]- 英文原文
> Spring AI sits between your application and the models. In one direction it gives a model the context it needs: your prompts, your documents and the memory of the conversation. In the other direction it brings the work of the model into your application: answers as Java types, and calls to your own methods and services.

## 你能构建什么（What You Can Build）

- **助手与聊天应用**：使用 [[ChatClient]] 和[[Session API|会话记忆]]保持对话。

- **基于自有文档的问答**：使用[[Retrieval Augmented Generation|检索增强生成]]和[[Vector Stores|向量存储]]。

- **能够采取行动的 [[Agents]]**：让模型把你的 Java 方法作为[[Tool Calling|工具]]调用，或通过 [[Model Context Protocol]] 访问外部系统，并在关键之处由[[Tool Call Confirmation|人工审批]]。

- **返回数据而非散文文本的应用**：使用[[Structured Output|结构化输出]]将模型输出映射为 Java 类型。

- **能看、能听、能说的应用**：使用[[Multimodality|多模态输入]]以及[[Overview|图像和音频模型 API]]。

> [!quote]- 英文原文
> - **Assistants and chat applications** that hold a conversation, using the [[ChatClient]] and [[Session API|session memory]].
>
> - **Question answering over your own documents**, using [[Retrieval Augmented Generation|retrieval augmented generation]] and a [[Vector Stores|vector store]].
>
> - **[[Agents]] that take action**, by letting the model call your Java methods as [[Tool Calling|tools]] or reach external systems through the [[Model Context Protocol]], with [[Tool Call Confirmation|approval by a person]] where it matters.
>
> - **Applications that return data, not prose**, by mapping model output to Java types with [[Structured Output|structured output]].
>
> - **Applications that see, hear and speak**, using [[Multimodality|multimodal input]] and the [[Overview|image and audio model APIs]].

## 构建模块（Building Blocks）

下图展示了 Spring AI 的各个组成部分。绿色部分属于 Spring AI，紫色部分在 [spring-projects-experimental](https://github.com/spring-projects-experimental) 中孵化，之后会成为 Spring AI 的一部分，蓝色部分则是 [Spring AI Community](https://github.com/spring-ai-community) 的项目。浅蓝色的模型提供方是[[Community-Maintained|社区维护的集成]]，由其提供方在自己的仓库中维护。选择某个部分即可前往该部分的文档。

> [!quote]- 英文原文
> The following map shows the parts of Spring AI. Green parts belong to Spring AI, purple parts incubate in [spring-projects-experimental](https://github.com/spring-projects-experimental) before becoming part of Spring AI, and blue parts are projects of the [Spring AI Community](https://github.com/spring-ai-community). A light-blue model provider is a [[Community-Maintained|community-maintained integration]] that its provider maintains in its own repository. Select a part to go to its documentation.

![Spring AI 的构建模块](<assets/What is Spring AI 02.svg>)

*图 2 — Spring AI 的构建模块（The building blocks of Spring AI）*

### 图中各部分的链接（Links in the Diagram）

| 区域 | 链接 |
| --- | --- |
| ChatClient | [[ChatClient]] |
| ChatClient | [[Advisors]] |
| ChatClient | [[Prompts and Templates]] |
| ChatClient | [[Structured Output]] |
| ChatClient | [[Multimodality]] |
| ChatClient | [[Tool Calling]] |
| ChatClient | [[Memory]] |
| Agent<I, O> | [[Agent＜I, O＞ (Incubating)]] |
| Agent<I, O> | [[Agent with ChatClient]] |
| Agent<I, O> | [[Agent as a Graph]] |
| Agent<I, O> | [[Subagents]] |
| Agent<I, O> | [[Protocols#智能体间协议 A2A（A2A）\|智能体间协议 A2A]] |
| Agent<I, O> | [[Agent＜I, O＞ (Incubating)#特性（Features）\|特性]] |
| 模型 | [[Overview]] |
| 模型 | [[Chat Models]] |
| 模型 | [[Embedding Models]] |
| 模型 | [[Image Models]] |
| 模型 | [[Audio Models]] |
| 模型 | [[Moderation Models]] |
| 模型 | [[Decision Models]] |
| 模型 | [[Model Providers]] |
| 模型 | [[OpenAI]] |
| 模型 | [[Anthropic]] |
| 模型 | [[Google GenAI]] |
| 模型 | [[Google Vertex AI]] |
| 模型 | [[Amazon Bedrock]] |
| 模型 | [[Mistral AI]] |
| 模型 | [[Ollama]] |
| 模型 | [[DeepSeek]] |
| 模型 | [[ElevenLabs]] |
| 模型 | [[Stability AI]] |
| 模型 | [[System One]] |
| 模型 | [[Transformers (ONNX)]] |
| 模型 | [[PostgresML]] |
| 模型 | [[OpenAI-Compatible Endpoints]] |
| 模型 | [[Quixotic AI Jinfer (Community)]] |
| 模型 | [[jitLLM (Community)]] |
| 数据与检索 | [[Retrieval Augmented Generation]] |
| 数据与检索 | [[Vector Stores]] |
| 数据与检索 | [[PGvector]] |
| 数据与检索 | [[Redis]] |
| 数据与检索 | [[Elasticsearch]] |
| 数据与检索 | [[OpenSearch]] |
| 数据与检索 | [[MongoDB Atlas]] |
| 数据与检索 | [[Neo4j]] |
| 数据与检索 | [[Milvus]] |
| 数据与检索 | [[Qdrant]] |
| 数据与检索 | [[Weaviate]] |
| 数据与检索 | [[Pinecone]] |
| 数据与检索 | [[Chroma]] |
| 数据与检索 | [[Vector Stores]] |
| 数据与检索 | [[ETL Pipeline]] |
| 数据与检索 | [[Document Readers]] |
| 数据与检索 | [[Retrieval Augmented Generation]] |
| 数据与检索 | [[Modular RAG]] |
| 数据与检索 | [[Semantic Caching]] |
| 底部栏 | [[Model Context Protocol]] |
| 底部栏 | [[Observability]] |
| 底部栏 | [[Session API]] |
| 底部栏 | [[Evaluation and Testing]] |
| 底部栏 | [[Resilience and Safety]] |
| Spring AI Community | [[Community-Maintained]] |
| Spring AI Community | [[Agent Utils (Community)]] |
| Spring AI Community | [[Agent Utils (Community)#Agent Skills 智能体技能（Agent Skills）\|Agent Skills 智能体技能]] |
| Spring AI Community | [[Agent Utils (Community)#向用户提问（Questions to the User）\|向用户提问]] |
| Spring AI Community | [[Agent Utils (Community)]] |
| Spring AI Community | [[Agent Utils (Community)]] |
| Spring AI Community | [[Agent Utils (Community)#长期记忆（Long-Term Memory）\|长期记忆]] |
| Spring AI Community | [[Agent Utils (Community)#停止并观察循环（Stopping and Observing the Loop）\|停止并观察循环]] |
| Spring AI Community | [[Community-Maintained#^community-integrations\|Agent Client Protocol（ACP）]] |
| Spring AI Community | [[Community-Maintained#^community-integrations\|ACP Harness 客户端]] |
| Spring AI Community | [[Community-Maintained#^community-integrations\|Amazon Bedrock AgentCore]] |
| Spring AI Community | [[MCP Security (Community)]] |
| Spring AI Community | [[Decision Models#基于决策模型构建（Building on Decision Models）\|基于决策模型构建]] |
| Spring AI Community | [[Community-Maintained#^community-integrations\|会话扩展]] |

> [!quote]- 英文原文
> | Area | Link |
> | --- | --- |
> | ChatClient | [[ChatClient]] |
> | ChatClient | [[Advisors]] |
> | ChatClient | [[Prompts and Templates]] |
> | ChatClient | [[Structured Output]] |
> | ChatClient | [[Multimodality]] |
> | ChatClient | [[Tool Calling]] |
> | ChatClient | [[Memory]] |
> | Agent<I, O> | [[Agent＜I, O＞ (Incubating)]] |
> | Agent<I, O> | [[Agent with ChatClient]] |
> | Agent<I, O> | [[Agent as a Graph]] |
> | Agent<I, O> | [[Subagents]] |
> | Agent<I, O> | [[Protocols#智能体间协议 A2A（A2A）\|A2A]] |
> | Agent<I, O> | [[Agent＜I, O＞ (Incubating)#特性（Features）\|Features]] |
> | Models | [[Overview]] |
> | Models | [[Chat Models]] |
> | Models | [[Embedding Models]] |
> | Models | [[Image Models]] |
> | Models | [[Audio Models]] |
> | Models | [[Moderation Models]] |
> | Models | [[Decision Models]] |
> | Models | [[Model Providers]] |
> | Models | [[OpenAI]] |
> | Models | [[Anthropic]] |
> | Models | [[Google GenAI]] |
> | Models | [[Google Vertex AI]] |
> | Models | [[Amazon Bedrock]] |
> | Models | [[Mistral AI]] |
> | Models | [[Ollama]] |
> | Models | [[DeepSeek]] |
> | Models | [[ElevenLabs]] |
> | Models | [[Stability AI]] |
> | Models | [[System One]] |
> | Models | [[Transformers (ONNX)]] |
> | Models | [[PostgresML]] |
> | Models | [[OpenAI-Compatible Endpoints]] |
> | Models | [[Quixotic AI Jinfer (Community)]] |
> | Models | [[jitLLM (Community)]] |
> | Data and Retrieval | [[Retrieval Augmented Generation]] |
> | Data and Retrieval | [[Vector Stores]] |
> | Data and Retrieval | [[PGvector]] |
> | Data and Retrieval | [[Redis]] |
> | Data and Retrieval | [[Elasticsearch]] |
> | Data and Retrieval | [[OpenSearch]] |
> | Data and Retrieval | [[MongoDB Atlas]] |
> | Data and Retrieval | [[Neo4j]] |
> | Data and Retrieval | [[Milvus]] |
> | Data and Retrieval | [[Qdrant]] |
> | Data and Retrieval | [[Weaviate]] |
> | Data and Retrieval | [[Pinecone]] |
> | Data and Retrieval | [[Chroma]] |
> | Data and Retrieval | [[Vector Stores]] |
> | Data and Retrieval | [[ETL Pipeline]] |
> | Data and Retrieval | [[Document Readers]] |
> | Data and Retrieval | [[Retrieval Augmented Generation]] |
> | Data and Retrieval | [[Modular RAG]] |
> | Data and Retrieval | [[Semantic Caching]] |
> | Bottom row | [[Model Context Protocol]] |
> | Bottom row | [[Observability]] |
> | Bottom row | [[Session API]] |
> | Bottom row | [[Evaluation and Testing]] |
> | Bottom row | [[Resilience and Safety]] |
> | Spring AI Community | [[Community-Maintained]] |
> | Spring AI Community | [[Agent Utils (Community)]] |
> | Spring AI Community | [[Agent Utils (Community)#Agent Skills 智能体技能（Agent Skills）\|Agent Skills]] |
> | Spring AI Community | [[Agent Utils (Community)#向用户提问（Questions to the User）\|Questions to the User]] |
> | Spring AI Community | [[Agent Utils (Community)]] |
> | Spring AI Community | [[Agent Utils (Community)]] |
> | Spring AI Community | [[Agent Utils (Community)#长期记忆（Long-Term Memory）\|Long-Term Memory]] |
> | Spring AI Community | [[Agent Utils (Community)#停止并观察循环（Stopping and Observing the Loop）\|Stopping and Observing the Loop]] |
> | Spring AI Community | [[Community-Maintained#^community-integrations\|Agent Client Protocol (ACP)]] |
> | Spring AI Community | [[Community-Maintained#^community-integrations\|ACP Harness Client]] |
> | Spring AI Community | [[Community-Maintained#^community-integrations\|Amazon Bedrock AgentCore]] |
> | Spring AI Community | [[MCP Security (Community)]] |
> | Spring AI Community | [[Decision Models#基于决策模型构建（Building on Decision Models）\|Building on Decision Models]] |
> | Spring AI Community | [[Community-Maintained#^community-integrations\|Session Extensions]] |

下表描述了主要的构建模块：

| 构建模块 | 作用 |
| --- | --- |
| [[ChatClient]] | 用于与聊天模型对话的流畅 API，风格类似于 `WebClient` 和 `RestClient`。 |
| [[Overview]] | 用于聊天、嵌入、图像、音频、审核和决策模型的可移植接口。聊天、文本转语音和转录模型还可以流式输出结果。 |
| [[Prompts and Templates]] | 发送给模型的文本消息与模板。 |
| [[Advisors]] | 围绕模型调用的拦截器，用于添加记忆、检索、工具调用、日志记录以及其他会反复出现的模式。 |
| [[Tool Calling]] | 让模型请求执行你的 `@Tool` 方法，以获取信息或采取行动。人员可以在工具调用运行前[[Tool Call Confirmation]]，而在工具很多时，[[Tool Search]]可保持提示词精简。 |
| [[Model Context Protocol]] | 既支持使用 MCP 服务器，也支持将 Spring 服务暴露给 AI 生态；覆盖两代协议，包括 2026-07-28 修订版。 |
| [[Memory]] | 跨请求保留对话。[[Session API]]将其存储为事件日志，在内容增长时进行压缩，并让模型可以搜索它。 |
| [[Retrieval Augmented Generation]] | 将你的数据引入模型，使用 [[ETL Pipeline]]进行摄取，并使用带元数据过滤器的可移植[[Vector Store API]]。 |
| [[Structured Output]] | 将模型输出映射为 Java 类型。 |
| [[Agents]] | 将这些模块组合成由模型决定下一步做什么的应用：可使用 [[Agent with ChatClient]] 或孵化中的 [[Agent＜I, O＞ (Incubating)]] API，也可组合成由多次模型调用构成的[[Workflow Pattern Examples]]。 |
| [[Evaluation and Testing]] | 用于评估生成内容，以及在测试中在本地运行模型和存储的实用工具。 |
| [[Observability]] | 面向 AI 操作的指标与追踪。 |
| [[Resilience and Safety]] | 重试失败的模型调用，并通过护栏和审核模型拦截不良输入。 |

> [!quote]- 英文原文
> The table describes the main building blocks:
>
> | Building block | What it does |
> | --- | --- |
> | [[ChatClient]] | A fluent API for talking to a chat model, similar in style to `WebClient` and `RestClient`. |
> | [[Overview]] | Portable interfaces for chat, embedding, image, audio, moderation and decision models. Chat, text-to-speech and transcription models can also stream their output. |
> | [[Prompts and Templates]] | Messages and templates for the text that is sent to a model. |
> | [[Advisors]] | Interceptors around a model call that add memory, retrieval, tool calling, logging and other recurring patterns. |
> | [[Tool Calling]] | Lets the model request the execution of your `@Tool` methods to fetch information or take action. A person can [[Tool Call Confirmation]] before it runs, and [[Tool Search]] keeps the prompt small when there are many tools. |
> | [[Model Context Protocol]] | Client and server support for consuming MCP servers and exposing Spring services to the AI ecosystem, for both generations of the protocol, including the 2026-07-28 revision. |
> | [[Memory]] | Keeps a conversation across requests. [[Session API]] stores it as a log of events, compacts it when it grows, and lets the model search it. |
> | [[Retrieval Augmented Generation]] | Brings your data to the model, with an [[ETL Pipeline]] for ingestion and a portable [[Vector Store API]] with metadata filters. |
> | [[Structured Output]] | Maps model output to Java types. |
> | [[Agents]] | Combines these blocks into applications in which the model decides what to do next, with a [[Agent with ChatClient]] or with the incubating [[Agent＜I, O＞ (Incubating)]] API, and into [[Workflow Pattern Examples]] of several model calls. |
> | [[Evaluation and Testing]] | Utilities for evaluating generated content and for running models and stores locally in tests. |
> | [[Observability]] | Metrics and traces for AI operations. |
> | [[Resilience and Safety]] | Retries failed model calls, and blocks unwanted input with guardrails and moderation models. |

Spring Boot 自动配置和启动器覆盖模型提供方、向量存储、MCP 客户端与服务器以及会话存储。请参阅[[Modules and Starters|模块与启动器]]。

> [!quote]- 英文原文
> Spring Boot auto-configuration and starters are available for the model providers, the vector stores, MCP clients and servers, and session storage. See [[Modules and Starters]].

## 环境要求（Requirements）

Spring AI 需要 Java 17 或更高版本以及 Spring Boot 4。[[Project Setup|项目设置]]列出了受支持的 Spring Boot 版本与依赖管理。

> [!quote]- 英文原文
> Spring AI requires Java 17 or later and Spring Boot 4. [[Project Setup]] lists the supported Spring Boot versions and the dependency management.

## 支持的提供方（Supported Providers）

Spring AI 集成了主要的[[Model Providers|模型提供方]]，包括 Anthropic、OpenAI、Google、Amazon Bedrock、Mistral AI 和 Ollama，并支持范围广泛的[[Vector Stores|向量存储]]。每个集成都遵循相同的可移植 API，同时也会在你需要时公开特定于提供方的选项。

> [!quote]- 英文原文
> Spring AI integrates with the major [[Model Providers|model providers]], including Anthropic, OpenAI, Google, Amazon Bedrock, Mistral AI and Ollama, and with a wide range of [[Vector Stores|vector stores]]. Each integration follows the same portable API, and also exposes the provider-specific options when you need them.

社区维护的项目扩展了 Spring AI，例如提供现成的 agent 工具和 MCP 安全能力。它们在本文档中标记为“(Community)”，并列在[[Community-Maintained|社区维护的集成]]之下。

> [!quote]- 英文原文
> Projects maintained by the community extend Spring AI, for example with ready-made agent tools and with security for MCP. They are marked "(Community)" in these docs and listed under [[Community-Maintained|Community-Maintained Integrations]].

## 后续阅读（Where to Go Next）

- [[Quickstart|快速开始]]可以在几分钟内构建第一个应用。

- 这些教程在此基础上展开：[[Chat with Your Documents|与你的文档对话]]、[[Give the Model Tools|为模型提供工具]]、[[A Conversational App with Sessions|带会话的对话式应用]]以及[[Build and Use an MCP Server|构建并使用 MCP 服务器]]。

- [[AI Concepts|AI 概念]]解释了 API 背后的思想。

- [[Choosing a Model Provider|选择模型提供方]]帮助你挑选一个入门模型。

- [[Upgrading to 2.1|升级到 2.1]]介绍了自 2.0 以来的变更，[[Upgrade Notes|升级说明]]涵盖了更早的版本。

> [!quote]- 英文原文
> - [[Quickstart]] builds a first application in a few minutes.
>
> - The tutorials build on it: [[Chat with Your Documents]], [[Give the Model Tools]], [[A Conversational App with Sessions]] and [[Build and Use an MCP Server]].
>
> - [[AI Concepts]] explains the ideas behind the API.
>
> - [[Choosing a Model Provider]] helps you pick a model to start with.
>
> - [[Upgrading to 2.1]] describes what changed since 2.0, and [[Upgrade Notes]] covers the earlier releases.

**来源**：[What is Spring AI](https://docs.spring.io/spring-ai/reference/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
