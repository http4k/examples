# Fanbelt examples

Example apps for [Fanbelt](https://www.http4k.org/ecosystem/aether/reference/fanbelt/), a library for live, multi-user web apps on http4k. The docs are on the http4k site:

- [what Fanbelt is](https://www.http4k.org/ecosystem/aether/reference/fanbelt/), and its modules;
- [the tutorial](https://www.http4k.org/tutorial/building_with_fanbelt/part1/), which builds the box office one concept at a time;
- [the reference](https://www.http4k.org/ecosystem/aether/reference/fanbelt/reference/): the API of every concept;
- [the how-to guides](https://www.http4k.org/howto/): common patterns;
- [the theory](https://www.http4k.org/ecosystem/aether/reference/fanbelt/theory/) and [the glossary](https://www.http4k.org/ecosystem/aether/reference/fanbelt/glossary/);
- [the presentation](https://www.http4k.org/fanbelt/presentation/).

## Credentials

Fanbelt is currently available through http4k EE (Early Access). To make these examples work, set your credentials as the `http4kMavenUser` and `http4kMavenPassword` Gradle properties, or as the `HTTP4K_MAVEN_USER` and `HTTP4K_MAVEN_PASSWORD` environment variables. Without them, the build leaves these examples out.

## Examples

Each example is its own module, laid out the same way ([the shape of an app](https://www.http4k.org/ecosystem/aether/reference/fanbelt/reference/#the-shape-of-an-app)). Run one, then open the URL it prints in two browsers (or one normal and one private window) to watch changes go live.

| Example | Run | What it shows |
|---|---|---|
| Todos | `./gradlew :http4k-aether-fanbelt-todo:run` | The smallest app: operations, validation, one region. Each list is a tenant. |
| Box office | `./gradlew :http4k-aether-fanbelt-boxoffice:run` | The tutorial's example: fans racing for seats, reservations that lapse, who's watching, and payment taken by a job. |
| Features | `./gradlew :http4k-aether-fanbelt-features:run` | A software team's project space, one small tool per concept: a planning sheet with live cursors and a CSV download, rooms to talk in, a noticeboard, CI builds posted by webhook, and a status read from another service. |
| Chat (sl4k) | `./gradlew :http4k-aether-fanbelt-sl4k:run` | A team chat: unread counts, typing indicators, private channels, threads, reactions, search, attachments and link previews. |

Tests run every example in memory: `./gradlew :http4k-aether-fanbelt-todo:test`.

## Storage

Every tenant shares one database, and each table has a `tenant` column. When an example uses a database, its `main` creates the tables at startup.

| Example | Runs on | Settings |
|---|---|---|
| Todos, box office | memory, one node | none |
| Features | memory, one node (`run`); two nodes in one process sharing memory (`runCluster`); Postgres with Redis (`runDistributed`) | none: `runDistributed` expects the Docker containers below |
| Chat (sl4k) | memory, one node; the deployed `main` adds Redis for the bus and presence | `REDIS_URL` for the deployed `main` only |

With Docker:

```
docker run -d --name fanbelt-pg -e POSTGRES_PASSWORD=secret -p 5432:5432 postgres:16
docker run -d --name fanbelt-redis -p 6379:6379 redis:7
./gradlew :http4k-aether-fanbelt-features:runDistributed
```

`runDistributed` runs as several nodes as it is: start it twice, and the two nodes share storage and the bus.

## Tests

`./gradlew :http4k-aether-fanbelt-todo:test` runs an example's scenarios through the domain, an emulated browser and headless Chromium, through Playwright. The Postgres and Redis tests start their own databases with Testcontainers, so they need Docker. Playwright downloads Chromium on first use. Its checks that someone has left wait a few seconds, because a closed tab is only noticed at the stream's next ping.
