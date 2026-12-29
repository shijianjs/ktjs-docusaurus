package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section.sections

import io.github.shijianjs.ktjs.docusaurus.kit.browser.KTJS_RESET
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accent
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.cardBackgroundHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.cardBorderHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.mutedText
import io.github.shijianjs.ktjs.docusaurus.kit.browser.primaryColorHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.shadowHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.subtleText
import io.github.shijianjs.ktjs.docusaurus.kit.browser.surfaceColorHook
import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.Pseudos
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.pseudos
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
import web.cssom.Color
import web.cssom.Display
import web.cssom.FlexDirection
import web.cssom.LineStyle
import web.cssom.None
import web.cssom.Padding
import web.cssom.PropertyName
import web.cssom.Transition
import web.cssom.TransitionTimingFunction
import web.cssom.borderColor
import web.cssom.boxShadow
import web.cssom.center
import web.cssom.column
import web.cssom.constants.none
import web.cssom.ease
import web.cssom.flex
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
import web.html.HTMLAnchorElement
import web.html.HTMLSpanElement
import web.html.HtmlTagName
import web.cssom.color.white

/**
 * `<ktjs-step href="…" title="…">details</ktjs-step>` — one link card in a [`KtjsNextSteps`] grid.
 *
 * The whole card is the anchor, so it renders itself into a shadow root and the parent only lays it
 * out. Its surface, the `:hover` / `:focus-visible` lift and the three type sizes are in [SHEET];
 * `href` and `title` are `attr` delegates and the card body is the element's own text.
 */
class KtjsStep : CustomElementAdapter() {
    private val shadow = attachStyledShadow(KTJS_RESET, SHEET)

    private val headingElement: HTMLSpanElement = HtmlTagName.span { classList.add(TITLE) }

    private val detailsElement: HTMLSpanElement = HtmlTagName.span { classList.add(DETAILS) }

    private val arrow: IconifyIconElement = IconifyIconTagName.iconifyIcon {
        classList.add(ARROW)
        icon = StringOrIconifyIcon("lucide:arrow-right")
        ariaHidden = AriaHidden.`true`
    }

    private val anchor: HTMLAnchorElement = HtmlTagName.a {
        classList.add(CARD)
        +HtmlTagName.span {
            classList.add(BODY)
            +headingElement
            +detailsElement
        }
        +arrow
    }

    /** `href`: where the card links to; blank leaves the anchor without `href`. */
    @JsName("href")
    var href: String by attr { change ->
        if (change.newValue.isBlank()) {
            anchor.removeAttribute("href")
        } else {
            anchor.href = change.newValue
        }
    }

    /** `title`: the card's heading; named `titleText` because `HTMLElement.title` is the tooltip. */
    @JsName("titleText")
    @AttributeName("title")
    var titleText: String by attr { change -> headingElement.textContent = change.newValue }

    init {
        shadow.appendChild(anchor)
    }

    override fun connectedCallback() {
        detailsElement.textContent = textContent?.trim().orEmpty()
        super.connectedCallback()
    }

    companion object : KtjsStepDefaultReference()
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The card, the text column inside it and the three nodes that column stacks. */
private val CARD: ClassName = ClassName("ktjs-next-card")
private val BODY: ClassName = ClassName("ktjs-next-body")
private val TITLE: ClassName = ClassName("ktjs-next-title")
private val DETAILS: ClassName = ClassName("ktjs-next-details")
private val ARROW: ClassName = ClassName("ktjs-next-arrow")

/** The card's surface and its `:hover` / `:focus-visible` lift. */
private val SHEET: CSSStyleSheet = cssSheet {
    CARD {
        display = Display.flex
        alignItems = AlignItems.center
        columnGap = 1.rem
        height = 100.pct
        padding = Padding(1.25.rem, 1.375.rem)
        borderRadius = 0.875.rem
        color = Color("inherit")
        textDecorationLine = none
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

        pseudos(Pseudos.hover, Pseudos.focusVisible) {
            borderColor = `var`(accentHook, `var`(primaryColorHook))
            boxShadow = `var`(
                shadowHook,
                BoxShadow(0.px, 10.px, 24.px, rgb(31, 111, 235, 0.18)),
            )
        }
    }

    BODY {
        display = Display.flex
        flexGrow = number(1.0)
        flexDirection = FlexDirection.column
        rowGap = 0.25.rem
        minWidth = 0.px
    }

    TITLE {
        fontSize = 1.rem
        fontWeight = integer(600)
        color = accent
    }

    DETAILS {
        fontSize = 0.9.rem
        lineHeight = number(1.6)
        color = mutedText
    }

    ARROW {
        flexShrink = number(0.0)
        fontSize = 1.25.rem
        color = subtleText
    }
}
