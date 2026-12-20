---
title: Transformers (ONNX) 嵌入
source: https://docs.spring.io/spring-ai/reference/integrations/models/transformers.html
source_title: Transformers (ONNX) Embeddings
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# Transformers (ONNX) 嵌入（Transformers (ONNX) Embeddings）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

`TransformersEmbeddingModel` 是一个 `EmbeddingModel` 实现，它使用选定的[句子变换器](https://www.sbert.net/)在本地计算[句子嵌入](https://sbert.net/examples/sentence_transformer/applications/computing-embeddings/README.html)。

> [!quote]- 英文原文
> The `TransformersEmbeddingModel` is an `EmbeddingModel` implementation that locally computes [sentence embeddings](https://sbert.net/examples/sentence_transformer/applications/computing-embeddings/README.html) using a selected [sentence transformer](https://www.sbert.net/).

你可以使用任何 [HuggingFace 嵌入模型](https://huggingface.co/spaces/mteb/leaderboard)。

> [!quote]- 英文原文
> You can use any [HuggingFace Embedding model](https://huggingface.co/spaces/mteb/leaderboard).

它使用[预训练](https://www.sbert.net/docs/pretrained_models.html)的 Transformer 模型，并将这些模型序列化为 [Open Neural Network Exchange (ONNX)](https://onnx.ai/) 格式。

> [!quote]- 英文原文
> It uses [pre-trained](https://www.sbert.net/docs/pretrained_models.html) transformer models, serialized into the [Open Neural Network Exchange (ONNX)](https://onnx.ai/) format.

它使用 [Deep Java Library](https://djl.ai/) 和 Microsoft [ONNX Java Runtime](https://onnxruntime.ai/docs/get-started/with-java.html) 库在 Java 中运行 ONNX 模型并计算嵌入。

> [!quote]- 英文原文
> The [Deep Java Library](https://djl.ai/) and the Microsoft [ONNX Java Runtime](https://onnxruntime.ai/docs/get-started/with-java.html) libraries are applied to run the ONNX models and compute the embeddings in Java.

## 前提条件（Prerequisites）

要在 Java 中运行，我们需要**将 Tokenizer 和 Transformer 模型序列化**为 `ONNX` 格式。

> [!quote]- 英文原文
> To run things in Java, we need to **serialize the Tokenizer and the Transformer Model** into `ONNX` format.

使用 optimum-cli 序列化——实现这一点的一种快捷方法是使用 [optimum-cli](https://huggingface.co/docs/optimum/exporters/onnx/usage_guides/export_a_model#exporting-a-model-to-onnx-using-the-cli) 命令行工具。下面的代码片段会准备一个 Python 虚拟环境，安装所需的软件包，并使用 `optimum-cli` 序列化（例如导出）指定的模型：

> [!quote]- 英文原文
> Serialize with optimum-cli - One, quick, way to achieve this, is to use the [optimum-cli](https://huggingface.co/docs/optimum/exporters/onnx/usage_guides/export_a_model#exporting-a-model-to-onnx-using-the-cli) command line tool. The following snippet prepares a python virtual environment, installs the required packages and serializes (e.g. exports) the specified model using `optimum-cli` :

```bash
python3 -m venv venv
source ./venv/bin/activate
(venv) pip install --upgrade pip
(venv) pip install optimum onnx onnxruntime sentence-transformers
(venv) optimum-cli export onnx --model sentence-transformers/all-MiniLM-L6-v2 onnx-output-folder
```

该代码片段会把 [sentence-transformers/all-MiniLM-L6-v2](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2) Transformer 导出到 `onnx-output-folder` 文件夹中。该文件夹包含嵌入模型所使用的 `tokenizer.json` 和 `model.onnx` 文件。

> [!quote]- 英文原文
> The snippet exports the [sentence-transformers/all-MiniLM-L6-v2](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2) transformer into the `onnx-output-folder` folder. The latter includes the `tokenizer.json` and `model.onnx` files used by the embedding model.

除了 all-MiniLM-L6-v2，你也可以选择任何 Hugging Face Transformer 标识符，或者提供直接的文件路径。

> [!quote]- 英文原文
> In place of the all-MiniLM-L6-v2 you can pick any huggingface transformer identifier or provide direct file path.

## 自动配置（Auto-configuration）

Spring AI 为 ONNX Transformer 嵌入模型提供了 Spring Boot 自动配置。要启用它，请将以下依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> Spring AI provides Spring Boot auto-configuration for the ONNX Transformer Embedding Model. To enable it add the following dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-transformers</artifactId>
</dependency>
```

或者添加到你的 Gradle `build.gradle` 构建文件中。

> [!quote]- 英文原文
> or to your Gradle `build.gradle` build file.

```groovy
dependencies {
    implementation 'org.springframework.ai:spring-ai-starter-model-transformers'
}
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。请参阅[[Project Setup#构件仓库（Artifact Repositories）|制品仓库]]一节，将这些仓库添加到你的构建系统中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.
> Refer to the [[Project Setup#构件仓库（Artifact Repositories）|Artifact Repositories]] section to add these repositories to your build system.

要进行配置，请使用 `spring.ai.embedding.transformer.*` 属性。

> [!quote]- 英文原文
> To configure it, use the `spring.ai.embedding.transformer.*` properties.

例如，将以下内容添加到你的 *application.properties* 文件中，以使用 [intfloat/e5-small-v2](https://huggingface.co/intfloat/e5-small-v2) 文本嵌入模型配置该客户端：

> [!quote]- 英文原文
> For example, add this to your *application.properties* file to configure the client with the [intfloat/e5-small-v2](https://huggingface.co/intfloat/e5-small-v2) text embedding model:

```
spring.ai.embedding.transformer.onnx.model-uri=https://huggingface.co/intfloat/e5-small-v2/resolve/main/model.onnx
spring.ai.embedding.transformer.tokenizer.uri=https://huggingface.co/intfloat/e5-small-v2/raw/main/tokenizer.json
```

支持的属性完整列表如下：

> [!quote]- 英文原文
> The complete list of supported properties are:

### 嵌入属性（Embedding Properties）

> [!note] 说明
> 嵌入自动配置的启用与禁用，现在通过带 `spring.ai.model.embedding` 前缀的顶层属性来配置。
>
> 要启用，请设置 `spring.ai.model.embedding=transformers`（默认已启用）。
>
> 要禁用，请设置 `spring.ai.model.embedding=none`（或任何与 transformers 不匹配的值）。
>
> 这一变更的目的是允许配置多个模型。

> [!quote]- 英文原文
> Enabling and disabling of the embedding auto-configurations are now configured via top level properties with the prefix `spring.ai.model.embedding`.
>
> To enable, spring.ai.model.embedding=transformers (It is enabled by default)
>
> To disable, spring.ai.model.embedding=none (or any value which doesn’t match transformers)
>
> This change is done to allow configuration of multiple models.

| 属性 | 描述 | 默认值 |
| --- | --- | --- |
| `spring.ai.model.embedding` | 启用 Transformer 嵌入模型。 | transformers |
| `spring.ai.embedding.transformer.tokenizer.uri` | 由 ONNX 引擎创建的预训练 HuggingFaceTokenizer 的 URI（例如 tokenizer.json）。 | 从 Spring AI GitHub 仓库下载的 `all-MiniLM-L6-v2` 的 `tokenizer.json` |
| `spring.ai.embedding.transformer.tokenizer.options` | HuggingFaceTokenizer 的选项，例如 ‘addSpecialTokens’、‘modelMaxLength’、‘truncation’、‘padding’、‘maxLength’、‘stride’、‘padToMultipleOf’。留空则回退到默认值。 | empty |
| `spring.ai.embedding.transformer.cache.enabled` | 启用远程 Resource 缓存。 | true |
| `spring.ai.embedding.transformer.cache.directory` | 用于缓存远程资源（例如 ONNX 模型）的目录路径。 | 每次启动时新建的临时目录 |
| `spring.ai.embedding.transformer.onnx.model-uri` | 已有的预训练 ONNX 模型。 | 从 Spring AI GitHub 仓库下载的 `all-MiniLM-L6-v2` 的 `model.onnx` |
| `spring.ai.embedding.transformer.onnx.model-output-name` | ONNX 模型的输出节点名称，我们将用它进行嵌入计算。 | last_hidden_state |
| `spring.ai.embedding.transformer.onnx.gpu-device-id` | 要在其上执行的 GPU 设备 ID。仅当 >= 0 时适用，否则忽略。（需要额外的 onnxruntime_gpu 依赖） | -1 |
| `spring.ai.embedding.transformer.metadata-mode` | 指定将使用 Documents 内容的哪些部分以及元数据来计算嵌入。 | NONE |

> [!quote]- 英文原文
> | Property | Description | Default |
> | --- | --- | --- |
> | spring.ai.model.embedding | Enable the Transformer Embedding model. | transformers |
> | spring.ai.embedding.transformer.tokenizer.uri | URI of a pre-trained HuggingFaceTokenizer created by the ONNX engine (e.g. tokenizer.json). | The `all-MiniLM-L6-v2` `tokenizer.json`, downloaded from the Spring AI GitHub repository |
> | spring.ai.embedding.transformer.tokenizer.options | HuggingFaceTokenizer options such as ‘addSpecialTokens’, ‘modelMaxLength’, ‘truncation’, ‘padding’, ‘maxLength’, ‘stride’, ‘padToMultipleOf’. Leave empty to fallback to the defaults. | empty |
> | spring.ai.embedding.transformer.cache.enabled | Enable remote Resource caching. | true |
> | spring.ai.embedding.transformer.cache.directory | Directory path to cache remote resources, such as the ONNX models | A new temporary directory, created on each start |
> | spring.ai.embedding.transformer.onnx.model-uri | Existing, pre-trained ONNX model. | The `all-MiniLM-L6-v2` `model.onnx`, downloaded from the Spring AI GitHub repository |
> | spring.ai.embedding.transformer.onnx.model-output-name | The ONNX model’s output node name, which we’ll use for embedding calculation. | last_hidden_state |
> | spring.ai.embedding.transformer.onnx.gpu-device-id | The GPU device ID to execute on. Only applicable if >= 0. Ignored otherwise.(Requires additional onnxruntime_gpu dependency) | -1 |
> | spring.ai.embedding.transformer.metadata-mode | Specifies what parts of the Documents content and metadata will be used for computing the embeddings. | NONE |

### 错误与特殊情况（Errors and special cases）

> [!note] 说明
> 如果你看到类似 `Caused by: ai.onnxruntime.OrtException: Supplied array is ragged,..` 的错误，还需要在 `application.properties` 中启用 tokenizer 填充（padding），如下所示：

```
spring.ai.embedding.transformer.tokenizer.options.padding=true
```

> [!quote]- 英文原文
> If you see an error like `Caused by: ai.onnxruntime.OrtException: Supplied array is ragged,..`, you need to also enable the tokenizer padding in `application.properties` as follows:

> [!note] 说明
> 如果你遇到类似 `The generative output names don’t contain expected: last_hidden_state. Consider one of the available model outputs: token_embeddings, …​.` 的错误，需要根据你的模型将模型输出名称设置为正确的值。可参考错误消息中列出的名称。例如：

```
spring.ai.embedding.transformer.onnx.model-output-name=token_embeddings
```

> [!quote]- 英文原文
> If you get an error like `The generative output names don’t contain expected: last_hidden_state. Consider one of the available model outputs: token_embeddings, …​.`, you need to set the model output name to a correct value per your models. Consider the names listed in the error message. For example:

> [!note] 说明
> 如果你遇到类似 `ai.onnxruntime.OrtException: Error code - ORT_FAIL - message: Deserialize tensor onnx::MatMul_10319 failed.GetFileLength for ./model.onnx_data failed:Invalid fd was supplied: -1` 的错误，说明你的模型大于 2GB，并被序列化为两个文件：`model.onnx` 和 `model.onnx_data`。
>
> `model.onnx_data` 被称为[外部数据](https://onnx.ai/onnx/repo-docs/ExternalData.html#external-data)，它应当与 `model.onnx` 位于同一目录下。
>
> 目前唯一的变通方法是将较大的 `model.onnx_data` 复制到你运行 Boot 应用的文件夹中。

> [!quote]- 英文原文
> If you get an error like `ai.onnxruntime.OrtException: Error code - ORT_FAIL - message: Deserialize tensor onnx::MatMul_10319 failed.GetFileLength for ./model.onnx_data failed:Invalid fd was supplied: -1`, that means that you model is larger than 2GB and is serialized in two files: `model.onnx` and `model.onnx_data`.
>
> The `model.onnx_data` is called [External Data](https://onnx.ai/onnx/repo-docs/ExternalData.html#external-data) and is expected to be under the same directory of the `model.onnx`.
>
> Currently the only workaround is to copy the large `model.onnx_data` in the folder you run your Boot application.

> [!note] 说明
> 如果你遇到类似 `ai.onnxruntime.OrtException: Error code - ORT_EP_FAIL - message: Failed to find CUDA shared provider` 的错误，说明你正在使用 GPU 参数 `spring.ai.embedding.transformer.onnx.gpu-device-id`，但缺少 onnxruntime_gpu 依赖。
>
> 请根据 CUDA 版本选择相应的 onnxruntime_gpu 版本（[ONNX Java Runtime](https://onnxruntime.ai/docs/get-started/with-java.html)）。

```xml
<dependency>
    <groupId>com.microsoft.onnxruntime</groupId>
    <artifactId>onnxruntime_gpu</artifactId>
</dependency>
```

> [!quote]- 英文原文
> If you get an error like `ai.onnxruntime.OrtException: Error code - ORT_EP_FAIL - message: Failed to find CUDA shared provider`, that means that you are using the GPU parameters `spring.ai.embedding.transformer.onnx.gpu-device-id` , but the onnxruntime_gpu dependency are missing.
>
> Please select the appropriate onnxruntime_gpu version based on the CUDA version([ONNX Java Runtime](https://onnxruntime.ai/docs/get-started/with-java.html)).

## 手动配置（Manual Configuration）

如果你不使用 Spring Boot，可以手动配置 Onnx Transformers 嵌入模型。为此，请将 `spring-ai-transformers` 依赖添加到项目的 Maven `pom.xml` 文件中：

> [!quote]- 英文原文
> If you are not using Spring Boot, you can manually configure the Onnx Transformers Embedding Model. For this add the `spring-ai-transformers` dependency to your project’s Maven `pom.xml` file:

```xml
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-transformers</artifactId>
</dependency>
```

> [!tip] 提示
> 请参阅[[Project Setup#依赖管理（Dependency Management）|依赖管理]]一节，将 Spring AI BOM 添加到你的构建文件中。

> [!quote]- 英文原文
> Refer to the [[Project Setup#依赖管理（Dependency Management）|Dependency Management]] section to add the Spring AI BOM to your build file.

然后创建一个新的 `TransformersEmbeddingModel` 实例，并使用 `setTokenizerResource(tokenizerJsonUri)` 和 `setModelResource(modelOnnxUri)` 方法设置导出的 `tokenizer.json` 和 `model.onnx` 文件的 URI。（支持 `classpath:`、`file:` 或 `https:` URI 方案。）

> [!quote]- 英文原文
> then create a new `TransformersEmbeddingModel` instance and use the `setTokenizerResource(tokenizerJsonUri)` and `setModelResource(modelOnnxUri)` methods to set the URIs of the exported `tokenizer.json` and `model.onnx` files. (`classpath:`, `file:` or `https:` URI schemas are supported).

如果未显式设置模型，`TransformersEmbeddingModel` 默认使用 [sentence-transformers/all-MiniLM-L6-v2](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2)：

|  |  |
| --- | --- |
| 维度 | 384 |
| 平均性能 | 58.80 |
| 速度 | 14200 句/秒 |
| 大小 | 80MB |

> [!quote]- 英文原文
> If the model is not explicitly set, `TransformersEmbeddingModel` defaults to [sentence-transformers/all-MiniLM-L6-v2](https://huggingface.co/sentence-transformers/all-MiniLM-L6-v2):
>
> |  |  |
> | --- | --- |
> | Dimensions | 384 |
> | Avg. performance | 58.80 |
> | Speed | 14200 sentences/sec |
> | Size | 80MB |

下面的代码片段演示了如何手动使用 `TransformersEmbeddingModel`：

> [!quote]- 英文原文
> The following snippet illustrates how to use the `TransformersEmbeddingModel` manually:

```java
TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel();

// (optional) defaults to the all-MiniLM-L6-v2 tokenizer in the Spring AI GitHub repository
embeddingModel.setTokenizerResource("classpath:/onnx/all-MiniLM-L6-v2/tokenizer.json");

// (optional) defaults to the all-MiniLM-L6-v2 model in the Spring AI GitHub repository
embeddingModel.setModelResource("classpath:/onnx/all-MiniLM-L6-v2/model.onnx");

// (optional) defaults to a new temporary directory
// Only the http/https resources are cached by default.
embeddingModel.setResourceCacheDirectory("/tmp/onnx-zoo");

// (optional) Set the tokenizer padding if you see an errors like:
// "ai.onnxruntime.OrtException: Supplied array is ragged, ..."
embeddingModel.setTokenizerOptions(Map.of("padding", "true"));

embeddingModel.afterPropertiesSet();

List<float[]> embeddings = embeddingModel.embed(List.of("Hello world", "World is big"));
```

> [!note] 说明
> 如果你手动创建 `TransformersEmbeddingModel` 实例，必须在设置属性之后、使用客户端之前调用 `afterPropertiesSet()` 方法。

> [!quote]- 英文原文
> If you create an instance of `TransformersEmbeddingModel` manually, you must call the `afterPropertiesSet()` method after setting the properties and before using the client.

第一次调用 `embed()` 时会下载较大的 ONNX 模型并缓存到本地文件系统。因此，第一次调用可能比平时更耗时。使用 `#setResourceCacheDirectory(<path>)` 方法设置存储 ONNX 模型的本地文件夹。默认缓存文件夹是每次启动时新建的临时目录，所以每次重启后模型都会重新下载。请设置一个固定的缓存目录（`spring.ai.embedding.transformer.cache.directory`），以保留已下载的文件。

> [!quote]- 英文原文
> The first `embed()` call downloads the large ONNX model and caches it on the local file system. Therefore, the first call might take longer than usual. Use the `#setResourceCacheDirectory(<path>)` method to set the local folder where the ONNX models as stored. The default cache folder is a new temporary directory, created on each start, so the model is downloaded again after every restart. Set a fixed cache directory (`spring.ai.embedding.transformer.cache.directory`) to keep the downloaded files.

将 TransformersEmbeddingModel 创建为 `Bean` 更方便（也更推荐）。这样就不必手动调用 `afterPropertiesSet()`。

> [!quote]- 英文原文
> It is more convenient (and preferred) to create the TransformersEmbeddingModel as a `Bean`. Then you don’t have to call the `afterPropertiesSet()` manually.

```java
@Bean
public EmbeddingModel embeddingModel() {
   return new TransformersEmbeddingModel();
}
```

**来源**：[Transformers (ONNX) Embeddings](https://docs.spring.io/spring-ai/reference/integrations/models/transformers.html) · Spring AI 2.1.1 · 译于 2026-12-20
