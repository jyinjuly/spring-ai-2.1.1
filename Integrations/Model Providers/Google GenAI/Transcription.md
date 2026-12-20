---
title: Google GenAI 转录
source: https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/transcription.html
source_title: Google GenAI Transcriptions
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google GenAI 转录（Google GenAI Transcriptions）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过 `GoogleGenAiTranscriptionModel` 支持使用 Google 的 [Gemini Transcribe](https://ai.google.dev/gemini-api/docs/models/gemini-3.5-transcribe) 模型进行音频转录，它是可移植的 `TranscriptionModel` 接口的一个实现。音频通过 Google Gen AI SDK（`com.google.genai`）以内联方式发送到 Gemini 转录模型，模型则返回转录文本。Gemini Developer API 和 Vertex AI 均受支持。

> [!quote]- 英文原文
> Spring AI supports audio transcription with Google’s [Gemini Transcribe](https://ai.google.dev/gemini-api/docs/models/gemini-3.5-transcribe) models through the `GoogleGenAiTranscriptionModel`, an implementation of the portable `TranscriptionModel` interface. The audio is sent inline to a Gemini transcription model through the Google Gen AI SDK (`com.google.genai`), and the model replies with the transcription text. Both the Gemini Developer API and Vertex AI are supported.

此实现提供两种身份验证模式：

- **Gemini Developer API**：使用 API 密钥进行快速原型设计和开发。

- **Vertex AI**：使用 Google Cloud 凭据进行生产部署，并获得企业级功能。

> [!quote]- 英文原文
> This implementation provides two authentication modes:
>
> - **Gemini Developer API**: Use an API key for quick prototyping and development
>
> - **Vertex AI**: Use Google Cloud credentials for production deployments with enterprise features

## 前提条件（Prerequisites）

请选择以下认证方法之一：

> [!quote]- 英文原文
> Choose one of the following authentication methods:

### 选项 1：Gemini Developer API（API 密钥）（Option 1: Gemini Developer API (API Key)）

- 从 [Google AI Studio](https://aistudio.google.com/app/apikey) 获取 API 密钥。

- 将 API 密钥设置为环境变量，或在应用程序属性中进行配置。

> [!quote]- 英文原文
> - Obtain an API key from the [Google AI Studio](https://aistudio.google.com/app/apikey)
>
> - Set the API key as an environment variable or in your application properties

### 选项 2：Vertex AI（Google Cloud）（Option 2: Vertex AI (Google Cloud)）

- 安装适用于你的操作系统的 [gcloud](https://cloud.google.com/sdk/docs/install) CLI。

- 运行以下命令进行身份验证。将 `PROJECT_ID` 替换为你的 Google Cloud 项目 ID，将 `ACCOUNT` 替换为你的 Google Cloud 用户名。

> [!quote]- 英文原文
> - Install the [gcloud](https://cloud.google.com/sdk/docs/install) CLI, appropriate for your OS.
>
> - Authenticate by running the following command. Replace `PROJECT_ID` with your Google Cloud project ID and `ACCOUNT` with your Google Cloud username.

```none
gcloud config set project <PROJECT_ID> &&
gcloud auth application-default login <ACCOUNT>
```

或者，将 `spring.ai.google.genai.transcription.credentials-uri` 指向一个服务账号 JSON 文件，并同时设置 `spring.ai.google.genai.transcription.project-id`。默认的 Vertex AI 位置为 `global`。

> [!quote]- 英文原文
> Alternatively, point `spring.ai.google.genai.transcription.credentials-uri` at a service account JSON, together with `spring.ai.google.genai.transcription.project-id`. The default Vertex AI location is `global`.

### 添加仓库和 BOM（Add Repositories and BOM）

Spring AI 制品发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为了帮助管理依赖，Spring AI 提供了 BOM（物料清单，bill of materials），以确保整个项目中使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 Google GenAI 转录模型提供 Spring Boot 自动配置。要启用它，请将以下依赖项添加到项目的 Maven `pom.xml` 文件：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Google GenAI Transcription Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-transcription</artifactId>
</dependency>
```

或者将其添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-google-genai-transcription'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 转录属性（Transcription Properties）

### 连接属性（Connection Properties）

前缀 `spring.ai.google.genai.transcription` 用作属性前缀，用于连接 Gemini API。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.transcription` is used as the property prefix that lets you connect to the Gemini API.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.google.genai.transcription.api-key` | Gemini Developer API 的 API 密钥。提供后，客户端会使用 Gemini Developer API 而不是 Vertex AI。 | - |
| `spring.ai.google.genai.transcription.project-id` | Google Cloud Platform 项目 ID（Vertex AI 模式必需）。 | - |
| `spring.ai.google.genai.transcription.location` | Google Cloud 区域（Vertex AI 模式必需），例如 `global`、`us`、`eu`。 | `global` |
| `spring.ai.google.genai.transcription.credentials-uri` | 指向 Google Cloud 凭据 JSON 的 URI。提供时，会用它创建用于身份验证的 `GoogleCredentials` 实例；未设置时，使用应用默认凭据（ADC）。 | - |
| `spring.ai.google.genai.transcription.vertex-ai` | 显式启用 Vertex AI 模式。当同时存在 API 密钥和 Vertex AI 配置时很有用；否则模式会自动确定（API 密钥优先）。 | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.google.genai.transcription.api-key | API key for Gemini Developer API. When provided, the client uses the Gemini Developer API instead of Vertex AI. | - |
> | spring.ai.google.genai.transcription.project-id | Google Cloud Platform project ID (required for Vertex AI mode). | - |
> | spring.ai.google.genai.transcription.location | Google Cloud region (required for Vertex AI mode), e.g. `global`, `us`, `eu`. | global |
> | spring.ai.google.genai.transcription.credentials-uri | URI to a Google Cloud credentials JSON. When provided, it is used to create a `GoogleCredentials` instance for authentication; when unset, Application Default Credentials (ADC) are used. | - |
> | spring.ai.google.genai.transcription.vertex-ai | Explicitly enable Vertex AI mode. Useful when both an API key and Vertex AI configuration are present; otherwise the mode is determined automatically (API key wins). | false |

### 启用和禁用转录自动配置（Enabling and Disabling Transcription Auto-Configuration）

Spring AI 使用配置属性 `spring.ai.model.audio.transcription` 来启用或禁用转录模型。

> [!quote]- 英文原文
> Spring AI uses the configuration property `spring.ai.model.audio.transcription` to let you enable or disable the transcription model.

要启用，请将 `spring.ai.model.audio.transcription` 设置为 `google-genai`（默认已启用）。

> [!quote]- 英文原文
> To enable, `spring.ai.model.audio.transcription` set to `google-genai` (It is enabled by default).

要禁用，请将 `spring.ai.model.audio.transcription` 设置为 `none`（或任何不等于 `google-genai` 的值）。

> [!quote]- 英文原文
> To disable, `spring.ai.model.audio.transcription` set to `none` (or any value which doesn’t match `google-genai`).

当需要支持多个不同的转录提供方时，此配置很有用。

> [!quote]- 英文原文
> This configuration is useful to allow multiple different transcription providers.

```application.properties
spring.ai.model.audio.transcription=google-genai
```

### 转录生成属性（Transcription Generation Properties）

前缀 `spring.ai.google.genai.transcription` 是用于配置转录模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.transcription` is the property prefix that lets you configure the transcription model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.google.genai.transcription.model` | 要使用的 Gemini 转录模型（`gemini-3.5-transcribe` 或 `gemini-3.5-transcribe-live`）。 | `gemini-3.5-transcribe` |
| `spring.ai.google.genai.transcription.prompt` | 指导转录的自然语言指令（例如格式要求、词汇提示）。 | `Transcribe the audio.` |
| `spring.ai.google.genai.transcription.language` | 音频的 BCP-47 语言代码（例如 `en-US`），在转录指令中用作提示。 | - |
| `spring.ai.google.genai.transcription.temperature` | 用于转录请求的采样温度。 | - |
| `spring.ai.google.genai.transcription.top-p` | 采样时要考虑的 token 最大累积概率（核采样）。 | - |
| `spring.ai.google.genai.transcription.top-k` | 采样时要考虑的 token 最大数量（top-k 采样）。 | - |
| `spring.ai.google.genai.transcription.candidate-count` | 要生成的转录候选数量。 | - |
| `spring.ai.google.genai.transcription.max-output-tokens` | 转录中要生成的 token 最大数量。 | - |
| `spring.ai.google.genai.transcription.stop-sequences` | 模型停止生成转录的序列。 | - |
| `spring.ai.google.genai.transcription.response-mime-type` | 转录响应的 MIME 类型（例如 `text/plain`）。 | - |
| `spring.ai.google.genai.transcription.presence-penalty` | 根据 token 是否出现在生成的转录中而对其施加的惩罚。 | - |
| `spring.ai.google.genai.transcription.frequency-penalty` | 根据 token 在生成的转录中出现的频率而对其施加的惩罚。 | - |
| `spring.ai.google.genai.transcription.seed` | 用于确定性采样的种子。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.google.genai.transcription.model | The Gemini transcription model to use (`gemini-3.5-transcribe` or `gemini-3.5-transcribe-live`). | gemini-3.5-transcribe |
> | spring.ai.google.genai.transcription.prompt | Natural-language instruction guiding the transcription (e.g. formatting, vocabulary hints). | Transcribe the audio. |
> | spring.ai.google.genai.transcription.language | BCP-47 language code of the audio (e.g. `en-US`), used as a hint in the transcription instruction. | - |
> | spring.ai.google.genai.transcription.temperature | Sampling temperature to use for the transcription request. | - |
> | spring.ai.google.genai.transcription.top-p | The maximum cumulative probability of tokens to consider when sampling (nucleus sampling). | - |
> | spring.ai.google.genai.transcription.top-k | The maximum number of tokens to consider when sampling (top-k sampling). | - |
> | spring.ai.google.genai.transcription.candidate-count | Number of transcription candidates to generate. | - |
> | spring.ai.google.genai.transcription.max-output-tokens | The maximum number of tokens to generate in the transcription. | - |
> | spring.ai.google.genai.transcription.stop-sequences | Sequences where the model stops generating the transcription. | - |
> | spring.ai.google.genai.transcription.response-mime-type | The MIME type of the transcription response (e.g. `text/plain`). | - |
> | spring.ai.google.genai.transcription.presence-penalty | Penalty applied to tokens based on their presence in the generated transcription. | - |
> | spring.ai.google.genai.transcription.frequency-penalty | Penalty applied to tokens based on their frequency in the generated transcription. | - |
> | spring.ai.google.genai.transcription.seed | Seed used for deterministic sampling. | - |

## 模型选择（Model Selection）

有两种 Gemini 转录模型可用：

- `gemini-3.5-transcribe`（默认）通过标准的 `generateContent` 请求转录音频文件。

- `gemini-3.5-transcribe-live` 专为通过 Gemini Live API 进行实时（流式）语音转文本而设计。

> [!quote]- 英文原文
> Two Gemini transcription models are available:
>
> - `gemini-3.5-transcribe` (the default) transcribes audio files through a standard `generateContent` request.
>
> - `gemini-3.5-transcribe-live` is designed for real-time (streaming) speech-to-text through the Gemini Live API.

## 运行时选项（Runtime Options）

`GoogleGenAiAudioTranscriptionOptions` 类提供了执行转录时可用的选项。启动时，会使用由 `spring.ai.google.genai.transcription` 属性指定的选项，但你可以在运行时覆盖这些选项。

> [!quote]- 英文原文
> The `GoogleGenAiAudioTranscriptionOptions` class provides the options to use when making a transcription. On start up, the options specified by the `spring.ai.google.genai.transcription` properties are used, but you can override these at runtime.

例如：

> [!quote]- 英文原文
> For example:

```java
GoogleGenAiAudioTranscriptionOptions transcriptionOptions = GoogleGenAiAudioTranscriptionOptions.builder()
    .model("gemini-3.5-transcribe")
    .prompt("Transcribe this interview verbatim, including speaker labels.")
    .language("en-US")
    .temperature(0.1f)
    .build();

AudioTranscriptionPrompt transcriptionRequest = new AudioTranscriptionPrompt(audioFile, transcriptionOptions);
AudioTranscriptionResponse response = transcriptionModel.call(transcriptionRequest);
```

## 示例控制器（Sample Controller）

创建一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-google-genai-transcription` 添加到你的依赖项中。

> [!quote]- 英文原文
> Create a new Spring Boot project and add the `spring-ai-starter-model-google-genai-transcription` to your dependencies.

在 `src/main/resources` 下添加一个 `application.properties` 文件，以启用并配置 Google GenAI 转录模型：

> [!quote]- 英文原文
> Add an `application.properties` file under `src/main/resources` to enable and configure the Google GenAI transcription model:

### 使用 Gemini Developer API（API 密钥）（Using Gemini Developer API (API Key)）

```application.properties
spring.ai.google.genai.transcription.api-key=YOUR_API_KEY
spring.ai.google.genai.transcription.model=gemini-3.5-transcribe
spring.ai.google.genai.transcription.language=en-US
```

### 使用 Vertex AI（Using Vertex AI）

```application.properties
spring.ai.google.genai.transcription.project-id=YOUR_PROJECT_ID
spring.ai.google.genai.transcription.location=YOUR_PROJECT_LOCATION
spring.ai.google.genai.transcription.model=gemini-3.5-transcribe
```

```java
@RestController
public class TranscriptionController {

    private final GoogleGenAiTranscriptionModel transcriptionModel;

    @Value("classpath:/speech/jfk.flac")
    private Resource audioFile;

    TranscriptionController(GoogleGenAiTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @GetMapping("/ai/transcription")
    public String transcribe() {
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(this.audioFile);
        AudioTranscriptionResponse response = this.transcriptionModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

## 手动配置（Manual Configuration）

将 `spring-ai-google-genai-transcription` 依赖添加到项目的 Maven `pom.xml` 文件：

> [!quote]- 英文原文
> Add the `spring-ai-google-genai-transcription` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-google-genai-transcription</artifactId>
</dependency>
```

或者将其添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-google-genai-transcription'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `GoogleGenAiTranscriptionModel`：

> [!quote]- 英文原文
> Next, create a `GoogleGenAiTranscriptionModel`:

### 使用 API 密钥（Using API Key）

```java
var connectionDetails = GoogleGenAiTranscriptionConnectionDetails.builder()
    .apiKey(System.getenv("GOOGLE_API_KEY"))
    .build();

var options = GoogleGenAiAudioTranscriptionOptions.builder()
    .model("gemini-3.5-transcribe")
    .language("en-US")
    .build();

var transcriptionModel = new GoogleGenAiTranscriptionModel(connectionDetails, options);

var audioFile = new FileSystemResource("/path/to/audio.wav");
AudioTranscriptionResponse response = transcriptionModel
    .call(new AudioTranscriptionPrompt(audioFile));
System.out.println(response.getResult().getOutput());
```

### 使用 Vertex AI（Using Vertex AI）

```java
var connectionDetails = GoogleGenAiTranscriptionConnectionDetails.builder()
    .projectId(System.getenv("GOOGLE_CLOUD_PROJECT"))
    .location(System.getenv("GOOGLE_CLOUD_LOCATION"))
    .build();

var options = GoogleGenAiAudioTranscriptionOptions.builder()
    .model("gemini-3.5-transcribe")
    .language("en-US")
    .build();

var transcriptionModel = new GoogleGenAiTranscriptionModel(connectionDetails, options);

var audioFile = new FileSystemResource("/path/to/audio.wav");
AudioTranscriptionResponse response = transcriptionModel
    .call(new AudioTranscriptionPrompt(audioFile));
System.out.println(response.getResult().getOutput());
```

**来源**：[Google GenAI Transcriptions](https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/transcription.html) · Spring AI 2.1.1 · 译于 2026-12-20
