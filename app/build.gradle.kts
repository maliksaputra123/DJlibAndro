import java.io.File
import java.io.FileInputStream
import java.time.Duration
import java.util.Properties
import java.util.concurrent.ConcurrentHashMap

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.ksp)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        load(FileInputStream(keystorePropertiesFile))
    }
}

android {
    namespace = "com.djlibandro"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.djlibandro"
        minSdk = 27
        targetSdk = 36
        versionCode = 22
        versionName = "1.6.0"

        val emulatorAbi = (project.findProperty("emulatorAbi") as? String)
        val isReleaseRequested = gradle.startParameter.taskNames.any { it.contains("Release", ignoreCase = true) }
        ndk {
            val abis = mutableListOf("armeabi-v7a", "arm64-v8a")
            if (!isReleaseRequested) {
                if (!emulatorAbi.isNullOrBlank()) {
                    abis.add(emulatorAbi)
                } else {
                    abis.addAll(listOf("x86", "x86_64"))
                }
            }
            abiFilters += abis
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("release.jks")
            storePassword = keystoreProperties.getProperty("storePassword") ?: "djlibandro"
            keyAlias = keystoreProperties.getProperty("keyAlias") ?: "djlibandro"
            keyPassword = keystoreProperties.getProperty("keyPassword") ?: "djlibandro"
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
      compose = true
      aidl = false
      buildConfig = true
      shaders = false
    }

    testOptions {
      unitTests {
        isIncludeAndroidResources = true
        isReturnDefaultValues = true
        all {
          it.timeout.set(Duration.ofMinutes(15))
        }
      }
    }

    packaging {
      resources {
        excludes += "/META-INF/{AL2.0,LGPL2.1}"
      }
    }
}

abstract class CopyApkWithVersionTask : DefaultTask() {
    @get:Internal
    abstract val apkDir: org.gradle.api.file.DirectoryProperty

    @get:Input
    abstract val sourceFileName: org.gradle.api.provider.Property<String>

    @get:Input
    abstract val targetFileName: org.gradle.api.provider.Property<String>

    @TaskAction
    fun copy() {
        val dir = apkDir.get().asFile
        val src = File(dir, sourceFileName.get())
        val dst = File(dir, targetFileName.get())
        if (src.exists()) {
            src.copyTo(dst, overwrite = true)
        }
    }
}

androidComponents {
    onVariants { variant ->
        val buildTypeName = variant.buildType ?: variant.name
        val capBuildType = buildTypeName.replaceFirstChar { it.uppercase() }
        val vName = android.defaultConfig.versionName
        val vCode = android.defaultConfig.versionCode
        val targetFileStr = "djlibandro-v$vName-build$vCode-$buildTypeName.apk"

        val copyApkTask = tasks.register<CopyApkWithVersionTask>("copy${capBuildType}ApkWithVersion") {
            description = "Copies $buildTypeName APK with version name and build number in file name"
            group = "build"

            apkDir.set(layout.buildDirectory.dir("outputs/apk/$buildTypeName"))
            sourceFileName.set("app-$buildTypeName.apk")
            targetFileName.set(targetFileStr)

            dependsOn("package$capBuildType")
        }

        tasks.matching { it.name == "assemble$capBuildType" }.configureEach {
            dependsOn(copyApkTask)
        }
    }
}

tasks.withType<Test>().configureEach {
    val testStarts = ConcurrentHashMap<String, Long>()
    addTestListener(object : TestListener {
        override fun beforeSuite(suite: TestDescriptor) {}
        override fun afterSuite(suite: TestDescriptor, result: TestResult) {}
        override fun beforeTest(testDescriptor: TestDescriptor) {
            val key = "${testDescriptor.className}.${testDescriptor.name}"
            testStarts[key] = System.currentTimeMillis()
            logger.lifecycle("--> [START] ${testDescriptor.className} > ${testDescriptor.name}")
        }
        override fun afterTest(testDescriptor: TestDescriptor, result: TestResult) {
            val key = "${testDescriptor.className}.${testDescriptor.name}"
            val start = testStarts.remove(key) ?: System.currentTimeMillis()
            val durationMs = System.currentTimeMillis() - start
            logger.lifecycle("<-- [${result.resultType} ${durationMs}ms] ${testDescriptor.className} > ${testDescriptor.name}")
        }
    })
}

kotlin {
    jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner, Robolectric
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.androidx.test.core)
  testImplementation(libs.androidx.test.ext.junit)
  testImplementation(libs.robolectric)
  testImplementation(libs.androidx.room.testing)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

  // Room
  implementation(libs.androidx.room.runtime)
  implementation(libs.androidx.room.ktx)
  ksp(libs.androidx.room.compiler)

  // Networking & Serialization
  implementation(libs.okhttp)
  implementation(libs.kotlinx.serialization.json)

  // Image Loading
  implementation(libs.coil.compose)

  // Audio Playback
  implementation(libs.media3.exoplayer)
  implementation(libs.media3.exoplayer.hls)
  implementation(libs.media3.session)

  // Baseline Profile
  implementation(libs.androidx.profileinstaller)

  // Paging 3
  implementation(libs.androidx.room.paging)
  implementation(libs.androidx.paging.compose)
  testImplementation(libs.androidx.paging.testing)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

