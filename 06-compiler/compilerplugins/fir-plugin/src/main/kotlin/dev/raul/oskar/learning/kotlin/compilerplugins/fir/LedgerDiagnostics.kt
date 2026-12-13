package dev.raul.oskar.learning.kotlin.compilerplugins.fir

import org.jetbrains.kotlin.com.intellij.psi.PsiElement
import org.jetbrains.kotlin.diagnostics.KtDiagnosticFactoryToRendererMap
import org.jetbrains.kotlin.diagnostics.KtDiagnosticsContainer
import org.jetbrains.kotlin.diagnostics.SourceElementPositioningStrategies
import org.jetbrains.kotlin.diagnostics.rendering.BaseDiagnosticRendererFactory
import org.jetbrains.kotlin.diagnostics.warning0

/**
 * Los diagnósticos propios del plugin. En K2 cada diagnóstico es una *factory* declarada dentro de un
 * `KtDiagnosticsContainer` (con su severidad y dónde se subraya) y un *renderer* con el texto que ve el usuario.
 * El nombre de la propiedad (`JPA_ENTITY_AS_DATA_CLASS`) es el nombre del diagnóstico: aparece en los mensajes y es
 * lo que se pone en `@Suppress("JPA_ENTITY_AS_DATA_CLASS")`.
 */
object LedgerDiagnostics : KtDiagnosticsContainer() {

    /** Aviso subrayado sobre el modificador `data` (como hace el propio compilador con sus diagnósticos de `data`). */
    val JPA_ENTITY_AS_DATA_CLASS by warning0<PsiElement>(SourceElementPositioningStrategies.DATA_MODIFIER)

    override fun getRendererFactory(): BaseDiagnosticRendererFactory = Renderers

    private object Renderers : BaseDiagnosticRendererFactory() {
        override val MAP by KtDiagnosticFactoryToRendererMap("Ledger") { map ->
            map.put(
                JPA_ENTITY_AS_DATA_CLASS,
                "Una entidad JPA no debería ser 'data class': equals/hashCode por todas las columnas rompen los Set y " +
                    "el dirty checking, y toString recorre relaciones perezosas.",
            )
        }
    }
}
