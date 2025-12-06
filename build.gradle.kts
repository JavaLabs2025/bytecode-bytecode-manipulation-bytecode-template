plugins {
    id("java")
    id("application")
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

group = "org.example"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.ow2.asm:asm:9.5")
    implementation("org.ow2.asm:asm-tree:9.5")
    implementation("org.ow2.asm:asm-analysis:9.5")
    implementation("org.ow2.asm:asm-util:9.5")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

application {
    mainClass.set("org.example.coverage.agent.LineCoverageAgent")
}

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    archiveBaseName.set("coverage-agent")
    archiveClassifier.set("all")

    from(sourceSets.main.get().output) {
        include("org/example/coverage/**")
    }

    // Включаем все зависимости ASM
    configurations = listOf(project.configurations.runtimeClasspath.get())

    manifest {
        attributes(
            "Premain-Class" to "org.example.coverage.LineCoverageAgent",
            "Agent-Class" to "org.example.coverage.LineCoverageAgent",
            "Can-Redefine-Classes" to "true",
            "Can-Retransform-Classes" to "true"
        )
    }

    // Исключаем файлы, которые могут конфликтовать
    exclude("META-INF/*.SF")
    exclude("META-INF/*.DSA")
    exclude("META-INF/*.RSA")
    exclude("META-INF/*.txt")
}

tasks.register<Jar>("demoJar") {
    archiveBaseName.set("demo-app")
    archiveClassifier.set("")

    from(sourceSets.main.get().output) {
        include("org/example/demo/**")
    }

    manifest {
        attributes("Main-Class" to "org.example.demo.Main")
    }

    dependsOn("classes")
}