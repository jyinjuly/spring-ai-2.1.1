---
title: 使用多个聊天模型
source: https://docs.spring.io/spring-ai/reference/chatclient/multiple-models.html
source_title: Working with Multiple Chat Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 使用多个聊天模型（Working with Multiple Chat Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

在单个应用中，你可能需要在以下几种场景中使用多个聊天模型：

- 针对不同类型的任务使用不同的模型（例如，用功能强大的模型处理复杂推理，用更快、更便宜的模型处理较简单的任务）

- 在一个模型服务不可用时实现回退机制

- 对不同的模型或配置进行 A/B 测试

- 根据用户的偏好为其提供模型选择

- 组合使用专用模型（一个用于代码生成，另一个用于创意内容，等等）

> [!quote]- 英文原文
> There are several scenarios where you might need to work with multiple chat models in a single application:
>
> - Using different models for different types of tasks (e.g., a powerful model for complex reasoning and a faster, cheaper model for simpler tasks)
>
> - Implementing fallback mechanisms when one model service is unavailable
>
> - A/B testing different models or configurations
>
> - Providing users with a choice of models based on their preferences
>
> - Combining specialized models (one for code generation, another for creative content, etc.)

默认情况下，Spring AI 会自动配置单个 `ChatClient.Builder` bean。不过，你的应用可能需要使用多个聊天模型。可以按以下方式处理这种场景：

> [!quote]- 英文原文
> By default, Spring AI autoconfigures a single `ChatClient.Builder` bean. However, you may need to work with multiple chat models in your application. Here’s how to handle this scenario:

## 使用同一模型类型的多个 ChatClient（Multiple ChatClients with a Single Model Type）

本节介绍一个常见用例：你需要创建多个 ChatClient 实例，它们都使用相同的底层模型类型，但配置各不相同。你可以使用自动配置的 `ChatClient.Builder`，因为它的作用域是 prototype，这意味着每个注入点都会创建一个新实例：

> [!quote]- 英文原文
> This section covers a common use case where you need to create multiple ChatClient instances that all use the same underlying model type but with different configurations. You can use the auto-configured `ChatClient.Builder` as it is prototype-scoped, meaning a new instance is created for each injection point:

```java
@Configuration
class ChatClientConfig {

    @Bean
    ChatClient defaultChatClient(ChatClient.Builder builder) {
        return builder.build();
    }

    @Bean
    ChatClient customChatClient(ChatClient.Builder builder) {
        return builder.defaultSystem("You are a helpful assistant.").build();
    }
}
```

## 面向不同模型类型的 ChatClient（ChatClients for Different Model Types）

在使用多个 AI 模型时，你可能会想通过 `ChatClient.create(chatModel)` 或 `ChatClient.builder(chatModel)` 来定义独立的 `ChatClient` bean。然而，这样做会绕过自动配置的 `ChatClient.Builder`，这意味着可观测性和 `ChatClientBuilderCustomizer` bean 都会被忽略。

> [!quote]- 英文原文
> When working with multiple AI models, you might be tempted to define separate `ChatClient` beans by using `ChatClient.create(chatModel)` or `ChatClient.builder(chatModel)`. However, doing so bypasses the auto-configured `ChatClient.Builder`, which means observability and `ChatClientBuilderCustomizer` beans are ignored.

为了保留可观测性和定制器，你应当注入 `ChatClientBuilderConfigurer` 来创建自定义 builder。`ChatClientBuilderConfigurer` 会应用所有已注册的 `ChatClientBuilderCustomizer` bean 并接入可观测性，这与自动配置内部所做的工作一致。

> [!quote]- 英文原文
> To retain observability and customizers, you should inject `ChatClientBuilderConfigurer` to create custom builders. The `ChatClientBuilderConfigurer` applies all registered `ChatClientBuilderCustomizer` beans and wires up observability, mirroring what the auto-configuration does internally.

当应用上下文中存在多个 `ChatModel` bean 时，Spring 无法无歧义地解析自动配置的 `ChatClient.Builder` bean 的 `ChatModel` 依赖。要解决这个问题，你可以将其中一个 `ChatClient` bean 标记为 `@Primary`。如果这些 `ChatModel` bean 是由你手动定义的，你可能还需要将其中一个 `ChatModel` bean 标记为 `@Primary`；或者，你也可以定义自己的 `ChatClient.Builder` bean 来覆盖自动配置的那个。

> [!quote]- 英文原文
> When multiple `ChatModel` beans are present in the application context, Spring cannot resolve the `ChatModel` dependency of the auto-configured `ChatClient.Builder` bean without ambiguity. To resolve this, you can mark one of your `ChatClient` beans as `@Primary`. You may also need to mark one of your `ChatModel` beans as `@Primary` if you are defining them manually, or alternatively, define your own `ChatClient.Builder` bean to override the auto-configured one.

```java
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.ToolCallingAdvisor;
import org.springframework.ai.chat.client.advisor.observation.AdvisorObservationConvention;
import org.springframework.ai.chat.client.observation.ChatClientObservationConvention;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.chat.client.autoconfigure.ChatClientBuilderConfigurer;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class ChatClientConfig {

    @Bean
    @Primary
    public ChatClient openAiChatClient(OpenAiChatModel chatModel, ChatClientBuilderConfigurer configurer,
            ObjectProvider<ObservationRegistry> observationRegistry,
            ObjectProvider<ChatClientObservationConvention> chatClientObservationConvention,
            ObjectProvider<AdvisorObservationConvention> advisorObservationConvention,
            ObjectProvider<ToolCallingAdvisor.Builder<?>> toolCallingAdvisorBuilder) {
        return buildChatClient(chatModel, configurer, observationRegistry,
                chatClientObservationConvention, advisorObservationConvention, toolCallingAdvisorBuilder);
    }

    @Bean
    public ChatClient anthropicChatClient(AnthropicChatModel chatModel, ChatClientBuilderConfigurer configurer,
            ObjectProvider<ObservationRegistry> observationRegistry,
            ObjectProvider<ChatClientObservationConvention> chatClientObservationConvention,
            ObjectProvider<AdvisorObservationConvention> advisorObservationConvention,
            ObjectProvider<ToolCallingAdvisor.Builder<?>> toolCallingAdvisorBuilder) {
        return buildChatClient(chatModel, configurer, observationRegistry,
                chatClientObservationConvention, advisorObservationConvention, toolCallingAdvisorBuilder);
    }

    private ChatClient buildChatClient(ChatModel chatModel, ChatClientBuilderConfigurer configurer,
            ObjectProvider<ObservationRegistry> observationRegistry,
            ObjectProvider<ChatClientObservationConvention> chatClientObservationConvention,
            ObjectProvider<AdvisorObservationConvention> advisorObservationConvention,
            ObjectProvider<ToolCallingAdvisor.Builder<?>> toolCallingAdvisorBuilder) {
        ChatClient.Builder builder = ChatClient.builder(chatModel,
                observationRegistry.getIfUnique(() -> ObservationRegistry.NOOP),
                chatClientObservationConvention.getIfUnique(),
                advisorObservationConvention.getIfUnique(),
                toolCallingAdvisorBuilder.getIfAvailable());
        return configurer.configure(builder).build();
    }
}
```

然后，你可以使用 `@Qualifier` 注解将这些 bean 注入应用组件：

> [!quote]- 英文原文
> You can then inject these beans into your application components using the `@Qualifier` annotation:

```java
@Configuration
public class ChatClientExample {

    @Bean
    CommandLineRunner cli(
            @Qualifier("openAiChatClient") ChatClient openAiChatClient,
            @Qualifier("anthropicChatClient") ChatClient anthropicChatClient) {

        return args -> {
            var scanner = new Scanner(System.in);
            ChatClient chat;

            // Model selection
            System.out.println("\nSelect your AI model:");
            System.out.println("1. OpenAI");
            System.out.println("2. Anthropic");
            System.out.print("Enter your choice (1 or 2): ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                chat = openAiChatClient;
                System.out.println("Using OpenAI model");
            } else {
                chat = anthropicChatClient;
                System.out.println("Using Anthropic model");
            }

            // Use the selected chat client
            System.out.print("\nEnter your question: ");
            String input = scanner.nextLine();
            String response = chat.prompt(input).call().content();
            System.out.println("ASSISTANT: " + response);

            scanner.close();
        };
    }
}
```

## 多个 OpenAI 兼容的 API 端点（Multiple OpenAI-Compatible API Endpoints）

你可以使用各自的 builder 创建多个 `OpenAiChatModel` 实例，以连接不同的 OpenAI 兼容 API。当你需要与多个提供方交互时，这尤其有用。

> [!quote]- 英文原文
> You can create multiple `OpenAiChatModel` instances using their builders to connect to different OpenAI-compatible APIs. This is particularly useful when you need to work with multiple providers.

```java
@Service
public class MultiModelService {

    private static final Logger logger = LoggerFactory.getLogger(MultiModelService.class);

    public void multiClientFlow() {
        try {
            // An OpenAiChatModel for Groq
            OpenAiChatModel groqModel = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                    .baseUrl("https://api.groq.com/openai/v1")
                    .apiKey(System.getenv("GROQ_API_KEY"))
                    .model("openai/gpt-oss-120b")
                    .build())
                .build();

            // An OpenAiChatModel for OpenAI
            OpenAiChatModel openAiModel = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                    .baseUrl("https://api.openai.com/v1")
                    .apiKey(System.getenv("OPENAI_API_KEY"))
                    .model("gpt-5.4-mini")
                    .build())
                .build();

            // Simple prompt for both models
            String prompt = "What is the capital of France?";

            String groqResponse = ChatClient.builder(groqModel).build().prompt(prompt).call().content();
            String openAiResponse = ChatClient.builder(openAiModel).build().prompt(prompt).call().content();

            logger.info("Groq response: {}", groqResponse);
            logger.info("OpenAI response: {}", openAiResponse);
        }
        catch (Exception e) {
            logger.error("Error in multi-client flow", e);
        }
    }
}
```

**来源**：[Working with Multiple Chat Models](https://docs.spring.io/spring-ai/reference/chatclient/multiple-models.html) · Spring AI 2.1.1 · 译于 2026-12-20
