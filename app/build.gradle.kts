plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.ngoprek.zura"
    // InnerTubeX's AAR is compiled against 37; targetSdk (runtime behaviour) stays 36.
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ngoprek.zura"
        minSdk = 26
        targetSdk = 36
        versionCode = 53
        versionName = "4.0.1"
        // This version's store changelog, shown as What's new when a release
        // goes out before the app's own notes for it are written.
        val changelog = rootProject.file("fastlane/metadata/android/en-US/changelogs/$versionCode.txt")
            .takeIf { it.exists() }?.readText(Charsets.UTF_8).orEmpty().replace("\r", "").trim()
        buildConfigField("String", "CHANGELOG", "\"" + changelog.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // scripts/build-zura.sh provisions this development key outside the source tree.
    signingConfigs.getByName("debug") {
        val localKey = gradle.gradleUserHomeDir.resolve("zura-debug.keystore")
        val credential = File(localKey.path + ".pass")
        if (localKey.isFile && credential.isFile) {
            storeFile = localKey
            storePassword = credential.readText().trim()
            keyPassword = storePassword
        }
    }

    val releaseKey = gradle.gradleUserHomeDir.resolve("zura-release.keystore")
    val releaseCredential = File(releaseKey.path + ".pass")
    if (releaseKey.isFile && releaseCredential.isFile) {
        signingConfigs.create("zuraLocal") {
            storeFile = releaseKey
            storePassword = releaseCredential.readText().trim()
            keyAlias = "zura"
            keyPassword = storePassword
        }
    }
    val unsignedRelease = providers.gradleProperty("unsignedRelease").map { it.toBoolean() }.getOrElse(false)

    buildTypes {
        release {
            // Shrinking only: nothing renamed or optimized (see proguard-rules.pro),
            // because stream resolution reaches NewPipe, Rhino, Ktor and others by
            // reflection. Unused library code and resources go.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = if (unsignedRelease) null else signingConfigs.findByName("zuraLocal")
        }
    }

    // One APK per processor type, so each is a third of the size, plus one
    // that runs anywhere. Optional -PabiFilter=arm64-v8a narrows local builds.
    val requestedAbis = providers.gradleProperty("abiFilter").orNull
        ?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.takeIf { it.isNotEmpty() }
    splits {
        abi {
            isEnable = !providers.gradleProperty("universalOnly").map { it.toBoolean() }.getOrElse(false)
            reset()
            if (requestedAbis != null) {
                include(*requestedAbis.toTypedArray())
                isUniversalApk = false
            } else {
                include("arm64-v8a", "armeabi-v7a", "x86_64")
                isUniversalApk = true
            }
        }
    }
    // Telegram as a music source runs on TDLib, built from pinned sources by
    // third_party/tdlib/build-android.sh into third_party/tdlib/out (not checked in; CI builds and
    // caches it, see .github/workflows/tdlib.yml). TDLib's own JsonClient.java, which the library
    // binds to, is checked in beside the script. Without the libraries the app still builds for
    // tests and local runs, with Telegram unavailable; an APK that ships can't (see below).
    sourceSets["main"].java.directories.add(rootProject.file("third_party/tdlib/java").path)
    sourceSets["main"].jniLibs.directories.add(rootProject.file("third_party/tdlib/out/jniLibs").path)
    // No encrypted dependency report in the APK: only Google can read it, and
    // F-Droid-style repositories (IzzyOnDroid) flag it.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // The recorded service answers the tests read live with the code they came from, in :core.
    sourceSets["test"].resources.directories.add(rootProject.file("core/src/test/resources").path)
    testOptions {
        // Lets JVM tests run code that logs through android.util.Log.
        unitTests.isReturnDefaultValues = true
        // Robolectric tests (the media library) read the merged manifest and resources.
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            // Robolectric 4.17 on JDK 21 accesses jdk.internal.access.SharedSecrets under API 36/37.
            it.jvmArgs("--add-exports=java.base/jdk.internal.access=ALL-UNNAMED")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // ---- Compose (Material 3) ----
    val composeBom = platform("androidx.compose:compose-bom:2026.09.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    // Material 3 1.5.0 stabilizes Material 3 Expressive APIs on compileSdk 37.0.
    implementation("androidx.compose.material3:material3:1.5.0")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.animation:animation")
    // Full Material 3 color schemes from one seed color: accent picker and
    // artwork-tinted themes. Also quantizes artwork into a seed.
    implementation("com.materialkolor:material-kolor:4.1.1")
    // Frosted glass behind the floating nav bar and mini player.
    implementation("dev.chrisbanes.haze:haze:1.7.3")
    // Apple-style Liquid Glass (lens refraction, highlights) on Android 13+.
    implementation("io.github.kyant0:backdrop:2.0.1")
    implementation("androidx.activity:activity-compose:1.13.1")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
    implementation("androidx.core:core-ktx:1.20.0")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Services, library, settings and the player service, shared with the watch app.
    implementation(project(":core"))

    // ---- QR codes: the Listen together invite and the TV's sign-in code, drawn and read. No Android parts. ----
    implementation("com.google.zxing:core:3.5.4")
    // ---- The camera for scanning a QR code in the app (no Google services). ----
    implementation("androidx.camera:camera-camera2:1.7.0")
    implementation("androidx.camera:camera-lifecycle:1.7.0")
    implementation("androidx.camera:camera-view:1.7.0")

    // ---- Images ----
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")
    // Artist signatures that come as SVG are drawn from the vector, crisp at any size.
    implementation("io.coil-kt.coil3:coil-svg:3.6.3")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.17")
    testImplementation("androidx.test:core:1.7.0")
    testImplementation("io.coil-kt.coil3:coil-test:3.6.3")
    // Rendering screens to images in unit tests, to check layouts.
    testImplementation(composeBom)
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
}





/*
 * An APK that ships has TDLib in it: a release package (and, on CI or with -PrequireTdlib=true,
 * any package) fails when a library is missing instead of going out without Telegram. Unit tests,
 * lint and local debug builds don't need them.
 */
val tdlibAbis = providers.gradleProperty("abiFilter").orNull
    ?.split(",")
    ?.map { it.trim() }
    ?.filter { it.isNotEmpty() }
    ?.takeIf { it.isNotEmpty() }
    ?: listOf("arm64-v8a", "armeabi-v7a", "x86_64")
val requireTdlibEverywhere = providers.gradleProperty("requireTdlib").map { it.toBoolean() }.getOrElse(false) ||
    providers.environmentVariable("CI").map { it == "true" }.getOrElse(false)
val checkTdlib = tasks.register("checkTdlibLibraries") {
    val dir = rootProject.file("third_party/tdlib/out/jniLibs")
    doLast {
        val missing = tdlibAbis.filterNot { dir.resolve("$it/libtdjsonjava.so").isFile }
        if (missing.isNotEmpty()) throw GradleException(
            "TDLib isn't built for ${missing.joinToString()}: run third_party/tdlib/build-android.sh " +
                "(see third_party/tdlib/README.md). An APK without it would have no Telegram."
        )
    }
}
// The tasks that write an APK or a bundle, nothing that unit tests or lint run.
val packagingTasks = setOf("packageRelease", "packageReleaseBundle") +
    (if (requireTdlibEverywhere) setOf("packageDebug", "packageDebugBundle") else emptySet())
tasks.matching { it.name in packagingTasks }.configureEach { dependsOn(checkTdlib) }
