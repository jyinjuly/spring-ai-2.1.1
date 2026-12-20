---
title: Testcontainers
source: https://docs.spring.io/spring-ai/reference/evaluation/testcontainers.html
source_title: Testcontainers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Testcontainers（Testcontainers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 为通过 Testcontainers 运行的模型服务或向量存储建立连接提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for establishing a connection to a model service or vector store running via Testcontainers. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
   <groupId>org.springframework.ai</groupId>
   <artifactId>spring-ai-spring-boot-testcontainers</artifactId>
   <scope>test</scope>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    testImplementation 'org.springframework.ai:spring-ai-spring-boot-testcontainers'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 服务连接（Service Connections）

以下服务连接工厂在 `spring-ai-spring-boot-testcontainers` 模块中提供：

> [!quote]- 英文原文
> The following service connection factories are provided in the `spring-ai-spring-boot-testcontainers` module:

| 连接详情 | 匹配依据 |
| --- | --- |
| `AwsOpenSearchConnectionDetails` | 类型为 `LocalStackContainer` 的容器 |
| `ChromaConnectionDetails` | 类型为 `ChromaDBContainer` 的容器 |
| `McpSseClientConnectionDetails` | 类型为 `DockerMcpGatewayContainer` 的容器 |
| `MilvusServiceClientConnectionDetails` | 类型为 `MilvusContainer` 的容器 |
| `OllamaConnectionDetails` | 类型为 `OllamaContainer` 的容器 |
| `OpenSearchConnectionDetails` | 类型为 `OpenSearchContainer` 的容器 |
| `QdrantConnectionDetails` | 类型为 `QdrantContainer` 的容器 |
| `TypesenseConnectionDetails` | 类型为 `TypesenseContainer` 的容器 |
| `WeaviateConnectionDetails` | 类型为 `WeaviateContainer` 的容器 |

> [!quote]- 英文原文
> | Connection Details | Matched on |
> | --- | --- |
> | `AwsOpenSearchConnectionDetails` | Containers of type `LocalStackContainer` |
> | `ChromaConnectionDetails` | Containers of type `ChromaDBContainer` |
> | `McpSseClientConnectionDetails` | Containers of type `DockerMcpGatewayContainer` |
> | `MilvusServiceClientConnectionDetails` | Containers of type `MilvusContainer` |
> | `OllamaConnectionDetails` | Containers of type `OllamaContainer` |
> | `OpenSearchConnectionDetails` | Containers of type `OpenSearchContainer` |
> | `QdrantConnectionDetails` | Containers of type `QdrantContainer` |
> | `TypesenseConnectionDetails` | Containers of type `TypesenseContainer` |
> | `WeaviateConnectionDetails` | Containers of type `WeaviateContainer` |

更多服务连接由 Spring Boot 模块 `spring-boot-testcontainers` 提供。完整列表请参阅 [Testcontainers 服务连接](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html#testing.testcontainers.service-connections)的文档页面。

> [!quote]- 英文原文
> More service connections are provided by the spring boot module `spring-boot-testcontainers`. Refer to the [Testcontainers Service Connections](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html#testing.testcontainers.service-connections) documentation page for the full list.

**来源**：[Testcontainers](https://docs.spring.io/spring-ai/reference/evaluation/testcontainers.html) · Spring AI 2.1.1 · 译于 2026-12-20
