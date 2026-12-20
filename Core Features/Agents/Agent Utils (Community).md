---
title: Spring AI Agent Utils（社区）
source: https://docs.spring.io/spring-ai/reference/agents/agent-utils.html
source_title: Spring AI Agent Utils
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Spring AI Agent Utils（社区）（Spring AI Agent Utils）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

> [!note] 说明：社区维护
> Spring AI Agent Utils 由社区在 Spring AI 项目之外维护，并按自己的时间表发布。其[文档](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/)是权威依据，问题和疑问请提交到其[问题跟踪器](https://github.com/spring-ai-community/spring-ai-agent-utils/issues)。与所有社区项目一样，它不在 Spring AI 的支持和安全策略覆盖范围内：请参见[[Community-Maintained#支持与安全（Support and Security）|支持与安全]]。

> [!quote]- 英文原文
> **Community-maintained**
>
> Spring AI Agent Utils is maintained by the community, outside the Spring AI project, and is released on its own schedule. Its [documentation](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/) is the source of truth, and questions and issues go to its [issue tracker](https://github.com/spring-ai-community/spring-ai-agent-utils/issues). Like all community projects, it is not covered by the Spring AI support and security policies: see [[Community-Maintained#支持与安全（Support and Security）|Support and Security]].

[Spring AI Agent Utils](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/) 是一个现成工具和 advisor 的库，用于通过 Spring AI 构建智能体。它把 Claude Code 等编码智能体的能力带入 Java 应用：

- 文件、代码搜索、shell 和 Web 工具，以及让模型规划并跟踪自身工作的任务列表。

- [[Agent Utils (Community)#Agent Skills 智能体技能（Agent Skills）|Agent Skills]]：模型仅在任务需要时才加载的指令、脚本和参考文件。

- [[Agent Utils (Community)#向用户提问（Questions to the User）|向用户提问]]：模型在工作时向用户提出的问题。

- [[Agent Utils (Community)#长期记忆（Long-Term Memory）|长期记忆]]：跨对话保留事实，并在后台对它们进行整合。

- 沙盒执行，以及对[[Agent Utils (Community)#停止并观察循环（Stopping and Observing the Loop）|循环的控制]]：停止正在运行的智能体，并观察每一次工具调用。

> [!quote]- 英文原文
> [Spring AI Agent Utils](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/) is a library of ready-made tools and advisors for building agents with Spring AI. It brings the capabilities of coding agents such as Claude Code to Java applications:
>
> - File, code search, shell and web tools, and task lists that let the model plan and track its work.
>
> - [[Agent Utils (Community)#Agent Skills 智能体技能（Agent Skills）|Agent Skills]]: instructions, scripts and reference files that the model loads only when a task needs them.
>
> - [[Agent Utils (Community)#向用户提问（Questions to the User）|Questions to the user]], which the model asks while it works.
>
> - [[Agent Utils (Community)#长期记忆（Long-Term Memory）|Long-term memory]] that keeps facts across conversations and consolidates them in the background.
>
> - Sandboxed execution, and [[Agent Utils (Community)#停止并观察循环（Stopping and Observing the Loop）|control of the loop]]: stop a running agent and observe every tool call.

[[Agent Utils (Community)#最小可用的编码智能体（A Minimal Coding Agent）|最小可用的编码智能体]]用几行代码把它们组合在一起。

> [!quote]- 英文原文
> [[Agent Utils (Community)#最小可用的编码智能体（A Minimal Coding Agent）|A Minimal Coding Agent]] puts them together in a few lines.

Spring AI 提供了智能体的构建模块，如 [[Agents]] 所述。Agent Utils 构建在这些模块之上：它的工具就是普通的 Spring AI 工具，它的 advisor 就是普通的 `ChatClient` advisor。Agent Utils 使用 `ChatClient` 构建并测试。

> [!quote]- 英文原文
> Spring AI provides the building blocks of an agent, as described in [[Agents]]. Agent Utils builds on them: its tools are ordinary Spring AI tools, and its advisors are ordinary `ChatClient` advisors. Agent Utils is built and tested with the `ChatClient`.

## 添加依赖（Add the Dependency）

先导入物料清单（BOM），然后添加你需要的模块。将 `spring-ai-agent-utils.version` 设置为支持你的 Spring AI 版本的 Agent Utils 发行版，具体请看其[文档](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/)：

> [!quote]- 英文原文
> Import the bill of materials, then add the modules that you need. Set `spring-ai-agent-utils.version` to the Agent Utils release that supports your Spring AI version, as listed in its [documentation](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/):

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springaicommunity</groupId>
            <artifactId>spring-ai-agent-utils-bom</artifactId>
            <version>${spring-ai-agent-utils.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>org.springaicommunity</groupId>
        <artifactId>spring-ai-agent-utils</artifactId>
    </dependency>
</dependencies>
```

| 模块 | 内容 |
| --- | --- |
| `spring-ai-agent-utils` | 工具、advisor、Agent Skills 和长期记忆。 |
| `spring-ai-agent-utils-docker-cli` | 在 Docker 容器内运行 shell 命令的执行后端。 |

> [!quote]- 英文原文
> | Module | Contents |
> | --- | --- |
> | `spring-ai-agent-utils` | The tools, the advisors, Agent Skills and long-term memory. |
> | `spring-ai-agent-utils-docker-cli` | An execution backend that runs shell commands inside a Docker container. |

每个 Agent Utils 发行版都是针对特定的 Spring AI 版本构建的。

> [!quote]- 英文原文
> Each Agent Utils release is built against a specific Spring AI version.

## 提供的能力（What It Provides）

| 能力 | 类 | 用途 |
| --- | --- | --- |
| 文件与代码搜索 | [`FileSystemTools`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/FileSystemTools/), [`GrepTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/GrepTool/), [`GlobTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/GlobTool/) | 让模型读取、写入和编辑文件，以及查找文件和文本。 |
| Shell | [`ShellTools`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/ShellTools/) | 让模型运行命令，也可以在后台运行。 |
| Web | [`SmartWebFetchTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/SmartWebFetchTool/), [`BraveWebSearchTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/BraveWebSearchTool/) | 抓取并总结网页，以及使用 Brave Search API 搜索 Web。 |
| 环境上下文 | [`AgentEnvironment`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AgentEnvironment/) | 将有关环境的信息以及项目的 Git 状态添加到系统提示词中。 |
| 向用户提问 | [`AskUserQuestionTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AskUserQuestionTool/) | 让模型在工作时向用户提出选择题。 |
| 任务列表 | [`TodoWriteTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/TodoWriteTool/) | 让模型把任务规划为步骤列表，并跟踪其进度。 |
| Agent Skills | [`SkillsTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/SkillsTool/) | 为模型提供指令、脚本和参考文件，仅在任务需要时才加载。 |
| 长期记忆 | [`AutoMemoryTools`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoMemoryTools/), [`AutoMemoryToolsAdvisor`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoMemoryToolsAdvisor/), [`AutoDreamService`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoDreamService/), [`AutoDreamAdvisor`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoDreamAdvisor/) | 跨对话保留事实，并在后台对它们进行整合。 |
| 沙盒执行 | [`Workspace`, `ExecBackend`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/WorkspaceAndExecSPI/), [`DockerCliExecBackend`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/DockerCliExecBackend/) | 将文件工具限制在某个目录内，并在容器中运行 shell 命令。 |
| 循环控制 | [`InterruptAdvisor`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/InterruptAdvisor/), [`ToolCallListener`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/ToolCallListener/) | 停止正在运行的智能体，并观察每一次工具调用。 |

> [!quote]- 英文原文
> | Capability | Classes | Use it to |
> | --- | --- | --- |
> | Files and code search | [`FileSystemTools`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/FileSystemTools/), [`GrepTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/GrepTool/), [`GlobTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/GlobTool/) | Let the model read, write and edit files, and find files and text. |
> | Shell | [`ShellTools`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/ShellTools/) | Let the model run commands, also in the background. |
> | Web | [`SmartWebFetchTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/SmartWebFetchTool/), [`BraveWebSearchTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/BraveWebSearchTool/) | Fetch and summarize web pages, and search the web with the Brave Search API. |
> | Environment context | [`AgentEnvironment`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AgentEnvironment/) | Add information about the environment and the Git status of the project to the system prompt. |
> | Questions to the user | [`AskUserQuestionTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AskUserQuestionTool/) | Let the model ask the user multiple-choice questions while it works. |
> | Task lists | [`TodoWriteTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/TodoWriteTool/) | Let the model plan a task as a list of steps and track its progress. |
> | Agent Skills | [`SkillsTool`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/SkillsTool/) | Give the model instructions, scripts and reference files that it loads only when a task needs them. |
> | Long-term memory | [`AutoMemoryTools`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoMemoryTools/), [`AutoMemoryToolsAdvisor`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoMemoryToolsAdvisor/), [`AutoDreamService`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoDreamService/), [`AutoDreamAdvisor`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AutoDreamAdvisor/) | Keep facts across conversations, and consolidate them in the background. |
> | Sandboxed execution | [`Workspace`, `ExecBackend`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/WorkspaceAndExecSPI/), [`DockerCliExecBackend`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/DockerCliExecBackend/) | Confine the file tools to a directory, and run shell commands in a container. |
> | Loop control | [`InterruptAdvisor`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/InterruptAdvisor/), [`ToolCallListener`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/ToolCallListener/) | Stop a running agent, and observe every tool call. |

## 最小可用的编码智能体（A Minimal Coding Agent）

下面的智能体可以搜索、读取和修改一个项目的文件，运行命令，并维护任务列表。它既可以用 `ChatClient` 构建，也可以用 [[Agent as a Graph#模型图 Agent（ModelGraphAgent）|`ModelGraphAgent`]] 构建，两者使用相同的工具：

> [!quote]- 英文原文
> The following agent can search, read and change the files of one project, run commands, and keep a task list. It is built with a `ChatClient`, or with a [[Agent as a Graph#模型图 Agent（ModelGraphAgent）|`ModelGraphAgent`]], with the same tools:

**ChatClient**

```java
@Bean
ChatClient codingAgent(ChatClient.Builder chatClientBuilder) {
    Path project = Path.of("/workspace/project");
    Workspace workspace = Workspace.local(project);

    return chatClientBuilder
        .defaultSystem("You are a coding assistant for the project in " + project + ".")
        .defaultTools(
            FileSystemTools.builder().workspace(workspace).build(),
            GrepTool.builder().workspace(workspace).build(),
            GlobTool.builder().workspace(workspace).build(),
            ShellTools.builder().workingDirectory(project).build(),
            TodoWriteTool.builder().build())
        .build();
}
```

**ModelGraphAgent**

```java
@Bean
Agent<String, String> codingAgent(ChatModel chatModel) {
    Path project = Path.of("/workspace/project");
    Workspace workspace = Workspace.local(project);

    return ModelGraphAgent.builder(ToolCallLoop.create(), chatModel)
        .instructions("You are a coding assistant for the project in " + project + ".")
        .tools(
            FileSystemTools.builder().workspace(workspace).build(),
            GrepTool.builder().workspace(workspace).build(),
            GlobTool.builder().workspace(workspace).build(),
            ShellTools.builder().workingDirectory(project).build(),
            TodoWriteTool.builder().build())
        .build();
}
```

`Workspace` 将文件和搜索工具限制在项目目录内。`ShellTools` 的工作目录只设定命令的起始位置，并不能阻止命令访问其他文件。

> [!quote]- 英文原文
> The `Workspace` confines the file and search tools to the project directory. The working directory of `ShellTools` only sets where commands start, and does not stop a command from reaching other files.

> [!warning] 注意
> shell 和文件工具让模型可以在运行应用的机器上操作。请使用 [`DockerCliExecBackend`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/DockerCliExecBackend/) 在容器中运行命令，并考虑对那些其效果需要人员批准的工具启用[[Tool Call Confirmation|工具调用确认]]。`ModelGraphAgent` 目前还不支持工具调用确认：它会直接运行标记为 `requiresConfirmation` 的工具，而不询问。

> [!quote]- 英文原文
> Shell and file tools let the model act on the machine that runs the application. Run the commands in a container with [`DockerCliExecBackend`](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/DockerCliExecBackend/), and consider [[Tool Call Confirmation]] for tools whose effects a person should approve. A `ModelGraphAgent` does not honor tool call confirmation yet: it runs a tool marked `requiresConfirmation` without asking.

要在多次请求之间保留对话，请为 `ChatClient` 添加[[Session API|会话记忆]]，或为智能体添加 [[Agent＜I, O＞ (Incubating)#内置特性（Built-in Features）|`SessionFeature`]]。[编码智能体示例](https://github.com/spring-ai-community/spring-ai-agent-utils/tree/main/examples/code-agent-demo)是一个包含所有工具的完整编码助手。

> [!quote]- 英文原文
> To keep the conversation across requests, add [[Session API|session memory]] to the `ChatClient`, or the [[Agent＜I, O＞ (Incubating)#内置特性（Built-in Features）|`SessionFeature`]] to the agent. The [code agent demo](https://github.com/spring-ai-community/spring-ai-agent-utils/tree/main/examples/code-agent-demo) is a complete coding assistant with all the tools.

## Agent Skills 智能体技能（Agent Skills）

[Agent Skills](https://agentskills.io) 是一种开放格式，用于打包指令、脚本和参考文件，供智能体在需要时加载。一个技能是一个包含 `SKILL.md` 文件的目录：YAML front matter 中有名称和描述，其后是指令。它还可以包含脚本和参考文件。模型只能看到名称和描述，并在任务匹配时加载相应的技能。在 Agent Utils 中，Agent Skills 可用于任何模型，这与 [[Skills and Web Search|Anthropic API 的技能]]不同。

> [!quote]- 英文原文
> [Agent Skills](https://agentskills.io) is an open format for packaging instructions, scripts and reference files that an agent loads when it needs them. A skill is a directory with a `SKILL.md` file: a name and a description in YAML front matter, followed by instructions. It can also contain scripts and reference files. The model sees only the names and descriptions, and loads a skill when a task matches it. In Agent Utils, Agent Skills work with any model, unlike the [[Skills and Web Search|skills of the Anthropic API]].

```java
ChatClient chatClient = chatClientBuilder
    .defaultTools(SkillsTool.builder()
        .addSkillsDirectory("skills")
        .build())
    .build();
```

`SkillsTool` 构建一个 `ToolCallback`：与 `ModelGraphAgent` 一起使用时，将其传给 `toolCallbacks(..)`。

> [!quote]- 英文原文
> `SkillsTool` builds a `ToolCallback`: with a `ModelGraphAgent`, pass it to `toolCallbacks(..)`.

Agent Skills 也可以从 classpath 和 JAR 依赖中加载，见 [SkillsTool](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/SkillsTool/)。

> [!quote]- 英文原文
> Agent Skills can also be loaded from the classpath and from JAR dependencies, see [SkillsTool](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/SkillsTool/).

## 长期记忆（Long-Term Memory）

[[Session API|会话记忆]]维护单次对话。`AutoMemoryTools` 以目录中的文件形式跨对话保留事实，例如用户的偏好或关于某个项目的决定。由模型决定要记住什么，它使用工具来创建、编辑和删除记忆文件。

> [!quote]- 英文原文
> [[Session API|Session memory]] keeps one conversation. `AutoMemoryTools` keeps facts across conversations, such as the preferences of a user or decisions about a project, as files in a directory. The model decides what to remember, using tools to create, edit and delete memory files.

`AutoMemoryToolsAdvisor` 会把记忆工具以及使用它们的指令添加到每一次请求中：

> [!quote]- 英文原文
> `AutoMemoryToolsAdvisor` adds the memory tools and the instructions for using them to every request:

```java
ChatClient chatClient = chatClientBuilder
    .defaultAdvisors(AutoMemoryToolsAdvisor.builder()
        .memoriesRootDirectory("/home/user/.agent/memories")
        .build())
    .build();
```

`AutoDreamService` 和 `AutoDreamAdvisor` 会在响应返回之后，在后台整合这些记忆。

> [!quote]- 英文原文
> `AutoDreamService` and `AutoDreamAdvisor` consolidate the memories in the background, after a response has been returned.

## 向用户提问（Questions to the User）

`AskUserQuestionTool` 让模型在工作时向用户提出选择题，例如在继续之前从两种方法中做出选择。应用负责显示这些问题，并通过 `QuestionHandler` 返回答案：

> [!quote]- 英文原文
> `AskUserQuestionTool` lets the model ask the user multiple-choice questions while it works, for example to choose between two approaches before it goes further. The application shows the questions and returns the answers with a `QuestionHandler`:

```java
AskUserQuestionTool askUserQuestionTool = AskUserQuestionTool.builder()
    .questionHandler(questions -> askTheUser(questions))  // the answers, keyed by question
    .build();

ChatClient chatClient = chatClientBuilder
    .defaultTools(askUserQuestionTool)
    .build();
```

每个问题都有一个标题和若干选项，并且可以接受选择多个选项。`CommandLineQuestionHandler` 在控制台上提出问题。参见 [AskUserQuestionTool](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AskUserQuestionTool/)。

> [!quote]- 英文原文
> Each question has a header and options, and can accept several of them. `CommandLineQuestionHandler` asks the questions on the console. See [AskUserQuestionTool](https://spring-ai-community.github.io/spring-ai-agent-utils/latest/tools/AskUserQuestionTool/).

## 停止并观察循环（Stopping and Observing the Loop）

`ChatClient` 的[[The Tool Calling Loop|工具调用循环]]会一直运行，直到模型给出最终答案。`InterruptAdvisor` 在循环中每次模型请求之前检查一个信号，从而可以由停止按钮、截止时间或预算来结束循环：

> [!quote]- 英文原文
> The [[The Tool Calling Loop|tool calling loop]] of a `ChatClient` runs until the model produces a final answer. `InterruptAdvisor` checks a signal before every model request in the loop, so that a stop button, a deadline or a budget can end it:

```java
AtomicBoolean interrupted = new AtomicBoolean();

ChatClient chatClient = chatClientBuilder
    .defaultAdvisors(InterruptAdvisor.builder().interruptSignal(interrupted::get).build())
    .build();
```

当该信号被设置时，调用会以 `TurnInterruptedException` 结束。

> [!quote]- 英文原文
> When the signal is set, the call ends with a `TurnInterruptedException`.

`ToolCallListener` 观察每一次工具调用，例如用于写入审计日志或向用户界面流式推送进度。它还决定一次失败的工具调用是报告给模型还是重新抛出。

> [!quote]- 英文原文
> `ToolCallListener` observes every tool call, for example to write an audit log or to stream progress to a user interface. It also decides whether a failed tool call is reported to the model or rethrown.

## 示例（Examples）

该项目的[示例](https://github.com/spring-ai-community/spring-ai-agent-utils/tree/main/examples)包括编码智能体、Agent Skills、长期记忆、任务列表以及向用户提问。

> [!quote]- 英文原文
> The [examples](https://github.com/spring-ai-community/spring-ai-agent-utils/tree/main/examples) of the project include a coding agent, Agent Skills, long-term memory, task lists and questions to the user.

**来源**：[Spring AI Agent Utils](https://docs.spring.io/spring-ai/reference/agents/agent-utils.html) · Spring AI 2.1.1 · 译于 2026-12-20
