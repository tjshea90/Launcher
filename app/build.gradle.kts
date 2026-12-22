plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.protobuf")
}

// DE2 (Tj, 2026-12-02: "try it in the emulator and see if it helps"): EXPERIMENT SWITCHES for MEASURING, never defaults.
// `-Pexp=trim,r8s` (or the env var ORG_GRADLE_PROJECT_exp, which emulator.yml's `exp` input sets) turns them on. With NO property
// the build is exactly what it was: tools/MIRROR_MAIN is on, so a changed default would be on `main` within seconds. Results: research/DE2_*.md.
//   trim = no kotlinx-coroutines (they arrive via androidx.lifecycle-common 2.6.2; nothing of ours uses them) + packaging leftovers out
//   r8s  = R8 shrink only (no renaming, no optimising) + resource shrinking     r8f = R8 full (shrink + optimise + rename) + resource shrinking
//   loc  = only the English and Spanish translations (the second tablet is Spanish)
//   dbg  = the release build gets android:debuggable="true" from a manifest overlay, ONLY so the emulator scenario can drive the minified code (never ship it)
//   aosp = with r8s / r8f also use the AOSP Launcher3 keep rules (launcher3/proguard.flags: property animators by name, fragment constructors, ResourceBasedOverride, no renaming of com.android.launcher3.**).
//          r8f WITHOUT aosp is the stress test (everything renamed); r8f,aosp is the candidate that could ship.
val exp: Set<String> = ((findProperty("exp") as String?) ?: "").split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
val expR8 = "r8s" in exp || "r8f" in exp

android {
    // Resource namespace stays com.android.launcher3 (the AOSP code imports com.android.launcher3.R);
    // the installed package is com.tj.launcher (applicationId below), so it can sit beside the stock launcher.
    namespace = "com.android.launcher3"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.tj.launcher"
        // Android 10 (API 29) Go edition is the target device (BRIEF.md). targetSdk is 28 (AOSP value), below the
        // runtime so no newer-Android compatibility behaviour is silently assumed; revisit if
        // the app is ever to run on a newer phone.
        minSdk = 29
        targetSdk = 28   // AOSP Launcher3 Go value; <=28 lets the kill switch toggle Wi-Fi/Bluetooth (BRIEF.md)
        versionCode = 82
        versionName = "0.9.43"
        // GO1 (research switch, OFF unless -Pexp names "pw"): draw the app drawer's icons once, hidden, after the apps are bound,
        // so its first open in a new process does not pay for it (tools/gb_section.sh, research/GO1_GO_EMULATOR_AB_2026-12-15.md).
        buildConfigField("boolean", "GO1_PREWARM", ("pw" in exp).toString())
        // GO1 (research switch, OFF unless -Pexp names "pw2"): render the drawer's list ONCE, really drawn, into an off-screen buffer after the apps are
        // bound, so the GPU work of its first open (shader programs, icon textures, all shared by the app's one render thread) is done ahead of time.
        buildConfigField("boolean", "GO1_PREWARM_RT", ("pw2" in exp).toString())
    }

    // The keystore is NOT in git (BRIEF.md). Signing is wired only when the file exists, so
    // tests, lint and debug builds work in any fresh container; a release build without it
    // is refused by tools/ensure-build-env.sh --release and by android.yml's gate, never
    // silently produced as an unsigned APK that looks installable.
    val ks = file("sideload.jks")
    if (ks.exists()) {
        signingConfigs.create("sideload") {
            storeFile = ks
            storePassword = "launcher"
            keyAlias = "launcher"
            keyPassword = "launcher"
        }
    }

    buildTypes {
        release {
            // Go edition: small APK and low RAM matter. R8 shrinks code and resources.
            // R8 off for now: a minifier-only crash on the real tablet is a failure class we cannot test here, and 1.3 GB free is plenty for a ~10 MB APK. Revisit with an emulator run on the minified build.
            isMinifyEnabled = expR8        // DE2: false unless -Pexp=r8s|r8f (a measuring switch, never a default)
            isShrinkResources = expR8
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (expR8) proguardFiles("proguard-exp.pro")
            if (expR8 && "aosp" in exp) proguardFiles("../launcher3/proguard.flags")
            if ("r8s" in exp) proguardFiles("proguard-exp-shrinkonly.pro")
            signingConfigs.findByName("sideload")?.let { signingConfig = it }
        }
        debug {
            // Same key as release when present, so a debug install can never block a later
            // release install over a certificate mismatch.
            signingConfigs.findByName("sideload")?.let { signingConfig = it }
            // DE2: with -Pexp=r8s|r8f the DEBUG build is minified too (still debuggable), so the emulator scenario can run on "the code after R8"
            if (expR8) {
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro", "proguard-exp.pro")
                if ("aosp" in exp) proguardFiles("../launcher3/proguard.flags")
                if ("r8s" in exp) proguardFiles("proguard-exp-shrinkonly.pro")
            }
        }
    }

    sourceSets {
        getByName("main") {
            // AOSP Launcher3 Go flavor: src + src_ui_overrides + go/src, resources res + go/res (go wins), plugin API sources
            java.srcDirs("../launcher3/src", "../launcher3/src_ui_overrides", "../launcher3/go/src",
                "../launcher3/src_plugins", "../launcher3/plugin_core_src",
                "../wallpaperpicker/src")   // AO1b: the AOSP wallpaper picker (android-10.0.0_r9) without "My photos"; see wallpaperpicker/PATCHES.md
            res.srcDirs("../launcher3/res", "../wallpaperpicker/res")
            (this as org.gradle.api.plugins.ExtensionAware).extensions.getByName("proto")
                .let { (it as org.gradle.api.file.SourceDirectorySet).srcDir("../launcher3/protos").srcDir("../launcher3/proto_overrides") }
        }
    }

    // Go resource overrides must OVERLAY the base resources by name (AAPT2 rejects duplicates within one source set),
    // so they live in the build-type source sets, which rank above main.
    sourceSets {
        getByName("debug") { res.srcDirs("../launcher3/go/res") }
        getByName("release") {
            res.srcDirs("../launcher3/go/res")
            // DE2: -Pexp=...,dbg makes the MINIFIED release build debuggable through the manifest (see exp-debuggable/AndroidManifest.xml); off by default
            if ("dbg" in exp) manifest.srcFile("exp-debuggable/AndroidManifest.xml")
        }
    }

    buildFeatures { buildConfig = true }   // Launcher3 reads BuildConfig.APPLICATION_ID (authority = com.tj.launcher.settings)

    // DE2 switches (see the top of this file): off unless -Pexp names them.
    if ("loc" in exp) androidResources { localeFilters += setOf("en", "es") }
    if ("trim" in exp) packaging { resources { excludes += setOf("/DebugProbesKt.bin", "/kotlin/**", "/kotlin-tooling-metadata.json", "/META-INF/*.version") } }

    lint {
        abortOnError = false   // AOSP Launcher3 code has many upstream lint findings; our own code is checked by tests (revisit)
        xmlReport = true       // DT1 F4: tools/lint-newapi.sh --strict reads this report in android.yml (AGP writes it by default today; written out so an upgrade cannot drop it in silence)
        warningsAsErrors = false
        // Pinned toolchain (BRIEF.md): upgrades are deliberate, not lint-driven.
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
        // Play Store rule only: this app is sideloaded onto a fixed Android 10 device, never
        // published, and targetSdk 28 is deliberate (BRIEF.md). Remove if that ever changes.
        disable += "ExpiredTargetSdkVersion"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions { unitTests { isReturnDefaultValues = true } }
}

kotlin {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

// DE2 switch "trim": kotlinx-coroutines only ride in on androidx.lifecycle-common 2.6.2 (dependencyInsight 2026-12-02); no code of ours loads them.
// (only the app's own class paths, never the Kotlin compiler's)
if ("trim" in exp) configurations.matching { it.name.endsWith("RuntimeClasspath") || it.name.endsWith("CompileClasspath") }.configureEach { exclude(group = "org.jetbrains.kotlinx") }

protobuf {
    protoc { artifact = "com.google.protobuf:protoc:3.0.0-alpha-3" }
    generateProtoTasks {
        all().forEach { task ->
            task.builtins {
                create("javanano") {
                    option("java_package=launcher_log_extension.proto|com.android.launcher3.userevent.nano")
                    option("java_package=launcher_log.proto|com.android.launcher3.userevent.nano")
                    option("java_package=launcher_dump.proto|com.android.launcher3.model.nano")
                    option("enum_style=java")
                }
            }
        }
    }
}

dependencies {
    implementation(project(":iconloaderlib"))
    implementation("androidx.dynamicanimation:dynamicanimation:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.preference:preference:1.1.1")
    implementation("com.google.protobuf.nano:protobuf-javanano:3.0.0-alpha-7")
    // Deliberately nothing but the Kotlin stdlib (added by the plugin): a Go launcher must stay
    // small and light on RAM, and the UI toolkit is an OPEN decision (BRIEF.md). Add a
    // dependency only with a reason written in BRIEF.md.
    testImplementation("junit:junit:4.13.2")
}
