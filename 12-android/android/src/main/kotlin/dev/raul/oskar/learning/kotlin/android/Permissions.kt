package dev.raul.oskar.learning.kotlin.android

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Permisos: en Java de servidor no existen. En Android, los "normales" (INTERNET) se conceden al instalar; los
 * "peligrosos" (notificaciones desde Android 13, ubicación, cámara) se declaran en el manifiesto **y** se piden en
 * runtime, y el usuario puede negarlos o revocarlos cuando quiera.
 */
object Permissions {
    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun canUseNetwork(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.INTERNET) == PackageManager.PERMISSION_GRANTED
}
