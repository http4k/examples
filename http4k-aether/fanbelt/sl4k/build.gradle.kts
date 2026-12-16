plugins {
    application
    id("http4k-ee")
    id("fanbelt-example")
}

dependencies {
    api(libs.http4k.fanbelt)
    api(libs.http4k.template.handlebars)
    api(libs.http4k.fanbelt.redis)
    api(libs.http4k.connect.core)
    api(libs.http4k.server.jetty)
    api(libs.jsoup)
    testFixturesApi(libs.http4k.fanbelt.testing)
    testImplementation(libs.opentelemetry.sdk.testing)
}

application {
    mainClass = "sl4k.MainKt"
    applicationName = "sl4k"
}

tasks.register<JavaExec>("runLocal") {
    group = "application"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "sl4k.LocalMainKt"
}
