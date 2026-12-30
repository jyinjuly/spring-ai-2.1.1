---
title: 升级到 2.0
source: https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-0.html
source_title: Upgrading to 2.0
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 升级到 2.0（Upgrading to 2.0）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 升级到 2.0.3（Upgrading to 2.0.3）

### 带缓存的提示词 Token 用量（Prompt Token Usage with Caching）

Anthropic 和 Bedrock Converse 现在会在 `Usage.getPromptTokens()` 和 `gen_ai.usage.input_tokens` 观测属性中计入缓存读取（cache read）与缓存写入（cache write）的 token 数，同步与流式响应皆如此。此前，这些值只统计未缓存的输入 token。Anthropic 的 `Usage.getTotalTokens()` 也包含缓存的输入 token；Bedrock 由提供方报告的总数本身就已经包含它们。单独的缓存读取与缓存写入用量字段仍然可用。如果你的应用为了弥补旧行为而手动把缓存 token 加到提示词 token 数中，请移除该调整，以免重复计数。

> [!quote]- 英文原文
> Anthropic and Bedrock Converse now include cache read and cache write tokens in `Usage.getPromptTokens()` and the `gen_ai.usage.input_tokens` observation attribute, for both synchronous and streaming responses. Previously, these values counted only uncached input tokens. Anthropic’s `Usage.getTotalTokens()` also includes the cached input tokens; Bedrock’s provider-reported total already includes them. The separate cache read and cache write usage fields remain available. If your application manually adds cache tokens to the prompt token count to compensate for the previous behavior, remove that adjustment to avoid counting them twice.

### TikaDocumentReader 文本提取上限（TikaDocumentReader Text Extraction Limit）

`TikaDocumentReader` 现在从文档中最多提取 `TikaDocumentReader.DEFAULT_MAX_CHARACTERS`（10,000,000）个字符。此前会将整个文档提取到内存中，因此一次读取占用的内存只受文档大小限制。

> [!quote]- 英文原文
> `TikaDocumentReader` now extracts at most `TikaDocumentReader.DEFAULT_MAX_CHARACTERS` (10,000,000) characters from a document. Previously the whole document was extracted into memory, so the memory used by a read was bounded only by the size of the document.

#### 影响（Impact）

读取文本超过 10,000,000 个字符的文档时，现在会抛出 `IllegalStateException`，而不是返回 `Document`。这大约相当于几千页文本，因此通常的文档不受影响。

> [!quote]- 英文原文
> Reading a document whose text exceeds 10,000,000 characters now throws an `IllegalStateException` instead of returning a `Document`. That is roughly a few thousand pages of text, so typical documents are unaffected.

接收 `ContentHandler` 的构造函数不受影响，因为该处理器仍然控制自己的写入上限。

> [!quote]- 英文原文
> The constructor taking a `ContentHandler` is not affected, as the handler keeps controlling its own write limit.

#### 迁移（Migration）

传入一个显式上限以读取更大的文档，或传入 `-1` 恢复之前的行为。由于提取的文本保存在内存中，只有对来自可信来源的文档，禁用上限才是安全的。

> [!quote]- 英文原文
> Pass an explicit limit to read larger documents, or `-1` to restore the previous behavior. Because the extracted text is held in memory, disabling the limit is only safe for documents from trusted sources.

```java
// Before
new TikaDocumentReader(resource, ExtractedTextFormatter.defaults());

// After, reading documents of up to 50,000,000 characters
new TikaDocumentReader(resource, 50_000_000, ExtractedTextFormatter.defaults());

// After, without any limit
new TikaDocumentReader(resource, -1, ExtractedTextFormatter.defaults());
```

### Typesense 向量存储过滤器值转义加固（Typesense Vector Store Filter Value Escaping Hardened）

`TypesenseFilterExpressionConverter` 不再将过滤器值序列化为 JSON。`filter_by` 语法并不是 JSON：只有反引号才是字符串字面量的定界符，双引号会被当作值的一部分进行匹配，而不是定界符。现在，值会以反引号字面量输出，包含反引号的值会被拒绝，`java.util.Date` 值则以 epoch 毫秒输出。

> [!quote]- 英文原文
> `TypesenseFilterExpressionConverter` no longer serializes filter values as JSON. The `filter_by` grammar is not JSON: only backticks delimit string literals, and a double quote is matched as part of the value rather than as a delimiter. Values are now emitted as backtick literals, values containing a backtick are rejected, and `java.util.Date` values are emitted as epoch milliseconds.

#### 影响（Impact）

- 对于字符串值的过滤器，生成的 `filter_by` 字符串格式发生了变化，改用反引号而不是双引号来界定值：

> [!quote]- 英文原文
> - The generated `filter_by` string for string-valued filters changed format, delimiting values with backticks instead of double quotes:

  ```
  # Before
  metadata.country: "BG"

  # After
  metadata.country: `BG`
  ```

对于不包含反引号、双引号、圆括号、方括号、逗号、`&&` 或 `||` 的值，Typesense 对两种形式的求值结果完全相同，因此除传输格式外，大多数应用不会看到行为变化。在此次变更之前，包含上述任一字符的值会被错误匹配。

* 包含字面反引号字符的过滤器值现在会在转换时被拒绝，并抛出 `IllegalArgumentException`。Typesense 的 `filter_by` 解析器没有针对内嵌反引号的转义机制，因此这类值无法被安全表示，在此次变更之前就已经不可靠。
* 既不是 `Number`、`Boolean` 也不是 `Date` 的值会通过 `String#valueOf` 转换，并以反引号字面量输出。此前这类值会被 JSON 序列化，从而用双引号括起来。例如，枚举过滤器值现在生成 `metadata.day: MONDAY`，而不是 `metadata.day: "MONDAY"`。
* `java.util.Date` 过滤器值现在以 epoch 毫秒输出，与 Typesense 客户端存储这些值时所使用的表示一致：

> [!quote]- 英文原文
> Typesense evaluates both forms identically for values that do not contain a backtick, double quote, parenthesis, square bracket, comma, `&&`, or `||`, so most applications will see no behavior change beyond the wire format. Values containing any of those characters were matched incorrectly before this change.
> * Filter values containing a literal backtick character are now rejected with `IllegalArgumentException` at conversion time. Typesense’s `filter_by` parser has no escape mechanism for an embedded backtick, so such values could not be represented safely and were already unreliable before this change.
> * Values that are neither `Number`, `Boolean` nor `Date` are converted with `String#valueOf` and emitted as backtick literals. Previously such values were JSON-serialized, which quoted them with double quotes. For example, an enum filter value now produces `metadata.day: MONDAY` instead of `metadata.day: "MONDAY"`.
> * `java.util.Date` filter values are now emitted as epoch milliseconds, matching the representation the Typesense client uses when storing them:

  ```
  # Before
  metadata.activationDate: "1970-01-01T00:00:02.000Z"

  # After
  metadata.activationDate: 2000
  ```

在此次变更之前，日期过滤器无法匹配任何文档，因为存储的值是数字，而过滤器却拿它与带引号的字符串比较。

> [!quote]- 英文原文
> Date filters could not match any document before this change, because the stored value is a number while the filter compared against a quoted string.

#### 迁移（Migration）

除非你的应用有以下情况，否则不需要修改代码：

> [!quote]- 英文原文
> No code changes are required unless your application:

- 断言 `TypesenseFilterExpressionConverter#convertExpression()` 生成的精确字符串，例如在测试中。请将预期更新为反引号界定的格式。

- 向以 Typesense 为后端的向量存储的 `SearchRequest.filterExpression()` 传入包含反引号字符的元数据值。请移除或替换反引号，因为这类值不再被接受。

- 针对此前失效的日期过滤做了变通，例如传入数字形式的 epoch 毫秒而不是 `Date`。这类过滤器仍然可用，并且现在可以直接传入 `Date` 值。

> [!quote]- 英文原文
> - Asserts the exact string produced by `TypesenseFilterExpressionConverter#convertExpression()`, for example in tests. Update expectations to the backtick-delimited format.
>
> - Passes metadata values containing a backtick character into `SearchRequest.filterExpression()` for a Typesense-backed vector store. Remove or replace the backtick, as such values are no longer accepted.
>
> - Works around the previously broken date filtering, for example by passing epoch milliseconds as a number instead of a `Date`. Such filters keep working, and `Date` values can now be passed directly.

## 升级到 2.0.2（Upgrading to 2.0.2）

### 文本转语音与转录模型的观测信息（Observations for Text-to-Speech and Transcription Models）

OpenAI 的文本转语音与转录模型、ElevenLabs 的文本转语音模型以及 Stability AI 的图像模型，现在在存在 `ObservationRegistry` 时会报告观测数据（`gen_ai.client.operation`，其中 `gen_ai.operation.name` 为 `text_to_speech`、`transcription` 或 `image`）。配置了 registry 的应用会看到这些调用产生新的指标序列与 span。内容日志处理器默认关闭；参见[[Observability|可观测性]]。

> [!quote]- 英文原文
> The OpenAI text-to-speech and transcription models, the ElevenLabs text-to-speech model and the Stability AI image model now report observations when an `ObservationRegistry` is available (`gen_ai.client.operation` with `gen_ai.operation.name` set to `text_to_speech`, `transcription` or `image`). Applications with a registry will see new metric series and spans for those calls. The content logging handlers are off by default; see [[Observability]].

### Neo4j 聊天记忆存储库（Neo4j Chat Memory Repository）

#### 用正确的属性索引替换过期索引（Stale indexes replaced with correct property indexes）

`Neo4jChatMemoryRepositoryConfig` 创建的索引引用了错误的节点属性，因此始终为空，导致每次会话查找都退化为全标签扫描。

> [!quote]- 英文原文
> The indexes created by `Neo4jChatMemoryRepositoryConfig` were referencing the wrong node properties and were therefore always empty, causing every conversation lookup to fall back to a full label scan.

##### 影响（Impact）

现有部署中存在两个过期索引，它们索引的是没有任何节点携带的属性：

> [!quote]- 英文原文
> Existing deployments have two stale indexes that index properties no node carries:

- `Session.conversationId` 上的 `session_conversation_id_index`（存储库实际查询的是 `Session.id`）

- `Message.index` 上的 `message_index_index`（存储库排序使用的是 `Message.idx`）

> [!quote]- 英文原文
> - `session_conversation_id_index` on `Session.conversationId` (the repository queries `Session.id`)
>
> - `message_index_index` on `Message.index` (the repository orders by `Message.idx`)

启动时会创建两个属性正确的新索引：

> [!quote]- 英文原文
> Two new indexes with the correct properties are created on startup:

- `Session.id` 上的 `session_id_index`

- `Message.idx` 上的 `message_idx_index`

> [!quote]- 英文原文
> - `session_id_index` on `Session.id`
>
> - `message_idx_index` on `Message.idx`

##### 迁移（Migration）

过期索引没有危害，但会浪费空间。升级后请手动删除它们：

> [!quote]- 英文原文
> The stale indexes are harmless but waste space. Remove them manually after upgrading:

```cypher
DROP INDEX session_conversation_id_index IF EXISTS;
DROP INDEX message_index_index IF EXISTS;
```

### `SemanticCacheAdvisor` 的强制作用域解析器（Mandatory Scope Resolver for `SemanticCacheAdvisor`）

`SemanticCacheAdvisor` 现在需要一个 `SemanticCacheScopeResolver`，用于返回每个请求的作用域，例如租户或用户标识符。缓存响应只会在解析到同一作用域的请求之间共享，因此为某个用户生成的响应不会再返回给另一个提出相似问题的用户。参见[[Semantic Caching#缓存作用域（Cache Scope）|缓存作用域]]。

> [!quote]- 英文原文
> `SemanticCacheAdvisor` now requires a `SemanticCacheScopeResolver` that returns the scope of each request, such as a tenant or user identifier. Cached responses are only shared between requests that resolve to the same scope, so a response generated for one user is no longer returned to another user asking a similar question. See [[Semantic Caching#缓存作用域（Cache Scope）|Cache Scope]].

#### 影响（Impact）

- `SemanticCacheAdvisor` 的构造函数将 `SemanticCacheScopeResolver` 作为第二个参数；如果未设置 `scopeResolver`，`SemanticCacheAdvisor.Builder.build()` 会失败。

- 当解析器返回 `null` 或空白字符串时，请求会绕过缓存：既不从缓存读取，也不写入缓存。

- 只有当应用定义了 `SemanticCacheScopeResolver` bean 时，自动配置才会注册 `SemanticCacheAdvisor` bean。

- 作用域取代系统提示词成为隔离边界：系统提示词不同的请求只要处于同一作用域内就会共享缓存响应，除非解析器把系统提示词也纳入作用域。

- 自定义的 `SemanticCache` 实现必须实现上下文哈希相关方法，参见 [[Upgrading to 2.0#SemanticCache 接口变更（SemanticCache Interface Changes）|`SemanticCache` 接口变更]]。

- `SemanticCacheAdvisor` 通过 `SemanticCacheAdvisor.Builder.ttl(Duration)`（或自动配置 advisor 的 `spring.ai.vectorstore.redis.semantic-cache.ttl` 属性）接受一个可选的缓存响应存活时间。若不设置，缓存响应与之前一样永不过期。

- 每个缓存条目存储的上下文哈希现在是作用域的哈希，因此旧版本缓存的条目不会再被返回；你可以用 `SemanticCache.clear()` 清除它们，或者在它们以 TTL 存储的情况下等待其过期。

> [!quote]- 英文原文
> - The `SemanticCacheAdvisor` constructors take a `SemanticCacheScopeResolver` as second argument, and `SemanticCacheAdvisor.Builder.build()` fails if no `scopeResolver` is set.
>
> - When the resolver returns `null` or a blank string, the request bypasses the cache: nothing is read from or written to it.
>
> - The auto-configuration only registers a `SemanticCacheAdvisor` bean when the application defines a `SemanticCacheScopeResolver` bean.
>
> - The scope replaces the system prompt as isolation boundary: requests with different system prompts share cached responses within a scope, unless the resolver includes the system prompt in the scope.
>
> - Custom `SemanticCache` implementations must implement the context hash methods, see [[Upgrading to 2.0#SemanticCache 接口变更（SemanticCache Interface Changes）|`SemanticCache` Interface Changes]].
>
> - `SemanticCacheAdvisor` accepts an optional time-to-live for cached responses through `SemanticCacheAdvisor.Builder.ttl(Duration)`, or the `spring.ai.vectorstore.redis.semantic-cache.ttl` property for the auto-configured advisor. Without it, cached responses never expire, as before.
>
> - The context hash stored with each cache entry is now the hash of the scope, so entries cached by a previous version are no longer returned; remove them with `SemanticCache.clear()` or let them expire if they were stored with a TTL.

#### 迁移（Migration）

提供一个作用域解析器，从可信来源推导作用域，例如由应用根据已认证主体设置的 advisor 参数：

> [!quote]- 英文原文
> Provide a scope resolver deriving the scope from a trusted source, for example an advisor parameter set by the application from the authenticated principal:

```java
SemanticCacheAdvisor cacheAdvisor = SemanticCacheAdvisor.builder()
    .cache(semanticCache)
    .scopeResolver(request -> (String) request.context().get("tenantId"))
    .build();

chatClient.prompt()
    .user(question)
    .advisors(a -> a.param("tenantId", tenantId))
    .call();
```

如果依赖自动配置，请将解析器声明为 bean：

> [!quote]- 英文原文
> When relying on the auto-configuration, declare the resolver as a bean:

```java
@Bean
SemanticCacheScopeResolver semanticCacheScopeResolver() {
    return request -> (String) request.context().get("tenantId");
}
```

若要保留之前的行为——所有用户共享同一个缓存，并按系统提示词隔离——请把系统提示词纳入一个常量作用域，例如 `request → "shared|" + request.prompt().getSystemMessage().getText()`。

> [!quote]- 英文原文
> To keep the previous behavior of a single cache shared by all users and isolated by system prompt, include the system prompt in a constant scope, such as `request → "shared|" + request.prompt().getSystemMessage().getText()`.

### SemanticCache 接口变更（SemanticCache Interface Changes）

`SemanticCacheAdvisor` 通过将作用域的哈希作为上下文哈希传给 `SemanticCache` 来隔离缓存响应。`SemanticCache` 的上下文哈希方法过去是忽略上下文哈希的默认方法，因此未覆盖这些方法的自定义实现会在所有作用域之间共享缓存响应。

> [!quote]- 英文原文
> The `SemanticCacheAdvisor` isolates cached responses by passing the hash of the scope as context hash to the `SemanticCache`. The context hash methods of `SemanticCache` used to be default methods that ignored the context hash, so a custom implementation that did not override them shared cached responses across all scopes.

#### 影响（Impact）

- `set(String query, ChatResponse response, @Nullable String contextHash)` 与 `get(String query, @Nullable String contextHash)` 现在是抽象方法。

- 新的抽象方法 `set(String query, ChatResponse response, @Nullable String contextHash, Duration ttl)` 存储一个在给定存活时间后过期的缓存响应。配置了 TTL 时，`SemanticCacheAdvisor` 会使用它。

- 自定义的 `SemanticCache` 实现若未实现这些方法，将无法再通过编译。`DefaultSemanticCache` 已实现它们；其 TTL 变体要求底层向量存储是 `RedisVectorStore`，否则会抛出 `UnsupportedOperationException`。

> [!quote]- 英文原文
> - `set(String query, ChatResponse response, @Nullable String contextHash)` and `get(String query, @Nullable String contextHash)` are now abstract.
>
> - The new abstract method `set(String query, ChatResponse response, @Nullable String contextHash, Duration ttl)` stores a cached response that expires after the given time-to-live. It is used by the `SemanticCacheAdvisor` when a TTL is configured.
>
> - Custom `SemanticCache` implementations no longer compile until they implement these methods. `DefaultSemanticCache` implements them; its TTL variant requires the underlying vector store to be a `RedisVectorStore` and throws `UnsupportedOperationException` otherwise.

#### 迁移（Migration）

在自定义的 `SemanticCache` 实现中实现这三个方法。将上下文哈希与每个条目一起存储，并只返回使用相同上下文哈希存储的条目：

> [!quote]- 英文原文
> Implement the three methods in custom `SemanticCache` implementations. Store the context hash with each entry and only return entries stored with the same context hash:

```java
@Override
public void set(String query, ChatResponse response, @Nullable String contextHash) {
    // store the entry together with the context hash
}

@Override
public void set(String query, ChatResponse response, @Nullable String contextHash, Duration ttl) {
    // store the entry together with the context hash, expiring after the TTL
}

@Override
public Optional<ChatResponse> get(String query, @Nullable String contextHash) {
    // only match entries stored with the same context hash
}
```

不要在忽略上下文哈希的情况下委托给 `set(String, ChatResponse)` 或 `get(String)`，因为这样会在不同作用域之间共享缓存响应。

> [!quote]- 英文原文
> Do not delegate to `set(String, ChatResponse)` or `get(String)` while ignoring the context hash, as this shares cached responses across scopes.

## 升级到 2.0.1（Upgrading to 2.0.1）

### Redis 聊天记忆存储库自动配置模块重命名（Redis Chat Memory Repository Auto-Configuration Module Renaming）

Redis 聊天记忆自动配置模块已重命名为 `spring-ai-autoconfigure-model-chat-memory-repository-redis`。

> [!quote]- 英文原文
> The Redis chat memory auto-configurations module renamed to `spring-ai-autoconfigure-model-chat-memory-repository-redis`.

#### 影响（Impact）

Redis 聊天记忆自动配置模块的 artifact ID 和配置属性均已变更：

> [!quote]- 英文原文
> The artifact ID and configuration properties of the Redis chat memory auto-configurations module has changed:

- **Artifact：** `spring-ai-autoconfigure-model-chat-memory-redis` → `spring-ai-autoconfigure-model-chat-memory-repository-redis`

- **配置属性：** `spring.ai.chat.memory.redis.` → `spring.ai.chat.memory.repository.redis.`

> [!quote]- 英文原文
> - **Artifact:** `spring-ai-autoconfigure-model-chat-memory-redis` → `spring-ai-autoconfigure-model-chat-memory-repository-redis`
>
> - **Configuration properties:** `spring.ai.chat.memory.redis.` → `spring.ai.chat.memory.repository.redis.`

#### 迁移（Migration）

- 更新 Maven/Gradle 依赖，使用新的 artifact ID：

> [!quote]- 英文原文
> - Update your Maven/Gradle dependencies to use the new artifact ID:

```xml
<!-- Before -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-model-chat-memory-redis</artifactId>
</dependency>

<!-- After -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-model-chat-memory-repository-redis</artifactId>
</dependency>
```

- 更新配置属性，使用新的前缀：

> [!quote]- 英文原文
> - Update your configuration properties to use the new prefix:

  ```properties
  # Before
  spring.ai.chat.memory.redis.*=xxx

  # After
  spring.ai.chat.memory.repository.redis.*=xxx
  ```

#### 平滑过渡（Smooth Transition）

新模块为已弃用的模块提供了平滑过渡：

> [!quote]- 英文原文
> The new module provides a smooth transition from the deprecated module:

- 已弃用的 `spring-ai-autoconfigure-model-chat-memory-redis` 模块仍然存在，并通过传递依赖依赖于新模块，因此已有的依赖无需修改即可继续工作。

- 已弃用的 `RedisChatMemoryProperties`（`spring.ai.chat.memory.redis`）会把每个属性委托给当前的 `RedisChatMemoryRepositoryProperties`（`spring.ai.chat.memory.repository.redis`），这与本页后面 `.options` 弃用所采用的委托机制相同，因此已有的属性配置可以继续工作。

> [!quote]- 英文原文
> - The deprecated `spring-ai-autoconfigure-model-chat-memory-redis` module still exists and depends on the new module via a transitive dependency, so existing dependencies continue to work without changes.
>
> - The deprecated `RedisChatMemoryProperties` (`spring.ai.chat.memory.redis`) delegates every property to the current `RedisChatMemoryRepositoryProperties` (`spring.ai.chat.memory.repository.redis`), the same delegation mechanism used for the `.options` deprecation further down in this page, so existing property configurations continue to work.

> [!note] 说明
> 已弃用的模块和旧配置前缀将在未来的版本中移除。

> [!quote]- 英文原文
> Both the deprecated module and the legacy configuration prefix will be removed in a future release.

### Mistral AI 审核类别重构（Mistral AI Moderation Categories Restructured）

Mistral AI 审核模型已从 `mistral-moderation-2411`（已于 2026 年 6 月 30 日退役）迁移到 `mistral-moderation-2603`。作为此次迁移的一部分，原先单一的 `dangerousAndCriminalContent` 类别拆分为两个不同的类别：`dangerous` 和 `criminal`。此外还新增了 `jailbreaking` 类别。

> [!quote]- 英文原文
> The Mistral AI moderation model has migrated from `mistral-moderation-2411` (retired June 30, 2026) to `mistral-moderation-2603`. As part of this migration, the single `dangerousAndCriminalContent` category has been split into two distinct categories: `dangerous` and `criminal`. A new `jailbreaking` category has also been added.

#### 影响（Impact）

`Categories` 和 `CategoryScores` 上的以下方法已弃用，将在未来的版本中移除：

> [!quote]- 英文原文
> The following methods on `Categories` and `CategoryScores` are deprecated and will be removed in a future release:

- `Categories.isDangerousAndCriminalContent()`

- `Categories.Builder.dangerousAndCriminalContent(boolean)`

- `CategoryScores.getDangerousAndCriminalContent()`

- `CategoryScores.Builder.dangerousAndCriminalContent(double)`

> [!quote]- 英文原文
> - `Categories.isDangerousAndCriminalContent()`
>
> - `Categories.Builder.dangerousAndCriminalContent(boolean)`
>
> - `CategoryScores.getDangerousAndCriminalContent()`
>
> - `CategoryScores.Builder.dangerousAndCriminalContent(double)`

#### 迁移（Migration）

请将已弃用的 `dangerousAndCriminalContent` 方法的用法替换为新的 `criminal` 和 `dangerous` 对应方法：

> [!quote]- 英文原文
> Replace usages of the deprecated `dangerousAndCriminalContent` methods with the new `criminal` and `dangerous` equivalents:

```java
// Before
boolean flagged = categories.isDangerousAndCriminalContent();
double score = categoryScores.getDangerousAndCriminalContent();

Categories categories = Categories.builder()
    .dangerousAndCriminalContent(true)
    .build();

// After
boolean flagged = categories.isCriminal() || categories.isDangerous();
double score = categoryScores.getCriminal() + categoryScores.getDangerous();

Categories categories = Categories.builder()
    .criminal(true)
    .dangerous(true)
    .build();
```

你也可以检查新增的 `jailbreaking` 类别，它没有之前的对应项：

> [!quote]- 英文原文
> You can also check the new `jailbreaking` category, which has no prior equivalent:

```java
boolean jailbreakAttempt = categories.isJailbreaking();
double jailbreakScore = categoryScores.getJailbreaking();
```

### Mistral AI 聊天模型枚举已更新（Mistral AI Chat Model Enumeration Updated）

`MistralAiApi.ChatModel` 已更新，以跟进 Mistral AI 的[当前模型阵容](https://docs.mistral.ai/models/overview#legacy-models)。此前有若干常量指向 Mistral AI 后来已退役的模型。

> [!quote]- 英文原文
> `MistralAiApi.ChatModel` has been updated to track Mistral AI’s [current model lineup](https://docs.mistral.ai/models/overview#legacy-models). Several constants pointed to models that Mistral AI has since retired.

#### 影响（Impact）

- `ChatModel.MAGISTRAL_MEDIUM`、`ChatModel.MAGISTRAL_SMALL`、`ChatModel.DEVSTRAL` 和 `ChatModel.OPEN_MISTRAL_NEMO` 已被移除。它们指向的模型（`magistral-medium-latest`、`magistral-small-latest`、`devstral-latest`、`open-mistral-nemo`）均已超过退役日期，因此引用这些常量的代码将无法再通过编译。

- `ChatModel.MISTRAL_SMALL` 现在指向 `mistral-small-2603`（之前是 `mistral-small-latest`）。

- `ChatModel.MISTRAL_MEDIUM` 现在指向 `mistral-medium-3-5`（之前是 `mistral-medium-latest`）。

- `ChatModel.MISTRAL_LARGE` 现在同样指向 `mistral-medium-3-5`。Mistral Large 已退役，Mistral AI 推荐用 Mistral Medium 3.5 作为替代；保留 `MISTRAL_LARGE` 仅是为了向后兼容。

> [!quote]- 英文原文
> - `ChatModel.MAGISTRAL_MEDIUM`, `ChatModel.MAGISTRAL_SMALL`, `ChatModel.DEVSTRAL` and `ChatModel.OPEN_MISTRAL_NEMO` have been removed. The models they pointed to (`magistral-medium-latest`, `magistral-small-latest`, `devstral-latest`, `open-mistral-nemo`) have all passed their retirement dates, so code referencing these constants will no longer compile.
>
> - `ChatModel.MISTRAL_SMALL` now targets `mistral-small-2603` (previously `mistral-small-latest`).
>
> - `ChatModel.MISTRAL_MEDIUM` now targets `mistral-medium-3-5` (previously `mistral-medium-latest`).
>
> - `ChatModel.MISTRAL_LARGE` now targets `mistral-medium-3-5` as well. Mistral Large has been retired, and Mistral AI recommends Mistral Medium 3.5 as its replacement; `MISTRAL_LARGE` is kept only as an alias for backward compatibility.

#### 迁移（Migration）

将任何对已移除常量的引用替换为受支持的模型：

> [!quote]- 英文原文
> Replace any reference to a removed constant with a supported model:

```java
// Before
String model = MistralAiApi.ChatModel.MAGISTRAL_MEDIUM.getValue();

// After
String model = MistralAiApi.ChatModel.MISTRAL_MEDIUM.getValue();
```

如果你依赖 Magistral 的推理（“thinking”）输出，请改用 `MistralAiApi.ChatCompletionRequest.ReasoningEffort` 搭配 `MISTRAL_SMALL` 或 `MISTRAL_MEDIUM`。

> [!quote]- 英文原文
> If you relied on Magistral’s reasoning ("thinking") output, use `MistralAiApi.ChatCompletionRequest.ReasoningEffort` together with `MISTRAL_SMALL` or `MISTRAL_MEDIUM` instead.

### MCP 工具异常处理（MCP Tool Exception Handling）

#### 变更：`@McpTool` 的异常处理现在与 `@Tool` 一致（Changed: `@McpTool` Exception Handling Now Mirrors `@Tool`）

`@McpTool` 注解的服务器方法的异常处理契约已与 `@Tool` 对齐。此前，`@McpTool` 方法抛出的所有异常——包括已声明的受检异常、`Error` 子类型以及协议级的 `McpError`——都会被捕获并静默转换为一个错误 `CallToolResult`，然后传给模型。从 2.0.1 开始，异常分发遵循与 `@Tool` 相同的基于类型的规则：

> [!quote]- 英文原文
> The exception-handling contract for `@McpTool`-annotated server methods has been aligned with `@Tool`. Previously, all exceptions thrown by an `@McpTool` method — including declared checked exceptions, `Error` subtypes, and protocol-level ``McpError`s — were caught and silently converted into an error `CallToolResult`` that was passed to the model. Starting with 2.0.1, exception dispatch follows the same type-based rule used by `@Tool`:

| 异常类型 | 行为 |
| --- | --- |
| `RuntimeException`（不是 `McpError`） | 转换为错误 `CallToolResult` 并传给模型 |
| 已声明的受检异常 | 以 `UndeclaredThrowableException` 向上抛出——硬失败，永远不会到达模型 |
| `Error` 子类型 | 原样向上抛出——硬失败 |
| `McpError` | 原样向上抛出——硬失败（协议级信号，例如 URL elicitation） |

> [!quote]- 英文原文
> | Exception type | Behaviour |
> | --- | --- |
> | `RuntimeException` (not `McpError`) | Converted to an error `CallToolResult` and passed to the model |
> | Declared checked exception | Bubbles up as `UndeclaredThrowableException` — hard failure, never reaches the model |
> | `Error` subtype | Bubbles up unchanged — hard failure |
> | `McpError` | Bubbles up unchanged — hard failure (protocol-level signal, e.g. URL elicitation) |

##### 影响（Impact）

若有 `@McpTool` 方法故意抛出受检异常或 `Error` 来表示问题，并期望该异常以错误消息的形式传给模型，那么现在该异常会直接向外传播。

> [!quote]- 英文原文
> `@McpTool` methods that intentionally threw a checked exception or `Error` to signal a problem, expecting the exception to be conveyed to the model as an error message, will now propagate the exception instead.

##### 迁移（Migration）

如果你的 `@McpTool` 方法抛出受检异常或 `Error`，并且希望模型看到错误消息，请在抛出前于方法体内将其转换为 `RuntimeException`（或其子类）：

> [!quote]- 英文原文
> If your `@McpTool` method throws a checked exception or `Error` and you want the model to see an error message, convert it to a `RuntimeException` (or a subclass) in the method body before throwing:

```java
// Before — checked exception was silently converted to an error result
@McpTool(description = "Look up an order")
public String lookupOrder(String orderId) throws NotFoundException {
    throw new NotFoundException("Order not found: " + orderId);
}

// After — wrap in RuntimeException to convey error to model,
//         or remove the checked-exception declaration and let it propagate
@McpTool(description = "Look up an order")
public String lookupOrder(String orderId) {
    throw new RuntimeException("Order not found: " + orderId); // reaches model as error result
}
```

如果你希望受检异常成为硬失败，则无需修改——默认情况下它已经会以 `UndeclaredThrowableException` 向上抛出。

> [!quote]- 英文原文
> If you want a checked exception to be a hard failure, no change is needed — it already bubbles up as an `UndeclaredThrowableException` by default.

#### 已弃用：`toolCallExceptionClass` 构造函数参数（Deprecated: `toolCallExceptionClass` Constructor Parameter）

以下类上的 `toolCallExceptionClass` 参数已弃用，将在 2.1.0 中移除。它在运行时会被忽略——异常分发现在基于类型，而非基于类。

> [!quote]- 英文原文
> The `toolCallExceptionClass` parameter on the following classes is deprecated and will be removed in 2.1.0. It is ignored at runtime — exception dispatch is now type-based, not class-based.

- `SyncMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`

- `AsyncMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`

- `SyncStatelessMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`

- `AsyncStatelessMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`

- `AbstractMcpToolProvider.doGetToolCallException()`

> [!quote]- 英文原文
> - `SyncMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`
>
> - `AsyncMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`
>
> - `SyncStatelessMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`
>
> - `AsyncStatelessMcpToolMethodCallback(ReturnMode, Method, Object, Class<? extends Throwable>)`
>
> - `AbstractMcpToolProvider.doGetToolCallException()`

##### 迁移（Migration）

请使用三参数构造函数。`toolCallExceptionClass` 参数虽然仍被接受，但已不再有任何效果：

> [!quote]- 英文原文
> Use the three-argument constructors. The `toolCallExceptionClass` argument is accepted but no longer has any effect:

```java
// Before
new SyncMcpToolMethodCallback(ReturnMode.TEXT, method, provider, Exception.class);

// After
new SyncMcpToolMethodCallback(ReturnMode.TEXT, method, provider);
```

### 工具调用（Tool Calling）

#### 新增：工具调用上限（New: Tool Call Limits）

`DefaultToolCallingManager` 现在会限制每轮的工具调用次数——每个工具的上限为 `DefaultToolCallingManager.DEFAULT_MAX_CALLS_PER_TOOL`（40），总体上限定为 `DEFAULT_MAX_TOTAL_TOOL_CALLS`（150）——而此前完全没有限制。

> [!quote]- 英文原文
> `DefaultToolCallingManager` now caps tool calls per turn — `DefaultToolCallingManager.DEFAULT_MAX_CALLS_PER_TOOL` (40) per tool, `DEFAULT_MAX_TOTAL_TOOL_CALLS` (150) overall — where previously there was no limit at all.

大多数应用不会注意到这一变化，因为这些默认值相当宽松。如果确有合法负载超出了这些限制，可以通过 `ToolCallingManager.builder().maxCallsPerTool(…)` / `.unlimitedCallsPerTool()`（或 `spring.ai.tools.limits.*` 属性）提高或取消该限制。参见[[Tool Specification Reference#工具调用限制（Tool Call Limits）|工具调用上限]]。

> [!quote]- 英文原文
> Most applications won’t notice, since these defaults are generous. If a legitimate workload exceeds them, raise or disable the limit via `ToolCallingManager.builder().maxCallsPerTool(…​)` / `.unlimitedCallsPerTool()` (or the `spring.ai.tools.limits.*` properties). See [[Tool Specification Reference#工具调用限制（Tool Call Limits）|Tool Call Limits]].

#### 变更：`ToolCallingAdvisor` 的用量现在跨整个循环累加（Changed: `ToolCallingAdvisor` Usage Now Accumulated Across the Loop）

`ToolCallingAdvisor` 现在会把工具调用循环中每一次内部模型调用的 token 用量累加起来，而不是只在最终的 `ChatClientResponse` 上暴露最后一次调用的 `Usage`。在工具调用交互之后断言某个精确 `Usage`/token 数的代码或测试，现在会看到更高的、累计后的值。无需更改 API。

> [!quote]- 英文原文
> `ToolCallingAdvisor` now composes token usage across every internal model call in the tool-calling loop, instead of exposing only the last call’s `Usage` on the final `ChatClientResponse`. Code or tests asserting an exact `Usage`/token count after a tool-calling exchange will observe higher, now-cumulative values. No API changes are required.

### OpenAI（OpenAI）

#### 变更：工具调用严格模式现在默认为 `false`（Changed: Tool Calling Strict Mode Now Defaults to `false`）

`OpenAiChatModel` 不再默认将工具 schema 设为 `strict(true)`。`JsonSchemaGenerator` 会从 `required` 中省略可选参数，而不是采用 OpenAI 严格模式所要求的可空类型模式，因此在旧的默认设置下，任何带有可选参数的工具都会被 OpenAI 以 400 错误拒绝。

> [!quote]- 英文原文
> `OpenAiChatModel` no longer defaults tool schemas to `strict(true)`. `JsonSchemaGenerator` omits optional parameters from `required` instead of using the nullable-type pattern OpenAI’s strict mode requires, so any tool with an optional parameter was rejected by OpenAI with a 400 error under the old default.

##### 影响（Impact）

依赖隐式 `strict(true)` 默认值的工具，现在除非显式请求，否则会以非严格模式发送。这只会影响 OpenAI 自身的 schema 遵循性检查；工具的执行与结果均不受影响。

> [!quote]- 英文原文
> Tools that relied on the implicit `strict(true)` default are now sent as non-strict unless requested explicitly. This only affects OpenAI’s own schema-adherence check; tool execution and results are unchanged.

##### 迁移（Migration）

通过 `OpenAiChatOptions#strict(true)` 重新启用。启用后，可选参数会自动扩展为可空类型并被回填到 `required` 中，使 schema 仍然符合 OpenAI 严格模式的约定：

> [!quote]- 英文原文
> Opt back in via `OpenAiChatOptions#strict(true)`. When enabled, optional parameters are automatically widened to nullable types and backfilled into `required` so the schema still satisfies OpenAI’s strict-mode contract:

```java
OpenAiChatOptions options = OpenAiChatOptions.builder()
    .strict(true)
    .build();
```

#### 变更：`OpenAiAudioSpeechModel` 的流式输出现在发出真正的音频数据块（Changed: `OpenAiAudioSpeechModel` Streaming Now Emits Real Audio Chunks）

`OpenAiAudioSpeechModel.stream(TextToSpeechPrompt)` 以前会缓冲整个响应，并将其作为单个 `Flux` 元素发出。现在它会向 OpenAI 请求 `stream_format=audio`，并在音频数据块到达时逐个发出。

> [!quote]- 英文原文
> `OpenAiAudioSpeechModel.stream(TextToSpeechPrompt)` previously buffered the entire response and emitted it as a single `Flux` element. It now requests `stream_format=audio` from OpenAI and emits chunks as they arrive.

##### 影响（Impact）

如果某段代码假定第一个元素就是完整音频，因而只消费 `Flux` 的第一个元素（例如通过 `blockFirst()`），那么现在它只会得到第一个数据块。

> [!quote]- 英文原文
> Code that consumed only the first element of the `Flux` (e.g. via `blockFirst()`), assuming it held the complete audio, now gets only the first chunk.

##### 迁移（Migration）

请把所有发出的数据块拼接起来，而不是只取第一个元素。完整示例参见[[Audio Models Text to Speech#以阻塞式 `InputStream` 消费流（Consuming the Stream as a Blocking InputStream）|桥接流式响应]]。

> [!quote]- 英文原文
> Concatenate every emitted chunk instead of taking the first element. See [[Audio Models Text to Speech#以阻塞式 `InputStream` 消费流（Consuming the Stream as a Blocking InputStream）|Bridging a Streaming Response]] for a complete example.

### TranscriptionModel 现在继承 StreamingTranscriptionModel（TranscriptionModel Now Extends StreamingTranscriptionModel）

`TranscriptionModel` 现在继承 `StreamingTranscriptionModel`，使流式转录成为每个转录模型的一等能力。

> [!quote]- 英文原文
> `TranscriptionModel` now extends `StreamingTranscriptionModel`, making streaming transcription a first-class capability of every transcription model.

`StreamingTranscriptionModel` 提供了一个默认的 `stream(AudioTranscriptionPrompt)` 实现，返回 `Flux.error(new UnsupportedOperationException(…))`，因此现有的自定义 `TranscriptionModel` 实现无需改动即可继续编译。

> [!quote]- 英文原文
> `StreamingTranscriptionModel` provides a default `stream(AudioTranscriptionPrompt)` implementation that returns `Flux.error(new UnsupportedOperationException(…​))`, so existing custom implementations of `TranscriptionModel` continue to compile without changes.

#### 影响（Impact）

对未覆盖该方法的自定义实现调用 `stream()`，将返回一个发出 `UnsupportedOperationException` 的 `Flux`。

> [!quote]- 英文原文
> Calling `stream()` on a custom implementation that does not override it will return a `Flux` that emits an `UnsupportedOperationException`.

#### 迁移（Migration）

如果你的自定义 `TranscriptionModel` 需要支持流式转录，请覆盖 `stream(AudioTranscriptionPrompt)` 方法。你可以提供原生的流式实现，也可以把同步 `call()` 的结果包装成只包含一个元素的 `Flux`：

> [!quote]- 英文原文
> If your custom `TranscriptionModel` needs to support streaming transcription, override the `stream(AudioTranscriptionPrompt)` method. You can provide a native streaming implementation, or wrap the synchronous `call()` result in a single-element `Flux`:

```java
public class CustomTranscriptionModel implements TranscriptionModel {

    @Override
    public AudioTranscriptionResponse call(AudioTranscriptionPrompt prompt) {
        // ...
    }

    @Override
    public Flux<AudioTranscriptionResponse> stream(AudioTranscriptionPrompt prompt) {
        // Wrap the synchronous call result as a single-element Flux
        return Flux.just(call(prompt));
    }
}
```

如果不需要流式，则无需任何操作——会自动继承默认实现。

> [!quote]- 英文原文
> If streaming is not needed, no action is required — the default implementation is inherited automatically.

### Media Builder：类型化的 `data()` 重载取代 `data(Object)`（Media Builder: Typed `data()` Overloads Replace `data(Object)`）

`Media.Builder.data(Object)` 已被类型化重载取代：`data(byte[])`、`data(String)`、`data(URI)`、`data(URL)` 和 `data(Resource)`。

> [!quote]- 英文原文
> `Media.Builder.data(Object)` has been replaced with typed overloads: `data(byte[])`, `data(String)`, `data(URI)`, `data(URL)`, and `data(Resource)`.

#### 影响（Impact）

如果调用 `.data(…)` 时所传参数的静态类型是 `Object`，代码将无法再通过编译——因为没有匹配的重载。

> [!quote]- 英文原文
> Code that calls `.data(…​)` with an argument whose static type is `Object` no longer compiles — there is no matching overload.

#### 迁移（Migration）

在调用 `.data(…)` 之前先将参数收窄为具体类型：

> [!quote]- 英文原文
> Narrow to the concrete type before calling `.data(…​)`:

```java
// Before
Object data = getMediaData();
Media.builder().mimeType(mimeType).data(data).build();

// After
Object data = getMediaData();
if (data instanceof byte[] bytes) {
    Media.builder().mimeType(mimeType).data(bytes).build();
}
else if (data instanceof String s) {
    Media.builder().mimeType(mimeType).data(s).build();
}
```

### 工具解析回退默认禁用（Tool Resolution Fallback Disabled by Default）

用于解析并执行已注册为 bean 但未附加到请求上的工具的回退机制，现在默认禁用。此前，当模型返回了一个针对未附加到该请求的工具的工具调用时，`DefaultToolCallingManager` 会回退到应用范围的 `ToolCallbackResolver`（由应用上下文中的所有 `ToolCallback` bean 支持）并执行解析到的工具。从 2.0.1 开始，只有通过 `.tools(…)`、`.defaultTools(…)` 或 `ToolCallingChatOptions.toolCallbacks(…)` 附加到请求上的工具，才能为该请求执行。

> [!quote]- 英文原文
> The fallback that resolves and executes tools registered as beans, but not attached to a request has been disabled by default. Previously, when the model returned a tool call for a tool that was not attached to the request, `DefaultToolCallingManager` fell back to the application-wide `ToolCallbackResolver` (backed by every `ToolCallback` bean in the application context) and executed the resolved tool. Starting with 2.0.1, the tools attached to a request — via `.tools(…​)`, `.defaultTools(…​)`, or `ToolCallingChatOptions.toolCallbacks(…​)` — are the only tools that can be executed for that request.

若要恢复之前的行为，请重新启用解析回退：

> [!quote]- 英文原文
> To restore the previous behavior, re-enable the resolution fallback:

```properties
spring.ai.tools.resolution.fallback.enabled=true
```

直接构造 `ToolCallingManager` 时，请改用 builder 上的开关：

> [!quote]- 英文原文
> When constructing a `ToolCallingManager` directly, use the builder switch instead:

```java
ToolCallingManager toolCallingManager = ToolCallingManager.builder()
    .toolCallbackResolver(toolCallbackResolver)
    .resolutionFallbackEnabled(true) // default is false
    .build();
```

详情参见[[Tool Specification Reference#工具解析（Tool Resolution）|工具解析]]。

> [!quote]- 英文原文
> See [[Tool Specification Reference#工具解析（Tool Resolution）|Tool Resolution]] for details.

## 升级到 2.0.0（Upgrading to 2.0.0）

本节涵盖从 Spring AI 1.1.x 升级到 2.0.0 时的所有破坏性变更与迁移步骤。

> [!quote]- 英文原文
> This section covers all breaking changes and migration steps when upgrading from Spring AI 1.1.x to 2.0.0.

### Advisors（Advisors）

#### `spring-ai-advisors-vector-store` 重命名为 `spring-ai-vector-store-advisor`（`spring-ai-advisors-vector-store` renamed to `spring-ai-vector-store-advisor`）

`spring-ai-advisors-vector-store` 模块已重命名为 `spring-ai-vector-store-advisor`，以更好地与其他 Spring AI 模块的命名约定保持一致。

> [!quote]- 英文原文
> The `spring-ai-advisors-vector-store` module has been renamed to `spring-ai-vector-store-advisor` to better align with the naming conventions of other Spring AI modules.

#### 新增：`ToolSearchToolCallingAdvisor` 自动配置与 starter（New: `ToolSearchToolCallingAdvisor` Auto-Configuration and Starter）

现在提供了 Spring Boot 自动配置（`spring-ai-autoconfigure-tool-search-advisor`）及配套的 starter（`spring-ai-starter-tool-search-advisor`）。启用后，`ToolSearchToolCallingAdvisor` 会替换自动配置的 `ChatClient` 中的默认 `ToolCallingAdvisor`，把每次调用发送给 LLM 的工具定义限制为仅最相关的那些（通过关键词或语义搜索）。

> [!quote]- 英文原文
> A Spring Boot auto-configuration (`spring-ai-autoconfigure-tool-search-advisor`) and matching starter (`spring-ai-starter-tool-search-advisor`) are now available. When enabled, `ToolSearchToolCallingAdvisor` replaces the default `ToolCallingAdvisor` in the auto-configured `ChatClient`, limiting the tool definitions sent to the LLM per call to only the most relevant ones (via keyword or semantic search).

添加该 starter 并设置以下属性即可启用：

> [!quote]- 英文原文
> Opt in by adding the starter and setting the property:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-tool-search-advisor</artifactId>
</dependency>
```

  ```properties
  spring.ai.chat.client.tool-search-advisor.enabled=true

  # Choose the index type: regex (default), lucene, or vector
  spring.ai.chat.client.tool-search-advisor.tool-index-type=regex
  ```

`regex` 索引不需要额外的依赖。`lucene` 索引需要 classpath 上有 `org.apache.lucene:lucene-core`。`vector` 索引需要一个 `VectorStore` bean（classpath 上有 `spring-ai-vector-store`）。

> [!quote]- 英文原文
> The `regex` index requires no additional dependencies. The `lucene` index requires `org.apache.lucene:lucene-core` on the classpath. The `vector` index requires a `VectorStore` bean (`spring-ai-vector-store` on the classpath).

#### 变更：`Advisor.DEFAULT_CHAT_MEMORY_PRECEDENCE_ORDER` 的默认值（Changed: `Advisor.DEFAULT_CHAT_MEMORY_PRECEDENCE_ORDER` default value）

`Advisor.DEFAULT_CHAT_MEMORY_PRECEDENCE_ORDER` 从 `Ordered.HIGHEST_PRECEDENCE + 1000` 改为 `Ordered.HIGHEST_PRECEDENCE + 200`，把记忆 advisor 的默认顺序放到 `ToolCallingAdvisor`（`HIGHEST_PRECEDENCE + 300`）的*外侧*。

> [!quote]- 英文原文
> `Advisor.DEFAULT_CHAT_MEMORY_PRECEDENCE_ORDER` changed from `Ordered.HIGHEST_PRECEDENCE + 1000` to `Ordered.HIGHEST_PRECEDENCE + 200`, placing memory advisors at their default order *outside* the `ToolCallingAdvisor` (`HIGHEST_PRECEDENCE + 300`).

`ToolCallingAdvisor` 现在默认在内部跨工具调用迭代管理对话历史。记忆 advisor 只存储最终的 user/assistant 交互，绝不会把工具调用消息写入 `ChatMemoryRepository`。这是正确的默认行为，因为大多数存储库实现不支持这些消息类型。

> [!quote]- 英文原文
> The `ToolCallingAdvisor` now manages conversation history internally across tool-call iterations by default. The memory advisor only stores the final user/assistant exchange, never writing tool-call messages to the `ChatMemoryRepository`. This is the correct default because most repository implementations do not support those message types.

如果你需要记忆位于循环*内部*（例如使用 `InMemoryChatMemoryRepository`），请显式把 advisor 的顺序设置在 `ToolCallingAdvisor.DEFAULT_ORDER` 之上，并调用 `.disableInternalConversationHistory()`：

> [!quote]- 英文原文
> If you need memory *inside* the loop (e.g. with `InMemoryChatMemoryRepository`), explicitly set the advisor order above `ToolCallingAdvisor.DEFAULT_ORDER` and call `.disableInternalConversationHistory()`:

```java
var toolCallingAdvisor = ToolCallingAdvisor.builder()
    .disableInternalConversationHistory()
    .build();
var chatMemoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory)
    .advisorOrder(Ordered.HIGHEST_PRECEDENCE + 400)
    .build();
```

> [!tip] 提示
> 自 2.1.0 起，[[Session API|会话记忆]] 取代了 `ChatMemory`：它会保留工具调用消息，默认在工具循环内部运行，并基于能感知轮次的对话视图构建每个提示词。参见[[Chat Memory to Session Memory|迁移到会话记忆]]。

> [!quote]- 英文原文
> Since 2.1.0, [[Session API|session memory]] replaces `ChatMemory`: it keeps tool-call messages, runs inside the tool loop by default, and builds each prompt from a turn-aware view of the conversation. See [[Chat Memory to Session Memory|Migrating to Session Memory]].

### 工具调用（Tool Calling）

#### 移除：`ToolCallingChatOptions` 中的 `internalToolExecutionEnabled`（Removed: `internalToolExecutionEnabled` from `ToolCallingChatOptions`）

`internalToolExecutionEnabled` 选项已从 `ToolCallingChatOptions` 以及所有特定于提供方的 `ChatOptions` 类（例如 `OpenAiChatOptions`、`AnthropicChatOptions`）中移除。对应的 Spring Boot 配置属性 `spring.ai.<provider>.chat.internal-tool-execution-enabled` 也已移除。

> [!quote]- 英文原文
> The `internalToolExecutionEnabled` option has been removed from `ToolCallingChatOptions` and all provider-specific `ChatOptions` classes (e.g. `OpenAiChatOptions`, `AnthropicChatOptions`). The corresponding Spring Boot configuration property `spring.ai.<provider>.chat.internal-tool-execution-enabled` has also been removed.

##### 影响（Impact）

为选择用户控制的工具执行而设置 `.internalToolExecutionEnabled(false)` 的代码将无法再编译。显式启用内部循环的 `.internalToolExecutionEnabled(true)` 调用也将无法再编译，而且它原本代表的行为已不复存在——所有 `ChatModel` 实现都已移除按模型进行的内部工具执行。

> [!quote]- 英文原文
> Code that sets `.internalToolExecutionEnabled(false)` to opt into user-controlled tool execution will no longer compile. Code that sets `.internalToolExecutionEnabled(true)` (explicitly enabling the internal loop) will no longer compile, and the behaviour it implied no longer exists — per-model internal tool execution has been removed from all `ChatModel` implementations.

##### 迁移（Migration）

移除所有对 `.internalToolExecutionEnabled(…)` 的调用。推荐的做法是：

> [!quote]- 英文原文
> Remove all calls to `.internalToolExecutionEnabled(…​)`. The recommended approaches are:

- **通过 `ChatClient` 使用 `ToolCallingAdvisor`**（推荐）——存在工具时会自动注册；无需任何标志。

- **直接通过 `ChatModel` 实现用户控制的循环**——直接调用 `ChatModel` 而不使用 `ToolCallingAdvisor`。工具调用不会被自动执行；请自行检查 `chatResponse.hasToolCalls()`，并使用 `ToolCallingManager` 驱动循环。

> [!quote]- 英文原文
> - **`ToolCallingAdvisor` via `ChatClient`** (recommended) — auto-registered when tools are present; no flag needed.
>
> - **User-controlled loop via `ChatModel` directly** — simply invoke `ChatModel` without `ToolCallingAdvisor`. Tool calls will not be executed automatically; check `chatResponse.hasToolCalls()` yourself and drive the loop with `ToolCallingManager`.

```java
// Before
ChatOptions options = ToolCallingChatOptions.builder()
    .toolCallbacks(ToolCallbacks.from(new MyTools()))
    .internalToolExecutionEnabled(false)   // <-- remove this line
    .build();

// After
ChatOptions options = ToolCallingChatOptions.builder()
    .toolCallbacks(ToolCallbacks.from(new MyTools()))
    .build();
```

#### 移除：`ToolExecutionEligibilityPredicate` 与 `DefaultToolExecutionEligibilityPredicate`（Removed: `ToolExecutionEligibilityPredicate` and `DefaultToolExecutionEligibilityPredicate`）

`ToolExecutionEligibilityPredicate`（此前自 2.0.0 起已弃用）及其默认实现 `DefaultToolExecutionEligibilityPredicate` 已被移除。这些接口把基于选项的策略检查（`internalToolExecutionEnabled`）与响应检查（`hasToolCalls()`）结合在一起。由于基于选项的标志已移除，在 `ChatModel` 层面没有替代方案。

> [!quote]- 英文原文
> `ToolExecutionEligibilityPredicate` (previously deprecated since 2.0.0) and its default implementation `DefaultToolExecutionEligibilityPredicate` have been removed. These interfaces combined an options-based policy check (`internalToolExecutionEnabled`) with a response check (`hasToolCalls()`). Since the options-based flag is gone, there is no replacement at the `ChatModel` level.

##### 迁移（Migration）

如果你实现了 `ToolExecutionEligibilityPredicate` 来定制何时触发工具执行，请迁移到 `ToolExecutionEligibilityChecker`（见下文），并将其提供给 `ToolCallingAdvisor`。

> [!quote]- 英文原文
> If you implemented `ToolExecutionEligibilityPredicate` to customize when tool execution fires, migrate to `ToolExecutionEligibilityChecker` (see below) and supply it to `ToolCallingAdvisor`.

#### 新增：`ToolCallingAdvisor` 中的 `ToolExecutionEligibilityChecker`（New: `ToolExecutionEligibilityChecker` in `ToolCallingAdvisor`）

`ToolExecutionEligibilityChecker`（`Function<ChatResponse, Boolean>`）现在可以在 `ToolCallingAdvisor.Builder` 上设置，用于定制工具调用循环何时继续迭代。默认值为 `chatResponse → chatResponse != null && chatResponse.hasToolCalls()`。

> [!quote]- 英文原文
> `ToolExecutionEligibilityChecker` (`Function<ChatResponse, Boolean>`) can now be set on `ToolCallingAdvisor.Builder` to customize when the tool-call loop iterates. The default is `chatResponse → chatResponse != null && chatResponse.hasToolCalls()`.

这是用于提供方特定的停止原因逻辑的扩展点（例如，在检查是否存在工具调用的同时再检查结束原因）：

> [!quote]- 英文原文
> This is the extension point for provider-specific stop-reason logic (e.g. checking a finish reason in addition to tool-call presence):

```java
ToolCallingAdvisor advisor = ToolCallingAdvisor.builder()
    .toolExecutionEligibilityChecker(response ->
        response != null && response.hasToolCalls()
            && !"stop".equals(response.getResult().getMetadata().getFinishReason()))
    .build();
```

Spring Boot 用户可以提供一个 `ToolExecutionEligibilityChecker` bean；自动配置的 `ToolCallingAdvisor.Builder` 会自动拾取它：

> [!quote]- 英文原文
> Spring Boot users can provide a `ToolExecutionEligibilityChecker` bean; it will be picked up automatically by the auto-configured `ToolCallingAdvisor.Builder`:

```java
@Bean
ToolExecutionEligibilityChecker myChecker() {
    return response -> response != null && response.hasToolCalls();
}
```

#### 新增：`spring.ai.chat.client.tool-calling.enabled` 属性（New: `spring.ai.chat.client.tool-calling.enabled` Property）

新增的 `spring.ai.chat.client.tool-calling.enabled` 属性（默认 `true`）控制是否由自动配置的 `ChatClient` 自动注册 `ToolCallingAdvisor`。将其设为 `false` 可对所有调用禁用自动工具执行——工具仍会作为定义发送给 AI 模型，但工具调用响应不会被自动执行。

> [!quote]- 英文原文
> A new `spring.ai.chat.client.tool-calling.enabled` property (default `true`) controls whether the `ToolCallingAdvisor` is auto-registered by the auto-configured `ChatClient`. Set it to `false` to disable automatic tool execution for all calls — tools are still sent to the AI model as definitions, but tool call responses are not executed automatically.

```properties
spring.ai.chat.client.tool-calling.enabled=false
```

这是对在每次单独调用上使用 `AdvisorParams.toolCallingAdvisorAutoRegister(false)` 的全局替代方案。

> [!quote]- 英文原文
> This is a global alternative to using `AdvisorParams.toolCallingAdvisorAutoRegister(false)` on every individual call.

#### 移除：Advisor Builder 与自动配置中的 `streamToolCallResponses`（Removed: `streamToolCallResponses` from Advisor Builders and Auto-Configuration）

`streamToolCallResponses` 选项已从 `ToolCallingAdvisor.Builder`、`ToolCallAdvisor.Builder` 和 `ToolSearchToolCallingAdvisor.Builder` 中移除，同时也从对应的 Spring Boot 自动配置属性中移除：

> [!quote]- 英文原文
> The `streamToolCallResponses` option has been removed from `ToolCallingAdvisor.Builder`, `ToolCallAdvisor.Builder`, and `ToolSearchToolCallingAdvisor.Builder`, as well as from their corresponding Spring Boot auto-configuration properties:

- `spring.ai.chat.client.tool-calling.stream-tool-call-responses`

- `spring.ai.chat.client.tool-search-advisor.stream-tool-call-responses`

> [!quote]- 英文原文
> - `spring.ai.chat.client.tool-calling.stream-tool-call-responses`
>
> - `spring.ai.chat.client.tool-search-advisor.stream-tool-call-responses`

##### 原因（Why）

当 `streamToolCallResponses=true` 时，中间的工具调用请求数据块会流式发送到下游，但与之配对的 `ToolResponseMessage`（回传给 LLM 的）却没有被发送。任何记录了这些数据块的下游记忆 advisor 都会收到一个工具调用请求却缺少对应的工具响应，从而产生损坏的对话历史。若不引入对 `ChatClientResponse` 的破坏性变更，这一设计缺陷无法修复，因此该选项被彻底移除。

> [!quote]- 英文原文
> When `streamToolCallResponses=true`, intermediate tool-call request chunks were streamed downstream but the paired `ToolResponseMessage` (sent back to the LLM) was not. Any downstream memory advisor that recorded those chunks would receive a tool-call request without the corresponding tool response, producing a corrupted conversation history. The design flaw cannot be fixed without introducing a breaking change to `ChatClientResponse`, so the option has been removed entirely.

##### 影响（Impact）

- 任何在 advisor builder 上调用 `.streamToolCallResponses(true)` 或 `.streamToolCallResponses(false)` 的代码都将无法编译。

- 针对已移除属性的任何 `application.properties` 或 `application.yml` 配置项都会被静默忽略。

> [!quote]- 英文原文
> - Any code that calls `.streamToolCallResponses(true)` or `.streamToolCallResponses(false)` on an advisor builder will fail to compile.
>
> - Any `application.properties` or `application.yml` entry for the removed properties is silently ignored.

##### 迁移（Migration）

从你的 builder 链中移除所有对 `.streamToolCallResponses(…)` 的调用：

> [!quote]- 英文原文
> Remove all calls to `.streamToolCallResponses(…​)` from your builder chains:

```java
// Before
var advisor = ToolCallingAdvisor.builder()
    .streamToolCallResponses(true)   // <-- remove this line
    .build();

// After
var advisor = ToolCallingAdvisor.builder().build();
```

若要洞察工具调用循环的每次迭代——这正是 `streamToolCallResponses=true` 原本想要解决的用例——请退出自动注册的 advisor，并使用 `AdvisorParams.toolCallingAdvisorAutoRegister(false)` 手动驱动循环：

> [!quote]- 英文原文
> To gain visibility into each iteration of the tool-calling loop — the use case that `streamToolCallResponses=true` was intended to address — opt out of the auto-registered advisor and drive the loop manually using `AdvisorParams.toolCallingAdvisorAutoRegister(false)`:

```java
ToolCallingManager toolCallingManager = ToolCallingManager.builder().build();
ToolCallback[] tools = ToolCallbacks.from(new WeatherTools());
ChatOptions chatOptions = ToolCallingChatOptions.builder()
    .toolCallbacks(tools)
    .build();

String question = "What is the weather in Amsterdam and Paris?";
Prompt prompt = new Prompt(List.of(new UserMessage(question)), chatOptions);

ChatClientResponse response = chatClient.prompt()
    .user(question)
    .tools(tools)
    .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
    .call()
    .chatClientResponse();

while (response.chatResponse() != null && response.chatResponse().hasToolCalls()) {
    // inspect or forward the tool-call chunk here before executing
    ToolExecutionResult result = toolCallingManager.executeToolCalls(prompt, response.chatResponse());
    prompt = new Prompt(result.conversationHistory(), chatOptions);
    response = chatClient.prompt()
        .messages(result.conversationHistory())
        .tools(tools)
        .advisors(AdvisorParams.toolCallingAdvisorAutoRegister(false))
        .call()
        .chatClientResponse();
}
// forward or process the final answer here
```

包含流式路径的完整示例，参见[[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|用户控制的工具执行——使用 ChatClient]]。

> [!quote]- 英文原文
> For a complete example including the streaming path, see [[The Tool Calling Loop#用户控制的工具执行（User-Controlled Tool Execution）|User-Controlled Tool Execution — With ChatClient]].

#### 移除：`ChatModel` 中的内部工具执行循环（Removed: Internal Tool Execution Loop in `ChatModel`）

在 Spring AI 1.x 中，每个 `ChatModel` 实现都包含自己的内部工具执行循环：携带工具调用 `chatModel.call(prompt)` 时，它会执行响应中的任何工具调用，并自动再次调用模型，如此循环，直到模型产生一个不含工具调用的响应。

> [!quote]- 英文原文
> In Spring AI 1.x, every `ChatModel` implementation contained its own internal tool-execution loop: calling `chatModel.call(prompt)` with tools would execute any tool calls in the response and re-call the model automatically, looping until the model produced a non-tool-call response.

在 2.0 中，每个 `ChatModel` 实现（OpenAI、Anthropic、Ollama、DeepSeek、Bedrock、MiniMax、Mistral、Google GenAI）都已移除这个内部循环。`ChatModel.call(prompt)` 与 `ChatModel.stream(prompt)` 现在只返回模型的原始响应——工具调用不会被自动执行。

> [!quote]- 英文原文
> In 2.0, this internal loop has been removed from every `ChatModel` implementation (OpenAI, Anthropic, Ollama, DeepSeek, Bedrock, MiniMax, Mistral, Google GenAI). `ChatModel.call(prompt)` and `ChatModel.stream(prompt)` now return the model’s raw response — tool calls are not executed automatically.

##### 影响（Impact）

之前直接携带工具调用 `ChatModel` 并依赖自动执行的代码，现在会在响应中收到模型的工具调用请求，但不会被执行。

> [!quote]- 英文原文
> Code that called `ChatModel` directly with tools and relied on automatic execution now receives the model’s tool call request in the response without it being executed.

##### 迁移（Migration）

对大多数应用而言，请改用 `ChatClient`。自动注册的 `ToolCallingAdvisor` 会为你运行循环：

> [!quote]- 英文原文
> For most applications, switch to `ChatClient`. The auto-registered `ToolCallingAdvisor` runs the loop for you:

```java
ChatClient.create(chatModel)
    .prompt(question)
    .tools(new MyTools())
    .call()
    .content();
```

当你确实需要直接使用 `ChatModel`（自定义编排器、基础设施代码）时，请使用 `ToolCallingManager` 手动驱动循环。参见 [[Tool Calling with ChatModel#手动驱动循环（Driving the Loop Manually）|ChatModel 工具调用：手动驱动循环]]。

> [!quote]- 英文原文
> When you genuinely need `ChatModel` directly (custom orchestrator, infrastructure code), drive the loop manually with `ToolCallingManager`. See [[Tool Calling with ChatModel#手动驱动循环（Driving the Loop Manually）|ChatModel Tool Calling: Driving the Loop Manually]].

#### 移除：`SpringBeanToolCallbackResolver` 与 `toolNames()`（Removed: `SpringBeanToolCallbackResolver` and `toolNames()`）

`SpringBeanToolCallbackResolver` 以及 `toolNames()` API——它们按名称从裸的 `Function`/`Supplier`/`Consumer` bean 解析工具——已被移除。现在必须把工具注册为显式的 `ToolCallback` 实例或带 `@Tool` 注解的对象。

> [!quote]- 英文原文
> `SpringBeanToolCallbackResolver` and the `toolNames()` API — which resolved tools from bare `Function`/`Supplier`/`Consumer` beans by name — have been removed. Tools must now be registered as explicit `ToolCallback` instances or `@Tool`-annotated objects.

##### 影响（Impact）

声明了 `Function` bean 并通过 `toolNames(…)` 按名称引用它们的代码，将无法再编译或解析。

> [!quote]- 英文原文
> Code that declared `Function` beans and referenced them by name via `toolNames(…​)` will no longer compile or resolve.

##### 迁移（Migration）

直接声明一个 `ToolCallback` bean（对于函数式工具，请使用 `FunctionToolCallback.builder()`）：

> [!quote]- 英文原文
> Declare a `ToolCallback` bean directly (for function-style tools, use `FunctionToolCallback.builder()`):

```java
// Before (1.x) — bare Function bean resolved by name
@Bean
@Description("Get the weather in location")
Function<WeatherRequest, WeatherResponse> currentWeather() {
    return weatherService::getWeather;
}
chatClient.prompt().toolNames("currentWeather"); // no longer exists

// After (2.0) — explicit ToolCallback bean
@Bean
ToolCallback currentWeather() {
    return FunctionToolCallback.builder("currentWeather", weatherService::getWeather)
        .description("Get the weather in location")
        .inputType(WeatherRequest.class)
        .build();
}

@Autowired ToolCallback currentWeather;

chatClient.prompt()
    .user("What's the weather in Copenhagen?")
    .tools(currentWeather)
    .call()
    .content();
```

基于方法的工具也可以用 `@Tool` 声明：

> [!quote]- 英文原文
> Method-based tools can also be declared with `@Tool`:

```java
class WeatherTools {
    @Tool(description = "Get the weather in location")
    WeatherResponse currentWeather(WeatherRequest request) {
        return weatherService.getWeather(request);
    }
}

chatClient.prompt().tools(new WeatherTools()).call().content();
```

#### 重命名：`ToolCallAdvisor` → `ToolCallingAdvisor`（Renamed: `ToolCallAdvisor` → `ToolCallingAdvisor`）

递归的工具调用 advisor 类为了更精确而重命名。如果你直接引用了 `ToolCallAdvisor`（例如注册自定义实例或继承它），请将引用更新为 `ToolCallingAdvisor`。

> [!quote]- 英文原文
> The recursive tool-calling advisor class has been renamed for precision. If you referenced `ToolCallAdvisor` directly (for example, by registering a custom instance or extending it), update the reference to `ToolCallingAdvisor`.

```java
// Before (1.x)
var advisor = ToolCallAdvisor.builder()...;

// After (2.0)
var advisor = ToolCallingAdvisor.builder()...;
```

#### 重命名：`FunctionCallback` API → `ToolCallback` API（Renamed: `FunctionCallback` API → `ToolCallback` API）

Spring AI 1.0 引入了 `ToolCallback` 作为旧 `FunctionCallback` API 的替代；2.0 彻底移除了已弃用的 `FunctionCallback` 类型和方法。现在术语已经统一——到处都是“工具（tools）”，不再有“函数（functions）”。

> [!quote]- 英文原文
> Spring AI 1.0 introduced `ToolCallback` as the replacement for the older `FunctionCallback` API; 2.0 removes the deprecated `FunctionCallback` types and methods entirely. The terminology is now consistent — "tools" everywhere, "functions" nowhere.

如果你是从仍在使用旧版 `FunctionCallback` API 的版本升级：

> [!quote]- 英文原文
> If you’re upgrading from a version that still used the legacy `FunctionCallback` API:

| 之前（旧版） | 之后（2.0） |
| --- | --- |
| `FunctionCallback` | `ToolCallback` |
| `FunctionCallback.builder().function(name, fn)` | `FunctionToolCallback.builder(name, fn)` |
| `FunctionCallback.builder().method(…)` | 带 `ToolDefinition` 的 `MethodToolCallback.builder()` |
| `FunctionCallingOptions` | `ToolCallingChatOptions` |
| `FunctionCallingOptions.builder().functionCallbacks(…)` | `ToolCallingChatOptions.builder().toolCallbacks(…)` |
| `ChatClient.Builder#defaultFunctions(…)` | `ChatClient.Builder#defaultTools(…)` |
| `ChatClient.prompt().functions(…)` | `ChatClient.prompt().tools(…)` |

> [!quote]- 英文原文
> | Before (legacy) | After (2.0) |
> | --- | --- |
> | `FunctionCallback` | `ToolCallback` |
> | `FunctionCallback.builder().function(name, fn)` | `FunctionToolCallback.builder(name, fn)` |
> | `FunctionCallback.builder().method(…​)` | `MethodToolCallback.builder()` with `ToolDefinition` |
> | `FunctionCallingOptions` | `ToolCallingChatOptions` |
> | `FunctionCallingOptions.builder().functionCallbacks(…​)` | `ToolCallingChatOptions.builder().toolCallbacks(…​)` |
> | `ChatClient.Builder#defaultFunctions(…​)` | `ChatClient.Builder#defaultTools(…​)` |
> | `ChatClient.prompt().functions(…​)` | `ChatClient.prompt().tools(…​)` |

示例：

> [!quote]- 英文原文
> Examples:

```java
// Before — function-style callback
FunctionCallback.builder()
    .function("getCurrentWeather", new MockWeatherService())
    .description("Get the weather in location")
    .inputType(MockWeatherService.Request.class)
    .build();

// After — explicit ToolCallback via FunctionToolCallback
FunctionToolCallback.builder("getCurrentWeather", new MockWeatherService())
    .description("Get the weather in location")
    .inputType(MockWeatherService.Request.class)
    .build();
```

```java
// Before — defaultFunctions in builder
ChatClient.builder(chatModel)
    .defaultFunctions(
        FunctionCallback.builder()
            .function("WeatherInfo", new MockWeatherService())
            .description("Get the current weather")
            .inputType(MockWeatherService.Request.class)
            .build())
    .build();

// After — defaultTools in builder
ChatClient.builder(chatModel)
    .defaultTools(
        FunctionToolCallback.builder("WeatherInfo", new MockWeatherService())
            .description("Get the current weather")
            .inputType(MockWeatherService.Request.class)
            .build())
    .build();
```

```java
// Before — per-call functions()
chatClient.prompt()
    .user("...")
    .functions(callback)
    .call();

// After — per-call tools()
chatClient.prompt()
    .user("...")
    .tools(callback)
    .call();
```

对于新代码，推荐使用声明式的 `@Tool` 注解——参见[[Defining Tools#定义工具（Defining Tools）|定义工具]]。

> [!quote]- 英文原文
> For new code, prefer the declarative `@Tool` annotation — see [[Defining Tools#定义工具（Defining Tools）|Defining Tools]].

### JDBC 聊天记忆的 `sequence_id` 列（JDBC Chat Memory `sequence_id` Column）

`JdbcChatMemoryRepository` 的 schema 新增了一个 `sequence_id BIGINT` 列，用于决定会话内消息的顺序。此前排序依赖 `timestamp` 列，但 `TIMESTAMP` 的精度因数据库而异——在 MySQL 和 MariaDB 上默认精度为秒，因此同一秒内保存的消息会以不确定的顺序返回。专用的整数序列在每个受支持的数据库上给出一致的排序。

> [!quote]- 英文原文
> The `JdbcChatMemoryRepository` schema adds a `sequence_id BIGINT` column that determines message ordering within a conversation. Previously, ordering relied on the `timestamp` column, but `TIMESTAMP` precision differs across databases — on MySQL and MariaDB the default precision is one second, so messages saved within the same second were returned in a non-deterministic order. A dedicated integer sequence orders identically across every supported database.

`timestamp` 列被保留。它现在存储消息的创建时间，并在消息元数据中以 `JdbcChatMemoryRepository.CONVERSATION_TS` 键（一个 `java.time.Instant`）暴露，因此应用可以显示消息的创建时间。时间戳在多次保存之间保持不变：重新保存会话时，每条已有消息仍保留其原来的创建时间。

> [!quote]- 英文原文
> The `timestamp` column is retained. It now stores the message creation time and is exposed in the message metadata under the `JdbcChatMemoryRepository.CONVERSATION_TS` key (a `java.time.Instant`), so applications can display when a message was created. The timestamp is preserved across saves: re-saving a conversation keeps each existing message’s original creation time.

#### 影响（Impact）

- `SPRING_AI_CHAT_MEMORY` 表新增 `sequence_id` 列（`BIGINT`，Oracle 上为 `NUMBER(19)`，SQLite 上为 `INTEGER`）以及 `SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_SEQUENCE_ID_IDX` 索引。`timestamp` 列及其索引保持不变。

- 由 Spring AI 1.x 创建的现有表必须先添加新列才能工作，因为现在消息按 `sequence_id` 排序。

- 从存储库读取的消息现在会在元数据中携带其创建时间戳。由于元数据不同，检索到的消息不再等于（`Message.equals`）代码中构造的、除此之外完全相同的消息。按值比较消息，或在 set/map 中依赖消息身份的代码应当考虑这一点。

> [!quote]- 英文原文
> - The `SPRING_AI_CHAT_MEMORY` table gains a `sequence_id` column (`BIGINT`, or `NUMBER(19)` on Oracle and `INTEGER` on SQLite) and a `SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_SEQUENCE_ID_IDX` index. The `timestamp` column and its index are unchanged.
>
> - Existing tables created by Spring AI 1.x require the new column before they will work, since messages are now ordered by `sequence_id`.
>
> - Messages read from the repository now carry their creation timestamp in metadata. Because the metadata differs, a retrieved message is no longer equal (`Message.equals`) to an otherwise-identical message constructed in code. Code that compares messages by value, or relies on message identity in sets or maps, should account for this.

#### 迁移（Migration）

这一变更是增量的：添加新列，并根据现有的按会话顺序回填它。不会丢失任何数据，`timestamp` 列也不受影响。以 PostgreSQL 为例：

> [!quote]- 英文原文
> The change is additive: add the new column and backfill it from the existing per-conversation order. No data is lost and the `timestamp` column is untouched. For PostgreSQL:

```sql
ALTER TABLE SPRING_AI_CHAT_MEMORY ADD COLUMN sequence_id BIGINT;

WITH ordered AS (
    SELECT ctid, ROW_NUMBER() OVER (PARTITION BY conversation_id ORDER BY "timestamp") - 1 AS seq
    FROM SPRING_AI_CHAT_MEMORY
)
UPDATE SPRING_AI_CHAT_MEMORY t
SET sequence_id = o.seq
FROM ordered o
WHERE t.ctid = o.ctid;

ALTER TABLE SPRING_AI_CHAT_MEMORY ALTER COLUMN sequence_id SET NOT NULL;

CREATE INDEX SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_SEQUENCE_ID_IDX
ON SPRING_AI_CHAT_MEMORY(conversation_id, sequence_id);
```

请根据你的数据库调整标识符的引号方式以及行标识表达式（上面是 `ctid`）。`ROW_NUMBER() OVER (PARTITION BY conversation_id ORDER BY <timestamp>)` 模式在每个受支持的引擎上都能复现现有的按会话顺序。或者，由于聊天记忆保存的是近期的对话上下文而不是永久历史，你也可以按照更新后的 `schema-<platform>.sql` 脚本删除并重建该表。

> [!quote]- 英文原文
> Adapt the identifier quoting and the row-identity expression (`ctid` above) to your database. The `ROW_NUMBER() OVER (PARTITION BY conversation_id ORDER BY <timestamp>)` pattern reproduces the existing per-conversation order on every supported engine. Alternatively, since chat memory holds recent conversation context rather than permanent history, you can drop and recreate the table from the updated `schema-<platform>.sql` script.

### 选项的不可变性与默认值（Options Immutability and Default Values）

#### 选项的严格不可变性（Strict Immutability for Options）

Options 类（如 `ChatOptions`、`EmbeddingOptions` 等）现在严格不可变。options 中的集合（如 `toolCallbacks`、`stopSequences`、`customHeaders`）现在以不可修改集合存储。此外，现在使用可为空的集合而不是空集合，以更好地表示值的缺失。

> [!quote]- 英文原文
> Options classes (like `ChatOptions`, `EmbeddingOptions`, etc.) are now strictly immutable. Collections within options (like `toolCallbacks`, `stopSequences`, `customHeaders`) are now stored as unmodifiable collections. Additionally, nullable collections are now used instead of empty ones to better represent the absence of a value.

##### 影响（Impact）

- `ChatOptions#copy()` 和 `*Options#fromOptions(*Options)` 方法已被移除，因为 options 如今是严格不可变的。

- 修改 options getter 返回的集合会抛出 `UnsupportedOperationException`。

> [!quote]- 英文原文
> - `ChatOptions#copy()` and `*Options#fromOptions(*Options)` methods have been removed because options are now strictly immutable.
>
> - Modifying collections returned by options getters will throw an `UnsupportedOperationException`.

##### 迁移（Migration）

要创建 options 实例的修改后副本，请使用 `mutate()` 方法，而不是 `copy()` 或 `fromOptions()`：

> [!quote]- 英文原文
> To create a modified copy of an options instance, use the `mutate()` method instead of `copy()` or `fromOptions()`:

```java
// Before
OllamaChatOptions options = originalOptions.copy();
options.setFoo("...");

// After
OllamaChatOptions options = originalOptions.mutate()
        .foo("...")
        .build();
```

#### 默认值移至 Options 构造函数（Default Values Moved to Options Constructors）

options 的默认值（如默认模型名称、温度等）已从 `Model` 实现和 `*Properties` 配置类移到 options 构造函数本身。`*Properties` 类中的默认配置属性已被移除，因为它们不再需要，并应与 options 层面的默认值保持一致。

> [!quote]- 英文原文
> Default values for options (like default model names, temperatures, etc.) have been moved from the `Model` implementations and `*Properties` configuration classes to the options constructors themselves. Default configuration properties in `*Properties` classes have been removed as they are no longer needed and should be consistent with the options-level defaults.

##### 影响（Impact）

- `ChatModel#getDefaultOptions()` 已弃用，请改用 `ChatModel#getOptions()`。

- `*Properties` 类中不再重复定义默认值。

> [!quote]- 英文原文
> - `ChatModel#getDefaultOptions()` is deprecated in favor of `ChatModel#getOptions()`.
>
> - Default values are no longer duplicated in `*Properties` classes.

##### 迁移（Migration）

获取模型的默认 options 时，请使用 `getOptions()` 而不是 `getDefaultOptions()`：

> [!quote]- 英文原文
> Use `getOptions()` instead of `getDefaultOptions()` when retrieving the default options for a model:

```java
// Before
ChatOptions options = chatModel.getDefaultOptions();

// After
ChatOptions options = chatModel.getOptions();
```

#### 配置属性扁平化（Configuration Properties Flattening）

在上文所述的聊天配置变更的基础上，所有其他模型（Embedding、Image、Audio、Moderation、OCR 等）的配置属性也不再使用 `.options` 前缀。例如，原来的 `spring.ai.openai.embedding.options.model` 现在是 `spring.ai.openai.embedding.model`。为 `.options` 变体提供了已弃用的配置属性，以确保更平滑的迁移体验。

> [!quote]- 英文原文
> Building on the chat configuration changes described above, the configuration properties for all other models (Embedding, Image, Audio, Moderation, OCR, etc.) no longer use the `.options` prefix. For example, the former `spring.ai.openai.embedding.options.model` is now `spring.ai.openai.embedding.model`. Deprecated configuration properties are provided for the `.options` variants to ensure a smoother migration experience.

##### 影响（Impact）

- `*Properties` 类中的 `getOptions()` 方法已弃用。

- `*Properties` 中嵌套的 `Options` 类已弃用。

- `toOptions()` 方法已从嵌套的 `Options` 类移至根 `*Properties` 类。

> [!quote]- 英文原文
> - The `getOptions()` method in `*Properties` classes is deprecated.
>
> - The nested `Options` classes within `*Properties` are deprecated.
>
> - The `toOptions()` method has been moved from the nested `Options` class to the root `*Properties` class.

##### 迁移（Migration）

更新你的 `application.properties` 或 `application.yml`，从属性键中移除 `.options` 段。

> [!quote]- 英文原文
> Update your `application.properties` or `application.yml` to remove the `.options` segment from the property keys.

  ```properties
  # Before
  spring.ai.openai.embedding.options.model=text-embedding-3-small

  # After
  spring.ai.openai.embedding.model=text-embedding-3-small
  ```

在 Java 代码中，直接使用根 properties 类来访问 options，或调用 `toOptions()`：

> [!quote]- 英文原文
> In Java code, use the root properties class directly to access options or call `toOptions()`:

```java
// Before
String model = properties.getOptions().getModel();
OpenAiEmbeddingOptions options = properties.getOptions().toOptions();

// After
String model = properties.getModel();
OpenAiEmbeddingOptions options = properties.toOptions();
```

#### Options Builder 中的 `N()` 重命名为 `n()`（Renamed `N()` to `n()` in Options Builders）

各个 `*Options` 和配置属性类中的 `N()` builder 方法已重命名为 `n()`，以符合 Java 命名约定。

> [!quote]- 英文原文
> The `N()` builder method in various `*Options` and configuration properties classes has been renamed to `n()` to align with Java naming conventions.

##### 影响（Impact）

- 任何在这些 builder 上调用 `.N(value)` 的 Java 代码都将无法编译。

> [!quote]- 英文原文
> - Any Java code calling `.N(value)` on these builders will fail to compile.

##### 迁移（Migration）

请更新代码，改为调用 `.n(value)`。

> [!quote]- 英文原文
> Update your code to call `.n(value)` instead.

```java
// Before
OpenAiChatOptions.builder().N(1).build();

// After
OpenAiChatOptions.builder().n(1).build();
```

### Ollama（Ollama）

#### 重命名：`spring.ai.ollama.chat.think-option` → `spring.ai.ollama.chat.think`（Renamed: `spring.ai.ollama.chat.think-option` to `spring.ai.ollama.chat.think`）

配置属性 `spring.ai.ollama.chat.think-option` 已重命名为 `spring.ai.ollama.chat.think`。

> [!quote]- 英文原文
> The `spring.ai.ollama.chat.think-option` configuration property has been renamed to `spring.ai.ollama.chat.think`.

请相应地更新 `application.properties` 或 `application.yml`：

> [!quote]- 英文原文
> Update your `application.properties` or `application.yml` accordingly:

  ```properties
  # Before
  spring.ai.ollama.chat.think-option=true

  # After
  spring.ai.ollama.chat.think=true
  ```

### Minimax 的专门支持被 Anthropic 支持取代（Minimax dedicated support superseded by Anthropic support）

Minimax 的专门支持已被移除，改为使用 [Minimax 官方](https://platform.minimax.io/docs/api-reference/text-anthropic-api)推荐的 Anthropic 支持。请改用 Spring AI 的 Anthropic 支持，将其 base URL 配置为 `https://api.minimax.io/anthropic` 并使用 MiniMax 模型。嵌入不再受支持。

> [!quote]- 英文原文
> Minimax dedicated support has been removed in favor of using Anthropic support as recommended by [Minimax themselves](https://platform.minimax.io/docs/api-reference/text-anthropic-api). Please use the Spring AI Anthropic support instead, configuring it with the `https://api.minimax.io/anthropic` base URL and MiniMax models. Embeddings are no longer supported.

### JSON 工具重构（JSON Utilities Refactoring）

#### 新增：`JsonHelper` 与更新后的 `JacksonUtils`（New: `JsonHelper` and Updated `JacksonUtils`）

`spring-ai-commons` 中新增了 `JsonHelper` 类，作为执行 JSON 序列化与反序列化的规范方式。它可以实例化并接受自定义的 `JsonMapper`，因此可以很直接地按用例定制 JSON 行为。`JacksonUtils` 新增了静态方法 `getDefaultJsonMapper()`，返回一个共享的、预先配置好的 `JsonMapper` 实例。

> [!quote]- 英文原文
> A new `JsonHelper` class has been introduced in `spring-ai-commons` as the canonical way to perform JSON serialization and deserialization. It is instantiable and accepts a custom `JsonMapper`, making it straightforward to customize JSON behavior per use case. `JacksonUtils` gains a new `getDefaultJsonMapper()` static method that returns a shared, pre-configured `JsonMapper` instance.

`JsonHelper` 集中了此前散落在 `JsonParser`、`ModelOptionsUtils` 和 `McpJsonParser` 中的 JSON 操作。默认构造函数使用 `JacksonUtils.getDefaultJsonMapper()` 返回的共享 mapper。如果需要不同的序列化设置，请注入自定义的 `JsonMapper`：

> [!quote]- 英文原文
> `JsonHelper` centralizes JSON operations previously spread across `JsonParser`, `ModelOptionsUtils`, and `McpJsonParser`. The default constructor uses the shared mapper from `JacksonUtils.getDefaultJsonMapper()`. Inject a custom `JsonMapper` if you need different serialization settings:

```java
// Default — uses the shared JsonMapper from JacksonUtils
JsonHelper jsonHelper = new JsonHelper();

// Custom — supply your own JsonMapper
JsonMapper myMapper = JsonMapper.builder()
    .addModule(new JavaTimeModule())
    .build();
JsonHelper customHelper = new JsonHelper(myMapper);
```

#### 已弃用：`JsonParser`（Deprecated: `JsonParser`）

`JsonParser`（位于 `org.springframework.ai.util.json`）已弃用并计划移除。其所有方法现在都委托给 `JsonHelper`。

> [!quote]- 英文原文
> `JsonParser` (in `org.springframework.ai.util.json`) is deprecated for removal. All methods now delegate to `JsonHelper`.

##### 影响（Impact）

调用 `JsonParser` 方法的代码会在编译时看到弃用警告。

> [!quote]- 英文原文
> Code that calls `JsonParser` methods will see deprecation warnings at compile time.

##### 迁移（Migration）

| 之前 | 之后 |
| --- | --- |
| `JsonParser.getJsonMapper()` | `JacksonUtils.getDefaultJsonMapper()` |
| `JsonParser.fromJson(json, MyType.class)` | `jsonHelper.fromJson(json, MyType.class)` |
| `JsonParser.fromJson(json, type)` | `jsonHelper.fromJson(json, type)` |
| `JsonParser.toJson(object)` | `jsonHelper.toJson(object)` |
| `JsonParser.toTypedObject(value, type)` | `jsonHelper.convertToTypedObject(value, type)` |

> [!quote]- 英文原文
> | Before | After |
> | --- | --- |
> | `JsonParser.getJsonMapper()` | `JacksonUtils.getDefaultJsonMapper()` |
> | `JsonParser.fromJson(json, MyType.class)` | `jsonHelper.fromJson(json, MyType.class)` |
> | `JsonParser.fromJson(json, type)` | `jsonHelper.fromJson(json, type)` |
> | `JsonParser.toJson(object)` | `jsonHelper.toJson(object)` |
> | `JsonParser.toTypedObject(value, type)` | `jsonHelper.convertToTypedObject(value, type)` |

#### 移除：`ModelOptionsUtils` 中的 JSON 方法（Removed: JSON Methods from `ModelOptionsUtils`）

`ModelOptionsUtils` 的以下成员已被移除，因为模型 options 不再直接依赖 Jackson。

> [!quote]- 英文原文
> The following members of `ModelOptionsUtils` have been removed, since model options no longer depend on Jackson directly.

| 被移除的成员 | 替代方案 |
| --- | --- |
| `ModelOptionsUtils.JSON_MAPPER` | `JacksonUtils.getDefaultJsonMapper()` |
| `ModelOptionsUtils.jsonToMap(String)` | `jsonHelper.fromJsonToMap(json)` |
| `ModelOptionsUtils.jsonToObject(String, Class<T>)` | `jsonHelper.fromJson(json, type)` |
| `ModelOptionsUtils.toJsonString(Object)` | `jsonHelper.toJson(object)` |
| `ModelOptionsUtils.toJsonStringPrettyPrinter(Object)` | `JacksonUtils.getDefaultJsonMapper().writerWithDefaultPrettyPrinter().writeValueAsString(object)` |
| `ModelOptionsUtils.getJsonSchema(Type, boolean)` | `JsonSchemaUtils.getJsonSchema(type, toUpperCase)` |
| `ModelOptionsUtils.getJsonSchema(Type)` | `JsonSchemaUtils.getJsonSchema(type)` |
| `ModelOptionsUtils.toUpperCaseTypeValues(ObjectNode)` | `JsonSchemaUtils.toUpperCaseTypeValues(node)` |

> [!quote]- 英文原文
> | Removed member | Replacement |
> | --- | --- |
> | `ModelOptionsUtils.JSON_MAPPER` | `JacksonUtils.getDefaultJsonMapper()` |
> | `ModelOptionsUtils.jsonToMap(String)` | `jsonHelper.fromJsonToMap(json)` |
> | `ModelOptionsUtils.jsonToObject(String, Class<T>)` | `jsonHelper.fromJson(json, type)` |
> | `ModelOptionsUtils.toJsonString(Object)` | `jsonHelper.toJson(object)` |
> | `ModelOptionsUtils.toJsonStringPrettyPrinter(Object)` | `JacksonUtils.getDefaultJsonMapper().writerWithDefaultPrettyPrinter().writeValueAsString(object)` |
> | `ModelOptionsUtils.getJsonSchema(Type, boolean)` | `JsonSchemaUtils.getJsonSchema(type, toUpperCase)` |
> | `ModelOptionsUtils.getJsonSchema(Type)` | `JsonSchemaUtils.getJsonSchema(type)` |
> | `ModelOptionsUtils.toUpperCaseTypeValues(ObjectNode)` | `JsonSchemaUtils.toUpperCaseTypeValues(node)` |

##### 影响（Impact）

引用了已移除字段或方法的代码将无法编译。

> [!quote]- 英文原文
> Code that references the removed fields or methods will fail to compile.

##### 迁移（Migration）

```java
// Before
import org.springframework.ai.model.ModelOptionsUtils;

Map<String, Object> map = ModelOptionsUtils.jsonToMap(jsonString);
String json = ModelOptionsUtils.toJsonString(myObject);
JsonMapper mapper = ModelOptionsUtils.JSON_MAPPER;

// After
import org.springframework.ai.util.JsonHelper;
import org.springframework.ai.util.JacksonUtils;

private static final JsonHelper jsonHelper = new JsonHelper();

Map<String, Object> map = jsonHelper.fromJsonToMap(jsonString);
String json = jsonHelper.toJson(myObject);
JsonMapper mapper = JacksonUtils.getDefaultJsonMapper();
```

#### 移除：`McpJsonParser`（Removed: `McpJsonParser`）

`McpJsonParser`（位于 `org.springframework.ai.mcp.annotation.method.tool.utils`）已被删除。其功能现在由 `JsonHelper` 覆盖。

> [!quote]- 英文原文
> `McpJsonParser` (in `org.springframework.ai.mcp.annotation.method.tool.utils`) has been deleted. Its functionality is now covered by `JsonHelper`.

##### 迁移（Migration）

| 之前 | 之后 |
| --- | --- |
| `McpJsonParser.toMap(object)` | `jsonHelper.convertToMap(object)` |
| `McpJsonParser.fromMap(map, MyType.class)` | `jsonHelper.convertFromMap(map, MyType.class)` |
| `McpJsonParser.fromMap(map, typeReference)` | `jsonHelper.convertFromMap(map, parameterizedTypeReference)` |

> [!quote]- 英文原文
> | Before | After |
> | --- | --- |
> | `McpJsonParser.toMap(object)` | `jsonHelper.convertToMap(object)` |
> | `McpJsonParser.fromMap(map, MyType.class)` | `jsonHelper.convertFromMap(map, MyType.class)` |
> | `McpJsonParser.fromMap(map, typeReference)` | `jsonHelper.convertFromMap(map, parameterizedTypeReference)` |

### MCP Elicitation API：`TypeReference` 被 `ParameterizedTypeReference` 取代（MCP Elicitation API: `TypeReference` Replaced by `ParameterizedTypeReference`）

`McpAsyncRequestContext` 和 `McpSyncRequestContext` 中此前接受 `tools.jackson.core.type.TypeReference<T>` 的 `elicit(…)` 重载，现在改为接受 `org.springframework.core.ParameterizedTypeReference<T>`。

> [!quote]- 英文原文
> The `elicit(…​)` overloads that previously accepted `tools.jackson.core.type.TypeReference<T>` in `McpAsyncRequestContext` and `McpSyncRequestContext` now accept `org.springframework.core.ParameterizedTypeReference<T>`.

#### 影响（Impact）

任何使用 Jackson `TypeReference` 调用这些方法的代码都将无法编译。

> [!quote]- 英文原文
> Any code that calls these methods with a Jackson `TypeReference` will fail to compile.

受影响的方法签名：

> [!quote]- 英文原文
> Affected method signatures:

- `McpAsyncRequestContext.elicit(TypeReference<T>)`

- `McpAsyncRequestContext.elicit(Consumer<ElicitationSpec>, TypeReference<T>)`

- `McpSyncRequestContext.elicit(TypeReference<T>)`

- `McpSyncRequestContext.elicit(Consumer<ElicitationSpec>, TypeReference<T>)`

> [!quote]- 英文原文
> - `McpAsyncRequestContext.elicit(TypeReference<T>)`
>
> - `McpAsyncRequestContext.elicit(Consumer<ElicitationSpec>, TypeReference<T>)`
>
> - `McpSyncRequestContext.elicit(TypeReference<T>)`
>
> - `McpSyncRequestContext.elicit(Consumer<ElicitationSpec>, TypeReference<T>)`

#### 迁移（Migration）

将 Jackson `TypeReference` 匿名类替换为 Spring `ParameterizedTypeReference` 匿名类：

> [!quote]- 英文原文
> Replace the Jackson `TypeReference` anonymous class with a Spring `ParameterizedTypeReference` anonymous class:

```java
// Before
import tools.jackson.core.type.TypeReference;

Mono<StructuredElicitResult<Map<String, Object>>> result =
    context.elicit(e -> e.message("Please fill in the form"),
        new TypeReference<Map<String, Object>>() {});

// After
import org.springframework.core.ParameterizedTypeReference;

Mono<StructuredElicitResult<Map<String, Object>>> result =
    context.elicit(e -> e.message("Please fill in the form"),
        new ParameterizedTypeReference<Map<String, Object>>() {});
```

`McpSyncRequestContext` 也需要做同样的修改：

> [!quote]- 英文原文
> The same change applies to `McpSyncRequestContext`:

```java
// Before
StructuredElicitResult<Person> result =
    context.elicit(e -> e.message("Provide your details"),
        new TypeReference<Person>() {});

// After
StructuredElicitResult<Person> result =
    context.elicit(e -> e.message("Provide your details"),
        new ParameterizedTypeReference<Person>() {});
```

### Google GenAI 嵌入：`GoogleGenAiEmbeddingConnectionDetails` 包路径变更（Google GenAI Embedding: `GoogleGenAiEmbeddingConnectionDetails` Package Change）

`GoogleGenAiEmbeddingConnectionDetails` 已从 `org.springframework.ai.google.genai` 移至 `org.springframework.ai.google.genai.embedding`。

> [!quote]- 英文原文
> `GoogleGenAiEmbeddingConnectionDetails` has been moved from `org.springframework.ai.google.genai` to `org.springframework.ai.google.genai.embedding`.

#### 影响（Impact）

任何直接 import `GoogleGenAiEmbeddingConnectionDetails` 的代码都将无法编译。

> [!quote]- 英文原文
> Any code that directly imports `GoogleGenAiEmbeddingConnectionDetails` will fail to compile.

#### 迁移（Migration）

更新 import 语句：

> [!quote]- 英文原文
> Update the import statement:

```java
// Before
import org.springframework.ai.google.genai.GoogleGenAiEmbeddingConnectionDetails;

// After
import org.springframework.ai.google.genai.embedding.GoogleGenAiEmbeddingConnectionDetails;
```

### ChatClient 工具调用（ChatClient Tool Calling）

#### `ToolCallingAdvisor` 的自动注册（Automatic `ToolCallingAdvisor` Registration）

`ChatClient` 现在总是在 advisor 链中自动注册一个 `ToolCallingAdvisor`（除非显式禁用），因此无论工具是静态配置的还是在运行时由另一个 advisor 注入的，模型请求的工具调用都会被自动处理。

> [!quote]- 英文原文
> `ChatClient` now always auto-registers a `ToolCallingAdvisor` in the advisor chain (unless explicitly disabled), so tool calls requested by the model are handled automatically regardless of whether tools were configured statically or injected by another advisor at runtime.

##### 影响（Impact）

如果现有代码已经显式添加了 `ToolCallingAdvisor`，那么该 advisor 会在链中出现两次——一次来自显式添加，一次来自自动注册。

> [!quote]- 英文原文
> Existing code that already adds a `ToolCallingAdvisor` explicitly will have the advisor present in the chain twice — once from the explicit add and once from auto-registration.

##### 迁移（Migration）

从链中移除显式的 `ToolCallingAdvisor`，交由自动注册处理。如果需要自定义配置，可以在构造 `ChatClient` 时提供一个预先配置好的 `ToolCallingAdvisor.Builder`（参见[[Advisors and Memory#自定义默认的 ToolCallingAdvisor（Customizing the Default ToolCallingAdvisor）|自定义默认的 ToolCallingAdvisor]] 一节），或者禁用自动注册并手动注册该 advisor：

> [!quote]- 英文原文
> Remove the explicit `ToolCallingAdvisor` from the chain and let auto-registration handle it. If you need a custom configuration, either supply a pre-configured `ToolCallingAdvisor.Builder` at `ChatClient` construction time (see the [[Advisors and Memory#自定义默认的 ToolCallingAdvisor（Customizing the Default ToolCallingAdvisor）|Customizing the Default ToolCallingAdvisor]] section), or disable auto-registration and register the advisor manually:

```java
// Before — manual registration
chatClient.prompt("What's the weather?")
    .tools(weatherTool)
    .advisors(ToolCallingAdvisor.builder().build())
    .call().content();

// After — auto-registration handles it; no explicit advisor needed
chatClient.prompt("What's the weather?")
    .tools(weatherTool)
    .call().content();

// Or, to keep full control, disable auto-registration explicitly
chatClient.prompt("What's the weather?")
    .tools(weatherTool)
    .advisors(
        AdvisorParams.toolCallingAdvisorAutoRegister(false),
        ToolCallingAdvisor.builder().build()
    )
    .call().content();
```

#### 新增：`ToolAdvisor` 标记接口（New: `ToolAdvisor` Marker Interface）

新增了 `ToolAdvisor` 标记接口，`ToolCallingAdvisor` 实现了它。`DefaultChatClient` 检查该标记来决定是否自动注册 `ToolCallingAdvisor`——如果链中已有 advisor 实现了 `ToolAdvisor`，则跳过自动注册。

> [!quote]- 英文原文
> A `ToolAdvisor` marker interface has been added. `ToolCallingAdvisor` implements it. `DefaultChatClient` checks for this marker to decide whether to auto-register a `ToolCallingAdvisor` — if any advisor in the chain already implements `ToolAdvisor`, auto-registration is skipped.

拥有工具调用生命周期的自定义 advisor 应实现 `ToolAdvisor`，以防止自动添加重复的 `ToolCallingAdvisor`。

> [!quote]- 英文原文
> Custom advisors that own the tool-call lifecycle should implement `ToolAdvisor` to prevent a duplicate `ToolCallingAdvisor` from being added automatically.

#### 新增：`MemoryAdvisor` 标记接口（New: `MemoryAdvisor` Marker Interface）

新增了 `MemoryAdvisor` 标记接口，`BaseChatMemoryAdvisor` 现在继承它。`DefaultChatClient` 使用该标记来检测下游的记忆 advisor，并在存在时禁用 `ToolCallingAdvisor` 的内部对话历史。

> [!quote]- 英文原文
> A `MemoryAdvisor` marker interface has been added. `BaseChatMemoryAdvisor` now extends it. `DefaultChatClient` uses this marker to detect downstream memory advisors and disable the \`ToolCallingAdvisor’s internal conversation history when one is present.

不继承 `BaseChatMemoryAdvisor`、但需要与工具调用自动注册逻辑集成的自定义记忆 advisor 应实现 `MemoryAdvisor`。

> [!quote]- 英文原文
> Custom memory advisors that do not extend `BaseChatMemoryAdvisor` but should integrate with the tool-call auto-registration logic should implement `MemoryAdvisor`.

#### 新增：用于自定义 `ToolCallingAdvisor` 配置的 `ChatClient.builder()` 重载（New: `ChatClient.builder()` Overload for Custom `ToolCallingAdvisor` Configuration）

新增了一个 5 参数的 `ChatClient.builder()` 静态方法以及匹配的 `DefaultChatClientBuilder` 构造函数，接受一个 `ToolCallingAdvisor.Builder<?>`，用于配置自动注册时使用的 advisor：

> [!quote]- 英文原文
> A new 5-argument `ChatClient.builder()` static method and a matching `DefaultChatClientBuilder` constructor accept a `ToolCallingAdvisor.Builder<?>` to configure the advisor used during auto-registration:

```java
ChatClient chatClient = ChatClient
    .builder(chatModel, observationRegistry, null, null,
            ToolCallingAdvisor.builder().toolCallingManager(myToolCallingManager))
    .build();
```

Spring Boot 用户应优先使用以下方式之一：

> [!quote]- 英文原文
> Spring Boot users should prefer one of the following instead:

- 设置 `spring.ai.chat.client.tool-calling.advisor-order` 来控制该 advisor 在链中的位置。

- 声明一个 `ToolCallingAdvisor.Builder<?>` bean 来完全替换自动配置的 builder（通过 `@ConditionalOnMissingBean` 抑制自动配置）。

> [!quote]- 英文原文
> - Set `spring.ai.chat.client.tool-calling.advisor-order` to control the advisor’s position in the chain.
>
> - Declare a `ToolCallingAdvisor.Builder<?>` bean to fully replace the auto-configured builder (suppressed via `@ConditionalOnMissingBean`).

#### 移除：`ChatClient` 上的 `ToolSpec` Consumer API（Removed: `ToolSpec` Consumer API on `ChatClient`）

`tools(Consumer<ToolSpec>)` / `defaultTools(Consumer<ToolSpec>)` API 以及 `ChatClient.ToolSpec` 接口已被移除。`tools(Object…)` / `defaultTools(Object…)` 方法现在直接接受 `ToolCallback`、`ToolCallbackProvider`、带 `@Tool` 注解的 POJO 实例，以及这些类型的集合或数组。上下文通过专用的 `toolContext()` / `defaultToolContext()` 方法单独设置。

> [!quote]- 英文原文
> The `tools(Consumer<ToolSpec>)` / `defaultTools(Consumer<ToolSpec>)` API and the `ChatClient.ToolSpec` interface have been removed. The `tools(Object…​)` / `defaultTools(Object…​)` methods now directly accept `ToolCallback`, `ToolCallbackProvider`, `@Tool`-annotated POJO instances, and collections or arrays of any of these types. Context is set separately via the dedicated `toolContext()` / `defaultToolContext()` methods.

##### 迁移（Migration）

```java
// Before
chatClient.prompt()
    .tools(t -> t.callbacks(myCallback).context("tenantId", "acme"))
    .call().content();

// After
chatClient.prompt()
    .tools(myCallback)
    .toolContext(Map.of("tenantId", "acme"))
    .call().content();
```

`ChatClientRequestSpec` 上的各个 `toolCallbacks()` 方法以及 `ChatClient.Builder` 上的 `defaultToolCallbacks()` 已弃用，请改用 `tools(Object…)` / `defaultTools(Object…)`。

> [!quote]- 英文原文
> The individual `toolCallbacks()` methods on `ChatClientRequestSpec` and `defaultToolCallbacks()` on `ChatClient.Builder` are deprecated in favour of `tools(Object…​)` / `defaultTools(Object…​)`.

#### 变更：`MethodToolCallbackProvider` 抛出 `IllegalArgumentException` 而非 `IllegalStateException`（Changed: `MethodToolCallbackProvider` throws `IllegalArgumentException` instead of `IllegalStateException`）

`MethodToolCallbackProvider` 现在在以下两种情况下抛出 `IllegalArgumentException`（而不是 `IllegalStateException`）：

> [!quote]- 英文原文
> `MethodToolCallbackProvider` now throws `IllegalArgumentException` (instead of `IllegalStateException`) in two cases:

- 当工具对象没有任何带 `@Tool` 注解的方法时。

- 当多个工具对象产生名称重复的回调时。

> [!quote]- 英文原文
> - When a tool object has no `@Tool`-annotated methods.
>
> - When multiple tool objects produce callbacks with duplicate names.

##### 影响（Impact）

捕获 `MethodToolCallbackProvider`（直接或通过 `ToolCallbacks.from()`）所抛 `IllegalStateException` 的代码必须更新。

> [!quote]- 英文原文
> Code that catches `IllegalStateException` from `MethodToolCallbackProvider` (directly or via `ToolCallbacks.from()`) must be updated.

```java
// Before
try {
    ToolCallbacks.from(myObject);
}
catch (IllegalStateException e) { ... }

// After
try {
    ToolCallbacks.from(myObject);
}
catch (IllegalArgumentException e) { ... }
```

#### 移除：Spring Bean 工具解析（`SpringBeanToolCallbackResolver`）（Removed: Spring Bean Tool Resolution (`SpringBeanToolCallbackResolver`)）

`SpringBeanToolCallbackResolver` 以及声明裸的 `Function` / `Supplier` / `Consumer` bean 并通过 `toolNames()` 按名称引用它们的模式已被移除。`toolNames()` 方法已从所有聊天 options 类和 `ChatClient` 中移除。

> [!quote]- 英文原文
> `SpringBeanToolCallbackResolver` and the pattern of declaring bare `Function` / `Supplier` / `Consumer` beans and referencing them by name via `toolNames()` have been removed. The `toolNames()` method has been removed from all chat options classes and from `ChatClient`.

##### 迁移（Migration）

请直接声明 `ToolCallback` bean，而不是裸的函数式 bean：

> [!quote]- 英文原文
> Declare `ToolCallback` beans directly instead of raw functional beans:

```java
// Before — bare Function bean resolved by name at runtime
@Bean
@Description("Get the weather in location")
Function<WeatherRequest, WeatherResponse> currentWeather() {
    return weatherService::getWeather;
}

// After — explicit ToolCallback bean
@Bean
ToolCallback currentWeather() {
    return FunctionToolCallback.builder("currentWeather", weatherService::getWeather)
        .description("Get the weather in location")
        .inputType(WeatherRequest.class)
        .build();
}
```

然后使用 `tools()` 直接注册该 bean：

> [!quote]- 英文原文
> Then register the bean directly with `tools()`:

```java
chatClient.prompt("What's the weather like in Copenhagen?")
    .tools(currentWeather)
    .call().content();
```

或者，使用带 `@Tool` 注解的方法来实现声明式方式（参见 [[Tool Calling|Tools API]]）。

> [!quote]- 英文原文
> Alternatively, use `@Tool`-annotated methods for the declarative approach (see [[Tool Calling|Tools API]]).

### Cloud Bindings（Cloud Bindings）

为 [github.com/spring-cloud/spring-cloud-bindings](https://github.com/spring-cloud/spring-cloud-bindings) 提供集成的 `spring-ai-spring-cloud-bindings` 模块已被移除。

> [!quote]- 英文原文
> The `spring-ai-spring-cloud-bindings` module that provided integration for [github.com/spring-cloud/spring-cloud-bindings](https://github.com/spring-cloud/spring-cloud-bindings) has been removed.

### BeanOutputConverter 的 JSON Schema 生成（BeanOutputConverter JSON Schema Generation）

`BeanOutputConverter` 现在把 JSON Schema 生成委托给 `JsonSchemaGenerator`，使结构化输出转换与工具调用所使用的 JSON Schema 行为保持一致。

> [!quote]- 英文原文
> `BeanOutputConverter` now delegates JSON Schema generation to `JsonSchemaGenerator`, aligning structured output conversion with the JSON Schema behavior used for tool calling.

#### 影响（Impact）

- 在主构造函数中为可选的 Kotlin 属性（可空或声明了默认值）不再包含在 JSON Schema 的 `required` 数组中。

- 带 `@JsonProperty(required = false)` 注解的属性，包括未指定 `required` 的 `@JsonProperty` 声明，不再被视为必需。

- 生成的 schema 现在为基本类型包含 OpenAPI 风格的 `format` 提示（例如 `int` 对应 `int32`，`long` 对应 `int64`，`LocalDateTime` 对应 `date-time`），与工具调用所使用的格式约定一致。

- `BeanOutputConverter.postProcessSchema(JsonNode)` 扩展点已被移除。覆盖该方法的自定义子类将无法编译。

> [!quote]- 英文原文
> - Kotlin properties that are optional in their primary constructor (nullable or declared with a default value) are no longer included in the JSON Schema `required` array.
>
> - Properties annotated with `@JsonProperty(required = false)`, including `@JsonProperty` declarations where `required` is not specified, are no longer treated as required.
>
> - Generated schemas now include OpenAPI-style `format` hints for primitive types (e.g., `int32` for `int`, `int64` for `long`, `date-time` for `LocalDateTime`), matching the format conventions used for tool calling.
>
> - The `BeanOutputConverter.postProcessSchema(JsonNode)` extension point has been removed. Custom subclasses overriding this method will fail to compile.

#### 迁移（Migration）

如需自定义 JSON Schema 生成，请改为覆盖 `BeanOutputConverter.generateSchema()`。子类可以通过委托 `super.generateSchema()` 对默认 schema 进行后处理。

> [!quote]- 英文原文
> To customize JSON Schema generation, override `BeanOutputConverter.generateSchema()` instead. Subclasses can post-process the default schema by delegating to `super.generateSchema()`.

```java
// Before
class CustomConverter extends BeanOutputConverter<MyType> {

    CustomConverter() {
        super(MyType.class);
    }

    @Override
    protected void postProcessSchema(JsonNode schema) {
        // mutate schema
    }
}

// After
class CustomConverter extends BeanOutputConverter<MyType> {

    CustomConverter() {
        super(MyType.class);
    }

    @Override
    protected String generateSchema() {
        String schema = super.generateSchema();
        // post-process schema
        return schema;
    }
}
```

### Azure Cosmos DB 支持（Azure Cosmos DB Support）

Azure Cosmos DB 向量存储（`spring-ai-azure-cosmos-db-store`）与聊天记忆存储库（`spring-ai-model-chat-memory-repository-cosmos-db`）模块，以及对应的自动配置和 starter，已从 Spring AI 项目中移除。

> [!quote]- 英文原文
> The Azure Cosmos DB vector store (`spring-ai-azure-cosmos-db-store`) and chat memory repository (`spring-ai-model-chat-memory-repository-cosmos-db`) modules, along with their corresponding auto-configurations and starters, have been removed from the Spring AI project.

Azure Cosmos DB 支持现在作为由 Azure Cosmos DB 团队维护的外部模块提供。文档和依赖坐标参见 [azurecosmosdb.github.io/spring-ai/docs/index.html](https://azurecosmosdb.github.io/spring-ai/docs/index.html)。

> [!quote]- 英文原文
> Azure Cosmos DB support is now available as an external module maintained by the Azure Cosmos DB team. See [azurecosmosdb.github.io/spring-ai/docs/index.html](https://azurecosmosdb.github.io/spring-ai/docs/index.html) for documentation and dependency coordinates.

### MCP SDK 破坏性变更：必填字段（MCP SDK Breaking Changes: Required Fields）

MCP SDK 现在通过紧凑 record 构造函数中的 `Assert.notNull()`，在构造时强制要求此前可选的字段。

> [!quote]- 英文原文
> The MCP SDK enforces previously optional fields as mandatory at construction time via `Assert.notNull()` in compact record constructors.

#### 破坏性变更：`CreateMessageResult` — `model` 现在为必填（Breaking: `CreateMessageResult` — `model` now required）

```java
// Before
CreateMessageResult.builder()
    .content(TextContent.builder(response).build())
    .build();

// After
CreateMessageResult.builder(Role.ASSISTANT, response, modelHint)
    .build();
```

#### 破坏性变更：`CreateMessageRequest` — `maxTokens` 现在为必填（Breaking: `CreateMessageRequest` — `maxTokens` now required）

```java
// Before
CreateMessageRequest.builder()
    .messages(messages)
    .build();

// After
CreateMessageRequest.builder(messages, 500)
    .build();
```

#### 已弃用的 Builder API（Deprecated Builder APIs）

以下无参构造函数和 `builder()` 方法已弃用，请改用要求预先提供必填参数的工厂方法：

> [!quote]- 英文原文
> The following no-arg constructors and `builder()` methods are deprecated in favour of factory methods that require mandatory arguments upfront:

| 已弃用 | 替代方案 |
| --- | --- |
| `new TextContent(text)` | `TextContent.builder(text).build()` |
| `new ReadResourceResult(contents)` | `ReadResourceResult.builder(contents).build()` |
| `new GetPromptResult(description, messages)` | `GetPromptResult.builder(messages).description(description).build()` |
| `new ProgressNotification(token, progress, total, message)` | `ProgressNotification.builder(token, progress).total(total).message(message).build()` |
| `LoggingMessageNotification.builder()` | `LoggingMessageNotification.builder(level, data)` |
| `ElicitRequest.builder()` | `ElicitRequest.builder(message, requestedSchema)` |
| `CallToolRequest.builder()` | `CallToolRequest.builder(name)` |

> [!quote]- 英文原文
> | Deprecated | Replacement |
> | --- | --- |
> | `new TextContent(text)` | `TextContent.builder(text).build()` |
> | `new ReadResourceResult(contents)` | `ReadResourceResult.builder(contents).build()` |
> | `new GetPromptResult(description, messages)` | `GetPromptResult.builder(messages).description(description).build()` |
> | `new ProgressNotification(token, progress, total, message)` | `ProgressNotification.builder(token, progress).total(total).message(message).build()` |
> | `LoggingMessageNotification.builder()` | `LoggingMessageNotification.builder(level, data)` |
> | `ElicitRequest.builder()` | `ElicitRequest.builder(message, requestedSchema)` |
> | `CallToolRequest.builder()` | `CallToolRequest.builder(name)` |

### 可观测性（Observability）

#### 工具调用（Tool Calling）

工具调用操作产生的观测数据有如下变化：

> [!quote]- 英文原文
> The observations produced for tool calling operations have changed as follows:

- span 名称为 `execute_tool <tool-name>`，而不是 `tool_call <tool-name>`。

- 指标/span 属性 `gen_ai.operation.name` 的值为 `execute_tool`，而不是 `framework`。

- 新增指标/span 属性 `spring.ai.tool.type`，用于记录工具类型（例如 `function`）。

- 新增 span 属性 `spring.ai.tool.call.id`，用于记录由聊天模型识别的工具调用 ID。

> [!quote]- 英文原文
> - the span name is `execute_tool <tool-name>` instead of `tool_call <tool-name>`.
>
> - the metric/span attribute `gen_ai.operation.name` has value `execute_tool` instead of `framework`.
>
> - a new `spring.ai.tool.type` metric/span attribute has been introduced to capture the tool type (e.g. `function`).
>
> - a new `spring.ai.tool.call.id` span attribute has been introduced to capture the tool call ID, as identified by the chat model.

### 移除的模块（Removed Modules）

#### `spring-ai-hanadb-store` 模块移除（`spring-ai-hanadb-store` module removal）

`spring-ai-hanadb-store` 模块已从 Spring AI 中**移除**。

> [!quote]- 英文原文
> The `spring-ai-hanadb-store` module has been **removed** from Spring AI.

### 聊天记忆 Advisor：会话 ID 现在为必填（Chat Memory Advisors: Conversation ID Is Now Required）

对于内置的记忆 advisor（`MessageChatMemoryAdvisor` 和 `VectorStoreChatMemoryAdvisor`），会话 ID 不再是可选的。通过这两个 advisor 的每次调用都必须通过 advisor 上下文提供 `ChatMemory.CONVERSATION_ID`。如果该值缺失或为 `null`，advisor 会立即抛出 `IllegalArgumentException`。

> [!quote]- 英文原文
> The conversation ID is no longer optional for the built-in memory advisors (`MessageChatMemoryAdvisor` and `VectorStoreChatMemoryAdvisor`). Every call through these advisors must supply `ChatMemory.CONVERSATION_ID` via the advisor context. If the value is absent or `null`, the advisor throws an `IllegalArgumentException` immediately.

#### 移除：`ChatMemory.DEFAULT_CONVERSATION_ID`（Removed: `ChatMemory.DEFAULT_CONVERSATION_ID`）

常量 `ChatMemory.DEFAULT_CONVERSATION_ID`（值为 `"default"`）已从 `ChatMemory` 接口中移除。

> [!quote]- 英文原文
> The constant `ChatMemory.DEFAULT_CONVERSATION_ID` (value `"default"`) has been removed from the `ChatMemory` interface.

##### 影响（Impact）

引用该常量的代码将无法编译。

> [!quote]- 英文原文
> Code that references this constant will fail to compile.

##### 迁移（Migration）

将任何对 `ChatMemory.DEFAULT_CONVERSATION_ID` 的引用替换为显式的会话 ID 字符串，或根据你的会话/用户上下文派生的值。

> [!quote]- 英文原文
> Replace any reference to `ChatMemory.DEFAULT_CONVERSATION_ID` with an explicit conversation ID string or a value derived from your session/user context.

```java
// Before
String conversationId = ChatMemory.DEFAULT_CONVERSATION_ID;

// After
String conversationId = "my-conversation-id";
```

#### 移除：记忆 Advisor 上的 `.conversationId()` Builder 方法（Removed: `.conversationId()` Builder Method on Memory Advisors）

`.conversationId(String)` builder 方法已从 `MessageChatMemoryAdvisor.Builder` 和 `VectorStoreChatMemoryAdvisor.Builder` 中移除。不再支持在构造时设置默认会话 ID。

> [!quote]- 英文原文
> The `.conversationId(String)` builder method has been removed from `MessageChatMemoryAdvisor.Builder` and `VectorStoreChatMemoryAdvisor.Builder`. Setting a default conversation ID at construction time is no longer supported.

##### 影响（Impact）

在这些 builder 上调用 `.conversationId()` 的代码将无法编译。

> [!quote]- 英文原文
> Code that calls `.conversationId()` on any of these builders will fail to compile.

##### 迁移（Migration）

移除 `.conversationId()` builder 调用，并始终在调用时通过 advisor 上下文使用 `ChatMemory.CONVERSATION_ID` 提供会话 ID：

> [!quote]- 英文原文
> Remove the `.conversationId()` builder call and always supply the conversation ID at call time via the advisor context using `ChatMemory.CONVERSATION_ID`:

```java
// Before
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory)
        .conversationId("my-session")
        .build())
    .build();

chatClient.prompt()
    .user("Hello!")
    .call()
    .content();

// After
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
    .build();

chatClient.prompt()
    .user("Hello!")
    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, "my-session"))
    .call()
    .content();
```

#### 变更：`BaseChatMemoryAdvisor.getConversationId()` 签名（Changed: `BaseChatMemoryAdvisor.getConversationId()` Signature）

默认方法 `BaseChatMemoryAdvisor.getConversationId(Map, String)` 已被 `getConversationId(Map)` 取代。

> [!quote]- 英文原文
> The default method `BaseChatMemoryAdvisor.getConversationId(Map, String)` has been replaced by `getConversationId(Map)`.

##### 影响（Impact）

覆盖或调用双参数形式的自定义 advisor 实现将无法编译。

> [!quote]- 英文原文
> Custom advisor implementations that override or call the two-argument form will fail to compile.

##### 迁移（Migration）

将覆盖和调用点更新为单参数形式。调用该方法前，请确保上下文中始终包含 `ChatMemory.CONVERSATION_ID`。

> [!quote]- 英文原文
> Update overrides and call sites to the single-argument form. Ensure the context always contains `ChatMemory.CONVERSATION_ID` before calling the method.

```java
// Before
String conversationId = getConversationId(context, this.defaultConversationId);

// After
String conversationId = getConversationId(context); // throws if CONVERSATION_ID is absent
```

### 移除：`PromptChatMemoryAdvisor`（Removed: `PromptChatMemoryAdvisor`）

`PromptChatMemoryAdvisor` 已被移除。请使用 `MessageChatMemoryAdvisor` 作为替代。

> [!quote]- 英文原文
> `PromptChatMemoryAdvisor` has been removed. Use `MessageChatMemoryAdvisor` as a replacement.

#### 影响（Impact）

import 或引用 `PromptChatMemoryAdvisor` 的代码将无法编译。

> [!quote]- 英文原文
> Code that imports or references `PromptChatMemoryAdvisor` will fail to compile.

#### 迁移（Migration）

用 `MessageChatMemoryAdvisor` 替换 `PromptChatMemoryAdvisor`。二者的 builder API 完全相同。`MessageChatMemoryAdvisor` 不再把记忆以纯文本形式注入系统提示词，而是把对话历史直接作为提示词中的聊天消息包含进来。

> [!quote]- 英文原文
> Replace `PromptChatMemoryAdvisor` with `MessageChatMemoryAdvisor`. The builder API is identical. Instead of injecting memory as plain text into the system prompt, `MessageChatMemoryAdvisor` includes the conversation history directly as chat messages in the prompt.

```java
// Before
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(PromptChatMemoryAdvisor.builder(chatMemory).build())
    .build();

// After
ChatClient chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
    .build();
```

### ChatClient 的 Options 现在需要 Builder（ChatClient Options Now Require a Builder）

使用 `ChatClient` 时，`.options()` / `.defaultOptions()` 方法现在接受 `ChatOptions.Builder`（或任何提供方特定的 builder 子类型），而不是已经构建好的 `ChatOptions` 实例。该变更通过方法的泛型约束 `<B extends ChatOptions.Builder<?>>` 在编译期强制执行。

> [!quote]- 英文原文
> When using `ChatClient`, the `.options()` / `.defaultOptions()` methods now accept a `ChatOptions.Builder` (or any provider-specific builder subtype) rather than a fully built `ChatOptions` instance. This change is enforced at compile time by the method’s generic type constraint `<B extends ChatOptions.Builder<?>>`.

options builder 会在调用第一个 advisor 之前与模型的默认 options 合并，因此只有你显式设置的字段会覆盖默认值。

> [!quote]- 英文原文
> The options builder is merged with the model’s default options before the first advisor is called, so only the fields you explicitly set override the defaults.

```java
// Before — passing a built ChatOptions instance (no longer compiles with ChatClient)
ChatOptions opts = AnthropicChatOptions.builder()
    .maxTokens(100)
    .temperature(0.7)
    .build();
String response = chatClient.prompt("Tell me a joke")
    .options(opts)
    .call().content();

// After — pass the builder directly
String response = chatClient.prompt("Tell me a joke")
    .options(AnthropicChatOptions.builder()
        .maxTokens(100)
        .temperature(0.7))
    .call().content();
```

> [!note] 说明
> 此限制仅适用于 `ChatClient`。直接调用 `ChatModel.call(Prompt)` 时，提示词必须携带模型所期望具体类型的、已完全构建的 `ChatOptions` 实例（*例如* `AnthropicChatModel` 对应 `AnthropicChatOptions`）。`ChatModel` **不会**合并 options：如果 `Prompt.getOptions()` 非空，就原样使用；如果为 `null`，则使用模型自身的默认 options。`ChatModel` 层面不会进行部分合并。

> [!quote]- 英文原文
> This restriction applies to `ChatClient` only. When calling `ChatModel.call(Prompt)` directly, the prompt must carry a fully built `ChatOptions` instance of the concrete type expected by the model (*e.g.* `AnthropicChatOptions` for `AnthropicChatModel`). The `ChatModel` does **not** merge options: if `Prompt.getOptions()` is non-null it is used as-is; if it is `null`, the model’s own default options are used instead. No partial merging occurs at the `ChatModel` level.

#### `buildRequestPrompt` 从公共 API 中移除（`buildRequestPrompt` Removed from Public API）

`buildRequestPrompt` 方法不再是公共 API 的一部分。它此前是被误暴露的，现已恢复为其 private 或 package-private 可见性。

> [!quote]- 英文原文
> The `buildRequestPrompt` method is no longer part of the public API. It was previously exposed by mistake and has been restored to its private or package-private visibility.

### OpenAI Java SDK 迁移（OpenAI Java SDK Transition）

Spring AI 现在在 `spring-ai-openai` 模块中，底层使用官方 `openai-java` SDK 来处理所有 OpenAI 模型（Chat、Embeddings、Image、Audio Speech、Audio Transcription 和 Moderation）。

> [!quote]- 英文原文
> Spring AI now uses the official `openai-java` SDK under the hood for all OpenAI models (Chat, Embeddings, Image, Audio Speech, Audio Transcription, and Moderation) in the `spring-ai-openai` module.

对 `spring-ai-openai` 模块的现有用户来说，这一过渡应当是无缝的，**预计不会出现重大的破坏性变更**。所有属性（前缀为 `spring.ai.openai.*`）、builder 和 options 均完全保留。已有的 `extraBody` 配置参数会透明地映射到底层 `openai-java` SDK 中的 `additionalBodyProperties`。

> [!quote]- 英文原文
> The transition should be seamless, and **no major breaking changes are expected** for existing users of the `spring-ai-openai` module. All properties (with the `spring.ai.openai.*` prefix), builders, and options remain fully intact. The existing `extraBody` configuration parameter transparently maps to the underlying `additionalBodyProperties` in the `openai-java` SDK.

#### spring-ai-azure-openai 模块移除（spring-ai-azure-openai module removal）

`spring-ai-azure-openai` 模块（及其关联的 Spring Boot starter `spring-ai-starter-model-azure-openai` 和自动配置 `spring-ai-autoconfigure-model-azure-openai`）已从 Spring AI 中**移除**。

> [!quote]- 英文原文
> The `spring-ai-azure-openai` module (and its associated Spring Boot starter `spring-ai-starter-model-azure-openai` and auto-configuration `spring-ai-autoconfigure-model-azure-openai`) have been **removed** from Spring AI.

现有用户应改用 `spring-ai-openai` 模块（及相关的 starter 和自动配置），并相应地调整类名（例如去掉 `Azure` 前缀）和配置属性。

> [!quote]- 英文原文
> Existing users should use the `spring-ai-openai` module (and related starter and auto-configuration) instead and adapt class names (by removing the `Azure` prefix for example) and configuration properties accordingly.

#### `spring-ai-openai-sdk` 模块移除（`spring-ai-openai-sdk` module removal）

`spring-ai-openai-sdk` 模块（及其关联的 Spring Boot starter `spring-ai-starter-model-openai-sdk` 和自动配置 `spring-ai-autoconfigure-model-openai-sdk`）已从 Spring AI 中**移除**。

> [!quote]- 英文原文
> The `spring-ai-openai-sdk` module (and its associated Spring Boot starter `spring-ai-starter-model-openai-sdk` and auto-configuration `spring-ai-autoconfigure-model-openai-sdk`) have been **removed** from Spring AI.

现有用户应改用 `spring-ai-openai` 模块（及相关的 starter 和自动配置），并相应地调整类名（例如去掉 `Sdk` 后缀）和配置属性。

> [!quote]- 英文原文
> Existing users should use the `spring-ai-openai` module (and related starter and auto-configuration) instead and adapt class names accordingly (by removing the `Sdk` suffix for example) and configuration properties accordingly.

#### `spring-ai-oci-genai` 模块移除（`spring-ai-oci-genai` module removal）

相关模块现在可以在 [github.com/oracle/spring-cloud-oracle/tree/main/spring-ai-oracle](https://github.com/oracle/spring-cloud-oracle/tree/main/spring-ai-oracle) 找到。

> [!quote]- 英文原文
> The related modules can now be found at [github.com/oracle/spring-cloud-oracle/tree/main/spring-ai-oracle](https://github.com/oracle/spring-cloud-oracle/tree/main/spring-ai-oracle).

### MCP Java SDK 升级到 2.0.0（MCP Java SDK Upgraded to 2.0.0）

Spring AI 2.0.0 将 MCP Java SDK 从 `1.1.x` 升级到 `2.0.0`。该版本在 SDK 层面引入了若干破坏性变更，可能会影响直接与 MCP 类型交互的应用。

> [!quote]- 英文原文
> Spring AI 2.0.0 upgrades the MCP Java SDK from `1.1.x` to `2.0.0`. This release introduces several breaking changes at the SDK level that may affect applications that interact with MCP types directly.

#### 服务器端工具输入校验默认启用（Server-Side Tool Input Validation Enabled by Default）

MCP 服务器现在会在调用工具处理器之前，根据工具的 JSON schema 校验传入的工具参数。校验失败会产生一个 `isError=true` 并带有描述性错误消息的 `CallToolResult`。

> [!quote]- 英文原文
> MCP servers now validate incoming tool arguments against the tool’s JSON schema before invoking the tool handler. Failed validation produces a `CallToolResult` with `isError=true` and a descriptive error message.

##### 影响（Impact）

此前接受宽松类型或缺失工具参数的现有 MCP 服务器，现在可能会向发送不符合规范参数的客户端返回校验错误。

> [!quote]- 英文原文
> Existing MCP servers that previously accepted loosely-typed or missing tool arguments may now return validation errors to clients that send non-conforming arguments.

##### 迁移（Migration）

请确保你的工具定义携带准确的 JSON schema，并且所有客户端都发送符合规范的参数。若要禁用校验并恢复 2.0 之前的行为，请在服务器 builder 上设置 `validateToolInputs(false)`：

> [!quote]- 英文原文
> Ensure that your tool definitions carry accurate JSON schemas and that all clients send conforming arguments. To disable validation and restore the pre-2.0 behavior, set `validateToolInputs(false)` on the server builder:

```java
McpServer.sync(transportProvider)
    .validateToolInputs(false)
    .tool(myTool, handler)
    .build();
```

> [!note] 说明
> 使用 `@McpTool` 注解时，Spring AI 会自动根据方法参数生成 JSON schema。这些 schema 与内置校验器兼容，无需额外操作。

> [!quote]- 英文原文
> When using `@McpTool` annotations, Spring AI generates JSON schemas from method parameters automatically. These schemas are compatible with the built-in validator and require no extra action.

#### `Tool.inputSchema` 从 `JsonSchema` 改为 `Map<String, Object>`（`Tool.inputSchema` Changed from `JsonSchema` to `Map<String, Object>`）

`McpSchema.Tool.inputSchema()`（以及 `outputSchema()`）现在返回 `Map<String, Object>`，而不是原来的 `JsonSchema` record。这样可以让任意的 JSON Schema 方言关键字（`$ref`、`unevaluatedProperties`、厂商扩展）完整往返而不会被裁剪。

> [!quote]- 英文原文
> `McpSchema.Tool.inputSchema()` (and `outputSchema()`) now returns `Map<String, Object>` instead of the former `JsonSchema` record. This allows arbitrary JSON Schema dialect keywords (`$ref`, `unevaluatedProperties`, vendor extensions) to round-trip without being trimmed.

##### 影响（Impact）

把 `tool.inputSchema()` 当作 `JsonSchema` 对象使用的代码将无法编译。

> [!quote]- 英文原文
> Code that uses `tool.inputSchema()` as a `JsonSchema` object will fail to compile.

##### 迁移（Migration）

请改用 `Map<String, Object>`：

> [!quote]- 英文原文
> Switch to `Map<String, Object>`:

```java
// Before
McpSchema.JsonSchema schema = tool.inputSchema();

// After
Map<String, Object> schema = tool.inputSchema();
```

通过 `McpSchema.Tool.Builder` 构造工具时，已弃用的 `inputSchema(JsonSchema)` 辅助方法仍出于向后兼容而保留，但建议优先使用 `inputSchema(Map)` 或 `inputSchema(McpJsonMapper, String)`。

> [!quote]- 英文原文
> When constructing tools via `McpSchema.Tool.Builder`, the deprecated `inputSchema(JsonSchema)` helper is still available for backwards compatibility, but prefer `inputSchema(Map)` or `inputSchema(McpJsonMapper, String)`.

> [!note] 说明
> 使用 `@McpTool` 注解或 Spring AI 的 `SyncMcpToolProvider` / `AsyncMcpToolProvider` 的应用不受影响——Spring AI 会在内部处理 schema 生成。

> [!quote]- 英文原文
> Applications that use `@McpTool` annotations or Spring AI’s `SyncMcpToolProvider` / `AsyncMcpToolProvider` are not affected — Spring AI handles schema generation internally.

#### `Builder.customizeRequest()` 从 HTTP 客户端传输中移除（`Builder.customizeRequest()` Removed from HTTP Client Transports）

已弃用的 `Builder.customizeRequest()` 方法已从 `HttpClientSseClientTransport.Builder` 和 `HttpClientStreamableHttpTransport.Builder` 中移除。

> [!quote]- 英文原文
> The deprecated `Builder.customizeRequest()` method has been removed from `HttpClientSseClientTransport.Builder` and `HttpClientStreamableHttpTransport.Builder`.

##### 影响（Impact）

任何直接在这些 builder 类型上调用 `.customizeRequest()` 的代码将无法编译。

> [!quote]- 英文原文
> Any code calling `.customizeRequest()` directly on these builder types will fail to compile.

##### 迁移（Migration）

将 `customizeRequest()` 替换为 `httpRequestCustomizer()`（同步）或 `asyncHttpRequestCustomizer()`（异步）：

> [!quote]- 英文原文
> Replace `customizeRequest()` with `httpRequestCustomizer()` (sync) or `asyncHttpRequestCustomizer()` (async):

```java
// Before
HttpClientSseClientTransport.builder(baseUrl)
    .customizeRequest(req -> req.header("Authorization", "Bearer token"))
    .build();

// After
HttpClientSseClientTransport.builder(baseUrl)
    .httpRequestCustomizer(req -> req.header("Authorization", "Bearer token"))
    .build();
```

> [!note] 说明
> 如果你已经迁移到 `McpClientCustomizer<B>` API，则无需进一步操作。

> [!quote]- 英文原文
> If you already migrated to the `McpClientCustomizer<B>` API, no further action is required.

#### 移除 sealed 的 MCP Schema 接口（Sealed MCP Schema Interfaces Removed）

以下接口不再是 `sealed`：`McpSchema.JSONRPCMessage`、`McpSchema.Request`、`McpSchema.Result`、`McpSchema.Notification`、`McpSchema.ResourceContents`、`McpSchema.CompleteReference` 和 `McpSchema.Content`。

> [!quote]- 英文原文
> The following interfaces are no longer `sealed`: `McpSchema.JSONRPCMessage`, `McpSchema.Request`, `McpSchema.Result`, `McpSchema.Notification`, `McpSchema.ResourceContents`, `McpSchema.CompleteReference`, and `McpSchema.Content`.

##### 影响（Impact）

针对这些类型的穷尽式 `switch` 表达式如果依赖 sealed 层次结构来保证完整性，现在不添加 `default` 分支将无法编译。

> [!quote]- 英文原文
> Exhaustive `switch` expressions over these types that relied on the sealed hierarchy for completeness no longer compile without a `default` branch.

##### 迁移（Migration）

在这些类型的任何穷尽式 `switch` 中添加 `default` 分支：

> [!quote]- 英文原文
> Add a `default` branch to any exhaustive `switch` over these types:

```java
// Before (no default needed when McpSchema.Content was sealed)
String text = switch (content) {
    case McpSchema.TextContent tc   -> tc.text();
    case McpSchema.ImageContent ic  -> "[image]";
    case McpSchema.EmbeddedResource er -> "[resource]";
};

// After
String text = switch (content) {
    case McpSchema.TextContent tc   -> tc.text();
    case McpSchema.ImageContent ic  -> "[image]";
    case McpSchema.EmbeddedResource er -> "[resource]";
    default -> throw new IllegalArgumentException("Unknown content type: " + content);
};
```

> [!note] 说明
> 此变更不太可能影响大多数通过注解或 Spring AI 的更高级抽象与 MCP 交互的 Spring AI 用户。

> [!quote]- 英文原文
> This change is unlikely to affect most Spring AI users who interact with MCP through annotations or Spring AI’s higher-level abstractions.

### `Usage` 上的统一缓存用量指标（Unified Cache Usage Metrics on `Usage`）

`org.springframework.ai.chat.metadata.Usage` 接口新增了两个默认方法：`getCacheReadInputTokens()` 和 `getCacheWriteInputTokens()`。当提供方不报告相应数值时，两者都返回 `null`。

> [!quote]- 英文原文
> The `org.springframework.ai.chat.metadata.Usage` interface gains two default methods, `getCacheReadInputTokens()` and `getCacheWriteInputTokens()`. Both return `null` when the provider doesn’t report a value.

Anthropic、Bedrock Converse、OpenAI 和 Google GenAI 会填充这些值：Anthropic 和 Bedrock 双向都支持，OpenAI 和 Google 仅支持缓存读取。

> [!quote]- 英文原文
> Anthropic, Bedrock Converse, OpenAI, and Google GenAI populate them: Anthropic and Bedrock in both directions, OpenAI and Google for cache reads only.

为获取这些数值而强转为原生类型或读取提供方特定元数据键的代码，可以改用这些接口方法。示例参见[[Response Metadata and Token Usage#提示词缓存用量指标（Prompt Cache Usage Metrics）|提示词缓存用量指标]]。

> [!quote]- 英文原文
> Code that cast to native types or read provider-specific metadata keys for these numbers can switch to the interface methods. See [[Response Metadata and Token Usage#提示词缓存用量指标（Prompt Cache Usage Metrics）|Prompt Cache Usage Metrics]] for examples.

### Anthropic 模块（Anthropic Module）

`spring-ai-anthropic` 现在构建在 `com.anthropic:anthropic-java` 之上，而不是手写的 `RestClient` / `WebClient` 实现。

> [!quote]- 英文原文
> `spring-ai-anthropic` is now built on `com.anthropic:anthropic-java` instead of the hand-rolled `RestClient` / `WebClient` implementation.

对大多数应用来说，这一变更是不言而喻的。Maven artifact、`spring.ai.anthropic.*` 配置，以及 `AnthropicChatModel` / `AnthropicChatOptions` / `ChatClient` API 均予以保留，通过 `ChatClient` 或 `ChatModel.call(Prompt)` 的代码无需更新。

> [!quote]- 英文原文
> For most applications the change is transparent. The Maven artifact, the `spring.ai.anthropic.*` configuration, and the `AnthropicChatModel` / `AnthropicChatOptions` / `ChatClient` API are preserved, and code that goes through `ChatClient` or `ChatModel.call(Prompt)` does not need updates.

从 `org.springframework.ai.anthropic.api` import 的代码、使用 `AnthropicApi` 参数构造 `AnthropicChatModel` 的代码，或依赖旧的 `maxTokens` 默认值的代码，则确实需要关注。

> [!quote]- 英文原文
> Code that imported from `org.springframework.ai.anthropic.api`, constructed `AnthropicChatModel` with an `AnthropicApi` argument, or depended on the old `maxTokens` default does need attention.

#### 影响（Impact）

- `org.springframework.ai.anthropic.api.AnthropicApi` 及其所有嵌套 record 类型（`ChatCompletionRequest`、`ContentBlock`、`Tool`、`ToolChoice*`、流式事件 record）均已移除。引用它们的代码将无法编译。

- 公共的 `AnthropicChatModel(AnthropicApi, AnthropicChatOptions, …)` 构造函数已移除。请使用 `AnthropicChatModel.builder()`。

- `AnthropicChatOptions#maxTokens` 的默认值从 `500` 改为 `4096`。触及旧上限的响应现在会运行得更久，token 用量也相应增加。

- `AnthropicCacheOptions`、`AnthropicCacheStrategy`、`AnthropicCacheTtl`、`CacheBreakpointTracker` 和 `CacheEligibilityResolver` 已从 `api`（及 `api.utils`）移至根包 `org.springframework.ai.anthropic`。

- `AnthropicCacheType`、`StreamHelper` 和 `metadata.AnthropicRateLimit` 已被移除；现在直接使用等价的 SDK 类型（`CacheControlEphemeral`、`AsyncStreamResponse<RawMessageStreamEvent>`、`RateLimitException`）。

- `CitationDocument` 已重命名为 `AnthropicCitationDocument`。

- `com.anthropic:anthropic-java` 会通过传递依赖把 `com.squareup.okhttp3:okhttp` 带入 classpath。

> [!quote]- 英文原文
> - `org.springframework.ai.anthropic.api.AnthropicApi` and all its nested record types (`ChatCompletionRequest`, `ContentBlock`, `Tool`, `ToolChoice*`, streaming event records) are gone. Code referencing these will not compile.
>
> - The public `AnthropicChatModel(AnthropicApi, AnthropicChatOptions, …​)` constructor is gone. Use `AnthropicChatModel.builder()`.
>
> - `AnthropicChatOptions#maxTokens` defaults to `4096` instead of `500`. Responses that hit the old cap will now run longer, with correspondingly higher token usage.
>
> - `AnthropicCacheOptions`, `AnthropicCacheStrategy`, `AnthropicCacheTtl`, `CacheBreakpointTracker`, and `CacheEligibilityResolver` moved out of `api` (and `api.utils`) into the root `org.springframework.ai.anthropic` package.
>
> - `AnthropicCacheType`, `StreamHelper`, and `metadata.AnthropicRateLimit` were removed; the equivalent SDK types (`CacheControlEphemeral`, `AsyncStreamResponse<RawMessageStreamEvent>`, `RateLimitException`) are used directly.
>
> - `CitationDocument` was renamed to `AnthropicCitationDocument`.
>
> - `com.anthropic:anthropic-java` brings `com.squareup.okhttp3:okhttp` onto the classpath transitively.

#### 迁移（Migration）

更新已移动的缓存类与引用类的 import：

> [!quote]- 英文原文
> Update imports for the moved cache and citation classes:

| 之前 | 之后 |
| --- | --- |
| `org.springframework.ai.anthropic.api.AnthropicCacheOptions` | `org.springframework.ai.anthropic.AnthropicCacheOptions` |
| `org.springframework.ai.anthropic.api.AnthropicCacheStrategy` | `org.springframework.ai.anthropic.AnthropicCacheStrategy` |
| `org.springframework.ai.anthropic.api.AnthropicCacheTtl` | `org.springframework.ai.anthropic.AnthropicCacheTtl` |
| `org.springframework.ai.anthropic.api.utils.CacheBreakpointTracker` | `org.springframework.ai.anthropic.CacheBreakpointTracker` |
| `org.springframework.ai.anthropic.api.utils.CacheEligibilityResolver` | `org.springframework.ai.anthropic.CacheEligibilityResolver` |
| `org.springframework.ai.anthropic.api.CitationDocument` | `org.springframework.ai.anthropic.AnthropicCitationDocument` |

> [!quote]- 英文原文
> | Before | After |
> | --- | --- |
> | `org.springframework.ai.anthropic.api.AnthropicCacheOptions` | `org.springframework.ai.anthropic.AnthropicCacheOptions` |
> | `org.springframework.ai.anthropic.api.AnthropicCacheStrategy` | `org.springframework.ai.anthropic.AnthropicCacheStrategy` |
> | `org.springframework.ai.anthropic.api.AnthropicCacheTtl` | `org.springframework.ai.anthropic.AnthropicCacheTtl` |
> | `org.springframework.ai.anthropic.api.utils.CacheBreakpointTracker` | `org.springframework.ai.anthropic.CacheBreakpointTracker` |
> | `org.springframework.ai.anthropic.api.utils.CacheEligibilityResolver` | `org.springframework.ai.anthropic.CacheEligibilityResolver` |
> | `org.springframework.ai.anthropic.api.CitationDocument` | `org.springframework.ai.anthropic.AnthropicCitationDocument` |

`AnthropicCacheStrategy`（`NONE`、`TOOLS_ONLY`、`SYSTEM_ONLY`、`SYSTEM_AND_TOOLS`、`CONVERSATION_HISTORY`）和 `AnthropicCacheTtl`（`FIVE_MINUTES`、`ONE_HOUR`）保持相同的枚举值。

> [!quote]- 英文原文
> `AnthropicCacheStrategy` (`NONE`, `TOOLS_ONLY`, `SYSTEM_ONLY`, `SYSTEM_AND_TOOLS`, `CONVERSATION_HISTORY`) and `AnthropicCacheTtl` (`FIVE_MINUTES`, `ONE_HOUR`) keep the same enum values.

将直接使用构造函数改为使用 builder：

> [!quote]- 英文原文
> Replace direct constructor usage with the builder:

```java
// Before
AnthropicApi anthropicApi = new AnthropicApi(apiKey);
AnthropicChatModel chatModel = new AnthropicChatModel(anthropicApi, options);

// After
AnthropicChatModel chatModel = AnthropicChatModel.builder()
    .apiKey(apiKey)
    .defaultOptions(options)
    .build();
```

如果你依赖 `500` token 的默认值来限制成本，请显式设置它：

> [!quote]- 英文原文
> If you relied on the `500`-token default to bound costs, set it explicitly:

```java
AnthropicChatOptions.builder()
    .maxTokens(500)
    // ...
    .build();
```

[[Anthropic Module to the Official SDK|将 Anthropic 模块迁移到官方 Java SDK]] 介绍了其余内容：直接访问 SDK、流式行为、提示词缓存、引用以及被移除的类型。

> [!quote]- 英文原文
> [[Anthropic Module to the Official SDK|Migrating the Anthropic Module to the Official Java SDK]] covers the rest: direct SDK access, streaming behavior, prompt caching, citations, and removed types.

#### 新增的聊天 Options（New Chat Options）

`spring-ai-anthropic` 还新增了四个聊天选项。每一项的完整参考见 [[Anthropic Chat|Anthropic Chat]]；以下是重点：

> [!quote]- 英文原文
> `spring-ai-anthropic` also gains four new chat options. The full reference for each is in [[Anthropic Chat|Anthropic Chat]]; the highlights:

| 选项 | 新增内容 |
| --- | --- |
| Thinking 显示 | `thinkingEnabled` / `thinkingAdaptive` builder 上的 `Display.SUMMARIZED` 和 `Display.OMITTED`，让 Claude 可以使用思考预算而不必暴露完整的推理过程。 |
| 服务层级 | Anthropic 的优先容量层级提供 `AnthropicServiceTier.AUTO` / `STANDARD_ONLY`。属性：`spring.ai.anthropic.chat.service-tier`。 |
| 内置网页搜索 | `AnthropicWebSearchTool` 让 Claude 在请求期间搜索网页。相关属性位于 `spring.ai.anthropic.chat.web-search-tool.*`。 |
| 推理地理 | `inferenceGeo("us")` 或 `inferenceGeo("eu")` 用于数据驻留路由。属性：`spring.ai.anthropic.chat.inference-geo`。 |

> [!quote]- 英文原文
> | Option | What it adds |
> | --- | --- |
> | Thinking display | `Display.SUMMARIZED` and `Display.OMITTED` on the `thinkingEnabled` / `thinkingAdaptive` builders, so Claude can use a thinking budget without surfacing the full reasoning. |
> | Service tier | `AnthropicServiceTier.AUTO` / `STANDARD_ONLY` for Anthropic’s priority capacity tier. Property `spring.ai.anthropic.chat.service-tier`. |
> | Built-in web search | `AnthropicWebSearchTool` lets Claude search the web during a request. Properties under `spring.ai.anthropic.chat.web-search-tool.*`. |
> | Inference geo | `inferenceGeo("us")` or `inferenceGeo("eu")` for data-residency routing. Property `spring.ai.anthropic.chat.inference-geo`. |

> [!note] 说明
> 如果你是从 `1.1.x`（或 `1.0.x`）升级，完整的 `RestClient` → SDK 迁移指南请参见[[Anthropic Module to the Official SDK|将 Anthropic 模块迁移到官方 Java SDK]]。

> [!quote]- 英文原文
> If you are upgrading from `1.1.x` (or `1.0.x`), see [[Anthropic Module to the Official SDK|Migrating the Anthropic Module to the Official Java SDK]] for the full `RestClient` → SDK transition guide.

### MCP 注解迁移到 Spring AI 中（MCP Annotations Migrated into Spring AI）

外部库 `org.springaicommunity:mcp-annotations` 已不再作为 `mcp-annotations` 模块的依赖。它的类现在以新的包结构成为 Spring AI 自身的一部分。

> [!quote]- 英文原文
> The `org.springaicommunity:mcp-annotations` external library has been removed as a dependency of the `mcp-annotations` module. Its classes are now part of Spring AI itself under a new package structure.

#### 影响（Impact）

- 所有 MCP 注解类与 provider 类都有了新的全限定名。

- Spring AI 不再通过传递依赖提供 `org.springaicommunity:mcp-annotations` artifact。

- 任何从 `org.springaicommunity.mcp.*` import 的代码都将无法编译。

> [!quote]- 英文原文
> - All MCP annotation and provider classes have new fully-qualified names.
>
> - The `org.springaicommunity:mcp-annotations` artifact is no longer provided transitively by Spring AI.
>
> - Any code importing from `org.springaicommunity.mcp.*` will fail to compile.

#### 包重命名（Package Rename）

| 旧包 | 新包 |
| --- | --- |
| `org.springaicommunity.mcp.annotation.*` | `org.springframework.ai.mcp.annotation.*` |
| `org.springaicommunity.mcp.method.*` | `org.springframework.ai.mcp.annotation.method.*` |
| `org.springaicommunity.mcp.provider.*` | `org.springframework.ai.mcp.annotation.provider.*` |

> [!quote]- 英文原文
> | Old Package | New Package |
> | --- | --- |
> | `org.springaicommunity.mcp.annotation.*` | `org.springframework.ai.mcp.annotation.*` |
> | `org.springaicommunity.mcp.method.*` | `org.springframework.ai.mcp.annotation.method.*` |
> | `org.springaicommunity.mcp.provider.*` | `org.springframework.ai.mcp.annotation.provider.*` |

#### 迁移（Migration）

更新应用代码中的所有 import：

> [!quote]- 英文原文
> Update all imports in your application code:

```java
// Before
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpPrompt;
import org.springaicommunity.mcp.annotation.McpResource;
import org.springaicommunity.mcp.annotation.McpSampling;
import org.springaicommunity.mcp.provider.tool.SyncMcpToolProvider;
import org.springaicommunity.mcp.provider.prompt.AsyncMcpPromptProvider;

// After
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.ai.mcp.annotation.McpResource;
import org.springframework.ai.mcp.annotation.McpSampling;
import org.springframework.ai.mcp.annotation.provider.tool.SyncMcpToolProvider;
import org.springframework.ai.mcp.annotation.provider.prompt.AsyncMcpPromptProvider;
```

如果你将 `org.springaicommunity:mcp-annotations` 声明为直接的 Maven 或 Gradle 依赖，请移除它——这些类现在由 Spring AI 的 `spring-ai-mcp-annotations` 模块提供。

> [!quote]- 英文原文
> If you declared `org.springaicommunity:mcp-annotations` as a direct Maven or Gradle dependency, remove it — the classes are now provided by Spring AI’s `spring-ai-mcp-annotations` module.

#### 使用 OpenRewrite 自动迁移（Automated Migration with OpenRewrite）

你可以使用提供的 OpenRewrite recipe 自动化所有 import 和依赖变更。

> [!quote]- 英文原文
> You can automate all import and dependency changes using the provided OpenRewrite recipe.

从命令行应用 [`migrate-to-2-0-0-M3.yaml`](https://github.com/spring-projects/spring-ai/blob/main/src/rewrite/migrate-to-2-0-0-M3.yaml) recipe：

> [!quote]- 英文原文
> Apply the [`migrate-to-2-0-0-M3.yaml`](https://github.com/spring-projects/spring-ai/blob/main/src/rewrite/migrate-to-2-0-0-M3.yaml) recipe from the command line:

```shell
mvn org.openrewrite.maven:rewrite-maven-plugin:6.32.0:run \
  -Drewrite.configLocation=https://raw.githubusercontent.com/spring-projects/spring-ai/refs/heads/main/src/rewrite/migrate-to-2-0-0-M3.yaml \
  -Drewrite.activeRecipes=org.springframework.ai.migration.M3MigrateMcpAnnotations \
  -Dmaven.compiler.failOnError=false
```

该 recipe 会自动执行以下两项变更：

> [!quote]- 英文原文
> The recipe performs two changes automatically:

1. **移除** Maven 依赖 `org.springaicommunity:mcp-annotations`。

2. **重写**所有 `.java` 文件中的 `import` 语句，使其指向新的 `org.springframework.ai.mcp.annotation.*` 包。

> [!quote]- 英文原文
> 1. **Removes** the `org.springaicommunity:mcp-annotations` Maven dependency.
>
> 2. **Rewrites** all `import` statements across `.java` files to point to the new `org.springframework.ai.mcp.annotation.*` packages.

如需一次运行所有 M3 迁移，请改为启用总括 recipe `org.springframework.ai.migration.MigrateToSpringAI200M3`。

> [!quote]- 英文原文
> To run all M3 migrations at once, activate the umbrella recipe `org.springframework.ai.migration.MigrateToSpringAI200M3` instead.

### MCP Spring 传输模块迁移到 Spring AI（MCP Spring Transport Modules Moved to Spring AI）

`mcp-spring-webflux` 和 `mcp-spring-webmvc` 传输模块不再由 MCP Java SDK 发布。从 Spring AI 2.0 开始，它们成为 Spring AI 项目本身的一部分。

> [!quote]- 英文原文
> The `mcp-spring-webflux` and `mcp-spring-webmvc` transport modules are no longer shipped by the MCP Java SDK. Starting with Spring AI 2.0, they are part of the Spring AI project itself.

#### 影响（Impact）

- 两个 artifact 的 Maven group ID 均已变更。

- 所有 Spring 特有传输类的 Java 包名均已变更。

- MCP Java SDK 版本要求从 `0.18.x` 提升到 `1.0.x`。

> [!quote]- 英文原文
> - The Maven group ID for both artifacts has changed.
>
> - Java package names for all Spring-specific transport classes have changed.
>
> - The MCP Java SDK version requirement has been bumped from `0.18.x` to `1.0.x`.

#### Maven 依赖 Group ID 变更（Maven Dependency Group ID Change）

之前

> [!quote]- 英文原文
> Before

```xml
<dependency>
    <groupId>io.modelcontextprotocol.sdk</groupId>
    <artifactId>mcp-spring-webflux</artifactId>
</dependency>

<dependency>
    <groupId>io.modelcontextprotocol.sdk</groupId>
    <artifactId>mcp-spring-webmvc</artifactId>
</dependency>
```

之后

> [!quote]- 英文原文
> After

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>mcp-spring-webflux</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>mcp-spring-webmvc</artifactId>
</dependency>
```

> [!note] 说明
> 使用 `spring-ai-bom` 或 Spring AI MCP starter（`spring-ai-starter-mcp-server-webflux`、`spring-ai-starter-mcp-server-webmvc`、`spring-ai-starter-mcp-client-webflux`）时，**无需显式指定版本**——BOM 会自动管理。

> [!quote]- 英文原文
> When using the `spring-ai-bom` or a Spring AI MCP starter (`spring-ai-starter-mcp-server-webflux`, `spring-ai-starter-mcp-server-webmvc`, `spring-ai-starter-mcp-client-webflux`), **no explicit version is needed** — the BOM manages it automatically.

#### Java 包迁移（Java Package Relocation）

所有 Spring 特有的传输类都已迁移到 `org.springframework.ai` 的包下。

> [!quote]- 英文原文
> All Spring-specific transport classes have moved to `org.springframework.ai` packages.

表 1. 服务器传输

| 类 | 旧包 | 新包 |
| --- | --- | --- |
| `WebFluxSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
| `WebFluxStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
| `WebFluxStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
| `WebMvcSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
| `WebMvcStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
| `WebMvcStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |

> [!quote]- 英文原文
> Table 1. Server transports
>
> | Class | Old package | New package |
> | --- | --- | --- |
> | `WebFluxSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
> | `WebFluxStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
> | `WebFluxStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
> | `WebMvcSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
> | `WebMvcStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
> | `WebMvcStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |

表 2. 客户端传输

| 类 | 旧包 | 新包 |
| --- | --- | --- |
| `WebFluxSseClientTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |
| `WebClientStreamableHttpTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |

> [!quote]- 英文原文
> Table 2. Client transports
>
> | Class | Old package | New package |
> | --- | --- | --- |
> | `WebFluxSseClientTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |
> | `WebClientStreamableHttpTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |

#### 迁移（Migration）

更新你的 Java import：

> [!quote]- 英文原文
> Update your Java imports:

```java
// Before
import io.modelcontextprotocol.server.transport.WebFluxSseServerTransportProvider;
import io.modelcontextprotocol.server.transport.WebMvcSseServerTransportProvider;
import io.modelcontextprotocol.client.transport.WebFluxSseClientTransport;
import io.modelcontextprotocol.client.transport.WebClientStreamableHttpTransport;

// After
import org.springframework.ai.mcp.server.webflux.transport.WebFluxSseServerTransportProvider;
import org.springframework.ai.mcp.server.webmvc.transport.WebMvcSseServerTransportProvider;
import org.springframework.ai.mcp.client.webflux.transport.WebFluxSseClientTransport;
import org.springframework.ai.mcp.client.webflux.transport.WebClientStreamableHttpTransport;
```

> [!note] 说明
> 如果你完全依赖通过 Spring AI starter 提供的 Spring Boot 自动配置，**无需修改任何 Java 代码**。只需按上文所述更新 `pom.xml`/`build.gradle` 中的依赖坐标。

> [!quote]- 英文原文
> If you rely exclusively on Spring Boot auto-configuration via the Spring AI starters, **no Java code changes are required**. Only update your `pom.xml`/`build.gradle` dependency coordinates as described above.

完整的 MCP 传输迁移参考，参见[[MCP Changes in 2.0|升级到 Spring AI 2.0]]。

> [!quote]- 英文原文
> For the full MCP transport migration reference, see [[MCP Changes in 2.0|Upgrading to Spring AI 2.0]].

#### 使用 OpenRewrite 自动迁移（Automated Migration with OpenRewrite）

你可以使用提供的 OpenRewrite recipe 自动化所有 Maven 依赖与 Java import 的变更：

> [!quote]- 英文原文
> You can automate all Maven dependency and Java import changes using the provided OpenRewrite recipe:

```shell
mvn org.openrewrite.maven:rewrite-maven-plugin:6.32.0:run \
  -Drewrite.configLocation=https://raw.githubusercontent.com/spring-projects/spring-ai/refs/heads/main/src/rewrite/migrate-to-2-0-0-M3.yaml \
  -Drewrite.activeRecipes=org.springframework.ai.migration.M3MigrateMcpSpringTransports \
  -Dmaven.compiler.failOnError=false
```

> [!important] 重要
> 如果你的项目声明了 `io.modelcontextprotocol.sdk:mcp-spring-webflux` 或 `mcp-spring-webmvc` 而**没有**显式指定 `<version>`（版本由 BOM 管理），Maven 将拒绝解析 `pom.xml`，recipe 也永远不会运行。请先修补这些文件，然后再运行 OpenRewrite：

> [!quote]- 英文原文
> If your project declares `io.modelcontextprotocol.sdk:mcp-spring-webflux` or `mcp-spring-webmvc` **without** an explicit `<version>` (version managed via a BOM), Maven will refuse to parse the `pom.xml` and the recipe will never run. Pre-patch those files first, then run OpenRewrite:

  ```shell
  # Step 1 – patch the groupIds directly so Maven can load the modules
  find . -name "pom.xml" -print0 \
    | xargs -0 perl -i -0pe \
      's{<groupId>io\.modelcontextprotocol\.sdk</groupId>(\s+)<artifactId>mcp-spring-webflux</artifactId>}{<groupId>org.springframework.ai</groupId>$1<artifactId>mcp-spring-webflux</artifactId>}g;
       s{<groupId>io\.modelcontextprotocol\.sdk</groupId>(\s+)<artifactId>mcp-spring-webmvc</artifactId>}{<groupId>org.springframework.ai</groupId>$1<artifactId>mcp-spring-webmvc</artifactId>}g'

  # Step 2 – run OpenRewrite to migrate Java imports and remaining POM changes
  mvn org.openrewrite.maven:rewrite-maven-plugin:6.32.0:run \
    -Drewrite.configLocation=https://raw.githubusercontent.com/spring-projects/spring-ai/refs/heads/main/src/rewrite/migrate-to-2-0-0-M3.yaml \
    -Drewrite.activeRecipes=org.springframework.ai.migration.M3MigrateMcpSpringTransports \
    -Dmaven.compiler.failOnError=false
  ```

如需一次运行所有 M3 迁移，请改为启用总括 recipe `org.springframework.ai.migration.MigrateToSpringAI200M3`。

> [!quote]- 英文原文
> To run all M3 migrations at once, activate the umbrella recipe `org.springframework.ai.migration.MigrateToSpringAI200M3` instead.

### MCP 客户端 Customizer API 合并（MCP Client Customizer API Consolidated）

`McpAsyncClientCustomizer` 和 `McpSyncClientCustomizer` 已被移除，并由单一的泛型接口 `McpClientCustomizer<B>` 取代。

> [!quote]- 英文原文
> `McpAsyncClientCustomizer` and `McpSyncClientCustomizer` have been removed and replaced by a single generic interface `McpClientCustomizer<B>`.

#### 影响（Impact）

- `McpAsyncClientCustomizer` 已不存在——任何实现该接口的 bean 都会编译出错。

- `McpSyncClientCustomizer` 已不存在——任何实现该接口的 bean 都会编译出错。

- `McpSyncClientConfigurer` 和 `McpAsyncClientConfigurer` 的构造函数现在接受 `List<McpClientCustomizer<…>>`，而不是旧的按类型划分的列表。

- 在基于 HttpClient 的传输自动配置（`SseHttpClientTransportAutoConfiguration`、`StreamableHttpHttpClientTransportAutoConfiguration`）中，SDK 层面的 `McpSyncHttpClientRequestCustomizer` 和 `McpAsyncHttpClientRequestCustomizer` bean **不再被应用**。传输层面的定制现在分别通过 `McpClientCustomizer<HttpClientSseClientTransport.Builder>` 和 `McpClientCustomizer<HttpClientStreamableHttpTransport.Builder>` 进行。

> [!quote]- 英文原文
> - `McpAsyncClientCustomizer` no longer exists — compile error for any implementing bean.
>
> - `McpSyncClientCustomizer` no longer exists — compile error for any implementing bean.
>
> - `McpSyncClientConfigurer` and `McpAsyncClientConfigurer` constructors now accept `List<McpClientCustomizer<…​>>` instead of the old type-specific lists.
>
> - In the HttpClient-based transport auto-configurations (`SseHttpClientTransportAutoConfiguration`, `StreamableHttpHttpClientTransportAutoConfiguration`), the SDK-level `McpSyncHttpClientRequestCustomizer` and `McpAsyncHttpClientRequestCustomizer` beans are **no longer applied**. Transport-level customization now goes through `McpClientCustomizer<HttpClientSseClientTransport.Builder>` and `McpClientCustomizer<HttpClientStreamableHttpTransport.Builder>` respectively.

#### 迁移（Migration）

用新的泛型接口替换你的 customizer bean，按你需要的 spec 或 builder 类型参数化：

> [!quote]- 英文原文
> Replace your customizer beans with the new generic interface, parameterized by the spec or builder type you need:

```java
// Before
@Bean
public McpSyncClientCustomizer mySyncCustomizer() {
    return (name, spec) -> spec.requestTimeout(Duration.ofSeconds(30));
}

@Bean
public McpAsyncClientCustomizer myAsyncCustomizer() {
    return (name, spec) -> spec.requestTimeout(Duration.ofSeconds(30));
}

// After
@Bean
public McpClientCustomizer<McpClient.SyncSpec> mySyncCustomizer() {
    return (name, spec) -> spec.requestTimeout(Duration.ofSeconds(30));
}

@Bean
public McpClientCustomizer<McpClient.AsyncSpec> myAsyncCustomizer() {
    return (name, spec) -> spec.requestTimeout(Duration.ofSeconds(30));
}
```

对于 HttpClient 传输定制（之前通过 `McpSyncHttpClientRequestCustomizer` / `McpAsyncHttpClientRequestCustomizer` 完成）：

> [!quote]- 英文原文
> For HttpClient transport customization (previously done via `McpSyncHttpClientRequestCustomizer` / `McpAsyncHttpClientRequestCustomizer`):

```java
// Before
@Bean
public McpSyncHttpClientRequestCustomizer myRequestCustomizer() {
    return requestBuilder -> requestBuilder.header("Authorization", "Bearer token");
}

// After
@Bean
public McpClientCustomizer<HttpClientSseClientTransport.Builder> mySseTransportCustomizer() {
    return (name, builder) -> builder.httpRequestCustomizer(
        req -> req.header("Authorization", "Bearer token")
    );
}
```

#### 使用 OpenRewrite 自动迁移（Automated Migration with OpenRewrite）

你可以使用提供的 OpenRewrite recipe 自动化 import 与类型变更：

> [!quote]- 英文原文
> You can automate the import and type changes using the provided OpenRewrite recipe:

```shell
mvn org.openrewrite.maven:rewrite-maven-plugin:6.32.0:run \
  -Drewrite.configLocation=https://raw.githubusercontent.com/spring-projects/spring-ai/refs/heads/main/src/rewrite/migrate-to-2-0-0-M3.yaml \
  -Drewrite.activeRecipes=org.springframework.ai.migration.M3MigrateMcpClientCustomizer \
  -Dmaven.compiler.failOnError=false
```

该 recipe 会自动执行以下变更：

> [!quote]- 英文原文
> The recipe performs the following changes automatically:

1. **替换** `McpAsyncClientCustomizer` 和 `McpSyncClientCustomizer` 的 import 为 `McpClientCustomizer`，并添加所需的 `import io.modelcontextprotocol.client.McpClient;`。

2. **重写** `implements McpAsyncClientCustomizer` 为 `implements McpClientCustomizer<McpClient.AsyncSpec>`。

3. **重写** `implements McpSyncClientCustomizer` 为 `implements McpClientCustomizer<McpClient.SyncSpec>`。

4. **重写**所有剩余的用法（返回类型、变量声明、参数类型）。

> [!quote]- 英文原文
> 1. **Replaces** the `McpAsyncClientCustomizer` and `McpSyncClientCustomizer` imports with `McpClientCustomizer` and adds the required `import io.modelcontextprotocol.client.McpClient;`.
>
> 2. **Rewrites** `implements McpAsyncClientCustomizer` to `implements McpClientCustomizer<McpClient.AsyncSpec>`.
>
> 3. **Rewrites** `implements McpSyncClientCustomizer` to `implements McpClientCustomizer<McpClient.SyncSpec>`.
>
> 4. **Rewrites** all remaining usages (return types, variable declarations, parameter types).

> [!note] 说明
> 传输自动配置不再应用 `McpSyncHttpClientRequestCustomizer` 和 `McpAsyncHttpClientRequestCustomizer` bean。将它们迁移到 `McpClientCustomizer<TransportBuilder>` 需要手动操作——目标 builder 类型取决于你正在配置的传输（SSE 还是 Streamable HTTP）。

> [!quote]- 英文原文
> `McpSyncHttpClientRequestCustomizer` and `McpAsyncHttpClientRequestCustomizer` beans are no longer applied by the transport auto-configurations. Their migration to `McpClientCustomizer<TransportBuilder>` requires a manual step — the target builder type depends on which transport you are configuring (SSE vs. Streamable HTTP).

如需一次运行所有 M3 迁移，请改为启用总括 recipe `org.springframework.ai.migration.MigrateToSpringAI200M3`。

> [!quote]- 英文原文
> To run all M3 migrations at once, activate the umbrella recipe `org.springframework.ai.migration.MigrateToSpringAI200M3` instead.

### MCP WebMvc 传输的 header 名称统一转为小写（MCP WebMvc Transport Headers Normalized to Lowercase）

在 `WebMvcSseServerTransportProvider`、`WebMvcStatelessServerTransport` 和 `WebMvcStreamableServerTransportProvider` 中，传给 `securityValidator.validateHeaders(headers)` 的 `Map<String, List<String>>` 现在会把所有 header 名称统一规范为**小写**。

> [!quote]- 英文原文
> In `WebMvcSseServerTransportProvider`, `WebMvcStatelessServerTransport`, and `WebMvcStreamableServerTransportProvider`, the `Map<String, List<String>>` passed to `securityValidator.validateHeaders(headers)` now has all header names normalized to **lowercase**.

此前，header 名称会按原始 HTTP 大小写传入（例如 `"Authorization"`、`"Content-Type"`）。现在它们始终为小写（例如 `"authorization"`、`"content-type"`）。

> [!quote]- 英文原文
> Previously, header names were passed with their original HTTP case (e.g. `"Authorization"`, `"Content-Type"`). They are now always lowercase (e.g. `"authorization"`, `"content-type"`).

#### 影响（Impact）

按混合大小写名称查找 header 的自定义 `ServerTransportSecurityValidator` 实现将静默地找不到它们。

> [!quote]- 英文原文
> Custom `ServerTransportSecurityValidator` implementations that look up headers by their mixed-case names will silently fail to find them.

#### 迁移（Migration）

将 `ServerTransportSecurityValidator` 中所有 header 名称查找更新为使用小写键：

> [!quote]- 英文原文
> Update all header name lookups in your `ServerTransportSecurityValidator` to use lowercase keys:

```java
// Before
public void validateHeaders(Map<String, List<String>> headers) {
    List<String> authHeader = headers.get("Authorization");
    // ...
}

// After
public void validateHeaders(Map<String, List<String>> headers) {
    List<String> authHeader = headers.get("authorization");
    // ...
}
```

### 会话历史从 ToolContext 中移除（Conversation History Removed from ToolContext）

会话历史不再自动添加到 `ToolContext`。`TOOL_CALL_HISTORY` 常量和 `getToolCallHistory()` 方法已从 `ToolContext` 类中移除。

> [!quote]- 英文原文
> Conversation history is no longer automatically added to `ToolContext`. The `TOOL_CALL_HISTORY` constant and `getToolCallHistory()` method have been removed from the `ToolContext` class.

#### 影响（Impact）

- `ToolContext.TOOL_CALL_HISTORY` 常量已不存在

- `ToolContext.getToolCallHistory()` 方法已不存在

- `ToolContext` 中不再自动填充会话历史

> [!quote]- 英文原文
> - `ToolContext.TOOL_CALL_HISTORY` constant no longer exists
>
> - `ToolContext.getToolCallHistory()` method no longer exists
>
> - Conversation history is no longer automatically populated in `ToolContext`

#### 为什么做此变更？（Why This Change?）

1. **内存效率**：防止长对话中的内存无界增长

2. **关注点分离**：工具应基于其参数进行操作，而不是管理会话状态

3. **架构一致性**：会话上下文属于 advisor 层，而不是工具执行

> [!quote]- 英文原文
> 1. **Memory Efficiency**: Prevents unbounded memory growth in long conversations
>
> 2. **Separation of Concerns**: Tools should operate on their parameters, not manage conversation state
>
> 3. **Architecture Alignment**: Conversation context belongs at the advisor level, not in tool execution

#### 迁移（Migration）

如果你的应用需要会话历史管理，请使用 `ToolCallingAdvisor`：

> [!quote]- 英文原文
> If your application needs conversation history management, use `ToolCallingAdvisor`:

使用 ToolCallingAdvisor 管理会话历史

> [!quote]- 英文原文
> Managing Conversation History with ToolCallingAdvisor

```java
ChatClient chatClient = ChatClient.builder()
    .defaultAdvisors(
        ToolCallingAdvisor.builder()
            .conversationHistoryEnabled(true)  // Full history (default)
            .build()
    )
    .build();
```

**ToolCallingAdvisor 的工作原理：**

> [!quote]- 英文原文
> **How ToolCallingAdvisor Works:**

`ToolCallingAdvisor` 在 advisor 层面管理会话历史：

> [!quote]- 英文原文
> The `ToolCallingAdvisor` manages conversation history at the advisor level:

- **conversationHistoryEnabled=true**（默认）：在工具调用迭代之间维护完整的会话历史并发送给 LLM，使 LLM 能够结合完整上下文综合结果

- **conversationHistoryEnabled=false**：只把最新的工具响应发送给 LLM（当 ChatMemory advisor 单独管理历史时很有用）

> [!quote]- 英文原文
> - **conversationHistoryEnabled=true** (default): Full conversation history is maintained and sent to the LLM between tool call iterations, allowing the LLM to synthesize results with full context
>
> - **conversationHistoryEnabled=false**: Only the most recent tool response is sent to the LLM (useful when ChatMemory advisor manages history separately)

**要点：** 会话历史是供 **LLM** 理解上下文并组织回答的，而不是供**工具**本身使用的。工具只接收其输入参数以及你显式提供的任何自定义上下文。

> [!quote]- 英文原文
> **Key Point:** The conversation history is used by the **LLM** to understand context and formulate responses, not by the **tools** themselves. Tools receive only their input parameters and any custom context you explicitly provide.

**工具中的自定义上下文：**

> [!quote]- 英文原文
> **Custom Context in Tools:**

`ToolContext` 仍可用于向工具传递自定义的、应用特定的数据：

> [!quote]- 英文原文
> `ToolContext` remains available for passing custom, application-specific data to tools:

向工具传递自定义上下文

> [!quote]- 英文原文
> Passing Custom Context to Tools

```java
ChatResponse response = chatClient.prompt()
    .user("What's the weather in SF?")
    .toolContext(Map.of("userId", "user123", "apiKey", "secret"))
    .call()
    .chatResponse();
```

**示例流程：**

> [!quote]- 英文原文
> **Example Flow:**

1. 用户问：“旧金山和洛杉矶的天气怎么样？”

2. LLM 请求工具调用：`getWeather(SF)` 和 `getWeather(LA)`

3. 工具只携带各自的参数执行（不含会话历史）

4. ToolCallingAdvisor 收集工具结果和会话历史

5. LLM 从 advisor 收到会话上下文，并综合回答：“旧金山的天气是 72°F，洛杉矶是 85°F”

> [!quote]- 英文原文
> 1. User asks: "What’s the weather in SF and LA?"
>
> 2. LLM requests tool calls: `getWeather(SF)` and `getWeather(LA)`
>
> 3. Tools execute with only their parameters (no conversation history)
>
> 4. ToolCallingAdvisor collects tool results and conversation history
>
> 5. LLM receives conversation context from advisor and synthesizes: "The weather in SF is 72°F and in LA is 85°F"

LLM 通过 advisor 链而不是 ToolContext 看到完整的对话。

> [!quote]- 英文原文
> The LLM sees the full conversation through the advisor chain, not through ToolContext.

#### 模型内部方法的访问级别改为 private（The access level of model internal methods changed to private）

- 模型类中的所有 `internalCall` 和 `internalStream` 方法都已改为 `private`。

> [!quote]- 英文原文
> - All `internalCall` and `internalStream` methods in model classes have been changed to `private`.

##### 影响（Impact）

- 直接调用 `xxxModel.internalCall` 或 `xxxModel.internalStream` 方法将无法编译。

> [!quote]- 英文原文
> - Direct calls `xxxModel.internalCall` or `xxxModel.internalStream` method, will fail to compile.

##### 迁移（Migration）

- 将所有对 `xxxModel.internalCall` 的调用替换为 `xxxModel.call`。

- 将所有对 `xxxModel.internalStream` 的调用替换为 `xxxModel.stream`。

> [!quote]- 英文原文
> - Replace all calls to `xxxModel.internalCall` with `xxxModel.call`.
>
> - Replace all calls to `xxxModel.internalStream` with `xxxModel.stream`.

```java
// Before
ChatResponse response = model.internalCall(prompt, previousChatResponse);
Flux<ChatResponse> responseFlux = model.internalStream(prompt, previousChatResponse);

// After
ChatResponse response = model.call(prompt);
Flux<ChatResponse> responseFlux = model.stream(prompt);
```

### OpenSearch 依赖升级（OpenSearch Dependencies Upgraded）

OpenSearch 向量存储依赖已升级到更新的版本：

> [!quote]- 英文原文
> The OpenSearch vector store dependencies have been upgraded to newer versions:

- **OpenSearch Java Client**：`2.23.0` → `3.6.0`

- **OpenSearch Testcontainers**：`2.0.1` → `4.1.0`

> [!quote]- 英文原文
> - **OpenSearch Java Client**: `2.23.0` → `3.6.0`
>
> - **OpenSearch Testcontainers**: `2.0.1` → `4.1.0`

#### 背景（Background）

此次升级是为了兼容 Spring Boot 4.1.x，后者使用 5.6 版本的 HttpClient5（`org.apache.httpcomponents.client5:httpclient5`）。该版本的 HttpClient 有一个 gzip 内容格式化器的破坏性变更，因此需要升级 OpenSearch Java Client。详情参见 [OpenSearch Java PR #1851](https://github.com/opensearch-project/opensearch-java/pull/1851)。

> [!quote]- 英文原文
> This upgrade was necessary for compatibility with Spring Boot 4.1.x, which uses HttpClient5 (`org.apache.httpcomponents.client5:httpclient5`) version 5.6. This version of HttpClient has a gzip content formatter breaking change that required the OpenSearch Java Client upgrade. See [OpenSearch Java PR #1851](https://github.com/opensearch-project/opensearch-java/pull/1851) for details.

#### 影响（Impact）

OpenSearch Java Client 3.x 引入了破坏性的 API 变更，会影响直接与原生 OpenSearch 客户端交互的自定义代码。

> [!quote]- 英文原文
> The OpenSearch Java Client 3.x introduces breaking API changes that affect custom code interacting directly with the native OpenSearch client.

#### 迁移（Migration）

如果你通过 Spring AI 的 `VectorStore` 接口使用 OpenSearch 向量存储，则无需任何操作。升级是透明的。

> [!quote]- 英文原文
> If you’re using the OpenSearch vector store through Spring AI’s `VectorStore` interface, no action is required. The upgrade is transparent.

**Testcontainers 类重命名**：`OpensearchContainer` → `OpenSearchContainer`（规范的 camelCase）

> [!quote]- 英文原文
> **Testcontainers class renamed**: `OpensearchContainer` → `OpenSearchContainer` (proper camelCase)

Spring AI 的内部实现已更新，以自动处理这些变更。

> [!quote]- 英文原文
> Spring AI’s internal implementation has been updated to handle these changes automatically.

### AbstractFilterExpressionConverter：doSingleValue 现在是抽象方法（AbstractFilterExpressionConverter: doSingleValue is now abstract）

在 `AbstractFilterExpressionConverter`（供向量存储过滤器表达式转换器使用）中，方法 `doSingleValue(Object value, StringBuilder context)` 已从具体方法改为抽象方法。继承 `AbstractFilterExpressionConverter` 的自定义向量存储实现现在必须显式实现该方法。

> [!quote]- 英文原文
> In `AbstractFilterExpressionConverter` (used by vector store filter expression converters), the method `doSingleValue(Object value, StringBuilder context)` has been changed from a concrete method to an abstract method. Custom vector store implementations that extend `AbstractFilterExpressionConverter` must now implement this method explicitly.

#### 影响（Impact）

- 任何继承 `AbstractFilterExpressionConverter` 且未覆盖 `doSingleValue()` 的自定义 `FilterExpressionConverter` 都将无法编译。

- 实现必须把单个过滤器值（String、Number、Boolean、Date 等）转换为目标格式，并追加到提供的 `StringBuilder` 上下文中。

> [!quote]- 英文原文
> - Any custom `FilterExpressionConverter` that extends `AbstractFilterExpressionConverter` and did not override `doSingleValue()` will fail to compile.
>
> - Implementations must convert a single filter value (String, Number, Boolean, Date, etc.) into the target format and append it to the provided `StringBuilder` context.

#### 迁移（Migration）

在自定义转换器中实现 `doSingleValue(Object value, StringBuilder context)`。你可以使用提供的静态辅助方法：

> [!quote]- 英文原文
> Implement `doSingleValue(Object value, StringBuilder context)` in your custom converter. You can use the provided static helper methods:

- **基于 JSON 的过滤器**（如 PostgreSQL JSONPath、Neo4j Cypher、Weaviate）：使用 `emitJsonValue(Object value, StringBuilder context)` 对值进行序列化，并使用适当的引号和转义。

- **基于 Lucene 的过滤器**（如 Elasticsearch、OpenSearch、GemFire）：对于字符串值使用 `emitLuceneString(String value, StringBuilder context)`，其他类型（数字、布尔、日期）则按照你所用存储的查询语法处理。

- **其他格式**：实现你自己的逻辑，并将结果追加到 `context`。

> [!quote]- 英文原文
> - **JSON-based filters** (e.g. PostgreSQL JSONPath, Neo4j Cypher, Weaviate): use `emitJsonValue(Object value, StringBuilder context)` to serialize values with proper quoting and escaping.
>
> - **Lucene-based filters** (e.g. Elasticsearch, OpenSearch, GemFire): use `emitLuceneString(String value, StringBuilder context)` for string values, and handle other types (numbers, booleans, dates) according to your store’s query syntax.
>
> - **Other formats**: implement your own logic and append the result to `context`.

> [!note] 说明
> 框架在调用 `doSingleValue` 之前会对值做规范化（例如把 ISO 日期字符串转换为 `Date`），因此你的实现接收到的已经是规范化后的值。如果你在标准流程之外构建表达式时需要同样的规范化，可以使用静态辅助方法 `normalizeDateString(Object)`。

> [!quote]- 英文原文
> The framework normalizes values (e.g. ISO date strings converted to `Date`) before invoking `doSingleValue`, so your implementation receives already-normalized values. The static helper `normalizeDateString(Object)` is available if you need the same normalization when building expressions outside of the standard flow.

### MongoDB 聊天记忆消息顺序修复（MongoDB Chat Memory Message Ordering Fixed）

`MongoChatMemoryRepository` 已修复，现在按消息发送的顺序（从最旧到最新）返回消息，与其他所有聊天记忆存储库实现保持一致。此前它会错误地按相反的顺序（从最新到最旧）返回消息，破坏了 LLM 的对话流程。

> [!quote]- 英文原文
> The `MongoChatMemoryRepository` has been fixed to return messages in the order they were sent (oldest-to-newest), matching all other chat memory repository implementations. Previously, it incorrectly returned messages in reverse order (newest-to-oldest), which broke conversation flow for LLMs.

#### 影响（Impact）

如果你的应用此前使用 `MongoChatMemoryRepository` 并对错误的顺序做了变通（例如在检索后反转消息），则需要移除这一变通。

> [!quote]- 英文原文
> If your application was using `MongoChatMemoryRepository` and working around the incorrect ordering (e.g., by reversing messages after retrieval), you will need to remove that workaround.

##### 迁移（Migration）

移除从 MongoDB 聊天记忆检索后反转消息顺序的任何代码：

> [!quote]- 英文原文
> Remove any code that reverses the message order after retrieving from MongoDB chat memory:

```java
// BEFORE (with workaround for bug):
List<Message> messages = chatMemoryRepository.findByConversationId(conversationId);
Collections.reverse(messages); // Remove this workaround

// AFTER (correct ordering):
List<Message> messages = chatMemoryRepository.findByConversationId(conversationId);
// Messages are now correctly ordered chronologically
```

现在所有聊天记忆存储库都一致地按消息发送的顺序（从最旧到最新）返回消息，这也是 LLM 对话历史所期望的格式。

> [!quote]- 英文原文
> All chat memory repositories now consistently return messages in the order they were sent (oldest-to-newest), which is the expected format for LLM conversation history.

### 开发期服务（Development-time Services）

- MongoDB Atlas 的 Docker Compose 和 Testcontainers 支持现在由 Spring Boot 的 MongoDB 模块原生提供。这次迁移应当是透明的，不需要任何代码修改。在依赖方面，你不再需要 import `org.springframework.ai:spring-ai-spring-boot-testcontainers`。仅需依赖 `org.springframework.boot:spring-boot-testcontainers` 即可。

> [!quote]- 英文原文
> - Docker Compose and Testcontainers support for MongoDB Atlas is now provided natively by the Spring Boot MongoDB module. The migration should be transparent and not require any code change. Regarding dependencies, you don’t need to import `org.springframework.ai:spring-ai-spring-boot-testcontainers` anymore. A dependency on `org.springframework.boot:spring-boot-testcontainers` is sufficient.

### 默认温度配置已移除（Default Temperature Configuration Removed）

Spring AI 不再为聊天模型的自动配置属性提供默认温度值。此前，Spring AI 为大多数聊天模型设置了 `0.7` 的默认温度。该默认值已被移除，以允许使用各 AI 提供方原生的默认温度。

> [!quote]- 英文原文
> Spring AI no longer provides default temperature values for chat model autoconfiguration properties. Previously, Spring AI set a default temperature of `0.7` for most chat models. This default has been removed to allow each AI provider’s native default temperature to be used.

#### 影响（Impact）

如果你的应用没有显式配置温度值，而是依赖 Spring AI 的 `0.7` 默认值，那么升级后你可能会注意到行为有所不同。实际的默认值现在由各 AI 提供方的 API 决定，可能会有所不同：

> [!quote]- 英文原文
> If your application did not explicitly configure a temperature value and relied on Spring AI’s default of `0.7`, you may notice different behavior after upgrading. The actual default will now be determined by each AI provider’s API, which may vary:

- 有些提供方默认为 `1.0`

- 有些提供方默认为 `0.7`

- 有些提供方有按模型定义的默认值

> [!quote]- 英文原文
> - Some providers default to `1.0`
>
> - Some providers default to `0.7`
>
> - Some providers have model-specific defaults

#### 迁移（Migration）

如果你想保持之前的行为，请在配置中显式设置温度：

> [!quote]- 英文原文
> If you want to maintain the previous behavior, explicitly set the temperature in your configuration:

  ```properties
  # Example for OpenAI
  spring.ai.openai.chat.temperature=0.7

  # Anthropic before Spring AI 2.1.0 only; remove this property when upgrading to 2.1.0.
  spring.ai.anthropic.chat.temperature=0.7

  # Example for Azure OpenAI
  spring.ai.azure.openai.chat.temperature=0.7
  ```

或在构建请求时以编程方式设置：

> [!quote]- 英文原文
> Or programmatically when building requests:

```java
ChatResponse response = chatModel.call(
    new Prompt("Your prompt here",
        OpenAiChatOptions.builder()
            .temperature(0.7)
            .build()));
```

**来源**：[升级到 2.0](https://docs.spring.io/spring-ai/reference/upgrading/spring-ai-2-0.html) · Spring AI 2.1.1 · 译于 2026-12-20
