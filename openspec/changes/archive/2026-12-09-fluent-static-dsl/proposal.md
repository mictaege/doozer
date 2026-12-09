# Proposal

## Why

Even with chaining, `p -> p.with(...)` style modifiers repeat the receiver. A static-import DSL
lets modifiers be written as plain `with(field, value)` / `apply(method, value)` calls, removing
the lambda wrapper entirely for large object trees.

## What Changes

- New static modifier factory methods on `Doozer` (`with(Enum, V)`, `with(String, V)`,
  `but(...)`, `apply(...)`) that produce modifier objects applicable to the currently active
  `With<T>` context.
- A scoped context (try-with-resources or scoped value) holds the current `With<T>` so nested
  `makeA(...)` calls compose: `makeA(Person.class, with(firstName, "Sarah"), with(address, makeA(Address.class, with(street, "Mainstreet 8"))))`.
- The existing varargs-of-lambdas entry points stay unchanged for backward compatibility.

## Capabilities

### Modified Capabilities

- `object-building`: new static-import modifier DSL (`with`/`but`/`apply` as standalone calls)
  composing with `makeA`/`makeFrom`.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java` (static factories + scoped context)
- Tests and README.md examples
