# Proposal

## Why

`org.apache.commons:commons-lang3` is a compile dependency of doozer only for
`FieldUtils.getField(...)`. Removing it shrinks the published artifact and improves behavior
under the Java module system (strong encapsulation), since field lookup can use
`MethodHandles.privateLookupIn` + `VarHandle` instead of `Field.set`.

## What Changes

- Replace `FieldUtils.getField(obj.getClass(), field, true)` with an own hierarchy-walking
  field lookup.
- Set field values via `VarHandle` (obtained through `MethodHandles.privateLookupIn`) instead
  of `Field.set`.
- Remove the `commons-lang3` dependency from `build.gradle.kts`.

## Capabilities

No spec-level behavior changes (pure refactor); `skip_specs: true`.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java`
- `build.gradle.kts` (dependency removal)
