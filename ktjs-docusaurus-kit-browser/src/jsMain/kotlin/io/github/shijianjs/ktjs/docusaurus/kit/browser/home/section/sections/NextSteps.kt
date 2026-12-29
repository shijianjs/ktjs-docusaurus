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
import web.cssom.Auto
import web.cssom.CSSStyleSheet
import web.cssom.ClassName
import web.cssom.Display
import web.cssom.Margin
import web.cssom.constants.auto
import web.cssom.grid
import web.cssom.px
import web.cssom.rem
import web.html.HTMLDivElement
import web.html.HtmlTagName

/**
 * `<ktjs-next-steps section-title="…">` with `<ktjs-step>` children.
 *
 * Same shape as [`KtjsFeatures`]: the shared section band plus a grid whose default slot holds the
 * child cards. Only the grid differs — wider columns, narrower band — so only the grid is in [SHEET].
 */
class KtjsNextSteps : CustomElementAdapter() {
    private val shadow = attachStyledShadow(KTJS_RESET, SECTION_BAND_SHEET, SHEET)

    private val section: SectionBand = sectionBand()

    private val grid: HTMLDivElement = HtmlTagName.div {
        classList.add(GRID)
        +HtmlTagName.slot()
    }

    /** `section-title`: the heading above the grid. */
    @JsName("sectionTitle")
    var sectionTitle: String by attr { change -> section.setTitle(change.newValue) }

    init {
        section.body.appendChild(grid)
        shadow.appendChild(section.root)
    }

    companion object : KtjsNextStepsDefaultReference()
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The link cards flow into two 20rem columns at most, centred under the heading. */
private val GRID: ClassName = ClassName("ktjs-next-grid")

private val SHEET: CSSStyleSheet = cssSheet {
    GRID {
        display = Display.grid
        gridTemplateColumns = autoFitGrid(20.rem)
        rowGap = 1.rem
        columnGap = 1.rem
        maxWidth = 54.rem
        margin = Margin(2.75.rem, auto, 0.px)
    }
}
