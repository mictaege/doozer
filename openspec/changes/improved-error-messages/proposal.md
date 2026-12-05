# Proposal

## Why

When a `with(field, ...)` name does not match any instance field, the current error only names
the missing field. In test scenarios, listing the available fields of the target class makes
typos much easier to spot.

## What Changes

- The missing-field error (and similar reflection failures) additionally lists the available
  instance field names of the target class (including inherited ones).
- Internally uses Java 21 pattern matching where it simplifies the failure-handling code.

## Capabilities

### Modified Capabilities

- `object-building`: failure messages for missing fields now include the available field
  names of the target class.

## Impact

- `src/main/java/com/github/mictaege/doozer/Doozer.java` (error message construction)
- `DoozerExceptionHandlingTest` assertions on message content
