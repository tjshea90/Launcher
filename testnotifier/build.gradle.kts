plugins {
    id("com.android.application")
}

// CI-ONLY test helper for the emulator check (AB3, Tj 2026-11-05: "never show notifications from apps opened in the quickstep launcher"). An app that posts ONE notification every time it is opened, so the
// scenario can prove which apps' notifications the custom launcher shows. Two flavours: "quick" (com.tj.testnotifier = the app Tj opens in Quickstep) and "ctl" (com.tj.testnotifier.ctl = an app only the
// custom launcher opened, whose notification must stay). Built only by emulator.yml; never signed, never attached to a Release, no permissions.
android {
    namespace = "com.tj.testnotifier"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.tj.testnotifier"
        minSdk = 29
        targetSdk = 29
        versionCode = 1
        versionName = "1.0"
    }
    flavorDimensions += "role"
    productFlavors {
        create("quick") {
            dimension = "role"
            manifestPlaceholders["appLabel"] = "Notifier quick"
        }
        create("ctl") {
            dimension = "role"
            applicationIdSuffix = ".ctl"
            manifestPlaceholders["appLabel"] = "Notifier ctl"
        }
        create("board") {   // SB1 (section sb): the stand-in for Solitaire (src/board)
            dimension = "role"
            applicationIdSuffix = ".board"
            manifestPlaceholders["appLabel"] = "Test board"
        }
        create("soli") {   // SO1 (section so): a stand-in for Solitaire that logs every step of its start (src/soli)
            dimension = "role"
            applicationIdSuffix = ".soli"
            manifestPlaceholders["appLabel"] = "Solitaire"
        }
        create("mail") {   // SO2 (section so): an app like Outlook: its notifications arrive in the background (MailReceiver); nothing of Outlook is in it
            dimension = "role"
            applicationIdSuffix = ".mail"
            manifestPlaceholders["appLabel"] = "Test mail"
        }
        create("lm") {   // SO1 (section so): an app the clean-up always keeps, with a permanent notification (LinkMeter's place; nothing of LinkMeter is in it)
            dimension = "role"
            applicationId = "com.tj.linkmeter"
            manifestPlaceholders["appLabel"] = "LinkMeter"
        }
    }
    lint { abortOnError = false }
}
