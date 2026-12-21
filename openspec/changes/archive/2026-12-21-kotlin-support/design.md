# Design

## Context

`With<T>.with(FieldAccessor<T, V>, V)` resolves the referenced accessor via the serializable-lambda
mechanism: `writeReplace` on the reference's class -> `java.lang.invoke.SerializedLambda` ->
`getImplMethodName()` (`Doozer.java`, `accessorMethodName`/`deriveFieldName`/`resolveFieldName`).
For Java method references the impl method name IS the accessor name (`getFirstName`) and works.

Empirically verified with Kotlin 2.4.21 (indy lambdas, the default) against the current doozer
build, a SAM-converted reference from Kotlin is a `...$$Lambda/0x...` class where:

- `JPerson::getFirstName` (Java class referenced from Kotlin): impl method name is a synthetic
  `<capturingMethod>$getFirstName`; the real name is the segment after the last `$`.
- `AddressRec::street` (Java record from Kotlin): synthetic `main$street` -> `street`.
- `KPerson::firstName` / `KPerson::isActive` (Kotlin property references): impl method name is an
  uninformative synthetic `main$lambda$N`, but `capturedArg(0)` is the `KProperty1`/
  `KMutableProperty1` whose `getName()` is the property name (readable without kotlin-reflect).
  The Kotlin backing field has the same name, including the `is` prefix for `isActive`.
- plain lambdas (`{ it.firstName }`): no name information anywhere — must fail with a clear error.
- Kotlin cannot reference `KPerson::getFirstName` for Kotlin-declared classes (does not compile) nor
  `JPerson::firstName` for Java classes (synthetic property references unsupported), so the two
  reference forms above are the complete Kotlin surface.

Kotlin call-site ergonomics verified: a trailing lambda does NOT compile for the vararg SAM
overloads (`makeA(::KPerson) { p -> ... }` fails with "Passing value as a vararg is allowed only
inside a parenthesized argument list" plus uninferred `p`, due to the
`LenientConsumer[]`/`ObjModifier[]` overload pair). The forms that compile are a parenthesized
lambda with an explicit parameter type — `makeA(::KPerson, { p: Doozer.With<KPerson> -> ... })` —
and the static DSL — `makeA(::KPerson, with(KPerson::firstName, "Sarah"))`. For the `Class` overload
the same parenthesized typed form is used: `makeA(AddressRec::class.java, { a: Doozer.With<AddressRec> -> ... })`.

## Goals / Non-Goals

**Goals:**
- `with`/`but`/`ObjModifier` accessor resolution works identically for Java and Kotlin callers,
  for normal classes, inherited/immutable fields, and records (records from Kotlin = Java records).
- Zero new runtime dependencies: kotlin-stdlib must not appear in the published POM.
- All six Java specs mirrored as Kotlin specs under `src/test/kotlin`.

**Non-Goals:**
- No new public API, no separate `doozer-ktx` module, no Kotlin-compiled main sources.
- Plain lambdas as field references stay unsupported (they carry no name) — error message improves.
- Setter references stay unsupported for `with`/`but` (`apply` covers setters and already works).
- Kotlin-declared records don't exist; nothing to do there.

## Decisions

### Decision 1: Candidate-based name resolution in `Doozer.With` (internal only)

Replace the single derived name with an ordered candidate list, matched exactly first (in order),
then case-insensitively-unique across all candidates:

1. For every captured arg of the `SerializedLambda` that is a Kotlin callable reference
   (duck-typed, see Decision 2): `name` and `stripGetIsDecapitalize(name)`.
2. From the impl method name: if it contains `$` (Kotlin synthetic or javac lambda name), use the
   segment after the last `$` only when it looks like an identifier (starts with letter/`_`/`$`,
   not all digits); otherwise the reference carries no name. Add raw name and
   `stripGetIsDecapitalize(name)`.

Rationale: covers Java method refs (unchanged: plain name, no `$`), Kotlin method refs to Java
accessors (`main$getFirstName` -> `getFirstName` -> `firstName`), Kotlin property refs via the
captured `KProperty` (`firstName`, and `isActive` matching the Kotlin backing field), and records
(`street`). The raw-name candidate additionally fixes the Java/Kotlin `is`-convention mismatch
(`isActive()` -> field `active` in Java; property `isActive` -> field `isActive` in Kotlin).
Exact-match precedence and the ambiguous/missing errors keep all existing Java spec scenarios
intact (eMail case-insensitive match, ambiguity rejection, available-fields listing).

**Alternatives considered:** keep single-name derivation and special-case Kotlin — rejected, the two
Kotlin forms need different sources (captured arg vs. name tail); bytecode-reading the synthetic
lambda body — rejected, far too heavy for a test-fixture library.

### Decision 2: Duck-typed Kotlin callable detection — no kotlin-stdlib dependency

A captured arg is treated as a Kotlin callable reference when one of its implemented interfaces is
named `kotlin.reflect.KCallable` (compared by name, never loading the class); the name is then read
via a reflective `getName()` call. This works with kotlin-stdlib alone (no kotlin-reflect needed,
which is what `KProperty.getter` would require) and keeps the published artifact Java-only.

**Alternatives considered:** `compileOnly` kotlin-stdlib + `instanceof KCallable` — rejected: the
published jar would contain Kotlin-stdlib-referencing bytecode and pure-Java consumers could hit
`NoClassDefFoundError` on the accessor path; a `doozer-ktx` module — rejected by the user (single
artifact, duck-typed).

### Decision 3: `writeReplace` lookup walks the class hierarchy, with serialization fallback

Kotlin indy lambdas declare `writeReplace` on the leaf class, but class-mode Kotlin references
(`-Xlambdas=class`, older Kotlin) generate `FunctionReference` subclasses whose `writeReplace`
lives on a superclass — the current leaf-only `getDeclaredMethod` misses those. Walk superclasses
with `setAccessible(true)`; if no `writeReplace` exists anywhere, fall back to a full
`ObjectOutputStream`/`ObjectInputStream` round-trip, which yields the `SerializedLambda` through
the JDK's own mechanism. If both fail, throw the existing "use the enum- or String-based variant"
error.

### Decision 4: Error for unresolvable references (plain lambdas)

When no candidate name exists (plain lambda) or none matches, throw an error that states a method
or property reference is required (e.g. `Person::getFirstName` / `Person::firstName`) and lists
the available field/component names. The existing Java test expecting the available-fields list
in the message stays green because the list is always included.

### Decision 5: Tests — mirror all six Java specs under `src/test/kotlin`

The Kotlin JVM plugin is already applied, so `src/test/kotlin` is picked up automatically and
kotlin-stdlib is already on the test classpath (and confirmed absent from `api`). Kotlin specs
reuse JUnit Jupiter + Hamcrest unchanged and add Kotlin fixtures (data class with `var`/`val`/
`is`-boolean) plus use of the Java fixtures and records from Kotlin. Mirrored specs:
`ExamplesUsingEnumSpec`, `ExamplesUsingStringsSpec`, `TypedFieldReferencesSpec`,
`RecordAwareMakeASpec`, `FluentStaticDslSpec`, `DoozerExceptionHandlingTest`.

### Decision 6: Build hygiene — POM stays Java-only

After adding Kotlin test sources, verify `apiElements` and the generated POM contain no
kotlin-stdlib; if the Kotlin Gradle plugin leaks it into `api`, set
`kotlin.stdlib.default.dependency=false` in `gradle.properties` and declare kotlin-stdlib as
`testImplementation` explicitly.

## Risks / Trade-offs

- [Risk] Kotlin's synthetic impl names (`main$getFirstName`) are compiler-internal and could
  change across Kotlin versions — Mitigation: the idiomatic Kotlin property-reference form is
  resolved via the captured `KProperty` name (stable API), the tail-after-last-`$` rule covers method
  refs, and otherwise we fail with a clear error; mirrored Kotlin tests pin the behavior.
- [Risk] Duck-typing by interface name could match a non-Kotlin class named `kotlin.reflect.KCallable`
  — Mitigation: additionally require the class to be in package `kotlin.reflect`/`kotlin.jvm.internal`
  and that `getName()` exists; worst case is a wrong candidate that fails matching with the
  standard available-fields error.
- [Risk] `setAccessible` on `writeReplace` under strong encapsulation — Mitigation: all involved
  classes (lambda classes, kotlin-stdlib on the classpath) live in the unnamed module, so this is
  fine for the test-fixture use case doozer targets.
- [Risk] Adding a raw-name match candidate could shadow a prefix-stripped match in exotic classes
  that have both `isActive` and `active` fields — Mitigation: exact matches are tried per candidate
  in deterministic order and case-insensitive ambiguity is an explicit error, same as today.

## Migration Plan

Purely internal change plus additive tests/docs: no consumer action needed. Existing Java
behavior is covered by the unchanged Java spec suite, which must stay green throughout.

## Open Questions

None — scope (all six mirrored specs), packaging (duck-typed, no kotlin-stdlib in POM), and the
resolution approach were decided with the user; remaining details are implementation-level.
