# Design

## Context

See proposal.md for motivation. Currently when `with(field, ...)` references a non-existent field, the error only says `The field 'X' is missing`. In test scenarios this makes typos hard to spot.

## Goals / Non-Goals

**Goals:**
- Missing-field error message lists all available instance field names of the target class (including inherited).
- Use Java 21 pattern matching in the failure-handling code where it simplifies things.

**Non-Goals:**
- No change to exception types — still wrapped in the doozer exception hierarchy.
- No public API changes.

## Decisions

### Decision 1: Collect field names during hierarchy walk

Extend `findField` (or add a companion method) to also collect all declared field names while walking the class hierarchy. On `NoSuchFieldException`, include the collected names in the `IllegalArgumentException` message.

### Decision 2: Java 21 pattern matching in catch

Use `catch (NoSuchFieldException e)` pattern (already present) and switch to pattern matching for the exception chain where it simplifies the wrapping logic.

## Risks / Trade-offs

- [Risk] Message format change could break tests asserting on exact message text. → Mitigation: update `DoozerExceptionHandlingTest` assertions accordingly.
