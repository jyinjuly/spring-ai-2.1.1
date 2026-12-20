---
title: 选择模型提供方
source: https://docs.spring.io/spring-ai/reference/get-started/choose-provider.html
source_title: Choosing a Model Provider
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 选择模型提供方（Choosing a Model Provider）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 代码是针对可移植接口编写的，因此模型提供方更多是一项部署选择，而非设计选择。本页帮助你挑选一个提供方作为起点。

> [!quote]- 英文原文
> Spring AI code is written against portable interfaces, so the provider is a deployment choice more than a design choice.
> This page helps you pick one to start with.

## 托管还是本地（Hosted or Local）

- **托管提供方**，例如 [[OpenAI]]、[[Anthropic]]、[[Google GenAI]]、[[Mistral AI]] 和 [[Amazon Bedrock]]，需要账户和凭据，除此之外无需安装任何东西。

- **本地模型**在你自己的机器上运行。[[Ollama]]通过本地 HTTP API 提供模型服务，[[Transformers (ONNX)]]则在 JVM 内计算嵌入。社区维护的 [[Quixotic AI Jinfer (Community)|Quixotic AI Jinfer]]在 JVM 内运行聊天、嵌入、音频和决策模型。它们都不需要 API 密钥。

> [!quote]- 英文原文
> - **Hosted providers** such as [[OpenAI]], [[Anthropic]], [[Google GenAI]], [[Mistral AI]] and [[Amazon Bedrock]] need an account and credentials, and nothing else to install.
>
> - **Local models** run on your own machine. [[Ollama]] serves models over a local HTTP API, and [[Transformers (ONNX)]] computes embeddings inside the JVM. The community-maintained [[Quixotic AI Jinfer (Community)|Quixotic AI Jinfer]] runs chat, embedding, audio and decision models inside the JVM. None of them needs an API key.

## 各家提供方支持什么（What Each Provider Supports）

各家提供方提供的模型类型不同，其聊天模型所支持的功能也不同。

> [!quote]- 英文原文
> Providers differ in which model types they offer and in which features their chat models support.

- [[Model Providers|模型提供方]]列出了哪些提供方提供聊天、嵌入、图像、音频、审核和决策模型。

- [[Chat Model Comparison|聊天模型比较]]对比了各聊天模型在多模态、工具调用、流式输出、结构化输出等方面的表现。

> [!quote]- 英文原文
> - [[Model Providers]] lists which provider offers chat, embedding, image, audio, moderation and decision models.
>
> - [[Chat Model Comparison]] compares the chat models on multimodality, tool calling, streaming, structured output and more.

## OpenAI 兼容服务器（OpenAI-Compatible Servers）

许多服务和本地服务器都提供与 OpenAI 兼容的 API。你可以使用 OpenAI 模块，通过更改基础 URL 和模型名称来访问它们。请参阅 [[OpenAI-Compatible Endpoints|OpenAI 兼容端点]]。

> [!quote]- 英文原文
> Many services and local servers expose an API that is compatible with OpenAI’s.
> You reach them with the OpenAI module by changing the base URL and the model name.
> See [[OpenAI-Compatible Endpoints]].

## 以后切换（Switching Later）

要更换提供方，只需替换 starter 依赖和 `spring.ai.<provider>.*` 属性。使用 `ChatClient`、`ChatModel` 或 `EmbeddingModel` 的代码无需更改，除非它使用了提供方特有的选项。

> [!quote]- 英文原文
> To change provider, replace the starter dependency and the `spring.ai.<provider>.*` properties.
> Code that uses `ChatClient`, `ChatModel` or `EmbeddingModel` does not change, unless it uses provider-specific options.

一个应用也可以同时使用多个模型。请参阅[[Working with Multiple Chat Models|使用多个聊天模型]]。

> [!quote]- 英文原文
> An application can also use several models at once.
> See [[Working with Multiple Chat Models]].

**来源**：[Choosing a Model Provider](https://docs.spring.io/spring-ai/reference/get-started/choose-provider.html) · Spring AI 2.1.1 · 译于 2026-12-20
