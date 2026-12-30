---
title: Groq 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/groq.html
source_title: Groq Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Groq 聊天（Groq Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Groq](https://groq.com/) 在其自有推理硬件上运行开放模型，并通过 OpenAI 兼容 API 提供这些模型。Spring AI 通过 [[OpenAI Chat|OpenAI 聊天模型]] 使用 Groq：将 OpenAI 模块指向 Groq 的端点并选择一个 Groq 模型即可。

> [!quote]- 英文原文
> [Groq](https://groq.com/) runs open models on its own inference hardware, and offers them through an OpenAI-compatible API.
> Spring AI uses Groq through the [[OpenAI Chat|OpenAI chat model]]: you point the OpenAI module at Groq’s endpoint and choose a Groq model.

## 配置（Configuration）

添加 OpenAI starter：

> [!quote]- 英文原文
> Add the OpenAI starter:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

在 [Groq 控制台](https://console.groq.com/keys) 中创建 API key，然后设置 base URL、key 以及来自 [Groq 模型列表](https://console.groq.com/docs/models) 的模型：

> [!quote]- 英文原文
> Create an API key in the [Groq console](https://console.groq.com/keys), then set the base URL, the key and a model from the [Groq model list](https://console.groq.com/docs/models):

```properties
spring.ai.openai.base-url=https://api.groq.com/openai/v1
spring.ai.openai.api-key=${GROQ_API_KEY}
spring.ai.openai.chat.model=llama-3.1-8b-instant
```

OpenAI 模块会将 base URL 原样传给 OpenAI SDK，因此它必须包含 `/v1` 路径。

> [!quote]- 英文原文
> The OpenAI module passes the base URL to the OpenAI SDK as it is, so it must include the `/v1` path.

其他所有属性和选项都沿用 OpenAI 聊天模型，请参阅 [[OpenAI Chat|OpenAI 聊天]]。

> [!quote]- 英文原文
> All other properties and options are those of the OpenAI chat model, see [[OpenAI Chat|OpenAI Chat]].

## 与 OpenAI 的差异（Differences from OpenAI）

Groq 通过该 API 支持聊天、流式输出和工具调用，但并非支持所有 OpenAI 功能。有关其不支持的参数，请参阅 Groq 的 [OpenAI 兼容性说明](https://console.groq.com/docs/openai)。

> [!quote]- 英文原文
> Groq supports chat, streaming and tool calling through this API, but not every OpenAI feature.
> See Groq’s [OpenAI compatibility notes](https://console.groq.com/docs/openai) for the parameters it does not support.

要发送 `OpenAiChatOptions` 没有的参数，请使用 `extraBody`，参见 [[OpenAI-Compatible Endpoints|OpenAI 兼容端点]]。

> [!quote]- 英文原文
> To send a parameter that `OpenAiChatOptions` does not have, use `extraBody`, see [[OpenAI-Compatible Endpoints]].

## 示例（Example）

[GroqWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/GroqWithOpenAiChatModelIT.java) 测试展示了使用 Groq 进行聊天、流式输出、工具调用和结构化输出的用法。

> [!quote]- 英文原文
> The [GroqWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/GroqWithOpenAiChatModelIT.java) test shows chat, streaming, tool calling and structured output with Groq.

**来源**：[Groq Chat](https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/groq.html) · Spring AI 2.1.1 · 译于 2026-12-20
