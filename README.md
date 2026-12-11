# http4k Examples

![.github/workflows/build.yaml](https://github.com/http4k/examples/workflows/.github/workflows/build.yaml/badge.svg)

These sample projects are designed to demonstrate how easy it is to use the various features of http4k in isolation.

- **[http4k Core](./http4k-core)** - for examples using the core http4k libraries.
- **[http4k Connect](./http4k-connect)** - for examples using the http4k-connect library.
- **[http4k Pro](./http4k-pro)** - for examples using the commercial http4k-pro libraries.
- **[http4k EE](./http4k-ee)** - for examples using the http4k Enterprise Edition. These need http4k EE credentials.
- **[http4k Aether](./http4k-aether)** - for examples using the http4k EE Aether libraries, such as Fanbelt. These need http4k EE credentials.

## http4k EE examples

An example that uses http4k EE applies the `http4k-ee` plugin:

```kotlin
plugins {
    id("http4k-ee")
}
```

The build includes it only when you have credentials for `maven.http4k.org`, as the `http4kMavenUser` and `http4kMavenPassword` Gradle properties or the `HTTP4K_MAVEN_USER` and `HTTP4K_MAVEN_PASSWORD` environment variables. It builds against `http4kEeVersion` from `gradle.properties`.
