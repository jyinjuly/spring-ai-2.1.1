---
title: MCP 客户端注解
source: https://docs.spring.io/spring-ai/reference/mcp/annotations/client.html
source_title: MCP Client Annotations
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 客户端注解（MCP Client Annotations）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

MCP 客户端注解提供了一种声明式的方式，使用 Java 注解实现 MCP 客户端处理器。这些注解简化了服务器通知和客户端侧操作的处理。

> [!quote]- 英文原文
> The MCP Client Annotations provide a declarative way to implement MCP client handlers using Java annotations. These annotations simplify the handling of server notifications and client-side operations.

> [!important] 重要
> **所有 MCP 客户端注解都必须包含 `clients` 参数**，以便将处理器与特定的 MCP 客户端连接关联起来。`clients` 必须与应用属性中配置的连接名称一致。

> [!quote]- 英文原文
> **All MCP client annotations MUST include a `clients` parameter** to associate the handler with a specific MCP client connection. The `clients` must match the connection name configured in your application properties.

> [!note] 说明
> 这些方法同样服务于采用 MCP 2026-07-28（“现代”）协议版本的连接，因此一个方法可以同时应答旧版服务器和现代服务器。
> 在现代连接上，会为每次工具调用设置 `@McpElicitation` 和 `@McpProgress` 方法，并且这些方法可以额外接收该次调用的 `ToolContext` 作为参数。
> 对于设置了 `listen=true` 的现代连接，会调用 `@McpToolListChanged`、`@McpPromptListChanged` 和 `@McpResourceListChanged` 方法。
> `@McpSampling` 和 `@McpLogging` 方法不会在现代连接上被调用，因为现代客户端既不支持 sampling 也不支持 logging。
> 有关详细信息，请参阅[[MCP 2026-07-28 Connections|现代连接]]。

> [!quote]- 英文原文
> The same methods also serve connections that speak the MCP 2026-07-28 ("modern") protocol revision, so one method can answer a legacy and a modern server.
> On a modern connection, `@McpElicitation` and `@McpProgress` methods are set for each tool call and can take the `ToolContext` of that call as an additional parameter.
> `@McpToolListChanged`, `@McpPromptListChanged` and `@McpResourceListChanged` methods are called for a modern connection that sets `listen=true`.
> `@McpSampling` and `@McpLogging` methods are not called for a modern connection, because the modern client supports neither sampling nor logging.
> See [[MCP 2026-07-28 Connections|Modern Connections]] for the details.

## 客户端注解（Client Annotations）

### @McpLogging（@McpLogging）

`@McpLogging` 注解处理来自 MCP 服务器的日志消息通知。

> [!quote]- 英文原文
> The `@McpLogging` annotation handles logging message notifications from MCP servers.

#### 基本用法（Basic Usage）

```java
@Component
public class LoggingHandler {

    @McpLogging(clients = "my-mcp-server")
    public void handleLoggingMessage(LoggingMessageNotification notification) {
        System.out.println("Received log: " + notification.level() +
                          " - " + notification.data());
    }
}
```

#### 使用单个参数（With Individual Parameters）

```java
@McpLogging(clients = "my-mcp-server")
public void handleLoggingWithParams(LoggingLevel level, String logger, String data) {
    System.out.println(String.format("[%s] %s: %s", level, logger, data));
}
```

### @McpSampling（@McpSampling）

`@McpSampling` 注解处理来自 MCP 服务器的采样请求，用于 LLM 补全。

> [!quote]- 英文原文
> The `@McpSampling` annotation handles sampling requests from MCP servers for LLM completions.

#### 同步实现（Synchronous Implementation）

```java
@Component
public class SamplingHandler {

    @McpSampling(clients = "llm-server")
    public CreateMessageResult handleSamplingRequest(CreateMessageRequest request) {
        // Process the request and generate a response
        String response = generateLLMResponse(request);

        return CreateMessageResult.builder(Role.ASSISTANT, response, "gpt-5.4-mini")
            .build();
    }
}
```

#### 异步实现（Asynchronous Implementation）

```java
@Component
public class AsyncSamplingHandler {

    @McpSampling(clients = "llm-server")
    public Mono<CreateMessageResult> handleAsyncSampling(CreateMessageRequest request) {
        return Mono.fromCallable(() -> {
            String response = generateLLMResponse(request);

            return CreateMessageResult.builder(Role.ASSISTANT, response, "gpt-5.4-mini")
                .build();
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
```

### @McpElicitation（@McpElicitation）

`@McpElicitation` 注解处理信息征询请求，以收集来自用户的附加信息。

> [!quote]- 英文原文
> The `@McpElicitation` annotation handles elicitation requests to gather additional information from users.

#### 基本用法（Basic Usage）

```java
@Component
public class ElicitationHandler {

    @McpElicitation(clients = "interactive-server")
    public ElicitResult handleElicitationRequest(ElicitRequest request) {
        if (!(request instanceof ElicitFormRequest formRequest)) {
            return new ElicitResult(ElicitResult.Action.DECLINE, null);
        }
        // Present the form to the user and gather input
        Map<String, Object> userData = presentFormToUser(formRequest.requestedSchema());

        if (userData != null) {
            return new ElicitResult(ElicitResult.Action.ACCEPT, userData);
        } else {
            return new ElicitResult(ElicitResult.Action.DECLINE, null);
        }
    }
}
```

#### 与用户交互（With User Interaction）

```java
@McpElicitation(clients = "interactive-server")
public ElicitResult handleInteractiveElicitation(ElicitRequest request) {
    if (!(request instanceof ElicitFormRequest formRequest)) {
        return new ElicitResult(ElicitResult.Action.DECLINE, null);
    }
    Map<String, Object> schema = formRequest.requestedSchema();
    Map<String, Object> userData = new HashMap<>();

    // Check what information is being requested
    if (schema != null && schema.containsKey("properties")) {
        Map<String, Object> properties = (Map<String, Object>) schema.get("properties");

        // Gather user input based on schema
        if (properties.containsKey("name")) {
            userData.put("name", promptUser("Enter your name:"));
        }
        if (properties.containsKey("email")) {
            userData.put("email", promptUser("Enter your email:"));
        }
        if (properties.containsKey("preferences")) {
            userData.put("preferences", gatherPreferences());
        }
    }

    return new ElicitResult(ElicitResult.Action.ACCEPT, userData);
}
```

#### 异步信息征询（Async Elicitation）

```java
@McpElicitation(clients = "interactive-server")
public Mono<ElicitResult> handleAsyncElicitation(ElicitRequest request) {
    return Mono.fromCallable(() -> {
        // Async user interaction
        Map<String, Object> userData = asyncGatherUserInput(request);
        return new ElicitResult(ElicitResult.Action.ACCEPT, userData);
    }).timeout(Duration.ofSeconds(30))
      .onErrorReturn(new ElicitResult(ElicitResult.Action.CANCEL, null));
}
```

### @McpProgress（@McpProgress）

`@McpProgress` 注解处理长时间运行操作的进度通知。

> [!quote]- 英文原文
> The `@McpProgress` annotation handles progress notifications for long-running operations.

#### 基本用法（Basic Usage）

```java
@Component
public class ProgressHandler {

    @McpProgress(clients = "my-mcp-server")
    public void handleProgressNotification(ProgressNotification notification) {
        double percentage = notification.progress() * 100;
        System.out.println(String.format("Progress: %.2f%% - %s",
            percentage, notification.message()));
    }
}
```

#### 使用单个参数（With Individual Parameters）

处理器也可以改为接收三个参数：以 `double` 表示的进度、以 `String` 表示的进度令牌，以及以 `String` 表示的总数（当服务器不发送总数时为 `null`）。使用 `ProgressNotification` 参数可以读取消息，或者在服务器发送数字型进度令牌时使用。

> [!quote]- 英文原文
> A handler can take three parameters instead: the progress as a `double`, the progress token as a `String`, and the total as a `String`, which is `null` when the server sends no total.
> Use the `ProgressNotification` parameter to read the message, or when a server sends numeric progress tokens.

```java
@McpProgress(clients = "my-mcp-server")
public void handleProgressWithDetails(double progress, String progressToken, String total) {
    if (total != null) {
        System.out.println(String.format("[%s] %.0f/%s", progressToken, progress, total));
    } else {
        System.out.println(String.format("[%s] %.2f%%", progressToken, progress * 100));
    }

    // Update UI progress bar
    updateProgressBar(progressToken, progress);
}
```

#### 客户端特定的进度（Client-Specific Progress）

```java
@McpProgress(clients = "long-running-server")
public void handleLongRunningProgress(ProgressNotification notification) {
    // Track progress for specific server
    progressTracker.update("long-running-server", notification);

    // Send notifications if needed
    if (notification.progress() >= 1.0) {
        notifyCompletion(notification.progressToken());
    }
}
```

### @McpToolListChanged（@McpToolListChanged）

`@McpToolListChanged` 注解处理服务器的工具列表发生变化时的通知。

> [!quote]- 英文原文
> The `@McpToolListChanged` annotation handles notifications when the server’s tool list changes.

#### 基本用法（Basic Usage）

```java
@Component
public class ToolListChangedHandler {

    @McpToolListChanged(clients = "tool-server")
    public void handleToolListChanged(List<McpSchema.Tool> updatedTools) {
        System.out.println("Tool list updated: " + updatedTools.size() + " tools available");

        // Update local tool registry
        toolRegistry.updateTools(updatedTools);

        // Log new tools
        for (McpSchema.Tool tool : updatedTools) {
            System.out.println("  - " + tool.name() + ": " + tool.description());
        }
    }
}
```

#### 异步处理（Async Handling）

```java
@McpToolListChanged(clients = "tool-server")
public Mono<Void> handleAsyncToolListChanged(List<McpSchema.Tool> updatedTools) {
    return Mono.fromRunnable(() -> {
        // Process tool list update asynchronously
        processToolListUpdate(updatedTools);

        // Notify interested components
        eventBus.publish(new ToolListUpdatedEvent(updatedTools));
    }).then();
}
```

#### 客户端特定的工具更新（Client-Specific Tool Updates）

```java
@McpToolListChanged(clients = "dynamic-server")
public void handleDynamicServerToolUpdate(List<McpSchema.Tool> updatedTools) {
    // Handle tools from a specific server that frequently changes its tools
    dynamicToolManager.updateServerTools("dynamic-server", updatedTools);

    // Re-evaluate tool availability
    reevaluateToolCapabilities();
}
```

### @McpResourceListChanged（@McpResourceListChanged）

`@McpResourceListChanged` 注解处理服务器的资源列表发生变化时的通知。

> [!quote]- 英文原文
> The `@McpResourceListChanged` annotation handles notifications when the server’s resource list changes.

#### 基本用法（Basic Usage）

```java
@Component
public class ResourceListChangedHandler {

    @McpResourceListChanged(clients = "resource-server")
    public void handleResourceListChanged(List<McpSchema.Resource> updatedResources) {
        System.out.println("Resources updated: " + updatedResources.size());

        // Update resource cache
        resourceCache.clear();
        for (McpSchema.Resource resource : updatedResources) {
            resourceCache.register(resource);
        }
    }
}
```

#### 结合资源分析（With Resource Analysis）

```java
@McpResourceListChanged(clients = "resource-server")
public void analyzeResourceChanges(List<McpSchema.Resource> updatedResources) {
    // Analyze what changed
    Set<String> newUris = updatedResources.stream()
        .map(McpSchema.Resource::uri)
        .collect(Collectors.toSet());

    Set<String> removedUris = previousUris.stream()
        .filter(uri -> !newUris.contains(uri))
        .collect(Collectors.toSet());

    if (!removedUris.isEmpty()) {
        handleRemovedResources(removedUris);
    }

    // Update tracking
    previousUris = newUris;
}
```

### @McpPromptListChanged（@McpPromptListChanged）

`@McpPromptListChanged` 注解处理服务器的提示词列表发生变化时的通知。

> [!quote]- 英文原文
> The `@McpPromptListChanged` annotation handles notifications when the server’s prompt list changes.

#### 基本用法（Basic Usage）

```java
@Component
public class PromptListChangedHandler {

    @McpPromptListChanged(clients = "prompt-server")
    public void handlePromptListChanged(List<McpSchema.Prompt> updatedPrompts) {
        System.out.println("Prompts updated: " + updatedPrompts.size());

        // Update prompt catalog
        promptCatalog.updatePrompts(updatedPrompts);

        // Refresh UI if needed
        if (uiController != null) {
            uiController.refreshPromptList(updatedPrompts);
        }
    }
}
```

#### 异步处理（Async Processing）

```java
@McpPromptListChanged(clients = "prompt-server")
public Mono<Void> handleAsyncPromptUpdate(List<McpSchema.Prompt> updatedPrompts) {
    return Flux.fromIterable(updatedPrompts)
        .flatMap(prompt -> validatePrompt(prompt))
        .collectList()
        .doOnNext(validPrompts -> {
            promptRepository.saveAll(validPrompts);
        })
        .then();
}
```

## Spring Boot 集成（Spring Boot Integration）

借助 Spring Boot 自动配置，客户端处理器会被自动检测并注册：

> [!quote]- 英文原文
> With Spring Boot auto-configuration, client handlers are automatically detected and registered:

```java
@SpringBootApplication
public class McpClientApplication {
    public static void main(String[] args) {
        SpringApplication.run(McpClientApplication.class, args);
    }
}

@Component
public class MyClientHandlers {

    @McpLogging(clients = "my-server")
    public void handleLogs(LoggingMessageNotification notification) {
        // Handle logs
    }

    @McpSampling(clients = "my-server")
    public CreateMessageResult handleSampling(CreateMessageRequest request) {
        // Handle sampling
    }

    @McpProgress(clients = "my-server")
    public void handleProgress(ProgressNotification notification) {
        // Handle progress
    }
}
```

自动配置将会：

- 扫描带有 MCP 客户端注解的 bean

- 创建相应的规范（specification）

- 将它们注册到 MCP 客户端

- 同时支持同步和异步实现

- 通过客户端特定的处理器处理多个客户端

> [!quote]- 英文原文
> The auto-configuration will:
>
> - Scan for beans with MCP client annotations
>
> - Create appropriate specifications
>
> - Register them with the MCP client
>
> - Support both sync and async implementations
>
> - Handle multiple clients with client-specific handlers

## 配置属性（Configuration Properties）

配置客户端注解扫描器和客户端连接：

> [!quote]- 英文原文
> Configure the client annotation scanner and client connections:

```yaml
spring:
  ai:
    mcp:
      client:
        type: SYNC  # or ASYNC
        annotation-scanner:
          enabled: true
        # Configure client connections - the connection names become clients values
        streamable-http:
          connections:
            my-server:  # This becomes the clients
              url: http://localhost:8080
            tool-server:  # Another clients
              url: http://localhost:8081
        stdio:
          connections:
            local-server:  # This becomes the clients
              command: /path/to/mcp-server
              args:
                - --mode=production
```

> [!important] 重要
> 注解中的 `clients` 参数必须与配置中定义的连接名称一致。在上面的示例中，有效的 `clients` 值为：`"my-server"`、`"tool-server"` 和 `"local-server"`。

> [!quote]- 英文原文
> The `clients` parameter in annotations must match the connection names defined in your configuration. In the example above, valid `clients` values would be: `"my-server"`, `"tool-server"`, and `"local-server"`.

## 与 MCP 客户端一起使用（Usage with MCP Client）

带注解的处理器会自动与 MCP 客户端集成：

> [!quote]- 英文原文
> The annotated handlers are automatically integrated with the MCP client:

```java
@Autowired
private List<McpSyncClient> mcpClients;

// The clients will automatically use your annotated handlers based on clients
// No manual registration needed - handlers are matched to clients by name
```

对于每个 MCP 客户端连接，`clients` 与之匹配的处理器都会被自动注册，并在相应事件发生时被调用。

> [!quote]- 英文原文
> For each MCP client connection, handlers with matching `clients` will be automatically registered and invoked when the corresponding events occur.

## 其他资源（Additional Resources）

- [[MCP Annotations|MCP 注解概述]]

- [[Server Annotations|服务器注解]]

- [[Special Parameters|特殊参数]]

- [[MCP Client|MCP 客户端启动器]]

> [!quote]- 英文原文
> - [[MCP Annotations|MCP Annotations Overview]]
>
> - [[Server Annotations]]
>
> - [[Special Parameters]]
>
> - [[MCP Client|MCP Client Boot Starter]]

**来源**：[MCP Client Annotations](https://docs.spring.io/spring-ai/reference/mcp/annotations/client.html) · Spring AI 2.1.1 · 译于 2026-12-20
