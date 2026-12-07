# Tasks

- [x] Replace `Stream.of(objModifier)` with `Arrays.stream(objModifier)` in `Doozer.makeA` and update the import.
- [x] Create a sealed doozer exception hierarchy (e.g. `DoozerException` sealed interface with permitted subclasses) in `src/main/java/com/github/mictaege/doozer/`.
- [x] Replace usages of `FunctionalRuntimeException` in `Doozer.java` with the new doozer exceptions.
- [x] Update `DoozerExceptionHandlingTest` if needed so exception assertions still pass.
- [x] Run `./gradlew test` to verify all tests pass.
