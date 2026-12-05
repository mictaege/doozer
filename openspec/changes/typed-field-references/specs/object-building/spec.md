# Delta: object-building

## ADDED Requirements

### Requirement: `with` and `but` accept typed field references

In addition to the enum-based and String-based variants, `with`/`but` SHALL accept an accessor
method reference (e.g. `p -> p.with(Person::getFirstName, "Sarah")`). The field name SHALL be
derived from the accessor method name (decapitalized, stripping a `get` prefix) or, for records,
from the matching record component. The existing enum-based and String-based variants SHALL
remain unchanged.

#### Scenario: Set a field via accessor reference
- **WHEN** `makeA(Person::new, p -> p.with(Person::getFirstName, "Sarah"))` is called
- **THEN** the returned `Person` has firstName "Sarah"

#### Scenario: Rename safety
- **WHEN** the field `firstName` is renamed to `givenName` and the accessor becomes `getGivenName`
- **THEN** code using `with(Person::getFirstName, ...)` no longer compiles
