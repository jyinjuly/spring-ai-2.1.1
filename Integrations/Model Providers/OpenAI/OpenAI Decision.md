---
title: OpenAI 决策模型
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/decision.html
source_title: OpenAI Decision Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# OpenAI 决策模型（OpenAI Decision Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过[[Decision Models|决策模型]] API 支持 [OpenAI Decisions API](https://developers.openai.com/api/reference/resources/decisions/methods/create)。决策模型会从一组已知的可能结果中选出一个结果，例如是或否、几个类别之一，或某个刻度上的一个等级，并告诉你每种结果的可能性有多大。

> [!quote]- 英文原文
> Spring AI supports the [OpenAI Decisions API](https://developers.openai.com/api/reference/resources/decisions/methods/create) through the [[Decision Models]] API. A decision model picks one result from a known set of possible results, such as yes or no, one of a few categories, or a level on a scale, and tells you how likely each result is.

`OpenAiDecisionModel` 使用 Decisions API，这是一个独立于聊天补全的端点。默认情况下，它使用 `gpt-6-luna` 模型。

> [!quote]- 英文原文
> `OpenAiDecisionModel` uses the Decisions API, an endpoint that is separate from chat completions. By default, it uses the `gpt-6-luna` model.

## 前置条件（Prerequisites）

1. 创建一个 OpenAI 账户并获取 API 密钥。你可以在 [OpenAI 注册页面](https://platform.openai.com/signup) 注册，并在 [API 密钥页面](https://platform.openai.com/account/api-keys) 创建 API 密钥。

2. 按[[OpenAI Decision#自动配置（Auto-configuration）|自动配置]]中所述，将 Spring AI OpenAI starter 添加到你的项目中。

> [!quote]- 英文原文
> 1. Create an OpenAI account and get an API key. You can sign up on the [OpenAI signup page](https://platform.openai.com/signup) and create an API key on the [API Keys page](https://platform.openai.com/account/api-keys).
>
> 2. Add the Spring AI OpenAI starter to your project, as described in [[OpenAI Decision#自动配置（Auto-configuration）|Auto-configuration]].

## 自动配置（Auto-configuration）

Spring AI 为 OpenAI 决策模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the OpenAI decision model. To enable it, add the following dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

如果你的应用不使用决策模型，请设置 `spring.ai.model.decision=none` 关闭其自动配置，详见[[OpenAI Decision#决策属性（Decision Properties）|决策属性]]。

> [!quote]- 英文原文
> If your application doesn’t use the decision model, turn off its auto-configuration with `spring.ai.model.decision=none`, as described in [[OpenAI Decision#决策属性（Decision Properties）|Decision Properties]].

### 连接属性（Connection Properties）

前缀 `spring.ai.openai` 是配置 OpenAI 连接的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai` is the property prefix to configure the connection to OpenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.openai.base-url` | 要连接的 URL。 | `https://api.openai.com` |
| `spring.ai.openai.api-key` | API 密钥。 | - |
| `spring.ai.openai.organization-id` | 用于请求的组织（如有）。 | - |
| `spring.ai.openai.timeout` | OpenAI 客户端的请求超时时间。 | `60s` |
| `spring.ai.openai.max-retries` | OpenAI 客户端的最大重试次数。 | `3` |
| `spring.ai.openai.proxy` | OpenAI 客户端的代理设置。 | - |
| `spring.ai.openai.custom-headers` | 添加到 OpenAI 客户端请求的自定义 HTTP 头。 | 空 |
| `spring.ai.openai.connection-pool-metrics-enabled` | 是否为 OkHttp 客户端启用连接池指标。 | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.openai.base-url | The URL to connect to. | `https://api.openai.com` |
> | spring.ai.openai.api-key | The API key. | - |
> | spring.ai.openai.organization-id | The organization to use for the requests, if any. | - |
> | spring.ai.openai.timeout | The request timeout of the OpenAI client. | `60s` |
> | spring.ai.openai.max-retries | The maximum number of retries of the OpenAI client. | `3` |
> | spring.ai.openai.proxy | The proxy settings of the OpenAI client. | - |
> | spring.ai.openai.custom-headers | Custom HTTP headers to add to the requests of the OpenAI client. | empty |
> | spring.ai.openai.connection-pool-metrics-enabled | Whether to enable connection pool metrics for the OkHttp client. | `false` |

### 决策属性（Decision Properties）

> [!note] 说明
> `spring.ai.model.decision` 属性用于启用和禁用决策自动配置。
>
> 要启用它，请设置 `spring.ai.model.decision=openai`（这是默认值）。
>
> 要禁用它，请设置 `spring.ai.model.decision=none`，或任何不是 `openai` 的值。

> [!quote]- 英文原文
> The `spring.ai.model.decision` property enables and disables the decision auto-configuration.
>
> To enable it, set `spring.ai.model.decision=openai` (this is the default).
>
> To disable it, set `spring.ai.model.decision=none`, or any value other than `openai`.

前缀 `spring.ai.openai.decision` 是配置 OpenAI 决策模型的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.openai.decision` is the property prefix to configure the OpenAI decision model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.decision` | 启用 OpenAI 决策模型。 | `openai` |
| `spring.ai.openai.decision.base-url` | 要连接的 URL。 | `https://api.openai.com` |
| `spring.ai.openai.decision.api-key` | API 密钥。 | - |
| `spring.ai.openai.decision.organization-id` | 用于请求的组织（如有）。 | - |
| `spring.ai.openai.decision.model` | 要使用的决策模型名称。 | `gpt-6-luna` |
| `spring.ai.openai.decision.safety-identifier` | 终端用户的稳定标识符，会发送给 OpenAI 以帮助检测滥用行为。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.decision | Enables the OpenAI decision model. | `openai` |
> | spring.ai.openai.decision.base-url | The URL to connect to. | `https://api.openai.com` |
> | spring.ai.openai.decision.api-key | The API key. | - |
> | spring.ai.openai.decision.organization-id | The organization to use for the requests, if any. | - |
> | spring.ai.openai.decision.model | The name of the decision model to use. | `gpt-6-luna` |
> | spring.ai.openai.decision.safety-identifier | A stable identifier of the end user, sent to OpenAI to help detect abuse. | - |

> [!note] 说明
> 当设置了 `spring.ai.openai.decision.base-url`、`spring.ai.openai.decision.api-key` 和 `spring.ai.openai.decision.organization-id` 属性时，它们优先于通用的 `spring.ai.openai` 属性。当你为不同模型使用不同的 OpenAI 账户时，这会很有用。

> [!quote]- 英文原文
> The `spring.ai.openai.decision.base-url`, `spring.ai.openai.decision.api-key` and `spring.ai.openai.decision.organization-id` properties, when set, take precedence over the common `spring.ai.openai` ones. This is useful when you use different OpenAI accounts for different models.

> [!tip] 提示
> 你可以通过 `DecisionPrompt` 的[[OpenAI Decision#运行时选项（Runtime Options）|运行时选项]]，为单次调用更改 `spring.ai.openai.decision.model` 和 `spring.ai.openai.decision.safety-identifier` 属性。

> [!quote]- 英文原文
> You can change the `spring.ai.openai.decision.model` and `spring.ai.openai.decision.safety-identifier` properties for one call, with the [[OpenAI Decision#运行时选项（Runtime Options）|Runtime Options]] of the `DecisionPrompt`.

## 运行时选项（Runtime Options）

`OpenAiDecisionOptions` 保存一次决策调用的设置。启动时，模型使用 `spring.ai.openai.decision` 属性的设置。你可以通过在提示词上设置选项，为单次调用更改其中的一部分设置：

> [!quote]- 英文原文
> `OpenAiDecisionOptions` holds the settings of a decision call. At startup, the model uses the settings of the `spring.ai.openai.decision` properties. You can change some of them for one call by setting options on the prompt:

```java
DecisionResponse response = openAiDecisionModel.call(DecisionPrompt.builder()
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
    .options(OpenAiDecisionOptions.builder()
        .model("gpt-6-luna")
        .safetyIdentifier("user-12345")
        .build())
    .build());

boolean defect = response.getYesNo("defect").isYes();
String topic = response.getChoice("topic").getValue();
int satisfaction = response.getScore("satisfaction").getNearestLevel();
```

当你只更改模型时，可移植的 `DecisionOptions` 同样适用。

> [!quote]- 英文原文
> When you only change the model, the portable `DecisionOptions` work too.

在提示词上，你可以设置 `model`、`safetyIdentifier`、`timeout`、`customHeaders` 和 `deploymentName`。其他设置（如 `baseUrl`、`apiKey`、`organizationId`、`maxRetries` 和 `proxy`）会在构建模型时配置客户端，因此对提示词不起作用。

> [!quote]- 英文原文
> On a prompt, you can set `model`, `safetyIdentifier`, `timeout`, `customHeaders` and `deploymentName`. The other settings, such as `baseUrl`, `apiKey`, `organizationId`, `maxRetries` and `proxy`, configure the client when the model is built, so they have no effect on a prompt.

> [!note] 说明
> `deploymentName` 以及 Microsoft Foundry 和 GitHub Models 的设置之所以存在，是为了与其他 OpenAI 模型保持一致。请查阅这些平台的文档，了解它们是否提供 Decisions API。

> [!quote]- 英文原文
> `deploymentName` and the Microsoft Foundry and GitHub Models settings exist for consistency with the other OpenAI models. Check the documentation of those platforms to see whether they offer the Decisions API.

## 支持的特性（Supported Features）

| 特性 | 是否支持 | 备注 |
| --- | --- | --- |
| 文本输入 | 是 | |
| 带图像的文本 | 是 | 仅支持图像，且仅支持以内联数据形式提供，不支持托管 URL。请参阅[[OpenAI Decision#请求映射（Request Mapping）\|请求映射]]。 |
| 字段输入 | 是 | |
| 对话输入 | 是 | 工具调用和工具结果以文本形式发送，推理内容不发送。 |
| 概率 | 是 | 适用于全部三种问题。 |
| 置信度 | 是 | 适用于选择和评分答案。 |
| 拒绝 | 是 | OpenAI 可以拒绝回答某个问题，同时仍回答其他问题。 |
| 响应 id | 是 | `x-request-id` 头的请求 id。 |

> [!quote]- 英文原文
> | Feature | Supported | Notes |
> | --- | --- | --- |
> | Text input | Yes | |
> | Text with images | Yes | Only images, and only as inline data, not as hosted URLs. See [[OpenAI Decision#请求映射（Request Mapping）\|Request Mapping]]. |
> | Fields input | Yes | |
> | Conversation input | Yes | Tool calls and tool results are sent as text, reasoning is not. |
> | Probabilities | Yes | For all three kinds of questions. |
> | Confidence | Yes | For choice and score answers. |
> | Refusals | Yes | OpenAI can refuse to answer one question and still answer the others. |
> | Response id | Yes | The request id of the `x-request-id` header. |

## 请求映射（Request Mapping）

每个问题都会成为请求的 `questions` 中的一个条目，以其名称为键。

> [!quote]- 英文原文
> Each question becomes one entry of the `questions` of the request, under the name of the question.

| Spring AI 问题 | OpenAI 问题类型 | 备注 |
| --- | --- | --- |
| `YesNoQuestion` | `predicate` | API 没有用于条件的字段。设置后，`whenYes` 和 `whenNo` 会作为 `Answer "yes" if: …` 和 `Answer "no" if: …` 行添加到指令中。 |
| `ChoiceQuestion` | `choice` | 每个选项都会成为一项选择，包含其值和描述。当选项没有覆盖所有输入时，OpenAI 建议提供一个回退选项，例如 `other`。 |
| `ScoreQuestion` | `score` | 每个等级都会成为一个等级，包含其标签和描述。 |

> [!quote]- 英文原文
> | Spring AI question | OpenAI question type | Notes |
> | --- | --- | --- |
> | `YesNoQuestion` | `predicate` | The API has no field for criteria. When set, `whenYes` and `whenNo` are added to the instructions, as `Answer "yes" if: …` and `Answer "no" if: …` lines. |
> | `ChoiceQuestion` | `choice` | Each option becomes a choice, with its value and description. OpenAI recommends a fallback option, such as `other`, when the options don’t cover every input. |
> | `ScoreQuestion` | `score` | Each level becomes a level, with its label and description. |

仅由文本构成的输入会以字符串形式发送。任何其他输入都会作为一条用户消息发送，并按以下顺序由这些部分组成：

- 对于 `DecisionInput.content(…)`：其内容部分；

- 对于 `DecisionInput.fields(…)`：每个字段对应一个文本部分，形式为 `name: value`，其中 map 和 list 以 JSON 表示。包含内容部分的字段会成为一个 `name:` 文本部分，随后是这些内容部分；

- 对于 `DecisionInput.conversation(…)`：每条消息的各部分，位于消息角色之后。工具调用和工具结果会变成额外的文本行，图像则在其出现的位置变成图像部分。

> [!quote]- 英文原文
> An input made of text only is sent as a string. Any other input is sent as one user message, made of these parts, in order:
>
> - for `DecisionInput.content(…)`: its content parts;
>
> - for `DecisionInput.fields(…)`: one text part for each field, as `name: value`, with maps and lists as JSON. A field that holds content parts becomes a `name:` text part, followed by those parts;
>
> - for `DecisionInput.conversation(…)`: the parts of each message, after the role of the message. Tool calls and tool results become extra text lines, and images become image parts where they appear.

推理部分不会发送。支持的内容部分为 `TextPart` 和 `MediaPart`，并且唯一受支持的媒体是图像。

> [!quote]- 英文原文
> Reasoning parts are not sent. The supported content parts are `TextPart` and `MediaPart`, and the only supported media are images.

Decisions API 只接受以内联 base64 数据 URL 形式提供的图像，不接受托管 URL。请以字节或 `Resource` 的形式提供图像，例如 `MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, new ClassPathResource("photo.png")))`。持有托管 URL 的 `Media` 会被拒绝。

> [!quote]- 英文原文
> The Decisions API accepts images only as inline base64 data URLs, not as hosted URLs. Give an image as bytes or as a `Resource`, for example `MediaPart.of(new Media(MimeTypeUtils.IMAGE_PNG, new ClassPathResource("photo.png")))`. A `Media` that holds a hosted URL is rejected.

## 响应映射（Response Mapping）

`predicate` 答案会变成 `YesNoAnswer`，`choice` 答案会变成 `ChoiceAnswer`，`score` 答案会变成 `ScoreAnswer`。被拒绝的问题会得到一个 `RefusalAnswer`。

> [!quote]- 英文原文
> A `predicate` answer becomes a `YesNoAnswer`, a `choice` answer becomes a `ChoiceAnswer`, and a `score` answer becomes a `ScoreAnswer`. A refused question gets a `RefusalAnswer`.

回答所用的模型和 token 用量来自响应体。用量包括缓存的以及缓存写入的输入 token。

> [!quote]- 英文原文
> The model that answered and the token usage come from the response body. The usage includes the cached and cache-write input tokens.

Decisions API 不会在响应体中返回 id。取而代之，Spring AI 会把 `x-request-id` 头的请求 id 记录为响应的 id。你可以从 `response.getMetadata().getId()` 以及 `gen_ai.response.id` observation 键获取它。当你就某项决策联系 OpenAI 时，请使用这个 id。

> [!quote]- 英文原文
> The Decisions API returns no id in the response body. Instead, Spring AI records the request id of the `x-request-id` header as the id of the response. You get it from `response.getMetadata().getId()` and from the `gen_ai.response.id` observation key. Use this id when you contact OpenAI about a decision.

## 可观测性（Observability）

Spring AI 将这些调用作为 `decision` 操作进行观测，`gen_ai.system` 键的值为 `openai`。请参阅[[Observability#决策模型（Decision Model）|决策模型可观测性]]。

> [!quote]- 英文原文
> Spring AI observes the calls as `decision` operations, with `openai` as the `gen_ai.system` key. See [[Observability#决策模型（Decision Model）|Decision Model observability]].

## 示例控制器（Sample Controller）

该 starter 会创建一个 `DecisionModel` bean，你可以将其注入到你的类中。下面是一个使用它对客户消息进行分类的简单 `@RestController`：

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

如果你不使用 Spring Boot，可以自行配置 `OpenAiDecisionModel`。将 `spring-ai-openai` 依赖添加到 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> If you don’t use Spring Boot, you can configure the `OpenAiDecisionModel` yourself. Add the `spring-ai-openai` dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-openai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

然后创建一个 `OpenAiDecisionModel`，并用它对客户消息进行分类：

> [!quote]- 英文原文
> Then create an `OpenAiDecisionModel`, and use it to sort a customer message:

```java
OpenAiDecisionModel decisionModel = OpenAiDecisionModel.builder()
    .options(OpenAiDecisionOptions.builder()
        .apiKey(System.getenv("OPENAI_API_KEY"))
        .model("gpt-6-luna")
        .build())
    .build();

DecisionResponse response = decisionModel.call("Where is my order? I ordered it two weeks ago.",
        Map.of("topic", ChoiceQuestion.of("What is the message about?",
                "delivery", "product", "account", "other")));
```

## 自定义 HTTP 客户端（Customizing the HTTP Client）

Spring AI 在底层使用官方 `openai-java` SDK，并用由 `SpringAiOpenAiHttpClient.Builder` 构建的自定义 OkHttp 客户端配置其 HTTP 传输。你可以通过暴露一个或多个 `OpenAiHttpClientBuilderCustomizer` bean，在底层 `OkHttpClient` 创建之前拦截该 builder。每个 customizer 都会收到所有 OpenAI 模型（聊天、嵌入、图像、音频、审核）共用的同一个 builder，因此自定义会统一生效。

> [!quote]- 英文原文
> Spring AI uses the official `openai-java` SDK under the hood and configures its HTTP transport with a custom OkHttp client built by `SpringAiOpenAiHttpClient.Builder`. You can intercept that builder before the underlying `OkHttpClient` is created by exposing one or more `OpenAiHttpClientBuilderCustomizer` beans. Each customizer receives the same builder used by every OpenAI model (chat, embedding, image, audio, moderation), so the customization applies uniformly.

```java
@FunctionalInterface
public interface OpenAiHttpClientBuilderCustomizer {
    void customize(SpringAiOpenAiHttpClient.Builder builder);
}
```

典型用例包括：

- 注册 OkHttp `Interceptor` 实例（身份验证、传播头、自定义日志记录）；

- 替换 dispatcher 的 `ExecutorService`（例如，将异步 I/O 路由到虚拟线程）；

- 配置 builder 提供的代理、SSL、主机名验证或连接池大小。

> [!quote]- 英文原文
> Typical use cases include:
>
> - registering OkHttp `Interceptor` instances (authentication, propagation headers, custom logging);
>
> - swapping the dispatcher `ExecutorService` (for example, to route async I/O through virtual threads);
>
> - configuring proxy, SSL, hostname verification, or the connection-pool sizing exposed by the builder.

当存在多个 customizer 时，它们会按 `@Order` / `Ordered` 顺序在 Spring AI 自身的默认值之后应用，因此用户代码会胜出。

> [!quote]- 英文原文
> When several customizers are present, they are applied in `@Order` / `Ordered` order, after Spring AI’s own defaults, so user code wins.

通过 `OpenAi*Model.Builder` 手动装配模型时，也可以使用同一个钩子：

> [!quote]- 英文原文
> The same hook is available when wiring a model manually via the `OpenAi*Model.Builder`:

```java
var chatModel = OpenAiChatModel.builder()
    .options(OpenAiChatOptions.builder().model("gpt-4o").build())
    .httpClientBuilderCustomizer(myCustomizer)
    .build();
```

## 示例代码（Example Code）

`OpenAiDecisionModelIT` 测试中有更多关于如何使用 OpenAI 决策模型的示例。

> [!quote]- 英文原文
> The `OpenAiDecisionModelIT` test has more examples of how to use the OpenAI decision model.

**来源**：[OpenAI Decision Models](https://docs.spring.io/spring-ai/reference/integrations/models/openai/decision.html) · Spring AI 2.1.1 · 译于 2026-12-20
