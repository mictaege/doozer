# Design

## Context

`Doozer.makeA(LenientSupplier, ...)` creates the object first and then mutates it via
`With<T>.with(...)`, which uses `Field.set` after `setAccessible(true)`. Record fields are final
and reject `Field.set` since Java 16, so records cannot be built through the supplier-based
entry points at all. The project targets Java 21 (see `build.gradle.kts`). See proposal.md for
motivation.

## Goals / Non-Goals

**Goals:**
- One new public overload `makeA(Class<T>, ...)` that transparently builds normal classes and
  records.
- `with(...)` buffers values for records and fail-fast validation before construction.
- Clear errors for misuse (supplier-based record building, `apply` on records, unknown component
  names).

**Non-Goals:**
- No changes to `makeA(LenientSupplier, ...)` / `makeFrom(...)` behavior for normal classes.
- No support for `apply(...)` on records (records are immutable by design).
- No support for non-canonical record constructors.

## Decisions

### Decision 1: Single `With<T>` with a buffering mode (Option A)

`With<T>` gains an internal mode flag. In normal mode it behaves exactly as today (direct
`Field.set`). In record mode, `with(...)`/`but(...)` store values into a
`Map<String, Object>` keyed by component name instead of touching fields, and `apply(...)`
throws immediately.

```
makeA(Class<T> type, modifiers...)
        |
        +-- type.isRecord() == false --> no-arg constructor + With in NORMAL mode (as today)
        |
        +-- type.isRecord() == true  --> With in RECORD mode
                                              |
                                              +-- with(...) buffers into map
                                              +-- after all modifiers:
                                              |     fail fast if any component missing
                                              |     invoke canonical constructor in component order
```

**Rationale:** keeps the fluent API and the public `With<T>` type unchanged for existing
consumers; the record path reuses the same modifier-running loop in `makeA`.

**Alternatives considered:**
- *Option B (separate record collector class):* cleaner separation, but duplicates the modifier
  loop and adds a second public type to the API surface — rejected to keep the API additive and
  minimal.
- *Option C (only reject records in supplier-based makeA, no Class overload):* no new
  capability — records remain unbuildable.

### Decision 2: Fail fast on missing record components

Before invoking the canonical constructor, compare the buffered map keys against
`Class.getRecordComponents()` names. If any component has no value, throw an
`ObjectCreationException` listing all missing component names. No null/primitive defaults are
silently passed.

**Rationale:** a record's compact/canonical constructor usually validates, and a missing value
would surface as a cryptic NPE from inside user code. Failing fast with the component names is
consistent with the existing "available fields" error for normal classes.

**Alternatives considered:** passing null/default as the original proposal suggested — rejected
because it hides mistakes and breaks on primitive components.

### Decision 3: Error messages list record component names

An unknown `with("name", ...)` on a record throws an `IllegalArgumentException` listing the
record's component names (via `getRecordComponents()`), mirroring the existing
`availableFieldNames` behavior for normal classes.

### Decision 4: Supplier-based `makeA` on records fails with a clear message

In `makeA(LenientSupplier, ...)`, after instantiation, if `obj.getClass().isRecord()`, throw an
`ObjectModificationException` (on first `with`/`but`) or `ObjectCreationException` directing the
caller to `makeA(Class<T>, ...)` — records cannot be field-set via reflection.

## Risks / Trade-offs

- [Risk] `With<T>` becomes stateful in two modes, so future modifiers must respect the mode —
  Mitigation: keep the mode private and funnel all mutations through `with`/`apply`, which already
  check it.
- [Risk] Records with primitive components can never receive null — Mitigation: fail-fast
  (Decision 2) makes this explicit instead of failing inside the constructor.
- [Risk] Compact constructors that transform values run after buffering, so `with(...)` values
  are pre-validation — Mitigation: documented behavior; construction exceptions are wrapped in
  `ObjectCreationException` as today.

## Migration Plan

Purely additive: existing entry points and behavior for normal classes are unchanged. Consumers
who currently call supplier-based `makeA` on records (which fails with `IllegalAccessException`
today) get a clearer error pointing to the new overload.

## Open Questions

None — all decisions that would change the specs or task breakdown are resolved above.
