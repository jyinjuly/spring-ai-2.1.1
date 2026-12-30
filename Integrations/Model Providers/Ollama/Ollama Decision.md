---
title: Ollama 决策模型
source: https://docs.spring.io/spring-ai/reference/integrations/models/ollama/decision.html
source_title: Ollama Decision Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Ollama 决策模型（Ollama Decision Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

借助 [Ollama](https://ollama.com/)，你可以在自己的机器上运行决策模型，并通过[[Decision Models|决策模型]] API 使用它们。决策模型会从一组已知的可能结果中选出一个结果，例如是或否、若干类别之一，或者某个等级上的一个级别，并告诉你每种结果的可能性有多大。

> [!quote]- 英文原文
> With [Ollama](https://ollama.com/), you can run decision models on your own machine and use them through the [[Decision Models]] API. A decision model picks one result from a known set of possible results, such as yes or no, one of a few categories, or a level on a scale, and tells you how likely each result is.

`OllamaDecisionModel` 使用 Ollama 的[决策](https://docs.ollama.com/capabilities/decision)端点 `/v1/systemone`，该端点通过 [[System One|`spring-ai-systemone`]] 模块的 `SystemOneClient` 访问。此端点与聊天彼此独立，只有具备 `decision` 能力的模型才能使用它。

> [!quote]- 英文原文
> `OllamaDecisionModel` uses the Ollama [decision](https://docs.ollama.com/capabilities/decision) endpoint, `/v1/systemone`, through the `SystemOneClient` of the [[System One|`spring-ai-systemone`]] module. This endpoint is separate from chat, and only models with the `decision` capability can use it.

## 先决条件（Prerequisites）

你需要能够访问一个 Ollama 实例，例如：

- 在你的机器上[下载并安装 Ollama](https://ollama.com/download)。

- 使用 Testcontainers [[Testcontainers|运行 Ollama]]。

> [!quote]- 英文原文
> You need access to an Ollama instance, for example:
>
> - [Download and install Ollama](https://ollama.com/download) on your machine.
>
> - [[Testcontainers|Run Ollama with Testcontainers]].

决策端点需要较新版本的 Ollama。我们推荐使用 Ollama 0.40.4 或更高版本。

> [!quote]- 英文原文
> The decision endpoint needs a recent version of Ollama. We recommend Ollama 0.40.4 or later.

从 Ollama 模型库中拉取你想使用的决策模型：

> [!quote]- 英文原文
> Pull the decision model that you want to use from the Ollama model library:

```shellscript
ollama pull d1-omni:600m
```

要检查某个模型是否支持决策，请运行 `ollama show <model-name>`：其能力列表中包含 `decision`。

> [!quote]- 英文原文
> To check that a model supports decisions, run `ollama show <model-name>`: its capabilities include `decision`.

Spring AI 也可以在启动时为你拉取模型，如[[Ollama Decision#自动拉取模型（Auto-pulling Models）|自动拉取模型]]所述。

> [!quote]- 英文原文
> Spring AI can also pull the model for you at startup, as described in [[Ollama Decision#自动拉取模型（Auto-pulling Models）|Auto-pulling Models]].

## 自动配置（Auto-configuration）

Spring AI 为 Ollama 决策模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到你的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Ollama decision model. To enable it, add the following dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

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
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

该 starter 包含决策模型所需的 `spring-ai-systemone` 模块。如果你的应用不使用决策模型，请按[[Ollama Decision#决策属性（Decision Properties）|决策属性]]中的说明，用 `spring.ai.model.decision=none` 关闭其自动配置。

> [!quote]- 英文原文
> The starter includes the `spring-ai-systemone` module that the decision model needs. If your application doesn’t use the decision model, turn off its auto-configuration with `spring.ai.model.decision=none`, as described in [[Ollama Decision#决策属性（Decision Properties）|Decision Properties]].

### 连接属性（Connection Properties）

`spring.ai.ollama` 前缀是用于配置与 Ollama 连接的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.ollama` is the property prefix to configure the connection to Ollama.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.ollama.base-url | Ollama 服务器的基础 URL。 | `http://localhost:11434` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.ollama.base-url | The base URL of the Ollama server. | `http://localhost:11434` |

决策模型将请求发送到与聊天模型和嵌入模型相同的 Ollama 服务器。Ollama 不需要 API key，因此自动配置会给 `SystemOneClient` 提供一个占位密钥。

> [!quote]- 英文原文
> The decision model sends its requests to the same Ollama server as the chat and embedding models. Ollama needs no API key, so the auto-configuration gives the `SystemOneClient` a placeholder key.

以下属性用于配置 Ollama 的初始化以及[[Ollama Decision#自动拉取模型（Auto-pulling Models）|模型的自动拉取]]。

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.ollama.init.pull-model-strategy | 是否在启动时拉取模型，以及如何拉取。 | `never` |
| spring.ai.ollama.init.timeout | 等待模型拉取完成的时间。 | `5m` |
| spring.ai.ollama.init.max-retries | 拉取模型的最大重试次数。 | `0` |
| spring.ai.ollama.init.decision.include | 是否将决策模型纳入初始化。 | `true` |
| spring.ai.ollama.init.decision.additional-models | 除通过 `spring.ai.ollama.decision.model` 设置的模型外，还要拉取的其他决策模型。 | `[]` |

> [!quote]- 英文原文
> The following properties configure the Ollama initialization and the [[Ollama Decision#自动拉取模型（Auto-pulling Models）|automatic pulling of models]].
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.ollama.init.pull-model-strategy | Whether to pull models at startup, and how. | `never` |
> | spring.ai.ollama.init.timeout | How long to wait for a model to be pulled. | `5m` |
> | spring.ai.ollama.init.max-retries | The maximum number of retries for pulling a model. | `0` |
> | spring.ai.ollama.init.decision.include | Whether to include decision models in the initialization. | `true` |
> | spring.ai.ollama.init.decision.additional-models | More decision models to pull, besides the one set with `spring.ai.ollama.decision.model`. | `[]` |

### 决策属性（Decision Properties）

> [!note] 说明
> `spring.ai.model.decision` 属性用于启用和禁用决策自动配置。
>
> 要启用它，请设置 `spring.ai.model.decision=ollama`（这是默认值）。
>
> 要禁用它，请设置 `spring.ai.model.decision=none`，或任何不是 `ollama` 的值。

> [!quote]- 英文原文
> The `spring.ai.model.decision` property enables and disables the decision auto-configuration.
>
> To enable it, set `spring.ai.model.decision=ollama` (this is the default).
>
> To disable it, set `spring.ai.model.decision=none`, or any value other than `ollama`.

`spring.ai.ollama.decision` 前缀是用于配置 Ollama 决策模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.ollama.decision` is the property prefix to configure the Ollama decision model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.decision | 启用 Ollama 决策模型。 | `ollama` |
| spring.ai.ollama.decision.model | 要使用的决策模型的名称。 | `d1-omni:600m` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.decision | Enables the Ollama decision model. | `ollama` |
> | spring.ai.ollama.decision.model | The name of the decision model to use. | `d1-omni:600m` |

> [!tip] 提示
> 你可以使用 `DecisionPrompt` 的[[Ollama Decision#运行时选项（Runtime Options）|运行时选项]]，为单次调用更改 `spring.ai.ollama.decision.model` 属性。

> [!quote]- 英文原文
> You can change the `spring.ai.ollama.decision.model` property for one call, with the [[Ollama Decision#运行时选项（Runtime Options）|Runtime Options]] of the `DecisionPrompt`.

## 运行时选项（Runtime Options）

`OllamaDecisionOptions` 保存一次决策调用的各项设置。启动时，模型使用 `spring.ai.ollama.decision` 属性的设置。你可以通过在提示词上设置选项，为单次调用更改这些设置：

> [!quote]- 英文原文
> `OllamaDecisionOptions` holds the settings of a decision call. At startup, the model uses the settings of the `spring.ai.ollama.decision` properties. You can change them for one call by setting options on the prompt:

```java
DecisionResponse response = ollamaDecisionModel.call(DecisionPrompt.builder()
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
    .options(OllamaDecisionOptions.builder()
        .model("d1-omni:2b")
        .build())
    .build());

boolean defect = response.getYesNo("defect").isYes();
String topic = response.getChoice("topic").getValue();
int satisfaction = response.getScore("satisfaction").getNearestLevel();
```

模型名称是唯一的设置，因此可移植的 `DecisionOptions` 同样适用。

> [!quote]- 英文原文
> The model name is the only setting, so the portable `DecisionOptions` work too.

> [!tip] 提示
> 小型决策模型（例如 `d1-omni:600m`）在很大程度上依赖于对各个选项的描述。请像 `topic` 的各个选项那样，按每个选项所涵盖的情形来描述它。

> [!quote]- 英文原文
> Small decision models, such as `d1-omni:600m`, depend a lot on the descriptions of the options. Describe each option by the situation it covers, as the `topic` options do.

## 自动拉取模型（Auto-pulling Models）

当你的 Ollama 实例中没有模型时，Spring AI 可以自动拉取它们。拉取策略、超时时间和最大重试次数与[[Ollama Chat#自动拉取模型（Auto-pulling Models）|聊天模型]]相同。

> [!quote]- 英文原文
> Spring AI can pull models automatically when they are not available in your Ollama instance. The strategies, the timeout and the maximum number of retries are the same as for the [[Ollama Chat#自动拉取模型（Auto-pulling Models）|chat models]].

你可以在启动时拉取更多决策模型，例如在运行时才选择的模型：

> [!quote]- 英文原文
> You can pull more decision models at startup, for example models that you choose at runtime:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: when_missing
        decision:
          additional-models:
            - d1-omni:2b
```

如果只想将拉取策略应用于其他类型的模型，请从初始化中排除决策模型：

> [!quote]- 英文原文
> To apply the pulling strategy only to other types of models, exclude decision models from the initialization:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: always
        decision:
          include: false
```

> [!caution] 谨慎
> 下载模型可能需要很长时间，因此我们不建议在生产环境中自动拉取。请改为提前下载所需的模型。

> [!quote]- 英文原文
> Downloading a model can take a long time, so we don’t recommend automatic pulling in production. Instead, download the models that you need in advance.

## 支持的功能（Supported Features）

| 功能 | 支持 | 备注 |
| --- | --- | --- |
| 文本输入 | 是 |  |
| 带图像的文本 | 否 | Ollama 只对文本进行决策，因此输入中包含图像会导致调用失败。 |
| 字段输入 | 是 | 当字段顺序变化时，模型可能给出不同的答案，因此请使用 `LinkedHashMap`。 |
| 对话输入 | 是 | 工具调用和工具结果会被发送，推理内容不会。 |
| 概率 | 是 | 适用于全部三类问题。 |
| 置信度 | 是 | 适用于选择类和评分类的回答。置信度为 `0` 可能表示服务器未报告任何置信度。 |
| 拒绝 | 否 |  |
| 响应 ID | 否 | `response.getMetadata().getId()` 为 `null`。 |

> [!quote]- 英文原文
> | Feature | Supported | Notes |
> | --- | --- | --- |
> | Text input | Yes |  |
> | Text with images | No | Ollama decides about text only, so an image in the input makes the call fail. |
> | Fields input | Yes | The model can answer differently when the order of the fields changes, so use a `LinkedHashMap`. |
> | Conversation input | Yes | Tool calls and tool results are sent, reasoning is not. |
> | Probabilities | Yes | For all three kinds of questions. |
> | Confidence | Yes | For choice and score answers. A confidence of `0` can mean that the server reported none. |
> | Refusals | No |  |
> | Response id | No | `response.getMetadata().getId()` is `null`. |

## 请求与响应映射（Request and Response Mapping）

Ollama 提供 System One 协议，`OllamaDecisionModel` 对请求和响应的映射方式与 System One 集成相同。请参阅 System One 页面中的[[System One#请求映射（Request Mapping）|请求映射]]和[[System One#响应映射（Response Mapping）|响应映射]]。

> [!quote]- 英文原文
> Ollama serves the System One protocol, and `OllamaDecisionModel` maps requests and responses in the same way as the System One integration. See [[System One#请求映射（Request Mapping）|Request Mapping]] and [[System One#响应映射（Response Mapping）|Response Mapping]] on the System One page.

## 可观测性（Observability）

Spring AI 将这些调用作为 `decision` 操作进行观测，其中 `gen_ai.system` 键的值为 `ollama`。请参阅[[Observability#决策模型（Decision Model）|决策模型可观测性]]。

> [!quote]- 英文原文
> Spring AI observes the calls as `decision` operations, with `ollama` as the `gen_ai.system` key. See [[Observability#决策模型（Decision Model）|Decision Model observability]].

## 示例控制器（Sample Controller）

该 starter 会创建一个 `DecisionModel` bean，你可以将其注入到你的类中。下面是一个简单的 `@RestController`，它使用该 bean 对客户消息进行分类：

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

如果你不使用 Spring Boot，可以自行配置 `OllamaDecisionModel`。请将 `spring-ai-ollama` 依赖添加到你的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> If you don’t use Spring Boot, you can configure the `OllamaDecisionModel` yourself. Add the `spring-ai-ollama` dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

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
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

该模型需要针对同一个 Ollama 服务器使用两个客户端：

- 一个 `OllamaApi`，用于拉取模型；

- 一个 `SystemOneClient`，用于发送决策。

> [!quote]- 英文原文
> The model needs two clients for the same Ollama server:
>
> - an `OllamaApi`, to pull models;
>
> - a `SystemOneClient`, to send the decisions.

Ollama 不需要 API key，但 `SystemOneClient` 需要一个，因此请为它提供任意非空值。

> [!quote]- 英文原文
> Ollama needs no API key, but the `SystemOneClient` requires one, so give it any value that is not empty.

```java
OllamaApi ollamaApi = OllamaApi.builder().build();

SystemOneClient systemOneClient = SystemOneClient.builder()
    .baseUrl("http://localhost:11434")
    .apiKey("ollama")
    .build();

OllamaDecisionModel decisionModel = OllamaDecisionModel.builder()
    .ollamaApi(ollamaApi)
    .systemOneClient(systemOneClient)
    .decisionOptions(OllamaDecisionOptions.builder()
        .model("d1-omni:600m")
        .build())
    .build();

DecisionResponse response = decisionModel.call("Where is my order? I ordered it two weeks ago.",
        Map.of("topic", ChoiceQuestion.of("What is the message about?",
                "delivery", "product", "account", "other")));
```

当选项未设置模型时，模型使用 `d1-omni:600m`。

> [!quote]- 英文原文
> When the options set no model, the model uses `d1-omni:600m`.

## 示例代码（Example Code）

`OllamaDecisionModelIT` 测试中有更多关于如何使用 Ollama 决策模型的示例。

> [!quote]- 英文原文
> The `OllamaDecisionModelIT` test has more examples of how to use the Ollama decision model.

**来源**：[Ollama 决策模型](https://docs.spring.io/spring-ai/reference/integrations/models/ollama/decision.html) · Spring AI 2.1.1 · 译于 2026-12-20
