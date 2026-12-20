---
title: 向量存储
source: https://docs.spring.io/spring-ai/reference/integrations/vector-stores/index.html
source_title: Vector Stores
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 向量存储（Vector Stores）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

以下是 `VectorStore` 接口的可用实现：

- [[Azure AI Search]] —— [Azure](https://learn.microsoft.com/en-us/azure/search/vector-search-overview) 向量存储。

- [[Apache Cassandra]] —— [Apache Cassandra](https://cassandra.apache.org/doc/latest/cassandra/vector-search/overview.html) 向量存储。

- [[Amazon Bedrock Knowledge Base]] —— [Amazon Bedrock Knowledge Bases](https://aws.amazon.com/bedrock/knowledge-bases/) 向量存储（仅支持相似度搜索）。

- [[Chroma|Chroma 向量存储]] —— [Chroma](https://www.trychroma.com/) 向量存储。

- [[Oracle Coherence|Oracle Coherence 向量存储]] —— [Oracle Coherence](https://coherence.community/) 向量存储。

- [[Couchbase|Couchbase 向量存储]] —— [Couchbase](https://www.couchbase.com/) 向量存储。

- [[Elasticsearch|Elasticsearch 向量存储]] —— [Elasticsearch](https://www.elastic.co/) 向量存储。

- [[GemFire|GemFire 向量存储]] —— [GemFire](https://tanzu.vmware.com/content/blog/vmware-gemfire-vector-database-extension) 向量存储。

- [[MariaDB|MariaDB 向量存储]] —— [MariaDB](https://mariadb.com/) 向量存储。

- [[Milvus|Milvus 向量存储]] —— [Milvus](https://milvus.io/) 向量存储。

- [[MongoDB Atlas|MongoDB Atlas 向量存储]] —— [MongoDB Atlas](https://www.mongodb.com/atlas/database) 向量存储。

- [[Neo4j|Neo4j 向量存储]] —— [Neo4j](https://neo4j.com/) 向量存储。

- [[OpenSearch|OpenSearch 向量存储]] —— [OpenSearch](https://opensearch.org/platform/search/vector-database.html) 向量存储。

- [[Oracle Database|Oracle 向量存储]] —— [Oracle 数据库](https://docs.oracle.com/en/database/oracle/oracle-database/23/vecse/overview-ai-vector-search.html) 向量存储。

- [[PGvector|PgVector 存储]] —— [PostgreSQL/PGVector](https://github.com/pgvector/pgvector) 向量存储。

- [[Pinecone|Pinecone 向量存储]] —— [Pinecone](https://www.pinecone.io/) 向量存储。

- [[Qdrant|Qdrant 向量存储]] —— [Qdrant](https://www.qdrant.tech/) 向量存储。

- [[Redis|Redis 向量存储]] —— [Redis](https://redis.io/) 向量存储。

- [[Typesense|Typesense 向量存储]] —— [Typesense](https://typesense.org/docs/27.1/api/vector-search.html) 向量存储。

- [[Weaviate|Weaviate 向量存储]] —— [Weaviate](https://weaviate.io/) 向量存储。

- [[Amazon S3 Vectors|S3 向量存储]] —— [AWS S3](https://aws.amazon.com/s3/features/vectors/) 向量存储。

- [SimpleVectorStore](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-vector-store/src/main/java/org/springframework/ai/vectorstore/SimpleVectorStore.java) —— 一种简单的向量存储实现，仅适合测试用途。

> [!quote]- 英文原文
> These are the available implementations of the `VectorStore` interface:
>
> - [[Azure AI Search]] - The [Azure](https://learn.microsoft.com/en-us/azure/search/vector-search-overview) vector store.
>
> - [[Apache Cassandra]] - The [Apache Cassandra](https://cassandra.apache.org/doc/latest/cassandra/vector-search/overview.html) vector store.
>
> - [[Amazon Bedrock Knowledge Base]] - The [Amazon Bedrock Knowledge Bases](https://aws.amazon.com/bedrock/knowledge-bases/) vector store (similarity search only).
>
> - [[Chroma|Chroma Vector Store]] - The [Chroma](https://www.trychroma.com/) vector store.
>
> - [[Oracle Coherence|Oracle Coherence Vector Store]] - The [Oracle Coherence](https://coherence.community/) vector store.
>
> - [[Couchbase|Couchbase Vector Store]] - The [Couchbase](https://www.couchbase.com/) vector store.
>
> - [[Elasticsearch|Elasticsearch Vector Store]] - The [Elasticsearch](https://www.elastic.co/) vector store.
>
> - [[GemFire|GemFire Vector Store]] - The [GemFire](https://tanzu.vmware.com/content/blog/vmware-gemfire-vector-database-extension) vector store.
>
> - [[MariaDB|MariaDB Vector Store]] - The [MariaDB](https://mariadb.com/) vector store.
>
> - [[Milvus|Milvus Vector Store]] - The [Milvus](https://milvus.io/) vector store.
>
> - [[MongoDB Atlas|MongoDB Atlas Vector Store]] - The [MongoDB Atlas](https://www.mongodb.com/atlas/database) vector store.
>
> - [[Neo4j|Neo4j Vector Store]] - The [Neo4j](https://neo4j.com/) vector store.
>
> - [[OpenSearch|OpenSearch Vector Store]] - The [OpenSearch](https://opensearch.org/platform/search/vector-database.html) vector store.
>
> - [[Oracle Database|Oracle Vector Store]] - The [Oracle Database](https://docs.oracle.com/en/database/oracle/oracle-database/23/vecse/overview-ai-vector-search.html) vector store.
>
> - [[PGvector|PgVector Store]] - The [PostgreSQL/PGVector](https://github.com/pgvector/pgvector) vector store.
>
> - [[Pinecone|Pinecone Vector Store]] - [Pinecone](https://www.pinecone.io/) vector store.
>
> - [[Qdrant|Qdrant Vector Store]] - [Qdrant](https://www.qdrant.tech/) vector store.
>
> - [[Redis|Redis Vector Store]] - The [Redis](https://redis.io/) vector store.
>
> - [[Typesense|Typesense Vector Store]] - The [Typesense](https://typesense.org/docs/27.1/api/vector-search.html) vector store.
>
> - [[Weaviate|Weaviate Vector Store]] - The [Weaviate](https://weaviate.io/) vector store.
>
> - [[Amazon S3 Vectors|S3 Vector Store]] - The [AWS S3](https://aws.amazon.com/s3/features/vectors/) vector store.
>
> - [SimpleVectorStore](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-vector-store/src/main/java/org/springframework/ai/vectorstore/SimpleVectorStore.java) - A simple implementation of a vector storage, good only for testing purposes.

> [!note] 说明
> Azure Cosmos DB 向量存储支持以外部模块的形式提供，由 Azure Cosmos DB 团队维护。更多信息请参阅 [azurecosmosdb.github.io/spring-ai/docs/index.html](https://azurecosmosdb.github.io/spring-ai/docs/index.html)。

> [!quote]- 英文原文
> Azure Cosmos DB vector store support is available as an external module maintained by the Azure Cosmos DB team. See [azurecosmosdb.github.io/spring-ai/docs/index.html](https://azurecosmosdb.github.io/spring-ai/docs/index.html) for more information.

> [!warning] 注意
> `SimpleVectorStore` 实现并非为生产用途而设计，仅应用于测试或演示目的。

> [!quote]- 英文原文
> The `SimpleVectorStore` implementation is not designed for production use and should only be used for testing or demonstration purposes.

未来的版本可能会支持更多实现。

> [!quote]- 英文原文
> More implementations may be supported in future releases.

如果你有希望 Spring AI 支持的向量数据库，请在 GitHub 上提交 issue；更好的做法是提交一个包含相应实现的 pull request。

> [!quote]- 英文原文
> If you have a vector database that needs to be supported by Spring AI, open an issue on GitHub or, even better, submit a pull request with an implementation.

有关每种 `VectorStore` 实现的信息，可以在本章的各小节中找到。

> [!quote]- 英文原文
> Information on each of the `VectorStore` implementations can be found in the subsections of this chapter.

**来源**：[Vector Stores](https://docs.spring.io/spring-ai/reference/integrations/vector-stores/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
