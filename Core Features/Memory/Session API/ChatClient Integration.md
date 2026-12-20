---
title: ChatClient 集成
source: https://docs.spring.io/spring-ai/reference/memory/session/chat-client.html
source_title: ChatClient Integration
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# ChatClient 集成（ChatClient Integration）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`SessionAdvisors` 将会话接入 `ChatClient`，因此应用代码永远不必手动加载或追加历史。`ChatClient` 只是会话之上的一个编排框架（harness），它本身是无状态的：advisors 读取视图并追加事件，会话则保存状态。`SessionAdvisors` 会构建两个 advisor，分别对应一次 `ChatClient` 调用的两个位置：

> [!quote]- 英文原文
> `SessionAdvisors` wires a session into a `ChatClient`, so application code never loads or appends history by hand. The `ChatClient` is one harness on the session, stateless by itself: the advisors read the view and append events, the session keeps the state. `SessionAdvisors` builds two advisors, one for each place a `ChatClient` call has:

- `SessionMemoryAdvisor` 在每次模型调用时工作，位于工具调用循环内部。它会把活动视图加载到提示词中，并存储请求的用户消息或工具结果，以及模型的回复。

- `SessionTurnAdvisor` 在每次 `ChatClient` 调用时工作，位于循环外部，因此无论循环如何结束，它都能看到该调用的最终响应。一次调用就是会话的一个[[Concepts#轮次（Turn）|轮次]]：用户消息、各工具轮次以及回复。它在首次使用时创建会话，存储未经过模型轮次便结束的工具循环所产生的结果，并在调用返回后压缩会话。

> [!quote]- 英文原文
> - `SessionMemoryAdvisor` works on each model call, inside the tool-calling loop. It loads the active view into the prompt and stores the request’s user message or tool results and the model’s reply.
>
> - `SessionTurnAdvisor` works on each `ChatClient` call, outside the loop, so it sees the call’s final response however the loop ended. A call is one [[Concepts#轮次（Turn）|turn]] of the session: the user message, the tool rounds and the reply. It creates the session on first use, stores the results of a tool loop that ended without a model round, and compacts the session once the call has returned.

各自单独使用时：

| 注册方式 | 获得的效果 |
| --- | --- |
| 两者都通过 `SessionAdvisors` 注册 | 会话：历史记录、压缩，以及循环在没有模型轮次的情况下结束时产生的结果。 |
| 仅 `SessionMemoryAdvisor` | 有历史记录，但没有压缩；`returnDirect` 工具的结果不会被存储。 |
| 仅 `SessionTurnAdvisor` | 不会获得任何对话内容：它不存储消息。 |

> [!quote]- 英文原文
> What each gives on its own:
>
> | Registered | You get |
> | --- | --- |
> | Both, through `SessionAdvisors` | The session: history, compaction, and the results of a loop that ended without a model round. |
> | `SessionMemoryAdvisor` alone | The history, without compaction; a `returnDirect` tool’s results are not stored. |
> | `SessionTurnAdvisor` alone | Nothing of the conversation: it stores no messages. |

两者都位于 `spring-ai-session-advisor` 中；核心模块不依赖 `ChatClient`。

> [!quote]- 英文原文
> Both live in `spring-ai-session-advisor`; the core module has no dependency on `ChatClient`.

![围绕工具调用循环的会话 advisors](<assets/ChatClient Integration 01.png>)

*图 1 — 围绕工具调用循环的会话 advisors（The session advisors around the tool-calling loop）*

## advisor 的作用（What the advisors do）

![一次经过会话 advisor 的 ChatClient 调用](<assets/ChatClient Integration 02.svg>)

*图 2 — 一次经过会话 advisor 的 ChatClient 调用（A ChatClient call through the session advisors）*

在每次模型调用时，memory advisor 会：

1. 从 `SESSION_ID_CONTEXT_KEY` 中解析会话 id；每个请求都必须包含该键，若会话不存在，则创建会话。advisor 创建的会话会获得 `SESSION_METADATA_CONTEXT_KEY` 中指定的元数据，例如 [[Concepts#会话（Session）|agent 属性]]。

2. 使用配置的 `eventFilter` 读取活动视图；该过滤器会与按请求指定的过滤器合并，并且始终限制在视图内：已被压缩涵盖的事件绝不会进入提示词。

3. 构建提示词：首先放入已存储的最新系统消息（如有）以及请求中的系统消息，完全重复的内容只放一次；然后放入请求尚未携带的历史记录；最后放入请求自身的消息。从工具循环的第二轮开始，循环的提示词已经携带到目前为止的轮次内容，因此只前置该内容之前的历史记录。

4. 存储请求末尾的用户消息（受 `MessageFilter` 约束）；其工具结果则始终存储。

5. 模型响应后，存储回复（受 `MessageFilter` 约束），但带有工具调用的回复除外，这类回复始终会被存储。

> [!quote]- 英文原文
> On every model call the memory advisor:
>
> 1. Resolves the session id from `SESSION_ID_CONTEXT_KEY`, which must be present on every request, and creates the session if it does not exist. A session the advisor creates gets the metadata of `SESSION_METADATA_CONTEXT_KEY`, such as the [[Concepts#会话（Session）|agent attributes]].
>
> 2. Reads the active view with the configured `eventFilter`, merged with a per-request one, and always within the view: the events a compaction covered never reach the prompt.
>
> 3. Builds the prompt: the latest stored system message, if any, and the request’s system messages first, exact duplicates once; then the history the request does not carry yet; then the request’s messages. From the second round of a tool loop on, the loop’s prompt carries the turn so far, so only the history before it is prepended.
>
> 4. Stores the request’s trailing user message, subject to the `MessageFilter`, or its tool results, always.
>
> 5. After the model responds, stores the reply, subject to the `MessageFilter`, except a reply with tool calls, which is always stored.

在每次 `ChatClient` 调用时，turn advisor 会查找或创建会话，并为之前的轮次中未得到结果的工具调用补上应答；调用返回后，它会存储未经过模型轮次便结束的循环（`returnDirect` 工具，或突破工具调用上限）所产生的工具结果，并运行压缩触发器。

> [!quote]- 英文原文
> On every `ChatClient` call the turn advisor finds or creates the session, and answers the tool calls an earlier turn left without results; once the call has returned it stores the tool results of a loop that ended without a model round (a `returnDirect` tool, or a breached tool call limit) and runs the compaction trigger.

## 设置（Setup）

`SessionAdvisors` 会围绕 `ChatClient` 自行注册的工具调用循环，按默认顺序构建两个 advisor：turn advisor 位于循环外部（`Ordered.HIGHEST_PRECEDENCE + 200`），memory advisor 位于循环内部（`HIGHEST_PRECEDENCE + 1000`）。

> [!quote]- 英文原文
> `SessionAdvisors` builds both advisors at their default order around the tool-calling loop that the `ChatClient` registers itself: the turn advisor outside it (`Ordered.HIGHEST_PRECEDENCE + 200`) and the memory advisor inside it (`HIGHEST_PRECEDENCE + 1000`).

![会话 advisor](<assets/ChatClient Integration 03.svg>)

*图 3 — 会话 advisor（The session advisors）*

```java
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(SessionAdvisors.builder(sessionService)
        .compaction(new TurnCountTrigger(20), WindowCompactionStrategy.builder().lastTurns(10).build())
        .asyncCompaction(true)                                    // compact after the reply is returned
        .sessionIdInToolContext(true)                             // let the session tools find the session id
        .memory(memory -> memory.eventFilter(EventFilter.lastN(50)))  // customize the memory advisor
        .build())                                                 // a List<Advisor>: the turn, then the memory
    .build();

String answer = chatClient.prompt()
    .user("Hello")
    .advisors(SessionAdvisors.session(sessionId))
    .call()
    .content();
```

若要自行放置 advisor，请逐个构建它们：

> [!quote]- 英文原文
> To place the advisors yourself, build them one by one:

```java
SessionTurnAdvisor turn = SessionTurnAdvisor.builder(sessionService)
    .compactionTrigger(new TurnCountTrigger(20))
    .compactionStrategy(WindowCompactionStrategy.builder().lastTurns(10).build())
    .asyncCompaction(true)
    .build();

SessionMemoryAdvisor memory = SessionMemoryAdvisor.builder(sessionService)
    .eventFilter(EventFilter.lastN(50))
    .messageFilter(MessageFilter.skipEmptyMessages())
    .build();

ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(turn, memory)
    .build();
```

压缩触发器与压缩策略必须一起设置：只设置其中一个会让 `build()` 抛出异常。启用 `asyncCompaction(true)` 后，压缩会在回复返回之后，在 advisor 的 `Scheduler` 上运行，因此采用摘要生成的策略不会为回复的延迟增加一次模型调用；调用方的上下文（例如安全上下文）也会一并传递：对于阻塞式调用方，它是线程本地变量；对于响应式调用方，则是 Reactor 上下文中携带的内容。每个会话在同一时间只会由一个 advisor 执行一次压缩；如果某次压缩被新轮次的写入赶超，这些写入仍会保留在视图中，而该压缩仍会以同一份摘要落定；只有另一次压缩的边界，或持续赶超它的轮次，才会使它让位，直到下一个轮次。压缩采用尽力而为的方式：如果失败，会记录日志，并照常返回回复。

> [!quote]- 英文原文
> The compaction trigger and strategy are set together: setting only one makes `build()` throw. With `asyncCompaction(true)` the compaction runs on the advisor’s `Scheduler` after the reply is returned, so a summarizing strategy adds no model call to the reply’s latency; the caller’s context, the security context for example, goes with it: the thread locals of a blocking caller, or what a reactive caller carries in the Reactor context. One compaction per session runs at a time from one advisor; a compaction that a new turn’s writes overtake keeps them in the view and lands with the same summary, and only another compaction’s boundary, or turns that keep overtaking it, make it stand down until the next turn. Compaction is best-effort: a failure is logged and the reply returned.

启用 `sessionIdInToolContext(true)` 后，turn advisor 会把会话 id 放入每次调用的工具上下文，这样[[Recall#`conversation_search` 工具（The conversation_search tool）|会话召回工具]]无需在调用上设置 `toolContext(..)` 就能找到它。该选项默认关闭；启用后，调用中的每个工具都会看到会话 id，MCP 服务器也会将其作为请求元数据接收。[[Recall#为工具提供会话 id（Giving the tool the session id）|将会话 id 提供给工具]]列出了这样做的后果。

> [!quote]- 英文原文
> With `sessionIdInToolContext(true)` the turn advisor puts the session id into the tool context of each call, so that the [[Recall#`conversation_search` 工具（The conversation_search tool）|session recall tool]] finds it without `toolContext(..)` on the call. It is off by default: every tool of the call then sees the session id, and MCP servers receive it as request metadata. [[Recall#为工具提供会话 id（Giving the tool the session id）|Giving the tool the session id]] lists the consequences.

> [!note] 说明
> memory advisor 的默认顺序将它放在 `ToolCallingAdvisor` 的循环内部，因此每一轮都会运行一次。
>
> 这是有意为之：每一轮的提示词都根据会话重新构建，并且只存储每一轮末尾的消息和模型的回复。
>
> `SessionMemoryAdvisor` 是一个 `MemoryAdvisor`，因此 `ChatClient` 自行注册的循环会在关闭自身历史记录功能的情况下运行，只发送系统提示词和最后一个工具结果；如果循环开启了自己的历史记录，它会发送到目前为止的本轮内容，而加载的历史记录以这部分内容结尾，此时只会把重叠部分之前的历史前置。
>
> 消息按内容而不是按标识进行比较，因此即使存储库不保留消息元数据，这项检查也同样成立。
>
> 空白系统消息是循环在请求没有系统消息时使用的占位符，不会被发送。

> [!quote]- 英文原文
> The memory advisor’s default order puts it inside the `ToolCallingAdvisor`’s loop, so it runs once per round.
>
> That is deliberate: each round’s prompt is rebuilt from the session, and only each round’s trailing message and the model’s reply are stored.
>
> `SessionMemoryAdvisor` is a `MemoryAdvisor`, so the loop the `ChatClient` registers itself runs with its own history off and sends only the system prompt and the last tool result; a loop configured with its history on sends the turn so far, which the loaded history ends with, and only the history before the overlap is prepended.
>
> Messages are compared by content, not by identity, so the check also holds when the repository does not keep message metadata.
>
> A blank system message, the loop’s stand-in for a request without one, is not sent.

## 上下文键（Context keys）

| 键 | 值 | 用途 |
| --- | --- | --- |
| `SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY` | `"chat_memory_conversation_id"`，等于 `MemoryAdvisor.CONVERSATION_ID` | 调用所运行的会话。`SessionAdvisors.session(id)` 用于设置它。省略它会抛出 `IllegalStateException`：共享的默认会话会悄无声息地合并不同用户的历史记录。 |
| `SessionMemoryAdvisor.SESSION_METADATA_CONTEXT_KEY` | `"chat_memory_session_metadata"` | advisor 首次使用时创建的会话的元数据，类型为 `Map<String, Object>`；对已存在的会话忽略此项。可通过 `.defaultAdvisors(a → a.param(SESSION_METADATA_CONTEXT_KEY, Map.of(SessionAttributes.AGENT_NAME, "support")))` 一次性设置 agent 属性；如果请求传入自己的映射，则会整体替换该默认值。 |
| `SessionMemoryAdvisor.EVENT_FILTER_CONTEXT_KEY` | `"chat_memory_event_filter"` | 按请求提供的 `EventFilter`，会合并到 advisor 的过滤器之上。 |
| `SessionMemoryAdvisor.REQUEST_EVENT_ID_CONTEXT_KEY` | `"chat_memory_request_event_id"` | 由 advisor 设置：存储请求末尾用户消息或工具消息的事件的 id；如果未存储任何消息，则不存在该键。可从转发后的请求中读取它，也可从 `call().chatClientResponse().context()` 读取。 |
| `SessionMemoryAdvisor.RESPONSE_EVENT_IDS_CONTEXT_KEY` | `"chat_memory_response_event_ids"` | 由 advisor 在响应上设置：存储回复中助手消息的事件的 id 列表，类型为 `List<String>`；如果未存储任何消息，则为空列表。 |

> [!quote]- 英文原文
> | Key | Value | Purpose |
> | --- | --- | --- |
> | `SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY` | `"chat_memory_conversation_id"`, equal to `MemoryAdvisor.CONVERSATION_ID` | The session a call runs on. `SessionAdvisors.session(id)` sets it. Omitting it throws `IllegalStateException`: a shared default session would silently merge the history of different users. |
> | `SessionMemoryAdvisor.SESSION_METADATA_CONTEXT_KEY` | `"chat_memory_session_metadata"` | A `Map<String, Object>` of metadata for a session the advisor creates on first use; ignored for an existing session. Set the agent attributes once with `.defaultAdvisors(a → a.param(SESSION_METADATA_CONTEXT_KEY, Map.of(SessionAttributes.AGENT_NAME, "support")))`; a request that passes its own map replaces that default as a whole. |
> | `SessionMemoryAdvisor.EVENT_FILTER_CONTEXT_KEY` | `"chat_memory_event_filter"` | A per-request `EventFilter` merged over the advisor’s. |
> | `SessionMemoryAdvisor.REQUEST_EVENT_ID_CONTEXT_KEY` | `"chat_memory_request_event_id"` | Set by the advisor: the id of the event that stored the request’s trailing user or tool message; absent when none was stored. Read it from the forwarded request or from `call().chatClientResponse().context()`. |
> | `SessionMemoryAdvisor.RESPONSE_EVENT_IDS_CONTEXT_KEY` | `"chat_memory_response_event_ids"` | Set by the advisor on the response: the ids of the events that stored the reply’s assistant messages, a `List<String>`, empty when none was stored. |

## 每次请求的过滤器（Per-request filter）

使用 `EVENT_FILTER_CONTEXT_KEY` 传入一个 `EventFilter`，即可缩小单次调用的历史范围，而无需重新配置 advisor：

> [!quote]- 英文原文
> Pass an `EventFilter` with `EVENT_FILTER_CONTEXT_KEY` to narrow the history of one call without reconfiguring the advisor:

```java
String answer = chatClient.prompt()
    .user("Quick summary please")
    .advisors(a -> a
        .param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY, sessionId)
        .param(SessionMemoryAdvisor.EVENT_FILTER_CONTEXT_KEY, EventFilter.lastN(5)))
    .call()
    .content();
```

请求的过滤器会通过 `EventFilter.merge` 合并到 advisor 的过滤器之上：请求过滤器的类型与窗口设置优先，各标志位按逻辑或组合，而视图始终会被一并合并。参见[[Event Filtering|事件过滤]]。

> [!quote]- 英文原文
> The request’s filter is merged over the advisor’s with `EventFilter.merge`: its types and window win, the flags are OR-ed, and the view is always merged in. See [[Event Filtering]].

## 存储的内容（What is stored）

`EventFilter` 控制哪些已存储的事件会被加载到提示词中，而 `MessageFilter` 控制哪些消息会被存储。被 `MessageFilter` 拒绝的消息永远不会持久化；即将发出的提示词不受影响。

> [!quote]- 英文原文
> While `EventFilter` controls which stored events are loaded into the prompt, `MessageFilter` controls which messages get stored at all. A message the filter rejects is never persisted; the outgoing prompt is unaffected.

|  | `EventFilter`（读取侧） | `MessageFilter`（写入侧） |
| --- | --- | --- |
| 适用时机 | 在模型调用前加载历史记录 | 追加请求的消息和回复时 |
| 作用对象 | 已存储的 `SessionEvent` | 即将被存储的 `Message` |
| 被拒绝的项 | 留在日志中，但对提示词隐藏 | 永远不会写入 |
| 工具消息 | 缺少对应结果的工具调用，或缺少对应调用的工具结果，会从提示词中丢弃 | 无论过滤器如何设置，始终会被存储 |

> [!quote]- 英文原文
> |  | `EventFilter` (read side) | `MessageFilter` (write side) |
> | --- | --- | --- |
> | Applies when | Loading the history before the model call | Appending the request’s message and the reply |
> | Operates on | Stored `SessionEvent`s | `Message`s about to be stored |
> | Rejected items | Stay in the log, hidden from the prompt | Never written |
> | Tool messages | A tool call or result left without its counterpart is dropped from the prompt | Always stored, whatever the filter says |

```java
SessionMemoryAdvisor.builder(sessionService)
    // Never store messages containing "confidential", still skipping empty replies
    .messageFilter(MessageFilter.containsText("confidential").negate().and(MessageFilter.skipEmptyMessages()))
    .build();
```

| 工厂方法 | 行为 |
| --- | --- |
| `MessageFilter.all()` | 存储所有消息。 |
| `MessageFilter.skipEmptyMessages()` | 跳过没有文本、没有工具调用且没有媒体内容的助手消息；这是默认行为。有些模型会拒绝将空的助手消息作为历史重放。 |
| `MessageFilter.byMessageType(types…​)` | 只存储列出的消息类型。 |
| `MessageFilter.containsText(keyword)` | 只存储文本中包含该关键词的消息，不区分大小写。 |

> [!quote]- 英文原文
> | Factory | Behaviour |
> | --- | --- |
> | `MessageFilter.all()` | Stores every message. |
> | `MessageFilter.skipEmptyMessages()` | Skips assistant messages with no text, no tool calls and no media; the default. Some models reject an empty assistant message replayed as history. |
> | `MessageFilter.byMessageType(types…​)` | Stores only the listed message types. |
> | `MessageFilter.containsText(keyword)` | Stores only the messages whose text contains the keyword, case-insensitively. |

`MessageFilter` 是函数式接口，过滤器可通过 `and()`、`or()` 和 `negate()` 组合。自定义过滤器会替换默认过滤器，因此请将其与 `skipEmptyMessages()` 组合，以保留那层保护。

> [!quote]- 英文原文
> `MessageFilter` is a functional interface, and filters compose with `and()`, `or()` and `negate()`. A custom filter replaces the default, so compose it with `skipEmptyMessages()` to keep that protection.

无论过滤器如何设置，工具调用和工具结果始终会被存储：只保留任意一半，都会构成每个提供方都会拒绝的提示词。要让工具流量不进入提示词，应改为在读取时隐藏它；advisor 随后会丢弃没有对应结果的工具调用：

> [!quote]- 英文原文
> Tool calls and tool results are always stored, whatever the filter says: either half alone makes a prompt every provider rejects. To keep tool traffic out of the prompt, hide it on read instead; the advisor then drops a tool call left without its results:

```java
SessionMemoryAdvisor.builder(sessionService)
    .eventFilter(EventFilter.builder().messageTypes(Set.of(MessageType.USER, MessageType.ASSISTANT)).build())
    .build();
```

## 工具调用的完整性（Tool-call integrity）

每个提供方都会拒绝这样的提示词：其中，带有工具调用的助手消息之后没有紧跟着应答这些调用的工具消息。advisors 会在读取端和写入端防止这种情况发生，同时不改动日志：

> [!quote]- 英文原文
> Every provider rejects a prompt in which an assistant message with tool calls is not followed by the tool messages answering it. The advisors keep that from happening at both ends, without touching the log:

- **窗口会保持轮次完整。** 存储库会把 `lastN` 窗口扩展到它所落入的轮次的起点，因此绝不会读取到缺少结果的工具调用。

- **读取守卫。** 加载历史记录后，如果一条助手工具调用消息中的调用并未全部由紧随其后的工具消息应答，它就会从提示词中丢弃；没有应答任何前置调用的工具消息也会被丢弃。advisor 会记录一条 `WARN`，指出可能的原因：`messageTypes` 过滤器隐藏了 `TOOL` 事件，或者循环在中途失败。

- **写入端。** 工具调用和工具结果始终会被存储。如果循环在发起调用后没有等到模型轮次就结束——例如使用 `returnDirect` 工具，或突破了工具调用上限——它本身不会存储任何结果。这时会由 `SessionTurnAdvisor` 来存储：直接返回的结果；若因超限而结束，则存储已运行的调用的结果、突破上限的那个调用的超限信息，以及其后各调用的备注。

- **之前轮次遗留的未决调用。** 一个轮次可能以已存储的工具调用没有结果而结束：循环因一个[[Tool Call Confirmation|需要确认的工具调用]]而暂停，而用户没有给出决定，转而发送了新消息；或者循环在回复被存储后失败。下一轮次开始时，`SessionTurnAdvisor` 会用 `SessionTurnAdvisor.UNANSWERED_TOOL_RESULT`（“No result was recorded for this tool call.”）应答日志中的每个此类调用，这样模型能看到该调用，而读取守卫也没有需要丢弃的内容。该文本只陈述日志已知的信息，仅此而已：循环失败后，工具可能已经运行过。如果某个请求为这些调用带来了结果——恢复确认流程正是如此——则该请求会保持原样。写入带有版本检查：如果另一个写入者先存储了结果，则不会添加任何内容。

> [!quote]- 英文原文
> - **Windows keep turns whole.** A `lastN` window is extended by the repository to the start of the turn it lands in, so a tool call is never read without its results.
>
> - **The read guard.** After loading the history, an assistant tool call whose calls are not all answered by the tool messages that directly follow it is dropped from the prompt, and so is a tool message that answers no preceding call. The advisor logs a `WARN` naming the likely causes: a `messageTypes` filter hiding `TOOL` events, or a loop that failed mid-way.
>
> - **The write side.** Tool calls and tool results are always stored. A loop that ends without a model round after the calls stores no results of its own: a `returnDirect` tool, or a breached tool call limit. The `SessionTurnAdvisor` stores them then: the results that came back directly, or, for a breach, the results of the calls that ran, the breach for the call that broke the limit, and a note for the calls after it.
>
> - **Calls an earlier turn left open.** A turn can end with a stored tool call and no results: the loop paused on a [[Tool Call Confirmation|tool call that needs confirmation]] and the user sent a new message instead of a decision, or the loop failed after the reply was stored. When the next turn starts, the `SessionTurnAdvisor` answers each such call in the log with `SessionTurnAdvisor.UNANSWERED_TOOL_RESULT`, "No result was recorded for this tool call.", so the model sees the call, and the read guard has nothing to drop. The text says what the log knows and no more: after a failed loop the tool may have run. A request that brings results for those calls, which is how a confirmation is resumed, is left alone. The write is version-checked: if another writer stored results first, nothing is added.

从日志记录的内容可以得出三条限制：

- **每个会话同一时间只能有一次调用。** 日志不会说明某个轮次是否仍在运行。如果某个会话的工具仍在运行，此时对该会话发起第二次调用，它会看到与暂停被放弃后相同的未决工具调用，并为其补上应答；真正的结果随后会作为第二个应答到达，并被读取守卫丢弃。对同一会话的两次并发调用还会交错写入各自的消息。请在应用中把同一会话的调用串行化。

- **新输入会关闭暂停。** 一旦新消息被接受，暂停的调用就会被应答。此后不要恢复那次确认：它的工具结果会成为第二个应答。若要记录该人员拒绝了调用，请在接受新消息之前自行拒绝这些调用；参见[[Tool Call Confirmation#被放弃的暂停（Abandoned Pauses）|被放弃的暂停]]。

- **要么全部处理，要么完全不处理。** 如果某个请求只为其中一部分未决调用带来了结果，则该请求会整体保持原样；随后读取守卫会从提示词中丢弃该回复及这些结果。

> [!quote]- 英文原文
> Three limits follow from what the log records:
>
> - **One call per session at a time.** The log does not say whether a turn is still running. A second call on a session whose tool is still running finds the same open tool call as after an abandoned pause, and answers it; the real result then arrives as a second answer, which the read guard drops. Two concurrent calls on one session also interleave their messages. Serialize the calls of a session in your application.
>
> - **New input closes a pause.** Once a new message was accepted, the paused calls are answered. Do not resume that confirmation afterwards: its tool results would be a second answer. To record that the person declined, deny the calls yourself before you accept the new message; see [[Tool Call Confirmation#被放弃的暂停（Abandoned Pauses）|Abandoned Pauses]].
>
> - **All or nothing.** A request that brings results for some of the open calls is left alone as a whole; the read guard then drops the reply and those results from the prompt.

> [!tip] 提示 — 社区：Spring AI Session Extensions
> [Spring AI Session Extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/) 是一个由社区维护的项目，它会在会话的日志中记录某个轮次是否正在运行。它的[turn advisor](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/chat-client/) 环绕在会话 advisors 的外层。它们会在某个会话的轮次正在运行时拒绝对该会话发起第二次调用，允许另一个实例中断正在运行的轮次，并将等待确认的工具调用保留为一个停驻（parked）的轮次，任何实例都可以恢复它。

> [!quote]- 英文原文
> Community: Spring AI Session Extensions
>
> [Spring AI Session Extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/), a community-maintained project, records in the session’s log whether a turn is running. Its [turn advisors](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/chat-client/) go around the session advisors. They refuse a second call on a session while a turn runs, let another instance interrupt a running turn, and keep a tool call that waits for confirmation as a parked turn that any instance can resume.

## 流式与线程（Streaming and threads）

对于 `stream()`，两个 advisor 都在 `Scheduler` 上执行各自的会话读写，默认使用 `BaseAdvisor.DEFAULT_SCHEDULER`。`call()` 则在调用线程上执行这些操作；只有开启 `asyncCompaction(true)` 的异步压缩会在调度器上运行。在流式调用中，回复的聚合和压缩都会发布回调度器，因此不会有任何操作在模型的流式线程上运行。流式输出的数据块不携带 `RESPONSE_EVENT_IDS_CONTEXT_KEY`。

> [!quote]- 英文原文
> For a `stream()`, both advisors run their session reads and writes on a `Scheduler`, `BaseAdvisor.DEFAULT_SCHEDULER` by default. A `call()` runs them on the calling thread; only an asynchronous compaction, with `asyncCompaction(true)`, runs on the scheduler. In a stream the aggregation of the reply and the compaction are published back onto the scheduler, so nothing runs on the model’s streaming thread. Streamed chunks do not carry `RESPONSE_EVENT_IDS_CONTEXT_KEY`.

**来源**：[ChatClient 集成](https://docs.spring.io/spring-ai/reference/memory/session/chat-client.html) · Spring AI 2.1.1 · 译于 2026-12-20
