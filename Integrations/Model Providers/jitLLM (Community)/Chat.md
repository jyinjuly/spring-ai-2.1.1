---
title: jitLLM 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/jitllm/chat.html
source_title: jitLLM Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# jitLLM 聊天（jitLLM Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[jitLLM](https://github.com/beehive-lab/jitllm) 在应用程序的 JVM 内运行 GGUF 模型，可以运行在 CPU 上，也可以通过 [TornadoVM](https://github.com/beehive-lab/TornadoVM) 运行在 GPU（CUDA、OpenCL 或 Metal）上。它不需要单独的推理服务器、Docker 容器或 Python 运行时：模型从本地文件加载，或者下载一次后缓存起来，生成过程在应用程序的 JVM 内完成。

> [!quote]- 英文原文
> [jitLLM](https://github.com/beehive-lab/jitllm) runs GGUF models inside your application’s JVM, on the CPU or, through [TornadoVM](https://github.com/beehive-lab/TornadoVM), on a GPU (CUDA, OpenCL or Metal). It does not use a separate inference server, Docker container or Python runtime: the model is loaded from a local file, or downloaded once and cached, and generation happens in your application’s JVM.

Spring AI 应用程序通过 `JitLlmChatModel` 使用 jitLLM，该类实现了 Spring AI 的 `ChatModel` 和 `StreamingChatModel` 接口。

> [!quote]- 英文原文
> Spring AI applications use jitLLM through the `JitLlmChatModel`, which implements Spring AI’s `ChatModel` and `StreamingChatModel` interfaces.

> [!note] 说明
> jitLLM 的 Spring AI 集成是由 jitLLM 项目维护的外部模块，不属于 Spring AI 代码仓库。它的构件会在每个 jitLLM 版本发布时一并发布到 Maven Central，位于 `io.github.beehive-lab` 组下。最新详情请参阅 [jitLLM Spring AI README](https://github.com/beehive-lab/jitllm/tree/main/spring-ai)。

> [!quote]- 英文原文
> The jitLLM Spring AI integration is an external module maintained by the jitLLM project, not part of the Spring AI repository. Its artifacts are published to Maven Central under the `io.github.beehive-lab` group, with each jitLLM release. See the [jitLLM Spring AI README](https://github.com/beehive-lab/jitllm/tree/main/spring-ai) for the latest details.

## 前提条件（Prerequisites）

- **Java 21 或更高版本。** jitLLM 使用了仍处于孵化阶段的 Vector API，因此运行它的每个 JVM 都需要 `--add-modules jdk.incubator.vector`，在 JDK 21 上还需要 `--enable-preview`。

- **Spring Boot 4.2 和 Spring AI 2.1。** jitLLM `3.1.1` 是首个包含该集成的版本，它针对 Spring Boot `4.2.0` 和 Spring AI `2.1.0` 构建并测试。

- **一个 GGUF 模型**（FP16、Q8_0 或 Q4_0），属于 jitLLM 支持的模型系列，例如 Llama 3、Mistral、Qwen 2.5 和 3、Phi-3、IBM Granite、Gemma 4 或 DeepSeek-R1-Distill。

- **仅在 GPU 上运行时需要：** 适用于你所用的 JDK 系列和 GPU 后端的 [TornadoVM SDK](https://www.tornadovm.org/downloads)，也可以通过 SDKMAN! 安装（`sdk install tornadovm`）。

> [!quote]- 英文原文
> - **Java 21 or later.** jitLLM uses the incubating Vector API, so every JVM that runs it needs `--add-modules jdk.incubator.vector`, and on JDK 21 also `--enable-preview`.
>
> - **Spring Boot 4.2 and Spring AI 2.1.** jitLLM `3.1.1`, the first release with the integration, is built and tested against Spring Boot `4.2.0` and Spring AI `2.1.0`.
>
> - **A GGUF model** (FP16, Q8_0 or Q4_0) of a family jitLLM supports, such as Llama 3, Mistral, Qwen 2.5 and 3, Phi-3, IBM Granite, Gemma 4 or DeepSeek-R1-Distill.
>
> - **For the GPU only:** a [TornadoVM SDK](https://www.tornadovm.org/downloads) for your JDK line and GPU backend, also available through SDKMAN! (`sdk install tornadovm`).

不需要 API 密钥，也不需要外部服务。

> [!quote]- 英文原文
> No API key or external service is required.

每个 jitLLM 版本都提供两种 JDK 系列：适用于 JDK 22 及更高版本的 `<version>-jdk22plus`，以及适用于 JDK 21 的 `<version>-jdk21`。请对所有 jitLLM 构件使用相同的后缀：每条系列都依赖同一系列对应的 jitLLM。

> [!quote]- 英文原文
> Each jitLLM release comes in two JDK lines: `<version>-jdk22plus` for JDK 22 and newer, and `<version>-jdk21` for JDK 21. Use the same suffix for every jitLLM artifact: each line depends on the jitLLM of the same line.

## 自动配置（Auto-configuration）

jitLLM 的 Spring Boot starter 为聊天模型提供自动配置。先导入 Spring AI BOM，然后添加 starter：

> [!quote]- 英文原文
> The jitLLM Spring Boot starter provides auto-configuration for the chat model. Import the Spring AI BOM, then add the starter:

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
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>io.github.beehive-lab</groupId>
        <artifactId>jitllm-spring-ai-spring-boot-starter</artifactId>
        <version>3.1.1-jdk22plus</version> <!-- 3.1.1-jdk21 on JDK 21 -->
    </dependency>
</dependencies>
```

**Gradle**

```groovy
dependencies {
    implementation platform('org.springframework.ai:spring-ai-bom:2.1.0')
    implementation 'io.github.beehive-lab:jitllm-spring-ai-spring-boot-starter:3.1.1-jdk22plus'
}
```

该 starter 还会引入 `spring-ai-client-chat`，以及针对 `ChatClient.Builder`、工具调用和聊天记忆的自动配置。

> [!quote]- 英文原文
> The starter also brings in `spring-ai-client-chat` and the auto-configuration for `ChatClient.Builder`, tool calling and chat memory.

jitLLM 把 TornadoVM 交给 TornadoVM SDK 提供，`tornado` 启动器会把它放到模块路径上。它的 CPU 路径仍然使用 TornadoVM 的数组类型，因此，如果应用程序在没有 SDK 的情况下在 CPU 上运行，就还需要 `tornado-api`，其版本应来自 jitLLM 构建时所基于的 TornadoVM 版本，作用域为 `runtime`：

> [!quote]- 英文原文
> jitLLM leaves TornadoVM to the TornadoVM SDK, which the `tornado` launcher puts on the module path. Its CPU path still uses TornadoVM’s array types, so an application that runs on the CPU without the SDK also needs `tornado-api` from the TornadoVM release jitLLM was built against, with `runtime` scope:

```xml
<dependency>
    <groupId>io.github.beehive-lab</groupId>
    <artifactId>tornado-api</artifactId>
    <version>8.2.0-jdk22plus</version> <!-- 8.2.0-jdk21 on JDK 21 -->
    <scope>runtime</scope>
</dependency>
```

当应用程序通过 TornadoVM 运行时，不要添加它：SDK 已经提供了。

> [!quote]- 英文原文
> Do not add it when the application runs through TornadoVM: the SDK already provides it.

> [!tip] 提示
> 对于从 [start.spring.io](https://start.spring.io) 生成的 Spring Boot 项目，请选择 Java 21 或更高版本以及 Spring Boot 4.2，并且不要添加 Spring AI 模型 starter。那里没有列出 jitLLM，因此上面这些依赖需要你手动添加。

> [!quote]- 英文原文
> For a Spring Boot project generated from [start.spring.io](https://start.spring.io), select Java 21 or later and Spring Boot 4.2, and do not add a Spring AI model starter. jitLLM is not listed there, so you add the dependencies above by hand.

### 聊天属性（Chat Properties）

> [!note] 说明
> 当设置了 `spring.ai.jitllm.chat.model-path` 或 `spring.ai.jitllm.chat.model-url`，并且 `spring.ai.model.chat` 为 `jitllm` 或未设置时，聊天自动配置就会启用。
>
> 要禁用它，请将 `spring.ai.model.chat` 设为任何其他值，例如 `none`。

> [!quote]- 英文原文
> The chat auto-configuration is enabled when `spring.ai.jitllm.chat.model-path` or `spring.ai.jitllm.chat.model-url` is set, and `spring.ai.model.chat` is either `jitllm` or not set.
>
> To disable it, set `spring.ai.model.chat` to any other value, for example `none`.

前缀 `spring.ai.jitllm.chat` 是 jitLLM 聊天模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.jitllm.chat` is the property prefix for the jitLLM chat model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.chat` | 选择聊天提供方。将其设为 `jitllm`。 | - |
| `spring.ai.jitllm.chat.model-path` | 要加载的 GGUF 模型文件。请设置此项或 `model-url`。 | - |
| `spring.ai.jitllm.chat.model-url` | 要下载一次的 GGUF 模型，下载后放入缓存目录：可以是 `https` URL，也可以是 `hf://<owner>/<repository>/<file>.gguf`，用于 Hugging Face 仓库 `main` 分支上的文件。请设置此项或 `model-path`。 | - |
| `spring.ai.jitllm.chat.cache-directory` | 下载的模型存放的位置。 | `~/.cache/jitllm/models` |
| `spring.ai.jitllm.chat.hugging-face-token` | Hugging Face 访问令牌，用于受限（gated）或私有模型。它只会发送给 Hugging Face，用于 `hf://` 的 `model-url`。 | - |
| `spring.ai.jitllm.chat.thinking` | 具有推理阶段的模型（例如 Qwen 3）是否使用推理：`default`（模型自身行为）、`enabled` 或 `disabled`。无法表示该控制的模型会拒绝 `enabled` 和 `disabled`。 | `default` |
| `spring.ai.jitllm.chat.model-name` | 响应元数据中报告的模型名称。 | 模型文件名 |
| `spring.ai.jitllm.chat.on-gpu` | 通过 TornadoVM 在 GPU 上运行。必须使用 `-Duse.tornadovm=true` 通过 TornadoVM 启动 JVM。使用哪个后端取决于 SDK 提供了什么。 | `false` |
| `spring.ai.jitllm.chat.context-length` | 要分配的上下文长度，以 token 为单位。`0` 表示使用模型自身的值。 | `0` |
| `spring.ai.jitllm.chat.max-tokens` | 要生成的最大 token 数。 | `512` |
| `spring.ai.jitllm.chat.temperature` | 采样温度。 | `0.1` |
| `spring.ai.jitllm.chat.top-p` | 核采样的概率质量。 | `0.95` |
| `spring.ai.jitllm.chat.seed` | 采样种子。 | - |
| `spring.ai.jitllm.chat.stop-sequences` | 在输出中出现时会停止生成的序列。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Selects the chat provider. Set it to `jitllm`. | - |
> | spring.ai.jitllm.chat.model-path | The GGUF model file to load. Set this or `model-url`. | - |
> | spring.ai.jitllm.chat.model-url | The GGUF model to download, once, into the cache directory: an `https` URL, or `hf://<owner>/<repository>/<file>.gguf` for a file on a Hugging Face repository’s `main` branch. Set this or `model-path`. | - |
> | spring.ai.jitllm.chat.cache-directory | Where downloaded models are kept. | `~/.cache/jitllm/models` |
> | spring.ai.jitllm.chat.hugging-face-token | A Hugging Face access token, for gated or private models. It is sent only to Hugging Face, for an `hf://` `model-url`. | - |
> | spring.ai.jitllm.chat.thinking | Whether a model with a reasoning phase, such as Qwen 3, uses it: `default` (the model’s own behavior), `enabled` or `disabled`. A model that cannot represent the control rejects `enabled` and `disabled`. | `default` |
> | spring.ai.jitllm.chat.model-name | The model name reported in response metadata. | The model file name |
> | spring.ai.jitllm.chat.on-gpu | Run on a GPU through TornadoVM. The JVM must be started through TornadoVM with `-Duse.tornadovm=true`. The backend is whichever one the SDK provides. | `false` |
> | spring.ai.jitllm.chat.context-length | The context length to allocate, in tokens. `0` uses the model’s own. | `0` |
> | spring.ai.jitllm.chat.max-tokens | The maximum number of tokens to generate. | `512` |
> | spring.ai.jitllm.chat.temperature | The sampling temperature. | `0.1` |
> | spring.ai.jitllm.chat.top-p | The nucleus sampling probability mass. | `0.95` |
> | spring.ai.jitllm.chat.seed | The sampling seed. | - |
> | spring.ai.jitllm.chat.stop-sequences | Sequences that stop generation when they appear in the output. | - |

`topK`、`frequencyPenalty` 和 `presencePenalty` 会被 `ChatOptions` 接受，但会被忽略：jitLLM 的采样器不支持它们。

> [!quote]- 英文原文
> `topK`, `frequencyPenalty` and `presencePenalty` are accepted in `ChatOptions` but ignored: jitLLM’s sampler does not support them.

> [!tip] 提示
> 采样属性（`max-tokens`、`temperature`、`top-p`、`seed`、`stop-sequences`）可以在每次请求时用 `JitLlmChatOptions` 覆盖。其他属性在加载模型时确定。

> [!quote]- 英文原文
> The sampling properties (`max-tokens`, `temperature`, `top-p`, `seed`, `stop-sequences`) can be overridden per request with `JitLlmChatOptions`. The others are fixed when the model is loaded.

## 下载模型（Downloading Models）

除了使用本地文件，也可以指定要下载的模型：

> [!quote]- 英文原文
> Instead of a local file, name a model to download:

```properties
spring.ai.jitllm.chat.model-url=hf://unsloth/Qwen3-0.6B-GGUF/Qwen3-0.6B-Q8_0.gguf
```

文件会在启动时下载到 `<cache-directory>/<owner>/<repository>/<file>`（如果是 `https` URL，则为 `<cache-directory>/<host>/<path>`），之后的启动会使用缓存副本。下载内容会先写入 `.part` 文件，完成之后才会移动到目标位置。

> [!quote]- 英文原文
> The file is downloaded at startup into `<cache-directory>/<owner>/<repository>/<file>` (or `<cache-directory>/<host>/<path>` for an `https` URL), and later starts use the cached copy. A download is written to a `.part` file and moved into place only once complete.

## 运行时选项（Runtime Options）

`JitLlmChatOptions` 提供按请求设置的选项：

> [!quote]- 英文原文
> `JitLlmChatOptions` provides the per-request options:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the names of 5 famous pirates.",
        JitLlmChatOptions.builder()
            .temperature(0.4)
            .maxTokens(256)
        .build()
    ));
```

## 工具调用（Tool Calling）

jitLLM 使用模型自身的聊天模板来提供工具并解析它发出的调用，然后由 Spring AI 执行这些调用；请参阅[[Tool Calling|工具调用]]。该集成会运行 Spring AI 共享的 `ToolCallingAdvisor` 测试套件，Qwen3.8-27B 在 `call` 和 `stream` 两种方式下全部通过。较小的模型也能调用工具，但在一次轮次中出现多个工具，或者需要它们自己填写工具 schema 时，可靠性会较低。工具调用需要支持它的聊天格式，Llama 3、Qwen 3、Gemma 4、IBM Granite 和 LFM2 都支持。Mistral 和 Phi-3 则不支持：向它们提供工具的请求会抛出 `UnsupportedOperationException`，而 `JitLlmChatModel.supportsToolCalling()` 可以说明某个模型是否支持。不支持强制工具选择，也不支持把工具与 JSON 响应格式结合使用。当请求提供了工具时，流式调用会在单个数据块中返回响应，因为这些调用要等到生成结束后才能确定。

> [!quote]- 英文原文
> jitLLM uses the model’s own chat template to offer tools and to parse the calls it makes, and Spring AI executes them; see [[Tool Calling]]. The integration runs Spring AI’s shared `ToolCallingAdvisor` test suite, which Qwen3.8-27B passes in full, through `call` and `stream`. Smaller models call tools too, but are less reliable with several tools in one turn or with tool schemas they have to fill in themselves. Tool calling needs a chat format that supports it, as Llama 3, Qwen 3, Gemma 4, IBM Granite and LFM2 do. Mistral and Phi-3 do not: a request that offers them tools fails with an `UnsupportedOperationException`, and `JitLlmChatModel.supportsToolCalling()` tells which a model is. Forced tool choice and tools combined with a JSON response format are not supported. When a request offers tools, a streaming call returns the response in a single chunk, because the calls are only known once generation ends.

## 推理（思考）（Reasoning (Thinking)）

对于 Qwen 3 等推理模型，`<think>` 块的内容会从答案中移除，并作为助手消息的 `ReasoningPart`s 返回：

> [!quote]- 英文原文
> For reasoning models such as Qwen 3, the content of `<think>` blocks is removed from the answer and returned as the assistant message’s `ReasoningPart`s:

- `getReasoning()` 返回推理内容，`getText()` 只返回答案。

- 在流式输出中，推理内容会作为独立的数据块到达，其中只有 `ReasoningPart` 而没有文本，因此 `ChatClient.stream().content()` 只返回答案，`MessageAggregator` 则把推理内容与答案分开保存。

> [!quote]- 英文原文
> - `getReasoning()` returns the reasoning, and `getText()` returns only the answer.
>
> - In a stream, the reasoning arrives as chunks of its own, with a `ReasoningPart` and no text, so `ChatClient.stream().content()` returns only the answer and `MessageAggregator` keeps the reasoning apart from it.

```java
AssistantMessage message = chatModel.call(new Prompt("How many r's are in strawberry?"))
    .getResult().getOutput();
String reasoning = message.getReasoning().stream()
    .map(ReasoningPart::text)
    .collect(Collectors.joining());
String answer = message.getText();
```

设置 `spring.ai.jitllm.chat.thinking=disabled` 可以跳过推理阶段，从而节省该阶段消耗的 token 和时间。jitLLM 将推理模式视为模型配置，因此它是在加载模型时设置的，而不是在每次请求时设置。

> [!quote]- 英文原文
> Set `spring.ai.jitllm.chat.thinking=disabled` to skip the reasoning phase, which saves the tokens and time it takes. jitLLM treats the reasoning mode as model configuration, so it is set when the model is loaded rather than per request.

> [!note] 说明
> 推理内容也计入 `max-tokens`。在默认值 512 下，推理模型可能把全部预算都花在思考上，返回空答案，结束原因为 `LENGTH`，这尤其会破坏结构化输出。请提高 `max-tokens`（Qwen 3 适用 2048），或者禁用思考。

> [!quote]- 英文原文
> The reasoning counts toward `max-tokens`. With the default of 512, a reasoning model can spend the whole budget thinking and return an empty answer, with finish reason `LENGTH`, which breaks structured output in particular. Raise `max-tokens` (2048 suits Qwen 3) or disable thinking.

## 在 GPU 上运行（Running on a GPU）

设置 `spring.ai.jitllm.chat.on-gpu=true`，并通过 TornadoVM 的启动器启动应用程序：

> [!quote]- 英文原文
> Set `spring.ai.jitllm.chat.on-gpu=true` and start the application through TornadoVM’s launcher:

```bash
tornado --jvm="-Duse.tornadovm=true --add-modules jdk.incubator.vector -Dtornado.device.memory=8GB" \
  -cp "target/classes:$(cat cp.txt)" com.example.Application
```

响应元数据会报告 `on-gpu`，以及提示词和生成 token 的速率。

> [!quote]- 英文原文
> Response metadata reports `on-gpu` and the prompt and generated token rates.

在加载到 GPU 之前，系统会根据模型的元数据预测其设备内存占用并记录日志，再将其与 TornadoVM 的预算 `-Dtornado.device.memory` 比较；如果预测会超出预算，会记录一条警告。设备内存不足的模型会抛出 `IllegalStateException`，其中会说明需要更改什么（更大的预算、更短的上下文，或更小或量化程度更高的模型）：这种情况可能发生在启动时，也可能在那些要到首次请求时才构建执行计划的后端上发生于首次请求时。

> [!quote]- 英文原文
> Before loading on the GPU, the model’s device memory is predicted from its metadata and logged, and compared with TornadoVM’s budget, `-Dtornado.device.memory`; a predicted overrun is logged as a warning. A model that runs out of device memory fails with an `IllegalStateException` that names what to change (a larger budget, a shorter context, or a smaller or more quantized model): at startup, or on the first request on backends that build the execution plan then.

> [!note] 说明
> 每个 JVM 只加载一个 GPU 模型。关闭一个 GPU 模型会重置 TornadoVM 的状态，而同一 JVM 中的另一个 GPU 模型仍在使用该状态。

> [!quote]- 英文原文
> Load one GPU model per JVM. Closing a GPU model resets TornadoVM state that another GPU model in the same JVM still uses.

## 手动配置（Manual Configuration）

如果不想使用 Spring Boot 自动配置，请将 starter 替换为核心集成和 `ChatClient` API：

> [!quote]- 英文原文
> To use jitLLM without Spring Boot auto-configuration, replace the starter with the core integration and the `ChatClient` API:

**Maven**

```xml
<dependency>
    <groupId>io.github.beehive-lab</groupId>
    <artifactId>jitllm-spring-ai</artifactId>
    <version>3.1.1-jdk22plus</version> <!-- 3.1.1-jdk21 on JDK 21 -->
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-client-chat</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'io.github.beehive-lab:jitllm-spring-ai:3.1.1-jdk22plus'
    implementation 'org.springframework.ai:spring-ai-client-chat'
}
```

`JitLlmChatModel` 在构建时加载模型。当你自己构建模型时，你的应用程序就拥有了它：请使用 try-with-resources，或在关闭应用程序时将其关闭。

> [!quote]- 英文原文
> `JitLlmChatModel` loads the model when it is built. When you build the model yourself, your application owns it: use try-with-resources or close it at shutdown.

```java
try (JitLlmChatModel chatModel = JitLlmChatModel.builder()
        .modelPath(Path.of("/models/Qwen3-0.6B-F16.gguf"))
        .onGpu(true)
        .defaultOptions(JitLlmChatOptions.builder().temperature(0.2).build())
        .build()) {
    String answer = ChatClient.create(chatModel).prompt("Tell me a joke").call().content();
}
```

## 相关页面（Related Pages）

- [[Chat Models|聊天模型 API]]

- [[Tool Calling|工具调用]]

- [jitLLM Spring AI README](https://github.com/beehive-lab/jitllm/tree/main/spring-ai)

> [!quote]- 英文原文
> - [[Chat Models|Chat Model API]]
>
> - [[Tool Calling]]
>
> - [jitLLM Spring AI README](https://github.com/beehive-lab/jitllm/tree/main/spring-ai)

**来源**：[jitLLM Chat](https://docs.spring.io/spring-ai/reference/integrations/models/jitllm/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20
