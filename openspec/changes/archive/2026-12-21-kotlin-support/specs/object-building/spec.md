# Delta: object-building

## MODIFIED Requirements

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

The reference SHALL also resolve when written from Kotlin:

- A Kotlin property reference (e.g. `KPerson::firstName`, including `is`-prefixed boolean properties
  like `KPerson::isActive`, whose backing field keeps the `is` prefix) SHALL resolve to the
  property name, matched like any other candidate name.
- A method reference to a Java accessor written from Kotlin (e.g. `JPerson::getFirstName`,
  `AddressRecord::street`) SHALL resolve exactly as the equivalent Java reference does.
- The raw accessor/property name SHALL be tried as a match candidate in addition to the
  prefix-stripped name, so both Java (`isActive()` -> field `active`) and Kotlin
  (`isActive` property -> field `isActive`) conventions resolve.
- A plain lambda without a referenced name (e.g. `p -> p.with(x -> x.toString(), "x")` in Java or
  `{ it.firstName }` in Kotlin) SHALL fail with a clear error that states a method or property
  reference is required and lists the available field/component names.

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

#### Scenario: Kotlin property reference sets the field
- **WHEN** `makeA(::KPerson, { p: Doozer.With<KPerson> -> p.with(KPerson::firstName, "Sarah") })` is called from Kotlin, where `KPerson` is a Kotlin class with a `firstName` property
- **THEN** the returned object has firstName "Sarah"

#### Scenario: Kotlin `is`-prefixed boolean property sets the backing field
- **WHEN** `makeA(::KPerson, { p: Doozer.With<KPerson> -> p.with(KPerson::isActive, true) })` is called from Kotlin, where `KPerson` declares `val isActive: Boolean` (backing field `isActive`)
- **THEN** the returned object has `isActive` true

#### Scenario: Java accessor method reference written from Kotlin
- **WHEN** `makeA(::JPerson, { p: Doozer.With<JPerson> -> p.with(JPerson::getFirstName, "Sarah") })` is called from Kotlin, where `JPerson` is a Java class
- **THEN** the returned object has firstName "Sarah"

#### Scenario: Record component accessor written from Kotlin
- **WHEN** `makeA(AddressRecord::class.java, { a: Doozer.With<AddressRecord> -> a.with(AddressRecord::street, "Mainstreet 8"); ... })` is called from Kotlin
- **THEN** the returned record has street "Mainstreet 8"

#### Scenario: Static DSL with a Kotlin property reference
- **WHEN** `makeA(::KPerson, with(KPerson::firstName, "Sarah"))` is called from Kotlin with the static modifier factory
- **THEN** the returned object has firstName "Sarah"

#### Scenario: Plain lambda is rejected with a clear error
- **WHEN** `with` is called with a lambda that references no accessor (e.g. `{ it.firstName }` in Kotlin or `x -> x.toString()` in Java)
- **THEN** an error is thrown stating that a method or property reference is required and listing the available field/component names
