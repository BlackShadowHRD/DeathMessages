plugins {
    id("xyz.jpenilla.run-paper") version "3.0.2" apply false
}

allprojects {
    group = "DocBoti"
    version = providers.gradleProperty("version").get()

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://maven.fabricmc.net/")
    }
}
