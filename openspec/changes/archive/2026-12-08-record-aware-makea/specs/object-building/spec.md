# Delta: object-building

## MODIFIED Requirements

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

## ADDED Requirements

### Requirement: Supplier-based `makeA` on a record fails with a clear message

`makeA(LenientSupplier<T>, ...)` and `makeFrom(...)` SHALL detect when the supplied object is a
record and fail with a clear error message directing the caller to the `makeA(Class<T>, ...)`
overload, since record fields cannot be set via reflection.

#### Scenario: Supplier-based makeA on a record
- **WHEN** `makeA(AddressRecord::new, p -> p.with(street, "Mainstreet 8"))` is called, where `AddressRecord` is a record
- **THEN** an error is thrown explaining that records cannot be modified via field access and that `makeA(AddressRecord.class, ...)` should be used
