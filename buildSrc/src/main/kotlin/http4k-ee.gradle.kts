// Builds a module against http4k EE. The settings include a module that applies this plugin only when the
// credentials for maven.http4k.org are present.
plugins {
    `java-library`
}

repositories {
    maven {
        url = uri("https://maven.http4k.org")
        credentials {
            username = findProperty("http4kMavenUser") as String? ?: System.getenv("HTTP4K_MAVEN_USER")
            password = findProperty("http4kMavenPassword") as String? ?: System.getenv("HTTP4K_MAVEN_PASSWORD")
        }
    }
}

dependencies {
    api(platform("org.http4k:http4k-bom:${property("http4kEeVersion")}"))
}
