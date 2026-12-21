# Changelog

## 2026.4

- Kotlin support for typed field references: `with`/`but` now also resolve Kotlin property references (`KPerson::firstName`) and Java accessor references written from Kotlin (`Person::getFirstName`); plain lambdas fail with a clear error listing the available fields. All Java specs are mirrored as Kotlin specs under `src/test/kotlin`; the published POM stays Java-only (no kotlin-stdlib)

## 2026.3

- `apply(LenientConsumer)` static factory in the DSL for complex action chains, e.g. `apply(s -> s.get(key).setStockLocation(loc))`

## 2026.2

- Supplier-based DSL overloads: `makeA`/`makeFrom(LenientSupplier, ObjModifier...)` so the static-import DSL also works with constructor references and lambdas

## 2026.1

- **fluent-static-dsl**: static-import modifier DSL — `makeA(Person.class, with(firstName, "Sarah"))` without the lambda wrapper, via new `ObjModifier<T>` and static `with`/`but`/`apply` factories on `Doozer`
- **typed-field-references**: compile-time-safe `with`/`but` via accessor method references (`Person::getFirstName`)
- **record-aware-makea**: `makeA(Class<T>)` overload builds records via their canonical constructor
- **improved-error-messages**: missing-field errors list the available field names
- **drop-commons-lang3**: commons-lang3 dependency removed
- **internal-cleanups**: `Arrays.stream` usage and sealed `DoozerException` hierarchy
- Build modernization: Gradle 9.8.2, Kotlin DSL, Java 21, JUnit 6, JReleaser publishing to Maven Central
