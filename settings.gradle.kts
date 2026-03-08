pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

rootProject.name = "tracer"

include("compiler-plugin")
include("gradle-plugin")
include("plugin-annotations")
include("sample-app")
