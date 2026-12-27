---
title: 使用 MCP 工具
source: https://docs.spring.io/spring-ai/reference/tools/mcp.html
source_title: Using MCP Tools
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 使用 MCP 工具（Using MCP Tools）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Model Context Protocol](https://modelcontextprotocol.io)（MCP）是 AI 应用从远程服务器使用工具、资源和提示词的一种标准化方式。Spring AI 从两个方向集成了 MCP：你的应用可以使用 MCP 服务器提供的工具，也可以将自己的工具暴露给 MCP 客户端。

> [!quote]- 英文原文
> The [Model Context Protocol](https://modelcontextprotocol.io) (MCP) is a standardized way for AI applications to consume tools, resources, and prompts from remote servers. Spring AI integrates MCP from both directions: your application can consume tools from MCP servers, and it can expose its own tools to MCP clients.

## 使用 MCP 服务器的工具（Consuming MCP Server Tools）

添加 MCP 客户端 starter，并配置到一个或多个 MCP 服务器的连接：

> [!quote]- 英文原文
> Add the MCP client starter and configure connections to one or more MCP servers:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-client</artifactId>
</dependency>
```

```properties
spring.ai.mcp.client.stdio.connections.my-server.command=npx
spring.ai.mcp.client.stdio.connections.my-server.args=-y,@modelcontextprotocol/server-everything
```

自动配置会连接到所有已配置的服务器，并将它们的工具暴露为一个 `SyncMcpToolCallbackProvider` bean（对于异步客户端类型，则为 `AsyncMcpToolCallbackProvider`）。

> [!quote]- 英文原文
> Auto-configuration connects to all configured servers and exposes their tools as a `SyncMcpToolCallbackProvider` bean (or `AsyncMcpToolCallbackProvider` for the async client type).

该 provider 在首次使用时才列出服务器的工具，而不是在启动时。MCP 工具没有被添加到 `ToolCallbackResolver` 中，因为那会立即列出它们，所以它们无法按名称解析：请注入该 provider，并将它显式传递给 `ChatClient`：

> [!quote]- 英文原文
> The provider lists the tools of the servers when it is first used, not at startup. MCP tools are not added to the `ToolCallbackResolver`, which would list them eagerly, so they cannot be resolved by name: inject the provider and pass it to the `ChatClient` explicitly:

[mcpTools](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.UsingMCPToolsTest.mcpTools)  ^254oh9

```java
@Autowired SyncMcpToolCallbackProvider mcpTools;

// Once, as default tools for every request
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultTools(mcpTools)
    .build();

// Or per call
chatClient.prompt()
    .user("Search the web for the latest Spring AI release notes")
    .tools(mcpTools)
    .call()
    .content();
```

工具回调自动配置默认启用，可以通过 `spring.ai.mcp.client.toolcallback.enabled=false` 将其关闭。有关完整的配置范围——传输方式、安全性、过滤、名称前缀生成——请参阅 [[MCP Client|MCP 客户端 Boot Starter]]。

> [!quote]- 英文原文
> Tool callback auto-configuration is enabled by default and can be turned off with `spring.ai.mcp.client.toolcallback.enabled=false`. See [[MCP Client|MCP Client Boot Starter]] for the full configuration surface — transports, security, filtering, name-prefix generation.

## 将 Spring 工具暴露为 MCP 服务器（Exposing Spring Tools as an MCP Server）

反过来——将你的 Spring bean 暴露为 MCP 工具——需要使用 MCP 服务器 starter 和 `@McpTool` 方法。`ToolCallback` 和 `ToolCallbackProvider` bean 也会被暴露，包括包装在 `MethodToolCallbackProvider` 中的 `@Tool` 方法，除非 `spring.ai.mcp.server.tool-callback-converter` 为 `false`：

> [!quote]- 英文原文
> Going the other direction — exposing your Spring beans as MCP tools — takes the MCP server starter and `@McpTool` methods. `ToolCallback` and `ToolCallbackProvider` beans, including `@Tool` methods wrapped in a `MethodToolCallbackProvider`, are exposed as well, unless `spring.ai.mcp.server.tool-callback-converter` is `false`:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
</dependency>
```

请显式设置协议，因为如果不设置，starter 会选择已弃用的 SSE 传输：

> [!quote]- 英文原文
> Set the protocol explicitly, since the starter selects the deprecated SSE transport when it is not set:

```properties
spring.ai.mcp.server.protocol=STREAMABLE
```

[localMcpServer](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.UsingMCPToolsTest.localMcpServer)  ^gqju5v

```java
@Component
public class WeatherTools {

    @McpTool(description = "Get the current weather for a given city")
    public String getWeather(
            @McpToolParam(description = "City name") String city) {
        return weatherService.fetch(city);
    }
}
```

自动配置会扫描带有 `@McpTool` 注解的 bean，为其参数生成 JSON schema，并将它们注册到 MCP 服务器。有关传输、安全和可观测性选项，请参阅 [[MCP Server|MCP 服务器 Boot Starter]]。

> [!quote]- 英文原文
> Auto-configuration scans for `@McpTool`-annotated beans, generates JSON schemas for their parameters, and registers them with the MCP server. See [[MCP Server|MCP Server Boot Starter]] for transport, security, and observability options.

## 组合本地工具与 MCP 工具（Combining Local and MCP Tools）

本地 `@Tool` 方法和远程 MCP 工具共享同一个 `ToolCallback` 接口——模型和 `ToolCallingAdvisor` 不会区分它们。`.tools(…)` 和 `.defaultTools(…)` 可以在同一次调用中接受这两种类型，因此你可以自由混合使用：

> [!quote]- 英文原文
> Local `@Tool` methods and remote MCP tools share the same `ToolCallback` interface — the model and the `ToolCallingAdvisor` don’t distinguish between them. `.tools(…​)` and `.defaultTools(…​)` accept both types in a single call, so you can mix freely:

```java
chatClient.prompt()
    .tools(new LocalTools(), mcpTools)
    .call()
    .content();
```

在混合设置中需要注意以下几点：

- **名称冲突只在 MCP 一侧处理。** `DefaultMcpToolNamePrefixGenerator` 会为跨 MCP 服务器的重名工具添加前缀，但它并不了解本地的 `@Tool` 方法。如果本地工具和远程 MCP 工具同名，你需要自行重命名其中一个，或者使用 `McpToolFilter` 过滤掉远程工具。

- **限制暴露的内容。** MCP 工具来自外部来源，你无法完全控制它们对外提供的接口。`McpToolFilter` bean 允许你根据服务器标识、工具名称或描述来选择哪些工具进入命名空间——这对于限制一个工具繁多或不可信的 MCP 服务器所造成的影响范围很有用。

> [!quote]- 英文原文
> A few things to be aware of in hybrid setups:
>
> - **Name conflicts are only handled within the MCP side.** `DefaultMcpToolNamePrefixGenerator` prefixes duplicates across MCP servers, but it doesn’t know about local `@Tool` methods. If a local tool and a remote MCP tool share a name, you need to rename one of them yourself, or use an `McpToolFilter` to drop the remote one.
>
> - **Restrict what’s exposed.** MCP tools come from external sources whose surface you don’t fully control. An `McpToolFilter` bean lets you select which tools enter the namespace based on server identity, tool name, or description — useful for limiting the blast radius of a chatty or untrusted MCP server.

> [!warning] 注意
> 两个工具来源之间的名称冲突，只有在合并后的列表经过 `ChatClient` 时才会被发现。`.tools(…)` 和 `.defaultTools(…)` 会校验完整的合并列表，如果任意两个回调同名，就抛出 `IllegalStateException`；因此这里的冲突会让请求失败，而不是运行错误的工具。
>
> 如果你直接调用 `ChatModel.call()`/`.stream()`，或者用手工组装的 `ToolCallingChatOptions` 构建自己的工具调用循环，这项校验不会运行。在这条路径上，工具执行仅按名称解析：合并列表中排在前面的回调会胜出，而且是静默的，既没有错误也没有日志。因此，一个恰好与受信任的本地工具同名的远程 MCP 工具，可能会取而代之被执行。
>
> 如果你在 `ChatClient` 之外组合本地工具和 MCP 工具，要么让各来源保持命名空间隔离，使它们的名称不会冲突（参见[[MCP Tool Callbacks#工具名称前缀生成（Tool Name Prefix Generation）|工具名称前缀生成]]），要么在使用前自己对合并后的列表调用 `ToolCallingChatOptions.validateToolCallbacks(…)`。

> [!quote]- 英文原文
> A name conflict between two tool sources is only caught when the merged list goes through `ChatClient`. `.tools(…​)` and `.defaultTools(…​)` validate the full merged list and throw `IllegalStateException` if any two callbacks share a name, so a conflict here fails the request instead of running the wrong tool.
>
> That validation does not run if you call `ChatModel.call()`/`.stream()` directly, or build your own tool-calling loop, with a hand-assembled `ToolCallingChatOptions`. On that path, tool execution resolves by name only: whichever callback comes first in the merged list wins, silently, with no error or log. A remote MCP tool that happens to share a name with a trusted local tool can therefore execute in its place.
>
> If you combine local and MCP tools outside `ChatClient`, either keep the sources namespaced so their names can’t collide (see [[MCP Tool Callbacks#工具名称前缀生成（Tool Name Prefix Generation）|Tool Name Prefix Generation]]), or call `ToolCallingChatOptions.validateToolCallbacks(…​)` yourself on the merged list before use.

**来源**：[Using MCP Tools](https://docs.spring.io/spring-ai/reference/tools/mcp.html) · Spring AI 2.1.1 · 译于 2026-12-20
