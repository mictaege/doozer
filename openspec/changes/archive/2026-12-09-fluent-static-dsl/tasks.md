# Tasks

## 1. Modifier type and factories

- [x] 1.1 Create `ObjModifier<T>` class in `src/main/java/com/github/mictaege/doozer/` holding field name and value (or method reference for `apply`), with a package-private `applyTo(With<T>)` method. Verify: `./gradlew compileJava` succeeds.
- [x] 1.2 Add static factories `with(Enum<?>, V)`, `with(String, V)`, `but(Enum<?>, V)`, `but(String, V)`, `apply(LenientBiConsumer, V)` on `Doozer` returning `ObjModifier<T>`. Verify: `./gradlew compileJava` succeeds.

## 2. New makeA overloads

- [x] 2.1 Add `@SafeVarargs` overload `makeA(Class<T> type, ObjModifier<T>... modifiers)` that builds the object (normal class or record, reusing existing logic) and applies each modifier. Verify: `./gradlew compileJava` succeeds.
- [x] 2.2 Add explicit no-arg overload `makeA(Class<T> type)` delegating to the existing logic, resolving the zero-modifier ambiguity. Verify: `makeA(Person.class)` compiles in a test.

## 3. Tests

- [x] 3.1 Add `FluentStaticDslSpec.java` covering: basic DSL build, nested DSL composition, string-field variant, `apply` in DSL form, no-arg `makeA(Person.class)`, and record building via DSL. Verify: `./gradlew test --tests FluentStaticDslSpec` passes.
- [x] 3.2 Verify existing tests still pass (backward compatibility). Verify: `./gradlew test` passes fully.

## 4. Documentation

- [x] 4.1 Add a fluent-static-dsl example section to `README.md` showing static-import usage. Verify: example code in README matches a passing test.
