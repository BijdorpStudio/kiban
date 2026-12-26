# Build script and version catalog notes

Issue: [#209](https://github.com/BijdorpStudio/kiban/issues/209)

Why `kiban/build.gradle.kts` and `gradle/libs.versions.toml` are configured the way they are. The
CI workflows that drive these tasks have their own page,
[ci-workflow-notes.md](ci-workflow-notes.md). What a contributor has to *run* is in
[CONTRIBUTING.md](../CONTRIBUTING.md); what a sandbox can run is in [CLAUDE.md](../CLAUDE.md).

## `explicitApi()`

Every public declaration must state its visibility and return type deliberately, so nothing reaches
the frozen API surface by omission. It applies to production source sets only; test sources are
exempt.

## `abiValidation { }`

Binary compatibility validation is the tooling the 1.0 guarantee rests on. This is the Kotlin Gradle
plugin's own implementation rather than the standalone `binary-compatibility-validator`, which is in
maintenance mode with new work going here instead — see
[builtin-abi-validation.md](builtin-abi-validation.md). Dumps land in `kiban/api` in the
same layout and format the standalone plugin used, so the committed reference files carried over.

There is nothing to switch on: calling the block is what enables validation. The `enabled` property
it took in Kotlin 2.2 is gone, as is the `klib { enabled }` that turned klib dumping on, because
klib-based targets are now always dumped.

`keepLocallyUnsupportedTargets.set(true)` keeps a target the publishing host cannot build in the
dump instead of dropping it, which is what makes a check on one host agree with a check on another —
the counterpart of `kotlin.native.ignoreDisabledTargets` in `gradle.properties`. It is not exercised
by a Linux container or by CI's runners: every klib target here compiles on both, Apple ones
included, since a klib needs no Xcode. It is set for the host that cannot.

### The android dump duplicates the jvm one

Since Kotlin 2.4.20 the android target gets its own JVM-class dump, `kiban/api/android/kiban.api`,
alongside the jvm one; 2.4.10 and the standalone plugin before it dumped neither. It is
byte-identical to the jvm dump and will stay that way while there is no `androidMain` source:
both targets compile `commonMain` and `jvmAndAndroidMain`, and `jvmMain` holds only the `IBAN`
typealias, which is erased and so reaches no dump. The duplication is the tool's, not a choice made here — suppressing
it would drop the android surface from validation instead of deduplicating it.

The consequence for anyone running the task: `checkKotlinAbi` needs an Android SDK, because dumping
that target compiles `androidMain`. See [CLAUDE.md](../CLAUDE.md) for the install.

## The `jvmAndAndroidMain` source set

It holds the `CharSequence` overloads, which exist only on those two targets; see
[api-design-notes.md](api-design-notes.md). Kotlin's default hierarchy has no group for the pair, so
the `dependsOn` edges are written out. Declaring any edge by hand switches the default hierarchy off,
hence the explicit `applyDefaultHierarchyTemplate()`. `jvmAndAndroidTest` runs the overloads' tests on
both targets.

## Versioned API docs

Every release overwrites GitHub Pages with the Dokka output of the version being published, so
without the versioning plugin a consumer still on an older line loses their reference the moment the
next release goes out. The plugin turns the site into an archive: it renders a version dropdown,
keeps the version being generated at the root (so the Pages URL always lands on the latest docs),
and copies the versions handed to it into `older/`. See
[versioned-api-docs.md](versioned-api-docs.md).

The archive is not in this repository — it is the previously published site, restored by the `docs`
job in `publish.yml` and pointed at with the `kiban.previousDocVersions` property. That property is
deliberately optional: with no value the `DirectoryProperty` stays unset and Dokka generates exactly
the single-version site it did before, which is what a local
`:kiban:dokkaGeneratePublicationHtml` wants and what the very first versioned release has to produce
anyway, no archive existing yet. The path is absolute in CI and resolved against the project
directory otherwise, as Gradle's own file-path properties are.

The version handed to the plugin is `project.version`, which is the version being released: the tag
guard in `publish.yml` has already checked that the two agree.

No `moduleName` is set: Dokka defaults it to the Gradle project name, which is the published
artifact name.

## Publishing

`JavadocJar.Empty()` is passed explicitly because auto-detection otherwise ships the whole Dokka
HTML site as `-javadoc.jar`.

`kiban.signPublications` exists only for the `mavenLocal` consumption probe
(`samples/consumption-probe`), which has no signing key. With signing applied, every local publish
fails on "No configured signatory", and skipping the `Sign` tasks with `-x` fails on the missing
`.asc` files instead. `publish.yml` never sets the property, so a release still signs or fails.

A publish cannot silently ship a partial artifact set: `publish.yml` overrides
`kotlin.native.ignoreDisabledTargets` to `false`, so the Kotlin Gradle plugin fails configuration on
any target the publishing host cannot build instead of skipping it.

## `kotlin-version`: the consumer Kotlin floor

`kotlin-version` in `gradle/libs.versions.toml` is the minimum Kotlin version a *consumer* needs,
not merely what the library is built with (that is `kotlin`). Raising it is a breaking change for
consumers who cannot follow, so after 1.0 it only moves in a major release — see
[VERSIONING.md](../VERSIONING.md). That is why it moved to 2.5.0 before the freeze rather than after
it.

It cannot be lower than the minor of `kotlin`, for the reason in the next section. Two more things
depend on it:

* `@IntroducedAt` is only stable from Kotlin 2.5, and it is what lets an optional parameter be added
  to an already published function without breaking binary compatibility.
* `kotlin.time.Instant` (`CountryCodes.lastUpdateDate`) is only a non-experimental stdlib
  declaration from 2.3, so any floor below that turns a frozen public API into one that demands
  `@OptIn` from callers. It is subsumed by the current floor, but it is the reason the floor can never go
  below 2.3. See [instant-api-stability.md](instant-api-stability.md).

## `kotlin` stays on the minor of `kotlin-version`

The compiler that builds the library is pinned (`@pin`) to the 2.5 line because the consumer floor is
2.5.0. `tapmoc` holds back `languageVersion`, `apiVersion` and the metadata version, but not the klib
ABI version, which follows the compiler. This was measured when the floor was still 2.4.0: built with
2.5.0, the JS and Native klibs declared `abi_version=2.5.0`, and a Kotlin 2.4.0 consumer failed with
"Incompatible ABI version 2.5.0 in library" and an unresolved reference for every declaration. The JVM
artifact was unaffected. So `kotlin` takes patch releases freely, and a new minor means raising
`kotlin-version` with it.

Neither `checkKotlinAbi` nor `samples/consumption-probe` catches this: the first compares
declarations, and the second consumes the library with the same Kotlin version that built it.

## The unused return value checker runs in full mode

`returnValueCheckerMode = Full` does two things: it checks the library's own sources, and it marks
the published API as "result must be used". Kotlin 2.5 checks for that by default, so a consumer who
ignores the result of `Iban.parse`, `isValidIban` or `pretty` gets a warning without configuring
anything (#262). Measured with a separate consumer build on the JVM, JS and Native.

No function is marked `@IgnorableReturnValue`, because none has a side effect: a call whose result is
ignored either does nothing or only throws. Code that calls `Iban.parse` just for the exception can
use `isValidIban`, or write `val _ = Iban.parse(input)`.

The checker is off for tests, where an assertion on a thrown exception ignores the result by design.

The marker does not show up in the API dumps, so `checkKotlinAbi` will not notice if this setting is
removed.

## The `export { swift { } }` block

It publishes the name and root package kiban should have in Swift, for Kotlin Multiplatform apps that
use Swift export themselves (#276). Such an app gets `import Kiban`, `Iban` and `"…".toIban()`. Without
the block, the module is `NlBijdorpstudioKibanKiban` and every type needs its full package.

* The values end up in `kiban-<version>-swift-export-metadata.json`, a variant of the root module that
  only Swift export asks for. Plain Java and Android consumers were checked to resolve as before.
* Treat both values as frozen: changing either breaks the Swift code of every app that uses them.
  `checkKotlinAbi` does not cover them.
* The DSL is still experimental in Kotlin 2.5, hence the opt-in. An app can override both values.
* It does not make kiban publish a Swift package of its own; that is #277.

## `testballoon`

Test-only. Since 1.1.0 one artifact set adapts to the Kotlin compiler in use, instead of 1.0.x's
per-Kotlin-version variants, which would have made every Kotlin bump a coupled TestBalloon bump.
Since 1.2.0 its Gradle plugin also supports several Kotlin Gradle plugin versions, so it no longer
has to be declared in the root build script. See
[testballoon-evaluation.md](testballoon-evaluation.md).

Keep it on a stable release: the verification suite it gates is what gates `publish.yml`, so a
release candidate or beta here puts a prerelease in front of every publish.

## `dokka-versioning-plugin`

A Dokka plugin artifact, not a Gradle plugin: it is added to the `dokkaPlugin` configuration so the
Dokka generator itself loads it. Version-locked to the Dokka Gradle plugin.

## The android host test needs JUnit 4 on the classpath

TestBalloon runs Android host-side tests through the JUnit 4 runner, which the Android target does
not put on the test classpath by itself — hence the explicit `junit` dependency on `androidHostTest`.
