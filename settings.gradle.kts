pluginManagement {
    repositories {
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
    }
    plugins {
        id("net.fabricmc.fabric-loom") version providers.gradleProperty("fabric_loom_version").get()
        id("com.gradleup.shadow") version "9.6.1"
    }
}

rootProject.name = "deathcoords"

include("deathcoords-core", "deathcoords-paper", "deathcoords-fabric")
