// The shared build of a Fanbelt example: test fixtures, JUnit, and the http4kPatches configuration.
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

// Tests run with the patched http4k classes ahead of the originals. The patches stay off the compile
// classpath, where two copies of the same classes would clash.
val http4kPatches = configurations.create("http4kPatches") {
    isCanBeConsumed = false
    isTransitive = false
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
    }
}

tasks.withType<Test>().configureEach { classpath = http4kPatches + classpath }
