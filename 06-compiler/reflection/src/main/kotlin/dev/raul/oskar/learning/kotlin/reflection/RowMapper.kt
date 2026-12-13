package dev.raul.oskar.learning.kotlin.reflection

import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.full.isSuperclassOf
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.jvmErasure

/**
 * Un mapper genérico de filas (`Map<String, Any?>`) a cualquier clase con constructor primario, por reflexión de Kotlin
 * (necesita `kotlin-reflect`). Reglas, por parámetro del constructor:
 *  - la columna está → se usa su valor (y se comprueba el tipo);
 *  - falta y el parámetro tiene valor por defecto → no se pasa, y `callBy` usa el del constructor;
 *  - falta y el parámetro es nullable → `null`;
 *  - falta y no hay ninguna de las dos → `IllegalArgumentException` con el nombre de la columna.
 *
 * Arma la metadata **una vez** en el constructor (`constructor`, `parameters`): es lo caro. [mapRow] la arma en cada
 * llamada, para medir la diferencia.
 */
class RowMapper<T : Any>(val type: KClass<T>) {

    val constructor: KFunction<T> = requireNotNull(type.primaryConstructor) { "${type.simpleName} no tiene constructor primario" }
    val parameters: List<KParameter> = constructor.parameters

    fun map(row: Map<String, Any?>): T = callConstructor(constructor, parameters, row, type)
}

/** `T::class` solo existe con `reified`: sin él, el tipo se borra al compilar y no hay `KClass` que pasar. */
inline fun <reified T : Any> rowMapper(): RowMapper<T> = RowMapper(T::class)

/** Sin caché: busca constructor y parámetros en cada fila. */
fun <T : Any> mapRow(type: KClass<T>, row: Map<String, Any?>): T {
    val constructor = requireNotNull(type.primaryConstructor) { "${type.simpleName} no tiene constructor primario" }
    return callConstructor(constructor, constructor.parameters, row, type)
}

private fun <T : Any> callConstructor(constructor: KFunction<T>, parameters: List<KParameter>, row: Map<String, Any?>, type: KClass<T>): T {
    val args = HashMap<KParameter, Any?>(parameters.size * 2)
    for (p in parameters) {
        val name = p.name!!
        when {
            name in row -> args[p] = checkType(type, p, row[name])
            p.isOptional -> Unit                                   // callBy usará el valor por defecto
            p.type.isMarkedNullable -> args[p] = null
            else -> throw IllegalArgumentException("${type.simpleName}: falta la columna '$name'")
        }
    }
    return constructor.callBy(args)
}

private fun checkType(type: KClass<*>, p: KParameter, value: Any?): Any? {
    if (value == null) {
        require(p.type.isMarkedNullable) { "${type.simpleName}: la columna '${p.name}' es null y el parámetro no es nullable" }
        return null
    }
    val expected = p.type.jvmErasure
    require(expected.isSuperclassOf(value::class)) {
        "${type.simpleName}: la columna '${p.name}' debía ser ${expected.simpleName} y llegó ${value::class.simpleName}"
    }
    return value
}
