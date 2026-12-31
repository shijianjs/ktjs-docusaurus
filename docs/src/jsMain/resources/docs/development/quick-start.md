---
sidebar_position: 1
---

# 从源码构建

本页面向修改 `ktjs-docusaurus` 仓库的人。只使用 wrapper、Gradle 插件或 kit 的话，看
[User guide](../../intro) 与 [Docs kit](../../kit/overview) 就够了。

> 开发文档只写中文：它面向这个仓库的维护者，不随站点语言切换。

## 环境要求

- JDK 21 或更高；Gradle wrapper 已提交（Gradle 9.4.1）。
- Node 与 npm 由 Kotlin Gradle 插件自动下载；`kotlin.js.yarn=false` 让 npm 继续作为包管理器。
- 根目录的 `package.json` 只是 npm 版本清单（Dependabot 读取），`node_modules` 由 Kotlin/JS 的 npm
  workspace 安装，构建由 Gradle 任务调用 Docusaurus CLI；不要手写 `docusaurus.config.ts`。
- 第一次跑浏览器测试或 e2e 时由 Playwright 下载 Chromium。网络慢时可以在本机设置
  `PLAYWRIGHT_DOWNLOAD_HOST` 指向镜像，不要把该设置提交进仓库。

## 模块

| 模块 | 作用 |
| --- | --- |
| `ktjs-docusaurus` | Kotlin/JS wrapper：Docusaurus 配置、主题、侧边栏、preset 与插件选项的类型声明。发布。 |
| `ktjs-docusaurus-gradle-plugin` | Gradle 插件 `io.github.shijianjs.ktjs.docusaurus`，独立构建（`includeBuild`）。发布。 |
| `ktjs-docusaurus-kit` | 可选的首页分区与右侧目录折叠（`TocToggle`）。发布。 |
| `ktjs-docusaurus-kit-browser` | kit 的浏览器 bundle（自定义元素），打进 `static/ktjs-client/`。不发布。 |
| `docs` | 本项目文档站，也是整条链路的验证站点。不发布。 |
| `scaffold/` | 项目模板骨架，保留占位符，不参与构建。 |

## 构建与测试

```bash
./gradlew build                                    # wrapper、detekt、Node 测试
./gradlew -p ktjs-docusaurus-gradle-plugin build   # 独立构建里的 Gradle 插件
./gradlew :docs:docusaurusBuild                    # 用本站验证整条链路
./gradlew :docs:e2eTest                            # Playwright 跑构建后的站点（不进 build/check）
./gradlew :docs:docusaurusStart                    # 本地 dev server（默认中文）
./gradlew pagesSite                                # 站点 + Dokka，组装到 build/pages
```

## 生成物

站点目录固定在 `<root>/build/js/docusaurus/<模块>`。Gradle 插件在那里生成 `docusaurus.config.mjs`、
`sidebars.mjs` 与 `client-module.mjs`（来自 Kotlin 的 `@JsExport` 函数），并把 kit 的浏览器 bundle
拷到 `static/ktjs-client/`。这些文件都是构建产物，改配置请改 `Config.kt`，不要手改生成物。
wrapper 的 Kotlin 声明按上游 `.d.ts` 手写维护，仓库里没有单独的声明生成脚本。

## 锁文件

npm 锁文件是 `kotlin-js-store/package-lock.json`。修改上游版本、修订号或 `NpmExtension.override`
之后，先切回官方源再刷新：

```bash
$env:npm_config_registry = 'https://registry.npmjs.org/'
./gradlew --stop
./gradlew kotlinUpgradePackageLock --rerun-tasks
```

## 发布

每个子模块独立版本：上游 npm 版本在根 `package.json`，修订号在 `wrapper-revisions.properties`，
根构建脚本推导为 `{上游版本}-kt.{修订号}`。工作树带 `-SNAPSHOT`，发布工作流传 `-Pktjs.release=true`
去掉后缀（插件是独立构建，需要另外再传一次）。发布走 `.github/workflows/release.yml`：签名产物、
为每个 Maven 坐标打归档，并注册到共享的 Maven Central hub（`shijianjs/maven-central-publishing`）。
Pages 站点由 `gh workflow run pages.yml` 单独部署。
