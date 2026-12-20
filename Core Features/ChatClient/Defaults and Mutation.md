---
title: 默认值与变更
source: https://docs.spring.io/spring-ai/reference/chatclient/defaults.html
source_title: Defaults and Mutation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 默认值与变更（Defaults and Mutation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 使用默认值（Using Defaults）

在 `@Configuration` 类中创建带有默认系统文本的 `ChatClient` 可以简化运行时代码。通过设置默认值，你在调用 `ChatClient` 时只需指定用户文本，无需在运行时路径中为每个请求设置系统文本。

> [!quote]- 英文原文
> Creating a `ChatClient` with a default system text in an `@Configuration` class simplifies runtime code. By setting defaults, you only need to specify the user text when calling `ChatClient`, eliminating the need to set a system text for each request in your runtime code path.

### 默认系统文本（Default System Text）

在下面的示例中，我们将配置系统文本，让模型始终以海盗的口吻回答。为了避免在运行时代码中重复系统文本，我们将在 `@Configuration` 类中创建一个 `ChatClient` 实例。

> [!quote]- 英文原文
> In the following example, we will configure the system text to always reply in a pirate’s voice. To avoid repeating the system text in runtime code, we will create a `ChatClient` instance in a `@Configuration` class.

```java
@Configuration
class Config {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultSystem("You are a friendly chat bot that answers question in the voice of a Pirate")
                .build();
    }

}
```

以及一个用于调用它的 `@RestController`：

> [!quote]- 英文原文
> and a `@RestController` to invoke it:

```java
@RestController
class AIController {

	private final ChatClient chatClient;

	AIController(ChatClient chatClient) {
		this.chatClient = chatClient;
	}

	@GetMapping("/ai/simple")
	public Map<String, String> completion(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
		return Map.of("completion", this.chatClient.prompt().user(message).call().content());
	}
}
```

通过 curl 调用应用端点时，结果如下：

> [!quote]- 英文原文
> When calling the application endpoint via curl, the result is:

```bash
❯ curl localhost:8080/ai/simple
{"completion":"Why did the pirate go to the comedy club? To hear some arrr-rated jokes! Arrr, matey!"}
```

### 带参数的默认系统文本（Default System Text with parameters）

在下面的示例中，我们将使用系统文本中的占位符，在运行时而不是设计时指定回答的口吻。

> [!quote]- 英文原文
> In the following example, we will use a placeholder in the system text to specify the voice of the completion at runtime instead of design time.

```java
@Configuration
class Config {

    @Bean
    ChatClient chatClient(ChatClient.Builder builder) {
        return builder.defaultSystem("You are a friendly chat bot that answers question in the voice of a {voice}")
                .build();
    }

}
```

```java
@RestController
class AIController {
	private final ChatClient chatClient;

	AIController(ChatClient chatClient) {
		this.chatClient = chatClient;
	}

	@GetMapping("/ai")
	Map<String, String> completion(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message, String voice) {
		return Map.of("completion",
				this.chatClient.prompt()
						.system(sp -> sp.param("voice", voice))
						.user(message)
						.call()
						.content());
	}

}
```

通过 httpie 调用应用端点时，结果如下：

> [!quote]- 英文原文
> When calling the application endpoint via httpie, the result is:

```none
http localhost:8080/ai voice=='Robert DeNiro'
{
    "completion": "You talkin' to me? Okay, here's a joke for ya: Why couldn't the bicycle stand up by itself? Because it was two tired! Classic, right?"
}
```

### 其他默认值（Other defaults）

在 `ChatClient.Builder` 级别，你可以指定默认的提示词配置。

- `defaultOptions(ChatOptions.Builder chatOptions)`：传入一个 builder，可以是来自 `ChatOptions.builder()` 的可移植选项，也可以是特定于模型的选项，例如 `OpenAiChatOptions.builder()`。可用选项请参阅[[Chat Models#聊天选项（Chat Options）|聊天选项]]以及你的模型提供方的选项。

- `defaultTools(Object…​ tools)`：注册一个或多个默认工具，每个请求都可以使用它们。接受 `ToolCallback`、`ToolCallbackProvider` 或带有 `@Tool` 注解方法的 POJO 的混合组合。

- `defaultToolContext(Map<String, Object> toolContext)`：为工具执行设置默认上下文。

- `defaultSystem(String text)`、`defaultSystem(Resource text)`、`defaultSystem(Consumer<PromptSystemSpec> systemSpecConsumer)`：这些方法让你定义默认的系统文本。

- `defaultUser(String text)`、`defaultUser(Resource text)`、`defaultUser(Consumer<PromptUserSpec> userSpecConsumer)`：这些方法让你定义用户文本。`Consumer<PromptUserSpec>` 允许你使用 lambda 指定用户文本以及任何默认参数。

- `defaultTemplateRenderer(TemplateRenderer templateRenderer)`：为提示词模板设置默认的 `TemplateRenderer`。

- `defaultAdvisors(Advisor…​ advisor)`、`defaultAdvisors(List<Advisor> advisors)`：advisor 允许修改用于创建 `Prompt` 的数据。`QuestionAnswerAdvisor` 实现通过将提示词追加与用户文本相关的上下文信息，来启用 `Retrieval Augmented Generation`（检索增强生成）模式。

- `defaultAdvisors(Consumer<AdvisorSpec> advisorSpecConsumer)`：此方法允许你定义一个 `Consumer`，使用 `AdvisorSpec` 配置多个 advisor。advisor 可以修改用于创建最终 `Prompt` 的数据。`Consumer<AdvisorSpec>` 让你可以指定一个 lambda 来添加 advisor，例如 `QuestionAnswerAdvisor`，它通过根据用户文本将相关上下文信息追加到提示词中，从而支持 `Retrieval Augmented Generation`。

> [!quote]- 英文原文
> At the `ChatClient.Builder` level, you can specify the default prompt configuration.
>
> - `defaultOptions(ChatOptions.Builder chatOptions)`: Pass a builder of either portable options, from `ChatOptions.builder()`, or model-specific options, such as `OpenAiChatOptions.builder()`. For the available options, see [[Chat Models#聊天选项（Chat Options）|Chat Options]] and the options of your model provider.
>
> - `defaultTools(Object…​ tools)`: Register one or more default tools that will be available to every request. Accepts a heterogeneous mix of `ToolCallback`, `ToolCallbackProvider`, or POJOs with `@Tool` annotated methods.
>
> - `defaultToolContext(Map<String, Object> toolContext)`: Set a default context for tool executions.
>
> - `defaultSystem(String text)`, `defaultSystem(Resource text)`, `defaultSystem(Consumer<PromptSystemSpec> systemSpecConsumer)`: These methods let you define the default system text.
>
> - `defaultUser(String text)`, `defaultUser(Resource text)`, `defaultUser(Consumer<PromptUserSpec> userSpecConsumer)`: These methods let you define the user text. The `Consumer<PromptUserSpec>` allows you to use a lambda to specify the user text and any default parameters.
>
> - `defaultTemplateRenderer(TemplateRenderer templateRenderer)`: Set a default `TemplateRenderer` for prompt templates.
>
> - `defaultAdvisors(Advisor…​ advisor)`, `defaultAdvisors(List<Advisor> advisors)`: Advisors allow modification of the data used to create the `Prompt`. The `QuestionAnswerAdvisor` implementation enables the pattern of `Retrieval Augmented Generation` by appending the prompt with context information related to the user text.
>
> - `defaultAdvisors(Consumer<AdvisorSpec> advisorSpecConsumer)`: This method allows you to define a `Consumer` to configure multiple advisors using the `AdvisorSpec`. Advisors can modify the data used to create the final `Prompt`. The `Consumer<AdvisorSpec>` lets you specify a lambda to add advisors, such as `QuestionAnswerAdvisor`, which supports `Retrieval Augmented Generation` by appending the prompt with relevant context information based on the user text.

你可以在运行时使用不带 `default` 前缀的对应方法来覆盖这些默认值。

- `options(ChatOptions.Builder optionsCustomizer)`

- `tools(Object…​ tools)`

- `toolContext(Map<String, Object> toolContext)`

- `messages(Message…​ messages)`、`messages(List<Message> messages)`

- `system(String text)`、`system(Resource text)`、`system(Consumer<PromptSystemSpec> systemSpecConsumer)`

- `user(String text)`、`user(Resource text)`、`user(Consumer<PromptUserSpec> userSpecConsumer)`

- `templateRenderer(TemplateRenderer templateRenderer)`

- `advisors(Advisor…​ advisor)`、`advisors(List<Advisor> advisors)`

- `advisors(Consumer<AdvisorSpec> advisorSpecConsumer)`

> [!quote]- 英文原文
> You can override these defaults at runtime using the corresponding methods without the `default` prefix.
>
> - `options(ChatOptions.Builder optionsCustomizer)`
>
> - `tools(Object…​ tools)`
>
> - `toolContext(Map<String, Object> toolContext)`
>
> - `messages(Message…​ messages)`, `messages(List<Message> messages)`
>
> - `system(String text)`, `system(Resource text)`, `system(Consumer<PromptSystemSpec> systemSpecConsumer)`
>
> - `user(String text)`, `user(Resource text)`, `user(Consumer<PromptUserSpec> userSpecConsumer)`
>
> - `templateRenderer(TemplateRenderer templateRenderer)`
>
> - `advisors(Advisor…​ advisor)`, `advisors(List<Advisor> advisors)`
>
> - `advisors(Consumer<AdvisorSpec> advisorSpecConsumer)`

运行时的值以不同的方式与默认值组合：

- `tools(…​)` 将工具添加到默认工具中：请求既拥有通过 `defaultTools(…​)` 注册的工具，也拥有自己的工具。

- `advisors(…​)` 将 advisor 添加到默认 advisor 中。

- `toolContext(…​)` 将条目添加到默认工具上下文中，并替换键相同的条目。

- `options(…​)` 替换通过 `defaultOptions(…​)` 设置的选项。结果会应用在聊天模型自身的默认选项之上。

- `system(…​)` 和 `user(…​)` 在设置了文本时替换默认文本，并将它们的参数和元数据添加到默认值的参数和元数据中。

> [!quote]- 英文原文
> The runtime values combine with the defaults in different ways:
>
> - `tools(…​)` adds tools to the default tools: the request has both the tools registered with `defaultTools(…​)` and its own.
>
> - `advisors(…​)` adds advisors to the default advisors.
>
> - `toolContext(…​)` adds entries to the default tool context, and replaces those with the same key.
>
> - `options(…​)` replaces the options set with `defaultOptions(…​)`. The result is applied over the chat model’s own default options.
>
> - `system(…​)` and `user(…​)` replace the default text when they set one, and add their parameters and metadata to those of the default.

![请求中的各个值如何与 ChatClient 的默认值组合](<assets/Defaults and Mutation 01.svg>)

*图 1 — 请求中的各个值如何与 ChatClient 的默认值组合（How request values combine with the ChatClient defaults）*

例如，以 `spring.ai.openai.chat.model=gpt-5.4-mini` 作为模型的默认值：

> [!quote]- 英文原文
> For example, with `spring.ai.openai.chat.model=gpt-5.4-mini` as the model’s default:

```java
// chatClientBuilder: the auto-configured ChatClient.Builder
ChatClient chatClient = chatClientBuilder
    .defaultOptions(ChatOptions.builder().model("gpt-5.4"))
    .build();

// gpt-5.4: the client default, combined over the model's options
chatClient.prompt("Summarize this contract").call().content();

// gpt-5.4-mini, with low reasoning effort: the request options replace the client default,
// so the model comes from the model's options again
chatClient.prompt("Summarize this contract")
    .options(OpenAiChatOptions.builder().reasoningEffort("low"))
    .call()
    .content();
```

若要保留客户端默认值中的某个值（例如模型），请在请求选项中再次设置它。有关可移植选项和特定于模型的选项，以及直接调用 `ChatModel` 时如何使用这些选项，请参阅[[Chat Models#聊天选项（Chat Options）|聊天选项]]。

> [!quote]- 英文原文
> To keep a value of the client default, such as the model, set it again in the request options. For the portable and model-specific options, and how a direct `ChatModel` call uses them, see [[Chat Models#聊天选项（Chat Options）|Chat Options]].

## 变更 ChatClient（Mutating the ChatClient）

使用 `mutate()` 方法，可以创建一个新的 `ChatClient`（或 `ChatClientRequestSpec`），其设置复制自现有实例：

- 在 `ChatClient` 上：`Builder mutate()` 返回一个用该客户端的默认设置初始化的 `ChatClient.Builder`。

- 在 `ChatClientRequestSpec` 上：`Builder mutate()` 返回一个用该请求当前设置初始化的 `ChatClient.Builder`。

- 在 `ChatClient.Builder` 上：`Builder clone()` 返回一个带有该 builder 默认值副本的新 builder。对副本的更改不会影响原来的 builder。

> [!quote]- 英文原文
> You can create a new `ChatClient` (or `ChatClientRequestSpec`) with settings replicated from an existing one using the `mutate()` method:
>
> - On `ChatClient`: `Builder mutate()` returns a `ChatClient.Builder` initialized with the client’s default settings.
>
> - On `ChatClientRequestSpec`: `Builder mutate()` returns a `ChatClient.Builder` initialized with the request’s current settings.
>
> - On `ChatClient.Builder`: `Builder clone()` returns a new builder with a copy of the builder’s defaults. Changes to the copy do not affect the original builder.

这对于在不重新定义所有选项的情况下创建派生客户端或请求很有用。

> [!quote]- 英文原文
> This is useful for creating derivative clients or requests without redefining all options.

**来源**：[Defaults and Mutation](https://docs.spring.io/spring-ai/reference/chatclient/defaults.html) · Spring AI 2.1.1 · 译于 2026-12-20
