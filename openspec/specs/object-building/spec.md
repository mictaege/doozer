# Doozer Object Building Specification

## Purpose

The public API of `doozer` (`com.github.mictaege.doozer.Doozer`): fluent entry points that create
any Java object and set its state — including immutable and inherited fields — without builder
classes or weakened object APIs. Intended especially for integration and acceptance test
scenarios that build complex object trees.

## Requirements

### Requirement: `makeA` creates an object and applies modifiers

`makeA(LenientSupplier<T> objSupplier, LenientConsumer<With<T>>... objModifier)` SHALL instantiate
the object via the given supplier (a constructor reference or lambda, so classes without a
default constructor are supported) and then apply each modifier in order. Additionally, a new
overload `makeA(Class<T> type, LenientConsumer<With<T>>... objModifier)` SHALL create objects of
normal classes and records through one entry point, detecting the kind via `Class.isRecord()`:

- For a normal class, `makeA(Class<T>, ...)` SHALL instantiate via the no-arg constructor and
  apply modifiers exactly as `makeA(LenientSupplier, ...)` does.
- For a record, `makeA(Class<T>, ...)` SHALL resolve the canonical constructor from the record
  components, collect the `with(...)` values by component name, and invoke the constructor with
  the values in component order. Before invoking the constructor, `makeA(Class<T>, ...)` SHALL
  fail fast with an error listing every record component that has no `with(...)` value, instead
  of passing null/primitive defaults silently.

#### Scenario: Simple object with default constructor
- **WHEN** `makeA(Person::new, p -> p.with(firstName, "Sarah"), p -> p.with(lastName, "Klein"))` is called
- **THEN** the returned `Person` has firstName "Sarah" and lastName "Klein"

#### Scenario: Object without default constructor
- **WHEN** `makeA(() -> new Person("Sarah", "Klein"), p -> p.with(age, 47))` is called
- **THEN** the returned `Person` is built from the lambda and has age 47

#### Scenario: Build a normal class via Class overload
- **WHEN** `makeA(Person.class, p -> p.with(firstName, "Sarah"))` is called
- **THEN** the returned `Person` has firstName "Sarah"

#### Scenario: Build a record via Class overload
- **WHEN** `makeA(AddressRecord.class, p -> p.with(street, "Mainstreet 8"), p -> p.with(zip, "60311"), p -> p.with(town, "Frankfurt"), p -> p.with(country, "DE"))` is called, where `AddressRecord` is a record with components street, zip, town, country
- **THEN** the returned record has street "Mainstreet 8", zip "60311", town "Frankfurt", country "DE"

#### Scenario: Fail fast on missing record components
- **WHEN** `makeA(AddressRecord.class, p -> p.with(street, "Mainstreet 8"), p -> p.with(town, "Frankfurt"))` is called, where `AddressRecord` has components street, zip, town, country
- **THEN** an error is thrown before construction listing the missing components zip and country

#### Scenario: Unknown with() name on a record lists component names
- **WHEN** `makeA(AddressRecord.class, p -> p.with("streat", "Mainstreet 8"))` is called
- **THEN** an error is thrown listing the available record component names (street, zip, town, country)

#### Scenario: Nested records compose
- **WHEN** `makeA(PersonRecord.class, p -> p.with(name, "Sarah"), p -> p.with(address, makeA(AddressRecord.class, a -> a.with(street, "Mainstreet 8"), a -> a.with(zip, "60311"), a -> a.with(town, "Frankfurt"), a -> a.with(country, "DE"))))` is called
- **THEN** the returned `PersonRecord` has name "Sarah" and a fully built `AddressRecord`

### Requirement: `makeFrom` reuses a building strategy as a template

`makeFrom(LenientSupplier<T> template, LenientConsumer<With<T>>... objModifier)` SHALL build an
object from the given template supplier and then apply the `but(...)` overrides, so one building
strategy can produce a variety of similar objects.

#### Scenario: Derived objects from one template
- **WHEN** `makeFrom(personTemplate, p -> p.but(firstName, "Laura"), p -> p.but(age, 29))` is called
- **THEN** the result matches the template except firstName "Laura" and age 29, and has a fresh id

### Requirement: `with` sets fields by enum or by name

`with(Enum<?> field, V be)` SHALL set the instance field whose name equals the enum constant's
name (case-sensitive); `with(String field, V be)` SHALL set the field with that name, enabling
objects from 3rd party libraries that cannot declare a fields enum. Both SHALL work for
immutable and inherited fields.

#### Scenario: Immutable and inherited fields
- **WHEN** `makeA(Person::new, p -> p.with(id, "4711"), p -> p.with(firstName, "Sarah"))` is called, where `id` is an inherited immutable field
- **THEN** the returned object has id "4711" and firstName "Sarah"

#### Scenario: 3rd party object via string field names
- **WHEN** `makeA(Person::new, p -> p.with("firstName", "Sarah"))` is called
- **THEN** the returned object has firstName "Sarah"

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

### Requirement: `apply` calls the object's accessible API

`apply(LenientBiConsumer<T, V> method, V with)` SHALL invoke the given method reference (e.g. a
setter) on the built object with the given value; `apply()` SHALL return the built object itself
so any accessible method can be called on it. For records, `apply(...)` SHALL be rejected with a
clear error because records have no mutable state after construction.

#### Scenario: Setter via method reference and direct API access
- **WHEN** `makeA(Person::new, p -> p.apply(Person::setFirstName, "Sarah"), p -> p.apply().setLastName("Klein"))` is called
- **THEN** the returned `Person` has firstName "Sarah" and lastName "Klein"

#### Scenario: apply rejected for records
- **WHEN** `makeA(SomeRecord.class, p -> p.apply(SomeRecord::someSetter, "x"))` is called
- **THEN** an error is thrown explaining that apply is not supported for records

### Requirement: Supplier-based `makeA` on a record fails with a clear message

`makeA(LenientSupplier<T>, ...)` and `makeFrom(...)` SHALL detect when the supplied object is a
record and fail with a clear error message directing the caller to the `makeA(Class<T>, ...)`
overload, since record fields cannot be set via reflection.

#### Scenario: Supplier-based makeA on a record
- **WHEN** `makeA(AddressRecord::new, p -> p.with(street, "Mainstreet 8"))` is called, where `AddressRecord` is a record
- **THEN** an error is thrown explaining that records cannot be modified via field access and that `makeA(AddressRecord.class, ...)` should be used

### Requirement: Building object trees via nested calls

Nested `makeA(...)` calls SHALL compose so that a parent object can hold fully built child
objects (and collections of them).

#### Scenario: Nested object tree
- **WHEN** `makeA(Person::new, ..., p -> p.with(address, makeA(Address::new, ...)), p -> p.with(notes, asList(makeA(Note::new, ...))))` is called
- **THEN** the returned `Person` holds the built `Address` and the built `Note` in its notes list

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

### Requirement: Static-import modifier DSL

`Doozer` SHALL provide static modifier factories `with(Enum, V)`, `with(String, V)`,
`but(Enum, V)`, `but(String, V)`, and `apply(LenientBiConsumer, V)` that produce modifier objects
applied to the currently active `With<T>` of an enclosing `makeA`/`makeFrom` call, so modifiers
can be written as plain static-imported calls without a lambda wrapper. Nested `makeA(...)`
calls SHALL compose by establishing their own active context.

#### Scenario: Static-import DSL build
- **WHEN** `makeA(Person.class, with(firstName, "Sarah"), with(lastName, "Klein"))` is called with static imports of the modifier factories and `Person.Fields`
- **THEN** the returned `Person` has firstName "Sarah" and lastName "Klein"

#### Scenario: Nested DSL composition
- **WHEN** `makeA(Person.class, with(address, makeA(Address.class, with(street, "Mainstreet 8"))))` is called
- **THEN** the returned `Person` holds an `Address` with street "Mainstreet 8"

#### Scenario: apply in DSL form
- **WHEN** `makeA(Person.class, apply(Person::setFirstName, "Sarah"))` is called
- **THEN** the returned `Person` has firstName "Sarah"
