import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    java
    idea
    `java-library`
    `maven-publish`
    kotlin("jvm") version "1.6.10"
    id("io.freefair.lombok") version "6.3.0"
}

group = "com.runemate"
version = "1.0.0"

repositories {
    maven("https://gitlab.com/api/v4/projects/10471880/packages/maven")
    mavenCentral()
    mavenLocal()
}

val bootClass by extra("com.runemate.client.boot.Boot")

val runemate by configurations.creating {
    configurations["implementation"].extendsFrom(this)
}

dependencies {
    runemate(kotlin("stdlib"))
    runemate("com.runemate:runemate-client:3.0.0.0-SNAPSHOT")
    runemate("org.json:json:20211205")
    runemate("org.ujmp:ujmp-complete:0.3.0")
    runemate("org.jblas:jblas:1.2.4")

    compileOnly("com.google.code.gson:gson:2.8.9")
    compileOnly("org.jetbrains:annotations:22.0.0")
    compileOnly("com.google.guava:guava:31.0.1-jre")
    compileOnly("org.apache.commons:commons-lang3:3.12.0")
    compileOnly("org.apache.commons:commons-math3:3.6.1")
    compileOnly("commons-io:commons-io:2.11.0")
}

tasks {
    withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    withType<KotlinCompile> {
        kotlinOptions.jvmTarget = JavaVersion.VERSION_11.toString()
    }

    java {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

task("launch", JavaExec::class) {
    group = "runemate"
    classpath = files(runemate, tasks.jar)
    mainClass.set(bootClass)
}

publishing {
    publications {
        register("mavenJava", MavenPublication::class) {
            from(components["java"])
        }
    }
}