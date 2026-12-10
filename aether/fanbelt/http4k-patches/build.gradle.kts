import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    id("http4k-ee")
    id("fanbelt-example")
}

// Each source set replaces classes in one http4k jar, so it compiles as part of that jar's module: the jar's
// internals are visible to it, and its internal members get the names the rest of the jar calls.
fun SourceSet.patches(jar: String, module: String) {
    tasks.named<KotlinCompile>(getCompileTaskName("kotlin")) {
        compilerOptions.moduleName.set(module)
        friendPaths.from(compileClasspath.filter { it.name.startsWith("$jar-6") })
    }
    tasks.jar { from(output) }
}

val webDatastar by sourceSets.creating
val webdriverDatastar by sourceSets.creating

dependencies {
    "webDatastarCompileOnly"(platform("org.http4k:http4k-bom:${property("http4kEeVersion")}"))
    "webDatastarCompileOnly"(libs.http4k.web.datastar)

    "webdriverDatastarCompileOnly"(platform("org.http4k:http4k-bom:${property("http4kEeVersion")}"))
    "webdriverDatastarCompileOnly"(libs.http4k.testing.webdriver.datastar)

    compileOnly(webDatastar.output)
    compileOnly(libs.http4k.fanbelt)

    testImplementation(libs.http4k.fanbelt.testing)
    testImplementation(libs.http4k.server.jetty)
}

webDatastar.patches("http4k-web-datastar", "org.http4k_http4k-web-datastar")
webdriverDatastar.patches("http4k-testing-webdriver-datastar", "org.http4k_http4k-testing-webdriver-datastar")
sourceSets.main.get().patches("http4k-fanbelt", "org.http4k_http4k-fanbelt")

tasks.test { classpath = files(tasks.jar) + classpath }

// The originals' module indexes stay in charge: ours would list only the patched files.
tasks.jar { exclude("META-INF/*.kotlin_module") }
