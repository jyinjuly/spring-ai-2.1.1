---
title: 文档读取器
source: https://docs.spring.io/spring-ai/reference/integrations/document-readers/index.html
source_title: Document Readers
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 文档读取器（Document Readers）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!warning] 注意
> 下文介绍的大多数 `DocumentReader` 和 `DocumentWriter` 实现都使用 `Resource` 或资源模式构造，并在内部使用 `DefaultResourceLoader` 或其变体来访问存储。应当注意不要直接使用用户提供的 URL 来构造此类实例，因为这会带来安全影响。

> [!quote]- 英文原文
> Most `DocumentReader` and `DocumentWriter` implementations described below are constructed using a `Resource` or resource pattern and internally use a `DefaultResourceLoader` or variation of it to access storage. Care should be taken not to construct such instances using directly user supplied URLs, as there are security implications to this.

## 本节内容（In This Section）

- [[PDF]]

- [[Tika (DOCX, PPTX and More)|Tika（DOCX、PPTX 及更多）]]

- [[HTML (jsoup)|HTML（jsoup）]]

- [[Markdown]]

- [[JSON and Plain Text|JSON 与纯文本]]

> [!quote]- 英文原文
> - [[PDF]]
>
> - [[Tika (DOCX, PPTX and More)]]
>
> - [[HTML (jsoup)]]
>
> - [[Markdown]]
>
> - [[JSON and Plain Text]]

**来源**：[Document Readers](https://docs.spring.io/spring-ai/reference/integrations/document-readers/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
