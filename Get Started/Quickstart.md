---
title: 快速开始
source: https://docs.spring.io/spring-ai/reference/get-started/quickstart.html
source_title: Quickstart
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 快速开始（Quickstart）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本指南将构建一个小型 Web 应用：它向聊天模型发送一个问题并返回答案。示例使用 OpenAI，并在最后展示如何用同一份代码对接本地模型。

> [!quote]- 英文原文
> This guide builds a small web application that sends a question to a chat model and returns the answer.
> It uses OpenAI, and shows at the end how to run the same code against a local model.

## 生成项目（Generate the Project）

前往 [start.spring.io](https://start.spring.io/) 并创建一个包含 **Spring Web** 和 **OpenAI** 依赖的项目。

> [!quote]- 英文原文
> Go to [start.spring.io](https://start.spring.io/) and create a project with the **Spring Web** and **OpenAI** dependencies.

如果你是把 Spring AI 添加到已有项目中，请按照[[Project Setup#依赖管理（Dependency Management）|依赖管理]]中的说明导入 Spring AI BOM，并添加 OpenAI starter：

> [!quote]- 英文原文
> If you add Spring AI to an existing project instead, import the Spring AI BOM as described in [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] and add the OpenAI starter:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-openai'
}
```

## 添加 API 密钥（Add Your API Key）

在你的 OpenAI 账户中创建 API 密钥，并将其暴露为环境变量：

> [!quote]- 英文原文
> Create an API key in your OpenAI account and expose it as an environment variable:

```shell
export OPENAI_API_KEY=<your key>
```

然后在 `src/main/resources/application.properties` 中引用它：

> [!quote]- 英文原文
> Then reference it in `src/main/resources/application.properties`:

```properties
spring.ai.openai.api-key=${OPENAI_API_KEY}
```

## 编写 ChatClient 调用（Write a ChatClient Call）

该 starter 会自动配置一个可注入的 `ChatClient.Builder`。添加一个控制器，让它构建并使用 `ChatClient`：

> [!quote]- 英文原文
> The starter auto-configures a `ChatClient.Builder` that you can inject.
> Add a controller that builds a `ChatClient` and uses it:

```java
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ChatController {

    private final ChatClient chatClient;

    ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/ai")
    String ask(@RequestParam(defaultValue = "Tell me a joke") String message) {
        return this.chatClient.prompt()
            .user(message)
            .call()
            .content();
    }
}
```

`user` 方法设置用户消息，`call` 将请求发送给模型，`content` 则把响应作为 `String` 返回。

> [!quote]- 英文原文
> The `user` method sets the user message, `call` sends the request to the model, and `content` returns the response as a `String`.

## 运行并测试（Run and Test）

启动应用：

> [!quote]- 英文原文
> Start the application:

```shell
./mvnw spring-boot:run
```

然后调用该端点：

> [!quote]- 英文原文
> Then call the endpoint:

```shell
curl 'http://localhost:8080/ai?message=Why+is+the+sky+blue'
```

## 针对本地模型运行（Run Against a Local Model）

该控制器并不依赖 OpenAI。要使用由你机器上的 [Ollama](https://ollama.com) 提供服务的模型，请把 starter 换成 `spring-ai-starter-model-ollama`，并把 API 密钥属性换成模型名称：

> [!quote]- 英文原文
> The controller does not depend on OpenAI.
> To use a model served by [Ollama](https://ollama.com) on your machine, replace the starter with `spring-ai-starter-model-ollama` and replace the API key property with the model name:

```properties
spring.ai.ollama.chat.model=<a model you have pulled>
```

Java 代码保持不变。详情请参阅 [[Ollama Chat|Ollama 聊天]]。

> [!quote]- 英文原文
> The Java code stays the same.
> See [[Ollama Chat|Ollama Chat]] for the details.

## 后续步骤（Next Steps）

- [[ChatClient]] 涵盖系统提示词、流式输出以及将响应映射为 Java 类型。

- [[Tool Calling|工具调用]]让模型可以调用你的 Java 方法。

- [[Retrieval Augmented Generation|检索增强生成]]根据你自己的文档回答问题。

- [[Memory|记忆]]让对话能够跨请求延续。

- [[Choosing a Model Provider|选择模型提供方]]列出了 OpenAI 之外的备选方案。

> [!quote]- 英文原文
> - [[ChatClient]] covers system prompts, streaming and mapping responses to Java types.
>
> - [[Tool Calling]] lets the model call your Java methods.
>
> - [[Retrieval Augmented Generation]] answers questions from your own documents.
>
> - [[Memory]] keeps a conversation going across requests.
>
> - [[Choosing a Model Provider]] lists the alternatives to OpenAI.

**来源**：[Quickstart](https://docs.spring.io/spring-ai/reference/get-started/quickstart.html) · Spring AI 2.1.1 · 译于 2026-12-20
