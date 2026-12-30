---
title: OpenAI 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/chat.html
source_title: OpenAI Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI 聊天（OpenAI Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 OpenAI（ChatGPT 背后的公司）提供的各种 AI 语言模型。OpenAI 打造了业界领先的文本生成模型和嵌入模型，对激发人们对 AI 驱动文本生成的兴趣起到了关键作用。

> [!quote]- 英文原文
> Spring AI supports the various AI language models from OpenAI, the company behind ChatGPT, which has been instrumental in sparking interest in AI-driven text generation thanks to its creation of industry-leading text generation models and embeddings.

> [!note] 说明
> Spring AI 对所有 OpenAI 模型都使用官方 `openai-java` SDK。如果你要从使用 Spring AI OpenAI 客户端的版本升级，请参阅 [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK 过渡]]。如有任何问题，请在 [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues) 报告。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK for all OpenAI models.
> If you are upgrading from a version that used the Spring AI OpenAI client, see [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK Transition]].
> Report any issues at [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues).

## 前置条件（Prerequisites）

你需要先在 OpenAI 创建一个 API，以便访问 ChatGPT 模型。

> [!quote]- 英文原文
> You will need to create an API with OpenAI to access ChatGPT models.

在 [OpenAI 注册页面](https://platform.openai.com/signup) 创建账户，并在 [API 密钥页面](https://platform.openai.com/account/api-keys) 生成令牌。

> [!quote]- 英文原文
> Create an account at [OpenAI signup page](https://platform.openai.com/signup) and generate the token on the [API Keys page](https://platform.openai.com/account/api-keys).

Spring AI 项目定义了一个名为 `spring.ai.openai.api-key` 的配置属性，你应将其设置为从 openai.com 获取的 `API Key` 的值。

> [!quote]- 英文原文
> The Spring AI project defines a configuration property named `spring.ai.openai.api-key` that you should set to the value of the `API Key` obtained from openai.com.

你可以在 `application.properties` 文件中设置该配置属性：

> [!quote]- 英文原文
> You can set this configuration property in your `application.properties` file:

```properties
spring.ai.openai.api-key=<your-openai-api-key>
```

为了在处理 API 密钥等敏感信息时获得更高的安全性，你可以使用 Spring 表达式语言（SpEL）引用自定义环境变量：

> [!quote]- 英文原文
> For enhanced security when handling sensitive information like API keys, you can use Spring Expression Language (SpEL) to reference a custom environment variable:

  ```yaml
  # In application.yml
  spring:
    ai:
      openai:
        api-key: ${OPENAI_API_KEY}
  ```

  ```bash
  # In your environment or .env file
  export OPENAI_API_KEY=<your-openai-api-key>
  ```

你也可以在应用程序代码中以编程方式设置该配置：

> [!quote]- 英文原文
> You can also set this configuration programmatically in your application code:

```java
// Retrieve API key from a secure source or environment variable
String apiKey = System.getenv("OPENAI_API_KEY");
```

### 连接详情（Connection Details）

基础 URL 和 API 密钥通过 Spring Boot 的 `ConnectionDetails` bean（类型为 `OpenAiConnectionDetails`）解析。默认情况下，该 bean 由 `spring.ai.openai.base-url` 和 `spring.ai.openai.api-key` 属性提供支持。若要针对运行在容器中的 OpenAI 兼容模型服务器（例如通过 Testcontainers 或 Docker Compose）进行开发或测试，可以声明你自己的 `OpenAiConnectionDetails` bean 并指向该容器。它会取代上述两个属性，而 `spring.ai.openai.chat.base-url` 和 `spring.ai.openai.chat.api-key` 等模型级覆盖仍然优先。

> [!quote]- 英文原文
> The base URL and API key are resolved through a Spring Boot `ConnectionDetails` bean of type `OpenAiConnectionDetails`.
> By default, the bean is backed by the `spring.ai.openai.base-url` and `spring.ai.openai.api-key` properties.
> To develop or test against an OpenAI-compatible model server running in a container (for example via Testcontainers or Docker Compose), declare your own `OpenAiConnectionDetails` bean pointing at the container.
> It supersedes those two properties, while the model-level overrides such as `spring.ai.openai.chat.base-url` and `spring.ai.openai.chat.api-key` still take precedence.

```java
@TestConfiguration(proxyBeanMethods = false)
class OpenAiContainerConfiguration {

    @Bean
    OpenAiConnectionDetails openAiConnectionDetails(GenericContainer<?> modelServer) {
        return new OpenAiConnectionDetails() {

            @Override
            public String getBaseUrl() {
                return "http://" + modelServer.getHost() + ":" + modelServer.getFirstMappedPort() + "/v1";
            }

            @Override
            public String getApiKey() {
                return "";
            }

        };
    }

}
```

空 API 密钥会禁用认证，这正是大多数本地 OpenAI 兼容服务器的预期行为。

> [!quote]- 英文原文
> An empty API key disables authentication, which is what most local OpenAI-compatible servers expect.

### 添加仓库与 BOM（Add Repositories and BOM）

Spring AI 构件发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅 [[Project Setup#构件仓库（Artifact Repositories）|构件仓库]] 一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories.
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为便于依赖管理，Spring AI 提供了一个 BOM（物料清单），以确保整个项目中使用一致的 Spring AI 版本。请参阅 [[Project Setup#依赖管理（Dependency Management）|依赖管理]] 一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project.
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 OpenAI Chat Client 提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenAI Chat Client.
> To enable it add the following dependency to your project’s Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

> [!tip] 提示
> 请参阅 [[Project Setup#依赖管理（Dependency Management）|依赖管理]] 一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 聊天属性（Chat Properties）

#### 重试属性（Retry Properties）

OpenAI 模块不使用 `spring.ai.retry` 属性。OpenAI Java SDK 会自行重试失败的请求：要为所有 OpenAI 模型设置重试次数，请设置 `spring.ai.openai.max-retries`（默认 `3`）；若只针对此模型，则设置 `spring.ai.openai.chat.max-retries`。使用 Spring AI 重试机制的提供方，请参阅[[Retry|重试]]。

> [!quote]- 英文原文
> The OpenAI module does not use the `spring.ai.retry` properties.
> The OpenAI Java SDK retries failed requests itself: set `spring.ai.openai.max-retries` (default `3`) for all OpenAI models, or `spring.ai.openai.chat.max-retries` for this model only.
> See [[Retry]] for the providers that use the Spring AI retry.

#### 连接属性（Connection Properties）

前缀 `spring.ai.openai` 是用作连接 OpenAI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai` is used as the property prefix that lets you connect to OpenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.openai.base-url` | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| `spring.ai.openai.api-key` | API 密钥 | - |
| `spring.ai.openai.organization-id` | （可选）指定用于 API 请求的组织。 | - |
| `spring.ai.openai.timeout` | OpenAI 客户端的请求超时时间。 | 60 秒 |
| `spring.ai.openai.max-retries` | OpenAI 客户端的最大重试次数。 | 3 |
| `spring.ai.openai.proxy` | OpenAI 客户端的代理设置。 | - |
| `spring.ai.openai.custom-headers` | 要添加到 OpenAI 客户端请求的自定义 HTTP 头。 | 空 |
| `spring.ai.openai.connection-pool-metrics-enabled` | 是否为底层 OkHttp 客户端启用连接池指标。 | false |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.openai.base-url | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | spring.ai.openai.api-key | The API Key | - |
> | spring.ai.openai.organization-id | Optionally, you can specify which organization to use for an API request. | - |
> | spring.ai.openai.timeout | Request timeout for the OpenAI client. | 60 sec. |
> | spring.ai.openai.max-retries | Maximum number of retries for the OpenAI client. | 3 |
> | spring.ai.openai.proxy | Proxy settings for the OpenAI client. | - |
> | spring.ai.openai.custom-headers | Custom HTTP headers to add to OpenAI client requests. | empty |
> | spring.ai.openai.connection-pool-metrics-enabled | Whether to enable connection pool metrics for the underlying OkHttp client. | false |

> [!tip] 提示
> 对于隶属多个组织（或通过旧版用户 API 密钥访问其项目）的用户，你可以选择指定用于 API 请求的组织和项目。这些 API 请求的用量将计入所指定组织和项目的用量。

> [!quote]- 英文原文
> For users that belong to multiple organizations (or are accessing their projects through their legacy user API key), you can optionally specify which organization and project is used for an API request.
> Usage from these API requests will count as usage for the specified organization and project.

#### User-Agent 请求头（User-Agent Header）

Spring AI 会自动在所有发往 OpenAI 的请求中发送 `User-Agent: spring-ai` 头。这有助于 OpenAI 识别来自 Spring AI 的请求，以便进行分析和支持。该请求头会自动发送，Spring AI 用户无需进行任何配置。

> [!quote]- 英文原文
> Spring AI automatically sends a `User-Agent: spring-ai` header with all requests to OpenAI.
> This helps OpenAI identify requests originating from Spring AI for analytics and support purposes.
> This header is sent automatically and requires no configuration from Spring AI users.

如果你是构建 OpenAI 兼容服务的 API 提供方，可以通过读取服务器入站请求中的 `User-Agent` HTTP 头来跟踪 Spring AI 的使用情况。

> [!quote]- 英文原文
> If you are an API provider building an OpenAI-compatible service, you can track Spring AI usage by reading the `User-Agent` HTTP header from incoming requests on your server.

#### 配置属性（Configuration Properties）

> [!note] 说明
> 现在，聊天自动配置的启用与禁用通过以 `spring.ai.model.chat` 为前缀的顶层属性进行配置。
>
> 启用：spring.ai.model.chat=openai（默认已启用）
>
> 禁用：spring.ai.model.chat=none（或任何与 openai 不匹配的值）
>
> 这一改动是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the chat auto-configurations are now configured via top level properties with the prefix `spring.ai.model.chat`.
>
> To enable, spring.ai.model.chat=openai (It is enabled by default)
>
> To disable, spring.ai.model.chat=none (or any value which doesn’t match openai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.openai.chat` 是用于配置 OpenAI 聊天模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai.chat` is the property prefix that lets you configure the chat model implementation for OpenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.chat` | 启用 OpenAI 聊天模型。 | `openai` |
| `spring.ai.openai.chat.api` | `ChatModel` bean 所使用的 OpenAI 端点：`chat-completions` 创建 `OpenAiChatModel`，`responses` 创建 `OpenAiResponsesChatModel`（参见 [[Responses API]]）。 | `chat-completions` |
| `spring.ai.openai.chat.base-url` | 可选的覆盖项，用于覆盖 `spring.ai.openai.base-url` 属性，以提供聊天专用的 URL。 | - |
| `spring.ai.openai.chat.api-key` | 可选的覆盖项，用于覆盖 `spring.ai.openai.api-key`，以提供聊天专用的 API 密钥。 | - |
| `spring.ai.openai.chat.organization-id` | （可选）指定用于 API 请求的组织。 | - |
| `spring.ai.openai.chat.model` | 要使用的 OpenAI 聊天模型名称。你可以从 `gpt-5.4-mini`、`gpt-5.4`、`gpt-6-luna` 等模型中选择。更多信息请参阅[模型](https://platform.openai.com/docs/models)页面。 | `gpt-5.4-mini` |
| `spring.ai.openai.chat.temperature` | 用于采样的温度，控制生成补全内容表面上的创造力。值越高，输出越随机；值越低，结果越集中和确定。不建议在同一次补全请求中同时修改 `temperature` 和 `top_p`，因为这两个设置的交互作用难以预测。 | - |
| `spring.ai.openai.chat.frequency-penalty` | 介于 -2.0 和 2.0 之间的数值。正值会基于 token 在目前文本中已有的出现频率对其进行惩罚，从而降低模型逐字重复相同文本行的可能性。 | - |
| `spring.ai.openai.chat.logit-bias` | 修改指定 token 出现在补全内容中的可能性。 | - |
| `spring.ai.openai.chat.logprobs` | 是否返回输出 token 的对数概率。 | - |
| `spring.ai.openai.chat.top-logprobs` | 在每个 token 位置返回的最可能 token 的数量，范围为 0 到 20，并附带每个 token 的对数概率。需要设置 `logprobs=true`。 | - |
| `spring.ai.openai.chat.max-tokens` | 聊天补全中要生成的最大 token 数。输入 token 与生成 token 的总长度受模型上下文长度的限制。OpenAI 已弃用该参数，改用 `max-completion-tokens`。**不能用于推理模型**。**与 maxCompletionTokens 互斥**——同时设置两者会导致 API 错误。 | - |
| `spring.ai.openai.chat.max-completion-tokens` | 一次补全可生成的 token 数上限，包括可见输出 token 和推理 token。**推理模型必需**，其中包括当前的 GPT-5 和 GPT-6 模型。**与 maxTokens 互斥**——同时设置两者会导致 API 错误。 | - |
| `spring.ai.openai.chat.n` | 为每条输入消息生成的聊天补全候选项数量。请注意，你会根据所有候选项生成的 token 总数计费。请将 `n` 保持为 1 以尽量降低成本。 | - |
| `spring.ai.openai.chat.store` | 是否存储此聊天补全请求的输出，以供我们的模型使用 | - |
| `spring.ai.openai.chat.metadata` | 开发者定义的标签和值，用于在聊天补全仪表板中筛选补全内容 | 空 map |
| `spring.ai.openai.chat.output-modalities` | 你希望模型为此请求生成的输出类型。大多数模型都能生成文本，这也是默认值。<br>`gpt-audio-1.5` 模型还可用于生成音频。要请求该模型同时生成文本和音频响应，可使用：`text`、`audio`。不支持流式传输。 | - |
| `spring.ai.openai.chat.output-audio` | 用于生成音频的音频参数。当通过 `output-modalities`：`audio` 请求音频输出时为必需项。需要 `gpt-audio-1.5` 模型，且不支持流式补全。 | - |
| `spring.ai.openai.chat.presence-penalty` | 介于 -2.0 和 2.0 之间的数值。正值会根据 token 是否已在目前文本中出现对其进行惩罚，从而提高模型谈论新话题的可能性。 | - |
| `spring.ai.openai.chat.response-format.type` | `JSON_OBJECT` 类型启用 JSON 模式，保证模型生成的消息是有效的 JSON。<br>`JSON_SCHEMA` 类型启用[结构化输出](https://platform.openai.com/docs/guides/structured-outputs)，保证模型符合你提供的 JSON schema。`JSON_SCHEMA` 类型还需要设置 `response-format.json-schema` 属性。 | - |
| `spring.ai.openai.chat.response-format.json-schema` | 响应格式的 JSON schema。仅适用于 `response-format.type=JSON_SCHEMA` | - |
| `spring.ai.openai.chat.response-format.strict` | 响应格式对 JSON schema 的遵循严格程度。仅适用于 `response-format.type=JSON_SCHEMA` | `true` |
| `spring.ai.openai.chat.seed` | 此功能处于 Beta 阶段。如果指定，系统将尽最大努力进行确定性采样，使得使用相同 seed 和参数的重复请求返回相同的结果。 | - |
| `spring.ai.openai.chat.stop` | 最多 4 个序列，API 到达这些序列后停止生成后续 token。 | - |
| `spring.ai.openai.chat.stream-options.include-usage` | 流式响应是否报告 token 用量。未设置任何 `stream-options` 属性时，流式请求会包含用量；一旦设置了其中一个属性，未设置的标志会被视为 `false`。 | - |
| `spring.ai.openai.chat.stream-options.include-obfuscation` | 流式响应是否携带 OpenAI 为规范化负载大小而添加的混淆字段。 | - |
| `spring.ai.openai.chat.top-p` | 与温度采样不同的另一种采样方式，称为核采样（nucleus sampling）：模型会考虑概率质量等于 `top_p` 的 token 结果。因此 0.1 表示只考虑组成前 10% 概率质量的 token。我们通常建议修改此项或 `temperature`，但不要同时修改两者。 | - |
| `spring.ai.openai.chat.tool-choice` | 控制模型调用哪个函数（如果有）。`none` 表示模型不会调用函数，而是生成一条消息。`auto` 表示模型可以在生成消息或调用函数之间选择。通过 `{"type: "function", "function": {"name": "my_function"}}` 指定某个特定函数会强制模型调用该函数。没有函数时默认值为 `none`；存在函数时默认值为 `auto`。 | - |
| `spring.ai.openai.chat.user` | 代表最终用户的唯一标识符，可帮助 OpenAI 监控和检测滥用行为。 | - |
| `spring.ai.openai.chat.parallel-tool-calls` | 是否在工具使用期间启用[并行函数调用](https://developers.openai.com/api/docs/guides/function-calling#parallel-function-calling)。 | - |
| `spring.ai.openai.chat.reasoning-effort` | 控制支持该参数的模型的推理强度。该值会转发给 OpenAI Chat Completions API；请只使用所选模型支持的值。对于在启用推理时不支持函数工具的模型，请将其设为 `none`，或使用兼容的 API/模型组合。 | - |
| `spring.ai.openai.chat.verbosity` | 限制响应的冗长程度，适用于支持该参数的模型（例如 GPT-5）：`low`、`medium` 或 `high`。 | - |
| `spring.ai.openai.chat.prompt-cache-key` | OpenAI 用于优化相似请求缓存命中率的缓存键。可改善延迟并降低成本。它取代了已弃用的 `user` 字段用于缓存。[了解更多](https://platform.openai.com/docs/guides/prompt-caching)。 | - |
| `spring.ai.openai.chat.custom-headers` | 添加到聊天补全请求的可选 HTTP 头。若要覆盖 `api-key`，需要使用 `Authorization` 头键，并且键值必须带有 `Bearer` 前缀。 | - |
| `spring.ai.openai.chat.service-tier` | 指定用于处理请求的[处理类型](https://platform.openai.com/docs/api-reference/responses/create#responses_create-service_tier)。 | - |
| `spring.ai.openai.chat.extra-body` | 要包含在请求中的附加参数。接受任意键值对，它们会被展平到 JSON 请求的顶层。适用于支持标准 OpenAI API 之外参数的 OpenAI 兼容服务器（vLLM、Ollama 等）。官方 OpenAI API 会以 400 错误拒绝未知参数。详情请参阅[[OpenAI-Compatible Endpoints]]。 | - |
| `spring.ai.openai.chat.replay-reasoning-content` | 是否将上一条助手消息的推理内容作为下一次请求的 `reasoning_content` 属性发回。DeepSeek 的思考模式等 OpenAI 兼容推理端点需要该属性，并会拒绝不带它的请求；而 Groq 等其他端点则会拒绝该属性本身。对后者请设为 `false`。默认情况下，只要存在就会回放。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Enable OpenAI chat model. | openai |
> | spring.ai.openai.chat.api | The OpenAI endpoint that the `ChatModel` bean uses: `chat-completions` creates an `OpenAiChatModel`, `responses` creates an `OpenAiResponsesChatModel` (see [[Responses API]]). | `chat-completions` |
> | spring.ai.openai.chat.base-url | Optional override for the `spring.ai.openai.base-url` property to provide a chat-specific URL. | - |
> | spring.ai.openai.chat.api-key | Optional override for the `spring.ai.openai.api-key` to provide a chat-specific API Key. | - |
> | spring.ai.openai.chat.organization-id | Optionally, you can specify which organization to use for an API request. | - |
> | spring.ai.openai.chat.model | Name of the OpenAI chat model to use. You can select between models such as: `gpt-5.4-mini`, `gpt-5.4`, `gpt-6-luna`, and more. See the [models](https://platform.openai.com/docs/models) page for more information. | `gpt-5.4-mini` |
> | spring.ai.openai.chat.temperature | The sampling temperature to use that controls the apparent creativity of generated completions. Higher values will make output more random while lower values will make results more focused and deterministic. It is not recommended to modify `temperature` and `top_p` for the same completions request as the interaction of these two settings is difficult to predict. | - |
> | spring.ai.openai.chat.frequency-penalty | Number between -2.0 and 2.0. Positive values penalize new tokens based on their existing frequency in the text so far, decreasing the model’s likelihood to repeat the same line verbatim. | - |
> | spring.ai.openai.chat.logit-bias | Modify the likelihood of specified tokens appearing in the completion. | - |
> | spring.ai.openai.chat.logprobs | Whether to return the log probabilities of the output tokens. | - |
> | spring.ai.openai.chat.top-logprobs | The number of most likely tokens, between 0 and 20, to return at each token position, each with its log probability. Requires `logprobs=true`. | - |
> | spring.ai.openai.chat.max-tokens | The maximum number of tokens to generate in the chat completion. The total length of input tokens and generated tokens is limited by the model’s context length. OpenAI deprecated it in favor of `max-completion-tokens`. **Cannot be used with reasoning models**. **Mutually exclusive with maxCompletionTokens** - setting both will result in an API error. | - |
> | spring.ai.openai.chat.max-completion-tokens | An upper bound for the number of tokens that can be generated for a completion, including visible output tokens and reasoning tokens. **Required for reasoning models**, which include the current GPT-5 and GPT-6 models. **Mutually exclusive with maxTokens** - setting both will result in an API error. | - |
> | spring.ai.openai.chat.n | How many chat completion choices to generate for each input message. Note that you will be charged based on the number of generated tokens across all of the choices. Keep `n` as 1 to minimize costs. | - |
> | spring.ai.openai.chat.store | Whether to store the output of this chat completion request for use in our model | - |
> | spring.ai.openai.chat.metadata | Developer-defined tags and values used for filtering completions in the chat completion dashboard | empty map |
> | spring.ai.openai.chat.output-modalities | Output types that you would like the model to generate for this request. Most models are capable of generating text, which is the default. The `gpt-audio-1.5` model can also be used to generate audio. To request that this model generate both text and audio responses, you can use: `text`, `audio`. Not supported for streaming. | - |
> | spring.ai.openai.chat.output-audio | Audio parameters for the audio generation. Required when audio output is requested with `output-modalities`: `audio`. Requires the `gpt-audio-1.5` model and is not supported for streaming completions. | - |
> | spring.ai.openai.chat.presence-penalty | Number between -2.0 and 2.0. Positive values penalize new tokens based on whether they appear in the text so far, increasing the model’s likelihood to talk about new topics. | - |
> | spring.ai.openai.chat.response-format.type | The `JSON_OBJECT` type enables JSON mode, which guarantees the message the model generates is valid JSON. The `JSON_SCHEMA` type enables [Structured Outputs](https://platform.openai.com/docs/guides/structured-outputs) which guarantees the model will match your supplied JSON schema. The `JSON_SCHEMA` type requires setting the `response-format.json-schema` property as well. | - |
> | spring.ai.openai.chat.response-format.json-schema | Response format JSON schema. Applicable only for `response-format.type=JSON_SCHEMA` | - |
> | spring.ai.openai.chat.response-format.strict | Response format JSON schema adherence strictness. Applicable only for `response-format.type=JSON_SCHEMA` | `true` |
> | spring.ai.openai.chat.seed | This feature is in Beta. If specified, our system will make a best effort to sample deterministically, such that repeated requests with the same seed and parameters should return the same result. | - |
> | spring.ai.openai.chat.stop | Up to 4 sequences where the API will stop generating further tokens. | - |
> | spring.ai.openai.chat.stream-options.include-usage | Whether a streaming response reports the token usage. When no `stream-options` property is set, streaming requests include the usage; once one is set, an unset flag counts as `false`. | - |
> | spring.ai.openai.chat.stream-options.include-obfuscation | Whether streaming responses carry the obfuscation field that OpenAI adds to normalize payload sizes. | - |
> | spring.ai.openai.chat.top-p | An alternative to sampling with temperature, called nucleus sampling, where the model considers the results of the tokens with `top_p` probability mass. So 0.1 means only the tokens comprising the top 10% probability mass are considered. We generally recommend altering this or `temperature` but not both. | - |
> | spring.ai.openai.chat.tool-choice | Controls which (if any) function is called by the model. `none` means the model will not call a function and instead generates a message. `auto` means the model can pick between generating a message or calling a function. Specifying a particular function via `{"type: "function", "function": {"name": "my_function"}}` forces the model to call that function. `none` is the default when no functions are present. `auto` is the default if functions are present. | - |
> | spring.ai.openai.chat.user | A unique identifier representing your end-user, which can help OpenAI to monitor and detect abuse. | - |
> | spring.ai.openai.chat.parallel-tool-calls | Whether to enable [parallel function calling](https://developers.openai.com/api/docs/guides/function-calling#parallel-function-calling) during tool use. | - |
> | spring.ai.openai.chat.reasoning-effort | Controls the reasoning effort for models that support it. The value is forwarded to the OpenAI Chat Completions API; use only values supported by the selected model. For models that do not support function tools when reasoning is enabled, set this to `none` or use a compatible API/model combination. | - |
> | spring.ai.openai.chat.verbosity | Constrains how verbose the response is, for models that support it, such as GPT-5: `low`, `medium` or `high`. | - |
> | spring.ai.openai.chat.prompt-cache-key | A cache key used by OpenAI to optimize cache hit rates for similar requests. Improves latency and reduces costs. Replaces the deprecated `user` field for caching purposes. [Learn more](https://platform.openai.com/docs/guides/prompt-caching). | - |
> | spring.ai.openai.chat.custom-headers | Optional HTTP headers to be added to the chat completion request. To override the `api-key` you need to use an `Authorization` header key, and you have to prefix the key value with the `Bearer` prefix. | - |
> | spring.ai.openai.chat.service-tier | Specifies the [processing type](https://platform.openai.com/docs/api-reference/responses/create#responses_create-service_tier) used for serving the request. | - |
> | spring.ai.openai.chat.extra-body | Additional parameters to include in the request. Accepts any key-value pairs that are flattened to the top level of the JSON request. Intended for use with OpenAI-compatible servers (vLLM, Ollama, etc.) that support parameters beyond the standard OpenAI API. The official OpenAI API rejects unknown parameters with a 400 error. See [[OpenAI-Compatible Endpoints]] for details. | - |
> | spring.ai.openai.chat.replay-reasoning-content | Whether a previous assistant message’s reasoning content is sent back as the `reasoning_content` property of the next request. OpenAI-compatible reasoning endpoints such as DeepSeek’s thinking mode require the property and reject a request without it, while others such as Groq reject the property itself. Set to `false` for the latter. Defaults to replaying whenever present. | - |

> [!note] 说明
> 使用暴露 OpenAI 兼容 API 的本地 Docker Model Runner 时，如果服务器要求，你可能需要在基础 URL 后追加 `/v1`。例如：使用 `spring.ai.openai.chat.base-url=http://localhost:12434/engines/v1`，而不是 [localhost:12434/engines](http://localhost:12434/engines)。

> [!quote]- 英文原文
> When using a local Docker Model Runner that exposes an OpenAI-compatible API, you may need to append `/v1` to your base URL if the server expects it.
> For example: `spring.ai.openai.chat.base-url=http://localhost:12434/engines/v1` instead of [localhost:12434/engines](http://localhost:12434/engines).

> [!note] 说明
> GPT-5.2 和 GPT-5.4 模型（包括默认的 `gpt-5.4-mini`）只有在推理强度为 `none`（这也是它们的默认值）时才接受 `temperature`、`top-p` 和 `logprobs`。若使用其他任何推理强度，设置了这些参数的请求都会失败。GPT-6.2 模型不支持这些参数，`gpt-5`、`gpt-5-mini` 和 `gpt-5-nano` 也不支持。其他模型请查阅 [OpenAI 模型](https://developers.openai.com/api/docs/models) 列表中相应模型的页面。

> [!quote]- 英文原文
> The GPT-5.2 and GPT-5.4 models, including the default `gpt-5.4-mini`, accept `temperature`, `top-p` and `logprobs` only with reasoning effort `none`, which is their default.
> With any other reasoning effort, a request that sets them fails.
> The GPT-6.2 models do not support them, and neither do `gpt-5`, `gpt-5-mini` and `gpt-5-nano`.
> For other models, see the page of the model in the [OpenAI models](https://developers.openai.com/api/docs/models) list.

> [!note] 说明
> 你可以为 `ChatModel` 和 `EmbeddingModel` 实现覆盖通用的 `spring.ai.openai.base-url` 和 `spring.ai.openai.api-key`。如果设置了 `spring.ai.openai.chat.base-url` 和 `spring.ai.openai.chat.api-key` 属性，它们优先于通用属性。如果你希望为不同模型和不同模型端点使用不同的 OpenAI 账户，这会很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.openai.base-url` and `spring.ai.openai.api-key` for the `ChatModel` and `EmbeddingModel` implementations.
> The `spring.ai.openai.chat.base-url` and `spring.ai.openai.chat.api-key` properties, if set, take precedence over the common properties.
> This is useful if you want to use different OpenAI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.openai.chat` 为前缀的属性，都可以在运行时通过在 `Prompt` 调用中添加针对具体请求的[[OpenAI Chat#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.openai.chat` can be overridden at runtime by adding request-specific [[OpenAI Chat#运行时选项（Runtime Options）|Runtime Options]] to the `Prompt` call.

### Token 限制参数：各模型的具体用法（Token Limit Parameters: Model-Specific Usage）

OpenAI 提供两个互斥的参数来控制 token 生成限制：

> [!quote]- 英文原文
> OpenAI provides two mutually exclusive parameters for controlling token generation limits:

| 参数 | 使用场景 | 兼容的模型 |
| --- | --- | --- |
| `maxTokens` | 已被 OpenAI 弃用；不适用于推理模型 | 较旧的模型，以及不接受 `max_completion_tokens` 的 OpenAI 兼容服务器 |
| `maxCompletionTokens` | 推理模型 | 当前模型，例如 gpt-5.4-mini、gpt-5.4 和 gpt-6-luna |

> [!quote]- 英文原文
> | Parameter | Use Case | Compatible Models |
> | --- | --- | --- |
> | `maxTokens` | Deprecated by OpenAI; not for reasoning models | Older models, and OpenAI-compatible servers that do not accept `max_completion_tokens` |
> | `maxCompletionTokens` | Reasoning models | The current models, such as gpt-5.4-mini, gpt-5.4 and gpt-6-luna |

> [!important] 重要
> 这两个参数**互斥**。同时设置两者会导致 OpenAI 返回 API 错误。

> [!quote]- 英文原文
> These parameters are **mutually exclusive**.
> Setting both will result in an API error from OpenAI.

#### 用法示例（Usage Examples）

**对于当前模型（均为推理模型）：**

> [!quote]- 英文原文
> **For the current models, which are reasoning models:**

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Solve this complex math problem step by step: ...",
        OpenAiChatOptions.builder()
            .model("gpt-5.4-mini")
            .maxCompletionTokens(1000)  // Use maxCompletionTokens for reasoning models
        .build()
    ));
```

仅在不接受 `max_completion_tokens` 的模型或 OpenAI 兼容服务器上使用 `maxTokens`。

> [!quote]- 英文原文
> Use `maxTokens` only with a model or an OpenAI-compatible server that does not accept `max_completion_tokens`.

**构建器模式校验：**
`OpenAiChatOptions` 构建器绝不会同时保留两者：无论先设置哪一个，`maxCompletionTokens` 都会胜出：

> [!quote]- 英文原文
> **Builder Pattern Validation:**
> The `OpenAiChatOptions` builder never keeps both: `maxCompletionTokens` wins, whichever of the two is set first:

```java
// maxCompletionTokens clears maxTokens and logs a warning
OpenAiChatOptions options = OpenAiChatOptions.builder()
    .maxTokens(100)
    .maxCompletionTokens(200)
    .build();

// maxTokens is ignored, with a warning, once maxCompletionTokens is set
OpenAiChatOptions sameOptions = OpenAiChatOptions.builder()
    .maxCompletionTokens(200)
    .maxTokens(100)
    .build();

// Both: maxTokens = null, maxCompletionTokens = 200
```

## 运行时选项（Runtime Options）

[OpenAiChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiChatOptions.java) 类提供模型配置，例如要使用的模型、温度、频率惩罚等。

> [!quote]- 英文原文
> The [OpenAiChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiChatOptions.java) class provides model configurations such as the model to use, the temperature, the frequency penalty, etc.

启动时，可以通过 `OpenAiChatModel.builder().options(…​)` 或 `spring.ai.openai.chat.*` 属性配置默认选项。

> [!quote]- 英文原文
> On start-up, the default options can be configured with `OpenAiChatModel.builder().options(…​)` or the `spring.ai.openai.chat.*` properties.

运行时，可以通过向 `Prompt` 调用添加新的、针对具体请求的选项来覆盖默认选项。例如，为某个特定请求覆盖默认模型和温度：

> [!quote]- 英文原文
> At run-time, you can override the default options by adding new, request-specific options to the `Prompt` call.
> For example, to override the default model and temperature for a specific request:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the names of 5 famous pirates.",
        OpenAiChatOptions.builder()
            .model("gpt-5.4-mini")
        .build()
    ));
```

> [!tip] 提示
> 除了特定于模型的 [OpenAiChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiChatOptions.java) 之外，你还可以使用可移植的 [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) 实例，通过 [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java) 创建。

> [!quote]- 英文原文
> In addition to the model specific [OpenAiChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiChatOptions.java) you can use a portable [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) instance, created with [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java).

## 速率限制元数据（Rate Limit Metadata）

OpenAI 会在[速率限制响应头](https://developers.openai.com/api/docs/guides/rate-limits/#rate-limits-in-headers)中报告你当前的请求和 token 预算。Spring AI 通过标准的 `ChatResponseMetadata#getRateLimit()` 访问器公开这些信息，它返回一个由这些响应头填充的 `OpenAiRateLimit`。

> [!quote]- 英文原文
> OpenAI reports your current request and token budgets in [rate limit response headers](https://developers.openai.com/api/docs/guides/rate-limits/#rate-limits-in-headers).
> Spring AI exposes them through the standard `ChatResponseMetadata#getRateLimit()` accessor, which returns an `OpenAiRateLimit` populated from those headers.

```java
ChatResponse response = chatModel.call(prompt);

RateLimit rateLimit = response.getMetadata().getRateLimit();
rateLimit.getRequestsLimit();      // overall request ceiling
rateLimit.getRequestsRemaining();  // requests left in the current window
rateLimit.getRequestsReset();      // time until the request window resets

rateLimit.getTokensLimit();        // overall token ceiling
rateLimit.getTokensRemaining();    // tokens left in the current window
rateLimit.getTokensReset();        // time until the token window resets
```

如果响应中没有速率限制响应头，`getRateLimit()` 会改为返回一个 `EmptyRateLimit` 实例。

> [!quote]- 英文原文
> If the response carries no rate-limit headers, `getRateLimit()` returns an `EmptyRateLimit` instance instead.

> [!note] 说明
> 速率限制元数据仅在 `call(Prompt)` 上填充。在 `stream(Prompt)` 上读取它需要 SDK 的阻塞式流式响应，这会占用一个工作线程整个流的时长，因此 `stream(Prompt)` 返回 `EmptyRateLimit`。

> [!quote]- 英文原文
> Rate-limit metadata is populated on `call(Prompt)` only.
> Reading it on `stream(Prompt)` would require the SDK’s blocking streaming response, which would hold a worker thread for the whole stream, so `stream(Prompt)` reports an `EmptyRateLimit`.

## 工具调用（Tool Calling）

`OpenAiChatModel` 支持工具调用。模型可以请求执行工具，但不会自行运行工具——执行由 Spring AI 处理。

> [!quote]- 英文原文
> `OpenAiChatModel` supports tool calling.
> The model can request tool execution but does not run tools itself — Spring AI handles execution.

对于大多数应用，请使用 `ChatClient` 和自动注册的 `ToolCallingAdvisor`——参见[[Tool Calling|工具调用]]。若需要自行驱动循环的底层控制，请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor` — see [[Tool Calling]].
> For low-level control where you drive the loop yourself, see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

## 多模态（Multimodal）

多模态指模型同时理解和处理来自多种来源（包括文本、图像、音频及其他数据格式）信息的能力。OpenAI 支持文本、视觉和音频输入模态。

> [!quote]- 英文原文
> Multimodality refers to a model’s ability to simultaneously understand and process information from various sources, including text, images, audio, and other data formats.
> OpenAI supports text, vision, and audio input modalities.

### 视觉（Vision）

当前 OpenAI 聊天模型（如 `gpt-5.4-mini`）接受图像输入。更多信息请参阅[视觉](https://platform.openai.com/docs/guides/vision)指南。

> [!quote]- 英文原文
> The current OpenAI chat models, such as `gpt-5.4-mini`, accept image input.
> Refer to the [Vision](https://platform.openai.com/docs/guides/vision) guide for more information.

OpenAI 的[用户消息 API](https://platform.openai.com/docs/api-reference/chat/create#chat-create-messages)可以在消息中附带一组 base64 编码的图像或图像 URL。Spring AI 的 [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) 接口通过引入 [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) 类型来支持多模态 AI 模型。该类型封装了消息中媒体附件的数据和相关细节，使用 Spring 的 `org.springframework.util.MimeType` 和 `org.springframework.core.io.Resource` 来表示原始媒体数据。

> [!quote]- 英文原文
> The OpenAI [User Message API](https://platform.openai.com/docs/api-reference/chat/create#chat-create-messages) can incorporate a list of base64-encoded images or image urls with the message.
> Spring AI’s [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) interface facilitates multimodal AI models by introducing the [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) type.
> This type encompasses data and details regarding media attachments in messages, utilizing Spring’s `org.springframework.util.MimeType` and a `org.springframework.core.io.Resource` for the raw media data.

以下是从 [OpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/c9a3e66f90187ce7eae7eb78c462ec622685de6c/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/OpenAiChatModelIT.java#L293) 摘录的代码示例，演示使用 `gpt-4o` 模型将用户文本与图像融合。

> [!quote]- 英文原文
> Below is a code example excerpted from [OpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/c9a3e66f90187ce7eae7eb78c462ec622685de6c/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/OpenAiChatModelIT.java#L293), illustrating the fusion of user text with an image using the `gpt-4o` model.

**MediaPart**

```java
var imageResource = new ClassPathResource("/multimodal.test.png");

var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see on this picture?"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, imageResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        OpenAiChatOptions.builder().model("gpt-5.4-mini").build()));
```

**media(…​)**

```java
var imageResource = new ClassPathResource("/multimodal.test.png");

var userMessage = UserMessage.builder()
    .text("Explain what do you see on this picture?")
    .media(new Media(MimeTypeUtils.IMAGE_PNG, imageResource))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        OpenAiChatOptions.builder().model("gpt-5.4-mini").build()));
```

用户消息的内容部分按其[[Chat Models#消息部分（Message Parts）|消息部分]]的顺序发送，因此文本和图像可以交错。用 `UserMessage.builder().part(TextPart.of("Look at ")).part(MediaPart.of(image)).part(TextPart.of("this."))` 构建的消息会以文本、图像、文本的顺序到达模型。用构造函数或 `text(…​)` 和 `media(…​)` setter 构建的消息则保持文本在前、媒体在后的顺序。

> [!quote]- 英文原文
> The content parts of a user message are sent in the order of its [[Chat Models#消息部分（Message Parts）|message parts]], so text and images can interleave.
> A message built with `UserMessage.builder().part(TextPart.of("Look at ")).part(MediaPart.of(image)).part(TextPart.of("this."))` reaches the model as text, image, text.
> Messages built with the constructors or the `text(…​)` and `media(…​)` setters keep the text-then-media order.

或者使用图像 URL 的等价写法：

> [!quote]- 英文原文
> or the image URL equivalent:

**MediaPart**

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see on this picture?"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG,
            URI.create("https://docs.spring.io/spring-ai/reference/_images/multimodal.test.png"))))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        OpenAiChatOptions.builder().model("gpt-5.4-mini").build()));
```

**media(…​)**

```java
var userMessage = UserMessage.builder()
    .text("Explain what do you see on this picture?")
    .media(new Media(MimeTypeUtils.IMAGE_PNG,
            URI.create("https://docs.spring.io/spring-ai/reference/_images/multimodal.test.png")))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        OpenAiChatOptions.builder().model("gpt-5.4-mini").build()));
```

> [!tip] 提示
> 你也可以传入多张图像。

> [!quote]- 英文原文
> You can pass multiple images as well.

示例展示了一个模型接收 `multimodal.test.png` 图像作为输入：

> [!quote]- 英文原文
> The example shows a model taking as an input the `multimodal.test.png` image:

![多模态测试图像](<assets/Chat 01.png>)

*图 1 — 多模态测试图像（Multimodal Test Image）*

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

### 音频（Audio）

提供音频输入多模态支持的 OpenAI 模型包括 `gpt-audio-1.5`。更多信息请参阅[音频](https://platform.openai.com/docs/guides/audio)指南。

> [!quote]- 英文原文
> OpenAI models that offer input audio multimodal support include `gpt-audio-1.5`.
> Refer to the [Audio](https://platform.openai.com/docs/guides/audio) guide for more information.

OpenAI 的[用户消息 API](https://platform.openai.com/docs/api-reference/chat/create#chat-create-messages)可以在消息中附带一组 base64 编码的音频文件。Spring AI 的 [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) 接口通过引入 [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) 类型来支持多模态 AI 模型。该类型封装了消息中媒体附件的数据和相关细节，使用 Spring 的 `org.springframework.util.MimeType` 和 `org.springframework.core.io.Resource` 来表示原始媒体数据。目前，OpenAI 仅支持以下媒体类型：`audio/mp3` 和 `audio/wav`。

> [!quote]- 英文原文
> The OpenAI [User Message API](https://platform.openai.com/docs/api-reference/chat/create#chat-create-messages) can incorporate a list of base64-encoded audio files with the message.
> Spring AI’s [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) interface facilitates multimodal AI models by introducing the [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) type.
> This type encompasses data and details regarding media attachments in messages, utilizing Spring’s `org.springframework.util.MimeType` and a `org.springframework.core.io.Resource` for the raw media data.
> Currently, OpenAI support only the following media types: `audio/mp3` and `audio/wav`.

以下是从 [OpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/c9a3e66f90187ce7eae7eb78c462ec622685de6c/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/OpenAiChatModelIT.java#L442) 摘录的代码示例，演示使用 `gpt-audio-1.5` 模型将用户文本与音频文件融合。

> [!quote]- 英文原文
> Below is a code example excerpted from [OpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/c9a3e66f90187ce7eae7eb78c462ec622685de6c/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/OpenAiChatModelIT.java#L442), illustrating the fusion of user text with an audio file using the `gpt-audio-1.5` model.

**MediaPart**

```java
var audioResource = new ClassPathResource("speech1.mp3");

var userMessage = UserMessage.builder()
    .part(TextPart.of("What is this recording about?"))
    .part(MediaPart.of(new Media(MimeTypeUtils.parseMimeType("audio/mp3"), audioResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage),
        OpenAiChatOptions.builder().model("gpt-audio-1.5").build()));
```

**media(…​)**

```java
var audioResource = new ClassPathResource("speech1.mp3");

var userMessage = UserMessage.builder()
    .text("What is this recording about?")
    .media(new Media(MimeTypeUtils.parseMimeType("audio/mp3"), audioResource))
    .build();

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage),
        OpenAiChatOptions.builder().model("gpt-audio-1.5").build()));
```

> [!tip] 提示
> 你也可以传入多个音频文件。

> [!quote]- 英文原文
> You can pass multiple audio files as well.

### 输出音频（Output Audio）

提供音频输入多模态支持的 OpenAI 模型包括 `gpt-audio-1.5`。更多信息请参阅[音频](https://platform.openai.com/docs/guides/audio)指南。

> [!quote]- 英文原文
> OpenAI models that offer input audio multimodal support include `gpt-audio-1.5`.
> Refer to the [Audio](https://platform.openai.com/docs/guides/audio) guide for more information.

OpenAI 的[助手消息 API](https://platform.openai.com/docs/api-reference/chat/create#chat-create-messages)可以在消息中包含一组 base64 编码的音频文件。Spring AI 的 [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) 接口通过引入 [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) 类型来支持多模态 AI 模型。该类型封装了消息中媒体附件的数据和相关细节，使用 Spring 的 `org.springframework.util.MimeType` 和 `org.springframework.core.io.Resource` 来表示原始媒体数据。目前，OpenAI 仅支持以下音频类型：`audio/mp3` 和 `audio/wav`。

> [!quote]- 英文原文
> The OpenAI [Assistant Message API](https://platform.openai.com/docs/api-reference/chat/create#chat-create-messages) can contain a list of base64-encoded audio files with the message.
> Spring AI’s [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) interface facilitates multimodal AI models by introducing the [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) type.
> This type encompasses data and details regarding media attachments in messages, utilizing Spring’s `org.springframework.util.MimeType` and a `org.springframework.core.io.Resource` for the raw media data.
> Currently, OpenAI support only the following audio types: `audio/mp3` and `audio/wav`.

以下是一个代码示例，演示使用 `gpt-audio-1.5` 模型对用户文本作出响应，同时返回一个音频字节数组：

> [!quote]- 英文原文
> Below is a code example, illustrating the response of user text along with an audio byte array, using the `gpt-audio-1.5` model:

```java
var userMessage = new UserMessage("Tell me joke about Spring Framework");

ChatResponse response = chatModel.call(new Prompt(List.of(userMessage),
        OpenAiChatOptions.builder()
            .model("gpt-audio-1.5")
            .outputModalities(List.of("text", "audio"))
            .outputAudio(new AudioParameters(Voice.ALLOY, AudioResponseFormat.WAV))
            .build()));

String text = response.getResult().getOutput().getText(); // audio transcript

byte[] waveAudio = response.getResult().getOutput().getMedia().get(0).getDataAsByteArray(); // audio data
```

要生成音频输出，你必须在 `OpenAiChatOptions` 中指定 `audio` 模态。`AudioParameters` 类提供音频输出的语音和音频格式。

> [!quote]- 英文原文
> You have to specify an `audio` modality in the `OpenAiChatOptions` to generate audio output.
> The `AudioParameters` class provides the voice and audio format for the audio output.

## 消息部分（Message Parts）

响应中的每个候选项都是一个 `Generation`，其 `AssistantMessage` 以有序的[[Chat Models#消息部分（Message Parts）|消息部分]]形式保存该候选项：

> [!quote]- 英文原文
> Each choice of a response is a `Generation` whose `AssistantMessage` holds the choice as ordered [[Chat Models#消息部分（Message Parts）|message parts]]:

| Chat Completions 字段 | 消息部分 |
| --- | --- |
| `reasoning_content` 或 `reasoning`（仅 OpenAI 兼容服务器） | 带有推理文本、不含 payload 的 `ReasoningPart` |
| `content` | `TextPart` |
| 一个 `function` 工具调用 | `ToolCallPart`；工具调用的额外字段（如有）为其 `OpaquePayload`（参见 [[OpenAI-Compatible Endpoints#OpenAI 兼容提供方的工具调用附加属性（Tool Call Additional Properties for OpenAI-Compatible Providers）\|OpenAI 兼容提供方的工具调用附加属性]]） |
| `audio` | `MediaPart` |

> [!quote]- 英文原文
> | Chat Completions field | Message part |
> | --- | --- |
> | `reasoning_content` or `reasoning` (OpenAI-compatible servers only) | `ReasoningPart` with the reasoning text and no payload |
> | `content` | `TextPart` |
> | a `function` tool call | `ToolCallPart`; the extra fields of the tool call, if any, are its `OpaquePayload` (see [[OpenAI-Compatible Endpoints#OpenAI 兼容提供方的工具调用附加属性（Tool Call Additional Properties for OpenAI-Compatible Providers）\|Tool Call Additional Properties for OpenAI-Compatible Providers]]) |
> | `audio` | `MediaPart` |

各部分的顺序如下：推理、文本、工具调用、音频。没有内容的候选项不含 `TextPart`，但 `getText()` 仍像以往一样返回空字符串。

> [!quote]- 英文原文
> The parts follow that order: reasoning, text, tool calls, audio.
> A choice without content has no `TextPart`, but `getText()` still returns an empty string, as it always has.

当助手消息被发回时，它的各个部分会被合并为一条 Chat Completions 消息，因为该 API 无法让它们交错：

> [!quote]- 英文原文
> When an assistant message is sent back, its parts are folded into a single Chat Completions message, because the API has no way to interleave them:

- 文本部分拼接到 `content` 中；

- 推理部分拼接到 `reasoning_content` 中，除非其中某些部分已被其他提供方签名（例如 Anthropic thinking），此时不发送任何推理内容；或者回放被关闭（参见[[OpenAI-Compatible Endpoints#在多轮对话中重放推理内容（Replaying Reasoning Content in Multi-Turn Conversations）|在多轮对话中回放推理内容]]）；

- `ToolCallPart` 会变成 `tool_calls`，并恢复它们的额外字段；

- 媒体及任何其他部分都不会被发送。

> [!quote]- 英文原文
> - the text parts are joined into `content`;
>
> - the reasoning parts are joined into `reasoning_content`, unless another provider signed some of them (for example Anthropic thinking), in which case no reasoning is sent, or unless the replay is turned off (see [[OpenAI-Compatible Endpoints#在多轮对话中重放推理内容（Replaying Reasoning Content in Multi-Turn Conversations）|Replaying Reasoning Content in Multi-Turn Conversations]]);
>
> - the `` ToolCallPart`s become `tool_calls ``, with their extra fields restored;
>
> - media and any other part are not sent.

> [!note] 说明
> 不含 payload 的推理部分可以回放给任何提供方，因此当历史记录回放给 `OpenAiChatModel` 时，另一个聊天模型在没有签名的情况下生成的推理会作为 `reasoning_content` 发送。例如，一个 `OpenAiResponsesChatModel` 轮次的推理文本，其推理项不携带加密内容，就像 Responses 兼容服务器后面的 `gpt-oss` 等开放权重模型返回的那样。如果你所面向的服务器拒绝该字段，请将 `replayReasoningContent` 设置为 `false`（参见[[OpenAI-Compatible Endpoints#在多轮对话中重放推理内容（Replaying Reasoning Content in Multi-Turn Conversations）|在多轮对话中回放推理内容]]）。

> [!quote]- 英文原文
> Reasoning parts without a payload are replayable to any provider, so reasoning that another chat model produced without a signature is sent as `reasoning_content` when the history is replayed to `OpenAiChatModel`.
> An example is the reasoning text of an `OpenAiResponsesChatModel` turn whose reasoning item carries no encrypted content, as an open-weight model such as `gpt-oss` behind a Responses-compatible server returns it.
> If the server you target rejects that field, set `replayReasoningContent` to `false` (see [[OpenAI-Compatible Endpoints#在多轮对话中重放推理内容（Replaying Reasoning Content in Multi-Turn Conversations）|Replaying Reasoning Content in Multi-Turn Conversations]]).

在流式传输时，每个数据块的推理和文本增量都是带有合成索引的局部部分（partial part），以便 `MessageAggregator` 重建一个 `ReasoningPart` 和一个 `TextPart`。工具调用流式传输期间，其每个参数增量都会立即作为局部 `ToolCallPart` 到达——它仅用于显示，并不是真正的工具调用（参见[[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|流式工具调用参数]]）。当模型完成工具调用后，还会再有一个数据块以完整的 `ToolCallPart` 形式携带这些调用，索引与它们的增量相同，并且只有这些才会由 `getToolCalls()` 返回。

> [!quote]- 英文原文
> When streaming, the reasoning and text deltas of each chunk are partial parts stamped with a synthesized index, so that `MessageAggregator` rebuilds one `ReasoningPart` and one `TextPart`.
> While a tool call streams, each of its argument deltas arrives right away as a partial `ToolCallPart`, which is only for display and is not a tool call (see [[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|Streaming Tool Call Arguments]]).
> Once the model has finished its tool calls, one more chunk carries them as complete `` ToolCallPart`s, at the same index as their deltas, and only those are returned by `getToolCalls() ``.

## 结构化输出（Structured Outputs）

OpenAI 提供了自定义的[结构化输出](https://platform.openai.com/docs/guides/structured-outputs) API，确保模型生成的响应严格符合你提供的 `JSON Schema`。除了 Spring AI 已有的与模型无关的[[Structured Output|结构化输出]]之外，这些 API 还提供了更强的控制力和更高的精度。

> [!quote]- 英文原文
> OpenAI provides custom [Structured Outputs](https://platform.openai.com/docs/guides/structured-outputs) APIs that ensure your model generates responses conforming strictly to your provided `JSON Schema`.
> In addition to the existing Spring AI model-agnostic [[Structured Output]], these APIs offer enhanced control and precision.

> [!note] 说明
> 目前，OpenAI 支持 [JSON Schema 语言的一个子集](https://developers.openai.com/api/docs/guides/structured-outputs#supported-schemas)格式。

> [!quote]- 英文原文
> Currently, OpenAI supports a [subset of the JSON Schema language](https://developers.openai.com/api/docs/guides/structured-outputs#supported-schemas) format.

### 配置（Configuration）

Spring AI 允许你以编程方式使用 `OpenAiChatOptions` 构建器，或通过应用程序属性来配置响应格式。

> [!quote]- 英文原文
> Spring AI allows you to configure your response format either programmatically using the `OpenAiChatOptions` builder or through application properties.

#### 使用聊天选项构建器（Using the Chat Options Builder）

如下所示，你可以使用 `OpenAiChatOptions` 构建器以编程方式设置响应格式：

> [!quote]- 英文原文
> You can set the response format programmatically with the `OpenAiChatOptions` builder as shown below:

```java
String jsonSchema = """
        {
            "type": "object",
            "properties": {
                "steps": {
                    "type": "array",
                    "items": {
                        "type": "object",
                        "properties": {
                            "explanation": { "type": "string" },
                            "output": { "type": "string" }
                        },
                        "required": ["explanation", "output"],
                        "additionalProperties": false
                    }
                },
                "final_answer": { "type": "string" }
            },
            "required": ["steps", "final_answer"],
            "additionalProperties": false
        }
        """;

Prompt prompt = new Prompt("how can I solve 8x + 7 = -23",
        OpenAiChatOptions.builder()
            .model("gpt-5.4-mini")
            .responseFormat(ResponseFormat.builder()
                .type(ResponseFormat.Type.JSON_SCHEMA)
                .jsonSchema(jsonSchema)
                .build())
            .build());

ChatResponse response = openAiChatModel.call(prompt);
```

> [!note] 说明
> 请遵循 OpenAI 的 [JSON Schema 语言子集](https://developers.openai.com/api/docs/guides/structured-outputs#supported-schemas)格式。

> [!quote]- 英文原文
> Adhere to the OpenAI [subset of the JSON Schema language](https://developers.openai.com/api/docs/guides/structured-outputs#supported-schemas) format.

#### 与 BeanOutputConverter 工具集成（Integrating with BeanOutputConverter Utilities）

你可以利用现有的 [[Output Converters#Bean 输出转换器（Bean Output Converter）|BeanOutputConverter]] 工具从领域对象自动生成 JSON Schema，之后再把结构化响应转换为领域特定的实例：

> [!quote]- 英文原文
> You can leverage existing [[Output Converters#Bean 输出转换器（Bean Output Converter）|BeanOutputConverter]] utilities to automatically generate the JSON Schema from your domain objects and later convert the structured response into domain-specific instances:

**Java**

```java
record MathReasoning(
    @JsonProperty(required = true, value = "steps") Steps steps,
    @JsonProperty(required = true, value = "final_answer") String finalAnswer) {

    record Steps(
        @JsonProperty(required = true, value = "items") Items[] items) {

        record Items(
            @JsonProperty(required = true, value = "explanation") String explanation,
            @JsonProperty(required = true, value = "output") String output) {
        }
    }
}

var outputConverter = new BeanOutputConverter<>(MathReasoning.class);

var jsonSchema = outputConverter.getJsonSchema();

Prompt prompt = new Prompt("how can I solve 8x + 7 = -23",
        OpenAiChatOptions.builder()
            .model("gpt-5.4-mini")
            .responseFormat(ResponseFormat.builder()
                .type(ResponseFormat.Type.JSON_SCHEMA)
                .jsonSchema(jsonSchema)
                .build())
            .build());

ChatResponse response = openAiChatModel.call(prompt);
String content = response.getResult().getOutput().getText();

MathReasoning mathReasoning = outputConverter.convert(content);
```

**Kotlin**

```kotlin
data class MathReasoning(
	val steps: Steps,
	@get:JsonProperty(value = "final_answer") val finalAnswer: String) {

	data class Steps(val items: Array<Items>) {

		data class Items(
			val explanation: String,
			val output: String)
	}
}

val outputConverter = BeanOutputConverter(MathReasoning::class.java)

val jsonSchema = outputConverter.jsonSchema;

val prompt = Prompt("how can I solve 8x + 7 = -23",
	OpenAiChatOptions.builder()
		.model("gpt-5.4-mini")
		.responseFormat(ResponseFormat.builder()
			.type(ResponseFormat.Type.JSON_SCHEMA)
			.jsonSchema(jsonSchema)
			.build())
		.build())

val response = openAiChatModel.call(prompt)
val content = response.getResult().getOutput().getText()

val mathReasoning = outputConverter.convert(content)
```

> [!note] 说明
> 尽管这在 JSON Schema 中是可选的，但为了让结构化响应正常工作，OpenAI [强制要求](https://developers.openai.com/api/docs/guides/structured-outputs#all-fields-must-be-required)提供必填字段。Kotlin 反射会根据类型的可空性和参数的默认值推断哪些属性是必填的，因此大多数情况下不需要 `@get:JsonProperty(required = true)`。`@get:JsonProperty(value = "custom_name")` 可用于自定义属性名。请务必使用 `@get:` 语法在对应的 getter 上生成注解，参见[相关文档](https://kotlinlang.org/docs/annotations.html#annotation-use-site-targets)。

> [!quote]- 英文原文
> Although this is optional for JSON Schema, OpenAI [mandates](https://developers.openai.com/api/docs/guides/structured-outputs#all-fields-must-be-required) required fields for the structured response to function correctly.
> Kotlin reflection is used to infer which property are required or not based on the nullability of types and default values of parameters, so for most use case `@get:JsonProperty(required = true)` is not needed.
> `@get:JsonProperty(value = "custom_name")` can be useful to customize the property name.
> Make sure to generate the annotation on the related getters with this `@get:` syntax, see [related documentation](https://kotlinlang.org/docs/annotations.html#annotation-use-site-targets).

#### 通过应用程序属性配置（Configuring via Application Properties）

或者，在使用 OpenAI 自动配置时，可以通过以下应用程序属性配置所需的响应格式：

> [!quote]- 英文原文
> Alternatively, when using the OpenAI auto-configuration, you can configure the desired response format through the following application properties:

```application.properties
spring.ai.openai.api-key=YOUR_API_KEY
spring.ai.openai.chat.model=gpt-5.4-mini

spring.ai.openai.chat.response-format.type=JSON_SCHEMA
spring.ai.openai.chat.response-format.json-schema={"type":"object","properties":{"steps":{"type":"array","items":{"type":"object","properties":{"explanation":{"type":"string"},"output":{"type":"string"}},"required":["explanation","output"],"additionalProperties":false}},"final_answer":{"type":"string"}},"required":["steps","final_answer"],"additionalProperties":false}
spring.ai.openai.chat.response-format.strict=true
```

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-openai` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-openai` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加一个 `application.properties` 文件，以启用并配置 OpenAi 聊天模型：

> [!quote]- 英文原文
> Add an `application.properties` file under the `src/main/resources` directory to enable and configure the OpenAi chat model:

```application.properties
spring.ai.openai.api-key=YOUR_API_KEY
spring.ai.openai.chat.model=gpt-5.4-mini
```

> [!tip] 提示
> 将 `api-key` 替换为你的 OpenAI 凭据。

> [!quote]- 英文原文
> Replace the `api-key` with your OpenAI credentials.

这将创建一个可以注入到你的类中的 `OpenAiChatModel` 实现。下面是一个使用该聊天模型进行文本生成的简单 `@RestController` 类示例。

> [!quote]- 英文原文
> This will create an `OpenAiChatModel` implementation that you can inject into your classes.
> Here is an example of a simple `@RestController` class that uses the chat model for text generations.

```java
@RestController
public class ChatController {

    private final OpenAiChatModel chatModel;

    @Autowired
    public ChatController(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generate")
    public Map<String,String> generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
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

[OpenAiChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiChatModel.java) 实现了 `ChatModel` 和 `StreamingChatModel`，并使用官方 OpenAI Java SDK 连接 OpenAI 服务。

> [!quote]- 英文原文
> The [OpenAiChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/main/java/org/springframework/ai/openai/OpenAiChatModel.java) implements the `ChatModel` and `StreamingChatModel` and uses the official OpenAI Java SDK to connect to the OpenAI service.

将 `spring-ai-openai` 依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-openai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-openai'
}
```

> [!tip] 提示
> 请参阅 [[Project Setup#依赖管理（Dependency Management）|依赖管理]] 一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `OpenAiChatModel` 并将其用于文本生成：

> [!quote]- 英文原文
> Next, create an `OpenAiChatModel` and use it for text generations:

```java
var chatModel = OpenAiChatModel.builder()
    .options(OpenAiChatOptions.builder()
        .apiKey(System.getenv("OPENAI_API_KEY"))
        .model("gpt-5.4-mini")
        .maxCompletionTokens(200)
        .build())
    .build();

ChatResponse response = this.chatModel.call(
    new Prompt("Generate the names of 5 famous pirates."));

// Or with streaming responses
Flux<ChatResponse> response = this.chatModel.stream(
    new Prompt("Generate the names of 5 famous pirates."));
```

`OpenAiChatOptions` 提供聊天请求的配置信息。`OpenAiChatOptions.Builder` 是用于聊天配置的流式选项构建器。

> [!quote]- 英文原文
> The `OpenAiChatOptions` provides the configuration information for the chat requests.
> The `OpenAiChatOptions.Builder` is a fluent options-builder for the chat config.

## API 密钥管理（API Key Management）

Spring AI 通过 `ApiKey` 接口及其实现提供灵活的 API 密钥管理。默认实现 `SimpleApiKey` 适用于大多数场景，你也可以为更复杂的情况创建自定义实现。

> [!quote]- 英文原文
> Spring AI provides flexible API key management through the `ApiKey` interface and its implementations.
> The default implementation, `SimpleApiKey`, is suitable for most use cases, but you can also create custom implementations for more complex scenarios.

### 默认配置（Default Configuration）

默认情况下，Spring Boot 自动配置会使用 `spring.ai.openai.api-key` 属性创建一个 API 密钥 bean：

> [!quote]- 英文原文
> By default, Spring Boot auto-configuration will create an API key bean using the `spring.ai.openai.api-key` property:

```properties
spring.ai.openai.api-key=your-api-key-here
```

### 自定义 API 密钥配置（Custom API Key Configuration）

你可以使用构建器模式，配合你自己的 `ApiKey` 实现来创建自定义的 `OpenAiChatModel` 实例：

> [!quote]- 英文原文
> You can create a custom instance of `OpenAiChatModel` with your own `ApiKey` implementation using the builder pattern:

```java
ApiKey customApiKey = new ApiKey() {
    @Override
    public String getValue() {
        // Custom logic to retrieve API key
        return "your-api-key-here";
    }
};

// Create a chat model with the custom API key
OpenAiChatModel chatModel = OpenAiChatModel.builder()
    .options(OpenAiChatOptions.builder()
        .apiKey(customApiKey.getValue())
        .build())
    .build();
// Build the ChatClient using the custom chat model
ChatClient openAiChatClient = ChatClient.builder(chatModel).build();
```

这适用于以下需求：

> [!quote]- 英文原文
> This is useful when you need to:

- 从安全的密钥存储中获取 API 密钥

- 动态轮换 API 密钥

- 实现自定义的 API 密钥选择逻辑

> [!quote]- 英文原文
> - Retrieve the API key from a secure key store
>
> - Rotate API keys dynamically
>
> - Implement custom API key selection logic

## 可观测性（Observability）

对于每次 OpenAI 调用，Spring AI 会在两个层面发出 Micrometer 观测数据：

> [!quote]- 英文原文
> Spring AI emits Micrometer observations at two layers for every OpenAI call:

- **聊天模型层。** `gen_ai.client.operation` 观测包裹对 `OpenAiChatModel.call(…​)` 或 `.stream(…​)` 的每次调用，携带请求参数、响应元数据和 token 用量。
  完整的标签和指标集合请参阅[[Observability|可观测性参考]]。

- **HTTP 层。** `okhttp.requests` 观测包裹对 OpenAI API 的每次 HTTP 尝试，携带 HTTP 方法、URI、状态码和异常标签。
  每个请求在传输时还会向下游服务（AI 网关、OpenAI 兼容推理服务器、代理）传播 `traceparent`。

> [!quote]- 英文原文
> - **Chat-model layer.** A `gen_ai.client.operation` observation wraps every call to `OpenAiChatModel.call(…​)` or `.stream(…​)`, carrying request parameters, response metadata, and token usage.
>   See the [[Observability|observability reference]] for the full set of tags and metrics.
>
> - **HTTP layer.** An `okhttp.requests` observation wraps every HTTP attempt to the OpenAI API, carrying HTTP method, URI, status code, and exception tags.
>   Each request also propagates `traceparent` on the wire to any downstream services (AI gateways, OpenAI-compatible inference servers, proxies).

在包含 `spring-boot-starter-actuator` 和追踪桥接（`micrometer-tracing-bridge-otel` 或 `micrometer-tracing-bridge-brave`）的 Spring Boot 应用中，这两层都会自动接入——无需手动启用。对于非 Boot 应用，请向 `OpenAiChatModel.builder()` 传入一个 `ObservationRegistry`：

> [!quote]- 英文原文
> In a Spring Boot application with `spring-boot-starter-actuator` and a tracing bridge (`micrometer-tracing-bridge-otel` or `micrometer-tracing-bridge-brave`), both layers are wired automatically — no opt-in required.
> For non-Boot applications, pass an `ObservationRegistry` to `OpenAiChatModel.builder()`:

```java
OpenAiChatModel chatModel = OpenAiChatModel.builder()
    .options(...)
    .observationRegistry(observationRegistry)
    .build();
```

### 连接池指标（可选启用）（Connection-pool metrics (opt-in)）

Spring AI 还可以将 OkHttp 连接池指标（`okhttp.pool.connection.count`，带有 `state=active|idle` 和 `client.kind=sync|async`）绑定到应用程序的 `MeterRegistry`。这些属于次要遥测数据——有助于容量调优，但追踪或单请求延迟并不依赖它们——因此默认处于禁用状态。

> [!quote]- 英文原文
> Spring AI can additionally bind OkHttp connection-pool gauges (`okhttp.pool.connection.count` with `state=active|idle` and `client.kind=sync|async`) to the application’s `MeterRegistry`.
> These are secondary telemetry — useful for capacity tuning but not required for tracing or per-request latency — so they’re disabled by default.

在 Spring Boot 应用中启用它们：

> [!quote]- 英文原文
> To enable them in a Spring Boot application:

```properties
spring.ai.openai.chat.connection-pool-metrics-enabled=true
```

对于非 Boot 应用，直接将 `MeterRegistry` 传给构建器；只要提供了注册表，这些指标就会完成绑定：

> [!quote]- 英文原文
> For non-Boot applications, pass a `MeterRegistry` directly to the builder; the gauges bind whenever a registry is supplied:

```java
OpenAiChatModel chatModel = OpenAiChatModel.builder()
    .options(...)
    .observationRegistry(observationRegistry)
    .meterRegistry(meterRegistry)
    .build();
```

### HTTP 调度器执行器（高级）（HTTP dispatcher executor (advanced)）

默认情况下，Spring AI 管理 OkHttp 调度器的执行器——一个平台线程的无界池，复现了 SDK 的默认行为。对于 HTTP 并发量高的工作负载，或者为了利用 Java 21+ 的虚拟线程，你可以提供自己的 `ExecutorService`：

> [!quote]- 英文原文
> By default Spring AI manages the OkHttp dispatcher’s executor — an unbounded pool of platform threads, replicating the SDK’s stock behavior.
> For workloads with high HTTP concurrency, or to take advantage of Java 21+ virtual threads, you can supply your own `ExecutorService`:

```java
OpenAiChatModel chatModel = OpenAiChatModel.builder()
    .options(...)
    .httpClientBuilderCustomizer(httpClient -> httpClient
        .dispatcherExecutorService(Executors.newVirtualThreadPerTaskExecutor()))
    .build();
```

同步和异步（流式）客户端共用同一个执行器。当你提供自己的执行器时，其生命周期由你负责——Spring AI 绝不会调用它的 `shutdown()`。如果省略，内部执行器会自动创建并清理。

> [!quote]- 英文原文
> The same executor backs both the sync and async (streaming) clients.
> When you supply your own executor, you own its lifecycle — Spring AI will never call `shutdown()` on it.
> When omitted, the internal executor is created and cleaned up automatically.

> [!important] 重要
> **流式 HTTP 观测不作为聊天模型观测的子项**
>
> 对于同步调用，`okhttp.requests` span 正确地嵌套在 `gen_ai.client.operation` span 之下——完整的追踪树会如预期形成。
>
> 对于流式调用，`okhttp.requests` span 会触发并记录在注册表中，计时器会记录在 `MeterRegistry` 中，`traceparent` 也仍会在出站请求上传播——但该 span **不会**嵌套在聊天模型 span 之下。这是因为 OpenAI SDK 的异步流式实现在调用 Spring AI 的 HTTP 客户端之前会跳转到 `ForkJoinPool.commonPool()`，在该边界处丢失了调用线程的观测上下文。Spring AI 无法在其 HTTP 客户端包装器内部恢复该上下文。
>
> 如果你需要在追踪 UI 中将流式 HTTP span 与其父聊天模型 span 关联起来，可按 span 名称 `okhttp.requests` 和主机 `api.openai.com` 进行过滤，然后通过 trace ID 或时间戳范围关联到对应的 `gen_ai.client.operation` span。流式传输的内置父级关联正在 OpenAI Java SDK 上游推进。

> [!quote]- 英文原文
> **Streaming HTTP observations are not parented under the chat-model observation**
>
> For synchronous calls, the `okhttp.requests` span is correctly nested under the `gen_ai.client.operation` span — the full trace tree forms as expected.
>
> For streaming calls, the `okhttp.requests` span fires and is recorded in the registry, the timer is recorded in `MeterRegistry`, and `traceparent` is still propagated on the outbound request — but the span is **not** nested under the chat-model span.
> This is because the OpenAI SDK’s async streaming implementation hops onto `ForkJoinPool.commonPool()` before invoking Spring AI’s HTTP client, dropping the calling thread’s observation context at that boundary.
> Spring AI cannot recover the context from within its HTTP-client wrapper.
>
> If you need to correlate streaming HTTP spans with their parent chat-model span in your tracing UI, filter by span name `okhttp.requests` with host `api.openai.com` and join to the corresponding `gen_ai.client.operation` span by trace ID or timestamp range.
> Built-in parent linkage for streaming is being pursued upstream in the OpenAI Java SDK.

## 自定义 HTTP 客户端（Customizing the HTTP Client）

Spring AI 底层使用官方 `openai-java` SDK，并用由 `SpringAiOpenAiHttpClient.Builder` 构建的自定义 OkHttp 客户端来配置其 HTTP 传输。你可以通过暴露一个或多个 `OpenAiHttpClientBuilderCustomizer` bean，在底层 `OkHttpClient` 创建之前拦截该构建器。每个 customizer 都会收到所有 OpenAI 模型（聊天、嵌入、图像、音频、审核）共用的同一个构建器，因此自定义会统一生效。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK under the hood and configures its HTTP transport with a custom OkHttp client built by `SpringAiOpenAiHttpClient.Builder`.
> You can intercept that builder before the underlying `OkHttpClient` is created by exposing one or more `OpenAiHttpClientBuilderCustomizer` beans.
> Each customizer receives the same builder used by every OpenAI model (chat, embedding, image, audio, moderation), so the customization applies uniformly.

```java
@FunctionalInterface
public interface OpenAiHttpClientBuilderCustomizer {
    void customize(SpringAiOpenAiHttpClient.Builder builder);
}
```

典型用例包括：

> [!quote]- 英文原文
> Typical use cases include:

- 注册 OkHttp `Interceptor` 实例（认证、传播头、自定义日志）；

- 替换调度器的 `ExecutorService`（例如将异步 I/O 路由到虚拟线程）；

- 配置代理、SSL、主机名验证，或构建器暴露的连接池大小。

> [!quote]- 英文原文
> - registering OkHttp `Interceptor` instances (authentication, propagation headers, custom logging);
>
> - swapping the dispatcher `ExecutorService` (for example, to route async I/O through virtual threads);
>
> - configuring proxy, SSL, hostname verification, or the connection-pool sizing exposed by the builder.

当存在多个 customizer 时，它们会按 `@Order` / `Ordered` 顺序应用，且位于 Spring AI 自身默认设置之后，因此用户代码会生效。

> [!quote]- 英文原文
> When several customizers are present, they are applied in `@Order` / `Ordered` order, after Spring AI’s own defaults, so user code wins.

通过 `OpenAi*Model.Builder` 手动装配模型时，也可以使用同样的钩子：

> [!quote]- 英文原文
> The same hook is available when wiring a model manually via the `OpenAi*Model.Builder`:

```java
var chatModel = OpenAiChatModel.builder()
    .options(OpenAiChatOptions.builder().model("gpt-4o").build())
    .httpClientBuilderCustomizer(myCustomizer)
    .build();
```

**来源**：[OpenAI Chat](https://docs.spring.io/spring-ai/reference/integrations/models/openai/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20

