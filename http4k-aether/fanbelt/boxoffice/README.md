# Box office

The app that [the Fanbelt tutorial](https://www.http4k.org/tutorial/building_with_fanbelt/part1/) builds. Fans race for seats, reservations lapse, each page shows who is watching, and a job takes the payment.

## Run it

```shell
./gradlew :http4k-aether-fanbelt-boxoffice:run
```

Open http://localhost:9000/theatres/demo/. The theatre starts with two shows. The app also starts a fake payment provider on port 9200.

## Test it

```shell
./gradlew :http4k-aether-fanbelt-boxoffice:test
```
