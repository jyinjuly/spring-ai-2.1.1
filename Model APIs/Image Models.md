---
title: 图像模型 API
source: https://docs.spring.io/spring-ai/reference/models/image.html
source_title: Image Model API
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 图像模型 API（Image Model API）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`Spring Image Model API` 旨在提供一个简单且可移植的接口，用于与各种专门从事图像生成的 [[AI Concepts#模型（Models）|AI 模型]] 交互，让开发者只需极少的代码改动就能在不同的图像相关模型之间切换。这一设计契合 Spring 模块化与可互换的理念，确保开发者可以快速让自己的应用适配与图像处理相关的不同 AI 能力。

> [!quote]- 英文原文
> The `Spring Image Model API` is designed to be a simple and portable interface for interacting with various [[AI Concepts#模型（Models）|AI Models]] specialized in image generation, allowing developers to switch between different image-related models with minimal code changes. This design aligns with Spring’s philosophy of modularity and interchangeability, ensuring developers can quickly adapt their applications to different AI capabilities related to image processing.

此外，借助 `ImagePrompt`（用于封装输入）和 `ImageResponse`（用于处理输出）等配套类，图像模型 API 统一了与专用于图像生成的 AI 模型的通信。它管理请求准备和响应解析的复杂性，为图像生成功能提供直接而简化的 API 交互。

> [!quote]- 英文原文
> Additionally, with the support of companion classes like `ImagePrompt` for input encapsulation and `ImageResponse` for output handling, the Image Model API unifies the communication with AI Models dedicated to image generation. It manages the complexity of request preparation and response parsing, offering a direct and simplified API interaction for image-generation functionalities.

Spring 图像模型 API 构建在 Spring AI 的 `Generic Model API` 之上，提供针对图像的抽象与实现。

> [!quote]- 英文原文
> The Spring Image Model API is built on top of the Spring AI `Generic Model API`, providing image-specific abstractions and implementations.

## API 概览（API Overview）

本节介绍 Spring 图像模型 API 的接口及相关类的使用指南。

> [!quote]- 英文原文
> This section provides a guide to the Spring Image Model API interface and associated classes.

## 图像模型（Image Model）

以下是 [ImageModel](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageModel.java) 接口的定义：

> [!quote]- 英文原文
> Here is the [ImageModel](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageModel.java) interface definition:

```java
@FunctionalInterface
public interface ImageModel extends Model<ImagePrompt, ImageResponse> {

	ImageResponse call(ImagePrompt request);

}
```

### ImagePrompt（ImagePrompt）

[ImagePrompt](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImagePrompt.java) 是一个 `ModelRequest`，封装了一个 [ImageMessage](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageMessage.java) 对象列表以及可选的模型请求选项。以下清单展示了 `ImagePrompt` 类的精简版本，省略了构造函数和其他工具方法：

> [!quote]- 英文原文
> The [ImagePrompt](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImagePrompt.java) is a `ModelRequest` that encapsulates a list of [ImageMessage](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageMessage.java) objects and optional model request options. The following listing shows a truncated version of the `ImagePrompt` class, excluding constructors and other utility methods:

```java
public class ImagePrompt implements ModelRequest<List<ImageMessage>> {

    private final List<ImageMessage> messages;

	private ImageOptions imageModelOptions;

    @Override
	public List<ImageMessage> getInstructions() {...}

	@Override
	public ImageOptions getOptions() {...}

    // constructors and utility methods omitted
}
```

#### ImageMessage（ImageMessage）

`ImageMessage` 类封装要使用的文本，以及该文本在影响生成图像时所占的权重。对于支持权重的模型，权重可以为正数或负数。

> [!quote]- 英文原文
> The `ImageMessage` class encapsulates the text to use and the weight that the text should have in influencing the generated image. For models that support weights, they can be positive or negative.

```java
public class ImageMessage implements MediaContent {

	private final String text;

	private @Nullable Float weight;

	private final List<Media> media;

	private final Map<String, Object> metadata;

	public ImageMessage(String text) {...}

	public ImageMessage(String text, @Nullable Float weight) {...}

	public ImageMessage(String text, @Nullable Float weight, Collection<Media> media,
			Map<String, Object> metadata) {...}

	public String getText() {...}

	public @Nullable Float getWeight() {...}

	public List<Media> getMedia() {...}

	public Map<String, Object> getMetadata() {...}
}
```

`ImageMessage` 还可以携带媒体，例如供模型编辑或组合的参考图像。在内置的图像模型中，只有 Google GenAI 图像模型会把媒体发送给模型，其他模型会忽略它。

> [!quote]- 英文原文
> An `ImageMessage` can also carry media, such as reference images for the model to edit or combine. Of the built-in image models, only the Google GenAI image model sends the media to the model; the others ignore it.

#### ImageOptions（ImageOptions）

表示可以传递给图像生成模型的选项。`ImageOptions` 接口扩展了 `ModelOptions` 接口，用于定义少量可传递给 AI 模型的可移植选项。

> [!quote]- 英文原文
> Represents the options that can be passed to the Image generation model. The `ImageOptions` interface extends the `ModelOptions` interface and is used to define few portable options that can be passed to the AI model.

`ImageOptions` 接口的定义如下：

> [!quote]- 英文原文
> The `ImageOptions` interface is defined as follows:

```java
public interface ImageOptions extends ModelOptions {

	@Nullable Integer getN();

	@Nullable String getModel();

	@Nullable Integer getWidth();

	@Nullable Integer getHeight();

	@Nullable String getResponseFormat(); // openai - url or base64 : stability ai byte[] or base64

	@Nullable String getStyle();

}
```

此外，每个特定于模型的 `ImageModel` 实现都可以有自己的选项，用于传递给 AI 模型。例如，OpenAI 图像生成模型有自己的选项，如 `quality`、`style` 等。

> [!quote]- 英文原文
> Additionally, every model specific ImageModel implementation can have its own options that can be passed to the AI model. For example, the OpenAI Image Generation model has its own options like `quality`, `style`, etc.

这是一项强大的功能，允许开发者在启动应用时使用模型特有的选项，然后在运行时通过 `ImagePrompt` 覆盖它们。

> [!quote]- 英文原文
> This is a powerful feature that allows developers to use model specific options when starting the application and then override them at runtime using the `ImagePrompt`.

### ImageResponse（ImageResponse）

`ImageResponse` 类的结构如下：

> [!quote]- 英文原文
> The structure of the `ImageResponse` class is as follows:

```java
public class ImageResponse implements ModelResponse<ImageGeneration> {

	private final ImageResponseMetadata imageResponseMetadata;

	private final List<ImageGeneration> imageGenerations;

	@Override
	public ImageGeneration getResult() {
		// get the first result
	}

	@Override
	public List<ImageGeneration> getResults() {...}

	@Override
	public ImageResponseMetadata getMetadata() {...}

    // other methods omitted

}
```

[ImageResponse](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageResponse.java) 类保存 AI 模型的输出，其中每个 `ImageGeneration` 实例包含由单个提示词产生的一个（可能有多个）输出。

> [!quote]- 英文原文
> The [ImageResponse](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageResponse.java) class holds the AI Model’s output, with each `ImageGeneration` instance containing one of potentially multiple outputs resulting from a single prompt.

`ImageResponse` 类还携带一个 `ImageResponseMetadata` 对象，保存有关 AI 模型响应的元数据。

> [!quote]- 英文原文
> The `ImageResponse` class also carries a `ImageResponseMetadata` object holding metadata about the AI Model’s response.

### ImageGeneration（ImageGeneration）

最后，[ImageGeneration](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageGeneration.java) 类扩展自 `ModelResult`，用于表示输出的响应以及该结果的相关元数据：

> [!quote]- 英文原文
> Finally, the [ImageGeneration](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-model/src/main/java/org/springframework/ai/image/ImageGeneration.java) class extends from the `ModelResult` to represent the output response and related metadata about this result:

```java
public class ImageGeneration implements ModelResult<Image> {

	private ImageGenerationMetadata imageGenerationMetadata;

	private Image image;

    @Override
	public Image getOutput() {...}

	@Override
	public ImageGenerationMetadata getMetadata() {...}

    // other methods omitted

}
```

## 可用的实现（Available Implementations）

`ImageModel` 实现由以下模型提供方提供：

- [[OpenAI Image Generation|OpenAI 图像生成]]

- [[Stability AI|StabilityAI 图像生成]]

- [[Google GenAI Image Generation|Google GenAI 图像生成]]

> [!quote]- 英文原文
> `ImageModel` implementations are provided for the following Model providers:
>
> - [[OpenAI Image Generation|OpenAI Image Generation]]
>
> - [[Stability AI|StabilityAI Image Generation]]
>
> - [[Google GenAI Image Generation|Google GenAI Image Generation]]

**来源**：[Image Model API](https://docs.spring.io/spring-ai/reference/models/image.html) · Spring AI 2.1.1 · 译于 2026-12-20
