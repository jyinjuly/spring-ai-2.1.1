---
title: 模型上下文协议（MCP）
source: https://docs.spring.io/spring-ai/reference/mcp/index.html
source_title: Model Context Protocol (MCP)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 模型上下文协议（MCP）（Model Context Protocol (MCP)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

模型上下文协议（[Model Context Protocol](https://modelcontextprotocol.io)，MCP）是一个开放协议，AI 应用通过它使用其他程序提供的工具、资源和提示词。MCP 服务器提供这些内容，而位于 AI 应用内部的 MCP 客户端则调用它们。

> [!quote]- 英文原文
> The [Model Context Protocol](https://modelcontextprotocol.io) (MCP) is an open protocol through which AI applications use tools, resources and prompts that other programs provide. An MCP server offers them, and an MCP client, inside the AI application, calls them.

Spring AI 同时支持协议的两侧。你的应用可以像使用自己的工具一样使用 MCP 服务器的工具，也可以把自己的工具、资源和提示词作为 MCP 服务器对外提供。

> [!quote]- 英文原文
> Spring AI supports both sides. Your application can use the tools of MCP servers as if they were its own, and it can offer its own tools, resources and prompts as an MCP server.

![Spring AI 应用中的 MCP 客户端与服务器](<assets/Model Context Protocol 01.svg>) ^mcp-architecture

*图 1 — Spring AI 应用中的 MCP 客户端与服务器（MCP clients and servers in a Spring AI application）*

### 图中的链接（Links in the Diagram）

| 部分 | 链接 |
| --- | --- |
| AI model | [[Chat Models]] |
| ChatClient | [[Using MCP Tools]] |
| MCP 客户端 | [[MCP Client]] |
| MCP 客户端 | [[MCP Client]] |
| MCP 客户端 | [[MCP Client]] |
| MCP 服务器 | [[MCP Server]] |

> [!quote]- 英文原文
> | Part | Link |
> | --- | --- |
> | AI model | [[Chat Models]] |
> | ChatClient | [[Using MCP Tools]] |
> | MCP client | [[MCP Client]] |
> | MCP client | [[MCP Client]] |
> | MCP client | [[MCP Client]] |
> | MCP server | [[MCP Server]] |

你的应用是 MCP 的*宿主*（host）。它为每个要连接的服务器各设有一个 MCP 客户端，而它的 `ChatClient` 会使用所有这些服务器的工具。每个服务器封装一项服务，并由该服务的提供方构建一次。因此，M 个应用和 N 项服务需要 M + N 次集成，而不是 M × N 次：每个应用只需实现一次 MCP，每项服务也只需提供一次 MCP。

> [!quote]- 英文原文
> Your application is the MCP *host*. It has one MCP client for each server it connects to, and its `ChatClient` uses the tools of all of them. Each server wraps a service and is built once, by the provider of that service. So M applications and N services need M + N integrations instead of M × N: each application speaks MCP once, and each service offers it once.

> [!tip] 提示
> 初次接触 MCP？[[Build and Use an MCP Server|构建并使用 MCP 服务器]]教程会一步步引导你构建服务器和客户端。

> [!quote]- 英文原文
> New to MCP? The [[Build and Use an MCP Server]] tutorial builds a server and a client step by step.

## Spring AI 增加了什么（What Spring AI Adds）

Spring AI 构建在实现了该协议的 [MCP Java SDK](https://java.sdk.modelcontextprotocol.io/latest/overview/) 之上。在此基础上，Spring AI 提供：

- Spring Boot 启动器：根据配置属性创建 MCP 客户端，并根据你的 bean 创建 MCP 服务器。

- 通往 Spring AI 工具的桥梁：MCP 服务器的工具会成为 `ChatClient` 可以使用的 `ToolCallback` 实例，而你的 `ToolCallback` bean 会成为你的 MCP 服务器的工具。

- [[MCP Annotations|MCP 注解]]，例如用于服务器的 `@McpTool` 和 `@McpResource`，以及用于客户端的 `@McpElicitation`。

- 用于 MCP 服务器的 Spring WebMVC 和 WebFlux 传输层。

> [!quote]- 英文原文
> Spring AI builds on the [MCP Java SDK](https://java.sdk.modelcontextprotocol.io/latest/overview/), which implements the protocol. On top of it, Spring AI provides:
>
> - Spring Boot starters that create MCP clients from configuration properties, and MCP servers from your beans.
>
> - A bridge to Spring AI tools: the tools of MCP servers become `ToolCallback` instances that a `ChatClient` can use, and your `ToolCallback` beans become the tools of your MCP server.
>
> - [[MCP Annotations|MCP annotations]], such as `@McpTool` and `@McpResource` for servers, and `@McpElicitation` for clients.
>
> - Spring WebMVC and WebFlux transports for MCP servers.

社区项目 [MCP Security](https://github.com/spring-ai-community/mcp-security) 为 Spring AI 的 MCP 服务器和客户端增加了 OAuth 2.0 和 API 密钥安全能力，参见 [[MCP Security (Community)|MCP Security]]。

> [!quote]- 英文原文
> The community project [MCP Security](https://github.com/spring-ai-community/mcp-security) adds OAuth 2.0 and API key security to Spring AI MCP servers and clients, see [[MCP Security (Community)|MCP Security]].

## 现代版还是旧版？（Modern or Legacy?）

MCP 有两代规范，Spring AI 两者都支持：

- **现代版**（Modern），即规范的 [2026-07-28 修订版](https://modelcontextprotocol.io/specification/2026-07-28)。它没有握手，也没有会话，每个请求都独立存在。

- **旧版**（Legacy），即 2025-11-25 修订版及更早的版本。客户端和服务器通过 `initialize` 握手建立会话。

> [!quote]- 英文原文
> MCP has two generations, and Spring AI supports both:
>
> - **Modern**, the [2026-07-28 revision](https://modelcontextprotocol.io/specification/2026-07-28) of the specification. There is no handshake and no session, and every request stands alone.
>
> - **Legacy**, the 2025-11-25 revision and earlier ones. Client and server set up a session with an `initialize` handshake.

旧版并不意味着已被弃用：两代规范都受支持，同一个应用可以同时使用两者。两代规范之间无法互通，因此要选择对方所使用的那个版本。现代版客户端无法调用旧版服务器，旧版客户端也无法调用现代版服务器。

> [!quote]- 英文原文
> Legacy does not mean deprecated: both generations are supported, and one application can use both. The two generations cannot talk to each other, so choose the one that the other side speaks. A modern client cannot call a legacy server, and a legacy client cannot call a modern server.

|  | 旧版 | 现代版（2026-07-28） |
| --- | --- | --- |
| 生命周期 | 先进行一次 `initialize` 握手，然后建立一个会话。 | 无。每个请求都携带协议版本和客户端能力。 |
| 来自用户的输入 | 服务器向客户端发送 elicitation、sampling 和 roots 请求。 | 服务器答复说它需要输入，客户端随即带着答案重新发送请求。Spring AI 客户端支持 elicitation，但不支持 sampling。 |
| 扩展服务器 | 除无状态服务器外，会话都保存在服务器进程中。 | 任意服务器实例都可以应答任意请求。 |
| 每个连接的客户端数 | 一个客户端，由所有请求共享。 | 默认每个请求一个客户端，可通过 `client-scope` 配置。 |
| 客户端配置 | 每个连接，除非它设置了 `protocol: MODERN`。 | 设置了 `protocol: MODERN` 的 Streamable HTTP 或 STDIO 连接。 |
| 服务器配置 | 将 `spring.ai.mcp.server.protocol` 设为 `STREAMABLE`（推荐）、`STATELESS` 或 `SSE`（已弃用），或者设置 `spring.ai.mcp.server.stdio=true`。不设置该属性时，会选择已弃用的 `SSE`。 | `spring.ai.mcp.server.protocol=MODERN`，适用于 WebMVC、WebFlux 和 STDIO。 |
| 指南 | [[Client Transports]]、[[MCP Server]] | [[MCP 2026-07-28 Connections]]、[[MCP 2026-07-28 Servers]] |

> [!quote]- 英文原文
> |  | Legacy | Modern (2026-07-28) |
> | --- | --- | --- |
> | Lifecycle | An `initialize` handshake, then a session. | None. Every request carries the protocol version and the client capabilities. |
> | Input from the user | The server sends elicitation, sampling and roots requests to the client. | The server answers that it needs input, and the client sends the request again with the answers. The Spring AI client supports elicitation, but not sampling. |
> | Scaling a server | Sessions live in the server process, except on the stateless server. | Any server instance can answer any request. |
> | Clients per connection | One client, shared by all requests. | One client per request by default, configurable with `client-scope`. |
> | Client configuration | Every connection, unless it sets `protocol: MODERN`. | A Streamable HTTP or a STDIO connection with `protocol: MODERN`. |
> | Server configuration | `spring.ai.mcp.server.protocol` set to `STREAMABLE` (recommended), `STATELESS` or `SSE` (deprecated), or `spring.ai.mcp.server.stdio=true`. Without the property, the deprecated `SSE` is selected. | `spring.ai.mcp.server.protocol=MODERN`, for WebMVC, WebFlux and STDIO. |
> | Guides | [[Client Transports]], [[MCP Server]] | [[MCP 2026-07-28 Connections]], [[MCP 2026-07-28 Servers]] |

注解和 `ToolCallback` 桥接在两代规范中的工作方式相同。有少数注解和参数只适用于其中一代，参见[[MCP Annotations#协议支持（Protocol Support）|协议支持]]。

> [!quote]- 英文原文
> The annotations and the `ToolCallback` bridge work the same with both generations. A few annotations and parameters apply to one generation only, see [[MCP Annotations#协议支持（Protocol Support）|Protocol Support]].

> [!note] 说明
> 2026-07-28 修订版要求使用 MCP Java SDK 的 `2.2.0` 系列或更高版本，这也是 Spring AI 默认使用的版本。

> [!quote]- 英文原文
> The 2026-07-28 revision requires the MCP Java SDK `2.2.0` line or later, which is the version that Spring AI uses by default.

## 启动器（Starters）

### 客户端（Client）

| 启动器 | 传输方式 |
| --- | --- |
| `spring-ai-starter-mcp-client` | STDIO，以及通过 JDK `HttpClient` 的 Streamable HTTP 和 SSE（已弃用）。 |
| `spring-ai-starter-mcp-client-webflux` | STDIO，以及通过 WebFlux `WebClient` 的 Streamable HTTP 和 SSE（已弃用）。 |

> [!quote]- 英文原文
> | Starter | Transports |
> | --- | --- |
> | `spring-ai-starter-mcp-client` | STDIO, and Streamable HTTP and SSE (deprecated) through the JDK `HttpClient`. |
> | `spring-ai-starter-mcp-client-webflux` | STDIO, and Streamable HTTP and SSE (deprecated) through the WebFlux `WebClient`. |

使用这两种启动器时，现代连接都使用 JDK `HttpClient` 传输层。参见 [[MCP Client|MCP 客户端]]。

> [!quote]- 英文原文
> Modern connections use the JDK `HttpClient` transport with both starters. See [[MCP Client]].

### 服务器（Server）

| 启动器 | 传输方式 | 选择方式 |
| --- | --- | --- |
| `spring-ai-starter-mcp-server` | STDIO | `spring.ai.mcp.server.stdio=true`；若要使用现代版服务器，还要设置 `spring.ai.mcp.server.protocol=MODERN`。 |
| `spring-ai-starter-mcp-server-webmvc` | Spring WebMVC 上的 HTTP | `spring.ai.mcp.server.protocol`：`STREAMABLE`（推荐）、`STATELESS`、`MODERN` 或 `SSE`（已弃用）。 |
| `spring-ai-starter-mcp-server-webflux` | Spring WebFlux 上的 HTTP | `spring.ai.mcp.server.protocol`：`STREAMABLE`（推荐）、`STATELESS`、`MODERN` 或 `SSE`（已弃用）。 |

> [!quote]- 英文原文
> | Starter | Transport | Selected with |
> | --- | --- | --- |
> | `spring-ai-starter-mcp-server` | STDIO | `spring.ai.mcp.server.stdio=true`, and `spring.ai.mcp.server.protocol=MODERN` for a modern server. |
> | `spring-ai-starter-mcp-server-webmvc` | HTTP on Spring WebMVC | `spring.ai.mcp.server.protocol`: `STREAMABLE` (recommended), `STATELESS`, `MODERN` or `SSE` (deprecated). |
> | `spring-ai-starter-mcp-server-webflux` | HTTP on Spring WebFlux | `spring.ai.mcp.server.protocol`: `STREAMABLE` (recommended), `STATELESS`, `MODERN` or `SSE` (deprecated). |

请显式设置 `spring.ai.mcp.server.protocol`，例如设为 `STREAMABLE`。如果不设置该属性，WebMVC 和 WebFlux 启动器会选择已弃用的 `SSE` 传输层。参见 [[MCP Server|MCP 服务器]]。

> [!quote]- 英文原文
> Set `spring.ai.mcp.server.protocol` explicitly, for example to `STREAMABLE`. Without the property, the WebMVC and WebFlux starters select the deprecated `SSE` transport. See [[MCP Server]].

## MCP Java SDK（The MCP Java SDK）

这些启动器负责创建并配置 MCP Java SDK 的客户端和服务器。如果要超出配置属性的范围进行定制，或者不借助 Spring Boot 使用它们，请参阅 SDK 文档：

- [概述](https://java.sdk.modelcontextprotocol.io/latest/overview/)，其中介绍了两代规范的架构。

- [MCP 客户端（2026-07-28）](https://java.sdk.modelcontextprotocol.io/latest/client-modern/)和 [MCP 服务器（2026-07-28）](https://java.sdk.modelcontextprotocol.io/latest/server-modern/)。

- 旧版规范对应的 [MCP 客户端](https://java.sdk.modelcontextprotocol.io/latest/client/)和 [MCP 服务器](https://java.sdk.modelcontextprotocol.io/latest/server/)。

> [!quote]- 英文原文
> The starters create and configure the clients and servers of the MCP Java SDK. To customize them beyond the configuration properties, or to use them without Spring Boot, see the SDK documentation:
>
> - [Overview](https://java.sdk.modelcontextprotocol.io/latest/overview/), which describes the architecture of both generations.
>
> - [MCP Client (2026-07-28)](https://java.sdk.modelcontextprotocol.io/latest/client-modern/) and [MCP Server (2026-07-28)](https://java.sdk.modelcontextprotocol.io/latest/server-modern/).
>
> - [MCP Client](https://java.sdk.modelcontextprotocol.io/latest/client/) and [MCP Server](https://java.sdk.modelcontextprotocol.io/latest/server/) for the legacy generation.

## 本节内容（In This Section）

- [[MCP Client|MCP 客户端]]将你的应用连接到 MCP 服务器。

- [[MCP Server|MCP 服务器]]公开你的工具、资源和提示词。

- [[MCP Annotations|MCP 注解]]在方法上声明服务器特性和客户端处理器。

- [[MCP Security (Community)|MCP 安全]]保护服务器并对客户端进行授权。

- [[MCP Utilities|MCP 工具类]]在 MCP 工具与 Spring AI 工具之间进行转换。

- [[Using MCP Tools|使用 MCP 工具]]把 MCP 服务器的工具传递给 `ChatClient`。

- [[MCP Changes in 2.0|Spring AI 2.0 中的 MCP 变更]]列出了 2.0 中的变化。

> [!quote]- 英文原文
> - [[MCP Client]] connects your application to MCP servers.
>
> - [[MCP Server]] exposes your tools, resources and prompts.
>
> - [[MCP Annotations]] declare server features and client handlers on methods.
>
> - [[MCP Security (Community)|MCP Security]] protects servers and authorizes clients.
>
> - [[MCP Utilities]] convert between MCP tools and Spring AI tools.
>
> - [[Using MCP Tools]] passes the tools of MCP servers to a `ChatClient`.
>
> - [[MCP Changes in 2.0|MCP Changes in Spring AI 2.0]] lists what changed in 2.0.

**来源**：[Model Context Protocol (MCP)](https://docs.spring.io/spring-ai/reference/mcp/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
