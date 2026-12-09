package com.github.mictaege.doozer;

/** */
public record PersonRecord(String name, AddressRecord address) {

    public enum Fields {
        name, address
    }

}
