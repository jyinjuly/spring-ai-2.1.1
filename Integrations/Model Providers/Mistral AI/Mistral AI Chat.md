---
title: Mistral AI 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/mistral-ai/chat.html
source_title: Mistral AI Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Mistral AI 聊天（Mistral AI Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 Mistral AI 提供的各种 AI 语言模型。你可以与 Mistral AI 语言模型交互，并基于 Mistral 模型创建多语言对话助手。

> [!quote]- 英文原文
> Spring AI supports the various AI language models from Mistral AI. You can interact with Mistral AI language models and create a multilingual conversational assistant based on Mistral models.

> [!tip] 提示
> Mistral AI 也提供与 OpenAI API 兼容的端点。请参阅 [[Mistral AI Chat#OpenAI API 兼容性（OpenAI API Compatibility）|OpenAI API 兼容性]] 一节，了解如何使用 [[OpenAI Chat|Spring AI OpenAI]] 集成与 Mistral 端点对话。

> [!quote]- 英文原文
> Mistral AI offers an OpenAI API-compatible endpoint as well. Check the [[Mistral AI Chat#OpenAI API 兼容性（OpenAI API Compatibility）|OpenAI API compatibility]] section to learn how to use the [[OpenAI Chat|Spring AI OpenAI]] integration to talk to a Mistral endpoint.

## 先决条件（Prerequisites）

你需要先在 Mistral AI 创建 API，才能访问 Mistral AI 语言模型。

> [!quote]- 英文原文
> You will need to create an API with Mistral AI to access Mistral AI language models.

在 [Mistral AI 注册页面](https://auth.mistral.ai/ui/registration) 创建账户，并在 [API 密钥页面](https://console.mistral.ai/api-keys/) 生成令牌。

> [!quote]- 英文原文
> Create an account at [Mistral AI registration page](https://auth.mistral.ai/ui/registration) and generate the token on the [API Keys page](https://console.mistral.ai/api-keys/).

Spring AI 项目定义了一个名为 `spring.ai.mistralai.api-key` 的配置属性，你应将其设置为从 console.mistral.ai 获取的 `API Key` 的值。

> [!quote]- 英文原文
> The Spring AI project defines a configuration property named `spring.ai.mistralai.api-key` that you should set to the value of the `API Key` obtained from console.mistral.ai.

你可以在 `application.properties` 文件中设置该配置属性：

> [!quote]- 英文原文
> You can set this configuration property in your `application.properties` file:

```properties
spring.ai.mistralai.api-key=<your-mistralai-api-key>
```

为在处理 API 密钥等敏感信息时增强安全性，你可以使用 Spring 表达式语言（SpEL）引用自定义环境变量：

> [!quote]- 英文原文
> For enhanced security when handling sensitive information like API keys, you can use Spring Expression Language (SpEL) to reference a custom environment variable:

 ```yaml
 # In application.yml
 spring:
   ai:
     mistralai:
       api-key: ${MISTRALAI_API_KEY}
 ```

 ```bash
 # In your environment or .env file
 export MISTRALAI_API_KEY=<your-mistralai-api-key>
 ```

你也可以在应用代码中以编程方式设置该配置：

> [!quote]- 英文原文
> You can also set this configuration programmatically in your application code:

```java
// Retrieve API key from a secure source or environment variable
String apiKey = System.getenv("MISTRALAI_API_KEY");
```

### 添加仓库和 BOM（Add Repositories and BOM）

Spring AI 构件发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|构件仓库]]一节，将这些仓库添加到构建系统中。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为帮助进行依赖管理，Spring AI 提供了 BOM（bill of materials，物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到构建系统中。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 Mistral AI Chat Client 提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Mistral AI Chat Client. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-mistral-ai</artifactId>
</dependency>
```

或添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-mistral-ai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 聊天属性（Chat Properties）

#### 重试属性（Retry Properties）

前缀 `spring.ai.retry` 是用作配置 Mistral AI 聊天模型重试机制的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.retry` is used as the property prefix that lets you configure the retry mechanism for the Mistral AI chat model.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| spring.ai.retry.max-attempts | 最大重试尝试次数。 | 10 |
| spring.ai.retry.backoff.initial-interval | 指数退避策略的初始休眠时长。 | 2 秒 |
| spring.ai.retry.backoff.multiplier | 退避间隔乘数。 | 5 |
| spring.ai.retry.backoff.max-interval | 最大退避时长。 | 3 分钟 |
| spring.ai.retry.on-client-errors | 如果为 false，则抛出 `NonTransientAiException`，并且对于 `4xx` 客户端错误码不尝试重试 | false |
| spring.ai.retry.exclude-on-http-codes | 不应触发重试的 HTTP 状态码列表（例如用于抛出 `NonTransientAiException`）。 | 空 |
| spring.ai.retry.on-http-codes | 应触发重试的 HTTP 状态码列表（例如用于抛出 `TransientAiException`）。 | 空 |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.retry.max-attempts | Maximum number of retry attempts. | 10 |
> | spring.ai.retry.backoff.initial-interval | Initial sleep duration for the exponential backoff policy. | 2 sec. |
> | spring.ai.retry.backoff.multiplier | Backoff interval multiplier. | 5 |
> | spring.ai.retry.backoff.max-interval | Maximum backoff duration. | 3 min. |
> | spring.ai.retry.on-client-errors | If false, throw a NonTransientAiException, and do not attempt retry for `4xx` client error codes | false |
> | spring.ai.retry.exclude-on-http-codes | List of HTTP status codes that should not trigger a retry (e.g. to throw NonTransientAiException). | empty |
> | spring.ai.retry.on-http-codes | List of HTTP status codes that should trigger a retry (e.g. to throw TransientAiException). | empty |

#### 连接属性（Connection Properties）

前缀 `spring.ai.mistralai` 是用作连接 OpenAI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.mistralai` is used as the property prefix that lets you connect to OpenAI.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| spring.ai.mistralai.base-url | 要连接的 URL | [api.mistral.ai](https://api.mistral.ai) |
| spring.ai.mistralai.api-key | API 密钥 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.mistralai.base-url | The URL to connect to | [api.mistral.ai](https://api.mistral.ai) |
> | spring.ai.mistralai.api-key | The API Key | - |

#### 配置属性（Configuration Properties）

> [!note] 说明
> 现在，聊天自动配置的启用与禁用通过带有前缀 `spring.ai.model.chat` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.chat=mistral`（默认已启用）
>
> 要禁用，请设置 `spring.ai.model.chat=none`（或任何与 mistral 不匹配的值）
>
> 进行此更改是为了允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the chat auto-configurations are now configured via top level properties with the prefix `spring.ai.model.chat`.
>
> To enable, spring.ai.model.chat=mistral (It is enabled by default)
>
> To disable, spring.ai.model.chat=none (or any value which doesn’t match mistral)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.mistralai.chat` 是用于配置 Mistral AI 聊天模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.mistralai.chat` is the property prefix that lets you configure the chat model implementation for Mistral AI.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| spring.ai.model.chat | 启用 Mistral AI 聊天模型。 | mistral |
| spring.ai.mistralai.chat.base-url | 可选的覆盖项，用于覆盖 `spring.ai.mistralai.base-url` 属性，以提供聊天专用的 URL。 | - |
| spring.ai.mistralai.chat.api-key | 可选的覆盖项，用于覆盖 `spring.ai.mistralai.api-key`，以提供聊天专用的 API 密钥。 | - |
| spring.ai.mistralai.chat.model | 要使用的 Mistral AI 聊天模型。 | `mistral-small-2603` |
| spring.ai.mistralai.chat.temperature | 要使用的采样温度，用于控制生成补全内容的表面创造力。较高的值会使输出更加随机，较低的值会使结果更聚焦、更确定。不建议在同一次补全请求中同时修改 `temperature` 和 `top_p`，因为这两个设置的相互作用难以预测。 | 0.7 |
| spring.ai.mistralai.chat.max-tokens | 聊天补全中要生成的最大 token 数。输入 token 与生成 token 的总长度受模型上下文长度限制。 | - |
| spring.ai.mistralai.chat.safe-prompt | 指示是否在所有对话之前注入安全提示词。 | false |
| spring.ai.mistralai.chat.random-seed | 此功能处于 Beta 阶段。如果指定，系统将尽最大努力进行确定性采样，因此使用相同 seed 和参数的重复请求应返回相同结果。 | - |
| spring.ai.mistralai.chat.stop | 检测到该 token 时停止生成。或者在提供数组时，检测到其中任意一个 token 即停止。 | - |
| spring.ai.mistralai.chat.top-p | 一种替代温度采样的采样方法，称为核采样（nucleus sampling），模型会考虑具有 top_p 概率质量的 token 的结果。因此 0.1 表示仅考虑构成前 10% 概率质量的 token。我们通常建议更改此项或 `temperature`，但不要同时更改两者。 | - |
| spring.ai.mistralai.chat.response-format | 一个指定模型必须输出格式的对象。设置为 `{ "type": "json_object" }` 会启用 JSON 模式，保证模型生成的消息是有效的 JSON。设置为 `{ "type": "json_schema" }` 并提供 schema 会启用原生结构化输出，保证模型匹配你提供的 JSON schema。详情请参阅[[Mistral AI Chat#结构化输出（Structured Output）\|结构化输出]]一节。 | - |
| spring.ai.mistralai.chat.reasoning-effort | 控制可调推理模型的推理强度级别。有效值包括 `high` 或 `none`。 | - |
| spring.ai.mistralai.chat.tools | 模型可以调用的工具列表。目前仅支持将函数作为工具。使用此项可提供一组函数，模型可以为其生成 JSON 输入。 | - |
| spring.ai.mistralai.chat.tool-choice | 控制模型调用哪个（如果有）函数。`none` 表示模型不会调用函数，而是生成一条消息。`auto` 表示模型可以在生成消息或调用函数之间选择。通过 `{"type: "function", "function": {"name": "my_function"}}` 指定某个函数会强制模型调用该函数。没有函数时，`none` 是默认值。存在函数时，`auto` 是默认值。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Enable Mistral AI chat model. | mistral |
> | spring.ai.mistralai.chat.base-url | Optional override for the `spring.ai.mistralai.base-url` property to provide chat-specific URL. | - |
> | spring.ai.mistralai.chat.api-key | Optional override for the `spring.ai.mistralai.api-key` to provide chat-specific API Key. | - |
> | spring.ai.mistralai.chat.model | The Mistral AI chat model to use. | `mistral-small-2603` |
> | spring.ai.mistralai.chat.temperature | The sampling temperature to use that controls the apparent creativity of generated completions. Higher values will make output more random while lower values will make results more focused and deterministic. It is not recommended to modify `temperature` and `top_p` for the same completions request as the interaction of these two settings is difficult to predict. | 0.7 |
> | spring.ai.mistralai.chat.max-tokens | The maximum number of tokens to generate in the chat completion. The total length of input tokens and generated tokens is limited by the model’s context length. | - |
> | spring.ai.mistralai.chat.safe-prompt | Indicates whether to inject a security prompt before all conversations. | false |
> | spring.ai.mistralai.chat.random-seed | This feature is in Beta. If specified, our system will make a best effort to sample deterministically, such that repeated requests with the same seed and parameters should return the same result. | - |
> | spring.ai.mistralai.chat.stop | Stop generation if this token is detected. Or if one of these tokens is detected when providing an array. | - |
> | spring.ai.mistralai.chat.top-p | An alternative to sampling with temperature, called nucleus sampling, where the model considers the results of the tokens with top_p probability mass. So 0.1 means only the tokens comprising the top 10% probability mass are considered. We generally recommend altering this or `temperature` but not both. | - |
> | spring.ai.mistralai.chat.response-format | An object specifying the format that the model must output. Setting to `{ "type": "json_object" }` enables JSON mode, which guarantees the message the model generates is valid JSON. Setting to `{ "type": "json_schema" }` with a supplied schema enables native structured outputs, which guarantees the model will match your supplied JSON schema. See the [[Mistral AI Chat#结构化输出（Structured Output）\|Structured Output]] section for more details. | - |
> | spring.ai.mistralai.chat.reasoning-effort | Controls the reasoning effort level for adjustable reasoning models. Valid values include `high` or `none`. | - |
> | spring.ai.mistralai.chat.tools | A list of tools the model may call. Currently, only functions are supported as a tool. Use this to provide a list of functions the model may generate JSON inputs for. | - |
> | spring.ai.mistralai.chat.tool-choice | Controls which (if any) function is called by the model. `none` means the model will not call a function and instead generates a message. `auto` means the model can pick between generating a message or calling a function. Specifying a particular function via `{"type: "function", "function": {"name": "my_function"}}` forces the model to call that function. `none` is the default when no functions are present. `auto` is the default if functions are present. | - |

> [!note] 说明
> 对于 `ChatModel` 和 `EmbeddingModel` 实现，你可以覆盖通用的 `spring.ai.mistralai.base-url` 和 `spring.ai.mistralai.api-key`。如果设置了 `spring.ai.mistralai.chat.base-url` 和 `spring.ai.mistralai.chat.api-key` 属性，它们会优先于通用属性。当你希望为不同模型和不同模型端点使用不同的 Mistral AI 账户时，这会很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.mistralai.base-url` and `spring.ai.mistralai.api-key` for the `ChatModel` and `EmbeddingModel` implementations. The `spring.ai.mistralai.chat.base-url` and `spring.ai.mistralai.chat.api-key` properties, if set, take precedence over the common properties. This is useful if you want to use different Mistral AI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.mistralai.chat` 为前缀的属性都可以在运行时通过向 `Prompt` 调用添加针对具体请求的[[Mistral AI Chat#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.mistralai.chat` can be overridden at runtime by adding request-specific [[Mistral AI Chat#运行时选项（Runtime Options）|Runtime Options]] to the `Prompt` call.

## 运行时选项（Runtime Options）

[MistralAiChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiChatOptions.java) 提供了模型配置，例如要使用的模型、温度、频率惩罚等。

> [!quote]- 英文原文
> The [MistralAiChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiChatOptions.java) provides model configurations, such as the model to use, the temperature, the frequency penalty, etc.

启动时，可以使用 `MistralAiChatModel.builder().options(…​)` 构建器方法或 `spring.ai.mistralai.chat.*` 属性来配置默认选项。

> [!quote]- 英文原文
> On start-up, the default options can be configured with the `MistralAiChatModel.builder().options(…​)` builder method or the `spring.ai.mistralai.chat.*` properties.

运行时，你可以通过向 `Prompt` 调用添加针对具体请求的新选项来覆盖默认选项。例如，要为特定请求覆盖默认模型和温度：

> [!quote]- 英文原文
> At run-time, you can override the default options by adding new, request-specific options to the `Prompt` call. For example, to override the default model and temperature for a specific request:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the names of 5 famous pirates.",
        MistralAiChatOptions.builder()
            .model(MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue())
            .temperature(0.5)
        .build()
    ));
```

> [!tip] 提示
> 除了模型专用的 [MistralAiChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiChatOptions.java) 之外，你还可以使用可移植的 [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) 实例，该实例通过 [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java) 创建。

> [!quote]- 英文原文
> In addition to the model specific [MistralAiChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiChatOptions.java) you can use a portable [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) instance, created with [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java).

## 工具调用（Tool Calling）

`MistralAiChatModel` 支持工具调用。模型可以请求执行工具，但不会自行运行工具——执行由 Spring AI 处理。

> [!quote]- 英文原文
> `MistralAiChatModel` supports tool calling. The model can request tool execution but does not run tools itself — Spring AI handles execution.

对于大多数应用，请将 `ChatClient` 与自动注册的 `ToolCallingAdvisor` 一起使用——参见[[Tool Calling|工具调用]]。如果需要进行底层控制并自行驱动循环，请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor` — see [[Tool Calling]]. For low-level control where you drive the loop yourself, see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

## 结构化输出（Structured Output）

Mistral AI 通过 JSON Schema 支持原生结构化输出，确保模型生成的响应严格符合你指定的结构。该功能适用于 Mistral Small 及更高版本的模型。

> [!quote]- 英文原文
> Mistral AI supports native structured outputs through JSON Schema, ensuring the model generates responses that strictly conform to your specified structure. This feature is available for Mistral Small and later models.

### 结合原生结构化输出使用 ChatClient（Using ChatClient with Native Structured Output）

使用结构化输出最简单的方式是借助 `ChatClient` 高级 API 和 `ENABLE_NATIVE_STRUCTURED_OUTPUT` advisor：

> [!quote]- 英文原文
> The simplest way to use structured output is with the `ChatClient` high-level API and the `ENABLE_NATIVE_STRUCTURED_OUTPUT` advisor:

```java
record ActorsFilms(String actor, List<String> movies) {}

ActorsFilms actorsFilms = ChatClient.create(chatModel).prompt()
    .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
    .user("Generate the filmography of 5 movies for Tom Hanks.")
    .call()
    .entity(ActorsFilms.class);
```

该方法会自动执行以下操作：

- 根据你的 Java 类生成 JSON schema

- 将模型配置为使用原生结构化输出

- 将响应解析为你指定的类型

> [!quote]- 英文原文
> This approach automatically:
>
> - Generates a JSON schema from your Java class
>
> - Configures the model to use native structured output
>
> - Parses the response into your specified type

### 直接使用 ResponseFormat（Using ResponseFormat Directly）

如需更多控制，可以将 `ResponseFormat` 类与 `MistralAiChatOptions` 一起使用：

> [!quote]- 英文原文
> For more control, you can use the `ResponseFormat` class with `MistralAiChatOptions`:

```java
record MovieRecommendation(String title, String director, int year, String plotSummary) {}

var options = MistralAiChatOptions.builder()
    .model(MistralAiApi.ChatModel.MISTRAL_SMALL.getValue())
    .responseFormat(ResponseFormat.jsonSchema(MovieRecommendation.class))
    .build();

ChatResponse response = chatModel.call(
    new Prompt("Recommend a classic science fiction movie.", options));
```

`ResponseFormat` 类提供了若干工厂方法：

> [!quote]- 英文原文
> The `ResponseFormat` class provides several factory methods:

- `ResponseFormat.text()` —— 返回纯文本输出（默认）

- `ResponseFormat.jsonObject()` —— 返回有效的 JSON（不强制 schema）

- `ResponseFormat.jsonSchema(Class<?>)` —— 根据 Java 类生成 schema

- `ResponseFormat.jsonSchema(String)` —— 使用 JSON schema 字符串

- `ResponseFormat.jsonSchema(Map)` —— 使用 JSON schema map

> [!quote]- 英文原文
> - `ResponseFormat.text()` - Returns plain text output (default)
>
> - `ResponseFormat.jsonObject()` - Returns valid JSON (no schema enforcement)
>
> - `ResponseFormat.jsonSchema(Class<?>)` - Generates schema from a Java class
>
> - `ResponseFormat.jsonSchema(String)` - Uses a JSON schema string
>
> - `ResponseFormat.jsonSchema(Map)` - Uses a JSON schema map

### JSON 模式与结构化输出（JSON Mode vs Structured Output）

Mistral AI 支持两种与 JSON 相关的模式：

> [!quote]- 英文原文
> Mistral AI supports two JSON-related modes:

- **JSON 模式**（`json_object`）：保证输出有效的 JSON，但不强制特定结构

- **结构化输出**（`json_schema`）：保证输出与你的 JSON schema 匹配

> [!quote]- 英文原文
> - **JSON Mode** (`json_object`): Guarantees valid JSON output, but doesn’t enforce a specific structure
>
> - **Structured Output** (`json_schema`): Guarantees output matching your JSON schema

```java
// JSON Mode - any valid JSON
var jsonMode = MistralAiChatOptions.builder()
    .responseFormat(ResponseFormat.jsonObject())
    .build();

// Structured Output - specific schema enforced
var structuredOutput = MistralAiChatOptions.builder()
    .responseFormat(ResponseFormat.jsonSchema(MyClass.class))
    .build();
```

有关结构化输出的更多信息，请参阅[[Structured Output|结构化输出]]文档。

> [!quote]- 英文原文
> For more information about structured outputs, see the [[Structured Output]] documentation.

## 推理模型（Reasoning Models）

Mistral 提供两种推理方式：

> [!quote]- 英文原文
> Mistral offers two approaches to reasoning:

- 可调式（Adjustable）：在 Mistral Small 4 和 Mistral Medium 3.5 上通过 `reasoning_effort` 参数提供。使模型能够进行不同程度的思考。

- 原生式（Native）：适用于 Magistral 模型系列。这些模型始终生成推理轨迹，并且专为深度推理任务而构建。

> [!quote]- 英文原文
> - Adjustable: Available on Mistral Small 4 and Mistral Medium 3.5 via the `reasoning_effort` parameter. Enables the model to think to varying degrees.
>
> - Native: Available for the Magistral model family. These models always generate reasoning traces and are purpose-built for deep reasoning tasks.

### 推理强度（Reasoning Effort）

你可以使用 `MistralAiChatOptions` 中的 `reasoningEffort` 属性配置推理强度。这样可以调整模型在生成响应之前在推理上投入的计算量。

> [!quote]- 英文原文
> You can configure the reasoning effort using the `reasoningEffort` property in `MistralAiChatOptions`. This allows you to adjust the amount of computational effort the model spends on reasoning before generating a response.

```java
var options = MistralAiChatOptions.builder()
    .model(MistralAiApi.ChatModel.MISTRAL_SMALL.getValue()) // Or any adjustable reasoning model
    .reasoningEffort(MistralAiApi.ChatCompletionRequest.ReasoningEffort.HIGH)
    .build();

ChatResponse response = chatModel.call(
    new Prompt("Solve this complex math problem...", options));
```

### 推理内容（Reasoning Content）

Mistral 将答案内容作为有序的数据块列表返回：推理模型的思考、文本以及引用文献。Spring AI 按数据块顺序将每个数据块映射为 `AssistantMessage` 的一个 `MessagePart`：

> [!quote]- 英文原文
> Mistral returns the content of an answer as an ordered list of chunks: the thinking of a reasoning model, the text, and the references of citations. Spring AI maps each chunk to one `MessagePart` of the `AssistantMessage`, in chunk order:

- 思考数据块会成为 `ReasoningPart`，可通过 `getReasoning()` 读取。其 `provider` 属性（`MessagePart.PROVIDER_ATTRIBUTE`）设置为 `mistral_ai`，Mistral 附加到思考上的签名则保留在其 payload 中。

- 文本数据块会成为 `TextPart`，`getText()` 会将它们连接起来。

- 引用文献或图像数据块会成为 `UnknownPart`，它以 JSON 形式保存该数据块，因此会在原位置重放。思考中的引用不会保留在 `ReasoningPart` 中；请从 `reference_thinking_content` 元数据中读取它们。

- Mistral 在单独字段中返回的工具调用会成为 `ToolCallPart`，跟在内容之后。

> [!quote]- 英文原文
> - A thinking chunk becomes a `ReasoningPart`, readable through `getReasoning()`. Its `provider` attribute (`MessagePart.PROVIDER_ATTRIBUTE`) is set to `mistral_ai`, and a signature Mistral attaches to the thinking is kept in its payload.
>
> - A text chunk becomes a `TextPart`, and `getText()` joins them.
>
> - A citation reference or an image chunk becomes an `UnknownPart` that holds the chunk as JSON, so it is replayed in place. References within the thinking are not kept in the `ReasoningPart`; read them from the `reference_thinking_content` metadata.
>
> - The tool calls, which Mistral returns in a separate field, become `ToolCallPart`s that follow the content.

流式传输时，`MessageAggregator` 会将思考和文本增量聚合为每次连续增量对应一个部分。

> [!quote]- 英文原文
> When streaming, the thinking and text deltas are aggregated by the `MessageAggregator` into one part per run of deltas.

```java
ChatResponse response = chatModel.call(new Prompt("Solve this complex math problem..."));

AssistantMessage message = response.getResult().getOutput();

for (ReasoningPart reasoning : message.getReasoning()) {
    System.out.println("Model's thinking process:");
    System.out.println(reasoning.text());
}
```

Mistral 建议将推理模型的思考随对话的其余部分一起发回。因此，助手消息会按部分顺序重放为内容数据块，其推理则作为思考数据块重放，从而使推理在工具调用循环的各轮之间得以保留。只有 Mistral 生成的推理才会被重放（由其 `provider` 属性指示）：当对话历史在不保存其消息部分的情况下被存储或重建时，推理会丢失；由其他提供方生成的推理不会被发送。没有推理部分的助手消息（例如由早期版本构建的消息）会回退到 `thinking_content` 元数据键下的思考内容，并在文本之前作为思考数据块重放。既没有推理部分也没有其他 Mistral 数据块的助手消息会像以前一样作为文本发送。

> [!quote]- 英文原文
> Mistral recommends sending the thinking of a reasoning model back with the rest of the conversation. An assistant message is therefore replayed as content chunks in part order, its reasoning as thinking chunks, so the reasoning survives between the rounds of a tool-calling loop. Only reasoning that Mistral produced is replayed, as told by its `provider` attribute: it is lost when the conversation history is stored or rebuilt without its message parts, and reasoning produced by another provider is not sent. An assistant message without reasoning parts, such as one built by an earlier version, falls back to the thinking under the `thinking_content` metadata key, which is replayed as a thinking chunk before the text. An assistant message without reasoning or other Mistral chunks is sent as its text, as before.

`AssistantMessage` 上还可以使用以下元数据键：

> [!quote]- 英文原文
> The following metadata keys are also available on the `AssistantMessage`:

- `reference_content`：将模型响应与其源文档关联起来的唯一键，用于可追溯性和引用。

- `reference_thinking_content`：将模型的推理步骤与其源文档关联起来的唯一键，用于可追溯性和引用（可能仅对推理模型可用）。

- `thinking_content`：思考文本，已弃用，请改用 `getReasoning()`。

> [!quote]- 英文原文
> - `reference_content`: The unique keys linking model responses to their source documents for traceability and citations.
>
> - `reference_thinking_content`: The unique keys linking the model’s reasoning steps to their source documents for traceability and citations (possibly accessible only for reasoning models).
>
> - `thinking_content`: The thinking text, deprecated in favor of `getReasoning()`.

## 多模态（Multimodal）

多模态是指模型同时理解和处理来自多种来源（包括文本、图像、音频和其他数据格式）的信息的能力。Mistral AI 支持文本和视觉模态。

> [!quote]- 英文原文
> Multimodality refers to a model’s ability to simultaneously understand and process information from various sources, including text, images, audio, and other data formats. Mistral AI supports text and vision modalities.

### 视觉（Vision）

Mistral AI 模型提供视觉多模态支持。更多信息请参阅[视觉](https://docs.mistral.ai/capabilities/vision/)指南。

> [!quote]- 英文原文
> Mistral AI models offer vision multimodal support. Refer to the [Vision](https://docs.mistral.ai/capabilities/vision/) guide for more information.

Mistral AI 的[用户消息 API](https://docs.mistral.ai/api/#tag/chat/operation/chat_completion_v1_chat_completions_post)可以在消息中附带一组 base64 编码的图像或图像 URL。Spring AI 的 [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) 接口通过引入 [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) 类型来支持多模态 AI 模型。该类型封装了消息中媒体附件的数据和详细信息，使用 Spring 的 `org.springframework.util.MimeType` 和 `org.springframework.core.io.Resource` 来表示原始媒体数据。

> [!quote]- 英文原文
> The Mistral AI [User Message API](https://docs.mistral.ai/api/#tag/chat/operation/chat_completion_v1_chat_completions_post) can incorporate a list of base64-encoded images or image urls with the message. Spring AI’s [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) interface facilitates multimodal AI models by introducing the [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) type. This type encompasses data and details regarding media attachments in messages, utilizing Spring’s `org.springframework.util.MimeType` and a `org.springframework.core.io.Resource` for the raw media data.

以下是从 `MistralAiChatModelIT.java` 摘录的代码示例，演示了将用户文本与图像融合：

> [!quote]- 英文原文
> Below is a code example excerpted from `MistralAiChatModelIT.java`, illustrating the fusion of user text with an image.

**`MediaPart` 选项卡**

```java
var imageResource = new ClassPathResource("/multimodal.test.png");

var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see on this picture?"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, imageResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        ChatOptions.builder().model(MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue()).build()));
```

**`media(…​)` 选项卡**

```java
var imageResource = new ClassPathResource("/multimodal.test.png");

var userMessage = UserMessage.builder()
    .text("Explain what do you see on this picture?")
    .media(new Media(MimeTypeUtils.IMAGE_PNG, imageResource))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        ChatOptions.builder().model(MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue()).build()));
```

或者使用图像 URL 的等价写法：

> [!quote]- 英文原文
> or the image URL equivalent:

**`MediaPart` 选项卡**

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see on this picture?"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG,
            URI.create("https://docs.spring.io/spring-ai/reference/_images/multimodal.test.png"))))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        ChatOptions.builder().model(MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue()).build()));
```

**`media(…​)` 选项卡**

```java
var userMessage = UserMessage.builder()
    .text("Explain what do you see on this picture?")
    .media(new Media(MimeTypeUtils.IMAGE_PNG,
            URI.create("https://docs.spring.io/spring-ai/reference/_images/multimodal.test.png")))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        ChatOptions.builder().model(MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue()).build()));
```

> [!tip] 提示
> 你也可以传入多张图像。

> [!quote]- 英文原文
> You can pass multiple images as well.

该示例展示模型接收 `multimodal.test.png` 图像作为输入：

> [!quote]- 英文原文
> The example shows a model taking as an input the `multimodal.test.png` image:

![多模态测试图片](<assets/Chat 01.png>)

*图 1 — 多模态测试图片（Multimodal Test Image）*

以及文本消息 “Explain what do you see on this picture?”，并生成如下响应：

> [!quote]- 英文原文
> along with the text message "Explain what do you see on this picture?", and generating a response like this:

```
This is an image of a fruit bowl with a simple design. The bowl is made of metal with curved wire edges that
create an open structure, allowing the fruit to be visible from all angles. Inside the bowl, there are two
yellow bananas resting on top of what appears to be a red apple. The bananas are slightly overripe, as
indicated by the brown spots on their peels. The bowl has a metal ring at the top, likely to serve as a handle
for carrying. The bowl is placed on a flat surface with a neutral-colored background that provides a clear
view of the fruit inside.
```

## OpenAI API 兼容性（OpenAI API Compatibility）

Mistral 与 OpenAI API 兼容，你可以使用 [[OpenAI Chat|Spring AI OpenAI]] 客户端与 Mistrial 对话。为此，你需要将 OpenAI 基础 URL 配置为 Mistral AI 平台：`spring.ai.openai.chat.base-url=https://api.mistral.ai/v1`，并选择一个 Mistral 模型：`spring.ai.openai.chat.model=mistral-small-latest`，同时设置 Mistral AI API 密钥：`spring.ai.openai.chat.api-key=<YOUR MISTRAL API KEY`。

> [!quote]- 英文原文
> Mistral is OpenAI API-compatible and you can use the [[OpenAI Chat|Spring AI OpenAI]] client to talk to Mistrial. For this, you need to configure the OpenAI base URL to the Mistral AI platform: `spring.ai.openai.chat.base-url=https://api.mistral.ai/v1`, and select a Mistral model: `spring.ai.openai.chat.model=mistral-small-latest` and set the Mistral AI API key: `spring.ai.openai.chat.api-key=<YOUR MISTRAL API KEY`.

请查看 [MistralWithOpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/MistralWithOpenAiChatModelIT.java) 测试，了解通过 Spring AI OpenAI 使用 Mistral 的示例。

> [!quote]- 英文原文
> Check the [MistralWithOpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/MistralWithOpenAiChatModelIT.java) tests for examples of using Mistral over Spring AI OpenAI.

## 示例控制器（自动配置）（Sample Controller (Auto-configuration)）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-mistral-ai` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-mistral-ai` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加 `application.properties` 文件，以启用并配置 Mistral AI 聊天模型：

> [!quote]- 英文原文
> Add a `application.properties` file under the `src/main/resources` directory to enable and configure the Mistral AI chat model:

```application
spring.ai.mistralai.api-key=YOUR_API_KEY
spring.ai.mistralai.chat.model=mistral-small-latest
spring.ai.mistralai.chat.temperature=0.7
```

> [!tip] 提示
> 将 `api-key` 替换为你的 Mistral AI 凭据。

> [!quote]- 英文原文
> Replace the `api-key` with your Mistral AI credentials.

这将创建一个 `MistralAiChatModel` 实现，你可以将其注入到自己的类中。下面是一个使用聊天模型生成文本的简单 `@RestController` 类示例。

> [!quote]- 英文原文
> This will create a `MistralAiChatModel` implementation that you can inject into your classes. Here is an example of a simple `@RestController` class that uses the chat model for text generations.

```java
@RestController
public class ChatController {

    private final MistralAiChatModel chatModel;

    @Autowired
    public ChatController(MistralAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generate")
    public Map<String,String> generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", this.chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
	public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        var prompt = new Prompt(new UserMessage(message));
        return this.chatModel.stream(prompt);
    }
}
```

## 手动配置（Manual Configuration）

[MistralAiChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiChatModel.java) 实现了 `ChatModel` 和 `StreamingChatModel`，并使用[[Mistral AI Chat#底层 MistralAiApi 客户端（Low-level MistralAiApi Client）|底层 MistralAiApi 客户端]]连接到 Mistral AI 服务。

> [!quote]- 英文原文
> The [MistralAiChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/MistralAiChatModel.java) implements the `ChatModel` and `StreamingChatModel` and uses the [[Mistral AI Chat#底层 MistralAiApi 客户端（Low-level MistralAiApi Client）|Low-level MistralAiApi Client]] to connect to the Mistral AI service.

将 `spring-ai-mistral-ai` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-mistral-ai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mistral-ai</artifactId>
</dependency>
```

或添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-mistral-ai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `MistralAiChatModel` 并用它生成文本：

> [!quote]- 英文原文
> Next, create a `MistralAiChatModel` and use it for text generations:

```java
var mistralAiApi = MistralAiApi.builder()
    .apiKey(System.getenv("MISTRAL_AI_API_KEY"))
    .build();

var chatModel = MistralAiChatModel.builder()
    .mistralAiApi(mistralAiApi)
    .options(MistralAiChatOptions.builder()
        .model(MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue())
        .temperature(0.4)
        .maxTokens(200)
        .build())
    .build();

ChatResponse response = this.chatModel.call(
    new Prompt("Generate the names of 5 famous pirates."));

// Or with streaming responses
Flux<ChatResponse> response = this.chatModel.stream(
    new Prompt("Generate the names of 5 famous pirates."));
```

`MistralAiChatOptions` 提供聊天请求的配置信息。`MistralAiChatOptions.Builder` 是一个流式的选项构建器。

> [!quote]- 英文原文
> The `MistralAiChatOptions` provides the configuration information for the chat requests. The `MistralAiChatOptions.Builder` is a fluent options-builder.

### 底层 MistralAiApi 客户端（Low-level MistralAiApi Client）

[MistralAiApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/api/MistralAiApi.java) 是用于 [Mistral AI API](https://docs.mistral.ai/api/) 的轻量级 Java 客户端。

> [!quote]- 英文原文
> The [MistralAiApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/api/MistralAiApi.java) provides is lightweight Java client for [Mistral AI API](https://docs.mistral.ai/api/).

以下是一个简单的代码片段，展示如何以编程方式使用该 API：

> [!quote]- 英文原文
> Here is a simple snippet showing how to use the API programmatically:

```java
MistralAiApi mistralAiApi = MistralAiApi.builder()
    .apiKey(System.getenv("MISTRAL_AI_API_KEY"))
    .build();

ChatCompletionMessage chatCompletionMessage =
    new ChatCompletionMessage("Hello world", Role.USER);

// Sync request
ResponseEntity<ChatCompletion> response = this.mistralAiApi.chatCompletionEntity(
    new ChatCompletionRequest(List.of(this.chatCompletionMessage), MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue(), 0.8, false));

// Streaming request
Flux<ChatCompletionChunk> streamResponse = this.mistralAiApi.chatCompletionStream(
        new ChatCompletionRequest(List.of(this.chatCompletionMessage), MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue(), 0.8, true));
```

更多信息请参阅 [MistralAiApi.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/api/MistralAiApi.java) 的 JavaDoc。

> [!quote]- 英文原文
> Follow the [MistralAiApi.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/api/MistralAiApi.java)'s JavaDoc for further information.

#### MistralAiApi 示例（MistralAiApi Samples）

- [MistralAiApiIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/test/java/org/springframework/ai/mistralai/api/MistralAiApiIT.java) 测试提供了一些关于如何使用该轻量级库的一般示例。

- [PaymentStatusFunctionCallingIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/test/java/org/springframework/ai/mistralai/api/tool/PaymentStatusFunctionCallingIT.java) 测试展示了如何使用底层 API 调用工具函数。基于 [Mistral AI Function Calling](https://docs.mistral.ai/guides/function-calling/) 教程。

> [!quote]- 英文原文
> - The [MistralAiApiIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/test/java/org/springframework/ai/mistralai/api/MistralAiApiIT.java) tests provide some general examples of how to use the lightweight library.
>
> - The [PaymentStatusFunctionCallingIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/test/java/org/springframework/ai/mistralai/api/tool/PaymentStatusFunctionCallingIT.java) tests show how to use the low-level API to call tool functions. Based on the [Mistral AI Function Calling](https://docs.mistral.ai/guides/function-calling/) tutorial.

## Mistral AI 光学字符识别（Mistral AI OCR）

Spring AI 支持使用 Mistral AI 进行光学字符识别（OCR）。这使你能够从文档中提取文本和图像数据。

> [!quote]- 英文原文
> Spring AI supports Optical Character Recognition (OCR) with Mistral AI. This allows you to extract text and image data from documents.

## 先决条件（Prerequisites）

你需要先在 Mistral AI 创建 API，才能访问 Mistral AI 语言模型。在 [Mistral AI 注册页面](https://auth.mistral.ai/ui/registration) 创建账户，并在 [API 密钥页面](https://console.mistral.ai/api-keys/) 生成令牌。

> [!quote]- 英文原文
> You will need to create an API with Mistral AI to access Mistral AI language models. Create an account at [Mistral AI registration page](https://auth.mistral.ai/ui/registration) and generate the token on the [API Keys page](https://console.mistral.ai/api-keys/).

### 添加依赖（Add Dependencies）

要使用 Mistral AI OCR API，你需要将 `spring-ai-mistral-ai` 依赖添加到项目中。

> [!quote]- 英文原文
> To use the Mistral AI OCR API, you will need to add the `spring-ai-mistral-ai` dependency to your project.

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mistral-ai</artifactId>
</dependency>
```

或添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-mistral-ai'
}
```

### 自动配置（Auto-configuration）

`spring-ai-starter-model-mistral-ai` starter 还会自动配置一个 `MistralOcrApi` bean（`MistralAiOcrAutoConfiguration`）。与其他 Mistral AI 模型一样，它默认启用。Spring AI 没有可移植的 OCR 模型：请注入 `MistralOcrApi` 并按如下所示调用它。

> [!quote]- 英文原文
> The `spring-ai-starter-model-mistral-ai` starter also auto-configures a `MistralOcrApi` bean (`MistralAiOcrAutoConfiguration`). It is enabled by default, like the other Mistral AI models. Spring AI has no portable OCR model: inject the `MistralOcrApi` and call it as shown below.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| spring.ai.model.ocr | 启用 Mistral AI OCR 客户端；将其设置为 `none` 可禁用。 | mistral |
| spring.ai.mistralai.ocr.api-key | 可选的覆盖项，用于为 OCR 覆盖 `spring.ai.mistralai.api-key`。 | - |
| spring.ai.mistralai.ocr.base-url | OCR API 的基础 URL。 | [api.mistral.ai](https://api.mistral.ai) |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.ocr | Enables the Mistral AI OCR client; set it to `none` to disable it. | mistral |
> | spring.ai.mistralai.ocr.api-key | Optional override of `spring.ai.mistralai.api-key` for OCR. | - |
> | spring.ai.mistralai.ocr.base-url | The base URL of the OCR API. | [api.mistral.ai](https://api.mistral.ai) |

### 底层 MistralOcrApi 客户端（Low-level MistralOcrApi Client）

[MistralOcrApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/ocr/MistralOcrApi.java) 为 [Mistral AI OCR API](https://docs.mistral.ai/api/#tag/OCR) 提供轻量级 Java 客户端。

> [!quote]- 英文原文
> The [MistralOcrApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/ocr/MistralOcrApi.java) provides a lightweight Java client for [Mistral AI OCR API](https://docs.mistral.ai/api/#tag/OCR).

以下是一个简单的代码片段，展示如何以编程方式使用该 API：

> [!quote]- 英文原文
> Here is a simple snippet showing how to use the API programmatically:

```java
MistralOcrApi mistralAiApi = new MistralOcrApi(System.getenv("MISTRAL_AI_API_KEY"));

String documentUrl = "https://arxiv.org/pdf/2201.04234";
MistralOcrApi.OCRRequest request = new MistralOcrApi.OCRRequest(
        MistralOcrApi.OCRModel.MISTRAL_OCR_LATEST.getValue(), "test_id",
        new MistralOcrApi.OCRRequest.DocumentURLChunk(documentUrl), List.of(0, 1, 2), true, 5, 50);

ResponseEntity<MistralOcrApi.OCRResponse> response = mistralAiApi.ocr(request);
```

更多信息请参阅 [MistralOcrApi.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/ocr/MistralOcrApi.java) 的 JavaDoc。

> [!quote]- 英文原文
> Follow the [MistralOcrApi.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/main/java/org/springframework/ai/mistralai/ocr/MistralOcrApi.java)'s JavaDoc for further information.

#### MistralOcrApi 示例（MistralOcrApi Sample）

- [MistralOcrApiIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/test/java/org/springframework/ai/mistralai/ocr/MistralOcrApiIT.java) 测试提供了一些关于如何使用该轻量级库的一般示例。

> [!quote]- 英文原文
> - The [MistralOcrApiIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-mistral-ai/src/test/java/org/springframework/ai/mistralai/ocr/MistralOcrApiIT.java) tests provide some general examples of how to use the lightweight library.

**来源**：[Mistral AI Chat](https://docs.spring.io/spring-ai/reference/integrations/models/mistral-ai/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20
