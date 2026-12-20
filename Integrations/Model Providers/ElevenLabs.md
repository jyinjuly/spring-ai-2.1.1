---
title: ElevenLabs 文本转语音（TTS）
source: https://docs.spring.io/spring-ai/reference/integrations/models/elevenlabs.html
source_title: ElevenLabs Text-to-Speech (TTS)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# ElevenLabs 文本转语音（TTS）（ElevenLabs Text-to-Speech (TTS)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 简介（Introduction）

ElevenLabs 利用深度学习提供听起来自然的语音合成软件。其 AI 音频模型能够以 32 种语言生成逼真、多样且贴合上下文的语音、人声和音效。ElevenLabs 文本转语音 API 让用户能够用超逼真的 AI 旁白，为任何书籍、文章、PDF、新闻邮件或文本赋予生命力。

> [!quote]- 英文原文
> ElevenLabs provides natural-sounding speech synthesis software using deep learning. Its AI audio models generate realistic, versatile, and contextually-aware speech, voices, and sound effects across 32 languages. The ElevenLabs Text-to-Speech API enables users to bring any book, article, PDF, newsletter, or text to life with ultra-realistic AI narration.

## 前置条件（Prerequisites）

1. 创建一个 ElevenLabs 账户并获取 API 密钥。你可以在 [ElevenLabs 注册页面](https://elevenlabs.io/sign-up)注册。登录后，可以在个人资料页面找到你的 API 密钥。

2. 将 `spring-ai-elevenlabs` 依赖添加到项目的构建文件中。有关更多信息，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]部分。

> [!quote]- 英文原文
> 1. Create an ElevenLabs account and obtain an API key. You can sign up at the [ElevenLabs signup page](https://elevenlabs.io/sign-up). Your API key can be found on your profile page after logging in.
>
> 2. Add the `spring-ai-elevenlabs` dependency to your project’s build file. For more information, refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section.

## 自动配置（Auto-configuration）

Spring AI 为 ElevenLabs 文本转语音客户端提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the ElevenLabs Text-to-Speech Client. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-elevenlabs</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-elevenlabs'
}
```

> [!tip] 提示
> 有关将 Spring AI BOM 添加到构建文件的说明，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]部分。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 语音属性（Speech Properties）

### 连接属性（Connection Properties）

前缀 `spring.ai.elevenlabs` 用作**所有** ElevenLabs 相关配置（包括连接和 TTS 特定设置）的属性前缀。该前缀定义在 `ElevenLabsConnectionProperties` 中。

> [!quote]- 英文原文
> The prefix `spring.ai.elevenlabs` is used as the property prefix for **all** ElevenLabs related configurations (both connection and TTS specific settings). This is defined in `ElevenLabsConnectionProperties`.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.elevenlabs.base-url` | ElevenLabs API 的基础 URL。 | [api.elevenlabs.io](https://api.elevenlabs.io) |
| `spring.ai.elevenlabs.api-key` | 你的 ElevenLabs API 密钥。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.elevenlabs.base-url | The base URL for the ElevenLabs API. | [api.elevenlabs.io](https://api.elevenlabs.io) |
> | spring.ai.elevenlabs.api-key | Your ElevenLabs API key. | - |

### 配置属性（Configuration Properties）

> [!note] 说明
> 音频语音自动配置的启用和禁用现在通过前缀为 `spring.ai.model.audio.speech` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.audio.speech=elevenlabs`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.audio.speech=none`（或任何与 `elevenlabs` 不匹配的值）。
>
> 做出这一更改是为了允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the audio speech auto-configurations are now configured via top level properties with the prefix `spring.ai.model.audio.speech`.
>
> To enable, spring.ai.model.audio.speech=elevenlabs (It is enabled by default)
>
> To disable, spring.ai.model.audio.speech=none (or any value which doesn’t match elevenlabs)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.elevenlabs.tts` 专门用作配置 ElevenLabs 文本转语音客户端的属性前缀。该前缀定义在 `ElevenLabsSpeechProperties` 中。

> [!quote]- 英文原文
> The prefix `spring.ai.elevenlabs.tts` is used as the property prefix to configure the ElevenLabs Text-to-Speech client, specifically. This is defined in `ElevenLabsSpeechProperties`.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.audio.speech` | 启用音频语音模型。 | `elevenlabs` |
| `spring.ai.elevenlabs.tts.model-id` | 要使用的模型 ID。 | - |
| `spring.ai.elevenlabs.tts.voice-id` | 必填：要使用的声音 ID。这里是**声音 ID**，而不是声音名称。 | - |
| `spring.ai.elevenlabs.tts.output-format` | 生成音频的输出格式。请参阅下方的[[ElevenLabs#^output-formats\|输出格式]]。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.audio.speech | Enable Audio Speech Model | elevenlabs |
> | spring.ai.elevenlabs.tts.model-id | The ID of the model to use. | - |
> | spring.ai.elevenlabs.tts.voice-id | Required: the ID of the voice to use. This is the **voice ID**, not the voice name. | - |
> | spring.ai.elevenlabs.tts.output-format | The output format for the generated audio. See [[ElevenLabs#^output-formats\|Output Formats]] below. | - |

> [!note] 说明
> 基础 URL 和 API 密钥由所有 ElevenLabs 模型共享，并通过 `spring.ai.elevenlabs.base-url` 和 `spring.ai.elevenlabs.api-key` 设置。不过，除非你有特定理由要为不同的 ElevenLabs 服务使用不同的凭据，否则通常建议为了简单起见使用全局的 `spring.ai.elevenlabs` 前缀。更具体的 `tts` 属性会覆盖全局属性。

> [!quote]- 英文原文
> The base URL and API key are shared by all ElevenLabs models and set with `spring.ai.elevenlabs.base-url` and `spring.ai.elevenlabs.api-key`. However, it is generally recommended to use the global `spring.ai.elevenlabs` prefix for simplicity, unless you have a specific reason to use different credentials for different ElevenLabs services. The more specific `tts` properties will override the global ones.

> [!tip] 提示
> 所有以 `spring.ai.elevenlabs.tts` 为前缀的属性都可以在运行时覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.elevenlabs.tts` can be overridden at runtime.

表 1. 可用的输出格式

| 枚举值 | 描述 |
| --- | --- |
| MP3_22050_32 | MP3，22.05 kHz，32 kbps |
| MP3_44100_32 | MP3，44.1 kHz，32 kbps |
| MP3_44100_64 | MP3，44.1 kHz，64 kbps |
| MP3_44100_96 | MP3，44.1 kHz，96 kbps |
| MP3_44100_128 | MP3，44.1 kHz，128 kbps |
| MP3_44100_192 | MP3，44.1 kHz，192 kbps |
| PCM_8000 | PCM，8 kHz |
| PCM_16000 | PCM，16 kHz |
| PCM_22050 | PCM，22.05 kHz |
| PCM_24000 | PCM，24 kHz |
| PCM_44100 | PCM，44.1 kHz |
| PCM_48000 | PCM，48 kHz |
| ULAW_8000 | µ-law，8 kHz |
| ALAW_8000 | A-law，8 kHz |
| OPUS_48000_32 | Opus，48 kHz，32 kbps |
| OPUS_48000_64 | Opus，48 kHz，64 kbps |
| OPUS_48000_96 | Opus，48 kHz，96 kbps |
| OPUS_48000_128 | Opus，48 kHz，128 kbps |
| OPUS_48000_192 | Opus，48 kHz，192 kbps |

^output-formats

> [!quote]- 英文原文
> Table 1. Available Output Formats
>
> | Enum Value | Description |
> | --- | --- |
> | MP3_22050_32 | MP3, 22.05 kHz, 32 kbps |
> | MP3_44100_32 | MP3, 44.1 kHz, 32 kbps |
> | MP3_44100_64 | MP3, 44.1 kHz, 64 kbps |
> | MP3_44100_96 | MP3, 44.1 kHz, 96 kbps |
> | MP3_44100_128 | MP3, 44.1 kHz, 128 kbps |
> | MP3_44100_192 | MP3, 44.1 kHz, 192 kbps |
> | PCM_8000 | PCM, 8 kHz |
> | PCM_16000 | PCM, 16 kHz |
> | PCM_22050 | PCM, 22.05 kHz |
> | PCM_24000 | PCM, 24 kHz |
> | PCM_44100 | PCM, 44.1 kHz |
> | PCM_48000 | PCM, 48 kHz |
> | ULAW_8000 | µ-law, 8 kHz |
> | ALAW_8000 | A-law, 8 kHz |
> | OPUS_48000_32 | Opus, 48 kHz, 32 kbps |
> | OPUS_48000_64 | Opus, 48 kHz, 64 kbps |
> | OPUS_48000_96 | Opus, 48 kHz, 96 kbps |
> | OPUS_48000_128 | Opus, 48 kHz, 128 kbps |
> | OPUS_48000_192 | Opus, 48 kHz, 192 kbps |

## 运行时选项（Runtime Options）

`ElevenLabsTextToSpeechOptions` 类提供了发起文本转语音请求时可以使用的选项。启动时，将使用由 `spring.ai.elevenlabs.tts` 指定的选项，但你可以在运行时覆盖这些选项。可用的选项如下：

> [!quote]- 英文原文
> The `ElevenLabsTextToSpeechOptions` class provides options to use when making a text-to-speech request. On start-up, the options specified by `spring.ai.elevenlabs.tts` are used, but you can override these at runtime. The following options are available:

- `modelId`：要使用的模型的 ID。

- `voiceId`：要使用的声音的 ID。

- `outputFormat`：生成音频的输出格式。

- `voiceSettings`：包含声音设置的对象，例如 `stability`、`similarityBoost`、`style`、`useSpeakerBoost` 和 `speed`。

- `enableLogging`：用于启用或禁用日志记录的布尔值。

- `languageCode`：输入文本的语言代码（例如，英语为“en”）。

- `pronunciationDictionaryLocators`：发音词典定位符的列表。

- `seed`：用于生成随机数的种子，以便复现结果。

- `previousText`：主文本之前的文本，用于多轮对话中的上下文。

- `nextText`：主文本之后的文本，用于多轮对话中的上下文。

- `previousRequestIds`：对话中之前轮次的请求 ID。

- `nextRequestIds`：对话中后续轮次的请求 ID。

- `applyTextNormalization`：应用文本规范化（“auto”、“on” 或 “off”）。

- `applyLanguageTextNormalization`：应用语言文本规范化。

> [!quote]- 英文原文
> - `modelId`: The ID of the model to use.
>
> - `voiceId`: The ID of the voice to use.
>
> - `outputFormat`: The output format of the generated audio.
>
> - `voiceSettings`: An object containing voice settings such as `stability`, `similarityBoost`, `style`, `useSpeakerBoost`, and `speed`.
>
> - `enableLogging`: A boolean to enable or disable logging.
>
> - `languageCode`: The language code of the input text (e.g., "en" for English).
>
> - `pronunciationDictionaryLocators`: A list of pronunciation dictionary locators.
>
> - `seed`: A seed for random number generation, for reproducibility.
>
> - `previousText`: Text before the main text, for context in multi-turn conversations.
>
> - `nextText`: Text after the main text, for context in multi-turn conversations.
>
> - `previousRequestIds`: Request IDs from previous turns in a conversation.
>
> - `nextRequestIds`: Request IDs for subsequent turns in a conversation.
>
> - `applyTextNormalization`: Apply text normalization ("auto", "on", or "off").
>
> - `applyLanguageTextNormalization`: Apply language text normalization.

例如：

> [!quote]- 英文原文
> For example:

```java
ElevenLabsTextToSpeechOptions speechOptions = ElevenLabsTextToSpeechOptions.builder()
    .model("eleven_multilingual_v2")
    .voiceId("your_voice_id")
    .outputFormat(ElevenLabsApi.OutputFormat.MP3_44100_128.getValue())
    .build();

TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt("Hello, this is a text-to-speech example.", speechOptions);
TextToSpeechResponse response = elevenLabsTextToSpeechModel.call(speechPrompt);
```

### 使用声音设置（Using Voice Settings）

你可以在选项中提供 `VoiceSettings` 来自定义声音输出。这样可以控制稳定性、相似度等属性。

> [!quote]- 英文原文
> You can customize the voice output by providing `VoiceSettings` in the options. This allows you to control properties like stability and similarity.

```java
// stability, similarity boost, style, speaker boost, speed
var voiceSettings = new ElevenLabsApi.SpeechRequest.VoiceSettings(0.75, 0.75, 0.0, true, 1.0);

ElevenLabsTextToSpeechOptions speechOptions = ElevenLabsTextToSpeechOptions.builder()
    .model("eleven_multilingual_v2")
    .voiceId("your_voice_id")
    .voiceSettings(voiceSettings)
    .build();

TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt("This is a test with custom voice settings!", speechOptions);
TextToSpeechResponse response = elevenLabsTextToSpeechModel.call(speechPrompt);
```

## 手动配置（Manual Configuration）

将 `spring-ai-elevenlabs` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-elevenlabs` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-elevenlabs</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-elevenlabs'
}
```

> [!tip] 提示
> 有关将 Spring AI BOM 添加到构建文件的说明，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]部分。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `ElevenLabsTextToSpeechModel`：

> [!quote]- 英文原文
> Next, create an `ElevenLabsTextToSpeechModel`:

```java
ElevenLabsApi elevenLabsApi = ElevenLabsApi.builder()
		.apiKey(System.getenv("ELEVEN_LABS_API_KEY"))
		.build();

ElevenLabsTextToSpeechModel elevenLabsTextToSpeechModel = ElevenLabsTextToSpeechModel.builder()
	.elevenLabsApi(elevenLabsApi)
	.options(ElevenLabsTextToSpeechOptions.builder()
		.model("eleven_turbo_v2_5")
		.voiceId("your_voice_id") // e.g. "9BWtsMINqrJLrRacOk9x"
		.outputFormat("mp3_44100_128")
		.build())
	.build();

// The call will use the default options configured above.
TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt("Hello, this is a text-to-speech example.");
TextToSpeechResponse response = elevenLabsTextToSpeechModel.call(speechPrompt);

byte[] responseAsBytes = response.getResult().getOutput();
```

## 实时音频流式传输（Streaming Real-time Audio）

ElevenLabs 语音 API 使用分块传输编码支持实时音频流式传输。这样，在生成整个音频文件之前就可以开始播放音频。

> [!quote]- 英文原文
> The ElevenLabs Speech API supports real-time audio streaming using chunk transfer encoding. This allows audio playback to begin before the entire audio file is generated.

```java
ElevenLabsApi elevenLabsApi = ElevenLabsApi.builder()
		.apiKey(System.getenv("ELEVEN_LABS_API_KEY"))
		.build();

ElevenLabsTextToSpeechModel elevenLabsTextToSpeechModel = ElevenLabsTextToSpeechModel.builder()
	.elevenLabsApi(elevenLabsApi)
	.build();

ElevenLabsTextToSpeechOptions streamingOptions = ElevenLabsTextToSpeechOptions.builder()
    .model("eleven_turbo_v2_5")
    .voiceId("your_voice_id")
    .outputFormat("mp3_44100_128")
    .build();

TextToSpeechPrompt speechPrompt = new TextToSpeechPrompt("Today is a wonderful day to build something people love!", streamingOptions);

Flux<TextToSpeechResponse> responseStream = elevenLabsTextToSpeechModel.stream(speechPrompt);

// Process the stream, e.g., play the audio chunks
responseStream.subscribe(speechResponse -> {
    byte[] audioChunk = speechResponse.getResult().getOutput();
    // Play the audioChunk
});
```

## 语音 API（Voices API）

ElevenLabs Voices API 允许你检索有关可用声音、其设置以及默认声音设置的信息。你可以使用此 API 找到语音请求中要使用的 `voiceId`。

> [!quote]- 英文原文
> The ElevenLabs Voices API allows you to retrieve information about available voices, their settings, and default voice settings. You can use this API to discover the `voiceId`s to use in your speech requests.

要使用 Voices API，你需要创建一个 `ElevenLabsVoicesApi` 实例：

> [!quote]- 英文原文
> To use the Voices API, you’ll need to create an instance of `ElevenLabsVoicesApi`:

```java
ElevenLabsVoicesApi voicesApi = ElevenLabsVoicesApi.builder()
        .apiKey(System.getenv("ELEVEN_LABS_API_KEY"))
        .build();
```

然后可以使用以下方法：

- `getVoices()`：检索所有可用声音的列表。

- `getDefaultVoiceSettings()`：获取声音的默认设置。

- `getVoiceSettings(String voiceId)`：返回特定声音的设置。

- `getVoice(String voiceId)`：返回特定声音的元数据。

> [!quote]- 英文原文
> You can then use the following methods:
>
> - `getVoices()`: Retrieves a list of all available voices.
>
> - `getDefaultVoiceSettings()`: Gets the default settings for voices.
>
> - `getVoiceSettings(String voiceId)`: Returns the settings for a specific voice.
>
> - `getVoice(String voiceId)`: Returns metadata about a specific voice.

示例：

> [!quote]- 英文原文
> Example:

```java
// Get all voices
ResponseEntity<ElevenLabsVoicesApi.Voices> voicesResponse = voicesApi.getVoices();
List<ElevenLabsVoicesApi.Voice> voices = voicesResponse.getBody().voices();

// Get default voice settings
ResponseEntity<ElevenLabsVoicesApi.VoiceSettings> defaultSettingsResponse = voicesApi.getDefaultVoiceSettings();
ElevenLabsVoicesApi.VoiceSettings defaultSettings = defaultSettingsResponse.getBody();

// Get settings for a specific voice
ResponseEntity<ElevenLabsVoicesApi.VoiceSettings> voiceSettingsResponse = voicesApi.getVoiceSettings(voiceId);
ElevenLabsVoicesApi.VoiceSettings voiceSettings = voiceSettingsResponse.getBody();

// Get details for a specific voice
ResponseEntity<ElevenLabsVoicesApi.Voice> voiceDetailsResponse = voicesApi.getVoice(voiceId);
ElevenLabsVoicesApi.Voice voiceDetails = voiceDetailsResponse.getBody();
```

## 示例代码（Example Code）

- [ElevenLabsTextToSpeechModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-elevenlabs/src/test/java/org/springframework/ai/elevenlabs/ElevenLabsTextToSpeechModelIT.java) 测试提供了一些关于如何使用该库的通用示例。

- [ElevenLabsApiIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-elevenlabs/src/test/java/org/springframework/ai/elevenlabs/api/ElevenLabsApiIT.java) 测试提供了使用底层 `ElevenLabsApi` 的示例。

> [!quote]- 英文原文
> - The [ElevenLabsTextToSpeechModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-elevenlabs/src/test/java/org/springframework/ai/elevenlabs/ElevenLabsTextToSpeechModelIT.java) test provides some general examples of how to use the library.
>
> - The [ElevenLabsApiIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-elevenlabs/src/test/java/org/springframework/ai/elevenlabs/api/ElevenLabsApiIT.java) test provides examples of using the low-level `ElevenLabsApi`.

**来源**：[ElevenLabs Text-to-Speech (TTS)](https://docs.spring.io/spring-ai/reference/integrations/models/elevenlabs.html) · Spring AI 2.1.1 · 译于 2026-12-20
