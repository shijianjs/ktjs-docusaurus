package io.github.shijianjs.ktjs.docusaurus.kit.browser.home.hero

/**
 * The child tags and slot names of `<ktjs-hero>`.
 *
 * The hero routes its children by tag — `<ktjs-action>` / `<ktjs-badge>` — and writes the `slot`
 * itself, so an MDX author spells nothing but the element. Both names live here because `slot` takes
 * a plain string: without the constants the same name is spelled in the render, in the routing code
 * and in the children's own files, and only one of those spellings is checked by anything.
 *
 * The tag constants are compile-time strings on purpose: [KtjsHero]'s `connectedCallback` may run
 * while a child's companion is still initialising, so it cannot read that child's generated tag.
 * Keep them in step with the generated `…DefaultReference()` constructors.
 */
internal object KtjsHeroSlots {
    /** The action row: where `<ktjs-action>` children go. */
    const val action: String = "action"

    /** The badge row: where `<ktjs-badge>` children go. */
    const val badge: String = "badge"

    /** `ktjs-action` as a compile-time string; see the note above. */
    const val actionTag: String = "ktjs-action"

    /** `ktjs-badge` as a compile-time string; see the note above. */
    const val badgeTag: String = "ktjs-badge"

    /** The slot an already-created child belongs in, or `null` when the hero does not route it. */
    fun slotFor(tag: String): String? = when (tag.lowercase()) {
        actionTag -> action
        badgeTag -> badge
        else -> null
    }
}
