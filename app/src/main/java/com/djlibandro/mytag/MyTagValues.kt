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

    const val GENRE_NOTE = "Don't judge by the vocalist. Judge by the drum pattern."
}

data class EnergyOption(
    val level: String,
    val feel: String,
    val fit: String
)

object MyTagDescriptions {
    val ENERGIES = listOf(
        EnergyOption("Low", "Easy to talk over", "Opener, chill"),
        EnergyOption("Mid", "Light head-nod groove", "Warm-up, builder"),
        EnergyOption("High", "Crowd is dancing", "Main set"),
        EnergyOption("Peak", "Hands up and jumping", "Peak time")
    )
}
