---
title: 贡献指南
source: https://docs.spring.io/spring-ai/reference/resources/contributing.html
source_title: Contribution Guidelines
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 贡献指南（Contribution Guidelines）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 代码格式与 Javadoc（Code Formatting and Javadoc）

在提交 PR 之前，请格式化源代码并检查 Javadoc：

> [!quote]- 英文原文
> Before submitting a PR, format the sources and check the Javadoc:

```
./mvnw process-sources
./mvnw javadoc:javadoc
```

本地构建也会自动格式化源代码。有关代码风格和其他构建命令，请参阅 [CONTRIBUTING.md](https://github.com/spring-projects/spring-ai/blob/main/CONTRIBUTING.md)。

> [!quote]- 英文原文
> Local builds also format the sources automatically.
> See [CONTRIBUTING.md](https://github.com/spring-projects/spring-ai/blob/main/CONTRIBUTING.md) for the code style and the other build commands.

## 贡献新的 AI 模型实现（Contributing a New AI Model Implementation）

本节概述了贡献新的 AI 模型实现的步骤。AI 模型千差万别，输入和输出也多种多样——从将文本输入转换为文本输出的聊天模型，到根据文本描述生成图像的文本到图像模型。复杂的模型甚至可以处理多种类型的输入和输出，例如将文本、图像和视频组合起来生成混合媒体输出。

> [!quote]- 英文原文
> This section outlines the steps for contributing a new AI model implementation.
> AI models vary significantly, with diverse inputs and outputs — from chat models that translate text input into text output, to text-to-image models that generate images from text descriptions.
> Complex models may even handle multiple types of input and output, such as combining text, images, and videos to produce mixed media output.

要贡献新模型，请遵循以下步骤：

1. **创建底层客户端 API 类**：如果没有现成的 Java 客户端适合该 AI 模型，你需要开发一个底层客户端 API 类。这通常涉及使用 Spring Framework 的 `RestClient` 类，类似于 `MistralAiApi` 类。

2. **创建模型的实现**：确保你的客户端符合 [[Generic Model API]]。如果你的模型的输入和输出受支持，请使用现有的请求和响应类。否则，请为 Generic Model API 创建新类，并建立一个新 Java 包。默认情况下，不要记录提示词、补全内容或其他可能包含个人数据的内容。

3. **实现自动配置和 Spring Boot Starter**：这一步涉及创建必要的自动配置和 Spring Boot Starter，以便在 Spring Boot 应用中轻松实例化新模型。

4. **编写测试**：所有新增的类都应配有全面的测试。现有测试可以作为组织和实现测试的有用参考。

5. **为你的贡献编写文档**：确保你的文档遵循现有格式，关于建议的结构和格式示例，请参阅 [[OpenAI Chat|OpenAI Chat 文档]]。

> [!quote]- 英文原文
> To contribute a new model, adhere to the following steps:
>
> 1. **Create a Low-Level Client API Class**: If no existing Java client suits the AI model, you’ll need to develop a low-level client API class. This often involves utilizing the `RestClient` class from the Spring Framework, similar to the `MistralAiApi` class.
>
> 2. **Create a Model implementation** Ensure your client conforms to the [[Generic Model API]]. Use existing request and response classes if your model’s inputs and outputs are supported. If not, create new classes for the Generic Model API and establish a new Java package. Do not log prompts, completions or other content that can contain personal data by default.
>
> 3. **Implement Auto-Configuration and a Spring Boot Starter**: This step involves creating the necessary auto-configuration and Spring Boot Starter to easily instantiate the new model with Spring Boot applications.
>
> 4. **Write Tests**: All new classes should be accompanied by comprehensive tests. Existing tests can serve as a useful reference for structuring and implementing your tests.
>
> 5. **Document Your Contribution**: Ensure your documentation follows the existing format, For an example of the suggested structure and formatting, refer to the [[OpenAI Chat|Open AI Chat documentation]].

遵循这些指南，我们就能在遵循统一的实现和文档模式的同时，大幅扩展框架所支持的模型范围。

> [!quote]- 英文原文
> By following these guidelines, we can greatly expand the framework’s range of supported models while following a common implementation and documentation pattern.

**来源**：[Contribution Guidelines](https://docs.spring.io/spring-ai/reference/resources/contributing.html) · Spring AI 2.1.1 · 译于 2026-12-20
