plugins {
    id("http4k-ee")
    id("fanbelt-example")
}

dependencies {
    api(libs.http4k.fanbelt)
    api(libs.http4k.template.handlebars)
    api(libs.http4k.fanbelt.exposed)
    api(libs.http4k.fanbelt.postgres)
    api(libs.http4k.fanbelt.redis)
    api(libs.hikaricp)
    api(libs.http4k.server.jetty)
    testFixturesApi(libs.http4k.fanbelt.testing)
}

tasks.register<JavaExec>("run") {
    group = "application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "features.MainKt"
}

tasks.register<JavaExec>("runDistributed") {
    group = "application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "features.DistributedKt"
}

tasks.register<JavaExec>("runCluster") {
    group = "application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "features.ClusterKt"
}
