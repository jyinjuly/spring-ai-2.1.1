---
title: OpenAI 转录
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/transcription.html
source_title: OpenAI Transcriptions
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI 转录（OpenAI Transcriptions）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 [OpenAI 的转录模型](https://platform.openai.com/docs/api-reference/audio/createTranscription)。

> [!quote]- 英文原文
> Spring AI supports [OpenAI’s Transcription model](https://platform.openai.com/docs/api-reference/audio/createTranscription).

> [!note] 说明
> Spring AI 对所有 OpenAI 模型都使用官方 `openai-java` SDK。如果你是从使用 Spring AI OpenAI 客户端的版本升级而来，请参阅 [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK 迁移]]。如遇任何问题，请在 [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues) 上报告。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK for all OpenAI models. If you are upgrading from a version that used the Spring AI OpenAI client, see [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK Transition]]. Report any issues at [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues).

## 前提条件（Prerequisites）

你需要使用 OpenAI 创建一个 API 密钥，以便访问 ChatGPT 模型。请在 [OpenAI 注册页面](https://platform.openai.com/signup) 创建账户，并在 [API 密钥页面](https://platform.openai.com/account/api-keys) 生成令牌。Spring AI 项目定义了一个名为 `spring.ai.openai.api-key` 的配置属性，你应将其设置为从 openai.com 获取的 `API Key`。导出环境变量是设置该配置属性的一种方式：

> [!quote]- 英文原文
> You will need to create an API key with OpenAI to access ChatGPT models. Create an account at [OpenAI signup page](https://platform.openai.com/signup) and generate the token on the [API Keys page](https://platform.openai.com/account/api-keys). The Spring AI project defines a configuration property named `spring.ai.openai.api-key` that you should set to the value of the `API Key` obtained from openai.com. Exporting an environment variable is one way to set that configuration property:

## 自动配置（Auto-configuration）

Spring AI 为 OpenAI 转录客户端提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenAI Transcription Client. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 转录属性（Transcription Properties）

#### 连接属性（Connection Properties）

前缀 `spring.ai.openai` 用作可让你连接到 OpenAI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai` is used as the property prefix that lets you connect to OpenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.openai.base-url` | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| `spring.ai.openai.api-key` | API 密钥 | - |
| `spring.ai.openai.organization-id` | 可选地指定用于 API 请求的组织。 | - |
| `spring.ai.openai.timeout` | OpenAI 客户端的请求超时时间。 | 60 秒。 |
| `spring.ai.openai.max-retries` | OpenAI 客户端的最大重试次数。 | 3 |
| `spring.ai.openai.proxy` | OpenAI 客户端的代理设置。 | - |
| `spring.ai.openai.custom-headers` | 添加到 OpenAI 客户端请求的自定义 HTTP 头。 | 空 |
| `spring.ai.openai.connection-pool-metrics-enabled` | 是否为底层 OkHttp 客户端启用连接池指标。 | false |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.openai.base-url` | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | `spring.ai.openai.api-key` | The API Key | - |
> | `spring.ai.openai.organization-id` | Optionally you can specify which organization  used for an API request. | - |
> | `spring.ai.openai.timeout` | Request timeout for the OpenAI client. | 60 sec. |
> | `spring.ai.openai.max-retries` | Maximum number of retries for the OpenAI client. | 3 |
> | `spring.ai.openai.proxy` | Proxy settings for the OpenAI client. | - |
> | `spring.ai.openai.custom-headers` | Custom HTTP headers to add to OpenAI client requests. | empty |
> | `spring.ai.openai.connection-pool-metrics-enabled` | Whether to enable connection pool metrics for the underlying OkHttp client. | false |

> [!tip] 提示
> 对于属于多个组织（或通过旧版用户 API 密钥访问其项目）的用户，可以选择指定 API 请求所使用的组织和项目。这些 API 请求的用量将计入指定组织和项目的用量。

> [!quote]- 英文原文
> For users that belong to multiple organizations (or are accessing their projects through their legacy user API key), optionally, you can specify which organization and project is used for an API request. Usage from these API requests will count as usage for the specified organization and project.

#### 配置属性（Configuration Properties）

> [!note] 说明
> 现在，音频转录自动配置的启用和禁用通过带有 `spring.ai.model.audio.transcription` 前缀的顶层属性来配置。
>
> 要启用，请设置 `spring.ai.model.audio.transcription=openai`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.audio.transcription=none`（或任何与 `openai` 不匹配的值）。
>
> 这一改动是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the audio transcription auto-configurations are now configured via top level properties with the prefix `spring.ai.model.audio.transcription`.
>
> To enable, spring.ai.model.audio.transcription=openai (It is enabled by default)
>
> To disable, spring.ai.model.audio.transcription=none (or any value which doesn’t match openai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.openai.audio.transcription` 用作属性前缀，可让你配置 OpenAI 转录模型的重试机制。

> [!quote]- 英文原文
> The prefix `spring.ai.openai.audio.transcription` is used as the property prefix that lets you configure the retry mechanism for the OpenAI transcription model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.audio.transcription` | 启用 OpenAI 音频转录模型 | openai |
| `spring.ai.openai.audio.transcription.base-url` | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| `spring.ai.openai.audio.transcription.api-key` | API 密钥 | - |
| `spring.ai.openai.audio.transcription.organization-id` | 可选地指定用于 API 请求的组织。 | - |
| `spring.ai.openai.audio.transcription.model` | 用于转录的模型 ID。可用模型：`gpt-4o-transcribe`（由 GPT-4o 驱动的语音转文本）、`gpt-4o-mini-transcribe`（由 GPT-4o mini 驱动的语音转文本）、`gpt-4o-transcribe-diarize`（说话人分离）或 `whisper-1`（通用语音识别模型，默认）。 | whisper-1 |
| `spring.ai.openai.audio.transcription.response-format` | 转录输出的格式：`json`、`text`、`srt`、`verbose_json`、`vtt` 或 `diarized_json`（带说话人标签的片段，需要 `gpt-4o-transcribe-diarize`）。 | text |
| `spring.ai.openai.audio.transcription.prompt` | 可选文本，用于引导模型的风格或延续先前的音频片段。提示词应与音频语言匹配。 |  |
| `spring.ai.openai.audio.transcription.language` | 输入音频的语言。以 ISO-639-1 格式提供输入语言将提高准确性并降低延迟。 |  |
| `spring.ai.openai.audio.transcription.temperature` | 采样温度，介于 0 和 1 之间。较高的值（如 0.8）会使输出更随机，而较低的值（如 0.2）会使输出更聚焦、更具确定性。如果设置为 0，模型将使用对数概率自动提高温度，直到达到某些阈值。 | 0 |
| `spring.ai.openai.audio.transcription.timestamp-granularities` | 为此转录填充的时间戳粒度。必须将 `response_format` 设置为 `verbose_json` 才能使用时间戳粒度。支持以下选项中的任意一个或两者：`word` 或 `segment`。注意：片段（segment）时间戳不会带来额外延迟，但生成词级（word）时间戳会产生额外延迟。 | segment |
| `spring.ai.openai.audio.transcription.known-speaker-names` | 说话人名称（最多 4 个），按位置与 `known-speaker-references` 匹配。仅与 `gpt-4o-transcribe-diarize` 一起使用。 |  |
| `spring.ai.openai.audio.transcription.known-speaker-references` | 已知说话人的音频样本（以 data URL 形式提供，例如 `data:audio/wav;base64,…`），按位置与 `known-speaker-names` 匹配。仅与 `gpt-4o-transcribe-diarize` 一起使用。 |  |
| `spring.ai.openai.audio.transcription.chunking-strategy` | 控制如何对音频进行分块。此属性仅支持 `auto`；如需调整语音活动检测（voice activity detection），请以编程方式使用 `OpenAiAudioTranscriptionOptions.Builder`。`whisper-1` 不支持此属性。 |  |
| `spring.ai.openai.audio.transcription.diarized-json-workaround-enabled` | 是否规避一个已知的 OpenAI Java SDK 缺陷（[openai-java#802](https://github.com/openai/openai-java/issues/802)），该缺陷会错误分类 `diarized_json` 响应。请参阅 [[OpenAI Transcription#`diarized_json` SDK 变通方案（diarized_json SDK Workaround）\|`diarized_json` SDK 变通方案]]。 | true |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.model.audio.transcription` | Enable OpenAI Audio Transcription Model | openai |
> | `spring.ai.openai.audio.transcription.base-url` | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | `spring.ai.openai.audio.transcription.api-key` | The API Key | - |
> | `spring.ai.openai.audio.transcription.organization-id` | Optionally you can specify which organization  used for an API request. | - |
> | `spring.ai.openai.audio.transcription.model` | ID of the model to use for transcription. Available models: `gpt-4o-transcribe` (speech-to-text powered by GPT-4o), `gpt-4o-mini-transcribe` (speech-to-text powered by GPT-4o mini), `gpt-4o-transcribe-diarize` (speaker diarization), or `whisper-1` (general-purpose speech recognition model, default). | whisper-1 |
> | `spring.ai.openai.audio.transcription.response-format` | The format of the transcript output: `json`, `text`, `srt`, `verbose_json`, `vtt`, or `diarized_json` (speaker-labeled segments, requires `gpt-4o-transcribe-diarize`). | text |
> | `spring.ai.openai.audio.transcription.prompt` | An optional text to guide the model’s style or continue a previous audio segment. The prompt should match the audio language. |  |
> | `spring.ai.openai.audio.transcription.language` | The language of the input audio. Supplying the input language in ISO-639-1 format will improve accuracy and latency. |  |
> | `spring.ai.openai.audio.transcription.temperature` | The sampling temperature, between 0 and 1. Higher values like 0.8 will make the output more random, while lower values like 0.2 will make it more focused and deterministic. If set to 0, the model will use log probability to automatically increase the temperature until certain thresholds are hit. | 0 |
> | `spring.ai.openai.audio.transcription.timestamp-granularities` | The timestamp granularities to populate for this transcription. response_format must be set to `verbose_json` to use timestamp granularities. Either or both of these options are supported: `word`, or `segment`. Note: There is no additional latency for segment timestamps, but generating word timestamps incurs additional latency. | segment |
> | `spring.ai.openai.audio.transcription.known-speaker-names` | Speaker names (up to 4), positionally matched with `known-speaker-references`. Only used with `gpt-4o-transcribe-diarize`. |  |
> | `spring.ai.openai.audio.transcription.known-speaker-references` | Audio samples (as data URLs, e.g. `data:audio/wav;base64,…​`) of the known speakers, positionally matched with `known-speaker-names`. Only used with `gpt-4o-transcribe-diarize`. |  |
> | `spring.ai.openai.audio.transcription.chunking-strategy` | Controls how the audio is chunked. Only `auto` is supported through this property; use `OpenAiAudioTranscriptionOptions.Builder` programmatically for voice-activity-detection tuning. Not supported by `whisper-1`. |  |
> | `spring.ai.openai.audio.transcription.diarized-json-workaround-enabled` | Whether to work around a known OpenAI Java SDK bug ([openai-java#802](https://github.com/openai/openai-java/issues/802)) that misclassifies `diarized_json` responses. See [[OpenAI Transcription#`diarized_json` SDK 变通方案（diarized_json SDK Workaround）\|diarized_json SDK Workaround]]. | true |

> [!note] 说明
> 你可以覆盖通用的 `spring.ai.openai.base-url`、`spring.ai.openai.api-key`、`spring.ai.openai.organization-id` 属性。如果设置了 `spring.ai.openai.audio.transcription.base-url`、`spring.ai.openai.audio.transcription.api-key` 和 `spring.ai.openai.audio.transcription.organization-id` 属性，它们将优先于通用属性。如果你想为不同的模型和不同的模型端点使用不同的 OpenAI 账户，这会很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.openai.base-url`, `spring.ai.openai.api-key`, `spring.ai.openai.organization-id` properties. The `spring.ai.openai.audio.transcription.base-url`, `spring.ai.openai.audio.transcription.api-key` and `spring.ai.openai.audio.transcription.organization-id` properties if set take precedence over the common properties. This is useful if you want to use different OpenAI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.openai.audio.transcription` 为前缀的属性都可以在运行时覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.openai.audio.transcription` can be overridden at runtime.

## 运行时选项（Runtime Options）

`OpenAiAudioTranscriptionOptions` 类提供了进行转录时可用的选项。启动时会使用 `spring.ai.openai.audio.transcription` 指定的选项，但你可以在运行时覆盖这些选项。

> [!quote]- 英文原文
> The `OpenAiAudioTranscriptionOptions` class provides the options to use when making a transcription. On start-up, the options specified by `spring.ai.openai.audio.transcription` are used but you can override these at runtime.

例如：

> [!quote]- 英文原文
> For example:

```java
OpenAiAudioTranscriptionOptions transcriptionOptions = OpenAiAudioTranscriptionOptions.builder()
    .language("en")
    .prompt("Ask not this, but ask that")
    .temperature(0f)
    .responseFormat(AudioResponseFormat.VTT)
    .build();
AudioTranscriptionPrompt transcriptionRequest = new AudioTranscriptionPrompt(audioFile, transcriptionOptions);
AudioTranscriptionResponse response = openAiTranscriptionModel.call(transcriptionRequest);
```

### 响应元数据（Response Metadata）

对于 `verbose_json` 和 `diarized_json`，`response.getMetadata()` 是一个 `OpenAiAudioTranscriptionResponseMetadata`，除了转录文本之外，还提供 `getDuration()`、`getLanguage()`、`getUsage()`、`getSegments()` 和 `getWords()`。对于其他响应格式，这些内容为 `null`/空。

> [!quote]- 英文原文
> For `verbose_json` and `diarized_json`, `response.getMetadata()` is an `OpenAiAudioTranscriptionResponseMetadata` exposing `getDuration()`, `getLanguage()`, `getUsage()`, `getSegments()` and `getWords()` in addition to the transcribed text. These are `null`/empty for other response formats.

### `diarized_json` SDK 变通方案（diarized_json SDK Workaround）

OpenAI Java SDK（截至 `4.42.0`）会错误分类 `diarized_json` 响应，否则该响应会将原始 JSON 负载作为转录文本暴露出来（[openai-java#802](https://github.com/openai/openai-java/issues/802)）。Spring AI 会检测到这种情况，并自动恢复干净的文本、说话人片段和用量信息。由于 API 不返回 `duration`，该格式的 `duration` 仍然不可用。可以通过 `OpenAiAudioTranscriptionOptions.Builder#diarizedJsonWorkaroundEnabled(false)` 或 `spring.ai.openai.audio.transcription.diarized-json-workaround-enabled=false` 禁用此变通方案。

> [!quote]- 英文原文
> The OpenAI Java SDK (as of `4.42.0`) misclassifies `diarized_json` responses, which would otherwise surface the raw JSON payload as the transcript text ([openai-java#802](https://github.com/openai/openai-java/issues/802)). Spring AI detects this and recovers the clean text, speaker segments and usage automatically. `duration` stays unavailable for this format since the API doesn’t return it. Disable the workaround with `OpenAiAudioTranscriptionOptions.Builder#diarizedJsonWorkaroundEnabled(false)` or `spring.ai.openai.audio.transcription.diarized-json-workaround-enabled=false`.

## 手动配置（Manual Configuration）

将 `spring-ai-openai` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-openai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `OpenAiAudioTranscriptionModel`：

> [!quote]- 英文原文
> Next, create a `OpenAiAudioTranscriptionModel`

```java
var transcriptionOptions = OpenAiAudioTranscriptionOptions.builder()
    .apiKey(System.getenv("OPENAI_API_KEY"))
    .responseFormat(AudioResponseFormat.TEXT)
    .temperature(0f)
    .build();

var openAiAudioTranscriptionModel = OpenAiAudioTranscriptionModel.builder()
    .options(transcriptionOptions)
    .build();

var audioFile = new FileSystemResource("/path/to/your/resource/speech/jfk.flac");

AudioTranscriptionPrompt transcriptionRequest = new AudioTranscriptionPrompt(audioFile, transcriptionOptions);
AudioTranscriptionResponse response = openAiAudioTranscriptionModel.call(transcriptionRequest);
```

## 自定义 HTTP 客户端（Customizing the HTTP Client）

Spring AI 在底层使用官方 `openai-java` SDK，并用由 `SpringAiOpenAiHttpClient.Builder` 构建的自定义 OkHttp 客户端配置其 HTTP 传输。你可以通过暴露一个或多个 `OpenAiHttpClientBuilderCustomizer` bean，在底层 `OkHttpClient` 创建之前拦截该 builder。每个 customizer 都会收到所有 OpenAI 模型（聊天、嵌入、图像、音频、审核）共用的同一个 builder，因此自定义会统一生效。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK under the hood and configures its HTTP transport with a custom OkHttp client built by `SpringAiOpenAiHttpClient.Builder`. You can intercept that builder before the underlying `OkHttpClient` is created by exposing one or more `OpenAiHttpClientBuilderCustomizer` beans. Each customizer receives the same builder used by every OpenAI model (chat, embedding, image, audio, moderation), so the customization applies uniformly.

```java
@FunctionalInterface
public interface OpenAiHttpClientBuilderCustomizer {
    void customize(SpringAiOpenAiHttpClient.Builder builder);
}
```

典型用例包括：

- 注册 OkHttp `Interceptor` 实例（认证、传播标头、自定义日志记录）；

- 替换 dispatcher 的 `ExecutorService`（例如，将异步 I/O 路由到虚拟线程）；

- 配置 builder 提供的代理、SSL、主机名验证或连接池大小。

> [!quote]- 英文原文
> Typical use cases include:
>
> - registering OkHttp `Interceptor` instances (authentication, propagation headers, custom logging);
>
> - swapping the dispatcher `ExecutorService` (for example, to route async I/O through virtual threads);
>
> - configuring proxy, SSL, hostname verification, or the connection-pool sizing exposed by the builder.

当存在多个 customizer 时，它们会按 `@Order` / `Ordered` 顺序在 Spring AI 自身的默认值之后应用，因此用户代码会胜出。

> [!quote]- 英文原文
> When several customizers are present, they are applied in `@Order` / `Ordered` order, after Spring AI’s own defaults, so user code wins.

通过 `OpenAi*Model.Builder` 手动装配模型时，也可以使用同一个钩子：

> [!quote]- 英文原文
> The same hook is available when wiring a model manually via the `OpenAi*Model.Builder`:

```java
var chatModel = OpenAiChatModel.builder()
    .options(OpenAiChatOptions.builder().model("gpt-4o").build())
    .httpClientBuilderCustomizer(myCustomizer)
    .build();
```

## 示例代码（Example Code）

- [OpenAiAudioTranscriptionModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/transcription/OpenAiAudioTranscriptionModelIT.java) 测试提供了一些使用该库的常规示例。

> [!quote]- 英文原文
> - The [OpenAiAudioTranscriptionModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/transcription/OpenAiAudioTranscriptionModelIT.java) test provides some general examples how to use the library.

**来源**：[OpenAI 转录](https://docs.spring.io/spring-ai/reference/integrations/models/openai/transcription.html) · Spring AI 2.1.1 · 译于 2026-12-20
