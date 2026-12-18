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
        versionCode = 32
        versionName = "1.9.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("release.jks")
            storePassword = keystoreProperties.getProperty("storePassword")
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            ndk {
                abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            ndk {
                abiFilters += listOf("armeabi-v7a", "arm64-v8a")
            }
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
  testImplementation(libs.mockwebserver)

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

  // Shared Library Spec v1 core + TagLib 1.0.5 (AMD-013, AMD-014)
  implementation(project(":libcore"))
  implementation(libs.taglib)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}
abstract class ValidateKeystorePropertiesTask : DefaultTask() {
    @get:Internal
    abstract val keystorePropertiesFile: org.gradle.api.file.RegularFileProperty

    @get:Internal
    abstract val releaseJksFile: org.gradle.api.file.RegularFileProperty

    init {
        group = "verification"
        description = "Validates presence and required keys of keystore.properties and release.jks"
    }

    @TaskAction
    fun validate() {
        val propFile = keystorePropertiesFile.asFile.orNull
            ?: throw GradleException("Release build failed: keystorePropertiesFile is not configured.")

        if (!propFile.exists()) {
            throw GradleException(
                "Release build failed: keystore.properties is missing in project root.\n" +
                "Expected location: ${propFile.absolutePath}\n" +
                "Release builds require keystore.properties containing storePassword, keyAlias, and keyPassword."
            )
        }

        val properties = Properties()
        FileInputStream(propFile).use { properties.load(it) }

        val requiredKeys = listOf("storePassword", "keyAlias", "keyPassword")
        val missingKeys = requiredKeys.filter { properties.getProperty(it).isNullOrBlank() }
        if (missingKeys.isNotEmpty()) {
            throw GradleException(
                "Release build failed: keystore.properties is missing required keys: $missingKeys\n" +
                "File: ${propFile.absolutePath}"
            )
        }

        val jksFile = releaseJksFile.asFile.orNull
        if (jksFile != null && !jksFile.exists()) {
            throw GradleException(
                "Release build failed: release.jks file is missing in app module.\n" +
                "Expected location: ${jksFile.absolutePath}"
            )
        }
    }
}

val validateReleaseSigning = tasks.register<ValidateKeystorePropertiesTask>("validateReleaseSigning") {
    keystorePropertiesFile.set(rootProject.layout.projectDirectory.file("keystore.properties"))
    releaseJksFile.set(layout.projectDirectory.file("release.jks"))
}

// 1. Fail-fast: ensure release builds abort in < 1s before any compilation
tasks.matching { it.name == "preReleaseBuild" }.configureEach {
    dependsOn(validateReleaseSigning)
}

// 2. Clean task dependency for AGP validateSigningRelease (zero script closures captured)
tasks.matching { it.name == "validateSigningRelease" }.configureEach {
    dependsOn(validateReleaseSigning)
}

// 3. Fallback: register :app:validateSigningRelease if AGP skips creating it (e.g. missing keystore.properties)
afterEvaluate {
    if (tasks.findByName("validateSigningRelease") == null) {
        tasks.register("validateSigningRelease") {
            group = "verification"
            description = "Validates release signing configuration"
            dependsOn(validateReleaseSigning)
        }
    }
}



