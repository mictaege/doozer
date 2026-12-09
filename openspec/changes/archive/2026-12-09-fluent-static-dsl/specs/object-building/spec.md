# Delta: object-building

## ADDED Requirements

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
