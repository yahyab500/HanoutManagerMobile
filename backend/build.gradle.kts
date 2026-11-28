// ============================================
// Module "backend" : serveur Java pur HanoutManager (sans framework)
// Lancer depuis Android Studio : panneau Gradle > backend > Tasks > application > run
// ou en terminal :  .\gradlew :backend:run
// ============================================
plugins {
    java
    application
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

// Le code source garde la structure d'origine (src/controller, src/dao, ...)
sourceSets {
    main {
        java {
            setSrcDirs(listOf("src"))
            exclude("sql/**")
        }
        resources {
            setSrcDirs(emptyList<String>())
        }
    }
}

dependencies {
    // Driver MySQL (téléchargé depuis Maven Central au premier sync)
    implementation("com.mysql:mysql-connector-j:9.1.0")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

application {
    // HanoutManagerApp est dans le package par défaut
    mainClass.set("HanoutManagerApp")
}

tasks.named<JavaExec>("run") {
    // Dossier de travail = backend/ pour que config/database.properties soit trouvé
    workingDir = projectDir
    jvmArgs("-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Djava.net.preferIPv4Stack=true")
}
