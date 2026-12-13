package dev.raul.oskar.learning.kotlin.compilerplugins.fir

import org.jetbrains.kotlin.diagnostics.DiagnosticReporter
import org.jetbrains.kotlin.diagnostics.reportOn
import org.jetbrains.kotlin.fir.analysis.checkers.MppCheckerKind
import org.jetbrains.kotlin.fir.analysis.checkers.context.CheckerContext
import org.jetbrains.kotlin.fir.analysis.checkers.declaration.FirRegularClassChecker
import org.jetbrains.kotlin.fir.declarations.FirRegularClass
import org.jetbrains.kotlin.fir.declarations.hasAnnotation
import org.jetbrains.kotlin.fir.declarations.utils.isData
import org.jetbrains.kotlin.name.ClassId

/**
 * Un checker de FIR: el frontend K2 lo llama con cada clase ya resuelta (tipos y anotaciones conocidos), y él solo
 * mira y reporta. No cambia el código: para eso están las extensiones de generación (FIR) y de IR (backend).
 *
 * Se identifica la anotación por su `ClassId` (paquete + nombre), no por su texto: `@Entity`, `@jakarta.persistence.Entity`
 * o un alias de import resuelven al mismo símbolo.
 */
object DataClassEntityChecker : FirRegularClassChecker(MppCheckerKind.Common) {

    val ENTITY: ClassId = ClassId.fromString("jakarta/persistence/Entity")

    context(context: CheckerContext, reporter: DiagnosticReporter)
    override fun check(declaration: FirRegularClass) {
        if (declaration.isData && declaration.hasAnnotation(ENTITY, context.session)) {
            reporter.reportOn(declaration.source, LedgerDiagnostics.JPA_ENTITY_AS_DATA_CLASS)
        }
    }
}
