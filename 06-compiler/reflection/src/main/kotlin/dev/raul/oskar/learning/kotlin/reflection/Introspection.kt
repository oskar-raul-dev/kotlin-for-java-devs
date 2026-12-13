package dev.raul.oskar.learning.kotlin.reflection

import kotlin.reflect.KClass
import kotlin.reflect.KType
import kotlin.reflect.full.memberProperties
import kotlin.reflect.typeOf

/**
 * Lo que sabe la reflexión de Kotlin y no la de Java: propiedades (no getters), su tipo con nulabilidad, cuáles son
 * `val`. Sale de la anotación `@Metadata` que kotlinc escribe en cada clase (lección `bytecode`).
 */
fun kotlinView(type: KClass<*>): List<String> =
    type.memberProperties.sortedBy { it.name }.map { "${it.name}: ${it.returnType}" }

/** La misma clase vista con la reflexión de Java: campos privados, getters y el campo estático `Companion`. */
fun javaView(type: Class<*>): List<String> =
    (type.declaredFields.map { "field ${it.name}" } + type.declaredMethods.filter { it.name.startsWith("get") }.map { "method ${it.name}" }).sorted()

/** El tipo genérico completo en runtime (lo que en Java pide un `TypeToken` o un `ParameterizedType`). */
inline fun <reified T> fullType(): KType = typeOf<T>()
