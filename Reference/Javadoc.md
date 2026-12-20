---
title: Spring AI 2.1.1 API 参考
source: https://docs.spring.io/spring-ai/docs/current/api/
source_title: Spring AI Parent 2.1.1 API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Spring AI 2.1.1 API 参考（Spring AI Parent 2.1.1 API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本文档是 [Spring AI](https://docs.spring.io/spring-ai/reference) 的 API 规范。

> [!quote]- 英文原文
> This document is the API specification for [Spring AI](https://docs.spring.io/spring-ai/reference)

要进一步了解 API 参考和开发者文档，请参阅 [Spring AI 参考文档](https://docs.spring.io/spring-ai/reference/)。该文档包含更详细、面向开发者的说明，其中有概念概述、术语定义和可运行的代码示例。

> [!quote]- 英文原文
> For further API reference and developer documentation, see the [Spring AI reference documentation](https://docs.spring.io/spring-ai/reference/). That documentation contains more detailed, developer-targeted descriptions, with conceptual overviews, definitions of terms, and working code examples.

## 包（Packages）

| 包 | 说明 |
| --- | --- |
| [org.springframework.ai.anthropic](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/anthropic/package-summary.html) | 使用官方 [Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java) 集成 Anthropic 的 Claude 模型。 |
| [org.springframework.ai.anthropic.http.okhttp](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/anthropic/http/okhttp/package-summary.html) | Spring AI 定制的、由 OkHttp 支撑的 Anthropic Java SDK `HttpClient` 契约实现。 |
| [org.springframework.ai.anthropic.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/anthropic/metadata/package-summary.html) | Anthropic 聊天模型所用的元数据支持类。 |
| [org.springframework.ai.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/aot/package-summary.html) |  |
| [org.springframework.ai.audio.transcription](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/transcription/package-summary.html) |  |
| [org.springframework.ai.audio.transcription.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/transcription/observation/package-summary.html) | 提供用于观测音频转录数据的类。 |
| [org.springframework.ai.audio.tts](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/tts/package-summary.html) |  |
| [org.springframework.ai.audio.tts.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/tts/observation/package-summary.html) | 提供用于观测文本转语音数据的类。 |
| [org.springframework.ai.bedrock](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/package-summary.html) |  |
| [org.springframework.ai.bedrock.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/aot/package-summary.html) |  |
| [org.springframework.ai.bedrock.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/api/package-summary.html) |  |
| [org.springframework.ai.bedrock.cohere](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/cohere/package-summary.html) |  |
| [org.springframework.ai.bedrock.cohere.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/cohere/api/package-summary.html) |  |
| [org.springframework.ai.bedrock.converse](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/converse/package-summary.html) |  |
| [org.springframework.ai.bedrock.converse.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/converse/api/package-summary.html) |  |
| [org.springframework.ai.bedrock.titan](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/titan/package-summary.html) |  |
| [org.springframework.ai.bedrock.titan.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/titan/api/package-summary.html) |  |
| [org.springframework.ai.chat.cache.semantic](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/cache/semantic/package-summary.html) |  |
| [org.springframework.ai.chat.client](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/package-summary.html) | 聊天客户端 API。 |
| [org.springframework.ai.chat.client.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/package-summary.html) | 提供用于为聊天客户端配置 advisor 的类。 |
| [org.springframework.ai.chat.client.advisor.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/api/package-summary.html) | 提供聊天客户端 advisor 的 API。 |
| [org.springframework.ai.chat.client.advisor.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/observation/package-summary.html) | 提供聊天客户端 advisor 观测的 API。 |
| [org.springframework.ai.chat.client.advisor.toolsearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/toolsearch/package-summary.html) | Tool Search Tool Advisor 包，提供动态工具发现和搜索能力。 |
| [org.springframework.ai.chat.client.advisor.toolsearch.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/toolsearch/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.chat.client.advisor.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/vectorstore/package-summary.html) | Spring AI 聊天客户端 advisor 包。 |
| [org.springframework.ai.chat.client.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/observation/package-summary.html) | 提供用于观测聊天数据的类。 |
| [org.springframework.ai.chat.evaluation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/evaluation/package-summary.html) | `org.sf.ai.chat` 包表示 AI 生成模型领域中聊天模型的有界上下文。 |
| [org.springframework.ai.chat.memory](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/package-summary.html) |  |
| [org.springframework.ai.chat.memory.repository.cassandra](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/cassandra/package-summary.html) |  |
| [org.springframework.ai.chat.memory.repository.jdbc](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/jdbc/package-summary.html) |  |
| [org.springframework.ai.chat.memory.repository.jdbc.aot.hint](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/jdbc/aot/hint/package-summary.html) |  |
| [org.springframework.ai.chat.memory.repository.mongo](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/mongo/package-summary.html) |  |
| [org.springframework.ai.chat.memory.repository.neo4j](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/neo4j/package-summary.html) |  |
| [org.springframework.ai.chat.memory.repository.redis](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/redis/package-summary.html) |  |
| [org.springframework.ai.chat.messages](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/messages/package-summary.html) |  |
| [org.springframework.ai.chat.messages.part](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/messages/part/package-summary.html) | 聊天消息携带的有序、带类型的内容部分：文本、工具调用、工具结果、媒体，以及针对尚未建模的提供方块的不透明回退内容。 |
| [org.springframework.ai.chat.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/metadata/package-summary.html) |  |
| [org.springframework.ai.chat.model](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/model/package-summary.html) |  |
| [org.springframework.ai.chat.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/observation/package-summary.html) | 提供聊天观测的 API。 |
| [org.springframework.ai.chat.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/prompt/package-summary.html) |  |
| [org.springframework.ai.chroma.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chroma/vectorstore/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.chroma.vectorstore.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chroma/vectorstore/common/package-summary.html) |  |
| [org.springframework.ai.content](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/content/package-summary.html) | 核心观测抽象。 |
| [org.springframework.ai.converter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/converter/package-summary.html) | 提供用于将 AI 模型的文本输出转换为结构化 Java 类型的转换器。 |
| [org.springframework.ai.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/package-summary.html) | 提供决策模型 API：用概率作答的类型化问题。 |
| [org.springframework.ai.decision.answer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/answer/package-summary.html) | 提供决策模型给出的答案。 |
| [org.springframework.ai.decision.input](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/input/package-summary.html) | 提供决策模型所判断的输入。 |
| [org.springframework.ai.decision.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/observation/package-summary.html) | 提供用于观测决策模型交互的类。 |
| [org.springframework.ai.decision.question](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/question/package-summary.html) | 提供决策模型所回答的问题。 |
| [org.springframework.ai.deepseek](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/package-summary.html) |  |
| [org.springframework.ai.deepseek.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/aot/package-summary.html) |  |
| [org.springframework.ai.deepseek.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/api/package-summary.html) |  |
| [org.springframework.ai.deepseek.api.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/api/common/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.chroma](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/chroma/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.docker](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/docker/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.milvus](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/milvus/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.ollama](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/ollama/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.opensearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/opensearch/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.qdrant](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/qdrant/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.typesense](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/typesense/package-summary.html) |  |
| [org.springframework.ai.docker.compose.service.connection.weaviate](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/weaviate/package-summary.html) |  |
| [org.springframework.ai.document](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/document/package-summary.html) |  |
| [org.springframework.ai.document.id](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/document/id/package-summary.html) |  |
| [org.springframework.ai.elevenlabs](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/elevenlabs/package-summary.html) |  |
| [org.springframework.ai.elevenlabs.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/elevenlabs/aot/package-summary.html) |  |
| [org.springframework.ai.elevenlabs.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/elevenlabs/api/package-summary.html) |  |
| [org.springframework.ai.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/embedding/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.embedding.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/embedding/observation/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.evaluation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/evaluation/package-summary.html) |  |
| [org.springframework.ai.google.genai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/package-summary.html) |  |
| [org.springframework.ai.google.genai.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/aot/package-summary.html) |  |
| [org.springframework.ai.google.genai.cache](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/cache/package-summary.html) |  |
| [org.springframework.ai.google.genai.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/common/package-summary.html) |  |
| [org.springframework.ai.google.genai.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/decision/package-summary.html) | Google GenAI（Gemini）决策模型支持。 |
| [org.springframework.ai.google.genai.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/embedding/package-summary.html) |  |
| [org.springframework.ai.google.genai.image](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/image/package-summary.html) | 面向 Spring AI 的 Google GenAI 图像生成支持。 |
| [org.springframework.ai.google.genai.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/metadata/package-summary.html) |  |
| [org.springframework.ai.google.genai.schema](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/schema/package-summary.html) |  |
| [org.springframework.ai.google.genai.text](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/text/package-summary.html) |  |
| [org.springframework.ai.google.genai.transcription](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/transcription/package-summary.html) | Google GenAI（Gemini）音频转录模型支持。 |
| [org.springframework.ai.google.genai.tts](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/tts/package-summary.html) | 面向 Spring AI 的 Google GenAI Gemini-TTS 文本转语音支持。 |
| [org.springframework.ai.image](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/image/package-summary.html) |  |
| [org.springframework.ai.image.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/image/observation/package-summary.html) | 提供用于观测图像数据的类。 |
| [org.springframework.ai.mcp](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/package-summary.html) | Spring AI 中集成 Model Context Protocol（MCP）的核心支持。 |
| [org.springframework.ai.mcp.annotation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/package-summary.html) | 用于声明 MCP 能力（工具、提示词、资源、补全、日志、进度、采样、信息征询）和列表变更处理器的注解。 |
| [org.springframework.ai.mcp.annotation.adapter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/adapter/package-summary.html) | 将基于 MCP 注解的提供者桥接到 MCP SDK 传输层的适配器。 |
| [org.springframework.ai.mcp.annotation.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/common/package-summary.html) | 用于处理 MCP 注解元数据的通用工具。 |
| [org.springframework.ai.mcp.annotation.context](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/context/package-summary.html) | 用于 MCP 请求处理的请求上下文类型、规范（日志、进度、采样、信息征询）以及默认实现。 |
| [org.springframework.ai.mcp.annotation.method.changed.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/changed/prompt/package-summary.html) | 用于 MCP 提示词列表变更通知的方法回调与规范。 |
| [org.springframework.ai.mcp.annotation.method.changed.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/changed/resource/package-summary.html) | 用于 MCP 资源列表变更通知的方法回调与规范。 |
| [org.springframework.ai.mcp.annotation.method.changed.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/changed/tool/package-summary.html) | 用于 MCP 工具列表变更通知的方法回调与规范。 |
| [org.springframework.ai.mcp.annotation.method.complete](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/complete/package-summary.html) | 用于 MCP 补全（聊天）请求的方法回调，支持同步和异步。 |
| [org.springframework.ai.mcp.annotation.method.elicitation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/elicitation/package-summary.html) | 用于 MCP 信息征询（用户输入）请求的方法回调与规范。 |
| [org.springframework.ai.mcp.annotation.method.logging](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/logging/package-summary.html) | 用于 MCP 日志的方法回调与规范。 |
| [org.springframework.ai.mcp.annotation.method.progress](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/progress/package-summary.html) | 用于 MCP 进度报告的方法回调与规范。 |
| [org.springframework.ai.mcp.annotation.method.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/prompt/package-summary.html) | 用于 MCP 提示词模板请求的方法回调，支持同步和异步。 |
| [org.springframework.ai.mcp.annotation.method.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/resource/package-summary.html) | 用于 MCP 资源读取请求的方法回调与结果转换器。 |
| [org.springframework.ai.mcp.annotation.method.sampling](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/sampling/package-summary.html) | 用于 MCP 采样（创建消息）请求的方法回调。 |
| [org.springframework.ai.mcp.annotation.method.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/tool/package-summary.html) | 用于 MCP 工具调用（call_tool）的方法回调与实用工具。 |
| [org.springframework.ai.mcp.annotation.method.tool.utils](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/tool/utils/package-summary.html) | 用于 MCP 工具支持的实用工具，例如生成 JSON schema。 |
| [org.springframework.ai.mcp.annotation.provider.changed.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/changed/prompt/package-summary.html) | 向传输层暴露提示词列表变更处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.changed.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/changed/resource/package-summary.html) | 向传输层暴露资源列表变更处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.changed.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/changed/tool/package-summary.html) | 向传输层暴露工具列表变更处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.complete](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/complete/package-summary.html) | 向传输层暴露补全（聊天）处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.elicitation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/elicitation/package-summary.html) | 向传输层暴露信息征询处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.logging](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/logging/package-summary.html) | 向传输层暴露日志处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.progress](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/progress/package-summary.html) | 向传输层暴露进度处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/prompt/package-summary.html) | 向传输层暴露提示词模板处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/resource/package-summary.html) | 向传输层暴露资源读取处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.sampling](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/sampling/package-summary.html) | 向传输层暴露采样（创建消息）处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.provider.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/tool/package-summary.html) | 向传输层暴露工具（call_tool）处理器的 MCP 提供者。 |
| [org.springframework.ai.mcp.annotation.spring](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/spring/package-summary.html) |  |
| [org.springframework.ai.mcp.annotation.spring.scan](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/spring/scan/package-summary.html) |  |
| [org.springframework.ai.mcp.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/aot/package-summary.html) |  |
| [org.springframework.ai.mcp.client.common.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.mcp.client.common.autoconfigure.annotations](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/annotations/package-summary.html) |  |
| [org.springframework.ai.mcp.client.common.autoconfigure.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/aot/package-summary.html) |  |
| [org.springframework.ai.mcp.client.common.autoconfigure.configurer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/configurer/package-summary.html) |  |
| [org.springframework.ai.mcp.client.common.autoconfigure.properties](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/properties/package-summary.html) |  |
| [org.springframework.ai.mcp.client.httpclient.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/httpclient/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.mcp.client.httpclient.autoconfigure.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/httpclient/autoconfigure/aot/package-summary.html) |  |
| [org.springframework.ai.mcp.client.webflux.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/webflux/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.mcp.client.webflux.autoconfigure.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/webflux/autoconfigure/aot/package-summary.html) |  |
| [org.springframework.ai.mcp.client.webflux.transport](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/webflux/transport/package-summary.html) |  |
| [org.springframework.ai.mcp.customizer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/customizer/package-summary.html) |  |
| [org.springframework.ai.mcp.modern](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/modern/package-summary.html) | 对实现 2026-07-28（“modern”）规范修订版的 MCP 服务器的支持，构建在 MCP Java SDK 的 `io.modelcontextprotocol.modern` 服务器 API 之上。 |
| [org.springframework.ai.mcp.modern.client](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/modern/client/package-summary.html) | 对 MCP 2026-07-28（“modern”）协议修订版的客户端支持，构建在 MCP Java SDK 的 `io.modelcontextprotocol.modern.client` 包之上。 |
| [org.springframework.ai.mcp.server.common.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/common/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.mcp.server.common.autoconfigure.annotations](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/common/autoconfigure/annotations/package-summary.html) |  |
| [org.springframework.ai.mcp.server.common.autoconfigure.properties](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/common/autoconfigure/properties/package-summary.html) |  |
| [org.springframework.ai.mcp.server.webflux.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webflux/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.mcp.server.webflux.transport](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webflux/transport/package-summary.html) |  |
| [org.springframework.ai.mcp.server.webflux.transport.modern](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webflux/transport/modern/package-summary.html) | 由 `io.modelcontextprotocol.modern.server.McpServer` 提供服务的无状态 MCP 修订版的 WebFlux 服务器传输。 |
| [org.springframework.ai.mcp.server.webmvc.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webmvc/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.mcp.server.webmvc.transport](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webmvc/transport/package-summary.html) |  |
| [org.springframework.ai.mistralai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/package-summary.html) |  |
| [org.springframework.ai.mistralai.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/aot/package-summary.html) |  |
| [org.springframework.ai.mistralai.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/api/package-summary.html) |  |
| [org.springframework.ai.mistralai.moderation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/moderation/package-summary.html) |  |
| [org.springframework.ai.mistralai.ocr](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/ocr/package-summary.html) |  |
| [org.springframework.ai.model](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/package-summary.html) | 为旨在与各种 AI 模型交互的通用 API 提供一组接口和类。 |
| [org.springframework.ai.model.anthropic.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/anthropic/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.audio.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/audio/observation/autoconfigure/package-summary.html) | 文本转语音和转录模型观测的自动配置。 |
| [org.springframework.ai.model.bedrock.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.bedrock.cohere.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/cohere/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.bedrock.converse.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/converse/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.bedrock.titan.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/titan/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.client.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/client/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.memory.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.memory.redis.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/redis/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.memory.repository.cassandra.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/cassandra/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.memory.repository.jdbc.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/jdbc/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.memory.repository.mongo.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/mongo/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.memory.repository.neo4j.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/neo4j/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.memory.repository.redis.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/redis/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.chat.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/observation/autoconfigure/package-summary.html) | 聊天观测的自动配置。 |
| [org.springframework.ai.model.decision.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/decision/observation/autoconfigure/package-summary.html) | 决策模型观测的自动配置。 |
| [org.springframework.ai.model.deepseek.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/deepseek/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.elevenlabs.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/elevenlabs/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.embedding.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/embedding/observation/autoconfigure/package-summary.html) | 嵌入观测的自动配置。 |
| [org.springframework.ai.model.google.genai.autoconfigure.chat](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/chat/package-summary.html) |  |
| [org.springframework.ai.model.google.genai.autoconfigure.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/decision/package-summary.html) | Google GenAI 决策模型的自动配置。 |
| [org.springframework.ai.model.google.genai.autoconfigure.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/embedding/package-summary.html) |  |
| [org.springframework.ai.model.google.genai.autoconfigure.image](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/image/package-summary.html) | Google GenAI 图像生成的自动配置。 |
| [org.springframework.ai.model.google.genai.autoconfigure.transcription](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/transcription/package-summary.html) | Google GenAI 音频转录的自动配置。 |
| [org.springframework.ai.model.google.genai.autoconfigure.tts](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/tts/package-summary.html) | Google GenAI Gemini-TTS 文本转语音的自动配置。 |
| [org.springframework.ai.model.image.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/image/observation/autoconfigure/package-summary.html) | 图像观测的自动配置。 |
| [org.springframework.ai.model.mistralai.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/mistralai/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/observation/package-summary.html) | 提供用于观测模型数据的类。 |
| [org.springframework.ai.model.ollama.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/ollama/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.openai.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/openai/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.postgresml.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/postgresml/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.session.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/session/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.session.jdbc.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/session/jdbc/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.stabilityai.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/stabilityai/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.systemone.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/systemone/autoconfigure/package-summary.html) | System One 决策模型的自动配置。 |
| [org.springframework.ai.model.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/tool/package-summary.html) |  |
| [org.springframework.ai.model.tool.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/tool/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.tool.internal](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/tool/internal/package-summary.html) |  |
| [org.springframework.ai.model.transformer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/transformer/package-summary.html) |  |
| [org.springframework.ai.model.transformers.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/transformers/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.model.vertexai.autoconfigure.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/vertexai/autoconfigure/embedding/package-summary.html) |  |
| [org.springframework.ai.moderation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/moderation/package-summary.html) |  |
| [org.springframework.ai.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/observation/package-summary.html) | 核心观测抽象。 |
| [org.springframework.ai.observation.conventions](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/observation/conventions/package-summary.html) | 基于观测的 AI 的约定。 |
| [org.springframework.ai.ollama](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/package-summary.html) |  |
| [org.springframework.ai.ollama.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/aot/package-summary.html) |  |
| [org.springframework.ai.ollama.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/api/package-summary.html) |  |
| [org.springframework.ai.ollama.api.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/api/common/package-summary.html) |  |
| [org.springframework.ai.ollama.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/decision/package-summary.html) |  |
| [org.springframework.ai.ollama.management](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/management/package-summary.html) | 对 Ollama 的管理支持。 |
| [org.springframework.ai.openai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/package-summary.html) |  |
| [org.springframework.ai.openai.http.okhttp](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/http/okhttp/package-summary.html) | Spring AI 定制的、由 OkHttp 支撑的 OpenAi Java SDK `HttpClient` 契约实现。 |
| [org.springframework.ai.openai.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/metadata/package-summary.html) |  |
| [org.springframework.ai.openai.responses](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/responses/package-summary.html) |  |
| [org.springframework.ai.openai.setup](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/setup/package-summary.html) |  |
| [org.springframework.ai.postgresml](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/postgresml/package-summary.html) |  |
| [org.springframework.ai.rag](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/package-summary.html) | 此包包含支持检索增强生成流程的核心接口和类。 |
| [org.springframework.ai.rag.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/advisor/package-summary.html) |  |
| [org.springframework.ai.rag.generation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/generation/package-summary.html) | RAG 模块：生成。 |
| [org.springframework.ai.rag.generation.augmentation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/generation/augmentation/package-summary.html) | RAG 子模块：查询增强。 |
| [org.springframework.ai.rag.postretrieval](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/postretrieval/package-summary.html) | RAG 模块：检索后处理。 |
| [org.springframework.ai.rag.postretrieval.document](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/postretrieval/document/package-summary.html) |  |
| [org.springframework.ai.rag.preretrieval](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/preretrieval/package-summary.html) | RAG 模块：检索前处理。 |
| [org.springframework.ai.rag.preretrieval.query.expansion](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/preretrieval/query/expansion/package-summary.html) | RAG 子模块：查询扩展。 |
| [org.springframework.ai.rag.preretrieval.query.transformation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/preretrieval/query/transformation/package-summary.html) | RAG 子模块：查询转换。 |
| [org.springframework.ai.rag.retrieval.join](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/retrieval/join/package-summary.html) | RAG 子模块：文档连接。 |
| [org.springframework.ai.rag.retrieval.search](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/retrieval/search/package-summary.html) | RAG 子模块：文档搜索。 |
| [org.springframework.ai.rag.util](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/util/package-summary.html) |  |
| [org.springframework.ai.reader](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/package-summary.html) |  |
| [org.springframework.ai.reader.jsoup](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/jsoup/package-summary.html) |  |
| [org.springframework.ai.reader.jsoup.config](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/jsoup/config/package-summary.html) |  |
| [org.springframework.ai.reader.markdown](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/markdown/package-summary.html) |  |
| [org.springframework.ai.reader.markdown.config](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/markdown/config/package-summary.html) |  |
| [org.springframework.ai.reader.pdf](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/package-summary.html) |  |
| [org.springframework.ai.reader.pdf.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/aot/package-summary.html) |  |
| [org.springframework.ai.reader.pdf.config](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/config/package-summary.html) |  |
| [org.springframework.ai.reader.pdf.layout](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/layout/package-summary.html) |  |
| [org.springframework.ai.reader.tika](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/tika/package-summary.html) |  |
| [org.springframework.ai.retry](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/retry/package-summary.html) |  |
| [org.springframework.ai.retry.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/retry/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.session](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/package-summary.html) |  |
| [org.springframework.ai.session.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/advisor/package-summary.html) |  |
| [org.springframework.ai.session.compaction](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/compaction/package-summary.html) |  |
| [org.springframework.ai.session.jdbc](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/jdbc/package-summary.html) | 基于 JDBC 的 [`SessionRepository`](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/SessionRepository.html) 实现。 |
| [org.springframework.ai.session.jdbc.aot.hint](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/jdbc/aot/hint/package-summary.html) |  |
| [org.springframework.ai.session.support](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/support/package-summary.html) | 用于 [`SessionRepository`](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/SessionRepository.html) 实现的辅助工具。 |
| [org.springframework.ai.session.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/tool/package-summary.html) | 模型可以调用以读取会话的工具。 |
| [org.springframework.ai.stabilityai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/stabilityai/package-summary.html) |  |
| [org.springframework.ai.stabilityai.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/stabilityai/api/package-summary.html) |  |
| [org.springframework.ai.support](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/support/package-summary.html) |  |
| [org.springframework.ai.systemone](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/package-summary.html) | 提供 Spring AI `DecisionModel` API 的 System One 实现，其中 `/v1/systemone` 协议的客户端位于 `api` 包中。 |
| [org.springframework.ai.systemone.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/aot/package-summary.html) | System One 决策模型的原生镜像支持。 |
| [org.springframework.ai.systemone.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/package-summary.html) | System One HTTP API 的客户端：传输、默认值和重试。 |
| [org.springframework.ai.systemone.api.exception](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/exception/package-summary.html) | System One 客户端抛出的异常。 |
| [org.springframework.ai.systemone.api.question](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/question/package-summary.html) | System One 请求的问题类型。 |
| [org.springframework.ai.systemone.api.response](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/response/package-summary.html) | System One 响应的答案类型。 |
| [org.springframework.ai.template](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/template/package-summary.html) |  |
| [org.springframework.ai.template.st](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/template/st/package-summary.html) |  |
| [org.springframework.ai.test](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/package-summary.html) |  |
| [org.springframework.ai.test.chat.client.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/chat/client/advisor/package-summary.html) | 用于 ChatClient advisor 集成测试的测试支持类。 |
| [org.springframework.ai.test.options](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/options/package-summary.html) |  |
| [org.springframework.ai.test.session](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/session/package-summary.html) | [`SessionRepository`](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/SessionRepository.html) 实现的契约测试。 |
| [org.springframework.ai.test.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/vectorstore/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.chroma](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/chroma/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.docker](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/docker/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.milvus](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/milvus/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.ollama](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/ollama/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.opensearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/opensearch/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.qdrant](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/qdrant/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.typesense](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/typesense/package-summary.html) |  |
| [org.springframework.ai.testcontainers.service.connection.weaviate](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/weaviate/package-summary.html) |  |
| [org.springframework.ai.tokenizer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tokenizer/package-summary.html) |  |
| [org.springframework.ai.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/package-summary.html) |  |
| [org.springframework.ai.tool.annotation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/annotation/package-summary.html) |  |
| [org.springframework.ai.tool.augment](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/augment/package-summary.html) |  |
| [org.springframework.ai.tool.definition](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/definition/package-summary.html) |  |
| [org.springframework.ai.tool.execution](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/execution/package-summary.html) |  |
| [org.springframework.ai.tool.function](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/function/package-summary.html) |  |
| [org.springframework.ai.tool.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/metadata/package-summary.html) |  |
| [org.springframework.ai.tool.method](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/method/package-summary.html) |  |
| [org.springframework.ai.tool.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/observation/package-summary.html) | 提供聊天客户端 advisor 观测的 API。 |
| [org.springframework.ai.tool.resolution](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/resolution/package-summary.html) |  |
| [org.springframework.ai.tool.support](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/support/package-summary.html) |  |
| [org.springframework.ai.tool.toolsearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/package-summary.html) | Tool Search Tool API：用于动态工具发现的核心接口与模型类型。 |
| [org.springframework.ai.tool.toolsearch.eviction](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/eviction/package-summary.html) |  |
| [org.springframework.ai.tool.toolsearch.index.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/decision/package-summary.html) |  |
| [org.springframework.ai.tool.toolsearch.index.lucene](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/lucene/package-summary.html) |  |
| [org.springframework.ai.tool.toolsearch.index.regex](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/regex/package-summary.html) |  |
| [org.springframework.ai.tool.toolsearch.index.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/vectorstore/package-summary.html) |  |
| [org.springframework.ai.transformer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/transformer/package-summary.html) |  |
| [org.springframework.ai.transformer.splitter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/transformer/splitter/package-summary.html) |  |
| [org.springframework.ai.transformers](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/transformers/package-summary.html) |  |
| [org.springframework.ai.util](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/util/package-summary.html) |  |
| [org.springframework.ai.util.json](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/util/json/package-summary.html) |  |
| [org.springframework.ai.util.json.schema](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/util/json/schema/package-summary.html) |  |
| [org.springframework.ai.utils](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/utils/package-summary.html) |  |
| [org.springframework.ai.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/package-summary.html) | 提供在 Spring AI 中使用向量数据库的接口和实现。 |
| [org.springframework.ai.vectorstore.azure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/azure/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.azure.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/azure/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.bedrockknowledgebase](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/bedrockknowledgebase/package-summary.html) | 提供 Amazon Bedrock Knowledge Base 向量存储实现。 |
| [org.springframework.ai.vectorstore.bedrockknowledgebase.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/bedrockknowledgebase/autoconfigure/package-summary.html) | Amazon Bedrock Knowledge Base VectorStore 的自动配置。 |
| [org.springframework.ai.vectorstore.cassandra](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/cassandra/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.cassandra.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/cassandra/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.chroma.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/chroma/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.coherence](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/coherence/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.couchbase](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/couchbase/package-summary.html) |  |
| [org.springframework.ai.vectorstore.couchbase.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/couchbase/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.elasticsearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/elasticsearch/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.elasticsearch.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/elasticsearch/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.filter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/filter/package-summary.html) |  |
| [org.springframework.ai.vectorstore.filter.antlr4](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/filter/antlr4/package-summary.html) |  |
| [org.springframework.ai.vectorstore.filter.converter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/filter/converter/package-summary.html) |  |
| [org.springframework.ai.vectorstore.gemfire](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/gemfire/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.gemfire.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/gemfire/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.mariadb](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mariadb/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.mariadb.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mariadb/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.milvus](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/milvus/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.milvus.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/milvus/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.mongodb.atlas](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mongodb/atlas/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.mongodb.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mongodb/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.neo4j](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/neo4j/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.neo4j.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/neo4j/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.neo4j.filter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/neo4j/filter/package-summary.html) |  |
| [org.springframework.ai.vectorstore.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/observation/package-summary.html) | 提供用于观测和存储向量数据的类。 |
| [org.springframework.ai.vectorstore.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/observation/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.opensearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/opensearch/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.opensearch.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/opensearch/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.oracle](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/oracle/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.oracle.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/oracle/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.pgvector](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pgvector/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.pgvector.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pgvector/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.pinecone](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pinecone/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.pinecone.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pinecone/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.properties](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/properties/package-summary.html) |  |
| [org.springframework.ai.vectorstore.qdrant](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/qdrant/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.qdrant.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/qdrant/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.redis](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.redis.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/autoconfigure/package-summary.html) | Redis Vector Store 的自动配置。 |
| [org.springframework.ai.vectorstore.redis.cache.semantic](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/cache/semantic/package-summary.html) |  |
| [org.springframework.ai.vectorstore.redis.cache.semantic.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/cache/semantic/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.s3](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/s3/package-summary.html) | 面向 Spring AI 的 S3 Vector Store 实现。 |
| [org.springframework.ai.vectorstore.s3.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/s3/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.typesense](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/typesense/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.typesense.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/typesense/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vectorstore.weaviate](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/weaviate/package-summary.html) | 提供嵌入观测所用的 API。 |
| [org.springframework.ai.vectorstore.weaviate.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/weaviate/autoconfigure/package-summary.html) |  |
| [org.springframework.ai.vertexai.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vertexai/embedding/package-summary.html) |  |
| [org.springframework.ai.vertexai.embedding.multimodal](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vertexai/embedding/multimodal/package-summary.html) |  |
| [org.springframework.ai.vertexai.embedding.text](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vertexai/embedding/text/package-summary.html) |  |
| [org.springframework.ai.writer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/writer/package-summary.html) |  |

> [!quote]- 英文原文
> | Package | Description |
> | --- | --- |
> | [org.springframework.ai.anthropic](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/anthropic/package-summary.html) | Spring AI integration with Anthropic's Claude models using the official [Anthropic Java SDK](https://github.com/anthropics/anthropic-sdk-java). |
> | [org.springframework.ai.anthropic.http.okhttp](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/anthropic/http/okhttp/package-summary.html) | Spring AI's customized OkHttp-backed implementation of the Anthropic Java SDK's `HttpClient` contract. |
> | [org.springframework.ai.anthropic.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/anthropic/metadata/package-summary.html) | Metadata support classes for the Anthropic chat model. |
> | [org.springframework.ai.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/aot/package-summary.html) |  |
> | [org.springframework.ai.audio.transcription](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/transcription/package-summary.html) |  |
> | [org.springframework.ai.audio.transcription.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/transcription/observation/package-summary.html) | Provides classes for observing audio transcription data. |
> | [org.springframework.ai.audio.tts](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/tts/package-summary.html) |  |
> | [org.springframework.ai.audio.tts.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/audio/tts/observation/package-summary.html) | Provides classes for observing text-to-speech data. |
> | [org.springframework.ai.bedrock](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/package-summary.html) |  |
> | [org.springframework.ai.bedrock.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/aot/package-summary.html) |  |
> | [org.springframework.ai.bedrock.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/api/package-summary.html) |  |
> | [org.springframework.ai.bedrock.cohere](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/cohere/package-summary.html) |  |
> | [org.springframework.ai.bedrock.cohere.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/cohere/api/package-summary.html) |  |
> | [org.springframework.ai.bedrock.converse](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/converse/package-summary.html) |  |
> | [org.springframework.ai.bedrock.converse.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/converse/api/package-summary.html) |  |
> | [org.springframework.ai.bedrock.titan](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/titan/package-summary.html) |  |
> | [org.springframework.ai.bedrock.titan.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/bedrock/titan/api/package-summary.html) |  |
> | [org.springframework.ai.chat.cache.semantic](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/cache/semantic/package-summary.html) |  |
> | [org.springframework.ai.chat.client](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/package-summary.html) | Chat client API. |
> | [org.springframework.ai.chat.client.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/package-summary.html) | Provides classes for advising chat clients. |
> | [org.springframework.ai.chat.client.advisor.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/api/package-summary.html) | Provides the API for chat client advisors. |
> | [org.springframework.ai.chat.client.advisor.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/observation/package-summary.html) | Provides the API for chat client advisors observations. |
> | [org.springframework.ai.chat.client.advisor.toolsearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/toolsearch/package-summary.html) | Tool Search Tool Advisor package for dynamic tool discovery and search capabilities. |
> | [org.springframework.ai.chat.client.advisor.toolsearch.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/toolsearch/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.chat.client.advisor.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/advisor/vectorstore/package-summary.html) | Spring AI chat client advisors package. |
> | [org.springframework.ai.chat.client.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/client/observation/package-summary.html) | Provides classes for observing chat data. |
> | [org.springframework.ai.chat.evaluation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/evaluation/package-summary.html) | The org.sf.ai.chat package represents the bounded context for the Chat Model within the AI generative model domain. |
> | [org.springframework.ai.chat.memory](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/package-summary.html) |  |
> | [org.springframework.ai.chat.memory.repository.cassandra](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/cassandra/package-summary.html) |  |
> | [org.springframework.ai.chat.memory.repository.jdbc](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/jdbc/package-summary.html) |  |
> | [org.springframework.ai.chat.memory.repository.jdbc.aot.hint](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/jdbc/aot/hint/package-summary.html) |  |
> | [org.springframework.ai.chat.memory.repository.mongo](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/mongo/package-summary.html) |  |
> | [org.springframework.ai.chat.memory.repository.neo4j](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/neo4j/package-summary.html) |  |
> | [org.springframework.ai.chat.memory.repository.redis](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/memory/repository/redis/package-summary.html) |  |
> | [org.springframework.ai.chat.messages](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/messages/package-summary.html) |  |
> | [org.springframework.ai.chat.messages.part](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/messages/part/package-summary.html) | Ordered, typed content parts carried by chat messages: text, tool calls, tool results, media and an opaque fallback for provider blocks that are not modeled yet. |
> | [org.springframework.ai.chat.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/metadata/package-summary.html) |  |
> | [org.springframework.ai.chat.model](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/model/package-summary.html) |  |
> | [org.springframework.ai.chat.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/observation/package-summary.html) | Provides the API for chat observations. |
> | [org.springframework.ai.chat.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chat/prompt/package-summary.html) |  |
> | [org.springframework.ai.chroma.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chroma/vectorstore/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.chroma.vectorstore.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/chroma/vectorstore/common/package-summary.html) |  |
> | [org.springframework.ai.content](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/content/package-summary.html) | Core observation abstractions. |
> | [org.springframework.ai.converter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/converter/package-summary.html) | Provides converters for transforming AI model text outputs into structured Java types. |
> | [org.springframework.ai.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/package-summary.html) | Provides the decision model API: typed questions answered with probabilities. |
> | [org.springframework.ai.decision.answer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/answer/package-summary.html) | Provides the answers a decision model gives. |
> | [org.springframework.ai.decision.input](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/input/package-summary.html) | Provides the inputs a decision model decides about. |
> | [org.springframework.ai.decision.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/observation/package-summary.html) | Provides classes for observing decision model exchanges. |
> | [org.springframework.ai.decision.question](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/decision/question/package-summary.html) | Provides the questions a decision model answers. |
> | [org.springframework.ai.deepseek](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/package-summary.html) |  |
> | [org.springframework.ai.deepseek.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/aot/package-summary.html) |  |
> | [org.springframework.ai.deepseek.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/api/package-summary.html) |  |
> | [org.springframework.ai.deepseek.api.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/deepseek/api/common/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.chroma](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/chroma/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.docker](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/docker/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.milvus](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/milvus/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.ollama](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/ollama/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.opensearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/opensearch/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.qdrant](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/qdrant/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.typesense](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/typesense/package-summary.html) |  |
> | [org.springframework.ai.docker.compose.service.connection.weaviate](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/docker/compose/service/connection/weaviate/package-summary.html) |  |
> | [org.springframework.ai.document](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/document/package-summary.html) |  |
> | [org.springframework.ai.document.id](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/document/id/package-summary.html) |  |
> | [org.springframework.ai.elevenlabs](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/elevenlabs/package-summary.html) |  |
> | [org.springframework.ai.elevenlabs.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/elevenlabs/aot/package-summary.html) |  |
> | [org.springframework.ai.elevenlabs.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/elevenlabs/api/package-summary.html) |  |
> | [org.springframework.ai.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/embedding/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.embedding.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/embedding/observation/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.evaluation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/evaluation/package-summary.html) |  |
> | [org.springframework.ai.google.genai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/package-summary.html) |  |
> | [org.springframework.ai.google.genai.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/aot/package-summary.html) |  |
> | [org.springframework.ai.google.genai.cache](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/cache/package-summary.html) |  |
> | [org.springframework.ai.google.genai.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/common/package-summary.html) |  |
> | [org.springframework.ai.google.genai.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/decision/package-summary.html) | Google GenAI (Gemini) decision model support. |
> | [org.springframework.ai.google.genai.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/embedding/package-summary.html) |  |
> | [org.springframework.ai.google.genai.image](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/image/package-summary.html) | Google GenAI image generation support for Spring AI. |
> | [org.springframework.ai.google.genai.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/metadata/package-summary.html) |  |
> | [org.springframework.ai.google.genai.schema](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/schema/package-summary.html) |  |
> | [org.springframework.ai.google.genai.text](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/text/package-summary.html) |  |
> | [org.springframework.ai.google.genai.transcription](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/transcription/package-summary.html) | Google GenAI (Gemini) audio transcription model support. |
> | [org.springframework.ai.google.genai.tts](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/google/genai/tts/package-summary.html) | Google GenAI Gemini-TTS text-to-speech support for Spring AI. |
> | [org.springframework.ai.image](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/image/package-summary.html) |  |
> | [org.springframework.ai.image.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/image/observation/package-summary.html) | Provides classes for observing image data. |
> | [org.springframework.ai.mcp](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/package-summary.html) | Core support for Model Context Protocol (MCP) integration in Spring AI. |
> | [org.springframework.ai.mcp.annotation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/package-summary.html) | Annotations for declaring MCP capabilities (tools, prompts, resources, completion, logging, progress, sampling, elicitation) and list-changed handlers. |
> | [org.springframework.ai.mcp.annotation.adapter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/adapter/package-summary.html) | Adapters that bridge MCP annotation-based providers to the MCP SDK transport layer. |
> | [org.springframework.ai.mcp.annotation.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/common/package-summary.html) | Common utilities for working with MCP annotation metadata. |
> | [org.springframework.ai.mcp.annotation.context](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/context/package-summary.html) | Request context types, specifications (logging, progress, sampling, elicitation), and default implementations for MCP request handling. |
> | [org.springframework.ai.mcp.annotation.method.changed.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/changed/prompt/package-summary.html) | Method callbacks and specifications for MCP prompt list changed notifications. |
> | [org.springframework.ai.mcp.annotation.method.changed.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/changed/resource/package-summary.html) | Method callbacks and specifications for MCP resource list changed notifications. |
> | [org.springframework.ai.mcp.annotation.method.changed.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/changed/tool/package-summary.html) | Method callbacks and specifications for MCP tool list changed notifications. |
> | [org.springframework.ai.mcp.annotation.method.complete](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/complete/package-summary.html) | Method callbacks for MCP completion (chat) requests, sync and async. |
> | [org.springframework.ai.mcp.annotation.method.elicitation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/elicitation/package-summary.html) | Method callbacks and specifications for MCP elicitation (user input) requests. |
> | [org.springframework.ai.mcp.annotation.method.logging](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/logging/package-summary.html) | Method callbacks and specifications for MCP logging. |
> | [org.springframework.ai.mcp.annotation.method.progress](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/progress/package-summary.html) | Method callbacks and specifications for MCP progress reporting. |
> | [org.springframework.ai.mcp.annotation.method.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/prompt/package-summary.html) | Method callbacks for MCP prompt template requests, sync and async. |
> | [org.springframework.ai.mcp.annotation.method.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/resource/package-summary.html) | Method callbacks and result converters for MCP resource read requests. |
> | [org.springframework.ai.mcp.annotation.method.sampling](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/sampling/package-summary.html) | Method callbacks for MCP sampling (create message) requests. |
> | [org.springframework.ai.mcp.annotation.method.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/tool/package-summary.html) | Method callbacks and utilities for MCP tool invocation (call_tool). |
> | [org.springframework.ai.mcp.annotation.method.tool.utils](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/method/tool/utils/package-summary.html) | Utilities for MCP tool support, such as JSON schema generation. |
> | [org.springframework.ai.mcp.annotation.provider.changed.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/changed/prompt/package-summary.html) | MCP providers that expose prompt list changed handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.changed.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/changed/resource/package-summary.html) | MCP providers that expose resource list changed handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.changed.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/changed/tool/package-summary.html) | MCP providers that expose tool list changed handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.complete](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/complete/package-summary.html) | MCP providers that expose completion (chat) handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.elicitation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/elicitation/package-summary.html) | MCP providers that expose elicitation handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.logging](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/logging/package-summary.html) | MCP providers that expose logging handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.progress](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/progress/package-summary.html) | MCP providers that expose progress handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.prompt](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/prompt/package-summary.html) | MCP providers that expose prompt template handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.resource](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/resource/package-summary.html) | MCP providers that expose resource read handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.sampling](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/sampling/package-summary.html) | MCP providers that expose sampling (create message) handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.provider.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/provider/tool/package-summary.html) | MCP providers that expose tool (call_tool) handlers to the transport layer. |
> | [org.springframework.ai.mcp.annotation.spring](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/spring/package-summary.html) |  |
> | [org.springframework.ai.mcp.annotation.spring.scan](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/annotation/spring/scan/package-summary.html) |  |
> | [org.springframework.ai.mcp.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/aot/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.common.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.common.autoconfigure.annotations](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/annotations/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.common.autoconfigure.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/aot/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.common.autoconfigure.configurer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/configurer/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.common.autoconfigure.properties](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/common/autoconfigure/properties/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.httpclient.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/httpclient/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.httpclient.autoconfigure.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/httpclient/autoconfigure/aot/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.webflux.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/webflux/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.webflux.autoconfigure.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/webflux/autoconfigure/aot/package-summary.html) |  |
> | [org.springframework.ai.mcp.client.webflux.transport](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/client/webflux/transport/package-summary.html) |  |
> | [org.springframework.ai.mcp.customizer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/customizer/package-summary.html) |  |
> | [org.springframework.ai.mcp.modern](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/modern/package-summary.html) | Support for MCP servers implementing the 2026-07-28 ("modern") specification revision, built on the `io.modelcontextprotocol.modern` server API of the MCP Java SDK. |
> | [org.springframework.ai.mcp.modern.client](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/modern/client/package-summary.html) | Client-side support for the MCP 2026-07-28 ("modern") protocol revision, built on the MCP Java SDK's `io.modelcontextprotocol.modern.client` package. |
> | [org.springframework.ai.mcp.server.common.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/common/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.mcp.server.common.autoconfigure.annotations](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/common/autoconfigure/annotations/package-summary.html) |  |
> | [org.springframework.ai.mcp.server.common.autoconfigure.properties](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/common/autoconfigure/properties/package-summary.html) |  |
> | [org.springframework.ai.mcp.server.webflux.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webflux/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.mcp.server.webflux.transport](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webflux/transport/package-summary.html) |  |
> | [org.springframework.ai.mcp.server.webflux.transport.modern](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webflux/transport/modern/package-summary.html) | WebFlux server transport for the stateless MCP revision served by `io.modelcontextprotocol.modern.server.McpServer`. |
> | [org.springframework.ai.mcp.server.webmvc.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webmvc/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.mcp.server.webmvc.transport](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mcp/server/webmvc/transport/package-summary.html) |  |
> | [org.springframework.ai.mistralai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/package-summary.html) |  |
> | [org.springframework.ai.mistralai.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/aot/package-summary.html) |  |
> | [org.springframework.ai.mistralai.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/api/package-summary.html) |  |
> | [org.springframework.ai.mistralai.moderation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/moderation/package-summary.html) |  |
> | [org.springframework.ai.mistralai.ocr](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/mistralai/ocr/package-summary.html) |  |
> | [org.springframework.ai.model](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/package-summary.html) | Provides a set of interfaces and classes for a generic API designed to interact with various AI models. |
> | [org.springframework.ai.model.anthropic.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/anthropic/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.audio.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/audio/observation/autoconfigure/package-summary.html) | Auto-configuration for text-to-speech and transcription model observations. |
> | [org.springframework.ai.model.bedrock.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.bedrock.cohere.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/cohere/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.bedrock.converse.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/converse/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.bedrock.titan.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/bedrock/titan/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.client.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/client/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.memory.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.memory.redis.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/redis/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.memory.repository.cassandra.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/cassandra/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.memory.repository.jdbc.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/jdbc/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.memory.repository.mongo.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/mongo/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.memory.repository.neo4j.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/neo4j/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.memory.repository.redis.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/memory/repository/redis/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.chat.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/chat/observation/autoconfigure/package-summary.html) | Auto-configuration for chat observation. |
> | [org.springframework.ai.model.decision.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/decision/observation/autoconfigure/package-summary.html) | Auto-configuration for decision model observation. |
> | [org.springframework.ai.model.deepseek.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/deepseek/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.elevenlabs.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/elevenlabs/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.embedding.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/embedding/observation/autoconfigure/package-summary.html) | Auto-configuration for embedding observation. |
> | [org.springframework.ai.model.google.genai.autoconfigure.chat](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/chat/package-summary.html) |  |
> | [org.springframework.ai.model.google.genai.autoconfigure.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/decision/package-summary.html) | Auto-configuration for Google GenAI decision models. |
> | [org.springframework.ai.model.google.genai.autoconfigure.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/embedding/package-summary.html) |  |
> | [org.springframework.ai.model.google.genai.autoconfigure.image](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/image/package-summary.html) | Auto-configuration for Google GenAI image generation. |
> | [org.springframework.ai.model.google.genai.autoconfigure.transcription](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/transcription/package-summary.html) | Auto-configuration for Google GenAI audio transcription. |
> | [org.springframework.ai.model.google.genai.autoconfigure.tts](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/google/genai/autoconfigure/tts/package-summary.html) | Auto-configuration for Google GenAI Gemini-TTS text-to-speech. |
> | [org.springframework.ai.model.image.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/image/observation/autoconfigure/package-summary.html) | Auto-configuration for image observation. |
> | [org.springframework.ai.model.mistralai.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/mistralai/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/observation/package-summary.html) | Provides classes for observing model data. |
> | [org.springframework.ai.model.ollama.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/ollama/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.openai.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/openai/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.postgresml.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/postgresml/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.session.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/session/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.session.jdbc.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/session/jdbc/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.stabilityai.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/stabilityai/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.systemone.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/systemone/autoconfigure/package-summary.html) | Auto-configuration for the System One decision model. |
> | [org.springframework.ai.model.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/tool/package-summary.html) |  |
> | [org.springframework.ai.model.tool.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/tool/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.tool.internal](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/tool/internal/package-summary.html) |  |
> | [org.springframework.ai.model.transformer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/transformer/package-summary.html) |  |
> | [org.springframework.ai.model.transformers.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/transformers/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.model.vertexai.autoconfigure.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/model/vertexai/autoconfigure/embedding/package-summary.html) |  |
> | [org.springframework.ai.moderation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/moderation/package-summary.html) |  |
> | [org.springframework.ai.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/observation/package-summary.html) | Core observation abstractions. |
> | [org.springframework.ai.observation.conventions](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/observation/conventions/package-summary.html) | Conventions for observation-based AI. |
> | [org.springframework.ai.ollama](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/package-summary.html) |  |
> | [org.springframework.ai.ollama.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/aot/package-summary.html) |  |
> | [org.springframework.ai.ollama.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/api/package-summary.html) |  |
> | [org.springframework.ai.ollama.api.common](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/api/common/package-summary.html) |  |
> | [org.springframework.ai.ollama.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/decision/package-summary.html) |  |
> | [org.springframework.ai.ollama.management](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/ollama/management/package-summary.html) | Management support for Ollama. |
> | [org.springframework.ai.openai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/package-summary.html) |  |
> | [org.springframework.ai.openai.http.okhttp](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/http/okhttp/package-summary.html) | Spring AI's customized OkHttp-backed implementation of the OpenAi Java SDK's `HttpClient` contract. |
> | [org.springframework.ai.openai.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/metadata/package-summary.html) |  |
> | [org.springframework.ai.openai.responses](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/responses/package-summary.html) |  |
> | [org.springframework.ai.openai.setup](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/openai/setup/package-summary.html) |  |
> | [org.springframework.ai.postgresml](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/postgresml/package-summary.html) |  |
> | [org.springframework.ai.rag](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/package-summary.html) | This package contains the core interfaces and classes supporting Retrieval Augmented Generation flows. |
> | [org.springframework.ai.rag.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/advisor/package-summary.html) |  |
> | [org.springframework.ai.rag.generation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/generation/package-summary.html) | RAG Module: Generation. |
> | [org.springframework.ai.rag.generation.augmentation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/generation/augmentation/package-summary.html) | RAG Sub-Module: Query Augmentation. |
> | [org.springframework.ai.rag.postretrieval](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/postretrieval/package-summary.html) | RAG Module: Post-Retrieval. |
> | [org.springframework.ai.rag.postretrieval.document](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/postretrieval/document/package-summary.html) |  |
> | [org.springframework.ai.rag.preretrieval](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/preretrieval/package-summary.html) | RAG Module: Pre-Retrieval. |
> | [org.springframework.ai.rag.preretrieval.query.expansion](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/preretrieval/query/expansion/package-summary.html) | RAG Sub-Module: Query Expansion. |
> | [org.springframework.ai.rag.preretrieval.query.transformation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/preretrieval/query/transformation/package-summary.html) | RAG Sub-Module: Query Transformation. |
> | [org.springframework.ai.rag.retrieval.join](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/retrieval/join/package-summary.html) | RAG Sub-Module: Document Join. |
> | [org.springframework.ai.rag.retrieval.search](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/retrieval/search/package-summary.html) | RAG Sub-Module: Document Search. |
> | [org.springframework.ai.rag.util](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/rag/util/package-summary.html) |  |
> | [org.springframework.ai.reader](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/package-summary.html) |  |
> | [org.springframework.ai.reader.jsoup](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/jsoup/package-summary.html) |  |
> | [org.springframework.ai.reader.jsoup.config](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/jsoup/config/package-summary.html) |  |
> | [org.springframework.ai.reader.markdown](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/markdown/package-summary.html) |  |
> | [org.springframework.ai.reader.markdown.config](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/markdown/config/package-summary.html) |  |
> | [org.springframework.ai.reader.pdf](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/package-summary.html) |  |
> | [org.springframework.ai.reader.pdf.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/aot/package-summary.html) |  |
> | [org.springframework.ai.reader.pdf.config](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/config/package-summary.html) |  |
> | [org.springframework.ai.reader.pdf.layout](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/pdf/layout/package-summary.html) |  |
> | [org.springframework.ai.reader.tika](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/reader/tika/package-summary.html) |  |
> | [org.springframework.ai.retry](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/retry/package-summary.html) |  |
> | [org.springframework.ai.retry.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/retry/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.session](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/package-summary.html) |  |
> | [org.springframework.ai.session.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/advisor/package-summary.html) |  |
> | [org.springframework.ai.session.compaction](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/compaction/package-summary.html) |  |
> | [org.springframework.ai.session.jdbc](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/jdbc/package-summary.html) | JDBC-backed implementation of [`SessionRepository`](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/SessionRepository.html). |
> | [org.springframework.ai.session.jdbc.aot.hint](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/jdbc/aot/hint/package-summary.html) |  |
> | [org.springframework.ai.session.support](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/support/package-summary.html) | Helpers for [`SessionRepository`](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/SessionRepository.html) implementations. |
> | [org.springframework.ai.session.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/tool/package-summary.html) | Tools a model can call to read a session. |
> | [org.springframework.ai.stabilityai](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/stabilityai/package-summary.html) |  |
> | [org.springframework.ai.stabilityai.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/stabilityai/api/package-summary.html) |  |
> | [org.springframework.ai.support](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/support/package-summary.html) |  |
> | [org.springframework.ai.systemone](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/package-summary.html) | Provides the System One implementation of the Spring AI `DecisionModel` API, with the client of the `/v1/systemone` protocol in the `api` package. |
> | [org.springframework.ai.systemone.aot](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/aot/package-summary.html) | Native image support for the System One decision model. |
> | [org.springframework.ai.systemone.api](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/package-summary.html) | The client of the System One HTTP API: transport, defaults and retries. |
> | [org.springframework.ai.systemone.api.exception](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/exception/package-summary.html) | The exceptions raised by the System One client. |
> | [org.springframework.ai.systemone.api.question](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/question/package-summary.html) | The question types of a System One request. |
> | [org.springframework.ai.systemone.api.response](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/systemone/api/response/package-summary.html) | The answer types of a System One response. |
> | [org.springframework.ai.template](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/template/package-summary.html) |  |
> | [org.springframework.ai.template.st](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/template/st/package-summary.html) |  |
> | [org.springframework.ai.test](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/package-summary.html) |  |
> | [org.springframework.ai.test.chat.client.advisor](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/chat/client/advisor/package-summary.html) | Test support classes for ChatClient advisor integration tests. |
> | [org.springframework.ai.test.options](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/options/package-summary.html) |  |
> | [org.springframework.ai.test.session](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/session/package-summary.html) | The contract tests of a [`SessionRepository`](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/session/SessionRepository.html) implementation. |
> | [org.springframework.ai.test.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/test/vectorstore/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.chroma](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/chroma/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.docker](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/docker/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.milvus](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/milvus/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.ollama](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/ollama/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.opensearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/opensearch/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.qdrant](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/qdrant/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.typesense](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/typesense/package-summary.html) |  |
> | [org.springframework.ai.testcontainers.service.connection.weaviate](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/testcontainers/service/connection/weaviate/package-summary.html) |  |
> | [org.springframework.ai.tokenizer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tokenizer/package-summary.html) |  |
> | [org.springframework.ai.tool](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/package-summary.html) |  |
> | [org.springframework.ai.tool.annotation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/annotation/package-summary.html) |  |
> | [org.springframework.ai.tool.augment](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/augment/package-summary.html) |  |
> | [org.springframework.ai.tool.definition](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/definition/package-summary.html) |  |
> | [org.springframework.ai.tool.execution](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/execution/package-summary.html) |  |
> | [org.springframework.ai.tool.function](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/function/package-summary.html) |  |
> | [org.springframework.ai.tool.metadata](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/metadata/package-summary.html) |  |
> | [org.springframework.ai.tool.method](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/method/package-summary.html) |  |
> | [org.springframework.ai.tool.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/observation/package-summary.html) | Provides the API for chat client advisors observations. |
> | [org.springframework.ai.tool.resolution](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/resolution/package-summary.html) |  |
> | [org.springframework.ai.tool.support](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/support/package-summary.html) |  |
> | [org.springframework.ai.tool.toolsearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/package-summary.html) | Tool Search Tool API: core interface and model types for dynamic tool discovery. |
> | [org.springframework.ai.tool.toolsearch.eviction](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/eviction/package-summary.html) |  |
> | [org.springframework.ai.tool.toolsearch.index.decision](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/decision/package-summary.html) |  |
> | [org.springframework.ai.tool.toolsearch.index.lucene](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/lucene/package-summary.html) |  |
> | [org.springframework.ai.tool.toolsearch.index.regex](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/regex/package-summary.html) |  |
> | [org.springframework.ai.tool.toolsearch.index.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/tool/toolsearch/index/vectorstore/package-summary.html) |  |
> | [org.springframework.ai.transformer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/transformer/package-summary.html) |  |
> | [org.springframework.ai.transformer.splitter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/transformer/splitter/package-summary.html) |  |
> | [org.springframework.ai.transformers](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/transformers/package-summary.html) |  |
> | [org.springframework.ai.util](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/util/package-summary.html) |  |
> | [org.springframework.ai.util.json](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/util/json/package-summary.html) |  |
> | [org.springframework.ai.util.json.schema](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/util/json/schema/package-summary.html) |  |
> | [org.springframework.ai.utils](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/utils/package-summary.html) |  |
> | [org.springframework.ai.vectorstore](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/package-summary.html) | Provides interfaces and implementations for working with vector databases in Spring AI. |
> | [org.springframework.ai.vectorstore.azure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/azure/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.azure.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/azure/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.bedrockknowledgebase](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/bedrockknowledgebase/package-summary.html) | Provides the Amazon Bedrock Knowledge Base vector store implementation. |
> | [org.springframework.ai.vectorstore.bedrockknowledgebase.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/bedrockknowledgebase/autoconfigure/package-summary.html) | Auto-configuration for Amazon Bedrock Knowledge Base VectorStore. |
> | [org.springframework.ai.vectorstore.cassandra](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/cassandra/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.cassandra.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/cassandra/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.chroma.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/chroma/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.coherence](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/coherence/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.couchbase](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/couchbase/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.couchbase.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/couchbase/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.elasticsearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/elasticsearch/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.elasticsearch.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/elasticsearch/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.filter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/filter/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.filter.antlr4](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/filter/antlr4/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.filter.converter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/filter/converter/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.gemfire](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/gemfire/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.gemfire.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/gemfire/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.mariadb](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mariadb/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.mariadb.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mariadb/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.milvus](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/milvus/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.milvus.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/milvus/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.mongodb.atlas](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mongodb/atlas/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.mongodb.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/mongodb/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.neo4j](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/neo4j/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.neo4j.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/neo4j/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.neo4j.filter](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/neo4j/filter/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.observation](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/observation/package-summary.html) | Provides classes for observing and storing vector data. |
> | [org.springframework.ai.vectorstore.observation.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/observation/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.opensearch](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/opensearch/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.opensearch.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/opensearch/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.oracle](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/oracle/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.oracle.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/oracle/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.pgvector](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pgvector/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.pgvector.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pgvector/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.pinecone](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pinecone/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.pinecone.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/pinecone/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.properties](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/properties/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.qdrant](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/qdrant/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.qdrant.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/qdrant/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.redis](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.redis.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/autoconfigure/package-summary.html) | Auto-configuration for Redis Vector Store. |
> | [org.springframework.ai.vectorstore.redis.cache.semantic](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/cache/semantic/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.redis.cache.semantic.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/redis/cache/semantic/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.s3](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/s3/package-summary.html) | S3 Vector Store implementation for Spring AI. |
> | [org.springframework.ai.vectorstore.s3.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/s3/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.typesense](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/typesense/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.typesense.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/typesense/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vectorstore.weaviate](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/weaviate/package-summary.html) | Provides the API for embedding observations. |
> | [org.springframework.ai.vectorstore.weaviate.autoconfigure](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vectorstore/weaviate/autoconfigure/package-summary.html) |  |
> | [org.springframework.ai.vertexai.embedding](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vertexai/embedding/package-summary.html) |  |
> | [org.springframework.ai.vertexai.embedding.multimodal](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vertexai/embedding/multimodal/package-summary.html) |  |
> | [org.springframework.ai.vertexai.embedding.text](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/vertexai/embedding/text/package-summary.html) |  |
> | [org.springframework.ai.writer](https://docs.spring.io/spring-ai/docs/current/api/org/springframework/ai/writer/package-summary.html) |  |

**来源**：[Spring AI Parent 2.1.1 API](https://docs.spring.io/spring-ai/docs/current/api/) · Spring AI 2.1.1 · 译于 2026-12-20
