package com.djlibandro.mytag

object MyTagValues {
    val GENRES = listOf(
        "House",
        "Afro",
        "UK Garage",
        "Jersey Club",
        "Baile/Miami",
        "Hip-Hop",
        "R&B",
        "Pop/Dance",
        "Bass",
        "Breaks",
        "Sample"
    )

    val ENERGIES = listOf("Low", "Mid", "High", "Peak")

    val VOCALS = listOf("Pop", "R&B", "Rap", "Indo", "Instrumental")

    val STATUSES = listOf("Untested", "Proven", "Flopped")

    const val GENRE_FALLBACK = "Pop/Dance"

    const val GENRE_NOTE = "Jangan menilai dari siapa penyanyinya. Nilai dari pola drum."
}

data class EnergyOption(
    val level: String,
    val feel: String,
    val fit: String
)

object MyTagDescriptions {
    val ENERGIES = listOf(
        EnergyOption("Low", "Bisa ngobrol sambil dengar", "Opener, chill"),
        EnergyOption("Mid", "Goyang pelan", "Warm-up, builder"),
        EnergyOption("High", "Orang sudah joget", "Isi set"),
        EnergyOption("Peak", "Semua teriak atau lompat", "Puncak set")
    )
}
