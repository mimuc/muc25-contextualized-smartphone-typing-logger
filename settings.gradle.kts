pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven(url= "https://jitpack.io")
        maven(url = "https://maven.fabric.io/public")
    }
}



rootProject.name = "Contextualized Smartphone Language Logger"
include(":app")
include(":phonestudy-logging-keyboard")
include(":researchime_contentextraction", ":researchime_contentabstraction", ":researchime_base")
 