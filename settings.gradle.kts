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

rootProject.name = "Slate"
include(
    ":core-config",
    ":core-model",
    ":linter",
    ":data-bridge",
    ":widget-engine",
    ":services",
    ":editor",
    ":app"
)
