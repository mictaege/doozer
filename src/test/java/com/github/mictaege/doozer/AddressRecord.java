package com.github.mictaege.doozer;

/** */
public record AddressRecord(String street, String zip, String town, String country) {

    public enum Fields {
        street, zip, town, country
    }

}
