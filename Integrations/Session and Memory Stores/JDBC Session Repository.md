---
title: JDBC 会话存储库
source: https://docs.spring.io/spring-ai/reference/integrations/stores/session-jdbc.html
source_title: JDBC Repository
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# JDBC 会话存储库（JDBC Repository）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`spring-ai-session-jdbc` 将会话存储在关系数据库中。它开箱即用地支持 PostgreSQL、MySQL、MariaDB、Microsoft SQL Server、H2 和 HSQLDB。

> [!quote]- 英文原文
> `spring-ai-session-jdbc` stores sessions in a relational database. It supports PostgreSQL, MySQL, MariaDB, Microsoft SQL Server, H2 and HSQLDB out of the box.

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-session-jdbc</artifactId>
</dependency>
```

## 表（Tables）

```
AI_SESSION          session metadata: id, created_at, expires_at, metadata JSON, event_version
AI_SESSION_INDEX    the indexed metadata attributes: session_id, attr_name, attr_value (FK → AI_SESSION)
AI_SESSION_EVENT    the event log, ordered by a database-assigned seq (FK → AI_SESSION, ON DELETE CASCADE)
```

日志是只追加的：一次压缩会追加一行 `COMPACTION`，通过事件 id 指明活动视图，并且从不更新或删除任何一行。

> [!quote]- 英文原文
> The log is append-only: a compaction appends a `COMPACTION` row that names the active view by event id, and never updates or deletes a row.

## 数据库模式（Schema）

schema 脚本位于 classpath 上。每种受支持的数据库都有一种方言（从数据库元数据中检测得到）和一个脚本：

| 数据库 | 方言 | 脚本 |
| --- | --- | --- |
| PostgreSQL | `PostgresJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-postgresql.sql` |
| MySQL、MariaDB | `MysqlJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-mysql.sql` |
| Microsoft SQL Server（2016 及更高版本） | `SqlServerJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-sqlserver.sql` |
| H2 | `H2JdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-h2.sql` |
| HSQLDB | `HsqldbJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-hsqldb.sql` |

> [!quote]- 英文原文
> The schema scripts are on the classpath. Each supported database has a dialect, detected from the database metadata, and a script:
>
> | Database | Dialect | Script |
> | --- | --- | --- |
> | PostgreSQL | `PostgresJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-postgresql.sql` |
> | MySQL, MariaDB | `MysqlJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-mysql.sql` |
> | Microsoft SQL Server (2016 and later) | `SqlServerJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-sqlserver.sql` |
> | H2 | `H2JdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-h2.sql` |
> | HSQLDB | `HsqldbJdbcSessionRepositoryDialect` | `org/springframework/ai/session/jdbc/schema-hsqldb.sql` |

其他数据库会在启动时被拒绝，并抛出 `IllegalStateException`；要使用这类数据库，请实现 `JdbcSessionRepositoryDialect` 并将其传给 builder。使用自动配置时，由一个 `JdbcSessionRepositoryBuilderCustomizer` bean 传入它；参见[[JDBC Session Repository#自动配置（Auto-configuration）|自动配置]]。

> [!quote]- 英文原文
> Another database is rejected at startup with an `IllegalStateException`; to use one, implement `JdbcSessionRepositoryDialect` and pass it to the builder. With the auto-configuration, a `JdbcSessionRepositoryBuilderCustomizer` bean passes it; see [[JDBC Session Repository#自动配置（Auto-configuration）|Auto-configuration]].

使用自动配置时，`initialize-schema` 会在启动时应用该脚本。否则，可使用 Spring Boot 的 SQL 初始化：`spring.sql.init.schema-locations=classpath:org/springframework/ai/session/jdbc/schema-postgresql.sql`，或者把脚本复制到你的迁移工具中。这些脚本可以安全地重复运行。

> [!quote]- 英文原文
> With the auto-configuration, `initialize-schema` applies the script on startup. Otherwise use Spring Boot’s SQL initialization, `spring.sql.init.schema-locations=classpath:org/springframework/ai/session/jdbc/schema-postgresql.sql`, or copy the script into your migration tool. The scripts are safe to re-run.

## 手动配置 Bean（Manual bean setup）

```java
@Bean
SessionRepository sessionRepository(DataSource dataSource) {
    return JdbcSessionRepository.builder()
        .dataSource(dataSource)                               // the dialect is detected
        .build();
}

@Bean
SessionService sessionService(SessionRepository sessionRepository) {
    return DefaultSessionService.builder().sessionRepository(sessionRepository).build();
}
```

builder 接受以下可选覆盖项：

> [!quote]- 英文原文
> The builder accepts optional overrides:

```java
JdbcSessionRepository.builder()
    .dataSource(dataSource)
    .dialect(new PostgresJdbcSessionRepositoryDialect())      // an explicit dialect
    .transactionManager(transactionManager)                   // a transaction manager of your own
    .jsonMapper(jsonMapper)                                   // the JSON serialization of metadata and payloads
    .indexedAttributes(Set.of("tenant"))                      // besides the principal name
    .build();
```

## 设计说明（Design notes）

**事件序列化。** 事件保存在四个列中：`event_type`、`message_type`（事件携带消息时，为该消息的 `MessageType`，否则为 `NULL`）、`message_content`（该消息的纯文本；单独一列，以便存储库可以搜索它）以及 `payload`（JSON，永不为 `NULL`）。会话和事件的 `metadata` 列同样是 JSON，也永不为 `NULL`；如果某张表是用早期脚本创建的，而这些列可为空，就需要补上该约束。对于携带消息的事件，payload 保存该消息有序的 Spring AI `MessagePart` 及其元数据，序列化时使用各部分自身的多态 JSON，因此媒体、工具调用、工具结果和提供方签名的推理内容都能在一次往返后完整保留。对于任何其他事件类型，payload 保存 `SessionEvent.getPayload()`。`SessionEventCodec` 定义了这种形态，因此你自己编写的存储库也可以保持一致。

> [!quote]- 英文原文
> **Event serialization.** An event is stored in four columns: `event_type`, `message_type` (the `MessageType` of an event that carries a message, else `NULL`), `message_content` (the plain text of that message, its own column so a store can search it) and `payload` (JSON, never `NULL`). The `metadata` columns of a session and of an event are JSON and never `NULL` either; a table created from an earlier script, where they were nullable, needs the constraint added. For an event with a message the payload holds the message’s ordered Spring AI `MessagePart`s and its metadata, serialized with the parts' own polymorphic JSON, so media, tool calls, tool results and provider-signed reasoning all survive a round trip. For any other event type it holds `SessionEvent.getPayload()`. `SessionEventCodec` defines this shape, so a store of your own can keep the same thing.

**幂等追加。** `appendEvent` 在插入之前会在会话行锁之下查找事件 id。对同一会话而言，已存储的 id 表示一次重试的追加，会被当作无操作；被另一个会话使用的 id 则会被拒绝。先做检查，而不是依赖唯一约束冲突，可以避免重放把调用方外围的事务标记为仅可回滚（rollback-only），或让它中止：在 PostgreSQL 上会中止，在启用 `XACT_ABORT ON` 的 SQL Server 上也会中止。出于同样的原因，`saveIfAbsent` 在这两个数据库上也会避免该冲突：PostgreSQL 上的 `INSERT … ON CONFLICT DO NOTHING` 和 SQL Server 上仅插入的 `MERGE` 都会通过更新计数报告已存在的 id。

> [!quote]- 英文原文
> **Idempotent append.** `appendEvent` looks the event id up under the session row lock before inserting. An id already stored for the same session is a retried append and a no-op; an id used by another session is rejected. Checking first, rather than relying on a unique-constraint violation, keeps a replay from marking a caller’s surrounding transaction rollback-only, or aborting it on PostgreSQL and, with `XACT_ABORT ON`, on SQL Server. `saveIfAbsent` avoids the violation on these two databases for the same reason: `INSERT … ON CONFLICT DO NOTHING` on PostgreSQL and an insert-only `MERGE` on SQL Server report an existing id through the update count.

**乐观并发。** `AI_SESSION` 的 `event_version` 列会在每次追加新事件以及每次成功执行 `appendEvents` 时递增。`appendEvents` 在插入之前用 `UPDATE … WHERE event_version = ?` 认领版本，因此两次并发的压缩无法同时落下一个边界。`appendEvent` 也会先在同一把行锁之下提升版本，因此压缩永远不会错过正在追加的事件：事件的 `seq` 只有在压缩提交之后才被分配，并且会作为此后追加的事件进入视图。

> [!quote]- 英文原文
> **Optimistic concurrency.** The `event_version` column of `AI_SESSION` advances on every append of a new event and every successful `appendEvents`. `appendEvents` claims the version with `UPDATE … WHERE event_version = ?` before inserting, so two concurrent compactions cannot both land a boundary. An `appendEvent` bumps the version first too, under the same row lock, so a compaction never misses an event that is being appended: the event’s `seq` is assigned only once the compaction has committed, and it enters the view as appended since.

![一次压缩与一次并发追加](<assets/JDBC Session Repository 01.svg>)

*图 1 — 一次压缩与一次并发追加（A compaction and a concurrent append）*

**活动视图。** 带视图标志的读取会选择该会话最新的 `COMPACTION` 行，用一次查询取出该行指名的各行以及从该边界开始往后的所有行，按 `seq` 排序，并让 `EventFilter.apply` 把它们排成视图顺序，再进行过滤和开窗。

> [!quote]- 英文原文
> **The active view.** A read with the view flag selects the session’s newest `COMPACTION` row, fetches in one query the rows it names plus every row from the boundary on, ordered by `seq`, and lets `EventFilter.apply` put them in view order, filter and window them.

**窗口。** `lastN` 窗口使用 `ORDER BY seq DESC LIMIT ?`，在 SQL Server 上则使用 `OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY`。当窗口落在某一轮的中间时，一次有界的额外查询会取出紧邻的前一条用户消息与窗口之间的行，该查询由 `(session_id, seq)` 索引提供支持，从而让窗口保持各轮完整。每次读取视图之前都会读取的会话最新边界，由 `(session_id, event_type, seq)` 索引提供支持。

> [!quote]- 英文原文
> **Windows.** A `lastN` window is `ORDER BY seq DESC LIMIT ?`, or `OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY` on SQL Server. When the window lands mid-turn, one bounded extra query fetches the rows between the nearest preceding user message and the window, served by the `(session_id, seq)` index, so the window keeps turns whole. The newest boundary of a session, read before every view, is served by the `(session_id, event_type, seq)` index.

**键区分大小写。** 在 MySQL 和 MariaDB 上，id 列和索引列使用 `utf8mb4_bin` 排序规则；在 SQL Server 上使用 `Latin1_General_100_BIN2` 排序规则，因此 `findByMetadata` 和按 id 的查找都区分大小写，与其他数据库上一样。这三个数据库以及 HSQLDB 在比较键时会忽略尾随空格，因此一个会话 id 或事件 id 不能与另一个 id 仅仅相差尾随空格：`abc` 与后面跟一个空格的 `abc` 在那里是同一个 id，而在 PostgreSQL 和 H2 上是不同的 id。`findByMetadata` 不受影响，因为它会在查询返回的会话上重新比较完整的值。

> [!quote]- 英文原文
> **Keys are case-sensitive.** On MySQL and MariaDB the id and index columns use the `utf8mb4_bin` collation, and on SQL Server the `Latin1_General_100_BIN2` collation, so `findByMetadata` and the id lookups are case-sensitive, as on the other databases. These three databases and HSQLDB ignore trailing spaces when they compare keys, so a session id or an event id must not differ from another only by trailing spaces: `abc` and `abc` followed by a space are the same id there, and different ids on PostgreSQL and H2. `findByMetadata` is not affected, because it compares the whole value again on the sessions the query returns.

**索引属性。** 每次保存时，存储库都会把键被配置为索引的元数据条目（始终包括 `SessionAttributes.PRINCIPAL_NAME`）复制到 `AI_SESSION_INDEX`，每个属性一行，取该值的前 512 个字符；随后会在查询返回的会话上比较完整的值，因此这一行只是前缀索引，而不是最终的匹配。`findByMetadata(name, value)` 是对该表的一次查询，并对它返回的内容做精确匹配。

> [!quote]- 英文原文
> **Indexed attributes.** On every save the repository copies the metadata entries whose keys are configured as indexed, always including `SessionAttributes.PRINCIPAL_NAME`, into `AI_SESSION_INDEX`, one row per attribute, on the first 512 characters of the value; the whole value is then compared on the sessions the query returns, so the row is a prefix index, not the match. `findByMetadata(name, value)` is one query over that table and an exact match on what it returns.

**`synthetic` 列**是单独存储的，而不只是存于元数据 JSON 中，因此 `excludeSynthetic` 是一个 SQL 谓词，而不是进程内的扫描。

> [!quote]- 英文原文
> **The `synthetic` column** is stored on its own, not only in the metadata JSON, so `excludeSynthetic` is a SQL predicate rather than an in-process scan.

**搜索。** `searchEvents` 是对该会话消息行的一次查询：每个关键词对应一个 `LOWER(COALESCE(message_content, '')) LIKE LOWER(?) ESCAPE '!'` 谓词，用 `OR` 或 `AND` 连接，并按 `seq` 排序。数据库会同时对两侧做小写转换，因此关键词和文本是按同一套规则折叠的。关键词被绑定在两个 `%` 之间，并转义其中的 `!`、`%` 和 `_`（在 SQL Server 上还包括 `[`），从而按文本进行匹配。一页从第一个匹配开始读取：查询被限制到该页及其之前的各页，然后存储库保留该页。这里没有文本索引：搜索会扫描单个会话的各行，其范围由 `(session_id, seq)` 索引界定。方言可以用 `getKeywordPredicate()` 和 `toKeywordParameter(keyword)` 修改谓词和绑定的值。

> [!quote]- 英文原文
> **Search.** `searchEvents` is one query over the session’s message rows: one `LOWER(COALESCE(message_content, '')) LIKE LOWER(?) ESCAPE '!'` predicate per keyword, joined with `OR` or `AND`, ordered by `seq`. The database lower-cases both sides, so one set of rules folds the keyword and the text. The keyword is bound between two `%`, with `!`, `%` and `_` escaped, and `[` too on SQL Server, so it matches as text. A page is read from the first match on: the query is limited to the page and the pages before it, and the repository keeps the page. There is no text index: the search scans the rows of one session, which the `(session_id, seq)` index bounds. A dialect can change the predicate and the bound value with `getKeywordPredicate()` and `toKeywordParameter(keyword)`.

## 自动配置（Auto-configuration）

起步依赖 `spring-ai-starter-model-session-jdbc` 连同 Spring Boot 的 JDBC starter 一起带来这两个自动配置。`JdbcSessionRepositoryAutoConfiguration` 在存在单个 `DataSource` bean 时创建一个 `JdbcSessionRepository`，而 `SessionServiceAutoConfiguration` 则在单个 `SessionRepository` bean（无论其实现如何）之上创建一个 `DefaultSessionService`。两者都使用 `@ConditionalOnMissingBean`：只要声明了这两种类型之一的 bean，自动配置就会退让。当应用的单个 `PlatformTransactionManager` 位于同一个 `DataSource` 上时（无论是 JDBC、JPA 还是 Hibernate 管理器，或者是一个 JTA 管理器），存储库会在该管理器中执行其写入；对于任何其他管理器（例如用于消息代理或文档存储的管理器），它会使用自己的 `DataSourceTransactionManager`。同样，当应用的单个 `JdbcTemplate` 位于同一个 `DataSource` 上时（该模板带有 `spring.jdbc.template.*` 设置），它会用该模板执行语句，否则使用自己的 `JdbcTemplate`。`SessionServiceDecorator` bean 可以包装自动配置的服务，以处理授权之类的横切关注点，而无需对每个 `SessionService` bean 做后处理。

> [!quote]- 英文原文
> The starter, `spring-ai-starter-model-session-jdbc`, brings the two auto-configurations with Spring Boot’s JDBC starter. `JdbcSessionRepositoryAutoConfiguration` creates a `JdbcSessionRepository` when a single `DataSource` bean is present, and `SessionServiceAutoConfiguration` a `DefaultSessionService` on top of the single `SessionRepository` bean, whatever its implementation. Both use `@ConditionalOnMissingBean`: declare your own bean of either type and the auto-configuration backs off. The repository runs its writes in the application’s single `PlatformTransactionManager` when that manager is on the same `DataSource`, JDBC, JPA or Hibernate, or a JTA one; with any other manager, one for a message broker or a document store for example, it uses a `DataSourceTransactionManager` of its own. Likewise it runs its statements with the application’s single `JdbcTemplate`, which carries the `spring.jdbc.template.*` settings, when that template is on the same `DataSource`, and with a `JdbcTemplate` of its own otherwise. A `SessionServiceDecorator` bean wraps the auto-configured service, for a cross-cutting concern such as authorization, without post-processing every `SessionService` bean.

`JdbcSessionRepositoryBuilderCustomizer` bean 可以修改自动配置存储库的 builder，而不替换该 bean：

> [!quote]- 英文原文
> A `JdbcSessionRepositoryBuilderCustomizer` bean changes the builder of the auto-configured repository, without replacing the bean:

```java
@Bean
JdbcSessionRepositoryBuilderCustomizer sessionJsonMapper() {
    JsonMapper sessionMapper = JsonMapper.builder().addModule(new MyMetadataModule()).build();
    return builder -> builder.jsonMapper(sessionMapper);
}
```

mapper 的配置就是元数据和 payload 的存储格式，因此要保持稳定。请给存储库一个它自己的 mapper，而不要使用应用的 `JsonMapper` bean，因为它的 `spring.jackson.*` 设置会因其他原因而变化。

> [!quote]- 英文原文
> The mapper’s configuration is the storage format of the metadata and the payloads, so keep it stable. Give the repository a mapper of its own rather than the application’s `JsonMapper` bean, whose `spring.jackson.*` settings change for other reasons.

定制器按其顺序应用，应用时机在自动配置设置好数据源、索引属性、`JdbcTemplate` 和事务管理器之后，且恰好在存储库构建之前。定制器可以设置 JSON mapper 和方言，并替换 `JdbcTemplate`、事务管理器和索引属性。它设置的索引属性会替换 `spring.ai.session.repository.jdbc.indexed-attributes` 所配置的属性，而不是被添加到其中。定制器必须让存储库保持使用自动配置的 `DataSource`：它不得设置其他数据源；它设置的 `JdbcTemplate` 必须位于该数据源上（直接地或通过 `TransactionAwareDataSourceProxy`），并且它设置的事务管理器必须管理该数据源——可以是位于该数据源上的 JDBC、JPA 或 Hibernate 管理器，也可以是 JTA 管理器。自动配置会在定制器之后检查 builder，否则会让启动失败。如果存储库要使用另一个 `DataSource`，请自行声明一个 `SessionRepository` bean。

> [!quote]- 英文原文
> The customizers are applied in their order, after the auto-configuration has set the data source, the indexed attributes, the `JdbcTemplate` and the transaction manager, and just before the repository is built. A customizer can set the JSON mapper and the dialect, and replace the `JdbcTemplate`, the transaction manager and the indexed attributes. The indexed attributes it sets replace those of `spring.ai.session.repository.jdbc.indexed-attributes`; they are not added to them. A customizer must keep the repository on the auto-configured `DataSource`: it must not set another data source, a `JdbcTemplate` it sets must be on that data source, directly or through a `TransactionAwareDataSourceProxy`, and a transaction manager it sets must manage it, a JDBC, a JPA or a Hibernate manager on it or a JTA one. The auto-configuration checks the builder after the customizers and fails the startup otherwise. For a repository on another `DataSource`, declare a `SessionRepository` bean of your own.

定制器还可以为一个没有方言的数据库指定方言，否则自动配置会在启动时拒绝这种数据库。这样的数据库还需要有自己的 schema 脚本：用 `spring.ai.session.repository.jdbc.schema` 设置该脚本，并设置 `spring.ai.session.repository.jdbc.initialize-schema=always`，或者用迁移工具创建这些表。

> [!quote]- 英文原文
> A customizer can also name the dialect of a database that has none, which the auto-configuration otherwise rejects at startup. Such a database needs a schema script of its own too: set it with `spring.ai.session.repository.jdbc.schema` and `spring.ai.session.repository.jdbc.initialize-schema=always`, or create the tables with a migration tool.

| 属性 | 默认值 | 描述 |
| --- | --- | --- |
| `spring.ai.session.time-to-live` | `60d` | 服务在会话未指定自己的存活时间时所创建会话的存活时间；可以是任意 `Duration`，例如 `2h` 或 `30d`。 |
| `spring.ai.session.allow-system-messages` | `false` | 是否允许在会话中存储 `SystemMessage`；参见[[System Messages]]。 |
| `spring.ai.session.repository.jdbc.initialize-schema` | `embedded` | schema 脚本何时运行：`embedded`（嵌入式数据库，例如 H2）、`always` 或 `never`。 |
| `spring.ai.session.repository.jdbc.schema` | `classpath:org/springframework/ai/session/jdbc/schema-@@platform@@.sql` | schema 脚本；`@@platform@@` 解析为检测到的数据库。 |
| `spring.ai.session.repository.jdbc.platform` | 自动检测 | 覆盖用于解析 `@@platform@@` 的平台检测。 |
| `spring.ai.session.repository.jdbc.continue-on-error` | `true` | schema 脚本执行失败时是否继续启动。 |
| `spring.ai.session.repository.jdbc.indexed-attributes` | 空 | 除主体名称（principal name）之外还要建立索引的元数据键，以便 `findByMetadata` 能为它们给出查询结果。 |

> [!quote]- 英文原文
> | Property | Default | Description |
> | --- | --- | --- |
> | `spring.ai.session.time-to-live` | `60d` | The time to live of a session the service creates without one of its own; any `Duration`, such as `2h` or `30d`. |
> | `spring.ai.session.allow-system-messages` | `false` | Whether a `SystemMessage` may be stored in a session; see [[System Messages]]. |
> | `spring.ai.session.repository.jdbc.initialize-schema` | `embedded` | When the schema script runs: `embedded` (an embedded database such as H2), `always` or `never`. |
> | `spring.ai.session.repository.jdbc.schema` | `classpath:org/springframework/ai/session/jdbc/schema-@@platform@@.sql` | The schema script; `@@platform@@` resolves to the detected database. |
> | `spring.ai.session.repository.jdbc.platform` | detected | Overrides the platform detection used to resolve `@@platform@@`. |
> | `spring.ai.session.repository.jdbc.continue-on-error` | `true` | Whether to continue startup if the schema script fails. |
> | `spring.ai.session.repository.jdbc.indexed-attributes` | empty | The metadata keys indexed besides the principal name, so `findByMetadata` answers for them. |

## 实现存储库（Implementing a repository）

存储库实现 `SessionRepository` 只需遵循一条规则：后端负责选择，核心负责解释。过滤和开窗是后端的工作，因为其开销随日志增长；压缩的含义由核心决定，并以普通写入的形式交给后端。

> [!quote]- 英文原文
> A store implements `SessionRepository` under one rule: the backend owns selection, the core owns interpretation. Filtering and windowing are the backend’s job, because their cost grows with the log; what a compaction means is decided in the core and handed to the backend as plain writes.

- **读取会把过滤下推。** `findEvents(sessionId, filter)` 会在查询中对类型、synthetic 标志和窗口求值。`EventFilter.apply(events)` 是针对以列表形式保存的日志的参考实现；对于存储库无法表达的部分，请使用它。视图读取会取出最新边界所指名的行以及从该边界开始往后的行，并由 `EventFilter.apply` 对它们进行投影、过滤和开窗。`lastN` 窗口会保持各轮完整，如[[Event Filtering#窗口保持轮次完整（Windows keep turns whole）|过滤器页面]]所述。

- **搜索也可以下推。** `searchEvents(sessionId, query)` 有一个默认实现：读取日志并运行 `EventQuery.apply(events)`。当存储库可以在查询中匹配文本时，可以覆盖它，但需与参考实现保持一致：针对整个日志、仅消息事件、绝不含 synthetic 事件、最旧的在前。

- **事件只有一种持久化形态。** `SessionEventCodec` 会把事件编码为它的类型、消息类型、文本和 JSON payload，并再解码回来。

- **压缩就是一次追加。** `appendEvents(sessionId, events, expectedVersion)` 在一次带版本检查的写入中追加边界及其摘要事件，并在版本过期时返回 `false`。已有事件永不移动、改变或消失；`CompactionBoundary.project(log)` 是参考投影。

- **`findByMetadata` 是唯一限定范围的查找**：每个存储库都会对 `SessionAttributes.PRINCIPAL_NAME` 建立索引。

> [!quote]- 英文原文
> - **Reads push the filter down.** `findEvents(sessionId, filter)` evaluates the types, the synthetic flag and the window in the query. `EventFilter.apply(events)` is the reference implementation for a log held as a list; use it for what the store cannot express. A view read fetches the rows the newest boundary names plus the rows from the boundary on, and lets `EventFilter.apply` project, filter and window them. A `lastN` window keeps turns whole, as [[Event Filtering#窗口保持轮次完整（Windows keep turns whole）|the filter page]] describes.
>
> - **A search can be pushed down too.** `searchEvents(sessionId, query)` has a default that reads the log and runs `EventQuery.apply(events)`. Override it when the store can match text in its query, and agree with the reference: the whole log, message events only, never synthetic ones, oldest first.
>
> - **Events have one persisted shape.** `SessionEventCodec` encodes an event into its type, message type, text and JSON payload, and decodes it back.
>
> - **Compaction is an append.** `appendEvents(sessionId, events, expectedVersion)` appends the boundary and its summary events in one version-checked write and returns `false` on a stale version. Existing events never move, change or disappear; `CompactionBoundary.project(log)` is the reference projection.
>
> - **`findByMetadata` is the one scoped lookup**: every store indexes `SessionAttributes.PRINCIPAL_NAME`.

`spring-ai-test` 提供了 `AbstractSessionRepositoryContractTests`，这是内存、H2、HSQLDB、PostgreSQL、MySQL、MariaDB 和 SQL Server 存储库都会运行的测试套件。继承它并返回你的存储库：

> [!quote]- 英文原文
> `spring-ai-test` ships `AbstractSessionRepositoryContractTests`, the suite the in-memory, H2, HSQLDB, PostgreSQL, MySQL, MariaDB and SQL Server repositories run. Extend it and return your repository:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-test</artifactId>
    <scope>test</scope>
</dependency>
```

```java
class MySessionRepositoryContractTests extends AbstractSessionRepositoryContractTests {

    @Override
    protected SessionRepository createRepository() {
        return new MySessionRepository(/* a fresh or emptied store */);
    }

}
```

它涵盖了幂等追加、版本规则、并发创建时的 `saveIfAbsent`、过期清理、每一种过滤条件和窗口，以及每一条压缩规则：版本过期时的原子追加、被拒绝的 id，以及边界所定义的视图（跨链式边界）。

> [!quote]- 英文原文
> It covers idempotent append, the version rules, `saveIfAbsent` under concurrent creates, expiry cleanup, every filter criterion and window, and every compaction rule: an atomic append under a stale version, rejected ids, and the view a boundary defines, across chained boundaries.

**来源**：[JDBC 会话存储库](https://docs.spring.io/spring-ai/reference/integrations/stores/session-jdbc.html) · Spring AI 2.1.1 · 译于 2026-12-20
