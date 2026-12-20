plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.gms.google-services")
}
val rewardedAdUnitId = providers.gradleProperty("ADMOB_REWARDED_AD_UNIT_ID").orElse("").get()
val reportRewardedAdUnitId = providers.gradleProperty("ADMOB_REPORT_REWARDED_AD_UNIT_ID").orElse("").get()
val productionAdMobAppId = providers.gradleProperty("ADMOB_APP_ID").orElse("").get()
android {
    namespace = "com.lovematchai"
    compileSdk = 36
    defaultConfig { applicationId = "com.lovematchai"; minSdk = 24; targetSdk = 36; versionCode = 1; versionName = "1.0.0"; buildConfigField("String", "SUPABASE_URL", "\"https://isnltruaultbsvljhxsv.supabase.co\""); buildConfigField("String", "SUPABASE_PUBLISHABLE_KEY", "\"sb_publishable_r43hC4e_kmpHO677EGdzfg_Onwpf_K1\""); buildConfigField("String", "ADMOB_REWARDED_AD_UNIT_ID", "\"${rewardedAdUnitId}\""); buildConfigField("String", "ADMOB_REPORT_REWARDED_AD_UNIT_ID", "\"${reportRewardedAdUnitId}\"") }
    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = "ca-app-pub-3940256099942544~3347511713"
        }
        release {
            manifestPlaceholders["admobAppId"] = productionAdMobAppId
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
}
dependencies {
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
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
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
    }
}

tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    dependsOn("verifyReleaseAdMobConfiguration")
}
