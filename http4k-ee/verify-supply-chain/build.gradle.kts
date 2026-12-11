plugins {
    application
    id("http4k-ee")
    id("org.http4k.verify")
}

dependencies {
    implementation("org.http4k:http4k-core")
    testImplementation(platform(libs.junit.bom))
    testImplementation("org.http4k:http4k-testing-hamkrest")
    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}

application {
    mainClass.set("com.example.HelloWorldKt")
}
