# Verify supply chain

A small http4k app that uses the `org.http4k.verify` Gradle plugin. The plugin checks the cosign signatures of the http4k artifacts that the app gets from the EE repository.

```kotlin
plugins {
    id("org.http4k.verify") version "6.68.0.0-ee"
}
```

Verify the http4k dependencies:

```shell
./gradlew :http4k-ee-verify-supply-chain:verifyHttp4kDependencies
```

The task fails when an artifact does not verify. It writes the signatures, provenance and SBOMs it checked, and a `verification-report.json`, to `build/http4k-verify`.

Run the app with `./gradlew :http4k-ee-verify-supply-chain:run`, then call it: `curl http://localhost:9000/ping`.
