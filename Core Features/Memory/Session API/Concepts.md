---
title: 会话概念
source: https://docs.spring.io/spring-ai/reference/memory/session/concepts.html
source_title: Session Concepts
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 会话概念（Session Concepts）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

四个概念描述了对话如何存储和读取：会话、它的事件、事件构成的轮次，以及模型所看到的日志视图。

> [!quote]- 英文原文
> Four concepts describe how a conversation is stored and read: the session, its events, the turns they form, and the view of the log the model sees.

![核心会话类型](<assets/Concepts 01.svg>)

*图 1 — 核心会话类型（The core session types）*

## 会话（Session）

`Session` 是一段连续对话的身份标识。它是一个不可变的值，只保存元数据；事件则单独存储，并按需读取。

> [!quote]- 英文原文
> A `Session` is the identity of one continuous conversation. It is an immutable value that holds only metadata; the events are stored separately and read on demand.

| 字段 | 说明 |
| --- | --- |
| `id` | 会话的标识符：由请求提供，或使用随机 UUID。 |
| `createdAt` | 会话创建的时间。 |
| `expiresAt` | 会话到期的时间。服务创建的会话始终有到期时间：要么是请求中的 `timeToLive`，要么是服务默认的 60 天。直接构建的 `Session` 没有到期时间，因此永不过期，除非其构建器设置了到期时间。 |
| `metadata` | 任意元数据：所有者、agent 属性、标签，以及应用添加的任何内容。 |

> [!quote]- 英文原文
> | Field | Description |
> | --- | --- |
> | `id` | The session’s identifier: the request’s, or a random UUID. |
> | `createdAt` | When the session was created. |
> | `expiresAt` | When the session expires. A session the service creates always has one: the request’s `timeToLive`, or the service’s default of 60 days. A `Session` built directly has none, so it never expires, unless its builder sets one. |
> | `metadata` | Arbitrary metadata: the owner, the agent attributes, tags, and whatever the application adds. |

会话没有所有者字段。它属于谁，是其元数据中的一个属性，沿用 Spring Session 主体名称索引的形式：每个存储库都会为 `SessionAttributes.PRINCIPAL_NAME` 建立索引，因此 `findByMetadata(SessionAttributes.PRINCIPAL_NAME, "alice")` 会列出一个用户的会话。`SessionAttributes.AGENT_NAME`、`AGENT_VERSION` 和 `AGENT_MODEL` 用于标注会话运行的 agent，以供列表展示和 UI 使用；`SessionAttributes.agentName(session)` 可将它们读回。

> [!quote]- 英文原文
> A session has no owner field. Who it belongs to is an attribute of its metadata, in the shape of Spring Session’s principal-name index: every store indexes `SessionAttributes.PRINCIPAL_NAME`, so `findByMetadata(SessionAttributes.PRINCIPAL_NAME, "alice")` lists a user’s sessions. `SessionAttributes.AGENT_NAME`, `AGENT_VERSION` and `AGENT_MODEL` label the agent a session runs, for listings and a UI; `SessionAttributes.agentName(session)` reads them back.

```java
Session session = sessionService.create(CreateSessionRequest.builder()
    .id("session-abc")                       // optional: a random UUID otherwise
    .timeToLive(Duration.ofDays(7))          // optional: the service's default otherwise
    .metadata(SessionAttributes.PRINCIPAL_NAME, "alice")
    .metadata(SessionAttributes.AGENT_NAME, "support")
    .build());
```

若使用已被占用的 id 调用 `create`，会抛出 `SessionAlreadyExistsException`，并且已有会话保持不变：两个并发使用同一 id 创建的调用方，一个会得到会话，另一个会得到异常，因此后者可以读取前者创建的会话。

> [!quote]- 英文原文
> A `create` for an id that is taken throws `SessionAlreadyExistsException`, and the existing session is left untouched: two callers that create the same id concurrently get one session and one exception, so the second can read what the first created.

## 会话事件（SessionEvent）

`SessionEvent` 是一个带有 `EventType` 的不可变值。`MESSAGE` 事件包装一条 Spring AI `Message`，只补充消息有意省略的内容：身份标识、归属、顺序和框架标志。其他每种事件类型都在同一日志中记录运行时状态，并通过 `payload` map 携带数据，而不是携带消息。

> [!quote]- 英文原文
> A `SessionEvent` is an immutable value with an `EventType`. A `MESSAGE` event wraps a Spring AI `Message` and adds only what the message intentionally omits: identity, ownership, ordering and framework flags. Every other event type records runtime state in the same log and carries its data in a `payload` map instead of a message.

| 字段 | 说明 |
| --- | --- |
| `id` | 事件的标识，默认是随机 UUID。事件 id 在所有会话中唯一。 |
| `sessionId` | 事件所属的会话。 |
| `timestamp` | 事件被记录的时间，默认为 `Instant.now()`。 |
| `type` | 事件记录的内容类型；默认值为 `MESSAGE`，表示一条对话消息。 |
| `message` | `MESSAGE` 事件所携带的 Spring AI 消息。对不含消息的事件调用 `getMessage()` 会抛出异常；请先用 `hasMessage()` 检查。 |
| `payload` | 非消息事件的 JSON 可序列化数据；消息事件的该字段为空。 |
| `metadata` | 框架标志，例如 `METADATA_SYNTHETIC`、`METADATA_COMPACTION_SOURCE` 和 `METADATA_COMPACTION_ID`，以及应用添加的任何内容。 |

> [!quote]- 英文原文
> | Field | Description |
> | --- | --- |
> | `id` | The event’s identity, a random UUID by default. Event ids are unique across sessions. |
> | `sessionId` | The session the event belongs to. |
> | `timestamp` | When the event was recorded, `Instant.now()` by default. |
> | `type` | What the event records; `MESSAGE`, the default, for a conversation message. |
> | `message` | The Spring AI message of a `MESSAGE` event. `getMessage()` throws for an event without one; test with `hasMessage()` first. |
> | `payload` | The JSON-serializable data of an event that is not a message; empty for a message event. |
> | `metadata` | Framework flags such as `METADATA_SYNTHETIC`, `METADATA_COMPACTION_SOURCE` and `METADATA_COMPACTION_ID`, and whatever the application adds. |

事件一经追加便不再更改。压缩不会标记或移动事件：它会追加一个 `COMPACTION` 事件，由此定义之后的视图（参见[[Concepts#活动视图（The active view）|活动视图]]）。

> [!quote]- 英文原文
> An event is appended once and never changed. Compaction does not flag or move it: it appends a `COMPACTION` event that defines the view from then on (see [[Concepts#活动视图（The active view）|The active view]]).

```java
// A message event, timestamped now
SessionEvent event = SessionEvent.builder()
    .sessionId(sessionId)
    .message(new UserMessage("Hello"))
    .build();

// With metadata and a deterministic timestamp
SessionEvent custom = SessionEvent.builder()
    .sessionId(sessionId)
    .timestamp(Instant.parse("2026-06-01T12:00:00Z"))
    .message(new AssistantMessage("Response"))
    .metadata("model", "gpt-5.4-mini")
    .build();

// An event of the application's own: no message, a payload instead
SessionEvent progress = SessionEvent.builder()
    .sessionId(sessionId)
    .type(EventType.of("MY_APP.PROGRESS"))
    .payload("step", "research")
    .build();
```

### 事件类型（Event types）

`EventType` 是开放式的：类型就是它的名称。已知的内置类型有表示对话消息的 `MESSAGE`，以及表示压缩边界的 `COMPACTION`，后者的 payload 是 `CompactionBoundary`。应用可以通过 `EventType.of("MY_APP.PROGRESS")` 定义自己的类型：可包含大写字母、数字、下划线和点，最多 64 个字符。每个存储库都会保留名称，按类型过滤对任何类型都有效；只有 `MESSAGE` 事件会参与提示词组装和压缩。

> [!quote]- 英文原文
> `EventType` is open: a type is its name. The well-known types are `MESSAGE`, a conversation message, and `COMPACTION`, a compaction boundary whose payload is a `CompactionBoundary`. An application defines its own with `EventType.of("MY_APP.PROGRESS")`: upper case, digits, underscores and dots, at most 64 characters. Every store keeps the name and a filter by type works for any of them; only `MESSAGE` events take part in prompt assembly and compaction.

`EventType.canCarryMessage()` 表示该类型的事件是否携带消息。`SessionService.getMessages()` 和 `getActiveMessages()` 会跳过不携带消息的事件。

> [!quote]- 英文原文
> `EventType.canCarryMessage()` says whether an event of the type holds a message. `SessionService.getMessages()` and `getActiveMessages()` skip the events that do not.

### 消息类型（Message types）

| 消息 | 合成 | 含义 | 压缩 |
| --- | --- | --- | --- |
| `UserMessage` | 否 | 真实的用户输入；它会开启一个轮次 | 随其轮次一起被覆盖 |
| `AssistantMessage` | 否 | agent 的回复，可能带有工具调用 | 随其轮次一起被覆盖，绝不会与其工具结果分离 |
| `ToolResponseMessage` | 否 | 工具的输出 | 随其轮次一起被覆盖 |
| `SystemMessage` | 否 | 存储的系统提示词：属于配置而非对话；存储一条需主动启用 | 最新的系统消息固定在视图最前面，较早的系统消息会被覆盖；绝不会被摘要。参见[[System Messages]] |
| `UserMessage` | 是 | 开启摘要轮次的影子提示词 | 由普通窗口固定；被下一个摘要替换并覆盖 |
| `AssistantMessage` | 是 | 结束摘要轮次的摘要 | 同上；其文本作为先前摘要输入下一次摘要生成 |

> [!quote]- 英文原文
> | Message | Synthetic | Meaning | Compaction |
> | --- | --- | --- | --- |
> | `UserMessage` | no | Real user input; it starts a turn | Covered with its turn |
> | `AssistantMessage` | no | The agent’s reply, with or without tool calls | Covered with its turn, never separated from its tool results |
> | `ToolResponseMessage` | no | A tool’s output | Covered with its turn |
> | `SystemMessage` | no | A stored system prompt: configuration, not conversation; storing one is opt-in | The latest one is pinned first in the view, earlier ones are covered; never summarized. See [[System Messages]] |
> | `UserMessage` | yes | The shadow prompt that opens a summary turn | Pinned by a plain window; replaced and covered by the next summary |
> | `AssistantMessage` | yes | The summary that closes a summary turn | As above; its text is fed to the next summary as the prior summary |

`SessionEvent.isSynthetic()` 对于压缩写入的事件为 `true`；`EventFilter.excludeSynthetic(true)` 可在读取时隐藏这些事件。

> [!quote]- 英文原文
> `SessionEvent.isSynthetic()` is `true` for the events a compaction wrote; `EventFilter.excludeSynthetic(true)` hides them from a read.

## 轮次（Turn）

轮次是对话的原子单位：一条用户消息，加上直到下一条用户消息之前的所有内容，即助手回复、工具调用和工具结果。它也是[[Chat Memory (Legacy)|对话记忆]]进行淘汰时所使用的单位；一次 `ChatClient` 调用连同其工具往返所产生的全部内容也构成一个轮次，而其中一次模型调用称为一轮（round）。

> [!quote]- 英文原文
> A turn is the atomic unit of a conversation: one user message plus everything up to the next user message, that is, the assistant replies, the tool calls and the tool results. It is the unit [[Chat Memory (Legacy)|chat memory]] evicts by too, and what one `ChatClient` call with its tool rounds amounts to; one model call within it is a round.

```
Turn 1: [USER "What is Spring AI?"]  [ASSISTANT "Spring AI is..."]
Turn 2: [USER "Can it use tools?"]   [ASSISTANT (tool call)]  [TOOL result]  [ASSISTANT "Yes, ..."]
Turn 3: [USER "Show me an example"]  [ASSISTANT "Here is..."]
```

按轮次而不是消息数量来处理，可以避免压缩把一个工具调用与其结果拆开，或覆盖回复却保留引发该回复的问题。读取也遵循同样的规则：`lastN` 窗口会向前扩展到其所在轮次的起点（`SessionEvent.isTurnStart()` 标记用户消息），因此根据窗口构建的提示词也不会从轮次中途开始。`CompactionRequest.currentTurnCount()` 统计非合成的用户消息，因此摘要轮次的影子提示词不会虚增 `TurnCountTrigger` 看到的计数。

> [!quote]- 英文原文
> Working with turns rather than message counts keeps a compaction from splitting a tool call and its result, or from covering a reply while keeping the question that prompted it. Reads follow the same rule: a `lastN` window is extended back to the start of the turn it lands in (`SessionEvent.isTurnStart()` marks the user messages), so a prompt built from a window never begins mid-turn either. `CompactionRequest.currentTurnCount()` counts the non-synthetic user messages, so the shadow prompt of a summary turn does not inflate the count a `TurnCountTrigger` sees.

## 活动视图（The active view）

日志是仅追加的：事件一经追加，就不再被编辑、移动或标记。随时间变化的是**视图**，即日志中发送给模型的那一部分。压缩会追加一个 `COMPACTION` 边界事件，它按 id 列出视图起始所包含的事件：固定的事件（最新的已存储系统消息；对于普通窗口，还包括先前的摘要）、代替被覆盖内容的摘要事件，以及保留的近期事件。边界之后追加的所有内容也都在视图中；在此之前的所有其他内容都已被**覆盖**。

> [!quote]- 英文原文
> The log is append-only: an event is appended once and never edited, moved or flagged. What changes over time is the **view**, the part of the log that is sent to the model. A compaction appends a `COMPACTION` boundary event that names, by id, the events the view starts with: the pinned events (the latest stored system message and, for a plain window, the earlier summary), the summary events that stand in for what was covered, and the preserved recent events. Everything appended after the boundary is in the view too; everything else before it is **covered**.

![事件的生命周期](<assets/Concepts 02.svg>)

*图 2 — 事件的生命周期（The lifecycle of an event）*

- **在视图中：** 属于上下文窗口的一部分。

- **已覆盖：** 最新的边界没有列出它，例如旧的轮次、被更新的系统消息取代的已存储系统消息，或被更新的摘要替换的摘要。后续边界只会列出其压缩时所在视图中的事件，因此已覆盖的事件会保持覆盖状态。它仍留在日志中，`EventFilter.all()` 仍然可以读到它。

- **已消失：** 仅当通过 `delete` 或 `deleteExpiredSessions` 删除整个会话时才会如此。压缩从不会删除事件。

> [!quote]- 英文原文
> - **In the view:** part of the context window.
>
> - **Covered:** the newest boundary does not name it: an old turn, a stored system message superseded by a newer one, or a summary that a newer summary replaces. A later boundary only ever names events from the view it compacted, so a covered event stays covered. It stays in the log, where `EventFilter.all()` still reads it.
>
> - **Gone:** only when the whole session is deleted, with `delete` or `deleteExpiredSessions`. Compaction never deletes.

视图是一种投影。使用 `EventFilter.active()` 读取时，会按最新边界列出的顺序返回其中指定的事件，随后返回自该边界以来追加的所有事件；`CompactionBoundary.project(log)` 是参考实现。视图就是对话：边界列出的是消息事件，因此在其之前记录的其他类型事件不在视图中，而在其后记录的其他类型事件则在视图中。若要读取运行时状态，请从日志中读取，使用 `eventTypes` 且不要使用视图。

> [!quote]- 英文原文
> The view is a projection. A read with `EventFilter.active()` returns the events the newest boundary names, in its order, followed by everything appended since; `CompactionBoundary.project(log)` is the reference implementation. The view is the conversation: a boundary names message events, so an event of another type logged before it is not in the view, while one logged after it is. Read runtime state from the log, with `eventTypes` and without the view.

## SessionService（SessionService）

`SessionService` 是应用和 advisor 使用的 API；`DefaultSessionService` 在 `SessionRepository` 之上实现它。会话从创建到清理的流程如下，可由任意集成、你自己的循环或 `ChatClient` advisor 驱动：

> [!quote]- 英文原文
> `SessionService` is the API an application and the advisors use; `DefaultSessionService` implements it on top of a `SessionRepository`. A session from creation to cleanup, driven by any integration, your own loop or the `ChatClient` advisors:

![会话从创建到清理](<assets/Concepts 03.svg>)

*图 3 — 会话从创建到清理（A session from creation to cleanup）*

```java
SessionService sessionService = DefaultSessionService.builder()
    .sessionRepository(InMemorySessionRepository.builder().build())
    .defaultTimeToLive(Duration.ofDays(30))    // 60 days by default
    .allowSystemMessages(false)                // the default; see System Messages
    .build();

// 1. Create
Session session = sessionService.create(CreateSessionRequest.builder().build());

// 2. Append events; the shorthand wraps a Message in a SessionEvent
sessionService.appendMessage(session.id(), new UserMessage("What is Spring AI?"));
sessionService.appendMessage(session.id(), new AssistantMessage("Spring AI is..."));

// 3. The active view, as messages for a prompt
List<Message> history = sessionService.getActiveMessages(session.id());

// 4. The whole log, as events
List<SessionEvent> log = sessionService.getEvents(session.id(), EventFilter.all());

// 5. Compact when a trigger fires
sessionService.compact(session.id(), new TurnCountTrigger(20),
        WindowCompactionStrategy.builder().lastTurns(10).build());

// 6. Delete one session, or every expired one from a scheduler
sessionService.delete(session.id());
int removed = sessionService.deleteExpiredSessions(Instant.now());
```

| 方法 | 说明 |
| --- | --- |
| `create(CreateSessionRequest)` | 使用请求中的 id、存活时间和元数据创建一个会话。若 id 已被占用，则抛出 `SessionAlreadyExistsException`。 |
| `findOrCreate(CreateSessionRequest)` | 返回具有请求 id 的会话；若不存在，则根据请求创建。首次并发使用时是安全的：以已存储的会话为准。 |
| `findById(id)` | 返回该会话，不存在则为 `null`。 |
| `findByMetadata(name, value)` | 返回在已建立索引的键下、其元数据保存了指定值的会话，最旧的在前。 |
| `appendEvent(event)`, `appendMessage(id, message)` | 向日志追加一个事件。除非设置了 `allowSystemMessages(true)`，否则 `SystemMessage` 会被拒绝。 |
| `appendEvents(id, events, expectedVersion)`, `getEventVersion(id)` | 仅当日志的版本仍是读取时的版本时，一次性追加多个事件；若版本已变化则返回 `false`。每追加一个新事件，版本都会前进；每个成功批次只前进一次。参见[[Concepts#乐观并发（Optimistic concurrency）\|乐观并发]]。 |
| `getEvents(id, filter)`, `getEvents(id)` | 返回[[Event Filtering]]选出的事件，按日志顺序排列；未提供过滤器时返回整个日志。 |
| `getMessages(id)`, `getActiveMessages(id)` | 返回整个日志中的消息，或活动视图中的消息。 |
| `searchEvents(id, query)` | 返回在整个日志中通过关键词搜索找到的消息事件，每次返回一页；参见[[Recall]]。 |
| `compact(id, trigger, strategy)` | 在活动视图上评估触发器；当触发器触发时，运行策略并记录结果。参见[[Compaction]]。 |
| `delete(id)` | 删除该会话及其事件。不会留下墓碑记录。 |
| `deleteExpiredSessions(before)` | 删除在该时间点之前过期的所有会话及其事件，并返回删除的数量。会话不会被自动清扫：请从调度器调用此方法。 |

> [!quote]- 英文原文
> | Method | Description |
> | --- | --- |
> | `create(CreateSessionRequest)` | Creates a session with the request’s id, time to live and metadata. Throws `SessionAlreadyExistsException` for a taken id. |
> | `findOrCreate(CreateSessionRequest)` | The session with the request’s id, created from the request when there is none. Safe under concurrent first use: the stored session wins. |
> | `findById(id)` | The session, or `null`. |
> | `findByMetadata(name, value)` | The sessions whose metadata holds the value under an indexed key, oldest first. |
> | `appendEvent(event)`, `appendMessage(id, message)` | Appends an event to the log. A `SystemMessage` is rejected unless `allowSystemMessages(true)` is set. |
> | `appendEvents(id, events, expectedVersion)`, `getEventVersion(id)` | Appends several events at once, only if the log’s version is still the one read; `false` when it moved. The version advances on every append of a new event and once per successful batch. See [[Concepts#乐观并发（Optimistic concurrency）\|Optimistic concurrency]]. |
> | `getEvents(id, filter)`, `getEvents(id)` | The events a [[Event Filtering]] selects, in log order; the whole log without one. |
> | `getMessages(id)`, `getActiveMessages(id)` | The messages of the whole log, or of the active view. |
> | `searchEvents(id, query)` | The message events a keyword search finds in the whole log, a page at a time; see [[Recall]]. |
> | `compact(id, trigger, strategy)` | Evaluates the trigger on the active view and, when it fires, runs the strategy and records the result. See [[Compaction]]. |
> | `delete(id)` | Deletes the session and its events. There is no tombstone. |
> | `deleteExpiredSessions(before)` | Deletes every session that expired before the instant, with their events, and returns the count. Sessions are not swept automatically: call it from a scheduler. |

### 幂等追加（Idempotent appends）

对已提交的 id 重试 `appendEvent` 是一次空操作，不会报错，也不会产生重复事件，并且不会推进日志的版本。`InMemorySessionRepository` 会在会话的事件中检查该 id；`JdbcSessionRepository` 会在插入前查询它。在 JDBC 存储中，事件 id 是整个事件表的主键，因此复用属于另一个会话的 id 会抛出 `IllegalStateException`，而不会被当作重放。默认 id 是随机 UUID，所以只有当调用方自行提供 id 时才会出现此问题。

> [!quote]- 英文原文
> A retried `appendEvent` for an id that was already committed is a no-op, not an error or a duplicate, and does not advance the log’s version. `InMemorySessionRepository` checks the session’s events for the id; `JdbcSessionRepository` looks it up before inserting. In the JDBC store the event id is the primary key of the whole event table, so reusing an id that belongs to another session throws `IllegalStateException` rather than being treated as a replay. The default id is a random UUID, so this only matters when a caller supplies its own ids.

### 乐观并发（Optimistic concurrency）

`SessionRepository.getEventVersion(sessionId)` 是一个计数器，每追加一个新事件以及每次成功调用 `appendEvents` 时都会递增。`getEventVersion` 和 `appendEvents` 这两个方法也在 `SessionService` 上提供，含义相同，因此任何基于日志构建的功能都可以像压缩那样写入：读取版本，读取写入所依赖的内容，然后调用 `appendEvents(sessionId, events, expectedVersion)`，若返回 `false` 就再次读取。`DefaultSessionService.compact` 会先读取该版本，再读取最新边界，然后读取视图，根据策略结果构建边界事件和摘要事件，并将该版本传给 `appendEvents(sessionId, events, expectedVersion)`。如果在此期间另一个写入者更改了日志，compare-and-swap 会返回 `false`。如果期间出现了更新的边界，本次结果会被丢弃：因为它基于的视图已不复存在。如果期间发生的是追加，结果会进行变基（rebase）：自读取视图以来追加的事件会原样并入保留的尾部，同一份摘要保持不变，并重试写入，最多两次。因此，一次追加不会白白浪费摘要，压缩也绝不会覆盖模型原本即将看到的内容；只有当某个会话持续抢先于写入时，本次压缩才会退让，等待下一轮处理。

> [!quote]- 英文原文
> `SessionRepository.getEventVersion(sessionId)` is a counter that advances on every append of a new event and on every successful `appendEvents` call. Both are on `SessionService` too, with the same meaning, so anything built on the log can write the same way compaction does: read the version, read what the write depends on, then `appendEvents(sessionId, events, expectedVersion)`, and read again on `false`. `DefaultSessionService.compact` reads it, then the newest boundary, then the view, builds the boundary and the summary events from the strategy’s result, and passes the version to `appendEvents(sessionId, events, expectedVersion)`. When another writer changed the log in between, the compare-and-swap returns `false`. If a newer boundary landed, this result is dropped: it stands on a view that is gone. If it was an append, the result is rebased: the events appended since the view was read join the preserved tail verbatim, the same summary stands, and the write is retried, twice at most. So an append does not waste the summary, a compaction never covers what the model was about to see, and only a session that keeps overtaking the write makes it stand down until the next pass.

### 排序（Ordering）

事件按插入顺序返回，而不是按挂钟时间戳排序。JDBC 存储库为此维护一个单调递增的 `seq` 列，因此压缩写入的摘要事件虽然以压缩时间作为时间戳，仍位于边界为其指定的位置。

> [!quote]- 英文原文
> Events are returned in insertion order, not by wall-clock timestamp. The JDBC repository keeps a monotonic `seq` column for this, so the summary events a compaction writes, stamped with the compaction time, sit where the boundary places them.

**来源**：[Session Concepts](https://docs.spring.io/spring-ai/reference/memory/session/concepts.html) · Spring AI 2.1.1 · 译于 2026-12-20
