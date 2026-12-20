---
title: Amazon Bedrock 模型集成
source: https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/index.html
source_title: Amazon Bedrock
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Amazon Bedrock 模型集成（Amazon Bedrock）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!note] 说明
> 按照 Bedrock 的建议，Spring AI 已将所有聊天对话实现改为使用 Amazon Bedrock 的 Converse API。[[Converse (Chat)|Bedrock Converse API]] 具有以下主要优势：
>
> - 统一接口：编写一次代码，即可用于任何受支持的 Amazon Bedrock 模型
>
> - 模型灵活性：无需更改代码即可在不同的对话模型之间无缝切换
>
> - 扩展功能：通过专用结构支持特定于模型的参数
>
> - 工具支持：原生集成函数调用和工具使用能力
>
> - 多模态能力：内置对视觉及其他多模态功能的支持
>
> - 面向未来：与 Amazon Bedrock 推荐的最佳实践保持一致
>
> Converse API 不支持嵌入操作，因此这些操作将保留在当前 API 中，现有 `InvokeModel API` 中的嵌入模型功能也将继续保留。

> [!quote]- 英文原文
> Following the Bedrock recommendations, Spring AI transitioned to using Amazon Bedrock’s Converse API for all Chat conversation implementations in Spring AI. The [[Converse (Chat)|Bedrock Converse API]] has the following key benefits:
>
> - Unified Interface: Write your code once and use it with any supported Amazon Bedrock model
>
> - Model Flexibility: Seamlessly switch between different conversation models without code changes
>
> - Extended Functionality: Support for model-specific parameters through dedicated structures
>
> - Tool Support: Native integration with function calling and tool usage capabilities
>
> - Multimodal Capabilities: Built-in support for vision and other multimodal features
>
> - Future-Proof: Aligned with Amazon Bedrock’s recommended best practices
>
> The Converse API does not support embedding operations, so these will remain in the current API and the embedding model functionality in the existing `InvokeModel API` will be maintained

[Amazon Bedrock](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html) 是一项托管服务，通过统一的 API 提供来自多家 AI 提供方的基础模型。

> [!quote]- 英文原文
> [Amazon Bedrock](https://docs.aws.amazon.com/bedrock/latest/userguide/what-is-bedrock.html) is a managed service that provides foundation models from various AI providers, available through a unified API.

Spring AI 通过实现 Spring `EmbeddingModel` 接口，支持 Amazon Bedrock 提供的[嵌入 AI 模型](https://docs.aws.amazon.com/bedrock/latest/userguide/model-ids-arns.html)。

> [!quote]- 英文原文
> Spring AI supports [the Embedding AI models](https://docs.aws.amazon.com/bedrock/latest/userguide/model-ids-arns.html) available through Amazon Bedrock by implementing the Spring `EmbeddingModel` interface.

此外，Spring AI 为所有客户端提供了 Spring 自动配置和 Boot Starter，使 Bedrock 模型的引导与配置变得简单。

> [!quote]- 英文原文
> Additionally, Spring AI provides Spring Auto-Configurations and Boot Starters for all clients, making it easy to bootstrap and configure for the Bedrock models.

## 入门（Getting Started）

开始使用需要几个步骤。

- 将适用于 Bedrock 的 Spring Boot starter 添加到你的项目。

- 获取 AWS 凭证：如果你还没有配置 AWS 账户和 AWS CLI，这个视频指南可以帮助你完成配置：[不到 4 分钟完成 AWS CLI 与 SDK 设置！](https://youtu.be/gswVHTrRX8I?si=buaY7aeI0l3-bBVb)。你应该能够获取访问密钥和安全密钥。

- 启用要使用的模型：前往 [Amazon Bedrock](https://us-east-1.console.aws.amazon.com/bedrock/home)，在左侧的[模型访问（Model Access）](https://us-east-1.console.aws.amazon.com/bedrock/home?region=us-east-1#/modelaccess)菜单中，配置你要使用的模型的访问权限。

> [!quote]- 英文原文
> There are a few steps to get started
>
> - Add the Spring Boot starter for Bedrock to your project.
>
> - Obtain AWS credentials: If you don’t have an AWS account and AWS CLI configured yet, this video guide can help you configure it: [AWS CLI & SDK Setup in Less Than 4 Minutes!](https://youtu.be/gswVHTrRX8I?si=buaY7aeI0l3-bBVb). You should be able to obtain your access and security keys.
>
> - Enable the Models to use: Go to [Amazon Bedrock](https://us-east-1.console.aws.amazon.com/bedrock/home) and from the [Model Access](https://us-east-1.console.aws.amazon.com/bedrock/home?region=us-east-1#/modelaccess) menu on the left, configure access to the models you are going to use.

### 项目依赖（Project Dependencies）

然后将 Spring Boot Starter 依赖添加到项目的 Maven `pom.xml` 构建文件中：

> [!quote]- 英文原文
> Then add the Spring Boot Starter dependency to your project’s Maven `pom.xml` build file:

```xml
<dependency>
 <artifactId>spring-ai-starter-model-bedrock</artifactId>
 <groupId>org.springframework.ai</groupId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-bedrock'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 连接 AWS Bedrock（Connect to AWS Bedrock）

使用 `BedrockAwsConnectionProperties` 配置 AWS 凭证和区域：

> [!quote]- 英文原文
> Use the `BedrockAwsConnectionProperties` to configure AWS credentials and region:

```shell
spring.ai.bedrock.aws.region=eu-north-1

spring.ai.bedrock.aws.access-key=YOUR_ACCESS_KEY
spring.ai.bedrock.aws.secret-key=YOUR_SECRET_KEY

spring.ai.bedrock.aws.profile.name=YOUR_PROFILE_NAME
spring.ai.bedrock.aws.profile.credentials-path=YOUR_CREDENTIALS_PATH
spring.ai.bedrock.aws.profile.configuration-path=YOUR_CONFIGURATION_PATH

spring.ai.bedrock.aws.timeout=10m
```

AWS 凭证按以下顺序解析：

1. Spring AI Bedrock 的 `spring.ai.bedrock.aws.access-key` 和 `spring.ai.bedrock.aws.secret-key` 属性。

2. Spring AI Bedrock 的 `spring.ai.bedrock.aws.profile.name`；如果未指定 `spring.ai.bedrock.aws.profile.credentials-path` 和 `spring.ai.bedrock.aws.profile.configuration-path`，Spring AI 会使用标准的 AWS 共享文件：凭证使用 `~/.aws/credentials`，配置使用 `~/.aws/config`。

3. Java 系统属性——`aws.accessKeyId` 和 `aws.secretAccessKey`。

4. 环境变量——`AWS_ACCESS_KEY_ID` 和 `AWS_SECRET_ACCESS_KEY`。

5. 来自系统属性或环境变量的 Web Identity Token 凭证。

6. 位于所有 AWS SDK 与 AWS CLI 共享的默认位置（`~/.aws/credentials`）的凭证配置文件。

7. 如果设置了 `AWS_CONTAINER_CREDENTIALS_RELATIVE_URI` 环境变量，且安全管理器有权限访问该变量，则使用通过 Amazon EC2 容器服务传递的凭证。

8. 通过 Amazon EC2 元数据服务传递的实例配置文件凭证，或设置的 `AWS_ACCESS_KEY_ID` 和 `AWS_SECRET_ACCESS_KEY` 环境变量。

> [!quote]- 英文原文
> AWS credentials are resolved in the following order:
>
> 1. Spring AI Bedrock `spring.ai.bedrock.aws.access-key` and `spring.ai.bedrock.aws.secret-key` properties.
>
> 2. Spring AI Bedrock `spring.ai.bedrock.aws.profile.name`, If `spring.ai.bedrock.aws.profile.credentials-path` and `spring.ai.bedrock.aws.profile.configuration-path` are not specified, Spring AI use the standard AWS shared files: `~/.aws/credentials` for credentials and `~/.aws/config` for configuration.
>
> 3. Java System Properties - `aws.accessKeyId` and `aws.secretAccessKey`.
>
> 4. Environment Variables - `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`.
>
> 5. Web Identity Token credentials from system properties or environment variables.
>
> 6. Credential profiles file at the default location (`~/.aws/credentials`) shared by all AWS SDKs and the AWS CLI.
>
> 7. Credentials delivered through the Amazon EC2 container service if the `AWS_CONTAINER_CREDENTIALS_RELATIVE_URI` environment variable is set and the security manager has permission to access the variable.
>
> 8. Instance profile credentials delivered through the Amazon EC2 metadata service or set the `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` environment variables.

AWS 区域由 `spring.ai.bedrock.aws.region` 属性指定，默认为 `us-east-1`。由于该属性始终有值，AWS SDK 的区域链（`aws.region` 系统属性、`AWS_REGION` 环境变量、配置文件以及 EC2 元数据服务）不会被使用。若要使用该链，请将该属性设置为空值（`spring.ai.bedrock.aws.region=`），或定义你自己的 `AwsRegionProvider` bean。

> [!quote]- 英文原文
> The AWS region is the `spring.ai.bedrock.aws.region` property, which defaults to `us-east-1`. Because the property always has a value, the AWS SDK region chain (the `aws.region` system property, the `AWS_REGION` environment variable, the profile file and the EC2 metadata service) is not used. To use that chain, set the property to an empty value (`spring.ai.bedrock.aws.region=`), or define your own `AwsRegionProvider` bean.

除了标准的 Spring AI Bedrock 凭证和区域属性配置之外，Spring AI 还支持自定义的 `AwsCredentialsProvider` 和 `AwsRegionProvider` bean。

> [!quote]- 英文原文
> In addition to the standard Spring AI Bedrock credentials and region properties configuration, Spring AI provides support for custom `AwsCredentialsProvider` and `AwsRegionProvider` beans.

> [!note] 说明
> 例如，同时使用 Spring AI 和 [Spring Cloud for Amazon Web Services](https://spring.io/projects/spring-cloud-aws)。Spring AI 与 Spring Cloud for Amazon Web Services 的凭证配置兼容。

> [!quote]- 英文原文
> For example, using Spring AI and [Spring Cloud for Amazon Web Services](https://spring.io/projects/spring-cloud-aws) at the same time. Spring AI is compatible with Spring Cloud for Amazon Web Services credential configuration.

### 启用选定的 Bedrock 模型（Enable selected Bedrock model）

> [!note] 说明
> 两个 Bedrock 嵌入模型默认均已启用。要只使用其中一个，请设置 `spring.ai.model.embedding=<model-name>` 属性。

> [!quote]- 英文原文
> Both Bedrock embedding models are enabled by default. To use only one of them, set the `spring.ai.model.embedding=<model-name>` property.

以下是受支持的 `<model-name>`：

| 模型 |
| --- |
| `bedrock-cohere` |
| `bedrock-titan`（尚不支持批处理） |

> [!quote]- 英文原文
> Here are the supported `<model-name>`s:
>
> | Model |
> | --- |
> | `bedrock-cohere` |
> | `bedrock-titan` (no batch support yet) |

例如，要只使用 Bedrock Cohere 嵌入模型，请设置 `spring.ai.model.embedding=bedrock-cohere`。

> [!quote]- 英文原文
> For example, to use only the Bedrock Cohere embedding model, set `spring.ai.model.embedding=bedrock-cohere`.

接下来，你可以使用 `spring.ai.bedrock.<model>.embedding.*` 属性，按各模型提供的方式对其进行配置。

> [!quote]- 英文原文
> Next, you can use the `spring.ai.bedrock.<model>.embedding.*` properties to configure each model as provided.

有关更多信息，请参阅下文中各受支持模型的文档。

- [[Cohere Embeddings|Spring AI Bedrock Cohere 嵌入]]：`spring.ai.model.embedding=bedrock-cohere`

- [[Titan Embeddings|Spring AI Bedrock Titan 嵌入]]：`spring.ai.model.embedding=bedrock-titan`

> [!quote]- 英文原文
> For more information, refer to the documentation below for each supported model.
>
> - [[Cohere Embeddings|Spring AI Bedrock Cohere Embeddings]]: `spring.ai.model.embedding=bedrock-cohere`
>
> - [[Titan Embeddings|Spring AI Bedrock Titan Embeddings]]: `spring.ai.model.embedding=bedrock-titan`

**来源**：[Amazon Bedrock](https://docs.spring.io/spring-ai/reference/integrations/models/bedrock/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
