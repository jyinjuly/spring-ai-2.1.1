---
title: Anthropic 技能与网页搜索
source: https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/skills-and-web-search.html
source_title: Anthropic Skills and Web Search
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Anthropic 技能与网页搜索（Anthropic Skills and Web Search）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

## 技能（Skills）

Anthropic 的[技能 API](https://platform.claude.com/docs/en/agents-and-tools/agent-skills/overview)通过专门的、预打包的文档生成能力扩展了 Claude 的功能。技能使 Claude 能够创建真正可下载的文件——Excel 电子表格、PowerPoint 演示文稿、Word 文档和 PDF——而不仅仅是描述这些文档可能包含的内容。

> [!quote]- 英文原文
> Anthropic’s [Skills API](https://platform.claude.com/docs/en/agents-and-tools/agent-skills/overview) extends Claude’s capabilities with specialized, pre-packaged abilities for document generation. Skills enable Claude to create actual downloadable files — Excel spreadsheets, PowerPoint presentations, Word documents, and PDFs — rather than just describing what these documents might contain.

> [!note] 说明
> **支持的模型**
>
> 所有 Claude 模型均可使用技能。
>
> **要求**
>
> - 技能需要代码执行能力（配置技能时，Spring AI 会自动启用该能力）
>
> - 每次请求最多 8 个技能
>
> - 生成的文件可通过 Files API 下载，有效期为 24 小时

> [!quote]- 英文原文
> **Supported Models**
>
> Skills are available on every Claude model.
>
> **Requirements**
>
> - Skills require the code execution capability (automatically enabled by Spring AI when skills are configured)
>
> - Maximum of 8 skills per request
>
> - Generated files are available for download via the Files API for 24 hours

### 预构建的 Anthropic 技能（Pre-built Anthropic Skills）

Spring AI 通过 `AnthropicSkill` 枚举提供对 Anthropic 预构建技能的类型安全访问：

| 技能 | 描述 | 生成的文件类型 |
| --- | --- | --- |
| `XLSX` | Excel 电子表格的生成和操作 | `.xlsx`（Microsoft Excel） |
| `PPTX` | 创建 PowerPoint 演示文稿 | `.pptx`（Microsoft PowerPoint） |
| `DOCX` | 生成 Word 文档 | `.docx`（Microsoft Word） |
| `PDF` | 创建 PDF 文档 | `.pdf`（可移植文档格式） |

> [!quote]- 英文原文
> Spring AI provides type-safe access to Anthropic’s pre-built skills through the `AnthropicSkill` enum:
>
> | Skill | Description | Generated File Type |
> | --- | --- | --- |
> | `XLSX` | Excel spreadsheet generation and manipulation | `.xlsx` (Microsoft Excel) |
> | `PPTX` | PowerPoint presentation creation | `.pptx` (Microsoft PowerPoint) |
> | `DOCX` | Word document generation | `.docx` (Microsoft Word) |
> | `PDF` | PDF document creation | `.pdf` (Portable Document Format) |

### 基本用法（Basic Usage）

将技能添加到 `AnthropicChatOptions` 即可启用技能：

> [!quote]- 英文原文
> Enable skills by adding them to your `AnthropicChatOptions`:

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Create an Excel spreadsheet with Q1 2025 sales data. " +
        "Include columns for Month, Revenue, and Expenses with 3 rows of sample data.",
        AnthropicChatOptions.builder()
            .model(Model.CLAUDE_SONNET_4_6)
            .maxTokens(4096)
            .skill(AnthropicSkill.XLSX)
            .build()
    )
);

// Claude will generate an actual Excel file
String responseText = response.getResult().getOutput().getText();
System.out.println(responseText);
// Output: "I've created an Excel spreadsheet with your Q1 2025 sales data..."
```

### 多个技能（Multiple Skills）

你可以在单个请求中启用多个技能（最多 8 个）：

> [!quote]- 英文原文
> You can enable multiple skills in a single request (up to 8):

```java
ChatResponse response = chatModel.call(
    new Prompt(
        "Create a sales report with both an Excel file containing the raw data " +
        "and a PowerPoint presentation summarizing the key findings.",
        AnthropicChatOptions.builder()
            .model(Model.CLAUDE_SONNET_4_6)
            .maxTokens(8192)
            .skill(AnthropicSkill.XLSX)
            .skill(AnthropicSkill.PPTX)
            .build()
    )
);
```

### 使用 AnthropicSkillContainer 进行高级配置（Using AnthropicSkillContainer for Advanced Configuration）

如需更精细地控制技能类型和版本，可直接使用 `AnthropicSkillContainer`：

> [!quote]- 英文原文
> For more control over skill types and versions, use `AnthropicSkillContainer` directly:

```java
AnthropicSkillContainer container = AnthropicSkillContainer.builder()
    .skill(AnthropicSkill.XLSX)
    .skill(AnthropicSkill.PPTX, "20251013") // Specific version
    .build();

ChatResponse response = chatModel.call(
    new Prompt(
        "Generate the quarterly report",
        AnthropicChatOptions.builder()
            .model(Model.CLAUDE_SONNET_4_6)
            .maxTokens(4096)
            .skillContainer(container)
            .build()
    )
);
```

### 下载生成的文件（Downloading Generated Files）

当 Claude 使用技能生成文件时，响应会包含文件 ID，可用于通过 Files API 下载实际文件。Spring AI 提供 `AnthropicSkillsResponseHelper` 实用工具类来提取文件 ID 并下载文件。

> [!quote]- 英文原文
> When Claude generates files using Skills, the response contains file IDs that can be used to download the actual files via the Files API. Spring AI provides the `AnthropicSkillsResponseHelper` utility class for extracting file IDs and downloading files.

#### 提取文件 ID（Extracting File IDs）

```java
import org.springframework.ai.anthropic.AnthropicSkillsResponseHelper;

ChatResponse response = chatModel.call(prompt);

// Extract all file IDs from the response
List<String> fileIds = AnthropicSkillsResponseHelper.extractFileIds(response);

for (String fileId : fileIds) {
    System.out.println("Generated file ID: " + fileId);
}
```

#### 下载所有文件（Downloading All Files）

`AnthropicSkillsResponseHelper` 提供了一种便捷方法，可一次性下载所有生成的文件。它需要聊天模型的 `AnthropicClient`，该对象可通过 `AnthropicChatModel.getAnthropicClient()` 获取：

> [!quote]- 英文原文
> The `AnthropicSkillsResponseHelper` provides a convenience method to download all generated files at once. It needs the `AnthropicClient` of the chat model, which `AnthropicChatModel.getAnthropicClient()` returns:

```java
import com.anthropic.client.AnthropicClient;

AnthropicClient anthropicClient = chatModel.getAnthropicClient(); // chatModel is the AnthropicChatModel

// Download all files to a target directory
Path targetDir = Path.of("generated-files");
Files.createDirectories(targetDir);

List<Path> savedFiles = AnthropicSkillsResponseHelper.downloadAllFiles(
        response, anthropicClient, targetDir);

for (Path file : savedFiles) {
    System.out.println("Downloaded: " + file.getFileName() +
                       " (" + Files.size(file) + " bytes)");
}
```

#### 提取容器 ID（Extracting Container ID）

对于使用技能的多轮对话，你可以提取容器 ID 以便复用：

> [!quote]- 英文原文
> For multi-turn conversations with Skills, you can extract the container ID for reuse:

```java
String containerId = AnthropicSkillsResponseHelper.extractContainerId(response);

if (containerId != null) {
    System.out.println("Container ID for reuse: " + containerId);
}
```

### 完整示例（Complete Example）

下面是一个展示技能用法及文件下载的完整示例：

> [!quote]- 英文原文
> Here’s a complete example showing Skills usage with file download:

```java
@Service
public class DocumentGenerationService {

    private final AnthropicChatModel chatModel;

    public DocumentGenerationService(AnthropicChatModel chatModel) {
        this.chatModel = chatModel;
    }

    public Path generateSalesReport(String quarter, Path outputDir) throws IOException {
        // Generate Excel report using Skills
        ChatResponse response = chatModel.call(
            new Prompt(
                "Create an Excel spreadsheet with " + quarter + " sales data. " +
                "Include Month, Revenue, Expenses, and Profit columns.",
                AnthropicChatOptions.builder()
                    .model(Model.CLAUDE_SONNET_4_6)
                    .maxTokens(4096)
                    .skill(AnthropicSkill.XLSX)
                    .build()
            )
        );

        // Extract file IDs from the response
        List<String> fileIds = AnthropicSkillsResponseHelper.extractFileIds(response);

        if (fileIds.isEmpty()) {
            throw new RuntimeException("No file was generated");
        }

        // Download all generated files
        List<Path> savedFiles = AnthropicSkillsResponseHelper.downloadAllFiles(
                response, chatModel.getAnthropicClient(), outputDir);

        return savedFiles.get(0);
    }
}
```

### 最佳实践（Best Practices）

1. **使用合适的模型**：技能在 Claude Sonnet 4 及后续模型上效果最佳。请确保使用的是受支持的模型。

2. **设置足够的最大令牌数**：文档生成可能需要大量令牌。对于复杂文档，请使用 `maxTokens(4096)` 或更高的值。

3. **在提示词中明确说明**：提供关于文档结构、内容和格式的清晰、详细的指令。

4. **及时处理文件下载**：生成的文件会在 24 小时后过期。请在生成后尽快下载文件。

5. **检查文件 ID**：在尝试下载前，始终确认响应中返回了文件 ID。某些提示词可能只产生文本响应而未生成文件。

6. **使用防御性错误处理**：将文件操作放在 try-catch 块中，以便妥善处理网络问题或过期文件。

> [!quote]- 英文原文
> 1. **Use appropriate models**: Skills work best with Claude Sonnet 4 and later models. Ensure you’re using a supported model.
>
> 2. **Set sufficient max tokens**: Document generation can require significant tokens. Use `maxTokens(4096)` or higher for complex documents.
>
> 3. **Be specific in prompts**: Provide clear, detailed instructions about document structure, content, and formatting.
>
> 4. **Handle file downloads promptly**: Generated files expire after 24 hours. Download files soon after generation.
>
> 5. **Check for file IDs**: Always verify that file IDs were returned before attempting downloads. Some prompts may result in text responses without file generation.
>
> 6. **Use defensive error handling**: Wrap file operations in try-catch blocks to handle network issues or expired files gracefully.

```java
List<String> fileIds = AnthropicSkillsResponseHelper.extractFileIds(response);

if (fileIds.isEmpty()) {
    // Claude may have responded with text instead of generating a file
    String text = response.getResult().getOutput().getText();
    log.warn("No files generated. Response: {}", text);
    return;
}

try {
    List<Path> files = AnthropicSkillsResponseHelper.downloadAllFiles(
            response, chatModel.getAnthropicClient(), targetDir);
    // Process files...
} catch (IOException e) {
    log.error("Failed to download file: {}", e.getMessage());
}
```

### 适用于任何模型的技能（Skills for Any Model）

本页介绍的技能运行在 Anthropic 的环境中，并且仅适用于 Anthropic 模型。

> [!quote]- 英文原文
> The skills on this page run in Anthropic’s environment and work only with Anthropic models.

> [!tip] 提示
> **社区：Spring AI Agent Utils**
>
> [[Agent Utils (Community)#Agent Skills 智能体技能（Agent Skills）|Spring AI Agent Utils]] 在你的应用程序中运行 Agent 技能：技能是一个包含 `SKILL.md` 文件的目录，可与任何支持工具调用的模型配合使用。

> [!quote]- 英文原文
> **Community: Spring AI Agent Utils**
>
> [[Agent Utils (Community)#Agent Skills 智能体技能（Agent Skills）|Spring AI Agent Utils]] runs Agent Skills in your application: a skill is a directory with a `SKILL.md` file, and it works with any model that supports tool calling.

## 网页搜索（Web Search）

Anthropic 的[网页搜索](https://docs.anthropic.com/en/docs/agents-and-tools/tool-use/web-search)工具允许 Claude 在对话期间搜索网页，并使用搜索结果生成带引用的响应。

> [!quote]- 英文原文
> Anthropic’s [Web Search](https://docs.anthropic.com/en/docs/agents-and-tools/tool-use/web-search) tool allows Claude to search the web during a conversation and use the results to generate cited responses.

> [!note] 说明
> - 网页搜索是内置的服务器端工具——不需要外部工具回调
>
> - 网页搜索结果会自动包含带 URL 的引用
>
> - 你可以在同一请求中将网页搜索与其他工具（函数调用、代码执行、技能）结合使用

> [!quote]- 英文原文
> - Web search is a built-in server-side tool — no external tool callbacks are needed
>
> - Web search results automatically include citations with URLs
>
> - You can combine web search with other tools (function calling, code execution, skills) in the same request

### 基本用法（Basic Usage）

将 `AnthropicWebSearchTool` 添加到聊天选项即可启用网页搜索：

> [!quote]- 英文原文
> Enable web search by adding an `AnthropicWebSearchTool` to your chat options:

```java
var webSearch = AnthropicWebSearchTool.builder().build();

ChatResponse response = chatModel.call(
    new Prompt("What is the latest released version of Spring AI?",
        AnthropicChatOptions.builder()
            .webSearchTool(webSearch)
            .build()));

String answer = response.getResult().getOutput().getText();
```

### 配置选项（Configuration Options）

| 选项 | 描述 | 默认值 |
| --- | --- | --- |
| `maxUses` | Claude 每次请求可执行的最大网页搜索次数 | - |
| `allowedDomains` | 将搜索结果限制为仅来自这些域名 | - |
| `blockedDomains` | 从搜索结果中排除这些域名 | - |
| `userLocation` | 用于本地化结果的近似用户位置（城市、国家/地区、区域、时区） | - |

> [!quote]- 英文原文
> | Option | Description | Default |
> | --- | --- | --- |
> | maxUses | Maximum number of web searches Claude can perform per request | - |
> | allowedDomains | Restrict search results to these domains only | - |
> | blockedDomains | Exclude these domains from search results | - |
> | userLocation | Approximate user location for localizing results (city, country, region, timezone) | - |

### 域名过滤（Domain Filtering）

限制或排除搜索结果中的特定域名：

> [!quote]- 英文原文
> Restrict or exclude specific domains from search results:

```java
var webSearch = AnthropicWebSearchTool.builder()
    .allowedDomains(List.of("docs.spring.io", "github.com"))
    .blockedDomains(List.of("example.com"))
    .maxUses(5)
    .build();
```

### 用户位置（User Location）

提供近似位置以本地化搜索结果：

> [!quote]- 英文原文
> Provide approximate location to localize search results:

```java
var webSearch = AnthropicWebSearchTool.builder()
    .userLocation("San Francisco", "US", "California", "America/Los_Angeles")
    .build();
```

### 访问网页搜索结果（Accessing Web Search Results）

网页搜索结果和引用可在响应元数据中获取：

> [!quote]- 英文原文
> Web search results and citations are available in the response metadata:

```java
ChatResponse response = chatModel.call(
    new Prompt("What happened in tech news today?",
        AnthropicChatOptions.builder()
            .webSearchTool(AnthropicWebSearchTool.builder().build())
            .build()));

// Get web search results
List<AnthropicWebSearchResult> results =
    (List<AnthropicWebSearchResult>) response.getMetadata().get("web-search-results");

if (results != null) {
    for (AnthropicWebSearchResult result : results) {
        System.out.println("Title: " + result.title());
        System.out.println("URL: " + result.url());
        System.out.println("Page age: " + result.pageAge());
    }
}

// Get web search citations
List<Citation> citations =
    (List<Citation>) response.getMetadata().get("citations");

if (citations != null) {
    for (Citation citation : citations) {
        if (citation.getType() == Citation.LocationType.WEB_SEARCH_RESULT_LOCATION) {
            System.out.println("Source: " + citation.getUrl());
            System.out.println("Title: " + citation.getDocumentTitle());
            System.out.println("Cited text: " + citation.getCitedText());
        }
    }
}
```

### Spring Boot 配置（Spring Boot Configuration）

通过 `application.properties` 或 `application.yml` 配置网页搜索：

> [!quote]- 英文原文
> Configure web search via `application.properties` or `application.yml`:

```properties
spring.ai.anthropic.chat.web-search-tool.max-uses=5
spring.ai.anthropic.chat.web-search-tool.allowed-domains=docs.spring.io,github.com
spring.ai.anthropic.chat.web-search-tool.user-location.city=San Francisco
spring.ai.anthropic.chat.web-search-tool.user-location.country=US
```

**来源**：[Anthropic Skills and Web Search](https://docs.spring.io/spring-ai/reference/integrations/models/anthropic/skills-and-web-search.html) · Spring AI 2.1.1 · 译于 2026-12-20
