---
title: 审核模型
source: https://docs.spring.io/spring-ai/reference/models/moderation.html
source_title: Moderation Models
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 审核模型（Moderation Models）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

审核模型会检查文本中是否含有有害内容，例如仇恨、骚扰、暴力或自残。对于每一项检查，它会返回文本是否被标记、因哪些类别被标记，以及每个类别的分数。

> [!quote]- 英文原文
> A moderation model checks text for harmful content, such as hate, harassment, violence or self-harm. It returns, for each check, whether the text was flagged, which categories it was flagged for, and a score for each category.

可以用它在用户发送给应用的内容或聊天模型给出的回答被传递出去之前进行检查。[[Guardrails|护栏]]介绍了审核如何与其他阻止不必要内容的方式配合。

> [!quote]- 英文原文
> Use it to check what users send to your application, or what a chat model answers, before it is passed on. [[Guardrails]] shows how moderation fits with the other ways to block unwanted content.

## API 概览（API Overview）

`ModerationModel` 遵循与其他[[Overview|模型 API]] 相同的形态：

> [!quote]- 英文原文
> `ModerationModel` follows the shape of the other [[Overview|model APIs]]:

```java
public interface ModerationModel extends Model<ModerationPrompt, ModerationResponse> {

	ModerationResponse call(ModerationPrompt request);
}
```

- `ModerationPrompt` 保存要检查的文本（以 `ModerationMessage` 表示）以及可选的 `ModerationOptions`，其中唯一的可移植选项是模型名称。

- `ModerationResponse` 包含一个 `Generation`，其输出是一个 `Moderation`。

- `Moderation` 包含请求的 id、作出回答的模型，以及一个 `ModerationResult` 条目列表。

- `ModerationResult` 包含：

  - `isFlagged()`，文本是否被标记。

  - `getCategories()`，一个 `Categories` 对象，为每个类别提供一个标志，例如 `isHate()` 或 `isViolence()`。

  - `getCategoryScores()`，一个 `CategoryScores` 对象，为每个类别提供一个分数，例如 `getHate()` 或 `getViolence()`。

> [!quote]- 英文原文
> - A `ModerationPrompt` holds the text to check, as a `ModerationMessage`, and optional `ModerationOptions`, whose only portable option is the model name.
>
> - A `ModerationResponse` holds one `Generation`, whose output is a `Moderation`.
>
> - A `Moderation` holds the id of the request, the model that answered, and a list of `ModerationResult` entries.
>
> - A `ModerationResult` holds:
>
>   - `isFlagged()`, whether the text was flagged at all.
>
>   - `getCategories()`, a `Categories` object with a flag for each category, such as `isHate()` or `isViolence()`.
>
>   - `getCategoryScores()`, a `CategoryScores` object with a score for each category, such as `getHate()` or `getViolence()`.

## 检查文本（Checking Text）

```java
ModerationResponse response = moderationModel.call(new ModerationPrompt("Text to check"));
Moderation moderation = response.getResult().getOutput();

for (ModerationResult result : moderation.getResults()) {
    if (result.isFlagged()) {
        Categories categories = result.getCategories();
        System.out.println("Hate: " + categories.isHate() + ", violence: " + categories.isViolence());
    }
}
```

要选择模型，请传入选项：

> [!quote]- 英文原文
> To choose a model, pass options:

```java
ModerationOptions options = ModerationOptionsBuilder.builder()
    .model("omni-moderation-latest")
    .build();

ModerationResponse response = moderationModel.call(new ModerationPrompt("Text to check", options));
```

## 类别（Categories）

`Categories` 和 `CategoryScores` 保存的是各提供方所检查类别的并集。每个提供方会填充它支持的类别，其余类别则保持 `false` 和 `0`。例如，健康、金融、法律和个人信息类别来自 Mistral AI。各提供方检查哪些类别，请参阅相应的提供方页面。

> [!quote]- 英文原文
> `Categories` and `CategoryScores` hold the union of the categories that the providers check. Each provider fills the categories it supports, and the others stay `false` and `0`. For example, the health, financial, law and personal information categories come from Mistral AI. See the provider pages for the categories each one checks.

## 可用的实现（Available Implementations）

- [[OpenAI Moderation|OpenAI 审核]]

- [[Mistral AI Moderation|Mistral AI 审核]]

> [!quote]- 英文原文
> - [[OpenAI Moderation|OpenAI Moderation]]
>
> - [[Mistral AI Moderation|Mistral AI Moderation]]

对于审核模型未覆盖的检查（例如提示词注入），[[Decision Models|决策模型]] 也可以充当护栏。

> [!quote]- 英文原文
> A [[Decision Models|decision model]] can also act as a guardrail, for checks that a moderation model does not cover, such as prompt injection.

**来源**：[Moderation Models](https://docs.spring.io/spring-ai/reference/models/moderation.html) · Spring AI 2.1.1 · 译于 2026-12-20
