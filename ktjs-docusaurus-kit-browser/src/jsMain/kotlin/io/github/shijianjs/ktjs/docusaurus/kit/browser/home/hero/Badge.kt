package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.hero

import io.github.shijianjs.ktjs.docusaurus.kit.browser.KTJS_RESET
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
import web.cssom.block
import web.cssom.constants.auto
import web.cssom.inlineFlex
import web.cssom.px
import web.html.HTMLAnchorElement
import web.html.HTMLImageElement
import web.html.HtmlTagName
import web.window.WindowTarget
import web.window._blank

/**
 * `<ktjs-badge href="…" src="…" alt="…">` — a shields.io-style image inside an external link.
 *
 * One delegate per attribute: the named setters below update the wrapper link and the image from the
 * callbacks, so the badge follows its attributes after it is connected too. The two boxes live in
 * [SHEET]; the image keeps its natural width and gets a fixed height, so a badge row lines up
 * whatever each service returns.
 */
class KtjsBadge : CustomElementAdapter() {
    private val shadow = attachStyledShadow(KTJS_RESET, SHEET)

    private val image: HTMLImageElement = HtmlTagName.img { classList.add(IMAGE) }

    private val anchor: HTMLAnchorElement = HtmlTagName.a {
        classList.add(BADGE)
        target = WindowTarget._blank
        rel = "noopener noreferrer"
        +image
    }

    /** `href`: where the badge links to; blank leaves the anchor without `href`. */
    @JsName("href")
    var href: String by attr { change ->
        if (change.newValue.isBlank()) {
            anchor.removeAttribute("href")
        } else {
            anchor.href = change.newValue
        }
    }

    /** `src`: the badge image; blank drops the `src` instead of pointing the image at the page. */
    @JsName("src")
    var src: String by attr { change ->
        if (change.newValue.isBlank()) {
            image.removeAttribute("src")
        } else {
            image.src = change.newValue
        }
    }

    /** `alt`: the image's alternative text. */
    @JsName("alt")
    var alt: String by attr { change -> image.alt = change.newValue }

    init {
        shadow.appendChild(anchor)
    }

    companion object : KtjsBadgeDefaultReference()
}

// Read from the element's constructor. They stay off the companion on purpose: its `init` defines
// the tag, `define` upgrades the markup the page already spells, and the constructor therefore runs
// while the companion is still initialising — a member read off it there would be null.

/** The link and the image inside it: an image in a row is a block with a fixed height. */
private val BADGE: ClassName = ClassName("ktjs-badge")
private val IMAGE: ClassName = ClassName("ktjs-badge-image")

private val SHEET: CSSStyleSheet = cssSheet {
    BADGE {
        display = Display.inlineFlex
    }

    IMAGE {
        display = Display.block
        width = auto
        height = 20.px
    }
}
