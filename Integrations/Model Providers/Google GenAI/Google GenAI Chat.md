---
title: Google GenAI 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/chat.html
source_title: Google GenAI Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google GenAI 聊天（Google GenAI Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Google GenAI API](https://ai.google.dev/gemini-api/docs) 允许开发者通过 Gemini Developer API 或 Vertex AI，使用 Google 的 Gemini 模型构建生成式 AI 应用。Google GenAI API 支持将多模态提示词作为输入，并输出文本或代码。多模态模型能够处理来自多种模态的信息，包括图像、视频和文本。例如，你可以向模型发送一张盛着饼干的盘子的照片，并让它给出这些饼干的食谱。

> [!quote]- 英文原文
> The [Google GenAI API](https://ai.google.dev/gemini-api/docs) allows developers to build generative AI applications using Google’s Gemini models through either the Gemini Developer API or Vertex AI. The Google GenAI API supports multimodal prompts as input and outputs text or code. A multimodal model is capable of processing information from multiple modalities, including images, videos, and text. For example, you can send the model a photo of a plate of cookies and ask it to give you a recipe for those cookies.

Gemini 是由 Google DeepMind 开发的一系列生成式 AI 模型，专为多模态用例而设计。Gemini API 让你可以使用[各种模型](https://ai.google.dev/gemini-api/docs/models)，例如 Gemini Flash-Lite、Gemini Flash 或 Gemini Pro。

> [!quote]- 英文原文
> Gemini is a family of generative AI models developed by Google DeepMind that is designed for multimodal use cases. The Gemini API gives you access to [various models](https://ai.google.dev/gemini-api/docs/models) like Gemini Flash-Lite, Gemini Flash or Gemini Pro.

本实现提供两种身份验证模式：

- **Gemini Developer API**：使用 API 密钥进行快速原型设计和开发

- **Vertex AI**：使用 Google Cloud 凭据进行生产部署，并享有企业级特性

> [!quote]- 英文原文
> This implementation provides two authentication modes:
>
> - **Gemini Developer API**: Use an API key for quick prototyping and development
>
> - **Vertex AI**: Use Google Cloud credentials for production deployments with enterprise features

[Gemini API 参考文档](https://ai.google.dev/api)

> [!quote]- 英文原文
> [Gemini API Reference](https://ai.google.dev/api)

## 先决条件（Prerequisites）

请选择以下身份验证方法之一：

> [!quote]- 英文原文
> Choose one of the following authentication methods:

### 选项 1：Gemini Developer API（API 密钥）（Option 1: Gemini Developer API (API Key)）

- 从 [Google AI Studio](https://aistudio.google.com/app/apikey) 获取 API 密钥

- 将 API 密钥设置为环境变量，或在应用程序属性中设置

> [!quote]- 英文原文
> - Obtain an API key from the [Google AI Studio](https://aistudio.google.com/app/apikey)
>
> - Set the API key as an environment variable or in your application properties

### 选项 2：Vertex AI（Google Cloud）（Option 2: Vertex AI (Google Cloud)）

- 安装适合你的操作系统的 [gcloud](https://cloud.google.com/sdk/docs/install) CLI。

- 运行以下命令进行身份验证。将 `PROJECT_ID` 替换为你的 Google Cloud 项目 ID，将 `ACCOUNT` 替换为你的 Google Cloud 用户名。

> [!quote]- 英文原文
> - Install the [gcloud](https://cloud.google.com/sdk/docs/install) CLI, appropriate for your OS.
>
> - Authenticate by running the following command. Replace `PROJECT_ID` with your Google Cloud project ID and `ACCOUNT` with your Google Cloud username.

```none
gcloud config set project <PROJECT_ID> &&
gcloud auth application-default login <ACCOUNT>
```

## 自动配置（Auto-configuration）

Spring AI 为 Google GenAI Chat Client 提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Google GenAI Chat Client. To enable it add the following dependency to your project’s Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-google-genai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 聊天属性（Chat Properties）

> [!note] 说明
> 现在，聊天自动配置的启用和禁用通过带有前缀 `spring.ai.model.chat` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.chat=google-genai`（默认已启用）
>
> 要禁用，请设置 `spring.ai.model.chat=none`（或任何与 `google-genai` 不匹配的值）
>
> 此变更是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the chat auto-configurations are now configured via top level properties with the prefix `spring.ai.model.chat`.
>
> To enable, spring.ai.model.chat=google-genai (It is enabled by default)
>
> To disable, spring.ai.model.chat=none (or any value which doesn’t match google-genai)
>
> This change is done to allow configuration of multiple models.

#### 连接属性（Connection Properties）

前缀 `spring.ai.google.genai` 是用作连接 Google GenAI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai` is used as the property prefix that lets you connect to Google GenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.chat` | 启用 Chat Model 客户端 | `google-genai` |
| `spring.ai.google.genai.api-key` | Gemini Developer API 的 API 密钥。提供后，客户端将使用 Gemini Developer API 而非 Vertex AI。 | - |
| `spring.ai.google.genai.project-id` | Google Cloud Platform 项目 ID（Vertex AI 模式必需） | - |
| `spring.ai.google.genai.location` | Google Cloud 区域（Vertex AI 模式必需） | - |
| `spring.ai.google.genai.credentials-uri` | Google Cloud 凭据的 URI。提供后会使用它创建 `GoogleCredentials` 实例以进行身份验证。 | - |
| `spring.ai.google.genai.vertex-ai` | 即使同时设置了 `api-key` 也使用 Vertex AI；需要 `project-id` 和 `location`。为 `false` 时，如果设置了 `api-key`，客户端使用 Gemini Developer API；如果只设置了 `project-id` 和 `location`，则使用 Vertex AI。 | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Enable Chat Model client | google-genai |
> | spring.ai.google.genai.api-key | API key for Gemini Developer API. When provided, the client uses the Gemini Developer API instead of Vertex AI. | - |
> | spring.ai.google.genai.project-id | Google Cloud Platform project ID (required for Vertex AI mode) | - |
> | spring.ai.google.genai.location | Google Cloud region (required for Vertex AI mode) | - |
> | spring.ai.google.genai.credentials-uri | URI to Google Cloud credentials. When provided it is used to create a `GoogleCredentials` instance for authentication. | - |
> | spring.ai.google.genai.vertex-ai | Use Vertex AI even when `api-key` is also set; requires `project-id` and `location`. When `false`, the client uses the Gemini Developer API if `api-key` is set, and Vertex AI if only `project-id` and `location` are set. | `false` |

#### 聊天模型属性（Chat Model Properties）

前缀 `spring.ai.google.genai.chat` 是用于配置 Google GenAI Chat 聊天模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.chat` is the property prefix that lets you configure the chat model implementation for Google GenAI Chat.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.google.genai.chat.model` | 要使用的受支持 [Google GenAI 聊天模型](https://ai.google.dev/gemini-api/docs/models)，包括 `gemini-2.5-flash`、`gemini-2.5-flash-lite`、`gemini-2.5-pro`、`gemini-3.1-pro-preview`、`gemini-3.1-flash-lite` 和 `gemini-3.5-flash`。 | gemini-2.5-flash |
| `spring.ai.google.genai.chat.response-mime-type` | 生成的候选文本的输出响应 MIME 类型。 | `text/plain`：（默认）文本输出，或 `application/json`：JSON 响应。 |
| `spring.ai.google.genai.chat.google-search-retrieval` | 使用 Google 搜索 Grounding 功能 | `true` 或 `false`，默认为 `false`。 |
| `spring.ai.google.genai.chat.include-server-side-tool-invocations` | 当为 true 时，API 响应会在响应元数据中包含服务端工具调用和响应（例如 Google Search 调用），从而可以观察服务端的工具使用情况。仅 Gemini Developer API（MLDev）支持，Vertex AI 不支持。参见[[Google GenAI Chat#服务端工具调用（Server-Side Tool Invocations）\|服务端工具调用]]。 | `false` |
| `spring.ai.google.genai.chat.temperature` | 控制输出的随机性。取值范围为 [0.0,1.0]，包含两端。越接近 1.0，生成的响应越多样；而越接近 0.0，生成模型的响应通常越平淡、越可预期。 | - |
| `spring.ai.google.genai.chat.top-k` | 采样时考虑的最大 token 数。生成式模型结合使用 Top-k 和 nucleus 采样。Top-k 采样考虑概率最高的 topK 个 token 的集合。 | - |
| `spring.ai.google.genai.chat.top-p` | 采样时考虑的最大累积概率。生成式模型结合使用 Top-k 和 nucleus 采样。Nucleus 采样考虑概率之和至少为 topP 的最小 token 集合。 | - |
| `spring.ai.google.genai.chat.candidate-count` | 要返回的生成响应消息数量。该值必须介于 [1, 8]（包含两端）之间。默认为 1。 | 1 |
| `spring.ai.google.genai.chat.max-output-tokens` | 要生成的最大 token 数。 | - |
| `spring.ai.google.genai.chat.frequency-penalty` | 用于减少重复的频率惩罚。 | - |
| `spring.ai.google.genai.chat.presence-penalty` | 用于减少重复的存在惩罚。 | - |
| `spring.ai.google.genai.chat.thinking-budget` | 用于思考过程的思考预算。参见[[Google GenAI Chat#思考配置（Thinking Configuration）\|思考配置]]。 | - |
| `spring.ai.google.genai.chat.thinking-level` | 模型应生成的思考 token 等级。有效值：`MINIMAL`、`LOW`、`MEDIUM`、`HIGH`、`THINKING_LEVEL_UNSPECIFIED`；不同模型接受的等级有所不同。参见[[Google GenAI Chat#思考配置（Thinking Configuration）\|思考配置]]。 | - |
| `spring.ai.google.genai.chat.include-thoughts` | 为函数调用启用思考签名。对于 Gemini 3 Pro，在工具调用循环期间**必须**启用，以避免校验错误。参见[[Google GenAI Chat#思考签名（Thought Signatures）\|思考签名]]。 | false |
| `spring.ai.google.genai.chat.safety-settings` | 用于控制安全过滤器的安全设置列表，定义见 [Google GenAI 安全设置](https://ai.google.dev/gemini-api/docs/safety-settings)。每项安全设置可以包含 method、threshold 和 category。 | - |
| `spring.ai.google.genai.chat.cached-content-name` | 此请求要使用的缓存内容名称。与 `use-cached-content=true` 一同设置时，将把缓存内容用作上下文。参见[[Google GenAI Chat#缓存内容（Cached Content）\|缓存内容]]。 | - |
| `spring.ai.google.genai.chat.use-cached-content` | 是否使用可用的缓存内容。当为 true 且设置了 `cached-content-name` 时，系统将使用缓存内容。 | false |
| `spring.ai.google.genai.chat.auto-cache-threshold` | 已接受但尚未生效：聊天模型不会自动缓存提示词。参见[[Google GenAI Chat#缓存内容（Cached Content）\|缓存内容]]。 | - |
| `spring.ai.google.genai.chat.auto-cache-ttl` | 已接受但尚未生效。参见[[Google GenAI Chat#缓存内容（Cached Content）\|缓存内容]]。 | - |
| `spring.ai.google.genai.chat.service-tier` | 请求要使用的服务层级。有效值：`STANDARD`、`PRIORITY`、`FLEX`。 | - |
| `spring.ai.google.genai.chat.tool-choice.mode` | 在提供工具时控制模型如何选择函数。有效值：`AUTO`（由模型决定）、`ANY`（始终调用函数）、`VALIDATED`（调用函数或自然语言回答）、`NONE`（不调用函数）。参见[[Google GenAI Chat#工具选择（Tool Choice）\|工具选择]]。 | - |
| `spring.ai.google.genai.chat.tool-choice.allowed-function-names` | 模型可以调用的函数名称的逗号分隔列表。仅当 `tool-choice.mode` 为 `ANY` 或 `VALIDATED` 时应用；其他模式下忽略。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.google.genai.chat.model | Supported [Google GenAI Chat models](https://ai.google.dev/gemini-api/docs/models) to use, includes `gemini-2.5-flash`, `gemini-2.5-flash-lite`, `gemini-2.5-pro`, `gemini-3.1-pro-preview`, `gemini-3.1-flash-lite` and `gemini-3.5-flash`. | gemini-2.5-flash |
> | spring.ai.google.genai.chat.response-mime-type | Output response mimetype of the generated candidate text. | `text/plain`: (default) Text output or `application/json`: JSON response. |
> | spring.ai.google.genai.chat.google-search-retrieval | Use Google search Grounding feature | `true` or `false`, default `false`. |
> | spring.ai.google.genai.chat.include-server-side-tool-invocations | When true, the API response includes server-side tool calls and responses (e.g., Google Search invocations) in the response metadata, allowing observation of the server’s tool usage. Only supported with Gemini Developer API (MLDev), not Vertex AI. See [[Google GenAI Chat#服务端工具调用（Server-Side Tool Invocations）\|Server-Side Tool Invocations]]. | `false` |
> | spring.ai.google.genai.chat.temperature | Controls the randomness of the output. Values can range over [0.0,1.0], inclusive. A value closer to 1.0 will produce responses that are more varied, while a value closer to 0.0 will typically result in less surprising responses from the generative. | - |
> | spring.ai.google.genai.chat.top-k | The maximum number of tokens to consider when sampling. The generative uses combined Top-k and nucleus sampling. Top-k sampling considers the set of topK most probable tokens. | - |
> | spring.ai.google.genai.chat.top-p | The maximum cumulative probability of tokens to consider when sampling. The generative uses combined Top-k and nucleus sampling. Nucleus sampling considers the smallest set of tokens whose probability sum is at least topP. | - |
> | spring.ai.google.genai.chat.candidate-count | The number of generated response messages to return. This value must be between [1, 8], inclusive. Defaults to 1. | 1 |
> | spring.ai.google.genai.chat.max-output-tokens | The maximum number of tokens to generate. | - |
> | spring.ai.google.genai.chat.frequency-penalty | Frequency penalties for reducing repetition. | - |
> | spring.ai.google.genai.chat.presence-penalty | Presence penalties for reducing repetition. | - |
> | spring.ai.google.genai.chat.thinking-budget | Thinking budget for the thinking process. See [[Google GenAI Chat#思考配置（Thinking Configuration）\|Thinking Configuration]]. | - |
> | spring.ai.google.genai.chat.thinking-level | The level of thinking tokens the model should generate. Valid values: `MINIMAL`, `LOW`, `MEDIUM`, `HIGH`, `THINKING_LEVEL_UNSPECIFIED`; the levels a model accepts differ. See [[Google GenAI Chat#思考配置（Thinking Configuration）\|Thinking Configuration]]. | - |
> | spring.ai.google.genai.chat.include-thoughts | Enable thought signatures for function calling. **Required** for Gemini 3 Pro to avoid validation errors during the tool-call loop. See [[Google GenAI Chat#思考签名（Thought Signatures）\|Thought Signatures]]. | false |
> | spring.ai.google.genai.chat.safety-settings | List of safety settings to control safety filters, as defined by [Google GenAI Safety Settings](https://ai.google.dev/gemini-api/docs/safety-settings). Each safety setting can have a method, threshold, and category. | - |
> | spring.ai.google.genai.chat.cached-content-name | The name of cached content to use for this request. When set along with `use-cached-content=true`, the cached content will be used as context. See [[Google GenAI Chat#缓存内容（Cached Content）\|Cached Content]]. | - |
> | spring.ai.google.genai.chat.use-cached-content | Whether to use cached content if available. When true and `cached-content-name` is set, the system will use the cached content. | false |
> | spring.ai.google.genai.chat.auto-cache-threshold | Accepted but not applied yet: the chat model does not cache prompts automatically. See [[Google GenAI Chat#缓存内容（Cached Content）\|Cached Content]]. | - |
> | spring.ai.google.genai.chat.auto-cache-ttl | Accepted but not applied yet. See [[Google GenAI Chat#缓存内容（Cached Content）\|Cached Content]]. | - |
> | spring.ai.google.genai.chat.service-tier | The service tier to use for the request. Valid values: `STANDARD`, `PRIORITY`, `FLEX`. | - |
> | spring.ai.google.genai.chat.tool-choice.mode | Controls how the model selects functions when tools are provided. Valid values: `AUTO` (model decides), `ANY` (always calls a function), `VALIDATED` (function call or natural language), `NONE` (no function calls). See [[Google GenAI Chat#工具选择（Tool Choice）\|Tool Choice]]. | - |
> | spring.ai.google.genai.chat.tool-choice.allowed-function-names | Comma-separated list of function names the model may call. Only applied when `tool-choice.mode` is `ANY` or `VALIDATED`; ignored for other modes. | - |

> [!tip] 提示
> 所有以 `spring.ai.google.genai.chat` 为前缀的属性，都可以在运行时通过向 `Prompt` 调用添加特定于请求的[[Google GenAI Chat#运行时选项（Runtime options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.google.genai.chat` can be overridden at runtime by adding a request specific [[Google GenAI Chat#运行时选项（Runtime options）|Runtime options]] to the `Prompt` call.

## 运行时选项（Runtime options）

[GoogleGenAiChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai/src/main/java/org/springframework/ai/google/genai/GoogleGenAiChatOptions.java) 提供模型配置，例如 temperature、topK 等。

> [!quote]- 英文原文
> The [GoogleGenAiChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai/src/main/java/org/springframework/ai/google/genai/GoogleGenAiChatOptions.java) provides model configurations, such as the temperature, the topK, etc.

在启动时，可以使用 `GoogleGenAiChatModel.builder().genAiClient(client).options(options)` 或 `spring.ai.google.genai.chat.*` 属性配置默认选项。

> [!quote]- 英文原文
> On start-up, the default options can be configured with `GoogleGenAiChatModel.builder().genAiClient(client).options(options)` or the `spring.ai.google.genai.chat.*` properties.

在运行时，你可以通过向 `Prompt` 调用添加新的、特定于请求的选项来覆盖默认选项。例如，要为某个特定请求覆盖默认的 temperature：

> [!quote]- 英文原文
> At runtime, you can override the default options by adding new, request specific, options to the `Prompt` call. For example, to override the default temperature for a specific request:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the names of 5 famous pirates.",
        GoogleGenAiChatOptions.builder()
            .temperature(0.4)
        .build()
    ));
```

> [!tip] 提示
> 除了特定于模型的 `GoogleGenAiChatOptions`，你还可以使用由 [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java) 创建的可移植 [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) 实例。

> [!quote]- 英文原文
> In addition to the model specific `GoogleGenAiChatOptions` you can use a portable [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) instance, created with the [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java).

## 工具调用（Tool Calling）

`GoogleGenAiChatModel` 支持工具调用。模型可以请求执行工具，但本身并不运行工具——执行由 Spring AI 处理。

> [!quote]- 英文原文
> `GoogleGenAiChatModel` supports tool calling. The model can request tool execution but does not run tools itself — Spring AI handles execution.

对于大多数应用，请将 `ChatClient` 与自动注册的 `ToolCallingAdvisor` 一起使用——参见[[Tool Calling|工具调用]]。如果需要自行驱动循环的底层控制，请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor` — see [[Tool Calling]]. For low-level control where you drive the loop yourself, see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

关于 Google 的内置工具（Search、Maps、URL Context）以及如何将它们与客户端函数调用结合使用，请参见下文的[[Google GenAI Chat#服务端工具调用（Server-Side Tool Invocations）|服务端工具调用]]。

> [!quote]- 英文原文
> See [[Google GenAI Chat#服务端工具调用（Server-Side Tool Invocations）|Server-Side Tool Invocations]] below for Google’s built-in tools (Search, Maps, URL Context) and how to combine them with client-side function calling.

### 工具选择（Tool Choice）

`GoogleGenAiChatOptions.ToolChoice` 配置在提供工具时模型如何选择函数。它映射到 Google GenAI 的 [FunctionCallingConfig](https://ai.google.dev/api/generate-content#v1beta.FunctionCallingConfig)。

> [!quote]- 英文原文
> `GoogleGenAiChatOptions.ToolChoice` configures how the model selects functions when tools are provided. It maps to Google GenAI’s [FunctionCallingConfig](https://ai.google.dev/api/generate-content#v1beta.FunctionCallingConfig).

| 模式 | 行为 |
| --- | --- |
| `AUTO` | 模型决定是调用函数还是返回自然语言响应（默认行为）。 |
| `ANY` | 模型始终预测函数调用。设置了 `allowedFunctionNames` 时，调用仅限于这些函数。 |
| `VALIDATED` | 模型可以调用函数或返回自然语言响应。设置了 `allowedFunctionNames` 时，调用仅限于这些函数。 |
| `NONE` | 模型不调用任何函数，并返回自然语言响应。 |

> [!quote]- 英文原文
> | Mode | Behavior |
> | --- | --- |
> | `AUTO` | The model decides whether to call a function or return a natural language response (default behavior). |
> | `ANY` | The model always predicts a function call. When `allowedFunctionNames` is set, calls are limited to those functions. |
> | `VALIDATED` | The model may call a function or return a natural language response. When `allowedFunctionNames` is set, calls are limited to those functions. |
> | `NONE` | The model does not call any functions and returns a natural language response. |

> [!note] 说明
> `allowedFunctionNames` 仅在模式为 `ANY` 或 `VALIDATED` 时生效，在 `AUTO` 和 `NONE` 模式下会被静默忽略。

> [!quote]- 英文原文
> `allowedFunctionNames` is only applied when mode is `ANY` or `VALIDATED`, and is silently ignored for `AUTO` and `NONE`.

#### 以编程方式配置（Programmatic Configuration）

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "What is the weather in Paris?",
        GoogleGenAiChatOptions.builder()
            .toolChoice(new GoogleGenAiChatOptions.ToolChoice(
                GoogleGenAiChatOptions.ToolChoice.Mode.ANY,
                List.of("get_weather")))
            .build()
    ));
```

要应用某个模式而不限定到特定函数：

> [!quote]- 英文原文
> To apply a mode without restricting to specific functions:

```java
GoogleGenAiChatOptions.builder()
    .toolChoice(new GoogleGenAiChatOptions.ToolChoice(
        GoogleGenAiChatOptions.ToolChoice.Mode.NONE, null))
    .build();
```

#### 基于属性的配置（Property-Based Configuration）

 ```application.properties
 # Force the model to always call a function
 spring.ai.google.genai.chat.tool-choice.mode=ANY
 
 # Optionally restrict to specific functions (only applies when mode is ANY or VALIDATED)
 spring.ai.google.genai.chat.tool-choice.allowed-function-names=get_weather,get_forecast
 ```

或者在 YAML 中：

> [!quote]- 英文原文
> Or in YAML:

```yaml
spring:
  ai:
    google:
      genai:
        chat:
          tool-choice:
            mode: ANY
            allowed-function-names:
              - get_weather
              - get_forecast
```

## 服务端工具调用（Server-Side Tool Invocations）

当通过 `googleSearchRetrieval(true)` 启用 Google Search 或其他服务端工具时，模型会在服务端执行这些工具。默认情况下，这些调用对客户端不可见——你只能看到最终的文本响应。设置 `includeServerSideToolInvocations(true)` 会让 API 在响应内容中包含服务端的工具调用和响应，从而让你观察模型搜索了什么，以及收到了哪些结果。

> [!quote]- 英文原文
> When Google Search or other server-side tools are enabled via `googleSearchRetrieval(true)`, the model executes these tools on the server. By default, these invocations are invisible to the client — you only see the final text response. Setting `includeServerSideToolInvocations(true)` makes the API include the server’s tool calls and responses in the response content, allowing you to observe what the model searched for and what results it received.

> [!important] 重要
> 此功能仅受 **Gemini Developer API**（MLDev / API 密钥身份验证）支持。Vertex AI **不支持**此功能。

> [!quote]- 英文原文
> This feature is only supported with the **Gemini Developer API** (MLDev / API key authentication). It is **not supported** on Vertex AI.

### 配置（Configuration）

通过应用属性启用：

> [!quote]- 英文原文
> Enable via application properties:

```application.properties
spring.ai.google.genai.chat.google-search-retrieval=true
spring.ai.google.genai.chat.include-server-side-tool-invocations=true
```

或者在运行时以编程方式启用：

> [!quote]- 英文原文
> Or programmatically at runtime:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "What are the latest developments in quantum computing?",
        GoogleGenAiChatOptions.builder()
            .model("gemini-2.0-flash")
            .googleSearchRetrieval(true)
            .includeServerSideToolInvocations(true)
            .build()
    ));
```

### 访问服务端工具调用元数据（Accessing Server-Side Tool Invocation Metadata）

启用后，服务端工具调用可在响应消息元数据的 `serverSideToolInvocations` 键下获得：

> [!quote]- 英文原文
> When enabled, server-side tool invocations are available in the response message metadata under the `serverSideToolInvocations` key:

```java
ChatResponse response = chatModel.call(prompt);

Map<String, Object> metadata = response.getResult().getOutput().getMetadata();

List<Map<String, Object>> invocations =
    (List<Map<String, Object>>) metadata.get("serverSideToolInvocations");

if (invocations != null) {
    for (Map<String, Object> invocation : invocations) {
        String type = (String) invocation.get("type");       // "toolCall" or "toolResponse"
        String id = (String) invocation.get("id");            // Unique invocation ID
        String toolType = (String) invocation.get("toolType"); // e.g., "GOOGLE_SEARCH_WEB"

        if ("toolCall".equals(type)) {
            Map<String, Object> args = (Map<String, Object>) invocation.get("args");
            // Inspect what the model searched for
        } else if ("toolResponse".equals(type)) {
            Map<String, Object> responseData = (Map<String, Object>) invocation.get("response");
            // Inspect what search results the model received
        }
    }
}
```

列表中的每一项包含：

| 字段 | 描述 |
| --- | --- |
| `type` | `"toolCall"`（模型的调用请求）或 `"toolResponse"`（服务端的结果） |
| `id` | 将 `toolCall` 与其对应的 `toolResponse` 关联起来的唯一标识符 |
| `toolType` | 服务端工具的类型（例如 `GOOGLE_SEARCH_WEB`、`GOOGLE_SEARCH_IMAGE`、`URL_CONTEXT`、`GOOGLE_MAPS`） |
| `args` | （仅 toolCall）传递给工具的参数 |
| `response` | （仅 toolResponse）工具返回的结果 |

> [!quote]- 英文原文
> Each entry in the list contains:
>
> | Field | Description |
> | --- | --- |
> | `type` | Either `"toolCall"` (the model’s invocation request) or `"toolResponse"` (the server’s result) |
> | `id` | Unique identifier linking a `toolCall` to its corresponding `toolResponse` |
> | `toolType` | The type of server-side tool (e.g., `GOOGLE_SEARCH_WEB`, `GOOGLE_SEARCH_IMAGE`, `URL_CONTEXT`, `GOOGLE_MAPS`) |
> | `args` | (toolCall only) The arguments passed to the tool |
> | `response` | (toolResponse only) The results returned by the tool |

### 与客户端工具调用结合使用（Combined with Client-Side Tool Calling）

服务端工具调用可与客户端工具调用同时使用。你可以在同一请求中同时启用 Google Search（服务端）和自定义工具（客户端）：

> [!quote]- 英文原文
> Server-side tool invocations work alongside client-side tool calling. You can enable both Google Search (server-side) and custom tools (client-side) in the same request:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "What's the weather in San Francisco? Also search for the latest news about the city.",
        GoogleGenAiChatOptions.builder()
            .model("gemini-2.0-flash")
            .googleSearchRetrieval(true)
            .includeServerSideToolInvocations(true)
            .toolCallbacks(List.of(
                FunctionToolCallback.builder("get_current_weather", new WeatherService())
                    .description("Get the current weather in a given location")
                    .inputType(WeatherRequest.class)
                    .build()))
            .build()
    ));

// The response contains:
// - Weather data from the client-side function call (executed locally)
// - Google Search invocations visible in metadata (executed server-side)
```

> [!note] 说明
> 服务端工具调用仅用于观察——客户端不会执行它们。它们会与客户端函数调用分开显示在元数据中，以避免干扰工具执行循环。

> [!quote]- 英文原文
> Server-side tool invocations are observational only — the client does not execute them. They are surfaced in metadata separately from client-side function calls to avoid interfering with the tool execution loop.

服务端工具调用和响应部分也会按顺序保留在消息 parts 中，形式为 `` UnknownPart`s of provider `google` ``，种类为 `toolCall` 或 `toolResponse`，其中的 Gemini part 以原始 JSON 保存。它们永远不是工具调用，因此 `ToolCallingAdvisor` 不会尝试执行它们。当助手消息被发送回 Gemini 时（例如在工具调用循环的下一轮中），它们会连同其思考签名一起按原样重放。

> [!quote]- 英文原文
> The server-side tool call and response parts are also kept in the message parts, in order, as `` UnknownPart`s of provider `google `` and kind `toolCall` or `toolResponse`, holding the Gemini part as raw JSON. They are never tool calls, so `ToolCallingAdvisor` does not try to execute them. When the assistant message is sent back to Gemini, for example in the next round of a tool-call loop, they are replayed verbatim together with their thought signatures.

## 思考配置（Thinking Configuration）

Gemini 模型支持“思考”能力，允许模型在生成响应之前进行更深入的推理。这通过 `ThinkingConfig` 控制，其中包含三个相关选项：`thinkingBudget`、`thinkingLevel` 和 `includeThoughts`。

> [!quote]- 英文原文
> Gemini models support a "thinking" capability that allows the model to perform deeper reasoning before generating responses. This is controlled through the `ThinkingConfig` which includes three related options: `thinkingBudget`, `thinkingLevel`, and `includeThoughts`.

### 思考等级（Thinking Level）

`thinkingLevel` 选项控制模型生成的推理 token 的深度。此选项适用于支持思考的模型（例如 Gemini 3 Pro Preview）。

> [!quote]- 英文原文
> The `thinkingLevel` option controls the depth of reasoning tokens the model generates. This is available for models that support thinking (e.g., Gemini 3 Pro Preview).

| 值 | 描述 |
| --- | --- |
| `THINKING_LEVEL_UNSPECIFIED` | 模型使用其默认行为。 |
| `MINIMAL` | 对大多数查询相当于“不思考”设置。可最大程度降低延迟。 |
| `LOW` | 低强度思考。推理 token 最少。 |
| `MEDIUM` | 对大多数任务而言均衡的思考。 |
| `HIGH` | 深入思考。适用于需要深度分析和逐步推理的复杂问题。 |

> [!quote]- 英文原文
> | Value | Description |
> | --- | --- |
> | `THINKING_LEVEL_UNSPECIFIED` | The model uses its default behavior. |
> | `MINIMAL` | Matches the "no thinking" setting for most queries. Minimizes latency. |
> | `LOW` | Low thinking. Minimal reasoning tokens. |
> | `MEDIUM` | Balanced thinking for most tasks. |
> | `HIGH` | Extensive thinking. Use for complex problems requiring deep analysis and step-by-step reasoning. |

#### 通过属性配置（Configuration via Properties）

```application.properties
spring.ai.google.genai.chat.model=gemini-3.1-pro-preview
spring.ai.google.genai.chat.thinking-level=HIGH
```

#### 以编程方式配置（Programmatic Configuration）

```java
import org.springframework.ai.google.genai.common.GoogleGenAiThinkingLevel;

ChatResponse response = chatModel.call(
    new Prompt(
        "Explain the theory of relativity in simple terms.",
        GoogleGenAiChatOptions.builder()
            .model("gemini-3.1-pro-preview")
            .thinkingLevel(GoogleGenAiThinkingLevel.HIGH)
            .build()
    ));
```

### 思考预算（Thinking Budget）

`thinkingBudget` 选项为思考过程设置 token 预算：

- **正值**：用于思考的最大 token 数（例如 `8192`）

- **零（`0`）**：完全禁用思考

- **未设置**：模型根据查询复杂度自动决定

> [!quote]- 英文原文
> The `thinkingBudget` option sets a token budget for the thinking process:
>
> - **Positive value**: Maximum number of tokens for thinking (e.g., `8192`)
>
> - **Zero (`0`)**: Disables thinking entirely
>
> - **Not set**: Model decides automatically based on query complexity

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Solve this complex math problem step by step.",
        GoogleGenAiChatOptions.builder()
            .model("gemini-2.5-pro")
            .thinkingBudget(8192)
            .build()
    ));
```

### 选项兼容性（Option Compatibility）

> [!important] 重要
> **`thinkingLevel` 与 `thinkingBudget` 互斥。** 你无法在同一请求中同时使用两者——这样做会导致 API 错误。
>
> - 对于 **Gemini 3.x** 模型，使用 `thinkingLevel`。`gemini-3.1-pro-preview` 支持 `LOW`、`MEDIUM` 和 `HIGH`，`gemini-3-pro-preview` 仅支持 `LOW` 和 `HIGH`；Gemini 3 Flash 模型支持所有等级（`MINIMAL`、`LOW`、`MEDIUM`、`HIGH`）。
>
> - 对于 **Gemini 2.5** 系列模型，使用 `thinkingBudget`（token 数）。

> [!quote]- 英文原文
> **`thinkingLevel` and `thinkingBudget` are mutually exclusive.** You cannot use both in the same request - doing so will result in an API error.
>
> - Use `thinkingLevel` for **Gemini 3.x** models. `gemini-3.1-pro-preview` supports `LOW`, `MEDIUM` and `HIGH`, and `gemini-3-pro-preview` only `LOW` and `HIGH`; the Gemini 3 Flash models support all levels (`MINIMAL`, `LOW`, `MEDIUM`, `HIGH`).
>
> - Use `thinkingBudget` (token count) for **Gemini 2.5** series models.

你可以将 `includeThoughts` 与 `thinkingLevel` 或 `thinkingBudget` 结合使用（但不能同时使用两者）：

> [!quote]- 英文原文
> You can combine `includeThoughts` with either `thinkingLevel` or `thinkingBudget` (but not both):

```java
// For Gemini 3.x (e.g. Pro): use thinkingLevel + includeThoughts
ChatResponse response = chatModel.call(
    new Prompt(
        "Analyze this complex scenario.",
        GoogleGenAiChatOptions.builder()
            .model("gemini-3.1-pro-preview")
            .thinkingLevel(GoogleGenAiThinkingLevel.HIGH)
            .includeThoughts(true)
            .build()
    ));

// For Gemini 2.5: use thinkingBudget + includeThoughts
ChatResponse response = chatModel.call(
    new Prompt(
        "Analyze this complex scenario.",
        GoogleGenAiChatOptions.builder()
            .model("gemini-2.5-pro")
            .thinkingBudget(8192)
            .includeThoughts(true)
            .build()
    ));
```

### 模型支持（Model Support）

思考配置选项因模型而异：

| 模型 | 模型 ID | thinkingLevel | thinkingBudget | 说明 |
| --- | --- | --- | --- | --- |
| Gemini 3.1 Pro Preview | `gemini-3.1-pro-preview` | ✅ `LOW`、`MEDIUM` 和 `HIGH` | ⚠️ 仅为向后兼容 | 使用 `thinkingLevel`。无法禁用思考。需要 **global** 端点。 |
| Gemini 3.5 Flash | `gemini-3.5-flash` | ✅ 所有等级 | ❌ 不支持 | 使用 `thinkingLevel`，可选用包括 `MINIMAL` 和 `MEDIUM` 在内的任意等级。 |
| Gemini 3.1 Flash-Lite | `gemini-3.1-flash-lite` | ✅ 所有等级 | ❌ 不支持 | 使用 `thinkingLevel`，可选用包括 `MINIMAL` 和 `MEDIUM` 在内的任意等级。 |
| Gemini 2.5 Pro | `gemini-2.5-pro` | ❌ 不支持 | ✅ 支持 | 使用 `thinkingBudget`。设为 0 禁用，设为 -1 使用动态模式。 |
| Gemini 2.5 Flash | `gemini-2.5-flash` | ❌ 不支持 | ✅ 支持 | 使用 `thinkingBudget`。设为 0 禁用，设为 -1 使用动态模式。 |
| Gemini 2.5 Flash-Lite | `gemini-2.5-flash-lite` | ❌ 不支持 | ✅ 支持 | 默认禁用思考。设置 `thinkingBudget` 以启用。 |
| Gemini 2.0 Flash | `gemini-2.0-flash-001` | ❌ 不支持 | ❌ 不支持 | 思考功能不可用。 |

> [!quote]- 英文原文
> The thinking configuration options are model-specific:
>
> | Model | Model ID | thinkingLevel | thinkingBudget | Notes |
> | --- | --- | --- | --- | --- |
> | Gemini 3.1 Pro Preview | `gemini-3.1-pro-preview` | ✅ `LOW`, `MEDIUM` and `HIGH` | ⚠️ Backwards compatible only | Use `thinkingLevel`. Cannot disable thinking. Requires **global** endpoint. |
> | Gemini 3.5 Flash | `gemini-3.5-flash` | ✅ All levels | ❌ Not supported | Use `thinkingLevel` with any level including `MINIMAL` and `MEDIUM`. |
> | Gemini 3.1 Flash-Lite | `gemini-3.1-flash-lite` | ✅ All levels | ❌ Not supported | Use `thinkingLevel` with any level including `MINIMAL` and `MEDIUM`. |
> | Gemini 2.5 Pro | `gemini-2.5-pro` | ❌ Not supported | ✅ Supported | Use `thinkingBudget`. Set to 0 to disable, -1 for dynamic. |
> | Gemini 2.5 Flash | `gemini-2.5-flash` | ❌ Not supported | ✅ Supported | Use `thinkingBudget`. Set to 0 to disable, -1 for dynamic. |
> | Gemini 2.5 Flash-Lite | `gemini-2.5-flash-lite` | ❌ Not supported | ✅ Supported | Thinking disabled by default. Set `thinkingBudget` to enable. |
> | Gemini 2.0 Flash | `gemini-2.0-flash-001` | ❌ Not supported | ❌ Not supported | Thinking not available. |

> [!important] 重要
> - 在不受支持的模型（例如 Gemini 2.5 或更早版本）上使用 `thinkingLevel` 会导致 API 错误。
>
> - 在 `gemini-3.1-pro-preview` 上使用 `MINIMAL`，或在 `gemini-3-pro-preview` 上使用 `MINIMAL` 或 `MEDIUM`，会导致 `IllegalArgumentException`。
>
> - Gemini 3 Pro Preview 仅在 **global** 端点上可用。请设置 `spring.ai.google.genai.location=global` 或 `GOOGLE_CLOUD_LOCATION=global`。
>
> - 请查看 [Google GenAI 思考文档](https://ai.google.dev/gemini-api/docs/thinking)，了解最新的模型能力。

> [!quote]- 英文原文
> - Using `thinkingLevel` with unsupported models (e.g., Gemini 2.5 or earlier) will result in an API error.
>
> - Using `MINIMAL` with `gemini-3.1-pro-preview`, or `MINIMAL` or `MEDIUM` with `gemini-3-pro-preview`, results in an `IllegalArgumentException`.
>
> - Gemini 3 Pro Preview is only available on **global** endpoints. Set `spring.ai.google.genai.location=global` or `GOOGLE_CLOUD_LOCATION=global`.
>
> - Check the [Google GenAI Thinking documentation](https://ai.google.dev/gemini-api/docs/thinking) for the latest model capabilities.

> [!note] 说明
> 启用思考功能会增加 token 用量和 API 成本。请根据查询的复杂度酌情使用。

> [!quote]- 英文原文
> Enabling thinking features increases token usage and API costs. Use appropriately based on the complexity of your queries.

## 思考签名（Thought Signatures）

Gemini 3 Pro 引入了思考签名，它们是不透明的字节数组，用于在函数调用期间保留模型的推理上下文。启用 `includeThoughts` 后，模型会返回思考签名，在工具调用循环中，这些签名必须在**同一轮次**内传回。

> [!quote]- 英文原文
> Gemini 3 Pro introduces thought signatures, which are opaque byte arrays that preserve the model’s reasoning context during function calling. When `includeThoughts` is enabled, the model returns thought signatures that must be passed back within the **same turn** during the tool-call loop.

### 何时需要思考签名（When Thought Signatures Matter）

**重要**：思考签名校验只适用于**当前轮次**——具体来说，是在工具调用循环中模型进行函数调用时（包括并行调用和顺序调用）。API 对对话历史中之前轮次的思考签名**不**进行校验。

> [!quote]- 英文原文
> **IMPORTANT**: Thought signature validation only applies to the **current turn** - specifically during the tool-call loop when the model makes function calls (both parallel and sequential). The API does **not** validate thought signatures for previous turns in conversation history.

根据 [Google 的文档](https://ai.google.dev/gemini-api/docs/thought-signatures)：

- 仅对当前轮次内的函数调用强制执行校验

- 无需保留之前轮次的签名

- 对于 Gemini 3 Pro，当前轮次的函数调用中缺少签名会导致 HTTP 400 错误

- 对于并行的函数调用，只有第一个 `functionCall` 部分携带签名

> [!quote]- 英文原文
> Per [Google’s documentation](https://ai.google.dev/gemini-api/docs/thought-signatures):
>
> - Validation is enforced for function calls within the current turn only
>
> - Previous turn signatures do not need to be preserved
>
> - Missing signatures in the current turn’s function calls result in HTTP 400 errors for Gemini 3 Pro
>
> - For parallel function calls, only the first `functionCall` part carries the signature

对于 Gemini 2.5 Pro 及更早的模型，思考签名是可选的，API 的处理也较为宽松。

> [!quote]- 英文原文
> For Gemini 2.5 Pro and earlier models, thought signatures are optional and the API is lenient.

### 配置（Configuration）

使用配置属性启用思考签名：

> [!quote]- 英文原文
> Enable thought signatures using configuration properties:

```application.properties
spring.ai.google.genai.chat.model=gemini-3.1-pro-preview
spring.ai.google.genai.chat.include-thoughts=true
```

或者在运行时以编程方式启用：

> [!quote]- 英文原文
> Or programmatically at runtime:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Your question here",
        GoogleGenAiChatOptions.builder()
            .model("gemini-3.1-pro-preview")
            .includeThoughts(true)
            .toolCallbacks(callbacks)
            .build()
    ));
```

### 通过 ChatClient 自动处理（推荐）（Automatic Handling via ChatClient (Recommended)）

使用 `ChatClient` 搭配 `ToolCallingAdvisor`（推荐做法）时，Spring AI 会自动处理思考签名：

1. **提取**模型响应中的思考签名

2. 在发回函数响应时，将它们**附加**到正确的 `functionCall` 部分

3. 在单轮次内的函数调用中（并行和顺序）正确**传播**它们

> [!quote]- 英文原文
> When using `ChatClient` with `ToolCallingAdvisor` (the recommended approach), Spring AI automatically handles thought signatures:
>
> 1. **Extracts** thought signatures from model responses
>
> 2. **Attaches** them to the correct `functionCall` parts when sending back function responses
>
> 3. **Propagates** them correctly during function calls within a single turn (both parallel and sequential)

```java
@Bean
ToolCallback weatherFunction() {
    return FunctionToolCallback.builder("weatherFunction", new WeatherService())
        .description("Get the weather in a location")
        .inputType(WeatherRequest.class)
        .build();
}

// Enable includeThoughts for Gemini 3 Pro with function calling
String response = ChatClient.create(this.chatModel)
        .prompt("What's the weather like in Boston?")
        .options(GoogleGenAiChatOptions.builder()
            .model("gemini-3.1-pro-preview")
            .includeThoughts(true))
        .tools(weatherFunction)
        .call()
        .content();
```

### 在思考签名下由用户控制工具执行（User-Controlled Tool Execution with Thought Signatures）

使用手动工具执行循环时，必须通过在对话历史中保留原始 `AssistantMessage` 来保存思考签名。每个思考签名作为承载它的消息部分的 `OpaquePayload` 传递（参见[[Google GenAI Chat#消息部分（Message Parts）|消息部分]]），Spring AI 在转换消息时会将它精确还原到对应的 Gemini part 上。

> [!quote]- 英文原文
> When using a manual tool execution loop, you must preserve thought signatures by keeping the original `AssistantMessage` in the conversation history. Each thought signature travels as the `OpaquePayload` of the message part that carried it (see [[Google GenAI Chat#消息部分（Message Parts）|Message Parts]]), and Spring AI restores it on exactly that Gemini part when converting messages.

**使用思考签名手动执行工具的要求：**

1. 如果需要检查签名，可以从 parts 中读取：

    ```java
    AssistantMessage assistantMessage = response.getResult().getOutput();
    for (MessagePart part : assistantMessage.getParts()) {
        OpaquePayload payload = part.payload();
        if (payload != null && GoogleGenAiChatModel.GOOGLE_PROVIDER.equals(payload.provider())) {
            // kind is GoogleGenAiChatModel.PAYLOAD_THOUGHT_SIGNATURE,
            // data is the Base64 encoded signature
        }
    }
    ```

2. 在发回函数响应时，请在消息历史中包含原始的 `AssistantMessage`，并保持其 parts 完好。Spring AI 会自动将思考签名附加到正确的 parts 上。

3. 对于 Gemini 3 Pro，在当前轮次中未能保留思考签名会导致 API 返回 HTTP 400 错误。

> [!quote]- 英文原文
> **Requirements for manual tool execution with thought signatures:**
>
> 1. If you need to inspect the signatures, read them from the parts:
>
> 2. When sending back function responses, include the original `AssistantMessage`, with its parts intact, in your message history. Spring AI will automatically attach the thought signatures to the correct parts.
>
> 3. For Gemini 3 Pro, failing to preserve thought signatures during the current turn will result in HTTP 400 errors from the API.

> [!note] 说明
> 对于只保留消息元数据、不保留消息 parts 的聊天记忆，消息元数据仍会以字节数组列表 `thoughtSignatures` 的形式携带响应的所有签名。当助手消息的任何一个 part 都不携带 Google payload 时，该列表中的签名会按顺序附加到其函数调用上，早先版本写入的消息正是以此方式继续重放的。

> [!quote]- 英文原文
> The message metadata still carries all signatures of a response as a `thoughtSignatures` list of byte arrays, for chat memories that keep message metadata but not message parts. When no part of an assistant message carries a Google payload, the signatures of that list are attached to its function calls in order, which is how messages written by earlier versions keep replaying.

> [!important] 重要
> 只有当前轮次的函数调用需要思考签名。开始新的对话轮次时（完成一轮函数调用之后），无需保留之前轮次的签名。

> [!quote]- 英文原文
> Only the current turn’s function calls require thought signatures. When starting a new conversation turn (after completing a function calling round), you do not need to preserve the previous turn’s signatures.

> [!note] 说明
> 启用 `includeThoughts` 会增加 token 用量，因为思考过程会包含在响应中。这会影响 API 成本，但能提供更好的推理透明度。

> [!quote]- 英文原文
> Enabling `includeThoughts` increases token usage as thought processes are included in responses. This impacts API costs but provides better reasoning transparency.

## 消息部分（Message Parts）

一个响应候选是一个 `Generation`，其 `AssistantMessage` 按顺序将 Gemini parts 保存为[[Chat Models#消息部分（Message Parts）|消息部分]]：

| Gemini 部分 | 消息部分 |
| --- | --- |
| 思考文本（`thought: true`） | `ReasoningPart` |
| 文本 | `TextPart` |
| `functionCall` | `ToolCallPart`，其中函数调用 ID 作为 `ToolCall` ID |
| `inlineData` | `MediaPart` |
| 其他任何内容：服务端 `toolCall` 和 `toolResponse`、`executableCode`、`codeExecutionResult`、`fileData` | 提供方 `google` 的 `UnknownPart`，以原始 JSON 保存 Gemini part |

> [!quote]- 英文原文
> A response candidate is a single `Generation` whose `AssistantMessage` holds the Gemini parts, in their order, as [[Chat Models#消息部分（Message Parts）|message parts]]:
>
> | Gemini part | Message part |
> | --- | --- |
> | thought text (`thought: true`) | `ReasoningPart` |
> | text | `TextPart` |
> | `functionCall` | `ToolCallPart`, with the function call id as the `ToolCall` id |
> | `inlineData` | `MediaPart` |
> | anything else: server-side `toolCall` and `toolResponse`, `executableCode`, `codeExecutionResult`, `fileData` | `UnknownPart` of provider `google`, holding the Gemini part as raw JSON |

思考签名是承载它的那个 part 的 `OpaquePayload`。`getText()` 只返回回答文本，而思考摘要可以通过 `getReasoning()` 获取：

> [!quote]- 英文原文
> A thought signature is the `OpaquePayload` of the part that carried it. `getText()` returns the answer text only, and thought summaries are available through `getReasoning()`:

```java
AssistantMessage message = chatModel.call(prompt).getResult().getOutput();

String answer = message.getText();
List<String> thoughts = message.getReasoning().stream().map(ReasoningPart::text).toList();
```

当消息被发送回 Gemini 时，每个 part 都会按接收时的原样重放：思考内容作为思考 part，每个签名都在其所属的 part 上，未知 part 原样重放。由其他提供方生成的推理部分和未知部分会被跳过。

> [!quote]- 英文原文
> When the message is sent back to Gemini, every part is replayed as it was received: thoughts as thought parts, each signature on its own part, unknown parts verbatim. Reasoning and unknown parts produced by another provider are skipped.

进行流式传输时，每个数据块都会携带响应 ID，其 parts 也会被打上合成的 content block 索引，以便 `MessageAggregator` 拼接连续的文本或思考增量，并保留 Gemini 在某个 part 的最后一个增量上发送的签名。

> [!quote]- 英文原文
> When streaming, every chunk carries the response id and its parts are stamped with a synthesized content block index, so that `MessageAggregator` concatenates consecutive text or thought deltas and keeps the signature Gemini sends on the last delta of a part.

## 多模态（Multimodal）

多模态是指模型能够同时理解和处理来自多种（输入）来源的信息，包括 `text`、`pdf`、`images`、`audio` 以及其他数据格式。

> [!quote]- 英文原文
> Multimodality refers to a model’s ability to simultaneously understand and process information from various (input) sources, including `text`, `pdf`, `images`, `audio`, and other data formats.

### 图像、音频、视频（Image, Audio, Video）

Google 的 Gemini AI 模型通过理解和整合文本、代码、音频、图像和视频来支持这一能力。有关更多详情，请参阅博文 [Introducing Gemini](https://blog.google/technology/ai/google-gemini-ai/#introducing-gemini)。

> [!quote]- 英文原文
> Google’s Gemini AI models support this capability by comprehending and integrating text, code, audio, images, and video. For more details, refer to the blog post [Introducing Gemini](https://blog.google/technology/ai/google-gemini-ai/#introducing-gemini).

Spring AI 的 `Message` 接口通过引入 Media 类型来支持多模态 AI 模型。该类型包含消息中媒体附件的数据和信息，使用 Spring 的 `org.springframework.util.MimeType`，并用 `java.lang.Object` 保存原始媒体数据。

> [!quote]- 英文原文
> Spring AI’s `Message` interface supports multimodal AI models by introducing the Media type. This type contains data and information about media attachments in messages, using Spring’s `org.springframework.util.MimeType` and a `java.lang.Object` for the raw media data.

以下是从 [GoogleGenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai/src/test/java/org/springframework/ai/google/genai/GoogleGenAiChatModelIT.java) 中摘取的一个简单代码示例，演示了将用户文本与图像结合使用。

> [!quote]- 英文原文
> Below is a simple code example extracted from [GoogleGenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai/src/test/java/org/springframework/ai/google/genai/GoogleGenAiChatModelIT.java), demonstrating the combination of user text with an image.

**MediaPart**

```java
byte[] data = new ClassPathResource("/vertex-test.png").getContentAsByteArray();

var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see on this picture?"))
    .part(MediaPart.of(Media.builder().mimeType(MimeTypeUtils.IMAGE_PNG).data(data).build()))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

**media(…​)**

```java
byte[] data = new ClassPathResource("/vertex-test.png").getContentAsByteArray();

var userMessage = UserMessage.builder()
    .text("Explain what do you see on this picture?")
    .media(Media.builder().mimeType(MimeTypeUtils.IMAGE_PNG).data(data).build())
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

`UserMessage` 的各个 part 会按顺序发送给 Gemini，因此当消息由 parts 构建时，文本和媒体可以交错出现，例如 `UserMessage.builder().part(TextPart.of("Look at ")).part(MediaPart.of(image)).part(TextPart.of("this.")).build()`。使用 `text(…​)` 和 `media(…​)` 构建的消息保持先文本后媒体的顺序。

> [!quote]- 英文原文
> The parts of a `UserMessage` are sent to Gemini in their order, so text and media can interleave when the message is built from parts, for example `UserMessage.builder().part(TextPart.of("Look at ")).part(MediaPart.of(image)).part(TextPart.of("this.")).build()`. A message built with `text(…​)` and `media(…​)` keeps the order text then media.

### PDF 输入（PDF）

Google GenAI 支持 PDF 输入类型。使用 `application/pdf` 媒体类型将 PDF 文件附加到消息中：

> [!quote]- 英文原文
> Google GenAI provides support for PDF input types. Use the `application/pdf` media type to attach a PDF file to the message:

**MediaPart**

```java
var pdfData = new ClassPathResource("/spring-ai-reference-overview.pdf");

var userMessage = UserMessage.builder()
    .part(TextPart.of("You are a very professional document summarization specialist. Please summarize the given document."))
    .part(MediaPart.of(new Media(new MimeType("application", "pdf"), pdfData)))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

**media(…​)**

```java
var pdfData = new ClassPathResource("/spring-ai-reference-overview.pdf");

var userMessage = UserMessage.builder()
    .text("You are a very professional document summarization specialist. Please summarize the given document.")
    .media(new Media(new MimeType("application", "pdf"), pdfData))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage)));
```

## 缓存内容（Cached Content）

Google GenAI 的[上下文缓存](https://ai.google.dev/gemini-api/docs/caching)允许你缓存大量内容（例如长文档、代码存储库或媒体），并在多个请求之间复用。这可以显著降低 API 成本，并改善对相同内容重复查询时的响应延迟。

> [!quote]- 英文原文
> Google GenAI’s [Context Caching](https://ai.google.dev/gemini-api/docs/caching) allows you to cache large amounts of content (such as long documents, code repositories, or media) and reuse it across multiple requests. This significantly reduces API costs and improves response latency for repeated queries on the same content.

### 优势（Benefits）

- **降低成本**：缓存 token 的计费率远低于普通输入 token（通常便宜 75-90%）

- **提升性能**：复用缓存内容可减少处理大型上下文的时间

- **一致性**：相同的缓存上下文可确保多个请求之间响应一致

> [!quote]- 英文原文
> - **Cost Reduction**: Cached tokens are billed at a much lower rate than regular input tokens (typically 75-90% cheaper)
>
> - **Improved Performance**: Reusing cached content reduces processing time for large contexts
>
> - **Consistency**: Same cached context ensures consistent responses across multiple requests

### 缓存要求（Cache Requirements）

- 最小缓存大小：32,768 个 token（约 25,000 个单词）

- 最长缓存时长：默认 1 小时（可通过 TTL 配置）

- 缓存内容必须包含系统指令或对话历史之一

> [!quote]- 英文原文
> - Minimum cache size: 32,768 tokens (approximately 25,000 words)
>
> - Maximum cache duration: 1 hour by default (configurable via TTL)
>
> - Cached content must include either system instructions or conversation history

### 使用缓存内容服务（Using Cached Content Service）

Spring AI 提供 `GoogleGenAiCachedContentService` 用于以编程方式管理缓存。使用 Spring Boot 自动配置时，该服务会被自动配置。

> [!quote]- 英文原文
> Spring AI provides `GoogleGenAiCachedContentService` for programmatic cache management. The service is automatically configured when using the Spring Boot auto-configuration.

#### 创建缓存内容（Creating Cached Content）

```java
@Autowired
private GoogleGenAiCachedContentService cachedContentService;

// Create cached content with a large document
String largeDocument = "... your large context here (>32k tokens) ...";

CachedContentRequest request = CachedContentRequest.builder()
    .model("gemini-2.5-flash")
    .contents(List.of(
        Content.builder()
            .role("user")
            .parts(List.of(Part.fromText(largeDocument)))
            .build()
    ))
    .displayName("My Large Document Cache")
    .ttl(Duration.ofHours(1))
    .build();

GoogleGenAiCachedContent cachedContent = cachedContentService.create(request);
String cacheName = cachedContent.getName(); // Save this for reuse
```

#### 在聊天请求中使用缓存内容（Using Cached Content in Chat Requests）

创建缓存内容后，在聊天请求中引用它：

> [!quote]- 英文原文
> Once you’ve created cached content, reference it in your chat requests:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Summarize the key points from the document",
        GoogleGenAiChatOptions.builder()
            .useCachedContent(true)
            .cachedContentName(cacheName) // Use the cached content name
            .build()
    ));
```

或者通过配置属性：

> [!quote]- 英文原文
> Or via configuration properties:

```application.properties
spring.ai.google.genai.chat.use-cached-content=true
spring.ai.google.genai.chat.cached-content-name=cachedContent/your-cache-name
```

#### 管理缓存内容（Managing Cached Content）

`GoogleGenAiCachedContentService` 提供全面的缓存管理功能：

> [!quote]- 英文原文
> The `GoogleGenAiCachedContentService` provides comprehensive cache management:

```java
// Retrieve cached content
GoogleGenAiCachedContent content = cachedContentService.get(cacheName);

// Update cache TTL
CachedContentUpdateRequest updateRequest = CachedContentUpdateRequest.builder()
    .ttl(Duration.ofHours(2))
    .build();
GoogleGenAiCachedContent updated = cachedContentService.update(cacheName, updateRequest);

// List all cached content
List<GoogleGenAiCachedContent> allCaches = cachedContentService.listAll();

// Delete cached content
boolean deleted = cachedContentService.delete(cacheName);

// Extend cache TTL
GoogleGenAiCachedContent extended = cachedContentService.extendTtl(cacheName, Duration.ofMinutes(30));

// Cleanup expired caches
int removedCount = cachedContentService.cleanupExpired();
```

#### 异步操作（Asynchronous Operations）

所有操作都有异步变体：

> [!quote]- 英文原文
> All operations have asynchronous variants:

```java
CompletableFuture<GoogleGenAiCachedContent> futureCache =
    cachedContentService.createAsync(request);

CompletableFuture<GoogleGenAiCachedContent> futureGet =
    cachedContentService.getAsync(cacheName);

CompletableFuture<Boolean> futureDelete =
    cachedContentService.deleteAsync(cacheName);
```

### 自动缓存（Auto-Caching）

> [!note] 说明
> `autoCacheThreshold` 和 `autoCacheTtl` 选项，以及 `spring.ai.google.genai.chat.auto-cache-threshold` 和 `spring.ai.google.genai.chat.auto-cache-ttl` 属性，目前会被接受但尚未生效：聊天模型不会自动缓存提示词。请如上所示显式创建缓存内容，并使用 `cachedContentName` 引用它。

> [!quote]- 英文原文
> The `autoCacheThreshold` and `autoCacheTtl` options, and the `spring.ai.google.genai.chat.auto-cache-threshold` and `spring.ai.google.genai.chat.auto-cache-ttl` properties, are accepted but not applied yet: the chat model does not cache prompts automatically. Create the cached content explicitly, as shown above, and reference it with `cachedContentName`.

### 监控缓存使用情况（Monitoring Cache Usage）

缓存内容包含可通过服务访问的使用情况元数据：

> [!quote]- 英文原文
> Cached content includes usage metadata accessible via the service:

```java
GoogleGenAiCachedContent content = cachedContentService.get(cacheName);

// Check if cache is expired
boolean expired = content.isExpired();

// Get remaining TTL
Duration remaining = content.getRemainingTtl();

// Get usage metadata
CachedContentUsageMetadata metadata = content.getUsageMetadata();
if (metadata != null) {
    System.out.println("Total tokens: " + metadata.totalTokenCount().orElse(0));
}
```

### 最佳实践（Best Practices）

1. **缓存生命周期**：根据用例设置合适的 TTL。频繁变化的内容使用较短的 TTL，静态内容使用较长的 TTL。

2. **缓存命名**：使用描述性的显示名称，以便轻松识别缓存内容。

3. **清理**：定期清理过期的缓存，以保持井然有序。

4. **Token 阈值**：只缓存超过最小阈值（32,768 个 token）的内容。

5. **成本优化**：在多个请求之间复用缓存内容，以最大化成本节省。

> [!quote]- 英文原文
> 1. **Cache Lifetime**: Set appropriate TTL based on your use case. Shorter TTLs for frequently changing content, longer for static content.
>
> 2. **Cache Naming**: Use descriptive display names to identify cached content easily.
>
> 3. **Cleanup**: Periodically clean up expired caches to maintain organization.
>
> 4. **Token Threshold**: Only cache content that exceeds the minimum threshold (32,768 tokens).
>
> 5. **Cost Optimization**: Reuse cached content across multiple requests to maximize cost savings.

### 配置示例（Configuration Example）

完整配置示例：

> [!quote]- 英文原文
> Complete configuration example:

 ```application.properties
 # Use a specific cached content
 spring.ai.google.genai.chat.use-cached-content=true
 spring.ai.google.genai.chat.cached-content-name=cachedContent/my-cache-123
 ```

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-google-genai` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-google-genai` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加 `application.properties` 文件，以启用并配置 Google GenAI 聊天模型：

> [!quote]- 英文原文
> Add a `application.properties` file, under the `src/main/resources` directory, to enable and configure the Google GenAI chat model:

### 使用 Gemini Developer API（API 密钥）（Using Gemini Developer API (API Key)）

```application.properties
spring.ai.google.genai.api-key=YOUR_API_KEY
spring.ai.google.genai.chat.model=gemini-2.5-flash
spring.ai.google.genai.chat.temperature=0.5
```

### 使用 Vertex AI（Using Vertex AI）

```application.properties
spring.ai.google.genai.project-id=PROJECT_ID
spring.ai.google.genai.location=LOCATION
spring.ai.google.genai.chat.model=gemini-2.5-flash
spring.ai.google.genai.chat.temperature=0.5
```

> [!tip] 提示
> 将 `project-id` 替换为你的 Google Cloud 项目 ID，`location` 则是 Google Cloud 区域，例如 `us-central1`、`europe-west1` 等……

> [!quote]- 英文原文
> Replace the `project-id` with your Google Cloud Project ID and `location` is Google Cloud Region like `us-central1`, `europe-west1`, etc…​

> [!note] 说明
> 每个模型都有自己的一组受支持区域，你可以在模型页面中找到受支持区域的列表。

> [!quote]- 英文原文
> Each model has its own set of supported regions, you can find the list of supported regions in the model page.

这将创建一个 `GoogleGenAiChatModel` 实现，你可以将其注入到你的类中。以下是一个使用该聊天模型进行文本生成的简单 `@Controller` 类示例。

> [!quote]- 英文原文
> This will create a `GoogleGenAiChatModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the chat model for text generations.

```java
@RestController
public class ChatController {

    private final GoogleGenAiChatModel chatModel;

    @Autowired
    public ChatController(GoogleGenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", this.chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
	public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return this.chatModel.stream(prompt);
    }
}
```

## 手动配置（Manual Configuration）

[GoogleGenAiChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai/src/main/java/org/springframework/ai/google/genai/GoogleGenAiChatModel.java) 实现了 `ChatModel`，并使用 `com.google.genai.Client` 连接到 Google GenAI 服务。

> [!quote]- 英文原文
> The [GoogleGenAiChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai/src/main/java/org/springframework/ai/google/genai/GoogleGenAiChatModel.java) implements the `ChatModel` and uses the `com.google.genai.Client` to connect to the Google GenAI service.

将 `spring-ai-google-genai` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-google-genai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-google-genai</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-google-genai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `GoogleGenAiChatModel`，并使用它进行文本生成：

> [!quote]- 英文原文
> Next, create a `GoogleGenAiChatModel` and use it for text generations:

### 使用 API 密钥（Using API Key）

```java
Client genAiClient = Client.builder()
    .apiKey(System.getenv("GOOGLE_API_KEY"))
    .httpOptions(HttpOptions.builder().apiVersion("v1beta").build())
    .build();

var chatModel = GoogleGenAiChatModel.builder()
    .genAiClient(genAiClient)
    .options(GoogleGenAiChatOptions.builder()
        .model(GoogleGenAiChatModel.ChatModel.GEMINI_2_5_FLASH)
        .temperature(0.4)
        .build())
    .build();

ChatResponse response = chatModel.call(
    new Prompt("Generate the names of 5 famous pirates."));
```

> [!note] 说明
> 为针对 Gemini Developer API 构建的客户端设置 `v1beta` API 版本。Google GenAI SDK 默认使用 `v1`，即该 API 的稳定版本；在撰写本文时，它不支持函数调用和 JSON 输出，也不提供上下文缓存或预览模型。自动配置的客户端已经使用 `v1beta`，除非 SDK 的 `GOOGLE_GENAI_API_VERSION` 环境变量指定了其他版本。该变量同样适用于 Vertex AI 客户端，因此首选其值 `beta`，它会为每种 API 选择 beta 版本。

> [!quote]- 英文原文
> Set the `v1beta` API version on a client that you build for the Gemini Developer API. The Google GenAI SDK defaults to `v1`, the stable version of the API, which at the time of writing rejects function calling and JSON output, and doesn’t serve context caching or the preview models. The auto-configured client already uses `v1beta`, unless the `GOOGLE_GENAI_API_VERSION` environment variable of the SDK names another version. That variable applies to the Vertex AI clients too, so prefer its value `beta`, which selects the beta version of each API.

### 使用 Vertex AI（Using Vertex AI）

```java
Client genAiClient = Client.builder()
    .project(System.getenv("GOOGLE_CLOUD_PROJECT"))
    .location(System.getenv("GOOGLE_CLOUD_LOCATION"))
    .vertexAI(true)
    .build();

var chatModel = GoogleGenAiChatModel.builder()
    .genAiClient(genAiClient)
    .options(GoogleGenAiChatOptions.builder()
        .model(GoogleGenAiChatModel.ChatModel.GEMINI_2_5_FLASH)
        .temperature(0.4)
        .build())
    .build();

ChatResponse response = chatModel.call(
    new Prompt("Generate the names of 5 famous pirates."));
```

`GoogleGenAiChatOptions` 提供聊天请求的配置信息。`GoogleGenAiChatOptions.Builder` 是流畅式选项构建器。

> [!quote]- 英文原文
> The `GoogleGenAiChatOptions` provides the configuration information for the chat requests. The `GoogleGenAiChatOptions.Builder` is fluent options builder.

## 从 Vertex AI Gemini 迁移（Migration from Vertex AI Gemini）

如果你之前使用的是 Vertex AI Gemini 实现（`spring-ai-vertex-ai-gemini`），该实现已被移除，请迁移到 Google GenAI：

> [!quote]- 英文原文
> If you were previously using the Vertex AI Gemini implementation (`spring-ai-vertex-ai-gemini`), which has been removed, migrate to Google GenAI:

主要差异：

1. **SDK**：Google GenAI 使用新的 `com.google.genai.Client`，而不是 `com.google.cloud.vertexai.VertexAI`

2. **身份验证**：同时支持 API 密钥和 Google Cloud 凭据（Vertex AI 模式）

3. **包名**：类位于 `org.springframework.ai.google.genai`，而不是 `org.springframework.ai.vertexai.gemini`

4. **属性前缀**：使用 `spring.ai.google.genai`，而不是 `spring.ai.vertex.ai.gemini`

> [!quote]- 英文原文
> Key Differences:
>
> 1. **SDK**: Google GenAI uses the new `com.google.genai.Client` instead of `com.google.cloud.vertexai.VertexAI`
>
> 2. **Authentication**: Supports both API key and Google Cloud credentials (Vertex AI mode)
>
> 3. **Package Names**: Classes are in `org.springframework.ai.google.genai` instead of `org.springframework.ai.vertexai.gemini`
>
> 4. **Property Prefix**: Uses `spring.ai.google.genai` instead of `spring.ai.vertex.ai.gemini`

Google GenAI 既支持使用 API 密钥进行快速原型设计，也支持通过 Google Cloud 凭据并借助 Vertex AI 进行生产部署。

> [!quote]- 英文原文
> Google GenAI supports both quick prototyping with API keys and production deployments using Vertex AI through Google Cloud credentials.

## 底层 Java 客户端（Low-level Java Client）

Google GenAI 实现构建在新的 Google GenAI Java SDK 之上，该 SDK 为访问 Gemini 模型提供了现代、精简的 API。

> [!quote]- 英文原文
> The Google GenAI implementation is built on the new Google GenAI Java SDK, which provides a modern, streamlined API for accessing Gemini models.

**来源**：[Google GenAI Chat](https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20
