package com.example.tarifdefterim.data

data class Recipe(
    val id: Long = 0L,
    val title: String,
    val category: Category? = null,
    val minutes: Int? = null,
    val servings: Int? = null,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val favorite: Boolean = false,
    /** 1-5 yıldız; henüz puanlanmadıysa null. */
    val rating: Int? = null,
    /** Çöp kutusuna atıldığı an; null ise tarif yerinde. */
    val deletedAt: Long? = null,
)
