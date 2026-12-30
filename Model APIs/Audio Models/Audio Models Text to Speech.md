---
title: 文本转语音（TTS）API
source: https://docs.spring.io/spring-ai/reference/models/audio/speech.html
source_title: Text-To-Speech (TTS) API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 文本转语音（TTS）API（Text-To-Speech (TTS) API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过 `TextToSpeechModel` 和 `StreamingTextToSpeechModel` 接口，为文本转语音（Text-To-Speech，TTS）提供了统一的 API。这让你可以编写能在不同 TTS 提供方之间通用的可移植代码。

> [!quote]- 英文原文
> Spring AI provides a unified API for Text-To-Speech (TTS) through the `TextToSpeechModel` and `StreamingTextToSpeechModel` interfaces. This allows you to write portable code that works across different TTS providers.

## 支持的提供方（Supported Providers）

- [[OpenAI Text to Speech|OpenAI 的语音 API]]

- [[ElevenLabs|Eleven Labs 文本转语音 API]]

- [[Google GenAI Text to Speech|Google GenAI 文本转语音 API]]

- [[Quixotic AI Jinfer (Community) Text to Speech|Quixotic AI 文本转语音（本地、JVM 内）]]

> [!quote]- 英文原文
> - [[OpenAI Text to Speech|OpenAI’s Speech API]]
>
> - [[ElevenLabs|Eleven Labs Text-To-Speech API]]
>
> - [[Google GenAI Text to Speech|Google GenAI Text-To-Speech API]]
>
> - [[Quixotic AI Jinfer (Community) Text to Speech|Quixotic AI Text-To-Speech (local, in-JVM)]]

## 通用接口（Common Interface）

所有 TTS 提供方都实现了以下共享接口：

> [!quote]- 英文原文
> All TTS providers implement the following shared interfaces:

### TextToSpeechModel（TextToSpeechModel）

`TextToSpeechModel` 接口提供了将文本转换为语音的方法：

> [!quote]- 英文原文
> The `TextToSpeechModel` interface provides methods for converting text to speech:

```java
public interface TextToSpeechModel extends Model<TextToSpeechPrompt, TextToSpeechResponse>, StreamingTextToSpeechModel {

    /**
     * Converts text to speech with default options.
     */
    default byte[] call(String text) {
        // Default implementation
    }

    /**
     * Converts text to speech with custom options.
     */
    TextToSpeechResponse call(TextToSpeechPrompt prompt);

    /**
     * Returns the default options for this model.
     */
    default TextToSpeechOptions getOptions() {
        // Default implementation
    }
}
```

### StreamingTextToSpeechModel（StreamingTextToSpeechModel）

`StreamingTextToSpeechModel` 接口提供了实时流式传输音频的方法：

> [!quote]- 英文原文
> The `StreamingTextToSpeechModel` interface provides methods for streaming audio in real-time:

```java
@FunctionalInterface
public interface StreamingTextToSpeechModel extends StreamingModel<TextToSpeechPrompt, TextToSpeechResponse> {

    /**
     * Streams text-to-speech responses with metadata.
     */
    Flux<TextToSpeechResponse> stream(TextToSpeechPrompt prompt);

    /**
     * Streams audio bytes for the given text.
     */
    default Flux<byte[]> stream(String text) {
        // Default implementation
    }
}
```

### TextToSpeechPrompt（TextToSpeechPrompt）

`TextToSpeechPrompt` 类封装了输入文本和选项：

> [!quote]- 英文原文
> The `TextToSpeechPrompt` class encapsulates the input text and options:

```java
TextToSpeechPrompt prompt = new TextToSpeechPrompt(
    "Hello, this is a text-to-speech example.",
    options
);
```

### TextToSpeechResponse（TextToSpeechResponse）

`TextToSpeechResponse` 类包含生成的音频和元数据：

> [!quote]- 英文原文
> The `TextToSpeechResponse` class contains the generated audio and metadata:

```java
TextToSpeechResponse response = model.call(prompt);
byte[] audioBytes = response.getResult().getOutput();
TextToSpeechResponseMetadata metadata = response.getMetadata();
```

## 编写与提供方无关的代码（Writing Provider-Agnostic Code）

共享 TTS 接口的关键优势之一，是能够编写无需修改即可与任何 TTS 提供方协同工作的代码。实际的提供方（OpenAI、ElevenLabs 等）由你的 Spring Boot 配置决定，因此你无需更改应用代码即可切换提供方。

> [!quote]- 英文原文
> One of the key benefits of the shared TTS interfaces is the ability to write code that works with any TTS provider without modification. The actual provider (OpenAI, ElevenLabs, etc.) is determined by your Spring Boot configuration, allowing you to switch providers without changing application code.

### 基本服务示例（Basic Service Example）

共享接口让你可以编写适用于任何 TTS 提供方的代码：

> [!quote]- 英文原文
> The shared interfaces allow you to write code that works with any TTS provider:

```java
@Service
public class NarrationService {

    private final TextToSpeechModel textToSpeechModel;

    public NarrationService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    public byte[] narrate(String text) {
        // Works with any TTS provider
        return textToSpeechModel.call(text);
    }

    public byte[] narrateWithOptions(String text, TextToSpeechOptions options) {
        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);
        TextToSpeechResponse response = textToSpeechModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

无论使用 OpenAI、ElevenLabs 还是任何其他 TTS 提供方，此服务都能无缝工作，具体实现由你的 Spring Boot 配置决定。

> [!quote]- 英文原文
> This service works seamlessly with OpenAI, ElevenLabs, or any other TTS provider, with the actual implementation determined by your Spring Boot configuration.

### 高级示例：多提供方支持（Advanced Example: Multi-Provider Support）

你可以构建同时支持多个 TTS 提供方的应用：

> [!quote]- 英文原文
> You can build applications that support multiple TTS providers simultaneously:

```java
@Service
public class MultiProviderNarrationService {

    private final Map<String, TextToSpeechModel> providers;

    public MultiProviderNarrationService(List<TextToSpeechModel> models) {
        // Spring will inject all available TextToSpeechModel beans
        this.providers = models.stream()
            .collect(Collectors.toMap(
                model -> model.getClass().getSimpleName(),
                model -> model
            ));
    }

    public byte[] narrateWithProvider(String text, String providerName) {
        TextToSpeechModel model = providers.get(providerName);
        if (model == null) {
            throw new IllegalArgumentException("Unknown provider: " + providerName);
        }
        return model.call(text);
    }

    public Set<String> getAvailableProviders() {
        return providers.keySet();
    }
}
```

### 流式音频示例（Streaming Audio Example）

共享接口同样支持实时音频生成的流式传输：

> [!quote]- 英文原文
> The shared interfaces also support streaming for real-time audio generation:

```java
@Service
public class StreamingNarrationService {

    private final TextToSpeechModel textToSpeechModel;

    public StreamingNarrationService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    public Flux<byte[]> streamNarration(String text) {
        // TextToSpeechModel extends StreamingTextToSpeechModel
        return textToSpeechModel.stream(text);
    }

    public Flux<TextToSpeechResponse> streamWithMetadata(String text, TextToSpeechOptions options) {
        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);
        return textToSpeechModel.stream(prompt);
    }
}
```

### REST 控制器示例（REST Controller Example）

使用与提供方无关的 TTS 构建 REST API：

> [!quote]- 英文原文
> Building a REST API with provider-agnostic TTS:

```java
@RestController
@RequestMapping("/api/tts")
public class TextToSpeechController {

    private final TextToSpeechModel textToSpeechModel;

    public TextToSpeechController(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    @PostMapping(value = "/synthesize", produces = "audio/mpeg")
    public ResponseEntity<byte[]> synthesize(@RequestBody SynthesisRequest request) {
        byte[] audio = textToSpeechModel.call(request.text());
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("audio/mpeg"))
            .header("Content-Disposition", "attachment; filename=\"speech.mp3\"")
            .body(audio);
    }

    @GetMapping(value = "/stream", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public Flux<byte[]> streamSynthesis(@RequestParam String text) {
        return textToSpeechModel.stream(text);
    }

    record SynthesisRequest(String text) {}
}
```

### 以阻塞式 `InputStream` 消费流（Consuming the Stream as a Blocking InputStream）

有些 API 只接受 `java.io.InputStream`，而不是响应式的 `Flux`。音频播放库，或者使用阻塞 I/O 逐步写入磁盘的代码，都是典型的例子。把 `Flux<byte[]>` 桥接为 `InputStream` 很直接，但值得精确说明这种桥接究竟能保证什么。

> [!quote]- 英文原文
> Some APIs only accept a `java.io.InputStream` rather than a reactive `Flux`. An audio-playback library or code that writes incrementally to disk with blocking I/O are typical examples. Bridging a `Flux<byte[]>` into an `InputStream` is straightforward, but it is worth being precise about what such a bridge actually guarantees.

一个行为良好的桥接应该一次只向 `Flux` 请求一个数据块，因此它在 `InputStream` 消费方已读取的内容之外，最多只缓冲一个已经收到但尚未读取的数据块。当 `InputStream` 在到达流结尾之前被关闭时，它还应取消底层订阅；这样，提前停止的消费方（例如中止播放）就能立即释放提供方连接，而不是让连接一直运行到响应原本应当完成的时候。基于 `Flux#toIterable()` 构建的桥接无法提供第二项保证，因为其迭代器没有暴露取消订阅的方式。通过 `reactor.core.publisher.BaseSubscriber` 进行桥接则能同时提供这两项保证：在 `hookOnNext` 中一次请求一个元素，并在 `close()` 中通过 `Subscriber.dispose()` 取消订阅。

> [!quote]- 英文原文
> A well-behaved bridge should request one chunk at a time from the `Flux`, so it never buffers more than a single already-received chunk ahead of what the `InputStream` consumer has read. It should also cancel the underlying subscription when the `InputStream` is closed before reaching end-of-stream, so a consumer that stops early, for example aborting playback, releases the provider connection immediately instead of leaving it running until the response would otherwise have completed. A bridge built on `Flux#toIterable()` cannot offer that second property, since its iterator exposes no way to cancel the subscription. Bridging through a `reactor.core.publisher.BaseSubscriber` gives you both properties: request one element at a time from `hookOnNext`, and cancel from `close()` via `Subscriber.dispose()`.

暂停 `InputStream` 消费方确实会向客户端使用 HTTP/2 的提供方（例如 OpenAI）传播真实的背压。底层传输 OkHttp 只有在应用代码实际读取缓冲的字节后，才会发送告知服务器继续发送更多数据的 `WINDOW_UPDATE` 帧，因此停滞的消费方最终会阻止服务器在该连接上继续发送数据。这种效果是真实存在的，但粒度较粗：要等到积攒了整整一个 HTTP/2 流量控制窗口的未读数据后才会生效，这通常是几十千字节，而不是一个未读数据块之后。而且它只保证传输层停止发送；至于某个提供方的后端在发送缓冲区填满后是否会真正放慢音频生成，而不是继续在服务端缓冲，这取决于具体的提供方，不是客户端桥接能够控制或验证的。

> [!quote]- 英文原文
> Pausing the `InputStream` consumer does propagate real backpressure to providers whose client uses HTTP/2, such as OpenAI’s. The underlying transport, OkHttp, only sends the `WINDOW_UPDATE` frame that tells the server to send more data once application code actually reads the buffered bytes, so a stalled consumer eventually stops the server from sending further data on that connection. That effect is real but coarse-grained: it engages once a whole HTTP/2 flow-control window’s worth of unread data has accumulated, commonly tens of kilobytes, not after a single unread chunk. It also only guarantees that the transport stops sending; whether a given provider’s backend actually slows down generating audio once its send buffer fills, rather than continuing to buffer server-side, is provider-specific and not something a client-side bridge can control or verify.

> [!tip] 提示
> 一个完整且经过测试的参考实现 `FluxInputStream`，可在 `spring-ai-openai` 模块测试源码的 `OpenAiAudioSpeechModelIT` 中找到。

> [!quote]- 英文原文
> A complete, tested reference implementation, `FluxInputStream`, is available in `OpenAiAudioSpeechModelIT` in the `spring-ai-openai` module’s test sources.

### 基于配置的提供方选择（Configuration-Based Provider Selection）

使用 Spring profile 或属性在提供方之间切换：

> [!quote]- 英文原文
> Switch between providers using Spring profiles or properties:

 ```yaml
 # application-openai.yml
 spring:
   ai:
     model:
       audio:
         speech: openai
     openai:
       api-key: ${OPENAI_API_KEY}
       audio:
         speech:
           model: gpt-4o-mini-tts
           voice: alloy

 # application-elevenlabs.yml
 spring:
   ai:
     model:
       audio:
         speech: elevenlabs
     elevenlabs:
       api-key: ${ELEVENLABS_API_KEY}
       tts:
         model-id: eleven_turbo_v2_5
         voice-id: your_voice_id
 ```

然后激活所需的提供方：

> [!quote]- 英文原文
> Then activate the desired provider:

 ```bash
 # Use OpenAI
 java -jar app.jar --spring.profiles.active=openai

 # Use ElevenLabs
 java -jar app.jar --spring.profiles.active=elevenlabs
 ```

### 使用可移植的选项（Using Portable Options）

为了获得最大的可移植性，请仅使用 `TextToSpeechOptions` 接口的通用方法：

> [!quote]- 英文原文
> For maximum portability, use only the common `TextToSpeechOptions` interface methods:

```java
@Service
public class PortableNarrationService {

    private final TextToSpeechModel textToSpeechModel;

    public PortableNarrationService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    public byte[] createPortableNarration(String text) {
        // Use provider's default options for maximum portability
        TextToSpeechOptions options = textToSpeechModel.getOptions();
        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);
        TextToSpeechResponse response = textToSpeechModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

### 处理提供方特有的功能（Working with Provider-Specific Features）

当你需要提供方特有的功能时，仍然可以在保持代码库可移植的同时使用它们：

> [!quote]- 英文原文
> When you need provider-specific features, you can still use them while maintaining a portable codebase:

```java
@Service
public class FlexibleNarrationService {

    private final TextToSpeechModel textToSpeechModel;

    public FlexibleNarrationService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    public byte[] narrate(String text, TextToSpeechOptions baseOptions) {
        TextToSpeechOptions options = baseOptions;

        // Apply provider-specific optimizations if available
        if (textToSpeechModel instanceof OpenAiAudioSpeechModel) {
            options = OpenAiAudioSpeechOptions.builder()
                .merge(baseOptions)
                .model("gpt-4o-mini-tts")  // OpenAI-specific model
                .speed(1.0)
                .build();
        } else if (textToSpeechModel instanceof ElevenLabsTextToSpeechModel) {
            // ElevenLabs-specific options could go here
        }

        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text, options);
        TextToSpeechResponse response = textToSpeechModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

### 编写可移植代码的最佳实践（Best Practices for Portable Code）

1. **依赖接口**：始终注入 `TextToSpeechModel`，而不是具体实现

2. **使用通用选项**：为了最大可移植性，请坚持使用 `TextToSpeechOptions` 接口方法

3. **从容处理元数据**：不同提供方返回的元数据不同；请以通用方式处理

4. **用多个提供方进行测试**：确保你的代码至少能与两个 TTS 提供方协同工作

5. **记录提供方假设**：如果你依赖特定提供方的行为，请将其明确记录下来

> [!quote]- 英文原文
> 1. **Depend on Interfaces**: Always inject `TextToSpeechModel` rather than concrete implementations
>
> 2. **Use Common Options**: Stick to `TextToSpeechOptions` interface methods for maximum portability
>
> 3. **Handle Metadata Gracefully**: Different providers return different metadata; handle it generically
>
> 4. **Test with Multiple Providers**: Ensure your code works with at least two TTS providers
>
> 5. **Document Provider Assumptions**: If you rely on specific provider behavior, document it clearly

## 提供方特有的功能（Provider-Specific Features）

虽然共享接口提供了可移植性，但每个提供方也通过提供方特有的选项类（例如 `OpenAiAudioSpeechOptions`、`ElevenLabsTextToSpeechOptions`）提供各自特有的功能。这些类实现 `TextToSpeechOptions` 接口，同时增加了提供方特有的能力。

> [!quote]- 英文原文
> While the shared interfaces provide portability, each provider also offers specific features through provider-specific options classes (e.g., `OpenAiAudioSpeechOptions`, `ElevenLabsTextToSpeechOptions`). These classes implement the `TextToSpeechOptions` interface while adding provider-specific capabilities.

**来源**：[Text-To-Speech (TTS) API](https://docs.spring.io/spring-ai/reference/models/audio/speech.html) · Spring AI 2.1.1 · 译于 2026-12-20
