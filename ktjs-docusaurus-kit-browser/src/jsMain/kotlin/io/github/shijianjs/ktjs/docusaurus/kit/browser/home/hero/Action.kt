package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.hero

import io.github.shijianjs.ktjs.docusaurus.kit.browser.KTJS_RESET
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentSoftHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.accentStrongHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.outlineBorderHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.primaryColorHook
import io.github.shijianjs.ktjs.docusaurus.kit.browser.shadowHook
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
import web.cssom.JustifyContent
import web.cssom.LineStyle
import web.cssom.None
import web.cssom.Padding
import web.cssom.PropertyName
import web.cssom.Transition
import web.cssom.TransitionTimingFunction
import web.cssom.backgroundColor
import web.cssom.borderColor
import web.cssom.boxShadow
import web.cssom.center
import web.cssom.color.transparent
import web.cssom.constants.none
import web.cssom.ease
import web.cssom.inlineFlex
import web.cssom.integer
import web.cssom.many
import web.cssom.number
import web.cssom.px
import web.cssom.rem
import web.cssom.functions.rgb
import web.cssom.s
import web.cssom.functions.`var`
import web.cssom.solid
import web.html.HTMLAnchorElement
import web.html.HTMLSpanElement
import web.html.HtmlTagName
import web.window.WindowTarget
import web.window._blank
import web.cssom.color.white
import web.cssom.color

/**
 * `kind` of a [`KtjsAction`]: `primary` is the filled pill, `secondary` the outlined one.
 *
 * The lower-cased constant name is what `kind="…"` matches; an unknown value reads as [Primary], the
 * same way any other unparsable attribute falls back to the delegate's default.
 */
enum class ActionKind(internal val className: ClassName) {
    Primary(ClassName("ktjs-button-primary")),
    Secondary(ClassName("ktjs-button-secondary")),
}

/**
 * `<ktjs-action kind="primary|secondary" href="…" icon="…">Label</ktjs-action>`
 *
 * A call-to-action pill. `secondary` actions open in a new tab and carry an Iconify glyph; the glyph
 * is dropped when `icon` is empty. All three attributes are `attr` delegates, so the pill follows
 * them: the named setters below update the node they own, wherever the change came from.
 *
 * The pill's box and both colour schemes live in [SHEET]; nothing about it is inline, because
 * `:hover` / `:focus-visible` have to repaint the same properties.
 */
class KtjsAction : CustomElementAdapter() {
    private val shadow = attachStyledShadow(KTJS_RESET, SHEET)

    private val labelElement: HTMLSpanElement = HtmlTagName.span()

    private val iconElement: IconifyIconElement = IconifyIconTagName.iconifyIcon {
        classList.add(ICON)
        ariaHidden = AriaHidden.`true`
    }

    private val anchor: HTMLAnchorElement = HtmlTagName.a {
        classList.add(BUTTON)
        +iconElement
        +labelElement
    }

    /** `kind`: which pill to paint; `secondary` also opens in a new tab. */
    @JsName("kind")
    var kind: ActionKind by attr(default = ActionKind.Primary) { change ->
        applyKind(change.newValue)
    }

    /** `href`: the link target; blank leaves the anchor without `href` instead of linking to the page. */
    @JsName("href")
    var href: String by attr { change ->
        if (change.newValue.isBlank()) {
            anchor.removeAttribute("href")
        } else {
            anchor.href = change.newValue
        }
    }

    /** `icon`: an Iconify name; blank removes the glyph from the pill. */
    @AttributeName("icon")
    @JsName("iconName")
    var iconName: String by attr { change -> applyIcon(change.newValue) }

    init {
        shadow.appendChild(anchor)
    }

    override fun connectedCallback() {
        // The label is the element's own text, not an attribute; the rest comes from the delegates.
        labelElement.textContent = textContent?.trim().orEmpty()
        super.connectedCallback()
    }

    /** Switches the two schemes by class, and opens `secondary` in a new tab. */
    private fun applyKind(kind: ActionKind) {
        anchor.classList.remove(ActionKind.Primary.className, ActionKind.Secondary.className)
        anchor.classList.add(kind.className)
        if (kind == ActionKind.Secondary) {
            anchor.target = WindowTarget._blank
            anchor.rel = "noopener noreferrer"
        } else {
            anchor.removeAttribute("target")
            anchor.removeAttribute("rel")
        }
    }

    /** Points the glyph at [name], or takes it out of the pill when [name] is blank. */
    private fun applyIcon(name: String) {
        if (name.isBlank()) {
            iconElement.remove()
            return
        }
        iconElement.icon = StringOrIconifyIcon(name)
        // The glyph is dropped from the pill while `icon` is empty; put it back in front of the label.
        if (iconElement.parentNode == null) anchor.insertBefore(iconElement, labelElement)
    }

    companion object : KtjsActionDefaultReference()
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The pill, its glyph, and the two schemes [ActionKind] switches between. */
private val BUTTON: ClassName = ClassName("ktjs-button")
private val ICON: ClassName = ClassName("ktjs-button-icon")

/**
 * Everything the pill is: its box, the transition that animates a state change, and the two colour
 * schemes with their `:hover` / `:focus-visible` states.
 */
private val SHEET: CSSStyleSheet = cssSheet {
    BUTTON {
        display = Display.inlineFlex
        alignItems = AlignItems.center
        justifyContent = JustifyContent.center
        columnGap = 0.5.rem
        padding = Padding(0.7.rem, 1.6.rem)
        borderRadius = 999.px
        fontSize = 1.rem
        fontWeight = integer(600)
        lineHeight = number(1.4)
        textDecorationLine = none
        border = Border(1.px, LineStyle.solid, transparent)
        transition = many(
            Transition(PropertyName.backgroundColor, 0.2.s, TransitionTimingFunction.ease),
            Transition(PropertyName.borderColor, 0.2.s, TransitionTimingFunction.ease),
            Transition(PropertyName.color, 0.2.s, TransitionTimingFunction.ease),
            Transition(PropertyName.boxShadow, 0.2.s, TransitionTimingFunction.ease),
        )
    }

    ICON {
        fontSize = 1.125.rem
    }

    ActionKind.Primary.className {
        backgroundColor = `var`(accentHook, `var`(primaryColorHook))
        borderColor = `var`(accentHook, `var`(primaryColorHook))
        color = white

        pseudos(Pseudos.hover, Pseudos.focusVisible) {
            backgroundColor = `var`(accentStrongHook, rgb(26, 95, 208))
            borderColor = `var`(accentStrongHook, rgb(26, 95, 208))
            color = white
            boxShadow = `var`(
                shadowHook,
                BoxShadow(0.px, 10.px, 24.px, rgb(31, 111, 235, 0.24)),
            )
        }
    }

    ActionKind.Secondary.className {
        backgroundColor = transparent
        borderColor = `var`(outlineBorderHook, rgb(127, 127, 127, 0.35))
        color = `var`(accentHook, `var`(primaryColorHook))

        pseudos(Pseudos.hover, Pseudos.focusVisible) {
            backgroundColor = `var`(accentSoftHook, rgb(31, 111, 235, 0.1))
            borderColor = `var`(accentHook, `var`(primaryColorHook))
            color = `var`(accentHook, `var`(primaryColorHook))
        }
    }
}
