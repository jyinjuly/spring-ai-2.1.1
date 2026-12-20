---
title: MCP 实用工具
source: https://docs.spring.io/spring-ai/reference/mcp/utilities.html
source_title: MCP Utilities
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 实用工具（MCP Utilities）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

MCP 实用工具为将 Model Context Protocol 集成到 Spring AI 应用提供基础支持。这些工具使 Spring AI 的工具系统与 MCP 服务器之间能够顺畅通信，同时支持同步和异步操作。它们通常用于以编程方式配置 MCP 客户端和服务器，并与之交互。如需更简化的配置方式，可以考虑使用 Boot starter。

> [!quote]- 英文原文
> The MCP utilities provide foundational support for integrating Model Context Protocol with Spring AI applications. These utilities enable seamless communication between Spring AI’s tool system and MCP servers, supporting both synchronous and asynchronous operations. They are typically used for programmatic MCP Client and Server configuration and interaction. For a more streamlined configuration, consider using the boot starters.

## ToolCallback 实用工具（ToolCallback Utility）

### 工具回调适配器（Tool Callback Adapter）

将 MCP 工具适配为 Spring AI 的工具接口，同时支持同步和异步执行。

> [!quote]- 英文原文
> Adapts MCP tools to Spring AI’s tool interface with both synchronous and asynchronous execution support.

**Sync**

```java
McpSyncClient mcpClient = // obtain MCP client
Tool mcpTool = // obtain MCP tool definition
ToolCallback callback = SyncMcpToolCallback.builder()
    .mcpClient(mcpClient)
    .tool(mcpTool)
    .build();

// Use the tool through Spring AI's interfaces
ToolDefinition definition = callback.getToolDefinition();
String result = callback.call("{\"param\": \"value\"}");
```

**Async**

```java
McpAsyncClient mcpClient = // obtain MCP client
Tool mcpTool = // obtain MCP tool definition
ToolCallback callback = AsyncMcpToolCallback.builder()
    .mcpClient(mcpClient)
    .tool(mcpTool)
    .build();

// Use the tool through Spring AI's interfaces
ToolDefinition definition = callback.getToolDefinition();
String result = callback.call("{\"param\": \"value\"}");
```

### 工具回调提供器（Tool Callback Providers）

从 MCP 客户端发现并提供 MCP 工具。

> [!quote]- 英文原文
> Discovers and provides MCP tools from MCP clients.

**Sync**

```java
McpSyncClient mcpClient = // obtain MCP client
ToolCallbackProvider provider = SyncMcpToolCallbackProvider.builder()
    .mcpClients(mcpClient)
    .build();

// Get all available tools
ToolCallback[] tools = provider.getToolCallbacks();
```

对于多个客户端：

> [!quote]- 英文原文
> For multiple clients:

```java
List<McpSyncClient> clients = // obtain list of clients
List<ToolCallback> callbacks = SyncMcpToolCallbackProvider.syncToolCallbacks(clients);
```

如需动态选择一部分客户端：

> [!quote]- 英文原文
> For dynamic selection of a subset of clients

```java
@Autowired
private List<McpSyncClient> mcpSyncClients;

public ToolCallbackProvider buildProvider(Set<String> allowedServerNames) {
    // Filter by server.name().
    List<McpSyncClient> selected = mcpSyncClients.stream()
        .filter(c -> allowedServerNames.contains(c.getServerInfo().name()))
        .toList();

    return SyncMcpToolCallbackProvider.builder()
        .mcpClients(selected)
        .build();
}
```

**Async**

```java
McpAsyncClient mcpClient = // obtain MCP client
ToolCallbackProvider provider = AsyncMcpToolCallbackProvider.builder()
    .mcpClients(mcpClient)
    .build();

// Get all available tools
ToolCallback[] tools = provider.getToolCallbacks();
```

对于多个客户端：

> [!quote]- 英文原文
> For multiple clients:

```java
List<McpAsyncClient> clients = // obtain list of clients
Flux<ToolCallback> callbacks = AsyncMcpToolCallbackProvider.asyncToolCallbacks(clients);
```

## McpToolUtils（McpToolUtils）

### 将 ToolCallbacks 转换为 ToolSpecifications（ToolCallbacks to ToolSpecifications）

将 Spring AI 工具回调转换为 MCP 工具规范：

> [!quote]- 英文原文
> Converting Spring AI tool callbacks to MCP tool specifications:

**Sync**

```java
List<ToolCallback> toolCallbacks = // obtain tool callbacks
List<McpServerFeatures.SyncToolSpecification> syncToolSpecs = McpToolUtils.toSyncToolSpecification(toolCallbacks);
```

然后，你可以使用 `McpServer.SyncSpecification` 注册工具规范：

> [!quote]- 英文原文
> then you can use the `McpServer.SyncSpecification` to register the tool specifications:

```java
McpServer.SyncSpecification<?> syncSpec = ...
syncSpec.tools(syncToolSpecs);
```

**Async**

```java
List<ToolCallback> toolCallbacks = // obtain tool callbacks
List<McpServerFeatures.AsyncToolSpecification> asyncToolSpecifications = McpToolUtils.toAsyncToolSpecifications(toolCallbacks);
```

然后，你可以使用 `McpServer.AsyncSpecification` 注册工具规范：

> [!quote]- 英文原文
> then you can use the `McpServer.AsyncSpecification` to register the tool specifications:

```java
McpServer.AsyncSpecification<?> asyncSpec = ...
asyncSpec.tools(asyncToolSpecifications);
```

### 从 MCP 客户端到 ToolCallbacks（MCP Clients to ToolCallbacks）

从 MCP 客户端获取工具回调

> [!quote]- 英文原文
> Getting tool callbacks from MCP clients

**Sync**

```java
List<McpSyncClient> syncClients = // obtain sync clients
List<ToolCallback> syncCallbacks = McpToolUtils.getToolCallbacksFromSyncClients(syncClients);
```

**Async**

```java
List<McpAsyncClient> asyncClients = // obtain async clients
List<ToolCallback> asyncCallbacks = McpToolUtils.getToolCallbacksFromAsyncClients(asyncClients);
```

## McpModernToolUtils（McpModernToolUtils）

`McpModernToolUtils` 可将 Spring AI 工具回调转换为 [[MCP 2026-07-28 Servers|MCP 2026-07-28 服务器]]的工具。自动配置已经会转换 `ToolCallback` 和 `ToolCallbackProvider` bean，因此只有在你自行构建工具时才需要使用它，例如在运行时将工具添加到内存中的工具存储库。

> [!quote]- 英文原文
> `McpModernToolUtils` converts Spring AI tool callbacks to the tools of an [[MCP 2026-07-28 Servers|MCP 2026-07-28 server]]. The auto-configuration already converts the `ToolCallback` and `ToolCallbackProvider` beans, so you need it only when you build tools yourself, for example to add them to the in-memory tool repository at runtime.

**Sync**

```java
List<ToolCallback> toolCallbacks = // obtain tool callbacks
List<McpSyncTool> tools = McpModernToolUtils.toSyncTools(toolCallbacks);

// Add one tool to a running server
ToolCallback toolCallback = // obtain a tool callback
InMemorySyncToolRepository toolRepository = // inject the repository bean
toolRepository.add(McpModernToolUtils.toSyncTool(toolCallback));
```

**Async**

```java
List<ToolCallback> toolCallbacks = // obtain tool callbacks
List<McpAsyncTool> tools = McpModernToolUtils.toAsyncTools(toolCallbacks);
```

转换后的工具会将回调结果作为文本内容返回。当 MIME 类型为图像类型时，`toSyncTool(toolCallback, mimeType)` 和 `toAsyncTool(toolCallback, mimeType)` 会将结果作为图像内容返回。异步工具通过 `McpModernAsyncUtils.fromBlocking` 运行阻塞式回调。

> [!quote]- 英文原文
> The tool returns the callback result as text content. `toSyncTool(toolCallback, mimeType)` and `toAsyncTool(toolCallback, mimeType)` return it as image content when the MIME type is an image type. The asynchronous tools run the blocking callback through `McpModernAsyncUtils.fromBlocking`.

回调会在其 `ToolContext` 中接收当前调用的 `McpRequestContext`：

> [!quote]- 英文原文
> The callback receives the `McpRequestContext` of the current call in its `ToolContext`:

```java
McpRequestContext requestContext = McpModernToolUtils.getMcpRequestContext(toolContext);
```

当回调并非由 2026-07-28 服务器调用时，它返回 `null`。

> [!quote]- 英文原文
> It returns `null` when the callback is not called by a 2026-07-28 server.

## 原生镜像支持（Native Image Support）

`McpHints` 类为 MCP schema 类提供 GraalVM 原生镜像提示。在构建原生镜像时，该类会自动为 MCP schema 类注册所有必要的反射提示。

> [!quote]- 英文原文
> The `McpHints` class provides GraalVM native image hints for MCP schema classes. This class automatically registers all necessary reflection hints for MCP schema classes when building native images.

**来源**：[MCP Utilities](https://docs.spring.io/spring-ai/reference/mcp/utilities.html) · Spring AI 2.1.1 · 译于 2026-12-20
