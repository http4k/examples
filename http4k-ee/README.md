# http4k Enterprise Edition (EE) Examples

These examples use the http4k Enterprise Edition. The build includes them only when you have credentials for the EE repository.

## Accessing the Enterprise Edition

The EE versions of the http4k libraries are in a private Maven repository at https://maven.http4k.org. You get the credentials with your LTS subscription.

Add the repository to your Gradle build:

```kotlin
val http4kMavenUser: String by project
val http4kMavenPassword: String by project

repositories {
    maven {
        credentials {
            username = http4kMavenUser
            password = http4kMavenPassword
        }
        url = uri("https://maven.http4k.org")
    }

    mavenCentral()
}
```

The http4k EE Gradle plugins come from the same repository. To use them, add it to `pluginManagement` in `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        maven {
            credentials {
                username = providers.gradleProperty("http4kMavenUser").orNull
                password = providers.gradleProperty("http4kMavenPassword").orNull
            }
            url = uri("https://maven.http4k.org")
        }
        gradlePluginPortal()
    }
}
```

Put the credentials in your `gradle.properties`, or pass them on the command line:

```shell
./gradlew -Phttp4kMavenUser=lts_username -Phttp4kMavenPassword=secret_password check
```

## Modules

### [Verify supply chain](./verify-supply-chain)
A small http4k app that uses the `org.http4k.verify` Gradle plugin to check the cosign signatures of the http4k artifacts it depends on.
