plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    id("com.google.gms.google-services")
    id("com.google.protobuf") version "0.9.4"
}

android {
    namespace = "com.crayon.wisl"
    compileSdk = 35

    // Play Store 출시할 때 필요함 지우면 안됨
//    signingConfigs {
//        create("release") {
//            // local.properties에서 먼저 읽고, 없으면 gradle.properties에서 읽기
//            val storeFilePath = providers.gradleProperty("MYAPP_STORE_FILE")
//                .orElse(project.findProperty("MYAPP_STORE_FILE")?.toString() ?: "")
//                .get()
//
//            // 키스토어 파일이 실제로 존재하는 경우에만 설정
//            if (storeFilePath.isNotEmpty()) {
//                val keyFile = file(storeFilePath)
//                if (keyFile.exists()) {
//                    storeFile = keyFile
//                    storePassword = providers.gradleProperty("MYAPP_STORE_PASSWORD").get()
//                    keyAlias = providers.gradleProperty("MYAPP_KEY_ALIAS").get()
//                    keyPassword = providers.gradleProperty("MYAPP_KEY_PASSWORD").get()
//
//                    enableV1Signing = true
//                    enableV2Signing = true
//                    enableV3Signing = true
//                } else {
//                    logger.warn("Keystore file not found: $storeFilePath")
//                    logger.warn("Release build will use debug signing")
//                }
//            } else {
//                logger.warn("MYAPP_STORE_FILE not configured in local.properties")
//                logger.warn("Release build will use debug signing")
//            }
//        }
//    }

    packaging {
        resources.excludes += setOf(
            "META-INF/INDEX.LIST", "META-INF/DEPENDENCIES",
            "META-INF/**.kotlin_module"
        )
    }

    defaultConfig {
        applicationId = "com.crayon.wisl"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // GOOGLE_CLIENT_ID 설정
        val googleClientId = providers.gradleProperty("GOOGLE_CLIENT_ID")
            .orElse(System.getenv("GOOGLE_CLIENT_ID") ?: "")
            .get()

        if (googleClientId.isBlank()) {
            throw GradleException(
                "GOOGLE_CLIENT_ID가 설정되어 있지 않습니다.\n" +
                        "local.properties 또는 gradle.properties에 추가하세요."
            )
        }
        buildConfigField("String", "GOOGLE_CLIENT_ID", "\"$googleClientId\"")

//        buildConfigField("String", "CHAT_GRPC_HOST", "\"http://prod-gateway-85395-112047478-b7d341225bc4.kr.lb.naverncp.com\"")
//        buildConfigField("int", "CHAT_GRPC_PORT", "9090")
//        buildConfigField("boolean", "CHAT_GRPC_TLS", "false")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Release도 Debug 키 사용 (개발/테스트용)
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
        viewBinding = true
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
    implementation(libs.androidx.material3)
    implementation(libs.firebase.messaging.ktx)
    implementation(libs.androidx.datastore.core)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.compose.ui)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Desugaring for java.time API on API < 26
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

    // Navigation Compose
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
    ksp(libs.androidx.hilt.compiler)

    // SplashScreen
    implementation(libs.androidx.core.splashscreen)

    // Material
    implementation(libs.google.material)

    // Coil
    implementation(libs.coil.compose)

    // ViewModel
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Google Login
    implementation("androidx.credentials:credentials:1.6.0-beta01")
    implementation("androidx.credentials:credentials-play-services-auth:1.6.0-beta01")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.0")

    // Network
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")

    // FCM
    implementation(platform("com.google.firebase:firebase-bom:33.3.0"))
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")

    // DataStore
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // gRPC for Android (okhttp transport)
    implementation("io.grpc:grpc-okhttp:1.64.0")
    implementation("io.grpc:grpc-stub:1.64.0")
    implementation("io.grpc:grpc-protobuf-lite:1.64.0")
    implementation("com.google.protobuf:protobuf-javalite:3.25.3")

    implementation("javax.annotation:javax.annotation-api:1.3.2")

    val toss_version = "0.1.14"

    // toss payments sdk
    implementation ("com.github.tosspayments:payment-sdk-android:$toss_version")

    // 필수: 웹뷰 관련 (토스 페이먼츠에서 사용)
    implementation("androidx.webkit:webkit:1.7.0")

}

// dependencies { ... } 바로 아래에 위치
extensions.configure<com.google.protobuf.gradle.ProtobufExtension> {
    // 1) protoc 버전
    protoc {
        artifact = "com.google.protobuf:protoc:3.25.3"
    }

    // 2) grpc 플러그인 바이너리 등록(전역)
    plugins {
        create("grpc").apply {
            artifact = "io.grpc:protoc-gen-grpc-java:1.64.0"
        }
    }

    // 3) 모든 변형( debug/release/test/androidTest ) 태스크에 적용
    generateProtoTasks {
        all().configureEach {
            // 자바 생성기 + lite
            builtins {
                create("java").apply { option("lite") }
            }
            // 태스크에 grpc 플러그인 연결(없으면 생성) + lite 옵션
            plugins {
                // create(...)는 없으면 만들고, 있으면 가져옵니다.
                val grpc = findByName("grpc") ?: create("grpc")
                grpc.option("lite")
            }
        }
    }
}

