# Design

## Context

`With<T>.with(...)` currently accepts an `Enum<?>` constant or a `String` field name — both
stringly-typed, so a renamed field only fails at test runtime. The goal is compile-time-safe
field references via accessor method references (`with(Person::getFirstName, "Sarah")`).
See proposal.md for motivation.

## Goals / Non-Goals

**Goals:**
- `with`/`but` overloads taking an accessor method reference, resolved to a field/component name
  at runtime but checked at compile time.
- Lenient name matching (exact, then case-insensitive unique) so casing mismatches between
  accessor and field just work.
- Works for normal classes (field set) and records (buffered component, per record-aware-makea).

**Non-Goals:**
- Setter method references are not supported — accessors only.
- Enum-based and String-based variants stay unchanged (3rd party objects).

## Decisions

### Decision 1: Serializable `FieldAccessor<T, V>` interface + SerializedLambda extraction

A new public functional interface in doozer:

```java
public interface FieldAccessor<T, V> extends Serializable {
    V access(T obj);
}
```

`with(FieldAccessor<T, V> accessor, V be)` extracts the referenced method name via the
`SerializedLambda` mechanism (`writeReplace` -> `java.lang.invoke.SerializedLambda.getImplMethodName()`).
This requires the target interface to be `Serializable` — none of the lenientfun interfaces or
`java.util.function.Function` are, which is why a doozer-owned interface is needed.

**Alternatives considered:** reusing `LenientFunction`/`Function` — rejected because method
references targeting non-serializable interfaces cannot be introspected at runtime.

If extraction fails, the error tells the caller to use the enum or String variant.

### Decision 2: Name derivation — strip prefix, decapitalize, then lenient matching

1. Strip `get`/`is` prefix from the accessor name; record accessors have no prefix.
2. Decapitalize the remainder (`getFirstName` -> `firstName`, `isActive` -> `active`).
3. Match against declared field names (walking superclasses) or record component names:
   exact match first, then case-insensitive; ambiguous case-insensitive matches and no match
   both throw errors listing the available names.

**Rationale:** rename safety comes from the compile-time method reference, not from strict name
derivation, so lenient matching costs no safety and absorbs JavaBean casing quirks
(`getEmail` -> field `eMail`, `getURL` -> `url`).

### Decision 3: Record interplay

In the buffering mode of `With<T>` (record-aware-makea), an accessor reference maps directly to
the record component of the same derived name, and feeds the same buffer/fail-fast path.

## Risks / Trade-offs

- [Risk] SerializedLambda extraction relies on lambda serialization internals —
  Mitigation: `java.lang.invoke.SerializedLambda` is a supported JDK class; failure degrades to
  a clear error pointing at the enum/String variants.
- [Risk] Case-insensitive fallback could mask a typo'd accessor that happens to match another
  field — Mitigation: exact match takes precedence; ambiguity is an explicit error.

## Migration Plan

Purely additive overloads; existing enum/String behavior unchanged.

## Open Questions

None — accessor-only scope, overload resolution, and failure modes are decided above.
