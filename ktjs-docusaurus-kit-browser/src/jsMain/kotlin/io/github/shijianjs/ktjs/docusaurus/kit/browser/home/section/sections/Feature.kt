package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section.sections

import io.github.shijianjs.ktjs.docusaurus.kit.browser.KTJS_RESET
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accent
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentSoft
import io.github.shijianjs.ktjs.docusaurus.kit.browser.cardBackgroundHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.cardBorderHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.mutedText
import io.github.shijianjs.ktjs.docusaurus.kit.browser.primaryColorHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.shadowHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.surfaceColorHook
import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.Pseudos
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.dom.webcomponent.attr.AttributeName
import io.github.shijianjs.ktjs.dom.webcomponent.attr.attr
import io.github.shijianjs.ktjs.iconify.IconifyIconElement
import io.github.shijianjs.ktjs.iconify.IconifyIconTagName
import io.github.shijianjs.ktjs.iconify.StringOrIconifyIcon
import kotlin.js.JsName
import web.aria.AriaHidden
import web.aria.`true`
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.BoxShadow
import web.cssom.CSSStyleSheet
import web.cssom.ClassName
import web.cssom.Display
import web.cssom.FlexDirection
import web.cssom.JustifyContent
import web.cssom.LineStyle
import web.cssom.Margin
import web.cssom.PropertyName
import web.cssom.Transition
import web.cssom.TransitionTimingFunction
import web.cssom.borderColor
import web.cssom.boxShadow
import web.cssom.center
import web.cssom.column
import web.cssom.ease
import web.cssom.flex
import web.cssom.inlineFlex
import web.cssom.integer
import web.cssom.many
import web.cssom.number
import web.cssom.pct
import web.cssom.px
import web.cssom.rem
import web.cssom.functions.rgb
import web.cssom.s
import web.cssom.functions.`var`
import web.cssom.solid
import web.html.HTMLHeadingElement
import web.html.HTMLParagraphElement
import web.html.HTMLElement
import web.html.HtmlTagName
import web.cssom.color.white

/**
 * `<ktjs-feature icon="lucide:…" title="…">details</ktjs-feature>` — one card in a
 * [`KtjsFeatures`] grid.
 *
 * Renders itself into a shadow root, so the parent only lays the cards out. Everything about the card
 * — its surface, the accent chip above the title, the `:hover` lift — is in [SHEET]; the two
 * attributes are `attr` delegates and the card body is the element's own text.
 */
class KtjsFeature : CustomElementAdapter() {
    private val shadow = attachStyledShadow(KTJS_RESET, SHEET)

    private val iconElement: IconifyIconElement = IconifyIconTagName.iconifyIcon {
        classList.add(GLYPH)
        ariaHidden = AriaHidden.`true`
    }

    private val headingElement: HTMLHeadingElement = HtmlTagName.h3 { classList.add(TITLE) }

    private val detailsElement: HTMLParagraphElement = HtmlTagName.p { classList.add(DETAILS) }

    /** `icon`: an Iconify name for the chip above the title. */
    @JsName("iconName")
    @AttributeName("icon")
    var iconName: String by attr { change -> iconElement.icon = StringOrIconifyIcon(change.newValue) }

    /** `title`: the card's heading; named `titleText` because `HTMLElement.title` is the tooltip. */
    @JsName("titleText")
    @AttributeName("title")
    var titleText: String by attr { change -> headingElement.textContent = change.newValue }

    init {
        shadow.appendChild(
            HtmlTagName.article {
                classList.add(CARD)
                +HtmlTagName.span {
                    classList.add(CHIP)
                    +iconElement
                }
                +headingElement
                +detailsElement
            },
        )
    }

    override fun connectedCallback() {
        detailsElement.textContent = textContent?.trim().orEmpty()
        super.connectedCallback()
    }

    companion object : KtjsFeatureDefaultReference()
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The card and the four nodes inside it. */
private val CARD: ClassName = ClassName("ktjs-feature-card")
private val CHIP: ClassName = ClassName("ktjs-feature-chip")
private val GLYPH: ClassName = ClassName("ktjs-feature-glyph")
private val TITLE: ClassName = ClassName("ktjs-feature-title")
private val DETAILS: ClassName = ClassName("ktjs-feature-details")

/**
 * The card's whole look. The border / background / `:hover` lift are one block because the hover
 * rule repaints exactly those properties, and a card is only as tall as the tallest one in its row.
 */
private val SHEET: CSSStyleSheet = cssSheet {
    CARD {
        display = Display.flex
        flexDirection = FlexDirection.column
        height = 100.pct
        padding = 1.5.rem
        borderRadius = 1.rem
        border = Border(
            1.px,
            LineStyle.solid,
            `var`(cardBorderHook, rgb(127, 127, 127, 0.24)),
        )
        backgroundColor = `var`(cardBackgroundHook, `var`(surfaceColorHook, white))
        transition = many(
            Transition(PropertyName.borderColor, 0.2.s, TransitionTimingFunction.ease),
            Transition(PropertyName.boxShadow, 0.2.s, TransitionTimingFunction.ease),
        )

        Pseudos.hover {
            borderColor = `var`(accentHook, `var`(primaryColorHook))
            boxShadow = `var`(
                shadowHook,
                BoxShadow(0.px, 10.px, 24.px, rgb(31, 111, 235, 0.18)),
            )
        }
    }

    CHIP {
        display = Display.inlineFlex
        alignItems = AlignItems.center
        justifyContent = JustifyContent.center
        width = 2.5.rem
        height = 2.5.rem
        marginBottom = 1.rem
        borderRadius = 0.75.rem
        backgroundColor = accentSoft
        color = accent
    }

    GLYPH {
        fontSize = 1.375.rem
    }

    TITLE {
        margin = Margin(0.px, 0.px, 0.5.rem)
        fontSize = 1.0625.rem
        fontWeight = integer(600)
    }

    DETAILS {
        margin = 0.px
        fontSize = 0.9375.rem
        lineHeight = number(1.7)
        color = mutedText
    }
}
