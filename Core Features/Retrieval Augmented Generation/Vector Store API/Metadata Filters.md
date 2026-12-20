---
title: 元数据过滤器
source: https://docs.spring.io/spring-ai/reference/rag/vector-store/filters.html
source_title: Metadata Filters
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 元数据过滤器（Metadata Filters）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本节介绍可用于查询结果的各种过滤器。

> [!quote]- 英文原文
> This section describes various filters that you can use against the results of a query.

## 过滤字符串（Filter String）

你可以将类似 SQL 的过滤表达式作为 `String` 传给 `SearchRequest.Builder.filterExpression(String)`、传给 `VectorStore.delete(String)`，或作为 RAG advisor 的 `FILTER_EXPRESSION` 参数传入。`similaritySearch` 没有接受 `String` 过滤器的重载，因此请构建一个 `SearchRequest`：

> [!quote]- 英文原文
> You can pass an SQL-like filter expression as a `String` to `SearchRequest.Builder.filterExpression(String)`, to `VectorStore.delete(String)`, or as the `FILTER_EXPRESSION` parameter of the RAG advisors. `similaritySearch` has no `String` filter overload, so build a `SearchRequest`:

```java
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder()
    .query("A story about a family")
    .filterExpression("genre == 'drama' && year >= 2020")
    .build());
```

考虑以下示例：

- `"country == 'BG'"`

- `"genre == 'drama' && year >= 2020"`

- `"genre in ['comedy', 'documentary', 'drama']"`

- `"genre not in ['comedy', 'documentary']"`

- `"(genre == 'drama' || genre == 'thriller') && year >= 2020"`

- `"not (year < 2020)"`

- `"author is not null"`

> [!quote]- 英文原文
> Consider the following examples:
>
> - `"country == 'BG'"`
>
> - `"genre == 'drama' && year >= 2020"`
>
> - `"genre in ['comedy', 'documentary', 'drama']"`
>
> - `"genre not in ['comedy', 'documentary']"`
>
> - `"(genre == 'drama' || genre == 'thriller') && year >= 2020"`
>
> - `"not (year < 2020)"`
>
> - `"author is not null"`

文本语法支持：

- 比较运算：`==`、`!=`、`>`、`>=`、`<` 和 `⇐`。

- 列表成员关系：`in […​]`，以及 `nin […​]` 或 `not in […​]`。

- 空值检查：`is null` 和 `is not null`。

- 布尔运算符：`&&`（`and`）、`||`（`or`）和 `not`，并可用括号进行分组。

- 值：用单引号或双引号括起的字符串、整数、小数以及 `true` 或 `false`。带 `L` 后缀的整数（例如 `1700000000000L`）会被视为 `Long`；超出 `int` 范围的整数同样如此。

- 键：普通标识符、带点的键（例如 `meta.country`），以及带引号的键（例如 `'release-year'`）。

> [!quote]- 英文原文
> The text syntax supports:
>
> - Comparisons: `==`, `!=`, `>`, `>=`, `<` and `⇐`.
>
> - List membership: `in […​]`, and `nin […​]` or `not in […​]`.
>
> - Null checks: `is null` and `is not null`.
>
> - Boolean operators: `&&` (`and`), `||` (`or`) and `not`, with parentheses for grouping.
>
> - Values: strings in single or double quotes, integers, decimals and `true` or `false`. An integer with an `L` suffix, such as `1700000000000L`, is a `Long`, and so is an integer too large for an `int`.
>
> - Keys: plain identifiers, dotted keys such as `meta.country`, and quoted keys such as `'release-year'`.

关键字不区分大小写，例如 `AND` 或 `and` 均可。

> [!quote]- 英文原文
> Keywords are accepted in upper or lower case, such as `AND` or `and`.

## 过滤表达式（Filter.Expression）

你可以使用提供流式 API 的 `FilterExpressionBuilder` 来创建 `Filter.Expression` 实例。一个简单的示例如下：

> [!quote]- 英文原文
> You can create an instance of `Filter.Expression` with a `FilterExpressionBuilder` that exposes a fluent API. A simple example is as follows:

```java
FilterExpressionBuilder b = new FilterExpressionBuilder();
Expression expression = b.eq("country", "BG").build();
```

你可以使用以下运算符构建复杂的表达式：

> [!quote]- 英文原文
> You can build up sophisticated expressions by using the following operators:

```text
EQUALS: '=='
GT: '>'
GE: '>='
LT: '<'
LE: '<='
NE: '!='
```

你可以使用以下运算符组合表达式：

> [!quote]- 英文原文
> You can combine expressions by using the following operators:

```text
AND: 'AND' | 'and' | '&&';
OR: 'OR' | 'or' | '||';
```

考虑以下示例：

> [!quote]- 英文原文
> Considering the following example:

```java
Expression exp = b.and(b.eq("genre", "drama"), b.gte("year", 2020)).build();
```

你也可以使用以下运算符：

> [!quote]- 英文原文
> You can also use the following operators:

```text
IN: 'IN' | 'in';
NIN: 'NIN' | 'nin' | 'NOT IN' | 'not in';
NOT: 'NOT' | 'not';
```

考虑以下示例：

> [!quote]- 英文原文
> Consider the following example:

```java
Expression exp = b.and(b.in("genre", "drama", "documentary"), b.not(b.lt("year", 2020))).build();
```

你也可以使用以下运算符：

> [!quote]- 英文原文
> You can also use the following operators:

```text
IS: 'IS' | 'is';
NULL: 'NULL' | 'null';
NOT NULL: 'NOT NULL' | 'not null';
```

考虑以下示例：

> [!quote]- 英文原文
> Consider the following example:

```java
Expression nullYear = b.isNull("year").build();
Expression withYear = b.isNotNull("year").build();
```

> [!note] 说明
> `IS NULL` 和 `IS NOT NULL` 尚未在所有向量存储中实现。

> [!quote]- 英文原文
> `IS NULL` and `IS NOT NULL` have not been implemented in all vector stores yet.

使用 `group()` 将子表达式组合在一起，就像文本语法中用括号那样：

> [!quote]- 英文原文
> Use `group()` to keep a sub-expression together, as parentheses do in the text syntax:

```java
Expression exp = b.and(
        b.group(b.or(b.eq("genre", "drama"), b.eq("genre", "thriller"))),
        b.gte("year", 2020)).build();
```

## 对共享索引进行分区（Partitioning a Shared Index）

单个向量存储通常会被多个逻辑文档组共享——例如，一个索引中存放着多个客户、项目或知识库的内容。`VectorStore` 作用于整个索引，并根据相似度和你提供的过滤器来返回或删除文档，因此，正是过滤表达式决定了你要处理哪个分组。

> [!quote]- 英文原文
> A single vector store is often shared by many logical groups of documents — for example one index holding content for several customers, projects, or knowledge bases. A `VectorStore` operates over the whole index and returns or removes documents based on similarity and the filter you provide, so a filter expression is what selects the group you want to work with.

做法是在写入每个文档时，用标识其所属分组的元数据为其打标签，然后在搜索和删除时应用相匹配的过滤器：

> [!quote]- 英文原文
> The approach is to tag each document with metadata that identifies its group when it is written, and then apply a matching filter on searches and deletes:

```java
// When writing, record the group the document belongs to.
Document document = new Document(content, Map.of("group", groupId));
vectorStore.add(List.of(document));

// When searching, select documents from that group.
List<Document> results = vectorStore.similaritySearch(SearchRequest.builder()
    .query(query)
    .filterExpression("group == '" + groupId + "'")
    .build());

// When deleting by filter, target the same group.
Filter.Expression scoped = new FilterExpressionBuilder().eq("group", groupId).build();
vectorStore.delete(scoped);
```

有几项做法可以让各分组保持清晰隔离：

- 在写入时为每个文档添加用于标识的元数据，以便之后始终可以据此过滤。

- 在搜索和删除时一致地应用相应的过滤器，使操作只影响目标分组。

> [!quote]- 英文原文
> A couple of practices keep the groups cleanly separated:
>
> - Add the identifying metadata to every document at write time, so it is always available to filter on later.
>
> - Apply the corresponding filter consistently on searches and deletes so an operation only affects the intended group.

**来源**：[Metadata Filters](https://docs.spring.io/spring-ai/reference/rag/vector-store/filters.html) · Spring AI 2.1.1 · 译于 2026-12-20
