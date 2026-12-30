import java.security.MessageDigest

buildscript {
    if (project.providers.gradleProperty("tbib.nativeDesktop").orElse("false").get().toBoolean()) {
        dependencies {
            classpath("local.composenative.hardened:compose-native-hardened-bridge:1.13.0-2-hardened.2")
        }
    }
}

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

// Reuse public upstream icons without introducing duplicate androidx classes into consumer apps.
val iconSources by configurations.creating { isTransitive = false }
dependencies {
    add(iconSources.name, "org.jetbrains.compose.material:material-icons-core:1.7.3:sources@jar")
    add(iconSources.name, "org.jetbrains.compose.material:material-icons-extended:1.7.3:sources@jar")
}
val iconHashes = mapOf(
    "material-icons-core-1.7.3-sources.jar" to "b3f1be7fda4d13a6d938bb918275ddc143e9d6a2007727f284778480526f5f16",
    "material-icons-extended-1.7.3-sources.jar" to "4e23237644f7da35c391cc4c0263b95248605f499ab46f6d2c92d4fe48793d5a",
)
val iconRoot = "commonMain/androidx/compose/material/icons"
val iconPaths = listOf(
    "Icons.kt", "filled/Check.kt", "filled/Language.kt", "filled/Translate.kt", "filled/ChevronRight.kt",
    "filled/Keyboard.kt", "filled/Schedule.kt", "automirrored/filled/KeyboardArrowLeft.kt",
    "automirrored/filled/KeyboardArrowRight.kt", "outlined/Search.kt", "outlined/Clear.kt",
    "outlined/KeyboardArrowDown.kt", "outlined/KeyboardArrowUp.kt",
)
val generateIconSources by tasks.registering(Sync::class) {
    val jars = provider { iconSources.resolve() }
    inputs.files(iconSources)
    from(jars.map { files ->
        check(files.map { it.name }.toSet() == iconHashes.keys)
        files.map { file ->
            val sha = MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }
            check(sha == iconHashes[file.name]) { "Unexpected official Material icon source hash: ${file.name}" }
            zipTree(file)
        }
    }) {
        iconPaths.forEach { include("$iconRoot/$it") }
        filter { line: String -> line.replace("androidx.compose.material.icons", "org.github.tbib.composeui.internal.icons") }
    }
    duplicatesStrategy = DuplicatesStrategy.FAIL
    into(layout.buildDirectory.dir("generated/materialIconSources"))
    doLast { check(iconPaths.all { destinationDir.resolve("$iconRoot/$it").isFile }) }
}

val nativeDesktop = providers.gradleProperty("tbib.nativeDesktop").orElse("false").get().toBoolean()
val nativeMacOnly = providers.gradleProperty("tbib.nativeMacOnly").orElse("false").get().toBoolean()
if (nativeDesktop) apply(plugin = "local.composenative.hardened.bridge")

kotlin {
    jvm()
    if (nativeDesktop) {
        mingwX64()
        linuxX64()
        linuxArm64()
        macosArm64()
    } else if (nativeMacOnly) {
        macosArm64()
    }
    jvmToolchain(21)
    sourceSets.commonMain {
        kotlin.srcDir(generateIconSources)
        dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.kotlinx.coroutinesCore)
            api("org.github.tbib:dateTimeExt:${providers.gradleProperty("tbib.dateTimeVersion").orElse("local-dev").get()}")
            implementation(libs.datetime)
        }
    }
    sourceSets.commonTest.dependencies { implementation(kotlin("test")) }
}
