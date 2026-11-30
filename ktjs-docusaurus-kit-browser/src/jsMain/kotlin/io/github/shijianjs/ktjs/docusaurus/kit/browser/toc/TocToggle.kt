package io.github.shijianjs.ktjs.docusaurus.kit.browser.toc

import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.Pseudos
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.setCustomProperty
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.dom.webcomponent.attr.attr
import js.globals.globalThis
import js.reflect.Reflect
import kotlin.js.JsName
import web.aria.AriaExpanded
import web.aria.`false`
import web.aria.`true`
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.BoxShadow
import web.cssom.CSSStyleSheet
import web.cssom.Color
import web.cssom.Content
import web.cssom.Cursor
import web.cssom.CustomPropertyName
import web.cssom.Display
import web.cssom.JustifyContent
import web.cssom.Length
import web.cssom.LineStyle
import web.cssom.NamedColor
import web.cssom.None
import web.cssom.Padding
import web.cssom.Position
import web.cssom.PropertyName
import web.cssom.Transition
import web.cssom.TransitionTimingFunction
import web.cssom.deg
import web.cssom.integer
import web.cssom.minus
import web.cssom.number
import web.cssom.pct
import web.cssom.plus
import web.cssom.px
import web.cssom.rem
import web.cssom.rotate
import web.cssom.rgb
import web.cssom.s
import web.cssom.`var`
import web.cssom.vh
import web.dom.ElementId
import web.events.EventHandler
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.HTMLElement
import web.html.HtmlTagName
import web.html.button
import web.storage.Storage
import web.storage.localStorage

/**
 * `<ktjs-toc-toggle hide-label="…" show-label="…" storage-key="…">`
 *
 * A collapse/expand control for the desktop table of contents. The kit inserts this tag into the TOC
 * column, before the list; everything the control does is here, in the browser.
 *
 * Docusaurus only exposes `themeConfig.docs.sidebar.hideable` for the left sidebar; the right-hand
 * TOC has no such option (`themeConfig.tableOfContents` only takes heading levels). The tag is
 * therefore injected by the kit, and this element owns the button, the stored preference and the
 * layout switch.
 *
 * The element knows no Docusaurus selector: its own position is the description of the layout it
 * changes. The parent is the TOC column, the next sibling is the list it controls, and the column's
 * previous sibling is the article column that takes the freed width.
 *
 * Collapsing shrinks the column to a narrow strip instead of hiding it — the button lives in the
 * column, so hiding it would hide the only way back. Only the list is hidden inside the strip, and
 * the article is widened to the full row: hiding the list alone would leave the column's 25% empty,
 * because Infima sizes the article with `.col--9` rather than with a flex ratio.
 *
 * Those three nodes are Docusaurus's, not this element's: they live outside the shadow root, so the
 * rules that restyle them cannot come from [SHEET] and no class of this bundle reaches them. The
 * switch is therefore written inline, on exactly the properties it changes — this is the one place
 * in the bundle that inline style is not a compromise but the only handle there is.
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

    /** `collapsed`: whether the list is hidden; also the state the layout is derived from. */
    @JsName("collapsed")
    var collapsed: Boolean by attr(default = false) { change ->
        applyLayout(change.newValue)
        updateLabel()
    }

    /** The nodes whose layout the toggle changes, held while connected. */
    private var column: HTMLElement? = null
    private var list: HTMLElement? = null
    private var article: HTMLElement? = null

    init {
        val shadow = attachStyledShadow(SHEET)
        button.onclick = EventHandler {
            collapsed = !collapsed
            storePreference(collapsed)
        }
        shadow.appendChild(button)
    }

    override fun connectedCallback() {
        pickLayoutNodes()

        // The attributes, then the preference: where the two disagree, the stored choice wins.
        super.connectedCallback()
        pinList()
        collapsed = readPreference()
        applyLayout(collapsed)
        updateLabel()
    }

    /**
     * Restores the layout it changed. The column is rebuilt on the next route, but the nodes it
     * touched can outlive this element when the TOC is dropped (a resize, a page without headings),
     * and a column left at the strip width would stay collapsed with no control to bring it back.
     */
    override fun disconnectedCallback() {
        applyLayout(false)
        unpinList()
        forgetLayoutNodes()
    }

    /** Reads the three nodes from the element's position; `null` when it stands alone. */
    private fun pickLayoutNodes() {
        column = parentElement
        list = nextElementSibling as? HTMLElement
        article = column?.previousElementSibling as? HTMLElement
    }

    private fun forgetLayoutNodes() {
        column = null
        list = null
        article = null
    }

    /**
     * Pushes the list down by the button's own height, which is what keeps the two apart: both are
     * sticky under the navbar, and the list's own offset comes from a hashed CSS module.
     */
    private fun pinList() {
        val toc = list ?: return
        toc.inlineStyle.top = navbarHeight + 3.rem
        toc.inlineStyle.maxHeight = 100.vh - navbarHeight - 4.rem
    }

    /** Takes the offsets back, so a list that outlives this element keeps the theme's own values. */
    private fun unpinList() {
        val toc = list ?: return
        toc.style.removeProperty("top")
        toc.style.removeProperty("max-height")
    }

    /** Applies one of the two states; without a list there is nothing to collapse. */
    private fun applyLayout(value: Boolean) {
        if (list == null) return
        if (value) collapse() else expand()
    }

    /** Narrows the column, hides the list inside it and gives the freed width to the article. */
    private fun collapse() {
        column?.let { element ->
            // Custom properties go through setCustomProperty: the typed index would land as an
            // expando on the declaration instead of a declaration.
            element.setCustomProperty(COLUMN_WIDTH, 2.5.rem)
            element.inlineStyle.padding = Padding(0.px, 0.px)
        }
        list?.inlineStyle?.display = None.none
        article?.let { element ->
            // Docusaurus pins the article to 75% with `!important` in a hashed CSS module, so the
            // override needs the same priority. `important(…)` is not the tool here: it appends the
            // flag to the *value* (`"100% !important"`), which CSSOM rejects when it is assigned to
            // `style.maxWidth`, and the declaration silently disappears. The priority is its own
            // argument on `setProperty`; the value keeps its type.
            element.style.setProperty("max-width", 100.pct.toString(), "important")
        }
    }

    /** Removes exactly what [collapse] wrote, so the theme's own values are back in charge. */
    private fun expand() {
        column?.let { element ->
            element.setCustomProperty(COLUMN_WIDTH, null)
            element.style.removeProperty("padding")
        }
        list?.style?.removeProperty("display")
        article?.style?.removeProperty("max-width")
    }

    /** Writes the label and the two ARIA facts that follow the state. */
    private fun updateLabel() {
        val label = if (collapsed) showLabel else hideLabel
        button.ariaLabel = label
        button.title = label
        // `aria-expanded` is a union of "true" / "false": the typed property takes the kotlin-browser
        // constant, not a hand-written string.
        button.ariaExpanded = if (collapsed) AriaExpanded.`false` else AriaExpanded.`true`

        val toc = list ?: return
        // `aria-controls` has no string property in kotlin-browser (only `ariaControlsElements`), so
        // the relationship id is the one place here that still has to be written as an attribute.
        button.setAttribute("aria-controls", tocId(toc))
    }

    /** The list's own id, or one this element gives it; the theme's list usually has none. */
    private fun tocId(toc: HTMLElement): String {
        val existing = toc.getAttribute("id")
        if (!existing.isNullOrEmpty()) return existing
        toc.id = ElementId(TOC_ID)
        return TOC_ID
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

        private const val TOC_ID = "ktjs-doc-toc"
    }
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The navbar height every offset is measured against; `0px` when the theme does not set it. */
private val navbarHeight: Length =
    `var`(CustomPropertyName<Length>("--ifm-navbar-height"), 0.px)

/** Theme hooks this one element reads; they are its own, so they stay in its file. */
private val surfaceHook = CustomPropertyName<Color>("--ifm-background-surface-color")
private val textHook = CustomPropertyName<Color>("--ifm-font-color-base")

/** The column width is inline-only, so it is set through the typed custom-property slot. */
private val COLUMN_WIDTH: CustomPropertyName<Length> = CustomPropertyName("--ifm-col-width")

/**
 * What the button cannot express inline, and what the state has to say about it: the pin (sticky,
 * under the navbar), the pill with its hover, the arrow, and the arrow's rotation when collapsed.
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
        border = Border(0.px, None.none, Color.transparent)
        borderRadius = 999.px
        background = `var`(surfaceHook, NamedColor.white)
        boxShadow = BoxShadow(0.px, 2.px, 8.px, rgb(0, 0, 0, 0.18))
        opacity = number(0.85)
        cursor = Cursor.pointer
        color = `var`(textHook, NamedColor.black)

        Pseudos.hover {
            opacity = number(1.0)
        }

        Pseudos.before {
            content = Content()
            width = 0.45.rem
            height = 0.45.rem
            borderInlineStart = Border(2.px, LineStyle.solid, `var`(textHook, NamedColor.black))
            borderBlockStart = Border(2.px, LineStyle.solid, `var`(textHook, NamedColor.black))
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
 * `localStorage`, or `null` where the environment has no Web Storage.
 *
 * The site is also built and prerendered in Node, where the global does not exist and touching it
 * throws `ReferenceError`; the presence check has to happen before the official `web.storage` value
 * is read.
 */
private fun localStorageOrNull(): Storage? =
    if (Reflect.has(globalThis, "localStorage")) localStorage else null
