plugins {
    `java-library`
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.3"))
    implementation("org.yaml:snakeyaml:${property("snakeyaml_version")}")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    enabled = false
}
