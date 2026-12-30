---
title: jitLLM 社区集成
source: https://docs.spring.io/spring-ai/reference/integrations/models/jitllm/index.html
source_title: jitLLM
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# jitLLM 社区集成（jitLLM）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!note] 社区维护
> jitLLM Spring AI 集成由社区维护，不属于 Spring AI 项目，并按照其自身的时间表发布。其[文档](https://github.com/beehive-lab/jitllm/tree/main/spring-ai)是权威依据，问题和议题请提交至其[问题跟踪器](https://github.com/beehive-lab/jitllm/issues)。与所有社区项目一样，它不受 Spring AI 的支持与安全政策保障：参见[[Community-Maintained#支持与安全（Support and Security）|支持与安全]]。

> [!quote]- 英文原文
> Community-maintained
>
> The jitLLM Spring AI integration is maintained by the community, outside the Spring AI project, and is released on its own schedule. Its [documentation](https://github.com/beehive-lab/jitllm/tree/main/spring-ai) is the source of truth, and questions and issues go to its [issue tracker](https://github.com/beehive-lab/jitllm/issues). Like all community projects, it is not covered by the Spring AI support and security policies: see [[Community-Maintained#支持与安全（Support and Security）|Support and Security]].

[jitLLM](https://github.com/beehive-lab/jitllm) 在应用程序的 JVM 内运行 GGUF 模型，无需单独的推理服务器。模型可在 CPU 上运行，也可通过 [TornadoVM](https://github.com/beehive-lab/TornadoVM) 在 GPU 上运行：NVIDIA（CUDA）、Intel 和 AMD（OpenCL）以及 Apple Silicon（Metal）均可使用同一个 jar。

> [!quote]- 英文原文
> [jitLLM](https://github.com/beehive-lab/jitllm) runs GGUF models inside your application’s JVM, without a separate inference server. Models run on the CPU, or on a GPU through [TornadoVM](https://github.com/beehive-lab/TornadoVM): NVIDIA (CUDA), Intel and AMD (OpenCL) and Apple Silicon (Metal), from the same jar.

该集成由 jitLLM 项目维护并随 jitLLM 一起发布，其构件以 `io.github.beehive-lab` 组名发布到 Maven Central。

> [!quote]- 英文原文
> The integration is maintained by the jitLLM project and released with jitLLM, and its artifacts are published to Maven Central under the `io.github.beehive-lab` group.

| 模型类型 | 涵盖内容 |
| --- | --- |
| [[jitLLM (Community) Chat]] | 在 CPU 或 GPU 上进行聊天和流式输出、工具调用、推理（思考）控制、从 Hugging Face 下载模型，以及设备内存预检。 |

> [!quote]- 英文原文
> | Model type | What it covers |
> | --- | --- |
> | [[jitLLM (Community) Chat]] | Chat and streaming on the CPU or a GPU, tool calling, reasoning (thinking) control, model download from Hugging Face, and a device memory preflight. |

**来源**：[jitLLM](https://docs.spring.io/spring-ai/reference/integrations/models/jitllm/index.html) · Spring AI 2.1.1 · 译于 2026-12-20
