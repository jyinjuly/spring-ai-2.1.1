---
title: 聊天模型 API
source: https://docs.spring.io/spring-ai/reference/models/chat.html
source_title: Chat Model API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 聊天模型 API（Chat Model API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

聊天模型 API 让开发者能够将 AI 驱动的聊天补全能力集成到自己的应用中。它利用预训练的语言模型（例如 GPT，即 Generative Pre-trained Transformer，生成式预训练 Transformer），针对用户的自然语言输入生成类似人类的响应。

> [!quote]- 英文原文
> The Chat Model API offers developers the ability to integrate AI-powered chat completion capabilities into their applications. It leverages pre-trained language models, such as GPT (Generative Pre-trained Transformer), to generate human-like responses to user inputs in natural language.

该 API 的典型工作方式是把提示词或部分对话发送给 AI 模型，模型随后基于其训练数据以及对自然语言模式的理解，生成补全内容或对话的延续内容。完成的响应会返回给应用，由应用呈现给用户或用于进一步处理。

> [!quote]- 英文原文
> The API typically works by sending a prompt or partial conversation to the AI model, which then generates a completion or continuation of the conversation based on its training data and understanding of natural language patterns. The completed response is then returned to the application, which can present it to the user or use it for further processing.

`Spring AI Chat Model API` 旨在成为与各种 [[AI Concepts#模型（Models）|AI 模型]]交互的简单且可移植的接口，使开发者只需对代码做极少改动，就能在不同模型之间切换。这种设计与 Spring 的模块化和可互换性理念相契合。

> [!quote]- 英文原文
> The `Spring AI Chat Model API` is designed to be a simple and portable interface for interacting with various [[AI Concepts#模型（Models）|AI Models]], allowing developers to switch between different models with minimal code changes. This design aligns with Spring’s philosophy of modularity and interchangeability.

此外，在 `Prompt`（用于封装输入）和 `ChatResponse`（用于处理输出）等配套类的帮助下，聊天模型 API 统一了与 AI 模型的通信方式。它处理了请求准备与响应解析的复杂性，提供了直接而简化的 API 交互体验。

> [!quote]- 英文原文
> Also with the help of companion classes like `Prompt` for input encapsulation and `ChatResponse` for output handling, the Chat Model API unifies the communication with AI Models. It manages the complexity of request preparation and response parsing, offering a direct and simplified API interaction.

你可以在[[Chat Models#可用实现（Available Implementations）|可用实现]]一节中了解可用的实现，并在[[Chat Model Comparison|聊天模型对比]]一节中查看详细对比。

> [!quote]- 英文原文
> You can find more about available implementations in the [[Chat Models#可用实现（Available Implementations）|Available Implementations]] section as well as detailed comparison in the [[Chat Model Comparison|Chat Models Comparison]] section.

## API 概览（API Overview）

本节介绍 Spring AI 聊天模型 API 接口及相关类的使用指南。

> [!quote]- 英文原文
> This section provides a guide to the Spring AI Chat Model API interface and associated classes.

### 聊天模型接口（ChatModel）

以下是 [ChatModel](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/ChatModel.java) 接口的定义：

> [!quote]- 英文原文
> Here is the [ChatModel](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/ChatModel.java) interface definition:

```java
public interface ChatModel extends Model<Prompt, ChatResponse>, StreamingChatModel {

	default String call(String message) {...}

    @Override
	ChatResponse call(Prompt prompt);
}
```

带 `String` 参数的 `call()` 方法简化了初次使用，避免了更复杂的 `Prompt` 和 `ChatResponse` 类所带来的繁琐。在实际应用中，更常见的是使用接受 `Prompt` 实例并返回 `ChatResponse` 的 `call()` 方法。

> [!quote]- 英文原文
> The `call()` method with a `String` parameter simplifies initial use, avoiding the complexities of the more sophisticated `Prompt` and `ChatResponse` classes. In real-world applications, it is more common to use the `call()` method that takes a `Prompt` instance and returns a `ChatResponse`.

### 流式聊天模型（StreamingChatModel）

以下是 [StreamingChatModel](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/StreamingChatModel.java) 接口的定义：

> [!quote]- 英文原文
> Here is the [StreamingChatModel](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/StreamingChatModel.java) interface definition:

```java
public interface StreamingChatModel extends StreamingModel<Prompt, ChatResponse> {

    default Flux<String> stream(String message) {...}

    @Override
	Flux<ChatResponse> stream(Prompt prompt);
}
```

`stream()` 方法接受 `String` 或 `Prompt` 参数，与 `ChatModel` 类似，但它使用响应式 Flux API 以流式方式返回响应。

> [!quote]- 英文原文
> The `stream()` method takes a `String` or `Prompt` parameter similar to `ChatModel` but it streams the responses using the reactive Flux API.

### 提示词（Prompt）

[Prompt](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/Prompt.java) 是一个 `ModelRequest`，封装了 [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) 对象列表以及可选的模型请求选项。以下清单展示了 `Prompt` 类的截断版本，省略了构造函数和其他工具方法：

> [!quote]- 英文原文
> The [Prompt](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/prompt/Prompt.java) is a `ModelRequest` that encapsulates a list of [Message](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/messages/Message.java) objects and optional model request options. The following listing shows a truncated version of the `Prompt` class, excluding constructors and other utility methods:

```java
public class Prompt implements ModelRequest<List<Message>> {

    private final List<Message> messages;

    private ChatOptions modelOptions;

	@Override
	public ChatOptions getOptions() {...}

	@Override
	public List<Message> getInstructions() {...}

    // constructors and utility methods omitted
}
```

#### 消息（Message）

`Message` 接口封装了提示词的文本内容、一组元数据属性，以及一种称为 `MessageType` 的分类。

> [!quote]- 英文原文
> The `Message` interface encapsulates a `Prompt` textual content, a collection of metadata attributes, and a categorization known as `MessageType`.

该接口定义如下：

> [!quote]- 英文原文
> The interface is defined as follows:

```java
public interface Content {

	String getText();

	Map<String, Object> getMetadata();
}

public interface Message extends Content {

	MessageType getMessageType();
}
```

多模态消息类型还实现了 `MediaContent` 接口，该接口提供一个 `Media` 内容对象的列表。

> [!quote]- 英文原文
> The multimodal message types implement also the `MediaContent` interface providing a list of `Media` content objects.

```java
public interface MediaContent extends Content {

	List<Media> getMedia();

}
```

`Message` 接口有多种实现，分别对应 AI 模型可以处理的各种消息类别：

> [!quote]- 英文原文
> The `Message` interface has various implementations that correspond to the categories of messages that an AI model can process:

![消息 API 的结构](<assets/Chat Models 01.svg>)

*图 1 — 消息 API（The Message API）*

聊天补全端点根据对话角色来区分消息类别，这些角色由 `MessageType` 有效地映射。

> [!quote]- 英文原文
> The chat completion endpoint, distinguish between message categories based on conversational roles, effectively mapped by the `MessageType`.

例如，OpenAI 识别 `system`（或 `developer`）、`user`、`assistant` 和 `tool` 这些角色。

> [!quote]- 英文原文
> For instance, OpenAI recognizes the roles `system` (or `developer`), `user`, `assistant` and `tool`.

尽管 `MessageType` 一词可能暗示某种特定的消息格式，但在这一语境下，它实际上指定的是消息在对话中所扮演的角色。

> [!quote]- 英文原文
> While the term `MessageType` might imply a specific message format, in this context it effectively designates the role a message plays in the dialogue.

对于不使用特定角色的 AI 模型，`UserMessage` 实现充当标准类别，通常代表用户提出的询问或指令。要了解实际应用以及 `Prompt` 与 `Message` 之间的关系（尤其是在这些角色或消息类别的背景下），请参阅[[Prompts and Templates|提示词]]一节的详细说明。

> [!quote]- 英文原文
> For AI models that do not use specific roles, the `UserMessage` implementation acts as a standard category, typically representing user-generated inquiries or instructions. To understand the practical application and the relationship between `Prompt` and `Message`, especially in the context of these roles or message categories, see the detailed explanations in the [[Prompts and Templates|Prompts]] section.

#### 聊天选项（Chat Options）

表示可以传递给 AI 模型的选项。`ChatOptions` 接口扩展了 `ModelOptions`，并定义了所有聊天模型共有的少数几个选项。其定义如下：

> [!quote]- 英文原文
> Represents the options that can be passed to the AI model. The `ChatOptions` interface extends `ModelOptions` and defines the few options that all chat models share. It is defined as follows:

```java
public interface ChatOptions extends ModelOptions {

	String getModel();
	Double getFrequencyPenalty();
	Integer getMaxTokens();
	Double getPresencePenalty();
	List<String> getStopSequences();
	Double getTemperature();
	Integer getTopK();
	Double getTopP();
	ChatOptions.Builder<?> mutate();

}
```

此外，每个特定于模型的 ChatModel/StreamingChatModel 实现都可以拥有自己的选项，这些选项可以传递给 AI 模型。例如，OpenAI Chat Completion 模型就有自己的选项，如 `logitBias`、`seed` 和 `user`。

> [!quote]- 英文原文
> Additionally, every model specific ChatModel/StreamingChatModel implementation can have its own options that can be passed to the AI model. For example, the OpenAI Chat Completion model has its own options like `logitBias`, `seed`, and `user`.

Spring AI 提供了一套完善的机制来配置和使用聊天模型。它既允许在启动时设定默认配置，又提供了在每次请求基础上覆盖这些设置的灵活性。这种方式使开发者能够轻松地使用不同的 AI 模型并按需调整参数，而且始终在 Spring AI 框架提供的一致接口之内。

> [!quote]- 英文原文
> Spring AI provides a sophisticated system for configuring and using Chat Models. It allows for default configuration to be set at start-up, while also providing the flexibility to override these settings on a per-request basis. This approach enables developers to easily work with different AI models and adjust parameters as needed, all within a consistent interface provided by the Spring AI framework.

当你直接调用 `ChatModel.call()` 或 `ChatModel.stream()` 时，请传入该模型对应的选项类型，例如 `OpenAiChatOptions`。大多数模型会原样使用提示词中的选项：这些选项会替换模型的默认选项，而不会与之合并。若要在更改某一个选项的同时保留其他默认值，应从模型的选项出发，例如 `chatModel.getOptions().mutate().model("gpt-5.4").build()`，这样也能获得正确的选项类型。选项为 `null` 的提示词会使用模型的默认值。

> [!quote]- 英文原文
> When you call `ChatModel.call()` or `ChatModel.stream()` directly, pass the options type of the model, such as `OpenAiChatOptions`. Most models use the options of the prompt as they are: they replace the model’s default options, and are not merged with them. To change one option and keep the other defaults, start from the model’s options, for example `chatModel.getOptions().mutate().model("gpt-5.4").build()`, which also gives the right options type. A prompt with `null` options uses the model’s defaults.

[[ChatClient]] 则采用合并的方式：设置在客户端或请求上的选项会叠加在模型的默认选项之上进行组合，因此只有你设置的值才会覆盖默认值。另请参阅[[Defaults and Mutation#其他默认值（Other defaults）|其他默认值]]。

> [!quote]- 英文原文
> The [[ChatClient]] merges instead: the options set on the client or on the request are combined over the model’s default options, so only the values you set override them. See [[Defaults and Mutation#其他默认值（Other defaults）|Other defaults]].

下面的流程图说明了 Spring AI 如何配置和执行聊天模型：

> [!quote]- 英文原文
> Following flow diagram illustrates how Spring AI handles the configuration and execution of Chat Models:

![聊天模型转换流程](<assets/Chat Models 02.png>)

*图 2 — 聊天模型转换流程（chat model conversions）*

1. 启动配置 - ChatModel/StreamingChatModel 使用“启动”聊天选项进行初始化。这些选项在 ChatModel 初始化期间设置，用于提供默认配置。

2. 运行时配置 - 对于每个请求，Prompt 可以包含运行时聊天选项。直接调用 `ChatModel` 时，大多数模型会使用这些选项而不是启动选项；`ChatClient` 则会先将它们与启动选项合并。

3. 输入处理 - “转换为 LLM 请求”步骤会将输入指令转换为原生的、特定于模型的格式。

4. 输出处理 - “转换为 ChatResponse”步骤会将模型的响应转换为标准化的 `ChatResponse` 格式。

> [!quote]- 英文原文
> 1. Start-up Configuration - The ChatModel/StreamingChatModel is initialized with "Start-Up" Chat Options. These options are set during the ChatModel initialization and are meant to provide default configurations.
>
> 2. Runtime Configuration - For each request, the Prompt can contain runtime chat options. On a direct `ChatModel` call, most models use them instead of the start-up options; a `ChatClient` combines them over the start-up options first.
>
> 3. Input Processing - The "Convert to LLM request" step transforms the input instructions into native, model-specific formats.
>
> 4. Output Processing - The "Convert to ChatResponse" step transforms the model’s response into a standardized `ChatResponse` format.

### 聊天响应（ChatResponse）

`ChatResponse` 类的结构如下：

> [!quote]- 英文原文
> The structure of the `ChatResponse` class is as follows:

```java
public class ChatResponse implements ModelResponse<Generation> {

    private final ChatResponseMetadata chatResponseMetadata;
	private final List<Generation> generations;

	@Override
	public ChatResponseMetadata getMetadata() {...}

    @Override
	public List<Generation> getResults() {...}

    // other methods omitted
}
```

[ChatResponse](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/ChatResponse.java) 类保存 AI 模型的输出，其中每个 `Generation` 实例包含由单个提示词产生的多个可能输出中的一个。

> [!quote]- 英文原文
> The [ChatResponse](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/ChatResponse.java) class holds the AI Model’s output, with each `Generation` instance containing one of potentially multiple outputs resulting from a single prompt.

`ChatResponse` 类还携带关于 AI 模型响应的 `ChatResponseMetadata` 元数据。

> [!quote]- 英文原文
> The `ChatResponse` class also carries a `ChatResponseMetadata` metadata about the AI Model’s response.

### 生成结果（Generation）

最后，[Generation](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/Generation.java) 类继承自 `ModelResult`，用于表示模型输出（助手消息）及相关元数据：

> [!quote]- 英文原文
> Finally, the [Generation](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/chat/model/Generation.java) class extends from the `ModelResult` to represent the model output (assistant message) and related metadata:

```java
public class Generation implements ModelResult<AssistantMessage> {

	private final AssistantMessage assistantMessage;
	private ChatGenerationMetadata chatGenerationMetadata;

	@Override
	public AssistantMessage getOutput() {...}

	@Override
	public ChatGenerationMetadata getMetadata() {...}

    // other methods omitted
}
```

### 消息部分（Message Parts）

`AssistantMessage`、`UserMessage`、`ToolResponseMessage` 的内容是一组有序的 `MessagePart` 条目，可通过 `getParts()` 获取。每个部分属于以下类型之一，所有这些类型都位于 `org.springframework.ai.chat.messages.part` 包中：

> [!quote]- 英文原文
> The content of an `AssistantMessage`, `UserMessage`, `ToolResponseMessage` is an ordered list of `MessagePart` entries, available through `getParts()`. A part is one of the following types, all in the `org.springframework.ai.chat.messages.part` package:

| 部分 | 内容 |
| --- | --- |
| `TextPart` | 一段连续的文本。 |
| `ReasoningPart` | 模型的推理：文本、可选的摘要、`redacted` 标志，以及必须原样回传的提供方负载（例如签名）。 |
| `ToolCallPart` | 工具调用，封装 `AssistantMessage.ToolCall`；提供方特有的额外字段位于其 attributes 中。 |
| `ToolResultPart` | 带有内容部分列表的工具结果，用于工具结果不止包含文本的情况。 |
| `MediaPart` | 图像、音频、视频或文档 `Media`。 |
| `UnknownPart` | Spring AI 未建模的提供方块，保留为原始 JSON，以便可以回放到同一提供方。 |

> [!quote]- 英文原文
> | Part | Content |
> | --- | --- |
> | `TextPart` | A run of text. |
> | `ReasoningPart` | The model’s reasoning: the text, an optional summary, a `redacted` flag, and a provider payload such as a signature that must be sent back unchanged. |
> | `ToolCallPart` | A tool call, wrapping `AssistantMessage.ToolCall`; provider-specific extra fields live in its attributes. |
> | `ToolResultPart` | A tool result with a list of content parts, used when tool results carry more than text. |
> | `MediaPart` | An image, audio, video or document `Media`. |
> | `UnknownPart` | A provider block that Spring AI does not model, kept as raw JSON so it can be replayed to the same provider. |

常见的访问器是按部分顺序对这些部分提供的视图：`getText()` 连接各个 `TextPart` 条目，`getMedia()` 选出 `MediaPart` 条目；对于 `AssistantMessage`，`getToolCalls()` 选出完整的 `ToolCallPart` 条目，而 `getReasoning()` 选出 `ReasoningPart` 条目。由部分组成但没有文本部分的消息，其文本为空。

> [!quote]- 英文原文
> The familiar accessors are views over the parts, in part order: `getText()` joins the `TextPart` entries, `getMedia()` selects the `MediaPart` entries, and on `AssistantMessage` `getToolCalls()` selects the complete `ToolCallPart` entries and `getReasoning()` the `ReasoningPart` entries. A message with parts but no text part has an empty text.

通过构造函数或 `content(…)`、`text(…)`、`toolCalls(…)` 和 `media(…)` 构建器方法创建的消息，会按照旧有的顺序生成其部分：先是文本，然后是工具调用，最后是媒体，因此现有代码无需改动即可继续工作。如果要控制顺序，请直接添加各个部分：

> [!quote]- 英文原文
> Messages built through the constructors or the `content(…​)`, `text(…​)`, `toolCalls(…​)` and `media(…​)` builder methods get their parts in the legacy order, text first, then tool calls, then media, so existing code keeps working unchanged. To control the order, add the parts directly:

```java
UserMessage question = UserMessage.builder()
    .part(TextPart.of("What changed between these two charts?"))
    .part(MediaPart.of(firstChart))
    .part(MediaPart.of(secondChart))
    .build();

ChatResponse response = chatModel.call(new Prompt(question));
AssistantMessage answer = response.getResult().getOutput();
for (ReasoningPart reasoning : answer.getReasoning()) {
    System.out.println("Reasoning: " + reasoning.text());
}
System.out.println(answer.getText());
```

一个部分可以携带 `OpaquePayload`，其中包含 `provider`、`kind` 和不透明的 `data`，例如 Anthropic 的 thinking signature 或 Gemini 的 thought signature。产生该负载的聊天模型会在下一次请求中原样回放它，而其他聊天模型会跳过它，因此对话历史可以在不同提供方之间迁移。提供方页面记录了每个聊天模型所产生的负载和属性。

> [!quote]- 英文原文
> A part can carry an `OpaquePayload` with a `provider`, a `kind` and opaque `data`, for example the Anthropic thinking signature or the Gemini thought signature. The chat model that produced a payload replays it unchanged in the next request, and other chat models skip it, so a conversation history can move between providers. The provider pages document the payloads and attributes each chat model produces.

流式传输时，每个数据块（chunk）携带的各个部分都会标注它们所属内容块的索引以及一个 `partial` 标志，参见 `StreamingParts`。`ChatClient` 和 advisors 所使用的 `MessageAggregator` 会从数据块中重建完整的部分，并剥离流式属性，因此聚合后的消息与阻塞式调用返回的消息相同。不完整的 `ToolCallPart` 是工具调用参数的增量，仅为流式显示而传输：它并不是工具调用，聚合器会跳过它；完整的调用会以相同的索引紧随其后出现，参见[[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|流式工具调用参数]]。

> [!quote]- 英文原文
> When streaming, each chunk carries its parts stamped with the index of the content block they belong to and a `partial` flag, see `StreamingParts`. `MessageAggregator`, used by `ChatClient` and the advisors, rebuilds the complete parts from the chunks and strips the streaming attributes, so the aggregated message equals the one a blocking call returns. A partial `ToolCallPart` is a tool call argument delta, streamed for display only: it is not a tool call and the aggregator skips it, the complete call follows at the same index, see [[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|Streaming Tool Call Arguments]].

## 可用实现（Available Implementations）

每个聊天模型都同时实现 `ChatModel` 和 `StreamingChatModel`，因此针对这些接口编写的代码可与任何提供方配合使用。[[Model Providers|模型提供方]]页面列出了实现聊天模型的各个提供方，而[[Chat Model Comparison|聊天模型对比]]则比较了它们的功能，例如工具调用、多模态和结构化输出。

> [!quote]- 英文原文
> Every chat model implements both `ChatModel` and `StreamingChatModel`, so code written against these interfaces works with any provider. The [[Model Providers]] page lists the providers that implement a chat model, and the [[Chat Model Comparison]] compares their features, such as tool calling, multimodality and structured output.

## 聊天模型 API（Chat Model API）

Spring AI 聊天模型 API 构建在 Spring AI `Generic Model API` 之上，提供聊天专用的抽象与实现。这样一来，就可以轻松集成不同的 AI 服务并在它们之间切换，同时为客户端应用保持一致的 API。以下类图展示了 Spring AI 聊天模型 API 的主要类和接口。

> [!quote]- 英文原文
> The Spring AI Chat Model API is built on top of the Spring AI `Generic Model API` providing Chat specific abstractions and implementations. This allows an easy integration and switching between different AI services while maintaining a consistent API for the client application. The following class diagram illustrates the main classes and interfaces of the Spring AI Chat Model API.

![Spring AI 聊天模型 API 与通用模型 API](<assets/Chat Models 03.svg>)

*图 3 — 聊天模型 API 与通用模型 API（The Chat Model API and the generic Model API）*

**来源**：[Chat Model API](https://docs.spring.io/spring-ai/reference/models/chat.html) · Spring AI 2.1.1 · 译于 2026-12-20
