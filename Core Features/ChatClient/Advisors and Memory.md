---
title: ChatClient 中的 Advisor 与记忆
source: https://docs.spring.io/spring-ai/reference/chatclient/advisors.html
source_title: Advisors and Memory in ChatClient
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# ChatClient 中的 Advisor 与记忆（Advisors and Memory in ChatClient）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## Advisor（Advisors）

每次 `ChatClient` 调用都由一条 advisor 链执行。[[Advisors|Advisor 概述]]解释了 advisor 链、advisor 的顺序以及它们共享的上下文。本页展示如何在 `ChatClient` 上配置 advisor。

> [!quote]- 英文原文
> Every `ChatClient` call is executed by a chain of advisors. [[Advisors]] explains the advisor chain, the order of the advisors and the context they share. This page shows how to configure advisors on a `ChatClient`.

使用用户文本调用 AI 模型时，一种常见做法是用上下文数据追加或增强提示词。

> [!quote]- 英文原文
> A common pattern when calling an AI model with user text is to append or augment the prompt with contextual data.

这类上下文数据可以有不同类型。常见类型包括：

- **你自己的数据**：这是 AI 模型在训练中未接触过的数据。即使模型见过类似的数据，在生成响应时，附加的上下文数据仍具有更高的优先级。

- **对话历史**：聊天模型的 API 是无状态的。如果你告诉 AI 模型你的名字，它在后续交互中不会记得。每次请求都必须携带对话历史，以确保生成响应时考虑到先前的交互。

> [!quote]- 英文原文
> This contextual data can be of different types. Common types include:
>
> - **Your own data**: This is data the AI model hasn’t been trained on. Even if the model has seen similar data, the appended contextual data takes precedence in generating the response.
>
> - **Conversational history**: The chat model’s API is stateless. If you tell the AI model your name, it won’t remember it in subsequent interactions. Conversational history must be sent with each request to ensure previous interactions are considered when generating a response.

### 在 ChatClient 中配置 Advisor（Advisor Configuration in ChatClient）

ChatClient 的流畅 API 提供了用于配置 advisor 的 `AdvisorSpec` 接口。该接口提供了添加参数、一次设置多个参数，以及向链中添加一个或多个 advisor 的方法。

> [!quote]- 英文原文
> The ChatClient fluent API provides an `AdvisorSpec` interface for configuring advisors. This interface offers methods to add parameters, set multiple parameters at once, and add one or more advisors to the chain.

```java
interface AdvisorSpec {
    AdvisorSpec param(String k, Object v);
    AdvisorSpec params(Map<String, Object> p);
    AdvisorSpec advisors(Advisor... advisors);
    AdvisorSpec advisors(List<Advisor> advisors);
}
```

> [!important] 重要
> 这条链会按照各 advisor 的 `getOrder()` 值排序后执行，而不是按照你注册它们的顺序执行。关于顺序如何决定 advisor 的运行位置，以及内置 advisor 的默认顺序，请参阅[[Advisors#顺序（Order）|顺序]]。

> [!quote]- 英文原文
> The chain runs the advisors sorted by their `getOrder()` value, not in the order in which you register them. See [[Advisors#顺序（Order）|Order]] for how the order decides where an advisor runs, and for the default order of the built-in advisors.

以下示例将[[Session API|会话记忆]]与检索结合起来：

> [!quote]- 英文原文
> The following example combines [[Session API|session memory]] with retrieval:

```java
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
    .build();

String answer = chatClient.prompt()
    .advisors(QuestionAnswerAdvisor.builder(vectorStore).build())
    .advisors(SessionAdvisors.session(sessionId))
    .user(userText)
    .call()
    .content();
```

`SessionAdvisors` 会构建一个 `SessionTurnAdvisor`（顺序为 `HIGHEST_PRECEDENCE + 200`）和一个 `SessionMemoryAdvisor`（顺序为 `HIGHEST_PRECEDENCE + 1000`），而 `QuestionAnswerAdvisor` 的顺序为 `0`。`SessionTurnAdvisor` 最先运行，并在工具调用循环之外只记录一次该轮次。随后，`SessionMemoryAdvisor` 将对话历史添加到提示词中。`QuestionAnswerAdvisor` 在它们之后运行，在向量存储中搜索用户的问题，并添加它找到的文档。以不同的顺序注册这些 advisor，得到的链仍然相同。

> [!quote]- 英文原文
> `SessionAdvisors` builds a `SessionTurnAdvisor` (order `HIGHEST_PRECEDENCE + 200`) and a `SessionMemoryAdvisor` (order `HIGHEST_PRECEDENCE + 1000`), and the `QuestionAnswerAdvisor` has the order `0`. The `SessionTurnAdvisor` runs first and records the turn once, outside the tool-calling loop. The `SessionMemoryAdvisor` then adds the conversation history to the prompt. The `QuestionAnswerAdvisor` runs after them, searches the vector store for the user’s question and adds the documents it finds. Registering the advisors in another order gives the same chain.

> [!note] 说明
> 每次调用都必须携带会话 ID，这里通过 `SessionAdvisors.session(sessionId)` 提供。没有默认会话。

> [!quote]- 英文原文
> Every call must carry a session id, here through `SessionAdvisors.session(sessionId)`. There is no default session.

[[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|了解问答 Advisor]]

> [!quote]- 英文原文
> [[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|Learn about Question Answer Advisor]]

### 检索增强生成（Retrieval Augmented Generation）

请参阅[[Retrieval Augmented Generation|检索增强生成]]指南。

> [!quote]- 英文原文
> Refer to the [[Retrieval Augmented Generation]] guide.

### 日志记录（Logging）

`SimpleLoggerAdvisor` 是一个 advisor，用于记录 `ChatClient` 的 `request` 和 `response` 数据。这对于调试和监控你的 AI 交互非常有用。

> [!quote]- 英文原文
> The `SimpleLoggerAdvisor` is an advisor that logs the `request` and `response` data of the `ChatClient`. This can be useful for debugging and monitoring your AI interactions.

> [!tip] 提示
> Spring AI 为 LLM 和向量存储交互提供可观测性支持。有关更多信息，请参阅[[Observability|可观测性]]指南。

> [!quote]- 英文原文
> Spring AI supports observability for LLM and vector store interactions. Refer to the [[Observability]] guide for more information.

要启用日志记录，请在创建 ChatClient 时将 `SimpleLoggerAdvisor` 添加到 advisor 链中。它的默认顺序是 `0`，这会将它置于工具调用循环内部，因此它会记录对模型的每个请求以及每次响应。如果要在链中的其他位置记录日志，请传入不同的顺序：

> [!quote]- 英文原文
> To enable logging, add the `SimpleLoggerAdvisor` to the advisor chain when creating your ChatClient. Its default order is `0`, which places it inside the tool-calling loop, so it logs every request to the model and every response. To log at another place in the chain, pass a different order:

```java
ChatResponse response = ChatClient.create(chatModel).prompt()
        .advisors(new SimpleLoggerAdvisor())
        .user("Tell me a joke?")
        .call()
        .chatResponse();
```

要查看日志，请将 advisor 包的日志级别设置为 `DEBUG`：

> [!quote]- 英文原文
> To see the logs, set the logging level for the advisor package to `DEBUG`:

```
logging.level.org.springframework.ai.chat.client.advisor=DEBUG
```

请将它添加到 `application.properties` 或 `application.yaml` 文件中。

> [!quote]- 英文原文
> Add this to your `application.properties` or `application.yaml` file.

你可以使用以下构造函数自定义记录 `ChatClientRequest` 和 `ChatResponse` 中的哪些数据：

> [!quote]- 英文原文
> You can customize what data from `ChatClientRequest` and `ChatResponse` is logged by using the following constructor:

```java
SimpleLoggerAdvisor(
    Function<ChatClientRequest, String> requestToString,
    Function<ChatResponse, String> responseToString,
    int order
)
```

用法示例：

> [!quote]- 英文原文
> Example usage:

```java
SimpleLoggerAdvisor customLogger = new SimpleLoggerAdvisor(
    request -> "Custom request: " + request.prompt().getUserMessage(),
    response -> "Custom response: " + response.getResult(),
    0
);
```

这样，你就可以根据具体需求定制所记录的信息。

> [!quote]- 英文原文
> This allows you to tailor the logged information to your specific needs.

> [!tip] 提示
> 在生产环境中记录敏感信息时请保持谨慎。

> [!quote]- 英文原文
> Be cautious about logging sensitive information in production environments.

### 工具调用（Tool Calling）

`ChatClient` 始终会在 advisor 链中自动注册一个 `ToolCallingAdvisor`，除非显式禁用了自动注册（见下文）。这样可以确保，即使调用时未配置任何静态工具，另一个 advisor 在运行时动态注入的工具也能得到正确处理。

> [!quote]- 英文原文
> The `ChatClient` always auto-registers a `ToolCallingAdvisor` in the advisor chain unless auto-registration is explicitly disabled (see below). This ensures that tools injected dynamically at runtime by another advisor are handled correctly, even when no static tools are configured on the call.

```java
String response = ChatClient.builder(chatModel)
    .build()
    .prompt("What day is tomorrow?")
    .tools(new DateTimeTools())   // ToolCallingAdvisor is auto-registered
    .call()
    .content();
```

默认情况下，`ToolCallingAdvisor` 以 `Ordered.HIGHEST_PRECEDENCE + 300` 的顺序注册。

> [!quote]- 英文原文
> The `ToolCallingAdvisor` is registered at `Ordered.HIGHEST_PRECEDENCE + 300` by default.

#### 禁用自动注册（Disabling Auto-Registration）

##### 全局（所有调用）（Globally (all calls)）

设置 `spring.ai.chat.client.tool-calling.enabled=false`，为自动配置的 `ChatClient` 发起的每次调用禁用自动注册：

> [!quote]- 英文原文
> Set `spring.ai.chat.client.tool-calling.enabled=false` to disable auto-registration for every call made from the auto-configured `ChatClient`:

```properties
spring.ai.chat.client.tool-calling.enabled=false
```

设置此属性后，工具仍会作为定义发送给 AI 模型，但响应中的工具调用不会自动执行。请使用[[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|用户控制的工具执行]]自行驱动循环。

> [!quote]- 英文原文
> When this property is set, tools are still sent to the AI model as definitions, but tool calls in the response are not executed automatically. Use [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|user-controlled tool execution]] to drive the loop yourself.

##### 单次调用（Per call）

你可以使用 `AdvisorParams.toolCallingAdvisorAutoRegister(false)` 为单次调用禁用自动注册：

> [!quote]- 英文原文
> You can disable auto-registration for a single call using `AdvisorParams.toolCallingAdvisorAutoRegister(false)`:

```java
chatClient.prompt("What day is tomorrow?")
    .tools(new DateTimeTools())
    .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
    .call()
    .content();
```

或者，你也可以提供自己的 `ToolCallingAdvisor`（或任何其他实现了 `ToolAdvisor` 的 advisor）——这种情况下，由于链中已经包含一个 `ToolAdvisor`，自动注册会被自动禁止。

> [!quote]- 英文原文
> Or you can provide your own `ToolCallingAdvisor` (or any other advisor implementing `ToolAdvisor`) — in that case auto-registration is suppressed automatically because the chain already contains a `ToolAdvisor`.

你可以通过 `.advisors()` 传入自定义 advisor：

> [!quote]- 英文原文
> You can pass a custom advisor via `.advisors()`:

```java
chatClient.prompt("What day is tomorrow?")
    .tools(new DateTimeTools())
    .advisors(customAdvisor)    // auto-registration suppressed
    .call()
    .content();
```

#### 自定义默认的 ToolCallingAdvisor（Customizing the Default ToolCallingAdvisor）

`spring.ai.chat.client.tool-calling.*` 属性控制自动配置的 `ToolCallingAdvisor`：

| 属性 | 默认值 | 说明 |
| --- | --- | --- |
| `spring.ai.chat.client.tool-calling.enabled` | `true` | 设为 `false` 可对所有调用禁用 `ToolCallingAdvisor` 的自动注册。工具仍会发送给模型，但工具调用不会自动执行。 |
| `spring.ai.chat.client.tool-calling.advisor-order` | `Ordered.HIGHEST_PRECEDENCE + 300` | 自动注册的 `ToolCallingAdvisor` 在 advisor 链中的位置。 |

> [!quote]- 英文原文
> The `spring.ai.chat.client.tool-calling.*` properties control the auto-configured `ToolCallingAdvisor`:
>
> | Property | Default | Description |
> | --- | --- | --- |
> | `spring.ai.chat.client.tool-calling.enabled` | `true` | Set to `false` to disable `ToolCallingAdvisor` auto-registration for all calls. Tools are still sent to the model, but tool calls are not executed automatically. |
> | `spring.ai.chat.client.tool-calling.advisor-order` | `Ordered.HIGHEST_PRECEDENCE + 300` | Position of the auto-registered `ToolCallingAdvisor` in the advisor chain. |

##### Spring Boot：advisor 顺序属性（Spring Boot: advisor order property）

调整自动注册 advisor 的最简单方式，是通过 `spring.ai.chat.client.tool-calling.advisor-order` 属性。它控制 `ToolCallingAdvisor` 在 advisor 链中的插入位置：

> [!quote]- 英文原文
> The simplest way to tune the auto-registered advisor is through the `spring.ai.chat.client.tool-calling.advisor-order` property. It controls where in the advisor chain the `ToolCallingAdvisor` is inserted:

```properties
spring.ai.chat.client.tool-calling.advisor-order=0
```

该值必须小于任何应在工具调用循环*内部*运行的 advisor 的顺序（即在每次迭代时重复运行），并大于任何应在循环*外部*运行的 advisor 的顺序（即每个用户请求只执行一次）。默认值为 `ToolCallingAdvisor.DEFAULT_ORDER`。

> [!quote]- 英文原文
> The value must be lower than the order of any advisor that should run *inside* the tool-call loop (i.e., repeated on every iteration), and higher than any advisor that should run *outside* it (i.e., executed only once per user request). The default is `ToolCallingAdvisor.DEFAULT_ORDER`.

##### Spring Boot：用户控制的工具执行（Spring Boot: user-controlled tool execution）

如果要观察工具调用循环的每一次迭代——例如，将中间数据块转发给 UI——请按调用禁用自动注册的 advisor，并使用 `AdvisorParams.toolCallingAdvisorAutoRegister(false)` 自行驱动循环。完整示例请参阅[[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|用户控制的工具执行——使用 ChatClient]]。

> [!quote]- 英文原文
> To observe each iteration of the tool-calling loop — for example to forward intermediate chunks to a UI — disable the auto-registered advisor per-call and drive the loop yourself using `AdvisorParams.toolCallingAdvisorAutoRegister(false)`. See [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|User-Controlled Tool Execution — With ChatClient]] for a complete example.

##### Spring Boot：自定义 ToolCallingAdvisor.Builder bean（Spring Boot: custom ToolCallingAdvisor.Builder bean）

若要进行更深入的定制——例如提供自定义的 `ToolCallingManager`——请声明一个 `ToolCallingAdvisor.Builder<?>` bean。Spring Boot 在自动配置的 bean 上使用 `@ConditionalOnMissingBean`，这意味着你的 bean 会优先被采用：

> [!quote]- 英文原文
> For deeper customization — for example to supply a custom `ToolCallingManager` — declare a `ToolCallingAdvisor.Builder<?>` bean. Spring Boot’s `@ConditionalOnMissingBean` on the auto-configured bean means your bean takes precedence:

```java
@Bean
ToolCallingAdvisor.Builder<?> toolCallingAdvisorBuilder(ToolCallingManager myToolCallingManager) {
    return ToolCallingAdvisor.builder()
        .toolCallingManager(myToolCallingManager)
        .advisorOrder(Ordered.LOWEST_PRECEDENCE);
}
```

随后，`ChatClient.Builder` bean 会自动装配这个自定义 builder。

> [!quote]- 英文原文
> The `ChatClient.Builder` bean is then automatically wired with this custom builder.

##### 不使用 Spring Boot（Without Spring Boot）

不使用 Spring Boot 自动配置时，请将预先配置好的 `ToolCallingAdvisor.Builder` 直接传给 `ChatClient.builder()`：

> [!quote]- 英文原文
> When not using Spring Boot auto-configuration, pass a pre-configured `ToolCallingAdvisor.Builder` directly to `ChatClient.builder()`:

```java
ToolCallingManager customManager = ToolCallingManager.builder()
    // custom resolver, exception processor, etc.
    .build();

ChatClient chatClient = ChatClient
    .builder(chatModel, observationRegistry, null, null,
            ToolCallingAdvisor.builder().toolCallingManager(customManager))
    .build();

// Every prompt that registers tools will use customManager in the auto-registered advisor
chatClient.prompt("What day is tomorrow?")
    .tools(new DateTimeTools())
    .call()
    .content();
```

#### ToolAdvisor 标记接口（ToolAdvisor Marker Interface）

`ToolAdvisor` 是一个标记接口，用于向 `ChatClient` 表明 advisor 链已经负责处理工具执行。在自定义 advisor 上实现此接口，可以防止再次自动注册第二个 `ToolCallingAdvisor`。

> [!quote]- 英文原文
> `ToolAdvisor` is a marker interface that signals to the `ChatClient` that the advisor chain already handles tool execution. Implementing this interface on a custom advisor prevents the auto-registration of a second `ToolCallingAdvisor`.

有关更多细节，请参阅[[The Tool Calling Loop#扩展循环：自定义 ToolAdvisor（Extending the Loop: Custom ToolAdvisor）|扩展循环：自定义 ToolAdvisor]]。

> [!quote]- 英文原文
> For more details see [[The Tool Calling Loop#扩展循环：自定义 ToolAdvisor（Extending the Loop: Custom ToolAdvisor）|Extending the Loop: Custom ToolAdvisor]].

## 聊天记忆（Chat Memory）

> [!note] 说明
> 自 2.1.0 起，`MessageChatMemoryAdvisor` 和 `ChatMemory` API 已弃用，并将在 3.0.0 中移除，推荐改用[[Session API|会话记忆]]；请参阅[[Chat Memory to Session Memory|迁移到会话记忆]]。

> [!quote]- 英文原文
> `MessageChatMemoryAdvisor` and the `ChatMemory` API are deprecated since 2.1.0, for removal in 3.0.0, in favor of [[Session API|session memory]]; see [[Chat Memory to Session Memory|Migrating to Session Memory]].

`ChatMemory` 接口表示聊天对话记忆的存储。它提供了向对话添加消息、从对话中检索消息，以及清除对话历史的方法。

> [!quote]- 英文原文
> The interface `ChatMemory` represents a storage for chat conversation memory. It provides methods to add messages to a conversation, retrieve messages from a conversation, and clear the conversation history.

目前有一个内置实现：`MessageWindowChatMemory`。

> [!quote]- 英文原文
> There is currently one built-in implementation: `MessageWindowChatMemory`.

`MessageWindowChatMemory` 是一种聊天记忆实现，它维护一个消息窗口，其大小不超过指定的最大数量（默认：20 条消息）。当消息数量超过此限制时，较旧的消息会被移出，但系统消息会被保留。如果添加了新的系统消息，之前的所有系统消息都会从记忆中移除。这确保了对话始终可以使用最近的上下文，同时使内存使用量保持有界。

> [!quote]- 英文原文
> `MessageWindowChatMemory` is a chat memory implementation that maintains a window of messages up to a specified maximum size (default: 20 messages). When the number of messages exceeds this limit, older messages are evicted, but system messages are preserved. If a new system message is added, all previous system messages are removed from memory. This ensures that the most recent context is always available for the conversation while keeping memory usage bounded.

`MessageWindowChatMemory` 由 `ChatMemoryRepository` 抽象提供底层支持，该抽象为聊天对话记忆提供存储实现。目前有多种实现可用，包括 `InMemoryChatMemoryRepository`、`JdbcChatMemoryRepository`、`CassandraChatMemoryRepository`、`Neo4jChatMemoryRepository`、`MongoChatMemoryRepository` 和 `RedisChatMemoryRepository`。

> [!quote]- 英文原文
> The `MessageWindowChatMemory` is backed by the `ChatMemoryRepository` abstraction which provides storage implementations for the chat conversation memory. There are several implementations available, including the `InMemoryChatMemoryRepository`, `JdbcChatMemoryRepository`, `CassandraChatMemoryRepository`, `Neo4jChatMemoryRepository`, `MongoChatMemoryRepository`, and `RedisChatMemoryRepository`.

> [!important] 重要
> 对于所有记忆 advisor，`MemoryAdvisor.CONVERSATION_ID` 参数都是**必需的**。每次调用都必须通过 `.advisors(a → a.param(MemoryAdvisor.CONVERSATION_ID, conversationId))` 提供它。省略该参数会抛出 `IllegalArgumentException`。不存在默认的对话 ID。

> [!quote]- 英文原文
> The `MemoryAdvisor.CONVERSATION_ID` parameter is **required** for all memory advisors. It must be supplied on every call via `.advisors(a → a.param(MemoryAdvisor.CONVERSATION_ID, conversationId))`. Omitting it throws an `IllegalArgumentException`. There is no default conversation ID.

有关更多细节和用法示例，请参阅[[Chat Memory (Legacy)|聊天记忆]]文档。

> [!quote]- 英文原文
> For more details and usage examples, see the [[Chat Memory (Legacy)|Chat Memory]] documentation.

### MemoryAdvisor 标记接口（MemoryAdvisor Marker Interface）

`MemoryAdvisor` 是由 `BaseChatMemoryAdvisor` 扩展的一个标记接口。`DefaultChatClient` 在自动注册逻辑中使用该标记来检测下游的记忆 advisor。

> [!quote]- 英文原文
> `MemoryAdvisor` is a marker interface extended by `BaseChatMemoryAdvisor`. `DefaultChatClient` uses this marker to detect downstream memory advisors in the auto-registration logic.

自定义的记忆 advisor 如果未扩展 `BaseChatMemoryAdvisor`，但仍应参与此检测，则应当实现 `MemoryAdvisor`。

> [!quote]- 英文原文
> Custom memory advisors that do not extend `BaseChatMemoryAdvisor` but should participate in this detection should implement `MemoryAdvisor`.

**来源**：[Advisors and Memory in ChatClient](https://docs.spring.io/spring-ai/reference/chatclient/advisors.html) · Spring AI 2.1.1 · 译于 2026-12-20
