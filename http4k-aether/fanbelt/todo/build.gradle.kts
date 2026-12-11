plugins {
    id("http4k-ee")
    id("fanbelt-example")
}

dependencies {
    http4kPatches(project(":http4k-aether-fanbelt-http4k-patches"))
    api(libs.http4k.template.handlebars)
    api(libs.http4k.server.jetty)
    api(libs.http4k.compression)
    api(libs.http4k.fanbelt.jooq)
    api(libs.http4k.fanbelt.postgres)
    testFixturesApi(libs.http4k.fanbelt.testing)
    testImplementation(libs.testcontainers.postgresql)
}

tasks.register<JavaExec>("run") {
    group = "application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "todo.MainKt"
}

tasks.register<JavaExec>("runSql") {
    group = "application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "todo.SqlMainKt"
}
