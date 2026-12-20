---
title: 指标参考
source: https://docs.spring.io/spring-ai/reference/observability/metrics.html
source_title: Metrics Reference
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 指标参考（Metrics Reference）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本页列出 Spring AI 的观测数据（observation）所产生的指标，以及它们在 Prometheus 中的名称。[[Observability|可观测性]]介绍了这些观测数据及其键。

> [!quote]- 英文原文
> This page lists the metrics that Spring AI’s observations produce, with the names they have in Prometheus. [[Observability]] describes the observations and their keys.

## 观测数据如何变成指标（How Observations Become Metrics）

Spring Boot 为每个观测数据记录两个计时器：

- 一个以该观测数据命名的计时器，用于已经完成的操作。它为观测数据的每个低基数键各带一个标签，并带有一个 `error` 标签，值为异常类名，操作成功时为 `none`。

- 一个长任务计时器，名称为观测数据的名称后跟 `.active`，用于仍在运行的操作。

> [!quote]- 英文原文
> Spring Boot records two timers for every observation:
>
> - A timer with the name of the observation, for the operations that have completed. It has a tag for each low-cardinality key of the observation, and an `error` tag with the exception class name, or `none` when the operation succeeded.
>
> - A long task timer with the name of the observation followed by `.active`, for the operations that are still running.

Prometheus 会把名称中的点替换为下划线，并加上单位和后缀。对于 `gen_ai.client.operation` 观测数据，各时间序列如下：

| 时间序列 | 含义 |
| --- | --- |
| `gen_ai_client_operation_seconds_count` | 已完成操作的数量 |
| `gen_ai_client_operation_seconds_sum` | 已完成操作的总耗时 |
| `gen_ai_client_operation_seconds_max` | 最近时间窗口内耗时最长的已完成操作 |
| `gen_ai_client_operation_active_seconds_count` | 当前正在运行的操作数量 |
| `gen_ai_client_operation_active_seconds_sum` | 正在运行的操作到目前为止的耗时 |
| `gen_ai_client_operation_active_seconds_max` | 运行时间最长的一项操作到目前为止的耗时 |

> [!quote]- 英文原文
> Prometheus replaces the dots of a name with underscores and adds the unit and a suffix. For the `gen_ai.client.operation` observation, the series are:
>
> | Series | Meaning |
> | --- | --- |
> | `gen_ai_client_operation_seconds_count` | Number of completed operations |
> | `gen_ai_client_operation_seconds_sum` | Total time of the completed operations |
> | `gen_ai_client_operation_seconds_max` | Longest completed operation in the recent time window |
> | `gen_ai_client_operation_active_seconds_count` | Number of operations running now |
> | `gen_ai_client_operation_active_seconds_sum` | Time the running operations have taken so far |
> | `gen_ai_client_operation_active_seconds_max` | Time the longest running operation has taken so far |

其他观测数据遵循同样的模式。其他注册表会以自己的方式命名时间序列；例如使用 OTLP 时，计时器会保留观测数据的名称。

> [!quote]- 英文原文
> The other observations follow the same pattern. Other registries name the series their own way; with OTLP, for example, the timer keeps the name of the observation.

## 计时器（Timers）

| 序列前缀 | 记录内容 | 标签（除 `error` 以外） |
| --- | --- | --- |
| `spring_ai_chat_client` | `ChatClient` 的调用，即 `call()` 与 `stream()` | `gen_ai_operation_name`（`framework`）、`gen_ai_system`（`spring_ai`）、`spring_ai_kind`（`chat_client`）、`spring_ai_chat_client_stream` |
| `spring_ai_advisor` | `ChatClient` 调用中的每个 advisor，包括它调用到的 advisor | `gen_ai_operation_name`（`framework`）、`gen_ai_system`（`spring_ai`）、`spring_ai_kind`（`advisor`）、`spring_ai_advisor_name` |
| `gen_ai_client_operation` | 聊天、嵌入、图像、文本转语音、转录与决策模型的调用 | `gen_ai_operation_name`（`chat`、`embedding`、`image`、`text_to_speech`、`transcription` 或 `decision`）、`gen_ai_system`（提供方，例如 `openai`）、`gen_ai_request_model`，以及用于聊天、嵌入和决策模型的 `gen_ai_response_model` |
| `spring_ai_tool` | 工具调用 | `gen_ai_operation_name`（`execute_tool`）、`gen_ai_system`（`spring_ai`）、`spring_ai_kind`（`tool_call`）、`spring_ai_tool_definition_name`、`spring_ai_tool_type` |
| `db_vector_client_operation` | 向量存储操作 | `db_operation_name`（`add`、`upsert`、`delete` 或 `query`）、`db_system`（存储，例如 `pg_vector`）、`spring_ai_kind`（`vector_store`） |

> [!quote]- 英文原文
> | Series prefix | Records | Tags (besides `error`) |
> | --- | --- | --- |
> | `spring_ai_chat_client` | `ChatClient` calls, `call()` and `stream()` | `gen_ai_operation_name` (`framework`), `gen_ai_system` (`spring_ai`), `spring_ai_kind` (`chat_client`), `spring_ai_chat_client_stream` |
> | `spring_ai_advisor` | Each advisor of a `ChatClient` call, including the advisors it calls | `gen_ai_operation_name` (`framework`), `gen_ai_system` (`spring_ai`), `spring_ai_kind` (`advisor`), `spring_ai_advisor_name` |
> | `gen_ai_client_operation` | Calls of chat, embedding, image, text-to-speech, transcription and decision models | `gen_ai_operation_name` (`chat`, `embedding`, `image`, `text_to_speech`, `transcription` or `decision`), `gen_ai_system` (the provider, for example `openai`), `gen_ai_request_model`, and `gen_ai_response_model` for chat, embedding and decision models |
> | `spring_ai_tool` | Tool calls | `gen_ai_operation_name` (`execute_tool`), `gen_ai_system` (`spring_ai`), `spring_ai_kind` (`tool_call`), `spring_ai_tool_definition_name`, `spring_ai_tool_type` |
> | `db_vector_client_operation` | Vector store operations | `db_operation_name` (`add`, `upsert`, `delete` or `query`), `db_system` (the store, for example `pg_vector`), `spring_ai_kind` (`vector_store`) |

这些计时器的嵌套方式与[[Observability#ChatClient 调用的链路（The Trace of a ChatClient Call）|追踪]]中的 span 类似。一次调用的 `spring_ai_chat_client` 计时器包含其 advisor 的耗时，而每个 `spring_ai_advisor` 计时器又包含它所调用的 advisor 的耗时，因此也包含其中的模型调用和工具调用的耗时。若要衡量花在模型上的时间，请使用 `gen_ai_client_operation`。

> [!quote]- 英文原文
> The timers nest like the spans of a [[Observability#ChatClient 调用的链路（The Trace of a ChatClient Call）|trace]]. The `spring_ai_chat_client` timer of a call includes the time of its advisors, and each `spring_ai_advisor` timer includes the time of the advisors it calls, so also of the model calls and tool calls inside it. Use `gen_ai_client_operation` to measure the time spent in the model.

## Token 用量（Token Usage）

模型调用会按提供方报告的 token 数量递增 `gen_ai.client.token.usage` 计数器，导出为 `gen_ai_client_token_usage_total`。

> [!quote]- 英文原文
> Model calls increment the `gen_ai.client.token.usage` counter by the number of tokens the provider reports, exported as `gen_ai_client_token_usage_total`.

| 标签 | 含义 |
| --- | --- |
| `gen_ai_token_type` | 提示词 token 用 `input`，补全 token 用 `output`，两者合计用 `total` |
| `gen_ai_operation_name`、`gen_ai_system`、`gen_ai_request_model`、`gen_ai_response_model` | 模型调用的低基数键，与 `gen_ai_client_operation` 计时器上的相同 |

> [!quote]- 英文原文
> | Tag | Meaning |
> | --- | --- |
> | `gen_ai_token_type` | `input` for prompt tokens, `output` for completion tokens, `total` for both |
> | `gen_ai_operation_name`, `gen_ai_system`, `gen_ai_request_model`, `gen_ai_response_model` | The low-cardinality keys of the model call, as on the `gen_ai_client_operation` timer |

如果某个提供方在一次调用中没有报告 token 用量，它不会向计数器添加任何内容。请将 `input` 与 `output` 相加，或者使用 `total`，不要三者都加。

> [!quote]- 英文原文
> A provider that reports no token usage for a call adds nothing to the counter. Sum either `input` and `output` or `total`, not all three.

## 示例查询（Example Queries）

每分钟的 token 数，按模型和 token 类型分：

> [!quote]- 英文原文
> Tokens per minute, per model and token type:

```promql
sum by (gen_ai_request_model, gen_ai_token_type) (
  rate(gen_ai_client_token_usage_total{gen_ai_token_type!="total"}[5m])
) * 60
```

聊天模型调用的平均耗时，按提供方分：

> [!quote]- 英文原文
> Average duration of chat model calls, per provider:

```promql
sum by (gen_ai_system) (rate(gen_ai_client_operation_seconds_sum{gen_ai_operation_name="chat"}[5m]))
/
sum by (gen_ai_system) (rate(gen_ai_client_operation_seconds_count{gen_ai_operation_name="chat"}[5m]))
```

失败的工具调用占比，按工具分：

> [!quote]- 英文原文
> Share of failed tool calls, per tool:

```promql
sum by (spring_ai_tool_definition_name) (rate(spring_ai_tool_seconds_count{error!="none"}[5m]))
/
sum by (spring_ai_tool_definition_name) (rate(spring_ai_tool_seconds_count[5m]))
```

正在进行的模型调用：

> [!quote]- 英文原文
> Model calls in progress:

```promql
sum by (gen_ai_system) (gen_ai_client_operation_active_seconds_count)
```

百分位数需要直方图桶，而 Spring Boot 默认不会发布它们。可以通过属性为某个计时器开启：

> [!quote]- 英文原文
> Percentiles need histogram buckets, which Spring Boot does not publish by default. Turn them on for a timer with a property:

```properties
management.metrics.distribution.percentiles-histogram.gen_ai.client.operation=true
```

然后，模型调用耗时的第 95 百分位数为：

> [!quote]- 英文原文
> Then the 95th percentile of the model call duration is:

```promql
histogram_quantile(0.95,
  sum by (le, gen_ai_system) (rate(gen_ai_client_operation_seconds_bucket[5m])))
```

## 参考资料（References）

- [Spring Boot 指标](https://docs.spring.io/spring-boot/reference/actuator/metrics.html)

- [Micrometer：命名计量器](https://docs.micrometer.io/micrometer/reference/concepts/naming.html)

- [生成式 AI 的 OpenTelemetry 语义约定](https://opentelemetry.io/docs/specs/semconv/gen-ai/)

> [!quote]- 英文原文
> - [Spring Boot Metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html)
>
> - [Micrometer: Naming Meters](https://docs.micrometer.io/micrometer/reference/concepts/naming.html)
>
> - [OpenTelemetry Semantic Conventions for Generative AI](https://opentelemetry.io/docs/specs/semconv/gen-ai/)

**来源**：[Metrics Reference](https://docs.spring.io/spring-ai/reference/observability/metrics.html) · Spring AI 2.1.1 · 译于 2026-12-20
