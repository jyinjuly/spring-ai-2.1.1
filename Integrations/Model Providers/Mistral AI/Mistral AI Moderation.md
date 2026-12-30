---
title: 审核
source: https://docs.spring.io/spring-ai/reference/integrations/models/mistral-ai/moderation.html
source_title: Moderation
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 审核（Moderation）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 简介（Introduction）

Spring AI 支持 Mistral AI 推出的新审核服务，该服务由 Mistral Moderation 模型提供支持。它能够沿多个策略维度检测有害文本内容。有关 Mistral AI 审核模型的更多信息，请参阅此[链接](https://docs.mistral.ai/capabilities/guardrailing/)。

> [!quote]- 英文原文
> Spring AI supports the new moderation service introduced by Mistral AI and powered by the Mistral Moderation model. It enables the detection of harmful text content along several policy dimensions. Follow this [link](https://docs.mistral.ai/capabilities/guardrailing/) for more information on the Mistral AI moderation model.

## 先决条件（Prerequisites）

1. 创建一个 Mistral AI 账户并获取 API 密钥。你可以在 [Mistral AI 注册页面](https://auth.mistral.ai/ui/registration) 注册，并在 [API Keys 页面](https://console.mistral.ai/api-keys/) 生成 API 密钥。

2. 将 `spring-ai-mistral-ai` 依赖添加到项目的构建文件中。更多信息请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> 1. Create an Mistral AI account and obtain an API key. You can sign up at [Mistral AI registration page](https://auth.mistral.ai/ui/registration) and generate an API key on the [API Keys page](https://console.mistral.ai/api-keys/).
>
> 2. Add the `spring-ai-mistral-ai` dependency to your project’s build file. For more information, refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section.

## 自动配置（Auto-configuration）

Spring AI 为 Mistral AI 审核模型提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Mistral AI Moderation Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-mistral-ai</artifactId>
</dependency>
```

或添加到 Gradle 的 `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-mistral-ai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

## 审核属性（Moderation Properties）

### 连接属性（Connection Properties）

前缀 `spring.ai.mistralai` 用作属性前缀，让你可以连接到 Mistral AI。

> [!quote]- 英文原文
> The prefix spring.ai.mistralai is used as the property prefix that lets you connect to Mistral AI.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.mistralai.base-url | 要连接的 URL | [api.mistral.ai](https://api.mistral.ai) |
| spring.ai.mistralai.api-key | API 密钥 | - |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.mistralai.base-url | The URL to connect to | [api.mistral.ai](https://api.mistral.ai) |
> | spring.ai.mistralai.api-key | The API Key | - |

### 配置属性（Configuration Properties）

> [!note] 说明
> 审核自动配置的启用和禁用，现在通过前缀为 `spring.ai.model.moderation` 的顶层属性进行配置。
>
> 要启用，请使用 `spring.ai.model.moderation=mistral`（默认已启用）
>
> 要禁用，请使用 `spring.ai.model.moderation=none`（或任何与 mistral 不匹配的值）
>
> 此更改旨在允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the moderation auto-configurations are now configured via top level properties with the prefix `spring.ai.model.moderation`.
>
> To enable, spring.ai.model.moderation=mistral (It is enabled by default)
>
> To disable, spring.ai.model.moderation=none (or any value which doesn’t match mistral)
>
> This change is done to allow configuration of multiple models.

前缀 `spring.ai.mistralai.moderation` 是用于配置 Mistral AI 审核模型的属性前缀。

> [!quote]- 英文原文
> The prefix spring.ai.mistralai.moderation is used as the property prefix for configuring the Mistral AI moderation model.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| spring.ai.model.moderation | 启用审核模型 | mistral |
| spring.ai.mistralai.moderation.base-url | 要连接的 URL | [api.mistral.ai](https://api.mistral.ai) |
| spring.ai.mistralai.moderation.api-key | API 密钥 | - |
| spring.ai.mistralai.moderation.model | 用于审核的模型 ID。 | mistral-moderation-latest |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.moderation | Enable Moderation model | mistral |
> | spring.ai.mistralai.moderation.base-url | The URL to connect to | [api.mistral.ai](https://api.mistral.ai) |
> | spring.ai.mistralai.moderation.api-key | The API Key | - |
> | spring.ai.mistralai.moderation.model | ID of the model to use for moderation. | mistral-moderation-latest |

> [!note] 说明
> 你可以覆盖公共的 `spring.ai.mistralai.base-url`、`spring.ai.mistralai.api-key` 属性。`spring.ai.mistralai.moderation.base-url`、`spring.ai.mistralai.moderation.api-key` 属性如果设置了，将优先于公共属性。当你希望为不同模型和不同模型端点使用不同的 Mistral AI 账户时，这很有用。

> [!quote]- 英文原文
> You can override the common `spring.ai.mistralai.base-url`, `spring.ai.mistralai.api-key`, properties. The `spring.ai.mistralai.moderation.base-url`, `spring.ai.mistralai.moderation.api-key`, properties, if set, take precedence over the common properties. This is useful if you want to use different Mistral AI accounts for different models and different model endpoints.

> [!tip] 提示
> 所有以 `spring.ai.mistralai.moderation` 为前缀的属性都可以在运行时覆盖。

> [!quote]- 英文原文
> All properties prefixed with `spring.ai.mistralai.moderation` can be overridden at runtime.

## 运行时选项（Runtime Options）

`MistralAiModerationOptions` 类提供了发出审核请求时可用的选项。启动时，将使用 spring.ai.mistralai.moderation 指定的选项，但你可以在运行时覆盖这些选项。

> [!quote]- 英文原文
> The MistralAiModerationOptions class provides the options to use when making a moderation request. On start-up, the options specified by spring.ai.mistralai.moderation are used, but you can override these at runtime.

例如：

> [!quote]- 英文原文
> For example:

```java
MistralAiModerationOptions moderationOptions = MistralAiModerationOptions.builder()
    .model("mistral-moderation-latest")
    .build();

ModerationPrompt moderationPrompt = new ModerationPrompt("Text to be moderated", this.moderationOptions);
ModerationResponse response = mistralAiModerationModel.call(this.moderationPrompt);

// Access the moderation results
Moderation moderation = response.getResult().getOutput();

// Print general information
System.out.println("Moderation ID: " + moderation.getId());
System.out.println("Model used: " + moderation.getModel());

// Access the moderation results (there's usually only one, but it's a list)
for (ModerationResult result : moderation.getResults()) {
    System.out.println("\nModeration Result:");
    System.out.println("Flagged: " + result.isFlagged());

    // Access categories
    Categories categories = result.getCategories();
    System.out.println("\nCategories:");
    System.out.println("Law: " + categories.isLaw());
    System.out.println("Financial: " + categories.isFinancial());
    System.out.println("PII: " + categories.isPii());
    System.out.println("Sexual: " + categories.isSexual());
    System.out.println("Hate: " + categories.isHate());
    System.out.println("Harassment: " + categories.isHarassment());
    System.out.println("Self-Harm: " + categories.isSelfHarm());
    System.out.println("Sexual/Minors: " + categories.isSexualMinors());
    System.out.println("Hate/Threatening: " + categories.isHateThreatening());
    System.out.println("Violence/Graphic: " + categories.isViolenceGraphic());
    System.out.println("Self-Harm/Intent: " + categories.isSelfHarmIntent());
    System.out.println("Self-Harm/Instructions: " + categories.isSelfHarmInstructions());
    System.out.println("Harassment/Threatening: " + categories.isHarassmentThreatening());
    System.out.println("Violence: " + categories.isViolence());

    // Access category scores
    CategoryScores scores = result.getCategoryScores();
    System.out.println("\nCategory Scores:");
    System.out.println("Law: " + scores.getLaw());
    System.out.println("Financial: " + scores.getFinancial());
    System.out.println("PII: " + scores.getPii());
    System.out.println("Sexual: " + scores.getSexual());
    System.out.println("Hate: " + scores.getHate());
    System.out.println("Harassment: " + scores.getHarassment());
    System.out.println("Self-Harm: " + scores.getSelfHarm());
    System.out.println("Sexual/Minors: " + scores.getSexualMinors());
    System.out.println("Hate/Threatening: " + scores.getHateThreatening());
    System.out.println("Violence/Graphic: " + scores.getViolenceGraphic());
    System.out.println("Self-Harm/Intent: " + scores.getSelfHarmIntent());
    System.out.println("Self-Harm/Instructions: " + scores.getSelfHarmInstructions());
    System.out.println("Harassment/Threatening: " + scores.getHarassmentThreatening());
    System.out.println("Violence: " + scores.getViolence());
}
```

## 手动配置（Manual Configuration）

将 `spring-ai-mistral-ai` 依赖添加到项目 Maven 的 `pom.xml` 文件中：

> [!quote]- 英文原文
> Add the `spring-ai-mistral-ai` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-mistral-ai</artifactId>
</dependency>
```

或添加到 Gradle 的 `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-mistral-ai'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

接下来，创建一个 `MistralAiModerationModel`：

> [!quote]- 英文原文
> Next, create an MistralAiModerationModel:

```java
MistralAiModerationApi mistralAiModerationApi = MistralAiModerationApi.builder()
    .apiKey(System.getenv("MISTRAL_AI_API_KEY"))
    .build();

MistralAiModerationModel mistralAiModerationModel = MistralAiModerationModel.builder()
    .mistralAiModerationApi(mistralAiModerationApi)
    .build();

MistralAiModerationOptions moderationOptions = MistralAiModerationOptions.builder()
    .model("mistral-moderation-latest")
    .build();

ModerationPrompt moderationPrompt = new ModerationPrompt("Text to be moderated", this.moderationOptions);
ModerationResponse response = this.mistralAiModerationModel.call(this.moderationPrompt);
```

## 示例代码（Example Code）

`MistralAiModerationModelIT` 测试提供了一些使用该库的通用示例。你可以参考此测试获取更详细的使用示例。

> [!quote]- 英文原文
> The `MistralAiModerationModelIT` test provides some general examples of how to use the library. You can refer to this test for more detailed usage examples.

**来源**：[Moderation](https://docs.spring.io/spring-ai/reference/integrations/models/mistral-ai/moderation.html) · Spring AI 2.1.1 · 译于 2026-12-20
