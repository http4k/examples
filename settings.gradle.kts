rootProject.name = "http4k-examples"

// A module that applies the http4k-ee plugin needs credentials for maven.http4k.org. Without them, it stays out.
fun credential(property: String, env: String) =
    (providers.gradleProperty(property).orNull ?: System.getenv(env))?.takeIf { it.isNotBlank() }

val http4kEe = credential("http4kMavenUser", "HTTP4K_MAVEN_USER") != null &&
    credential("http4kMavenPassword", "HTTP4K_MAVEN_PASSWORD") != null

fun File.needsHttp4kEe() = File(this, "build.gradle.kts").readText().contains("""id("http4k-ee")""")

rootDir.walkTopDown()
    .onEnter { it != File(rootDir, "buildSrc") }
    .filter { it.isDirectory && File(it, "build.gradle.kts").exists() }
    .filterNot { dir -> dir == rootDir }
    .filter { http4kEe || !it.needsHttp4kEe() }
    .forEach {
        val module = it.relativeTo(rootDir).path
            .replace(File.separatorChar, '/')
            .replace('/', '-')
        include(":$module")
        project(":$module").projectDir = File(it.absoluteFile.path)
    }
