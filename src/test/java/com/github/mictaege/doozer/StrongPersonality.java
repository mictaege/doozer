package com.github.mictaege.doozer;

import java.util.Objects;
import java.util.UUID;

/** */
public final class StrongPersonality {

    public enum Fields {
        id, firstName, lastName, age
    }

    private final String id;
    private final String firstName;
    private final String lastName;
    private int age;

    public StrongPersonality(final String firstName, final String lastName) {
        super();
        Objects.requireNonNull(firstName, "firstName must not be null or empty");
        Objects.requireNonNull(lastName, "lastName must not be null or empty");
        this.id = UUID.randomUUID().toString();
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(final int age) {
        if (age < 0 || age > 140) throw new IllegalArgumentException("age must be between 0 and 140");
        this.age = age;
    }
}
