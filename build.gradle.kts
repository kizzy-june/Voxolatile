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