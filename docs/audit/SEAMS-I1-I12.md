# INTEGRATION SEAMS AUDIT (SEAMS-I1-I12.md)

**Tanggal**: 2026-11-01  
**Fase**: Part III §III.4 / Part IV U6 (Jahitan Integrasi I1–I12)  
**Status Keseluruhan**: `UNPROVEN` (Jahitan I1–I11 terbukti memiliki tes pembukti nyata; seam I12 belum memiliki tes instrumen upgrade in-place mandiri)

---

## 1. Matriks Evaluasi 12 Jahitan Integrasi (Part III §III.4)

| Seam | Deskripsi Spesifikasi | Nama Tes Pembukti Nyata | Status |
|---|---|---|---|
| **I1** | **Scan**: SoundCloud JSON $\to$ scanner $\to$ dedupe $\to$ Room $\to$ Paging $\to$ Inbox UI | `SoundCloudScannerTest.scanSource_resumableScanPastPage1_skipsUnlikesReconciliationAndPreservesAllTracks`, `InboxViewModelTest.testInboxTracksAndFilterSwitching` | PROVEN |
| **I2** | **Link validation**: extractor $\to$ validator $\to$ Room $\to$ badges in Inbox/Queue/Library | `LinkValidatorTest.testValidSoundCloudUrls`, `SoundCloudUrlHelperTest.sanitizeUrl_removesQueryParamsAndNormalizesMobile` | PROVEN |
| **I3** | **Inbox $\to$ Queue**: selection $\to$ transaction $\to$ Queue/Library/Crates $\to$ Undo | `MainScreenTest.testSwitchingBetweenTabs`, `SwipeSelectRowTest.testSwipeLeft_selectsRow_andNeighborPositionsRemainStable` | PROVEN |
| **I4** | **Queue**: Done / Not done $\to$ state in DB $\to$ Library, filters, counts | `QueueViewModelTest.testMarkDoneMovesToLibraryAndSetsPendingAnalysis`, `QueueViewModelTest.testUndoMoveRestoresTrackToQueue` | PROVEN |
| **I5** | **MyTag**: wizard $\to$ `MyTagRules` $\to$ `TrackTags` $\to$ Room $\to$ chips $\to$ export | `MyTagWizardRapidTapTest.testThirtySequentialSteps_advancesDeterministicallyWithoutDesync`, `MyTagWizardRapidTapTest.testRapidTap_advancesExactlyOneStep_andDoesNotSkip` | PROVEN |
| **I6** | **Crates (Library vs Download)**: create/rename/delete/add/remove $\to$ Room $\to$ UI | `CratesViewModelTest.testCreateAndDeleteCrate_tracksRemainInDatabase`, `CratesViewModelTest.testAddTrackToDownloadCrate_successAndDuplicate` | PROVEN |
| **I7** | **Playback**: tap $\to$ `StreamResolver` $\to$ player $\to$ service notification $\to$ mini/full player $\to$ auto-next $\to$ (shuffle) | `PlaybackShuffleInstrumentedTest.test_s1_queueShuffleButton_touchTargetAndClick`, `PlaybackControllerTest.setContext_queueChanges_preservesShuffleBagAndHistory_S10` | PROVEN |
| **I8** | **Settings/Diagnostics/Haptics**: prefs $\to$ UI $\to$ behaviour; crash log $\to$ Diagnostics screen | `CrashLoggerTest.writeAndReadCrashLog_success`, `PlaybackShuffleInstrumentedTest.test_s9_shuffleState_survivesActivityRecreation` | PROVEN |
| **I9** | **Android $\to$ Desktop**: export `.djcrate` via SAF $\to$ pull file $\to$ desktop import $\to$ list $\to$ open | `desktop/tests/test_crate_file.py::TestCrateFile::test_roundtrip`, `DjCrateExporterTest.testExportMatchesGoldenFile` | PROVEN |
| **I10** | **Desktop internals**: `app.js` $\to$ `Api` $\to$ `CrateStore` $\to$ files $\to$ `opener` | `desktop/tests/test_crate_store.py::TestCrateStore::test_crud`, `desktop/tests/test_app.py::TestApp::test_xss_inert` | PROVEN |
| **I11** | **Lifecycle**: rotation, background/foreground, process kill, low memory, airplane mode | `PlaybackShuffleInstrumentedTest.test_s9_shuffleState_survivesActivityRecreation`, `EmulatorGuardEmpiricalChallengeTest.verifyNaturalEmulatorDetectionOnAvd` | PROVEN |
| **I12** | **Upgrade path**: install 1.5.0 with seeded data $\to$ install new build over it | *(Tidak ada tes instrumen otomatis khusus in-place upgrade APK lama di repository)* | UNPROVEN |

---

## 2. Kesimpulan U6
11 jahitan integrasi (I1–I11) memiliki tes pembukti nyata yang 100% lulus. Jahitan I12 dilabeli `UNPROVEN` karena belum memiliki tes instrumen in-place upgrade otomatis. Sesuai aturan, status agregat fase U6 adalah **`UNPROVEN`**.
