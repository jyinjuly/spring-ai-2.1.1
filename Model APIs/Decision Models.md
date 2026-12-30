---
title: 决策模型
source: https://docs.spring.io/spring-ai/reference/models/decision.html
source_title: Decision Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 决策模型（Decision Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

应用中的许多决策只会有少量且已知的候选结果：是或否、几个类别中的一个，或某个刻度上的一个等级。你可以询问聊天模型，但它给出的是自由文本，你还得自己把这段文本转换成可靠的“是”或“否”。决策模型正是为这类决策而设计的。你描述可能出现的结果，模型则选出一个结果，并告诉你每种结果的可能性有多大。

> [!quote]- 英文原文
> Many decisions in an application have a small, known set of possible results: yes or no, one of a few categories, or a level on a scale. You could ask a chat model, but it answers with free text, and you must turn that text into a reliable yes or no yourself. A decision model is made for these decisions. You describe the possible results, and the model picks one and tells you how likely each result is.

因此，决策模型非常适合分类任务，例如按主题对客户消息进行分类，并把每条消息发送给合适的团队。它们也很适合用作护栏，例如在提示词注入到达聊天模型之前将其拦截，或找出检索到的文档并不支持的聊天回答。它们还能帮助处理日常业务逻辑，例如判断客户是否报告了产品故障，或客户的满意程度如何。

> [!quote]- 英文原文
> This makes decision models a good fit for classification, such as sorting customer messages by topic and sending each one to the right team. They also work well as guardrails, for example, to stop a prompt injection before it reaches a chat model, or to find a chat answer that the retrieved documents don’t support. They also help with everyday business logic, such as finding out whether a customer reports a broken product, or how satisfied the customer is.

对于同样的问题，决策模型通常比聊天模型更快、更便宜。它会报告每种结果的可能性，因此由你的应用来决定：模型必须有多确定，才能依据该答案采取行动。

> [!quote]- 英文原文
> A decision model is usually faster and cheaper than a chat model that you ask the same thing. It reports how likely each result is, so your application decides how sure the model must be before it acts on the answer.

决策模型仍然是机器学习模型，而不是规则引擎：它的答案不是确定性的，也可能出错。对于每一项决策，都要考虑答案出错时会发生什么。当错误的代价高昂时，应让人来核查答案，或采用安全的默认值。

> [!quote]- 英文原文
> A decision model is still a machine learning model, not a rule engine: its answers are not deterministic, and they can be wrong. For each decision, think about what happens when the answer is wrong. When a mistake is expensive, let a person check the answer or use a safe default.

## 快速开始（Quick Start）

从[[Decision Models#可用实现（Available Implementations）|可用实现]]中选择一个，并添加其 Spring Boot starter。试用决策模型最快的方式是 Ollama。它运行在你的机器上，并且不需要 API 密钥。安装 Ollama 0.40.4 或更高版本，启动它，然后把 Spring AI Ollama starter 添加到你的项目中：

> [!quote]- 英文原文
> Pick one of the [[Decision Models#可用实现（Available Implementations）|available implementations]] and add its Spring Boot starter. The quickest way to try decision models is Ollama. It runs on your machine and needs no API key. Install Ollama 0.40.4 or later, start it, and add the Spring AI Ollama starter to your project:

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

然后拉取 `d1-omni:600m`，这是 Ollama 集成的默认决策模型：

> [!quote]- 英文原文
> Then pull `d1-omni:600m`, the default decision model of the Ollama integration:

```shellscript
ollama pull d1-omni:600m
```

Spring AI 也可以在启动时为你拉取模型，只需设置 `spring.ai.ollama.init.pull-model-strategy=when_missing`。详情请参阅[[Ollama Decision#自动拉取模型（Auto-pulling Models）|自动拉取模型]]。

> [!quote]- 英文原文
> Spring AI can also pull the model for you at startup, with `spring.ai.ollama.init.pull-model-strategy=when_missing`. See [[Ollama Decision#自动拉取模型（Auto-pulling Models）|Auto-pulling Models]] for the details.

该 starter 会创建一个 `DecisionModel` bean。注入它，然后向它提问即可：

> [!quote]- 英文原文
> The starter creates a `DecisionModel` bean. Inject it, and ask it questions:

[triage](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.modelapis.DecisionModelsTest.triage)   ^zuupd8

```java
@Service
class SupportTriage {

    private final DecisionModel decisionModel;

    SupportTriage(DecisionModel decisionModel) {
        this.decisionModel = decisionModel;
    }

    void triage() {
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

}
```

这个提示词针对客户消息提出了三个具名问题，每种类型各一个。响应中为每个问题给出一个答案。本页的其余部分会逐一解释各个部分，各提供方页面也使用同一个示例。

> [!quote]- 英文原文
> The prompt asks three named questions about the customer message, one of each kind. The response has one answer for each question. The rest of this page explains each part, and the provider pages use the same example.

下图整体展示了这个示例：带有输入和三个问题的提示词，携带模型为每种可能结果所报告的概率的答案，以及代码从每个答案中读取的内容。这些概率以及代码处理结果的方式都只是示例。

> [!quote]- 英文原文
> The following diagram shows the example as a whole: the prompt with its input and three questions, the answers with the probability that the model reports for each possible result, and what the code reads from each answer. The probabilities, and what the code does with the results, are examples.

![支持分流示例：一个提示词、一次调用、三个答案](<assets/Decision Models 01.svg>)

*图 1 — 支持分流示例：一个提示词、一次调用、三个答案（The support triage example: one prompt, one call, three answers）*

## 提出问题（Asking Questions）

`DecisionPrompt` 保存输入、要针对输入提出的问题，以及可选的调用设置。

> [!quote]- 英文原文
> A `DecisionPrompt` holds the input, the questions to ask about it and, optionally, the settings of the call.

![提示词](<assets/Decision Models 02.svg>)

*图 2 — 提示词（The prompt）*

当你只有一段文本和一两个问题时，`call(String, Map)` 更简短，因为不需要构建提示词：

> [!quote]- 英文原文
> When you have only a text and one or two questions, `call(String, Map)` is shorter, because you don’t need to build a prompt:

```java
DecisionResponse response = decisionModel.call("Where is my order? I ordered it two weeks ago.",
        Map.of("topic", ChoiceQuestion.of("What is the message about?",
                "delivery", "product", "account", "other")));
```

### 问题（Questions）

共有三种问题，所有提供方都支持这三种类型。

> [!quote]- 英文原文
> There are three kinds of questions, and every provider supports all three.

| 问题 | 它问的是什么 | 答案 |
| --- | --- | --- |
| `YesNoQuestion` | 某事是否成立。可选的 `whenYes` 和 `whenNo` 判定标准说明什么算“是”、什么算“否”。 | `YesNoAnswer`，带有“是”的概率。 |
| `ChoiceQuestion` | 所提供的选项中哪一个最符合输入。每个选项都有一个名称，以及可选的描述。 | `ChoiceAnswer`，带有选中的选项；如果提供方会报告概率，还带有每个选项的概率。 |
| `ScoreQuestion` | 有序刻度上的哪个等级最符合输入，例如 `unhappy`、`neutral`、`happy`。每个等级都有一个标签，以及可选的描述。 | `ScoreAnswer`，带有期望等级；如果提供方会报告概率，还带有每个等级的概率。 |

> [!quote]- 英文原文
> | Question | What it asks | Answer |
> | --- | --- | --- |
> | `YesNoQuestion` | Whether something is true. Optional `whenYes` and `whenNo` criteria say what counts as a yes and what counts as a no. | `YesNoAnswer`, with the probability of yes. |
> | `ChoiceQuestion` | Which of the offered options fits the input. Each option has a name and, optionally, a description. | `ChoiceAnswer`, with the selected option and, when the provider reports them, the probability of each option. |
> | `ScoreQuestion` | Which level of an ordered scale fits the input, such as `unhappy`, `neutral`, `happy`. Each level has a label and, optionally, a description. | `ScoreAnswer`, with the expected level and, when the provider reports them, the probability of each level. |

`DecisionQuestion` 和 `DecisionAnswer` 是密封接口（sealed interface）。对问题或答案使用 `switch` 可以覆盖所有种类，编译器会检查是否有遗漏。

> [!quote]- 英文原文
> `DecisionQuestion` and `DecisionAnswer` are sealed interfaces. A `switch` over a question or an answer can cover every kind, and the compiler checks that none is missing.

以下建议有助于获得更可靠的答案：

- 根据代码接下来要做什么来选择问题类型。如果代码会走两条路径之一，就用 `YesNoQuestion`；如果会从若干路径中选一条，就用 `ChoiceQuestion`；如果需要的是优先级之类的等级，就用 `ScoreQuestion`。

- 当一个名称本身可以有不止一种理解时，添加描述。在示例中，`product` 这个选项单独看可能指任何与产品有关的问题，因此它的描述说明这是关于客户收到的商品出了问题的。`whenYes` 和 `whenNo` 判定标准对是/否问题起着同样的作用。

- 多问几个范围狭窄的问题，而不是一个宽泛的问题。提供方在一次调用中会针对同一输入回答每个问题，因此多问第三个问题的成本远低于再发起一次调用，而且每个答案都保留各自的阈值。

- 只发送决策所需的内容。一条简短消息或几个相关字段，比整份客户记录或一长段对话能带来更清晰的答案。

- 在依赖这些问题之前，先用真实输入做测试，包括那些难以判断的输入。如果概率始终接近 `0.5`，或分散在多个选项上，那就调整措辞再试一次。

> [!quote]- 英文原文
> These tips help you get more reliable answers:
>
> - Pick the kind of question from what your code does next. Use a `YesNoQuestion` when the code takes one of two paths, a `ChoiceQuestion` when it takes one of several, and a `ScoreQuestion` when it needs a level, such as a priority.
>
> - Add descriptions when a name alone can be read in more than one way. In the example, the `product` option alone could mean any question about a product, so its description says that it is about a problem with an item the customer received. The `whenYes` and `whenNo` criteria do the same for a yes/no question.
>
> - Ask several narrow questions rather than one broad one. The providers answer every question of a call against the same input, so a third question costs far less than a third call, and each answer keeps its own threshold.
>
> - Send only what the decision needs. A short message, or a few relevant fields, gives clearer answers than a whole customer record or a long conversation.
>
> - Try your questions on real inputs before you rely on them, including inputs that are hard to decide. If the probabilities stay close to `0.5`, or are spread over several options, change the wording and try again.

答案会按与问题相同的顺序返回。`Map.of(…)` 不保证顺序，所以如果顺序对你很重要，就向 builder 逐个添加问题，或使用 `LinkedHashMap`。

> [!quote]- 英文原文
> The answers come back in the same order as the questions. `Map.of(…)` has no order, so when the order is important to you, add the questions one by one to the builder, or use a `LinkedHashMap`.

### 输入（Inputs）

输入是问题所针对的内容。`DecisionInput` 提供三种输入，`DecisionPrompt` builder 为每一种都提供了对应的方法。

> [!quote]- 英文原文
> The input is what the questions are about. `DecisionInput` offers three kinds of input, and the `DecisionPrompt` builder has a method for each of them.

| 输入 | 用途 |
| --- | --- |
| `text(String)` | 纯文本，例如一条客户消息。对于带图像的文本，请使用 `content(MessagePart...)`。它接受与聊天消息相同的内容部件，例如一个 `TextPart` 后跟一个 `MediaPart`。 |
| `fields(Map)` | 由具名字段组成的输入，例如一条客户消息连同有关客户订单的数字。模型会拿到每个值及其名称，因此它知道每个值的含义。值可以是字符串、数字、布尔值、null、map 和 list。顶层字段也可以包含内容部件，例如一张图像。使用 `LinkedHashMap` 可以保持字段的顺序。 |
| `conversation(List<Message>)` | 一段对话，由 `ChatModel` 所接受的同样那些 `Message` 类型组成。用它来检查一次交流，例如判断最后一条助手回答是否正确。 |

> [!quote]- 英文原文
> | Input | Use it for |
> | --- | --- |
> | `text(String)` | A plain text, such as a customer message. For a text with images, use `content(MessagePart...)`. It takes the same content parts as a chat message, such as a `TextPart` followed by a `MediaPart`. |
> | `fields(Map)` | An input made of named fields, such as a customer message together with numbers about the customer’s orders. The model gets each value with its name, so it knows what each value means. Values can be strings, numbers, booleans, nulls, maps, and lists. A top-level field can also hold content parts, such as an image. Use a `LinkedHashMap` to keep the fields in order. |
> | `conversation(List<Message>)` | A conversation, made of the same `Message` types that a `ChatModel` takes. Use it to check an exchange, for example, whether the last assistant answer is correct. |

对于任何类型的输入，`call(DecisionInput, Map)` 的用法都与 `call(String, Map)` 类似：

> [!quote]- 英文原文
> For any kind of input, `call(DecisionInput, Map)` works like `call(String, Map)`:

```java
Map<String, Object> customer = new LinkedHashMap<>();
customer.put("message", "This is the third time my order arrives late.");
customer.put("orders", 12);
customer.put("late_deliveries", 3);

DecisionResponse repeated = decisionModel.call(DecisionInput.fields(customer),
        Map.of("repeated", YesNoQuestion.of("Does the customer say that the problem happened before?")));

// expected: no, because the assistant talks about the delivery date, not about returns
DecisionResponse answered = decisionModel.call(
        DecisionInput.conversation(List.of(
            new UserMessage("Can I return the headphones?"),
            new AssistantMessage("Your order will arrive on Friday."))),
        Map.of("answered", YesNoQuestion.of("Does the last assistant message answer the user's question?")));
```

并非每个提供方都支持每种输入或每种内容部件（例如图像）。详情请参阅各提供方的页面。

> [!quote]- 英文原文
> Not every provider supports every kind of input or content part, such as images. See the provider pages for details.

### 选项（Options）

`DecisionOptions` 保存一次调用的设置，例如要使用的模型。把它设置到提示词上，可以为单次调用更改模型的默认设置。例如，使用 Ollama 时，你可以为一次调用换用一个更大的模型：

> [!quote]- 英文原文
> `DecisionOptions` holds the settings of a call, such as the model to use. Set it on the prompt to change the model’s default settings for one call. For example, with Ollama you can use a larger model for one call:

```java
DecisionPrompt prompt = DecisionPrompt.builder()
    .text("Where is my order? I ordered it two weeks ago.")
    .question("topic", ChoiceQuestion.of("What is the message about?",
            "delivery", "product", "account", "other"))
    .options(DecisionOptions.builder().model("d1-omni:2b").build())
    .build();
```

选项对象是不可变的。`mutate()` 返回一个以其值为起点的 builder，`combineWith(…)` 则把另一个 builder 设置的值设置到某个 builder 上。模型就是这样把默认设置与提示词中的设置合并起来的：提示词中的设置只更改它们所设置的那些项，其余项则采用模型的默认设置。每个提供方都有自己的 options 类，其中包含更多设置，详情见各提供方的页面。

> [!quote]- 英文原文
> Options are immutable. `mutate()` returns a builder that starts from their values, and `combineWith(…)` sets on a builder the values that another builder sets. This is how a model combines its default settings with the settings of the prompt: the settings of the prompt change only what they set, and the model’s default settings apply to the rest. Each provider has its own options class with more settings, described on its page.

## 读取答案（Reading Answers）

`DecisionResponse` 为每个问题保存一个答案，并保存本次调用的元数据。

> [!quote]- 英文原文
> A `DecisionResponse` holds one answer for each question, and the metadata of the call.

![响应](<assets/Decision Models 03.svg>)

*图 3 — 响应（The response）*

要按名称获取某个问题的答案，请使用对应类型的方法：`getYesNo(name)`、`getChoice(name)` 或 `getScore(name)`。`getAnswer(name, Class)` 对任何类型的答案都做同样的事。`hasAnswer(name)` 则告诉你响应中是否有某个问题的答案，包括拒绝回答的情况。

> [!quote]- 英文原文
> Get the answer to a question by its name, with the method for its kind: `getYesNo(name)`, `getChoice(name)` or `getScore(name)`. `getAnswer(name, Class)` does the same for any kind of answer. `hasAnswer(name)` tells whether the response has an answer to a question, including a refusal.

### 是/否答案（Yes/No Answers）

`YesNoAnswer` 以 `getProbability()` 的形式给出“是”的概率。当该概率至少为 `0.5` 时，`isYes()` 返回“是”。使用 `isYes(double)` 时，你可以自己选择阈值：

> [!quote]- 英文原文
> A `YesNoAnswer` has the probability of yes, as `getProbability()`. `isYes()` answers yes when that probability is at least `0.5`. With `isYes(double)`, you choose the threshold:

```java
// open a repair ticket automatically only when the model is very sure
boolean defect = response.getYesNo("defect").isYes(0.9);
```

### 选择答案（Choice Answers）

`ChoiceAnswer` 以 `getValue()` 的形式给出选中的选项。当提供方报告概率时，它还会给出每个选项的概率：

> [!quote]- 英文原文
> A `ChoiceAnswer` has the selected option, as `getValue()`. When the provider reports them, it also has the probability of each option:

- 所选选项的 `getProbability()`；

- 任意选项的 `getProbability(option)`；

- 所有选项的 `getRankedOptions()`，按可能性从高到低排列。

> [!quote]- 英文原文
> - `getProbability()` for the selected option;
>
> - `getProbability(option)` for any option;
>
> - `getRankedOptions()` for all the options, from the most to the least likely.

如果所选选项只比第二可能的选项略高一点，说明这条消息本身并不明确。在这种情况下，交给人工处理可能更合适。

> [!quote]- 英文原文
> If the selected option is only a little more likely than the second one, the message is not clear. In that case, a person may handle it better.

`ChoiceAnswer` 总会指定一个选项，即使没有一个真正合适。当“以上都不是”确实是一种可能结果时，请把它作为一个 `YesNoQuestion` 与这个选择题并列提出。

> [!quote]- 英文原文
> A `ChoiceAnswer` always names an option, even when none of them fits. When "none of these" is a real outcome, ask it as a `YesNoQuestion` next to the choice.

### 评分答案（Score Answers）

`ScoreAnswer` 有三种读取结果的方式：

> [!quote]- 英文原文
> A `ScoreAnswer` has three ways to read the result:

- `getNearestLevel()`：最可能等级的位置，从 `0` 开始。用它来采取行动。如果两个等级的可能性相同，它返回更接近期望等级的那个。

- `getValue()`：期望等级，即按概率加权的平均等级。它是介于 `0` 与等级数减一之间的一个小数。例如，`1.5` 表示模型在第二个和第三个等级之间各占一半。

- `getRoundedLevel()`：期望等级，四舍五入到最近的等级。

> [!quote]- 英文原文
> - `getNearestLevel()`: the position of the most likely level, starting at `0`. Use this one to act on. If two levels are equally likely, it returns the one closer to the expected level.
>
> - `getValue()`: the expected level, that is, the average level weighted by the probabilities. It is a decimal number between `0` and the number of levels minus one. For example, `1.5` means that the model is split between the second and the third level.
>
> - `getRoundedLevel()`: the expected level, rounded to the nearest level.

当提供方报告概率时，`getProbabilities()` 还包含每个等级的概率。如果没有报告这些概率，或者没有任何概率大于零，`getNearestLevel()` 返回的等级与 `getRoundedLevel()` 相同。

> [!quote]- 英文原文
> When the provider reports them, `getProbabilities()` also has the probability of each level. Without them, or when none of them is above zero, `getNearestLevel()` returns the same level as `getRoundedLevel()`.

期望等级可能是一个模型认为可能性不大的等级：

> [!quote]- 英文原文
> The expected level can be a level that the model thinks is unlikely:

```java
// probabilities 0.5, 0, 0.5 over the levels unhappy, neutral, happy
ScoreAnswer satisfaction = response.getScore("satisfaction");
satisfaction.getNearestLevel();  // 0, unhappy: as likely as happy and as close to 1.0, so the first one wins
satisfaction.getValue();         // 1.0, the average level weighted by the probabilities
satisfaction.getRoundedLevel();  // 1, neutral, which has no probability at all
```

### 概率与置信度（Probabilities and Confidence）

概率是模型为每种可能结果给出的值。它们并不保证答案是正确的。你也不能跨模型比较这些值，或把措辞不同的问题的概率拿来比较。请用你应用中的真实示例测试模型，据此选择阈值；更换模型后要重新测试。

> [!quote]- 英文原文
> The probabilities are the values that the model gives to each possible result. They don’t guarantee that the answer is correct. You also can’t compare them across models, or across questions with different wording. Choose your thresholds by testing the model on real examples from your application, and test them again when you change the model.

`ChoiceAnswer` 和 `ScoreAnswer` 还提供 `getConfidence()`。它是提供方自己对整个答案有多大把握的估计，取值在 `0` 到 `1` 之间。当提供方不报告该值时，它为 `null`。

> [!quote]- 英文原文
> `ChoiceAnswer` and `ScoreAnswer` also have `getConfidence()`. It is the provider’s own estimate, between `0` and `1`, of how sure it is about the whole answer. It is `null` when the provider doesn’t report it.

### 拒绝回答（Refusals）

提供方可能拒绝回答某一个问题，同时仍然回答其他问题。这个问题会得到一个 `RefusalAnswer`，并且 `response.isRefused(name)` 对它返回 `true`。针对具体类型的方法（例如 `getYesNo(name)`）对遭拒绝的问题会抛出 `IllegalStateException`。拒绝回答并不会使这次调用失败。

> [!quote]- 英文原文
> A provider can refuse to answer one question, and still answer the others. That question gets a `RefusalAnswer`, and `response.isRefused(name)` returns `true` for it. The methods for each kind, such as `getYesNo(name)`, throw an `IllegalStateException` for a refused question. A refusal doesn’t make the call fail.

### 元数据（Metadata）

`response.getMetadata()` 包含这次调用的 token 用量。当提供方报告时，它还包含响应 id 以及给出回答的模型。

> [!quote]- 英文原文
> `response.getMetadata()` has the token usage of the call. When the provider reports them, it also has the response id and the model that answered.

## 可用实现（Available Implementations）

- [[Google GenAI Decision|Google GenAI 决策模型]]

- [[Ollama Decision|Ollama 决策模型]]

- [[OpenAI Decision|OpenAI 决策模型]]

- [[Quixotic AI Jinfer (Community) Decision|Quixotic AI 决策模型]]，用于本地、JVM 内推理

- [[System One|System One 决策模型]]，适用于 TypeSafe、Laya、llmman 和 Ollama

> [!quote]- 英文原文
> - [[Google GenAI Decision|Google GenAI Decision Models]]
>
> - [[Ollama Decision|Ollama Decision Models]]
>
> - [[OpenAI Decision|OpenAI Decision Models]]
>
> - [[Quixotic AI Jinfer (Community) Decision|Quixotic AI Decision Models]], for local, in-JVM inference
>
> - [[System One|System One Decision Models]], for TypeSafe, Laya, llmman, and Ollama

## 可观测性（Observability）

Spring AI 对决策模型调用的观测方式与其他模型的调用相同。它使用 `gen_ai.client.operation` 观测，操作名为 `decision`。请参阅[[Observability#决策模型（Decision Model）|决策模型可观测性]]。

> [!quote]- 英文原文
> Spring AI observes decision model calls in the same way as the calls of other models. It uses the `gen_ai.client.operation` observation, with the `decision` operation name. See [[Observability#决策模型（Decision Model）|Decision Model observability]].

## 在 Spring AI 中的用途（Usage in Spring AI）

Spring AI 的其他功能也会使用决策模型。

> [!quote]- 英文原文
> Other Spring AI features use decision models too.

- 在 [[Retrieval Augmented Generation|RAG 管道]]中，[[Modular RAG#决策文档重排器（DecisionDocumentReranker）|`DecisionDocumentReranker`]] 通过询问每份检索到的文档是否能回答查询，来对它们排序。[[Modular RAG#决策文档过滤器（DecisionDocumentFilter）|`DecisionDocumentFilter`]] 则在文档进入提示词之前，检查其中是否存在提示词注入、矛盾以及是否相关。

- 在[[Tool Search|工具搜索]]中，[[Tool Search#DecisionToolIndex 决策索引（DecisionToolIndex (Decision)）|`DecisionToolIndex`]] 会挑选能处理某个请求的工具，或者报告没有工具能处理。

> [!quote]- 英文原文
> - In [[Retrieval Augmented Generation|RAG pipelines]], the [[Modular RAG#决策文档重排器（DecisionDocumentReranker）|`DecisionDocumentReranker`]] sorts the retrieved documents by asking whether each one answers the query. The [[Modular RAG#决策文档过滤器（DecisionDocumentFilter）|`DecisionDocumentFilter`]] checks them for prompt injection, contradictions, and relevance before they reach the prompt.
>
> - In [[Tool Search|tool search]], the [[Tool Search#DecisionToolIndex 决策索引（DecisionToolIndex (Decision)）|`DecisionToolIndex`]] picks the tool that can handle a request, or reports that no tool can.

## 基于决策模型构建（Building on Decision Models）

> [!tip] 提示 — 社区：Spring AI Decision Extensions
> [Spring AI Decision Extensions](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/) 是一个由社区维护的构建块库，构建在 `DecisionModel` API 之上。它只依赖该 API，因此可与任何可用的实现配合使用。

> [!quote]- 英文原文
> Community: Spring AI Decision Extensions
>
> [Spring AI Decision Extensions](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/) is a community-maintained library of building blocks on top of the `DecisionModel` API. It depends only on the API, so it works with any of the available implementations.

| 构建块 | 它做什么 |
| --- | --- |
| [`DecisionJudge`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/judge/DecisionJudge/) | 一个由若干范围狭窄的判定标准组成的“模型即评判者”：每条标准都有自己的阈值，全部在一次调用中作答。[`DecisionEvaluator`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/judge/DecisionEvaluator/) 把它放到 [[Evaluators]] 接口后面。 |
| [`DecisionSelfRefineAdvisor`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/self-refine/DecisionSelfRefineAdvisor/) | 一个 advisor，会评判每条聊天响应；若响应不达标，就把缺陷作为反馈再次调用模型。 |
| [`DecisionGuardrailAdvisor`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/guardrails/DecisionGuardrailAdvisor/) | 一组 advisor，依据一组危害来筛查用户消息与回复，每段文本各用一次决策调用。 |
| [`DecisionConfidenceGate`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/patterns/DecisionConfidenceGate/)、[`DecisionConsistency`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/patterns/DecisionConsistency/)、[`DecisionCompositeScore`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/patterns/DecisionCompositeScore/) | 基于答案采取行动的模式：是否行动、确认还是上报，各次调用之间答案的变化程度，以及把多个分数加权合成一个。 |
| [`DecisionChatModel`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/chat/DecisionChatModel/) | 位于 `ChatModel` 接口之后的决策模型，因此 `ChatClient.entity(…)` 可以返回带类型的分类结果。该项目将其标记为实验性。 |
| [`StubDecisionModel`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/testing/StubDecisionModel/) | 一个按脚本运行的决策模型，用于在没有提供方的情况下测试评判者与护栏。 |

> [!quote]- 英文原文
> | Building block | What it does |
> | --- | --- |
> | [`DecisionJudge`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/judge/DecisionJudge/) | A model-as-a-judge made of narrow criteria, each with its own threshold, all answered in one call. [`DecisionEvaluator`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/judge/DecisionEvaluator/) puts it behind the [[Evaluators]] interface. |
> | [`DecisionSelfRefineAdvisor`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/self-refine/DecisionSelfRefineAdvisor/) | An advisor that judges every chat response and, when it falls short, calls the model again with the defect as feedback. |
> | [`DecisionGuardrailAdvisor`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/guardrails/DecisionGuardrailAdvisor/) | Advisors that screen the user message and the reply against a set of hazards, with one decision call for each text. |
> | [`DecisionConfidenceGate`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/patterns/DecisionConfidenceGate/), [`DecisionConsistency`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/patterns/DecisionConsistency/), [`DecisionCompositeScore`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/patterns/DecisionCompositeScore/) | Patterns for acting on answers: whether to act, confirm or escalate, how much the answers vary between calls, and several scores weighed into one. |
> | [`DecisionChatModel`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/chat/DecisionChatModel/) | A decision model behind the `ChatModel` interface, so that `ChatClient.entity(…)` returns a typed classification. The project marks it as experimental. |
> | [`StubDecisionModel`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/testing/StubDecisionModel/) | A scripted decision model, to test judges and guardrails without a provider. |

下面的 `ChatClient` 会筛查用户消息，依据两条标准评判每个答案，在答案不达标时再次调用模型，并筛查回复：

> [!quote]- 英文原文
> The following `ChatClient` screens the user message, judges every answer against two criteria, calls the model again when an answer falls short, and screens the reply:

```java
DecisionJudge judge = DecisionJudge.builder(decisionModel)
    .score("helpfulness", ScoreQuestion.builder()
            .text("How well does `assistant_answer` address `user_question`?")
            .level("Terrible: irrelevant or off-topic")
            .level("Mostly unhelpful: misses the main point")
            .level("Mostly helpful: minor gaps")
            .level("Excellent: fully and correctly addressed")
            .build(), 2.0)
    .yesNo("is_plausible", YesNoQuestion.builder()
            .text("Are the values in `assistant_answer` physically plausible?")
            .whenNo("Contains an impossible or absurd value")
            .build(), 0.7)
    .build();

ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(
            DecisionGuardrailAdvisor.input(decisionModel),
            DecisionSelfRefineAdvisor.builder().judge(judge).maxRepeatAttempts(3).build(),
            DecisionGuardrailAdvisor.output(decisionModel))
    .build();
```

当至少一半的概率落在第三个等级（`2.0`）或更高时，`helpfulness` 标准通过；当“是”的概率至少为 `0.7` 时，`is_plausible` 通过。设置与配置请参阅[项目文档](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/)。

> [!quote]- 英文原文
> The `helpfulness` criterion passes when at least half of the probability is on the third level (`2.0`) or above, and `is_plausible` when the probability of yes is at least `0.7`. See the [project documentation](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/) for setup and configuration.

**来源**：[Decision Models](https://docs.spring.io/spring-ai/reference/models/decision.html) · Spring AI 2.1.1 · 译于 2026-12-20
