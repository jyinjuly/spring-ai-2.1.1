---
title: Ollama 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/ollama/embeddings.html
source_title: Ollama Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Ollama 嵌入（Ollama Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

借助 [Ollama](https://ollama.ai/)，你可以在本地运行各种 [AI 模型](https://ollama.com/search?c=embedding)并从中生成嵌入。嵌入是由浮点数组成的向量（列表）。两个向量之间的距离衡量它们之间的相关程度：距离小表示相关性高，距离大表示相关性低。

> [!quote]- 英文原文
> With [Ollama](https://ollama.ai/) you can run various [AI Models](https://ollama.com/search?c=embedding) locally and generate embeddings from them. An embedding is a vector (list) of floating point numbers. The distance between two vectors measures their relatedness. Small distances suggest high relatedness and large distances suggest low relatedness.

`OllamaEmbeddingModel` 实现基于 Ollama 的 [Embeddings API](https://github.com/ollama/ollama/blob/main/docs/api.md#generate-embeddings) 端点。

> [!quote]- 英文原文
> The `OllamaEmbeddingModel` implementation leverages the Ollama [Embeddings API](https://github.com/ollama/ollama/blob/main/docs/api.md#generate-embeddings) endpoint.

## 先决条件（Prerequisites）

你首先需要能够访问一个 Ollama 实例。有几种选择，包括以下几种：

- 在你的本机[下载并安装 Ollama](https://ollama.com/download)。

- 配置并通过 Testcontainers [[Testcontainers|运行 Ollama]]。

> [!quote]- 英文原文
> You first need access to an Ollama instance. There are a few options, including the following:
>
> - [Download and install Ollama](https://ollama.com/download) on your local machine.
>
> - Configure and [[Testcontainers|run Ollama via Testcontainers]].

你可以从 [Ollama 模型库](https://ollama.com/search?c=embedding)拉取你想在应用中使用的模型：

> [!quote]- 英文原文
> You can pull the models you want to use in your application from the [Ollama model library](https://ollama.com/search?c=embedding):

```shellscript
ollama pull <model-name>
```

你也可以拉取成千上万个免费的 [GGUF Hugging Face 模型](https://huggingface.co/models?library=gguf&sort=trending)中的任意一个：

> [!quote]- 英文原文
> You can also pull any of the thousands, free, [GGUF Hugging Face Models](https://huggingface.co/models?library=gguf&sort=trending):

```shellscript
ollama pull hf.co/<username>/<model-repository>
```

或者，你可以启用自动下载任意所需模型的选项：[[Ollama Embeddings#自动拉取模型（Auto-pulling Models）|自动拉取模型]]。

> [!quote]- 英文原文
> Alternatively, you can enable the option to download automatically any needed model: [[Ollama Embeddings#自动拉取模型（Auto-pulling Models）|Auto-pulling Models]].

## 自动配置（Auto-configuration）

Spring AI 为 Ollama 嵌入模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到你的 Maven `pom.xml` 或 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Ollama Embedding Model. To enable it add the following dependency to your Maven `pom.xml` or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
   <groupId>org.springframework.ai</groupId>
   <artifactId>spring-ai-starter-model-ollama</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-ollama'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。Spring AI 构件发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅“仓库”一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file. Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the Repositories section to add these repositories to your build system.

### 基础属性（Base Properties）

前缀 `spring.ai.ollama` 是用于配置与 Ollama 连接的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.ollama` is the property prefix to configure the connection to Ollama

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.ollama.base-url | Ollama API 服务器运行的基础 URL。 | `http://localhost:11434` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.ollama.base-url | Base URL where Ollama API server is running. | `http://localhost:11434` |

以下是用于初始化 Ollama 集成以及[[Ollama Embeddings#自动拉取模型（Auto-pulling Models）|自动拉取模型]]的属性：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.ollama.init.pull-model-strategy | 是否在启动时拉取模型以及如何拉取。 | `never` |
| spring.ai.ollama.init.timeout | 等待模型拉取完成的时间。 | `5m` |
| spring.ai.ollama.init.max-retries | 模型拉取操作的最大重试次数。 | `0` |
| spring.ai.ollama.init.embedding.include | 是否将此类模型纳入初始化任务。 | `true` |
| spring.ai.ollama.init.embedding.additional-models | 除通过默认属性配置的模型外，还要初始化的其他模型。 | `[]` |

> [!quote]- 英文原文
> Here are the properties for initializing the Ollama integration and [[Ollama Embeddings#自动拉取模型（Auto-pulling Models）|auto-pulling models]].
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.ollama.init.pull-model-strategy | Whether to pull models at startup-time and how. | `never` |
> | spring.ai.ollama.init.timeout | How long to wait for a model to be pulled. | `5m` |
> | spring.ai.ollama.init.max-retries | Maximum number of retries for the model pull operation. | `0` |
> | spring.ai.ollama.init.embedding.include | Include this type of models in the initialization task. | `true` |
> | spring.ai.ollama.init.embedding.additional-models | Additional models to initialize besides the ones configured via default properties. | `[]` |

### 嵌入属性（Embedding Properties）

> [!note] 说明
> 嵌入自动配置的启用和禁用，现在通过前缀为 `spring.ai.model.embedding` 的顶层属性进行配置。
>
> 要启用，请设置 spring.ai.model.embedding=ollama（默认已启用）
>
> 要禁用，请设置 spring.ai.model.embedding=none（或任何与 ollama 不匹配的值）
>
> 这一变更旨在支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding=ollama (It is enabled by default)
>
> To disable, spring.ai.model.embedding=none (or any value which doesn’t match ollama)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.ollama.embedding` 是用于配置 Ollama 嵌入模型的属性前缀。它既包含 Ollama 请求（高级）参数，例如 `model`、`keep-alive` 和 `truncate`，也包含 Ollama 模型属性。

> [!quote]- 英文原文
> The prefix `spring.ai.ollama.embedding` is the property prefix that configures the Ollama embedding model. It includes the Ollama request (advanced) parameters such as the `model`, `keep-alive`, and `truncate` as well as the Ollama model properties.

以下是 Ollama 嵌入模型的高级请求参数：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.embedding | 启用 Ollama 嵌入模型的自动配置。 | ollama |
| spring.ai.ollama.embedding.model | 要使用的[受支持的模型](https://github.com/ollama/ollama?tab=readme-ov-file#model-library)的名称。你可以使用专门的[嵌入模型](https://ollama.com/search?c=embedding)类型 | mxbai-embed-large |
| spring.ai.ollama.embedding.keep-alive | 控制请求结束后模型在内存中保持加载的时间 | 5m |
| spring.ai.ollama.embedding.truncate | 截断每个输入的末尾以适配上下文长度。如果设为 false 且超出上下文长度，则返回错误。 | true |

> [!quote]- 英文原文
> Here are the advanced request parameter for the Ollama embedding model:
>
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding | Enables the Ollama embedding model auto-configuration. | ollama |
> | spring.ai.ollama.embedding.model | The name of the [supported model](https://github.com/ollama/ollama?tab=readme-ov-file#model-library) to use. You can use dedicated [Embedding Model](https://ollama.com/search?c=embedding) types | mxbai-embed-large |
> | spring.ai.ollama.embedding.keep-alive | Controls how long the model will stay loaded into memory following the request | 5m |
> | spring.ai.ollama.embedding.truncate | Truncates the end of each input to fit within context length. Returns error if false and context length is exceeded. | true |

> [!tip] 提示
> 所有以 `spring.ai.ollama.embedding` 为前缀的属性，都可以在运行时通过为 `EmbeddingRequest` 调用添加特定于请求的[[Ollama Embeddings#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.ollama.embedding` can be overridden at runtime by adding a request specific [[Ollama Embeddings#运行时选项（Runtime Options）|Runtime Options]] to the `EmbeddingRequest` call.

## 运行时选项（Runtime Options）

[OllamaEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaEmbeddingOptions.java) 提供了 Ollama 的各种配置，例如要使用的模型、底层 GPU 和 CPU 调优等。

> [!quote]- 英文原文
> The [OllamaEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-ollama/src/main/java/org/springframework/ai/ollama/api/OllamaEmbeddingOptions.java) provides the Ollama configurations, such as the model to use, the low level GPU and CPU tuning, etc.

> [!important] 重要
> `OllamaOptions` 类已被移除。聊天模型请使用 `OllamaChatOptions`，嵌入模型请使用 `OllamaEmbeddingOptions`。

> [!quote]- 英文原文
> The `OllamaOptions` class has been removed. Use `OllamaChatOptions` for chat models and `OllamaEmbeddingOptions` for embedding models.

默认选项也可以通过 `spring.ai.ollama.embedding` 属性进行配置。

> [!quote]- 英文原文
> The default options can be configured using the `spring.ai.ollama.embedding` properties as well.

在启动时，使用 `OllamaEmbeddingModel.builder().options(…​)` 配置所有嵌入请求所用的默认选项。在运行时，你可以使用 `OllamaEmbeddingOptions` 实例作为 `EmbeddingRequest` 的一部分来覆盖默认选项。

> [!quote]- 英文原文
> At start-time, use `OllamaEmbeddingModel.builder().options(…​)` to configure the default options used for all embedding requests. At run-time you can override the default options, using a `OllamaEmbeddingOptions` instance as part of your `EmbeddingRequest`.

例如，要为某个特定请求覆盖默认模型名称：

> [!quote]- 英文原文
> For example to override the default model name for a specific request:

```java
EmbeddingResponse embeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
        OllamaEmbeddingOptions.builder()
            .model("Different-Embedding-Model-Deployment-Name")
            .truncate(false)
            .build()));
```

## 自动拉取模型（Auto-pulling Models）

当你的 Ollama 实例中没有某个模型时，Spring AI Ollama 可以自动拉取该模型。此功能对于开发和测试，以及将应用部署到新环境特别有用。

> [!quote]- 英文原文
> Spring AI Ollama can automatically pull models when they are not available in your Ollama instance. This feature is particularly useful for development and testing as well as for deploying your applications to new environments.

> [!tip] 提示
> 你也可以按名称拉取[成千上万个免费的 GGUF Hugging Face 模型](https://huggingface.co/models?library=gguf&sort=trending)中的任意一个。

> [!quote]- 英文原文
> You can also pull, by name, any of the thousands, free, [GGUF Hugging Face Models](https://huggingface.co/models?library=gguf&sort=trending).

拉取模型有三种策略：

- `always`（定义于 `PullModelStrategy.ALWAYS`）：始终拉取模型，即使它已经可用。适用于确保你使用的是模型的最新版本。

- `when_missing`（定义于 `PullModelStrategy.WHEN_MISSING`）：仅在模型尚不可用时才拉取模型。这可能会导致使用较旧版本的模型。

- `never`（定义于 `PullModelStrategy.NEVER`）：从不自动拉取模型。

> [!quote]- 英文原文
> There are three strategies for pulling models:
>
> - `always` (defined in `PullModelStrategy.ALWAYS`): Always pull the model, even if it’s already available. Useful to ensure you’re using the latest version of the model.
>
> - `when_missing` (defined in `PullModelStrategy.WHEN_MISSING`): Only pull the model if it’s not already available. This may result in using an older version of the model.
>
> - `never` (defined in `PullModelStrategy.NEVER`): Never pull the model automatically.

> [!caution] 谨慎
> 由于下载模型时可能产生延迟，不建议在生产环境中使用自动拉取。相反，可以考虑提前评估并预先下载所需的模型。

> [!quote]- 英文原文
> Due to potential delays while downloading models, automatic pulling is not recommended for production environments. Instead, consider assessing and pre-downloading the necessary models in advance.

通过配置属性和默认选项定义的所有模型，都可以在启动时自动拉取。你可以使用配置属性来配置拉取策略、超时时间和最大重试次数：

> [!quote]- 英文原文
> All models defined via configuration properties and default options can be automatically pulled at startup time. You can configure the pull strategy, timeout, and maximum number of retries using configuration properties:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: always
        timeout: 60s
        max-retries: 1
```

> [!caution] 谨慎
> 应用只有在所有指定的模型都在 Ollama 中可用后才会完成初始化。根据模型大小和互联网连接速度，这可能会显著拖慢应用的启动时间。

> [!quote]- 英文原文
> The application will not complete its initialization until all specified models are available in Ollama. Depending on the model size and internet connection speed, this may significantly slow down your application’s startup time.

你可以在启动时初始化额外的模型，这对于在运行时动态使用的模型很有用：

> [!quote]- 英文原文
> You can initialize additional models at startup, which is useful for models used dynamically at runtime:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: always
        embedding:
          additional-models:
            - mxbai-embed-large
            - nomic-embed-text
```

如果你只想将拉取策略应用于特定类型的模型，可以在初始化任务中排除嵌入模型：

> [!quote]- 英文原文
> If you want to apply the pulling strategy only to specific types of models, you can exclude embedding models from the initialization task:

```yaml
spring:
  ai:
    ollama:
      init:
        pull-model-strategy: always
        embedding:
          include: false
```

此配置会将拉取策略应用于除嵌入模型之外的所有模型。

> [!quote]- 英文原文
> This configuration will apply the pulling strategy to all models except embedding models.

## HuggingFace 模型（HuggingFace Models）

Ollama 开箱即用地支持所有 [GGUF Hugging Face](https://huggingface.co/models?library=gguf&sort=trending) 嵌入模型。你可以按名称拉取其中任意模型：`ollama pull hf.co/<username>/<model-repository>`，或者配置自动拉取策略：[[Ollama Embeddings#自动拉取模型（Auto-pulling Models）|自动拉取模型]]：

> [!quote]- 英文原文
> Ollama can access, out of the box, all [GGUF Hugging Face](https://huggingface.co/models?library=gguf&sort=trending) Embedding models. You can pull any of these models by name: `ollama pull hf.co/<username>/<model-repository>` or configure the auto-pulling strategy: [[Ollama Embeddings#自动拉取模型（Auto-pulling Models）|Auto-pulling Models]]:

```none
spring.ai.ollama.embedding.model=hf.co/mixedbread-ai/mxbai-embed-large-v1
spring.ai.ollama.init.pull-model-strategy=always
```

- `spring.ai.ollama.embedding.model`：指定要使用的 [Hugging Face GGUF 模型](https://huggingface.co/models?library=gguf&sort=trending)。

- `spring.ai.ollama.init.pull-model-strategy=always`：（可选）启用启动时的自动模型拉取。在生产环境中，应预先下载模型以避免延迟：`ollama pull hf.co/mixedbread-ai/mxbai-embed-large-v1`。

> [!quote]- 英文原文
> - `spring.ai.ollama.embedding.model`: Specifies the [Hugging Face GGUF model](https://huggingface.co/models?library=gguf&sort=trending) to use.
>
> - `spring.ai.ollama.init.pull-model-strategy=always`: (optional) Enables automatic model pulling at startup time. For production, you should pre-download the models to avoid delays: `ollama pull hf.co/mixedbread-ai/mxbai-embed-large-v1`.

## 示例控制器（Sample Controller）

这将创建一个 `EmbeddingModel` 实现，你可以将其注入到你的类中。下面是一个使用 `EmbeddingModel` 实现的简单 `@Controller` 类示例。

> [!quote]- 英文原文
> This will create a `EmbeddingModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the `EmbeddingModel` implementation.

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

## 手动配置（Manual Configuration）

如果你不使用 Spring Boot，可以手动配置 `OllamaEmbeddingModel`。为此，请将 spring-ai-ollama 依赖添加到项目 Maven 的 pom.xml 或 Gradle 的 `build.gradle` 构建文件中：

> [!quote]- 英文原文
> If you are not using Spring Boot, you can manually configure the `OllamaEmbeddingModel`. For this add the spring-ai-ollama dependency to your project’s Maven pom.xml or Gradle `build.gradle` build files:

**Maven**

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-ollama</artifactId>
</dependency>
```

**Gradle**

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-ollama'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

> [!note] 说明
> `spring-ai-ollama` 依赖还提供了对 `OllamaChatModel` 的访问。有关 `OllamaChatModel` 的更多信息，请参阅 [[Ollama Chat|Ollama 聊天客户端]]一节。

> [!quote]- 英文原文
> The `spring-ai-ollama` dependency provides access also to the `OllamaChatModel`. For more information about the `OllamaChatModel` refer to the [[Ollama Chat|Ollama Chat Client]] section.

接下来，创建一个 `OllamaEmbeddingModel` 实例，并使用专门的 `chroma/all-minilm-l6-v2-f32` 嵌入模型计算两个输入文本的嵌入：

> [!quote]- 英文原文
> Next, create an `OllamaEmbeddingModel` instance and use it to compute the embeddings for two input texts using a dedicated `chroma/all-minilm-l6-v2-f32` embedding models:

```java
var ollamaApi = OllamaApi.builder().build();

var embeddingModel = OllamaEmbeddingModel.builder()
    .ollamaApi(ollamaApi)
    .options(OllamaEmbeddingOptions.builder()
        .model("chroma/all-minilm-l6-v2-f32")
        .build())
    .build();

EmbeddingResponse embeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
        OllamaEmbeddingOptions.builder()
            .model("chroma/all-minilm-l6-v2-f32")
            .truncate(false)
            .build()));
```

`OllamaEmbeddingOptions` 为所有嵌入请求提供配置信息。

> [!quote]- 英文原文
> The `OllamaEmbeddingOptions` provides the configuration information for all embedding requests.

**来源**：[Ollama 嵌入](https://docs.spring.io/spring-ai/reference/integrations/models/ollama/embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
