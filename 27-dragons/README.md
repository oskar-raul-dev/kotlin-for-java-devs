# 27 · Jefes finales 🐉

<!-- toc -->
## Índice

- [27 · Jefes finales 🐉](#27--jefes-finales-)
<!-- /toc -->

Los dos proyectos que cruzan secciones ([temario](../docs/Temario.md#-jefes-finales)). Cada uno trae su enunciado, un
esqueleto con `TODO("🐉 …")` y **pruebas de verificación que fallan a propósito** hasta que el jefe esté resuelto: no
hay solución en el repo. Por eso viven **fuera del composite** de la raíz (`./gradlew test` no los corre) y cada uno se
construye con `-p`.

| 🐉 | Proyecto | Cruza | Cómo se verifica |
|---|---|---|---|
| 1 | [Mini `kotlinx.coroutines`](01-mini-coroutines/README.md) | `02-coroutines` + `06-compiler` | `./gradlew -p 27-dragons/01-mini-coroutines test` |
| 2 | [Producto full-stack de finanzas](02-fullstack/README.md) | `04` + `09`/`10` + `11`/`12` + `08` | `./gradlew -p 27-dragons/02-fullstack test` (la de punta a punta pide Docker) |

Mientras un 🐉 no esté resuelto, sus pruebas en rojo son la lista de lo que falta, como las de los ejercicios
(`NotImplementedError`).

[↑ Volver al índice](#índice)
