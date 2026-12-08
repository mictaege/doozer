package com.github.mictaege.doozer;

import org.junit.jupiter.api.Test;

import static com.github.mictaege.doozer.Doozer.makeA;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** */
public class TypedFieldReferencesSpec {

    /** Fixture whose field casing differs from the accessor-derived name. */
    public static class Contact {
        private String eMail;

        public String getEmail() {
            return eMail;
        }
    }

    /** Fixture with two fields matching the derived name 'email' only case-insensitively. */
    public static class AmbiguousContact {
        private String Email;
        private String eMail;

        public String getEmail() {
            return Email;
        }
    }

    @Test
    public void shouldSetFieldViaAccessorReference() {
        final Person person = makeA(Person::new,
                p -> p.with(Person::getFirstName, "Sarah"),
                p -> p.but(Person::getLastName, "Klein"));

        assertThat(person.getFirstName(), is("Sarah"));
        assertThat(person.getLastName(), is("Klein"));
    }

    @Test
    public void shouldMatchFieldCaseInsensitively() {
        final Contact contact = makeA(Contact::new,
                c -> c.with(Contact::getEmail, "s@example.org"));

        assertThat(contact.getEmail(), is("s@example.org"));
    }

    @Test
    public void shouldRejectAmbiguousCaseInsensitiveMatch() {
        final DoozerException.ObjectModificationException e = assertThrows(DoozerException.ObjectModificationException.class,
                () -> makeA(AmbiguousContact::new,
                        c -> c.with(AmbiguousContact::getEmail, "s@example.org")));

        assertTrue(e.getCause().getMessage().contains("ambiguous"));
    }

    @Test
    public void shouldListAvailableFieldsOnUnknownAccessorName() {
        final DoozerException.ObjectModificationException e = assertThrows(DoozerException.ObjectModificationException.class,
                () -> makeA(Contact::new,
                        c -> c.with(Contact::getEmail, "s@example.org"),
                        c -> c.with((FieldAccessor<Contact, String>) con -> con.toString(), "x")));

        assertTrue(e.getCause().getMessage().contains("eMail"));
    }

    @Test
    public void shouldSetRecordComponentViaAccessorReference() {
        final AddressRecord address = makeA(AddressRecord.class,
                a -> a.with(AddressRecord::street, "Mainstreet 8"),
                a -> a.with(AddressRecord::zip, "60311"),
                a -> a.with(AddressRecord::town, "Frankfurt"),
                a -> a.with(AddressRecord::country, "DE"));

        assertThat(address.street(), is("Mainstreet 8"));
        assertThat(address.zip(), is("60311"));
    }

}
