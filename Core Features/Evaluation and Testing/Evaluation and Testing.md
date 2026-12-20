---
title: 评估与测试
source: https://docs.spring.io/spring-ai/reference/evaluation/index.html
source_title: Evaluation and Testing
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 评估与测试（Evaluation and Testing）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

模型的输出并非确定性的，因此测试 AI 应用既意味着对答案进行断言，也意味着对答案进行评估。Spring AI 从两方面提供帮助。

> [!quote]- 英文原文
> The output of a model is not deterministic, so testing an AI application means evaluating answers as well as asserting on them.
> Spring AI helps in two ways.

## 评估响应（Evaluating Responses）

- [[Evaluators|评估器]]介绍了 `Evaluator` 接口以及 Spring AI 自带的评估器，它们会检查响应是否相关、是否事实准确。

- [[LLM as a Judge|LLM 作为评判者]]展示了如何使用一个模型为另一个模型的答案评分。

> [!quote]- 英文原文
> - [[Evaluators]] describes the `Evaluator` interface and the evaluators that ship with Spring AI, which check a response for relevancy and factual accuracy.
>
> - [[LLM as a Judge]] shows how to use one model to score the answers of another.

## 在本地运行模型与存储（Running Models and Stores Locally）

- [[Testcontainers]]为集成测试提供服务连接。

- [[Docker Compose Dev Services]]在开发时启动你的应用所需的服务。

> [!quote]- 英文原文
> - [[Testcontainers]] provides service connections for integration tests.
>
> - [[Docker Compose Dev Services]] starts the services your application needs at development time.

**来源**：[Evaluation and Testing](https://docs.spring.io/spring-ai/reference/evaluation/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
