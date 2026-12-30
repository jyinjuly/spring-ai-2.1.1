---
title: Google GenAI 决策模型
source: https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/decision.html
source_title: Google GenAI Decision Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google GenAI 决策模型（Google GenAI Decision Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 通过[[Decision Models|决策模型]] API 支持 [Gemini Decisions API](https://aistudio.google.com/docs/decisions-api)。决策模型会从一组已知的可能结果中选出一个结果——例如是或否、几个类别之一，或某个尺度上的一个等级——并告诉你每种结果的可能性有多大。

> [!quote]- 英文原文
> Spring AI supports the [Gemini Decisions API](https://aistudio.google.com/docs/decisions-api) through the [[Decision Models]] API. A decision model picks one result from a known set of possible results, such as yes or no, one of a few categories, or a level on a scale, and tells you how likely each result is.

`GoogleGenAiDecisionModel` 通过 [Google GenAI Java SDK](https://github.com/googleapis/java-genai) 使用 Decisions API，这是一个独立于内容生成的端点。默认情况下，它使用 `gemini-decision-1` 模型。该模型可以针对文本、图像、音频、视频和 PDF 文档做出决策，并且不生成任何文本，因此只对输入 token 计费。

> [!quote]- 英文原文
> `GoogleGenAiDecisionModel` uses the Decisions API, an endpoint that is separate from content generation, through the [Google GenAI Java SDK](https://github.com/googleapis/java-genai). By default, it uses the `gemini-decision-1` model. The model decides about text, images, audio, video and PDF documents, and it generates no text, so only the input tokens are billed.

> [!note] 说明
> Decisions API 仅由 Gemini Developer API 提供。它无法通过 Vertex AI 使用，因此该决策模型需要 API 密钥，并且没有 Vertex AI 相关设置。

> [!quote]- 英文原文
> The Decisions API is served by the Gemini Developer API only. It is not available through Vertex AI, so the decision model takes an API key and has no Vertex AI settings.

## 前提条件（Prerequisites）

1. 在 [Google AI Studio API 密钥页面](https://aistudio.google.com/app/apikey)创建 API 密钥。

2. 按照[[Google GenAI Decision#自动配置（Auto-configuration）|自动配置]]中的说明，将 Spring AI Google GenAI 决策 starter 添加到你的项目中。

> [!quote]- 英文原文
> 1. Create an API key on the [Google AI Studio API Keys page](https://aistudio.google.com/app/apikey).
>
> 2. Add the Spring AI Google GenAI decision starter to your project, as described in [[Google GenAI Decision#自动配置（Auto-configuration）|Auto-configuration]].

## 自动配置（Auto-configuration）

Spring AI 为 Google GenAI 决策模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到你的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Google GenAI decision model. To enable it, add the following dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-decision</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-google-genai-decision'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 决策属性（Decision Properties）

> [!note] 说明
> `spring.ai.model.decision` 属性用于启用和禁用决策自动配置。
>
> 要启用它，请设置 `spring.ai.model.decision=google-genai`（这是默认值）。
>
> 要禁用它，请设置 `spring.ai.model.decision=none`，或任何不是 `google-genai` 的值。

> [!quote]- 英文原文
> The `spring.ai.model.decision` property enables and disables the decision auto-configuration.
>
> To enable it, set `spring.ai.model.decision=google-genai` (this is the default).
>
> To disable it, set `spring.ai.model.decision=none`, or any value other than `google-genai`.

前缀 `spring.ai.google.genai.decision` 是用于配置 Google GenAI 决策模型及其连接的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.decision` is the property prefix to configure the Google GenAI decision model and its connection.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.decision | 启用 Google GenAI 决策模型。 | `google-genai` |
| spring.ai.google.genai.decision.api-key | Gemini Developer API 的 API 密钥。此项为必填。 | - |
| spring.ai.google.genai.decision.timeout | 每次请求尝试的超时时间。 | `120s` |
| spring.ai.google.genai.decision.model | 要使用的决策模型名称。 | `gemini-decision-1` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.decision | Enables the Google GenAI decision model. | `google-genai` |
> | spring.ai.google.genai.decision.api-key | The API key for the Gemini Developer API. It is required. | - |
> | spring.ai.google.genai.decision.timeout | The timeout of each attempt of a request. | `120s` |
> | spring.ai.google.genai.decision.model | The name of the decision model to use. | `gemini-decision-1` |

> [!note] 说明
> 决策模型有自己独立的连接。它不使用聊天模型的 `spring.ai.google.genai.api-key` 属性。

> [!quote]- 英文原文
> The decision model has its own connection. It doesn’t use the `spring.ai.google.genai.api-key` property of the chat model.

> [!tip] 提示
> 你可以通过 `DecisionPrompt` 的[[Google GenAI Decision#运行时选项（Runtime Options）|运行时选项]]，为单次调用更改 `spring.ai.google.genai.decision.model` 属性。

> [!quote]- 英文原文
> You can change the `spring.ai.google.genai.decision.model` property for one call, with the [[Google GenAI Decision#运行时选项（Runtime Options）|Runtime Options]] of the `DecisionPrompt`.

## 运行时选项（Runtime Options）

`GoogleGenAiDecisionOptions` 保存一次决策调用的设置，也就是模型的名称。启动时，模型使用 `spring.ai.google.genai.decision.model` 属性。你可以通过在提示词上设置选项，为单次调用更改该设置：

> [!quote]- 英文原文
> `GoogleGenAiDecisionOptions` holds the settings of a decision call, which is the name of the model. At startup, the model uses the `spring.ai.google.genai.decision.model` property. You can change it for one call by setting options on the prompt:

```java
DecisionResponse response = googleGenAiDecisionModel.call(DecisionPrompt.builder()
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
    .options(GoogleGenAiDecisionOptions.builder()
        .model("gemini-decision-1")
        .build())
    .build());

boolean defect = response.getYesNo("defect").isYes();
String topic = response.getChoice("topic").getValue();
int satisfaction = response.getScore("satisfaction").getNearestLevel();
```

可移植的 `DecisionOptions` 也同样适用。

> [!quote]- 英文原文
> The portable `DecisionOptions` work too.

## 支持的特性（Supported Features）

| 特性 | 是否支持 | 备注 |
| --- | --- | --- |
| 文本输入 | 是 |  |
| 带媒体的文本 | 是 | 图像、音频、视频和 PDF 文档，可以内联数据或 URL 的形式提供。请参阅[[Google GenAI Decision#请求映射（Request Mapping）\|请求映射]]。 |
| 字段输入 | 是 | 以文本形式发送。 |
| 对话输入 | 是 | 以文本形式发送。工具调用和工具结果以文本形式发送，推理内容不发送。 |
| 概率 | 是 | 适用于全部三种问题。 |
| 置信度 | 是 | 适用于选择和评分答案。 |
| 拒绝 | 是 | 针对整个请求，而不是单个问题。请参阅[[Google GenAI Decision#被阻止的请求（Blocked Requests）\|被阻止的请求]]。 |
| 响应 id | 否 | API 不返回响应 id。 |

> [!quote]- 英文原文
> | Feature | Supported | Notes |
> | --- | --- | --- |
> | Text input | Yes |  |
> | Text with media | Yes | Images, audio, video and PDF documents, as inline data or as a URL. See [[Google GenAI Decision#请求映射（Request Mapping）\|Request Mapping]]. |
> | Fields input | Yes | Sent as text. |
> | Conversation input | Yes | Sent as text. Tool calls and tool results are sent as text, reasoning is not. |
> | Probabilities | Yes | For all three kinds of questions. |
> | Confidence | Yes | For choice and score answers. |
> | Refusals | Yes | For the whole request, not for one question. See [[Google GenAI Decision#被阻止的请求（Blocked Requests）\|Blocked Requests]]. |
> | Response id | No | The API returns none. |

## 请求映射（Request Mapping）

每个问题都会成为请求 `questions` 中的一个条目。

> [!quote]- 英文原文
> Each question becomes one entry of the `questions` of the request.

| Spring AI 问题 | Gemini 问题类型 | 备注 |
| --- | --- | --- |
| `YesNoQuestion` | `noul` | `whenYes` 和 `whenNo` 分别作为 `true_description` 和 `false_description` 条件发送。 |
| `ChoiceQuestion` | `choice` | 每个选项连同其描述一起发送。该 API 接受 2 到 255 个选项。 |
| `ScoreQuestion` | `score` | 每个等级都作为一段文本 `label: description` 发送，因为该 API 没有针对单个等级的独立描述。该 API 接受 2 到 255 个等级。 |

> [!quote]- 英文原文
> | Spring AI question | Gemini question type | Notes |
> | --- | --- | --- |
> | `YesNoQuestion` | `noul` | `whenYes` and `whenNo` are sent as the `true_description` and `false_description` criteria. |
> | `ChoiceQuestion` | `choice` | Each option is sent with its description. The API accepts from 2 to 255 options. |
> | `ScoreQuestion` | `score` | Each level is sent as one text, `label: description`, since the API has no separate description for a level. The API accepts from 2 to 255 levels. |

该 API 用一个由最多 64 个字母、数字、下划线和连字符组成的键来标识问题。符合要求的名称（例如 `is_spam`）会直接用作键。其他任何名称（例如 `is it spam?`）则使用生成的键发送，而答案仍会以你给定的名称返回。模型永远不会看到这些键，因此名称不会影响答案。

> [!quote]- 英文原文
> The API identifies a question by a key of up to 64 letters, digits, underscores and hyphens. A question name that fits, such as `is_spam`, is used as the key. Any other name, such as `is it spam?`, is sent under a generated key, and the answer comes back under the name you gave. The model never sees the keys, so the names don’t change the answers.

仅由文本构成的输入会以字符串形式发送。任何其他输入都会按顺序作为内容块列表发送：

> [!quote]- 英文原文
> An input made of text only is sent as a string. Any other input is sent as a list of content blocks, in order:

- 对于 `DecisionInput.content(…​)`：其内容部分；

- 对于 `DecisionInput.fields(…​)`：每个字段一行，形式为 `name: value`，其中 map 和 list 以 JSON 表示。包含内容部分的字段会变成一行 `name:`，其后跟随这些部分；

- 对于 `DecisionInput.conversation(…​)`：每条消息的内容各占一行，行首为消息的角色，因为该 API 不接受对话历史。工具调用和工具结果会变成额外的行，媒体则在其出现的位置变成一个块。

> [!quote]- 英文原文
> - for `DecisionInput.content(…​)`: its content parts;
>
> - for `DecisionInput.fields(…​)`: one line for each field, as `name: value`, with maps and lists as JSON. A field that holds content parts becomes a `name:` line, followed by those parts;
>
> - for `DecisionInput.conversation(…​)`: the content of each message on a line that starts with the role of the message, since the API takes no conversation history. Tool calls and tool results become extra lines, and media becomes a block where it appears.

推理部分不会发送。支持的内容部分是 `TextPart` 和 `MediaPart`。

> [!quote]- 英文原文
> Reasoning parts are not sent. The supported content parts are `TextPart` and `MediaPart`.

`Media` 会依据其 MIME 类型变成 `image`、`audio`、`video` 或 `document` 块。唯一支持的文档类型是 `application/pdf`。持有字节的 `Media` 会以内联方式发送，即 base64 数据。持有 URL 的 `Media` 则作为引用发送；对于 Gemini Files API 的 URI 以及公开或带签名的 HTTPS URL，该 API 都会接受这种引用。

> [!quote]- 英文原文
> A `Media` becomes an `image`, `audio`, `video` or `document` block, depending on its MIME type. The only supported document type is `application/pdf`. A `Media` that holds bytes is sent inline, as base64 data. A `Media` that holds a URL is sent as a reference, which the API accepts for the URIs of the Gemini Files API and for public or signed HTTPS URLs.

```java
Media invoice = new Media(Media.Format.DOC_PDF, new ClassPathResource("invoice.pdf"));

DecisionResponse response = decisionModel.call(
        DecisionInput.content(TextPart.of("An invoice from a supplier: "), MediaPart.of(invoice)),
        Map.of("overdue", YesNoQuestion.of("Is the invoice past its due date?")));
```

## 响应映射（Response Mapping）

`noul` 答案会变成 `YesNoAnswer`，`choice` 答案会变成 `ChoiceAnswer`，`score` 答案会变成 `ScoreAnswer`。

> [!quote]- 英文原文
> A `noul` answer becomes a `YesNoAnswer`, a `choice` answer becomes a `ChoiceAnswer`, and a `score` answer becomes a `ScoreAnswer`.

该 API 按选项名称排序来报告各选项的概率。Spring AI 则按你声明选项的顺序返回它们。

> [!quote]- 英文原文
> The API reports the probabilities of a choice sorted by option name. Spring AI gives them back in the order you declared the options in.

token 用量来自响应体。该 API 不生成文本，因此输出 token 始终为零。该 API 不返回响应 id，也不返回模型名称，因此元数据中没有 id，其模型即为所请求的模型。

> [!quote]- 英文原文
> The token usage comes from the response body. The API generates no text, so the output tokens are always zero. The API returns no response id and no model name, so the metadata has no id, and its model is the one that was requested.

### 被阻止的请求（Blocked Requests）

该 API 的安全过滤器会阻止整个请求。被阻止的请求不会让调用失败。取而代之的是，提示词中的每个问题都会得到一个 `RefusalAnswer`，并且 `getReason()` 返回该 API 给出的原因，例如 `safety: Request blocked due to safety violations`。

> [!quote]- 英文原文
> The safety filters of the API block a request as a whole. A blocked request doesn’t make the call fail. Instead, every question of the prompt gets a `RefusalAnswer`, and `getReason()` returns the reason that the API gave, such as `safety: Request blocked due to safety violations`.

```java
if (response.isRefused("defect")) {
    String reason = response.getAnswer("defect", RefusalAnswer.class).getReason();
}
```

该 API 的其他任何错误都会被抛出。超时、速率限制或服务器错误会作为 `TransientAiException` 抛出。其他任何错误（例如无效请求）会作为 `NonTransientAiException` 抛出，并附带该 API 的消息。若一次请求由于连接失败或超时而没有得到应答，也会作为 `TransientAiException` 抛出。

> [!quote]- 英文原文
> Any other error of the API is thrown. A timeout, a rate limit or a server error is thrown as a `TransientAiException`. Any other error, such as an invalid request, is thrown as a `NonTransientAiException`, with the message of the API. A request that gets no answer, because the connection failed or the timeout passed, is thrown as a `TransientAiException` too.

## 超时与重试（Timeouts and Retries）

默认情况下，请求的每次尝试超时时间为 120 秒。你可以通过 `spring.ai.google.genai.decision.timeout` 属性，或连接详情中的 `timeout` 来更改它。如果一次尝试在该时间内没有得到应答，就会失败，并且不会重试。

> [!quote]- 英文原文
> Each attempt of a request has a timeout of 120 seconds by default. You can change it with the `spring.ai.google.genai.decision.timeout` property, or with the `timeout` of the connection details. An attempt that gets no answer in that time fails, and is not tried again.

`GoogleGenAiDecisionModel` 自身不会重试。对于该 API 以超时、速率限制或服务器错误应答的请求，Google GenAI SDK 的客户端会重试，默认最多尝试五次。要更改这一行为，请按照[[Google GenAI Decision#手动配置（Manual Configuration）|手动配置]]中的说明自行构建客户端，并设置其 `HttpOptions` 的 `retryOptions`。

> [!quote]- 英文原文
> `GoogleGenAiDecisionModel` doesn’t retry by itself. The client of the Google GenAI SDK retries the requests that the API answered with a timeout, a rate limit or a server error, with up to five attempts by default. To change this, build the client yourself, as described in [[Google GenAI Decision#手动配置（Manual Configuration）|Manual Configuration]], and set the `retryOptions` of its `HttpOptions`.

## 可观测性（Observability）

Spring AI 将这些调用作为 `decision` 操作进行观测，`gen_ai.system` 键的值为 `google_genai`。请参阅[[Observability#决策模型（Decision Model）|决策模型可观测性]]。

> [!quote]- 英文原文
> Spring AI observes the calls as `decision` operations, with `google_genai` as the `gen_ai.system` key. See [[Observability#决策模型（Decision Model）|Decision Model observability]].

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

如果你不使用 Spring Boot，可以自行配置 `GoogleGenAiDecisionModel`。将 `spring-ai-google-genai-decision` 依赖添加到你的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> If you don’t use Spring Boot, you can configure the `GoogleGenAiDecisionModel` yourself. Add the `spring-ai-google-genai-decision` dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-google-genai-decision</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-google-genai-decision'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

然后创建一个 `GoogleGenAiDecisionModel`，并用它对一条客户消息进行分类：

> [!quote]- 英文原文
> Then create a `GoogleGenAiDecisionModel`, and use it to sort a customer message:

```java
GoogleGenAiDecisionModel decisionModel = GoogleGenAiDecisionModel.builder()
    .connectionDetails(GoogleGenAiDecisionConnectionDetails.builder()
        .apiKey(System.getenv("GOOGLE_API_KEY"))
        .build())
    .build();

DecisionResponse response = decisionModel.call("Where is my order? I ordered it two weeks ago.",
        Map.of("topic", ChoiceQuestion.of("What is the message about?",
                "delivery", "product", "account", "other")));
```

若要进一步控制连接，例如它的重试或代理，请把你自己构建的 Google GenAI SDK 客户端交给连接详情。SDK 不会为这样的客户端设置超时，因此请自行设置一个：

> [!quote]- 英文原文
> To control the connection further, such as its retries or its proxy, give the connection details a client of the Google GenAI SDK that you built yourself. The SDK sets no timeout on such a client, so set one:

```java
Client client = Client.builder()
    .apiKey(System.getenv("GOOGLE_API_KEY"))
    .httpOptions(HttpOptions.builder()
        .timeout(30_000)
        .retryOptions(HttpRetryOptions.builder().attempts(2).build())
        .build())
    .build();

GoogleGenAiDecisionModel decisionModel = GoogleGenAiDecisionModel.builder()
    .connectionDetails(GoogleGenAiDecisionConnectionDetails.builder().client(client).build())
    .build();
```

无论客户端在其他调用中使用哪个版本，决策模型请求的都是 API 的 `v1beta` 版本。你可以通过连接详情的 `apiVersion` 更改它。

> [!quote]- 英文原文
> The decision model requests the `v1beta` version of the API, whatever version the client uses for its other calls. You can change it with the `apiVersion` of the connection details.

使用 Spring Boot 时，你自己的 `GoogleGenAiDecisionConnectionDetails` bean 会替换自动配置的连接。

> [!quote]- 英文原文
> With Spring Boot, a `GoogleGenAiDecisionConnectionDetails` bean of your own replaces the auto-configured connection.

## 示例代码（Example Code）

`GoogleGenAiDecisionModelIT` 测试中有更多关于如何使用 Google GenAI 决策模型的示例。

> [!quote]- 英文原文
> The `GoogleGenAiDecisionModelIT` test has more examples of how to use the Google GenAI decision model.

**来源**：[Google GenAI Decision Models](https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/decision.html) · Spring AI 2.1.1 · 译于 2026-12-20
