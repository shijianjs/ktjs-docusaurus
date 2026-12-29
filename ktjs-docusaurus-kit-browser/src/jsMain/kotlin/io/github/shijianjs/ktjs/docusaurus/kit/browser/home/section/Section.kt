package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.section

import io.github.shijianjs.ktjs.docusaurus.kit.browser.sectionTint
import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.className
import io.github.shijianjs.ktjs.dom.css.dsl.compound
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.unaryPlus
import js.reflect.unsafeCast
import web.cssom.Auto
import web.cssom.CSSStyleSheet
import web.cssom.ClassName
import web.cssom.GridTemplateTracks
import web.cssom.Length
import web.cssom.Margin
import web.cssom.Padding
import web.cssom.Selector
import web.cssom.TextAlign
import web.cssom.center
import web.cssom.constants.auto
import web.cssom.functions.clamp
import web.cssom.em
import web.cssom.minus
import web.cssom.pct
import web.cssom.px
import web.cssom.rem
import web.cssom.vw
import web.html.HTMLDivElement
import web.html.HTMLHeadingElement
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * The band a card section sits in: a full-bleed surface, a centred content column and its title.
 *
 * `ktjs-features` and `ktjs-next-steps` are the same band with different cards inside, and the band
 * is one look that has to stay identical in both — that is real sharing, so it is built once here and
 * painted by [SECTION_SHEET], which both elements adopt. The cards themselves belong to the elements
 * that render them.
 *
 * This is a container the two section elements compose, not a base class they extend: they append
 * their grid to [body] and never touch [root] or the heading. The `tinted` state is a class on [root],
 * so it is one rule rather than an inline value restated on every instance.
 */
internal class SectionBand(
    val root: HTMLElement,
    val body: HTMLDivElement,
    private val heading: HTMLHeadingElement,
) {
    /** Writes the heading; `section-title` is the only text the band carries. */
    fun setTitle(text: String) {
        heading.textContent = text
    }

    /** Paints or unpaints the tint background; the rule itself is static (see [SECTION_BAND_SHEET]). */
    fun setTinted(value: Boolean) {
        root.classList.toggle(TINTED, value)
    }
}

/** Builds the band: `<section class="ktjs-band"><div class="ktjs-band-body"><h2/></div></section>`. */
internal fun sectionBand(): SectionBand {
    val heading = HtmlTagName.h2 { classList.add(HEADING) }
    val body = HtmlTagName.div {
        classList.add(BODY)
        +heading
    }
    val root = HtmlTagName.section {
        classList.add(BAND)
        +body
    }
    return SectionBand(root, body, heading)
}

/**
 * `repeat(auto-fit, minmax(min(<minColumn>, 100%), 1fr))` — as many columns as fit, never narrower
 * than [minColumn], never overflowing a phone.
 *
 * Written as text because cssom's `minmax` takes `GridAutoTracks` on both sides and a `min()` of two
 * lengths is not one; this is the escape hatch `unsafeCast` exists for.
 */
internal fun autoFitGrid(minColumn: Length): GridTemplateTracks =
    unsafeCast("repeat(auto-fit, minmax(min($minColumn, 100%), 1fr))")

/** The three nodes of the band, plus the tint state the two section elements switch. */
private val BAND: ClassName = ClassName("ktjs-band")
private val BODY: ClassName = ClassName("ktjs-band-body")
private val HEADING: ClassName = ClassName("ktjs-band-heading")
private val TINTED: ClassName = ClassName("is-tinted")

/** `.ktjs-band.is-tinted` — the tinted variant, named because a `vararg` factory cannot take a block. */
private val TINTED_BAND: Selector = compound(className(BAND), className(TINTED))

/**
 * The band's look, shared by the two elements that sit in it: the full bleed, the centred column, the
 * clamped heading, and the tinted variant.
 *
 * The band reaches the window edges by measuring against the viewport: the MDX page caps its container
 * at `--ifm-container-width-xl` on wide screens, so `100%` stops short. `100vw` includes the desktop
 * scrollbar's gutter, which is why the page clips horizontal overflow (see the site's `custom.css`)
 * instead of growing a scrollbar.
 */
internal val SECTION_BAND_SHEET: CSSStyleSheet = cssSheet {
    BAND {
        width = 100.vw
        marginInline = 50.pct - 50.vw
        padding = Padding(clamp(3.5.rem, 6.vw, 4.5.rem), 0.px)
    }

    BODY {
        maxWidth = 72.rem
        margin = Margin(0.px, auto)
        paddingInline = clamp(1.rem, 4.vw, 1.5.rem)
    }

    HEADING {
        margin = 0.px
        textAlign = TextAlign.center
        fontSize = clamp(1.5.rem, 3.vw, 2.rem)
        letterSpacing = (-0.01).em
    }

    TINTED_BAND {
        backgroundColor = sectionTint
    }
}
