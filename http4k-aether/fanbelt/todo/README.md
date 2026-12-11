# Todos

The smallest Fanbelt app: operations, validation and one region. Each list is a tenant.

## Run it

In memory:

```shell
./gradlew :http4k-aether-fanbelt-todo:run
```

On Postgres, with the todos in a SQL table of their own. Set `DATABASE_URL` to a JDBC URL:

```shell
docker run -d --name fanbelt-pg -e POSTGRES_PASSWORD=secret -p 5432:5432 postgres:16
DATABASE_URL="jdbc:postgresql://localhost:5432/postgres?user=postgres&password=secret" ./gradlew :http4k-aether-fanbelt-todo:runSql
```

Open the URL that the app prints. The app starts with one list, `demo`.

## Test it

```shell
./gradlew :http4k-aether-fanbelt-todo:test
```

The Postgres tests start their own database with Testcontainers, so they need Docker.
