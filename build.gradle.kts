plugins {
    java
    idea
    `java-library`
    `maven-publish`
    id("io.freefair.lombok") version "6.3.0"
    id("org.jetbrains.dokka") version "1.6.10"
    id("com.github.johnrengelman.shadow") version "7.1.2"
    id("org.openjfx.javafxplugin") version "0.0.10"
}

group = "com.runemate"
version = "1.20.9-SNAPSHOT"

repositories {
    maven("https://gitlab.com/api/v4/projects/10471880/packages/maven")
    mavenCentral()
    mavenLocal()
}

val bootClass by extra("com.runemate.client.boot.Boot")

val externalRepositoryUrl: String by project
val externalRepositoryCredentialsName: String? by project
val externalRepositoryCredentialsValue: String? by project

val runemate by configurations.creating {
    configurations["compileOnly"].extendsFrom(this)
    configurations["testCompileOnly"].extendsFrom(this)
    configurations["testImplementation"].extendsFrom(this)
}

dependencies {
    runemate(platform("com.runemate:runemate-client-bom:4.0.39.0-SNAPSHOT"))
    runemate("com.runemate:runemate-client")
    runemate("com.google.code.gson:gson")
    runemate("org.jetbrains:annotations")
    runemate("com.google.guava:guava")
    runemate("org.apache.commons:commons-lang3")
    runemate("org.apache.commons:commons-math3:")
    runemate("org.apache.commons:commons-text")
    runemate("commons-io:commons-io")
    runemate("com.fasterxml.jackson.module:jackson-module-kotlin")
    runemate("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    runemate("com.fasterxml.jackson.datatype:jackson-datatype-jdk8")

    implementation("org.json:json:20211205")
    implementation("org.jblas:jblas:1.2.5")
}

val javafxVersion = "20"
val javafxModules = arrayOf(
        "javafx.base", "javafx.fxml", "javafx.controls", "javafx.media", "javafx.web", "javafx.graphics", "javafx.swing"
)

val requiredOpens = arrayOf(
        "java.base/java.lang.reflect",
        "java.base/java.nio",
        "java.base/sun.nio.ch",
        "java.base/java.util.regex",
        "java.base/java.util.concurrent",
)

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

javafx {
    version = javafxVersion
    configuration = "runemate"
    modules(*javafxModules)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
    withJavadocJar()
}

tasks.withType<Javadoc> {
    exclude("**/README.md")
    title = "RuneMate Game API $version"
    source = sourceSets.main.get().allJava

    options {
        showFromPublic()
        encoding = "UTF-8"
        (this as CoreJavadocOptions).addStringOption("Xdoclint:none", "-quiet")
    }
}

val launch = task("launch", JavaExec::class) {
    group = "runemate"
    classpath = files(runemate, tasks.shadowJar)
    mainClass.set(bootClass)
    requiredOpens.forEach { jvmArgs("--add-opens=${it}=ALL-UNNAMED") }
}

gradle.taskGraph.whenReady {
    if (hasTask("launch")) {
        tasks.withType<Javadoc>().forEach { it.enabled = false }
    }
}

tasks.register("testJar", Jar::class) {
    group = "build"
    from(sourceSets.test.get().output)
    archiveClassifier.set("test")
}

publishing {
    publications {
        register<MavenPublication>("maven") {
            from(components["java"])
        }
    }

    repositories.maven {
        name = "external"
        url = uri(externalRepositoryUrl)
        if (externalRepositoryCredentialsValue != null) {
            credentials(HttpHeaderCredentials::class) {
                name = externalRepositoryCredentialsName ?: "Private-Token"
                value = externalRepositoryCredentialsValue
            }
            authentication.create<HttpHeaderAuthentication>("header")
        }
    }
}
