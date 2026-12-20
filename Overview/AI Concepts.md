---
title: AI 概念
source: https://docs.spring.io/spring-ai/reference/concepts.html
source_title: AI Concepts
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# AI 概念（AI Concepts）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本页介绍 Spring AI 所基于的核心理念。每一节先用通俗的语言描述一个概念，再指出 Spring AI 中实现该概念的部分。你不需要机器学习背景也能读懂。

> [!quote]- 英文原文
> This page explains the ideas that Spring AI is built on. Each section describes one concept in general terms, then names the part of Spring AI that implements it. You don’t need a background in machine learning to follow it.

## 模型（Models）

AI 模型是一个从大量数据中学习到模式的程序，并利用这些模式为新的输入生成输出。Spring AI 所使用的模型都是预训练好的：提供方已经完成了训练，你只需通过 API 使用它们，无需自己训练任何东西。

> [!quote]- 英文原文
> An AI model is a program that has learned patterns from a large amount of data, and uses them to produce an output for a new input. The models that Spring AI works with are pre-trained: a provider has already trained them, and you use them through an API, without training anything yourself.

不同模型在接收什么、返回什么上各有不同：

> [!quote]- 英文原文
> Models differ in what they take in and what they return:

![Spring AI 的模型类型及其输入与输出](<assets/AI Concepts 01.svg>)

*图 1 — Spring AI 的模型类型，以及各自的输入与输出（The model types of Spring AI, with their input and output）*

聊天模型也称为大语言模型（LLM），它们功能最全面，Spring AI 的大部分内容都围绕它们构建。其他类型的模型各司其职，完成各自任务时通常更快、成本也更低。

> [!quote]- 英文原文
> Chat models, also called large language models (LLMs), are the most versatile, and most of Spring AI is built around them. The other types do one job each, and are often faster and cheaper for that job.

**在 Spring AI 中**：每种模型类型都有一个可移植的 API，例如 `ChatModel` 或 `EmbeddingModel`，并且已针对众多提供方实现。请参阅[[Overview|模型 API]]和[[Model Providers|模型提供方]]。

> [!quote]- 英文原文
> **In Spring AI:** each model type has a portable API, such as `ChatModel` or `EmbeddingModel`, implemented for many providers. See [[Overview|Model APIs]] and [[Model Providers]].

## 消息与角色（Messages and Roles）

聊天模型接收的不是单个字符串，而是一个消息列表，每条消息都有一个角色：

- **系统**（system）消息告诉模型应当如何表现，例如使用哪种语气、遵循哪些规则。

- **用户**（User）消息承载用户提出的内容。

- **助手**（Assistant）消息承载模型先前的回答，使模型能够继续对话。

- **工具**（Tool）消息承载模型所请求的工具调用的结果。

> [!quote]- 英文原文
> A chat model does not receive a single string. It receives a list of messages, and each message has a role:
>
> - The **system** message tells the model how to behave, for example which tone to use or which rules to follow.
>
> - **User** messages hold what the user asks.
>
> - **Assistant** messages hold earlier answers of the model, so that it can continue a conversation.
>
> - **Tool** messages hold the results of tool calls that the model asked for.

一条消息承载的内容不限于文本。用户消息可以包含图像、音频或文档，供[[Multimodality|多模态]]模型处理。助手消息可以包含推理内容——有些模型会在作答前生成它——以及调用工具的请求。Spring AI 在每条消息中把这些内容保存为一个有序的部件列表。

> [!quote]- 英文原文
> A message can hold more than text. A user message can contain images, audio or documents for a [[Multimodality|multimodal]] model. An assistant message can contain reasoning, which some models produce before they answer, and requests to call tools. Spring AI keeps these as an ordered list of parts in each message.

**在 Spring AI 中**：`SystemMessage`、`UserMessage`、`AssistantMessage` 和 `ToolResponseMessage`，以及它们的[[Chat Models#消息部分（Message Parts）|消息部件]]。

> [!quote]- 英文原文
> **In Spring AI:** `SystemMessage`, `UserMessage`, `AssistantMessage` and `ToolResponseMessage`, and their [[Chat Models#消息部分（Message Parts）|message parts]].

## 提示词与提示词模板（Prompts and Prompt Templates）

提示词是一次请求中发送给模型的全部内容：消息以及选项，例如模型名称或温度。

> [!quote]- 英文原文
> The prompt is everything that is sent to the model in one request: the messages and the options, such as the model name or the temperature.

提示词的措辞对回答有很大影响。编写效果良好的提示词称为提示词工程，其技巧会随着模型改进而变化。一个广为人知的例子是：在问题中加入“Let’s think step by step”（让我们一步一步地思考），能让模型在推理任务上表现更好（[Kojima 等人，2022](https://arxiv.org/abs/2205.11916)）。

> [!quote]- 英文原文
> The wording of a prompt has a large effect on the answer. Writing prompts that work well is called prompt engineering, and the techniques change as models improve. A well-known example is that adding "Let’s think step by step" to a question made models better at reasoning tasks ([Kojima et al., 2022](https://arxiv.org/abs/2205.11916)).

大多数提示词都由固定部分和随每次请求变化的部分组成。提示词模板保存固定部分，并为其余部分预留占位符：

> [!quote]- 英文原文
> Most prompts have a fixed part and a part that changes with each request. A prompt template holds the fixed part, with placeholders for the rest:

```
Tell me a {adjective} joke about {topic}.
```

模板就像 Spring MVC 中的视图：一个键值映射会填充各个占位符，得到的文本就是发送给模型的内容。

> [!quote]- 英文原文
> A template is like a view in Spring MVC: a map of values fills the placeholders, and the result is the text that is sent to the model.

**在 Spring AI 中**：`PromptTemplate` 由 `TemplateRenderer` 渲染，后者默认基于 [StringTemplate](https://www.stringtemplate.org/)。请参阅[[Prompts and Templates|提示词与模板]]和[[Prompt Engineering Patterns|提示词工程模式]]。

> [!quote]- 英文原文
> **In Spring AI:** `PromptTemplate`, rendered by a `TemplateRenderer`, which is based on [StringTemplate](https://www.stringtemplate.org/) by default. See [[Prompts and Templates]] and [[Prompt Engineering Patterns]].

## Token 与上下文窗口（Tokens and the Context Window）

模型读取的不是单词，而是 token（词元）：单词的片段。在英文中，一个 token 平均约为四分之三个单词，因此 100 个单词大约对应 130 个 token。

> [!quote]- 英文原文
> Models do not read words, but tokens: pieces of words. In English, a token is about three quarters of a word on average, so 100 words are roughly 130 tokens.

![拆分为 token 的句子](<assets/AI Concepts 02.svg>)

*图 2 — 拆分为 token 的句子（A sentence split into tokens）*

Token 有两个重要的影响：

- **成本**。托管模型按 token 数量计费，输入和输出都计入。

- **上下文窗口**。模型在一次请求中只能接收有限数量的 token。具体上限取决于模型，从几千到一百万甚至更多不等。

> [!quote]- 英文原文
> Tokens matter for two reasons:
>
> - **Cost.** Hosted models charge by the number of tokens, for both the input and the output.
>
> - **The context window.** A model can only take a limited number of tokens in one request. The limit depends on the model, and ranges from a few thousand to a million tokens or more.

一段很长的对话、一份大型文档或大量工具都可能占满上下文窗口。此时应用必须选择要发送的内容：文档中的相关部分、对话中最近的部分，或任务所需的工具。

> [!quote]- 英文原文
> A long conversation, a large document or many tools can fill the context window. An application then has to choose what to send: the relevant parts of a document, the recent part of a conversation, or the tools that a task needs.

**在 Spring AI 中**：每次调用的 token 用量都记录在[[Response Metadata and Token Usage|响应元数据]]和[[Observability|指标]]中。[[Compaction|压缩]]可使对话保持在上下文窗口之内，[[Retrieval Augmented Generation|检索]]会选择文档中的相关部分，[[Tool Search|工具搜索]]则会选择相关的工具。

> [!quote]- 英文原文
> **In Spring AI:** the token usage of each call is in the [[Response Metadata and Token Usage|response metadata]] and in the [[Observability|metrics]]. [[Compaction]] keeps a conversation within the context window, [[Retrieval Augmented Generation|retrieval]] selects the relevant parts of your documents, and [[Tool Search|tool search]] selects the relevant tools.

## 流式传输（Streaming）

聊天模型逐个 token 地生成回答，较长的回答可能需要好几秒。应用不必等待完整回答，而可以对其进行流式传输：每当产生一小段内容就立即接收，并可以马上展示给用户。

> [!quote]- 英文原文
> A chat model produces its answer token by token, and a long answer can take many seconds. Instead of waiting for the whole answer, an application can stream it: it receives the answer in small pieces as they are produced, and can show them to the user at once.

**在 Spring AI 中**：`ChatClient` 在 `call()` 之外还提供了 `stream()` 方法，后者返回响应式的 `Flux`。聊天模型、文本转语音模型和转录模型都支持流式输出。请参阅[[Responses and Streaming|响应与流式传输]]。

> [!quote]- 英文原文
> **In Spring AI:** `ChatClient` has a `stream()` method next to `call()`, which returns a reactive `Flux`. Chat, text-to-speech and transcription models can stream. See [[Responses and Streaming]].

## 嵌入（Embeddings）

嵌入（embedding）是一组数字组成的列表，也就是一个向量，用来表示一段文本或一张图像的含义。它由嵌入模型计算得出。

> [!quote]- 英文原文
> An embedding is a list of numbers, a vector, that represents the meaning of a piece of text or an image. An embedding model computes it.

含义相近的文本会得到彼此接近的向量。通过度量两个向量之间的距离，应用就能判断两段文本的相似程度，即使它们使用了不同的词语。这是语义搜索、推荐以及检索增强生成的基础。

> [!quote]- 英文原文
> Texts with a similar meaning get vectors that are close to each other. By measuring the distance between two vectors, an application can find out how similar two texts are, even when they use different words. This is the basis of semantic search, of recommendations, and of retrieval augmented generation.

![文本、其嵌入向量及向量空间中的距离](<assets/AI Concepts 03.svg>)

*图 3 — 文本、其嵌入向量以及它们在向量空间中的距离（Texts, their embeddings, and their distance in the vector space）*

使用嵌入并不需要了解这些数字是如何计算出来的。只需知道向量越接近，含义就越相似，这就足够了。

> [!quote]- 英文原文
> You don’t need to know how the numbers are computed to use embeddings. It is enough to know that closeness of vectors means similarity of meaning.

**在 Spring AI 中**：[[Embedding Models|`EmbeddingModel`]] 负责计算嵌入，[[Vector Store API|`VectorStore`]] 负责存储嵌入，并找出与查询最接近的那些。

> [!quote]- 英文原文
> **In Spring AI:** the [[Embedding Models|`EmbeddingModel`]] computes embeddings, and a [[Vector Store API|`VectorStore`]] stores them and finds the ones closest to a query.

## 结构化输出（Structured Output）

聊天模型以文本作答。而应用通常需要的是数据：一个 Java 对象、一个列表或一个映射（map）。

> [!quote]- 英文原文
> A chat model answers with text. An application often needs data instead: a Java object, a list or a map.

从模型获取数据有两种方式：

- **格式指令**。应用在提示词中加入对期望格式的描述，例如一个 JSON schema，然后转换回答的文本。这种方式适用于任何模型，但模型仍可能以其他格式作答。

- **原生结构化输出**。许多提供方能够自行将回答约束为符合某个 JSON schema。

> [!quote]- 英文原文
> There are two ways to get data from a model:
>
> - **Format instructions.** The application adds a description of the expected format, such as a JSON schema, to the prompt, and converts the text of the answer. This works with any model, but the model can still answer in another format.
>
> - **Native structured output.** Many providers can constrain the answer to a JSON schema themselves.

无论哪种方式，应用都可以依据 schema 校验回答，并在回答无效时请模型进行更正。

> [!quote]- 英文原文
> In both cases, the application can validate the answer against the schema, and ask the model to correct an invalid answer.

![借助格式指令实现的结构化输出](<assets/AI Concepts 04.svg>)

*图 4 — 借助格式指令实现的结构化输出（Structured output with format instructions）*

**在 Spring AI 中**：`ChatClient` 通过 `.entity(…​)` 返回 Java 类型。请参阅[[Structured Output|结构化输出]]、[[Provider-Native Structured Output|提供方原生结构化输出]]和 [[Schema Validation and Self-Correction|Schema 校验与自我纠正]]。

> [!quote]- 英文原文
> **In Spring AI:** `ChatClient` returns Java types with `.entity(…​)`. See [[Structured Output]], [[Provider-Native Structured Output]] and [[Schema Validation and Self-Correction]].

## 将你的数据和 API 带给模型（Bringing Your Data and APIs to the Model）

模型只知道训练数据中的内容。它的知识止于某个截止日期，也从未见过非公开的数据，例如贵公司的文档和数据库。它也无法自行采取行动：既不能查询信息，也不能更改任何东西。

> [!quote]- 英文原文
> A model only knows what was in its training data. Its knowledge ends at a cutoff date, and it has never seen data that is not public, such as the documents and databases of your company. It also cannot act on its own: it cannot look something up or change anything.

有三种方式可以改变这一状况：

- **微调**（fine-tuning）会在你的数据上进一步训练模型。它需要机器学习专业知识和大量算力，而且许多模型并不提供这一能力。

- **向提示词添加上下文**会把一次请求所需的信息和请求一起交给模型。这是最常见的做法，检索增强生成是其核心技术。

- **工具调用**让模型可以请求你的应用运行代码、获取信息或采取行动。

> [!quote]- 英文原文
> There are three ways to change this:
>
> - **Fine-tuning** trains the model further on your data. It needs machine learning expertise and a lot of computing power, and many models do not offer it.
>
> - **Adding context to the prompt** gives the model the information that a request needs, together with the request. This is the most common approach, and retrieval augmented generation is its main technique.
>
> - **Tool calling** lets the model ask your application to run code, to fetch information or to take an action.

### 检索增强生成（Retrieval Augmented Generation）

检索增强生成（RAG）会把你的文档中与问题相关的部分加入提示词。它包括两个阶段：

1. **摄取**（Ingestion），预先完成。读取文档，将其切分为数据块（chunk），计算每个数据块的嵌入，再把数据块存入向量存储。数据块应把相关内容保持在一起，例如完整的一段或完整的一张表，并且相对于上下文窗口要足够小。

2. **检索**（Retrieval），针对每个问题执行。找出嵌入与问题最接近的数据块，把它们加入提示词，让模型基于这些内容作答。

> [!quote]- 英文原文
> Retrieval augmented generation (RAG) adds the parts of your documents that are relevant to a question to the prompt. It has two phases:
>
> 1. **Ingestion**, done ahead of time. Read the documents, split them into chunks, compute the embedding of each chunk, and store the chunks in a vector store. A chunk should keep related content together, such as a whole paragraph or a whole table, and be small compared with the context window.
>
> 2. **Retrieval**, done for each question. Find the chunks whose embeddings are closest to the question, add them to the prompt, and let the model answer from them.

![检索增强生成：摄取与检索](<assets/AI Concepts 05.svg>)

*图 5 — 检索增强生成：摄取与检索（Retrieval augmented generation: ingestion and retrieval）*

**在 Spring AI 中**：[[ETL Pipeline|ETL 管道]]负责摄取，`QuestionAnswerAdvisor` 和 `RetrievalAugmentationAdvisor` 负责检索。请参阅[[Retrieval Augmented Generation|检索增强生成]]以及[[Chat with Your Documents|与你的文档对话]]教程。

> [!quote]- 英文原文
> **In Spring AI:** the [[ETL Pipeline|ETL pipeline]] does the ingestion, and the `QuestionAnswerAdvisor` and `RetrievalAugmentationAdvisor` do the retrieval. See [[Retrieval Augmented Generation]] and the [[Chat with Your Documents]] tutorial.

### 工具调用（Tool Calling）

工具调用让模型可以使用你的代码。应用向模型描述它的工具：每个工具的名称、描述以及参数 schema。当模型需要某个工具时，它不会直接回答，而是请求调用该工具，并给出自己选择的参数。应用运行工具并把结果送回，模型则继续这一过程，直到能够给出最终回答。

> [!quote]- 英文原文
> Tool calling lets a model use your code. The application describes its tools to the model: a name, a description and the schema of the parameters of each tool. When the model needs a tool, it does not answer, but asks for the tool to be called, with the arguments it chose. The application runs the tool and sends the result back, and the model continues, until it can give a final answer.

![工具调用循环](<assets/AI Concepts 06.svg>)

*图 6 — 工具调用循环（The tool calling loop）*

模型本身从不运行代码。它只负责提出请求，由你的应用决定运行什么。

> [!quote]- 英文原文
> The model never runs code itself. It only asks, and your application decides what runs.

**在 Spring AI 中**：工具就是用 `@Tool` 注解的方法，通过 `.tools(…​)` 传给 `ChatClient`。`ToolCallingAdvisor` 会为你运行调用循环。请参阅[[Tool Calling|工具调用]]以及[[Give the Model Tools|为模型提供工具]]教程。

> [!quote]- 英文原文
> **In Spring AI:** a tool is a method annotated with `@Tool`, passed to `ChatClient` with `.tools(…​)`. The `ToolCallingAdvisor` runs the loop of calls for you. See [[Tool Calling]] and the [[Give the Model Tools]] tutorial.

### 模型上下文协议（The Model Context Protocol）

Model Context Protocol（MCP，模型上下文协议）是一项开放标准，用于向 AI 应用提供工具、资源和提示词。提供这些能力的程序称为 MCP 服务器，AI 应用则通过 MCP 客户端使用它们。借助 MCP，一个工具只需编写一次，任何支持该协议的应用都可以使用它。

> [!quote]- 英文原文
> The Model Context Protocol (MCP) is an open standard for offering tools, resources and prompts to AI applications. A program that offers them is an MCP server, and an AI application uses them through an MCP client. With MCP, a tool is written once and can be used by any application that speaks the protocol.

**在 Spring AI 中**：MCP 客户端会把 MCP 服务器的工具作为 Spring AI 工具提供出来，MCP 服务器则会公开你自己的工具、资源和提示词。请参阅[[Model Context Protocol|模型上下文协议]]，以及其中展示 Spring AI 应用中客户端与服务器的[[Model Context Protocol#^mcp-architecture|示意图]]。

> [!quote]- 英文原文
> **In Spring AI:** MCP clients make the tools of MCP servers available as Spring AI tools, and MCP servers expose your own tools, resources and prompts. See [[Model Context Protocol]], and [[Model Context Protocol#^mcp-architecture|its diagram]] of clients and servers in a Spring AI application.

## Advisor（Advisors）

许多应用在模型调用前后都需要执行相同的步骤：添加对话历史、添加检索到的文档、运行工具、记录请求日志或检查回答。advisor 是一种在模型调用前后运行的组件，可以修改请求和响应。多个 advisor 会像 servlet 过滤器那样串联起来，使每个 advisor 只负责一项关注点。

> [!quote]- 英文原文
> Many applications need the same steps around a model call: add the conversation history, add retrieved documents, run tools, log the request, or check the answer. An advisor is a component that runs before and after a model call, and can change the request and the response. Advisors are chained, much like servlet filters, so that each one adds a single concern.

**在 Spring AI 中**：记忆、RAG、工具调用和护栏都以 advisor 的形式实现，你也可以编写自己的 advisor。请参阅 [[Advisors]]。

> [!quote]- 英文原文
> **In Spring AI:** memory, RAG, tool calling and guardrails are all implemented as advisors, and you can write your own. See [[Advisors]].

## 记忆与会话（Memory and Sessions）

模型是无状态的：它不会记住先前的请求。为了维持对话，应用会保存已经说过的内容，并在每次新请求时把其中的相关部分一并发送。

> [!quote]- 英文原文
> A model is stateless: it does not remember earlier requests. To hold a conversation, the application stores what was said, and sends the relevant part of it with every new request.

一个会话承载一段对话，以其中发生的消息和事件日志的形式存在。当对话变得过长、超出上下文窗口时，应用会对其进行压缩，例如只保留最近的若干轮次，或对较早的轮次进行摘要。

> [!quote]- 英文原文
> A session holds one conversation, as a log of the messages and events that happened in it. When the conversation grows too long for the context window, the application compacts it, for example by keeping only the recent turns or by summarizing older ones.

**在 Spring AI 中**：[[Session API|会话记忆]]会存储对话、对其进行压缩，并允许模型搜索对话内容。请参阅[[Memory|记忆]]以及[[A Conversational App with Sessions|带会话的对话式应用]]教程。

> [!quote]- 英文原文
> **In Spring AI:** [[Session API|session memory]] stores conversations, compacts them, and lets the model search them. See [[Memory]] and the [[A Conversational App with Sessions]] tutorial.

## 智能体（Agents）

智能体（agent）是一种由模型决定下一步做什么的应用。它调用工具、读取结果并决定下一步，在一个直到任务完成才结束的循环中不断推进。由于模型会采取行动，智能体常常会请人对重要的行动进行审批。围绕模型、让这一切得以运转的所有机制——从循环、工具到记忆和检查——构成了该智能体的*编排框架*（harness）：Agent = Model + Harness。

> [!quote]- 英文原文
> An agent is an application in which the model decides what to do next. It calls a tool, reads the result, and decides on the next step, in a loop that ends when the task is done. Because the model takes actions, an agent often asks a person to approve the ones that matter. Everything around the model that makes this work, from the loop and the tools to memory and checks, is the agent’s *harness*: Agent = Model + Harness.

工作流则采用相反的方式：由应用决定步骤，并在固定的位置调用模型。许多应用会把两者结合起来。

> [!quote]- 英文原文
> A workflow is the opposite approach: the application decides the steps, and calls the model at fixed points. Many applications combine the two.

**在 Spring AI 中**：智能体由本页介绍的各个构建块组合而成。对于基于 `ChatClient` 构建的智能体，其编排框架的主干是该客户端的 advisor 链。使用孵化中的 [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]] API 时，`ModelGraphAgent` 会把编排框架构建为类型安全的图，而 `GraphAgent` 则在一个工作流中编排各个智能体。请参阅 [[Agents#智能体的承载层（The Agent Harness）|Agent 编排框架]]、[[Agent as a Graph|图形式的 Agent]]、[[Workflow Pattern Examples|工作流模式示例]]和[[Tool Call Confirmation|工具调用确认]]。

> [!quote]- 英文原文
> **In Spring AI:** agents are built from the blocks on this page. For an agent built on a `ChatClient`, the backbone of its harness is the client’s advisor chain. With the incubating [[Agent＜I, O＞ (Incubating)|`Agent<I, O>`]] API, a `ModelGraphAgent` builds the harness as a type-safe graph, and a `GraphAgent` orchestrates agents in a workflow. See [[Agents#智能体的承载层（The Agent Harness）|The Agent Harness]], [[Agent as a Graph]], [[Workflow Pattern Examples]] and [[Tool Call Confirmation]].

## 评估与防护输出（Evaluating and Guarding Output）

模型的回答不是确定性的，而且可能出错。有两种做法会有所帮助：

- **评估**（Evaluation）检查回答的质量，通常在测试中进行。一种常见技巧是让另一个模型判断某个回答是否与问题相关，或者是否有检索到的文档作为依据。

- **护栏**（Guardrails）在应用运行期间检查输入和输出，并拦截不应通过的内容，例如提示词注入或有害内容。审核模型或决策模型可以比聊天模型更快、更便宜地完成这项检查。

> [!quote]- 英文原文
> A model’s answers are not deterministic, and they can be wrong. Two practices help:
>
> - **Evaluation** checks the quality of answers, usually in tests. A common technique is to ask another model whether an answer is relevant to the question, or supported by the retrieved documents.
>
> - **Guardrails** check input and output while the application runs, and stop what should not pass, such as a prompt injection or harmful content. A moderation or decision model can do this check faster and more cheaply than a chat model.

**在 Spring AI 中**：`Evaluator` API 提供了 `RelevancyEvaluator` 和 `FactCheckingEvaluator`，请参阅[[Evaluation and Testing|评估与测试]]。有关护栏的内容，请参阅[[Guardrails|护栏]]。

> [!quote]- 英文原文
> **In Spring AI:** the `Evaluator` API, with the `RelevancyEvaluator` and the `FactCheckingEvaluator`, see [[Evaluation and Testing]]. For guardrails, see [[Guardrails]].

## 可观测性（Observability）

AI 应用比大多数应用更难理解：回答各不相同，调用速度慢且需要花费金钱，而一个智能体可能执行很多步骤。可观测性让这些过程变得可见：它提供每次调用的耗时和 token 用量等指标，还提供追踪数据，用来跟踪一次请求如何流经模型、advisor、工具和向量存储。

> [!quote]- 英文原文
> An AI application is harder to understand than most applications: answers vary, calls are slow and cost money, and an agent can take many steps. Observability makes this visible, with metrics such as the duration and the token usage of each call, and traces that follow a request through the model, the advisors, the tools and the vector store.

**在 Spring AI 中**：通过 Micrometer 提供面向 `ChatClient`、advisor、模型、工具和向量存储的指标与追踪。请参阅[[Observability|可观测性]]。

> [!quote]- 英文原文
> **In Spring AI:** metrics and traces through Micrometer, for `ChatClient`, the advisors, the models, the tools and the vector stores. See [[Observability]].

**来源**：[AI Concepts](https://docs.spring.io/spring-ai/reference/concepts.html) · Spring AI 2.1.1 · 译于 2026-12-20
