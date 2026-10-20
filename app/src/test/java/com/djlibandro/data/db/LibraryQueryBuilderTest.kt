package com.djlibandro.data.db

import com.djlibandro.ui.library.LibrarySortOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryQueryBuilderTest {

    @Test
    fun build_baseQueryWithoutFilters() {
        val q = LibraryQueryBuilder.build(crateId = null, query = "", sort = LibrarySortOrder.DATE_ADDED, idsOnly = false)
        assertEquals(
            "SELECT t.* FROM tracks t WHERE t.state = 'library' ORDER BY t.state_changed_at DESC, t.id DESC",
            q.sql
        )
        assertEquals(0, q.argCount)
    }

    @Test
    fun build_idsOnly() {
        val q = LibraryQueryBuilder.build(crateId = null, query = "", sort = LibrarySortOrder.DATE_ADDED, idsOnly = true)
        assertEquals(
            "SELECT t.id FROM tracks t WHERE t.state = 'library' ORDER BY t.state_changed_at DESC, t.id DESC",
            q.sql
        )
        assertEquals(0, q.argCount)
    }

    @Test
    fun build_withCrateFilter() {
        val q = LibraryQueryBuilder.build(crateId = 42L, query = "", sort = LibrarySortOrder.DATE_ADDED, idsOnly = false)
        assertEquals(
            "SELECT t.* FROM tracks t INNER JOIN crate_tracks ct ON ct.track_id = t.id AND ct.crate_id = ? WHERE t.state = 'library' ORDER BY t.state_changed_at DESC, t.id DESC",
            q.sql
        )
        assertEquals(1, q.argCount)
    }

    @Test
    fun build_sortOrders() {
        val qTitle = LibraryQueryBuilder.build(crateId = null, query = "", sort = LibrarySortOrder.TITLE, idsOnly = false)
        assertTrue(qTitle.sql.contains("ORDER BY LOWER(t.title) ASC, LOWER(t.artist) ASC, t.state_changed_at DESC, t.id DESC"))

        val qArtist = LibraryQueryBuilder.build(crateId = null, query = "", sort = LibrarySortOrder.ARTIST, idsOnly = false)
        assertTrue(qArtist.sql.contains("ORDER BY LOWER(t.artist) ASC, LOWER(t.title) ASC, t.state_changed_at DESC, t.id DESC"))
    }

    @Test
    fun build_singleTokenSearch() {
        val q = LibraryQueryBuilder.build(crateId = null, query = "house", sort = LibrarySortOrder.DATE_ADDED, idsOnly = false)
        assertTrue(q.sql.contains("AND (t.artist || ' ' || t.title) LIKE ? ESCAPE '\\'"))
        assertEquals(1, q.argCount)
    }

    @Test
    fun build_multiTokenSearch() {
        val q = LibraryQueryBuilder.build(crateId = null, query = "deep  house ", sort = LibrarySortOrder.DATE_ADDED, idsOnly = false)
        val matches = Regex("AND \\(t\\.artist \\|\\| ' ' \\|\\| t\\.title\\) LIKE \\? ESCAPE '\\\\'").findAll(q.sql).count()
        assertEquals(2, matches)
        assertEquals(2, q.argCount)
    }

    @Test
    fun build_tokenEscapingSpecialChars() {
        val escaped = LibraryQueryBuilder.escapeLikeToken("100%_remix\\v2")
        assertEquals("100\\%\\_remix\\\\v2", escaped)

        val q = LibraryQueryBuilder.build(crateId = null, query = "100%_remix\\v2", sort = LibrarySortOrder.DATE_ADDED, idsOnly = false)
        assertEquals(1, q.argCount)
    }

    @Test
    fun build_combinationCrateQuerySort() {
        val q = LibraryQueryBuilder.build(crateId = 10L, query = "techno raw", sort = LibrarySortOrder.ARTIST, idsOnly = false)
        assertTrue(q.sql.startsWith("SELECT t.* FROM tracks t INNER JOIN crate_tracks ct ON ct.track_id = t.id AND ct.crate_id = ? WHERE t.state = 'library'"))
        assertTrue(q.sql.contains("ORDER BY LOWER(t.artist) ASC, LOWER(t.title) ASC, t.state_changed_at DESC, t.id DESC"))
        assertEquals(3, q.argCount) // crateId + 2 tokens
    }
}
