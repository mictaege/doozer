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
default constructor are supported) and then apply each modifier in order.

#### Scenario: Simple object with default constructor
- **WHEN** `makeA(Person::new, p -> p.with(firstName, "Sarah"), p -> p.with(lastName, "Klein"))` is called
- **THEN** the returned `Person` has firstName "Sarah" and lastName "Klein"

#### Scenario: Object without default constructor
- **WHEN** `makeA(() -> new Person("Sarah", "Klein"), p -> p.with(age, 47))` is called
- **THEN** the returned `Person` is built from the lambda and has age 47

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

### Requirement: `apply` calls the object's accessible API

`apply(LenientBiConsumer<T, V> method, V with)` SHALL invoke the given method reference (e.g. a
setter) on the built object with the given value; `apply()` SHALL return the built object itself
so any accessible method can be called on it.

#### Scenario: Setter via method reference and direct API access
- **WHEN** `makeA(Person::new, p -> p.apply(Person::setFirstName, "Sarah"), p -> p.apply().setLastName("Klein"))` is called
- **THEN** the returned `Person` has firstName "Sarah" and lastName "Klein"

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
