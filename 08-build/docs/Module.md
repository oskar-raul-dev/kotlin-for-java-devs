# Module docs

La API del Banco y del Mercado que documenta la lección `docs` de `08-build`: montos exactos
([Money][dev.raul.oskar.learning.kotlin.docs.Money]), el puerto del ledger
([LedgerPort][dev.raul.oskar.learning.kotlin.docs.LedgerPort]) y las velas que salen de un feed de ticks
([candles][dev.raul.oskar.learning.kotlin.docs.candles]). En este archivo los enlaces van con el nombre completo: no hay
un paquete desde el cual resolver `[Money]` (con el nombre corto, Dokka avisa y `failOnWarning` corta la generación). Los ejemplos de cada función son código
que compila y corre como prueba (`src/samples/kotlin`).

# Package dev.raul.oskar.learning.kotlin.docs

Todo lo público del paquete está documentado con KDoc. Lo `internal` (como la normalización de escala) no aparece en
este sitio: Dokka documenta la API pública.
