# Design

## Context

See proposal.md for motivation. doozer uses `org.apache.commons:commons-lang3` only for `FieldUtils.getField(cls, name, true)` to find a field walking the class hierarchy. On Java 21 we can do this natively.

## Goals / Non-Goals

**Goals:**
- Replace `FieldUtils.getField` with an own hierarchy-walking field lookup.
- Remove the `commons-lang3` dependency from `build.gradle.kts`.

**Non-Goals:**
- No public API changes.
- No behavior changes — pure refactor.

## Decisions

### Decision 1: Own field lookup

Walk `Class.getDeclaredField(name)` up the superclass chain manually via a private `findField` helper. Throw `NoSuchFieldException` (wrapped as `IllegalArgumentException`) if not found, preserving the current "field is missing" error semantics.

**Alternatives considered:**
- Keep commons-lang3 — rejected; the whole point is removing it.

### Decision 2: Field.set with setAccessible instead of VarHandle

Initially planned to use `VarHandle` via `MethodHandles.privateLookupIn`, but `VarHandle.set` throws `UnsupportedOperationException` on `final` fields, and doozer's core use case is setting final fields (e.g. in `StrongPersonality`). Therefore keep `Field.set` with `setAccessible(true)` — this still removes the commons-lang3 dependency while preserving the ability to set final fields on the classpath (unnamed module).

**Alternatives considered:**
- VarHandle — rejected because it cannot write final fields.

## Risks / Trade-offs

- [Risk] `setAccessible(true)` on final fields works only in the unnamed module (classpath). → Mitigation: doozer is a test-scenario library always used on the classpath; acceptable.
