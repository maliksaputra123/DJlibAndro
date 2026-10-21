package com.djlibandro.ui.library

const val CRATE_NAME_MAX_LENGTH = 40

fun capCrateName(input: String): String {
    val capped = input.take(CRATE_NAME_MAX_LENGTH)
    return if (capped.isNotEmpty() && capped.last().isHighSurrogate()) {
        capped.dropLast(1)
    } else {
        capped
    }
}
