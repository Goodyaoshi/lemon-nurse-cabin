import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

/**
 * 桌面版（Windows）版本号：与 Android 共用 CI 注入的 -PnurseVersionName。
 * MSI 的 packageVersion 只接受 x.y.z 三段纯数字，非法值回退到默认版本。
 */
val nurseVersionName = (findProperty("nurseVersionName") as String?)
    ?.takeIf { it.matches(Regex("^[0-9]+\\.[0-9]+\\.[0-9]+$")) }
    ?: "1.10.0"

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
    sourceSets {
        main {
            kotlin {
                // 直接复用跨平台共享源码（模型、领域逻辑、ViewModel 与全部 Compose 界面）。
                // Android 专属实现（Room、SharedPreferences、Activity 等）留在 app 模块，
                // 由 desktop 源码集提供同包同名替代实现。
                srcDir("../shared/src/main/kotlin")
            }
            resources.srcDir("../app/src/main/assets")
        }
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(libs.compose.desktop.material3)
    implementation(libs.compose.desktop.material.icons.extended)
    implementation(libs.compose.desktop.lifecycle.viewmodel)
    implementation(libs.compose.desktop.lifecycle.runtime)
    implementation(libs.compose.desktop.navigation)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.swing)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

compose.desktop {
    application {
        mainClass = "io.github.goodyaoshi.lemonnursecabin.MainKt"

        // 把版本号注入运行 JVM，供「检查更新」对比当前版本使用（与 APK / MSI 版本同源）。
        jvmArgs += listOf("-Dlemonnursecabin.version=$nurseVersionName")

        // 无 GPU/虚拟显示器的 CI 环境走查时传 -PsoftwareRender 强制 Skiko 软件渲染；
        // 正常发布与日常运行不带此参数，仍走硬件加速。
        if (project.hasProperty("softwareRender")) {
            jvmArgs += listOf("-Dskiko.renderApi=SOFTWARE")
        }

        // 发布版不做 ProGuard 混淆/裁剪：桌面端体积本身可控，
        // 且插件内置的 ProGuard 7.2.2 对较新 JDK 的类文件支持不佳，关闭后打包更稳定。
        buildTypes.release.proguard {
            isEnabled.set(false)
        }

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "LemonNurseCabin"
            packageVersion = nurseVersionName
            // 注意：jpackage 生成的 MSI 使用系统代码页写入安装信息，中文元数据在 en-US 构建机上
            // 会触发 WiX light.exe 311（编码）错误，因此安装包元数据统一用 ASCII，应用内界面仍为中文。
            description = "Lemon Nurse Cabin - nursing exam practice and mock tests for Windows"
            copyright = "Copyright (c) 2026 Goodyaoshi"
            vendor = "Goodyaoshi"

            // 精简运行时：仅保留 Compose/Skiko 与协程实际用到的 JDK 模块（与 suggestRuntimeModules 的建议一致），
            // 相比打包完整 JDK 可把安装包体积缩小一大半。
            modules("java.instrument", "jdk.unsupported", "java.logging")

            windows {
                iconFile.set(project.file("src/main/resources/icon.ico"))
                menuGroup = "LemonNurseCabin"
                shortcut = true
                perUserInstall = true
                dirChooser = true
                // 固定升级 GUID，后续版本可覆盖安装并保留用户数据。
                upgradeUuid = "fbdecb38-add1-4660-9ee6-30ac6d743e42"
            }
        }
    }
}

