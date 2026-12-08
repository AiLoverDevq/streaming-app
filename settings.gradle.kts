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
        google()
        mavenCentral()
    }
}

rootProject.name = "Vesper"
include(
    ":app-tv",
    ":core-model",
    ":core-design",
    ":core-database",
    ":core-player",
    ":feature-home",
    ":feature-player",
)
