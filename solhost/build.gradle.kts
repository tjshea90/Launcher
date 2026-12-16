plugins {
    id("com.android.application")
}

// HS11 (Tj, 2026-12-16: the hosted Solitaire's Recents card read "Settings Solitaire"; "Make it just called solitaire", then "Helper app"):
// a tiny second app, label "Solitaire", that holds the hosted Solitaire task when the launcher's switch "Keep Solitaire out of the unlocked launcher" is ON.
// Android titles a Recents card "<app label> <task label>" (just one when they are the same); the launcher's own app label must stay "Settings" (BT1f),
// so the task lives in this app, whose label IS "Solitaire". Signed with the same key as the launcher: the two talk through a signature permission only.
// Plain Android, no dependencies. Attached to the same Release by android.yml.
android {
    namespace = "com.tj.solitairehost"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.tj.solitairehost"
        minSdk = 29
        targetSdk = 28   // the launcher's own value (same tablet, same rules)
        versionCode = 2   // review 9: bump with every change to this app (an update over an older helper needs a higher code)
        versionName = "1.1"
    }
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
            isMinifyEnabled = false
            signingConfigs.findByName("sideload")?.let { signingConfig = it }
        }
        debug { signingConfigs.findByName("sideload")?.let { signingConfig = it } }
    }
    lint { abortOnError = false; xmlReport = true }   // xmlReport is read by tools/lint-newapi.sh --strict in android.yml
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
