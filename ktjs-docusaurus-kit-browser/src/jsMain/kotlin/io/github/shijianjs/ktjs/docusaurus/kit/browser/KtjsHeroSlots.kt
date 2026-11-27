package io.github.shijianjs.ktjs.docusaurus.kit.browser

/**
 * Slot names of `<ktjs-hero>`.
 *
 * The hero routes its children by tag — `<ktjs-action>` and `<ktjs-badge>` — and writes the `slot`
 * itself, so these two names are the whole slot vocabulary of the element. They live here because
 * `slot` takes a plain string: without the constants the same name is spelled in the render and in
 * the routing code, and only one of those two spellings is checked by anything.
 */
object KtjsHeroSlots {
    /** The action row: where `<ktjs-action>` children go. */
    const val action: String = "action"

    /** The badge row: where `<ktjs-badge>` children go. */
    const val badge: String = "badge"
}
