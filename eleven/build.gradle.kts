plugins {
    id("com.android.application")
}

// Eleven, the LineageOS music app, vendored from branch lineage-17.1 (see UPSTREAM.md; TASKS BV1; plan in research/ELEVEN_PORT_2026-11-11.md).
// Its own APK (package org.lineageos.eleven, so it shows up in the custom drawer like any app), signed with the launcher's key and attached to the same
// Release as the Launcher APK. Look and function are upstream's, EXCEPT that it never loads or shows album art (CHANGES.md; guard test in src/test).
android {
    namespace = "org.lineageos.eleven"
    if (project.hasProperty("elevenUi")) {
        sourceSets.getByName("test").java.srcDir("src/uiTest/java")
    }
    compileSdk = 36

    defaultConfig {
        applicationId = "org.lineageos.eleven"
        minSdk = 28        // upstream's value (Android 9); the tablet runs Android 10
        targetSdk = 30     // upstream's value; on the tablet (API 29) it behaves exactly like 29
        versionCode = 404  // upstream was 401; raised for every change of this module (DH1: 402, DJ1: 403, AH9: 404), or the tablet refuses the update
        versionName = "4.0.1-launcher3"
    }

    // Same key as the launcher and the phone guide (BRIEF.md): wired only when the keystore exists, so tests and lint work in any container.
    val ks = file("../app/sideload.jks")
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
            // R8 off, like the launcher: a minifier-only crash on the real tablet cannot be tested here.
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard.cfg")
            signingConfigs.findByName("sideload")?.let { signingConfig = it }
        }
        debug {
            // Upstream's debug build adds the suffix ".dev"; here debug and release are the SAME package (org.lineageos.eleven), so the emulator tests the real app.
            signingConfigs.findByName("sideload")?.let { signingConfig = it }
        }
    }

    buildFeatures {
        aidl = true          // IElevenService.aidl, MusicPlaybackTrack.aidl (src/main/aidl)
        buildConfig = true   // upstream's Gradle build generated BuildConfig by default; AGP 8 does not
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += setOf("META-INF/LICENSE.txt", "META-INF/LICENSE-FIREBASE.txt", "META-INF/NOTICE.txt", ".readme")
        }
    }

    lint {
        abortOnError = false
        xmlReport = true   // DT1 F4: read by tools/lint-newapi.sh --strict in android.yml
        warningsAsErrors = false
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "ExpiredTargetSdkVersion", "OldTargetApi")
        disable += setOf("MissingTranslation", "ExtraTranslation")   // as upstream
    }

    testOptions {
        unitTests {
            isReturnDefaultValues = true
            // DH1: the Robolectric UI tests (src/uiTest) need the module's resources; switched on only with -PelevenUi=true, so the normal build / ship.sh / CI see no change.
            isIncludeAndroidResources = project.hasProperty("elevenUi")
            all {
                // NoAlbumArtGuardTest and MusicIdentityTest read this module's sources, resources and manifest from disk: they are INPUTS of the test task
                // (without this, Gradle calls the task up to date after a change that only touches a resource, and the guard never looks at it).
                it.inputs.dir("src/main").withPropertyName("moduleSources")
                it.inputs.file("build.gradle.kts").withPropertyName("moduleBuildFile")
            }
        }
    }
}

dependencies {
    // Upstream's dependency list, versions unchanged (look and function "exactly as coded").
    implementation("androidx.appcompat:appcompat:1.4.0")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.palette:palette:1.0.0")
    implementation("androidx.preference:preference:1.1.1")
    implementation("androidx.recyclerview:recyclerview:1.2.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.2")
    implementation("com.google.android.material:material:1.4.0")
    testImplementation("junit:junit:4.13.2")
    // DH1 (Tj 2026-12-02, music app playlist crash): Robolectric runs the real fragments / dialogs on the JVM (src/uiTest). OPT-IN, test-only, music app only:
    //   bash tools/gradle.sh :eleven:testDebugUnitTest -PelevenUi=true
    // It downloads Android jars (~300 MB) from Maven Central, which can answer HTTP 429: see eleven/CHANGES.md section 6 for the offline way. Never part of the default test run.
    if (project.hasProperty("elevenUi")) {
        testImplementation("org.robolectric:robolectric:4.14.1")
        testImplementation("androidx.test:core:1.6.1")
        testImplementation("androidx.test.ext:junit:1.2.1")
    }
}
