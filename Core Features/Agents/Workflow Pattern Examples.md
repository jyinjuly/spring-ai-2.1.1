---
title: 工作流模式示例
source: https://docs.spring.io/spring-ai/reference/agents/patterns.html
source_title: Workflow Pattern Examples
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工作流模式示例（Workflow Pattern Examples）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!note] 说明
> 这些示例使用 `ChatClient`。基于正在孵化的 [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]] API、使用 `GraphAgent` 构建的版本即将推出。

> [!quote]- 英文原文
> These examples use a `ChatClient`.
> A version built with `GraphAgent`, on the incubating [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]] API, is coming soon.

在最近的一篇研究论文 [Building Effective Agents](https://www.anthropic.com/research/building-effective-agents) 中，Anthropic 就如何构建高效的大语言模型（LLM）智能体分享了宝贵的见解。这项研究特别有意思的地方在于，它强调简洁性与可组合性，而非复杂的框架。让我们来探索如何借助 [[What is Spring AI|Spring AI]] 把这些原则转化为实际的实现。

> [!quote]- 英文原文
> In a recent research publication, [Building Effective Agents](https://www.anthropic.com/research/building-effective-agents), Anthropic shared valuable insights about building effective Large Language Model (LLM) agents.
> What makes this research particularly interesting is its emphasis on simplicity and composability over complex frameworks.
> Let’s explore how these principles translate into practical implementations using [[What is Spring AI|Spring AI]].

![Agent 系统](<assets/Workflow Pattern Examples 01.jpg>)

*图 1 — Agent 系统（Agent Systems）*

模式描述和图示均来自 Anthropic 的原始论文，而我们将重点介绍如何利用 Spring AI 的模型可移植性和结构化输出特性来实现这些模式。我们建议你先阅读原始论文。

> [!quote]- 英文原文
> While the pattern descriptions and diagrams are sourced from Anthropic’s original publication, we’ll focus on how to implement these patterns using Spring AI’s features for model portability and structured output.
> We recommend reading the original paper first.

spring-ai-examples 仓库中的 [agentic-patterns](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns) 目录包含后续所有示例的代码。

> [!quote]- 英文原文
> The [agentic-patterns](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns) directory in the spring-ai-examples repository contains all the code for the examples that follow.

> [!note] 说明
> 这些示例展示的是如何应用这些模式，而不是一个可以添加到应用程序中的库。如果你想在今天的 Spring AI 应用中直接使用现成的 agentic 构建块，请参阅 [[Agent Utils (Community)|Spring AI Agent Utils]]（社区）。

> [!quote]- 英文原文
> These are examples that show how to apply the patterns, not a library to add to an application.
> For ready-made agentic blocks that you can use in a Spring AI application today, see [[Agent Utils (Community)|Spring AI Agent Utils]] (community).

## 智能体系统（Agentic Systems）

该研究论文对两类智能体系统作出了重要的架构区分：

1. **工作流**：LLM 与工具通过预定义的代码路径进行编排的系统（例如规定式系统）

2. **智能体**：LLM 动态地自行决定其流程与工具使用的系统

> [!quote]- 英文原文
> 1. **Workflows**: Systems where LLMs and tools are orchestrated through predefined code paths (e.g., prescriptive systems)
>
> 2. **Agents**: Systems where LLMs dynamically direct their own processes and tool usage

关键洞察在于：尽管完全自主的智能体看起来很有吸引力，但对于定义明确的任务，工作流往往能提供更好的可预测性和一致性。这与企业对可靠性和可维护性的要求完全契合，而这两点对企业级场景至关重要。

> [!quote]- 英文原文
> The key insight is that while fully autonomous agents might seem appealing, workflows often provide better predictability and consistency for well-defined tasks.
> This aligns perfectly with enterprise requirements where reliability and maintainability are crucial.

接下来，让我们看看 Spring AI 如何通过五种基本模式来实现这些概念，每种模式都服务于特定的用例：

> [!quote]- 英文原文
> Let’s examine how Spring AI implements these concepts through five fundamental patterns, each serving specific use cases:

### 1. 链式工作流（[Chain Workflow](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/chain-workflow)）

> [!quote]- 英文原文
> ### 1. [Chain Workflow](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/chain-workflow)

链式工作流模式体现了这样一条原则：把复杂的任务拆解为更简单、更易管理的步骤。

> [!quote]- 英文原文
> The Chain Workflow pattern exemplifies the principle of breaking down complex tasks into simpler, more manageable steps.

![提示词链式工作流](<assets/Workflow Pattern Examples 02.png>)

*图 2 — 提示词链式工作流（Prompt Chaining Workflow）*

**何时使用：**
- 任务具有清晰的顺序步骤
- 当你愿意用延迟换取更高的准确度时
- 当每一步都基于上一步的输出继续构建时

> [!quote]- 英文原文
> **When to Use:**
> - Tasks with clear sequential steps
> - When you want to trade latency for higher accuracy
> - When each step builds on the previous step’s output

下面是 Spring AI 实现中的一个实际示例：

> [!quote]- 英文原文
> Here’s a practical example from Spring AI’s implementation:

```java
public class ChainWorkflow {
    private final ChatClient chatClient;
    private final String[] systemPrompts;

    public String chain(String userInput) {
        String response = userInput;
        for (String prompt : systemPrompts) {
            String input = String.format("{%s}\n {%s}", prompt, response);
            response = chatClient.prompt(input).call().content();
        }
        return response;
    }
}
```

这个实现体现了几个关键原则：

> [!quote]- 英文原文
> This implementation demonstrates several key principles:

- 每一步都有明确的职责

- 一步的输出成为下一步的输入

- 这条链易于扩展和维护

> [!quote]- 英文原文
> - Each step has a focused responsibility
>
> - Output from one step becomes input for the next
>
> - The chain is easily extensible and maintainable

### 2. 并行化工作流（[Parallelization Workflow](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/parallelization-workflow)）

> [!quote]- 英文原文
> ### 2. [Parallelization Workflow](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/parallelization-workflow)

LLM 可以同时处理多个任务，并通过编程方式汇总它们的输出。

> [!quote]- 英文原文
> LLMs can work simultaneously on tasks and have their outputs aggregated programmatically.

![并行化工作流](<assets/Workflow Pattern Examples 03.png>)

*图 3 — 并行化工作流（Parallelization Workflow）*

**何时使用：**
- 处理大量相似但相互独立的条目
- 需要多个独立视角的任务
- 当处理时间至关重要且任务可以并行化时

> [!quote]- 英文原文
> **When to Use:**
> - Processing large volumes of similar but independent items
> - Tasks requiring multiple independent perspectives
> - When processing time is critical and tasks are parallelizable

```java
List<String> parallelResponse = new ParallelizationWorkflow(chatClient)
    .parallel(
        "Analyze how market changes will impact this stakeholder group.",
        List.of(
            "Customers: ...",
            "Employees: ...",
            "Investors: ...",
            "Suppliers: ..."
        ),
        4
    );
```

### 3. 路由工作流（[Routing Workflow](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/routing-workflow)）

> [!quote]- 英文原文
> ### 3. [Routing Workflow](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/routing-workflow)

路由模式实现了智能的任务分发，能够针对不同类型的输入提供专门的处理。

> [!quote]- 英文原文
> The Routing pattern implements intelligent task distribution, enabling specialized handling for different types of input.

![路由工作流](<assets/Workflow Pattern Examples 04.png>)

*图 4 — 路由工作流（Routing Workflow）*

**何时使用：**
- 输入可分为不同类别的复杂任务
- 当不同输入需要专门的处理时
- 当分类可以准确完成时

> [!quote]- 英文原文
> **When to Use:**
> - Complex tasks with distinct categories of input
> - When different inputs require specialized processing
> - When classification can be handled accurately

```java
@Autowired
private ChatClient chatClient;

RoutingWorkflow workflow = new RoutingWorkflow(chatClient);

Map<String, String> routes = Map.of(
    "billing", "You are a billing specialist. Help resolve billing issues...",
    "technical", "You are a technical support engineer. Help solve technical problems...",
    "general", "You are a customer service representative. Help with general inquiries..."
);

String input = "My account was charged twice last week";
String response = workflow.route(input, routes);
```

### 4. 编排器-工作者（[Orchestrator-Workers](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/orchestrator-workers)）

> [!quote]- 英文原文
> ### 4. [Orchestrator-Workers](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/orchestrator-workers)

![编排工作流](<assets/Workflow Pattern Examples 05.png>)

*图 5 — 编排工作流（Orchestration Workflow）*

**何时使用：**
- 子任务无法预先预测的复杂任务
- 需要不同方法或视角的任务
- 需要自适应的问题求解的情形

> [!quote]- 英文原文
> **When to Use:**
> - Complex tasks where subtasks can’t be predicted upfront
> - Tasks requiring different approaches or perspectives
> - Situations needing adaptive problem-solving

```java
public class OrchestratorWorkersWorkflow {
    public WorkerResponse process(String taskDescription) {
        // 1. Orchestrator analyzes task and determines subtasks
        OrchestratorResponse orchestratorResponse = // ...

        // 2. Workers process subtasks in parallel
        List<String> workerResponses = // ...

        // 3. Results are combined into final response
        return new WorkerResponse(/*...*/);
    }
}
```

用法示例：

> [!quote]- 英文原文
> Usage Example:

```java
ChatClient chatClient = // ... initialize chat client
OrchestratorWorkersWorkflow workflow = new OrchestratorWorkersWorkflow(chatClient);

WorkerResponse response = workflow.process(
    "Generate both technical and user-friendly documentation for a REST API endpoint"
);

System.out.println("Analysis: " + response.analysis());
System.out.println("Worker Outputs: " + response.workerResponses());
```

### 5. 评估器-优化器（[Evaluator-Optimizer](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/evaluator-optimizer)）

> [!quote]- 英文原文
> ### 5. [Evaluator-Optimizer](https://github.com/spring-projects/spring-ai-examples/tree/main/agentic-patterns/evaluator-optimizer)

![评估器-优化器工作流](<assets/Workflow Pattern Examples 06.png>)

*图 6 — 评估器-优化器工作流（Evaluator-Optimizer Workflow）*

**何时使用：**
- 存在明确的评估标准
- 迭代优化能带来可衡量的价值
- 任务能从多轮评审中获益

> [!quote]- 英文原文
> **When to Use:**
> - Clear evaluation criteria exist
> - Iterative refinement provides measurable value
> - Tasks benefit from multiple rounds of critique

```java
public class EvaluatorOptimizerWorkflow {
    public RefinedResponse loop(String task) {
        Generation generation = generate(task, context);
        EvaluationResponse evaluation = evaluate(generation.response(), task);
        return new RefinedResponse(finalSolution, chainOfThought);
    }
}
```

用法示例：

> [!quote]- 英文原文
> Usage Example:

```java
ChatClient chatClient = // ... initialize chat client
EvaluatorOptimizerWorkflow workflow = new EvaluatorOptimizerWorkflow(chatClient);

RefinedResponse response = workflow.loop(
    "Create a Java class implementing a thread-safe counter"
);

System.out.println("Final Solution: " + response.solution());
System.out.println("Evolution: " + response.chainOfThought());
```

## Spring AI 的实现优势（Spring AI’s Implementation Advantages）

Spring AI 对这些模式的实现带来了多项优势，与 Anthropic 的建议不谋而合：

> [!quote]- 英文原文
> Spring AI’s implementation of these patterns offers several benefits that align with Anthropic’s recommendations:

### 模型可移植性（[[Chat Model Comparison|Model Portability]]）

> [!quote]- 英文原文
> ### [[Chat Model Comparison|Model Portability]]

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

### 结构化输出（[[Structured Output]]）

> [!quote]- 英文原文
> ### [[Structured Output]]

```java
EvaluationResponse response = chatClient.prompt(prompt)
    .call()
    .entity(EvaluationResponse.class);
```

### 一致的 API（[[ChatClient|Consistent API]]）

> [!quote]- 英文原文
> ### [[ChatClient|Consistent API]]

- 跨不同 LLM 提供方的统一接口

- 模型集成中对失败的模型调用进行重试（参见 [[Retry]]）

- 灵活的提示词管理

> [!quote]- 英文原文
> - Uniform interface across different LLM providers
>
> - Retries of failed model calls in the model integrations (see [[Retry]])
>
> - Flexible prompt management

## 最佳实践与建议（Best Practices and Recommendations）

- **从简单开始**

- 在增加复杂度之前，先使用基本的工作流

- 使用能满足需求的最简单模式

- 只在需要时才增加复杂度

- **为可靠性而设计**

- 实现明确的错误处理

- 尽可能使用类型安全的响应

- 在每一步都内置校验

- **权衡取舍**

- 平衡延迟与准确度

- 评估何时使用并行处理

- 在固定工作流与动态智能体之间做选择

> [!quote]- 英文原文
> - **Start Simple**
>
> - Begin with basic workflows before adding complexity
>
> - Use the simplest pattern that meets your requirements
>
> - Add sophistication only when needed
>
> - **Design for Reliability**
>
> - Implement clear error handling
>
> - Use type-safe responses where possible
>
> - Build in validation at each step
>
> - **Consider Trade-offs**
>
> - Balance latency vs. accuracy
>
> - Evaluate when to use parallel processing
>
> - Choose between fixed workflows and dynamic agents

## 进一步探索（Going Further）

这些模式可以与其他 Spring AI 特性结合，构建能力更强的智能体：

> [!quote]- 英文原文
> These patterns combine with other Spring AI features to build more capable agents:

- [[Agent Utils (Community)|Spring AI Agent Utils]]（社区）提供现成的 agentic 构建块：工具、Agent Skills、长期记忆、子智能体和循环控制，你可以把它们添加到 `ChatClient` 中。

- [[Session API|会话记忆]]在多次请求之间保留对话（包括工具调用），并在对话增长时对其进行压缩。

- [[Tool Calling|工具调用]]与 [[Model Context Protocol|MCP]]为智能体提供可执行的操作，这些操作定义为 Java 方法，或由 MCP 服务器提供。

- [[Tool Call Confirmation|工具调用确认]]会在工具调用运行之前请人批准。

- [[Recursive Advisors|递归 advisor]]让你可以把自己的循环（例如评估器-优化器循环）编写成 advisor。

- [[Agents|智能体]]列出了智能体的构建模块，以及基于这些模块构建的社区库。

> [!quote]- 英文原文
> - [[Agent Utils (Community)|Spring AI Agent Utils]] (community) provides ready-made agentic blocks: tools, Agent Skills, long-term memory, sub-agents and loop control that you add to a `ChatClient`.
>
> - [[Session API|Session memory]] keeps the conversation, including tool calls, across requests, and compacts it when it grows.
>
> - [[Tool Calling|Tool calling]] and [[Model Context Protocol|MCP]] give an agent actions to take, defined as Java methods or provided by MCP servers.
>
> - [[Tool Call Confirmation|Tool call confirmation]] asks a person to approve a tool call before it runs.
>
> - [[Recursive Advisors|Recursive advisors]] let you write loops of your own, such as the evaluator-optimizer loop, as advisors.
>
> - [[Agents]] lists the building blocks of an agent and the community libraries built on them.

## 结论（Conclusion）

Anthropic 的研究洞见与 Spring AI 的实际实现相结合，为构建高效的、基于 LLM 的系统提供了强大的框架。

> [!quote]- 英文原文
> The combination of Anthropic’s research insights and Spring AI’s practical implementations provides a powerful framework for building effective LLM-based systems.

遵循这些模式与原则，开发者可以构建健壮、可维护且高效的 AI 应用，在创造真正价值的同时避免不必要的复杂度。

> [!quote]- 英文原文
> By following these patterns and principles, developers can create robust, maintainable, and effective AI applications that deliver real value while avoiding unnecessary complexity.

关键在于记住：有时最简单的解决方案就是最有效的。从基本模式开始，透彻理解你的用例，只有当复杂度确实能提升系统的性能或能力时，才去增加它。

> [!quote]- 英文原文
> The key is to remember that sometimes the simplest solution is the most effective.
> Start with basic patterns, understand your use case thoroughly, and only add complexity when it demonstrably improves your system’s performance or capabilities.

**来源**：[Workflow Pattern Examples](https://docs.spring.io/spring-ai/reference/agents/patterns.html) · Spring AI 2.1.1 · 译于 2026-12-20
