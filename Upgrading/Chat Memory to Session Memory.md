---
title: 迁移到会话记忆
source: https://docs.spring.io/spring-ai/reference/upgrading/session-memory.html
source_title: Migrating to Session Memory
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 迁移到会话记忆（Migrating to Session Memory）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[[Session API|会话记忆]]取代了 `ChatMemory` API。会话将对话保存为仅追加的事件日志，提示词则基于该日志的一个视图构建，因此无论是窗口还是压缩，都不会丢失已经说过的内容，也不会拆分一个轮次。

> [!quote]- 英文原文
> [[Session API|Session memory]] replaces the `ChatMemory` API. A session keeps the conversation as an append-only log of events, and the prompt is built from a view of it, so a window or a compaction never loses what was said and never splits a turn.

| 聊天记忆 | 会话记忆 |
| --- | --- |
| `MessageChatMemoryAdvisor.builder(chatMemory)` | `SessionAdvisors.builder(sessionService)`，来自 `spring-ai-session-advisor` |
| `ChatMemory.CONVERSATION_ID` | `MemoryAdvisor.CONVERSATION_ID`，同一个键，或 `SessionAdvisors.session(conversationId)` |
| `MessageWindowChatMemory`、`maxMessages` | memory advisor 上的窗口、`EventFilter.lastN`，或[[Compaction]] |
| `chatMemory.get(id)`、`add(id, messages)`、`clear(id)` | `sessionService.getActiveMessages(id)`、`appendMessage(id, message)`、`delete(id)`；先创建会话，`findOrCreate` |
| `ChatMemoryRepository`、`InMemoryChatMemoryRepository` | `SessionRepository`、`InMemorySessionRepository` |
| `JdbcChatMemoryRepository`、`spring-ai-starter-model-chat-memory-repository-jdbc` | `JdbcSessionRepository`、`spring-ai-starter-model-session-jdbc`：PostgreSQL、MySQL、MariaDB、Microsoft SQL Server、H2 和 HSQLDB |
| Cassandra、Neo4j、MongoDB 和 Redis 存储库；Oracle 和 SQLite 方言 | 尚无对应的会话实现；计划在 3.0.0 之前提供，届时这些模块将被移除。在此之前，存储库实现 `SessionRepository`，并使用 `spring-ai-test` 中的 `AbstractSessionRepositoryContractTests` 进行自检；方言则实现 `JdbcSessionRepositoryDialect`。 |

> [!quote]- 英文原文
> | Chat memory | Session memory |
> | --- | --- |
> | `MessageChatMemoryAdvisor.builder(chatMemory)` | `SessionAdvisors.builder(sessionService)`, from `spring-ai-session-advisor` |
> | `ChatMemory.CONVERSATION_ID` | `MemoryAdvisor.CONVERSATION_ID`, the same key, or `SessionAdvisors.session(conversationId)` |
> | `MessageWindowChatMemory`, `maxMessages` | A window on the memory advisor, `EventFilter.lastN`, or a [[Compaction]] |
> | `chatMemory.get(id)`, `add(id, messages)`, `clear(id)` | `sessionService.getActiveMessages(id)`, `appendMessage(id, message)`, `delete(id)`; create the session first, `findOrCreate` |
> | `ChatMemoryRepository`, `InMemoryChatMemoryRepository` | `SessionRepository`, `InMemorySessionRepository` |
> | `JdbcChatMemoryRepository`, `spring-ai-starter-model-chat-memory-repository-jdbc` | `JdbcSessionRepository`, `spring-ai-starter-model-session-jdbc`: PostgreSQL, MySQL, MariaDB, Microsoft SQL Server, H2 and HSQLDB |
> | The Cassandra, Neo4j, MongoDB and Redis repositories; the Oracle and SQLite dialects | No session counterpart yet; they are planned before 3.0.0, when these modules are removed. Until then, a store implements `SessionRepository` and checks itself with `AbstractSessionRepositoryContractTests` from `spring-ai-test`, and a dialect implements `JdbcSessionRepositoryDialect`. |

上下文键保持不变，因此设置了 `ChatMemory.CONVERSATION_ID` 的请求会原样到达会话 advisors：

> [!quote]- 英文原文
> The context key stays the same, so a request that sets `ChatMemory.CONVERSATION_ID` reaches the session advisors unchanged:

```java
// Before
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
    .build();

// After
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
    .build();

chatClient.prompt()
    .user("Hello")
    .advisors(SessionAdvisors.session(conversationId))
    .call()
    .content();
```

当类路径上存在 `spring-ai-starter-model-session-jdbc` 时，`SessionService` 会在应用程序的 `DataSource` 上自动配置。

> [!quote]- 英文原文
> With `spring-ai-starter-model-session-jdbc` on the classpath, the `SessionService` is auto-configured on the application’s `DataSource`.

这两个存储库不共享表：保存在 `SPRING_AI_CHAT_MEMORY` 中的对话不会被会话记忆读取。

> [!quote]- 英文原文
> The two stores do not share their tables: conversations kept in `SPRING_AI_CHAT_MEMORY` are not read by the session memory.

**来源**：[Migrating to Session Memory](https://docs.spring.io/spring-ai/reference/upgrading/session-memory.html) · Spring AI 2.1.1 · 译于 2026-12-20
