---
title: MCP 2026-07-28（“Modern”）服务器
source: https://docs.spring.io/spring-ai/reference/mcp/server/modern.html
source_title: MCP 2026-07-28 ("Modern") Servers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 2026-07-28（“Modern”）服务器（MCP 2026-07-28 ("Modern") Servers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

MCP 服务器 Boot starter 可以通过实现 [2026-07-28 MCP 规范修订版](https://modelcontextprotocol.io/specification/2026-07-28) 的服务器，对外暴露你的工具、资源、提示词和补全能力。该修订版对协议进行了重新设计：

> [!quote]- 英文原文
> The MCP server Boot starters can expose your tools, resources, prompts and completions through a server that implements the [2026-07-28 MCP specification revision](https://modelcontextprotocol.io/specification/2026-07-28). This revision is a redesign of the protocol:

- 它是**无状态**的。没有 initialize 握手，也没有会话。每个请求都在其 `_meta` 块中携带协议版本和客户端能力，客户端通过 `server/discover` 了解服务器提供的能力。

- 它**仅支持 POST**。请求的响应是一个 JSON 文档；当处理器在返回结果前推送进度通知时，响应则是短暂存活的 `text/event-stream`。

- 由服务器发起的输入（elicitation、sampling、roots）是**多往返请求**（multi round-trip request，MRTR）。处理器以 `InputRequiredResult` 应答，客户端则携带收集到的 `inputResponses` 和服务器封存的 `requestState` 重试同一次调用。

- 列表变更通知和资源更新通知通过专用的 `subscriptions/listen` 流传递。

- Ping 以及调用中的 elicitation 或 sampling 已不再存在。

- 日志记录已弃用，并且按请求生效：服务器只能在其客户端请求了日志的请求流上发送日志消息，参见[[MCP 2026-07-28 Servers#迁移说明（Migration Notes）|迁移说明]]。

> [!quote]- 英文原文
> - It is **stateless**. There is no initialize handshake and no session. Every request carries the protocol version and the client capabilities in its `_meta` block, and the client learns what the server offers through `server/discover`.
>
> - It is **POST only**. A request is answered with a JSON document, or with a short-lived `text/event-stream` when the handler pushes progress notifications before its result.
>
> - Server-initiated input (elicitation, sampling, roots) is a **multi round-trip request** (MRTR). A handler answers with an `InputRequiredResult`, and the client retries the same call with the collected `inputResponses` and the server’s sealed `requestState`.
>
> - List-changed and resource-updated notifications are delivered over a dedicated `subscriptions/listen` stream.
>
> - Ping and in-call elicitation or sampling no longer exist.
>
> - Logging is deprecated and per request: a server may send log messages only on the stream of a request whose client asked for them, see [[MCP 2026-07-28 Servers#迁移说明（Migration Notes）|Migration Notes]].

通过 `spring.ai.mcp.server.protocol=MODERN` 选择现代服务器，它适用于 WebMVC、WebFlux 和 STDIO。你在其他协议中使用的注解 bean 和 `ToolCallback` 都会原样提供服务。

> [!quote]- 英文原文
> The modern server is selected with `spring.ai.mcp.server.protocol=MODERN` and is available for WebMVC, WebFlux and STDIO. The same annotated beans and `ToolCallback`s you use with the other protocols are served unchanged.

> [!note] 说明
> 现代服务器需要 MCP Java SDK `2.2.0` 或更高版本。两种 API 类型都受支持：`spring.ai.mcp.server.type=SYNC`（默认值）调用阻塞式处理器方法，`type=ASYNC` 调用响应式处理器方法，参见[[MCP 2026-07-28 Servers#异步 API 类型（The Asynchronous API Type）|异步 API 类型]]。

> [!quote]- 英文原文
> The modern server requires the MCP Java SDK `2.2.0` line or later. Both API types are supported: `spring.ai.mcp.server.type=SYNC` (the default) serves blocking handler methods, `type=ASYNC` serves reactive ones, see [[MCP 2026-07-28 Servers#异步 API 类型（The Asynchronous API Type）|The Asynchronous API Type]].

## WebMVC 服务器（WebMVC Server）

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    mcp:
      server:
        protocol: MODERN
        modern:
          mcp-endpoint: /mcp
```

## WebFlux 服务器（WebFlux Server）

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webflux</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    mcp:
      server:
        protocol: MODERN
```

## STDIO 服务器（STDIO Server）

```yaml
spring:
  ai:
    mcp:
      server:
        protocol: MODERN
        stdio: true
```

只要应用程序的标准输入处于打开状态，服务器就会一直提供服务。当输入结束——也就是其客户端关闭连接或退出时——服务器便停止提供服务，除非有其他东西让应用继续运行（例如一个 Web 服务器，或 `spring.main.keep-alive=true`），否则应用也会随之结束。

> [!quote]- 英文原文
> The server serves while the standard input of the application is open. When the input ends, which is when its client closes the connection or goes away, the server stops serving, and the application ends unless something else keeps it running, such as a web server or `spring.main.keep-alive=true`.

## 配置属性（Configuration Properties）

通用属性（`spring.ai.mcp.server.name`、`version`、`instructions`、`type`、`capabilities.`、`tool-callback-converter`、`tool-response-mime-type`）以及 MCP 注解扫描器属性，其作用与其他协议相同。`spring.ai.mcp.server.type` 用于选择编程模型：`SYNC`（默认）注册 `McpSync` 原语和内存存储库，`ASYNC` 则注册对应的 `McpAsync*` 版本。

> [!quote]- 英文原文
> The common properties (`spring.ai.mcp.server.name`, `version`, `instructions`, `type`, `capabilities.`, `tool-callback-converter`, `tool-response-mime-type`) and the MCP annotation scanner properties apply as they do for the other protocols. `spring.ai.mcp.server.type` picks the programming model: `SYNC` (the default) registers the `McpSync` primitives and in-memory repositories, `ASYNC` their `McpAsync*` twins.

`spring.ai.mcp.server.tool-callback-converter=false` 会阻止将 `ToolCallback` bean 作为 MCP 工具暴露。它不影响 `@McpTool`、`@McpResource`、`@McpPrompt` 或 `@McpComplete` 方法，这些方法由注解扫描器属性 `spring.ai.mcp.server.annotation-scanner.enabled` 控制。`spring.ai.mcp.server.expose-mcp-client-tools=true` 会重新暴露应用程序各 MCP 客户端的工具；对于现代客户端连接，请先阅读[[MCP 2026-07-28 Connections#^mcp-modern-re-exposed-tools|关于重新暴露工具的警告]]。以下属性专用于现代服务器。`mcp-endpoint`、`keep-alive-interval` 和 `max-request-size` 仅适用于 WebMVC 和 WebFlux 传输，不适用于 STDIO。

> [!quote]- 英文原文
> `spring.ai.mcp.server.tool-callback-converter=false` stops `ToolCallback` beans from being exposed as MCP tools. It does not affect `@McpTool`, `@McpResource`, `@McpPrompt` or `@McpComplete` methods, which are controlled by the annotation scanner property `spring.ai.mcp.server.annotation-scanner.enabled`. `spring.ai.mcp.server.expose-mcp-client-tools=true` re-exposes the tools of the application’s MCP clients; for modern client connections, see the [[MCP 2026-07-28 Connections#^mcp-modern-re-exposed-tools|warning about re-exposed tools]] first. The following properties are specific to the modern server. `mcp-endpoint`, `keep-alive-interval` and `max-request-size` apply to the WebMVC and WebFlux transports only, not to STDIO.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.mcp.server.modern.mcp-endpoint` | 服务器监听的 HTTP 端点（仅 POST）。 | `/mcp` |
| `spring.ai.mcp.server.modern.supported-versions` | 在 `_meta` 中接受、并由 `server/discover` 公布的协议版本。 | `2026-07-28` |
| `spring.ai.mcp.server.modern.discover-ttl` | 客户端可以缓存 `server/discover` 结果的时间。零表示禁用缓存。 | `0` |
| `spring.ai.mcp.server.modern.discover-cache-scope` | 谁可以复用已缓存的 `server/discover` 结果：`PRIVATE` 或 `PUBLIC`。 | `PRIVATE` |
| `spring.ai.mcp.server.modern.list-ttl` | 客户端可以缓存 `tools/list`、`prompts/list`、`resources/list` 和 `resources/templates/list` 结果的时间。 | `0` |
| `spring.ai.mcp.server.modern.list-cache-scope` | 谁可以复用已缓存的列表结果。 | `PRIVATE` |
| `spring.ai.mcp.server.modern.page-size` | 内存存储库提供的每个列表页所含条目的最大数量。未设置时，所有内容都在一页中返回。 | 未设置 |
| `spring.ai.mcp.server.modern.keep-alive-interval` | 流式响应上 keep-alive 注释之间的间隔。零表示禁用 keep-alive。 | `30s` |
| `spring.ai.mcp.server.modern.max-request-size` | 可接受的请求体最大大小。 | `16MB` |
| `spring.ai.mcp.server.modern.request-state-secret` | 用于封存多往返 `requestState` 的密钥，至少 32 字节。负载均衡器后面的每个实例都应设置相同的值。未设置时，会使用每个实例随机生成的密钥，重试则必须到达同一实例。 | - |
| `spring.ai.mcp.server.modern.request-state-ttl` | 封存的 `requestState` 保持有效的时间。 | `10m`（SDK 默认值） |
| `spring.ai.mcp.server.modern.subscriptions` | 是否提供 `subscriptions/listen`。 | `true` |
| `spring.ai.mcp.server.modern.resource-subscribe` | 服务器是否声明支持按资源的订阅（`resources.subscribe`）。 | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.mcp.server.modern.mcp-endpoint` | The HTTP endpoint the server listens on (POST only). | `/mcp` |
> | `spring.ai.mcp.server.modern.supported-versions` | The protocol versions accepted in `_meta` and advertised by `server/discover`. | `2026-07-28` |
> | `spring.ai.mcp.server.modern.discover-ttl` | How long clients may cache the `server/discover` result. Zero disables caching. | `0` |
> | `spring.ai.mcp.server.modern.discover-cache-scope` | Who may reuse a cached `server/discover` result: `PRIVATE` or `PUBLIC`. | `PRIVATE` |
> | `spring.ai.mcp.server.modern.list-ttl` | How long clients may cache `tools/list`, `prompts/list`, `resources/list` and `resources/templates/list` results. | `0` |
> | `spring.ai.mcp.server.modern.list-cache-scope` | Who may reuse cached list results. | `PRIVATE` |
> | `spring.ai.mcp.server.modern.page-size` | Maximum number of entries per list page served by the in-memory repositories. Unset returns everything on one page. | unset |
> | `spring.ai.mcp.server.modern.keep-alive-interval` | Interval between keep-alive comments on streaming responses. Zero disables keep-alives. | `30s` |
> | `spring.ai.mcp.server.modern.max-request-size` | Maximum accepted request body size. | `16MB` |
> | `spring.ai.mcp.server.modern.request-state-secret` | The secret used to seal the multi round-trip `requestState`, at least 32 bytes. Set the same value on every instance behind a load balancer. When unset, a random per-instance key is used and retries must reach the same instance. | - |
> | `spring.ai.mcp.server.modern.request-state-ttl` | How long a sealed `requestState` stays valid. | `10m` (the SDK default) |
> | `spring.ai.mcp.server.modern.subscriptions` | Whether `subscriptions/listen` is served. | `true` |
> | `spring.ai.mcp.server.modern.resource-subscribe` | Whether the server advertises per-resource subscriptions (`resources.subscribe`). | `false` |

## 编程模型（Programming Model）

### 工具、资源、提示词和补全（Tools, Resources, Prompts and Completions）

带有 `@McpTool`、`@McpResource`、`@McpPrompt` 和 `@McpComplete` 方法的 bean，以及 `ToolCallback` 和 `ToolCallbackProvider` bean，其暴露方式与无状态服务器上完全相同。方法保留各自的返回类型。以旧版 `McpSchema` 类为类型的结果在输出时会被转换为现代 schema，因此同一组 bean 可以同时服务于两代服务器。

> [!quote]- 英文原文
> Beans with `@McpTool`, `@McpResource`, `@McpPrompt` and `@McpComplete` methods, as well as `ToolCallback` and `ToolCallbackProvider` beans, are exposed exactly as on the stateless server. Methods keep their return types. Results typed with the legacy `McpSchema` classes are converted to the modern schema on the way out, so one set of beans can serve both server generations.

这种转换是兼容性的下限，而非上限。每种原语也都直接接受现代类型，这些类型会原样传递：

> [!quote]- 英文原文
> The conversion is a compatibility floor, not a ceiling. Every primitive also accepts the modern types directly, and those pass through untouched:

| 原语 | 现代参数 | 现代返回类型 |
| --- | --- | --- |
| `@McpTool` | `McpModernRequestContext`、`McpRequestContext`、`McpSyncNotifier`、`CallToolRequest` | `CallToolOutcome`（`CallToolResult` 或 `InputRequiredResult`） |
| `@McpResource` | `McpModernRequestContext`、`McpRequestContext`、`McpSyncNotifier`、`ReadResourceRequest` | `ReadResourceOutcome`（带 `ttlMs` 和 `cacheScope` 的 `ReadResourceResult`，或 `InputRequiredResult`） |
| `@McpPrompt` | `McpModernRequestContext`、`McpRequestContext`、`McpSyncNotifier`、`GetPromptRequest` | `GetPromptOutcome`（`GetPromptResult` 或 `InputRequiredResult`） |
| `@McpComplete` | `McpModernRequestContext`、`McpRequestContext`、`CompleteRequest` | `CompleteResult` |

> [!quote]- 英文原文
> | Primitive | Modern parameters | Modern return types |
> | --- | --- | --- |
> | `@McpTool` | `McpModernRequestContext`, `McpRequestContext`, `McpSyncNotifier`, `CallToolRequest` | `CallToolOutcome` (`CallToolResult` or `InputRequiredResult`) |
> | `@McpResource` | `McpModernRequestContext`, `McpRequestContext`, `McpSyncNotifier`, `ReadResourceRequest` | `ReadResourceOutcome` (`ReadResourceResult` with `ttlMs` and `cacheScope`, or `InputRequiredResult`) |
> | `@McpPrompt` | `McpModernRequestContext`, `McpRequestContext`, `McpSyncNotifier`, `GetPromptRequest` | `GetPromptOutcome` (`GetPromptResult` or `InputRequiredResult`) |
> | `@McpComplete` | `McpModernRequestContext`, `McpRequestContext`, `CompleteRequest` | `CompleteResult` |

在 `type=ASYNC` 下，通知器是 `McpAsyncNotifier`，并且每种返回类型都可以包装在 `Mono` 中；参见[[MCP 2026-07-28 Servers#异步 API 类型（The Asynchronous API Type）|异步 API 类型]]。

> [!quote]- 英文原文
> On `type=ASYNC` the notifier is `McpAsyncNotifier` and every return type may be wrapped in a `Mono`; see [[MCP 2026-07-28 Servers#异步 API 类型（The Asynchronous API Type）|The Asynchronous API Type]].

只要某项特性没有旧版对应物，就应使用现代类型：任何原语上的多往返请求，以及资源读取上按响应给出的缓存提示。

> [!quote]- 英文原文
> Use the modern types whenever a feature has no legacy equivalent: multi round-trip requests on any primitive, and per-response cache hints on resource reads.

对于缓存提示是静态的资源，可以直接在注解上设置它们。`ttlMs`（默认 `0`，不可缓存）和 `cacheScope`（默认 `PRIVATE`）会应用于回调所转换的每个旧版返回值。返回现代 `ReadResourceResult` 的方法则保留它自己构建的提示。在旧版服务器上，这些属性会被忽略，并在启动时给出警告。

> [!quote]- 英文原文
> For resources whose cache hints are static, set them on the annotation instead. `ttlMs` (default `0`, not cacheable) and `cacheScope` (default `PRIVATE`) are applied to every legacy return value the callback converts. A method that returns a modern `ReadResourceResult` keeps the hints it built itself. On a legacy server these attributes are ignored with a warning at startup.

```java
@McpResource(uri = "catalog://products", ttlMs = 60_000, cacheScope = CacheScope.PUBLIC)
public String products() {
    return catalog.asJson();
}
```

```java
@McpResource(uri = "catalog://products", name = "products", description = "Product catalog")
public ReadResourceResult products(String uri) {
    return ReadResourceResult.builder(List.of(TextResourceContents.builder(uri, loadCatalog()).build()))
        .ttlMs(60_000)
        .cacheScope(CacheScope.PUBLIC)
        .build();
}
```

基于会话的服务器的双向参数（`McpSyncServerExchange`、`McpSyncRequestContext`）不可用，因为不存在可供回调的会话。声明了这些参数的方法会被跳过，并给出警告。

> [!quote]- 英文原文
> Bidirectional parameters of the session-based servers (`McpSyncServerExchange`, `McpSyncRequestContext`) are not available, as there is no session to call back on. Methods that declare them are skipped with a warning.

### 请求上下文（Request Context）

工具、资源、提示词或补全方法可以声明一个 `McpModernRequestContext` 参数。它提供对协议版本、客户端能力和信息、请求 `_meta`、进度令牌、传输上下文以及多往返字段的访问。其中没有任何会阻塞的操作，因此同一个类型既可用于同步方法，也可用于异步方法；`McpModernSyncRequestContext` 是它的别名，同步方法可以改用它来声明。声明上下文不会改变响应的形态：该方法仍然返回一个普通的 JSON 结果。

> [!quote]- 英文原文
> A tool, resource, prompt or completion method can declare a `McpModernRequestContext` parameter. It gives access to the protocol version, the client capabilities and info, the request `_meta`, the progress token, the transport context and the multi round-trip fields. Nothing in it blocks, so the same type serves sync and async methods; `McpModernSyncRequestContext` is an alias of it that sync methods may declare instead. Declaring the context does not change the shape of the response: the method still answers with a plain JSON result.

### 进度与流式响应（Progress and Streaming Responses）

在现代协议中，由处理器选择其响应的形态：单一结果，或是以结果结尾的通知流；服务器绝不会把一种变成另一种。带注解的方法通过其签名做出同样的选择：声明了 SDK `McpSyncNotifier` 参数的工具、资源或提示词方法，会以流式响应（`text/event-stream`）的形式提供服务，它推送的通知会在结果之前到达客户端。没有该参数的方法就是普通结果，无论它还声明了什么。补全方法始终是普通结果，不能声明通知器。

> [!quote]- 英文原文
> On the modern protocol a handler chooses the shape of its response, a single result or a stream of notifications that ends with the result, and the server never turns one into the other. Annotated methods make the same choice through their signature: a tool, resource or prompt method that declares the SDK `McpSyncNotifier` parameter is served as a streaming response (`text/event-stream`), and the notifications it pushes reach the client before the result. A method without that parameter is a plain result, whatever else it declares. Completion methods are always plain results and cannot declare the notifier.

```java
@McpTool(name = "index", description = "Indexes the given paths")
public String index(McpSyncNotifier notifier, @McpToolParam(description = "paths") List<String> paths) {
    for (int i = 0; i < paths.size(); i++) {
        notifier.progress(i + 1, (double) paths.size(), paths.get(i));
        index(paths.get(i));
    }
    return "Indexed " + paths.size() + " paths";
}
```

> [!note] 说明
> 响应形态由签名决定，而不是由请求决定：声明了通知器的方法在每次调用时都会通过 `text/event-stream` 应答，就像返回 `McpSyncResponse.streaming` 的 SDK 处理器那样。只有当请求在 `_meta` 中携带了 `progressToken` 时，进度通知才会被投递；`McpModernRequestContext.progressToken()` 可以判断是否携带，若没有携带，该流只承载结果。仅当方法会报告进度时才声明通知器。

> [!quote]- 英文原文
> The shape is fixed by the signature, not by the request: a method that declares the notifier answers over `text/event-stream` on every call, as an SDK handler that returns `McpSyncResponse.streaming` does. A progress notification is delivered only when the request carried a `progressToken` in `_meta`; `McpModernRequestContext.progressToken()` tells whether it did, and without one the stream carries the result alone. Declare the notifier only where the method reports progress.

### 多往返请求（Multi Round-Trip Requests）

要向客户端请求输入，可从工具、资源或提示词方法返回一个 `InputRequiredResult`。客户端会带着答案重试调用，上下文通过 `inputResponses()` 和 `inputResponse(key, type)` 暴露这些答案；后者在客户端作答之前的首次调用中返回 `null`。你附加的 `requestState` 由服务器封存并在重试时校验，因此无法被篡改。

> [!quote]- 英文原文
> To ask the client for input, return an `InputRequiredResult` from a tool, resource or prompt method. The client retries the call with the answers, which the context exposes through `inputResponses()` and `inputResponse(key, type)`; the latter returns `null` on the first call, before the client has answered. The `requestState` you attach is sealed by the server and verified on retry, so it cannot be tampered with.

```java
@McpTool(name = "book", description = "Books a table")
public CallToolOutcome book(McpModernRequestContext ctx, @McpToolParam(description = "guests") int guests) {
    ElicitResult confirmation = ctx.inputResponse("confirm", ElicitResult.class);
    if (confirmation == null) {
        return InputRequiredResult.builder()
            .elicit("confirm", ElicitFormRequest.builder("Book a table for " + guests + "?",
                    Map.of("type", "object", "properties", Map.of("ok", Map.of("type", "boolean")))).build())
            .requestState("guests=" + guests)
            .build();
    }
    boolean booked = confirmation.action() == ElicitResult.Action.ACCEPT
            && Boolean.TRUE.equals(confirmation.content().get("ok"));
    return CallToolResult.builder().addContent(TextContent.builder(booked ? "Booked" : "Not booked").build()).build();
}
```

对 elicitation 的应答是一个 `ElicitResult`，因此方法在行动前应先检查其 action：用户也可能拒绝或取消。

> [!quote]- 英文原文
> The answer to an elicitation is an `ElicitResult`, so a method checks its action before it acts: the user may also decline or cancel.

只需要原始字段的方法可以声明现代请求类型（`CallToolRequest`、`ReadResourceRequest` 或 `GetPromptRequest`），而不必声明上下文。

> [!quote]- 英文原文
> Methods that only need the raw fields can declare the modern request type (`CallToolRequest`, `ReadResourceRequest` or `GetPromptRequest`) instead of the context.

### 必需的客户端能力（Required Client Capabilities）

现代客户端会在每个请求中声明其能力，服务器只能请求那些能力已被该请求声明的输入。方法缺少某些能力就无法工作时，可在 `@McpTool`、`@McpResource` 或 `@McpPrompt` 的 `requiredCapabilities` 中声明这些能力：

> [!quote]- 英文原文
> A modern client declares its capabilities in every request, and a server may only ask for input whose capability the request declares. Declare the capabilities a method cannot work without in `requiredCapabilities` on `@McpTool`, `@McpResource` or `@McpPrompt`:

```java
@McpTool(name = "summarize", description = "Asks the client's model for a summary",
        requiredCapabilities = McpClientCapability.SAMPLING)
public CallToolOutcome summarize(McpModernRequestContext ctx) {
    ...
}
```

服务器在方法运行之前检查该属性；对缺少其中任一能力的请求，会以 JSON-RPC 错误 `-32021 Missing required client capability` 应答，并列出缺失的能力。该方法不会运行，声明了 `McpSyncNotifier` 的方法也不会打开流。

> [!quote]- 英文原文
> The server checks the attribute before the method runs and answers a request that lacks any of the capabilities with JSON-RPC error `-32021 Missing required client capability`, listing the missing ones. The method does not run, and a method that declares `McpSyncNotifier` does not open a stream.

方法没有这些输入也能工作时，无需登记；只有在 `ctx.clientCapabilities()` 声明了它时才请求这类输入，例如 `supportsSampling()`，否则就采用回退方案。

> [!quote]- 英文原文
> Input the method can do without needs no entry; ask for it only when `ctx.clientCapabilities()` declares it, for example `supportsSampling()`, and fall back otherwise.

如果方法返回的 `InputRequiredResult` 请求了某个未声明的能力，仍然会以 `-32021` 应答，但只会在该方法运行之后。某个方法首次出现这种情况时，警告会建议添加该属性。声明了 `requiredCapabilities` 但返回类型无法承载 `InputRequiredResult` 的方法，会在启动时报告警告。该属性涵盖 roots、sampling，以及表单和 URL elicitation；依赖 `experimental` 或扩展能力的方法则通过 SDK 的 `ClientCapabilities` 以编程方式注册。旧版服务器会忽略该属性并给出警告，与对资源缓存提示的处理相同。

> [!quote]- 英文原文
> A method that returns an `InputRequiredResult` asking for an undeclared capability is still answered with `-32021`, but only after it has run. The first time this happens for a method, a warning recommends the attribute. A method that declares `requiredCapabilities` but returns a type that cannot carry an `InputRequiredResult` is reported with a warning at startup. The attribute covers roots, sampling and form and URL elicitation; a method that depends on an `experimental` or extension capability is registered programmatically with the SDK `ClientCapabilities`. The legacy servers ignore the attribute with a warning, as they do for the resource cache hints.

### 异步 API 类型（The Asynchronous API Type）

`spring.ai.mcp.server.type=ASYNC` 会把注解方法、存储库以及 `ToolCallback` 适配器切换为对应的响应式版本。方法可以返回 `Mono`、`CompletableFuture` 或 `CompletionStage`，或者其元素为同步模型所接受的任意返回类型（现代或旧版）的 `Publisher`。

> [!quote]- 英文原文
> `spring.ai.mcp.server.type=ASYNC` switches the annotated methods, the repositories and the `ToolCallback` adapter to their reactive twins. A method may return a `Mono`, a `CompletableFuture` or `CompletionStage`, or a `Publisher` of any return type the sync model accepts, modern or legacy.

一个 MCP 请求只有一个结果，这也就定下了流的规则。声明返回 `Flux` 的方法会在启动时被拒绝；应改为返回结果的 `Mono`，例如 `Mono<List<String>>` 或 `Mono<CompleteResult>`。声明返回 `Publisher` 或 `Object` 的方法，会根据其实际返回的值来解析，因此这两种类型背后的 `Mono` 就是一个单一的值；而发出多个元素的 publisher 会使调用失败，而不是丢掉元素。工具会把失败报告为错误结果，资源、提示词或补全则应答 `-32603`。

> [!quote]- 英文原文
> An MCP request has one result, and that sets the rule for streams. A method declared to return a `Flux` is rejected at startup; return a `Mono` of the result instead, for example a `Mono<List<String>>` or a `Mono<CompleteResult>`. A method declared to return a `Publisher` or `Object` is resolved from the value it returns, so a `Mono` behind either of them is a single value, and a publisher that emits more than one element fails the call rather than losing elements. A tool reports the failure as an error result, and a resource, prompt or completion answers `-32603`.

方法通过声明 SDK 的 `McpAsyncNotifier` 来推送进度，它的方法返回 `Mono<Void>`；与 `McpSyncNotifier` 一样，仅凭这个参数就会让响应成为一个流。请求上下文仍然是同一个 `McpModernRequestContext`。

> [!quote]- 英文原文
> A method pushes progress by declaring the SDK `McpAsyncNotifier`, whose methods return `Mono<Void>`; as with `McpSyncNotifier`, that parameter alone makes the response a stream. The request context is the same `McpModernRequestContext`.

```java
@McpTool(name = "index", description = "Indexes the given paths")
public Mono<String> index(McpAsyncNotifier notifier, @McpToolParam(description = "paths") List<String> paths) {
    return Flux.range(0, paths.size())
        .concatMap(i -> notifier.progress(i + 1, (double) paths.size(), paths.get(i)).then(index(paths.get(i))))
        .then(Mono.just("Indexed " + paths.size() + " paths"));
}
```

普通的阻塞式返回类型在异步服务器上同样被接受。此时方法会经由 `McpModernAsyncUtils.fromBlocking` 运行：当请求以阻塞方式提供服务时（WebMVC 传输），运行在调用线程上；否则运行在 Reactor 的 `boundedElastic` 调度器上，因此 WebFlux 事件循环永远不会被阻塞。`ToolCallback` bean 也以同样方式包装。相反，同步服务器会跳过异步返回类型（`Mono`、`Flux` 或其他 `Publisher`，或者 `CompletionStage`）的方法并给出警告。声明了另一种编程模型的通知器的方法同样会被跳过并给出警告，若直接构建其回调则会被拒绝。

> [!quote]- 英文原文
> A plain, blocking return type is accepted on the async server too. The method then runs through `McpModernAsyncUtils.fromBlocking`: on the calling thread when the request is served blocking (the WebMVC transport), and on Reactor’s `boundedElastic` scheduler otherwise, so a WebFlux event loop is never blocked. `ToolCallback` beans are wrapped the same way. The sync server, on the other hand, skips methods with an asynchronous return type (a `Mono`, `Flux` or other `Publisher`, or a `CompletionStage`) with a warning. A method that declares the notifier of the other programming model is skipped with a warning as well, and rejected when its callback is built directly.

异步服务器从异步存储库提供相同的原语：`McpAsyncToolRepository`、`McpAsyncResourceRepository` 和 `McpAsyncPromptRepository`，它们默认由 `InMemoryAsyncToolRepository`、`InMemoryAsyncResourceRepository` 和 `InMemoryAsyncPromptRepository` 提供支持，并接收下文所述的 `McpAsyncTool`、`AsyncResourceRegistration`、`AsyncResourceTemplateRegistration` 和 `McpAsyncPrompt` 列表 bean。类型属性只负责选择这些默认值：任一风格的存储库 bean 在任一类型下都会被使用，这使 `type=SYNC` 的应用可以由一个非阻塞存储库来提供某个原语。同一原语同时存在同步和异步存储库 bean 时，应用会在启动时失败。存储库只读取自身风格的列表 bean。另一类型的列表 bean（例如 `type=ASYNC` 下的 `List<McpSyncTool>`）在由内存存储库提供该原语时，会使应用在启动时失败。若应用自定义了另一风格的存储库，例如在 `type=ASYNC` 下注解方法旁边还有一个 `McpSyncToolRepository` bean，服务器会启动并记录警告，因为这样的存储库可能是有意提供自己的目录。

> [!quote]- 英文原文
> The async server serves the same primitives from the asynchronous repositories: `McpAsyncToolRepository`, `McpAsyncResourceRepository` and `McpAsyncPromptRepository`, backed by default by `InMemoryAsyncToolRepository`, `InMemoryAsyncResourceRepository` and `InMemoryAsyncPromptRepository`, and fed by the `McpAsyncTool`, `AsyncResourceRegistration`, `AsyncResourceTemplateRegistration` and `McpAsyncPrompt` list beans described below. The type property only picks these defaults: a repository bean of either flavour is served on either type, which lets a `type=SYNC` application serve one primitive from a non-blocking repository. A sync and an async repository bean for the same primitive fail the application at startup. A repository reads only the list beans of its own flavour. List beans of the other type, for example a `List<McpSyncTool>` on `type=ASYNC`, fail the application at startup when the in-memory repository serves the primitive. Next to an application-defined repository of the other flavour, for example the annotated methods on `type=ASYNC` next to a `McpSyncToolRepository` bean, the server starts and logs a warning, because such a repository may serve a catalogue of its own on purpose.

> [!note] 说明
> 两种类型使用相同的传输。在 `type=ASYNC` 下，WebFlux 传输端到端都是非阻塞的；WebMVC 传输则在容器线程上订阅并等待结果，与同步处理器一样，因此在那里 `McpRequestContext.isBlocking()` 为 `true`。

> [!quote]- 英文原文
> The transports are the same for both types. The WebFlux transport is non-blocking end to end on `type=ASYNC`; the WebMVC transport subscribes on the container thread and waits for the result, as it does for sync handlers, so `McpRequestContext.isBlocking()` is `true` there.

### 运行时变更与订阅（Runtime Changes and Subscriptions）

每种原语由一个 SDK 存储库 bean 提供服务：`McpSyncToolRepository`、`McpSyncResourceRepository` 和 `McpSyncPromptRepository`。存储库列出定义，并查找定义及其处理器：`McpSyncTool`、`McpSyncPrompt` 和 `McpSyncResource` 是 SDK 中定义与处理器的配对，服务器负责校验请求并分派给处理器。除非你自己定义了该类型的 bean，否则自动配置会为每种原语注册一个内存存储库（`InMemorySyncToolRepository`、`InMemorySyncResourceRepository`、`InMemorySyncPromptRepository`），以及支撑 `subscriptions/listen` 的 `McpChangeFeed`。注入一个内存存储库即可在运行时添加或删除原语；相应的列表变更通知会广播给正在监听的客户端。调用 `InMemorySyncResourceRepository.resourceUpdated(uri)` 可通知订阅者资源已变更。在 `type=ASYNC` 下，内存存储库是 `InMemoryAsyncToolRepository`、`InMemoryAsyncResourceRepository` 和 `InMemoryAsyncPromptRepository`，它们具有相同的 `add`、`remove` 和 `resourceUpdated(uri)` 方法。

> [!quote]- 英文原文
> Each primitive is served by an SDK repository bean: `McpSyncToolRepository`, `McpSyncResourceRepository` and `McpSyncPromptRepository`. A repository lists definitions and finds a definition together with its handler: `McpSyncTool`, `McpSyncPrompt` and `McpSyncResource` are the SDK’s pairs of definition and handler, and the server validates the request and dispatches to the handler itself. Unless you define a bean of that type yourself, the auto-configuration registers an in-memory repository per primitive (`InMemorySyncToolRepository`, `InMemorySyncResourceRepository`, `InMemorySyncPromptRepository`) and the `McpChangeFeed` that backs `subscriptions/listen`. Inject an in-memory repository to add or remove primitives at runtime; the matching list-changed notification is broadcast to listening clients. Call `InMemorySyncResourceRepository.resourceUpdated(uri)` to notify subscribers of a resource change. On `type=ASYNC` the in-memory repositories are `InMemoryAsyncToolRepository`, `InMemoryAsyncResourceRepository` and `InMemoryAsyncPromptRepository`, with the same `add`, `remove` and `resourceUpdated(uri)` methods.

#### 原语列表 bean（The Primitive List Beans）

注解方法和 `ToolCallback` bean 并不会直接到达服务器。自动配置会把它们发布为 SDK 原语类型的列表 bean，内存存储库则根据这些列表构建。这些列表是扫描一侧与存储库一侧之间的契约：你自己定义的存储库可以基于同样的列表构建，就像[[MCP 2026-07-28 Servers#按调用方过滤（Filtering per Caller）|按调用方过滤]]中的包装器那样；而你自己定义的列表 bean 会被合并进内存存储库。

> [!quote]- 英文原文
> The annotated methods and the `ToolCallback` beans do not reach the server directly. The auto-configuration publishes them as list beans of the SDK primitive types, and the in-memory repositories are built from those lists. The lists are the contract between the scanning side and the repository side: a repository you define yourself can build on the same lists, as the wrapper in [[MCP 2026-07-28 Servers#按调用方过滤（Filtering per Caller）|Filtering per Caller]] does, and a list bean you define yourself is merged into the in-memory repository.

| bean 类型 | 产生自 | 使用方 |
| --- | --- | --- |
| `List<McpSyncTool>` | `@McpTool` 方法（bean `modernTools`），`ToolCallback` 和 `ToolCallbackProvider` bean（bean `modernSyncTools`） | `InMemorySyncToolRepository` |
| `List<SyncResourceRegistration>` | 使用普通 URI 的 `@McpResource` 方法（bean `modernResources`） | `InMemorySyncResourceRepository` |
| `List<SyncResourceTemplateRegistration>` | 使用 URI 模板的 `@McpResource` 方法（bean `modernResourceTemplates`） | `InMemorySyncResourceRepository` |
| `List<McpSyncPrompt>` | `@McpPrompt` 方法（bean `modernPrompts`） | `InMemorySyncPromptRepository` |

> [!quote]- 英文原文
> | Bean type | Produced from | Consumed by |
> | --- | --- | --- |
> | `List<McpSyncTool>` | `@McpTool` methods (bean `modernTools`), `ToolCallback` and `ToolCallbackProvider` beans (bean `modernSyncTools`) | `InMemorySyncToolRepository` |
> | `List<SyncResourceRegistration>` | `@McpResource` methods with a plain URI (bean `modernResources`) | `InMemorySyncResourceRepository` |
> | `List<SyncResourceTemplateRegistration>` | `@McpResource` methods with a URI template (bean `modernResourceTemplates`) | `InMemorySyncResourceRepository` |
> | `List<McpSyncPrompt>` | `@McpPrompt` methods (bean `modernPrompts`) | `InMemorySyncPromptRepository` |

`SyncResourceRegistration` 和 `SyncResourceTemplateRegistration` 把资源或模板定义与其 `McpSyncResource` 配成一对，后者本身不携带定义。在 `type=ASYNC` 下，契约相同，只是换成了异步的对应版本：`List<McpAsyncTool>`（bean `modernAsyncTools` 和 `modernAsyncToolCallbacks`）、`List<AsyncResourceRegistration>`（`modernAsyncResources`）、`List<AsyncResourceTemplateRegistration>`（`modernAsyncResourceTemplates`）以及 `List<McpAsyncPrompt>`（`modernAsyncPrompts`），由 `InMemoryAsync*Repository` bean 使用。每种列表类型都可能有多个 bean，因此要像下面的示例那样，把它们注入为 `ObjectProvider<List<McpSyncTool>>` 再展平。

> [!quote]- 英文原文
> `SyncResourceRegistration` and `SyncResourceTemplateRegistration` pair a resource or template definition with its `McpSyncResource`, which carries no definition of its own. On `type=ASYNC` the contract is the same with the asynchronous twins: `List<McpAsyncTool>` (beans `modernAsyncTools` and `modernAsyncToolCallbacks`), `List<AsyncResourceRegistration>` (`modernAsyncResources`), `List<AsyncResourceTemplateRegistration>` (`modernAsyncResourceTemplates`) and `List<McpAsyncPrompt>` (`modernAsyncPrompts`), consumed by the `InMemoryAsync*Repository` beans. There can be several beans of each list type, so inject them as `ObjectProvider<List<McpSyncTool>>` and flatten, as the examples below do.

```java
@Autowired InMemorySyncToolRepository tools;

void addLater() {
    tools.add(McpSyncTool.of(
        Tool.builder("late", Map.of("type", "object")).description("Added at runtime").build(),
        (ctx, request) -> McpSyncResponse.result(
            CallToolResult.builder().addContent(TextContent.builder("late").build()).build())));
}
```

#### 补全（Completions）

补全没有自己的列表 bean，也没有自己的存储库。补全处理器随它所补全的提示词或资源模板一起存在，提示词存储库和资源存储库通过它提供 `completion/complete`。每个 `@McpComplete` 方法都挂到它所指定的 `@McpPrompt` 方法或 `@McpResource` 模板上；若不存在这样的对象，应用会启动失败。静态资源没有变量，因此指定它的 URI 同样会失败。如果补全对应的提示词或模板方法被跳过（例如在 `type=SYNC` 下返回异步类型的方法），该补全也会被跳过并给出警告。一个方法负责补全其提示词或模板的所有参数，并从 `CompleteRequest.argument().name()` 读取参数名。

> [!quote]- 英文原文
> Completions have no list bean and no repository of their own. A completion handler travels with the prompt or resource template it completes, and the prompt and resource repositories serve `completion/complete` from it. Each `@McpComplete` method is attached to the `@McpPrompt` method or `@McpResource` template that it names, and the application fails to start when there is none; a static resource has no variables, so naming its URI fails as well. A completion whose prompt or template method is skipped, for example a method with an asynchronous return type on `type=SYNC`, is skipped too, with a warning. One method completes every argument of its prompt or template and reads the argument from `CompleteRequest.argument().name()`.

在代码中定义的提示词或模板通过 `McpSyncPrompt` 或 `SyncResourceTemplateRegistration`（及其异步版本）上的 `withCompletionHandler` 来设置处理器：

> [!quote]- 英文原文
> A prompt or template defined in code takes its handler through `withCompletionHandler`, on `McpSyncPrompt` or `SyncResourceTemplateRegistration` (and their asynchronous twins):

```java
@Bean
List<SyncResourceTemplateRegistration> cityResources() {
    return List.of(SyncResourceTemplateRegistration
        .of(ResourceTemplate.builder("weather://{city}", "weather").build(), this::readWeather)
        .withCompletionHandler((ctx, request) -> CompleteResult.of(
            new CompleteResult.Completion(cities.startingWith(request.argument().value())))));
}
```

对于未知的提示词或模板，以及该提示词或模板未声明的参数，服务器会应答 `-32602`；对于没有处理器的提示词或模板，则不返回任何值。`spring.ai.mcp.server.capabilities.completion=false` 会以 `completionSupported(false)` 构建内存提示词存储库和资源存储库，此时服务器既不声明 `completions` 能力，也不应答 `completion/complete`。

> [!quote]- 英文原文
> The server answers `-32602` for a prompt or template it does not know and for an argument the prompt or template does not declare, and no values for a prompt or template without a handler. `spring.ai.mcp.server.capabilities.completion=false` builds the in-memory prompt and resource repositories with `completionSupported(false)`, and the server then neither advertises `completions` nor answers `completion/complete`.

> [!note] 说明
> 如果应用仍像 Spring AI 2.1.0-RC2 那样注册补全，请参见[[Upgrading to 2.1#变更：补全归属于其提示词或模板（Changed: Completions Belong to Their Prompt or Template）|升级说明]]。

> [!quote]- 英文原文
> For an application that registers completions as in Spring AI 2.1.0-RC2, see [[Upgrading to 2.1#变更：补全归属于其提示词或模板（Changed: Completions Belong to Their Prompt or Template）|Upgrade Notes]].

#### 按调用方过滤（Filtering per Caller）

要让每个调用方看到不同的子集，同时又不必放弃注解目录，可以自定义一个存储库 bean：用自动配置本会使用的相同列表 bean 构建内存存储库，并将它包装起来。由于存在 `McpSyncToolRepository` bean，自动配置的内存存储库会自动退让。一个对 `list` 进行过滤、并让 `find` 返回 `null` 的包装器可以彻底隐藏某个原语：它不会出现在列表中，对它的调用、读取或获取会应答 `Unknown tool`、`Unknown resource` 或 `Unknown prompt`（`-32602`），与不存在的原语相同。除非有 `McpTransportContextExtractor<ServerRequest>` bean 填充传输上下文，否则包装器通过 `McpRequestContext` 收到的传输上下文是空的（参见[[MCP 2026-07-28 Servers#自定义服务器与传输（Customizing the Server and the Transport）|自定义服务器与传输]]）。下面的示例通过 `McpTransportContexts.header(ctx, name)` 读取 `X-Role`，因此需要一个能复制该请求头的提取器：

> [!quote]- 英文原文
> To show each caller a different subset without giving up the annotated catalogue, define a repository bean of your own that builds the in-memory repository from the same list beans the auto-configuration would use, and wraps it. The auto-configured in-memory repository backs off because a `McpSyncToolRepository` bean exists. A wrapper that filters `list` and returns `null` from `find` hides a primitive completely: it is not listed, and a call, read or get for it answers `Unknown tool`, `Unknown resource` or `Unknown prompt` (`-32602`), as for a primitive that does not exist. The transport context the wrapper receives through `McpRequestContext` is empty unless a `McpTransportContextExtractor<ServerRequest>` bean fills it (see [[MCP 2026-07-28 Servers#自定义服务器与传输（Customizing the Server and the Transport）|Customizing the Server and the Transport]]). The example below reads `X-Role` through `McpTransportContexts.header(ctx, name)`, so it needs an extractor that copies that header:

```java
@Bean
McpTransportContextExtractor<ServerRequest> roleHeaderExtractor() {
    return request -> McpTransportContexts.fromHeaders(List.of("X-Role"), request.headers().asHttpHeaders()::get);
}
```

请求头是否可信，完全取决于设置它的人：客户端可以发送任意 `X-Role`，因此这样的过滤器应当部署在网关或安全过滤器之后，由它们在认证调用方之后覆盖该请求头。

> [!quote]- 英文原文
> A header is only as trustworthy as whatever sets it: a client can send any `X-Role` it likes, so a filter like this one belongs behind a gateway or a security filter that overwrites the header after authenticating the caller.

```java
@Bean
McpSyncToolRepository toolRepository(ObjectProvider<List<McpSyncTool>> tools, McpChangeFeed changes) {
    McpSyncToolRepository inMemory = InMemorySyncToolRepository.builder()
        .tools(tools.stream().flatMap(List::stream).toList())
        .changeBroadcaster(changes)
        .build();
    return new McpSyncToolRepository() {

        @Override
        public ToolsPage list(McpRequestContext ctx, String cursor) {
            ToolsPage page = inMemory.list(ctx, cursor);
            List<Tool> allowed = page.tools().stream().filter(tool -> allowed(ctx, tool)).toList();
            return new ToolsPage(allowed, page.nextCursor(), page.ttlMs(), CacheScope.PRIVATE);
        }

        @Override
        public McpSyncTool find(McpRequestContext ctx, String name) {
            McpSyncTool tool = inMemory.find(ctx, name);
            return tool != null && allowed(ctx, tool.definition()) ? tool : null;
        }

        private boolean allowed(McpRequestContext ctx, Tool tool) {
            return "admin".equals(McpTransportContexts.header(ctx, "x-role")) || !tool.name().startsWith("admin_");
        }
    };
}
```

`ObjectProvider` 会收集每一个 `List<McpSyncTool>` bean，因此包装器既服务于注解工具，也服务于 `ToolCallback`。依赖调用方的列表必须像上面那样以 `cacheScope: private` 返回，这样共享缓存才不会把一个调用方的视图提供给另一个调用方。在存储库已经分页之后再过滤的包装器可能返回不满的一页；应在分页之前过滤，或者不设置 `spring.ai.mcp.server.modern.page-size`，让所有内容都在一页中提供。`subscriptions/listen` 上的资源订阅由 SDK 匹配，不会查询存储库，因此被隐藏资源的更新通知仍会到达订阅了其 URI 的客户端。若要同样按调用方收窄这些通知，可在 `McpServerCustomizer<McpServer.Builder>` 中用 `restrictSubscriptions(…​)` 设置 `SubscriptionRestriction`。

> [!quote]- 英文原文
> The `ObjectProvider` collects every `List<McpSyncTool>` bean, so the wrapper serves the annotated tools and the `ToolCallback`s alike. A listing that depends on the caller must be returned with `cacheScope: private`, as above, so that a shared cache never serves one caller’s view to another. A wrapper that filters a page after the repository has paged it can return a short page; filter before paging, or leave `spring.ai.mcp.server.modern.page-size` unset so that everything is served on one page. Resource subscriptions on `subscriptions/listen` are matched by the SDK without consulting the repository, so a hidden resource’s update notifications still reach a client that subscribed to its URI. To narrow them per caller as well, set a `SubscriptionRestriction` with `restrictSubscriptions(…​)` in a `McpServerCustomizer<McpServer.Builder>`.

> [!important] 重要
> `supportsCompletion()` 以及资源存储库上的 `findTemplate` 是 SDK 接口的默认方法，因此提示词或资源包装器必须将它们委托出去，否则会在不知不觉中关闭补全功能。相应地，包装器在 `find` 中隐藏的提示词，或在 `findTemplate` 中隐藏的模板，也会在补全中被隐藏。

> [!quote]- 英文原文
> `supportsCompletion()`, and on a resource repository `findTemplate`, are default methods of the SDK interfaces, so a prompt or resource wrapper must delegate them or it silently turns completion off. In return, a prompt that the wrapper hides from `find`, or a template it hides from `findTemplate`, is hidden from completion too.

#### 自定义存储库（Custom Repositories）

要用自己的存储（数据库、远程目录、工具网关）支撑某种原语，可实现 SDK 存储库接口并将其定义为一个 bean。这些接口有两个方法：`list` 和 `find`；资源存储库还增加了 `listTemplates` 和 `supportsSubscribe`，并且 `find(ctx, uri)` 同时服务于列出的资源和模板匹配。提示词存储库和资源存储库只有在 `supportsCompletion()` 返回 `true` 时才提供 `completion/complete`。提示词的补全处理器来自 `find` 返回的 `McpSyncPrompt`，资源模板的补全处理器来自 `findTemplate(ctx, uriTemplate)` 返回的 `McpSyncResourceTemplate`。`supportsCompletion()` 和 `findTemplate` 是默认方法，默认不开启补全，因此要为提示词提供补全的提示词存储库需要重写 `supportsCompletion()`，而为模板提供补全的资源存储库需要同时重写这两者。该原语的内存存储库会自动退让，也不再为它收集原语列表，因此你的存储库就是唯一的事实来源。其他原语的存储库不受影响。分页结果中留为 `null` 的 `ttlMs` 和 `cacheScope` 来自 `spring.ai.mcp.server.modern.list-ttl` 和 `list-cache-scope`。

> [!quote]- 英文原文
> To back a primitive with your own store (a database, a remote catalog, a tool gateway), implement the SDK repository interface and define it as a bean. The interfaces have two methods, `list` and `find`; the resource repository adds `listTemplates` and `supportsSubscribe`, and `find(ctx, uri)` serves listed resources and template matches alike. The prompt and resource repositories serve `completion/complete` only when `supportsCompletion()` returns `true`. The completion handler of a prompt comes from the `McpSyncPrompt` that `find` returns, and that of a resource template from the `McpSyncResourceTemplate` that `findTemplate(ctx, uriTemplate)` returns. `supportsCompletion()` and `findTemplate` are default methods that leave completion off, so a prompt repository that completes its prompts overrides `supportsCompletion()`, and a resource repository that completes its templates overrides both. The in-memory repository for that primitive backs off and the primitive lists are no longer collected for it, so your repository is the single source of truth. Repositories for the other primitives are unaffected. The list `ttlMs` and `cacheScope` of a page left `null` come from `spring.ai.mcp.server.modern.list-ttl` and `list-cache-scope`.

```java
@Component
public class CatalogToolRepository implements McpSyncToolRepository {

    private final ToolCatalog catalog;

    public CatalogToolRepository(ToolCatalog catalog) {
        this.catalog = catalog;
    }

    @Override
    public ToolsPage list(McpRequestContext ctx, String cursor) {
        ToolCatalog.Page page = catalog.page(tenant(ctx), cursor, 100);
        return new ToolsPage(page.tools(), page.nextCursor(), null, CacheScope.PRIVATE);
    }

    @Override
    public McpSyncTool find(McpRequestContext ctx, String name) {
        ToolCatalog.Entry entry = catalog.find(tenant(ctx), name);   // definition + handler, on call
        return entry != null ? McpSyncTool.of(entry.tool(), entry::call) : null;
    }

    private String tenant(McpRequestContext ctx) {
        return McpTransportContexts.header(ctx, "x-tenant");
    }
}
```

`McpSyncTool` 或 `McpSyncPrompt` 也可以通过 `of(definition, requiredCapabilities, handler)` 声明它离不开的客户端能力，这是 `requiredCapabilities` 属性的编程方式对应物；对于未声明这些能力的客户端，服务器会在处理器运行之前应答 `-32021`。`McpSyncResource` 通过 `of(requiredCapabilities, handler)` 接受这些能力，`SyncResourceRegistration.of(resource, requiredCapabilities, handler)` 和 `SyncResourceTemplateRegistration.of(…​)` 对已注册资源也起到同样的作用。实现了某个异步 SDK 接口（`McpAsyncToolRepository`、`McpAsyncResourceRepository`、`McpAsyncPromptRepository`）的存储库也以同样的方式提供服务，在任一 `type` 下皆可；它的 `list` 和 `find` 返回 `Mono`，而空的 `find` 表示“未找到”。

> [!quote]- 英文原文
> A `McpSyncTool` or `McpSyncPrompt` can also declare the client capabilities it cannot work without, with `of(definition, requiredCapabilities, handler)`, the programmatic counterpart of the `requiredCapabilities` attribute; the server answers a client that did not declare them with `-32021` before the handler runs. A `McpSyncResource` takes them with `of(requiredCapabilities, handler)`, and `SyncResourceRegistration.of(resource, requiredCapabilities, handler)` and `SyncResourceTemplateRegistration.of(…​)` do the same for registered resources. A repository that implements one of the asynchronous SDK interfaces (`McpAsyncToolRepository`, `McpAsyncResourceRepository`, `McpAsyncPromptRepository`) is served the same way, on either `type`; its `list` and `find` return `Mono`s, and an empty `find` means "not found".

### 自定义服务器与传输（Customizing the Server and the Transport）

- 可以在构建服务器之前，用 `McpServerCustomizer<McpServer.Builder>` 定制 `McpServer.Builder`。可用它添加扩展特性，或替换请求状态编解码器。

- 可以使用 `McpServerCustomizer<WebMvcModernServerTransport.Builder>` 和 `McpServerCustomizer<WebFluxMcpTransport.Builder>` 定制传输构建器。

- 所有匹配的定制器 bean 都会生效，并按 `@Order` 或 `Ordered` 排序。

- 定义一个 `RequestStateCodec` bean 会替换根据属性配置的 HMAC 编解码器。

- HTTP 传输默认使用 SDK 的 `DefaultServerTransportSecurityValidator` 校验每个请求的请求头，它不允许任何来源，因此会对每个携带 `Origin` 请求头的请求（例如来自浏览器页面的请求）应答 `403`。`ServerHttpHeaderValidator` bean 会替换它，例如用允许的来源和主机构建的 `DefaultServerTransportSecurityValidator`，或使用 `ServerHttpHeaderValidator.NOOP` 关闭这项检查。

- 处理器、存储库和 `ToolCallback` 看到的 `McpTransportContext` 默认为空：除非应用主动放入，否则没有任何请求头、cookie 或凭据会到达它们。`McpTransportContextExtractor<ServerRequest>` bean 从传入的请求中派生上下文；`McpTransportContexts.fromHeaders(names, request.headers().asHttpHeaders()::get)` 会把指定名称的请求头复制到 `McpTransportContexts.HEADERS` 下，再由 `McpTransportContexts.header(ctx, name)` 读取。在 WebMVC 上，提取器也是解析一次调用方（例如通过 `ServerRequest.principal()`）并存放 principal 而非原始请求头的合适位置。在 WebFlux 上，提取器运行在事件循环上，而 `ServerRequest.principal()` 返回的是一个 `Mono`，因此不阻塞就无法在那里解析 principal。若还要把封存的 `requestState` 绑定到该 principal 上，可定义一个用 `HmacRequestStateCodec.builder().principalExtractor(…​)` 构建的 `RequestStateCodec` bean；自动配置的编解码器只把状态绑定到方法和原语。

- 这些传输就是普通的 `WebMvcModernServerTransport` 和 `WebFluxMcpTransport` bean，需要更多控制时，可以用 `McpRequestManager` 手动构建它们。

> [!quote]- 英文原文
> - A `McpServer.Builder` can be customized before the server is built with a `McpServerCustomizer<McpServer.Builder>`. Use it to add extension features or to replace the request state codec.
>
> - Transport builders can be customized using `McpServerCustomizer<WebMvcModernServerTransport.Builder>` and `McpServerCustomizer<WebFluxMcpTransport.Builder>`.
>
> - All matching customizer beans are applied, ordered by `@Order` or `Ordered`.
>
> - A `RequestStateCodec` bean replaces the HMAC codec configured from the properties.
>
> - The HTTP transports validate the headers of every request with the SDK’s `DefaultServerTransportSecurityValidator` by default, which allows no origin, so it answers `403` to every request that carries an `Origin` header, for example a request from a browser page. A `ServerHttpHeaderValidator` bean replaces it, for example a `DefaultServerTransportSecurityValidator` built with the allowed origins and hosts, or `ServerHttpHeaderValidator.NOOP` to turn the check off.
>
> - The `McpTransportContext` that handlers, repositories and `ToolCallback`s see is empty by default: no request header, cookie or credential reaches them unless the application puts it there. A `McpTransportContextExtractor<ServerRequest>` bean derives the context from the incoming request; `McpTransportContexts.fromHeaders(names, request.headers().asHttpHeaders()::get)` copies named headers under `McpTransportContexts.HEADERS`, where `McpTransportContexts.header(ctx, name)` reads them. On WebMVC the extractor is also the place to resolve the caller once, for example from `ServerRequest.principal()`, and store a principal instead of raw headers. On WebFlux the extractor runs on the event loop and `ServerRequest.principal()` returns a `Mono`, so the principal cannot be resolved there without blocking. To bind the sealed `requestState` to that principal too, define a `RequestStateCodec` bean built with `HmacRequestStateCodec.builder().principalExtractor(…​)`; the auto-configured codec binds the state to the method and primitive only.
>
> - The transports are plain `WebMvcModernServerTransport` and `WebFluxMcpTransport` beans and can be built manually from a `McpRequestManager` when more control is needed.

## 迁移说明（Migration Notes）

与基于会话的服务器相比：

- `ctx.elicit(…​)`、`ctx.sample(…​)`、`ctx.roots()` 和 `ctx.ping()` 没有直接对应物。Elicitation、sampling 和 roots 属于多往返请求；`ping` 则已被移除。

- 日志记录已弃用并按请求生效：客户端通过请求 `_meta` 中的 `io.modelcontextprotocol/logLevel` 键选择启用，该 `_meta` 由 `McpModernRequestContext.requestMeta()` 暴露。声明了通知器的方法随后可以用 `notifier.notify(McpSchema.METHOD_NOTIFICATION_MESSAGE, new McpSchema.LoggingMessageParams(…​))` 在该请求的流上发送日志消息。

- 进度需要流式响应，方法通过声明 `McpSyncNotifier`（在 `type=ASYNC` 下为 `McpAsyncNotifier`）来选择启用；`McpModernRequestContext` 只承载请求数据。

- 支持 `type=ASYNC`：响应式方法返回 `Mono`，阻塞式方法会被移出事件循环；参见[[MCP 2026-07-28 Servers#异步 API 类型（The Asynchronous API Type）|异步 API 类型]]。

- 客户端必须发送与请求体一致的 `Mcp-Method`、`MCP-Protocol-Version`，并且对于 `tools/call`、`prompts/get` 和 `resources/read`，还必须发送 `Mcp-Name` 请求头。不一致的请求会以 JSON-RPC 错误 `-32020` 被拒绝。

- `server/discover` 取代了 `initialize`；它的缓存提示以及列表缓存提示由上面的属性控制。

> [!quote]- 英文原文
> Compared to the session-based servers:
>
> - `ctx.elicit(…​)`, `ctx.sample(…​)`, `ctx.roots()` and `ctx.ping()` have no direct equivalent. Elicitation, sampling and roots are multi round-trip requests; `ping` is gone.
>
> - Logging is deprecated and per request: the client opts in with the `io.modelcontextprotocol/logLevel` key of the request `_meta`, which `McpModernRequestContext.requestMeta()` exposes. A method that declares the notifier may then send log messages on that request’s stream with `notifier.notify(McpSchema.METHOD_NOTIFICATION_MESSAGE, new McpSchema.LoggingMessageParams(…​))`.
>
> - Progress requires a streaming response, which a method opts into by declaring `McpSyncNotifier` (`McpAsyncNotifier` on `type=ASYNC`); `McpModernRequestContext` carries the request data only.
>
> - `type=ASYNC` is supported: reactive methods return `Mono`s, and blocking ones are moved off the event loop; see [[MCP 2026-07-28 Servers#异步 API 类型（The Asynchronous API Type）|The Asynchronous API Type]].
>
> - Clients must send the `Mcp-Method`, `MCP-Protocol-Version` and, for `tools/call`, `prompts/get` and `resources/read`, the `Mcp-Name` header consistent with the body. Requests that disagree are rejected with JSON-RPC error `-32020`.
>
> - `server/discover` replaces `initialize`; its caching hints and the list caching hints are controlled by the properties above.

**来源**：[MCP 2026-07-28（“Modern”）服务器](https://docs.spring.io/spring-ai/reference/mcp/server/modern.html) · Spring AI 2.1.1 · 译于 2026-12-20
