---
title: 工具参数增强
source: https://docs.spring.io/spring-ai/reference/tools/argument-augmentation.html
source_title: Tool Argument Augmentation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工具参数增强（Tool Argument Augmentation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 提供了一个实用工具，可以动态地为工具输入 schema 增加额外参数。这样一来，你无需修改底层工具的实现，就能从模型那里捕获额外信息——例如推理过程、置信度或元数据。模型看到的是增强后的 schema，并会填写这些额外字段；你的代码通过一个 consumer 接收它们；而原始工具收到的仍然只是它预期的参数，没有任何变化。

> [!quote]- 英文原文
> Spring AI provides a utility for dynamic augmentation of tool input schemas with additional arguments. This lets you capture extra information from the model — such as reasoning, confidence, or metadata — without modifying the underlying tool implementation. The model sees the augmented schema and fills in the extra fields; your code receives them via a consumer; the original tool receives only its expected arguments, unchanged.

常见用例：

- **内部思考 / 推理** —— 在执行工具之前捕获模型的分步推理过程。

- **记忆增强** —— 提取洞见并存入长期记忆。

- **分析与跟踪** —— 收集元数据、用户意图或使用模式。

- **多智能体协调** —— 传递智能体标识符或协调信号。

> [!quote]- 英文原文
> Common use cases:
>
> - **Inner thinking / reasoning** — capture the model’s step-by-step reasoning before executing a tool.
>
> - **Memory enhancement** — extract insights to store in long-term memory.
>
> - **Analytics & tracking** — collect metadata, user intent, or usage patterns.
>
> - **Multi-agent coordination** — pass agent identifiers or coordination signals.

![工具参数增强](<assets/Tool Argument Augmentation 01.png>)

*图 1 — 工具参数增强（Tool Argument Augmentation）*

## 快速开始（Quick Start）

将增强参数定义为一个 Java record：

> [!quote]- 英文原文
> Define the augmented arguments as a Java record:

```java
public record AgentThinking(
    @ToolParam(description = "Your reasoning for calling this tool", required = true)
    String innerThought,

    @ToolParam(description = "Confidence level (low, medium, high)", required = false)
    String confidence
) {}
```

使用 `AugmentedToolCallbackProvider` 包装你的工具：

> [!quote]- 英文原文
> Wrap your tools with `AugmentedToolCallbackProvider`:

[augmentedToolCallbackProvider](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolArgumentAugmentationTest.augmentedToolCallbackProvider)  ^8fm8r1

```java
AugmentedToolCallbackProvider<AgentThinking> provider = AugmentedToolCallbackProvider
    .<AgentThinking>builder()
    .toolObject(new WeatherTools())     // wrap the original tools
    .argumentType(AgentThinking.class)  // augmentation schema type
    .argumentConsumer(event -> {        // receives the augmented arguments; required
        AgentThinking thinking = event.arguments();
        log.info("Tool: {} | Reasoning: {}", event.toolDefinition().name(), thinking.innerThought());
    })
    .removeExtraArgumentsAfterProcessing(true)
    .build();

ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultTools(provider)
    .build();
```

LLM 看到的是包含你额外字段的增强后 schema。你的 consumer 会收到 `AgentThinking` record；原始工具只接收它预期的参数。

> [!quote]- 英文原文
> The LLM sees the augmented schema with your additional fields. Your consumer receives the `AgentThinking` record; the original tool receives only its expected arguments.

## 核心组件（Core Components）

- `AugmentedToolCallbackProvider<T>` —— 包装工具对象或 provider，并用指定的 record 类型增强所有工具。

- `AugmentedToolCallback<T>` —— 包装单个 `ToolCallback` 实例。

- `AugmentedArgumentEvent<T>` —— 包含供消费者使用的 `toolDefinition()`、`rawInput()` 和 `arguments()`。

- `ToolInputSchemaAugmenter` —— 用于操作 schema 的底层实用工具。

> [!quote]- 英文原文
> - `AugmentedToolCallbackProvider<T>` — wraps tool objects or providers, augmenting all tools with the specified record type.
>
> - `AugmentedToolCallback<T>` — wraps individual `ToolCallback` instances.
>
> - `AugmentedArgumentEvent<T>` — contains `toolDefinition()`, `rawInput()`, and `arguments()` for consumers.
>
> - `ToolInputSchemaAugmenter` — low-level utility for schema manipulation.

`AugmentedToolCallbackProvider` 的 `removeExtraArgumentsAfterProcessing` 选项（默认为 `true`）控制是否将增强参数传递给原始工具；`AugmentedToolCallback` 的构造函数要求提供该选项。如果工具可以忽略额外字段，并且你希望这些字段保留在输入中，请将它设为 `false`。

> [!quote]- 英文原文
> The `removeExtraArgumentsAfterProcessing` option of `AugmentedToolCallbackProvider` (default `true`) controls whether augmented arguments are passed to the original tool; the `AugmentedToolCallback` constructor requires it. Set it to `false` if the tool can ignore extra fields and you want them preserved in the input.

**来源**：[Tool Argument Augmentation](https://docs.spring.io/spring-ai/reference/tools/argument-augmentation.html) · Spring AI 2.1.1 · 译于 2026-12-20
