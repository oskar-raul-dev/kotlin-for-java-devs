# NN · `<subpaquete>` — <Título del temario>

<!-- toc -->
## Índice

- [NN · `<subpaquete>` — <Título del temario>](#nn--subpaquete--título-del-temario)
  - [Qué vas a aprender](#qué-vas-a-aprender)
  - [Teoría](#teoría)
    - [1. <Concepto>](#1-concepto)
  - [Cómo correrla](#cómo-correrla)
  - [Recorrido sugerido](#recorrido-sugerido)
  - [Mapa del código](#mapa-del-código)
  - [Para profundizar](#para-profundizar)
  - [Estado](#estado)
<!-- /toc -->

**Sección:** `<sección>` · **Paquete:** `dev.raul.oskar.learning.kotlin.<subpaquete>` · **Caso:** <Banco | Mercado | Ambos>
**Enlaces:** [temario](../../Temario.md#<ancla>) · [ejercicios](../../../<sección>/src/main/kotlin/dev/raul/oskar/learning/kotlin/<subpaquete>/Exercises.md) · [código](../../../<sección>/src/main/kotlin/dev/raul/oskar/learning/kotlin/<subpaquete>/) · [pruebas](../../../<sección>/src/test/kotlin/dev/raul/oskar/learning/kotlin/<subpaquete>/)

> Enlaces revisados el AAAA-MM-DD.

[↑ Volver al índice](#índice)

## Qué vas a aprender

<2 o 3 líneas, del objetivo del temario.>

[↑ Volver al índice](#índice)

## Teoría

### 1. <Concepto>

<El concepto, el contraste con Java 21 (qué se escribía allá y por qué), el **por qué** del diseño de Kotlin, el
símbolo de la lección que lo muestra (`simbolo` en `Archivo.kt`) y la fuente.> → [Fuente oficial][ref]

<De 4 a 12 apartados. Los temas largos o difíciles (oop, io, collections, functional, corrutinas, reactivo, JPA…)
llevan más apartados, más detalle de lo que hay debajo y más comparación con Java; los cortos, menos. Lo que la teoría afirma y no está en las
fuentes, se mide antes de escribirlo.>

[↑ Volver al índice](#índice)

## Cómo correrla

```bash
./gradlew -p <sección> run -Plesson=<subpaquete>
./gradlew -p <sección> test --tests '*.<subpaquete>.*'
```

[↑ Volver al índice](#índice)

## Recorrido sugerido

1. `<Archivo>.kt`: qué mirar primero y por qué (símbolos entre comillas invertidas).
2. …
3. `<Lección>Test.kt`: cada trampa del temario con la prueba que la demuestra.
4. `Main.kt`: la demo que imprime todo junto.

[↑ Volver al índice](#índice)

## Mapa del código

| Archivo | Qué muestra | Símbolos | Lo prueba |
|---|---|---|---|
| `<Archivo>.kt` | … | `simbolo1`, `simbolo2` | `<Lección>Test` (`nombre de la prueba`) |

[↑ Volver al índice](#índice)

## Para profundizar

**Documentación oficial**

- [Título][ref] (kotlinlang.org): qué mirar ahí.

**Lecturas**

- [Título][ref2] (autor o sitio): qué aporta. Las de español se marcan *(es)*.

**Videos**

- [Título][ref3] (orador, evento y año): qué cubre. Los de español se marcan *(es)*.

[↑ Volver al índice](#índice)

## Estado

- **Hecho:** código y N pruebas; N ejercicios (N 🎯); N resueltos en `practice/`.
- **Falta:** <pasos del plan que tocan esta lección>.

[ref]: https://kotlinlang.org/docs/…

<!--
Reglas (docs/lessons/README.md):
- Se citan símbolos, no números de línea; cada fila del mapa apunta a una prueba que existe.
- Fuentes: primero lo oficial (en la versión fijada), luego lecturas y videos; solo inglés o español (o con subtítulos
  fiables en inglés); inglés primero, español cuando hay material de la misma calidad, marcado (es). Cada enlace comprobado con scripts/check-guide-links.sh.
- "Estado" habla solo de esta lección; el total vive en CHECKLIST.md.
-->

[↑ Volver al índice](#índice)
