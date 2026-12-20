---
title: STDIO 与 SSE MCP 服务器
source: https://docs.spring.io/spring-ai/reference/mcp/server/stdio-sse.html
source_title: STDIO and SSE MCP Servers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# STDIO 与 SSE MCP 服务器（STDIO and SSE MCP Servers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

STDIO 和 SSE MCP 服务器支持多种传输机制，每种机制都有专用的 starter。

> [!quote]- 英文原文
> The STDIO and SSE MCP Servers support multiple transport mechanisms, each with its dedicated starter.

使用 STDIO 时，客户端会将服务器作为子进程启动，并通过标准输入和输出与其交换消息。

> [!quote]- 英文原文
> With STDIO, the client starts the server as a child process and exchanges messages with it over standard input and output.

> [!warning] 注意
> SSE 服务器传输自 Spring AI 2.0.0 起已弃用，并将在未来移除。对于新服务器，请使用 [[Streamable HTTP|Streamable-HTTP]]，并显式设置 `spring.ai.mcp.server.protocol=STREAMABLE`。当 `spring.ai.mcp.server.protocol` 为 `SSE` 或未设置时，WebMVC 和 WebFlux starter 会选择 SSE。

> [!quote]- 英文原文
> The SSE server transport is deprecated since Spring AI 2.0.0 and will be removed.
> Use [[Streamable HTTP|Streamable-HTTP]] for new servers, and set `spring.ai.mcp.server.protocol=STREAMABLE` explicitly.
> The WebMVC and WebFlux starters select SSE when `spring.ai.mcp.server.protocol` is `SSE` or not set.

> [!tip] 提示
> 可使用 [[Client Transports#Stdio 传输属性（Stdio Transport Properties）|STDIO 客户端]]或 [[Client Transports#SSE 传输属性（SSE Transport Properties）|SSE 客户端]]连接 STDIO 服务器和 SSE 服务器。

> [!quote]- 英文原文
> Use the [[Client Transports#Stdio 传输属性（Stdio Transport Properties）|STDIO clients]]  or [[Client Transports#SSE 传输属性（SSE Transport Properties）|SSE clients]] to connect to the STDIO and SSE servers.

## STDIO MCP 服务器（STDIO MCP Server）

使用 `STDIO` 服务器传输时，可完整支持 MCP 服务器的功能。

> [!quote]- 英文原文
> Full MCP Server feature support with `STDIO` server transport.

 ```xml
 <dependency>
     <groupId>org.springframework.ai</groupId>
     <artifactId>spring-ai-starter-mcp-server</artifactId>
 </dependency>
 ```

- 适用于命令行和桌面工具

- 无需额外的 Web 依赖

- 配置基本的服务器组件

- 处理工具、资源和提示词规范

- 管理服务器能力与变更通知

- 支持同步和异步服务器实现

> [!quote]- 英文原文
> - Suitable for command-line and desktop tools
>
> - No additional web dependencies required
>
> - Configuration of basic server components
>
> - Handling of tool, resource, and prompt specifications
>
> - Management of server capabilities and change notifications
>
> - Support for both sync and async server implementations

## SSE WebMVC 服务器（SSE WebMVC Server）

基于 Spring MVC 的 `SSE`（Server-Sent Events，服务器发送事件）服务器传输，以及可选的 `STDIO` 传输，完整支持 MCP 服务器的功能。

> [!quote]- 英文原文
> Full MCP Server feature support with `SSE` (Server-Sent Events) server transport based on Spring MVC and an optional `STDIO` transport.

 ```xml
 <dependency>
     <groupId>org.springframework.ai</groupId>
     <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
 </dependency>
 ```

- 使用 Spring MVC 的基于 HTTP 的传输（`WebMvcSseServerTransportProvider`）

- 自动配置的 SSE 端点

- 可选的 `STDIO` 传输（通过设置 `spring.ai.mcp.server.stdio=true` 启用）

- 包含 `spring-boot-starter-web` 和 `org.springframework.ai:mcp-spring-webmvc` 依赖

> [!quote]- 英文原文
> - HTTP-based transport using Spring MVC (`WebMvcSseServerTransportProvider`)
>
> - Automatically configured SSE endpoints
>
> - Optional `STDIO` transport (enabled by setting `spring.ai.mcp.server.stdio=true`)
>
> - Includes `spring-boot-starter-web` and `org.springframework.ai:mcp-spring-webmvc` dependencies

## SSE WebFlux 服务器（SSE WebFlux Server）

基于 Spring WebFlux 的 `SSE`（Server-Sent Events，服务器发送事件）服务器传输，以及可选的 `STDIO` 传输，完整支持 MCP 服务器的功能。

> [!quote]- 英文原文
> Full MCP Server feature support with `SSE` (Server-Sent Events) server transport based on Spring WebFlux and an optional `STDIO` transport.

 ```xml
 <dependency>
     <groupId>org.springframework.ai</groupId>
     <artifactId>spring-ai-starter-mcp-server-webflux</artifactId>
 </dependency>
 ```

该 starter 会启用 `McpServerSseWebFluxAutoConfiguration` 和 `McpServerAutoConfiguration` 自动配置，以提供：

- 使用 Spring WebFlux 的响应式传输（`WebFluxSseServerTransportProvider`）

- 自动配置的响应式 SSE 端点

- 可选的 `STDIO` 传输（通过设置 `spring.ai.mcp.server.stdio=true` 启用）

- 包含 `spring-boot-starter-webflux` 和 `org.springframework.ai:mcp-spring-webflux` 依赖

> [!quote]- 英文原文
> The starter activates the `McpServerSseWebFluxAutoConfiguration` and `McpServerAutoConfiguration` auto-configurations to provide:
>
> - Reactive transport using Spring WebFlux (`WebFluxSseServerTransportProvider`)
>
> - Automatically configured reactive SSE endpoints
>
> - Optional `STDIO` transport (enabled by setting `spring.ai.mcp.server.stdio=true`)
>
> - Includes `spring-boot-starter-webflux` and `org.springframework.ai:mcp-spring-webflux` dependencies

> [!note] 说明
> 由于 Spring Boot 的默认行为，当类路径上同时存在 `org.springframework.web.servlet.DispatcherServlet` 和 `org.springframework.web.reactive.DispatcherHandler` 时，Spring Boot 会优先使用 `DispatcherServlet`。因此，如果你的项目使用 `spring-boot-starter-web`，建议使用 `spring-ai-starter-mcp-server-webmvc`，而不是 `spring-ai-starter-mcp-server-webflux`。

> [!quote]- 英文原文
> Due to Spring Boot’s default behavior, when both `org.springframework.web.servlet.DispatcherServlet` and `org.springframework.web.reactive.DispatcherHandler` are present on the classpath, Spring Boot will prioritize `DispatcherServlet`.
> As a result, if your project uses `spring-boot-starter-web`, it is recommended to use `spring-ai-starter-mcp-server-webmvc` instead of `spring-ai-starter-mcp-server-webflux`.

## 配置属性（Configuration Properties）

### 通用属性（Common Properties）

所有通用属性均以 `spring.ai.mcp.server` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `enabled` | 启用/禁用 MCP 服务器 | `true` |
| `tool-callback-converter` | 启用/禁用将 Spring AI ToolCallbacks 转换为 MCP Tool 规范 | `true` |
| `stdio` | 启用/禁用 STDIO 传输 | `false` |
| `protocol` | WebMVC 和 WebFlux starter 的服务器协议。`SSE` 会选择 SSE 传输；未设置该属性时也会选择 SSE | - |
| `name` | 用于标识的服务器名称 | `mcp-server` |
| `version` | 服务器版本 | `1.0.0` |
| `instructions` | 可选的说明，用于指导客户端如何与此服务器交互 | `null` |
| `type` | 服务器类型（SYNC/ASYNC） | `SYNC` |
| `capabilities.resource` | 启用/禁用资源能力 | `true` |
| `capabilities.tool` | 启用/禁用工具能力 | `true` |
| `capabilities.prompt` | 启用/禁用提示词能力 | `true` |
| `capabilities.completion` | 启用/禁用补全能力 | `true` |
| `resource-change-notification` | 启用资源变更通知 | `true` |
| `prompt-change-notification` | 启用提示词变更通知 | `true` |
| `tool-change-notification` | 启用工具变更通知 | `true` |
| `expose-mcp-client-tools` | 是否将下游 MCP 工具（由 MCP 客户端提供）重新作为此 MCP 服务器中的工具公开 | `false` |
| `tool-response-mime-type` | 按工具名称指定可选的响应 MIME 类型。例如，`spring.ai.mcp.server.tool-response-mime-type.generateImage=image/png` 会将 `image/png` MIME 类型与 `generateImage()` 工具名称关联起来 | `-` |
| `request-timeout` | 等待服务器响应的时长，超过后请求将超时。适用于通过客户端发起的所有请求，包括工具调用、资源访问和提示词操作 | `20 seconds` |

> [!quote]- 英文原文
> All Common properties are prefixed with `spring.ai.mcp.server`:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `enabled` | Enable/disable the MCP server | `true` |
> | `tool-callback-converter` | Enable/disable the conversion of Spring AI ToolCallbacks into MCP Tool specs | `true` |
> | `stdio` | Enable/disable STDIO transport | `false` |
> | `protocol` | Server protocol of the WebMVC and WebFlux starters. `SSE` selects the SSE transport, which is also selected when the property is not set | - |
> | `name` | Server name for identification | `mcp-server` |
> | `version` | Server version | `1.0.0` |
> | `instructions` | Optional instructions to provide guidance to the client on how to interact with this server | `null` |
> | `type` | Server type (SYNC/ASYNC) | `SYNC` |
> | `capabilities.resource` | Enable/disable resource capabilities | `true` |
> | `capabilities.tool` | Enable/disable tool capabilities | `true` |
> | `capabilities.prompt` | Enable/disable prompt capabilities | `true` |
> | `capabilities.completion` | Enable/disable completion capabilities | `true` |
> | `resource-change-notification` | Enable resource change notifications | `true` |
> | `prompt-change-notification` | Enable prompt change notifications | `true` |
> | `tool-change-notification` | Enable tool change notifications | `true` |
> | `expose-mcp-client-tools` | Whether to re-expose downstream MCP tools (provided by MCP clients) as tools in this MCP server | `false` |
> | `tool-response-mime-type` | Optional response MIME type per tool name. For example, `spring.ai.mcp.server.tool-response-mime-type.generateImage=image/png` will associate the `image/png` MIME type with the `generateImage()` tool name | `-` |
> | `request-timeout` | Duration to wait for server responses before timing out requests. Applies to all requests made through the client, including tool calls, resource access, and prompt operations | `20 seconds` |

### MCP 注解属性（MCP Annotations Properties）

MCP 服务器注解提供了一种声明式方式，可使用 Java 注解实现 MCP 服务器处理程序。

> [!quote]- 英文原文
> MCP Server Annotations provide a declarative way to implement MCP server handlers using Java annotations.

服务器 mcp-annotations 属性以 `spring.ai.mcp.server.annotation-scanner` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `enabled` | 启用/禁用 MCP 服务器注解的自动扫描 | `true` |

> [!quote]- 英文原文
> The server mcp-annotations properties are prefixed with `spring.ai.mcp.server.annotation-scanner`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `enabled` | Enable/disable the MCP server annotations auto-scanning | `true` |

### SSE 属性（SSE Properties）

所有 SSE 属性均以 `spring.ai.mcp.server` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `sse-message-endpoint` | 供 Web 传输使用的自定义 SSE 消息端点路径，客户端用它来发送消息 | `/mcp/message` |
| `sse-endpoint` | Web 传输的自定义 SSE 端点路径 | `/sse` |
| `base-url` | 可选的 URL 前缀。例如，`base-url=/api/v1` 表示客户端应通过 `/api/v1` + `sse-endpoint` 访问 SSE 端点，而消息端点则为 `/api/v1` + `sse-message-endpoint` | `-` |
| `keep-alive-interval` | 连接保活间隔 | `null`（已禁用） |

> [!quote]- 英文原文
> All SSE properties are prefixed with `spring.ai.mcp.server`:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `sse-message-endpoint` | Custom SSE message endpoint path for web transport to be used by the client to send messages | `/mcp/message` |
> | `sse-endpoint` | Custom SSE endpoint path for web transport | `/sse` |
> | `base-url` | Optional URL prefix. For example, `base-url=/api/v1` means that the client should access the SSE endpoint at `/api/v1` + `sse-endpoint` and the message endpoint is `/api/v1` + `sse-message-endpoint` | `-` |
> | `keep-alive-interval` | Connection keep-alive interval | `null` (disabled) |

> [!note] 说明
> 出于向后兼容的原因，SSE 属性没有额外的后缀（如 `.sse`）。

> [!quote]- 英文原文
> For backward compatibility reasons, the SSE properties do not have additional suffix (like `.sse`).

## 功能与能力（Features and Capabilities）

MCP Server Boot Starter 允许服务器向客户端公开工具、资源和提示词。它会根据服务器类型，自动将注册为 Spring bean 的自定义能力处理程序转换为同步/异步规范：

> [!quote]- 英文原文
> The MCP Server Boot Starter allows servers to expose tools, resources, and prompts to clients.
> It automatically converts custom capability handlers registered as Spring beans to sync/async specifications based on the server type:

### 工具（[Tools](https://modelcontextprotocol.io/specification/2024-11-05/server/tools)）

> [!quote]- 英文原文
> ### [Tools](https://modelcontextprotocol.io/specification/2024-11-05/server/tools)

允许服务器公开可供语言模型调用的工具。MCP Server Boot Starter 提供：

- 变更通知支持

- [[Tool Calling|Spring AI 工具]]会根据服务器类型自动转换为同步/异步规范

- 通过 Spring bean 自动提供工具规范：

> [!quote]- 英文原文
> Allows servers to expose tools that can be invoked by language models.
> The MCP Server Boot Starter provides:
>
> - Change notification support
>
> - [[Tool Calling|Spring AI Tools]] are automatically converted to sync/async specifications based on the server type
>
> - Automatic tool specification through Spring beans:

 ```java
 @Bean
 public ToolCallbackProvider myTools(...) {
     List<ToolCallback> tools = ...
     return ToolCallbackProvider.from(tools);
 }
 ```

或使用底层 API：

> [!quote]- 英文原文
> or using the low-level API:

 ```java
 @Bean
 public List<McpServerFeatures.SyncToolSpecification> myTools(...) {
     List<McpServerFeatures.SyncToolSpecification> tools = ...
     return tools;
 }
 ```

自动配置会自动检测并注册来自以下来源的所有工具回调：

- 单独的 `ToolCallback` bean

- `ToolCallback` bean 列表

- `ToolCallbackProvider` bean

> [!quote]- 英文原文
> The auto-configuration will automatically detect and register all tool callbacks from:
>
> - Individual `ToolCallback` beans
>
> - Lists of `ToolCallback` beans
>
> - `ToolCallbackProvider` beans

工具会按名称去重，每个工具名称仅采用第一次出现的定义。

> [!quote]- 英文原文
> Tools are de-duplicated by name, with the first occurrence of each tool name being used.

> [!tip] 提示
> 你可以将 `tool-callback-converter` 设置为 `false`，以禁用对所有工具回调的自动检测和注册。

> [!quote]- 英文原文
> You can disable the automatic detection and registration of all tool callbacks by setting the `tool-callback-converter` to `false`.

#### 工具上下文支持（Tool Context Support）

支持 [[Tool Specification Reference#工具上下文（Tool Context）|ToolContext]]，从而可以将上下文信息传递给工具调用。它在 `exchange` 键下包含一个 `McpSyncServerExchange` 实例，可通过 `McpToolUtils.getMcpExchange(toolContext)` 访问。请参阅此[示例](https://github.com/spring-projects/spring-ai-examples/blob/3fab8483b8deddc241b1e16b8b049616604b7767/model-context-protocol/sampling/mcp-weather-webmvc-server/src/main/java/org/springframework/ai/mcp/sample/server/WeatherService.java#L59-L126)，其中演示了 `exchange.loggingNotification(…​)` 和 `exchange.createMessage(…​)`。

> [!quote]- 英文原文
> The [[Tool Specification Reference#工具上下文（Tool Context）|ToolContext]] is supported, allowing contextual information to be passed to tool calls.
> It contains an `McpSyncServerExchange` instance under the `exchange` key, accessible via `McpToolUtils.getMcpExchange(toolContext)`.
> See this [example](https://github.com/spring-projects/spring-ai-examples/blob/3fab8483b8deddc241b1e16b8b049616604b7767/model-context-protocol/sampling/mcp-weather-webmvc-server/src/main/java/org/springframework/ai/mcp/sample/server/WeatherService.java#L59-L126) demonstrating `exchange.loggingNotification(…​)` and `exchange.createMessage(…​)`.

### 资源（[Resources](https://modelcontextprotocol.io/specification/2024-11-05/server/resources)）

> [!quote]- 英文原文
> ### [Resources](https://modelcontextprotocol.io/specification/2024-11-05/server/resources)

提供一种标准化方式，让服务器向客户端公开资源。

> [!quote]- 英文原文
> Provides a standardized way for servers to expose resources to clients.

- 静态和动态资源规范

- 可选的变更通知

- 支持资源模板

- 在同步/异步资源规范之间自动转换

- 通过 Spring bean 自动提供资源规范：

> [!quote]- 英文原文
> - Static and dynamic resource specifications
>
> - Optional change notifications
>
> - Support for resource templates
>
> - Automatic conversion between sync/async resource specifications
>
> - Automatic resource specification through Spring beans:

 ```java
 @Bean
 public List<McpServerFeatures.SyncResourceSpecification> myResources(...) {
     var systemInfoResource = McpSchema.Resource.builder(...).build();
     var resourceSpecification = new McpServerFeatures.SyncResourceSpecification(systemInfoResource, (exchange, request) -> {
         try {
             var systemInfo = Map.of(...);
             String jsonContent = new JsonMapper().writeValueAsString(systemInfo);
             return McpSchema.ReadResourceResult.builder(
                     List.of(McpSchema.TextResourceContents.builder(request.uri(), jsonContent).mimeType("application/json").build())).build();
         }
         catch (Exception e) {
             throw new RuntimeException("Failed to generate system info", e);
         }
     });
 
     return List.of(resourceSpecification);
 }
 ```

### 提示词（[Prompts](https://modelcontextprotocol.io/specification/2024-11-05/server/prompts)）

> [!quote]- 英文原文
> ### [Prompts](https://modelcontextprotocol.io/specification/2024-11-05/server/prompts)

提供一种标准化方式，让服务器向客户端公开提示词模板。

> [!quote]- 英文原文
> Provides a standardized way for servers to expose prompt templates to clients.

- 变更通知支持

- 模板版本管理

- 在同步/异步提示词规范之间自动转换

- 通过 Spring bean 自动提供提示词规范：

> [!quote]- 英文原文
> - Change notification support
>
> - Template versioning
>
> - Automatic conversion between sync/async prompt specifications
>
> - Automatic prompt specification through Spring beans:

 ```java
 @Bean
 public List<McpServerFeatures.SyncPromptSpecification> myPrompts() {
     var prompt = McpSchema.Prompt.builder("greeting").description("A friendly greeting prompt")
         .arguments(List.of(McpSchema.PromptArgument.builder("name").description("The name to greet").required(true).build())).build();
 
     var promptSpecification = new McpServerFeatures.SyncPromptSpecification(prompt, (exchange, getPromptRequest) -> {
         String nameArgument = (String) getPromptRequest.arguments().get("name");
         if (nameArgument == null) { nameArgument = "friend"; }
         var userMessage = PromptMessage.builder(Role.USER, TextContent.builder("Hello " + nameArgument + "! How can I assist you today?").build()).build();
         return GetPromptResult.builder(List.of(userMessage)).description("A personalized greeting message").build();
     });
 
     return List.of(promptSpecification);
 }
 ```

### 补全（[Completions](https://modelcontextprotocol.io/specification/2024-11-05/server/utilities/completion)）

> [!quote]- 英文原文
> ### [Completions](https://modelcontextprotocol.io/specification/2024-11-05/server/utilities/completion)

提供一种标准化方式，让服务器向客户端公开补全能力。

> [!quote]- 英文原文
> Provides a standardized way for servers to expose completion capabilities to clients.

- 同时支持同步和异步补全规范

- 通过 Spring bean 自动注册：

> [!quote]- 英文原文
> - Support for both sync and async completion specifications
>
> - Automatic registration through Spring beans:

 ```java
 @Bean
 public List<McpServerFeatures.SyncCompletionSpecification> myCompletions() {
     var completion = new McpServerFeatures.SyncCompletionSpecification(
         McpSchema.PromptReference.builder("code-completion").title("Provides code completion suggestions").build(),
         (exchange, request) -> {
             // Implementation that returns completion suggestions
             return new McpSchema.CompleteResult(
                 new McpSchema.CompleteResult.CompleteCompletion(List.of("python", "pytorch", "pyside"), 10, true));
         }
     );
 
     return List.of(completion);
 }
 ```

### 日志记录（[Logging](https://modelcontextprotocol.io/specification/2025-03-26/server/utilities/logging/)）

> [!quote]- 英文原文
> ### [Logging](https://modelcontextprotocol.io/specification/2025-03-26/server/utilities/logging/)

提供一种标准化方式，让服务器向客户端发送结构化日志消息。在工具、资源、提示词或补全调用处理程序内部，使用提供的 `McpSyncServerExchange`/`McpAsyncServerExchange` `exchange` 对象发送日志消息：

> [!quote]- 英文原文
> Provides a standardized way for servers to send structured log messages to clients.
> From within the tool, resource, prompt or completion call handler use the provided `McpSyncServerExchange`/`McpAsyncServerExchange` `exchange` object to send logging messages:

 ```java
 (exchange, request) -> {
         exchange.loggingNotification(LoggingMessageNotification.builder(LoggingLevel.INFO, "This is a test log message")
             .logger("test-logger")
             .build());
 }
 ```

在 MCP 客户端上，你可以注册[[MCP Client#定制类型（Customization Types）|日志消费者]]来处理这些消息：

> [!quote]- 英文原文
> On the MCP client you can register [[MCP Client#定制类型（Customization Types）|logging consumers]] to handle these messages:

 ```java
 mcpClientSpec.loggingConsumer((McpSchema.LoggingMessageNotification log) -> {
     // Handle log messages
 });
 ```

### 进度（[Progress](https://modelcontextprotocol.io/specification/2025-03-26/basic/utilities/progress)）

> [!quote]- 英文原文
> ### [Progress](https://modelcontextprotocol.io/specification/2025-03-26/basic/utilities/progress)

提供一种标准化方式，让服务器向客户端发送进度更新。在工具、资源、提示词或补全调用处理程序内部，使用提供的 `McpSyncServerExchange`/`McpAsyncServerExchange` `exchange` 对象发送进度通知：

> [!quote]- 英文原文
> Provides a standardized way for servers to send progress updates to clients.
> From within the tool, resource, prompt or completion call handler use the provided `McpSyncServerExchange`/`McpAsyncServerExchange` `exchange` object to send progress notifications:

 ```java
 (exchange, request) -> {
         exchange.progressNotification(ProgressNotification.builder("test-progress-token", 0.25)
             .total(1.0)
             .message("tool call in progress")
             .build());
 }
 ```

MCP 客户端可以接收进度通知并据此更新其 UI。为此，它需要注册一个进度消费者。

> [!quote]- 英文原文
> The Mcp Client can receive progress notifications and update its UI accordingly.
> For this it needs to register a progress consumer.

 ```java
 mcpClientSpec.progressConsumer((McpSchema.ProgressNotification progress) -> {
     // Handle progress notifications
 });
 ```

### 根列表变更（[Root List Changes](https://modelcontextprotocol.io/specification/2024-11-05/client/roots#root-list-changes)）

> [!quote]- 英文原文
> ### [Root List Changes](https://modelcontextprotocol.io/specification/2024-11-05/client/roots#root-list-changes)

当根发生变化时，支持 `listChanged` 的客户端会发送根变更通知。

> [!quote]- 英文原文
> When roots change, clients that support `listChanged` send a root change notification.

- 支持监控根变更

- 对于响应式应用，自动转换为异步消费者

- 可通过 Spring bean 选择性地注册

> [!quote]- 英文原文
> - Support for monitoring root changes
>
> - Automatic conversion to async consumers for reactive applications
>
> - Optional registration through Spring beans

 ```java
 @Bean
 public BiConsumer<McpSyncServerExchange, List<McpSchema.Root>> rootsChangeHandler() {
     return (exchange, roots) -> {
         logger.info("Registering root resources: {}", roots);
     };
 }
 ```

### Ping 检测（[Ping](https://modelcontextprotocol.io/specification/2025-03-26/basic/utilities/ping/)）

> [!quote]- 英文原文
> ### [Ping](https://modelcontextprotocol.io/specification/2025-03-26/basic/utilities/ping/)

Ping 机制用于让服务器验证其客户端是否仍然存活。在工具、资源、提示词或补全调用处理程序内部，使用提供的 `McpSyncServerExchange`/`McpAsyncServerExchange` `exchange` 对象发送 ping 消息：

> [!quote]- 英文原文
> Ping mechanism for the server to verify that its clients are still alive.
> From within the tool, resource, prompt or completion call handler use the provided `McpSyncServerExchange`/`McpAsyncServerExchange` `exchange` object to send ping messages:

 ```java
 (exchange, request) -> {
         exchange.ping();
 }
 ```

### 保活（Keep Alive）

服务器可以选择定期向已连接的客户端发送 ping，以验证连接健康状况。

> [!quote]- 英文原文
> Server can optionally, periodically issue pings to connected clients to verify connection health.

默认情况下，保活处于禁用状态。要启用保活，请在配置中设置 `keep-alive-interval` 属性：

> [!quote]- 英文原文
> By default, keep-alive is disabled.
> To enable keep-alive, set the `keep-alive-interval` property in your configuration:

 ```yaml
 spring:
   ai:
     mcp:
       server:
         keep-alive-interval: 30s
 ```

## 用法示例（Usage Examples）

### 标准 STDIO 服务器配置（Standard STDIO Server Configuration）

 ```yaml
 # Using spring-ai-starter-mcp-server
 spring:
   ai:
     mcp:
       server:
         stdio: true
         name: stdio-mcp-server
         version: 1.0.0
         type: SYNC
 ```

### WebMVC 服务器配置（WebMVC Server Configuration）

 ```yaml
 # Using spring-ai-starter-mcp-server-webmvc
 spring:
   ai:
     mcp:
       server:
         protocol: SSE
         name: webmvc-mcp-server
         version: 1.0.0
         type: SYNC
         instructions: "This server provides weather information tools and resources"
         capabilities:
           tool: true
           resource: true
           prompt: true
           completion: true
         # sse properties
         sse-message-endpoint: /mcp/messages
         keep-alive-interval: 30s
 ```

### WebFlux 服务器配置（WebFlux Server Configuration）

 ```yaml
 # Using spring-ai-starter-mcp-server-webflux
 spring:
   ai:
     mcp:
       server:
         protocol: SSE
         name: webflux-mcp-server
         version: 1.0.0
         type: ASYNC  # Recommended for reactive applications
         instructions: "This reactive server provides weather information tools and resources"
         capabilities:
           tool: true
           resource: true
           prompt: true
           completion: true
         # sse properties
         sse-message-endpoint: /mcp/messages
         keep-alive-interval: 30s
 ```

### 创建带 MCP 服务器的 Spring Boot 应用（Creating a Spring Boot Application with MCP Server）

 ```java
 @Service
 public class WeatherService {
 
     @Tool(description = "Get weather information by city name")
     public String getWeather(String cityName) {
         // Implementation
     }
 }
 
 @SpringBootApplication
 public class McpServerApplication {
 
     private static final Logger logger = LoggerFactory.getLogger(McpServerApplication.class);
 
     public static void main(String[] args) {
         SpringApplication.run(McpServerApplication.class, args);
     }
 
 	@Bean
 	public ToolCallbackProvider weatherTools(WeatherService weatherService) {
 		return MethodToolCallbackProvider.builder().toolObjects(weatherService).build();
 	}
 }
 ```

自动配置会自动将这些工具回调注册为 MCP 工具。你可以有多个生成 ToolCallbacks 的 bean，自动配置会将它们合并。

> [!quote]- 英文原文
> The auto-configuration will automatically register the tool callbacks as MCP tools.
> You can have multiple beans producing ToolCallbacks, and the auto-configuration will merge them.

## 示例应用（Example Applications）

- [天气服务器（WebFlux）](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webflux-server) - 使用 WebFlux 传输的 Spring AI MCP Server Boot Starter

- [天气服务器（STDIO）](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-stdio-server) - 使用 STDIO 传输的 Spring AI MCP Server Boot Starter

- [天气服务器手动配置](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/manual-webflux-server) - 不使用自动配置，而是使用 Java SDK 手动配置服务器的 Spring AI MCP Server Boot Starter

> [!quote]- 英文原文
> - [Weather Server (WebFlux)](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webflux-server) - Spring AI MCP Server Boot Starter with WebFlux transport
>
> - [Weather Server (STDIO)](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-stdio-server) - Spring AI MCP Server Boot Starter with STDIO transport
>
> - [Weather Server Manual Configuration](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/manual-webflux-server) - Spring AI MCP Server Boot Starter that doesn’t use auto-configuration but uses the Java SDK to configure the server manually

**来源**：[STDIO 与 SSE MCP 服务器](https://docs.spring.io/spring-ai/reference/mcp/server/stdio-sse.html) · Spring AI 2.1.1 · 译于 2026-12-20
