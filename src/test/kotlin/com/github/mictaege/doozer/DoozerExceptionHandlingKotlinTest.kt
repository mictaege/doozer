package com.github.mictaege.doozer

import com.github.mictaege.doozer.Doozer.makeA
import com.github.mictaege.doozer.DoozerException.ObjectCreationException
import com.github.mictaege.doozer.DoozerException.ObjectModificationException
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Kotlin mirror of [DoozerExceptionHandlingTest]. */
class DoozerExceptionHandlingKotlinTest {

    @Test
    fun shouldHandleExceptionsDuringObjectCreation() {
        assertThrows(ObjectCreationException::class.java) {
            makeA(::FaultyPerson)
        }
    }

    @Test
    fun shouldHandleExceptionsDuringObjectModification() {
        assertThrows(ObjectModificationException::class.java) {
            makeA({ FaultyPerson("Sarah", "Klein") }, { p: Doozer.With<FaultyPerson> ->
                p.apply(FaultyPerson::setNickName, "Sa")
            })
        }
    }

    @Test
    fun shouldHandleExceptionsIfFieldIsMissing() {
        val ex = assertThrows(ObjectModificationException::class.java) {
            makeA({ FaultyPerson("Sarah", "Klein") }, { p: Doozer.With<FaultyPerson> ->
                p.with(FaultyPerson.Fields.nickName, "Sa")
            })
        }
        val msg = ex.cause?.message ?: ex.message
        assertTrue(msg!!.contains("nickName"), "message should name the missing field")
        assertTrue(msg.contains("firstName") && msg.contains("lastName"), "message should list available fields")
    }
}
