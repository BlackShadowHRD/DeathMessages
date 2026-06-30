plugins {
    id("java-library")
    id("xyz.jpenilla.run-paper")
}

version = "1.0+26.2"

base {
    archivesName = "DeathMessages"
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:${property("paper_api_version")}")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
    runServer {
        minecraftVersion(project.property("paper_minecraft_version").toString())
        jvmArgs("-Xms2G", "-Xmx2G")
    }

    processResources {
        val props = mapOf("version" to version)
        inputs.properties(props)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }
}
