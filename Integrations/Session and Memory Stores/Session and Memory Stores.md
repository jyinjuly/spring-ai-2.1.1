---
title: 会话与记忆存储
source: https://docs.spring.io/spring-ai/reference/integrations/stores/index.html
source_title: Session and Memory Stores
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 会话与记忆存储（Session and Memory Stores）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

这些集成用于持久化对话。

> [!quote]- 英文原文
> These integrations persist conversations.

| 存储 | 使用方 |
| --- | --- |
| [[JDBC Session Repository]] | [[Session API]] |
| [[Chat Memory Repositories (Legacy)]] | 已弃用的[[Chat Memory (Legacy)]] API，包含 JDBC、Cassandra、Neo4j、MongoDB 和 Redis 的存储库。 |

> [!quote]- 英文原文
> | Store | Used by |
> | --- | --- |
> | [[JDBC Session Repository]] | The [[Session API]] |
> | [[Chat Memory Repositories (Legacy)]] | The deprecated [[Chat Memory (Legacy)]] API, with repositories for JDBC, Cassandra, Neo4j, MongoDB and Redis. |

要实现自己的会话存储，请参阅[[Extension Points|扩展点]]。

> [!quote]- 英文原文
> To implement your own session store, see [[Extension Points]].

**来源**：[Session and Memory Stores](https://docs.spring.io/spring-ai/reference/integrations/stores/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
