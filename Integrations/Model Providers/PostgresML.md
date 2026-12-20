---
title: PostgresML 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/postgresml.html
source_title: PostgresML Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# PostgresML 嵌入（PostgresML Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 PostgresML 文本嵌入模型。

> [!quote]- 英文原文
> Spring AI supports the PostgresML text embeddings models.

嵌入是文本的一种数值表示。它们把单词和句子表示为向量——即一个数字数组。嵌入可用于查找相似的文本片段（通过距离度量比较数值向量的相似性），也可以作为其他机器学习模型的输入特征，因为大多数算法无法直接处理文本。

> [!quote]- 英文原文
> Embeddings are a numeric representation of text. They are used to represent words and sentences as vectors, an array of numbers. Embeddings can be used to find similar pieces of text, by comparing the similarity of the numeric vectors using a distance measure, or they can be used as input features for other machine learning models, since most algorithms can’t use text directly.

在 PostgresML 中，许多预训练的 LLM 都可以用来从文本生成嵌入。你可以浏览 Hugging Face 上所有可用的[模型](https://huggingface.co/models?library=sentence-transformers)，以找到最佳方案。

> [!quote]- 英文原文
> Many pre-trained LLMs can be used to generate embeddings from text within PostgresML. You can browse all the [models](https://huggingface.co/models?library=sentence-transformers) available to find the best solution on Hugging Face.

## 添加仓库与 BOM（Add Repositories and BOM）

Spring AI 制品发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将这些仓库添加到你的构建系统中。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为便于依赖管理，Spring AI 提供了一个 BOM（bill of materials，材料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统中。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 PostgresML 嵌入模型提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the PostgresML Embedding Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-postgresml-embedding</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-postgresml-embedding'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

使用 `spring.ai.postgresml.embedding.*` 属性来配置你的 `PostgresMlEmbeddingModel`。

> [!quote]- 英文原文
> Use the `spring.ai.postgresml.embedding.*` properties to configure your `PostgresMlEmbeddingModel`. links

### 嵌入属性（Embedding Properties）

> [!note] 说明
> 嵌入自动配置的启用与禁用，现在通过带 `spring.ai.model.embedding` 前缀的顶层属性来配置。
>
> 要启用，请设置 `spring.ai.model.embedding=postgresml`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.embedding=none`（或任何与 postgresml 不匹配的值）。
>
> 这一变更的目的是允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding=postgresml (It is enabled by default)
>
> To disable, spring.ai.model.embedding=none (or any value which doesn’t match postgresml)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.postgresml.embedding` 是用于配置 PostgresML 嵌入的 `EmbeddingModel` 实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.postgresml.embedding` is property prefix that configures the `EmbeddingModel` implementation for PostgresML embeddings.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding` | 启用 PostgresML 嵌入模型。 | postgresml |
| `spring.ai.postgresml.embedding.create-extension` | 执行 SQL 'CREATE EXTENSION IF NOT EXISTS pgml' 以启用扩展 | false |
| `spring.ai.postgresml.embedding.transformer` | 用于嵌入的 Hugging Face transformer 模型。 | distilbert-base-uncased |
| `spring.ai.postgresml.embedding.kwargs` | 额外的 transformer 专用选项。 | 空映射 |
| `spring.ai.postgresml.embedding.vector-type` | 用于嵌入的 PostgresML 向量类型。支持两个选项：`PG_ARRAY` 和 `PG_VECTOR`。 | PG_ARRAY |
| `spring.ai.postgresml.embedding.metadata-mode` | 文档元数据聚合模式 | EMBED |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding | Enable PostgresML embedding model. | postgresml |
> | spring.ai.postgresml.embedding.create-extension | Execute the SQL 'CREATE EXTENSION IF NOT EXISTS pgml' to enable the extension | false |
> | spring.ai.postgresml.embedding.transformer | The Hugging Face transformer model to use for the embedding. | distilbert-base-uncased |
> | spring.ai.postgresml.embedding.kwargs | Additional transformer specific options. | empty map |
> | spring.ai.postgresml.embedding.vector-type | PostgresML vector type to use for the embedding. Two options are supported: `PG_ARRAY` and `PG_VECTOR`. | PG_ARRAY |
> | spring.ai.postgresml.embedding.metadata-mode | Document metadata aggregation mode | EMBED |

> [!tip] 提示
> 所有以 `spring.ai.postgresml.embedding` 为前缀的属性，都可以在运行时通过在 `EmbeddingRequest` 调用中添加特定于请求的[[PostgresML#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.postgresml.embedding` can be overridden at runtime by adding a request specific [[PostgresML#运行时选项（Runtime Options）|Runtime Options]] to the `EmbeddingRequest` call.

## 运行时选项（Runtime Options）

使用 [PostgresMlEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-postgresml/src/main/java/org/springframework/ai/postgresml/PostgresMlEmbeddingOptions.java) 为 `PostgresMlEmbeddingModel` 配置选项，例如要使用的模型等。

> [!quote]- 英文原文
> Use the [PostgresMlEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-postgresml/src/main/java/org/springframework/ai/postgresml/PostgresMlEmbeddingOptions.java) to configure the `PostgresMlEmbeddingModel` with options, such as the model to use and etc.

启动时，你可以将 `PostgresMlEmbeddingOptions` 传递给 `PostgresMlEmbeddingModel` 构造函数，以配置所有嵌入请求使用的默认选项。

> [!quote]- 英文原文
> On start you can pass a `PostgresMlEmbeddingOptions` to the `PostgresMlEmbeddingModel` constructor to configure the default options used for all embedding requests.

运行时，你可以在 `EmbeddingRequest` 中使用 `PostgresMlEmbeddingOptions` 来覆盖默认选项。

> [!quote]- 英文原文
> At run-time you can override the default options, using a `PostgresMlEmbeddingOptions` in your `EmbeddingRequest`.

例如，为特定请求覆盖默认模型名称：

> [!quote]- 英文原文
> For example to override the default model name for a specific request:

```java
EmbeddingResponse embeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
            PostgresMlEmbeddingOptions.builder()
                .transformer("intfloat/e5-small")
                .vectorType(VectorType.PG_ARRAY)
                .kwargs(Map.of("device", "gpu"))
                .build()));
```

## 示例控制器（Sample Controller）

这将创建一个 `EmbeddingModel` 实现，你可以将其注入到你的类中。下面是一个使用该 `EmbeddingModel` 实现的简单 `@Controller` 类示例。

> [!quote]- 英文原文
> This will create a `EmbeddingModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the `EmbeddingModel` implementation.

```application.properties
spring.ai.postgresml.embedding.transformer=distilbert-base-uncased
spring.ai.postgresml.embedding.vector-type=PG_ARRAY
spring.ai.postgresml.embedding.metadata-mode=EMBED
spring.ai.postgresml.embedding.kwargs.device=cpu
```

```java
@RestController
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    @Autowired
    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/ai/embedding")
    public Map embed(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        EmbeddingResponse embeddingResponse = this.embeddingModel.embedForResponse(List.of(message));
        return Map.of("embedding", embeddingResponse);
    }
}
```

## 手动配置（Manual configuration）

如果不使用 Spring Boot 自动配置，你可以手动创建 `PostgresMlEmbeddingModel`。为此，请将 `spring-ai-postgresml` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Instead of using the Spring Boot auto-configuration, you can create the `PostgresMlEmbeddingModel` manually. For this add the `spring-ai-postgresml` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-postgresml</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-postgresml'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `PostgresMlEmbeddingModel` 实例，并用它计算两段输入文本之间的相似度：

> [!quote]- 英文原文
> Next, create an `PostgresMlEmbeddingModel` instance and use it to compute the similarity between two input texts:

```java
var jdbcTemplate = new JdbcTemplate(dataSource); // your posgresml data source

PostgresMlEmbeddingModel embeddingModel = new PostgresMlEmbeddingModel(this.jdbcTemplate,
        PostgresMlEmbeddingOptions.builder()
            .transformer("distilbert-base-uncased") // huggingface transformer model name.
            .vectorType(VectorType.PG_VECTOR) //vector type in PostgreSQL.
            .kwargs(Map.of("device", "cpu")) // optional arguments.
            .metadataMode(MetadataMode.EMBED) // Document metadata mode.
            .build());

embeddingModel.afterPropertiesSet(); // initialize the jdbc template and database.

EmbeddingResponse embeddingResponse = this.embeddingModel
	.embedForResponse(List.of("Hello World", "World is big and salvation is near"));
```

> [!note] 说明
> 手动创建时，你必须在设置属性之后、使用客户端之前调用 `afterPropertiesSet()`。
>
> 将 PostgresMlEmbeddingModel 创建为 `@Bean` 更方便（也更推荐）。这样就不必手动调用 `afterPropertiesSet()`：

> [!quote]- 英文原文
> When created manually, you must call the `afterPropertiesSet()` after setting the properties and before using the client.
> It is more convenient (and preferred) to create the PostgresMlEmbeddingModel as a `@Bean`.
> Then you don’t have to call the `afterPropertiesSet()` manually:

```java
@Bean
public EmbeddingModel embeddingModel(JdbcTemplate jdbcTemplate) {
    return new PostgresMlEmbeddingModel(jdbcTemplate,
        PostgresMlEmbeddingOptions.builder()
             ....
            .build());
}
```

**来源**：[PostgresML Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/postgresml.html) · Spring AI 2.1.1 · 译于 2026-12-20
