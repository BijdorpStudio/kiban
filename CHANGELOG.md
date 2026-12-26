# Version History

## 0.7.0 (unreleased)

Code written against 0.6.0 needs changes; see
[MIGRATION.md](MIGRATION.md#upgrading-from-kiban-060-to-070).

**Breaking changes**

* The minimum Kotlin version for consumers is now **2.5.0**, up from 2.3.0 (#180, #261).
  Consumers who cannot move their compiler cannot take this release. The reasons are in
  [VERSIONING.md](VERSIONING.md#consumer-requirements).

* `IbanParseException.Malformed.Kind` is a sealed hierarchy instead of an enum, and three kinds carry
  typed data, such as `InvalidCharacter(character, index)` (#148, #203). Rename the references
  (`EMPTY` → `Empty`) and list the kinds yourself: `name`, `entries`, `values()` and `valueOf` are gone.

* The constructors of the `IbanParseException` subclasses are `internal` (#138). Code that built one,
  in a test for example, has to get it by parsing invalid input; reading the properties is unaffected.

* IBAN validation and `Modulo97` are ASCII-only (#136). Input carrying non-ASCII digits or letters
  (`Iban("NL９１ABNA0417164300")` with fullwidth digits) is now rejected rather than parsed.
  Normalize with NFKC before parsing if your input can carry such characters.

* Whitespace leniency in parsing is limited to the ASCII space, 0x20 (#137). Tabs, non-breaking
  spaces and the rest are now rejected as `Kind.InvalidCharacter`, or
  `Kind.InvalidBoundaryCharacter` at the ends; strip them before parsing. Interior spaces still group.

* A wrong-length input that also carries a character outside the IBAN character set is reported as
  `Kind.InvalidCharacter` rather than `WrongLength` (#137). Such input was already rejected;
  only the diagnosis changes, and it now agrees with the correct-length path.

* A known country code written in the wrong case is reported as
  `Kind.NonUpperCaseCountryCode` instead of `UnknownCountryCode` (#136). The kind is new,
  so add a branch to any exhaustive `when` over `Malformed.kind`; such input was already rejected.

* `CountryCodes.knownCountryCodes` is typed `List<String>` instead of `Collection<String>`, and is
  an immutable copy rather than a view over the library's own data (#140). Narrowing the type is
  binary-breaking on the JVM, so rebuild; Kotlin source holding it as a `Collection` still compiles.

* Length and lookup names were settled before the API freeze (#141): `CountryCodes.SHORTEST_IBAN_LENGTH`
  / `LONGEST_IBAN_LENGTH` → `shortestIbanLength` / `longestIbanLength`, and `getLength(cc)` →
  `ibanLength(cc)`. Rename; each is a compile error.

* The last names that disagreed with Kotlin's conventions were settled (#204): `Iban.isSEPA` →
  `isSepa`, `CountryCodes.isSEPACountry(cc)` → `isSepaCountry(cc)`, `lastUpdateRevision` →
  `LAST_UPDATE_REVISION`. Rename; each is a compile error.

* `Iban.SHORTEST_POSSIBLE_IBAN` is no longer public (#141, #205). It was the parser's lower bound
  rather than a fact about real IBANs — measure against `CountryCodes.shortestIbanLength` instead.

* The API takes `String` instead of `CharSequence` (#275): `Iban(...)`, `Iban.parse`, `Iban.compose`,
  `Modulo97` and `CountryCodes`. Swift export rejects a Swift `String` for a `CharSequence` parameter.
  Code passing a `String` only needs recompiling. On the JVM and Android, Kotlin code passing another
  `CharSequence` imports the new extension overload, such as `nl.bijdorpstudio.kiban.invoke`;
  elsewhere, and from Java, add `toString()`.

**Fixes**

* `Iban.compose` always reports a country code that is not exactly two characters as
  `Kind.InvalidStructure` (#146). With some BBANs, such as one starting with `0`, it was reported as
  an `UnknownCountryCode` or `WrongLength` instead. Input that was rejected before still is.

**Additions**

* Kotlin Multiplatform apps that use Swift export get kiban as `import Kiban`, with short type names
  and `"…".toIban()` as a `String` extension (#276). Before, the module was named
  `NlBijdorpstudioKibanKiban`. An app that already exports kiban has to update its Swift imports.

* Ignoring a result from the library, such as `Iban.parse(input)` on a line of its own, is now a
  compiler warning in Kotlin code (#262). To validate, use `input.isValidIban()`; to ignore the
  result on purpose, write `val _ = Iban.parse(input)`. Builds with `-Werror` will fail on it.

* Added `Iban.bban`, the part after the check digits, so an IBAN round-trips through
  `Iban.compose(iban.countryCode, iban.bban)` (#147).

* Added `Iban.parse(input)`, a named alias for `Iban(input)`, and made it and `Iban.compose(...)`
  `@JvmStatic` (#139). Java and Swift callers can call them on `Iban` directly instead of going
  through `Iban.Companion.invoke`. Kotlin callers should keep using `Iban(input)`.

**Performance**

* The parse and checksum path allocates nothing beyond what the caller passed in (#206).
  `Modulo97.checksum` folds its remainder one character at a time instead of expanding the input
  into a doubled `CharArray`, chunking it and parsing each chunk. No API or behaviour change.

**Documentation**

* Design rationale moved out of source, build and workflow comments into `docs/` (#209):
  [API design](docs/api-design-notes.md), [implementation](docs/implementation-notes.md),
  [build script](docs/build-script-notes.md) and [CI workflow](docs/ci-workflow-notes.md)
  notes. KDoc keeps the contract, and [CONTRIBUTING.md](CONTRIBUTING.md) now carries the comment
  rule. No API, behaviour or message change.

* Added [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md) (#157): what to run before
  pushing, which checks need a toolchain most machines do not have, and the private channel for
  reporting a vulnerability, with the scope line this library needs drawn around it.

* Added [VERSIONING.md](VERSIONING.md), the versioning, compatibility and deprecation policy 1.0
  stands on (#150). It defines the public API as what the committed dumps contain, says what each
  kind of version bump means, and sets the post-1.0 deprecation cycle.

* The README states the consumer requirements as contract rather than as facts about the current
  build (#150): the Kotlin, Java bytecode and Android `minSdk` floors, and that macOS has been
  `macosArm64` only since 0.5.0. Raising any of them only happens in a major release.

* The README states that the `js` and `wasmJs` artifacts are for Kotlin/JS and Kotlin/Wasm consumers
  only (#145): nothing carries `@JsExport`, so nothing is reachable from hand-written JavaScript and
  no TypeScript definitions are generated. All of it was already true.

* Documented that `CountryCodes.lastUpdateDate` carries the registry date as the instant at midnight
  UTC, which is contract rather than an implementation detail (#144). The case for freezing `Instant`
  into the 1.0 API is in [docs/instant-api-stability.md](docs/instant-api-stability.md).

* `toIban()`, `toIbanOrNull()` and `isValidIban()` keep their `String` receivers, with no
  `CharSequence` counterpart (#143). No API change; a caller holding a `StringBuilder` or an
  `Editable` converts it first. Reasoning in [docs/api-design-notes.md](docs/api-design-notes.md).

* The JVM-only `typealias IBAN = Iban` stays for 1.0, scoped to `jvmMain` (#149). Common code and
  every non-JVM target see only `Iban`, which is what new code should write; the alias exists for
  migrating java-iban callers and is erased at compile time.

* Fixed the remaining KDoc leftovers and Java-isms in the public API docs (#210): `@property` tags
  Dokka rendered twice, KDoc on a getter rather than its property, `@return` on `val`s, and
  Javadoc-style links KDoc cannot resolve. Documentation only; no signature or behaviour changed.

* Settled the Intel-target question (#207). The published target set does not change; the rule
  behind it is now policy in [VERSIONING.md](VERSIONING.md) and the evidence is in
  [docs/intel-target-policy.md](docs/intel-target-policy.md).

* Cleaned up the README (#212). The java-iban link in the Background section had doubled
  parentheses and rendered with a stray `(` in it. The "Use" samples were written in a style the
  repository enforces nowhere else — `Iban( "NL91ABNA0417164300" )`, `Modulo97.verifyCheckDigits(
  candidate )`, the whole block indented four spaces as though it sat inside a function — and now
  read as ktfmt formats them, matching [`samples/jvm-cli`](samples/jvm-cli), which is what actually
  runs them.

  The "Design choices" section led with `java-iban`'s first-person text ("I like the Joda-Time
  library..."), which read as though kiban's decisions belonged to someone else and justified two of
  them with an SDK 14-era Android app. The decisions are unchanged and now stated as this project's
  own; the history behind them, and which parts of the reasoning still transfer, moved to
  [docs/java-iban-design-lineage.md](docs/java-iban-design-lineage.md). Attribution to
  Barend Garvelink is untouched — it stays in the per-file license headers and the README's
  introduction.

  Two passages that restated documentation living elsewhere are now a sentence and a link: the
  Kotlin-floor reasoning under "Requirements", which [VERSIONING.md](VERSIONING.md) carries as
  policy, and the `toIban()` receiver rationale, which is `String.toIban()`'s KDoc almost verbatim.

* Gave `docs/` an index, [docs/README.md](docs/README.md), and named each page after its subject
  rather than its issue number (#214), so `docs/9-swift-interop-review.md` is now
  `docs/swift-interop-review.md`. The issue each page answers is still in its first lines.

**Infrastructure**

* The Scorecard job fails when the OpenSSF API rejects its result, instead of leaving the README
  badge to go stale behind a green run (#270). Findings still reach the Security tab when it does.

* Dropped workarounds that Kotlin 2.5 and TestBalloon 1.2 made unnecessary: the opt-in for the
  `wasmJs` target, now that Kotlin/Wasm is stable (#265), and the TestBalloon declaration in the
  root build script (#267). The published API is unchanged.

* GitHub's dependency graph now carries the resolved Gradle dependency tree, submitted from `main`
  by `dependency-submission.yml` (#224), so Dependabot alerts reach transitive dependencies and not
  only the versions the catalog declares. See
  [docs/supply-chain-posture.md](docs/supply-chain-posture.md).

* `js` and `wasmJs` tests run on Node only; the Karma and headless-Chrome browser runs are gone
  (#219). The library touches no DOM or browser API, so `jsBrowserTest` and `wasmJsBrowserTest` ran
  the same common suite a second time behind a Karma setup, and pulled Karma and its webpack bridge
  into the `js` test workspace. Both targets still declare `nodejs()`; the published artifacts are
  unchanged, so consuming `kiban` from browser code is unaffected.

* The published coordinates are declared once, as `GROUP` and `VERSION_NAME` in the root
  `gradle.properties` (#215), so the release tag guard and `samples/consumption-probe` no longer
  parse the build script for the version. The published group, artifact and version are unchanged.

* The generated `CountryCodesData` declares its members `internal` instead of a redundant `public`
  inside an `internal` object (#211), and the generator's `--self-check` asserts it stays that way.
  No published API changes and the dumps are unaffected.

* Renamed the Gradle subproject and its directory from `library` to `kiban`, so the klib unique name
  matches the published artifact (#208). The API dumps move to `kiban/api/`; the artifact
  coordinates, the published API and the sources are unchanged.

* Replaced the standalone `binary-compatibility-validator` plugin with the Kotlin Gradle plugin's
  built-in ABI validation (#182): `apiCheck` and `apiDump` are now `checkKotlinAbi` and
  `updateKotlinAbi`. See [docs/builtin-abi-validation.md](docs/builtin-abi-validation.md).

* Consolidated the pull-request matrix from 17 jobs to 10, six macOS jobs to two (#220): the five
  tasks that cost seconds once Gradle is configured run in one Linux `checks` job, the four Apple
  test tasks in one macOS job, and `checkKotlinAbi` moved off macOS because a klib needs no Xcode.
  Same tasks, same required `CI` check; the job names on a pull request change.

* Closed the remaining direct test-coverage gaps ahead of the 1.0 freeze (#149): the `hashCode`
  contract, the `SHORTEST_POSSIBLE_IBAN_LENGTH` boundary from both sides, the `CountryCodes` length
  bounds, and a `jvmTest` suite for the `IBAN` alias. Tests only.

* Enabled Kotlin's explicit API mode (strict) for the library (#142), so a declaration's visibility
  has to be stated while it is written rather than caught in a dump afterwards. Mechanical: nothing
  became public or stopped being public.

* CI runs the test suite on `mingwX64` (#151), a published target that had only ever been compiled.
  `linuxArm64` stays compile-verified by `checkKotlinAbi` alone: the emulator-based test task added
  for it is gone again (#218), because no machine can both build and run the target and the library
  has no `linuxArm64`-specific source for `linuxX64Test` not to cover.

* CI resolves the published artifact by coordinates from a build that has never heard of `:kiban`
  (#154), via `samples/consumption-probe` against `mavenLocal()` on `jvm`, `linuxX64` and `js`.
  Publishing locally needs the new `kiban.signPublications` property, which defaults to true.

* CI assembles `Kiban.xcframework` and compiles and runs `samples/swift-console` against it on every
  push and pull request (#155). A change that breaks Objective-C interop now fails on the pull
  request that made it instead of during a release run.

* The registry sync opens its data-update pull request with a `REGISTRY_SYNC_TOKEN` secret when one
  is configured (#156), so the target matrix runs on it. Unset, the job falls back to `GITHUB_TOKEN`
  and keeps the close-and-reopen note in the body.

* The `publish` job is bound to a `release` GitHub environment (#158), which adds a
  required-reviewer pause in front of the Maven Central credentials and lets the publish secrets
  move off the repository. [RELEASING.md](RELEASING.md) documents what to configure.

* Two supply-chain additions (#160): OpenSSF Scorecard, which backs the new README badge, and build
  provenance on every published `.jar`, `.klib` and `.aar`, verifiable with `gh attestation verify`.
  See [docs/supply-chain-posture.md](docs/supply-chain-posture.md).

* `scripts/generate_country_data.main.kts` grew a `--self-check` (#161) that runs the parser, the
  overlay merge and the validation against synthetic fixtures under `scripts/testdata/`, since the
  registry TXT is not redistributable. `registry-sync.yml` runs it before the download.

* Versioned API docs (#162). A release no longer overwrites the whole GitHub Pages site: the version
  being released stays at the root and earlier ones are reachable from a dropdown, archived on a
  `docs-archive` branch. See [docs/versioned-api-docs.md](docs/versioned-api-docs.md).

* TestBalloon moved from `1.1.0-RC` to the released `1.1.0` (#153), so the suite that gates
  `publish.yml` no longer runs on a release candidate. Binary compatible: no test, dump or build
  file changed with it.

* The `verifyPublicationTargets` task is gone (#217). `publish.yml` already overrides
  `kotlin.native.ignoreDisabledTargets` to `false` for the publish, which fails configuration on any
  target the publishing host cannot build — earlier than the task did, and on the target itself.

* Every CI job declares a `timeout-minutes` (#221), instead of inheriting GitHub's six-hour default:
  30 for the build matrix, 45 for the release and docs jobs, 15 or 20 for the rest. A hung job now
  fails in minutes rather than holding a runner and, off `main`, the branch's concurrency group.

* Every workflow action is pinned to a commit SHA, and no checkout but the registry sync's leaves
  the `GITHUB_TOKEN` in `.git/config` (#222) — including in the `publish` job that holds the signing
  key. See [docs/supply-chain-posture.md](docs/supply-chain-posture.md).


## 0.6.0

**Documentation**

* Cleaned up KDoc inherited from java-iban (#108). The `Iban` class description sat after an
  `@author` tag, which KDoc swallows, so the published docs rendered it as part of the Author field;
  `@author` and two java-iban `@since` tags are gone with it. Documentation only.

**Infrastructure**

* Migrated the test suite from `kotlin.test` to TestBalloon (#115), which registers each country as
  its own test: 78 reported tests became 1,217 with no loss of coverage, so a registry update that
  breaks one country names it. See [docs/testballoon-evaluation.md](docs/testballoon-evaluation.md).

* The SWIFT registry sync runs unattended (#53): it regenerates, formats and diffs the country data
  before asking for a revision number, so the runs that find nothing finish silently. A blocked
  download now reports the manual and `--headed` fallbacks instead of a Playwright stack trace.

* CI reports what it verified (#129): per-target test results in each job summary, a roll-up in the
  `ci` gate job, failing tests annotated on the run, and the `ktfmt` and ABI dump diffs rendered
  rather than only downloadable. Every added step is non-fatal.


## 0.5.0

**Breaking changes**

* Reverted parsing from `Result`-returning (introduced in 0.4.0) back to strict and throwing. `Iban(input)`,
  `Iban.compose(cc, bban)` and `String.toIban()` now return `Iban` directly and throw a sealed
  `IbanParseException` on invalid input, instead of returning `Result<Iban>`. 0.4.0's `Result` shape did not
  survive the trip to Swift (#9); this corrects it before a second published version carries it forward. The
  throwing entry points are annotated `@Throws(IbanParseException::class)`, which Kotlin/Native's Objective-C
  exporter needs to surface a catchable Swift error instead of aborting the process.
* Removed `Iban.parse` and `Iban.valueOf` — use `Iban(input)` or `String.toIban()`.
* Removed `Iban.format` and `Iban.toPretty` — parse and use `iban.pretty` instead.
* Removed every other `@Deprecated` member: `Iban.toPlainString()`, `CountryCodes.getBankIdentifier(Iban)`,
  `CountryCodes.getBranchIdentifier(Iban)`, `CountryCodes.getLengthForCountryCode(cc)`, and
  `CountryCodes.lastUpdateDateString`. See [MIGRATION.md](MIGRATION.md) for the full mapping.

**Targets**

* Removed `macosX64`, `tvosX64` and `watchosX64`, which JetBrains deprecated in Kotlin 2.3.20.
  `iosX64` is not part of that deprecation and stays. This is a breaking change for consumers on
  Intel Macs: the macOS artifact and the macOS slice of the `Kiban` XCFramework are now
  `macosArm64` only.

**Infrastructure**

* Added `samples/`: a `jvm-cli` app (depending on `:library` directly) that walks through every
  code example from this README's "Use" section as a runnable demo, and a `swift-console` Swift
  Package Manager executable exercising the library through Kotlin/Native's Objective-C interop
  — the concrete testbed for the Swift-API review in #9. `jvm-cli` runs on every PR;
  `swift-console` builds on demand via `ios-interop-verify.yml`.

## 0.4.0

**Breaking changes.** The API was reshaped while there are no external consumers.

* `Iban.parse`, `Iban.compose` and `Iban(...)` now return `Result<Iban>` instead of throwing. Failures carry a
  sealed `IbanParseException` — `Malformed` (with a `kind`), `UnknownCountryCode`, `WrongLength`,
  `WrongChecksum` — which extends `IllegalArgumentException`, so `getOrThrow()` matches the old behaviour.
* `String.toIban()` returns `Result<Iban>`; added `String.toIbanOrNull()`.
* Removed `IBANFields`; use `Iban.bankIdentifier` and `Iban.branchIdentifier`.
* `CountryCodes.lastUpdateDate` is a `kotlin.time.Instant` from the standard library, and the kotlinx-datetime
  dependency is gone. The library now has no dependencies beyond the Kotlin standard library.

**Fixes**

* `Iban.compose` produced an invalid IBAN for every country whose check digits are 10 or higher: the computed
  digits were discarded and `00` was left in place, so the result failed its own checksum validation.

**Data**

* SWIFT IBAN Registry updated from rev 97 (2024-05-25) to rev 102. Yemen added; Honduras promoted into the
  registry; Poland's 8-digit routing code reclassified from branch to bank identifier; Jordan gained a branch
  identifier; AL, MD, ME, MK and RS flagged as SEPA.
* Added `scripts/generate_country_data.main.kts`, which regenerates the country data and its test table from the
  registry TXT with cross-validation against the registry's own identifier examples.

**Targets**

* Added `wasmJs`, `macosX64`, `macosArm64`, `tvosX64`, `tvosArm64`, `tvosSimulatorArm64`, `watchosX64`,
  `watchosArm64`, `watchosDeviceArm64`, `watchosSimulatorArm64`, `linuxArm64` and `mingwX64`, and the browser
  environment for `js`.

**Documentation**

* Added installation instructions, `MIGRATION.md`, and a changelog entry for 0.3.0.

## 0.3.0

First release published to Maven Central, as `nl.bijdorpstudio.kiban:kiban`.

* Kotlin-idiomatic API alongside the java-iban one: `plain` and `pretty` properties, `bankIdentifier` and
  `branchIdentifier` on `Iban`, `Iban(...)` as an operator, and the `String.toIban()` / `String.isValidIban()`
  extensions.
* `CountryCodes.getLength` returns `Int?` instead of `-1` for unknown country codes; `lastUpdateDate` became a
  date type rather than a string; `IBAN.toPretty` became `Iban.format`.
* The java-iban API is kept as a deprecated compat layer with `ReplaceWith` migrations: the `IBAN` typealias,
  `valueOf`, `toPlainString`, `toPretty`, `getLengthForCountryCode` and `lastUpdateDateString`.
* Binary compatibility validation (`apiCheck`) added for the JVM and klib targets.

## 0.2.0
* Parity of API with java library complete (except from the ancient Java version)

## 0.1.0
* Initial conversion from java to kotlin for [java-iban](https://github.com/barend/java-iban) library
