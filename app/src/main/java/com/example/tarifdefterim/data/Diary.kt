package com.example.tarifdefterim.data

import java.util.Calendar

/** Günlükteki öğünler. */
enum class Meal(val label: String, val emoji: String) {
    BREAKFAST("Kahvaltı", "🍳"),
    LUNCH("Öğle", "🥗"),
    DINNER("Akşam", "🍽️"),
    SNACK("Atıştırmalık", "🥨"),
    DRINKS("İçecekler", "🧃");

    companion object {
        fun fromKey(v: String?): Meal? = entries.firstOrNull { it.name == v }

        /** Tarif çeşidinden ya da saatten tahmini öğün. */
        fun guess(category: Category?): Meal = when (category) {
            Category.BREAKFAST -> BREAKFAST
            Category.LUNCH -> LUNCH
            Category.DINNER -> DINNER
            Category.DRINK -> DRINKS
            Category.DESSERT, Category.SNACK -> SNACK
            else -> when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
                in 5..10 -> BREAKFAST
                in 11..15 -> LUNCH
                in 16..21 -> DINNER
                else -> SNACK
            }
        }
    }
}

/** Su sayfasındaki hazır kaplar. */
enum class Container(val label: String, val emoji: String, val ml: Int) {
    GLASS("Bardak", "🥛", 200),
    MUG("Kupa", "☕", 300),
    BOTTLE("Şişe", "🍶", 500),
    THERMOS("Termosum", "🧉", 900);
}

/** Günlüğe kaydedilen bir yiyecek. [date] "yyyy-MM-dd" biçimindedir. */
data class FoodEntry(
    val id: Long,
    val date: String,
    val meal: Meal,
    val name: String,
    val recipeId: Long? = null,
)

/** İçilen su. [label] kabın adı ("Bardak", "Termosum") ya da elle girildiyse null. */
data class DrinkEntry(
    val id: Long,
    val date: String,
    val time: Long,
    val ml: Int,
    val label: String? = null,
)

/** Günlüğe hızlı ekleme için sık yenen yiyecekler. */
val CommonFoods = listOf(
    "Yumurta", "Menemen", "Beyaz peynir", "Kaşar peyniri", "Zeytin", "Ekmek", "Simit", "Bal", "Tereyağı",
    "Reçel", "Domates", "Salatalık", "Yulaf ezmesi", "Mercimek çorbası", "Ezogelin çorbası", "Tavuk suyu çorbası",
    "Yayla çorbası", "Pirinç pilavı", "Bulgur pilavı", "Makarna", "Kuru fasulye", "Nohut", "Taze fasulye",
    "Karnıyarık", "Tavuk", "Köfte", "Balık", "Mantı", "Lahmacun", "Pizza", "Hamburger", "Patates kızartması",
    "Salata", "Cacık", "Yoğurt", "Elma", "Muz", "Portakal", "Mandalina", "Ceviz", "Fındık", "Badem",
    "Çikolata", "Bisküvi", "Baklava", "Sütlaç", "Kek", "Dondurma",
)

/** Günlükteki İçecekler kutusu için hızlı seçenekler (su ayrı takip edilir). */
val CommonDrinks = listOf(
    "Çay", "Türk kahvesi", "Filtre kahve", "Latte", "Bitki çayı", "Ihlamur", "Ayran", "Süt", "Maden suyu",
    "Meyve suyu", "Portakal suyu", "Limonata", "Smoothie", "Kola", "Gazoz", "Sıcak çikolata", "Salep", "Boza",
)
