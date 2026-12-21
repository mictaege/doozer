package com.github.mictaege.doozer

import com.github.mictaege.doozer.Doozer.but
import com.github.mictaege.doozer.Doozer.makeA
import com.github.mictaege.doozer.Doozer.with
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.MatcherAssert.assertThat
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Kotlin mirror of [TypedFieldReferencesSpec]. */
class TypedFieldReferencesKotlinSpec {

    @Test
    fun shouldSetFieldViaKotlinPropertyReference() {
        val person = makeA(::KPerson, { p: Doozer.With<KPerson> ->
            p.with(KPerson::firstName, "Sarah")
            p.but(KPerson::lastName, "Klein")
        })

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.lastName, `is`("Klein"))
    }

    @Test
    fun shouldSetFieldViaJavaAccessorReferenceFromKotlin() {
        val person = makeA(::Person, { p: Doozer.With<Person> -> p.with(Person::getFirstName, "Sarah") })

        assertThat(person.firstName, `is`("Sarah"))
    }

    @Test
    fun shouldSetIsPrefixedBooleanPropertyToItsBackingField() {
        val person = makeA(::KPerson, { p: Doozer.With<KPerson> -> p.with(KPerson::isActive, true) })

        assertThat(person.isActive, `is`(true))
    }

    @Test
    fun shouldMatchFieldCaseInsensitively() {
        val contact = makeA({ TypedFieldReferencesSpec.Contact() }, { c: Doozer.With<TypedFieldReferencesSpec.Contact> ->
            c.with(TypedFieldReferencesSpec.Contact::getEmail, "s@example.org")
        })

        assertThat(contact.email, `is`("s@example.org"))
    }

    @Test
    fun shouldRejectAmbiguousCaseInsensitiveMatch() {
        val e = assertThrows(DoozerException.ObjectModificationException::class.java) {
            makeA({ TypedFieldReferencesSpec.AmbiguousContact() }, { c: Doozer.With<TypedFieldReferencesSpec.AmbiguousContact> ->
                c.with(TypedFieldReferencesSpec.AmbiguousContact::getEmail, "s@example.org")
            })
        }

        assertTrue(e.cause!!.message!!.contains("ambiguous"))
    }

    @Test
    fun shouldRejectPlainLambdaAndListAvailableFields() {
        val e = assertThrows(DoozerException.ObjectModificationException::class.java) {
            makeA(::KContact, { c: Doozer.With<KContact> ->
                c.with(FieldAccessor<KContact, String> { it.toString() }, "x")
            })
        }

        val message = e.cause!!.message!!
        assertTrue(message.contains("method reference"), "message should explain that a reference is required: $message")
        assertTrue(message.contains("eMail"), "message should list available fields: $message")
    }

    @Test
    fun shouldSetRecordComponentViaAccessorReferenceFromKotlin() {
        val address = makeA(AddressRecord::class.java, { a: Doozer.With<AddressRecord> ->
            a.with(AddressRecord::street, "Mainstreet 8")
            a.with(AddressRecord::zip, "60311")
            a.with(AddressRecord::town, "Frankfurt")
            a.with(AddressRecord::country, "DE")
        })

        assertThat(address.street(), `is`("Mainstreet 8"))
        assertThat(address.zip(), `is`("60311"))
    }

    @Test
    fun shouldBuildViaStaticDslWithKotlinPropertyReference() {
        val person = makeA(::KPerson, with(KPerson::firstName, "Sarah"), but(KPerson::lastName, "Klein"))

        assertThat(person.firstName, `is`("Sarah"))
        assertThat(person.lastName, `is`("Klein"))
    }
}
