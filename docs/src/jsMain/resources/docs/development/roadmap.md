---
sidebar_position: 1
---

# Roadmap

> 开发文档只写中文：它面向这个仓库的维护者，不随站点语言切换。

## 来源与范围

- 来源：本项目的需求清单（2026-11-08 起的需求对话）与 Docusaurus 3.10.2 的公开配置面。
- 版本：`@docusaurus/*` 3.10.2；`@easyops-cn/docusaurus-search-local` 0.55.3；Kotlin 2.5.0；
  `kotlin-wrappers` 2026.11.0。
- 核对日期：2026-11-12。
- 范围：`ktjs-docusaurus` 仓库（wrapper、Gradle 插件、kit、`docs` 站点），以及 `ktjs-*` 系列的通用构建约定
  （第 6 节）。
- 不在范围：`duckfn` 站点的内容、`oop-react`（TypeScript 项目，`target: ES2022`）。

## 统计

| 状态 | 数量 |
| --- | ---: |
| 总计 | 51 |
| 已完成 | 43 |
| 明确不做 | 4 |
| 保留 | 1 |
| 待完成 | 3 |

## 1. 项目形态（6 项，全部完成）

- 1.1 wrapper 作为单一 Gradle 模块，Docusaurus 的包只对应 Kotlin 包
- 1.2 配置、主题、侧边栏都是 Kotlin
- 1.3 文档放在 `src/jsMain/resources`，随 Gradle 资源走
- 1.4 仓库里没有手写 npm 工程（`package.json` 只做版本清单）
- 1.5 包名统一为 `io.github.shijianjs.ktjs.docusaurus`
- 1.6 `../AGENTS.md` 的两条约定（国内镜像克隆、只读仓库可随意切分支/tag）

## 2. wrapper 覆盖面（11 项：9 完成 / 2 不做）

- 2.1 `Config` 全字段
- 2.2 `preset-classic` 与 docs / blog / pages / sitemap / svgr / gtag / gtm / analytics / theme-classic 选项
- 2.3 `ThemeConfig`（navbar、footer、prism、colorMode、toc、algolia、mermaid、liveCodeBlock）
- 2.4 `SidebarsConfig` 与全部条目类型
- 2.5 `PrismThemes`
- 2.6 React 客户端层（`Layout`、`Heading`、`Link`、`Translate`、`useDocusaurusContext` 等）
- 2.8 `@easyops-cn/docusaurus-search-local` 的选项类型：`plugins.searchlocal` 覆盖 0.55.3 的全部
  `PluginOptions`，联合类型各分支都有工厂（`hashed`、`ignoreFiles`、`searchContextByPaths`、
  `removeDefaultStopWordFilter`、`searchBarPosition`）
- 2.9 官方插件全覆盖（14 个）：content-docs / content-blog / content-pages / sitemap / svgr /
  google-analytics / google-gtag / google-tag-manager / client-redirects / ideal-image / pwa /
  rsdoctor / css-cascade-layers / vercel-analytics。`plugin-debug` 没有选项，只有
  `DebugPlugin.NAME`。顺带把已有声明按 3.10.2 补齐：docs 的 `banner` 改成字面量、pages 的
  `editUrl` / `showLastUpdate*`、blog 的 `pageBasePath` / `tags` / `onInlineTags` / `feedOptions.xslt`、
  sitemap 的 `lastmod` 改成 `'date' | 'datetime'`、gtag 的 `trackingID` 支持多 id
- 2.10 官方主题全覆盖（4 个）：theme-classic 的 `customCss`、theme-search-algolia 的
  `ThemeConfig.algolia`（含 `insights` / `searchParameters` / `translations`）、
  theme-live-codeblock 的 `ThemeConfig.liveCodeBlock`、theme-mermaid 的 `ThemeConfig.mermaid`

明确不做：

| 名称 | 理由 |
| --- | --- |
| `@docusaurus/core` 运行时导出（`build` / `start` / `serve` / `swizzle`） | Gradle 插件直接调 CLI，Kotlin 侧没有消费者 |
| 其余第三方主题/插件选项类型 | 按实际需求逐个补，不做枚举式预置 |

## 3. Gradle 插件（9 项，全部完成）

- 3.1 站点组装（内容、编译产物、config/sidebars shim）
- 3.2 `docusaurusBuild` / `Start` / `Serve` / `Clear`
- 3.3 `i18n/` 目录随内容拷贝
- 3.4 `clientModuleFunction` → `client-module.mjs`
- 3.5 `browserBundle` + `browserBundleEntry` → `static/ktjs-client/`（浏览器专属 bundle）
- 3.6 `pageFunctions` / `pageBundle` 页面 shim
- 3.7 Node 运行时探测（workspace / Gradle 用户目录 / PATH）
- 3.8 插件本体的 Maven 发布：独立构建里 `maven-publish` + `signing` + 自己的 `hubStaging` 文件仓库，
  签名密钥从 `signingInMemoryKey` 读，缺密钥的 SNAPSHOT 照常可本地发布
- 3.9 插件接入 `release.yml`：同一个 release 里跑第二条 Gradle 调用（`-p ktjs-docusaurus-gradle-plugin`），
  版本仍各自推导。`scripts/hub-release.py` 额外收插件 id 那个 group 下的 marker 发布，否则
  `plugins { id(...) }` 在 Central 上解析不到

## 4. kit（8 项：6 完成 / 2 不做）

- 4.1 `HomeHero` / `FeatureSection` / `NextStepSection`
- 4.2 `TocToggle`
- 4.3 iconify 图标接入
- 4.4 JVM 版 Playwright e2e（`jvm()` + `src/jvmTest` + `e2eTest`，参考 `ktjs-vaadin`）
- 4.5 `ktjs-dom-kit` 独立成仓库（2026-11-13 改判）：原先固定留在本仓库，理由是它的文档要用它所帮助构建的
  框架来写、拆出去会成环。现在两个仓库各自发布、通过 Maven 坐标单向依赖（本站依赖库，库的站点依赖本站的
  wrapper），环消失；模块搬到 `shijianjs/ktjs-dom-kit`，本站导航栏的 DOM kit 变成跳去那个站点
- 4.6 `ktjs-dom-kit` 的 `dom.loadjs` 包：`loadjs` 4.3.0 的完整封装——四种调用形态按分支写成一个重载
  （含 promise 分支）、`LoadOptions` / `ReadyOptions`、`before` 返回 `false` 跳过插入、bundle 注册表；
  浏览器测试 14 例（blob/data URL 与必然失败的 URL 代替上游的静态资源服务器）

明确不做：

| 名称 | 理由 |
| --- | --- |
| colormath 颜色计算 | 组件只读 `--ktjs-*` 自定义属性，不参与颜色运算 |
| Playwright 的 TS wrapper / TS 测试层 | 直接用 Playwright Java API 与 JUnit 5 集成；duckfn kit 那套 TS 封装不搬，简单思路可参考 |

## 5. docs 文档站（8 项：全部完成）

- 5.1 首页 MDX + 自定义元素（`ktjs-hero` / `ktjs-features` / `ktjs-next-steps`）
- 5.2 双语 i18n 配置（en / zh-Hans）
- 5.3 英文文档页（`intro`、`guide/*`、`kit/*`、`development/*`）
- 5.4 中文翻译：`guide/content`、`guide/local-search`、`guide/gradle-plugin`、`kit/home-sections`、
  `kit/toc-toggle`；`development/*` 只写中文，不进翻译
- 5.5 导航栏分三个分类（User guide / Docs kit / Development）加一个外链（DOM kit）：前两个面向站点使用者，
  Development 放本仓库自己的开发文档；Gradle 插件页从 kit 移进用户指南——wrapper 加插件才是完整的
  Docusaurus，kit 只是本项目按自己的喜好加的增强；DOM kit 是 kit 底下那层通用 DOM 辅助，2026-11-13 起有
  自己的仓库与站点，导航栏那一项改成跳过去
- 5.6 TOC 在客户端导航后重新挂载（`onRouteDidUpdate` 每次路由变化都 `refresh()`）；按钮改为挂在
  `<body>` 上并固定在视口右下角，因为原来的位置在页面顶部会被固定导航栏盖住、收起后又会随目录列一起
  `display: none`；收起时文章列同时加宽到整行
- 5.7 运行时验收（headless Chromium）：首页 hero 1 / 卡片 4 / 步骤 3、shadow root 已挂载；文档页的 TOC
  按钮在「加载 → 客户端导航 → 无目录页 → 回到有目录页」全链路都在，收起/展开与刷新后保持；本地搜索在
  en / zh-Hans 两侧都能返回建议与结果页；console 无错误
- 5.8 dom-kit 文档曾并入本站在 `dom-kit/` 分类下（overview / custom elements / attributes / styling /
  typed stylesheets）；2026-11-13 随模块一起迁到 `ktjs-dom-kit` 仓库的站点，本站只留导航栏那个外链

## 6. 跨仓库构建约定（5 项：4 完成 / 1 保留）

- 6.1 `-Xir-dce=false`（本仓库、vaadin、echarts、iconify、wrapper-template）
- 6.2 `target = "es2020"`（同上五个，Kotlin 2.5 起全系列统一）
- 6.3 Kotlin 2.5.0 升级 —— **完成**：全部 `ktjs-*` 与 `kmp-*` 仓库升到 2.5.0
- 6.4 `KOTLIN_ARCHIVE` 发布格式 —— **完成**：各仓 `gradle.properties` 的
  `kotlin.publicationFormat=KOTLIN_ARCHIVE`，平台构件打成单个 `.kar.xz`。唯一例外是
  `ktjs-docusaurus-kit`：它的 klib 被消费仓解包取浏览器 bundle，必须保持传统 `.klib` 发布
- 6.5 `probes/web-components` —— **保留**（原计划清理）。它是自定义元素行为的可复现探针，issue 关闭后
  仍然有用：以后再遇到 `connectedCallback` 不触发、原型链自递归桥、`@JsName` 改名这几类问题时不必重建
  最小工程。不参与发布与 Dokka。

## 7. 发布（4 项：全部完成）

- 7.1 wrapper 首发到 Maven Central：`release-1`（2026-11-12）发布 `3.10.2-kt.2`
- 7.2 kit 首发：同一个 release 里发布 `0.1.0`
- 7.3 插件首发：同一个 release 里发布 `3.10.2-kt.1` 与它的 marker 坐标

`release.yml` 第一次真正跑的时候暴露出两件事：发布构建的模块版本不带 `-SNAPSHOT`，与提交的锁文件必然不
一致（`-x kotlinStorePackageLock`）；插件的 jar 坐标必须有 `-sources.jar` / `-javadoc.jar`，否则 hub 的
dry run 直接拒绝整批。

- 7.4 dom-kit 首发 —— **改由它自己的仓库完成**（2026-11-13）：模块搬走后，`release-2` 注册的
  `ktjs-dom-kit` / `ktjs-dom-kit-js` 0.1.0 从 hub 的 `registry/` 删掉（那份归档来自一个已不再包含该模块
  的构建），改从 `shijianjs/ktjs-dom-kit` 的 `release-1` 发同一个坐标与版本；本站用
  `gradle/libs.versions.toml` 的 `ktjs-dom-kit` 跟随。
