---
title: 提示词与模板
source: https://docs.spring.io/spring-ai/reference/prompts/index.html
source_title: Prompts
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 提示词（Prompts）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

提示词是引导 AI 模型生成特定输出的输入。这些提示词的设计与措辞会显著影响模型的响应。

> [!quote]- 英文原文
> Prompts are the inputs that guide an AI model to generate specific outputs.
> The design and phrasing of these prompts significantly influence the model’s responses.

在 Spring AI 中与 AI 模型交互的最底层，处理提示词与 Spring MVC 中管理“View”有些类似。这涉及创建包含动态内容占位符的大量文本，然后根据用户请求或应用中的其他代码替换这些占位符。另一个类比是包含某些表达式占位符的 SQL 语句。

> [!quote]- 英文原文
> At the lowest level of interaction with AI models in Spring AI, handling prompts in Spring AI is somewhat similar to managing the "View" in Spring MVC.
> This involves creating extensive text with placeholders for dynamic content.
> These placeholders are then replaced based on user requests or other code in the application.
> Another analogy is a SQL statement that contain placeholders for certain expressions.

随着 Spring AI 的演进，它将为与 AI 模型交互引入更高层次的抽象。本节介绍的基础类在角色和功能上可与 JDBC 相类比。例如，`ChatModel` 类相当于 JDK 中的核心 JDBC 库。`ChatClient` 类可以比作 `JdbcClient`，它构建在 `ChatModel` 之上，并通过 `Advisor` 提供更高级的构造：考虑与模型的过往交互、用额外的上下文文档增强提示词，以及引入智能体行为。

> [!quote]- 英文原文
> As Spring AI evolves, it will introduce higher levels of abstraction for interacting with AI models.
> The foundational classes described in this section can be likened to JDBC in terms of their role and functionality.
> The `ChatModel` class, for instance, is analogous to the core JDBC library in the JDK.
> The `ChatClient` class can be likened to the `JdbcClient`, built on top of `ChatModel` and providing more advanced constructs via `Advisor`
> to consider past interactions with the model, augment the prompt with additional contextual documents, and introduce agentic behavior.

在 AI 领域，提示词的结构随着时间不断演变。最初，提示词只是简单的字符串。随着时间推移，它们逐渐包含用于特定输入的占位符，例如 AI 模型能够识别的 "USER:"。OpenAI 为提示词引入了更进一步的结构：在 AI 模型处理之前，把多条消息字符串归入不同的角色。

> [!quote]- 英文原文
> The structure of prompts has evolved over time within the AI field.
> Initially, prompts were simple strings.
> Over time, they grew to include placeholders for specific inputs, like "USER:", which the AI model recognizes.
> OpenAI have introduced even more structure to prompts by categorizing multiple message strings into distinct roles before they are processed by the AI model.

## API 概览（API Overview）

### 提示词（Prompt）

通常使用 `ChatModel` 的 `call()` 方法，该方法接收一个 `Prompt` 实例并返回一个 `ChatResponse`。

> [!quote]- 英文原文
> It is common to use the `call()` method of `ChatModel` that takes a `Prompt` instance and returns a `ChatResponse`.

`Prompt` 类充当一组有序的 `Message` 对象以及请求 `ChatOptions` 的容器。每个 `Message` 在提示词中体现一个独特的角色，其内容和意图各不相同。这些角色可以涵盖多种要素，从用户的询问到 AI 生成的响应，再到相关的背景信息。这种安排使你能够与 AI 模型进行复杂而细致的交互，因为提示词由多条消息组成，每条消息都被分配了在对话中要扮演的特定角色。

> [!quote]- 英文原文
> The `Prompt` class functions as a container for an organized series of `Message` objects and a request `ChatOptions`.
> Every `Message` embodies a unique role within the prompt, differing in its content and intent.
> These roles can encompass a variety of elements, from user inquiries to AI-generated responses to relevant background information.
> This arrangement enables intricate and detailed interactions with AI models, as the prompt is constructed from multiple messages, each assigned a specific role to play in the dialogue.

下面是 `Prompt` 类的截断版本，为简洁起见省略了构造函数和工具方法：

> [!quote]- 英文原文
> Below is a truncated version of the Prompt class, with constructors and utility methods omitted for brevity:

```java
public class Prompt implements ModelRequest<List<Message>> {

    private final List<Message> messages;

    private ChatOptions chatOptions;
}
```

#### 便捷方法（Convenience Methods）

`Prompt` 类提供了若干便捷方法，用于按角色访问消息：

> [!quote]- 英文原文
> The `Prompt` class provides several convenience methods for accessing messages by their role:

**单条消息访问：**

- `getUserMessage()`：返回提示词中最后一条用户消息；如果不存在，则返回一个空的 `UserMessage`

- `getSystemMessage()`：返回提示词中第一条系统消息；如果不存在，则返回一个空的 `SystemMessage`

- `getLastUserOrToolResponseMessage()`：返回最后一条用户消息或工具响应消息，用于保持对话的连续性

> [!quote]- 英文原文
> **Single Message Access:**
>
> - `getUserMessage()`: Returns the last user message in the prompt, or an empty `UserMessage` if none exists
>
> - `getSystemMessage()`: Returns the first system message in the prompt, or an empty `SystemMessage` if none exists
>
> - `getLastUserOrToolResponseMessage()`: Returns the last user or tool response message, useful for conversation continuity

**多条消息访问：**

- `getUserMessages()`：返回提示词中所有用户消息的列表，并保持它们的顺序

- `getSystemMessages()`：返回提示词中所有系统消息的列表，并保持它们的顺序

> [!quote]- 英文原文
> **Multiple Message Access:**
>
> - `getUserMessages()`: Returns a list of all user messages in the prompt, preserving their order
>
> - `getSystemMessages()`: Returns a list of all system messages in the prompt, preserving their order

当你处理多轮对话或需要按角色处理消息时，这些方法特别有用。

> [!quote]- 英文原文
> These methods are particularly useful when working with multi-turn conversations or when you need to process messages by role.

### 消息（Message）

`Message` 接口封装了提示词的文本内容、一组元数据属性，以及一种称为 `MessageType` 的分类。

> [!quote]- 英文原文
> The `Message` interface encapsulates a `Prompt` textual content, a collection of metadata attributes, and a categorization known as `MessageType`.

该接口定义如下：

> [!quote]- 英文原文
> The interface is defined as follows:

```java
public interface Content {

	@Nullable String getText();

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

`AbstractMessage` 的所有子类都将其内容保存为 `MessagePart` 条目的有序列表，可通过 `getParts()` 获取。`getText()` 会拼接各个 `TextPart` 条目，而 `getMedia()`（在 `UserMessage` 中）会按部件顺序选取各个 `MediaPart` 条目，因此这两个访问器始终是对部件列表的有效视图。因此，文本和媒体可以在同一条用户消息中交错出现：按它们应当到达模型的顺序添加部件即可。

> [!quote]- 英文原文
> All subclasses of `AbstractMessage` hold their content as an ordered list of `MessagePart` entries, available through `getParts()`.
> `getText()` joins the `TextPart` entries and `getMedia()` (in `UserMessage`) selects the `MediaPart` entries, in part order, so the two accessors stay valid views over the parts.
> Text and media can therefore interleave in a user message: add the parts in the order they should reach the model.

```java
UserMessage message = UserMessage.builder()
    .part(TextPart.of("What is in this picture?"))
    .part(MediaPart.of(image))
    .part(TextPart.of("Answer in one sentence."))
    .build();
```

`text(…)` 和 `media(…)` 构建器方法继续有效，并会替换相应的部件，因此通过 `mutate().text(…)` 重写问题的 advisor 仍会保留媒体。未显式添加部件的构建器会生成旧的顺序：先是文本，然后是媒体。`AssistantMessage` 构建器遵循同样的规则：`content(…)`、`toolCalls(…)` 和 `media(…)` 会就地替换文本、工具调用和媒体部件，因此 `mutate().content(…)` 会重写文本，而不会移动推理或工具调用，`mutate().toolCalls(List.of())` 则会移除工具调用。同样，`ToolResponseMessage` 构建器上的 `responses(…)` 会替换其工具结果部件。这些 setter 在构建消息时生效，因此它们也会替换在调用 setter 之后才添加到构建器的同类型部件。当构建器中不含某个 setter 所对应类型的部件时，新部件的位置遵循旧的顺序：文本在工具调用和媒体部件之前，工具调用在媒体部件之前，媒体在最后。`getMedia()` 返回的列表是不可修改的视图；请通过构建器添加媒体。

> [!quote]- 英文原文
> The `text(…​)` and `media(…​)` builder methods keep working and replace the corresponding parts, so an advisor that rewrites the question through `mutate().text(…​)` keeps the media.
> A builder without explicit parts produces the legacy order, text then media.
> The `AssistantMessage` builder follows the same rule: `content(…​)`, `toolCalls(…​)` and `media(…​)` replace the text, tool call and media parts in place, so `mutate().content(…​)` rewrites the text without moving the reasoning or tool calls, and `mutate().toolCalls(List.of())` removes the tool calls.
> Likewise, `responses(…​)` on the `ToolResponseMessage` builder replaces its tool result parts.
> These setters take effect when the message is built, so they also replace parts of their type that were added to the builder after the setter was called.
> When the builder holds no part of a setter’s type, the new parts go where the legacy order has them: the text before the tool call and media parts, the tool calls before the media parts, the media at the end.
> The `getMedia()` list is an unmodifiable view; add media through the builder.

`Message` 接口的多种实现对应 AI 模型可以处理的不同类别的消息。模型根据对话角色来区分消息类别。

> [!quote]- 英文原文
> Various implementations of the `Message` interface correspond to different categories of messages that an AI model can process.
> The Models distinguish between message categories based on conversational roles.

![Message API：Message 类层次结构](<assets/Prompts and Templates 01.svg>)

*图 1 — The Message API：Message 继承 Content，并新增 MessageType；AbstractMessage 持有有序的 MessagePart 部件，SystemMessage、ToolResponseMessage、UserMessage 与 AssistantMessage 均继承自它（The Message API）*

正如后文所讨论的，这些角色实际上由 `MessageType` 映射。

> [!quote]- 英文原文
> These roles are effectively mapped by the `MessageType`, as discussed below.

#### 角色（Roles）

每条消息都会被赋予一个特定的角色。这些角色对消息进行分类，为 AI 模型阐明提示词中每个片段的上下文和用途。这种结构化的方法增强了与 AI 交流的细腻度和有效性，因为提示词的每个部分在交互中都扮演着独特而明确的角色。

> [!quote]- 英文原文
> Each message is assigned a specific role.
> These roles categorize the messages, clarifying the context and purpose of each segment of the prompt for the AI model.
> This structured approach enhances the nuance and effectiveness of communication with the AI, as each part of the prompt plays a distinct and defined role in the interaction.

主要的角色有：

- 系统角色：引导 AI 的行为和响应风格，为 AI 如何解读输入并作出回复设定参数或规则。这类似于在开始对话之前向 AI 提供指令。

- 用户角色：代表用户的输入——他们向 AI 提出的问题、命令或陈述。这个角色是基础性的，因为它构成了 AI 响应的依据。

- 助手角色：AI 对用户输入的响应。它不仅仅是回答或反应，对于保持对话的流畅性也至关重要。通过追踪 AI 先前的响应（即其“助手角色”消息），系统可以确保交互连贯且贴合上下文。助手消息还可能包含函数工具调用的请求信息。这就像是 AI 中的一项特殊功能，在需要时用来执行特定功能，例如计算、获取数据，或除对话之外的其他任务。

- 工具/函数角色：工具/函数角色侧重于响应助手的工具调用消息，返回额外的信息。

> [!quote]- 英文原文
> The primary roles are:
>
> - System Role: Guides the AI’s behavior and response style, setting parameters or rules for how the AI interprets and replies to the input. It’s akin to providing instructions to the AI before initiating a conversation.
>
> - User Role: Represents the user’s input – their questions, commands, or statements to the AI. This role is fundamental as it forms the basis of the AI’s response.
>
> - Assistant Role: The AI’s response to the user’s input. More than just an answer or reaction, it’s crucial for maintaining the flow of the conversation. By tracking the AI’s previous responses (its 'Assistant Role' messages), the system ensures coherent and contextually relevant interactions. The Assistant message may contain Function Tool Call request information as well. It’s like a special feature in the AI, used when needed to perform specific functions such as calculations, fetching data, or other tasks beyond just talking.
>
> - Tool/Function Role: The Tool/Function Role focuses on returning additional information in response to Tool Call Assistant Messages.

在 Spring AI 中，角色以枚举表示，如下所示

> [!quote]- 英文原文
> Roles are represented as an enumeration in Spring AI as shown below

```java
public enum MessageType {

	USER("user"),

	ASSISTANT("assistant"),

	SYSTEM("system"),

	TOOL("tool");

    ...
}
```

### 提示词模板（PromptTemplate）

Spring AI 中提示词模板化的关键组件是 `PromptTemplate` 类，它旨在方便地创建结构化提示词，然后将其发送给 AI 模型进行处理

> [!quote]- 英文原文
> A key component for prompt templating in Spring AI is the `PromptTemplate` class, designed to facilitate the creation of structured prompts that are then sent to the AI model for processing

```java
public class PromptTemplate implements PromptTemplateActions, PromptTemplateMessageActions {

    // Other methods to be discussed later
}
```

该类使用 `TemplateRenderer` API 来渲染模板。默认情况下，Spring AI 使用 `StTemplateRenderer` 实现，它基于 Terence Parr 开发的开源 [StringTemplate](https://www.stringtemplate.org/) 引擎。模板变量由 `{}` 语法标识，但你也可以配置分隔符以使用其他语法。

> [!quote]- 英文原文
> This class uses the `TemplateRenderer` API to render templates.
> By default, Spring AI uses the `StTemplateRenderer` implementation, which is based on the open-source [StringTemplate](https://www.stringtemplate.org/) engine developed by Terence Parr.
> Template variables are identified by the `{}` syntax, but you can configure the delimiters to use other syntax as well.

```java
public interface TemplateRenderer extends BiFunction<String, Map<String, ? extends @Nullable Object>, String> {

	@Override
	String apply(String template, Map<String, ? extends @Nullable Object> variables);

}
```

Spring AI 使用 `TemplateRenderer` 接口来处理将变量实际替换到模板字符串中的工作。默认实现使用 [StringTemplate](https://www.stringtemplate.org/)。如果需要自定义逻辑，你可以提供自己的 `TemplateRenderer` 实现。对于不需要模板渲染的场景（例如模板字符串已经完整），可以使用提供的 `NoOpTemplateRenderer`。

> [!quote]- 英文原文
> Spring AI uses the `TemplateRenderer` interface to handle the actual substitution of variables into the template string.
> The default implementation uses [StringTemplate](https://www.stringtemplate.org/).
> You can provide your own implementation of `TemplateRenderer` if you need custom logic.
> For scenarios where no template rendering is required (e.g., the template string is already complete), you can use the provided `NoOpTemplateRenderer`.

以下示例使用自定义的 StringTemplate 渲染器，并以 '<' 和 '>' 作为分隔符：

> [!quote]- 英文原文
> Example using a custom StringTemplate renderer with '<' and '>' delimiters

```java
PromptTemplate promptTemplate = PromptTemplate.builder()
    .renderer(StTemplateRenderer.builder().startDelimiterToken('<').endDelimiterToken('>').build())
    .template("""
            Tell me the names of 5 movies whose soundtrack was composed by <composer>.
            """)
    .build();

String prompt = promptTemplate.render(Map.of("composer", "John Williams"));
```

该类实现的接口支持提示词创建的不同方面：

> [!quote]- 英文原文
> The interfaces implemented by this class support different aspects of prompt creation:

`PromptTemplateStringActions` 侧重于创建和渲染提示词字符串，代表最基本的提示词生成形式。

> [!quote]- 英文原文
> `PromptTemplateStringActions` focuses on creating and rendering prompt strings, representing the most basic form of prompt generation.

`PromptTemplateMessageActions` 面向通过生成和操作 `Message` 对象来创建提示词。

> [!quote]- 英文原文
> `PromptTemplateMessageActions` is tailored for prompt creation through the generation and manipulation of `Message` objects.

`PromptTemplateActions` 旨在返回 `Prompt` 对象，该对象可传递给 `ChatModel` 以生成响应。

> [!quote]- 英文原文
> `PromptTemplateActions` is designed to return the `Prompt` object, which can be passed to `ChatModel` for generating a response.

虽然这些接口在许多项目中可能不会广泛使用，但它们展示了创建提示词的不同方式。

> [!quote]- 英文原文
> While these interfaces might not be used extensively in many projects, they show the different approaches to prompt creation.

所实现的接口如下

> [!quote]- 英文原文
> The implemented interfaces are

```java
public interface PromptTemplateStringActions {

	String render();

	String render(Map<String, Object> model);

}
```

`String render()` 方法：将提示词模板渲染为最终的字符串格式，不接收外部输入，适用于不含占位符或动态内容的模板。

> [!quote]- 英文原文
> The method `String render()`: Renders a prompt template into a final string format without external input, suitable for templates without placeholders or dynamic content.

`String render(Map<String, Object> model)` 方法：增强渲染功能以包含动态内容。它使用一个 `Map<String, Object>`，其中键是提示词模板中的占位符名称，值是要插入的动态内容。

> [!quote]- 英文原文
> The method `String render(Map<String, Object> model)`: Enhances rendering functionality to include dynamic content.
> It uses a `Map<String, Object>` where map keys are placeholder names in the prompt template, and values are the dynamic content to be inserted.

```java
public interface PromptTemplateMessageActions {

	Message createMessage();

    Message createMessage(List<Media> mediaList);

	Message createMessage(Map<String, Object> model);

}
```

`Message createMessage()` 方法：创建一个不带附加数据的 `Message` 对象，用于静态或预定义的消息内容。

> [!quote]- 英文原文
> The method `Message createMessage()`: Creates a `Message` object without additional data, used for static or predefined message content.

`Message createMessage(List<Media> mediaList)` 方法：创建一个带有静态文本和媒体内容的 `Message` 对象。

> [!quote]- 英文原文
> The method `Message createMessage(List<Media> mediaList)`: Creates a `Message` object with static textual and media content.

`Message createMessage(Map<String, Object> model)` 方法：扩展消息创建能力以整合动态内容，接受一个 `Map<String, Object>`，其中每个条目表示消息模板中的一个占位符及其对应的动态值。

> [!quote]- 英文原文
> The method `Message createMessage(Map<String, Object> model)`: Extends message creation to integrate dynamic content, accepting a `Map<String, Object>` where each entry represents a placeholder in the message template and its corresponding dynamic value.

```java
public interface PromptTemplateActions extends PromptTemplateStringActions {

	Prompt create();

	Prompt create(ChatOptions modelOptions);

	Prompt create(Map<String, Object> model);

	Prompt create(Map<String, Object> model, ChatOptions modelOptions);

}
```

`Prompt create()` 方法：生成一个无需外部数据输入的 `Prompt` 对象，适用于静态或预定义的提示词。

> [!quote]- 英文原文
> The method `Prompt create()`: Generates a `Prompt` object without external data inputs, ideal for static or predefined prompts.

`Prompt create(ChatOptions modelOptions)` 方法：生成一个无需外部数据输入、但带有聊天请求特定选项的 `Prompt` 对象。

> [!quote]- 英文原文
> The method `Prompt create(ChatOptions modelOptions)`: Generates a `Prompt` object without external data inputs and with specific options for the chat request.

`Prompt create(Map<String, Object> model)` 方法：扩展提示词创建能力以包含动态内容，接受一个 `Map<String, Object>`，其中每个映射条目都是提示词模板中的一个占位符及其关联的动态值。

> [!quote]- 英文原文
> The method `Prompt create(Map<String, Object> model)`: Expands prompt creation capabilities to include dynamic content, taking a `Map<String, Object>` where each map entry is a placeholder in the prompt template and its associated dynamic value.

`Prompt create(Map<String, Object> model, ChatOptions modelOptions)` 方法：扩展提示词创建能力以包含动态内容，接受一个 `Map<String, Object>`（其中每个映射条目都是提示词模板中的一个占位符及其关联的动态值），以及聊天请求的特定选项。

> [!quote]- 英文原文
> The method `Prompt create(Map<String, Object> model, ChatOptions modelOptions)`: Expands prompt creation capabilities to include dynamic content, taking a `Map<String, Object>` where each map entry is a placeholder in the prompt template and its associated dynamic value, and specific options for the chat request.

## 示例用法（Example Usage）

下面展示一个取自 [PromptTemplates 的 AI Workshop](https://github.com/Azure-Samples/spring-ai-azure-workshop/blob/main/2-README-prompt-templating.md) 的简单示例。

> [!quote]- 英文原文
> A simple example taken from the [AI Workshop on PromptTemplates](https://github.com/Azure-Samples/spring-ai-azure-workshop/blob/main/2-README-prompt-templating.md) is shown below.

```java
PromptTemplate promptTemplate = new PromptTemplate("Tell me a {adjective} joke about {topic}");

Prompt prompt = promptTemplate.create(Map.of("adjective", adjective, "topic", topic));

return chatModel.call(prompt).getResult();
```

下面展示另一个示例，它取自 [角色的 AI Workshop](https://github.com/Azure-Samples/spring-ai-azure-workshop/blob/main/3-README-prompt-roles.md)。

> [!quote]- 英文原文
> Another example taken from the [AI Workshop on Roles](https://github.com/Azure-Samples/spring-ai-azure-workshop/blob/main/3-README-prompt-roles.md) is shown below.

```java
String userText = """
    Tell me about three famous pirates from the Golden Age of Piracy and why they did.
    Write at least a sentence for each pirate.
    """;

Message userMessage = new UserMessage(userText);

String systemText = """
  You are a helpful AI assistant that helps people find information.
  Your name is {name}
  You should reply to the user's request with your name and also in the style of a {voice}.
  """;

SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemText);
Message systemMessage = systemPromptTemplate.createMessage(Map.of("name", name, "voice", voice));

Prompt prompt = new Prompt(List.of(userMessage, systemMessage));

List<Generation> response = chatModel.call(prompt).getResults();
```

这展示了如何利用 `SystemPromptTemplate` 创建一条带系统角色、传入占位符值的 `Message`，从而构建 `Prompt` 实例。随后，`user` 角色的消息与 `system` 角色的消息组合成提示词。然后，该提示词被传递给 ChatModel 以获取生成式响应。

> [!quote]- 英文原文
> This shows how you can build up the `Prompt` instance by using the `SystemPromptTemplate` to create a `Message` with the system role passing in placeholder values.
> The message with the role `user` is then combined with the message of the role `system` to form the prompt.
> The prompt is then passed to the ChatModel to get a generative response.

### 使用自定义模板渲染器（Using a custom template renderer）

你可以通过实现 `TemplateRenderer` 接口并将其传递给 `PromptTemplate` 构建器的 `renderer(…)` 方法来使用自定义模板渲染器。你也可以继续使用默认的 `StTemplateRenderer`，但采用自定义配置。

> [!quote]- 英文原文
> You can use a custom template renderer by implementing the `TemplateRenderer` interface and passing it to the `renderer(…​)` method of the `PromptTemplate` builder.
> You can also keep using the default `StTemplateRenderer`, but with a custom configuration.

默认情况下，模板变量由 `{}` 语法标识。如果你打算在提示词中包含 JSON，可能想使用其他语法以避免与 JSON 语法冲突。例如，可以使用 `<` 和 `>` 作为分隔符。

> [!quote]- 英文原文
> By default, template variables are identified by the `{}` syntax.
> If you’re planning to include JSON in your prompt, you might want to use a different syntax to avoid conflicts with JSON syntax.
> For example, you can use the `<` and `>` delimiters.

```java
PromptTemplate promptTemplate = PromptTemplate.builder()
    .renderer(StTemplateRenderer.builder().startDelimiterToken('<').endDelimiterToken('>').build())
    .template("""
            Tell me the names of 5 movies whose soundtrack was composed by <composer>.
            """)
    .build();

String prompt = promptTemplate.render(Map.of("composer", "John Williams"));
```

### 缺失的模板变量（Missing template variables）

默认情况下，`StTemplateRenderer` 会检查模板中的每个变量是否都有值，并在缺少值时抛出 `IllegalStateException`。其构建器的 `validationMode(…)` 方法接受一个 `ValidationMode`（位于 `org.springframework.ai.template` 中），用于更改这一检查行为：

- `THROW`（默认）：抛出异常。

- `WARN`：记录一条警告，并仍然渲染模板。

- `NONE`：跳过检查。

> [!quote]- 英文原文
> By default, `StTemplateRenderer` checks that every variable in the template has a value, and throws an `IllegalStateException` when one is missing. The `validationMode(…​)` method of its builder takes a `ValidationMode` (in `org.springframework.ai.template`) that changes this check:
>
> - `THROW` (the default): throw an exception.
>
> - `WARN`: log a warning and render the template anyway.
>
> - `NONE`: skip the check.

```java
PromptTemplate promptTemplate = PromptTemplate.builder()
    .renderer(StTemplateRenderer.builder().validationMode(ValidationMode.WARN).build())
    .template("Tell me a {adjective} joke about {topic}")
    .build();
```

与 StringTemplate 函数名匹配的标识符（例如 `first` 或 `length`）在检查中也会被视为变量。在构建器上调用 `validateStFunctions()` 可以排除它们。

> [!quote]- 英文原文
> Identifiers that match StringTemplate function names, such as `first` or `length`, count as variables in the check.
> Call `validateStFunctions()` on the builder to exclude them.

### 使用资源代替原始字符串（Using resources instead of raw Strings）

Spring AI 支持 `org.springframework.core.io.Resource` 抽象，因此你可以把提示词数据放在文件中，并直接用于 `PromptTemplate`。例如，你可以在由 Spring 管理的组件中定义一个字段来获取该 `Resource`。

> [!quote]- 英文原文
> Spring AI supports the `org.springframework.core.io.Resource` abstraction, so you can put prompt data in a file that can directly be used in a `PromptTemplate`.
> For example, you can define a field in your Spring managed component to retrieve the `Resource`.

```java
@Value("classpath:/prompts/system-message.st")
private Resource systemResource;
```

然后直接将该资源传递给 `SystemPromptTemplate`。

> [!quote]- 英文原文
> and then pass that resource to the `SystemPromptTemplate` directly.

```java
SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemResource);
```

## 提示词工程（Prompt Engineering）

在生成式 AI 中，创建提示词对开发者来说是一项至关重要的任务。这些提示词的质量和结构会显著影响 AI 输出的有效性。投入时间和精力设计周密的提示词，可以极大地改善 AI 生成的结果。

> [!quote]- 英文原文
> In generative AI, the creation of prompts is a crucial task for developers.
> The quality and structure of these prompts significantly influence the effectiveness of the AI’s output.
> Investing time and effort in designing thoughtful prompts can greatly improve the results from the AI.

分享和讨论提示词是 AI 社区中的常见做法。这种协作方式不仅营造了共同学习的氛围，还能发现并采用高效的提示词。

> [!quote]- 英文原文
> Sharing and discussing prompts is a common practice in the AI community.
> This collaborative approach not only creates a shared learning environment but also leads to the identification and use of highly effective prompts.

该领域的研究通常涉及分析和比较不同的提示词，以评估它们在各种情境下的有效性。例如，一项重要的研究表明，以“Take a deep breath and work on this problem step by step”作为提示词开头，可以显著提高解决问题的效率。这凸显了精心选择的语言对生成式 AI 系统性能的影响。

> [!quote]- 英文原文
> Research in this area often involves analyzing and comparing different prompts to assess their effectiveness in various situations.
> For example, a significant study demonstrated that starting a prompt with "Take a deep breath and work on this problem step by step" significantly enhanced problem-solving efficiency.
> This highlights the impact that well-chosen language can have on generative AI systems' performance.

掌握提示词的最有效用法是一项持续的挑战，尤其是在 AI 技术快速发展的背景下。你应当认识到提示词工程的重要性，并考虑借鉴社区和研究中的洞见来改进提示词的创建策略。

> [!quote]- 英文原文
> Grasping the most effective use of prompts, particularly with the rapid advancement of AI technologies, is a continuous challenge.
> You should recognize the importance of prompt engineering and consider using insights from the community and research to improve prompt creation strategies.

### 创建有效的提示词（Creating effective prompts）

在开发提示词时，重要的是整合几个关键组成部分，以确保清晰和有效：

- **指令**：向 AI 提供清晰、直接的指令，就像你与人交流那样。这种清晰性对于帮助 AI“理解”预期至关重要。

- **外部上下文**：在必要时，加入相关的背景信息或针对 AI 响应的具体指导。这种“外部上下文”为提示词构建了框架，并帮助 AI 把握整体情境。

- **用户输入**：这是最直接的部分——用户的直接请求或问题，构成了提示词的核心。

- **输出指示器**：这方面可能比较棘手。它涉及为 AI 的响应指定期望的格式，例如 JSON。但请注意，AI 并不总是严格遵守这种格式。例如，它可能会在实际的 JSON 数据之前加上一句“here is your JSON”，或者有时生成看似 JSON 但并不准确的结构。

> [!quote]- 英文原文
> When developing prompts, it’s important to integrate several key components to ensure clarity and effectiveness:
>
> - **Instructions**: Offer clear and direct instructions to the AI, similar to how you would communicate with a person. This clarity is essential for helping the AI "understand" what is expected.
>
> - **External Context**: Include relevant background information or specific guidance for the AI’s response when necessary. This "external context" frames the prompt and aids the AI in grasping the overall scenario.
>
> - **User Input**: This is the straightforward part - the user’s direct request or question forming the core of the prompt.
>
> - **Output Indicator**: This aspect can be tricky. It involves specifying the desired format for the AI’s response, such as JSON. However, be aware that the AI might not always adhere strictly to this format. For instance, it might prepend a phrase like "here is your JSON" before the actual JSON data, or sometimes generate a JSON-like structure that is not accurate.

在编写提示词时，向 AI 提供预期问答格式的示例可能非常有益。这种做法有助于 AI“理解”你的查询的结构和意图，从而产生更精确、更相关的响应。虽然本文档并未深入探讨这些技术，但它们为进一步探索 AI 提示词工程提供了一个起点。

> [!quote]- 英文原文
> Providing the AI with examples of the anticipated question and answer format can be highly beneficial when crafting prompts.
> This practice helps the AI "understand" the structure and intent of your query, leading to more precise and relevant responses.
> While this documentation does not delve deeply into these techniques, they provide a starting point for further exploration in AI prompt engineering.

以下是一份可供进一步研究的资源列表。

> [!quote]- 英文原文
> Following is a list of resources for further investigation.

#### 简单技巧（Simple Techniques）

- **[文本摘要](https://www.promptingguide.ai/introduction/examples.en#text-summarization)**：将大量文本缩减为简洁的摘要，抓住要点和主要思想，同时省略不太关键的细节。

- **[问答](https://www.promptingguide.ai/introduction/examples.en#question-answering)**：侧重于根据用户提出的问题，从提供的文本中得出具体答案。它关注的是针对查询定位并提取相关信息。

- **[文本分类](https://www.promptingguide.ai/introduction/examples.en#text-classification)**：系统地将文本归入预定义的类别或分组，分析文本并根据其内容将其分配到最合适的类别。

- **[对话](https://www.promptingguide.ai/introduction/examples.en#conversation)**：创建交互式对话，让 AI 能够与用户进行往复交流，模拟自然的对话流程。

- **[代码生成](https://www.promptingguide.ai/introduction/examples.en#code-generation)**：根据用户的具体需求或描述生成可用的代码片段，将自然语言指令转换为可执行的代码。

> [!quote]- 英文原文
> - **[Text Summarization](https://www.promptingguide.ai/introduction/examples.en#text-summarization)**: Reduces extensive text into concise summaries, capturing key points and main ideas while omitting less critical details.
>
> - **[Question Answering](https://www.promptingguide.ai/introduction/examples.en#question-answering)**: Focuses on deriving specific answers from provided text, based on user-posed questions. It’s about pinpointing and extracting relevant information in response to queries.
>
> - **[Text Classification](https://www.promptingguide.ai/introduction/examples.en#text-classification)**: Systematically categorizes text into predefined categories or groups, analyzing the text and assigning it to the most fitting category based on its content.
>
> - **[Conversation](https://www.promptingguide.ai/introduction/examples.en#conversation)**: Creates interactive dialogues where the AI can engage in back-and-forth communication with users, simulating a natural conversation flow.
>
> - **[Code Generation](https://www.promptingguide.ai/introduction/examples.en#code-generation)**: Generates functional code snippets based on specific user requirements or descriptions, translating natural language instructions into executable code.

#### 高级技巧（Advanced Techniques）

- **[零样本（Zero-shot）](https://www.promptingguide.ai/techniques/zeroshot)、[少样本学习（Few-shot Learning）](https://www.promptingguide.ai/techniques/fewshot)**：使模型在极少或没有针对该问题类型的先验示例的情况下，仍能做出准确的预测或响应，利用学到的泛化能力理解并处理新任务。

- **[思维链（Chain-of-Thought）](https://www.promptingguide.ai/techniques/cot)**：将多个 AI 响应关联起来，形成连贯且具有上下文意识的对话。它帮助 AI 把握讨论的主线，确保相关性和连续性。

- **[ReAct（Reason + Act）](https://www.promptingguide.ai/techniques/react)**：在这种方法中，AI 首先分析（推理）输入，然后确定最恰当的行动方案或响应。它将理解与决策结合起来。

> [!quote]- 英文原文
> - **[Zero-shot](https://www.promptingguide.ai/techniques/zeroshot), [Few-shot Learning](https://www.promptingguide.ai/techniques/fewshot)**: Enables the model to make accurate predictions or responses with minimal to no prior examples of the specific problem type, understanding and acting on new tasks using learned generalizations.
>
> - **[Chain-of-Thought](https://www.promptingguide.ai/techniques/cot)**: Links multiple AI responses to create a coherent and contextually aware conversation. It helps the AI maintain the thread of the discussion, ensuring relevance and continuity.
>
> - **[ReAct (Reason + Act)](https://www.promptingguide.ai/techniques/react)**: In this method, the AI first analyzes (reasons about) the input, then determines the most appropriate course of action or response. It combines understanding with decision-making.

#### 微软 Guidance（Microsoft Guidance）

- **[提示词创建与优化框架](https://github.com/microsoft/guidance)**：Microsoft 提供了一种结构化的方法来开发和改进提示词。该框架指导用户创建有效的提示词，使 AI 模型给出期望的响应，并优化交互的清晰度和效率。

> [!quote]- 英文原文
> - **[Framework for Prompt Creation and Optimization](https://github.com/microsoft/guidance)**: Microsoft offers a structured approach to developing and refining prompts. This framework guides users in creating effective prompts that elicit the desired responses from AI models, optimizing the interaction for clarity and efficiency.

## 词元（Tokens）

词元（token）在 AI 模型处理文本的方式中至关重要，它就像一座桥梁，把（我们所理解的）单词转换为 AI 模型可以处理的格式。这种转换分两个阶段进行：输入时单词被转换为 token，而在输出时这些 token 又被转换回单词。

> [!quote]- 英文原文
> Tokens are essential in how AI models process text, acting as a bridge that converts words (as we understand them) into a format that AI models can process.
> This conversion occurs in two stages: words are transformed into tokens upon input, and these tokens are then converted back into words in the output.

分词（tokenization）——将文本拆分为 token 的过程——是 AI 模型理解和处理语言的基础。AI 模型使用这种分词后的格式来理解并响应提示词。

> [!quote]- 英文原文
> Tokenization, the process of breaking down text into tokens, is fundamental to how AI models comprehend and process language.
> The AI model works with this tokenized format to understand and respond to prompts.

为了更好地理解 token，可以把它们看作单词的组成部分。通常，一个 token 大约代表一个单词的四分之三。例如，莎士比亚的全部作品总计约 90 万个单词，换算下来大约是 120 万个 token。

> [!quote]- 英文原文
> To better understand tokens, think of them as portions of words.
> Typically, a token represents about three-quarters of a word.
> For instance, the complete works of Shakespeare, totaling roughly 900,000 words, would translate to around 1.2 million tokens.

可以在 [OpenAI Tokenizer UI](https://platform.openai.com/tokenizer) 中试一试，看看单词是如何转换为 token 的。

> [!quote]- 英文原文
> Experiment with the [OpenAI Tokenizer UI](https://platform.openai.com/tokenizer) to see how words are converted into tokens.

Token 在 AI 处理中的技术作用之外还有实际影响，尤其是在计费和模型能力方面：

- 计费：AI 模型服务通常按 token 用量计费。输入（提示词）和输出（响应）都会计入 token 总数，因此较短的提示词更具成本效益。

- 模型限制：不同的 AI 模型具有不同的 token 限制，这定义了它们的“上下文窗口”——即一次能够处理的最大信息量。例如，GPT-3 的限制是 4K token，而 Claude 2 和 Meta Llama 2 等其他模型的限制为 100K token，一些研究模型则可以处理多达 100 万个 token。

- 上下文窗口：模型的 token 限制决定了它的上下文窗口。超过该限制的输入不会被模型处理。关键是只发送处理所需的最小有效信息集。例如，在询问《哈姆雷特》时，无需包含莎士比亚其他所有作品的 token。

- 响应元数据：AI 模型响应的元数据包括所用的 token 数量，这是管理用量和成本的重要信息。

> [!quote]- 英文原文
> Tokens have practical implications beyond their technical role in AI processing, especially regarding billing and model capabilities:
>
> - Billing: AI model services often bill based on token usage. Both the input (prompt) and the output (response) contribute to the total token count, making shorter prompts more cost-effective.
>
> - Model Limits: Different AI models have varying token limits, defining their "context window" – the maximum amount of information they can process at a time. For example, GPT-3’s limit is 4K tokens, while other models like Claude 2 and Meta Llama 2 have limits of 100K tokens, and some research models can handle up to 1 million tokens.
>
> - Context Window: A model’s token limit determines its context window. Inputs exceeding this limit are not processed by the model. It’s crucial to send only the minimal effective set of information for processing. For example, when inquiring about "Hamlet," there’s no need to include tokens from all of Shakespeare’s other works.
>
> - Response Metadata: The metadata of a response from an AI model includes the number of tokens used, a vital piece of information for managing usage and costs.

**来源**：[Prompts](https://docs.spring.io/spring-ai/reference/prompts/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
