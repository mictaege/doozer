package com.github.mictaege.doozer

/** Kotlin fixture: data class with `var`/`val` properties and an `is`-prefixed boolean property. */
data class KPerson(var firstName: String = "", var lastName: String = "", val isActive: Boolean = false)

/** Kotlin fixture whose field casing differs from the plain accessor-derived name. */
class KContact(var eMail: String = "")
