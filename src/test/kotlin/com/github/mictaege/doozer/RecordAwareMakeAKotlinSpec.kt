package com.github.mictaege.doozer

import com.github.mictaege.doozer.Doozer.makeA
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.MatcherAssert.assertThat
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Kotlin mirror of [RecordAwareMakeASpec]. */
class RecordAwareMakeAKotlinSpec {

    @Test
    fun shouldMakeARecordViaClassOverload() {
        val address = makeA(AddressRecord::class.java, { a: Doozer.With<AddressRecord> ->
            a.with(AddressRecord.Fields.street, "Mainstreet 8")
            a.with(AddressRecord.Fields.zip, "60311")
            a.with(AddressRecord.Fields.town, "Frankfurt")
            a.with(AddressRecord.Fields.country, "DE")
        })

        assertThat(address.street(), `is`("Mainstreet 8"))
        assertThat(address.zip(), `is`("60311"))
        assertThat(address.town(), `is`("Frankfurt"))
        assertThat(address.country(), `is`("DE"))
    }

    @Test
    fun shouldMakeANormalKotlinClassViaClassOverload() {
        val person = makeA(KPerson::class.java, { p: Doozer.With<KPerson> -> p.with(KPerson::firstName, "Sarah") })

        assertThat(person.firstName, `is`("Sarah"))
    }

    @Test
    fun shouldFailFastOnMissingRecordComponents() {
        val e = assertThrows(IllegalArgumentException::class.java) {
            makeA(AddressRecord::class.java, { a: Doozer.With<AddressRecord> ->
                a.with(AddressRecord.Fields.street, "Mainstreet 8")
                a.with(AddressRecord.Fields.town, "Frankfurt")
            })
        }

        assertTrue(e.message!!.contains("zip"))
        assertTrue(e.message!!.contains("country"))
    }

    @Test
    fun shouldListRecordComponentNamesOnUnknownWith() {
        val e = assertThrows(DoozerException.ObjectModificationException::class.java) {
            makeA(AddressRecord::class.java, { a: Doozer.With<AddressRecord> -> a.with("streat", "Mainstreet 8") })
        }

        val message = e.cause!!.message!!
        assertTrue(message.contains("street"))
        assertTrue(message.contains("zip"))
        assertTrue(message.contains("town"))
        assertTrue(message.contains("country"))
    }

    @Test
    fun shouldRejectApplyOnRecords() {
        val e = assertThrows(DoozerException.ObjectModificationException::class.java) {
            makeA(AddressRecord::class.java, { a: Doozer.With<AddressRecord> ->
                a.with(AddressRecord.Fields.street, "Mainstreet 8")
                a.with(AddressRecord.Fields.zip, "60311")
                a.with(AddressRecord.Fields.town, "Frankfurt")
                a.with(AddressRecord.Fields.country, "DE")
                a.apply({ _: AddressRecord, _: String -> }, "x")
            })
        }

        assertTrue(e.cause!!.message!!.contains("not supported for records"))
    }

    @Test
    fun shouldFailWithClearMessageOnSupplierBasedMakeAOfRecord() {
        val e = assertThrows(DoozerException.ObjectModificationException::class.java) {
            makeA({ AddressRecord(null, null, null, null) }, { a: Doozer.With<AddressRecord> ->
                a.with(AddressRecord.Fields.street, "Mainstreet 8")
            })
        }

        assertTrue(e.cause!!.message!!.contains("makeA(AddressRecord.class"))
    }

    @Test
    fun shouldMakeNestedRecords() {
        val person = makeA(PersonRecord::class.java, { p: Doozer.With<PersonRecord> ->
            p.with(PersonRecord::name, "Sarah")
            p.with(PersonRecord.Fields.address, makeA(AddressRecord::class.java, { a: Doozer.With<AddressRecord> ->
                a.with(AddressRecord::street, "Mainstreet 8")
                a.with(AddressRecord::zip, "60311")
                a.with(AddressRecord::town, "Frankfurt")
                a.with(AddressRecord::country, "DE")
            }))
        })

        assertThat(person.name(), `is`("Sarah"))
        assertThat(person.address().street(), `is`("Mainstreet 8"))
        assertThat(person.address().town(), `is`("Frankfurt"))
    }
}
