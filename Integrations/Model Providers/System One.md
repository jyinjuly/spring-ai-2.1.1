---
title: System One 决策模型
source: https://docs.spring.io/spring-ai/reference/integrations/models/systemone.html
source_title: System One Decision Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# System One 决策模型（System One Decision Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过[[Decision Models|决策模型]] API 支持 System One 协议。决策模型会从一组已知的可能结果中选出一个结果，例如是或否、若干类别之一，或者某个量表上的一个等级，并告诉你每种结果的可能性有多大。

> [!quote]- 英文原文
> Spring AI supports the System One protocol through the [[Decision Models]] API.
> A decision model picks one result from a known set of possible results, such as yes or no, one of a few categories, or a level on a scale, and tells you how likely each result is.

System One 是 [TypeSafe](https://www.typesafe.ai) 决策模型的 `POST /v1/systemone` 协议。[Laya](https://github.com/NandhaKishorM/laya)、[llmman](https://llmmanorg.github.io/) 和 [Ollama](https://ollama.com) 也提供该协议，因此同一套实现可以用于这四者。`SystemOneDecisionModel` 构建在 `SystemOneClient` 之上，后者是 `spring-ai-systemone` 模块中提供的该协议客户端。

> [!quote]- 英文原文
> System One is the `POST /v1/systemone` protocol of the decision models of [TypeSafe](https://www.typesafe.ai).
> [Laya](https://github.com/NandhaKishorM/laya), [llmman](https://llmmanorg.github.io/) and [Ollama](https://ollama.com) serve it too, so one implementation works with all four.
> `SystemOneDecisionModel` is built on the `SystemOneClient`, the client of the protocol that ships in the `spring-ai-systemone` module.

## 先决条件（Prerequisites）

1. 一个 System One 服务器，例如：

   - TypeSafe：在 [typesafe.ai](https://www.typesafe.ai) 创建账户和 API 密钥；

   - Ollama 0.35 或更高版本，并带有决策模型，例如 `d1-omni:600m`。我们推荐使用 Ollama 0.40.4 或更高版本；

   - Laya，使用 `laya-serve`；

   - llmman 0.1.497 或更高版本，使用 `llmman serve`。

2. `spring-ai-starter-model-systemone` 依赖，如[[System One#自动配置（Auto-configuration）|自动配置]]所述；或者用于[[System One#手动配置（Manual Configuration）|手动配置]]的 `spring-ai-systemone` 依赖。

> [!quote]- 英文原文
> 1. A System One server, for example:
>
>    - TypeSafe: create an account and an API key at [typesafe.ai](https://www.typesafe.ai);
>
>    - Ollama 0.35 or later, with a decision model such as `d1-omni:600m`. We recommend Ollama 0.40.4 or later;
>
>    - Laya, with `laya-serve`;
>
>    - llmman 0.1.497 or later, with `llmman serve`.
>
> 2. The `spring-ai-starter-model-systemone` dependency, as described in [[System One#自动配置（Auto-configuration）|Auto-configuration]], or the `spring-ai-systemone` dependency for a [[System One#手动配置（Manual Configuration）|manual configuration]].

## 自动配置（Auto-configuration）

Spring AI 为 System One 决策模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到你的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the System One decision model.
> To enable it, add the following dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-systemone</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-systemone'
}
```

> [!tip] 提示
> 请参考[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

[triage](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.integrations.modelproviders.SystemOneTest.triage)  ^1b61b0

自动配置会创建一个 `SystemOneClient`，并在其上创建一个 `SystemOneDecisionModel`。两者都是普通 bean：注入该客户端即可调用 `listModels()`，而定义其中任意一种类型的自定义 bean，即可替换自动配置的 bean。

> [!quote]- 英文原文
> The auto-configuration creates a `SystemOneClient` and a `SystemOneDecisionModel` over it.
> Both are regular beans: inject the client to call `listModels()`, and define your own bean of either type to replace the auto-configured one.

如果你的应用不使用决策模型，请用 `spring.ai.model.decision=none` 关闭其自动配置，如[[System One#决策属性（Decision Properties）|决策属性]]中所述。

> [!quote]- 英文原文
> If your application doesn’t use the decision model, turn off its auto-configuration with `spring.ai.model.decision=none`, as described in [[System One#决策属性（Decision Properties）|Decision Properties]].

### 连接属性（Connection Properties）

前缀 `spring.ai.systemone` 是用于配置与 System One 服务器之间连接的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.systemone` is the property prefix to configure the connection to the System One server.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.systemone.api-key` | API 密钥。自动配置的客户端需要它；没有它就不会创建该客户端。当你定义自己的 `SystemOneClient` bean，或在自备的客户端之上定义 `SystemOneDecisionModel` bean 时，则不需要它。 | - |
| `spring.ai.systemone.base-url` | API 根地址。将其指向 Laya、llmman 或该协议的其他服务器。 | `https://api.typesafe.ai` |
| `spring.ai.systemone.timeout` | 每次尝试的读取超时。未设置时，将应用你应用的 `spring.http.clients.read-timeout`；如果客户端自行构建传输层，则为 `10s`。 | - |
| `spring.ai.systemone.retry.max-retries` | 初次尝试之后的重试次数。`0` 表示禁用重试。 | `2` |
| `spring.ai.systemone.retry.initial-backoff` | 首次等待时间，之后每次重试都会翻倍。 | `500ms` |
| `spring.ai.systemone.retry.max-backoff` | 单次等待时间的上限。 | `5s` |
| `spring.ai.systemone.retry.timeout` | 自首次尝试起经过这段时间后，不再开始新的尝试。 | `30s` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.systemone.api-key | The API key.<br>Required for the auto-configured client, which is not created without it.<br>Not needed when you define your own `SystemOneClient` bean, or a `SystemOneDecisionModel` bean over a client of its own. | - |
> | spring.ai.systemone.base-url | The API root.<br>Point it at Laya, llmman or another server of the protocol. | `https://api.typesafe.ai` |
> | spring.ai.systemone.timeout | The read timeout of each attempt.<br>Unset, the `spring.http.clients.read-timeout` of your application applies, or `10s` when the client builds its own transport. | - |
> | spring.ai.systemone.retry.max-retries | Retries after the initial attempt.<br>`0` disables retrying. | `2` |
> | spring.ai.systemone.retry.initial-backoff | The first wait, doubled on each further retry. | `500ms` |
> | spring.ai.systemone.retry.max-backoff | The upper bound on a single wait. | `5s` |
> | spring.ai.systemone.retry.timeout | No further attempt is started once this much time has passed since the first. | `30s` |

如果应用中有 `RestClient.Builder`，客户端会通过它发送请求，因此你的 `RestClientCustomizer` bean 以及 `spring.http.clients` 设置（例如连接超时、重定向和 SSL bundle）都会生效。设置 `spring.ai.systemone.timeout` 后，客户端的请求工厂会根据 `ClientHttpRequestFactoryBuilder` 和你应用的 `spring.http.clients` 设置重新构建，并采用该读取超时。这会替换由 `RestClientCustomizer` 安装的请求工厂，因此在这种情况下，请不要设置该属性，而是在你自己的工厂上设置超时。重试涵盖连接失败、请求超时、速率限制和服务器错误；遇到速率限制时，会按服务器要求的时长等待。其他模型的 `spring.ai.retry` 属性不适用于此客户端。

> [!quote]- 英文原文
> The client sends its requests through the `RestClient.Builder` of your application when there is one, so your `RestClientCustomizer` beans and the `spring.http.clients` settings, such as the connect timeout, redirects and the SSL bundle, apply.
> When you set `spring.ai.systemone.timeout`, the request factory of the client is built again from the `ClientHttpRequestFactoryBuilder` and the `spring.http.clients` settings of your application, with that read timeout.
> This replaces a request factory that a `RestClientCustomizer` installed, so in that case leave the property unset and set the timeout on your own factory.
> Retries cover connection failures, request timeouts, rate limits and server errors, and wait as long as the server asks on a rate limit.
> The `spring.ai.retry` properties of the other models do not apply to this client.

### 决策属性（Decision Properties）

> [!note] 说明
> `spring.ai.model.decision` 属性用于启用和禁用决策自动配置。
>
> 要启用它，请设置 `spring.ai.model.decision=systemone`（这是默认值）。
>
> 要禁用它，请设置 `spring.ai.model.decision=none`，或任何不是 `systemone` 的值。

> [!quote]- 英文原文
> The `spring.ai.model.decision` property enables and disables the decision auto-configuration.
>
> To enable it, set `spring.ai.model.decision=systemone` (this is the default).
>
> To disable it, set `spring.ai.model.decision=none`, or any value other than `systemone`.

前缀 `spring.ai.systemone.decision` 是用于配置 System One 决策模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.systemone.decision` is the property prefix to configure the System One decision model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.decision` | 启用 System One 决策模型。 | `systemone` |
| `spring.ai.systemone.decision.model` | 模型名称或别名。未设置时，应用 `SystemOneClient` 的默认模型：对自动配置的客户端为 `jev-latest`，对你定义的客户端 bean 则为其 `defaultModel(…​)`。Ollama、Laya 和 llmman 没有 `jev-latest`，因此当你指向其中之一时请设置该属性。 | - |
| `spring.ai.systemone.decision.provider` | 记录在观测中的提供方名称，例如 `laya` 或 `llmman`。 | `systemone` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.decision | Enables the System One decision model. | `systemone` |
> | spring.ai.systemone.decision.model | The model name or alias.<br>Unset, the default model of the `SystemOneClient` applies: `jev-latest` for the auto-configured client, or the `defaultModel(…​)` of a client bean you define.<br>Ollama, Laya and llmman have no `jev-latest`, so set it when you point at one of them. | - |
> | spring.ai.systemone.decision.provider | The provider name recorded in observations, such as `laya` or `llmman`. | `systemone` |

> [!note] 说明
> 当 Ollama 或 OpenAI starter 也在 classpath 上时，它们各自默认也会自动配置自己的决策模型。请用 `spring.ai.model.decision` 选择其中一个，或者限定注入点。

> [!quote]- 英文原文
> When the Ollama or OpenAI starter is on the classpath too, each auto-configures its own decision model by default.
> Select one with `spring.ai.model.decision`, or qualify the injection point.

> [!tip] 提示
> 你可以通过 `DecisionPrompt` 的[[System One#运行时选项（Runtime Options）|运行时选项]]为单次调用更改模型。

> [!quote]- 英文原文
> You can change the model for one call, with the [[System One#运行时选项（Runtime Options）|Runtime Options]] of the `DecisionPrompt`.

## 手动配置（Manual Configuration）

如果不使用 starter，请自行配置 `SystemOneDecisionModel`。将 `spring-ai-systemone` 依赖添加到你的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Without the starter, configure the `SystemOneDecisionModel` yourself.
> Add the `spring-ai-systemone` dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-systemone</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-systemone'
}
```

> [!tip] 提示
> 请参考[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

`SystemOneClient` 保存连接设置：基础 URL、API 密钥、默认模型、它所构建的传输层的超时以及重试策略。模型接收该客户端，并可选择接收默认选项和用于观测的提供方名称。

> [!quote]- 英文原文
> The `SystemOneClient` holds the connection settings: the base URL, the API key, the default model, the timeout of the transport it builds and the retry policy.
> The model takes the client and, optionally, the default options and the provider name for observations.

```java
SystemOneClient client = SystemOneClient.builder()
    .apiKey(System.getenv("SYSTEMONE_API_KEY"))
    .defaultModel("jev-latest")
    .timeout(Duration.ofSeconds(10))
    .build();

SystemOneDecisionModel decisionModel = SystemOneDecisionModel.builder(client).build();

DecisionResponse response = decisionModel.call("Where is my order? I ordered it two weeks ago.",
        Map.of("topic", ChoiceQuestion.of("What is the message about?",
                "delivery", "product", "account", "other")));
```

API 密钥是必需的。基础 URL 默认为 [`api.typesafe.ai`](https://api.typesafe.ai)，默认模型为 `jev-latest`。

> [!quote]- 英文原文
> The API key is required.
> The base URL defaults to [`api.typesafe.ai`](https://api.typesafe.ai), and the default model to `jev-latest`.

| 构建器方法 | 描述 | 默认值 |
| --- | --- | --- |
| `options(SystemOneDecisionOptions)` | 默认选项。当它们未设置模型时，使用客户端的默认模型。 | 客户端的默认模型 |
| `provider(String)` | 用于观测的提供方名称，例如当客户端指向 `ollama`、`laya` 或 `llmman` 时，使用相应的名称。 | `systemone` |
| `observationRegistry(ObservationRegistry)` | 对调用进行观测的注册表。 | `ObservationRegistry.NOOP` |
| `observationConvention(DecisionModelObservationConvention)` | 观测所遵循的约定。 | 默认约定 |

> [!quote]- 英文原文
> | Builder method | Description | Default |
> | --- | --- | --- |
> | `options(SystemOneDecisionOptions)` | The default options.<br>When they set no model, the default model of the client is used. | the default model of the client |
> | `provider(String)` | The provider name for observations, such as `ollama`, `laya` or `llmman` when the client points at one of them. | `systemone` |
> | `observationRegistry(ObservationRegistry)` | The registry that observes the calls. | `ObservationRegistry.NOOP` |
> | `observationConvention(DecisionModelObservationConvention)` | The convention that the observations follow. | the default convention |

## 后端（Backends）

所有后端都使用同一协议。它们的区别在于客户端指向的位置，以及响应中省略了哪些内容。

> [!quote]- 英文原文
> All backends use the same protocol.
> They differ in where the client points to, and in what the response leaves out.

| 后端 | 客户端 | 模型 | 差异 |
| --- | --- | --- | --- |
| TypeSafe Jev | `baseUrl` 为 [`api.typesafe.ai`](https://api.typesafe.ai)（默认值），并使用你的 API 密钥 | `jev-latest`（默认值），或其他 `SystemOneModel` 别名 | 参考实现。它会报告请求 id，该 id 会成为响应 id。 |
| Ollama 0.35+ | `baseUrl` 为 [`localhost:11434`](http://localhost:11434)，以及任意非空的 API 密钥，例如 `ollama` | 你拉取的模型，例如 `d1-omni:600m`。Ollama 没有 `jev-latest`，因此请设置 `defaultModel(…​)`。 | 不返回请求 id。它会拒绝没有文本的是/否问题。当字段顺序变化时，答案可能不同。它会在首次调用时加载模型，因此应为那次调用设置较长的超时。 |
| Laya 0.3.7+ | 你的 `laya-serve` 的 `baseUrl`，例如 [`localhost:8002`](http://localhost:8002)，以及设置时的 `LAYA_API_KEY` | Laya 的检查点名称，例如 `english`。Laya 会自动路由其他名称。 | 不返回请求 id。输出 token 始终为 `0`。它一次只处理一个请求。 |
| llmman 0.1.497+ | `baseUrl` 为 [`127.0.0.1:17434`](http://127.0.0.1:17434)（`llmman serve` 的默认值），以及设置时的 `LLMMAN_API_KEYS` 之一；否则为任意非空的 API 密钥，例如 `llmman` | 本地 GGUF 模型，例如 `gemma4`。llmman 没有 `jev-latest`，因此请设置 `defaultModel(…​)`。 | 不返回请求 id。输出 token 始终为 `0`。 |

> [!quote]- 英文原文
> | Backend | Client | Model | Differences |
> | --- | --- | --- | --- |
> | TypeSafe Jev | `baseUrl` [`api.typesafe.ai`](https://api.typesafe.ai) (the default), and your API key | `jev-latest` (the default), or another `SystemOneModel` alias | The reference implementation.<br>It reports a request id, which becomes the response id. |
> | Ollama 0.35+ | `baseUrl` [`localhost:11434`](http://localhost:11434), and any API key that is not empty, such as `ollama` | A model that you pulled, such as `d1-omni:600m`.<br>Ollama has no `jev-latest`, so set `defaultModel(…​)`. | No request id.<br>It rejects a yes/no question without text.<br>It can answer differently when the order of the fields changes.<br>It loads the model on the first call, so give that call a long timeout. |
> | Laya 0.3.7+ | `baseUrl` of your `laya-serve`, such as [`localhost:8002`](http://localhost:8002), and its `LAYA_API_KEY` when set | The checkpoint names of Laya, such as `english`.<br>Laya routes other names automatically. | No request id.<br>Output tokens are always `0`.<br>It serves one request at a time. |
> | llmman 0.1.497+ | `baseUrl` [`127.0.0.1:17434`](http://127.0.0.1:17434) (the default of `llmman serve`), and one of its `LLMMAN_API_KEYS` when set, or else any API key that is not empty, such as `llmman` | A local GGUF model, such as `gemma4`.<br>llmman has no `jev-latest`, so set `defaultModel(…​)`. | No request id.<br>Output tokens are always `0`. |

> [!tip] 提示
> 对于 Ollama，[[Ollama Decision|`OllamaDecisionModel`]] 使用同一协议，并额外提供 Spring Boot 自动配置和模型拉取功能。

> [!quote]- 英文原文
> For Ollama, the [[Ollama Decision|`OllamaDecisionModel`]] uses the same protocol, and adds Spring Boot auto-configuration and the pulling of models.

各后端使用不同的模型，因此答案也会不同。从一个后端切换到另一个后端时，请重新检查你的阈值。

> [!quote]- 英文原文
> The backends use different models, so their answers differ.
> When you move from one backend to another, check your thresholds again.

设置提供方名称，以便在观测中区分各个后端：

> [!quote]- 英文原文
> Set the provider name to tell the backends apart in observations:

```java
SystemOneClient ollama = SystemOneClient.builder()
    .baseUrl("http://localhost:11434")
    .apiKey("ollama")
    .defaultModel("d1-omni:600m")
    .timeout(Duration.ofSeconds(60))
    .retryTemplate(SystemOneRetryUtils.noRetryTemplate())
    .build();

SystemOneDecisionModel decisionModel = SystemOneDecisionModel.builder(ollama)
    .provider("ollama")
    .build();
```

## 运行时选项（Runtime Options）

`SystemOneDecisionOptions` 保存模型名称，这是协议在每次请求中接收的唯一设置。你可以通过在提示词上设置选项来为单次调用更改它：

> [!quote]- 英文原文
> `SystemOneDecisionOptions` holds the model name, which is the only setting that the protocol takes for each request.
> You can change it for one call by setting options on the prompt:

```java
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
    .options(SystemOneDecisionOptions.builder()
        .model("jev-preview")
        .build())
    .build());

boolean defect = response.getYesNo("defect").isYes();
String topic = response.getChoice("topic").getValue();
int satisfaction = response.getScore("satisfaction").getNearestLevel();
```

可移植的 `DecisionOptions` 也同样有效。超时、重试策略和请求头都是 `SystemOneClient` 的设置，并适用于每次调用。

> [!quote]- 英文原文
> The portable `DecisionOptions` work too.
> The timeout, the retry policy and the headers are settings of the `SystemOneClient`, and they apply to every call.

## 支持的功能（Supported Features）

| 功能 | 支持 | 说明 |
| --- | --- | --- |
| 文本输入 | 是 |  |
| 带图像的文本 | 否 | System One 只对文本进行决策，因此输入中出现图像会导致调用失败。 |
| 字段输入 | 是 | 使用 `LinkedHashMap` 来保持字段顺序。 |
| 对话输入 | 是 | 工具调用和工具结果会发送，推理内容不会发送。 |
| 概率 | 是 | 适用于全部三种问题。 |
| 置信度 | 是 | 适用于选择答案和评分答案。置信度为 `0` 可能表示服务器未报告置信度。 |
| 拒绝回答 | 否 |  |
| 响应 id | 取决于后端 | 只有 TypeSafe Jev 会报告它。参见[[System One#后端（Backends）\|后端]]。 |

> [!quote]- 英文原文
> | Feature | Supported | Notes |
> | --- | --- | --- |
> | Text input | Yes |  |
> | Text with images | No | System One decides about text only, so an image in the input makes the call fail. |
> | Fields input | Yes | Use a `LinkedHashMap` to keep the fields in order. |
> | Conversation input | Yes | Tool calls and tool results are sent, reasoning is not. |
> | Probabilities | Yes | For all three kinds of questions. |
> | Confidence | Yes | For choice and score answers.<br>A confidence of `0` can mean that the server reported none. |
> | Refusals | No |  |
> | Response id | Depends on the backend | Only TypeSafe Jev reports one.<br>See [[System One#后端（Backends）\|Backends]]. |

## 请求映射（Request Mapping）

每个问题都会按问题名称成为请求中 `questions` 的一个条目。

> [!quote]- 英文原文
> Each question becomes one entry of the `questions` of the request, under the name of the question.

| Spring AI 问题 | System One 问题 | 说明 |
| --- | --- | --- |
| `YesNoQuestion` | `noul` | 设置后，`whenYes` 和 `whenNo` 会作为 `true` 和 `false` 判定标准发送。 |
| `ChoiceQuestion` | `choice` | 每个选项都会成为一个判定标准，其名称是选项名，描述为选项的描述或 `null`。 |
| `ScoreQuestion` | `score` | 每个级别都会成为一个判定标准，从最低到最高：可以是级别标签，或者在级别有描述时是一个 `{"label", "description"}` 对象。 |

> [!quote]- 英文原文
> | Spring AI question | System One question | Notes |
> | --- | --- | --- |
> | `YesNoQuestion` | `noul` | When set, `whenYes` and `whenNo` are sent as the `true` and `false` criteria. |
> | `ChoiceQuestion` | `choice` | Each option becomes a criterion with the name of the option, and its description or `null`. |
> | `ScoreQuestion` | `score` | Each level becomes a criterion, from the lowest to the highest: its label, or a `{"label", "description"}` object when it has a description. |

输入会成为请求的 `state`：

- 对于 `DecisionInput.text(…​)`，或仅由文本部件组成的输入：文本本身，以字符串形式表示；

- 对于 `DecisionInput.fields(…​)`：一个 JSON 对象，字段顺序与 map 中的顺序一致。保存内容部件的字段会转换为其文本；

- 对于 `DecisionInput.conversation(…​)`：一个 `{"messages": […​]}` 对象，每条有待发送内容的消息对应一个条目。每个条目包含消息的 `role`、作为 `content` 的文本、作为 `tool_calls` 的工具调用，以及作为 `tool_results` 的工具结果。当工具调用的参数是 JSON 时，会作为嵌套对象发送。

> [!quote]- 英文原文
> The input becomes the `state` of the request:
>
> - for `DecisionInput.text(…​)`, or an input made of text parts only: the text, as a string;
>
> - for `DecisionInput.fields(…​)`: a JSON object, with the fields in the order of the map. A field that holds content parts becomes their text;
>
> - for `DecisionInput.conversation(…​)`: a `{"messages": […​]}` object, with one entry for each message that has something to send. Each entry has the `role` of the message, its text as `content`, its tool calls as `tool_calls`, and its tool results as `tool_results`. The arguments of a tool call are sent as a nested object when they are JSON.

System One 只对文本进行决策。输入中任何位置的 `MediaPart` 都会导致调用失败。在对话中，消息的推理部件和未知部件不会被发送。不剩任何可发送内容的消息（例如只有推理内容的消息）会被略去。

> [!quote]- 英文原文
> System One decides about text only.
> A `MediaPart` anywhere in the input makes the call fail.
> In a conversation, the reasoning parts and unknown parts of a message are not sent.
> A message with nothing left to send, such as a message with only reasoning, is left out.

## 响应映射（Response Mapping）

`noul` 答案会变成 `YesNoAnswer`。`choice` 答案会变成 `ChoiceAnswer`，其中包含每个选项的概率和置信度。`score` 答案会变成 `ScoreAnswer`，其中包含每个级别的概率和置信度。

> [!quote]- 英文原文
> A `noul` answer becomes a `YesNoAnswer`.
> A `choice` answer becomes a `ChoiceAnswer`, with the probability of each option and the confidence.
> A `score` answer becomes a `ScoreAnswer`, with the probability of each level and the confidence.

Spring AI 会根据提示词校验答案。如果某个答案对应提示词未提出的问题，或者答案类型错误，调用就会失败。如果答案的类型是客户端无法识别的，调用也会失败。

> [!quote]- 英文原文
> Spring AI checks the answers against the prompt.
> An answer for a question that the prompt didn’t ask, or an answer of the wrong kind, makes the call fail.
> An answer of a kind that the client doesn’t know makes the call fail too.

当服务器不发送置信度时，客户端报告置信度为 `0`，因此置信度 `0` 也可能表示没有置信度。

> [!quote]- 英文原文
> The client reports a confidence of `0` when the server sends none, so a confidence of `0` can mean that there is no confidence.

给出回答的模型和 token 用量来自响应体。当服务器在 `x-typesafe-request-id` 响应头中发送请求 id 时，Spring AI 会将其记录为响应的 id。你可以通过 `response.getMetadata().getId()` 和 `gen_ai.response.id` 观测键获取它。Ollama、Laya 和 llmman 不发送请求 id，因此该 id 为 `null`，观测中也没有这个键。

> [!quote]- 英文原文
> The model that answered and the token usage come from the response body.
> When the server sends a request id in the `x-typesafe-request-id` header, Spring AI records it as the id of the response.
> You get it from `response.getMetadata().getId()` and from the `gen_ai.response.id` observation key.
> Ollama, Laya and llmman send no request id, so the id is `null`, and the observation has no such key.

错误以 `SystemOneException` 异常层次结构中的异常形式出现，例如 `SystemOneBadRequestException` 或 `SystemOneRateLimitException`，它们列在[[System One#底层 SystemOneClient（Low-level SystemOneClient）|底层 SystemOneClient]]中。这些异常在客户端的 `RetryTemplate` 重试之后抛出；该模板默认会对连接失败、请求超时、速率限制和服务器错误重试两次，并在遇到速率限制时按服务器要求的时长等待。有关默认策略，以及自定义策略应使用的谓词和包装器，请参阅 `SystemOneRetryUtils`。

> [!quote]- 英文原文
> Errors come as exceptions of the `SystemOneException` hierarchy, such as `SystemOneBadRequestException` or `SystemOneRateLimitException`, listed in [[System One#底层 SystemOneClient（Low-level SystemOneClient）|Low-level SystemOneClient]].
> They come after the retries of the `RetryTemplate` of the client, which retries connection failures, request timeouts, rate limits and server errors twice by default, and waits as long as the server asks on a rate limit.
> See `SystemOneRetryUtils` for the default policy, and for the predicate and the wrapper that a policy of your own should use.

## 底层 SystemOneClient（Low-level SystemOneClient）

`SystemOneClient` 是决策模型所基于的 `/v1/systemone` 协议客户端。使用 starter 时，它是一个普通的 bean，而 `SystemOneDecisionModel` 是推荐的使用方式。如果你想列出服务器的模型，或者按原样发送协议请求，可以直接使用该客户端。

> [!quote]- 英文原文
> `SystemOneClient` is the client of the `/v1/systemone` protocol that the decision model is built on.
> With the starter it is a regular bean, and `SystemOneDecisionModel` is the recommended way to use it.
> Reach for the client itself to list the models of a server, or to send a request of the protocol as it is.

### 构建器（Builder）

| 构建器方法 | 描述 | 默认值 |
| --- | --- | --- |
| `apiKey(String)` | API 密钥，以 bearer token 形式发送。除非由 `systemOneApi` 提供传输层，否则此项必需。 | - |
| `apiKey(Supplier<String>)` | 每次请求时都会查询，因此轮换后的密钥无需重建客户端即可生效。 | - |
| `baseUrl(String)` | API 根地址。 | `https://api.typesafe.ai` |
| `defaultModel(String)` | 应用于未指定模型的请求的模型。 | `jev-latest` |
| `timeout(Duration)` | 客户端所构建传输层的读取超时。由你提供传输层时不适用。 | `10s` |
| `retryTemplate(RetryTemplate)` | 如何重试瞬态失败。有关默认策略以及自定义策略的各组成部分，请参阅 `SystemOneRetryUtils`。 | `SystemOneRetryUtils.defaultRetryTemplate()` |
| `headers(HttpHeaders)` | 每次请求都会发送的请求头。调用两次会发送两组请求头。`Authorization`、`Content-Type` 和 `Accept` 会在你的请求头之后由客户端设置。 | 无 |
| `restClientBuilder(RestClient.Builder)` | 用于派生 HTTP 客户端的构建器。它会被克隆而非修改，因此你仍可控制拦截器和可观测性。 | 客户端自行构建 |
| `systemOneApi(SystemOneApi)` | 一个完全组装好的传输层，用它替代其他所有传输层设置。 | - |

> [!quote]- 英文原文
> | Builder method | Description | Default |
> | --- | --- | --- |
> | `apiKey(String)` | The API key, sent as a bearer token.<br>Required, unless `systemOneApi` supplies the transport. | - |
> | `apiKey(Supplier<String>)` | Consulted on every request, so a rotated key takes effect without rebuilding the client. | - |
> | `baseUrl(String)` | The API root. | `https://api.typesafe.ai` |
> | `defaultModel(String)` | The model applied to a request that names none. | `jev-latest` |
> | `timeout(Duration)` | The read timeout of the transport the client builds.<br>Not applied when you supply the transport. | `10s` |
> | `retryTemplate(RetryTemplate)` | How transient failures are retried.<br>See `SystemOneRetryUtils` for the default policy and for the pieces of a policy of your own. | `SystemOneRetryUtils.defaultRetryTemplate()` |
> | `headers(HttpHeaders)` | Headers sent on every request.<br>Calling it twice sends both sets.<br>`Authorization`, `Content-Type` and `Accept` are set by the client after yours. | none |
> | `restClientBuilder(RestClient.Builder)` | The builder to derive the HTTP client from.<br>It is cloned, not changed, so you keep control of interceptors and observability. | the client builds its own |
> | `systemOneApi(SystemOneApi)` | A fully assembled transport, in place of every other transport setting. | - |

该客户端是不可变的，可以安全地在线程之间共享。

> [!quote]- 英文原文
> The client is immutable and safe to share between threads.

### 发送请求（Sending a Request）

`systemOne` 方法以文本、map、list 或 `JsonContent` 形式接收 state，并以 map 形式接收问题。用 `SystemOneRequest.builder()` 构建的请求还可以为单次调用指定模型：

> [!quote]- 英文原文
> The `systemOne` methods take the state as text, a map, a list or a `JsonContent`, with the questions as a map.
> A request built with `SystemOneRequest.builder()` can also name the model for one call:

```java
SystemOneResponse response = client.systemOne(SystemOneRequest.builder()
    .state(JsonContent.object("message", "Help! My payouts have been failing for 3 days."))
    .model("jev-preview")
    .question("is_urgent", Noul.of("Does this convey urgency?"))
    .question("department", Choice.builder()
        .instructions("Which team should handle this?")
        .option("billing", "Payments, invoicing, refunds")
        .option("technical", "Bugs, outages, integrations")
        .build())
    .build());
```

服务器按发送时的顺序读取 state、问题和判定标准，不同的顺序可能会改变答案。`Map.of(…​)` 不保证顺序，因此对于包含多个键的内容，请使用 `JsonContent.object(…​)`、构建器的 `question(…​)` 调用或 `LinkedHashMap` 来构建。

> [!quote]- 英文原文
> The server reads the state, the questions and the criteria in the order they are sent, and a different order can change an answer.
> `Map.of(…​)` has no order, so build content with more than one key with `JsonContent.object(…​)`, with the `question(…​)` calls of the builder, or with a `LinkedHashMap`.

### 读取答案（Reading the Answers）

```java
double urgency = response.noulValue("is_urgent");
String department = response.choiceValue("department");

ChoiceAnswer choice = response.choice("department");
choice.confidence();
choice.probabilityOf("billing");
choice.optionsAbove(0.1); // the options above the threshold, the likeliest first

response.usage().inputTokens();
response.requestId(); // quote it when you report a problem
```

请求另一种类型的答案会抛出 `SystemOneAnswerTypeException`，而请求响应中不存在的名称会抛出 `SystemOneMissingAnswerException`。这两种异常都会说明你请求的是哪个名称，以及响应中实际包含什么。

> [!quote]- 英文原文
> Asking for an answer of another kind throws `SystemOneAnswerTypeException`, and asking for a name the response does not carry throws `SystemOneMissingAnswerException`.
> Both say which name you asked for and what the response has.

### 列出模型（Listing the Models）

```java
for (ModelMetadata model : client.listModels()) {
    System.out.printf("%s: %s (%s)%n", model.name(), model.description(), model.releaseDate());
}
```

托管服务的别名定义在 `SystemOneModel` 中。响应会报告别名解析后的模型，因此请求 `jev-latest` 时，返回的是固定版本的模型。

> [!quote]- 英文原文
> The aliases of the hosted service are in `SystemOneModel`.
> A response reports the model it resolved an alias to, so a request for `jev-latest` comes back with a pinned version.

### 错误（Errors）

客户端的每一种失败都是 `SystemOneException`，在重试之后抛出。

> [!quote]- 英文原文
> Every failure of the client is a `SystemOneException`, thrown after the retries.

| 异常 | 何时抛出 |
| --- | --- |
| `SystemOneApiException` | HTTP 错误响应。它包含 `status()`、原始 `body()`、`requestId()` 以及解析后的 `errorDetail()`。 |
| `SystemOneBadRequestException`、`SystemOneAuthenticationException`、`SystemOnePermissionDeniedException`、`SystemOneNotFoundException`、`SystemOneUnprocessableEntityException` | 400、401、403、404 或 422 响应。 |
| `SystemOneRateLimitException` | 429 响应。`retryAfter()` 携带服务器要求的等待时间，默认重试策略会遵守它。 |
| `SystemOneInternalServerException` | 5xx 响应。`SystemOneOverloadedException` 是托管服务非标准的 529 响应。 |
| `SystemOneApiConnectionException` | 完全没有 HTTP 响应。如果该次尝试超时，则为 `SystemOneApiTimeoutException`。 |
| `SystemOneApiResponseValidationException` | 成功的响应缺少客户端所需的内容，例如响应体为空或没有任何答案。 |
| `SystemOneAnswerTypeException`、`SystemOneMissingAnswerException` | 在客户端读取另一种类型的答案，或读取响应中不存在的答案时抛出。 |

> [!quote]- 英文原文
> | Exception | When |
> | --- | --- |
> | `SystemOneApiException` | An HTTP error response.<br>It carries the `status()`, the raw `body()`, the `requestId()` and the parsed `errorDetail()`. |
> | `SystemOneBadRequestException`, `SystemOneAuthenticationException`, `SystemOnePermissionDeniedException`, `SystemOneNotFoundException`, `SystemOneUnprocessableEntityException` | A 400, 401, 403, 404 or 422 response. |
> | `SystemOneRateLimitException` | A 429 response.<br>`retryAfter()` carries the wait the server asks for, which the default retry policy honours. |
> | `SystemOneInternalServerException` | A 5xx response.<br>`SystemOneOverloadedException` is the non-standard 529 of the hosted service. |
> | `SystemOneApiConnectionException` | No HTTP response at all.<br>`SystemOneApiTimeoutException` when the attempt timed out. |
> | `SystemOneApiResponseValidationException` | A successful response that misses what the client needs, such as an empty body or no answers. |
> | `SystemOneAnswerTypeException`, `SystemOneMissingAnswerException` | Raised on the client when you read an answer of another kind, or one the response does not carry. |

## 可观测性（Observability）

Spring AI 将这些调用作为 `decision` 操作进行观测，并使用配置的提供方名称作为 `gen_ai.system` 键。参见[[Observability#决策模型（Decision Model）|决策模型可观测性]]。

> [!quote]- 英文原文
> Spring AI observes the calls as `decision` operations, with the configured provider name as the `gen_ai.system` key.
> See [[Observability#决策模型（Decision Model）|Decision Model observability]].

## 示例代码（Example Code）

`SystemOneDecisionModelIT` 测试针对 `SYSTEMONE_BASE_URL`、`SYSTEMONE_API_KEY` 和 `SYSTEMONE_MODEL` 环境变量所指向的服务器运行。它演示了三种问题，以及字段输入和对话输入。

> [!quote]- 英文原文
> The `SystemOneDecisionModelIT` test runs against the server that the `SYSTEMONE_BASE_URL`, `SYSTEMONE_API_KEY` and `SYSTEMONE_MODEL` environment variables point to.
> It shows the three kinds of questions, and the fields and conversation inputs.

**来源**：[System One Decision Models](https://docs.spring.io/spring-ai/reference/integrations/models/systemone.html) · Spring AI 2.1.1 · 译于 2026-12-20
