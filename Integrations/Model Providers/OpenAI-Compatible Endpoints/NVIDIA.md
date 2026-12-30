---
title: NVIDIA 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/nvidia.html
source_title: NVIDIA Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# NVIDIA 聊天（NVIDIA Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[NVIDIA LLM API](https://docs.api.nvidia.com/nim/reference/llm-apis) 通过 OpenAI 兼容 API 提供来自众多提供方的模型。Spring AI 通过 [[OpenAI Chat|OpenAI 聊天模型]] 使用它：将 OpenAI 模块指向 NVIDIA 的端点并选择一个模型即可。

> [!quote]- 英文原文
> The [NVIDIA LLM API](https://docs.api.nvidia.com/nim/reference/llm-apis) offers models from many providers through an OpenAI-compatible API.
> Spring AI uses it through the [[OpenAI Chat|OpenAI chat model]]: you point the OpenAI module at NVIDIA’s endpoint and choose a model.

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

在 [build.nvidia.com](https://build.nvidia.com/explore/discover) 上创建账户，选择一个模型并从其页面获取 API key。然后设置 base URL、key、模型以及最大 token 数：

> [!quote]- 英文原文
> Create an account on [build.nvidia.com](https://build.nvidia.com/explore/discover), choose a model and get an API key from its page.
> Then set the base URL, the key, the model and a maximum number of tokens:

```properties
spring.ai.openai.base-url=https://integrate.api.nvidia.com/v1
spring.ai.openai.api-key=${NVIDIA_API_KEY}
spring.ai.openai.chat.model=meta/llama-3.1-70b-instruct
spring.ai.openai.chat.max-tokens=2048
```

> [!important] 重要
> NVIDIA LLM API 要求必须设置最大 token 数，否则请求会失败。

> [!quote]- 英文原文
> The NVIDIA LLM API requires the maximum number of tokens to be set, and fails without it.

OpenAI 模块会将 base URL 原样传给 OpenAI SDK，因此它必须包含 `/v1` 路径。

> [!quote]- 英文原文
> The OpenAI module passes the base URL to the OpenAI SDK as it is, so it must include the `/v1` path.

其他所有属性和选项都沿用 OpenAI 聊天模型，请参阅 [[OpenAI Chat|OpenAI 聊天]]。

> [!quote]- 英文原文
> All other properties and options are those of the OpenAI chat model, see [[OpenAI Chat|OpenAI Chat]].

## 与 OpenAI 的差异（Differences from OpenAI）

当所选模型支持时，工具调用可以正常工作。其他 OpenAI 功能是否可用取决于模型。

> [!quote]- 英文原文
> Tool calling works when the selected model supports it.
> Which other OpenAI features work depends on the model.

## 示例（Example）

[NvidiaWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/NvidiaWithOpenAiChatModelIT.java) 测试展示了使用 NVIDIA LLM API 进行聊天、流式输出和工具调用的用法。

> [!quote]- 英文原文
> The [NvidiaWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/NvidiaWithOpenAiChatModelIT.java) test shows chat, streaming and tool calling with the NVIDIA LLM API.

**来源**：[NVIDIA Chat](https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/nvidia.html) · Spring AI 2.1.1 · 译于 2026-12-20
