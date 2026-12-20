---
title: 项目设置
source: https://docs.spring.io/spring-ai/reference/get-started/project-setup.html
source_title: Project Setup
project: Spring AI
version: 2.1.1
layout: zh-fold
link_mode: auto
translated_at: 2026-12-20
---

# 项目设置（Project Setup）

> 阅读约定：正文以中文为主；每段之后的折叠块「英文原文」为对应英文原文，点击展开即可核对；表格、列表按整块折叠；代码保持原样。

本页介绍如何将 Spring AI 添加到 Maven 或 Gradle 构建中：包括构件仓库、Spring AI BOM，以及你所使用各组件的模块。

> [!quote]- 英文原文
> This page shows how to add Spring AI to a Maven or Gradle build: the artifact repositories, the Spring AI BOM, and the modules of the components you use.

> [!note] 说明
> Spring AI 2.1.x 需要 Java 17 或更高版本，以及 Spring Boot 4.2.x。

> [!quote]- 英文原文
> Spring AI 2.1.x requires Java 17 or later and Spring Boot 4.2.x.

## Spring Initializr（Spring Initializr）

前往 [start.spring.io](https://start.spring.io/)，选择你想在新应用中使用的 AI 模型和向量存储。

> [!quote]- 英文原文
> Head on over to [start.spring.io](https://start.spring.io/) and select the AI Models and Vector Stores that you want to use in your new applications.

## 构件仓库（Artifact Repositories）

### 正式版本 - 使用 Maven Central（Releases - Use Maven Central）

Spring AI 构件可从 Maven Central 获取。无需额外的仓库配置。只需确保你的构建文件中启用了 Maven Central 即可。

> [!quote]- 英文原文
> Spring AI artifacts are available in Maven Central.
> No additional repository configuration is required.
> Just make sure you have Maven Central enabled in your build file.

**Maven**

```xml
<!-- Maven Central is included by default in Maven builds.
     You usually don’t need to configure it explicitly,
     but it's shown here for clarity. -->
<repositories>
    <repository>
        <id>central</id>
        <url>https://repo.maven.apache.org/maven2</url>
    </repository>
</repositories>
```

**Gradle**

```groovy
repositories {
    mavenCentral()
}
```

### 快照版本 - 添加快照仓库（Snapshots - Add Snapshot Repositories）

要使用最新的开发版本（例如 `2.1.1-SNAPSHOT`），需要在构建文件中添加以下快照仓库。

> [!quote]- 英文原文
> To use the latest development versions (e.g. `2.1.1-SNAPSHOT`), you need to add the following snapshot repositories in your build file.

将以下仓库定义添加到你的 Maven 或 Gradle 构建文件中：

> [!quote]- 英文原文
> Add the following repository definitions to your Maven or Gradle build file:

**Maven**

```xml
<repositories>
  <repository>
    <id>spring-snapshots</id>
    <name>Spring Snapshots</name>
    <url>https://repo.spring.io/snapshot</url>
    <releases>
      <enabled>false</enabled>
    </releases>
  </repository>
  <repository>
    <name>Central Portal Snapshots</name>
    <id>central-portal-snapshots</id>
    <url>https://central.sonatype.com/repository/maven-snapshots/</url>
    <releases>
      <enabled>false</enabled>
    </releases>
    <snapshots>
      <enabled>true</enabled>
    </snapshots>
  </repository>
</repositories>
```

**Gradle**

```groovy
repositories {
  mavenCentral()
  maven { url 'https://repo.spring.io/milestone' }
  maven { url 'https://repo.spring.io/snapshot' }
  maven {
    name = 'Central Portal Snapshots'
    url = 'https://central.sonatype.com/repository/maven-snapshots/'
  }
}
```

**注意：** 使用 Maven 搭配 Spring AI 快照版本时，请留意你的 Maven 镜像配置。如果你在 `settings.xml` 中配置了如下镜像：

> [!quote]- 英文原文
> **NOTE:** When using Maven with Spring AI snapshots, pay attention to your Maven mirror configuration.
> If you have configured a mirror in your `settings.xml` like this:

```xml
<mirror>
    <id>my-mirror</id>
    <mirrorOf>*</mirrorOf>
    <url>https://my-company-repository.com/maven</url>
</mirror>
```

通配符 `*` 会把所有仓库请求重定向到你的镜像，从而阻止访问 Spring 快照仓库。要解决这个问题，请修改 `mirrorOf` 配置以排除 Spring 仓库：

> [!quote]- 英文原文
> The wildcard `*` will redirect all repository requests to your mirror, preventing access to Spring snapshot repositories.
> To fix this, modify the `mirrorOf` configuration to exclude Spring repositories:

```xml
<mirror>
    <id>my-mirror</id>
    <mirrorOf>*,!spring-snapshots,!central-portal-snapshots</mirrorOf>
    <url>https://my-company-repository.com/maven</url>
</mirror>
```

这种配置允许 Maven 直接访问 Spring 快照仓库，同时仍然对其他依赖使用你的镜像。

> [!quote]- 英文原文
> This configuration allows Maven to access Spring snapshot repositories directly while still using your mirror for other dependencies.

## 依赖管理（Dependency Management）

Spring AI 物料清单（BOM）声明了某个 Spring AI 发行版所用全部依赖的推荐版本。这是一个只含 BOM 的版本，仅包含依赖管理，不包含插件声明，也不直接引用 Spring 或 Spring Boot。你可以使用 Spring Boot 父 POM，或使用 Spring Boot 的 BOM（`spring-boot-dependencies`）来管理 Spring Boot 版本。

> [!quote]- 英文原文
> The Spring AI Bill of Materials (BOM) declares the recommended versions of all the dependencies used by a given release of Spring AI.
> This is a BOM-only version and it just contains dependency management and no plugin declarations or direct references to Spring or Spring Boot.
> You can use the Spring Boot parent POM, or use the BOM from Spring Boot (`spring-boot-dependencies`) to manage Spring Boot versions.

将 BOM 添加到你的项目中：

> [!quote]- 英文原文
> Add the BOM to your project:

**Maven**

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

**Gradle**

```groovy
dependencies {
  implementation platform("org.springframework.ai:spring-ai-bom:2.1.0")
  // Replace the following with the specific module dependencies (e.g., spring-ai-openai) or starter modules (e.g., spring-ai-starter-model-openai) that you wish to use
  implementation 'org.springframework.ai:spring-ai-openai'
}
```

Gradle 用户还可以利用 Gradle 对使用 Maven BOM 声明依赖约束的原生支持来使用 Spring AI BOM。具体做法是在 Gradle 构建脚本的 `dependencies` 部分添加 `platform` 依赖处理方法。

> [!quote]- 英文原文
> Gradle users can also use the Spring AI BOM by leveraging Gradle native support for declaring dependency constraints using a Maven BOM.
> This is implemented by adding a 'platform' dependency handler method to the dependencies section of your Gradle build script.

## 为特定组件添加依赖（Add dependencies for specific components）

[[Modules and Starters|模块与 Starter]]列出了 Spring AI 发布的每个模块和 Spring Boot starter。每个集成的页面都会说明它需要哪个 starter 或模块：

> [!quote]- 英文原文
> [[Modules and Starters]] lists every module and Spring Boot starter that Spring AI publishes.
> The page of each integration shows the starter or module it needs:

- [[Model Providers|模型提供方]]

- [[Vector Stores|向量存储]]

- [[Session and Memory Stores|会话与记忆存储]]

- [[Document Readers|文档读取器]]

- [[Model Context Protocol|模型上下文协议]]

> [!quote]- 英文原文
> - [[Model Providers]]
>
> - [[Vector Stores]]
>
> - [[Session and Memory Stores]]
>
> - [[Document Readers]]
>
> - [[Model Context Protocol]]

**来源**：[Project Setup](https://docs.spring.io/spring-ai/reference/get-started/project-setup.html) · Spring AI 2.1.1 · 译于 2026-12-20
