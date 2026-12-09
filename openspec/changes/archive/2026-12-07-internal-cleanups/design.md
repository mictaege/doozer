# Design

## Context

See proposal.md for motivation. doozer currently reuses lenientfun's `FunctionalRuntimeException` for all internal failures and uses `Stream.of(varargs)` where `Arrays.stream(varargs)` is the idiomatic equivalent.

## Goals / Non-Goals

**Goals:**
- Replace `Stream.of` with `Arrays.stream` in `makeA`.
- Introduce a sealed doozer exception hierarchy so doozer's own errors are distinct from lenientfun's.

**Non-Goals:**
- No public API changes to `makeA`/`makeFrom`/`with`/`but`/`apply` signatures.
- No behavior changes — pure refactor.

## Decisions

### Decision 1: Sealed exception hierarchy shape

Create a sealed interface `DoozerException` (or abstract sealed class) with permitted subclasses for the two failure categories: object creation failure and object modification failure. Use `RuntimeException` as the base so existing `catch` semantics in tests are preserved via the new hierarchy extending it.

**Alternatives considered:**
- Keep using `FunctionalRuntimeException` — rejected because the proposal explicitly wants doozer-specific exceptions.
- Single non-sealed exception class — rejected in favor of a sealed hierarchy per Java 21 idioms.

### Decision 2: Arrays.stream vs Stream.of

`Arrays.stream(T[])` is the direct, idiomatic replacement for `Stream.of(T...)` on an array. No behavioral difference.

## Risks / Trade-offs

- [Risk] Tests currently assert `FunctionalRuntimeException` — if the new exceptions no longer extend it, tests break. → Mitigation: make the sealed hierarchy extend `FunctionalRuntimeException` (or `RuntimeException`) so existing assertions still pass, or update tests if the hierarchy extends `RuntimeException` directly.
