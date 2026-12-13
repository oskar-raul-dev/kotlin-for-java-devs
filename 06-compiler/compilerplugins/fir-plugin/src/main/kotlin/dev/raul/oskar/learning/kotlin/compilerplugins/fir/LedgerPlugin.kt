// CompilerPluginRegistrar y su ExtensionStorage piden opt-in explícito: "no hay garantías de estabilidad".
@file:OptIn(ExperimentalCompilerApi::class)

package dev.raul.oskar.learning.kotlin.compilerplugins.fir

import org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import org.jetbrains.kotlin.config.CompilerConfiguration
import org.jetbrains.kotlin.fir.FirSession
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.DeclarationCheckers
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirRegularClassChecker
import org.jetbrains.kotlin.fir.analysis.extensions.FirAdditionalCheckersExtension
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrar
import org.jetbrains.kotlin.fir.extensions.FirExtensionRegistrarAdapter

/**
 * Las tres capas de registro de un plugin de K2:
 *  1. `LedgerPluginRegistrar` (CompilerPluginRegistrar): el punto de entrada que el compilador encuentra por
 *     ServiceLoader (`META-INF/services`) o que una prueba pasa a mano. Declara que soporta K2.
 *  2. `LedgerFirRegistrar` (FirExtensionRegistrar): qué extensiones de FIR agrega y qué diagnósticos.
 *  3. `LedgerCheckers` (FirAdditionalCheckersExtension): los checkers, por tipo de declaración.
 * Todo es API interna de kotlinc 2.4.21 (sin garantía de compatibilidad): por eso el build fija la versión exacta.
 */
class LedgerPluginRegistrar : CompilerPluginRegistrar() {
    override val pluginId: String = "dev.raul.oskar.learning.kotlin.ledger"
    override val supportsK2: Boolean = true

    override fun ExtensionStorage.registerExtensions(configuration: CompilerConfiguration) {
        FirExtensionRegistrarAdapter.registerExtension(LedgerFirRegistrar())
    }
}

class LedgerFirRegistrar : FirExtensionRegistrar() {
    override fun ExtensionRegistrarContext.configurePlugin() {
        +::LedgerCheckers
        registerDiagnosticContainers(LedgerDiagnostics)
    }
}

class LedgerCheckers(session: FirSession) : FirAdditionalCheckersExtension(session) {
    override val declarationCheckers: DeclarationCheckers = object : DeclarationCheckers() {
        override val regularClassCheckers: Set<FirRegularClassChecker> = setOf(DataClassEntityChecker)
    }
}
