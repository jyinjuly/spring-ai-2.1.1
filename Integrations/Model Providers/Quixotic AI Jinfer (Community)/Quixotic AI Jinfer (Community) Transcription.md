---
title: 转写
source: https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/transcription.html
source_title: Quixotic AI Transcriptions
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 转写（Quixotic AI Transcriptions）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) 是来自 [Quixotic AI](https://qxotic.ai) 项目的一款纯 JVM 推理引擎。`JinferTranscriptionModel` 实现了 Spring AI 的 `TranscriptionModel` 接口。它使用你应用 JVM 内的 GGUF 模型在本地转写语音，无需 API 密钥或外部服务。在 CPU 上，它的转写速度快于实时。

> [!quote]- 英文原文
> [jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) is a pure-JVM inference engine from the [Quixotic AI](https://qxotic.ai) project. `JinferTranscriptionModel` implements Spring AI’s `TranscriptionModel`. It transcribes speech locally from a GGUF model inside your application’s JVM, without an API key or external service. On a CPU, it transcribes faster than real time.

> [!note] 说明
> jinfer 的 Spring AI 集成是由 Quixotic AI 项目维护的外部模块，并不属于 Spring AI 仓库。其制品以 `com.qxotic` group 发布到 Maven Central。

> [!quote]- 英文原文
> The jinfer Spring AI integration is an external module maintained by the Quixotic AI project, not part of the Spring AI repository.
> Its artifacts are published to Maven Central under the `com.qxotic` group.

## 先决条件（Prerequisites）

- 与 [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI 聊天]] 具有相同的 Java 25、JVM 标志和 Spring Boot 要求。

- classpath 中要有一种转写模型系列。[NVIDIA Parakeet](https://huggingface.co/nvidia/parakeet-tdt-0.6b-v3) 模型由 `jinfer-parakeet` 提供。

> [!quote]- 英文原文
> - The same Java 25, JVM flags and Spring Boot requirements as [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI Chat]].
>
> - A transcription model family on the classpath. [NVIDIA Parakeet](https://huggingface.co/nvidia/parakeet-tdt-0.6b-v3) models are provided by `jinfer-parakeet`.

受支持的检查点是 `parakeet-tdt-0.6b-v3`（多语言，无需语言选项），以及仅支持英语的 `parakeet-tdt-0.6b-v2`、`parakeet-tdt-1.1b`、`parakeet-tdt_ctc-1.1b` 和 `parakeet-tdt_ctc-110m`。它们的 GGUF 文件位于 [mudler/parakeet-cpp-gguf](https://huggingface.co/mudler/parakeet-cpp-gguf) 仓库，提供 `Q4_K`、`Q5_K`、`Q6_K`、`Q8_0` 和 `F16` 版本。该仓库包含多个检查点，因此请按文件名引用，例如 `mudler/parakeet-cpp-gguf/tdt-0.6b-v3-q8_0.gguf`。

> [!quote]- 英文原文
> The supported checkpoints are `parakeet-tdt-0.6b-v3`, which is multilingual and needs no language option, and the English-only `parakeet-tdt-0.6b-v2`, `parakeet-tdt-1.1b`, `parakeet-tdt_ctc-1.1b` and `parakeet-tdt_ctc-110m`. Their GGUF files are in the [mudler/parakeet-cpp-gguf](https://huggingface.co/mudler/parakeet-cpp-gguf) repository, in `Q4_K`, `Q5_K`, `Q6_K`, `Q8_0` and `F16`. That repository holds several checkpoints, so reference the file by name, for example `mudler/parakeet-cpp-gguf/tdt-0.6b-v3-q8_0.gguf`.

## 自动配置（Auto-configuration）

添加 jinfer 的 Spring Boot starter 和 Parakeet 模型系列。请按 [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI 聊天]] 中所示导入两个 BOM。

> [!quote]- 英文原文
> Add the jinfer Spring Boot starter and the Parakeet model family. Import both BOMs as shown in [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI Chat]].

**Maven**

```xml
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-spring-ai-spring-boot-starter</artifactId>
</dependency>
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-parakeet</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'com.qxotic:jinfer-spring-ai-spring-boot-starter'
    implementation 'com.qxotic:jinfer-parakeet'
}
```

### 转写属性（Transcription Properties）

当设置了 `spring.ai.jinfer.transcription.model` 时会创建 `JinferTranscriptionModel` bean。当 `spring.ai.model.audio.transcription` 选择了其他提供方，或设为 `none` 时，则不会创建。Spring AI 的其他转写提供方也默认启用，因此若要仅使用 jinfer，请设置 `spring.ai.model.audio.transcription=jinfer`。

> [!quote]- 英文原文
> The `JinferTranscriptionModel` bean is created when `spring.ai.jinfer.transcription.model` is set. It is not created when `spring.ai.model.audio.transcription` selects another provider, or `none`. Spring AI’s other transcription providers are also enabled by default, so set `spring.ai.model.audio.transcription=jinfer` to use only jinfer.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.jinfer.transcription.model` | 本地 GGUF 路径，或用于转写模型的[[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）\|模型引用]]。设置该属性即会创建 bean。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.jinfer.transcription.model` | A local GGUF path or a [[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）\|Model References]] for a transcription model. Setting it creates the bean. | - |

```yaml
spring:
  ai:
    jinfer:
      transcription:
        model: mudler/parakeet-cpp-gguf/tdt-0.6b-v3-q8_0.gguf
```

## 运行时选项（Runtime Options）

`JinferTranscriptionModel` 没有可调选项。按请求传入的 `model` 选项会被拒绝并抛出 `UnsupportedOperationException`，因为每个实例都绑定到它加载的 GGUF 文件。

> [!quote]- 英文原文
> `JinferTranscriptionModel` has no tunable options. A per-request `model` option is rejected with an `UnsupportedOperationException`, because each instance is bound to the GGUF file it loaded.

## 音频输入（Audio Input）

传给模型的 `Resource` 会在本地解码为 16 kHz 单声道音频。当 `PATH` 上有 `ffmpeg` 时，jinfer 使用它进行解码，可读取 MP3、M4A、OGG 以及大多数其他格式。没有 `ffmpeg` 时，JVM 使用 `javax.sound`，它只能读取 WAV、AIFF 和 AU，并会拒绝其他格式。要始终使用同一种解码器，请设置 `-Djinfer.audioDecoder=ffmpeg` 或 `-Djinfer.audioDecoder=javasound`。音频默认限制为 60 分钟。可通过 `-Djinfer.codecs.maxAudioMinutes` 更改该上限，取值范围为 1 到 559。

> [!quote]- 英文原文
> The `Resource` passed to the model is decoded locally to 16 kHz mono audio. jinfer decodes with `ffmpeg` when it is on the `PATH`, which reads MP3, M4A, OGG and most other formats. Without `ffmpeg`, a JVM uses `javax.sound`, which reads only WAV, AIFF and AU, and rejects other formats. To always use one decoder, set `-Djinfer.audioDecoder=ffmpeg` or `-Djinfer.audioDecoder=javasound`. Audio is limited to 60 minutes by default. Change the limit with `-Djinfer.codecs.maxAudioMinutes`, from 1 to 559.

```java
String text = transcriptionModel.transcribe(new FileSystemResource("speech.wav"));
```

## 词级时间信息与置信度（Word Timings and Confidences）

可移植的 `call` 方法只返回文本。`JinferTranscriptionModel` 还提供类型化的 `transcribe(Path)` 和 `transcribe(byte[])` 方法，以及用于已经解码为 jinfer 自身 `com.qxotic.jinfer.media.Media.Audio` 类型（16 kHz 单声道）的音频的 `transcribe(Media.Audio)` 方法。它们返回 jinfer 完整的 `Transcription`，其中包含每个 token 的时间跨度和置信度，并可通过 `words()` 将 token 分组成词。

> [!quote]- 英文原文
> The portable `call` method returns only the text. `JinferTranscriptionModel` also offers typed `transcribe(Path)` and `transcribe(byte[])` methods, plus `transcribe(Media.Audio)` for audio already decoded into jinfer’s own `com.qxotic.jinfer.media.Media.Audio` type (16 kHz mono). They return jinfer’s full `Transcription`, which includes per-token time spans and confidences, and can group the tokens into words with `words()`.

```java
Transcription transcription = jinferTranscriptionModel.transcribe(Path.of("speech.wav"));
System.out.println(transcription.text());
```

## 可观测性（Observability）

`JinferTranscriptionModel` 使用 `jinfer` 提供方名称记录 Spring AI 标准的转写模型观测信息。自动配置使用应用的 `ObservationRegistry` 以及可选的 `TranscriptionModelObservationConvention` bean。请参阅[[Observability#转录模型（Transcription Model）|转写模型可观测性]]。

> [!quote]- 英文原文
> `JinferTranscriptionModel` records Spring AI’s standard transcription model observations, using the `jinfer` provider name. The auto-configuration uses the application’s `ObservationRegistry` and an optional `TranscriptionModelObservationConvention` bean. See [[Observability#转录模型（Transcription Model）|Transcription Model observability]].

## 并发与资源（Concurrency and Resources）

`JinferTranscriptionModel` 是线程安全的。并发请求使用相互独立的状态，可以并行运行。

> [!quote]- 英文原文
> `JinferTranscriptionModel` is thread-safe. Concurrent requests use independent states and can run in parallel.

`close()` 会阻塞，直到正在进行的转写全部完成，然后释放模型权重。

> [!quote]- 英文原文
> `close()` blocks until in-flight transcriptions have finished, then frees the model weights.

## 手动配置（Manual Configuration）

依赖 `com.qxotic:jinfer-spring-ai` 和 `com.qxotic:jinfer-parakeet`，然后构建模型：

> [!quote]- 英文原文
> Depend on `com.qxotic:jinfer-spring-ai` and `com.qxotic:jinfer-parakeet`, then build the model:

```java
try (var transcriber = JinferTranscriptionModel.builder()
        .model("mudler/parakeet-cpp-gguf/tdt-0.6b-v3-q8_0.gguf")   // or .modelPath(Path.of("parakeet.gguf"))
        .build()) {

    System.out.println(transcriber.transcribe(new FileSystemResource("speech.wav")));
}
```

## 相关页面（Related Pages）

- [[Quixotic AI Jinfer (Community) Chat|Quixotic AI 聊天]]

- [[Quixotic AI Jinfer (Community) Text to Speech|Quixotic AI 文本转语音]]

- [[Audio Models Transcription|转写 API]]

> [!quote]- 英文原文
> - [[Quixotic AI Jinfer (Community) Chat|Quixotic AI Chat]]
>
> - [[Quixotic AI Jinfer (Community) Text to Speech|Quixotic AI Text-to-Speech]]
>
> - [[Audio Models Transcription|Transcription API]]

**来源**：[Quixotic AI Transcriptions](https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/transcription.html) · Spring AI 2.1.1 · 译于 2026-12-20
