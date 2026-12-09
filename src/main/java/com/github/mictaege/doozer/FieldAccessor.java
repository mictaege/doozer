package com.github.mictaege.doozer;

import java.io.Serializable;

/**
 * A compile-time-safe reference to an object's accessor method (e.g. {@code Person::getFirstName}),
 * used to address a field in {@code with}/{@code but}. Serializable so the referenced method name
 * can be resolved at runtime.
 *
 * @param <T> The type of the object
 * @param <V> The type of the accessed value
 */
@FunctionalInterface
public interface FieldAccessor<T, V> extends Serializable {

    V access(T obj);

}
