# Chat (sl4k)

A team chat: unread counts, typing indicators, private channels, threads, reactions, search, attachments and link previews.

## Run it

As deployed, with Redis for the bus and for presence:

```shell
docker run -d --name fanbelt-redis -p 6379:6379 redis:7
REDIS_URL=redis://localhost:6379 ./gradlew :http4k-aether-fanbelt-sl4k:run
```

Open http://localhost:9000/teams/demo/.

In memory, with no Redis: run `main` in `src/test/kotlin/sl4k/localMain.kt` from your IDE, then open http://localhost:9001/teams/demo/.

## Deploy it

On each push to `master`, the build workflow deploys sl4k to Heroku, with the `Procfile` and `system.properties` in this folder.

## Test it

```shell
./gradlew :http4k-aether-fanbelt-sl4k:test
```
