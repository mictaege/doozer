package com.github.mictaege.doozer;

import com.github.mictaege.doozer.DoozerException.ObjectCreationException;
import com.github.mictaege.doozer.DoozerException.ObjectModificationException;
import com.github.mictaege.lenientfun.LenientBiConsumer;
import com.github.mictaege.lenientfun.LenientConsumer;
import com.github.mictaege.lenientfun.LenientSupplier;

import java.beans.Introspector;
import java.lang.invoke.SerializedLambda;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**  It's only meaning of life is to build all kinds of objects as sweet as sugar. */
public final class Doozer {

    /** hidden constructor */
    private Doozer() {
        super();
    }

    /**
     * @param objSupplier Either a lambda or a constructor reference to create the object
     * @param objModifier Endless list of lambdas to modify the object
     * @param <T> The type of the object to make
     * @return The object
     */
    public static <T> T  makeA(final LenientSupplier<T> objSupplier, final LenientConsumer<With<T>>... objModifier) {
        final T obj;
        try {
            obj = objSupplier.get();
        } catch (final Exception e) {
            throw new ObjectCreationException("Error during object creation.", e);
        }
        applyModifiers(obj, objModifier);
        return obj;
    }

    /**
     * @param type Either a normal class (instantiated via its no-arg constructor) or a record
     *             (built via its canonical constructor from the buffered with(...) values)
     * @param objModifier Endless list of lambdas to modify the object
     * @param <T> The type of the object to make
     * @return The object
     */
    public static <T> T makeA(final Class<T> type, final LenientConsumer<With<T>>... objModifier) {
        if (type.isRecord()) {
            return makeARecord(type, objModifier);
        }
        final T obj;
        try {
            final Constructor<T> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            obj = constructor.newInstance();
        } catch (final Exception e) {
            throw new ObjectCreationException("Error during object creation.", e);
        }
        applyModifiers(obj, objModifier);
        return obj;
    }

    private static <T> void applyModifiers(final T obj, final LenientConsumer<With<T>>... objModifier) {
        Arrays.stream(objModifier).forEach(
                m -> {
                    try {
                        m.accept(new With<>(obj));
                    } catch (final Exception e) {
                        throw new ObjectModificationException("Error during object modification.", e);
                    }
                }
        );
    }

    private static <T> T makeARecord(final Class<T> type, final LenientConsumer<With<T>>... objModifier) {
        final With<T> with = new With<>(type);
        Arrays.stream(objModifier).forEach(
                m -> {
                    try {
                        m.accept(with);
                    } catch (final Exception e) {
                        throw new ObjectModificationException("Error during object modification.", e);
                    }
                }
        );
        final RecordComponent[] components = type.getRecordComponents();
        final List<String> missing = new ArrayList<>();
        for (final RecordComponent component : components) {
            if (!with.buffer.containsKey(component.getName())) {
                missing.add(component.getName());
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalArgumentException("Missing values for record components of " + type.getSimpleName() + ": " + String.join(", ", missing));
        }
        try {
            final Class<?>[] componentTypes = Arrays.stream(components).map(RecordComponent::getType).toArray(Class<?>[]::new);
            final Constructor<T> constructor = type.getDeclaredConstructor(componentTypes);
            constructor.setAccessible(true);
            final Object[] args = Arrays.stream(components).map(c -> with.buffer.get(c.getName())).toArray();
            return constructor.newInstance(args);
        } catch (final Exception e) {
            throw new ObjectCreationException("Error during record creation.", e);
        }
    }

    /**
     * @see #makeA(LenientSupplier, LenientConsumer[])
     */
    public static <T> T  makeFrom(final LenientSupplier<T> objSupplier, final LenientConsumer<With<T>>... objModifier) {
        return makeA(objSupplier, objModifier);
    }

    /**
     * @see #makeA(LenientSupplier, ObjModifier[])
     */
    @SafeVarargs
    public static <T> T makeFrom(final LenientSupplier<T> objSupplier, final ObjModifier<T>... modifiers) {
        return makeA(objSupplier, modifiers);
    }

    /**
     * No-arg overload resolving the zero-modifier ambiguity between the lambda-based and
     * DSL-based varargs overloads of {@link #makeFrom(LenientSupplier, LenientConsumer[])} and
     * {@link #makeFrom(LenientSupplier, ObjModifier[])}.
     *
     * @param objSupplier A constructor reference or lambda creating the object
     * @param <T> The type of the object to make
     * @return The object
     */
    public static <T> T makeFrom(final LenientSupplier<T> objSupplier) {
        return makeA(objSupplier);
    }

    /**
     * No-arg overload resolving the zero-modifier ambiguity between the lambda-based and
     * DSL-based varargs overloads of {@link #makeA(LenientSupplier, LenientConsumer[])} and
     * {@link #makeA(LenientSupplier, ObjModifier[])}.
     *
     * @param objSupplier A constructor reference or lambda creating the object
     * @param <T> The type of the object to make
     * @return The object
     */
    @SuppressWarnings("unchecked")
    public static <T> T makeA(final LenientSupplier<T> objSupplier) {
        return makeA(objSupplier, (LenientConsumer<With<T>>[]) new LenientConsumer[0]);
    }

    /**
     * DSL-based variant of {@link #makeA(LenientSupplier, LenientConsumer[])}: modifiers are plain
     * static-imported calls ({@link #with(Enum, Object)}, {@link #but(Enum, Object)},
     * {@link #apply(LenientBiConsumer, Object)}) instead of lambdas.
     *
     * @param objSupplier A constructor reference or lambda creating the object
     * @param modifiers Modifiers produced by the static factories
     * @param <T> The type of the object to make
     * @return The object
     */
    @SafeVarargs
    public static <T> T makeA(final LenientSupplier<T> objSupplier, final ObjModifier<T>... modifiers) {
        @SuppressWarnings("unchecked")
        final LenientConsumer<With<T>>[] consumers = Arrays.stream(modifiers)
                .map(m -> (LenientConsumer<With<T>>) m::applyTo)
                .toArray(LenientConsumer[]::new);
        return makeA(objSupplier, consumers);
    }

    /**
     * No-arg overload resolving the zero-modifier ambiguity between the lambda-based and
     * DSL-based varargs overloads of {@link #makeA(Class, LenientConsumer[])} and
     * {@link #makeA(Class, ObjModifier[])}.
     *
     * @param type The class of the object to make
     * @param <T> The type of the object to make
     * @return The object
     */
    @SuppressWarnings("unchecked")
    public static <T> T makeA(final Class<T> type) {
        return makeA(type, (LenientConsumer<With<T>>[]) new LenientConsumer[0]);
    }

    /**
     * DSL-based variant of {@link #makeA(Class, LenientConsumer[])}: modifiers are plain
     * static-imported calls ({@link #with(Enum, Object)}, {@link #but(Enum, Object)},
     * {@link #apply(LenientBiConsumer, Object)}) instead of lambdas.
     *
     * @param type Either a normal class or a record
     * @param modifiers Modifiers produced by the static factories
     * @param <T> The type of the object to make
     * @return The object
     */
    @SafeVarargs
    public static <T> T makeA(final Class<T> type, final ObjModifier<T>... modifiers) {
        @SuppressWarnings("unchecked")
        final LenientConsumer<With<T>>[] consumers = Arrays.stream(modifiers)
                .map(m -> (LenientConsumer<With<T>>) m::applyTo)
                .toArray(LenientConsumer[]::new);
        return makeA(type, consumers);
    }

    /**
     * Static modifier factory for the DSL form of {@link #makeA(Class, ObjModifier[])}.
     *
     * @param field The enum constant naming the field
     * @param be The value for the field
     * @param <T> The type of the object to modify (inferred from the enclosing makeA call)
     * @param <V> The type of the value
     * @return A modifier to pass to {@code makeA}
     */
    public static <T, V> ObjModifier<T> with(final Enum<?> field, final V be) {
        return ObjModifier.withField(field, be);
    }

    /**
     * Static modifier factory for the DSL form of {@link #makeA(Class, ObjModifier[])}.
     *
     * @param field The name of the field
     * @param be The value for the field
     * @param <T> The type of the object to modify (inferred from the enclosing makeA call)
     * @param <V> The type of the value
     * @return A modifier to pass to {@code makeA}
     */
    public static <T, V> ObjModifier<T> with(final String field, final V be) {
        return ObjModifier.withField(field, be);
    }

    /**
     * @see #with(Enum, Object)
     */
    public static <T, V> ObjModifier<T> but(final Enum<?> field, final V be) {
        return ObjModifier.withField(field, be);
    }

    /**
     * @see #with(String, Object)
     */
    public static <T, V> ObjModifier<T> but(final String field, final V be) {
        return ObjModifier.withField(field, be);
    }

    /**
     * Static modifier factory using a typed accessor method reference, e.g.
     * {@code with(Person::getFirstName, "Sarah")}.
     *
     * @param field The accessor method reference naming the field
     * @param be The value for the field
     * @param <T> The type of the object to modify (inferred from the enclosing makeA call)
     * @param <V> The type of the value
     * @return A modifier to pass to {@code makeA}
     */
    public static <T, V> ObjModifier<T> with(final FieldAccessor<T, V> field, final V be) {
        return ObjModifier.withAccessor(field, be);
    }

    /**
     * @see #with(FieldAccessor, Object)
     */
    public static <T, V> ObjModifier<T> but(final FieldAccessor<T, V> field, final V be) {
        return ObjModifier.withAccessor(field, be);
    }

    /**
     * Static modifier factory for the DSL form of {@link #makeA(Class, ObjModifier[])}.
     *
     * @param method Method reference to invoke on the built object
     * @param with The value to pass
     * @param <T> The type of the object to modify (inferred from the enclosing makeA call)
     * @param <V> The type of the value
     * @return A modifier to pass to {@code makeA}
     */
    public static <T, V> ObjModifier<T> apply(final LenientBiConsumer<T, V> method, final V with) {
        return ObjModifier.applyMethod(method, with);
    }

    /**
     * Static modifier factory running an arbitrary action on the built object, e.g. a complex
     * setter chain: {@code apply(s -> s.get(key).setStockLocation(compartment))}.
     *
     * @param action The action to run on the object
     * @param <T> The type of the object to modify (inferred from the enclosing makeA call)
     * @return A modifier to pass to {@code makeA}
     */
    public static <T> ObjModifier<T> apply(final LenientConsumer<T> action) {
        return ObjModifier.applyAction(action);
    }

    /**
     * A modification of the object.
     *
     * @param <T> The type of the object
     */
    public static class With<T> {

        private final T obj;
        private final Class<T> recordType;
        private final Map<String, Object> buffer = new LinkedHashMap<>();

        With(final T obj) {
            super();
            this.obj = obj;
            this.recordType = null;
        }

        With(final Class<T> recordType) {
            super();
            this.obj = null;
            this.recordType = recordType;
        }

        /**
         * @param field An enum that defines the field of the object to modify. E.g. 'PersonField.firstName'.
         *                      Note that name of the enum has to be case-sensitive equal to the objects instance field.
         *                      So if an object 'Person' has a field 'firstName' the enum has to have the name
         *                      'PersonField.firstName' and not 'PersonField.FIRSTNAME', or 'PersonField.firstname' etc.
         * @param be The value for the field
         * @param <V> The type of the value
         */
        public <V> void with(final Enum<?> field, final V be) {
            with(field.name(), be);
        }

        /**
         * @param field A String that defines the field of the object to modify. E.g. 'firstName'.
         *                      Note that the given name has to be case-sensitive equal to the objects instance field.
         *                      So if an object 'Person' has a field 'firstName' the given name has to have the name
         *                      'firstName' and not 'FIRSTNAME', or 'firstname' etc.
         * @param be The value for the field
         * @param <V> The type of the value
         */
        public <V> void with(String field, V be) {
            if (recordType != null) {
                final List<String> componentNames = Arrays.stream(recordType.getRecordComponents()).map(RecordComponent::getName).collect(Collectors.toList());
                if (!componentNames.contains(field)) {
                    throw new IllegalArgumentException("The record component '" + field + "' is missing. Available components: " + String.join(", ", componentNames));
                }
                buffer.put(field, be);
                return;
            }
            if (obj.getClass().isRecord()) {
                throw new IllegalArgumentException("Records cannot be modified via field access. Use makeA(" + obj.getClass().getSimpleName() + ".class, ...) instead.");
            }
            try {
                final Field fieldObj = findField(obj.getClass(), field);
                fieldObj.setAccessible(true);
                fieldObj.set(obj, be);
            } catch (NoSuchFieldException e) {
                throw new IllegalArgumentException("The field '" + field + "' is missing. Available fields: " + availableFieldNames(obj.getClass()));
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException(e);
            }
        }

        private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
            Class<?> current = cls;
            while (current != null) {
                try {
                    return current.getDeclaredField(name);
                } catch (NoSuchFieldException e) {
                    current = current.getSuperclass();
                }
            }
            throw new NoSuchFieldException(name);
        }

        private static String availableFieldNames(Class<?> cls) {
            final var names = new java.util.TreeSet<String>();
            Class<?> current = cls;
            while (current != null) {
                for (final Field f : current.getDeclaredFields()) {
                    names.add(f.getName());
                }
                current = current.getSuperclass();
            }
            return String.join(", ", names);
        }

        /**
         * @param field An accessor method reference that defines the field of the object to modify,
         *              e.g. 'Person::getFirstName'. The field name is derived from the accessor name.
         * @param be The value for the field
         * @param <V> The type of the value
         */
        public <V> void with(final FieldAccessor<T, V> field, final V be) {
            with(resolveFieldName(deriveFieldName(accessorMethodName(field))), be);
        }

        private static String accessorMethodName(final FieldAccessor<?, ?> accessor) {
            try {
                final Method writeReplace = accessor.getClass().getDeclaredMethod("writeReplace");
                writeReplace.setAccessible(true);
                final SerializedLambda lambda = (SerializedLambda) writeReplace.invoke(accessor);
                return lambda.getImplMethodName();
            } catch (final Exception e) {
                throw new IllegalArgumentException("Could not resolve the accessor method reference. Use the enum- or String-based with(...) variant instead.", e);
            }
        }

        private static String deriveFieldName(final String methodName) {
            String name = methodName;
            if (name.startsWith("get") && name.length() > 3) {
                name = name.substring(3);
            } else if (name.startsWith("is") && name.length() > 2) {
                name = name.substring(2);
            }
            return Introspector.decapitalize(name);
        }

        private String resolveFieldName(final String derived) {
            final List<String> names;
            if (recordType != null) {
                names = Arrays.stream(recordType.getRecordComponents()).map(RecordComponent::getName).collect(Collectors.toList());
            } else {
                names = Arrays.stream(availableFieldNames(obj.getClass()).split(", ")).collect(Collectors.toList());
            }
            if (names.contains(derived)) {
                return derived;
            }
            final List<String> caseInsensitive = names.stream().filter(n -> n.equalsIgnoreCase(derived)).collect(Collectors.toList());
            if (caseInsensitive.size() == 1) {
                return caseInsensitive.get(0);
            }
            if (caseInsensitive.size() > 1) {
                throw new IllegalArgumentException("The accessor-derived name '" + derived + "' is ambiguous. Matching fields: " + String.join(", ", caseInsensitive));
            }
            throw new IllegalArgumentException("The field '" + derived + "' is missing. Available fields: " + String.join(", ", names));
        }

        /**
         * @see #with(Enum, Object)
         */
        public <V> void but(final Enum<?> field, final V be) {
            with(field, be);
        }

        /**
         * @see #with(FieldAccessor, Object)
         */
        public <V> void but(final FieldAccessor<T, V> field, final V be) {
            with(field, be);
        }


        /**
         * @see #with(String, Object)
         */
        public <V> void but(final String field, final V be) {
            with(field, be);
        }

        /**
         * @param method Method reference
         * @param with The value to be set
         * @param <V> The type of the value
         */
        public <V> void apply(final LenientBiConsumer<T, V> method, final V with) {
            if (recordType != null) {
                throw new IllegalArgumentException("apply is not supported for records, since records have no mutable state after construction.");
            }
            try {
                method.accept(obj, with);
            } catch (final Exception e) {
                throw new ObjectModificationException("Error during apply.", e);
            }
        }

        /**
         * Runs an arbitrary action on the built object, e.g. a complex setter chain.
         *
         * @param action The action to run on the object
         * @param <T> The type of the object
         */
        public void apply(final LenientConsumer<T> action) {
            if (recordType != null) {
                throw new IllegalArgumentException("apply is not supported for records, since records have no mutable state after construction.");
            }
            try {
                action.accept(obj);
            } catch (final Exception e) {
                throw new ObjectModificationException("Error during apply.", e);
            }
        }

        /**
         * @return The object itself
         */
        public T apply() {
            return obj;

        }
    }
}
