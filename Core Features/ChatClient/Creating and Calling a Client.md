---
title: 创建与调用 ChatClient
source: https://docs.spring.io/spring-ai/reference/chatclient/basics.html
source_title: Creating and Calling a ChatClient
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 创建与调用 ChatClient（Creating and Calling a ChatClient）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 创建 ChatClient（Creating a ChatClient）

`ChatClient` 通过 `ChatClient.Builder` 对象创建。对于任何 [[Chat Models|ChatModel]]，你都可以通过 Spring Boot 自动配置获得一个自动配置好的 `ChatClient.Builder` 实例，也可以通过编程方式自行创建。

> [!quote]- 英文原文
> The `ChatClient` is created using a `ChatClient.Builder` object. You can obtain an autoconfigured `ChatClient.Builder` instance for any [[Chat Models|ChatModel]] Spring Boot autoconfiguration or create one programmatically.

### 使用自动配置的 ChatClient.Builder（Using an autoconfigured ChatClient.Builder）

在最简单的用例中，Spring AI 提供 Spring Boot 自动配置，创建一个 prototype 作用域的 `ChatClient.Builder` bean 供你注入到自己的类中。下面是一个简单的示例，展示如何针对一个简单的用户请求获取 `String` 响应。

> [!quote]- 英文原文
> In the most simple use case, Spring AI provides Spring Boot autoconfiguration, creating a prototype `ChatClient.Builder` bean for you to inject into your class. Here is a simple example of retrieving a `String` response to a simple user request.

```java
@RestController
class MyController {

    private final ChatClient chatClient;

    public MyController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/ai")
    String generation(String userInput) {
        return this.chatClient.prompt()
            .user(userInput)
            .call()
            .content();
    }
}
```

在这个简单的示例中，用户输入设置了用户消息的内容。`call()` 方法向 AI 模型发送请求，`content()` 方法则把 AI 模型的响应作为 `String` 返回。

> [!quote]- 英文原文
> In this simple example, the user input sets the contents of the user message. The `call()` method sends a request to the AI model, and the `content()` method returns the AI model’s response as a `String`.

> [!tip] 提示
> 自动配置的 builder 只绑定到一个 `ChatModel` bean。如果要使用多个模型或多个提供方，请参阅[[Working with Multiple Chat Models|使用多个聊天模型]]。

> [!quote]- 英文原文
> The auto-configured builder is bound to one `ChatModel` bean. To use several models, or several providers, see [[Working with Multiple Chat Models]].

## ChatClient 的 fluent API（ChatClient Fluent API）

`ChatClient` 的 fluent API 允许你通过三种不同的方式创建提示词，只需使用重载的 `prompt` 方法来启动 fluent API：

- `prompt()`：这个无参方法让你开始使用 fluent API，可以逐步构建提示词中的用户、系统及其他部分。

- `prompt(Prompt prompt)`：此方法接受一个 `Prompt` 参数，用于传入你使用 Prompt 的非 fluent API 创建的 `Prompt` 实例。

- `prompt(String content)`：这是一个与前一个重载类似的便捷方法。它接受用户的文本内容。

> [!quote]- 英文原文
> The `ChatClient` fluent API allows you to create a prompt in three distinct ways using an overloaded `prompt` method to initiate the fluent API:
>
> - `prompt()`: This method with no arguments lets you start using the fluent API, allowing you to build up user, system, and other parts of the prompt.
>
> - `prompt(Prompt prompt)`: This method accepts a `Prompt` argument, letting you pass in a `Prompt` instance that you have created using the Prompt’s non-fluent APIs.
>
> - `prompt(String content)`: This is a convenience method similar to the previous overload. It takes the user’s text content.

## 提示词模板（Prompt Templates）

`ChatClient` 的 fluent API 允许你以模板的形式提供用户文本和系统文本，其中的变量会在运行时被替换。

> [!quote]- 英文原文
> The `ChatClient` fluent API lets you provide user and system text as templates with variables that are replaced at runtime.

```java
String answer = ChatClient.create(chatModel).prompt()
    .user(u -> u
            .text("Tell me the names of 5 movies whose soundtrack was composed by {composer}")
            .param("composer", "John Williams"))
    .call()
    .content();
```

在内部，ChatClient 使用 `PromptTemplate` 类来处理用户文本和系统文本，并依赖给定的 `TemplateRenderer` 实现，用运行时提供的值替换变量。默认情况下，Spring AI 使用 `StTemplateRenderer` 实现，它基于 Terence Parr 开发的开源 [StringTemplate](https://www.stringtemplate.org/) 引擎。

> [!quote]- 英文原文
> Internally, the ChatClient uses the `PromptTemplate` class to handle the user and system text and replace the variables with the values provided at runtime relying on a given `TemplateRenderer` implementation. By default, Spring AI uses the `StTemplateRenderer` implementation, which is based on the open-source [StringTemplate](https://www.stringtemplate.org/) engine developed by Terence Parr.

Spring AI 还提供了 `NoOpTemplateRenderer`，用于不需要进行任何模板处理的场景。

> [!quote]- 英文原文
> Spring AI also provides a `NoOpTemplateRenderer` for cases where no template processing is desired.

> [!note] 说明
> 直接在 `ChatClient` 上（通过 `.templateRenderer()`）配置的 `TemplateRenderer` 仅适用于在 `ChatClient` 构建器链中直接定义的提示词内容（例如通过 `.user()`、`.system()`）。它**不会**影响 [[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|Advisors]]（如 `QuestionAnswerAdvisor`）内部使用的模板，这些 advisor 有各自的模板定制机制（参见[[Retrieval Augmented Generation#自定义模板（Custom Template）|自定义 Advisor 模板]]）。

> [!quote]- 英文原文
> The `TemplateRenderer` configured directly on the `ChatClient` (via `.templateRenderer()`) applies only to the prompt content defined directly in the `ChatClient` builder chain (e.g., via `.user()`, `.system()`). It does **not** affect templates used internally by [[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|Advisors]] like `QuestionAnswerAdvisor`, which have their own template customization mechanisms (see [[Retrieval Augmented Generation#自定义模板（Custom Template）|Custom Advisor Templates]]).

如果你更愿意使用其他模板引擎，可以直接向 ChatClient 提供 `TemplateRenderer` 接口的自定义实现。你也可以继续使用默认的 `StTemplateRenderer`，只是采用自定义配置。

> [!quote]- 英文原文
> If you’d rather use a different template engine, you can provide a custom implementation of the `TemplateRenderer` interface directly to the ChatClient. You can also keep using the default `StTemplateRenderer`, but with a custom configuration.

例如，默认情况下，模板变量由 `{}` 语法标识。如果你打算在提示词中包含 JSON，可能希望使用不同的语法，以避免与 JSON 语法冲突。例如，可以使用 `<` 和 `>` 作为分隔符。

> [!quote]- 英文原文
> For example, by default, template variables are identified by the `{}` syntax. If you’re planning to include JSON in your prompt, you might want to use a different syntax to avoid conflicts with JSON syntax. For example, you can use the `<` and `>` delimiters.

```java
String answer = ChatClient.create(chatModel).prompt()
    .user(u -> u
            .text("Tell me the names of 5 movies whose soundtrack was composed by <composer>")
            .param("composer", "John Williams"))
    .templateRenderer(StTemplateRenderer.builder().startDelimiterToken('<').endDelimiterToken('>').build())
    .call()
    .content();
```

**来源**：[Creating and Calling a ChatClient](https://docs.spring.io/spring-ai/reference/chatclient/basics.html) · Spring AI 2.1.1 · 译于 2026-12-20
