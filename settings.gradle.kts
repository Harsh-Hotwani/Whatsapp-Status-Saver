import java.net.URI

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
        maven { url = URI("https://jitpack.io")}
        maven { url = URI("https://oss.sonatype.org/content/repositories/snapshots")}
    }
}

rootProject.name = "Whatsapp Status Saver"
include(":app")
 