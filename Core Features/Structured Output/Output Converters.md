---
title: 输出转换器
source: https://docs.spring.io/spring-ai/reference/structured-output/converters.html
source_title: Output Converters
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 输出转换器（Output Converters）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

高层的 [[Structured Output|`.entity(…)` API]] 构建在 `StructuredOutputConverter` 抽象之上。大多数应用从不直接使用它。当你需要以下能力时，请使用这个底层 API：

- 解析内置转换器无法处理的回答，例如被说明文字包围的 JSON；

- 生成 JSON 以外的格式，例如 YAML 或 CSV；

- 将转换器与底层的 [[Chat Models|`ChatModel`]] API 一起使用。

> [!quote]- 英文原文
> The [[Structured Output|high-level `.entity(…)` API]] is built on top of the `StructuredOutputConverter` abstraction. Most applications never use it directly. Use this lower-level API when you need to:
>
> - parse answers that the built-in converters reject, for example JSON surrounded by explanations;
>
> - produce a format other than JSON, such as YAML or CSV;
>
> - use a converter with the low-level [[Chat Models|`ChatModel`]] API.

转换器在模型调用前后都会参与。调用前，它提供格式指令，这些指令会被加入提示词。调用后，它把回答的文本转换成目标类型的实例：

> [!quote]- 英文原文
> A converter takes part before and after the model call. Before the call, it supplies format instructions that are added to the prompt. After the call, it turns the text of the answer into an instance of the target type:

![带格式指令的结构化输出](<assets/Output Converters 01.svg>)

*图 1 — 转换器向请求添加格式指令（例如 JSON schema），聊天模型按该格式以文本回答，转换器再把文本转换为 Java 对象；使用原生结构化输出时，提供方会按 schema 约束回答（Structured output with format instructions）*

> [!tip] 提示
> 格式指令只是请求模型按某种格式输出，并不能强制它如此。请将转换器与 [[Schema Validation and Self-Correction|schema 校验]] 结合使用，或者在模型支持时使用[[Provider-Native Structured Output|提供方原生结构化输出]]。

> [!quote]- 英文原文
> Format instructions ask the model for a format, but cannot force it. Combine converters with [[Schema Validation and Self-Correction|schema validation]], or use [[Provider-Native Structured Output|provider-native structured output]] where the model supports it.

转换器不会用于[[Tool Calling|工具调用]]，因为工具调用的参数本身已经是结构化的。

> [!quote]- 英文原文
> Converters are not used for [[Tool Calling|tool calling]], whose arguments are already structured.

## 结构化输出 API（Structured Output API）

`StructuredOutputConverter` 接口将 Spring 的 [`Converter<String, T>`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/core/convert/converter/Converter.html) 接口与一个 `FormatProvider` 结合在一起：

> [!quote]- 英文原文
> The `StructuredOutputConverter` interface combines the Spring [`Converter<String, T>`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/core/convert/converter/Converter.html) interface with a `FormatProvider`:

```java
public interface StructuredOutputConverter<T> extends Converter<String, T>, FormatProvider {

	String NO_JSON_SCHEMA = "";

	default String getJsonSchema() {
		return NO_JSON_SCHEMA;
	}
}

public interface FormatProvider {

	String getFormat();
}
```

- `getFormat()` 返回给模型的格式指令。

- `convert(String)` 把回答的文本转换成目标类型 `T`。

- `getJsonSchema()` 返回目标类型的 JSON schema（如果该转换器有的话）。

> [!quote]- 英文原文
> - `getFormat()` returns the format instructions for the model.
>
> - `convert(String)` turns the text of the answer into the target type `T`.
>
> - `getJsonSchema()` returns the JSON schema of the target type, if the converter has one.

例如，`MapOutputConverter` 会返回以下格式指令：

> [!quote]- 英文原文
> For example, `MapOutputConverter` returns these format instructions:

````
Your response should be in JSON format.
The data structure for the JSON should match this Java class: java.util.HashMap
Do not include any explanations, only provide a RFC8259 compliant JSON response following this format without deviation.
Remove the ```json markdown surrounding the output including the trailing "```".
````

使用底层的 `ChatModel` API 时，你需要自己把格式指令加入提示词，通常通过带 `{format}` 占位符的 [[Prompts and Templates#提示词模板（PromptTemplate）|PromptTemplate]] 来完成：

> [!quote]- 英文原文
> With the low-level `ChatModel` API, you add the format instructions to the prompt yourself, usually through a [[Prompts and Templates#提示词模板（PromptTemplate）|PromptTemplate]] with a `{format}` placeholder:

![转换器如何参与 ChatModel 调用](<assets/Output Converters 02.svg>)

*图 2 — 转换器的 `getFormat()` 提供格式指令，由 `PromptTemplate` 加入你的请求；聊天模型返回 `ChatResponse`，其文本经 `ResponseTextCleaner` 清理后由 `convert()` 转换为目标类型（How a converter takes part in a ChatModel call）*

```java
StructuredOutputConverter<ActorsFilms> converter = new BeanOutputConverter<>(ActorsFilms.class);

Prompt prompt = PromptTemplate.builder()
	.template("""
		Generate the filmography of 5 movies for {actor}.
		{format}
		""")
	.variables(Map.of("actor", "Tom Hanks", "format", converter.getFormat()))
	.build()
	.create();

String text = chatModel.call(prompt).getResult().getOutput().getText();
ActorsFilms actorsFilms = converter.convert(text);
```

调用 `.entity(…)` 时，`ChatClient` 会为你完成所有这些工作。

> [!quote]- 英文原文
> `ChatClient` does all of this for you when you call `.entity(…)`.

### getJsonSchema() 的作用（The Role of getJsonSchema()）

`getJsonSchema()` 在 2.0 中作为 `StructuredOutputConverter` 的默认方法加入，使转换器能够参与 [[Provider-Native Structured Output|`useProviderStructuredOutput()`]] 和 [[Schema Validation and Self-Correction|`validateSchema()`]]。返回目标类型的 schema（通常委托给 `BeanOutputConverter`），这两个选项就能正常工作。如果保持默认实现（不返回任何 schema），`useProviderStructuredOutput()` 会回退到格式指令，而 `validateSchema()` 会抛出 `IllegalArgumentException`。

> [!quote]- 英文原文
> Added in 2.0 as a default method of `StructuredOutputConverter`, `getJsonSchema()` lets a converter take part in [[Provider-Native Structured Output|`useProviderStructuredOutput()`]] and [[Schema Validation and Self-Correction|`validateSchema()`]]. Return the schema of your target type, typically by delegating to a `BeanOutputConverter`, and both options work. If you leave it at the default, which returns no schema, `useProviderStructuredOutput()` falls back to the format instructions, and `validateSchema()` throws an `IllegalArgumentException`.

### 可用的转换器（Available Converters）

![结构化输出转换器](<assets/Output Converters 03.svg>)

*图 3 — `StructuredOutputConverter` 结合了 `FormatProvider` 与 `Converter`。`BeanOutputConverter` 直接实现它；`MapOutputConverter` 继承 `AbstractMessageOutputConverter`，`ListOutputConverter` 继承 `AbstractConversionServiceOutputConverter`。`BeanOutputConverter` 用 `ResponseTextCleaner` 清理响应文本；默认的 `CompositeResponseTextCleaner` 依次应用 `WhitespaceCleaner`、`ThinkingTagCleaner`、`MarkdownCodeBlockCleaner`，再次应用 `WhitespaceCleaner`（The structured output converters）*

- `BeanOutputConverter<T>` 把回答转换成 Java 类、record，或由 [`ParameterizedTypeReference`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/core/ParameterizedTypeReference.html) 给出的泛型类型。它的格式指令包含该类型的 JSON schema，该 schema 依据 JSON Schema draft 2020-12 生成。它会清理回答的文本（参见[[Output Converters#清理响应（Cleaning the Response）|清理响应]]），并用 Jackson 的 `JsonMapper` 进行解析。`.entity(Class)` 和 `.entity(ParameterizedTypeReference)` 使用的就是这个转换器。

- `MapOutputConverter` 把回答转换成 `Map<String, Object>`。它继承自 `AbstractMessageOutputConverter`，后者使用 Spring 的 [`MessageConverter`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/messaging/converter/MessageConverter.html) 来解析文本。

- `ListOutputConverter` 把以逗号分隔的回答转换成 `List<String>`。它继承自 `AbstractConversionServiceOutputConverter`，后者使用 Spring 的 [`ConversionService`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/core/convert/ConversionService.html) 来转换文本。

> [!quote]- 英文原文
> - `BeanOutputConverter<T>` converts the answer into a Java class, a record or a generic type given as a [`ParameterizedTypeReference`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/core/ParameterizedTypeReference.html). Its format instructions contain a JSON schema of the type, generated according to JSON Schema draft 2020-12. It cleans the text of the answer, see [[Output Converters#清理响应（Cleaning the Response）|Cleaning the Response]], and parses it with a Jackson `JsonMapper`. This is the converter that `.entity(Class)` and `.entity(ParameterizedTypeReference)` use.
>
> - `MapOutputConverter` converts the answer into a `Map<String, Object>`. It extends `AbstractMessageOutputConverter`, which parses the text with a Spring [`MessageConverter`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/messaging/converter/MessageConverter.html).
>
> - `ListOutputConverter` converts a comma-separated answer into a `List<String>`. It extends `AbstractConversionServiceOutputConverter`, which converts the text with a Spring [`ConversionService`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/core/convert/ConversionService.html).

## 清理响应（Cleaning the Response）

模型经常会在被要求输出的 JSON 前后添加一些内容：Markdown 代码围栏，或者思考模型的推理过程。在 `BeanOutputConverter` 解析回答之前，它会先让文本经过一个 `ResponseTextCleaner`。默认清理器按以下顺序执行：

1. `WhitespaceCleaner` 去除首尾空白。

2. `ThinkingTagCleaner` 移除推理块，例如 `<thinking>…</thinking>`（Amazon Nova）、`<think>…</think>`（Qwen）和 `<reasoning>…</reasoning>`。

3. `MarkdownCodeBlockCleaner` 移除包围整个回答的代码围栏，例如 ` ```json `。

4. `WhitespaceCleaner` 再次去除结果的首尾空白。

> [!quote]- 英文原文
> Models often add something around the JSON they were asked for: a markdown code fence, or the reasoning of a thinking model. Before `BeanOutputConverter` parses the answer, it passes the text through a `ResponseTextCleaner`. The default cleaner applies, in this order:
>
> 1. `WhitespaceCleaner` trims leading and trailing whitespace.
>
> 2. `ThinkingTagCleaner` removes reasoning blocks, such as `<thinking>…</thinking>` (Amazon Nova), `<think>…</think>` (Qwen) and `<reasoning>…</reasoning>`.
>
> 3. `MarkdownCodeBlockCleaner` removes a code fence, such as ` ```json `, that surrounds the whole answer.
>
> 4. `WhitespaceCleaner` trims the result again.

要改变清理行为，请将自己的清理器连同可选的 `JsonMapper` 一起传给 `BeanOutputConverter` 构造函数。`ResponseTextCleaner` 只有一个方法 `clean(String)`，因此用 lambda 即可；而 `CompositeResponseTextCleaner` 可以串联多个清理器。自定义清理器会替换默认清理器，所以请把仍然需要的默认步骤加进去。

> [!quote]- 英文原文
> To change the cleaning, pass your own cleaner to the `BeanOutputConverter` constructor, together with an optional `JsonMapper`. `ResponseTextCleaner` has a single method, `clean(String)`, so a lambda will do, and `CompositeResponseTextCleaner` chains several cleaners. A custom cleaner replaces the default one, so add the default steps you still want.

## 使用转换器（Using Converters）

以下各节分别展示每种转换器在 `ChatClient` API 和底层 `ChatModel` API 中的用法。示例使用下面这个 record：

> [!quote]- 英文原文
> The following sections show each converter with the `ChatClient` API and with the low-level `ChatModel` API. The examples use this record:

```java
record ActorsFilms(String actor, List<String> movies) {
}
```

### Bean 输出转换器（Bean Output Converter）

使用 `ChatClient`：

> [!quote]- 英文原文
> With `ChatClient`:

```java
ActorsFilms actorsFilms = ChatClient.create(chatModel).prompt()
	.user(u -> u.text("Generate the filmography of 5 movies for {actor}.")
		.param("actor", "Tom Hanks"))
	.call()
	.entity(ActorsFilms.class);
```

使用 `ChatModel`：

> [!quote]- 英文原文
> With `ChatModel`:

```java
BeanOutputConverter<ActorsFilms> converter = new BeanOutputConverter<>(ActorsFilms.class);

Prompt prompt = PromptTemplate.builder()
	.template("""
		Generate the filmography of 5 movies for {actor}.
		{format}
		""")
	.variables(Map.of("actor", "Tom Hanks", "format", converter.getFormat()))
	.build()
	.create();

ActorsFilms actorsFilms = converter.convert(chatModel.call(prompt).getResult().getOutput().getText());
```

#### 生成 schema 中的属性顺序（Property Ordering in the Generated Schema）

`BeanOutputConverter` 在生成 schema 时会遵循 Jackson 的 `@JsonPropertyOrder` 注解，无论是 record 还是类：

> [!quote]- 英文原文
> `BeanOutputConverter` respects the Jackson `@JsonPropertyOrder` annotation when it generates the schema, for records and for classes:

```java
@JsonPropertyOrder({"actor", "movies"})
record ActorsFilms(String actor, List<String> movies) {
}
```

#### 泛型（Generic Types）

对于泛型目标类型（例如 record 列表），请使用 `ParameterizedTypeReference`。使用 `ChatClient`：

> [!quote]- 英文原文
> Use a `ParameterizedTypeReference` for generic target types, such as a list of records. With `ChatClient`:

```java
List<ActorsFilms> actorsFilms = ChatClient.create(chatModel).prompt()
	.user("Generate the filmography of 5 movies for Tom Hanks and Bill Murray.")
	.call()
	.entity(new ParameterizedTypeReference<List<ActorsFilms>>() {});
```

使用 `ChatModel` 时，把相同的类型传给转换器：

> [!quote]- 英文原文
> With `ChatModel`, pass the same type to the converter:

```java
BeanOutputConverter<List<ActorsFilms>> converter =
	new BeanOutputConverter<>(new ParameterizedTypeReference<List<ActorsFilms>>() {});
```

其余部分与上一个示例相同。

> [!quote]- 英文原文
> The rest is the same as in the previous example.

### Map 输出转换器（Map Output Converter）

使用 `ChatClient`：

> [!quote]- 英文原文
> With `ChatClient`:

```java
Map<String, Object> result = ChatClient.create(chatModel).prompt()
	.user("Provide an array of the numbers from 1 to 9 under the key 'numbers'.")
	.call()
	.entity(new MapOutputConverter());
```

使用 `ChatModel`：

> [!quote]- 英文原文
> With `ChatModel`:

```java
MapOutputConverter converter = new MapOutputConverter();

Prompt prompt = PromptTemplate.builder()
	.template("""
		Provide an array of the numbers from 1 to 9 under the key 'numbers'.
		{format}
		""")
	.variables(Map.of("format", converter.getFormat()))
	.build()
	.create();

Map<String, Object> result = converter.convert(chatModel.call(prompt).getResult().getOutput().getText());
```

`.entity(new ParameterizedTypeReference<Map<String, Object>>() {})` 也会返回一个 map，但走的是 `BeanOutputConverter`，其格式指令中包含 JSON schema。

> [!quote]- 英文原文
> `.entity(new ParameterizedTypeReference<Map<String, Object>>() {})` also returns a map, but through `BeanOutputConverter`, with a JSON schema in the format instructions.

### List 输出转换器（List Output Converter）

使用 `ChatClient`：

> [!quote]- 英文原文
> With `ChatClient`:

```java
List<String> flavors = ChatClient.create(chatModel).prompt()
	.user(u -> u.text("List five {subject}.")
		.param("subject", "ice cream flavors"))
	.call()
	.entity(new ListOutputConverter());
```

使用 `ChatModel`：

> [!quote]- 英文原文
> With `ChatModel`:

```java
ListOutputConverter converter = new ListOutputConverter();

Prompt prompt = PromptTemplate.builder()
	.template("""
		List five {subject}.
		{format}
		""")
	.variables(Map.of("subject", "ice cream flavors", "format", converter.getFormat()))
	.build()
	.create();

List<String> flavors = converter.convert(chatModel.call(prompt).getResult().getOutput().getText());
```

## 自定义清理与自定义转换器（Custom Cleaning and Custom Converters）

### 从普通文本中提取 JSON（Extracting JSON from Prose）

默认清理器只在代码围栏包围整个回答时才将其移除。当模型在 JSON 前后写下说明文字时，回答仍然无法解析：

> [!quote]- 英文原文
> The default cleaner removes a code fence only when the fence surrounds the whole answer. When the model writes an explanation before or after the JSON, the answer still fails to parse:

````text
Here's the filmography:
```json
{ "actor": "Tom Hanks", "movies": ["Forrest Gump", "Cast Away"] }
```
````

自定义清理器可以截取出 JSON 对象。下面这个清理器保留了移除推理块的步骤，然后截取从第一个 `{` 到最后一个 `}` 的文本：

> [!quote]- 英文原文
> A custom cleaner can cut out the JSON object. This one keeps the removal of reasoning blocks, then takes the text from the first `{` to the last `}`:

```java
ResponseTextCleaner extractJson = text -> {
	if (text == null) {
		return null;
	}
	int start = text.indexOf('{');
	int end = text.lastIndexOf('}');
	return (start >= 0 && end > start) ? text.substring(start, end + 1) : text;
};

BeanOutputConverter<ActorsFilms> converter = new BeanOutputConverter<>(ActorsFilms.class, null,
		CompositeResponseTextCleaner.builder()
			.addCleaner(new ThinkingTagCleaner())
			.addCleaner(extractJson)
			.build());

ActorsFilms films = chatClient.prompt()
	.user("Generate the filmography for a random actor.")
	.call()
	.entity(converter);
```

这个转换器仍然是 `BeanOutputConverter`，因此它仍然拥有 JSON schema，[[Schema Validation and Self-Correction|`validateSchema()`]] 和 [[Provider-Native Structured Output|`useProviderStructuredOutput()`]] 也像使用 `.entity(ActorsFilms.class)` 时一样工作。

> [!quote]- 英文原文
> The converter is still a `BeanOutputConverter`, so it still has a JSON schema, and [[Schema Validation and Self-Correction|`validateSchema()`]] and [[Provider-Native Structured Output|`useProviderStructuredOutput()`]] work as with `.entity(ActorsFilms.class)`.

### 编写转换器（Writing a Converter）

如果要改变的不仅仅是清理逻辑，请实现 `StructuredOutputConverter`，并把保留的部分委托给 `BeanOutputConverter`。同时也要委托 `getJsonSchema()`，这样两个选项才能继续工作，参见 [[Output Converters#getJsonSchema() 的作用（The Role of getJsonSchema()）|`getJsonSchema()` 的作用]]：

> [!quote]- 英文原文
> To change more than the cleaning, implement `StructuredOutputConverter` and delegate to a `BeanOutputConverter` for the parts you keep. Delegate `getJsonSchema()` as well, so that both options keep working, see [[Output Converters#getJsonSchema() 的作用（The Role of getJsonSchema()）|The Role of `getJsonSchema()`]]:

```java
public class AuditingOutputConverter<T> implements StructuredOutputConverter<T> {

	private static final Logger logger = LoggerFactory.getLogger(AuditingOutputConverter.class);

	private final BeanOutputConverter<T> delegate;

	public AuditingOutputConverter(Class<T> type) {
		this.delegate = new BeanOutputConverter<>(type);
	}

	@Override
	public String getFormat() {
		return this.delegate.getFormat();
	}

	@Override
	public String getJsonSchema() {
		return this.delegate.getJsonSchema();
	}

	@Override
	public T convert(String text) {
		logger.debug("Model answer: {}", text);
		return this.delegate.convert(text);
	}
}
```

### 非 JSON 格式（Non-JSON Formats）

对于 JSON 以外的格式，例如用于配置的 YAML 或用于提取数据的 CSV，请从头实现 `StructuredOutputConverter`：编写你自己的 `getFormat()` 指令和你自己的 `convert(…)` 解析器。让 `getJsonSchema()` 保持默认实现：仅靠格式指令就能引导模型，即使你调用 `useProviderStructuredOutput()` 也是如此。不要对这样的转换器调用 `validateSchema()`，因为缺少 schema 时它会抛出 `IllegalArgumentException`。

> [!quote]- 英文原文
> For formats other than JSON, such as YAML for configuration or CSV for extracted data, implement `StructuredOutputConverter` from scratch: write your own `getFormat()` instructions and your own `convert(…)` parser. Leave `getJsonSchema()` at its default: the format instructions alone guide the model, also when you call `useProviderStructuredOutput()`. Do not call `validateSchema()` with such a converter, because without a schema it throws an `IllegalArgumentException`.

**来源**：[Output Converters](https://docs.spring.io/spring-ai/reference/structured-output/converters.html) · Spring AI 2.1.1 · 译于 2026-12-20
