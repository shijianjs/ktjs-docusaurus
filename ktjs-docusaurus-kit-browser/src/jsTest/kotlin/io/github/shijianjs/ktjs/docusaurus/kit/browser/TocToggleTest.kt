package io.github.shijianjs.ktjs.docusaurus.kit.browser

import io.github.shijianjs.ktjs.docusaurus.kit.browser.toc.KtjsTocToggle
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import web.cssom.Position
import web.cssom.getComputedStyle
import web.dom.document
import web.html.HTMLButtonElement
import web.html.HTMLElement
import web.html.HtmlTagName
import web.cssom.sticky

/**
 * `<ktjs-toc-toggle>` checked in a real browser: attributes in, button and page layout out.
 *
 * The element derives everything it needs from its position, so the fixture is the shape Docusaurus
 * renders: an article column, then the TOC column holding the toggle followed by the list container.
 * The state lives in the `collapsed` attribute and the layout in the element's page rules, so every
 * assertion here reads a **computed style**, not an inline declaration.
 */
class TocToggleTest {

    @BeforeTest
    fun clearPreference() {
        clearStoredPreference()
    }

    @AfterTest
    fun forgetPreference() {
        clearStoredPreference()
    }

    @Test
    fun buttonReflectsLabelsAndControlTarget() {
        val row = TocRow(hideLabel = "Hide contents", showLabel = "Show contents")

        val button = row.button
        assertEquals("Hide contents", button.ariaLabel)
        assertEquals("Hide contents", button.title)
        assertEquals("true", button.getAttribute("aria-expanded"))

        // The list's container has no id of its own in the theme, so the toggle names the node it
        // actually hides — the one right after it.
        val id = assertNotNull(row.toc.getAttribute("id"))
        assertEquals(id, button.getAttribute("aria-controls"))

        button.click()
        assertEquals("Show contents", button.ariaLabel)
        assertEquals("Show contents", button.title)
        assertEquals("false", button.getAttribute("aria-expanded"))

        row.dispose()
    }

    @Test
    fun collapsingHidesTheListAndMovesTheWidthToTheArticle() {
        val row = TocRow()

        assertEquals("", row.column.computed("--ifm-col-width"))
        assertEquals("block", row.toc.computed("display"))
        assertEquals("0", row.article.computed("flex-grow"))
        assertEquals("none", row.article.computed("max-width"))

        row.button.click()

        assertTrue(row.toggle.hasAttribute("collapsed"))
        assertEquals("2.5rem", row.column.computed("--ifm-col-width"))
        assertEquals("0px", row.column.computed("padding"))
        assertEquals("none", row.toc.computed("display"))
        // The article grows into the freed width; Docusaurus caps it at 75% with `!important`.
        assertEquals("1", row.article.computed("flex-grow"))
        assertEquals("100%", row.article.computed("max-width"))

        row.button.click()

        assertFalse(row.toggle.hasAttribute("collapsed"))
        assertEquals("", row.column.computed("--ifm-col-width"))
        assertEquals("block", row.toc.computed("display"))
        assertEquals("0", row.article.computed("flex-grow"))
        assertEquals("none", row.article.computed("max-width"))

        row.dispose()
    }

    @Test
    fun theListIsPinnedBelowTheButton() {
        val row = TocRow()

        // The list is sticky in the theme; the toggle owns the offset that keeps the two apart.
        assertEquals("48px", row.toc.computed("top"), "3rem below the (absent) navbar")
        assertTrue(row.toc.computed("max-height") != "none", "no max-height: ${row.toc.computed("max-height")}")

        row.dispose()
    }

    @Test
    fun storedPreferenceIsRestoredOnConnect() {
        val first = TocRow(storageKey = "ktjs:test-toc")
        first.button.click()
        assertEquals("true", stored("ktjs:test-toc"))
        first.dispose()

        val second = TocRow(storageKey = "ktjs:test-toc")
        assertTrue(second.toggle.collapsed)
        assertEquals("none", second.toc.computed("display"))

        second.button.click()
        assertEquals("false", stored("ktjs:test-toc"))
        assertEquals("block", second.toc.computed("display"))

        second.dispose()
    }

    @Test
    fun removingTheElementGivesTheLayoutBack() {
        val row = TocRow()
        row.button.click()
        assertEquals("none", row.toc.computed("display"))

        // The TOC can outlive the control (a resize drops the element and re-adds it): a column left
        // at the strip width would have no way back. Nothing was written inline, so dropping the
        // element is all it takes — the rules stop matching.
        row.toggle.remove()
        assertEquals("", row.column.computed("--ifm-col-width"))
        assertEquals("block", row.toc.computed("display"))
        assertEquals("0", row.article.computed("flex-grow"))
        assertEquals("none", row.article.computed("max-width"))

        row.dispose(removeToggle = false)
    }

    @Test
    fun aStandaloneToggleDoesNotTouchItsHost() {
        val toggle = KtjsTocToggle.NAME()
        toggle.setAttribute("hide-label", "Hide")
        document.body.appendChild(toggle)

        // No list after it, so the page rules do not match: the host (`<body>` here) is left alone.
        assertNotNull(toggle.shadowRoot?.querySelector(HtmlTagName.button)).click()
        assertTrue(toggle.hasAttribute("collapsed"))
        assertEquals("", document.body.computed("--ifm-col-width"))
        assertEquals("0px", document.body.computed("padding"))
        assertEquals("none", document.body.computed("max-width"))

        toggle.remove()
    }

    /**
     * The article / TOC-column pair, in the order Docusaurus renders it: the article first, so it is
     * the column's previous sibling, and inside the column the toggle comes before the list.
     */
    private class TocRow(
        hideLabel: String = KtjsTocToggle.DEFAULT_HIDE_LABEL,
        showLabel: String = KtjsTocToggle.DEFAULT_SHOW_LABEL,
        storageKey: String = KtjsTocToggle.DEFAULT_STORAGE_KEY,
    ) {
        val article: HTMLElement = HtmlTagName.article()

        val column: HTMLElement = HtmlTagName.div()

        /** The list's container, i.e. what the toggle's sibling hides — `.theme-doc-toc-desktop`. */
        val toc: HTMLElement = HtmlTagName.div {
            // The theme makes this one sticky; without it the pinned offset would not resolve.
            inlineStyle.position = Position.sticky
        }

        val list: HTMLElement = HtmlTagName.ul()

        val toggle: KtjsTocToggle = KtjsTocToggle.NAME()

        val button: HTMLButtonElement
            get() = assertNotNull(toggle.shadowRoot?.querySelector(HtmlTagName.button))

        init {
            toggle.setAttribute("hide-label", hideLabel)
            toggle.setAttribute("show-label", showLabel)
            toggle.setAttribute("storage-key", storageKey)

            toc.appendChild(list)
            column.appendChild(toggle)
            column.appendChild(toc)
            document.body.appendChild(article)
            document.body.appendChild(column)
        }

        fun dispose(removeToggle: Boolean = true) {
            if (removeToggle) toggle.remove()
            column.remove()
            article.remove()
        }
    }
}

/** One computed property, trimmed — the value the browser actually resolved. */
private fun HTMLElement.computed(property: String): String =
    getComputedStyle(this).getPropertyValue(property).trim()

/** The stored preference, read through the same untyped Web Storage the element uses. */
private fun stored(key: String): String? = js("localStorage.getItem(key)") as String?

private fun clearStoredPreference() {
    js("localStorage.removeItem('ktjs:toc-collapsed')")
    js("localStorage.removeItem('ktjs:test-toc')")
}
