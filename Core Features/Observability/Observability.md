---
title: 可观测性
source: https://docs.spring.io/spring-ai/reference/observability/index.html
source_title: Observability
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 可观测性（Observability）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

Spring AI 会为每个 AI 操作记录一个 [Micrometer 观测](https://docs.micrometer.io/micrometer/reference/observation.html)。Spring Boot 会把每个观测转换为计时器指标，并在启用追踪时转换为一个跨度（span）。模型调用还会统计其使用的 token。

> [!quote]- 英文原文
> Spring AI records a [Micrometer observation](https://docs.micrometer.io/micrometer/reference/observation.html) for every AI operation. Spring Boot turns each observation into a timer metric and, when tracing is enabled, into a span. Model calls also count the tokens they use.

## 观测内容（What Is Observed）

| 组件 | 观测名称 | 可记录或导出的内容 |
| --- | --- | --- |
| [[Observability#Chat 客户端（Chat Client）\|Chat 客户端]] | `spring.ai.chat.client` | 提示词与补全 |
| [[Observability#Chat 客户端 Advisor（Chat Client Advisors）\|Chat 客户端 Advisor]] | `spring.ai.advisor`，每个 advisor 一个 | 无 |
| [[Observability#Chat 模型（Chat Model）\|Chat 模型]]、[[Observability#嵌入模型（EmbeddingModel）\|嵌入模型]]、[[Observability#图像模型（Image Model）\|图像模型]]、[[Observability#文本转语音模型（Text-to-Speech Model）\|文本转语音模型]]、[[Observability#转录模型（Transcription Model）\|转录模型]]和[[Observability#决策模型（Decision Model）\|决策模型]]模型 | `gen_ai.client.operation`，通过 `gen_ai.operation.name` 键加以区分 | Chat 提示词与补全、图像提示词、文本转语音文本、转录文本 |
| [[Observability#工具调用（Tool Calling）\|工具调用]] | `spring.ai.tool` | 工具调用参数与结果 |
| [[Observability#向量存储（Vector Stores）\|向量存储]] | `db.vector.client.operation` | 查询响应 |

> [!quote]- 英文原文
> | Component | Observation name | Content you can log or export |
> | --- | --- | --- |
> | [[Observability#Chat 客户端（Chat Client）\|Chat Client]] | `spring.ai.chat.client` | Prompt and completion |
> | [[Observability#Chat 客户端 Advisor（Chat Client Advisors）\|Chat Client Advisors]] | `spring.ai.advisor`, one per advisor | None |
> | [[Observability#Chat 模型（Chat Model）\|Chat Model]], [[Observability#嵌入模型（EmbeddingModel）\|EmbeddingModel]], [[Observability#图像模型（Image Model）\|Image Model]], [[Observability#文本转语音模型（Text-to-Speech Model）\|Text-to-Speech Model]], [[Observability#转录模型（Transcription Model）\|Transcription Model]] and [[Observability#决策模型（Decision Model）\|Decision Model]] models | `gen_ai.client.operation`, told apart by the `gen_ai.operation.name` key | Chat prompt and completion, image prompt, text-to-speech text, transcript |
> | [[Observability#工具调用（Tool Calling）\|Tool Calling]] | `spring.ai.tool` | Tool call arguments and result |
> | [[Observability#向量存储（Vector Stores）\|Vector Stores]] | `db.vector.client.operation` | Query response |

模型调用还会递增 `gen_ai.client.token.usage` 计数器。[[Metrics Reference|指标参考]]列出了这些观测在 Prometheus 中产生的序列。

> [!quote]- 英文原文
> Model calls also increment the `gen_ai.client.token.usage` counter. The [[Metrics Reference]] lists the series these observations produce in Prometheus.

每个观测都有低基数键（low-cardinality keys）和高基数键（high-cardinality keys）：前者会成为指标的标签和跨度的属性，后者仅成为跨度的属性。提示词、补全内容、工具参数和其他内容默认从不记录，因为它们可能很大，也可能包含个人数据。下面各节中的属性用于开启这些内容的日志记录。

> [!quote]- 英文原文
> Each observation has low-cardinality keys, which become tags of metrics and attributes of spans, and high-cardinality keys, which become attributes of spans only. Prompts, completions, tool arguments and other content are never recorded by default, because they can be large and can contain personal data. The properties in each section below turn on logging of that content.

## ChatClient 调用的链路（The Trace of a ChatClient Call）

一次 `ChatClient` 调用是一条 [[Advisors|advisor 链]]，其链路（trace）会展现这条链。`spring.ai.chat.client` 跨度包含每个 advisor 对应的一个 `spring.ai.advisor` 跨度，它们按 advisor 运行的顺序嵌套。模型调用是位于最后一个 advisor `ChatModelCallAdvisor` 内部的 `gen_ai.client.operation` 跨度。

> [!quote]- 英文原文
> A `ChatClient` call is a [[Advisors|chain of advisors]], and its trace shows that chain. The `spring.ai.chat.client` span contains one `spring.ai.advisor` span for each advisor, nested in the order the advisors run. The model call is the `gen_ai.client.operation` span inside the last advisor, `ChatModelCallAdvisor`.

下面的链路是一次带 [[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|`QuestionAnswerAdvisor`]] 和一次工具调用的调用。`ToolCallingAdvisor` 之后的 advisor 会在工具循环的每一轮运行一次，因此向量存储查询和模型调用会出现两次：

> [!quote]- 英文原文
> The following trace is a call with a [[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|`QuestionAnswerAdvisor`]] and one tool call. The advisors after `ToolCallingAdvisor` run once for each round of the tool loop, so the vector store query and the model call appear twice:

![ChatClient 调用的各个跨度](<assets/Observability 01.svg>)

*图 1 — ChatClient 调用的各个跨度（The spans of a ChatClient call）*

## 启用指标与追踪（Enabling Metrics and Tracing）

只要 `ObservationRegistry` 可用，Spring AI 就会创建这些观测。添加 Spring Boot Actuator 即可获得注册表和指标，再添加追踪桥接和一个导出器即可获得跨度：

> [!quote]- 英文原文
> Spring AI creates the observations as soon as an `ObservationRegistry` is available. Add Spring Boot Actuator to get the registry and the metrics, and a tracing bridge with an exporter to get the spans:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>

<!-- Metrics in Prometheus format at /actuator/prometheus -->
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>

<!-- Traces and metrics through OpenTelemetry (OTLP) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-opentelemetry</artifactId>
</dependency>
```

有关导出器及其配置，请参阅 [Spring Boot 指标](https://docs.spring.io/spring-boot/reference/actuator/metrics.html) 和 [Spring Boot 追踪](https://docs.spring.io/spring-boot/reference/actuator/tracing.html)。Spring Boot 默认以 10% 的概率对链路进行采样；在开发时设置 `management.tracing.sampling.probability=1.0` 即可查看每一次调用。

> [!quote]- 英文原文
> See [Spring Boot Metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html) and [Spring Boot Tracing](https://docs.spring.io/spring-boot/reference/actuator/tracing.html) for the exporters and their configuration. Spring Boot samples traces at 10% by default; set `management.tracing.sampling.probability=1.0` to see every call while you develop.

> [!tip] 提示
> 要更改某个观测的键，可以定义一个其约定类型的 bean（例如 `ChatModelObservationConvention`），或者定义一个 `ObservationFilter`。

> [!quote]- 英文原文
> To change the keys of an observation, define a bean of its convention type, for example `ChatModelObservationConvention`, or an `ObservationFilter`.

## Chat 客户端（Chat Client）

`spring.ai.chat.client` 观测在调用 ChatClient 的 `call()` 或 `stream()` 操作时记录。它们衡量执行调用所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `spring.ai.chat.client` observations are recorded when a ChatClient `call()` or `stream()` operations are invoked. They measure the time spent performing the invocation and propagate the related tracing information.

**表 1 — 低基数键（Table 1. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 始终为 `framework`。 |
| `gen_ai.system` | 始终为 `spring_ai`。 |
| `spring.ai.chat.client.stream` | Chat 模型响应是否为流——`true or false` |
| `spring.ai.kind` | Spring AI 中框架 API 的种类：`chat_client`。 |

> [!quote]- 英文原文
> Table 1. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | Always `framework`. |
> | `gen_ai.system` | Always `spring_ai`. |
> | `spring.ai.chat.client.stream` | Is the chat model response a stream - `true or false` |
> | `spring.ai.kind` | The kind of framework API in Spring AI: `chat_client`. |

**表 2 — 高基数键（Table 2. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `spring.ai.chat.client.advisors` | 已配置的 Chat 客户端 advisor 列表。 |
| `spring.ai.chat.client.conversation.id` | 对话的标识符：Chat 记忆的对话 ID，或会话记忆的会话 ID。 |
| `spring.ai.chat.client.tool.names` | 传递给 Chat 客户端的工具名称。 |

> [!quote]- 英文原文
> Table 2. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `spring.ai.chat.client.advisors` | List of configured chat client advisors. |
> | `spring.ai.chat.client.conversation.id` | Identifier of the conversation: the conversation id of chat memory, or the session id of session memory. |
> | `spring.ai.chat.client.tool.names` | Names of the tools passed to the chat client. |

### 提示词与补全数据（Prompt and Completion Data）

`ChatClient` 的提示词与补全数据通常很大，并且可能包含敏感信息。因此，默认不会导出它们。

> [!quote]- 英文原文
> The `ChatClient` prompt and completion data is typically big and possibly containing sensitive information. For those reasons, it is not exported by default.

Spring AI 支持记录提示词和补全数据的日志，以帮助调试和排查问题。

> [!quote]- 英文原文
> Spring AI supports logging the prompt and completion data to help with debugging and troubleshooting.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.client.observations.log-prompt` | 是否记录 Chat 客户端提示词内容。 | `false` |
| `spring.ai.chat.client.observations.log-completion` | 是否记录 Chat 客户端补全内容。 | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.chat.client.observations.log-prompt` | Whether to log the chat client prompt content. | `false` |
> | `spring.ai.chat.client.observations.log-completion` | Whether to log the chat client completion content. | `false` |

> [!warning] 注意
> 如果开启 Chat 客户端提示词与补全数据的日志记录，就有可能暴露敏感或私密信息。请务必小心！

> [!quote]- 英文原文
> If you enable logging of the chat client prompt and completion data, there’s a risk of exposing sensitive or private information. Please, be careful!

### Chat 客户端 Advisor（Chat Client Advisors）

`spring.ai.advisor` 观测在 advisor 执行时记录。它们衡量在 advisor 中花费的时间（包括在内层 advisor 上花费的时间），并传播相关的追踪信息。

> [!quote]- 英文原文
> The `spring.ai.advisor` observations are recorded when an advisor is executed. They measure the time spent in the advisor (including the time spent on the inner advisors) and propagate the related tracing information.

**表 3 — 低基数键（Table 3. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 始终为 `framework`。 |
| `gen_ai.system` | 始终为 `spring_ai`。 |
| `spring.ai.advisor.name` | Advisor 的名称。 |
| `spring.ai.kind` | Spring AI 中框架 API 的种类：`advisor`。 |

> [!quote]- 英文原文
> Table 3. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | Always `framework`. |
> | `gen_ai.system` | Always `spring_ai`. |
> | `spring.ai.advisor.name` | Name of the advisor. |
> | `spring.ai.kind` | The kind of framework API in Spring AI: `advisor`. |

**表 4 — 高基数键（Table 4. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `spring.ai.advisor.order` | Advisor 在 advisor 链中的顺序。 |

> [!quote]- 英文原文
> Table 4. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `spring.ai.advisor.order` | Advisor order in the advisor chain. |

## Chat 模型（Chat Model）

> [!note] 说明
> OpenAI 和 Anthropic 的 Chat 模型**确实**会发出 HTTP 层观测（Chat 模型层 + HTTP 层），但有一项仅针对 OpenAI 流式调用的限制。HTTP 层观测携带 HTTP 方法、URI 和状态码，并在网络上向下游服务（AI 网关、代理、OpenAI 兼容的推理服务器）传播 `traceparent`。
>
> 对于同步调用以及 Anthropic 的流式调用，`okhttp.requests` 跨度会正确地嵌套在 `gen_ai.client.operation` 跨度下。对于 OpenAI 的流式调用，HTTP 跨度会被记录，但**不会**以 Chat 模型跨度为父跨度——SDK 的异步流式路径在调用 Spring AI 的 HTTP 客户端之前会跳到 `ForkJoinPool.commonPool()` 上，从而在该边界丢失调用线程的观测上下文。
>
> 详情请参阅 [[OpenAI Chat#可观测性（Observability）|OpenAI Chat 文档]] 和 [[Anthropic Chat#可观测性（Observability）|Anthropic Chat 文档]]。

> [!quote]- 英文原文
> Both the OpenAI and Anthropic chat models **do** emit HTTP-layer observations (chat-model layer + HTTP layer), with one limitation specific to OpenAI streaming calls. The HTTP-layer observation carries HTTP method, URI, status code, and propagates `traceparent` on the wire to downstream services (AI gateways, proxies, OpenAI-compatible inference servers).
>
> For synchronous calls, and for Anthropic streaming calls, the `okhttp.requests` span is correctly nested under the `gen_ai.client.operation` span. For OpenAI streaming calls, the HTTP span is recorded but is **not** parented under the chat-model span — the SDK’s async streaming path hops onto `ForkJoinPool.commonPool()` before invoking Spring AI’s HTTP client, dropping the calling thread’s observation context at that boundary.
>
> See the [[OpenAI Chat#可观测性（Observability）|OpenAI chat docs]] and [[Anthropic Chat#可观测性（Observability）|Anthropic chat docs]] for details.

`gen_ai.client.operation` 观测在调用 ChatModel 的 `call` 或 `stream` 方法时记录。它们衡量方法完成所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `gen_ai.client.operation` observations are recorded when calling the ChatModel `call` or `stream` methods. They measure the time spent on method completion and propagate the related tracing information.

> [!important] 重要
> `gen_ai.client.token.usage` 指标衡量单次模型调用所使用的输入和输出 token 数量。

> [!quote]- 英文原文
> The `gen_ai.client.token.usage` metrics measures number of input and output tokens used by a single model call.

**表 5 — 低基数键（Table 5. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 正在执行的操作的名称。 |
| `gen_ai.system` | 由客户端埋点识别出的模型提供方。 |
| `gen_ai.request.model` | 请求所发往的模型名称。 |
| `gen_ai.response.model` | 生成响应的模型名称。 |

> [!quote]- 英文原文
> Table 5. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | The name of the operation being performed. |
> | `gen_ai.system` | The model provider as identified by the client instrumentation. |
> | `gen_ai.request.model` | The name of the model a request is being made to. |
> | `gen_ai.response.model` | The name of the model that generated the response. |

**表 6 — 高基数键（Table 6. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.request.frequency_penalty` | 模型请求的频率惩罚设置。 |
| `gen_ai.request.max_tokens` | 模型针对一次请求生成的最大 token 数。 |
| `gen_ai.request.presence_penalty` | 模型请求的存在惩罚设置。 |
| `gen_ai.request.stop_sequences` | 模型用于停止继续生成 token 的序列列表。 |
| `gen_ai.request.stream` | 请求是否以流式模式发出。仅当为 `true` 时存在。 |
| `gen_ai.request.temperature` | 模型请求的温度设置。 |
| `gen_ai.request.top_k` | 模型请求的 top_k 采样设置。 |
| `gen_ai.request.top_p` | 模型请求的 top_p 采样设置。 |
| `gen_ai.response.finish_reasons` | 模型停止生成 token 的原因，对应收到的每个生成结果。 |
| `gen_ai.response.id` | AI 响应的唯一标识符。 |
| `gen_ai.usage.cache_creation.input_tokens` | 写入提供方管理的缓存的输入 token 数。 |
| `gen_ai.usage.cache_read.input_tokens` | 由提供方管理的缓存提供的输入 token 数。 |
| `gen_ai.usage.input_tokens` | 模型输入（提示词）中使用的 token 数。 |
| `gen_ai.usage.output_tokens` | 模型输出（补全）中使用的 token 数。 |
| `gen_ai.usage.total_tokens` | 模型交互中使用的 token 总数。 |
| `spring.ai.model.request.tool.names` | 请求中提供给模型的工具定义列表。 |

> [!quote]- 英文原文
> Table 6. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.request.frequency_penalty` | The frequency penalty setting for the model request. |
> | `gen_ai.request.max_tokens` | The maximum number of tokens the model generates for a request. |
> | `gen_ai.request.presence_penalty` | The presence penalty setting for the model request. |
> | `gen_ai.request.stop_sequences` | List of sequences that the model will use to stop generating further tokens. |
> | `gen_ai.request.stream` | Whether the request was made in streaming mode. Only present when `true`. |
> | `gen_ai.request.temperature` | The temperature setting for the model request. |
> | `gen_ai.request.top_k` | The top_k sampling setting for the model request. |
> | `gen_ai.request.top_p` | The top_p sampling setting for the model request. |
> | `gen_ai.response.finish_reasons` | Reasons the model stopped generating tokens, corresponding to each generation received. |
> | `gen_ai.response.id` | The unique identifier for the AI response. |
> | `gen_ai.usage.cache_creation.input_tokens` | The number of input tokens written to a provider-managed cache. |
> | `gen_ai.usage.cache_read.input_tokens` | The number of input tokens served from a provider-managed cache. |
> | `gen_ai.usage.input_tokens` | The number of tokens used in the model input (prompt). |
> | `gen_ai.usage.output_tokens` | The number of tokens used in the model output (completion). |
> | `gen_ai.usage.total_tokens` | The total number of tokens used in the model exchange. |
> | `spring.ai.model.request.tool.names` | List of tool definitions provided to the model in the request. |

> [!note] 说明
> 要衡量用户 token，上表列出了观测链路中出现的值。请使用由 `ChatModel` 提供的指标名称 `gen_ai.client.token.usage`。

> [!quote]- 英文原文
> For measuring user tokens, the previous table lists the values present in an observation trace. Use the metric name `gen_ai.client.token.usage` that is provided by the `ChatModel`.

### Chat 提示词与补全数据（Chat Prompt and Completion Data）

Chat 提示词与补全数据通常很大，并且可能包含敏感信息。因此，默认不会导出它们。

> [!quote]- 英文原文
> The chat prompt and completion data is typically big and possibly containing sensitive information. For those reasons, it is not exported by default.

Spring AI 支持记录 Chat 提示词与补全数据的日志，这在故障排查场景中很有用。当追踪可用时，日志将包含追踪信息，以便更好地进行关联。

> [!quote]- 英文原文
> Spring AI supports logging chat prompt and completion data, useful for troubleshooting scenarios. When tracing is available, the logs will include trace information for better correlation.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.chat.observations.log-prompt` | 记录提示词内容。`true` 或 `false` | `false` |
| `spring.ai.chat.observations.log-completion` | 记录补全内容。`true` 或 `false` | `false` |
| `spring.ai.chat.observations.include-error-logging` | 在观测中包含错误日志。`true` 或 `false` | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.chat.observations.log-prompt` | Log the prompt content. `true` or `false` | `false` |
> | `spring.ai.chat.observations.log-completion` | Log the completion content. `true` or `false` | `false` |
> | `spring.ai.chat.observations.include-error-logging` | Include error logging in observations. `true` or `false` | `false` |

> [!warning] 注意
> 如果开启 Chat 提示词与补全数据的日志记录，就有可能暴露敏感或私密信息。请务必小心！

> [!quote]- 英文原文
> If you enable logging of the chat prompt and completion data, there’s a risk of exposing sensitive or private information. Please, be careful!

## 工具调用（Tool Calling）

`spring.ai.tool` 观测在 Chat 模型交互的上下文中执行工具调用时记录。它们衡量工具调用完成所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `spring.ai.tool` observations are recorded when performing tool calling in the context of a chat model interaction. They measure the time spent on tool call completion and propagate the related tracing information.

**表 7 — 低基数键（Table 7. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 正在执行的操作的名称。始终为 `execute_tool`。 |
| `gen_ai.system` | 负责该操作的提供方。始终为 `spring_ai`。 |
| `spring.ai.kind` | Spring AI 执行的操作种类。始终为 `tool_call`。 |
| `spring.ai.tool.definition.name` | 工具的名称。 |
| `spring.ai.tool.type` | 工具的类型。默认为 `function`。 |

> [!quote]- 英文原文
> Table 7. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | The name of the operation being performed. It’s always `execute_tool`. |
> | `gen_ai.system` | The provider responsible for the operation. It’s always `spring_ai`. |
> | `spring.ai.kind` | The kind of operation performed by Spring AI. It’s always `tool_call`. |
> | `spring.ai.tool.definition.name` | The name of the tool. |
> | `spring.ai.tool.type` | The type of the tool. By default, it’s `function`. |

**表 8 — 高基数键（Table 8. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `spring.ai.tool.definition.description` | 工具的描述。 |
| `spring.ai.tool.definition.schema` | 调用该工具所用参数的 Schema。 |
| `spring.ai.tool.call.id` | 工具调用的 ID，由 Chat 模型识别。 |
| `spring.ai.tool.call.arguments` | 工具调用的输入参数。（仅在启用时） |
| `spring.ai.tool.call.result` | 工具调用执行的结果。（仅在启用时） |

> [!quote]- 英文原文
> Table 8. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `spring.ai.tool.definition.description` | Description of the tool. |
> | `spring.ai.tool.definition.schema` | Schema of the parameters used to call the tool. |
> | `spring.ai.tool.call.id` | The ID of the tool call, as identified by the chat model. |
> | `spring.ai.tool.call.arguments` | The input arguments to the tool call. (Only when enabled) |
> | `spring.ai.tool.call.result` | The result of the tool call execution. (Only when enabled) |

### 工具调用参数与结果数据（Tool Call Arguments and Result Data）

工具调用的输入参数和结果默认不会导出，因为它们可能具有敏感性。

> [!quote]- 英文原文
> The input arguments and result from the tool call are not exported by default, as they can be potentially sensitive.

Spring AI 支持将工具调用参数和结果数据导出为跨度属性。

> [!quote]- 英文原文
> Spring AI supports exporting tool call arguments and result data as span attributes.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.tools.observations.include-content` | 在观测中包含工具调用内容。`true` 或 `false` | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.tools.observations.include-content` | Include the tool call content in observations. `true` or `false` | `false` |

> [!warning] 注意
> 如果在观测中包含工具调用的参数和结果，就有可能暴露敏感或私密信息。请务必小心！

> [!quote]- 英文原文
> If you enable the inclusion of the tool call arguments and result in the observations, there’s a risk of exposing sensitive or private information. Please, be careful!

## 嵌入模型（EmbeddingModel）

> [!note] 说明
> Google GenAI、Mistral AI、Ollama、OpenAI、Transformers（ONNX）和 Google Vertex AI 的 `EmbeddingModel` 实现会记录观测。

> [!quote]- 英文原文
> The `EmbeddingModel` implementations of Google GenAI, Mistral AI, Ollama, OpenAI, Transformers (ONNX) and Google Vertex AI record observations.

`gen_ai.client.operation` 观测在嵌入模型方法调用时记录。它们衡量方法完成所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `gen_ai.client.operation` observations are recorded on embedding model method calls. They measure the time spent on method completion and propagate the related tracing information.

> [!important] 重要
> `gen_ai.client.token.usage` 指标衡量单次模型调用所使用的输入和输出 token 数量。

> [!quote]- 英文原文
> The `gen_ai.client.token.usage` metrics measures number of input and output tokens used by a single model call.

**表 9 — 低基数键（Table 9. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 正在执行的操作的名称。 |
| `gen_ai.system` | 由客户端埋点识别出的模型提供方。 |
| `gen_ai.request.model` | 请求所发往的模型名称。 |
| `gen_ai.response.model` | 生成响应的模型名称。 |

> [!quote]- 英文原文
> Table 9. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | The name of the operation being performed. |
> | `gen_ai.system` | The model provider as identified by the client instrumentation. |
> | `gen_ai.request.model` | The name of the model a request is being made to. |
> | `gen_ai.response.model` | The name of the model that generated the response. |

**表 10 — 高基数键（Table 10. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.request.embedding.dimensions` | 输出嵌入的维度数。 |
| `gen_ai.usage.input_tokens` | 模型输入中使用的 token 数。 |
| `gen_ai.usage.total_tokens` | 模型交互中使用的 token 总数。 |

> [!quote]- 英文原文
> Table 10. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.request.embedding.dimensions` | The number of dimensions the resulting output embeddings have. |
> | `gen_ai.usage.input_tokens` | The number of tokens used in the model input. |
> | `gen_ai.usage.total_tokens` | The total number of tokens used in the model exchange. |

> [!note] 说明
> 要衡量用户 token，上表列出了观测链路中出现的值。请使用由 `EmbeddingModel` 提供的指标名称 `gen_ai.client.token.usage`。

> [!quote]- 英文原文
> For measuring user tokens, the previous table lists the values present in an observation trace. Use the metric name `gen_ai.client.token.usage` that is provided by the `EmbeddingModel`.

## 图像模型（Image Model）

> [!note] 说明
> Google GenAI、OpenAI 和 Stability AI 的 `ImageModel` 实现会记录观测。

> [!quote]- 英文原文
> The `ImageModel` implementations of Google GenAI, OpenAI and Stability AI record observations.

`gen_ai.client.operation` 观测在图像模型方法调用时记录。它们衡量方法完成所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `gen_ai.client.operation` observations are recorded on image model method calls. They measure the time spent on method completion and propagate the related tracing information.

> [!important] 重要
> `gen_ai.client.token.usage` 指标衡量单次模型调用所使用的输入和输出 token 数量。

> [!quote]- 英文原文
> The `gen_ai.client.token.usage` metrics measures number of input and output tokens used by a single model call.

**表 11 — 低基数键（Table 11. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 正在执行的操作的名称。 |
| `gen_ai.system` | 由客户端埋点识别出的模型提供方。 |
| `gen_ai.request.model` | 请求所发往的模型名称。 |

> [!quote]- 英文原文
> Table 11. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | The name of the operation being performed. |
> | `gen_ai.system` | The model provider as identified by the client instrumentation. |
> | `gen_ai.request.model` | The name of the model a request is being made to. |

**表 12 — 高基数键（Table 12. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.request.image.response_format` | 生成图像的返回格式。 |
| `gen_ai.request.image.size` | 要生成的图像尺寸（例如 `1024x1024`）。 |
| `gen_ai.request.image.style` | 要生成的图像风格。 |
| `gen_ai.usage.input_tokens` | 模型输入中使用的 token 数。 |
| `gen_ai.usage.output_tokens` | 模型输出中使用的 token 数。 |
| `gen_ai.usage.total_tokens` | 模型交互中使用的 token 总数。 |

> [!quote]- 英文原文
> Table 12. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.request.image.response_format` | The format in which the generated image is returned. |
> | `gen_ai.request.image.size` | The size of the image to generate (e.g. `1024x1024`). |
> | `gen_ai.request.image.style` | The style of the image to generate. |
> | `gen_ai.usage.input_tokens` | The number of tokens used in the model input. |
> | `gen_ai.usage.output_tokens` | The number of tokens used in the model output. |
> | `gen_ai.usage.total_tokens` | The total number of tokens used in the model exchange. |

### 图像提示词数据（Image Prompt Data）

图像提示词数据通常很大，并且可能包含敏感信息。因此，默认不会导出它们。

> [!quote]- 英文原文
> The image prompt data is typically big and possibly containing sensitive information. For those reasons, it is not exported by default.

Spring AI 支持记录图像提示词数据的日志，这在故障排查场景中很有用。当追踪可用时，日志将包含追踪信息，以便更好地进行关联。

> [!quote]- 英文原文
> Spring AI supports logging image prompt data, useful for troubleshooting scenarios. When tracing is available, the logs will include trace information for better correlation.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.image.observations.log-prompt` | 记录图像提示词内容。`true` 或 `false` | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.image.observations.log-prompt` | Log the image prompt content. `true` or `false` | `false` |

> [!warning] 注意
> 如果开启图像提示词数据的日志记录，就有可能暴露敏感或私密信息。请务必小心！

> [!quote]- 英文原文
> If you enable logging of the image prompt data, there’s a risk of exposing sensitive or private information. Please, be careful!

## 文本转语音模型（Text-to-Speech Model）

> [!note] 说明
> 目前仅以下 AI 模型提供方的 `TextToSpeechModel` 实现支持可观测性功能：OpenAI、ElevenLabs、Google GenAI。

> [!quote]- 英文原文
> Observability features are currently supported only for `TextToSpeechModel` implementations from the following AI model providers: OpenAI, ElevenLabs, Google GenAI.

`gen_ai.client.operation` 观测在文本转语音模型方法调用时记录，`call` 和 `stream` 均如此（一次流式调用是一个观测，从订阅开始到流结束）。它们衡量方法完成所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `gen_ai.client.operation` observations are recorded on text-to-speech model method calls, `call` and `stream` alike (a streamed call is one observation, from the subscription to the end of the stream). They measure the time spent on method completion and propagate the related tracing information.

> [!important] 重要
> `gen_ai.client.token.usage` 指标衡量单次模型调用所使用的输入和输出 token 数量。

> [!quote]- 英文原文
> The `gen_ai.client.token.usage` metrics measures number of input and output tokens used by a single model call.

**表 13 — 低基数键（Table 13. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 正在执行的操作的名称：`text_to_speech`。 |
| `gen_ai.system` | 由客户端埋点识别出的模型提供方。 |
| `gen_ai.request.model` | 请求所发往的模型名称。 |

> [!quote]- 英文原文
> Table 13. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | The name of the operation being performed: `text_to_speech`. |
> | `gen_ai.system` | The model provider as identified by the client instrumentation. |
> | `gen_ai.request.model` | The name of the model a request is being made to. |

**表 14 — 高基数键（Table 14. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.request.audio.voice` | 用于合成语音的音色。 |
| `gen_ai.request.audio.response_format` | 合成音频的返回格式。 |
| `gen_ai.request.audio.speed` | 合成语音的速度。 |
| `gen_ai.request.stream` | 请求是否以流式模式发出。仅当为 `true` 时存在。 |

> [!quote]- 英文原文
> Table 14. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.request.audio.voice` | The voice to synthesize speech with. |
> | `gen_ai.request.audio.response_format` | The format in which the synthesized audio is returned. |
> | `gen_ai.request.audio.speed` | The speed of the synthesized speech. |
> | `gen_ai.request.stream` | Whether the request was made in streaming mode. Only present when `true`. |

### 文本转语音的文本数据（Text-to-Speech Text Data）

传给模型的文本可能包含敏感信息，因此默认不会导出。返回的音频则从不导出。

> [!quote]- 英文原文
> The text given to the model may contain sensitive information, so it is not exported by default. The audio that comes back is never exported.

Spring AI 支持记录该文本的日志，这在故障排查场景中很有用。当追踪可用时，日志将包含追踪信息，以便更好地进行关联。

> [!quote]- 英文原文
> Spring AI supports logging the text, useful for troubleshooting scenarios. When tracing is available, the logs will include trace information for better correlation.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.audio.speech.observations.log-text` | 记录传给文本转语音模型的文本。`true` 或 `false` | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.audio.speech.observations.log-text` | Log the text given to the text-to-speech model. `true` or `false` | `false` |

> [!warning] 注意
> 如果开启文本转语音文本的日志记录，就有可能暴露敏感或私密信息。请务必小心！

> [!quote]- 英文原文
> If you enable logging of the text-to-speech text, there’s a risk of exposing sensitive or private information. Please, be careful!

## 转录模型（Transcription Model）

> [!note] 说明
> 目前仅以下 AI 模型提供方的 `TranscriptionModel` 实现支持可观测性功能：OpenAI、Google GenAI。

> [!quote]- 英文原文
> Observability features are currently supported only for `TranscriptionModel` implementations from the following AI model providers: OpenAI, Google GenAI.

`gen_ai.client.operation` 观测在转录模型方法调用时记录，`call` 和 `stream` 均如此。它们衡量方法完成所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `gen_ai.client.operation` observations are recorded on transcription model method calls, `call` and `stream` alike. They measure the time spent on method completion and propagate the related tracing information.

> [!important] 重要
> `gen_ai.client.token.usage` 指标衡量单次模型调用所使用的输入和输出 token 数量。

> [!quote]- 英文原文
> The `gen_ai.client.token.usage` metrics measures number of input and output tokens used by a single model call.

**表 15 — 低基数键（Table 15. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 正在执行的操作的名称：`transcription`。 |
| `gen_ai.system` | 由客户端埋点识别出的模型提供方。 |
| `gen_ai.request.model` | 请求所发往的模型名称。 |

> [!quote]- 英文原文
> Table 15. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | The name of the operation being performed: `transcription`. |
> | `gen_ai.system` | The model provider as identified by the client instrumentation. |
> | `gen_ai.request.model` | The name of the model a request is being made to. |

**表 16 — 高基数键（Table 16. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.request.stream` | 请求是否以流式模式发出。仅当为 `true` 时存在。 |

> [!quote]- 英文原文
> Table 16. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.request.stream` | Whether the request was made in streaming mode. Only present when `true`. |

传给模型的音频从不被描述（其名称会是调用方机器上的路径），也从不被观测处理器读取，因为它可能是模型只能消费一次的流。

> [!quote]- 英文原文
> The audio given to the model is never described (its name would be a path on the caller’s machine), and it is never read by an observation handler, since it may be a stream the model consumes once.

### 转录文本数据（Transcript Data）

转录模型返回的转录文本通常属于个人数据，因此默认不会导出。

> [!quote]- 英文原文
> The transcript a transcription model returns is personal data as a rule, so it is not exported by default.

Spring AI 支持记录转录文本的日志，这在故障排查场景中很有用。当追踪可用时，日志将包含追踪信息，以便更好地进行关联。

> [!quote]- 英文原文
> Spring AI supports logging the transcript, useful for troubleshooting scenarios. When tracing is available, the logs will include trace information for better correlation.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.audio.transcription.observations.log-transcript` | 记录转录模型返回的转录文本。`true` 或 `false` | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.audio.transcription.observations.log-transcript` | Log the transcript returned by the transcription model. `true` or `false` | `false` |

> [!warning] 注意
> 如果开启转录文本的日志记录，就有可能暴露敏感或私密信息。请务必小心！

> [!quote]- 英文原文
> If you enable logging of the transcript, there’s a risk of exposing sensitive or private information. Please, be careful!

## 决策模型（Decision Model）

`gen_ai.client.operation` 观测在决策模型方法调用时记录，操作名为 `decision`。它们衡量方法完成所花费的时间，并传播相关的追踪信息。包含多个问题的请求是一个操作：其耗时和 token 用量只记录一次。决策请求不携带生成参数，因此不会记录任何生成参数。

> [!quote]- 英文原文
> The `gen_ai.client.operation` observations are recorded on decision model method calls, with the `decision` operation name. They measure the time spent on method completion and propagate the related tracing information. A request with several questions is one operation: its duration and token usage are recorded once. A decision request carries no generation parameters, so none are recorded.

**表 17 — 低基数键（Table 17. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.operation.name` | 正在执行的操作的名称，始终为 `decision`。 |
| `gen_ai.system` | 由客户端埋点识别出的模型提供方。 |
| `gen_ai.request.model` | 请求所发往的模型名称。 |
| `gen_ai.response.model` | 生成响应的模型名称。 |

> [!quote]- 英文原文
> Table 17. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.operation.name` | The name of the operation being performed, always `decision`. |
> | `gen_ai.system` | The model provider as identified by the client instrumentation. |
> | `gen_ai.request.model` | The name of the model a request is being made to. |
> | `gen_ai.response.model` | The name of the model that generated the response. |

**表 18 — 高基数键（Table 18. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `gen_ai.response.id` | AI 响应的唯一标识符（当提供方报告时）。 |
| `gen_ai.usage.input_tokens` | 模型输入中使用的 token 数。 |
| `gen_ai.usage.output_tokens` | 模型输出中使用的 token 数。 |
| `gen_ai.usage.total_tokens` | 模型交互中使用的 token 总数。 |

> [!quote]- 英文原文
> Table 18. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `gen_ai.response.id` | The unique identifier for the AI response, when the provider reports one. |
> | `gen_ai.usage.input_tokens` | The number of tokens used in the model input. |
> | `gen_ai.usage.output_tokens` | The number of tokens used in the model output. |
> | `gen_ai.usage.total_tokens` | The total number of tokens used in the model exchange. |

## 向量存储（Vector Stores）

除 [[Amazon Bedrock Knowledge Base]] 存储外，Spring AI 中的所有向量存储实现都经过埋点，可通过 Micrometer 提供指标和分布式追踪数据。

> [!quote]- 英文原文
> All vector store implementations in Spring AI, except the [[Amazon Bedrock Knowledge Base]] store, are instrumented to provide metrics and distributed tracing data through Micrometer.

`db.vector.client.operation` 观测在与向量存储交互时记录。它们衡量 `query`、`add`、`upsert` 和 `delete` 操作所花费的时间，并传播相关的追踪信息。

> [!quote]- 英文原文
> The `db.vector.client.operation` observations are recorded when interacting with the Vector Store. They measure the time spent on the `query`, `add`, `upsert` and `delete` operations and propagate the related tracing information.

**表 19 — 低基数键（Table 19. Low Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `db.operation.name` | 正在执行的操作或命令的名称。为 `add`、`upsert`、`delete` 或 `query` 之一。 |
| `db.system` | 由客户端埋点识别的数据库管理系统（DBMS）产品。为 `VectorStoreProvider` 的取值之一：`azure`、`cassandra`、`chroma`、`couchbase`、`elasticsearch`、`gemfire`、`mariadb`、`milvus`、`mongodb`、`neo4j`、`opensearch`、`oracle`、`pg_vector`、`pinecone`、`qdrant`、`redis`、`s3_vector`、`simple`、`typesense`、`weaviate`。 |
| `spring.ai.kind` | Spring AI 中框架 API 的种类：`vector_store`。 |

> [!quote]- 英文原文
> Table 19. Low Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `db.operation.name` | The name of the operation or command being executed. One of `add`, `upsert`, `delete`, or `query`. |
> | `db.system` | The database management system (DBMS) product as identified by the client instrumentation. One of the values of `VectorStoreProvider`: `azure`, `cassandra`, `chroma`, `couchbase`, `elasticsearch`, `gemfire`, `mariadb`, `milvus`, `mongodb`, `neo4j`, `opensearch`, `oracle`, `pg_vector`, `pinecone`, `qdrant`, `redis`, `s3_vector`, `simple`, `typesense`, `weaviate`. |
> | `spring.ai.kind` | The kind of framework API in Spring AI: `vector_store`. |

**表 20 — 高基数键（Table 20. High Cardinality Keys）**

| 名称 | 描述 |
| --- | --- |
| `db.collection.name` | 数据库中集合（表、容器）的名称。 |
| `db.namespace` | 数据库的名称，在服务器地址和端口范围内完全限定。 |
| `db.search.similarity_metric` | 相似性搜索中使用的度量。 |
| `db.vector.dimension_count` | 向量的维度。 |
| `db.vector.field_name` | 向量的名称字段（例如字段名）。 |
| `db.vector.query.content` | 正在执行的搜索查询的内容。 |
| `db.vector.query.filter` | 搜索查询中使用的元数据过滤器。 |
| `db.vector.query.similarity_threshold` | 接受所有搜索分数的相似性阈值。阈值 0.0 表示接受任何相似性，或禁用相似性阈值过滤。阈值 1.0 表示要求精确匹配。 |
| `db.vector.query.top_k` | 查询返回的最相似的 top-k 个向量。 |

> [!quote]- 英文原文
> Table 20. High Cardinality Keys
>
> | Name | Description |
> | --- | --- |
> | `db.collection.name` | The name of a collection (table, container) within the database. |
> | `db.namespace` | The name of the database, fully qualified within the server address and port. |
> | `db.search.similarity_metric` | The metric used in similarity search. |
> | `db.vector.dimension_count` | The dimension of the vector. |
> | `db.vector.field_name` | The name field as of the vector (e.g. a field name). |
> | `db.vector.query.content` | The content of the search query being executed. |
> | `db.vector.query.filter` | The metadata filters used in the search query. |
> | `db.vector.query.similarity_threshold` | Similarity threshold that accepts all search scores. A threshold value of 0.0 means any similarity is accepted or disable the similarity threshold filtering. A threshold value of 1.0 means an exact match is required. |
> | `db.vector.query.top_k` | The top-k most similar vectors returned by a query. |

### 响应数据（Response Data）

向量搜索响应数据通常很大，并且可能包含敏感信息。因此，默认不会导出它们。

> [!quote]- 英文原文
> The vector search response data is typically big and possibly containing sensitive information. For those reasons, it is not exported by default.

Spring AI 支持以 `INFO` 级别记录查询返回的文档，这在故障排查场景中很有用。这些文档只会写入日志，绝不会添加到观测中。当追踪可用时，日志将包含追踪信息，以便更好地进行关联。

> [!quote]- 英文原文
> Spring AI supports logging the documents a query returns, at `INFO` level, useful for troubleshooting scenarios. The documents are written to the log only; they are never added to the observation. When tracing is available, the logs will include trace information for better correlation.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.observations.log-query-response` | 记录向量存储查询响应的内容。`true` 或 `false` | `false` |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | `spring.ai.vectorstore.observations.log-query-response` | Log the vector store query response content. `true` or `false` | `false` |

> [!warning] 注意
> 如果开启向量搜索响应数据的日志记录，就有可能暴露敏感或私密信息。请务必小心！

> [!quote]- 英文原文
> If you enable logging of the vector search response data, there’s a risk of exposing sensitive or private information. Please, be careful!

## 本节内容（In This Section）

- [[Metrics Reference|指标参考]]

> [!quote]- 英文原文
> - [[Metrics Reference]]

**来源**：[Observability](https://docs.spring.io/spring-ai/reference/observability/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
