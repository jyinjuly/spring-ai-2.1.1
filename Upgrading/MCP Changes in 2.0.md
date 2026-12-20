---
title: Spring AI 2.0 中的 MCP 变更
source: https://docs.spring.io/spring-ai/reference/upgrading/mcp-2-0.html
source_title: MCP Changes in Spring AI 2.0
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Spring AI 2.0 中的 MCP 变更（MCP Changes in Spring AI 2.0）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

从 **Spring AI 2.0** 开始，Spring 专属的 MCP 传输实现（`mcp-spring-webflux` 和 `mcp-spring-webmvc`）不再由 MCP Java SDK 提供。它们已被移入 Spring AI 项目本身。这是一项破坏性变更，直接引用这些传输构件或类的应用需要更新依赖和 import。

> [!quote]- 英文原文
> Starting with **Spring AI 2.0**, the Spring-specific MCP transport implementations (`mcp-spring-webflux` and `mcp-spring-webmvc`) are no longer shipped by the MCP Java SDK.
> They have been moved into the Spring AI project itself.
> This is a breaking change that requires dependency and import updates for applications that directly reference these transport artifacts or classes.

## Maven 依赖 Group ID 变更（Maven Dependency Group ID Change）

`mcp-spring-webflux` 和 `mcp-spring-webmvc` 构件已从 `io.modelcontextprotocol.sdk` group 迁移到 `org.springframework.ai`。

> [!quote]- 英文原文
> The `mcp-spring-webflux` and `mcp-spring-webmvc` artifacts have moved from the `io.modelcontextprotocol.sdk` group to `org.springframework.ai`.

**之前（MCP Java SDK < 1.0.x 且 Spring AI < 2.0.x）**

> [!quote]- 英文原文
> Before (MCP Java SDK < 1.0.x and Spring AI < 2.0.x)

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

**之后（MCP Java SDK >= 1.0.x 且 Spring AI >= 2.0.x）**

> [!quote]- 英文原文
> After (MCP Java SDK >= 1.0.x and Spring AI >= 2.0.x)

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
> 使用 `spring-ai-bom` 或 Spring AI starter 依赖（`spring-ai-starter-mcp-server-webflux`、`spring-ai-starter-mcp-server-webmvc`、`spring-ai-starter-mcp-client-webflux`）时，**不需要显式指定版本**——BOM 会自动管理版本。

> [!quote]- 英文原文
> When using the `spring-ai-bom` or the Spring AI starter dependencies (`spring-ai-starter-mcp-server-webflux`, `spring-ai-starter-mcp-server-webmvc`, `spring-ai-starter-mcp-client-webflux`) **no explicit version is needed** — the BOM manages it automatically.

## Java 包迁移（Java Package Relocation）

所有传输类都已迁移到 `org.springframework.ai` 包。

> [!quote]- 英文原文
> All transport classes have been relocated to `org.springframework.ai` packages.

**表 1 — 服务端传输类（Table 1. Server transport classes）**

| 类 | 旧包（MCP SDK） | 新包（Spring AI） |
| --- | --- | --- |
| `WebFluxSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
| `WebFluxStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
| `WebFluxStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
| `WebMvcSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
| `WebMvcStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
| `WebMvcStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |

> [!quote]- 英文原文
> | Class | Old package (MCP SDK) | New package (Spring AI) |
> | --- | --- | --- |
> | `WebFluxSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
> | `WebFluxStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
> | `WebFluxStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webflux.transport` |
> | `WebMvcSseServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
> | `WebMvcStreamableServerTransportProvider` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |
> | `WebMvcStatelessServerTransport` | `io.modelcontextprotocol.server.transport` | `org.springframework.ai.mcp.server.webmvc.transport` |

**表 2 — 客户端传输类（Table 2. Client transport classes）**

| 类 | 旧包（MCP SDK） | 新包（Spring AI） |
| --- | --- | --- |
| `WebFluxSseClientTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |
| `WebClientStreamableHttpTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |

> [!quote]- 英文原文
> | Class | Old package (MCP SDK) | New package (Spring AI) |
> | --- | --- | --- |
> | `WebFluxSseClientTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |
> | `WebClientStreamableHttpTransport` | `io.modelcontextprotocol.client.transport` | `org.springframework.ai.mcp.client.webflux.transport` |

**import 更新示例（Example import update）**

> [!quote]- 英文原文
> Example import update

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

## MCP SDK 版本要求（MCP SDK Version Requirement）

Spring AI 2.0 需要 **MCP Java SDK 1.0.0**（RC1 或更高版本）。SDK 版本已从 `0.18.x` 升级到 `1.0.x` 发布系列。请相应地更新你的 BOM 或显式版本。

> [!quote]- 英文原文
> Spring AI 2.0 requires **MCP Java SDK 1.0.0** (RC1 or later).
> The SDK version has been bumped from `0.18.x` to the `1.0.x` release line.
> Update your BOM or explicit version accordingly.

## Spring Boot 自动配置用户（Spring Boot Auto-configuration Users）

如果你通过 Spring AI starter **仅依赖 Spring Boot 自动配置**，则**不需要**更改任何 Java 代码。自动配置已在内部更新为引用新的包。只需按上文所述更新你的 `pom.xml`/`build.gradle` 依赖坐标。

> [!quote]- 英文原文
> If you rely **exclusively on Spring Boot auto-configuration** via the Spring AI starters, you do **not** need to change any Java code.
> The auto-configurations have already been updated internally to reference the new packages.
> Only update your `pom.xml`/`build.gradle` dependency coordinates as described above.

**来源**：[MCP Changes in Spring AI 2.0](https://docs.spring.io/spring-ai/reference/upgrading/mcp-2-0.html) · Spring AI 2.1.1 · 译于 2026-12-20
