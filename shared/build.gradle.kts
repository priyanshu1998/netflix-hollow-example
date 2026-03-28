import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.compile.JavaCompile

plugins {
    id("java-library")
}

group = "dev.priyanshu"
version = "unspecified"

repositories {
    mavenCentral()
}

java {
    withSourcesJar()
}

dependencies {
    api("com.netflix.hollow:hollow:7.14.0")
    implementation("org.slf4j:slf4j-api:2.0.16")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.16")
}

val sourceSets = extensions.getByType<SourceSetContainer>()
val generatedConsumerApiDir = layout.buildDirectory.dir("generated/sources/hollow-consumer-api")
val modelClassesPath = layout.buildDirectory.dir("tmp/classes/java/model")

// ── Phase 1 ──────────────────────────────────────────────────────────────────
// Compile ONLY the shared model sources (MonitoringEvent, etc.) so the
// generator has compiled classes to inspect — without touching generated dir.
val compileSharedModel = tasks.register<JavaCompile>("compileSharedModel") {
    group = "build"
    description = "Compiles shared model classes needed by the consumer API generator."
    source = fileTree("src/main/java")
    classpath = sourceSets.named("main").get().compileClasspath
    destinationDirectory.set(modelClassesPath)
}

// ── Phase 2 ──────────────────────────────────────────────────────────────────
// Run ConsumerApiGenerator against the model classes compiled above.
val generateConsumerApi = tasks.register<JavaExec>("generateConsumerApi") {
    group = "code generation"
    description = "Generates Hollow consumer API sources from MonitoringEvent model."
    dependsOn(compileSharedModel)
    classpath = files(
        modelClassesPath,
        sourceSets.named("main").get().compileClasspath   // includes hollow (compileOnly)
    )
    mainClass.set("dev.priyanshu.shared.ConsumerApiGenerator")
    args(generatedConsumerApiDir.get().asFile.absolutePath)
}

// ── Phase 3 ──────────────────────────────────────────────────────────────────
// Add generated dir to the main source set so compileJava compiles the
// generated .java files into build/classes/java/main.
sourceSets.named("main") {
    java.srcDir(generatedConsumerApiDir)
}

tasks.named("compileJava") {
    dependsOn(generateConsumerApi)
}


tasks.test {
    enabled = false
}