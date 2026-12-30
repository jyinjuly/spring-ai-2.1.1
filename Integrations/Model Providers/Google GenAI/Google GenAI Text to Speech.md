---
title: Google GenAI 文本转语音
source: https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/speech.html
source_title: Google GenAI Text-to-Speech (TTS)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google GenAI 文本转语音（Google GenAI Text-to-Speech (TTS)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过 `GoogleGenAiTextToSpeechModel` 支持使用 Google [Gemini-TTS](https://ai.google.dev/gemini-api/docs/speech-generation) 模型进行文本转语音，它是可移植的 `TextToSpeechModel` 接口的一个实现。

> [!quote]- 英文原文
> Spring AI supports text to speech with Google [Gemini-TTS](https://ai.google.dev/gemini-api/docs/speech-generation) models through the `GoogleGenAiTextToSpeechModel`, an implementation of the portable `TextToSpeechModel` interface.

> [!note] 说明
> Gemini-TTS 由 Google GenAI SDK（`com.google.genai`）提供支持，这也是 Google GenAI 聊天、嵌入和图像模型所使用的客户端。语音通过 `generateContent` 搭配 `AUDIO` 响应模态和 `speechConfig` 生成，而不是通过旧版 `google-cloud-texttospeech` 库。

> [!quote]- 英文原文
> Gemini-TTS is backed by the Google GenAI SDK (`com.google.genai`), the same client used by the Google GenAI chat, embedding and image models. Speech is generated through `generateContent` with the `AUDIO` response modality and a `speechConfig`, not through the legacy `google-cloud-texttospeech` library.

## 前提条件（Prerequisites）

请选择以下认证方法之一：

> [!quote]- 英文原文
> Choose one of the following authentication methods:

### 选项 1：Gemini Developer API（API 密钥）（Option 1: Gemini Developer API (API Key)）

- 从 [Google AI Studio](https://aistudio.google.com/app/apikey) 获取 API 密钥。

- 将 API 密钥设置为环境变量，或在应用程序属性中进行配置。无需 Google Cloud 项目。

> [!quote]- 英文原文
> - Obtain an API key from the [Google AI Studio](https://aistudio.google.com/app/apikey)
>
> - Set the API key as an environment variable or in your application properties. No Google Cloud project is required.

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

- 或者，将 `spring.ai.google.genai.credentials-uri` 指向一个服务账号 JSON 文件。

> [!quote]- 英文原文
> - Alternatively, point `spring.ai.google.genai.credentials-uri` at a service account JSON.

## 自动配置（Auto-configuration）

Spring AI 为 Google GenAI 文本转语音模型提供 Spring Boot 自动配置。要启用它，请将以下依赖项添加到项目的 Maven `pom.xml` 文件：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Google GenAI Text To Speech Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-tts</artifactId>
</dependency>
```

或者将其添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-google-genai-tts'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 文本转语音属性（Text To Speech Properties）

### 连接属性（Connection Properties）

前缀 `spring.ai.google.genai` 用作属性前缀，用于连接 Gemini API。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai` is used as the property prefix that lets you connect to the Gemini API.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.google.genai.api-key` | Gemini Developer API 的 API 密钥。提供后，客户端会使用 Gemini Developer API 而不是 Vertex AI。 | - |
| `spring.ai.google.genai.project-id` | Google Cloud 项目 ID（Vertex AI 模式必需）。 | - |
| `spring.ai.google.genai.location` | Vertex AI 位置。 | `global` |
| `spring.ai.google.genai.credentials-uri` | 指向 Google Cloud 凭据 JSON 的资源 URI。未设置时，使用应用默认凭据（ADC）。仅适用于 Vertex AI。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.google.genai.api-key | API key for the Gemini Developer API. When provided, the client uses the Gemini Developer API instead of Vertex AI. | - |
> | spring.ai.google.genai.project-id | The Google Cloud project ID (required for Vertex AI mode). | - |
> | spring.ai.google.genai.location | The Vertex AI location. | global |
> | spring.ai.google.genai.credentials-uri | Resource URI to a Google Cloud credentials JSON. When unset, Application Default Credentials (ADC) are used. Only applies to Vertex AI. | - |

### 启用和禁用文本转语音自动配置（Enabling and Disabling Text To Speech Auto-Configuration）

Spring AI 使用配置属性 `spring.ai.model.audio.speech` 来启用或禁用 TTS 模型。

> [!quote]- 英文原文
> Spring AI uses the configuration property `spring.ai.model.audio.speech` to let you enable or disable the tts model.

要启用，请将 `spring.ai.model.audio.speech` 设置为 `google-genai`（默认已启用）。

> [!quote]- 英文原文
> To enable, `spring.ai.model.audio.speech` set to `google-genai` (It is enabled by default).

要禁用，请将 `spring.ai.model.audio.speech` 设置为 `none`（或任何不等于 `google-genai` 的值）。

> [!quote]- 英文原文
> To disable, `spring.ai.model.audio.speech` set to `none` (or any value which doesn’t match `google-genai`).

当需要支持多个不同的 TTS 提供方时，此配置很有用。

> [!quote]- 英文原文
> This configuration is useful to allow multiple different tts providers.

```application.properties
spring.ai.model.audio.speech=google-genai
```

### 文本转语音生成属性（Text To Speech generation Properties）

前缀 `spring.ai.google.genai.tts` 是用于配置 TTS 模型的属性前缀。这些属性映射到以 `AUDIO` 响应模态请求的 `GenerateContentConfig` 的 `speechConfig` 字段。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.tts` is the property prefix that lets you configure the tts model. These properties map to the `speechConfig` field of a `GenerateContentConfig` requested with the `AUDIO` response modality.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.google.genai.tts.model` | 要使用的 Gemini-TTS 模型。可选值为 `gemini-2.5-flash-tts`、`gemini-2.5-pro-tts`、`gemini-2.5-flash-lite-tts` 之一。 | `gemini-2.5-flash-tts` |
| `spring.ai.google.genai.tts.voice-name` | 用于单说话人合成的预置语音名称（映射到 `speechConfig.voiceConfig.prebuiltVoiceConfig.voiceName`），例如 `Kore`、`Leda`、`Callirrhoe`。与 `speaker-voice-configs` 互斥。 | `Kore` |
| `spring.ai.google.genai.tts.language-code` | 语音合成的语言代码（ISO 639-1，映射到 `speechConfig.languageCode`），例如 `en`。 | - |
| `spring.ai.google.genai.tts.style-prompt` | 可选的自然语言风格指令，说明文本应如何朗读，例如“Say the following in a curious way”。它会前置拼接到 `TextToSpeechPrompt` 所携带的文本之前。 | - |
| `spring.ai.google.genai.tts.speaker-voice-configs` | 用于多说话人合成的说话人-语音映射列表（映射到 `speechConfig.multiSpeakerVoiceConfig.speakerVoiceConfigs`）。必须恰好提供两个条目，每个条目将一个 `speaker`（与文本中使用的说话人标签匹配）与一个 `voice-name`（预置语音）配对。与 `voice-name` 互斥。 | - |
| `spring.ai.google.genai.tts.multi-speaker-turns` | 要合成的多说话人轮次列表，渲染为 `Speaker: text` 行，并取代 `TextToSpeechPrompt` 中传入的纯文本。每个条目将一个 `speaker`（与 `speaker-voice-configs` 中的某个说话人匹配）与该轮次要朗读的 `text` 配对。 | - |
| `spring.ai.google.genai.tts.audio-encoding` | 音频字节流的格式。Gemini-TTS 模型始终生成 24 kHz、16 位、单声道 PCM 音频；`PCM` 返回原始字节，`LINEAR16` 则将其封装在 WAV 头中。可选值为 `LINEAR16`、`PCM` 之一。 | `LINEAR16` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.google.genai.tts.model | The Gemini-TTS model to use. One of `gemini-2.5-flash-tts`, `gemini-2.5-pro-tts`, `gemini-2.5-flash-lite-tts`. | gemini-2.5-flash-tts |
> | spring.ai.google.genai.tts.voice-name | The name of the prebuilt voice to use for single-speaker synthesis (maps to `speechConfig.voiceConfig.prebuiltVoiceConfig.voiceName`), for example `Kore`, `Leda`, `Callirrhoe`. Mutually exclusive with `speaker-voice-configs`. | Kore |
> | spring.ai.google.genai.tts.language-code | The language code (ISO 639-1) for the speech synthesis (maps to `speechConfig.languageCode`), for example `en`. | - |
> | spring.ai.google.genai.tts.style-prompt | Optional natural-language styling instructions describing how the text should be spoken, for example "Say the following in a curious way". It is prepended to the text carried by the `TextToSpeechPrompt`. | - |
> | spring.ai.google.genai.tts.speaker-voice-configs | List of speaker-to-voice mappings for multi-speaker synthesis (maps to `speechConfig.multiSpeakerVoiceConfig.speakerVoiceConfigs`). Exactly two entries must be provided, each pairing a `speaker` (matching the speaker label used in the text) with a `voice-name` (a prebuilt voice). Mutually exclusive with `voice-name`. | - |
> | spring.ai.google.genai.tts.multi-speaker-turns | List of multi-speaker turns to synthesize, rendered as `Speaker: text` lines and used instead of the plain text passed in the `TextToSpeechPrompt`. Each entry pairs a `speaker` (matching a speaker from `speaker-voice-configs`) with the `text` to speak for that turn. | - |
> | spring.ai.google.genai.tts.audio-encoding | The format of the audio byte stream. The Gemini-TTS models always produce 24 kHz, 16-bit, mono PCM audio; `PCM` returns the raw bytes and `LINEAR16` wraps them in a WAV header. One of `LINEAR16`, `PCM`. | LINEAR16 |

> [!note] 说明
> Google GenAI SDK 还通过 `speechConfig.voiceConfig.replicatedVoiceConfig` 支持语音克隆（一段语音样本加上一份录制好的同意声明）。这通过 `GoogleGenAiAudioSpeechOptions.ReplicatedVoice` 以编程方式提供（参见[[Google GenAI Text to Speech#运行时选项（Runtime Options）|运行时选项]]），不能通过配置属性绑定。

> [!quote]- 英文原文
> The Google GenAI SDK also supports voice cloning through `speechConfig.voiceConfig.replicatedVoiceConfig` (a voice sample plus a recorded consent). This is exposed programmatically via `GoogleGenAiAudioSpeechOptions.ReplicatedVoice` (see [[Google GenAI Text to Speech#运行时选项（Runtime Options）|Runtime Options]]) and is not bindable through configuration properties.

> [!tip] 提示
> Gemini-TTS 模型仅通过自然语言进行引导：不存在 `speed`、`pitch` 或音量参数。请通过文本本身或 `style-prompt` 选项来控制语调、语速、口音和情感。

> [!quote]- 英文原文
> The Gemini-TTS models are steered with natural language only: there are no `speed`, `pitch` or volume parameters. Control tone, pace, accent and emotion through the text itself or the `style-prompt` option.

## 模型选择（Model Selection）

Google 提供具有不同能力的多个 Gemini-TTS 模型代系：

- `gemini-2.5-flash-tts` 具有低延迟和高成本效益，同时支持单说话人与多说话人合成，非常适合实时语音助手和高并发的日常应用。

- `gemini-2.5-pro-tts` 为播客生成、有声书和客户支持等结构化工作流提供高度可控性。

- `gemini-2.5-flash-lite-tts` 是一个低延迟、高成本效益的 Preview 模型，仅支持单说话人合成。

> [!quote]- 英文原文
> Google offers different Gemini-TTS model generations with different capabilities:
>
> - `gemini-2.5-flash-tts` is low latency and cost-efficient, and supports both single- and multi-speaker synthesis. Ideal for real-time voice assistants and high-volume, everyday applications.
>
> - `gemini-2.5-pro-tts` offers high control for structured workflows such as podcast generation, audiobooks, and customer support.
>
> - `gemini-2.5-flash-lite-tts` is a low-latency, cost-efficient Preview model that supports single-speaker synthesis only.

所有 Gemini-TTS 模型均可控：自然语言风格指令（既可以嵌入文本，也可以通过 `style-prompt` 设置）能够引导语调、语速、口音和情感表达。

> [!quote]- 英文原文
> All Gemini-TTS models are controllable: natural-language styling instructions (either embedded in the text or set via `style-prompt`) can guide tone, pace, accent and emotional expression.

## 运行时选项（Runtime Options）

`GoogleGenAiAudioSpeechOptions` 类提供了发起 TTS 请求时可用的选项。启动时，会使用由 `spring.ai.google.genai.tts` 属性指定的选项，但你可以在运行时覆盖这些选项。

> [!quote]- 英文原文
> The `GoogleGenAiAudioSpeechOptions` class provides the options to use when making a tts. On start up, the options specified by the `spring.ai.google.genai.tts` properties are used, but you can override these at runtime.

例如，使用选定的语音和风格提示词进行单说话人合成：

> [!quote]- 英文原文
> For example, single-speaker synthesis with a chosen voice and style prompt:

```java
GoogleGenAiAudioSpeechOptions ttsOptions = GoogleGenAiAudioSpeechOptions.builder()
    .model("gemini-2.5-flash-tts")
    .voiceName("Kore")
    .languageCode("en")
    .stylePrompt("Say the following in a curious way")
    .build();

TextToSpeechPrompt ttsRequest = new TextToSpeechPrompt(text, ttsOptions);
TextToSpeechResponse response = ttsModel.call(ttsRequest);
```

或者进行多说话人合成：文本中标明每位说话人，而 `speakerVoiceConfigs` 将每位说话人映射到一个语音：

> [!quote]- 英文原文
> Or multi-speaker synthesis, where the text names each speaker and `speakerVoiceConfigs` maps each speaker to a voice:

```java
GoogleGenAiAudioSpeechOptions ttsOptions = GoogleGenAiAudioSpeechOptions.builder()
    .model("gemini-2.5-flash-tts")
    .speakerVoiceConfigs(List.of(
        new SpeakerVoiceConfig("Sam", "Kore"),
        new SpeakerVoiceConfig("Bob", "Charon")))
    .build();

String text = """
        Sam: How's it going today?
        Bob: Not too bad, how about you?
        """;

TextToSpeechPrompt ttsRequest = new TextToSpeechPrompt(text, ttsOptions);
TextToSpeechResponse response = ttsModel.call(ttsRequest);
```

多说话人输入也可以直接通过 `multiSpeakerTurns` 提供，而不必依赖模型从纯文本中解析说话人标签：

> [!quote]- 英文原文
> Multi-speaker input can also be provided directly through `multiSpeakerTurns`, instead of relying on the model to parse speaker labels from plain text:

```java
GoogleGenAiAudioSpeechOptions ttsOptions = GoogleGenAiAudioSpeechOptions.builder()
    .model("gemini-2.5-flash-tts")
    .speakerVoiceConfigs(List.of(
        new SpeakerVoiceConfig("Sam", "Kore"),
        new SpeakerVoiceConfig("Bob", "Charon")))
    .multiSpeakerTurns(List.of(
        new MultiSpeakerTurn("Sam", "How's it going today?"),
        new MultiSpeakerTurn("Bob", "Not too bad, how about you?")))
    .build();

TextToSpeechPrompt ttsRequest = new TextToSpeechPrompt("ignored, turns take precedence", ttsOptions);
TextToSpeechResponse response = ttsModel.call(ttsRequest);
```

语音克隆通过复刻语音（replicated voice）实现，其中包括一段 24 kHz、16 位、单声道 WAV 语音样本，以及录制好的同意声明，或先前已验证同意声明的签名：

> [!quote]- 英文原文
> Voice cloning is supported through a replicated voice (a 24 kHz, 16-bit, mono WAV voice sample together with a recorded consent, or the signature of a previously verified consent):

```java
byte[] voiceSample = Files.readAllBytes(Path.of("voice-sample.wav"));
byte[] consent = Files.readAllBytes(Path.of("consent.wav"));

GoogleGenAiAudioSpeechOptions ttsOptions = GoogleGenAiAudioSpeechOptions.builder()
    .model("gemini-2.5-flash-tts")
    .replicatedVoice(new GoogleGenAiAudioSpeechOptions.ReplicatedVoice(
        voiceSample, consent, "audio/wav", null))
    .build();

TextToSpeechPrompt ttsRequest = new TextToSpeechPrompt(text, ttsOptions);
TextToSpeechResponse response = ttsModel.call(ttsRequest);
```

## 示例控制器（Sample Controller）

创建一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-google-genai-tts` 添加到你的依赖项中。

> [!quote]- 英文原文
> Create a new Spring Boot project and add the `spring-ai-starter-model-google-genai-tts` to your dependencies.

在 `src/main/resources` 下添加一个 `application.properties` 文件：

> [!quote]- 英文原文
> Add an `application.properties` file under `src/main/resources`:

### 使用 Gemini Developer API（API 密钥）（Using Gemini Developer API (API Key)）

```application.properties
spring.ai.google.genai.api-key=YOUR_API_KEY
spring.ai.google.genai.tts.model=gemini-2.5-flash-tts
spring.ai.google.genai.tts.voice-name=Kore
```

### 使用 Vertex AI（Using Vertex AI）

```application.properties
spring.ai.google.genai.project-id=YOUR_PROJECT_ID
spring.ai.google.genai.location=global
spring.ai.google.genai.tts.model=gemini-2.5-flash-tts
spring.ai.google.genai.tts.voice-name=Kore
```

```java
@RestController
public class TextToSpeechController {

    private final GoogleGenAiTextToSpeechModel ttsModel;

    TextToSpeechController(GoogleGenAiTextToSpeechModel ttsModel) {
        this.ttsModel = ttsModel;
    }

    @GetMapping("/ai/tts")
    public List<Speech> synthetize(String text) {
        TextToSpeechPrompt ttsRequest = new TextToSpeechPrompt(text);
        TextToSpeechResponse response = ttsModel.call(ttsRequest);
        return response.getResults();
    }
}
```

## 手动配置（Manual Configuration）

将 `spring-ai-google-genai-tts` 依赖添加到项目的 Maven `pom.xml` 文件：

> [!quote]- 英文原文
> Add the `spring-ai-google-genai-tts` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-google-genai-tts</artifactId>
</dependency>
```

或者将其添加到 Gradle 的 `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-google-genai-tts'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `GoogleGenAiTextToSpeechModel`：

> [!quote]- 英文原文
> Next, create a `GoogleGenAiTextToSpeechModel`:

### 使用 API 密钥（Using API Key）

```java
var connectionDetails = GoogleGenAiTextToSpeechConnectionDetails.builder()
    .apiKey(System.getenv("GOOGLE_API_KEY"))
    .build();

var options = GoogleGenAiAudioSpeechOptions.builder()
    .model("gemini-2.5-flash-tts")
    .voiceName("Kore")
    .build();

var ttsModel = new GoogleGenAiTextToSpeechModel(connectionDetails, options);

TextToSpeechResponse response = ttsModel
    .call(new TextToSpeechPrompt("Hello from Spring AI and Gemini text to speech."));
System.out.println(response.getResults());
```

### 使用 Vertex AI（Using Vertex AI）

```java
var connectionDetails = GoogleGenAiTextToSpeechConnectionDetails.builder()
    .projectId("YOUR_PROJECT_ID")
    .location("global")
    .build();

var options = GoogleGenAiAudioSpeechOptions.builder()
    .model("gemini-2.5-flash-tts")
    .voiceName("Kore")
    .build();

var ttsModel = new GoogleGenAiTextToSpeechModel(connectionDetails, options);

TextToSpeechResponse response = ttsModel
    .call(new TextToSpeechPrompt("Hello from Spring AI and Gemini text to speech."));
System.out.println(response.getResults());
```

**来源**：[Google GenAI Text-to-Speech (TTS)](https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/speech.html) · Spring AI 2.1.1 · 译于 2026-12-20
