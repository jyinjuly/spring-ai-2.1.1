---
title: Google GenAI 图像生成
source: https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/image.html
source_title: Google GenAI Image
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Google GenAI 图像生成（Google GenAI Image）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Gemini 2.5 Flash Image 模型](https://ai.google.dev/gemini-api/docs/models/gemini-2.5-flash-image)和 [Gemini 3.1 Flash Image 模型](https://ai.google.dev/gemini-api/docs/models/gemini-3.1-flash-image)通过 Gemini Developer API 或 Vertex AI 使用 Google 的图像模型提供图像生成能力。

> [!quote]- 英文原文
> The [Gemini 2.5 Flash Image Model](https://ai.google.dev/gemini-api/docs/models/gemini-2.5-flash-image) and [Gemini 3.1 Flash Image Model](https://ai.google.dev/gemini-api/docs/models/gemini-3.1-flash-image) provides image generation using Google’s image models through either the Gemini Developer API or Vertex AI.

它们以主流的价位和较低的延迟提供高质量的图像生成与对话式编辑。

> [!quote]- 英文原文
> They provide high-quality image generation and conversational editing at a mainstream price point and low latency.

它是 [Gemini 3 Pro Image 模型](https://ai.google.dev/gemini-api/docs/models/gemini-3-pro-image)的高效率对应版本，针对速度与大批量开发者使用场景进行了优化。

> [!quote]- 英文原文
> It serves as the high-efficiency counterpart to [Gemini 3 Pro Image Model](https://ai.google.dev/gemini-api/docs/models/gemini-3-pro-image), optimized for speed and high-volume developer use cases.

本实现提供两种认证方式：

- **Gemini Developer API**：使用 API 密钥，适合快速原型构建与开发

- **Vertex AI**：使用 Google Cloud 凭证，适合需要企业级功能的生产部署

> [!quote]- 英文原文
> This implementation provides two authentication modes:
>
> - **Gemini Developer API**: Use an API key for quick prototyping and development
>
> - **Vertex AI**: Use Google Cloud credentials for production deployments with enterprise features

## 前提条件（Prerequisites）

请选择以下认证方式之一：

> [!quote]- 英文原文
> Choose one of the following authentication methods:

### 选项 1：Gemini Developer API（API 密钥）（Option 1: Gemini Developer API (API Key)）

- 从 [Google AI Studio](https://aistudio.google.com/app/apikey) 获取 API 密钥

- 将 API 密钥设置为环境变量，或在你的应用属性中设置

> [!quote]- 英文原文
> - Obtain an API key from the [Google AI Studio](https://aistudio.google.com/app/apikey)
>
> - Set the API key as an environment variable or in your application properties

### 选项 2：Vertex AI（Google Cloud）（Option 2: Vertex AI (Google Cloud)）

- 安装适合你所使用操作系统的 [gcloud](https://cloud.google.com/sdk/docs/install) CLI。

- 运行以下命令进行认证。将 `PROJECT_ID` 替换为你的 Google Cloud 项目 ID，并将 `ACCOUNT` 替换为你的 Google Cloud 用户名。

> [!quote]- 英文原文
> - Install the [gcloud](https://cloud.google.com/sdk/docs/install) CLI, appropriate for your OS.
>
> - Authenticate by running the following command. Replace `PROJECT_ID` with your Google Cloud project ID and `ACCOUNT` with your Google Cloud username.

```none
gcloud config set project <PROJECT_ID> &&
gcloud auth application-default login <ACCOUNT>
```

### 添加仓库与 BOM（Add Repositories and BOM）

Spring AI 构件发布在 Maven Central 和 Spring Snapshot 仓库中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将这些仓库添加到你的构建系统。

> [!quote]- 英文原文
> Spring AI artifacts are published in Maven Central and Spring Snapshot repositories. Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

为便于依赖管理，Spring AI 提供了 BOM（物料清单，bill of materials），以确保整个项目使用一致的 Spring AI 版本。请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建系统。

> [!quote]- 英文原文
> To help with dependency management, Spring AI provides a BOM (bill of materials) to ensure that a consistent version of Spring AI is used throughout the entire project. Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build system.

## 自动配置（Auto-configuration）

Spring AI 为 Google GenAI 图像模型提供 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Google GenAI image Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-google-genai-image</artifactId>
</dependency>
```

或添加到你的 Gradle `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-google-genai-image'
}
```

> [!tip] 提示
> 有关将 Spring AI BOM 添加到构建文件的方法，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

### 图像生成属性（Image generation Properties）

#### 连接属性（Connection Properties）

前缀 `spring.ai.google.genai` 是用于连接 Google GenAI 图像生成 API 的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai` is used as the property prefix that lets you connect to Google GenAI image generation API.

> [!note] 说明
> 这些连接属性与 Google GenAI Chat 模块共用。如果你同时使用聊天和图像生成，只需在 `spring.ai.google.genai` 前缀下配置一次连接。

> [!quote]- 英文原文
> The connection properties are shared with the Google GenAI Chat module. If you use both chat and image generation, configure the connection once, under the `spring.ai.google.genai` prefix.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.google.genai.api-key` | Gemini Developer API 的 API 密钥。提供后会使用 Gemini Developer API，而不是 Vertex AI。 | - |
| `spring.ai.google.genai.project-id` | Google Cloud Platform 项目 ID（Vertex AI 模式必需） | - |
| `spring.ai.google.genai.location` | Google Cloud 区域（Vertex AI 模式必需） | - |
| `spring.ai.google.genai.credentials-uri` | Google Cloud 凭证的 URI。提供后会用其创建 `GoogleCredentials` 实例进行认证。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.google.genai.api-key | API key for Gemini Developer API. When provided, the client uses the Gemini Developer API instead of Vertex AI. | - |
> | spring.ai.google.genai.project-id | Google Cloud Platform project ID (required for Vertex AI mode) | - |
> | spring.ai.google.genai.location | Google Cloud region (required for Vertex AI mode) | - |
> | spring.ai.google.genai.credentials-uri | URI to Google Cloud credentials. When provided it is used to create a `GoogleCredentials` instance for authentication. | - |

> [!note] 说明
> 现在，自动配置的启用与禁用通过前缀为 `spring.ai.model.image` 的顶层属性进行配置。
>
> 要启用，设置 `spring.ai.model.image=google-genai`（默认已启用）
>
> 要禁用，设置 `spring.ai.model.image=none`（或任何与 google-genai 不匹配的值）
>
> 此改动是为了支持配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the auto-configurations are now configured via top level properties with the prefix `spring.ai.model.image`.
>
> To enable, spring.ai.model.image=google-genai (It is enabled by default)
>
> To disable, spring.ai.model.image=none (or any value which doesn’t match google-genai)
>
> This change is done to allow configuration of multiple models.

#### 图像生成属性（Image generation Properties）

前缀 `spring.ai.google.genai.image` 是用于配置 Google GenAI 图像模型实现的属性前缀。

> [!quote]- 英文原文
> The prefix `spring.ai.google.genai.image` is the property prefix that lets you configure the image model implementation for Google GenAI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.image` | 启用 Google GenAI API 模型。 | google-genai |
| `spring.ai.google.genai.image.n` | 要生成的图像数量。必须介于 1 和 4 之间。 | - |
| `spring.ai.google.genai.image.model` | 要使用的 [Google GenAI 模型](https://docs.cloud.google.com/gemini-enterprise-agent-platform/models)。受支持的模型包括 `gemini-2.5-flash-image`、`gemini-3-pro-image` 和 `gemini-3.1-flash-image` | - |
| `spring.ai.google.genai.image.aspect-ratio` | 生成图像的宽高比。支持的值为 1:1、3:4、4:3、9:16 和 16:9 | 1:1 |
| `spring.ai.google.genai.image.seed` | 图像生成的随机种子。当 `add-watermark` 设为 true 时不可用。 | - |
| `spring.ai.google.genai.image.safety-filter-level` | 安全过滤的过滤级别。支持的值为 BLOCK_LOW_AND_ABOVE、BLOCK_MEDIUM_AND_ABOVE、BLOCK_ONLY_HIGH 和 BLOCK_NONE。 | - |
| `spring.ai.google.genai.image.person-generation` | 允许模型生成人物图像。支持的值为 DONT_ALLOW、ALLOW_ADULT 和 ALLOW_ALL。 | - |
| `spring.ai.google.genai.image.output-mime-type` | 生成图像的 MIME 类型。 | - |
| `spring.ai.google.genai.image.output-compression-quality` | 生成图像的压缩质量（仅适用于 `image/jpeg`）。 | - |
| `spring.ai.google.genai.image.labels` | 用户指定的标签，用于跟踪计费使用情况。 | - |
| `spring.ai.google.genai.image.image-size` | 生成图像最长边的尺寸。支持的尺寸为 1K 和 2K。 | - |
| `spring.ai.google.genai.image.temperature` | 控制 token 选择的随机程度。较低的值会产生较不发散的回复，较高的值会产生更多样或更具创造性的结果。 | - |
| `spring.ai.google.genai.image.top-p` | 按概率从高到低选择 token，直到它们的概率之和等于此值。 | - |
| `spring.ai.google.genai.image.top-k` | 在每个 token 选择步骤中，对概率最高的 `top-k` 个 token 进行采样。 | - |
| `spring.ai.google.genai.image.max-output-tokens` | 响应中可生成的 token 最大数量。 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.image | Enable Google GenAI API model. | google-genai |
> | spring.ai.google.genai.image.n | The number of images to generate. Must be between 1 and 4. | - |
> | spring.ai.google.genai.image.model | The [Google GenAI model](https://docs.cloud.google.com/gemini-enterprise-agent-platform/models) to use. Supported models include `gemini-2.5-flash-image`, `gemini-3-pro-image` and `gemini-3.1-flash-image` | - |
> | spring.ai.google.genai.image.aspect-ratio | The aspect ratio of the generated images. Supported values are 1:1, 3:4, 4:3, 9:16, and 16:9 | 1:1 |
> | spring.ai.google.genai.image.seed | Random seed for image generation. This is not available when `add-watermark` is set to true. | - |
> | spring.ai.google.genai.image.safety-filter-level | Filter level for safety filtering. Supported values are BLOCK_LOW_AND_ABOVE, BLOCK_MEDIUM_AND_ABOVE, BLOCK_ONLY_HIGH and BLOCK_NONE. | - |
> | spring.ai.google.genai.image.person-generation | Allows generation of people by the model. Supported values are DONT_ALLOW, ALLOW_ADULT and ALLOW_ALL. | - |
> | spring.ai.google.genai.image.output-mime-type | MIME type of the generated image. | - |
> | spring.ai.google.genai.image.output-compression-quality | Compression quality of the generated image (for `image/jpeg` only). | - |
> | spring.ai.google.genai.image.labels | User specified labels to track billing usage. | - |
> | spring.ai.google.genai.image.image-size | The size of the largest dimension of the generated image. Supported sizes are 1K and 2K. | - |
> | spring.ai.google.genai.image.temperature | Controls the degree of randomness in token selection. Lower values produce less open-ended responses, higher values produce more diverse or creative results. | - |
> | spring.ai.google.genai.image.top-p | Tokens are selected from the most to least probable until the sum of their probabilities equals this value. | - |
> | spring.ai.google.genai.image.top-k | For each token selection step, the `top-k` tokens with the highest probabilities are sampled. | - |
> | spring.ai.google.genai.image.max-output-tokens | Maximum number of tokens that can be generated in the response. | - |

## 示例控制器（Sample Controller）

[创建](https://start.spring.io/)一个新的 Spring Boot 项目，并将 `spring-ai-starter-model-google-genai-image` 添加到你的 pom（或 gradle）依赖中。

> [!quote]- 英文原文
> [Create](https://start.spring.io/) a new Spring Boot project and add the `spring-ai-starter-model-google-genai-image` to your pom (or gradle) dependencies.

在 `src/main/resources` 目录下添加 `application.properties` 文件，以启用并配置 Google GenAI 图像模型：

> [!quote]- 英文原文
> Add a `application.properties` file, under the `src/main/resources` directory, to enable and configure the Google GenAI image model:

### 使用 Gemini Developer API（API 密钥）（Using Gemini Developer API (API Key)）

```application.properties
spring.ai.google.genai.api-key=YOUR_API_KEY
spring.ai.google.genai.image.model=gemini-2.5-flash-image
```

### 使用 Vertex AI（Using Vertex AI）

```application.properties
spring.ai.google.genai.project-id=YOUR_PROJECT_ID
spring.ai.google.genai.location=YOUR_PROJECT_LOCATION
spring.ai.google.genai.image.model=gemini-2.5-flash-image
```

这将创建一个 `GoogleGenAiImageModel` 实现，你可以将其注入到你的类中。下面是一个使用该图像模型生成图像的简单 `@Controller` 类示例。

> [!quote]- 英文原文
> This will create a `GoogleGenAiImageModel` implementation that you can inject into your class. Here is an example of a simple `@Controller` class that uses the image model for images generations.

```java
@RestController
public class ImageController {

    private final ImageModel imageModel;

    @Autowired
    public ImageController(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    @GetMapping("/ai/image")
    public Map generate(@RequestParam(value = "message", defaultValue = "A painting of a sunset over a mountain") String message) {
        ImagePrompt imagePrompt = new ImagePrompt(message);
        ImageResponse imageResponse = this.imageModel.call(imagePrompt);
        return Map.of("images", imageResponse);
    }
}
```

## 手动配置（Manual Configuration）

[GoogleGenAiImageModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai-image/src/main/java/org/springframework/ai/google/genai/image/GoogleGenAiImageModel.java) 实现了 `ImageModel`。

> [!quote]- 英文原文
> The [GoogleGenAiImageModel](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-google-genai-image/src/main/java/org/springframework/ai/google/genai/image/GoogleGenAiImageModel.java) implements the `ImageModel`.

将 `spring-ai-google-genai-image` 依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-google-genai-image` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-google-genai-image</artifactId>
</dependency>
```

或添加到你的 Gradle `build.gradle` 构建文件：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-google-genai-image'
}
```

> [!tip] 提示
> 有关将 Spring AI BOM 添加到构建文件的方法，请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `GoogleGenAiImageModel` 并将其用于图像生成：

> [!quote]- 英文原文
> Next, create a `GoogleGenAiImageModel` and use it for images:

### 使用 API 密钥（Using API Key）

```java
GoogleGenAiImageConnectionDetails connectionDetails =
    GoogleGenAiImageConnectionDetails.builder()
        .apiKey(System.getenv("GOOGLE_API_KEY"))
        .build();

GoogleGenAiImageOptions options = GoogleGenAiImageOptions.builder()
    .model(GoogleGenAiImageOptions.DEFAULT_MODEL_NAME)
    .build();

var imageModel = new GoogleGenAiImageModel(connectionDetails, options);

ImageResponse imageResponse = imageModel
	.call(new ImagePrompt("A painting of a sunset over a mountain"));
```

### 使用 Vertex AI（Using Vertex AI）

```java
GoogleGenAiImageConnectionDetails connectionDetails =
    GoogleGenAiImageConnectionDetails.builder()
        .projectId(System.getenv("GOOGLE_CLOUD_PROJECT"))
        .location(System.getenv("GOOGLE_CLOUD_LOCATION"))
        .build();

GoogleGenAiImageOptions options = GoogleGenAiImageOptions.builder()
    .model(GoogleGenAiImageOptions.DEFAULT_MODEL_NAME)
    .build();

var imageModel = new GoogleGenAiImageModel(connectionDetails, options);

ImageResponse imageResponse = imageModel
	.call(new ImagePrompt("A painting of a sunset over a mountain"));
```

## 安全过滤级别（Safety Filter Levels）

Google GenAI 图像 API 支持不同的安全过滤级别：

- `BLOCK_LOW_AND_ABOVE`：当不安全内容的概率为低、中或高时进行拦截

- `BLOCK_MEDIUM_AND_ABOVE`：当不安全内容的概率为中或高时进行拦截

- `BLOCK_ONLY_HIGH`：当不安全内容的概率为高时进行拦截

- `BLOCK_NONE`：无论不安全内容的概率如何，始终显示

- `SAFETY_FILTER_LEVEL_UNSPECIFIED`：未指定阈值，使用默认阈值进行拦截

> [!quote]- 英文原文
> The Google GenAI image API supports different filter levels for safety filtering:
>
> - `BLOCK_LOW_AND_ABOVE`: Block when low, medium or high probability of unsafe content
>
> - `BLOCK_MEDIUM_AND_ABOVE`: Block when medium or high probability of unsafe content
>
> - `BLOCK_ONLY_HIGH`: Block when high probability of unsafe content
>
> - `BLOCK_NONE`: Always show regardless of probability of unsafe content
>
> - `SAFETY_FILTER_LEVEL_UNSPECIFIED`: Threshold is unspecified, block using default threshold

## 人物生成（Person Generation）

Google GenAI 图像 API 允许模型以不同的级别生成人物图像：

- `DONT_ALLOW`：禁止生成人物图像

- `ALLOW_ADULT`：生成成人的图像，但不生成儿童的图像

- `ALLOW_ALL`：生成包含成人和儿童的图像

- `PERSON_GENERATION_UNSPECIFIED`：未指定阈值，使用默认阈值生成人物图像

> [!quote]- 英文原文
> The Google GenAI image API allows the model to generate images of people with different levels:
>
> - `DONT_ALLOW`: Block generation of images of people
>
> - `ALLOW_ADULT`: Generate images of adults, but not children
>
> - `ALLOW_ALL`: Generate images that include adults and children
>
> - `PERSON_GENERATION_UNSPECIFIED`: Threshold is unspecified, generate images of people using default threshold

**来源**：[Google GenAI Image](https://docs.spring.io/spring-ai/reference/integrations/models/google-genai/image.html) · Spring AI 2.1.1 · 译于 2026-12-20
