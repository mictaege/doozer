# Design

## Context

The current API requires a lambda wrapper per modifier: `makeA(Person.class, p -> p.with(firstName, "Sarah"))`.
The fluent-static-dsl change removes the `p -> p.` boilerplate by letting modifiers be written as plain
static-imported calls: `makeA(Person.class, with(firstName, "Sarah"))`. See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**
- Add a `makeA(Class<T>, ObjModifier<T>...)` overload alongside the existing lambda-based overloads, keeping all existing entry points unchanged.
- Provide static modifier factories `with(Enum, V)`, `with(String, V)`, `but(...)`, `apply(...)` on `Doozer` that produce `ObjModifier<T>` instances.
- Resolve the zero-modifier overload ambiguity with an explicit no-arg `makeA(Class<T> type)` overload.
- Support nested composition (`with(address, makeA(Address.class, with(street, "Main St")))`) via plain Java argument evaluation — no scoped context or thread-locals.

**Non-Goals:**
- Replacing or deprecating the existing lambda-based `makeA`/`makeFrom` forms.
- Implementing the chainable-builder change (separate change, not pursued).
- Compile-time field-ownership safety (enum fields are `Enum<?>`, mismatch surfaces at runtime — same as current API).

## Decisions

### D1: Modifier objects instead of a scoped context

`with(field, value)` returns an `ObjModifier<T>` that is applied later by `makeA`, rather than acting on a
thread-local "current `With<T>`". Target typing infers `T` from the enclosing `makeA(Class<T>, ...)` call.
Nested `makeA` calls compose naturally because Java evaluates inner arguments first.

- **Alternative considered**: Scoped context (thread-local / try-with-resources) holding the active `With<T>`.
  Rejected — adds runtime state management, leak risk, and complexity for no benefit since argument evaluation
  already handles nesting.

### D2: Explicit no-arg overload

`makeA(Class<T> type)` with zero modifiers is ambiguous when both varargs overloads exist. An explicit
no-arg overload `makeA(Class<T> type)` resolves it by being more specific than either varargs form.

- **Alternative considered**: Accept the ambiguity (users write `new Person()` instead).
  Rejected — `makeA(SomeClass.class)` is a natural call and should compile.

### D3: Single `ObjModifier<T>` type for all modifier kinds

`with`, `but`, and `apply` all produce the same `ObjModifier<T>` type (a sealed interface or simple class
hierarchy internally). `makeA` applies them uniformly. This keeps the public surface small.

- **Alternative considered**: Separate types per modifier kind. Rejected — no consumer benefit, more API surface.

## Risks / Trade-offs

- **[Risk]** Mixing DSL modifiers and lambda modifiers in one call does not compile (clear error, not silent).
  → Acceptable — the error message from javac is clear enough; document in README.
- **[Risk]** Standalone `with(...)` outside a `makeA` call infers `T=Object`. → Harmless — the modifier is
  only useful inside `makeA` anyway.
- **[Risk]** Generic varargs produce unchecked warnings. → Suppress with `@SafeVarargs` on the new overload
  (it is static, so this is allowed).

## Migration Plan

Purely additive — no migration needed. Existing code compiles unchanged.

## Open Questions

None — all decisions needed for the task breakdown are resolved.
