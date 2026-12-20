---
title: 1.0.0 之前的升级说明
source: https://docs.spring.io/spring-ai/reference/upgrading/archive.html
source_title: Pre-1.0 Upgrade Notes
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 1.0.0 之前的升级说明（Pre-1.0 Upgrade Notes）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本说明涵盖 1.0.0 之前的各个里程碑版本，仅供参考。

> [!quote]- 英文原文
> These notes cover the milestone releases before 1.0.0 and are kept for reference only.

## 升级到 1.0.0-M8（Upgrading to 1.0.0-M8）

你可以使用 OpenRewrite recipe 自动完成到 1.0.0-M8 的升级过程。该 recipe 有助于应用此版本所需的许多代码变更。recipe 及使用说明见 [Arconia Spring AI Migrations](https://github.com/arconia-io/arconia-migrations/blob/main/docs/spring-ai.md)。

> [!quote]- 英文原文
> You can automate the upgrade process to 1.0.0-M8 using an OpenRewrite recipe. This recipe helps apply many of the necessary code changes for this version. Find the recipe and usage instructions at [Arconia Spring AI Migrations](https://github.com/arconia-io/arconia-migrations/blob/main/docs/spring-ai.md).

### 破坏性变更（Breaking Changes）

从 Spring AI 1.0 M7 升级到 1.0 M8 时，之前注册过工具回调的用户会遇到破坏性变更，导致工具调用功能静默失败。这尤其影响使用了已弃用的 `tools()` 方法的代码。

> [!quote]- 英文原文
> When upgrading from Spring AI 1.0 M7 to 1.0 M8, users who previously registered tool callbacks are encountering breaking changes that cause tool calling functionality to silently fail. This is specifically impacting code that used the deprecated `tools()` method.

#### 示例（Example）

下面是一个在 M7 中可用、但在 M8 中不再按预期工作的代码示例：

> [!quote]- 英文原文
> Here’s an example of code that worked in M7 but no longer functions as expected in M8:

```java
// This worked in M7 but silently fails in M8
ChatClient chatClient = new OpenAiChatClient(api)
    .tools(List.of(
        new Tool("get_current_weather", "Get the current weather in a given location",
            new ToolSpecification.ToolParameter("location", "The city and state, e.g. San Francisco, CA", true))
    ))
    .toolCallbacks(List.of(
        new ToolCallback("get_current_weather", (toolName, params) -> {
            // Weather retrieval logic
            return Map.of("temperature", 72, "unit", "fahrenheit", "description", "Sunny");
        })
    ));
```

#### 解决方案（Solution）

解决方案是使用 `toolSpecifications()` 方法，而不是已弃用的 `tools()` 方法：

> [!quote]- 英文原文
> The solution is to use the `toolSpecifications()` method instead of the deprecated `tools()` method:

```java
// This works in M8
ChatClient chatClient = new OpenAiChatClient(api)
    .toolSpecifications(List.of(
        new Tool("get_current_weather", "Get the current weather in a given location",
            new ToolSpecification.ToolParameter("location", "The city and state, e.g. San Francisco, CA", true))
    ))
    .toolCallbacks(List.of(
        new ToolCallback("get_current_weather", (toolName, params) -> {
            // Weather retrieval logic
            return Map.of("temperature", 72, "unit", "fahrenheit", "description", "Sunny");
        })
    ));
```

### 移除的实现与 API（Removed Implementations and APIs）

#### 记忆管理（Memory Management）

- 移除了 CassandraChatMemory 实现（[11e3c8f](https://github.com/spring-projects/spring-ai/commit/11e3c8f9a6636d77f203968b83625d3e5694c408)）

- 简化了聊天记忆 advisor 的层级结构，并移除了已弃用的 API（[848a3fd](https://github.com/spring-projects/spring-ai/commit/848a3fd31fadd07c9ba77f6dc30425389d095e9a)）

- 移除了 JdbcChatMemory 中的弃用项（[356a68f](https://github.com/spring-projects/spring-ai/commit/356a68f15eea07a040bd27c66442472fc55e6475)）

- 重构了聊天记忆存储库 artifact 以提升清晰度（[2d517ee](https://github.com/spring-projects/spring-ai/commit/2d517eec5cd7ce5f88149b876ed57a06ad353e11)）

- 重构了聊天记忆存储库的自动配置和 Spring Boot starter 以提升清晰度（[f6dba1b](https://github.com/spring-projects/spring-ai/commit/f6dba1bf083d847cdc07888ba62746683e3d61bb)）

> [!quote]- 英文原文
> - Removed CassandraChatMemory implementation ([11e3c8f](https://github.com/spring-projects/spring-ai/commit/11e3c8f9a6636d77f203968b83625d3e5694c408))
>
> - Simplified chat memory advisor hierarchy and removed deprecated API ([848a3fd](https://github.com/spring-projects/spring-ai/commit/848a3fd31fadd07c9ba77f6dc30425389d095e9a))
>
> - Removed deprecations in JdbcChatMemory ([356a68f](https://github.com/spring-projects/spring-ai/commit/356a68f15eea07a040bd27c66442472fc55e6475))
>
> - Refactored chat memory repository artifacts for clarity ([2d517ee](https://github.com/spring-projects/spring-ai/commit/2d517eec5cd7ce5f88149b876ed57a06ad353e11))
>
> - Refactored chat memory repository autoconfigurations and Spring Boot starters for clarity ([f6dba1b](https://github.com/spring-projects/spring-ai/commit/f6dba1bf083d847cdc07888ba62746683e3d61bb))

#### 客户端 API（Client APIs）

- 移除了 ChatClient 和 Advisors 中的弃用项（[4fe74d8](https://github.com/spring-projects/spring-ai/commit/4fe74d886e26d52abf6f2f5545264d422a0be4b2)）

- ChatClient 工具调用的破坏性变更（[5b7849d](https://github.com/spring-projects/spring-ai/commit/5b7849de088b3c93c7ec894fcaddc85a611a8572)）

- 从 OllamaApi 和 AnthropicApi 中移除了弃用项（[46be898](https://github.com/spring-projects/spring-ai/commit/46be8987d6bc385bf74b9296aa4308c7a8658d2f)）

> [!quote]- 英文原文
> - Removed deprecations in ChatClient and Advisors ([4fe74d8](https://github.com/spring-projects/spring-ai/commit/4fe74d886e26d52abf6f2f5545264d422a0be4b2))
>
> - Breaking changes to chatclient tool calling ([5b7849d](https://github.com/spring-projects/spring-ai/commit/5b7849de088b3c93c7ec894fcaddc85a611a8572))
>
> - Removed deprecations from OllamaApi and AnthropicApi ([46be898](https://github.com/spring-projects/spring-ai/commit/46be8987d6bc385bf74b9296aa4308c7a8658d2f))

#### 消息与模板 API（Message and Template APIs）

- 移除了已弃用的 UserMessage 构造函数（[06edee4](https://github.com/spring-projects/spring-ai/commit/06edee406978d172a1f87f4c7b255282f9d55e4c)）

- 移除了已弃用的 PromptTemplate 构造函数（[722c77e](https://github.com/spring-projects/spring-ai/commit/722c77e812f3f3ea40cf2258056fcf1578b15c62)）

- 从 Media 中移除了已弃用的方法（[228ef10](https://github.com/spring-projects/spring-ai/commit/228ef10bfbfe279d7d09f2a7ba166db873372118)）

- 重构了 StTemplateRenderer：将 supportStFunctions 重命名为 validateStFunctions（[0e15197](https://github.com/spring-projects/spring-ai/commit/0e15197298c0848b78a746f3d740191e6a6aee7a)）

- 移除了迁移后遗留的 TemplateRender 接口（[52675d8](https://github.com/spring-projects/spring-ai/commit/52675d854ccecbc702cec24c4f070520eca64938)）

> [!quote]- 英文原文
> - Removed deprecated UserMessage constructors ([06edee4](https://github.com/spring-projects/spring-ai/commit/06edee406978d172a1f87f4c7b255282f9d55e4c))
>
> - Removed deprecated PromptTemplate constructors ([722c77e](https://github.com/spring-projects/spring-ai/commit/722c77e812f3f3ea40cf2258056fcf1578b15c62))
>
> - Removed deprecated methods from Media ([228ef10](https://github.com/spring-projects/spring-ai/commit/228ef10bfbfe279d7d09f2a7ba166db873372118))
>
> - Refactored StTemplateRenderer: renamed supportStFunctions to validateStFunctions ([0e15197](https://github.com/spring-projects/spring-ai/commit/0e15197298c0848b78a746f3d740191e6a6aee7a))
>
> - Removed left over TemplateRender interface after moving it ([52675d8](https://github.com/spring-projects/spring-ai/commit/52675d854ccecbc702cec24c4f070520eca64938))

#### 模型实现（Model Implementations）

- 移除了 Watson 文本生成模型（[9e71b16](https://github.com/spring-projects/spring-ai/commit/9e71b163e315199fe7b46495d87a0828a807b88f)）

- 移除了 Qianfan 相关代码（[bfcaad7](https://github.com/spring-projects/spring-ai/commit/bfcaad7b5495c5927a62b44169e8713e044c2497)）

- 移除了 HanaDB 向量存储自动配置（[f3b4624](https://github.com/spring-projects/spring-ai/commit/f3b46244942c5072c2e2fa89e62cde71c61bbf25)）

- 从 OpenAiApi 中移除了 deepseek 选项（[59b36d1](https://github.com/spring-projects/spring-ai/commit/59b36d14dab72d76f2f3d49ce9385a69faaabbba)）

> [!quote]- 英文原文
> - Removed Watson text generation model ([9e71b16](https://github.com/spring-projects/spring-ai/commit/9e71b163e315199fe7b46495d87a0828a807b88f))
>
> - Removed Qianfan code ([bfcaad7](https://github.com/spring-projects/spring-ai/commit/bfcaad7b5495c5927a62b44169e8713e044c2497))
>
> - Removed HanaDB vector store autoconfiguration ([f3b4624](https://github.com/spring-projects/spring-ai/commit/f3b46244942c5072c2e2fa89e62cde71c61bbf25))
>
> - Removed deepseek options from OpenAiApi ([59b36d1](https://github.com/spring-projects/spring-ai/commit/59b36d14dab72d76f2f3d49ce9385a69faaabbba))

#### 包结构变更（Package Structure Changes）

- 移除了 spring-ai-model 中包间的依赖循环（[ebfa5b9](https://github.com/spring-projects/spring-ai/commit/ebfa5b9b2cc2ab0d20e25dc6128c4b1c9c327f89)）

- 将 MessageAggregator 移至 spring-ai-model 模块（[54e5c07](https://github.com/spring-projects/spring-ai/commit/54e5c07428909ceec248e3bbd71e2df4b0812e49)）

> [!quote]- 英文原文
> - Removed inter-package dependency cycles in spring-ai-model ([ebfa5b9](https://github.com/spring-projects/spring-ai/commit/ebfa5b9b2cc2ab0d20e25dc6128c4b1c9c327f89))
>
> - Moved MessageAggregator to spring-ai-model module ([54e5c07](https://github.com/spring-projects/spring-ai/commit/54e5c07428909ceec248e3bbd71e2df4b0812e49))

#### 依赖（Dependencies）

- 移除了 spring-ai-openai 中未使用的 json-path 依赖（[9de13d1](https://github.com/spring-projects/spring-ai/commit/9de13d1b2fdb67219dc7afbf319ade789784f2b9)）

> [!quote]- 英文原文
> - Removed unused json-path dependency in spring-ai-openai ([9de13d1](https://github.com/spring-projects/spring-ai/commit/9de13d1b2fdb67219dc7afbf319ade789784f2b9))

### 行为变更（Behavior Changes）

#### 可观测性（Observability）

- 重构了内容观测，改用日志记录而非追踪（[ca843e8](https://github.com/spring-projects/spring-ai/commit/ca843e85887aa1da6300c77550c379c103500897)）
  - 用日志处理器替换了内容观测过滤器

  - 重命名了配置属性，以更好地反映其用途：
    - `include-prompt` → `log-prompt`

    - `include-completion` → `log-completion`

    - `include-query-response` → `log-query-response`

  - 新增 `TracingAwareLoggingObservationHandler`，用于感知追踪的日志记录

  - 用 `micrometer-tracing` 替换了 `micrometer-tracing-bridge-otel`

  - 移除了基于事件的追踪，改用直接日志记录

  - 移除了对 OTel SDK 的直接依赖

  - 在观测属性中将 `includePrompt` 重命名为 `logPrompt`（位于 `ChatClientBuilderProperties`、`ChatObservationProperties` 和 `ImageObservationProperties` 中）

> [!quote]- 英文原文
> - Refactored content observation to use logging instead of tracing ([ca843e8](https://github.com/spring-projects/spring-ai/commit/ca843e85887aa1da6300c77550c379c103500897))
>   - Replaced content observation filters with logging handlers
>
>   - Renamed configuration properties to better reflect their purpose:
>     - `include-prompt` → `log-prompt`
>
>     - `include-completion` → `log-completion`
>
>     - `include-query-response` → `log-query-response`
>
>   - Added `TracingAwareLoggingObservationHandler` for trace-aware logging
>
>   - Replaced `micrometer-tracing-bridge-otel` with `micrometer-tracing`
>
>   - Removed event-based tracing in favor of direct logging
>
>   - Removed direct dependency on the OTel SDK
>
>   - Renamed `includePrompt` to `logPrompt` in observation properties (in `ChatClientBuilderProperties`, `ChatObservationProperties`, and `ImageObservationProperties`)

#### Azure OpenAI（Azure OpenAI）

- 为 Azure OpenAI 新增了 Entra ID 身份管理，并提供了清晰的自动配置（[3dc86d3](https://github.com/spring-projects/spring-ai/commit/3dc86d33ce90ebd68ec3997a0eb4704ab7774e99)）

> [!quote]- 英文原文
> - Added Entra ID identity management for Azure OpenAI with clean autoconfiguration ([3dc86d3](https://github.com/spring-projects/spring-ai/commit/3dc86d33ce90ebd68ec3997a0eb4704ab7774e99))

### 常规清理（General Cleanup）

- 移除了 1.0.0-M8 中的所有弃用项（[76bee8c](https://github.com/spring-projects/spring-ai/commit/76bee8ceb2854839f93a6c52876f50bb24219355)）

- 常规弃用项清理（[b6ce7f3](https://github.com/spring-projects/spring-ai/commit/b6ce7f3e4a7aafe6b9031043f63813dde6e73605)）

> [!quote]- 英文原文
> - Removed all deprecations from 1.0.0-M8 ([76bee8c](https://github.com/spring-projects/spring-ai/commit/76bee8ceb2854839f93a6c52876f50bb24219355))
>
> - General deprecation cleanup ([b6ce7f3](https://github.com/spring-projects/spring-ai/commit/b6ce7f3e4a7aafe6b9031043f63813dde6e73605))

## 升级到 1.0.0-M7（Upgrading to 1.0.0-M7）

### 变更概览（Overview of Changes）

Spring AI 1.0.0-M7 是 RC1 和 GA 发布之前的最后一个里程碑版本。它引入了 artifact ID、包名和模块结构方面的若干重要变更，这些变更将在最终版本中保留。

> [!quote]- 英文原文
> Spring AI 1.0.0-M7 is the last milestone release before the RC1 and GA releases. It introduces several important changes to artifact IDs, package names, and module structure that will be maintained in the final release.

### Artifact ID、包与模块变更（Artifact ID, Package, and Module Changes）

1.0.0-M7 包含与 1.0.0-SNAPSHOT 相同的结构性变更。

> [!quote]- 英文原文
> The 1.0.0-M7 includes the same structural changes as 1.0.0-SNAPSHOT.

详情请参阅：

- [[Pre-1.0 Archive#Artifact ID 变更（Artifact ID Changes）|公共 Artifact ID 变更]]
- [[Pre-1.0 Archive#包名变更（Package Name Changes）|公共包变更]]
- [[Pre-1.0 Archive#模块结构（Module Structure）|公共模块结构]]

> [!quote]- 英文原文
> For details, refer to:
>
> - [[Pre-1.0 Archive#Artifact ID 变更（Artifact ID Changes）|Common Artifact ID Changes]]
> - [[Pre-1.0 Archive#包名变更（Package Name Changes）|Common Package Changes]]
> - [[Pre-1.0 Archive#模块结构（Module Structure）|Common Module Structure]]

### MCP Java SDK 升级到 0.9.0（MCP Java SDK Upgrade to 0.9.0）

Spring AI 1.0.0-M7 现在使用 MCP Java SDK 0.9.0 版本，该版本相较之前有重大变更。如果你在应用中使用 MCP，需要更新代码以适配这些变更。

> [!quote]- 英文原文
> Spring AI 1.0.0-M7 now uses MCP Java SDK version 0.9.0, which includes significant changes from previous versions. If you’re using MCP in your applications, you’ll need to update your code to accommodate these changes.

主要变更包括：

> [!quote]- 英文原文
> Key changes include:

#### 接口重命名（Interface Renaming）

- `ClientMcpTransport` → `McpClientTransport`

- `ServerMcpTransport` → `McpServerTransport`

- `DefaultMcpSession` → `McpClientSession` 或 `McpServerSession`

- 所有 `*Registration` 类 → `*Specification` 类

> [!quote]- 英文原文
> - `ClientMcpTransport` → `McpClientTransport`
>
> - `ServerMcpTransport` → `McpServerTransport`
>
> - `DefaultMcpSession` → `McpClientSession` or `McpServerSession`
>
> - All `*Registration` classes → `*Specification` classes

#### 服务器创建方式变更（Server Creation Changes）

- 使用 `McpServerTransportProvider` 代替 `ServerMcpTransport`

> [!quote]- 英文原文
> - Use `McpServerTransportProvider` instead of `ServerMcpTransport`

```java
// Before
ServerMcpTransport transport = new WebFluxSseServerTransport(objectMapper, "/mcp/message");
var server = McpServer.sync(transport)
    .serverInfo("my-server", "1.0.0")
    .build();

// After
McpServerTransportProvider transportProvider = new WebFluxSseServerTransportProvider(objectMapper, "/mcp/message");
var server = McpServer.sync(transportProvider)
    .serverInfo("my-server", "1.0.0")
    .build();
```

#### 处理器签名变更（Handler Signature Changes）

现在所有处理器都会将 `exchange` 参数作为第一个参数：

> [!quote]- 英文原文
> All handlers now receive an `exchange` parameter as their first argument:

```java
// Before
.tool(calculatorTool, args -> new CallToolResult("Result: " + calculate(args)))

// After
.tool(calculatorTool, (exchange, args) -> new CallToolResult("Result: " + calculate(args)))
```

#### 通过 Exchange 进行客户端交互（Client Interaction via Exchange）

以前在服务器上可用的方法，现在通过 exchange 对象访问：

> [!quote]- 英文原文
> Methods previously available on the server are now accessed through the exchange object:

```java
// Before
ClientCapabilities capabilities = server.getClientCapabilities();
CreateMessageResult result = server.createMessage(new CreateMessageRequest(...));

// After
ClientCapabilities capabilities = exchange.getClientCapabilities();
CreateMessageResult result = exchange.createMessage(new CreateMessageRequest(...));
```

#### Roots 变更处理器（Roots Change Handlers）

```java
// Before
.rootsChangeConsumers(List.of(
    roots -> System.out.println("Roots changed: " + roots)
))

// After
.rootsChangeHandlers(List.of(
    (exchange, roots) -> System.out.println("Roots changed: " + roots)
))
```

### 启用/禁用模型自动配置（Enabling/Disabling Model Auto-Configuration）

之前用于启用/禁用模型自动配置的配置属性已被移除：

- `spring.ai.<provider>.chat.enabled`

- `spring.ai.<provider>.embedding.enabled`

- `spring.ai.<provider>.image.enabled`

- `spring.ai.<provider>.moderation.enabled`

> [!quote]- 英文原文
> The previous configuration properties for enabling/disabling model auto-configuration have been removed:
>
> - `spring.ai.<provider>.chat.enabled`
>
> - `spring.ai.<provider>.embedding.enabled`
>
> - `spring.ai.<provider>.image.enabled`
>
> - `spring.ai.<provider>.moderation.enabled`

默认情况下，如果类路径上存在某个模型提供方（例如 OpenAI、Ollama），那么其针对相关模型类型（聊天、嵌入等）的对应自动配置就会被启用。如果同一模型类型存在多个提供方（例如同时存在 `spring-ai-openai-spring-boot-starter` 和 `spring-ai-ollama-spring-boot-starter`），你可以使用以下属性来选择**哪一个**提供方的自动配置应当生效，实际上就是为该模型类型禁用其他提供方的自动配置。

> [!quote]- 英文原文
> By default, if a model provider (e.g., OpenAI, Ollama) is found on the classpath, its corresponding auto-configuration for relevant model types (chat, embedding, etc.) is enabled. If multiple providers for the same model type are present (e.g., both `spring-ai-openai-spring-boot-starter` and `spring-ai-ollama-spring-boot-starter`), you can use the following properties to select **which** provider’s auto-configuration should be active, effectively disabling the others for that specific model type.

如果要彻底禁用某个模型类型的自动配置（即使只有一个提供方存在），可将对应属性设置为不匹配类路径上任何提供方的值（例如 `none` 或 `disabled`）。

> [!quote]- 英文原文
> To disable auto-configuration for a specific model type entirely, even if only one provider is present, set the corresponding property to a value that does not match any provider on the classpath (e.g., `none` or `disabled`).

你可以参考 [`SpringAIModels` 枚举](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/model/SpringAIModels.java) 获取知名提供方值的列表。

> [!quote]- 英文原文
> You can refer to the [`SpringAIModels`](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/model/SpringAIModels.java) enumeration for a list of well-known provider values.

- `spring.ai.model.audio.speech=<model-provider|none>`

- `spring.ai.model.audio.transcription=<model-provider|none>`

- `spring.ai.model.chat=<model-provider|none>`

- `spring.ai.model.embedding=<model-provider|none>`

- `spring.ai.model.embedding.multimodal=<model-provider|none>`

- `spring.ai.model.embedding.text=<model-provider|none>`

- `spring.ai.model.image=<model-provider|none>`

- `spring.ai.model.moderation=<model-provider|none>`

> [!quote]- 英文原文
> - `spring.ai.model.audio.speech=<model-provider|none>`
>
> - `spring.ai.model.audio.transcription=<model-provider|none>`
>
> - `spring.ai.model.chat=<model-provider|none>`
>
> - `spring.ai.model.embedding=<model-provider|none>`
>
> - `spring.ai.model.embedding.multimodal=<model-provider|none>`
>
> - `spring.ai.model.embedding.text=<model-provider|none>`
>
> - `spring.ai.model.image=<model-provider|none>`
>
> - `spring.ai.model.moderation=<model-provider|none>`

### 使用 AI 自动化升级（Automating upgrading using AI）

你可以使用 Claude Code CLI 工具和提供的提示词，自动化到 1.0.0-M7 的升级过程：

1. 下载 [Claude Code CLI 工具](https://docs.anthropic.com/en/docs/agents-and-tools/claude-code/overview)

2. 从 [update-to-m7.txt](https://github.com/spring-projects/spring-ai/blob/main/src/prompts/update-to-m7.txt) 文件复制提示词

3. 将提示词粘贴到 Claude Code CLI 中

4. AI 将分析你的项目并进行必要的变更

> [!quote]- 英文原文
> You can automate the upgrade process to 1.0.0-M7 using the Claude Code CLI tool with a provided prompt:
>
> 1. Download the [Claude Code CLI tool](https://docs.anthropic.com/en/docs/agents-and-tools/claude-code/overview)
>
> 2. Copy the prompt from the [update-to-m7.txt](https://github.com/spring-projects/spring-ai/blob/main/src/prompts/update-to-m7.txt) file
>
> 3. Paste the prompt into the Claude Code CLI
>
> 4. The AI will analyze your project and make the necessary changes

> [!note] 说明
> 自动升级提示词目前可以处理 artifact ID 变更、包重定位和模块结构变更，但尚未包含升级到 MCP 0.9.0 的自动变更。如果你使用 MCP，需要按照 [[Pre-1.0 Archive#MCP Java SDK 升级到 0.9.0（MCP Java SDK Upgrade to 0.9.0）|MCP Java SDK 升级]] 一节的指导手动更新代码。

> [!quote]- 英文原文
> The automated upgrade prompt currently handles artifact ID changes, package relocations, and module structure changes, but does not yet include automatic changes for upgrading to MCP 0.9.0. If you’re using MCP, you’ll need to manually update your code following the guidance in the [[Pre-1.0 Archive#MCP Java SDK 升级到 0.9.0（MCP Java SDK Upgrade to 0.9.0）|MCP Java SDK Upgrade]] section.

## 各版本的通用变更（Common Changes Across Versions）

### Artifact ID 变更（Artifact ID Changes）

Spring AI starter artifact 的命名模式已经变更。你需要按照以下模式更新依赖：

- 模型 starter：`spring-ai-{model}-spring-boot-starter` → `spring-ai-starter-model-{model}`

- 向量存储 starter：`spring-ai-{store}-store-spring-boot-starter` → `spring-ai-starter-vector-store-{store}`

- MCP starter：`spring-ai-mcp-{type}-spring-boot-starter` → `spring-ai-starter-mcp-{type}`

> [!quote]- 英文原文
> The naming pattern for Spring AI starter artifacts has changed. You’ll need to update your dependencies according to the following patterns:
>
> - Model starters: `spring-ai-{model}-spring-boot-starter` → `spring-ai-starter-model-{model}`
>
> - Vector Store starters: `spring-ai-{store}-store-spring-boot-starter` → `spring-ai-starter-vector-store-{store}`
>
> - MCP starters: `spring-ai-mcp-{type}-spring-boot-starter` → `spring-ai-starter-mcp-{type}`

#### 示例（Examples）

**Maven 选项卡**

```xml
<!-- BEFORE -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
</dependency>

<!-- AFTER -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

**Gradle 选项卡**

```groovy
// BEFORE
implementation 'org.springframework.ai:spring-ai-openai-spring-boot-starter'
implementation 'org.springframework.ai:spring-ai-redis-store-spring-boot-starter'

// AFTER
implementation 'org.springframework.ai:spring-ai-starter-model-openai'
implementation 'org.springframework.ai:spring-ai-starter-vector-store-redis'
```

#### Spring AI 自动配置 Artifact 的变更（Changes to Spring AI Autoconfiguration Artifacts）

Spring AI 自动配置已从单个单体 artifact 拆分为按模型、向量存储和其他组件划分的独立自动配置 artifact。此变更旨在尽量减少不同版本的依赖库（如 Google Protocol Buffers、Google RPC 等）冲突所带来的影响。通过将自动配置拆分为特定组件的 artifact，你可以避免引入不必要的依赖，并降低应用中版本冲突的风险。

> [!quote]- 英文原文
> The Spring AI autoconfiguration has changed from a single monolithic artifact to individual autoconfiguration artifacts per model, vector store, and other components. This change was made to minimize the impact of different versions of dependent libraries conflicting, such as Google Protocol Buffers, Google RPC, and others. By separating autoconfiguration into component-specific artifacts, you can avoid pulling in unnecessary dependencies and reduce the risk of version conflicts in your application.

原来的单体 artifact 已不再提供：

> [!quote]- 英文原文
> The original monolithic artifact is no longer available:

```xml
<!-- NO LONGER AVAILABLE -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-spring-boot-autoconfigure</artifactId>
    <version>${project.version}</version>
</dependency>
```

现在，每个组件都有自己的自动配置 artifact，命名模式如下：

- 模型自动配置：`spring-ai-autoconfigure-model-{model}`

- 向量存储自动配置：`spring-ai-autoconfigure-vector-store-{store}`

- MCP 自动配置：`spring-ai-autoconfigure-mcp-{type}`

> [!quote]- 英文原文
> Instead, each component now has its own autoconfiguration artifact following these patterns:
>
> - Model autoconfiguration: `spring-ai-autoconfigure-model-{model}`
>
> - Vector Store autoconfiguration: `spring-ai-autoconfigure-vector-store-{store}`
>
> - MCP autoconfiguration: `spring-ai-autoconfigure-mcp-{type}`

#### 新自动配置 Artifact 示例（Examples of New Autoconfiguration Artifacts）

**Models 选项卡**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-model-openai</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-model-anthropic</artifactId>
</dependency>
```

**Vector Stores 选项卡**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-vector-store-redis</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-vector-store-pgvector</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-vector-store-chroma</artifactId>
</dependency>
```

**MCP 选项卡**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-mcp-client</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-mcp-server</artifactId>
</dependency>
```

> [!note] 说明
> 在大多数情况下，你无需显式添加这些自动配置依赖。使用相应的 starter 依赖时，它们会以传递依赖的方式引入。

> [!quote]- 英文原文
> In most cases, you won’t need to explicitly add these autoconfiguration dependencies. They are included transitively when using the corresponding starter dependencies.

### 包名变更（Package Name Changes）

你的 IDE 应当会协助重构到新的包位置。

> [!quote]- 英文原文
> Your IDE should assist with refactoring to the new package locations.

- `KeywordMetadataEnricher` 和 `SummaryMetadataEnricher` 已从 `org.springframework.ai.transformer` 移至 `org.springframework.ai.chat.transformer`。

- `Content`、`MediaContent` 和 `Media` 已从 `org.springframework.ai.model` 移至 `org.springframework.ai.content`。

> [!quote]- 英文原文
> - `KeywordMetadataEnricher` and `SummaryMetadataEnricher` have moved from `org.springframework.ai.transformer` to `org.springframework.ai.chat.transformer`.
>
> - `Content`, `MediaContent`, and `Media` have moved from `org.springframework.ai.model` to `org.springframework.ai.content`.

### 模块结构（Module Structure）

项目的模块与 artifact 结构发生了重大变化。以前，`spring-ai-core` 包含所有核心接口，现在已拆分为专门的领域模块，以减少应用中的不必要依赖。

> [!quote]- 英文原文
> The project has undergone significant changes to its module and artifact structure. Previously, `spring-ai-core` contained all central interfaces, but this has now been split into specialized domain modules to reduce unnecessary dependencies in your applications.

![Spring AI 依赖关系](<assets/Pre-1.0 Archive 01.png>)

*图 1 — Spring AI 依赖关系（Spring AI Dependencies）*

#### spring-ai-commons 模块（spring-ai-commons）

基础模块，不依赖其他 Spring AI 模块。
包含：
- 核心领域模型（`Document`、`TextSplitter`）
- JSON 工具与资源处理
- 结构化日志与可观测性支持

> [!quote]- 英文原文
> Base module with no dependencies on other Spring AI modules.
> Contains:
> - Core domain models (`Document`, `TextSplitter`)
> - JSON utilities and resource handling
> - Structured logging and observability support

#### spring-ai-model 模块（spring-ai-model）

提供 AI 能力抽象：
- 类似 `ChatModel`、`EmbeddingModel` 和 `ImageModel` 的接口
- 消息类型与提示词模板
- 函数调用框架（`ToolDefinition`、`ToolCallback`）
- 内容过滤与观测支持

> [!quote]- 英文原文
> Provides AI capability abstractions:
> - Interfaces like `ChatModel`, `EmbeddingModel`, and `ImageModel`
> - Message types and prompt templates
> - Function-calling framework (`ToolDefinition`, `ToolCallback`)
> - Content filtering and observation support

#### spring-ai-vector-store 模块（spring-ai-vector-store）

统一的向量数据库抽象：
- 用于相似度搜索的 `VectorStore` 接口
- 类 SQL 表达式的高级过滤
- 用于内存场景的 `SimpleVectorStore`
- 嵌入的批处理支持

> [!quote]- 英文原文
> Unified vector database abstraction:
> - `VectorStore` interface for similarity search
> - Advanced filtering with SQL-like expressions
> - `SimpleVectorStore` for in-memory usage
> - Batching support for embeddings

#### spring-ai-client-chat 模块（spring-ai-client-chat）

高层对话式 AI API：
- `ChatClient` 接口
- 通过 `ChatMemory` 持久化对话
- 使用 `OutputConverter` 进行响应转换
- 基于 advisor 的拦截
- 同步与响应式流式支持

> [!quote]- 英文原文
> High-level conversational AI APIs:
> - `ChatClient` interface
> - Conversation persistence via `ChatMemory`
> - Response conversion with `OutputConverter`
> - Advisor-based interception
> - Synchronous and reactive streaming support

#### spring-ai-vector-store-advisor 模块（spring-ai-vector-store-advisor）

为 RAG 在聊天与向量存储之间建立桥梁：
- `QuestionAnswerAdvisor`：向提示词注入上下文
- `VectorStoreChatMemoryAdvisor`：存储/检索对话历史

> [!quote]- 英文原文
> Bridges chat with vector stores for RAG:
> - `QuestionAnswerAdvisor`: injects context into prompts
> - `VectorStoreChatMemoryAdvisor`: stores/retrieves conversation history

#### spring-ai-model-chat-memory-cassandra 模块（spring-ai-model-chat-memory-cassandra）

为 `ChatMemory` 提供 Apache Cassandra 持久化：
- `CassandraChatMemory` 实现
- 使用 Cassandra 的 QueryBuilder 的类型安全 CQL
==== spring-ai-model-chat-memory-neo4j

> [!quote]- 英文原文
> Apache Cassandra persistence for `ChatMemory`:
> - `CassandraChatMemory` implementation
> - Type-safe CQL with Cassandra’s QueryBuilder
> ==== spring-ai-model-chat-memory-neo4j

为聊天对话提供 Neo4j 图数据库持久化。

> [!quote]- 英文原文
> Neo4j graph database persistence for chat conversations.

#### spring-ai-rag 模块（spring-ai-rag）

用于检索增强生成的综合框架：
- 面向 RAG 管道的模块化架构
- 以 `RetrievalAugmentationAdvisor` 作为主要入口
- 采用可组合组件的函数式编程原则

> [!quote]- 英文原文
> Comprehensive framework for Retrieval Augmented Generation:
> - Modular architecture for RAG pipelines
> - `RetrievalAugmentationAdvisor` as main entry point
> - Functional programming principles with composable components

### 依赖结构（Dependency Structure）

依赖层次可概括如下：

- `spring-ai-commons`（基础）

- `spring-ai-model`（依赖 commons）

- `spring-ai-vector-store` 和 `spring-ai-client-chat`（两者都依赖 model）

- `spring-ai-vector-store-advisor` 和 `spring-ai-rag`（同时依赖 client-chat 和 vector-store）

- `spring-ai-model-chat-memory-*` 模块（依赖 client-chat）

> [!quote]- 英文原文
> The dependency hierarchy can be summarized as:
>
> - `spring-ai-commons` (foundation)
>
> - `spring-ai-model` (depends on commons)
>
> - `spring-ai-vector-store` and `spring-ai-client-chat` (both depend on model)
>
> - `spring-ai-vector-store-advisor` and `spring-ai-rag` (depend on both client-chat and vector-store)
>
> - `spring-ai-model-chat-memory-*` modules (depend on client-chat)

### ToolContext 变更（ToolContext Changes）

`ToolContext` 类已增强，可同时支持显式和隐式工具解析。工具现在可以是：

1. **显式包含**：在提示词中显式请求、并包含在对模型的调用中的工具。

2. **隐式可用**：可供运行时动态解析使用，但除非被显式请求，否则绝不会包含在对模型的任何调用中的工具。

> [!quote]- 英文原文
> The `ToolContext` class has been enhanced to support both explicit and implicit tool resolution. Tools can now be:
>
> 1. **Explicitly Included**: Tools that are explicitly requested in the prompt and included in the call to the model.
>
> 2. **Implicitly Available**: Tools that are made available for runtime dynamic resolution, but never included in any call to the model unless explicitly requested.

从 1.0.0-M7 开始，只有当工具在提示词中被显式请求或在调用中被显式包含时，才会被包含在对模型的调用中。

> [!quote]- 英文原文
> Starting with 1.0.0-M7, tools are only included in the call to the model if they are explicitly requested in the prompt or explicitly included in the call.

此外，`ToolContext` 类现在已被标记为 `final`，不能再被继承。它本就不应被继承。在实例化 `ToolContext` 时，你可以以 `Map<String, Object>` 的形式添加所需的全部上下文数据。更多信息请查看[文档](https://docs.spring.io/spring-ai/reference/api/tools.html#_tool_context)。

> [!quote]- 英文原文
> Additionally, the `ToolContext` class has now been marked as final and cannot be extended anymore. It was never supposed to be subclassed. You can add all the contextual data you need when instantiating a `ToolContext`, in the form of a `Map<String, Object>`. For more information, check the [documentation](https://docs.spring.io/spring-ai/reference/api/tools.html#_tool_context).

## 升级到 1.0.0-M6（Upgrading to 1.0.0-M6）

### Usage 接口与 DefaultUsage 实现的变更（Changes to Usage Interface and DefaultUsage Implementation）

`Usage` 接口及其默认实现 `DefaultUsage` 发生了以下变更：

1. 方法重命名：
   - `getGenerationTokens()` 现在是 `getCompletionTokens()`

2. 类型变更：
   - `DefaultUsage` 中所有 token 计数字段从 `Long` 改为 `Integer`：
     - `promptTokens`

     - `completionTokens`（原 `generationTokens`）

     - `totalTokens`

> [!quote]- 英文原文
> The `Usage` interface and its default implementation `DefaultUsage` have undergone the following changes:
>
> 1. Method Rename:
>    - `getGenerationTokens()` is now `getCompletionTokens()`
>
> 2. Type Changes:
>    - All token count fields in `DefaultUsage` changed from `Long` to `Integer`:
>      - `promptTokens`
>
>      - `completionTokens` (formerly `generationTokens`)
>
>      - `totalTokens`

#### 所需操作（Required Actions）

- 将所有对 `getGenerationTokens()` 的调用替换为 `getCompletionTokens()`

- 更新 `DefaultUsage` 构造函数调用：

> [!quote]- 英文原文
> - Replace all calls to `getGenerationTokens()` with `getCompletionTokens()`
>
> - Update `DefaultUsage` constructor calls:

```
// Old (M5)
new DefaultUsage(Long promptTokens, Long generationTokens, Long totalTokens)

// New (M6)
new DefaultUsage(Integer promptTokens, Integer completionTokens, Integer totalTokens)
```

> [!note] 说明
> 有关处理 Usage 的更多信息，请参阅[[Response Metadata and Token Usage|此处]]。

> [!quote]- 英文原文
> For more information on handling Usage, refer [[Response Metadata and Token Usage|here]]

#### JSON 序列化/反序列化变更（JSON Ser/Deser changes）

虽然 M6 对 `generationTokens` 字段的 JSON 反序列化保持向后兼容，但该字段将在 M7 中移除。任何使用旧字段名的已持久化 JSON 文档都应更新为使用 `completionTokens`。

> [!quote]- 英文原文
> While M6 maintains backward compatibility for JSON deserialization of the `generationTokens` field, this field will be removed in M7. Any persisted JSON documents using the old field name should be updated to use `completionTokens`.

新 JSON 格式示例：

> [!quote]- 英文原文
> Example of the new JSON format:

```json
{
  "promptTokens": 100,
  "completionTokens": 50,
  "totalTokens": 150
}
```

### 工具调用中 FunctionCallingOptions 用法的变更（Changes to usage of FunctionCallingOptions for tool calling）

每个 `ChatModel` 实例在构造时都可以接受一个可选的 `ChatOptions` 或 `FunctionCallingOptions` 实例，用于配置调用模型时使用的默认工具。

> [!quote]- 英文原文
> Each `ChatModel` instance, at construction time, accepts an optional `ChatOptions` or `FunctionCallingOptions` instance that can be used to configure default tools used for calling the model.

1.0.0-M6 之前：

- 通过默认 `FunctionCallingOptions` 实例的 `functions()` 方法传入的任何工具，都会包含在该 `ChatModel` 实例对模型的每次调用中，但可能被运行时选项覆盖。

- 通过默认 `FunctionCallingOptions` 实例的 `functionCallbacks()` 方法传入的任何工具，仅用于运行时的动态解析（参见[[Tool Specification Reference#工具解析（Tool Resolution）|工具解析]]），除非被显式请求，否则绝不会包含在对模型的任何调用中。

> [!quote]- 英文原文
> Before 1.0.0-M6:
>
> - any tool passed via the `functions()` method of the default `FunctionCallingOptions` instance was included in each call to the model from that `ChatModel` instance, possibly overwritten by runtime options.
>
> - any tool passed via the `functionCallbacks()` method of the default `FunctionCallingOptions` instance was only made available for runtime dynamic resolution (see [[Tool Specification Reference#工具解析（Tool Resolution）|Tool Resolution]]), but never included in any call to the model unless explicitly requested.

从 1.0.0-M6 开始：

- 通过默认 `FunctionCallingOptions` 实例的 `functions()` 方法或 `functionCallbacks()` 传入的任何工具，现在都以相同方式处理：它会包含在该 `ChatModel` 实例对模型的每次调用中，但可能被运行时选项覆盖。这样一来，工具被包含在模型调用中的方式保持一致，也避免了因 `functionCallbacks()` 与其他所有选项行为不同而造成的混淆。

> [!quote]- 英文原文
> Starting 1.0.0-M6:
>
> - any tool passed via the `functions()` method or the `functionCallbacks()` of the default `FunctionCallingOptions` instance is now handled in the same way: it is included in each call to the model from that `ChatModel` instance, possibly overwritten by runtime options. With that, there is consistency in the way tools are included in calls to the model and prevents any confusion due to a difference in behavior between `functionCallbacks()` and all the other options.

如果你希望让工具可用于运行时动态解析，并且只在被显式请求时才将其包含在对模型的聊天请求中，可以使用[[Tool Specification Reference#工具解析（Tool Resolution）|工具解析]]中描述的某种策略。

> [!quote]- 英文原文
> If you want to make a tool available for runtime dynamic resolution and include it in a chat request to the model only when explicitly requested, you can use one of the strategies described in [[Tool Specification Reference#工具解析（Tool Resolution）|Tool Resolution]].

> [!note] 说明
> 1.0.0-M6 引入了处理工具调用的新 API。除上述场景外，旧 API 在所有场景下都保持向后兼容。旧 API 仍然可用，但已被弃用，并将在 1.0.0-M7 中移除。

> [!quote]- 英文原文
> 1.0.0-M6 introduced new APIs for handling tool calling. Backward compatibility is maintained for the old APIs across all scenarios, except the one described above. The old APIs are still available, but they are deprecated and will be removed in 1.0.0-M7.

### 移除已弃用的 Amazon Bedrock 聊天模型（Removal of deprecated Amazon Bedrock chat models）

从 1.0.0-M6 开始，Spring AI 中所有聊天对话实现都改为使用 Amazon Bedrock 的 Converse API。除 Cohere 和 Titan 的嵌入模型外，所有 Amazon Bedrock 聊天模型均已移除。

> [!quote]- 英文原文
> Starting 1.0.0-M6, Spring AI transitioned to using Amazon Bedrock’s Converse API for all Chat conversation implementations in Spring AI. All the Amazon Bedrock Chat models are removed except the Embedding models for Cohere and Titan.

> [!note] 说明
> 有关使用聊天模型，请参阅 [[Converse (Chat)|Bedrock Converse]] 文档。

> [!quote]- 英文原文
> Refer to [[Converse (Chat)|Bedrock Converse]] documentation for using the chat models.

### 改用 Spring Boot 3.4.2 进行依赖管理的变更（Changes to use Spring Boot 3.4.2 for dependency management）

Spring AI 已更新为使用 Spring Boot 3.4.2 进行依赖管理。Spring Boot 3.4.2 管理的依赖可参阅[此处](https://github.com/spring-projects/spring-boot/blob/v3.4.2/spring-boot-project/spring-boot-dependencies/build.gradle)。

> [!quote]- 英文原文
> Spring AI updates to use Spring Boot 3.4.2 for the dependency management. You can refer [here](https://github.com/spring-projects/spring-boot/blob/v3.4.2/spring-boot-project/spring-boot-dependencies/build.gradle) for the dependencies managed by Spring Boot 3.4.2

#### 所需操作（Required Actions）

- 如果你要升级到 Spring Boot 3.4.2，请务必参阅[这份](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.4-Release-Notes#upgrading-from-spring-boot-33)文档，了解配置 REST Client 所需的变更。尤其需要注意的是，如果类路径上没有 HTTP 客户端库，那么以前会使用 `SimpleClientHttpRequestFactory` 的地方，现在很可能会使用 `JdkClientHttpRequestFactory`。要切换回使用 `SimpleClientHttpRequestFactory`，需要设置 `spring.http.client.factory=simple`。

- 如果你使用的是其他版本的 Spring Boot（比如 Spring Boot 3.3.x），并且需要某个特定版本的依赖，可以在构建配置中覆盖它。

> [!quote]- 英文原文
> - If you are upgrading to Spring Boot 3.4.2, please make sure to refer to [this](https://github.com/spring-projects/spring-boot/wiki/Spring-Boot-3.4-Release-Notes#upgrading-from-spring-boot-33) documentation for the changes required to configure the REST Client. Notably, if you don’t have an HTTP client library on the classpath, this will likely result in the use of `JdkClientHttpRequestFactory` where `SimpleClientHttpRequestFactory` would have been used previously. To switch to use `SimpleClientHttpRequestFactory`, you need to set `spring.http.client.factory=simple`.
>
> - If you are using a different version of Spring Boot (say Spring Boot 3.3.x) and need a specific version of a dependency, you can override it in your build configuration.

### Vector Store API 变更（Vector Store API changes）

在 1.0.0-M6 版本中，`VectorStore` 接口中的 `delete` 方法已修改为 void 操作，不再返回 `Optional<Boolean>`。如果你的代码之前会检查 delete 操作的返回值，需要移除此检查。现在，如果删除失败，该操作会抛出异常，从而提供更直接的错误处理。

> [!quote]- 英文原文
> In version 1.0.0-M6, the `delete` method in the `VectorStore` interface has been modified to be a void operation instead of returning an `Optional<Boolean>`. If your code previously checked the return value of the delete operation, you’ll need to remove this check. The operation now throws an exception if the deletion fails, providing more direct error handling.

#### 1.0.0-M6 之前：（Before 1.0.0-M6:）

```java
Optional<Boolean> result = vectorStore.delete(ids);
if (result.isPresent() && result.get()) {
    // handle successful deletion
}
```

#### 1.0.0-M6 及之后：（In 1.0.0-M6 and later:）

```java
vectorStore.delete(ids);
// deletion successful if no exception is thrown
```

## 升级到 1.0.0.M5（Upgrading to 1.0.0.M5）

- Vector 构建器已进行重构以保持一致。

- 当前 VectorStore 实现的构造函数已被弃用，请改用构建器模式。

- VectorStore 实现的包已移到唯一的包名中，以避免不同 artifact 之间的冲突。例如从 `org.springframework.ai.vectorstore` 改为 `org.springframework.ai.pgvector.vectorstore`。

> [!quote]- 英文原文
> - Vector Builders have been refactored for consistency.
>
> - Current VectorStore implementation constructors have been deprecated, use the builder pattern.
>
> - VectorStore implementation packages have been moved into unique package names, avoiding conflicts across artifact. For example `org.springframework.ai.vectorstore` to `org.springframework.ai.pgvector.vectorstore`.

## 升级到 1.0.0.RC3（Upgrading to 1.0.0.RC3）

- 可移植聊天选项（`frequencyPenalty`、`presencePenalty`、`temperature`、`topP`）的类型已从 `Float` 改为 `Double`。

> [!quote]- 英文原文
> - The type of the portable chat options (`frequencyPenalty`, `presencePenalty`, `temperature`, `topP`) has been changed from `Float` to `Double`.

## 升级到 1.0.0.M2（Upgrading to 1.0.0.M2）

- Chroma 向量存储的配置前缀已从 `spring.ai.vectorstore.chroma.store` 改为 `spring.ai.vectorstore.chroma`，以与其他向量存储的命名约定保持一致。

- 对于能够初始化 schema 的向量存储，`initialize-schema` 属性的默认值现在设为 `false`。这意味着，如果希望在应用启动时创建 schema，应用现在需要在支持的向量存储上显式启用 schema 初始化。并非所有向量存储都支持该属性。更多详细信息请参阅相应向量存储的文档。以下是目前不支持 `initialize-schema` 属性的向量存储。
  1. Pinecone

  2. Weaviate

- 在 Bedrock Jurassic 2 中，聊天选项 `countPenalty`、`frequencyPenalty` 和 `presencePenalty` 已重命名为 `countPenaltyOptions`、`frequencyPenaltyOptions` 和 `presencePenaltyOptions`。此外，聊天选项 `stopSequences` 的类型已从 `String[]` 改为 `List<String>`。

- 在 Azure OpenAI 中，聊天选项 `frequencyPenalty` 和 `presencePenalty` 的类型已从 `Double` 改为 `Float`，与其他所有实现保持一致。

> [!quote]- 英文原文
> - The configuration prefix for the Chroma Vector Store has been changes from `spring.ai.vectorstore.chroma.store` to `spring.ai.vectorstore.chroma` in order to align with the naming conventions of other vector stores.
>
> - The default value of the `initialize-schema` property on vector stores capable of initializing a schema is now set to `false`. This implies that the applications now need to explicitly opt-in for schema initialization on supported vector stores, if the schema is expected to be created at application startup. Not all vector stores support this property. See the corresponding vector store documentation for more details. The following are the vector stores that currently don’t support the `initialize-schema` property.
>   1. Pinecone
>
>   2. Weaviate
>
> - In Bedrock Jurassic 2, the chat options `countPenalty`, `frequencyPenalty`, and `presencePenalty` have been renamed to `countPenaltyOptions`, `frequencyPenaltyOptions`, and `presencePenaltyOptions`. Furthermore, the type of the chat option `stopSequences` have been changed from `String[]` to `List<String>`.
>
> - In Azure OpenAI, the type of the chat options `frequencyPenalty` and `presencePenalty` has been changed from `Double` to `Float`, consistently with all the other implementations.

## 升级到 1.0.0.M1（Upgrading to 1.0.0.M1）

在迈向 1.0.0 M1 发布的过程中，我们做了一些破坏性变更。对此深表歉意，但这是为了更好！

> [!quote]- 英文原文
> On our march to release 1.0.0 M1 we have made several breaking changes. Apologies, it is for the best!

### ChatClient 变更（ChatClient changes）

我们做了一项重大变更：将“旧” `ChatClient` 的功能移入 `ChatModel`。“新” `ChatClient` 现在接收一个 `ChatModel` 实例。这样做是为了支持流畅的 API，以类似于 Spring 生态中其他客户端类（如 `RestClient`、`WebClient` 和 `JdbcClient`）的风格创建和执行提示词。有关 Fluent API 的更多信息，请参阅 [[Javadoc|JavaDoc]]，正式的参考文档即将推出。

> [!quote]- 英文原文
> A major change was made that took the 'old' `ChatClient` and moved the functionality into `ChatModel`. The 'new' `ChatClient` now takes an instance of `ChatModel`. This was done to support a fluent API for creating and executing prompts in a style similar to other client classes in the Spring ecosystem, such as `RestClient`, `WebClient`, and `JdbcClient`. Refer to the [[Javadoc|JavaDoc]] for more information on the Fluent API, proper reference documentation is coming shortly.

我们将“旧” `ModelClient` 重命名为 `Model`，并重命名了实现类，例如 `ImageClient` 已重命名为 `ImageModel`。`Model` 实现代表可移植层，负责在 Spring AI API 与底层 AI Model API 之间进行转换。

> [!quote]- 英文原文
> We renamed the 'old' `ModelClient` to `Model` and renamed implementing classes, for example `ImageClient` was renamed to `ImageModel`. The `Model` implementation represents the portability layer that converts between the Spring AI API and the underlying AI Model API.

新增了 `model` 包，其中包含接口和基类，用于支持创建适用于任意输入/输出数据类型组合的 AI Model Client。目前，聊天和图像模型包已实现这一模型。我们很快会将嵌入包也更新到这个新模型。

> [!quote]- 英文原文
> A new package `model` that contains interfaces and base classes to support creating AI Model Clients for any input/output data type combination. At the moment, the chat and image model packages implement this. We will be updating the embedding package to this new model soon.

一种新的“可移植选项”设计模式。我们希望在 `ModelCall` 中针对不同的基于聊天的 AI 模型提供尽可能多的可移植性。这里有一组通用的生成选项，以及各模型提供方特有的选项。采用的是某种“鸭子类型”方法。model 包中的 `ModelOptions` 是一个标记接口，表示该类的实现将提供模型的选项。参见 `ImageOptions`，它是定义所有文本→图像 `ImageModel` 实现的可移植选项的子接口。然后，`StabilityAiImageOptions` 和 `OpenAiImageOptions` 提供了各模型提供方特有的选项。所有选项类都通过流畅的 API 构建器创建，都可以传入可移植的 `ImageModel` API。这些选项数据类型用于 `ImageModel` 实现的自动配置/配置属性中。

> [!quote]- 英文原文
> A new "portable options" design pattern. We wanted to provide as much portability in the `ModelCall` as possible across different chat based AI Models. There is a common set of generation options and then those that are specific to a model provider. A sort of "duck typing" approach is used. `ModelOptions` in the model package is a marker interface indicating implementations of this class will provide the options for a model. See `ImageOptions`, a subinterface that defines portable options across all text→image `ImageModel` implementations. Then `StabilityAiImageOptions` and `OpenAiImageOptions` provide the options specific to each model provider. All options classes are created via a fluent API builder, all can be passed into the portable `ImageModel` API. These option data types are used in autoconfiguration/configuration properties for the `ImageModel` implementations.

### Artifact 名称变更（Artifact name changes）

重命名的 POM artifact 名称：
- spring-ai-qdrant → spring-ai-qdrant-store
- spring-ai-cassandra → spring-ai-cassandra-store
- spring-ai-pinecone → spring-ai-pinecone-store
- spring-ai-redis → spring-ai-redis-store
- spring-ai-qdrant → spring-ai-qdrant-store
- spring-ai-gemfire → spring-ai-gemfire-store
- spring-ai-azure-vector-store-spring-boot-starter → spring-ai-azure-store-spring-boot-starter
- spring-ai-redis-spring-boot-starter → spring-ai-starter-vector-store-redis

> [!quote]- 英文原文
> Renamed POM artifact names:
> - spring-ai-qdrant → spring-ai-qdrant-store
> - spring-ai-cassandra → spring-ai-cassandra-store
> - spring-ai-pinecone → spring-ai-pinecone-store
> - spring-ai-redis → spring-ai-redis-store
> - spring-ai-qdrant → spring-ai-qdrant-store
> - spring-ai-gemfire → spring-ai-gemfire-store
> - spring-ai-azure-vector-store-spring-boot-starter → spring-ai-azure-store-spring-boot-starter
> - spring-ai-redis-spring-boot-starter → spring-ai-starter-vector-store-redis

## 升级到 0.8.1（Upgrading to 0.8.1）

原 `spring-ai-vertex-ai` 已重命名为 `spring-ai-vertex-ai-palm2`，`spring-ai-vertex-ai-spring-boot-starter` 已重命名为 `spring-ai-vertex-ai-palm2-spring-boot-starter`。

> [!quote]- 英文原文
> Former `spring-ai-vertex-ai` has been renamed to `spring-ai-vertex-ai-palm2` and `spring-ai-vertex-ai-spring-boot-starter` has been renamed to `spring-ai-vertex-ai-palm2-spring-boot-starter`.

因此，你需要将依赖从

> [!quote]- 英文原文
> So, you need to change the dependency from

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vertex-ai</artifactId>
</dependency>
```

改为

> [!quote]- 英文原文
> To

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vertex-ai-palm2</artifactId>
</dependency>
```

而 Palm2 模型相关的 Boot starter 已从

> [!quote]- 英文原文
> and the related Boot starter for the Palm2 model has changed from

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vertex-ai-spring-boot-starter</artifactId>
</dependency>
```

改为

> [!quote]- 英文原文
> to

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-vertex-ai-palm2-spring-boot-starter</artifactId>
</dependency>
```

- 重命名的类（01.03.2024）
  - VertexAiApi → VertexAiPalm2Api

  - VertexAiClientChat → VertexAiPalm2ChatClient

  - VertexAiEmbeddingClient → VertexAiPalm2EmbeddingClient

  - VertexAiChatOptions → VertexAiPalm2ChatOptions

> [!quote]- 英文原文
> - Renamed Classes (01.03.2024)
>   - VertexAiApi → VertexAiPalm2Api
>
>   - VertexAiClientChat → VertexAiPalm2ChatClient
>
>   - VertexAiEmbeddingClient → VertexAiPalm2EmbeddingClient
>
>   - VertexAiChatOptions → VertexAiPalm2ChatOptions

## 升级到 0.8.0（Upgrading to 0.8.0）

### 2024 年 1 月 24 日更新（January 24, 2024 Update）

- 将 `prompt`、`messages` 和 `metadata` 包移至 `org.springframework.ai.chat` 的子包下

- 新增的**文本转图像**客户端功能。相关类为 `OpenAiImageModel` 和 `StabilityAiImageModel`。用法请参见集成测试，文档即将推出。

- 新增了 `model` 包，其中包含接口和基类，用于支持创建适用于任意输入/输出数据类型组合的 AI Model Client。目前，聊天和图像模型包已实现这一模型。我们很快会将嵌入包也更新到这个新模型。

- 一种新的“可移植选项”设计模式。我们希望在 `ModelCall` 中针对不同的基于聊天的 AI 模型提供尽可能多的可移植性。这里有一组通用的生成选项，以及各模型提供方特有的选项。采用的是某种“鸭子类型”方法。model 包中的 `ModelOptions` 是一个标记接口，表示该类的实现将提供模型的选项。参见 `ImageOptions`，它是定义所有文本→图像 `ImageModel` 实现的可移植选项的子接口。然后，`StabilityAiImageOptions` 和 `OpenAiImageOptions` 提供了各模型提供方特有的选项。所有选项类都通过流畅的 API 构建器创建，都可以传入可移植的 `ImageModel` API。这些选项数据类型用于 `ImageModel` 实现的自动配置/配置属性中。

> [!quote]- 英文原文
> - Moving the `prompt` and `messages` and `metadata` packages to subpackages of `org.springframework.ai.chat`
>
> - New functionality is **text to image** clients. Classes are `OpenAiImageModel` and `StabilityAiImageModel`. See the integration tests for usage, docs are coming soon.
>
> - A new package `model` that contains interfaces and base classes to support creating AI Model Clients for any input/output data type combination. At the moment, the chat and image model packages implement this. We will be updating the embedding package to this new model soon.
>
> - A new "portable options" design pattern. We wanted to provide as much portability in the `ModelCall` as possible across different chat based AI Models. There is a common set of generation options and then those that are specific to a model provider. A sort of "duck typing" approach is used. `ModelOptions` in the model package is a marker interface indicating implementations of this class will provide the options for a model. See `ImageOptions`, a subinterface that defines portable options across all text→image `ImageModel` implementations. Then `StabilityAiImageOptions` and `OpenAiImageOptions` provide the options specific to each model provider. All options classes are created via a fluent API builder, all can be passed into the portable `ImageModel` API. These option data types are used in autoconfiguration/configuration properties for the `ImageModel` implementations.

### 2024 年 1 月 13 日更新（January 13, 2024 Update）

以下 OpenAi 自动配置聊天属性已变更：

- 从 `spring.ai.openai.model` 改为 `spring.ai.openai.chat.model`。

- 从 `spring.ai.openai.temperature` 改为 `spring.ai.openai.chat.temperature`。

> [!quote]- 英文原文
> The following OpenAi Autoconfiguration chat properties have changed
>
> - from `spring.ai.openai.model` to `spring.ai.openai.chat.model`.
>
> - from `spring.ai.openai.temperature` to `spring.ai.openai.chat.temperature`.

有关 OpenAi 属性的更新文档，请参见[OpenAi 聊天文档](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html)。

> [!quote]- 英文原文
> Find updated documentation about the OpenAi properties: [docs.spring.io/spring-ai/reference/api/chat/openai-chat.html](https://docs.spring.io/spring-ai/reference/api/chat/openai-chat.html)

### 2023 年 12 月 27 日更新（December 27, 2023 Update）

将 SimplePersistentVectorStore 和 InMemoryVectorStore 合并进 SimpleVectorStore
* 用 SimpleVectorStore 替换 InMemoryVectorStore

> [!quote]- 英文原文
> Merge SimplePersistentVectorStore and InMemoryVectorStore into SimpleVectorStore
> * Replace InMemoryVectorStore with SimpleVectorStore

### 2023 年 12 月 20 日更新（December 20, 2023 Update）

重构 Ollama 客户端及相关类和包名

> [!quote]- 英文原文
> Refactor the Ollama client and related classes and package names

- 用 org.springframework.ai.ollama.OllamaModelCall 替换 org.springframework.ai.ollama.client.OllamaClient。

- OllamaChatClient 的方法签名已变更。

- 将 org.springframework.ai.autoconfigure.ollama.OllamaProperties 重命名为 org.springframework.ai.model.ollama.autoconfigure.OllamaChatProperties，并将后缀改为：`spring.ai.ollama.chat`。部分属性也发生了变化。

> [!quote]- 英文原文
> - Replace the org.springframework.ai.ollama.client.OllamaClient by org.springframework.ai.ollama.OllamaModelCall.
>
> - The OllamaChatClient method signatures have changed.
>
> - Rename the org.springframework.ai.autoconfigure.ollama.OllamaProperties into org.springframework.ai.model.ollama.autoconfigure.OllamaChatProperties and change the suffix to: `spring.ai.ollama.chat`. Some of the properties have changed as well.

### 2023 年 12 月 19 日更新（December 19, 2023 Update）

重命名 AiClient 及相关类和包名

> [!quote]- 英文原文
> Renaming of AiClient and related classes and package names

- 将 AiClient 重命名为 ChatClient

- 将 AiResponse 重命名为 ChatResponse

- 将 AiStreamClient 重命名为 StreamingChatClient

- 将包 org.sf.ai.client 重命名为 org.sf.ai.chat

> [!quote]- 英文原文
> - Rename AiClient to ChatClient
>
> - Rename AiResponse to ChatResponse
>
> - Rename AiStreamClient to StreamingChatClient
>
> - Rename package org.sf.ai.client to org.sf.ai.chat

重命名 artifact ID：

- `transformers-embedding` 改为 `spring-ai-transformers`

> [!quote]- 英文原文
> Rename artifact ID of
>
> - `transformers-embedding` to `spring-ai-transformers`

将 Maven 模块从顶层目录和 `embedding-clients` 子目录移到同一个 `models` 目录下。

> [!quote]- 英文原文
> Moved Maven modules from top-level directory and `embedding-clients` subdirectory to all be under a single `models` directory.

### 2023 年 12 月 1 日（December 1, 2023）

我们正在迁移项目的 Group ID：

- **原 Group ID**：`org.springframework.experimental.ai`

- **新 Group ID**：`org.springframework.ai`

> [!quote]- 英文原文
> We are transitioning the project’s Group ID:
>
> - **FROM**: `org.springframework.experimental.ai`
>
> - **TO**: `org.springframework.ai`

Artifact 仍将托管在快照仓库中，如下所示。

> [!quote]- 英文原文
> Artifacts will still be hosted in the snapshot repository as shown below.

主分支将迁移到版本 `0.8.0-SNAPSHOT`。它将有一到两周不稳定。如果你不想走在最前沿，请使用 0.7.1-SNAPSHOT。

> [!quote]- 英文原文
> The main branch will move to the version `0.8.0-SNAPSHOT`. It will be unstable for a week or two. Please use the 0.7.1-SNAPSHOT if you don’t want to be on the bleeding edge.

你仍可像以前一样访问 `0.7.1-SNAPSHOT` artifact，并继续访问 [0.7.1-SNAPSHOT 文档](https://markpollack.github.io/spring-ai-0.7.1/)。

> [!quote]- 英文原文
> You can access `0.7.1-SNAPSHOT` artifacts as before and still access [0.7.1-SNAPSHOT Documentation](https://markpollack.github.io/spring-ai-0.7.1/).

### 0.7.1-SNAPSHOT 依赖（0.7.1-SNAPSHOT Dependencies）

- Azure OpenAI

  ```xml
  <dependency>
      <groupId>org.springframework.experimental.ai</groupId>
      <artifactId>spring-ai-azure-openai-spring-boot-starter</artifactId>
      <version>0.7.1-SNAPSHOT</version>
  </dependency>
  ```

- OpenAI

  ```xml
  <dependency>
      <groupId>org.springframework.experimental.ai</groupId>
      <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
      <version>0.7.1-SNAPSHOT</version>
  </dependency>
  ```

> [!quote]- 英文原文
> - Azure OpenAI
>
> - OpenAI

## 破坏性 API 变更（Breaking API Changes）

### Advisor 接口（Advisor Interfaces）

- 在 1.0 M2 中，有单独的 `RequestAdvisor` 和 `ResponseAdvisor` 接口。
  - `RequestAdvisor` 在 `ChatModel.call` 和 `ChatModel.stream` 方法之前调用。

  - `ResponseAdvisor` 在这些方法之后调用。

- 在 1.0 M3 中，这些接口已替换为：
  - `CallAroundAdvisor`

  - `StreamAroundAdvisor`

- 原属于 `ResponseAdvisor` 的 `StreamResponseMode` 已被移除。

- 在 1.0.0 中，这些接口已替换为：
  - `CallAroundAdvisor` → `CallAdvisor`，`StreamAroundAdvisor` → `StreamAdvisor`，`CallAroundAdvisorChain` → `CallAdvisorChain`，以及 `StreamAroundAdvisorChain` → `StreamAdvisorChain`。

  - `AdvisedRequest` → `ChatClientRequest`，以及 `AdivsedResponse` → `ChatClientResponse`。

> [!quote]- 英文原文
> - In 1.0 M2, there were separate `RequestAdvisor` and `ResponseAdvisor` interfaces.
>   - `RequestAdvisor` was invoked before the `ChatModel.call` and `ChatModel.stream` methods.
>
>   - `ResponseAdvisor` was called after these methods.
>
> - In 1.0 M3, these interfaces have been replaced with:
>   - `CallAroundAdvisor`
>
>   - `StreamAroundAdvisor`
>
> - The `StreamResponseMode`, previously part of `ResponseAdvisor`, has been removed.
>
> - In 1.0.0 these interfaces have been replaced:
>   - `CallAroundAdvisor` → `CallAdvisor`, `StreamAroundAdvisor` → `StreamAdvisor`, `CallAroundAdvisorChain` → `CallAdvisorChain` and `StreamAroundAdvisorChain` → `StreamAdvisorChain`.
>
>   - `AdvisedRequest` → `ChatClientRequest` and `AdivsedResponse` → `ChatClientResponse`.

### 上下文 Map 处理（Context Map Handling）

- 在 1.0 M2 中：
  - 上下文 map 是一个单独的方法参数。

  - 该 map 是可变的，并沿着链传递。

- 在 1.0 M3 中：
  - 上下文 map 现在是 `AdvisedRequest` 和 `AdvisedResponse` record 的一部分。

  - 该 map 是不可变的。

  - 要更新上下文，请使用 `updateContext` 方法，它会用更新后的内容创建一个新的不可修改 map。

> [!quote]- 英文原文
> - In 1.0 M2:
>   - The context map was a separate method argument.
>
>   - The map was mutable and passed along the chain.
>
> - In 1.0 M3:
>   - The context map is now part of the `AdvisedRequest` and `AdvisedResponse` records.
>
>   - The map is immutable.
>
>   - To update the context, use the `updateContext` method, which creates a new unmodifiable map with the updated contents.

**来源**：[Pre-1.0 Upgrade Notes](https://docs.spring.io/spring-ai/reference/upgrading/archive.html) · Spring AI 2.1.1 · 译于 2026-12-20
