package dev.raul.oskar.learning.kotlin.android

import android.content.Context

/**
 * La fuga clásica: un singleton que guarda el `Context` que le pasaron. Si es una `Activity`, queda retenida después de
 * destruida (con toda su vista) mientras viva el proceso. En Java es lo mismo, pero en Android el sistema destruye
 * pantallas todo el tiempo (cada rotación), así que la fuga crece sola.
 */
object LeakyHolder {
    var context: Context? = null
        private set

    fun remember(context: Context) {
        this.context = context
    }
}

/** La versión segura: guarda siempre el `applicationContext`, que vive lo que el proceso. */
object SafeHolder {
    var context: Context? = null
        private set

    fun remember(context: Context) {
        this.context = context.applicationContext
    }
}
