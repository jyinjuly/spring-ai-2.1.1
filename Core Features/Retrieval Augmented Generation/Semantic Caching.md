---
title: 语义缓存
source: https://docs.spring.io/spring-ai/reference/rag/semantic-cache.html
source_title: Semantic Caching
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 语义缓存（Semantic Caching）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

语义缓存是一种强大的优化技术，它利用 Redis 的向量搜索能力，根据用户查询的**语义相似度**（而非精确的字符串匹配）来缓存和检索 AI 聊天响应。即使用户用不同的措辞表述相似的问题，也能实现智能的响应复用。

> [!quote]- 英文原文
> Semantic caching is a powerful optimization technique that leverages Redis vector search capabilities to cache and retrieve AI chat responses based on the **semantic similarity** of user queries rather than exact string matching. This enables intelligent response reuse even when users phrase similar questions differently.

## 为什么需要语义缓存？（Why Semantic Caching?）

传统缓存依赖精确的键匹配，当用户用不同的措辞提出语义等价的问题时，这种方式就会失效：

- “法国的首都是什么？”

- “告诉我法国的首都城市”

- “哪座城市是法国的首都？”

> [!quote]- 英文原文
> Traditional caching relies on exact key matches, which fails when users ask semantically equivalent questions with different wording:
>
> - "What is the capital of France?"
>
> - "Tell me France’s capital city"
>
> - "Which city is the capital of France?"

这三个查询的答案相同，但传统缓存会将它们视为不同的请求，从而导致重复的 LLM API 调用。语义缓存通过使用向量嵌入比较查询的**含义**，解决了这一问题。

> [!quote]- 英文原文
> All three queries have the same answer, but traditional caching would treat them as different requests, resulting in redundant LLM API calls. Semantic caching solves this by comparing the **meaning** of queries using vector embeddings.

**好处：**

- **降低 API 成本**：避免对昂贵的 LLM API 进行重复调用

- **降低延迟**：立即返回缓存响应，而无需等待模型推理

- **提高可扩展性**：处理更高的查询量，而 API 成本不会按比例增加

- **一致的响应**：对语义相似的问题返回相同的答案

> [!quote]- 英文原文
> **Benefits:**
>
> - **Reduced API costs**: Avoid redundant calls to expensive LLM APIs
>
> - **Lower latency**: Return cached responses instantly instead of waiting for model inference
>
> - **Improved scalability**: Handle higher query volumes without proportional API cost increases
>
> - **Consistent responses**: Return identical answers for semantically similar questions

## 自动配置（Auto-configuration）

Spring AI 为 Redis 语义缓存提供 Spring Boot 自动配置。它没有对应的 starter。请将自动配置、语义缓存模块、`spring-ai-transformers`（自动配置要求 classpath 中存在该模块）以及 Spring Boot 的 Redis starter 添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the Redis Semantic Cache. There is no starter for it. Add the auto-configuration, the semantic cache module, `spring-ai-transformers` (the auto-configuration requires it on the classpath) and Spring Boot’s Redis starter to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-autoconfigure-vector-store-redis-semantic-cache</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-redis-semantic-cache</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-transformers</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中：

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file:

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-autoconfigure-vector-store-redis-semantic-cache'
    implementation 'org.springframework.ai:spring-ai-redis-semantic-cache'
    implementation 'org.springframework.ai:spring-ai-transformers'
    implementation 'org.springframework.boot:spring-boot-starter-data-redis'
}
```

自动配置通过 Spring Boot 根据 `spring.data.redis.*` 属性创建的 `JedisConnectionFactory` 连接到 Redis。Spring Boot 默认使用 Lettuce，因此请设置 `spring.data.redis.client-type=jedis`；Jedis 已随 `spring-ai-redis-semantic-cache` 一同提供。

> [!quote]- 英文原文
> The auto-configuration connects to Redis through the `JedisConnectionFactory` that Spring Boot creates from the `spring.data.redis.*` properties. Spring Boot uses Lettuce by default, so set `spring.data.redis.client-type=jedis`; Jedis comes with `spring-ai-redis-semantic-cache`.

> [!tip] 提示
> 自动配置提供了一个针对语义缓存优化的默认嵌入模型（`redis/langcache-embed-v1`）。你可以通过提供自己的 `EmbeddingModel` bean 来覆盖它。

> [!quote]- 英文原文
> The auto-configuration provides a default embedding model optimized for semantic caching (`redis/langcache-embed-v1`). You can override this by providing your own `EmbeddingModel` bean.

## 配置属性（Configuration Properties）

以 `spring.ai.vectorstore.redis.semantic-cache.*` 开头的属性用于配置语义缓存：

| 属性 | 说明 | 默认值 |
| --- | --- | --- |
| `spring.ai.vectorstore.redis.semantic-cache.enabled` | 启用或禁用语义缓存 | `true` |
| `spring.ai.vectorstore.redis.semantic-cache.similarity-threshold` | 缓存命中的相似度阈值（0.0-1.0）。值越高，要求的语义匹配越接近。 | `0.95` |
| `spring.ai.vectorstore.redis.semantic-cache.index-name` | 用于缓存条目的 Redis 搜索索引的名称 | `semantic-cache-index` |
| `spring.ai.vectorstore.redis.semantic-cache.prefix` | Redis 中缓存条目的键前缀 | `semantic-cache:` |
| `spring.ai.vectorstore.redis.semantic-cache.ttl` | 自动配置的 `SemanticCacheAdvisor` 所缓存响应的生存时间，例如 `1h`。未设置时，缓存响应永不过期。 | - |

> [!quote]- 英文原文
> Properties starting with `spring.ai.vectorstore.redis.semantic-cache.*` configure the semantic cache:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `spring.ai.vectorstore.redis.semantic-cache.enabled` | Enable or disable the semantic cache | `true` |
> | `spring.ai.vectorstore.redis.semantic-cache.similarity-threshold` | Similarity threshold for cache hits (0.0-1.0). Higher values require closer semantic matches. | `0.95` |
> | `spring.ai.vectorstore.redis.semantic-cache.index-name` | Name of the Redis search index for cache entries | `semantic-cache-index` |
> | `spring.ai.vectorstore.redis.semantic-cache.prefix` | Key prefix for cached entries in Redis | `semantic-cache:` |
> | `spring.ai.vectorstore.redis.semantic-cache.ttl` | Time-to-live of the responses cached by the auto-configured `SemanticCacheAdvisor`, for example `1h`. Cached responses never expire when not set. | - |

Redis 主机、端口和凭据由 Spring Boot 的 `spring.data.redis.*` 属性指定。

> [!quote]- 英文原文
> The Redis host, port and credentials are Spring Boot’s `spring.data.redis.*` properties.

`application.yml` 中的配置示例：

> [!quote]- 英文原文
> Example configuration in `application.yml`:

```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      client-type: jedis
  ai:
    vectorstore:
      redis:
        semantic-cache:
          enabled: true
          similarity-threshold: 0.85
          index-name: my-app-cache
          prefix: "my-app:semantic-cache:"
```

## 使用 SemanticCacheAdvisor（Using the SemanticCacheAdvisor）

`SemanticCacheAdvisor` 可与 Spring AI 的 `ChatClient` advisor 模式无缝集成。它会自动缓存响应，并为相似的查询返回缓存结果。该 advisor 需要一个 `SemanticCacheScopeResolver` 来决定哪些请求可以共享缓存响应，请参阅[[Semantic Caching#缓存作用域（Cache Scope）|缓存作用域]]：

> [!quote]- 英文原文
> The `SemanticCacheAdvisor` integrates seamlessly with Spring AI’s `ChatClient` advisor pattern. It automatically caches responses and returns cached results for similar queries. The advisor requires a `SemanticCacheScopeResolver` that decides which requests may share cached responses, see [[Semantic Caching#缓存作用域（Cache Scope）|Cache Scope]]:

```java
@Autowired
private SemanticCache semanticCache;

@Autowired
private ChatModel chatModel;

public void example() {
    // Create the cache advisor, sharing cached responses across all users
    SemanticCacheAdvisor cacheAdvisor = SemanticCacheAdvisor.builder()
        .cache(semanticCache)
        .scopeResolver(request -> "shared")
        .build();

    // First query - calls the LLM and caches the response
    ChatResponse response1 = ChatClient.builder(chatModel)
        .build()
        .prompt("What is the capital of France?")
        .advisors(cacheAdvisor)
        .call()
        .chatResponse();

    // Similar query - returns cached response (no LLM call)
    ChatResponse response2 = ChatClient.builder(chatModel)
        .build()
        .prompt("Tell me the capital city of France")
        .advisors(cacheAdvisor)
        .call()
        .chatResponse();

    // response1 and response2 contain the same cached answer
}
```

该 advisor 会自动执行以下操作：

1. 在调用 LLM 之前，先检查缓存中是否有语义相似的查询

2. 当找到高于相似度阈值的匹配项时，返回缓存响应

3. 在 LLM 调用成功后缓存新的响应

4. 同时支持同步和流式聊天操作

> [!quote]- 英文原文
> The advisor automatically:
>
> 1. Checks the cache for semantically similar queries before calling the LLM
>
> 2. Returns cached responses when a match is found above the similarity threshold
>
> 3. Caches new responses after successful LLM calls
>
> 4. Supports both synchronous and streaming chat operations

> [!note] 说明
> 仅当应用定义了 `SemanticCacheScopeResolver` bean 时，自动配置才会注册 `SemanticCacheAdvisor` bean。

> [!quote]- 英文原文
> The auto-configuration only registers a `SemanticCacheAdvisor` bean when the application defines a `SemanticCacheScopeResolver` bean.

## 缓存作用域（Cache Scope）

语义缓存会将为一个请求生成的响应返回给任何其他语义相似的请求。在多用户应用中，另一位用户如果提出与某位用户相似的问题，就可能访问到后者的数据。

> [!quote]- 英文原文
> A semantic cache returns the response generated for one request to any other semantically similar request. In a multi-user application, another user asking a similar question to a different user may get access to their data.

为防止这种情况，`SemanticCacheAdvisor` 需要一个 `SemanticCacheScopeResolver`。该解析器可以访问 `ChatClientRequest`，并返回请求的作用域，例如租户或用户标识符。缓存响应仅在解析到同一作用域的请求之间共享。当解析器返回 `null` 或空白字符串时，该请求会绕过缓存：不会读取缓存，也不会向缓存写入任何内容。

> [!quote]- 英文原文
> To prevent this, the `SemanticCacheAdvisor` requires a `SemanticCacheScopeResolver`. The resolver has access to `ChatClientRequest` and returns the scope of the request, such as a tenant or user identifier. Cached responses are only shared between requests that resolve to the same scope. When the resolver returns `null` or a blank string, the request bypasses the cache: nothing is read from or written to it.

一种做法是将作用域作为 advisor 参数传入，该参数最终会进入请求上下文：

> [!quote]- 英文原文
> An approach is to pass the scope as an advisor parameter, which ends up in the request context:

```java
@Bean
public SemanticCacheScopeResolver semanticCacheScopeResolver() {
    return request -> (String) request.context().get("tenantId");
}

// For each request
ChatResponse response = chatClient.prompt()
    .user("What is my account balance?")
    .advisors(a -> a.param("tenantId", tenantId))
    .call()
    .chatResponse();
```

> [!important] 重要
> 作用域必须来自可信来源，例如已认证的主体，而不能来自最终用户可以选择的值。对于流式请求，解析器可能会在不同于发起该请求的线程上被调用，因此请优先使用请求上下文，而不是 SpringSecurity `SecurityContextHolder` 之类的线程绑定状态。

> [!quote]- 英文原文
> The scope must come from a trusted source, such as the authenticated principal, and not from a value the end user can choose. For streaming requests, the resolver may be invoked on a different thread than the one that issued the request, so prefer the request context over thread-bound state such as SpringSecurity `SecurityContextHolder`.

仅当所有用户都应共享相同的缓存响应时，才返回常量。

> [!quote]- 英文原文
> Return a constant only when all users are meant to share the same cached responses.

## 直接使用缓存（Direct Cache Usage）

你也可以直接与 `SemanticCache` 交互，以实现细粒度控制：

> [!quote]- 英文原文
> You can also interact with the `SemanticCache` directly for fine-grained control:

```java
@Autowired
private SemanticCache semanticCache;

// Store a response with a query
semanticCache.set("What is the capital of France?", chatResponse);

// Store with TTL (time-to-live) for automatic expiration
semanticCache.set("What's the weather today?", weatherResponse, Duration.ofHours(1));

// Retrieve a semantically similar response
Optional<ChatResponse> cached = semanticCache.get("Tell me France's capital");

if (cached.isPresent()) {
    // Use the cached response
    String answer = cached.get().getResult().getOutput().getText();
}

// Clear all cached entries
semanticCache.clear();
```

## 手动配置（Manual Configuration）

如需更多控制，可以手动配置语义缓存的各个组件：

> [!quote]- 英文原文
> For more control, you can manually configure the semantic cache components:

```java
@Configuration
public class SemanticCacheConfig {

    @Bean
    public RedisClient jedisClient() {
        return RedisClient.builder().hostAndPort("localhost", 6379).build();
    }

    @Bean
    public SemanticCache semanticCache(RedisClient jedisClient, EmbeddingModel embeddingModel) {
        return DefaultSemanticCache.builder()
            .jedisClient(jedisClient)
            .embeddingModel(embeddingModel)
            .distanceThreshold(0.3)           // Lower = stricter matching
            .indexName("my-semantic-cache")
            .prefix("cache:")
            .build();
    }

    @Bean
    public SemanticCacheAdvisor semanticCacheAdvisor(SemanticCache cache) {
        return SemanticCacheAdvisor.builder()
            .cache(cache)
            .scopeResolver(request -> (String) request.context().get("tenantId"))
            .build();
    }
}
```

## 使用命名空间隔离缓存（Cache Isolation with Namespaces）

对于多租户应用，或者在需要独立缓存空间的情况下，请使用不同的索引名称来隔离缓存条目：

> [!quote]- 英文原文
> For multi-tenant applications or when you need separate cache spaces, use different index names to isolate cache entries:

```java
// Create isolated caches for different users or contexts
SemanticCache user1Cache = DefaultSemanticCache.builder()
    .jedisClient(jedisClient)
    .embeddingModel(embeddingModel)
    .indexName("user-1-cache")
    .build();

SemanticCache user2Cache = DefaultSemanticCache.builder()
    .jedisClient(jedisClient)
    .embeddingModel(embeddingModel)
    .indexName("user-2-cache")
    .build();

// Each user gets their own isolated cache space
SemanticCacheAdvisor user1Advisor = SemanticCacheAdvisor.builder()
    .cache(user1Cache)
    .scopeResolver(request -> "user-1")
    .build();
```

## 隔离系统提示词（System Prompt Isolation）

作用域是 `SemanticCacheAdvisor` 唯一的隔离边界：具有不同系统提示词的请求在同一作用域内会共享缓存响应。具有多个 AI 角色或上下文相关行为的应用，可以通过把系统提示词纳入作用域来隔离这些情况，从而使相同的用户查询在不同系统提示词下返回不同的缓存响应。

> [!quote]- 英文原文
> The scope is the only isolation boundary of the `SemanticCacheAdvisor`: requests with different system prompts share cached responses within a scope. Applications with multiple AI personas or context-dependent behavior can isolate them by including the system prompt in the scope, so that the same user query with different system prompts returns different cached responses.

```java
SemanticCacheAdvisor cacheAdvisor = SemanticCacheAdvisor.builder()
    .cache(semanticCache)
    .scopeResolver(request -> {
        String tenantId = (String) request.context().get("tenantId");
        // No tenant, no scope: bypass the cache instead of sharing a "null" scope
        return (tenantId != null) ? tenantId + "|" + request.prompt().getSystemMessage().getText() : null;
    })
    .build();

// Query with technical support persona
ChatResponse technicalResponse = ChatClient.builder(chatModel)
    .build()
    .prompt()
    .system("You are a technical support specialist. Provide detailed technical answers.")
    .user("How do I reset my password?")
    .advisors(cacheAdvisor)
    .call()
    .chatResponse();

// Same query with customer service persona - cache MISS (different context)
ChatResponse serviceResponse = ChatClient.builder(chatModel)
    .build()
    .prompt()
    .system("You are a friendly customer service agent. Keep responses brief and helpful.")
    .user("How do I reset my password?")
    .advisors(cacheAdvisor)
    .call()
    .chatResponse();

// Same query with technical support persona again - cache HIT
ChatResponse technicalAgain = ChatClient.builder(chatModel)
    .build()
    .prompt()
    .system("You are a technical support specialist. Provide detailed technical answers.")
    .user("How do I reset my password?")
    .advisors(cacheAdvisor)
    .call()
    .chatResponse();
// Returns the cached technical response
```

**工作原理：**

> [!quote]- 英文原文
> **How it works:**

该 advisor 会计算作用域的一个确定性哈希，并在存储和检索缓存响应时将其用作元数据过滤器：

- 相同作用域 + 语义相似的用户问题 → 缓存命中

- 不同作用域 → 缓存未命中，无论用户问题如何

- 使用上述作用域解析器时，不同的系统提示词会产生不同的作用域，因此导致缓存未命中

> [!quote]- 英文原文
> The advisor computes a deterministic hash of the scope and uses it as a metadata filter when storing and retrieving cached responses:
>
> - Same scope + semantically similar user question → cache hit
>
> - Different scope → cache miss, regardless of the user question
>
> - With the scope resolver above, a different system prompt results in a different scope, and thus a cache miss

## 上下文感知的缓存 API（Context-Aware Cache API）

对于高级用例，可以直接使用上下文感知的缓存方法：

> [!quote]- 英文原文
> For advanced use cases, you can use the context-aware cache methods directly:

```java
// Store with explicit context hash
String contextHash = "technical-support-context";
semanticCache.set("How do I reset my password?", response, contextHash);

// Retrieve with context filtering
Optional<ChatResponse> cached = semanticCache.get("How do I reset my password?", contextHash);

// Different context hash returns empty (no match)
Optional<ChatResponse> otherContext = semanticCache.get("How do I reset my password?", "billing-context");
```

## 调整相似度阈值（Tuning the Similarity Threshold）

相似度阈值决定一个查询必须与缓存条目匹配得多接近，才能被视为命中。该阈值用 0.0 到 1.0 之间的值表示：

- **较高的阈值（例如 0.95）**：要求非常接近的语义匹配。可减少误报，但可能错过有效的缓存命中。

- **较低的阈值（例如 0.70）**：允许更宽泛的语义匹配。可提高缓存命中率，但可能返回相关性较低的缓存响应。

> [!quote]- 英文原文
> The similarity threshold determines how closely a query must match a cached entry to be considered a hit. The threshold is expressed as a value between 0.0 and 1.0:
>
> - **Higher threshold (e.g., 0.95)**: Requires very close semantic matches. Reduces false positives but may miss valid cache hits.
>
> - **Lower threshold (e.g., 0.70)**: Allows broader semantic matches. Increases cache hit rate but may return less relevant cached responses.

```java
// Strict matching - only very similar queries hit the cache
SemanticCache strictCache = DefaultSemanticCache.builder()
    .jedisClient(jedisClient)
    .embeddingModel(embeddingModel)
    .distanceThreshold(0.2)  // Strict (distance-based, lower = stricter)
    .build();

// Lenient matching - broader semantic similarity accepted
SemanticCache lenientCache = DefaultSemanticCache.builder()
    .jedisClient(jedisClient)
    .embeddingModel(embeddingModel)
    .distanceThreshold(0.5)  // Lenient
    .build();
```

> [!tip] 提示
> 请从较高的阈值（更严格的匹配）开始，然后根据你的应用对语义差异的容忍程度逐步降低阈值。

> [!quote]- 英文原文
> Start with a higher threshold (stricter matching) and gradually lower it based on your application’s tolerance for semantic variation.

## TTL 与缓存过期（TTL and Cache Expiration）

可以为缓存响应配置生存时间（TTL），使其自动过期。这对于时间敏感的数据至关重要：

> [!quote]- 英文原文
> Cached responses can be configured with a time-to-live (TTL) for automatic expiration. This is essential for time-sensitive data:

```java
// Cache weather data for 1 hour
semanticCache.set("What's the weather in New York?", weatherResponse, Duration.ofHours(1));

// Cache general knowledge indefinitely (no TTL)
semanticCache.set("What is photosynthesis?", scienceResponse);

// Redis automatically removes expired entries
```

默认情况下，`SemanticCacheAdvisor` 存储的缓存响应不带 TTL，因此它们永不过期。可以在该 advisor 上配置 TTL，也可以为自动配置的 advisor 设置 `spring.ai.vectorstore.redis.semantic-cache.ttl` 属性，使这些响应过期。这也限制了为一个请求生成的响应在多长时间内可供同一作用域的其他请求使用：

> [!quote]- 英文原文
> The `SemanticCacheAdvisor` stores cached responses without TTL by default, so they never expire. Configure a TTL on the advisor, or with the `spring.ai.vectorstore.redis.semantic-cache.ttl` property for the auto-configured advisor, to expire them. This also limits how long a response generated for one request remains available to other requests of the same scope:

```java
SemanticCacheAdvisor cacheAdvisor = SemanticCacheAdvisor.builder()
    .cache(semanticCache)
    .scopeResolver(request -> (String) request.context().get("tenantId"))
    .ttl(Duration.ofHours(1))
    .build();
```

> [!note] 说明
> TTL 要求 `DefaultSemanticCache` 由 `RedisVectorStore` 提供底层支持，否则存储响应会失败并抛出 `UnsupportedOperationException`，而不会存入一条永不过期的条目。

> [!quote]- 英文原文
> A TTL requires the `DefaultSemanticCache` to be backed by a `RedisVectorStore`, otherwise storing a response fails with an `UnsupportedOperationException` instead of storing an entry that never expires.

## 工作原理（How It Works）

语义缓存按以下流程工作：

1. **查询嵌入**：当查询到达时，使用配置的 `EmbeddingModel` 将其转换为向量嵌入

2. **向量搜索**：当提供上下文哈希时（该 advisor 总是将作用域的哈希作为上下文哈希传入），Redis 会对具有相同 `context_hash` 的 5 个最近条目执行 KNN 搜索，并保留其中处于阈值范围内的条目。不提供上下文哈希时，直接调用 `SemanticCache` 会执行范围查询（`VECTOR_RANGE`），返回相似度阈值内的缓存条目。

3. **缓存命中**：如果找到语义相似的查询，就立即返回缓存的 `ChatResponse`

4. **缓存未命中**：如果未找到匹配项，查询会继续发送给 LLM，响应会被缓存以供将来使用

> [!quote]- 英文原文
> The semantic cache operates using the following flow:
>
> 1. **Query embedding**: When a query arrives, it is converted to a vector embedding using the configured `EmbeddingModel`
>
> 2. **Vector search**: With a context hash, which the advisor always passes as the hash of the scope, Redis runs a KNN search for the 5 nearest entries with the same `context_hash` and keeps those within the threshold. Without a context hash, when you call the `SemanticCache` directly, it runs a range query (`VECTOR_RANGE`) that returns the cached entries within the similarity threshold.
>
> 3. **Cache hit**: If a semantically similar query is found, the cached `ChatResponse` is returned immediately
>
> 4. **Cache miss**: If no match is found, the query proceeds to the LLM, and the response is cached for future use

该实现利用 Redis 高效的向量索引（HNSW 算法）实现快速相似度搜索，即使缓存规模很大也不例外。

> [!quote]- 英文原文
> The implementation leverages Redis’s efficient vector indexing (HNSW algorithm) for fast similarity searches, even with large cache sizes.

**来源**：[Semantic Caching](https://docs.spring.io/spring-ai/reference/rag/semantic-cache.html) · Spring AI 2.1.1 · 译于 2026-12-20
