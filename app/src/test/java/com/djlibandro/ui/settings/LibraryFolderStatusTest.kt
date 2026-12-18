package com.djlibandro.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** A1: Settings > Library & PC shows whether Music/DJLIB exists and is the synced PC library. */
class LibraryFolderStatusTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test fun missingFolder() {
        val s = PcConnectionViewModel.readLibraryStatus(File(tmp.root, "DJLIB"))
        assertFalse(s.exists)
        assertFalse(s.isSyncedLibrary)
        assertEquals(0, s.audioFiles)
    }

    @Test fun folderWithoutMarkerIsNotSynced() {
        val root = tmp.newFolder("DJLIB")
        File(root, "FILE LAGU").mkdirs()
        File(root, "FILE LAGU/A - B.mp3").writeBytes(byteArrayOf(1, 2, 3))
        val s = PcConnectionViewModel.readLibraryStatus(root)
        assertTrue(s.exists)
        assertFalse(s.isSyncedLibrary)
        assertEquals(1, s.audioFiles)
    }

    @Test fun syncedLibraryHasMarker() {
        val root = tmp.newFolder("DJLIB")
        File(root, ".djlib").mkdirs()
        File(root, ".djlib/library.json").writeText("{}")
        assertTrue(PcConnectionViewModel.readLibraryStatus(root).isSyncedLibrary)
    }
}
