---
title: 带会话的对话式应用
source: https://docs.spring.io/spring-ai/reference/tutorials/sessions.html
source_title: A Conversational App with Sessions
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 带会话的对话式应用（A Conversational App with Sessions）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

模型不会记住先前的请求。本教程为[[Quickstart|快速开始]]中的应用添加[[Session API|会话记忆]]，使每个用户都能进行一段对话。

> [!quote]- 英文原文
> A model does not remember earlier requests.
> This tutorial adds [[Session API|session memory]] to the application from the [[Quickstart]], so that each user can hold a conversation.

## 添加依赖（Add the Dependencies）

添加会话 starter 和一个数据库。本教程使用内嵌数据库 H2：

> [!quote]- 英文原文
> Add the session starter and a database.
> This tutorial uses H2, an embedded database:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-session-jdbc</artifactId>
</dependency>
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

有可用的 `DataSource` 后，Spring Boot 会创建 `JdbcSessionRepository` 和 `SessionService` bean，并初始化内嵌数据库的 schema。

> [!quote]- 英文原文
> With a `DataSource` available, Spring Boot creates a `JdbcSessionRepository` and a `SessionService` bean, and initializes the schema of an embedded database.

## 将会话接入 ChatClient（Wire Sessions into ChatClient）

将会话 advisor 添加到 `ChatClient`：

> [!quote]- 英文原文
> Add the session advisors to the `ChatClient`:

```java
@Bean
ChatClient chatClient(ChatModel chatModel, SessionService sessionService) {
    return ChatClient.builder(chatModel)
        .defaultAdvisors(SessionAdvisors.builder(sessionService)
            .compaction(new TurnCountTrigger(20), WindowCompactionStrategy.builder().lastTurns(10).build())
            .build())
        .build();
}
```

这些 advisor 会把对话中的每条消息存入会话，并在下一次请求时据此构建提示词。压缩设置可避免长对话超出模型的上下文窗口：当发送给模型的对话部分达到 20 轮时，会被缩减为最近 10 轮。较早的消息仍保留在已存储的会话中。

> [!quote]- 英文原文
> The advisors store every message of a conversation in the session, and build the prompt from it on the next request.
> The compaction settings keep a long conversation from outgrowing the model’s context window: when the part of the conversation that is sent to the model reaches 20 turns, it is reduced to the last 10.
> The older messages stay in the stored session.

## 每次调用都传递会话 ID（Pass a Session ID with Every Call）

会话 ID 用于标识一段对话。从请求中取得它，并传给 advisor：

> [!quote]- 英文原文
> A session ID identifies one conversation.
> Take it from the request and pass it to the advisors:

```java
@RestController
class ConversationController {

    private final ChatClient chatClient;

    ConversationController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat/{sessionId}")
    String chat(@PathVariable String sessionId, @RequestParam String message) {
        return this.chatClient.prompt()
            .user(message)
            .advisors(SessionAdvisors.session(sessionId))
            .call()
            .content();
    }
}
```

尚不存在的会话会在首次使用时创建。每次调用都必须提供会话 ID。不存在默认会话，因为共享的默认会话会把不同用户的历史记录混在一起。

> [!quote]- 英文原文
> A session that does not exist yet is created on first use.
> The session ID is required on every call.
> There is no default session, because a shared one would merge the history of different users.

## 运行并测试（Run and Test）

告诉模型一些信息，然后在第二个请求中用相同的会话 ID 询问它：

> [!quote]- 英文原文
> Tell the model something, then ask about it in a second request with the same session ID:

```shell
curl 'http://localhost:8080/chat/alice?message=My+name+is+Alice'
curl 'http://localhost:8080/chat/alice?message=What+is+my+name'
```

第二个回答会包含这个名字。使用不同会话 ID 的请求（例如 `/chat/bob`）会开启一段单独的对话。

> [!quote]- 英文原文
> The second answer contains the name.
> A request with a different session ID, such as `/chat/bob`, starts a separate conversation.

## 后续步骤（Next Steps）

- [[Concepts|会话概念]]解释了会话、事件、轮次和视图。

- [[Compaction|压缩]]介绍了长对话的触发条件和策略。

- [[JDBC Session Repository|JDBC 会话存储库]]列出了支持的数据库和 schema 选项。

- [[ChatClient Integration|ChatClient 集成]]详细介绍了这些 advisor。

> [!quote]- 英文原文
> - [[Concepts|Session Concepts]] explains sessions, events, turns and views.
>
> - [[Compaction]] describes the triggers and strategies for long conversations.
>
> - [[JDBC Session Repository]] lists the supported databases and the schema options.
>
> - [[ChatClient Integration]] covers the advisors in detail.

**来源**：[A Conversational App with Sessions](https://docs.spring.io/spring-ai/reference/tutorials/sessions.html) · Spring AI 2.1.1 · 译于 2026-12-20
