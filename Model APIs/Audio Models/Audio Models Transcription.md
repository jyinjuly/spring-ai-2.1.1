---
title: 转写 API
source: https://docs.spring.io/spring-ai/reference/models/audio/transcription.html
source_title: Transcription API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 转写 API（Transcription API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过 `TranscriptionModel` 接口提供统一的语音转文本（Speech-to-Text）转写 API。这让你可以编写可移植的代码，在不同转写提供方之间通用。

> [!quote]- 英文原文
> Spring AI provides a unified API for Speech-to-Text transcription through the `TranscriptionModel` interface. This allows you to write portable code that works across different transcription providers.

## 支持的提供方（Supported Providers）

- [[OpenAI Transcription|OpenAI 的 Whisper API]]

- [[Google GenAI Transcription|Google GenAI 转写 API]]

- [[Quixotic AI Jinfer (Community) Transcription|Quixotic AI 转写（本地、JVM 内）]]

> [!quote]- 英文原文
> - [[OpenAI Transcription|OpenAI’s Whisper API]]
>
> - [[Google GenAI Transcription|Google GenAI Transcription API]]
>
> - [[Quixotic AI Jinfer (Community) Transcription|Quixotic AI Transcriptions (local, in-JVM)]]

## 通用接口（Common Interface）

所有转写提供方都实现以下共享接口：

> [!quote]- 英文原文
> All transcription providers implement the following shared interface:

### TranscriptionModel（TranscriptionModel）

`TranscriptionModel` 接口提供了将音频转换为文本的方法：

> [!quote]- 英文原文
> The `TranscriptionModel` interface provides methods for converting audio to text:

```java
public interface TranscriptionModel
        extends Model<AudioTranscriptionPrompt, AudioTranscriptionResponse>, StreamingTranscriptionModel {

    /**
     * Transcribes the audio from the given prompt.
     */
    AudioTranscriptionResponse call(AudioTranscriptionPrompt transcriptionPrompt);

    /**
     * A convenience method for transcribing an audio resource.
     */
    default String transcribe(Resource resource) {
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(resource);
        return this.call(prompt).getResult().getOutput();
    }

    /**
     * A convenience method for transcribing an audio resource with options.
     */
    default String transcribe(Resource resource, AudioTranscriptionOptions options) {
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(resource, options);
        return this.call(prompt).getResult().getOutput();
    }
}
```

### StreamingTranscriptionModel（StreamingTranscriptionModel）

`TranscriptionModel` 扩展了 `StreamingTranscriptionModel`，后者以 `Flux` 形式返回转写结果：

> [!quote]- 英文原文
> `TranscriptionModel` extends `StreamingTranscriptionModel`, which returns the transcription as a `Flux`:

```java
Flux<String> text = transcriptionModel.streamTranscribe(new FileSystemResource("/path/to/audio.mp3"));
```

`stream(AudioTranscriptionPrompt)` 返回的是 `AudioTranscriptionResponse` 数据块，而不是文本。OpenAI 转写模型会在转写的同时流式输出文本。Google GenAI 转写模型会把整个转写结果作为单个元素返回。不支持流式的模型会抛出 `UnsupportedOperationException`。

> [!quote]- 英文原文
> `stream(AudioTranscriptionPrompt)` returns `AudioTranscriptionResponse` chunks instead of text. The OpenAI transcription model streams the text while it is transcribed. The Google GenAI transcription model returns the whole transcription as a single element. A model that does not support streaming fails with an `UnsupportedOperationException`.

### AudioTranscriptionPrompt（AudioTranscriptionPrompt）

`AudioTranscriptionPrompt` 类封装输入音频和选项：

> [!quote]- 英文原文
> The `AudioTranscriptionPrompt` class encapsulates the input audio and options:

```java
Resource audioFile = new FileSystemResource("/path/to/audio.mp3");
AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(
    audioFile,
    options
);
```

### AudioTranscriptionResponse（AudioTranscriptionResponse）

`AudioTranscriptionResponse` 类包含转写后的文本和元数据：

> [!quote]- 英文原文
> The `AudioTranscriptionResponse` class contains the transcribed text and metadata:

```java
AudioTranscriptionResponse response = model.call(prompt);
String transcribedText = response.getResult().getOutput();
AudioTranscriptionResponseMetadata metadata = response.getMetadata();
```

## 编写与提供方无关的代码（Writing Provider-Agnostic Code）

共享转写接口的关键优势之一，是能够编写无需修改即可适用于任何转写提供方的代码。实际使用的提供方（例如 OpenAI）由你的 Spring Boot 配置决定，因此你无需更改应用代码即可切换提供方。

> [!quote]- 英文原文
> One of the key benefits of the shared transcription interface is the ability to write code that works with any transcription provider without modification. The actual provider (OpenAI for example) is determined by your Spring Boot configuration, allowing you to switch providers without changing application code.

### 基本服务示例（Basic Service Example）

共享接口让你可以编写适用于任何转写提供方的代码：

> [!quote]- 英文原文
> The shared interface allows you to write code that works with any transcription provider:

```java
@Service
public class TranscriptionService {

    private final TranscriptionModel transcriptionModel;

    public TranscriptionService(TranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    public String transcribeAudio(Resource audioFile) {
        return transcriptionModel.transcribe(audioFile);
    }

    public String transcribeWithOptions(Resource audioFile, AudioTranscriptionOptions options) {
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(audioFile, options);
        AudioTranscriptionResponse response = transcriptionModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

该服务可以与 OpenAI 或任何其他转写提供方无缝协作，具体实现由你的 Spring Boot 配置决定。

> [!quote]- 英文原文
> This service works seamlessly with OpenAI or any other transcription provider, with the actual implementation determined by your Spring Boot configuration.

## 提供方特有的功能（Provider-Specific Features）

共享接口提供了可移植性，同时每个提供方也通过提供方特有的选项类（例如 `OpenAiAudioTranscriptionOptions`）提供各自特有的功能。这些类实现了 `AudioTranscriptionOptions` 接口，同时增加了提供方特有的能力。

> [!quote]- 英文原文
> While the shared interface provides portability, each provider also offers specific features through provider-specific options classes (e.g., `OpenAiAudioTranscriptionOptions`). These classes implement the `AudioTranscriptionOptions` interface while adding provider-specific capabilities.

有关提供方特有功能的详细信息，请参阅各个提供方的文档页面。

> [!quote]- 英文原文
> For detailed information about provider-specific features, see the individual provider documentation pages.

**来源**：[Transcription API](https://docs.spring.io/spring-ai/reference/models/audio/transcription.html) · Spring AI 2.1.1 · 译于 2026-12-20
