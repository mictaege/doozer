# Proposal

## Why

The varargs-of-lambdas shape of `makeA`/`makeFrom` forces `p -> p.with(...)` boilerplate on every
modifier, which gets cumbersome when building large object trees. A chainable builder removes the
lambdas for the common case while keeping the existing entry points unchanged.

## What Changes

- New chainable entry point: `makeA(Class<T> type)` (and a supplier variant) returns a
  `With<T>`-based builder on which `.with(...)`, `.but(...)`, and `.apply(...)` can be chained
  directly, terminated by `.build()` (or the builder SHALL implement `Supplier<T>` so it can be
  used where a supplier is expected).
- The existing `makeA(LenientSupplier<T>, LenientConsumer<With<T>>...)` / `makeFrom(...)`
  varargs form stays unchanged for backward compatibility.
- `apply(...)` SHALL be chainable as well; on the record path it remains rejected.

## Capabilities

### Modified Capabilities

- `object-building`: new chainable builder form of `makeA` alongside the existing varargs form.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java` (builder type + overloads)
- Tests and README.md examples
