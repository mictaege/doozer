package com.github.mictaege.doozer;

import com.github.mictaege.lenientfun.LenientBiConsumer;

/**
 * A deferred modification of an object, produced by the static modifier factories
 * ({@link Doozer#with(Enum, Object)}, {@link Doozer#but(Enum, Object)}, {@link Doozer#apply(LenientBiConsumer, Object)})
 * and applied later by {@code makeA(Class<T>, ObjModifier<T>...)}.
 *
 * @param <T> The type of the object to modify
 */
public final class ObjModifier<T> {

    private final String field;
    private final FieldAccessor<T, ?> accessor;
    private final Object value;
    private final LenientBiConsumer<T, ?> method;

    private ObjModifier(final String field, final FieldAccessor<T, ?> accessor, final Object value, final LenientBiConsumer<T, ?> method) {
        this.field = field;
        this.accessor = accessor;
        this.value = value;
        this.method = method;
    }

    static <T, V> ObjModifier<T> withField(final Enum<?> field, final V be) {
        return new ObjModifier<>(field.name(), null, be, null);
    }

    static <T, V> ObjModifier<T> withField(final String field, final V be) {
        return new ObjModifier<>(field, null, be, null);
    }

    static <T, V> ObjModifier<T> withAccessor(final FieldAccessor<T, V> accessor, final V be) {
        return new ObjModifier<>(null, accessor, be, null);
    }

    static <T, V> ObjModifier<T> applyMethod(final LenientBiConsumer<T, V> method, final V with) {
        return new ObjModifier<>(null, null, with, method);
    }

    @SuppressWarnings("unchecked")
    void applyTo(final Doozer.With<T> with) {
        if (method != null) {
            with.apply((LenientBiConsumer<T, Object>) method, value);
        } else if (accessor != null) {
            with.with((FieldAccessor<T, Object>) accessor, value);
        } else {
            with.with(field, value);
        }
    }
}
