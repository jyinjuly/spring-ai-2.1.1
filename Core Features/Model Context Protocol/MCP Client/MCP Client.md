---
title: MCP 客户端 Boot Starter
source: https://docs.spring.io/spring-ai/reference/mcp/client/index.html
source_title: MCP Client Boot Starter
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 客户端 Boot Starter（MCP Client Boot Starter）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI MCP（Model Context Protocol，模型上下文协议）客户端 Boot Starter 为 Spring Boot 应用中的 MCP 客户端功能提供自动配置。它支持同步和异步两种客户端实现，并支持多种传输方式。

> [!quote]- 英文原文
> The Spring AI MCP (Model Context Protocol) Client Boot Starter provides auto-configuration for MCP client functionality in Spring Boot applications. It supports both synchronous and asynchronous client implementations with various transport options.

MCP 客户端 Boot Starter 提供以下能力：

- 管理多个客户端实例

- 自动初始化客户端（如果已启用）

- 支持多种具名传输方式（STDIO、Streamable HTTP 以及已弃用的 SSE）

- 与 Spring AI 的工具执行框架集成

- 工具过滤能力，可选择性地包含或排除工具

- 可自定义的工具名称前缀生成，以避免命名冲突

- 完善的生命周期管理：当应用上下文关闭时自动清理资源

- 通过定制器自定义客户端的创建

> [!quote]- 英文原文
> The MCP Client Boot Starter provides:
>
> - Management of multiple client instances
>
> - Automatic client initialization (if enabled)
>
> - Support for multiple named transports (STDIO, Streamable HTTP, and the deprecated SSE)
>
> - Integration with Spring AI’s tool execution framework
>
> - Tool filtering capabilities for selective tool inclusion/exclusion
>
> - Customizable tool name prefix generation for avoiding naming conflicts
>
> - Proper lifecycle management with automatic cleanup of resources when the application context is closed
>
> - Customizable client creation through customizers

## 起步依赖（Starters）

### 标准 MCP 客户端（Standard MCP Client）

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-client</artifactId>
</dependency>
```

标准 starter 通过 `STDIO`、`Streamable-HTTP` 和 `SSE`（已弃用）传输方式同时连接一个或多个 MCP 服务器。使用 `STDIO` 时，客户端会把服务器作为子进程启动，并通过标准输入和输出与其交换消息。`Streamable-HTTP` 连接可访问 Streamable-HTTP 服务器和无状态的 Streamable-HTTP 服务器。Streamable-HTTP 与 SSE 传输使用基于 JDK `HttpClient` 的传输实现。每连接一个 MCP 服务器都会创建一个新的 MCP 客户端实例。你可以选择 `SYNC` 或 `ASYNC` MCP 客户端（注意：不能混用同步和异步客户端）。对于生产部署，我们推荐使用 `spring-ai-starter-mcp-client-webflux` starter 中基于 WebFlux 的 Streamable-HTTP 传输。

> [!quote]- 英文原文
> The standard starter connects simultaneously to one or more MCP servers over the `STDIO`, `Streamable-HTTP` and `SSE` (deprecated) transports. With `STDIO`, the client starts the server as a child process and exchanges messages with it over standard input and output. A `Streamable-HTTP` connection reaches both Streamable-HTTP and stateless Streamable-HTTP servers. The Streamable-HTTP and SSE transports use the JDK `HttpClient`-based transport implementation. Each connection to an MCP server creates a new MCP client instance. You can choose either `SYNC` or `ASYNC` MCP clients (note: you cannot mix sync and async clients). For production deployment, we recommend the WebFlux-based Streamable-HTTP transport of the `spring-ai-starter-mcp-client-webflux` starter.

> [!note] 说明
> 自 Spring AI 2.0.0 起，客户端 SSE 传输及其 `spring.ai.mcp.client.sse` 属性已弃用，并将在未来移除。请改为连接 Streamable-HTTP 服务器，参见 [[Client Transports#Streamable-HTTP 传输属性（Streamable-HTTP Transport Properties）|Streamable-HTTP 传输属性]]。

> [!quote]- 英文原文
> The client SSE transport and its `spring.ai.mcp.client.sse` properties are deprecated since Spring AI 2.0.0 and will be removed. Connect to a Streamable-HTTP server instead, see [[Client Transports#Streamable-HTTP 传输属性（Streamable-HTTP Transport Properties）|Streamable-HTTP Transport Properties]].

### WebFlux 客户端（WebFlux Client）

WebFlux starter 提供与标准 starter 类似的功能，但使用基于 WebFlux 的 Streamable-HTTP 和 SSE（已弃用）传输实现。

> [!quote]- 英文原文
> The WebFlux starter provides similar functionality to the standard starter but uses WebFlux-based Streamable-HTTP and SSE (deprecated) transport implementations.

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-client-webflux</artifactId>
</dependency>
```

## 配置属性（Configuration Properties）

### 通用属性（Common Properties）

通用属性的前缀为 `spring.ai.mcp.client`：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `enabled` | 启用/禁用 MCP 客户端 | `true` |
| `name` | MCP 客户端实例的名称 | `spring-ai-mcp-client` |
| `version` | MCP 客户端实例的版本 | `1.0.0` |
| `initialized` | 是否在创建时初始化客户端 | `true` |
| `request-timeout` | MCP 客户端请求的超时时间 | `20s` |
| `type` | 客户端类型（SYNC 或 ASYNC）。所有客户端必须同为同步或同为异步；不支持混用 | `SYNC` |
| `root-change-notification` | 启用/禁用所有客户端的根变更通知 | `true` |
| `toolcallback.enabled` | 启用/禁用 MCP 工具回调与 Spring AI 工具执行框架的集成 | `true` |

> [!quote]- 英文原文
> The common properties are prefixed with `spring.ai.mcp.client`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `enabled` | Enable/disable the MCP client | `true` |
> | `name` | Name of the MCP client instance | `spring-ai-mcp-client` |
> | `version` | Version of the MCP client instance | `1.0.0` |
> | `initialized` | Whether to initialize clients on creation | `true` |
> | `request-timeout` | Timeout duration for MCP client requests | `20s` |
> | `type` | Client type (SYNC or ASYNC). All clients must be either sync or async; mixing is not supported | `SYNC` |
> | `root-change-notification` | Enable/disable root change notifications for all clients | `true` |
> | `toolcallback.enabled` | Enable/disable the MCP tool callback integration with Spring AI’s tool execution framework | `true` |

### MCP 注解属性（MCP Annotations Properties）

MCP 客户端注解提供了一种使用 Java 注解以声明方式实现 MCP 客户端处理器的方法。客户端 mcp-annotations 属性的前缀为 `spring.ai.mcp.client.annotation-scanner`：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `enabled` | 启用/禁用 MCP 客户端注解的自动扫描 | `true` |

> [!quote]- 英文原文
> MCP Client Annotations provide a declarative way to implement MCP client handlers using Java annotations. The client mcp-annotations properties are prefixed with `spring.ai.mcp.client.annotation-scanner`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `enabled` | Enable/disable the MCP client annotations auto-scanning | `true` |

## 功能特性（Features）

### 同步/异步客户端类型（Sync/Async Client Types）

该 starter 支持两种类型的客户端：

- 同步 — 默认客户端类型（`spring.ai.mcp.client.type=SYNC`），适用于采用阻塞操作的传统请求-响应模式

> [!quote]- 英文原文
> The starter supports two types of clients:
>
> - Synchronous - default client type (`spring.ai.mcp.client.type=SYNC`), suitable for traditional request-response patterns with blocking operations

**注意：** SYNC 客户端只会注册同步的 MCP 注解方法。异步方法将被忽略。

> [!quote]- 英文原文
> **NOTE:** The SYNC client will register only synchronous MCP annotated methods. Asynchronous methods will be ignored.

- 异步 — 适用于采用非阻塞操作的响应式应用，通过 `spring.ai.mcp.client.type=ASYNC` 配置

> [!quote]- 英文原文
> - Asynchronous - suitable for reactive applications with non-blocking operations, configured using `spring.ai.mcp.client.type=ASYNC`

**注意：** ASYNC 客户端只会注册异步的 MCP 注解方法。同步方法将被忽略。

> [!quote]- 英文原文
> **NOTE:** The ASYNC client will register only asynchronous MCP annotated methods. Synchronous methods will be ignored.

这两种类型的工具都通过阻塞的 `ToolCallback` 契约进行解析和调用；有关现代连接，请参阅[[MCP 2026-07-28 Connections#阻塞式调用（Blocking Calls）|阻塞调用]]。

> [!quote]- 英文原文
> The tools of both types are resolved and called through the blocking `ToolCallback` contract; for the modern connections see [[MCP 2026-07-28 Connections#阻塞式调用（Blocking Calls）|Blocking Calls]].

### 客户端作用域与会话边界（Client Scope and Session Boundaries）

本节适用于传统连接。现代连接没有会话，由其 `client-scope` 属性决定为该连接提供服务的客户端数量，参见[[MCP 2026-07-28 Connections#客户端作用域与身份（Client Scope and Identity）|客户端作用域与身份]]。

> [!quote]- 英文原文
> This section applies to legacy connections. A modern connection has no session, and its `client-scope` property decides how many clients serve it, see [[MCP 2026-07-28 Connections#客户端作用域与身份（Client Scope and Identity）|Client Scope and Identity]].

自动配置的 `McpSyncClient` 和 `McpAsyncClient` bean 是应用级作用域的单例。每个配置的 MCP 服务器连接都会创建一个客户端 bean，而该 bean 由应用处理的每个请求共享。

> [!quote]- 英文原文
> The auto-configured `McpSyncClient` and `McpAsyncClient` beans are application-scoped singletons. One client bean is created per configured MCP server connection, and that bean is shared by every request the application serves.

每个客户端代表一个 MCP 协议会话。会话在其整个生命周期内始终依附于该客户端 bean，只有当服务器终止会话（HTTP 404）或客户端关闭时才会被替换。

> [!quote]- 英文原文
> Each client represents a single MCP protocol session. The session stays attached to the client bean for its whole lifetime and is replaced only when the server terminates it (HTTP 404) or the client is closed.

> [!warning] 注意
> **MCP 会话不是按用户划分的边界。**
>
> 通过 `transportContextProvider(…)`、`McpSyncHttpClientRequestCustomizer` 或 `WebClient` 的 `ExchangeFilterFunction` 传播的每请求凭证会按请求应用，并确实以调用用户的身份到达服务器。但是，其下方的 MCP 协议会话仍由该客户端 bean 的所有调用者共享。多用户应用应当考虑以下几点：
>
> - `initialize` 与 `tools/list` 交换只发生一次，使用客户端连接时当时可用的身份，而不是之后调用工具的用户的身份。
>
> - 任何仅以 MCP 会话为键的服务器端状态，都由该客户端 bean 的所有用户共享。
>
> - 服务器发起的交互（例如采样和 elicitation）会到达共享流，不携带按用户区分的信息。
>
> 在连接的任一端，都不要把 MCP 会话当作按用户或按租户的边界。

> [!quote]- 英文原文
> **The MCP session is not a per-user boundary.**
>
> Per-request credentials propagated through `transportContextProvider(…​)`, a `McpSyncHttpClientRequestCustomizer`, or a `WebClient` `ExchangeFilterFunction` are applied per request and do reach the server with the calling user’s identity. The MCP protocol session underneath them is still shared by every caller of that client bean. Multi-user applications should account for the following:
>
> - The `initialize` and `tools/list` exchanges happen once, under whatever identity is available when the client connects, not under the identity of the user who later invokes a tool.
>
> - Any server-side state keyed on the MCP session alone is shared by all users of the client bean.
>
> - Server-initiated interactions such as sampling and elicitation arrive on a shared stream and carry no per-user attribution.
>
> Do not treat the MCP session as a user or tenant boundary on either side of the connection.

这是否重要取决于你连接的 MCP 服务器。面对无状态服务器，共享客户端没有问题；面对有状态服务器，如果它使用提供的令牌对每个请求进行授权，并且不在会话上保留对用户有意义的状态，共享客户端也没有问题。在以下情况下，应考虑为每个用户或每个租户使用单独的会话：

- 服务器按身份过滤 `tools/list`、资源或提示词，因为发现只执行一次，此后每个用户看到的都是第一个调用者的视图。

- 服务器在会话上保留对用户有意义的状态，例如工作目录、订阅、分页游标或缓存的上下文。

- 你使用采样或 elicitation，并且需要将这些服务器发起的请求归因到特定用户。

- 服务器按会话进行审计或限流，或者你的部署要求租户之间不共享协议会话。

- 你无法确认第三方服务器如何处理其会话。

> [!quote]- 英文原文
> Whether this matters depends on the MCP server you connect to. A shared client is fine against a stateless server, and against a stateful one that authorizes every request from the supplied token and keeps no user-meaningful state on the session. Consider a separate session per user or per tenant when:
>
> - The server filters `tools/list`, resources, or prompts by identity, since discovery runs once and every user then sees the first caller’s view.
>
> - The server keeps user-meaningful state on the session, such as a working directory, subscriptions, pagination cursors, or cached context.
>
> - You use sampling or elicitation and need those server-initiated requests attributed to a specific user.
>
> - The server audits or rate-limits by session, or your deployment requires that tenants not share a protocol session.
>
> - You cannot verify how a third-party server treats its sessions.

需要为每个用户或每个租户使用单独 MCP 协议会话的应用，必须自行管理该生命周期：为每个主体创建一个传输和客户端，并在该主体的工作完成后关闭它。自动配置的 bean 不适用于这种情况，Spring AI 也不提供按用户划分的客户端池。有关以编程方式构建客户端的方法，请参阅[[MCP Security (Community)#绕过 Spring AI 自动配置（Working Around Spring AI Autoconfiguration）|绕过 Spring AI 自动配置]]。这适用于传统协议：现代连接没有会话，可以通过 `client-scope=CUSTOM` 为每个用户保留一个客户端，参见[[MCP 2026-07-28 Connections#客户端作用域与身份（Client Scope and Identity）|客户端作用域与身份]]。

> [!quote]- 英文原文
> Applications that need a separate MCP protocol session per user or per tenant must manage that lifecycle themselves, creating one transport and client per principal and closing it when that principal’s work completes. The auto-configured beans are not suitable for this, and Spring AI does not provide per-user client pooling. See [[MCP Security (Community)#绕过 Spring AI 自动配置（Working Around Spring AI Autoconfiguration）|Working Around Spring AI Autoconfiguration]] for programmatic client construction. This applies to the legacy protocol: a modern connection has no session and can keep a client for each user with `client-scope=CUSTOM`, see [[MCP 2026-07-28 Connections#客户端作用域与身份（Client Scope and Identity）|Client Scope and Identity]].

### 客户端定制（Client Customization）

自动配置通过回调接口提供了丰富的客户端规格定制能力。这些定制器让你可以配置 MCP 客户端行为的各个方面，从请求超时到事件处理和消息处理。

> [!quote]- 英文原文
> The auto-configuration provides extensive client spec customization capabilities through callback interfaces. These customizers allow you to configure various aspects of the MCP client behavior, from request timeouts to event handling and message processing.

#### 定制类型（Customization Types）

以下定制选项可用：

- **请求配置** — 设置自定义请求超时

- [自定义采样处理器](https://modelcontextprotocol.io/specification/2025-06-18/client/sampling) — 服务器通过客户端请求 LLM 采样（`completions` 或 `generations`）的标准化方式。此流程让客户端可以继续控制对模型的访问、选择和权限，同时使服务器能够利用 AI 能力——无需任何服务器 API 密钥。

- [文件系统（Roots）访问](https://modelcontextprotocol.io/specification/2025-06-18/client/roots) — 客户端向服务器暴露文件系统 `roots` 的标准化方式。Roots 定义了服务器可在文件系统中操作的边界，使服务器能够了解自己可以访问哪些目录和文件。服务器可以向支持该能力的客户端请求 roots 列表，并在列表发生变化时接收通知。

- [Elicitation 处理器](https://modelcontextprotocol.io/specification/2025-06-18/client/elicitation) — 服务器在交互过程中通过客户端向用户请求额外信息的标准化方式。

- **事件处理器** — 客户端用于在某类服务器事件发生时接收通知的处理器：
  - 工具变更通知 — 当可用的服务器工具列表发生变化时。
  - 资源变更通知 — 当可用的服务器资源列表发生变化时。
  - 提示词变更通知 — 当可用的服务器提示词列表发生变化时。
  - [日志处理器](https://modelcontextprotocol.io/specification/2025-06-18/server/utilities/logging) — 服务器向客户端发送结构化日志消息的标准化方式。
  - [进度处理器](https://modelcontextprotocol.io/specification/2025-06-18/basic/utilities/progress) — 服务器向客户端发送结构化进度消息的标准化方式。

> [!quote]- 英文原文
> The following customization options are available:
>
> - **Request Configuration** - Set custom request timeouts
>
> - [Custom Sampling Handlers](https://modelcontextprotocol.io/specification/2025-06-18/client/sampling) - standardized way for servers to request LLM sampling (`completions` or `generations`) from LLMs via clients. This flow allows clients to maintain control over model access, selection, and permissions while enabling servers to leverage AI capabilities — with no server API keys necessary.
>
> - [File system (Roots) Access](https://modelcontextprotocol.io/specification/2025-06-18/client/roots) - standardized way for clients to expose filesystem `roots` to servers. Roots define the boundaries of where servers can operate within the filesystem, allowing them to understand which directories and files they have access to. Servers can request the list of roots from supporting clients and receive notifications when that list changes.
>
> - [Elicitation Handlers](https://modelcontextprotocol.io/specification/2025-06-18/client/elicitation) - standardized way for servers to request additional information from users through the client during interactions.
>
> - **Event Handlers** - client’s handler to be notified when a certain server event occurs:
>   - Tools change notifications - when the list of available server tools changes
>   - Resources change notifications - when the list of available server resources changes.
>   - Prompts change notifications - when the list of available server prompts changes.
>   - [Logging Handlers](https://modelcontextprotocol.io/specification/2025-06-18/server/utilities/logging) - standardized way for servers to send structured log messages to clients.
>   - [Progress Handlers](https://modelcontextprotocol.io/specification/2025-06-18/basic/utilities/progress) - standardized way for servers to send structured progress messages to clients.

客户端可以通过设置最低日志级别来控制日志的详细程度。

> [!quote]- 英文原文
> Clients can control logging verbosity by setting minimum log levels

#### 客户端定制示例（Client Customization Example）

你可以根据应用的需求，为同步客户端实现 `McpClientCustomizer<McpClient.SyncSpec>`，或为异步客户端实现 `McpClientCustomizer<McpClient.AsyncSpec>`。

> [!quote]- 英文原文
> You can implement `McpClientCustomizer<McpClient.SyncSpec>` for synchronous clients or `McpClientCustomizer<McpClient.AsyncSpec>` for asynchronous clients, depending on your application’s needs.

**Sync 选项卡**

```java
@Component
public class CustomMcpSyncClientCustomizer implements McpClientCustomizer<McpClient.SyncSpec> {
    @Override
    public void customize(String serverConfigurationName, McpClient.SyncSpec spec) {

        // Customize the request timeout configuration
        spec.requestTimeout(Duration.ofSeconds(30));

        // Sets the root URIs that this client can access.
        spec.roots(roots);

        // Sets a custom sampling handler for processing message creation requests.
        spec.sampling((CreateMessageRequest messageRequest) -> {
            // Handle sampling
            CreateMessageResult result = ...
            return result;
        });

        // Sets a custom elicitation handler for processing elicitation requests.
        spec.elicitation((ElicitFormRequest request) -> {
          // handle elicitation
          return new ElicitResult(ElicitResult.Action.ACCEPT, Map.of("message", request.message()));
        });

        // Adds a consumer to be notified when progress notifications are received.
        spec.progressConsumer((ProgressNotification progress) -> {
         // Handle progress notifications
        });

        // Adds a consumer to be notified when the available tools change, such as tools
        // being added or removed.
        spec.toolsChangeConsumer((List<McpSchema.Tool> tools) -> {
            // Handle tools change
        });

        // Adds a consumer to be notified when the available resources change, such as resources
        // being added or removed.
        spec.resourcesChangeConsumer((List<McpSchema.Resource> resources) -> {
            // Handle resources change
        });

        // Adds a consumer to be notified when the available prompts change, such as prompts
        // being added or removed.
        spec.promptsChangeConsumer((List<McpSchema.Prompt> prompts) -> {
            // Handle prompts change
        });

        // Adds a consumer to be notified when logging messages are received from the server.
        spec.loggingConsumer((McpSchema.LoggingMessageNotification log) -> {
            // Handle log messages
        });
    }
}
```

**Async 选项卡**

```java
@Component
public class CustomMcpAsyncClientCustomizer implements McpClientCustomizer<McpClient.AsyncSpec> {
    @Override
    public void customize(String serverConfigurationName, McpClient.AsyncSpec spec) {
        // Customize the async client configuration
        spec.requestTimeout(Duration.ofSeconds(30));
    }
}
```

`serverConfigurationName` 参数是应用该定制器的服务器配置的名称，MCP 客户端正是为该配置创建的。

> [!quote]- 英文原文
> The `serverConfigurationName` parameter is the name of the server configuration that the customizer is being applied to and the MCP Client is created for.

MCP 客户端自动配置会自动检测并应用应用上下文中找到的任何定制器。

> [!quote]- 英文原文
> The MCP client auto-configuration automatically detects and applies any customizers found in the application context.

## MCP 客户端注解（MCP Client Annotations）

MCP 客户端 Boot Starter 会自动检测并注册用于处理各种 MCP 客户端操作的注解方法：

- **@McpLogging** — 处理来自 MCP 服务器的日志消息通知

- **@McpSampling** — 处理来自 MCP 服务器用于 LLM 补全的采样请求

- **@McpElicitation** — 处理用于向用户收集额外信息的 elicitation 请求

- **@McpProgress** — 处理长时间运行操作的进度通知

- **@McpToolListChanged** — 处理服务器工具列表变化时的通知

- **@McpResourceListChanged** — 处理服务器资源列表变化时的通知

- **@McpPromptListChanged** — 处理服务器提示词列表变化时的通知

> [!quote]- 英文原文
> The MCP Client Boot Starter automatically detects and registers annotated methods for handling various MCP client operations:
>
> - **@McpLogging** - Handles logging message notifications from MCP servers
>
> - **@McpSampling** - Handles sampling requests from MCP servers for LLM completions
>
> - **@McpElicitation** - Handles elicitation requests to gather additional information from users
>
> - **@McpProgress** - Handles progress notifications for long-running operations
>
> - **@McpToolListChanged** - Handles notifications when the server’s tool list changes
>
> - **@McpResourceListChanged** - Handles notifications when the server’s resource list changes
>
> - **@McpPromptListChanged** - Handles notifications when the server’s prompt list changes

用法示例：

> [!quote]- 英文原文
> Example usage:

```java
@Component
public class McpClientHandlers {

    @McpLogging(clients = "server1")
    public void handleLoggingMessage(LoggingMessageNotification notification) {
        System.out.println("Received log: " + notification.level() +
                          " - " + notification.data());
    }

    @McpSampling(clients = "server1")
    public CreateMessageResult handleSamplingRequest(CreateMessageRequest request) {
        // Process the request and generate a response
        String response = generateLLMResponse(request);

        return CreateMessageResult.builder(Role.ASSISTANT, response, "gpt-5.4-mini")
            .build();
    }

    @McpProgress(clients = "server1")
    public void handleProgressNotification(ProgressNotification notification) {
        double percentage = notification.progress() * 100;
        System.out.println(String.format("Progress: %.2f%% - %s",
            percentage, notification.message()));
    }

    @McpToolListChanged(clients = "server1")
    public void handleToolListChanged(List<McpSchema.Tool> updatedTools) {
        System.out.println("Tool list updated: " + updatedTools.size() + " tools available");
        // Update local tool registry
        toolRegistry.updateTools(updatedTools);
    }
}
```

这些注解同时支持同步和异步实现，并可以通过 `clients` 参数针对特定客户端进行配置：

> [!quote]- 英文原文
> The annotations support both synchronous and asynchronous implementations, and can be configured for specific clients using the `clients` parameter:

```java
@McpLogging(clients = "server1")
public void handleServer1Logs(LoggingMessageNotification notification) {
    // Handle logs from specific server
    logToFile("server1.log", notification);
}

@McpSampling(clients = "server1")
public Mono<CreateMessageResult> handleAsyncSampling(CreateMessageRequest request) {
    return Mono.fromCallable(() -> {
        String response = generateLLMResponse(request);
        return CreateMessageResult.builder(Role.ASSISTANT, response, "gpt-5.4-mini")
            .build();
    }).subscribeOn(Schedulers.boundedElastic());
}
```

有关所有可用注解及其用法模式的详细信息，请参阅 [[Client Annotations|MCP 客户端注解]]文档。

> [!quote]- 英文原文
> For detailed information about all available annotations and their usage patterns, see the [[Client Annotations|MCP Client Annotations]] documentation.

## 用法示例（Usage Example）

将相应的 starter 依赖添加到项目中，并在 `application.properties` 或 `application.yml` 中配置客户端：

> [!quote]- 英文原文
> Add the appropriate starter dependency to your project and configure the client in `application.properties` or `application.yml`:

```yaml
spring:
  ai:
    mcp:
      client:
        enabled: true
        name: my-mcp-client
        version: 1.0.0
        request-timeout: 30s
        type: SYNC  # or ASYNC for reactive applications
        root-change-notification: false
        streamable-http:
          connections:
            server1:
              url: http://localhost:8080
            server2:
              url: http://otherserver:8081
              endpoint: /mcp
        stdio:
          connections:
            server3:
              command: /path/to/server
              args:
                - --port=8080
                - --mode=production
              env:
                API_KEY: your-api-key
                DEBUG: "true"
```

MCP 客户端 bean 将被自动配置，并可供注入：

> [!quote]- 英文原文
> The MCP client beans will be automatically configured and available for injection:

```java
@Autowired
private List<McpSyncClient> mcpSyncClients;  // For sync client

// OR

@Autowired
private List<McpAsyncClient> mcpAsyncClients;  // For async client
```

当工具回调启用时（默认行为），所有 MCP 客户端注册的 MCP 工具会作为一个 `ToolCallbackProvider` 实例提供：

> [!quote]- 英文原文
> When tool callbacks are enabled (the default behavior), the registered MCP Tools with all MCP clients are provided as a `ToolCallbackProvider` instance:

```java
@Autowired
private SyncMcpToolCallbackProvider toolCallbackProvider;
ToolCallback[] toolCallbacks = toolCallbackProvider.getToolCallbacks();
```

## 示例应用（Example Applications）

- [Brave Web 搜索聊天机器人](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/web-search/brave-chatbot) — 一个使用 Model Context Protocol 与 Web 搜索服务器交互的聊天机器人。

- [默认 MCP 客户端 Starter](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/client-starter/starter-default-client) — 使用默认 `spring-ai-starter-mcp-client` MCP 客户端 Boot Starter 的简单示例。

- [WebFlux MCP 客户端 Starter](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/client-starter/starter-webflux-client) — 使用 `spring-ai-starter-mcp-client-webflux` MCP 客户端 Boot Starter 的简单示例。

- [现代 MCP 客户端](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/modern-migration/modern-client-from-legacy) — 一个采用现代连接的同步客户端：客户端作用域、接收 `ToolContext` 的带注解 elicitation 和进度处理器、列表变更处理器，以及一个与传统连接并存的现代连接。

- [异步现代 MCP 客户端](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/modern-migration/modern-client-async) — 相同的客户端，配置 `spring.ai.mcp.client.type=ASYNC`：响应式处理器、调用方身份以及响应式变更通知。

- [迁移到现代协议](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/modern-migration) — 同一个工单应用在传统协议和现代协议下分别作为服务器和客户端的实现，以及每次迁移中的变化。

> [!quote]- 英文原文
> - [Brave Web Search Chatbot](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/web-search/brave-chatbot) - A chatbot that uses the Model Context Protocol to interact with a web search server.
>
> - [Default MCP Client Starter](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/client-starter/starter-default-client) - A simple example of using the default `spring-ai-starter-mcp-client` MCP Client Boot Starter.
>
> - [WebFlux MCP Client Starter](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/client-starter/starter-webflux-client) - A simple example of using the `spring-ai-starter-mcp-client-webflux` MCP Client Boot Starter.
>
> - [Modern MCP Client](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/modern-migration/modern-client-from-legacy) - A synchronous client with modern connections: client scopes, annotated elicitation and progress handlers that take the `ToolContext`, list-changed handlers, and a legacy connection next to a modern one.
>
> - [Asynchronous Modern MCP Client](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/modern-migration/modern-client-async) - The same client with `spring.ai.mcp.client.type=ASYNC`: reactive handlers, the caller identity and reactive change notifications.
>
> - [Migrating to the Modern Protocol](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/modern-migration) - The same ticket application on the legacy and the modern protocol, as servers and clients, with what changes in each migration.

## 其他资源（Additional Resources）

- [Spring AI 文档](https://docs.spring.io/spring-ai/reference/)

- [Model Context Protocol 规范](https://modelcontextprotocol.io/specification/latest)

- [Spring Boot 自动配置](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.developing-auto-configuration)

> [!quote]- 英文原文
> - [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
>
> - [Model Context Protocol Specification](https://modelcontextprotocol.io/specification/latest)
>
> - [Spring Boot Auto-configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.developing-auto-configuration)

## 本节内容（In This Section）

- [[Client Transports|客户端传输]]

- [[MCP 2026-07-28 Connections|MCP 2026-07-28 连接]]

- [[MCP Tool Callbacks|MCP 工具回调]]

> [!quote]- 英文原文
> - [[Client Transports]]
>
> - [[MCP 2026-07-28 Connections]]
>
> - [[MCP Tool Callbacks]]

**来源**：[MCP 客户端 Boot Starter](https://docs.spring.io/spring-ai/reference/mcp/client/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
