plugins {
    application
    alias(libs.plugins.javafx)
}

group = "dev.xpepelok.weather"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation(libs.jackson)
    implementation(projects.shared)

    testImplementation(platform(libs.junitBom))
    testImplementation(libs.junitJupiter)
}

javafx {
    version = "23.0.1"
    modules = listOf("javafx.controls", "javafx.fxml", "javafx.web")
}

application {
    mainClass.set("dev.xpepelok.weather.DesktopApp")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.processResources {
    val webDist = projectDir.toPath().resolve("../web/dist").toFile()
    if (webDist.exists()) {
        from(webDist) {
            into("webapp")
        }
        return@processResources
    }

    logger.warn("Directory web/dist undefined! Firstly build frontend module!")
}

tasks.test {
    useJUnitPlatform()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(23)
    }
}
