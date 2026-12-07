---
sidebar_position: 1
---

# 首页分区

落地页用 MDX 写：下面的分区标签读起来就是它产出的标记，每一个都是真正的自定义元素。没有 React 页面，
也没有 `.tsx` 文件。

```mdx
<ktjs-hero logo-src="img/favicon.svg" title="my-project" tagline="One sentence about it">
  <ktjs-action kind="primary" href="docs/intro">Get started</ktjs-action>
  <ktjs-action kind="secondary" href="https://github.com/…" icon="simple-icons:github">GitHub</ktjs-action>
</ktjs-hero>

<ktjs-features section-title="Why this project" tinted>
  <ktjs-feature icon="lucide:package" title="No npm project to maintain">
    Versions live in one package.json for Dependabot.
  </ktjs-feature>
</ktjs-features>

<ktjs-next-steps section-title="Where to go next">
  <ktjs-step href="docs/intro" title="Introduction">What the project is.</ktjs-step>
</ktjs-next-steps>
```

| 标签 | 属性 | 子元素 |
| --- | --- | --- |
| `ktjs-hero` | `logo-src`、`title`、`tagline` | `ktjs-action`（`kind`、`href`、`icon`）、`ktjs-badge`（`href`、`src`、`alt`） |
| `ktjs-features` | `section-title`、`tinted` | `ktjs-feature`（`icon`、`title`），正文即详情 |
| `ktjs-next-steps` | `section-title` | `ktjs-step`（`href`、`title`），正文即详情 |

```mermaid
flowchart TB
    MDX["MDX 里的 ktjs-hero / ktjs-features / ktjs-next-steps"] --> DEF["customElements.define<br/>ktjs-docusaurus-kit-browser"]
    DEF --> HERO["ktjs-hero：按标签名把子节点路由进具名 slot"]
    DEF --> FEAT["ktjs-features：网格，卡片是 ktjs-feature"]
    DEF --> NEXT["ktjs-next-steps：ktjs-step"]
    HERO --> DOM["ktjs-dom-kit：CustomElementAdapter / attr / cssSheet"]
    FEAT --> DOM
    NEXT --> DOM
    DOM --> SHADOW["每个元素一个 shadow root + 一份类级 CSSStyleSheet"]
```

## 属性是响应式的

表里每个属性都是一个 Kotlin 委托（`ktjs-dom-kit` 的 `attr`），不是只在连接时读一次的字段：

```kotlin
class KtjsHero : CustomElementAdapter() {
    @JsName("logoSrc")
    var logoSrc: String by attr("logo-src") { change -> /* 用 change.newValue 重绘 */ }

    @JsName("titleText")
    var titleText: String by attr("title") { change -> headingElement.textContent = change.newValue }
}
```

- getter 读属性、setter 写属性，所以没有第二份状态要同步：`hero.titleText = "x"` 与
  `hero.setAttribute("title", "x")` 落到同一处，外部写入后 getter 立刻能读到。
- 值确实变了才回调——不管变化来自属性、`setAttribute` 还是 devtools。写回同样的值不算变化，删除属性算。
- 连接时什么都不用写：基类 `connectedCallback` 会调 `applyInitialAttributes()`，因为标签上原本就有的标记
  解析不会经过 setter，这是回调第一次得知它们的途径。它是幂等的，元素重新连接不会重绘两遍。
- 编解码器跟着属性类型走：`String`、`Int`、`Double`、`Boolean`（存在性语义，和 `hidden` 一样）是内置的；
  `kind` 用 `enumAttributeCodec(ActionKind.entries)` 演示自定义类型的扩展点。`default = …` 是属性缺失时
  getter 报告的值，**不会**写进标记——除非 `applyInitialAttributes(writeDefaults = true)` 明确要求。
- 属性名默认是属性名的中划线形式（`logoSrc` → `logo-src`）；两者不同时显式指定（`titleText` → `title`，
  因为 `HTMLElement` 已经占用了 `title`）。这些属性都带 `@JsName`：不加的话 Kotlin/JS 只会把委托属性编译成
  名字被混淆的访问器方法，JS 侧根本看不到这个属性；加上才有稳定的 `titleText` / `logoSrc`。

两个连带结论：

- **不要在构造函数里给元素自己设属性。** 构造完就带属性时 `document.createElement("ktjs-hero")` 会抛
  `NotSupportedError`（解析器和升级路径不会）。hero 的 `display: block` 因此写成 `:host` 规则。
- 外部写入同样同步上报——就在那次 `setAttribute` 调用内部。浏览器定义标签时读的 `observedAttributes`
  由 `ktjs-dom-kit-ksp` 从声明生成，所以不会有属性被漏掉，也不需要用 `MutationObserver` 顶替那份名单。

## 组件之间如何配合

每个标签都是自己的自定义元素，有自己的 shadow root——父级也一样。父级渲染框架（标题、网格、hero 外壳）
并暴露一个 `<slot>`；子级渲染自己的卡片。`ktjs-hero` 按标签名把子元素分发进具名 slot，所以 MDX 里不需要
写 `slot` 属性。

也就是说，卡片不是交给某个分区对象的数据：`<ktjs-feature>` 是一个由浏览器自行升级的节点，网格是对 slot
分配元素生效的普通 CSS。

浏览器模块用的是官方自定义元素 API：`class KtjsFeature : CustomElementAdapter()`（它继承 `HTMLElement`），
外加一个 `CustomElementReference` companion 和 `customElements.define`。`CustomElementAdapter` 在
`ktjs-dom-kit` 里，它完全不知道 Docusaurus：生命周期钩子按原生名字声明一次，`connectedCallback` 自己就做
属性的兜底，子类只在自己真有活儿时才 override 某个钩子。定义标签之前，`defineIfMissing` 会调用
`stripBridgesFrom`，把 Kotlin/JS 挂在原型链每层上的
自递归桥删掉；之后原生写法（`querySelectorAll`、`append`……）直接可用，不需要 `…Super` 转发（见
`AGENTS.md`）。官方的 `CustomElement` 接口是刻意不实现的：它的 `val connectedCallback` 会编译成
浏览器永远不会调用的 getter。

## 包

| 包 | 是否发布 | 内容 |
| --- | --- | --- |
| `ktjs-docusaurus-kit` | 是 | Node 安全的辅助（`TocToggle`）+ 作为 klib resource 的 `ktjs-client/ktjs-docusaurus-kit-browser.js` |
| `ktjs-docusaurus-kit-browser` | 否 | 全部 `<ktjs-…>` 元素（首页分区、目录折叠）及其 shadow |
| `ktjs-dom-kit` | 是，从[它自己的仓库](https://shijianjs.github.io/ktjs-dom-kit/)发布 | `CustomElementAdapter`、`attr` 与 `AttributeCodec`、`defineIfMissing`、`createElement`、`attachShadowRoot`、`attachStyledShadow`、`inlineStyle`、`cssSheet` / `cssText` |

首页 UI 以 **resource** 的形式跟着 kit 走：webpack 产物先落到 `ktjs-client/` 下，再加进 kit 的 `jsMain`
resources，因此它就在发布出去的 klib 里、和编译产物放在一起。一个依赖、一个版本，bundle 也不会和编译它的
那份 Kotlin 代码版本错开。站点从 klib 里把它取出来：

```kotlin
// jsMain.dependencies { implementation("io.github.shijianjs:ktjs-docusaurus-kit:<version>") }

tasks.register<Sync>("stageHomeUi") {
    from(provider {
        val klib = configurations.jsRuntimeClasspath.get().single {
            it.name.startsWith("ktjs-docusaurus-kit-js-") && it.extension == "klib"
        }
        // zip 里的路径就是 resource 路径：`ktjs-client/<bundle>.js`。
        zipTree(klib).matching { include("ktjs-client/**") }
    })
    into("static")
}
```

浏览器模块本身不发布：它是本站的 UI，不是可复用的契约。它是 `executable` 的 Kotlin/JS 模块，链接时会跑
webpack，把 npm 依赖内联进来——所以 kit 分发的是一个 `.js` 文件。

因为这些类在模块加载时就会求值 `HTMLElement`，这个包绝不能被 Node 侧 import。Gradle 插件把它发布到
`static/ktjs-client/` 下，client module 在 **hydration 之后**插入它的 `<script type="module">`：

```kotlin
// build.gradle.kts
docusaurus {
    clientModuleFunction = "onRouteDidUpdate"
    browserBundle = "ktjs-docusaurus-kit-browser.js"
    browserBundleFiles.from(/* 浏览器模块的 productionExecutable 产物 */)
}
```

`browserBundleEntry` 不用设：这个包是 executable，插件生成的 `index.mjs` import 它时它的 `main()` 就会执行。
library 包才需要写入口函数名——只做链接的模块不会自己调用任何东西。

hydration 之后加载意味着 React 已经渲染完这些标签，所以不会出现 hydration 不匹配。

js target 仍然按 ES2015 编译（在根构建里设置一次）。Kotlin/JS 2.4 只接受 `es5` / `es2015`；`es2020`
随 2.5 到来。

## 链接

`href` 写**相对页面**的路径——`docs/intro`，不是 `/docs/intro`。这样同一份 MDX 在每种语言前缀下
（`/my-site/` 与 `/my-site/zh-Hans/`）都能用，不必去解析 base URL。

## 图标

`icon` 的值是 Iconify 名字（`lucide:sparkles`、`simple-icons:github`）。元素通过
[`ktjs-iconify`](https://github.com/shijianjs/ktjs-iconify) 包装 `<iconify-icon>`——`registerIconifyIcon()`
引入官方包，字形在运行时拉取。

库 bundle 会把 `import 'iconify-icon'` 留成裸模块名，所以站点在 bundle 旁边放上 npm 的 ESM 文件，并在
`headTags` 里声明一份 import map：

```kotlin
// docusaurus.config.kt
headTags = arrayOf(
    unsafeJso<HtmlTagObject> {
        tagName = "script"
        attributes = /* type = "importmap" */
        innerHTML = """{"imports":{"iconify-icon":"/my-site/ktjs-client/iconify-icon.mjs"}}"""
    },
)
```

## 样式

每个元素都渲染进 shadow root，所以页面样式表进不来，这些规则也出不去。主题变化靠继承的自定义属性穿过
边界：

```css
:root {
  --ktjs-accent: #1f6feb;
  --ktjs-accent-strong: #1a5fd0;
  --ktjs-card-bg: var(--ifm-background-surface-color);
}
```

每个 `--ktjs-*` 都回退到 Infima 的 `--ifm-*` 变量，所以亮色与暗色模式都可用，而 shadow 树里一个
`[data-theme]` 选择器都不需要。

样式写在元素自己身上，只有三个层级：

| 位置 | 放什么 | 例子 |
| --- | --- | --- |
| 元素自己的一份 sheet + 每个节点一个语义 class（`cssSheet { … }`，与元素同一个文件） | 一切静态声明：盒模型、间距、字号、颜色、网格，以及 `:hover` / `::before` / `@media` / `@supports` | `ktjs-hero-logo` 承担浮动与投影；`ktjs-feature-card` 承担悬停抬起 |
| 一份 adopt 到 `document` 的 sheet，给「要改自己 shadow root 之外节点」的元素用 | 从该元素起头、不可能命中别处的规则 | TOC 折叠控件在 `toc/TocToggle.kt` 里的三条规则：`:has()` 找两个列、兄弟组合器找列表、`[collapsed]` 是状态 |
| 所有元素都 adopt 的 sheet | 所有元素都需要、或两个分区确实共享的 | `Reset.kt` 里的 `box-sizing` 与 `:host { display: block }`；两个分区共用的色带在 `home/section/Section.kt` |

所以节点上只带 class：声明按元素类各解析一次、一份 sheet 服务所有实例，而不是 N 个节点各背一份同样的
`style` 属性。**本包的每个元素都不写内联样式**：原先唯一需要内联的场景（TOC 折叠控件改 Docusaurus 自己
的两个列）改成了「锚在该元素上的页面规则」——控件下方被重建时新节点照样命中，控件被移除时规则自然不再
匹配。

取值都是有类型的（`Display.flex`、`1.5.rem`、`Color("var(--ktjs-accent, …)")`、`clamp(…)`），不手拼字符串。
`ktjs-dom-kit` 提供两个机制：`HTMLElement.inlineStyle`，把元素自己的 `CSSStyleDeclaration` 看成
`csstype.Properties`；`attachStyledShadow(sheet…)`，挂 shadow root 并把给定的 sheet adopt 掉。

组件自己的规则是**每个类一份 `CSSStyleSheet`**，建在该类的 `companion object` 里、该组件的所有实例共用——
就是 Lit 的 `static styles` 那套，只是放在 Kotlin 存类静态成员的地方。所以永远不会创建 `<style>` 节点：
一百张卡片共用一份已解析的 sheet，而不是各自背一份同样的文本。组件的规则因此不会飘进公共文件，也没有哪个元素背着它并不使用的样式表。

规则本身写成类型化对象，而不是 CSS 文本：

```kotlin
private val SHEET: CSSStyleSheet = cssSheet {
    cardClass {
        border = Border(1.px, LineStyle.solid, var(cardBorderHook, rgb(127, 127, 127, 0.24)))
        transition = many(Transition(PropertyName.borderColor, 0.2.s, TransitionTimingFunction.ease))
        Pseudos.hover { borderColor = var(accentHook, var(primaryColorHook)) }
    }
}
```

`ktjs-dom-kit` 用 emotion 缓存自己那条管线（`@emotion/serialize` + `stylis`）把它序列化，所以进 sheet 的
就是 emotion 会产出的东西：属性名、取值、单位、伪类结构都来自类型，剩下的字符串只有主题的自定义属性名；
伪类变体走同一个 `css` 包的 `Pseudos` + `pseudo` / `pseudos`。cssom 没建模的东西也放在这个包里，
而不是退回字符串：
`radialGradient` / `colorStop`（cssom 只有线性与角度渐变）、`webkitBackgroundClip`（前缀属性缺失）、
`pointerEventsNone`（取值联合里只有 SVG 那批）。包括 hero 在内，每个元素都用同一种方式写 sheet。

`important(…)` 只属于这条文本管线，不能用在直接赋值上：它把标志拼进**值**里（`"100% !important"`），
而 CSSOM 会把它当成非法属性值整条丢掉、不报错。内联确实需要优先级时，把优先级作为第三个参数传：
`style.setProperty("max-width", "100%", "important")`。

## 从 Kotlin 用

在代码里搭一个分区用的是同一批元素——创建、设属性、append：

```kotlin
val hero = KtjsHero.NAME {
    logoSrc = "img/ktjs-docusaurus-logo.svg"
    titleText = "my-project"
    +KtjsAction.NAME {
        kind = ActionKind.Primary
        href = "docs/intro"
        textContent = "Get started"
    }
}
host.appendChild(hero)
```

属性写入的就是同名 attribute，所以这样得到的就是 MDX 产出的那个元素。`NAME { … }` 就是
`TagName<T>.createElement { … }`，只是写成对标签本身的调用：标签决定元素类型，块里的
`+KtjsAction.NAME { … }` 把子节点挂到当前元素上，不必再写一遍父节点。两种写法都由 `ktjs-dom-kit` 提供，
本模块的分区用的是调用式这种。

### 满宽色带需要站点补一条规则

三个色带元素用 `margin-inline: calc(50% - 50vw)` 把自己拉出内容列，而 `100vw` 是含桌面滚动条槽宽的
视口宽度——于是每个色带都比可视区宽几像素。站点自己不补一条规则，**整个首页底部就会多一条横向滚动条**。
所以每个站点的 `src/css/custom.css` 都要有：

```css
html {
    overflow-x: clip;
}
```

是 `clip` 不是 `hidden`：`hidden` 会把 `<html>` 变成滚动容器，sticky 导航与桌面 TOC 一起失效。本站从写下
这些色带起就带着这条；派生站点漏拷这条，出现滚动条的正是它。