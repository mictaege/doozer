package com.github.mictaege.doozer

import com.github.mictaege.doozer.Doozer.makeA
import com.github.mictaege.doozer.Doozer.makeFrom
import com.github.mictaege.doozer.Person.Fields.address
import com.github.mictaege.doozer.Person.Fields.age
import com.github.mictaege.doozer.Person.Fields.firstName
import com.github.mictaege.doozer.Person.Fields.lastName
import com.github.mictaege.doozer.Person.Fields.nickName
import com.github.mictaege.doozer.Subject.Fields.id
import com.github.mictaege.doozer.Subject.Fields.notes
import com.github.mictaege.lenientfun.LenientSupplier
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.CoreMatchers.not
import org.hamcrest.CoreMatchers.nullValue
import org.hamcrest.MatcherAssert.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate

/** Kotlin mirror of [ExamplesUsingEnumSpec]. */
class ExamplesUsingEnumKotlinSpec {

    @Test
    fun shouldMakeASimplePerson() {
        val person = makeA({ Person("Sarah", "Klein") })

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.lastName, `is`("Klein"))
    }

    @Test
    fun shouldMakeAComplexPerson() {
        val person = makeA(::Person,
            { p: Doozer.With<Person> -> p.with(id, "4711") },
            { p: Doozer.With<Person> -> p.with(firstName, "Sarah") },
            { p: Doozer.With<Person> -> p.with(lastName, "Klein") },
            { p: Doozer.With<Person> -> p.with(nickName, "Sa") },
            { p: Doozer.With<Person> -> p.with(age, 47) },
            { p: Doozer.With<Person> -> p.with(address, makeA(::Address,
                { a: Doozer.With<Address> -> a.with(Address.Fields.street, "Mainstreet 8") },
                { a: Doozer.With<Address> -> a.with(Address.Fields.zip, "49432") },
                { a: Doozer.With<Address> -> a.with(Address.Fields.town, "Frankfurt") },
                { a: Doozer.With<Address> -> a.with(Address.Fields.country, "DE") })) },
            { p: Doozer.With<Person> -> p.with(notes, listOf(makeA(::Note,
                { n: Doozer.With<Note> -> n.with(Note.Fields.creationDate, LocalDate.of(2016, 12, 1)) },
                { n: Doozer.With<Note> -> n.with(Note.Fields.message, "Call her back!") }))) }
        )

        assertThat(person.id, `is`("4711"))
        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.lastName, `is`("Klein"))
        assertThat(person.nickName, `is`("Sa"))
        assertThat(person.age, `is`(47))
        assertThat(person.address.street, `is`("Mainstreet 8"))
        assertThat(person.address.zip, `is`("49432"))
        assertThat(person.address.town, `is`("Frankfurt"))
        assertThat(person.address.country, `is`("DE"))
        assertThat(person.notes.any { it.message == "Call her back!" }, `is`(true))
    }

    @Test
    fun shouldMakePersonsByModifyingATemplate() {
        val personTemplate = LenientSupplier<Person> {
            makeA(::Person,
                { p: Doozer.With<Person> -> p.with(firstName, "Michael") },
                { p: Doozer.With<Person> -> p.with(lastName, "Kelly") },
                { p: Doozer.With<Person> -> p.with(nickName, "Mike") },
                { p: Doozer.With<Person> -> p.with(age, 32) },
                { p: Doozer.With<Person> -> p.with(address, makeA(::Address,
                    { a: Doozer.With<Address> -> a.with(Address.Fields.street, "Elmstreet 6") },
                    { a: Doozer.With<Address> -> a.with(Address.Fields.zip, "23123") },
                    { a: Doozer.With<Address> -> a.with(Address.Fields.town, "New York") },
                    { a: Doozer.With<Address> -> a.with(Address.Fields.country, "US") })) })
        }

        val mike = makeFrom(personTemplate)
        assertThat(mike.firstName, `is`("Michael"))
        assertThat(mike.lastName, `is`("Kelly"))
        assertThat(mike.age, `is`(32))

        val mikesWife = makeFrom(personTemplate, { p: Doozer.With<Person> ->
            p.but(firstName, "Laura")
            p.but(age, 29)
        })
        assertThat(mikesWife.id, not(mike.id))
        assertThat(mikesWife.firstName, `is`("Laura"))
        assertThat(mikesWife.lastName, `is`("Kelly"))
        assertThat(mikesWife.age, `is`(29))

        val mikesSon = makeFrom(personTemplate, { p: Doozer.With<Person> ->
            p.but(id, "4712")
            p.but(firstName, "Peter")
            p.but(age, 5)
        })
        assertThat(mikesSon.id, not(mike.id))
        assertThat(mikesSon.firstName, `is`("Peter"))
        assertThat(mikesSon.lastName, `is`("Kelly"))
        assertThat(mikesSon.age, `is`(5))
    }

    @Test
    fun shouldMakeAPersonUsingThePublicApi() {
        val person = makeA(::Person,
            { p: Doozer.With<Person> -> p.apply(Person::setFirstName, "Willy") },
            { p: Doozer.With<Person> -> p.apply(Person::setLastName, "Wonka") },
            { p: Doozer.With<Person> -> p.apply(Person::setNickName, "Will") },
            { p: Doozer.With<Person> -> p.apply(Person::setAge, 33) },
            { p: Doozer.With<Person> -> p.apply(Person::setAddress, makeA(::Address,
                { a: Doozer.With<Address> -> a.apply().setStreet("Mainstreet 8") },
                { a: Doozer.With<Address> -> a.apply().setZip("49432") },
                { a: Doozer.With<Address> -> a.apply().setTown("Frankfurt") },
                { a: Doozer.With<Address> -> a.apply().setCountry("DE") })) },
            { p: Doozer.With<Person> -> p.apply(Person::addNote, makeA(::Note,
                { n: Doozer.With<Note> -> n.with(Note.Fields.message, "More chocolate!") })) }
        )

        assertThat(person.firstName, `is`("Willy"))
        assertThat(person.lastName, `is`("Wonka"))
        assertThat(person.nickName, `is`("Will"))
        assertThat(person.age, `is`(33))
        assertThat(person.address.street, `is`("Mainstreet 8"))
        assertThat(person.address.zip, `is`("49432"))
        assertThat(person.address.town, `is`("Frankfurt"))
        assertThat(person.address.country, `is`("DE"))
        assertThat(person.notes.any { it.message == "More chocolate!" }, `is`(true))
    }

    @Test
    fun shouldMakeAnInvalidStrongPersonality() {
        val personality = makeA({ StrongPersonality("X", "Y") },
            { p: Doozer.With<StrongPersonality> -> p.with(StrongPersonality.Fields.id, null) },
            { p: Doozer.With<StrongPersonality> -> p.with(StrongPersonality.Fields.firstName, "") },
            { p: Doozer.With<StrongPersonality> -> p.with(StrongPersonality.Fields.lastName, null) },
            { p: Doozer.With<StrongPersonality> -> p.with(StrongPersonality.Fields.age, -5) }
        )

        assertThat(personality.id, `is`(nullValue()))
        assertThat(personality.firstName, `is`(""))
        assertThat(personality.lastName, `is`(nullValue()))
        assertThat(personality.age, `is`(-5))
    }
}
