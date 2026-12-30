plugins {
    id("java-library")
    id("maven-publish")
    id("com.gradleup.shadow") version "9.6.1"
}

version = "4.0.3"
var myUsername: String? = System.getenv("GITHUB_USERNAME")
var myPassword: String? = System.getenv("GITHUB_PASSWORD")

repositories {
    mavenCentral()
    maven {
        name = "Java-Libraries"
        url = uri("https://maven.pkg.github.com/$myUsername/Java-Libraries")
        credentials {
            username = myUsername
            password = myPassword
        }
    }
}

publishing {
    repositories {
        maven {
            name = "Java-Libraries"
            url = uri("https://maven.pkg.github.com/$myUsername/Java-Libraries")
            credentials {
                username = myUsername
                password = myPassword
            }
        }
    }

    publications {
        create<MavenPublication>("maven") {
            from(components["shadow"])

            groupId = "com.github.try"
            artifactId = project.name
            version = project.version.toString()
        }
    }
}

dependencies {
    compileOnly("com.github.try:utilities:1.2.2")
    compileOnly("com.github.try.jsf:core:1.0.5")
    compileOnly("com.github.try.jsf:colors:1.0.6")
    compileOnly("org.jetbrains:annotations:26.1.0")

    testImplementation(platform("org.junit:junit-bom:5.11.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks {
    shadowJar {
        archiveBaseName = "SLI"
        archiveVersion = project.version.toString()
        archiveClassifier = ""
    }

    jar {
        archiveBaseName = "SLI"
        archiveVersion = project.version.toString()
        archiveClassifier = "plain"
    }

    test {
        useJUnitPlatform()
        failOnNoDiscoveredTests = false
    }
}
