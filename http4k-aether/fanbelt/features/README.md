# Features

A software team's project space, with one small tool for each Fanbelt concept:

- a planning sheet with live cursors and a CSV download;
- rooms to talk in;
- a noticeboard;
- CI builds, which a stand-in CI server posts by webhook;
- a status, which the app reads from a stand-in service.

## Run it

| Task | Runs on |
|---|---|
| `./gradlew :http4k-aether-fanbelt-features:run` | memory, one node |
| `./gradlew :http4k-aether-fanbelt-features:runCluster` | two nodes in one process, on ports 9001 and 9002, that share memory |
| `./gradlew :http4k-aether-fanbelt-features:runDistributed` | Postgres and Redis on `localhost` |

Open the URL that the app prints, then go to the `demo` space.

`runDistributed` needs Postgres and Redis:

```shell
docker run -d --name fanbelt-pg -e POSTGRES_PASSWORD=secret -p 5432:5432 postgres:16
docker run -d --name fanbelt-redis -p 6379:6379 redis:7
```

Start `runDistributed` twice to get two nodes. The two nodes share the storage and the bus.

## Test it

```shell
./gradlew :http4k-aether-fanbelt-features:test
```
