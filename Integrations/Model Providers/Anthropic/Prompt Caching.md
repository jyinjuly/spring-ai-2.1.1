---
title: Anthropic 提示词缓存
source: https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/prompt-caching.html
source_title: Anthropic Prompt Caching
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Anthropic 提示词缓存（Anthropic Prompt Caching）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Anthropic 的[提示词缓存](https://docs.anthropic.com/en/docs/build-with-claude/prompt-caching)通过缓存跨 API 调用重复出现的上下文来降低成本和延迟。Anthropic SDK 模块支持提示词缓存，并可配置策略、TTL 以及按消息类型划分的设置。

> [!quote]- 英文原文
> Anthropic’s [Prompt Caching](https://docs.anthropic.com/en/docs/build-with-claude/prompt-caching) reduces costs and latency by caching repeated context across API calls. The Anthropic SDK module supports prompt caching with configurable strategies, TTL, and per-message-type settings.

## 缓存策略（Caching Strategies）

通过 `AnthropicCacheStrategy` 可使用五种缓存策略：

| 策略 | 描述 |
| --- | --- |
| `NONE` | 不缓存（默认）。不添加任何缓存控制请求头。 |
| `SYSTEM_ONLY` | 缓存系统消息内容和引用文档。最多使用 2 个缓存断点。 |
| `TOOLS_ONLY` | 仅缓存工具定义。使用 1 个缓存断点。 |
| `SYSTEM_AND_TOOLS` | 缓存系统消息、工具定义和引用文档。最多使用 3 个缓存断点。 |
| `CONVERSATION_HISTORY` | 缓存系统消息、工具定义、引用文档和对话消息。最多使用 4 个缓存断点。 |

> [!quote]- 英文原文
> Five caching strategies are available via `AnthropicCacheStrategy`:
>
> | Strategy | Description |
> | --- | --- |
> | `NONE` | No caching (default). No cache control headers are added. |
> | `SYSTEM_ONLY` | Cache system message content and citation documents. Uses up to 2 cache breakpoints. |
> | `TOOLS_ONLY` | Cache tool definitions only. Uses 1 cache breakpoint. |
> | `SYSTEM_AND_TOOLS` | Cache system messages, tool definitions, and citation documents. Uses up to 3 cache breakpoints. |
> | `CONVERSATION_HISTORY` | Cache system messages, tool definitions, citation documents, and conversation messages. Uses up to 4 cache breakpoints. |

> [!note] 说明
> Anthropic 每次请求最多允许 4 个缓存断点。该实现会跟踪断点用量，达到上限后便不再添加缓存控制。

> [!quote]- 英文原文
> Anthropic allows a maximum of 4 cache breakpoints per request. The implementation tracks breakpoint usage and stops adding cache control once the limit is reached.

## 基本用法（Basic Usage）

```java
var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .maxTokens(1024)
    .cacheOptions(AnthropicCacheOptions.builder()
        .strategy(AnthropicCacheStrategy.SYSTEM_ONLY)
        .build())
    .build();

ChatResponse response = chatModel.call(
    new Prompt(List.of(
        new SystemMessage("You are an expert assistant with deep domain knowledge..."),
        new UserMessage("What is the capital of France?")),
        options));
```

## 缓存配置选项（Cache Configuration Options）

`AnthropicCacheOptions` 提供对缓存行为的细粒度控制：

> [!quote]- 英文原文
> `AnthropicCacheOptions` provides fine-grained control over caching behavior:

```java
var cacheOptions = AnthropicCacheOptions.builder()
    .strategy(AnthropicCacheStrategy.SYSTEM_AND_TOOLS)
    .messageTypeTtl(MessageType.SYSTEM, AnthropicCacheTtl.ONE_HOUR)     // 1 hour TTL
    .messageTypeMinContentLength(MessageType.SYSTEM, 100)                   // Min 100 chars
    .multiBlockSystemCaching(true)                                          // Per-block caching
    .build();
```

| 选项 | 描述 | 默认值 |
| --- | --- | --- |
| `strategy` | 要使用的缓存策略。 | `NONE` |
| `messageTypeTtl` | 每种消息类型的 TTL。可选值：`FIVE_MINUTES`、`ONE_HOUR`。 | 所有类型均为 `FIVE_MINUTES` |
| `messageTypeMinContentLength` | 缓存某种消息类型前所需的最小内容长度。 | `1` |
| `contentLengthFunction` | 用于计算内容长度的自定义函数（例如令牌计数）。 | `String::length` |
| `multiBlockSystemCaching` | 当为 `true` 时，每条系统消息都会成为单独的可缓存块；缓存控制应用于倒数第二个块（静态前缀模式）。当为 `false` 时，所有系统消息会合并为一个块。 | `false` |
| `cacheToolResults` | 当为 `true` 时，会在请求的最后一条工具结果消息上放置一个缓存断点，从而在工具调用轮次之间缓存工具输出。需配合 `CONVERSATION_HISTORY` 使用。 | `false` |

> [!quote]- 英文原文
> | Option | Description | Default |
> | --- | --- | --- |
> | `strategy` | The caching strategy to use. | `NONE` |
> | `messageTypeTtl` | TTL per message type. Available values: `FIVE_MINUTES`, `ONE_HOUR`. | `FIVE_MINUTES` for all types |
> | `messageTypeMinContentLength` | Minimum content length required before caching a message type. | `1` |
> | `contentLengthFunction` | Custom function to compute content length (e.g., token counting). | `String::length` |
> | `multiBlockSystemCaching` | When `true`, each system message becomes a separate cacheable block; cache control is applied to the second-to-last block (static prefix pattern). When `false`, all system messages are joined into one block. | `false` |
> | `cacheToolResults` | When `true`, a cache breakpoint is placed on the last tool result message of a request so tool outputs are cached across tool-calling rounds. Takes effect with `CONVERSATION_HISTORY`. | `false` |

## 缓存工具结果（Caching Tool Results）

当一轮次触发工具调用时，每一轮都会追加一条助手 `tool_use` 消息和一条用户 `tool_result` 消息，而且每一轮都会把不断增长的历史记录发回 Anthropic。默认情况下，`CONVERSATION_HISTORY` 的断点落在最后一条用户消息上，因此在它之后追加的工具结果不在任何断点的覆盖范围内，每一轮都会按未缓存输入计费。当工具输出很大时，这种做法会造成浪费。

> [!quote]- 英文原文
> When a turn triggers tool calls, each round appends an assistant `tool_use` message and a user `tool_result` message, and the growing history is sent back to Anthropic on every round. By default the `CONVERSATION_HISTORY` breakpoint lands on the last user message, so tool results — which are appended after it — fall outside every breakpoint and are billed as uncached input on each round. This is wasteful when tool outputs are large.

启用 `cacheToolResults` 可在请求的最后一个工具结果块上放置断点。在下一轮中，Anthropic 会从缓存读取上一轮的工具结果，而不是重新处理它们：

> [!quote]- 英文原文
> Enable `cacheToolResults` to place a breakpoint on the last tool result block of the request. On the next round Anthropic reads the previous round’s tool results from cache instead of reprocessing them:

```java
var cacheOptions = AnthropicCacheOptions.builder()
    .strategy(AnthropicCacheStrategy.CONVERSATION_HISTORY)
    .cacheToolResults(true)
    .build();
```

每轮中，断点都会移到最新的工具结果上，因此之前轮次的工具输出会从缓存读取，而最新的工具输出则被写入缓存。这会额外消耗一个缓存断点（Anthropic 每次请求最多允许四个），在 `CONVERSATION_HISTORY` 下仍为工具、系统和最后一条用户消息的断点留出空间。如果还存在引用文档，五个断点就要争夺四个位置，此时工具定义断点会被舍弃。这不会影响缓存，因为请求中工具定义位于系统提示词之前，已由系统断点覆盖。TTL 和最小内容长度可通过 `messageTypeTtl(MessageType.TOOL, …​)` 和 `messageTypeMinContentLength(MessageType.TOOL, …​)` 配置。

> [!quote]- 英文原文
> The breakpoint moves to the latest tool result on each round, so the previous rounds' tool outputs are read from cache while the newest is written. This consumes one additional cache breakpoint (Anthropic allows up to four per request), leaving room for the tool, system, and last-user breakpoints under `CONVERSATION_HISTORY`. If citation documents are also present, five breakpoints compete for four slots and the tool definition breakpoint is dropped. This does not affect caching, since tool definitions precede the system prompt in the request and are covered by the system breakpoint. The TTL and minimum content length are configurable via `messageTypeTtl(MessageType.TOOL, …​)` and `messageTypeMinContentLength(MessageType.TOOL, …​)`.

## 多块系统缓存（Multi-Block System Caching）

当你同时拥有静态系统提示词和动态指令时，可使用多块系统缓存，只缓存静态部分：

> [!quote]- 英文原文
> When you have both a static system prompt and dynamic instructions, use multi-block system caching to cache only the static portion:

```java
var cacheOptions = AnthropicCacheOptions.builder()
    .strategy(AnthropicCacheStrategy.SYSTEM_ONLY)
    .multiBlockSystemCaching(true)
    .build();

ChatResponse response = chatModel.call(
    new Prompt(List.of(
        new SystemMessage("You are an expert knowledge base assistant..."),  // Static (cached)
        new SystemMessage("Today's date is 2025-02-23. User timezone: PST"), // Dynamic
        new UserMessage("What are the latest updates?")),
        AnthropicChatOptions.builder()
            .model("claude-sonnet-4-6")
            .cacheOptions(cacheOptions)
            .build()));
```

## Spring Boot 配置（Spring Boot Configuration）

通过 `application.properties` 或 `application.yml` 配置提示词缓存：

> [!quote]- 英文原文
> Configure prompt caching via `application.properties` or `application.yml`:

```properties
spring.ai.anthropic.chat.cache-options.strategy=SYSTEM_AND_TOOLS
spring.ai.anthropic.chat.cache-options.multi-block-system-caching=true
```

## 访问缓存令牌用量（Accessing Cache Token Usage）

可通过原生 SDK 的 `Usage` 对象获取缓存令牌指标：

> [!quote]- 英文原文
> Cache token metrics are available through the native SDK `Usage` object:

```java
ChatResponse response = chatModel.call(prompt);

com.anthropic.models.messages.Usage sdkUsage =
    (com.anthropic.models.messages.Usage) response.getMetadata().getUsage().getNativeUsage();
long cacheCreation = sdkUsage.cacheCreationInputTokens().orElse(0L);
long cacheRead = sdkUsage.cacheReadInputTokens().orElse(0L);

System.out.println("Cache creation tokens: " + cacheCreation);
System.out.println("Cache read tokens: " + cacheRead);
```

首次请求时，`cacheCreationInputTokens` 将非零（写入缓存的令牌）。随后使用相同缓存前缀的请求中，`cacheReadInputTokens` 将非零（以更低成本从缓存读取的令牌）。

> [!quote]- 英文原文
> On the first request, `cacheCreationInputTokens` will be non-zero (tokens written to cache). On subsequent requests with the same cached prefix, `cacheReadInputTokens` will be non-zero (tokens read from cache at reduced cost).

## 对话历史缓存（Conversation History Caching）

`CONVERSATION_HISTORY` 策略会缓存整个对话上下文，包括系统消息、工具定义和最后一条用户消息。对于多轮对话，这很有用，否则不断增长的上下文会在每次请求时被重新处理：

> [!quote]- 英文原文
> The `CONVERSATION_HISTORY` strategy caches the entire conversation context, including system messages, tool definitions, and the last user message. This is useful for multi-turn conversations where the growing context would otherwise be re-processed on every request:

```java
var cacheOptions = AnthropicCacheOptions.builder()
    .strategy(AnthropicCacheStrategy.CONVERSATION_HISTORY)
    .build();

var options = AnthropicChatOptions.builder()
    .model("claude-sonnet-4-6")
    .cacheOptions(cacheOptions)
    .build();

// First turn
ChatResponse response1 = chatModel.call(
    new Prompt(List.of(
        new SystemMessage("You are a helpful assistant."),
        new UserMessage("What is machine learning?")),
        options));

// Second turn - previous context is cached
ChatResponse response2 = chatModel.call(
    new Prompt(List.of(
        new SystemMessage("You are a helpful assistant."),
        new UserMessage("What is machine learning?"),
        new AssistantMessage(response1.getResult().getOutput().getText()),
        new UserMessage("Can you give me an example?")),
        options));
```

**来源**：[Anthropic Prompt Caching](https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/prompt-caching.html) · Spring AI 2.1.1 · 译于 2026-12-20
