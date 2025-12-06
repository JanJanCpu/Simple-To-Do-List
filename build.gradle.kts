plugins {
    kotlin("jvm") version "2.2.10"
    application
    id("org.openjfx.javafxplugin") version "0.0.14"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    testImplementation(kotlin("test"))
}

// JavaFX configuration
javafx {
    version = "25.0.1"
    modules = listOf("javafx.controls", "javafx.fxml")
}

// Application plugin main class
application {
    mainClass.set("MainKt") // or your object with main()
}

// **Add main class to the JAR manifest**
tasks.withType<Jar> {
    manifest {
        attributes["Main-Class"] = "MainKt" // must match your main class
    }

    // Optional: include dependencies in the JAR (fat JAR)
    // from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}

tasks.withType<Jar> {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}

tasks.withType<Jar> {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }

    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })

    // Ignore duplicate files
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
