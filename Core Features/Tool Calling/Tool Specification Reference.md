---
title: 工具规范参考
source: https://docs.spring.io/spring-ai/reference/tools/reference.html
source_title: Tool Specification Reference
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工具规范参考（Tool Specification Reference）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 工具规范参考（Tool Specification Reference）

[[Defining Tools|定义工具]]介绍了定义和使用工具的常见方式。本参考涵盖底层的接口与自定义点。

> [!quote]- 英文原文
> [[Defining Tools]] covers the common ways to define and use tools.
> This reference covers the underlying interfaces and customization points.

### ToolCallback（ToolCallback）

`ToolCallback` 接口对工具建模：它携带模型所看到的定义，以及模型调用该工具时执行的逻辑。

> [!quote]- 英文原文
> The `ToolCallback` interface models a tool: it carries the definition the model sees and the execution logic invoked when the model calls it.

```java
public interface ToolCallback {

    /** Definition used by the AI model to decide when and how to call the tool. */
    ToolDefinition getToolDefinition();

    /** Metadata controlling how the tool is handled (e.g. return-direct). */
    ToolMetadata getToolMetadata();

    /** Execute with the given JSON input and return the result. */
    String call(String toolInput);

    /** Execute with the given input and tool context. */
    String call(String toolInput, ToolContext toolContext);
}
```

Spring AI 提供 `MethodToolCallback` 和 `FunctionToolCallback` 作为内置实现。当你需要完全控制时——例如代理远程工具源（MCP 集成就是这么做的）——请直接实现 `ToolCallback`。

> [!quote]- 英文原文
> Spring AI provides `MethodToolCallback` and `FunctionToolCallback` as built-in implementations.
> Implement `ToolCallback` directly when you need full control — for example, to proxy a remote tool source (as MCP integration does).

### ToolDefinition（ToolDefinition）

`ToolDefinition` 是模型所看到的约定：名称、描述和输入 schema。

> [!quote]- 英文原文
> `ToolDefinition` is the contract the model sees: name, description, and input schema.

```java
public interface ToolDefinition {

    /** Unique tool name within the tool set provided to the model. */
    String name();

    /** Description used by the model to decide when to call the tool. */
    String description();

    /** JSON schema of the tool's input parameters. */
    String inputSchema();
}
```

使用 `ToolDefinition.builder()` 构建一个：

> [!quote]- 英文原文
> Build one with `ToolDefinition.builder()`:

```java
ToolDefinition toolDefinition = ToolDefinition.builder()
    .name("currentWeather")
    .description("Get the weather in location")
    .inputSchema("""
        {
            "type": "object",
            "properties": {
                "location": { "type": "string" },
                "unit": { "type": "string", "enum": ["C", "F"] }
            },
            "required": ["location", "unit"]
        }
    """)
    .build();
```

对于基于方法的工具，`ToolDefinitions.from(method)` 会自动生成定义。方法 `@Tool` 注解中的名称和描述会覆盖默认值，默认值即方法名。

> [!quote]- 英文原文
> For method-based tools, `ToolDefinitions.from(method)` generates a definition automatically.
> The name and description of the method’s `@Tool` annotation override the defaults, which are the method name.

### JSON Schema（JSON Schema）

输入 schema 告诉模型如何调用工具。Spring AI 的 `JsonSchemaGenerator` 根据方法或函数的参数列表生成 schema，并支持若干自定义注解。

> [!quote]- 英文原文
> The input schema tells the model how to call the tool.
> Spring AI’s `JsonSchemaGenerator` produces the schema from a method or function’s parameter list and supports several customization annotations.

**参数描述**

> [!quote]- 英文原文
> **Parameter descriptions**

可以使用以下任意一种（Spring AI 的注解优先级最高）：

- `@ToolParam(description = "…​")` —— Spring AI

- `@JsonPropertyDescription("…​")` —— Jackson

- `@Schema(description = "…​")` —— Swagger

> [!quote]- 英文原文
> Use any of these (Spring AI’s annotation has highest precedence):
>
> - `@ToolParam(description = "…​")` — Spring AI
>
> - `@JsonPropertyDescription("…​")` — Jackson
>
> - `@Schema(description = "…​")` — Swagger

```java
class CustomerTools {

    @Tool(description = "Update customer information")
    void updateCustomerInfo(
            Long id,
            String name,
            @ToolParam(description = "Email address, RFC 5322 format", required = false) String email) {
        // ...
    }
}
```

**必需与可选**

> [!quote]- 英文原文
> **Required vs optional**

默认情况下每个参数都是必需的。可以通过以下方式（按优先级顺序）将参数设为可选：

- `@ToolParam(required = false)` —— Spring AI

- `@JsonProperty(required = false)` —— Jackson；注意，不带 `required` 的 `@JsonProperty` 也会使参数可选，因为 Jackson 的默认值是 `false`

- `@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED)` —— Swagger；默认模式 `AUTO` 会被视为必需

- `@Nullable` —— Spring Framework / JSpecify

> [!quote]- 英文原文
> By default every parameter is required.
> Make a parameter optional via (in order of precedence):
>
> - `@ToolParam(required = false)` — Spring AI
>
> - `@JsonProperty(required = false)` — Jackson; note that a `@JsonProperty` without `required` also makes the parameter optional, because Jackson’s default is `false`
>
> - `@Schema(requiredMode = Schema.RequiredMode.NOT_REQUIRED)` — Swagger; the default mode, `AUTO`, counts as required
>
> - `@Nullable` — Spring Framework / JSpecify

> [!warning] 注意
> 正确定义必需状态对于减少幻觉至关重要。标记为必需的参数会强制模型提供值；可选参数则允许模型省略。如果你把一个参数标记为必需，但模型无法确定它的值，它就会编造一个值。

> [!quote]- 英文原文
> Defining the correct required status is critical for reducing hallucinations.
> A parameter marked required forces the model to provide a value; an optional one lets it omit.
> If you mark a parameter required but the model has no way to determine its value, it will make one up.

### 工具上下文（Tool Context）

`ToolContext` 允许你把非模型数据（租户 ID、用户 ID、请求作用域）传递给工具方法。这些数据**不会**发送给模型——它们纯粹供工具内部使用。

> [!quote]- 英文原文
> `ToolContext` lets you pass non-model data (tenant IDs, user IDs, request scope) to tool methods.
> The data is **not** sent to the model — it’s purely for the tool’s internal use.

![工具上下文](<assets/Tool Specification Reference 01.jpg>)

*图 1 — 工具上下文（Tool Context）*

聊天请求携带工具定义以及工具上下文，而 Spring AI 只把工具定义发送给模型（1）。模型决定调用某个工具，并把工具调用请求返回给 Spring AI（2），后者将这些请求分发给匹配的工具（3）。工具上下文在调用时直接交给工具（3"），因此它到达工具时从未经过模型。工具把结果返回给 Spring AI（4），Spring AI 再将该结果发送回模型（5），模型的最终回答则作为聊天响应返回（6）。

> [!quote]- 英文原文
> The chat request carries the tool definitions plus the tool context, and Spring AI sends only the tool definitions to the model (1).
> The model decides to call a tool and returns the tool call requests to Spring AI (2), which dispatches them to the matching tool (3).
> The tool context is handed directly to the tool at invocation time (3"), so it reaches the tool without ever passing through the model.
> The tool returns its result to Spring AI (4), which sends that result back to the model (5), and the model’s final answer is returned as the chat response (6).

在下面的示例中，传给 `.toolContext()` 的 `Map.of("tenantId", "acme")` 就是步骤（1）中的工具上下文，而 `getCustomerInfo` 在步骤（3"）通过其 `ToolContext` 参数读取它——`tenantId` 到达工具时从未暴露给模型。

> [!quote]- 英文原文
> In the example below, the `Map.of("tenantId", "acme")` passed to `.toolContext()` is the tool context from step (1), and `getCustomerInfo` reads it through its `ToolContext` parameter at step (3") — the `tenantId` reaches the tool without ever being exposed to the model.

[toolContext](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolSpecificationReferenceTest.toolContext)  ^6khpug

```java
class CustomerTools {

    @Tool(description = "Retrieve customer information")
    Customer getCustomerInfo(Long id, ToolContext toolContext) {
        return customerRepository.findById(id, toolContext.getContext().get("tenantId"));
    }
}

String response = ChatClient.create(chatModel)
        .prompt("Tell me more about the customer with ID 42")
        .tools(new CustomerTools())
        .toolContext(Map.of("tenantId", "acme"))
        .call()
        .content();
```

如果 `toolContext` 既作为默认值设置，又在调用处设置，则两个映射会合并；运行时值优先于默认值。

> [!quote]- 英文原文
> If `toolContext` is set both as a default and at the call site, the two maps are merged; runtime values take precedence over defaults.

### 直接返回（Return Direct）

默认情况下，工具调用的结果会发送回模型，以便它继续对话。使用 `returnDirect = true` 时，结果会绕过模型，直接返回给调用方——当工具的输出就是最终答案（例如一次 RAG 检索）且额外的一轮往返只会增加延迟而毫无价值时，这很有用。

> [!quote]- 英文原文
> By default, the result of a tool call is sent back to the model so it can continue the conversation.
> With `returnDirect = true`, the result bypasses the model and is returned directly to the caller — useful when the tool’s output is the final answer (e.g. a RAG retrieval) and the extra round-trip would add latency without value.

![直接把工具调用结果返回给调用方](<assets/Tool Specification Reference 02.jpg>)

*图 2 — 将工具调用结果直接返回给调用方（Returning tool call results directly to the caller）*

对于声明式工具：

> [!quote]- 英文原文
> For declarative tools:

[returnDirect](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolSpecificationReferenceTest.returnDirect)  ^2safbi

```java
@Tool(description = "Retrieve customer information", returnDirect = true)
Customer getCustomerInfo(Long id) { ... }
```

对于编程式工具，通过 `ToolMetadata` 设置 `returnDirect`：

> [!quote]- 英文原文
> For programmatic tools, set `returnDirect` via `ToolMetadata`:

```java
ToolMetadata toolMetadata = ToolMetadata.builder()
    .returnDirect(true)
    .build();
```

> [!note] 说明
> 如果模型在单轮中请求多个工具调用，只有当**所有**被调用的工具都设置了 `returnDirect = true` 时，才会遵循 `returnDirect`。否则这些结果会被发送回模型。

> [!quote]- 英文原文
> If the model requests multiple tool calls in a single round, `returnDirect` is only honored if **all** the called tools have `returnDirect = true`.
> Otherwise the results are sent back to the model.

### 结果转换（Result Conversion）

工具结果由 `ToolCallResultConverter` 转换为 `String`（模型期望的格式）：

> [!quote]- 英文原文
> Tool results are converted to a `String` (the format the model expects) by a `ToolCallResultConverter`:

```java
@FunctionalInterface
public interface ToolCallResultConverter {
    String convert(Object result, Type returnType);
}
```

默认的 `DefaultToolCallResultConverter` 使用 Jackson 序列化结果。可以在 `@Tool` 注解上配置自定义转换器（`resultConverter`），也可以在 `MethodToolCallback` 和 `FunctionToolCallback` 的构建器上通过 `toolCallResultConverter(…​)` 配置。默认转换器对 `void` 方法返回 `"Done"`，对 `RenderedImage` 返回一个包含 Base64 编码 PNG 的 JSON 对象。

> [!quote]- 英文原文
> The default `DefaultToolCallResultConverter` uses Jackson to serialize the result.
> Configure a custom converter on the `@Tool` annotation (`resultConverter`), or with `toolCallResultConverter(…​)` on the `MethodToolCallback` and `FunctionToolCallback` builders.
> The default converter returns `"Done"` for a `void` method, and a JSON object with the Base64-encoded PNG for a `RenderedImage`.

### 方法工具的限制（Method Tool Limitations）

`MethodToolCallbackProvider` 会忽略返回函数式类型（`Function`、`Supplier`、`Consumer`）的 `@Tool` 方法，并记录一条警告。

> [!quote]- 英文原文
> `MethodToolCallbackProvider` ignores a `@Tool` method that returns a functional type (`Function`, `Supplier`, `Consumer`), and logs a warning.

Spring AI 不会解包 `Optional`、异步类型（`CompletableFuture`、`Future`）或响应式类型（`Flow`、`Mono`、`Flux`），因此应避免将它们作为参数类型和返回类型：用 `@Nullable` 或 `@ToolParam(required = false)` 代替 `Optional`，并直接返回值本身，而不是 future 或 publisher。

> [!quote]- 英文原文
> Spring AI does not unwrap `Optional`, asynchronous types (`CompletableFuture`, `Future`) or reactive types (`Flow`, `Mono`, `Flux`), so avoid them as parameter and return types:
> use `@Nullable` or `@ToolParam(required = false)` instead of `Optional`, and return the value itself instead of a future or a publisher.

### 异常处理（Exception Handling）

当工具抛出异常时，异常会被包装为 `ToolExecutionException`，并交给 `ToolExecutionExceptionProcessor`：

> [!quote]- 英文原文
> When a tool throws, the exception is wrapped in `ToolExecutionException` and handed to the `ToolExecutionExceptionProcessor`:

```java
@FunctionalInterface
public interface ToolExecutionExceptionProcessor {
    String process(ToolExecutionException exception);
}
```

处理器有两种选择：生成一条错误消息，由框架回传给模型（以便模型恢复或致歉）；或者重新抛出异常，让调用方处理。

> [!quote]- 英文原文
> The processor has two choices: produce an error message that the framework feeds back to the model (so the model can recover or apologize), or re-throw the exception so the caller handles it.

默认的 `DefaultToolExecutionExceptionProcessor` 会：

- 把任意 `RuntimeException` 的消息发送回模型。

- 始终重新抛出受检异常和 `Error`。

> [!quote]- 英文原文
> The default `DefaultToolExecutionExceptionProcessor`:
>
> - Sends the message of any `RuntimeException` back to the model.
>
> - Always re-throws checked exceptions and `Error`s.

可通过属性配置：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.tools.throw-exception-on-error` | 如果为 `true`，所有工具错误都会被抛出，由调用方处理。如果为 `false`，错误会以消息形式发送回模型。 | `false` |

> [!quote]- 英文原文
> Configure via property:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.tools.throw-exception-on-error` | If `true`, all tool errors are thrown for the caller to handle. If `false`, errors are sent back to the model as messages. | `false` |

或者替换该 bean：

> [!quote]- 英文原文
> Or by replacing the bean:

```java
@Bean
ToolExecutionExceptionProcessor toolExecutionExceptionProcessor() {
    return new DefaultToolExecutionExceptionProcessor(true);
}
```

> [!note] 说明
> 如果你自己实现 `ToolCallback`，请在执行失败时从 `call()` 抛出 `ToolExecutionException`——这正是处理器所期望的。

> [!quote]- 英文原文
> If you implement your own `ToolCallback`, throw `ToolExecutionException` from `call()` when execution fails — that’s what the processor expects.

### 工具调用限制（Tool Call Limits）

`DefaultToolCallingManager` 会限制一个工具在一轮内可以被调用的次数，以防出现失控的循环：

> [!quote]- 英文原文
> `DefaultToolCallingManager` caps how many times a tool can be called within a turn, to guard against runaway loops:

```java
ToolCallingManager toolCallingManager = ToolCallingManager.builder()
    .maxCallsPerTool(40)                           // per-tool default
    .maxCallsPerTool("search", 10)                  // override for one tool
    .excludeToolFromLimit("getCurrentWeather")      // no per-tool limit; still counts toward the total
    .maxTotalToolCalls(150)                         // cap across all tools combined
    .onLimitExceeded(ToolCallLimitBehavior.THROW)   // or RETURN_ERROR_RESPONSE
    .build();
```

即使不调用这些方法，这些默认值（`DefaultToolCallingManager.DEFAULT_MAX_CALLS_PER_TOOL` / `DEFAULT_MAX_TOTAL_TOOL_CALLS`）也会生效。使用 `unlimitedCallsPerTool()` / `unlimitedTotalToolCalls()` 可以完全禁用某项限制。

> [!quote]- 英文原文
> These defaults (`DefaultToolCallingManager.DEFAULT_MAX_CALLS_PER_TOOL` / `DEFAULT_MAX_TOTAL_TOOL_CALLS`) apply even without calling these methods.
> Use `unlimitedCallsPerTool()` / `unlimitedTotalToolCalls()` to disable a cap entirely.

#### 计数（Counting）

计数仅作用于当前轮次：只统计从最后一条 `UserMessage` 往后的 `ToolResponseMessage` 条目，因此循环之外由 `ChatMemory` advisor 重放的历史记录绝不会抬高新一轮的计数。管理器本身不缓存任何内容——每次调用都会根据 `prompt.getInstructions()` 重新计算计数，因此单个 `ToolCallingManager` 实例可以安全地在并发请求之间共享。这也意味着，禁用 `ToolCallingAdvisor` 的内部会话历史（参见[[The Tool Calling Loop#循环之内（Inside the Loop）|循环之内]]）不会影响限制计数——无论链中其余部分裁掉了什么，它始终看到完整的轮次历史。

> [!quote]- 英文原文
> Counts are scoped to the current turn only: only `ToolResponseMessage` entries from the last `UserMessage` onward are tallied, so history replayed by a `ChatMemory` advisor outside the loop never inflates the count for a new turn.
> Nothing is cached on the manager itself — counts are recomputed from `prompt.getInstructions()` on every call, so a single `ToolCallingManager` instance stays safe to share across concurrent requests.
> This also means disabling `ToolCallingAdvisor`’s internal conversation history (see [[The Tool Calling Loop#循环之内（Inside the Loop）|Inside the Loop]]) has no effect on limit counting — it always sees the complete turn history regardless of what’s trimmed for the rest of the chain.

#### 超出限制时的行为（Behavior When a Limit Is Exceeded）

`DefaultToolCallingManager` 会抛出 `ToolCallLimitExceededException`，其中携带工具名称（触发总限制时为 `null`）、被触发的限制，以及当前批次中已经执行的部分 `ToolExecutionResult`，因此已完成的工作不会被丢弃。`ToolCallingAdvisor` 会捕获该异常，并把这次违规作为最终响应返回——一个单独的 `Generation`（通过 `ex.buildGeneration()`），而不是每次工具调用一个 generation，因此并行批次中较早成功的一次调用无法向只读取第一个结果的调用方隐藏这次违规。其结束原因为 `ToolCallLimitExceededException.FINISH_REASON`，批次中较早成功的工具调用会保留在 `METADATA_PARTIAL_TOOL_RESPONSES` 元数据键下，而不会被丢弃。

> [!quote]- 英文原文
> `DefaultToolCallingManager` throws `ToolCallLimitExceededException`, carrying the tool name (`null` for a total-limit breach), the limit that was hit, and the partial `ToolExecutionResult` already executed in the current batch, so no completed work is discarded.
> `ToolCallingAdvisor` catches it and returns the breach as the final response - a single `Generation` (via `ex.buildGeneration()`), never one generation per tool call, so a successful call earlier in a parallel batch can’t hide the breach from callers reading only the first result.
> Its finish reason is `ToolCallLimitExceededException.FINISH_REASON`, and any tool calls that did succeed earlier in the batch are preserved under the `METADATA_PARTIAL_TOOL_RESPONSES` metadata key instead of being discarded.

使用 `onLimitExceeded(ToolCallLimitBehavior.RETURN_ERROR_RESPONSE)` 时，管理器会跳过该调用并合成一个错误的 `ToolResponse`——这与处理 `ToolExecutionException` 所用的机制相同——从而告知模型已达到限制，对话会继续而不是终止。如果你直接调用 `ToolCallingManager.executeToolCalls(…​)` 而不是经由 `ToolCallingAdvisor`，也应该选择这个选项。

> [!quote]- 英文原文
> With `onLimitExceeded(ToolCallLimitBehavior.RETURN_ERROR_RESPONSE)`, the manager instead skips the call and synthesizes an error `ToolResponse` — the same mechanism used for `ToolExecutionException` — so the model is told the limit was reached and the conversation continues instead of terminating.
> This is also the option to reach for if you call `ToolCallingManager.executeToolCalls(…​)` directly instead of going through `ToolCallingAdvisor`.

可通过属性配置：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.tools.limits.max-calls-per-tool-default` | 每轮对单个工具的最大调用次数。`-1` 表示禁用。 | `40` |
| `spring.ai.tools.limits.max-calls-per-tool.<name>` | 针对单个工具的覆盖设置；`-1` 表示豁免该工具。 | — |
| `spring.ai.tools.limits.excluded-tools` | 免于单工具限制的工具名称。 | — |
| `spring.ai.tools.limits.max-total-tool-calls` | 每轮所有工具合计的最大工具调用次数。`-1` 表示禁用。 | `150` |
| `spring.ai.tools.limits.on-limit-exceeded` | `THROW` 或 `RETURN_ERROR_RESPONSE`。 | `THROW` |

> [!quote]- 英文原文
> Configure via properties:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.tools.limits.max-calls-per-tool-default` | Max calls to one tool per turn. `-1` disables. | `40` |
> | `spring.ai.tools.limits.max-calls-per-tool.<name>` | Per-tool override; `-1` exempts that tool. | — |
> | `spring.ai.tools.limits.excluded-tools` | Tool names exempt from the per-tool limit. | — |
> | `spring.ai.tools.limits.max-total-tool-calls` | Max tool calls across all tools per turn. `-1` disables. | `150` |
> | `spring.ai.tools.limits.on-limit-exceeded` | `THROW` or `RETURN_ERROR_RESPONSE`. | `THROW` |

## 工具解析（Tool Resolution）

大多数情况下，工具通过 `.tools(…​)` 和 `.defaultTools(…​)` 显式传入。对于更动态的场景——运行时按名称解析——Spring AI 使用 `ToolCallbackResolver`：

> [!quote]- 英文原文
> Most of the time, tools are passed explicitly via `.tools(…​)` and `.defaultTools(…​)`.
> For more dynamic scenarios — name-based resolution at runtime — Spring AI uses `ToolCallbackResolver`:

```java
public interface ToolCallbackResolver {

    @Nullable
    ToolCallback resolve(String toolName);
}
```

默认情况下，会自动配置一个包装 `StaticToolCallbackResolver` 的 `DelegatingToolCallbackResolver`，其中包含应用上下文中的所有 `ToolCallback` bean，以及由 `ToolCallbackProvider` bean 生成的工具（MCP 提供方除外，它们被排除以避免提前枚举——参见[[Using MCP Tools#使用 MCP 服务器的工具（Consuming MCP Server Tools）|使用 MCP 服务器工具]]）。

> [!quote]- 英文原文
> By default, a `DelegatingToolCallbackResolver` around a `StaticToolCallbackResolver` is auto-configured with all `ToolCallback` beans in the application context, plus tools produced by `ToolCallbackProvider` beans (with the exception of MCP providers, which are excluded to avoid eager listing — see [[Using MCP Tools#使用 MCP 服务器的工具（Consuming MCP Server Tools）|Consuming MCP Server Tools]]).

如果你需要不同的策略（基于数据库、类路径扫描、远程），可以用自定义 bean 替换该解析器：

> [!quote]- 英文原文
> Replace the resolver with a custom bean if you need a different strategy (database-backed, classpath-scanned, remote):

```java
@Bean
ToolCallbackResolver toolCallbackResolver(List<ToolCallback> toolCallbacks) {
    return new StaticToolCallbackResolver(toolCallbacks);
}
```

`ToolCallingManager` 执行附加到请求上的工具。只有当模型调用了未附加到请求上的工具，并且启用了解析回退时，它才会向解析器查询该工具。

> [!quote]- 英文原文
> `ToolCallingManager` executes the tools that are attached to the request.
> It asks the resolver only for a tool that the model calls but that is not attached to the request, and only when the resolution fallback is enabled.

要启用这一行为——即解析器知道但未附加到请求上的工具可以按名称被解析并执行——请启用解析回退：

> [!quote]- 英文原文
> To enable the behavior — where a tool known to the resolver, but not attached to the request may be resolved by name and executed — enable the resolution fallback:

```properties
spring.ai.tools.resolution.fallback.enabled=true
```

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.tools.resolution.fallback.enabled` | 如果为 `true`，请求的工具回调中不存在但被请求的工具，可以按名称通过 `ToolCallbackResolver` 解析并执行。如果为 `false`，只能执行附加到请求上的工具。 | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.tools.resolution.fallback.enabled` | If `true`, a requested tool that is absent from the request’s tool callbacks may be resolved by name through the `ToolCallbackResolver` and executed. If `false`, only the tools attached to the request can be executed. | `false` |

直接构造 `ToolCallingManager` 时，构建器上提供同样的开关：`.resolutionFallbackEnabled(true)`（默认 `false`）。

> [!quote]- 英文原文
> When constructing a `ToolCallingManager` directly, the same switch is available on the builder via `.resolutionFallbackEnabled(true)` (default `false`).

> [!warning] 注意
> 启用解析回退后，只要模型说出某个工具的名称，任何能通过解析器访问的工具都会被执行，而不管请求附加了哪些工具——包括风险层级和具破坏性的工具。只有当你完全控制解析器暴露哪些工具时，才应启用它。

> [!quote]- 英文原文
> Enabling the resolution fallback makes every tool reachable through the resolver executable whenever the model names it, regardless of what a request attached — including risk-tier and destructive tools.
> Enable it only when you fully control which tools the resolver exposes.

## 可观测性（Observability）

Spring AI 以 `spring.ai.tool` 名称发出工具调用的 Micrometer observation。每条 observation 会捕获：

- 工具名称和定义元数据。

- 执行时长。

- 追踪上下文（当有可用的 `Tracer` 时）。

> [!quote]- 英文原文
> Spring AI emits Micrometer observations for tool calls under the `spring.ai.tool` name.
> Each observation captures:
>
> - Tool name and definition metadata.
>
> - Execution duration.
>
> - Tracing context (when a `Tracer` is available).

完整的属性参考请参见[[Observability#工具调用（Tool Calling）|工具调用可观测性]]。

> [!quote]- 英文原文
> See [[Observability#工具调用（Tool Calling）|Tool Calling Observability]] for the full attribute reference.

工具调用的参数和结果可以选择作为 span 属性导出；出于敏感性考虑，默认情况下该功能是禁用的。要启用它，请参见[[Observability#工具调用参数与结果数据（Tool Call Arguments and Result Data）|工具调用参数与结果数据]]。

> [!quote]- 英文原文
> Tool call arguments and results can optionally be exported as span attributes; this is disabled by default for sensitivity reasons.
> See [[Observability#工具调用参数与结果数据（Tool Call Arguments and Result Data）|Tool Call Arguments and Result Data]] to enable it.

### 日志（Logging）

所有主要操作都以 `DEBUG` 级别记录日志。可按如下方式启用：

> [!quote]- 英文原文
> All main operations log at `DEBUG`.
> Enable with:

```properties
logging.level.org.springframework.ai=DEBUG
```

## 需要了解的行为（Behavior to Know）

- **未知工具。** 当模型调用一个未附加到请求上的工具，而解析回退也找不到它时，`ToolCallingManager` 会抛出 `IllegalStateException`（"No ToolCallback found for tool name"），而不是向模型报告错误。

- **缺少工具上下文。** 如果 `@Tool` 方法声明了 `ToolContext` 参数，而请求没有工具上下文或工具上下文为空，该方法会以 `IllegalArgumentException` 失败。该参数不会出现在模型所看到的 schema 中。

- **重复的工具名称。** 当一个请求中有两个同名工具，并且这些工具通过 `ChatClient` 传入时，会以 `IllegalStateException` 失败。而通过 `ChatModel` 使用你自己的 `ToolCallingChatOptions` 时，同名的第一个工具会胜出，且不会报错；参见 [[Using MCP Tools|MCP 工具]]。

- **在两个位置设置工具。** 通过 `.tools(…​)` 传给 `ChatClient` 的工具会替换通过 `.options(…​)` 设置的 tool callback。

- **自定义异常处理器。** 自动配置的 `ToolExecutionExceptionProcessor` 会重新抛出 Spring Security 的 `ClientAuthorizationException`，以便 OAuth2 流程能对其作出反应；如果你需要同样的行为，你自己的处理器也必须这样做。

> [!quote]- 英文原文
> - **Unknown tool.** When the model calls a tool that is not attached to the request, and the resolution fallback does not find it, `ToolCallingManager` throws an `IllegalStateException` ("No ToolCallback found for tool name") instead of reporting an error to the model.
>
> - **Missing tool context.** A `@Tool` method that declares a `ToolContext` parameter fails with an `IllegalArgumentException` when the request has no tool context, or an empty one.
> The parameter does not appear in the schema that the model sees.
>
> - **Duplicate tool names.** Two tools with the same name in one request fail with an `IllegalStateException` when the tools are passed through `ChatClient`.
> Through `ChatModel` with your own `ToolCallingChatOptions`, the first tool with the name wins, without an error, see [[Using MCP Tools|MCP Tools]].
>
> - **Tools set in two places.** Tools passed to `ChatClient` with `.tools(…​)` replace the tool callbacks set through `.options(…​)`.
>
> - **Custom exception processor.** The auto-configured `ToolExecutionExceptionProcessor` rethrows Spring Security’s `ClientAuthorizationException`, so that OAuth2 flows can react to it; a processor of your own must do the same if you need that.

相关属性：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.client.tool-calling.advisor-order` | 自动注册的 `ToolCallingAdvisor` 的顺序。 | `HIGHEST_PRECEDENCE + 300` |
| `spring.ai.tools.observations.include-content` | 工具 observation 是否包含工具的参数和结果。 | `false` |

> [!quote]- 英文原文
> Related properties:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.chat.client.tool-calling.advisor-order` | The order of the auto-registered `ToolCallingAdvisor`. | `HIGHEST_PRECEDENCE + 300` |
> | `spring.ai.tools.observations.include-content` | Whether tool observations include the tool arguments and results. | `false` |

**来源**：[Tool Specification Reference](https://docs.spring.io/spring-ai/reference/tools/reference.html) · Spring AI 2.1.1 · 译于 2026-12-20
