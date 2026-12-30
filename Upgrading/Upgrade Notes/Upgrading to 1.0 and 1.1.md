---
title: 升级到 1.0 和 1.1
source: https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-1-x.html
source_title: Upgrading to 1.0 and 1.1
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 升级到 1.0 和 1.1（Upgrading to 1.0 and 1.1）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 升级到 1.1.0-RC1（Upgrading to 1.1.0-RC1）

### 破坏性变更（Breaking Changes）

#### 文本转语音（TTS）API 迁移（Text-to-Speech (TTS) API Migration）

OpenAI 的文本转语音实现已从特定于提供方的类迁移到共享接口。这使你能够编写可移植的代码，使其在多个 TTS 提供方（OpenAI、ElevenLabs 以及未来的提供方）上都能工作。

> [!quote]- 英文原文
> The OpenAI Text-to-Speech implementation has been migrated from provider-specific classes to shared interfaces. This enables writing portable code that works across multiple TTS providers (OpenAI, ElevenLabs, and future providers).

##### 已移除的类（Removed Classes）

以下已弃用的类已从 `org.springframework.ai.openai.audio.speech` 包中移除：

- `SpeechModel` → 请改用 `TextToSpeechModel`（位于 `org.springframework.ai.audio.tts`）

- `StreamingSpeechModel` → 请改用 `StreamingTextToSpeechModel`（位于 `org.springframework.ai.audio.tts`）

- `SpeechPrompt` → 请改用 `TextToSpeechPrompt`（位于 `org.springframework.ai.audio.tts`）

- `SpeechResponse` → 请改用 `TextToSpeechResponse`（位于 `org.springframework.ai.audio.tts`）

- `SpeechMessage` → 请改用 `TextToSpeechMessage`（位于 `org.springframework.ai.audio.tts`）

- `Speech`（位于 `org.springframework.ai.openai.audio.speech`） → 请改用 `Speech`（位于 `org.springframework.ai.audio.tts`）

> [!quote]- 英文原文
> The following deprecated classes have been removed from the `org.springframework.ai.openai.audio.speech` package:
>
> - `SpeechModel` → Use `TextToSpeechModel` (from `org.springframework.ai.audio.tts`)
>
> - `StreamingSpeechModel` → Use `StreamingTextToSpeechModel` (from `org.springframework.ai.audio.tts`)
>
> - `SpeechPrompt` → Use `TextToSpeechPrompt` (from `org.springframework.ai.audio.tts`)
>
> - `SpeechResponse` → Use `TextToSpeechResponse` (from `org.springframework.ai.audio.tts`)
>
> - `SpeechMessage` → Use `TextToSpeechMessage` (from `org.springframework.ai.audio.tts`)
>
> - `Speech` (in `org.springframework.ai.openai.audio.speech`) → Use `Speech` (from `org.springframework.ai.audio.tts`)

此外，为了与其他 TTS 提供方保持一致，所有 OpenAI TTS 组件中的 `speed` 参数类型都已从 `Float` 改为 `Double`。

> [!quote]- 英文原文
> Additionally, the `speed` parameter type changed from `Float` to `Double` across all OpenAI TTS components for consistency with other TTS providers.

##### 迁移步骤（Migration Steps）

1. **更新导入**：将所有来自 `org.springframework.ai.openai.audio.speech.` 的导入替换为 `org.springframework.ai.audio.tts.`。

2. **更新类型引用**：将旧类名的所有出现位置替换为新类名：

   ```text
   Find:    SpeechModel
   Replace: TextToSpeechModel

   Find:    StreamingSpeechModel
   Replace: StreamingTextToSpeechModel

   Find:    SpeechPrompt
   Replace: TextToSpeechPrompt

   Find:    SpeechResponse
   Replace: TextToSpeechResponse

   Find:    SpeechMessage
   Replace: TextToSpeechMessage
   ```

3. **更新 speed 参数**：从 `Float` 改为 `Double`：

   ```text
   Find:    .speed(1.0f)
   Replace: .speed(1.0)

   Find:    Float speed
   Replace: Double speed
   ```

4. **更新依赖注入**：如果你注入的是 `SpeechModel`，请更新为 `TextToSpeechModel`：

   ```java
   // Before
   public MyService(SpeechModel speechModel) { ... }

   // After
   public MyService(TextToSpeechModel textToSpeechModel) { ... }
   ```

> [!quote]- 英文原文
> 1. **Update Imports**: Replace all imports from `org.springframework.ai.openai.audio.speech.` with `org.springframework.ai.audio.tts.`
>
> 2. **Update Type References**: Replace all occurrences of the old class names with the new ones:
>
> 3. **Update Speed Parameter**: Change from `Float` to `Double`:
>
> 4. **Update Dependency Injection**: If you inject `SpeechModel`, update to `TextToSpeechModel`:

##### 优势（Benefits）

- **可移植性**：代码只需编写一次，即可轻松在 OpenAI、ElevenLabs 或其他 TTS 提供方之间切换

- **一致性**：与 ChatModel 及其他 Spring AI 抽象采用相同的模式

- **类型安全**：改进的类型层次结构，具备恰当的接口实现

- **面向未来**：新的 TTS 提供方将自动与你现有的代码配合工作

> [!quote]- 英文原文
> - **Portability**: Write code once, switch between OpenAI, ElevenLabs, or other TTS providers easily
>
> - **Consistency**: Same patterns as ChatModel and other Spring AI abstractions
>
> - **Type Safety**: Improved type hierarchy with proper interface implementations
>
> - **Future-Proof**: New TTS providers will automatically work with your existing code

##### 其他资源（Additional Resources）

如需包含详细代码示例的完整迁移指南，请参阅：

- [[Text-to-Speech API Changes|OpenAI TTS 迁移指南]]

- [[Audio Models Text to Speech#编写与提供方无关的代码（Writing Provider-Agnostic Code）|编写与提供方无关的 TTS 代码]]

> [!quote]- 英文原文
> For a comprehensive migration guide with detailed code examples, see:
>
> - [[Text-to-Speech API Changes|OpenAI TTS Migration Guide]]
>
> - [[Audio Models Text to Speech#编写与提供方无关的代码（Writing Provider-Agnostic Code）|Writing Provider-Agnostic TTS Code]]

## 升级到 1.0.0-SNAPSHOT（Upgrading to 1.0.0-SNAPSHOT）

### 概述（Overview）

1.0.0-SNAPSHOT 版本包含对构件 ID、包名和模块结构的重大变更。本节为使用 SNAPSHOT 版本提供专门的指引。

> [!quote]- 英文原文
> The 1.0.0-SNAPSHOT version includes significant changes to artifact IDs, package names, and module structure. This section provides guidance specific to using the SNAPSHOT version.

### 添加快照仓库（Add Snapshot Repositories）

要使用 1.0.0-SNAPSHOT 版本，你需要将快照仓库添加到构建文件中。详细说明请参阅入门指南中的[[Project Setup#快照版本 - 添加快照仓库（Snapshots - Add Snapshot Repositories）|快照 - 添加快照仓库]]一节。

> [!quote]- 英文原文
> To use the 1.0.0-SNAPSHOT version, you need to add the snapshot repositories to your build file. For detailed instructions, refer to the [[Project Setup#快照版本 - 添加快照仓库（Snapshots - Add Snapshot Repositories）|Snapshots - Add Snapshot Repositories]] section in the Getting Started guide.

### 更新依赖管理（Update Dependency Management）

在构建配置中将 Spring AI BOM 版本更新为 `1.0.0-SNAPSHOT`。有关配置依赖管理的详细说明，请参阅入门指南中的[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节。

> [!quote]- 英文原文
> Update your Spring AI BOM version to `1.0.0-SNAPSHOT` in your build configuration. For detailed instructions on configuring dependency management, refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section in the Getting Started guide.

### 构件 ID、包与模块变更（Artifact ID, Package, and Module Changes）

1.0.0-SNAPSHOT 包含对构件 ID、包名和模块结构的变更。

> [!quote]- 英文原文
> The 1.0.0-SNAPSHOT includes changes to artifact IDs, package names, and module structure.

详情请参阅：

- [[Pre-1.0 Archive#Artifact ID 变更（Artifact ID Changes）|常见构件 ID 变更]]

- [[Pre-1.0 Archive#包名变更（Package Name Changes）|常见包变更]]

- [[Pre-1.0 Archive#模块结构（Module Structure）|常见模块结构变更]]

> [!quote]- 英文原文
> For details, refer to:
>
> - [[Pre-1.0 Archive#Artifact ID 变更（Artifact ID Changes）|Common Artifact ID Changes]]
>
> - [[Pre-1.0 Archive#包名变更（Package Name Changes）|Common Package Changes]]
>
> - [[Pre-1.0 Archive#模块结构（Module Structure）|Common Module Structure]]

## 升级到 1.0.0-RC1（Upgrading to 1.0.0-RC1）

你可以使用 OpenRewrite recipe 自动完成到 1.0.0-RC1 的升级过程。该 recipe 有助于应用此版本所需的大量代码变更。你可以在 [Arconia Spring AI Migrations](https://github.com/arconia-io/arconia-migrations/blob/main/docs/spring-ai.md) 找到该 recipe 和使用说明。

> [!quote]- 英文原文
> You can automate the upgrade process to 1.0.0-RC1 using an OpenRewrite recipe. This recipe helps apply many of the necessary code changes for this version. Find the recipe and usage instructions at [Arconia Spring AI Migrations](https://github.com/arconia-io/arconia-migrations/blob/main/docs/spring-ai.md).

### 破坏性变更（Breaking Changes）

#### Chat Client 与 Advisor（Chat Client and Advisors）

影响最终用户代码的主要变更如下：

- 在 `VectorStoreChatMemoryAdvisor` 中：
  - 常量 `CHAT_MEMORY_RETRIEVE_SIZE_KEY` 已重命名为 `TOP_K`。
  - 常量 `DEFAULT_CHAT_MEMORY_RESPONSE_SIZE`（值：100）已重命名为 `DEFAULT_TOP_K`，其新的默认值为 20。

- 常量 `CHAT_MEMORY_CONVERSATION_ID_KEY` 已重命名为 `CONVERSATION_ID`，并从 `AbstractChatMemoryAdvisor` 移至 `ChatMemory` 接口。请更新导入语句，改用 `org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID`。

> [!quote]- 英文原文
> The main changes that impact end user code are:
>
> - In `VectorStoreChatMemoryAdvisor`:
>   - The constant `CHAT_MEMORY_RETRIEVE_SIZE_KEY` has been renamed to `TOP_K`.
>   - The constant `DEFAULT_CHAT_MEMORY_RESPONSE_SIZE` (value: 100) has been renamed to `DEFAULT_TOP_K` with a new default value of 20.
>
> - The constant `CHAT_MEMORY_CONVERSATION_ID_KEY` has been renamed to `CONVERSATION_ID` and moved from `AbstractChatMemoryAdvisor` to the `ChatMemory` interface. Update your imports to use `org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID`.

##### Advisor 中的自包含模板（Self-contained Templates in Advisors）

执行提示词增强的内置 advisor 已更新为使用自包含模板。其目标是让每个 advisor 都能执行模板化操作，既不影响其他 advisor 的模板化与提示词决策，也不受其影响。

> [!quote]- 英文原文
> The built-in advisors that perform prompt augmentation have been updated to use self-contained templates. The goal is for each advisor to be able to perform templating operations without affecting nor being affected by templating and prompt decisions in other advisors.

**如果你曾为以下 advisor 提供自定义模板，就需要更新模板，确保其中包含所有预期的占位符。**

- `QuestionAnswerAdvisor` 期望模板包含以下占位符（详见[[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|更多细节]]）：
  - 一个 `query` 占位符，用于接收用户问题。
  - 一个 `question_answer_context` 占位符，用于接收检索到的上下文。

- `VectorStoreChatMemoryAdvisor` 期望模板包含以下占位符（详见[[Chat Memory (Legacy)#VectorStoreChatMemoryAdvisor（VectorStoreChatMemoryAdvisor）|更多细节]]）：
  - 一个 `instructions` 占位符，用于接收原始系统消息。
  - 一个 `long_term_memory` 占位符，用于接收检索到的对话记忆。

> [!quote]- 英文原文
> **If you were providing custom templates for the following advisors, you’ll need to update them to ensure all expected placeholders are included.**
>
> - The `QuestionAnswerAdvisor` expects a template with the following placeholders (see [[Retrieval Augmented Generation#问答 advisor（QuestionAnswerAdvisor）|more details]]):
>   - a `query` placeholder to receive the user question.
>   - a `question_answer_context` placeholder to receive the retrieved context.
>
> - The `VectorStoreChatMemoryAdvisor` expects a template with the following placeholders (see [[Chat Memory (Legacy)#VectorStoreChatMemoryAdvisor（VectorStoreChatMemoryAdvisor）|more details]]):
>   - an `instructions` placeholder to receive the original system message.
>   - a `long_term_memory` placeholder to receive the retrieved conversation memory.

#### 可观测性（Observability）

- 重构了内容观测，改用日志而非追踪（[ca843e8](https://github.com/spring-projects/spring-ai/commit/ca843e85887aa1da6300c77550c379c103500897)）
  - 用日志处理器替换了内容观测过滤器
  - 重命名配置属性，以更好地体现其用途：
    - `include-prompt` → `log-prompt`
    - `include-completion` → `log-completion`
    - `include-query-response` → `log-query-response`
  - 新增 `TracingAwareLoggingObservationHandler`，用于感知追踪上下文的日志记录
  - 用 `micrometer-tracing` 替换 `micrometer-tracing-bridge-otel`
  - 移除基于事件的追踪，改为直接记录日志
  - 移除对 OTel SDK 的直接依赖
  - 在观测属性（`ChatClientBuilderProperties`、`ChatObservationProperties` 和 `ImageObservationProperties`）中将 `includePrompt` 重命名为 `logPrompt`

> [!quote]- 英文原文
> - Refactored content observation to use logging instead of tracing ([ca843e8](https://github.com/spring-projects/spring-ai/commit/ca843e85887aa1da6300c77550c379c103500897))
>   - Replaced content observation filters with logging handlers
>   - Renamed configuration properties to better reflect their purpose:
>     - `include-prompt` → `log-prompt`
>     - `include-completion` → `log-completion`
>     - `include-query-response` → `log-query-response`
>   - Added `TracingAwareLoggingObservationHandler` for trace-aware logging
>   - Replaced `micrometer-tracing-bridge-otel` with `micrometer-tracing`
>   - Removed event-based tracing in favor of direct logging
>   - Removed direct dependency on the OTel SDK
>   - Renamed `includePrompt` to `logPrompt` in observation properties (in `ChatClientBuilderProperties`, `ChatObservationProperties`, and `ImageObservationProperties`)

#### 聊天记忆存储库模块与自动配置重命名（Chat Memory Repository Module and Autoconfiguration Renaming）

我们通过在整个代码库中添加 repository 后缀，统一了聊天记忆组件的命名模式。此变更影响 Cassandra、JDBC 和 Neo4j 实现，涉及构件 ID、Java 包名和类名，以使其更清晰。

> [!quote]- 英文原文
> We’ve standardized the naming pattern for chat memory components by adding the repository suffix throughout the codebase. This change affects Cassandra, JDBC, and Neo4j implementations, impacting artifact IDs, Java package names, and class names for clarity.

#### 构件 ID（Artifact IDs）

所有与记忆相关的构件现在都遵循一致的模式：

- `spring-ai-model-chat-memory-` → `spring-ai-model-chat-memory-repository-`

- `spring-ai-autoconfigure-model-chat-memory-` → `spring-ai-autoconfigure-model-chat-memory-repository-`

- `spring-ai-starter-model-chat-memory-` → `spring-ai-starter-model-chat-memory-repository-`

> [!quote]- 英文原文
> All memory-related artifacts now follow a consistent pattern:
>
> - `spring-ai-model-chat-memory-` → `spring-ai-model-chat-memory-repository-`
>
> - `spring-ai-autoconfigure-model-chat-memory-` → `spring-ai-autoconfigure-model-chat-memory-repository-`
>
> - `spring-ai-starter-model-chat-memory-` → `spring-ai-starter-model-chat-memory-repository-`

#### Java 包（Java Packages）

- 包路径现在包含 `.repository.` 段

- 示例：`org.springframework.ai.chat.memory.jdbc` → `org.springframework.ai.chat.memory.repository.jdbc`

> [!quote]- 英文原文
> - Package paths now include `.repository.` segment
>
> - Example: `org.springframework.ai.chat.memory.jdbc` → `org.springframework.ai.chat.memory.repository.jdbc`

#### 配置类（Configuration Classes）

- 主自动配置类现在使用 `Repository` 后缀

- 示例：`JdbcChatMemoryAutoConfiguration` → `JdbcChatMemoryRepositoryAutoConfiguration`

> [!quote]- 英文原文
> - Main autoconfiguration classes now use the `Repository` suffix
>
> - Example: `JdbcChatMemoryAutoConfiguration` → `JdbcChatMemoryRepositoryAutoConfiguration`

#### 属性（Properties）

- 配置属性已从 `spring.ai.chat.memory.<storage>…​` 重命名为 `spring.ai.chat.memory.repository.<storage>…​`

> [!quote]- 英文原文
> - Configuration properties renamed from `spring.ai.chat.memory.<storage>…​` to `spring.ai.chat.memory.repository.<storage>…​`

**需要进行迁移：**

- 将 Maven/Gradle 依赖更新为使用新的构件 ID。
- 更新任何使用了旧包名或旧类名的导入、类引用或配置。

> [!quote]- 英文原文
> **Migration Required:**
>
> - Update your Maven/Gradle dependencies to use the new artifact IDs.
>
> - Update any imports, class references, or configuration that used the old package or class names.

#### Message Aggregator 重构（Message Aggregator Refactoring）

##### 变更（Changes）

- `MessageAggregator` 类已从 `spring-ai-client-chat` 模块中的 `org.springframework.ai.chat.model` 包移至 `spring-ai-model` 模块（包名保持不变）

- `aggregateChatClientResponse` 方法已从 `MessageAggregator` 中移除，并移至 `org.springframework.ai.chat.client` 包中的新类 `ChatClientMessageAggregator`

> [!quote]- 英文原文
> - `MessageAggregator` class has been moved from `org.springframework.ai.chat.model` package in the `spring-ai-client-chat` module to the `spring-ai-model` module (same package name)
>
> - The `aggregateChatClientResponse` method has been removed from `MessageAggregator` and moved to a new class `ChatClientMessageAggregator` in the `org.springframework.ai.chat.client` package

##### 迁移指南（Migration Guide）

如果你曾直接使用 `MessageAggregator` 中的 `aggregateChatClientResponse` 方法，则需要改用新的 `ChatClientMessageAggregator` 类：

> [!quote]- 英文原文
> If you were directly using the `aggregateChatClientResponse` method from `MessageAggregator`, you need to use the new `ChatClientMessageAggregator` class instead:

```java
// Before
new MessageAggregator().aggregateChatClientResponse(chatClientResponses, aggregationHandler);

// After
new ChatClientMessageAggregator().aggregateChatClientResponse(chatClientResponses, aggregationHandler);
```

别忘了添加相应的 import：

> [!quote]- 英文原文
> Don’t forget to add the appropriate import:

```java
import org.springframework.ai.chat.client.ChatClientMessageAggregator;
```

#### Watson（Watson）

Watson AI 模型已被移除，因为它基于较旧的文本生成方式，而这种方式已经过时，现在已有新的聊天生成模型可用。希望 Watson 能在未来的 Spring AI 版本中重新出现。

> [!quote]- 英文原文
> The Watson AI model was removed as it was based on the older text generation that is considered outdated as there is a new chat generation model available. Hopefully Watson will reappear in a future version of Spring AI

#### MoonShot 与 QianFan（MoonShot and QianFan）

由于 Moonshot 和 Qianfan 在中国境外无法访问，它们已被移除。它们已迁至 Spring AI Community 存储库。

> [!quote]- 英文原文
> Moonshot and Qianfan have been removed since they are not accessible from outside China. These have been moved to the Spring AI Community repository.

#### 已移除的向量存储（Removed Vector Store）

- 移除 HanaDB 向量存储自动配置（[f3b4624](https://github.com/spring-projects/spring-ai/commit/f3b46244942c5072c2e2fa89e62cde71c61bbf25)）

> [!quote]- 英文原文
> - Removed HanaDB vector store autoconfiguration ([f3b4624](https://github.com/spring-projects/spring-ai/commit/f3b46244942c5072c2e2fa89e62cde71c61bbf25))

#### 记忆管理（Memory Management）

- 移除 `CassandraChatMemory` 实现（[11e3c8f](https://github.com/spring-projects/spring-ai/commit/11e3c8f9a6636d77f203968b83625d3e5694c408)）

- 简化聊天记忆 advisor 层次结构并移除已弃用的 API（[848a3fd](https://github.com/spring-projects/spring-ai/commit/848a3fd31fadd07c9ba77f6dc30425389d095e9a)）

- 移除 `JdbcChatMemory` 中的弃用内容（[356a68f](https://github.com/spring-projects/spring-ai/commit/356a68f15eea07a040bd27c66442472fc55e6475)）

- 为提升清晰度重构聊天记忆 repository 构件（[2d517ee](https://github.com/spring-projects/spring-ai/commit/2d517eec5cd7ce5f88149b876ed57a06ad353e11)）

- 为提升清晰度重构聊天记忆 repository 自动配置和 Spring Boot starter（[f6dba1b](https://github.com/spring-projects/spring-ai/commit/f6dba1bf083d847cdc07888ba62746683e3d61bb)）

> [!quote]- 英文原文
> - Removed CassandraChatMemory implementation ([11e3c8f](https://github.com/spring-projects/spring-ai/commit/11e3c8f9a6636d77f203968b83625d3e5694c408))
>
> - Simplified chat memory advisor hierarchy and removed deprecated API ([848a3fd](https://github.com/spring-projects/spring-ai/commit/848a3fd31fadd07c9ba77f6dc30425389d095e9a))
>
> - Removed deprecations in JdbcChatMemory ([356a68f](https://github.com/spring-projects/spring-ai/commit/356a68f15eea07a040bd27c66442472fc55e6475))
>
> - Refactored chat memory repository artifacts for clarity ([2d517ee](https://github.com/spring-projects/spring-ai/commit/2d517eec5cd7ce5f88149b876ed57a06ad353e11))
>
> - Refactored chat memory repository autoconfigurations and Spring Boot starters for clarity ([f6dba1b](https://github.com/spring-projects/spring-ai/commit/f6dba1bf083d847cdc07888ba62746683e3d61bb))

#### 消息与模板 API（Message and Template APIs）

- 移除已弃用的 `UserMessage` 构造函数（[06edee4](https://github.com/spring-projects/spring-ai/commit/06edee406978d172a1f87f4c7b255282f9d55e4c)）

- 移除已弃用的 `PromptTemplate` 构造函数（[722c77e](https://github.com/spring-projects/spring-ai/commit/722c77e812f3f3ea40cf2258056fcf1578b15c62)）

- 移除 `Media` 中已弃用的方法（[228ef10](https://github.com/spring-projects/spring-ai/commit/228ef10bfbfe279d7d09f2a7ba166db873372118)）

- 重构 `StTemplateRenderer`：将 `supportStFunctions` 重命名为 `validateStFunctions`（[0e15197](https://github.com/spring-projects/spring-ai/commit/0e15197298c0848b78a746f3d740191e6a6aee7a)）

- 移除移动后遗留的 `TemplateRender` 接口（[52675d8](https://github.com/spring-projects/spring-ai/commit/52675d854ccecbc702cec24c4f070520eca64938)）

> [!quote]- 英文原文
> - Removed deprecated UserMessage constructors ([06edee4](https://github.com/spring-projects/spring-ai/commit/06edee406978d172a1f87f4c7b255282f9d55e4c))
>
> - Removed deprecated PromptTemplate constructors ([722c77e](https://github.com/spring-projects/spring-ai/commit/722c77e812f3f3ea40cf2258056fcf1578b15c62))
>
> - Removed deprecated methods from Media ([228ef10](https://github.com/spring-projects/spring-ai/commit/228ef10bfbfe279d7d09f2a7ba166db873372118))
>
> - Refactored StTemplateRenderer: renamed supportStFunctions to validateStFunctions ([0e15197](https://github.com/spring-projects/spring-ai/commit/0e15197298c0848b78a746f3d740191e6a6aee7a))
>
> - Removed left over TemplateRender interface after moving it ([52675d8](https://github.com/spring-projects/spring-ai/commit/52675d854ccecbc702cec24c4f070520eca64938))

#### 其他客户端 API 变更（Additional Client API Changes）

- 移除 `ChatClient` 和 Advisors 中的弃用内容（[4fe74d8](https://github.com/spring-projects/spring-ai/commit/4fe74d886e26d52abf6f2f5545264d422a0be4b2)）

- 移除 `OllamaApi` 和 `AnthropicApi` 中的弃用内容（[46be898](https://github.com/spring-projects/spring-ai/commit/46be8987d6bc385bf74b9296aa4308c7a8658d2f)）

> [!quote]- 英文原文
> - Removed deprecations in ChatClient and Advisors ([4fe74d8](https://github.com/spring-projects/spring-ai/commit/4fe74d886e26d52abf6f2f5545264d422a0be4b2))
>
> - Removed deprecations from OllamaApi and AnthropicApi ([46be898](https://github.com/spring-projects/spring-ai/commit/46be8987d6bc385bf74b9296aa4308c7a8658d2f))

#### 包结构变更（Package Structure Changes）

- 移除 spring-ai-model 中跨包的依赖环（[ebfa5b9](https://github.com/spring-projects/spring-ai/commit/ebfa5b9b2cc2ab0d20e25dc6128c4b1c9c327f89)）

- 将 `MessageAggregator` 移至 spring-ai-model 模块（[54e5c07](https://github.com/spring-projects/spring-ai/commit/54e5c07428909ceec248e3bbd71e2df4b0812e49)）

> [!quote]- 英文原文
> - Removed inter-package dependency cycles in spring-ai-model ([ebfa5b9](https://github.com/spring-projects/spring-ai/commit/ebfa5b9b2cc2ab0d20e25dc6128c4b1c9c327f89))
>
> - Moved MessageAggregator to spring-ai-model module ([54e5c07](https://github.com/spring-projects/spring-ai/commit/54e5c07428909ceec248e3bbd71e2df4b0812e49))

#### 依赖项（Dependencies）

- 移除 spring-ai-openai 中未使用的 json-path 依赖（[9de13d1](https://github.com/spring-projects/spring-ai/commit/9de13d1b2fdb67219dc7afbf319ade789784f2b9)）

> [!quote]- 英文原文
> - Removed unused json-path dependency in spring-ai-openai ([9de13d1](https://github.com/spring-projects/spring-ai/commit/9de13d1b2fdb67219dc7afbf319ade789784f2b9))

### 行为变更（Behavior Changes）

#### Azure OpenAI（Azure OpenAI）

- 为 Azure OpenAI 添加 Entra ID 身份管理，并采用简洁的自动配置（[3dc86d3](https://github.com/spring-projects/spring-ai/commit/3dc86d33ce90ebd68ec3997a0eb4704ab7774e99)）

> [!quote]- 英文原文
> - Added Entra ID identity management for Azure OpenAI with clean autoconfiguration ([3dc86d3](https://github.com/spring-projects/spring-ai/commit/3dc86d33ce90ebd68ec3997a0eb4704ab7774e99))

### 常规清理（General Cleanup）

- 移除所有代码弃用内容（[76bee8c](https://github.com/spring-projects/spring-ai/commit/76bee8ceb2854839f93a6c52876f50bb24219355) 与 [b6ce7f3](https://github.com/spring-projects/spring-ai/commit/b6ce7f3e4a7aafe6b9031043f63813dde6e73605)）

> [!quote]- 英文原文
> - Removed all code deprecations ([76bee8c](https://github.com/spring-projects/spring-ai/commit/76bee8ceb2854839f93a6c52876f50bb24219355)) and ([b6ce7f3](https://github.com/spring-projects/spring-ai/commit/b6ce7f3e4a7aafe6b9031043f63813dde6e73605))

**来源**：[Upgrading to 1.0 and 1.1](https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-1-x.html) · Spring AI 2.1.1 · 译于 2026-12-20
