package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.hero

import io.github.shijianjs.ktjs.docusaurus.kit.browser.KTJS_RESET
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentBright
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentDeep
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.glow
import io.github.shijianjs.ktjs.docusaurus.kit.browser.glowWarm
import io.github.shijianjs.ktjs.docusaurus.kit.browser.mutedText
import io.github.shijianjs.ktjs.docusaurus.kit.browser.primaryColorHook
import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.Pseudos
import io.github.shijianjs.ktjs.dom.css.dsl.RadialGradientShape
import io.github.shijianjs.ktjs.dom.css.dsl.colorStop
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.or
import io.github.shijianjs.ktjs.dom.css.dsl.pseudos
import io.github.shijianjs.ktjs.dom.css.dsl.radialGradient
import io.github.shijianjs.ktjs.dom.css.dsl.supports
import io.github.shijianjs.ktjs.dom.css.dsl.supportsDeclaration
import io.github.shijianjs.ktjs.dom.css.dsl.webkitBackgroundClip
import io.github.shijianjs.ktjs.dom.css.dsl.webkitBackgroundClipName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.dom.webcomponent.attr.AttributeName
import io.github.shijianjs.ktjs.dom.webcomponent.attr.attr
import kotlin.js.JsName
import web.cssom.AlignItems
import web.cssom.AnimationIterationCount
import web.cssom.AnimationTimingFunction
import web.cssom.AtRules
import web.cssom.Auto
import web.cssom.BackgroundClip
import web.cssom.CSSStyleSheet
import web.cssom.ClassName
import web.cssom.Color
import web.cssom.Content
import web.cssom.Display
import web.cssom.FlexDirection
import web.cssom.FlexWrap
import web.cssom.Isolation
import web.cssom.JustifyContent
import web.cssom.Margin
import web.cssom.None
import web.cssom.Overflow
import web.cssom.Padding
import web.cssom.Position
import web.cssom.PropertyName
import web.cssom.TextAlign
import web.cssom.absolute
import web.cssom.atrule.MediaType
import web.cssom.atrule.PrefersReducedMotion
import web.cssom.atrule.maxWidth
import web.cssom.atrule.prefersReducedMotion
import web.cssom.backgroundClip
import web.cssom.block
import web.cssom.center
import web.cssom.clip
import web.cssom.color.transparent
import web.cssom.column
import web.cssom.constants.auto
import web.cssom.constants.none
import web.cssom.easeInOut
import web.cssom.flex
import web.cssom.functions.clamp
import web.cssom.deg
import web.cssom.functions.dropShadow
import web.cssom.em
import web.cssom.ident
import web.cssom.infinite
import web.cssom.inlineBlock
import web.cssom.integer
import web.cssom.functions.linearGradient
import web.cssom.isolate
import web.cssom.keyframes
import web.cssom.minus
import web.cssom.atrule.noPreference
import web.cssom.number
import web.cssom.pct
import web.cssom.px
import web.cssom.relative
import web.cssom.rem
import web.cssom.functions.rgb
import web.cssom.s
import web.cssom.atrule.screen
import web.cssom.stop
import web.cssom.functions.translatex
import web.cssom.functions.translatey
import web.cssom.functions.`var`
import web.cssom.and
import web.cssom.stretch
import web.cssom.text
import web.cssom.vw
import web.cssom.wrap
import web.html.HTMLDivElement
import web.html.HTMLHeadingElement
import web.html.HTMLImageElement
import web.html.HTMLParagraphElement
import web.html.HTMLElement
import web.html.HtmlTagName
import web.cssom.`@media`

/**
 * `<ktjs-hero logo-src="…" title="…" tagline="…">` with `<ktjs-action>` / `<ktjs-badge>` children.
 *
 * Renders into a shadow root. `logo-src` / `title` / `tagline` are `attr` delegates, so the shadow
 * tree follows them whenever they change — not only when the element is connected. The child tags are
 * routed into their own slots (`action`, `badge`) by tag name, so MDX does not need a `slot`
 * attribute. Each child is a real custom element that renders itself.
 *
 * Every node carries one semantic class and nothing else: the band, the logo, the gradient headline,
 * the tagline and the two rows are painted by [SHEET], so no declaration is restated per instance.
 */
class KtjsHero : CustomElementAdapter() {
    private val shadow = attachStyledShadow(KTJS_RESET, SHEET)

    /** The logo image; `alt` is empty because the heading next to it names the project. */
    private val logoElement: HTMLImageElement = HtmlTagName.img {
        classList.add(LOGO)
        alt = ""
    }

    private val headingElement: HTMLHeadingElement = HtmlTagName.h1 { classList.add(TITLE) }

    private val taglineElement: HTMLParagraphElement = HtmlTagName.p { classList.add(TAGLINE) }

    /** The action row; the child `<ktjs-action>` elements arrive through its slot. */
    private val actions: HTMLDivElement = HtmlTagName.div {
        classList.add(ACTIONS)
        +HtmlTagName.slot { name = KtjsHeroSlots.action }
    }

    /** The badge row; the child `<ktjs-badge>` elements arrive through its slot. */
    private val badges: HTMLDivElement = HtmlTagName.div {
        classList.add(BADGES)
        +HtmlTagName.slot { name = KtjsHeroSlots.badge }
    }

    /** `logo-src`: the logo image; blank drops the `src` instead of pointing the image at the page. */
    @JsName("logoSrc")
    var logoSrc: String by attr { change ->
        if (change.newValue.isBlank()) {
            logoElement.removeAttribute("src")
        } else {
            logoElement.src = change.newValue
        }
    }

    /**
     * `title`: the heading text.
     *
     * Named `titleText` because `HTMLElement` already has a `title` (the tooltip attribute), and the
     * spec spelling of the attribute is the only thing the markup cares about.
     */
    @AttributeName("title")
    @JsName("titleText")
    var titleText: String by attr { change -> headingElement.textContent = change.newValue }

    /** `tagline`: the sentence under the heading. */
    @JsName("tagline")
    var tagline: String by attr { change -> taglineElement.textContent = change.newValue }

    init {
        shadow.appendChild(
            HtmlTagName.section {
                classList.add(HERO)
                +HtmlTagName.div {
                    classList.add(INNER)
                    +HtmlTagName.span {
                        classList.add(STAGE)
                        +logoElement
                    }
                    +headingElement
                    +taglineElement
                    +actions
                    +badges
                }
            },
        )
    }

    override fun connectedCallback() {
        // The attributes first: the delegates hear the markup the hero was created with, or nothing.
        super.connectedCallback()

        // Route the declarative children into their slots. Reading `children` keeps React's nodes in
        // place; the browser does the actual distribution through `slot`.
        for (index in 0 until children.length) {
            val child = children.item(index) ?: continue
            KtjsHeroSlots.slotFor(child.tagName)?.let { child.slot = it }
        }
    }

    companion object : KtjsHeroDefaultReference()
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The host band, the centred column and the six nodes [SHEET] paints. */
private val HERO: ClassName = ClassName("ktjs-hero")
private val INNER: ClassName = ClassName("ktjs-hero-inner")
private val STAGE: ClassName = ClassName("ktjs-hero-stage")
private val LOGO: ClassName = ClassName("ktjs-hero-logo")
private val TITLE: ClassName = ClassName("ktjs-hero-title")
private val TAGLINE: ClassName = ClassName("ktjs-hero-tagline")
private val ACTIONS: ClassName = ClassName("ktjs-hero-actions")
private val BADGES: ClassName = ClassName("ktjs-hero-badges")

/** Keyframes name for the logo's float. */
private const val FLOAT: String = "ktjs-logo-float"

/**
 * The hero's whole look: the full-bleed band with its two decorative pseudo-elements, the logo's
 * float, the `@supports`-guarded gradient text, and the action row's small-screen stacking.
 *
 * The band reaches the window edges by measuring against the viewport: the MDX page caps its
 * container at `--ifm-container-width-xl` on wide screens, so `100%` stops short. `100vw` includes
 * the desktop scrollbar's gutter, which is why the page clips horizontal overflow (see the site's
 * `custom.css`) instead of growing a scrollbar.
 *
 * The two `-webkit-` needs of this sheet come from `ktjs-dom-kit`'s `css` package: `radialGradient`
 * and `webkitBackgroundClip`, since cssom models neither.
 */
private val SHEET: CSSStyleSheet = cssSheet {
    HERO {
        position = Position.relative
        isolation = Isolation.isolate
        width = 100.vw
        marginInline = 50.pct - 50.vw
        overflowX = Overflow.clip
        padding = Padding(clamp(3.rem, 5.vw, 4.5.rem), 1.5.rem, 4.rem)
        textAlign = TextAlign.center

        pseudos(Pseudos.before, Pseudos.after) {
            content = Content()
            position = Position.absolute
            zIndex = integer(-1)
            borderRadius = 50.pct
            pointerEvents = none
        }

        Pseudos.before {
            top = (-18).rem
            left = 50.pct
            width = 52.rem
            height = 52.rem
            transform = translatex((-50).pct)
            background = radialGradient(
                RadialGradientShape.Circle,
                colorStop(glow),
                stop(transparent, 70.pct),
            )
        }

        Pseudos.after {
            right = (-10).rem
            bottom = (-14).rem
            width = 34.rem
            height = 34.rem
            background = radialGradient(
                RadialGradientShape.Circle,
                colorStop(glowWarm),
                stop(transparent, 70.pct),
            )
        }
    }

    INNER {
        maxWidth = 46.rem
        margin = Margin(0.px, auto)
    }

    STAGE {
        display = Display.inlineBlock
        lineHeight = number(0.0)
    }

    LOGO {
        display = Display.block
        width = clamp(7.rem, 16.vw, 10.rem)
        height = auto
        margin = Margin(0.px, auto)
        filter = dropShadow(0.px, 14.px, 28.px, glow)
    }

    TITLE {
        margin = Margin(1.5.rem, 0.px, 0.px)
        fontSize = clamp(2.25.rem, 5.vw, 3.25.rem)
        fontWeight = integer(700)
        letterSpacing = (-0.02).em
        lineHeight = number(1.1)
        color = `var`(accentHook, `var`(primaryColorHook))
    }

    supports(
        supportsDeclaration(webkitBackgroundClipName, BackgroundClip.text) or
            supportsDeclaration(PropertyName.backgroundClip, BackgroundClip.text),
    ) {
        TITLE {
            backgroundImage = linearGradient(
                120.deg,
                colorStop(accentDeep),
                colorStop(accentBright),
            )
            webkitBackgroundClip(BackgroundClip.text)
            backgroundClip = BackgroundClip.text
            color = transparent
            // `background-clip: text` only paints inside the padding box, so the tight line box
            // would leave the tail of "g" transparent; 0.06em was not enough at the clamped size.
            paddingBottom = 0.14.em
        }
    }

    TAGLINE {
        maxWidth = 34.rem
        margin = Margin(1.25.rem, auto, 0.px)
        fontSize = clamp(1.05.rem, 2.2.vw, 1.25.rem)
        lineHeight = number(1.65)
        color = mutedText
    }

    ACTIONS {
        display = Display.flex
        flexWrap = FlexWrap.wrap
        justifyContent = JustifyContent.center
        rowGap = 0.75.rem
        columnGap = 1.rem
        marginTop = 2.25.rem
    }

    BADGES {
        display = Display.flex
        flexWrap = FlexWrap.wrap
        alignItems = AlignItems.center
        justifyContent = JustifyContent.center
        rowGap = 0.5.rem
        columnGap = 0.5.rem
        marginTop = 2.rem
    }

    // The logo floats up and down forever. A keyframes rule has to live in a sheet (there is no
    // inline form), and it is declared after the animation so the rule reads like the CSS it
    // serializes to.
    "${AtRules.keyframes} $FLOAT" {
        "0%" {
            transform = translatey((-4).px)
        }

        "50%" {
            transform = translatey(4.px)
        }

        "100%" {
            transform = translatey((-4).px)
        }
    }

    // Motion is opt-in: a reader who asked the system for reduced motion gets a still logo rather
    // than a page that cannot be read (nothing static sets `transform` here).
    `@media`(prefersReducedMotion(PrefersReducedMotion.noPreference)) {
        LOGO {
            animationName = ident(FLOAT)
            animationDuration = 7.s
            animationTimingFunction = AnimationTimingFunction.easeInOut
            animationIterationCount = AnimationIterationCount.infinite
            willChange = ident("transform")
        }
    }

    `@media`(MediaType.screen and maxWidth(576.px)) {
        ACTIONS {
            flexDirection = FlexDirection.column
            alignItems = AlignItems.stretch
        }
    }
}
