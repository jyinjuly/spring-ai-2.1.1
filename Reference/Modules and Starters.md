---
title: 模块与启动器
source: https://docs.spring.io/spring-ai/reference/reference/modules.html
source_title: Modules and Starters
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 模块与启动器（Modules and Starters）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本页列出了 Spring AI 发布的各个模块，它们都位于 `org.springframework.ai` group 之下。请导入 `spring-ai-bom` 来管理这些模块的版本，具体说明参见[[Project Setup#依赖管理（Dependency Management）|依赖管理]]。

> [!quote]- 英文原文
> This page lists the modules published by Spring AI, all under the `org.springframework.ai` group. Import the `spring-ai-bom` to manage their versions, as described in [[Project Setup#依赖管理（Dependency Management）|Dependency Management]].

## 核心模块（Core Modules）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-bom` | 用于 Spring AI 各模块的物料清单 POM（BOM） |
| `spring-ai-client-chat` | Spring AI Chat Client AI 编程 |
| `spring-ai-commons` | Spring AI 中通用的公共类 |
| `spring-ai-model` | Spring AI 的核心模型接口与类 |
| `spring-ai-rag` | Spring AI 的检索增强生成（RAG）支持 |
| `spring-ai-retry` | 用于远程调用重试的 Spring AI 工具项目 |
| `spring-ai-session` | Spring AI 会话记忆：支持压缩的仅追加（append-only）对话日志 |
| `spring-ai-spring-boot-docker-compose` | Spring AI Docker Compose 支持 |
| `spring-ai-spring-boot-testcontainers` | Spring AI Testcontainers 支持 |
| `spring-ai-template-st` | Spring AI 模板化的 StringTemplate 实现 |
| `spring-ai-test` | AI 编程的测试支持 |
| `spring-ai-tool-search-tool` | Tool Search Tool 的 API 类型：ToolIndex 接口及相关模型类 |
| `spring-ai-vector-store` | Spring AI 的通用向量存储功能 |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-bom` | Bill of Materials POM (BOM) for the Spring AI modules |
> | `spring-ai-client-chat` | Spring AI Chat Client AI programming |
> | `spring-ai-commons` | Common classes used across Spring AI |
> | `spring-ai-model` | Core model interfaces and classes for Spring AI |
> | `spring-ai-rag` | Retrieval Augmented Generation (RAG) support for Spring AI |
> | `spring-ai-retry` | Spring AI utility project helping with remote call retry |
> | `spring-ai-session` | Spring AI session memory: an append-only conversation log with compaction |
> | `spring-ai-spring-boot-docker-compose` | Spring AI Docker Compose |
> | `spring-ai-spring-boot-testcontainers` | Spring AI Testcontainers |
> | `spring-ai-template-st` | StringTemplate implementation for Spring AI templating |
> | `spring-ai-test` | Test support for AI programming |
> | `spring-ai-tool-search-tool` | API types for the Tool Search Tool: ToolIndex interface and related model classes |
> | `spring-ai-vector-store` | Common vector store functionality for Spring AI |

## 模型模块（Model Modules）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-anthropic` | Anthropic 模型支持 |
| `spring-ai-bedrock` | Amazon Bedrock 模型支持 |
| `spring-ai-bedrock-converse` | 使用 Converse API 的 Amazon Bedrock 模型支持 |
| `spring-ai-deepseek` | DeepSeek 支持 |
| `spring-ai-elevenlabs` | ElevenLabs 文本转语音模型支持 |
| `spring-ai-google-genai` | Google GenAI Gemini 模型支持 |
| `spring-ai-google-genai-decision` | Google GenAI 决策模型支持 |
| `spring-ai-google-genai-embedding` | Google GenAI Gemini 嵌入模型支持 |
| `spring-ai-google-genai-image` | Google GenAI 图像生成模型支持 |
| `spring-ai-google-genai-transcription` | Google GenAI 转录模型支持 |
| `spring-ai-google-genai-tts` | Google GenAI（Gemini-TTS）文本转语音模型支持 |
| `spring-ai-mistral-ai` | Mistral AI 模型支持 |
| `spring-ai-ollama` | Ollama 模型支持 |
| `spring-ai-openai` | OpenAI 模型支持 |
| `spring-ai-postgresml` | PostgresML 模型支持 |
| `spring-ai-stability-ai` | Stability AI 模型支持 |
| `spring-ai-systemone` | System One 决策模型支持，以及 /v1/systemone 协议的客户端 |
| `spring-ai-transformers` | ONNX Transformers 模型支持 |
| `spring-ai-vertex-ai-embedding` | Vertex AI 嵌入模型支持 |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-anthropic` | Anthropic models support |
> | `spring-ai-bedrock` | Amazon Bedrock models support |
> | `spring-ai-bedrock-converse` | Amazon Bedrock models support using the Converse API |
> | `spring-ai-deepseek` | DeepSeek support |
> | `spring-ai-elevenlabs` | ElevenLabs Text-to-Speech model support |
> | `spring-ai-google-genai` | Google GenAI Gemini models support |
> | `spring-ai-google-genai-decision` | Google GenAI decision models support |
> | `spring-ai-google-genai-embedding` | Google GenAI Gemini embedding models support |
> | `spring-ai-google-genai-image` | Google GenAI image generation models support |
> | `spring-ai-google-genai-transcription` | Google GenAI transcription models support |
> | `spring-ai-google-genai-tts` | Google GenAI (Gemini-TTS) text-to-speech model support |
> | `spring-ai-mistral-ai` | Mistral AI models support |
> | `spring-ai-ollama` | Ollama models support |
> | `spring-ai-openai` | OpenAI models support |
> | `spring-ai-postgresml` | PostgresML models support |
> | `spring-ai-stability-ai` | Stability AI models support |
> | `spring-ai-systemone` | System One decision model support and the client of the /v1/systemone protocol |
> | `spring-ai-transformers` | ONNX Transformers model support |
> | `spring-ai-vertex-ai-embedding` | Vertex AI Embedding models support |

## 向量存储模块（Vector Store Modules）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-azure-store` | Spring AI 向量存储 - Azure AI Search |
| `spring-ai-bedrock-knowledgebase-store` | Spring AI Amazon Bedrock 知识库向量存储 |
| `spring-ai-cassandra-store` | 面向 Apache Cassandra 的 Spring AI 向量存储 |
| `spring-ai-chroma-store` | Spring AI Chroma 向量存储 |
| `spring-ai-coherence-store` | 将 Oracle Coherence 24.09+ 的 AI 向量搜索作为 Spring AI 向量存储 |
| `spring-ai-couchbase-store` | Spring AI Couchbase 向量存储 |
| `spring-ai-elasticsearch-store` | Spring AI Elasticsearch 向量存储 |
| `spring-ai-gemfire-store` | Spring AI GemFire 向量存储 |
| `spring-ai-mariadb-store` | Spring AI MariaDB 向量存储 |
| `spring-ai-milvus-store` | Spring AI 向量存储 - Milvus |
| `spring-ai-mongodb-atlas-store` | Spring AI 向量存储 - MongoDB Atlas |
| `spring-ai-neo4j-store` | Spring AI Neo4j 向量存储 |
| `spring-ai-opensearch-store` | Spring AI OpenSearch 向量存储 |
| `spring-ai-oracle-store` | 将 Oracle Database 23ai+ 的 AI 向量搜索作为 Spring AI 向量存储 |
| `spring-ai-pgvector-store` | Spring AI PGVector 向量存储 |
| `spring-ai-pinecone-store` | Spring AI 向量存储 - Pinecone |
| `spring-ai-qdrant-store` | Spring AI 向量存储 - Qdrant |
| `spring-ai-redis-semantic-cache` | 基于 Redis 的 Spring AI 对话响应语义缓存 |
| `spring-ai-redis-store` | Spring AI 向量存储 - Redis |
| `spring-ai-s3-vector-store` | Spring AI 向量存储 - AWS S3 |
| `spring-ai-typesense-store` | Spring AI Typesense 向量存储 |
| `spring-ai-weaviate-store` | Spring AI 向量存储 - Weaviate |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-azure-store` | Spring AI Vector Store - Azure AI Search |
> | `spring-ai-bedrock-knowledgebase-store` | Spring AI Amazon Bedrock Knowledge Base Vector Store |
> | `spring-ai-cassandra-store` | Spring AI Vector Store for Apache Cassandra |
> | `spring-ai-chroma-store` | Spring AI Chroma Vector Store |
> | `spring-ai-coherence-store` | AI Vector Search from Oracle Coherence 24.09+ as a Spring AI Vector Store |
> | `spring-ai-couchbase-store` | Spring AI Couchbase Vector Store |
> | `spring-ai-elasticsearch-store` | Spring AI Elasticsearch Vector Store |
> | `spring-ai-gemfire-store` | Spring AI GemFire Vector Store |
> | `spring-ai-mariadb-store` | Spring AI MariaDB Vector Store |
> | `spring-ai-milvus-store` | Spring AI Vector Store - Milvus |
> | `spring-ai-mongodb-atlas-store` | Spring AI Vector Store - MongoDB Atlas |
> | `spring-ai-neo4j-store` | Spring AI Neo4j Vector Store |
> | `spring-ai-opensearch-store` | Spring AI OpenSearch Vector Store |
> | `spring-ai-oracle-store` | AI Vector Search from Oracle Database 23ai+ as a Spring AI Vector Store |
> | `spring-ai-pgvector-store` | Spring AI PGVector Vector Store |
> | `spring-ai-pinecone-store` | Spring AI Vector Store - Pinecone |
> | `spring-ai-qdrant-store` | Spring AI Vector Store - Qdrant |
> | `spring-ai-redis-semantic-cache` | Redis-based semantic caching for Spring AI chat responses |
> | `spring-ai-redis-store` | Spring AI Vector Store - Redis |
> | `spring-ai-s3-vector-store` | Spring AI Vector Store - AWS S3 |
> | `spring-ai-typesense-store` | Spring AI Typesense Vector Store |
> | `spring-ai-weaviate-store` | Spring AI Vector Store - Weaviate |

## Advisor 模块（Advisor Modules）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-session-advisor` | 在 Spring AI 会话中维护对话的 Chat client advisor |
| `spring-ai-tool-search-advisor` | Spring AI 的 Chat client Tool Search advisor |
| `spring-ai-vector-store-advisor` | Spring AI 的 Chat client advisor |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-session-advisor` | Chat client advisors that keep a conversation in a Spring AI session |
> | `spring-ai-tool-search-advisor` | Chat client Tool Search advisor for Spring AI |
> | `spring-ai-vector-store-advisor` | Chat client advisors for Spring AI |

## 会话与对话记忆存储库（Session and Chat Memory Repositories）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-model-chat-memory-repository-cassandra` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Apache Cassandra 对话记忆存储库实现 |
| `spring-ai-model-chat-memory-repository-jdbc` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI JDBC 对话记忆实现 |
| `spring-ai-model-chat-memory-repository-mongodb` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI MongoDB 对话记忆实现 |
| `spring-ai-model-chat-memory-repository-neo4j` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Neo4j 对话记忆存储库实现 |
| `spring-ai-model-chat-memory-repository-redis` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。基于 Redis 的 Spring AI ChatMemoryRepository 接口持久化实现 |
| `spring-ai-session-jdbc` | Spring AI JDBC 会话存储库 |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-model-chat-memory-repository-cassandra` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Apache Cassandra Chat Memory Repository implementation |
> | `spring-ai-model-chat-memory-repository-jdbc` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI JDBC Chat Memory implementation |
> | `spring-ai-model-chat-memory-repository-mongodb` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI MongoDB Chat Memory implementation |
> | `spring-ai-model-chat-memory-repository-neo4j` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Neo4j Chat Memory Repository implementation |
> | `spring-ai-model-chat-memory-repository-redis` | Legacy, deprecated since 2.1.0: use [[Session API]]. Redis-based persistent implementation of the Spring AI ChatMemoryRepository interface |
> | `spring-ai-session-jdbc` | Spring AI JDBC session repository |

## 文档读取器模块（Document Reader Modules）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-jsoup-document-reader` | Spring AI HTML 文档读取器 |
| `spring-ai-markdown-document-reader` | Spring AI Markdown 文档读取器 |
| `spring-ai-pdf-document-reader` | Spring AI PDF 文档读取器 |
| `spring-ai-tika-document-reader` | Spring AI Tika 文档读取器 |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-jsoup-document-reader` | Spring AI HTML document reader |
> | `spring-ai-markdown-document-reader` | Spring AI Markdown document reader |
> | `spring-ai-pdf-document-reader` | Spring AI PDF document reader |
> | `spring-ai-tika-document-reader` | Spring AI Tika document reader |

## MCP 模块（MCP Modules）

| 构件 | 说明 |
| --- | --- |
| `mcp-spring-webflux` | 针对 SSE 与 Streamable HTTP 客户端和服务端传输的 WebFlux 实现 |
| `mcp-spring-webmvc` | 针对 SSE 与 Streamable HTTP 服务端传输的 Web MVC 实现 |
| `spring-ai-mcp` | Model Context Protocol（MCP）的 Spring Framework 集成，为 MCP 客户端和 MCP 服务端提供 Spring AI 函数调用能力以及符合 Spring 习惯的抽象 |
| `spring-ai-mcp-annotations` | 用于 MCP 服务端与客户端处理器的注解（`@McpTool`、`@McpResource`、`@McpPrompt` 等） |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `mcp-spring-webflux` | WebFlux implementation for the SSE and Streamable Http Client and Server transports |
> | `mcp-spring-webmvc` | Web MVC implementation for the SSE and Streamable Http Server transports |
> | `spring-ai-mcp` | Spring Framework integration for Model Context Protocol (MCP), providing Spring AI function calling capabilities and Spring-friendly abstractions for MCP clients and MCP servers |
> | `spring-ai-mcp-annotations` | Annotations (`@McpTool`, `@McpResource`, `@McpPrompt` and others) for MCP server and client handlers |

## Spring Boot 启动器（Spring Boot Starters）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-starter-mcp-client` | Spring AI MCP Client Spring Boot 启动器 |
| `spring-ai-starter-mcp-client-webflux` | Spring AI MCP Client WebFlux Spring Boot 启动器 |
| `spring-ai-starter-mcp-server` | Spring AI MCP Server Spring Boot 启动器 |
| `spring-ai-starter-mcp-server-webflux` | Spring AI MCP Server WebFlux Spring Boot 启动器 |
| `spring-ai-starter-mcp-server-webmvc` | Spring AI MCP Server WebMvc Spring Boot 启动器 |
| `spring-ai-starter-model-anthropic` | Spring AI Anthropic Spring Boot 启动器 |
| `spring-ai-starter-model-bedrock` | Spring AI Bedrock AI Spring Boot 启动器 |
| `spring-ai-starter-model-bedrock-converse` | Spring AI Bedrock Converse API Spring Boot 启动器 |
| `spring-ai-starter-model-chat-memory` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。带内存对话记忆存储库的 Spring AI Chat Memory 启动器 |
| `spring-ai-starter-model-chat-memory-repository-cassandra` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Cassandra 对话记忆存储库启动器 |
| `spring-ai-starter-model-chat-memory-repository-jdbc` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI JDBC 对话记忆存储库启动器 |
| `spring-ai-starter-model-chat-memory-repository-mongodb` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI MongoDB 对话记忆启动器 |
| `spring-ai-starter-model-chat-memory-repository-neo4j` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Neo4j 对话记忆存储库启动器 |
| `spring-ai-starter-model-chat-memory-repository-redis` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Redis 对话记忆存储库启动器 |
| `spring-ai-starter-model-deepseek` | Spring AI DeepSeek Spring Boot 启动器 |
| `spring-ai-starter-model-elevenlabs` | Spring AI ElevenLabs 自动配置 |
| `spring-ai-starter-model-google-genai` | Spring AI Google Genai Spring Boot 启动器 |
| `spring-ai-starter-model-google-genai-decision` | Spring AI Google Genai Decision Spring Boot 启动器 |
| `spring-ai-starter-model-google-genai-embedding` | Spring AI Google Genai Embedding Spring Boot 启动器 |
| `spring-ai-starter-model-google-genai-image` | Spring AI Google Genai Image Spring Boot 启动器 |
| `spring-ai-starter-model-google-genai-transcription` | Spring AI Google Genai Transcription Spring Boot 启动器 |
| `spring-ai-starter-model-google-genai-tts` | Spring AI Google Genai 文本转语音 Spring Boot 启动器 |
| `spring-ai-starter-model-mistral-ai` | Spring AI MistralAI Spring Boot 启动器 |
| `spring-ai-starter-model-ollama` | Spring AI Ollama Spring Boot 启动器 |
| `spring-ai-starter-model-openai` | Spring AI Open AI Spring Boot 启动器 |
| `spring-ai-starter-model-postgresml-embedding` | Spring PostgresML Embedding Spring Boot 启动器 |
| `spring-ai-starter-model-session-jdbc` | Spring AI JDBC 会话启动器 |
| `spring-ai-starter-model-stability-ai` | Spring AI Stability Spring Boot 启动器 |
| `spring-ai-starter-model-systemone` | Spring AI System One Spring Boot 启动器 |
| `spring-ai-starter-model-transformers` | Spring AI Transformers Embedding Spring Boot 启动器 |
| `spring-ai-starter-model-vertex-ai-embedding` | Spring AI Vertex Embedding AI Spring Boot 启动器 |
| `spring-ai-starter-tool-search-advisor` | 用于 Tool Search Advisor 的 Spring AI 启动器，可借助搜索索引实现动态工具发现 |
| `spring-ai-starter-vector-store-aws-opensearch` | Spring AI AWS OpenSearch 向量存储启动器 |
| `spring-ai-starter-vector-store-azure` | Spring AI Azure 向量存储启动器 |
| `spring-ai-starter-vector-store-bedrock-knowledgebase` | Spring AI Amazon Bedrock 知识库向量存储启动器 |
| `spring-ai-starter-vector-store-cassandra` | Spring AI Apache Cassandra 向量存储启动器 |
| `spring-ai-starter-vector-store-chroma` | Spring AI Chroma 向量存储启动器 |
| `spring-ai-starter-vector-store-couchbase` | Spring AI Couchbase 存储自动配置 |
| `spring-ai-starter-vector-store-elasticsearch` | Spring AI Elasticsearch 存储启动器 |
| `spring-ai-starter-vector-store-gemfire` | Spring AI GemFire 向量存储启动器 |
| `spring-ai-starter-vector-store-mariadb` | Spring AI MariaDB 向量存储启动器 |
| `spring-ai-starter-vector-store-milvus` | Spring AI Milvus 向量存储自动配置 |
| `spring-ai-starter-vector-store-mongodb-atlas` | Spring AI MongoDB Atlas 存储启动器 |
| `spring-ai-starter-vector-store-neo4j` | Spring AI Neo4j 向量存储启动器 |
| `spring-ai-starter-vector-store-opensearch` | Spring AI OpenSearch 存储自动配置 |
| `spring-ai-starter-vector-store-oracle` | Spring AI Oracle 向量存储自动配置 |
| `spring-ai-starter-vector-store-pgvector` | Spring AI PGVector 向量存储启动器 |
| `spring-ai-starter-vector-store-pinecone` | Spring AI Pinecone 向量存储自动配置 |
| `spring-ai-starter-vector-store-qdrant` | Spring AI Qdrant 向量存储自动配置 |
| `spring-ai-starter-vector-store-redis` | Spring AI Redis 向量存储启动器 |
| `spring-ai-starter-vector-store-s3` | Spring AI S3 向量存储启动器 |
| `spring-ai-starter-vector-store-typesense` | Spring AI Typesense 自动配置 |
| `spring-ai-starter-vector-store-weaviate` | Spring AI Weaviate 向量存储自动配置 |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-starter-mcp-client` | Spring AI MCP Client Spring Boot Starter |
> | `spring-ai-starter-mcp-client-webflux` | Spring AI MCP Client WebFlux Spring Boot Starter |
> | `spring-ai-starter-mcp-server` | Spring AI MCP Server Spring Boot Starter |
> | `spring-ai-starter-mcp-server-webflux` | Spring AI MCP Server WebFlux Spring Boot Starter |
> | `spring-ai-starter-mcp-server-webmvc` | Spring AI MCP Server WebMvc Spring Boot Starter |
> | `spring-ai-starter-model-anthropic` | Spring AI Anthropic Spring Boot Starter |
> | `spring-ai-starter-model-bedrock` | Spring AI Bedrock AI Spring Boot Starter |
> | `spring-ai-starter-model-bedrock-converse` | Spring AI Bedrock Converse API Spring Boot Starter |
> | `spring-ai-starter-model-chat-memory` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Chat Memory Starter with In-memory chat memory repository |
> | `spring-ai-starter-model-chat-memory-repository-cassandra` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Cassandra Chat Memory Repository Starter |
> | `spring-ai-starter-model-chat-memory-repository-jdbc` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI JDBC Chat Memory Repository Starter |
> | `spring-ai-starter-model-chat-memory-repository-mongodb` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI MongoDB Chat Memory Starter |
> | `spring-ai-starter-model-chat-memory-repository-neo4j` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Neo4j Chat Memory Repository Starter |
> | `spring-ai-starter-model-chat-memory-repository-redis` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Redis Chat Memory Repository Starter |
> | `spring-ai-starter-model-deepseek` | Spring AI DeepSeek Spring Boot Starter |
> | `spring-ai-starter-model-elevenlabs` | Spring AI ElevenLabs Auto Configuration |
> | `spring-ai-starter-model-google-genai` | Spring AI Google Genai Spring Boot Starter |
> | `spring-ai-starter-model-google-genai-decision` | Spring AI Google Genai Decision Spring Boot Starter |
> | `spring-ai-starter-model-google-genai-embedding` | Spring AI Google Genai Embedding Spring Boot Starter |
> | `spring-ai-starter-model-google-genai-image` | Spring AI Google Genai Image Spring Boot Starter |
> | `spring-ai-starter-model-google-genai-transcription` | Spring AI Google Genai Transcription Spring Boot Starter |
> | `spring-ai-starter-model-google-genai-tts` | Spring AI Google Genai Text-to-Speech Spring Boot Starter |
> | `spring-ai-starter-model-mistral-ai` | Spring AI MistralAI Spring Boot Starter |
> | `spring-ai-starter-model-ollama` | Spring AI Ollama Spring Boot Starter |
> | `spring-ai-starter-model-openai` | Spring AI Open AI Spring Boot Starter |
> | `spring-ai-starter-model-postgresml-embedding` | Spring PostgresML Embedding Spring Boot Starter |
> | `spring-ai-starter-model-session-jdbc` | Spring AI JDBC Session Starter |
> | `spring-ai-starter-model-stability-ai` | Spring AI Stability Spring Boot Starter |
> | `spring-ai-starter-model-systemone` | Spring AI System One Spring Boot Starter |
> | `spring-ai-starter-model-transformers` | Spring AI Transformers Embedding Spring Boot Starter |
> | `spring-ai-starter-model-vertex-ai-embedding` | Spring AI Vertex Embedding AI Spring Boot Starter |
> | `spring-ai-starter-tool-search-advisor` | Spring AI Starter for the Tool Search Advisor, enabling dynamic tool discovery via a search index |
> | `spring-ai-starter-vector-store-aws-opensearch` | Spring AI AWS OpenSearch Vector Store Starter |
> | `spring-ai-starter-vector-store-azure` | Spring AI Azure Vector Store Starter |
> | `spring-ai-starter-vector-store-bedrock-knowledgebase` | Spring AI Amazon Bedrock Knowledge Base Vector Store Starter |
> | `spring-ai-starter-vector-store-cassandra` | Spring AI Apache Cassandra Vector Store Starter |
> | `spring-ai-starter-vector-store-chroma` | Spring AI Chroma Vector Store Starter |
> | `spring-ai-starter-vector-store-couchbase` | Spring AI Couchbase Store Auto Configuration |
> | `spring-ai-starter-vector-store-elasticsearch` | Spring AI Elasticsearch Store Starter |
> | `spring-ai-starter-vector-store-gemfire` | Spring AI GemFire Vector Store Starter |
> | `spring-ai-starter-vector-store-mariadb` | Spring AI MariaDB Vector Store Starter |
> | `spring-ai-starter-vector-store-milvus` | Spring AI Milvus Vector Store Auto Configuration |
> | `spring-ai-starter-vector-store-mongodb-atlas` | Spring AI MongoDB Atlas Store Starter |
> | `spring-ai-starter-vector-store-neo4j` | Spring AI Neo4j Vector Store Starter |
> | `spring-ai-starter-vector-store-opensearch` | Spring AI OpenSearch Store Auto Configuration |
> | `spring-ai-starter-vector-store-oracle` | Spring AI Oracle Vector Store Auto Configuration |
> | `spring-ai-starter-vector-store-pgvector` | Spring AI PGVector Vector Store Starter |
> | `spring-ai-starter-vector-store-pinecone` | Spring AI Pinecone Vector Store Auto Configuration |
> | `spring-ai-starter-vector-store-qdrant` | Spring AI Qdrant Vector Store Auto Configuration |
> | `spring-ai-starter-vector-store-redis` | Spring AI Redis Vector Store Starter |
> | `spring-ai-starter-vector-store-s3` | Spring AI S3 Vector Store Starter |
> | `spring-ai-starter-vector-store-typesense` | Spring AI Typesense Auto Configuration |
> | `spring-ai-starter-vector-store-weaviate` | Spring AI Weaviate Vector Store Auto Configuration |

## Spring Boot 自动配置模块（Spring Boot Auto-Configuration Modules）

| 构件 | 说明 |
| --- | --- |
| `spring-ai-autoconfigure-mcp-client-common` | Spring AI MCP Client Common 自动配置 |
| `spring-ai-autoconfigure-mcp-client-httpclient` | Spring AI MCP Client（HttpClient）自动配置 |
| `spring-ai-autoconfigure-mcp-client-webflux` | Spring AI MCP WebFlux Client 自动配置 |
| `spring-ai-autoconfigure-mcp-server-common` | 用于 STDIO、SSE 和 Streamable-HTTP 的 Spring AI MCP Server Common 自动配置 |
| `spring-ai-autoconfigure-mcp-server-webflux` | Spring AI MCP Server WebFlux 自动配置 |
| `spring-ai-autoconfigure-mcp-server-webmvc` | Spring AI MCP Server WebMVC 自动配置 |
| `spring-ai-autoconfigure-model-anthropic` | Spring AI Anthropic 自动配置 |
| `spring-ai-autoconfigure-model-audio-observation` | Spring AI Audio Observation 自动配置 |
| `spring-ai-autoconfigure-model-bedrock-ai` | Spring AI Bedrock 自动配置 |
| `spring-ai-autoconfigure-model-chat-client` | Spring AI Chat Client 自动配置 |
| `spring-ai-autoconfigure-model-chat-memory` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Chat Memory 自动配置 |
| `spring-ai-autoconfigure-model-chat-memory-redis` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。该 artifactId 已弃用，并将在未来版本中移除。请改用 `spring-ai-autoconfigure-model-chat-memory-repository-redis`。 |
| `spring-ai-autoconfigure-model-chat-memory-repository-cassandra` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Apache Cassandra 对话记忆存储库自动配置 |
| `spring-ai-autoconfigure-model-chat-memory-repository-jdbc` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring JDBC AI 对话记忆存储库自动配置 |
| `spring-ai-autoconfigure-model-chat-memory-repository-mongodb` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI MongoDB 对话记忆自动配置 |
| `spring-ai-autoconfigure-model-chat-memory-repository-neo4j` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring Neo4j AI 对话记忆存储库自动配置 |
| `spring-ai-autoconfigure-model-chat-memory-repository-redis` | 遗留特性，自 2.1.0 起已弃用：请使用[[Session API]]。Spring AI Redis 对话记忆存储库自动配置 |
| `spring-ai-autoconfigure-model-chat-observation` | Spring AI Chat Observation 自动配置 |
| `spring-ai-autoconfigure-model-decision-observation` | Spring AI Decision Observation 自动配置 |
| `spring-ai-autoconfigure-model-deepseek` | Spring AI DeepSeek 自动配置 |
| `spring-ai-autoconfigure-model-elevenlabs` | Spring AI ElevenLabs 自动配置 |
| `spring-ai-autoconfigure-model-embedding-observation` | Spring AI Embedding Observation 自动配置 |
| `spring-ai-autoconfigure-model-google-genai` | Spring AI Google GenAI 自动配置 |
| `spring-ai-autoconfigure-model-image-observation` | Spring AI Image Observation 自动配置 |
| `spring-ai-autoconfigure-model-mistral-ai` | Spring AI Mistral 自动配置 |
| `spring-ai-autoconfigure-model-ollama` | Spring AI Ollama 自动配置 |
| `spring-ai-autoconfigure-model-openai` | Spring AI OpenAI 自动配置 |
| `spring-ai-autoconfigure-model-postgresml-embedding` | Spring AI PostgresML 自动配置 |
| `spring-ai-autoconfigure-model-session` | 用于 Session 服务的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-model-session-jdbc` | 用于 JDBC Session 存储库的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-model-stability-ai` | Spring AI Stability AI 自动配置 |
| `spring-ai-autoconfigure-model-systemone` | Spring AI System One 自动配置 |
| `spring-ai-autoconfigure-model-tool` | Spring AI Tool Calling 自动配置 |
| `spring-ai-autoconfigure-model-transformers` | Spring AI ONNX Transformers 自动配置 |
| `spring-ai-autoconfigure-model-vertex-ai` | Spring AI Vertex AI 自动配置 |
| `spring-ai-autoconfigure-retry` | Spring AI Retry 自动配置 |
| `spring-ai-autoconfigure-tool-search-advisor` | Spring AI Tool Search Advisor 自动配置 |
| `spring-ai-autoconfigure-vector-store-azure` | 用于 Azure 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-bedrock-knowledgebase` | 用于 Amazon Bedrock 知识库向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-cassandra` | 用于 Apache Cassandra 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-chroma` | 用于 Chroma 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-couchbase` | 用于 Couchbase 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-elasticsearch` | 用于 Elasticsearch 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-gemfire` | 用于 Gemfire 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-mariadb` | 用于 MariaDB 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-milvus` | 用于 Milvus 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-mongodb-atlas` | 用于 MongoDB Atlas 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-neo4j` | 用于 Neo4j 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-observation` | 用于向量存储观测（observation）的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-opensearch` | 用于 Opensearch 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-oracle` | 用于 Oracle 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-pgvector` | 用于 Postgres 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-pinecone` | 用于 Pinecone 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-qdrant` | 用于 Qdrant 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-redis` | 用于 Redis 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-redis-semantic-cache` | Spring AI Redis 语义缓存自动配置 |
| `spring-ai-autoconfigure-vector-store-s3` | 用于 S3 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-typesense` | 用于 Typesense 向量存储的 Spring AI 自动配置 |
| `spring-ai-autoconfigure-vector-store-weaviate` | 用于 Weaviate 向量存储的 Spring AI 自动配置 |

> [!quote]- 英文原文
> | Artifact | Description |
> | --- | --- |
> | `spring-ai-autoconfigure-mcp-client-common` | Spring AI MCP Client Common Auto Configuration |
> | `spring-ai-autoconfigure-mcp-client-httpclient` | Spring AI MCP Client (HttpClient) Auto Configuration |
> | `spring-ai-autoconfigure-mcp-client-webflux` | Spring AI MCP WebFlux Client Auto Configuration |
> | `spring-ai-autoconfigure-mcp-server-common` | Spring AI MCP Server Common Auto Configuration for STDIO, SSE and Streamable-HTTP |
> | `spring-ai-autoconfigure-mcp-server-webflux` | Spring AI MCP Server WebFlux Auto Configuration |
> | `spring-ai-autoconfigure-mcp-server-webmvc` | Spring AI MCP Server WebMVC Auto Configuration |
> | `spring-ai-autoconfigure-model-anthropic` | Spring AI Anthropic Auto Configuration |
> | `spring-ai-autoconfigure-model-audio-observation` | Spring AI Audio Observation Auto Configuration |
> | `spring-ai-autoconfigure-model-bedrock-ai` | Spring AI Bedrock Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-client` | Spring AI Chat Client Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-memory` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Chat Memory Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-memory-redis` | Legacy, deprecated since 2.1.0: use [[Session API]]. The artifactId is deprecated and will be removed in a future release. Please use spring-ai-autoconfigure-model-chat-memory-repository-redis instead. |
> | `spring-ai-autoconfigure-model-chat-memory-repository-cassandra` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Apache Cassandra Chat Memory Repository Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-memory-repository-jdbc` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring JDBC AI Chat Memory Repository Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-memory-repository-mongodb` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI MongoDB Chat Memory Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-memory-repository-neo4j` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring Neo4j AI Chat Memory Repository Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-memory-repository-redis` | Legacy, deprecated since 2.1.0: use [[Session API]]. Spring AI Redis Chat Memory Repository Auto Configuration |
> | `spring-ai-autoconfigure-model-chat-observation` | Spring AI Chat Observation Auto Configuration |
> | `spring-ai-autoconfigure-model-decision-observation` | Spring AI Decision Observation Auto Configuration |
> | `spring-ai-autoconfigure-model-deepseek` | Spring AI DeepSeek Auto Configuration |
> | `spring-ai-autoconfigure-model-elevenlabs` | Spring AI ElevenLabs Auto Configuration |
> | `spring-ai-autoconfigure-model-embedding-observation` | Spring AI Embedding Observation Auto Configuration |
> | `spring-ai-autoconfigure-model-google-genai` | Spring AI Google GenAI Auto Configuration |
> | `spring-ai-autoconfigure-model-image-observation` | Spring AI Image Observation Auto Configuration |
> | `spring-ai-autoconfigure-model-mistral-ai` | Spring AI Mistral Auto Configuration |
> | `spring-ai-autoconfigure-model-ollama` | Spring AI Ollama Auto Configuration |
> | `spring-ai-autoconfigure-model-openai` | Spring AI OpenAI Auto Configuration |
> | `spring-ai-autoconfigure-model-postgresml-embedding` | Spring AI PostgresML Auto Configuration |
> | `spring-ai-autoconfigure-model-session` | Spring AI Auto Configuration for the Session service |
> | `spring-ai-autoconfigure-model-session-jdbc` | Spring AI Auto Configuration for the JDBC Session repository |
> | `spring-ai-autoconfigure-model-stability-ai` | Spring AI Stability AI Auto Configuration |
> | `spring-ai-autoconfigure-model-systemone` | Spring AI System One Auto Configuration |
> | `spring-ai-autoconfigure-model-tool` | Spring AI Tool Calling Auto Configuration |
> | `spring-ai-autoconfigure-model-transformers` | Spring AI ONNX Transformers Auto Configuration |
> | `spring-ai-autoconfigure-model-vertex-ai` | Spring AI Vertex AI Auto Configuration |
> | `spring-ai-autoconfigure-retry` | Spring AI Retry Auto Configuration |
> | `spring-ai-autoconfigure-tool-search-advisor` | Spring AI Tool Search Advisor Auto Configuration |
> | `spring-ai-autoconfigure-vector-store-azure` | Spring AI Auto Configuration for Azure vector store |
> | `spring-ai-autoconfigure-vector-store-bedrock-knowledgebase` | Spring AI Auto Configuration for Amazon Bedrock Knowledge Base vector store |
> | `spring-ai-autoconfigure-vector-store-cassandra` | Spring AI Auto Configuration for Apache Cassandra vector store |
> | `spring-ai-autoconfigure-vector-store-chroma` | Spring AI Auto Configuration for Chroma vector store |
> | `spring-ai-autoconfigure-vector-store-couchbase` | Spring AI Auto Configuration for Couchbase vector store |
> | `spring-ai-autoconfigure-vector-store-elasticsearch` | Spring AI Auto Configuration for Elasticsearch vector store |
> | `spring-ai-autoconfigure-vector-store-gemfire` | Spring AI Auto Configuration for Gemfire vector store |
> | `spring-ai-autoconfigure-vector-store-mariadb` | Spring AI Auto Configuration for MariaDB vector store |
> | `spring-ai-autoconfigure-vector-store-milvus` | Spring AI Auto Configuration for Milvus vector store |
> | `spring-ai-autoconfigure-vector-store-mongodb-atlas` | Spring AI Auto Configuration for MongoDB Atlas vector store |
> | `spring-ai-autoconfigure-vector-store-neo4j` | Spring AI Auto Configuration for Neo4j vector store |
> | `spring-ai-autoconfigure-vector-store-observation` | Spring AI Auto Configuration for vector store observation |
> | `spring-ai-autoconfigure-vector-store-opensearch` | Spring AI Auto Configuration for Opensearch vector store |
> | `spring-ai-autoconfigure-vector-store-oracle` | Spring AI Auto Configuration for Oracle vector store |
> | `spring-ai-autoconfigure-vector-store-pgvector` | Spring AI Auto Configuration for Postgres vector store |
> | `spring-ai-autoconfigure-vector-store-pinecone` | Spring AI Auto Configuration for Pinecone vector store |
> | `spring-ai-autoconfigure-vector-store-qdrant` | Spring AI Auto Configuration for Qdrant vector store |
> | `spring-ai-autoconfigure-vector-store-redis` | Spring AI Auto Configuration for Redis vector store |
> | `spring-ai-autoconfigure-vector-store-redis-semantic-cache` | Spring AI Redis Semantic Cache Auto Configuration |
> | `spring-ai-autoconfigure-vector-store-s3` | Spring AI Auto Configuration for S3 vector store |
> | `spring-ai-autoconfigure-vector-store-typesense` | Spring AI Auto Configuration for Typesense vector store |
> | `spring-ai-autoconfigure-vector-store-weaviate` | Spring AI Auto Configuration for Weaviate vector store |

**来源**：[Modules and Starters](https://docs.spring.io/spring-ai/reference/reference/modules.html) · Spring AI 2.1.1 · 译于 2026-12-20
