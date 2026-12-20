---
title: Cohere 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/cohere-embeddings.html
source_title: Cohere Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Cohere 嵌入（Cohere Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

提供 Bedrock Cohere 嵌入模型。将生成式 AI 能力集成到关键应用与工作流中，以改善业务成果。

> [!quote]- 英文原文
> Provides Bedrock Cohere Embedding model. Integrate generative AI capabilities into essential apps and workflows that improve business outcomes.

[AWS Bedrock Cohere 模型页面](https://aws.amazon.com/bedrock/cohere-command-embed/)和 [Amazon Bedrock 用户指南](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html)包含有关如何使用 AWS 托管模型的详细信息。

> [!quote]- 英文原文
> The [AWS Bedrock Cohere Model Page](https://aws.amazon.com/bedrock/cohere-command-embed/) and [Amazon Bedrock User Guide](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html) contains detailed information on how to use the AWS hosted model.

## 先决条件（Prerequisites）

有关设置 API 访问权限，请参阅 [[Amazon Bedrock|Amazon Bedrock 的 Spring AI 文档]]。

> [!quote]- 英文原文
> Refer to the [[Amazon Bedrock|Spring AI documentation on Amazon Bedrock]] for setting up API access.

### 添加仓库与 BOM（Add Repositories and BOM）

Spring AI 制品发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为帮助管理依赖，Spring AI 提供了 BOM（物料清单），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

将 `spring-ai-starter-model-bedrock` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-starter-model-bedrock` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-starter-model-bedrock</artifactId>
</dependency>
```

或添加到你的 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```gradle
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-bedrock'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 启用 Cohere 嵌入支持（Enable Cohere Embedding Support）

Cohere 嵌入模型与同一 starter 中的 Titan 嵌入模型默认都已启用。若要只使用 Cohere 模型，请在应用配置中将 `spring.ai.model.embedding` 属性设置为 `bedrock-cohere`：

> [!quote]- 英文原文
> The Cohere embedding model is enabled by default, together with the Titan embedding model of the same starter. To use only the Cohere model, set the `spring.ai.model.embedding` property to `bedrock-cohere` in your application configuration:

```properties
spring.ai.model.embedding=bedrock-cohere
```

或者，你可以使用 Spring 表达式语言（SpEL）引用环境变量：

> [!quote]- 英文原文
> Alternatively, you can use Spring Expression Language (SpEL) to reference an environment variable:

 ```yaml
 # In application.yml
 spring:
   ai:
     model:
       embedding: ${AI_MODEL_EMBEDDING}
 ```

 ```bash
 # In your environment or .env file
 export AI_MODEL_EMBEDDING=bedrock-cohere
 ```

你也可以在启动应用时使用 Java 系统属性设置该属性：

> [!quote]- 英文原文
> You can also set this property using Java system properties when starting your application:

```shell
java -Dspring.ai.model.embedding=bedrock-cohere -jar your-application.jar
```

### 嵌入属性（Embedding Properties）

前缀 `spring.ai.bedrock.aws` 是用于配置与 AWS Bedrock 连接的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.bedrock.aws` is the property prefix to configure the connection to AWS Bedrock.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.bedrock.aws.region` | 要使用的 AWS 区域。 | us-east-1 |
| `spring.ai.bedrock.aws.access-key` | AWS 访问密钥。 | - |
| `spring.ai.bedrock.aws.secret-key` | AWS 秘密密钥。 | - |
| `spring.ai.bedrock.aws.profile.name` | AWS profile 名称。 | - |
| `spring.ai.bedrock.aws.profile.credentials-path` | AWS 凭证文件路径。 | - |
| `spring.ai.bedrock.aws.profile.configuration-path` | AWS 配置文件路径。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.bedrock.aws.region | AWS region to use. | us-east-1 |
> | spring.ai.bedrock.aws.access-key | AWS access key. | - |
> | spring.ai.bedrock.aws.secret-key | AWS secret key. | - |
> | spring.ai.bedrock.aws.profile.name | AWS profile name. | - |
> | spring.ai.bedrock.aws.profile.credentials-path | AWS credentials file path. | - |
> | spring.ai.bedrock.aws.profile.configuration-path | AWS config file path. | - |

> [!note] 说明
> 嵌入自动配置的启用与禁用，现在通过前缀为 `spring.ai.model.embedding` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.embedding=bedrock-cohere`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.embedding=none`（或任何与 `bedrock-cohere` 不匹配的值）。
>
> 此更改是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding=bedrock-cohere (It is enabled by default)
>
> To disable, spring.ai.model.embedding=none (or any value which doesn’t match bedrock-cohere)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.bedrock.cohere.embedding`（定义在 `BedrockCohereEmbeddingProperties` 中）是用于配置 Cohere 嵌入模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.bedrock.cohere.embedding` (defined in `BedrockCohereEmbeddingProperties`) is the property prefix that configures the embedding model implementation for Cohere.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding` | 启用或禁用对 Cohere 的支持 | bedrock-cohere |
| `spring.ai.bedrock.cohere.embedding.model` | 要使用的模型 ID。受支持的模型请参阅 [CohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/056b95a00efa5b014a1f488329fbd07a46c02378/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/api/CohereEmbeddingBedrockApi.java#L150)。 | cohere.embed-multilingual-v3 |
| `spring.ai.bedrock.cohere.embedding.input-type` | 在每个输入前添加特殊 token，以区分各类型。不应将不同类型混合在一起，除非是为搜索和检索而混合类型。这种情况下，请使用 search_document 类型嵌入语料库，并使用 search_query 类型嵌入查询。 | SEARCH_DOCUMENT |
| `spring.ai.bedrock.cohere.embedding.truncate` | 指定当输入超过最大 token 长度时 API 的处理方式。可选值为 `NONE`（输入过长即报错）、`START`（丢弃输入的开头）或 `END`（丢弃输入的末尾）。 | NONE |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding | Enable or disable support for Cohere | bedrock-cohere |
> | spring.ai.bedrock.cohere.embedding.model | The model id to use. See the [CohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/056b95a00efa5b014a1f488329fbd07a46c02378/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/api/CohereEmbeddingBedrockApi.java#L150) for the supported models. | cohere.embed-multilingual-v3 |
> | spring.ai.bedrock.cohere.embedding.input-type | Prepends special tokens to differentiate each type from one another. You should not mix different types together, except when mixing types for search and retrieval. In this case, embed your corpus with the search_document type and embedded queries with type search_query type. | SEARCH_DOCUMENT |
> | spring.ai.bedrock.cohere.embedding.truncate | Specifies how the API handles inputs longer than the maximum token length. One of `NONE` (an input that is too long is an error), `START` (discard the start of the input) or `END` (discard the end of the input). | NONE |

> [!note] 说明
> 通过 Amazon Bedrock 访问 Cohere 时，截断功能不可用。这是 Amazon Bedrock 的问题。Spring AI 的 `BedrockCohereEmbeddingModel` 类会截断到 2048 个字符的长度，这是该模型支持的最大长度。

> [!quote]- 英文原文
> When accessing Cohere via Amazon Bedrock, the functionality of truncating is not available. This is an issue with Amazon Bedrock. The Spring AI class `BedrockCohereEmbeddingModel` will truncate to 2048 character length, which is the maximum supported by the model.

其他模型 ID 请参阅 [CohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/056b95a00efa5b014a1f488329fbd07a46c02378/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/api/CohereEmbeddingBedrockApi.java#L150)。受支持的值为：`cohere.embed-multilingual-v3` 和 `cohere.embed-english-v3`。模型 ID 值也可在 [AWS Bedrock 基础模型 ID 文档](https://docs.aws.amazon.com/bedrock/latest/userguide/model-ids-arns.html)中找到。

> [!quote]- 英文原文
> Look at the [CohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/056b95a00efa5b014a1f488329fbd07a46c02378/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/api/CohereEmbeddingBedrockApi.java#L150) for other model IDs. Supported values are: `cohere.embed-multilingual-v3` and `cohere.embed-english-v3`. Model ID values can also be found in the [AWS Bedrock documentation for base model IDs](https://docs.aws.amazon.com/bedrock/latest/userguide/model-ids-arns.html).

> [!tip] 提示
> 所有以 `spring.ai.bedrock.cohere.embedding` 为前缀的属性，都可以在运行时通过在 `EmbeddingRequest` 调用中添加请求特定的[[Cohere Embeddings#运行时选项（Runtime Options）|运行时选项]]来覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.bedrock.cohere.embedding` can be overridden at runtime by adding a request specific [[Cohere Embeddings#运行时选项（Runtime Options）|Runtime Options]] to the `EmbeddingRequest` call.

## 运行时选项（Runtime Options）

[BedrockCohereEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/BedrockCohereEmbeddingOptions.java) 提供模型配置，例如 `input-type` 或 `truncate`。

> [!quote]- 英文原文
> The [BedrockCohereEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/BedrockCohereEmbeddingOptions.java) provides model configurations, such as `input-type` or `truncate`.

启动时，可以通过 `BedrockCohereEmbeddingModel(api, options)` 构造函数或 `spring.ai.bedrock.cohere.embedding.*` 属性配置默认选项。

> [!quote]- 英文原文
> On start-up, the default options can be configured with the `BedrockCohereEmbeddingModel(api, options)` constructor or the `spring.ai.bedrock.cohere.embedding.*` properties.

运行时，你可以通过向 `EmbeddingRequest` 调用添加新的、请求特定的选项来覆盖默认选项。例如，为特定请求覆盖默认的输入类型：

> [!quote]- 英文原文
> At runtime you can override the default options by adding new, request-specific, options to the `EmbeddingRequest` call. For example to override the default input type for a specific request:

```java
EmbeddingResponse embeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
        BedrockCohereEmbeddingOptions.builder()
        .inputType(InputType.SEARCH_DOCUMENT)
        .build()));
```

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-bedrock` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-bedrock` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加 `application.properties` 文件，以启用并配置 Cohere 嵌入模型：

> [!quote]- 英文原文
> Add a `application.properties` file, under the `src/main/resources` directory, to enable and configure the Cohere Embedding model:

```none
spring.ai.bedrock.aws.region=eu-central-1
spring.ai.bedrock.aws.access-key=${AWS_ACCESS_KEY_ID}
spring.ai.bedrock.aws.secret-key=${AWS_SECRET_ACCESS_KEY}

spring.ai.model.embedding=bedrock-cohere
spring.ai.bedrock.cohere.embedding.input-type=search-document
```

> [!tip] 提示
> 将 `regions`、`access-key` 和 `secret-key` 替换为你自己的 AWS 凭证。

> [!quote]- 英文原文
> replace the `regions`, `access-key` and `secret-key` with your AWS credentials.

这将创建一个可以注入到你的类中的 `BedrockCohereEmbeddingModel` 实现。下面是一个简单的 `@Controller` 类示例，它使用该聊天模型进行文本生成。

> [!quote]- 英文原文
> This will create a `BedrockCohereEmbeddingModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the chat model for text generations.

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

[BedrockCohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/BedrockCohereEmbeddingModel.java) 实现了 `EmbeddingModel`，并使用[[Cohere Embeddings#底层 CohereEmbeddingBedrockApi 客户端（Low-level CohereEmbeddingBedrockApi Client）|底层 CohereEmbeddingBedrockApi 客户端]]连接到 Bedrock Cohere 服务。

> [!quote]- 英文原文
> The [BedrockCohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/BedrockCohereEmbeddingModel.java) implements the `EmbeddingModel` and uses the [[Cohere Embeddings#底层 CohereEmbeddingBedrockApi 客户端（Low-level CohereEmbeddingBedrockApi Client）|Low-level CohereEmbeddingBedrockApi Client]] to connect to the Bedrock Cohere service.

将 `spring-ai-bedrock` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-bedrock` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-bedrock</artifactId>
</dependency>
```

或添加到你的 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```gradle
dependencies {
    implementation 'org.springframework.ai:spring-ai-bedrock'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 [BedrockCohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/BedrockCohereEmbeddingModel.java) 并将其用于文本嵌入：

> [!quote]- 英文原文
> Next, create an [BedrockCohereEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/BedrockCohereEmbeddingModel.java) and use it for text embeddings:

```java
var cohereEmbeddingApi = new CohereEmbeddingBedrockApi(
		CohereEmbeddingModel.COHERE_EMBED_MULTILINGUAL_V3.id(),
		EnvironmentVariableCredentialsProvider.create(), Region.US_EAST_1.id(), new JsonMapper());

var embeddingModel = new BedrockCohereEmbeddingModel(cohereEmbeddingApi);

EmbeddingResponse embeddingResponse = embeddingModel
	.embedForResponse(List.of("Hello World", "World is big and salvation is near"));
```

## 底层 CohereEmbeddingBedrockApi 客户端（Low-level CohereEmbeddingBedrockApi Client）

[CohereEmbeddingBedrockApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/api/CohereEmbeddingBedrockApi.java) 是一个基于 AWS Bedrock [Cohere Command 模型](https://docs.aws.amazon.com/bedrock/latest/userguide/model-parameters-cohere-command.html)的轻量级 Java 客户端。

> [!quote]- 英文原文
> The [CohereEmbeddingBedrockApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/cohere/api/CohereEmbeddingBedrockApi.java) provides is lightweight Java client on top of AWS Bedrock [Cohere Command models](https://docs.aws.amazon.com/bedrock/latest/userguide/model-parameters-cohere-command.html).

下面的类图展示了 CohereEmbeddingBedrockApi 接口及其构建块：

> [!quote]- 英文原文
> Following class diagram illustrates the CohereEmbeddingBedrockApi interface and building blocks:

![Bedrock Cohere 嵌入底层 API 类图](<assets/Cohere Embeddings 01.jpg>)

*图 1 — CohereEmbeddingBedrockApi 接口及其构建块的类图（bedrock cohere embedding low level api）*

CohereEmbeddingBedrockApi 支持 `cohere.embed-english-v3` 和 `cohere.embed-multilingual-v3` 模型，用于单个嵌入和批量嵌入计算。

> [!quote]- 英文原文
> The CohereEmbeddingBedrockApi supports the `cohere.embed-english-v3` and `cohere.embed-multilingual-v3` models for single and batch embedding computation.

下面是一个以编程方式使用该 API 的简单代码片段：

> [!quote]- 英文原文
> Here is a simple snippet how to use the api programmatically:

```java
CohereEmbeddingBedrockApi api = new CohereEmbeddingBedrockApi(
		CohereEmbeddingModel.COHERE_EMBED_MULTILINGUAL_V3.id(),
		EnvironmentVariableCredentialsProvider.create(),
		Region.US_EAST_1.id(), new JsonMapper());

CohereEmbeddingRequest request = new CohereEmbeddingRequest(
		List.of("I like to eat apples", "I like to eat oranges"),
		CohereEmbeddingRequest.InputType.SEARCH_DOCUMENT,
		CohereEmbeddingRequest.Truncate.NONE);

CohereEmbeddingResponse response = api.embedding(request);
```

**来源**：[Cohere Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/cohere-embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
