---
title: MCP 注解
source: https://docs.spring.io/spring-ai/reference/mcp/annotations/index.html
source_title: MCP Annotations
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 注解（MCP Annotations）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI MCP 注解模块为 Java 中的 [Model Context Protocol（MCP）](https://modelcontextprotocol.io) 服务器与客户端提供基于注解的方法处理。它通过使用 Java 注解的简洁声明式方式，简化了 MCP 服务器方法与客户端处理器的创建和注册。

> [!quote]- 英文原文
> The Spring AI MCP Annotations module provides annotation-based method handling for [Model Context Protocol (MCP)](https://modelcontextprotocol.io) servers and clients in Java.
> It simplifies the creation and registration of MCP server methods and client handlers through a clean, declarative approach using Java annotations.

MCP 注解使开发者能够使用声明式注解创建并注册 MCP 操作处理器。这种方式通过减少样板代码并提高可维护性，简化了 MCP 服务器和客户端功能的实现。

> [!quote]- 英文原文
> The MCP Annotations enable developers to create and register MCP operation handlers using declarative annotations.
> This approach simplifies implementing MCP server and client functionality by reducing boilerplate code and improving maintainability.

该库构建在 [MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk) 之上，提供了一个更高级的、基于注解的编程模型，用于实现 MCP 服务器与客户端。

> [!quote]- 英文原文
> This library builds on top of the [MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk) to provide a higher-level, annotation-based programming model for implementing MCP servers and clients.

## 架构（Architecture）

MCP 定义了客户端提供的特性、服务器提供的特性，以及二者共同使用的特性。下图展示了每项特性以及实现它的 Spring AI 注解或 API。选择某项特性即可前往其说明。

> [!quote]- 英文原文
> MCP defines features that the client offers, features that the server offers, and features that both use.
> The following diagram shows each feature with the Spring AI annotation or API that implements it.
> Select a feature to go to its description.

![Spring AI 中的 MCP 客户端与服务器特性](<assets/MCP Annotations 01.svg>)

*图 1 — Spring AI 中的 MCP 客户端与服务器特性（MCP client and server features in Spring AI）*

### 图中的链接（Links in the Diagram）

| 区域 | 链接 |
| --- | --- |
| MCP 客户端 | [[MCP Client]] |
| MCP 服务器 | [[MCP Server]] |
| 客户端特性 | [[MCP Client#客户端定制（Client Customization）\|客户端定制]] |
| 客户端特性 | [[Client Annotations#@McpSampling（@McpSampling）\|@McpSampling]] |
| 客户端特性 | [[Client Annotations#@McpElicitation（@McpElicitation）\|@McpElicitation]] |
| 服务器特性 | [[Server Annotations#@McpTool 注解（@McpTool）\|@McpTool 注解]] |
| 服务器特性 | [[Server Annotations#@McpResource 注解（@McpResource）\|@McpResource 注解]] |
| 服务器特性 | [[Server Annotations#@McpPrompt 注解（@McpPrompt）\|@McpPrompt 注解]] |
| 服务器特性 | [[Server Annotations#@McpComplete 注解（@McpComplete）\|@McpComplete 注解]] |
| 客户端特性 | [[Client Annotations#@McpLogging（@McpLogging）\|@McpLogging]] |
| 变更通知 | [[MCP 2026-07-28 Connections#变更通知（Change Notifications）\|变更通知]] |
| 变更通知 | [[Client Annotations#@McpToolListChanged（@McpToolListChanged）\|@McpToolListChanged]] |
| 变更通知 | [[Client Annotations#@McpResourceListChanged（@McpResourceListChanged）\|@McpResourceListChanged]] |
| 变更通知 | [[Client Annotations#@McpPromptListChanged（@McpPromptListChanged）\|@McpPromptListChanged]] |
| 共享特性 | [[Client Annotations#@McpProgress（@McpProgress）\|@McpProgress]] |

> [!quote]- 英文原文
> | Area | Link |
> | --- | --- |
> | MCP client | [[MCP Client]] |
> | MCP server | [[MCP Server]] |
> | Client features | [[MCP Client#客户端定制（Client Customization）\|Client Customization]] |
> | Client features | [[Client Annotations#@McpSampling（@McpSampling）\|@McpSampling]] |
> | Client features | [[Client Annotations#@McpElicitation（@McpElicitation）\|@McpElicitation]] |
> | Server features | [[Server Annotations#@McpTool 注解（@McpTool）\|@McpTool]] |
> | Server features | [[Server Annotations#@McpResource 注解（@McpResource）\|@McpResource]] |
> | Server features | [[Server Annotations#@McpPrompt 注解（@McpPrompt）\|@McpPrompt]] |
> | Server features | [[Server Annotations#@McpComplete 注解（@McpComplete）\|@McpComplete]] |
> | Client features | [[Client Annotations#@McpLogging（@McpLogging）\|@McpLogging]] |
> | Change notifications | [[MCP 2026-07-28 Connections#变更通知（Change Notifications）\|Change Notifications]] |
> | Change notifications | [[Client Annotations#@McpToolListChanged（@McpToolListChanged）\|@McpToolListChanged]] |
> | Change notifications | [[Client Annotations#@McpResourceListChanged（@McpResourceListChanged）\|@McpResourceListChanged]] |
> | Change notifications | [[Client Annotations#@McpPromptListChanged（@McpPromptListChanged）\|@McpPromptListChanged]] |
> | Shared features | [[Client Annotations#@McpProgress（@McpProgress）\|@McpProgress]] |

带星号的特性仅在旧版连接上可用；参见[[MCP Annotations#协议支持（Protocol Support）|协议支持]]。

> [!quote]- 英文原文
> Features marked with an asterisk are available on legacy connections only; see [[MCP Annotations#协议支持（Protocol Support）|Protocol Support]].

MCP 注解模块包括：

> [!quote]- 英文原文
> The MCP Annotations module consists of:

### 服务器注解（Server Annotations）

对于 MCP 服务器，提供以下注解：

- `@McpTool`——实现 MCP 工具，并自动生成 JSON schema

- `@McpResource`——通过 URI 模板提供对资源的访问

- `@McpPrompt`——生成提示词消息

- `@McpComplete`——提供自动补全功能

> [!quote]- 英文原文
> For MCP Servers, the following annotations are provided:
>
> - `@McpTool` - Implements MCP tools with automatic JSON schema generation
>
> - `@McpResource` - Provides access to resources via URI templates
>
> - `@McpPrompt` - Generates prompt messages
>
> - `@McpComplete` - Provides auto-completion functionality

### 客户端注解（Client Annotations）

对于 MCP 客户端，提供以下注解：

- `@McpLogging`——处理日志消息通知

- `@McpSampling`——处理采样请求

- `@McpElicitation`——处理用于收集补充信息的信息征询请求

- `@McpProgress`——处理长时间运行操作期间的进度通知

- `@McpToolListChanged`——处理工具列表变更通知

- `@McpResourceListChanged`——处理资源列表变更通知

- `@McpPromptListChanged`——处理提示词列表变更通知

> [!quote]- 英文原文
> For MCP Clients, the following annotations are provided:
>
> - `@McpLogging` - Handles logging message notifications
>
> - `@McpSampling` - Handles sampling requests
>
> - `@McpElicitation` - Handles elicitation requests for gathering additional information
>
> - `@McpProgress` - Handles progress notifications during long-running operations
>
> - `@McpToolListChanged` - Handles tool list change notifications
>
> - `@McpResourceListChanged` - Handles resource list change notifications
>
> - `@McpPromptListChanged` - Handles prompt list change notifications

客户端注解既适用于旧版连接，也适用于使用 MCP 2026-07-28（“modern”）协议修订版的连接，参见[[MCP 2026-07-28 Connections|现代连接]]。

> [!quote]- 英文原文
> The client annotations serve legacy connections as well as connections that speak the MCP 2026-07-28 ("modern") protocol revision, see [[MCP 2026-07-28 Connections|Modern Connections]].

### 特殊参数与注解（Special Parameters and Annotations）

- `McpSyncRequestContext`——用于同步操作的特殊参数类型，提供访问 MCP 请求上下文的统一接口，包括原始请求、服务器 exchange、传输上下文，以及用于日志记录、进度、采样、信息征询和 roots 访问的便捷方法。该参数会被自动注入，并在 JSON schema 生成中被排除。**在 Complete、Prompt、Resource 和 Tool 方法中受支持。** 声明了该参数的方法会被无状态服务器跳过，并给出警告。

- `McpAsyncRequestContext`——用于异步操作的特殊参数类型，提供与 `McpSyncRequestContext` 相同的统一接口，但使用响应式（基于 Mono 的）返回类型。该参数会被自动注入，并在 JSON schema 生成中被排除。**在 Complete、Prompt、Resource 和 Tool 方法中受支持。**

- `McpTransportContext`——用于无状态操作的特殊参数类型，无需完整的服务器 exchange 功能即可轻量级地访问传输层上下文。该参数会被自动注入，并在 JSON schema 生成中被排除。

- `@McpProgressToken`——标记方法参数，用于接收请求中的进度令牌。该参数会被自动注入，并在生成的 JSON schema 中被排除。**注意：** 使用 `McpSyncRequestContext` 或 `McpAsyncRequestContext` 时，可以通过 `ctx.request().progressToken()` 访问进度令牌，而不必使用此注解。

- `McpMeta`——特殊参数类型，可访问来自 MCP 请求、通知和结果的元数据。该参数会被自动注入，不受参数数量限制，并在 JSON schema 生成中被排除。**注意：** 使用 `McpSyncRequestContext` 或 `McpAsyncRequestContext` 时，可以通过 `ctx.requestMeta()` 获取元数据。

- `MetaProvider`——需要被实现以提供工具、提示词和资源声明的 `_meta` 字段数据的接口。通过 `@McpTool`、`@McpPrompt` 和 `@McpResource` 的 `metaProvider` 属性引用。

> [!quote]- 英文原文
> - `McpSyncRequestContext` - Special parameter type for synchronous operations that provides a unified interface for accessing MCP request context, including the original request, the server exchange, the transport context, and convenient methods for logging, progress, sampling, elicitation, and roots access. This parameter is automatically injected and excluded from JSON schema generation. **Supported in Complete, Prompt, Resource, and Tool methods.** A stateless server skips methods that declare it, with a warning.
>
> - `McpAsyncRequestContext` - Special parameter type for asynchronous operations that provides the same unified interface as `McpSyncRequestContext` but with reactive (Mono-based) return types. This parameter is automatically injected and excluded from JSON schema generation. **Supported in Complete, Prompt, Resource, and Tool methods.**
>
> - `McpTransportContext` - Special parameter type for stateless operations that provides lightweight access to transport-level context without full server exchange functionality. This parameter is automatically injected and excluded from JSON schema generation
>
> - `@McpProgressToken` - Marks a method parameter to receive the progress token from the request. This parameter is automatically injected and excluded from the generated JSON schema. **Note:** When using `McpSyncRequestContext` or `McpAsyncRequestContext`, the progress token can be accessed via `ctx.request().progressToken()` instead of using this annotation.
>
> - `McpMeta` - Special parameter type that provides access to metadata from MCP requests, notifications, and results. This parameter is automatically injected and excluded from parameter count limits and JSON schema generation. **Note:** When using `McpSyncRequestContext` or `McpAsyncRequestContext`, metadata can be obtained via `ctx.requestMeta()` instead.
>
> - `MetaProvider` - Interface implemented to supply `_meta` field data for tool, prompt, and resource declarations. Referenced via the `metaProvider` attribute of `@McpTool`, `@McpPrompt`, and `@McpResource`.

## 协议支持（Protocol Support）

这些注解同时服务于两代协议：旧版修订（2025-11-25 及更早）与 2026-07-28 修订版。2026-07-28 修订版没有会话，也没有服务器发往客户端的请求，因此少数注解和参数只适用于其中一代。差异请参见[[Model Context Protocol#现代版还是旧版？（Modern or Legacy?）|现代版还是旧版？]]。

> [!quote]- 英文原文
> The annotations serve both generations of the protocol, the legacy revisions (2025-11-25 and earlier) and the 2026-07-28 revision.
> The 2026-07-28 revision has no session and no requests from the server to the client, so a few annotations and parameters apply to one generation only.
> See [[Model Context Protocol#现代版还是旧版？（Modern or Legacy?）|Modern or Legacy?]] for the differences.

| 注解或参数 | 旧版 | 2026-07-28 | 备注 |
| --- | --- | --- | --- |
| **服务器** |  |  |  |
| `@McpTool`, `@McpResource`, `@McpPrompt`, `@McpComplete` | 是 | 是 | 在 2026-07-28 服务器上，补全从属于其提示词或资源模板。 |
| `requiredCapabilities` 属性 | 否 | 是 | 在旧版服务器上会被忽略，并给出警告。 |
| `@McpResource` 的 `ttlMs` 和 `cacheScope` 属性 | 否 | 是 | 在旧版服务器上会被忽略，并给出警告。 |
| `McpSyncServerExchange`, `McpAsyncServerExchange` | 是 | 否 | 没有可供回调的会话。旧版无状态服务器会跳过声明了这些参数的方法，并给出警告。 |
| `McpSyncRequestContext`, `McpAsyncRequestContext` | 是 | 否 | 请改用 `McpModernRequestContext`。旧版无状态服务器会跳过声明了这些参数的方法，并给出警告。 |
| `McpModernRequestContext`, `McpSyncNotifier`, `McpAsyncNotifier` | 否 | 是 | 参见[[MCP 2026-07-28 Servers#编程模型（Programming Model）\|编程模型]]。 |
| **客户端** |  |  |  |
| `@McpElicitation`, `@McpProgress` | 是 | 是 | 参见[[MCP 2026-07-28 Connections#信息征询与进度处理器（Elicitation and Progress Handlers）\|信息征询与进度处理器]]。 |
| `@McpToolListChanged`, `@McpResourceListChanged`, `@McpPromptListChanged` | 是 | 是 | 2026-07-28 连接只有在设置 `listen=true` 时才会调用它们。 |
| `@McpSampling`, `@McpLogging` | 是 | 否 | 2026-07-28 修订版既没有采样请求，也没有日志记录请求；启动时会记录一条警告。 |

> [!quote]- 英文原文
> | Annotation or parameter | Legacy | 2026-07-28 | Notes |
> | --- | --- | --- | --- |
> | **Server** |  |  |  |
> | `@McpTool`, `@McpResource`, `@McpPrompt`, `@McpComplete` | Yes | Yes | On a 2026-07-28 server, a completion belongs to its prompt or resource template. |
> | `requiredCapabilities` attribute | No | Yes | Ignored with a warning on a legacy server. |
> | `ttlMs` and `cacheScope` attributes of `@McpResource` | No | Yes | Ignored with a warning on a legacy server. |
> | `McpSyncServerExchange`, `McpAsyncServerExchange` | Yes | No | There is no session to call back on. The legacy stateless server skips methods that declare them, with a warning. |
> | `McpSyncRequestContext`, `McpAsyncRequestContext` | Yes | No | Use `McpModernRequestContext` instead. The legacy stateless server skips methods that declare them, with a warning. |
> | `McpModernRequestContext`, `McpSyncNotifier`, `McpAsyncNotifier` | No | Yes | See [[MCP 2026-07-28 Servers#编程模型（Programming Model）\|Programming Model]]. |
> | **Client** |  |  |  |
> | `@McpElicitation`, `@McpProgress` | Yes | Yes | See [[MCP 2026-07-28 Connections#信息征询与进度处理器（Elicitation and Progress Handlers）\|Elicitation and Progress Handlers]]. |
> | `@McpToolListChanged`, `@McpResourceListChanged`, `@McpPromptListChanged` | Yes | Yes | A 2026-07-28 connection calls them only when it sets `listen=true`. |
> | `@McpSampling`, `@McpLogging` | Yes | No | The 2026-07-28 revision has neither sampling nor logging requests; a warning is logged at startup. |

## 入门（Getting Started）

### 依赖（Dependencies）

将 MCP 注解依赖添加到你的项目中：

> [!quote]- 英文原文
> Add the MCP annotations dependency to your project:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mcp-annotations</artifactId>
</dependency>
```

当你使用以下任一 MCP Boot Starter 时，会自动包含 MCP 注解：

- `spring-ai-starter-mcp-client`

- `spring-ai-starter-mcp-client-webflux`

- `spring-ai-starter-mcp-server`

- `spring-ai-starter-mcp-server-webflux`

- `spring-ai-starter-mcp-server-webmvc`

> [!quote]- 英文原文
> The MCP annotations are automatically included when you use any of the MCP Boot Starters:
>
> - `spring-ai-starter-mcp-client`
>
> - `spring-ai-starter-mcp-client-webflux`
>
> - `spring-ai-starter-mcp-server`
>
> - `spring-ai-starter-mcp-server-webflux`
>
> - `spring-ai-starter-mcp-server-webmvc`

### 配置（Configuration）

使用 MCP Boot Starter 时，注解扫描默认启用。可以使用以下属性配置扫描行为：

> [!quote]- 英文原文
> The annotation scanning is enabled by default when using the MCP Boot Starters.
> You can configure the scanning behavior using the following properties:

#### 客户端注解扫描器（Client Annotation Scanner）

```yaml
spring:
  ai:
    mcp:
      client:
        annotation-scanner:
          enabled: true  # Enable/disable annotation scanning
```

#### 服务器注解扫描器（Server Annotation Scanner）

```yaml
spring:
  ai:
    mcp:
      server:
        annotation-scanner:
          enabled: true  # Enable/disable annotation scanning
```

## 快速示例（Quick Example）

下面是一个使用 MCP 注解创建计算器工具的简单示例：

> [!quote]- 英文原文
> Here’s a simple example of using MCP annotations to create a calculator tool:

```java
@Component
public class CalculatorTools {

    @McpTool(name = "add", description = "Add two numbers together")
    public int add(
            @McpToolParam(description = "First number", required = true) int a,
            @McpToolParam(description = "Second number", required = true) int b) {
        return a + b;
    }

    @McpTool(name = "multiply", description = "Multiply two numbers")
    public double multiply(
            @McpToolParam(description = "First number", required = true) double x,
            @McpToolParam(description = "Second number", required = true) double y) {
        return x * y;
    }
}
```

以及一个用于日志记录的简单客户端处理器：

> [!quote]- 英文原文
> And a simple client handler for logging:

```java
@Component
public class LoggingHandler {

    @McpLogging(clients = "my-server")
    public void handleLoggingMessage(LoggingMessageNotification notification) {
        System.out.println("Received log: " + notification.level() +
                          " - " + notification.data());
    }
}
```

借助 Spring Boot 自动配置，这些带注解的 bean 会被自动检测，并注册到 MCP 服务器或客户端。

> [!quote]- 英文原文
> With Spring Boot auto-configuration, these annotated beans are automatically detected and registered with the MCP server or client.

## 文档（Documentation）

- [[Client Annotations|客户端注解]]——客户端注解的详细指南

- [[Server Annotations|服务器注解]]——服务器端注解的详细指南

- [[Special Parameters|特殊参数]]——特殊参数类型的指南

- [[Examples|示例]]——全面的示例与用例

> [!quote]- 英文原文
> - [[Client Annotations]] - Detailed guide for client-side annotations
>
> - [[Server Annotations]] - Detailed guide for server-side annotations
>
> - [[Special Parameters]] - Guide for special parameter types
>
> - [[Examples]] - Comprehensive examples and use cases

## 附加资源（Additional Resources）

- [[Model Context Protocol|MCP 概览]]

- [[MCP Client|MCP 客户端 Boot Starter]]

- [[MCP Server|MCP 服务器 Boot Starter]]

- [Model Context Protocol 规范](https://modelcontextprotocol.io/specification/latest)

> [!quote]- 英文原文
> - [[Model Context Protocol|MCP Overview]]
>
> - [[MCP Client|MCP Client Boot Starter]]
>
> - [[MCP Server|MCP Server Boot Starter]]
>
> - [Model Context Protocol Specification](https://modelcontextprotocol.io/specification/latest)

**来源**：[MCP Annotations](https://docs.spring.io/spring-ai/reference/mcp/annotations/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
