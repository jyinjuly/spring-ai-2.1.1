---
title: Oracle Coherence 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/coherence.html
source_title: Oracle Coherence
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Oracle Coherence 向量存储（Oracle Coherence）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本页介绍如何将 Oracle Coherence 24.09 或更高版本用作 `VectorStore`。

> [!quote]- 英文原文
> This page describes how to use Oracle Coherence 24.09 or later as a `VectorStore`.

`CoherenceVectorStore` 支持：

- 维度未指定或固定的向量。

- 可配置的相似度搜索距离类型。

- 向量索引，可以是 HNSW 或二值量化。

- 精确与近似相似度搜索。

- [[Metadata Filters|元数据过滤器]]表达式。

> [!quote]- 英文原文
> The `CoherenceVectorStore` supports:
>
> - Vectors with unspecified or fixed dimensions.
>
> - A configurable distance type for similarity search.
>
> - Vector indexes, either HNSW or binary quantization.
>
> - Exact and approximate similarity search.
>
> - [[Metadata Filters|Metadata filter]] expressions.

## 依赖（Dependency）

将 Coherence 向量存储模块添加到你的项目中：

> [!quote]- 英文原文
> Add the Coherence vector store module to your project:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-coherence-store</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-coherence-store'
}
```

> [!tip] 提示
> 请参考[[Project Setup#依赖管理（Dependency Management）|依赖管理]]，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] to add the Spring AI BOM to your build file.

Spring AI 不为这个存储提供 Spring Boot starter 或自动配置。你需要自行创建 `CoherenceVectorStore` bean。

> [!quote]- 英文原文
> Spring AI does not provide a Spring Boot starter or auto-configuration for this store. You create the `CoherenceVectorStore` bean yourself.

## 手动配置（Manual Configuration）

该存储需要一个 Coherence `Session` 和一个 `EmbeddingModel`：

> [!quote]- 英文原文
> The store needs a Coherence `Session` and an `EmbeddingModel`:

```java
@Bean
public VectorStore vectorStore(Session session, EmbeddingModel embeddingModel) {
    return CoherenceVectorStore.builder(session, embeddingModel)
        .mapName("spring-ai-documents")
        .distanceType(CoherenceVectorStore.DistanceType.COSINE)
        .indexType(CoherenceVectorStore.IndexType.HNSW)
        .build();
}
```

| 构建器方法 | 描述 | 默认值 |
| --- | --- | --- |
| `mapName` | 保存文档的 Coherence map 名称。 | `spring-ai-documents` |
| `distanceType` | 相似度搜索所用的距离：`COSINE`、`IP`（内积）或 `L2`（平方欧氏距离）。 | `COSINE` |
| `indexType` | 向量索引：`NONE`（精确的暴力搜索）、`BINARY`（二值量化）或 `HNSW`。 | `NONE` |
| `forcedNormalization` | 向量在被摄取时是否进行归一化。相似度阈值只有在被摄取的向量已归一化时，才能与 `COSINE` 和 `IP` 距离类型一起使用。 | `false` |

> [!quote]- 英文原文
> | Builder method | Description | Default |
> | --- | --- | --- |
> | `mapName` | The name of the Coherence map that holds the documents. | `spring-ai-documents` |
> | `distanceType` | The distance used for similarity search: `COSINE`, `IP` (inner product) or `L2` (squared Euclidean distance). | `COSINE` |
> | `indexType` | The vector index: `NONE` (exact, brute-force search), `BINARY` (binary quantization) or `HNSW`. | `NONE` |
> | `forcedNormalization` | Whether vectors are normalized when they are ingested. A similarity threshold can be used only with the `COSINE` and `IP` distance types when the ingested vectors are normalized. | `false` |

## 访问原生客户端（Accessing the Native Client）

Coherence 向量存储的实现通过 `getNativeClient()` 方法提供对底层原生 Coherence 客户端（`Session`）的访问：

> [!quote]- 英文原文
> The Coherence Vector Store implementation provides access to the underlying native Coherence client (`Session`) through the `getNativeClient()` method:

```java
CoherenceVectorStore vectorStore = context.getBean(CoherenceVectorStore.class);
Optional<Session> nativeClient = vectorStore.getNativeClient();

if (nativeClient.isPresent()) {
    Session session = nativeClient.get();
    // Use the native client for Coherence-specific operations
}
```

原生客户端让你能够访问可能未通过 `VectorStore` 接口暴露的 Coherence 特有功能与操作。

> [!quote]- 英文原文
> The native client gives you access to Coherence-specific features and operations that might not be exposed through the `VectorStore` interface.

**来源**：[Oracle Coherence](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/coherence.html) · Spring AI 2.1.1 · 译于 2026-12-20
