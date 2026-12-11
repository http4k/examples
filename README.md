# http4k Examples

[![Build Examples](https://github.com/http4k/examples/actions/workflows/build.yml/badge.svg)](https://github.com/http4k/examples/actions/workflows/build.yml)

These sample projects are designed to demonstrate how easy it is to use the various features of http4k in isolation.

- **[http4k Core](./http4k-core)** - for examples using the core http4k libraries.
- **[http4k Connect](./http4k-connect)** - for examples using the http4k-connect library.
- **[http4k AI](./http4k-ai)** - for examples using the http4k AI libraries.
- **[http4k Pro](./http4k-pro)** - for examples using the commercial http4k-pro libraries.
- **[http4k EE](./http4k-ee)** - for examples using the http4k Enterprise Edition. These need http4k EE credentials.
- **[http4k Aether](./http4k-aether)** - for examples using http4k Aether products, such as Fanbelt. These need http4k EE credentials.

## http4k EE examples

The http4k EE and http4k Aether examples use artifacts from the http4k Enterprise Repository, at `maven.http4k.org`. Set your credentials as the `http4kMavenUser` and `http4kMavenPassword` Gradle properties, or as the `HTTP4K_MAVEN_USER` and `HTTP4K_MAVEN_PASSWORD` environment variables. Without them, the build leaves these examples out.

To add an example that uses http4k EE, apply the `http4k-ee` plugin in its build. The example then builds against `http4kEeVersion` from `gradle.properties`:

```kotlin
plugins {
    id("http4k-ee")
}
```
