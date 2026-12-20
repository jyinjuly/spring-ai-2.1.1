---
title: 召回
source: https://docs.spring.io/spring-ai/reference/memory/session/recall.html
source_title: Recall
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 召回（Recall）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

压缩通过把较早的消息移出活动视图，让提示词保持精简。这些消息仍留在日志中。召回就是重新找到它们的方式：对会话消息做关键词搜索——供你的代码使用，并通过工具供模型使用。

> [!quote]- 英文原文
> A compaction keeps the prompt small by taking older messages out of the active view. They stay in the log. Recall is how they are found again: a keyword search over the messages of a session, for your code and, through a tool, for the model.

## 搜索会话（Searching a session）

`SessionService.searchEvents(id, query)` 返回 `EventQuery` 找到的消息事件，按从最早到最晚的顺序，每次一页。

> [!quote]- 英文原文
> `SessionService.searchEvents(id, query)` returns the message events an `EventQuery` finds, oldest first, a page at a time.

```java
// The first page of the messages that contain "invoice", ignoring case
List<SessionEvent> found = sessionService.searchEvents(id, EventQuery.keyword("invoice"));

// Messages that contain both words, from the last week, second page of 20
EventQuery query = EventQuery.builder()
    .keywords("invoice", "refund")
    .matchMode(EventQuery.MatchMode.ALL)
    .since(Instant.now().minus(7, ChronoUnit.DAYS))
    .page(1)
    .pageSize(20)
    .build();
```

| 选项 | 含义 |
| --- | --- |
| `keywords` | 一个或多个关键词，最多 20 个，每个最多 200 个字符。当一条消息的文本包含某个关键词时即匹配，不区分大小写。关键词按字面文本处理：`%`、`_` 和 `[` 不是通配符。 |
| `matchMode` | `ANY`（默认）匹配包含任一关键词的消息；`ALL` 匹配包含所有关键词的消息。 |
| `messageTypes` | 要搜索的消息类型；默认搜索所有类型。 |
| `since` | 只搜索该时刻及之后的事件，精确到微秒。 |
| `page`, `pageSize` | 匹配结果从 0 开始的页码及其大小，默认为 10，最大为 100。一次搜索只在前 1000 条匹配内分页；超出该范围的页会被拒绝。 |

> [!quote]- 英文原文
> | Option | Meaning |
> | --- | --- |
> | `keywords` | One or more keywords, at most 20, each at most 200 characters. A keyword matches when the text of a message contains it, ignoring case. It is taken as text: `%`, `_` and `[` are not wildcards. |
> | `matchMode` | `ANY`, the default, matches a message that contains one of the keywords; `ALL` a message that contains every one. |
> | `messageTypes` | The message types to search; every type by default. |
> | `since` | Only events at or after this instant, to the microsecond. |
> | `page`, `pageSize` | The zero-based page of matches and its size, 10 by default and at most 100. A search pages within the first 1000 matches; a page beyond them is rejected. |

这些边界让单次搜索的开销保持有界：存储库从第一条匹配开始读取，一直读到所请求的那一页为止。

> [!quote]- 英文原文
> The bounds keep the cost of one search bounded: a store reads the matches from the first one up to the page asked for.

搜索覆盖的范围，正是它与为提示词服务的 [[Event Filtering|`EventFilter`]] 读取之间的区别：

- **整份日志。** 搜索能找到压缩所覆盖的那些事件。它不看活动视图。

- **仅限消息，按消息文本搜索。** 其他类型的事件不会被搜索。工具结果的数据放在消息文本之外，因此找不到它。

- **从不搜索合成事件。** 摘要只是重述日志中仍然保留的内容。

- **只针对一个会话。** 搜索绝不会读取另一个会话。要搜索某个用户的各个会话，请用 `findByMetadata(SessionAttributes.PRINCIPAL_NAME, name)` 把它们列出来，再逐个搜索。

- **ASCII 之外的字符遵循存储库的规则。** ASCII 文本在各处的匹配方式相同。对于其他文本，由数据库按其排序规则（collation）决定：例如 MySQL 和 MariaDB 默认忽略重音，因此在它们上面 `cafe` 能找到 `café`，而在 PostgreSQL 上不行。数据库会对关键词和文本都做大小写折叠，所以一条消息总能匹配它自己的词。

> [!quote]- 英文原文
> What a search covers is the difference from an [[Event Filtering|`EventFilter`]] read, which serves the prompt:
>
> - **The whole log.** A search finds the events a compaction covered. It does not look at the active view.
>
> - **Messages only, by their text.** Events of other types are not searched. A tool result carries its data outside the message text, so it is not found.
>
> - **Never synthetic events.** A summary repeats what the log still holds.
>
> - **One session.** A search never reads another session. To search the sessions of one user, list them with `findByMetadata(SessionAttributes.PRINCIPAL_NAME, name)` and search each.
>
> - **Letters beyond ASCII follow the store.** ASCII text is matched the same way everywhere. For other text a database decides by its collation: MySQL and MariaDB, for example, ignore accents by default, so `cafe` finds `café` there and not on PostgreSQL. The database folds the case of both the keyword and the text, so a message always matches its own words.

`JdbcSessionRepository` 在 SQL 中执行搜索。没有实现该能力的存储库会读取会话的日志并在内存中匹配，这正是 `EventQuery.apply(events)` 所做的。

> [!quote]- 英文原文
> `JdbcSessionRepository` runs the search in SQL. A repository that does not implement it reads the session’s log and matches in memory, which is what `EventQuery.apply(events)` does.

## `conversation_search` 工具（The conversation_search tool）

`SessionRecallTools` 把同样的搜索作为工具提供给模型。当模型需要某些已不在其上下文中的内容时，就会调用它。

> [!quote]- 英文原文
> `SessionRecallTools` gives the model the same search as a tool. The model calls it when it needs something that is no longer in its context.

```java
ChatClient client = ChatClient.builder(chatModel)
    .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
    .defaultTools(SessionRecallTools.builder(sessionService).build())
    .build();

String reply = client.prompt()
    .user(text)
    .advisors(SessionAdvisors.session(sessionId))
    .toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))   (1)
    .call()
    .content();
```

1. 该工具从工具上下文中读取要搜索的会话。不是 `String` 的值（例如 `UUID`）会取其文本形式。Advisor 参数不会到达工具，因此会话 id 要传两次：一次给 advisors，一次给工具上下文。两者使用同一个键。[[Recall#为工具提供会话 id（Giving the tool the session id）|为工具提供会话 id]] 说明了如何只传一次。

> [!quote]- 英文原文
> 1. The tool reads the session to search from the tool context. A value that is not a `String`, a `UUID` for example, is taken by its text. Advisor parameters do not reach a tool, so the session id is passed twice: to the advisors and to the tool context. Both use the same key. [[Recall#为工具提供会话 id（Giving the tool the session id）|Giving the tool the session id]] shows how to pass it once.

该工具从模型那里接收以下参数：

| 参数 | 含义 |
| --- | --- |
| `query` | 一个或多个关键词，用逗号分隔。关键词是字面文本：`invoice, refund` 查找两个词，`invoice refund` 查找该确切短语。 |
| `match` | `any`（默认）或 `all`。其他值会得到一段错误文本。 |
| `page` | 匹配结果的页码，从 0 开始。 |

> [!quote]- 英文原文
> The tool takes these arguments from the model:
>
> | Argument | Meaning |
> | --- | --- |
> | `query` | One or more keywords, separated by commas. A keyword is literal text: `invoice, refund` looks for two words, `invoice refund` for that exact phrase. |
> | `match` | `any`, the default, or `all`. Another value gets an error text. |
> | `page` | The page of matches, starting at 0. |

它按从最早到最晚的顺序，以一页 JSON 返回匹配结果：

> [!quote]- 英文原文
> It returns one page of matches as JSON, oldest first:

```json
{
  "results": [
    { "timestamp": "2026-11-11T09:30:00Z", "type": "user", "text": "Where is my invoice?" }
  ],
  "nextPage": 1
}
```

当页面已满时会出现 `nextPage`，表示后面可能还有更多匹配，而且搜索仍可读取那一页。没有匹配时，工具回答 “No results found.”；在更靠后的页面上则回答 “No more results.”。超出上述边界的查询会得到一段错误文本，模型可以据此采取行动。

> [!quote]- 英文原文
> `nextPage` is there when the page is full, so more matches may follow, and the search can still read that page. Without a match the tool answers "No results found.", and "No more results." on a later page. A query beyond the bounds above gets an error text the model can act on.

有两个构建器选项可以限制一次调用放进提示词的内容：

- `pageSize(n)`：每页的匹配数，默认为 10。

- `maxTextLength(n)`：一条结果文本的最大长度，默认为 1000 个字符。更长的消息会被裁剪成围绕其第一个关键词的摘录，裁剪处用 `…` 表示。没有这个限制，搜索就可能把压缩移出提示词的内容又放回提示词中。

> [!quote]- 英文原文
> Two builder options bound what one call puts into the prompt:
>
> - `pageSize(n)`: the matches on a page, 10 by default.
>
> - `maxTextLength(n)`: the longest text of a result, 1000 characters by default. A longer message is cut to an excerpt around the first keyword it holds, with `…​` where it was cut. Without this bound a search could put back into the prompt what a compaction took out.

搜索覆盖整份日志，也包括当前轮次，因此提出问题的这条消息本身也可能出现在它自己的匹配结果中。

> [!quote]- 英文原文
> The search covers the whole log, the current turn included, so the message that asks the question can be among its own matches.

模型从不指定会话。该工具只搜索工具上下文中的那个会话，别的什么都不搜索，而且它只进行读取。

> [!quote]- 英文原文
> The model never names the session. The tool searches the session of the tool context and nothing else, and it only reads.

## 为工具提供会话 id（Giving the tool the session id）

工具需要调用中的工具上下文里带有会话 id。有两种方式可以把它放进去。

> [!quote]- 英文原文
> The tool needs the session id in the tool context of the call. There are two ways to put it there.

### 每次调用时传入（Pass it on every call）

这是默认方式，如上所示：在 `advisors(SessionAdvisors.session(sessionId))` 旁边加上 `toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))`。凡是你的代码没有放进去的内容，都不会到达工具上下文。

> [!quote]- 英文原文
> This is the default, shown above: `toolContext(Map.of(SessionRecallTools.SESSION_ID_CONTEXT_KEY, sessionId))` next to `advisors(SessionAdvisors.session(sessionId))`. Nothing reaches the tool context that your code did not put there.

如果一次调用漏掉了它，只有两种出错方式，而且只在模型决定搜索时才会发生：

- 工具上下文中没有会话 id 时，工具不会搜索任何内容，并告诉模型搜索不可用。

- 完全没有工具上下文时，该调用会以 `IllegalArgumentException` 失败：这时 Spring AI 不会调用接收 `ToolContext` 的工具。

> [!quote]- 英文原文
> A call that leaves it out goes wrong in one of two ways, and only when the model decides to search:
>
> - With a tool context that does not hold the session id, the tool searches nothing and tells the model that the search is unavailable.
>
> - With no tool context at all, the call fails with an `IllegalArgumentException`: Spring AI does not call a tool that takes a `ToolContext` then.

### 让轮次 advisor 添加它（Let the turn advisor add it）

使用 `sessionIdInToolContext(true)` 后，`SessionTurnAdvisor` 会把会话 id 放进它提供建议的每次调用的工具上下文中。这样会话 id 就只需传一次：

> [!quote]- 英文原文
> With `sessionIdInToolContext(true)` the `SessionTurnAdvisor` puts the session id into the tool context of every call it advises. The session id is then passed once:

```java
ChatClient client = ChatClient.builder(chatModel)
    .defaultAdvisors(SessionAdvisors.builder(sessionService)
        .sessionIdInToolContext(true)
        .build())
    .defaultTools(SessionRecallTools.builder(sessionService).build())
    .build();

String reply = client.prompt()
    .user(text)
    .advisors(SessionAdvisors.session(sessionId))
    .call()
    .content();
```

你的代码在工具上下文中设置的会话 id 会保留下来，工具上下文的其他条目也会保留。该选项位于轮次 advisor 上，因此需要 `SessionAdvisors` 或者你自己的 `SessionTurnAdvisor`；单靠记忆 advisor 不会添加这个 id。

> [!quote]- 英文原文
> A session id your code sets in the tool context stands, and the other entries of the tool context are kept. The option is on the turn advisor, so it needs `SessionAdvisors` or a `SessionTurnAdvisor` of your own; the memory advisor alone does not add the id.

它默认关闭，因为工具上下文并非会话工具私有。它会传给该调用中的每个工具。开启该选项会带来以下后果：

- **每个接收 `ToolContext` 的工具都会看到会话 id**，而不只是 `conversation_search`。

- **MCP 服务器会收到它。** Spring AI 会把工具上下文的条目作为工具调用的元数据发送给 MCP 服务器。开启该选项后，模型调用的每个 MCP 工具都会把会话 id 带到它的服务器。要阻止它外传，请声明一个省略该键的 `ToolContextToMcpMetaConverter` bean：

    ```java
    @Bean
    ToolContextToMcpMetaConverter toolContextToMcpMetaConverter() {
        ToolContextToMcpMetaConverter defaults = ToolContextToMcpMetaConverter.defaultConverter();
        return toolContext -> {
            Map<String, Object> meta = new HashMap<>(defaults.convert(toolContext));
            meta.remove(SessionRecallTools.SESSION_ID_CONTEXT_KEY);
            return meta;
        };
    }
    ```

- **接收 `ToolContext` 的工具不再因为缺少工具上下文而被拒绝。** 未开启该选项时，如果调用到达一个接收 `ToolContext` 的工具却没有工具上下文，Spring AI 会让该调用失败。开启后，工具上下文永远不为空，因此工具会运行，但它的上下文里只有会话 id，没有该工具可能期望的其他条目。

> [!quote]- 英文原文
> It is off by default because the tool context is not private to the session tools. It goes to every tool of the call. Turning the option on has these consequences:
>
> - **Every tool that takes a `ToolContext` sees the session id**, not only `conversation_search`.
>
> - **MCP servers receive it.** Spring AI sends the entries of the tool context to an MCP server as the metadata of a tool call. With the option on, every MCP tool the model calls carries the session id to its server. To keep it out, declare a `ToolContextToMcpMetaConverter` bean that leaves the key out:
>
> - **A tool that takes a `ToolContext` is no longer refused for a missing tool context.** Without the option, Spring AI fails a call that reaches such a tool with no tool context. With it, the tool context is never empty, so the tool runs, with a context that holds the session id and none of the entries the tool may expect.

前两个后果同样适用于第一种方式，只要你的代码把会话 id 放进了工具上下文。区别在于，在那种方式下这是你的代码逐次调用做出的选择。

> [!quote]- 英文原文
> The first two consequences apply to the first way as well, from the moment your code puts the session id into the tool context. The difference is that there it is your code’s choice, call by call.

**来源**：[Recall](https://docs.spring.io/spring-ai/reference/memory/session/recall.html) · Spring AI 2.1.1 · 译于 2026-12-20
