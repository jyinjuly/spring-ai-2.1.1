---
title: MCP 2026-07-28 连接
source: https://docs.spring.io/spring-ai/reference/mcp/client/modern.html
source_title: MCP 2026-07-28 ("Modern") Connections
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 2026-07-28 连接（MCP 2026-07-28 ("Modern") Connections）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Streamable-HTTP 或 STDIO 连接可以遵循 [2026-07-28 MCP 规范修订版](https://modelcontextprotocol.io/specification/2026-07-28)（即“现代”协议），该协议是无状态的，没有 `initialize` 握手。当连接的 `protocol` 属性为 `MODERN` 时，它就是现代连接；没有该属性的连接仍使用旧版协议。旧版连接和现代连接可以在同一个应用中使用，自动配置的 `SyncMcpToolCallbackProvider` bean 会返回两者的工具。

> [!quote]- 英文原文
> A Streamable-HTTP or a STDIO connection can speak the [2026-07-28 MCP specification revision](https://modelcontextprotocol.io/specification/2026-07-28) (the "modern" protocol), which is stateless and has no `initialize` handshake. A connection is modern when its `protocol` property is `MODERN`, and a connection without that property stays on the legacy protocol. Legacy and modern connections can be used in the same application, and the auto-configured `SyncMcpToolCallbackProvider` bean returns the tools of both.

```yaml
spring:
  ai:
    mcp:
      client:
        streamable-http:
          connections:
            billing:
              url: http://localhost:8081
            tickets:
              url: http://localhost:8080
              protocol: MODERN
```

现代客户端在创建时不会联系服务器，因此 `spring.ai.mcp.client.initialized` 不适用；除非连接设置了 `listen=true`，否则启动时不会向现代服务器发送任何内容，详见[[MCP 2026-07-28 Connections#变更通知（Change Notifications）|变更通知]]。无论使用哪种客户端启动器，现代 Streamable-HTTP 连接都使用 MCP Java SDK 的 JDK `HttpClient` 传输。现代 STDIO 连接会在应用启动时启动其服务器进程，详见 [[MCP 2026-07-28 Connections#STDIO 连接（STDIO Connections）|STDIO 连接]]。本节提到的客户端与传输类型（例如 `McpClient`、`McpSyncClient`、`McpAsyncClient` 和 `McpHttpRequestCustomizer`）来自 `io.modelcontextprotocol.modern.client` 包及其 `transport` 子包，而不是同名的旧版类。服务器端的内容请参见 [[MCP 2026-07-28 Servers|MCP 2026-07-28（“现代”）服务器]]。

> [!quote]- 英文原文
> A modern client is created without contacting the server, so `spring.ai.mcp.client.initialized` does not apply, and nothing is sent to a modern server at startup unless the connection sets `listen=true`, see [[MCP 2026-07-28 Connections#变更通知（Change Notifications）|Change Notifications]]. Modern Streamable-HTTP connections use the JDK `HttpClient` transport of the MCP Java SDK with both client starters. A modern STDIO connection starts its server process when the application starts, see [[MCP 2026-07-28 Connections#STDIO 连接（STDIO Connections）|STDIO Connections]]. The client and transport types named in this section, such as `McpClient`, `McpSyncClient`, `McpAsyncClient` and `McpHttpRequestCustomizer`, are those of the `io.modelcontextprotocol.modern.client` package and its `transport` subpackage, not the legacy classes of the same name. For the server side, see [[MCP 2026-07-28 Servers|MCP 2026-07-28 ("Modern") Servers]].

> [!note] 说明
> 现代连接需要 MCP Java SDK `2.2.0` 系列或更高版本。它们支持两种客户端类型。以下各节介绍默认的同步类型；若使用 `spring.ai.mcp.client.type=ASYNC`，请参见[[MCP 2026-07-28 Connections#异步客户端类型（Asynchronous Client Type）|异步客户端类型]]。

> [!quote]- 英文原文
> Modern connections require the MCP Java SDK `2.2.0` line or later. They work with both client types. The sections that follow describe the default, synchronous type; for `spring.ai.mcp.client.type=ASYNC` see [[MCP 2026-07-28 Connections#异步客户端类型（Asynchronous Client Type）|Asynchronous Client Type]].

## 现代连接属性（Modern Connection Properties）

下面的 `protocol`、`client-scope` 和 `listen` 属性对 STDIO 连接同样适用，位于 `spring.ai.mcp.client.stdio.connections.[name]` 下。

> [!quote]- 英文原文
> The `protocol`, `client-scope` and `listen` properties below are the same for a STDIO connection, under `spring.ai.mcp.client.stdio.connections.[name]`.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.mcp.client.streamable-http.connections.[name].protocol` | 连接使用的协议：`LEGACY` 或 `MODERN`。 | `LEGACY` |
| `spring.ai.mcp.client.streamable-http.connections.[name].client-scope` | 有多少个客户端为一个现代连接提供服务。`PER_REQUEST` 在每次解析工具时创建一个客户端，`ChatClient` 对每个请求解析一次工具。`SHARED` 在启动时创建一个客户端，适用于以单一身份调用服务器的应用。`CUSTOM` 让应用的 `SyncModernMcpClientScope` bean（`type=ASYNC` 时为 `AsyncModernMcpClientScope`）为每个请求选择客户端，例如为每个用户选择一个客户端。 | `PER_REQUEST` |
| `spring.ai.mcp.client.streamable-http.connections.[name].listen` | 是否保持到现代连接服务器的监听流打开，这样一旦服务器报告其工具发生变化，保留的工具清单就会被丢弃。参见[[MCP 2026-07-28 Connections#变更通知（Change Notifications）\|变更通知]]。 | `false` |
| `spring.ai.mcp.client.request-timeout` | 与服务器一次交换的超时时间，从发送请求到响应到达为止。旧版客户端也使用同一属性。 | `20s` |
| `spring.ai.mcp.client.modern.call-timeout` | 一次完整调用的超时时间，包括每一次交换以及每一次等待输入。 | - |
| `spring.ai.mcp.client.modern.unreachable-cool-down` | 在再次向无法连接的服务器请求工具之前，要让它静默多长时间。在此期间它的工具会被排除在外，其他连接的工具仍可使用。当连接失败、请求超时、响应丢失，或者服务器以 `5xx`、`408` 或 `429` 状态码应答时，该服务器被视为不可达。其他任何失败（例如 `401`、`403` 或 `404` 状态码）都会抛给调用方，以便应用可以要求用户重新登录或修正配置。值为零表示每次请求都会询问服务器。它也是已结束的监听流再次打开前的最长暂停时间，但至少为一秒，参见[[MCP 2026-07-28 Connections#变更通知（Change Notifications）\|变更通知]]。 | `30s` |

> [!quote]- 英文原文
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.mcp.client.streamable-http.connections.[name].protocol` | The protocol the connection speaks: `LEGACY` or `MODERN`. | `LEGACY` |
> | `spring.ai.mcp.client.streamable-http.connections.[name].client-scope` | How many clients serve a modern connection. `PER_REQUEST` creates a client each time the tools are resolved, which a `ChatClient` does once for each request. `SHARED` creates one client at startup, for an application that calls the server under a single identity. `CUSTOM` lets a `SyncModernMcpClientScope` bean (`AsyncModernMcpClientScope` with `type=ASYNC`) of the application select the client of each request, for example one for each user. | `PER_REQUEST` |
> | `spring.ai.mcp.client.streamable-http.connections.[name].listen` | Whether a listen stream is kept open to the server of a modern connection, so that a kept tool listing is dropped as soon as the server reports that its tools changed. See [[MCP 2026-07-28 Connections#变更通知（Change Notifications）\|Change Notifications]]. | `false` |
> | `spring.ai.mcp.client.request-timeout` | The timeout of one exchange with the server, from sending a request until its response arrives. The legacy clients use the same property. | `20s` |
> | `spring.ai.mcp.client.modern.call-timeout` | The timeout of a whole call, including every exchange and every wait for input. | - |
> | `spring.ai.mcp.client.modern.unreachable-cool-down` | How long a server that could not be reached is left alone before it is asked for its tools again. During that time its tools are left out, and the tools of the other connections stay usable. A server counts as not reachable when the connection fails, the request times out, the response is lost, or the server answers with a `5xx`, `408` or `429` status. Any other failure, such as a `401`, `403` or `404` status, is thrown to the caller, so that the application can ask the user to log in again or the configuration gets fixed. Zero asks the server on every request. It is also the longest pause before a listen stream that ended is opened again, but at least one second, see [[MCP 2026-07-28 Connections#变更通知（Change Notifications）\|Change Notifications]]. | `30s` |

现代连接的 `endpoint` 会追加到其 `url` 之后，且 `url` 中的路径会保留：[`host/api`](http://host/api) 和 `/mcp` 得到 [`host/api/mcp`](http://host/api/mcp)。`url` 中的查询字符串保留在 endpoint 之后：[`host/api?tenant=a`](http://host/api?tenant=a) 得到 [`host/api/mcp?tenant=a`](http://host/api/mcp?tenant=a)。

> [!quote]- 英文原文
> The `endpoint` of a modern connection is appended to its `url`, and a path in the `url` is kept: [`host/api`](http://host/api) and `/mcp` give [`host/api/mcp`](http://host/api/mcp). A query of the `url` stays behind the endpoint: [`host/api?tenant=a`](http://host/api?tenant=a) gives [`host/api/mcp?tenant=a`](http://host/api/mcp?tenant=a).

> [!note] 说明
> 旧版 JDK `HttpClient` 传输则以 `url` 为基准解析 endpoint，因此在那里整个地址就是 `url`，例如没有 `endpoint` 的 [`host/mcp`](https://host/mcp)。如果使用 `protocol=MODERN`，该连接会把请求发送到 [`host/mcp/mcp`](https://host/mcp/mcp)，启动时会为此记录一条警告。将此类连接改为现代协议时，请把 `url` 设置为 [`host`](https://host)。

> [!quote]- 英文原文
> The legacy JDK `HttpClient` transport resolves the endpoint against the `url` instead, so there the whole address works as the `url`, for example [`host/mcp`](https://host/mcp) without an `endpoint`. With `protocol=MODERN` that connection would send its requests to [`host/mcp/mcp`](https://host/mcp/mcp), and a warning is logged at startup for it. Set `url` to [`host`](https://host) when you change such a connection to the modern protocol.

## 客户端作用域与身份（Client Scope and Identity）

现代客户端代表一个调用方。它创建起来很轻量，因为它不保存会话，而且同一连接的所有客户端共用一个传输。连接的 `client-scope` 决定由多少个客户端为它服务：

- `PER_REQUEST`（默认值）在每次解析该连接的工具时创建一个客户端。`ChatClient` 对每个请求解析一次工具，因此每个请求都有自己的客户端，该请求的工具回调通过这个客户端调用服务器。

- `SHARED` 在应用启动时创建一个客户端，并将其用于所有请求。当应用以单一身份（例如服务账号）调用服务器时使用它。

- `CUSTOM` 会向应用的 `SyncModernMcpClientScope` bean（`type=ASYNC` 时为 `AsyncModernMcpClientScope`）请求每个请求所用的客户端。用它来按你自己的方式保存客户端，例如为每个用户各保存一个，参见[[MCP 2026-07-28 Connections#自定义客户端作用域（Custom Client Scope）|自定义客户端作用域]]。

> [!quote]- 英文原文
> A modern client stands for one caller. It is cheap to create, because it holds no session and all clients of a connection share one transport. The `client-scope` of a connection decides how many clients serve it:
>
> - `PER_REQUEST` (the default) creates a client each time the tools of the connection are resolved. A `ChatClient` resolves them once for each request, so every request gets its own client, and the tool callbacks of that request call the server through it.
>
> - `SHARED` creates one client when the application starts and uses it for all requests. Use it when the application calls the server under a single identity, for example a service account.
>
> - `CUSTOM` asks a `SyncModernMcpClientScope` bean (`AsyncModernMcpClientScope` with `type=ASYNC`) of the application for the client of each request. Use it to keep clients in a way of your own, for example one for each user, see [[MCP 2026-07-28 Connections#自定义客户端作用域（Custom Client Scope）|Custom Client Scope]].

旧版客户端始终是共享的，参见[[MCP Client#客户端作用域与会话边界（Client Scope and Session Boundaries）|客户端作用域与会话边界]]。

> [!quote]- 英文原文
> The legacy clients are always shared, see [[MCP Client#客户端作用域与会话边界（Client Scope and Session Boundaries）|Client Scope and Session Boundaries]].

> [!important] 重要
> 请向 `ChatClient` 注册提供方，而不是注册它返回的回调：`ChatClient.builder(chatModel).defaultToolCallbacks(toolCallbackProvider)`。如果只调用一次 `getToolCallbacks()` 并取得回调（例如在创建 bean 时），这些回调会一直绑定到那一次调用的客户端。

> [!quote]- 英文原文
> Register the provider with the `ChatClient`, not the callbacks it returns: `ChatClient.builder(chatModel).defaultToolCallbacks(toolCallbackProvider)`. Callbacks taken from `getToolCallbacks()` once, for example when a bean is created, stay bound to the client of that one call.

调用方身份分两步到达服务器。`McpClientCustomizer<McpClient.SyncBuilder>` bean 设置客户端的 `transportContextProvider`，后者为每次调用提供 `McpTransportContext`。`McpHttpRequestCustomizer` bean 会添加到每个现代 Streamable-HTTP 连接的传输中，并把该上下文转换为 HTTP 头部：

> [!quote]- 英文原文
> The identity of a caller reaches the server in two steps. A `McpClientCustomizer<McpClient.SyncBuilder>` bean sets the `transportContextProvider` of the client, which supplies the `McpTransportContext` of each call. `McpHttpRequestCustomizer` beans are added to the transport of every modern Streamable-HTTP connection and turn that context into HTTP headers:

```java
@Bean
McpClientCustomizer<McpClient.SyncBuilder> callerCustomizer() {
    return (connectionName, builder) -> {
        // Runs when a client is built: with PER_REQUEST once for each request,
        // on the thread that resolves the tools.
        McpTransportContext caller = McpTransportContext.create(Map.of("user", CurrentUser.name()));
        builder.transportContextProvider(() -> caller);
    };
}

@Bean
McpHttpRequestCustomizer accessTokenCustomizer(TokenService tokens) {
    return McpHttpRequestCustomizer.fromSync((request, headers, context) ->
            headers.set("Authorization", "Bearer " + tokens.accessToken((String) context.get("user"))));
}
```

`CurrentUser` 和 `TokenService` 代表应用获知调用方并获取令牌的方式，例如 Spring Security 上下文。

> [!quote]- 英文原文
> `CurrentUser` and `TokenService` stand for the way the application knows its caller and obtains a token, for example the Spring Security context.

如果定义了 `McpHttpAuthorizationErrorHandler` bean，它将决定是否重新发送以 `401` 或 `403` 应答的请求。没有该 bean 时，这类应答会使调用失败。当它出现在工具清单请求的应答中时，`getToolCallbacks()` 会失败，应用可以借此要求用户重新登录。

> [!quote]- 英文原文
> A `McpHttpAuthorizationErrorHandler` bean, if defined, decides whether a request answered with `401` or `403` is sent again. Without one, such an answer fails the call. When it is the answer to the tool listing, it fails `getToolCallbacks()`, so that the application can ask the user to log in again.

> [!warning] 注意
> 不要为会对不同调用方给出不同应答的服务器在调用方之间共享客户端。共享客户端可能会保留第一个调用方收到的工具清单，并将其返回给之后的所有调用方。
>
> 使用 `client-scope=SHARED` 时，客户端自定义器只在启动时运行一次。因此，共享客户端的 `transportContextProvider` 必须在每次调用时读取调用方，而不能像上面的示例那样将其捕获。

> [!quote]- 英文原文
> Do not share a client between callers of a server that answers them differently. A shared client may keep the tool listing that the first caller received and return it to every caller that follows.
>
> With `client-scope=SHARED` the client customizers run once, at startup. A `transportContextProvider` of a shared client must therefore read the caller on each call and cannot capture it as the example above does.

> [!warning] 注意
> 不要在同一应用的 MCP 服务器上使用 `spring.ai.mcp.server.expose-mcp-client-tools=true` 重新暴露现代连接的工具。服务器在启动时、在任何请求之外一次性获取工具回调。因此，这些工具是在没有任何调用方的情况下列出的，回调也一直绑定到那一次解析所用的客户端。
>
> 于是服务器的每个调用方看到的都是下游服务器在无调用方时展示的工具，而这些工具也是在无调用方的情况下被调用的。当没有调用方时提供应用凭据的客户端自定义器（例如服务账号的凭据），会把该凭据借给服务器的每一个调用方。
>
> 要为你自己的服务器的调用方调用现代服务器的工具，请如上所述，在你自己的工具方法中为每个请求的调用方解析它们。

^mcp-modern-re-exposed-tools

> [!quote]- 英文原文
> Do not re-expose the tools of a modern connection from an MCP server of the same application with `spring.ai.mcp.server.expose-mcp-client-tools=true`. The server takes the tool callbacks once, when it starts, outside of any request. The tools are therefore listed for no caller, and the callbacks stay bound to the client of that one resolution.
>
> Every caller of the server then sees the tools that the downstream server shows to no caller, and the tools are called on behalf of no caller. A client customizer that supplies a credential of the application when there is no caller, such as that of a service account, lends that credential to every caller of the server.
>
> To call the tools of a modern server for the callers of your own server, resolve them in your own tool method, for the caller of each request, as described above.

### 流式响应（Streaming Responses）

使用 `ChatClient.stream()` 时，工具在调用 `stream()` 的线程上解析，而模型的工具调用稍后在 Reactor 调度器线程上运行。绑定到调用线程的值（例如安全上下文）在该线程上不可见。

> [!quote]- 英文原文
> With `ChatClient.stream()` the tools are resolved on the thread that calls `stream()`, and the tool calls of the model run later, on a Reactor scheduler thread. A value bound to the calling thread, such as a security context, is not visible on that thread.

上面的自定义器是安全的。它在构建客户端时（在调用线程上）读取调用方，工具回调会把该客户端带到执行工具的线程。

> [!quote]- 英文原文
> The customizer above is safe. It reads the caller when the client is built, on the calling thread, and the tool callbacks carry that client to the thread that executes the tool.

如果 `transportContextProvider` 在每次调用时读取线程绑定的值，它在调度器线程上就看不到调用方。这适用于每个从线程中获取调用方的 `SHARED` 连接。此类应用必须自行把调用方传递到工具执行线程。

> [!quote]- 英文原文
> A `transportContextProvider` that reads a thread-bound value on each call does not see the caller on the scheduler thread. This applies to every `SHARED` connection that takes the caller from the thread. Such an application must carry the caller to the tool execution thread itself.

### 自定义客户端作用域（Custom Client Scope）

两种内置作用域都不会为每个调用方保留 `private` 工具清单：`PER_REQUEST` 不保留任何内容，`SHARED` 则让所有调用方共用一个客户端。使用 `client-scope=CUSTOM` 的连接把客户端的选择交给 `SyncModernMcpClientScope` bean。该 bean 会收到连接和一个用于构建新客户端的工厂，新客户端的配置与该连接的所有客户端相同：包括超时、注解处理器和客户端自定义器。下面的作用域为每个用户保留一个客户端：

> [!quote]- 英文原文
> Neither built-in scope keeps a `private` tool listing for each caller: `PER_REQUEST` keeps nothing, and `SHARED` has one client for all callers. A connection with `client-scope=CUSTOM` leaves the choice of the client to a `SyncModernMcpClientScope` bean. The bean gets the connection and a factory that builds a new client, configured as every client of that connection is: with the timeouts, the annotated handlers and the client customizers. The following scope keeps one client for each user:

```java
@Bean
SyncModernMcpClientScope perUserClientScope() {
    Map<String, McpSyncClient> clients = new ConcurrentHashMap<>();
    return (connection, clientFactory) -> clients.computeIfAbsent(
            connection.name() + "/" + CurrentUser.name(), key -> clientFactory.get());
}
```

```yaml
spring:
  ai:
    mcp:
      client:
        streamable-http:
          connections:
            tickets:
              url: http://localhost:8080
              protocol: MODERN
              client-scope: CUSTOM
```

用户的客户端会在其 `ttlMs` 期间保留该用户的 `private` 清单，因此工具对每个用户只列出一次，而不是每个请求列出一次。每次解析连接的工具时都会调用该作用域（在解析工具的线程上），该请求的工具回调通过它返回的客户端调用服务器。如果某个连接设置了 `client-scope=CUSTOM`，却没有定义 `SyncModernMcpClientScope` bean（`type=ASYNC` 时为 `AsyncModernMcpClientScope`），启动会失败。作用域必须返回由工厂构建的客户端，可以是新建的，也可以是此前调用中保留下来的。

> [!quote]- 英文原文
> The client of a user keeps the `private` listing of that user for its `ttlMs`, so the tools are listed once for each user and not once for each request. The scope is called each time the tools of the connection are resolved, on the thread that resolves them, and the tool callbacks of that request call the server through the client it returns. The startup fails if a connection sets `client-scope=CUSTOM` and no `SyncModernMcpClientScope` bean (`AsyncModernMcpClientScope` with `type=ASYNC`) is defined. The scope must return a client that the factory built, either a new one or one that it kept from an earlier call.

编写作用域时请注意以下几点：

- **连接：** 一个作用域 bean 服务于所有 `client-scope=CUSTOM` 的连接。请按连接分别保存客户端，正如示例中的键所做的那样。为其他连接构建的客户端会把请求发送到那个连接的服务器，因此会被以 `IllegalStateException` 拒绝。

- **客户端数量：** 作用域决定保留多少个客户端以及保留多久。客户端不持有必须释放的资源，因此不再需要的客户端直接丢弃即可。对于随用户数增长的注册表，请限制其规模，例如使用会移除空闲条目的缓存。

- **凭据：** 保留的客户端会比为其构建的请求存活得更久。客户端自定义器可以在构建客户端时捕获调用方是谁（正如上面的 `callerCustomizer` 所做的那样），但不能捕获会过期的凭据。请在每次调用时读取该调用方当前的令牌，就像上面的 `accessTokenCustomizer` 那样。

- **工具变更：** 当监听流丢弃某个连接的清单后，该连接的每个客户端下次列出工具时会重新询问服务器。工具回调提供方的 `invalidateCache()` 和 `McpToolsChangedEvent` 仅适用于旧版客户端，不会丢弃现代连接的清单。

- **应用自身的工作：** 监听流以及 list-changed 方法之前的清单不会经过作用域。它们使用自己的客户端，由同一工厂在任何请求之外构建，因此作用域永远不会在没有调用方时被要求提供客户端。

> [!quote]- 英文原文
> Keep the following in mind when you write a scope:
>
> - **Connections:** one scope bean serves all connections with `client-scope=CUSTOM`. Keep the clients for each connection, as the key of the example does. A client that was built for another connection would send its requests to the server of that connection, so it is rejected with an `IllegalStateException`.
>
> - **Number of clients:** the scope decides how many clients it keeps and for how long. A client holds no resource that must be released, so a client that is no longer needed is simply dropped. Bound a registry that grows with the users, for example with a cache that removes idle entries.
>
> - **Credentials:** a kept client outlives the request it was built for. A client customizer may capture who the caller is when the client is built, as the `callerCustomizer` above does, but not a credential that expires. Read the current token of that caller on each call, as the `accessTokenCustomizer` above does.
>
> - **Changed tools:** when a listen stream drops the listing of a connection, every client of the connection asks the server the next time it lists the tools. `invalidateCache()` of the tool callback provider and a `McpToolsChangedEvent` apply to the legacy clients only and do not drop the listings of modern connections.
>
> - **Work of the application:** the scope is not called for a listen stream or for the listing that precedes a list-changed method. They use a client of their own, built with the same factory outside of any request, so the scope is never asked for a client when there is no caller.

## 工具清单（Tool Listings）

现代连接的工具在请求解析其工具时列出，并且会读取清单的所有分页。服务器通过随清单一同发送的 `ttlMs` 和 `cacheScope` 决定该清单是否可以保留给后续请求：

| 来自服务器的清单 | PER_REQUEST | SHARED |
| --- | --- | --- |
| `ttlMs` 为零 | 每个请求都重新列出。 | 每个请求都重新列出。 |
| `ttlMs` 大于零，`cacheScope` 为 `public` | 在 `ttlMs` 期间保留，供所有请求使用。 | 在 `ttlMs` 期间保留，供所有请求使用。 |
| `ttlMs` 大于零，`cacheScope` 为 `private` | 每个请求都重新列出，因为清单可能因调用方而异。 | 由共享客户端在 `ttlMs` 期间保留。 |

> [!quote]- 英文原文
> The tools of a modern connection are listed when a request resolves its tools, and all pages of the listing are read. The server decides whether a listing may be kept for later requests, with the `ttlMs` and the `cacheScope` that it sends with the listing:
>
> | Listing from the server | PER_REQUEST | SHARED |
> | --- | --- | --- |
> | `ttlMs` of zero | Listed again for each request. | Listed again for each request. |
> | `ttlMs` above zero, `cacheScope` of `public` | Kept for the `ttlMs` and used for all requests. | Kept for the `ttlMs` and used for all requests. |
> | `ttlMs` above zero, `cacheScope` of `private` | Listed again for each request, because the listing may differ from caller to caller. | Kept by the shared client for the `ttlMs`. |

使用 `client-scope=CUSTOM` 的连接，其行为与它的客户端所类似的作用域相同：保留下来的客户端（例如为某个用户保留的客户端）会像共享客户端一样，在 `ttlMs` 期间保留 `private` 清单；而为一个请求构建的客户端不保留任何内容。

> [!quote]- 英文原文
> A connection with `client-scope=CUSTOM` behaves like the scope that its clients resemble: a client that is kept, for example for a user, keeps a `private` listing for the `ttlMs` as a shared client does, and a client that is built for one request keeps nothing.

保留的清单只省去 `tools/list` 请求。工具调用始终会通过发起该调用的请求所用的客户端发送到服务器。服务器工具的变更要等到保留清单的 `ttlMs` 过去后才可见；如果连接监听了其服务器的变更，则会立即可见，参见[[MCP 2026-07-28 Connections#变更通知（Change Notifications）|变更通知]]。

> [!quote]- 英文原文
> A kept listing saves only the `tools/list` request. A tool call always goes to the server, through the client of the request that makes it. A change of the server’s tools becomes visible when the `ttlMs` of a kept listing has passed, or at once if the connection listens for the changes of its server, see [[MCP 2026-07-28 Connections#变更通知（Change Notifications）|Change Notifications]].

> [!tip] 提示
> Spring AI 现代服务器除非另有配置，否则会发送为零的 `ttlMs` 和 `private` 的 `cacheScope`，因此默认情况下它的工具在每个请求时都会重新列出。如果服务器向所有调用方提供相同的工具，请在服务器上同时设置 `spring.ai.mcp.server.modern.list-ttl` 和 `spring.ai.mcp.server.modern.list-cache-scope=PUBLIC`，参见[[MCP 2026-07-28 Servers#配置属性（Configuration Properties）|其配置属性]]。

> [!quote]- 英文原文
> A Spring AI modern server sends a `ttlMs` of zero and a `cacheScope` of `private` unless configured otherwise, so by default its tools are listed for each request. If the server offers the same tools to every caller, set both `spring.ai.mcp.server.modern.list-ttl` and `spring.ai.mcp.server.modern.list-cache-scope=PUBLIC` on the server, see [[MCP 2026-07-28 Servers#配置属性（Configuration Properties）|its configuration properties]].

> [!note] 说明
> `PER_REQUEST` 连接无法保留 `private` 清单，即使服务器通过大于零的 `ttlMs` 允许这样做。此类连接会记录一次 `INFO` 消息。如果应用以单一身份调用服务器，请为该连接设置 `client-scope=SHARED`。要为每个用户保留清单，请设置 `client-scope=CUSTOM`，参见[[MCP 2026-07-28 Connections#自定义客户端作用域（Custom Client Scope）|自定义客户端作用域]]。

> [!quote]- 英文原文
> A `PER_REQUEST` connection cannot keep a `private` listing, even when the server allows it with a `ttlMs` above zero. An `INFO` message is logged once for such a connection. If the application calls the server under a single identity, set `client-scope=SHARED` for the connection. To keep the listing for each user, set `client-scope=CUSTOM`, see [[MCP 2026-07-28 Connections#自定义客户端作用域（Custom Client Scope）|Custom Client Scope]].

## 变更通知（Change Notifications）

现代服务器通过监听流（客户端保持打开的长生命周期请求）报告其工具的变更。设置了 `listen=true` 的连接会有这样的流，并且一旦服务器报告其工具发生变化，该连接保留的工具清单就会被丢弃：

> [!quote]- 英文原文
> A modern server reports the changes of its tools on a listen stream, a long-lived request that the client keeps open. A connection that sets `listen=true` has such a stream, and a kept tool listing of that connection is dropped as soon as the server reports that its tools changed:

```yaml
spring:
  ai:
    mcp:
      client:
        streamable-http:
          connections:
            tickets:
              url: http://localhost:8080
              protocol: MODERN
              listen: true
```

该流在应用启动后打开，不会等待服务器。无法连接或不提供监听流的服务器不会导致启动失败。已结束或无法打开的流会在一秒后再次打开。如果再次失败，之后每次尝试的等待时间是前一次的两倍，最长不超过 `spring.ai.mcp.client.modern.unreachable-cool-down` 指定的时间。一旦流保持连接达到该时间，暂停计数就会重置。因此短暂中断会很快恢复；而对于始终不可用或不提供监听流的服务器，询问频率不会高于其工具清单的询问频率。每当流建立或已建立的流结束时，保留的清单都会被丢弃，因为可能有变更未被报告。无法建立的流不会影响保留的清单。无论有没有流，清单的 `ttlMs` 仍然是变更可能被忽略的最长时间。

> [!quote]- 英文原文
> The stream is opened when the application has started, without waiting for the server. A server that cannot be reached, or that does not serve listen streams, does not fail the startup. A stream that ended or that could not be opened is opened again after one second. If that fails as well, each further attempt waits twice as long as the previous one, up to the `spring.ai.mcp.client.modern.unreachable-cool-down` time. The pauses start over once a stream has stayed up for that time. A short interruption is therefore over quickly, and a server that stays away, or that does not serve listen streams, is not asked more often than its tool listing would ask it. Whenever a stream is established, or an established stream ends, the kept listing is dropped, because changes may have gone unreported. A stream that cannot be established leaves the kept listing alone. The `ttlMs` of a listing remains the longest time a change can go unnoticed, with or without a stream.

没有 `listen=true` 的连接不会打开任何流，启动时也不会向其服务器发送任何内容。只有工具清单会被保留的连接，监听才划算：具有 public 清单的连接、使用 `client-scope=SHARED` 的连接，或者使用会保留客户端的 `CUSTOM` 作用域的连接。该属性适用于通过属性配置的现代连接。旧版连接设置该属性时会记录一条警告；应用以 `NamedModernClientMcpTransport` bean 提供的连接不会监听。

> [!quote]- 英文原文
> A connection without `listen=true` opens no stream, and nothing is sent to its server at startup. Listening only pays off for a connection whose tool listing is kept: one with a public listing, one with `client-scope=SHARED`, or one with a `CUSTOM` scope that keeps its clients. The property applies to the modern connections that are configured with properties. A warning is logged for a legacy connection that sets it, and a connection that the application contributes as a `NamedModernClientMcpTransport` bean does not listen.

应用可以通过 `SyncModernMcpChangeListener` bean 自行获知变更：

> [!quote]- 英文原文
> An application can hear about the changes itself with a `SyncModernMcpChangeListener` bean:

```java
@Bean
SyncModernMcpChangeListener toolChangeLogger() {
    return (connection, event) -> logger.info("The server of {} reported {}", connection.name(), event);
}
```

应用也可以自行定义 `SyncModernMcpChangeSubscriber` bean，以选择哪些连接拥有监听流。

> [!quote]- 英文原文
> It can also define the `SyncModernMcpChangeSubscriber` bean itself, to choose the connections that have a listen stream.

> [!important] 重要
> 监听流属于应用，而不属于调用方。它在任何请求之外由自己的客户端打开；使用 `client-scope=SHARED` 时则由共享客户端打开，因此 `transportContextProvider` 和 `McpHttpRequestCustomizer` bean 在流中看不到调用方。服务器必须使用应用的凭据（或不使用凭据）接受该流。从安全上下文等位置读取调用方的客户端自定义器必须能够处理没有调用方的情况。

> [!quote]- 英文原文
> A listen stream belongs to the application, not to a caller. It is opened outside of any request, by a client of its own or, with `client-scope=SHARED`, by the shared client, so a `transportContextProvider` and the `McpHttpRequestCustomizer` beans see no caller for it. The server must accept the stream with the credentials of the application, or with none. A client customizer that reads the caller, for example from the security context, must cope with there being none.

[[MCP Client#MCP 客户端注解（MCP Client Annotations）|MCP 客户端注解]]中描述的 `@McpToolListChanged`、`@McpPromptListChanged` 和 `@McpResourceListChanged` 方法会对设置了 `listen=true` 的现代连接调用。如果有方法想获知提示词和资源列表的变化，该流也会监听这些变化。指定了未设置 `listen=true` 的现代连接的方法不会被调用，启动时会记录一条警告。返回 `Mono` 的方法同样如此，因为同步客户端类型只调用同步方法。异步客户端类型则调用响应式方法，参见[[MCP 2026-07-28 Connections#响应式变更通知（Reactive Change Notifications）|响应式变更通知]]。

> [!quote]- 英文原文
> The `@McpToolListChanged`, `@McpPromptListChanged` and `@McpResourceListChanged` methods described in [[MCP Client#MCP 客户端注解（MCP Client Annotations）|MCP Client Annotations]] are called for a modern connection that sets `listen=true`. The stream then also listens for the changes of the prompts and of the list of resources, if a method wants to hear about them. A method that names a modern connection without `listen=true` is not called, and a warning is logged at startup. The same holds for a method that returns a `Mono`, as the synchronous client type calls synchronous methods only. The asynchronous client type calls the reactive methods instead, see [[MCP 2026-07-28 Connections#响应式变更通知（Reactive Change Notifications）|Reactive Change Notifications]].

```java
@McpToolListChanged(clients = { "billing", "tickets" })
public void toolsChanged(List<McpSchema.Tool> tools) {
    logger.info("The server now has {} tools", tools.size());
}
```

同一个方法可以同时服务于两种协议的连接，并且可以采用任一协议 schema 类型来接收列表。现代服务器报告的变更不携带列表，因此会先列出工具、提示词或资源。它们是为应用而列出的，正如监听流是为应用打开的一样：对每个调用方给出不同应答的服务器，会在没有调用方的情况下被询问。方法所用 schema 类型不接受的工具、提示词或资源（例如旧版类型中没有名称的资源）会被排除在列表之外并记录日志。

> [!quote]- 英文原文
> One method serves the connections of both protocols, and it may take the list in the schema type of either one. The change that a modern server reports carries no list, so the tools, prompts or resources are listed first. They are listed for the application, as the listen stream is opened for it: a server that answers each caller differently is asked without a caller. A tool, prompt or resource that the schema type of the method does not accept, such as a resource without a name for the legacy type, is left out of the list and logged.

这些方法会在两种情况下被调用：

- **报告了变更：** 服务器报告其工具、提示词或资源列表发生了变化。

- **流重新建立：** 某个流已经结束，新的流又建立起来。在此期间服务器做了什么并未被报告（例如它带着其他工具重启了），因此会用当前列表调用这些方法。

> [!quote]- 英文原文
> The methods are called in two cases:
>
> - **Reported change:** the server reports that its tools, prompts or list of resources changed.
>
> - **Stream established again:** a stream had ended and a new one is established. What the server did in between was not reported, as when it is restarted with other tools, so the methods are called with the current lists.

连接的第一个流不会触发这些方法，服务器不可达期间也不会触发。方法在工具回调提供方丢弃保留的清单之后调用，因此当它向提供方请求工具时，得到的是新的工具。

> [!quote]- 英文原文
> They are not called for the first stream of a connection, and not while the server cannot be reached. A method is called after the tool callback provider has dropped its kept listing, so it gets the new tools when it asks the provider for them.

> [!note] 说明
> 如果应用提供了 `SyncModernMcpChangeSubscriber` bean，则这些方法会针对该订阅者的连接被调用，并且由订阅者决定流是否监听提示词和资源：参见它的 `connection(connection, promptsChanged, resourcesChanged)` 构建器方法。

> [!quote]- 英文原文
> With a `SyncModernMcpChangeSubscriber` bean of the application the methods are called for the connections of that subscriber, and the subscriber decides whether a stream listens for prompts and resources: see its `connection(connection, promptsChanged, resourcesChanged)` builder method.

## 工具名称与过滤（Tool Names and Filtering）

现代连接的工具命名为 `<connection>_<tool>`，例如 `tickets` 连接的 `search` 工具为 `tickets_search`。不允许出现在工具名称中的字符会被移除，连字符变为下划线。超过 64 个字符的名称会保留开头（包含连接名），并以由连接名和工具名派生出的八个字符结尾，这样两个较长的名称仍能保持不同。定义一个 `McpModernToolNamePrefixGenerator` bean 可以为工具另行命名：

> [!quote]- 英文原文
> The tools of a modern connection are named `<connection>_<tool>`, for example `tickets_search` for the `search` tool of the `tickets` connection. Characters that are not allowed in a tool name are removed, and hyphens become underscores. A name longer than 64 characters keeps its beginning, with the connection name, and ends in eight characters that are derived from the connection name and the tool name, so that two long names stay different. Define a `McpModernToolNamePrefixGenerator` bean to name the tools differently:

```java
@Bean
McpModernToolNamePrefixGenerator modernToolNames() {
    return McpModernToolNamePrefixGenerator.noPrefix();
}
```

在旧版工具和现代工具之中，如果最终有两个工具名称相同，工具解析会以 `IllegalStateException` 失败。

> [!quote]- 英文原文
> Two tools that end up with the same name, among the legacy and the modern tools together, fail the resolution of the tools with an `IllegalStateException`.

`McpModernToolFilter` bean 决定暴露现代连接的哪些工具。它接收连接（及其名称）和工具：

> [!quote]- 英文原文
> A `McpModernToolFilter` bean decides which tools of the modern connections are exposed. It receives the connection, with its name, and the tool:

```java
@Bean
McpModernToolFilter modernToolFilter() {
    return (connection, tool) -> !(connection.name().equals("tickets") && tool.name().startsWith("admin_"));
}
```

[[MCP Tool Callbacks#工具过滤（Tool Filtering）|工具过滤]]和[[MCP Tool Callbacks#工具名称前缀生成（Tool Name Prefix Generation）|工具名称前缀生成]]中描述的 `McpToolFilter` 和 `McpToolNamePrefixGenerator` bean 接收的是旧版协议的类型，不适用于现代连接：

- 如果应用定义了 `McpToolFilter` bean 并且有现代连接，它还必须定义 `McpModernToolFilter` bean，否则会启动失败。`McpModernToolFilter.acceptAll()` 会暴露所有工具。

- 如果定义了自定义的 `McpToolNamePrefixGenerator` bean 却没有 `McpModernToolNamePrefixGenerator` bean，会记录一条警告，而现代工具仍保持其 `<connection>_<tool>` 名称。

> [!quote]- 英文原文
> The `McpToolFilter` and `McpToolNamePrefixGenerator` beans described in [[MCP Tool Callbacks#工具过滤（Tool Filtering）|Tool Filtering]] and [[MCP Tool Callbacks#工具名称前缀生成（Tool Name Prefix Generation）|Tool Name Prefix Generation]] take the types of the legacy protocol and do not apply to modern connections:
>
> - An application that defines a `McpToolFilter` bean and has a modern connection must define a `McpModernToolFilter` bean as well, otherwise it fails to start. `McpModernToolFilter.acceptAll()` exposes all tools.
>
> - A custom `McpToolNamePrefixGenerator` bean without a `McpModernToolNamePrefixGenerator` bean logs a warning, and the modern tools keep their `<connection>_<tool>` names.

请只定义一个 `McpModernToolFilter` bean 和一个 `McpModernToolNamePrefixGenerator` bean。同一类型的多个 bean 会导致启动失败，除非其中一个标记为 `@Primary`，这样过滤器就不会在无人察觉的情况下被丢弃。

> [!quote]- 英文原文
> Define a single `McpModernToolFilter` bean and a single `McpModernToolNamePrefixGenerator` bean. Several beans of one of these types fail the startup unless one of them is marked as `@Primary`, so that a filter is never dropped without notice.

`ToolContextToMcpMetaConverter` bean 对两种协议都适用。对于现代工具调用，`progressToken` 条目以及键以 `io.modelcontextprotocol/` 开头的条目会被排除，因为客户端会自行设置它们。

> [!quote]- 英文原文
> The `ToolContextToMcpMetaConverter` bean applies to both protocols. For a modern tool call, the `progressToken` entry and the entries whose key starts with `io.modelcontextprotocol/` are left out, because the client sets them itself.

## 信息征询与进度处理器（Elicitation and Progress Handlers）

[[MCP Client#MCP 客户端注解（MCP Client Annotations）|MCP 客户端注解]]中描述的 `@McpElicitation` 和 `@McpProgress` 方法也服务于现代连接。一个方法服务于其 `clients` 属性指名的连接，不管它们使用哪种协议，因此一个方法可以同时应答旧版服务器和现代服务器：

> [!quote]- 英文原文
> The `@McpElicitation` and `@McpProgress` methods described in [[MCP Client#MCP 客户端注解（MCP Client Annotations）|MCP Client Annotations]] serve modern connections as well. A method serves the connections that its `clients` attribute names, whichever protocol they speak, so one method can answer a legacy and a modern server:

```java
@McpElicitation(clients = { "billing", "tickets" })
public ElicitResult confirm(ElicitRequest request) {
    boolean confirmed = askUser(request.message());
    return new ElicitResult(confirmed ? Action.ACCEPT : Action.DECLINE, Map.of("confirmed", confirmed));
}

@McpProgress(clients = { "billing", "tickets" })
public void progress(ProgressNotification notification) {
    logger.info("{} of {}: {}", notification.progress(), notification.total(), notification.message());
}
```

处理器方法可以采用旧版协议的 schema 类型（`io.modelcontextprotocol.spec.McpSchema`），如上所示，也可以采用现代修订版的类型（`io.modelcontextprotocol.modern.McpSchema`）。请求或通知会被转换为方法接收的类型，方法的应答再转换回去，但有两个限制：

- 接收旧版类型的方法可以应答现代连接的表单信息征询（form elicitation）请求，但不能应答其 URL 信息征询请求，因为旧版的 `ElicitUrlRequest` 要求一个现代协议没有的 `elicitationId`。要应答现代连接的 URL 请求，请接收现代的 `ElicitUrlRequest` 或现代的 `ElicitRequest`。

- 旧版 `ElicitResult` 的 `_meta` 不会发送给现代服务器，因为现代服务器的结果没有这个字段。

> [!quote]- 英文原文
> A handler method may take the schema types of the legacy protocol (`io.modelcontextprotocol.spec.McpSchema`), as above, or those of the modern revision (`io.modelcontextprotocol.modern.McpSchema`). The request or notification is converted to the type that the method takes, and the answer of the method is converted back, with two limits:
>
> - A method that takes the legacy types answers the form elicitation requests of a modern connection but not its URL elicitation requests, because the legacy `ElicitUrlRequest` requires an `elicitationId` that the modern protocol does not have. To answer the URL requests of a modern connection, take the modern `ElicitUrlRequest` or the modern `ElicitRequest`.
>
> - The `_meta` of a legacy `ElicitResult` is not sent to a modern server, whose result has none.

一个连接可以有一个处理表单请求的 `@McpElicitation` 方法，以及一个处理 URL 请求的方法，例如一个接收 `ElicitFormRequest` 的方法和一个接收现代 `ElicitUrlRequest` 的方法。接收通用 `ElicitRequest` 的方法表示两种请求，因此它必须是它所指名连接的唯一信息征询方法。旧版连接声明其方法所接受的请求类型：表单信息征询，以及当某个方法只接收 URL 请求时也声明 URL 信息征询。

> [!quote]- 英文原文
> A connection can have one `@McpElicitation` method for form requests and one for URL requests, for example a method that takes `ElicitFormRequest` and a method that takes the modern `ElicitUrlRequest`. A method that takes the general `ElicitRequest` stands for both kinds of request, so it must be the only elicitation method of the connections that it names. A legacy connection declares the kinds of request that its methods take: form elicitation, and also URL elicitation when one of its methods takes URL requests only.

现代客户端声明其拥有处理器的信息征询模式，并且只有在拥有进度处理器时才会向服务器请求进度。因此，对于没有表单信息征询处理器（由 `@McpElicitation` 方法或客户端自定义器设置）的连接，要求表单信息征询的服务器工具会被拒绝。

> [!quote]- 英文原文
> A modern client declares the elicitation modes that it has a handler for, and it asks the server for progress only when it has a progress handler. A server tool that requires form elicitation is therefore refused for a connection that has no form elicitation handler, set by an `@McpElicitation` method or by a client customizer.

在现代连接上，信息征询不是来自服务器的一个请求。服务器在工具调用应答中给出它所需的输入，客户端调用处理器，然后带着答案再次发送工具调用。信息征询处理器在调用工具的线程上运行，而进度处理器在另一个线程上运行。

> [!quote]- 英文原文
> On a modern connection an elicitation is not a request from the server. The server answers the tool call with the input that it needs, the client calls the handler, and it sends the tool call again with the answer. The elicitation handler runs on the thread that calls the tool, and a progress handler runs on another thread.

处理器方法可以额外接收它所服务的工具调用的 `ToolContext` 作为参数。对于现代连接，处理器是按每次工具调用设置的，因此方法可以知道该请求属于哪次调用，从而属于哪个用户：

> [!quote]- 英文原文
> A handler method can take the `ToolContext` of the tool call that it serves, as an additional parameter. For a modern connection the handlers are set for each tool call, so the method knows which call, and therefore which user, the request belongs to:

```java
@McpElicitation(clients = "tickets")
public ElicitResult confirm(ElicitFormRequest request, ToolContext toolContext) {
    String user = (String) toolContext.getContext().get("user");
    boolean confirmed = askUser(user, request.message());
    return confirmed ? ElicitResult.accept(Map.of("confirmed", true)) : ElicitResult.decline();
}
```

应用随请求提供工具上下文，例如 `chatClient.prompt(…​).toolContext(Map.of("user", userName))`。这对流式响应也适用，此时处理器并不在请求的线程上运行。当请求不属于 Spring AI 发起的工具调用时，`ToolContext` 为 `null`：例如旧版连接（其信息征询请求和进度通知并不与某个工具调用绑定），以及应用直接使用的现代客户端。

> [!quote]- 英文原文
> The application supplies the tool context with the request, for example `chatClient.prompt(…​).toolContext(Map.of("user", userName))`. This also works for a streaming response, where the handler does not run on the thread of the request. The `ToolContext` is `null` when the request does not belong to a tool call that Spring AI makes: for a legacy connection, whose elicitation requests and progress notifications are not tied to a tool call, and for a modern client that the application uses directly.

> [!important] 重要
> `ToolContext` 的条目也会随工具调用的 `_meta` 一起发送给服务器，除非 `ToolContextToMcpMetaConverter` bean 另有决定。如果工具上下文含有服务器不应当看到的数据，请定义一个 `ToolContextToMcpMetaConverter.noOp()` bean，参见[[MCP Tool Callbacks#工具上下文到 MCP 元数据转换器（Tool Context to MCP Meta Converter）|工具上下文到 MCP 元数据的转换器]]。

> [!quote]- 英文原文
> The entries of the `ToolContext` are also sent to the server, in the `_meta` of the tool call, unless a `ToolContextToMcpMetaConverter` bean decides otherwise. Define a `ToolContextToMcpMetaConverter.noOp()` bean if the tool context holds data that the server must not see, see [[MCP Tool Callbacks#工具上下文到 MCP 元数据转换器（Tool Context to MCP Meta Converter）|Tool Context to MCP Meta Converter]].

对于连接的工具调用，指名该连接的注解方法优先于通过 `McpClientCustomizer<McpClient.SyncBuilder>` bean 设置的处理器。对于没有任何注解方法指名的连接，请在自定义器中设置 `formElicitation(…​)`、`urlElicitation(…​)` 或 `progress(…​)`。

> [!quote]- 英文原文
> For the tool calls of a connection, the annotated methods that name it take precedence over handlers set by a `McpClientCustomizer<McpClient.SyncBuilder>` bean. Set `formElicitation(…​)`, `urlElicitation(…​)` or `progress(…​)` in a customizer for the connections that no annotated method names.

`SyncModernMcpToolCallCustomizer` bean 会结合该次调用的 `ToolContext` 自定义现代连接的每次工具调用。这类 bean 按顺序应用，时机在为该调用设置注解处理器之后，因此它们可以为某次调用替换处理器，或设置其他依赖该调用的内容，例如超时：

> [!quote]- 英文原文
> A `SyncModernMcpToolCallCustomizer` bean customizes each tool call of the modern connections, with the `ToolContext` of that call. Such beans are applied in their order, after the annotated handlers are set for the call, so they can replace a handler for one call or set anything else that depends on the call, such as a timeout:

```java
@Bean
SyncModernMcpToolCallCustomizer reportTimeout() {
    return (connection, toolSpec, toolContext) -> connection.name().equals("reports")
            ? toolSpec.roundTimeout(Duration.ofMinutes(5)) : toolSpec;
}
```

指名了现代连接却无法为其服务的处理器方法会在启动时以警告的形式报告，例如只接收旧版 `ElicitUrlRequest` 的 `@McpElicitation` 方法，或者不是同步的处理器方法。

> [!quote]- 英文原文
> A handler method that names a modern connection but cannot serve it is reported with a warning at startup, for example an `@McpElicitation` method that takes only the legacy `ElicitUrlRequest`, or a handler method that is not synchronous.

> [!note] 说明
> `@McpSampling` 和 `@McpLogging` 方法不会对现代连接调用，启动时会为它们记录一条警告。现代客户端既不支持 sampling，也不支持 logging。关于 `@McpToolListChanged`、`@McpPromptListChanged` 和 `@McpResourceListChanged` 方法，请参见[[MCP 2026-07-28 Connections#变更通知（Change Notifications）|变更通知]]。

> [!quote]- 英文原文
> `@McpSampling` and `@McpLogging` methods are not called for a modern connection, and a warning is logged at startup for them. The modern client supports neither sampling nor logging. For the `@McpToolListChanged`, `@McpPromptListChanged` and `@McpResourceListChanged` methods see [[MCP 2026-07-28 Connections#变更通知（Change Notifications）|Change Notifications]].

## 异步客户端类型（Asynchronous Client Type）

使用 `spring.ai.mcp.client.type=ASYNC` 时，现代连接使用 MCP Java SDK 的异步客户端，`AsyncMcpToolCallbackProvider` bean 会在旧版客户端的工具之外同时返回它们的工具。连接属性相同：`protocol`、`client-scope`、`listen` 以及全局的 `spring.ai.mcp.client.modern` 属性。

> [!quote]- 英文原文
> With `spring.ai.mcp.client.type=ASYNC` the modern connections use the asynchronous client of the MCP Java SDK, and the `AsyncMcpToolCallbackProvider` bean returns their tools next to those of the legacy clients. The connection properties are the same: `protocol`, `client-scope`, `listen` and the global `spring.ai.mcp.client.modern` properties.

工具仍然通过 `ToolCallback` 契约来解析和调用，该契约会阻塞直到结果返回，参见[[MCP 2026-07-28 Connections#阻塞式调用（Blocking Calls）|阻塞式调用]]。

> [!quote]- 英文原文
> The tools are still resolved and called through the `ToolCallback` contract, which blocks until the result is there, see [[MCP 2026-07-28 Connections#阻塞式调用（Blocking Calls）|Blocking Calls]].

用于自定义连接的 bean 都有对应的异步版本：

| 同步类型 | 异步类型 | 用途 |
| --- | --- | --- |
| `McpClientCustomizer<McpClient.SyncBuilder>` | `McpClientCustomizer<McpClient.AsyncBuilder>` | 自定义每个客户端。 |
| `SyncModernMcpClientScope` | `AsyncModernMcpClientScope` | 为 `client-scope=CUSTOM` 的连接选择请求所用的客户端。 |
| `SyncModernMcpToolCallCustomizer` | `AsyncModernMcpToolCallCustomizer` | 自定义每次工具调用。 |
| 客户端的 `transportContextProvider` | `AsyncModernMcpTransportContextProvider` | 提供请求的调用方。 |
| `SyncModernMcpChangeListener` | `AsyncModernMcpChangeListener` | 获知服务器报告的变更。 |
| `SyncModernMcpChangeSubscriber` | `AsyncModernMcpChangeSubscriber` | 保持监听流打开。 |

> [!quote]- 英文原文
> The beans that customize a connection have asynchronous counterparts:
>
> | Synchronous type | Asynchronous type | Purpose |
> | --- | --- | --- |
> | `McpClientCustomizer<McpClient.SyncBuilder>` | `McpClientCustomizer<McpClient.AsyncBuilder>` | Customizes each client. |
> | `SyncModernMcpClientScope` | `AsyncModernMcpClientScope` | Selects the client of a request for a connection with `client-scope=CUSTOM`. |
> | `SyncModernMcpToolCallCustomizer` | `AsyncModernMcpToolCallCustomizer` | Customizes each tool call. |
> | `transportContextProvider` of the client | `AsyncModernMcpTransportContextProvider` | Supplies the caller of a request. |
> | `SyncModernMcpChangeListener` | `AsyncModernMcpChangeListener` | Hears about the changes that the servers report. |
> | `SyncModernMcpChangeSubscriber` | `AsyncModernMcpChangeSubscriber` | Keeps the listen streams open. |

`McpModernToolFilter`、`McpModernToolNamePrefixGenerator` 和 `McpHttpRequestCustomizer` bean 对两种类型都适用。

> [!quote]- 英文原文
> `McpModernToolFilter`, `McpModernToolNamePrefixGenerator` and the `McpHttpRequestCustomizer` beans apply to both types.

### 身份（Identity）

异步客户端不持有调用方。它从 Reactor 上下文中读取每个请求的调用方，而解析工具是一次不带调用方的阻塞调用。请定义一个 `AsyncModernMcpTransportContextProvider` bean 来提供调用方：

> [!quote]- 英文原文
> An asynchronous client holds no caller. It reads the caller of each request from the Reactor context, and resolving the tools is a blocking call without one. Define an `AsyncModernMcpTransportContextProvider` bean to supply the caller:

```java
@Bean
AsyncModernMcpTransportContextProvider callerProvider() {
    // Called when the tools are resolved, on the thread that resolves them.
    return connection -> McpTransportContext.create(Map.of("user", CurrentUser.name()));
}
```

每次解析连接的工具时都会询问该 bean，`ChatClient` 对每个请求解析一次。它返回的上下文会随工具清单一起传递，该请求的工具回调会保留它，因此稍后或在另一个线程上运行的工具仍然是为该调用方调用的。`McpHttpRequestCustomizer` bean 像对同步类型那样把上下文转换为 HTTP 头部。

> [!quote]- 英文原文
> The bean is asked each time the tools of a connection are resolved, which a `ChatClient` does once for each request. The context that it returns goes with the tool listing, and the tool callbacks of that request keep it, so a tool that runs later, or on another thread, is still called for that caller. The `McpHttpRequestCustomizer` beans turn the context into HTTP headers, as they do for the synchronous type.

该 bean 是调用方的唯一来源，因此清单和工具调用始终以同一个调用方的名义发出。没有该 bean，或它返回 `McpTransportContext.EMPTY` 时，两者都在没有调用方的情况下发出。

> [!quote]- 英文原文
> The bean is the only source of the caller, so the listing and the tool calls always go out for the same caller. Without the bean, or when it returns `McpTransportContext.EMPTY`, both go out without a caller.

> [!note] 说明
> 聊天调用的 Reactor 上下文中的 `McpTransportContext` 不会被使用。它可能属于别人，例如同一应用的 MCP 服务器正在处理的请求，因此绝不能传递到另一个服务器。

> [!quote]- 英文原文
> A `McpTransportContext` in the Reactor context of the chat call is not used. It may belong to someone else, such as the request that an MCP server of the same application is serving, and must not travel to another server.

> [!warning] 注意
> 如果服务器对不同调用方给出不同应答，请不要将该 bean 与 `client-scope=SHARED` 组合使用。共享客户端会为它的所有请求保留同一份 `private` 工具清单，无论调用方是谁；这种组合会在启动时记录一条警告。请使用 `PER_REQUEST`，或者使用为每个调用方保留一个客户端的 `AsyncModernMcpClientScope` 搭配 `CUSTOM`。

> [!quote]- 英文原文
> Do not combine the bean with `client-scope=SHARED` for a server that answers callers differently. A shared client keeps a `private` tool listing for all its requests, whoever the caller is, and a warning is logged at startup for this combination. Use `PER_REQUEST`, or `CUSTOM` with an `AsyncModernMcpClientScope` that keeps a client for each caller.

### 响应式处理器（Reactive Handlers）

`@McpElicitation` 和 `@McpProgress` 方法同样服务于异步现代连接，如[[MCP 2026-07-28 Connections#信息征询与进度处理器（Elicitation and Progress Handlers）|信息征询与进度处理器]]中所述。在异步客户端类型下它们是响应式方法：信息征询方法返回其结果类型的 `Mono`，进度方法返回 `Mono<Void>`。

> [!quote]- 英文原文
> The `@McpElicitation` and `@McpProgress` methods serve an asynchronous modern connection as well, as described in [[MCP 2026-07-28 Connections#信息征询与进度处理器（Elicitation and Progress Handlers）|Elicitation and Progress Handlers]]. With the asynchronous client type they are reactive methods: an elicitation method returns a `Mono` of its result, and a progress method returns `Mono<Void>`.

```java
@McpElicitation(clients = "tickets")
public Mono<StructuredElicitResult<Confirmation>> confirm(McpSchema.ElicitRequest request, ToolContext toolContext) {
    return askTheUser(toolContext, request.message())
        .map(confirmed -> new StructuredElicitResult<>(ElicitResult.Action.ACCEPT, new Confirmation(confirmed), null));
}

@McpProgress(clients = "tickets")
public Mono<Void> progress(ProgressParams progress) {
    return Mono.fromRunnable(() -> logger.info("{} {}", progress.progress(), progress.message()));
}
```

该示例采用旧版的 schema 类型（`io.modelcontextprotocol.spec.McpSchema`），`StructuredElicitResult` 使用的就是它，因此它只应答表单请求。方法可以采用任一协议的 schema 类型，并可选地接收其所服务的工具调用的 `ToolContext`，与同步方法一样。在异步类型下，一个连接只有一个信息征询方法；接收现代 `ElicitRequest` 的方法可以应答表单请求和 URL 请求。指名了异步现代连接却无法为其服务的方法（例如同步方法）会在启动时以警告的形式报告。

> [!quote]- 英文原文
> The example takes the legacy schema types (`io.modelcontextprotocol.spec.McpSchema`), which `StructuredElicitResult` uses, so it answers form requests only. A method may take the schema types of either protocol and, optionally, the `ToolContext` of the tool call that it serves, as a synchronous method may. A connection has one elicitation method with the asynchronous type; a method that takes the modern `ElicitRequest` answers form and URL requests. A method that names an asynchronous modern connection but cannot serve it, such as a synchronous one, is reported with a warning at startup.

### 响应式变更通知（Reactive Change Notifications）

设置了 `listen=true` 的连接在异步类型下也会保持监听流打开，如[[MCP 2026-07-28 Connections#变更通知（Change Notifications）|变更通知]]中所述。当服务器报告变更时，工具回调提供方会丢弃保留的工具清单，并且会以服务器给出的条目调用响应式的 `@McpToolListChanged`、`@McpPromptListChanged` 和 `@McpResourceListChanged` 方法：

> [!quote]- 英文原文
> A connection that sets `listen=true` keeps a listen stream open with the asynchronous type as well, as described in [[MCP 2026-07-28 Connections#变更通知（Change Notifications）|Change Notifications]]. The tool callback provider drops a kept tool listing when the server reports a change, and the reactive `@McpToolListChanged`, `@McpPromptListChanged` and `@McpResourceListChanged` methods are called with the items of the server:

```java
@McpToolListChanged(clients = "tickets")
public Mono<Void> toolsChanged(List<McpSchema.Tool> tools) {
    return Mono.fromRunnable(() -> logger.info("The tickets server now has {} tools", tools.size()));
}
```

list-changed 方法返回 `Mono<Void>`，并且可以用任一协议的 schema 类型接收列表。

> [!quote]- 英文原文
> A list-changed method returns `Mono<Void>` and may take the list in the schema type of either protocol.

应用可以通过 `AsyncModernMcpChangeListener` bean 自行获知变更，它的方法返回一个 `Mono`，在监听器完成时完成：

> [!quote]- 英文原文
> An application can hear about the changes itself with an `AsyncModernMcpChangeListener` bean, whose methods return a `Mono` that completes when the listener is done:

```java
@Bean
AsyncModernMcpChangeListener toolChangeLogger() {
    return (connection, event) -> Mono.fromRunnable(() -> logger.info("{} reported {}", connection.name(), event));
}
```

监听器和方法是逐个通知的，而一个连接的报告按到达顺序通知：前一个报告的所有监听器都完成后，才会通知下一个报告。监听器不得阻塞。永不完成的 `Mono` 会阻塞该连接后续的报告，包括丢弃其保留的工具清单，因此可能挂起的调用应设置超时。

> [!quote]- 英文原文
> The listeners and the methods are told one after the other, and the reports of a connection are told in the order they arrive: the next report is told when all listeners are done with the previous one. A listener must not block. A `Mono` that never completes holds up the later reports of its connection, the dropping of its kept tool listing included, so give a call that may hang a timeout.

在这里监听流同样属于应用：不会向 `AsyncModernMcpTransportContextProvider` bean 询问调用方，list-changed 方法所需的条目也在没有调用方的情况下列出。指名了异步现代连接的同步 list-changed 方法不会被调用，启动时会记录一条警告。

> [!quote]- 英文原文
> The listen stream belongs to the application here as well: the `AsyncModernMcpTransportContextProvider` bean is not asked for it, and the items for the list-changed methods are listed without a caller. A synchronous list-changed method that names an asynchronous modern connection is not called, and a warning is logged at startup.

## 阻塞式调用（Blocking Calls）

解析现代连接的工具会从服务器列出工具，而 `ToolCallbackProvider` 契约使这在两种客户端类型下都是阻塞调用。因此它必须发生在可以阻塞的线程上。在非阻塞线程（例如 WebFlux 应用的事件循环）上，它会以指明连接和线程的 `IllegalStateException` 失败。

> [!quote]- 英文原文
> Resolving the tools of a modern connection lists them from the server, and the `ToolCallbackProvider` contract makes that a blocking call, with both client types. It must therefore happen on a thread that may block. On a non-blocking thread, such as the event loop of a WebFlux application, it fails with an `IllegalStateException` that names the connection and the thread.

`ChatClient` 在调用开始时解析工具，因此请在可以阻塞的线程上启动它：

> [!quote]- 英文原文
> A `ChatClient` resolves the tools when the call is started, so start it on a thread that may block:

```java
Flux<String> answer = Flux.defer(() -> chatClient.prompt(question).stream().content())
    .subscribeOn(Schedulers.boundedElastic());
```

提供方保留的清单（在 `cacheScope=PUBLIC` 的 `ttlMs` 期间）不需要请求，也不需要阻塞调用。对于同步客户端类型，如果清单由比请求存活更久的客户端保留（`client-scope=SHARED` 或会保留客户端的 `CUSTOM` 作用域），情况也是如此。工具调用本身在 Spring AI 执行工具的线程上运行，这些线程可以阻塞。

> [!quote]- 英文原文
> A listing that the provider keeps, for a `ttlMs` with `cacheScope=PUBLIC`, needs no request and no blocking call. With the synchronous client type the same holds for a listing that a client that outlives the request keeps, with `client-scope=SHARED` or a `CUSTOM` scope that keeps its clients. The tool calls themselves run on the threads that Spring AI executes tools on, which may block.

自行执行工具的应用也必须在可以阻塞的线程上这样做。在异步客户端类型下，非阻塞线程上的工具调用会在向服务器发送任何内容之前就以 `IllegalStateException` 失败。该失败不是工具错误，因此不会要求模型重试。

> [!quote]- 英文原文
> An application that executes the tools itself must do so on a thread that may block as well. With the asynchronous client type a tool call on a non-blocking thread fails with an `IllegalStateException` before anything is sent to the server. The failure is not a tool error, so the model is not asked to try again.

## 连接超时（Connect Timeout）

建立连接的时间受传输的连接超时限制，而不是 `spring.ai.mcp.client.request-timeout`。MCP Java SDK 中该值默认为 10 秒。没有对应的属性。请通过 `McpClientCustomizer<HttpClientMcpTransport.Builder>` bean 设置它，该 bean 会收到连接的名称：

> [!quote]- 英文原文
> The time to establish a connection is limited by the connect timeout of the transport, not by `spring.ai.mcp.client.request-timeout`. It defaults to 10 seconds in the MCP Java SDK. There is no property for it. Set it with a `McpClientCustomizer<HttpClientMcpTransport.Builder>` bean, which receives the name of the connection:

```java
@Bean
McpClientCustomizer<HttpClientMcpTransport.Builder> connectTimeoutCustomizer() {
    return (name, builder) -> builder.connectTimeout(Duration.ofSeconds(2));
}
```

连接超时决定请求要等待一个主机不应答的服务器多久。第一个解析工具的请求会等待连接超时，之后服务器会在 `unreachable-cool-down` 期间被搁置。较小的连接超时可以缩短这第一次等待。

> [!quote]- 英文原文
> The connect timeout decides how long a request waits for a server whose host does not answer. The first request that resolves the tools waits for the connect timeout, and the server is then left alone for the `unreachable-cool-down` time. A lower connect timeout shortens that first wait.

> [!note] 说明
> 请在传输构建器上设置连接超时。通过 `customizeClient(…​)` 或 `clientBuilder(…​)` 在 JDK `HttpClient` 构建器上设置的连接超时会被传输的值覆盖。

> [!quote]- 英文原文
> Set the connect timeout on the transport builder. A connect timeout set on the JDK `HttpClient` builder through `customizeClient(…​)` or `clientBuilder(…​)` is replaced by the value of the transport.

## STDIO 连接（STDIO Connections）

设置 `protocol=MODERN` 的 STDIO 连接与 Streamable-HTTP 连接一样使用现代协议：

> [!quote]- 英文原文
> A STDIO connection speaks the modern protocol when it sets `protocol=MODERN`, as a Streamable-HTTP connection does:

```yaml
spring:
  ai:
    mcp:
      client:
        stdio:
          connections:
            files:
              command: java
              args:
                - -jar
                - files-mcp-server.jar
              protocol: MODERN
              client-scope: SHARED
              listen: true
```

> [!note] 说明
> 现代 STDIO 连接从 Spring AI `2.1.1` 开始可用。未设置 `protocol` 属性的 STDIO 连接仍使用旧版协议。

> [!quote]- 英文原文
> Modern STDIO connections are available since Spring AI `2.1.1`. A STDIO connection without the `protocol` property stays on the legacy protocol.

`command`、`args` 和 `env` 属性与所有 STDIO 连接相同，参见 [[Client Transports#Stdio 传输属性（Stdio Transport Properties）|Stdio 传输属性]]，其中的 Windows 建议也同样适用。`servers-configuration` 文件中的连接也可以采用现代协议：其条目接收 `protocol`、`clientScope` 和 `listen` 键。文件中的值以大写形式书写，例如 `"protocol": "MODERN"`。现代 STDIO 连接不能与现代 Streamable-HTTP 连接同名：这会导致启动失败，因为名称决定连接的设置并作为工具的前缀。

> [!quote]- 英文原文
> The `command`, `args` and `env` properties are those of every STDIO connection, see [[Client Transports#Stdio 传输属性（Stdio Transport Properties）|Stdio Transport Properties]], and the Windows advice there applies as well. A connection of the `servers-configuration` file can be modern too: its entry takes the `protocol`, `clientScope` and `listen` keys. In the file the values are written in upper case, as in `"protocol": "MODERN"`. A modern STDIO connection cannot have the name of a modern Streamable-HTTP connection: that fails the startup, because the name selects the settings of a connection and prefixes its tools.

现代 STDIO 连接在以下方面与 Streamable-HTTP 连接不同：

- **启动：** 服务器进程在应用启动时启动，在应用上下文关闭时结束。无法启动的服务器进程会导致启动失败。

- **客户端作用域：** 与所有现代连接一样，默认是 `PER_REQUEST`，因此每个聊天请求都会列出一次工具。本地服务器进程通常以应用的单一身份运行，因此适合 `client-scope=SHARED`：一个客户端保留工具清单，并且 `listen=true` 会在服务器报告变更时将其丢弃。

- **身份：** 没有 HTTP 请求，因此 `McpHttpRequestCustomizer` bean 和 `McpHttpAuthorizationErrorHandler` bean 不适用。请在连接的 `env` 中传入服务器所需的凭据。

- **服务器进程结束：** 它不会再次启动。下一次向服务器请求工具清单时，它的工具会被排除，就像无法连接的服务器一样，而其他连接的工具仍可使用。保留的工具清单（参见[[MCP 2026-07-28 Connections#工具清单（Tool Listings）|工具清单]]）在其 `ttlMs` 过去或被丢弃之前仍会提供工具，但调用其中之一会失败。使用 `listen=true` 时，进程一结束，保留的清单就会被丢弃，因为监听流也随之结束。

> [!quote]- 英文原文
> A modern STDIO connection differs from a Streamable-HTTP one in the following ways:
>
> - **Startup:** the server process is started when the application starts, and ended when the application context is closed. A server process that cannot be started fails the startup.
>
> - **Client scope:** the default is `PER_REQUEST`, as for every modern connection, so the tools are listed once for each chat request. A local server process usually works under the single identity of the application, so `client-scope=SHARED` fits it: one client keeps the tool listing, and `listen=true` drops it when the server reports a change.
>
> - **Identity:** there are no HTTP requests, so the `McpHttpRequestCustomizer` beans and the `McpHttpAuthorizationErrorHandler` bean do not apply. Pass the credentials that the server needs in the `env` of the connection.
>
> - **A server process that ends:** it is not started again. The next tool listing that asks the server leaves its tools out, as those of a server that cannot be reached, and the tools of the other connections stay usable. A kept tool listing, see [[MCP 2026-07-28 Connections#工具清单（Tool Listings）|Tool Listings]], offers the tools until its `ttlMs` has passed or it is dropped, and a call of one of them fails. With `listen=true` the kept listing is dropped as soon as the process ends, because the listen stream ends with it.

`McpClientCustomizer<StdioMcpClientTransport.Builder>` bean 会在启动连接的服务器进程之前自定义其传输。下面的示例把服务器进程写入标准错误的内容（SDK 默认以 `INFO` 级别记录）发送到应用的日志记录器：

> [!quote]- 英文原文
> `McpClientCustomizer<StdioMcpClientTransport.Builder>` beans customize the transport of a connection before its server process is started. The following example sends what the server process writes to its standard error, which the SDK logs at `INFO` level by default, to a logger of the application:

```java
@Bean
McpClientCustomizer<StdioMcpClientTransport.Builder> serverErrorOutput() {
    return (connectionName, builder) -> builder
        .stderrConsumer(line -> logger.debug("[{}] {}", connectionName, line))
        .shutdownTimeout(Duration.ofSeconds(2));
}
```

## 其他传输方式（Other Transports）

要通过自己的传输访问现代服务器，请定义一个 `List<NamedModernClientMcpTransport>` bean。列表中的每个传输都会成为一个现代连接，同一个 `SyncMcpToolCallbackProvider` bean（`type=ASYNC` 时为 `AsyncMcpToolCallbackProvider`）会返回它的工具。该连接为每个请求使用一个客户端，除非通过属性配置的连接具有相同的名称：此时传输会采用该连接的 `client-scope`。

> [!quote]- 英文原文
> To reach a modern server over a transport of your own, define a `List<NamedModernClientMcpTransport>` bean. Each transport in the list becomes a modern connection, and the same `SyncMcpToolCallbackProvider` bean (`AsyncMcpToolCallbackProvider` with `type=ASYNC`) returns its tools. The connection has a client for each request, unless a connection configured with properties has the same name: then the transport takes the `client-scope` of that connection.

下面的示例使用 MCP Java SDK 的 `StdioMcpClientTransport`，通过一对流连接到现代服务器：

> [!quote]- 英文原文
> The following example connects to a modern server over a pair of streams, with the `StdioMcpClientTransport` of the MCP Java SDK:

```java
@Bean
StdioMcpClientTransport pipedTransport(InputStream fromServer, OutputStream toServer) {
    return StdioMcpClientTransport.builder(fromServer, toServer).start();
}

@Bean
List<NamedModernClientMcpTransport> pipedTransports(StdioMcpClientTransport pipedTransport) {
    return List.of(new NamedModernClientMcpTransport("piped", pipedTransport));
}
```

客户端并不拥有它的传输，因此传输是一个独立的 bean。应用上下文关闭时，Spring 会关闭它。

> [!quote]- 英文原文
> A client does not own its transport, so the transport is a bean of its own. Spring closes it when the application context is closed.

**来源**：[MCP 2026-07-28 ("Modern") Connections](https://docs.spring.io/spring-ai/reference/mcp/client/modern.html) · Spring AI 2.1.1 · 译于 2026-12-20
