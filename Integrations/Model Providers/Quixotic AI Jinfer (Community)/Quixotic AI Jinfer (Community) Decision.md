---
title: Quixotic AI 决策模型
source: https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/decision.html
source_title: Quixotic AI Decision Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Quixotic AI 决策模型（Quixotic AI Decision Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) 是来自 [Quixotic AI](https://qxotic.ai) 项目的纯 JVM 推理引擎。它通过[[Decision Models|决策模型]] API 在应用程序的 JVM 内运行 GGUF 决策模型，无需 API 密钥或外部服务。决策模型会从一组已知的可能结果中选出一个结果，例如“是”或“否”、若干类别之一，或某个等级量表上的等级，并告诉你每种结果的可能性有多大。

> [!quote]- 英文原文
> [jinfer](https://github.com/qxoticai/qxotic/tree/main/jinfer) is a pure-JVM inference engine from the [Quixotic AI](https://qxotic.ai) project. It runs GGUF decision models inside your application’s JVM, without an API key or external service, through the [[Decision Models]] API. A decision model picks one result from a known set of possible results, such as yes or no, one of a few categories, or a level on a scale, and tells you how likely each result is.

`JinferDecisionModel` 在一次模型前向传播中回答一次调用的所有问题，而不生成文本。

> [!quote]- 英文原文
> `JinferDecisionModel` answers all the questions of a call in one forward pass of the model, without generating text.

> [!note] 说明
> jinfer Spring AI 集成是由 Quixotic AI 项目维护的外部模块，不属于 Spring AI 仓库。其构件以 `com.qxotic` 组名发布到 Maven Central。有关最新详细信息，请参阅 [jinfer Spring AI README](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-spring-ai)。

> [!quote]- 英文原文
> The jinfer Spring AI integration is an external module maintained by the Quixotic AI project, not part of the Spring AI repository. Its artifacts are published to Maven Central under the `com.qxotic` group. See the [jinfer Spring AI README](https://github.com/qxoticai/qxotic/tree/main/jinfer/jinfer-spring-ai) for the latest details.

## 前置条件（Prerequisites）

- 需要与 [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI 聊天]]相同的 Java 25、JVM 参数和 Spring Boot 要求。

- 类路径上需要一个决策模型系列：

| 模型 | 输入 | 构件 |
| --- | --- | --- |
| [Liquid AI d1](https://huggingface.co/LiquidAI/d1-2B-GGUF) | 文本、图像和视频 | `jinfer-lfm3` |
| [Liquid AI d1-Omni](https://huggingface.co/LiquidAI/d1-Omni-2B-GGUF) | 文本、图像、视频和音频 | `jinfer-lfm3` |
| [vLLM Semantic Router d3](https://huggingface.co/ggml-org/vllm-d3-mini-GGUF)（edge、lite、nano 和 mini） | 文本和图像 | `jinfer-qwen35` |

> [!quote]- 英文原文
> - The same Java 25, JVM flags and Spring Boot requirements as [[Quixotic AI Jinfer (Community) Chat#前置条件（Prerequisites）|Quixotic AI Chat]].
>
> - A decision model family on the classpath:
>
> | Model | Input | Artifact |
> | --- | --- | --- |
> | [Liquid AI d1](https://huggingface.co/LiquidAI/d1-2B-GGUF) | Text, images and video | `jinfer-lfm3` |
> | [Liquid AI d1-Omni](https://huggingface.co/LiquidAI/d1-Omni-2B-GGUF) | Text, images, video and audio | `jinfer-lfm3` |
> | [vLLM Semantic Router d3](https://huggingface.co/ggml-org/vllm-d3-mini-GGUF) (edge, lite, nano and mini) | Text and images | `jinfer-qwen35` |

模型既可以配置为本地 `.gguf` 路径，也可以配置为[[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）|模型引用]]，例如 `LiquidAI/d1-2B-GGUF:Q8_0`。模型引用会在应用程序启动时，或在你自行构建模型时下载，随后被缓存。无需 API 密钥或外部服务。

> [!quote]- 英文原文
> Models are configured as a local `.gguf` path or as a [[Quixotic AI Jinfer (Community) Chat#模型引用（Model References）|model reference]], such as `LiquidAI/d1-2B-GGUF:Q8_0`. A model reference is downloaded when the application starts, or when you build the model yourself, and then cached. No API key or external service is required.

## 自动配置（Auto-configuration）

添加 jinfer Spring Boot starter 和一个决策模型系列。按照 [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI 聊天]]中的说明导入两个 BOM。

> [!quote]- 英文原文
> Add the jinfer Spring Boot starter and a decision model family. Import both BOMs as shown in [[Quixotic AI Jinfer (Community) Chat#自动配置（Auto-configuration）|Quixotic AI Chat]].

**Maven**

```xml
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-spring-ai-spring-boot-starter</artifactId>
</dependency>
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-lfm3</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'com.qxotic:jinfer-spring-ai-spring-boot-starter'
    implementation 'com.qxotic:jinfer-lfm3'
}
```

### 决策属性（Decision Properties）

> [!note] 说明
> `spring.ai.model.decision` 属性用于启用和禁用决策自动配置。
>
> 要启用它，请设置 `spring.ai.model.decision=jinfer`。与嵌入模型一样，仅设置 `spring.ai.jinfer.decision.model` 并不能启用它。
>
> 要禁用它，请不要设置 `spring.ai.model.decision`，或将其设置为任何其他值，例如 `none`。

> [!quote]- 英文原文
> The `spring.ai.model.decision` property enables and disables the decision auto-configuration.
>
> To enable it, set `spring.ai.model.decision=jinfer`. As for embeddings, setting `spring.ai.jinfer.decision.model` alone does not enable it.
>
> To disable it, leave `spring.ai.model.decision` unset or set it to any other value, such as `none`.

前缀 `spring.ai.jinfer.decision` 是配置 jinfer 决策模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.jinfer.decision` is the property prefix to configure the jinfer decision model.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.decision` | 启用 jinfer 决策模型。将其设置为 `jinfer`。 | - |
| `spring.ai.jinfer.decision.model` | **必需。** 决策模型的本地 GGUF 路径或模型引用。 | - |
| `spring.ai.jinfer.decision.companions.media` | 模型的多模态投影器（`mmproj`），以路径或模型引用指定。使用图像、视频和音频输入时必需。 | - |
| `spring.ai.jinfer.decision.context-capacity` | 一次输入及其所有问题的 token 数上限；媒体嵌入的每一行计为一个 token。`0` 使用 4096，若模型的最大上下文长度更小则使用该长度。`-1` 使用模型的最大上下文长度。超过模型最大值的值会导致启动失败。 | `0` |
| `spring.ai.jinfer.decision.independent` | 将一次调用中的每个问题都当作单独提问来回答。参见[[Quixotic AI Jinfer (Community) Decision#在一次调用中提出多个问题（Several Questions in One Call）\|在一次调用中提出多个问题]]。 | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.model.decision` | Enables the jinfer decision model. Set it to `jinfer`. | - |
> | `spring.ai.jinfer.decision.model` | **Required.** A local GGUF path or a model reference for a decision model. | - |
> | `spring.ai.jinfer.decision.companions.media` | The model’s multimodal projector (`mmproj`), given as a path or a model reference. Required for image, video and audio input. | - |
> | `spring.ai.jinfer.decision.context-capacity` | The upper bound of an input together with its questions, in tokens, where each row of media embeddings counts as one token. `0` uses 4096, or the model’s maximum context length when it is smaller. `-1` uses the model’s maximum context length. A value above the model’s maximum fails at startup. | `0` |
> | `spring.ai.jinfer.decision.independent` | Answers each question of a call as if it were asked alone. See [[Quixotic AI Jinfer (Community) Decision#在一次调用中提出多个问题（Several Questions in One Call）\|Several Questions in One Call]]. | `false` |

Liquid AI 的 d1 配置如下所示，其中包含用于图像和视频输入的投影器：

> [!quote]- 英文原文
> A configuration for Liquid AI’s d1, with its projector for image and video input, looks like this:

```yaml
spring:
  ai:
    model:
      decision: jinfer
    jinfer:
      decision:
        model: LiquidAI/d1-2B-GGUF:Q8_0
        companions:
          media: LiquidAI/d1-2B-GGUF/mmproj-d1-2B-F16.gguf
```

自动配置会创建一个 `JinferDecisionModel` bean，除非应用程序定义了自己的 `DecisionModel` bean。Spring 会在应用程序关闭时关闭该 bean，从而释放模型权重。要更改视频帧的采样方式，请声明一个 `VideoSampler` bean。

> [!quote]- 英文原文
> The auto-configuration creates a `JinferDecisionModel` bean, unless the application defines its own `DecisionModel` bean. Spring closes the bean at application shutdown, which releases the model weights. To change how video frames are sampled, declare a `VideoSampler` bean.

## 运行时选项（Runtime Options）

`JinferDecisionModel` 没有选项类。模型、上下文容量和 `independent` 设置在构建模型时固定。

> [!quote]- 英文原文
> `JinferDecisionModel` has no options class. The model, the context capacity and the `independent` setting are fixed when the model is built.

可移植的 `DecisionOptions` 可以被接受，但如果某个 `model` 选项与已加载的模型不同，就会抛出 `UnsupportedOperationException`，因为每个 `JinferDecisionModel` 都绑定到一个 GGUF 文件。已加载模型的名称就是其文件名，例如 `d1-2B-Q8_0.gguf`。

> [!quote]- 英文原文
> The portable `DecisionOptions` are accepted, but a `model` option that differs from the loaded model fails with an `UnsupportedOperationException`, because each `JinferDecisionModel` is bound to one GGUF file. The name of the loaded model is its file name, such as `d1-2B-Q8_0.gguf`.

## 在一次调用中提出多个问题（Several Questions in One Call）

默认情况下，一次调用中的多个问题会按照模型训练时处理多个问题的方式一并处理。d1 和 d1-Omni 会为一次调用中的所有问题只读取一次输入，这比每个问题调用一次快数倍。但相应地，问题之间并不隔离，因此某个答案可能会随着同一次调用中的其他问题而变化。

> [!quote]- 英文原文
> By default, the questions of a call are taken the way the model was trained to take several of them. d1 and d1-Omni read the input once for all the questions of a call, which is several times faster than one call per question. In exchange, the questions are not isolated from each other, so an answer can shift with the other questions of the call.

设置 `spring.ai.jinfer.decision.independent=true`，或在 builder 上调用 `independent(true)`，即可将每个问题当作单独提问来回答。d3 未经受多问题同时读取的训练，因此无论如何都会单独回答每个问题。

> [!quote]- 英文原文
> Set `spring.ai.jinfer.decision.independent=true`, or `independent(true)` on the builder, to answer each question as if it were asked alone. d3 is not trained to read several questions together, so it answers each question alone either way.

## 支持的功能（Supported Features）

| 功能 | 支持 | 说明 |
| --- | --- | --- |
| 文本输入 | 是 |  |
| 带媒体的文本 | 是 | d1 可读取图像和视频，d1-Omni 还可读取音频，d3 可读取图像。必须配置 `media` companion。请以本地文件提供视频，并在 `new Media(mimeType, uri)` 中使用 `file:` URI：内联视频字节和远程 URL 会失败。视频帧使用 `ffmpeg` 采样，且 `ffmpeg` 必须在 `PATH` 上。 |
| 字段输入 | 是 | 字段会以 JSON 形式发送给模型，这正是 d1 训练时采用的形式，因此请使用 `LinkedHashMap` 保持字段顺序。包含内容部分的字段会作为其文本发送，其中的媒体会添加到输入中。仅包含媒体的字段会按其媒体类型发送，例如 `image`。 |
| 对话输入 | 是 | 对话会以 `{"messages": […]}` 对话记录的形式发送，与 System One 集成发送的形式相同。工具调用和工具结果会发送，推理内容不会。包含媒体的消息会导致 `UnsupportedOperationException`，因此请改用 `content(…)` 传递媒体。 |
| 概率 | 是 | 适用于所有三类问题。 |
| 置信度 | 是 | 适用于选择类和评分类答案：最可能选项或等级的概率。 |
| 拒答 | 否 |  |
| 响应 ID | 否 | `response.getMetadata().getId()` 为 `null`。 |
| 模型名称 | 是 | 已加载 GGUF 的文件名；对于使用你的代码所加载的权重构建的模型，则为 `null`。 |
| Token 用量 | 是 | 输入 token 是调用所读取的 token，其中媒体嵌入的每一行计为一个 token。决策不生成文本，因此输出 token 为 `0`。 |

> [!quote]- 英文原文
> | Feature | Supported | Notes |
> | --- | --- | --- |
> | Text input | Yes |  |
> | Text with media | Yes | d1 reads images and video, d1-Omni also reads audio, and d3 reads images. The `media` companion must be configured. Give a video as a local file, with a `file:` URI in `new Media(mimeType, uri)`: inline video bytes and remote URLs fail. Video frames are sampled with `ffmpeg`, which must be on the `PATH`. |
> | Fields input | Yes | The fields are sent to the model as JSON, the form d1 was trained on, so use a `LinkedHashMap` to keep their order. A field that holds content parts is sent as its text, and its media are added to the input. A field that holds only media is sent as the kinds of its media, such as `image`. |
> | Conversation input | Yes | The conversation is sent as a `{"messages": […]}` transcript, as the System One integration sends it. Tool calls and tool results are sent, reasoning is not. A message that holds media fails with an `UnsupportedOperationException`, so pass media with `content(…)` instead. |
> | Probabilities | Yes | For all three kinds of questions. |
> | Confidence | Yes | For choice and score answers: the probability of the most likely option or level. |
> | Refusals | No |  |
> | Response id | No | `response.getMetadata().getId()` is `null`. |
> | Model name | Yes | The file name of the loaded GGUF, or `null` for a model built from weights that your code loaded. |
> | Token usage | Yes | The input tokens are the tokens that the call read, where each row of media embeddings counts as one token. A decision generates no text, so the output tokens are `0`. |

`ChoiceAnswer` 选择最可能的选项；如果有多个选项的可能性相同，则选择列在第一位的选项。`ScoreAnswer` 的 `getValue()` 是预期等级，即按概率加权的平均等级。

> [!quote]- 英文原文
> A `ChoiceAnswer` selects the most likely option, and the first one listed when several are equally likely. The `getValue()` of a `ScoreAnswer` is the expected level, the average level weighted by the probabilities.

例如，要针对客户随消息发送的一张照片提问：

> [!quote]- 英文原文
> For example, to ask about a photo that a customer sent with their message:

```java
Media photo = new Media(MimeTypeUtils.IMAGE_JPEG, new FileSystemResource("parcel.jpg"));

DecisionResponse response = decisionModel.call(DecisionPrompt.builder()
    .content(TextPart.of("The parcel arrived like this. Can I get a refund?"),
            MediaPart.of(photo))
    .question("damaged", YesNoQuestion.of("Is the parcel damaged?"))
    .build());
```

## 可观测性（Observability）

Spring AI 将这些调用作为 `decision` 操作来观测，其中 `gen_ai.system` 键的值为 `jinfer`，`gen_ai.request.model` 键的值为已加载 GGUF 的文件名。自动配置会使用应用程序的 `ObservationRegistry` 以及可选的 `DecisionModelObservationConvention` bean。当你自行构建模型时，请通过 builder 上的 `observationRegistry(…)` 和 `observationConvention(…)` 传入它们。参见[[Observability#决策模型（Decision Model）|决策模型可观测性]]。

> [!quote]- 英文原文
> Spring AI observes the calls as `decision` operations, with `jinfer` as the `gen_ai.system` key and the file name of the loaded GGUF as the `gen_ai.request.model` key. The auto-configuration uses the application’s `ObservationRegistry` and an optional `DecisionModelObservationConvention` bean. When you build the model yourself, pass them with `observationRegistry(…)` and `observationConvention(…)` on the builder. See [[Observability#决策模型（Decision Model）|Decision Model observability]].

## 并发与资源（Concurrency and Resources）

`JinferDecisionModel` 一次只处理一个调用：并发调用会在公平队列中等待。如需并行调用，请构建多个实例。要在这些实例之间共享权重，请使用 `Models.loadDecisionModel(path, arena, companions)` 将模型一次性加载到由你的代码管理的 arena 中，然后通过 `model(loaded)` 构建每个实例。请先关闭这些实例，再关闭 arena。

> [!quote]- 英文原文
> A `JinferDecisionModel` processes one call at a time: concurrent calls wait in a fair queue. For parallel calls, build several instances. To share the weights between them, load the model once into an arena that your code manages with `Models.loadDecisionModel(path, arena, companions)`, and build each instance with `model(loaded)`. Close the instances before you close the arena.

`close()` 会等待正在进行的调用完成，然后释放模型状态以及该实例加载的权重。之后的调用会抛出 `IllegalStateException`。

> [!quote]- 英文原文
> `close()` waits for the call in progress to finish, then frees the model state and the weights that the instance loaded. Later calls fail with an `IllegalStateException`.

## 示例控制器（Sample Controller）

starter 会创建一个 `DecisionModel` bean，你可以将其注入到自己的类中。下面是一个简单的 `@RestController`，它使用该 bean 对客户消息进行分类：

> [!quote]- 英文原文
> The starter creates a `DecisionModel` bean that you can inject into your classes. Here is a simple `@RestController` that uses it to sort customer messages:

```java
@RestController
public class DecisionController {

    private final DecisionModel decisionModel;

    public DecisionController(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    @GetMapping("/ai/decision")
    public Map<String, Object> triage(@RequestParam(value = "message",
            defaultValue = "Where is my order? I ordered it two weeks ago.") String message) {
        DecisionResponse response = this.decisionModel.call(DecisionPrompt.builder()
            .text(message)
            .question("defect", YesNoQuestion.of("Does the customer report a defect?"))
            .question("topic", ChoiceQuestion.of("What is the message about?",
                    "delivery", "product", "account", "other"))
            .build());
        return Map.of("defect", response.getYesNo("defect").isYes(),
                "topic", response.getChoice("topic").getValue());
    }

}
```

## 手动配置（Manual Configuration）

要在不使用 Spring Boot 自动配置的情况下使用 jinfer，请将 starter 替换为 `com.qxotic:jinfer-spring-ai`，并保留 BOM 和模型系列：

> [!quote]- 英文原文
> To use jinfer without Spring Boot auto-configuration, replace the starter with `com.qxotic:jinfer-spring-ai` and keep the BOMs and the model family:

**Maven**

```xml
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-spring-ai</artifactId>
</dependency>
<dependency>
    <groupId>com.qxotic</groupId>
    <artifactId>jinfer-lfm3</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'com.qxotic:jinfer-spring-ai'
    implementation 'com.qxotic:jinfer-lfm3'
}
```

然后构建模型：

> [!quote]- 英文原文
> Then build the model:

```java
try (var decisionModel = JinferDecisionModel.builder()
        // or .modelPath(Path.of("d1-2B-Q8_0.gguf"))
        .model("LiquidAI/d1-2B-GGUF:Q8_0")
        // the projector, for images and video
        .companion("media", "LiquidAI/d1-2B-GGUF/mmproj-d1-2B-F16.gguf")
        .build()) {

    DecisionResponse response = decisionModel.call(DecisionPrompt.builder()
        .text("My new headphones arrived yesterday, but the left side doesn't work. Can I get my money back?")
        .question("defect", YesNoQuestion.builder()
            .text("Does the customer report a defect?")
            .whenYes("Part of the item does not work as it should")
            .whenNo("The item works, and the message is about something else")
            .build())
        .question("topic", ChoiceQuestion.builder()
            .text("What is the message about?")
            .option("delivery", "Where an order is, or when it will arrive")
            .option("product", "A problem with an item the customer received")
            .option("account", "Login, address or payment details")
            .option("other", "None of the above")
            .build())
        .question("satisfaction", ScoreQuestion.of("How satisfied is the customer?", "unhappy", "neutral", "happy"))
        .build());

    boolean defect = response.getYesNo("defect").isYes();
    String topic = response.getChoice("topic").getValue();
    int satisfaction = response.getScore("satisfaction").getNearestLevel();
}
```

当你自行构建模型时，应用程序负责管理它：请使用 try-with-resources，或在应用程序关闭时将其关闭。使用 `companionPath(capability, path)` 配置本地 companion 文件。

> [!quote]- 英文原文
> When you build the model yourself, your application owns it: use try-with-resources or close it at shutdown. Configure local companion files with `companionPath(capability, path)`.

## 相关页面（Related Pages）

- [[Quixotic AI Jinfer (Community) Chat|Quixotic AI 聊天]]

- [[Quixotic AI Jinfer (Community) Embeddings|Quixotic AI 嵌入与重排序]]

- [[Decision Models|决策模型 API]]

> [!quote]- 英文原文
> - [[Quixotic AI Jinfer (Community) Chat|Quixotic AI Chat]]
>
> - [[Quixotic AI Jinfer (Community) Embeddings|Quixotic AI Embeddings and Reranking]]
>
> - [[Decision Models|Decision Model API]]

**来源**：[Quixotic AI Decision Models](https://docs.spring.io/spring-ai/reference/integrations/models/jinfer/decision.html) · Spring AI 2.1.1 · 译于 2026-12-20
