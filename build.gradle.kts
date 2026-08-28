plugins {
    java
}

group = "com.scavengerhunt"
version = "1.0.0"

repositories {
    mavenCentral()

    maven {
        name = "canvasmc"
        url = uri("https://maven.canvasmc.io/public")
    }

    maven {
        name = "canvasmcSnapshots"
        url = uri("https://maven.canvasmc.io/snapshots")
    }

    maven {
        name = "minecraftLibraries"
        url = uri("https://libraries.minecraft.net")
    }

    maven {
        name = "aikar"
        url = uri("https://repo.aikar.co/nexus/content/repositories/aikar/")
    }
}

dependencies {
    compileOnly("io.canvasmc.canvas:canvas-api:1.21.11-R0.1-SNAPSHOT")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
    }

    jar {
        archiveBaseName.set("ScavengerHunt")
    }
}