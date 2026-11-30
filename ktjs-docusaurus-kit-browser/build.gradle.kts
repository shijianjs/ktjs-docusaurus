import org.jetbrains.kotlin.gradle.ExperimentalJsTestDsl

plugins {
    kotlin("multiplatform")
    id("com.google.devtools.ksp")
}

/**
 * The browser half of the docs kit: every custom element the site defines, in one webpack bundle.
 *
 * `ktjs-docusaurus-kit` is usable from Node (Docusaurus evaluates it while building and prerendering
 * the site); this module defines custom elements, so its classes evaluate `HTMLElement` at module
 * load and must only ever be loaded by a browser. The Gradle plugin publishes the bundle under
 * `static/ktjs-client/` and the site loads it after hydration.
 *
 * It is an `executable` rather than a `library` on purpose: nothing consumes its Kotlin API, and the
 * executable link is what runs the webpack pass that inlines npm dependencies such as
 * `iconify-icon` — no bare module specifier reaches the browser, so no import map is needed.
 * [browser.MainKt] is the whole entry point.
 *
 * Not published: this is the site's UI, not a reusable contract. What other projects consume is the
 * bundle, distributed as the kit's `browser` artifact.
 *
 * The `CustomElementAdapter` base class lives in `ktjs-dom-kit`, a Docusaurus-independent library
 * published from its own repository; its linked output is emitted next to this module's into the
 * same `kotlin/` directory, so the browser bundle keeps working without an import map.
 */
kotlin {
    js {
        useEsModules()
        browser {
            // These are the site's elements, so their tests check them in a real browser: markup in,
            // shadow tree out, attributes changed afterwards. Playwright's Chromium runs these
            // browser tests (Karma is deprecated).
            @OptIn(ExperimentalJsTestDsl::class)
            test {
                chromium()
            }

            binaries.executable()
        }
    }

    compilerOptions {
        optIn.add("kotlin.js.ExperimentalWasmJsInterop")
    }

    sourceSets {
        jsMain.dependencies {
            // The custom-element base class, the attribute delegate and the typed stylesheets come from
            // `ktjs-dom-kit`, which has a repository of its own. Its version lives in the catalog like
            // every other artifact; a SNAPSHOT there is resolved from `mavenLocal`.
            implementation(libs.ktjs.dom.kit)
            // Wrapper for <iconify-icon>; it also registers the element and ships the npm package.
            implementation(libs.ktjs.iconify.icon)
        }
        jsTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

/**
 * `ktjs-dom-kit-ksp` writes the `…DefaultReference` each element's companion extends — the tag, the
 * `observedAttributes` array and the property-to-attribute table — from the class's `by attr`
 * declarations, plus one `<Prefix>CustomElements` object listing all of them. The elements are all
 * `Ktjs…`, so the default `ktjs-` prefix spells their tags exactly as the MDX pages write them.
 *
 * The generated file lands in the element's own package, so an element never imports its reference;
 * the registry lands in the package all of them share (`…kit.browser`), which is why `Registry.kt`
 * can read it without an import either.
 *
 * The processor is a JVM artifact of its own, consumed from the same coordinates as the kit: a SNAPSHOT
 * arrives through `mavenLocal` when working across the two repositories.
 */
dependencies {
    add("kspJs", libs.ktjs.dom.kit.processor)
}
