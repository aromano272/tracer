plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.kotlin.stdlib)
    implementation(project(":plugin-annotations"))
}

// Wire the compiler plugin jar onto the Kotlin compile task classpath.
val compilerPluginJar = project(":compiler-plugin").tasks.named("jar")

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    dependsOn(compilerPluginJar)
    pluginClasspath.from(compilerPluginJar)
}
