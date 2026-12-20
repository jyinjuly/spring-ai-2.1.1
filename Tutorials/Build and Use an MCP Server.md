---
title: 构建并使用 MCP 服务器
source: https://docs.spring.io/spring-ai/reference/tutorials/mcp.html
source_title: Build and Use an MCP Server
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 构建并使用 MCP 服务器（Build and Use an MCP Server）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

模型上下文协议（MCP）规范了 AI 应用与外部工具和资源之间的交互方式。

> [!quote]- 英文原文
> The Model Context Protocol (MCP) standardizes how AI applications interact with external tools and resources.

Spring 早期便作为关键贡献者加入了 MCP 生态，帮助开发和维护[官方 MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk)，它为基于 Java 的 MCP 实现奠定了基础。在此基础上，Spring AI 通过 Boot Starter 和注解提供 MCP 支持，让构建 MCP 服务器和客户端都变得简单。

> [!quote]- 英文原文
> Spring joined the MCP ecosystem early as a key contributor, helping to develop and maintain the [official MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk) that serves as the foundation for Java-based MCP implementations.
> Building on this contribution, Spring AI provides MCP support through Boot Starters and annotations, making it easy to build both MCP servers and clients.

## 介绍视频（Introduction Video）

**[Model Context Protocol（MCP）简介 - YouTube](https://www.youtube.com/watch?v=FLpS7OfD5-s)**

> [!quote]- 英文原文
> **[Introduction to Model Context Protocol (MCP) - YouTube](https://www.youtube.com/watch?v=FLpS7OfD5-s)**

从这里开始了解 Model Context Protocol 的入门概述，其中解释了核心概念和架构。

> [!quote]- 英文原文
> Start here for an introductory overview of the Model Context Protocol, explaining core concepts and architecture.

## 完整教程与源代码（Complete Tutorial and Source Code）

**📖 博客教程：** [将你的 AI 连接到一切](https://spring.io/blog/2025/09/16/spring-ai-mcp-intro-blog)

> [!quote]- 英文原文
> **📖 Blog Tutorial:** [Connect Your AI to Everything](https://spring.io/blog/2025/09/16/spring-ai-mcp-intro-blog)

**💻 完整源代码：** [MCP Weather 示例仓库](https://github.com/tzolov/spring-ai-mcp-blogpost)

> [!quote]- 英文原文
> **💻 Complete Source Code:** [MCP Weather Example Repository](https://github.com/tzolov/spring-ai-mcp-blogpost)

本教程涵盖了使用 Spring AI 进行 MCP 开发的要点，包括高级特性和部署模式。下面所有的代码示例都取自本教程。

> [!quote]- 英文原文
> The tutorial covers the essentials of MCP development with Spring AI, including advanced features, and deployment patterns.
> All code examples below are taken from this tutorial.

## 快速开始（Quick Start）

最快入门的方式是使用 Spring AI 基于注解的方法。以下示例来自博客教程：

> [!quote]- 英文原文
> The fastest way to get started is with Spring AI’s annotation-based approach.
> The following examples are from the blog tutorial:

### 简单的 MCP 服务器（Simple MCP Server）

```java
@Service
public class WeatherService {

    @McpTool(description = "Get current temperature for a location")
    public String getTemperature(
            @McpToolParam(description = "City name", required = true) String city) {
        return String.format("Current temperature in %s: 22°C", city);
    }
}
```

添加依赖并配置：

> [!quote]- 英文原文
> Add the dependency and configure:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
</dependency>
```

```properties
spring.ai.mcp.server.protocol=STREAMABLE
```

### 简单的 MCP 客户端（Simple MCP Client）

```java
@Bean
public CommandLineRunner demo(ChatClient.Builder chatClientBuilder, ToolCallbackProvider mcpTools) {
    return args -> {
        String response = chatClientBuilder.build()
            .prompt("What's the weather like in Paris?")
            .tools(mcpTools)
            .call()
            .content();
        System.out.println(response);
    };
}
```

添加依赖并配置：

> [!quote]- 英文原文
> Add the dependency and configure:

```xml
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-starter-mcp-client</artifactId>
</dependency>
```

```yaml
spring:
  ai:
    mcp:
      client:
        streamable-http:
          connections:
            weather-server:
              url: http://localhost:8080
```

客户端连接到运行在 8080 端口上的服务器。如果客户端应用还运行着 Web 服务器，请为它分配另一个端口，例如使用 `server.port=8081`。

> [!quote]- 英文原文
> The client connects to the server on port 8080.
> If the client application also runs a web server, give it another port, for example with `server.port=8081`.

## 学习资源（Learning Resources）

### 实现讲解视频（Implementation Video）

**[Spring AI Model Context Protocol（MCP）集成 - YouTube](https://www.youtube.com/watch?v=hmEVUtulHTI)**

> [!quote]- 英文原文
> **[Spring AI Model Context Protocol (MCP) Integration - YouTube](https://www.youtube.com/watch?v=hmEVUtulHTI)**

一段 Spring AI 的 MCP 集成的视频讲解，涵盖服务器和客户端两种实现。

> [!quote]- 英文原文
> A video walkthrough of Spring AI’s MCP integration, covering both server and client implementations.

## 更多示例仓库（Additional Examples Repository）

除了教程中的示例，[Spring AI Examples](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol)仓库还包含大量 MCP 实现。

> [!quote]- 英文原文
> Beyond the tutorial examples, the [Spring AI Examples](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol) repository contains numerous MCP implementations.

### 推荐的起点（Recommended Starting Points）

**基于注解的示例**

> [!quote]- 英文原文
> **Annotation-based examples**

- [完整注解示例](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/mcp-annotations/) - 所有注解特性（客户端与服务器）

- [使用注解进行采样](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/sampling-annotations) - 高级双向 AI（客户端与服务器）

- [MCP Weather 教程](https://github.com/tzolov/spring-ai-mcp-blogpost) - 完整教程源代码（客户端与服务器）

> [!quote]- 英文原文
> - [Complete Annotations Example](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/mcp-annotations/) - All annotation features (Client & Server)
>
> - [Sampling with Annotations](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/sampling-annotations) - Advanced bidirectional AI (Client & Server)
>
> - [MCP Weather Tutorial](https://github.com/tzolov/spring-ai-mcp-blogpost) - Full tutorial source code (Client & Server)

### 按使用场景（By Use Case）

**天气服务：**

> [!quote]- 英文原文
> **Weather Services:**

- [WebFlux 天气服务器](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webflux-server)

- [WebMVC 天气服务器](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webmvc-server)

> [!quote]- 英文原文
> - [WebFlux Weather Server](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webflux-server)
>
> - [WebMVC Weather Server](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/weather/starter-webmvc-server)

**数据集成：**

> [!quote]- 英文原文
> **Data Integration:**

- [文件系统访问服务器](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/filesystem)

> [!quote]- 英文原文
> - [Filesystem Access Server](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/filesystem)

**Web 集成：**

> [!quote]- 英文原文
> **Web Integration:**

- [Brave Search 聊天机器人](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/web-search/brave-chatbot)

> [!quote]- 英文原文
> - [Brave Search Chatbot](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/web-search/brave-chatbot)

**客户端示例：**

> [!quote]- 英文原文
> **Client Examples:**

- [基础 MCP 客户端](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/client-starter/starter-default-client)

- [注解客户端](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/mcp-annotations/mcp-annotations-client)

> [!quote]- 英文原文
> - [Basic MCP Client](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/client-starter/starter-default-client)
>
> - [Annotations Client](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/mcp-annotations/mcp-annotations-client)

## 社区资源（Community Resources）

- [Awesome Spring AI](https://github.com/spring-ai-community/awesome-spring-ai) - 社区示例与资源

- [官方 MCP 规范](https://modelcontextprotocol.org/)

- [官方 MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk) - 由 Spring 团队开发的 Java SDK

- [MCP Java SDK 文档](https://java.sdk.modelcontextprotocol.io/latest/overview/)

> [!quote]- 英文原文
> - [Awesome Spring AI](https://github.com/spring-ai-community/awesome-spring-ai) - Community examples and resources
>
> - [Official MCP Specification](https://modelcontextprotocol.org/)
>
> - [Official MCP Java SDK](https://github.com/modelcontextprotocol/java-sdk) - Java SDK developed by the Spring team
>
> - [MCP Java SDK Documentation](https://java.sdk.modelcontextprotocol.io/latest/overview/)

## 参考文档（Reference Documentation）

- [[Model Context Protocol|MCP 概览与架构]]

- [[MCP Annotations|MCP 注解指南]]

- [[MCP Server|服务器 Boot Starter]]

- [[MCP Client|客户端 Boot Starter]]

> [!quote]- 英文原文
> - [[Model Context Protocol|MCP Overview and Architecture]]
>
> - [[MCP Annotations|MCP Annotations Guide]]
>
> - [[MCP Server|Server Boot Starters]]
>
> - [[MCP Client|Client Boot Starters]]

**来源**：[Build and Use an MCP Server](https://docs.spring.io/spring-ai/reference/tutorials/mcp.html) · Spring AI 2.1.1 · 译于 2026-12-20
