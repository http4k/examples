plugins {
    id("http4k-ee")
    id("fanbelt-example")
}

dependencies {
    api(libs.http4k.fanbelt)
    api(libs.http4k.template.handlebars)
    api(libs.http4k.server.jetty)
    testFixturesApi(libs.http4k.fanbelt.testing)
}

tasks.register<JavaExec>("run") {
    group = "application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "townsquare.MainKt"
}
