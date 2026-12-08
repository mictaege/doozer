package com.github.mictaege.doozer;

import org.junit.jupiter.api.Test;

import static com.github.mictaege.doozer.AddressRecord.Fields.*;
import static com.github.mictaege.doozer.Doozer.makeA;
import static com.github.mictaege.doozer.PersonRecord.Fields.address;
import static com.github.mictaege.doozer.PersonRecord.Fields.name;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** */
public class RecordAwareMakeASpec {

    @Test
    public void shouldMakeARecordViaClassOverload() {
        final AddressRecord address = makeA(AddressRecord.class,
                a -> a.with(street, "Mainstreet 8"),
                a -> a.with(zip, "60311"),
                a -> a.with(town, "Frankfurt"),
                a -> a.with(country, "DE"));

        assertThat(address.street(), is("Mainstreet 8"));
        assertThat(address.zip(), is("60311"));
        assertThat(address.town(), is("Frankfurt"));
        assertThat(address.country(), is("DE"));
    }

    @Test
    public void shouldMakeANormalClassViaClassOverload() {
        final Person person = makeA(Person.class,
                p -> p.with(Person.Fields.firstName, "Sarah"));

        assertThat(person.getFirstName(), is("Sarah"));
    }

    @Test
    public void shouldFailFastOnMissingRecordComponents() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> makeA(AddressRecord.class,
                        a -> a.with(street, "Mainstreet 8"),
                        a -> a.with(town, "Frankfurt")));

        assertTrue(e.getMessage().contains("zip"));
        assertTrue(e.getMessage().contains("country"));
    }

    @Test
    public void shouldListRecordComponentNamesOnUnknownWith() {
        final DoozerException.ObjectModificationException e = assertThrows(DoozerException.ObjectModificationException.class,
                () -> makeA(AddressRecord.class,
                        a -> a.with("streat", "Mainstreet 8")));

        final String message = e.getCause().getMessage();
        assertTrue(message.contains("street"));
        assertTrue(message.contains("zip"));
        assertTrue(message.contains("town"));
        assertTrue(message.contains("country"));
    }

    @Test
    public void shouldRejectApplyOnRecords() {
        final DoozerException.ObjectModificationException e = assertThrows(DoozerException.ObjectModificationException.class,
                () -> makeA(AddressRecord.class,
                        a -> a.with(street, "Mainstreet 8"),
                        a -> a.with(zip, "60311"),
                        a -> a.with(town, "Frankfurt"),
                        a -> a.with(country, "DE"),
                        a -> a.apply((addr, v) -> {}, "x")));

        assertTrue(e.getCause().getMessage().contains("not supported for records"));
    }

    @Test
    public void shouldFailWithClearMessageOnSupplierBasedMakeAOfRecord() {
        final DoozerException.ObjectModificationException e = assertThrows(DoozerException.ObjectModificationException.class,
                () -> makeA(() -> new AddressRecord(null, null, null, null),
                        a -> a.with(street, "Mainstreet 8")));

        assertTrue(e.getCause().getMessage().contains("makeA(AddressRecord.class"));
    }

    @Test
    public void shouldMakeNestedRecords() {
        final PersonRecord person = makeA(PersonRecord.class,
                p -> p.with(name, "Sarah"),
                p -> p.with(address, makeA(AddressRecord.class,
                        a -> a.with(street, "Mainstreet 8"),
                        a -> a.with(zip, "60311"),
                        a -> a.with(town, "Frankfurt"),
                        a -> a.with(country, "DE"))));

        assertThat(person.name(), is("Sarah"));
        assertThat(person.address().street(), is("Mainstreet 8"));
        assertThat(person.address().town(), is("Frankfurt"));
    }

}
