---
title: 定义工具
source: https://docs.spring.io/spring-ai/reference/tools/defining.html
source_title: Defining Tools
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 定义工具（Defining Tools）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 定义工具（Defining Tools）

Spring AI 提供了三种定义工具的方式，从最高层到最显式：

| 风格 | 适用场景 | 章节 |
| --- | --- | --- |
| 声明式 `@Tool` | 你拥有该方法，并希望仪式最少 | [[Defining Tools#声明式：@Tool（Declarative: @Tool）\|声明式：@Tool]] |
| `MethodToolCallback` | 你需要以编程方式控制基于方法的工具 | [[Defining Tools#编程式：MethodToolCallback（Programmatic: MethodToolCallback）\|编程式：MethodToolCallback]] |
| `FunctionToolCallback` | 你想公开一个 `Function` / `Supplier` / `Consumer` lambda 或方法引用 | [[Defining Tools#编程式：FunctionToolCallback（Programmatic: FunctionToolCallback）\|编程式：FunctionToolCallback]] |

> [!quote]- 英文原文
> Spring AI offers three ways to define tools, from highest-level to most explicit:
>
> | Style | Use when | Section |
> | --- | --- | --- |
> | Declarative `@Tool` | You own the method and want minimal ceremony | [[Defining Tools#声明式：@Tool（Declarative: @Tool）\|Declarative: @Tool]] |
> | `MethodToolCallback` | You need programmatic control over a method-backed tool | [[Defining Tools#编程式：MethodToolCallback（Programmatic: MethodToolCallback）\|Programmatic: MethodToolCallback]] |
> | `FunctionToolCallback` | You want to expose a `Function` / `Supplier` / `Consumer` lambda or method reference | [[Defining Tools#编程式：FunctionToolCallback（Programmatic: FunctionToolCallback）\|Programmatic: FunctionToolCallback]] |

这三种方式都会生成 `ToolCallback` 实例，它们都流经同一个循环。你可以自由混合使用这些风格。

> [!quote]- 英文原文
> All three produce `ToolCallback` instances that flow through the same loop.
> You can mix styles freely.

### 声明式：@Tool（Declarative: @Tool）

用 `@Tool` 注解任意方法——public、package-private、private；静态方法或实例方法均可：

> [!quote]- 英文原文
> Annotate any method — public, package-private, private; static or instance — with `@Tool`:

```java
class WeatherTools {

    @Tool(description = "Get the current weather for a given city")
    public String getWeather(String city) {
        return weatherService.fetch(city);
    }
}
```

`@Tool` 注解支持以下内容：

- `name`——工具名称。默认为方法名。必须在提供给模型的工具集中唯一。

- `description`——工具做什么以及何时使用它。强烈建议提供；不提供时，描述就是方法名，而方法名很少能告诉模型何时调用该工具。

- `returnDirect`——把结果直接返回给调用方，而不是再回传给模型。参见 [[Tool Specification Reference#直接返回（Return Direct）|直接返回]]。

- `requiresConfirmation`——在工具的一次调用运行之前暂停工具调用循环，以便由人允许或拒绝它。参见 [[Tool Call Confirmation|工具调用确认]]。

- `resultConverter`——要使用的 `ToolCallResultConverter`。参见 [[Tool Specification Reference#结果转换（Result Conversion）|结果转换]]。

> [!quote]- 英文原文
> The `@Tool` annotation supports:
>
> - `name` — the tool name.
> Defaults to the method name.
> Must be unique within the tool set provided to a model.
>
> - `description` — what the tool does and when to use it.
> Strongly recommended; without it the description is the method name, which rarely tells the model when to call the tool.
>
> - `returnDirect` — return the result directly to the caller instead of feeding it back to the model.
> See [[Tool Specification Reference#直接返回（Return Direct）|Return Direct]].
>
> - `requiresConfirmation` — pause the tool-calling loop before a call of the tool runs, so that a person can allow or deny it.
> See [[Tool Call Confirmation]].
>
> - `resultConverter` — the `ToolCallResultConverter` to use.
> See [[Tool Specification Reference#结果转换（Result Conversion）|Result Conversion]].

> [!note] 说明
> 对于 AOT 编译（GraalVM native image），包含 `@Tool` 方法的类必须是一个 Spring bean（例如 `@Component`）。否则，请用 `@RegisterReflection(memberCategories = MemberCategory.INVOKE_DECLARED_METHODS)` 注解它。

> [!quote]- 英文原文
> For AOT compilation (GraalVM native image), the class containing the `@Tool` methods must be a Spring bean (e.g. `@Component`).
> Otherwise, annotate it with `@RegisterReflection(memberCategories = MemberCategory.INVOKE_DECLARED_METHODS)`.

添加 `@ToolParam` 来描述各个参数：

> [!quote]- 英文原文
> Add `@ToolParam` to describe individual parameters:

```java
class WeatherTools {

    @Tool(description = "Get the weather for a city at a specific time")
    public String getWeather(
            @ToolParam(description = "City name") String city,
            @ToolParam(description = "Time in ISO-8601 format", required = false) String at) {
        return weatherService.fetch(city, at);
    }
}
```

默认情况下所有参数都是必需的。`@ToolParam(required = false)` 或 `@Nullable` 可以使参数变为可选。有关完整的 schema 自定义选项，请参见 [[Tool Specification Reference#JSON Schema（JSON Schema）|JSON Schema]]。

> [!quote]- 英文原文
> By default all parameters are required.
> `@ToolParam(required = false)` or `@Nullable` makes a parameter optional.
> See [[Tool Specification Reference#JSON Schema（JSON Schema）|JSON Schema]] for the full schema customization options.

### 编程式：MethodToolCallback（Programmatic: MethodToolCallback）

对于动态工具注册——当你无法控制源类，或者想要在运行时构建工具定义时——请使用 `MethodToolCallback`：

> [!quote]- 英文原文
> For dynamic tool registration — when you don’t control the source class, or you want to build the tool definition at runtime — use `MethodToolCallback`:

[methodToolCallback](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.DefiningToolsTest.methodToolCallback)  ^1vpt8f

```java
Method method = ReflectionUtils.findMethod(WeatherTools.class, "getWeather", String.class);

MethodToolCallback callback = MethodToolCallback.builder()
    .toolDefinition(ToolDefinitions.builder(method)
        .description("Get the current weather for a given city")
        .build())
    .toolMethod(method)
    .toolObject(new WeatherTools())
    .build();
```

`toolObject` 对实例方法是必需的，对静态方法是可选的。有关完整的 builder API，请参见 [[Tool Specification Reference#工具规范参考（Tool Specification Reference）|工具规范参考]]。

> [!quote]- 英文原文
> The `toolObject` is required for instance methods, optional for static methods.
> See [[Tool Specification Reference#工具规范参考（Tool Specification Reference）|Tool Specification Reference]] for the full builder API.

### 编程式：FunctionToolCallback（Programmatic: FunctionToolCallback）

对于由 `Function`、`Supplier`、`Consumer` 或 `BiFunction` 支撑的工具——包括 lambda 和方法引用——请使用 `FunctionToolCallback`：

> [!quote]- 英文原文
> For tools backed by a `Function`, `Supplier`, `Consumer`, or `BiFunction` — including lambdas and method references — use `FunctionToolCallback`:

[functionToolCallback](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.DefiningToolsTest.functionToolCallback)  ^j89kro

```java
FunctionToolCallback callback = FunctionToolCallback.builder("currentWeather", weatherService::getWeather)
    .description("Get the weather in location")
    .inputType(WeatherRequest.class)
    .build();
```

工厂方法接收一个名称和函数引用。builder 设置描述和输入类型（用于生成 JSON schema）。

> [!quote]- 英文原文
> The factory takes a name and the function reference.
> The builder sets the description and the input type (used for JSON schema generation).

### ToolCallback Bean（ToolCallback Beans）

将工具定义为 `ToolCallback` bean 一次，在需要的地方注入它，然后用 `.tools(…)` 传入。Spring AI 还会把 `ToolCallback` bean 注册到 `ToolCallbackResolver`，当启用[[Tool Specification Reference#工具解析（Tool Resolution）|解析回退]]时，它会按名称解析工具：

> [!quote]- 英文原文
> Define a tool once as a `ToolCallback` bean and inject it where needed, then pass it with `.tools(…)`.
> Spring AI also registers `ToolCallback` beans with the `ToolCallbackResolver`, which resolves a tool by name when the [[Tool Specification Reference#工具解析（Tool Resolution）|resolution fallback]] is enabled:

[toolCallbackBean](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.DefiningToolsTest.toolCallbackBean)  ^9hmxlc

```java
@Configuration(proxyBeanMethods = false)
class WeatherToolsConfig {

    @Bean
    ToolCallback currentWeather(WeatherService weatherService) {
        return FunctionToolCallback.builder("currentWeather", weatherService::getWeather)
            .description("Get the weather in location")
            .inputType(WeatherRequest.class)
            .build();
    }
}
```

注入该 bean 并将其传给 `ChatClient`：

> [!quote]- 英文原文
> Inject and pass the bean to `ChatClient`:

```java
@Autowired ToolCallback currentWeather;

ChatClient.create(chatModel)
    .prompt("What's the weather in Copenhagen?")
    .tools(currentWeather)
    .call()
    .content();
```

> [!note] 说明
> Spring AI 2.0 移除了 `SpringBeanToolCallbackResolver` 模式，该模式通过 `toolNames(…)` 按名称解析裸 `Function` bean。现在工具必须注册为显式的 `ToolCallback` bean。参见[[Upgrading to 2.0#工具调用（Tool Calling）|将工具调用从 1.x 升级到 2.0]]。

> [!quote]- 英文原文
> Spring AI 2.0 removes the `SpringBeanToolCallbackResolver` pattern where bare `Function` beans were resolved by name via `toolNames(…)`.
> Tools must now be registered as explicit `ToolCallback` beans.
> See [[Upgrading to 2.0#工具调用（Tool Calling）|Upgrading Tool Calling from 1.x to 2.0]].

## 向 ChatClient 传递工具（Passing Tools to ChatClient）

`ChatClient` 暴露了两个用于提供工具的方法：

> [!quote]- 英文原文
> `ChatClient` exposes two methods for providing tools:

```java
// Per call — tools available only for this single request
chatClient.prompt(...)
    .tools(new WeatherTools(), currentWeather)
    .call();

// As defaults — tools available on every request built from this client
ChatClient client = ChatClient.builder(chatModel)
    .defaultTools(new WeatherTools(), currentWeather)
    .build();
```

这两个方法都是**异构的**：它们接受带 `@Tool` 注解的 POJO 实例、`ToolCallback` 实例、`ToolCallbackProvider` 实例，以及其中任意一种的数组或集合。你可以在一次调用中混合使用这些风格。

> [!quote]- 英文原文
> Both methods are **heterogeneous**: they accept `@Tool`-annotated POJO instances, `ToolCallback` instances, `ToolCallbackProvider` instances, and arrays or collections of any of these.
> You can mix styles in a single call.

每次调用的 `.tools(…)` 会**追加**到客户端的默认工具中——而不会替换它们。发送给模型的最终工具列表，是 `.defaultTools(…)` 与在调用点添加的任意 `.tools(…)` 的并集。

> [!quote]- 英文原文
> Per-call `.tools(…)` **appends** to the client’s defaults — it does not replace them.
> The final tool list sent to the model is the union of `.defaultTools(…)` and any `.tools(…)` added at the call site.

> [!warning] 注意
> 默认工具在由同一个 `ChatClient.Builder` 构建的每个请求之间共享。它们对于应始终可用的工具很有用，但如果使用不慎也可能很危险——风险级别较高和具有破坏性的工具通常应按调用添加，而不是作为默认工具。

> [!quote]- 英文原文
> Default tools are shared across every request built from the same `ChatClient.Builder`.
> They are useful for tools that should always be available, but they can also be dangerous if used carelessly — risk-tier and destructive tools should typically be added per call, not as defaults.

> [!note] 说明
> 在底层 `ChatModel` 上通过 `ToolCallingChatOptions.toolCallbacks(…)` 注册的工具**会**被请求级工具列表覆盖。有关优先级规则，请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> Tools registered via `ToolCallingChatOptions.toolCallbacks(…)` on the underlying `ChatModel` **are** overridden by the request-level tool list.
> See [[Tool Calling with ChatModel|ChatModel Tool Calling]] for the precedence rules.

**来源**：[Defining Tools](https://docs.spring.io/spring-ai/reference/tools/defining.html) · Spring AI 2.1.1 · 译于 2026-12-20
