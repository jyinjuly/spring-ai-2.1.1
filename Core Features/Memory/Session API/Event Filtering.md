---
title: 事件过滤
source: https://docs.spring.io/spring-ai/reference/memory/session/event-filter.html
source_title: Event Filtering
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 事件过滤（Event Filtering）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`EventFilter` 决定 `SessionService.getEvents(id, filter)` 返回的内容：是完整日志还是活动视图、包含哪些事件类型与消息类型、是否包含合成的摘要事件，以及窗口范围。它是读取侧的过滤器：被它排除的事件仍留在日志中，只是不出现在返回结果里。

> [!quote]- 英文原文
> `EventFilter` selects what `SessionService.getEvents(id, filter)` returns: the whole log or the active view, which event and message types, whether the synthetic summary events are included, and a window. It is a read-side filter: an event it excludes stays in the log and is only left out of the result.

## 快捷方式（Shortcuts）

```java
// Every event of the log, boundaries and covered events included
sessionService.getEvents(id, EventFilter.all());

// The message events of the active view: the context window
sessionService.getEvents(id, EventFilter.active());

// The newest 20 events, extended to the start of the turn the window lands in
sessionService.getEvents(id, EventFilter.lastN(20));
```

## 构建器（Builder）

```java
EventFilter filter = EventFilter.builder()
    .activeView(true)                                         // the view instead of the log
    .messageTypes(Set.of(MessageType.USER, MessageType.ASSISTANT))
    .eventTypes(Set.of(EventType.MESSAGE))                   // any type, your own included
    .excludeSynthetic(true)                                   // no summary events
    .lastN(50)                                                // window: the newest 50 matches, whole turns
    .build();

EventFilter again = filter.toBuilder().lastN(10).build();
```

| 字段 | 类型 | 描述 |
| --- | --- | --- |
| `activeView` | `boolean` | 为 `true` 时，过滤器作用于最新压缩边界所定义的活动视图：先是固定事件、摘要事件和保留事件，然后是自那以后追加的所有事件，而不是整个日志。`EventFilter.active()` 会设置它。 |
| `messageTypes` | `Set<MessageType>` | 只保留携带这些类型消息的事件。空集合表示不限制。 |
| `eventTypes` | `Set<EventType>` | 只保留这些类型的事件，包括应用程序自定义的类型（`EventType.of("MY_APP.PROGRESS")`）。空集合表示所有类型。`EventFilter.active()` 会设置 `MESSAGE`。 |
| `excludeSynthetic` | `boolean` | 为 `true` 时，压缩所写入的合成事件会被排除。 |
| `window` | `EventFilter.Window` | 默认的 `Window.ALL`，或由构建器的 `lastN(n)` 设置的 `Window.last(n)`；`n` 必须为正数。 |

> [!quote]- 英文原文
> | Field | Type | Description |
> | --- | --- | --- |
> | `activeView` | `boolean` | When `true`, the filter applies to the active view the newest compaction boundary defines, pinned events, summary and preserved events first, then everything appended since, instead of the whole log. `EventFilter.active()` sets it. |
> | `messageTypes` | `Set<MessageType>` | Keeps only the events that carry a message of these types. An empty set means no restriction. |
> | `eventTypes` | `Set<EventType>` | Keeps only the events of these types, an application’s own (`EventType.of("MY_APP.PROGRESS")`) included. An empty set means every type. `EventFilter.active()` sets `MESSAGE`. |
> | `excludeSynthetic` | `boolean` | When `true`, the synthetic events a compaction wrote are left out. |
> | `window` | `EventFilter.Window` | `Window.ALL`, the default, or `Window.last(n)`, which the builder’s `lastN(n)` sets; `n` must be positive. |

视图在各项条件之前生效，随后应用各项条件，最后对匹配的事件应用窗口。

> [!quote]- 英文原文
> The criteria apply first, the view before them, and the window last, to the events that matched.

![一次读取如何得到应答](<assets/Event Filtering 01.svg>)

*图 1 — 一次读取如何得到应答（How a read is answered）*

## 窗口保持轮次完整（Windows keep turns whole）

`lastN` 窗口只是一个下界。当它最旧的事件不是[[Concepts#轮次（Turn）|轮次起点]]时，窗口会向前扩展到它之前最近的轮次起点，因此结果绝不会以一条问题被截断的助手回复、一条缺少对应工具调用的工具结果，或一个缺少其影子提示词的摘要开头。于是，工具调用绝不会在没有其结果的情况下返回，而由该窗口构建的提示词也是每个提供方都能接受的。

> [!quote]- 英文原文
> A `lastN` window is a lower bound. When its oldest event is not a [[Concepts#轮次（Turn）|turn start]], the window is extended back to the nearest turn start before it, so the result never begins with an assistant reply whose question was cut off, a tool result without its tool call, or a summary without its shadow prompt. A tool call is therefore never returned without its results, and a prompt built from the window is one every provider accepts.

```
log:          U1 A1 U2 A2[tool call] T2[result] A2'
lastN(2):     U2 A2[tool call] T2[result] A2'      extended from "T2 A2'" to the turn start
lastN(5):     U1 A1 U2 A2[tool call] T2[result] A2'
```

该扩展最多限于一个轮次，在无法适用时会被跳过：如果窗口落在第一轮之前的前置事件中，或者 `messageTypes` 过滤器隐藏了用户消息，则返回普通窗口。大于日志的窗口会返回整个日志。

> [!quote]- 英文原文
> The extension is bounded by one turn and skipped when it cannot apply: a window that lands in a preamble of events before the first turn, or a `messageTypes` filter that hides the user messages, returns the plain window. A window larger than the log returns the log.

`EventFilter.apply(events)` 是整个读取过程的参考实现，适用于以列表形式持有的日志；JDBC 存储库把条件和窗口下推到 SQL，并在窗口落在轮次中间时，用一次有界的额外查询来扩展窗口。

> [!quote]- 英文原文
> `EventFilter.apply(events)` is the reference implementation of the whole read, for a log held as a list; the JDBC repository pushes the criteria and the window down to SQL and extends the window with one bounded extra query when it lands mid-turn.

## 合并过滤器（Merging filters）

`EventFilter.merge(other)` 合并两个过滤器：另一个过滤器的类型和窗口会替换当前过滤器的对应设置，但 `Window.ALL` 不会改变窗口；两个标志按逻辑或组合，因此任意一侧都可以选择启用。`SessionMemoryAdvisor` 以这种方式把[[ChatClient Integration#每次请求的过滤器（Per-request filter）|每次请求的过滤器]]合并到它自身的过滤器之上，并且总是合并 `EventFilter.active()`，因此提示词永远不会看到已被压缩覆盖的事件。

> [!quote]- 英文原文
> `EventFilter.merge(other)` combines two filters: the other filter’s types and window replace this filter’s, except that a `Window.ALL` leaves the window alone, and the two flags are OR-ed so either side can opt in. `SessionMemoryAdvisor` merges a [[ChatClient Integration#每次请求的过滤器（Per-request filter）|per-request filter]] over its own this way, and always merges in `EventFilter.active()` so the prompt never sees the events a compaction covered.

```java
EventFilter merged = EventFilter.lastN(50).merge(EventFilter.lastN(5));
// merged.window() == Window.last(5): the request-level window wins

EventFilter view = EventFilter.lastN(50).merge(EventFilter.active());
// the window stays, the view flag and the MESSAGE type come in
```

## 存储的内容（What is stored）

`EventFilter` 决定一次读取返回什么。而最初存储哪些内容则由写入侧决定：`SessionMemoryAdvisor` 上的 `MessageFilter` 指定哪些消息会被持久化；参见[[ChatClient Integration#存储的内容（What is stored）|存储的内容]]。

> [!quote]- 英文原文
> `EventFilter` decides what a read returns. What is stored in the first place is decided on the write side: `MessageFilter` on the `SessionMemoryAdvisor` says which messages are persisted at all; see [[ChatClient Integration#存储的内容（What is stored）|What is stored]].

**来源**：[Event Filtering](https://docs.spring.io/spring-ai/reference/memory/session/event-filter.html) · Spring AI 2.1.1 · 译于 2026-12-20
