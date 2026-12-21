# Verify supply chain

A small http4k app that applies the [http4k Verify](https://www.http4k.org/ecosystem/enterprise/reference/verify/) Gradle plugin. The plugin checks the signatures of the http4k artifacts that the app depends on.

## Verify it

```shell
./gradlew :http4k-ee-verify-supply-chain:check

# or explicity with 

./gradlew :http4k-ee-verify-supply-chain:verifyHttp4kDependencies
```

The task fails when an artifact does not verify. It writes the artifacts it checked, and its report, to `build/http4k-verify`.

## Run it

```shell
./gradlew :http4k-ee-verify-supply-chain:run
curl http://localhost:9000/ping
```
