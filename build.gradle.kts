plugins {
    id("java")
    id("com.gradleup.shadow") version "9.6.1"
    kotlin("jvm") version "2.5.0"
}

tasks.shadowJar {
    archiveFileName.set("Voxolatile.jar")
}

tasks.jar {
    archiveFileName.set("Voxolatile")
    manifest {
        attributes(
            "Main-Class" to "de.kizzyjune.Main"
        )
    }
}

group = "de.kizzyjune"
version = "13.0"

repositories {
    mavenCentral()
    maven("https://jitpack.io")
    maven("https://m2.dv8tion.net/releases")
    maven("https://maven.lavalink.dev/releases")
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    implementation(platform("io.projectreactor:reactor-bom:2025.0.10"))
    implementation("com.fasterxml.jackson.core:jackson-databind:2.23.1")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.discord4j:discord4j-core:3.3.4") {
        exclude(group = "moe.kyokobot.libdave", module = "natives-linux-x86")
        exclude(group = "moe.kyokobot.libdave", module = "natives-linux-aarch64")
        exclude(group = "moe.kyokobot.libdave", module = "natives-linux-arm")
    }
    implementation("dev.arbjerg:lavaplayer:2.2.7")
    implementation("org.slf4j:slf4j-nop:2.0.20")
    runtimeOnly("moe.kyokobot.libdave:impl-jni:0.2.1")
    runtimeOnly("moe.kyokobot.libdave:natives-linux-x86-64:0.2.1")
    implementation("commons-codec:commons-codec:1.23.0")
    implementation("commons-io:commons-io:2.22.0")
    implementation("org.apache.commons:commons-lang3:3.22.0")
    implementation("com.github.BinaryWriter:discord-webhooks:1.0")
    testImplementation(kotlin("test"))

    constraints {
        implementation("org.jsoup:jsoup:1.24.1") {
            because("Fixes CVE-2026-75140 and CVE-2026-71497 in Lavaplayer's transitive jsoup 1.16.1")
        }
        implementation("org.json:json:20261213") {
            because("Fixes CVE-2026-59171 in Lavaplayer's transitive org.json 20240303")
        }
        implementation("org.mozilla:rhino:1.7.15.1") {
            because("Fixes CVE-2025-66453 in Lavaplayer's transitive Rhino 1.7.14")
        }
        implementation("org.mozilla:rhino-engine:1.7.15.1") {
            because("Matches patched Rhino 1.7.15.1")
        }
        implementation("com.squareup.okhttp3:okhttp:4.12.1") {
            because("Updates discord-webhooks' transitive OkHttp 4.9.3 and Okio 2.8.0")
        }
        implementation("com.squareup.okio:okio:3.19.0") {
            because("Fixes CVE-2023-3635 in discord-webhooks' transitive Okio 2.8.0")
        }
    }
}

tasks.withType<JavaExec> {
    standardInput = System.`in`
}

tasks.register<JavaExec>("runBot") {
    group = "All the things"
    description = "Runs the bot"
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("de.kizzyjune.Main")
    standardInput = System.`in`
}

kotlin {
    jvmToolchain(27)
}