---
title: 文本转语音（TTS）
source: https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/speech.html
source_title: Quixotic AI Text-to-Speech (TTS)
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 文本转语音（Quixotic AI Text-to-Speech (TTS)）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) 是来自 [Quixotic AI](https://qxotic.ai) 项目的一款纯 JVM 推理引擎。`JinferSpeechModel` 实现了 Spring AI 的 `TextToSpeechModel` 和 `StreamingTextToSpeechModel` 接口。它使用你应用 JVM 内的 GGUF 模型在本地合成语音，无需 API 密钥或外部服务。

> [!quote]- 英文原文
> [jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) is a pure-JVM inference engine from the [Quixotic AI](https://qxotic.ai) project. `JinferSpeechModel` implements Spring AI’s `TextToSpeechModel` and `StreamingTextToSpeechModel` interfaces. It synthesizes speech locally from a GGUF model inside your application’s JVM, without an API key or external service.

> [!note] 说明
> jinfer 的 Spring AI 集成是由 Quixotic AI 项目维护的外部模块，并不属于 Spring AI 仓库。其制品以 `com.qxotic` group 发布到 Maven Central。

> [!quote]- 英文原文
> The jinfer Spring AI integration is an external module maintained by the Quixotic AI project, not part of the Spring AI repository.
> Its artifacts are published to Maven Central under the `com.qxotic` group.

## 先决条件（Prerequisites）

- 与 [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI 聊天]] 具有相同的 Java 25、JVM 标志和 Spring Boot 要求。

- classpath 中要有一种语音模型系列：

  | 模型 | 制品 | 配套文件 |
  | --- | --- | --- |
  | [Inflect](https://huggingface.co/remixerdec/Inflect-Nano-v2-GGUF)（Nano、Micro） | `jinfer-inflect2` | `lexicon`（推荐）：仓库中的 `lexicon.bin` 发音词典。若没有它，jinfer 会使用 GGUF 文件旁边或 classpath 上的 `lexicon.bin`，否则使用 `PATH` 上的 `espeak-ng`。 |
  | [Kokoro](https://huggingface.co/simonfxr/kokoro.cpp-GGUF) | `jinfer-kokoro` | `voice`，即语音文件。还需要 `PATH` 上的 `espeak-ng`。 |

> [!quote]- 英文原文
> - The same Java 25, JVM flags and Spring Boot requirements as [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI Chat]].
>
> - A speech model family on the classpath:
>
>   | Model | Artifact | Companions |
>   | --- | --- | --- |
>   | [Inflect](https://huggingface.co/remixerdec/Inflect-Nano-v2-GGUF) (Nano, Micro) | `jinfer-inflect2` | `lexicon` (recommended): the repository’s `lexicon.bin` pronunciation lexicon. Without it, jinfer uses a `lexicon.bin` next to the GGUF file or on the classpath, or else `espeak-ng` on the `PATH`. |
>   | [Kokoro](https://huggingface.co/simonfxr/kokoro.cpp-GGUF) | `jinfer-kokoro` | `voice`, a voice file. Also requires `espeak-ng` on the `PATH`. |

## 自动配置（Auto-configuration）

添加 jinfer 的 Spring Boot starter 和一种语音模型系列。请按 [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI 聊天]] 中所示导入两个 BOM。

> [!quote]- 英文原文
> Add the jinfer Spring Boot starter and a speech model family. Import both BOMs as shown in [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI Chat]].

**Maven**

```xml
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-spring-ai-spring-boot-starter</artifactId>
</dependency>
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-inflect2</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'com.qxotic:jinfer-spring-ai-spring-boot-starter'
    implementation 'com.qxotic:jinfer-inflect2'
}
```

### 语音属性（Speech Properties）

当设置了 `spring.ai.jinfer.speech.model` 时会创建 `JinferSpeechModel` bean。当 `spring.ai.model.audio.speech` 选择了其他提供方，或设为 `none` 时，则不会创建。Spring AI 的其他语音提供方也默认启用，因此若要仅使用 jinfer，请设置 `spring.ai.model.audio.speech=jinfer`。

> [!quote]- 英文原文
> The `JinferSpeechModel` bean is created when `spring.ai.jinfer.speech.model` is set. It is not created when `spring.ai.model.audio.speech` selects another provider, or `none`. Spring AI’s other speech providers are also enabled by default, so set `spring.ai.model.audio.speech=jinfer` to use only jinfer.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.jinfer.speech.model` | 本地 GGUF 路径，或用于语音模型的[[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）\|模型引用]]。设置该属性即会创建 bean。 | - |
| `spring.ai.jinfer.speech.companions.<capability>` | 模型的辅助文件，以路径或模型引用的形式给出：Inflect 使用 `lexicon`，Kokoro 使用 `voice`。 | - |
| `spring.ai.jinfer.speech.speed` | 对未指定语速的请求所使用的语速，取值范围从 `0.5` 到 `2.0`，其中 `1.0` 是模型的自然语速。未设置时，使用模型自身的语速。 | - |
| `spring.ai.jinfer.speech.max-input-chars` | 在合成开始前，若输入文本的 UTF-16 代码单元数（`String.length()`）超过此值，则以 `IllegalArgumentException` 拒绝该输入。合成开销会随输入长度增长，因此没有上限时，单个请求就可能占满 CPU。`0` 表示采用 OpenAI 的 4096 字符限制。 | `0` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.jinfer.speech.model` | A local GGUF path or a [[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）\|Model References]] for a speech model. Setting it creates the bean. | - |
> | `spring.ai.jinfer.speech.companions.<capability>` | An auxiliary file for the model, given as a path or a model reference: `lexicon` for Inflect, `voice` for Kokoro. | - |
> | `spring.ai.jinfer.speech.speed` | The speaking rate for requests that set none, from `0.5` to `2.0`, where `1.0` is the model’s natural rate. When unset, the model’s own pace is used. | - |
> | `spring.ai.jinfer.speech.max-input-chars` | Rejects, with an `IllegalArgumentException`, input text longer than this many UTF-16 code units (`String.length()`) before synthesis starts. Synthesis cost grows with the input length, so an unbounded limit would let one request tie up the CPU. `0` applies OpenAI’s 4096-character limit. | `0` |

```yaml
spring:
  ai:
    jinfer:
      speech:
        model: remixerdec/Inflect-Nano-v2-GGUF/inflect_nano_v2_q8_0.gguf
        companions:
          lexicon: remixerdec/Inflect-Nano-v2-GGUF/lexicon.bin
```

## 运行时选项（Runtime Options）

请求使用可移植的 `TextToSpeechOptions`。在这些选项中，`JinferSpeechModel` 只支持 `speed`，取值范围为 `0.5` 到 `2.0`。超出该范围的值会使请求失败并抛出 `IllegalArgumentException`，而不是被截断到该范围内。

> [!quote]- 英文原文
> Requests use the portable `TextToSpeechOptions`. Of those options, `JinferSpeechModel` supports only `speed`, from `0.5` to `2.0`. A value outside that range fails the request with an `IllegalArgumentException`, rather than being clamped.

`voice`、`model` 和 `format` 选项会被拒绝并抛出 `UnsupportedOperationException`，而不是被静默忽略：

- 语音由所加载的模型固定。要使用其他语音，请加载另一个模型或语音配套文件。

- 每个实例都绑定到它所加载的 GGUF 文件。

- 输出格式是固定的：`call` 返回 WAV，`stream` 返回原始 PCM16。

> [!quote]- 英文原文
> The `voice`, `model` and `format` options are rejected with an `UnsupportedOperationException`, rather than being silently ignored:
>
> - The voice is fixed by the loaded model. To use another voice, load a different model or voice companion.
>
> - Each instance is bound to the GGUF file it loaded.
>
> - The output format is fixed: `call` returns WAV, and `stream` returns raw PCM16.

```java
TextToSpeechResponse response = textToSpeechModel.call(new TextToSpeechPrompt(
    "Hello from local Java inference.",
    TextToSpeechOptions.builder().speed(1.1).build()));
```

## 输出格式（Output Format）

- `call` 返回完整的 WAV 文件。

- `stream` 依次发出无文件头的小端 PCM16 音频数据块。数据块按顺序发出，可能包含静音，并且不一定与句子对齐。取消订阅会停止合成。

> [!quote]- 英文原文
> - `call` returns a complete WAV file.
>
> - `stream` emits successive chunks of headerless, little-endian PCM16 audio. Chunks are emitted in order, can contain silence, and do not necessarily line up with sentences. Cancelling the subscription stops the synthesis.

每个响应都会以整数元数据的形式，在 `JinferSpeechModel.SAMPLE_RATE`（Hz）和 `JinferSpeechModel.CHANNELS` 键下携带播放参数。

> [!quote]- 英文原文
> Every response carries the playback parameters as integer metadata under the `JinferSpeechModel.SAMPLE_RATE` (Hz) and `JinferSpeechModel.CHANNELS` keys.

```java
byte[] wav = textToSpeechModel.call("Hello from local Java inference.");
Files.write(Path.of("hello.wav"), wav);

textToSpeechModel.stream(new TextToSpeechPrompt("Hello again."))
    .doOnNext(response -> System.out.printf("%d PCM bytes at %s Hz%n",
        response.getResult().getOutput().length,
        response.getMetadata().get(JinferSpeechModel.SAMPLE_RATE)))
    .blockLast();
```

在 WebFlux 应用中，从处理器返回 `Flux`。只在命令式边界处阻塞，例如上面的独立示例，绝不要在事件循环线程上阻塞。

> [!quote]- 英文原文
> In a WebFlux application, return the `Flux` from the handler. Only block at an imperative boundary, such as the standalone example above, and never on an event-loop thread.

## 可观测性（Observability）

`JinferSpeechModel` 使用 `jinfer` 提供方名称记录 Spring AI 标准的文本转语音模型观测信息。自动配置使用应用的 `ObservationRegistry` 以及可选的 `TextToSpeechModelObservationConvention` bean。请参阅[[Observability#文本转语音模型（Text-to-Speech Model）|文本转语音模型可观测性]]。

> [!quote]- 英文原文
> `JinferSpeechModel` records Spring AI’s standard text-to-speech model observations, using the `jinfer` provider name. The auto-configuration uses the application’s `ObservationRegistry` and an optional `TextToSpeechModelObservationConvention` bean. See [[Observability#文本转语音模型（Text-to-Speech Model）|Text-to-Speech Model observability]].

## 并发与资源（Concurrency and Resources）

`JinferSpeechModel` 是线程安全的。并发请求使用相互独立的合成状态，可以并行运行。

> [!quote]- 英文原文
> `JinferSpeechModel` is thread-safe. Concurrent requests use independent synthesis states and can run in parallel.

`close()` 会阻塞，直到正在进行的合成全部完成，然后释放模型权重。

> [!quote]- 英文原文
> `close()` blocks until in-flight syntheses have finished, then frees the model weights.

## 手动配置（Manual Configuration）

依赖 `com.qxotic:jinfer-spring-ai` 和一种语音模型系列，然后构建模型：

> [!quote]- 英文原文
> Depend on `com.qxotic:jinfer-spring-ai` and a speech model family, then build the model:

```java
try (var speech = JinferSpeechModel.builder()
        .model("remixerdec/Inflect-Nano-v2-GGUF/inflect_nano_v2_q8_0.gguf")
        .companion("lexicon", "remixerdec/Inflect-Nano-v2-GGUF/lexicon.bin")
        .build()) {

    Files.write(Path.of("hello.wav"), speech.call("Hello from local Java inference."));
}
```

Kokoro 以同样的方式把语音作为配套文件传入：

> [!quote]- 英文原文
> Kokoro takes its voice as a companion in the same way:

```java
try (var speech = JinferSpeechModel.builder()
        .model("simonfxr/kokoro.cpp-GGUF:Q8_0")
        .companion("voice", "simonfxr/kokoro.cpp-GGUF/voices/kokoro-voice-af_heart.gguf")
        .build()) {

    Files.write(Path.of("kokoro.wav"), speech.call("Hello from Kokoro."));
}
```

## 相关页面（Related Pages）

- [[Quixotic AI Jinfer (Community) Chat|Quixotic AI 聊天]]

- [[Quixotic AI Jinfer (Community) Transcription|Quixotic AI 转写]]

- [[Audio Models Text to Speech|文本转语音（TTS）API]]

> [!quote]- 英文原文
> - [[Quixotic AI Jinfer (Community) Chat|Quixotic AI Chat]]
>
> - [[Quixotic AI Jinfer (Community) Transcription|Quixotic AI Transcriptions]]
>
> - [[Audio Models Text to Speech|Text-To-Speech (TTS) API]]

**来源**：[Quixotic AI Text-to-Speech (TTS)](https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/speech.html) · Spring AI 2.1.1 · 译于 2026-12-20
