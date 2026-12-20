---
title: Stability AI 图像生成
source: https://docs.spring.io/spring-ai/reference/integrations/models/stability-ai.html
source_title: Stability AI Image Generation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Stability AI 图像生成（Stability AI Image Generation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 支持 Stability AI 的[文本到图像生成模型](https://platform.stability.ai/docs/api-reference#tag/v1generation)。

> [!quote]- 英文原文
> Spring AI supports Stability AI’s [text to image generation model](https://platform.stability.ai/docs/api-reference#tag/v1generation).

## 前置条件（Prerequisites）

你需要向 Stability AI 创建一个 API 密钥，以便访问其 AI 模型。请按照他们的[入门文档](https://platform.stability.ai/docs/getting-started/authentication)获取 API 密钥。

> [!quote]- 英文原文
> You will need to create an API key with Stability AI to access their AI models. Follow their [Getting Started documentation](https://platform.stability.ai/docs/getting-started/authentication) to obtain your API key.

Spring AI 项目定义了一个名为 `spring.ai.stabilityai.api-key` 的配置属性，你应将其设置为从 Stability AI 获取的 `API Key` 值。

> [!quote]- 英文原文
> The Spring AI project defines a configuration property named `spring.ai.stabilityai.api-key` that you should set to the value of the `API Key` obtained from Stability AI.

你可以在 `application.properties` 文件中设置这个配置属性：

> [!quote]- 英文原文
> You can set this configuration property in your `application.properties` file:

```properties
spring.ai.stabilityai.api-key=<your-stabilityai-api-key>
```

为了更安全地处理 API 密钥等敏感信息，你可以使用 Spring 表达式语言（SpEL）引用自定义环境变量：

> [!quote]- 英文原文
> For enhanced security when handling sensitive information like API keys, you can use Spring Expression Language (SpEL) to reference a custom environment variable:

 ```yaml
 # In application.yml
 spring:
   ai:
     stabilityai:
       api-key: ${STABILITYAI_API_KEY}
 ```

 ```bash
 # In your environment or .env file
 export STABILITYAI_API_KEY=<your-stabilityai-api-key>
 ```

你也可以在应用代码中以编程方式设置此配置：

> [!quote]- 英文原文
> You can also set this configuration programmatically in your application code:

```java
// Retrieve API key from a secure source or environment variable
String apiKey = System.getenv("STABILITYAI_API_KEY");
```

## 自动配置（Auto-configuration）

Spring AI 为 Stability AI 图像生成客户端提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Stability AI Image Generation Client. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-stability-ai</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-stability-ai'
}
```

> [!tip] 提示
> 有关将 Spring AI BOM 添加到构建文件的说明，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]部分。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 图像生成属性（Image Generation Properties）

前缀 `spring.ai.stabilityai` 用作让你连接到 Stability AI 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.stabilityai` is used as the property prefix that lets you connect to Stability AI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.stabilityai.base-url` | 要连接的 URL | [api.stability.ai/v1](https://api.stability.ai/v1) |
| `spring.ai.stabilityai.api-key` | API 密钥 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.stabilityai.base-url | The URL to connect to | [api.stability.ai/v1](https://api.stability.ai/v1) |
> | spring.ai.stabilityai.api-key | The API Key | - |

> [!note] 说明
> 图像自动配置的启用和禁用现在通过前缀为 `spring.ai.model.image` 的顶层属性进行配置。
>
> 要启用，请设置 `spring.ai.model.image=stabilityai`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.image=none`（或任何与 `stabilityai` 不匹配的值）。
>
> 做出这一更改是为了允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the image auto-configurations are now configured via top level properties with the prefix `spring.ai.model.image`.
>
> To enable, spring.ai.model.image=stabilityai (It is enabled by default)
>
> To disable, spring.ai.model.image=none (or any value which doesn’t match stabilityai)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.stabilityai.image` 是用于配置 Stability AI 的 `ImageModel` 实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.stabilityai.image` is the property prefix that lets you configure the `ImageModel` implementation for Stability AI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.image` | 启用 Stability AI 图像模型。 | `stabilityai` |
| `spring.ai.stabilityai.image.base-url` | 可选：覆盖 `spring.ai.openai.base-url`，以提供特定的 URL | `https://api.stability.ai/v1` |
| `spring.ai.stabilityai.image.api-key` | 可选：覆盖 `spring.ai.openai.api-key`，以提供特定的 api-key | - |
| `spring.ai.stabilityai.image.n` | 要生成的图像数量。必须在 1 到 10 之间。 | 1 |
| `spring.ai.stabilityai.image.model` | 在 Stability AI 中使用的引擎/模型。模型作为路径参数在 URL 中传递。 | `stable-diffusion-v1-6` |
| `spring.ai.stabilityai.image.width` | 要生成的图像宽度，单位为像素，必须为 64 的倍数。适用特定于引擎的尺寸验证。 | 512 |
| `spring.ai.stabilityai.image.height` | 要生成的图像高度，单位为像素，必须为 64 的倍数。适用特定于引擎的尺寸验证。 | 512 |
| `spring.ai.stabilityai.image.response-format` | 返回生成图像所用的格式。必须是“application/json”或“image/png”。 | - |
| `spring.ai.stabilityai.image.cfg_scale` | 扩散过程遵循提示词文本的严格程度。范围：0 到 35。 | 7 |
| `spring.ai.stabilityai.image.clip_guidance_preset` | 传入风格预设，引导图像模型趋向特定的风格。此风格预设列表可能会发生变化。 | `NONE` |
| `spring.ai.stabilityai.image.sampler` | 扩散过程要使用的采样器。如果省略此值，将自动选择合适的采样器。 | - |
| `spring.ai.stabilityai.image.seed` | 随机噪声种子（省略此选项或使用 0 表示随机种子）。有效范围：0 到 4294967295。 | 0 |
| `spring.ai.stabilityai.image.steps` | 要运行的扩散步数。有效范围：10 到 50。 | 30 |
| `spring.ai.stabilityai.image.style_preset` | 传入风格预设，引导图像模型趋向特定的风格。此风格预设列表可能会发生变化。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.image | Enable Stability AI image model. | stabilityai |
> | spring.ai.stabilityai.image.base-url | Optional overrides the spring.ai.openai.base-url to provide a specific url | `https://api.stability.ai/v1` |
> | spring.ai.stabilityai.image.api-key | Optional overrides the spring.ai.openai.api-key to provide a specific api-key | - |
> | spring.ai.stabilityai.image.n | The number of images to be generated. Must be between 1 and 10. | 1 |
> | spring.ai.stabilityai.image.model | The engine/model to use in Stability AI. The model is passed in the URL as a path parameter. | `stable-diffusion-v1-6` |
> | spring.ai.stabilityai.image.width | Width of the image to generate, in pixels, in an increment divisible by 64. Engine-specific dimension validation applies. | 512 |
> | spring.ai.stabilityai.image.height | Height of the image to generate, in pixels, in an increment divisible by 64. Engine-specific dimension validation applies. | 512 |
> | spring.ai.stabilityai.image.response-format | The format in which the generated images are returned. Must be "application/json" or "image/png". | - |
> | spring.ai.stabilityai.image.cfg_scale | The strictness level of the diffusion process adherence to the prompt text. Range: 0 to 35. | 7 |
> | spring.ai.stabilityai.image.clip_guidance_preset | Pass in a style preset to guide the image model towards a particular style. This list of style presets is subject to change. | `NONE` |
> | spring.ai.stabilityai.image.sampler | Which sampler to use for the diffusion process. If this value is omitted, an appropriate sampler will be automatically selected. | - |
> | spring.ai.stabilityai.image.seed | Random noise seed (omit this option or use 0 for a random seed). Valid range: 0 to 4294967295. | 0 |
> | spring.ai.stabilityai.image.steps | Number of diffusion steps to run. Valid range: 10 to 50. | 30 |
> | spring.ai.stabilityai.image.style_preset | Pass in a style preset to guide the image model towards a particular style. This list of style presets is subject to change. | - |

## 运行时选项（Runtime Options）

[StabilityAiImageOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-stability-ai/src/main/java/org/springframework/ai/stabilityai/api/StabilityAiImageOptions.java) 提供了模型配置，例如要使用的模型、风格、尺寸等。

> [!quote]- 英文原文
> The [StabilityAiImageOptions.java](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-stability-ai/src/main/java/org/springframework/ai/stabilityai/api/StabilityAiImageOptions.java) provides model configurations, such as the model to use, the style, the size, etc.

启动时，可以通过 `StabilityAiImageModel(StabilityAiApi stabilityAiApi, StabilityAiImageOptions options)` 构造函数配置默认选项。或者，使用前面介绍的 `spring.ai.stabilityai.image.*` 属性。

> [!quote]- 英文原文
> On start-up, the default options can be configured with the `StabilityAiImageModel(StabilityAiApi stabilityAiApi, StabilityAiImageOptions options)` constructor. Alternatively, use the `spring.ai.stabilityai.image.*` properties described previously.

运行时，你可以通过向 `ImagePrompt` 调用添加新的、特定于请求的选项来覆盖默认选项。例如，要覆盖 Stability AI 特定的选项（如质量和要创建的图像数量），请使用以下代码示例：

> [!quote]- 英文原文
> At runtime, you can override the default options by adding new, request specific, options to the `ImagePrompt` call. For example to override the Stability AI specific options such as quality and the number of images to create, use the following code example:

```java
ImageResponse response = stabilityaiImageModel.call(
        new ImagePrompt("A light cream colored mini golden doodle",
        StabilityAiImageOptions.builder()
                .stylePreset("cinematic")
                .n(4)
                .height(1024)
                .width(1024).build())

);
```

> [!tip] 提示
> 除了特定于模型的 [StabilityAiImageOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-stability-ai/src/main/java/org/springframework/ai/stabilityai/api/StabilityAiImageOptions.java) 之外，你还可以使用可移植的 [ImageOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptions.java) 实例，通过 [ImageOptionsBuilder#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptionsBuilder.java) 创建。

> [!quote]- 英文原文
> In addition to the model specific [StabilityAiImageOptions](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-stability-ai/src/main/java/org/springframework/ai/stabilityai/api/StabilityAiImageOptions.java) you can use a portable [ImageOptions](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptions.java) instance, created with the [ImageOptionsBuilder#builder()](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageOptionsBuilder.java).

**来源**：[Stability AI Image Generation](https://docs.spring.io/spring-ai/reference/integrations/models/stability-ai.html) · Spring AI 2.1.1 · 译于 2026-12-20
