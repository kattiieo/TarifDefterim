package com.example.tarifdefterim.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Uygulamanın tüm verisi: tarifler, yemek günlüğü ve su kayıtları. */
data class AppData(
    val recipes: List<Recipe> = emptyList(),
    val foods: List<FoodEntry> = emptyList(),
    val drinks: List<DrinkEntry> = emptyList(),
    val waterGoalMl: Int = DEFAULT_WATER_GOAL,
    val shopping: List<ShoppingItem> = emptyList(),
)

const val DEFAULT_WATER_GOAL = 2000

/** Verileri uygulamanın kendi klasöründe bir JSON dosyasında saklar. */
class RecipeRepository(context: Context) {
    private val file = File(context.filesDir, "recipes.json")

    suspend fun load(): AppData = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext AppData()
        try {
            decode(file.readText())
        } catch (e: Exception) {
            // Bozuk dosyanın üzerine yazılıp veri kaybolmasın diye kenara al.
            file.renameTo(File(file.parentFile, "recipes.corrupt.${System.currentTimeMillis()}.json"))
            AppData()
        }
    }

    suspend fun save(data: AppData) = withContext(Dispatchers.IO) {
        val text = encode(data)
        val tmp = File(file.parentFile, "recipes.json.tmp")
        tmp.writeText(text)
        if (!tmp.renameTo(file)) {
            file.writeText(text)
            tmp.delete()
        }
    }

    companion object {
        /** Yedek dosyası da aynı biçimi kullanır. */
        fun encode(data: AppData): String = JSONObject()
            .put("app", "TarifDefterim")
            .put("version", 2)
            .put("recipes", JSONArray().apply { data.recipes.forEach { put(recipeToJson(it)) } })
            .put("foods", JSONArray().apply { data.foods.forEach { put(foodToJson(it)) } })
            .put("drinks", JSONArray().apply { data.drinks.forEach { put(drinkToJson(it)) } })
            .put("waterGoalMl", data.waterGoalMl)
            .put("shopping", JSONArray().apply { data.shopping.forEach { put(shoppingToJson(it)) } })
            .toString(2)

        /** Yeni biçimi ve önceki sürümlerin biçimlerini (düz liste ya da yalnız tarifler) okur. */
        fun decode(text: String): AppData {
            val trimmed = text.trim()
            if (trimmed.startsWith("[")) return AppData(recipes = JSONArray(trimmed).map(::recipeFromJson))
            val o = JSONObject(trimmed)
            return AppData(
                recipes = o.getJSONArray("recipes").map(::recipeFromJson),
                foods = o.optJSONArray("foods")?.map(::foodFromJson).orEmpty().filterNotNull(),
                drinks = o.optJSONArray("drinks")?.map(::drinkFromJson).orEmpty(),
                waterGoalMl = o.optInt("waterGoalMl", DEFAULT_WATER_GOAL),
                shopping = o.optJSONArray("shopping")?.map(::shoppingFromJson).orEmpty(),
            )
        }

        private fun shoppingToJson(s: ShoppingItem) = JSONObject().apply {
            put("id", s.id)
            put("text", s.text)
            put("checked", s.checked)
            s.recipeTitle?.let { put("recipe", it) }
        }

        private fun shoppingFromJson(o: JSONObject) = ShoppingItem(
            id = o.getLong("id"),
            text = o.optString("text"),
            checked = o.optBoolean("checked"),
            recipeTitle = if (o.has("recipe") && !o.isNull("recipe")) o.getString("recipe") else null,
        )

        private fun <T> JSONArray.map(f: (JSONObject) -> T): List<T> = (0 until length()).map { f(getJSONObject(it)) }

        private fun recipeToJson(r: Recipe) = JSONObject().apply {
            put("id", r.id)
            put("title", r.title)
            r.category?.let { put("category", it.name) }
            r.minutes?.let { put("minutes", it) }
            r.servings?.let { put("servings", it) }
            put("ingredients", JSONArray(r.ingredients))
            put("steps", JSONArray(r.steps))
            put("favorite", r.favorite)
            r.rating?.let { put("rating", it) }
            r.deletedAt?.let { put("deletedAt", it) }
        }

        private fun recipeFromJson(o: JSONObject) = Recipe(
            id = o.getLong("id"),
            title = o.optString("title"),
            category = Category.fromKey(o.optString("category")),
            minutes = o.optIntOrNull("minutes"),
            servings = o.optIntOrNull("servings"),
            ingredients = o.optJSONArray("ingredients").toStringList(),
            steps = o.optJSONArray("steps").toStringList(),
            favorite = o.optBoolean("favorite"),
            rating = o.optIntOrNull("rating")?.takeIf { it in 1..5 },
            deletedAt = if (o.has("deletedAt") && !o.isNull("deletedAt")) o.getLong("deletedAt") else null,
        )

        private fun foodToJson(f: FoodEntry) = JSONObject().apply {
            put("id", f.id)
            put("date", f.date)
            put("meal", f.meal.name)
            put("name", f.name)
            f.recipeId?.let { put("recipeId", it) }
        }

        private fun foodFromJson(o: JSONObject): FoodEntry? {
            val meal = Meal.fromKey(o.optString("meal")) ?: return null
            return FoodEntry(
                id = o.getLong("id"),
                date = o.getString("date"),
                meal = meal,
                name = o.optString("name"),
                recipeId = if (o.has("recipeId") && !o.isNull("recipeId")) o.getLong("recipeId") else null,
            )
        }

        private fun drinkToJson(d: DrinkEntry) = JSONObject().apply {
            put("id", d.id)
            put("date", d.date)
            put("time", d.time)
            put("ml", d.ml)
            d.label?.let { put("label", it) }
        }

        private fun drinkFromJson(o: JSONObject) = DrinkEntry(
            id = o.getLong("id"),
            date = o.getString("date"),
            time = o.optLong("time"),
            ml = o.getInt("ml"),
            label = if (o.has("label") && !o.isNull("label")) o.getString("label") else null,
        )

        private fun JSONObject.optIntOrNull(key: String): Int? = if (has(key) && !isNull(key)) getInt(key) else null

        private fun JSONArray?.toStringList(): List<String> =
            if (this == null) emptyList() else (0 until length()).map { getString(it) }
    }
}
