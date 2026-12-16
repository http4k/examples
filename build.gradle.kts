import org.gradle.api.JavaVersion.VERSION_21
import org.gradle.api.tasks.wrapper.Wrapper.DistributionType.BIN
import org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.version.catalog.update)
    alias(libs.plugins.versions)
    alias(libs.plugins.typeflows)
}

allprojects {
    group = "org.http4k.examples"
    version = "1.0.0"

    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

subprojects {
    apply(plugin = "kotlin")

    tasks.withType<KotlinCompile> {
        compilerOptions {
            jvmTarget.set(JVM_21)
            allWarningsAsErrors = false
        }
    }

    tasks.withType<JavaCompile> {
        sourceCompatibility = VERSION_21.toString()
        targetCompatibility = VERSION_21.toString()
    }

    tasks.withType<Test> {
        useJUnitPlatform()
    }
}

// Each top-level directory is an ecosystem, built as one CI job by its build-<ecosystem> task.
val ecosystems = subprojects.groupBy { it.projectDir.relativeTo(rootDir).invariantSeparatorsPath.substringBefore('/') }

ecosystems.forEach { (ecosystem, modules) ->
    tasks.register("build-$ecosystem") {
        group = "build"
        description = "Builds and tests every module in $ecosystem."
        dependsOn(modules.map { "${it.path}:build" })
    }
}

tasks.register("listEcosystems") {
    val names = ecosystems.keys.sorted()
    val output = layout.buildDirectory.file("ecosystems.json")
    inputs.property("ecosystems", names)
    outputs.file(output)
    doLast { output.get().asFile.writeText(names.joinToString(",", "[", "]") { "\"$it\"" }) }
}

dependencies {
    typeflowsApi(libs.typeflows.github)
    typeflowsApi(libs.typeflows.github.marketplace)
    typeflowsApi(libs.http4k.standards)
}
