# Tasks

## 1. FieldAccessor interface and with/but overloads

- [x] 1.1 Add serializable `FieldAccessor<T, V>` functional interface and `with`/`but` overloads accepting it in `Doozer.java`, and verify it compiles via `./gradlew compileJava`
- [x] 1.2 Implement SerializedLambda-based accessor-name extraction with a clear fallback error, and verify via a new test using `with(Person::getFirstName, ...)`

## 2. Lenient name matching

- [x] 2.1 Implement name derivation (strip get/is, decapitalize) and exact-then-case-insensitive matching against field/record-component names, including the ambiguity error, and verify via tests covering `getEmail` -> `eMail` and the ambiguous case
- [x] 2.2 Wire accessor references into record buffering mode (component matching) and verify `with(AddressRecord::street, ...)` via `./gradlew test --tests '*Record*'` or a new typed-reference spec

## 3. Docs and full verification

- [x] 3.1 Add a typed field references section to README.md and verify the example matches the implemented API
- [x] 3.2 Run the full test suite `./gradlew test` and verify all tests pass
