package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section.sections

import io.github.shijianjs.ktjs.docusaurus.kit.browser.KTJS_RESET
import io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section.SECTION_BAND_SHEET
import io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section.SectionBand
import io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section.autoFitGrid
import io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section.sectionBand
import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.dom.webcomponent.attr.attr
import kotlin.js.JsName
import web.cssom.CSSStyleSheet
import web.cssom.ClassName
import web.cssom.Display
import web.cssom.grid
import web.cssom.px
import web.cssom.rem
import web.html.HTMLDivElement
import web.html.HtmlTagName

/**
 * `<ktjs-features section-title="…" tinted>` with `<ktjs-feature>` children.
 *
 * Renders into a shadow root: the shared section band ([sectionBand]) plus a grid whose default slot
 * holds the child cards. Each `<ktjs-feature>` renders its own card, so this element only owns the
 * layout of the grid — its own rule, in [SHEET], so it is not restated in `ktjs-next-steps`.
 */
class KtjsFeatures : CustomElementAdapter() {
    private val shadow = attachStyledShadow(KTJS_RESET, SECTION_BAND_SHEET, SHEET)

    private val section: SectionBand = sectionBand()

    private val grid: HTMLDivElement = HtmlTagName.div {
        classList.add(GRID)
        +HtmlTagName.slot()
    }

    /** `section-title`: the heading above the grid. */
    @JsName("sectionTitle")
    var sectionTitle: String by attr { change -> section.setTitle(change.newValue) }

    /** `tinted`: paints the band with the section tint; a boolean attribute, so presence means `true`. */
    @JsName("tinted")
    var tinted: Boolean by attr { change -> section.setTinted(change.newValue) }

    init {
        section.body.appendChild(grid)
        shadow.appendChild(section.root)
    }

    companion object : KtjsFeaturesDefaultReference()
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The grid the cards flow into; the band above it is painted by the shared sheet. */
private val GRID: ClassName = ClassName("ktjs-features-grid")

/** As many 17rem columns as fit, so a phone gets one and a wide page gets three or four. */
private val SHEET: CSSStyleSheet = cssSheet {
    GRID {
        display = Display.grid
        gridTemplateColumns = autoFitGrid(17.rem)
        rowGap = 1.25.rem
        columnGap = 1.25.rem
        marginTop = 2.75.rem
    }
}
