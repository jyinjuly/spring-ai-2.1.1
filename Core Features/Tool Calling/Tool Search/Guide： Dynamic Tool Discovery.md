---
title: 指南：动态工具发现
source: https://docs.spring.io/spring-ai/reference/tools/tool-search-guide.html
source_title: "Guide: Dynamic Tool Discovery"
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 指南：动态工具发现（Guide: Dynamic Tool Discovery）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

当智能体连接到更多服务（例如 Slack、GitHub、Jira 或多个 MCP 服务器）时，它的工具库会不断增长。每次请求都会把所有工具定义发送给模型，这会消耗 token，而且面对众多相似的工具时，模型选择的可靠性也会下降。

> [!quote]- 英文原文
> As an agent connects to more services, such as Slack, GitHub, Jira or several MCP servers, its tool library grows. Every tool definition is sent to the model with every request, which costs tokens, and models choose less reliably among many similar tools.

Anthropic 所描述的[工具搜索模式](https://www.anthropic.com/engineering/advanced-tool-use)可以解决这个问题：模型最初只收到一个搜索工具，用它搜索自己所需的能力，随后只收到它找到的工具的定义。Spring AI 通过 `ToolSearchToolCallingAdvisor` 实现了这一模式，它适用于所有支持工具调用的聊天模型。

> [!quote]- 英文原文
> The tool search pattern, [described by Anthropic](https://www.anthropic.com/engineering/advanced-tool-use), solves this: the model first receives only a search tool, searches for the capabilities it needs, and then receives only the definitions of the tools it found. Spring AI implements it with the `ToolSearchToolCallingAdvisor`, which works with every chat model that supports tool calling.

本指南将逐步介绍设置过程。[[Tool Search|工具搜索]]是所有选项的参考。

> [!quote]- 英文原文
> This guide shows the setup step by step. [[Tool Search]] is the reference for all options.

## 工作原理（How It Works）

`ToolSearchToolCallingAdvisor` 继承自 [[ToolCallingAdvisor|`ToolCallingAdvisor`]]，因此它也会运行工具调用循环：

> [!quote]- 英文原文
> `ToolSearchToolCallingAdvisor` extends the [[ToolCallingAdvisor|`ToolCallingAdvisor`]], so it runs the tool calling loop too:

![工具搜索流程](<assets/Guide： Dynamic Tool Discovery 01.png>)

*图 1 — 工具搜索流程（Tool search flow）*

1. **索引。** 请求中的工具会被索引到一个 `ToolIndex` 中，每个会话一次。只有当工具集合发生变化时，才会重新建立索引。

2. **首次请求。** 模型只收到搜索工具的定义。

3. **搜索。** 当模型需要某种能力时，它会用一段描述说明自己的需求，并调用搜索工具。

4. **扩展。** `ToolIndex` 返回匹配的工具，然后 advisor 会将它们的定义添加到下一次请求的工具中。

5. **工具调用。** 模型调用它找到的工具，循环继续进行，直到模型给出回答。

> [!quote]- 英文原文
> 1. **Indexing.** The tools of the request are indexed in a `ToolIndex`, once per session. They are indexed again only when the set of tools changes.
>
> 2. **First request.** The model receives only the definition of the search tool.
>
> 3. **Search.** When the model needs a capability, it calls the search tool with a description of what it needs.
>
> 4. **Expansion.** The `ToolIndex` returns the matching tools, and the advisor adds their definitions to the tools of the next request.
>
> 5. **Tool calls.** The model calls the tools it found, and the loop continues until the model answers.

## 使用 Spring Boot 进行设置（Setup with Spring Boot）

添加 starter：

> [!quote]- 英文原文
> Add the starter:

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-starter-tool-search-advisor</artifactId>
</dependency>
```

启用 advisor：

> [!quote]- 英文原文
> Enable the advisor:

```properties
spring.ai.chat.client.tool-search-advisor.enabled=true
```

随后，自动配置的 `ChatClient.Builder` 会使用 `ToolSearchToolCallingAdvisor` 代替默认的工具调用 advisor，并默认采用正则表达式索引。像往常一样注册你的工具：

> [!quote]- 英文原文
> The auto-configured `ChatClient.Builder` then uses `ToolSearchToolCallingAdvisor` in place of the default tool calling advisor, with a regular-expression index by default. Register your tools as usual:

```java
@Bean
ChatClient chatClient(ChatClient.Builder builder) {
	return builder
		.defaultTools(new MyTools()) // indexed, but not sent to the model up front
		.build();
}
```

## 不使用 Spring Boot 进行设置（Setup without Spring Boot）

添加 `spring-ai-tool-search-advisor`，选择一个 `ToolIndex`，然后自行注册 advisor：

> [!quote]- 英文原文
> Add `spring-ai-tool-search-advisor`, choose a `ToolIndex`, and register the advisor yourself:

```java
var advisor = ToolSearchToolCallingAdvisor.builder()
	.toolIndex(new LuceneToolIndex())
	.build();

ChatClient chatClient = ChatClient.builder(chatModel)
	.defaultTools(new MyTools())
	.defaultAdvisors(advisor) // replaces the default ToolCallingAdvisor
	.build();
```

`LuceneToolIndex` 需要在 classpath 上有 `lucene-core`，而 `VectorToolIndex` 需要 `spring-ai-vector-store`：该模块将它们声明为可选依赖。`RegexToolIndex` 不需要其他依赖。

> [!quote]- 英文原文
> `LuceneToolIndex` needs `lucene-core` on the classpath, and `VectorToolIndex` needs `spring-ai-vector-store`: the module declares them as optional dependencies. `RegexToolIndex` needs nothing more.

## 调用模型（Calling the Model）

该 advisor 会为每个会话维护一个索引，因此每次调用都需要提供会话 id。它从与记忆 advisor 相同的参数中读取该 id：

> [!quote]- 英文原文
> The advisor keeps an index for each session, so every call needs a session id. It reads it from the same parameter as the memory advisors:

```java
String answer = chatClient.prompt()
	.user("""
		Help me plan what to wear today in Amsterdam.
		Please suggest clothing shops that are open right now.
		""")
	.advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, "session-42"))
	.call()
	.content();
```

当你使用[[ChatClient Integration|会话记忆]]时，`SessionAdvisors.session(sessionId)` 会设置相同的参数。缺少会话 id 的调用会抛出 `IllegalArgumentException`。

> [!quote]- 英文原文
> When you use [[ChatClient Integration|session memory]], `SessionAdvisors.session(sessionId)` sets the same parameter. A call without a session id fails with an `IllegalArgumentException`.

此示例中的工具：

> [!quote]- 英文原文
> The tools in this example:

```java
class MyTools {

	@Tool(description = "Get the weather for a given location at a given time")
	String weather(String location, @ToolParam(description = "YYYY-MM-DDTHH:mm") String atTime) {
		return weatherService.forecast(location, atTime);
	}

	@Tool(description = "Get the names of clothing shops in a location that are open at a given time")
	List<String> clothingShops(String location, @ToolParam(description = "YYYY-MM-DDTHH:mm") String openAt) {
		return shopDirectory.openShops(location, openAt);
	}

	@Tool(description = "Get the current date and time in a location")
	String currentTime(String location) {
		return clock.now(location);
	}
}
```

## 选择索引（Choosing an Index）

| 索引 | 实现 | 查找工具的依据 |
| --- | --- | --- |
| 正则表达式（starter 的默认值） | `RegexToolIndex` | 搜索查询中的词，在工具名称和描述中进行匹配。无需额外依赖。 |
| 关键词 | `LuceneToolIndex` | 对工具名称和描述进行全文搜索。 |
| 语义 | `VectorToolIndex` | 使用 `VectorStore` 计算查询与工具描述之间的相似度。 |
| 决策 | `DecisionToolIndex` | 一个[[Decision Models]]，用于判断哪些工具适用于该查询。 |

> [!quote]- 英文原文
> | Index | Implementation | Finds tools by |
> | --- | --- | --- |
> | Regular expression (default with the starter) | `RegexToolIndex` | The words of the search query, matched in tool names and descriptions. No extra dependencies. |
> | Keyword | `LuceneToolIndex` | Full-text search over tool names and descriptions. |
> | Semantic | `VectorToolIndex` | Similarity of the query to the tool descriptions, using a `VectorStore`. |
> | Decision | `DecisionToolIndex` | A [[Decision Models]] that judges which tools apply to the query. |

有关每种索引的详细信息，请参阅[[Tool Search|工具搜索]]。

> [!quote]- 英文原文
> See [[Tool Search]] for the details of each index.

## 何时使用工具搜索（When to Use Tool Search）

当工具定义相对于请求的其余部分来说较大时——例如有数十个工具或多个 MCP 服务器——或者当模型在众多相似工具中选错工具时，工具搜索就能带来收益。如果只有少数几个紧凑的工具，而且每个会话都会用到它们，那么额外的一轮搜索所增加的成本就超过了它节省的开销。

> [!quote]- 英文原文
> Tool search pays off when the tool definitions are large compared with the rest of the request, for example with tens of tools or several MCP servers, or when the model picks the wrong tool among many similar ones. With a few compact tools that are used in every session, the extra search round costs more than it saves.

[公告博客文章](https://spring.io/blog/2025/12/11/spring-ai-tool-search-tools-tzolov)报告了使用 28 个工具的基准测试结果：在这项测试中，工具搜索使每次请求的 token 数在 OpenAI 上减少了 34%，在 Gemini 上减少了 60%，在 Anthropic 上减少了 64%。你的结果取决于你使用的工具和模型。

> [!quote]- 英文原文
> The [announcement blog post](https://spring.io/blog/2025/12/11/spring-ai-tool-search-tools-tzolov) reports benchmarks with 28 tools, in which tool search reduced the tokens per request by 34% with OpenAI, 60% with Gemini and 64% with Anthropic. Your results depend on your tools and models.

## 相关文档（Related Documentation）

- [[Tool Search|工具搜索]]

- [[Recursive Advisors|递归 advisor]]

- [Spring AI 递归 advisor](https://spring.io/blog/2025/11/04/spring-ai-recursive-advisors)（博客文章）

> [!quote]- 英文原文
> - [[Tool Search]]
>
> - [[Recursive Advisors]]
>
> - [Spring AI Recursive Advisors](https://spring.io/blog/2025/11/04/spring-ai-recursive-advisors) (blog post)

**来源**：[Guide: Dynamic Tool Discovery](https://docs.spring.io/spring-ai/reference/tools/tool-search-guide.html) · Spring AI 2.1.1 · 译于 2026-12-20
