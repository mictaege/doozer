# Tasks

## 1. Accessor name resolution in `Doozer.java`

- [x] 1.1 Implement candidate-based `FieldAccessor` resolution in `Doozer.With` per design.md: collect candidates from captured Kotlin callable args (duck-typed by interface name, reflective `getName()`) and from the impl method name (tail after last `$` when identifier-like), each as raw + `get`/`is`-stripped decapitalized; match exact-in-order then case-insensitive-unique; walk the class hierarchy for `writeReplace` with an `ObjectOutputStream` round-trip fallback. Verify: `./gradlew test` keeps all existing Java specs green (TypedFieldReferencesSpec, RecordAwareMakeASpec, FluentStaticDslSpec, exception handling).
- [x] 1.2 Make the unresolvable-reference error (plain lambda / no match) state that a method or property reference is required and list the available field/component names. Verify: `./gradlew test --tests '*TypedFieldReferencesSpec' --tests '*DoozerExceptionHandlingTest'` green, including the existing available-fields assertion.

## 2. Kotlin mirrored test suite under `src/test/kotlin`

- [x] 2.1 Add Kotlin fixtures (data class with `var`/`val`/`is`-prefixed boolean, contact with `eMail` casing) in `src/test/kotlin/com/github/mictaege/doozer/`. Verify: `./gradlew compileTestKotlin` compiles.
- [x] 2.2 Mirror `TypedFieldReferencesSpec` and `RecordAwareMakeASpec` as Kotlin specs: property references (`KPerson::firstName`), Java-class method references from Kotlin (`JPerson::getFirstName`), `is`-prefixed boolean property -> backing field `isActive`, record component accessors from Kotlin (`AddressRec::street`), static DSL `with(KPerson::firstName, ...)`, case-insensitive and ambiguity errors, plain-lambda rejection. Verify: `./gradlew test` runs the Kotlin specs green.
- [x] 2.3 Mirror `ExamplesUsingEnumSpec`, `ExamplesUsingStringsSpec`, `FluentStaticDslSpec`, and `DoozerExceptionHandlingTest` as Kotlin specs (parenthesized lambda with explicit `Doozer.With<T>` type — a trailing lambda does not compile for the vararg SAM overloads). Verify: `./gradlew test` runs all Java AND Kotlin specs green.

## 3. Build hygiene — POM stays Java-only

- [x] 3.1 After adding Kotlin test sources, verify kotlin-stdlib is absent from `apiElements` and from the generated POM (`./gradlew generatePomFileForMavenJavaPublication`, grep for kotlin); if the Kotlin Gradle plugin leaks it into `api`, set `kotlin.stdlib.default.dependency=false` in `gradle.properties` and declare kotlin-stdlib as `testImplementation` explicitly. Verify: grep finds no kotlin-stdlib in the POM and `./gradlew test` still green.

## 4. Documentation

- [x] 4.1 Add a Kotlin subsection to README's "Typed field references" section showing `makeA(::KPerson, { p: Doozer.With<KPerson> -> p.with(KPerson::firstName, "Sarah") })` and `with(Person::getFirstName, "Sarah")` for Java classes, noting plain lambdas are not supported. Verify: every README Kotlin snippet matches a passing Kotlin spec example.

## 5. Final validation

- [x] 5.1 Run the full suite `./gradlew test` (Java + Kotlin specs) and `openspec validate kotlin-support`. Verify: build green, change validates.
