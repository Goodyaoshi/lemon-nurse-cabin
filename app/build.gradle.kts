plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

/**
 * 版本号单一来源：CI 推 tag 时用 -PnurseVersionName / -PnurseVersionCode 注入，
 * 本地构建未传时回退到默认值，并按与 release.yml 相同的规则从 versionName 推导 versionCode
 * （major*1000000 + minor*10000 + patch*100），保证只增不减。
 */
val nurseVersionName = (findProperty("nurseVersionName") as String?)
    ?.takeIf { it.isNotBlank() }
    ?: "1.10.0"

val nurseVersionCode: Int = (findProperty("nurseVersionCode") as String?)?.toIntOrNull()
    ?: run {
        val parts = nurseVersionName.removePrefix("v").split('.')
        fun part(index: Int) =
            parts.getOrNull(index)?.takeWhile(Char::isDigit)?.toIntOrNull() ?: 0
        part(0) * 1_000_000 + part(1) * 10_000 + part(2) * 100
    }

android {
    namespace = "io.github.goodyaoshi.lemonnursecabin"
    compileSdk = 35

    sourceSets {
        getByName("main") {
            // 跨平台共享源码（模型 / 领域逻辑 / ViewModel / Compose 界面），与 desktop 模块共用同一份文件。
            java.srcDir("../shared/src/main/kotlin")
        }
    }

    defaultConfig {
        applicationId = "io.github.goodyaoshi.lemonnursecabin"
        minSdk = 26
        targetSdk = 34
        versionCode = nurseVersionCode
        versionName = nurseVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        // 正式签名：密钥信息通过 local.properties / CI Secrets 注入，绝不写进仓库。
        create("release") {
            val keystorePath = findProperty("nurseKeyStorePath") as String?
            if (keystorePath != null) {
                storeFile = file(keystorePath)
                storePassword = findProperty("nurseKeyStorePassword") as String?
                keyAlias = findProperty("nurseKeyAlias") as String?
                keyPassword = findProperty("nurseKeyPassword") as String?
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // 配了正式 keystore 用正式签名；CI 未配 Secrets 时回退 debug 签名，
            // 保证仍能产出可安装的 APK（仅用于内部试用，正式对外发布请配置签名）。
            signingConfig = if (findProperty("nurseKeyStorePath") != null) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
