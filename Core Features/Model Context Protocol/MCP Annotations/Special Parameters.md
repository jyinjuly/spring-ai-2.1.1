---
title: MCP 注解特殊参数
source: https://docs.spring.io/spring-ai/reference/mcp/annotations/special-params.html
source_title: MCP Annotations Special Parameters
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 注解特殊参数（MCP Annotations Special Parameters）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

MCP 注解支持几种特殊参数类型，可为带注解的方法提供额外的上下文和功能。这些参数由框架自动注入，并且不参与 JSON schema 生成。

> [!quote]- 英文原文
> The MCP Annotations support several special parameter types that provide additional context and functionality to annotated methods. These parameters are automatically injected by the framework and are excluded from JSON schema generation.

## 特殊参数类型（Special Parameter Types）

### MetaProvider（MetaProvider）

`MetaProvider` 接口为工具、提示词和资源声明中的 `_meta` 字段提供数据。

> [!quote]- 英文原文
> The `MetaProvider` interface supplies data for the `_meta` field in tool, prompt, and resource declarations.

#### 概述（Overview）

- 实现为一个类，并在 `@McpTool(metaProvider = …​)`、`@McpPrompt(metaProvider = …​)` 或 `@McpResource(metaProvider = …​)` 中引用

- 允许在启动时为工具/提示词/资源规范附加静态或计算得到的元数据

- 默认的 `DefaultMetaProvider` 返回空映射（不附加 `_meta`）

> [!quote]- 英文原文
> - Implemented as a class referenced in `@McpTool(metaProvider = …​)`, `@McpPrompt(metaProvider = …​)`, or `@McpResource(metaProvider = …​)`
>
> - Allows attaching static or computed metadata to a tool/prompt/resource specification at startup
>
> - The default `DefaultMetaProvider` returns an empty map (no `_meta` appended)

#### 自定义 MetaProvider（Custom MetaProvider）

```java
public class MyToolMetaProvider implements MetaProvider {

    @Override
    public Map<String, Object> getMeta() {
        return Map.of(
            "version", "1.0",
            "team", "platform",
            "experimental", false
        );
    }
}

@McpTool(name = "my-tool",
         description = "Tool with metadata",
         metaProvider = MyToolMetaProvider.class)
public String myTool(@McpToolParam(description = "Input") String input) {
    return "Processed: " + input;
}
```

同样的模式也适用于 `@McpPrompt` 和 `@McpResource`。

> [!quote]- 英文原文
> The same pattern applies to `@McpPrompt` and `@McpResource`.

### McpMeta（McpMeta）

`McpMeta` 类提供对来自 MCP 请求、通知和结果的元数据的访问。

> [!quote]- 英文原文
> The `McpMeta` class provides access to metadata from MCP requests, notifications, and results.

#### 概述（Overview）

- 用作方法参数时会自动注入

- 不计入参数数量限制，也不参与 JSON schema 生成

- 通过 `get(String key)` 方法提供便捷的元数据访问

- 如果请求中不存在元数据，则注入一个空的 `McpMeta` 对象

> [!quote]- 英文原文
> - Automatically injected when used as a method parameter
>
> - Excluded from parameter count limits and JSON schema generation
>
> - Provides convenient access to metadata through the `get(String key)` method
>
> - If no metadata is present in the request, an empty `McpMeta` object is injected

#### 在工具中使用（Usage in Tools）

```java
@McpTool(name = "contextual-tool", description = "Tool with metadata access")
public String processWithContext(
        @McpToolParam(description = "Input data", required = true) String data,
        McpMeta meta) {

    // Access metadata from the request
    String userId = (String) meta.get("userId");
    String sessionId = (String) meta.get("sessionId");
    String userRole = (String) meta.get("userRole");

    // Use metadata to customize behavior
    if ("admin".equals(userRole)) {
        return processAsAdmin(data, userId);
    } else {
        return processAsUser(data, userId);
    }
}
```

#### 在资源中使用（Usage in Resources）

```java
@McpResource(uri = "secure-data://{id}", name = "Secure Data")
public ReadResourceResult getSecureData(String id, McpMeta meta) {

    String requestingUser = (String) meta.get("requestingUser");
    String accessLevel = (String) meta.get("accessLevel");

    // Check access permissions using metadata
    if (!"admin".equals(accessLevel)) {
        return ReadResourceResult.builder(List.of(
            TextResourceContents.builder("secure-data://" + id,
                "Access denied").mimeType("text/plain").build()
        )).build();
    }

    String data = loadSecureData(id);
    return ReadResourceResult.builder(List.of(
        TextResourceContents.builder("secure-data://" + id,
            data).mimeType("text/plain").build()
    )).build();
}
```

#### 在提示词中使用（Usage in Prompts）

```java
@McpPrompt(name = "localized-prompt", description = "Localized prompt generation")
public GetPromptResult localizedPrompt(
        @McpArg(name = "topic", required = true) String topic,
        McpMeta meta) {

    String language = (String) meta.get("language");
    String region = (String) meta.get("region");

    // Generate localized content based on metadata
    String message = generateLocalizedMessage(topic, language, region);

    return GetPromptResult.builder(List.of(new PromptMessage(Role.ASSISTANT, TextContent.builder(message).build())))
        .description("Localized Prompt")
        .build();
}
```

### @McpProgressToken（@McpProgressToken）

`@McpProgressToken` 注解标记一个参数，用于接收来自 MCP 请求的进度令牌。

> [!quote]- 英文原文
> The `@McpProgressToken` annotation marks a parameter to receive progress tokens from MCP requests.

#### 概述（Overview）

- 参数类型应为 `String`

- 自动接收请求中的进度令牌值

- 不纳入生成的 JSON schema

- 如果没有进度令牌，则注入 `null`

- 用于跟踪长时间运行的操作

> [!quote]- 英文原文
> - Parameter type should be `String`
>
> - Automatically receives the progress token value from the request
>
> - Excluded from the generated JSON schema
>
> - If no progress token is present, `null` is injected
>
> - Used for tracking long-running operations

#### 在工具中使用（Usage in Tools）

```java
@McpTool(name = "long-operation", description = "Long-running operation with progress")
public String performLongOperation(
        @McpProgressToken String progressToken,
        @McpToolParam(description = "Operation name", required = true) String operation,
        @McpToolParam(description = "Duration in seconds", required = true) int duration,
        McpSyncServerExchange exchange) {

    if (progressToken != null) {
        // Send initial progress
        exchange.progressNotification(ProgressNotification.builder(progressToken, 0.0)
            .total(1.0).message("Starting " + operation).build());

        // Simulate work with progress updates
        for (int i = 1; i <= duration; i++) {
            Thread.sleep(1000);
            double progress = (double) i / duration;

            exchange.progressNotification(ProgressNotification.builder(progressToken, progress)
                .total(1.0).message(String.format("Processing... %d%%", (int)(progress * 100))).build());
        }
    }

    return "Operation " + operation + " completed";
}
```

#### 在资源中使用（Usage in Resources）

```java
@McpResource(uri = "large-file://{path}", name = "Large File Resource")
public ReadResourceResult getLargeFile(
        @McpProgressToken String progressToken,
        String path,
        McpSyncServerExchange exchange) {

    File file = new File(path);
    long fileSize = file.length();

    if (progressToken != null) {
        // Track file reading progress
        exchange.progressNotification(ProgressNotification.builder(progressToken, 0.0)
            .total(fileSize).message("Reading file").build());
    }

    String content = readFileWithProgress(file, progressToken, exchange);

    if (progressToken != null) {
        exchange.progressNotification(ProgressNotification.builder(progressToken, fileSize)
            .total(fileSize).message("File read complete").build());
    }

    return ReadResourceResult.builder(List.of(
        TextResourceContents.builder("large-file://" + path, content).mimeType("text/plain").build()
    )).build();
}
```

### McpSyncRequestContext / McpAsyncRequestContext（McpSyncRequestContext / McpAsyncRequestContext）

请求上下文对象提供对 MCP 请求信息和服务器端操作的统一访问。

> [!quote]- 英文原文
> Request context objects provide unified access to MCP request information and server-side operations.

#### 概述（Overview）

- 为请求以及服务器发往客户端的请求提供统一接口

- 用作参数时会自动注入

- 不参与 JSON schema 生成

- 支持日志、进度通知、采样、信息征询以及 roots 访问等高级功能

- 需要有会话：无状态服务器会跳过声明了它的方法，并给出警告

> [!quote]- 英文原文
> - Provides a unified interface to the request and to the requests from the server to the client
>
> - Automatically injected when used as a parameter
>
> - Excluded from JSON schema generation
>
> - Enables advanced features like logging, progress notifications, sampling, elicitation, and roots access
>
> - Needs a session: a stateless server skips methods that declare it, with a warning

> [!note] 说明
> 现代服务器（`spring.ai.mcp.server.protocol=MODERN`）没有可供回调的会话，因此会跳过声明了 `McpSyncRequestContext`、`McpAsyncRequestContext` 或服务器 exchange 的方法，并给出警告。请改用 `McpModernRequestContext`，以及用于进度的 SDK notifier，参见[[MCP 2026-07-28 Servers#请求上下文（Request Context）|请求上下文]]。

> [!quote]- 英文原文
> The modern server (`spring.ai.mcp.server.protocol=MODERN`) has no session to call back on, so it skips methods that declare `McpSyncRequestContext`, `McpAsyncRequestContext` or a server exchange, with a warning.
> Declare `McpModernRequestContext` there, and the SDK notifier for progress, see [[MCP 2026-07-28 Servers#请求上下文（Request Context）|Request Context]].

#### 上下文读取方法（Context Getters）

`McpSyncRequestContext` 和 `McpAsyncRequestContext` 都暴露以下只读上下文：

| 方法 | 说明 |
| --- | --- |
| `request()` | 原始 MCP 请求（例如 `CallToolRequest`、`ReadResourceRequest`）。使用 `request().progressToken()` 访问进度令牌。 |
| `exchange()` | 底层服务器 exchange（`McpSyncServerExchange` / `McpAsyncServerExchange`）。 |
| `sessionId()` | 当前会话标识符。 |
| `clientInfo()` | 客户端实现信息（`Implementation`）。 |
| `clientCapabilities()` | 客户端声明的能力。 |
| `requestMeta()` | 请求 `_meta` 字段中的元数据映射。如果已经在使用上下文对象，优先使用该方法而不是注入 `McpMeta`。 |
| `transportContext()` | 传输层上下文（`McpTransportContext`）。 |

> [!quote]- 英文原文
> Both `McpSyncRequestContext` and `McpAsyncRequestContext` expose the following read-only context:
>
> | Method | Description |
> | --- | --- |
> | `request()` | The original MCP request (e.g., `CallToolRequest`, `ReadResourceRequest`). Use `request().progressToken()` to access the progress token. |
> | `exchange()` | The underlying server exchange (`McpSyncServerExchange` / `McpAsyncServerExchange`). |
> | `sessionId()` | The current session identifier. |
> | `clientInfo()` | The client implementation info (`Implementation`). |
> | `clientCapabilities()` | The capabilities declared by the client. |
> | `requestMeta()` | Metadata map from the `_meta` field of the request. Prefer this over injecting `McpMeta` when already using a context object. |
> | `transportContext()` | The transport-level context (`McpTransportContext`). |

#### McpSyncRequestContext 的功能（McpSyncRequestContext Features）

```java
public record UserInfo(String name, String email, int age) {}

@McpTool(name = "advanced-tool", description = "Tool with full server capabilities")
public String advancedTool(
        McpSyncRequestContext context,
        @McpToolParam(description = "Input", required = true) String input) {

    // Send logging notification
    context.info("Processing: " + input);

    // Ping the client
    context.ping();

    // Send progress updates
    context.progress(50); // 50% complete

    // Check if elicitation is supported before using it
    if (context.elicitEnabled()) {
        // Request additional information from user
        StructuredElicitResult<UserInfo> elicitResult = context.elicit(
            e -> e.message("Need additional information"),
            UserInfo.class
        );

        if (elicitResult.action() == ElicitResult.Action.ACCEPT) {
            UserInfo userInfo = elicitResult.structuredContent();
            // Use the user information
        }
    }

    // Check if sampling is supported before using it
    if (context.sampleEnabled()) {
        // Request LLM sampling
        CreateMessageResult samplingResult = context.sample(
            s -> s.message("Process: " + input)
                .modelPreferences(pref -> pref.modelHints("gpt-5.4-mini"))
        );
    }

    // Access client root directories (only available in stateful mode)
    if (context.rootsEnabled()) {
        ListRootsResult roots = context.roots();
        roots.roots().forEach(root -> context.info("Client root: " + root.uri()));
    }

    return "Processed with advanced features";
}
```

#### McpAsyncRequestContext 的功能（McpAsyncRequestContext Features）

```java
public record UserInfo(String name, String email, int age) {}

@McpTool(name = "async-advanced-tool", description = "Async tool with server capabilities")
public Mono<String> asyncAdvancedTool(
        McpAsyncRequestContext context,
        @McpToolParam(description = "Input", required = true) String input) {

    return context.info("Async processing: " + input)
        .then(context.progress(25))
        .then(context.ping())
        .then(context.elicitEnabled())
        .flatMap(elicitEnabled -> elicitEnabled
            // Perform elicitation if supported
            ? context.elicit(UserInfo.class)
                .map(result -> result.action() == ElicitResult.Action.ACCEPT
                    ? "Processing for user: " + result.structuredContent().name()
                    : "Processing...")
            : Mono.just("Processing..."))
        .flatMap(msg -> context.sampleEnabled()
            // Perform sampling if supported
            .flatMap(sampleEnabled -> sampleEnabled
                ? context.sample("Process: " + input).map(result -> "Completed: " + result.content())
                : Mono.just("Completed: " + msg)));
}
```

### McpTransportContext（McpTransportContext）

用于无状态操作的轻量级上下文。

> [!quote]- 英文原文
> Lightweight context for stateless operations.

#### 概述（Overview）

- 提供最小上下文，不包含完整的服务器 exchange

- 用于无状态实现

- 用作参数时会自动注入

- 不参与 JSON schema 生成

> [!quote]- 英文原文
> - Provides minimal context without full server exchange
>
> - Used in stateless implementations
>
> - Automatically injected when used as a parameter
>
> - Excluded from JSON schema generation

#### 用法示例（Usage Example）

```java
@McpTool(name = "stateless-tool", description = "Stateless tool with context")
public String statelessTool(
        McpTransportContext context,
        @McpToolParam(description = "Input", required = true) String input) {

    // Limited context access
    // Useful for transport-level operations

    return "Processed in stateless mode: " + input;
}

@McpResource(uri = "stateless://{id}", name = "Stateless Resource")
public ReadResourceResult statelessResource(
        McpTransportContext context,
        String id) {

    // Access transport context if needed
    String data = loadData(id);

    return ReadResourceResult.builder(List.of(
        TextResourceContents.builder("stateless://" + id, data).mimeType("text/plain").build()
    )).build();
}
```

### CallToolRequest（CallToolRequest）

供需要访问完整请求、使用动态 schema 的工具使用的特殊参数。

> [!quote]- 英文原文
> Special parameter for tools that need access to the full request with dynamic schema.

#### 概述（Overview）

- 提供对完整工具请求的访问

- 支持在运行时动态处理 schema

- 自动注入，并且不参与 schema 生成

- 适用于需要适应不同输入 schema 的灵活工具

> [!quote]- 英文原文
> - Provides access to the complete tool request
>
> - Enables dynamic schema handling at runtime
>
> - Automatically injected and excluded from schema generation
>
> - Useful for flexible tools that adapt to different input schemas

#### 用法示例（Usage Examples）

```java
@McpTool(name = "dynamic-tool", description = "Tool with dynamic schema support")
public CallToolResult processDynamicSchema(CallToolRequest request) {
    Map<String, Object> args = request.arguments();

    // Process based on whatever schema was provided at runtime
    StringBuilder result = new StringBuilder("Processed:\n");

    for (Map.Entry<String, Object> entry : args.entrySet()) {
        result.append("  ").append(entry.getKey())
              .append(": ").append(entry.getValue()).append("\n");
    }

    return CallToolResult.builder()
        .addTextContent(result.toString())
        .build();
}
```

#### 混合参数（Mixed Parameters）

```java
@McpTool(name = "hybrid-tool", description = "Tool with typed and dynamic parameters")
public String processHybrid(
        @McpToolParam(description = "Operation", required = true) String operation,
        @McpToolParam(description = "Priority", required = false) Integer priority,
        CallToolRequest request) {

    // Use typed parameters for known fields
    String result = "Operation: " + operation;
    if (priority != null) {
        result += " (Priority: " + priority + ")";
    }

    // Access additional dynamic arguments
    Map<String, Object> allArgs = request.arguments();

    // Remove known parameters to get only additional ones
    Map<String, Object> additionalArgs = new HashMap<>(allArgs);
    additionalArgs.remove("operation");
    additionalArgs.remove("priority");

    if (!additionalArgs.isEmpty()) {
        result += " with " + additionalArgs.size() + " additional parameters";
    }

    return result;
}
```

#### 带进度令牌（With Progress Token）

```java
@McpTool(name = "flexible-with-progress", description = "Flexible tool with progress")
public CallToolResult flexibleWithProgress(
        @McpProgressToken String progressToken,
        CallToolRequest request,
        McpSyncServerExchange exchange) {

    Map<String, Object> args = request.arguments();

    if (progressToken != null) {
        exchange.progressNotification(ProgressNotification.builder(progressToken, 0.0)
            .total(1.0).message("Processing dynamic request").build());
    }

    // Process dynamic arguments
    String result = processDynamicArgs(args);

    if (progressToken != null) {
        exchange.progressNotification(ProgressNotification.builder(progressToken, 1.0)
            .total(1.0).message("Complete").build());
    }

    return CallToolResult.builder()
        .addTextContent(result)
        .build();
}
```

### ToolContext（ToolContext）

客户端的 `@McpElicitation` 和 `@McpProgress` 方法可以额外接收其所服务的工具调用的 `ToolContext` 作为参数。它保存了应用随聊天请求传入的条目，例如 `chatClient.prompt(…​).toolContext(Map.of("user", userName))`，这样处理器就知道请求属于哪个调用方。该示例采用 `io.modelcontextprotocol.modern.McpSchema` 的现代 schema 类型；处理器也可以采用 `io.modelcontextprotocol.spec.McpSchema` 的旧版类型：

> [!quote]- 英文原文
> The `@McpElicitation` and `@McpProgress` methods of a client can take the `ToolContext` of the tool call that they serve, as an additional parameter. It holds the entries that the application passes with the chat request, for example `chatClient.prompt(…​).toolContext(Map.of("user", userName))`, so the handler knows which caller a request belongs to. The example takes the modern schema types of `io.modelcontextprotocol.modern.McpSchema`; a handler can also take the legacy types of `io.modelcontextprotocol.spec.McpSchema`:

```java
@McpElicitation(clients = "tickets")
public ElicitResult confirm(ElicitFormRequest request, ToolContext toolContext) {
    String user = (String) toolContext.getContext().get("user");
    boolean confirmed = askUser(user, request.message());
    return confirmed ? ElicitResult.accept(Map.of("confirmed", true)) : ElicitResult.decline();
}
```

对于使用 MCP 2026-07-28（“现代”）协议版本的连接，`ToolContext` 会被设置，两种客户端类型都是如此。对于旧版连接（其信息征询请求和进度通知并不与某次工具调用绑定），以及应用直接使用的现代客户端，它为 `null`。参见[[MCP 2026-07-28 Connections#信息征询与进度处理器（Elicitation and Progress Handlers）|信息征询与进度处理器]]。

> [!quote]- 英文原文
> The `ToolContext` is set for the connections that speak the MCP 2026-07-28 ("modern") protocol revision, for both client types. It is `null` for a legacy connection, whose elicitation requests and progress notifications are not tied to a tool call, and for a modern client that the application uses directly. See [[MCP 2026-07-28 Connections#信息征询与进度处理器（Elicitation and Progress Handlers）|Elicitation and Progress Handlers]].

## 参数注入规则（Parameter Injection Rules）

### 自动注入（Automatic Injection）

以下参数由框架自动注入：

1. `McpMeta` - 来自请求 `_meta` 字段的元数据

2. `@McpProgressToken String` - 进度令牌（如果可用）

3. `McpSyncRequestContext` / `McpAsyncRequestContext` - 统一的请求上下文（推荐使用，不适用于无状态服务器）

4. `McpSyncServerExchange` / `McpAsyncServerExchange` - 底层服务器 exchange 上下文（仅限有状态）

5. `McpTransportContext` - 用于无状态操作的传输上下文

6. `CallToolRequest` - 用于动态 schema 的完整工具请求（仅限工具）

7. `ToolContext` - 工具调用的工具上下文（仅限客户端的 `@McpElicitation` 和 `@McpProgress` 方法）

> [!quote]- 英文原文
> The following parameters are automatically injected by the framework:
>
> 1. `McpMeta` - Metadata from the `_meta` field of the request
>
> 2. `@McpProgressToken String` - Progress token if available
>
> 3. `McpSyncRequestContext` / `McpAsyncRequestContext` - Unified request context (recommended, not on stateless servers)
>
> 4. `McpSyncServerExchange` / `McpAsyncServerExchange` - Low-level server exchange context (stateful only)
>
> 5. `McpTransportContext` - Transport context for stateless operations
>
> 6. `CallToolRequest` - Full tool request for dynamic schema (tools only)
>
> 7. `ToolContext` - Tool context of the tool call (client `@McpElicitation` and `@McpProgress` methods only)

现代服务器会注入自己的类型来替代第 3 和第 4 项：`McpModernRequestContext`、SDK 的 `McpRequestContext`、`McpSyncNotifier` 或 `McpAsyncNotifier`，以及现代的 `CallToolRequest`、`ReadResourceRequest` 或 `GetPromptRequest`。参见[[MCP 2026-07-28 Servers#工具、资源、提示词和补全（Tools, Resources, Prompts and Completions）|工具、资源、提示词与补全]]。

> [!quote]- 英文原文
> The modern server injects its own types instead of 3 and 4: `McpModernRequestContext`, the SDK `McpRequestContext`, the `McpSyncNotifier` or `McpAsyncNotifier`, and the modern `CallToolRequest`, `ReadResourceRequest` or `GetPromptRequest`. See [[MCP 2026-07-28 Servers#工具、资源、提示词和补全（Tools, Resources, Prompts and Completions）|Tools, Resources, Prompts and Completions]].

### Schema 生成（Schema Generation）

特殊参数不参与 JSON schema 生成：

- 它们不会出现在工具的输入 schema 中

- 它们不计入参数数量上限

- 它们对 MCP 客户端不可见

> [!quote]- 英文原文
> Special parameters are excluded from JSON schema generation:
>
> - They don’t appear in the tool’s input schema
>
> - They don’t count towards parameter limits
>
> - They’re not visible to MCP clients

### 空值处理（Null Handling）

- `McpMeta` - 永不为 null，无元数据时为空对象

- `@McpProgressToken` - 如果未提供令牌，可以为 null

- 服务器 exchange - 配置正确时永不为 null

- `CallToolRequest` - 对工具方法而言永不为 null

> [!quote]- 英文原文
> - `McpMeta` - Never null, empty object if no metadata
>
> - `@McpProgressToken` - Can be null if no token provided
>
> - Server exchanges - Never null when properly configured
>
> - `CallToolRequest` - Never null for tool methods

## 最佳实践（Best Practices）

### 使用 McpMeta 获取上下文（Use McpMeta for Context）

```java
@McpTool(name = "context-aware", description = "Context-aware tool")
public String contextAware(
        @McpToolParam(description = "Data", required = true) String data,
        McpMeta meta) {

    // Always check for null values in metadata
    String userId = (String) meta.get("userId");
    if (userId == null) {
        userId = "anonymous";
    }

    return processForUser(data, userId);
}
```

### 进度令牌空值检查（Progress Token Null Checks）

```java
@McpTool(name = "safe-progress", description = "Safe progress handling")
public String safeProgress(
        @McpProgressToken String progressToken,
        @McpToolParam(description = "Task", required = true) String task,
        McpSyncServerExchange exchange) {

    // Always check if progress token is available
    if (progressToken != null) {
        exchange.progressNotification(ProgressNotification.builder(progressToken, 0.0)
            .total(1.0).message("Starting").build());
    }

    // Perform work...

    if (progressToken != null) {
        exchange.progressNotification(ProgressNotification.builder(progressToken, 1.0)
            .total(1.0).message("Complete").build());
    }

    return "Task completed";
}
```

### 选择合适的上下文（Choose the Right Context）

- 在有会话的服务器上，使用 `McpSyncRequestContext` / `McpAsyncRequestContext` 统一访问请求上下文，其辅助方法便捷易用

- 对于仅需传输层上下文的简单无状态操作，使用 `McpTransportContext`

- 对于最简单的场景，可以完全省略上下文参数

> [!quote]- 英文原文
> - Use `McpSyncRequestContext` / `McpAsyncRequestContext` for unified access to the request context with convenient helper methods, on servers with sessions
>
> - Use `McpTransportContext` for simple stateless operations when you only need transport-level context
>
> - Omit context parameters entirely for the simplest cases

### 能力检查（Capability Checking）

在使用客户端功能之前，请始终检查能力支持情况：

> [!quote]- 英文原文
> Always check capability support before using client features:

```java
@McpTool(name = "capability-aware", description = "Tool that checks capabilities")
public String capabilityAware(
        McpSyncRequestContext context,
        @McpToolParam(description = "Data", required = true) String data) {

    // Check if elicitation is supported before using it
    if (context.elicitEnabled()) {
        // Safe to use elicitation
        var result = context.elicit(UserInfo.class);
        // Process result...
    }

    // Check if sampling is supported before using it
    if (context.sampleEnabled()) {
        // Safe to use sampling
        var samplingResult = context.sample("Process: " + data);
        // Process result...
    }

    // Note: stateless servers skip methods that declare McpSyncRequestContext,
    // so this method runs only on servers with sessions

    return "Processed with capability awareness";
}
```

## 其他资源（Additional Resources）

- [[MCP Annotations|MCP 注解概述]]

- [[Server Annotations|服务器注解]]

- [[Client Annotations|客户端注解]]

- [[Examples|示例]]

> [!quote]- 英文原文
> - [[MCP Annotations|MCP Annotations Overview]]
>
> - [[Server Annotations]]
>
> - [[Client Annotations]]
>
> - [[Examples]]

**来源**：[MCP Annotations Special Parameters](https://docs.spring.io/spring-ai/reference/mcp/annotations/special-params.html) · Spring AI 2.1.1 · 译于 2026-12-20
