package com.example.tarifdefterim.data

import java.util.Locale

/** Alışveriş listesindeki bir satır. Tariften geldiyse hangi tariften geldiği de tutulur. */
data class ShoppingItem(
    val id: Long,
    val text: String,
    val checked: Boolean = false,
    val recipeTitle: String? = null,
)

private val turkish: Locale = Locale.forLanguageTag("tr")

/** Türkçe harflere uygun, karşılaştırma için sadeleştirilmiş metin. */
fun String.normalizedTr(): String = trim().lowercase(turkish).replace(Regex("\\s+"), " ")
