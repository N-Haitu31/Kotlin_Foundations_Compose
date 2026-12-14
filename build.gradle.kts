plugins {
    kotlin("jvm") version "2.0.21"
    application
}

group = "com.cortexflow"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // Nous décommenterons cette ligne au Jour 3 pour les Coroutines :
    // implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("com.cortexflow.core.MainKt")
}
