// The shared build of a Fanbelt example: test fixtures and JUnit.
plugins {
    `java-library`
    `java-test-fixtures`
}

val libs = the<VersionCatalogsExtension>().named("libs")

dependencies {
    testRuntimeOnly(platform(libs.findLibrary("junit-bom").get()))
    testRuntimeOnly(libs.findLibrary("junit-jupiter-engine").get())
    testRuntimeOnly(libs.findLibrary("junit-platform-launcher").get())
}

tasks.withType<AbstractArchiveTask>().configureEach {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}
