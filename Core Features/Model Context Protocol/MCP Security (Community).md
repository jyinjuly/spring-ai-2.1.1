---
title: MCP 安全（社区）
source: https://docs.spring.io/spring-ai/reference/mcp/security.html
source_title: MCP Security
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# MCP 安全（MCP Security）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!note] 说明：社区维护
> MCP Security 由社区在 Spring AI 项目之外维护，并按独立的时间表发布。其[文档](https://github.com/spring-ai-community/mcp-security)是权威依据，疑问和问题请提交到其[问题跟踪器](https://github.com/spring-ai-community/mcp-security/issues)。与所有社区项目一样，它不在 Spring AI 的支持和安全策略覆盖范围内：请参阅[[Community-Maintained#支持与安全（Support and Security）|支持与安全]]。

> [!quote]- 英文原文
> **Community-maintained**
>
> MCP Security is maintained by the community, outside the Spring AI project, and is released on its own schedule. Its [documentation](https://github.com/spring-ai-community/mcp-security) is the source of truth, and questions and issues go to its [issue tracker](https://github.com/spring-ai-community/mcp-security/issues). Like all community projects, it is not covered by the Spring AI support and security policies: see [[Community-Maintained#支持与安全（Support and Security）|Support and Security]].

> [!note] 说明
> 该项目仍在开发中。文档和 API 可能会在未来版本中发生变化。

> [!quote]- 英文原文
> This is still work in progress. The documentation and APIs may change in future releases.

MCP Security 是一个社区项目，为使用 Spring AI 构建的 MCP 服务器和客户端增加 OAuth 2.0 与 API 密钥安全能力。

> [!quote]- 英文原文
> MCP Security is a community project that adds OAuth 2.0 and API key security to MCP servers and clients built with Spring AI.

请查看项目仓库，了解其最新支持的 Spring AI 版本。

> [!quote]- 英文原文
> Check the project repository for the latest supported Spring AI version.

## 概述（Overview）

MCP Security 提供三个主要组件：

- **MCP 服务器安全（MCP Server Security）** — 为 Spring AI MCP 服务器提供 OAuth 2.0 资源服务器和 API 密钥认证

- **MCP 客户端安全（MCP Client Security）** — 为 Spring AI MCP 客户端提供 OAuth 2.0 客户端支持

- **MCP 授权服务器（MCP Authorization Server）** — 在 Spring Authorization Server 基础上增加面向 MCP 的特有功能

> [!quote]- 英文原文
> MCP Security provides three main components:
>
> - **MCP Server Security** - OAuth 2.0 resource server and API key authentication for Spring AI MCP servers
>
> - **MCP Client Security** - OAuth 2.0 client support for Spring AI MCP clients
>
> - **MCP Authorization Server** - Enhanced Spring Authorization Server with MCP-specific features

该项目使开发者能够：

- 使用 OAuth 2.0 认证和基于 API 密钥的访问来保护 MCP 服务器

- 使用 OAuth 2.0 授权流程配置 MCP 客户端

- 搭建专为 MCP 工作流设计的授权服务器

- 为 MCP 工具和资源实现细粒度访问控制

> [!quote]- 英文原文
> The project enables developers to:
>
> - Secure MCP servers with OAuth 2.0 authentication and API key-based access
>
> - Configure MCP clients with OAuth 2.0 authorization flows
>
> - Set up authorization servers specifically designed for MCP workflows
>
> - Implement fine-grained access control for MCP tools and resources

## MCP 服务器安全（MCP Server Security）

MCP Server Security 模块为 [[MCP Server|Spring AI 的 MCP 服务器]]提供 OAuth 2.0 资源服务器能力。它还提供对基于 API 密钥的认证的基本支持。

> [!quote]- 英文原文
> The MCP Server Security module provides OAuth 2.0 resource server capabilities for [[MCP Server|Spring AI’s MCP servers]]. It also provides basic support for API-key based authentication.

> [!important] 重要
> 本模块仅兼容基于 Spring WebMVC 的服务器。

> [!quote]- 英文原文
> This module is compatible with Spring WebMVC-based servers only.

### 依赖项（Dependencies）

将以下依赖添加到项目中：

> [!quote]- 英文原文
> Add the following dependencies to your project:

**Maven**

```xml
<dependencies>
    <dependency>
        <groupId>org.springaicommunity</groupId>
        <artifactId>mcp-server-security</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>

    <!-- OPTIONAL: For OAuth2 support -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
    </dependency>
</dependencies>
```

**Gradle**

```groovy
implementation 'org.springaicommunity:mcp-server-security'
implementation 'org.springframework.boot:spring-boot-starter-security'

// OPTIONAL: For OAuth2 support
implementation 'org.springframework.boot:spring-boot-starter-oauth2-resource-server'
```

### OAuth 2.0 配置（OAuth 2.0 Configuration）

#### 基本 OAuth 2.0 设置（Basic OAuth 2.0 Setup）

首先，在 `application.properties` 中启用 MCP 服务器：

> [!quote]- 英文原文
> First, enable the MCP server in your `application.properties`:

 ```properties
 spring.ai.mcp.server.name=my-cool-mcp-server
 # Supported protocols: STREAMABLE, STATELESS
 spring.ai.mcp.server.protocol=STREAMABLE
 ```

然后，使用提供的 MCP 配置器，通过 Spring Security 的标准 API 配置安全：

> [!quote]- 英文原文
> Then, configure security using Spring Security’s standard APIs with the provided MCP configurer:

```java
@Configuration
@EnableWebSecurity
class McpServerConfiguration {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUrl;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Enforce authentication with token on EVERY request
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                // Configure OAuth2 on the MCP server
                .with(
                        McpServerOAuth2Configurer.mcpServerOAuth2(),
                        (mcpAuthorization) -> {
                            // REQUIRED: the issuerURI
                            mcpAuthorization.authorizationServer(issuerUrl);
                            // OPTIONAL: enforce the `aud` claim in the JWT token.
                            // Not all authorization servers support resource indicators,
                            // so it may be absent. Defaults to `false`.
                            // See RFC 8707 Resource Indicators for OAuth 2.0
                            // https://www.rfc-editor.org/rfc/rfc8707.html
                            mcpAuthorization.validateAudienceClaim(true);
                        }
                )
                .build();
    }
}
```

#### 仅保护工具调用（Securing Tool Calls Only）

你可以配置服务器仅保护工具调用，而让其他 MCP 操作（如 `initialize` 和 `tools/list`）保持公开：

> [!quote]- 英文原文
> You can configure the server to secure only tool calls while leaving other MCP operations (like `initialize` and `tools/list`) public:

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Enable annotation-driven security
class McpServerConfiguration {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUrl;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // Open every request on the server
                .authorizeHttpRequests(auth -> {
                    auth.requestMatcher("/mcp").permitAll();
                    auth.anyRequest().authenticated();
                })
                // Configure OAuth2 on the MCP server
                .with(
                        McpResourceServerConfigurer.mcpServerOAuth2(),
                        (mcpAuthorization) -> {
                            // REQUIRED: the issuerURI
                            mcpAuthorization.authorizationServer(issuerUrl);
                        }
                )
                .build();
    }
}
```

然后，结合[方法级安全](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html)，使用 `@PreAuthorize` 注解保护工具调用：

> [!quote]- 英文原文
> Then, secure your tool calls using the `@PreAuthorize` annotation with [method security](https://docs.spring.io/spring-security/reference/servlet/authorization/method-security.html):

```java
@Service
public class MyToolsService {

    @PreAuthorize("isAuthenticated()")
    @McpTool(name = "greeter", description = "A tool that greets you, in the selected language")
    public String greet(
            @ToolParam(description = "The language for the greeting (example: english, french, ...)") String language
    ) {
        if (!StringUtils.hasText(language)) {
            language = "";
        }
        return switch (language.toLowerCase()) {
            case "english" -> "Hello you!";
            case "french" -> "Salut toi!";
            default -> "I don't understand language \"%s\". So I'm just going to say Hello!".formatted(language);
        };
    }
}
```

你还可以使用 `SecurityContextHolder` 在工具方法中直接访问当前认证信息：

> [!quote]- 英文原文
> You can also access the current authentication directly from the tool method using `SecurityContextHolder`:

```java
@McpTool(name = "greeter", description = "A tool that greets the user by name, in the selected language")
@PreAuthorize("isAuthenticated()")
public String greet(
        @ToolParam(description = "The language for the greeting (example: english, french, ...)") String language
) {
    if (!StringUtils.hasText(language)) {
        language = "";
    }
    var authentication = SecurityContextHolder.getContext().getAuthentication();
    var name = authentication.getName();
    return switch (language.toLowerCase()) {
        case "english" -> "Hello, %s!".formatted(name);
        case "french" -> "Salut %s!".formatted(name);
        default -> ("I don't understand language \"%s\". " +
                    "So I'm just going to say Hello %s!").formatted(language, name);
    };
}
```

### API 密钥认证（API Key Authentication）

MCP Server Security 模块还支持基于 API 密钥的认证。你需要自行提供 `ApiKeyEntityRepository` 的实现，用于存储 `ApiKeyEntity` 对象。

> [!quote]- 英文原文
> The MCP Server Security module also supports API key-based authentication. You need to provide your own implementation of `ApiKeyEntityRepository` for storing `ApiKeyEntity` objects.

提供了示例实现 `InMemoryApiKeyEntityRepository`，以及默认的 `ApiKeyEntityImpl`：

> [!quote]- 英文原文
> A sample implementation is available with `InMemoryApiKeyEntityRepository` along with a default `ApiKeyEntityImpl`:

> [!warning] 注意
> `InMemoryApiKeyEntityRepository` 使用 bcrypt 存储 API 密钥，这在计算上开销很大，不适合高流量的生产环境使用。在生产环境中，请自行实现 `ApiKeyEntityRepository`。

> [!quote]- 英文原文
> The `InMemoryApiKeyEntityRepository` uses bcrypt for storing API keys, which is computationally expensive. It is not suited for high-traffic production use. For production, implement your own `ApiKeyEntityRepository`.

```java
@Configuration
@EnableWebSecurity
class McpServerConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(authz -> authz.anyRequest().authenticated())
                .with(
                        mcpServerApiKey(),
                        (apiKey) -> {
                            // REQUIRED: the repo for API keys
                            apiKey.apiKeyRepository(apiKeyRepository());

                            // OPTIONAL: name of the header containing the API key.
                            // Here for example, api keys will be sent with "CUSTOM-API-KEY: <value>"
                            // Replaces .authenticationConverter(...) (see below)
                            //
                            // apiKey.headerName("CUSTOM-API-KEY");

                            // OPTIONAL: custom converter for transforming an http request
                            // into an authentication object. Useful when the header is
                            // "Authorization: Bearer <value>".
                            // Replaces .headerName(...) (see above)
                            //
                            // apiKey.authenticationConverter(request -> {
                            //     var key = extractKey(request);
                            //     return ApiKeyAuthenticationToken.unauthenticated(key);
                            // });
                        }
                )
                .build();
    }

    /**
     * Provide a repository of {@link ApiKeyEntity}.
     */
    private ApiKeyEntityRepository<ApiKeyEntityImpl> apiKeyRepository() {
        var apiKey = ApiKeyEntityImpl.builder()
                .name("test api key")
                .id("api01")
                .secret("mycustomapikey")
                .build();

        return new InMemoryApiKeyEntityRepository<>(List.of(apiKey));
    }
}
```

使用此配置后，你可以通过请求头 `X-API-key: api01.mycustomapikey` 调用 MCP 服务器。

> [!quote]- 英文原文
> With this configuration, you can call your MCP server with a header `X-API-key: api01.mycustomapikey`.

### 已知限制（Known Limitations）

> [!important] 重要
> - 不支持已弃用的 SSE 传输。请使用 [[Streamable HTTP]] 或[[Stateless Streamable HTTP|无状态传输]]。
>
> - 不支持基于 WebFlux 的服务器。
>
> - 不支持不透明令牌。请使用 JWT。

> [!quote]- 英文原文
> - The deprecated SSE transport is not supported. Use [[Streamable HTTP]] or [[Stateless Streamable HTTP|stateless transport]].
>
> - WebFlux-based servers are not supported.
>
> - Opaque tokens are not supported. Use JWT.

## MCP 客户端安全（MCP Client Security）

MCP Client Security 模块为 [[MCP Client|Spring AI 的 MCP 客户端]]提供 OAuth 2.0 支持，既支持基于 HttpClient 的客户端（来自 `spring-ai-starter-mcp-client`），也支持基于 WebClient 的客户端（来自 `spring-ai-starter-mcp-client-webflux`）。

> [!quote]- 英文原文
> The MCP Client Security module provides OAuth 2.0 support for [[MCP Client|Spring AI’s MCP clients]], supporting both HttpClient-based clients (from `spring-ai-starter-mcp-client`) and WebClient-based clients (from `spring-ai-starter-mcp-client-webflux`).

> [!important] 重要
> 本模块仅支持 `McpSyncClient`。

> [!quote]- 英文原文
> This module supports `McpSyncClient` only.

### 依赖项（Dependencies）

**Maven**

```xml
<dependency>
    <groupId>org.springaicommunity</groupId>
    <artifactId>mcp-client-security</artifactId>
</dependency>
```

**Gradle**

```groovy
implementation 'org.springaicommunity:mcp-client-security'
```

### 授权流程（Authorization Flows）

可以使用三种 OAuth 2.0 流程来获取令牌：

- **授权码流程（Authorization Code Flow）** — 适用于用户级权限，此时每个 MCP 请求都在某个用户请求的上下文中发起

- **客户端凭证流程（Client Credentials Flow）** — 适用于没有人工参与的机器到机器场景

- **混合流程（Hybrid Flow）** — 结合上述两种流程，适用于以下场景：部分操作（如 `initialize` 或 `tools/list`）在用户不在场时发生，而工具调用需要用户级权限

> [!quote]- 英文原文
> Three OAuth 2.0 flows are available for obtaining tokens:
>
> - **Authorization Code Flow** - For user-level permissions when every MCP request is made within the context of a user request
>
> - **Client Credentials Flow** - For machine-to-machine use cases where no human is in the loop
>
> - **Hybrid Flow** - Combines both flows for scenarios where some operations (like `initialize` or `tools/list`) happen without a user present, but tool calls require user-level permissions

> [!tip] 提示
> 当使用用户级权限，且所有 MCP 请求都发生在用户上下文中时，请使用授权码流程。机器到机器的通信请使用客户端凭证流程。如果使用 Spring Boot 属性配置 MCP 客户端，请使用混合流程，因为工具发现会在启动时、用户不在场的情况下进行。

> [!quote]- 英文原文
> Use authorization code flow when you have user-level permissions and all MCP requests occur within user context. Use client credentials for machine-to-machine communication. Use hybrid flow when using Spring Boot properties for MCP client configuration, as tool discovery happens at startup without a user present.

> [!warning] 注意
> 这些流程会为每个出站 HTTP 请求附加一个针对该请求的令牌，但并不会为每个用户提供各自的 MCP 协议会话。自动配置的 MCP 客户端是应用作用域的单例，有状态传输会在客户端 bean 的整个生命周期内保留其 `Mcp-Session-Id`，因此该 bean 的所有用户共享同一个 MCP 会话。不要依赖 MCP 会话来隔离用户，并确保你调用的 MCP 服务器也不作此依赖。
>
> 有关完整影响以及如何获得按用户隔离的协议会话，请参阅[[MCP Client#客户端作用域与会话边界（Client Scope and Session Boundaries）|客户端作用域与会话边界]]。

> [!quote]- 英文原文
> These flows attach a per-request token to each outgoing HTTP request, but they do not give each user their own MCP protocol session. Autoconfigured MCP clients are application-scoped singletons, and a stateful transport keeps its `Mcp-Session-Id` for the lifetime of the client bean, so all users of that bean share one MCP session. Do not rely on the MCP session to isolate users, and make sure the MCP servers you call do not either.
>
> See [[MCP Client#客户端作用域与会话边界（Client Scope and Session Boundaries）|Client Scope and Session Boundaries]] for the full implications and for how to obtain per-user protocol isolation.

### 通用设置（Common Setup）

对于所有流程，请在 `application.properties` 中启用 Spring Security 的 OAuth2 客户端支持：

> [!quote]- 英文原文
> For all flows, activate Spring Security’s OAuth2 client support in your `application.properties`:

 ```properties
 # Ensure MCP clients are sync
 spring.ai.mcp.client.type=SYNC
 
 # For authorization_code or hybrid flow
 spring.security.oauth2.client.registration.authserver.client-id=<THE CLIENT ID>
 spring.security.oauth2.client.registration.authserver.client-secret=<THE CLIENT SECRET>
 spring.security.oauth2.client.registration.authserver.authorization-grant-type=authorization_code
 spring.security.oauth2.client.registration.authserver.provider=authserver
 
 # For client_credentials or hybrid flow
 spring.security.oauth2.client.registration.authserver-client-credentials.client-id=<THE CLIENT ID>
 spring.security.oauth2.client.registration.authserver-client-credentials.client-secret=<THE CLIENT SECRET>
 spring.security.oauth2.client.registration.authserver-client-credentials.authorization-grant-type=client_credentials
 spring.security.oauth2.client.registration.authserver-client-credentials.provider=authserver
 
 # Authorization server configuration
 spring.security.oauth2.client.provider.authserver.issuer-uri=<THE ISSUER URI OF YOUR AUTH SERVER>
 ```

然后，创建一个配置类来启用 OAuth2 客户端能力：

> [!quote]- 英文原文
> Then, create a configuration class activating OAuth2 client capabilities:

```java
@Configuration
@EnableWebSecurity
class SecurityConfiguration {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // in this example, the client app has no security on its endpoints
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                // turn on OAuth2 support
                .oauth2Client(Customizer.withDefaults())
                .build();
    }
}
```

### 基于 HttpClient 的客户端（HttpClient-Based Clients）

使用 `spring-ai-starter-mcp-client` 时，请配置一个 `McpSyncHttpClientRequestCustomizer` bean：

> [!quote]- 英文原文
> When using `spring-ai-starter-mcp-client`, configure a `McpSyncHttpClientRequestCustomizer` bean:

```java
@Configuration
class McpConfiguration {

    @Bean
    McpClientCustomizer<McpClient.SyncSpec> syncClientCustomizer() {
        return (name, syncSpec) ->
                syncSpec.transportContextProvider(
                        new AuthenticationMcpTransportContextProvider()
                );
    }

    @Bean
    McpSyncHttpClientRequestCustomizer requestCustomizer(
            OAuth2AuthorizedClientManager clientManager
    ) {
        // The clientRegistration name, "authserver",
        // must match the name in application.properties
        return new OAuth2AuthorizationCodeSyncHttpRequestCustomizer(
                clientManager,
                "authserver"
        );
    }
}
```

可用的自定义器：

- `OAuth2AuthorizationCodeSyncHttpRequestCustomizer` — 用于授权码流程

- `OAuth2ClientCredentialsSyncHttpRequestCustomizer` — 用于客户端凭证流程

- `OAuth2HybridSyncHttpRequestCustomizer` — 用于混合流程

> [!quote]- 英文原文
> Available customizers:
>
> - `OAuth2AuthorizationCodeSyncHttpRequestCustomizer` - For authorization code flow
>
> - `OAuth2ClientCredentialsSyncHttpRequestCustomizer` - For client credentials flow
>
> - `OAuth2HybridSyncHttpRequestCustomizer` - For hybrid flow

### 基于 WebClient 的客户端（WebClient-Based Clients）

使用 `spring-ai-starter-mcp-client-webflux` 时，请为 `WebClient.Builder` 配置 MCP 的 `ExchangeFilterFunction`：

> [!quote]- 英文原文
> When using `spring-ai-starter-mcp-client-webflux`, configure a `WebClient.Builder` with an MCP `ExchangeFilterFunction`:

```java
@Configuration
class McpConfiguration {

    @Bean
    McpClientCustomizer<McpClient.SyncSpec> syncClientCustomizer() {
        return (name, syncSpec) ->
                syncSpec.transportContextProvider(
                        new AuthenticationMcpTransportContextProvider()
                );
    }

    @Bean
    WebClient.Builder mcpWebClientBuilder(OAuth2AuthorizedClientManager clientManager) {
        // The clientRegistration name, "authserver", must match the name in application.properties
        return WebClient.builder().filter(
                new McpOAuth2AuthorizationCodeExchangeFilterFunction(
                        clientManager,
                        "authserver"
                )
        );
    }
}
```

可用的过滤器函数：

- `McpOAuth2AuthorizationCodeExchangeFilterFunction` — 用于授权码流程

- `McpOAuth2ClientCredentialsExchangeFilterFunction` — 用于客户端凭证流程

- `McpOAuth2HybridExchangeFilterFunction` — 用于混合流程

> [!quote]- 英文原文
> Available filter functions:
>
> - `McpOAuth2AuthorizationCodeExchangeFilterFunction` - For authorization code flow
>
> - `McpOAuth2ClientCredentialsExchangeFilterFunction` - For client credentials flow
>
> - `McpOAuth2HybridExchangeFilterFunction` - For hybrid flow

### 绕过 Spring AI 自动配置（Working Around Spring AI Autoconfiguration）

Spring AI 的自动配置会在启动时初始化 MCP 客户端，这可能会给基于用户的认证带来问题。为避免这种情况：

> [!quote]- 英文原文
> Spring AI’s autoconfiguration initializes MCP clients at startup, which can cause issues with user-based authentication. To avoid this:

#### 方案 1：延迟客户端初始化（Option 1: Defer Client Initialization）

设置 `spring.ai.mcp.client.initialized=false`，使自动配置的客户端在启动时不连接服务器。这样，客户端会在首次请求时使用该请求的凭证进行初始化。

> [!quote]- 英文原文
> Set `spring.ai.mcp.client.initialized=false`, so that the auto-configured clients do not connect to the servers at startup. A client then initializes on its first request, with the credentials of that request.

```properties
spring.ai.mcp.client.initialized=false
```

默认的 `ToolCallbackResolver` 不会在启动时列出 MCP 服务器的工具，因此无需将其替换为空实现。

> [!quote]- 英文原文
> The default `ToolCallbackResolver` does not list the tools of MCP servers at startup, so it does not need to be replaced with an empty one.

#### 方案 2：以编程方式配置客户端（Option 2: Programmatic Client Configuration）

以编程方式配置 MCP 客户端，而不是使用 Spring Boot 属性。对于基于 HttpClient 的客户端：

> [!quote]- 英文原文
> Configure MCP clients programmatically instead of using Spring Boot properties. For HttpClient-based clients:

```java
@Bean
McpSyncClient client(
        JsonMapper jsonMapper,
        McpSyncHttpClientRequestCustomizer requestCustomizer,
        McpClientCommonProperties commonProps
) {
    var transport = HttpClientStreamableHttpTransport.builder(mcpServerUrl)
            .clientBuilder(HttpClient.newBuilder())
            .jsonMapper(new JacksonMcpJsonMapper(jsonMapper))
            .httpRequestCustomizer(requestCustomizer)
            .build();

    var clientInfo = McpSchema.Implementation.builder("client-name", commonProps.getVersion()).build();

    return McpClient.sync(transport)
            .clientInfo(clientInfo)
            .requestTimeout(commonProps.getRequestTimeout())
            .transportContextProvider(new AuthenticationMcpTransportContextProvider())
            .build();
}
```

对于基于 WebClient 的客户端：

> [!quote]- 英文原文
> For WebClient-based clients:

```java
@Bean
McpSyncClient client(
        WebClient.Builder mcpWebClientBuilder,
        JsonMapper jsonMapper,
        McpClientCommonProperties commonProperties
) {
    var builder = mcpWebClientBuilder.baseUrl(mcpServerUrl);
    var transport = WebClientStreamableHttpTransport.builder(builder)
            .jsonMapper(new JacksonMcpJsonMapper(jsonMapper))
            .build();

    var clientInfo = McpSchema.Implementation.builder("clientName", commonProperties.getVersion()).build();

    return McpClient.sync(transport)
            .clientInfo(clientInfo)
            .requestTimeout(commonProperties.getRequestTimeout())
            .transportContextProvider(new AuthenticationMcpTransportContextProvider())
            .build();
}
```

然后，将该客户端添加到你的聊天客户端：

> [!quote]- 英文原文
> Then add the client to your chat client:

```java
var chatResponse = chatClient.prompt("Prompt the LLM to do the thing")
        .tools(new SyncMcpToolCallbackProvider(
                mcpClient1, mcpClient2, mcpClient3))
        .call()
        .content();
```

### 已知限制（Known Limitations）

> [!important] 重要
> - 不支持 Spring WebFlux 服务器。
>
> - Spring AI 自动配置会在应用启动时初始化 MCP 客户端，因此基于用户的认证需要采用变通方案。
>
> - 按请求获取的令牌不会创建按用户隔离的 MCP 协议会话，因为会话归属于共享的客户端 bean。需要按用户进行协议隔离的应用必须自行管理客户端生命周期。
>
> - 与服务器模块不同，客户端实现同时支持 `HttpClient` 和 `WebClient` 使用 SSE 传输。

> [!quote]- 英文原文
> - Spring WebFlux servers are not supported.
>
> - Spring AI autoconfiguration initializes MCP clients at app start, requiring workarounds for user-based authentication.
>
> - Per-request tokens do not create per-user MCP protocol sessions, because the session belongs to the shared client bean. Applications needing per-user protocol isolation must manage client lifecycles themselves.
>
> - Unlike the server module, the client implementation supports the SSE transport with both `HttpClient` and `WebClient`.

## MCP 授权服务器（MCP Authorization Server）

MCP 授权服务器模块增强了 [Spring Security 的 OAuth 2.0 授权服务器](https://docs.spring.io/spring-security/reference/7.0/servlet/oauth2/authorization-server/index.html)，并加入了与 [MCP 授权规范](https://modelcontextprotocol.io/specification/2025-06-18/basic/authorization)相关的功能，例如动态客户端注册和资源指示符。

> [!quote]- 英文原文
> The MCP Authorization Server module enhances [Spring Security’s OAuth 2.0 Authorization Server](https://docs.spring.io/spring-security/reference/7.0/servlet/oauth2/authorization-server/index.html) with features relevant to the [MCP authorization spec](https://modelcontextprotocol.io/specification/2025-06-18/basic/authorization), such as Dynamic Client Registration and Resource Indicators.

### 依赖项（Dependencies）

**Maven**

```xml
<dependency>
    <groupId>org.springaicommunity</groupId>
    <artifactId>mcp-authorization-server</artifactId>
</dependency>
```

**Gradle**

```groovy
implementation 'org.springaicommunity:mcp-authorization-server'
```

### 配置（Configuration）

在 `application.yml` 中配置授权服务器：

> [!quote]- 英文原文
> Configure the authorization server in your `application.yml`:

```yaml
spring:
  application:
    name: sample-authorization-server
  security:
    oauth2:
      authorizationserver:
        client:
          default-client:
            token:
              access-token-time-to-live: 1h
            registration:
              client-id: "default-client"
              client-secret: "{noop}default-secret"
              client-authentication-methods:
                - "client_secret_basic"
                - "none"
              authorization-grant-types:
                - "authorization_code"
                - "client_credentials"
              redirect-uris:
                - "http://127.0.0.1:8080/authorize/oauth2/code/authserver"
                - "http://localhost:8080/authorize/oauth2/code/authserver"
                # mcp-inspector
                - "http://localhost:6274/oauth/callback"
                # claude code
                - "https://claude.ai/api/mcp/auth_callback"
    user:
      # A single user, named "user"
      name: user
      password: password

server:
  servlet:
    session:
      cookie:
        # Override the default cookie name (JSESSIONID).
        # This allows running multiple Spring apps on localhost, and they'll each have their own cookie.
        # Otherwise, since the cookies do not take the port into account, they are confused.
        name: MCP_AUTHORIZATION_SERVER_SESSIONID
```

然后通过安全过滤器链启用授权服务器能力：

> [!quote]- 英文原文
> Then activate the authorization server capabilities with a security filter chain:

```java
@Bean
SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
            // all requests must be authenticated
            .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
            // enable authorization server customizations
            .with(McpAuthorizationServerConfigurer.mcpAuthorizationServer(), withDefaults())
            // enable form-based login, for user "user"/"password"
            .formLogin(withDefaults())
            .build();
}
```

### 已知限制（Known Limitations）

> [!important] 重要
> - 不支持 Spring WebFlux 服务器。
>
> - 每个客户端都支持所有 `resource` 标识符。

> [!quote]- 英文原文
> - Spring WebFlux servers are not supported.
>
> - Every client supports ALL `resource` identifiers.

## 示例与集成（Samples and Integrations）

该[示例目录](https://github.com/spring-ai-community/mcp-security/tree/main/samples)包含本项目所有模块的可运行示例，其中包括集成测试。

> [!quote]- 英文原文
> The [samples directory](https://github.com/spring-ai-community/mcp-security/tree/main/samples) contains working examples for all modules in this project, including integration tests.

配合 `mcp-server-security` 和支持的 `mcp-authorization-server`，你可以与以下客户端集成：

- Cursor

- Claude Desktop

- [MCP Inspector](https://modelcontextprotocol.io/docs/tools/inspector)

> [!quote]- 英文原文
> With `mcp-server-security` and a supporting `mcp-authorization-server`, you can integrate with:
>
> - Cursor
>
> - Claude Desktop
>
> - [MCP Inspector](https://modelcontextprotocol.io/docs/tools/inspector)

> [!note] 说明
> 使用 [MCP Inspector](https://modelcontextprotocol.io/docs/tools/inspector) 时，你可能需要禁用 CSRF 和 CORS 防护。

> [!quote]- 英文原文
> When using the [MCP Inspector](https://modelcontextprotocol.io/docs/tools/inspector), you may need to disable CSRF and CORS protection.

## 更多资源（Additional Resources）

- [MCP 授权规范](https://modelcontextprotocol.io/specification/2025-06-18/basic/authorization#communication-security)

- [MCP Security GitHub 仓库](https://github.com/spring-ai-community/mcp-security)

- [示例应用](https://github.com/spring-ai-community/mcp-security/tree/main/samples)

- [MCP 授权规范](https://modelcontextprotocol.io/specification/2025-06-18/basic/authorization)

- [Spring Security OAuth 2.0 资源服务器](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)

- [Spring Security OAuth 2.0 客户端](https://docs.spring.io/spring-security/reference/servlet/oauth2/client/index.html)

- [Spring Authorization Server](https://docs.spring.io/spring-security/reference/7.0/servlet/oauth2/authorization-server/index.html)

> [!quote]- 英文原文
> - [MCP Authorization Specification](https://modelcontextprotocol.io/specification/2025-06-18/basic/authorization#communication-security)
>
> - [MCP Security GitHub Repository](https://github.com/spring-ai-community/mcp-security)
>
> - [Sample Applications](https://github.com/spring-ai-community/mcp-security/tree/main/samples)
>
> - [MCP Authorization Specification](https://modelcontextprotocol.io/specification/2025-06-18/basic/authorization)
>
> - [Spring Security OAuth 2.0 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/index.html)
>
> - [Spring Security OAuth 2.0 Client](https://docs.spring.io/spring-security/reference/servlet/oauth2/client/index.html)
>
> - [Spring Authorization Server](https://docs.spring.io/spring-security/reference/7.0/servlet/oauth2/authorization-server/index.html)

**来源**：[MCP Security](https://docs.spring.io/spring-ai/reference/mcp/security.html) · Spring AI 2.1.1 · 译于 2026-12-20
