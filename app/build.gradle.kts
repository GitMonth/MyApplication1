plugins {
    alias(libs.plugins.android.application)

}

android {
    namespace = "com.example.myapplication1"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.myapplication1"
        minSdk = 16
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    // Room数据库（SQLite封装，简化本地存储）
    implementation("androidx.room:room-runtime:2.6.1")
    annotationProcessor("androidx.room:room-compiler:2.6.1")
}
android {
    // 其他配置（namespace、compileSdk等）保持不变

    // 👇 正确的Kotlin DSL格式的ViewBinding配置
    buildFeatures {
        viewBinding = true // 注意是“=”赋值，不是Groovy的空格
    }
    // 👆 结束

    // 其他配置（buildTypes、compileOptions等）保持不变
}