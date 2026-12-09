# Delta: object-building

## ADDED Requirements

### Requirement: `with` and `but` accept typed field references

In addition to the enum-based and String-based variants, `with`/`but` SHALL accept an accessor
method reference (e.g. `p -> p.with(Person::getFirstName, "Sarah")`) via a serializable
`FieldAccessor<T, V>` functional interface, so the referenced method is resolved at compile time.
Only accessors are supported — not setters. The field name SHALL be derived from the accessor
method name by stripping a `get`/`is` prefix and decapitalizing (e.g. `getFirstName` ->
`firstName`, `isActive` -> `active`); for records the accessor name SHALL match the record
component directly (e.g. `street()` -> `street`). The derived name SHALL be matched against the
target's field/component names exactly first, then case-insensitively as a fallback (so
`getEmail` also matches a field `eMail`); if the case-insensitive match is ambiguous, an error
SHALL be thrown. If no name matches, the error SHALL list the available field/component names.
The existing enum-based and String-based variants SHALL remain unchanged.

#### Scenario: Set a field via accessor reference
- **WHEN** `makeA(Person::new, p -> p.with(Person::getFirstName, "Sarah"))` is called
- **THEN** the returned `Person` has firstName "Sarah"

#### Scenario: Rename safety
- **WHEN** the field `firstName` is renamed to `givenName` and the accessor becomes `getGivenName`
- **THEN** code using `with(Person::getFirstName, ...)` no longer compiles

#### Scenario: Lenient case-insensitive name matching
- **WHEN** `makeA(SomeClass::new, p -> p.with(SomeClass::getEmail, "s@example.org"))` is called, where the field is named `eMail`
- **THEN** the returned object has eMail "s@example.org"

#### Scenario: Ambiguous case-insensitive match is rejected
- **WHEN** a class has both fields `email` and `eMail` and `with(SomeClass::getEmail, ...)` is called
- **THEN** an error is thrown explaining the ambiguity

#### Scenario: Unknown accessor-derived name lists available fields
- **WHEN** `makeA(Person::new, p -> p.with(Person::getFirstName, "Sarah"))` is called but no field matching `firstName` exists
- **THEN** an error is thrown listing the available field names

#### Scenario: Typed field reference for a record component
- **WHEN** `makeA(AddressRecord.class, a -> a.with(AddressRecord::street, "Mainstreet 8"), ...)` is called
- **THEN** the returned record has street "Mainstreet 8"
