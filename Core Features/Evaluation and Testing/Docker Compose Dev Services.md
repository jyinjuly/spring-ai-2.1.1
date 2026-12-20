---
title: Docker Compose 开发服务
source: https://docs.spring.io/spring-ai/reference/evaluation/docker-compose.html
source_title: Docker Compose
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Docker Compose 开发服务（Docker Compose）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 为通过 Docker Compose 运行的模型服务或向量存储建立连接提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for establishing a connection to a model service or vector store running via Docker Compose. To enable it, add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
   <groupId>org.springframework.ai</groupId>
   <artifactId>spring-ai-spring-boot-docker-compose</artifactId>
   <scope>runtime</scope>
   <optional>true</optional>
</dependency>
```

或者添加到 Gradle 的 `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    developmentOnly 'org.springframework.ai:spring-ai-spring-boot-docker-compose'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 服务连接（Service Connections）

以下服务连接工厂在 `spring-ai-spring-boot-docker-compose` 模块中提供：

> [!quote]- 英文原文
> The following service connection factories are provided in the `spring-ai-spring-boot-docker-compose` module:

| 连接详情 | 匹配依据 |
| --- | --- |
| `AwsOpenSearchConnectionDetails` | 名为 `localstack/localstack` 的容器 |
| `ChromaConnectionDetails` | 名为 `chromadb/chroma`、`ghcr.io/chroma-core/chroma` 的容器 |
| `MilvusServiceClientConnectionDetails` | 名为 `milvusdb/milvus` 的容器 |
| `OllamaConnectionDetails` | 名为 `ollama/ollama` 的容器 |
| `OpenSearchConnectionDetails` | 名为 `opensearchproject/opensearch` 的容器 |
| `QdrantConnectionDetails` | 名为 `qdrant/qdrant` 的容器 |
| `TypesenseConnectionDetails` | 名为 `typesense/typesense` 的容器 |
| `WeaviateConnectionDetails` | 名为 `semitechnologies/weaviate`、`cr.weaviate.io/semitechnologies/weaviate` 的容器 |
| `McpSseClientConnectionDetails` | 名为 `docker/mcp-gateway` 的容器 |

> [!quote]- 英文原文
> | Connection Details | Matched on |
> | --- | --- |
> | `AwsOpenSearchConnectionDetails` | Containers named `localstack/localstack` |
> | `ChromaConnectionDetails` | Containers named `chromadb/chroma`, `ghcr.io/chroma-core/chroma` |
> | `MilvusServiceClientConnectionDetails` | Containers named `milvusdb/milvus` |
> | `OllamaConnectionDetails` | Containers named `ollama/ollama` |
> | `OpenSearchConnectionDetails` | Containers named `opensearchproject/opensearch` |
> | `QdrantConnectionDetails` | Containers named `qdrant/qdrant` |
> | `TypesenseConnectionDetails` | Containers named `typesense/typesense` |
> | `WeaviateConnectionDetails` | Containers named `semitechnologies/weaviate`, `cr.weaviate.io/semitechnologies/weaviate` |
> | `McpSseClientConnectionDetails` | Containers named `docker/mcp-gateway` |

更多服务连接由 Spring Boot 模块 `spring-boot-docker-compose` 提供。完整列表请参阅 [Docker Compose 支持](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.docker-compose)的文档页面。

> [!quote]- 英文原文
> More service connections are provided by the spring boot module `spring-boot-docker-compose`. Refer to the [Docker Compose Support](https://docs.spring.io/spring-boot/reference/features/dev-services.html#features.dev-services.docker-compose) documentation page for the full list.

**来源**：[Docker Compose](https://docs.spring.io/spring-ai/reference/evaluation/docker-compose.html) · Spring AI 2.1.1 · 译于 2026-12-20
