package dev.raul.oskar.learning.kotlin.mockk

import dev.raul.oskar.learning.kotlin.cases.Money
import java.math.BigDecimal

// Una función de extensión de nivel superior. En el bytecode es un método estático de la clase `FeesKt` (el nombre
// del archivo + Kt): `mockkStatic` la encuentra por ese nombre, así que renombrar el archivo rompe la prueba sin
// ningún error de compilación (trampa de la lección).

/** El monto con la comisión del Banco sumada, en puntos básicos (25 = 0.25 %), HALF_EVEN. */
fun Money.withFee(basisPoints: Int = 25): Money = Money.of(amount + amount * BigDecimal(basisPoints).movePointLeft(4), currency)

/** El nombre de la clase que genera este archivo, tal como lo pide `mockkStatic`. */
const val FEES_FILE_CLASS = "dev.raul.oskar.learning.kotlin.mockk.FeesKt"
