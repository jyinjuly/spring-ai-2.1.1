---
title: Perplexity 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/perplexity.html
source_title: Perplexity Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Perplexity 聊天（Perplexity Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Perplexity](https://perplexity.ai/) 将其语言模型与实时网络搜索相结合，并通过 OpenAI 兼容 API 提供这些能力。Spring AI 通过 [[OpenAI Chat|OpenAI 聊天模型]] 使用 Perplexity：将 OpenAI 模块指向 Perplexity 的端点并选择一个 Perplexity 模型即可。

> [!quote]- 英文原文
> [Perplexity](https://perplexity.ai/) combines its language models with real-time web search, and offers them through an OpenAI-compatible API.
> Spring AI uses Perplexity through the [[OpenAI Chat|OpenAI chat model]]: you point the OpenAI module at Perplexity’s endpoint and choose a Perplexity model.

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

按照 [Perplexity 入门指南](https://docs.perplexity.ai/guides/getting-started) 中的说明创建 API key，然后设置 base URL、key 以及来自 [Perplexity 模型](https://docs.perplexity.ai/guides/model-cards) 的模型：

> [!quote]- 英文原文
> Create an API key as described in [Getting Started with Perplexity](https://docs.perplexity.ai/guides/getting-started), then set the base URL, the key and a model from the [Perplexity models](https://docs.perplexity.ai/guides/model-cards):

```properties
spring.ai.openai.base-url=https://api.perplexity.ai
spring.ai.openai.api-key=${PERPLEXITY_API_KEY}
spring.ai.openai.chat.model=sonar
```

与其他服务不同，Perplexity 的 API 没有版本路径，因此 base URL 到主机名就结束了。

> [!quote]- 英文原文
> Unlike the other services, Perplexity’s API has no version path, so the base URL ends at the host name.

其他所有属性和选项都沿用 OpenAI 聊天模型，请参阅 [[OpenAI Chat|OpenAI 聊天]]。

> [!quote]- 英文原文
> All other properties and options are those of the OpenAI chat model, see [[OpenAI Chat|OpenAI Chat]].

## 与 OpenAI 的差异（Differences from OpenAI）

- Perplexity 不支持工具调用。

- Perplexity 不接受图像或其他媒体。

- 答案基于 Web 搜索，Perplexity 会为每个请求执行一次搜索。

> [!quote]- 英文原文
> - Perplexity does not support tool calling.
>
> - Perplexity does not accept images or other media.
>
> - Answers are based on a web search, which Perplexity runs for each request.

## 示例（Example）

[PerplexityWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/PerplexityWithOpenAiChatModelIT.java) 测试展示了使用 Perplexity 进行聊天和流式输出的用法。

> [!quote]- 英文原文
> The [PerplexityWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/PerplexityWithOpenAiChatModelIT.java) test shows chat and streaming with Perplexity.

**来源**：[Perplexity Chat](https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/perplexity.html) · Spring AI 2.1.1 · 译于 2026-12-20
