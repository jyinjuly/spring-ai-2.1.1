---
title: 工具搜索工具
source: https://docs.spring.io/spring-ai/reference/tools/tool-search.html
source_title: Tool Search Tool
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工具搜索工具（Tool Search Tool）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

随着 AI agent 接入越来越多的服务——Slack、GitHub、Jira、MCP 服务器——工具库迅速增长。一个典型的多服务器配置很容易聚合 50 多个工具，在任何对话开始之前就消耗 **55,000+ 个 token**。当模型面对 30 多个名称相似的工具时，工具选择的准确率也会下降。

> [!quote]- 英文原文
> As AI agents connect to more services — Slack, GitHub, Jira, MCP servers — tool libraries grow rapidly.
> A typical multi-server setup can easily aggregate 50+ tools consuming **55,000+ tokens** before any conversation starts.
> Tool selection accuracy also degrades when models face 30+ similarly-named tools.

`ToolSearchToolCallingAdvisor` 通过用一个实现**渐进式工具披露**（progressive tool disclosure）模式的版本替换默认的 `ToolCallingAdvisor`，解决了这个问题：工具定义不再预先发送，而是按需、逐步地暴露给模型。在 OpenAI、Anthropic 和 Gemini 上进行的基准测试显示，token 消耗**减少了 34–64%**，同时保持对大型工具目录的访问能力——测量数据和方法论请参阅 [智能工具选择博客文章](https://spring.io/blog/2025/12/11/spring-ai-tool-search-tools-tzolov)。

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor` solves this by replacing the default `ToolCallingAdvisor` with an implementation of the **progressive tool disclosure** pattern: tool definitions are exposed to the model incrementally, on demand, rather than sent upfront.
> Benchmarks across OpenAI, Anthropic, and Gemini show **34–64% token reduction** while maintaining access to large tool catalogs — see the [Smart Tool Selection blog post](https://spring.io/blog/2025/12/11/spring-ai-tool-search-tools-tzolov) for measurements and methodology.

本页是该 advisor、其 `ToolIndex` 策略、配置以及 Spring Boot 自动配置的参考文档。关于该 advisor 在更广泛的工具调用架构中的概念定位，请参阅[[Tool Calling#扩展到数百个工具（Scaling to Hundreds of Tools）|扩展到数百个工具]]。

> [!quote]- 英文原文
> This page is the reference for the advisor, its `ToolIndex` strategies, configuration, and Spring Boot auto-configuration.
> For the conceptual placement of this advisor in the broader tool calling architecture, see [[Tool Calling#扩展到数百个工具（Scaling to Hundreds of Tools）|Scaling to Hundreds of Tools]].

## 工作原理（How It Works）

![工具搜索工具调用流程](<assets/Tool Search 01.png>)

*图 1 — 工具搜索工具调用流程（Tool Search Tool Calling Flow）*

`ToolSearchToolCallingAdvisor` 继承 `ToolCallingAdvisor`，并覆盖循环的初始化钩子和逐次迭代钩子。运行时流程：

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor` extends `ToolCallingAdvisor` and overrides the loop’s initialization and per-iteration hooks.
> The runtime flow:

1. **索引**——请求中的工具会在配置的 `ToolIndex` 中被索引，每个会话一次；只有当工具集合发生变化时才会重新索引。**不会向模型发送任何工具定义。**

2. **初始请求**——发给 LLM 的第一个请求只包含内置的 `toolSearchTool` 定义。

3. **发现调用**——当模型需要某项能力时，它会带一个自然语言查询去调用 `toolSearchTool`。

4. **搜索与展开**——`ToolIndex` 找到匹配的工具；这些工具的定义会被添加到下一次请求的工具中。

5. **工具调用**——现在已拥有相关定义的模型发出一次普通的工具调用。

6. **工具执行**——`ToolCallingManager` 执行被发现的工具并返回其结果。

7. **响应**——模型利用工具结果生成最终答案。

> [!quote]- 英文原文
> 1. **Indexing** — the tools of the request are indexed in the configured `ToolIndex`, once per session; they are indexed again only when the set of tools changes. **No tool definitions are sent to the model.**
>
> 2. **Initial request** — the first request to the LLM contains only the built-in `toolSearchTool` definition.
>
> 3. **Discovery call** — when the model needs a capability, it calls `toolSearchTool` with a natural-language query.
>
> 4. **Search & expand** — the `ToolIndex` finds matching tools; their definitions are added to the tools of the next request.
>
> 5. **Tool invocation** — the model, now equipped with the relevant definition, issues a normal tool call.
>
> 6. **Tool execution** — `ToolCallingManager` executes the discovered tool and returns its result.
>
> 7. **Response** — the model produces the final answer using the tool result.

被索引的工具集合按会话划定作用域（见[[Tool Search#会话作用域（Session Scoping）|会话作用域]]）；并发对话拥有彼此隔离的索引。

> [!quote]- 英文原文
> The indexed tool set is scoped per session (see [[Tool Search#会话作用域（Session Scoping）|Session Scoping]]); concurrent conversations have isolated indexes.

## 何时使用（When to Use）

**适用场景：**

- 向 `ChatClient` 注册了 10 个以上的工具。

- 工具定义在每次请求中消耗超过 10K 个 token。

- 多服务器 MCP 配置，聚合后的工具目录很大。

- 在大型工具集下出现工具选择准确率不佳的迹象。

> [!quote]- 英文原文
> **Good fit:**
>
> - 10+ tools registered with the `ChatClient`.
>
> - Tool definitions consuming more than 10K tokens per request.
>
> - Multi-server MCP setups where the aggregated tool catalog is large.
>
> - Symptoms of tool-selection accuracy issues with large tool sets.

**在以下情况下，请继续使用默认的 `ToolCallingAdvisor`：**

- 你的工具库很小（少于 10 个工具）。

- 所有工具在每个会话中都会被频繁使用。

- 工具定义非常紧凑（搜索的往返开销会超过节省下来的 token）。

> [!quote]- 英文原文
> **Stick with the default `ToolCallingAdvisor` when:**
>
> - Your tool library is small (under 10 tools).
>
> - All tools are frequently used in every session.
>
> - Tool definitions are very compact (the search round-trips would outweigh the token savings).

## 安装（Installation）

使用 Spring Boot starter 可获得最简单的配置（包含 Lucene 和自动配置）：

> [!quote]- 英文原文
> Use the Spring Boot starter for the simplest setup (includes Lucene and auto-configuration):

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-tool-search-advisor</artifactId>
</dependency>
```

**Gradle**

```gradle
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-tool-search-advisor'
}
```

或者直接使用库进行手动配置：

> [!quote]- 英文原文
> Or use the library directly for manual configuration:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-tool-search-advisor</artifactId>
</dependency>
```

**Gradle**

```gradle
dependencies {
    implementation 'org.springframework.ai:spring-ai-tool-search-advisor'
}
```

## 快速开始（Quick Start）

最快捷的方式是使用自动配置——见下文的 [[Tool Search#Spring Boot 自动配置（Spring Boot Auto-Configuration）|Spring Boot 自动配置]]。如需手动装配：

> [!quote]- 英文原文
> The fastest path is the auto-configuration — see [[Tool Search#Spring Boot 自动配置（Spring Boot Auto-Configuration）|Spring Boot Auto-Configuration]] below.
> For manual wiring:

[toolSearchQuickStart](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.toolsearch.ToolSearchTest.toolSearchQuickStart)  ^mah24j

```java
// 1. Configure a ToolIndex (semantic, keyword, or regex)
@Bean
ToolIndex toolIndex(VectorStore vectorStore) {
    return new VectorToolIndex(vectorStore);
}

// 2. Build the advisor
var toolSearchAdvisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .maxResults(5)
    .build();

// 3. Register with ChatClient — tools are indexed but NOT sent to the LLM up front
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultTools(new MyTools())
    .defaultAdvisors(toolSearchAdvisor)
    .build();

// 4. Make a request — supply a session ID via the advisor context
String answer = chatClient.prompt("Help me plan what to wear today in Amsterdam")
    .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, "user-42-session"))
    .call()
    .content();
```

## 会话作用域（Session Scoping）

`ToolSearchToolCallingAdvisor` **按会话**索引工具。会话 ID 决定一次请求能看到哪个工具索引——这实现了多租户和多对话隔离。

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor` indexes tools **per session**.
> The session ID determines which tool index a request sees — this enables multi-tenant and multi-conversation isolation.

调用方必须在每次请求时提供会话 ID。默认情况下，advisor 从 advisor 上下文中以 `MemoryAdvisor.CONVERSATION_ID` 键读取会话 ID：

> [!quote]- 英文原文
> The caller must supply a session ID with every request.
> By default the advisor reads the session ID from the advisor context under the `MemoryAdvisor.CONVERSATION_ID` key:

```java
chatClient.prompt()
    .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, "user-42-session"))
    .user("...")
    .call()
    .content();
```

如果你的应用已经用不同的键传递会话标识符——例如 `tenantId` 或 `userId`——请通过 `sessionIdKeyName(…​)`（或对应的配置属性）更改查找键：

> [!quote]- 英文原文
> If your application already passes a session identifier under a different key — for example `tenantId` or `userId` — change the lookup key via `sessionIdKeyName(…​)` (or the corresponding property):

```java
var advisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .sessionIdKeyName("tenantId")
    .build();
```

> [!note] 说明
> 如果记忆 advisor 配置了会话 ID（使用 `SessionAdvisors` 的标准模式，或已弃用的 `MessageChatMemoryAdvisor`），同一个键就已经在上下文里了——借助记忆配置，你就能“免费”获得会话作用域。

> [!quote]- 英文原文
> If memory advisors are configured with conversation IDs (the standard pattern with `SessionAdvisors`, or the deprecated `MessageChatMemoryAdvisor`), the same key is already in the context — you get session scoping "for free" by virtue of the memory setup.

## 搜索策略（Search Strategies）

`ToolIndex` 接口抽象了搜索实现。开箱即用提供四种策略：

| 策略 | 实现 | 最适合 |
| --- | --- | --- |
| **语义**（Semantic） | `VectorToolIndex` | 自然语言查询、模糊匹配、新奇的表述——当调用方描述自己需要什么，而不是说出工具名称时 |
| **关键词**（Keyword） | `LuceneToolIndex` | 精确词项匹配、快速检索、已知词汇 |
| **正则**（Regex） | `RegexToolIndex` | 查询中的词，在工具名称和描述中匹配；轻量级默认实现，无依赖 |
| **决策**（Decision） | `DecisionToolIndex` | 从自然语言请求中挑选正确的工具，并在没有适用工具时拒绝返回；需要 `DecisionModel` |

> [!quote]- 英文原文
> The `ToolIndex` interface abstracts the search implementation. Four strategies are provided out of the box:
>
> | Strategy | Implementation | Best for |
> | --- | --- | --- |
> | **Semantic** | `VectorToolIndex` | Natural-language queries, fuzzy matching, novel phrasings — when callers describe what they need rather than naming the tool |
> | **Keyword** | `LuceneToolIndex` | Exact-term matching, fast retrieval, known vocabulary |
> | **Regex** | `RegexToolIndex` | The words of the query, matched in tool names and descriptions; lightweight default with no dependencies |
> | **Decision** | `DecisionToolIndex` | Picking the right tool from natural-language requests and declining when none applies; needs a `DecisionModel` |

### VectorToolIndex 语义索引（VectorToolIndex (Semantic)）

使用基于嵌入的相似度搜索。当调用方用自然语言描述自己的需求时，这是最佳选择。

> [!quote]- 英文原文
> Uses embedding-based similarity search.
> Best when callers describe what they need in natural language.

```java
@Bean
ToolIndex vectorToolIndex(VectorStore vectorStore) {
    return new VectorToolIndex(vectorStore);
}
```

需要一个 `VectorStore` bean（例如通过 `spring-ai-starter-vector-store-pgvector`）。索引时会对工具描述进行嵌入（名称作为元数据存储），匹配需要至少 0.2 的相似度；来自 `toolSearchTool` 的查询会被嵌入，并返回前 K 个（top-K）匹配。

> [!quote]- 英文原文
> Requires a `VectorStore` bean (e.g. via `spring-ai-starter-vector-store-pgvector`).
> The tool description is embedded on indexing (the name is stored as metadata), and matches need a similarity of at least 0.2; queries from `toolSearchTool` are embedded and the top-K matches are returned.

### LuceneToolIndex 关键词索引（LuceneToolIndex (Keyword)）

使用 Apache Lucene 进行基于关键词的搜索。速度快，不需要嵌入模型。

> [!quote]- 英文原文
> Uses Apache Lucene for keyword-based search.
> Fast, no embedding model required.

```java
@Bean
ToolIndex luceneToolIndex() {
    return new LuceneToolIndex();          // default minimum score 0.25
    // return new LuceneToolIndex(0.4f);   // custom minimum score threshold
}
```

低于最低分数阈值的命中会被静默丢弃。提高阈值可以让结果更具选择性；降低阈值则更宽松。

> [!quote]- 英文原文
> Hits below the minimum score threshold are silently dropped.
> Raise the threshold to be more selective; lower it to be more permissive.

### RegexToolIndex 模式索引（RegexToolIndex (Pattern)）

将搜索查询拆分为单词，去除停用词，然后在工具名称和描述中不区分大小写地匹配这些单词，其中名称匹配的权重更高。零额外依赖。

> [!quote]- 英文原文
> Splits the search query into words, drops stop words, and matches the words, case-insensitively, in tool names and descriptions, with name matches weighted higher.
> Zero additional dependencies.

```java
@Bean
ToolIndex regexToolIndex() {
    return new RegexToolIndex();
}
```

未显式配置 `tool-index-type` 时使用的默认索引。

> [!quote]- 英文原文
> The default index when no explicit `tool-index-type` is configured.

### DecisionToolIndex 决策索引（DecisionToolIndex (Decision)）

使用[[Decision Models|决策模型]]来挑选适合请求的工具，而不是匹配关键词或嵌入。当请求与工具描述几乎没有共同词，或者不返回任何工具比返回错误的工具更好时，它最为适用。

> [!quote]- 英文原文
> Uses a [[Decision Models|decision model]] to pick the tool that fits the request, instead of matching keywords or embeddings.
> Best when requests share few words with the tool descriptions, or when returning no tool is better than returning the wrong one.

关键词索引和向量索引总是返回最接近的匹配，即使没有任何工具能够处理该请求。`DecisionToolIndex` 可以什么都不返回。每次搜索时，它在一次调用中向模型提出两个问题：

> [!quote]- 英文原文
> Keyword and vector indexes always return their closest matches, even when none of the tools can handle the request.
> `DecisionToolIndex` can return nothing.
> For each search, it asks the model two questions in a single call:

- 哪个工具最适合这个请求？

- 到底有没有工具适合这个请求？

> [!quote]- 英文原文
> - Which tool best fits the request?
>
> - Does any of the tools fit the request at all?

如果模型对第二个回答的置信度低于适用性阈值，搜索将不返回任何工具。

> [!quote]- 英文原文
> If the model’s confidence in the second answer is below the applicability threshold, the search returns no tools.

```java
@Bean
ToolIndex decisionToolIndex(DecisionModel decisionModel) {
    return DecisionToolIndex.builder(decisionModel)
            .applicabilityThreshold(0.5)   // how confident the model must be that some tool fits
            .minimumRelevance(0.0)         // drop tools with a lower probability
            .build();
}
```

| Builder 方法 | 默认值 | 描述 |
| --- | --- | --- |
| `applicabilityThreshold(double)` | `0.5` | 模型必须对“至少有一个工具适合”抱有多大的置信度。低于此值时不返回任何工具。当调用错误的工具比不调用工具更糟时，可提高该值。 |
| `minimumRelevance(double)` | `0.0` | 工具要被返回所需的最低概率。为零时，模型给出大于零概率的每个工具都会被返回。 |
| `options(DecisionOptions)` | 模型的默认值 | 每次调用模型时随请求发送的选项，例如模型名称。 |

> [!quote]- 英文原文
> | Builder method | Default | Description |
> | --- | --- | --- |
> | `applicabilityThreshold(double)` | `0.5` | How confident the model must be that at least one tool fits. Below this, no tools are returned. Raise it when calling the wrong tool is worse than calling none. |
> | `minimumRelevance(double)` | `0.0` | Lowest probability a tool needs to be returned. At zero, every tool the model gave a probability above zero is returned. |
> | `options(DecisionOptions)` | the model’s defaults | Options sent with every call to the model, such as the model name. |

每个返回的工具都带有模型赋予它的概率，作为其 `relevanceScore()`。模型选中的工具排在第一位，除非其概率低于 `minimumRelevance`，否则它会被返回。其他工具按概率顺序排列，只有概率大于零的才会被返回。因此，一个明确的请求通常返回的工具数量少于 `maxResults`（默认为 10）。

> [!quote]- 英文原文
> Each returned tool has the probability the model gave it as its `relevanceScore()`.
> The tool the model picked comes first, and is returned unless its probability is below `minimumRelevance`.
> The other tools follow in order of probability, and only those with a probability above zero are returned.
> So a clear-cut request often returns fewer tools than `maxResults`, which defaults to ten.

例如，“bill Acme Corp for last month”能找到 `createInvoice`，尽管它与该工具没有任何共同词；而“what is the capital of Peru”则不返回任何工具。

> [!quote]- 英文原文
> For example, "bill Acme Corp for last month" finds `createInvoice` even though it shares no word with the tool, and "what is the capital of Peru" returns no tools.

还有几点需要了解：

- 请求上的 `categoryFilter` 会把搜索限制在名称或描述包含该值的工具中；当没有工具匹配时，它会被忽略。

- 当会话只有一个工具时，只向模型询问该工具是否适合，那个概率就成为它的分数。

- 未知或空的会话不会调用模型，直接不返回任何工具。

- 如果模型拒绝回答，则不返回任何工具。

> [!quote]- 英文原文
> A few more things to know:
>
> - A `categoryFilter` on the request limits the search to tools whose name or description contains it, and is ignored when no tool matches.
>
> - When the session has only one tool, the model is asked only whether that tool fits, and that probability becomes its score.
>
> - An unknown or empty session returns no tools without calling the model.
>
> - If the model refuses to answer, no tools are returned.

每次搜索时，会话中的所有工具都会被发送给模型。这对几十个工具来说效果不错，但每增加一个工具，提示词就会变大。对于数百个工具，请先用更廉价的索引（例如 `VectorToolIndex`）进行初筛，再让 `DecisionToolIndex` 从候选列表中挑选。

> [!quote]- 英文原文
> All the tools in the session are sent to the model on every search.
> This works well for tens of tools, but the prompt grows with each tool you add.
> For hundreds of tools, shortlist them first with a cheaper index, such as `VectorToolIndex`, and let `DecisionToolIndex` choose from the shortlist.

## 配置（Configuration）

`ToolSearchToolCallingAdvisor.Builder` 继承 `ToolCallingAdvisor.Builder`，并添加了搜索专用的选项。继承来的设置请参阅 [[ToolCallingAdvisor#Builder 选项（Builder Options）|ToolCallingAdvisor 构建器选项]]。

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor.Builder` extends `ToolCallingAdvisor.Builder` and adds search-specific options.
> See [[ToolCallingAdvisor#Builder 选项（Builder Options）|ToolCallingAdvisor Builder Options]] for inherited settings.

| 选项 | 描述 | 默认值 |
| --- | --- | --- |
| `toolIndex(ToolIndex)` | 要使用的搜索实现。 | **必需** |
| `maxResults(Integer)` | 每次 `toolSearchTool` 调用返回的工具引用最大数量。为 `null` 时，模型可以传入一个限制；如果它不传，索引最多返回十个。 | `null` |
| `systemMessageSuffix(String)` | 追加到系统消息的自定义提示词后缀，用于指示模型如何使用 `toolSearchTool`。 | 内置模板（见 `DEFAULT_SYSTEM_PROMPT_SUFFIX.md`） |
| `referenceToolNameAccumulation(boolean)` | 为 `true` 时，汇总此前所有 `toolSearchTool` 调用中发现的工具名称并注入。为 `false` 时，只使用最近一个轮次的结果（包括该轮次内所有并行的 `toolSearchTool` 调用）。 | `true` |
| `sessionIdKeyName(String)` | 用于查找对话/会话 ID 的 advisor 上下文键。 | `MemoryAdvisor.CONVERSATION_ID` |
| `evictionStrategy(ToolIndexEvictionStrategy)` | 决定何时释放会话工具索引。见[[Tool Search#索引驱逐（Index Eviction）\|索引驱逐]]。 | `LruEvictionStrategy(1000)` |

> [!quote]- 英文原文
> | Option | Description | Default |
> | --- | --- | --- |
> | `toolIndex(ToolIndex)` | The search implementation to use. | **Required** |
> | `maxResults(Integer)` | Maximum tool references returned per `toolSearchTool` call. When `null`, the model may pass a limit; if it does not, the index returns up to ten. | `null` |
> | `systemMessageSuffix(String)` | Custom prompt suffix appended to the system message to instruct the model on how to use `toolSearchTool`. | Built-in template (see `DEFAULT_SYSTEM_PROMPT_SUFFIX.md`) |
> | `referenceToolNameAccumulation(boolean)` | When `true`, tool names discovered across all prior `toolSearchTool` calls are accumulated and injected. When `false`, only the results from the most recent turn are used (including all parallel `toolSearchTool` calls within that turn). | `true` |
> | `sessionIdKeyName(String)` | Advisor context key used to look up the conversation/session ID. | `MemoryAdvisor.CONVERSATION_ID` |
> | `evictionStrategy(ToolIndexEvictionStrategy)` | Determines when session tool indexes are freed. See [[Tool Search#索引驱逐（Index Eviction）\|Index Eviction]]. | `LruEvictionStrategy(1000)` |

## ToolIndex API（ToolIndex API）

`ToolIndex` 接口及其配套类型（`ToolSearchRequest`、`ToolSearchResponse`、`ToolReference`）位于 `spring-ai-tool-search-tool` 模块的 `org.springframework.ai.tool.toolsearch` 包下。内置实现（`LuceneToolIndex`、`VectorToolIndex`、`RegexToolIndex`、`DecisionToolIndex`）也在这个模块中。

> [!quote]- 英文原文
> The `ToolIndex` interface and its companion types (`ToolSearchRequest`, `ToolSearchResponse`, `ToolReference`) live in the `spring-ai-tool-search-tool` module under `org.springframework.ai.tool.toolsearch`.
> The built-in implementations (`LuceneToolIndex`, `VectorToolIndex`, `RegexToolIndex`, `DecisionToolIndex`) are also in this module.

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-tool-search-tool</artifactId>
</dependency>
```

```java
public interface ToolIndex {

    void indexTool(String sessionId, ToolReference toolReference);

    /** Default implementation loops over indexTool. */
    default void indexTools(String sessionId, List<ToolReference> toolReferences) { ... }

    ToolSearchResponse search(ToolSearchRequest request);

    void clearIndex(String sessionId);
}
```

每个操作都以 `sessionId` 为作用域。当你需要自定义搜索策略时——例如由数据库支撑、可按角色过滤的工具目录，或带缓存的远程工具注册表——可以直接实现 `ToolIndex`。

> [!quote]- 英文原文
> Every operation is scoped by `sessionId`.
> Implement `ToolIndex` directly when you need a custom search strategy — for example, a database-backed catalog with role-based filtering, or a cached remote tool registry.

## 索引驱逐（Index Eviction）

按会话维护的工具索引会消耗内存。`ToolIndexEvictionStrategy` 决定何时释放它们。

> [!quote]- 英文原文
> Per-session tool indexes consume memory.
> The `ToolIndexEvictionStrategy` decides when to free them.

默认情况下（`LruEvictionStrategy(1000)`），最多保留 1,000 个活动会话，一旦超出上限就会驱逐最近最少使用的会话。可以调用 `advisor.evictSession(sessionId)` 来主动释放某个会话（例如在登出时）。

> [!quote]- 英文原文
> By default (`LruEvictionStrategy(1000)`), up to 1,000 active sessions are retained and the least-recently-used session is evicted once the cap is exceeded.
> Call `advisor.evictSession(sessionId)` to release a session eagerly (e.g. on logout).

驱逐是在每次请求时惰性评估的——不需要后台线程。

> [!quote]- 英文原文
> Eviction is evaluated lazily on each request — no background thread is required.

内置了五种策略：

| 策略 | 行为 |
| --- | --- |
| `LruEvictionStrategy(maxSessions)`（**默认**） | 一旦活动会话数量超过 `maxSessions`，就驱逐最近最少使用的会话。 |
| `NeverEvictStrategy.INSTANCE` | 永不自动驱逐；索引会一直保留，直到显式调用 `evictSession()`。 |
| `AlwaysEvictStrategy.INSTANCE` | 在每次请求前清除会话的索引，强制每一轮都完整重建索引。适用于测试，或者工具集在每次请求时都会变化的场景。 |
| `TtlEvictionStrategy(duration)` | 驱逐最后访问时间超过给定 TTL 的会话。 |
| `CompositeEvictionStrategy(strategies…​)` | 委托给多个策略；只要**任一**委托策略要求驱逐，就会驱逐该会话。 |

> [!quote]- 英文原文
> Five built-in strategies are provided:
>
> | Strategy | Behavior |
> | --- | --- |
> | `LruEvictionStrategy(maxSessions)` (**default**) | Evicts the least-recently-used session once the number of active sessions exceeds `maxSessions`. |
> | `NeverEvictStrategy.INSTANCE` | Never evicts automatically; indexes persist until `evictSession()` is called explicitly. |
> | `AlwaysEvictStrategy.INSTANCE` | Clears a session’s index before every request, forcing a full re-index each turn. Useful for testing or when tool sets change every request. |
> | `TtlEvictionStrategy(duration)` | Evicts sessions whose last-access time exceeds the given TTL. |
> | `CompositeEvictionStrategy(strategies…​)` | Delegates to multiple strategies; evicts a session if **any** delegate requests it. |

```java
// Default: LRU cap of 1000 sessions — no configuration needed
var advisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .build();

// Never evict — manage session lifetime yourself
var advisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .evictionStrategy(NeverEvictStrategy.INSTANCE)
    .build();

// Always evict — re-index every request (useful for testing)
var advisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .evictionStrategy(AlwaysEvictStrategy.INSTANCE)
    .build();

// LRU with custom cap
var advisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .evictionStrategy(new LruEvictionStrategy(200))
    .build();

// Evict sessions idle for more than 30 minutes
var advisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .evictionStrategy(new TtlEvictionStrategy(Duration.ofMinutes(30)))
    .build();

// Combine: TTL + LRU cap
var advisor = ToolSearchToolCallingAdvisor.builder()
    .toolIndex(toolIndex)
    .evictionStrategy(new CompositeEvictionStrategy(
        new TtlEvictionStrategy(Duration.ofMinutes(30)),
        new LruEvictionStrategy(200)))
    .build();
```

## Spring Boot 自动配置（Spring Boot Auto-Configuration）

`spring-ai-starter-tool-search-advisor` starter 提供零样板代码的配置。只需一个属性即可启用：

> [!quote]- 英文原文
> The `spring-ai-starter-tool-search-advisor` starter provides zero-boilerplate setup.
> Enable it with a single property:

[toolSearchAutoConfiguration](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.toolsearch.ToolSearchTest.toolSearchAutoConfiguration)  ^8me2xs

```properties
spring.ai.chat.client.tool-search-advisor.enabled=true
```

启用后，自动配置会：

- 注册一个类型为 `ToolCallingAdvisor.Builder<?>` 的 `ToolSearchToolCallingAdvisor.Builder` bean。由于默认构建器上有 `@ConditionalOnMissingBean` 保护，这会透明地替换默认的 `ToolCallingAdvisor`——无需对 `ChatClient` 做任何代码更改。底层机制请参阅[[The Tool Calling Loop#自动配置集成（Auto-Configuration Integration）|自定义 ToolAdvisor：自动配置集成]]。

- 自动注册一个 `ToolIndex` bean，除非你的应用显式声明了一个。

> [!quote]- 英文原文
> When enabled, the auto-configuration:
>
> - Registers a `ToolSearchToolCallingAdvisor.Builder` bean typed as `ToolCallingAdvisor.Builder<?>`.
> This transparently replaces the default `ToolCallingAdvisor` thanks to the `@ConditionalOnMissingBean` guard on the default builder — no code changes to your `ChatClient` are needed.
> See [[The Tool Calling Loop#自动配置集成（Auto-Configuration Integration）|Custom ToolAdvisor: Auto-Configuration Integration]] for the underlying mechanism.
>
> - Auto-registers a `ToolIndex` bean unless your application declares one explicitly.

### ToolIndex 自动选择（ToolIndex Auto-Selection）

设置 `spring.ai.chat.client.tool-search-advisor.tool-index-type` 以选择实现：

| 值 | 实现 | 要求 |
| --- | --- | --- |
| `regex`（**默认**） | `RegexToolIndex` | 无额外依赖 |
| `lucene` | `LuceneToolIndex` | classpath 上有 `org.apache.lucene:lucene-core`（starter 已内置） |
| `vector` | `VectorToolIndex` | 应用上下文中有 `VectorStore` bean |
| `decision` | `DecisionToolIndex` | 应用上下文中有 `DecisionModel` bean |

> [!quote]- 英文原文
> Set `spring.ai.chat.client.tool-search-advisor.tool-index-type` to select the implementation:
>
> | Value | Implementation | Requirements |
> | --- | --- | --- |
> | `regex` (**default**) | `RegexToolIndex` | No additional dependencies |
> | `lucene` | `LuceneToolIndex` | `org.apache.lucene:lucene-core` on the classpath (bundled in the starter) |
> | `vector` | `VectorToolIndex` | A `VectorStore` bean in the application context |
> | `decision` | `DecisionToolIndex` | A `DecisionModel` bean in the application context |

应用声明的自定义 `ToolIndex` bean 始终优先——`@ConditionalOnMissingBean` 会跳过自动配置的那个。

> [!quote]- 英文原文
> A custom `ToolIndex` bean declared by the application always takes precedence — `@ConditionalOnMissingBean` skips the auto-configured one.

### 配置属性参考（Configuration Properties Reference）

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.client.tool-search-advisor.enabled` | 启用该 advisor。为 `true` 时替换默认的 `ToolCallingAdvisor`。 | `false` |
| `spring.ai.chat.client.tool-search-advisor.tool-index-type` | `ToolIndex` 实现：`regex`、`lucene`、`vector` 或 `decision`。 | `regex` |
| `spring.ai.chat.client.tool-search-advisor.max-results` | 每次搜索调用返回的工具引用最大数量。`null` 使用内置默认值。 | `null` |
| `spring.ai.chat.client.tool-search-advisor.system-message-suffix` | 追加到系统消息的自定义提示词后缀。`null` 使用内置模板。 | `null` |
| `spring.ai.chat.client.tool-search-advisor.reference-tool-name-accumulation` | 为 `true` 时，跨所有搜索轮次累积工具名称；为 `false` 时，只保留最近一个轮次（包括其中的所有并行调用）。 | `true` |
| `spring.ai.chat.client.tool-search-advisor.session-id-key-name` | 携带对话/会话 ID 的 advisor 上下文键。 | `chat_memory_conversation_id` |
| `spring.ai.chat.client.tool-search-advisor.advisor-order` | 该 advisor 在 advisor 链中的位置。 | `HIGHEST_PRECEDENCE + 300` |
| `spring.ai.chat.client.tool-search-advisor.eviction.lru-max-sessions` | LRU 驱逐策略保留的最大活动会话数。 | `1000` |
| `spring.ai.chat.client.tool-search-advisor.eviction.ttl` | 空闲会话的 TTL。设置后会使用 LRU+TTL 组合策略。接受 `java.time.Duration` 字符串（例如 `30m`、`1h`）。 | `null` |
| `spring.ai.chat.client.tool-search-advisor.lucene.min-score-threshold` | 命中结果被纳入所需的最低 Lucene 分数。在 `tool-index-type=lucene` 时适用。 | `0.25` |
| `spring.ai.chat.client.tool-search-advisor.decision.applicability-threshold` | 在返回任何工具之前，决策模型必须对“至少有一个工具适合”抱有多大的置信度。在 `tool-index-type=decision` 时适用。 | `0.5` |
| `spring.ai.chat.client.tool-search-advisor.decision.minimum-relevance` | 工具要被返回所需的最低概率。在 `tool-index-type=decision` 时适用。 | `0.0` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.chat.client.tool-search-advisor.enabled` | Enable the advisor. Replaces the default `ToolCallingAdvisor` when `true`. | `false` |
> | `spring.ai.chat.client.tool-search-advisor.tool-index-type` | `ToolIndex` implementation: `regex`, `lucene`, `vector`, or `decision`. | `regex` |
> | `spring.ai.chat.client.tool-search-advisor.max-results` | Maximum tool references returned per search call. `null` uses the built-in default. | `null` |
> | `spring.ai.chat.client.tool-search-advisor.system-message-suffix` | Custom prompt suffix appended to the system message. `null` uses the built-in template. | `null` |
> | `spring.ai.chat.client.tool-search-advisor.reference-tool-name-accumulation` | When `true`, accumulate tool names across all search turns; when `false`, keep only the most recent turn (all parallel calls within it included). | `true` |
> | `spring.ai.chat.client.tool-search-advisor.session-id-key-name` | Advisor context key that carries the conversation/session ID. | `chat_memory_conversation_id` |
> | `spring.ai.chat.client.tool-search-advisor.advisor-order` | Position of this advisor in the advisor chain. | `HIGHEST_PRECEDENCE + 300` |
> | `spring.ai.chat.client.tool-search-advisor.eviction.lru-max-sessions` | Maximum active sessions retained by the LRU eviction strategy. | `1000` |
> | `spring.ai.chat.client.tool-search-advisor.eviction.ttl` | TTL for idle sessions. When set, a composite LRU+TTL strategy is used. Accepts a `java.time.Duration` string (e.g. `30m`, `1h`). | `null` |
> | `spring.ai.chat.client.tool-search-advisor.lucene.min-score-threshold` | Minimum Lucene score for a hit to be included. Applies when `tool-index-type=lucene`. | `0.25` |
> | `spring.ai.chat.client.tool-search-advisor.decision.applicability-threshold` | How confident the decision model must be that at least one tool fits before any tool is returned. Applies when `tool-index-type=decision`. | `0.5` |
> | `spring.ai.chat.client.tool-search-advisor.decision.minimum-relevance` | Lowest probability a tool needs to be returned. Applies when `tool-index-type=decision`. | `0.0` |

### 示例配置（Example Configurations）

**使用自定义阈值和 TTL 驱逐的 Lucene：**

> [!quote]- 英文原文
> **Lucene with custom threshold and TTL eviction:**

```properties
spring.ai.chat.client.tool-search-advisor.enabled=true
spring.ai.chat.client.tool-search-advisor.tool-index-type=lucene
spring.ai.chat.client.tool-search-advisor.lucene.min-score-threshold=0.4
spring.ai.chat.client.tool-search-advisor.eviction.ttl=30m
```

**向量搜索（需要 `VectorStore` bean）：**

> [!quote]- 英文原文
> **Vector search (requires a `VectorStore` bean):**

```properties
spring.ai.chat.client.tool-search-advisor.enabled=true
spring.ai.chat.client.tool-search-advisor.tool-index-type=vector
```

**仅当模型确信有工具适合时才返回工具的决策索引（需要 `DecisionModel` bean）：**

> [!quote]- 英文原文
> **Decision index that returns tools only when the model is confident one fits (requires a `DecisionModel` bean):**

```properties
spring.ai.chat.client.tool-search-advisor.enabled=true
spring.ai.chat.client.tool-search-advisor.tool-index-type=decision
spring.ai.chat.client.tool-search-advisor.decision.applicability-threshold=0.7
```

**多租户部署的自定义会话 ID 键：**

> [!quote]- 英文原文
> **Custom session-ID key for a multi-tenant deployment:**

```properties
spring.ai.chat.client.tool-search-advisor.enabled=true
spring.ai.chat.client.tool-search-advisor.tool-index-type=vector
spring.ai.chat.client.tool-search-advisor.session-id-key-name=tenantId
```

## 另见（See Also）

- [[Tool Calling#扩展到数百个工具（Scaling to Hundreds of Tools）|工具调用：扩展到数百个工具]]——概念概览

- [[ToolCallingAdvisor]]——基类及其继承的构建器选项

- [[Tool Call Confirmation#工具搜索工具（Tool Search Tool）|工具调用确认：工具搜索工具]]——对已披露且需要人工确认的工具暂停执行

- [智能工具选择：节省 34–64% 的 token](https://spring.io/blog/2025/12/11/spring-ai-tool-search-tools-tzolov)（2025 年 12 月）——基准测试与方法论

- [[Guide： Dynamic Tool Discovery|动态工具发现指南]]——完整示例

> [!quote]- 英文原文
> - [[Tool Calling#扩展到数百个工具（Scaling to Hundreds of Tools）|Tool Calling: Scaling to Hundreds of Tools]] — conceptual overview
>
> - [[ToolCallingAdvisor]] — the base class and inherited builder options
>
> - [[Tool Call Confirmation#工具搜索工具（Tool Search Tool）|Tool Call Confirmation: Tool Search Tool]] — pausing on disclosed tools that need a person’s confirmation
>
> - [Smart Tool Selection: 34–64% Token Savings](https://spring.io/blog/2025/12/11/spring-ai-tool-search-tools-tzolov) (Dec 2025) — benchmarks and methodology
>
> - [[Guide： Dynamic Tool Discovery|Dynamic Tool Discovery guide]] — worked example

**来源**：[Tool Search Tool](https://docs.spring.io/spring-ai/reference/tools/tool-search.html) · Spring AI 2.1.1 · 译于 2026-12-20
