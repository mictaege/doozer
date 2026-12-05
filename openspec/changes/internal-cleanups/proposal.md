# Proposal

## Why

Small internal modernizations that became idiomatic since Java 8; no behavior change.

## What Changes

- `Stream.of(objModifier)` → `Arrays.stream(objModifier)` in `makeA`.
- Introduce a sealed doozer exception hierarchy for doozer's own errors instead of reusing
  lenientfun's `FunctionalRuntimeException` for every failure.

## Capabilities

No spec-level behavior changes (pure refactor); `skip_specs: true`.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java` and possibly a new exception type
