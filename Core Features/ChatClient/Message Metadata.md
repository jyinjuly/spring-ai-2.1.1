---
title: 消息元数据
source: https://docs.spring.io/spring-ai/reference/chatclient/metadata.html
source_title: Message Metadata
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 消息元数据（Message Metadata）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

ChatClient 支持向用户消息和系统消息添加元数据。元数据提供有关消息的额外上下文和信息，可供 AI 模型或下游处理使用。

> [!quote]- 英文原文
> The ChatClient supports adding metadata to both user and system messages. Metadata provides additional context and information about messages that can be used by the AI model or downstream processing.

## 向用户消息添加元数据（Adding Metadata to User Messages）

你可以使用 `metadata()` 方法向用户消息添加元数据：

> [!quote]- 英文原文
> You can add metadata to user messages using the `metadata()` methods:

```java
// Adding individual metadata key-value pairs
String response = chatClient.prompt()
    .user(u -> u.text("What's the weather like?")
        .metadata("messageId", "msg-123")
        .metadata("userId", "user-456")
        .metadata("priority", "high"))
    .call()
    .content();

// Adding multiple metadata entries at once
Map<String, Object> userMetadata = Map.of(
    "messageId", "msg-123",
    "userId", "user-456",
    "timestamp", System.currentTimeMillis()
);

String response = chatClient.prompt()
    .user(u -> u.text("What's the weather like?")
        .metadata(userMetadata))
    .call()
    .content();
```

## 向系统消息添加元数据（Adding Metadata to System Messages）

同样，你也可以向系统消息添加元数据：

> [!quote]- 英文原文
> Similarly, you can add metadata to system messages:

```java
// Adding metadata to system messages
String response = chatClient.prompt()
    .system(s -> s.text("You are a helpful assistant.")
        .metadata("version", "1.0")
        .metadata("model", "gpt-5.4-mini"))
    .user("Tell me a joke")
    .call()
    .content();
```

## 默认元数据支持（Default Metadata Support）

你还可以在 ChatClient builder 层级配置默认元数据：

> [!quote]- 英文原文
> You can also configure default metadata at the ChatClient builder level:

```java
@Configuration
class Config {
    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder
            .defaultSystem(s -> s.text("You are a helpful assistant")
                .metadata("assistantType", "general")
                .metadata("version", "1.0"))
            .defaultUser(u -> u.text("Default user context")
                .metadata("sessionId", "default-session"))
            .build();
    }
}
```

## 元数据验证（Metadata Validation）

ChatClient 会验证元数据以确保数据完整性：

- 元数据键不能为 null 或为空

- 元数据值不能为 null

- 传入 `Map` 时，键和值都不能包含 null 元素

> [!quote]- 英文原文
> The ChatClient validates metadata to ensure data integrity:
>
> - Metadata keys cannot be null or empty
>
> - Metadata values cannot be null
>
> - When passing a Map, neither keys nor values can contain null elements

```java
// This will throw an IllegalArgumentException
chatClient.prompt()
    .user(u -> u.text("Hello")
        .metadata(null, "value"))  // Invalid: null key
    .call()
    .content();

// This will also throw an IllegalArgumentException
chatClient.prompt()
    .user(u -> u.text("Hello")
        .metadata("key", null))    // Invalid: null value
    .call()
    .content();
```

## 访问元数据（Accessing Metadata）

元数据会包含在生成的 UserMessage 和 SystemMessage 对象中，并可通过消息的 `getMetadata()` 方法访问。这在 advisor 中处理消息或检查对话历史时尤其有用。

> [!quote]- 英文原文
> The metadata is included in the generated UserMessage and SystemMessage objects and can be accessed through the message’s `getMetadata()` method. This is particularly useful when processing messages in advisors or when examining the conversation history.

**来源**：[Message Metadata](https://docs.spring.io/spring-ai/reference/chatclient/metadata.html) · Spring AI 2.1.1 · 译于 2026-12-20
