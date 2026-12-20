---
title: 聊天记忆存储库
source: https://docs.spring.io/spring-ai/reference/integrations/stores/chat-memory-repositories.html
source_title: Chat Memory Repositories
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 聊天记忆存储库（Chat Memory Repositories）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!warning] 注意
> `ChatMemory` API 及其存储库自 2.1.0 起已弃用，并将在 3.0.0 中移除。请改用[[Session API|会话记忆]]；[[Chat Memory to Session Memory|迁移到会话记忆]] 说明了二者如何相互对应。会话记忆提供了 [[JDBC Session Repository|JDBC 存储]]；Cassandra、Neo4j、MongoDB 和 Redis 的会话存储计划在 3.0.0 之前推出，届时这些已弃用的存储库将被移除。

> [!quote]- 英文原文
> The `ChatMemory` API and its repositories are deprecated since 2.1.0 and will be removed in 3.0.0. Use [[Session API|Session Memory]] instead; [[Chat Memory to Session Memory|Migrating to Session Memory]] maps one onto the other. Session memory has a [[JDBC Session Repository|JDBC store]]; session stores for Cassandra, Neo4j, MongoDB and Redis are planned before 3.0.0, when the deprecated repositories are removed.

Spring AI 提供了 `ChatMemoryRepository` 抽象，用于存储聊天记忆。本节介绍 Spring AI 提供的内置存储库及其用法，如有需要，你也可以实现自己的存储库。

> [!quote]- 英文原文
> Spring AI offers the `ChatMemoryRepository` abstraction for storing chat memory. This section describes the built-in repositories provided by Spring AI and how to use them, but you can also implement your own repository if needed.

## 内存存储库（In-Memory Repository）

`InMemoryChatMemoryRepository` 使用 `ConcurrentHashMap` 将消息存储在内存中。

> [!quote]- 英文原文
> `InMemoryChatMemoryRepository` stores messages in memory using a `ConcurrentHashMap`.

默认情况下，如果尚未配置其他存储库，Spring AI 会自动配置一个类型为 `InMemoryChatMemoryRepository` 的 `ChatMemoryRepository` bean，你可以直接在应用中使用它。

> [!quote]- 英文原文
> By default, if no other repository is already configured, Spring AI auto-configures a `ChatMemoryRepository` bean of type `InMemoryChatMemoryRepository` that you can use directly in your application.

```java
@Autowired
ChatMemoryRepository chatMemoryRepository;
```

如果你更愿意手动创建 `InMemoryChatMemoryRepository`，可以按如下方式进行：

> [!quote]- 英文原文
> If you’d rather create the `InMemoryChatMemoryRepository` manually, you can do so as follows:

```java
ChatMemoryRepository repository = new InMemoryChatMemoryRepository();
```

## JDBC 聊天记忆存储库（JdbcChatMemoryRepository）

`JdbcChatMemoryRepository` 是一个内置实现，使用 JDBC 将消息存储在关系型数据库中。它开箱即支持多种数据库，适合需要对聊天记忆进行持久化存储的应用。

> [!quote]- 英文原文
> `JdbcChatMemoryRepository` is a built-in implementation that uses JDBC to store messages in a relational database. It supports multiple databases out-of-the-box and is suitable for applications that require persistent storage of chat memory.

消息按升序（从最旧到最新）检索，这是 LLM 对话历史所期望的格式。排序由 `sequence_id` 列维护，该列记录每条消息在其对话中的位置。每条消息还会保存创建时间 `timestamp`，它以 `java.time.Instant` 的形式、通过 `JdbcChatMemoryRepository.CONVERSATION_TS` 键暴露在消息元数据中，因此应用可以显示消息的创建时间。

> [!quote]- 英文原文
> Messages are retrieved in ascending order (oldest-to-newest), which is the expected format for LLM conversation history. Ordering is maintained by a `sequence_id` column that records each message’s position within its conversation. Each message also stores a creation `timestamp`, exposed in the message metadata under the `JdbcChatMemoryRepository.CONVERSATION_TS` key as a `java.time.Instant`, so applications can display when a message was created.

> [!warning] 注意
> **`JdbcChatMemoryRepository` 不支持工具调用消息。** 包含工具调用的 `AssistantMessage` 实例和 `ToolResponseMessage` 实例会在保存时被静默过滤掉，不会出现在检索到的对话历史中。如果你的应用使用了工具调用，请改用[[Session API|会话记忆]]，并配合 [[JDBC Session Repository|JDBC 会话存储库]]，后者会持久化所有消息类型。

> [!quote]- 英文原文
> **`JdbcChatMemoryRepository` does not support tool call messages.** `AssistantMessage` instances containing tool calls and `ToolResponseMessage` instances are silently filtered out on save and will not appear in the retrieved conversation history. If your application uses tool calling, use [[Session API|Session Memory]] with the [[JDBC Session Repository|JDBC session repository]], which persists all message types.

首先，将以下依赖添加到项目中：

> [!quote]- 英文原文
> First, add the following dependency to your project:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-chat-memory-repository-jdbc</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-chat-memory-repository-jdbc'
}
```

Spring AI 为 `JdbcChatMemoryRepository` 提供了自动配置，你可以直接在应用中使用它。

> [!quote]- 英文原文
> Spring AI provides auto-configuration for the `JdbcChatMemoryRepository`, that you can use directly in your application.

```java
@Autowired
JdbcChatMemoryRepository chatMemoryRepository;

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

如果你更愿意手动创建 `JdbcChatMemoryRepository`，可以通过提供一个 `JdbcTemplate` 实例和一个 `JdbcChatMemoryRepositoryDialect` 来实现：

> [!quote]- 英文原文
> If you’d rather create the `JdbcChatMemoryRepository` manually, you can do so by providing a `JdbcTemplate` instance and a `JdbcChatMemoryRepositoryDialect`:

```java
ChatMemoryRepository chatMemoryRepository = JdbcChatMemoryRepository.builder()
    .jdbcTemplate(jdbcTemplate)
    .dialect(new PostgresChatMemoryRepositoryDialect())
    .build();

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

### 读取消息时间戳（Reading Message Timestamps）

每条存储的消息都会记录其创建时间。该时间戳以 `java.time.Instant` 的形式、通过 `JdbcChatMemoryRepository.CONVERSATION_TS` 键暴露在消息元数据中，可用于在 UI 中显示消息时间：

> [!quote]- 英文原文
> Each stored message records when it was created. The timestamp is available in the message metadata under the `JdbcChatMemoryRepository.CONVERSATION_TS` key as a `java.time.Instant`, which is useful for displaying message times in a UI:

```java
List<Message> messages = chatMemory.get(conversationId);
for (Message message : messages) {
    Instant createdAt = (Instant) message.getMetadata().get(JdbcChatMemoryRepository.CONVERSATION_TS);
}
```

当对话再次保存时，时间戳会被保留，因此消息在整个对话生命周期内都会保持其原始创建时间。

> [!quote]- 英文原文
> The timestamp is preserved when a conversation is saved again, so a message keeps its original creation time for the lifetime of the conversation.

### 支持的数据库与方言抽象（Supported Databases and Dialect Abstraction）

Spring AI 通过方言抽象支持多种关系型数据库。以下数据库开箱即支持：

- PostgreSQL

- MySQL / MariaDB

- SQL Server

- HSQLDB

- Oracle Database

- H2

- SQLite

> [!quote]- 英文原文
> Spring AI supports multiple relational databases via a dialect abstraction. The following databases are supported out-of-the-box:
>
> - PostgreSQL
>
> - MySQL / MariaDB
>
> - SQL Server
>
> - HSQLDB
>
> - Oracle Database
>
> - H2
>
> - SQLite

`JdbcChatMemoryRepositoryDialect.from(DataSource)` 会根据 JDBC 元数据中的数据库产品名称检测方言。自动配置会使用它，当你未设置方言时，builder 也会使用它。不在上述列表中、或无法读取其产品名称的数据库会得到 PostgreSQL 方言，因此对于这类数据库，请显式设置方言。你还可以通过实现 `JdbcChatMemoryRepositoryDialect` 接口来扩展对其他数据库的支持。

> [!quote]- 英文原文
> `JdbcChatMemoryRepositoryDialect.from(DataSource)` detects the dialect from the database product name in the JDBC metadata. The auto-configuration uses it, and so does the builder when you do not set a dialect. A database that is not in the list above, or whose product name cannot be read, gets the PostgreSQL dialect, so set the dialect explicitly for such a database. You can extend support for other databases by implementing the `JdbcChatMemoryRepositoryDialect` interface.

### 配置属性（Configuration Properties）

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.memory.repository.jdbc.initialize-schema` | 控制何时初始化模式。取值：`embedded`（默认）、`always`、`never`。 | `embedded` |
| `spring.ai.chat.memory.repository.jdbc.schema` | 用于初始化的模式脚本的位置。支持 `classpath:` URL 和平台占位符。 | `classpath:org/springframework/ai/chat/memory/repository/jdbc/schema-@@platform@@.sql` |
| `spring.ai.chat.memory.repository.jdbc.platform` | 如果使用了 @@platform@@ 占位符，则在初始化脚本中使用的平台。 | *自动检测* |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.chat.memory.repository.jdbc.initialize-schema` | Controls when to initialize the schema. Values: `embedded` (default), `always`, `never`. | `embedded` |
> | `spring.ai.chat.memory.repository.jdbc.schema` | Location of the schema script to use for initialization. Supports `classpath:` URLs and platform placeholders. | `classpath:org/springframework/ai/chat/memory/repository/jdbc/schema-@@platform@@.sql` |
> | `spring.ai.chat.memory.repository.jdbc.platform` | Platform to use in initialization scripts if the @@platform@@ placeholder is used. | *auto-detected* |

### 模式初始化（Schema Initialization）

自动配置会在启动时使用针对你所用数据库的厂商特定 SQL 脚本，自动创建 `SPRING_AI_CHAT_MEMORY` 表。默认情况下，模式初始化仅对嵌入式数据库（H2、HSQL、Derby 等）运行。

> [!quote]- 英文原文
> The auto-configuration will automatically create the `SPRING_AI_CHAT_MEMORY` table on startup, using a vendor-specific SQL script for your database. By default, schema initialization runs only for embedded databases (H2, HSQL, Derby, etc.).

> [!note] 说明
> 从 2.0.0 起，模式新增了一个用于确定消息顺序的 `sequence_id` 列，与已有的 `timestamp` 列（现在通过消息元数据暴露）并存。升级现有应用需要添加这一新列；有关迁移步骤，请参阅[[Upgrade Notes|升级说明]]。

> [!quote]- 英文原文
> As of 2.0.0, the schema adds a `sequence_id` column that determines message ordering, alongside the existing `timestamp` column (now exposed via message metadata). Upgrading an existing application requires adding the new column; see [[Upgrade Notes]] for the migration steps.

你可以使用 `spring.ai.chat.memory.repository.jdbc.initialize-schema` 属性来控制模式初始化：

> [!quote]- 英文原文
> You can control schema initialization using the `spring.ai.chat.memory.repository.jdbc.initialize-schema` property:

```properties
spring.ai.chat.memory.repository.jdbc.initialize-schema=embedded # Only for embedded DBs (default)
spring.ai.chat.memory.repository.jdbc.initialize-schema=always   # Always initialize
spring.ai.chat.memory.repository.jdbc.initialize-schema=never    # Never initialize (useful with Flyway/Liquibase)
```

要覆盖模式脚本的位置，请使用：

> [!quote]- 英文原文
> To override the schema script location, use:

```properties
spring.ai.chat.memory.repository.jdbc.schema=classpath:/custom/path/schema-mysql.sql
```

### 扩展方言（Extending Dialects）

要为新的数据库添加支持，请实现 `JdbcChatMemoryRepositoryDialect` 接口，并提供用于选择、插入和删除消息的 SQL。然后，你可以将自定义方言传给存储库的 builder。

> [!quote]- 英文原文
> To add support for a new database, implement the `JdbcChatMemoryRepositoryDialect` interface and provide SQL for selecting, inserting, and deleting messages. You can then pass your custom dialect to the repository builder.

```java
ChatMemoryRepository chatMemoryRepository = JdbcChatMemoryRepository.builder()
    .jdbcTemplate(jdbcTemplate)
    .dialect(new MyCustomDbDialect())
    .build();
```

## Cassandra 聊天记忆存储库（CassandraChatMemoryRepository）

`CassandraChatMemoryRepository` 使用 Apache Cassandra 存储消息。它适合需要对聊天记忆进行持久化存储的应用，尤其是在需要可用性、持久性、可扩展性，以及想要利用生存时间（TTL）特性的时候。

> [!quote]- 英文原文
> `CassandraChatMemoryRepository` uses Apache Cassandra to store messages. It is suitable for applications that require persistent storage of chat memory, especially for availability, durability, scale, and when taking advantage of time-to-live (TTL) feature.

`CassandraChatMemoryRepository` 采用时间序列模式，保留所有过往聊天窗口的记录，这对治理和审计很有价值。建议将生存时间设置为某个值，例如三年。

> [!quote]- 英文原文
> `CassandraChatMemoryRepository` has a time-series schema, keeping record of all past chat windows, valuable for governance and auditing. Setting time-to-live to some value, for example three years, is recommended.

消息按时间戳升序（从最旧到最新）检索，这是 LLM 对话历史所期望的格式。

> [!quote]- 英文原文
> Messages are retrieved in ascending timestamp order (oldest-to-newest), which is the expected format for LLM conversation history.

要使用 `CassandraChatMemoryRepository`，首先将依赖添加到项目中：

> [!quote]- 英文原文
> To use `CassandraChatMemoryRepository` first, add the dependency to your project:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-chat-memory-repository-cassandra</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-chat-memory-repository-cassandra'
}
```

Spring AI 为 `CassandraChatMemoryRepository` 提供了自动配置，你可以直接在应用中使用它。

> [!quote]- 英文原文
> Spring AI provides auto-configuration for the `CassandraChatMemoryRepository` that you can use directly in your application.

```java
@Autowired
CassandraChatMemoryRepository chatMemoryRepository;

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

如果你更愿意手动创建 `CassandraChatMemoryRepository`，可以通过提供一个 `CassandraChatMemoryRepositoryConfig` 实例来实现：

> [!quote]- 英文原文
> If you’d rather create the `CassandraChatMemoryRepository` manually, you can do so by providing a `CassandraChatMemoryRepositoryConfig` instance:

```java
ChatMemoryRepository chatMemoryRepository = CassandraChatMemoryRepository
    .create(CassandraChatMemoryRepositoryConfig.builder().withCqlSession(cqlSession).build());

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

### 配置属性（Configuration Properties）

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.cassandra.contact-points` | 用于发起集群发现的主机 | `127.0.0.1` |
| `spring.cassandra.port` | 要连接的 Cassandra 原生协议端口 | `9042` |
| `spring.cassandra.local-datacenter` | 要连接的 Cassandra 数据中心 |  |
| `spring.ai.chat.memory.repository.cassandra.time-to-live` | 写入 Cassandra 的消息的生存时间（TTL），类型为 `Duration`（例如 `1095d`） | *无过期* |
| `spring.ai.chat.memory.repository.cassandra.keyspace` | Cassandra keyspace | `springframework` |
| `spring.ai.chat.memory.repository.cassandra.messages-column` | 用于消息的 Cassandra 列名 | `messages` |
| `spring.ai.chat.memory.repository.cassandra.table` | Cassandra 表 | `ai_chat_memory` |
| `spring.ai.chat.memory.repository.cassandra.initialize-schema` | 是否在启动时初始化模式。 | `true` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.cassandra.contact-points` | Host(s) to initiate cluster discovery | `127.0.0.1` |
> | `spring.cassandra.port` | Cassandra native protocol port to connect to | `9042` |
> | `spring.cassandra.local-datacenter` | Cassandra datacenter to connect to |  |
> | `spring.ai.chat.memory.repository.cassandra.time-to-live` | Time to live (TTL) for messages written in Cassandra, as a `Duration` (for example `1095d`) | *no expiration* |
> | `spring.ai.chat.memory.repository.cassandra.keyspace` | Cassandra keyspace | `springframework` |
> | `spring.ai.chat.memory.repository.cassandra.messages-column` | Cassandra column name for messages | `messages` |
> | `spring.ai.chat.memory.repository.cassandra.table` | Cassandra table | `ai_chat_memory` |
> | `spring.ai.chat.memory.repository.cassandra.initialize-schema` | Whether to initialize the schema on startup. | `true` |

### 模式初始化（Schema Initialization）

自动配置会自动创建 `ai_chat_memory` 表。

> [!quote]- 英文原文
> The auto-configuration will automatically create the `ai_chat_memory` table.

你可以通过将属性 `spring.ai.chat.memory.repository.cassandra.initialize-schema` 设置为 `false` 来禁用模式初始化。

> [!quote]- 英文原文
> You can disable the schema initialization by setting the property `spring.ai.chat.memory.repository.cassandra.initialize-schema` to `false`.

> [!warning] 注意
> **`CassandraChatMemoryRepository` 不支持工具调用消息。** 包含工具调用的 `AssistantMessage` 实例和 `ToolResponseMessage` 实例会在保存时被静默过滤掉，不会出现在检索到的对话历史中。如果你的应用使用了工具调用，请改用[[Session API|会话记忆]]，并配合 [[JDBC Session Repository|JDBC 会话存储库]]，后者会持久化所有消息类型。

> [!quote]- 英文原文
> **`CassandraChatMemoryRepository` does not support tool call messages.** `AssistantMessage` instances containing tool calls and `ToolResponseMessage` instances are silently filtered out on save and will not appear in the retrieved conversation history. If your application uses tool calling, use [[Session API|Session Memory]] with the [[JDBC Session Repository|JDBC session repository]], which persists all message types.

## Neo4j 聊天记忆存储库（Neo4j ChatMemoryRepository）

`Neo4jChatMemoryRepository` 是一个内置实现，使用 Neo4j 将聊天消息以节点和关系的形式存储在属性图数据库中。它适合希望利用 Neo4j 图能力进行聊天记忆持久化的应用。

> [!quote]- 英文原文
> `Neo4jChatMemoryRepository` is a built-in implementation that uses Neo4j to store chat messages as nodes and relationships in a property graph database. It is suitable for applications that want to leverage Neo4j’s graph capabilities for chat memory persistence.

消息按消息索引升序（从最旧到最新）检索，这是 LLM 对话历史所期望的格式。

> [!quote]- 英文原文
> Messages are retrieved in ascending message index order (oldest-to-newest), which is the expected format for LLM conversation history.

首先，将以下依赖添加到项目中：

> [!quote]- 英文原文
> First, add the following dependency to your project:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-chat-memory-repository-neo4j</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-chat-memory-repository-neo4j'
}
```

Spring AI 为 `Neo4jChatMemoryRepository` 提供了自动配置，你可以直接在应用中使用它。

> [!quote]- 英文原文
> Spring AI provides auto-configuration for the `Neo4jChatMemoryRepository`, which you can use directly in your application.

```java
@Autowired
Neo4jChatMemoryRepository chatMemoryRepository;

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

如果你更愿意手动创建 `Neo4jChatMemoryRepository`，可以通过用一个 Neo4j `Driver` 实例构建的 `Neo4jChatMemoryRepositoryConfig` 来实现：

> [!quote]- 英文原文
> If you’d rather create the `Neo4jChatMemoryRepository` manually, you can do so by providing a `Neo4jChatMemoryRepositoryConfig` built with a Neo4j `Driver` instance:

```java
ChatMemoryRepository chatMemoryRepository = new Neo4jChatMemoryRepository(
    Neo4jChatMemoryRepositoryConfig.builder()
        .withDriver(driver)
        .build());

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

### 配置属性（Configuration Properties）

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.memory.repository.neo4j.session-label` | 存储对话会话的节点的标签 | `Session` |
| `spring.ai.chat.memory.repository.neo4j.message-label` | 存储消息的节点的标签 | `Message` |
| `spring.ai.chat.memory.repository.neo4j.tool-call-label` | 存储工具调用（例如 Assistant 消息中的工具调用）的节点的标签 | `ToolCall` |
| `spring.ai.chat.memory.repository.neo4j.metadata-label` | 存储消息元数据的节点的标签 | `Metadata` |
| `spring.ai.chat.memory.repository.neo4j.tool-response-label` | 存储工具响应的节点的标签 | `ToolResponse` |
| `spring.ai.chat.memory.repository.neo4j.media-label` | 存储与消息相关联的媒体的节点的标签 | `Media` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.chat.memory.repository.neo4j.session-label` | The label for the nodes that store conversation sessions | `Session` |
> | `spring.ai.chat.memory.repository.neo4j.message-label` | The label for the nodes that store messages | `Message` |
> | `spring.ai.chat.memory.repository.neo4j.tool-call-label` | The label for nodes that store tool calls (e.g. in Assistant Messages) | `ToolCall` |
> | `spring.ai.chat.memory.repository.neo4j.metadata-label` | The label for nodes that store message metadata | `Metadata` |
> | `spring.ai.chat.memory.repository.neo4j.tool-response-label` | The label for the nodes that store tool responses | `ToolResponse` |
> | `spring.ai.chat.memory.repository.neo4j.media-label` | The label for the nodes that store media associated with a message | `Media` |

> [!note] 说明
> 标签值必须是合法的 Neo4j 标识符：必须以字母或下划线开头，且只能包含字母、数字或下划线。提供不符合这些要求的值，会在应用启动时抛出 `IllegalArgumentException`。

> [!quote]- 英文原文
> Label values must be valid Neo4j identifiers: they must start with a letter or underscore and contain only letters, digits, or underscores. Supplying a value that does not meet these requirements will cause an `IllegalArgumentException` to be thrown at application startup.

### 索引初始化（Index Initialization）

Neo4j 存储库会自动确保为对话 ID 和消息索引创建索引，以优化性能。如果使用自定义标签，也会为这些标签创建索引。无需初始化模式，但应确保你的 Neo4j 实例可供应用访问。

> [!quote]- 英文原文
> The Neo4j repository will automatically ensure that indexes are created for conversation IDs and message indices to optimize performance. If you use custom labels, indexes will be created for those labels as well. No schema initialization is required, but you should ensure your Neo4j instance is accessible to your application.

## CosmosDB 聊天记忆存储库（CosmosDBChatMemoryRepository）

`CosmosDBChatMemoryRepository` 聊天记忆存储库支持作为一个由 Azure Cosmos DB 团队维护的外部模块提供。有关更多信息，请参阅[相关文档](https://azurecosmosdb.github.io/spring-ai/docs/chat-memory.html)。

> [!quote]- 英文原文
> `CosmosDBChatMemoryRepository` chat memory repository support is available as an external module maintained by the Azure Cosmos DB team. See the [related documentation](https://azurecosmosdb.github.io/spring-ai/docs/chat-memory.html) for more information.

## Mongo 聊天记忆存储库（MongoChatMemoryRepository）

`MongoChatMemoryRepository` 是一个内置实现，使用 MongoDB 存储消息。它适合需要灵活、面向文档的数据库来持久化聊天记忆的应用。

> [!quote]- 英文原文
> `MongoChatMemoryRepository` is a built-in implementation that uses MongoDB to store messages. It is suitable for applications that require a flexible, document-oriented database for chat memory persistence.

消息按时间戳升序（从最旧到最新）检索，这是 LLM 对话历史所期望的格式。这一排序在所有聊天记忆存储库实现中保持一致。

> [!quote]- 英文原文
> Messages are retrieved in ascending timestamp order (oldest-to-newest), which is the expected format for LLM conversation history. This ordering is consistent across all chat memory repository implementations.

> [!warning] 注意
> **`MongoChatMemoryRepository` 不支持工具调用消息。** 包含工具调用的 `AssistantMessage` 实例和 `ToolResponseMessage` 实例会在保存时被静默过滤掉，不会出现在检索到的对话历史中。如果你的应用使用了工具调用，请改用[[Session API|会话记忆]]，并配合 [[JDBC Session Repository|JDBC 会话存储库]]，后者会持久化所有消息类型。

> [!quote]- 英文原文
> **`MongoChatMemoryRepository` does not support tool call messages.** `AssistantMessage` instances containing tool calls and `ToolResponseMessage` instances are silently filtered out on save and will not appear in the retrieved conversation history. If your application uses tool calling, use [[Session API|Session Memory]] with the [[JDBC Session Repository|JDBC session repository]], which persists all message types.

首先，将以下依赖添加到项目中：

> [!quote]- 英文原文
> First, add the following dependency to your project:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-chat-memory-repository-mongodb</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-chat-memory-repository-mongodb'
}
```

Spring AI 为 `MongoChatMemoryRepository` 提供了自动配置，你可以直接在应用中使用它。

> [!quote]- 英文原文
> Spring AI provides auto-configuration for the `MongoChatMemoryRepository`, which you can use directly in your application.

```java
@Autowired
MongoChatMemoryRepository chatMemoryRepository;

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

如果你更愿意手动创建 `MongoChatMemoryRepository`，可以通过提供一个 `MongoTemplate` 实例来实现：

> [!quote]- 英文原文
> If you’d rather create the `MongoChatMemoryRepository` manually, you can do so by providing a `MongoTemplate` instance:

```java
ChatMemoryRepository chatMemoryRepository = MongoChatMemoryRepository.builder()
    .mongoTemplate(mongoTemplate)
    .build();

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

### 配置属性（Configuration Properties）

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.memory.repository.mongo.create-indices` | 是否在启动时创建索引。更改 TTL 值会删除 TTL 索引并重新创建它。 | `false` |
| `spring.ai.chat.memory.repository.mongo.ttl` | 写入 MongoDB 的消息的生存时间（TTL），类型为 `Duration`（例如 `30d`）。它仅通过 TTL 索引生效，因此要求 `create-indices=true`。`0` 表示无限期存储消息。 | `0` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.chat.memory.repository.mongo.create-indices` | Whether to create the indices on startup. Changing the TTL value drops the TTL index and recreates it. | `false` |
> | `spring.ai.chat.memory.repository.mongo.ttl` | Time to live (TTL) for messages written in MongoDB, as a `Duration` (for example `30d`). It takes effect only through the TTL index, so it requires `create-indices=true`. `0` stores messages indefinitely. | `0` |

### 集合初始化（Collection Initialization）

消息存储在 `ai_chat_memory` 集合中，MongoDB 会在首次写入时创建该集合。设置 `spring.ai.chat.memory.repository.mongo.create-indices=true` 后，自动配置会在启动时在 `conversationId` 和 `timestamp` 上创建索引，并在设置了 `ttl` 时在 `timestamp` 上创建 TTL 索引。

> [!quote]- 英文原文
> Messages are stored in the `ai_chat_memory` collection, which MongoDB creates on the first write. With `spring.ai.chat.memory.repository.mongo.create-indices=true`, the auto-configuration creates an index on `conversationId` and `timestamp` on startup, and, when `ttl` is set, a TTL index on `timestamp`.

## Redis 聊天记忆存储库（RedisChatMemoryRepository）

> [!warning] 注意
> `RedisChatMemoryRepository`、`AdvancedRedisChatMemoryRepository` 及其自动配置自 2.1.0 起已弃用，并将在 3.0.0 中移除。目前还没有用于 Redis 的会话存储；计划在 3.0.0 之前推出，届时该模块将被移除。

> [!quote]- 英文原文
> `RedisChatMemoryRepository`, `AdvancedRedisChatMemoryRepository` and their auto-configuration are deprecated since 2.1.0 and will be removed in 3.0.0. There is no session store for Redis yet; one is planned before 3.0.0, when this module is removed.

`RedisChatMemoryRepository` 是一个内置实现，使用 Redis Stack（带 Redis Query Engine 和 RedisJSON）存储聊天消息。它适合需要高性能、低延迟的聊天记忆持久化，并可选支持 TTL（生存时间）和高级查询能力的应用。

> [!quote]- 英文原文
> `RedisChatMemoryRepository` is a built-in implementation that uses Redis Stack (with Redis Query Engine and RedisJSON) to store chat messages. It is suitable for applications that require high-performance, low-latency chat memory persistence with optional TTL (time-to-live) support and advanced querying capabilities.

该存储库将消息存储为 JSON 文档，并创建搜索索引以实现高效查询。它还通过 `AdvancedRedisChatMemoryRepository` 接口提供扩展查询能力，可按内容、类型、时间范围和元数据搜索消息。

> [!quote]- 英文原文
> The repository stores messages as JSON documents and creates a search index for efficient querying. It also provides extended query capabilities through the `AdvancedRedisChatMemoryRepository` interface for searching messages by content, type, time range, and metadata.

消息按时间戳升序（从最旧到最新）检索，这是 LLM 对话历史所期望的格式。

> [!quote]- 英文原文
> Messages are retrieved in ascending timestamp order (oldest-to-newest), which is the expected format for LLM conversation history.

首先，将以下依赖添加到项目中：

> [!quote]- 英文原文
> First, add the following dependency to your project:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-chat-memory-repository-redis</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-chat-memory-repository-redis'
}
```

Spring AI 为 `RedisChatMemoryRepository` 提供了自动配置，你可以直接在应用中使用它。

> [!quote]- 英文原文
> Spring AI provides auto-configuration for the `RedisChatMemoryRepository`, which you can use directly in your application.

```java
@Autowired
RedisChatMemoryRepository chatMemoryRepository;

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

如果你更愿意手动创建 `RedisChatMemoryRepository`，可以通过提供一个 `RedisClient` 客户端来实现：

> [!quote]- 英文原文
> If you’d rather create the `RedisChatMemoryRepository` manually, you can do so by providing a `RedisClient` client:

```java
RedisClient jedisClient = RedisClient.builder().hostAndPort("localhost", 6379).build();

ChatMemoryRepository chatMemoryRepository = RedisChatMemoryRepository.builder()
    .jedisClient(jedisClient)
    .indexName("my-chat-index")
    .keyPrefix("my-chat:")
    .timeToLive(Duration.ofHours(24))
    .build();

ChatMemory chatMemory = MessageWindowChatMemory.builder()
    .chatMemoryRepository(chatMemoryRepository)
    .maxMessages(10)
    .build();
```

### 配置属性（Configuration Properties）

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.memory.repository.redis.host` | Redis 服务器主机 | `localhost` |
| `spring.ai.chat.memory.repository.redis.port` | Redis 服务器端口 | `6379` |
| `spring.ai.chat.memory.repository.redis.username` | Redis ACL 用户名 | *无* |
| `spring.ai.chat.memory.repository.redis.password` | Redis 服务器密码 | *无* |
| `spring.ai.chat.memory.repository.redis.index-name` | Redis 搜索索引的名称 | `chat-memory-idx` |
| `spring.ai.chat.memory.repository.redis.key-prefix` | 聊天记忆条目的键前缀 | `chat-memory:` |
| `spring.ai.chat.memory.repository.redis.time-to-live` | 聊天记忆条目的生存时间（例如 `24h`、`30d`） | *不过期* |
| `spring.ai.chat.memory.repository.redis.initialize-schema` | 是否在启动时初始化 Redis 模式 | `true` |
| `spring.ai.chat.memory.repository.redis.max-conversation-ids` | 要返回的对话 ID 最大数量 | `1000` |
| `spring.ai.chat.memory.repository.redis.max-messages-per-conversation` | 每个对话要返回的消息最大数量 | `1000` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.chat.memory.repository.redis.host` | Redis server host | `localhost` |
> | `spring.ai.chat.memory.repository.redis.port` | Redis server port | `6379` |
> | `spring.ai.chat.memory.repository.redis.username` | Redis ACL username | *none* |
> | `spring.ai.chat.memory.repository.redis.password` | Redis server password | *none* |
> | `spring.ai.chat.memory.repository.redis.index-name` | Name of the Redis search index | `chat-memory-idx` |
> | `spring.ai.chat.memory.repository.redis.key-prefix` | Key prefix for chat memory entries | `chat-memory:` |
> | `spring.ai.chat.memory.repository.redis.time-to-live` | Time to live for chat memory entries (e.g., `24h`, `30d`) | *no expiration* |
> | `spring.ai.chat.memory.repository.redis.initialize-schema` | Whether to initialize the Redis schema on startup | `true` |
> | `spring.ai.chat.memory.repository.redis.max-conversation-ids` | Maximum number of conversation IDs to return | `1000` |
> | `spring.ai.chat.memory.repository.redis.max-messages-per-conversation` | Maximum number of messages to return per conversation | `1000` |

### 高级查询（Advanced Querying）

`RedisChatMemoryRepository` 还实现了 `AdvancedRedisChatMemoryRepository`，它提供扩展的查询能力：

> [!quote]- 英文原文
> The `RedisChatMemoryRepository` also implements `AdvancedRedisChatMemoryRepository`, which provides extended query capabilities:

```java
// Cast to access advanced features
AdvancedRedisChatMemoryRepository advancedRepo = (AdvancedRedisChatMemoryRepository) chatMemoryRepository;

// Find messages by type across all conversations
List<MessageWithConversation> userMessages = advancedRepo.findByType(MessageType.USER, 100);

// Find messages containing specific content
List<MessageWithConversation> results = advancedRepo.findByContent("Spring AI", 50);

// Find messages within a time range
List<MessageWithConversation> recentMessages = advancedRepo.findByTimeRange(
    conversationId,
    Instant.now().minus(Duration.ofHours(1)),
    Instant.now(),
    100
);

// Find messages by metadata
List<MessageWithConversation> priorityMessages = advancedRepo.findByMetadata("priority", "high", 50);

// Execute custom Redis queries
List<MessageWithConversation> customResults = advancedRepo.executeQuery("@type:USER @content:Redis", 100);
```

### 元数据字段索引（Metadata Field Indexing）

要支持对自定义元数据字段的高效查询，可以配置元数据字段定义：

> [!quote]- 英文原文
> To enable efficient querying on custom metadata fields, you can configure metadata field definitions:

```properties
spring.ai.chat.memory.repository.redis.metadata-fields[0].name=priority
spring.ai.chat.memory.repository.redis.metadata-fields[0].type=tag
spring.ai.chat.memory.repository.redis.metadata-fields[1].name=score
spring.ai.chat.memory.repository.redis.metadata-fields[1].type=numeric
spring.ai.chat.memory.repository.redis.metadata-fields[2].name=category
spring.ai.chat.memory.repository.redis.metadata-fields[2].type=tag
```

支持的字段类型有：`tag`（用于精确匹配过滤）、`text`（用于全文搜索）和 `numeric`（用于范围查询）。

> [!quote]- 英文原文
> Supported field types are: `tag` (for exact match filtering), `text` (for full-text search), and `numeric` (for range queries).

### 模式初始化（Schema Initialization）

自动配置会在启动时自动创建 Redis 搜索索引（如果它尚不存在）。你可以通过设置 `spring.ai.chat.memory.repository.redis.initialize-schema=false` 来禁用此行为。

> [!quote]- 英文原文
> The auto-configuration will automatically create the Redis search index on startup if it does not already exist. You can disable this behavior by setting `spring.ai.chat.memory.repository.redis.initialize-schema=false`.

### 要求（Requirements）

- Redis Stack 7.0 或更高版本（包含 Redis Query Engine 和 RedisJSON 模块）

- Jedis 客户端库（已作为依赖包含）

> [!quote]- 英文原文
> - Redis Stack 7.0 or higher (includes Redis Query Engine and RedisJSON modules)
>
> - Jedis client library (included as a dependency)

**来源**：[Chat Memory Repositories](https://docs.spring.io/spring-ai/reference/integrations/stores/chat-memory-repositories.html) · Spring AI 2.1.1 · 译于 2026-12-20
