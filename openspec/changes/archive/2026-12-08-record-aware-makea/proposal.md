# Proposal

## Why

doozer was created for Java 8 and addresses fields via reflection (`Field.set`), which cannot
modify the final fields of records (rejected with `IllegalAccessException` since Java 16).
Records are the idiomatic data type on Java 21, so doozer currently cannot build them at all.

## What Changes

- New overload `makeA(Class<T> type, LenientConsumer<With<T>>... objModifier)` that internally
  detects via `Class.isRecord()` whether `type` is a record or a normal class:
  - Normal class: instantiate via the no-arg constructor, apply modifiers as today.
  - Record: resolve the canonical constructor from `Class.getRecordComponents()`, buffer the
    `with(...)` values by component name, and invoke the constructor with the values in
    component order. Components without a value are passed as null/default and reported.
- `apply(...)` (setter-based modification) is unsupported for records and rejected with a clear
  error, since records have no mutable state after construction.
- Existing `makeA(LenientSupplier<T>, ...)` / `makeFrom(...)` entry points stay unchanged.

## Capabilities

### Modified Capabilities

- `object-building`: new `makeA(Class<T>, ...)` entry point with record-aware dispatch;
  `with(...)` buffers values for records instead of setting fields; `apply(...)` rejected for
  records.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java` (new overload + record branch)
- Tests in `src/test/java/com/github/mictaege/doozer/` (record fixtures and specs)
- README.md (records section)
