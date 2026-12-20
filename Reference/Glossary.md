---
title: 术语表
source: https://docs.spring.io/spring-ai/reference/reference/glossary.html
source_title: Glossary
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 术语表（Glossary）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

- **Advisor**：围绕模型调用的拦截器，可以修改请求和响应。Advisor 实现记忆、检索和工具调用等反复出现的模式。请参阅 [[Advisors|Advisor]]。

- **Agent（智能体）**：一种由模型决定下一步做什么的应用，通常是在循环中调用工具，直到任务完成。请参阅[[Agents|智能体]]。

- **Agent harness（智能体承载层）**：智能体中除模型之外的一切：循环、工具、上下文与记忆管理，以及围绕每次调用的各项检查，正如 Agent = Model + Harness 所示。对于基于 `ChatClient` 构建的智能体，其骨干是客户端的 advisor 链；对于 [[Agent as a Graph#模型图 Agent（ModelGraphAgent）|`ModelGraphAgent`]]，其骨干则是一张图。请参阅[[Agents#智能体的承载层（The Agent Harness）|智能体的承载层]]。

- **ChatClient**：用于向聊天模型发送提示词并读取响应的流畅 API。请参阅 [[ChatClient]]。

- **Chat model（聊天模型）**：接收消息列表并生成响应的模型。请参阅[[Chat Models|聊天模型]]。

- **Compaction（压缩）**：缩减较长的对话，使其能够容纳在上下文窗口内，例如通过总结较早的消息来实现。请参阅[[Compaction|压缩]]。

- **Context window（上下文窗口）**：模型在一次请求中能够处理的最大 token 数，包括输入和生成的输出。

- **Document（文档）**：带有元数据的一段内容，是在向量存储中存储和检索的单位。请参阅 [[ETL Pipeline|ETL 管道]]。

- **Embedding（嵌入）**：表示一段内容含义的数字向量，因此相似的内容会得到相似的向量。请参阅[[Embedding Models|嵌入模型]]。

- **ETL pipeline（ETL 管道）**：读取文档、对其进行转换并将其写入向量存储的过程。请参阅 [[ETL Pipeline|ETL 管道]]。

- **Evaluator（评估器）**：对模型响应进行打分的组件，例如评估相关性或事实准确性。请参阅[[Evaluators|评估器]]。

- **Guardrail（护栏）**：在内容到达模型或用户之前对其进行的检查。请参阅[[Guardrails|护栏]]。

- **Metadata filter（元数据过滤器）**：一种可移植的表达式，用于将相似度搜索限制为其元数据匹配的文档。请参阅[[Metadata Filters|元数据过滤器]]。

- **Model Context Protocol（MCP，模型上下文协议）**：一种开放协议，让 AI 应用能够以标准方式连接外部工具、资源和提示词。请参阅 [[Model Context Protocol]]。

- **Multimodality（多模态）**：模型处理不止一种输入（例如文本、图像、音频和视频）的能力。请参阅[[Multimodality|多模态]]。

- **Prompt（提示词）**：发送给模型的输入，由一条或多条消息组成，消息带有 system、user 和 assistant 等角色。请参阅[[Prompts and Templates|提示词与模板]]。

- **Prompt template（提示词模板）**：带有占位符的提示词，这些占位符在运行时填入。请参阅[[Prompts and Templates|提示词与模板]]。

- **Retrieval augmented generation（RAG，检索增强生成）**：一种从你自己的数据中检索相关内容并将其加入提示词的技术，使模型能够据此作答。请参阅[[Retrieval Augmented Generation|检索增强生成]]。

- **Session（会话）**：一次对话的存储记录，以仅追加的事件日志形式保存。请参阅 [[Session API]]。

- **Structured output（结构化输出）**：映射到 Java 类型、而不是以自由文本返回的模型输出。请参阅[[Structured Output|结构化输出]]。

- **Token**：模型读写文本的单位。提供方以 token 衡量限额和成本。请参阅 [[AI Concepts|AI 概念]]。

- **Tool calling（工具调用）**：模型请求应用运行某个函数并返回结果的一种机制。请参阅[[Tool Calling|工具调用]]。

- **Vector store（向量存储）**：一种存储嵌入并找出与查询最相似条目的数据库。请参阅[[Vector Store API|向量存储 API]]。

> [!quote]- 英文原文
> - **Advisor**: An interceptor around a model call that can change the request and the response. Advisors implement recurring patterns such as memory, retrieval and tool calling. See [[Advisors]].
>
> - **Agent**: An application in which the model decides what to do next, usually by calling tools in a loop until a task is done. See [[Agents]].
>
> - **Agent harness**: Everything in an agent that isn’t the model: the loop, the tools, context and memory management, and the checks around each call, as in Agent = Model + Harness. For an agent built on a `ChatClient`, its backbone is the client’s advisor chain, and for a [[Agent as a Graph#模型图 Agent（ModelGraphAgent）|`ModelGraphAgent`]], it is a graph. See [[Agents#智能体的承载层（The Agent Harness）|The Agent Harness]].
>
> - **ChatClient**: The fluent API for sending a prompt to a chat model and reading the response. See [[ChatClient]].
>
> - **Chat model**: A model that takes a list of messages and generates a response. See [[Chat Models]].
>
> - **Compaction**: Reducing a long conversation so that it fits in the context window, for example by summarizing older messages. See [[Compaction]].
>
> - **Context window**: The maximum number of tokens a model can process in one request, including both the input and the generated output.
>
> - **Document**: A piece of content with metadata, the unit that is stored in and retrieved from a vector store. See [[ETL Pipeline]].
>
> - **Embedding**: A vector of numbers that represents the meaning of a piece of content, so that similar content has similar vectors. See [[Embedding Models]].
>
> - **ETL pipeline**: The process of reading documents, transforming them and writing them to a vector store. See [[ETL Pipeline]].
>
> - **Evaluator**: A component that scores a model response, for example for relevancy or factual accuracy. See [[Evaluators]].
>
> - **Guardrail**: A check on content before it reaches the model or the user. See [[Guardrails]].
>
> - **Metadata filter**: A portable expression that restricts a similarity search to documents whose metadata matches. See [[Metadata Filters]].
>
> - **Model Context Protocol (MCP)**: An open protocol that lets AI applications connect to external tools, resources and prompts in a standard way. See [[Model Context Protocol]].
>
> - **Multimodality**: The ability of a model to process more than one kind of input, such as text, images, audio and video. See [[Multimodality]].
>
> - **Prompt**: The input sent to a model, made of one or more messages with roles such as system, user and assistant. See [[Prompts and Templates]].
>
> - **Prompt template**: A prompt with placeholders that are filled in at runtime. See [[Prompts and Templates]].
>
> - **Retrieval augmented generation (RAG)**: A technique that retrieves relevant content from your own data and adds it to the prompt, so the model can answer from it. See [[Retrieval Augmented Generation]].
>
> - **Session**: The stored record of one conversation, kept as an append-only log of events. See [[Session API]].
>
> - **Structured output**: Model output that is mapped to a Java type instead of being returned as free text. See [[Structured Output]].
>
> - **Token**: The unit in which a model reads and writes text. Providers measure limits and cost in tokens. See [[AI Concepts]].
>
> - **Tool calling**: A mechanism by which the model asks the application to run a function and return the result. See [[Tool Calling]].
>
> - **Vector store**: A database that stores embeddings and finds the entries most similar to a query. See [[Vector Store API]].

**来源**：[Glossary](https://docs.spring.io/spring-ai/reference/reference/glossary.html) · Spring AI 2.1.1 · 译于 2026-12-20
