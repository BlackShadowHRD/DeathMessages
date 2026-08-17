plugins {
    base
}

allprojects {
    group = "io.github.blackshadowhrd.deathcoords"
    version = providers.gradleProperty("project_version").get()

    repositories {
        mavenCentral()
    }
}

subprojects {
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(25))
        }

        tasks.withType<JavaCompile>().configureEach {
            options.release.set(25)
            options.encoding = "UTF-8"
        }
    }
}
