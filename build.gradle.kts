plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "dev.pluging"
version = "1.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}

dependencies {
    intellijPlatform {
        create("IC", "2023.3")
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Chinese Punctuation Converter"
        version = project.version.toString()
        description = "Converts configured Chinese punctuation to English punctuation while editing in IntelliJ-based IDEs."
        vendor {
            name = "pluging"
        }
    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }
}
