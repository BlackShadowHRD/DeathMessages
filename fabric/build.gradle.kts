plugins {
    id("java-library")
}

version = "1.0+26.2"

base {
    archivesName = "DeathMessages"
}

repositories {
    maven {
        name = "Fabric Loom Minecraft Maven"
        url = uri("${gradle.gradleUserHomeDir}/caches/fabric-loom/minecraftMaven")
    }
}

dependencies {
    compileOnly("net.minecraft:minecraft-merged-deobf:${property("fabric_minecraft_version")}")
    compileOnly("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    compileOnly("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")
    compileOnly("com.mojang:brigadier:1.3.10")
    compileOnly("com.mojang:datafixerupper:10.0.21")
    compileOnly("it.unimi.dsi:fastutil:8.5.16")
    compileOnly("org.jspecify:jspecify:1.0.0")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
    processResources {
        val props = mapOf(
            "version" to version,
            "minecraft_version" to project.property("fabric_minecraft_version"),
            "fabric_loader_version" to project.property("fabric_loader_version")
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") {
            expand(props)
        }
    }
}
