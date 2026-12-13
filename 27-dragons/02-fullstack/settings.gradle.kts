// 🐉 2 · Producto full-stack de finanzas: proyecto aparte y FUERA del composite de la raíz. Las pruebas del módulo
// verification fallan a propósito (NotImplementedError) hasta que el jefe final esté resuelto.
//   ./gradlew -p 27-dragons/02-fullstack test
rootProject.name = "dragon-fullstack"
include("domain", "backend", "client", "verification")
