pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "Neup"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        google {
            content {
                includeGroupAndSubgroups("androidx")
            }
        }
    }
}

include(":composeApp")
include(":domain")
include(":data")