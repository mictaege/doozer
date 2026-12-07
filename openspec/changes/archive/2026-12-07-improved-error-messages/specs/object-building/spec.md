# Delta: object-building

## MODIFIED Requirements

### Requirement: Failures during creation or modification are wrapped

Any exception thrown by the supplier, a modifier, or reflection during field access SHALL be
wrapped in a `FunctionalRuntimeException` (from lenientfun). Additionally, when a
`with(field, ...)` name does not match any instance field of the target class, the error message
SHALL list the available instance field names of the target class (including inherited ones).

#### Scenario: Faulty object creation
- **WHEN** `makeA(FaultyPerson::new)` is called and instantiation throws
- **THEN** a `FunctionalRuntimeException` is thrown

#### Scenario: Missing field
- **WHEN** `makeA(() -> new FaultyPerson("Sarah", "Klein"), p -> p.with(nickName, "Sa"))` is called and no field `nickName` exists
- **THEN** a `FunctionalRuntimeException` is thrown

#### Scenario: Missing field error lists available fields
- **WHEN** `makeA(() -> new FaultyPerson("Sarah", "Klein"), p -> p.with(nickName, "Sa"))` is called and no field `nickName` exists
- **THEN** the exception message names `nickName` and lists the available fields of `FaultyPerson`
