---
title: 无状态 Streamable-HTTP MCP 服务器
source: https://docs.spring.io/spring-ai/reference/mcp/server/stateless.html
source_title: Stateless Streamable-HTTP MCP Servers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 无状态 Streamable-HTTP MCP 服务器（Stateless Streamable-HTTP MCP Servers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

无状态 Streamable-HTTP MCP 服务器专为简化部署而设计，请求之间不维护会话状态。这类服务器非常适合微服务架构和云原生部署。

> [!quote]- 英文原文
> Stateless Streamable-HTTP MCP servers are designed for simplified deployments where session state is not maintained between requests.
> These servers are ideal for microservices architectures and cloud-native deployments.

> [!tip] 提示
> 设置 `spring.ai.mcp.server.protocol=STATELESS` 属性

> [!quote]- 英文原文
> Set the `spring.ai.mcp.server.protocol=STATELESS` property

> [!tip] 提示
> 使用 [[Client Transports#Streamable-HTTP 传输属性（Streamable-HTTP Transport Properties）|Streamable-HTTP 客户端]]连接到无状态服务器。

> [!quote]- 英文原文
> Use the [[Client Transports#Streamable-HTTP 传输属性（Streamable-HTTP Transport Properties）|Streamable-HTTP clients]] to connect to the stateless servers.

> [!note] 说明
> 无状态服务器不支持向 MCP 客户端发送消息请求（例如 elicitation、sampling、ping）。

> [!quote]- 英文原文
> The stateless servers don’t support message requests to the MCP client (e.g., elicitation, sampling, ping).

## 无状态 WebMVC 服务器（Stateless WebMVC Server）

使用 `spring-ai-starter-mcp-server-webmvc` 依赖：

> [!quote]- 英文原文
> Use the `spring-ai-starter-mcp-server-webmvc` dependency:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
</dependency>
```

并将 `spring.ai.mcp.server.protocol` 属性设置为 `STATELESS`。

> [!quote]- 英文原文
> and set the `spring.ai.mcp.server.protocol` property to `STATELESS`.

```
spring.ai.mcp.server.protocol=STATELESS
```

- 通过 Spring MVC 传输实现无状态运行

- 无需会话状态管理

- 简化的部署模型

- 针对云原生环境进行优化

> [!quote]- 英文原文
> - Stateless operation with Spring MVC transport
>
> - No session state management
>
> - Simplified deployment model
>
> - Optimized for cloud-native environments

## 无状态 WebFlux 服务器（Stateless WebFlux Server）

使用 `spring-ai-starter-mcp-server-webflux` 依赖：

> [!quote]- 英文原文
> Use the `spring-ai-starter-mcp-server-webflux` dependency:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webflux</artifactId>
</dependency>
```

并将 `spring.ai.mcp.server.protocol` 属性设置为 `STATELESS`。

> [!quote]- 英文原文
> and set the `spring.ai.mcp.server.protocol` property to `STATELESS`.

- 通过 WebFlux 传输实现响应式无状态运行

- 无需会话状态管理

- 非阻塞的请求处理

- 针对高吞吐量场景进行优化

> [!quote]- 英文原文
> - Reactive stateless operation with WebFlux transport
>
> - No session state management
>
> - Non-blocking request processing
>
> - Optimized for high-throughput scenarios

## 配置属性（Configuration Properties）

### 通用属性（Common Properties）

所有通用属性都以 `spring.ai.mcp.server` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `enabled` | 启用/禁用无状态 MCP 服务器 | `true` |
| `protocol` | MCP 服务器协议 | 必须设置为 `STATELESS` 才能启用无状态服务器 |
| `tool-callback-converter` | 启用/禁用将 Spring AI ToolCallbacks 转换为 MCP Tool 规范的转换 | `true` |
| `name` | 用于标识的服务器名称 | `mcp-server` |
| `version` | 服务器版本 | `1.0.0` |
| `instructions` | 用于客户端交互的可选说明 | `null` |
| `type` | 服务器类型（SYNC/ASYNC） | `SYNC` |
| `capabilities.resource` | 启用/禁用资源能力 | `true` |
| `capabilities.tool` | 启用/禁用工具能力 | `true` |
| `capabilities.prompt` | 启用/禁用提示词能力 | `true` |
| `capabilities.completion` | 启用/禁用补全能力 | `true` |
| `expose-mcp-client-tools` | 是否将下游 MCP 工具（由 MCP 客户端提供）重新作为工具公开在此 MCP 服务器中 | `false` |
| `tool-response-mime-type` | 每个工具名称对应的响应 MIME 类型 | `-` |
| `request-timeout` | 请求超时时长 | `20 seconds` |

> [!quote]- 英文原文
> All Common properties are prefixed with `spring.ai.mcp.server`:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `enabled` | Enable/disable the stateless MCP server | `true` |
> | `protocol` | MCP server protocol | Must be set to `STATELESS` to enable the stateless server |
> | `tool-callback-converter` | Enable/disable the conversion of Spring AI ToolCallbacks into MCP Tool specs | `true` |
> | `name` | Server name for identification | `mcp-server` |
> | `version` | Server version | `1.0.0` |
> | `instructions` | Optional instructions for client interaction | `null` |
> | `type` | Server type (SYNC/ASYNC) | `SYNC` |
> | `capabilities.resource` | Enable/disable resource capabilities | `true` |
> | `capabilities.tool` | Enable/disable tool capabilities | `true` |
> | `capabilities.prompt` | Enable/disable prompt capabilities | `true` |
> | `capabilities.completion` | Enable/disable completion capabilities | `true` |
> | `expose-mcp-client-tools` | Whether to re-expose downstream MCP tools (provided by MCP clients) as tools in this MCP server | `false` |
> | `tool-response-mime-type` | Response MIME type per tool name | `-` |
> | `request-timeout` | Request timeout duration | `20 seconds` |

### MCP 注解属性（MCP Annotations Properties）

MCP 服务器注解提供了一种使用 Java 注解以声明式方式实现 MCP 服务器处理程序的方法。

> [!quote]- 英文原文
> MCP Server Annotations provide a declarative way to implement MCP server handlers using Java annotations.

服务器的 mcp-annotations 属性以 `spring.ai.mcp.server.annotation-scanner` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `enabled` | 启用/禁用 MCP 服务器注解自动扫描 | `true` |

> [!quote]- 英文原文
> The server mcp-annotations properties are prefixed with `spring.ai.mcp.server.annotation-scanner`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `enabled` | Enable/disable the MCP server annotations auto-scanning | `true` |

### 无状态连接属性（Stateless Connection Properties）

无状态传输从 Streamable-HTTP 属性读取其端点，这些属性以 `spring.ai.mcp.server.streamable-http` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `mcp-endpoint` | 自定义 MCP 端点路径 | `/mcp` |

> [!quote]- 英文原文
> The stateless transports read their endpoint from the Streamable-HTTP properties, prefixed with `spring.ai.mcp.server.streamable-http`:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | `mcp-endpoint` | Custom MCP endpoint path | `/mcp` |

其他 Streamable-HTTP 属性 `keep-alive-interval` 和 `disallow-delete` 不适用于无状态传输。

> [!quote]- 英文原文
> The other Streamable-HTTP properties, `keep-alive-interval` and `disallow-delete`, do not apply to the stateless transports.

## 功能与能力（Features and Capabilities）

MCP Server Boot Starter 允许服务器向客户端公开工具、资源和提示词。它会根据服务器类型，自动将注册为 Spring bean 的自定义能力处理程序转换为同步/异步规范。

> [!quote]- 英文原文
> The MCP Server Boot Starter allows servers to expose tools, resources, and prompts to clients.
> It automatically converts custom capability handlers registered as Spring beans to sync/async specifications based on the server type.

> [!note] 说明
> 无状态服务器不发送列表变更通知。它不会为工具、资源或提示词声明 `listChanged`，并且 `*-change-notification` 属性对它不适用。

> [!quote]- 英文原文
> A stateless server sends no list-changed notifications.
> It does not advertise `listChanged` for tools, resources or prompts, and the `*-change-notification` properties do not apply to it.

### 工具（[Tools](https://modelcontextprotocol.io/specification/2025-03-26/server/tools)）

> [!quote]- 英文原文
> ### [Tools](https://modelcontextprotocol.io/specification/2025-03-26/server/tools)

允许服务器公开可由语言模型调用的工具。MCP Server Boot Starter 提供：

- [[Tool Calling|Spring AI 工具]]会根据服务器类型自动转换为同步/异步规范

- 通过 Spring bean 自动提供工具规范：

> [!quote]- 英文原文
> Allows servers to expose tools that can be invoked by language models.
> The MCP Server Boot Starter provides:
>
> - [[Tool Calling|Spring AI Tools]] are automatically converted to sync/async specifications based on the server type
>
> - Automatic tool specification through Spring beans:

```java
@Bean
public ToolCallbackProvider myTools(...) {
    List<ToolCallback> tools = ...
    return ToolCallbackProvider.from(tools);
}
```

或使用底层 API：

> [!quote]- 英文原文
> or using the low-level API:

```java
@Bean
public List<McpStatelessServerFeatures.SyncToolSpecification> myTools(...) {
    List<McpStatelessServerFeatures.SyncToolSpecification> tools = ...
    return tools;
}
```

自动配置会自动检测并注册来自以下来源的所有工具回调：

- 单个 `ToolCallback` bean

- `ToolCallback` bean 列表

- `ToolCallbackProvider` bean

> [!quote]- 英文原文
> The auto-configuration will automatically detect and register all tool callbacks from:
>
> - Individual `ToolCallback` beans
>
> - Lists of `ToolCallback` beans
>
> - `ToolCallbackProvider` beans

工具按名称去重，每个工具名称使用第一次出现的那个。

> [!quote]- 英文原文
> Tools are de-duplicated by name, with the first occurrence of each tool name being used.

> [!tip] 提示
> 你可以将 `tool-callback-converter` 设置为 `false`，以禁用所有工具回调的自动检测和注册。

> [!quote]- 英文原文
> You can disable the automatic detection and registration of all tool callbacks by setting the `tool-callback-converter` to `false`.

> [!note] 说明
> 工具上下文支持不适用于无状态服务器。

> [!quote]- 英文原文
> Tool Context Support is not applicable for stateless servers.

### 资源（[Resources](https://modelcontextprotocol.io/specification/2025-03-26/server/resources/)）

> [!quote]- 英文原文
> ### [Resources](https://modelcontextprotocol.io/specification/2025-03-26/server/resources/)

提供了一种标准化的方式，让服务器向客户端公开资源。

> [!quote]- 英文原文
> Provides a standardized way for servers to expose resources to clients.

- 静态和动态资源规范

- 支持资源模板

- 在同步/异步资源规范之间自动转换

- 通过 Spring bean 自动提供资源规范：

> [!quote]- 英文原文
> - Static and dynamic resource specifications
>
> - Support for resource templates
>
> - Automatic conversion between sync/async resource specifications
>
> - Automatic resource specification through Spring beans:

```java
@Bean
public List<McpStatelessServerFeatures.SyncResourceSpecification> myResources(...) {
    var systemInfoResource = McpSchema.Resource.builder(...).build();
    var resourceSpecification = new McpStatelessServerFeatures.SyncResourceSpecification(systemInfoResource, (context, request) -> {
        try {
            var systemInfo = Map.of(...);
            String jsonContent = new JsonMapper().writeValueAsString(systemInfo);
            return McpSchema.ReadResourceResult.builder(
                    List.of(McpSchema.TextResourceContents.builder(request.uri(), jsonContent).mimeType("application/json").build())).build();
        }
        catch (Exception e) {
            throw new RuntimeException("Failed to generate system info", e);
        }
    });

    return List.of(resourceSpecification);
}
```

### 提示词（[Prompts](https://modelcontextprotocol.io/specification/2025-03-26/server/prompts/)）

> [!quote]- 英文原文
> ### [Prompts](https://modelcontextprotocol.io/specification/2025-03-26/server/prompts/)

提供了一种标准化的方式，让服务器向客户端公开提示词模板。

> [!quote]- 英文原文
> Provides a standardized way for servers to expose prompt templates to clients.

- 模板版本管理

- 在同步/异步提示词规范之间自动转换

- 通过 Spring bean 自动提供提示词规范：

> [!quote]- 英文原文
> - Template versioning
>
> - Automatic conversion between sync/async prompt specifications
>
> - Automatic prompt specification through Spring beans:

```java
@Bean
public List<McpStatelessServerFeatures.SyncPromptSpecification> myPrompts() {
    var prompt = McpSchema.Prompt.builder("greeting").description("A friendly greeting prompt")
        .arguments(List.of(McpSchema.PromptArgument.builder("name").description("The name to greet").required(true).build())).build();

    var promptSpecification = new McpStatelessServerFeatures.SyncPromptSpecification(prompt, (context, getPromptRequest) -> {
        String nameArgument = (String) getPromptRequest.arguments().get("name");
        if (nameArgument == null) { nameArgument = "friend"; }
        var userMessage = PromptMessage.builder(Role.USER, TextContent.builder("Hello " + nameArgument + "! How can I assist you today?").build()).build();
        return GetPromptResult.builder(List.of(userMessage)).description("A personalized greeting message").build();
    });

    return List.of(promptSpecification);
}
```

### 补全（[Completion](https://modelcontextprotocol.io/specification/2025-03-26/server/utilities/completion/)）

> [!quote]- 英文原文
> ### [Completion](https://modelcontextprotocol.io/specification/2025-03-26/server/utilities/completion/)

提供了一种标准化的方式，让服务器向客户端公开补全能力。

> [!quote]- 英文原文
> Provides a standardized way for servers to expose completion capabilities to clients.

- 同时支持同步和异步补全规范

- 通过 Spring bean 自动注册：

> [!quote]- 英文原文
> - Support for both sync and async completion specifications
>
> - Automatic registration through Spring beans:

```java
@Bean
public List<McpStatelessServerFeatures.SyncCompletionSpecification> myCompletions() {
    var completion = new McpStatelessServerFeatures.SyncCompletionSpecification(
        McpSchema.PromptReference.builder("code-completion").title("Provides code completion suggestions").build(),
        (exchange, request) -> {
            // Implementation that returns completion suggestions
            return new McpSchema.CompleteResult(
                new McpSchema.CompleteResult.CompleteCompletion(List.of("python", "pytorch", "pyside"), 10, true));
        }
    );

    return List.of(completion);
}
```

## 使用示例（Usage Examples）

### 无状态服务器配置（Stateless Server Configuration）

```yaml
spring:
  ai:
    mcp:
      server:
        protocol: STATELESS
        name: stateless-mcp-server
        version: 1.0.0
        type: ASYNC
        instructions: "This stateless server is optimized for cloud deployments"
        streamable-http:
          mcp-endpoint: /api/mcp
```

### 创建带 MCP 服务器的 Spring Boot 应用（Creating a Spring Boot Application with MCP Server）

```java
@Service
public class WeatherService {

    @Tool(description = "Get weather information by city name")
    public String getWeather(String cityName) {
        // Implementation
    }
}

@SpringBootApplication
public class McpServerApplication {

    private static final Logger logger = LoggerFactory.getLogger(McpServerApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
    }

	@Bean
	public ToolCallbackProvider weatherTools(WeatherService weatherService) {
		return MethodToolCallbackProvider.builder().toolObjects(weatherService).build();
	}
}
```

自动配置会自动将这些工具回调注册为 MCP 工具。你可以有多个产生 ToolCallbacks 的 bean，自动配置会将它们合并。

> [!quote]- 英文原文
> The auto-configuration will automatically register the tool callbacks as MCP tools.
> You can have multiple beans producing ToolCallbacks, and the auto-configuration will merge them.

**来源**：[无状态 Streamable-HTTP MCP 服务器](https://docs.spring.io/spring-ai/reference/mcp/server/stateless.html) · Spring AI 2.1.1 · 译于 2026-12-20
