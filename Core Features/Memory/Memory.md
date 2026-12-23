---
title: 记忆
source: https://docs.spring.io/spring-ai/reference/memory/index.html
source_title: Memory
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 记忆（Memory）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

大语言模型是无状态的：它们不会记住先前的请求。要维持一段对话，应用必须存储说过的话，并在每次新请求时把其中相关的部分一并发送。

> [!quote]- 英文原文
> Large language models are stateless: they do not remember earlier requests.
> To hold a conversation, the application has to store what was said and send the relevant part of it with each new request.

Spring AI 为此提供了两套 API。

| API | 状态 |
| --- | --- |
| [[Session API]] | 推荐的 API。会话把对话保存为仅追加的事件日志，而会话记忆则基于该日志的一个视图构建提示词。 |
| [[Chat Memory (Legacy)]] | 自 2.1.0 起已弃用，并计划在 3.0.0 中移除。[[Chat Memory (Legacy)#VectorStoreChatMemoryAdvisor（VectorStoreChatMemoryAdvisor）\|VectorStoreChatMemoryAdvisor]] 并未弃用。 |

> [!quote]- 英文原文
> Spring AI has two APIs for this.
>
> | API | Status |
> | --- | --- |
> | [[Session API]] | The recommended API. A session keeps the conversation as an append-only log of events, and session memory builds the prompt from a view of that log. |
> | [[Chat Memory (Legacy)]] | Deprecated since 2.1.0 and scheduled for removal in 3.0.0. The [[Chat Memory (Legacy)#VectorStoreChatMemoryAdvisor（VectorStoreChatMemoryAdvisor）\|VectorStoreChatMemoryAdvisor]] is not deprecated. |

新应用请使用会话记忆。如果你已经在使用 `ChatMemory` API，[[Chat Memory to Session Memory|迁移到会话记忆]] 说明了如何将一套 API 映射到另一套 API。

> [!quote]- 英文原文
> Use session memory for new applications.
> If you already use the `ChatMemory` API, [[Chat Memory to Session Memory|Migrating to Session Memory]] maps one API onto the other.

对话持久化在哪里，请参见[[Session and Memory Stores|会话与记忆存储]]。

> [!quote]- 英文原文
> Where the conversation is persisted is described in [[Session and Memory Stores]].

## 长期记忆（Long-Term Memory）

这两套 API 都只保留单段对话。要跨对话记住事实（例如用户的偏好），应用需要自行存储它们，例如存放在数据库、向量存储或文件中。

> [!quote]- 英文原文
> Both APIs keep a conversation.
> To remember facts across conversations, such as the preferences of a user, an application stores them itself, for example in a database, a vector store or files.

> [!tip] 提示
> **社区：Spring AI Agent Utils**
>
> 社区维护的 [[Agent Utils (Community)#长期记忆（Long-Term Memory）|Spring AI Agent Utils]] 库以工具的形式提供长期记忆：由模型决定要记住什么，并将其保存在文件中，这些文件会在后台进行整合。

> [!quote]- 英文原文
> **Community: Spring AI Agent Utils**
>
> The community-maintained [[Agent Utils (Community)#长期记忆（Long-Term Memory）|Spring AI Agent Utils]] library provides long-term memory as tools: the model decides what to remember and keeps it in files, which are consolidated in the background.

**来源**：[Memory](https://docs.spring.io/spring-ai/reference/memory/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
