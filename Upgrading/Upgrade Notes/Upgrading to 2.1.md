---
title: 升级到 2.1
source: https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html
source_title: Upgrading to 2.1
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 升级到 2.1（Upgrading to 2.1）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 升级到 2.1.1（Upgrading to 2.1.1）

### Google GenAI Java SDK 2.x（Google GenAI Java SDK 2.x）

Google GenAI 各模块现在使用 [Google GenAI Java SDK](https://github.com/googleapis/java-genai) 的 2.x 版本，而不再是 1.x。它们要求 SDK 版本为 2.7.0 或更高。

> [!quote]- 英文原文
> The Google GenAI modules now use version 2.x of the [Google GenAI Java SDK](https://github.com/googleapis/java-genai), up from 1.x. They need version 2.7.0 or later of the SDK.

#### 影响（Impact）

- 对于使用 API 密钥进行认证的 Gemini Developer API 客户端，SDK 现在会把请求发送到 API 的 `v1` 版本，而不是 `v1beta`。`v1` 是稳定版本，但提供的功能较少。在撰写本文时，它拒绝函数调用和 JSON 输出，而上下文缓存、预览模型以及 `-latest` 模型别名只能由 `v1beta` 提供。

- Spring AI 为 Gemini Developer API 构建的客户端仍继续使用 `v1beta`：包括自动配置的聊天客户端，以及嵌入、图像、文字转语音和转录连接详情中的客户端。它们没有任何变化；Vertex AI 也没有变化，它保留自己的版本。如果设置了 SDK 的 `GOOGLE_GENAI_API_VERSION` 环境变量，这些客户端会改用该变量指定的版本。SDK 会把该变量应用到每一个客户端（包括 Vertex AI 客户端），并按原样使用变量指定的版本。建议使用值 `beta`，它会对 Gemini Developer API 选择 `v1beta`，对 Vertex AI 选择 `v1beta1`。

- 你自己构建的 `Client` 会采用默认的 `v1`。如果不做下面的修改，带工具的聊天调用会失败并报 `Function calling is not enabled for api version v1`，调用预览模型则会返回 `404`。

> [!quote]- 英文原文
> - The SDK now sends the requests of a Gemini Developer API client, which is one that authenticates with an API key, to the `v1` version of the API instead of `v1beta`. The `v1` version is the stable one and serves fewer features. At the time of writing it rejects function calling and JSON output, and context caching, the preview models and the `-latest` model aliases are only served by `v1beta`.
>
> - The clients that Spring AI builds for the Gemini Developer API keep using `v1beta`: the auto-configured chat client, and the clients of the embedding, image, text-to-speech and transcription connection details. Nothing changes for them, and nothing changes for Vertex AI, which keeps its own version. If the `GOOGLE_GENAI_API_VERSION` environment variable of the SDK is set, these clients use the version that it names instead. The SDK applies that variable to every client, the Vertex AI ones included, and uses the version it names as it is. Prefer the value `beta`, which selects `v1beta` for the Gemini Developer API and `v1beta1` for Vertex AI.
>
> - A `Client` that you build yourself gets the `v1` default. Without the change below, a chat call with tools fails with `Function calling is not enabled for api version v1`, and a call to a preview model fails with a `404`.

#### 迁移（Migration）

为你自行构建的 Gemini Developer API 客户端设置 API 版本：

> [!quote]- 英文原文
> Set the API version on the clients that you build for the Gemini Developer API:

```java
// Before
Client genAiClient = Client.builder()
    .apiKey(System.getenv("GOOGLE_API_KEY"))
    .build();

// After
Client genAiClient = Client.builder()
    .apiKey(System.getenv("GOOGLE_API_KEY"))
    .httpOptions(HttpOptions.builder().apiVersion("v1beta").build())
    .build();
```

SDK 的 `GOOGLE_GENAI_API_VERSION=beta` 环境变量对这些客户端有同样的效果。

> [!quote]- 英文原文
> The `GOOGLE_GENAI_API_VERSION=beta` environment variable of the SDK has the same effect on these clients.

### Markdown 文档读取器（Markdown Document Reader）

#### 变更：`String` 构造函数只读取单个资源（Changed: The `String` Constructors Read a Single Resource）

`MarkdownDocumentReader` 的 `String` 构造函数现在与其他文档读取器一样，使用 `DefaultResourceLoader` 解析位置，而不再使用 `PathMatchingResourcePatternResolver`。

> [!quote]- 英文原文
> The `String` constructors of `MarkdownDocumentReader` now resolve their location with a `DefaultResourceLoader`, like the other document readers, instead of a `PathMatchingResourcePatternResolver`.

##### 影响（Impact）

- 不含模式的位置（例如 `classpath:docs/guide.md`）的读取方式与之前相同。

- 位置模式（例如 `classpath:docs/.md`）或以 `classpath:` 开头的位置会被拒绝，并抛出 `IllegalArgumentException`。

> [!quote]- 英文原文
> - A location without a pattern, such as `classpath:docs/guide.md`, is read as before.
>
> - A location pattern, such as `classpath:docs/.md` or a location that starts with `classpath:`, is rejected with an `IllegalArgumentException`.

##### 迁移（Migration）

要读取匹配某个模式的所有资源，请使用 `ResourcePatternResolver` 解析它们，并将它们传给接受 `List<Resource>` 的构造函数：

> [!quote]- 英文原文
> To read all the resources that match a pattern, resolve them with a `ResourcePatternResolver` and pass them to the constructor that accepts a `List<Resource>`:

```java
// Before
MarkdownDocumentReader reader = new MarkdownDocumentReader("classpath:docs/*.md", config);

// After
Resource[] resources = new PathMatchingResourcePatternResolver().getResources("classpath:docs/*.md");
MarkdownDocumentReader reader = new MarkdownDocumentReader(List.of(resources), config);
```

### Redis 向量存储 `searchByText` 的过滤值会被转义（Redis Vector Store `searchByText` Filter Values Escaped）

当传给 `RedisVectorStore.searchByText` 的过滤表达式形如 `field == 'value'` 时，值现在会在放入 RediSearch TAG 子句之前进行转义，因此始终按字面匹配。

> [!quote]- 英文原文
> When the filter expression passed to `RedisVectorStore.searchByText` has the form `field == 'value'`, the value is now escaped before it is placed into the RediSearch TAG clause, so that it is always matched literally.

#### 影响（Impact）

此前，包含 `-`、`.`、`@` 或 `:` 等字符的值会导致 RediSearch 语法错误，除非手动转义。现在已经手动转义的值会被再次转义，因而不再匹配任何文档。例如，`tenant == 'tenant\-a'` 现在匹配的是字面标签值 `tenant\-a`，而不是 `tenant-a`。

> [!quote]- 英文原文
> Previously, values containing characters such as `-`, `.`, `@` or `:` caused a RediSearch syntax error unless they were escaped manually. Manually escaped values are now escaped a second time and no longer match any document. For example, `tenant == 'tenant\-a'` now matches the literal tag value `tenant\-a` instead of `tenant-a`.

值中的 RediSearch 查询语法（例如 `|` 或 `*`）也不再被解释。

> [!quote]- 英文原文
> RediSearch query syntax in the value, such as `|` or `*`, is no longer interpreted either.

#### 迁移（Migration）

移除 `field == 'value'` 过滤表达式值中的所有手动转义：

> [!quote]- 英文原文
> Remove any manual escaping from values in `field == 'value'` filter expressions:

```java
// Before
vectorStore.searchByText("query", "content", 10, "tenant == 'tenant\\-a'");

// After
vectorStore.searchByText("query", "content", 10, "tenant == 'tenant-a'");
```

要使用 RediSearch 查询语法，请改为传入不带 `==` 简写的原始查询子句，例如 `@tenant:{tenant\-a | tenant\-b}`。原始查询子句会按原样追加到查询中，且不得包含不受信任的输入。

> [!quote]- 英文原文
> To use RediSearch query syntax, pass a raw query clause without the `==` shorthand instead, for example `@tenant:{tenant\-a | tenant\-b}`. Raw query clauses are appended to the query as is and must not contain untrusted input.

## 升级到 2.1.0（Upgrading to 2.1.0）

### Spring Boot 4.2（Spring Boot 4.2）

Spring AI 2.1 基于 Spring Boot 4.2 构建，Spring AI 2.0 基于 Spring Boot 4.1 构建。请将你的应用升级到 Spring Boot 4.2，并同时升级到 Spring AI 2.1。

> [!quote]- 英文原文
> Spring AI 2.1 is built on Spring Boot 4.2, and Spring AI 2.0 on Spring Boot 4.1. Upgrade your application to Spring Boot 4.2 together with Spring AI 2.1.

### 2.1 的新增内容（New in 2.1）

这些功能是新增的，无需迁移：

- `VectorStore.upsert(…)` 可以写入文档以及你自己计算的嵌入，并替换具有相同 id 的文档。参见[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

- `VectorStoreRetriever.similaritySearch(float[], SearchRequest)` 使用你自己计算的查询嵌入进行搜索，无需使用该存储的嵌入模型。参见[[Vector Store API#使用用户提供的查询嵌入进行搜索（Searching with a User-Supplied Query Embedding）|使用用户提供的查询嵌入进行搜索]]。

- 会话记忆以事件日志的形式保存对话（包括工具调用），并在其增长时进行压缩。它取代了已弃用的 `ChatMemory` API，参见[[Upgrading to 2.1#聊天记忆（Chat Memory）|聊天记忆]]和[[Session API|会话记忆]]。

- 工具调用确认会暂停工具调用循环，以便人员在工具调用执行前予以批准。参见[[Tool Call Confirmation|工具调用确认]]。

- 除 `OpenAiChatModel` 的 Chat Completions API 之外，`OpenAiResponsesChatModel` 还支持 OpenAI Responses API。参见 [[Responses API|OpenAI Responses API]]。

- `DecisionModel` 是新的模型 API，将在下一节介绍。

> [!quote]- 英文原文
> These features are new and need no migration:
>
> - `VectorStore.upsert(…)` writes documents together with embeddings you computed yourself, and replaces a document with the same id. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]].
>
> - `VectorStoreRetriever.similaritySearch(float[], SearchRequest)` searches with a query embedding you computed yourself, without the embedding model of the store. See [[Vector Store API#使用用户提供的查询嵌入进行搜索（Searching with a User-Supplied Query Embedding）|Searching with a User-Supplied Query Embedding]].
>
> - Session memory keeps the conversation, including tool calls, as an event log, and compacts it when it grows. It replaces the deprecated `ChatMemory` API, see [[Upgrading to 2.1#聊天记忆（Chat Memory）|Chat Memory]] and [[Session API|Session Memory]].
>
> - Tool call confirmation pauses the tool calling loop so that a person can approve a tool call before it runs. See [[Tool Call Confirmation]].
>
> - `OpenAiResponsesChatModel` supports the OpenAI Responses API, next to the Chat Completions API of `OpenAiChatModel`. See [[Responses API|OpenAI Responses API]].
>
> - `DecisionModel` is a new model API, described in the next section.

### 决策模型（Decision Models）

#### 新增：`DecisionModel` API（New: `DecisionModel` API）

新的 `DecisionModel` API 位于 `org.springframework.ai.decision`，它从一组已知结果（例如是或否、若干类别之一、或某个刻度上的级别）中做出选择，并报告每种结果的可能性。它沿用其他模型 API 的形态：输入 `DecisionPrompt`，输出 `DecisionResponse`，并由 `DecisionOptions` 调整调用。目前有三种实现：

- `OpenAiDecisionModel`：由 OpenAI Decisions API 提供支持，并由 OpenAI starter 在 `spring.ai.openai.decision` 下自动配置。参见 [[OpenAI Decision|OpenAI 决策模型]]；

- `OllamaDecisionModel`：通过 `spring-ai-systemone` 的 `SystemOneClient` 访问 Ollama 的 `/v1/systemone` 端点，并由 Ollama starter 在 `spring.ai.ollama.decision` 下自动配置；默认模型为 `d1-omni:600m`，可使用 `spring.ai.ollama.init.decision` 在启动时拉取决策模型。参见 [[Ollama Decision|Ollama 决策模型]]；

- `SystemOneDecisionModel`：专为 `/v1/systemone` 端点设计，使用 `spring-ai-systemone` 模块中该协议的 `SystemOneClient`，可用于 TypeSafe、Laya、llmman、Ollama 以及其他兼容的推理服务；由 `spring-ai-starter-model-systemone` starter 在 `spring.ai.systemone` 下自动配置。参见 [[System One|System One 决策模型]]。

> [!quote]- 英文原文
> A new `DecisionModel` API, in `org.springframework.ai.decision`, picks among a known set of outcomes, such as yes or no, one of several categories or a level on a scale, and reports how likely each outcome is. It follows the shape of the other model APIs: a `DecisionPrompt` goes in, a `DecisionResponse` comes out, and `DecisionOptions` tune the call. Three implementations are available:
>
> - `OpenAiDecisionModel`, backed by the OpenAI Decisions API and auto-configured by the OpenAI starter under `spring.ai.openai.decision`. See [[OpenAI Decision|OpenAI Decision Models]];
>
> - `OllamaDecisionModel`, backed by the Ollama `/v1/systemone` endpoint through the `SystemOneClient` of `spring-ai-systemone` and auto-configured by the Ollama starter under `spring.ai.ollama.decision`, with `d1-omni:600m` as the default model and `spring.ai.ollama.init.decision` to pull decision models at startup. See [[Ollama Decision|Ollama Decision Models]];
>
> - `SystemOneDecisionModel`, designed for the `/v1/systemone` endpoint, with the `SystemOneClient` of the protocol in the `spring-ai-systemone` module, and usable with TypeSafe, Laya, llmman, Ollama, and other compatible inference services, auto-configured by the `spring-ai-starter-model-systemone` starter under `spring.ai.systemone`. See [[System One|System One Decision Models]].

决策模型使用 `decision` 这一操作名进行观测，新的 `spring-ai-autoconfigure-model-decision-observation` 模块增加了 token 用量指标。参见[[Decision Models|决策模型]]。

> [!quote]- 英文原文
> Decision models are observed with the `decision` operation name, and the new `spring-ai-autoconfigure-model-decision-observation` module adds token usage metrics. See [[Decision Models]].

### 消息组成部分（Message Parts）

#### 新增：`AssistantMessage` 和 `UserMessage` 上有序的 `MessagePart` 内容（New: Ordered `MessagePart` Content on `AssistantMessage` and `UserMessage`）

`AssistantMessage` 和 `UserMessage` 现在以有序列表的形式保存其内容，列表元素是 `MessagePart` 条目（`TextPart`、`ReasoningPart`、`ToolCallPart`、`ToolResultPart`、`MediaPart`、`UnknownPart`），可通过 `getParts()` 获取。`getText()`、`getMedia()`、`getToolCalls()` 以及新增的 `getReasoning()` 都是这些组成部分之上的视图。参见[[Chat Models#消息部分（Message Parts）|消息组成部分]]。

> [!quote]- 英文原文
> `AssistantMessage` and `UserMessage` now hold their content as an ordered list of `MessagePart` entries (`TextPart`, `ReasoningPart`, `ToolCallPart`, `ToolResultPart`, `MediaPart`, `UnknownPart`), available through `getParts()`. `getText()`, `getMedia()`, `getToolCalls()` and the new `getReasoning()` are views over the parts. See [[Chat Models#消息部分（Message Parts）|Message Parts]].

##### 影响（Impact）

构造函数和现有的 builder 方法继续可用，并按照文本、工具调用、媒体的顺序生成组成部分，因此无需修改代码。

> [!quote]- 英文原文
> The constructors and the existing builder methods keep working and produce the parts in the order text, tool calls, media, so no code change is required.

- `getMedia()` 和 `getToolCalls()` 返回不可修改的列表；请通过 builder 添加媒体和工具调用，而不要修改返回的列表。

- 两种消息类型的 `equals()` 和 `hashCode()` 会比较各个组成部分，因此媒体现在也参与相等性判断；`Media` 新增了基于 id、MIME 类型和数据的值相等性（不包括名称，因为它默认是随机值）。

- 有组成部分但没有文本部分的消息，其文本为空字符串；只有没有任何组成部分的消息，`getText()` 才为 `null`。

- 在同时保存组成部分的 builder 上（例如 `mutate()` 返回的 builder），旧式 setter 会就地替换对应类型的组成部分，而不是向其中追加：`content(…)` 替换文本部分，`toolCalls(…)` 替换工具调用部分，`media(…)` 替换媒体部分，而在 `ToolResponseMessage` 上，`responses(…)` 替换工具结果部分。若要保留现有文本部分并在组成部分末尾追加一个新的，请改用 `part(TextPart.of(…))`。

> [!quote]- 英文原文
> - `getMedia()` and `getToolCalls()` return unmodifiable lists; add media and tool calls through the builder instead of mutating the returned list.
>
> - `equals()` and `hashCode()` of both message types compare the parts, so media now takes part in equality; `Media` gained value equality over id, MIME type and data (the name is excluded because it defaults to a random value).
>
> - A message with parts but no text part has an empty text; `getText()` is `null` only for a message without any part.
>
> - On a builder that also holds parts, for example one returned by `mutate()`, the legacy setters replace the parts of their type in place instead of adding to them: `content(…)` the text parts, `toolCalls(…)` the tool call parts, `media(…)` the media parts and, on `ToolResponseMessage`, `responses(…)` the tool result parts. To keep the existing text parts and append a new one at the end of the parts, use `part(TextPart.of(…))` instead.

##### 已弃用（Deprecated）

以下内容仍会写出或接受，保留一个发行版之后将被移除。

- `AbstractMessage` 所有子类中受保护的 `textContent` 字段仍保留，但应通过 `getText()` 访问。

- `AssistantMessage` 和 `UserMessage` 的受保护字段 `media` 仍保留，供读取它的子类使用。

- `ToolResponseMessage` 的受保护字段 `responses` 仍保留，供读取它的子类使用。

> [!quote]- 英文原文
> The following are still written or accepted for one release and will be removed afterwards.
>
> - The protected `textContent` field for all subclasses of AbstractMessage, is kept, but should be accessed via `getText()`
>
> - The protected `media` field of `AssistantMessage` and `UserMessage`, kept for subclasses that read it.
>
> - The protected `responses` field of `ToolResponseMessage`, kept for subclasses that read it.

#### 新增：组成部分的流式约定（New: Streaming Contract for Parts）

流式数据块会携带带索引的部分组成部分（`StreamingParts`）以及响应 id，`MessageAggregator` 由此重建完整的组成部分。只读取 `getText()` 的原始 `ChatModel.stream()` 订阅者看到的文本增量与之前完全相同。推理增量现在将其文本放在 `ReasoningPart` 中。

> [!quote]- 英文原文
> Streamed chunks carry indexed partial parts (`StreamingParts`) and the response id, and `MessageAggregator` rebuilds the complete parts from them. Raw `ChatModel.stream()` subscribers that only read `getText()` see the text deltas exactly as before. Reasoning deltas now carry their text in a `ReasoningPart`.

##### 影响（Impact）

流式数据块中的文本永远不会是 `null`，因此 `map(AssistantMessage::getText).collect(Collectors.joining())` 继续有效。其 API 以流式方式传输工具调用参数的聊天模型（Anthropic、OpenAI Chat Completions 和 Responses、Bedrock Converse、DeepSeek）会像之前一样，在完整调用到达一次之前，把每个参数增量作为携带部分 `ToolCallPart` 的数据块发出。部分 `ToolCallPart` 不是一次工具调用：`getToolCalls()` 和 `hasToolCalls()` 会跳过它，因此不会对它执行任何操作；`MessageAggregator` 也会跳过它，因此聊天记忆从不持久化它。`ChatClient` 会透传这些数据块，以便 UI 显示正在进行的调用；`.stream().content()` 不受影响，因为它们不携带文本。参见[[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|流式工具调用参数]]。

> [!quote]- 英文原文
> A streamed chunk never has a `null` text, so `map(AssistantMessage::getText).collect(Collectors.joining())` keeps working. The chat models whose API streams tool call arguments (Anthropic, OpenAI Chat Completions and Responses, Bedrock Converse, DeepSeek) emit each argument delta as a chunk holding a partial `ToolCallPart`, before the complete call arrives once, as before. A partial `ToolCallPart` is not a tool call: `getToolCalls()` and `hasToolCalls()` skip it, so nothing executes on it, and `MessageAggregator` skips it, so chat memory never persists it. `ChatClient` passes these chunks through so that a UI can show the call in progress; `.stream().content()` is unaffected, as they carry no text. See [[The Tool Calling Loop#流式工具调用参数（Streaming Tool Call Arguments）|Streaming Tool Call Arguments]].

在 2.1.0-M1 和 2.1.0-RC1 中，`MessageAggregator` 会把部分 `ToolCallPart` 的参数追加到其调用上。现在它会跳过这些参数，因此，如果自定义聊天模型仅以部分 `ToolCallPart` 的形式流式发送一次工具调用，聚合后得到的消息将不包含该工具调用。这样的聊天模型还必须像内置聊天模型那样，在与增量相同的索引处发出完整的 `ToolCallPart`。

> [!quote]- 英文原文
> In 2.1.0-M1 and 2.1.0-RC1, `MessageAggregator` appended the arguments of partial ``ToolCallPart`s to their call. It now skips them, so a custom chat model that streams a tool call only as partial `ToolCallPart`s aggregates to a message without that tool call. Such a chat model must also emit the complete `ToolCallPart``, at the same index as its deltas, as the built-in chat models do.

### Anthropic（Anthropic）

#### 变更：Anthropic Java SDK 3.x（Changed: Anthropic Java SDK 3.x）

Anthropic 模块现在使用 Java SDK `3.8.0` 和 API 版本 `2026-10-21`。请从模型默认值和请求选项中移除 `temperature`、`topP` 和 `topK`，包括显式设置的默认值。请移除 `spring.ai.anthropic.chat.temperature`、`spring.ai.anthropic.chat.top-p` 和 `spring.ai.anthropic.chat.top-k`，包括它们遗留的 `.options` 别名。保留的 Java 方法和 Boot 属性自 `2.1.0` 起已弃用；遗留别名自 `2.0.0` 起就已弃用。模型默认值和请求选项中的采样值会被丢弃，并记录一条 `WARN` 消息。

> [!quote]- 英文原文
> The Anthropic module now uses Java SDK `3.8.0` and API version `2026-10-21`. Remove `temperature`, `topP` and `topK` from model defaults and request options, including explicit default values. Remove `spring.ai.anthropic.chat.temperature`, `spring.ai.anthropic.chat.top-p` and `spring.ai.anthropic.chat.top-k`, including their legacy `.options` aliases. The retained Java methods and Boot properties are deprecated since `2.1.0`; the legacy aliases remain deprecated since `2.0.0`. Sampling values in model defaults and request options are discarded and a `WARN` message is logged.

API 密钥现在使用 `Authorization: Bearer`，而不是 `X-Api-Key`。请更新依赖旧请求头的代理、拦截器和请求头允许列表。详情参见 [[Anthropic Module to the Official SDK#Anthropic Java SDK 3.x（Anthropic Java SDK 3.x）|Anthropic Java SDK 3.x 迁移]]。

> [!quote]- 英文原文
> API keys now use `Authorization: Bearer` instead of `X-Api-Key`. Update proxies, interceptors and header allowlists that depend on the previous header. See [[Anthropic Module to the Official SDK#Anthropic Java SDK 3.x（Anthropic Java SDK 3.x）|Anthropic Java SDK 3.x migration]] for details.

#### 变更：思考内容作为单个 `Generation` 的 `ReasoningPart` 返回（Changed: Thinking Is Returned as `ReasoningPart`s of a Single Generation）

`AnthropicChatModel` 会把响应的每个内容块按块顺序映射为一个 `MessagePart`：thinking 和 redacted thinking 变为 `ReasoningPart`，其 payload 携带签名或经过遮蔽的块数据；Spring AI 尚未建模的块（服务端工具调用、服务端工具结果、容器上传）变为 `UnknownPart`，而不是被丢弃。助手消息会按组成部分的顺序回放给 Anthropic，因此带签名的思考块仍位于它所支撑的工具调用之前；服务端工具块则按其到达时的 JSON 形式回传；由其他提供方产生的推理内容和 `UnknownPart` 不会被回放。参见[[Anthropic Chat#响应结构（Response Structure）|响应结构]]。

> [!quote]- 英文原文
> `AnthropicChatModel` maps every content block of a response to one `MessagePart`, in block order: thinking and redacted thinking become a `ReasoningPart` whose payload carries the signature or the redacted block data, and blocks Spring AI does not model yet (server tool use, server tool results, container upload) become an `UnknownPart` instead of being dropped. An assistant message is replayed to Anthropic in part order, so the signed thinking block stays in front of the tool call it justified, and server tool blocks go back as the JSON they arrived as; reasoning and `UnknownPart`s produced by another provider are not replayed. See [[Anthropic Chat#响应结构（Response Structure）|Response Structure]].

##### 影响（Impact）

- 非流式响应只有一个 `Generation`；单独的 thinking 和 redacted thinking generation 已不复存在。请从 `getResult().getOutput().getReasoning()` 读取推理内容。

- 包级私有的 `AnthropicChatModel.AnthropicAssistantMessage` 已移除，`anthropicThinkingContents` 元数据条目也一并移除。从旧版本写入的聊天记忆中恢复的消息在回放时会丢失其思考块。

- 非流式响应上不再设置 `signature` 和 `data` 元数据键。

- 被遮蔽的 thinking `ReasoningPart` 没有文本；其 payload kind 为 `AnthropicChatModel.PAYLOAD_REDACTED_THINKING`。

> [!quote]- 英文原文
> - A non-streaming response has a single `Generation`; the separate thinking and redacted thinking generations are gone. Read the reasoning from `getResult().getOutput().getReasoning()`.
>
> - The package-private `AnthropicChatModel.AnthropicAssistantMessage` is removed, together with the `anthropicThinkingContents` metadata entry. Messages restored from a chat memory written by an earlier version lose their thinking blocks on replay.
>
> - The `signature` and `data` metadata keys are no longer set on the non-streaming response.
>
> - A redacted thinking `ReasoningPart` has no text; its payload kind is `AnthropicChatModel.PAYLOAD_REDACTED_THINKING`.

##### 已弃用（Deprecated）

流式数据块在一个发行版内仍会携带 `thinking`（`AnthropicChatModel.THINKING_METADATA_KEY`）、`thinkingText`（`AnthropicChatModel.THINKING_TEXT_METADATA_KEY`）、`signature` 和 `data` 元数据键；请改为读取数据块的组成部分。

> [!quote]- 英文原文
> The streamed chunks still carry the `thinking` (`AnthropicChatModel.THINKING_METADATA_KEY`), `thinkingText` (`AnthropicChatModel.THINKING_TEXT_METADATA_KEY`), `signature` and `data` metadata keys for one release; read the chunk’s parts instead.

### Google GenAI（Google GenAI）

#### 变更：每个候选一个 `Generation`，并带有有序的消息组成部分（Changed: One `Generation` per Candidate, with Ordered Message Parts）

`GoogleGenAiChatModel` 现在为每个响应候选返回一个 `Generation`，其消息按顺序保存 Gemini 的各组成部分：思考为 `ReasoningPart`，文本为 `TextPart`，函数调用为 `ToolCallPart`，内联数据为 `MediaPart`，而服务端工具调用与响应、可执行代码、代码执行结果和文件数据为 `UnknownPart`。每个思考签名都是携带它的那个组成部分的 `OpaquePayload`，并在同一个组成部分上回放。参见[[Google GenAI Chat#消息部分（Message Parts）|消息组成部分]]。

> [!quote]- 英文原文
> `GoogleGenAiChatModel` now returns one `Generation` per response candidate, whose message holds the Gemini parts in order: thoughts as `ReasoningPart`, text as `TextPart`, function calls as `ToolCallPart`, inline data as `MediaPart`, and server-side tool calls and responses, executable code, code execution results and file data as `UnknownPart`. Each thought signature is the `OpaquePayload` of the part that carried it, and is replayed on that same part. See [[Google GenAI Chat#消息部分（Message Parts）|Message Parts]].

##### 影响（Impact）

- 启用 `includeThoughts` 后，思考内容不再是以 `isThought` 元数据键标记的独立 generation，函数调用候选也不再被拆分为思考、工具调用和回答三个 generation。`getResult()` 是整个候选，因此 `ChatClient…content()` 返回的是回答，而不是第一个思考。请使用 `AssistantMessage.getReasoning()` 读取思考内容。

- 同一候选内位于函数调用之前的文本属于消息文本的一部分。

- 消息回放时，服务端工具组成部分、可执行代码和代码执行结果会回传给 Gemini，而不是被丢弃。

- 流式数据块携带响应 id 和带索引的部分组成部分，具体见上文的流式约定。

> [!quote]- 英文原文
> - With `includeThoughts` enabled, thoughts are no longer separate generations flagged with the `isThought` metadata key, and a function call candidate is no longer split into a thought, a tool call and an answer generation. `getResult()` is the whole candidate, so `ChatClient…content()` returns the answer instead of the first thought. Read the thoughts with `AssistantMessage.getReasoning()`.
>
> - Text that precedes a function call in the same candidate is part of the message text.
>
> - Server-side tool parts, executable code and code execution results are sent back to Gemini when the message is replayed, instead of being dropped.
>
> - Streamed chunks carry the response id and indexed partial parts, as described in the streaming contract above.

##### 迁移（Migration）

替换遍历 `getResults()` 并按 `isThought` 元数据键过滤的代码：

> [!quote]- 英文原文
> Replace code that iterates over `getResults()` and filters on the `isThought` metadata key:

```java
// Before
List<String> thoughts = response.getResults().stream()
    .filter(g -> Boolean.TRUE.equals(g.getOutput().getMetadata().get("isThought")))
    .map(g -> g.getOutput().getText())
    .toList();

// After
List<String> thoughts = response.getResult().getOutput().getReasoning().stream()
    .map(ReasoningPart::text)
    .toList();
```

##### 已移除（Removed）

- `GoogleGenAiChatModel.THOUGHT_METADATA_KEY` 及其所指的 `isThought` 元数据键在 2.0.x 系列中加入，现已移除。仍然携带该键的助手消息（例如从 2.0.x 写入的聊天记忆中恢复的消息）不再作为思考回放给 Gemini：其文本会作为纯文本发送，Gemini 可以接受。

> [!quote]- 英文原文
> - `GoogleGenAiChatModel.THOUGHT_METADATA_KEY` and the `isThought` metadata key it named, which were added on the 2.0.x line, are gone. An assistant message that still carries the key, for example one restored from a chat memory written by 2.0.x, is no longer replayed to Gemini as a thought: its text is sent as plain text, which Gemini accepts.

##### 已弃用（Deprecated）

- `thoughtSignatures` 消息元数据列表仍会写出，并用于为组成部分不携带签名的消息回放签名，但各组成部分的 payload 才是唯一可信来源。

> [!quote]- 英文原文
> - The `thoughtSignatures` message metadata list is still written, and is used to replay the signatures of messages whose parts carry none, but the part payloads are the source of truth.

### OpenAI Chat Completions（OpenAI Chat Completions）

#### 变更：`OpenAiChatModel` 从消息组成部分构建消息（Changed: `OpenAiChatModel` Builds Its Messages from Message Parts）

`OpenAiChatModel` 会把 Chat Completions 响应的每个 choice 映射为有序的消息组成部分：OpenAI 兼容服务器的 `reasoning_content`（或 `reasoning`）字段变为 `ReasoningPart`，content 变为 `TextPart`，每个函数工具调用变为 `ToolCallPart`，音频输出变为 `MediaPart`。服务器在工具调用上返回的额外字段（例如 `extra_content` 中的 Gemini 思考签名）是该 `ToolCallPart` 的 `OpaquePayload`（provider 为 `OpenAiChatModel.CHAT_COMPLETIONS_PROVIDER`，kind 为 `OpenAiChatModel.PAYLOAD_TOOL_CALL_ADDITIONAL_PROPERTIES`）。助手消息根据其组成部分回放，用户消息的组成部分按顺序发送，因此文本和媒体可以交错。参见[[OpenAI Chat#消息部分（Message Parts）|消息组成部分]]。

> [!quote]- 英文原文
> `OpenAiChatModel` maps each choice of a Chat Completions response to ordered message parts: the `reasoning_content` (or `reasoning`) field of OpenAI-compatible servers becomes a `ReasoningPart`, the content a `TextPart`, each function tool call a `ToolCallPart`, and the audio output a `MediaPart`. The extra fields a server returns on a tool call, such as the Gemini thought signature in `extra_content`, are the `OpaquePayload` of that `ToolCallPart` (provider `OpenAiChatModel.CHAT_COMPLETIONS_PROVIDER`, kind `OpenAiChatModel.PAYLOAD_TOOL_CALL_ADDITIONAL_PROPERTIES`). An assistant message is replayed from its parts, and user message parts are sent in their order, so text and media can interleave. See [[OpenAI Chat#消息部分（Message Parts）|Message Parts]].

##### 影响（Impact）

- 仅包含工具调用的 choice 不再包含空的 `TextPart`；`getText()` 仍返回空字符串。

- 没有 payload 的推理组成部分会作为 `reasoning_content` 回放，包括由其他聊天模型产生的推理内容，例如 `OpenAiResponsesChatModel` 为没有加密内容的 reasoning 项返回的推理文本（例如来自 Responses 兼容服务器后面的 `gpt-oss`）。由其他提供方签名的推理不会被回放，已经带有此类内容的任何消息中的推理也不会被回放。如果服务器拒绝 `reasoning_content`，请将 `replayReasoningContent` 设为 `false`。

- 流式数据块携带带索引的部分推理和文本组成部分，具体见上文的流式约定。

- 服务器在一轮的工具调用增量同时或之后流式发送的文本，不再被截断为第一个片段。

> [!quote]- 英文原文
> - A tool-call-only choice no longer holds an empty `TextPart`; `getText()` still returns an empty string.
>
> - Reasoning parts without a payload are replayed as `reasoning_content`, including those produced by another chat model, such as the reasoning text `OpenAiResponsesChatModel` returns for a reasoning item without encrypted content (for example from `gpt-oss` behind a Responses-compatible server). Reasoning signed by another provider is not replayed, and neither is any reasoning of a message that holds some. Set `replayReasoningContent` to `false` for a server that rejects `reasoning_content`.
>
> - Streamed chunks carry indexed partial reasoning and text parts, as described in the streaming contract above.
>
> - Text a server streams alongside or after the tool call deltas of a turn is no longer cut to its first fragment.

##### 已弃用（Deprecated）

以下消息元数据键在一个发行版内仍会写出，并当组成部分不携带该值时在回放时被读取；请改为读取组成部分。

- `reasoningContent`：请使用 `AssistantMessage.getReasoning()`。在流式数据块上，它保存的是到目前为止累积的推理，而不是增量。

- `openai.tool_calls.additional_properties`：请使用 `ToolCallPart` 的 payload。

> [!quote]- 英文原文
> The following message metadata keys are still written, and read on replay when the parts do not carry the value, for one release; read the parts instead.
>
> - `reasoningContent`: use `AssistantMessage.getReasoning()`. On a streamed chunk it holds the reasoning accumulated so far, not the delta.
>
> - `openai.tool_calls.additional_properties`: use the payload of the `ToolCallPart`.

#### 变更：保留 API 未定义的结束原因（Changed: A Finish Reason That the API Does Not Define Is Kept）

OpenAI 兼容的提供方可能发送 OpenAI API 未定义的结束原因，例如 `eos`。`OpenAiChatModel` 过去会为它报告 `null`。`ChatGenerationMetadata.getFinishReason()` 现在会按发送时的值原样返回。API 定义的结束原因仍像之前一样按名称报告，例如 `STOP`。

> [!quote]- 英文原文
> An OpenAI-compatible provider may send a finish reason that the OpenAI API does not define, such as `eos`. `OpenAiChatModel` used to report `null` for it. `ChatGenerationMetadata.getFinishReason()` now returns the value as it was sent. The finish reasons that the API defines are reported by their name, such as `STOP`, as before.

### DeepSeek（DeepSeek）

#### 变更：`DeepSeekChatModel` 从消息组成部分构建消息（Changed: `DeepSeekChatModel` Builds Its Messages from Message Parts）

`DeepSeekChatModel` 将每个 choice 映射为有序的消息组成部分：`reasoning_content` 变为 `ReasoningPart`，content 变为 `TextPart`，每个工具调用变为 `ToolCallPart`。助手消息根据其组成部分回放，而聊天前缀补全标志是新的 `DeepSeekChatModel.PREFIX_METADATA_KEY`（`deepseek.prefix`）元数据条目，因此普通的 `AssistantMessage` 可以同时携带两者。参见[[DeepSeek#消息部件（Message Parts）|消息组成部分]]。

> [!quote]- 英文原文
> `DeepSeekChatModel` maps each choice to ordered message parts: the `reasoning_content` becomes a `ReasoningPart`, the content a `TextPart` and each tool call a `ToolCallPart`. An assistant message is replayed from its parts, and the chat prefix completion flag is the new `DeepSeekChatModel.PREFIX_METADATA_KEY` (`deepseek.prefix`) metadata entry, so a plain `AssistantMessage` can carry both. See [[DeepSeek#消息部件（Message Parts）|Message Parts]].

##### 影响（Impact）

- 仅包含工具调用的 choice 不再包含空的 `TextPart`；`getText()` 返回空字符串。

- 没有任何内容的 choice 其文本为空字符串，而不是 `null`。

- 流式响应现在会保留推理：聚合后的消息包含 `ReasoningPart`，并以 `reasoning_content` 回放；对于携带工具的请求，DeepSeek 文档要求在思考模式下为每条助手消息都提供该字段。

- 较早的助手消息（包括流式产生的消息）的推理内容也会在无工具的请求中作为 `reasoning_content` 发送，尽管 API 会忽略它。

- 与工具调用在同一个流式数据块中发送的推理（DeepSeek 通常会在工具调用之前流式发送它）不再被截断为最后一个片段。

- 前缀标志仅在提示词的最后一条消息上生效。

> [!quote]- 英文原文
> - A tool-call-only choice no longer holds an empty `TextPart`; `getText()` returns an empty string.
>
> - A choice without any content has an empty text instead of a `null` one.
>
> - Streamed responses now keep the reasoning: the aggregated message holds the `ReasoningPart`, and it is replayed as `reasoning_content`, which the DeepSeek documentation requires in thinking mode for every assistant message of a request that carries tools.
>
> - The reasoning of earlier assistant messages, including streamed ones, is sent as `reasoning_content` in requests without tools too, where the API ignores it.
>
> - Reasoning sent in the same streamed chunks as a tool call, which DeepSeek normally streams before the tool call, is no longer cut to its last fragment.
>
> - The prefix flag is only honored on the last message of a prompt.

##### 已弃用（Deprecated）

`DeepSeekAssistantMessage` 已弃用，未来将移除。`DeepSeekChatModel` 仍会返回它，因此现有的类型转换继续有效；其访问器是普通 `AssistantMessage` 状态之上的视图：

- `getReasoningContent()` 拼接 `ReasoningPart` 的文本，builder 的 `reasoningContent(…)` 会替换它们；请改用 `AssistantMessage.getReasoning()`。`setReasoningContent(…)` 无法更改不可变的组成部分：它会覆盖 `getReasoningContent()` 返回的内容以及回放的内容，而 `copy()` 或 `mutate()` 会把该覆盖值变成新消息的推理组成部分。

- `getPrefix()`、`setPrefix(…)` 以及 builder 的 `prefix(…)` 读写 `DeepSeekChatModel.PREFIX_METADATA_KEY` 元数据条目；请改为设置该条目。

> [!quote]- 英文原文
> `DeepSeekAssistantMessage` is deprecated for removal. `DeepSeekChatModel` still returns it, so existing casts keep working, and its accessors are views over the plain `AssistantMessage` state:
>
> - `getReasoningContent()` joins the text of the ``ReasoningPart`s, and the builder’s `reasoningContent(…)`` replaces them; use `AssistantMessage.getReasoning()` instead. `setReasoningContent(…)` cannot change the immutable parts: it overrides what `getReasoningContent()` returns and what is replayed, and `copy()` or `mutate()` turn the override into the reasoning part of the new message.
>
> - `getPrefix()`, `setPrefix(…)` and the builder’s `prefix(…)` read and write the `DeepSeekChatModel.PREFIX_METADATA_KEY` metadata entry; set that entry instead.

##### 已移除（Removed）

自 2.0.0 起弃用的 `DeepSeekAssistantMessage.prefixAssistantMessage(…)` 工厂方法已移除。

> [!quote]- 英文原文
> The `DeepSeekAssistantMessage.prefixAssistantMessage(…)` factory methods, deprecated since 2.0.0, are removed.

##### 迁移（Migration）

````java
// Before
String reasoning = ((DeepSeekAssistantMessage) response.getResult().getOutput()).getReasoningContent();
Message prefix = DeepSeekAssistantMessage.builder().content("```python\n").prefix(true).build();

// After
List<ReasoningPart> reasoning = response.getResult().getOutput().getReasoning();
Message prefix = AssistantMessage.builder()
	.content("```python\n")
	.properties(Map.of(DeepSeekChatModel.PREFIX_METADATA_KEY, true))
	.build();
````

请将前缀消息的推理内容作为 `ReasoningPart` 添加，例如使用 `AssistantMessage.builder().part(ReasoningPart.of(…))`。

> [!quote]- 英文原文
> Add the reasoning content of a prefix message as a `ReasoningPart`, for example with `AssistantMessage.builder().part(ReasoningPart.of(…))`.

#### 变更：`DeepSeekChatModel` 通过 `DeepSeekApi.chatCompletionStreamRaw` 进行流式传输（Changed: `DeepSeekChatModel` Streams Through `DeepSeekApi.chatCompletionStreamRaw`）

`DeepSeekChatModel` 现在通过新的 `DeepSeekApi.chatCompletionStreamRaw` 进行流式传输，该方法按服务器发送的原样返回数据块，以便流式传输工具调用参数增量。`DeepSeekApi.chatCompletionStream` 仍会合并工具调用的数据块，但 `DeepSeekChatModel` 已不再使用它。

> [!quote]- 英文原文
> `DeepSeekChatModel` streams through the new `DeepSeekApi.chatCompletionStreamRaw`, which returns the chunks as the server sends them, so that it can stream the tool call argument deltas. `DeepSeekApi.chatCompletionStream` still merges the chunks of a tool call, and is no longer used by `DeepSeekChatModel`.

##### 影响（Impact）

重写了 `chatCompletionStream` 的 `DeepSeekApi` 子类不再被 `DeepSeekChatModel` 调用。只对 `chatCompletionStream` 打桩的测试 mock 会让 `chatCompletionStreamRaw` 返回 `null`，随后流式调用会因 `NullPointerException` 而失败。

> [!quote]- 英文原文
> A `DeepSeekApi` subclass that overrides `chatCompletionStream` is no longer called by `DeepSeekChatModel`. A test mock that only stubs `chatCompletionStream` returns `null` from `chatCompletionStreamRaw`, and streaming then fails with a `NullPointerException`.

##### 迁移（Migration）

请改为重写或打桩 `chatCompletionStreamRaw`，而不是 `chatCompletionStream`。

> [!quote]- 英文原文
> Override or stub `chatCompletionStreamRaw` instead of `chatCompletionStream`.

### OpenAI 服务连接（OpenAI Service Connections）

#### 新增：`OpenAiConnectionDetails`（New: `OpenAiConnectionDetails`）

OpenAI 自动配置现在通过 Spring Boot 的 `ConnectionDetails` bean（即 `OpenAiConnectionDetails`）解析基础 URL 和 API 密钥。默认情况下，该 bean 由 `spring.ai.openai.base-url` 和 `spring.ai.openai.api-key` 属性提供支持，因此现有配置继续有效。声明你自己的 `OpenAiConnectionDetails` bean 会取代这两个属性，而模型级覆盖项（例如 `spring.ai.openai.chat.base-url` 和 `spring.ai.openai.chat.api-key`）仍具有优先权。这就是将 OpenAI 模型指向运行在容器中的 OpenAI 兼容服务器的接入口，例如通过 Testcontainers 或 Docker Compose。参见[[OpenAI Chat#连接详情（Connection Details）|连接详情]]。

> [!quote]- 英文原文
> The OpenAI auto-configurations now resolve the base URL and API key through a Spring Boot `ConnectionDetails` bean, `OpenAiConnectionDetails`. By default the bean is backed by the `spring.ai.openai.base-url` and `spring.ai.openai.api-key` properties, so existing configuration keeps working. Declaring your own `OpenAiConnectionDetails` bean supersedes those two properties, while the model-level overrides such as `spring.ai.openai.chat.base-url` and `spring.ai.openai.chat.api-key` still take precedence. This is the hook for pointing the OpenAI models at an OpenAI-compatible server running in a container, for example via Testcontainers or Docker Compose. See [[OpenAI Chat#连接详情（Connection Details）|Connection Details]].

### Bedrock Converse（Bedrock Converse）

#### 变更：一个响应是单个 `Generation`，包含有序的 `MessagePart`（Changed: A Response Is a Single Generation of Ordered `MessagePart`s）

`BedrockProxyChatModel` 按块顺序把响应的每个内容块映射为一个 `MessagePart`：文本变为 `TextPart`，工具使用变为 `ToolCallPart`，带签名或被遮蔽的推理变为 `ReasoningPart`，其 payload 携带签名或 Base64 编码的遮蔽内容。助手消息会按组成部分顺序回放给 Bedrock，`UserMessage` 的组成部分也按顺序发送，因此文本和媒体可以交错。流式响应现在会携带此前被丢弃的推理，因此使用扩展思考的流式工具调用循环也会回放其推理。参见[[Converse (Chat)#推理（Reasoning）|推理]]。

> [!quote]- 英文原文
> `BedrockProxyChatModel` maps every content block of a response to one `MessagePart`, in block order: text becomes a `TextPart`, tool use a `ToolCallPart`, and signed or redacted reasoning a `ReasoningPart` whose payload carries the signature or the Base64 encoded redacted content. An assistant message is replayed to Bedrock in part order, and the parts of a `UserMessage` are sent in their order, so text and media can interleave. Streamed responses now carry the reasoning they previously dropped, so a streaming tool loop with extended thinking replays its reasoning too. See [[Converse (Chat)#推理（Reasoning）|Reasoning]].

##### 影响（Impact）

- 非流式响应只有一个 `Generation`。包含多个文本块、或同时包含文本和工具使用的响应，过去会为每个文本块生成一个 generation，再为工具调用生成一个。请从 `getResult().getOutput().getText()` 读取拼接后的文本，从 `getResult().getOutput().getToolCalls()` 读取工具调用。

- 包级私有的 `BedrockAssistantMessage` 和 `BedrockReasoningContent` 已移除。请从 `getResult().getOutput().getReasoning()` 读取推理内容。

- 不带签名返回的推理（例如 OpenAI gpt-oss 模型返回的推理）仅当其 `ReasoningPart` 的 `provider` 属性（`MessagePart.PROVIDER_ATTRIBUTE`）设为 `bedrock` 时才会回放，因此当对话历史在不带组成部分属性的情况下保存或重建时，这些推理会丢失；由其他提供方产生的无签名推理不会被回放。

- 流式文本增量现在将文本放在带索引的部分 `TextPart` 中；每个数据块上的 `getText()` 仍返回与之前相同的增量。

- 流现在会为推理增量、推理签名和遮蔽推理发出额外的数据块。这些数据块的 `getText()` 为空且不携带工具调用，因此统计数据块数量或把每个数据块都当作回答文本的代码会看到它们。

> [!quote]- 英文原文
> - A non-streaming response has a single `Generation`. A response with several text blocks, or with text and tool use, used to produce one generation per text block plus one for the tool calls; read the joined text from `getResult().getOutput().getText()` and the tool calls from `getResult().getOutput().getToolCalls()`.
>
> - The package-private `BedrockAssistantMessage` and `BedrockReasoningContent` are removed. Read the reasoning from `getResult().getOutput().getReasoning()`.
>
> - Reasoning returned without a signature, for example by the OpenAI gpt-oss models, is replayed only when its `ReasoningPart` carries the `provider` attribute (`MessagePart.PROVIDER_ATTRIBUTE`) set to `bedrock`, so it is lost when the conversation history is stored or rebuilt without part attributes; unsigned reasoning produced by another provider is not replayed.
>
> - Streamed text deltas now carry their text in an indexed partial `TextPart`; `getText()` on each chunk returns the same delta as before.
>
> - Streams now emit additional chunks for reasoning deltas, the reasoning signature and redacted reasoning. They have an empty `getText()` and carry no tool calls, so code that counts chunks or treats every chunk as answer text sees them.

#### `BedrockChatOptions.requestParameters` 的类型放宽为 `Map<String, Object>`（`BedrockChatOptions.requestParameters` widened to `Map<String, Object>`）

`BedrockChatOptions.requestParameters`（及其 Spring Boot 属性映射 `BedrockConverseProxyChatProperties.requestParameters`）已从 `Map<String, String>` 放宽为 `Map<String, Object>`。这样可以使用嵌套的 map 和 list 作为值，对于结构化的提供商特定字段是必需的，例如通过 Bedrock Converse 的 `additionalModelRequestFields` 传递的 Anthropic `output_config`。

> [!quote]- 英文原文
> `BedrockChatOptions.requestParameters` (and its Spring Boot property mirror `BedrockConverseProxyChatProperties.requestParameters`) has been widened from `Map<String, String>` to `Map<String, Object>`. This allows nested maps and lists as values, which is required for structured provider-specific fields such as Anthropic’s `output_config` passed through Bedrock Converse’s `additionalModelRequestFields`.

##### 影响（Impact）

对于持有显式类型 `Map<String, String>` 变量并从该 API 赋值或读取的调用方，这是源码级别的破坏性变更。内联 map 字面量以及已经使用 `Map<String, Object>`（或 `var`）的调用方不受影响。

> [!quote]- 英文原文
> This is a source-level breaking change for callers that hold an explicitly typed `Map<String, String>` variable assigned to or read from this API. Inline map literals and callers already using `Map<String, Object>` (or `var`) are unaffected.

##### 迁移（Migration）

将所有显式类型为 `Map<String, String>` 的变量改为 `Map<String, Object>`：

> [!quote]- 英文原文
> Change any explicitly typed `Map<String, String>` variable to `Map<String, Object>`:

```java
// Before
Map<String, String> params = Map.of("anthropic_version", "bedrock-2023-05-31");
BedrockChatOptions options = BedrockChatOptions.builder()
    .requestParameters(params)
    .build();

// After
Map<String, Object> params = Map.of("anthropic_version", "bedrock-2023-05-31");
BedrockChatOptions options = BedrockChatOptions.builder()
    .requestParameters(params)
    .build();
```

现在支持嵌套值：

> [!quote]- 英文原文
> Nested values are now supported:

```java
BedrockChatOptions options = BedrockChatOptions.builder()
    .requestParameters(Map.of("output_config", Map.of("effort", "low")))
    .build();
```

```yaml
spring:
  ai:
    bedrock:
      converse:
        chat:
          request-parameters:
            output_config:
              effort: low
            anthropic_version: bedrock-2023-05-31
```

> [!note] 说明
> Map 键按字面绑定——请使用确切的提供商字段名（例如 `output_config`，而不是 `output-config`）。

> [!quote]- 英文原文
> Map keys bind literally — use the exact provider field name (e.g. `output_config`, not `output-config`).

### Mistral AI（Mistral AI）

#### 变更：`MistralAiChatModel` 从消息组成部分构建消息（Changed: `MistralAiChatModel` Builds Its Messages from Message Parts）

`MistralAiChatModel` 按数据块顺序把响应的每个内容数据块映射为一个 `MessagePart`：thinking 变为 `ReasoningPart`，文本变为 `TextPart`，引用项或图像数据块变为 `UnknownPart`；工具调用随后作为 `ToolCallPart` 排列。携带 Mistral 推理或其他 Mistral 数据块的助手消息会按组成部分顺序作为内容数据块回放，因此推理模型能拿回它的思考内容，这也是 Mistral 推荐的做法。带媒体的 `UserMessage` 的组成部分按顺序发送，因此文本和图像可以交错。参见[[Mistral AI Chat#推理内容（Reasoning Content）|推理内容]]。

> [!quote]- 英文原文
> `MistralAiChatModel` maps every content chunk of a response to one `MessagePart`, in chunk order: thinking becomes a `ReasoningPart`, text a `TextPart`, and a citation reference or an image chunk an `UnknownPart`; the tool calls follow as ``ToolCallPart`s. An assistant message that carries Mistral reasoning or other Mistral chunks is replayed as content chunks in part order, so a reasoning model gets its thinking back, as Mistral recommends. The parts of a `UserMessage`` with media are sent in their order, so text and images can interleave. See [[Mistral AI Chat#推理内容（Reasoning Content）|Reasoning Content]].

##### 影响（Impact）

- `getText()` 拼接响应的文本数据块时不使用分隔符；过去会用平台的行分隔符拼接，从而在引用项处把文本拆开。

- 流式数据块现在始终在其 `ChatResponseMetadata` 中携带响应 id 和模型；没有用量的数据块报告空用量。

- 仅当推理的 `ReasoningPart` 携带的 `provider` 属性（`MessagePart.PROVIDER_ATTRIBUTE`）设为 `mistral_ai` 时，该推理才会回放，因此当对话历史在不带组成部分属性的情况下保存或重建时会丢失。

- 没有推理组成部分的助手消息（例如由较早版本构建的消息）会把 `thinking_content` 元数据键下的思考作为 thinking 数据块回放；较早版本从不回传思考内容。

- 带媒体的 `UserMessage` 在没有文本时不再发送空的文本数据块。

- `MistralAiApi.ChatCompletionMessage.ThinkChunk` 新增了 `signature` 组件；使用 record 模式解构它的代码必须添加该组件。

> [!quote]- 英文原文
> - `getText()` joins the text chunks of a response without a separator; it used to join them with the platform line separator, which split the text around a citation.
>
> - Streamed chunks now always carry the response id and model in their `ChatResponseMetadata`; chunks without usage report an empty usage.
>
> - Reasoning is replayed only when its `ReasoningPart` carries the `provider` attribute (`MessagePart.PROVIDER_ATTRIBUTE`) set to `mistral_ai`, so it is lost when the conversation history is stored or rebuilt without part attributes.
>
> - An assistant message without reasoning parts, such as one built by an earlier version, has the thinking under the `thinking_content` metadata key replayed as a thinking chunk; earlier versions never sent the thinking back.
>
> - A `UserMessage` with media no longer sends an empty text chunk when it has no text.
>
> - `MistralAiApi.ChatCompletionMessage.ThinkChunk` gains a `signature` component; code that deconstructs it with a record pattern must add the component.

##### 已弃用（Deprecated）

- `MistralAiChatModel.THINKING_CONTENT_METADATA`：请从 `getResult().getOutput().getReasoning()` 读取推理。该元数据条目仍会写出，并且仅在回放没有推理组成部分的助手消息时读取。

> [!quote]- 英文原文
> - `MistralAiChatModel.THINKING_CONTENT_METADATA`: read the reasoning from `getResult().getOutput().getReasoning()`. The metadata entry is still written, and read on replay only from an assistant message without reasoning parts.

### Ollama（Ollama）

#### 变更：`OllamaChatModel` 从消息组成部分构建消息（Changed: `OllamaChatModel` Builds Its Messages from Message Parts）

`OllamaChatModel` 把响应消息映射为有序的消息组成部分：thinking 变为 `ReasoningPart`，content 变为 `TextPart`，每个工具调用变为 `ToolCallPart`，顺序即如此。带推理组成部分的助手消息会连同其思考一起回传给 Ollama，因此思考模型能看到它先前的推理，例如在工具调用循环的各个轮次之间。较早版本不会回传思考内容。参见[[Ollama Chat#思考模式（推理）（Thinking Mode (Reasoning)）|思考模式（推理）]]。

> [!quote]- 英文原文
> `OllamaChatModel` maps the response message to ordered message parts: the thinking becomes a `ReasoningPart`, the content a `TextPart`, and each tool call a `ToolCallPart`, in this order. An assistant message with reasoning parts is sent back to Ollama with its thinking, so a thinking model sees its earlier reasoning, for example across the rounds of a tool calling loop. Earlier versions did not send the thinking back. See [[Ollama Chat#思考模式（推理）（Thinking Mode (Reasoning)）|Thinking Mode (Reasoning)]].

##### 影响（Impact）

- 请使用 `getResult().getOutput().getReasoning()` 读取思考内容。

- 空的 thinking 或 content 不会产生组成部分，因此带工具调用的响应不会在其前面带有空文本部分。没有任何组成部分的消息（例如流的最后一个数据块）仍然具有空文本。

- 在流中，thinking 和 content 增量是带流索引的部分组成部分，`MessageAggregator` 会把它们拼接成完整的组成部分。Ollama 完整流式发送的工具调用则是完整的组成部分。

- Ollama 只有一个 thinking 字段，因此多个推理组成部分会用换行符拼接后回传。带 payload 的推理组成部分（例如由其他提供方签名或加密的推理）不会发送给 Ollama。

> [!quote]- 英文原文
> - Read the thinking with `getResult().getOutput().getReasoning()`.
>
> - An empty thinking or content produces no part, so a response with tool calls has no empty text part before them. A message without any part, such as the final chunk of a stream, still has an empty text.
>
> - In a stream, the thinking and content deltas are partial parts with a stream index, and `MessageAggregator` joins them into complete parts. Tool calls, which Ollama streams whole, are complete parts.
>
> - Ollama has a single thinking field, so several reasoning parts are sent back joined with line breaks. A reasoning part with a payload, such as reasoning that another provider signed or encrypted, is not sent to Ollama.

##### 已弃用（Deprecated）

- 消息元数据和 generation 元数据中的 `thinking` 条目：请从 `getResult().getOutput().getReasoning()` 读取推理。该条目仍会写出，并且仅在回放没有推理组成部分的助手消息（例如较早版本保存的消息）时读取。

> [!quote]- 英文原文
> - The `thinking` entry of the message metadata and of the generation metadata: read the reasoning from `getResult().getOutput().getReasoning()`. The entry is still written, and read on replay only from an assistant message without reasoning parts, such as one stored by an earlier version.

### 向量存储（Vector Stores）

#### 变更：向量维度来自存储，而不是嵌入模型（Changed: The Vector Size Comes from the Store, Not from the Embedding Model）

支持 `upsert` 以及使用查询嵌入进行搜索的向量存储，会在发送每个向量之前按其索引的宽度检查它。宽度取自配置的 `dimensions`，否则取自现有的索引、表或集合。只有在自己创建索引时，它们才会询问嵌入模型。`QdrantVectorStore` 和 `RedisVectorStore` 新增了 `dimensions` builder 选项，以及 `spring.ai.vectorstore.qdrant.dimensions` 和 `spring.ai.vectorstore.redis.dimensions` 属性。参见[[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|写入用户提供的嵌入]]。

> [!quote]- 英文原文
> The vector stores that support `upsert` and search with a query embedding check each vector against the width of the index before they send it. They take that width from the configured `dimensions`, or else from the existing index, table or collection. They ask the embedding model only when they create the index themselves. `QdrantVectorStore` and `RedisVectorStore` gain a `dimensions` builder option and the `spring.ai.vectorstore.qdrant.dimensions` and `spring.ai.vectorstore.redis.dimensions` properties. See [[Vector Store API#写入用户提供的嵌入（Writing User-Supplied Embeddings）|Writing User-Supplied Embeddings]].

##### 影响（Impact）

- 通过 `upsert` 写入现有索引、或配置了 `dimensions` 的应用，不会调用嵌入模型来查找宽度。

- `PgVectorStore` 在启动时会先查找现有表，再询问嵌入模型，并且不会检查声明为普通 `vector` 的列。

- `ElasticsearchVectorStore` 在无法读取索引的 mapping 时使用配置的 `dimensions`。

- 当无法读取宽度时，它会保持未知，并在下次调用时再次读取，而数据库会拒绝尺寸错误的向量。`RedisVectorStore` 则会拒绝写入，因为 Redis 会毫无错误地存储尺寸错误的向量，并且永远找不到它。

- 当宽度未知时，观测数据会省略维度标签。

> [!quote]- 英文原文
> - An application that writes with `upsert` into an existing index, or that configures `dimensions`, does not call the embedding model to find the width.
>
> - `PgVectorStore` looks for an existing table before it asks the embedding model at startup, and does not check a column declared as a plain `vector`.
>
> - `ElasticsearchVectorStore` uses a configured `dimensions` when it cannot read the mapping of the index.
>
> - When the width cannot be read, it stays unknown and is read again on the next call, and the database rejects a wrong-sized vector. `RedisVectorStore` refuses the write instead, because Redis stores a wrong-sized vector without an error and never finds it.
>
> - Observations leave out the dimension tag when the width is unknown.

#### 变更：空的 `upsert` 不执行任何操作（Changed: An Empty `upsert` Does Nothing）

`upsert` 是 2.1 中新增的。在 2.1.0-M1 中，传入空列表的 `upsert` 会到达存储。像内置存储那样继承 `AbstractObservationVectorStore` 的存储，现在遇到空列表会立即返回，既不调用数据库，也不产生观测。不支持 `upsert` 的存储也是如此：它只会对非空列表抛出 `UnsupportedOperationException`。

> [!quote]- 英文原文
> `upsert` is new in 2.1. In 2.1.0-M1, an `upsert` with an empty list reached the store. A store that extends `AbstractObservationVectorStore`, as the built-in stores do, now returns at once for an empty list, without calling the database and without an observation. This holds for a store that does not support `upsert` as well: it throws an `UnsupportedOperationException` only for a non-empty list.

### ETL 管道（ETL Pipeline）

#### 新增：`TokenTextSplitter` 中可选的 chunk 重叠（New: Opt-In Chunk Overlap in `TokenTextSplitter`）

`TokenTextSplitter.builder().withChunkOverlap(int)` 让每个数据块以它前一个数据块的最后几个 token 开头，因此位于数据块边界附近的文本至少会在一个数据块中完整出现。参见[[Transformers#数据块重叠（Chunk Overlap）|数据块重叠]]。

> [!quote]- 英文原文
> `TokenTextSplitter.builder().withChunkOverlap(int)` makes each chunk start with the last tokens of the chunk before it, so text near a chunk boundary appears whole in at least one chunk. See [[Transformers#数据块重叠（Chunk Overlap）|Chunk Overlap]].

##### 影响（Impact）

- 重叠的默认值为 `0`，因此未设置重叠的拆分器产生与之前相同的数据块。

- 重叠值必须大于或等于零，且小于数据块大小。

- 重写 `doSplit(String, int)` 的子类会替换整个算法，因此除非它调用新的 `doSplit(String, int, int)`，否则重叠不适用于它。

> [!quote]- 英文原文
> - The overlap is `0` by default, so a splitter without an overlap produces the same chunks as before.
>
> - The overlap must be zero or more and less than the chunk size.
>
> - A subclass that overrides `doSplit(String, int)` replaces the whole algorithm, so the overlap does not apply to it unless it calls the new `doSplit(String, int, int)`.

### PgVector 存储（PgVector Store）

#### `distance` 是 `PgVectorStore` 中的保留元数据键（`distance` is a reserved metadata key in `PgVectorStore`）

`PgVectorStore` 会把计算出的相似度距离以 `distance` 为键（通过 `DocumentMetadata.DISTANCE`）写入每个返回文档的元数据中。此前，如果已存储的文档自身的元数据中已经包含 `distance` 键，它会被计算值悄悄覆盖。这一问题已修复：现在会保留已存储的值，并在检测到冲突时记录一条警告。

> [!quote]- 英文原文
> `PgVectorStore` writes the computed similarity distance into each returned document’s metadata under the key `distance` (via `DocumentMetadata.DISTANCE`). Previously, if a stored document already contained a `distance` key in its own metadata, it was silently overwritten with the computed value. This has been fixed: the stored value is now preserved and a warning is logged when the collision is detected.

##### 影响（Impact）

如果你的文档使用名为 `distance` 的字段存储领域特定数据（例如地理距离），该值现在会在相似度搜索后保留下来。每个受影响的文档都会输出一条 `WARN` 级别的日志：

> [!quote]- 英文原文
> If your documents store a field named `distance` for domain-specific data (e.g. a geographic distance), that value now survives a similarity search. A `WARN`-level log entry is emitted for each affected document:

```
Skipping computed similarity distance for document <id> because its metadata already contains a 'distance' key
```

无论该元数据键是否写入，计算出的相似度分数仍然可以通过 `Document.getScore()` 获取。

> [!quote]- 英文原文
> The computed similarity score is still available via `Document.getScore()` regardless of whether the metadata key was written.

##### 迁移（Migration）

如果你依赖从 `document.getMetadata().get("distance")` 读取计算出的相似度距离，请改用 `document.getScore()`，它始终有值，并返回 `1.0 - distance`（越高表示越相似）。如果你的文档将 `distance` 用于领域特定数据，请考虑重命名该字段，以避免冲突和警告。

> [!quote]- 英文原文
> If you rely on reading the computed similarity distance from `document.getMetadata().get("distance")`, switch to `document.getScore()` instead, which is always populated and returns `1.0 - distance` (higher means more similar). If your documents use `distance` for domain-specific data, consider renaming that field to avoid the collision and the warning.

### 聊天客户端（Chat Client）

#### 新增：结束原因类别（New: Finish Reason Categories）

`ChatGenerationMetadata.getFinishReasonCategory()` 会把提供方的结束原因映射为 `FinishReasonCategory`（`COMPLETED`、`TRUNCATED`、`TOOL_CALL`、`FILTERED`、`OTHER`、`UNSPECIFIED`），而 `ChatResponse.hasFinishReasonCategory(…)` 会检查响应中的所有 generation。`getFinishReason()` 仍返回提供方使用的名称。Spring AI 的聊天模型会分类自己的结束原因。自定义 `ChatModel` 可以通过 `ChatGenerationMetadata.builder().finishReasonCategory(…)` 做同样的事。如果不设置，类别将由原始结束原因推导。参见[[Responses and Streaming#结束原因类别（Finish Reason Categories）|结束原因类别]]。

> [!quote]- 英文原文
> `ChatGenerationMetadata.getFinishReasonCategory()` maps the finish reason of a provider onto a `FinishReasonCategory` (`COMPLETED`, `TRUNCATED`, `TOOL_CALL`, `FILTERED`, `OTHER`, `UNSPECIFIED`), and `ChatResponse.hasFinishReasonCategory(…)` checks all generations of a response. `getFinishReason()` still returns the name the provider uses. The chat models of Spring AI classify their own finish reasons. A custom `ChatModel` can do the same with `ChatGenerationMetadata.builder().finishReasonCategory(…)`. Without it the category is derived from the raw finish reason. See [[Responses and Streaming#结束原因类别（Finish Reason Categories）|Finish Reason Categories]].

#### 变更：对于无法转换的过滤响应，`entity(…)` 会抛出 `ContentFilteredException`（Changed: `entity(…)` Throws a `ContentFilteredException` for a Filtered Response It Cannot Convert）

当 `entity(…)` 要转换的 generation 以 `FILTERED` 类别结束（例如由于 `content_filter`、`refusal`、`guardrail_intervened` 或 `SAFETY`），且其文本为空或无法转换时，`entity(…)` 会抛出 `ContentFilteredException`。在同样的情况下，`responseEntity(…)` 返回响应，其中实体为 `null`。

> [!quote]- 英文原文
> When the generation that `entity(…)` converts finished in the `FILTERED` category, for example with `content_filter`, `refusal`, `guardrail_intervened` or `SAFETY`, and its text is empty or cannot be converted, `entity(…)` throws a `ContentFilteredException`. In the same case `responseEntity(…)` returns the response with a `null` entity.

##### 影响（Impact）

- 能够转换的过滤响应仍像之前一样返回。

- 此前，`entity(…)` 会以转换器的解析错误失败，或在响应没有文本时返回 `null`。对于过滤响应，捕获解析错误或处理 `null` 的代码现在会收到 `ContentFilteredException`。解析错误是它的 cause。

- 此前，`responseEntity(…)` 会以解析错误失败。现在它返回 `null` 实体。

- `content()`、`chatResponse()` 和流式调用没有变化。

> [!quote]- 英文原文
> - A filtered response that converts is returned as before.
>
> - Before, `entity(…)` failed with the parsing error of the converter, or returned `null` when the response had no text. Code that catches the parsing error, or handles `null`, for a filtered response now gets a `ContentFilteredException`. The parsing error is its cause.
>
> - Before, `responseEntity(…)` failed with the parsing error. It now returns a `null` entity.
>
> - `content()`, `chatResponse()` and streaming are unchanged.

##### 迁移（Migration）

在需要处理过滤响应的地方捕获 `ContentFilteredException`。它携带结束原因、提供方返回的文本以及响应。

> [!quote]- 英文原文
> Catch `ContentFilteredException` where a filtered response should be handled. It carries the finish reason, the text the provider returned, and the response.

#### 变更：`StructuredOutputValidationAdvisor` 不会重试过滤响应（Changed: `StructuredOutputValidationAdvisor` Does Not Repeat a Filtered Response）

当响应未通过校验且以 `FILTERED` 类别结束时，该 advisor 会直接返回它，不再询问模型。此前，它会带着校验错误重复请求最多 `maxRepeatAttempts` 次，而每次尝试都会以同样的方式被中止。

> [!quote]- 英文原文
> When a response fails the validation and finished in the `FILTERED` category, the advisor returns it without asking the model again. Before, it repeated the request with the validation error up to `maxRepeatAttempts` times, and each attempt was stopped the same way.

### 聊天记忆（Chat Memory）

#### 已弃用：用会话记忆取代 `ChatMemory`（Deprecated: `ChatMemory` in Favor of Session Memory）

`ChatMemory` API（`ChatMemory`、`MessageWindowChatMemory`、`ChatMemoryRepository`、`InMemoryChatMemoryRepository`）、`MessageChatMemoryAdvisor`、JDBC、Cassandra、Neo4j、MongoDB 和 Redis 聊天记忆存储库及其自动配置已弃用，将在 3.0.0 中移除。[[Session API|会话记忆]]取代它们；[[Chat Memory to Session Memory|迁移到会话记忆]]说明了二者之间的对应关系。Cassandra、Neo4j、MongoDB 和 Redis 的会话存储，以及 HSQLDB、Oracle、SQL Server 和 SQLite 的会话方言，计划在 3.0.0 之前推出；届时已弃用的模块将被移除。

> [!quote]- 英文原文
> The `ChatMemory` API (`ChatMemory`, `MessageWindowChatMemory`, `ChatMemoryRepository`, `InMemoryChatMemoryRepository`), the `MessageChatMemoryAdvisor`, the JDBC, Cassandra, Neo4j, MongoDB and Redis chat memory repositories and their auto-configurations are deprecated for removal in 3.0.0. [[Session API|Session memory]] replaces them; [[Chat Memory to Session Memory|Migrating to Session Memory]] maps one onto the other. Session stores for Cassandra, Neo4j, MongoDB and Redis, and session dialects for HSQLDB, Oracle, SQL Server and SQLite, are planned before 3.0.0, when the deprecated modules are removed.

##### 影响（Impact）

运行时没有任何变化：已弃用的类型在 3.0.0 之前继续可用。

> [!quote]- 英文原文
> Nothing changes at runtime: the deprecated types keep working until 3.0.0.

- 对话键移至 `MemoryAdvisor.CONVERSATION_ID`，其值与 `ChatMemory.CONVERSATION_ID` 相同，因此请求可以同时到达聊天记忆和会话 advisor。

- `getConversationId(context)` 从 `BaseChatMemoryAdvisor` 上移到 `MemoryAdvisor`；`BaseChatMemoryAdvisor` 继承它，因此其实现无需更改。

- `VectorStoreChatMemoryAdvisor` 未被弃用。

> [!quote]- 英文原文
> - The conversation key moves to `MemoryAdvisor.CONVERSATION_ID`, with the same value as `ChatMemory.CONVERSATION_ID`, so requests reach both the chat memory and the session advisors.
>
> - `getConversationId(context)` moves from `BaseChatMemoryAdvisor` up to `MemoryAdvisor`; `BaseChatMemoryAdvisor` inherits it, so its implementations need no change.
>
> - `VectorStoreChatMemoryAdvisor` is not deprecated.

### Advisors（Advisors）

#### 变更：护栏拒绝会被标记（Changed: Guardrail Refusals Are Marked）

`SafeGuardAdvisor` 的失败响应现在被标记为护栏拒绝，其结束原因为 `GuardrailRefusal.FINISH_REASON`（`guardrailRefusal`）。`GuardrailRefusal.isRefusal(chatResponse)` 可将这种回复与模型的回答区分开，`GuardrailRefusal.generation(text)` 可在你自己编写的护栏 advisor 中构建此类响应。参见 [[Advisors]]。

> [!quote]- 英文原文
> The failure response of the `SafeGuardAdvisor` is now marked as the refusal of a guardrail, with the `GuardrailRefusal.FINISH_REASON` finish reason (`guardrailRefusal`). `GuardrailRefusal.isRefusal(chatResponse)` tells such a reply from an answer of the model, and `GuardrailRefusal.generation(text)` builds one in a guardrail advisor of your own. See [[Advisors]].

##### 影响（Impact）

失败响应的文本以及 `content()`、`chatResponse()` 和 `stream()` 的结果与之前相同。

> [!quote]- 英文原文
> The text of the failure response and the result of `content()`, `chatResponse()` and `stream()` are the same as before.

- `ChatClient.entity(…)` 会抛出 `GuardrailRefusalException`（携带该拒绝），而此前它会把失败响应传给输出转换器。它是 `ContentFilteredException` 的一种。使用默认的 JSON 转换器时，该转换会失败，因此异常类型会发生变化。对于接受纯文本的转换器（例如 `ListOutputConverter`），该调用过去会返回转换后的失败响应，现在会抛出异常。

- `ChatClient.responseEntity(…)` 会返回实体为 `null` 的响应，而不再进行转换。

- `StructuredOutputValidationAdvisor` 会原样返回拒绝响应，不进行校验，也不会再次询问模型。

- `SemanticCacheAdvisor` 不会缓存拒绝响应。

- 此前失败响应没有结束原因。在流中，基于 `BaseAdvisor` 构建的 advisor 会在带结束原因的响应上执行其 `after` 步骤，因此在链中位于 `SafeGuardAdvisor` 之前的 advisor 现在也会在拒绝响应上执行该步骤，就像它们在普通调用中已经做的那样。

> [!quote]- 英文原文
> - `ChatClient.entity(…)` throws a `GuardrailRefusalException`, which carries the refusal, where it passed the failure response to the output converter before. It is a `ContentFilteredException`. With the default JSON converters that conversion failed, so the type of the exception changes. With a converter that accepts plain text, such as `ListOutputConverter`, the call returned the converted failure response and now throws.
>
> - `ChatClient.responseEntity(…)` returns the response with a `null` entity in place of the conversion.
>
> - The `StructuredOutputValidationAdvisor` returns a refusal as it is, without validating it or asking the model again.
>
> - The `SemanticCacheAdvisor` does not cache a refusal.
>
> - The failure response had no finish reason before. In a stream, advisors built on `BaseAdvisor` run their `after` step on a response with a finish reason, so those ahead of the `SafeGuardAdvisor` in the chain now run it on the refusal, as they already did for a call.

##### 迁移（Migration）

在链中包含 `SafeGuardAdvisor` 的地方，于 `entity(…)` 周围捕获 `GuardrailRefusalException`，并通过 `getRefusal()` 读取拒绝。若要不在抛出异常的情况下获取拒绝，请使用 `responseEntity(…)`。

> [!quote]- 英文原文
> Catch `GuardrailRefusalException` around `entity(…)` where a `SafeGuardAdvisor` is in the chain, and read the refusal with `getRefusal()`. Use `responseEntity(…)` to get the refusal without an exception.

### 现代 MCP 服务器（Modern MCP Server）

#### 变更：补全归属于其提示词或模板（Changed: Completions Belong to Their Prompt or Template）

在 Spring AI 2.1.0-RC2 中，现代 MCP 服务器（`spring.ai.mcp.server.protocol=MODERN`）通过单独的 `List<SyncCompletionRegistration>` bean 和 `McpSyncCompletionRepository` 提供补全。两者都已移除：补全现在归属于它的提示词或资源模板。参见[[MCP 2026-07-28 Servers#补全（Completions）|补全]]。

> [!quote]- 英文原文
> In Spring AI 2.1.0-RC2 the modern MCP server (`spring.ai.mcp.server.protocol=MODERN`) served completions from a separate `List<SyncCompletionRegistration>` bean and `McpSyncCompletionRepository`. Both are gone: a completion now belongs to its prompt or resource template. See [[MCP 2026-07-28 Servers#补全（Completions）|Completions]].

##### 迁移（Migration）

- 将以编程方式注册的补全移到其提示词或模板上的 `withCompletionHandler`。

- `SyncResourceTemplateRegistration` 现在保存 SDK 的 `McpSyncResourceTemplate`。它的 `of(…)` 工厂方法保持不变，但访问器是 `template()`，其 `definition()` 就是原先 `resourceTemplate()` 返回的 `ResourceTemplate`，而规范构造函数接受 SDK 模板。

> [!quote]- 英文原文
> - Move a programmatic completion to `withCompletionHandler` on its prompt or template.
>
> - `SyncResourceTemplateRegistration` now holds the SDK’s `McpSyncResourceTemplate`. Its `of(…)` factories are unchanged, but the accessor is `template()`, whose `definition()` is the `ResourceTemplate` that `resourceTemplate()` returned, and the canonical constructor takes the SDK template.

**来源**：[升级到 2.1](https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-1.html) · Spring AI 2.1.1 · 译于 2026-12-20
