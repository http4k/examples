plugins {
    id("http4k-ee")
    id("fanbelt-example")
}

dependencies {
    api(libs.http4k.fanbelt)
    testFixturesApi(libs.http4k.fanbelt.testing)
}
