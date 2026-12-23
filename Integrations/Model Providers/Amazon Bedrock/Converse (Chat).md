---
title: Bedrock Converse 对话 API
source: https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/converse.html
source_title: Bedrock Converse API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Bedrock Converse 对话 API（Bedrock Converse API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Amazon Bedrock Converse API](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference.html) 为对话式 AI 模型提供统一接口，并增强了函数/工具调用、多模态输入和流式响应等能力。

> [!quote]- 英文原文
> [Amazon Bedrock Converse API](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference.html) provides a unified interface for conversational AI models with enhanced capabilities including function/tool calling, multimodal inputs, and streaming responses.

Bedrock Converse API 具有以下高级特性：

- 工具/函数调用：在对话中支持函数定义和工具使用

- 多模态输入：能够在对话中处理文本和图像输入

- 流式支持：实时流式返回模型响应

- 系统消息：支持系统级指令和上下文设置

> [!quote]- 英文原文
> The Bedrock Converse API has the following high-level features:
>
> - Tool/Function Calling: Support for function definitions and tool use during conversations
>
> - Multimodal Input: Ability to process both text and image inputs in conversations
>
> - Streaming Support: Real-time streaming of model responses
>
> - System Messages: Support for system-level instructions and context setting

> [!tip] 提示
> Bedrock Converse API 在多个模型提供方之间提供统一接口，同时处理 AWS 特定的身份验证和基础设施问题。目前，Converse API 的[支持的模型](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html)包括：`Amazon Titan`、`Amazon Nova`、`AI21 Labs`、`Anthropic Claude`、`Cohere Command`、`Meta Llama`、`Mistral AI`。

> [!quote]- 英文原文
> The Bedrock Converse API provides a unified interface across multiple model providers while handling AWS-specific authentication and infrastructure concerns. Currently, the Converse API [Supported Models](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html) include: `Amazon Titan`, `Amazon Nova`, `AI21 Labs`, `Anthropic Claude`, `Cohere Command`, `Meta Llama`, `Mistral AI`.

> [!note] 说明
> 遵循 Bedrock 的建议，Spring AI 正将 Spring AI 中的所有聊天对话实现过渡为使用 Amazon Bedrock 的 Converse API。现有的 [[Amazon Bedrock|InvokeModel API]] 虽然支持对话应用，但我们强烈建议所有 Chat 对话模型都采用 Converse API。
>
> Converse API 不支持嵌入操作，因此这些操作仍保留在当前 API 中，现有 `InvokeModel API` 中的嵌入模型功能也将继续保留。

> [!quote]- 英文原文
> Following the Bedrock recommendations, Spring AI is transitioning to using Amazon Bedrock’s Converse API for all chat conversation implementations in Spring AI. While the existing [[Amazon Bedrock|InvokeModel API]] supports conversation applications, we strongly recommend adopting the Converse API for all Chat conversation models.
>
> The Converse API does not support embedding operations, so these will remain in the current API and the embedding model functionality in the existing `InvokeModel API` will be maintained

## 前置条件（Prerequisites）

有关设置 API 访问权限，请参阅 [Amazon Bedrock 入门](https://docs.aws.amazon.com/bedrock/latest/userguide/getting-started.html)。

- 获取 AWS 凭证：如果尚未配置 AWS 账户和 AWS CLI，本视频指南可帮助你完成配置：[AWS CLI & SDK Setup in Less Than 4 Minutes!](https://youtu.be/gswVHTrRX8I?si=buaY7aeI0l3-bBVb)。你应该能够获取访问密钥和安全密钥。

- 启用要使用的模型：前往 [Amazon Bedrock](https://us-east-1.console.aws.amazon.com/bedrock/home)，然后在左侧的 [Model Access](https://us-east-1.console.aws.amazon.com/bedrock/home?region=us-east-1#/modelaccess) 菜单中配置要使用的模型的访问权限。

> [!quote]- 英文原文
> Refer to [Getting started with Amazon Bedrock](https://docs.aws.amazon.com/bedrock/latest/userguide/getting-started.html) for setting up API access
>
> - Obtain AWS credentials: If you don’t have an AWS account and AWS CLI configured yet, this video guide can help you configure it: [AWS CLI & SDK Setup in Less Than 4 Minutes!](https://youtu.be/gswVHTrRX8I?si=buaY7aeI0l3-bBVb). You should be able to obtain your access and security keys.
>
> - Enable the Models to use: Go to [Amazon Bedrock](https://us-east-1.console.aws.amazon.com/bedrock/home) and from the [Model Access](https://us-east-1.console.aws.amazon.com/bedrock/home?region=us-east-1#/modelaccess) menu on the left, configure access to the models you are going to use.

## 自动配置（Auto-configuration）

将 `spring-ai-starter-model-bedrock-converse` 依赖添加到项目的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Add the `spring-ai-starter-model-bedrock-converse` dependency to your project’s Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-bedrock-converse</artifactId>
</dependency>
```

**Gradle**

```gradle
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-bedrock-converse'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 聊天属性（Chat Properties）

前缀 `spring.ai.bedrock.aws` 是用于配置与 AWS Bedrock 连接的属性前缀。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.bedrock.aws.region | 要使用的 AWS 区域 | us-east-1 |
| spring.ai.bedrock.aws.timeout | 整个 API 调用的 AWS 最大持续时间 | 5m |
| spring.ai.bedrock.aws.connection-timeout | 建立连接时等待的最长时间 | 5s |
| spring.ai.bedrock.aws.connection-acquisition-timeout | 从连接池等待新连接的最长时间 | 30s |
| spring.ai.bedrock.aws.async-read-timeout | 读取异步响应的最长持续时间 | 30s |
| spring.ai.bedrock.aws.socket-timeout | 等待响应数据的最长时间（同步调用） | 90s |
| spring.ai.bedrock.aws.access-key | AWS 访问密钥 | - |
| spring.ai.bedrock.aws.secret-key | AWS 私有密钥 | - |
| spring.ai.bedrock.aws.session-token | 用于临时凭证的 AWS 会话令牌 | - |
| spring.ai.bedrock.aws.profile.name | AWS 配置文件名称。 | - |
| spring.ai.bedrock.aws.profile.credentials-path | AWS 凭证文件路径。 | - |
| spring.ai.bedrock.aws.profile.configuration-path | AWS 配置文件路径。 | - |

> [!quote]- 英文原文
> The prefix `spring.ai.bedrock.aws` is the property prefix to configure the connection to AWS Bedrock.
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.bedrock.aws.region | AWS region to use | us-east-1 |
> | spring.ai.bedrock.aws.timeout | AWS max duration for entire API call | 5m |
> | spring.ai.bedrock.aws.connection-timeout | Max duration to wait while establishing connection | 5s |
> | spring.ai.bedrock.aws.connection-acquisition-timeout | Max duration to wait for new connection from the pool | 30s |
> | spring.ai.bedrock.aws.async-read-timeout | Max duration spent reading asynchronous responses | 30s |
> | spring.ai.bedrock.aws.socket-timeout | Max duration to wait for response data (synchronous calls) | 90s |
> | spring.ai.bedrock.aws.access-key | AWS access key | - |
> | spring.ai.bedrock.aws.secret-key | AWS secret key | - |
> | spring.ai.bedrock.aws.session-token | AWS session token for temporary credentials | - |
> | spring.ai.bedrock.aws.profile.name | AWS profile name. | - |
> | spring.ai.bedrock.aws.profile.credentials-path | AWS credentials file path. | - |
> | spring.ai.bedrock.aws.profile.configuration-path | AWS config file path. | - |

> [!note] 说明
> 现在通过前缀为 `spring.ai.model.chat` 的顶层属性来启用和禁用聊天自动配置。
>
> 要启用，请设置 `spring.ai.model.chat=bedrock-converse`（它默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.chat=none`（或任何与 `bedrock-converse` 不匹配的值）。
>
> 此更改是为了允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the chat auto-configurations are now configured via top level properties with the prefix `spring.ai.model.chat`.
>
> To enable, spring.ai.model.chat=bedrock-converse (It is enabled by default)
>
> To disable, spring.ai.model.chat=none (or any value which doesn’t match bedrock-converse)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.bedrock.converse.chat` 是用于配置 Converse API 聊天模型实现的属性前缀。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.chat | 启用 Bedrock Converse 聊天模型。 | bedrock-converse |
| spring.ai.bedrock.converse.chat.model | 要使用的模型 ID。你可以使用[受支持的模型和模型特性](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html) | 无。请从 AWS Bedrock 控制台中选择你的 [modelId](https://us-east-1.console.aws.amazon.com/bedrock/home?region=us-east-1#/models)。 |
| spring.ai.bedrock.converse.chat.temperature | 控制输出的随机性。取值范围为 [0.0,1.0] | - |
| spring.ai.bedrock.converse.chat.top-p | 采样时要考虑的 token 最大累积概率。 | AWS Bedrock 默认值 |
| spring.ai.bedrock.converse.chat.top-k | 不会发送到 Bedrock，因为 Converse API 没有此字段；对于接受该字段的模型，请通过 `request-parameters` 设置。 | - |
| spring.ai.bedrock.converse.chat.max-tokens | 生成响应中的最大 token 数。 | - |
| spring.ai.bedrock.converse.chat.stop-sequences | 停止生成的序列。 | - |
| spring.ai.bedrock.converse.chat.frequency-penalty | 不会发送到 Bedrock，因为 Converse API 没有此字段。 | - |
| spring.ai.bedrock.converse.chat.presence-penalty | 不会发送到 Bedrock，因为 Converse API 没有此字段。 | - |
| spring.ai.bedrock.converse.chat.request-parameters.* | 模型特定的请求字段，作为 Converse 的 `additionalModelRequestFields` 发送。值可以嵌套，例如 `request-parameters.output_config.effort=low`。 | - |
| spring.ai.bedrock.converse.chat.cache-options.strategy | 提示词缓存策略，取值为 `BedrockCacheStrategy`，参见[[Converse (Chat)#缓存策略（Cache Strategies）\|缓存策略]]。 | NONE |
| spring.ai.bedrock.converse.chat.cache-options.ttl | 缓存的生存时间：`FIVE_MINUTES` 或 `ONE_HOUR`。 | - |
| spring.ai.bedrock.converse.chat.cache-options.cache-tool-results | 配合 `CONVERSATION_HISTORY` 策略，在最后一条工具结果消息之后添加一个缓存点。 | false |
| spring.ai.bedrock.converse.chat.guardrail-id | 要应用的护栏 ID 或 ARN，参见[[Converse (Chat)#护栏（Guardrails）\|护栏]]。 | - |
| spring.ai.bedrock.converse.chat.guardrail-version | 护栏的版本，例如 `1` 或 `DRAFT`。 | - |
| spring.ai.bedrock.converse.chat.guardrail-trace | Bedrock 是否返回护栏的追踪信息：`enabled`、`enabled_full` 或 `disabled`。 | disabled |
| spring.ai.bedrock.converse.chat.guardrail-stream-processing-mode | 护栏是同步（`sync`）还是异步（`async`）检查流式响应。 | sync |

> [!quote]- 英文原文
> The prefix `spring.ai.bedrock.converse.chat` is the property prefix that configures the chat model implementation for the Converse API.
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Enable Bedrock Converse chat model. | bedrock-converse |
> | spring.ai.bedrock.converse.chat.model | The model ID to use. You can use the [Supported models and model features](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html) | None. Select your [modelId](https://us-east-1.console.aws.amazon.com/bedrock/home?region=us-east-1#/models) from the AWS Bedrock console. |
> | spring.ai.bedrock.converse.chat.temperature | Controls the randomness of the output. Values can range over [0.0,1.0] | - |
> | spring.ai.bedrock.converse.chat.top-p | The maximum cumulative probability of tokens to consider when sampling. | AWS Bedrock default |
> | spring.ai.bedrock.converse.chat.top-k | Not sent to Bedrock, because the Converse API has no such field; set it with `request-parameters` for models that accept it. | - |
> | spring.ai.bedrock.converse.chat.max-tokens | Maximum number of tokens in the generated response. | - |
> | spring.ai.bedrock.converse.chat.stop-sequences | Sequences that stop the generation. | - |
> | spring.ai.bedrock.converse.chat.frequency-penalty | Not sent to Bedrock, because the Converse API has no such field. | - |
> | spring.ai.bedrock.converse.chat.presence-penalty | Not sent to Bedrock, because the Converse API has no such field. | - |
> | spring.ai.bedrock.converse.chat.request-parameters.* | Model-specific request fields, sent as the Converse `additionalModelRequestFields`. Values can be nested, for example `request-parameters.output_config.effort=low`. | - |
> | spring.ai.bedrock.converse.chat.cache-options.strategy | The prompt caching strategy, a `BedrockCacheStrategy` value, see [[Converse (Chat)#缓存策略（Cache Strategies）\|Cache Strategies]]. | NONE |
> | spring.ai.bedrock.converse.chat.cache-options.ttl | The cache time to live: `FIVE_MINUTES` or `ONE_HOUR`. | - |
> | spring.ai.bedrock.converse.chat.cache-options.cache-tool-results | Adds a cache point after the last tool result message, with the `CONVERSATION_HISTORY` strategy. | false |
> | spring.ai.bedrock.converse.chat.guardrail-id | The ID or the ARN of the guardrail to apply, see [[Converse (Chat)#护栏（Guardrails）\|Guardrails]]. | - |
> | spring.ai.bedrock.converse.chat.guardrail-version | The version of the guardrail, such as `1` or `DRAFT`. | - |
> | spring.ai.bedrock.converse.chat.guardrail-trace | Whether Bedrock returns the trace of the guardrail: `enabled`, `enabled_full` or `disabled`. | disabled |
> | spring.ai.bedrock.converse.chat.guardrail-stream-processing-mode | Whether the guardrail checks a streamed response synchronously (`sync`) or asynchronously (`async`). | sync |

## 运行时选项（Runtime Options）

使用可移植的 `ChatOptions` 或 `BedrockChatOptions` 构建器来创建模型配置，例如 temperature、maxToken、topP 等。

> [!quote]- 英文原文
> Use the portable `ChatOptions` or `BedrockChatOptions` portable builders to create model configurations, such as temperature, maxToken, topP, etc.

启动时，可以通过 `BedrockProxyChatModel.builder().options(…​)` 构建器方法或 `spring.ai.bedrock.converse.chat.*` 属性配置默认选项。

> [!quote]- 英文原文
> On start-up, the default options can be configured with the `BedrockProxyChatModel.builder().options(…​)` builder method or the `spring.ai.bedrock.converse.chat.*` properties.

运行时，你可以向 `Prompt` 调用添加新的、请求特定的选项，以覆盖默认选项：

> [!quote]- 英文原文
> At run-time you can override the default options by adding new, request specific, options to the `Prompt` call:

```java
var options = BedrockChatOptions.builder()
        .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
        .temperature(0.6)
        .maxTokens(300)
        .toolCallbacks(List.of(FunctionToolCallback.builder("getCurrentWeather", new WeatherService())
            .description("Get the weather in location. Return temperature in 36°F or 36°C format. Use multi-turn if needed.")
            .inputType(WeatherService.Request.class)
            .build()));

String response = ChatClient.create(this.chatModel)
    .prompt("What is current weather in Amsterdam?")
    .options(options)
    .call()
    .content();
```

## 提示词缓存（Prompt Caching）

AWS Bedrock 的[提示词缓存功能](https://docs.aws.amazon.com/bedrock/latest/userguide/prompt-caching.html)允许你缓存经常使用的提示词，以降低成本并缩短重复交互的响应时间。缓存提示词后，后续相同的请求可以复用已缓存的内容，从而显著减少处理的输入 token 数量。

> [!quote]- 英文原文
> AWS Bedrock’s [prompt caching feature](https://docs.aws.amazon.com/bedrock/latest/userguide/prompt-caching.html) allows you to cache frequently used prompts to reduce costs and improve response times for repeated interactions. When you cache a prompt, subsequent identical requests can reuse the cached content, significantly reducing the number of input tokens processed.

> [!note] 说明
> **支持的模型**
>
> 通过 AWS Bedrock 提供的 Claude 3.x、Claude 4.x 和 Amazon Nova 模型支持提示词缓存。
>
> **Token 要求**
>
> 不同模型对缓存生效所需的最小 token 阈值各不相同：Claude Sonnet 4 和大多数模型为 1024+ token；模型特定的要求可能有所不同，请查阅 AWS Bedrock 文档。

> [!quote]- 英文原文
> **Supported Models**
>
> Prompt caching is supported on Claude 3.x, Claude 4.x, and Amazon Nova models available through AWS Bedrock.
>
> **Token Requirements**
>
> Different models have different minimum token thresholds for cache effectiveness: - Claude Sonnet 4 and most models: 1024+ tokens - Model-specific requirements may vary - consult AWS Bedrock documentation

### 缓存策略（Cache Strategies）

Spring AI 通过 `BedrockCacheStrategy` 枚举提供策略化的缓存放置方式：

- `NONE`：完全禁用提示词缓存（默认）

- `SYSTEM_ONLY`：仅缓存系统消息内容

- `TOOLS_ONLY`：仅缓存工具定义（仅限 Claude 模型）

- `SYSTEM_AND_TOOLS`：同时缓存系统消息和工具定义（仅限 Claude 模型）

- `CONVERSATION_HISTORY`：在聊天记忆场景中缓存整个对话历史

> [!quote]- 英文原文
> Spring AI provides strategic cache placement through the `BedrockCacheStrategy` enum:
>
> - `NONE`: Disables prompt caching completely (default)
>
> - `SYSTEM_ONLY`: Caches only the system message content
>
> - `TOOLS_ONLY`: Caches tool definitions only (Claude models only)
>
> - `SYSTEM_AND_TOOLS`: Caches both system message and tool definitions (Claude models only)
>
> - `CONVERSATION_HISTORY`: Caches entire conversation history in chat memory scenarios

这种策略化方法可确保以最优方式放置缓存断点，同时不超出 AWS Bedrock 的 4 个断点上限。

> [!quote]- 英文原文
> This strategic approach ensures optimal cache breakpoint placement while staying within AWS Bedrock’s 4-breakpoint limit.

> [!note] 说明
> **Amazon Nova 限制**
>
> Amazon Nova 模型（Nova Micro、Lite、Pro、Premier）仅支持对 `system` 和 `messages` 内容进行缓存。它们**不**支持缓存 `tools`。
>
> 如果尝试在 Nova 模型上使用 `TOOLS_ONLY` 或 `SYSTEM_AND_TOOLS` 策略，AWS 将返回 `ValidationException`。请对 Amazon Nova 模型使用 `SYSTEM_ONLY` 策略。

> [!quote]- 英文原文
> **Amazon Nova Limitations**
>
> Amazon Nova models (Nova Micro, Lite, Pro, Premier) only support caching for `system` and `messages` content. They do **not** support caching for `tools`.
>
> If you attempt to use `TOOLS_ONLY` or `SYSTEM_AND_TOOLS` strategies with Nova models, AWS will return a `ValidationException`. Use `SYSTEM_ONLY` strategy for Amazon Nova models.

### 启用提示词缓存（Enabling Prompt Caching）

在 `BedrockChatOptions` 上设置 `cacheOptions` 并选择一种策略，即可启用提示词缓存。

> [!quote]- 英文原文
> Enable prompt caching by setting `cacheOptions` on `BedrockChatOptions` and choosing a `strategy`.

#### 仅系统内容缓存（System-Only Caching）

最常见的使用场景——在多个请求之间缓存系统指令：

> [!quote]- 英文原文
> The most common use case - cache system instructions across multiple requests:

```java
// Cache system message content
ChatResponse response = chatModel.call(
    new Prompt(
        List.of(
            new SystemMessage("You are a helpful AI assistant with extensive knowledge..."),
            new UserMessage("What is machine learning?")
        ),
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
                .build())
            .maxTokens(500)
            .build()
    )
);
```

#### 仅工具缓存（Tools-Only Caching）

缓存庞大的工具定义，同时让系统提示词保持动态（仅限 Claude 模型）：

> [!quote]- 英文原文
> Cache large tool definitions while keeping system prompts dynamic (Claude models only):

```java
// Cache tool definitions only
ChatResponse response = chatModel.call(
    new Prompt(
        "What's the weather in San Francisco?",
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.TOOLS_ONLY)
                .build())
            .toolCallbacks(weatherToolCallbacks)  // Large tool definitions
            .maxTokens(500)
            .build()
    )
);
```

> [!note] 说明
> 此策略仅支持 Claude 模型。Amazon Nova 模型将返回 `ValidationException`。

> [!quote]- 英文原文
> This strategy is only supported on Claude models. Amazon Nova models will return a `ValidationException`.

#### 系统与工具缓存（System and Tools Caching）

同时缓存系统指令和工具定义，以实现最大程度的复用（仅限 Claude 模型）：

> [!quote]- 英文原文
> Cache both system instructions and tool definitions for maximum reuse (Claude models only):

```java
// Cache system message and tool definitions
ChatResponse response = chatModel.call(
    new Prompt(
        List.of(
            new SystemMessage("You are a weather analysis assistant..."),
            new UserMessage("What's the weather like in Tokyo?")
        ),
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_AND_TOOLS)
                .build())
            .toolCallbacks(weatherToolCallbacks)
            .maxTokens(500)
            .build()
    )
);
```

> [!note] 说明
> 此策略使用 2 个缓存断点（一个用于工具，一个用于系统）。仅支持 Claude 模型。

> [!quote]- 英文原文
> This strategy uses 2 cache breakpoints (one for tools, one for system). Only supported on Claude models.

#### 对话历史缓存（Conversation History Caching）

为多轮聊天机器人和助手缓存不断增长的对话历史：

> [!quote]- 英文原文
> Cache growing conversation history for multi-turn chatbots and assistants:

> [!note] 说明
> `MessageChatMemoryAdvisor` 和 `ChatMemory` API 自 2.1.0 起已弃用，并将在 3.0.0 中移除，请改用[[Session API|会话记忆]]；参见[[Chat Memory to Session Memory|迁移到会话记忆]]。

> [!quote]- 英文原文
> `MessageChatMemoryAdvisor` and the `ChatMemory` API are deprecated since 2.1.0, for removal in 3.0.0, in favor of [[Session API|session memory]]; see [[Chat Memory to Session Memory|Migrating to Session Memory]].

```java
// Cache conversation history with ChatClient and memory
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultSystem("You are a personalized career counselor...")
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
    .build();

String response = chatClient.prompt()
    .user("What career advice would you give me?")
    .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, conversationId))
    .options(BedrockChatOptions.builder()
        .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
        .cacheOptions(BedrockCacheOptions.builder()
            .strategy(BedrockCacheStrategy.CONVERSATION_HISTORY)
            .build())
        .maxTokens(500))
    .call()
    .content();
```

#### 工具结果缓存（Tool Result Caching）

多轮工具调用每一轮都会追加一条助手 `toolUse` 消息和一条用户 `toolResult` 消息。如果只使用对话历史缓存，这些追加的工具结果仍位于用户消息缓存点之后，并会在下一次请求中再次被处理。

> [!quote]- 英文原文
> Multi-round tool calling appends an assistant `toolUse` message and a user `toolResult` message on every round. With conversation-history caching alone, those appended tool results remain after the user-message cache point and are processed again on the next request.

启用 `cacheToolResults` 可在请求中的最后一条工具结果消息之后再添加一个缓存点：

> [!quote]- 英文原文
> Enable `cacheToolResults` to add another cache point after the final tool result message in the request:

```java
BedrockCacheOptions cacheOptions = BedrockCacheOptions.builder()
    .strategy(BedrockCacheStrategy.CONVERSATION_HISTORY)
    .cacheToolResults(true)
    .build();
```

该选项默认为 `false`，仅在 `CONVERSATION_HISTORY` 策略下生效。存在多轮工具调用时，只有最后一条工具结果消息会获得额外的缓存点，从而使之前的所有工具输出都成为已缓存前缀的一部分。这个额外的缓存点也计入 AWS Bedrock 每请求的缓存检查点上限。

> [!quote]- 英文原文
> The option defaults to `false` and takes effect only with the `CONVERSATION_HISTORY` strategy. When multiple tool-calling rounds are present, only the last tool result message receives the additional cache point, allowing all preceding tool outputs to become part of the cached prefix. This additional point counts toward AWS Bedrock’s per-request cache checkpoint limit.

同一选项也可以通过 Spring Boot 属性进行配置：

> [!quote]- 英文原文
> The same option can be configured through Spring Boot properties:

```yaml
spring:
  ai:
    bedrock:
      converse:
        chat:
          cache-options:
            strategy: CONVERSATION_HISTORY
            cache-tool-results: true
```

#### 多块系统消息缓存（Multi-Block System Message Caching）

使用 advisor（例如 RAG 上下文注入）时，系统提示词可能由多个 `SystemMessage` 实例组成：静态前缀（你的基础指令）和动态后缀（advisor 注入的、每次请求都会变化的上下文）。

> [!quote]- 英文原文
> When using advisors (e.g., RAG context injection), your system prompt may consist of multiple `SystemMessage` instances: a static prefix (your base instructions) and a dynamic suffix (advisor-injected context that changes each request).

默认情况下，启用 `SYSTEM_ONLY` 或 `SYSTEM_AND_TOOLS` 缓存时，每个 `SystemMessage` 都会作为单独的 `SystemContentBlock` 发出，缓存点放在**最后一个块之后**。如果该内容的任何一部分在请求之间发生变化，整个系统缓存都会失效——导致每次请求都要支付 1.25 倍的缓存写入成本，而不是便宜得多的缓存读取成本。

> [!quote]- 英文原文
> By default, when `SYSTEM_ONLY` or `SYSTEM_AND_TOOLS` caching is enabled, each `SystemMessage` is emitted as a separate `SystemContentBlock` and the cache point is placed **after the last block**. If any part of that content changes between requests, the entire system cache is invalidated — resulting in a 1.25x cache write cost on every request instead of the much cheaper cache read.

`multiBlockSystemCaching` 选项通过将缓存点放在**倒数第二个**系统块之后（即静态前缀与动态后缀的边界处）来解决这个问题，这样即使最后一个块自由变化，静态部分仍可保持缓存。

> [!quote]- 英文原文
> The `multiBlockSystemCaching` option solves this by placing the cache point **after the second-to-last** system block (i.e., at the boundary between the static prefix and the dynamic suffix), so the static portion remains cached even as the last block changes freely.

```java
BedrockCacheOptions cacheOptions = BedrockCacheOptions.builder()
    .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
    .multiBlockSystemCaching(true)
    .ttl(BedrockCacheTtl.ONE_HOUR)
    .build();

BedrockChatOptions chatOptions = BedrockChatOptions.builder()
    .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
    .cacheOptions(cacheOptions)
    .build();

// Static system prompt (will be cached)
SystemMessage staticPrompt = new SystemMessage("You are an expert assistant...");
// Dynamic RAG context (injected by advisor, changes each request)
SystemMessage dynamicContext = new SystemMessage("Relevant context: " + ragResults);

Prompt prompt = new Prompt(List.of(staticPrompt, dynamicContext, new UserMessage("...")), chatOptions);
```

这将生成如下形式的 Bedrock `system` 数组：`[text(static), cachePoint, text(dynamic)]`，因此只有静态前缀参与缓存键。

> [!quote]- 英文原文
> This produces a Bedrock `system` array of the form `[text(static), cachePoint, text(dynamic)]` so only the static prefix participates in the cache key.

> [!note] 说明
> 如果只有一个 `SystemMessage`，缓存点会放在该单个块之后（与默认行为相同）。`multiBlockSystemCaching` 选项仅在有两条或更多系统消息时改变放置位置。

> [!quote]- 英文原文
> If only a single `SystemMessage` is present, the cache point is placed after that single block (same as the default behavior). The `multiBlockSystemCaching` option only changes placement when there are two or more system messages.

> [!important] 重要
> 消息顺序很重要。缓存点始终放在倒数第二个系统块之后，因此消息列表中静态内容必须位于动态内容之前。如果你将基础指令注册为第一条 `SystemMessage`，并让 advisor 随后追加动态上下文，就会自然满足这个顺序。

> [!quote]- 英文原文
> Message ordering matters. The cache point is always placed after the second-to-last system block, so static content must come before dynamic content in the message list. If you register your base instructions as the first `SystemMessage` and let advisors append dynamic context after, this ordering is naturally satisfied.

#### 使用 ChatClient 流畅式 API（Using ChatClient Fluent API）

```java
String response = ChatClient.create(chatModel)
    .prompt()
    .system("You are an expert document analyst...")
    .user("Analyze this large document: " + document)
    .options(BedrockChatOptions.builder()
        .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
        .cacheOptions(BedrockCacheOptions.builder()
            .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
            .build()))
    .call()
    .content();
```

### 用法示例（Usage Example）

下面是一个完整示例，演示了带成本跟踪的提示词缓存：

> [!quote]- 英文原文
> Here’s a complete example demonstrating prompt caching with cost tracking:

```java
// Create system content that will be reused multiple times
String largeSystemPrompt = "You are an expert software architect specializing in distributed systems...";
// (Ensure this is 1024+ tokens for cache effectiveness)

// First request - creates cache
ChatResponse firstResponse = chatModel.call(
    new Prompt(
        List.of(
            new SystemMessage(largeSystemPrompt),
            new UserMessage("What is microservices architecture?")
        ),
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
                .build())
            .maxTokens(500)
            .build()
    )
);

// Access cache-related token usage from metadata
Integer cacheWrite1 = (Integer) firstResponse.getMetadata()
    .getMetadata()
    .get("cacheWriteInputTokens");
Integer cacheRead1 = (Integer) firstResponse.getMetadata()
    .getMetadata()
    .get("cacheReadInputTokens");

System.out.println("Cache creation tokens: " + cacheWrite1);
System.out.println("Cache read tokens: " + cacheRead1);

// Second request with same system prompt - reads from cache
ChatResponse secondResponse = chatModel.call(
    new Prompt(
        List.of(
            new SystemMessage(largeSystemPrompt),  // Same prompt - cache hit
            new UserMessage("What are the benefits of event sourcing?")
        ),
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
                .build())
            .maxTokens(500)
            .build()
    )
);

Integer cacheWrite2 = (Integer) secondResponse.getMetadata()
    .getMetadata()
    .get("cacheWriteInputTokens");
Integer cacheRead2 = (Integer) secondResponse.getMetadata()
    .getMetadata()
    .get("cacheReadInputTokens");

System.out.println("Cache creation tokens: " + cacheWrite2); // Should be 0
System.out.println("Cache read tokens: " + cacheRead2);      // Should be > 0
```

### Token 用量跟踪（Token Usage Tracking）

AWS Bedrock 通过响应提供缓存专用的指标。可以通过两种方式访问缓存指标：

> [!quote]- 英文原文
> AWS Bedrock provides cache-specific metrics through the response. Cache metrics are accessible via two methods:

#### 原生用量对象（推荐用于可观测性）（Native Usage Object (Recommended for Observability)）

对于可观测性处理器和指标收集，可以通过原生 `TokenUsage` 对象访问缓存指标：

> [!quote]- 英文原文
> For observability handlers and metrics collection, access cache metrics through the native `TokenUsage` object:

```java
import software.amazon.awssdk.services.bedrockruntime.model.TokenUsage;

ChatResponse response = chatModel.call(/* ... */);

// Access cache metrics from native TokenUsage object
TokenUsage tokenUsage = (TokenUsage) response.getMetadata()
    .getUsage()
    .getNativeUsage();

if (tokenUsage != null) {
    Integer cacheWrite = tokenUsage.cacheWriteInputTokens();
    Integer cacheRead = tokenUsage.cacheReadInputTokens();
    System.out.println("Cache write: " + cacheWrite + ", Cache read: " + cacheRead);
}
```

#### 元数据 Map（向后兼容）（Metadata Map (Backward Compatible)）

为了向后兼容，也可以通过元数据 Map 获取缓存指标：

> [!quote]- 英文原文
> Cache metrics are also available via the metadata Map for backward compatibility:

```java
ChatResponse response = chatModel.call(/* ... */);

// Access cache metrics from metadata Map
Integer cacheWrite = (Integer) response.getMetadata()
    .getMetadata()
    .get("cacheWriteInputTokens");
Integer cacheRead = (Integer) response.getMetadata()
    .getMetadata()
    .get("cacheReadInputTokens");
```

缓存专用指标包括：

- `cacheWriteInputTokens`：返回创建缓存条目时使用的 token 数

- `cacheReadInputTokens`：返回从现有缓存条目读取的 token 数

> [!quote]- 英文原文
> Cache-specific metrics include:
>
> - `cacheWriteInputTokens`: Returns the number of tokens used when creating a cache entry
>
> - `cacheReadInputTokens`: Returns the number of tokens read from an existing cache entry

首次发送已缓存的提示词时：`cacheWriteInputTokens` 大于 0，`cacheReadInputTokens` 为 0。

> [!quote]- 英文原文
> When you first send a cached prompt: - `cacheWriteInputTokens` will be greater than 0 - `cacheReadInputTokens` will be 0

（在 5 分钟 TTL 内）再次发送相同的已缓存提示词时：`cacheWriteInputTokens` 为 0，`cacheReadInputTokens` 大于 0。

> [!quote]- 英文原文
> When you send the same cached prompt again (within 5-minute TTL): - `cacheWriteInputTokens` will be 0 - `cacheReadInputTokens` will be greater than 0

### 实际用例（Real-World Use Cases）

#### 法律文档分析（Legal Document Analysis）

通过在多个问题之间缓存文档内容，高效分析长篇法律合同或合规文档：

> [!quote]- 英文原文
> Analyze large legal contracts or compliance documents efficiently by caching document content across multiple questions:

```java
// Load a legal contract (PDF or text)
String legalContract = loadDocument("merger-agreement.pdf"); // ~3000 tokens

// System prompt with legal expertise
String legalSystemPrompt = "You are an expert legal analyst specializing in corporate law. " +
    "Analyze the following contract and provide precise answers about terms, obligations, and risks: " +
    legalContract;

// First analysis - creates cache
ChatResponse riskAnalysis = chatModel.call(
    new Prompt(
        List.of(
            new SystemMessage(legalSystemPrompt),
            new UserMessage("What are the key termination clauses and associated penalties?")
        ),
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
                .build())
            .maxTokens(1000)
            .build()
    )
);

// Subsequent questions reuse cached document - 90% cost savings
ChatResponse obligationAnalysis = chatModel.call(
    new Prompt(
        List.of(
            new SystemMessage(legalSystemPrompt), // Same content - cache hit
            new UserMessage("List all financial obligations and payment schedules.")
        ),
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
                .build())
            .maxTokens(1000)
            .build()
    )
);
```

#### 批量代码审查（Batch Code Review）

使用一致的审查标准处理多个代码文件，同时缓存审查指南：

> [!quote]- 英文原文
> Process multiple code files with consistent review criteria while caching the review guidelines:

```java
// Define comprehensive code review guidelines
String reviewGuidelines = """
    You are a senior software engineer conducting code reviews. Apply these criteria:
    - Security vulnerabilities and best practices
    - Performance optimizations and memory usage
    - Code maintainability and readability
    - Testing coverage and edge cases
    - Design patterns and architecture compliance
    """;

List<String> codeFiles = Arrays.asList(
    "UserService.java", "PaymentController.java", "SecurityConfig.java"
);

List<String> reviews = new ArrayList<>();

for (String filename : codeFiles) {
    String sourceCode = loadSourceFile(filename);

    ChatResponse review = chatModel.call(
        new Prompt(
            List.of(
                new SystemMessage(reviewGuidelines), // Cached across all reviews
                new UserMessage("Review this " + filename + " code:\n\n" + sourceCode)
            ),
            BedrockChatOptions.builder()
                .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
                .cacheOptions(BedrockCacheOptions.builder()
                    .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
                    .build())
                .maxTokens(800)
                .build()
        )
    );

    reviews.add(review.getResult().getOutput().getText());
}

// Guidelines cached after first request, subsequent reviews are faster and cheaper
```

#### 基于知识库的客户支持（Customer Support with Knowledge Base）

创建一个客户支持系统，缓存你的产品知识库，以提供一致、准确的回答：

> [!quote]- 英文原文
> Create a customer support system that caches your product knowledge base for consistent, accurate responses:

```java
// Load comprehensive product knowledge
String knowledgeBase = """
    PRODUCT DOCUMENTATION:
    - API endpoints and authentication methods
    - Common troubleshooting procedures
    - Billing and subscription details
    - Integration guides and examples
    - Known issues and workarounds
    """ + loadProductDocs(); // ~2500 tokens

@Service
public class CustomerSupportService {

    public String handleCustomerQuery(String customerQuery, String customerId) {
        ChatResponse response = chatModel.call(
            new Prompt(
                List.of(
                    new SystemMessage("You are a helpful customer support agent. " +
                        "Use this knowledge base to provide accurate solutions: " + knowledgeBase),
                    new UserMessage("Customer " + customerId + " asks: " + customerQuery)
                ),
                BedrockChatOptions.builder()
                    .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
                    .cacheOptions(BedrockCacheOptions.builder()
                        .strategy(BedrockCacheStrategy.SYSTEM_ONLY)
                        .build())
                    .maxTokens(600)
                    .build()
            )
        );

        return response.getResult().getOutput().getText();
    }
}

// Knowledge base is cached across all customer queries
// Multiple support agents can benefit from the same cached content
```

#### 多租户 SaaS 应用（Multi-Tenant SaaS Application）

在多个租户之间缓存共享的工具定义，同时为每个租户定制系统提示词：

> [!quote]- 英文原文
> Cache shared tool definitions across different tenants while customizing system prompts per tenant:

```java
// Shared tool definitions (cached once, used across all tenants)
List<FunctionToolCallback> sharedTools = createLargeToolRegistry(); // ~2000 tokens

// Tenant-specific configuration
@Service
public class MultiTenantAIService {

    public String processRequest(String tenantId, String userQuery) {
        // Load tenant-specific system prompt (changes per tenant)
        String tenantPrompt = loadTenantSystemPrompt(tenantId);

        ChatResponse response = chatModel.call(
            new Prompt(
                List.of(
                    new SystemMessage(tenantPrompt), // Tenant-specific, not cached
                    new UserMessage(userQuery)
                ),
                BedrockChatOptions.builder()
                    .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
                    .cacheOptions(BedrockCacheOptions.builder()
                        .strategy(BedrockCacheStrategy.TOOLS_ONLY)
                        .build())
                    .toolCallbacks(sharedTools) // Shared tools - cached
                    .maxTokens(500)
                    .build()
            )
        );

        return response.getResult().getOutput().getText();
    }
}

// Tools cached once, each tenant gets customized system prompt
```

### 最佳实践（Best Practices）

1. **选择正确的策略**：

   - 对可复用的系统提示词和指令使用 `SYSTEM_ONLY`（适用于所有模型）

   - 当工具体量大且稳定，但系统提示词动态变化时使用 `TOOLS_ONLY`（仅限 Claude）

   - 当系统消息和工具都体量大且稳定时使用 `SYSTEM_AND_TOOLS`（仅限 Claude）

   - 对多轮对话，结合 ChatClient 记忆使用 `CONVERSATION_HISTORY`

   - 使用 `NONE` 显式禁用缓存

2. **满足 Token 要求**：重点关注缓存满足最低 token 要求的内容（大多数模型为 1024+ token）。

3. **复用完全相同的内容**：提示词内容完全匹配时缓存效果最好。即使是很小的改动也需要新的缓存条目。

4. **监控 Token 用量**：使用元数据指标跟踪缓存效果：

   ```
   Integer cacheWrite = (Integer) response.getMetadata().getMetadata().get("cacheWriteInputTokens");
   Integer cacheRead = (Integer) response.getMetadata().getMetadata().get("cacheReadInputTokens");
   if (cacheRead != null && cacheRead > 0) {
       System.out.println("Cache hit: " + cacheRead + " tokens saved");
   }
   ```

5. **策略化放置缓存**：实现会根据你选择的策略自动将缓存断点放在最优位置，确保符合 AWS Bedrock 的 4 个断点上限。

6. **缓存生存期**：AWS Bedrock 缓存默认为 5 分钟 TTL（生存时间），但也支持 1 小时的 TTL。每次访问缓存都会重置计时器。可以通过 `BedrockCacheOptions` 上的 `BedrockCacheTtl` 或 `spring.ai.bedrock.converse.chat.cache-options.ttl` 属性进行配置。

7. **模型兼容性**：注意模型特定的限制：

   - **Claude 模型**：支持所有缓存策略

   - **Amazon Nova 模型**：仅支持 `SYSTEM_ONLY` 和 `CONVERSATION_HISTORY`（不支持工具缓存）

8. **工具的稳定性**：使用 `TOOLS_ONLY`、`SYSTEM_AND_TOOLS` 或 `CONVERSATION_HISTORY` 策略时，请确保工具保持稳定。更改工具定义会因级联失效而使所有下游缓存断点失效。

> [!quote]- 英文原文
> 1. **Choose the Right Strategy**:
>
>    - Use `SYSTEM_ONLY` for reusable system prompts and instructions (works with all models)
>
>    - Use `TOOLS_ONLY` when you have large stable tools but dynamic system prompts (Claude only)
>
>    - Use `SYSTEM_AND_TOOLS` when both system and tools are large and stable (Claude only)
>
>    - Use `CONVERSATION_HISTORY` with ChatClient memory for multi-turn conversations
>
>    - Use `NONE` to explicitly disable caching
>
> 2. **Meet Token Requirements**: Focus on caching content that meets the minimum token requirements (1024+ tokens for most models).
>
> 3. **Reuse Identical Content**: Caching works best with exact matches of prompt content. Even small changes will require a new cache entry.
>
> 4. **Monitor Token Usage**: Track cache effectiveness using the metadata metrics:
>
> 5. **Strategic Cache Placement**: The implementation automatically places cache breakpoints at optimal locations based on your chosen strategy, ensuring compliance with AWS Bedrock’s 4-breakpoint limit.
>
> 6. **Cache Lifetime**: AWS Bedrock caches have a default 5-minute TTL (Time To Live), but they also support a 1-hour TTL duration. Each cache access resets the timer. This can be configured using `BedrockCacheTtl` on `BedrockCacheOptions` or via the `spring.ai.bedrock.converse.chat.cache-options.ttl` property.
>
> 7. **Model Compatibility**: Be aware of model-specific limitations:
>
>    - **Claude models**: Support all caching strategies
>
>    - **Amazon Nova models**: Only support `SYSTEM_ONLY` and `CONVERSATION_HISTORY` (tool caching not supported)
>
> 8. **Tool Stability**: When using `TOOLS_ONLY`, `SYSTEM_AND_TOOLS`, or `CONVERSATION_HISTORY` strategies, ensure tools remain stable. Changing tool definitions will invalidate all downstream cache breakpoints due to cascade invalidation.

### 缓存失效与级联行为（Cache Invalidation and Cascade Behavior）

AWS Bedrock 采用带级联失效的分层缓存模型：

> [!quote]- 英文原文
> AWS Bedrock follows a hierarchical cache model with cascade invalidation:

**缓存层次结构**：`Tools → System → Messages`

> [!quote]- 英文原文
> **Cache Hierarchy**: `Tools → System → Messages`

每一层的变化都会使该层及其后所有层失效：

| 变化内容 | Tools 缓存 | System 缓存 | Messages 缓存 |
| --- | --- | --- | --- |
| Tools | ❌ 无效 | ❌ 无效 | ❌ 无效 |
| System | ✅ 有效 | ❌ 无效 | ❌ 无效 |
| Messages | ✅ 有效 | ✅ 有效 | ❌ 无效 |

> [!quote]- 英文原文
> Changes at each level invalidate that level and all subsequent levels:
>
> | What Changes | Tools Cache | System Cache | Messages Cache |
> | --- | --- | --- | --- |
> | Tools | ❌ Invalid | ❌ Invalid | ❌ Invalid |
> | System | ✅ Valid | ❌ Invalid | ❌ Invalid |
> | Messages | ✅ Valid | ✅ Valid | ❌ Invalid |

**使用 `SYSTEM_AND_TOOLS` 策略的示例**：

> [!quote]- 英文原文
> **Example with `SYSTEM_AND_TOOLS` strategy**:

```java
// Request 1: Cache both tools and system
ChatResponse r1 = chatModel.call(
    new Prompt(
        List.of(new SystemMessage("System prompt"), new UserMessage("Question")),
        BedrockChatOptions.builder()
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_AND_TOOLS)
                .build())
            .toolCallbacks(tools)
            .build()
    )
);
// Result: Both caches created

// Request 2: Change only system prompt (tools same)
ChatResponse r2 = chatModel.call(
    new Prompt(
        List.of(new SystemMessage("DIFFERENT system prompt"), new UserMessage("Question")),
        BedrockChatOptions.builder()
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_AND_TOOLS)
                .build())
            .toolCallbacks(tools) // SAME tools
            .build()
    )
);
// Result: Tools cache HIT (reused), system cache MISS (recreated)

// Request 3: Change tools (system same as Request 2)
ChatResponse r3 = chatModel.call(
    new Prompt(
        List.of(new SystemMessage("DIFFERENT system prompt"), new UserMessage("Question")),
        BedrockChatOptions.builder()
            .cacheOptions(BedrockCacheOptions.builder()
                .strategy(BedrockCacheStrategy.SYSTEM_AND_TOOLS)
                .build())
            .toolCallbacks(newTools) // DIFFERENT tools
            .build()
    )
);
// Result: BOTH caches MISS (tools change invalidates everything downstream)
```

### 实现细节（Implementation Details）

Spring AI 中的提示词缓存实现遵循以下关键设计原则：

1. **策略化放置缓存**：根据所选策略自动将缓存断点放在最优位置，确保符合 AWS Bedrock 的 4 个断点上限。

2. **提供方可移植性**：缓存配置通过 `BedrockChatOptions` 而不是各条消息完成，在切换不同 AI 提供方时保持兼容性。

3. **线程安全**：缓存断点跟踪使用线程安全机制实现，以正确处理并发请求。

4. **UNION 类型模式**：AWS SDK 使用 UNION 类型，缓存点作为单独的块而不是属性添加。这与直接调用 API 的方式不同，但可确保类型安全和 API 合规性。

5. **增量缓存**：`CONVERSATION_HISTORY` 策略在最后一条用户消息上放置缓存断点，使每个对话轮次都能基于之前已缓存的前缀进行增量缓存。

> [!quote]- 英文原文
> The prompt caching implementation in Spring AI follows these key design principles:
>
> 1. **Strategic Cache Placement**: Cache breakpoints are automatically placed at optimal locations based on the chosen strategy, ensuring compliance with AWS Bedrock’s 4-breakpoint limit.
>
> 2. **Provider Portability**: Cache configuration is done through `BedrockChatOptions` rather than individual messages, preserving compatibility when switching between different AI providers.
>
> 3. **Thread Safety**: The cache breakpoint tracking is implemented with thread-safe mechanisms to handle concurrent requests correctly.
>
> 4. **UNION Type Pattern**: AWS SDK uses UNION types where cache points are added as separate blocks rather than properties. This is different from direct API approaches but ensures type safety and API compliance.
>
> 5. **Incremental Caching**: The `CONVERSATION_HISTORY` strategy places cache breakpoints on the last user message, enabling incremental caching where each conversation turn builds on the previous cached prefix.

### 成本考量（Cost Considerations）

AWS Bedrock 提示词缓存定价（近似值，因模型而异）：

- **缓存写入**：比基本输入 token 贵约 25%

- **缓存读取**：便宜约 90%（仅为基本输入 token 价格的 10%）

- **盈亏平衡点**：只需 1 次缓存读取，你就已经省钱了

> [!quote]- 英文原文
> AWS Bedrock pricing for prompt caching (approximate, varies by model):
>
> - **Cache writes**: ~25% more expensive than base input tokens
>
> - **Cache reads**: ~90% cheaper (only 10% of base input token price)
>
> - **Break-even point**: After just 1 cache read, you’ve saved money

**成本计算示例**：

> [!quote]- 英文原文
> **Example cost calculation**:

```java
// System prompt: 2000 tokens
// User question: 50 tokens

// Without caching (5 requests):
// Cost: 5 × (2000 + 50) = 10,250 tokens at base rate

// With caching (5 requests):
// Request 1: 2000 tokens × 1.25 (cache write) + 50 = 2,550 tokens
// Requests 2-5: 4 × (2000 × 0.10 (cache read) + 50) = 4 × 250 = 1,000 tokens
// Total: 2,550 + 1,000 = 3,550 tokens equivalent

// Savings: (10,250 - 3,550) / 10,250 = 65% cost reduction
```

## 护栏（Guardrails）

[Amazon Bedrock Guardrails](https://docs.aws.amazon.com/bedrock/latest/userguide/guardrails.html) 会根据护栏策略检查模型的输入和输出，例如被拒绝的主题、内容过滤器和敏感信息过滤器。要应用护栏，请同时设置其 ID（或 ARN）和版本，可以使用 `spring.ai.bedrock.converse.chat.guardrail-*` 属性或 `BedrockChatOptions`：

> [!quote]- 英文原文
> [Amazon Bedrock Guardrails](https://docs.aws.amazon.com/bedrock/latest/userguide/guardrails.html) check the input and the output of the model against the policies of a guardrail, such as denied topics, content filters and sensitive information filters. To apply a guardrail, set both its ID (or ARN) and its version, with the `spring.ai.bedrock.converse.chat.guardrail-*` properties or with `BedrockChatOptions`:

```java
var options = BedrockChatOptions.builder()
        .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
        .guardrailId("gr-abc123")
        .guardrailVersion("1")
        .guardrailTrace(GuardrailTrace.ENABLED)
        .build();

ChatResponse response = chatModel.call(new Prompt("Which stocks should I buy?", options));
```

仅当护栏的 ID 和版本都设置时，护栏才会应用于调用和流式响应。`guardrailStreamProcessingMode` 仅适用于流式响应。传入 `Prompt` 的选项会替换模型的默认选项，因此，除非提示词选项也设置了护栏，否则通过属性配置的护栏不会应用于此类调用。

> [!quote]- 英文原文
> A guardrail is applied only when both the ID and the version are set, to calls as well as to streamed responses. `guardrailStreamProcessingMode` applies only to streamed responses. Options passed in a `Prompt` replace the default options of the model, so a guardrail configured with properties is not applied to such a call unless the prompt options also set it.

当护栏介入时，生成的结束原因是 `guardrail_intervened`，属于 `FILTERED` 结束原因类别，文本则是护栏中配置的阻止消息。此时 `ChatClient.entity(…)` 会抛出 `ContentFilteredException`，而不是因转换被阻止的消息而失败。

> [!quote]- 英文原文
> When the guardrail intervenes, the finish reason of the generation is `guardrail_intervened`, in the `FILTERED` finish reason category, and the text is the blocked message configured in the guardrail. `ChatClient.entity(…​)` then throws a `ContentFilteredException` instead of failing to convert the blocked message.

启用追踪后，响应元数据会在 `bedrock.guardrailTrace` 键（`ConverseApiUtils.GUARDRAIL_TRACE_METADATA_KEY`）下保存护栏的追踪信息，即 `GuardrailTraceAssessment`。对于流式响应，追踪信息位于最后一个响应的元数据中。

> [!quote]- 英文原文
> When the trace is enabled, the response metadata holds the trace of the guardrail, a `GuardrailTraceAssessment`, under the `bedrock.guardrailTrace` key (`ConverseApiUtils.GUARDRAIL_TRACE_METADATA_KEY`). For a streamed response, the trace is in the metadata of the last response.

```java
GuardrailTraceAssessment trace = response.getMetadata().get(ConverseApiUtils.GUARDRAIL_TRACE_METADATA_KEY);
```

## 推理（Reasoning）

启用扩展思考时，一个响应是单个 `Generation`，其消息为每个 Converse 内容块保存一个 `MessagePart`，顺序与 Bedrock 返回它们的顺序一致：通常是一个 `ReasoningPart`，然后是一个 `TextPart` 以及任意 `ToolCallPart`。因此，`getResult()` 会一并返回推理、文本和工具调用。

> [!quote]- 英文原文
> When extended thinking is enabled, a response is a single `Generation` whose message holds one `MessagePart` per Converse content block, in the order Bedrock returned them: typically a `ReasoningPart`, then a `TextPart` and any `ToolCallPart`s. `getResult()` therefore returns the reasoning, the text and the tool calls together.

```java
var options = BedrockChatOptions.builder()
    .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
    .maxTokens(4096)
    .requestParameters(Map.of("thinking", Map.of("type", "enabled", "budget_tokens", 1024)))
    .build();

ChatResponse response = chatModel.call(new Prompt("Which number is larger: 9.11 or 9.8?", options));
AssistantMessage message = response.getResult().getOutput();

for (ReasoningPart reasoning : message.getReasoning()) {
    if (reasoning.text() != null) {
        // Redacted reasoning has no text, only the opaque payload to replay
        System.out.println("Reasoning: " + reasoning.text());
    }
}
System.out.println("Answer: " + message.getText());
```

| 部件 | 负载 | 描述 |
| --- | --- | --- |
| **`ReasoningPart`** | `OpaquePayload("bedrock", "signature", …)` | `text()` 中带签名的推理。负载就是签名，必须原样回放。 |
| **`ReasoningPart`（已隐去）** | `OpaquePayload("bedrock", "redacted_content", …)` | Bedrock 隐去的推理，由 `ConverseApiUtils.PAYLOAD_REDACTED_CONTENT` 负载类型标识。`text()` 为 `null`，负载数据是经 Base64 编码的已隐去内容。 |
| **`ReasoningPart`（无签名）** | *（无）* | 没有签名的推理，例如 OpenAI gpt-oss 模型返回的内容。回放给 Bedrock 时也不带签名。 |
| **`TextPart`** | *（无）* | 回答文本，也可以通过 `getText()` 合并获取。 |
| **`ToolCallPart`** | *（无）* | 工具调用，也可以通过 `getToolCalls()` 获取。 |

> [!quote]- 英文原文
> | Part | Payload | Description |
> | --- | --- | --- |
> | **`ReasoningPart`** | `OpaquePayload("bedrock", "signature", …​)` | Signed reasoning in `text()`. The payload is the signature, which must be replayed unchanged. |
> | **`ReasoningPart` (redacted)** | `OpaquePayload("bedrock", "redacted_content", …​)` | Reasoning Bedrock withheld, identified by the `ConverseApiUtils.PAYLOAD_REDACTED_CONTENT` payload kind. `text()` is `null` and the payload data is the Base64 encoded redacted content. |
> | **`ReasoningPart` (unsigned)** | *(none)* | Reasoning returned without a signature, for example by the OpenAI gpt-oss models. It is replayed to Bedrock without a signature. |
> | **`TextPart`** | *(none)* | The answer text, also available joined through `getText()`. |
> | **`ToolCallPart`** | *(none)* | A tool call, also available through `getToolCalls()`. |

提供方和负载类型可通过 `ConverseApiUtils` 的 `BEDROCK_PROVIDER`、`PAYLOAD_SIGNATURE` 和 `PAYLOAD_REDACTED_CONTENT` 常量获取。Bedrock 返回的每个推理部件还携带设置为 `bedrock` 的 `provider` 属性（`MessagePart.PROVIDER_ATTRIBUTE`），没有负载的无签名推理正是通过该属性被识别为 Bedrock 自身的输出。其他内容块类型（例如引用）尚未映射为部件。

> [!quote]- 英文原文
> The provider and payload kinds are available as the `BEDROCK_PROVIDER`, `PAYLOAD_SIGNATURE` and `PAYLOAD_REDACTED_CONTENT` constants of `ConverseApiUtils`. Every reasoning part Bedrock returned also carries the `provider` attribute (`MessagePart.PROVIDER_ATTRIBUTE`) set to `bedrock`, which is how unsigned reasoning, having no payload, is recognized as Bedrock’s own. Other content block types, such as citations, are not mapped to parts yet.

流式模式完全支持推理。每个增量数据块都携带一个部件，并标记它所属的内容块索引（参见 `StreamingParts`）：推理增量以局部 `ReasoningPart` 到达，文本增量以局部 `TextPart` 到达。签名在其块完成时以文本为空、带负载的局部 `ReasoningPart` 到达，而隐去的推理则作为一个完整的 `ReasoningPart` 到达。工具使用在其块开始时被宣布，随后是其各个输入增量，即不构成工具调用的局部 `ToolCallPart`（参见[[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|流式工具调用参数]]）。响应的最后一个数据块携带完整的工具调用，以及任何其块从未完成的推理。`MessageAggregator`（由 `ChatClient` 和 advisor 使用）根据这些数据块重建有序的部件，因此聚合后的消息与非流式响应具有相同的形态。

> [!quote]- 英文原文
> Reasoning is fully supported in streaming mode. Every delta chunk carries one part stamped with the content block index it belongs to (see `StreamingParts`): reasoning deltas arrive as partial `ReasoningPart`s and text deltas as partial `TextPart`s. The signature arrives as a partial `ReasoningPart` with an empty text and the payload once its block is done, and redacted reasoning as one complete `ReasoningPart`. A tool use is announced when its block starts and each of its input deltas follows, as partial `ToolCallPart`s that are not tool calls (see [[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|Streaming Tool Call Arguments]]). The final chunk of the response carries the complete tool calls, along with any reasoning whose block never finished. `MessageAggregator` (used by `ChatClient` and the advisors) rebuilds the ordered parts from these chunks, so the aggregated message has the same shape as a non-streaming response.

## 工具调用（Tool Calling）

`BedrockProxyChatModel` 支持工具调用。模型可以请求执行工具，但不会自行运行工具——Spring AI 负责执行。

> [!quote]- 英文原文
> `BedrockProxyChatModel` supports tool calling. The model can request tool execution but does not run tools itself — Spring AI handles execution.

对于大多数应用，请使用 `ChatClient` 并配合自动注册的 `ToolCallingAdvisor`——参见[[Tool Calling|工具调用]]。如果你需要自己驱动循环的低层控制（例如将工具调用与提示词缓存结合使用），请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor` — see [[Tool Calling]]. For low-level control where you drive the loop yourself (for example, when combining tool calling with prompt caching), see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

### 带工具调用的推理（Reasoning with Tool Calls）

启用扩展思考且模型决定调用工具时，该响应中有签名的推理部件会自动保留，并在后续请求中与工具结果一同回放。Amazon Bedrock 要求这些推理块必须在回放中存在——省略它们会导致 API 错误。助手消息按部件顺序回放，因此带签名的推理位于它所引出的工具调用之前。

> [!quote]- 英文原文
> When extended thinking is enabled and the model decides to call a tool, the signed reasoning parts from that response are automatically preserved and replayed in the follow-up request alongside the tool results. Amazon Bedrock requires those reasoning blocks to be present in the replay — omitting them causes an API error. An assistant message is replayed in part order, so the signed reasoning stays in front of the tool call it led to.

无需特殊配置。无论使用自动管理的工具循环（带 `ToolCallingAdvisor` 的 `ChatClient`），还是通过 `ToolCallingManager` 手动驱动循环，Spring AI 都会透明地处理回放，在同步和流式模式下均如此。任何持有 Bedrock 推理部件的 `AssistantMessage` 都能正确回放，包括从保留消息部件的聊天记忆恢复的消息。其他提供方生成的推理不会回放，因为 Bedrock 会拒绝它无法验证的推理。无签名推理只有在其 `provider` 属性表明它由 Bedrock 生成时才会回放，因此，如果存储或重建对话历史时没有保留部件属性，它就会丢失。

> [!quote]- 英文原文
> No special configuration is needed. Spring AI handles the replay transparently whether you use the auto-managed tool loop (`ChatClient` with `ToolCallingAdvisor`) or drive the loop manually via `ToolCallingManager`, in both synchronous and streaming mode. Any `AssistantMessage` holding Bedrock reasoning parts replays correctly, including one restored from a chat memory that preserves message parts. Reasoning produced by another provider is not replayed, because Bedrock rejects reasoning it cannot verify. Unsigned reasoning is replayed only when its `provider` attribute says Bedrock produced it, so it is lost when the conversation history is stored or rebuilt without part attributes.

## 结构化输出（Structured Output）

AWS Bedrock 通过 JSON Schema 支持原生结构化输出，确保模型生成严格符合你指定结构的响应。此功能适用于[受支持的模型](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html)，包括 Anthropic Claude 和 Amazon Nova。

> [!quote]- 英文原文
> AWS Bedrock supports native structured outputs through JSON Schema, ensuring the model generates responses that strictly conform to your specified structure. This feature is available for [supported models](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html) including Anthropic Claude and Amazon Nova.

### 结合原生结构化输出使用 ChatClient（Using ChatClient with Native Structured Output）

使用结构化输出最简单的方式是借助 `ChatClient` 高层 API 和 `ENABLE_NATIVE_STRUCTURED_OUTPUT` advisor：

> [!quote]- 英文原文
> The simplest way to use structured output is with the `ChatClient` high-level API and the `ENABLE_NATIVE_STRUCTURED_OUTPUT` advisor:

```java
record ActorsFilms(String actor, List<String> movies) {}

ActorsFilms actorsFilms = ChatClient.create(chatModel).prompt()
    .options(ToolCallingChatOptions.builder()
        .model("us.anthropic.claude-haiku-4-5-20251001-v1:0"))
    .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
    .user("Generate the filmography for a random actor.")
    .call()
    .entity(ActorsFilms.class);
```

此方法会自动：

- 根据你的 Java 类生成 JSON schema

- 通过 AWS Bedrock `OutputConfig` API 在 `BedrockChatOptions` 上设置 `outputSchema`

- 将 JSON 响应解析为你指定的类型

> [!quote]- 英文原文
> This approach automatically:
>
> - Generates a JSON schema from your Java class
>
> - Sets the `outputSchema` on `BedrockChatOptions` via the AWS Bedrock `OutputConfig` API
>
> - Parses the JSON response into your specified type

### 直接使用 outputSchema（Using outputSchema Directly）

如需更多控制，可以直接在 `BedrockChatOptions` 上设置 JSON schema：

> [!quote]- 英文原文
> For more control, you can set the JSON schema directly on `BedrockChatOptions`:

```java
String jsonSchema = """
        {
            "type": "object",
            "properties": {
                "actor": { "type": "string" },
                "movies": {
                    "type": "array",
                    "items": { "type": "string" }
                }
            },
            "required": ["actor", "movies"],
            "additionalProperties": false
        }
        """;

ChatResponse response = chatModel.call(
    new Prompt("Generate the filmography for a random actor.",
        BedrockChatOptions.builder()
            .model("us.anthropic.claude-haiku-4-5-20251001-v1:0")
            .outputSchema(jsonSchema)
            .build()));

String content = response.getResult().getOutput().getText();
```

> [!note] 说明
> AWS Bedrock 结构化输出在构造 `OutputConfig` 时，内部使用固定的 schema 名称 `response_schema`。该 schema JSON 会直接传给 AWS SDK 的 `JsonSchemaDefinition`。

> [!quote]- 英文原文
> AWS Bedrock structured output uses a fixed schema name `response_schema` internally when constructing the `OutputConfig`. The schema JSON is passed directly to the AWS SDK’s `JsonSchemaDefinition`.

有关更多信息，请参阅[[Structured Output|结构化输出]]文档。

> [!quote]- 英文原文
> For more information, see the [[Structured Output]] documentation.

## 多模态（Multimodal）

多模态指模型同时理解和处理来自多种来源的信息的能力，这些来源包括文本、图像、视频、pdf、doc、html、md 以及更多数据格式。

> [!quote]- 英文原文
> Multimodality refers to a model’s ability to simultaneously understand and process information from various sources, including text, images, video, pdf, doc, html, md and more data formats.

Bedrock Converse API 支持多模态输入，包括文本和图像输入，并能根据组合后的输入生成文本响应。

> [!quote]- 英文原文
> The Bedrock Converse API supports multimodal inputs, including text and image inputs, and can generate a text response based on the combined input.

你需要一个支持多模态输入的模型，例如 Anthropic Claude 或 Amazon Nova 模型。

> [!quote]- 英文原文
> You need a model that supports multimodal inputs, such as the Anthropic Claude or Amazon Nova models.

### 图像（Images）

对于支持视觉多模态的[模型](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html)，例如 Amazon Nova、Anthropic Claude、Llama 3.2，Amazon Bedrock 的 Converse API 允许你在负载中包含多张图像。这些模型可以分析传入的图像并回答问题、对图像进行分类，还可以根据提供的指令总结图像内容。

> [!quote]- 英文原文
> For [models](https://docs.aws.amazon.com/bedrock/latest/userguide/conversation-inference-supported-models-features.html) that support vision multimodality, such as Amazon Nova, Anthropic Claude, Llama 3.2, the Bedrock Converse API Amazon allows you to include multiple images in the payload. Those models can analyze the passed images and answer questions, classify an image, as well as summarize images based on provided instructions.

目前，Bedrock Converse 支持 `image/jpeg`、`image/png`、`image/gif` 和 `image/webp` MIME 类型的 `base64` 编码图像。

> [!quote]- 英文原文
> Currently, Bedrock Converse supports the `base64` encoded images of `image/jpeg`, `image/png`, `image/gif` and `image/webp` mime types.

Spring AI 的 `Message` 接口通过引入 `Media` 类型来支持多模态 AI 模型。它使用 Spring 的 `org.springframework.util.MimeType` 和 `java.lang.Object` 保存消息中的媒体附件数据及其信息，其中 `Object` 表示原始媒体数据。

> [!quote]- 英文原文
> Spring AI’s `Message` interface supports multimodal AI models by introducing the `Media` type. It contains data and information about media attachments in messages, using Spring’s `org.springframework.util.MimeType` and a `java.lang.Object` for the raw media data.

一条 `UserMessage` 的各个部件按顺序发送，每个部件对应一个内容块。通过 `text(…)` 和 `media(…)` 构建的消息会先发送文本，再发送媒体。若要将媒体放在文本之前或文本之间（Amazon Nova 建议将媒体放在指令之前），请使用部件构建消息：

> [!quote]- 英文原文
> The parts of a `UserMessage` are sent in their order, one content block each. A message built with `text(…​)` and `media(…​)` sends its text before its media. To place media before or between text (Amazon Nova recommends placing media before the instructions), build the message from parts:

```java
var userMessage = UserMessage.builder()
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, imageResource)))
    .part(TextPart.of("Explain what do you see on this picture?"))
    .build();
```

空白文本部件不会被发送，因为 Converse API 会拒绝空文本块。

> [!quote]- 英文原文
> Blank text parts are not sent, because the Converse API rejects empty text blocks.

下面是一个简单的代码示例，演示了将用户文本与图像组合使用。

> [!quote]- 英文原文
> Below is a simple code example, demonstrating the combination of user text with an image.

**MediaPart**

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see on this picture?"))
    .part(MediaPart.of(new Media(Media.Format.IMAGE_PNG, new ClassPathResource("/test.png"))))
    .build();

String response = ChatClient.create(chatModel)
    .prompt()
    .messages(userMessage)
    .call()
    .content();

logger.info(response);
```

**media(…​)**

```java
String response = ChatClient.create(chatModel)
    .prompt()
    .user(u -> u.text("Explain what do you see on this picture?")
        .media(Media.Format.IMAGE_PNG, new ClassPathResource("/test.png")))
    .call()
    .content();

logger.info(response);
```

它接受 `test.png` 图像作为输入：

> [!quote]- 英文原文
> It takes as an input the `test.png` image:

![多模态测试图像](<assets/Converse (Chat) 01.png>)

*图 1 — 多模态测试图像（Multimodal Test Image）*

以及文本消息 "Explain what do you see on this picture?"，并生成类似下面的响应：

> [!quote]- 英文原文
> along with the text message "Explain what do you see on this picture?", and generates a response something like:

```
The image shows a close-up view of a wire fruit basket containing several pieces of fruit.
...
```

### 视频（Video）

[Amazon Nova 模型](https://docs.aws.amazon.com/nova/latest/userguide/modalities-video.html)允许你在负载中包含单个视频，视频可以以 base64 格式提供，也可以通过 Amazon S3 URI 提供。

> [!quote]- 英文原文
> The [Amazon Nova models](https://docs.aws.amazon.com/nova/latest/userguide/modalities-video.html) allow you to include a single video in the payload, which can be provided either in base64 format or through an Amazon S3 URI.

目前，Bedrock Nova 支持 `video/x-matroska`、`video/quicktime`、`video/mp4`、`video/webm`、`video/x-flv`、`video/mpeg`、`video/x-ms-wmv` 和 `video/3gpp` MIME 类型的视频。

> [!quote]- 英文原文
> Currently, Bedrock Nova supports the videos of `video/x-matroska`, `video/quicktime`, `video/mp4`, `video/webm`, `video/x-flv`, `video/mpeg`, `video/x-ms-wmv` and `video/3gpp` mime types.

Spring AI 的 `Message` 接口通过引入 `Media` 类型来支持多模态 AI 模型。它使用 Spring 的 `org.springframework.util.MimeType` 和 `java.lang.Object` 保存消息中的媒体附件数据及其信息，其中 `Object` 表示原始媒体数据。

> [!quote]- 英文原文
> Spring AI’s `Message` interface supports multimodal AI models by introducing the `Media` type. It contains data and information about media attachments in messages, using Spring’s `org.springframework.util.MimeType` and a `java.lang.Object` for the raw media data.

下面是一个简单的代码示例，演示了将用户文本与视频组合使用。

> [!quote]- 英文原文
> Below is a simple code example, demonstrating the combination of user text with a video.

**MediaPart**

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see in this video?"))
    .part(MediaPart.of(new Media(Media.Format.VIDEO_MP4, new ClassPathResource("/test.video.mp4"))))
    .build();

String response = ChatClient.create(chatModel)
    .prompt()
    .messages(userMessage)
    .call()
    .content();

logger.info(response);
```

**media(…​)**

```java
String response = ChatClient.create(chatModel)
    .prompt()
    .user(u -> u.text("Explain what do you see in this video?")
        .media(Media.Format.VIDEO_MP4, new ClassPathResource("/test.video.mp4")))
    .call()
    .content();

logger.info(response);
```

它接受 `test.video.mp4` 图像作为输入：

> [!quote]- 英文原文
> It takes as an input the `test.video.mp4` image:

![多模态测试视频](<assets/Converse (Chat) 02.jpeg>)

*图 2 — 多模态测试视频（Multimodal Test Video）*

以及文本消息 "Explain what do you see in this video?"，并生成类似下面的响应：

> [!quote]- 英文原文
> along with the text message "Explain what do you see in this video?", and generates a response something like:

```
The video shows a group of baby chickens, also known as chicks, huddled together on a surface
...
```

### 文档（Documents）

对于某些模型，Bedrock 允许通过 Converse API 的文档支持在负载中包含文档，文档可以以字节提供。文档支持有两种不同的变体，如下所述：

- **文本文档类型**（txt、csv、html、md 等），重点在于文本理解。这些用例包括基于文档的文本元素回答问题。

- **媒体文档类型**（pdf、docx、xlsx），重点在于基于视觉的理解来回答问题。这些用例包括根据图表、图形等回答问题。

> [!quote]- 英文原文
> For some models, Bedrock allows you to include documents in the payload through Converse API document support, which can be provided in bytes. The document support has two different variants as explained below:
>
> - **Text document types** (txt, csv, html, md, and so on), where the emphasis is on text understanding. These use case include answering based on textual elements of the document.
>
> - **Media document types** (pdf, docx, xlsx), where the emphasis is on vision-based understanding to answer questions. These use cases include answering questions based on charts, graphs, and so on.

目前，Anthropic 的 [PDF 支持（beta）](https://docs.anthropic.com/en/docs/build-with-claude/pdf-support)和 Amazon Bedrock Nova 模型支持文档多模态。

> [!quote]- 英文原文
> Currently the Anthropic [PDF support (beta)](https://docs.anthropic.com/en/docs/build-with-claude/pdf-support) and Amazon Bedrock Nova models support document multimodality.

下面是一个简单的代码示例，演示了将用户文本与媒体文档组合使用。

> [!quote]- 英文原文
> Below is a simple code example, demonstrating the combination of user text with a media document.

**MediaPart**

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("You are a very professional document summarization specialist. Please summarize the given document."))
    .part(MediaPart.of(new Media(Media.Format.DOC_PDF, new ClassPathResource("/spring-ai-reference-overview.pdf"))))
    .build();

String response = ChatClient.create(chatModel)
    .prompt()
    .messages(userMessage)
    .call()
    .content();

logger.info(response);
```

**media(…​)**

```java
String response = ChatClient.create(chatModel)
    .prompt()
    .user(u -> u.text(
            "You are a very professional document summarization specialist. Please summarize the given document.")
        .media(Media.Format.DOC_PDF, new ClassPathResource("/spring-ai-reference-overview.pdf")))
    .call()
    .content();

logger.info(response);
```

它接受 `spring-ai-reference-overview.pdf` 文档作为输入：

> [!quote]- 英文原文
> It takes as an input the `spring-ai-reference-overview.pdf` document:

![多模态测试 PNG](<assets/Converse (Chat) 03.png>)

*图 3 — 多模态测试 PNG（Multimodal Test PNG）*

以及文本消息 "You are a very professional document summarization specialist. Please summarize the given document."，并生成类似下面的响应：

> [!quote]- 英文原文
> along with the text message "You are a very professional document summarization specialist. Please summarize the given document.", and generates a response something like:

```
**Introduction:**
- Spring AI is designed to simplify the development of applications with artificial intelligence (AI) capabilities, aiming to avoid unnecessary complexity.
...
```

### 安全注意事项（Security Considerations）

当 `Media` 内容以指向 `http`/`https` 资源的 `String` 或 `java.net.URL` 形式提供时，`BedrockProxyChatModel` 会在服务器端获取字节，然后再将其转发给 Amazon Bedrock。获取由不受信任的调用方提供的 URL（例如聊天用户粘贴的 URL）是典型的服务器端请求伪造（SSRF）风险：如果没有防护，应用服务器可能被迫访问本不应暴露的内部服务。

> [!quote]- 英文原文
> When `Media` content is supplied as a `String` or `java.net.URL` pointing to an `http`/`https` resource, `BedrockProxyChatModel` fetches the bytes server-side before forwarding them to Amazon Bedrock. Fetching a URL supplied by an untrusted caller (for example, a URL pasted by a chat user) is a classic Server-Side Request Forgery (SSRF) risk: without protection, the application server could be made to reach internal services that were never meant to be exposed.

默认情况下，`BedrockProxyChatModel` 通过 `MediaFetcher` 获取内容，该组件会阻止请求非全局可达的地址，包括回环地址、链路本地地址和私有地址范围，以及较不常见的 IPv6 唯一本地地址和 IPv4 运营商级 NAT 地址空间。

> [!quote]- 英文原文
> By default, `BedrockProxyChatModel` fetches through a `MediaFetcher` that blocks requests to addresses that are not globally reachable, including loopback, link-local, and private-use ranges, as well as less common ones such as IPv6 Unique Local Addresses and IPv4 carrier-grade NAT space.

> [!important] 重要
> 此阻止列表是纵深防御措施，不能替代将获取操作限制在已知良好主机上的做法。阻止列表只能拒绝它已经知道的地址范围，因此无法保证覆盖目前或未来所有非公网地址范围。如果你的应用接受来自不受信任用户的媒体 URL，请使用显式的主机允许列表配置 `MediaFetcher`，而不要仅依赖阻止列表。

> [!quote]- 英文原文
> This blocklist is defense-in-depth, not a substitute for restricting fetches to known-good hosts. A blocklist can only reject address ranges it already knows about, so it cannot guarantee that every current or future non-public address range is covered. If your application accepts media URLs from untrusted users, configure `MediaFetcher` with an explicit host allowlist instead of relying on the blocklist alone.

```java
MediaFetcher mediaFetcher = new MediaFetcher(Set.of("*.trusted-cdn.com", "images.example.com"));

BedrockProxyChatModel chatModel = BedrockProxyChatModel.builder()
    .bedrockRuntimeClient(runtimeClient)
    .bedrockRuntimeAsyncClient(asyncClient)
    .mediaFetcher(mediaFetcher)
    .build();
```

只有允许列表中的主机（精确匹配或 `*.suffix` 通配符）会被获取；其他所有主机都会在发起任何网络请求之前被拒绝，无论阻止列表原本是否允许它们。

> [!quote]- 英文原文
> Only hosts in the allowlist (exact matches or `*.suffix` wildcards) are fetched; every other host is rejected before any network request is made, regardless of what the blocklist would otherwise allow.

## 示例控制器（Sample Controller）

创建一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-bedrock-converse` 添加到你的依赖中。

> [!quote]- 英文原文
> Create a new Spring Boot project and add the `spring-ai-starter-model-bedrock-converse` to your dependencies.

在 `src/main/resources` 下添加一个 `application.properties` 文件：

> [!quote]- 英文原文
> Add an `application.properties` file under `src/main/resources`:

 ```properties
 spring.ai.bedrock.aws.region=eu-central-1
 spring.ai.bedrock.aws.timeout=10m
 spring.ai.bedrock.aws.access-key=${AWS_ACCESS_KEY_ID}
 spring.ai.bedrock.aws.secret-key=${AWS_SECRET_ACCESS_KEY}
 # session token is only required for temporary credentials
 spring.ai.bedrock.aws.session-token=${AWS_SESSION_TOKEN}

 spring.ai.bedrock.converse.chat.temperature=0.8
 spring.ai.bedrock.converse.chat.top-k=15
 ```

下面是使用该聊天模型的示例控制器：

> [!quote]- 英文原文
> Here’s an example controller using the chat model:

```java
@RestController
public class ChatController {

    private final ChatClient chatClient;

    @Autowired
    public ChatController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/ai/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", this.chatClient.prompt(message).call().content());
    }

    @GetMapping("/ai/generateStream")
    public Flux<String> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return this.chatClient.prompt(message).stream().content();
    }
}
```

**来源**：[Bedrock Converse API](https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/converse.html) · Spring AI 2.1.1 · 译于 2026-12-20
