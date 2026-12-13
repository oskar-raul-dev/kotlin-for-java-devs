// Track legacy Kotlin 1.6: proyecto aparte, FUERA del composite de la raíz, con su propio wrapper (Gradle 7.6.4).
rootProject.name = "legacy-kotlin16"

// boot27: la API de transferencias de 09 · boot escrita para Spring Boot 2.7 (javax), como subproyecto: su plugin de
// Boot no debe tocar el módulo raíz (language16).
include("boot27")
