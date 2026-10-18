package com.djlibandro.optimization

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OptimizationAssetsTest {

    private fun findAssetFile(moduleRelativePath: String): File {
        return listOf(
            File(moduleRelativePath),
            File("app/$moduleRelativePath")
        ).firstOrNull { it.exists() } ?: File(moduleRelativePath)
    }

    @Test
    fun testBaselineProfile_existsAndContainsCoreClasses() {
        val baselineFile = findAssetFile("src/main/baseline-prof.txt")
        assertTrue("baseline-prof.txt must exist", baselineFile.exists())
        val content = baselineFile.readText()
        assertTrue(content.contains("Lcom/djlibandro/DjLibAndroApplication;"))
        assertTrue(content.contains("Lcom/djlibandro/MainActivity;"))
        assertTrue(content.contains("Lcom/djlibandro/AppContainer;"))
        assertTrue(content.contains("Lcom/djlibandro/data/db/AppDatabase;"))
        assertTrue(content.contains("Lcom/djlibandro/data/db/entity/CrateTrackCrossRef;"))
        assertTrue(content.contains("Lcom/djlibandro/data/db/entity/TrackSourceCrossRef;"))
        assertTrue(content.contains("Lcom/djlibandro/data/soundcloud/ArtworkUtilsKt;"))
        assertTrue(content.contains("Lcom/djlibandro/ui/components/NowPlayingSheetKt;"))
        assertTrue(content.contains("Lcom/djlibandro/ui/components/ExpandablePlayerKt;"))
        assertTrue(content.contains("Lcom/djlibandro/ui/components/GradientFieldKt;"))
        assertTrue(content.contains("Lcom/djlibandro/player/AudioPreviewPlayer;"))
    }

    @Test
    fun testBaselineProfile_allDeclaredClassesExistOnClasspath() {
        val baselineFile = findAssetFile("src/main/baseline-prof.txt")
        assertTrue("baseline-prof.txt must exist", baselineFile.exists())

        val classRegex = Regex("""^L(com/djlibandro/[a-zA-Z0-9_$/]+);$""")
        val missingClasses = mutableListOf<String>()
        var verifiedCount = 0

        baselineFile.readLines().forEach { rawLine ->
            val line = rawLine.trim()
            val match = classRegex.find(line)
            if (match != null) {
                val internalName = match.groupValues[1]
                val className = internalName.replace('/', '.')
                try {
                    Class.forName(className, false, javaClass.classLoader)
                    verifiedCount++
                } catch (_: ClassNotFoundException) {
                    missingClasses.add(className)
                }
            }
        }

        assertTrue(
            "Every class in baseline-prof.txt must exist on classpath. Missing: $missingClasses",
            missingClasses.isEmpty()
        )
        assertTrue("Must verify at least 30 actual classes in baseline profile", verifiedCount >= 30)
    }

    @Test
    fun testProguardRules_containEssentialKeepDirectives() {
        val proguardFile = findAssetFile("proguard-rules.pro")
        assertTrue("proguard-rules.pro must exist", proguardFile.exists())
        val content = proguardFile.readText()
        assertTrue(content.contains("com.djlibandro.data.db.AppDatabase"))
        assertTrue(content.contains("com.djlibandro.data.db.entity"))
        assertTrue(content.contains("kotlinx.serialization"))
        assertTrue(content.contains("com.djlibandro.player.PlaybackService"))
    }

    @Test
    fun testReleaseKeystore_exists() {
        val keystoreFile = findAssetFile("release.jks")
        assertTrue("release.jks must exist in app module", keystoreFile.exists())
        assertTrue("release.jks must be non-empty", keystoreFile.length() > 0)
    }
}
