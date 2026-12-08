# Tasks

## 1. Record-aware `makeA(Class<T>, ...)` overload

- [x] 1.1 Add `makeA(Class<T> type, LenientConsumer<With<T>>... objModifier)` overload in `Doozer.java` that dispatches on `Class.isRecord()` (normal class: no-arg constructor + existing modifier loop; record: buffering path) and verify it compiles via `./gradlew compileJava`
- [x] 1.2 Add buffering mode to `With<T>`: private mode flag, `Map<String, Object>` value buffer, `with(...)`/`but(...)` store by name in record mode and `apply(...)` rejects with a clear error in record mode, and verify existing tests still pass via `./gradlew test`

## 2. Record construction with fail-fast validation

- [x] 2.1 Implement canonical-constructor resolution from `Class.getRecordComponents()` and invocation with buffered values in component order, and verify with a new record fixture test via `./gradlew test --tests '*Record*'`
- [x] 2.2 Add fail-fast check listing all record components missing a `with(...)` value before construction, and verify the error message via a test asserting the missing component names appear
- [x] 2.3 Add error listing record component names for unknown `with("name", ...)` on records, and verify via a test asserting the component names appear

## 3. Misuse errors and tests

- [x] 3.1 Add clear error when supplier-based `makeA`/`makeFrom` is used on a record, directing to `makeA(Class<T>, ...)`, and verify via a test asserting the message
- [x] 3.2 Add tests for nested records (`makeA(ParentRecord.class, p -> p.with(child, makeA(ChildRecord.class, ...)))`) and verify via `./gradlew test`

## 4. Docs and full verification

- [x] 4.1 Add a records section to README.md showing `makeA(SomeRecord.class, ...)` usage and verify the example matches the implemented API
- [x] 4.2 Run the full test suite `./gradlew test` and verify all tests pass
