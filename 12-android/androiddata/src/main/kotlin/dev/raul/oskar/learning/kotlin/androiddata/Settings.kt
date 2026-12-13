package dev.raul.oskar.learning.kotlin.androiddata

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

/**
 * Preferencias de la app con DataStore (el reemplazo de `SharedPreferences`): asíncrono, con `Flow`, sin lecturas de
 * disco en el hilo principal y con escrituras transaccionales (`edit`). **Una instancia por archivo**: dos `DataStore`
 * activos sobre el mismo archivo lanzan (ver `DataStoreTest`); en una app se crea una sola, como singleton.
 */
class Settings(private val store: DataStore<Preferences>) {

    val selectedAccount: Flow<String?> = store.data.map { it[SELECTED_ACCOUNT] }

    suspend fun selectAccount(id: String) {
        store.edit { it[SELECTED_ACCOUNT] = id }
    }

    companion object {
        private val SELECTED_ACCOUNT = stringPreferencesKey("selected_account")

        fun create(file: File, scope: CoroutineScope): Settings =
            Settings(PreferenceDataStoreFactory.create(scope = scope, produceFile = { file }))
    }
}
