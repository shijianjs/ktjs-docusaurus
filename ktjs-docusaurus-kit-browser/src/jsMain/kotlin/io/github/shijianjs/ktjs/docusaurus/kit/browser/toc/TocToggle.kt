package io.github.shijianjs.ktjs.docusaurus.kit.browser.toc

import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.Pseudos
import io.github.shijianjs.ktjs.dom.css.dsl.Selectors
import io.github.shijianjs.ktjs.dom.css.dsl.attributeSelector
import io.github.shijianjs.ktjs.dom.css.dsl.compound
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.nextSibling
import io.github.shijianjs.ktjs.dom.css.dsl.pseudo
import io.github.shijianjs.ktjs.dom.css.dsl.pseudoClass
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.dom.webcomponent.attr.attr
import js.array.jsArrayOf
import js.array.toList
import js.globals.globalThis
import js.reflect.Reflect
import kotlin.js.JsName
import web.aria.AriaExpanded
import web.aria.`false`
import web.aria.`true`
import web.cssom.AlignItems
import web.cssom.Auto
import web.cssom.Border
import web.cssom.BoxShadow
import web.cssom.CSSStyleSheet
import web.cssom.Color
import web.cssom.Content
import web.cssom.Cursor
import web.cssom.PropertyName
import web.cssom.Display
import web.cssom.JustifyContent
import web.cssom.Length
import web.cssom.LineStyle
import web.cssom.None
import web.cssom.Padding
import web.cssom.Position
import web.cssom.Selector
import web.cssom.Transition
import web.cssom.TransitionTimingFunction
import web.cssom.center
import web.cssom.color.transparent
import web.cssom.constants.none
import web.cssom.deg
import web.cssom.ease
import web.cssom.end
import web.cssom.flex
import web.cssom.important
import web.cssom.integer
import web.cssom.minus
import web.cssom.number
import web.cssom.pct
import web.cssom.plus
import web.cssom.pointer
import web.cssom.px
import web.cssom.rem
import web.cssom.functions.rotate
import web.cssom.functions.rgb
import web.cssom.s
import web.cssom.functions.`var`
import web.cssom.solid
import web.cssom.sticky
import web.cssom.transform
import web.cssom.vh
import web.dom.ElementId
import web.dom.document
import web.events.EventHandler
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.HTMLElement
import web.html.HtmlTagName
import web.html.button
import web.storage.Storage
import web.storage.localStorage
import web.cssom.set
import web.cssom.color.black
import web.cssom.color.white

/**
 * `<ktjs-toc-toggle hide-label="…" show-label="…" storage-key="…">`
 *
 * A collapse/expand control for the desktop table of contents. The kit inserts this tag into the TOC
 * column, in front of the list; everything the control does is here, in the browser.
 *
 * Docusaurus only exposes `themeConfig.docs.sidebar.hideable` for the left sidebar; the right-hand
 * TOC has no such option (`themeConfig.tableOfContents` only takes heading levels). The tag is
 * therefore injected by the kit, and this element owns the button, the stored preference and the
 * layout switch.
 *
 * The element knows no Docusaurus selector: its own position is the description of the layout. The
 * parent is the TOC column, the next sibling is the list it controls, and the column's previous
 * sibling is the article column that takes the freed width. Those facts are expressed **once, in
 * CSS** ([pageRules]): the parent and the article are found with `:has()`, the list with a sibling
 * combinator, and the state is the `collapsed` attribute the delegate already writes. Nothing is
 * stored about them, so a route change that rebuilds the column needs no `refresh()` on this side —
 * the new nodes match the same rules — and removing the element simply stops the rules from
 * matching: no inline value is left behind to undo.
 *
 * Collapsing shrinks the column to a narrow strip instead of hiding it — the button lives in the
 * column, so hiding it would hide the only way back. Only the list is hidden inside the strip, and
 * the article grows into the freed width (its `flex` basis still says 75%, which is why the rule
 * gives it `flex-grow` and lifts the `!important` cap Docusaurus puts on `.docItemCol`).
 *
 * `collapsed` is the state: seeded from the stored preference on connect, toggled by the button, and
 * read again when the site rebuilds the layout and re-creates the element.
 */
class KtjsTocToggle : CustomElementAdapter() {
    private val button: HTMLButtonElement = HtmlTagName.button { type = ButtonType.button }

    /** `hide-label`: the button's label while the list is expanded. */
    @JsName("hideLabel")
    var hideLabel: String by attr(default = DEFAULT_HIDE_LABEL) { updateLabel() }

    /** `show-label`: the button's label while the list is collapsed. */
    @JsName("showLabel")
    var showLabel: String by attr(default = DEFAULT_SHOW_LABEL) { updateLabel() }

    /** `storage-key`: the `localStorage` key the choice is remembered under. */
    @JsName("storageKey")
    var storageKey: String by attr(default = DEFAULT_STORAGE_KEY)

    /** `collapsed`: whether the list is hidden; the page rules read the same attribute. */
    @JsName("collapsed")
    var collapsed: Boolean by attr(default = false) { updateLabel() }

    init {
        val shadow = attachStyledShadow(SHEET)
        button.onclick = EventHandler {
            collapsed = !collapsed
            storePreference(collapsed)
        }
        shadow.appendChild(button)
    }

    override fun connectedCallback() {
        installPageRules()

        // The attributes, then the preference: where the two disagree, the stored choice wins.
        super.connectedCallback()
        collapsed = readPreference()
        updateLabel()
    }

    /**
     * Adopts the rules that describe this element's surroundings into the document, once.
     *
     * They belong to the *page* rather than to the shadow root: the column, the list and the article
     * are Docusaurus's nodes, outside this element's tree. Adopting a constructed sheet is what makes
     * that a static description instead of a sequence of inline writes — and it costs nothing on
     * pages that have no toggle, because every selector starts at `ktjs-toc-toggle`.
     */
    private fun installPageRules() {
        if (pageRulesInstalled) return
        pageRulesInstalled = true
        document.adoptedStyleSheets = jsArrayOf(
            *document.adoptedStyleSheets.toList().toTypedArray(),
            pageRules(tagName.lowercase()),
        )
    }

    /** Writes the label and the two ARIA facts that follow the state. */
    private fun updateLabel() {
        val label = if (collapsed) showLabel else hideLabel
        button.ariaLabel = label
        button.title = label
        // `aria-expanded` is a union of "true" / "false": the typed property takes the kotlin-browser
        // constant, not a hand-written string.
        button.ariaExpanded = if (collapsed) AriaExpanded.`false` else AriaExpanded.`true`

        val list = nextElementSibling as? HTMLElement ?: return
        // `aria-controls` has no string property in kotlin-browser (only `ariaControlsElements`), so
        // the relationship id is the one place here that still has to be written as an attribute.
        button.setAttribute("aria-controls", listId(list))
    }

    /** The list's own id, or one this element gives it; the theme's list usually has none. */
    private fun listId(list: HTMLElement): String {
        val existing = list.getAttribute("id")
        if (!existing.isNullOrEmpty()) return existing
        list.id = ElementId(LIST_ID)
        return LIST_ID
    }

    private fun readPreference(): Boolean = try {
        localStorageOrNull()?.getItem(storageKey) == "true"
    } catch (_: Throwable) {
        // Storage may be unavailable (private mode, blocked cookies). The toggle still works for the
        // current page; the choice is just not remembered.
        false
    }

    private fun storePreference(value: Boolean) {
        try {
            localStorageOrNull()?.setItem(storageKey, value.toString())
        } catch (_: Throwable) {
            // Same as above: losing the preference is harmless.
        }
    }

    companion object : KtjsTocToggleDefaultReference() {

        /** Fallbacks used when the kit does not pass `hide-label` / `show-label`. */
        const val DEFAULT_HIDE_LABEL: String = "Collapse table of contents"
        const val DEFAULT_SHOW_LABEL: String = "Expand table of contents"
        const val DEFAULT_STORAGE_KEY: String = "ktjs:toc-collapsed"

        private const val LIST_ID = "ktjs-doc-toc"
    }
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** Adopting the page rules is once per document, not once per element. */
private var pageRulesInstalled = false

/** The navbar height every offset is measured against; `0px` when the theme does not set it. */
private val navbarHeight: Length =
    `var`(PropertyName<Length>("--ifm-navbar-height"), 0.px)

/** Theme hooks this one element reads; they are its own, so they stay in its file. */
private val surfaceHook = PropertyName<Color>("--ifm-background-surface-color")
private val textHook = PropertyName<Color>("--ifm-font-color-base")

/** The column width is page-level only, so it is written through the typed custom-property slot. */
private val COLUMN_WIDTH: PropertyName<Length> = PropertyName("--ifm-col-width")

/**
 * Everything the button cannot say about itself, and the state's two variants: the pin (sticky, under
 * the navbar), the pill with its hover, the arrow, and the arrow's rotation when collapsed.
 */
private val SHEET: CSSStyleSheet = cssSheet {
    ":host" {
        position = Position.sticky
        top = navbarHeight + 0.5.rem
        zIndex = integer(1)
        display = Display.flex
        justifyContent = JustifyContent.end
        marginBlockEnd = 0.5.rem
    }

    ":host([collapsed])" {
        justifyContent = JustifyContent.center
    }

    ":host > button" {
        display = Display.flex
        alignItems = AlignItems.center
        justifyContent = JustifyContent.center
        width = 2.rem
        height = 2.rem
        padding = Padding(0.px, 0.px)
        border = Border(0.px, none, transparent)
        borderRadius = 999.px
        background = `var`(surfaceHook, white)
        boxShadow = BoxShadow(0.px, 2.px, 8.px, rgb(0, 0, 0, 0.18))
        opacity = number(0.85)
        cursor = Cursor.pointer
        color = `var`(textHook, black)

        Pseudos.hover {
            opacity = number(1.0)
        }

        Pseudos.before {
            content = Content()
            width = 0.45.rem
            height = 0.45.rem
            borderInlineStart = Border(2.px, LineStyle.solid, `var`(textHook, black))
            borderBlockStart = Border(2.px, LineStyle.solid, `var`(textHook, black))
            // A start/top corner rotated by 45° is the usual upward chevron; 135° turns the same
            // corner into `›`, which is the direction the TOC collapses towards.
            transform = rotate(135.deg)
            transition = Transition(
                PropertyName.transform,
                0.15.s,
                TransitionTimingFunction.ease,
            )
        }
    }

    ":host([collapsed]) > button" {
        Pseudos.before {
            // Expanded is `›`, so the way back has to be `‹`: a reader who collapsed the column
            // expects the control to point where the list will reappear.
            transform = rotate(315.deg)
        }
    }
}

/**
 * The element's surroundings, as rules on the document: the list it controls and the two columns
 * whose widths trade places.
 *
 * Every selector starts at this element's own tag, so the sheet is inert on a page without a toggle
 * and cannot reach anything else. `:has()` is the piece that finds the two columns: the parent (the
 * TOC column) and the element before it (the article column). `+ *` requires a list after the toggle,
 * which is also the guard that keeps a standalone toggle from restyling its host.
 *
 * [tag] is the element's own `tagName`, lower-cased — the tag is spelled here once, and the spelling
 * comes from the element rather than from a second constant.
 */
private fun pageRules(tag: String): CSSStyleSheet {
    val toggle = Selector(tag)
    val collapsed = compound(toggle, attributeSelector(KtjsTocToggleDefaultReference.COLLAPSED))
    // A relative selector's leading combinator has no typed form; the composed parts stay typed.
    val has = pseudoClass("has")
    val expanded = compound(toggle, pseudo(pseudoClass("not"), attributeSelector(KtjsTocToggleDefaultReference.COLLAPSED)))
    val list = toggle nextSibling Selectors.universal
    val hiddenList = collapsed nextSibling Selectors.universal
    val pinnedList = expanded nextSibling Selectors.universal
    val column = pseudo(has, Selector("> $collapsed + *"))
    val article = pseudo(has, Selector("+ * > $collapsed + *"))

    return cssSheet {
        // While expanded, the list is pushed below the button. Anchoring this on `:not([collapsed])`
        // is what gives the rule an attribute's weight: a bare `ktjs-toc-toggle` is a type selector,
        // and the theme's own `top` on the list comes from a class — the class would win.
        pinnedList {
            top = navbarHeight + 3.rem
            maxHeight = 100.vh - navbarHeight - 4.rem
        }

        hiddenList {
            display = none
        }

        // The column holding the toggle.
        column {
            this[COLUMN_WIDTH] = 2.5.rem
            padding = Padding(0.px, 0.px)
        }

        // The column before it: the article, which grows into the freed width. Its own `flex`
        // shorthand still says 75%, and `.docItemCol` caps `max-width` at 75% with `!important` —
        // hence both `flex-grow` and the `!important` here.
        article {
            flexGrow = number(1.0)
            maxWidth = important(100.pct)
        }
    }
}

/**
 * `localStorage`, or `null` where the environment has no Web Storage.
 *
 * The site is also built and prerendered in Node, where the global does not exist and touching it
 * throws `ReferenceError`; the presence check has to happen before the official `web.storage` value
 * is read.
 */
private fun localStorageOrNull(): Storage? =
    if (Reflect.has(globalThis, "localStorage")) localStorage else null
