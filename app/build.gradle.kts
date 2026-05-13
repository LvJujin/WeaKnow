import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    signingConfigs {
        getByName("debug") {
            storeFile = file("keystore/ljj.jks")
            storePassword = "31415926535ljj"
            keyAlias = "ljj"
            keyPassword = "31415926535ljj"
        }
    }
    namespace = "me.ljj.weaknow"
    //noinspection GradleDependency
    compileSdk = 35

    defaultConfig {
        applicationId = "me.ljj.weaknow"
        minSdk = 26
        //noinspection OldTargetApi
        targetSdk = 35
        versionCode = 1
        val stringsContent = File(project.rootDir, "app/src/main/res/values/strings.xml").readText()
        val versionRegex = Regex("<string name=\"app_version_name\">(.*?)</string>")
        val versionMatch = versionRegex.find(stringsContent)
        val versionNameFromStrings = versionMatch?.groups?.get(1)?.value ?: "未知版本"
        versionName = versionNameFromStrings
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val props = Properties()
        val propsFile = rootProject.file("local.properties")
        if (propsFile.exists()) props.load(propsFile.inputStream())
        manifestPlaceholders["AMAP_ANDROID_API_KEY"] = props.getProperty("AMAP_ANDROID_API_KEY", "")
        // 从local.properties文件中读取敏感信息
        buildConfigField("String", "CERT_SHA1", "\"${props.getProperty("CERT_SHA1", "")}\"")
        buildConfigField("String", "QWEATHER_WEB_API_KEY", "\"${props.getProperty("QWEATHER_WEB_API_KEY", "")}\"")
        buildConfigField("String", "AMAP_WEB_API_KEY", "\"${props.getProperty("AMAP_WEB_API_KEY", "")}\"")
        ndk {
            abiFilters += listOf("armeabi", "armeabi-v7a", "arm64-v8a", "x86", "x86_64")
        }
    }

    applicationVariants.all {
        outputs.all {
            val stringsContent = File(project.rootDir, "app/src/main/res/values/strings.xml").readText()
            val systemLanguage = System.getProperty("user.language") ?: "zh"
            val appNameKey = if (systemLanguage.startsWith("zh")) {
                "app_name_zh"
            } else {
                "app_name_en"
            }
            val appNameRegex = Regex("<string name=\"$appNameKey\">(.*?)</string>")
            val appNameMatch = appNameRegex.find(stringsContent)
            val appName = appNameMatch?.groups?.get(1)?.value ?: "知风雨"
            val versionRegex = Regex("<string name=\"app_version_name\">(.*?)</string>")
            val versionMatch = versionRegex.find(stringsContent)
            val appVersionName = versionMatch?.groups?.get(1)?.value ?: "未知版本"
            val output = this as com.android.build.gradle.internal.api.BaseVariantOutputImpl
            output.outputFileName = "${appName}-${appVersionName}.apk"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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

    lint {
        disable.add("NullSafeMutableLiveData")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.constraintlayout.compose)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.material.icons.core)
    implementation(libs.material.icons.extended)
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)
    implementation(libs.xdmap.location.search)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.koin.android)
    implementation(libs.lottie.compose)
    ksp(libs.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockito.core)
    testImplementation(kotlin("test"))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}