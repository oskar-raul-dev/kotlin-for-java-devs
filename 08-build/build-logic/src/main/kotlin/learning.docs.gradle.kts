// Plugin de convención: documentación con Dokka 2 desde los KDoc del módulo, con su Module.md y los @sample.
//   ./gradlew -p 08-build :docs:dokkaGenerate      (sale en docs/build/dokka/html)
plugins {
    id("org.jetbrains.dokka")
}

dokka {
    moduleName.set(project.name)
    dokkaPublications.html {
        // Un aviso (por ejemplo, un @sample que no resuelve) rompe la generación en vez de perderse en la consola.
        failOnWarning.set(true)
    }
    dokkaSourceSets.configureEach {
        // La documentación del módulo y de sus paquetes va en Markdown aparte, no en el código.
        val moduleDoc = layout.projectDirectory.file("Module.md")
        if (moduleDoc.asFile.exists()) includes.from(moduleDoc)
        // Los ejemplos de @sample son código que compila (y corre como prueba).
        samples.from(layout.projectDirectory.dir("src/samples/kotlin"))
    }
}
