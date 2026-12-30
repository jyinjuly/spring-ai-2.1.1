---
title: Azure 与 Microsoft Foundry
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai/azure.html
source_title: Azure and Microsoft Foundry
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Azure 与 Microsoft Foundry（Azure and Microsoft Foundry）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

部署在 Azure / Microsoft Foundry 上的 OpenAI 模型通过 OpenAI 模块访问。没有单独的 Azure OpenAI 模块。如果你是从已移除的 `spring-ai-azure-openai` 模块升级，请参阅 [[Upgrading to 2.0#spring-ai-azure-openai 模块移除（spring-ai-azure-openai module removal）|`spring-ai-azure-openai` 模块移除]]。

> [!quote]- 英文原文
> OpenAI models deployed on Azure / Microsoft Foundry are accessed through the OpenAI module. There is no separate Azure OpenAI module. If you are upgrading from the removed `spring-ai-azure-openai` module, see [[Upgrading to 2.0#spring-ai-azure-openai 模块移除（spring-ai-azure-openai module removal）|`spring-ai-azure-openai` module removal]].

请根据所需的模型类型，使用相应的 OpenAI 页面：

- [[OpenAI Chat|OpenAI 聊天]]

- [[OpenAI Embeddings|OpenAI 嵌入]]

- [[OpenAI Image Generation|OpenAI 图像生成]]

- [[OpenAI Transcription|OpenAI 转写]]

> [!quote]- 英文原文
> Use the OpenAI page for the model type you need:
>
> - [[OpenAI Chat|OpenAI Chat]]
>
> - [[OpenAI Embeddings|OpenAI Embeddings]]
>
> - [[OpenAI Image Generation|OpenAI Image Generation]]
>
> - [[OpenAI Transcription|OpenAI Transcription]]

## 自定义 Microsoft Entra 凭据（Custom Microsoft Entra Credentials）

使用 `AzureOpenAiCredentials` 通过自定义的 Azure `TokenCredential` 进行身份验证，例如用户分配的托管标识：

> [!quote]- 英文原文
> Use `AzureOpenAiCredentials` to authenticate with a custom Azure `TokenCredential`, such as a user-assigned managed identity:

```java
TokenCredential tokenCredential = new DefaultAzureCredentialBuilder()
    .managedIdentityClientId(clientId)
    .build();

OpenAiChatOptions options = OpenAiChatOptions.builder()
    .credential(AzureOpenAiCredentials.from(tokenCredential))
    .build();
```

使用 Microsoft Entra 身份验证时，请将 `com.azure:azure-identity` 添加到应用依赖项中。

> [!quote]- 英文原文
> Add `com.azure:azure-identity` to the application dependencies when using Microsoft Entra authentication.

**来源**：[Azure 与 Microsoft Foundry](https://docs.spring.io/spring-ai/reference/integrations/models/openai/azure.html) · Spring AI 2.1.1 · 译于 2026-12-20
