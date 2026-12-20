---
title: 会话 API
source: https://docs.spring.io/spring-ai/reference/memory/session/index.html
source_title: Session API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 会话 API（Session API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Session API 将会话中发生的事情保存为一份只追加（append-only）的事件日志。它的首要用途是会话记忆：模型看到的提示词由该日志的一个视图构建而成。日志并不局限于对话中的消息：应用或库可以在其中记录自己的事件，例如 agent 编排框架的状态，正如[[Extension Points|扩展点]]所描述的那样。与[[Chat Memory (Legacy)|聊天记忆]]为每个对话 id 存储一份扁平的消息列表不同，会话增加了 agent 在长对话中所需要的东西：

- **结构化事件。** 每条消息都是一个 `SessionEvent`，带有 id、时间戳、所属会话和元数据；其他事件类型则在同一个日志中记录所发生的事情。

- **轮次感知的压缩。** 触发器决定历史何时变得过大，策略决定哪些内容离开视图，并且始终以轮次为边界，因此模型绝不会看到没有结果的工具调用，也不会看到没有问题的回答。压缩从不修改日志：它追加一个边界，由此确定此后的视图。

- **存储库 SPI。** `SessionRepository` 有一个供测试使用的内存实现和一个供生产使用的 JDBC 实现；你自己编写的存储也能通过同一套契约测试。

> [!quote]- 英文原文
> The Session API keeps what happens in a conversation as an append-only log of events. Its first use is session memory: the prompt the model sees is built from a view of that log. The log is not limited to the messages of the conversation: an application or a library can record events of its own in it, for example the state of an agent harness, as [[Extension Points]] describes. Where [[Chat Memory (Legacy)|Chat Memory]] stores a flat list of messages per conversation id, a session adds what an agent needs over a long conversation:
>
> - **Structured events.** Every message is a `SessionEvent` with an id, a timestamp, its session and metadata; other event types record what happened in the same log.
>
> - **Turn-aware compaction.** Triggers decide when the history grew too large, and a strategy decides what leaves the view, always on a turn boundary, so the model never sees a tool call without its result or an answer without its question. A compaction never changes the log: it appends a boundary that defines the view from then on.
>
> - **A repository SPI.** `SessionRepository` has an in-memory implementation for tests and a JDBC one for production; a store of your own passes the same contract tests.

会话是状态；在它之上运行的东西则不是。带有会话 advisors 的 `ChatClient` 就是这样一个运行时，即一个编排框架：它读取视图、调用模型、追加发生的事情，而自身不保留任何东西，因此一个轮次可以由任意实例运行，下一个轮次则可以由另一个实例运行。另一种编排框架（例如你自己写的一个循环）则通过同一个 `SessionService` 运行在同一个会话之上。

> [!quote]- 英文原文
> The session is the state; what runs on it is not. A `ChatClient` with the session advisors is one such runtime, a harness: it reads the view, calls the model, appends what happened, and keeps nothing of its own, so a turn can be run by any instance, and the next turn by another one. Another harness, a loop of your own for example, runs on the same session through the same `SessionService`.

## 模块（Modules）

| 模块 | 构件 | 内容 |
| --- | --- | --- |
| 会话 | `spring-ai-session` | 核心：`Session`、`SessionEvent`、`SessionService`、`SessionRepository`，以及 `InMemorySessionRepository`、`EventFilter` 和压缩功能，其中包含 `ChatModelSummarizer`。对 `ChatClient` 没有依赖。 |
| 会话 Advisor | `spring-ai-session-advisor` | `ChatClient` 集成：`SessionMemoryAdvisor`、`SessionTurnAdvisor` 和 `SessionAdvisors`。 |
| JDBC 会话 | `spring-ai-session-jdbc` | 适用于 PostgreSQL、MySQL、MariaDB、Microsoft SQL Server、H2 和 HSQLDB 的 `JdbcSessionRepository`，并附带 schema 脚本。 |
| 自动配置 | `spring-ai-autoconfigure-model-session`, `spring-ai-autoconfigure-model-session-jdbc` | `SessionService` 和 `JdbcSessionRepository` bean 及其属性。 |
| 起步依赖（Starter） | `spring-ai-starter-model-session-jdbc` | 上述全部内容，加上 Spring Boot 的 JDBC starter。 |

> [!quote]- 英文原文
> | Module | Artifact | Contents |
> | --- | --- | --- |
> | Session | `spring-ai-session` | The core: `Session`, `SessionEvent`, `SessionService`, `SessionRepository` with `InMemorySessionRepository`, `EventFilter` and compaction, the `ChatModelSummarizer` included. No dependency on `ChatClient`. |
> | Session Advisor | `spring-ai-session-advisor` | The `ChatClient` integration: `SessionMemoryAdvisor`, `SessionTurnAdvisor` and `SessionAdvisors`. |
> | JDBC Session | `spring-ai-session-jdbc` | `JdbcSessionRepository` for PostgreSQL, MySQL, MariaDB, Microsoft SQL Server, H2 and HSQLDB, with the schema scripts. |
> | Auto-configuration | `spring-ai-autoconfigure-model-session`, `spring-ai-autoconfigure-model-session-jdbc` | The `SessionService` and `JdbcSessionRepository` beans and their properties. |
> | Starter | `spring-ai-starter-model-session-jdbc` | All of the above with Spring Boot’s JDBC starter. |

## 快速开始（Quick Start）

添加 starter：

> [!quote]- 英文原文
> Add the starter:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-session-jdbc</artifactId>
</dependency>
```

当应用有一个 `DataSource` bean，或有一个标记了 `@Primary` 的 `DataSource` bean 时，Spring Boot 会创建一个 `JdbcSessionRepository` 和一个 `SessionService` bean，从数据库元数据中检测 SQL 方言，并初始化嵌入式数据库的 schema。`SessionService` bean 同样需要一个唯一的（或 primary 的）`SessionRepository` bean。没有 JDBC starter 时，除非你自己声明一个 `SessionRepository` bean，否则不会存在 `SessionService` bean。在开发环境中使用 PostgreSQL 或 MySQL 时，请通过 `spring.ai.session.repository.jdbc.initialize-schema=always` 初始化 schema。

> [!quote]- 英文原文
> When the application has a single `DataSource` bean, or one marked `@Primary`, Spring Boot creates a `JdbcSessionRepository` and a `SessionService` bean, detects the SQL dialect from the database metadata, and initializes the schema of an embedded database. The `SessionService` bean likewise needs a single, or primary, `SessionRepository` bean. Without the JDBC starter, no `SessionService` bean exists unless you declare a `SessionRepository` bean yourself. For PostgreSQL or MySQL in development, initialize the schema with `spring.ai.session.repository.jdbc.initialize-schema=always`.

将 advisors 接入 `ChatClient`，并在每次调用时传入会话 id：

> [!quote]- 英文原文
> Wire the advisors into a `ChatClient` and pass a session id with every call:

```java
@Bean
ChatClient chatClient(ChatModel chatModel, SessionService sessionService) {
    return ChatClient.builder(chatModel)
        .defaultAdvisors(SessionAdvisors.builder(sessionService)
            .compaction(new TurnCountTrigger(20), WindowCompactionStrategy.builder().lastTurns(10).build())
            .build())
        .build();
}

String answer = chatClient.prompt()
    .user("Hello!")
    .advisors(SessionAdvisors.session("session-abc"))
    .call()
    .content();
```

尚不存在的会话会在首次使用时创建。每次调用都必须提供会话 id：没有回退方案，因为共享的默认会话会静默地合并不同用户的历史。

> [!quote]- 英文原文
> A session that does not exist yet is created on first use. The session id is required on every call: there is no fallback, because a shared default session would silently merge the history of different users.

如果不使用 Spring Boot，或在测试中，可以基于内存存储库构建该服务：

> [!quote]- 英文原文
> Without Spring Boot, or in a test, build the service on the in-memory repository:

```java
SessionService sessionService = DefaultSessionService.builder()
    .sessionRepository(InMemorySessionRepository.builder().build())
    .build();
```

> [!note] 说明
> `InMemorySessionRepository` 用于测试和演示：重启后会话会丢失，也不会在多个实例之间共享。

> [!quote]- 英文原文
> `InMemorySessionRepository` is for tests and demos: sessions are lost on restart and not shared across instances.

## 后续阅读（Where to go next）

- [[Concepts|概念]]：会话、事件、轮次、活动视图以及 `SessionService` API。

- [[Event Filtering|事件过滤]]：一次读取会返回什么，以及窗口为什么保持轮次完整。

- [[Compaction|压缩]]：触发器、窗口策略、摘要生成，以及一次压缩过程如何被记录。

- [[Recall|召回]]：对日志的关键词搜索，以及把这种能力提供给模型的 `conversation_search` 工具。

- [[System Messages|系统消息]]：为什么系统提示词属于配置，以及选择将其存储起来的做法。

- [[ChatClient Integration|ChatClient 集成]]：advisors、它们的上下文键以及它们存储的内容。

- [[JDBC Session Repository|JDBC 存储库]]：表、方言、自动配置属性，以及如何编写你自己的存储库。

- [[Extension Points|扩展点]]：你自己的事件类型、从日志派生的状态、包在会话 advisors 外层的 advisors，以及一个被装饰的服务。

> [!quote]- 英文原文
> - [[Concepts]]: sessions, events, turns, the active view and the `SessionService` API.
>
> - [[Event Filtering]]: what a read returns, and why a window keeps turns whole.
>
> - [[Compaction]]: triggers, the window strategy, summarization and how a pass is recorded.
>
> - [[Recall]]: a keyword search over the log, and the `conversation_search` tool that gives it to the model.
>
> - [[System Messages]]: why the system prompt is configuration, and the opt-in to store it.
>
> - [[ChatClient Integration]]: the advisors, their context keys and what they store.
>
> - [[JDBC Session Repository|JDBC Repository]]: the tables, the dialects, the auto-configuration properties, and how to write a repository of your own.
>
> - [[Extension Points]]: event types of your own, state derived from the log, advisors around the session advisors, and a decorated service.

**来源**：[会话 API](https://docs.spring.io/spring-ai/reference/memory/session/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
