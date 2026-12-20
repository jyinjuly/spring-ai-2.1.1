---
title: 提示工程模式
source: https://docs.spring.io/spring-ai/reference/prompts/patterns.html
source_title: Prompt Engineering Patterns
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 提示工程模式（Prompt Engineering Patterns）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本文基于全面的[提示工程指南](https://www.kaggle.com/whitepaper-prompt-engineering)，给出提示工程技术的实际实现。该指南涵盖了有效提示工程的理论、原则与模式，而本文则演示如何使用 Spring AI 流畅的 [[ChatClient|ChatClient API]]，把这些概念转化为可运行的 Java 代码。本文使用的示例源代码位于：[提示工程模式示例](https://github.com/spring-projects/spring-ai-examples/tree/main/prompt-engineering/prompt-engineering-patterns)。

> [!quote]- 英文原文
> Practical implementations of Prompt Engineering techniques based on the comprehensive [Prompt Engineering Guide](https://www.kaggle.com/whitepaper-prompt-engineering). The guide covers the theory, principles, and patterns of effective prompt engineering, while here we demonstrate how to translate those concepts into working Java code using Spring AI’s fluent [[ChatClient|ChatClient API]]. The demo source code used in this article is available at: [Prompt Engineering Patterns Examples](https://github.com/spring-projects/spring-ai-examples/tree/main/prompt-engineering/prompt-engineering-patterns).

## 1. 配置（1. Configuration）

配置一节概述了如何使用 Spring AI 设置和调整大语言模型（LLM）。其中包括为你的用例选择合适的 LLM 提供方，以及配置重要的生成参数，这些参数控制模型输出的质量、风格和格式。

> [!quote]- 英文原文
> The configuration section outlines how to set up and tune your Large Language Model (LLM) with Spring AI. It covers selecting the right LLM provider for your use case and configuring important generation parameters that control the quality, style, and format of model outputs.

### LLM 提供方选择（LLM Provider Selection）

进行提示工程时，首先要选择一个模型。Spring AI 支持[[Chat Model Comparison|多种 LLM 提供方]]（例如 OpenAI、Anthropic、Google GenAI、AWS Bedrock、Ollama 等），让你无需改动应用代码即可切换提供方——只需更新配置。只需添加所选 starter 依赖 `spring-ai-starter-model-<MODEL-PROVIDER-NAME>`。例如，下面展示如何启用 Anthropic Claude API：

> [!quote]- 英文原文
> For prompt engineering, you will start by choosing a model. Spring AI supports [[Chat Model Comparison|multiple LLM providers]] (such as OpenAI, Anthropic, Google GenAI, AWS Bedrock, Ollama and more), letting you switch providers without changing application code - just update your configuration. Just add the selected starter dependency `spring-ai-starter-model-<MODEL-PROVIDER-NAME>`. For example, here is how to enable Anthropic Claude API:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-anthropic</artifactId>
</dependency>
```

可以像这样指定 LLM 模型名称：

> [!quote]- 英文原文
> You can specify the LLM model name like this:

```java
.options(ChatOptions.builder()
        .model("claude-sonnet-4-6"))  // Use Anthropic's Claude model
```

关于如何启用每种模型的详细信息，请参阅[[Chat Models|参考文档]]。

> [!quote]- 英文原文
> Find detailed information for enabling each model in the [[Chat Models|reference docs]].

### LLM 输出配置（LLM Output Configuration）

在深入介绍提示工程技术之前，有必要先了解如何配置 LLM 的输出行为。Spring AI 提供了多个配置选项，让你可以通过 [[Chat Models#聊天选项（Chat Options）|ChatOptions]] 构建器控制生成的各个方面。

> [!quote]- 英文原文
> Before we dive into prompt engineering techniques, it’s essential to understand how to configure the LLM’s output behavior. Spring AI provides several configuration options that let you control various aspects of generation through the [[Chat Models#聊天选项（Chat Options）|ChatOptions]] builder.

所有配置都可以像下面示例那样以编程方式应用，也可以在启动时通过 Spring 应用属性进行设置。

> [!quote]- 英文原文
> All configurations can be applied programmatically as demonstrated in the examples below or through Spring application properties at start time.

#### 温度（Temperature）

温度控制模型响应的随机性或“创造性”。

> [!quote]- 英文原文
> Temperature controls the randomness or "creativity" of the model’s response.

- **较低的值（0.0–0.3）**：响应更确定、更聚焦。更适合事实性问题、分类任务，或一致性至关重要的任务。

- **中等值（0.4–0.7）**：在确定性与创造性之间取得平衡。适合一般用例。

- **较高的值（0.8–1.0）**：响应更有创造性、更多样，也可能更出人意料。更适合创意写作、头脑风暴或生成多种选项。

> [!quote]- 英文原文
> - **Lower values (0.0-0.3)**: More deterministic, focused responses. Better for factual questions, classification, or tasks where consistency is critical.
>
> - **Medium values (0.4-0.7)**: Balanced between determinism and creativity. Good for general use cases.
>
> - **Higher values (0.8-1.0)**: More creative, varied, and potentially surprising responses. Better for creative writing, brainstorming, or generating diverse options.

```java
.options(ChatOptions.builder()
        .temperature(0.1))  // Very deterministic output
```

理解温度对提示工程至关重要，因为不同技术受益于不同的温度设置。

> [!quote]- 英文原文
> Understanding temperature is crucial for prompt engineering as different techniques benefit from different temperature settings.

> [!note] 说明：采样选项与当前模型
> 许多当前模型，尤其是推理模型，会忽略或拒绝 `temperature`、`topK` 和 `topP` 这些采样选项。例如，Spring AI 的 Anthropic 集成会忽略它们并记录一条警告，因为当前的 Anthropic API 已不再接受这些选项，而大多数 OpenAI 推理模型只接受默认温度。请到模型的[[Model Providers|提供方页面]]查看其支持的选项。本页中使用 Claude 的示例都不设置这些选项。

> [!quote]- 英文原文
> Sampling options and current models
>
> Many current models, in particular reasoning models, ignore or reject the sampling options `temperature`, `topK` and `topP`. For example, Spring AI’s Anthropic integration ignores them and logs a warning, because the current Anthropic API no longer accepts them, and most OpenAI reasoning models accept only the default temperature. Check the options of your model on its [[Model Providers|provider page]]. The examples on this page that use Claude do not set them.

#### 输出长度（Output Length (MaxTokens)）

`maxTokens` 参数限制模型在响应中可以生成的 token（词元）数量。

> [!quote]- 英文原文
> The `maxTokens` parameter limits how many tokens (word pieces) the model can generate in its response.

- **较低的值（5–25）**：适用于单个词、短语或分类标签。

- **中等值（50–400）**：适用于段落或简短说明。

- **较高的值（1000+）**：适用于长篇内容、故事或复杂说明。

> [!quote]- 英文原文
> - **Low values (5-25)**: For single words, short phrases, or classification labels.
>
> - **Medium values (50-500)**: For paragraphs or short explanations.
>
> - **High values (1000+)**: For long-form content, stories, or complex explanations.

```java
.options(ChatOptions.builder()
        .maxTokens(250))  // Medium-length response
```

设置合适的输出长度很重要，它能确保你获得完整的响应，同时避免不必要的冗长。

> [!quote]- 英文原文
> Setting appropriate output length is important to ensure you get complete responses without unnecessary verbosity.

#### 采样控制：Top-K 与 Top-P（Sampling Controls (Top-K and Top-P)）

这些参数让你可以细粒度地控制生成过程中的 token 选择。

> [!quote]- 英文原文
> These parameters give you fine-grained control over the token selection process during generation.

- **Top-K**：将 token 选择限制为最可能的 K 个下一个 token。较高的值（例如 40–50）会带来更多多样性。

- **Top-P（核采样）**：从累计概率超过 P 的最小 token 集合中动态选取。0.8–0.95 这样的值很常见。

> [!quote]- 英文原文
> - **Top-K**: Limits token selection to the K most likely next tokens. Higher values (e.g., 40-50) introduce more diversity.
>
> - **Top-P (nucleus sampling)**: Dynamically selects from the smallest set of tokens whose cumulative probability exceeds P. Values like 0.8-0.95 are common.

```java
.options(ChatOptions.builder()
        .topK(40)      // Consider only the top 40 tokens
        .topP(0.8))     // Sample from tokens that cover 80% of probability mass
```

这些采样控制与温度共同作用，塑造响应的特征。

> [!quote]- 英文原文
> These sampling controls work in conjunction with temperature to shape response characteristics.

#### 结构化响应格式（Structured Response Format）

除了纯文本响应（使用 `.content()`）之外，Spring AI 还让你可以使用 `.entity()` 方法，轻松地将 LLM 响应直接映射为 Java 对象。

> [!quote]- 英文原文
> Along with the plain text response (using `.content()`), Spring AI makes it easy to directly map LLM responses to Java objects using the `.entity()` method.

```java
enum Sentiment {
    POSITIVE, NEUTRAL, NEGATIVE
}

Sentiment result = chatClient.prompt("...")
        .call()
        .entity(Sentiment.class);
```

当这一特性与指示模型返回结构化数据的系统提示词结合使用时，尤其强大。

> [!quote]- 英文原文
> This feature is particularly powerful when combined with system prompts that instruct the model to return structured data.

#### 特定于模型的选项（Model-Specific Options）

可移植的 `ChatOptions` 在不同 LLM 提供方之间提供了一致的接口，同时 Spring AI 也提供特定于模型的选项类，用于公开各提供方特有的功能与配置。借助这些模型专属选项，你可以充分利用每个 LLM 提供方的独特能力。

> [!quote]- 英文原文
> While the portable `ChatOptions` provides a consistent interface across different LLM providers, Spring AI also offers model-specific options classes that expose provider-specific features and configurations. These model-specific options allow you to leverage the unique capabilities of each LLM provider.

```java
// Using OpenAI-specific options
OpenAiChatOptions.Builder openAiOptions = OpenAiChatOptions.builder()
        .model("gpt-5.4-mini")
        .reasoningEffort("low")     // OpenAI-specific parameter
        .verbosity("low")           // OpenAI-specific parameter
        .responseFormat(ResponseFormat.builder().type(ResponseFormat.Type.JSON_OBJECT).build());  // OpenAI-specific JSON mode

String openAiResult = chatClient.prompt("...")
        .options(openAiOptions)
        .call()
        .content();

// Using Anthropic-specific options
AnthropicChatOptions.Builder anthropicOptions = AnthropicChatOptions.builder()
        .model("claude-sonnet-4-6")
        .maxTokens(4096)
        .thinkingEnabled(2048);     // Anthropic-specific thinking budget (at least 1024, below maxTokens)

String anthropicResult = chatClient.prompt("...")
        .options(anthropicOptions)
        .call()
        .content();
```

每个模型提供方都有自己的聊天选项实现（例如 `OpenAiChatOptions`、`AnthropicChatOptions`、`MistralAiChatOptions`），它们公开提供方特有的参数，同时仍实现公共接口。`ChatClient` 通过 `options(…)` 和 `defaultOptions(…)` 接受选项构建器，并为每个请求构建选项。这种方式让你可以灵活选择：需要跨提供方兼容性时使用可移植选项，需要访问特定提供方的独有功能时使用模型专属选项。

> [!quote]- 英文原文
> Each model provider has its own implementation of chat options (e.g., `OpenAiChatOptions`, `AnthropicChatOptions`, `MistralAiChatOptions`) that exposes provider-specific parameters while still implementing the common interface. `ChatClient` takes the options as a builder, through `options(…)` and `defaultOptions(…)`, and builds them for each request. This approach gives you the flexibility to use portable options for cross-provider compatibility or model-specific options when you need access to unique features of a particular provider.

请注意，使用模型专属选项后，你的代码就会与该提供方绑定，从而降低可移植性。这是在访问提供方特有的高级功能与保持应用独立于特定提供方之间做出的权衡。

> [!quote]- 英文原文
> Note that when using model-specific options, your code becomes tied to that specific provider, reducing portability. It’s a trade-off between accessing advanced provider-specific features versus maintaining provider independence in your application.

## 2. 提示工程技术（2. Prompt Engineering Techniques）

下面每一节都实现了该指南中的一种特定提示工程技术。结合“Prompt Engineering”指南与这些实现，你不仅能全面了解有哪些提示工程技术可用，还能掌握如何在生产级 Java 应用中有效地实现它们。

> [!quote]- 英文原文
> Each section below implements a specific prompt engineering technique from the guide. By following both the "Prompt Engineering" guide and these implementations, you’ll develop a thorough understanding of not just what prompt engineering techniques are available, but how to effectively implement them in production Java applications.

### 2.1 零样本提示（2.1 Zero-Shot Prompting）

零样本提示是要求 AI 在不提供任何示例的情况下执行任务。这种方法检验模型从头理解和执行指令的能力。大语言模型在庞大的文本语料上训练，因此无需明确示范，就能理解“翻译”“摘要”或“分类”等任务的含义。

> [!quote]- 英文原文
> Zero-shot prompting involves asking an AI to perform a task without providing any examples. This approach tests the model’s ability to understand and execute instructions from scratch. Large language models are trained on vast corpora of text, allowing them to understand what tasks like "translation," "summarization," or "classification" entail without explicit demonstrations.

零样本适合直截了当的任务——模型在训练中很可能见过类似示例，并且你希望尽量缩短提示词长度。不过，性能可能因任务复杂程度以及指令表述的清晰程度而有所不同。

> [!quote]- 英文原文
> Zero-shot is ideal for straightforward tasks where the model likely has seen similar examples during training, and when you want to minimize prompt length. However, performance may vary depending on task complexity and how well the instructions are formulated.

```java
// Implementation of Section 2.1: General prompting / zero shot (page 15)
public void pt_zero_shot(ChatClient chatClient) {
    enum Sentiment {
        POSITIVE, NEUTRAL, NEGATIVE
    }

    Sentiment reviewSentiment = chatClient.prompt("""
            Classify movie reviews as POSITIVE, NEUTRAL or NEGATIVE.
            Review: "Her" is a disturbing study revealing the direction
            humanity is headed if AI is allowed to keep evolving,
            unchecked. I wish there were more movies like this masterpiece.
            Sentiment:
            """)
            .options(ChatOptions.builder()
                    .model("claude-sonnet-4-6")
                    .maxTokens(5))
            .call()
            .entity(Sentiment.class);

    System.out.println("Output: " + reviewSentiment);
}
```

这个示例展示了如何在不提供示例的情况下对影评进行情感分类。注意这里直接使用 `.entity(Sentiment.class)` 映射到 Java 枚举。对于支持温度调节的模型，诸如 `0.1` 这样的低温度会让分类结果更加确定。

> [!quote]- 英文原文
> This example shows how to classify a movie review sentiment without providing examples. Note the direct `.entity(Sentiment.class)` mapping to a Java enum. With a model that supports it, a low temperature, such as `0.1`, makes the classification more deterministic.

**参考文献：** Brown, T. B. 等（2020）。《语言模型是少样本学习器》。arXiv:2005.14165。[https://arxiv.org/abs/2005.14165](https://arxiv.org/abs/2005.14165)

> [!quote]- 英文原文
> **Reference:** Brown, T. B., et al. (2020). "Language Models are Few-Shot Learners." arXiv:2005.14165. [https://arxiv.org/abs/2005.14165](https://arxiv.org/abs/2005.14165)

### 2.2 单样本与少样本提示（2.2 One-Shot & Few-Shot Prompting）

少样本提示会向模型提供一个或多个示例，以帮助引导其响应，这对需要特定输出格式的任务特别有用。通过向模型展示期望的输入-输出对示例，模型可以学到其中的模式，并将其应用到新的输入上，而无需显式更新参数。

> [!quote]- 英文原文
> Few-shot prompting provides the model with one or more examples to help guide its responses, particularly useful for tasks requiring specific output formats. By showing the model examples of desired input-output pairs, it can learn the pattern and apply it to new inputs without explicit parameter updates.

单样本只提供一个示例，在示例获取成本较高或模式相对简单时非常有用。少样本则使用多个示例（通常为 3–5 个），帮助模型更好地理解更复杂任务中的模式，或展示正确答案的不同变体。

> [!quote]- 英文原文
> One-shot provides a single example, which is useful when examples are costly or when the pattern is relatively simple. Few-shot uses multiple examples (typically 3-5) to help the model better understand patterns in more complex tasks or to illustrate different variations of correct outputs.

````java
// Implementation of Section 2.2: One-shot & few-shot (page 16)
public void pt_one_shot_few_shots(ChatClient chatClient) {
    String pizzaOrder = chatClient.prompt("""
            Parse a customer's pizza order into valid JSON

            EXAMPLE 1:
            I want a small pizza with cheese, tomato sauce, and pepperoni.
            JSON Response:
            ```
            {
                "size": "small",
                "type": "normal",
                "ingredients": ["cheese", "tomato sauce", "pepperoni"]
            }
            ```

            EXAMPLE 2:
            Can I get a large pizza with tomato sauce, basil and mozzarella.
            JSON Response:
            ```
            {
                "size": "large",
                "type": "normal",
                "ingredients": ["tomato sauce", "basil", "mozzarella"]
            }
            ```

            Now, I would like a large pizza, with the first half cheese and mozzarella.
            And the other tomato sauce, ham and pineapple.
            """)
            .options(ChatOptions.builder()
                    .model("claude-sonnet-4-6")
                    .maxTokens(250))
            .call()
            .content();
}
````

少样本提示对于需要特定格式、需要处理边界情况，或者在没有示例时任务定义可能有歧义的任务尤其有效。示例的质量与多样性会显著影响性能。

> [!quote]- 英文原文
> Few-shot prompting is especially effective for tasks requiring specific formatting, handling edge cases, or when the task definition might be ambiguous without examples. The quality and diversity of the examples significantly impact performance.

**参考文献：** Brown, T. B. 等（2020）。《语言模型是少样本学习器》。arXiv:2005.14165。[https://arxiv.org/abs/2005.14165](https://arxiv.org/abs/2005.14165)

> [!quote]- 英文原文
> **Reference:** Brown, T. B., et al. (2020). "Language Models are Few-Shot Learners." arXiv:2005.14165. [https://arxiv.org/abs/2005.14165](https://arxiv.org/abs/2005.14165)

### 2.3 系统提示、上下文提示与角色提示（2.3 System, contextual and role prompting）

#### 系统提示（System Prompting）

系统提示为语言模型设定总体背景与目标，界定模型应当做什么的“大局”。它独立于具体的用户查询，为模型响应建立行为框架、约束条件和高层目标。

> [!quote]- 英文原文
> System prompting sets the overall context and purpose for the language model, defining the "big picture" of what the model should be doing. It establishes the behavioral framework, constraints, and high-level objectives for the model’s responses, separate from the specific user queries.

系统提示词在整个对话过程中充当持久的“使命宣言”，让你可以设置输出格式、语气、伦理边界或角色定义等全局参数。与聚焦具体任务的用户提示词不同，系统提示词为如何解读所有用户提示词定下框架。

> [!quote]- 英文原文
> System prompts act as a persistent "mission statement" throughout the conversation, allowing you to set global parameters like output format, tone, ethical boundaries, or role definitions. Unlike user prompts which focus on specific tasks, system prompts frame how all user prompts should be interpreted.

```java
// Implementation of Section 2.3.1: System prompting
public void pt_system_prompting_1(ChatClient chatClient) {
    String movieReview = chatClient
            .prompt()
            .system("Classify movie reviews as positive, neutral or negative. Only return the label in uppercase.")
            .user("""
                    Review: "Her" is a disturbing study revealing the direction
                    humanity is headed if AI is allowed to keep evolving,
                    unchecked. It's so disturbing I couldn't watch it.

                    Sentiment:
                    """)
            .options(ChatOptions.builder()
                    .model("claude-sonnet-4-6")
                    .maxTokens(5))
            .call()
            .content();
}
```

系统提示与 Spring AI 的实体映射能力结合使用时尤其强大：

> [!quote]- 英文原文
> System prompting is particularly powerful when combined with Spring AI’s entity mapping capabilities:

```java
// Implementation of Section 2.3.1: System prompting with JSON output
record MovieReviews(Movie[] movie_reviews) {
    enum Sentiment {
        POSITIVE, NEUTRAL, NEGATIVE
    }

    record Movie(Sentiment sentiment, String name) {
    }
}

MovieReviews movieReviews = chatClient
        .prompt()
        .system("""
                Classify movie reviews as positive, neutral or negative. Return
                valid JSON.
                """)
        .user("""
                Review: "Her" is a disturbing study revealing the direction
                humanity is headed if AI is allowed to keep evolving,
                unchecked. It's so disturbing I couldn't watch it.

                JSON Response:
                """)
        .call()
        .entity(MovieReviews.class);
```

系统提示词对于多轮对话尤其有价值：它能确保跨多个查询的行为一致，也能为所有响应建立 JSON 输出之类应统一适用的格式约束。

> [!quote]- 英文原文
> System prompts are especially valuable for multi-turn conversations, ensuring consistent behavior across multiple queries, and for establishing format constraints like JSON output that should apply to all responses.

**参考文献：** OpenAI（2022）。《系统消息》。[https://platform.openai.com/docs/guides/chat/introduction](https://platform.openai.com/docs/guides/chat/introduction)

> [!quote]- 英文原文
> **Reference:** OpenAI. (2022). "System Message." [https://platform.openai.com/docs/guides/chat/introduction](https://platform.openai.com/docs/guides/chat/introduction)

#### 角色提示（Role Prompting）

角色提示指示模型采用特定角色或人设，这会影响它生成内容的方式。通过为模型指定某种身份、专业知识或视角，你可以影响其响应的风格、语气、深度和表述框架。

> [!quote]- 英文原文
> Role prompting instructs the model to adopt a specific role or persona, which affects how it generates content. By assigning a particular identity, expertise, or perspective to the model, you can influence the style, tone, depth, and framing of its responses.

角色提示利用了模型模拟不同专业领域和沟通风格的能力。常见的角色包括专家（例如“你是一位经验丰富的数据科学家”）、专业人士（例如“扮演一名导游”），以及风格化人物（例如“像莎士比亚那样解释”）。

> [!quote]- 英文原文
> Role prompting leverages the model’s ability to simulate different expertise domains and communication styles. Common roles include expert (e.g., "You are an experienced data scientist"), professional (e.g., "Act as a travel guide"), or stylistic character (e.g., "Explain like you’re Shakespeare").

```java
// Implementation of Section 2.3.2: Role prompting
public void pt_role_prompting_1(ChatClient chatClient) {
    String travelSuggestions = chatClient
            .prompt()
            .system("""
                    I want you to act as a travel guide. I will write to you
                    about my location and you will suggest 3 places to visit near
                    me. In some cases, I will also give you the type of places I
                    will visit.
                    """)
            .user("""
                    My suggestion: "I am in Amsterdam and I want to visit only museums."
                    Travel Suggestions:
                    """)
            .call()
            .content();
}
```

角色提示还可以配合风格指令加以增强：

> [!quote]- 英文原文
> Role prompting can be enhanced with style instructions:

```java
// Implementation of Section 2.3.2: Role prompting with style instructions
public void pt_role_prompting_2(ChatClient chatClient) {
    String humorousTravelSuggestions = chatClient
            .prompt()
            .system("""
                    I want you to act as a travel guide. I will write to you about
                    my location and you will suggest 3 places to visit near me in
                    a humorous style.
                    """)
            .user("""
                    My suggestion: "I am in Amsterdam and I want to visit only museums."
                    Travel Suggestions:
                    """)
            .call()
            .content();
}
```

这一技术对于传授专业知识、在响应中保持一致的语调，以及创建更具吸引力、更个性化的用户交互特别有效。

> [!quote]- 英文原文
> This technique is particularly effective for specialized domain knowledge, achieving a consistent tone across responses, and creating more engaging, personalized interactions with users.

**参考文献：** Shanahan, M. 等（2023）。《大语言模型中的角色扮演》。arXiv:2305.16367。[https://arxiv.org/abs/2305.16367](https://arxiv.org/abs/2305.16367)

> [!quote]- 英文原文
> **Reference:** Shanahan, M., et al. (2023). "Role-Play with Large Language Models." arXiv:2305.16367. [https://arxiv.org/abs/2305.16367](https://arxiv.org/abs/2305.16367)

#### 上下文提示（Contextual Prompting）

上下文提示通过传入上下文参数，为模型提供额外的背景信息。这项技术丰富了模型对具体情境的理解，使其能够给出更相关、更有针对性的响应，同时不会让主要指令变得杂乱。

> [!quote]- 英文原文
> Contextual prompting provides additional background information to the model by passing context parameters. This technique enriches the model’s understanding of the specific situation, enabling more relevant and tailored responses without cluttering the main instruction.

通过提供上下文信息，你帮助模型理解与当前查询相关的具体领域、受众、约束条件或背景事实。这会带来更准确、更切题且表述得当的响应。

> [!quote]- 英文原文
> By supplying contextual information, you help the model understand the specific domain, audience, constraints, or background facts relevant to the current query. This leads to more accurate, relevant, and appropriately framed responses.

```java
// Implementation of Section 2.3.3: Contextual prompting
public void pt_contextual_prompting(ChatClient chatClient) {
    String articleSuggestions = chatClient
            .prompt()
            .user(u -> u.text("""
                    Suggest 3 topics to write an article about with a few lines of
                    description of what this article should contain.

                    Context: {context}
                    """)
                    .param("context", "You are writing for a blog about retro 80's arcade video games."))
            .call()
            .content();
}
```

Spring AI 通过 `param()` 方法注入上下文变量，让上下文提示变得简洁。当模型需要特定领域知识、需要针对特定受众或场景调整响应，或需要确保响应符合特定约束或要求时，这项技术尤其有价值。

> [!quote]- 英文原文
> Spring AI makes contextual prompting clean with the param() method to inject context variables. This technique is particularly valuable when the model needs specific domain knowledge, when adapting responses to particular audiences or scenarios, and for ensuring responses are aligned with particular constraints or requirements.

**参考文献：** Liu, P. 等（2021）。《什么才是 GPT-3 的良好上下文示例？》。arXiv:2101.06804。[https://arxiv.org/abs/2101.06804](https://arxiv.org/abs/2101.06804)

> [!quote]- 英文原文
> **Reference:** Liu, P., et al. (2021). "What Makes Good In-Context Examples for GPT-3?" arXiv:2101.06804. [https://arxiv.org/abs/2101.06804](https://arxiv.org/abs/2101.06804)

### 2.4 退一步提示（2.4 Step-Back Prompting）

退一步提示先获取背景知识，从而把复杂请求拆解为更简单的步骤。这项技术鼓励模型先从眼前的问题“退一步”，考虑与问题相关的更广泛背景、基本原理或一般知识，然后再回答具体查询。

> [!quote]- 英文原文
> Step-back prompting breaks complex requests into simpler steps by first acquiring background knowledge. This technique encourages the model to first "step back" from the immediate question to consider the broader context, fundamental principles, or general knowledge relevant to the problem before addressing the specific query.

通过把复杂问题拆解为更易处理的组成部分并先建立基础知识，模型能够对困难问题给出更准确的回答。

> [!quote]- 英文原文
> By decomposing complex problems into more manageable components and establishing foundational knowledge first, the model can provide more accurate responses to difficult questions.

```java
// Implementation of Section 2.4: Step-back prompting
public void pt_step_back_prompting(ChatClient.Builder chatClientBuilder) {
    // Set common options for the chat client
    var chatClient = chatClientBuilder
            .defaultOptions(ChatOptions.builder()
                    .model("claude-sonnet-4-6")
                    .maxTokens(1024))
            .build();

    // First get high-level concepts
    String stepBack = chatClient
            .prompt("""
                    Based on popular first-person shooter action games, what are
                    5 fictional key settings that contribute to a challenging and
                    engaging level storyline in a first-person shooter video game?
                    """)
            .call()
            .content();

    // Then use those concepts in the main task
    String story = chatClient
            .prompt()
            .user(u -> u.text("""
                    Write a one paragraph storyline for a new level of a first-
                    person shooter video game that is challenging and engaging.

                    Context: {step-back}
                    """)
                    .param("step-back", stepBack))
            .call()
            .content();
}
```

对于复杂推理任务、需要专业领域知识的问题，以及当你希望得到更全面、更缜密的回答而非立即给出答案时，退一步提示尤其有效。

> [!quote]- 英文原文
> Step-back prompting is particularly effective for complex reasoning tasks, problems requiring specialized domain knowledge, and when you want more comprehensive and thoughtful responses rather than immediate answers.

**参考文献：** Zheng, Z. 等（2023）。《退一步：通过抽象激发大型语言模型的推理能力》。arXiv:2310.06117。[https://arxiv.org/abs/2310.06117](https://arxiv.org/abs/2310.06117)

> [!quote]- 英文原文
> **Reference:** Zheng, Z., et al. (2023). "Take a Step Back: Evoking Reasoning via Abstraction in Large Language Models." arXiv:2310.06117. [https://arxiv.org/abs/2310.06117](https://arxiv.org/abs/2310.06117)

### 2.5 思维链（2.5 Chain of Thought (CoT)）

思维链提示鼓励模型逐步推理问题，这能提高复杂推理任务的准确性。通过明确要求模型展示其思考过程，或按逻辑步骤思考问题，你可以显著提升需要多步推理的任务上的表现。

> [!quote]- 英文原文
> Chain of Thought prompting encourages the model to reason step-by-step through a problem, which improves accuracy for complex reasoning tasks. By explicitly asking the model to show its work or think through a problem in logical steps, you can dramatically improve performance on tasks requiring multi-step reasoning.

CoT 的工作原理是鼓励模型在给出最终答案之前先生成中间的推理步骤，这与人类解决复杂问题的方式类似。这使模型的思考过程变得明确，并帮助它得出更准确的结论。

> [!quote]- 英文原文
> CoT works by encouraging the model to generate intermediate reasoning steps before producing a final answer, similar to how humans solve complex problems. This makes the model’s thinking process explicit and helps it arrive at more accurate conclusions.

```java
// Implementation of Section 2.5: Chain of Thought (CoT) - Zero-shot approach
public void pt_chain_of_thought_zero_shot(ChatClient chatClient) {
    String output = chatClient
            .prompt("""
                    When I was 3 years old, my partner was 3 times my age. Now,
                    I am 20 years old. How old is my partner?

                    Let's think step by step.
                    """)
            .call()
            .content();
}

// Implementation of Section 2.5: Chain of Thought (CoT) - Few-shot approach
public void pt_chain_of_thought_singleshot_fewshots(ChatClient chatClient) {
    String output = chatClient
            .prompt("""
                    Q: When my brother was 2 years old, I was double his age. Now
                    I am 40 years old. How old is my brother? Let's think step
                    by step.
                    A: When my brother was 2 years, I was 2 * 2 = 4 years old.
                    That's an age difference of 2 years and I am older. Now I am 40
                    years old, so my brother is 40 - 2 = 38 years old. The answer
                    is 38.
                    Q: When I was 3 years old, my partner was 3 times my age. Now,
                    I am 20 years old. How old is my partner? Let's think step
                    by step.
                    A:
                    """)
            .call()
            .content();
}
```

关键短语“Let’s think step by step”（让我们一步步思考）会促使模型展示其推理过程。CoT 对于数学问题、逻辑推理任务以及任何需要多步推理的问题都特别有价值。它通过让中间推理显式化来帮助减少错误。

> [!quote]- 英文原文
> The key phrase "Let’s think step by step" triggers the model to show its reasoning process. CoT is especially valuable for mathematical problems, logical reasoning tasks, and any question requiring multi-step reasoning. It helps reduce errors by making intermediate reasoning explicit.

**参考文献：** Wei, J. 等（2022）。《思维链提示激发大型语言模型的推理能力》。arXiv:2201.11903。[https://arxiv.org/abs/2201.11903](https://arxiv.org/abs/2201.11903)

> [!quote]- 英文原文
> **Reference:** Wei, J., et al. (2022). "Chain-of-Thought Prompting Elicits Reasoning in Large Language Models." arXiv:2201.11903. [https://arxiv.org/abs/2201.11903](https://arxiv.org/abs/2201.11903)

### 2.6 自洽性（2.6 Self-Consistency）

自洽性方法会让模型多次运行，并聚合结果以获得更可靠的答案。这项技术针对同一问题采样多条不同的推理路径，再通过多数投票选出最一致的答案，从而应对 LLM 输出的可变性。

> [!quote]- 英文原文
> Self-consistency involves running the model multiple times and aggregating results for more reliable answers. This technique addresses the variability in LLM outputs by sampling diverse reasoning paths for the same problem and selecting the most consistent answer through majority voting.

通过使用不同的温度或采样设置生成多条推理路径，再聚合最终答案，自洽性提高了复杂推理任务的准确性。它实质上是一种针对 LLM 输出的集成方法。

> [!quote]- 英文原文
> By generating multiple reasoning paths with different temperature or sampling settings, then aggregating the final answers, self-consistency improves accuracy on complex reasoning tasks. It’s essentially an ensemble method for LLM outputs.

```java
// Implementation of Section 2.6: Self-consistency
public void pt_self_consistency(ChatClient chatClient) {
    String email = """
            Hi,
            I have seen you use Wordpress for your website. A great open
            source content management system. I have used it in the past
            too. It comes with lots of great user plugins. And it's pretty
            easy to set up.
            I did notice a bug in the contact form, which happens when
            you select the name field. See the attached screenshot of me
            entering text in the name field. Notice the JavaScript alert
            box that I inv0k3d.
            But for the rest it's a great website. I enjoy reading it. Feel
            free to leave the bug in the website, because it gives me more
            interesting things to read.
            Cheers,
            Harry the Hacker.
            """;

    record EmailClassification(Classification classification, String reasoning) {
        enum Classification {
            IMPORTANT, NOT_IMPORTANT
        }
    }

    int importantCount = 0;
    int notImportantCount = 0;

    // Run the model 5 times with the same input
    for (int i = 0; i < 5; i++) {
        EmailClassification output = chatClient
                .prompt()
                .user(u -> u.text("""
                        Email: {email}
                        Classify the above email as IMPORTANT or NOT IMPORTANT. Let's
                        think step by step and explain why.
                        """)
                        .param("email", email))
                .options(ChatOptions.builder()
                        .temperature(1.0))  // Higher temperature for more variation
                .call()
                .entity(EmailClassification.class);

        // Count results
        if (output.classification() == EmailClassification.Classification.IMPORTANT) {
            importantCount++;
        } else {
            notImportantCount++;
        }
    }

    // Determine the final classification by majority vote
    String finalClassification = importantCount > notImportantCount ?
            "IMPORTANT" : "NOT IMPORTANT";
}
```

自洽性对于高风险决策、复杂推理任务，以及当你需要比单次响应更有把握的答案时尤其有价值。其代价是由于多次 API 调用而增加的计算成本与延迟。

> [!quote]- 英文原文
> Self-consistency is particularly valuable for high-stakes decisions, complex reasoning tasks, and when you need more confident answers than a single response can provide. The trade-off is increased computational cost and latency due to multiple API calls.

**参考文献：** Wang, X. 等（2022）。《自洽性改进语言模型中的思维链推理》。arXiv:2203.11171。[https://arxiv.org/abs/2203.11171](https://arxiv.org/abs/2203.11171)

> [!quote]- 英文原文
> **Reference:** Wang, X., et al. (2022). "Self-Consistency Improves Chain of Thought Reasoning in Language Models." arXiv:2203.11171. [https://arxiv.org/abs/2203.11171](https://arxiv.org/abs/2203.11171)

### 2.7 思维树（2.7 Tree of Thoughts (ToT)）

思维树（ToT）是一种高级推理框架，它通过同时探索多条推理路径来扩展思维链。它把问题求解视为一个搜索过程：模型生成不同的中间步骤，评估它们的潜力，并探索最有希望的路径。

> [!quote]- 英文原文
> Tree of Thoughts (ToT) is an advanced reasoning framework that extends Chain of Thought by exploring multiple reasoning paths simultaneously. It treats problem-solving as a search process where the model generates different intermediate steps, evaluates their promise, and explores the most promising paths.

对于存在多种可能解法的复杂问题，或者需要在找到最优路径之前探索各种备选方案的问题，这项技术尤其强大。

> [!quote]- 英文原文
> This technique is particularly powerful for complex problems with multiple possible approaches or when the solution requires exploring various alternatives before finding the optimal path.

> [!note] 说明
> 原始的“Prompt Engineering”指南没有提供 ToT 的实现示例，这可能是因为它较为复杂。下面是一个简化示例，用于演示其核心概念。

> [!quote]- 英文原文
> The original "Prompt Engineering" guide doesn’t provide implementation examples for ToT, likely due to its complexity. Below is a simplified example that demonstrates the core concept.

游戏求解的 ToT 示例：

> [!quote]- 英文原文
> Game Solving ToT Example:

```java
// Implementation of Section 2.7: Tree of Thoughts (ToT) - Game solving example
public void pt_tree_of_thoughts_game(ChatClient chatClient) {
    // Step 1: Generate multiple initial moves
    String initialMoves = chatClient
            .prompt("""
                    You are playing a game of chess. The board is in the starting position.
                    Generate 3 different possible opening moves. For each move:
                    1. Describe the move in algebraic notation
                    2. Explain the strategic thinking behind this move
                    3. Rate the move's strength from 1-10
                    """)
            .options(ChatOptions.builder()
                    .temperature(0.7))
            .call()
            .content();

    // Step 2: Evaluate and select the most promising move
    String bestMove = chatClient
            .prompt()
            .user(u -> u.text("""
                    Analyze these opening moves and select the strongest one:
                    {moves}

                    Explain your reasoning step by step, considering:
                    1. Position control
                    2. Development potential
                    3. Long-term strategic advantage

                    Then select the single best move.
                    """).param("moves", initialMoves))
            .call()
            .content();

    // Step 3: Explore future game states from the best move
    String gameProjection = chatClient
            .prompt()
            .user(u -> u.text("""
                    Based on this selected opening move:
                    {best_move}

                    Project the next 3 moves for both players. For each potential branch:
                    1. Describe the move and counter-move
                    2. Evaluate the resulting position
                    3. Identify the most promising continuation

                    Finally, determine the most advantageous sequence of moves.
                    """).param("best_move", bestMove))
            .call()
            .content();
}
```

**参考文献：** Yao, S. 等（2023）。《思维树：用大型语言模型进行深思熟虑的问题求解》。arXiv:2305.10601。[https://arxiv.org/abs/2305.10601](https://arxiv.org/abs/2305.10601)

> [!quote]- 英文原文
> **Reference:** Yao, S., et al. (2023). "Tree of Thoughts: Deliberate Problem Solving with Large Language Models." arXiv:2305.10601. [https://arxiv.org/abs/2305.10601](https://arxiv.org/abs/2305.10601)

### 2.8 自动提示工程（2.8 Automatic Prompt Engineering）

自动提示工程使用 AI 来生成并评估备选提示词。这项元技术利用语言模型自身来创建、改进和基准测试不同的提示词变体，从而为特定任务找到最优的表述。

> [!quote]- 英文原文
> Automatic Prompt Engineering uses the AI to generate and evaluate alternative prompts. This meta-technique leverages the language model itself to create, refine, and benchmark different prompt variations to find optimal formulations for specific tasks.

通过系统地生成和评估提示词变体，APE 能够找到比手工设计更有效的提示词，对于复杂任务尤其如此。这是一种用 AI 改进自身表现的方法。

> [!quote]- 英文原文
> By systematically generating and evaluating prompt variations, APE can find more effective prompts than manual engineering, especially for complex tasks. It’s a way of using AI to improve its own performance.

```java
// Implementation of Section 2.8: Automatic Prompt Engineering
public void pt_automatic_prompt_engineering(ChatClient chatClient) {
    // Generate variants of the same request
    String orderVariants = chatClient
            .prompt("""
                    We have a band merchandise t-shirt webshop, and to train a
                    chatbot we need various ways to order: "One Metallica t-shirt
                    size S". Generate 10 variants, with the same semantics but keep
                    the same meaning.
                    """)
            .options(ChatOptions.builder()
                    .temperature(1.0))  // High temperature for creativity
            .call()
            .content();

    // Evaluate and select the best variant
    String output = chatClient
            .prompt()
            .user(u -> u.text("""
                    Please perform BLEU (Bilingual Evaluation Understudy) evaluation on the following variants:
                    ----
                    {variants}
                    ----

                    Select the instruction candidate with the highest evaluation score.
                    """).param("variants", orderVariants))
            .call()
            .content();
}
```

APE 对于为生产系统优化提示词、应对手工提示工程已触及极限的挑战性任务，以及大规模、系统地提升提示词质量，都特别有价值。

> [!quote]- 英文原文
> APE is particularly valuable for optimizing prompts for production systems, addressing challenging tasks where manual prompt engineering has reached its limits, and for systematically improving prompt quality at scale.

**参考文献：** Zhou, Y. 等（2022）。《大型语言模型是达到人类水平的提示工程师》。arXiv:2211.01910。[https://arxiv.org/abs/2211.01910](https://arxiv.org/abs/2211.01910)

> [!quote]- 英文原文
> **Reference:** Zhou, Y., et al. (2022). "Large Language Models Are Human-Level Prompt Engineers." arXiv:2211.01910. [https://arxiv.org/abs/2211.01910](https://arxiv.org/abs/2211.01910)

### 2.9 代码提示（2.9 Code Prompting）

代码提示是指面向代码相关任务的专门技术。这些技术利用 LLM 理解和生成编程语言的能力，使其能够编写新代码、解释现有代码、调试问题，并在不同语言之间进行转换。

> [!quote]- 英文原文
> Code prompting refers to specialized techniques for code-related tasks. These techniques leverage LLMs' ability to understand and generate programming languages, enabling them to write new code, explain existing code, debug issues, and translate between languages.

有效的代码提示通常需要清晰的规格说明、恰当的上下文（库、框架、风格指南），有时还需要类似代码的示例。温度设置往往较低（0.1–0.3），以获得更确定的输出。

> [!quote]- 英文原文
> Effective code prompting typically involves clear specifications, appropriate context (libraries, frameworks, style guidelines), and sometimes examples of similar code. Temperature settings tend to be lower (0.1-0.3) for more deterministic outputs.

````java
// Implementation of Section 2.9.1: Prompts for writing code
public void pt_code_prompting_writing_code(ChatClient chatClient) {
    String bashScript = chatClient
            .prompt("""
                    Write a code snippet in Bash, which asks for a folder name.
                    Then it takes the contents of the folder and renames all the
                    files inside by prepending the name draft to the file name.
                    """)
            .options(ChatOptions.builder()
                    .temperature(0.1))  // Low temperature for deterministic code
            .call()
            .content();
}

// Implementation of Section 2.9.2: Prompts for explaining code
public void pt_code_prompting_explaining_code(ChatClient chatClient) {
    String code = """
            #!/bin/bash
            echo "Enter the folder name: "
            read folder_name
            if [ ! -d "$folder_name" ]; then
            echo "Folder does not exist."
            exit 1
            fi
            files=( "$folder_name"/* )
            for file in "${files[@]}"; do
            new_file_name="draft_$(basename "$file")"
            mv "$file" "$new_file_name"
            done
            echo "Files renamed successfully."
            """;

    String explanation = chatClient
            .prompt()
            .user(u -> u.text("""
                    Explain to me the below Bash code:
                    ```
                    {code}
                    ```
                    """).param("code", code))
            .call()
            .content();
}

// Implementation of Section 2.9.3: Prompts for translating code
public void pt_code_prompting_translating_code(ChatClient chatClient) {
    String bashCode = """
            #!/bin/bash
            echo "Enter the folder name: "
            read folder_name
            if [ ! -d "$folder_name" ]; then
            echo "Folder does not exist."
            exit 1
            fi
            files=( "$folder_name"/* )
            for file in "${files[@]}"; do
            new_file_name="draft_$(basename "$file")"
            mv "$file" "$new_file_name"
            done
            echo "Files renamed successfully."
            """;

    String pythonCode = chatClient
            .prompt()
            .user(u -> u.text("""
                    Translate the below Bash code to a Python snippet:
                    {code}
                    """).param("code", bashCode))
            .call()
            .content();
}
````

代码提示对于自动化代码文档、原型设计、学习编程概念以及在编程语言之间转换特别有价值。将其与少样本提示或思维链等技术结合，还能进一步提升效果。

> [!quote]- 英文原文
> Code prompting is especially valuable for automated code documentation, prototyping, learning programming concepts, and translating between programming languages. The effectiveness can be further enhanced by combining it with techniques like few-shot prompting or chain-of-thought.

**参考文献：** Chen, M. 等（2021）。《评估在代码上训练的大型语言模型》。arXiv:2107.03374。[https://arxiv.org/abs/2107.03374](https://arxiv.org/abs/2107.03374)

> [!quote]- 英文原文
> **Reference:** Chen, M., et al. (2021). "Evaluating Large Language Models Trained on Code." arXiv:2107.03374. [https://arxiv.org/abs/2107.03374](https://arxiv.org/abs/2107.03374)

## 结论（Conclusion）

Spring AI 提供了优雅的 Java API，可用于实现所有主流的提示工程技术。通过将这些技术与 Spring 强大的实体映射和流畅 API 相结合，开发者可以用简洁、可维护的代码构建精密的 AI 驱动应用。

> [!quote]- 英文原文
> Spring AI provides an elegant Java API for implementing all major prompt engineering techniques. By combining these techniques with Spring’s powerful entity mapping and fluent API, developers can build sophisticated AI-powered applications with clean, maintainable code.

最有效的方法往往是组合多种技术——例如，将系统提示词与少样本示例结合使用，或将思维链与角色提示结合使用。Spring AI 灵活的 API 让这些组合易于实现。

> [!quote]- 英文原文
> The most effective approach often involves combining multiple techniques - for example, using system prompts with few-shot examples, or chain-of-thought with role prompting. Spring AI’s flexible API makes these combinations straightforward to implement.

对于生产应用，请记住：

1. 使用不同参数（temperature、top-k、top-p）测试提示词

2. 在关键决策中考虑使用自洽性

3. 利用 Spring AI 的实体映射获得类型安全的响应

4. 使用上下文提示提供特定于应用的知识

> [!quote]- 英文原文
> For production applications, remember to:
>
> 1. Test prompts with different parameters (temperature, top-k, top-p)
>
> 2. Consider using self-consistency for critical decision-making
>
> 3. Leverage Spring AI’s entity mapping for type-safe responses
>
> 4. Use contextual prompting to provide application-specific knowledge

借助这些技术以及 Spring AI 强大的抽象，你可以创建稳健的 AI 驱动应用，持续交付高质量的结果。

> [!quote]- 英文原文
> With these techniques and Spring AI’s powerful abstractions, you can create robust AI-powered applications that deliver consistent, high-quality results.

## 参考文献（References）

1. Brown, T. B. 等（2020）。《语言模型是少样本学习器》。arXiv:2005.14165。

2. Wei, J. 等（2022）。《思维链提示激发大型语言模型的推理能力》。arXiv:2201.11903。

3. Wang, X. 等（2022）。《自洽性改进语言模型中的思维链推理》。arXiv:2203.11171。

4. Yao, S. 等（2023）。《思维树：用大型语言模型进行深思熟虑的问题求解》。arXiv:2305.10601。

5. Zhou, Y. 等（2022）。《大型语言模型是达到人类水平的提示工程师》。arXiv:2211.01910。

6. Zheng, Z. 等（2023）。《退一步：通过抽象激发大型语言模型的推理能力》。arXiv:2310.06117。

7. Liu, P. 等（2021）。《什么才是 GPT-3 的良好上下文示例？》。arXiv:2101.06804。

8. Shanahan, M. 等（2023）。《大型语言模型中的角色扮演》。arXiv:2305.16367。

9. Chen, M. 等（2021）。《评估在代码上训练的大型语言模型》。arXiv:2107.03374。

10. [[What is Spring AI|Spring AI 文档]]

11. [[ChatClient|ChatClient API 参考]]

12. [Google 的提示工程指南](https://www.kaggle.com/whitepaper-prompt-engineering)

> [!quote]- 英文原文
> 1. Brown, T. B., et al. (2020). "Language Models are Few-Shot Learners." arXiv:2005.14165.
>
> 2. Wei, J., et al. (2022). "Chain-of-Thought Prompting Elicits Reasoning in Large Language Models." arXiv:2201.11903.
>
> 3. Wang, X., et al. (2022). "Self-Consistency Improves Chain of Thought Reasoning in Language Models." arXiv:2203.11171.
>
> 4. Yao, S., et al. (2023). "Tree of Thoughts: Deliberate Problem Solving with Large Language Models." arXiv:2305.10601.
>
> 5. Zhou, Y., et al. (2022). "Large Language Models Are Human-Level Prompt Engineers." arXiv:2211.01910.
>
> 6. Zheng, Z., et al. (2023). "Take a Step Back: Evoking Reasoning via Abstraction in Large Language Models." arXiv:2310.06117.
>
> 7. Liu, P., et al. (2021). "What Makes Good In-Context Examples for GPT-3?" arXiv:2101.06804.
>
> 8. Shanahan, M., et al. (2023). "Role-Play with Large Language Models." arXiv:2305.16367.
>
> 9. Chen, M., et al. (2021). "Evaluating Large Language Models Trained on Code." arXiv:2107.03374.
>
> 10. [[What is Spring AI|Spring AI Documentation]]
>
> 11. [[ChatClient|ChatClient API Reference]]
>
> 12. [Google’s Prompt Engineering Guide](https://www.kaggle.com/whitepaper-prompt-engineering)

**来源**：[Prompt Engineering Patterns](https://docs.spring.io/spring-ai/reference/prompts/patterns.html) · Spring AI 2.1.1 · 译于 2026-12-20
