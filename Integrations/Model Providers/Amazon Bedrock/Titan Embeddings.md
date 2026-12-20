---
title: Titan 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/titan-embeddings.html
source_title: Titan Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Titan 嵌入（Titan Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

提供 Bedrock Titan 嵌入模型。[Amazon Titan](https://aws.amazon.com/bedrock/titan/) 基础模型（FM）通过完全托管的 API，为客户提供广泛的高性能图像、多模态嵌入和文本模型选择。Amazon Titan 模型由 AWS 创建，并在大型数据集上预训练，因此是功能强大、用途广泛的通用模型，可支持多种用例，同时也支持负责任地使用 AI。你可以按原样使用它们，也可以用你自己的数据对其进行私有定制。

> [!quote]- 英文原文
> Provides Bedrock Titan Embedding model. [Amazon Titan](https://aws.amazon.com/bedrock/titan/) foundation models (FMs) provide customers with a breadth of high-performing image, multimodal embeddings, and text model choices, via a fully managed API. Amazon Titan models are created by AWS and pretrained on large datasets, making them powerful, general-purpose models built to support a variety of use cases, while also supporting the responsible use of AI. Use them as is or privately customize them with your own data.

> [!note] 说明
> Bedrock Titan 嵌入支持文本嵌入和图像嵌入。

> [!quote]- 英文原文
> Bedrock Titan Embedding supports Text and Image embedding.

> [!note] 说明
> Bedrock Titan 嵌入**不**支持批量嵌入。

> [!quote]- 英文原文
> Bedrock Titan Embedding does NOT support batch embedding.

[AWS Bedrock Titan 模型页面](https://aws.amazon.com/bedrock/titan/)和 [Amazon Bedrock 用户指南](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html)包含有关如何使用 AWS 托管模型的详细信息。

> [!quote]- 英文原文
> The [AWS Bedrock Titan Model Page](https://aws.amazon.com/bedrock/titan/) and [Amazon Bedrock User Guide](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html) contains detailed information on how to use the AWS hosted model.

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

### 启用 Titan 嵌入支持（Enable Titan Embedding Support）

Titan 嵌入模型与同一 starter 中的 Cohere 嵌入模型默认都已启用。若要只使用 Titan 模型，请在应用配置中将 `spring.ai.model.embedding` 属性设置为 `bedrock-titan`：

> [!quote]- 英文原文
> The Titan embedding model is enabled by default, together with the Cohere embedding model of the same starter. To use only the Titan model, set the `spring.ai.model.embedding` property to `bedrock-titan` in your application configuration:

```properties
spring.ai.model.embedding=bedrock-titan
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
 export AI_MODEL_EMBEDDING=bedrock-titan
 ```

你也可以在启动应用时使用 Java 系统属性设置该属性：

> [!quote]- 英文原文
> You can also set this property using Java system properties when starting your application:

```shell
java -Dspring.ai.model.embedding=bedrock-titan -jar your-application.jar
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
> 要启用，请设置 `spring.ai.model.embedding=bedrock-titan`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.embedding=none`（或任何与 `bedrock-titan` 不匹配的值）。
>
> 此更改是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding=bedrock-titan (It is enabled by default)
>
> To disable, spring.ai.model.embedding=none (or any value which doesn’t match bedrock-titan)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.bedrock.titan.embedding`（定义在 `BedrockTitanEmbeddingProperties` 中）是用于配置 Titan 嵌入模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.bedrock.titan.embedding` (defined in `BedrockTitanEmbeddingProperties`) is the property prefix that configures the embedding model implementation for Titan.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding` | 启用或禁用对 Titan 嵌入的支持 | bedrock-titan |
| `spring.ai.bedrock.titan.embedding.model` | 要使用的模型 ID。受支持的模型请参阅 `TitanEmbeddingBedrockApi.TitanEmbeddingModel` 枚举。 | amazon.titan-embed-image-v1 |
| `spring.ai.bedrock.titan.embedding.input-type` | 输入发送方式：`IMAGE`（base64 编码的图像）或 `TEXT`。要进行文本嵌入，请将其设置为 `TEXT`。 | IMAGE |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding | Enable or disable support for Titan  embedding | bedrock-titan |
> | spring.ai.bedrock.titan.embedding.model | The model id to use. See the `TitanEmbeddingBedrockApi.TitanEmbeddingModel` enum for the supported models. | amazon.titan-embed-image-v1 |
> | spring.ai.bedrock.titan.embedding.input-type | How the input is sent: `IMAGE` (a base64-encoded image) or `TEXT`. Set it to `TEXT` to embed text. | IMAGE |

受支持的值为：`amazon.titan-embed-image-v1`、`amazon.titan-embed-text-v1` 和 `amazon.titan-embed-text-v2:0`。模型 ID 值也可在 [AWS Bedrock 基础模型 ID 文档](https://docs.aws.amazon.com/bedrock/latest/userguide/model-ids-arns.html)中找到。

> [!quote]- 英文原文
> Supported values are: `amazon.titan-embed-image-v1`, `amazon.titan-embed-text-v1` and `amazon.titan-embed-text-v2:0`. Model ID values can also be found in the [AWS Bedrock documentation for base model IDs](https://docs.aws.amazon.com/bedrock/latest/userguide/model-ids-arns.html).

## 运行时选项（Runtime Options）

[BedrockTitanEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/BedrockTitanEmbeddingOptions.java) 提供模型配置，例如 `input-type`。启动时，默认输入类型通过 `BedrockTitanEmbeddingModel#withInputType(…)` 方法或 `spring.ai.bedrock.titan.embedding.input-type` 属性设置。

> [!quote]- 英文原文
> The [BedrockTitanEmbeddingOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/BedrockTitanEmbeddingOptions.java) provides model configurations, such as `input-type`. On start-up, the default input type is set with the `BedrockTitanEmbeddingModel#withInputType(…)` method or the `spring.ai.bedrock.titan.embedding.input-type` property.

运行时，你可以通过向 `EmbeddingRequest` 调用添加新的、请求特定的选项来覆盖默认选项。例如，为特定请求覆盖默认的输入类型：

> [!quote]- 英文原文
> At run-time you can override the default options by adding new, request specific, options to the `EmbeddingRequest` call. For example to override the default input type for a specific request:

```java
EmbeddingResponse embeddingResponse = embeddingModel.call(
    new EmbeddingRequest(List.of("Hello World", "World is big and salvation is near"),
        BedrockTitanEmbeddingOptions.builder()
        .inputType(InputType.TEXT)
        .build()));
```

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-bedrock` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-bedrock` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加 `application.properties` 文件，以启用并配置 Titan 嵌入模型：

> [!quote]- 英文原文
> Add a `application.properties` file, under the `src/main/resources` directory, to enable and configure the Titan Embedding model:

```none
spring.ai.bedrock.aws.region=eu-central-1
spring.ai.bedrock.aws.access-key=${AWS_ACCESS_KEY_ID}
spring.ai.bedrock.aws.secret-key=${AWS_SECRET_ACCESS_KEY}

spring.ai.model.embedding=bedrock-titan
spring.ai.bedrock.titan.embedding.model=amazon.titan-embed-text-v2:0
spring.ai.bedrock.titan.embedding.input-type=text
```

> [!tip] 提示
> 将 `regions`、`access-key` 和 `secret-key` 替换为你自己的 AWS 凭证。

> [!quote]- 英文原文
> replace the `regions`, `access-key` and `secret-key` with your AWS credentials.

这将创建一个可以注入到你的类中的 `EmbeddingController` 实现。下面是一个简单的 `@Controller` 类示例，它使用该聊天模型进行文本生成。

> [!quote]- 英文原文
> This will create a `EmbeddingController` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the chat model for text generations.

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

[BedrockTitanEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/BedrockTitanEmbeddingModel.java) 实现了 `EmbeddingModel`，并使用[[Titan Embeddings#底层 TitanEmbeddingBedrockApi 客户端（Low-level TitanEmbeddingBedrockApi Client）|底层 TitanEmbeddingBedrockApi 客户端]]连接到 Bedrock Titan 服务。

> [!quote]- 英文原文
> The [BedrockTitanEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/BedrockTitanEmbeddingModel.java) implements the `EmbeddingModel` and uses the [[Titan Embeddings#底层 TitanEmbeddingBedrockApi 客户端（Low-level TitanEmbeddingBedrockApi Client）|Low-level TitanEmbeddingBedrockApi Client]] to connect to the Bedrock Titan service.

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

接下来，创建一个 [BedrockTitanEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/BedrockTitanEmbeddingModel.java) 并将其用于文本嵌入：

> [!quote]- 英文原文
> Next, create an [BedrockTitanEmbeddingModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/BedrockTitanEmbeddingModel.java) and use it for text embeddings:

```java
var titanEmbeddingApi = new TitanEmbeddingBedrockApi(
	TitanEmbeddingModel.TITAN_EMBED_TEXT_V2.id(), Region.US_EAST_1.id(), Duration.ofMinutes(1));

var embeddingModel = new BedrockTitanEmbeddingModel(titanEmbeddingApi, ObservationRegistry.NOOP);

EmbeddingResponse embeddingResponse = embeddingModel
	.embedForResponse(List.of("Hello World")); // one Bedrock call per input text
```

## 底层 TitanEmbeddingBedrockApi 客户端（Low-level TitanEmbeddingBedrockApi Client）

[TitanEmbeddingBedrockApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/api/TitanEmbeddingBedrockApi.java) 是一个基于 AWS Bedrock [Titan Embedding 模型](https://docs.aws.amazon.com/bedrock/latest/userguide/titan-multiemb-models.html)的轻量级 Java 客户端。

> [!quote]- 英文原文
> The [TitanEmbeddingBedrockApi](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-bedrock/src/main/java/org/springframework/ai/bedrock/titan/api/TitanEmbeddingBedrockApi.java) provides is lightweight Java client on top of AWS Bedrock [Titan Embedding models](https://docs.aws.amazon.com/bedrock/latest/userguide/titan-multiemb-models.html).

下面的类图展示了 TitanEmbeddingBedrockApi 接口及其构建块：

> [!quote]- 英文原文
> Following class diagram illustrates the TitanEmbeddingBedrockApi interface and building blocks:

![Bedrock Titan 嵌入底层 API 类图](<assets/Titan Embeddings 01.jpg>)

*图 1 — TitanEmbeddingBedrockApi 接口及其构建块的类图（bedrock titan embedding low level api）*

`TitanEmbeddingBedrockApi` 支持 `amazon.titan-embed-image-v1`、`amazon.titan-embed-text-v1` 和 `amazon.titan-embed-text-v2:0` 模型。每次请求只计算一个嵌入：Titan API 不支持批量嵌入，因此 `BedrockTitanEmbeddingModel` 会为每个输入发送一个请求。

> [!quote]- 英文原文
> The `TitanEmbeddingBedrockApi` supports the `amazon.titan-embed-image-v1`, `amazon.titan-embed-text-v1` and `amazon.titan-embed-text-v2:0` models. Each request computes one embedding: the Titan API has no batch embedding, so `BedrockTitanEmbeddingModel` sends one request per input.

下面是一个以编程方式使用该 API 的简单代码片段：

> [!quote]- 英文原文
> Here is a simple snippet how to use the api programmatically:

```java
TitanEmbeddingBedrockApi titanEmbedApi = new TitanEmbeddingBedrockApi(
		TitanEmbeddingModel.TITAN_EMBED_TEXT_V2.id(), Region.US_EAST_1.id(), Duration.ofMinutes(1));

TitanEmbeddingRequest request = TitanEmbeddingRequest.builder()
	.inputText("I like to eat apples.")
	.build();

TitanEmbeddingResponse response = titanEmbedApi.embedding(request);
```

要嵌入图像，你需要将其转换为 `base64` 格式：

> [!quote]- 英文原文
> To embed an image you need to convert it into `base64` format:

```java
TitanEmbeddingBedrockApi titanEmbedApi = new TitanEmbeddingBedrockApi(
		TitanEmbeddingModel.TITAN_EMBED_IMAGE_V1.id(), Region.US_EAST_1.id(), Duration.ofMinutes(1));

byte[] image = new DefaultResourceLoader()
	.getResource("classpath:/spring_framework.png")
	.getContentAsByteArray();


TitanEmbeddingRequest request = TitanEmbeddingRequest.builder()
	.inputImage(Base64.getEncoder().encodeToString(image))
	.build();

TitanEmbeddingResponse response = titanEmbedApi.embedding(request);
```

**来源**：[Titan Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/titan-embeddings.html) · Spring AI 2.1.1 · 译于 2026-12-20
