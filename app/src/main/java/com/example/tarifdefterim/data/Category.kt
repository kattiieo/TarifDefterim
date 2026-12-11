package com.example.tarifdefterim.data

/** Yemek çeşitleri; listede bu sırayla gösterilir. */
enum class Category(val label: String, val emoji: String) {
    BREAKFAST("Kahvaltılar", "🍳"),
    SOUP("Çorbalar", "🍲"),
    LUNCH("Öğle Yemekleri", "🥗"),
    DINNER("Akşam Yemekleri", "🍽️"),
    DESSERT("Tatlılar", "🍰"),
    SNACK("Atıştırmalıklar", "🥨"),
    DRINK("İçecekler", "🥤");

    val title: String get() = "$emoji $label"

    companion object {
        /** Kayıtlı anahtardan (ya da eski sürümdeki serbest yazılmış addan) kategoriyi bulur. */
        fun fromKey(value: String?): Category? {
            val v = value?.trim().orEmpty()
            if (v.isEmpty()) return null
            return entries.firstOrNull { it.name == v || it.label.equals(v, ignoreCase = true) }
        }
    }
}
