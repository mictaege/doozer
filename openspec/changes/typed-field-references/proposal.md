# Proposal

## Why

Fields are currently addressed by enum constant or string name — both stringly-typed, so a
renamed field only fails at test runtime. Compile-time-safe field references would catch
renames at compile time.

## What Changes

- New `with`/`but` overloads accepting an accessor method reference (e.g.
  `p -> p.with(Person::getFirstName, "Sarah")`), resolved to the field name by decapitalizing
  the accessor name (or via record components for records).
- The existing enum-based and String-based `with`/`but` variants stay unchanged for 3rd party
  objects.

## Capabilities

### Modified Capabilities

- `object-building`: additional typed field-reference overloads for `with`/`but`.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java` (new `With<T>` overloads)
- Tests and README.md examples
