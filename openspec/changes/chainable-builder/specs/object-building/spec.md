# Delta: object-building

## ADDED Requirements

### Requirement: Chainable builder form of `makeA`

A new overload `makeA(Class<T> type)` (and a supplier-based variant) SHALL return a builder on
which `with(...)`, `but(...)`, and `apply(...)` can be chained directly and which is terminated
by `build()` returning the constructed object. The builder SHALL also implement `Supplier<T>`.
The existing `makeA(LenientSupplier<T>, LenientConsumer<With<T>>...)` and `makeFrom(...)` forms
SHALL remain unchanged.

#### Scenario: Chainable build of a simple object
- **WHEN** `makeA(Person.class).with(firstName, "Sarah").with(lastName, "Klein").build()` is called
- **THEN** the returned `Person` has firstName "Sarah" and lastName "Klein"

#### Scenario: Chainable build of a nested object tree
- **WHEN** `makeA(Person.class).with(address, makeA(Address.class).with(street, "Mainstreet 8").build()).build()` is called
- **THEN** the returned `Person` holds an `Address` with street "Mainstreet 8"

#### Scenario: apply is chainable
- **WHEN** `makeA(Person.class).apply(Person::setFirstName, "Sarah").build()` is called
- **THEN** the returned `Person` has firstName "Sarah"
