---
title: 为模型提供工具
source: https://docs.spring.io/spring-ai/reference/tutorials/tools.html
source_title: Give the Model Tools
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 为模型提供工具（Give the Model Tools）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

模型只能依据其训练数据和提示词来回答。工具让它能做更多事情：模型请求你的应用运行一个 Java 方法，并利用返回的结果继续。本教程为[[Quickstart|快速开始]]中的应用添加两个工具。

> [!quote]- 英文原文
> A model can only answer from its training data and the prompt.
> Tools let it do more: the model asks your application to run a Java method, and uses the result to continue.
> This tutorial adds two tools to the application from the [[Quickstart]].

## 定义工具（Define the Tools）

工具是用 `@Tool` 注解的方法。描述会告诉模型这个工具的用途，所以请认真编写：

> [!quote]- 英文原文
> A tool is a method annotated with `@Tool`.
> The description tells the model what the tool is for, so write it carefully:

```java
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.context.i18n.LocaleContextHolder;

class DateTimeTools {

    @Tool(description = "Get the current date and time in the user's timezone")
    String getCurrentDateTime() {
        return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
    }

    @Tool(description = "Set a user alarm for the given time, provided in ISO-8601 format")
    void setAlarm(String time) {
        LocalDateTime alarmTime = LocalDateTime.parse(time, DateTimeFormatter.ISO_DATE_TIME);
        System.out.println("Alarm set for " + alarmTime);
    }
}
```

第一个工具为模型提供它原本没有的信息。第二个工具则执行一个动作。

> [!quote]- 英文原文
> The first tool gives the model information it does not have.
> The second one takes an action.

## 将工具传给 ChatClient（Pass the Tools to ChatClient）

将该类的实例传给请求的 `tools` 方法：

> [!quote]- 英文原文
> Pass an instance of the class to the `tools` method of the request:

```java
@RestController
class AssistantController {

    private final ChatClient chatClient;

    AssistantController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/assistant")
    String assistant(@RequestParam String message) {
        return this.chatClient.prompt()
            .user(message)
            .tools(new DateTimeTools())
            .call()
            .content();
    }
}
```

要使工具在每个请求中都可用，请改为在 `ChatClient.Builder` 上通过 `defaultTools` 一次性注册它们。

> [!quote]- 英文原文
> To make the tools available on every request, register them once with `defaultTools` on the `ChatClient.Builder` instead.

## 运行并测试（Run and Test）

提出一个需要同时用到两个工具的问题：

> [!quote]- 英文原文
> Ask a question that needs both tools:

```shell
curl 'http://localhost:8080/assistant?message=Can+you+set+an+alarm+10+minutes+from+now'
```

模型决定调用 `getCurrentDateTime()`，然后使用它计算出的时间调用 `setAlarm(…​)`。你会在应用日志中看到 `Alarm set for …​`，而响应会确认闹钟已设置。

> [!quote]- 英文原文
> The model decides to call `getCurrentDateTime()`, and then `setAlarm(…​)` with the time it computed.
> You see `Alarm set for …​` in the application log, and the response confirms the alarm.

## 发生了什么（What Happened）

`ChatClient` 将工具定义连同你的消息一起发送给模型。模型回复了一个调用工具的请求。Spring AI 运行该方法，把结果发回给模型，并重复这一过程，直到模型给出最终答案。这一往返过程就是[[The Tool Calling Loop|工具调用循环]]，由 Spring AI 为你执行。

> [!quote]- 英文原文
> `ChatClient` sent the tool definitions to the model together with your message.
> The model answered with a request to call a tool.
> Spring AI ran the method, sent the result back, and repeated this until the model produced a final answer.
> This round-trip is the [[The Tool Calling Loop|tool calling loop]], and Spring AI runs it for you.

## 后续步骤（Next Steps）

- [[Defining Tools|定义工具]]涵盖参数、描述以及以编程方式定义工具的方法。

- [[Tool Call Confirmation|工具调用确认]]在工具调用运行之前请人批准。

- [[Using MCP Tools|使用 MCP 工具]]让模型可以使用来自 MCP 服务器的工具。

- [[Tool Search|工具搜索]]在应用拥有大量工具时很有帮助。

> [!quote]- 英文原文
> - [[Defining Tools]] covers parameters, descriptions and the programmatic ways to define a tool.
>
> - [[Tool Call Confirmation]] asks a person to approve a tool call before it runs.
>
> - [[Using MCP Tools]] makes tools from MCP servers available to the model.
>
> - [[Tool Search]] helps when an application has a large number of tools.

**来源**：[Give the Model Tools](https://docs.spring.io/spring-ai/reference/tutorials/tools.html) · Spring AI 2.1.1 · 译于 2026-12-20
