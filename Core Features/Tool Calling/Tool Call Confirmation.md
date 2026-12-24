---
title: 工具调用确认
source: https://docs.spring.io/spring-ai/reference/tools/confirmation.html
source_title: Tool Call Confirmation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 工具调用确认（Tool Call Confirmation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

有些工具不应仅仅因为模型请求就运行。预订航班、删除文件或发送电子邮件，都可能是人们希望先批准的操作。Spring AI 允许你把这类工具标记为需要确认。当模型调用其中之一时，工具调用循环会*暂停*：该回复中的任何工具调用都不会运行，回复会带着等待决定的调用返回你的应用。你的应用把这些调用展示给人员，按人员的决定运行该回复的调用，并用这些结果继续对话。

> [!quote]- 英文原文
> Some tools should not run just because the model asked for them. Booking a flight, deleting a file or sending an email are actions a person may want to approve first. Spring AI lets you mark such tools as needing confirmation. When the model calls one, the tool-calling loop *pauses*: no tool call of that reply runs, and the reply goes back to your application with the calls that wait for a decision. Your application shows them to a person, runs the reply’s calls as the person decided, and continues the conversation with the results.

循环在等待期间不保留任何内容。暂停是一次普通的响应，恢复则是一次普通的请求。这使得该特性在框架侧是无状态的；只要你的应用保留着对话，它就能在重启之后继续工作。

> [!quote]- 英文原文
> The loop keeps nothing while it waits. The pause is an ordinary response, and the resumption is an ordinary request. This keeps the feature stateless on the framework side and lets it survive restarts, as long as your application keeps the conversation.

> [!note] 说明
> 工具调用确认从 Spring AI 2.1.0 起可用。

> [!quote]- 英文原文
> Tool call confirmation is available since Spring AI 2.1.0.

## 工作原理（How It Works）

确认检查位于 `ToolCallingManager` 中，它是执行工具调用的组件。该管理器的每个调用方都会获得这项检查，包括 `ToolCallingAdvisor` 循环、自定义循环以及[[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|用户控制的执行]]。

> [!quote]- 英文原文
> The confirmation check lives in the `ToolCallingManager`, the component that executes tool calls. Every caller of the manager gets it, including the `ToolCallingAdvisor` loop, custom loops and [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|user-controlled execution]].

1. 模型回复一个或多个工具调用。

2. 在该回复的任何调用运行之前，管理器询问其 `ToolCallConfirmationPolicy` 哪些调用需要确认。

3. 如果任一调用需要确认，管理器抛出 `ToolCallConfirmationRequiredException`，并且该回复中的任何内容都不会运行。

4. `ToolCallingAdvisor` 捕获该异常，并把回复返回给调用方，同时在响应元数据中列出等待决定的调用的键。键通常是调用的 id。

5. 你的应用为该回复的每个工具调用收集一个 `ToolCallDecision`：允许它，或带一条消息拒绝它。

6. 你的应用通过 `ToolCallingManager.executeToolCalls(prompt, reply, decisions)` 带着这些决定运行该回复的调用。被允许的调用会运行；被拒绝的调用则用该决定的消息回答模型，而不运行。

7. 你的应用把工具结果作为下一次请求发送给模型，对话继续。

> [!quote]- 英文原文
> 1. The model replies with one or more tool calls.
>
> 2. Before any call of the reply runs, the manager asks its `ToolCallConfirmationPolicy` which calls need confirmation.
>
> 3. If any does, the manager throws `ToolCallConfirmationRequiredException`, and nothing of the reply runs.
>
> 4. `ToolCallingAdvisor` catches the exception and returns the reply to the caller, listing the keys of the calls that wait for a decision in the response metadata. A key is usually the call’s id.
>
> 5. Your application collects one `ToolCallDecision` per tool call of the reply: allow it, or deny it with a message.
>
> 6. Your application runs the reply’s calls with those decisions through `ToolCallingManager.executeToolCalls(prompt, reply, decisions)`. Allowed calls run, and a denied call answers the model with the decision’s message instead of running.
>
> 7. Your application sends the tool results to the model as its next request, and the conversation continues.

## 标记需要确认的工具（Marking Tools That Need Confirmation）

在默认策略下，当工具的元数据如此声明时，它就需要确认。对于 `@Tool` 方法，设置 `requiresConfirmation`：

> [!quote]- 英文原文
> With the default policy, a tool needs confirmation when its metadata says so. For a `@Tool` method, set `requiresConfirmation`:

```java
class BookingTools {

    @Tool(description = "Book a flight", requiresConfirmation = true)
    String bookFlight(String flightNumber) {
        return bookingService.book(flightNumber);
    }

    @Tool(description = "Get the status of a flight")
    String flightStatus(String flightNumber) {
        return bookingService.status(flightNumber);
    }

}
```

对于以编程方式定义的工具，在 `ToolMetadata` 上设置它：

> [!quote]- 英文原文
> For a programmatic tool, set it on the `ToolMetadata`:

```java
ToolCallback bookFlight = FunctionToolCallback.builder("bookFlight", bookingService::book)
    .description("Book a flight")
    .inputType(BookingRequest.class)
    .toolMetadata(ToolMetadata.builder().requiresConfirmation(true).build())
    .build();
```

`flightStatus` 的调用照常运行。同时请求 `flightStatus` 和 `bookFlight` 的回复会整体暂停，以便人员在该回复的任何内容运行之前对它作出决定。

> [!quote]- 英文原文
> Calls of `flightStatus` run as usual. A reply that asks for both `flightStatus` and `bookFlight` pauses as a whole, so that the person decides on the reply before any of it runs.

## 确认策略（Confirmation Policy）

`ToolCallConfirmationPolicy` 决定哪些调用需要确认。它会看到工具调用（包括其名称和参数），以及该调用将使用的工具的元数据。

> [!quote]- 英文原文
> The `ToolCallConfirmationPolicy` decides which calls need confirmation. It sees the tool call, with its name and arguments, and the metadata of the tool the call would run with.

| 策略 | 需要确认的调用 |
| --- | --- |
| `ToolCallConfirmationPolicy.fromToolMetadata()` | 标记了 `requiresConfirmation` 的工具的调用。这是默认策略。 |
| `ToolCallConfirmationPolicy.forTools("bookFlight", "cancelBooking")` | 指定名称的工具的调用，无论其元数据如何说明。适用于你并不拥有的工具，例如 MCP 工具。 |
| `ToolCallConfirmationPolicy.none()` | 任何调用都不需要确认。 |
| `policy.or(other)` | 任一策略指定的调用。 |

> [!quote]- 英文原文
> | Policy | Calls that need confirmation |
> | --- | --- |
> | `ToolCallConfirmationPolicy.fromToolMetadata()` | Calls of tools marked `requiresConfirmation`. This is the default. |
> | `ToolCallConfirmationPolicy.forTools("bookFlight", "cancelBooking")` | Calls of the named tools, whatever their metadata says. Useful for tools you do not own, such as MCP tools. |
> | `ToolCallConfirmationPolicy.none()` | No calls. |
> | `policy.or(other)` | Calls that either policy names. |

由于该策略是一个函数式接口，它也可以查看参数：

> [!quote]- 英文原文
> Since the policy is a functional interface, it can also look at the arguments:

```java
ToolCallConfirmationPolicy expensiveTransfers = (toolCall, toolMetadata) ->
        toolCall.name().equals("transferMoney") && amountOf(toolCall.arguments()) > 1_000;
```

在 `ToolCallingManager` 上配置该策略，并把该管理器传给工具调用 advisor：

> [!quote]- 英文原文
> Configure the policy on the `ToolCallingManager`, and pass that manager to the tool-calling advisor:

```java
ToolCallingManager toolCallingManager = ToolCallingManager.builder()
    .toolCallConfirmationPolicy(ToolCallConfirmationPolicy.fromToolMetadata()
        .or(ToolCallConfirmationPolicy.forTools("deleteFile")))
    .build();

ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(ToolCallingAdvisor.builder().toolCallingManager(toolCallingManager).build())
    .defaultTools(new BookingTools())
    .build();
```

恢复时使用同一个管理器来运行这些决定。

> [!quote]- 英文原文
> Use the same manager to run the decisions when you resume.

### Spring Boot（Spring Boot）

自动配置的 `ToolCallingManager` 默认遵循 `requiresConfirmation` 标志。`ChatClient` 和工具搜索工具的自动配置都使用该管理器；你的应用在恢复时也可以通过注入它来使用同一个管理器。

> [!quote]- 英文原文
> The auto-configured `ToolCallingManager` honors the `requiresConfirmation` flag by default. The `ChatClient` and the Tool Search Tool auto-configurations use that manager, and so can your application when it resumes, by injecting it.

通过属性指定更多工具，例如无法添加注解的工具，如 MCP 工具：

> [!quote]- 英文原文
> Name further tools with a property, for example tools you cannot annotate, such as MCP tools:

```properties
spring.ai.tools.confirmation.tools=deleteFile,transferMoney
```

使用模型看到的名称，包括任何前缀，因为不匹配任何工具的名称不会产生效果。

> [!quote]- 英文原文
> Use the names the model sees, including any prefix, since a name that matches no tool has no effect.

对于会检查调用本身的规则，声明 `ToolCallConfirmationPolicy` bean：

> [!quote]- 英文原文
> For rules that look at the call itself, declare `ToolCallConfirmationPolicy` beans:

```java
@Bean
ToolCallConfirmationPolicy largeTransfers() {
    return (toolCall, toolMetadata) -> toolCall.name().equals("transferMoney")
            && amountOf(toolCall.arguments()) > 1_000;
}
```

自动配置通过 `or` 组合该标志、该属性以及每个策略 bean：只要其中任一项认为需要，调用就需要确认。因此，一个属性或 bean 只能增加需要确认的调用，绝不能移除它们。不再遵循 `requiresConfirmation` 标志的唯一方式是显式禁用它，这会在启动时记录一条警告：

> [!quote]- 英文原文
> The auto-configuration combines the flag, the property and every policy bean with `or`: a call needs confirmation when any of them says so. A property or a bean can therefore only add calls that need confirmation, never remove them. The one way to stop honoring the `requiresConfirmation` flag is to disable it explicitly, which logs a warning at startup:

```properties
spring.ai.tools.confirmation.enabled=false
```

只应在无人能够确认的场合这样做，例如测试或批处理作业。列出的工具和策略 bean 仍然适用。

> [!quote]- 英文原文
> Do that only where nobody can confirm, such as tests or batch jobs. The listed tools and the policy beans still apply.

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.tools.confirmation.enabled` | 标记了 `requiresConfirmation` 的工具的调用是否需要人员的确认。 | `true` |
| `spring.ai.tools.confirmation.tools` | 调用需要确认的工具名称，无论其元数据如何说明。 | — |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.tools.confirmation.enabled` | Whether calls of tools marked `requiresConfirmation` need a person’s confirmation. | `true` |
> | `spring.ai.tools.confirmation.tools` | Names of tools whose calls need confirmation, whatever their metadata says. | — |

要完全控制策略，请声明你自己的 `ToolCallingManager` bean，它会替换自动配置的那个。

> [!quote]- 英文原文
> To take full control of the policy, declare your own `ToolCallingManager` bean, which replaces the auto-configured one.

## 识别已暂停的回复（Recognizing a Paused Reply）

暂停的回复是一个普通的 `ChatResponse`，其 assistant 消息中包含工具调用。`ToolCallDecisions.awaitingDecision(response)` 返回等待决定的调用的键，对其他任何响应则返回空列表。键通常是调用的 id，见[[Tool Call Confirmation#工具调用键（Tool Call Keys）|工具调用键]]。

> [!quote]- 英文原文
> A paused reply is a regular `ChatResponse` whose assistant message holds the tool calls. `ToolCallDecisions.awaitingDecision(response)` returns the keys of the calls that wait for a decision, and an empty list for any other response. A key is usually the call’s id, see [[Tool Call Confirmation#工具调用键（Tool Call Keys）|Tool Call Keys]].

[recognizingAPausedReply](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallConfirmationTest.recognizingAPausedReply)  ^1yapy2

```java
ChatResponse reply = chatClient.prompt()
    .user("Book flight VX205 for tomorrow")
    .call()
    .chatResponse();

List<String> awaiting = ToolCallDecisions.awaitingDecision(reply);
if (!awaiting.isEmpty()) {
    List<AssistantMessage.ToolCall> toolCalls = reply.getResult().getOutput().getToolCalls();
    // Show the calls, with their names and arguments, to the person
}
```

> [!important] 重要
> 使用 `chatResponse()` 或 `chatClientResponse()` 读取回复。`content()` 返回的是暂停回复的文本，它通常为空，并且不会给出循环已暂停的任何迹象。流式的 `content()` 只是简单地结束。

> [!quote]- 英文原文
> Read the reply with `chatResponse()` or `chatClientResponse()`. `content()` returns the paused reply’s text, which is often empty, and gives no sign that the loop paused. A streamed `content()` simply ends.

这些键指定需要确认的调用。决定仍必须覆盖该回复的*每一个*调用，见[[Tool Call Confirmation#决策（Decisions）|决策]]。

> [!quote]- 英文原文
> The keys name the calls that need confirmation. The decisions must still cover *every* call of the reply, see [[Tool Call Confirmation#决策（Decisions）|Decisions]].

进行流式传输时，回复的文本照常流式输出，而最后一个数据块携带工具调用和等待决定的键。请检查最后一个数据块，因为聚合后的响应不携带这些键：

> [!quote]- 英文原文
> When streaming, the reply’s text streams as usual, and a last chunk carries the tool calls and the awaiting keys. Check the last chunk, since an aggregated response does not carry the keys:

[recognizingAPausedReplyStreaming](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallConfirmationTest.recognizingAPausedReplyStreaming)  ^nhewew

```java
List<ChatResponse> chunks = chatClient.prompt()
    .user("Book flight VX205 for tomorrow")
    .stream()
    .chatResponse()
    .collectList()
    .block();

ChatResponse last = chunks.get(chunks.size() - 1);
List<String> awaiting = ToolCallDecisions.awaitingDecision(last);
```

最后一个数据块保留该回复的结束原因（finish reason），因此循环之外的 advisor 会照常看到本轮结束。

> [!quote]- 英文原文
> The last chunk keeps the reply’s finish reason, so advisors outside the loop see the end of the turn as usual.

### 工具调用键（Tool Call Keys）

决定通过键来指定回复中的调用。调用的键就是它的 id。有些模型提供方返回的工具调用没有 id，而且一条回复可能给两个调用相同的 id。这类调用改用它在回复中的位置来命名：第一个调用为 `#0`，第二个为 `#1`，依此类推。

> [!quote]- 英文原文
> Decisions name the calls of a reply by key. A call’s key is its id. Some model providers return tool calls without ids, and a reply can give two calls the same id. Such a call is named by its position in the reply instead: `#0` for the first call, `#1` for the second, and so on.

`ToolCallDecisions.toolCallKeys(message)` 按 `message.getToolCalls()` 的顺序返回该回复中各调用的键，因此你可以把每个调用显示在它对应的键旁边：

> [!quote]- 英文原文
> `ToolCallDecisions.toolCallKeys(message)` returns the keys of a reply’s calls, in the order of `message.getToolCalls()`, so you can show each call next to its key:

```java
AssistantMessage message = reply.getResult().getOutput();
List<String> keys = ToolCallDecisions.toolCallKeys(message);
for (int i = 0; i < keys.size(); i++) {
    AssistantMessage.ToolCall toolCall = message.getToolCalls().get(i);
    // Show toolCall.name() and toolCall.arguments() for keys.get(i)
}
```

回复本身永远不会被改动：暂停的回复和工具结果携带的都是模型所给的 id。位置键取决于回复中工具调用的顺序，因此恢复时请使用保存下来的回复，并保持其调用的原始顺序。

> [!quote]- 英文原文
> The reply itself is never changed: the paused reply and the tool results carry the ids as the model gave them. A position key depends on the order of the reply’s tool calls, so resume with the reply as it was stored, with its calls in their original order.

## 决策（Decisions）

`ToolCallDecisions` 为暂停回复中的每个工具调用持有一个 `ToolCallDecision`：

> [!quote]- 英文原文
> `ToolCallDecisions` holds one `ToolCallDecision` per tool call of the paused reply:

```java
ToolCallDecisions decisions = ToolCallDecisions.of(
        ToolCallDecision.allow("call_1"),
        ToolCallDecision.deny("call_2"),
        ToolCallDecision.deny("call_3", "The user wants an aisle seat, ask again."));
```

- `allow(key)` 允许该调用运行。

- `deny(key)` 用 `ToolCallDecision.DEFAULT_DENY_MESSAGE` 作为该调用的结果来回答模型。

- `deny(key, message)` 用你的消息回答模型，使它能够作出反应，例如向用户提问。

> [!quote]- 英文原文
> - `allow(key)` lets the call run.
>
> - `deny(key)` answers the model with `ToolCallDecision.DEFAULT_DENY_MESSAGE` as the call’s result.
>
> - `deny(key, message)` answers the model with your message, so it can react, for example by asking the user a question.

管理器在运行任何内容之前会强制执行三条规则，违反其中一条时就抛出 `IllegalArgumentException`：

- **该回复的每个调用都需要一个决定**，包括策略未标记的调用。恢复时不会再次询问策略，因此调用不会因为期间工具或策略发生了变化而蒙混通过。

- **决定必须指定该回复中的某个调用。**

- **被允许的调用只会使用提示词所携带的工具运行。** 恢复时绝不会回退到按名称解析工具。

> [!quote]- 英文原文
> The manager enforces three rules before anything runs, and throws `IllegalArgumentException` when one is broken:
>
> - **Every call of the reply needs a decision**, including calls the policy did not flag. The policy is not consulted again on resumption, so a call cannot slip through because the tools or the policy changed in between.
>
> - **A decision must name a call of the reply.**
>
> - **An allowed call runs only with a tool the prompt carries.** The resumption never falls back to resolving a tool by name.

## 恢复对话（Resuming the Conversation）

使用模型所回答的提示词（携带工具）以及暂停的回复，通过管理器来运行这些决定。结果的对话历史以该回复结尾，然后是一条 `ToolResponseMessage`，它按模型请求的顺序为每个调用持有一个结果。

> [!quote]- 英文原文
> Run the decisions through the manager with the prompt the model answered, carrying the tools, and the paused reply. The result’s conversation history ends with the reply and a `ToolResponseMessage` holding one result per call, in the order the model asked for them.

如何继续取决于由谁保存对话。

> [!quote]- 英文原文
> How you continue depends on who keeps the conversation.

### 由应用保留对话（Your Application Keeps the Conversation）

把对话作为提示词传入，并把整个历史一并发送：

> [!quote]- 英文原文
> Pass the conversation as the prompt and send the whole history on:

```java
ToolCallingChatOptions options = ToolCallingChatOptions.builder()
    .toolCallbacks(ToolCallbacks.from(new BookingTools()))
    .build();

// The conversation the model answered with the paused reply
Prompt prompt = new Prompt(conversation, options);

ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, reply, decisions);

String answer = chatClient.prompt()
    .messages(result.conversationHistory())
    .call()
    .content();
```

提示词可以以暂停的回复本身结尾；此时历史中只会保存它一次。

> [!quote]- 英文原文
> The prompt may end with the paused reply itself, the history then holds it once.

### 由聊天记忆 advisor 保留对话（A Chat Memory Advisor Keeps the Conversation）

> [!note] 说明
> `MessageChatMemoryAdvisor` 和 `ChatMemory` API 自 2.1.0 起已弃用，将在 3.0.0 中移除，建议改用[[Session API|会话记忆]]；参见[[Chat Memory to Session Memory|迁移到会话记忆]]。

> [!quote]- 英文原文
> `MessageChatMemoryAdvisor` and the `ChatMemory` API are deprecated since 2.1.0, for removal in 3.0.0, in favor of [[Session API|session memory]]; see [[Chat Memory to Session Memory|Migrating to Session Memory]].

记忆已经保存了用户消息和暂停的回复。只需发送工具结果，即历史中的最后一条消息：

> [!quote]- 英文原文
> The memory already holds the user message and the paused reply. Send only the tool results, which are the last message of the history:

[resumingTheConversationBySessionMemoryAdvisor](idea-nav://idea/navigate/reference?project=labs&fqn=com.tengeer.springai.corefeatures.toolcalling.ToolCallConfirmationTest.resumingTheConversationBySessionMemoryAdvisor)  ^2pa6v6

```java
ToolExecutionResult result = toolCallingManager.executeToolCalls(
        new Prompt(List.of(), options), reply, decisions);

List<Message> history = result.conversationHistory();

String answer = chatClient.prompt()
    .messages(history.get(history.size() - 1))
    .advisors(a -> a.param(MemoryAdvisor.CONVERSATION_ID, conversationId))
    .call()
    .content();
```

无论记忆 advisor 位于[[The Tool Calling Loop#循环之外（默认）（Outside the Loop (default)）|循环之外]]（默认）还是[[The Tool Calling Loop#循环之内（Inside the Loop）|循环之内]]，这都适用。两种情况下，记忆最终都会包含用户消息、带有工具调用的回复、工具结果以及最终答案，这正是模型提供方所期望的顺序。

> [!quote]- 英文原文
> This works with the memory advisor [[The Tool Calling Loop#循环之外（默认）（Outside the Loop (default)）|outside the loop]] (the default) and [[The Tool Calling Loop#循环之内（Inside the Loop）|inside the loop]]. In both cases the memory ends up with the user message, the reply with the tool calls, the tool results and the final answer, which is the order model providers expect.

### 包含多轮的轮次（Turns With Several Rounds）

一个轮次可以在暂停之前先运行工具。例如，模型先用一个不受限制的工具查询航班，然后请求用一个受限制的工具预订它。暂停的响应只携带暂停的那条回复，而不包含该轮次中更早的几轮：它们的工具调用和工具结果留在循环内部。

> [!quote]- 英文原文
> A turn can run tools before it pauses. For example, the model looks up a flight with an ungated tool, then asks to book it with a gated one. The paused response carries only the reply that paused, not the earlier rounds of the turn: their tool calls and tool results stay inside the loop.

这些轮次最终落在哪里，取决于记忆 advisor 的位置：

- **在循环之外**（默认）：记忆从不会看到它们。恢复后的请求到达模型时不包含更早的结果，因此模型可能缺少它作出暂停调用时所依据的信息。由应用自己保存对话时也有同样的缺口，因为它只收到暂停的回复。

- **在循环之内**：记忆会按发生的顺序保存每一轮。恢复后的请求携带整个轮次，包括更早的工具调用和结果。

> [!quote]- 英文原文
> Where those rounds end up depends on the memory advisor placement:
>
> - **Outside the loop** (the default), the memory never sees them. The resumed request reaches the model without the earlier results, so the model may lack information it based the paused call on. An application that keeps the conversation itself has the same gap, since it receives only the paused reply.
>
> - **Inside the loop**, the memory stores every round as it happens. The resumed request carries the whole turn, including the earlier tool calls and results.

如果你的应用的一轮可能在需要确认的工具之前先运行工具，请把记忆 advisor 放在循环之内：

> [!quote]- 英文原文
> If the turns of your application can run tools before a gated one, place the memory advisor inside the loop:

```java
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory)
        .order(ToolCallingAdvisor.DEFAULT_ORDER + 100)
        .build())
    .defaultTools(new BookingTools())
    .build();
```

此时，自动注册的 `ToolCallingAdvisor` 只转发系统消息和每一轮的最新消息，并把历史留给记忆。如果你自己注册 `ToolCallingAdvisor`，请在其 builder 上调用 `disableInternalConversationHistory()`。按[[Tool Call Confirmation#由聊天记忆 advisor 保留对话（A Chat Memory Advisor Keeps the Conversation）|由聊天记忆 advisor 保留对话]]所示的方式恢复。在循环之内，记忆会保存工具调用和工具结果，因此请检查你的 `ChatMemoryRepository` 是否支持它们。参见[[The Tool Calling Loop#循环之内（Inside the Loop）|工具调用：循环之内]]。

> [!quote]- 英文原文
> The auto-registered `ToolCallingAdvisor` then forwards only the system message and the newest message of each round, and leaves the history to the memory. If you register the `ToolCallingAdvisor` yourself, call `disableInternalConversationHistory()` on its builder. Resume as shown in [[Tool Call Confirmation#由聊天记忆 advisor 保留对话（A Chat Memory Advisor Keeps the Conversation）|A Chat Memory Advisor Keeps the Conversation]]. Inside the loop, the memory stores tool calls and tool results, so check that your `ChatMemoryRepository` supports them. See [[The Tool Calling Loop#循环之内（Inside the Loop）|Tool Calling: Inside the Loop]].

### 直接返回（Return Direct）

当该回复的每个调用都被允许，并且每个被调用的工具都设置了 `returnDirect = true` 时，`result.returnDirect()` 为 `true`。此时工具结果就是答案，模型无需看到它们。使用 `ToolExecutionResult.buildGenerations(result)` 把它们转换为供调用方使用的 generation。被拒绝的调用总是会把结果发回模型。

> [!quote]- 英文原文
> When every call of the reply was allowed and every called tool has `returnDirect = true`, `result.returnDirect()` is `true`. The tool results are then the answer, and the model does not need to see them. Use `ToolExecutionResult.buildGenerations(result)` to turn them into generations for the caller. A denied call always sends the results back to the model.

### 工具调用上限（Tool Call Limits）

[[Tool Specification Reference#工具调用限制（Tool Call Limits）|工具调用上限]]适用于被允许的调用。恢复时，管理器会统计它在提示词中找到的当前轮次的调用，因此，不包含该轮更早几轮的提示词所统计到的调用会更少。使用默认的 `onLimitExceeded(THROW)` 时，一旦超出上限，管理器会向你的应用抛出 `ToolCallLimitExceededException`，因为没有循环可以把它转成回复。使用 `RETURN_ERROR_RESPONSE` 时，超限则会变成一条工具结果。

> [!quote]- 英文原文
> [[Tool Specification Reference#工具调用限制（Tool Call Limits）|Tool call limits]] apply to the allowed calls. On resumption the manager counts the calls of the current turn that it finds in the prompt, so a prompt without the turn’s earlier rounds counts fewer calls. When a limit is exceeded with the default `onLimitExceeded(THROW)`, the manager throws `ToolCallLimitExceededException` to your application, since there is no loop to turn it into a reply. With `RETURN_ERROR_RESPONSE`, the breach becomes a tool result instead.

## 安全注意事项（Security Considerations）

管理器会带着参数运行你交给它的回复中的工具调用。**请从最终用户无法更改的存储中读取暂停的回复**：你自己的对话存储、聊天记忆或会话日志。绝不要从客户端请求中获取它。能够编辑该回复的客户端可以用任意参数运行任意工具，并自行批准该调用。

> [!quote]- 英文原文
> The manager runs the tool calls of the reply you give it, with their arguments. **Read the paused reply from storage the end user cannot change**: your own conversation store, a chat memory, or a session log. Never take it from a client request. A client that can edit the reply can run any tool with any arguments, and approve the call itself.

框架不会：

- **验证批准者。** 检查作出决定的人是否有权批准该调用，是你应用的职责。

- **防止重放。** 运行同一组决定两次就会运行工具两次。请让恢复操作具备幂等性，或记录某个暂停已被解决。

- **清理拒绝消息。** 拒绝消息会作为工具结果发给模型。请把它当作来自决定提供者的模型输入来对待。

> [!quote]- 英文原文
> The framework does not:
>
> - **Authenticate the approver.** Checking that the person who decides may approve the call is your application’s job.
>
> - **Prevent replays.** Running the same decisions twice runs the tools twice. Make the resumption idempotent, or record that a pause was resolved.
>
> - **Sanitize deny messages.** A deny message goes to the model as a tool result. Treat it as model input from whoever provides the decision.

## 被放弃的暂停（Abandoned Pauses）

如果人员从未作出决定，聊天记忆中会保留一条带有工具调用却没有工具结果的回复。大多数模型提供方会在下一次请求时拒绝这样的对话。在接受带有待处理暂停的对话的新输入之前，请先解决该暂停，例如用类似 “The user moved on.” 的消息拒绝其所有调用。

> [!quote]- 英文原文
> If the person never decides, a chat memory holds a reply with tool calls but no tool results. Most model providers reject such a conversation on the next request. Before you accept new input for a conversation with a pending pause, resolve the pause, for example by denying all its calls with a message such as "The user moved on.".

使用[[ChatClient Integration#工具调用的完整性（Tool-call integrity）|会话记忆]]时，`SessionTurnAdvisor` 会在下一轮开始时用中性的 “No result was recorded for this tool call.” 来回答待处理暂停中的调用，因此即使你不解决该暂停，对话也能保持有效。当模型应当知道人员拒绝了时，请自行拒绝这些调用。在新输入被接受之后，不要再恢复那个暂停。

> [!quote]- 英文原文
> With [[ChatClient Integration#工具调用的完整性（Tool-call integrity）|session memory]], the `SessionTurnAdvisor` answers the calls of a pending pause when the next turn starts, with a neutral "No result was recorded for this tool call.", so the conversation stays valid if you do not resolve the pause. Deny the calls yourself when the model should learn that the person declined. After new input was accepted, do not resume that pause.

> [!tip] 提示
> **社区：Spring AI Session Extensions**
> 配合[[Session API|会话记忆]]使用时，社区维护的项目 [Spring AI Session Extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/) 的[轮次 advisor](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/chat-client/) 会保留暂停并恢复它。它们会把待处理的调用记录到会话日志中，因此任何实例都能把这些调用展示给人员，重启之后也同样可以。只携带人员决定的调用会运行被允许的工具并继续该轮次。如果到来的是新的输入，它们会先拒绝待处理的调用，再接受新输入。

> [!quote]- 英文原文
> **Community: Spring AI Session Extensions**
> With [[Session API|session memory]], the [turn advisors](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/turn/chat-client/) of [Spring AI Session Extensions](https://spring-ai-community.github.io/spring-ai-session-extensions/latest-snapshot/), a community-maintained project, keep the pause and resume it. They record the pending calls in the session’s log, so any instance can show them to the person, also after a restart. A call that carries only the person’s decisions runs the allowed tools and continues the turn. When new input arrives instead, they deny the pending calls before they accept it.

## 工具搜索工具（Tool Search Tool）

工具调用确认可与[[Tool Search|工具搜索工具]]配合使用。搜索所披露的工具携带其元数据，因此被披露且标记了 `requiresConfirmation` 的工具会像其他工具一样暂停循环。恢复时请使用携带完整工具集的提示词，也就是你在 `ChatClient` 上配置的同一组工具。

> [!quote]- 英文原文
> Tool call confirmation works with the [[Tool Search|Tool Search Tool]]. Tools the search discloses carry their metadata, so a disclosed tool marked `requiresConfirmation` pauses the loop like any other. Resume with a prompt that carries your full tool set, the same one you configured on the `ChatClient`.

循环只返回暂停的回复，而不返回之前的搜索轮次，这与任何[[Tool Call Confirmation#包含多轮的轮次（Turns With Several Rounds）|包含多轮的轮次]]一样。当记忆 advisor 位于[[The Tool Calling Loop#循环之内（Inside the Loop）|循环之内]]时，记忆会保留这些轮次，已披露的工具会在恢复后再次提供。否则模型只会再次看到搜索工具，并在需要另一个工具时重新搜索。

> [!quote]- 英文原文
> The loop returns only the paused reply, not the search rounds before it, as for any [[Tool Call Confirmation#包含多轮的轮次（Turns With Several Rounds）|turn with several rounds]]. With the memory advisor [[The Tool Calling Loop#循环之内（Inside the Loop）|inside the loop]], the memory keeps those rounds, and the disclosed tools are offered again after the resumption. Otherwise the model sees only the search tool again and searches anew if it needs another tool.

## 自定义工具调用管理器（Custom Tool Calling Managers）

`ToolCallingManager.executeToolCalls(Prompt, ChatResponse, ToolCallDecisions)` 是一个默认方法，它会抛出 `UnsupportedOperationException`。委托给 `DefaultToolCallingManager` 的自定义管理器也应委托此方法，正如 `GoogleGenAiToolCallingManager` 所做的那样。

> [!quote]- 英文原文
> `ToolCallingManager.executeToolCalls(Prompt, ChatResponse, ToolCallDecisions)` is a default method that throws `UnsupportedOperationException`. A custom manager that delegates to `DefaultToolCallingManager` should delegate this method too, as `GoogleGenAiToolCallingManager` does.

## 向用户提问（Asking the User a Question）

确认是请人员批准模型已经决定要执行的工具调用。要让模型在工作过程中向用户提问，例如在多个选项之间作选择，请为它提供一个用于此目的的工具。

> [!quote]- 英文原文
> Confirmation asks a person to approve a tool call that the model has already decided on. To let the model ask the user a question while it works, for example to choose between options, give it a tool for that.

> [!tip] 提示
> **社区：Spring AI Agent Utils**
> [[Agent Utils (Community)|Spring AI Agent Utils]] 提供 `AskUserQuestionTool`，它通过由你的应用实现的处理器向用户提出多选题。

> [!quote]- 英文原文
> **Community: Spring AI Agent Utils**
> [[Agent Utils (Community)|Spring AI Agent Utils]] provides `AskUserQuestionTool`, which asks the user multiple-choice questions through a handler that your application implements.

## 另请参阅（See Also）

- [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|工具调用：用户控制的工具执行]] — 自己驱动整个循环

- [[ToolCallingAdvisor]] — 会暂停的循环

- [[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|工具调用：记忆与工具循环]] — 记忆 advisor 的位置

- [[Tool Search|工具搜索工具]] — 渐进式工具披露

> [!quote]- 英文原文
> - [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|Tool Calling: User-Controlled Tool Execution]] — driving the whole loop yourself
>
> - [[ToolCallingAdvisor]] — the loop that pauses
>
> - [[The Tool Calling Loop#记忆与工具循环（Memory and the Tool Loop）|Tool Calling: Memory and the Tool Loop]] — memory advisor placement
>
> - [[Tool Search|Tool Search Tool]] — progressive tool disclosure

**来源**：[Tool Call Confirmation](https://docs.spring.io/spring-ai/reference/tools/confirmation.html) · Spring AI 2.1.1 · 译于 2026-12-20
