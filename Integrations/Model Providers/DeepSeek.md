---
title: DeepSeek 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/deepseek.html
source_title: DeepSeek Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# DeepSeek 聊天（DeepSeek Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 DeepSeek 提供的多种 AI 语言模型。你可以与 DeepSeek 语言模型交互，并基于 DeepSeek 模型创建多语言对话助手。

> [!quote]- 英文原文
> Spring AI supports the various AI language models from DeepSeek. You can interact with DeepSeek language models and create a multilingual conversational assistant based on DeepSeek models.

## 先决条件（Prerequisites）

你需要先在 DeepSeek 创建 API 密钥，才能访问 DeepSeek 语言模型。

> [!quote]- 英文原文
> You will need to create an API key with DeepSeek to access DeepSeek language models.

在 [DeepSeek 注册页面](https://platform.deepseek.com/sign_up) 创建账户，并在 [API Keys 页面](https://platform.deepseek.com/api_keys) 生成令牌。

> [!quote]- 英文原文
> Create an account at [DeepSeek registration page](https://platform.deepseek.com/sign_up) and generate a token on the [API Keys page](https://platform.deepseek.com/api_keys).

Spring AI 项目定义了一个名为 `spring.ai.deepseek.api-key` 的配置属性，你应将其设置为从 API Keys 页面获取的 `API Key` 的值。

> [!quote]- 英文原文
> The Spring AI project defines a configuration property named `spring.ai.deepseek.api-key` that you should set to the value of the `API Key` obtained from the API Keys page.

你可以在 `application.properties` 文件中设置这个配置属性：

> [!quote]- 英文原文
> You can set this configuration property in your `application.properties` file:

```properties
spring.ai.deepseek.api-key=<your-deepseek-api-key>
```

处理 API 密钥等敏感信息时，为了增强安全性，你可以使用 Spring 表达式语言（SpEL）引用自定义环境变量：

> [!quote]- 英文原文
> For enhanced security when handling sensitive information like API keys, you can use Spring Expression Language (SpEL) to reference a custom environment variable:

 ```yaml
 # In application.yml
 spring:
   ai:
     deepseek:
       api-key: ${DEEPSEEK_API_KEY}
 ```

 ```bash
 # In your environment or .env file
 export DEEPSEEK_API_KEY=<your-deepseek-api-key>
 ```

你也可以在应用程序代码中以编程方式设置此配置：

> [!quote]- 英文原文
> You can also set this configuration programmatically in your application code:

```java
// Retrieve API key from a secure source or environment variable
String apiKey = System.getenv("DEEPSEEK_API_KEY");
```

### 添加仓库和 BOM（Add Repositories and BOM）

Spring AI 制品发布在 Spring Milestone 和 Snapshot 仓库中。有关将这些仓库添加到构建系统的说明，请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节。

> [!quote]- 英文原文
> Spring AI artifacts are published in the Spring Milestone and Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为了帮助管理依赖，Spring AI 提供了一个 BOM（bill of materials，物料清单），以确保整个项目使用一致的 Spring AI 版本。有关将 Spring AI BOM 添加到构建系统的说明，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout your entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 DeepSeek 聊天模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the DeepSeek Chat Model. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-deepseek</artifactId>
</dependency>
```

或者将其添加到 Gradle 的 `build.gradle` 文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-deepseek'
}
```

> [!tip] 提示
> 有关将 Spring AI BOM 添加到构建文件的说明，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 聊天属性（Chat Properties）

#### 重试属性（Retry Properties）

前缀 `spring.ai.retry` 用作属性前缀，可让你为 DeepSeek 聊天模型配置重试机制。

> [!quote]- 英文原文
> The prefix `spring.ai.retry` is used as the property prefix that lets you configure the retry mechanism for the DeepSeek Chat model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.retry.max-attempts` | 最大重试次数。 | 10 |
| `spring.ai.retry.backoff.initial-interval` | 指数退避策略的初始休眠时长。 | 2 秒 |
| `spring.ai.retry.backoff.multiplier` | 退避时间间隔的乘数。 | 5 |
| `spring.ai.retry.backoff.max-interval` | 最大退避时长。 | 3 分钟 |
| `spring.ai.retry.on-client-errors` | 如果为 `false`，则对 `4xx` 客户端错误码抛出 `NonTransientAiException`，且不尝试重试。 | `false` |
| `spring.ai.retry.exclude-on-http-codes` | 不应触发重试的 HTTP 状态码列表（例如，用于抛出 `NonTransientAiException`）。 | 空 |
| `spring.ai.retry.on-http-codes` | 应触发重试的 HTTP 状态码列表（例如，用于抛出 `TransientAiException`）。 | 空 |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.retry.max-attempts | Maximum number of retry attempts. | 10 |
> | spring.ai.retry.backoff.initial-interval | Initial sleep duration for the exponential backoff policy. | 2 sec. |
> | spring.ai.retry.backoff.multiplier | Backoff interval multiplier. | 5 |
> | spring.ai.retry.backoff.max-interval | Maximum backoff duration. | 3 min. |
> | spring.ai.retry.on-client-errors | If false, throws a NonTransientAiException, and does not attempt a retry for `4xx` client error codes | false |
> | spring.ai.retry.exclude-on-http-codes | List of HTTP status codes that should not trigger a retry (e.g. to throw NonTransientAiException). | empty |
> | spring.ai.retry.on-http-codes | List of HTTP status codes that should trigger a retry (e.g. to throw TransientAiException). | empty |

#### 连接属性（Connection Properties）

前缀 `spring.ai.deepseek` 用作属性前缀，可让你连接到 DeepSeek。

> [!quote]- 英文原文
> The prefix `spring.ai.deepseek` is used as the property prefix that lets you connect to DeepSeek.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.deepseek.base-url` | 要连接的 URL。 | `https://api.deepseek.com` |
| `spring.ai.deepseek.api-key` | API 密钥。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.deepseek.base-url | The URL to connect to | `https://api.deepseek.com` |
> | spring.ai.deepseek.api-key | The API Key | - |

#### 配置属性（Configuration Properties）

> [!note] 说明
> 聊天自动配置的启用和禁用现在通过前缀为 `spring.ai.model.chat` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.chat=deepseek`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.chat=none`（或任何与 `deepseek` 不匹配的值）。
>
> 进行此更改是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the chat auto-configurations are now configured via top level properties with the prefix `spring.ai.model.chat`.
>
> To enable, spring.ai.model.chat=deepseek (It is enabled by default)
>
> To disable, spring.ai.model.chat=none (or any value which doesn’t match deepseek)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.deepseek.chat` 是用于配置 DeepSeek 聊天模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.deepseek.chat` is the property prefix that lets you configure the chat model implementation for DeepSeek.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.chat` | 启用 DeepSeek 聊天模型。 | `deepseek` |
| `spring.ai.deepseek.chat.base-url` | 可选地覆盖 `spring.ai.deepseek.base-url`，以提供聊天专用的 URL。 | `https://api.deepseek.com/` |
| `spring.ai.deepseek.chat.api-key` | 可选地覆盖 `spring.ai.deepseek.api-key`，以提供聊天专用的 API 密钥。 | - |
| `spring.ai.deepseek.chat.completions-path` | 聊天补全端点的路径。 | `/chat/completions` |
| `spring.ai.deepseek.chat.beta-prefix-path` | beta 功能端点的前缀路径。 | `/beta` |
| `spring.ai.deepseek.chat.model` | 要使用的模型 ID。你可以使用 `deepseek-v4-flash`、`deepseek-v4-pro`、`deepseek-chat` 或 `deepseek-reasoner`。 | `deepseek-v4-flash` |
| `spring.ai.deepseek.chat.frequency-penalty` | 介于 -2.0 和 2.0 之间的数值。正值会根据新 token 在迄今文本中已有的频次对其进行惩罚，从而降低模型逐字重复同一行的可能性。 | `0.0f` |
| `spring.ai.deepseek.chat.max-tokens` | 聊天补全中要生成的最大 token 数。输入 token 与生成 token 的总长度受模型上下文长度限制。 | - |
| `spring.ai.deepseek.chat.presence-penalty` | 介于 -2.0 和 2.0 之间的数值。正值会根据新 token 是否已经在迄今文本中出现过来对其进行惩罚，从而提高模型谈论新话题的可能性。 | `0.0f` |
| `spring.ai.deepseek.chat.stop` | 最多 4 个序列，API 会在遇到它们时停止生成后续 token。 | - |
| `spring.ai.deepseek.chat.temperature` | 要使用的采样温度，介于 0 和 2 之间。较高的值（如 0.8）会让输出更随机，而较低的值（如 0.2）会让输出更集中、更具确定性。我们通常建议调整此参数或 `top_p`，但不要同时调整两者。 | `1.0F` |
| `spring.ai.deepseek.chat.top-p` | 与按温度采样互补的一种方法，称为核采样（nucleus sampling）。在该方法中，模型会考虑累积概率质量为 `top_p` 的 token。因此，0.1 表示只考虑累积概率质量最高的 10% 的 token。我们通常建议调整此参数或 temperature，但不要同时调整两者。 | `1.0F` |
| `spring.ai.deepseek.chat.logprobs` | 是否返回输出 token 的对数概率。如果为 `true`，则返回消息内容中每个输出 token 的对数概率。 | - |
| `spring.ai.deepseek.chat.top-logprobs` | 一个 0 到 20 之间的整数，指定每个 token 位置要返回的最可能 token 数量，每个 token 都附带相应的对数概率。如果使用此参数，必须将 `logprobs` 设为 `true`。 | - |
| `spring.ai.deepseek.chat.thinking.type` | 控制在思考模式与非思考模式之间切换。设置为 `enabled` 时使用思考模式；设置为 `disabled` 时使用非思考模式。 | - |
| `spring.ai.deepseek.chat.reasoning-effort` | 控制 DeepSeek 模型的推理强度级别。对于普通请求，`high` 是默认值；对于复杂的 Agent 风格请求（例如 Claude Code、OpenCode），会自动使用 `max`。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Enable DeepSeek chat model. | deepseek |
> | spring.ai.deepseek.chat.base-url | Optionally overrides the spring.ai.deepseek.base-url to provide a chat-specific URL | `https://api.deepseek.com/` |
> | spring.ai.deepseek.chat.api-key | Optionally overrides the spring.ai.deepseek.api-key to provide a chat-specific API key | - |
> | spring.ai.deepseek.chat.completions-path | The path to the chat completions endpoint | `/chat/completions` |
> | spring.ai.deepseek.chat.beta-prefix-path | The prefix path to the beta feature endpoint | `/beta` |
> | spring.ai.deepseek.chat.model | ID of the model to use. You can use deepseek-v4-flash, deepseek-v4-pro, deepseek-chat or deepseek-reasoner. | deepseek-v4-flash |
> | spring.ai.deepseek.chat.frequency-penalty | Number between -2.0 and 2.0. Positive values penalize new tokens based on their existing frequency in the text so far, decreasing the model’s likelihood to repeat the same line verbatim. | 0.0f |
> | spring.ai.deepseek.chat.max-tokens | The maximum number of tokens to generate in the chat completion. The total length of input tokens and generated tokens is limited by the model’s context length. | - |
> | spring.ai.deepseek.chat.presence-penalty | Number between -2.0 and 2.0. Positive values penalize new tokens based on whether they appear in the text so far, increasing the model’s likelihood to talk about new topics. | 0.0f |
> | spring.ai.deepseek.chat.stop | Up to 4 sequences where the API will stop generating further tokens. | - |
> | spring.ai.deepseek.chat.temperature | Which sampling temperature to use, between 0 and 2. Higher values like 0.8 will make the output more random, while lower values like 0.2 will make it more focused and deterministic. We generally recommend altering this or top_p, but not both. | 1.0F |
> | spring.ai.deepseek.chat.top-p | An alternative to sampling with temperature, called nucleus sampling, where the model considers the results of the tokens with top_p probability mass. So 0.1 means only the tokens comprising the top 10% probability mass are considered. We generally recommend altering this or temperature, but not both. | 1.0F |
> | spring.ai.deepseek.chat.logprobs | Whether to return log probabilities of the output tokens or not. If true, returns the log probabilities of each output token returned in the content of the message. | - |
> | spring.ai.deepseek.chat.top-logprobs | An integer between 0 and 20 specifying the number of most likely tokens to return at each token position, each with an associated log probability. logprobs must be set to true if this parameter is used. | - |
> | spring.ai.deepseek.chat.thinking.type | Controls the switch between thinking mode and non-thinking mode. When set to `enabled`, the thinking mode is used; when set to `disabled`, the non-thinking mode is used. | - |
> | spring.ai.deepseek.chat.reasoning-effort | Controls the reasoning effort level for the DeepSeek model. For normal requests, `high` is the default; for complex Agent-style requests (such as Claude Code, OpenCode), `max` is used automatically. | - |

> [!note] 说明
> 你可以为 `ChatModel` 实现覆盖通用的 `spring.ai.deepseek.base-url` 和 `spring.ai.deepseek.api-key`。如果设置了 `spring.ai.deepseek.chat.base-url` 和 `spring.ai.deepseek.chat.api-key` 属性，它们会优先于通用属性。如果你希望为不同模型和不同模型端点使用不同的 DeepSeek 账户，这会很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.deepseek.base-url` and `spring.ai.deepseek.api-key` for the `ChatModel` implementations. The `spring.ai.deepseek.chat.base-url` and `spring.ai.deepseek.chat.api-key` properties, if set, take precedence over the common properties. This is useful if you want to use different DeepSeek accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.deepseek.chat` 为前缀的属性都可以在运行时覆盖：只需在 `Prompt` 调用中添加一个请求特定的[[DeepSeek#运行时选项（Runtime Options）|运行时选项]]即可。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.deepseek.chat` can be overridden at runtime by adding a request-specific [[DeepSeek#运行时选项（Runtime Options）|Runtime Options]] to the `Prompt` call.

## 运行时选项（Runtime Options）

[`DeepSeekChatOptions.java`](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/DeepSeekChatOptions.java) 提供模型配置，例如要使用的模型、温度、频率惩罚等。

> [!quote]- 英文原文
> The [DeepSeekChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/DeepSeekChatOptions.java) provides model configurations, such as the model to use, the temperature, the frequency penalty, etc.

启动时，可以通过 `DeepSeekChatModel.builder().options(…)` 构建器方法或 `spring.ai.deepseek.chat.*` 属性来配置默认选项。

> [!quote]- 英文原文
> On startup, the default options can be configured with the `DeepSeekChatModel.builder().options(…​)` builder method or the `spring.ai.deepseek.chat.*` properties.

在运行时，你可以通过向 `Prompt` 调用添加新的、请求特定的选项来覆盖默认选项。例如，要为特定请求覆盖默认模型和温度：

> [!quote]- 英文原文
> At runtime, you can override the default options by adding new, request-specific options to the `Prompt` call. For example, to override the default model and temperature for a specific request:

````java
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the names of 5 famous pirates. Please provide the JSON response without any code block markers such as ```json```.",
        DeepSeekChatOptions.builder()
            .model(DeepSeekApi.ChatModel.DEEPSEEK_V4_PRO.getValue())
            .temperature(0.8)
        .build()
    ));
````

> [!tip] 提示
> 除了特定于模型的 [`DeepSeekChatOptions`](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/DeepSeekChatOptions.java) 之外，你还可以使用可移植的 [`ChatOptions`](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) 实例，该实例通过 [`ChatOptions#builder()`](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java) 创建。

> [!quote]- 英文原文
> In addition to the model-specific [DeepSeekChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/DeepSeekChatOptions.java), you can use a portable [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) instance, created with the [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java).

## 示例控制器（自动配置）（Sample Controller (Auto-configuration)）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-deepseek` 添加到你的 pom（或 Gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-deepseek` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加一个 `application.properties` 文件，以启用并配置 DeepSeek 聊天模型：

> [!quote]- 英文原文
> Add an `application.properties` file under the `src/main/resources` directory to enable and configure the DeepSeek Chat model:

```application.properties
spring.ai.deepseek.api-key=YOUR_API_KEY
spring.ai.deepseek.chat.model=deepseek-v4-pro
spring.ai.deepseek.chat.temperature=0.8
```

> [!tip] 提示
> 将 `api-key` 替换为你的 DeepSeek 凭据。

> [!quote]- 英文原文
> Replace the `api-key` with your DeepSeek credentials.

这将创建一个你可以注入到类中的 `DeepSeekChatModel` 实现。下面是一个使用该聊天模型生成文本的简单 `@Controller` 类示例。

> [!quote]- 英文原文
> This will create a `DeepSeekChatModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the chat model for text generation.

```java
@RestController
public class ChatController {

    private final DeepSeekChatModel chatModel;

    @Autowired
    public ChatController(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
	public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        var prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }
}
```

## 工具调用（Tool Calling）

`DeepSeekChatModel` 支持工具调用。模型可以请求执行工具，但自身不会运行工具——执行由 Spring AI 处理。

> [!quote]- 英文原文
> `DeepSeekChatModel` supports tool calling. The model can request tool execution but does not run tools itself — Spring AI handles execution.

对于大多数应用，请将 `ChatClient` 与自动注册的 `ToolCallingAdvisor` 一起使用——参见[[Tool Calling|工具调用]]。如果你需要自己驱动循环并进行底层控制，请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor` — see [[Tool Calling]]. For low-level control where you drive the loop yourself, see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

## 聊天前缀补全（Chat Prefix Completion）

聊天前缀补全遵循 Chat Completion API：用户提供助手的前缀消息，让模型补全消息的其余部分。

> [!quote]- 英文原文
> The chat prefix completion follows the Chat Completion API, where users provide an assistant’s prefix message for the model to complete the rest of the message.

使用前缀补全时，用户必须确保消息列表中的最后一条消息是一个标记为前缀的 `AssistantMessage`：将 `DeepSeekChatModel.PREFIX_METADATA_KEY`（`deepseek.prefix`）元数据项设置为 `true`。

> [!quote]- 英文原文
> When using prefix completion, the user must ensure that the last message in the messages list is an `AssistantMessage` flagged as a prefix, by setting the `DeepSeekChatModel.PREFIX_METADATA_KEY` (`deepseek.prefix`) metadata entry to `true`.

下面是一个完整的聊天前缀补全 Java 代码示例。在此示例中，我们把助手的前缀消息设置为 ````"```python\n"````，以强制模型输出 Python 代码，并将 stop 参数设置为 ``[‘`’]``，以防止模型附加额外解释。

> [!quote]- 英文原文
> Below is a complete Java code example for chat prefix completion. In this example, we set the prefix message of the assistant to "```python\n" to force the model to output Python code, and set the stop parameter to [‘`’] to prevent additional explanations from the model.

````java
@RestController
public class CodeGenerateController {

    private final DeepSeekChatModel chatModel;

    @Autowired
    public CodeGenerateController(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generatePythonCode")
    public String generate(@RequestParam(value = "message", defaultValue = "Please write quick sort code") String message) {
		UserMessage userMessage = new UserMessage(message);
		Message assistantMessage = AssistantMessage.builder()
			.content("```python\\n")
			.properties(Map.of(DeepSeekChatModel.PREFIX_METADATA_KEY, true))
			.build();
		Prompt prompt = new Prompt(List.of(userMessage, assistantMessage), ChatOptions.builder().stopSequences(List.of("```")).build());
		ChatResponse response = chatModel.call(prompt);
		return response.getResult().getOutput().getText();
    }
}
````

## 推理支持（Reasoning support）

支持该特性的模型会将其思维链（CoT）内容作为 `AssistantMessage` 的 `ReasoningPart` 返回，可通过 `getReasoning()` 获取（参见[[DeepSeek#消息部件（Message Parts）|消息部件]]）。

> [!quote]- 英文原文
> Models supporting that feature return their CoT content as a `ReasoningPart` of the `AssistantMessage`, available through `getReasoning()` (see [[DeepSeek#消息部件（Message Parts）|Message Parts]]).

```java
public void deepSeekReasoningExample() {
    DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
            .build();
    Prompt prompt = new Prompt("9.11 and 9.8, which is greater?", promptOptions);
    ChatResponse response = chatModel.call(prompt);

    // Get the CoT content generated by the model
    AssistantMessage assistantMessage = response.getResult().getOutput();
    List<ReasoningPart> reasoning = assistantMessage.getReasoning();
    String text = assistantMessage.getText();
}
```

### 思考模式（Thinking Mode）

DeepSeek 模型支持在思考模式与非思考模式之间切换。思考模式可以通过 `Thinking` 选项控制，它接受 `Thinking.ENABLED`（思考模式）或 `Thinking.DISABLED`（非思考模式）。禁用思考时，模型不会生成任何推理内容。

> [!quote]- 英文原文
> DeepSeek models support a switch between thinking mode and non-thinking mode. The thinking mode can be controlled through the `Thinking` option, which accepts `Thinking.ENABLED` (thinking mode) or `Thinking.DISABLED` (non-thinking mode). When thinking is disabled, the model does not produce any reasoning content.

```java
public void deepSeekThinkingExample() {
    DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
            .thinking(Thinking.DISABLED)
            .build();
    Prompt prompt = new Prompt("9.11 and 9.8, which is greater?", promptOptions);
    ChatResponse response = chatModel.call(prompt);

    AssistantMessage assistantMessage = response.getResult().getOutput();
    // No reasoning part is produced when thinking is disabled
    List<ReasoningPart> reasoning = assistantMessage.getReasoning();
    String text = assistantMessage.getText();
}
```

还可以使用构建器的便捷方法 `enableThinking()` 和 `disableThinking()` 切换思考模式，或者通过 `spring.ai.deepseek.chat.thinking.type` 属性进行全局配置。

> [!quote]- 英文原文
> The thinking mode can also be toggled with the `enableThinking()` and `disableThinking()` builder convenience methods, or configured globally through the `spring.ai.deepseek.chat.thinking.type` property.

### 推理强度（Reasoning Effort）

DeepSeek 模型允许你通过 `ReasoningEffort` 选项控制推理强度级别。`ReasoningEffort.HIGH` 是普通请求的默认值，而复杂的 Agent 风格请求（例如 Claude Code、OpenCode）会自动使用 `ReasoningEffort.MAX`。

> [!quote]- 英文原文
> DeepSeek models let you control the reasoning effort level through the `ReasoningEffort` option. `ReasoningEffort.HIGH` is the default for normal requests, while `ReasoningEffort.MAX` is used automatically for complex Agent-style requests (such as Claude Code, OpenCode).

```java
public void deepSeekReasoningEffortExample() {
    DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
            .reasoningEffort(ReasoningEffort.MAX)
            .build();
    Prompt prompt = new Prompt("9.11 and 9.8, which is greater?", promptOptions);
    ChatResponse response = chatModel.call(prompt);

    AssistantMessage assistantMessage = response.getResult().getOutput();
    List<ReasoningPart> reasoning = assistantMessage.getReasoning();
    String text = assistantMessage.getText();
}
```

还可以使用构建器的便捷方法 `reasoningEffortHigh()` 和 `reasoningEffortMax()` 设置推理强度，或者通过 `spring.ai.deepseek.chat.reasoning-effort` 属性进行全局配置。

> [!quote]- 英文原文
> The reasoning effort can also be set with the `reasoningEffortHigh()` and `reasoningEffortMax()` builder convenience methods, or configured globally through the `spring.ai.deepseek.chat.reasoning-effort` property.

## 推理模型的多轮对话（Reasoning Model Multi-round Conversation）

在对话的每一轮中，模型都会输出思维链（`reasoning_content`）和最终回答（`content`）。在下一轮对话中，之前各轮的思维链不会拼接到上下文中，如下图所示：

> [!quote]- 英文原文
> In each round of the conversation, the model outputs the CoT (`reasoning_content`) and the final answer (`content`). In the next round of the conversation, the CoT from previous rounds is not concatenated into the context, as illustrated in the following diagram:

![DeepSeek 推理模型多轮对话示意图](<assets/DeepSeek 01.png>)

*图 1 — DeepSeek 推理模型多轮对话中的问题、思维链（CoT）与回答（DeepSeek reasoning model multi-round conversation showing questions, CoT and answers）*

Spring AI 会将之前助手消息的推理内容作为 `reasoning_content` 回传；当请求不携带任何工具时，API 会忽略该字段。

> [!quote]- 英文原文
> Spring AI sends the reasoning of earlier assistant messages back as `reasoning_content`, which the API ignores when the request carries no tools.

在思考模式下，携带工具的请求有所不同：根据 DeepSeek 文档，对话中的每条助手消息都必须携带其 `reasoning_content`，否则 API 可能会拒绝该请求。Spring AI 会将每条助手消息的推理部件作为其 `reasoning_content` 重放（参见[[DeepSeek#消息部件（Message Parts）|消息部件]]），因此，无论是否流式传输，由 `ChatClient` 或 `ToolCallingManager` 驱动的工具调用循环都能继续工作。如果一段对话包含由其他提供方签名的推理（例如 Anthropic 的思考内容），则无法以这种方式继续，因为这类推理不会被重放。注意：只有内存中的[[Chat Memory (Legacy)|聊天记忆]]存储库会保留消息部件。从任何其他存储库恢复的对话都会丢失其推理，因此在思考模式下携带工具的后续请求不满足上述要求。

> [!quote]- 英文原文
> A request that carries tools is different in thinking mode: according to the DeepSeek documentation, every assistant message of the conversation must carry its `reasoning_content`, and the API may reject the request otherwise. Spring AI replays the reasoning parts of each assistant message as its `reasoning_content` (see [[DeepSeek#消息部件（Message Parts）|Message Parts]]), so a tool calling loop driven by `ChatClient` or by the `ToolCallingManager` keeps working, streamed or not. A conversation that holds reasoning signed by another provider, for example Anthropic thinking, cannot be continued that way, because such reasoning is not replayed. NOTE: Only the in-memory [[Chat Memory (Legacy)|chat memory]] repository keeps the message parts. A conversation restored from any other repository has lost its reasoning, so a follow-up request that carries tools in thinking mode does not meet that requirement.

## 消息部件（Message Parts）

响应中的每个选择都是一个 `Generation`，其 `AssistantMessage` 按顺序将该选择保存为[[Chat Models#消息部分（Message Parts）|消息部件]]：

| DeepSeek 字段 | 消息部件 |
| --- | --- |
| `reasoning_content` | 包含推理文本、不带 payload 的 `ReasoningPart` |
| `content` | `TextPart` |
| 工具调用 | `ToolCallPart` |

> [!quote]- 英文原文
> Each choice of a response is a `Generation` whose `AssistantMessage` holds the choice as ordered [[Chat Models#消息部分（Message Parts）|message parts]]:
>
> | DeepSeek field | Message part |
> | --- | --- |
> | `reasoning_content` | `ReasoningPart` with the reasoning text and no payload |
> | `content` | `TextPart` |
> | a tool call | `ToolCallPart` |

各部件遵循这个顺序：推理、文本、工具调用；这也是 DeepSeek 生成它们的唯一顺序。DeepSeek 消息对每种内容类型各有一个字段，而不是使用内容块列表；在思考模式下，与工具调用交错出现的推理跨越多条助手消息，每个工具调用轮次对应一条。内容为空的选择没有 `TextPart`，除非它除此之外也没有任何其他部件；在这两种情况下，`getText()` 都返回空字符串。

> [!quote]- 英文原文
> The parts follow that order: reasoning, text, tool calls, which is the only order DeepSeek produces them in. A DeepSeek message has one field per kind of content rather than a list of content blocks, and the reasoning that is interleaved with tool calls in thinking mode spans several assistant messages, one per tool call round. A choice whose content is empty has no `TextPart`, unless it has no other part either, and `getText()` returns an empty string in both cases.

> [!note] 说明
> 返回的消息是 `DeepSeekAssistantMessage`，该类已被弃用并计划移除。它的 `getReasoningContent()` 和 `getPrefix()` 访问器只是对推理部件和 `DeepSeekChatModel.PREFIX_METADATA_KEY` 元数据项的视图；请改为读取这些内容。

> [!quote]- 英文原文
> The returned message is a `DeepSeekAssistantMessage`, which is deprecated for removal. Its `getReasoningContent()` and `getPrefix()` accessors are views over the reasoning parts and the `DeepSeekChatModel.PREFIX_METADATA_KEY` metadata entry; read those instead.

当把助手消息发回时，其部件会被合并成一条 DeepSeek 消息：

- 文本部件会拼接成 `content`；

- 推理部件会拼接成 `reasoning_content`，但如果其中部分推理由其他提供方签名（例如 Anthropic 的思考内容），则不会发送任何推理；

- `ToolCallPart` 会变成 `tool_calls`；

- 其他任何部件都不会被发送。

> [!quote]- 英文原文
> When an assistant message is sent back, its parts are folded into a single DeepSeek message:
>
> - the text parts are joined into `content`;
>
> - the reasoning parts are joined into `reasoning_content`, unless another provider signed some of them (for example Anthropic thinking), in which case no reasoning is sent;
>
> - the ``ToolCallPart`s become `tool_calls``;
>
> - any other part is not sent.

流式传输时，每个数据块中的推理增量和文本增量都是带有合成索引的部分部件，这样 `MessageAggregator` 就能重建出一个 `ReasoningPart` 和一个 `TextPart`。在工具调用流式传输期间，其每个参数增量都会立即作为部分 `ToolCallPart` 到达；这种部件仅适合用于展示，并不是真正的工具调用（参见[[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|流式工具调用参数]]）。模型完成工具调用后，还会有另一个数据块以完整的 `ToolCallPart` 形式携带这些调用，其索引与对应增量的索引相同；`getToolCalls()` 只返回这些完整的工具调用。

> [!quote]- 英文原文
> When streaming, the reasoning and text deltas of each chunk are partial parts stamped with a synthesized index, so that `MessageAggregator` rebuilds one `ReasoningPart` and one `TextPart`. While a tool call streams, each of its argument deltas arrives right away as a partial `ToolCallPart`, which is only fit for display purposes and is not a tool call (see [[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|Streaming Tool Call Arguments]]). Once the model has finished its tool calls, one more chunk carries them as complete ``ToolCallPart`s, at the same index as their deltas, and only those are returned by `getToolCalls()``.

## 手动配置（Manual Configuration）

[`DeepSeekChatModel`](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/DeepSeekChatModel.java) 实现了 `ChatModel` 和 `StreamingChatModel`，并使用[[DeepSeek#底层 DeepSeekApi 客户端（Low-level DeepSeekApi Client）|底层 DeepSeekApi 客户端]]连接到 DeepSeek 服务。

> [!quote]- 英文原文
> The [DeepSeekChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/DeepSeekChatModel.java) implements the `ChatModel` and `StreamingChatModel` and uses the [[DeepSeek#底层 DeepSeekApi 客户端（Low-level DeepSeekApi Client）|Low-level DeepSeekApi Client]] to connect to the DeepSeek service.

将 `spring-ai-deepseek` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-deepseek` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-deepseek</artifactId>
</dependency>
```

或者将其添加到 Gradle 的 `build.gradle` 文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-deepseek'
}
```

> [!tip] 提示
> 有关将 Spring AI BOM 添加到构建文件的说明，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `DeepSeekChatModel` 并将其用于文本生成：

> [!quote]- 英文原文
> Next, create a `DeepSeekChatModel` and use it for text generation:

```java
DeepSeekApi deepSeekApi = DeepSeekApi.builder()
        .apiKey(System.getenv("DEEPSEEK_API_KEY"))
        .build();
DeepSeekChatOptions options = DeepSeekChatOptions.builder()
        .model(DeepSeekApi.ChatModel.DEEPSEEK_V4_PRO.getValue())
        .temperature(0.4)
        .maxTokens(200)
        .build();
DeepSeekChatModel chatModel = DeepSeekChatModel.builder()
        .deepSeekApi(deepSeekApi)
        .options(options)
        .build();
ChatResponse response = chatModel.call(
    new Prompt("Generate the names of 5 famous pirates."));

// Or with streaming responses
Flux<ChatResponse> streamResponse = chatModel.stream(
    new Prompt("Generate the names of 5 famous pirates."));
```

`DeepSeekChatOptions` 为聊天请求提供配置信息。`DeepSeekChatOptions.Builder` 是一个 fluent 风格的选项构建器。

> [!quote]- 英文原文
> The `DeepSeekChatOptions` provides the configuration information for the chat requests. The `DeepSeekChatOptions.Builder` is a fluent options builder.

### 底层 DeepSeekApi 客户端（Low-level DeepSeekApi Client）

[`DeepSeekApi`](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/api/DeepSeekApi.java) 是一个用于 [DeepSeek API](https://platform.deepseek.com/api-docs/) 的轻量级 Java 客户端。

> [!quote]- 英文原文
> The [DeepSeekApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/api/DeepSeekApi.java) is a lightweight Java client for [DeepSeek API](https://platform.deepseek.com/api-docs/).

下面这段简单代码展示了如何以编程方式使用该 API：

> [!quote]- 英文原文
> Here is a simple snippet showing how to use the API programmatically:

```java
DeepSeekApi deepSeekApi = DeepSeekApi.builder()
    .apiKey(System.getenv("DEEPSEEK_API_KEY"))
    .build();

ChatCompletionMessage chatCompletionMessage =
    new ChatCompletionMessage("Hello world", Role.USER);

// Sync request
ResponseEntity<ChatCompletion> response = deepSeekApi.chatCompletionEntity(
    new ChatCompletionRequest(List.of(chatCompletionMessage), DeepSeekApi.ChatModel.DEEPSEEK_V4_FLASH.getValue(), 0.7, false));

// Streaming request
Flux<ChatCompletionChunk> streamResponse = deepSeekApi.chatCompletionStream(
    new ChatCompletionRequest(List.of(chatCompletionMessage), DeepSeekApi.ChatModel.DEEPSEEK_V4_FLASH.getValue(), 0.7, true));
```

`chatCompletionStream` 会将流式工具调用的各个数据块合并为一个数据块。`chatCompletionStreamRaw` 则按服务器发送的原样返回各个数据块，包括每个工具调用参数的增量。

> [!quote]- 英文原文
> `chatCompletionStream` merges the chunks of a streamed tool call into one chunk. `chatCompletionStreamRaw` returns the chunks as the server sends them, including every tool call argument delta.

更多信息请参阅 [`DeepSeekApi.java`](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/api/DeepSeekApi.java) 的 JavaDoc。

> [!quote]- 英文原文
> Follow the [DeepSeekApi.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/main/java/org/springframework/ai/deepseek/api/DeepSeekApi.java)'s JavaDoc for further information.

#### DeepSeekApi 示例（DeepSeekApi Samples）

- [`DeepSeekApiIT.java`](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/test/java/org/springframework/ai/deepseek/api/DeepSeekApiIT.java) 测试提供了一些关于如何使用这个轻量级库的通用示例。

> [!quote]- 英文原文
> - The [DeepSeekApiIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-deepseek/src/test/java/org/springframework/ai/deepseek/api/DeepSeekApiIT.java) test provides some general examples of how to use the lightweight library.

**来源**：[DeepSeek Chat](https://docs.spring.io/spring-ai/reference/integrations/models/deepseek.html) · Spring AI 2.1.1 · 译于 2026-12-20
