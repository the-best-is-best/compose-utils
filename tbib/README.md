# TBIB - compose-utils

Compose inputs, dropdowns and date/time pickers. The DateTime extensions come from the canonical personal `kdateTimeExt` library; no copy of its source is maintained here.

Kotlin 2.4.21, Compose 1.13.0, JVM 21; desktop Native targets are Windows x64, Linux x64/arm64 and macOS arm64. Intel Macs use JVM. The Native targets resolve the existing ComposeNative-Hardened bridge; declaring a target is not proof of UI runtime acceptance.

## Build from source

Keep the existing `kdateTimeExt` repository next to `compose-utils`. For the opt-in Native build also keep `ComposeNative-Hardened` beside it. Their roots can be supplied by `-Ptbib.composeNativeSource=/path/to/ComposeNative-Hardened` and `-Ptbib.dateTimeSource=/path/to/kdateTimeExt/tbib`. Gradle includes the canonical DateTime build and substitutes `org.github.tbib:dateTimeExt`; `local-dev` is only a local composite placeholder. For separately distributed builds, use a private Maven repository containing a published `org.github.tbib:dateTimeExt` version (`-Ptbib.dateTimeRepository` and `-Ptbib.dateTimeVersion`). No private artifact is published by this configuration.

The default JVM-only build uses Gradle 9.5.1 and JDK 21 without the Native bridge. Enable desktop Native with `-Ptbib.nativeDesktop=true` and the Gradle 9.9.4 documented by the bridge. macOS Compose Native is experimental upstream. The Native bridge uses the existing source-built Windows Skiko runtime; provision it using the bridge project's documented procedure. Keep the Native runtime and ABI/link tests distinct from pure compilation. The Windows Native test link uses the existing bridge sample setting `-Dorg.gradle.jvmargs="-Xmx3g -Dfile.encoding=UTF-8"` and can run with `--max-workers=1` on a shared development machine; the default 512 MiB Gradle heap was insufficient.

For an Apple Silicon Mac-only build, use `-Ptbib.nativeMacOnly=true` with Gradle 9.5.1 and JDK 21. This enables only the official `macosArm64` Compose artifacts (experimental) alongside JVM, without requiring or applying Hardened. Do not combine it with `tbib.nativeDesktop`. Example: `gradle --no-daemon --max-workers=1 '-Dorg.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8' -Ptbib.nativeMacOnly=true :packages:composeUi:macosArm64Test`. On macOS, use an existing compatible Xcode SDK and Kotlin/Native 2.4.21.

Material icons are generated at build time from pinned official source JARs. Only the used vectors are selected; package names are isolated from a consumer's `androidx.compose.material.icons`. The source package transformation does not alter vector drawing commands. See [third-party notices](THIRD-PARTY-NOTICES.md).

The original parent project and its platform targets retain their APIs. TBIB source is MIT, with Apache-2.0 upstream icon sources as documented.
