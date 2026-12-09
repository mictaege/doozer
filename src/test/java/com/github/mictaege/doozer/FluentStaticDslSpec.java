package com.github.mictaege.doozer;

import static com.github.mictaege.doozer.Address.Fields.country;
import static com.github.mictaege.doozer.Address.Fields.street;
import static com.github.mictaege.doozer.Address.Fields.town;
import static com.github.mictaege.doozer.Address.Fields.zip;
import static com.github.mictaege.doozer.Doozer.apply;
import static com.github.mictaege.doozer.Doozer.makeA;
import static com.github.mictaege.doozer.Doozer.with;
import static com.github.mictaege.doozer.Person.Fields.address;
import static com.github.mictaege.doozer.Person.Fields.age;
import static com.github.mictaege.doozer.Person.Fields.firstName;
import static com.github.mictaege.doozer.Person.Fields.lastName;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

import org.junit.jupiter.api.Test;

/** Tests for the static-import fluent DSL form of makeA. */
public class FluentStaticDslSpec {

    @Test
    public void shouldBuildSimpleObjectViaDslFromClass() {
        final Person person = makeA(Person.class,
                with(firstName, "Sarah"),
                with(lastName, "Klein"));

        assertThat(person.getFirstName(), is("Sarah"));
        assertThat(person.getLastName(), is("Klein"));
    }

    @Test
    public void shouldBuildSimpleObjectViaFromSupplier() {
        final Person person = makeA(Person::new,
                with(firstName, "Sarah"),
                with(lastName, "Klein"));

        assertThat(person.getFirstName(), is("Sarah"));
        assertThat(person.getLastName(), is("Klein"));
    }

    @Test
    public void shouldBuildNestedObjectTreeViaDsl() {
        final Person person = makeA(Person.class,
                with(firstName, "Sarah"),
                with(address, makeA(Address.class,
                        with(street, "Mainstreet 8"),
                        with(zip, "49432"),
                        with(town, "Frankfurt"),
                        with(country, "DE"))));

        assertThat(person.getFirstName(), is("Sarah"));
        assertThat(person.getAddress().getStreet(), is("Mainstreet 8"));
        assertThat(person.getAddress().getZip(), is("49432"));
        assertThat(person.getAddress().getTown(), is("Frankfurt"));
        assertThat(person.getAddress().getCountry(), is("DE"));
    }

    @Test
    public void shouldBuildViaStringFieldDsl() {
        final Person person = makeA(Person.class,
                with("firstName", "Anna"));

        assertThat(person.getFirstName(), is("Anna"));
    }

    @Test
    public void shouldBuildViaTypedFieldReferenceDsl() {
        final Person person = makeA(Person.class,
                with(Person::getFirstName, "Anna"));

        assertThat(person.getFirstName(), is("Anna"));
    }

    @Test
    public void shouldApplyMethodViaDsl() {
        final Person person = makeA(Person.class,
                apply(Person::setFirstName, "Sarah"),
                with(age, 47));

        assertThat(person.getFirstName(), is("Sarah"));
        assertThat(person.getAge(), is(47));
    }

    @Test
    public void shouldApplyComplexActionViaDsl() {
        final Person person = makeA(Person.class,
                with(firstName, "Sarah"),
                apply(p -> p.getAddress().setStreet("Mainstreet 8")));

        assertThat(person.getFirstName(), is("Sarah"));
        assertThat(person.getAddress().getStreet(), is("Mainstreet 8"));
    }

    @Test
    public void shouldBuildWithNoModifiers() {
        final Person person = makeA(Person.class);

        assertThat(person.getAddress(), is(notNullValue()));
    }

    @Test
    public void shouldBuildRecordViaDsl() {
        final AddressRecord rec = makeA(AddressRecord.class,
                with(AddressRecord.Fields.street, "Mainstreet 8"),
                with(AddressRecord.Fields.zip, "60311"),
                with(AddressRecord.Fields.town, "Frankfurt"),
                with(AddressRecord.Fields.country, "DE"));

        assertThat(rec.street(), is("Mainstreet 8"));
        assertThat(rec.zip(), is("60311"));
        assertThat(rec.town(), is("Frankfurt"));
        assertThat(rec.country(), is("DE"));
    }

}
