package com.github.mictaege.doozer

import com.github.mictaege.doozer.Doozer.apply
import com.github.mictaege.doozer.Doozer.makeA
import com.github.mictaege.doozer.Doozer.with
import com.github.mictaege.doozer.Person.Fields.address
import com.github.mictaege.doozer.Person.Fields.age
import com.github.mictaege.doozer.Person.Fields.firstName
import com.github.mictaege.doozer.Person.Fields.lastName
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.CoreMatchers.notNullValue
import org.hamcrest.MatcherAssert.assertThat
import org.junit.jupiter.api.Test

/** Kotlin mirror of [FluentStaticDslSpec]. */
class FluentStaticDslKotlinSpec {

    @Test
    fun shouldBuildSimpleObjectViaDslFromClass() {
        val person = makeA(Person::class.java,
            with(firstName, "Sarah"),
            with(lastName, "Klein"))

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.lastName, `is`("Klein"))
    }

    @Test
    fun shouldBuildSimpleObjectViaFromSupplier() {
        val person = makeA(::Person,
            with(firstName, "Sarah"),
            with(lastName, "Klein"))

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.lastName, `is`("Klein"))
    }

    @Test
    fun shouldBuildNestedObjectTreeViaDsl() {
        val person = makeA(Person::class.java,
            with(firstName, "Sarah"),
            with(address, makeA(Address::class.java,
                with(Address.Fields.street, "Mainstreet 8"),
                with(Address.Fields.zip, "49432"),
                with(Address.Fields.town, "Frankfurt"),
                with(Address.Fields.country, "DE"))))

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.address.street, `is`("Mainstreet 8"))
        assertThat(person.address.zip, `is`("49432"))
        assertThat(person.address.town, `is`("Frankfurt"))
        assertThat(person.address.country, `is`("DE"))
    }

    @Test
    fun shouldBuildViaStringFieldDsl() {
        val person = makeA(Person::class.java,
            with("firstName", "Anna"))

        assertThat(person.firstName, `is`("Anna"))
    }

    @Test
    fun shouldBuildViaTypedFieldReferenceDsl() {
        val person = makeA(Person::class.java,
            with(Person::getFirstName, "Anna"))

        assertThat(person.firstName, `is`("Anna"))
    }

    @Test
    fun shouldBuildViaKotlinPropertyReferenceDsl() {
        val person = makeA(::KPerson,
            with(KPerson::firstName, "Sarah"),
            with(KPerson::isActive, true))

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.isActive, `is`(true))
    }

    @Test
    fun shouldApplyMethodViaDsl() {
        val person = makeA(Person::class.java,
            apply(Person::setFirstName, "Sarah"),
            with(age, 47))

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.age, `is`(47))
    }

    @Test
    fun shouldApplyComplexActionViaDsl() {
        val person = makeA(Person::class.java,
            with(firstName, "Sarah"),
            apply { p: Person -> p.address.street = "Mainstreet 8" })

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.address.street, `is`("Mainstreet 8"))
    }

    @Test
    fun shouldBuildWithNoModifiers() {
        val person = makeA(Person::class.java)

        assertThat(person.address, `is`(notNullValue()))
    }

    @Test
    fun shouldBuildRecordViaDsl() {
        val rec = makeA(AddressRecord::class.java,
            with(AddressRecord.Fields.street, "Mainstreet 8"),
            with(AddressRecord.Fields.zip, "60311"),
            with(AddressRecord.Fields.town, "Frankfurt"),
            with(AddressRecord.Fields.country, "DE"))

        assertThat(rec.street(), `is`("Mainstreet 8"))
        assertThat(rec.zip(), `is`("60311"))
        assertThat(rec.town(), `is`("Frankfurt"))
        assertThat(rec.country(), `is`("DE"))
    }
}
