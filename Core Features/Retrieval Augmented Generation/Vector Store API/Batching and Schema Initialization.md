---
title: 批处理与 Schema 初始化
source: https://docs.spring.io/spring-ai/reference/rag/vector-store/batching.html
source_title: Batching and Schema Initialization
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 批处理与 Schema 初始化（Batching and Schema Initialization）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 批处理策略（Batching Strategy）

在使用向量存储时，通常需要嵌入大量文档。虽然一次性调用嵌入所有文档看起来很简单，但这种方式可能会引发问题。嵌入模型将文本作为 token 处理，并且有最大 token 限制，通常称为上下文窗口大小。该限制约束了单次嵌入请求中可处理的文本量。试图在一次调用中嵌入过多 token 可能会导致错误，或产生被截断的嵌入。

> [!quote]- 英文原文
> When working with vector stores, it’s often necessary to embed large numbers of documents. While it might seem straightforward to make a single call to embed all documents at once, this approach can lead to issues. Embedding models process text as tokens and have a maximum token limit, often referred to as the context window size. This limit restricts the amount of text that can be processed in a single embedding request. Attempting to embed too many tokens in one call can result in errors or truncated embeddings.

为了解决这一 token 限制，Spring AI 实现了批处理策略。该方法将大批文档拆分成较小的批次，使其能够容纳在嵌入模型的最大上下文窗口内。批处理不仅解决了 token 限制问题，还能提升性能，并更高效地利用 API 速率限制。

> [!quote]- 英文原文
> To address this token limit, Spring AI implements a batching strategy. This approach breaks down large sets of documents into smaller batches that fit within the embedding model’s maximum context window. Batching not only solves the token limit issue but can also lead to improved performance and more efficient use of API rate limits.

Spring AI 通过 `BatchingStrategy` 接口提供此功能，该接口允许根据文档的 token 数将其分成子批次进行处理。

> [!quote]- 英文原文
> Spring AI provides this functionality through the `BatchingStrategy` interface, which allows for processing documents in sub-batches based on their token counts.

核心的 `BatchingStrategy` 接口定义如下：

> [!quote]- 英文原文
> The core `BatchingStrategy` interface is defined as follows:

```java
public interface BatchingStrategy {
    List<List<Document>> batch(List<Document> documents);
}
```

该接口定义了一个方法 `batch`，它接收一个文档列表，并返回由文档批次组成的列表。

> [!quote]- 英文原文
> This interface defines a single method, `batch`, which takes a list of documents and returns a list of document batches.

### 默认实现（Default Implementation）

Spring AI 提供了一个名为 `TokenCountBatchingStrategy` 的默认实现。该策略根据文档的 token 数进行分批，确保每个批次都不超过计算得出的最大输入 token 数。

> [!quote]- 英文原文
> Spring AI provides a default implementation called `TokenCountBatchingStrategy`. This strategy batches documents based on their token counts, ensuring that each batch does not exceed a calculated maximum input token count.

`TokenCountBatchingStrategy` 的关键特性：

1. 使用 [OpenAI 的最大输入 token 数](https://developers.openai.com/api/docs/guides/embeddings#embedding-models)（8191）作为默认上限。

2. 包含一个预留百分比（默认 10%），为可能的额外开销提供缓冲。

3. 按以下公式计算实际的最大输入 token 数：`actualMaxInputTokenCount = originalMaxInputTokenCount * (1 - RESERVE_PERCENTAGE)`

> [!quote]- 英文原文
> Key features of `TokenCountBatchingStrategy`:
>
> 1. Uses [OpenAI’s max input token count](https://developers.openai.com/api/docs/guides/embeddings#embedding-models) (8191) as the default upper limit.
>
> 2. Incorporates a reserve percentage (default 10%) to provide a buffer for potential overhead.
>
> 3. Calculates the actual max input token count as: `actualMaxInputTokenCount = originalMaxInputTokenCount * (1 - RESERVE_PERCENTAGE)`

该策略会估算每个文档的 token 数，将它们分组到不超过最大输入 token 数的批次中，并在单个文档超过该限制时抛出异常。

> [!quote]- 英文原文
> The strategy estimates the token count for each document, groups them into batches without exceeding the max input token count, and throws an exception if a single document exceeds this limit.

你也可以自定义 `TokenCountBatchingStrategy`，以更好地满足你的具体需求。为此，可以在 Spring Boot 的 `@Configuration` 类中用自定义参数创建新实例。

> [!quote]- 英文原文
> You can also customize the `TokenCountBatchingStrategy` to better suit your specific requirements. This can be done by creating a new instance with custom parameters in a Spring Boot `@Configuration` class.

下面是一个如何创建自定义 `TokenCountBatchingStrategy` bean 的示例：

> [!quote]- 英文原文
> Here’s an example of how to create a custom `TokenCountBatchingStrategy` bean:

```java
@Configuration
public class EmbeddingConfig {
    @Bean
    public BatchingStrategy customTokenCountBatchingStrategy() {
        return new TokenCountBatchingStrategy(
            EncodingType.CL100K_BASE,  // Specify the encoding type
            8000,                      // Set the maximum input token count
            0.1                        // Set the reserve percentage
        );
    }
}
```

在此配置中：

1. `EncodingType.CL100K_BASE`：指定用于 token 化的编码类型。`JTokkitTokenCountEstimator` 使用该编码类型来准确估算 token 数。

2. `8000`：设置最大输入 token 数。该值应小于或等于嵌入模型的最大上下文窗口大小。

3. `0.1`：设置预留百分比，即从最大输入 token 数中预留的 token 比例。这在处理过程中为可能的 token 数增长创建缓冲。

> [!quote]- 英文原文
> In this configuration:
>
> 1. `EncodingType.CL100K_BASE`: Specifies the encoding type used for tokenization. This encoding type is used by the `JTokkitTokenCountEstimator` to accurately estimate token counts.
>
> 2. `8000`: Sets the maximum input token count. This value should be less than or equal to the maximum context window size of your embedding model.
>
> 3. `0.1`: Sets the reserve percentage. The percentage of tokens to reserve from the max input token count. This creates a buffer for potential token count increases during processing.

默认情况下，该构造函数使用 `Document.DEFAULT_CONTENT_FORMATTER` 进行内容格式化，使用 `MetadataMode.NONE` 处理元数据。如果需要自定义这些参数，可以使用附带额外参数的完整构造函数。

> [!quote]- 英文原文
> By default, this constructor uses `Document.DEFAULT_CONTENT_FORMATTER` for content formatting and `MetadataMode.NONE` for metadata handling. If you need to customize these parameters, you can use the full constructor with additional parameters.

定义之后，向量存储的自动配置会使用这个 bean 替代默认策略。向量存储在对所添加的文档进行嵌入时，会将它的 `BatchingStrategy` 传给 `EmbeddingModel`。

> [!quote]- 英文原文
> Once defined, the vector store auto-configurations use this bean in place of the default strategy. A vector store passes its `BatchingStrategy` to the `EmbeddingModel` when it embeds the documents it adds.

`TokenCountBatchingStrategy` 内部使用 `TokenCountEstimator`（具体为 `JTokkitTokenCountEstimator`）来计算 token 数，以便高效地分批。这确保了基于所指定编码类型的准确 token 估算。

> [!quote]- 英文原文
> The `TokenCountBatchingStrategy` internally uses a `TokenCountEstimator` (specifically, `JTokkitTokenCountEstimator`) to calculate token counts for efficient batching. This ensures accurate token estimation based on the specified encoding type.

此外，`TokenCountBatchingStrategy` 还提供了灵活性：你可以传入自己实现的 `TokenCountEstimator` 接口。借助这一特性，你可以使用针对具体需求量身定制的 token 计数策略。例如：

> [!quote]- 英文原文
> Additionally, `TokenCountBatchingStrategy` provides flexibility by allowing you to pass in your own implementation of the `TokenCountEstimator` interface. This feature enables you to use custom token counting strategies tailored to your specific needs. For example:

```java
TokenCountEstimator customEstimator = new YourCustomTokenCountEstimator();
TokenCountBatchingStrategy strategy = new TokenCountBatchingStrategy(
		this.customEstimator,
    8000,  // maxInputTokenCount
    0.1,   // reservePercentage
    Document.DEFAULT_CONTENT_FORMATTER,
    MetadataMode.NONE
);
```

### 使用自动截断（Working with Auto-Truncation）

某些嵌入模型（例如 Google Vertex AI text embedding）支持 `auto_truncate` 特性。启用后，模型会静默截断超过最大大小的文本输入并继续处理；禁用时，对于过大的输入则会抛出明确的错误。

> [!quote]- 英文原文
> Some embedding models, such as Google Vertex AI text embedding, support an `auto_truncate` feature. When enabled, the model silently truncates text inputs that exceed the maximum size and continues processing; when disabled, it throws an explicit error for inputs that are too large.

将自动截断与批处理策略一起使用时，必须为批处理策略配置比模型实际最大值高得多的输入 token 数。这样可以防止批处理策略对大型文档抛出异常，让嵌入模型在内部处理截断。

> [!quote]- 英文原文
> When using auto-truncation with the batching strategy, you must configure your batching strategy with a much higher input token count than the model’s actual maximum. This prevents the batching strategy from raising exceptions for large documents, allowing the embedding model to handle truncation internally.

#### 自动截断的配置（Configuration for Auto-Truncation）

启用自动截断时，请将批处理策略的最大输入 token 数设置得远高于模型的实际限制。这样可以防止批处理策略对大型文档抛出异常，让嵌入模型在内部处理截断。

> [!quote]- 英文原文
> When enabling auto-truncation, set your batching strategy’s maximum input token count much higher than the model’s actual limit. This prevents the batching strategy from raising exceptions for large documents, allowing the embedding model to handle truncation internally.

下面是一个示例配置，展示如何为 Vertex AI 启用自动截断并使用自定义 `BatchingStrategy`，然后将其用于 PgVectorStore：

> [!quote]- 英文原文
> Here’s an example configuration for using Vertex AI with auto-truncation and custom `BatchingStrategy` and then using them in the PgVectorStore:

```java
@Configuration
public class AutoTruncationEmbeddingConfig {

    @Bean
    public VertexAiTextEmbeddingModel vertexAiEmbeddingModel(
            VertexAiEmbeddingConnectionDetails connectionDetails) {

        VertexAiTextEmbeddingOptions options = VertexAiTextEmbeddingOptions.builder()
                .model(VertexAiTextEmbeddingOptions.DEFAULT_MODEL_NAME)
                .autoTruncate(true)  // Enable auto-truncation
                .build();

        return new VertexAiTextEmbeddingModel(connectionDetails, options);
    }

    @Bean
    public BatchingStrategy batchingStrategy() {
        // Only use a high token limit if auto-truncation is enabled in your embedding model.
        // Set a much higher token count than the model actually supports
        // (e.g., 132,900 when Vertex AI supports only up to 20,000)
        return new TokenCountBatchingStrategy(
                EncodingType.CL100K_BASE,
                132900,  // Artificially high limit
                0.1      // 10% reserve
        );
    }

    @Bean
    public VectorStore vectorStore(JdbcTemplate jdbcTemplate, EmbeddingModel embeddingModel, BatchingStrategy batchingStrategy) {
        return PgVectorStore.builder(jdbcTemplate, embeddingModel)
            .batchingStrategy(batchingStrategy)  // use the custom strategy
            // other properties omitted here
            .build();
    }
}
```

在此配置中：

1. 嵌入模型已启用自动截断，因此能够妥善处理过大的输入。

2. 批处理策略使用了一个人为设定的高 token 上限（132,900），远大于模型的实际限制（20,000）。

3. 向量存储使用已配置的嵌入模型和自定义的 `BatchingStrategy` bean。

> [!quote]- 英文原文
> In this configuration:
>
> 1. The embedding model has auto-truncation enabled, allowing it to handle oversized inputs gracefully.
>
> 2. The batching strategy uses an artificially high token limit (132,900) that’s much larger than the actual model limit (20,000).
>
> 3. The vector store uses the configured embedding model and the custom `BatchingStrategy` bean.

#### 为什么这样可行（Why This Works）

此方法之所以可行，是因为：

1. `TokenCountBatchingStrategy` 会检查是否有单个文档超过配置的最大值；如果有，就抛出 `IllegalArgumentException`。

2. 通过在批处理策略中设置非常高的上限，我们确保这一检查永远不会失败。

3. 超过模型限制的文档或批次会被静默截断，并由嵌入模型的自动截断特性处理。

> [!quote]- 英文原文
> This approach works because:
>
> 1. The `TokenCountBatchingStrategy` checks if any single document exceeds the configured maximum and throws an `IllegalArgumentException` if it does.
>
> 2. By setting a very high limit in the batching strategy, we ensure that this check never fails.
>
> 3. Documents or batches exceeding the model’s limit are silently truncated and processed by the embedding model’s auto-truncation feature.

#### 最佳实践（Best Practices）

使用自动截断时：

- 将批处理策略的最大输入 token 数设置为至少是模型实际限制的 5-10 倍，以避免批处理策略过早抛出异常。

- 持续关注日志中来自嵌入模型的截断警告（注意：并非所有模型都会记录截断事件）。

- 考虑静默截断对嵌入质量的影响。

- 用示例文档进行测试，确保被截断的嵌入仍能满足你的需求。

- 为后续维护者记录这一配置，因为它并非标准做法。

> [!quote]- 英文原文
> When using auto-truncation:
>
> - Set the batching strategy’s max input token count to be at least 5-10x larger than the model’s actual limit to avoid premature exceptions from the batching strategy.
>
> - Monitor your logs for truncation warnings from the embedding model (note: not all models log truncation events).
>
> - Consider the implications of silent truncation on your embedding quality.
>
> - Test with sample documents to ensure truncated embeddings still meet your requirements.
>
> - Document this configuration for future maintainers, as it is non-standard.

> [!caution] 谨慎
> 虽然自动截断可以防止错误，但它可能导致嵌入不完整。长文档末尾的重要信息可能会丢失。如果你的应用需要嵌入全部内容，请在嵌入之前将文档拆分为较小的数据块。

> [!quote]- 英文原文
> While auto-truncation prevents errors, it can result in incomplete embeddings. Important information at the end of long documents may be lost. If your application requires all content to be embedded, split documents into smaller chunks before embedding.

#### Spring Boot 自动配置（Spring Boot Auto-Configuration）

如果你使用 Spring Boot 自动配置，则必须提供自定义的 `BatchingStrategy` bean，以覆盖 Spring AI 默认提供的实现：

> [!quote]- 英文原文
> If you’re using Spring Boot auto-configuration, you must provide a custom `BatchingStrategy` bean to override the default one that comes with Spring AI:

```java
@Bean
public BatchingStrategy customBatchingStrategy() {
    // This bean will override the default BatchingStrategy
    return new TokenCountBatchingStrategy(
            EncodingType.CL100K_BASE,
            132900,  // Much higher than model's actual limit
            0.1
    );
}
```

该 bean 在应用上下文中的存在，会替换自动配置的向量存储所使用的默认批处理策略。

> [!quote]- 英文原文
> The presence of this bean in your application context replaces the default batching strategy of the auto-configured vector stores.

### 自定义实现（Custom Implementation）

虽然 `TokenCountBatchingStrategy` 提供了稳健的默认实现，但你仍可以自定义批处理策略以满足具体需求。这可以通过 Spring Boot 的自动配置来完成。

> [!quote]- 英文原文
> While `TokenCountBatchingStrategy` provides a robust default implementation, you can customize the batching strategy to fit your specific needs. This can be done through Spring Boot’s auto-configuration.

要自定义批处理策略，请在 Spring Boot 应用中定义一个 `BatchingStrategy` bean：

> [!quote]- 英文原文
> To customize the batching strategy, define a `BatchingStrategy` bean in your Spring Boot application:

```java
@Configuration
public class EmbeddingConfig {
    @Bean
    public BatchingStrategy customBatchingStrategy() {
        return new CustomBatchingStrategy();
    }
}
```

之后，自动配置的向量存储就会使用这个自定义的 `BatchingStrategy`。如果你自己构建向量存储，请通过其 builder 的 `batchingStrategy(…​)` 方法传入该策略。

> [!quote]- 英文原文
> The auto-configured vector stores then use this custom `BatchingStrategy`. If you build a vector store yourself, pass the strategy with the `batchingStrategy(…​)` method of its builder.

> [!note] 说明
> Spring AI 支持的向量存储已配置为使用默认的 `TokenCountBatchingStrategy`。

> [!quote]- 英文原文
> Vector stores supported by Spring AI are configured to use the default `TokenCountBatchingStrategy`.

## Schema 初始化（Schema Initialization）

某些向量存储要求在使用前初始化其后端 schema。默认情况下，它不会为你初始化。你必须显式启用：为相应的构造函数参数传入一个 `boolean` 值；如果使用 Spring Boot，则在 `application.properties` 或 `application.yml` 中将相应的 `initialize-schema` 属性设为 `true`。具体属性名请查阅你所使用的向量存储的文档。

> [!quote]- 英文原文
> Some vector stores require their backend schema to be initialized before usage. It will not be initialized for you by default. You must opt-in, by passing a `boolean` for the appropriate constructor argument or, if using Spring Boot, setting the appropriate `initialize-schema` property to `true` in `application.properties` or `application.yml`. Check the documentation for the vector store you are using for the specific property name.

**来源**：[Batching and Schema Initialization](https://docs.spring.io/spring-ai/reference/rag/vector-store/batching.html) · Spring AI 2.1.1 · 译于 2026-12-20
