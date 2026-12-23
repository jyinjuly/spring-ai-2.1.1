---
title: MCP 服务器 Boot Starter
source: https://docs.spring.io/spring-ai/reference/mcp/server/index.html
source_title: MCP Server Boot Starter
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 服务器 Boot Starter（MCP Server Boot Starter）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Model Context Protocol（MCP）服务器](https://modelcontextprotocol.io/docs/learn/server-concepts)是通过标准化协议接口向 AI 应用公开特定能力的程序。每个服务器都针对某个特定领域提供专注的功能。

> [!quote]- 英文原文
> [Model Context Protocol (MCP) Servers](https://modelcontextprotocol.io/docs/learn/server-concepts) are programs that expose specific capabilities to AI applications through standardized protocol interfaces. Each server provides focused functionality for a particular domain.

Spring AI MCP 服务器 Boot Starter 为在 Spring Boot 应用中搭建 [MCP 服务器](https://modelcontextprotocol.io/docs/learn/server-concepts)提供自动配置。它们让 MCP 服务器能力与 Spring Boot 的自动配置系统无缝集成。

> [!quote]- 英文原文
> The Spring AI MCP Server Boot Starters provide auto-configuration for setting up [MCP Servers](https://modelcontextprotocol.io/docs/learn/server-concepts) in Spring Boot applications. They enable seamless integration of MCP server capabilities with Spring Boot’s auto-configuration system.

MCP 服务器 Boot Starter 提供以下能力：

- 自动配置 MCP 服务器组件，包括工具、资源和提示词

- 支持不同的 MCP 协议版本，包括 STDIO、SSE、Streamable-HTTP、无状态以及 2026-07-28 服务器

- 同时支持同步和异步运行模式

- 多种传输层选项

- 灵活的工具、资源和提示词定义方式

- 变更通知能力

- [[Server Annotations|基于注解的服务器开发]]，可自动扫描并注册 bean

> [!quote]- 英文原文
> The MCP Server Boot Starters offer:
>
> - Automatic configuration of MCP server components, including tools, resources, and prompts
>
> - Support for different MCP protocol versions, including STDIO, SSE, Streamable-HTTP, stateless and 2026-07-28 servers
>
> - Support for both synchronous and asynchronous operation modes
>
> - Multiple transport layer options
>
> - Flexible tool, resource, and prompt specification
>
> - Change notification capabilities
>
> - [[Server Annotations|Annotation-based server development]] with automatic bean scanning and registration

> [!warning] 注意
> 基于 HTTP 的服务器传输（SSE、Streamable-HTTP 和无状态）默认会暴露一个未经认证的 JSON-RPC 端点。starter 本身不应用任何认证或授权，因此任何能够访问该端点的客户端都可以列出并调用所有已注册的工具、资源和提示词。你必须为 MCP 服务器设置安全边界，即使它只监听 localhost。在本地浏览器中打开的网页可以通过跨源请求和 DNS 重绑定访问 localhost 服务器。详情请参阅[[MCP Server#保护 MCP 服务器（Securing the MCP Server）|保护 MCP 服务器]]。
>
> 这不适用于 `STDIO` 传输，它无法通过网络访问：客户端将服务器作为子进程启动，并通过标准输入和输出与其交换消息。

> [!quote]- 英文原文
> The HTTP-based server transports (SSE, Streamable-HTTP, and Stateless) expose an unauthenticated JSON-RPC endpoint by default. The starters do not apply any authentication or authorization on their own, so any client that can reach the endpoint can list and invoke every registered tool, resource, and prompt. You must place a security boundary in front of an MCP server, even one that only listens on localhost. A web page opened in a local browser can reach a localhost server through cross-origin requests and DNS rebinding. See [[MCP Server#保护 MCP 服务器（Securing the MCP Server）|Securing the MCP Server]] for details.
>
> This does not apply to the `STDIO` transport, which is not network-accessible: the client starts the server as a child process and exchanges messages with it over standard input and output.

## MCP 服务器 Boot Starter（MCP Server Boot Starters）

MCP 服务器支持多种协议和传输机制。请使用专用的 starter 和正确的 `spring.ai.mcp.server.protocol` 属性来配置你的服务器：

> [!quote]- 英文原文
> MCP Servers support multiple protocol and transport mechanisms. Use the dedicated starter and the correct `spring.ai.mcp.server.protocol` property to configure your server:

### STDIO（STDIO）

| 服务器类型 | 依赖项 | 属性 |
| --- | --- | --- |
| [[STDIO and SSE]] | `spring-ai-starter-mcp-server` | `spring.ai.mcp.server.stdio=true` |
| [[MCP 2026-07-28 Servers#STDIO 服务器（STDIO Server）\|STDIO 服务器]] | `spring-ai-starter-mcp-server` | `spring.ai.mcp.server.stdio=true` 和 `spring.ai.mcp.server.protocol=MODERN` |

> [!quote]- 英文原文
> | Server Type | Dependency | Property |
> | --- | --- | --- |
> | [[STDIO and SSE]] | `spring-ai-starter-mcp-server` | `spring.ai.mcp.server.stdio=true` |
> | [[MCP 2026-07-28 Servers#STDIO 服务器（STDIO Server）\|STDIO Server]] | `spring-ai-starter-mcp-server` | `spring.ai.mcp.server.stdio=true` and `spring.ai.mcp.server.protocol=MODERN` |

### WebMVC（WebMVC）

| 服务器类型 | 依赖项 | 属性 |
| --- | --- | --- |
| [[STDIO and SSE#SSE WebMVC 服务器（SSE WebMVC Server）\|SSE WebMVC 服务器]]（自 2.0.0 起已弃用，请改用 STREAMABLE） | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=SSE` |
| [[Streamable HTTP#Streamable-HTTP WebMVC 服务器（Streamable-HTTP WebMVC Server）\|Streamable-HTTP WebMVC 服务器]] | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=STREAMABLE` |
| [[Stateless Streamable HTTP#无状态 WebMVC 服务器（Stateless WebMVC Server）\|无状态 WebMVC 服务器]] | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=STATELESS` |
| [[MCP 2026-07-28 Servers#WebMVC 服务器（WebMVC Server）\|WebMVC 服务器]] | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=MODERN` |

> [!quote]- 英文原文
> | Server Type | Dependency | Property |
> | --- | --- | --- |
> | [[STDIO and SSE#SSE WebMVC 服务器（SSE WebMVC Server）\|SSE WebMVC Server]] (deprecated since 2.0.0, use STREAMABLE instead) | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=SSE` |
> | [[Streamable HTTP#Streamable-HTTP WebMVC 服务器（Streamable-HTTP WebMVC Server）\|Streamable-HTTP WebMVC Server]] | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=STREAMABLE` |
> | [[Stateless Streamable HTTP#无状态 WebMVC 服务器（Stateless WebMVC Server）\|Stateless WebMVC Server]] | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=STATELESS` |
> | [[MCP 2026-07-28 Servers#WebMVC 服务器（WebMVC Server）\|WebMVC Server]] | `spring-ai-starter-mcp-server-webmvc` | `spring.ai.mcp.server.protocol=MODERN` |

### WebFlux 响应式（WebFlux (Reactive)）

| 服务器类型 | 依赖项 | 属性 |
| --- | --- | --- |
| [[STDIO and SSE#SSE WebFlux 服务器（SSE WebFlux Server）\|SSE WebFlux 服务器]]（自 2.0.0 起已弃用，请改用 STREAMABLE） | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=SSE` |
| [[Streamable HTTP#Streamable-HTTP WebFlux 服务器（Streamable-HTTP WebFlux Server）\|Streamable-HTTP WebFlux 服务器]] | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=STREAMABLE` |
| [[Stateless Streamable HTTP#无状态 WebFlux 服务器（Stateless WebFlux Server）\|无状态 WebFlux 服务器]] | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=STATELESS` |
| [[MCP 2026-07-28 Servers#WebFlux 服务器（WebFlux Server）\|WebFlux 服务器]] | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=MODERN` |

> [!quote]- 英文原文
> | Server Type | Dependency | Property |
> | --- | --- | --- |
> | [[STDIO and SSE#SSE WebFlux 服务器（SSE WebFlux Server）\|SSE WebFlux Server]] (deprecated since 2.0.0, use STREAMABLE instead) | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=SSE` |
> | [[Streamable HTTP#Streamable-HTTP WebFlux 服务器（Streamable-HTTP WebFlux Server）\|Streamable-HTTP WebFlux Server]] | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=STREAMABLE` |
> | [[Stateless Streamable HTTP#无状态 WebFlux 服务器（Stateless WebFlux Server）\|Stateless WebFlux Server]] | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=STATELESS` |
> | [[MCP 2026-07-28 Servers#WebFlux 服务器（WebFlux Server）\|WebFlux Server]] | `spring-ai-starter-mcp-server-webflux` | `spring.ai.mcp.server.protocol=MODERN` |

## 服务器能力（Server Capabilities）

根据服务器和传输类型的不同，MCP 服务器可以支持多种能力，例如：

- **工具** - 允许服务器公开可被语言模型调用的工具

- **资源** - 为服务器向客户端公开资源提供标准化的方式

- **提示词** - 为服务器向客户端公开提示词模板提供标准化的方式

- **实用功能/补全** - 为服务器就提示词和资源 URI 提供参数自动补全建议的标准方式

- **实用功能/日志** - 为服务器向客户端发送结构化日志消息提供标准方式

- **实用功能/进度** - 通过通知消息为长时间运行的操作提供可选的进度跟踪

- **实用功能/Ping** - 服务器报告自身状态的可选健康检查机制

> [!quote]- 英文原文
> Depending on the server and transport types, MCP Servers can support various capabilities, such as:
>
> - **Tools** - Allows servers to expose tools that can be invoked by language models
>
> - **Resources** - Provides a standardized way for servers to expose resources to clients
>
> - **Prompts** - Provides a standardized way for servers to expose prompt templates to clients
>
> - **Utility/Completions** - Provides a standardized way for servers to offer argument autocompletion suggestions for prompts and resource URIs
>
> - **Utility/Logging** - Provides a standardized way for servers to send structured log messages to clients
>
> - **Utility/Progress** - Optional progress tracking for long-running operations through notification messages
>
> - **Utility/Ping** - Optional health check mechanism for the server to report its status

所有能力默认启用。禁用某项能力后，服务器将不会注册和向客户端公开相应的功能。

> [!quote]- 英文原文
> All capabilities are enabled by default. Disabling a capability will prevent the server from registering and exposing the corresponding features to clients.

## 服务器协议（Server Protocols）

MCP 提供了多种协议类型，包括：

- [[STDIO and SSE|STDIO]] - 客户端将服务器作为子进程启动，并通过标准输入和标准输出与其通信。要启用 `STDIO`，请设置 `spring.ai.mcp.server.stdio=true`。

- [[STDIO and SSE#SSE WebMVC 服务器（SSE WebMVC Server）|SSE]]（自 2.0.0 起已弃用） - 用于实时更新的服务器发送事件协议。服务器作为独立进程运行，可以处理多个客户端连接。要启用它，请设置 `spring.ai.mcp.server.protocol=SSE`。

- [[Streamable HTTP|Streamable-HTTP]] - [Streamable HTTP 传输](https://modelcontextprotocol.io/specification/2025-06-18/basic/transports#streamable-http)允许 MCP 服务器作为独立进程运行，通过 HTTP POST 和 GET 请求处理多个客户端连接，并可选用服务器发送事件（SSE）流式传输来发送多条服务器消息。它取代了 SSE 传输。要启用 `STREAMABLE` 协议，请设置 `spring.ai.mcp.server.protocol=STREAMABLE`。

- [[Stateless Streamable HTTP|Stateless]] - 无状态 MCP 服务器专为简化部署而设计，请求之间不维护会话状态。它们非常适合微服务架构和云原生部署。要启用 `STATELESS` 协议，请设置 `spring.ai.mcp.server.protocol=STATELESS`。

- [[MCP 2026-07-28 Servers|MCP 2026-07-28]] - 规范的 2026-07-28 修订版没有 `initialize` 握手，也没有会话，因此任何服务器实例都可以响应任何请求。要启用它，请设置 `spring.ai.mcp.server.protocol=MODERN`。它适用于 WebMVC、WebFlux 和 STDIO。

> [!quote]- 英文原文
> MCP provides several protocol types including:
>
> - [[STDIO and SSE|STDIO]] - The client starts the server as a child process and communicates with it over standard input and standard output. To enable `STDIO`, set `spring.ai.mcp.server.stdio=true`.
>
> - [[STDIO and SSE#SSE WebMVC 服务器（SSE WebMVC Server）|SSE]] (deprecated since 2.0.0) - Server-sent events protocol for real-time updates. The server operates as an independent process that can handle multiple client connections. To enable it, set `spring.ai.mcp.server.protocol=SSE`.
>
> - [[Streamable HTTP|Streamable-HTTP]] - The [Streamable HTTP transport](https://modelcontextprotocol.io/specification/2025-06-18/basic/transports#streamable-http) allows MCP servers to operate as independent processes that can handle multiple client connections using HTTP POST and GET requests, with optional Server-Sent Events (SSE) streaming for multiple server messages. It replaces the SSE transport. To enable the `STREAMABLE` protocol, set `spring.ai.mcp.server.protocol=STREAMABLE`.
>
> - [[Stateless Streamable HTTP|Stateless]] - Stateless MCP servers are designed for simplified deployments where session state is not maintained between requests. They are ideal for microservices architectures and cloud-native deployments. To enable the `STATELESS` protocol, set `spring.ai.mcp.server.protocol=STATELESS`.
>
> - [[MCP 2026-07-28 Servers|MCP 2026-07-28]] - The 2026-07-28 revision of the specification has no `initialize` handshake and no session, so any server instance can answer any request. To enable it, set `spring.ai.mcp.server.protocol=MODERN`. It is available for WebMVC, WebFlux and STDIO.

`STREAMABLE` 是有会话的 WebMVC 或 WebFlux 服务器推荐使用的协议：请显式设置 `spring.ai.mcp.server.protocol=STREAMABLE`。如果不设置 `protocol` 属性，WebMVC 或 WebFlux 服务器将使用已弃用的 `SSE` 协议。要在 2026-07-28 服务器和其他服务器之间做出选择，请参阅[[Model Context Protocol#现代版还是旧版？（Modern or Legacy?）|现代版还是传统版？]]。

> [!quote]- 英文原文
> `STREAMABLE` is the recommended protocol for a WebMVC or WebFlux server with sessions: set `spring.ai.mcp.server.protocol=STREAMABLE` explicitly. Without the `protocol` property, a WebMVC or WebFlux server uses the deprecated `SSE` protocol. See [[Model Context Protocol#现代版还是旧版？（Modern or Legacy?）|Modern or Legacy?]] to choose between the 2026-07-28 server and the others.

## 保护 MCP 服务器（Securing the MCP Server）

MCP 服务器传输有意不涉及认证：自动配置会接入端点，但不会强制执行认证或授权。与任何其他 Spring Web 端点一样，保护基于 HTTP 的 MCP 服务器（SSE、Streamable-HTTP 或 Stateless）是你需要在其前面添加的专用安全层的职责——传输本身并不提供这一能力。安全库的例子包括 Spring Security 和 [[MCP Security (Community)|MCP Security]]，后者是一个在 Spring AI 之外维护的社区项目。

> [!quote]- 英文原文
> The MCP server transports are intentionally authentication-agnostic: the auto-configuration wires up the endpoint but does not enforce authentication or authorization. As with any other Spring web endpoint, securing an HTTP-based MCP server (SSE, Streamable-HTTP, or Stateless) is the responsibility of a dedicated security layer that you add in front of it — it is not provided by the transport. Examples of security libraries are Spring Security and [[MCP Security (Community)|MCP Security]], a community project maintained outside Spring AI.

> [!important] 重要
> 在默认配置下，MCP 端点（默认为 `POST /mcp`）接受所有请求，任何可访问网络的客户端都能在没有凭据的情况下枚举并调用你已注册的工具、资源和提示词。请把注册工具、资源或提示词视为决定将其公开，并且即使端点只监听 localhost 也要保护它。

> [!quote]- 英文原文
> With the default configuration the MCP endpoint (`POST /mcp` by default) accepts all requests, allowing any network-accessible client to enumerate and invoke your registered tools, resources, and prompts without credentials. Treat the registration of a tool, resource, or prompt as a decision to expose it, and secure the endpoint even if it only listens on localhost.

这些传输默认也不会校验传入请求的 `Origin` 请求头。MCP 规范要求服务器对其进行校验，以防止 DNS 重绑定攻击，即恶意网页利用浏览器向 localhost 或私有网络上的 MCP 服务器发送请求。请使用会校验 `Origin` 的安全层或反向代理，例如默认只允许本地来源的 MCP Security。或者，也可以通过构建器的 `securityValidator(…)` 方法，用 `DefaultServerTransportSecurityValidator` 配置自己的传输 bean，它会替换自动配置的传输。

> [!quote]- 英文原文
> The transports do not validate the `Origin` header of incoming requests by default either. The MCP specification requires servers to validate it to prevent DNS rebinding attacks, in which a malicious web page uses the browser to send requests to an MCP server on localhost or on a private network. Use a security layer or a reverse proxy that validates `Origin`, such as MCP Security, which allows only local origins by default. Alternatively, define your own transport bean configured with a `DefaultServerTransportSecurityValidator` through the builder’s `securityValidator(…)` method, which replaces the auto-configured transport.

## 同步/异步服务器 API 选项（Sync/Async Server API Options）

MCP 服务器 API 同时支持命令式（即同步）和响应式（例如异步）编程模型。

> [!quote]- 英文原文
> The MCP Server API supports imperative (i.e. synchronous) and reactive (e.g. asynchronous) programming models.

- **同步服务器** - 默认的服务器类型，使用 `McpSyncServer` 实现。它专为应用中简单的请求-响应模式而设计。要启用此服务器类型，请在配置中设置 `spring.ai.mcp.server.type=SYNC`。启用后，它会自动处理同步工具规格的配置。

> [!quote]- 英文原文
> - **Synchronous Server** - The default server type implemented using `McpSyncServer`. It is designed for straightforward request-response patterns in your applications. To enable this server type, set `spring.ai.mcp.server.type=SYNC` in your configuration. When activated, it automatically handles the configuration of synchronous tool specifications.

**注意：** SYNC 服务器只会注册同步的 MCP 注解方法。异步方法将被忽略。

> [!quote]- 英文原文
> **NOTE:** The SYNC server will register only synchronous MCP annotated methods. Asynchronous methods will be ignored.

- **异步服务器** - 异步服务器实现使用 `McpAsyncServer`，并针对非阻塞操作进行了优化。要启用此服务器类型，请使用 `spring.ai.mcp.server.type=ASYNC` 配置应用。此服务器类型会自动设置内置 Project Reactor 支持的异步工具规格。

> [!quote]- 英文原文
> - **Asynchronous Server** - The asynchronous server implementation uses `McpAsyncServer` and is optimized for non-blocking operations. To enable this server type, configure your application with `spring.ai.mcp.server.type=ASYNC`. This server type automatically sets up asynchronous tool specifications with built-in Project Reactor support.

**注意：** ASYNC 服务器只会注册异步的 MCP 注解方法。同步方法将被忽略。

> [!quote]- 英文原文
> **NOTE:** The ASYNC server will register only asynchronous MCP annotated methods. Synchronous methods will be ignored.

## MCP 服务器注解（MCP Server Annotations）

MCP 服务器 Boot Starter 全面支持基于注解的服务器开发，让你可以使用声明式 Java 注解来创建 MCP 服务器，而无需手动配置。

> [!quote]- 英文原文
> The MCP Server Boot Starters provide comprehensive support for annotation-based server development, allowing you to create MCP servers using declarative Java annotations instead of manual configuration.

### 关键注解（Key Annotations）

- **[[Server Annotations#@McpTool 注解（@McpTool）|@McpTool]]** - 将方法标记为 MCP 工具，并自动生成 JSON schema

- **[[Server Annotations#@McpResource 注解（@McpResource）|@McpResource]]** - 通过 URI 模板提供对资源的访问

- **[[Server Annotations#@McpPrompt 注解（@McpPrompt）|@McpPrompt]]** - 为 AI 交互生成提示词消息

- **[[Server Annotations#@McpComplete 注解（@McpComplete）|@McpComplete]]** - 为提示词提供自动补全功能

> [!quote]- 英文原文
> - **[[Server Annotations#@McpTool 注解（@McpTool）|@McpTool]]** - Mark methods as MCP tools with automatic JSON schema generation
>
> - **[[Server Annotations#@McpResource 注解（@McpResource）|@McpResource]]** - Provide access to resources via URI templates
>
> - **[[Server Annotations#@McpPrompt 注解（@McpPrompt）|@McpPrompt]]** - Generate prompt messages for AI interactions
>
> - **[[Server Annotations#@McpComplete 注解（@McpComplete）|@McpComplete]]** - Provide auto-completion functionality for prompts

### 特殊参数（Special Parameters）

注解系统支持提供额外上下文的[[Special Parameters|特殊参数类型]]：

- **`McpMeta`** - 访问 MCP 请求中的元数据

- **`@McpProgressToken`** - 接收长时间运行操作的进度令牌

- **`McpSyncServerExchange`/`McpAsyncServerExchange`** - 用于高级操作的完整服务器上下文

- **`McpTransportContext`** - 用于无状态操作的轻量级上下文

- **`CallToolRequest`** - 支持灵活工具的动态 schema

> [!quote]- 英文原文
> The annotation system supports [[Special Parameters|special parameter types]] that provide additional context:
>
> - **`McpMeta`** - Access metadata from MCP requests
>
> - **`@McpProgressToken`** - Receive progress tokens for long-running operations
>
> - **`McpSyncServerExchange`/`McpAsyncServerExchange`** - Full server context for advanced operations
>
> - **`McpTransportContext`** - Lightweight context for stateless operations
>
> - **`CallToolRequest`** - Dynamic schema support for flexible tools

### 简单示例（Simple Example）

```java
@Component
public class CalculatorTools {

    @McpTool(name = "add", description = "Add two numbers together")
    public int add(
            @McpToolParam(description = "First number", required = true) int a,
            @McpToolParam(description = "Second number", required = true) int b) {
        return a + b;
    }

    @McpResource(uri = "config://{key}", name = "Configuration")
    public String getConfig(String key) {
        return configData.get(key);
    }
}
```

### 向 McpTransportContext 添加数据（Adding data to McpTransportContext）

默认情况下，`McpTransportContext` 是空的（`McpTransportContext.EMPTY`）。这是有意为之，目的是让 MCP 服务器与传输保持无关。

> [!quote]- 英文原文
> By default, the `McpTransportContext` is empty (`McpTransportContext.EMPTY`). This is by design, to keep the MCP server transport-agnostic.

如果你需要工具中包含特定于传输的元数据（例如 HTTP 请求头、远程主机等），请通过[[MCP Server#自定义服务器和传输（Customizing the Server and the Transport）|传输定制器]]，在你的传输提供者上配置 `TransportContextExtractor`。

> [!quote]- 英文原文
> If you need transport-specific metadata (for example, HTTP headers, remote host, etc) in your tools, configure a `TransportContextExtractor` on your transport provider, with a [[MCP Server#自定义服务器和传输（Customizing the Server and the Transport）|transport customizer]].

对于 WebMVC：

> [!quote]- 英文原文
> For WebMVC:

```java
@Bean
public McpServerCustomizer<WebMvcStreamableServerTransportProvider.Builder> transportCustomizer() {
    return builder -> builder.contextExtractor(serverRequest -> {
        String authorization = serverRequest.headers().firstHeader("Authorization");
        if (authorization == null) {
            return McpTransportContext.EMPTY;
        }
        return McpTransportContext.create(Map.of("authorization", authorization));
    });
}
```

对于 WebFlux（响应式）：

> [!quote]- 英文原文
> For WebFlux (reactive):

```java
@Bean
public McpServerCustomizer<WebFluxStreamableServerTransportProvider.Builder> transportCustomizer() {
    return builder -> builder.contextExtractor(serverRequest -> {
        String authorization = serverRequest.headers().firstHeader("Authorization");
        if (authorization == null) {
            return McpTransportContext.EMPTY;
        }
        return McpTransportContext.create(Map.of("authorization", authorization));
    });
}
```

配置完成后，即可在工具中通过 `McpSyncRequestContext`（或 `McpAsyncRequestContext`）访问该上下文。

> [!quote]- 英文原文
> Once configured, access the context via `McpSyncRequestContext` (or `McpAsyncRequestContext`) in your tool.

```java
@McpTool
public String accessProtectedResource(McpSyncRequestContext requestContext) {
    McpTransportContext context = requestContext.transportContext();
    String authorization = (String) context.get("authorization");

    return "Successfully accessed protected resource.";
}
```

### 自动配置（Auto-Configuration）

借助 Spring Boot 自动配置，带注解的 bean 会被自动检测并注册：

> [!quote]- 英文原文
> With Spring Boot auto-configuration, annotated beans are automatically detected and registered:

```java
@SpringBootApplication
public class McpServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
    }
}
```

自动配置将会：

1. 扫描带有 MCP 注解的 bean

2. 创建相应的规格

3. 将它们注册到 MCP 服务器

4. 根据配置处理同步和异步实现

> [!quote]- 英文原文
> The auto-configuration will:
>
> 1. Scan for beans with MCP annotations
>
> 2. Create appropriate specifications
>
> 3. Register them with the MCP server
>
> 4. Handle both sync and async implementations based on configuration

### 配置属性（Configuration Properties）

配置服务器注解扫描器：

> [!quote]- 英文原文
> Configure the server annotation scanner:

```yaml
spring:
  ai:
    mcp:
      server:
        type: SYNC  # or ASYNC
        annotation-scanner:
          enabled: true
```

### 其他资源（Additional Resources）

- [[Server Annotations|服务器注解参考]] - 服务器注解的完整指南

- [[Special Parameters|特殊参数]] - 高级参数注入

- [[Examples|示例]] - 全面的示例和用例

> [!quote]- 英文原文
> - [[Server Annotations|Server Annotations Reference]] - Complete guide to server annotations
>
> - [[Special Parameters]] - Advanced parameter injection
>
> - [[Examples]] - Comprehensive examples and use cases

## 自定义服务器和传输（Customizing the Server and the Transport）

通过在构建之前声明一个或多个定制器 bean，可以自定义自动配置的服务器和 HTTP 传输构建器。所有与某个构建器匹配的定制器 bean 都会被应用，并按 `@Order` 或 `Ordered` 排序。

> [!quote]- 英文原文
> The auto-configured server and HTTP transport builders can be customized before they are built, by declaring one or more customizer beans. All customizer beans that match a builder are applied, ordered by `@Order` or `Ordered`.

服务器和传输构建器通过 `McpServerCustomizer<B>` 进行定制，其中 `B` 是构建器类型。类型参数必须完全匹配，例如应使用 `SyncSpecification<?>` 而不是 `StreamableSyncSpecification`，否则定制器不会生效：

> [!quote]- 英文原文
> Server and transport builders are customized with `McpServerCustomizer<B>`, where `B` is the builder type. The type argument must match exactly, for example `SyncSpecification<?>` rather than `StreamableSyncSpecification`, otherwise the customizer is not applied:

| 组件 | 定制器 |
| --- | --- |
| 同步服务器 | `McpServerCustomizer<McpServer.SyncSpecification<?>>` |
| 异步服务器 | `McpServerCustomizer<McpServer.AsyncSpecification<?>>` |
| 无状态同步服务器 | `McpServerCustomizer<McpServer.StatelessSyncSpecification>` |
| 无状态异步服务器 | `McpServerCustomizer<McpServer.StatelessAsyncSpecification>` |
| 现代服务器 | `McpServerCustomizer<io.modelcontextprotocol.modern.server.McpServer.Builder>` |
| 现代 WebMVC 传输 | `McpServerCustomizer<WebMvcModernServerTransport.Builder>` |
| 现代 WebFlux 传输 | `McpServerCustomizer<WebFluxMcpTransport.Builder>` |
| Streamable-HTTP WebMVC 传输 | `McpServerCustomizer<WebMvcStreamableServerTransportProvider.Builder>` |
| Streamable-HTTP WebFlux 传输 | `McpServerCustomizer<WebFluxStreamableServerTransportProvider.Builder>` |
| 无状态 WebMVC 传输 | `McpServerCustomizer<WebMvcStatelessServerTransport.Builder>` |
| 无状态 WebFlux 传输 | `McpServerCustomizer<WebFluxStatelessServerTransport.Builder>` |
| SSE WebMVC 传输 | `McpServerCustomizer<WebMvcSseServerTransportProvider.Builder>` |
| SSE WebFlux 传输 | `McpServerCustomizer<WebFluxSseServerTransportProvider.Builder>` |

> [!quote]- 英文原文
> | Component | Customizer |
> | --- | --- |
> | Sync server | `McpServerCustomizer<McpServer.SyncSpecification<?>>` |
> | Async server | `McpServerCustomizer<McpServer.AsyncSpecification<?>>` |
> | Stateless sync server | `McpServerCustomizer<McpServer.StatelessSyncSpecification>` |
> | Stateless async server | `McpServerCustomizer<McpServer.StatelessAsyncSpecification>` |
> | Modern server | `McpServerCustomizer<io.modelcontextprotocol.modern.server.McpServer.Builder>` |
> | Modern WebMVC transport | `McpServerCustomizer<WebMvcModernServerTransport.Builder>` |
> | Modern WebFlux transport | `McpServerCustomizer<WebFluxMcpTransport.Builder>` |
> | Streamable-HTTP WebMVC transport | `McpServerCustomizer<WebMvcStreamableServerTransportProvider.Builder>` |
> | Streamable-HTTP WebFlux transport | `McpServerCustomizer<WebFluxStreamableServerTransportProvider.Builder>` |
> | Stateless WebMVC transport | `McpServerCustomizer<WebMvcStatelessServerTransport.Builder>` |
> | Stateless WebFlux transport | `McpServerCustomizer<WebFluxStatelessServerTransport.Builder>` |
> | SSE WebMVC transport | `McpServerCustomizer<WebMvcSseServerTransportProvider.Builder>` |
> | SSE WebFlux transport | `McpServerCustomizer<WebFluxSseServerTransportProvider.Builder>` |

与替换传输 bean 不同，定制器会保留自动配置从 `spring.ai.mcp.server` 属性中得出的值，例如端点和 keep-alive 间隔。示例请参阅[[MCP Server#向 McpTransportContext 添加数据（Adding data to McpTransportContext）|向 McpTransportContext 添加数据]]。

> [!quote]- 英文原文
> Unlike replacing the transport bean, a customizer keeps the values that the auto-configuration derives from the `spring.ai.mcp.server` properties, such as the endpoint and the keep-alive interval. See [[MCP Server#向 McpTransportContext 添加数据（Adding data to McpTransportContext）|Adding data to McpTransportContext]] for an example.

## 示例应用（Example Applications）

- [天气服务器（SSE WebFlux）](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webflux-server) - 使用 WebFlux 传输的 Spring AI MCP 服务器 Boot Starter

- [天气服务器（STDIO）](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-stdio-server) - 使用 STDIO 传输的 Spring AI MCP 服务器 Boot Starter

- [天气服务器手动配置](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/manual-webflux-server) - 不使用自动配置，而是使用 Java SDK 手动配置服务器的 Spring AI MCP 服务器 Boot Starter

> [!quote]- 英文原文
> - [Weather Server (SSE WebFlux)](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webflux-server) - Spring AI MCP Server Boot Starter with WebFlux transport
>
> - [Weather Server (STDIO)](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-stdio-server) - Spring AI MCP Server Boot Starter with STDIO transport
>
> - [Weather Server Manual Configuration](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/manual-webflux-server) - Spring AI MCP Server Boot Starter that doesn’t use auto-configuration but uses the Java SDK to configure the server manually

## 其他资源（Additional Resources）

- [[Server Annotations|MCP 服务器注解]] - 使用注解进行声明式服务器开发

- [[Special Parameters|特殊参数]] - 高级参数注入和上下文访问

- [[Examples|MCP 注解示例]] - 全面的示例和用例

- [Spring AI 文档](https://docs.spring.io/spring-ai/reference/)

- [Model Context Protocol 规范](https://modelcontextprotocol.io/specification)

- [Spring Boot 自动配置](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.developing-auto-configuration)

> [!quote]- 英文原文
> - [[Server Annotations|MCP Server Annotations]] - Declarative server development with annotations
>
> - [[Special Parameters]] - Advanced parameter injection and context access
>
> - [[Examples|MCP Annotations Examples]] - Comprehensive examples and use cases
>
> - [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
>
> - [Model Context Protocol Specification](https://modelcontextprotocol.io/specification)
>
> - [Spring Boot Auto-configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.developing-auto-configuration)

**来源**：[MCP Server Boot Starter](https://docs.spring.io/spring-ai/reference/mcp/server/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
