pluginManagement {
    // OPTIONAL composite-include of the upstream kmp-product-flavors build-logic.
    // Controlled by lib-integrate.properties (kmp-product-flavors.local / .path).
    // Set .local=false to force Maven Central resolution even when source is present.
    // When the path doesn't exist (CI, contributor's flat checkout) the plugin
    // resolves from Maven Central / Gradle Plugin Portal regardless of the flag.
    val libProps = java.util.Properties().apply {
        val propsFile = file("../lib-integrate.properties")
        if (propsFile.exists()) propsFile.inputStream().use { load(it) }
    }
    val flavorLocal = libProps.getProperty("kmp-product-flavors.local", "true") == "true"
    val flavorPath  = libProps.getProperty("kmp-product-flavors.path",
        "../../../../mbs/kmp-product-flavors/source/kmp-product-flavors/build-logic")
    val upstreamFlavorPluginBuildLogic = settingsDir.toPath().resolve(flavorPath).normalize().toFile()
    if (flavorLocal && upstreamFlavorPluginBuildLogic.isDirectory) {
        println("⚡ [lib-integrate] kmp-product-flavors → local source ($flavorPath)")
        includeBuild(upstreamFlavorPluginBuildLogic) {
            name = "kmp-product-flavors-build-logic"
        }
    } else if (!upstreamFlavorPluginBuildLogic.isDirectory) {
        println("📦 [lib-integrate] kmp-product-flavors → Maven Central (source not found at $flavorPath)")
    } else {
        println("📦 [lib-integrate] kmp-product-flavors → Maven Central (local=false)")
    }
    repositories {
        mavenLocal()
        mavenCentral()
	maven {url = uri("https://mirror.abrha.net/repository/maven/")}
        maven {url = uri("https://maven.aliyun.com/repository/gradle-plugin")}
        maven {url = uri("https://maven.aliyun.com/repository/central")}
        maven {url = uri("https://maven.aliyun.com/repository/google")}
        maven {url = uri("https://maven.aliyun.com/repository/public")}
        maven {url = uri("https://maven.aliyun.com/repository/apache-snapshots")}

        maven { url = uri("https://maven.devneeds.ir") }
        maven { url = uri("https://gradle.iranrepo.ir") }
        maven { url = uri("https://gradle.jamko.ir") }
        maven { url = uri("https://en-mirror.ir") }
        maven { url = uri("https://archive.ito.gov.ir/gradle/maven-plugin/") }

        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        mavenCentral()
	maven {url = uri("https://mirror.abrha.net/repository/maven/")}
	maven { url = uri("https://maven.myket.ir/") }
        maven {url = uri("https://maven.aliyun.com/repository/gradle-plugin")}
        maven {url = uri("https://maven.aliyun.com/repository/central")}
        maven {url = uri("https://maven.aliyun.com/repository/google")}
        maven {url = uri("https://maven.aliyun.com/repository/public")}
        maven {url = uri("https://maven.aliyun.com/repository/apache-snapshots")}


        maven { url = uri("https://maven.devneeds.ir") }
        maven { url = uri("https://gradle.iranrepo.ir") }
        maven { url = uri("https://gradle.jamko.ir") }
        maven { url = uri("https://en-mirror.ir") }
        maven { url = uri("https://archive.ito.gov.ir/gradle/maven-plugin/") }

        gradlePluginPortal()
        mavenCentral()
        google()


    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include(":convention")
