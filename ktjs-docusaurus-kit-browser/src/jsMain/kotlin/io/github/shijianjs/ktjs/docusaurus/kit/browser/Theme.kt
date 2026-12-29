package io.github.shijianjs.ktjs.docusaurus.kit.browser

import web.cssom.BoxShadow
import web.cssom.Color
import web.cssom.PropertyName
import web.cssom.functions.rgb
import web.cssom.functions.`var`

/**
 * The theme hooks the elements paint with, as typed custom property names.
 *
 * These are the only values that cross component borders, and they have to be able to change
 * together, so they live here rather than being respelled in each element. Every hook falls back to
 * an Infima value, which is why light and dark mode work without a `[data-theme]` selector: custom
 * properties inherit into shadow trees, the values do not.
 *
 * Each hook is declared once and referenced by name — by the typed [Color] aliases below, and by a
 * component's own sheet through `var(hook, fallback)`. The type argument is the value the hook
 * carries, so `var` can type its fallback too.
 */
internal val accentHook = PropertyName<Color>("--ktjs-accent")

internal val accentStrongHook = PropertyName<Color>("--ktjs-accent-strong")

internal val accentSoftHook = PropertyName<Color>("--ktjs-accent-soft")

internal val primaryColorHook = PropertyName<Color>("--ifm-color-primary")

internal val cardBorderHook = PropertyName<Color>("--ktjs-card-border")

internal val cardBackgroundHook = PropertyName<Color>("--ktjs-card-bg")

internal val surfaceColorHook = PropertyName<Color>("--ifm-background-surface-color")

internal val shadowHook = PropertyName<BoxShadow>("--ktjs-shadow")

internal val outlineBorderHook = PropertyName<Color>("--ktjs-outline-border")

internal val glowHook = PropertyName<Color>("--ktjs-glow")

internal val glowWarmHook = PropertyName<Color>("--ktjs-glow-warm")

internal val accentDeepHook = PropertyName<Color>("--ktjs-accent-deep")

internal val accentBrightHook = PropertyName<Color>("--ktjs-accent-bright")

internal val mutedTextHook = PropertyName<Color>("--ifm-color-emphasis-700")

internal val subtleTextHook = PropertyName<Color>("--ifm-color-emphasis-500")

internal val sectionTintHook = PropertyName<Color>("--ktjs-section-tint")

/** The accent hue: `var(--ktjs-accent, var(--ifm-color-primary))`. */
internal val accent: Color = `var`(accentHook, `var`(primaryColorHook))

/** Chip / tinted-state background of the accent hue. */
internal val accentSoft: Color = `var`(accentSoftHook, rgb(31, 111, 235, 0.12))

/** Body copy inside cards and the hero tagline. */
internal val mutedText: Color = `var`(mutedTextHook)

/** The arrow / lowest-emphasis glyph. */
internal val subtleText: Color = `var`(subtleTextHook)

/** The cool glow behind the hero and under the logo. */
internal val glow: Color = `var`(glowHook, rgb(31, 111, 235, 0.16))

/** The warm glow in the hero's lower-right corner. */
internal val glowWarm: Color = `var`(glowWarmHook, rgb(255, 193, 7, 0.1))

/** The two ends of the headline's gradient. */
internal val accentDeep: Color = `var`(accentDeepHook, rgb(26, 95, 208))

internal val accentBright: Color = `var`(accentBrightHook, rgb(108, 182, 255))

/** Background of a `tinted` section band. */
internal val sectionTint: Color = `var`(sectionTintHook, rgb(127, 127, 127, 0.05))
