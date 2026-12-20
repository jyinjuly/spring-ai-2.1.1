---
title: MCP 服务器注解
source: https://docs.spring.io/spring-ai/reference/mcp/annotations/server.html
source_title: MCP Server Annotations
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 服务器注解（MCP Server Annotations）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

MCP 服务器注解提供了一种声明式的方式，使用 Java 注解实现 MCP 服务器功能。这些注解简化了工具、资源、提示词和补全处理器的创建。

> [!quote]- 英文原文
> The MCP Server Annotations provide a declarative way to implement MCP server functionality using Java annotations. These annotations simplify the creation of tools, resources, prompts, and completion handlers.

## 服务器注解（Server Annotations）

### @McpTool 注解（@McpTool）

`@McpTool` 注解将方法标记为 MCP 工具实现，并自动生成 JSON schema。

> [!quote]- 英文原文
> The `@McpTool` annotation marks a method as an MCP tool implementation with automatic JSON schema generation.

#### 基本用法（Basic Usage）

```java
@Component
public class CalculatorTools {

    @McpTool(name = "add", description = "Add two numbers together")
    public int add(
            @McpToolParam(description = "First number", required = true) int a,
            @McpToolParam(description = "Second number", required = true) int b) {
        return a + b;
    }
}
```

#### 注解属性（Annotation Attributes）

`@McpTool` 注解支持以下属性：

| 属性 | 默认值 | 描述 |
| --- | --- | --- |
| `name` | 方法名 | 工具标识符。未提供时默认为方法名。 |
| `description` | `""` | 工具的人类可读描述。 |
| `title` | `""` | 面向 UI 和最终用户场景——针对人类可读性进行了优化。如果未提供，则使用 `name` 进行显示。（优先级：`annotations.title` > `title` > `name`） |
| `generateOutputSchema` | `false` | 如果为 `true`，则为非原始返回类型自动生成 JSON 输出 schema。 |
| `annotations` | `@McpAnnotations` | 提供给客户端的附加提示（见下文的工具注解）。 |
| `metaProvider` | `DefaultMetaProvider.class` | 实现 `MetaProvider` 的类，为工具声明中的 `_meta` 字段提供数据。 |
| `icons` | `{}` | 在工具定义中发布的可选 `@McpIcon` 条目（`src`、`mimeType`、`sizes`、`theme`）。 |
| `requiredCapabilities` | `{}` | 工具无法缺少的 `McpClientCapability` 值（`ELICITATION_FORM`、`ELICITATION_URL`、`SAMPLING`、`ROOTS`）。如果请求未声明这些能力，现代服务器会在方法运行之前以 `-32021` 拒绝该请求；旧版服务器则忽略该属性并给出警告。 |

> [!quote]- 英文原文
> The `@McpTool` annotation supports the following attributes:
>
> | Attribute | Default | Description |
> | --- | --- | --- |
> | `name` | method name | The tool identifier. Defaults to the method name if not provided. |
> | `description` | `""` | Human-readable description of the tool. |
> | `title` | `""` | Intended for UI and end-user contexts — optimized to be human-readable. If not provided, `name` is used for display. (Precedence: `annotations.title` > `title` > `name`) |
> | `generateOutputSchema` | `false` | If `true`, automatically generates a JSON output schema for non-primitive return types. |
> | `annotations` | `@McpAnnotations` | Additional hints for clients (see tool annotations below). |
> | `metaProvider` | `DefaultMetaProvider.class` | Class implementing `MetaProvider` that supplies data for the `_meta` field in the tool declaration. |
> | `icons` | `{}` | Optional `@McpIcon` entries (`src`, `mimeType`, `sizes`, `theme`) published in the tool definition. |
> | `requiredCapabilities` | `{}` | `McpClientCapability` values (`ELICITATION_FORM`, `ELICITATION_URL`, `SAMPLING`, `ROOTS`) the tool cannot work without. The modern server refuses a request that does not declare them with `-32021` before the method runs; the legacy servers ignore the attribute with a warning. |

#### 工具注解（提示）（Tool Annotations (Hints)）

```java
@McpTool(name = "calculate-area",
         description = "Calculate the area of a rectangle",
         title = "Rectangle Area Calculator",
         generateOutputSchema = true,
         annotations = @McpTool.McpAnnotations(
             title = "Rectangle Area Calculator",
             readOnlyHint = true,
             destructiveHint = false,
             idempotentHint = true
         ))
public AreaResult calculateRectangleArea(
        @McpToolParam(description = "Width", required = true) double width,
        @McpToolParam(description = "Height", required = true) double height) {

    return new AreaResult(width * height, "square units");
}
```

`McpAnnotations` 嵌套注解提供客户端提示：

| 提示 | 默认值 | 描述 |
| --- | --- | --- |
| `title` | `""` | 工具的人类可读标题。 |
| `readOnlyHint` | `false` | 如果为 `true`，该工具不修改其环境。 |
| `destructiveHint` | `true` | 如果为 `true`，该工具可能执行破坏性更新（仅在 `readOnlyHint == false` 时有意义）。 |
| `idempotentHint` | `false` | 如果为 `true`，使用相同参数调用不会产生额外效果（仅在 `readOnlyHint == false` 时有意义）。 |
| `openWorldHint` | `true` | 如果为 `true`，该工具可能与外部实体交互（例如网页搜索）。如果为 `false`，则领域是封闭的。 |

> [!quote]- 英文原文
> The `McpAnnotations` nested annotation provides client hints:
>
> | Hint | Default | Description |
> | --- | --- | --- |
> | `title` | `""` | Human-readable title for the tool. |
> | `readOnlyHint` | `false` | If `true`, the tool does not modify its environment. |
> | `destructiveHint` | `true` | If `true`, the tool may perform destructive updates (meaningful only when `readOnlyHint == false`). |
> | `idempotentHint` | `false` | If `true`, calling with the same arguments has no additional effect (meaningful only when `readOnlyHint == false`). |
> | `openWorldHint` | `true` | If `true`, the tool may interact with external entities (e.g., web search). If `false`, the domain is closed. |

#### 使用请求上下文（With Request Context）

工具可以访问请求上下文以执行高级操作：

> [!quote]- 英文原文
> Tools can access the request context for advanced operations:

```java
@McpTool(name = "process-data", description = "Process data with request context")
public String processData(
        McpSyncRequestContext context,
        @McpToolParam(description = "Data to process", required = true) String data) {

    // Send logging notification
    context.info("Processing data: " + data);

    // Send progress notification (using convenient method)
    context.progress(p -> p.progress(0.5).total(1.0).message("Processing..."));

    // Ping the client
    context.ping();

    return "Processed: " + data.toUpperCase();
}
```

#### 动态 Schema 支持（Dynamic Schema Support）

工具可以接受 `CallToolRequest`，以便在运行时处理 schema：

> [!quote]- 英文原文
> Tools can accept `CallToolRequest` for runtime schema handling:

```java
@McpTool(name = "flexible-tool", description = "Process dynamic schema")
public CallToolResult processDynamic(CallToolRequest request) {
    Map<String, Object> args = request.arguments();

    // Process based on runtime schema
    String result = "Processed " + args.size() + " arguments dynamically";

    return CallToolResult.builder()
        .addTextContent(result)
        .build();
}
```

#### 进度跟踪（Progress Tracking）

工具可以接收进度令牌，用于跟踪长时间运行的操作：

> [!quote]- 英文原文
> Tools can receive progress tokens for tracking long-running operations:

```java
@McpTool(name = "long-task", description = "Long-running task with progress")
public String performLongTask(
        McpSyncRequestContext context,
        @McpToolParam(description = "Task name", required = true) String taskName) {

    // Access progress token from context
    Object progressToken = context.request().progressToken();

    if (progressToken != null) {
        context.progress(p -> p.progress(0.0).total(1.0).message("Starting task"));

        // Perform work...

        context.progress(p -> p.progress(1.0).total(1.0).message("Task completed"));
    }

    return "Task " + taskName + " completed";
}
```

#### 异常处理（Exception Handling）

由 `@McpTool` 方法抛出的异常遵循普通 [[Tool Specification Reference#异常处理（Exception Handling）|Spring AI `@Tool` 方法]]的同一约定。

- `RuntimeException` 会被转换为表示错误的 `CallToolResult` 并传递给模型，模型可以据此推理或重试。

- 已声明的受检异常或 `Error` 会向上冒泡并使工具调用失败，因此不会传递给模型。

> [!quote]- 英文原文
> Exceptions thrown by an `@McpTool` method follow the same contract as regular [[Tool Specification Reference#异常处理（Exception Handling）|Spring AI `@Tool` methods]].
>
> - A `RuntimeException` is converted to an error `CallToolResult` and conveyed to the model, which can reason about it or retry.
>
> - A declared checked exception or an `Error` bubbles up and fails the tool call, so it is not conveyed to the model.

换言之，如果你不希望某个失败到达模型，请在工具方法的签名中声明一个受检异常并将其抛出。

> [!quote]- 英文原文
> In other words, if you do not want a failure to reach the model, declare a checked exception in the tool method signature and throw it.

```java
@McpTool(name = "read-file", description = "Read a file from disk")
public String readFile(@McpToolParam(description = "Path", required = true) String path) throws IOException {
    // An IOException bubbles up and fails the tool call instead of being
    // sent back to the model as an error result.
    return Files.readString(Path.of(path));
}
```

相比之下，`RuntimeException` 会作为错误结果报告给模型，以便模型能够恢复。

> [!quote]- 英文原文
> A `RuntimeException`, by contrast, is reported to the model as an error result so it can recover.

```java
@McpTool(name = "divide", description = "Divide two numbers")
public double divide(int a, int b) {
    if (b == 0) {
        // Conveyed to the model as an error result.
        throw new IllegalArgumentException("Cannot divide by zero");
    }
    return (double) a / b;
}
```

> [!note] 说明
> 协议级别的 `McpError` 异常（例如用于 URL elicitation 以及其他 MCP 协议流程的异常）始终传播到 MCP 协议层，而不会被转换为错误的 `CallToolResult`。无论 `McpError` 是直接抛出，还是通过响应式返回类型（`Mono` 或 `Flux`）发出，都是如此。

> [!quote]- 英文原文
> Protocol-level `McpError` exceptions (for example, those used for URL elicitation and other MCP protocol flows) always propagate to the MCP protocol layer rather than being converted to an error `CallToolResult`. This applies whether the `McpError` is thrown directly or emitted through a reactive return type (`Mono` or `Flux`).

### @McpResource 注解（@McpResource）

`@McpResource` 注解通过 URI 模板提供对资源的访问。

> [!quote]- 英文原文
> The `@McpResource` annotation provides access to resources via URI templates.

#### 注解属性（Annotation Attributes）

| 属性 | 默认值 | 描述 |
| --- | --- | --- |
| `uri` | `""` | 资源的 URI（或 URI 模板）。使用 `{varName}` 表示模板变量。 |
| `name` | `""` | 编程使用的标识符。当缺少 `title` 时也用作显示名称。 |
| `title` | `""` | 可选的、用于显示的人类可读名称。 |
| `description` | `""` | 描述该资源代表什么。 |
| `mimeType` | `"text/plain"` | 资源内容的 MIME 类型。 |
| `metaProvider` | `DefaultMetaProvider.class` | 实现 `MetaProvider` 的类，为 `_meta` 字段提供数据。 |
| `annotations` | `@McpAnnotations(…​)` | 用于受众、优先级和最后修改元数据的客户端注解。 |
| `ttlMs` | `0` | 客户端可缓存读取结果的时长（毫秒）。仅由现代服务器（`protocol=MODERN`）传输；其他情况下会被忽略并给出警告。 |
| `cacheScope` | `CacheScope.PRIVATE` | 缓存的读取结果是否可以在授权上下文之间共享（`PUBLIC`），还是不可以（`PRIVATE`）。仅由现代服务器传输。 |
| `icons` | `{}` | 在资源定义中发布的可选 `@McpIcon` 条目。 |
| `size` | `-1` | 已知时资源内容的大小（字节）；`-1` 表示不设置。 |
| `requiredCapabilities` | `{}` | 资源无法缺少的 `McpClientCapability` 值（`ELICITATION_FORM`、`ELICITATION_URL`、`SAMPLING`、`ROOTS`）。如果请求未声明这些能力，现代服务器会在方法运行之前以 `-32021` 拒绝该请求；旧版服务器则忽略该属性并给出警告。 |

> [!quote]- 英文原文
> | Attribute | Default | Description |
> | --- | --- | --- |
> | `uri` | `""` | The URI (or URI template) of the resource. Use `{varName}` for template variables. |
> | `name` | `""` | Programmatic identifier. Also used as display name when `title` is absent. |
> | `title` | `""` | Optional human-readable name for display purposes. |
> | `description` | `""` | Description of what the resource represents. |
> | `mimeType` | `"text/plain"` | The MIME type of the resource content. |
> | `metaProvider` | `DefaultMetaProvider.class` | Class implementing `MetaProvider` that supplies data for the `_meta` field. |
> | `annotations` | `@McpAnnotations(…​)` | Client annotations for audience, priority, and last-modified metadata. |
> | `ttlMs` | `0` | How long, in milliseconds, clients may cache the read result. Only transmitted by the modern (`protocol=MODERN`) server; ignored with a warning otherwise. |
> | `cacheScope` | `CacheScope.PRIVATE` | Whether a cached read result may be shared across authorization contexts (`PUBLIC`) or not (`PRIVATE`). Only transmitted by the modern server. |
> | `icons` | `{}` | Optional `@McpIcon` entries published in the resource definition. |
> | `size` | `-1` | Size of the resource content in bytes when known; `-1` leaves it unset. |
> | `requiredCapabilities` | `{}` | `McpClientCapability` values (`ELICITATION_FORM`, `ELICITATION_URL`, `SAMPLING`, `ROOTS`) the resource cannot work without. The modern server refuses a request that does not declare them with `-32021` before the method runs; the legacy servers ignore the attribute with a warning. |

资源使用的嵌套 `McpAnnotations` 支持：

| 属性 | 默认值 | 描述 |
| --- | --- | --- |
| `audience` | `{Role.USER}` | 描述预期的使用者（`Role.USER`、`Role.ASSISTANT` 或两者）。 |
| `priority` | `0.5` | 重要性从 `0.0`（最低）到 `1.0`（最高）。值为 `1.0` 表示实际上是必需的。 |
| `lastModified` | `""` | 资源最后修改时间的 ISO 8601 日期时间。 |

> [!quote]- 英文原文
> The nested `McpAnnotations` for resources supports:
>
> | Attribute | Default | Description |
> | --- | --- | --- |
> | `audience` | `{Role.USER}` | Describes intended consumers (`Role.USER`, `Role.ASSISTANT`, or both). |
> | `priority` | `0.5` | Importance from `0.0` (least) to `1.0` (most). A value of `1.0` indicates effectively required. |
> | `lastModified` | `""` | ISO 8601 date-time when the resource was last modified. |

#### 基本用法（Basic Usage）

```java
@Component
public class ResourceProvider {

    @McpResource(
        uri = "config://{key}",
        name = "Configuration",
        title = "App Configuration",
        description = "Provides configuration data")
    public String getConfig(String key) {
        return configData.get(key);
    }
}
```

#### 使用 ReadResourceResult（With ReadResourceResult）

```java
@McpResource(
    uri = "user-profile://{username}",
    name = "User Profile",
    description = "Provides user profile information")
public ReadResourceResult getUserProfile(String username) {
    String profileData = loadUserProfile(username);

    return ReadResourceResult.builder(List.of(
        TextResourceContents.builder(
            "user-profile://" + username,
            profileData).mimeType("application/json").build()
    )).build();
}
```

#### 使用请求上下文（With Request Context）

```java
@McpResource(
    uri = "data://{id}",
    name = "Data Resource",
    description = "Resource with request context")
public ReadResourceResult getData(
        McpSyncRequestContext context,
        String id) {

    // Send logging notification using convenient method
    context.info("Accessing resource: " + id);

    // Ping the client
    context.ping();

    String data = fetchData(id);

    return ReadResourceResult.builder(List.of(
        TextResourceContents.builder("data://" + id, data).mimeType("text/plain").build()
    )).build();
}
```

### @McpPrompt 注解（@McpPrompt）

`@McpPrompt` 注解为 AI 交互生成提示词消息。

> [!quote]- 英文原文
> The `@McpPrompt` annotation generates prompt messages for AI interactions.

#### 注解属性（Annotation Attributes）

| 属性 | 默认值 | 描述 |
| --- | --- | --- |
| `name` | `""` | 提示词的唯一标识符。 |
| `title` | `""` | 可选的、用于显示的人类可读名称。 |
| `description` | `""` | 可选的人类可读描述。 |
| `metaProvider` | `DefaultMetaProvider.class` | 实现 `MetaProvider` 的类，为 `_meta` 字段提供数据。 |
| `icons` | `{}` | 在提示词定义中发布的可选 `@McpIcon` 条目。 |
| `requiredCapabilities` | `{}` | 提示词无法缺少的 `McpClientCapability` 值（`ELICITATION_FORM`、`ELICITATION_URL`、`SAMPLING`、`ROOTS`）。如果请求未声明这些能力，现代服务器会在方法运行之前以 `-32021` 拒绝该请求；旧版服务器则忽略该属性并给出警告。 |

> [!quote]- 英文原文
> | Attribute | Default | Description |
> | --- | --- | --- |
> | `name` | `""` | Unique identifier for the prompt. |
> | `title` | `""` | Optional human-readable name for display purposes. |
> | `description` | `""` | Optional human-readable description. |
> | `metaProvider` | `DefaultMetaProvider.class` | Class implementing `MetaProvider` that supplies data for the `_meta` field. |
> | `icons` | `{}` | Optional `@McpIcon` entries published in the prompt definition. |
> | `requiredCapabilities` | `{}` | `McpClientCapability` values (`ELICITATION_FORM`, `ELICITATION_URL`, `SAMPLING`, `ROOTS`) the prompt cannot work without. The modern server refuses a request that does not declare them with `-32021` before the method runs; the legacy servers ignore the attribute with a warning. |

`@McpArg` 接受 `name`、`description`、`required`，以及自 2.1.0 起新增的 `title`（参数的显示名称）。`@McpToolParam` 接受 `description`、`required`，以及自 2.1.0 起新增的 `header`：当其为 `true` 时，参数的 schema 会携带 `x-mcp-header: <name>`，因此 Streamable HTTP 客户端还会将其作为 `Mcp-Param-<name>` 请求头发送，现代传输层会把这个请求头交给 SDK：如果某次调用省略了该请求头，或请求头与参数不一致，就会以 `-32020` 被拒绝，因此该请求头对相应的工具是必需的（其 schema 类型为 `string`、`integer` 或 `boolean` 的参数，包括枚举；其他类型会在启动时被拒绝）。该关键字由 2026-07-28 修订版定义，但 schema 生成器是共享的，因此旧版和无状态服务器也会发布它。较早修订版的客户端会忽略未知关键字，而该类型限制在每种服务器上都会于启动时生效。

> [!quote]- 英文原文
> `@McpArg` accepts `name`, `description`, `required` and, since 2.1.0, `title`, a display name for the argument. `@McpToolParam` accepts `description`, `required` and, since 2.1.0, `header`: when `true`, the parameter’s schema carries `x-mcp-header: <name>` so Streamable HTTP clients also send it as the `Mcp-Param-<name>` header, which the modern transports hand to the SDK: a call that omits the header or whose header disagrees with the argument is rejected with `-32020`, so the header is mandatory for that tool (parameters whose schema type is `string`, `integer` or `boolean`, which includes enums; other types are rejected at startup). The keyword is defined by the 2026-07-28 revision, but the schema generator is shared, so legacy and stateless servers publish it too. Clients of earlier revisions ignore unknown keywords, and the type restriction applies at startup on every server kind.

#### 基本用法（Basic Usage）

```java
@Component
public class PromptProvider {

    @McpPrompt(
        name = "greeting",
        description = "Generate a greeting message")
    public GetPromptResult greeting(
            @McpArg(name = "name", description = "User's name", required = true)
            String name) {

        String message = "Hello, " + name + "! How can I help you today?";

        return GetPromptResult.builder(List.of(new PromptMessage(Role.ASSISTANT, TextContent.builder(message).build())))
            .description("Greeting")
            .build();
    }
}
```

#### 使用可选参数（With Optional Arguments）

```java
@McpPrompt(
    name = "personalized-message",
    description = "Generate a personalized message")
public GetPromptResult personalizedMessage(
        @McpArg(name = "name", required = true) String name,
        @McpArg(name = "age", required = false) Integer age,
        @McpArg(name = "interests", required = false) String interests) {

    StringBuilder message = new StringBuilder();
    message.append("Hello, ").append(name).append("!\n\n");

    if (age != null) {
        message.append("At ").append(age).append(" years old, ");
        // Add age-specific content
    }

    if (interests != null && !interests.isEmpty()) {
        message.append("Your interest in ").append(interests);
        // Add interest-specific content
    }

    return GetPromptResult.builder(List.of(new PromptMessage(Role.ASSISTANT, TextContent.builder(message.toString()).build())))
        .description("Personalized Message")
        .build();
}
```

### @McpComplete 注解（@McpComplete）

`@McpComplete` 注解为提示词和资源 URI 模板提供自动补全功能。

> [!quote]- 英文原文
> The `@McpComplete` annotation provides auto-completion functionality for prompts and resource URI templates.

请使用 `prompt` 或 `uri` 属性之一——不要同时使用两者：

- `prompt` — 补全指定提示词的参数

- `uri` — 补全指定资源 URI 的 URI 模板表达式

> [!quote]- 英文原文
> Use either the `prompt` or `uri` attribute — not both simultaneously:
>
> - `prompt` — completes an argument of the named prompt
>
> - `uri` — completes a URI template expression of the named resource URI

> [!note] 说明
> 在现代服务器（`spring.ai.mcp.server.protocol=MODERN`）上，补全功能归属于其对应的提示词或模板。所指定的提示词必须是 `@McpPrompt` 方法，URI 必须是 `@McpResource` URI 模板，否则应用将无法启动；并且服务器只会补全该提示词或模板所声明的参数。如果某个补全所对应的提示词或模板方法被跳过（例如因为返回类型不受支持），该补全也会被跳过并给出警告。请参阅[[MCP 2026-07-28 Servers#补全（Completions）|补全]]。

> [!quote]- 英文原文
> On the modern server (`spring.ai.mcp.server.protocol=MODERN`) a completion belongs to its prompt or template. The named prompt must be an `@McpPrompt` method and the URI an `@McpResource` URI template, or the application fails to start, and the server completes only the arguments that the prompt or template declares. A completion whose prompt or template method is skipped, for example because of an unsupported return type, is skipped too, with a warning. See [[MCP 2026-07-28 Servers#补全（Completions）|Completions]].

#### 提示词参数补全（Prompt Argument Completion）

```java
@Component
public class CompletionProvider {

    @McpComplete(prompt = "city-search")
    public List<String> completeCityName(String prefix) {
        return cities.stream()
            .filter(city -> city.toLowerCase().startsWith(prefix.toLowerCase()))
            .limit(10)
            .toList();
    }
}
```

#### 资源 URI 补全（Resource URI Completion）

```java
@McpComplete(uri = "config://{key}")
public List<String> completeConfigKey(String prefix) {
    return configKeys.stream()
        .filter(key -> key.startsWith(prefix))
        .limit(10)
        .toList();
}
```

#### 使用 CompleteRequest.CompleteArgument（With CompleteRequest.CompleteArgument）

```java
@McpComplete(prompt = "travel-planner")
public List<String> completeTravelDestination(CompleteRequest.CompleteArgument argument) {
    String prefix = argument.value().toLowerCase();
    String argumentName = argument.name();

    // Different completions based on argument name
    if ("city".equals(argumentName)) {
        return completeCities(prefix);
    } else if ("country".equals(argumentName)) {
        return completeCountries(prefix);
    }

    return List.of();
}
```

#### 使用 CompleteResult（With CompleteResult）

```java
@McpComplete(prompt = "code-completion")
public CompleteResult completeCode(String prefix) {
    List<String> completions = generateCodeCompletions(prefix);

    return new CompleteResult(
        new CompleteResult.CompleteCompletion(
            completions,
            completions.size(),  // total
            hasMoreCompletions   // hasMore flag
        )
    );
}
```

## 无状态与有状态实现（Stateless vs Stateful Implementations）

### 统一请求上下文（推荐）（Unified Request Context (Recommended)）

使用 `McpSyncRequestContext` 或 `McpAsyncRequestContext` 可以获得统一的接口，用于访问请求、客户端能力以及服务器发往客户端的请求。它们需要会话，因此无状态服务器会跳过声明了它们的方法，并给出警告：

> [!quote]- 英文原文
> Use `McpSyncRequestContext` or `McpAsyncRequestContext` for a unified interface to the request, the client capabilities and the requests from the server to the client. They need a session, so a stateless server skips methods that declare them, with a warning:

```java
public record UserInfo(String name, String email, int age) {}

@McpTool(name = "unified-tool", description = "Tool with unified request context")
public String unifiedTool(
        McpSyncRequestContext context,
        @McpToolParam(description = "Input", required = true) String input) {

    // Access request and metadata
    Object progressToken = context.request().progressToken();

    // Logging with convenient methods
    context.info("Processing: " + input);

    // Progress notifications (Note client should set a progress token
    // with its request to be able to receive progress updates)
    context.progress(50); // Simple percentage

    // Ping client
    context.ping();

    // Check capabilities before using
    if (context.elicitEnabled()) {
        // Request user input (only in stateful mode)
        StructuredElicitResult<UserInfo> elicitResult = context.elicit(UserInfo.class);
        if (elicitResult.action() == ElicitResult.Action.ACCEPT) {
            // Use elicited data
        }
    }

    if (context.sampleEnabled()) {
        // Request LLM sampling (only in stateful mode)
        CreateMessageResult samplingResult = context.sample("Generate response");
        // Use sampling result
    }

    // Access root directories (only in stateful mode)
    if (context.rootsEnabled()) {
        ListRootsResult roots = context.roots();
        roots.roots().forEach(root -> context.info("Root: " + root.uri()));
    }

    return "Processed with unified context";
}
```

### 简单操作（无上下文）（Simple Operations (No Context)）

对于简单操作，可以完全省略上下文参数：

> [!quote]- 英文原文
> For simple operations, you can omit context parameters entirely:

```java
@McpTool(name = "simple-add", description = "Simple addition")
public int simpleAdd(
        @McpToolParam(description = "First number", required = true) int a,
        @McpToolParam(description = "Second number", required = true) int b) {
    return a + b;
}
```

### 轻量级无状态（使用 McpTransportContext）（Lightweight Stateless (with McpTransportContext)）

对于需要最小传输上下文的无状态操作：

> [!quote]- 英文原文
> For stateless operations where you need minimal transport context:

```java
@McpTool(name = "stateless-tool", description = "Stateless with transport context")
public String statelessTool(
        McpTransportContext context,
        @McpToolParam(description = "Input", required = true) String input) {
    // Access transport-level context only
    // No bidirectional operations (roots, elicitation, sampling)
    return "Processed: " + input;
}
```

> [!important] 重要
> **无状态服务器不支持双向操作：**

> [!quote]- 英文原文
> **Stateless servers do not support bidirectional operations:**

因此，在无状态模式下，使用 `McpSyncRequestContext` 或 `McpAsyncRequestContext` 的方法会被忽略。

> [!quote]- 英文原文
> Therefore methods using `McpSyncRequestContext` or `McpAsyncRequestContext` in stateless mode are ignored.

## 按服务器类型过滤方法（Method Filtering by Server Type）

MCP 注解框架会根据服务器类型和方法特征自动过滤带注解的方法。这确保每种服务器配置只注册合适的方法。每个被过滤的方法都会记录一条警告，以帮助调试。

> [!quote]- 英文原文
> The MCP annotations framework automatically filters annotated methods based on the server type and method characteristics. This ensures that only appropriate methods are registered for each server configuration. A warning is logged for each filtered method to help with debugging.

### 同步与异步过滤（Synchronous vs Asynchronous Filtering）

#### 同步服务器（Synchronous Servers）

同步服务器（通过 `spring.ai.mcp.server.type=SYNC` 配置）使用同步提供者，这些提供者：

- **接受**返回非响应式类型的方法：
  - 原始类型（`int`、`double`、`boolean`）
  - 对象类型（`String`、`Integer`、自定义 POJO）
  - MCP 类型（`CallToolResult`、`ReadResourceResult`、`GetPromptResult`、`CompleteResult`）
  - 集合（`List<String>`、`Map<String, Object>`）

- **过滤掉**返回响应式类型的方法：
  - `Mono<T>`
  - `Flux<T>`
  - `Publisher<T>`

> [!quote]- 英文原文
> Synchronous servers (configured with `spring.ai.mcp.server.type=SYNC`) use synchronous providers that:
>
> - **Accept** methods with non-reactive return types:
>   - Primitive types (`int`, `double`, `boolean`)
>   - Object types (`String`, `Integer`, custom POJOs)
>   - MCP types (`CallToolResult`, `ReadResourceResult`, `GetPromptResult`, `CompleteResult`)
>   - Collections (`List<String>`, `Map<String, Object>`)
>
> - **Filter out** methods with reactive return types:
>   - `Mono<T>`
>   - `Flux<T>`
>   - `Publisher<T>`

```java
@Component
public class SyncTools {

    @McpTool(name = "sync-tool", description = "Synchronous tool")
    public String syncTool(String input) {
        // This method WILL be registered on sync servers
        return "Processed: " + input;
    }

    @McpTool(name = "async-tool", description = "Async tool")
    public Mono<String> asyncTool(String input) {
        // This method will be FILTERED OUT on sync servers
        // A warning will be logged
        return Mono.just("Processed: " + input);
    }
}
```

> [!note] 说明
> 在现代服务器（`spring.ai.mcp.server.protocol=MODERN`）上，同步提供者还会过滤掉返回 `CompletableFuture` 或 `CompletionStage` 的方法，因为它们无法等待这类结果。

> [!quote]- 英文原文
> On the modern server (`spring.ai.mcp.server.protocol=MODERN`), the synchronous providers also filter out methods that return a `CompletableFuture` or `CompletionStage`, which they cannot wait for.

#### 异步服务器（Asynchronous Servers）

异步服务器（通过 `spring.ai.mcp.server.type=ASYNC` 配置）使用异步提供者，这些提供者：

- **接受**返回响应式类型的方法：
  - `Mono<T>`（用于单个结果）
  - `Flux<T>`（用于流式结果）
  - `Publisher<T>`（通用响应式类型）

- **过滤掉**返回非响应式类型的方法：
  - 原始类型
  - 对象类型
  - 集合
  - MCP 结果类型

> [!quote]- 英文原文
> Asynchronous servers (configured with `spring.ai.mcp.server.type=ASYNC`) use asynchronous providers that:
>
> - **Accept** methods with reactive return types:
>   - `Mono<T>` (for single results)
>   - `Flux<T>` (for streaming results)
>   - `Publisher<T>` (generic reactive type)
>
> - **Filter out** methods with non-reactive return types:
>   - Primitive types
>   - Object types
>   - Collections
>   - MCP result types

```java
@Component
public class AsyncTools {

    @McpTool(name = "async-tool", description = "Async tool")
    public Mono<String> asyncTool(String input) {
        // This method WILL be registered on async servers
        return Mono.just("Processed: " + input);
    }

    @McpTool(name = "sync-tool", description = "Sync tool")
    public String syncTool(String input) {
        // This method will be FILTERED OUT on async servers
        // A warning will be logged
        return "Processed: " + input;
    }
}
```

> [!note] 说明
> 现代服务器（`spring.ai.mcp.server.protocol=MODERN`）在 `type=ASYNC` 时是一个例外：它也能处理非响应式方法，并且其流式参数是 SDK 的 `McpAsyncNotifier`。声明返回 `Flux` 的方法会导致应用在启动时失败，因为一个 MCP 请求只有一个结果；请改为返回该结果的 `Mono`，例如 `Mono<List<String>>`。非响应式方法运行在 Reactor 的 `boundedElastic` 调度器上；当传输层以阻塞方式处理请求时（例如 WebMVC 传输层），则运行在调用线程上。声明了另一种编程模型的 notifier 的方法会被跳过并给出警告。请参阅 [[MCP 2026-07-28 Servers|MCP 2026-07-28（"Modern"）服务器]]。

> [!quote]- 英文原文
> The modern server (`spring.ai.mcp.server.protocol=MODERN`) with `type=ASYNC` is the exception: it serves non-reactive methods as well, and its streaming parameter is the SDK `McpAsyncNotifier`. A method declared to return a `Flux` fails the application at startup, because an MCP request has one result; return a `Mono` of the result instead, for example a `Mono<List<String>>`. A non-reactive method runs on Reactor’s `boundedElastic` scheduler, or on the calling thread when the transport serves the request blocking, as the WebMVC transport does. A method that declares the notifier of the other programming model is skipped with a warning. See [[MCP 2026-07-28 Servers|MCP 2026-07-28 ("Modern") Servers]].

### 有状态与无状态过滤（Stateful vs Stateless Filtering）

#### 有状态服务器（Stateful Servers）

有状态服务器支持双向通信，并接受具备以下内容的方法：

- **双向上下文参数**：
  - `McpSyncRequestContext`（用于同步操作）
  - `McpAsyncRequestContext`（用于异步操作）
  - `McpSyncServerExchange`（旧版，用于同步操作）
  - `McpAsyncServerExchange`（旧版，用于异步操作）

- 支持双向操作：
  - `roots()` - 访问根目录
  - `elicit()` - 请求用户输入
  - `sample()` - 请求 LLM 采样

> [!quote]- 英文原文
> Stateful servers support bidirectional communication and accept methods with:
>
> - **Bidirectional context parameters**:
>   - `McpSyncRequestContext` (for sync operations)
>   - `McpAsyncRequestContext` (for async operations)
>   - `McpSyncServerExchange` (legacy, for sync operations)
>   - `McpAsyncServerExchange` (legacy, for async operations)
>
> - Support for bidirectional operations:
>   - `roots()` - Access root directories
>   - `elicit()` - Request user input
>   - `sample()` - Request LLM sampling

```java
@Component
public class StatefulTools {

    @McpTool(name = "interactive-tool", description = "Tool with bidirectional operations")
    public String interactiveTool(
            McpSyncRequestContext context,
            @McpToolParam(description = "Input", required = true) String input) {

        // This method WILL be registered on stateful servers
        // Can use elicitation, sampling, roots
        if (context.sampleEnabled()) {
            var samplingResult = context.sample("Generate response");
            // Process sampling result...
        }

        return "Processed with context";
    }
}
```

#### 无状态服务器（Stateless Servers）

无状态服务器针对简单的请求-响应模式进行了优化，并且：

- **过滤掉**带有双向上下文参数的方法：
  - 带有 `McpSyncRequestContext` 的方法会被跳过
  - 带有 `McpAsyncRequestContext` 的方法会被跳过
  - 带有 `McpSyncServerExchange` 的方法会被跳过
  - 带有 `McpAsyncServerExchange` 的方法会被跳过
  - 每个被过滤的方法都会记录一条警告

- **接受**满足以下条件的方法：
  - `McpTransportContext`（轻量级无状态上下文）
  - 完全没有上下文参数
  - 只有普通的 `@McpToolParam` 参数

- **不**支持双向操作：
  - `roots()` - 不可用
  - `elicit()` - 不可用
  - `sample()` - 不可用

> [!quote]- 英文原文
> Stateless servers are optimized for simple request-response patterns and:
>
> - **Filter out** methods with bidirectional context parameters:
>   - Methods with `McpSyncRequestContext` are skipped
>   - Methods with `McpAsyncRequestContext` are skipped
>   - Methods with `McpSyncServerExchange` are skipped
>   - Methods with `McpAsyncServerExchange` are skipped
>   - A warning is logged for each filtered method
>
> - **Accept** methods with:
>   - `McpTransportContext` (lightweight stateless context)
>   - No context parameter at all
>   - Only regular `@McpToolParam` parameters
>
> - Do **not** support bidirectional operations:
>   - `roots()` - Not available
>   - `elicit()` - Not available
>   - `sample()` - Not available

```java
@Component
public class StatelessTools {

    @McpTool(name = "simple-tool", description = "Simple stateless tool")
    public String simpleTool(@McpToolParam(description = "Input") String input) {
        // This method WILL be registered on stateless servers
        return "Processed: " + input;
    }

    @McpTool(name = "context-tool", description = "Tool with transport context")
    public String contextTool(
            McpTransportContext context,
            @McpToolParam(description = "Input") String input) {
        // This method WILL be registered on stateless servers
        return "Processed: " + input;
    }

    @McpTool(name = "bidirectional-tool", description = "Tool with bidirectional context")
    public String bidirectionalTool(
            McpSyncRequestContext context,
            @McpToolParam(description = "Input") String input) {
        // This method will be FILTERED OUT on stateless servers
        // A warning will be logged
        return "Processed with sampling";
    }
}
```

### 过滤汇总（Filtering Summary）

| 服务器类型 | 接受的方法 | 过滤掉的方法 |
| --- | --- | --- |
| **同步有状态** | 非响应式返回 + 双向上下文 | 响应式返回（Mono/Flux） |
| **异步有状态** | 响应式返回（Mono/Flux）+ 双向上下文 | 非响应式返回 |
| **同步无状态** | 非响应式返回 + 无双向上下文 | 响应式返回或双向上下文参数 |
| **异步无状态** | 响应式返回（Mono/Flux）+ 无双向上下文 | 非响应式返回或双向上下文参数 |

> [!quote]- 英文原文
> | Server Type | Accepted Methods | Filtered Methods |
> | --- | --- | --- |
> | **Sync Stateful** | Non-reactive returns + bidirectional context | Reactive returns (Mono/Flux) |
> | **Async Stateful** | Reactive returns (Mono/Flux) + bidirectional context | Non-reactive returns |
> | **Sync Stateless** | Non-reactive returns + no bidirectional context | Reactive returns OR bidirectional context parameters |
> | **Async Stateless** | Reactive returns (Mono/Flux) + no bidirectional context | Non-reactive returns OR bidirectional context parameters |

> [!tip] 提示
> **方法过滤的最佳实践：**

> [!quote]- 英文原文
> **Best Practices for Method Filtering:**

1. **让方法与服务器类型保持一致**——同步服务器使用同步方法，异步服务器使用异步方法

2. **将有状态与无状态的实现分离**到不同的类中，以保持清晰

3. 启动时**检查日志**，查看被过滤方法的警告

4. **使用正确的上下文**——有状态使用 `McpSyncRequestContext`/`McpAsyncRequestContext`，无状态使用 `McpTransportContext`

5. 如果同时支持有状态和无状态部署，**测试两种模式**

> [!quote]- 英文原文
> 1. **Keep methods aligned** with your server type - use sync methods for sync servers, async for async servers
>
> 2. **Separate stateful and stateless** implementations into different classes for clarity
>
> 3. **Check logs** during startup for filtered method warnings
>
> 4. **Use the right context** - `McpSyncRequestContext`/`McpAsyncRequestContext` for stateful, `McpTransportContext` for stateless
>
> 5. **Test both modes** if you support both stateful and stateless deployments

## 异步支持（Async Support）

所有服务器注解都支持使用 Reactor 进行异步实现：

> [!quote]- 英文原文
> All server annotations support asynchronous implementations using Reactor:

```java
@Component
public class AsyncTools {

    @McpTool(name = "async-fetch", description = "Fetch data asynchronously")
    public Mono<String> asyncFetch(
            @McpToolParam(description = "URL", required = true) String url) {

        return Mono.fromCallable(() -> {
            // Simulate async operation
            return fetchFromUrl(url);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @McpResource(uri = "async-data://{id}", name = "Async Data")
    public Mono<ReadResourceResult> asyncResource(String id) {
        return Mono.fromCallable(() -> {
            String data = loadData(id);
            return ReadResourceResult.builder(List.of(
                TextResourceContents.builder("async-data://" + id, data).mimeType("text/plain").build()
            )).build();
        }).delayElement(Duration.ofMillis(100));
    }
}
```

## Spring Boot 集成（Spring Boot Integration）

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

@Component
public class MyMcpTools {
    // Your @McpTool annotated methods
}

@Component
public class MyMcpResources {
    // Your @McpResource annotated methods
}
```

自动配置将会：

1. 扫描带有 MCP 注解的 bean

2. 创建相应的规范（specification）

3. 将它们注册到 MCP 服务器

4. 根据配置处理同步和异步两种实现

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

## 配置属性（Configuration Properties）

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

## 其他资源（Additional Resources）

- [[MCP Annotations|MCP 注解概述]]

- [[Client Annotations|客户端注解]]

- [[Special Parameters|特殊参数]]

- [[MCP Server|MCP 服务器 Boot Starter]]

> [!quote]- 英文原文
> - [[MCP Annotations|MCP Annotations Overview]]
>
> - [[Client Annotations]]
>
> - [[Special Parameters]]
>
> - [[MCP Server|MCP Server Boot Starter]]

**来源**：[MCP Server Annotations](https://docs.spring.io/spring-ai/reference/mcp/annotations/server.html) · Spring AI 2.1.1 · 译于 2026-12-20
