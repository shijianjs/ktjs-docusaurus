package io.github.shijianjs.ktjs.docusaurus.kit.browser

import io.github.shijianjs.ktjs.iconify.registerIconifyIcon
import kotlin.js.JsExport

/**
 * Registers every `<ktjs-…>` tag with the browser's custom-element registry.
 *
 * Each element renders into its own shadow root and reads its content from attributes, child tags or
 * its own position in the page. The tag itself belongs to the element's companion: a
 * `CustomElementReferenceAdapter` defines it in `init`, so reading the generated list of companions
 * here is what registers all of them — and the browser upgrades any markup the page already spells.
 *
 * That upgrade runs an element's **constructor** while the list is still being read, so a constructor
 * must be self-sufficient: anything it reads has to be a file-level value, a compile-time constant or
 * an argument — never a member of a reference that may not have initialised yet. The stylesheets,
 * class names and slot names of these elements live at file level for exactly this reason; see the
 * note under each element's `companion object`.
 */
@Suppress("UNUSED_EXPRESSION")
@JsExport
fun registerKtjsElements() {
    // Importing the npm module is what registers <iconify-icon>; the wrapper exposes that side
    // effect as this call, so the bundler keeps the module.
    registerIconifyIcon()

    // Reading `ALL` initialises every element's companion, and a companion defines its tag in `init`
    // — so this one reference defines every tag, and any markup the page already spells is upgraded
    // right there. The list is generated (`ktjs-dom-kit-ksp`): spelling out each `NAME` read is the
    // same act, already merged, and a new element needs no line here.
    KtjsCustomElements.ALL
}
