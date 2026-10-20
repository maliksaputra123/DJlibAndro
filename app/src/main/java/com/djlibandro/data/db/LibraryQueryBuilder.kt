package com.djlibandro.data.db

import androidx.sqlite.db.SimpleSQLiteQuery
import com.djlibandro.ui.library.LibrarySortOrder

object LibraryQueryBuilder {

    fun escapeLikeToken(token: String): String {
        return token
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }

    fun build(
        crateId: Long?,
        query: String,
        sort: LibrarySortOrder,
        idsOnly: Boolean
    ): SimpleSQLiteQuery {
        val selectClause = if (idsOnly) "SELECT t.id" else "SELECT t.*"
        val sb = StringBuilder("$selectClause FROM tracks t")
        val args = mutableListOf<Any>()

        if (crateId != null) {
            sb.append(" INNER JOIN crate_tracks ct ON ct.track_id = t.id AND ct.crate_id = ?")
            args.add(crateId)
        }

        sb.append(" WHERE t.state = 'library'")

        val tokens = query.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        for (token in tokens) {
            sb.append(" AND (t.artist || ' ' || t.title) LIKE ? ESCAPE '\\'")
            val escaped = escapeLikeToken(token)
            args.add("%$escaped%")
        }

        val orderByClause = when (sort) {
            LibrarySortOrder.DATE_ADDED -> "t.state_changed_at DESC, t.id DESC"
            LibrarySortOrder.TITLE -> "LOWER(t.title) ASC, LOWER(t.artist) ASC, t.state_changed_at DESC, t.id DESC"
            LibrarySortOrder.ARTIST -> "LOWER(t.artist) ASC, LOWER(t.title) ASC, t.state_changed_at DESC, t.id DESC"
        }
        sb.append(" ORDER BY $orderByClause")

        return SimpleSQLiteQuery(sb.toString(), args.toTypedArray())
    }
}
