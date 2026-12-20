---
title: 内置 Advisor
source: https://docs.spring.io/spring-ai/reference/advisors/built-in.html
source_title: Built-in Advisors
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 内置 Advisor（Built-in Advisors）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 提供了以下 advisor。每一个都在其实现的功能对应的页面中有详细说明。

> [!quote]- 英文原文
> Spring AI ships the following advisors. Each one is described in detail on the page for the feature it implements.

| Advisor | 模块 | 默认顺序 | 作用 |
| --- | --- | --- | --- |
| `SimpleLoggerAdvisor` | `spring-ai-client-chat` | `0` | 记录一次 `ChatClient` 调用的请求和响应。参见 [[Advisors and Memory]]。 |
| `SafeGuardAdvisor` | `spring-ai-client-chat` | `0` | 当用户输入包含敏感词列表中的某个词时，阻止对模型的调用。参见[[Guardrails]]。 |
| `StructuredOutputValidationAdvisor` | `spring-ai-client-chat` | `LOWEST_PRECEDENCE - 2000` | 根据预期的 schema 校验模型输出，并在不匹配时重试。参见 [[Schema Validation and Self-Correction]]。 |
| `ToolCallingAdvisor` | `spring-ai-client-chat` | `HIGHEST_PRECEDENCE + 300` | 运行工具调用循环。参见 [[ToolCallingAdvisor]]。 |
| `ToolSearchToolCallingAdvisor` | `spring-ai-tool-search-advisor` | `HIGHEST_PRECEDENCE + 300` | 一种工具调用 advisor，让模型按需发现工具，而不是在每次请求时都接收全部工具。参见[[Tool Search]]。 |
| `SessionMemoryAdvisor`, `SessionTurnAdvisor` | `spring-ai-session-advisor` | `HIGHEST_PRECEDENCE + 1000` and `+ 200` | 将一次 `ChatClient` 调用连接到[[Session API]]。参见 [[ChatClient Integration]]。 |
| `MessageChatMemoryAdvisor` | `spring-ai-client-chat` | `HIGHEST_PRECEDENCE + 200` | 将来自 `ChatMemory` 的对话历史添加到提示词。属于已弃用的 [[Chat Memory (Legacy)]] API。 |
| `VectorStoreChatMemoryAdvisor` | `spring-ai-vector-store-advisor` | `HIGHEST_PRECEDENCE + 200` | 在向量存储中存储和检索对话记忆。参见 [[Chat Memory (Legacy)]]。 |
| `QuestionAnswerAdvisor` | `spring-ai-vector-store-advisor` | `0` | 从向量存储中检索文档并将它们添加到提示词。参见[[Retrieval Augmented Generation]]。 |
| `RetrievalAugmentationAdvisor` | `spring-ai-rag` | `0` | 使用可组合模块实现检索增强生成。参见[[Modular RAG]]。 |
| `SemanticCacheAdvisor` | `spring-ai-redis-semantic-cache` | `HIGHEST_PRECEDENCE + 200` | 当一个语义相似的问题之前已经回答过时，返回缓存的响应。参见[[Semantic Caching]]。 |

> [!quote]- 英文原文
> | Advisor | Module | Default order | What it does |
> | --- | --- | --- | --- |
> | `SimpleLoggerAdvisor` | `spring-ai-client-chat` | `0` | Logs the request and the response of a `ChatClient` call. See [[Advisors and Memory]]. |
> | `SafeGuardAdvisor` | `spring-ai-client-chat` | `0` | Blocks the call to the model when the user input contains one of a list of sensitive words. See [[Guardrails]]. |
> | `StructuredOutputValidationAdvisor` | `spring-ai-client-chat` | `LOWEST_PRECEDENCE - 2000` | Validates the model output against the expected schema and retries when it does not match. See [[Schema Validation and Self-Correction]]. |
> | `ToolCallingAdvisor` | `spring-ai-client-chat` | `HIGHEST_PRECEDENCE + 300` | Runs the tool calling loop. See [[ToolCallingAdvisor]]. |
> | `ToolSearchToolCallingAdvisor` | `spring-ai-tool-search-advisor` | `HIGHEST_PRECEDENCE + 300` | A tool calling advisor that lets the model discover tools on demand instead of receiving all of them on every request. See [[Tool Search]]. |
> | `SessionMemoryAdvisor`, `SessionTurnAdvisor` | `spring-ai-session-advisor` | `HIGHEST_PRECEDENCE + 1000` and `+ 200` | Connect a `ChatClient` call to [[Session API]]. See [[ChatClient Integration]]. |
> | `MessageChatMemoryAdvisor` | `spring-ai-client-chat` | `HIGHEST_PRECEDENCE + 200` | Adds the conversation history from a `ChatMemory` to the prompt. Part of the deprecated [[Chat Memory (Legacy)]] API. |
> | `VectorStoreChatMemoryAdvisor` | `spring-ai-vector-store-advisor` | `HIGHEST_PRECEDENCE + 200` | Stores and retrieves conversation memory in a vector store. See [[Chat Memory (Legacy)]]. |
> | `QuestionAnswerAdvisor` | `spring-ai-vector-store-advisor` | `0` | Retrieves documents from a vector store and adds them to the prompt. See [[Retrieval Augmented Generation]]. |
> | `RetrievalAugmentationAdvisor` | `spring-ai-rag` | `0` | Implements retrieval augmented generation from composable modules. See [[Modular RAG]]. |
> | `SemanticCacheAdvisor` | `spring-ai-redis-semantic-cache` | `HIGHEST_PRECEDENCE + 200` | Returns a cached response when a semantically similar question was answered before. See [[Semantic Caching]]. |

这条链总是以位于 `LOWEST_PRECEDENCE` 的 `ChatModelCallAdvisor` 或 `ChatModelStreamAdvisor` 结尾，它们负责把请求发送给聊天模型。`ChatClient` 会为你添加它们，也会添加 `ToolCallingAdvisor`，参见 [[Advisors#Advisor 链（The Advisor Chain）|Advisor 链]]。每个内置 advisor 都允许你通过其 builder 或构造函数更改顺序。

> [!quote]- 英文原文
> The chain always ends with `ChatModelCallAdvisor` or `ChatModelStreamAdvisor`, at `LOWEST_PRECEDENCE`, which send the request to the chat model. `ChatClient` adds them for you, and the `ToolCallingAdvisor` too, see [[Advisors#Advisor 链（The Advisor Chain）|The Advisor Chain]]. Every built-in advisor lets you change its order through its builder or constructor.

要编写自己的 advisor，参见[[Writing an Advisor|编写 Advisor]]。

> [!quote]- 英文原文
> To write your own advisor, see [[Writing an Advisor]].

**来源**：[Built-in Advisors](https://docs.spring.io/spring-ai/reference/advisors/built-in.html) · Spring AI 2.1.1 · 译于 2026-12-20
