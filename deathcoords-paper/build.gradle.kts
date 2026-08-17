plugins {
    id("com.gradleup.shadow")
    java
}

repositories {
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    implementation(project(":deathcoords-core"))
    compileOnly("io.papermc.paper:paper-api:${property("paper_api_version")}")
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("plugin.yml") {
        expand("version" to project.version)
    }
}


tasks.jar {
    enabled = false
}

tasks.shadowJar {
    archiveBaseName.set("deathcoords-paper")
    archiveClassifier.set("")
    from(project(":deathcoords-core").sourceSets.main.get().output)
    relocate("org.yaml.snakeyaml", "io.github.blackshadowhrd.deathcoords.internal.snakeyaml")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
