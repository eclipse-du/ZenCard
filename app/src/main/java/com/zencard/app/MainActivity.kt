package com.zencard.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zencard.app.data.CardEntity
import com.zencard.app.ui.LibraryViewModel
import com.zencard.app.ui.ThemeViewModel
import com.zencard.app.ui.ZenCardViewModel
import com.zencard.app.ui.screens.*
import com.zencard.app.ui.theme.ZenCardTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val themeViewModel: ThemeViewModel = viewModel()
            val isDarkMode by themeViewModel.isDarkMode.collectAsState()

            ZenCardTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ZenCardApp(
                        isDarkMode = isDarkMode,
                        onToggleTheme = { themeViewModel.toggleDarkMode() }
                    )
                }
            }
        }
    }
}

@Composable
fun ZenCardApp(
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val zenCardViewModel: ZenCardViewModel = viewModel()
    val libraryViewModel: LibraryViewModel = viewModel()

    val deckState by zenCardViewModel.state.collectAsState()
    val libraryState by libraryViewModel.state.collectAsState()

    // Edit sheet state
    var showEditSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<CardEntity?>(null) }
    
    // Detail sheet state
    var showDetailSheet by remember { mutableStateOf(false) }
    var detailingCard by remember { mutableStateOf<CardEntity?>(null) }

    NavHost(navController = navController, startDestination = "deck") {

        // ========== Deck Flow Screen ==========
        composable("deck") {
            DeckFlowScreen(
                state = deckState,
                onFlip = { zenCardViewModel.flipCard() },
                onUnflip = { zenCardViewModel.unflipCard() },
                onAgain = { zenCardViewModel.againCard() },
                onSwipeLeft = { zenCardViewModel.swipeLeft() },
                onSwipeRight = { zenCardViewModel.swipeRight() },
                onSkip = { zenCardViewModel.loadNextCard() },
                onToggleFavorite = { zenCardViewModel.toggleFavorite() },
                onTagSelected = { zenCardViewModel.setTagFilter(it) },
                onMenuClick = { navController.navigate("library") },
                onShowDetails = { card ->
                    detailingCard = card
                    showDetailSheet = true
                }
            )

            // Detail sheet overlay
            if (showDetailSheet && detailingCard != null) {
                CardDetailSheet(
                    card = detailingCard!!,
                    onEdit = { 
                        editingCard = detailingCard
                        showEditSheet = true 
                    },
                    onClose = {
                        showDetailSheet = false
                        detailingCard = null
                    },
                    onAutoSkip = {
                        showDetailSheet = false
                        detailingCard = null
                        zenCardViewModel.loadNextCard()
                    }
                )
            }

            // Edit sheet overlay
            if (showEditSheet) {
                CardEditSheet(
                    card = editingCard,
                    onSave = { front, back, tags ->
                        libraryViewModel.saveCard(front, back, tags, editingCard?.id)
                        showEditSheet = false
                        editingCard = null
                        zenCardViewModel.loadNextCard()
                        zenCardViewModel.loadTags()
                    },
                    onCancel = {
                        showEditSheet = false
                        editingCard = null
                    }
                )
            }
        }

        // ========== Library Hub Screen ==========
        composable("library") {
            LibraryHubScreen(
                totalCount = libraryState.totalCount,
                favoriteCount = libraryState.favoriteCount,
                deletedCount = libraryState.deletedCount,
                isDarkMode = isDarkMode,
                onBack = { navController.popBackStack() },
                onFavoritesClick = {
                    libraryViewModel.loadFavoriteCards()
                    navController.navigate("favorites")
                },
                onTrashClick = {
                    libraryViewModel.loadDeletedCards()
                    navController.navigate("trash")
                },
                onAllCardsClick = {
                    libraryViewModel.loadAllCards()
                    navController.navigate("allcards")
                },
                onImportClick = { navController.navigate("import") },
                onAddNewEntry = {
                    editingCard = null
                    showEditSheet = true
                },
                onToggleTheme = onToggleTheme
            )

            // Edit sheet overlay for library too
            if (showEditSheet) {
                CardEditSheet(
                    card = editingCard,
                    onSave = { front, back, tags ->
                        libraryViewModel.saveCard(front, back, tags, editingCard?.id)
                        showEditSheet = false
                        editingCard = null
                        zenCardViewModel.loadTags()
                    },
                    onCancel = {
                        showEditSheet = false
                        editingCard = null
                    }
                )
            }
        }

        // ========== All Cards Screen ==========
        composable("allcards") {
            var localShowEdit by remember { mutableStateOf(false) }
            var localEditCard by remember { mutableStateOf<CardEntity?>(null) }

            CardListScreen(
                mode = CardListMode.ALL,
                cards = libraryState.allCards,
                totalCount = libraryState.totalCount,
                allTags = libraryState.allTags,
                selectedTag = libraryState.selectedTag,
                searchQuery = libraryState.searchQuery,
                onBack = { navController.popBackStack() },
                onSearch = { libraryViewModel.searchCards(it) },
                onTagSelected = { libraryViewModel.loadAllCards(it) },
                onCardClick = { /* could navigate to detail */ },
                onEditCard = { card ->
                    localEditCard = card
                    localShowEdit = true
                },
                onAddNew = {
                    localEditCard = null
                    localShowEdit = true
                }
            )

            if (localShowEdit) {
                CardEditSheet(
                    card = localEditCard,
                    onSave = { front, back, tags ->
                        libraryViewModel.saveCard(front, back, tags, localEditCard?.id)
                        localShowEdit = false
                        localEditCard = null
                        libraryViewModel.loadAllCards(libraryState.selectedTag)
                    },
                    onCancel = {
                        localShowEdit = false
                        localEditCard = null
                    }
                )
            }
        }

        // ========== Favorites Screen ==========
        composable("favorites") {
            var localShowEdit by remember { mutableStateOf(false) }
            var localEditCard by remember { mutableStateOf<CardEntity?>(null) }

            CardListScreen(
                mode = CardListMode.FAVORITES,
                cards = libraryState.favoriteCards,
                totalCount = libraryState.favoriteCount,
                allTags = libraryState.allTags,
                selectedTag = libraryState.selectedTag,
                searchQuery = "",
                onBack = { navController.popBackStack() },
                onSearch = { },
                onTagSelected = { libraryViewModel.loadFavoriteCards(it) },
                onCardClick = { },
                onEditCard = { card ->
                    localEditCard = card
                    localShowEdit = true
                },
                onAddNew = {
                    localEditCard = null
                    localShowEdit = true
                }
            )

            if (localShowEdit) {
                CardEditSheet(
                    card = localEditCard,
                    onSave = { front, back, tags ->
                        libraryViewModel.saveCard(front, back, tags, localEditCard?.id)
                        localShowEdit = false
                        localEditCard = null
                        libraryViewModel.loadFavoriteCards(libraryState.selectedTag)
                    },
                    onCancel = {
                        localShowEdit = false
                        localEditCard = null
                    }
                )
            }
        }

        // ========== Trash Screen ==========
        composable("trash") {
            TrashScreen(
                deletedCards = libraryState.deletedCards,
                onBack = { navController.popBackStack() },
                onRestore = { libraryViewModel.restoreCard(it) },
                onEmptyTrash = { libraryViewModel.emptyTrash() }
            )
        }

        // ========== CSV Import Screen ==========
        composable("import") {
            CsvImportScreen(
                csvResult = libraryState.csvResult,
                isImporting = libraryState.isImporting,
                onBack = {
                    libraryViewModel.clearCsvResult()
                    navController.popBackStack()
                },
                onImport = { content -> libraryViewModel.importCsv(content) },
                onComplete = {
                    libraryViewModel.clearCsvResult()
                    zenCardViewModel.loadNextCard()
                    zenCardViewModel.loadTags()
                    navController.popBackStack()
                    navController.popBackStack()
                }
            )
        }
    }
}
