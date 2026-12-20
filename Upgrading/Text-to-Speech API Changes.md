---
title: 迁移到共享的文本转语音 API
source: https://docs.spring.io/spring-ai/reference/upgrading/text-to-speech.html
source_title: Migrating to the Shared Text-to-Speech API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 迁移到共享的文本转语音 API（Migrating to the Shared Text-to-Speech API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

如果你正从已弃用的 `SpeechModel` 和 `SpeechPrompt` 类升级，本指南将详细介绍如何迁移到新的共享接口。

> [!quote]- 英文原文
> If you’re upgrading from the deprecated `SpeechModel` and `SpeechPrompt` classes, this guide provides detailed instructions for migrating to the new shared interfaces.

## 破坏性变更摘要（Breaking Changes Summary）

本次迁移包含以下破坏性变更：

1. **已移除的类**：已从 `org.springframework.ai.openai.audio.speech` 包中移除六个已弃用的类

2. **包变更**：核心 TTS 类已迁移到 `org.springframework.ai.audio.tts` 包

3. **类型变更**：所有 OpenAI TTS 组件中的 `speed` 参数已从 `Float` 改为 `Double`

4. **接口层次**：`TextToSpeechModel` 现在继承 `StreamingTextToSpeechModel`

> [!quote]- 英文原文
> This migration includes the following breaking changes:
>
> 1. **Removed Classes**: Six deprecated classes have been removed from `org.springframework.ai.openai.audio.speech` package
>
> 2. **Package Changes**: Core TTS classes moved to `org.springframework.ai.audio.tts` package
>
> 3. **Type Changes**: The `speed` parameter changed from `Float` to `Double` across all OpenAI TTS components
>
> 4. **Interface Hierarchy**: `TextToSpeechModel` now extends `StreamingTextToSpeechModel`

## 类映射参考（Class Mapping Reference）

| 已弃用（已移除） | 新接口 |
| --- | --- |
| `SpeechModel` | `TextToSpeechModel` |
| `StreamingSpeechModel` | `StreamingTextToSpeechModel` |
| `SpeechPrompt` | `TextToSpeechPrompt` |
| `SpeechResponse` | `TextToSpeechResponse` |
| `SpeechMessage` | `TextToSpeechMessage` |
| `Speech`（位于 `org.springframework.ai.openai.audio.speech`） | `Speech`（位于 `org.springframework.ai.audio.tts`） |

> [!quote]- 英文原文
> | Deprecated (Removed) | New Interface |
> | --- | --- |
> | `SpeechModel` | `TextToSpeechModel` |
> | `StreamingSpeechModel` | `StreamingTextToSpeechModel` |
> | `SpeechPrompt` | `TextToSpeechPrompt` |
> | `SpeechResponse` | `TextToSpeechResponse` |
> | `SpeechMessage` | `TextToSpeechMessage` |
> | `Speech` (in `org.springframework.ai.openai.audio.speech`) | `Speech` (in `org.springframework.ai.audio.tts`) |

## 分步迁移说明（Step-by-Step Migration Instructions）

### 步骤 1：更新 import（Step 1: Update Imports）

将旧的 `org.springframework.ai.openai.audio.speech` 包中的所有 import 替换为新的共享接口：

> [!quote]- 英文原文
> Replace all imports from the old `org.springframework.ai.openai.audio.speech` package with the new shared interfaces:

```text
Find:    import org.springframework.ai.openai.audio.speech.SpeechModel;
Replace: import org.springframework.ai.audio.tts.TextToSpeechModel;

Find:    import org.springframework.ai.openai.audio.speech.StreamingSpeechModel;
Replace: import org.springframework.ai.audio.tts.StreamingTextToSpeechModel;

Find:    import org.springframework.ai.openai.audio.speech.SpeechPrompt;
Replace: import org.springframework.ai.audio.tts.TextToSpeechPrompt;

Find:    import org.springframework.ai.openai.audio.speech.SpeechResponse;
Replace: import org.springframework.ai.audio.tts.TextToSpeechResponse;

Find:    import org.springframework.ai.openai.audio.speech.SpeechMessage;
Replace: import org.springframework.ai.audio.tts.TextToSpeechMessage;

Find:    import org.springframework.ai.openai.audio.speech.Speech;
Replace: import org.springframework.ai.audio.tts.Speech;
```

### 步骤 2：更新类型引用（Step 2: Update Type References）

替换你代码中的所有类型引用：

> [!quote]- 英文原文
> Replace all type references in your code:

```text
Find:    SpeechModel
Replace: TextToSpeechModel

Find:    StreamingSpeechModel
Replace: StreamingTextToSpeechModel

Find:    SpeechPrompt
Replace: TextToSpeechPrompt

Find:    SpeechResponse
Replace: TextToSpeechResponse

Find:    SpeechMessage
Replace: TextToSpeechMessage
```

### 步骤 3：更新 speed 参数（Float → Double）（Step 3: Update Speed Parameter (Float → Double)）

`speed` 参数已从 `Float` 改为 `Double`。请更新所有出现的位置：

> [!quote]- 英文原文
> The `speed` parameter has changed from `Float` to `Double`.
> Update all occurrences:

```text
Find:    .speed(1.0f)
Replace: .speed(1.0)

Find:    .speed(0.5f)
Replace: .speed(0.5)

Find:    Float speed
Replace: Double speed
```

如果你有使用 Float 值的序列化数据或配置文件，也需要一并更新：

> [!quote]- 英文原文
> If you have serialized data or configuration files with Float values, you’ll need to update those as well:

```json
// Before
{
  "speed": 1.0
}

// After (no code change needed for JSON, but be aware of type change in Java)
{
  "speed": 1.0
}
```

### 步骤 4：更新 Bean 声明（Step 4: Update Bean Declarations）

如果你使用 Spring Boot 自动配置，或有手动定义的 Bean 声明：

> [!quote]- 英文原文
> If you have Spring Boot auto-configuration or manual bean definitions:

```java
// Before
@Bean
public SpeechModel speechModel(OpenAiAudioApi audioApi) {
    return new OpenAiAudioSpeechModel(audioApi);
}

// After
@Bean
public TextToSpeechModel textToSpeechModel(OpenAiAudioApi audioApi) {
    return new OpenAiAudioSpeechModel(audioApi);
}
```

## 代码迁移示例（Code Migration Examples）

### 示例 1：基本的文本转语音转换（Example 1: Basic Text-to-Speech Conversion）

**之前（已弃用）：**

> [!quote]- 英文原文
> **Before (deprecated):**

```java
import org.springframework.ai.openai.audio.speech.*;

@Service
public class OldNarrationService {

    private final SpeechModel speechModel;

    public OldNarrationService(SpeechModel speechModel) {
        this.speechModel = speechModel;
    }

    public byte[] createNarration(String text) {
        SpeechPrompt prompt = new SpeechPrompt(text);
        SpeechResponse response = speechModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

**之后（使用共享接口）：**

> [!quote]- 英文原文
> **After (using shared interfaces):**

```java
import org.springframework.ai.audio.tts.*;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;

@Service
public class NarrationService {

    private final TextToSpeechModel textToSpeechModel;

    public NarrationService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    public byte[] createNarration(String text) {
        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text);
        TextToSpeechResponse response = textToSpeechModel.call(prompt);
        return response.getResult().getOutput();
    }
}
```

### 示例 2：带自定义选项的文本转语音（Example 2: Text-to-Speech with Custom Options）

**之前（已弃用）：**

> [!quote]- 英文原文
> **Before (deprecated):**

```java
import org.springframework.ai.openai.audio.speech.*;
import org.springframework.ai.openai.api.OpenAiAudioApi;

SpeechModel model = new OpenAiAudioSpeechModel(audioApi);

OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
    .model("tts-1")
    .voice(OpenAiAudioApi.SpeechRequest.Voice.NOVA)
    .speed(1.0f)  // Float value
    .responseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3)
    .build();

SpeechPrompt prompt = new SpeechPrompt("Hello, world!", options);
SpeechResponse response = model.call(prompt);
byte[] audio = response.getResult().getOutput();
```

**之后（使用共享接口）：**

> [!quote]- 英文原文
> **After (using shared interfaces):**

```java
import org.springframework.ai.audio.tts.*;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;

TextToSpeechModel model = new OpenAiAudioSpeechModel(audioApi);

OpenAiAudioSpeechOptions options = OpenAiAudioSpeechOptions.builder()
    .model("tts-1")
    .voice(OpenAiAudioApi.SpeechRequest.Voice.NOVA)
    .speed(1.0)  // Double value
    .responseFormat(OpenAiAudioApi.SpeechRequest.AudioResponseFormat.MP3)
    .build();

TextToSpeechPrompt prompt = new TextToSpeechPrompt("Hello, world!", options);
TextToSpeechResponse response = model.call(prompt);
byte[] audio = response.getResult().getOutput();
```

### 示例 3：流式文本转语音（Example 3: Streaming Text-to-Speech）

**之前（已弃用）：**

> [!quote]- 英文原文
> **Before (deprecated):**

```java
import org.springframework.ai.openai.audio.speech.*;
import reactor.core.publisher.Flux;

StreamingSpeechModel model = new OpenAiAudioSpeechModel(audioApi);
SpeechPrompt prompt = new SpeechPrompt("Stream this text");

Flux<SpeechResponse> stream = model.stream(prompt);
stream.subscribe(response -> {
    byte[] audioChunk = response.getResult().getOutput();
    // Process audio chunk
});
```

**之后（使用共享接口）：**

> [!quote]- 英文原文
> **After (using shared interfaces):**

```java
import org.springframework.ai.audio.tts.*;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import reactor.core.publisher.Flux;

TextToSpeechModel model = new OpenAiAudioSpeechModel(audioApi);
TextToSpeechPrompt prompt = new TextToSpeechPrompt("Stream this text");

Flux<TextToSpeechResponse> stream = model.stream(prompt);
stream.subscribe(response -> {
    byte[] audioChunk = response.getResult().getOutput();
    // Process audio chunk
});
```

### 示例 4：使用 Spring Boot 进行依赖注入（Example 4: Dependency Injection with Spring Boot）

**之前（已弃用）：**

> [!quote]- 英文原文
> **Before (deprecated):**

```java
@RestController
public class OldSpeechController {

    private final SpeechModel speechModel;

    @Autowired
    public OldSpeechController(SpeechModel speechModel) {
        this.speechModel = speechModel;
    }

    @PostMapping("/narrate")
    public ResponseEntity<byte[]> narrate(@RequestBody String text) {
        SpeechPrompt prompt = new SpeechPrompt(text);
        SpeechResponse response = speechModel.call(prompt);
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("audio/mpeg"))
            .body(response.getResult().getOutput());
    }
}
```

**之后（使用共享接口）：**

> [!quote]- 英文原文
> **After (using shared interfaces):**

```java
@RestController
public class SpeechController {

    private final TextToSpeechModel textToSpeechModel;

    @Autowired
    public SpeechController(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    @PostMapping("/narrate")
    public ResponseEntity<byte[]> narrate(@RequestBody String text) {
        TextToSpeechPrompt prompt = new TextToSpeechPrompt(text);
        TextToSpeechResponse response = textToSpeechModel.call(prompt);
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("audio/mpeg"))
            .body(response.getResult().getOutput());
    }
}
```

## Spring Boot 配置变更（Spring Boot Configuration Changes）

Spring Boot 自动配置属性保持不变。无需对你的 `application.properties` 或 `application.yml` 文件做任何修改。

> [!quote]- 英文原文
> The Spring Boot auto-configuration properties remain the same.
> No changes are required to your `application.properties` or `application.yml` files.

不过，如果你有显式的 Bean 引用或限定符，请更新它们：

> [!quote]- 英文原文
> However, if you have explicit bean references or qualifiers, update them:

```java
// Before
@Qualifier("speechModel")

// After
@Qualifier("textToSpeechModel")
```

## 迁移的好处（Benefits of the Migration）

- **可移植性**：代码只写一次，即可轻松在 OpenAI、ElevenLabs 或其他 TTS 提供方之间切换

- **一致性**：与 ChatModel 及其他 Spring AI 抽象采用相同的模式

- **类型安全**：通过恰当的接口实现改进了类型层次

- **面向未来**：新的 TTS 提供方将自动适用于你的现有代码

- **标准化**：所有 TTS 提供方的 speed 参数统一使用 `Double` 类型

> [!quote]- 英文原文
> - **Portability**: Write code once, switch between OpenAI, ElevenLabs, or other TTS providers easily
>
> - **Consistency**: Same patterns as ChatModel and other Spring AI abstractions
>
> - **Type Safety**: Improved type hierarchy with proper interface implementations
>
> - **Future-Proof**: New TTS providers will automatically work with your existing code
>
> - **Standardization**: Consistent `Double` type for speed parameter across all TTS providers

## 常见迁移问题及解决方案（Common Migration Issues and Solutions）

### 问题 1：编译错误——找不到符号 SpeechModel（Issue 1: Compilation Error - Cannot Find Symbol SpeechModel）

**错误：**

> [!quote]- 英文原文
> **Error:**

```
error: cannot find symbol SpeechModel
```

**解决方案：** 按步骤 1 所述更新你的 import，将 `SpeechModel` 改为 `TextToSpeechModel`。

> [!quote]- 英文原文
> **Solution:** Update your imports as described in Step 1, changing `SpeechModel` to `TextToSpeechModel`.

### 问题 2：类型不匹配——Float 无法转换为 Double（Issue 2: Type Mismatch - Float Cannot Be Converted to Double）

**错误：**

> [!quote]- 英文原文
> **Error:**

```
error: incompatible types: float cannot be converted to Double
```

**解决方案：** 去掉浮点字面量末尾的 `f` 后缀（例如将 `1.0f` 改为 `1.0`）。

> [!quote]- 英文原文
> **Solution:** Remove the `f` suffix from floating-point literals (e.g., change `1.0f` to `1.0`).

### 问题 3：运行时的 Bean 创建错误（Issue 3: Bean Creation Error at Runtime）

**错误：**

> [!quote]- 英文原文
> **Error:**

```
NoSuchBeanDefinitionException: No qualifying bean of type 'SpeechModel'
```

**解决方案：** 更新你的依赖注入，使用 `TextToSpeechModel` 而不是 `SpeechModel`。

> [!quote]- 英文原文
> **Solution:** Update your dependency injection to use `TextToSpeechModel` instead of `SpeechModel`.

**来源**：[Migrating to the Shared Text-to-Speech API](https://docs.spring.io/spring-ai/reference/upgrading/text-to-speech.html) · Spring AI 2.1.1 · 译于 2026-12-20
