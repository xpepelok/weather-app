plugins {
    alias(libs.plugins.springFrameworkBoot)
    alias(libs.plugins.springDependencyManagment)
}

group = "dev.xpepelok.weather"
version = "1.0"

dependencies {
    implementation(libs.springBootStarter)
    implementation(libs.springBootStarterWeb)
    implementation(libs.swagger)
    implementation(libs.slf4j)
    implementation(libs.logback)

    implementation(projects.shared)

    testImplementation(libs.springBootStarterTest)
}

tasks {
    compileJava {
        sourceCompatibility = "23"
        targetCompatibility = "23"

        with(options) {
            encoding = "UTF-8"
        }
    }

    val resourcesReplaces: Map<String, String> = mapOf(
        "version" to version.toString()
    )

    processResources {
        filter {
            var result = it
            resourcesReplaces.forEach { (key, value) ->
                result = result.replace("\${$key}", value)
            }
            result
        }
    }

    shadowJar {
        from(sourceSets.main.get().output)

        manifest {
            attributes(
                "Main-Class" to "dev.xpepelok.weather.ServiceApplication",
                "Encoding" to "UTF-8"
            )
        }

        includeEmptyDirs = false
        mergeServiceFiles()
    }

    test {
        useJUnitPlatform()
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(23)
    }
}
