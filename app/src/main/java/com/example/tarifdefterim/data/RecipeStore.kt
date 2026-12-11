package com.example.tarifdefterim.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Uygulama boyunca tek örnek. Ekran döndürülünce de veriler korunur;
 * her değişiklik arka planda dosyaya yazılır.
 *
 * Yedek: kullanıcı tabletinde (ör. Belgeler/İndirilenler) bir yedek dosyası seçerse her değişiklikte
 * o dosya da güncellenir. Bu dosya uygulama silinince silinmez; yeniden yükleyince
 * "Yedekten geri yükle" ile tarifler geri gelir.
 */
class RecipeStore private constructor(private val context: Context) {
    private val repository = RecipeRepository(context)
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val saveMutex = Mutex()

    /** Çöp kutusundakiler dahil tüm tarifler (kayıt ve yedek için). */
    private var allRecipes by mutableStateOf<List<Recipe>>(emptyList())

    /** Ekranlarda görünen tarifler (çöp kutusundakiler hariç). */
    val recipes: List<Recipe> get() = allRecipes.filter { it.deletedAt == null }

    /** Çöp kutusu; en son silinen en üstte. */
    val trash: List<Recipe> get() = allRecipes.filter { it.deletedAt != null }.sortedByDescending { it.deletedAt }

    var foods by mutableStateOf<List<FoodEntry>>(emptyList())
        private set
    var drinks by mutableStateOf<List<DrinkEntry>>(emptyList())
        private set
    var waterGoalMl by mutableStateOf(DEFAULT_WATER_GOAL)
        private set
    var isLoaded by mutableStateOf(false)
        private set

    /** Otomatik yedeğin yazıldığı dosya; null ise yedek kapalı. */
    var backupUri by mutableStateOf(prefs.getString(KEY_BACKUP_URI, null)?.let(Uri::parse))
        private set
    var lastBackupAt by mutableStateOf(prefs.getLong(KEY_LAST_BACKUP, 0L).takeIf { it > 0L })
        private set
    var backupError by mutableStateOf(false)
        private set

    var welcomeSeen by mutableStateOf(prefs.getBoolean(KEY_WELCOME_SEEN, false))
        private set

    init {
        scope.launch {
            val data = repository.load()
            // 30 günden uzun süredir çöp kutusunda duranlar kalıcı olarak silinir.
            val cutoff = System.currentTimeMillis() - TRASH_DAYS * 24 * 60 * 60 * 1000L
            allRecipes = data.recipes.filter { it.deletedAt == null || it.deletedAt > cutoff }
            foods = data.foods
            drinks = data.drinks
            waterGoalMl = data.waterGoalMl
            shopping = data.shopping
            isLoaded = true
        }
    }

    // --- Yemek günlüğü ---

    fun foodsOn(date: String): List<FoodEntry> = foods.filter { it.date == date }

    fun addFood(date: String, meal: Meal, name: String, recipeId: Long? = null) {
        foods = foods + FoodEntry(id = newId(), date = date, meal = meal, name = name.trim(), recipeId = recipeId)
        persist()
    }

    fun deleteFood(id: Long) {
        foods = foods.filterNot { it.id == id }
        persist()
    }

    // --- Alışveriş listesi ---

    var shopping by mutableStateOf<List<ShoppingItem>>(emptyList())
        private set

    /** Tarifin listede olmayan malzemelerini ekler; eklenen satır sayısını döndürür. */
    fun addRecipeToShopping(recipe: Recipe): Int {
        val existing = shopping.filterNot { it.checked }.map { it.text.normalizedTr() }.toSet()
        val toAdd = recipe.ingredients
            .map { it.trim() }
            .filter { it.isNotEmpty() && it.normalizedTr() !in existing }
            .distinctBy { it.normalizedTr() }
        if (toAdd.isEmpty()) return 0
        shopping = shopping + toAdd.map { ShoppingItem(id = newId(), text = it, recipeTitle = recipe.title) }
        persist()
        return toAdd.size
    }

    fun addShoppingItem(text: String) {
        val t = text.trim()
        if (t.isEmpty()) return
        shopping = shopping + ShoppingItem(id = newId(), text = t)
        persist()
    }

    fun toggleShopping(id: Long) {
        shopping = shopping.map { if (it.id == id) it.copy(checked = !it.checked) else it }
        persist()
    }

    fun deleteShopping(id: Long) {
        shopping = shopping.filterNot { it.id == id }
        persist()
    }

    fun clearCheckedShopping() {
        shopping = shopping.filterNot { it.checked }
        persist()
    }

    fun clearAllShopping() {
        shopping = emptyList()
        persist()
    }

    // --- Su ---

    fun drinksOn(date: String): List<DrinkEntry> = drinks.filter { it.date == date }.sortedBy { it.time }

    fun addDrink(date: String, ml: Int, label: String?) {
        drinks = drinks + DrinkEntry(id = newId(), date = date, time = System.currentTimeMillis(), ml = ml, label = label)
        persist()
    }

    fun deleteDrink(id: Long) {
        drinks = drinks.filterNot { it.id == id }
        persist()
    }

    fun setWaterGoal(ml: Int) {
        waterGoalMl = ml.coerceIn(500, 6000)
        persist()
    }

    /** Görünüm: 0 = telefonun ayarına uy, 1 = açık, 2 = koyu. */
    var themeMode by mutableStateOf(prefs.getInt(KEY_THEME_MODE, THEME_SYSTEM))
        private set

    fun setTheme(mode: Int) {
        themeMode = mode
        prefs.edit { putInt(KEY_THEME_MODE, mode) }
    }

    fun markWelcomeSeen() {
        welcomeSeen = true
        prefs.edit { putBoolean(KEY_WELCOME_SEEN, true) }
    }

    fun find(id: Long): Recipe? = recipes.firstOrNull { it.id == id }

    fun count(category: Category?): Int = recipes.count { it.category == category }

    /** Yeni tarifi ekler ya da var olanı günceller; tarifin id'sini döndürür. */
    fun upsert(recipe: Recipe): Long {
        val saved = if (recipe.id == 0L) recipe.copy(id = newId()) else recipe
        allRecipes = if (allRecipes.any { it.id == saved.id }) {
            allRecipes.map { if (it.id == saved.id) saved else it }
        } else {
            allRecipes + saved
        }
        persist()
        return saved.id
    }

    private fun update(id: Long, change: (Recipe) -> Recipe) {
        allRecipes = allRecipes.map { if (it.id == id) change(it) else it }
        persist()
    }

    /** Tarifi çöp kutusuna taşır; oradan geri alınabilir. */
    fun moveToTrash(id: Long) = update(id) { it.copy(deletedAt = System.currentTimeMillis()) }

    fun restoreFromTrash(id: Long) = update(id) { it.copy(deletedAt = null) }

    /** Çöp kutusundaki tarifi kalıcı olarak siler. */
    fun deleteForever(id: Long) {
        allRecipes = allRecipes.filterNot { it.id == id && it.deletedAt != null }
        persist()
    }

    fun emptyTrash() {
        allRecipes = allRecipes.filter { it.deletedAt == null }
        persist()
    }

    /** Aynı yıldıza tekrar dokunulursa puan kaldırılır. */
    fun setRating(id: Long, stars: Int) = update(id) {
        it.copy(rating = if (it.rating == stars) null else stars.coerceIn(1, 5))
    }

    fun toggleFavorite(id: Long) = update(id) { it.copy(favorite = !it.favorite) }

    /** Kullanıcının oluşturduğu dosyayı otomatik yedek hedefi yapar ve hemen yedekler. */
    fun setBackupFile(uri: Uri) {
        takePermission(uri)
        backupUri = uri
        prefs.edit { putString(KEY_BACKUP_URI, uri.toString()) }
        persist()
    }

    fun turnOffBackup() {
        backupUri?.let { uri ->
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
            }
        }
        backupUri = null
        backupError = false
        prefs.edit { remove(KEY_BACKUP_URI) }
    }

    /**
     * Seçilen yedek dosyasındaki tarifleri ekler (aynı tarif varsa yedektekiyle günceller).
     * Mümkünse bu dosya otomatik yedek hedefi olur. Geri yüklenen tarif sayısını döndürür.
     */
    suspend fun restoreFrom(uri: Uri): Result<Int> = runCatching {
        val text = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() }
        }
        val fromBackup = RecipeRepository.decode(text)
        allRecipes = mergeById(allRecipes, fromBackup.recipes) { it.id }
        foods = mergeById(foods, fromBackup.foods) { it.id }
        drinks = mergeById(drinks, fromBackup.drinks) { it.id }
        shopping = mergeById(shopping, fromBackup.shopping) { it.id }
        waterGoalMl = fromBackup.waterGoalMl
        if (takePermission(uri)) {
            backupUri = uri
            prefs.edit { putString(KEY_BACKUP_URI, uri.toString()) }
        }
        persist()
        fromBackup.recipes.size
    }

    private fun takePermission(uri: Uri): Boolean = runCatching {
        context.contentResolver.takePersistableUriPermission(
            uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
        )
    }.isSuccess

    private var lastId = 0L

    /** Tarif, yemek ve su kayıtları için çakışmayan kimlik. */
    private fun newId(): Long {
        val maxExisting = maxOf(
            allRecipes.maxOfOrNull { it.id } ?: 0L,
            foods.maxOfOrNull { it.id } ?: 0L,
            drinks.maxOfOrNull { it.id } ?: 0L,
            shopping.maxOfOrNull { it.id } ?: 0L,
            lastId,
        )
        lastId = maxOf(System.currentTimeMillis(), maxExisting + 1)
        return lastId
    }

    private fun <T> mergeById(current: List<T>, incoming: List<T>, id: (T) -> Long): List<T> {
        val byId = LinkedHashMap<Long, T>()
        current.forEach { byId[id(it)] = it }
        incoming.forEach { byId[id(it)] = it }
        return byId.values.toList()
    }

    private fun persist() {
        val snapshot = AppData(allRecipes, foods, drinks, waterGoalMl, shopping)
        val target = backupUri
        scope.launch {
            saveMutex.withLock {
                repository.save(snapshot)
                if (target != null) writeBackup(target, snapshot)
            }
        }
    }

    private suspend fun writeBackup(uri: Uri, snapshot: AppData) {
        val ok = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(uri, "wt")!!.use {
                    it.write(RecipeRepository.encode(snapshot).toByteArray())
                }
            }.isSuccess
        }
        backupError = !ok
        if (ok) {
            val now = System.currentTimeMillis()
            lastBackupAt = now
            prefs.edit { putLong(KEY_LAST_BACKUP, now) }
        }
    }

    companion object {
        private const val KEY_BACKUP_URI = "backup_uri"
        private const val KEY_LAST_BACKUP = "last_backup_at"
        private const val KEY_WELCOME_SEEN = "welcome_seen"
        private const val KEY_THEME_MODE = "theme_mode"
        const val TRASH_DAYS = 30
        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2

        @Volatile
        private var instance: RecipeStore? = null

        fun getInstance(context: Context): RecipeStore =
            instance ?: synchronized(this) {
                instance ?: RecipeStore(context.applicationContext).also { instance = it }
            }
    }
}
