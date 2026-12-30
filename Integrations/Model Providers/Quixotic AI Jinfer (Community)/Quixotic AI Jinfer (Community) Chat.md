---
title: Quixotic AI 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/chat.html
source_title: Quixotic AI Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Quixotic AI 聊天（Quixotic AI Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer)（“JVM 推理”）是 [Quixotic AI](https://qxotic.ai) 项目推出的纯 JVM 推理引擎。它直接在你的应用程序的 JVM 中运行 GGUF 模型，不需要单独的推理服务器、Docker 容器、Python 运行时、ONNX 运行时或 HTTP 调用。模型只需从 Hugging Face 或其他托管站点下载一次并缓存到本地，此后推理完全在你的机器上运行。

> [!quote]- 英文原文
> [jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) ("JVM inference") is a pure-JVM inference engine from the [Quixotic AI](https://qxotic.ai) project. It runs GGUF models inside your application’s JVM. It does not use a separate inference server, Docker container, Python runtime, ONNX runtime, or HTTP calls. Models are downloaded once, from Hugging Face or another host, and cached locally. After that, inference runs entirely on your machine.

Spring AI 应用程序通过 `JinferChatModel` 使用 jinfer，该模型实现了 Spring AI 的 `ChatModel` 与 `StreamingChatModel` 接口。

> [!quote]- 英文原文
> Spring AI applications use jinfer through the `JinferChatModel`, which implements Spring AI’s `ChatModel` and `StreamingChatModel` interfaces.

> [!note] 说明
> jinfer 的 Spring AI 集成是由 Quixotic AI 项目维护的外部模块，不属于 Spring AI 仓库。它的构件以 `com.qxotic` 组发布到 Maven Central。最新详情请参阅 [jinfer Spring AI README](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-spring-ai)。

> [!quote]- 英文原文
> The jinfer Spring AI integration is an external module maintained by the Quixotic AI project, not part of the Spring AI repository. Its artifacts are published to Maven Central under the `com.qxotic` group. See the [jinfer Spring AI README](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-spring-ai) for the latest details.

## 前置条件（Prerequisites）

- **Java 25 或更高版本。** jinfer 使用 Foreign Function & Memory API 和孵化中的 Vector API。

- **JVM 标志。** 每个运行 jinfer 的 JVM 都需要以下选项：

  ```text
  --add-modules jdk.incubator.vector --enable-native-access=ALL-UNNAMED
  ```

- **Spring Boot 4.2 和 Spring AI 2.1。** jinfer `0.4.0` 针对 Spring Boot `4.2.0` 和 Spring AI `2.1.0` 构建并测试。

> [!quote]- 英文原文
> - **Java 25 or later.** jinfer uses the Foreign Function & Memory API and the incubating Vector API.
>
> - **JVM flags.** Every JVM that runs jinfer needs the following options:
>
> - **Spring Boot 4.2 and Spring AI 2.1.** jinfer `0.4.0` is built and tested against Spring Boot `4.2.0` and Spring AI `2.1.0`.

不需要 API 密钥或外部服务。

> [!quote]- 英文原文
> No API key or external service is required.

### 支持的模型系列（Supported Model Families）

jinfer 加载 GGUF 检查点。每种模型架构都是一个独立的构件，而 `jinfer-models-all` 会打包所有这些构件。这些构件只包含架构代码，不包含模型权重。

> [!quote]- 英文原文
> jinfer loads GGUF checkpoints. Each model architecture is a separate artifact, and `jinfer-models-all` bundles all of them. These artifacts contain the architecture code only, not model weights.

| 模型系列 | 能力 | 构件 |
| --- | --- | --- |
| Google Gemma 4 | 聊天、视觉（图像和视频）、音频、推测解码（MTP） | `jinfer-gemma4` |
| Liquid AI LFM 2.5 | 聊天、视觉、嵌入、重排序 | `jinfer-lfm2` |
| Liquid AI LFM3 | 聊天（LFM3）；视觉（LFM3-VL）；视觉、音频输入与语音回复（LFM3-Omni） | `jinfer-lfm3` |
| Alibaba Qwen 3.5+ | 聊天、视觉、推测解码（MTP） | `jinfer-qwen35` |
| PrismML Ternary Bonsai 2 | 聊天、视觉，采用 2 位和三值权重（`Q2_0`、`PQ2_0`、`PTQ1_0`） | `jinfer-qwen35` |
| Alibaba Qwen 3 | 嵌入、重排序 | `jinfer-qwen3` |
| Google EmbeddingGemma 2 | 文本、图像、音频和视频的嵌入 | `jinfer-gemma-embedding2` |
| Liquid AI d1、vLLM Semantic Router d3 | 决策 | `jinfer-lfm3`（d1）、`jinfer-qwen35`（d3） |
| OpenAI gpt-oss | 聊天 | `jinfer-gptoss` |
| Meta Llama 3+、IBM Granite 4.1+、Mistral Ministral 3、Hugging Face SmolLM3、OpenBMB MiniCPM5 | 聊天 | `jinfer-llama` |
| NVIDIA Nemotron-H | 聊天 | `jinfer-nemotronh` |
| Poolside Laguna XS 2.1 | 聊天 | `jinfer-laguna` |
| JetBrains Mellum 2 | 聊天 | `jinfer-mellum` |
| inclusionAI Ling 3 | 聊天 | `jinfer-bailingmoe3` |

> [!quote]- 英文原文
> | Family | Capabilities | Artifact |
> | --- | --- | --- |
> | Google Gemma 4 | chat, vision (images and video), audio, speculative decoding (MTP) | `jinfer-gemma4` |
> | Liquid AI LFM 2.5 | chat, vision, embeddings, reranking | `jinfer-lfm2` |
> | Liquid AI LFM3 | chat (LFM3); vision (LFM3-VL); vision, audio input and spoken replies (LFM3-Omni) | `jinfer-lfm3` |
> | Alibaba Qwen 3.5+ | chat, vision, speculative decoding (MTP) | `jinfer-qwen35` |
> | PrismML Ternary Bonsai 2 | chat, vision, with 2-bit and ternary weights (`Q2_0`, `PQ2_0`, `PTQ1_0`) | `jinfer-qwen35` |
> | Alibaba Qwen 3 | embeddings, reranking | `jinfer-qwen3` |
> | Google EmbeddingGemma 2 | embeddings of text, images, audio and video | `jinfer-gemma-embedding2` |
> | Liquid AI d1, vLLM Semantic Router d3 | decisions | `jinfer-lfm3` (d1), `jinfer-qwen35` (d3) |
> | OpenAI gpt-oss | chat | `jinfer-gptoss` |
> | Meta Llama 3+, IBM Granite 4.1+, Mistral Ministral 3, Hugging Face SmolLM3, OpenBMB MiniCPM5 | chat | `jinfer-llama` |
> | NVIDIA Nemotron-H | chat | `jinfer-nemotronh` |
> | Poolside Laguna XS 2.1 | chat | `jinfer-laguna` |
> | JetBrains Mellum 2 | chat | `jinfer-mellum` |
> | inclusionAI Ling 3 | chat | `jinfer-bailingmoe3` |

支持的量化格式包括 `Q4_0`、`Q4_1`、`Q5_0`、`Q5_1`、`Q4_K`、`Q5_K`、`Q6_K`、`Q8_0`、`MXFP4`、`NVFP4`、`Q1_0`、`Q2_0`、`PQ2_0`、`PTQ1_0`、`TQ1_0` 和 `TQ2_0`，以及稠密格式 `F32`、`F16` 和 `BF16`。jinfer 推荐使用 `Q8_0`，以兼顾质量与速度。

> [!quote]- 英文原文
> The supported quantizations are `Q4_0`, `Q4_1`, `Q5_0`, `Q5_1`, `Q4_K`, `Q5_K`, `Q6_K`, `Q8_0`, `MXFP4`, `NVFP4`, `Q1_0`, `Q2_0`, `PQ2_0`, `PTQ1_0`, `TQ1_0` and `TQ2_0`, plus the dense `F32`, `F16` and `BF16` formats. jinfer recommends `Q8_0` as a balance between quality and speed.

### 模型引用（Model References）

模型既可以配置为本地 `.gguf` 路径，也可以配置为模型引用：

> [!quote]- 英文原文
> A model is configured either as a local `.gguf` path or as a model reference:

```text
[host/]owner/repository[@revision][/path][:quant]
```

例如：

- `LiquidAI/LFM2.5-1.2B-Instruct-GGUF:Q8_0` 从 Hugging Face 存储库中选择 `Q8_0` 文件。

- `unsloth/gemma-4-E2B-it-GGUF/mmproj-F32.gguf` 选择存储库中的某个具体文件。

- `modelscope.cn/Qwen/Qwen3-0.6B-GGUF:Q8_0` 从另一个主机选择文件。

> [!quote]- 英文原文
> For example:
>
> - `LiquidAI/LFM2.5-1.2B-Instruct-GGUF:Q8_0` selects the `Q8_0` file from a Hugging Face repository.
>
> - `unsloth/gemma-4-E2B-it-GGUF/mmproj-F32.gguf` selects one specific file in a repository.
>
> - `modelscope.cn/Qwen/Qwen3-0.6B-GGUF:Q8_0` selects a file from another host.

远程引用会在应用程序上下文启动时解析，并在尚未缓存时下载。因此，模型名称中的拼写错误会在启动时抛出 `ModelNotFoundException`（一个 `IllegalArgumentException`），而不是等到第一次请求时才失败。来自 Hugging Face 的模型保存在共享的 Hugging Face 缓存中（`$HF_HUB_CACHE`、`$HF_HOME/hub`、`$XDG_CACHE_HOME/huggingface/hub` 或 `~/.cache/huggingface/hub`），因此 llama.cpp 和 `hf` CLI 看到的是相同的文件。其他模型会缓存到 `~/Library/Caches/jinfer`（macOS）、`$XDG_CACHE_HOME/jinfer` 或 `~/.cache/jinfer`（Linux），或 `%LOCALAPPDATA%\jinfer`（Windows）。

> [!quote]- 英文原文
> A remote reference is resolved, and downloaded if it is not cached yet, when the application context starts. A typo in a model name therefore fails at startup with a `ModelNotFoundException` (an `IllegalArgumentException`), not on the first request. Models from Hugging Face are stored in the shared Hugging Face cache (`$HF_HUB_CACHE`, `$HF_HOME/hub`, `$XDG_CACHE_HOME/huggingface/hub` or `~/.cache/huggingface/hub`), so llama.cpp and the `hf` CLI see the same files. Other models are cached in `~/Library/Caches/jinfer` (macOS), `$XDG_CACHE_HOME/jinfer` or `~/.cache/jinfer` (Linux), or `%LOCALAPPDATA%\jinfer` (Windows).

| 环境变量 | 描述 |
| --- | --- |
| `JINFER_MODELS` | 覆盖模型缓存目录。此后包括来自 Hugging Face 在内的所有下载都会保存到该目录。 |
| `JINFER_OFFLINE=1` | 仅使用已缓存的模型，绝不下载。 |
| `HF_TOKEN` | 用于需要授权访问或私有的 Hugging Face 存储库的令牌。 |

> [!quote]- 英文原文
> | Environment variable | Description |
> | --- | --- |
> | `JINFER_MODELS` | Overrides the model cache directory. All downloads, including those from Hugging Face, then go there. |
> | `JINFER_OFFLINE=1` | Only uses models that are already cached and never downloads. |
> | `HF_TOKEN` | The token for gated or private Hugging Face repositories. |

## 自动配置（Auto-configuration）

jinfer Spring Boot starter 为聊天、嵌入、重排序、决策、文本转语音和转录模型提供自动配置。先导入 Spring AI 与 jinfer 的 BOM，然后添加 starter 以及至少一个模型系列：

> [!quote]- 英文原文
> The jinfer Spring Boot starter provides auto-configuration for the chat, embedding, reranking, decision, text-to-speech and transcription models. Import the Spring AI and jinfer BOMs, then add the starter and at least one model family:

**Maven**

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
        <dependency>
            <groupId>com.qxotic</groupId>
            <artifactId>jinfer-bom</artifactId>
            <version>0.4.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>com.qxotic</groupId>
        <artifactId>jinfer-spring-ai-spring-boot-starter</artifactId>
    </dependency>
    <!-- or a single family, e.g. jinfer-lfm2, jinfer-qwen35, jinfer-gemma4 -->
    <dependency>
        <groupId>com.qxotic</groupId>
        <artifactId>jinfer-models-all</artifactId>
    </dependency>
</dependencies>
```

**Gradle**

```groovy
dependencies {
    implementation platform('org.springframework.ai:spring-ai-bom:2.1.0')
    implementation platform('com.qxotic:jinfer-bom:0.4.0')
    implementation 'com.qxotic:jinfer-spring-ai-spring-boot-starter'
    implementation 'com.qxotic:jinfer-models-all'
}
```

该 starter 还引入了 `spring-ai-client-chat`、`spring-ai-rag`，以及针对 `ChatClient.Builder`、工具调用和[[Session API|会话记忆]]的自动配置。除非应用程序定义了其他存储库（例如 JDBC 存储库），否则 `SessionService` 使用内存中的 `SessionRepository`。

> [!quote]- 英文原文
> The starter also brings in `spring-ai-client-chat`, `spring-ai-rag`, and the auto-configuration for `ChatClient.Builder`, tool calling and [[Session API|session memory]]. The `SessionService` uses an in-memory `SessionRepository`, unless the application defines another one, such as the JDBC repository.

> [!tip] 提示
> 对于从 [start.spring.io](https://start.spring.io) 生成的 Spring Boot 项目，请选择 Java 25 和 Spring Boot 4.2，并且不要添加 Spring AI 的模型 starter。该站点没有列出 jinfer，因此需要手动添加上面的依赖。

> [!quote]- 英文原文
> For a Spring Boot project generated from [start.spring.io](https://start.spring.io), select Java 25 and Spring Boot 4.2, and do not add a Spring AI model starter. jinfer is not listed there, so you add the dependencies above by hand.

### 可选的矩阵乘法后端（Optional Matrix-Multiplication Backends）

两个可选的运行时构件可以加速推理：

- `jam-native` 提供手工调优的原生 SIMD 内核。

- `jam-vector` 提供基于 Vector API 的纯 Java 实现。

> [!quote]- 英文原文
> Two optional runtime artifacts speed up inference:
>
> - `jam-native` provides hand-tuned native SIMD kernels.
>
> - `jam-vector` provides a pure-Java implementation based on the Vector API.

```xml
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jam-native</artifactId>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jam-vector</artifactId>
    <scope>runtime</scope>
</dependency>
```

当两者都存在时，jinfer 使用原生后端，并在不可用时回退到 Vector API 后端。如果两者都不存在，则使用内置内核。

> [!quote]- 英文原文
> When both are present, jinfer uses the native backend and falls back to the Vector API one. Without either, it uses its built-in kernels.

### JVM 选项（JVM Options）

将 jinfer 的 JVM 标志传给 `spring-boot:run`。同时请禁用优化启动（optimized launch），因为它会限制 JIT 编译器，并明显降低推理速度：

> [!quote]- 英文原文
> Pass the jinfer JVM flags to `spring-boot:run`. Also disable the optimized launch, which limits the JIT compiler and slows inference down noticeably:

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <optimizedLaunch>false</optimizedLaunch>
        <jvmArguments>--add-modules jdk.incubator.vector --enable-native-access=ALL-UNNAMED</jvmArguments>
    </configuration>
</plugin>
```

请将相同的标志传给 `java -jar`、测试所用的 `maven-surefire-plugin` `<argLine>`，以及你的 IDE 运行配置。

> [!quote]- 英文原文
> Pass the same flags to `java -jar`, to the `maven-surefire-plugin` `<argLine>` for tests, and to your IDE run configuration.

### 聊天属性（Chat Properties）

> [!note] 说明
> 聊天自动配置在以下任一情况下启用：
>
> - 设置了 `spring.ai.model.chat=jinfer`。此时若缺少 `spring.ai.jinfer.chat.model`，会报告启动错误。
>
> - 完全没有设置 `spring.ai.model.chat`，但设置了 `spring.ai.jinfer.chat.model`。
>
> 要禁用它，请将 `spring.ai.model.chat` 设为任何其他值，例如 `none`。

> [!quote]- 英文原文
> The chat auto-configuration is enabled in either of two cases:
>
> - `spring.ai.model.chat=jinfer` is set. A missing `spring.ai.jinfer.chat.model` is then reported as a startup error.
>
> - `spring.ai.model.chat` is not set at all, and `spring.ai.jinfer.chat.model` is set.
>
> To disable it, set `spring.ai.model.chat` to any other value, for example `none`.

前缀 `spring.ai.jinfer.chat` 是 jinfer 聊天模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.jinfer.chat` is the property prefix for the jinfer chat model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.chat` | 选择聊天提供方。将其设为 `jinfer`。 | - |
| `spring.ai.jinfer.chat.model` | **必需。** 本地 GGUF 路径或模型引用，例如 `LiquidAI/LFM2.5-1.2B-Instruct-GGUF:Q8_0`。不接受 URL：请先下载文件，再配置其本地路径。 | - |
| `spring.ai.jinfer.chat.companions.<capability>` | 某项能力的辅助文件，以路径或模型引用给出。使用 `media` 指定多模态投影器（`mmproj`），使用 `speculation` 指定草稿头。 | - |
| `spring.ai.jinfer.chat.context-capacity` | 对话上下文的上限，以 token 计。`0` 选择默认值，`-1` 选择模型的最大上下文长度。高于模型最大值的取值会在启动时失败。 | `0`（4096，若模型最大值更小则取该最大值） |
| `spring.ai.jinfer.chat.retained-sessions` | 保留在内存中的已完成对话状态数量。扩展其中某个状态的后续请求会复用其状态，而不必重新处理整个历史记录。`0` 表示不保留任何状态。 | `1` |
| `spring.ai.jinfer.chat.prompt-cache` | 启动时以只读方式加载的缓存提示词文件（`.jkv`）的路径。请参阅[[Quixotic AI Jinfer (Community) Chat#提示词缓存（Prompt Caching）\|提示词缓存]]。 | - |
| `spring.ai.jinfer.chat.temperature` | 采样温度。`0` 表示贪心解码。 | 模型的推荐值，否则为 `0.8` |
| `spring.ai.jinfer.chat.top-p` | 核采样（nucleus sampling）的概率质量，取值范围为 `(0, 1]`。 | 模型的推荐值，否则为 `0.95` |
| `spring.ai.jinfer.chat.top-k` | top-k 截断值。`0` 表示禁用。 | 模型的推荐值，否则为 `40` |
| `spring.ai.jinfer.chat.min-p` | min-p 最小 token 概率，相对于最可能的 token，取值范围为 `[0, 1]`。 | 模型的推荐值，否则为 `0.05` |
| `spring.ai.jinfer.chat.max-tokens` | 补全 token 的最大数量。未设置时，仅由上下文限制回复长度。 | - |
| `spring.ai.jinfer.chat.seed` | 采样种子。设置后可使采样可复现。 | 每个请求使用新的随机种子 |
| `spring.ai.jinfer.chat.thinking` | 打开或关闭模型的推理。不支持推理的模板会忽略该选项。始终进行推理的模型会拒绝 `false`。 | `true` |
| `spring.ai.jinfer.chat.max-reasoning-tokens` | 用于推理的最大 token 数量。`-1` 取消限制。 | 模型系列自身的策略 |
| `spring.ai.jinfer.chat.reasoning-cutoff-message` | 达到推理限制时插入的文本，以模型自身口吻表述。 | 一个段落分隔 |
| `spring.ai.jinfer.chat.timeout` | 单次生成的挂钟时间上限，例如 `30s`。 | - |
| `spring.ai.jinfer.chat.output-modalities` | 回复的组成形式。`text,audio` 让具有语音能力的模型以语音作答并附带文字转录；`audio` 则让它只说话，不附带转录。允许 `audio` 会关闭推理。请参阅[[Quixotic AI Jinfer (Community) Chat#语音回复（Spoken Replies）\|语音回复]]。 | 仅文本 |
| `spring.ai.jinfer.chat.speculation-depth` | 推测解码中每个验证步骤的草稿 token 数量，取值为 `0` 到 `8`。`0` 表示禁用。它只对带有草稿头的模型生效：配有 `speculation` 伴随组件的 Gemma 4，或内嵌 MTP 头的 Qwen 3.5 GGUF。 | `0` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Selects the chat provider. Set it to `jinfer`. | - |
> | spring.ai.jinfer.chat.model | **Required.** A local GGUF path or a model reference, for example `LiquidAI/LFM2.5-1.2B-Instruct-GGUF:Q8_0`. URLs are rejected: download the file first and configure its local path. | - |
> | spring.ai.jinfer.chat.companions.<capability> | An auxiliary file for a capability, given as a path or a model reference. Use `media` for a multimodal projector (`mmproj`) and `speculation` for a draft head. | - |
> | spring.ai.jinfer.chat.context-capacity | The upper bound of the conversation context, in tokens. `0` selects the default, and `-1` selects the model’s maximum context length. A value above the model’s maximum fails at startup. | `0` (4096, or the model maximum when smaller) |
> | spring.ai.jinfer.chat.retained-sessions | The number of finished conversation states kept in memory. A follow-up request that extends one of them reuses its state instead of processing the whole history again. `0` keeps none. | `1` |
> | spring.ai.jinfer.chat.prompt-cache | The path of a cached-prompt file (`.jkv`) to load read-only at startup. See [[Quixotic AI Jinfer (Community) Chat#提示词缓存（Prompt Caching）\|Prompt Caching]]. | - |
> | spring.ai.jinfer.chat.temperature | The sampling temperature. `0` gives greedy decoding. | The model’s recommendation, otherwise `0.8` |
> | spring.ai.jinfer.chat.top-p | The nucleus sampling probability mass, in `(0, 1]`. | The model’s recommendation, otherwise `0.95` |
> | spring.ai.jinfer.chat.top-k | The top-k cutoff. `0` disables it. | The model’s recommendation, otherwise `40` |
> | spring.ai.jinfer.chat.min-p | The minimum token probability, relative to the most likely token, in `[0, 1]`. | The model’s recommendation, otherwise `0.05` |
> | spring.ai.jinfer.chat.max-tokens | The maximum number of completion tokens. When unset, only the context limits the reply. | - |
> | spring.ai.jinfer.chat.seed | The sampling seed. Set it to make sampling reproducible. | A new random seed per request |
> | spring.ai.jinfer.chat.thinking | Turns the model’s reasoning on or off. Templates without reasoning ignore it. Models that always reason reject `false`. | `true` |
> | spring.ai.jinfer.chat.max-reasoning-tokens | The maximum number of tokens spent on reasoning. `-1` removes the limit. | The model family’s policy |
> | spring.ai.jinfer.chat.reasoning-cutoff-message | The text inserted when the reasoning limit is reached, phrased as the model’s own words. | A paragraph break |
> | spring.ai.jinfer.chat.timeout | The wall-clock time limit for one generation, for example `30s`. | - |
> | spring.ai.jinfer.chat.output-modalities | What a reply is made of. `text,audio` makes a model with a voice answer in speech with its transcript, and `audio` makes it speak without one. Allowing `audio` turns reasoning off. See [[Quixotic AI Jinfer (Community) Chat#语音回复（Spoken Replies）\|Spoken Replies]]. | Text only |
> | spring.ai.jinfer.chat.speculation-depth | The number of draft tokens per verification step for speculative decoding, from `0` to `8`. `0` disables it. It has an effect only on a model with a draft head: Gemma 4 with a `speculation` companion, or a Qwen 3.5 GGUF that embeds an MTP head. | `0` |

> [!tip] 提示
> 所有以 `spring.ai.jinfer.chat` 为前缀的生成属性（例如采样属性、`max-tokens`、`thinking`、`timeout` 和 `output-modalities`），都可以在运行时通过为 `Prompt` 调用添加请求专属的[[Quixotic AI Jinfer (Community) Chat#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All generation properties prefixed with `spring.ai.jinfer.chat`, such as the sampling properties, `max-tokens`, `thinking`, `timeout` and `output-modalities`, can be overridden at runtime by adding request-specific [[Quixotic AI Jinfer (Community) Chat#运行时选项（Runtime Options）|Runtime Options]] to the `Prompt` call.

最小配置如下所示：

> [!quote]- 英文原文
> A minimal configuration looks like this:

```yaml
spring:
  ai:
    model:
      chat: jinfer
    jinfer:
      chat:
        model: LiquidAI/LFM2.5-1.2B-Instruct-GGUF:Q8_0
        context-capacity: 8192
        max-tokens: 512
```

Spring 会创建 `JinferChatModel` bean，并在应用程序关闭时将其关闭，从而释放模型权重。

> [!quote]- 英文原文
> Spring creates the `JinferChatModel` bean and closes it at application shutdown, which releases the model weights.

## 运行时选项（Runtime Options）

`JinferChatOptions` 类保存一次请求的生成选项。启动时，根据 `spring.ai.jinfer.chat` 属性构建的选项会成为默认值。随请求传入的选项会覆盖这些默认值。

> [!quote]- 英文原文
> The `JinferChatOptions` class holds the generation options for a request. On startup, the options built from the `spring.ai.jinfer.chat` properties become the defaults. Options passed with a request override them.

| 选项 | 描述 |
| --- | --- |
| `temperature`、`topP`、`topK`、`maxTokens`、`stopSequences` | 标准的 Spring AI `ChatOptions`。 |
| `toolCallbacks`、`toolContext` | 标准的 Spring AI 工具调用选项。 |
| `seed` | 采样种子。 |
| `minP` | min-p 截断值。 |
| `thinking` | 打开或关闭推理。 |
| `maxReasoningTokens` | 推理 token 的最大数量。`-1` 取消限制。 |
| `reasoningCutoffMessage` | 达到推理限制时插入的文本。 |
| `timeout` | 生成的时间上限。 |
| `outputSchema` | 回复必须符合的 JSON schema。jinfer 在采样 token 时会强制执行该约束。请参阅[[Quixotic AI Jinfer (Community) Chat#结构化输出（Structured Output）\|结构化输出]]。 |
| `grammar` | 回复必须符合的原始 [GBNF 语法](https://github.com/ggml-org/llama.cpp/blob/master/grammars/README.md)。它不能与 `outputSchema` 同时使用。 |
| `outputModalities` | 回复可以包含的模态，由 `Modality.TEXT` 和 `Modality.AUDIO` 指定。请参阅[[Quixotic AI Jinfer (Community) Chat#语音回复（Spoken Replies）\|语音回复]]。 |

> [!quote]- 英文原文
> | Option | Description |
> | --- | --- |
> | `temperature`, `topP`, `topK`, `maxTokens`, `stopSequences` | The standard Spring AI `ChatOptions`. |
> | `toolCallbacks`, `toolContext` | The standard Spring AI tool-calling options. |
> | `seed` | The sampling seed. |
> | `minP` | The min-p cutoff. |
> | `thinking` | Turns reasoning on or off. |
> | `maxReasoningTokens` | The maximum number of reasoning tokens. `-1` removes the limit. |
> | `reasoningCutoffMessage` | The text inserted when the reasoning limit is reached. |
> | `timeout` | The generation time limit. |
> | `outputSchema` | A JSON schema the reply must conform to. jinfer enforces it while sampling tokens. See [[Quixotic AI Jinfer (Community) Chat#结构化输出（Structured Output）\|Structured Output]]. |
> | `grammar` | A raw [GBNF grammar](https://github.com/ggml-org/llama.cpp/blob/master/grammars/README.md) the reply must conform to. It cannot be combined with `outputSchema`. |
> | `outputModalities` | What the reply may be made of, as `Modality.TEXT` and `Modality.AUDIO`. See [[Quixotic AI Jinfer (Community) Chat#语音回复（Spoken Replies）\|Spoken Replies]]. |

```java
ChatResponse response = chatModel.call(
    new Prompt("Generate the names of 5 famous pirates.",
        JinferChatOptions.builder()
            .temperature(0.4)
            .maxTokens(256)
            .seed(42L)
            .build()));
```

某些选项会被拒绝，而不是被静默忽略：

- 不支持 `frequencyPenalty` 和 `presencePenalty`。

- 与已加载模型不同的按请求 `model` 会失败。每个 `JinferChatModel` 实例只绑定到一个 GGUF 文件。

- 超出范围的采样值会导致失败，错误消息中会指出相应选项的名称。

> [!quote]- 英文原文
> Some options are rejected instead of being silently ignored:
>
> - `frequencyPenalty` and `presencePenalty` are not supported.
>
> - A per-request `model` that differs from the loaded model fails. Each `JinferChatModel` instance is bound to one GGUF file.
>
> - Out-of-range sampling values fail with a message that names the option.

## 工具调用（Tool Calling）

`JinferChatModel` 同时支持阻塞式和流式工具调用。模型会请求工具调用，Spring AI 的 `ToolCallingAdvisor` 负责执行这些调用并将结果发回。jinfer 已通过 Spring AI 可复用的工具调用 advisor 测试套件验证。

> [!quote]- 英文原文
> `JinferChatModel` supports tool calling, both blocking and streaming. The model requests tool calls, and Spring AI’s `ToolCallingAdvisor` runs them and sends the results back. jinfer is verified against Spring AI’s reusable tool-calling advisor test suite.

```java
class WeatherTools {

    @Tool(description = "Get the current weather for a city")
    String weather(@ToolParam(description = "City name, for example Paris") String city) {
        return "18C, sunny in " + city;
    }
}

String answer = ChatClient.create(chatModel)
    .prompt("What's the weather in Paris?")
    .tools(new WeatherTools())
    .call()
    .content();
```

请求中的每个工具都必须具有唯一名称，并且每个工具结果都必须恰好对应对话中较早的一次工具调用。在裁剪对话历史时，请将工具调用及其结果保留在一起。

> [!quote]- 英文原文
> Each tool in a request must have a unique name, and each tool result must answer exactly one earlier tool call in the conversation. When you trim the history of a conversation, keep the tool calls and their results together.

> [!tip] 提示
> 小模型调用工具的可靠性差异很大。在多步工具调用循环中，`LiquidAI/LFM2.5-8B-A1B-GGUF:Q8_0`（一个约有 10 亿活跃参数的混合专家模型）表现良好。将温度设为 `0.0` 可以让循环更具可重复性。

> [!quote]- 英文原文
> Small models vary a lot in how reliably they call tools. In multi-step tool loops, `LiquidAI/LFM2.5-8B-A1B-GGUF:Q8_0` (a mixture-of-experts model with about 1B active parameters) performs well. A temperature of `0.0` makes the loop more repeatable.

对于大多数应用，请按照[[Tool Calling|工具调用]]中的说明，将 `ChatClient` 与自动注册的 `ToolCallingAdvisor` 一起使用。若要自行驱动该循环，请参阅 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor`, as described in [[Tool Calling]]. To drive the loop yourself, see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

## 结构化输出（Structured Output）

`JinferChatOptions` 实现了 `StructuredOutputChatOptions`，因此 jinfer 支持[[Provider-Native Structured Output|原生结构化输出]]。jinfer 会将 JSON schema 编译成语法，并在采样时屏蔽所有会破坏该语法的 token。因此，除非 token 上限、超时或取消操作提前中断回复，否则输出始终可以解析，并且始终符合该 schema。如果 schema 使用了语法无法执行的约束——例如 `number` 的边界（支持 `integer` 的边界）、`pattern`、`allOf`、`uniqueItems`，或取值不是 `false` 的 `additionalProperties`——它会被拒绝，并在消息中指明对应的关键字。

> [!quote]- 英文原文
> `JinferChatOptions` implements `StructuredOutputChatOptions`, so jinfer supports [[Provider-Native Structured Output|native structured output]]. jinfer compiles the JSON schema into a grammar and masks every token that would break it during sampling. As a result, the output always parses and always matches the schema, unless the token limit, the timeout or a cancellation cuts the reply short. A schema that uses a constraint the grammar cannot enforce, such as bounds on a `number` (bounds on an `integer` are supported), `pattern`, `allOf`, `uniqueItems`, or `additionalProperties` other than `false`, is rejected with a message that names the keyword.

```java
record Incident(String severity, String summary, boolean pageOnCall) {}

Incident incident = ChatClient.create(chatModel)
    .prompt("""
        Extract this incident as a JSON object with severity (low, medium or high),
        summary (one short sentence) and pageOnCall (a boolean).
        Checkout has returned HTTP 503 for ten minutes. Page the on-call engineer.
        """)
    .call()
    .entity(Incident.class, ChatClient.EntityParamSpec::useProviderStructuredOutput);
```

> [!note] 说明
> jinfer 不会在提示词中重复该 schema。使用 `useProviderStructuredOutput` 时，请自行描述任务和期望的字段。不使用 `useProviderStructuredOutput` 时，Spring AI 默认的 `BeanOutputConverter` 会改为在提示词中添加格式说明，此时输出不受语法约束。

> [!quote]- 英文原文
> jinfer does not repeat the schema in the prompt. With `useProviderStructuredOutput`, describe the task and the expected fields yourself. Without `useProviderStructuredOutput`, Spring AI’s default `BeanOutputConverter` adds format instructions to the prompt instead, and the output is not grammar-constrained.

如果要用任意形状而不是 JSON schema 来约束回复，请传入 GBNF 语法：

> [!quote]- 英文原文
> To constrain the reply to an arbitrary shape instead of a JSON schema, pass a GBNF grammar:

```java
String grammar = """
    root ::= "yes" | "no"
    """;

String answer = ChatClient.create(chatModel)
    .prompt("Is Paris the capital of France? Answer yes or no.")
    .options(JinferChatOptions.builder().grammar(grammar))
    .call()
    .content();
```

## 推理（思考）（Reasoning (Thinking)）

对于先推理再回答的模型（例如 Qwen 3.5、gpt-oss 和 Nemotron-H），jinfer 会将推理与答案分开保存：

- 推理是 `AssistantMessage` 中的一个 `ReasoningPart`，位于文本和工具调用之前，并由 `getReasoning()` 返回。`getText()` 只返回答案。当该消息作为对话历史发回时，推理内容会再次包含在内。

- 在流式输出中，推理会以 `ReasoningPart` 数据块的形式到达，并与文本数据块分开，因此 `ChatClient` 和 `MessageAggregator` 会将其排除在内容之外。

- 原生用量信息会报告有多少补全 token 花在了推理上。请参阅[[Quixotic AI Jinfer (Community) Chat#用量与响应元数据（Usage and Response Metadata）|用量与响应元数据]]。

> [!quote]- 英文原文
> For models that reason before answering, such as Qwen 3.5, gpt-oss and Nemotron-H, jinfer keeps the reasoning separate from the answer:
>
> - The reasoning is a `ReasoningPart` of the `AssistantMessage`, placed before the text and the tool calls, and returned by `getReasoning()`. `getText()` returns only the answer. When the message is sent back as conversation history, the reasoning is included again.
>
> - In a stream, the reasoning arrives as `ReasoningPart` chunks, separate from the text chunks, so `ChatClient` and `MessageAggregator` keep it out of the content.
>
> - The native usage reports how many completion tokens were spent on reasoning. See [[Quixotic AI Jinfer (Community) Chat#用量与响应元数据（Usage and Response Metadata）|Usage and Response Metadata]].

```java
ChatResponse response = chatModel.call(new Prompt("How many r's are in strawberry?",
    JinferChatOptions.builder().maxReasoningTokens(512).build()));

AssistantMessage message = response.getResult().getOutput();
String reasoning = message.getReasoning().stream()
    .map(ReasoningPart::text)
    .collect(Collectors.joining());
String answer = message.getText();
```

对于支持关闭推理的模板，可使用 `thinking(false)` 将其关闭；对于始终进行推理的模型，可使用 `maxReasoningTokens` 限制推理长度。

> [!quote]- 英文原文
> Use `thinking(false)` to turn reasoning off for templates that support it, and `maxReasoningTokens` to limit it for models that always reason.

`ChatClient.stream().content()` 只返回答案文本。若要展示流式输出中的推理内容，请从每个数据块中读取 `getReasoning()`：

> [!quote]- 英文原文
> `ChatClient.stream().content()` returns only the answer text. To show the reasoning as it streams, read `getReasoning()` from each chunk:

```java
Flux<String> reasoning = chatClient.prompt("How many r's are in strawberry?")
    .stream()
    .chatResponse()
    .filter(r -> r.getResult() != null)
    .flatMapIterable(r -> r.getResult().getOutput().getReasoning())
    .map(ReasoningPart::text);
```

## 对话记忆（Conversation Memory）

该 starter 配置了 Spring AI 的[[Session API|会话记忆]]。使用自动配置的 `SessionService` bean 注册一次会话 advisor，并在每次调用时指定会话名称：

> [!quote]- 英文原文
> The starter configures Spring AI’s [[Session API|session memory]]. Register the session advisors once with the auto-configured `SessionService` bean, and name the session on every call:

```java
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
    .build();

chatClient.prompt("My name is Ada.")
    .advisors(SessionAdvisors.session("s1"))
    .call()
    .content();

String name = chatClient.prompt("What is my name?")
    .advisors(SessionAdvisors.session("s1"))
    .call()
    .content();
```

回复会按原样存储在会话中，包括推理和工具调用。因此，只要该状态仍在内存中保留的 `spring.ai.jinfer.chat.retained-sessions` 个状态之内，后续轮次就会扩展保留的对话状态，并且只处理新消息。[[Compaction|压缩]]会重写对话的开头，因此压缩之后的轮次不会复用保留的状态。

> [!quote]- 英文原文
> Replies are stored in the session as they came, reasoning and tool calls included. A follow-up turn therefore extends a retained conversation state and processes only the new messages, as long as that state is still among the `spring.ai.jinfer.chat.retained-sessions` states kept in memory. [[Compaction]] rewrites the start of the conversation, so the turn after it does not reuse the retained state.

## 多模态（Multimodal）

当已加载的模型支持相应输入类型时，jinfer 可通过 Spring AI 的 `Media` 类型接受图像、音频和视频。按照 llama.cpp 的 `mmproj` 约定，多模态模型需要将其投影器配置为 `media` 伴随组件：

> [!quote]- 英文原文
> jinfer accepts images, audio and video through Spring AI’s `Media` type, when the loaded model supports that input type. Following the llama.cpp `mmproj` convention, a multimodal model needs its projector configured as the `media` companion:

```yaml
spring:
  ai:
    jinfer:
      chat:
        model: LiquidAI/LFM2.5-VL-3B-GGUF:Q8_0
        companions:
          media: LiquidAI/LFM2.5-VL-3B-GGUF/mmproj-LFM2.5-VL-3B-Q8_0.gguf
```

**`MediaPart` 选项卡**

```java
var userMessage = UserMessage.builder()
    .part(TextPart.of("Describe this image in one sentence."))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, new ClassPathResource("/multimodal.test.png"))))
    .build();

String description = ChatClient.create(chatModel)
    .prompt()
    .messages(userMessage)
    .call()
    .content();
```

**`media(…​)` 选项卡**

```java
String description = ChatClient.create(chatModel)
    .prompt()
    .user(u -> u.text("Describe this image in one sentence.")
                .media(MimeTypeUtils.IMAGE_PNG, new ClassPathResource("/multimodal.test.png")))
    .call()
    .content();
```

媒体在本地解码并转换为模型嵌入。jinfer 在推理期间绝不会从网络获取媒体。图像和音频在 `PATH` 中存在 `ffmpeg` 时由 `ffmpeg` 解码，否则使用 JDK 的 ImageIO 和 `javax.sound`，后者支持的格式较少：例如 MP3 就需要 `ffmpeg`。音频始终解码为 16 kHz 单声道 PCM。视频必须通过带有 `file:` URI 的 `new Media(mimeType, uri)` 传入：不接受内联的视频字节和远程 URL。视频帧通过 `ffmpeg` 采样。默认在视频中均匀采样 32 帧。若要改变帧的选择方式，请声明一个 `VideoSampler` bean。

> [!quote]- 英文原文
> Media is decoded locally and turned into model embeddings. jinfer never fetches media from the network during inference. Images and audio are decoded with `ffmpeg` when it is on the `PATH`, and otherwise with the JDK’s ImageIO and `javax.sound`, which read fewer formats: MP3, for example, needs `ffmpeg`. Audio is always decoded to 16 kHz mono PCM. Video must be passed as `new Media(mimeType, uri)` with a `file:` URI: inline video bytes and remote URLs are rejected. Video frames are sampled through `ffmpeg`. The default samples 32 frames uniformly across the video. To change how frames are selected, declare a `VideoSampler` bean.

Gemma 4 支持图像、音频和视频输入。LFM3-Omni 支持图像和音频输入。LFM2.5-VL、LFM3-VL、Qwen 3.5 和 Ternary Bonsai 2 支持图像输入。

> [!quote]- 英文原文
> Gemma 4 supports image, audio and video input. LFM3-Omni supports image and audio input. LFM2.5-VL, LFM3-VL, Qwen 3.5 and Ternary Bonsai 2 support image input.

## 语音回复（Spoken Replies）

将 LFM3-Omni 的投影器配置为 `media` 伴随组件后，它就能以语音作答。`outputModalities` 选项控制这一行为：未设置时仅返回文本；`TEXT` 和 `AUDIO` 会返回语音回复及其文字转录；仅 `AUDIO` 则只返回语音，不附带转录。由该选项决定，而不是由提示词决定。语音是与转录并排的一个 `audio/wav` 类型的 `MediaPart`；`call` 会返回完整语音，而 `stream` 会为每段语音返回一个部分。

> [!quote]- 英文原文
> LFM3-Omni, with its projector configured as the `media` companion, can answer in speech. The `outputModalities` option controls it: unset gives text only, `TEXT` and `AUDIO` give a spoken reply with its transcript, and `AUDIO` alone gives speech without one. The option decides, never the prompt. The speech is a `MediaPart` of type `audio/wav` next to the transcript, returned whole by `call` and as one part per stretch of speech by `stream`.

```yaml
spring:
  ai:
    jinfer:
      chat:
        model: LiquidAI/LFM3-Omni-2B-GGUF:Q8_0
        companions:
          media: LiquidAI/LFM3-Omni-2B-GGUF/mmproj-LFM3-Omni-2B-F16.gguf
        output-modalities: text,audio
```

```java
ChatResponse response = chatModel.call(new Prompt(List.of(
    new SystemMessage("Respond with interleaved text and audio."),
    new UserMessage("What is the capital of France?"))));

AssistantMessage reply = response.getResult().getOutput();
String transcript = reply.getText();
for (MessagePart part : reply.getParts()) {
    if (part instanceof MediaPart speech) {
        Files.write(Path.of("reply.wav"), speech.media().getDataAsByteArray());
    }
}
```

该系统消息是 LiquidAI 的语音聊天提示词，用于塑造简短的口语回答。它不会开启语音输出，而且在其作用下，纯文本回复可能会在句子中途停止，因此请只在需要语音回答的请求中发送它。

> [!quote]- 英文原文
> The system message is LiquidAI’s voice-chat prompt, which shapes short spoken answers. It does not switch speech on, and a text-only reply under it can stop mid-sentence, so send it only with requests that speak.

`Modality` 即 `com.qxotic.jinfer.chat.Modality`。在请求的 `JinferChatOptions` 上使用同一选项，可以仅为该请求开启或关闭语音。语音回复不会进行推理，因此允许音频会关闭 `thinking`。语音回复不能使用工具或语法，此类请求会以 `IllegalArgumentException` 失败。没有语音能力的模型会以文本形式响应 `TEXT` 和 `AUDIO`，并拒绝仅 `AUDIO`。在流式输出中，音频数据块不会被聚合：`ChatClient.stream().content()` 返回文字转录，`ChatModel.stream` 的订阅者则会收集各个音频部分，每一部分都是一个独立的 WAV 音频片段。

> [!quote]- 英文原文
> `Modality` is `com.qxotic.jinfer.chat.Modality`. The same option on a request’s `JinferChatOptions` opens or closes the voice for that request alone. A spoken reply does not reason, so allowing audio turns `thinking` off. A spoken reply cannot use tools or a grammar, and such a request fails with an `IllegalArgumentException`. A model without a voice answers `TEXT` and `AUDIO` in text, and rejects `AUDIO` alone. In a stream, the audio chunks are not aggregated: `ChatClient.stream().content()` returns the transcript, and a subscriber to `ChatModel.stream` collects the audio parts, each a WAV clip of its own.

## 提示词缓存（Prompt Caching）

jinfer 以三种方式复用之前计算过的模型状态（KV 缓存）：

- **共享前缀。** `withCachedPrompt(messages, tools)` 返回模型的一个视图，该视图带有固定前缀，例如较长的系统提示词、工具定义或少样本示例。前缀只处理一次，之后通过该视图发出的每个请求都从这份已保存的状态开始。

- **对话复用。** `spring.ai.jinfer.chat.retained-sessions` 将已完成的对话保留在内存中，因此后续轮次只需处理新消息。

- **持久化缓存。** `saveCachedPrompts(path)` 将已定义的前缀写入 `.jkv` 文件。另一个进程可以使用 `spring.ai.jinfer.chat.prompt-cache`（或构建器上的 `promptCache(path)`）加载该文件，从而完全跳过前缀的处理。

> [!quote]- 英文原文
> jinfer reuses previously computed model state (the KV cache) in three ways:
>
> - **Shared prefixes.** `withCachedPrompt(messages, tools)` returns a view of the model with a fixed prefix, such as a long system prompt, tool definitions or few-shot examples. The prefix is processed once, and every request through the view starts from that saved state.
>
> - **Conversation reuse.** `spring.ai.jinfer.chat.retained-sessions` keeps finished conversations in memory, so a follow-up turn only processes the new messages.
>
> - **Persistent caches.** `saveCachedPrompts(path)` writes the defined prefixes to a `.jkv` file. Another process can load that file with `spring.ai.jinfer.chat.prompt-cache` (or `promptCache(path)` on the builder) and skip processing the prefix entirely.

```java
List<Message> instructions = List.of(new SystemMessage(
    "You are a support assistant for AcmeCloud. Answer in one sentence."));

JinferChatModel support = jinferChatModel.withCachedPrompt(instructions, List.of());
support.call("How do I reset my password?"); // the instructions are already in the cache

jinferChatModel.saveCachedPrompts(Path.of("personas.jkv"));
```

缓存绝不会改变输出：使用缓存的请求产生的 token 与不使用缓存的请求完全相同。视图与其基础模型共享生命周期，因此应关闭基础模型，而不是关闭视图。使用缓存时，复用的 token 数量会通过 `Usage.getCacheReadInputTokens()` 报告。

> [!quote]- 英文原文
> Caching never changes the output: a cached request produces exactly the same tokens as an uncached one. A view shares the lifetime of its base model, so close the base model, not the view. When the cache is used, the number of reused tokens is reported in `Usage.getCacheReadInputTokens()`.

## 推测解码（Speculative Decoding）

自带草稿头的模型（例如 Gemma 4 和 Qwen 3.5）可以将其用于推测解码。推测功能默认关闭：设置 `spring.ai.jinfer.chat.speculation-depth` 即可开启。对于 Gemma 4，还需将草稿头配置为 `speculation` 伴随组件：

> [!quote]- 英文原文
> Models that come with a draft head, such as Gemma 4 and Qwen 3.5, can use it for speculative decoding. Speculation is off by default: set `spring.ai.jinfer.chat.speculation-depth` to turn it on. For Gemma 4, also configure the draft head as the `speculation` companion:

```yaml
spring:
  ai:
    jinfer:
      chat:
        model: unsloth/gemma-4-E2B-it-GGUF:Q8_0
        companions:
          speculation: unsloth/gemma-4-E2B-it-GGUF/MTP/mtp-gemma-4-E2B-it-Q8_0.gguf
        speculation-depth: 4
```

加速幅度取决于草稿头预测文本的效果。jinfer 在 16 核 CPU 上测得 Gemma 4 E2B 处理列表时约为 2.0 倍、代码约为 1.7 倍，而散文约为 0.9 倍，即出现减速。请在你自己的工作负载上检查收益。原生用量信息会报告草拟的 token 数量和被接受的 token 数量。

> [!quote]- 英文原文
> The speed-up depends on how well the draft head predicts the text. jinfer measured Gemma 4 E2B on a 16-core CPU at about 2.0x for lists, 1.7x for code, and 0.9x, a slowdown, for prose. Check the gain on your own workload. The native usage reports the drafted and accepted token counts.

## 用量与响应元数据（Usage and Response Metadata）

`ChatResponse` 元数据包含：

- `Usage.getPromptTokens()` 和 `getCompletionTokens()`，由模型的实际分词器计数，而非估算。

- `Usage.getCacheReadInputTokens()`，即从缓存恢复的提示词 token 数量。对于未使用缓存的请求，该值为 `null`。

- `Usage.getNativeUsage()`，一个 `JinferChatModel.JinferUsage` 记录，包含提示词与解码耗时（`promptNanos`、`predictedNanos`）、推理 token 数量（`reasoningTokens`）、为提示词提供服务的缓存层级（`servedFrom`），以及推测解码计数器（`speculatedDrafted`、`speculatedAccepted`、`speculatedForwards`）。

- `prompt-eval-duration` 和 `eval-duration` 元数据项。

- 结束原因，取值为 `stop`、`length`、`tool_calls` 或 `other`。

> [!quote]- 英文原文
> The `ChatResponse` metadata contains:
>
> - `Usage.getPromptTokens()` and `getCompletionTokens()`, counted by the model’s real tokenizer, not estimated.
>
> - `Usage.getCacheReadInputTokens()`, the number of prompt tokens restored from the cache. It is `null` for requests that did not use the cache.
>
> - `Usage.getNativeUsage()`, a `JinferChatModel.JinferUsage` record with the prompt and decode timings (`promptNanos`, `predictedNanos`), the reasoning token count (`reasoningTokens`), the cache tier that served the prompt (`servedFrom`), and the speculative decoding counters (`speculatedDrafted`, `speculatedAccepted`, `speculatedForwards`).
>
> - The `prompt-eval-duration` and `eval-duration` metadata entries.
>
> - A finish reason of `stop`, `length`, `tool_calls` or `other`.

## 可观测性（Observability）

`JinferChatModel` 使用 `jinfer` 提供方名称记录 Spring AI 的标准聊天模型观测数据。自动配置使用应用程序的 `ObservationRegistry` 以及可选的 `ChatModelObservationConvention` bean。请参阅[[Observability#Chat 模型（Chat Model）|聊天模型可观测性]]。

> [!quote]- 英文原文
> `JinferChatModel` records Spring AI’s standard chat model observations, using the `jinfer` provider name. The auto-configuration uses the application’s `ObservationRegistry` and an optional `ChatModelObservationConvention` bean. See [[Observability#Chat 模型（Chat Model）|Chat Model observability]].

## 并发与资源（Concurrency and Resources）

一个 `JinferChatModel` 实例每次只处理一个请求：并发请求会在公平队列中等待。若要并行处理，请先用 `com.qxotic.jinfer.chat.Models.load(path, arena)` 将权重加载一次到你代码管理的 arena 中，再通过 `model(loaded)` 为每条处理管道构建一个 `JinferChatModel`。这些模型只共享权重，其他一切均不共享；每个模型都会额外占用一个上下文。请先关闭这些模型，再关闭 arena。

> [!quote]- 英文原文
> A `JinferChatModel` instance processes requests one at a time: concurrent requests wait in a fair queue. For parallel processing, load the weights once into an arena that your code manages with `com.qxotic.jinfer.chat.Models.load(path, arena)`, and build one `JinferChatModel` per pipeline with `model(loaded)`. The models share the weights and nothing else, and each one costs one extra context. Close the models before you close the arena.

模型会在内存中持有其权重、最多 `retained-sessions` 个对话状态，以及最大 2 GiB 的 KV 块缓存。请据此规划 JVM 主机的内存容量。`close()` 会阻塞，直到正在处理的请求全部完成，然后释放原生内存。

> [!quote]- 英文原文
> The model holds its weights in memory, up to `retained-sessions` conversation states, and a KV block cache of up to 2 GiB. Size the JVM host accordingly. `close()` blocks until in-flight requests have finished, then frees native memory.

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个使用 Java 25 和 Spring Boot 4.2 的新 Spring Boot 项目，添加[[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|自动配置]]中所述的依赖，传入 [[Quixotic AI Jinfer (Community) Chat#JVM 选项（JVM Options）|JVM 选项]]中所述的标志，并按照[[Quixotic AI Jinfer (Community) Chat#聊天属性（Chat Properties）|聊天属性]]的说明在 `application.yaml` 中配置模型。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project with Java 25 and Spring Boot 4.2, add the dependencies described in [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Auto-configuration]], pass the flags described in [[Quixotic AI Jinfer (Community) Chat#JVM 选项（JVM Options）|JVM Options]], and configure the model in `application.yaml` as shown in [[Quixotic AI Jinfer (Community) Chat#聊天属性（Chat Properties）|Chat Properties]].

```java
@RestController
class ChatController {

    private final ChatClient chatClient;

    ChatController(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @GetMapping("/ai/generate")
    String generate(@RequestParam(defaultValue = "Tell me a joke") String message) {
        return this.chatClient.prompt(message).call().content();
    }

    @GetMapping(value = "/ai/generateStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    Flux<String> generateStream(@RequestParam(defaultValue = "Tell me a joke") String message) {
        return this.chatClient.prompt(message).stream().content();
    }
}
```

## 手动配置（Manual Configuration）

如果不使用 Spring Boot 自动配置，请将 starter 替换为核心集成和 `ChatClient` API：

> [!quote]- 英文原文
> To use jinfer without Spring Boot auto-configuration, replace the starter with the core integration and the `ChatClient` API:

**Maven**

```xml
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-spring-ai</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-client-chat</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'com.qxotic:jinfer-spring-ai'
    implementation 'org.springframework.ai:spring-ai-client-chat'
}
```

保留[[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|自动配置]]中所述的各个 BOM 和模型系列依赖。

> [!quote]- 英文原文
> Keep the BOMs and the model family dependencies described in [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Auto-configuration]].

```java
try (var chatModel = JinferChatModel.builder()
        .model("LiquidAI/LFM2.5-1.2B-Instruct-GGUF:Q8_0")   // or .modelPath(Path.of("model.gguf"))
        .contextCapacity(8192)
        .options(JinferChatOptions.builder().maxTokens(512).build())
        .build()) {

    ChatResponse response = chatModel.call(new Prompt("What is the capital of France?"));

    // Or with streaming responses
    chatModel.stream(new Prompt("Write a haiku about rivers."))
        .doOnNext(r -> System.out.print(r.getResult().getOutput().getText()))
        .blockLast();
}
```

自行构建模型时，模型归你的应用程序所有：请使用 try-with-resources，或在关闭时将其关闭。使用 `companion(capability, ref)` 或 `companionPath(capability, path)` 配置伴随组件。

> [!quote]- 英文原文
> When you build the model yourself, your application owns it: use try-with-resources or close it at shutdown. Configure companions with `companion(capability, ref)` or `companionPath(capability, path)`.

## 相关页面（Related Pages）

- [[Quixotic AI Jinfer (Community) Embeddings|Quixotic AI 嵌入与重排序]]

- [[Quixotic AI Jinfer (Community) Decision|Quixotic AI 决策模型]]

- [[Quixotic AI Jinfer (Community) Text to Speech|Quixotic AI 文本转语音]]

- [[Quixotic AI Jinfer (Community) Transcription|Quixotic AI 转录]]

- [[Chat Models|聊天模型 API]]

- [示例：单个 JVM 中的本地 RAG](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-example-local-rag)

- [示例：自优化 advisor 中受语法约束的本地评审器](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-example-judge-advisor)

> [!quote]- 英文原文
> - [[Quixotic AI Jinfer (Community) Embeddings|Quixotic AI Embeddings and Reranking]]
>
> - [[Quixotic AI Jinfer (Community) Decision|Quixotic AI Decision Models]]
>
> - [[Quixotic AI Jinfer (Community) Text to Speech|Quixotic AI Text-to-Speech]]
>
> - [[Quixotic AI Jinfer (Community) Transcription|Quixotic AI Transcriptions]]
>
> - [[Chat Models|Chat Model API]]
>
> - [Example: local RAG in a single JVM](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-example-local-rag)
>
> - [Example: a local grammar-constrained judge in a self-refine advisor](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-example-judge-advisor)

**来源**：[Quixotic AI Chat](https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20
