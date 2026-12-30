---
title: Ollama 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/ollama/chat.html
source_title: Ollama Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Ollama 聊天（Ollama Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

借助 [Ollama](https://ollama.ai/)，你可以在本地运行各种大语言模型（LLM）并从中生成文本。Spring AI 通过 `OllamaChatModel` API 支持 Ollama 的聊天补全能力。

> [!quote]- 英文原文
> With [Ollama](https://ollama.ai/) you can run various Large Language Models (LLMs) locally and generate text from them. Spring AI supports the Ollama chat completion capabilities with the `OllamaChatModel` API.

> [!tip] 提示
> Ollama 也提供兼容 OpenAI API 的端点。[[Ollama Chat#OpenAI API 兼容性（OpenAI API Compatibility）|OpenAI API 兼容性]] 一节介绍了如何使用 [[OpenAI Chat|Spring AI OpenAI]] 连接 Ollama 服务器。

> [!quote]- 英文原文
> Ollama offers an OpenAI API compatible endpoint as well. The [[Ollama Chat#OpenAI API 兼容性（OpenAI API Compatibility）|OpenAI API compatibility]] section explains how to use the [[OpenAI Chat|Spring AI OpenAI]] to connect to an Ollama server.

## 先决条件（Prerequisites）

首先，你需要能够访问一个 Ollama 实例。有以下几种选择：

- 在你的本地机器上[下载并安装 Ollama](https://ollama.com/download)。

- 配置并[[Testcontainers|通过 Testcontainers 运行 Ollama]]。

> [!quote]- 英文原文
> You first need access to an Ollama instance. There are a few options, including the following:
>
> - [Download and install Ollama](https://ollama.com/download) on your local machine.
>
> - Configure and [[Testcontainers|run Ollama via Testcontainers]].

你可以从 [Ollama 模型库](https://ollama.com/library) 拉取你想在应用中使用的模型：

> [!quote]- 英文原文
> You can pull the models you want to use in your application from the [Ollama model library](https://ollama.com/library):

```shellscript
ollama pull <model-name>
```

你也可以拉取数千个免费的 [GGUF Hugging Face 模型](https://huggingface.co/models?library=gguf&sort=trending) 中的任意一个：

> [!quote]- 英文原文
> You can also pull any of the thousands, free, [GGUF Hugging Face Models](https://huggingface.co/models?library=gguf&sort=trending):

```shellscript
ollama pull hf.co/<username>/<model-repository>
```

或者，你可以启用自动下载任意所需模型的选项：[[Ollama Chat#自动拉取模型（Auto-pulling Models）|自动拉取模型]]。

> [!quote]- 英文原文
> Alternatively, you can enable the option to download automatically any needed model: [[Ollama Chat#自动拉取模型（Auto-pulling Models）|Auto-pulling Models]].

## 自动配置（Auto-configuration）

Spring AI 为 Ollama 聊天集成提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Ollama chat integration. To enable it add the following dependency to your project’s Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
   <groupId>org.springframework.ai</groupId>
   <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-ollama'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 基础属性（Base Properties）

前缀 `spring.ai.ollama` 是用于配置与 Ollama 连接的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.ollama` is the property prefix to configure the connection to Ollama.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.ollama.base-url | Ollama API 服务器运行的基础 URL。 | `http://localhost:11434` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.ollama.base-url | Base URL where Ollama API server is running. | `http://localhost:11434` |

以下是用于初始化 Ollama 集成和[[Ollama Chat#自动拉取模型（Auto-pulling Models）|自动拉取模型]]的属性。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.ollama.init.pull-model-strategy | 是否在启动时拉取模型以及如何拉取。 | `never` |
| spring.ai.ollama.init.timeout | 等待模型拉取完成的最长时间。 | `5m` |
| spring.ai.ollama.init.max-retries | 模型拉取操作的最大重试次数。 | `0` |
| spring.ai.ollama.init.chat.include | 是否在初始化任务中包含此类模型。 | `true` |
| spring.ai.ollama.init.chat.additional-models | 除通过默认属性配置的模型之外，还要初始化的其他模型。 | `[]` |

> [!quote]- 英文原文
> Here are the properties for initializing the Ollama integration and [[Ollama Chat#自动拉取模型（Auto-pulling Models）|auto-pulling models]].
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.ollama.init.pull-model-strategy | Whether to pull models at startup-time and how. | `never` |
> | spring.ai.ollama.init.timeout | How long to wait for a model to be pulled. | `5m` |
> | spring.ai.ollama.init.max-retries | Maximum number of retries for the model pull operation. | `0` |
> | spring.ai.ollama.init.chat.include | Include this type of models in the initialization task. | `true` |
> | spring.ai.ollama.init.chat.additional-models | Additional models to initialize besides the ones configured via default properties. | `[]` |

### 聊天属性（Chat Properties）

> [!note] 说明
> 现在，聊天自动配置的启用和禁用通过带有前缀 `spring.ai.model.chat` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.chat=ollama`（默认已启用）
>
> 要禁用，请设置 `spring.ai.model.chat=none`（或任何与 ollama 不匹配的值）
>
> 此变更是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the chat auto-configurations are now configured via top level properties with the prefix `spring.ai.model.chat`.
>
> To enable, spring.ai.model.chat=ollama (It is enabled by default)
>
> To disable, spring.ai.model.chat=none (or any value which doesn’t match ollama)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.ollama.chat` 是配置 Ollama 聊天模型的属性前缀。它包含 Ollama 请求（高级）参数，例如 `model`、`keep-alive` 和 `format`，以及 Ollama 模型的 `options` 属性。

> [!quote]- 英文原文
> The prefix `spring.ai.ollama.chat` is the property prefix that configures the Ollama chat model. It includes the Ollama request (advanced) parameters such as the `model`, `keep-alive`, and `format` as well as the Ollama model `options` properties.

以下是 Ollama 聊天模型的高级请求参数：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.chat | 启用 Ollama 聊天模型。 | ollama |
| spring.ai.ollama.chat.model | 要使用的[受支持模型](https://github.com/ollama/ollama?tab=readme-ov-file#model-library)的名称。 | mistral |
| spring.ai.ollama.chat.format | 返回响应的格式。接受 `"json"`（任意 JSON 结构）或 JSON Schema 对象（强制结构）。详情请参阅[[Ollama Chat#结构化输出（Structured Outputs）\|结构化输出]]。 | - |
| spring.ai.ollama.chat.keep_alive | 控制请求结束后模型在内存中保持加载状态的时长 | 5m |
| spring.ai.ollama.chat.think | 控制模型是否在给出最终答案之前输出其推理过程。 | - |

> [!quote]- 英文原文
> Here are the advanced request parameter for the Ollama chat model:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.chat | Enable Ollama chat model. | ollama |
> | spring.ai.ollama.chat.model | The name of the [supported model](https://github.com/ollama/ollama?tab=readme-ov-file#model-library) to use. | mistral |
> | spring.ai.ollama.chat.format | The format to return a response in. Accepts either `"json"` (any JSON structure) or a JSON Schema object (enforced structure). See [[Ollama Chat#结构化输出（Structured Outputs）\|Structured Outputs]] for details. | - |
> | spring.ai.ollama.chat.keep_alive | Controls how long the model will stay loaded into memory following the request | 5m |
> | spring.ai.ollama.chat.think | Controls whether models emit their reasoning trace before the final answer. | - |

其余的 `options` 属性基于 [Ollama 有效参数与取值](https://docs.ollama.com/modelfile#valid-parameters-and-values) 和 [Ollama 类型](https://github.com/ollama/ollama/blob/main/api/types.go)。默认值基于 [Ollama 类型默认值](https://github.com/ollama/ollama/blob/b538dc3858014f94b099730a592751a5454cab0a/api/types.go#L364)。

> [!quote]- 英文原文
> The remaining `options` properties are based on the [Ollama Valid Parameters and Values](https://docs.ollama.com/modelfile#valid-parameters-and-values) and [Ollama Types](https://github.com/ollama/ollama/blob/main/api/types.go). The default values are based on the [Ollama Types Defaults](https://github.com/ollama/ollama/blob/b538dc3858014f94b099730a592751a5454cab0a/api/types.go#L364).

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.ollama.chat.use-numa | 是否使用 NUMA。 | false |
| spring.ai.ollama.chat.num-ctx | 设置用于生成下一个 token 的上下文窗口大小。 | 2048 |
| spring.ai.ollama.chat.num-batch | 提示词处理的最大批大小。 | 512 |
| spring.ai.ollama.chat.num-gpu | 发送到 GPU 的层数。在 macOS 上，默认值为 1 以启用 Metal 支持，设为 0 则禁用。此处的 1 表示 NumGPU 应动态设置 | -1 |
| spring.ai.ollama.chat.main-gpu | 在使用多块 GPU 时，此选项控制哪块 GPU 用于小张量——拆分计算到所有 GPU 上的开销对这种张量并不划算。所选 GPU 会多占用少量显存来存放临时结果的暂存缓冲区。 | 0 |
| spring.ai.ollama.chat.low-vram | - | false |
| spring.ai.ollama.chat.f16-kv | - | true |
| spring.ai.ollama.chat.logits-all | 返回所有 token 的 logits，而不仅仅是最后一个。若要启用补全返回 logprobs，此项必须为 true。 | - |
| spring.ai.ollama.chat.vocab-only | 只加载词表，不加载权重。 | - |
| spring.ai.ollama.chat.use-mmap | 默认情况下，模型会被映射到内存中，这样系统就能按需只加载模型中必要的部分。但是，如果模型大于你的总内存，或者系统可用内存不足，使用 mmap 可能会增加换页（pageout）的风险，从而对性能产生负面影响。禁用 mmap 会导致加载时间变慢，但如果你没有使用 mlock，可能会减少换页。请注意，如果模型大于总内存，关闭 mmap 将完全无法加载模型。 | null |
| spring.ai.ollama.chat.use-mlock | 将模型锁定在内存中，防止它在内存映射时被换出。这可以提高性能，但需要更多 RAM 才能运行，并且可能在模型加载到 RAM 时拖慢加载速度，从而牺牲内存映射的部分优势。 | false |
| spring.ai.ollama.chat.num-thread | 设置计算期间使用的线程数。默认情况下，Ollama 会自动检测以获得最佳性能。建议将此值设置为系统的物理 CPU 核心数（而不是逻辑核心数）。0 = 由运行时决定 | 0 |
| spring.ai.ollama.chat.num-keep | - | 4 |
| spring.ai.ollama.chat.seed | 设置用于生成的随机数种子。将其设为特定数字后，模型对相同的提示词会生成相同的文本。 | -1 |
| spring.ai.ollama.chat.num-predict | 生成文本时要预测的最大 token 数。（-1 = 无限生成，-2 = 填满上下文） | -1 |
| spring.ai.ollama.chat.top-k | 降低生成无意义内容的概率。较高的值（例如 100）会给出更多样化的回答，而较低的值（例如 10）则更为保守。 | 40 |
| spring.ai.ollama.chat.top-p | 与 top-k 配合使用。较高的值（例如 0.95）会带来更多样化的文本，而较低的值（例如 0.5）则会生成更聚焦、更保守的文本。 | 0.9 |
| spring.ai.ollama.chat.min-p | top_p 的替代方案，旨在确保质量与多样性之间的平衡。参数 p 表示一个 token 被考虑所需的最小概率（相对于最可能 token 的概率）。例如，当 p=0.05 且最可能 token 的概率为 0.9 时，logits 值小于 0.045 的 token 会被过滤掉。 | 0.0 |
| spring.ai.ollama.chat.tfs-z | 无尾采样（Tail-free sampling）用于降低低概率 token 对输出的影响。较高的值（例如 2.0）会进一步降低其影响，值 1.0 则禁用此设置。 | 1.0 |
| spring.ai.ollama.chat.typical-p | - | 1.0 |
| spring.ai.ollama.chat.repeat-last-n | 设置模型回溯多远以防止重复。（默认值：64，0 = 禁用，-1 = num_ctx） | 64 |
| spring.ai.ollama.chat.temperature | 模型的温度。提高温度会让模型的回答更有创造性。 | 0.8 |
| spring.ai.ollama.chat.repeat-penalty | 设置对重复的惩罚强度。较高的值（例如 1.5）对重复的惩罚更强，而较低的值（例如 0.9）则更宽松。 | 1.1 |
| spring.ai.ollama.chat.presence-penalty | - | 0.0 |
| spring.ai.ollama.chat.frequency-penalty | - | 0.0 |
| spring.ai.ollama.chat.mirostat | 启用 Mirostat 采样以控制困惑度。（默认值：0，0 = 禁用，1 = Mirostat，2 = Mirostat 2.0） | 0 |
| spring.ai.ollama.chat.mirostat-tau | 控制输出在连贯性与多样性之间的平衡。较低的值会得到更聚焦、更连贯的文本。 | 5.0 |
| spring.ai.ollama.chat.mirostat-eta | 影响算法对生成文本反馈的响应速度。较低的学习率会使调整更慢，而较高的学习率会让算法响应更灵敏。 | 0.1 |
| spring.ai.ollama.chat.penalize-newline | - | true |
| spring.ai.ollama.chat.stop | 设置要使用的停止序列。遇到该模式时，LLM 将停止生成文本并返回。可以通过在 modelfile 中指定多个独立的 stop 参数来设置多个停止模式。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.ollama.chat.use-numa | Whether to use NUMA. | false |
> | spring.ai.ollama.chat.num-ctx | Sets the size of the context window used to generate the next token. | 2048 |
> | spring.ai.ollama.chat.num-batch | Prompt processing maximum batch size. | 512 |
> | spring.ai.ollama.chat.num-gpu | The number of layers to send to the GPU(s). On macOS it defaults to 1 to enable metal support, 0 to disable. 1 here indicates that NumGPU should be set dynamically | -1 |
> | spring.ai.ollama.chat.main-gpu | When using multiple GPUs this option controls which GPU is used for small tensors for which the overhead of splitting the computation across all GPUs is not worthwhile. The GPU in question will use slightly more VRAM to store a scratch buffer for temporary results. | 0 |
> | spring.ai.ollama.chat.low-vram | - | false |
> | spring.ai.ollama.chat.f16-kv | - | true |
> | spring.ai.ollama.chat.logits-all | Return logits for all the tokens, not just the last one. To enable completions to return logprobs, this must be true. | - |
> | spring.ai.ollama.chat.vocab-only | Load only the vocabulary, not the weights. | - |
> | spring.ai.ollama.chat.use-mmap | By default, models are mapped into memory, which allows the system to load only the necessary parts of the model as needed. However, if the model is larger than your total amount of RAM or if your system is low on available memory, using mmap might increase the risk of pageouts, negatively impacting performance. Disabling mmap results in slower load times but may reduce pageouts if you’re not using mlock. Note that if the model is larger than the total amount of RAM, turning off mmap would prevent the model from loading at all. | null |
> | spring.ai.ollama.chat.use-mlock | Lock the model in memory, preventing it from being swapped out when memory-mapped. This can improve performance but trades away some of the advantages of memory-mapping by requiring more RAM to run and potentially slowing down load times as the model loads into RAM. | false |
> | spring.ai.ollama.chat.num-thread | Sets the number of threads to use during computation. By default, Ollama will detect this for optimal performance. It is recommended to set this value to the number of physical CPU cores your system has (as opposed to the logical number of cores). 0 = let the runtime decide | 0 |
> | spring.ai.ollama.chat.num-keep | - | 4 |
> | spring.ai.ollama.chat.seed | Sets the random number seed to use for generation. Setting this to a specific number will make the model generate the same text for the same prompt. | -1 |
> | spring.ai.ollama.chat.num-predict | Maximum number of tokens to predict when generating text. (-1 = infinite generation, -2 = fill context) | -1 |
> | spring.ai.ollama.chat.top-k | Reduces the probability of generating nonsense. A higher value (e.g., 100) will give more diverse answers, while a lower value (e.g., 10) will be more conservative. | 40 |
> | spring.ai.ollama.chat.top-p | Works together with top-k. A higher value (e.g., 0.95) will lead to more diverse text, while a lower value (e.g., 0.5) will generate more focused and conservative text. | 0.9 |
> | spring.ai.ollama.chat.min-p | Alternative to the top_p, and aims to ensure a balance of quality and variety. The parameter p represents the minimum probability for a token to be considered, relative to the probability of the most likely token. For example, with p=0.05 and the most likely token having a probability of 0.9, logits with a value less than 0.045 are filtered out. | 0.0 |
> | spring.ai.ollama.chat.tfs-z | Tail-free sampling is used to reduce the impact of less probable tokens from the output. A higher value (e.g., 2.0) will reduce the impact more, while a value of 1.0 disables this setting. | 1.0 |
> | spring.ai.ollama.chat.typical-p | - | 1.0 |
> | spring.ai.ollama.chat.repeat-last-n | Sets how far back for the model to look back to prevent repetition. (Default: 64, 0 = disabled, -1 = num_ctx) | 64 |
> | spring.ai.ollama.chat.temperature | The temperature of the model. Increasing the temperature will make the model answer more creatively. | 0.8 |
> | spring.ai.ollama.chat.repeat-penalty | Sets how strongly to penalize repetitions. A higher value (e.g., 1.5) will penalize repetitions more strongly, while a lower value (e.g., 0.9) will be more lenient. | 1.1 |
> | spring.ai.ollama.chat.presence-penalty | - | 0.0 |
> | spring.ai.ollama.chat.frequency-penalty | - | 0.0 |
> | spring.ai.ollama.chat.mirostat | Enable Mirostat sampling for controlling perplexity. (default: 0, 0 = disabled, 1 = Mirostat, 2 = Mirostat 2.0) | 0 |
> | spring.ai.ollama.chat.mirostat-tau | Controls the balance between coherence and diversity of the output. A lower value will result in more focused and coherent text. | 5.0 |
> | spring.ai.ollama.chat.mirostat-eta | Influences how quickly the algorithm responds to feedback from the generated text. A lower learning rate will result in slower adjustments, while a higher learning rate will make the algorithm more responsive. | 0.1 |
> | spring.ai.ollama.chat.penalize-newline | - | true |
> | spring.ai.ollama.chat.stop | Sets the stop sequences to use. When this pattern is encountered the LLM will stop generating text and return. Multiple stop patterns may be set by specifying multiple separate stop parameters in a modelfile. | - |

> [!tip] 提示
> 所有以 `spring.ai.ollama.chat` 为前缀的属性，都可以在运行时通过向 `Prompt` 调用添加请求特定的[[Ollama Chat#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.ollama.chat` can be overridden at runtime by adding request-specific [[Ollama Chat#运行时选项（Runtime Options）|Runtime Options]] to the `Prompt` call.

## 运行时选项（Runtime Options）

[OllamaChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaChatOptions.java) 类提供模型配置，例如要使用的模型、温度、思考模式等。

> [!quote]- 英文原文
> The [OllamaChatOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaChatOptions.java) class provides model configurations, such as the model to use, the temperature, thinking mode, etc.

> [!important] 重要
> `OllamaOptions` 类已被移除。聊天模型请使用 `OllamaChatOptions`，嵌入模型请使用 `OllamaEmbeddingOptions`。

> [!quote]- 英文原文
> The `OllamaOptions` class has been removed. Use `OllamaChatOptions` for chat models and `OllamaEmbeddingOptions` for embedding models.

在启动时，可以通过 `OllamaChatModel.builder().options(…)` 构建器方法或 `spring.ai.ollama.chat.*` 属性配置默认选项。

> [!quote]- 英文原文
> On start-up, the default options can be configured with the `OllamaChatModel.builder().options(…)` builder method or the `spring.ai.ollama.chat.*` properties.

在运行时，你可以通过向 `Prompt` 调用添加新的、特定于请求的选项来覆盖默认选项。例如，为特定请求覆盖默认模型和温度：

> [!quote]- 英文原文
> At run-time, you can override the default options by adding new, request-specific options to the `Prompt` call. For example, to override the default model and temperature for a specific request:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the names of 5 famous pirates.",
        OllamaChatOptions.builder()
            .model(OllamaModel.LLAMA3_1)
            .temperature(0.4)
            .build()
    ));
```

> [!tip] 提示
> 除了模型特定的 [OllamaChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaChatOptions.java) 之外，你还可以使用可移植的 [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) 实例，通过 [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java) 创建。

> [!quote]- 英文原文
> In addition to the model specific [OllamaChatOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaChatOptions.java) you can use a portable [ChatOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/ChatOptions.java) instance, created with [ChatOptions#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/DefaultChatOptionsBuilder.java).

## 自动拉取模型（Auto-pulling Models）

当 Ollama 实例中缺少所需模型时，Spring AI Ollama 可以自动拉取它们。此功能对开发和测试，以及将应用部署到新环境尤其有用。

> [!quote]- 英文原文
> Spring AI Ollama can automatically pull models when they are not available in your Ollama instance. This feature is particularly useful for development and testing as well as for deploying your applications to new environments.

> [!tip] 提示
> 你也可以按名称拉取数千个免费的 [GGUF Hugging Face 模型](https://huggingface.co/models?library=gguf&sort=trending) 中的任意一个。

> [!quote]- 英文原文
> You can also pull, by name, any of the thousands, free, [GGUF Hugging Face Models](https://huggingface.co/models?library=gguf&sort=trending).

拉取模型有三种策略：

- `always`（定义于 `PullModelStrategy.ALWAYS`）：始终拉取模型，即使模型已经可用。这有助于确保你使用的是最新版本的模型。

- `when_missing`（定义于 `PullModelStrategy.WHEN_MISSING`）：仅在模型尚不可用时才拉取。这可能会导致使用较旧版本的模型。

- `never`（定义于 `PullModelStrategy.NEVER`）：从不自动拉取模型。

> [!quote]- 英文原文
> There are three strategies for pulling models:
>
> - `always` (defined in `PullModelStrategy.ALWAYS`): Always pull the model, even if it’s already available. Useful to ensure you’re using the latest version of the model.
>
> - `when_missing` (defined in `PullModelStrategy.WHEN_MISSING`): Only pull the model if it’s not already available. This may result in using an older version of the model.
>
> - `never` (defined in `PullModelStrategy.NEVER`): Never pull the model automatically.

> [!caution] 谨慎
> 由于下载模型可能产生延迟，不建议在生产环境中使用自动拉取。请考虑预先评估并提前下载所需的模型。

> [!quote]- 英文原文
> Due to potential delays while downloading models, automatic pulling is not recommended for production environments. Instead, consider assessing and pre-downloading the necessary models in advance.

通过配置属性和默认选项定义的所有模型，都可以在启动时自动拉取。你可以使用配置属性来配置拉取策略、超时时间和最大重试次数：

> [!quote]- 英文原文
> All models defined via configuration properties and default options can be automatically pulled at startup time. You can configure the pull strategy, timeout, and maximum number of retries using configuration properties:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: always
        timeout: 60s
        max-retries: 1
```

> [!caution] 谨慎
> 在所有指定模型都已在 Ollama 中可用之前，应用程序不会完成初始化。根据模型大小和互联网连接速度，这可能会显著拖慢应用的启动时间。

> [!quote]- 英文原文
> The application will not complete its initialization until all specified models are available in Ollama. Depending on the model size and internet connection speed, this may significantly slow down your application’s startup time.

你可以在启动时初始化额外的模型，这对于运行时动态使用的模型很有用：

> [!quote]- 英文原文
> You can initialize additional models at startup, which is useful for models used dynamically at runtime:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: always
        chat:
          additional-models:
            - llama3.2
            - qwen2.5
```

如果你只想将拉取策略应用于特定类型的模型，可以将聊天模型从初始化任务中排除：

> [!quote]- 英文原文
> If you want to apply the pulling strategy only to specific types of models, you can exclude chat models from the initialization task:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: always
        chat:
          include: false
```

此配置会将拉取策略应用于除聊天模型之外的所有模型。

> [!quote]- 英文原文
> This configuration will apply the pulling strategy to all models except chat models.

## 工具调用（Tool Calling）

`OllamaChatModel` 支持工具调用。模型可以请求执行工具，但自身并不运行工具——执行由 Spring AI 负责。

> [!quote]- 英文原文
> `OllamaChatModel` supports tool calling. The model can request tool execution but does not run tools itself — Spring AI handles execution.

> [!tip] 提示
> 使用工具调用需要 Ollama 0.2.8 或更高版本；在流式模式下使用工具调用需要 Ollama 0.4.6 或更高版本。

> [!quote]- 英文原文
> You need Ollama 0.2.8 or newer to use tool calling, and Ollama 0.4.6 or newer to use it in streaming mode.

对于大多数应用，请使用 `ChatClient` 及自动注册的 `ToolCallingAdvisor`——参见[[Tool Calling|工具调用]]。如果你需要自己驱动循环的底层控制，请参见 [[Tool Calling with ChatModel|ChatModel 工具调用]]。

> [!quote]- 英文原文
> For most applications, use `ChatClient` with the auto-registered `ToolCallingAdvisor` — see [[Tool Calling]]. For low-level control where you drive the loop yourself, see [[Tool Calling with ChatModel|ChatModel Tool Calling]].

## 思考模式（推理）（Thinking Mode (Reasoning)）

Ollama 为推理模型支持思考模式，这些模型可以在给出最终答案之前输出其内部推理过程。Qwen3、DeepSeek-v3.1、DeepSeek R1 和 GPT-OSS 等模型均支持此功能。

> [!quote]- 英文原文
> Ollama supports thinking mode for reasoning models that can emit their internal reasoning process before providing a final answer. This feature is available for models like Qwen3, DeepSeek-v3.1, DeepSeek R1, and GPT-OSS.

> [!tip] 提示
> 思考模式有助于你理解模型的推理过程，并可在处理复杂问题时提高回答质量。

> [!quote]- 英文原文
> Thinking mode helps you understand the model’s reasoning process and can improve response quality for complex problems.

> [!important] 重要
> **默认行为（Ollama 0.12+）**：当未显式设置 think 选项时，具备思考能力的模型（例如 `qwen3:*-thinking`、`deepseek-r1`、`deepseek-v3.1`）**默认会自动启用思考**。标准模型（例如 `qwen2.5:*`、`llama3.2`）默认不启用思考。若要显式控制此行为，请使用 `.enableThinking()` 或 `.disableThinking()`。

> [!quote]- 英文原文
> **Default Behavior (Ollama 0.12+)**: Thinking-capable models (such as `qwen3:*-thinking`, `deepseek-r1`, `deepseek-v3.1`) **auto-enable thinking by default** when the think option is not explicitly set. Standard models (such as `qwen2.5:*`, `llama3.2`) do not enable thinking by default. To explicitly control this behavior, use `.enableThinking()` or `.disableThinking()`.

### 启用思考模式（Enabling Thinking Mode）

大多数模型（Qwen3、DeepSeek-v3.1、DeepSeek R1）支持简单的布尔值启用/禁用：

> [!quote]- 英文原文
> Most models (Qwen3, DeepSeek-v3.1, DeepSeek R1) support simple boolean enable/disable:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "How many letter 'r' are in the word 'strawberry'?",
        OllamaChatOptions.builder()
            .model("qwen3")
            .enableThinking()
            .build()
    ));

// Access the thinking process
String thinking = response.getResult().getOutput().getReasoning().stream()
    .map(ReasoningPart::text)
    .filter(Objects::nonNull)
    .collect(Collectors.joining());
String answer = response.getResult().getOutput().getText();
```

你也可以显式禁用思考：

> [!quote]- 英文原文
> You can also disable thinking explicitly:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "What is 2+2?",
        OllamaChatOptions.builder()
            .model("deepseek-r1")
            .disableThinking()
            .build()
    ));
```

### 思考级别（仅 GPT-OSS）（Thinking Levels (GPT-OSS Only)）

GPT-OSS 模型要求使用显式的思考级别，而不是布尔值：

> [!quote]- 英文原文
> The GPT-OSS model requires explicit thinking levels instead of boolean values:

```java
// Low thinking level
ChatResponse response = chatModel.call(
    new Prompt(
        "Generate a short headline",
        OllamaChatOptions.builder()
            .model("gpt-oss")
            .thinkLow()
            .build()
    ));

// Medium thinking level
ChatResponse response = chatModel.call(
    new Prompt(
        "Analyze this dataset",
        OllamaChatOptions.builder()
            .model("gpt-oss")
            .thinkMedium()
            .build()
    ));

// High thinking level
ChatResponse response = chatModel.call(
    new Prompt(
        "Solve this complex problem",
        OllamaChatOptions.builder()
            .model("gpt-oss")
            .thinkHigh()
            .build()
    ));
```

### 访问思考内容（Accessing Thinking Content）

思考内容以助手消息的 `ReasoningPart` 形式提供，可通过 `getOutput().getReasoning()` 获取。早期版本中的 `thinking` 元数据条目自 2.1.0 起已弃用。

> [!quote]- 英文原文
> The thinking content is available as the `ReasoningPart`s of the assistant message, `getOutput().getReasoning()`. The `thinking` metadata entry of earlier releases is deprecated since 2.1.0.

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Calculate 17 × 23",
        OllamaChatOptions.builder()
            .model("deepseek-r1")
            .enableThinking()
            .build()
    ));

// Get the reasoning process
String thinking = response.getResult().getOutput().getReasoning().stream()
    .map(ReasoningPart::text)
    .filter(Objects::nonNull)
    .collect(Collectors.joining());
System.out.println("Reasoning: " + thinking);
// Output: "17 × 20 = 340, 17 × 3 = 51, 340 + 51 = 391"

// Get the final answer
String answer = response.getResult().getOutput().getText();
System.out.println("Answer: " + answer);
// Output: "The answer is 391"
```

### 流式输出中的思考（Streaming with Thinking）

思考模式同样适用于流式响应：

> [!quote]- 英文原文
> Thinking mode works with streaming responses as well:

```java
Flux<ChatResponse> stream = chatModel.stream(
    new Prompt(
        "Explain quantum entanglement",
        OllamaChatOptions.builder()
            .model("qwen3")
            .enableThinking()
            .build()
    ));

stream.subscribe(response -> {
    String thinking = response.getResult().getOutput().getReasoning().stream()
        .map(ReasoningPart::text)
        .filter(Objects::nonNull)
        .collect(Collectors.joining());
    String content = response.getResult().getOutput().getText();

    if (thinking != null && !thinking.isEmpty()) {
        System.out.println("[Thinking] " + thinking);
    }
    if (content != null && !content.isEmpty()) {
        System.out.println("[Response] " + content);
    }
});
```

> [!note] 说明
> 当思考被禁用或未设置时，`getOutput().getReasoning()` 返回空列表。

> [!quote]- 英文原文
> When thinking is disabled or not set, `getOutput().getReasoning()` returns an empty list.

## 多模态（Multimodal）

多模态是指模型同时理解和处理来自各种来源的信息的能力，这些来源包括文本、图像、音频和其他数据格式。

> [!quote]- 英文原文
> Multimodality refers to a model’s ability to simultaneously understand and process information from various sources, including text, images, audio, and other data formats.

Ollama 中提供的一些支持多模态的模型包括 [LLaVA](https://ollama.com/library/llava) 和 [BakLLaVA](https://ollama.com/library/bakllava)（参见[完整列表](https://ollama.com/search?c=vision)）。更多详情请参阅 [LLaVA：大型语言与视觉助手](https://llava-vl.github.io/)。

> [!quote]- 英文原文
> Some of the models available in Ollama with multimodality support are [LLaVA](https://ollama.com/library/llava) and [BakLLaVA](https://ollama.com/library/bakllava) (see the [full list](https://ollama.com/search?c=vision)). For further details, refer to the [LLaVA: Large Language and Vision Assistant](https://llava-vl.github.io/).

Ollama 的 [Message API](https://github.com/ollama/ollama/blob/main/docs/api.md#parameters-1) 提供了一个 "images" 参数，用于将一组 base64 编码的图像随消息一起传入。

> [!quote]- 英文原文
> The Ollama [Message API](https://github.com/ollama/ollama/blob/main/docs/api.md#parameters-1) provides an "images" parameter to incorporate a list of base64-encoded images with the message.

Spring AI 的 [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) 接口通过引入 [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) 类型来支持多模态 AI 模型。该类型封装了消息中媒体附件的数据与详细信息，使用 Spring 的 `org.springframework.util.MimeType` 和 `org.springframework.core.io.Resource` 来表示原始媒体数据。

> [!quote]- 英文原文
> Spring AI’s [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) interface facilitates multimodal AI models by introducing the [Media](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-commons/src/main/java/org/springframework/ai/content/Media.java) type. This type encompasses data and details regarding media attachments in messages, utilizing Spring’s `org.springframework.util.MimeType` and a `org.springframework.core.io.Resource` for the raw media data.

下面是一个摘自 [OllamaChatModelMultimodalIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/test/java/org/springframework/ai/ollama/OllamaChatModelMultimodalIT.java) 的简单代码示例，演示如何将用户文本与图像结合。

> [!quote]- 英文原文
> Below is a straightforward code example excerpted from [OllamaChatModelMultimodalIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/test/java/org/springframework/ai/ollama/OllamaChatModelMultimodalIT.java), illustrating the fusion of user text with an image.

**MediaPart**

```java
var imageResource = new ClassPathResource("/multimodal.test.png");

var userMessage = UserMessage.builder()
    .part(TextPart.of("Explain what do you see on this picture?"))
    .part(MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, imageResource)))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        OllamaChatOptions.builder().model(OllamaModel.LLAVA).build()));
```

**media(…)**

```java
var imageResource = new ClassPathResource("/multimodal.test.png");

var userMessage = UserMessage.builder()
    .text("Explain what do you see on this picture?")
    .media(new Media(MimeTypeUtils.IMAGE_PNG, imageResource))
    .build();

ChatResponse response = chatModel.call(new Prompt(userMessage,
        OllamaChatOptions.builder().model(OllamaModel.LLAVA).build()));
```

该示例展示了一个模型以 `multimodal.test.png` 图像作为输入：

> [!quote]- 英文原文
> The example shows a model taking as an input the `multimodal.test.png` image:

![多模态测试图像](<assets/Chat 01.png>)

*图 1 — 多模态测试图像（Multimodal Test Image）*

同时附带文本消息 "Explain what do you see on this picture?"，并生成类似下面的响应：

> [!quote]- 英文原文
> along with the text message "Explain what do you see on this picture?", and generating a response like this:

```
The image shows a small metal basket filled with ripe bananas and red apples. The basket is placed on a surface,
which appears to be a table or countertop, as there's a hint of what seems like a kitchen cabinet or drawer in
the background. There's also a gold-colored ring visible behind the basket, which could indicate that this
photo was taken in an area with metallic decorations or fixtures. The overall setting suggests a home environment
where fruits are being displayed, possibly for convenience or aesthetic purposes.
```

## 结构化输出（Structured Outputs）

Ollama 提供自定义的[结构化输出](https://ollama.com/blog/structured-outputs) API，可确保模型生成严格符合你提供的 `JSON Schema` 的响应。除了已有的、与模型无关的 Spring AI [[Structured Output|结构化输出]] 之外，这些 API 还提供了更强的控制力和更高的精确度。

> [!quote]- 英文原文
> Ollama provides custom [Structured Outputs](https://ollama.com/blog/structured-outputs) APIs that ensure your model generates responses conforming strictly to your provided `JSON Schema`. In addition to the existing Spring AI model-agnostic [[Structured Output]], these APIs offer enhanced control and precision.

### 结构化输出的两种模式（Two Modes for Structured Output）

Ollama 通过 `format` 参数支持两种不同的结构化输出模式：

1. **简单的 "json" 格式**：指示 Ollama 返回任意有效的 JSON 结构（模式不可预测）

2. **JSON Schema 格式**：指示 Ollama 返回符合特定 schema 的 JSON（结构可预测）

> [!quote]- 英文原文
> Ollama supports two different modes for structured output through the `format` parameter:
>
> 1. **Simple "json" Format**: Instructs Ollama to return any valid JSON structure (unpredictable schema)
>
> 2. **JSON Schema Format**: Instructs Ollama to return JSON conforming to a specific schema (predictable structure)

#### 简单的 "json" 格式（Simple "json" Format）

当你想要 JSON 输出但不需要特定结构时使用此模式：

> [!quote]- 英文原文
> Use this when you want JSON output but don’t need a specific structure:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "List 3 countries in Europe",
        OllamaChatOptions.builder()
            .model("llama3.2")
            .format("json")  // Any valid JSON
            .build()
    ));
```

模型可以返回它选择的任意 JSON 结构：

> [!quote]- 英文原文
> The model can return any JSON structure it chooses:

```json
["France", "Germany", "Italy"]
// or
{"countries": ["France", "Germany", "Italy"]}
// or
{"data": {"european_countries": ["France", "Germany", "Italy"]}}
```

#### JSON Schema 格式（推荐用于生产）（JSON Schema Format (Recommended for Production)）

当你需要保证可预测的结构时使用此模式：

> [!quote]- 英文原文
> Use this when you need a guaranteed, predictable structure:

```java
String jsonSchema = """
{
    "type": "object",
    "properties": {
        "countries": {
            "type": "array",
            "items": { "type": "string" }
        }
    },
    "required": ["countries"]
}
""";

ChatResponse response = chatModel.call(
    new Prompt(
        "List 3 countries in Europe",
        OllamaChatOptions.builder()
            .model("llama3.2")
            .outputSchema(jsonSchema)  // Enforced schema
            .build()
    ));
```

模型**必须**返回这种确切的结构：

> [!quote]- 英文原文
> The model **must** return this exact structure:

```json
{"countries": ["France", "Germany", "Italy"]}
```

### 配置（Configuration）

Spring AI 允许你通过 `OllamaChatOptions` 构建器以编程方式配置响应格式。

> [!quote]- 英文原文
> Spring AI allows you to configure your response format programmatically using the `OllamaChatOptions` builder.

#### 使用 Chat Options 构建器配合 JSON Schema（Using the Chat Options Builder with JSON Schema）

你可以使用 `OllamaChatOptions` 构建器以编程方式设置响应格式：

> [!quote]- 英文原文
> You can set the response format programmatically with the `OllamaChatOptions` builder:

```java
String jsonSchema = """
        {
            "type": "object",
            "properties": {
                "steps": {
                    "type": "array",
                    "items": {
                        "type": "object",
                        "properties": {
                            "explanation": { "type": "string" },
                            "output": { "type": "string" }
                        },
                        "required": ["explanation", "output"],
                        "additionalProperties": false
                    }
                },
                "final_answer": { "type": "string" }
            },
            "required": ["steps", "final_answer"],
            "additionalProperties": false
        }
        """;

Prompt prompt = new Prompt("how can I solve 8x + 7 = -23",
        OllamaChatOptions.builder()
            .model(OllamaModel.LLAMA3_2.getName())
            .outputSchema(jsonSchema)  // Pass JSON Schema as string
            .build());

ChatResponse response = this.ollamaChatModel.call(this.prompt);
```

#### 与 BeanOutputConverter 工具集成（Integrating with BeanOutputConverter Utilities）

你可以利用现有的 [[Output Converters#Bean 输出转换器（Bean Output Converter）|BeanOutputConverter]] 工具，从领域对象自动生成 JSON Schema，随后将结构化响应转换为领域特定的实例：

> [!quote]- 英文原文
> You can leverage existing [[Output Converters#Bean 输出转换器（Bean Output Converter）|BeanOutputConverter]] utilities to automatically generate the JSON Schema from your domain objects and later convert the structured response into domain-specific instances:

```java
record MathReasoning(
    @JsonProperty(required = true, value = "steps") Steps steps,
    @JsonProperty(required = true, value = "final_answer") String finalAnswer) {

    record Steps(
        @JsonProperty(required = true, value = "items") Items[] items) {

        record Items(
            @JsonProperty(required = true, value = "explanation") String explanation,
            @JsonProperty(required = true, value = "output") String output) {
        }
    }
}

var outputConverter = new BeanOutputConverter<>(MathReasoning.class);

Prompt prompt = new Prompt("how can I solve 8x + 7 = -23",
        OllamaChatOptions.builder()
            .model(OllamaModel.LLAMA3_2.getName())
            .outputSchema(outputConverter.getJsonSchema())  // Get JSON Schema as string
            .build());

ChatResponse response = this.ollamaChatModel.call(this.prompt);
String content = this.response.getResult().getOutput().getText();

MathReasoning mathReasoning = this.outputConverter.convert(this.content);
```

> [!note] 说明
> 请确保使用 `@JsonProperty(required = true,…)` 注解来生成能够准确将字段标记为 `required` 的 schema。尽管这对 JSON Schema 而言是可选的，但建议这样做，以确保结构化响应正常工作。

> [!quote]- 英文原文
> Ensure you use the `@JsonProperty(required = true,…)` annotation for generating a schema that accurately marks fields as `required`. Although this is optional for JSON Schema, it’s recommended for the structured response to function correctly.

### API 方法：.format() 与 .outputSchema()（API Methods: .format() vs .outputSchema()）

Spring AI 提供两种配置结构化输出的方法：

| 方法 | 使用场景 | 示例 |
| --- | --- | --- |
| `.format("json")` | 简单的 JSON 模式 - 任意结构 | `.format("json")` |
| `.outputSchema(jsonSchemaString)` | JSON Schema 模式 - 强制结构 | `.outputSchema("{\"type\":\"object\",…}")` |
| `.format(mapObject)` | JSON Schema 模式 - 替代 API | `.format(new JsonMapper().readValue(schema, Map.class))` |

> [!quote]- 英文原文
> Spring AI provides two methods for configuring structured output:
>
> | Method | Use Case | Example |
> | --- | --- | --- |
> | `.format("json")` | Simple JSON mode - any structure | `.format("json")` |
> | `.outputSchema(jsonSchemaString)` | JSON Schema mode - enforced structure | `.outputSchema("{\"type\":\"object\",…}")` |
> | `.format(mapObject)` | JSON Schema mode - alternative API | `.format(new JsonMapper().readValue(schema, Map.class))` |

> [!tip] 提示
> 对大多数用例，请使用 `.outputSchema(jsonSchemaString)` 进行 JSON Schema 校验，或使用 `.format("json")` 获得简单的 JSON 输出。也支持 `.format(Map)` 方式，但需要手动解析 JSON。

> [!quote]- 英文原文
> For most use cases, use `.outputSchema(jsonSchemaString)` for JSON Schema validation or `.format("json")` for simple JSON output. The `.format(Map)` approach is also supported but requires manual JSON parsing.

## OpenAI API 兼容性（OpenAI API Compatibility）

Ollama 兼容 OpenAI API，你可以使用 [[OpenAI Chat|Spring AI OpenAI]] 客户端与 Ollama 通信并使用工具。为此，你需要将 OpenAI 的基础 URL 配置为你的 Ollama 实例：`spring.ai.openai.chat.base-url=http://localhost:11434/v1`，并选择所提供的某个 Ollama 模型：`spring.ai.openai.chat.model=mistral`。

> [!quote]- 英文原文
> Ollama is OpenAI API-compatible and you can use the [[OpenAI Chat|Spring AI OpenAI]] client to talk to Ollama and use tools. For this, you need to configure the OpenAI base URL to your Ollama instance: `spring.ai.openai.chat.base-url=http://localhost:11434/v1` and select one of the provided Ollama models: `spring.ai.openai.chat.model=mistral`.

> [!tip] 提示
> 在将 OpenAI 客户端与 Ollama 一起使用时，你可以通过 [[OpenAI-Compatible Endpoints|`extraBody` 选项]] 传递 Ollama 特有的参数（例如 `top_k`、`repeat_penalty`、`num_predict`）。这样，你在使用 OpenAI 客户端的同时也能充分利用 Ollama 的全部能力。

> [!quote]- 英文原文
> When using the OpenAI client with Ollama, you can pass Ollama-specific parameters (like `top_k`, `repeat_penalty`, `num_predict`) using the [[OpenAI-Compatible Endpoints|`extraBody` option]]. This allows you to leverage Ollama’s full capabilities while using the OpenAI client.

![Ollama 的 OpenAI API 兼容性](<assets/Chat 02.jpg>)

*图 2 — Ollama 的 OpenAI API 兼容性（Ollama OpenAI API compatibility）*

### 通过 OpenAI 兼容接口获取推理内容（Reasoning Content via OpenAI Compatibility）

Ollama 的 OpenAI 兼容端点支持为具备思考能力的模型（例如 `qwen3:*-thinking`、`deepseek-r1`、`deepseek-v3.1`）提供 `reasoning_content` 字段。当使用 Spring AI OpenAI 客户端连接 Ollama 时，模型的推理过程会自动捕获为助手消息的 `ReasoningPart`，可通过 `getOutput().getReasoning()` 获取。

> [!quote]- 英文原文
> Ollama’s OpenAI-compatible endpoint supports the `reasoning_content` field for thinking-capable models (such as `qwen3:*-thinking`, `deepseek-r1`, `deepseek-v3.1`). When using the Spring AI OpenAI client with Ollama, the model’s reasoning process is automatically captured as the `ReasoningPart`s of the assistant message, `getOutput().getReasoning()`.

> [!note] 说明
> 这是使用 Ollama 原生思考模式 API 的一种替代方案（记录于上文[[Ollama Chat#思考模式（推理）（Thinking Mode (Reasoning)）|思考模式（推理）]]）。两种方式都适用于 Ollama 的思考模型，但 OpenAI 兼容端点使用的字段名是 `reasoning_content`，而不是 `thinking`。

> [!quote]- 英文原文
> This is an alternative to using Ollama’s native thinking mode API (documented in [[Ollama Chat#思考模式（推理）（Thinking Mode (Reasoning)）|Thinking Mode (Reasoning)]] above). Both approaches work with Ollama’s thinking models, but the OpenAI-compatible endpoint uses the `reasoning_content` field name instead of `thinking`.

下面是一个通过 OpenAI 客户端访问 Ollama 推理内容的示例：

> [!quote]- 英文原文
> Here’s an example of accessing reasoning content from Ollama through the OpenAI client:

```java
// Configure Spring AI OpenAI client to point to Ollama
@Configuration
class OllamaConfig {
    @Bean
    OpenAiChatModel ollamaChatModel() {
        return OpenAiChatModel.builder()
            .options(OpenAiChatOptions.builder()
                .baseUrl("http://localhost:11434/v1")
                .apiKey("ollama")
                .model("deepseek-r1")  // or qwen3, deepseek-v3.1, etc.
                .build())
            .build();
    }
}

// Use the model with thinking-capable models
ChatResponse response = chatModel.call(
    new Prompt("How many letter 'r' are in the word 'strawberry'?"));

// Access the reasoning process
String reasoning = response.getResult().getOutput().getReasoning().stream()
    .map(ReasoningPart::text)
    .filter(Objects::nonNull)
    .collect(Collectors.joining());
if (!reasoning.isEmpty()) {
    System.out.println("Model's reasoning process:");
    System.out.println(reasoning);
}

// Get the final answer
String answer = response.getResult().getOutput().getText();
System.out.println("Answer: " + answer);
```

> [!tip] 提示
> 在 Ollama（0.12+）中，具备思考能力的模型通过 OpenAI 兼容端点访问时会自动启用思考模式。推理内容会被自动捕获，无需额外配置。

> [!quote]- 英文原文
> Thinking-capable models in Ollama (0.12+) automatically enable thinking mode when accessed through the OpenAI-compatible endpoint. The reasoning content is captured automatically without requiring additional configuration.

有关通过 Spring AI OpenAI 使用 Ollama 的示例，请查看 [OllamaWithOpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/OllamaWithOpenAiChatModelIT.java) 测试。

> [!quote]- 英文原文
> Check the [OllamaWithOpenAiChatModelIT.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/OllamaWithOpenAiChatModelIT.java) tests for examples of using Ollama over Spring AI OpenAI.

## HuggingFace 模型（HuggingFace Models）

Ollama 开箱即可访问所有 [GGUF Hugging Face](https://huggingface.co/models?library=gguf&sort=trending) 聊天模型。你可以按名称拉取其中任意一个模型：`ollama pull hf.co/<username>/<model-repository>`，或配置自动拉取策略：[[Ollama Chat#自动拉取模型（Auto-pulling Models）|自动拉取模型]]：

> [!quote]- 英文原文
> Ollama can access, out of the box, all [GGUF Hugging Face](https://huggingface.co/models?library=gguf&sort=trending) Chat Models. You can pull any of these models by name: `ollama pull hf.co/<username>/<model-repository>` or configure the auto-pulling strategy: [[Ollama Chat#自动拉取模型（Auto-pulling Models）|Auto-pulling Models]]:

```none
spring.ai.ollama.chat.model=hf.co/bartowski/gemma-2-2b-it-GGUF
spring.ai.ollama.init.pull-model-strategy=always
```

- `spring.ai.ollama.chat.model`：指定要使用的 [Hugging Face GGUF 模型](https://huggingface.co/models?library=gguf&sort=trending)。

- `spring.ai.ollama.init.pull-model-strategy=always`：（可选）在启动时启用自动模型拉取。对于生产环境，你应该预先下载模型以避免延迟：`ollama pull hf.co/bartowski/gemma-2-2b-it-GGUF`。

> [!quote]- 英文原文
> - `spring.ai.ollama.chat.model`: Specifies the [Hugging Face GGUF model](https://huggingface.co/models?library=gguf&sort=trending) to use.
>
> - `spring.ai.ollama.init.pull-model-strategy=always`: (optional) Enables automatic model pulling at startup time. For production, you should pre-download the models to avoid delays: `ollama pull hf.co/bartowski/gemma-2-2b-it-GGUF`.

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-ollama` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-ollama` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加 `application.yaml` 文件，以启用并配置 Ollama 聊天模型：

> [!quote]- 英文原文
> Add a `application.yaml` file, under the `src/main/resources` directory, to enable and configure the Ollama chat model:

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: mistral
        temperature: 0.7
```

> [!tip] 提示
> 将 `base-url` 替换为你的 Ollama 服务器 URL。

> [!quote]- 英文原文
> Replace the `base-url` with your Ollama server URL.

这会创建一个 `OllamaChatModel` 实现，你可以将其注入到自己的类中。下面是一个使用该聊天模型生成文本的简单 `@RestController` 类的示例。

> [!quote]- 英文原文
> This will create an `OllamaChatModel` implementation that you can inject into your classes. Here is an example of a simple `@RestController` class that uses the chat model for text generations.

```java
@RestController
public class ChatController {

    private final OllamaChatModel chatModel;

    @Autowired
    public ChatController(OllamaChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/generate")
    public Map<String,String> generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", this.chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
	public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        Prompt prompt = new Prompt(new UserMessage(message));
        return this.chatModel.stream(prompt);
    }

}
```

## 手动配置（Manual Configuration）

如果你不想使用 Spring Boot 自动配置，可以在应用中手动配置 `OllamaChatModel`。[OllamaChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/OllamaChatModel.java) 实现了 `ChatModel` 和 `StreamingChatModel`，并使用[[Ollama Chat#底层 OllamaApi 客户端（Low-level OllamaApi Client）|底层 OllamaApi 客户端]]连接 Ollama 服务。

> [!quote]- 英文原文
> If you don’t want to use the Spring Boot auto-configuration, you can manually configure the `OllamaChatModel` in your application. The [OllamaChatModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/OllamaChatModel.java) implements the `ChatModel` and `StreamingChatModel` and uses the [[Ollama Chat#底层 OllamaApi 客户端（Low-level OllamaApi Client）|Low-level OllamaApi Client]] to connect to the Ollama service.

要使用它，请将 `spring-ai-ollama` 依赖添加到项目的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> To use it, add the `spring-ai-ollama` dependency to your project’s Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-ollama</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-ollama'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!tip] 提示
> `spring-ai-ollama` 依赖还提供了对 `OllamaEmbeddingModel` 的访问。有关 `OllamaEmbeddingModel` 的更多信息，请参阅 [[Ollama Embeddings|Ollama 嵌入模型]] 一节。

> [!quote]- 英文原文
> The `spring-ai-ollama` dependency provides access also to the `OllamaEmbeddingModel`. For more information about the `OllamaEmbeddingModel` refer to the [[Ollama Embeddings|Ollama Embedding Model]] section.

接下来，创建一个 `OllamaChatModel` 实例，并用它发送文本生成请求：

> [!quote]- 英文原文
> Next, create an `OllamaChatModel` instance and use it to send requests for text generation:

```java
var ollamaApi = OllamaApi.builder().build();

var chatModel = OllamaChatModel.builder()
                    .ollamaApi(ollamaApi)
                    .options(
                        OllamaChatOptions.builder()
                            .model(OllamaModel.MISTRAL)
                            .temperature(0.9)
                            .build())
                    .build();

ChatResponse response = this.chatModel.call(
    new Prompt("Generate the names of 5 famous pirates."));

// Or with streaming responses
Flux<ChatResponse> response = this.chatModel.stream(
    new Prompt("Generate the names of 5 famous pirates."));
```

`OllamaChatOptions` 为所有聊天请求提供配置信息。

> [!quote]- 英文原文
> The `OllamaChatOptions` provides the configuration information for all chat requests.

## 底层 OllamaApi 客户端（Low-level OllamaApi Client）

[OllamaApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaApi.java) 为 Ollama 聊天补全 API [Ollama Chat Completion API](https://github.com/ollama/ollama/blob/main/docs/api.md#generate-a-chat-completion) 提供了轻量级的 Java 客户端。

> [!quote]- 英文原文
> The [OllamaApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaApi.java) provides a lightweight Java client for the Ollama Chat Completion API [Ollama Chat Completion API](https://github.com/ollama/ollama/blob/main/docs/api.md#generate-a-chat-completion).

下面的类图展示了 `OllamaApi` 的聊天接口和构建块：

> [!quote]- 英文原文
> The following class diagram illustrates the `OllamaApi` chat interfaces and building blocks:

![OllamaApi 聊天补全 API 示意图](<assets/Chat 03.jpg>)

*图 3 — OllamaApi 聊天补全 API 示意图（OllamaApi Chat Completion API Diagram）*

> [!note] 说明
> `OllamaApi` 是底层 API，不建议直接使用。请改用 `OllamaChatModel`。

> [!quote]- 英文原文
> The `OllamaApi` is a low-level API and is not recommended for direct use. Use the `OllamaChatModel` instead.

下面是一个展示如何以编程方式使用该 API 的简单代码片段：

> [!quote]- 英文原文
> Here is a simple snippet showing how to use the API programmatically:

```java
OllamaApi ollamaApi = OllamaApi.builder()
    .baseUrl("YOUR_HOST:YOUR_PORT")
    .build();

// Sync request
var request = ChatRequest.builder("orca-mini")
    .stream(false) // not streaming
    .messages(List.of(
            Message.builder(Role.SYSTEM)
                .content("You are a geography teacher. You are talking to a student.")
                .build(),
            Message.builder(Role.USER)
                .content("What is the capital of Bulgaria and what is the size? "
                        + "What is the national anthem?")
                .build()))
    .options(OllamaChatOptions.builder().temperature(0.9).build())
    .build();

ChatResponse response = this.ollamaApi.chat(this.request);

// Streaming request
var request2 = ChatRequest.builder("orca-mini")
    .stream(true) // streaming
    .messages(List.of(Message.builder(Role.USER)
        .content("What is the capital of Bulgaria and what is the size? " + "What is the national anthem?")
        .build()))
    .options(OllamaChatOptions.builder().temperature(0.9).build().toMap())
    .build();

Flux<ChatResponse> streamingResponse = this.ollamaApi.streamingChat(this.request2);
```

**来源**：[Ollama 聊天](https://docs.spring.io/spring-ai/reference/integrations/models/ollama/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20
