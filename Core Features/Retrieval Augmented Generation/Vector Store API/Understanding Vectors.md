---
title: 理解向量
source: https://docs.spring.io/spring-ai/reference/rag/vector-store/vectors.html
source_title: Understanding Vectors
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 理解向量（Understanding Vectors）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

![二维笛卡尔坐标系中的向量](<assets/Understanding Vectors 01.png>)

*图 1 — 二维笛卡尔坐标系中的向量（vector 2d coordinates）*

向量既有维度，也有方向。例如，下图描绘了笛卡尔坐标系中的一个二维向量 $\vec{a}$，它被画成一个箭头。

> [!quote]- 英文原文
> Vectors have dimensionality and a direction. For example, the following image depicts a two-dimensional vector $\vec{a}$ in the cartesian coordinate system pictured as an arrow.

向量 $\vec{a}$ 的箭头端点位于点 $(a_1, a_2)$。其 **x** 坐标值为 $a_1$，**y** 坐标值为 $a_2$。这些坐标也称为向量的分量。

> [!quote]- 英文原文
> The head of the vector $\vec{a}$ is at the point $(a_1, a_2)$. The **x** coordinate value is $a_1$ and the **y** coordinate value is $a_2$. The coordinates are also referred to as the components of the vector.

## 相似度（Similarity）

可以使用多种数学公式来判断两个向量是否相似。其中最直观、最容易可视化理解的是余弦相似度。请看下面的图片，它们展示了三组图形：

> [!quote]- 英文原文
> Several mathematical formulas can be used to determine if two vectors are similar. One of the most intuitive to visualize and understand is cosine similarity. Consider the following images that show three sets of graphs:

![三组向量相似度示意图](<assets/Understanding Vectors 02.png>)

*图 2 — 三组向量相似度示意图（vector similarity）*

如第一幅图所示，当向量 $\vec{A}$ 和 $\vec{B}$ 的指向彼此接近时，它们被视为相似。当它们彼此垂直时被视为不相关，当它们背向彼此指向相反方向时则被视为相反。

> [!quote]- 英文原文
> The vectors $\vec{A}$ and $\vec{B}$ are considered similar, when they are pointing close to each other, as in the first diagram. The vectors are considered unrelated when pointing perpendicular to each other and opposite when they point away from each other.

它们之间的夹角 $\theta$ 是衡量其相似程度的一个很好的指标。如何计算夹角 $\theta$ 呢？

> [!quote]- 英文原文
> The angle between them, $\theta$, is a good measure of their similarity. How can the angle $\theta$ be computed?

![直角三角形示意图](<assets/Understanding Vectors 03.png>)

*图 3 — 勾股定理中的直角三角形（pythagorean triangle）*

我们都很熟悉[勾股定理](https://en.wikipedia.org/wiki/Pythagorean_theorem#History)。

> [!quote]- 英文原文
> We are all familiar with the [Pythagorean Theorem](https://en.wikipedia.org/wiki/Pythagorean_theorem#History).

当 **a** 和 **b** 之间的夹角不是 90 度时，又该如何呢？

> [!quote]- 英文原文
> What about when the angle between **a** and **b** is not 90 degrees?

这时就要用到[余弦定理](https://en.wikipedia.org/wiki/Law_of_cosines)。

> [!quote]- 英文原文
> Enter the [Law of cosines](https://en.wikipedia.org/wiki/Law_of_cosines).

**余弦定理**

$$a^2 + b^2 - 2ab\cos\theta = c^2$$

> [!quote]- 英文原文
> **Law of Cosines**
>
> $$a^2 + b^2 - 2ab\cos\theta = c^2$$

下图以向量图的形式展示了这一方法：

> [!quote]- 英文原文
> The following image shows this approach as a vector diagram:

![余弦定理的向量示意图](<assets/Understanding Vectors 04.png>)

*图 4 — 用向量图表示的余弦定理（lawofcosines）*

该向量的模由其分量定义如下：

> [!quote]- 英文原文
> The magnitude of this vector is defined in terms of its components as:

**模长**

$$\vec{A}\cdot\vec{A} = ||\vec{A}||^2 = A_1^2 + A_2^2$$

> [!quote]- 英文原文
> **Magnitude**
>
> $$\vec{A}\cdot\vec{A} = ||\vec{A}||^2 = A_1^2 + A_2^2$$

两个向量 $\vec{A}$ 和 $\vec{B}$ 的点积由其分量定义如下：

> [!quote]- 英文原文
> The dot product between two vectors $\vec{A}$ and $\vec{B}$ is defined in terms of its components as:

**点积**

$$\vec{A}\cdot\vec{B} = A_1B_1 + A_2B_2$$

> [!quote]- 英文原文
> **Dot Product**
>
> $$\vec{A}\cdot\vec{B} = A_1B_1 + A_2B_2$$

用向量模长和点积重写余弦定理，可以得到：

> [!quote]- 英文原文
> Rewriting the Law of Cosines with vector magnitudes and dot products gives the following:

**向量形式的余弦定理**

$$||\vec{A}||^2 + ||\vec{B}||^2 - 2||\vec{A}||||\vec{B}||\cos\theta = ||\vec{C}||^2$$

> [!quote]- 英文原文
> **Law of Cosines in Vector form**
>
> $$||\vec{A}||^2 + ||\vec{B}||^2 - 2||\vec{A}||||\vec{B}||\cos\theta = ||\vec{C}||^2$$

将 $||\vec{C}||^2$ 替换为 $||\vec{B} - \vec{A}||^2$，可得：

> [!quote]- 英文原文
> Replacing $||\vec{C}||^2$ with $||\vec{B} - \vec{A}||^2$ gives the following:

**仅用 $\vec{A}$ 和 $\vec{B}$ 表示的向量形式余弦定理**

$$||\vec{A}||^2 + ||\vec{B}||^2 - 2||\vec{A}||||\vec{B}||\cos\theta = ||\vec{B} - \vec{A}||^2$$

> [!quote]- 英文原文
> **Law of Cosines in Vector form only in terms of $\vec{A}$ and $\vec{B}$**
>
> $$||\vec{A}||^2 + ||\vec{B}||^2 - 2||\vec{A}||||\vec{B}||\cos\theta = ||\vec{B} - \vec{A}||^2$$

[将其展开](https://towardsdatascience.com/cosine-similarity-how-does-it-measure-the-similarity-maths-behind-and-usage-in-python-50ad30aad7db)便得到[余弦相似度](https://en.wikipedia.org/wiki/Cosine_similarity)的公式。

> [!quote]- 英文原文
> [Expanding this out](https://towardsdatascience.com/cosine-similarity-how-does-it-measure-the-similarity-maths-behind-and-usage-in-python-50ad30aad7db) gives us the formula for [Cosine Similarity](https://en.wikipedia.org/wiki/Cosine_similarity).

**余弦相似度**

$$\operatorname{similarity}(\vec{A}, \vec{B}) = \cos(\theta) = \frac{\vec{A}\cdot\vec{B}}{||\vec{A}|| \cdot ||\vec{B}||}$$

> [!quote]- 英文原文
> **Cosine Similarity**
>
> $$\operatorname{similarity}(\vec{A}, \vec{B}) = \cos(\theta) = \frac{\vec{A}\cdot\vec{B}}{||\vec{A}|| \cdot ||\vec{B}||}$$

该公式适用于高于 2 维或 3 维的情形，只是难以直观想象。不过，[在某种程度上可以将其可视化](https://projector.tensorflow.org/)。在 AI/ML 应用中，向量通常有数百甚至数千个维度。

> [!quote]- 英文原文
> This formula works for dimensions higher than 2 or 3, though it is hard to visualize. However, [it can be visualized to some extent](https://projector.tensorflow.org/). It is common for vectors in AI/ML applications to have hundreds or even thousands of dimensions.

下面给出使用向量分量表示的高维相似度函数。它利用[求和数学语法](https://en.wikipedia.org/wiki/Summation)，将前面给出的二维模长和点积定义推广到 **N** 维。

> [!quote]- 英文原文
> The similarity function in higher dimensions using the components of the vector is shown below. It expands the two-dimensional definitions of Magnitude and Dot Product given previously to **N** dimensions by using [Summation mathematical syntax](https://en.wikipedia.org/wiki/Summation).

**用向量分量表示的余弦相似度**

$$\operatorname{similarity}(\vec{A}, \vec{B}) = \cos(\theta) = \frac{\sum_{i=1}^{n} A_i B_i}{\sqrt{\sum_{i=1}^{n} A_i^2 \cdot \sum_{i=1}^{n} B_i^2}}$$

> [!quote]- 英文原文
> **Cosine Similarity with vector components**
>
> $$\operatorname{similarity}(\vec{A}, \vec{B}) = \cos(\theta) = \frac{\sum_{i=1}^{n} A_i B_i}{\sqrt{\sum_{i=1}^{n} A_i^2 \cdot \sum_{i=1}^{n} B_i^2}}$$

这是向量存储的简单实现中所使用的关键公式，可在 `SimpleVectorStore` 实现中找到——它仅适用于测试和演示用途。

> [!quote]- 英文原文
> This is the key formula used in the simple implementation of a vector store and can be found in the `SimpleVectorStore` implementation - applicable for testing and demonstration purposes only.

**来源**：[Understanding Vectors](https://docs.spring.io/spring-ai/reference/rag/vector-store/vectors.html) · Spring AI 2.1.1 · 译于 2026-12-20
