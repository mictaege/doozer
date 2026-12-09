# Tasks

- [x] Add a private static hierarchy-walking field lookup method in `Doozer.With` replacing `FieldUtils.getField`.
- [x] Replace `FieldUtils.getField` + `Field.set` usage with own lookup + `setAccessible(true)` + `Field.set` in the `with(String, V)` method.
- [x] Remove the `org.apache.commons.lang3.reflect.FieldUtils` import from `Doozer.java`.
- [x] Remove the `commons-lang3` dependency from `build.gradle.kts`.
- [x] Replace `Validate` usages in `StrongPersonality.java` test fixture with plain Java checks.
- [x] Run `./gradlew test` to verify all tests pass.
