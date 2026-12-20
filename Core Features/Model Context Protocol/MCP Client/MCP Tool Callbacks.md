---
title: MCP 工具回调
source: https://docs.spring.io/spring-ai/reference/mcp/client/tools.html
source_title: MCP Tool Callbacks
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 工具回调（MCP Tool Callbacks）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

MCP 客户端会把每个已连接服务器的工具转换为 Spring AI 的 `ToolCallback` 实例。本页介绍如何选择要公开哪些工具、工具如何命名，以及每次调用时服务器会收到什么。要将这些工具传给 `ChatClient`，请参阅[[Using MCP Tools|使用 MCP 工具]]。

> [!quote]- 英文原文
> The MCP client turns the tools of every connected server into Spring AI `ToolCallback` instances.
> This page describes how to choose which tools are exposed, how they are named, and what the server receives with each call.
> To pass the tools to a `ChatClient`, see [[Using MCP Tools]].

## 工具过滤（Tool Filtering）

MCP Client Boot Starter 支持通过 `McpToolFilter` 接口过滤已发现的工具。这样，你就可以根据自定义条件（例如 MCP 连接信息或工具属性）有选择地包含或排除工具。

> [!quote]- 英文原文
> The MCP Client Boot Starter supports filtering of discovered tools through the `McpToolFilter` interface.
> This allows you to selectively include or exclude tools based on custom criteria such as the MCP connection information or tool properties.

要实现工具过滤，请创建一个实现 `McpToolFilter` 接口的 bean：

> [!quote]- 英文原文
> To implement tool filtering, create a bean that implements the `McpToolFilter` interface:

```java
@Component
public class CustomMcpToolFilter implements McpToolFilter {

    @Override
    public boolean test(McpConnectionInfo connectionInfo, McpSchema.Tool tool) {
        // Filter logic based on connection information and tool properties
        // Return true to include the tool, false to exclude it

        // Example: Exclude tools from a specific client
        if (connectionInfo.clientInfo().name().equals("restricted-client")) {
            return false;
        }

        // Example: Only include tools with specific names
        if (tool.name().startsWith("allowed_")) {
            return true;
        }

        // Example: Filter based on tool description or other properties
        if (tool.description() != null &&
            tool.description().contains("experimental")) {
            return false;
        }

        return true; // Include all other tools by default
    }
}
```

`McpConnectionInfo` record 提供对以下内容的访问：

- `clientCapabilities` —— MCP 客户端的能力

- `clientInfo` —— 关于 MCP 客户端的信息（名称和版本）

- `initializeResult` —— MCP 服务器返回的初始化结果

> [!quote]- 英文原文
> The `McpConnectionInfo` record provides access to:
>
> - `clientCapabilities` - The capabilities of the MCP client
>
> - `clientInfo` - Information about the MCP client (name and version)
>
> - `initializeResult` - The initialization result from the MCP server

该过滤器会被自动检测，并应用于同步和异步的 MCP 工具回调提供者。如果未提供自定义过滤器，则默认包含所有已发现的工具。

> [!quote]- 英文原文
> The filter is automatically detected and applied to both synchronous and asynchronous MCP tool callback providers.
> If no custom filter is provided, all discovered tools are included by default.

注意：应用上下文中只应定义一个 `McpToolFilter` bean。如果需要多个过滤器，请将它们合并为单个组合过滤器实现。

> [!quote]- 英文原文
> Note: Only one `McpToolFilter` bean should be defined in the application context.
> If multiple filters are needed, combine them into a single composite filter implementation.

## 工具名称前缀生成（Tool Name Prefix Generation）

MCP Client Boot Starter 通过 `McpToolNamePrefixGenerator` 接口支持可自定义的工具名称前缀生成。该特性有助于在为多个 MCP 服务器集成工具时，通过为工具名称添加唯一的前缀来避免命名冲突。

> [!quote]- 英文原文
> The MCP Client Boot Starter supports customizable tool name prefix generation through the `McpToolNamePrefixGenerator` interface.
> This feature helps avoid naming conflicts when integrating tools from multiple MCP servers by adding unique prefixes to tool names.

默认情况下，如果未提供自定义的 `McpToolNamePrefixGenerator` bean，starter 会使用 `DefaultMcpToolNamePrefixGenerator`，它可确保所有 MCP 客户端连接中的工具名称唯一。默认生成器会：

- 跟踪所有现有连接和工具名称，以确保唯一性

- 格式化工具名称：将连字符替换为下划线，并移除除 ASCII 字母、数字、下划线或 CJK 字符之外的所有其他字符（例如，`my-tool` 变为 `my_tool`）

- 当在不同连接之间检测到重复的工具名称时，添加计数前缀（例如，`alt_1_toolName`、`alt_2_toolName`）

- 线程安全且保持幂等性——相同的（客户端、服务器、工具）组合始终获得相同的唯一名称

> [!quote]- 英文原文
> By default, if no custom `McpToolNamePrefixGenerator` bean is provided, the starter uses `DefaultMcpToolNamePrefixGenerator` which ensures unique tool names across all MCP client connections.
> The default generator:
>
> - Tracks all existing connections and tool names to ensure uniqueness
>
> - Formats tool names by replacing hyphens with underscores and removing every other character that is not an ASCII letter, a digit, an underscore or a CJK character (e.g., `my-tool` becomes `my_tool`)
>
> - When duplicate tool names are detected across different connections, adds a counter prefix (e.g., `alt_1_toolName`, `alt_2_toolName`)
>
> - Is thread-safe and maintains idempotency - the same combination of (client, server, tool) always gets the same unique name

例如：

- 工具 `search` 首次出现 → `search`

- 来自不同连接的 `search` 工具第二次出现 → `alt_1_search`

- 带有特殊字符的工具 `my-special-tool` → `my_special_tool`

> [!quote]- 英文原文
> For example:
>
> * First occurrence of tool `search` → `search`
>
> * Second occurrence of tool `search` from a different connection → `alt_1_search`
>
> * Tool with special characters `my-special-tool` → `my_special_tool`

你可以通过提供自己的实现来自定义此行为：

> [!quote]- 英文原文
> You can customize this behavior by providing your own implementation:

```java
@Component
public class CustomToolNamePrefixGenerator implements McpToolNamePrefixGenerator {

    @Override
    public String prefixedToolName(McpConnectionInfo connectionInfo, Tool tool) {
        // Custom logic to generate prefixed tool names

        // Example: Use server name and version as prefix
        String serverName = connectionInfo.initializeResult().serverInfo().name();
        String serverVersion = connectionInfo.initializeResult().serverInfo().version();
        return serverName + "_v" + serverVersion.replace(".", "_") + "_" + tool.name();
    }
}
```

`McpConnectionInfo` record 提供关于 MCP 连接的全面信息：

- `clientCapabilities` —— MCP 客户端的能力

- `clientInfo` —— 关于 MCP 客户端的信息（名称、标题和版本）

- `initializeResult` —— MCP 服务器返回的初始化结果，包括服务器信息

> [!quote]- 英文原文
> The `McpConnectionInfo` record provides comprehensive information about the MCP connection:
>
> - `clientCapabilities` - The capabilities of the MCP client
>
> - `clientInfo` - Information about the MCP client (name, title, and version)
>
> - `initializeResult` - The initialization result from the MCP server, including server information

### 内置前缀生成器（Built-in Prefix Generators）

框架提供了几种内置的前缀生成器：

- `DefaultMcpToolNamePrefixGenerator` —— 通过跟踪重复项并在需要时添加计数前缀来确保工具名称唯一（如果未提供自定义 bean，则默认使用）

- `McpToolNamePrefixGenerator.noPrefix()` —— 返回不带任何前缀的工具名称（如果多个服务器提供同名工具，可能会导致冲突）

> [!quote]- 英文原文
> The framework provides several built-in prefix generators:
>
> - `DefaultMcpToolNamePrefixGenerator` - Ensures unique tool names by tracking duplicates and adding counter prefixes when needed (used by default if no custom bean is provided)
>
> - `McpToolNamePrefixGenerator.noPrefix()` - Returns tool names without any prefix (may cause conflicts if multiple servers provide tools with the same name)

要完全禁用前缀并直接使用原始工具名称（在使用多个 MCP 服务器时不推荐），请将无前缀生成器注册为 bean：

> [!quote]- 英文原文
> To disable prefixing entirely and use raw tool names (not recommended if using multiple MCP servers), register the no-prefix generator as a bean:

```java
@Configuration
public class McpConfiguration {

    @Bean
    public McpToolNamePrefixGenerator mcpToolNamePrefixGenerator() {
        return McpToolNamePrefixGenerator.noPrefix();
    }
}
```

前缀生成器会被自动检测，并通过 Spring 的 `ObjectProvider` 机制应用于同步和异步的 MCP 工具回调提供者。如果未提供自定义生成器 bean，则会自动使用 `DefaultMcpToolNamePrefixGenerator`。

> [!quote]- 英文原文
> The prefix generator is automatically detected and applied to both synchronous and asynchronous MCP tool callback providers through Spring’s `ObjectProvider` mechanism.
> If no custom generator bean is provided, the `DefaultMcpToolNamePrefixGenerator` is used automatically.

> [!warning] 注意
> 在将 `McpToolNamePrefixGenerator.noPrefix()` 与多个 MCP 服务器一起使用时，重复的工具名称会导致 `IllegalStateException`。默认的 `DefaultMcpToolNamePrefixGenerator` 通过自动为重复的工具名称添加唯一前缀来防止这种情况。

> [!quote]- 英文原文
> When using `McpToolNamePrefixGenerator.noPrefix()` with multiple MCP servers, duplicate tool names will cause an `IllegalStateException`.
> The default `DefaultMcpToolNamePrefixGenerator` prevents this by automatically adding unique prefixes to duplicate tool names.

> [!note] 说明
> 该生成器只会对 MCP 连接之间的名称去重；它无法感知本地的 `@Tool` 方法。关于本地/远程名称冲突的情况以及哪些调用路径实际会对此进行防护，请参阅[[Using MCP Tools#组合本地工具与 MCP 工具（Combining Local and MCP Tools）|组合本地与 MCP 工具]]。

> [!quote]- 英文原文
> This generator only de-duplicates names across MCP connections; it has no visibility into local `@Tool` methods.
> See [[Using MCP Tools#组合本地工具与 MCP 工具（Combining Local and MCP Tools）|Combining Local and MCP Tools]] for the local/remote collision case and which call paths actually guard against it.

## 工具上下文到 MCP 元数据转换器（Tool Context to MCP Meta Converter）

MCP Client Boot Starter 支持通过 `ToolContextToMcpMetaConverter` 接口，将 Spring AI 的 [[Tool Specification Reference#工具上下文（Tool Context）|ToolContext]] 自定义转换为 MCP 工具调用元数据。该特性允许你将额外的上下文信息（例如用户 ID、密钥令牌）作为元数据，与 LLM 生成的调用参数一并传递。

> [!quote]- 英文原文
> The MCP Client Boot Starter supports customizable conversion of Spring AI’s [[Tool Specification Reference#工具上下文（Tool Context）|ToolContext]] to MCP tool-call metadata through the `ToolContextToMcpMetaConverter` interface.
> This feature allows you to pass additional contextual information (e.g. user id, secrets token) as metadata along with the LLM’s generated call arguments.

例如，你可以在工具上下文中将 MCP `progressToken` 传给 [MCP 进度流](https://modelcontextprotocol.io/specification/2025-06-18/basic/utilities/progress#progress-flow)，以跟踪长时间运行操作的进度：

> [!quote]- 英文原文
> For example you can pass the MCP `progressToken` to your [MCP Progress Flow](https://modelcontextprotocol.io/specification/2025-06-18/basic/utilities/progress#progress-flow) in the tool context to track the progress of long-running operations:

```java
ChatModel chatModel = ...

String response = ChatClient.create(chatModel)
        .prompt("Tell me more about the customer with ID 42")
        .toolContext(Map.of("progressToken", "my-progress-token"))
        .call()
        .content();
```

默认情况下，如果未提供自定义转换器 bean，starter 会使用 `ToolContextToMcpMetaConverter.defaultConverter()`，它会：

- 过滤掉 MCP exchange 键（`McpToolUtils.TOOL_CONTEXT_MCP_EXCHANGE_KEY`）

- 过滤掉值为 null 的条目

- 将所有其他上下文条目作为元数据原样传递

> [!quote]- 英文原文
> By default, if no custom converter bean is provided, the starter uses `ToolContextToMcpMetaConverter.defaultConverter()` which:
>
> - Filters out the MCP exchange key (`McpToolUtils.TOOL_CONTEXT_MCP_EXCHANGE_KEY`)
>
> - Filters out entries with null values
>
> - Passes through all other context entries as metadata

你可以通过提供自己的实现来自定义此行为：

> [!quote]- 英文原文
> You can customize this behavior by providing your own implementation:

```java
@Component
public class CustomToolContextToMcpMetaConverter implements ToolContextToMcpMetaConverter {

    @Override
    public Map<String, Object> convert(ToolContext toolContext) {
        if (toolContext == null || toolContext.getContext() == null) {
            return Map.of();
        }

        // Custom logic to convert tool context to MCP metadata
        Map<String, Object> metadata = new HashMap<>();

        // Example: Add custom prefix to all keys
        for (Map.Entry<String, Object> entry : toolContext.getContext().entrySet()) {
            if (entry.getValue() != null) {
                metadata.put("app_" + entry.getKey(), entry.getValue());
            }
        }

        // Example: Add additional metadata
        metadata.put("timestamp", System.currentTimeMillis());
        metadata.put("source", "spring-ai");

        return metadata;
    }
}
```

### 内置转换器（Built-in Converters）

框架提供了内置的转换器：

- `ToolContextToMcpMetaConverter.defaultConverter()` —— 过滤掉 MCP exchange 键和 null 值（如果未提供自定义 bean，则默认使用）

- `ToolContextToMcpMetaConverter.noOp()` —— 返回空映射，从而有效禁用从上下文到元数据的转换

> [!quote]- 英文原文
> The framework provides built-in converters:
>
> - `ToolContextToMcpMetaConverter.defaultConverter()` - Filters out MCP exchange key and null values (used by default if no custom bean is provided)
>
> - `ToolContextToMcpMetaConverter.noOp()` - Returns an empty map, effectively disabling context-to-metadata conversion

要完全禁用从上下文到元数据的转换：

> [!quote]- 英文原文
> To disable context-to-metadata conversion entirely:

```java
@Configuration
public class McpConfiguration {

    @Bean
    public ToolContextToMcpMetaConverter toolContextToMcpMetaConverter() {
        return ToolContextToMcpMetaConverter.noOp();
    }
}
```

该转换器会被自动检测，并通过 Spring 的 `ObjectProvider` 机制应用于同步和异步的 MCP 工具回调。如果未提供自定义转换器 bean，则会自动使用默认转换器。

> [!quote]- 英文原文
> The converter is automatically detected and applied to both synchronous and asynchronous MCP tool callbacks through Spring’s `ObjectProvider` mechanism.
> If no custom converter bean is provided, the default converter is used automatically.

## 禁用 MCP ToolCallback 自动配置（Disable the MCP ToolCallback Auto-Configuration）

MCP ToolCallback 自动配置默认启用，但可以通过 `spring.ai.mcp.client.toolcallback.enabled=false` 属性禁用它。

> [!quote]- 英文原文
> The MCP ToolCallback auto-configuration is enabled by default, but can be disabled with the `spring.ai.mcp.client.toolcallback.enabled=false` property.

禁用后，不会根据可用的 MCP 工具创建 `ToolCallbackProvider` bean。

> [!quote]- 英文原文
> When disabled, no `ToolCallbackProvider` bean is created from the available MCP tools.

**来源**：[MCP Tool Callbacks](https://docs.spring.io/spring-ai/reference/mcp/client/tools.html) · Spring AI 2.1.1 · 译于 2026-12-20
