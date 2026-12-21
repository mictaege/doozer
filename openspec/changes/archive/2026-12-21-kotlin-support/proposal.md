# Proposal

## Why

Doozer's typed field references (`with(Person::getFirstName, "Sarah")`) work from Java but fail
from Kotlin with `DoozerException`s: Kotlin compiles SAM-converted references to synthetic lambda
classes whose serialized form carries synthetic impl method names (e.g. `main$getFirstName`) or a
captured Kotlin property object, so doozer currently derives names like
`main$lambda$4$1$getFirstName` and reports the field as missing. Doozer should be usable from Java
AND Kotlin, and Kotlin usage should be pinned by tests mirroring the Java suite.

## What Changes

- The `FieldAccessor` name resolution inside `Doozer.With` becomes candidate-based instead of
  deriving a single name: candidate names are collected from captured Kotlin property/function
  references and from the serialized impl method name (for Kotlin's synthetic names, the segment
  after the last `$`), each as raw name plus `get`/`is`-stripped decapitalized variant; candidates
  are matched exactly first, then case-insensitively-unique, against field/record component names.
- The `writeReplace` lookup walks the class hierarchy so Kotlin class-mode references resolve too.
- New Kotlin test suite under `src/test/kotlin` mirroring all six Java specs, with Kotlin fixtures
  (data classes, `is`-prefixed boolean properties) alongside the Java fixtures and records.
- README gains a Kotlin subsection under "Typed field references".
- No public API change: the `FieldAccessor` interface and all existing enum/String/`apply`
  variants stay unchanged, and kotlin-stdlib must NOT leak into the published POM.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `object-building`: the "`with`/`but` accept typed field references" requirement gains Kotlin
  reference forms — Kotlin property references (`KPerson::firstName`), method references to Java
  accessors written from Kotlin (`JPerson::getFirstName`), `is`-prefixed Kotlin boolean
  properties, record component accessors from Kotlin, and a clear error when a plain lambda
  (which carries no name) is passed.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java` — internal resolution helpers in `With<T>`
  (no signature changes)
- `src/test/kotlin/com/github/mictaege/doozer/` — new mirrored Kotlin specs and Kotlin fixtures
- `README.md` — Kotlin examples
- Build: the Kotlin JVM plugin is already applied; verify kotlin-stdlib stays out of the published
  POM (`apiElements`/`generatePomFileForMavenJavaPublication`)
