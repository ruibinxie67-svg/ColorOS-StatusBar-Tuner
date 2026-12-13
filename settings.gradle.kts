pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("${rootDir}/local-repo") }
        google()
        mavenCentral()
    }
}
rootProject.name = "ColorOS-StatusBar-Tuner"
include(":app")
