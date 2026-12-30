---
title: Docker Model Runner 聊天
source: https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/docker-model-runner.html
source_title: Docker Model Runner Chat
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Docker Model Runner 聊天（Docker Model Runner Chat）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

[Docker Model Runner](https://docs.docker.com/ai/model-runner/) 在你自己的机器上运行来自 [Docker Hub](https://hub.docker.com/u/ai) 的模型，并通过 OpenAI 兼容 API 提供这些模型。Spring AI 通过 [[OpenAI Chat|OpenAI 聊天模型]] 使用它：将 OpenAI 模块指向 Model Runner 并选择一个模型即可。

> [!quote]- 英文原文
> [Docker Model Runner](https://docs.docker.com/ai/model-runner/) runs models from [Docker Hub](https://hub.docker.com/u/ai) on your own machine, and offers them through an OpenAI-compatible API.
> Spring AI uses it through the [[OpenAI Chat|OpenAI chat model]]: you point the OpenAI module at the Model Runner and choose a model.

## 配置（Configuration）

在 Docker Desktop 中启用 Model Runner，并在端口 12434 上开放 TCP 访问：

> [!quote]- 英文原文
> Enable Model Runner in Docker Desktop with TCP access on port 12434:

```shell
docker desktop enable model-runner --tcp 12434
```

添加 OpenAI starter：

> [!quote]- 英文原文
> Add the OpenAI starter:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

然后设置 base URL 和模型。Model Runner 不检查 API key，但 OpenAI 模块需要提供一个，因此可将其设置为任意值：

> [!quote]- 英文原文
> Then set the base URL and a model.
> The Model Runner does not check the API key, but the OpenAI module needs one, so set any value:

```properties
spring.ai.openai.base-url=http://localhost:12434/engines/v1
spring.ai.openai.api-key=unused
spring.ai.openai.chat.model=ai/gemma3
```

OpenAI 模块会将 base URL 原样传给 OpenAI SDK，因此它必须包含 `/v1` 路径。

> [!quote]- 英文原文
> The OpenAI module passes the base URL to the OpenAI SDK as it is, so it must include the `/v1` path.

其他所有属性和选项都沿用 OpenAI 聊天模型，请参阅 [[OpenAI Chat|OpenAI 聊天]]。

> [!quote]- 英文原文
> All other properties and options are those of the OpenAI chat model, see [[OpenAI Chat|OpenAI Chat]].

## 使用 Testcontainers（Using Testcontainers）

在测试中，Testcontainers 的 `DockerModelRunnerContainer` 可用于访问 Docker 主机的 Model Runner。它的 `getOpenAIEndpoint()` 返回的 URL 只到 `/engines`，因此需要再加上 `/v1`：

> [!quote]- 英文原文
> In tests, the `DockerModelRunnerContainer` of Testcontainers gives access to the Model Runner of the Docker host.
> Its `getOpenAIEndpoint()` returns the URL up to `/engines`, so add `/v1`:

```java
@Container
static DockerModelRunnerContainer dmr = new DockerModelRunnerContainer("alpine/socat:1.7.4.3-r0");

@Bean
OpenAiChatModel chatModel() {
	return OpenAiChatModel.builder()
		.options(OpenAiChatOptions.builder()
			.baseUrl(dmr.getOpenAIEndpoint() + "/v1")
			.apiKey("unused")
			.model("ai/gemma3")
			.build())
		.build();
}
```

## 与 OpenAI 的差异（Differences from OpenAI）

当所选模型支持时，工具调用可以正常工作。其他 OpenAI 功能是否可用取决于模型。

> [!quote]- 英文原文
> Tool calling works when the selected model supports it.
> Which other OpenAI features work depends on the model.

## 示例（Example）

[DockerModelRunnerWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/DockerModelRunnerWithOpenAiChatModelIT.java) 测试展示了使用 Docker Model Runner 进行聊天、流式输出和工具调用的用法。

> [!quote]- 英文原文
> The [DockerModelRunnerWithOpenAiChatModelIT](https://github.com/spring-projects/spring-ai/blob/main/models/spring-ai-openai/src/test/java/org/springframework/ai/openai/chat/proxy/DockerModelRunnerWithOpenAiChatModelIT.java) test shows chat, streaming and tool calling with the Docker Model Runner.

**来源**：[Docker Model Runner Chat](https://docs.spring.io/spring-ai/reference/integrations/models/openai-compatible/docker-model-runner.html) · Spring AI 2.1.1 · 译于 2026-12-20
