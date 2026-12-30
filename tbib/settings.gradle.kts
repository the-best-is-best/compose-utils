pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}

val nativeDesktop = providers.gradleProperty("tbib.nativeDesktop").orElse("false").get().toBoolean()
val nativeMacOnly = providers.gradleProperty("tbib.nativeMacOnly").orElse("false").get().toBoolean()
require(!(nativeDesktop && nativeMacOnly)) { "Choose either tbib.nativeDesktop or tbib.nativeMacOnly." }
val nativeSource = file(providers.gradleProperty("tbib.composeNativeSource").orElse("../../ComposeNative-Hardened").get())
if (nativeDesktop) {
    require(nativeSource.resolve("bridge").isDirectory) { "Set -Ptbib.composeNativeSource to the existing ComposeNative-Hardened checkout." }
    includeBuild(nativeSource.resolve("bridge"))
}
val dateTimeSource = file(providers.gradleProperty("tbib.dateTimeSource").orElse("../../kdateTimeExt/tbib").get())
val privateDateTimeRepository = providers.gradleProperty("tbib.dateTimeRepository").orNull

dependencyResolutionManagement {
    repositories {
        if (nativeDesktop) {
            exclusiveContent {
                forRepository { maven { url = uri(nativeSource.resolve("build/native-repository")) } }
                filter { includeGroup("local.composenative.hardened") }
            }
            maven("https://maven.bitsycore.com/releases") {
                content { includeGroupByRegex("com[.]bitsycore.*") }
            }
        }
        if (privateDateTimeRepository != null) {
            maven(privateDateTimeRepository) { content { includeGroup("org.github.tbib") } }
        }
        mavenCentral()
        google()
    }
}

rootProject.name = "tbib-compose-utils"
include(":packages:composeUi")
if (dateTimeSource.resolve("settings.gradle.kts").isFile) {
    includeBuild(dateTimeSource) {
        dependencySubstitution {
            substitute(module("org.github.tbib:dateTimeExt")).using(project(":packages:dateTimeExt"))
        }
    }
} else {
    require(privateDateTimeRepository != null && providers.gradleProperty("tbib.dateTimeVersion").isPresent) {
        "Set -Ptbib.dateTimeSource to canonical kdateTimeExt/tbib, or set private tbib.dateTimeRepository and tbib.dateTimeVersion."
    }
}
