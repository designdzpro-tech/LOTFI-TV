plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.lotfi.tv"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.lotfi.tv"
        minSdk = 21
        targetSdk = 34

        // الإصدار الجديد
        versionCode = 2
        versionName = "1.0.1"
    }

    // اسم ملف APK
    applicationVariants.all {
        outputs.all {
            val output =
                this as com.android.build.gradle.internal.api.BaseVariantOutputImpl

            output.outputFileName = "LOTFI-TV-v1.0.1.apk"
        }
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")

    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))

    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // مشغل الفيديو
    implementation("androidx.media3:media3-exoplayer:1.2.1")
    implementation("androidx.media3:media3-ui:1.2.1")

    // دعم البث المباشر HLS
    implementation("androidx.media3:media3-exoplayer-hls:1.2.1")

    // جلسات التشغيل والصوت في الخلفية
    implementation("androidx.media3:media3-session:1.2.1")

    // المشاركة مع أجهزة التلفاز المتوافقة
    implementation("androidx.media3:media3-cast:1.2.1")
}
