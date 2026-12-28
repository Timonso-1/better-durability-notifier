import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm") version "2.5.0"
    id("net.fabricmc.fabric-loom") version "1.20-SNAPSHOT"
}

val minecraftVersion = property("minecraft_version") as String
val loaderVersion = property("loader_version") as String
val kotlinLoaderVersion = property("kotlin_loader_version") as String
val fabricApiVersion = property("fabric_version") as String
val modMenuVersion = property("modmenu_version") as String

version = "${property("mod_version")}+$minecraftVersion"
group = property("maven_group") as String
base.archivesName = property("archives_base_name") as String

loom {
    splitEnvironmentSourceSets()

    mods {
        register("betterdurabilitynotifier") {
            sourceSet("main")
            sourceSet("client")
        }
    }
}

repositories {
    maven("https://maven.terraformersmc.com/") {
        name = "Terraformers"
        content { includeGroup("com.terraformersmc") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")
    implementation("net.fabricmc:fabric-language-kotlin:$kotlinLoaderVersion")
    implementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")

    compileOnly("com.terraformersmc:modmenu:$modMenuVersion") { isTransitive = false }
    runtimeOnly("com.terraformersmc:modmenu:$modMenuVersion") { isTransitive = false }
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

kotlin {
    compilerOptions.jvmTarget = JvmTarget.JVM_25
}

tasks {
    withType<JavaCompile>().configureEach {
        options.encoding = "UTF-8"
        options.release = 25
    }

    processResources {
        val values = mapOf(
            "version" to project.version.toString(),
            "minecraft_version" to minecraftVersion,
            "loader_version" to loaderVersion,
            "kotlin_loader_version" to kotlinLoaderVersion,
        )
        inputs.properties(values)
        filteringCharset = "UTF-8"
        filesMatching("fabric.mod.json") { expand(values) }
    }

    jar {
        from("LICENSE.txt") { rename { "LICENSE_betterdurabilitynotifier.txt" } }
    }
}
