---
title: MCP 客户端传输
source: https://docs.spring.io/spring-ai/reference/mcp/client/transports.html
source_title: MCP Client Transports
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 客户端传输（MCP Client Transports）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 传输支持（Transport Support）

自动配置支持多种传输类型：

- 标准 I/O（Stdio）（由 `spring-ai-starter-mcp-client` 和 `spring-ai-starter-mcp-client-webflux` 激活）

- （HttpClient）Streamable-HTTP 与 SSE（由 `spring-ai-starter-mcp-client` 激活）

- （WebFlux）Streamable-HTTP 与 SSE（由 `spring-ai-starter-mcp-client-webflux` 激活）

> [!quote]- 英文原文
> The auto-configuration supports multiple transport types:
>
> - Standard I/O (Stdio) (activated by the `spring-ai-starter-mcp-client` and `spring-ai-starter-mcp-client-webflux`)
>
> - (HttpClient) Streamable-HTTP and SSE (activated by the `spring-ai-starter-mcp-client`)
>
> - (WebFlux) Streamable-HTTP and SSE (activated by the `spring-ai-starter-mcp-client-webflux`)

使用 STDIO 时，客户端会把服务器作为子进程启动，并通过标准输入和输出与其交换消息。
SSE 传输已弃用，请参阅 [[Client Transports#SSE 传输属性（SSE Transport Properties）|SSE 传输属性]]。

> [!quote]- 英文原文
> With STDIO, the client starts the server as a child process and exchanges messages with it over standard input and output.
> The SSE transport is deprecated, see [[Client Transports#SSE 传输属性（SSE Transport Properties）|SSE Transport Properties]].

## Stdio 传输属性（Stdio Transport Properties）

标准 I/O 传输的属性均以 `spring.ai.mcp.client.stdio` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `servers-configuration` | 包含 JSON 格式 MCP 服务器配置的资源 | - |
| `connections` | 命名 stdio 连接配置的映射 | - |
| `connections.[name].command` | 为 MCP 服务器执行的命令 | - |
| `connections.[name].args` | 命令参数列表 | - |
| `connections.[name].env` | 服务器进程的环境变量映射 | - |
| `connections.[name].protocol` | 连接所使用的协议：`LEGACY` 或 `MODERN`。有关现代协议以及现代连接的 `client-scope` 和 `listen` 属性，请参阅 [[MCP 2026-07-28 Connections#STDIO 连接（STDIO Connections）\|STDIO 连接]]。 | `LEGACY` |

> [!quote]- 英文原文
> Properties for Standard I/O transport are prefixed with `spring.ai.mcp.client.stdio`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `servers-configuration` | Resource containing the MCP servers configuration in JSON format | - |
> | `connections` | Map of named stdio connection configurations | - |
> | `connections.[name].command` | The command to execute for the MCP server | - |
> | `connections.[name].args` | List of command arguments | - |
> | `connections.[name].env` | Map of environment variables for the server process | - |
> | `connections.[name].protocol` | The protocol the connection speaks: `LEGACY` or `MODERN`. See [[MCP 2026-07-28 Connections#STDIO 连接（STDIO Connections）\|STDIO Connections]] for the modern protocol and for the `client-scope` and `listen` properties of a modern connection. | `LEGACY` |

示例配置：

> [!quote]- 英文原文
> Example configuration:

```yaml
spring:
  ai:
    mcp:
      client:
        stdio:
          connections:
            server1:
              command: /path/to/server
              args:
                - --port=8080
                - --mode=production
              env:
                API_KEY: your-api-key
                DEBUG: "true"
```

或者，你可以使用外部 JSON 文件、按照 [Claude Desktop 格式](https://modelcontextprotocol.io/quickstart/user)来配置 stdio 连接：

> [!quote]- 英文原文
> Alternatively, you can configure stdio connections using an external JSON file using the [Claude Desktop format](https://modelcontextprotocol.io/quickstart/user):

```yaml
spring:
  ai:
    mcp:
      client:
        stdio:
          servers-configuration: classpath:mcp-servers.json
```

Claude Desktop 格式如下所示：

> [!quote]- 英文原文
> The Claude Desktop format looks like this:

```json
{
  "mcpServers": {
    "filesystem": {
      "command": "npx",
      "args": [
        "-y",
        "@modelcontextprotocol/server-filesystem",
        "/Users/username/Desktop",
        "/Users/username/Downloads"
      ]
    }
  }
}
```

## Windows STDIO 配置（Windows STDIO Configuration）

> [!important] 重要
> 在 Windows 上，`npx`、`npm` 和 `node` 这类命令是以**批处理文件**（`.cmd`）实现的，而不是本机可执行文件。
> Java 的 `ProcessBuilder` 无法直接执行批处理文件，需要使用 `cmd.exe /c` 包装。

> [!quote]- 英文原文
> On Windows, commands like `npx`, `npm`, and `node` are implemented as **batch files** (`.cmd`), not native executables.
> Java’s `ProcessBuilder` cannot execute batch files directly and requires the `cmd.exe /c` wrapper.

### 为什么 Windows 需要特殊处理（Why Windows Needs Special Handling）

当 Java 的 `ProcessBuilder`（由 `StdioClientTransport` 在内部使用）尝试在 Windows 上启动进程时，它只能执行：

- 本机可执行文件（`.exe` 文件）

- `cmd.exe` 可用的系统命令

> [!quote]- 英文原文
> When Java’s `ProcessBuilder` (used internally by `StdioClientTransport`) attempts to spawn a process on Windows, it can only execute:
>
> - Native executables (`.exe` files)
>
> - System commands available to `cmd.exe`

像 `npx.cmd`、`npm.cmd` 乃至 `python.cmd`（Microsoft Store 安装版）这样的 Windows 批处理文件，需要 `cmd.exe` shell 才能执行。

> [!quote]- 英文原文
> Windows batch files like `npx.cmd`, `npm.cmd`, and even `python.cmd` (from the Microsoft Store) require the `cmd.exe` shell to execute them.

### 解决方案：cmd.exe 包装（Solution: cmd.exe Wrapper）

用 `cmd.exe /c` 包装批处理文件命令：

> [!quote]- 英文原文
> Wrap batch file commands with `cmd.exe /c`:

**Windows 配置：**

> [!quote]- 英文原文
> **Windows Configuration:**

```json
{
  "mcpServers": {
    "filesystem": {
      "command": "cmd.exe",
      "args": [
        "/c",
        "npx",
        "-y",
        "@modelcontextprotocol/server-filesystem",
        "C:\\Users\\username\\Desktop"
      ]
    }
  }
}
```

**Linux/macOS 配置：**

> [!quote]- 英文原文
> **Linux/macOS Configuration:**

```json
{
  "mcpServers": {
    "filesystem": {
      "command": "npx",
      "args": [
        "-y",
        "@modelcontextprotocol/server-filesystem",
        "/Users/username/Desktop"
      ]
    }
  }
}
```

### 跨平台编程式配置（Cross-Platform Programmatic Configuration）

对于需要跨平台运行、又不希望使用单独配置文件的应用程序，请在 Spring Boot 应用中使用操作系统检测：

> [!quote]- 英文原文
> For applications that need to work across platforms without separate configuration files, use OS detection in your Spring Boot application:

```java
@Bean(destroyMethod = "close")
@ConditionalOnMissingBean(McpSyncClient.class)
public McpSyncClient mcpClient() {
    ServerParameters stdioParams;

    if (isWindows()) {
        // Windows: cmd.exe /c npx approach
        var winArgs = new ArrayList<>(Arrays.asList(
            "/c", "npx", "-y", "@modelcontextprotocol/server-filesystem", "target"));
        stdioParams = ServerParameters.builder("cmd.exe")
                .args(winArgs)
                .build();
    } else {
        // Linux/Mac: direct npx approach
        stdioParams = ServerParameters.builder("npx")
                .args("-y", "@modelcontextprotocol/server-filesystem", "target")
                .build();
    }

    McpSyncClient client = McpClient.sync(new StdioClientTransport(stdioParams, McpJsonDefaults.getMapper()))
            .requestTimeout(Duration.ofSeconds(10))
            .build();
    client.initialize();
    return client;
}

private static boolean isWindows() {
    return System.getProperty("os.name").toLowerCase().contains("win");
}
```

> [!note] 说明
> 使用 `@Bean` 进行编程式配置时，请添加 `@ConditionalOnMissingBean(McpSyncClient.class)`，以避免与来自 JSON 文件的自动配置发生冲突。

> [!quote]- 英文原文
> When using programmatic configuration with `@Bean`, add `@ConditionalOnMissingBean(McpSyncClient.class)` to avoid conflicts with auto-configuration from JSON files.

### 路径注意事项（Path Considerations）

**相对路径**（推荐，以提升可移植性）：

> [!quote]- 英文原文
> **Relative paths** (recommended for portability):

```json
{
  "command": "cmd.exe",
  "args": ["/c", "npx", "-y", "@modelcontextprotocol/server-filesystem", "target"]
}
```

MCP 服务器会根据应用程序的工作目录来解析相对路径。

> [!quote]- 英文原文
> The MCP server resolves relative paths based on the application’s working directory.

**绝对路径**（Windows 要求使用反斜杠或转义的正斜杠）：

> [!quote]- 英文原文
> **Absolute paths** (Windows requires backslashes or escaped forward slashes):

```json
{
  "command": "cmd.exe",
  "args": ["/c", "npx", "-y", "@modelcontextprotocol/server-filesystem", "C:\\Users\\username\\project\\target"]
}
```

### 需要 cmd.exe 的常见 Windows 批处理文件（Common Windows Batch Files Requiring cmd.exe）

- `npx.cmd`、`npm.cmd` —— Node 包管理器

- `python.cmd` —— Python（Microsoft Store 安装版）

- `pip.cmd` —— Python 包管理器

- `mvn.cmd` —— Maven 包装器

- `gradle.cmd` —— Gradle 包装器

- 自定义的 `.cmd` 或 `.bat` 脚本

> [!quote]- 英文原文
> - `npx.cmd`, `npm.cmd` - Node package managers
>
> - `python.cmd` - Python (Microsoft Store installation)
>
> - `pip.cmd` - Python package manager
>
> - `mvn.cmd` - Maven wrapper
>
> - `gradle.cmd` - Gradle wrapper
>
> - Custom `.cmd` or `.bat` scripts

### 参考实现（Reference Implementation）

请参阅 [Spring AI 示例 - 文件系统](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/filesystem)，了解一个完整的跨平台 MCP 客户端实现，它会自动检测操作系统并相应地配置客户端。

> [!quote]- 英文原文
> See [Spring AI Examples - Filesystem](https://github.com/spring-projects/spring-ai-examples/tree/main/model-context-protocol/filesystem) for a complete cross-platform MCP client implementation that automatically detects the OS and configures the client appropriately.

## Streamable-HTTP 传输属性（Streamable-HTTP Transport Properties）

用于连接 Streamable-HTTP 和无状态 Streamable-HTTP MCP 服务器。
连接也可以使用 2026-07-28 协议修订版，请参阅 [[MCP 2026-07-28 Connections|MCP 2026-07-28（"Modern"）连接]]。

> [!quote]- 英文原文
> Used for connecting to Streamable-HTTP and Stateless Streamable-HTTP MCP servers.
> A connection can also speak the 2026-07-28 protocol revision, see [[MCP 2026-07-28 Connections|MCP 2026-07-28 ("Modern") Connections]].

Streamable-HTTP 传输的属性均以 `spring.ai.mcp.client.streamable-http` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `connections` | 命名 Streamable-HTTP 连接配置的映射 | - |
| `connections.[name].url` | 与 MCP 服务器进行 Streamable-Http 通信的基础 URL 端点 | - |
| `connections.[name].endpoint` | 该连接要使用的 streamable-http 端点（作为 URL 后缀） | `/mcp` |

> [!quote]- 英文原文
> Properties for Streamable-HTTP transport are prefixed with `spring.ai.mcp.client.streamable-http`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `connections` | Map of named Streamable-HTTP connection configurations | - |
> | `connections.[name].url` | Base URL endpoint for Streamable-Http communication with the MCP server | - |
> | `connections.[name].endpoint` | the streamable-http endpoint (as url suffix) to use for the connection | `/mcp` |

示例配置：

> [!quote]- 英文原文
> Example configuration:

```yaml
spring:
  ai:
    mcp:
      client:
        streamable-http:
          connections:
            server1:
              url: http://localhost:8080
            server2:
              url: http://otherserver:8081
              endpoint: /custom-sse
```

## SSE 传输属性（SSE Transport Properties）

> [!warning] 注意
> 客户端 SSE 传输及其 `spring.ai.mcp.client.sse` 属性自 Spring AI 2.0.0 起已弃用，并将被移除。
> 请改用 [[Client Transports#Streamable-HTTP 传输属性（Streamable-HTTP Transport Properties）|Streamable-HTTP]] 连接。

> [!quote]- 英文原文
> The client SSE transport and its `spring.ai.mcp.client.sse` properties are deprecated since Spring AI 2.0.0 and will be removed.
> Use [[Client Transports#Streamable-HTTP 传输属性（Streamable-HTTP Transport Properties）|Streamable-HTTP]] connections instead.

Server-Sent Events（SSE）传输的属性均以 `spring.ai.mcp.client.sse` 为前缀：

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `connections` | 命名 SSE 连接配置的映射 | - |
| `connections.[name].url` | 与 MCP 服务器进行 SSE 通信的基础 URL 端点 | - |
| `connections.[name].sse-endpoint` | 该连接要使用的 SSE 端点（作为 URL 后缀） | `/sse` |

> [!quote]- 英文原文
> Properties for Server-Sent Events (SSE) transport are prefixed with `spring.ai.mcp.client.sse`:
>
> | Property | Description | Default Value |
> | --- | --- | --- |
> | `connections` | Map of named SSE connection configurations | - |
> | `connections.[name].url` | Base URL endpoint for SSE communication with the MCP server | - |
> | `connections.[name].sse-endpoint` | the sse endpoint (as url suffix) to use for the connection | `/sse` |

示例配置：

> [!quote]- 英文原文
> Example configurations:

```yaml
spring:
  ai:
    mcp:
      client:
        sse:
          connections:
            # Simple configuration using default /sse endpoint
            server1:
              url: http://localhost:8080
            # Custom SSE endpoint
            server2:
              url: http://otherserver:8081
              sse-endpoint: /custom-sse
            # Complex URL with path and token (like MCP Hub)
            mcp-hub:
              url: http://localhost:3000
              sse-endpoint: /mcp-hub/sse/cf9ec4527e3c4a2cbb149a85ea45ab01
            # SSE endpoint with query parameters
            api-server:
              url: https://api.example.com
              sse-endpoint: /v1/mcp/events?token=abc123&format=json
```

### URL 拆分指南（URL Splitting Guidelines）

当你拿到完整的 SSE URL 时，将其拆分为基础 URL 和端点路径：

| 完整 URL | 配置 |
| --- | --- |
| `http://localhost:3000/mcp-hub/sse/token123` | `url:` [localhost:3000](http://localhost:3000)<br>`sse-endpoint: /mcp-hub/sse/token123` |
| `https://api.service.com/v2/events?key=secret` | `url:` [api.service.com](https://api.service.com)<br>`sse-endpoint: /v2/events?key=secret` |
| `http://localhost:8080/sse` | `url:` [localhost:8080](http://localhost:8080)<br>`sse-endpoint: /sse`（或省略以使用默认值） |

> [!quote]- 英文原文
> When you have a full SSE URL, split it into base URL and endpoint path:
>
> | Full URL | Configuration |
> | --- | --- |
> | `http://localhost:3000/mcp-hub/sse/token123` | `url:` [localhost:3000](http://localhost:3000)<br>`sse-endpoint: /mcp-hub/sse/token123` |
> | `https://api.service.com/v2/events?key=secret` | `url:` [api.service.com](https://api.service.com)<br>`sse-endpoint: /v2/events?key=secret` |
> | `http://localhost:8080/sse` | `url:` [localhost:8080](http://localhost:8080)<br>`sse-endpoint: /sse` (or omit for default) |

### 排查 SSE 连接（Troubleshooting SSE Connections）

**404 Not Found 错误：**

> [!quote]- 英文原文
> **404 Not Found Errors:**

- 验证 URL 拆分：确保基础 `url` 只包含协议、主机和端口

- 检查 `sse-endpoint` 是否以 `/` 开头，并包含完整路径和查询参数

- 在浏览器或 curl 中直接测试完整 URL，确认它可以访问

> [!quote]- 英文原文
> - Verify URL splitting: ensure the base `url` contains only the scheme, host, and port
>
> - Check the `sse-endpoint` starts with `/` and includes the full path and query parameters
>
> - Test the full URL directly in a browser or curl to confirm it’s accessible

**来源**：[MCP Client Transports](https://docs.spring.io/spring-ai/reference/mcp/client/transports.html) · Spring AI 2.1.1 · 译于 2026-12-20
