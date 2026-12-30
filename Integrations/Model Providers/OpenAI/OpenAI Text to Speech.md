---
title: OpenAI 文本转语音（TTS）
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/speech.html
source_title: OpenAI Text-to-Speech (TTS)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI 文本转语音（TTS）（OpenAI Text-to-Speech (TTS)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 简介（Introduction）

音频 API 基于 OpenAI 的 TTS（文本转语音）模型提供语音端点，使用户能够：

- 为写好的博客文章配音。

- 用多种语言生成口语音频。

- 使用流式传输提供实时音频输出。

> [!quote]- 英文原文
> The Audio API provides a speech endpoint based on OpenAI’s TTS (text-to-speech) model, enabling users to:
>
> - Narrate a written blog post.
>
> - Produce spoken audio in multiple languages.
>
> - Give real-time audio output using streaming.

> [!note] 说明
> Spring AI 对所有 OpenAI 模型都使用官方 `openai-java` SDK。如果你是从使用 Spring AI OpenAI 客户端的版本升级而来，请参阅 [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK 迁移]]。如遇任何问题，请在 [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues) 上报告。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK for all OpenAI models. If you are upgrading from a version that used the Spring AI OpenAI client, see [[Upgrading to 2.0#OpenAI Java SDK 迁移（OpenAI Java SDK Transition）|OpenAI Java SDK Transition]]. Report any issues at [Spring AI GitHub Issues](https://github.com/spring-projects/spring-ai/issues).

## 前提条件（Prerequisites）

1. 创建一个 OpenAI 账户并获取 API 密钥。你可以在 [OpenAI 注册页面](https://platform.openai.com/signup) 注册，并在 [API 密钥页面](https://platform.openai.com/account/api-keys) 生成 API 密钥。

2. 将 `spring-ai-openai` 依赖添加到项目的构建文件。更多信息请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> 1. Create an OpenAI account and obtain an API key. You can sign up at the [OpenAI signup page](https://platform.openai.com/signup) and generate an API key on the [API Keys page](https://platform.openai.com/account/api-keys).
>
> 2. Add the `spring-ai-openai` dependency to your project’s build file. For more information, refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section.

## 自动配置（Auto-configuration）

Spring AI 为 OpenAI 文本转语音客户端提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenAI Text-to-Speech Client. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 语音属性（Speech Properties）

### 连接属性（Connection Properties）

前缀 `spring.ai.openai` 用作连接 OpenAI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai` is used as the property prefix that lets you connect to OpenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.openai.base-url | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| spring.ai.openai.api-key | API 密钥 | - |
| spring.ai.openai.organization-id | 可选地指定用于 API 请求的组织。 | - |
| spring.ai.openai.timeout | OpenAI 客户端的请求超时时间。 | 60 秒。 |
| spring.ai.openai.max-retries | OpenAI 客户端的最大重试次数。 | 3 |
| spring.ai.openai.proxy | OpenAI 客户端的代理设置。 | - |
| spring.ai.openai.custom-headers | 添加到 OpenAI 客户端请求的自定义 HTTP 头。 | 空 |
| spring.ai.openai.connection-pool-metrics-enabled | 是否为底层 OkHttp 客户端启用连接池指标。 | false |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.openai.base-url | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | spring.ai.openai.api-key | The API Key | - |
> | spring.ai.openai.organization-id | Optionally you can specify which organization  used for an API request. | - |
> | spring.ai.openai.timeout | Request timeout for the OpenAI client. | 60 sec. |
> | spring.ai.openai.max-retries | Maximum number of retries for the OpenAI client. | 3 |
> | spring.ai.openai.proxy | Proxy settings for the OpenAI client. | - |
> | spring.ai.openai.custom-headers | Custom HTTP headers to add to OpenAI client requests. | empty |
> | spring.ai.openai.connection-pool-metrics-enabled | Whether to enable connection pool metrics for the underlying OkHttp client. | false |

> [!tip] 提示
> 对于属于多个组织（或通过旧版用户 API 密钥访问其项目）的用户，可以选择指定 API 请求所使用的组织和项目。这些 API 请求的用量将计入指定组织和项目的用量。

> [!quote]- 英文原文
> For users that belong to multiple organizations (or are accessing their projects through their legacy user API key), optionally, you can specify which organization and project is used for an API request. Usage from these API requests will count as usage for the specified organization and project.

### 配置属性（Configuration Properties）

> [!note] 说明
> 现在，音频语音自动配置的启用和禁用通过带有 `spring.ai.model.audio.speech` 前缀的顶层属性来配置。
>
> 要启用，请设置 `spring.ai.model.audio.speech=openai`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.audio.speech=none`（或任何与 `openai` 不匹配的值）。
>
> 这一改动是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the audio speech auto-configurations are now configured via top level properties with the prefix `spring.ai.model.audio.speech`.
>
> To enable, spring.ai.model.audio.speech=openai (It is enabled by default)
>
> To disable, spring.ai.model.audio.speech=none (or any value which doesn’t match openai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.openai.audio.speech` 用作配置 OpenAI 文本转语音客户端的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai.audio.speech` is used as the property prefix that lets you configure the OpenAI Text-to-Speech client.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.audio.speech | 启用音频语音模型 | openai |
| spring.ai.openai.audio.speech.base-url | 要连接的 URL | [api.openai.com](https://api.openai.com) |
| spring.ai.openai.audio.speech.api-key | API 密钥 | - |
| spring.ai.openai.audio.speech.organization-id | 可选地指定用于 API 请求的组织。 | - |
| spring.ai.openai.audio.speech.model | 用于生成音频的模型 ID。可用模型：`gpt-4o-mini-tts`（默认，针对速度与成本优化）、`gpt-4o-tts`（更高质量）、`tts-1`（旧版，针对速度优化）或 `tts-1-hd`（旧版，针对质量优化）。 | gpt-4o-mini-tts |
| spring.ai.openai.audio.speech.voice | 用于合成的语音。对于 OpenAI 的 TTS API，可选所选模型支持的语音之一：alloy、echo、fable、onyx、nova 和 shimmer。 | alloy |
| spring.ai.openai.audio.speech.response-format | 音频输出的格式。支持的格式有 mp3、opus、aac、flac、wav 和 pcm。 | mp3 |
| spring.ai.openai.audio.speech.speed | 语音合成的语速。可接受的范围为 0.25（最慢）到 4.0（最快）。 | 1.0 |
| spring.ai.openai.audio.speech.instructions | 语音表达的控制指令（例如语调、语速）。仅受 `gpt-4o-mini-tts` 等模型支持；`tts-1` 和 `tts-1-hd` 会忽略它。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.audio.speech | Enable Audio Speech Model | openai |
> | spring.ai.openai.audio.speech.base-url | The URL to connect to | [api.openai.com](https://api.openai.com) |
> | spring.ai.openai.audio.speech.api-key | The API Key | - |
> | spring.ai.openai.audio.speech.organization-id | Optionally you can specify which organization  used for an API request. | - |
> | spring.ai.openai.audio.speech.model | ID of the model to use for generating the audio. Available models: `gpt-4o-mini-tts` (default, optimized for speed and cost), `gpt-4o-tts` (higher quality), `tts-1` (legacy, optimized for speed), or `tts-1-hd` (legacy, optimized for quality). | gpt-4o-mini-tts |
> | spring.ai.openai.audio.speech.voice | The voice to use for synthesis. For OpenAI’s TTS API, One of the available voices for the chosen model: alloy, echo, fable, onyx, nova, and shimmer. | alloy |
> | spring.ai.openai.audio.speech.response-format | The format of the audio output. Supported formats are mp3, opus, aac, flac, wav, and pcm. | mp3 |
> | spring.ai.openai.audio.speech.speed | The speed of the voice synthesis. The acceptable range is from 0.25 (slowest) to 4.0 (fastest). | 1.0 |
> | spring.ai.openai.audio.speech.instructions | Control instructions for the voice delivery (e.g. tone, pace). Only supported by models such as `gpt-4o-mini-tts`; ignored by `tts-1` and `tts-1-hd`. | - |

> [!note] 说明
> 你可以覆盖通用的 `spring.ai.openai.base-url`、`spring.ai.openai.api-key`、`spring.ai.openai.organization-id` 属性。如果设置了 `spring.ai.openai.audio.speech.base-url`、`spring.ai.openai.audio.speech.api-key` 和 `spring.ai.openai.audio.speech.organization-id` 属性，它们将优先于通用属性。如果你想为不同的模型和不同的模型端点使用不同的 OpenAI 账户，这会很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.openai.base-url`, `spring.ai.openai.api-key`, `spring.ai.openai.organization-id` properties. The `spring.ai.openai.audio.speech.base-url`, `spring.ai.openai.audio.speech.api-key` and `spring.ai.openai.audio.speech.organization-id` properties if set take precedence over the common properties. This is useful if you want to use different OpenAI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.openai.audio.speech` 为前缀的属性都可以在运行时覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.openai.audio.speech` can be overridden at runtime.

## 运行时选项（Runtime Options）

`OpenAiAudioSpeechOptions` 类提供了发出文本转语音请求时可用的选项。启动时会使用 `spring.ai.openai.audio.speech` 指定的选项，但你可以在运行时覆盖这些选项。

> [!quote]- 英文原文
> The `OpenAiAudioSpeechOptions` class provides the options to use when making a text-to-speech request. On start-up, the options specified by `spring.ai.openai.audio.speech` are used but you can override these at runtime.

`OpenAiAudioSpeechOptions` 类实现了 `TextToSpeechOptions` 接口，同时提供可移植的配置选项和 OpenAI 特有的配置选项。

> [!quote]- 英文原文
> The `OpenAiAudioSpeechOptions` class implements the `TextToSpeechOptions` interface, providing both portable and OpenAI-specific configuration options.

例如：

> [!quote]- 英文原文
> For example:

```java
OpenAiAudioSpeechOptions speechOptions = OpenAiAudioSpeechOptions.builder()
    .model("gpt-4o-mini-tts")
    .voice(OpenAiAudioSpeechOptions.Voice.ALLOY)
    .responseFormat(OpenAiAudioSpeechOptions.AudioResponseFormat.MP3)
    .speed(1.0)
    .instructions("Friendly; warm tone; natural pauses")
    .build();

TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt("Hello, this is a text-to-speech example.", speechOptions);
TextToSpeechResponse response = openAiAudioSpeechModel.call(speechPrompt);
```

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
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `OpenAiAudioSpeechModel`：

> [!quote]- 英文原文
> Next, create an `OpenAiAudioSpeechModel`:

```java
var openAiAudioSpeechModel = OpenAiAudioSpeechModel.builder()
    .options(OpenAiAudioSpeechOptions.builder()
        .apiKey(System.getenv("OPENAI_API_KEY"))
        .build())
    .build();

var speechOptions = OpenAiAudioSpeechOptions.builder()
    .responseFormat(OpenAiAudioSpeechOptions.AudioResponseFormat.MP3)
    .speed(1.0)
    .model("gpt-4o-mini-tts")
    .build();

var speechPrompt = new TextToSpeechPrompt("Hello, this is a text-to-speech example.", speechOptions);
TextToSpeechResponse response = openAiAudioSpeechModel.call(speechPrompt);

// Accessing metadata (rate limit info)
OpenAiAudioSpeechResponseMetadata metadata = (OpenAiAudioSpeechResponseMetadata) response.getMetadata();

byte[] responseAsBytes = response.getResult().getOutput();
```

## 流式实时音频（Streaming Real-time Audio）

语音 API 使用分块传输编码（chunk transfer encoding）支持实时音频流式传输。这意味着，在完整文件生成并可供访问之前就可以播放音频。

> [!quote]- 英文原文
> The Speech API provides support for real-time audio streaming using chunk transfer encoding. This means that the audio is able to be played before the full file has been generated and made accessible.

`OpenAiAudioSpeechModel` 实现了 `StreamingTextToSpeechModel` 接口，同时提供标准调用和流式调用能力。

> [!quote]- 英文原文
> The `OpenAiAudioSpeechModel` implements the `StreamingTextToSpeechModel` interface, providing both standard and streaming capabilities.

```java
var openAiAudioSpeechModel = OpenAiAudioSpeechModel.builder()
    .options(OpenAiAudioSpeechOptions.builder()
        .apiKey(System.getenv("OPENAI_API_KEY"))
        .build())
    .build();

OpenAiAudioSpeechOptions speechOptions = OpenAiAudioSpeechOptions.builder()
    .voice(OpenAiAudioSpeechOptions.Voice.ALLOY)
    .speed(1.0)
    .responseFormat(OpenAiAudioSpeechOptions.AudioResponseFormat.MP3)
    .model("gpt-4o-mini-tts")
    .build();

TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt("Today is a wonderful day to build something people love!", speechOptions);

Flux<TextToSpeechResponse> responseStream = openAiAudioSpeechModel.stream(speechPrompt);

// You can also stream raw audio bytes directly
Flux<byte[]> audioByteStream = openAiAudioSpeechModel.stream("Hello, world!");
```

流中的每个元素最多携带 8 KB 音频，这是 `OpenAiAudioSpeechModel` 从底层 HTTP 响应中拉取字节时使用的内部读取缓冲区大小；数据块可能更小，具体取决于每次读取时来自 OpenAI 的数据量。

> [!quote]- 英文原文
> Each element of the stream carries at most 8 KB of audio, the internal read-buffer size `OpenAiAudioSpeechModel` uses when pulling bytes from the underlying HTTP response; chunks can be smaller than that, depending on how much data has arrived from OpenAI at the time of each read.

> [!tip] 提示
> 如果你需要将这个流交给只接受阻塞式 `java.io.InputStream` 的 API，请参阅[[Audio Models Text to Speech#以阻塞式 `InputStream` 消费流（Consuming the Stream as a Blocking InputStream）|将流作为阻塞式 InputStream 消费]]，了解重要的实践和经过测试的参考实现。

> [!quote]- 英文原文
> If you need to hand this stream to an API that only accepts a blocking `java.io.InputStream`, see [[Audio Models Text to Speech#以阻塞式 `InputStream` 消费流（Consuming the Stream as a Blocking InputStream）|Consuming the Stream as a Blocking InputStream]] for the practices that matter and a tested reference implementation.

每个打开的流在整个响应期间都会占用一个线程，因此 `OpenAiAudioSpeechModel` 在专用的有界弹性调度器（bounded-elastic scheduler）上运行流式传输，而不是使用 Reactor 共享的 `Schedulers.boundedElastic()`，从而避免繁重的语音流式负载让应用中其他无关的阻塞工作得不到资源。可以通过 `OpenAiAudioSpeechModel.builder().streamScheduler(customScheduler)` 覆盖这一调度器，以在多个组件间共享调度器，或根据预期的并发流负载调整线程池大小。

> [!quote]- 英文原文
> Each open stream pins a thread for its whole response duration, so `OpenAiAudioSpeechModel` runs streaming on a dedicated bounded-elastic scheduler rather than Reactor’s shared `Schedulers.boundedElastic()`, keeping heavy speech-streaming load from starving unrelated blocking work elsewhere in the application. Override it with `OpenAiAudioSpeechModel.builder().streamScheduler(customScheduler)` to share a scheduler across components or to size the pool differently for expected concurrent-stream load.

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

- [OpenAiAudioSpeechModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/audio/OpenAiAudioSpeechModelIT.java) 测试提供了一些使用该库的常规示例。

> [!quote]- 英文原文
> - The [OpenAiAudioSpeechModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/audio/OpenAiAudioSpeechModelIT.java) test provides some general examples of how to use the library.

**来源**：[OpenAI Text-to-Speech (TTS)](https://docs.spring.io/spring-ai/reference/integrations/models/openai/speech.html) · Spring AI 2.1.1 · 译于 2026-12-20
