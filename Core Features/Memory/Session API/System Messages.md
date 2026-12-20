---
title: 系统消息
source: https://docs.spring.io/spring-ai/reference/memory/session/system-messages.html
source_title: System Messages
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 系统消息（System Messages）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

系统消息告诉模型应当如何表现：它的人设、规则、输出格式。会话把它当作**配置**，而不是对话的一部分；本页说明哪一部分工作属于谁。

> [!quote]- 英文原文
> A system message tells the model how to behave: its persona, rules, output format. A session treats it as **configuration** rather than as part of the conversation, and this page says which part of the work belongs to whom.

简而言之：

- **把系统消息排除在会话之外。** 在每次请求时由你的代码提供系统提示词，并把每个会话的设置保存在 `Session.metadata` 中。这样会话就只保存对话。

- **库默认会强制执行这一点。** 除非启用了 `allowSystemMessages`，否则 `DefaultSessionService` 会拒绝存储的 `SystemMessage`。如果启用，则**最新存储的系统消息胜出**：它就是该会话的系统提示词，更早的系统消息会被取代，并在之后的一次压缩进行裁剪时离开视图。

- **集成**只使用最新的已存储系统消息，把系统消息放在最前面，丢弃完全重复的内容，并且不会在工具循环内重新发送历史记录。`SessionMemoryAdvisor` 为 `ChatClient` 完成这些工作；任何其他集成都必须自己完成。

> [!quote]- 英文原文
> In short:
>
> - **Keep system messages out of the session.** Supply the system prompt on every request from your code, and keep per-session settings in `Session.metadata`. The session then holds only the conversation.
>
> - **The library enforces this by default.** `DefaultSessionService` rejects a stored `SystemMessage` unless `allowSystemMessages` is enabled. If it is, **the latest stored system message wins**: it is the session’s system prompt, and earlier ones are superseded and leave the view when a later compaction cuts.
>
> - **The integration** uses only the latest stored system message, puts system messages first, drops exact duplicates, and does not re-send the history inside a tool loop. `SessionMemoryAdvisor` does this for `ChatClient`; any other integration must do it itself.

## 是对话还是配置？（Conversation or configuration?）

对话是参与者之间交流的记录：用户、助手，以及助手调用的工具。每一条记录都是某个参与者在某个时间点说过或做过的事情，其位置很重要。会话所存储、过滤和压缩的，正是这份记录。

> [!quote]- 英文原文
> A conversation is the record of an exchange between its participants: the user, the assistant, and the tools the assistant calls. Each entry is something a participant said or did at a point in time, and its position matters. That record is what a session stores, filters and compacts.

系统消息通常由另一个人编写：部署该 agent 的开发者。有几个特征表明它属于配置：

- **作者不同。** 没有任何参与者说出它；它来自代码或模板。

- **生命周期不同。** 它随应用一起进行版本控制和部署，并同时作用于所有会话；对话条目属于某一个会话，而且永不改变。

- **没有有意义的位置。** “始终用法语回答”在第 1 轮和第 50 轮含义相同。

- **模型 API 把它当作单独的输入。** Anthropic 的 `system` 参数、Gemini 的 `system_instruction` 和 OpenAI 的 `instructions` 都位于消息列表之外。

> [!quote]- 英文原文
> A system message is usually written by someone else: the developer who deploys the agent. Several things mark it as configuration:
>
> - **A different author.** No participant says it; it comes from code or a template.
>
> - **A different lifecycle.** It is versioned and deployed with the application and applies to every session at once; conversation entries belong to one session and never change.
>
> - **No meaningful position.** "Always answer in French" means the same at turn 1 and at turn 50.
>
> - **The model APIs treat it as a separate input.** Anthropic’s `system` parameter, Gemini’s `system_instruction` and OpenAI’s `instructions` sit outside the message list.

把配置当作对话来存储，会在记忆框架中引发众所周知的问题：应用更改配置后提示词会过期；如果还按请求发送它，它就会重复；它会被裁剪或摘要掉；而在历史中重写它会破坏提示词缓存。因此，大多数对话记忆框架会在每次请求时重新发送系统提示词，并把它排除在存储的历史之外，会话也是为同样的方式而设计的。

> [!quote]- 英文原文
> Storing configuration as conversation causes well-known problems in memory frameworks: the prompt goes stale after the application changes it, it is duplicated when it is also sent per request, it is trimmed or summarized away, and rewriting it inside the history breaks prompt caching. Most conversation-memory frameworks therefore re-send the system prompt on each request and keep it out of the stored history, and a session is designed for the same approach.

不过，并非每一条指令都是配置。有些指令发生在某个时间点，其位置很重要，例如“用户刚刚升级为高级会员”“现在把对话移交给账单 agent”。这些属于对话：把它们作为用户消息发送，或作为应用自己的事件发送，让它们随所在轮次一起被压缩。

> [!quote]- 英文原文
> Not every instruction is configuration, though. Some happen at a point in time, and their position matters: "the user just upgraded to premium", "you are now handed off to the billing agent". Those are conversation: send them as a user message, or as an event of the application’s own, and let them be compacted with their turn.

## 库做了什么（What the library does）

这些规则适用于每一个集成，因为 `SessionService`、各个存储库以及压缩策略都实现了它们。

> [!quote]- 英文原文
> These rules hold for every integration, because `SessionService`, the repositories and the compaction strategies implement them.

**它只存储你追加的内容，默认不存储系统消息。** 库从不创建或注入系统消息：日志中保存的正是集成传给 `appendEvent` 或 `appendMessage` 的消息。`DefaultSessionService` 会拒绝包装了 `SystemMessage` 的事件，并抛出一个解释可替代做法的 `IllegalArgumentException`。这能抓住自定义集成中的一个常见错误：每一轮都追加整个提示词，包括系统提示词。只有 `DefaultSessionService` 强制执行这条规则；自定义的 `SessionService` 或直接访问 `SessionRepository` 不会受到检查。

> [!quote]- 英文原文
> **It stores only what you append, and no system messages by default.** The library never creates or injects a system message: the log holds exactly the messages the integration passes to `appendEvent` or `appendMessage`. `DefaultSessionService` rejects an event that wraps a `SystemMessage` with an `IllegalArgumentException` that explains the alternatives. This catches a common mistake in custom integrations: appending the whole prompt, system prompt included, on every turn. Only `DefaultSessionService` enforces the rule; a custom `SessionService` or direct `SessionRepository` access is not checked.

**它返回的是视图，而不是日志。** `getActiveMessages(id)` 和 `getEvents(id, EventFilter.active())` 按日志顺序返回第一次压缩之前的视图；在第一次压缩之后，视图以固定在最前面的最新系统消息开始，然后是摘要，再然后是保留下来的事件和之后的事件。读取不会对系统消息去重；那留给集成去做。

> [!quote]- 英文原文
> **It returns the view, not the log.** `getActiveMessages(id)` and `getEvents(id, EventFilter.active())` return the view in log order until the first compaction; after one, the view starts with the pinned latest system message, then the summary, then the preserved and later events. Reads do not deduplicate system messages; that is left to the integration.

**压缩：最新存储的系统消息胜出。** 如果存储了系统消息，最新的那条就是会话的系统提示词；存储新的一条会替换前一条，因此它必须包含完整的预期内容。压缩会把它固定在视图的最前面，绝不会覆盖或摘要它，也不会为它分配事件窗口或轮次窗口中的位置；token 预算会减去它的 token 数，因为它随对话一起发送。更早的系统消息会被取代：下一次进行裁剪的压缩会覆盖它们，无论它们位于何处，即使就在保留窗口之内，而且绝不会对它们做摘要。最多只有一条已存储的系统消息处于活动状态，因此即使某个集成每轮都存储一条，视图也不会因此增长。

> [!quote]- 英文原文
> **Compaction: the latest stored system message wins.** If system messages are stored, the latest one is the session’s system prompt; storing a new one replaces the previous one, so it must carry the complete intended content. Compaction pins it first in the view, never covers or summarizes it, and gives it no slot of an event or turn window; a token budget subtracts its tokens, because it is sent with the conversation. Earlier ones are superseded: the next compaction that cuts covers them wherever they sit, even inside the kept window, and never summarizes them. At most one stored system message is ever active, so an integration that stores one per turn cannot grow the view.

## 集成做了什么（What the integration does）

无论如何构建发送给模型的提示词，都要负责以下步骤：

1. **在每次请求时提供系统提示词**，可以来自代码，也可以根据 `Session.metadata` 渲染；不要把它追加到会话中。

2. **只加载活动视图**：`getActiveMessages(id)` 或 `getEvents(id, EventFilter.active())`。

3. **只使用所加载历史中最新的已存储系统消息**，并把系统消息放在最前面：许多模型会拒绝或忽略不在开头的系统消息。

4. **丢弃完全重复的内容**，例如一条既已存储、又随请求提供的系统消息；不要合并或改写文本，以便提示词对提示词缓存保持字节稳定。

5. **只持久化对话**：用户消息、模型回复，以及工具调用和工具结果。

6. **在工具调用循环中**，如果提示词已经携带了存储的历史，就不要再添加它。

7. **在轮次结束后压缩**，当触发器达到条件时进行。

> [!quote]- 英文原文
> Whatever builds the prompt sent to the model owns these steps:
>
> 1. **Supply the system prompt on every request**, from code or rendered from `Session.metadata`; do not append it to the session.
>
> 2. **Load only the active view**: `getActiveMessages(id)` or `getEvents(id, EventFilter.active())`.
>
> 3. **Use only the latest stored system message** from the loaded history, and put system messages first: many models reject or ignore a system message that is not at the start.
>
> 4. **Drop exact duplicates**, for example a stored system message that is also supplied with the request; do not merge or rewrite texts, so the prompt stays byte-stable for prompt caching.
>
> 5. **Persist only the conversation**: the user message, the model’s reply, and the tool calls and results.
>
> 6. **In a tool-calling loop**, do not add the stored history to a prompt that already carries it.
>
> 7. **Compact** after a turn when the trigger fires.

`SessionMemoryAdvisor` 为 `ChatClient` 实现了以上所有步骤。

> [!quote]- 英文原文
> `SessionMemoryAdvisor` implements all of these for `ChatClient`.

![记忆 advisor 如何构建提示词](<assets/System Messages 01.svg>)

*图 1 — 记忆 advisor 如何构建提示词（How the memory advisor builds the prompt）*

系统提示词来自 `defaultSystem` 或 `.system(…​)`，并且从不被持久化；在已存储的系统消息中，advisor 只发送最新的一条，把每个 `SystemMessage` 都放在最前面，完全重复的内容只发送一次，而在工具循环内部只补加本轮提示词尚未携带的历史。

> [!quote]- 英文原文
> The system prompt comes from `defaultSystem` or `.system(…​)` and is never persisted; of the stored system messages the advisor sends only the latest one, puts every `SystemMessage` first, sends exact duplicates once, and inside a tool loop prepends only the history the round’s prompt does not carry yet.

```java
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultSystem("You are a helpful travel assistant. Answer concisely in {language}.")
    .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
    .build();

// Session setup rendered from Session.metadata on each request; a per-request
// .system(s -> s.text(...)) would replace the default system text, so pass only the parameter
String answer = chatClient.prompt()
    .system(s -> s.param("language", session.metadata().get("language")))
    .user(question)
    .advisors(SessionAdvisors.session(session.id()))
    .call()
    .content();
```

直接基于会话服务构建的 agent——使用自己的循环或其他框架——需要自己实现这些步骤：读取 `getEvents(id, EventFilter.active())`，如果存在，把最新的非合成 `SYSTEM` 事件当作已存储的提示词，把系统消息放在最前面并按文本去重，追加对话消息，调用模型，并且只持久化用户消息和回复。

> [!quote]- 英文原文
> An agent built on the session services directly, with its own loop or another framework, implements the steps itself: read `getEvents(id, EventFilter.active())`, take the latest non-synthetic `SYSTEM` event as the stored prompt if there is one, put the system messages first and deduplicate by text, append the conversation messages, call the model, and persist only the user message and the reply.

## 何时可以存储系统消息（When storing a system message is acceptable）

有些情况下指令无法在每次请求时来自代码，例如会话由一个服务创建、再由另一个不了解其设置的服务继续，这时才支持存储系统消息。首先需要启用它，因为它默认是禁用的：

> [!quote]- 英文原文
> Storing is supported for the cases where the instruction cannot come from code on each request, for example when a session is created by one service and continued by another that does not know its setup. Enable it first, because it is disabled by default:

```java
SessionService sessionService = DefaultSessionService.builder()
    .sessionRepository(sessionRepository)
    .allowSystemMessages(true)
    .build();
```

或者在使用自动配置时，设置 `spring.ai.session.allow-system-messages=true`。然后存储该会话的系统提示词；在新的一条存储之前，它会一直保持活动并受到保护，不会被压缩：

> [!quote]- 英文原文
> or, with the auto-configuration, `spring.ai.session.allow-system-messages=true`. Then store the session’s system prompt; it stays active and protected from compaction until a new one is stored:

```java
sessionService.appendMessage(session.id(), new SystemMessage("Answer in French."));
// later: the latest one wins, the previous one is superseded
sessionService.appendMessage(session.id(), new SystemMessage("Answer in German."));
```

请记住这些取舍：当你的代码变化时它不会随之改变；它的 token 会在每次请求时发送并计入 token 预算；自定义循环仍然必须挑选最新的一条、把它放在最前面并丢弃重复内容。

> [!quote]- 英文原文
> Keep the trade-offs in mind: it does not change when your code changes, its tokens are sent on every request and count toward a token budget, and a custom loop must still pick the latest one, put it first and drop duplicates.

**来源**：[System Messages](https://docs.spring.io/spring-ai/reference/memory/session/system-messages.html) · Spring AI 2.1.1 · 译于 2026-12-20
