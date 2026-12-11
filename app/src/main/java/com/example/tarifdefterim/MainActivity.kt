package com.example.tarifdefterim

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.tarifdefterim.data.Meal
import com.example.tarifdefterim.ui.BottomBar
import com.example.tarifdefterim.ui.DiaryScreen
import com.example.tarifdefterim.ui.Tab
import com.example.tarifdefterim.ui.TrashScreen
import com.example.tarifdefterim.ui.ShoppingScreen
import com.example.tarifdefterim.ui.CookingScreen
import com.example.tarifdefterim.ui.WaterScreen
import java.time.LocalDate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import com.example.tarifdefterim.data.Category
import com.example.tarifdefterim.data.RecipeStore
import com.example.tarifdefterim.ui.Collection
import com.example.tarifdefterim.ui.HomeScreen
import com.example.tarifdefterim.ui.RecipeCollectionScreen
import com.example.tarifdefterim.ui.RecipeDetailScreen
import com.example.tarifdefterim.ui.RecipeEditScreen
import com.example.tarifdefterim.ui.SearchScreen
import com.example.tarifdefterim.ui.WelcomeScreen
import com.example.tarifdefterim.ui.rememberBackupActions
import com.example.tarifdefterim.ui.theme.TarifDefterimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val store = RecipeStore.getInstance(this)
        setContent {
            val dark = when (store.themeMode) {
                RecipeStore.THEME_LIGHT -> false
                RecipeStore.THEME_DARK -> true
                else -> isSystemInDarkTheme()
            }
            // Durum çubuğu simgeleri seçilen temaya göre açık/koyu olsun.
            LaunchedEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            TarifDefterimTheme(darkTheme = dark) {
                TarifDefterimApp(store)
            }
        }
    }
}

/**
 * Ekran yolları (döndürmede korunsun diye düz metin):
 * welcome · home · search · collection/<ÇEŞİT|fav|none> · detail/<id> · edit/<id> · new/<ÇEŞİT|->
 */
private object Routes {
    const val WELCOME = "welcome"
    const val HOME = "home"
    const val SEARCH = "search"
    const val DIARY = "diary"
    const val WATER = "water"
    const val TRASH = "trash"
    const val SHOPPING = "shopping"
    const val PANTRY = "pantry"
    fun cook(id: Long) = "cook/$id"
    fun collection(c: Collection) = "collection/" + when (c) {
        is Collection.Of -> c.category.name
        Collection.Favorites -> "fav"
        Collection.Uncategorized -> "none"
    }
    fun detail(id: Long) = "detail/$id"
    fun edit(id: Long) = "edit/$id"
    fun new(category: Category?) = "new/${category?.name ?: "-"}"
}

@Composable
private fun TarifDefterimApp(store: RecipeStore) {
    val stack: SnapshotStateList<String> = rememberSaveable(
        saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() }),
    ) {
        mutableStateListOf(if (store.welcomeSeen) Routes.HOME else Routes.WELCOME)
    }
    // Her ekranın kendi durumu (ör. arama metni) geri dönünce korunsun; kapanan ekranınki silinsin.
    val stateHolder = rememberSaveableStateHolder()
    fun push(route: String) { stack.add(route) }
    fun pop() {
        if (stack.size > 1) stateHolder.removeState(stack.removeAt(stack.lastIndex))
    }
    fun replaceTop(route: String) {
        stateHolder.removeState(stack.last())
        stack[stack.lastIndex] = route
    }

    BackHandler(enabled = stack.size > 1) { pop() }

    val backup = rememberBackupActions(store) {
        if (stack.last() == Routes.WELCOME) {
            store.markWelcomeSeen()
            replaceTop(Routes.HOME)
        }
    }

    // Alt menü sekmeleri: Tarifler her zaman yığının dibinde, diğer sekmeler onun üstüne gelir.
    fun switchTab(tab: Tab) {
        while (stack.size > 1) stateHolder.removeState(stack.removeAt(stack.lastIndex))
        stack[0] = Routes.HOME
        when (tab) {
            Tab.RECIPES -> Unit
            Tab.DIARY -> stack.add(Routes.DIARY)
            Tab.WATER -> stack.add(Routes.WATER)
            Tab.SHOPPING -> stack.add(Routes.SHOPPING)
        }
    }

    val route = stack.last()
    val arg = route.substringAfter('/', "")
    val tab = when (route) {
        Routes.HOME -> Tab.RECIPES
        Routes.DIARY -> Tab.DIARY
        Routes.WATER -> Tab.WATER
        Routes.SHOPPING -> Tab.SHOPPING
        else -> null
    }
    val context = LocalContext.current

    fun trashRecipe(id: Long) {
        val title = store.find(id)?.title ?: return
        store.moveToTrash(id)
        Toast.makeText(context, "\"$title\" çöp kutusuna taşındı", Toast.LENGTH_SHORT).show()
    }

    Box(Modifier.fillMaxSize()) {
    stateHolder.SaveableStateProvider(route) {
    when {
        route == Routes.DIARY -> DiaryScreen(
            store = store,
            onOpenWater = { switchTab(Tab.WATER) },
            onOpenRecipe = { push(Routes.detail(it)) },
        )

        route == Routes.WATER -> WaterScreen(store)

        route == Routes.SHOPPING -> ShoppingScreen(store)

        route.startsWith("cook/") -> {
            val recipe = arg.toLongOrNull()?.let(store::find)
            if (recipe == null) LaunchedEffect(route) { pop() } else CookingScreen(recipe = recipe, onClose = ::pop)
        }

        route == Routes.WELCOME -> WelcomeScreen(
            onStart = { store.markWelcomeSeen(); replaceTop(Routes.HOME) },
            onRestore = backup.restore,
        )

        route == Routes.HOME -> HomeScreen(
            store = store,
            backup = backup,
            onOpen = { push(Routes.collection(it)) },
            onSearch = { push(Routes.SEARCH) },
            onAdd = { push(Routes.new(null)) },
            onOpenRecipe = { push(Routes.detail(it)) },
            onOpenTrash = { push(Routes.TRASH) },
            onPantry = { push(Routes.PANTRY) },
        )

        route == Routes.TRASH -> TrashScreen(store = store, onBack = ::pop)

        route == Routes.SEARCH || route == Routes.PANTRY -> SearchScreen(
            recipes = store.recipes,
            onBack = ::pop,
            onRecipeClick = { push(Routes.detail(it)) },
            onToggleFavorite = store::toggleFavorite,
            onDelete = ::trashRecipe,
            startInPantry = route == Routes.PANTRY,
        )

        route.startsWith("collection/") -> {
            val category = Category.fromKey(arg)
            val (title, emoji, list, empty) = when {
                arg == "fav" -> Quad("Favoriler", "⭐", store.recipes.filter { it.favorite },
                    "Henüz favori tarifin yok.\nBir tarifin yanındaki ☆ işaretine dokun.")
                arg == "none" -> Quad("Diğer", "🍴", store.recipes.filter { it.category == null },
                    "Çeşidi seçilmemiş tarif yok.")
                category != null -> Quad(category.label, category.emoji, store.recipes.filter { it.category == category },
                    "${category.label} bölümünde henüz tarif yok.\nSağ üstteki + ile ekle.")
                else -> Quad("Tarifler", "🍴", store.recipes, "Henüz tarif yok.")
            }
            RecipeCollectionScreen(
                title = title,
                emoji = emoji,
                recipes = list,
                showCategory = category == null,
                emptyText = empty,
                onBack = ::pop,
                onRecipeClick = { push(Routes.detail(it)) },
                onAdd = { push(Routes.new(category)) },
                onToggleFavorite = store::toggleFavorite,
                onDelete = ::trashRecipe,
            )
        }

        route.startsWith("detail/") -> {
            val recipe = arg.toLongOrNull()?.let(store::find)
            if (recipe == null) {
                LaunchedEffect(route) { pop() }
            } else {
                RecipeDetailScreen(
                    recipe = recipe,
                    onBack = ::pop,
                    onEdit = { push(Routes.edit(recipe.id)) },
                    onDelete = { trashRecipe(recipe.id); pop() },
                    onToggleFavorite = { store.toggleFavorite(recipe.id) },
                    onRate = { stars -> store.setRating(recipe.id, stars) },
                    onCook = { push(Routes.cook(recipe.id)) },
                    onAddToShopping = {
                        val added = store.addRecipeToShopping(recipe)
                        val msg = if (added > 0) "$added malzeme alışveriş listesine eklendi" else "Malzemeler zaten listede"
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    onAte = {
                        val meal = Meal.guess(recipe.category)
                        store.addFood(LocalDate.now().toString(), meal, recipe.title, recipe.id)
                        Toast.makeText(context, "Günlüğe eklendi: ${meal.label}", Toast.LENGTH_SHORT).show()
                    },
                )
            }
        }

        route.startsWith("edit/") || route.startsWith("new/") -> {
            val isNew = route.startsWith("new/")
            val initial = if (isNew) null else arg.toLongOrNull()?.let(store::find)
            RecipeEditScreen(
                initial = initial,
                defaultCategory = if (isNew) Category.fromKey(arg) else null,
                onBack = ::pop,
                onSave = { recipe ->
                    val id = store.upsert(recipe)
                    // Yeni tarif kaydedilince detayına geç; düzenlemede detaya geri dön.
                    if (isNew) replaceTop(Routes.detail(id)) else pop()
                },
            )
        }

        else -> LaunchedEffect(route) { stack.clear(); stack.add(Routes.HOME) }
    }
    }
    if (tab != null) {
        BottomBar(
            selected = tab,
            onSelect = ::switchTab,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp),
        )
    }
    }
}

private data class Quad<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
