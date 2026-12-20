---
title: 压缩
source: https://docs.spring.io/spring-ai/reference/memory/session/compaction.html
source_title: Compaction
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 压缩（Compaction）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

随着对话不断增长，它会超出模型的上下文窗口。压缩会缩减活动视图使其适配，同时保持对话连贯。驱动压缩的是两个抽象：**触发器**（trigger）决定何时压缩，**策略**（strategy）决定哪些内容离开视图。

> [!quote]- 英文原文
> As a conversation grows it exceeds the model’s context window. Compaction reduces the active view to fit while keeping the conversation coherent. Two abstractions drive it: a **trigger** says when, a **strategy** says what leaves the view.

## 入口点（Entry point）

`SessionService.compact(id, trigger, strategy)` 在活动视图上评估触发器，并且只在触发器命中时运行策略。策略的结果会记录为一个 `COMPACTION` 边界事件，后跟摘要事件，它们通过一次带版本检查的追加写入完成；当不应有任何内容离开视图时，不会写入任何内容。日志永远不会被修改：边界会命名从此以后构成视图的事件。

> [!quote]- 英文原文
> `SessionService.compact(id, trigger, strategy)` evaluates the trigger on the active view and runs the strategy only when it fires. The strategy’s result is recorded as one `COMPACTION` boundary event followed by the summary events, in one version-checked append; when nothing should leave the view, nothing is written. The log is never modified: the boundary names the events that make up the view from then on.

```java
CompactionResult result = sessionService.compact(sessionId,
        new TurnCountTrigger(20),
        WindowCompactionStrategy.builder().lastTurns(10).build());

result.isUnchanged();           // nothing left the view, nothing was written
result.coveredEvents();         // the events that left the view; they stay in the log
result.pinnedEvents();          // kept first in the view: the system prompt, a preamble, a prior summary
result.preservedEvents();       // the recent events kept verbatim
result.summary();               // the summary turn, as messages; empty for a plain window
result.tokensEstimatedSaved();  // an estimate, net of the summary

// Compact unconditionally
sessionService.compact(sessionId, request -> true, strategy);
```

使用 `ChatClient` 时，[[ChatClient Integration|`SessionTurnAdvisor`]] 会在调用返回后调用 `compact`，因此应用程序很少会自己调用它。

> [!quote]- 英文原文
> With `ChatClient`, the [[ChatClient Integration|`SessionTurnAdvisor`]] calls `compact` once the call has returned, so an application rarely calls it itself.

![压缩的类型](<assets/Compaction 01.svg>)

*图 1 — 压缩的类型（The compaction types）*

![一次压缩过程](<assets/Compaction 02.svg>)

*图 2 — 一次压缩过程（A compaction pass）*

## 触发器（Triggers）

`CompactionTrigger` 是一个函数式接口，它根据 `CompactionRequest` 做出判断；该请求包含会话本身、该会话的活动视图以及视图的轮次数量。

> [!quote]- 英文原文
> A `CompactionTrigger` is a functional interface that decides on a `CompactionRequest`: the session, its active view and the view’s turn count.

```java
// More than 20 turns in the view: the non-synthetic user messages are counted
new TurnCountTrigger(20);

// The view's estimated tokens reach 4000
TokenCountTrigger.builder().threshold(4000).build();
TokenCountTrigger.builder().threshold(4000).tokenCountEstimator(myEstimator).build();

// Any of several
CompositeCompactionTrigger.anyOf(new TurnCountTrigger(20), TokenCountTrigger.builder().threshold(4000).build());
```

`TokenCountTrigger` 使用 `TokenCountEstimator`（默认为 JTokkit）统计发送给模型的内容，包括最新存储的系统消息、各个摘要以及对话；这与 token 预算使用的度量方式相同，因此阈值和预算以相同的单位表示。

> [!quote]- 英文原文
> `TokenCountTrigger` counts what is sent to the model, the latest stored system message, the summaries and the conversation, with a `TokenCountEstimator` (JTokkit by default), the same measure a token budget uses, so a threshold and a budget are expressed in the same units.

## 窗口策略（The window strategy）

`WindowCompactionStrategy` 在视图中保留最近的对话，并覆盖其余部分。`CompactionWindow` 说明保留多少内容：最新的事件、最新的若干轮次，或者能放进给定 token 预算的内容。

> [!quote]- 英文原文
> `WindowCompactionStrategy` keeps the recent conversation in the view and covers the rest. A `CompactionWindow` says how much stays: the last events, the last turns, or what fits a token budget.

```java
WindowCompactionStrategy.builder().lastEvents(20).build();     // the default window: the last 20 events
WindowCompactionStrategy.builder().lastTurns(10).build();      // the last 10 turns
WindowCompactionStrategy.builder().tokenBudget(4000).build();  // what fits in 4000 estimated tokens

WindowCompactionStrategy.builder()
    .window(CompactionWindow.lastTurns(10))
    .tokenCountEstimator(myEstimator)                           // for a token budget and the saved estimate
    .build();
```

| 窗口 | 保留内容 | 适用场景 |
| --- | --- | --- |
| `lastEvents(n)` | 最近 `n` 个对话事件 | 可预测、无额外开销的窗口 |
| `lastTurns(n)` | 最近 `n` 个完整的轮次，因此窗口会跟随对话的形态：十个简短轮次和十个工具调用密集的轮次都算作十轮 | 按轮次组织结构的对话 |
| `tokenBudget(maxTokens)` | 在扣除固定事件的 token 之后，估算 token 数不超过预算的最新事件，它们构成一个连续的后缀 | 严格的上下文窗口上限 |

> [!quote]- 英文原文
> | Window | Keeps | Best for |
> | --- | --- | --- |
> | `lastEvents(n)` | The last `n` conversation events | A predictable, cost-free window |
> | `lastTurns(n)` | The last `n` complete turns, so the window follows the conversation’s shape: ten short turns and ten tool-heavy turns both count as ten | Turn-structured dialogues |
> | `tokenBudget(maxTokens)` | The newest events whose estimated tokens fit the budget, as a contiguous suffix, after the pinned events' tokens came off it | A hard context window limit |

### 单次处理（One pass）

无论窗口如何，一次处理都会做同样的事情：

![窗口策略如何选择切点](<assets/Compaction 03.svg>)

*图 3 — 窗口策略如何选择切点（How the window strategy chooses the cut）*

1. 最新存储的系统消息会固定在视图的最前面，并且永远不会被摘要。每一条更早存储的系统消息都会被取代，并在任何发生截断的处理中离开视图，无论它位于何处，即使它就在保留窗口内。

2. 第一轮之前的事件（预先注入的前导内容，pre-seeded preamble）也会被固定。

3. 如果未配置摘要器，先前处理留下的摘要会被固定并继续向前传递；如果配置了摘要器，它会作为先前摘要交给摘要器，并被新的摘要覆盖。

4. 窗口在轮次之间给出原始切点。切点会向前移动到下一个轮次起点，因此一个轮次永远不会被拆开；如果这样会覆盖所有内容，则回退到最新的轮次，因此即使最新一轮本身就超出窗口，它也会被保留。

5. 切点之前的轮次离开视图（被覆盖），其余的保留下来（被保留）。

> [!quote]- 英文原文
> Whatever the window, a pass does the same thing:
>
> 1. The latest stored system message is pinned at the front of the view and never summarized. Every earlier stored system message is superseded and leaves the view with a pass that cuts, wherever it sits, even inside the kept window.
>
> 2. The events before the first turn, a pre-seeded preamble, are pinned too.
>
> 3. Without a summarizer, the summary a previous pass left is pinned and carried forward; with one, it is handed to the summarizer as the prior summary and covered by the new summary.
>
> 4. The window gives the raw cut among the turns. The cut moves forward to the next turn start, so a turn is never split, and back to the newest turn when it would cover everything, so the newest turn stays even when it alone exceeds the window.
>
> 5. The turns before the cut leave the view (covered), the rest stay (preserved).

固定事件不占用事件窗口或轮次窗口的任何名额，并且会先从 token 预算中扣除。在为 token 预算设定大小时，要让固定事件之后仍为对话留出空间，或者不要把系统提示词放进会话。

> [!quote]- 英文原文
> Pinned events use no slot of an event or turn window and come off a token budget first. Size a token budget so that the pinned events leave room for the conversation, or keep the system prompt out of the session.

无论窗口如何，都有以下两项保证：

- **保留窗口从某一轮次开始。** 工具结果或助手回复绝不会在缺少开启其轮次的用户消息的情况下被保留。

- **最新轮次始终保留。** 当最新轮次单独超出窗口时（例如一个很长的工具调用循环），它仍然会被保留，因此压缩永远不会覆盖正在进行的那一轮。当没有可供切断的轮次时，不会覆盖任何内容，也不会调用摘要器。

> [!quote]- 英文原文
> Two guarantees follow, whatever the window:
>
> - **The kept window starts at a turn.** A tool result or an assistant reply is never kept without the user message that started its turn.
>
> - **The newest turn is always kept.** When it alone exceeds the window, a long tool-calling loop for example, it stays anyway, so a compaction never covers the turn in progress. When there is no turn to cut at, nothing is covered and no summarizer is called.

```
Window of 3 events   [u1, a1, u2, a2a, | a2b, u3, a3]   the raw cut lands inside turn 2
Kept                 [u1, a1, u2, a2a, a2b, | u3, a3]   moved to the next turn start
```

### 棘手情况（The tricky cases）

`S` 是已存储的系统消息，`U` 和 `A` 是用户消息和助手消息，`Σ` 是一个摘要轮次。

> [!quote]- 英文原文
> `S` is a stored system message, `U` and `A` are user and assistant messages, `Σ` a summary turn.

| 情况 | 之前的视图 | 窗口 | 之后的视图 | 被覆盖 |
| --- | --- | --- | --- | --- |
| 切点落在轮次中间 | `U1 A1 U2 A2a A2b U3 A3` | `lastEvents(3)` | `U3 A3` | `U1 A1 U2 A2a A2b` |
| 最新一轮单独就超出窗口 | `U1 A1 U2 A2 A3 A4` | `lastEvents(2)` | `U2 A2 A3 A4` | `U1 A1` |
| 整个历史就是一个超大的轮次 | `U1 A1 A2 A3` | `lastEvents(2)` | 不变 | 无 |
| 会话中途更新了系统消息，无需切断 | `S:v1 U1 A1 S:v2 U2 A2` | `lastEvents(20)` | 不变 | 无 |
| 系统提示词存储在较早的轮次中 | `U1 S A1 U2 A2 U3 A3` | `lastEvents(2)` | `S U3 A3` | `U1 A1 U2 A2` |
| 带系统提示词的 token 预算（系统提示词 11 个 token，每轮 21 个 token） | `S U A U A` | `tokenBudget(45)` | `S U A` | 较早的那一轮 |
| 带先前摘要的摘要器 | `Σold U1 A1 U2 A2 U3 A3` | `lastEvents(2)` + 摘要器 | `Σnew U3 A3` | `Σold U1 A1 U2 A2` |

> [!quote]- 英文原文
> | Case | View before | Window | View after | Covered |
> | --- | --- | --- | --- | --- |
> | Cut lands mid-turn | `U1 A1 U2 A2a A2b U3 A3` | `lastEvents(3)` | `U3 A3` | `U1 A1 U2 A2a A2b` |
> | Newest turn alone is over the window | `U1 A1 U2 A2 A3 A4` | `lastEvents(2)` | `U2 A2 A3 A4` | `U1 A1` |
> | The whole history is one oversize turn | `U1 A1 A2 A3` | `lastEvents(2)` | unchanged | nothing |
> | System message updated mid-session, no cut needed | `S:v1 U1 A1 S:v2 U2 A2` | `lastEvents(20)` | unchanged | nothing |
> | System prompt stored in an old turn | `U1 S A1 U2 A2 U3 A3` | `lastEvents(2)` | `S U3 A3` | `U1 A1 U2 A2` |
> | Token budget with a system prompt (11 tokens, turns of 21) | `S U A U A` | `tokenBudget(45)` | `S U A` | the older turn |
> | A summarizer with a prior summary | `Σold U1 A1 U2 A2 U3 A3` | `lastEvents(2)` + summarizer | `Σnew U3 A3` | `Σold U1 A1 U2 A2` |

在第四种情况中，`S:v1` 会一直留在视图里，直到某次切断覆盖它；不过 advisor 本来就只使用最新存储的系统消息。在第六种情况中，系统提示词的 token 会先从预算中扣除，剩下 34，因此只有最新一轮能够放入；如果没有系统提示词，两轮（42）就都能放入。

> [!quote]- 英文原文
> In the fourth case `S:v1` stays in the view until a cut covers it; the advisor uses only the latest stored system message anyway. In the sixth, the system prompt’s tokens come off the budget first, leaving 34, so only the newest turn fits; without it both turns (42) would.

## 摘要离开视图的内容（Summarizing what leaves the view）

`CompactionSummarizer` 把被覆盖的轮次浓缩为一个代表它们的摘要轮次：一条用户“影子提示词”（shadow prompt）和一条助手摘要，这样模型仍会看到用户与助手交替的消息。它是一个函数式接口，接收 `SummaryRequest`、会话、作为基础的先前摘要、被覆盖的事件，以及用于保持连贯性的保留事件，并返回摘要轮次的消息。如果摘要器没有返回任何消息，就表示拒绝：视图保持原样，也不会写入任何内容，因此模型调用失败永远不会丢失历史。

> [!quote]- 英文原文
> A `CompactionSummarizer` condenses the covered turns into a summary turn that stands in for them: a user "shadow prompt" and an assistant summary, so the model keeps seeing a user/assistant alternation. It is a functional interface that receives a `SummaryRequest`, the session, the prior summary to build on, the covered events and the preserved ones for continuity, and returns the messages of the summary turn. A summarizer that returns no messages declines: the view stays as it is and nothing is written, so a failed model call never loses history.

`ChatModelSummarizer` 会向 `ChatModel` 请求滚动摘要；如果应该由更小的模型来完成，可以给它单独的 `ChatOptions`。先前摘要会作为上下文回传，因此每次摘要都基于之前的摘要逐步构建；前 `overlapSize` 个保留事件会被引用以保持连贯性；已存储的系统消息永远不会包含在内。

> [!quote]- 英文原文
> `ChatModelSummarizer` asks a `ChatModel` for a rolling summary, with `ChatOptions` of its own if a smaller model should do it. The prior summary is fed back as context, so each summary builds on its predecessors, and the first `overlapSize` preserved events are quoted for continuity; stored system messages are never included.

```java
CompactionStrategy strategy = WindowCompactionStrategy.builder()
    .lastTurns(10)
    .summarizer(ChatModelSummarizer.builder(chatModel)
        .chatOptions(ChatOptions.builder().model("small-model").build())  // optional: the summarizing call's options
        .overlapSize(2)                             // preserved events quoted for continuity; 2 by default
        .systemPrompt("...")                        // optional: the summarizing call's system prompt
        .shadowPrompt("Fasse unser Gespräch zusammen.")  // optional: the user message that opens the summary turn
        .eventFormatter(event -> ...)               // optional: how an event is rendered in the prompt
        .onSummarizationFailure(request -> ...)     // optional: called on a failed call or a blank reply
        .build())
    .build();
```

摘要调用直接发往 `ChatModel`：没有任何 advisor 会看到它，它也永远不会作为对话被存储。

> [!quote]- 英文原文
> The summarizing call goes to the `ChatModel` directly: no advisor sees it, and it is never stored as conversation.

如果模型调用失败，或者回复为 null 或空白，会以 `WARN` 级别记录日志，调用失败回调，视图保持不变。摘要器会捕获模型调用失败时的异常，因此异常不会向外传播。处理过程中其他位置抛出的异常（例如来自你自己的策略或摘要器）会从 `SessionService.compact` 向外传播；`SessionTurnAdvisor` 会捕获并记录它，因此用户的调用仍然成功。

> [!quote]- 英文原文
> A failed model call or a null or blank reply is logged at `WARN`, the failure callback is called, and the view is unchanged. The summarizer catches the exception of a failed model call, so it does not propagate. An exception from elsewhere in the pass, from a strategy or a summarizer of your own for example, propagates out of `SessionService.compact`; the `SessionTurnAdvisor` catches and logs it, so the user’s call still succeeds.

`EventText.of(event)` 是事件的单行呈现，token 估算和默认提示词都使用它：`User: …`、`Assistant: …`、`Assistant [tool calls: name(args)]`、`Tool [responses: name → data]`。因此，工具调用和工具结果按其完整呈现计入，而不是按它们的 `getText()` 计入，后者对两者都是 `null`。

> [!quote]- 英文原文
> `EventText.of(event)` is the one-line rendering of an event that the token estimates and the default prompt use: `User: …`, `Assistant: …`, `Assistant [tool calls: name(args)]`, `Tool [responses: name → data]`. Tool calls and tool results therefore count their full rendering, not their `getText()`, which is `null` for both.

## 一次处理如何记录（How a pass is recorded）

策略回答一个问题：现在的视图应该是什么样子？对存储库提出的则是另一个问题：我该写入什么？无论采用哪种策略，答案都只有一种形态：一个 `COMPACTION` 事件，其负载是 `CompactionBoundary`，随后每条摘要消息对应一个合成的 `MESSAGE` 事件，它们通过 `appendEvents(sessionId, events, expectedVersion)` 追加。

> [!quote]- 英文原文
> A strategy answers one question: what should the view look like now? The store is asked another: what do I write? The answer has one shape, whatever the strategy: one `COMPACTION` event whose payload is a `CompactionBoundary`, followed by one synthetic `MESSAGE` event per summary message, appended with `appendEvents(sessionId, events, expectedVersion)`.

- **视图由 id 命名，而不是由位置命名。** 边界按视图顺序列出固定事件、摘要事件和保留事件的 id；在第一个边界之前存储的固定系统消息，会被之后的每个边界再次命名。

- **未被命名的内容即被覆盖。** 被覆盖的事件不会列出；`coveredEventCount` 和 `tokensEstimatedSaved` 保留用于报告。

- **每次读取时都会投影视图。** `CompactionBoundary.project(log)` 会根据日志解析最新边界的 id，然后追加该边界之后的所有事件。边界本身以及更早的边界都不在视图中。

> [!quote]- 英文原文
> - **The view is named by id, not by position.** The boundary lists the ids of the pinned, summary and preserved events, in view order; a pinned system message stored before the first boundary is named again by every later one.
>
> - **What is not named is covered.** The covered events are not listed; `coveredEventCount` and `tokensEstimatedSaved` are kept for reporting.
>
> - **The view is projected on every read.** `CompactionBoundary.project(log)` resolves the ids of the newest boundary against the log, then appends every event after the boundary. Neither the boundary itself nor an older boundary is in the view.

```
log before      U1 A1 ⊥1 Σold U2 A2 U3 A3
view before     Σold U2 A2 U3 A3                 (⊥1 names Σold; U2 A2 U3 A3 follow it)

a summarizing pass with lastEvents(2):
  covered   = [Σold U2 A2]      pinned = []      preserved = [U3 A3]      summary = [Σnew]

appended        ⊥2 {summary: [Σnew], preserved: [U3, A3]}   Σnew

log after       U1 A1 ⊥1 Σold U2 A2 U3 A3 ⊥2 Σnew
view after      Σnew U3 A3
```

每个已有事件都保留其位置和内容。`Σold` 留在日志中，因此它仍然显示本轮处理之前告诉模型的内容。新摘要由投影放在 `U3` 前面，而不是由写入操作放置：写入只是一次普通的追加，这既让它保持低成本，也让日志成为忠实的记录。

> [!quote]- 英文原文
> Every existing event keeps its position and its content. `Σold` stays in the log, so it still shows what the model was told before this pass. The new summary is placed in front of `U3` by the projection, not by the write: the write is a plain append, which keeps it cheap and keeps the log a faithful record.

**来源**：[Compaction](https://docs.spring.io/spring-ai/reference/memory/session/compaction.html) · Spring AI 2.1.1 · 译于 2026-12-20
