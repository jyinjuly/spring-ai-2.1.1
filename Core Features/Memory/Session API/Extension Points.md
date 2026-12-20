---
title: 扩展点
source: https://docs.spring.io/spring-ai/reference/memory/session/extending.html
source_title: Extension Points
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 扩展点（Extension Points）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

会话是一份日志，以及围绕它的一些规则。本页列出了你可以基于这些规则构建、而无需修改 Spring AI 的内容：你自己的事件类型、从日志派生的状态、位于会话 advisors 外层的 advisors、一个经过装饰的服务，以及你自己的存储库。

> [!quote]- 英文原文
> A session is a log and a few rules about it.
> This page lists what you can build on those rules without changing Spring AI: event types of your own, state that is derived from the log, advisors around the session advisors, a decorated service and a store of your own.

> [!tip] 提示 — 社区：Spring AI Session Extensions
> [Spring AI Session Extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/)，一个由社区维护的项目，仅建立在这些扩展点之上。它的[轮次状态](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/turn-status/)使用了自己的事件类型、作为最新事件的状态以及带版本检查的追加，而它的[轮次 advisors](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/chat-client/)则位于会话 advisors 的外层。

> [!quote]- 英文原文
> Community: Spring AI Session Extensions
>
> [Spring AI Session Extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/), a community-maintained project, is built on these extension points only.
> Its [turn status](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/turn-status/) uses event types of its own, state as the newest event and version-checked appends, and its [turn advisors](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/chat-client/) go around the session advisors.

## 你自己的事件类型（Your own event types）

事件类型就是一个名称。`EventType.of(name)` 会为你提供一个，并且每个存储库都会保留它。

> [!quote]- 英文原文
> An event type is a name.
> `EventType.of(name)` gives you one, and every store keeps it.

```java
static final EventType AUDIT = EventType.of("ACME.AUDIT");

sessionService.appendEvent(SessionEvent.builder()
    .sessionId(sessionId)
    .type(AUDIT)
    .payload("action", "exported")
    .build());

// Every event of the type, oldest first
List<SessionEvent> audits = sessionService.getEvents(sessionId,
    EventFilter.builder().eventTypes(Set.of(AUDIT)).build());
```

- 名称由大写字母、数字、`_` 和 `.` 组成，以字母开头，且长度最多为 64 个字符。

- 以属于你自己的前缀开头，如上面的 `ACME.`。Spring AI 可能在后续版本中添加事件类型，使用前缀可以让你的类型与它们区分开。

- 数据放入 payload，这是一个以 JSON 存储的 map。

- 你自己的类型的事件不属于对话。`EventFilter.active()`——会话 advisors 和压缩所执行的读取——只选择消息事件，因此这类事件永远不会被发送给模型，压缩既不会读取它，也不会覆盖它。

- 如上所示，从整份日志中读取你的事件。活动视图并不是查找它们的地方：带有 `activeView(true)` 的过滤器只返回在最新一次压缩之后追加的事件。

- 与每个事件一样，只要会话还存在，它就永远不会被更改或删除。

> [!quote]- 英文原文
> - A name is made of upper-case letters, digits, `_` and `.`, starts with a letter and is at most 64 characters long.
>
> - Start it with a prefix of your own, as `ACME.` above.
> Spring AI may add event types in a later release, and a prefix keeps yours apart from them.
>
> - The data goes into the payload, a map that is stored as JSON.
>
> - An event of your own type is not part of the conversation.
> `EventFilter.active()`, the read of the session advisors and of compaction, selects message events only, so such an event is never sent to the model, and compaction neither reads nor covers it.
>
> - Read your events from the whole log, as above.
> The active view is not a place to look for them: a filter with `activeView(true)` returns only the ones appended after the newest compaction.
>
> - Like every event, it is never changed or removed while the session exists.

## 作为最新事件的状态（State as the newest event）

日志是仅追加的，因此会变化的状态并不是一个被更新的字段。它是某个类型的最新事件：谁持有该会话、它在等待什么、已经使用了多少。读取它只需按类型读取一次：

> [!quote]- 英文原文
> The log is append-only, so state that changes is not a field that is updated.
> It is the newest event of a type: who holds the session, what it waits for, how much it has used.
> Reading it is one read by type:

```java
List<SessionEvent> newest = sessionService.getEvents(sessionId,
    EventFilter.builder().eventTypes(Set.of(CLAIM)).lastN(1).build());
```

写入它必须对同时读取同一状态的第二个写入者安全。带版本的 `appendEvents` 可以做到这一点：只有当日志自读取该版本以来没有发生变化时，它才会追加，正如[[Concepts#乐观并发（Optimistic concurrency）|乐观并发]]所描述的那样。

> [!quote]- 英文原文
> Writing it has to be safe against a second writer that reads the same state at the same time.
> `appendEvents` with a version does that: it appends only if the log has not changed since the version was read, as [[Concepts#乐观并发（Optimistic concurrency）|Optimistic concurrency]] describes.

```java
for (int attempt = 0; attempt < 3; attempt++) {
    long version = sessionService.getEventVersion(sessionId);       (1)
    Optional<SessionEvent> current = newestClaim(sessionId);        (2)
    if (current.isPresent() && !isFree(current.get())) {
        throw new IllegalStateException("The session is taken");
    }
    SessionEvent claim = SessionEvent.builder().sessionId(sessionId).type(CLAIM).payload("owner", me).build();
    if (sessionService.appendEvents(sessionId, List.of(claim), version)) {   (3)
        return;
    }
}
throw new IllegalStateException("The session kept changing");       (4)
```

1. 先读取版本。

2. 然后读取该决定所依赖的内容。

3. `false` 表示期间有另一个写入者追加了内容：重新读取，再次决定。

4. 限制尝试次数：不断变化的日志不能让调用方永远等待。

> [!quote]- 英文原文
> 1. The version first.
>
> 2. Then what the decision depends on.
>
> 3. `false` means another writer appended in between: read again and decide again.
>
> 4. Bound the attempts: a log that keeps moving must not hold the caller forever.

有三条规则可以保证其安全：

- **只使用带版本检查的 `appendEvents` 写入状态事件。** 在多个以同一版本追加的写入者中，恰好只有一个会被追加。每个存储库都保证这一点，存储库契约测试也会检查这一点。普通的 `appendEvent` 没有检查，总是会写入成功，因此只要有一个写入者用它来写状态事件，就会破坏所有写入者的规则。

- **在周围事务之外运行它。** 当自动配置的 `JdbcSessionRepository` 所用的事务管理器与它位于同一个 `DataSource` 上时，它会在该应用的事务管理器中运行，因此调用方的事务会包含在其中进行的会话调用。在隔离级别为可重复读或更高的事务中（这是 MySQL 和 MariaDB 的默认值），读取到的版本看不到另一个写入者在此期间提交的内容。于是每次尝试读取的都是同一个旧版本并失败，而且在某些数据库中，落败的写入会抛出异常，而不是返回 `false`。

- **预期任何追加都会推进版本**，而不仅仅是另一个状态事件：记忆 advisor 存储的一条消息，或一次压缩。正因如此，循环会重新读取状态，而不会在第一次遇到 `false` 时就放弃。

> [!quote]- 英文原文
> Three rules make this safe:
>
> - **Write a state event only with the version-checked `appendEvents`.** Of several writers that append with the same version, exactly one is appended. Every store guarantees it, and the repository contract tests check it. A plain `appendEvent` has no check and always lands, so one writer that uses it for a state event breaks the rule for all of them.
>
> - **Run it outside a surrounding transaction.** The auto-configured `JdbcSessionRepository` runs in the application’s transaction manager when that manager is on the same `DataSource`, so a caller’s transaction includes the session calls made inside it. Inside a transaction with an isolation of repeatable read or higher, the default on MySQL and MariaDB, the version read does not see what another writer committed meanwhile. Every attempt then reads the same old version and fails, and on some databases the losing write throws an exception where it would return `false`.
>
> - **Expect any append to move the version**, not only another state event: a message the memory advisor stores, or a compaction. That is why the loop reads the state again and does not give up on the first `false`.

## 位于会话 advisors 外层的 advisors（Advisors around the session advisors）

你自己的 advisor 的位置由其他 advisor 的顺序决定。order 越低，运行的位置越靠外。

> [!quote]- 英文原文
> An advisor of your own takes its place from the orders of the others.
> A lower order runs further out.

| Advisor | 顺序 | 运行时机 |
| --- | --- | --- |
| `SessionTurnAdvisor.DEFAULT_ORDER` | `HIGHEST_PRECEDENCE + 200` | 每次 `ChatClient` 调用运行一次，位于工具调用循环的外层。 |
| `ToolCallingAdvisor.DEFAULT_ORDER` | `HIGHEST_PRECEDENCE + 300` | 循环本身。 |
| `SessionMemoryAdvisor.DEFAULT_ORDER` | `HIGHEST_PRECEDENCE + 1000` | 循环的每一轮运行一次。 |

> [!quote]- 英文原文
> | Advisor | Order | Runs |
> | --- | --- | --- |
> | `SessionTurnAdvisor.DEFAULT_ORDER` | `HIGHEST_PRECEDENCE + 200` | Once per `ChatClient` call, around the tool-calling loop. |
> | `ToolCallingAdvisor.DEFAULT_ORDER` | `HIGHEST_PRECEDENCE + 300` | The loop itself. |
> | `SessionMemoryAdvisor.DEFAULT_ORDER` | `HIGHEST_PRECEDENCE + 1000` | Once per round of the loop. |

因此，order 低于 `SessionTurnAdvisor.DEFAULT_ORDER` 的 advisor 会看到整个轮次（包括会话 advisors），而 order 高于循环的 advisor 则会在每一轮中运行。表中给出的是默认值。如果你以另一个 order 注册工具调用循环，这条分界线也会随之移动；而没有循环的 `ChatClient` 就没有轮次。

> [!quote]- 英文原文
> So an advisor with an order below `SessionTurnAdvisor.DEFAULT_ORDER` sees the whole turn, the session advisors included, and one with an order above the loop’s runs in every round.
> The table gives the defaults.
> A tool-calling loop that you register with another order moves that line with it, and a `ChatClient` without a loop has no rounds.

`SessionContexts` 从 advisor 上下文中读取会话 advisors 所读取的内容，因此你的 advisor 可以完全像它们那样命名并创建会话：

> [!quote]- 英文原文
> `SessionContexts` reads from the advisor context what the session advisors read, so that your advisor names and creates the session exactly as they do:

```java
public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
    String sessionId = SessionContexts.sessionId(request.context());                          (1)
    sessionService.findOrCreate(SessionContexts.createRequest(sessionId, request.context())); (2)
    // ... before the turn
    ChatClientResponse response = chain.nextCall(request);
    // ... after the turn
    return response;
}
```

1. 调用的会话 id；如果调用没有会话 id，则抛出 `IllegalStateException`。

2. 在 `SessionTurnAdvisor` 之前运行的 advisor 会自行创建会话，并使用相同的元数据。

> [!quote]- 英文原文
> 1. The session id of the call; an `IllegalStateException` when the call has none.
>
> 2. An advisor that runs before the `SessionTurnAdvisor` creates the session itself, with the same metadata.

这是阻塞路径。在 `adviseStream` 中，轮次之后的工作应放在返回的 flux 中，例如放在 `doOnComplete` 中：写在 `chain.nextStream(request)` 之后的代码会在 flux 组装时运行，早于该轮次。

> [!quote]- 英文原文
> This is the blocking path.
> In `adviseStream`, the work after the turn belongs in the returned flux, in `doOnComplete` for example: code placed after `chain.nextStream(request)` runs when the flux is assembled, before the turn.

上下文键是 `SessionMemoryAdvisor` 的常量：会话 id、会话元数据，以及记忆 advisor 为该请求和该回复存储的事件的 id，[[ChatClient Integration#上下文键（Context keys）|上下文键]]中列出了它们。

> [!quote]- 英文原文
> The context keys are constants of `SessionMemoryAdvisor`: the session id, the session metadata, and the ids of the events the memory advisor stored for the request and for the reply, as [[ChatClient Integration#上下文键（Context keys）|Context keys]] lists them.

## 装饰服务（Decorating the service）

`SessionService` 是一个接口，会话 advisors 接收它的一个实例。装饰器可以为每一次读取和写入添加一项横切关注点，例如授权。使用 Spring Boot 时，声明一个 `SessionServiceDecorator` bean：

> [!quote]- 英文原文
> `SessionService` is an interface, and the session advisors take one.
> A decorator adds a cross-cutting concern, authorization for example, to every read and write.
> With Spring Boot, declare a `SessionServiceDecorator` bean:

```java
@Bean
SessionServiceDecorator authorizingSessionService() {
    return sessionService -> new AuthorizingSessionService(sessionService);
}
```

- **装饰器只作用于自动配置的服务。** 当上下文中恰好有一个 `SessionRepository` bean（由 JDBC starter 提供）时，Spring AI 会创建该服务。你自己的 `SessionService` bean 会取代它，手动基于 `InMemorySessionRepository` 构建的服务同样如此：装饰器不会作用于这两者，因此这类服务需要你自己包装。

- **最后一个装饰器位于最外层。** 装饰器按 bean 顺序应用：第一个包装服务本身，之后的每一个包装前一个的结果。因此调用会最先经过最后一个装饰器。需要在其他装饰器之前进行检查的装饰器，应给予最低的优先级。

> [!quote]- 英文原文
> - **The decorators apply to the auto-configured service only.**
> Spring AI creates it when the context holds exactly one `SessionRepository` bean, which the JDBC starter contributes.
> A `SessionService` bean of your own replaces it, and so does a service you build by hand on an `InMemorySessionRepository`: the decorators are not applied to either, so wrap such a service yourself.
>
> - **The last decorator is the outermost.**
> The decorators are applied in bean order: the first wraps the service itself, each next one wraps the result.
> A call therefore passes the last decorator first.
> Give a decorator that has to check before the others the lowest precedence.

## 你自己的存储库（A store of your own）

[[JDBC Session Repository#实现存储库（Implementing a repository）|实现存储库]]描述了 `SessionRepository` 的契约。`spring-ai-test` 中的 `AbstractSessionRepositoryContractTests` 会检查该契约：继承它并返回你的存储库即可。它的测试中包含本页所述、存储库必须遵守的规则：你自己的事件类型会经由存储库处理，也包括名称达到最大长度的情况；按类型读取会返回该类型的事件；多个以同一版本追加的写入者中，恰好只有一个会被追加。

> [!quote]- 英文原文
> [[JDBC Session Repository#实现存储库（Implementing a repository）|Implementing a repository]] describes the contract of a `SessionRepository`.
> `AbstractSessionRepositoryContractTests` in `spring-ai-test` checks it: subclass it and return your repository.
> Among its tests are the rules of this page that a store has to keep: an event type of your own goes through the store, with a name of the longest length too; a read by type returns the events of that type; and of several writers that append with the same version, exactly one is appended.

**来源**：[扩展点](https://docs.spring.io/spring-ai/reference/memory/session/extending.html) · Spring AI 2.1.1 · 译于 2026-12-20
