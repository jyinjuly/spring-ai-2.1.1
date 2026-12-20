---
title: 评估器
source: https://docs.spring.io/spring-ai/reference/evaluation/evaluators.html
source_title: Evaluators
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 评估器（Evaluators）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

测试 AI 应用需要评估生成的内容，以确保 AI 模型没有产生幻觉响应。

> [!quote]- 英文原文
> Testing AI applications requires evaluating the generated content to ensure the AI model has not produced a hallucinated response.

评估响应的一种方法是使用 AI 模型本身来进行评估。为评估挑选最合适的 AI 模型，它可能不是生成响应时所用的那个模型。

> [!quote]- 英文原文
> One method to evaluate the response is to use the AI model itself for evaluation.
> Select the best AI model for the evaluation, which may not be the same model used to generate the response.

Spring AI 用于评估响应的接口是 `Evaluator`，定义如下：

> [!quote]- 英文原文
> The Spring AI interface for evaluating responses is `Evaluator`, defined as:

```java
@FunctionalInterface
public interface Evaluator {
    EvaluationResponse evaluate(EvaluationRequest evaluationRequest);
}
```

评估的输入是 `EvaluationRequest`，定义如下：

> [!quote]- 英文原文
> The input to the evaluation is the `EvaluationRequest` defined as

```java
public class EvaluationRequest {

	private final String userText;

	private final List<Document> dataList;

	private final String responseContent;

	public EvaluationRequest(String userText, List<Document> dataList, String responseContent) {
		this.userText = userText;
		this.dataList = dataList;
		this.responseContent = responseContent;
	}

  ...
}
```

- `userText`：来自用户的原始输入，类型为 `String`

- `dataList`：上下文数据，为一个 `Document` 列表，例如由检索增强生成检索到的文档。

- `responseContent`：AI 模型的响应内容，类型为 `String`

> [!quote]- 英文原文
> - `userText`: The raw input from the user as a `String`
>
> - `dataList`: Contextual data as a list of `Document`s, such as the documents retrieved by Retrieval Augmented Generation.
>
> - `responseContent`: The AI model’s response content as a `String`

> [!tip] 提示
> **社区：Spring AI Decision Extensions**
>
> [`DecisionEvaluator`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/judge/DecisionEvaluator/) 使用[[Decision Models|决策模型]]实现了 `Evaluator`。它针对答案提出带类型的问题，而不是提示聊天模型再解析其裁决。参见[[Decision Models#基于决策模型构建（Building on Decision Models）|基于决策模型构建]]。

> [!quote]- 英文原文
> **Community: Spring AI Decision Extensions**
>
> [`DecisionEvaluator`](https://spring-ai-community.github.io/spring-ai-decision-extensions/latest-snapshot/judge/DecisionEvaluator/) implements `Evaluator` with a [[Decision Models|decision model]].
> It asks typed questions about the answer instead of prompting a chat model and parsing its verdict.
> See [[Decision Models#基于决策模型构建（Building on Decision Models）|Building on Decision Models]].

## 相关性评估器（Relevancy Evaluator）

`RelevancyEvaluator` 是 `Evaluator` 接口的一个实现，用于对照所提供的上下文评估 AI 生成响应的相关性。该评估器通过判断 AI 模型的响应在检索到的上下文方面是否与用户输入相关，来帮助评估 RAG 流程的质量。

> [!quote]- 英文原文
> The `RelevancyEvaluator` is an implementation of the `Evaluator` interface, designed to assess the relevance of AI-generated responses against provided context.
> This evaluator helps assess the quality of a RAG flow by determining if the AI model’s response is relevant to the user’s input with respect to the retrieved context.

评估基于用户输入、AI 模型的响应以及上下文信息。它使用一个提示词模板来询问 AI 模型：该响应是否与用户输入和上下文相关。

> [!quote]- 英文原文
> The evaluation is based on the user input, the AI model’s response, and the context information.
> It uses a prompt template to ask the AI model if the response is relevant to the user input and context.

`RelevancyEvaluator` 使用的默认提示词模板如下：

> [!quote]- 英文原文
> This is the default prompt template used by the `RelevancyEvaluator`:

```text
Your task is to evaluate if the response for the query
is in line with the context information provided.

You have two options to answer. Either YES or NO.

Answer YES, if the response for the query
is in line with context information otherwise NO.

Query:
{query}

Response:
{response}

Context:
{context}

Answer:
```

> [!note] 说明
> 你可以通过 `.promptTemplate()` builder 方法提供自己的 `PromptTemplate` 对象来自定义提示词模板。详情参见[[Evaluators#自定义模板（Custom Template）|自定义模板]]。

> [!quote]- 英文原文
> You can customize the prompt template by providing your own `PromptTemplate` object via the `.promptTemplate()` builder method.
> See [[Evaluators#自定义模板（Custom Template）|Custom Template]] for details.

## 在集成测试中的用法（Usage in Integration Tests）

下面是在集成测试中使用 `RelevancyEvaluator` 的示例，它验证使用 `RetrievalAugmentationAdvisor` 的 RAG 流程的结果：

> [!quote]- 英文原文
> Here is an example of usage of the `RelevancyEvaluator` in an integration test, validating the result of a RAG flow using the `RetrievalAugmentationAdvisor`:

```java
@Test
void evaluateRelevancy() {
    String question = "Where does the adventure of Anacletus and Birba take place?";

    RetrievalAugmentationAdvisor ragAdvisor = RetrievalAugmentationAdvisor.builder()
        .documentRetriever(VectorStoreDocumentRetriever.builder()
            .vectorStore(pgVectorStore)
            .build())
        .build();

    ChatResponse chatResponse = ChatClient.builder(chatModel).build()
        .prompt(question)
        .advisors(ragAdvisor)
        .call()
        .chatResponse();

    EvaluationRequest evaluationRequest = new EvaluationRequest(
        // The original user question
        question,
        // The retrieved context from the RAG flow
        chatResponse.getMetadata().get(RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT),
        // The AI model's response
        chatResponse.getResult().getOutput().getText()
    );

    RelevancyEvaluator evaluator = new RelevancyEvaluator(ChatClient.builder(chatModel));

    EvaluationResponse evaluationResponse = evaluator.evaluate(evaluationRequest);

    assertThat(evaluationResponse.isPass()).isTrue();
}
```

你可以在 Spring AI 项目中找到若干集成测试，它们使用 `RelevancyEvaluator` 来测试 `QuestionAnswerAdvisor`（参见[测试](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-integration-tests/src/test/java/org/springframework/ai/integration/tests/client/advisor/QuestionAnswerAdvisorIT.java)）和 `RetrievalAugmentationAdvisor`（参见[测试](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-integration-tests/src/test/java/org/springframework/ai/integration/tests/client/advisor/RetrievalAugmentationAdvisorIT.java)）的功能。

> [!quote]- 英文原文
> You can find several integration tests in the Spring AI project that use the `RelevancyEvaluator` to test the functionality of the `QuestionAnswerAdvisor` (see [tests](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-integration-tests/src/test/java/org/springframework/ai/integration/tests/client/advisor/QuestionAnswerAdvisorIT.java)) and `RetrievalAugmentationAdvisor` (see [tests](https://github.com/spring-projects/spring-ai/blob/main/spring-ai-integration-tests/src/test/java/org/springframework/ai/integration/tests/client/advisor/RetrievalAugmentationAdvisorIT.java)).

### 自定义模板（Custom Template）

`RelevancyEvaluator` 使用默认模板来提示 AI 模型进行评估。你可以通过 `.promptTemplate()` builder 方法提供自己的 `PromptTemplate` 对象来自定义这一行为。

> [!quote]- 英文原文
> The `RelevancyEvaluator` uses a default template to prompt the AI model for evaluation.
> You can customize this behavior by providing your own `PromptTemplate` object via the `.promptTemplate()` builder method.

自定义的 `PromptTemplate` 可以使用任何 `TemplateRenderer` 实现。默认情况下，它使用基于 [StringTemplate](https://www.stringtemplate.org/) 引擎的 `StTemplateRenderer`。该模板必须包含以下占位符：

> [!quote]- 英文原文
> The custom `PromptTemplate` can use any `TemplateRenderer` implementation.
> By default, it uses `StTemplateRenderer`, which is based on the [StringTemplate](https://www.stringtemplate.org/) engine.
> The template must contain the following placeholders:

- 一个 `query` 占位符，用于接收用户问题。

- 一个 `response` 占位符，用于接收 AI 模型的响应。

- 一个 `context` 占位符，用于接收上下文信息。

> [!quote]- 英文原文
> - a `query` placeholder to receive the user question.
>
> - a `response` placeholder to receive the AI model’s response.
>
> - a `context` placeholder to receive the context information.

## 事实核查评估器（FactCheckingEvaluator）

FactCheckingEvaluator 是 Evaluator 接口的另一个实现，用于对照所提供的上下文评估 AI 生成响应的事实准确性。该评估器通过验证某个陈述（claim）是否在逻辑上得到所提供上下文（document）的支持，来帮助检测和减少 AI 输出中的幻觉。

> [!quote]- 英文原文
> The FactCheckingEvaluator is another implementation of the Evaluator interface, designed to assess the factual accuracy of AI-generated responses against provided context.
> This evaluator helps detect and reduce hallucinations in AI outputs by verifying if a given statement (claim) is logically supported by the provided context (document).

“claim”（陈述）和“document”（文档）会呈现给 AI 模型进行评估。目前有专门为此目的设计的更小、更高效的 AI 模型，例如 Bespoke 的 Minicheck；与 GPT-4 这样的旗舰模型相比，它有助于降低执行这些检查的成本。Minicheck 也可以通过 Ollama 使用。

> [!quote]- 英文原文
> The 'claim' and 'document' are presented to the AI model for evaluation.
> Smaller and more efficient AI models dedicated to this purpose are available, such as Bespoke’s Minicheck, which helps reduce the cost of performing these checks compared to flagship models like GPT-4.
> Minicheck is also available for use through Ollama.

### 用法（Usage）

使用 `FactCheckingEvaluator.builder(ChatClient.Builder)` 创建评估器。当评判者是 Bespoke Minicheck 模型时，改用 `FactCheckingEvaluator.forBespokeMinicheck(ChatClient.Builder)`：

> [!quote]- 英文原文
> Create the evaluator with `FactCheckingEvaluator.builder(ChatClient.Builder)`.
> When the judge is the Bespoke Minicheck model, use `FactCheckingEvaluator.forBespokeMinicheck(ChatClient.Builder)` instead:

```java
// a general-purpose model as the judge
FactCheckingEvaluator evaluator = FactCheckingEvaluator.builder(ChatClient.builder(chatModel)).build();

// Bespoke Minicheck as the judge
FactCheckingEvaluator minicheckEvaluator = FactCheckingEvaluator.forBespokeMinicheck(ChatClient.builder(chatModel));
```

使用 `builder(…)` 构建的评估器会使用以下提示词模板。可以在 builder 上用 `evaluationPrompt(String)` 替换它。

> [!quote]- 英文原文
> The evaluator built with `builder(…​)` uses the following prompt template.
> Replace it with `evaluationPrompt(String)` on the builder.

```text
Evaluate whether or not the following claim is supported by the provided document.
Respond with "yes" if the claim is supported, or "no" if it is not.

Document:
{document}

Claim:
{claim}
```

由 `forBespokeMinicheck(…)` 创建的评估器只发送文档和陈述，也就是 Bespoke Minicheck 训练时所使用的输入。

> [!quote]- 英文原文
> The evaluator from `forBespokeMinicheck(…​)` sends only the document and the claim, the input that Bespoke Minicheck is trained on.

`{document}` 是上下文信息：即请求的 `dataList` 中文档的文本，用行分隔符连接起来。`{claim}` 是待评估的 AI 模型响应，即请求的 `responseContent`。当评判者回答 `yes` 时，评估通过。

> [!quote]- 英文原文
> `{document}` is the context information: the text of the documents in the `dataList` of the request, joined with line separators.
> `{claim}` is the AI model’s response to be evaluated, the `responseContent` of the request.
> The evaluation passes when the judge answers `yes`.

### 示例（Example）

下面是一个示例，展示了如何将 FactCheckingEvaluator 与基于 Ollama 的 ChatModel（具体来说是 Bespoke-Minicheck 模型）一起使用：

> [!quote]- 英文原文
> Here’s an example of how to use the FactCheckingEvaluator with an Ollama-based ChatModel, specifically the Bespoke-Minicheck model:

```java
@Test
void testFactChecking() {
  // Set up the Ollama API
  OllamaApi ollamaApi = OllamaApi.builder().baseUrl("http://localhost:11434").build();

  ChatModel chatModel = OllamaChatModel.builder()
      .ollamaApi(ollamaApi)
      .options(OllamaChatOptions.builder().model("bespoke-minicheck").numPredict(2).temperature(0.0d).build())
      .build();

  // Create the FactCheckingEvaluator
  var factCheckingEvaluator = FactCheckingEvaluator.forBespokeMinicheck(ChatClient.builder(chatModel));

  // Example context and claim
  String context = "The Earth is the third planet from the Sun and the only astronomical object known to harbor life.";
  String claim = "The Earth is the fourth planet from the Sun.";

  // Create an EvaluationRequest: the context is the document, the claim is the response
  EvaluationRequest evaluationRequest = new EvaluationRequest(List.of(new Document(context)), claim);

  // Perform the evaluation
  EvaluationResponse evaluationResponse = factCheckingEvaluator.evaluate(evaluationRequest);

  assertFalse(evaluationResponse.isPass(), "The claim should not be supported by the context");

}
```

**来源**：[Evaluators](https://docs.spring.io/spring-ai/reference/evaluation/evaluators.html) · Spring AI 2.1.1 · 译于 2026-12-20
