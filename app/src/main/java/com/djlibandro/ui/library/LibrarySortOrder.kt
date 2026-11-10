package com.djlibandro.ui.library

import androidx.annotation.StringRes
import com.djlibandro.R

enum class LibrarySortOrder(@param:StringRes val labelRes: Int) {
    DATE_ADDED(R.string.library_sort_date_added),
    TITLE(R.string.library_sort_title),
    ARTIST(R.string.library_sort_artist)
}
