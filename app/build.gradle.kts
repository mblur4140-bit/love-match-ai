plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.gms.google-services")
}
val rewardedAdUnitId = providers.gradleProperty("ADMOB_REWARDED_AD_UNIT_ID").orElse("").get()
val reportRewardedAdUnitId = providers.gradleProperty("ADMOB_REPORT_REWARDED_AD_UNIT_ID").orElse("").get()
val productionAdMobAppId = providers.gradleProperty("ADMOB_APP_ID").orElse("").get()
val releaseStoreFilePath = providers.gradleProperty("RELEASE_STORE_FILE").orElse(System.getenv("RELEASE_STORE_FILE") ?: "").get()
val releaseStorePassword = providers.gradleProperty("RELEASE_STORE_PASSWORD").orElse(System.getenv("RELEASE_STORE_PASSWORD") ?: "").get()
val releaseKeyAlias = providers.gradleProperty("RELEASE_KEY_ALIAS").orElse(System.getenv("RELEASE_KEY_ALIAS") ?: "").get()
val releaseKeyPassword = providers.gradleProperty("RELEASE_KEY_PASSWORD").orElse(System.getenv("RELEASE_KEY_PASSWORD") ?: "").get()
val buildCommit = System.getenv("GITHUB_SHA") ?: "local"
val buildBranch = System.getenv("GITHUB_REF_NAME") ?: "local"
android {
    namespace = "com.lovematchai"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.lovematchai"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1.0"
        buildConfigField("String", "BUILD_COMMIT", "\"$buildCommit\"")
        buildConfigField("String", "BUILD_BRANCH", "\"$buildBranch\"")
        buildConfigField("String", "SUPABASE_URL", "\"https://isnltruaultbsvljhxsv.supabase.co\"")
        buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"sb_publishable_r43hC4e_kmpHO677EGdzfg_Onwpf_K1\"")
        buildConfigField("String", "ADMOB_REWARDED_AD_UNIT_ID", "\"$rewardedAdUnitId\"")
        buildConfigField("String", "ADMOB_REPORT_REWARDED_AD_UNIT_ID", "\"$reportRewardedAdUnitId\"")
    }
    signingConfigs {
        create("release") {
            if (releaseStoreFilePath.isNotBlank()) storeFile = file(releaseStoreFilePath)
            storePassword = releaseStorePassword
            keyAlias = releaseKeyAlias
            keyPassword = releaseKeyPassword
        }
    }
    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            manifestPlaceholders["admobAppId"] = productionAdMobAppId
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { isCoreLibraryDesugaringEnabled = true; sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
// Pin the Android variant as well: some transitive AndroidX metadata can otherwise
// select lifecycle-runtime-compose-android 2.11.x despite the 2.8.7 API dependency.
configurations.configureEach {
    resolutionStrategy.force(
        "androidx.lifecycle:lifecycle-runtime-compose:2.8.7",
        "androidx.lifecycle:lifecycle-runtime-compose-android:2.8.7"
    )
}

dependencies {
    implementation(platform("io.github.jan-tennert.supabase:bom:3.9.0"))
    implementation("io.github.jan-tennert.supabase:realtime-kt")
    implementation("io.ktor:ktor-client-android:3.4.3")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.5")
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.exifinterface:exifinterface:1.3.7")
    implementation("com.android.installreferrer:installreferrer:2.2")
    implementation("com.google.android.gms:play-services-ads:25.6.0")
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-messaging")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-process:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}

tasks.register("verifyReleaseAdMobConfiguration") {
    doLast {
        check(productionAdMobAppId.matches(Regex("^ca-app-pub-[0-9]+~[0-9]+$"))) {
            "Release build requires a valid ADMOB_APP_ID Gradle property."
        }
        check(rewardedAdUnitId.matches(Regex("^ca-app-pub-[0-9]+/[0-9]+$"))) {
            "Release build requires a valid ADMOB_REWARDED_AD_UNIT_ID Gradle property."
        }
        check(reportRewardedAdUnitId.matches(Regex("^ca-app-pub-[0-9]+/[0-9]+$"))) {
            "Release build requires a valid ADMOB_REPORT_REWARDED_AD_UNIT_ID Gradle property."
        }
        check(releaseStoreFilePath.isNotBlank() && file(releaseStoreFilePath).isFile) {
            "Release build requires RELEASE_STORE_FILE pointing to the publisher's upload keystore."
        }
        check(releaseStorePassword.isNotBlank() && releaseKeyAlias.isNotBlank() && releaseKeyPassword.isNotBlank()) {
            "Release build requires RELEASE_STORE_PASSWORD, RELEASE_KEY_ALIAS and RELEASE_KEY_PASSWORD."
        }
    }
}

tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    dependsOn("verifyReleaseAdMobConfiguration")
}



// Surface only explicitly tagged synthetic report audit markers from unit-test output.
// Production app, user records, and other tests' standard streams are unchanged.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    addTestOutputListener(org.gradle.api.tasks.testing.TestOutputListener { _, event ->
        event.message.lineSequence().filter {
            it.startsWith("NBTI_AUDIT_V1|") || it.startsWith("ADHD_AUDIT_V1|") || it.startsWith("PSY_AUDIT_V1|") || it.startsWith("MOOD_AUDIT_V1|") || it.startsWith("TRIAL_NARRATIVE_AUDIT_V1|")
        }.forEach {
            logger.lifecycle(it)
        }
    })
}
