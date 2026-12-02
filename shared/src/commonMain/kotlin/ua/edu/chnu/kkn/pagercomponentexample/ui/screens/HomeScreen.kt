package ua.edu.chnu.kkn.pagercomponentexample.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import androidx.window.core.layout.WindowWidthSizeClass
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Review
import ua.edu.chnu.kkn.pagercomponentexample.theme.FitPulseColors
import ua.edu.chnu.kkn.pagercomponentexample.ui.BookmarkFilled
import ua.edu.chnu.kkn.pagercomponentexample.ui.BookmarkOutline
import ua.edu.chnu.kkn.pagercomponentexample.ui.Cloud
import ua.edu.chnu.kkn.pagercomponentexample.ui.FitPulseIcons
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeEffect
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeIntent
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeState
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeTab
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val reviews = viewModel.reviewsFlow.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToAuth -> onNavigateToAuth()
                is HomeEffect.ShowToast -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = effect.message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val widthClass = windowSizeClass.windowWidthSizeClass
    val isExpanded = widthClass == WindowWidthSizeClass.EXPANDED
    val isMedium = widthClass == WindowWidthSizeClass.MEDIUM

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FitPulseColors.Background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = FitPulseColors.SurfaceContainerHighest,
                    contentColor = FitPulseColors.TextPrimary,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        bottomBar = {
            HomeBottomNavigationBar(
                selectedTab = state.selectedTab,
                savedCount = state.savedReviews.size,
                isUkrainian = state.isUkrainian,
                onSelectTab = { viewModel.processIntent(HomeIntent.SelectTab(it)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(FitPulseColors.Background)
        ) {
            HomeTopBar(
                isUkrainian = state.isUkrainian,
                showRefresh = state.selectedTab == HomeTab.NETWORK,
                onRefreshClick = { reviews.refresh() },
                onLanguageToggle = { viewModel.processIntent(HomeIntent.ToggleLanguage(it)) },
                onLogoutClick = { viewModel.processIntent(HomeIntent.LogoutClicked) }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(FitPulseColors.SurfaceContainerHighest.copy(alpha = 0.4f))
            )

            if (isExpanded) {
                HomeListDetailExpandedLayout(
                    reviews = reviews,
                    state = state,
                    onIntent = viewModel::processIntent,
                    modifier = Modifier.weight(1f)
                )
            } else {
                HomeListDetailSinglePaneLayout(
                    reviews = reviews,
                    state = state,
                    isMedium = isMedium,
                    onIntent = viewModel::processIntent,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun HomeBottomNavigationBar(
    selectedTab: HomeTab,
    savedCount: Int,
    isUkrainian: Boolean,
    onSelectTab: (HomeTab) -> Unit
) {
    NavigationBar(
        containerColor = FitPulseColors.SurfaceContainer,
        contentColor = FitPulseColors.TextPrimary
    ) {
        NavigationBarItem(
            selected = selectedTab == HomeTab.NETWORK,
            onClick = { onSelectTab(HomeTab.NETWORK) },
            icon = {
                Icon(
                    imageVector = FitPulseIcons.Cloud,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                Text(
                    text = if (isUkrainian) "Мережа (API)" else "Network (API)",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = FitPulseColors.OnPrimaryFixed,
                selectedTextColor = FitPulseColors.PrimaryContainer,
                indicatorColor = FitPulseColors.PrimaryContainer,
                unselectedIconColor = FitPulseColors.TextSecondary,
                unselectedTextColor = FitPulseColors.TextSecondary
            )
        )

        NavigationBarItem(
            selected = selectedTab == HomeTab.SAVED,
            onClick = { onSelectTab(HomeTab.SAVED) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == HomeTab.SAVED) {
                        FitPulseIcons.BookmarkFilled
                    } else {
                        FitPulseIcons.BookmarkOutline
                    },
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            },
            label = {
                val baseLabel = if (isUkrainian) "Збережені (SQL)" else "Saved (SQL)"
                Text(
                    text = if (savedCount > 0) "$baseLabel • $savedCount" else baseLabel,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = FitPulseColors.OnPrimaryFixed,
                selectedTextColor = FitPulseColors.PrimaryContainer,
                indicatorColor = FitPulseColors.PrimaryContainer,
                unselectedIconColor = FitPulseColors.TextSecondary,
                unselectedTextColor = FitPulseColors.TextSecondary
            )
        )
    }
}

@Composable
private fun HomeTopBar(
    isUkrainian: Boolean,
    showRefresh: Boolean,
    onRefreshClick: () -> Unit,
    onLanguageToggle: (Boolean) -> Unit,
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(FitPulseColors.SurfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(FitPulseColors.PrimaryContainer)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "FIT",
                color = FitPulseColors.PrimaryContainer,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
            Text(
                text = "PULSE",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showRefresh) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(FitPulseColors.SurfaceContainerHigh)
                        .clickable { onRefreshClick() }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isUkrainian) "Оновити" else "Refresh",
                        color = FitPulseColors.PrimaryContainer,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(FitPulseColors.SurfaceContainerLowest)
                    .padding(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isUkrainian) FitPulseColors.SurfaceContainerHigh else Color.Transparent)
                        .clickable { onLanguageToggle(true) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "UA",
                        color = if (isUkrainian) Color.White else FitPulseColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (!isUkrainian) FitPulseColors.SurfaceContainerHigh else Color.Transparent)
                        .clickable { onLanguageToggle(false) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "EN",
                        color = if (!isUkrainian) Color.White else FitPulseColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(FitPulseColors.SurfaceContainerHigh)
                    .clickable { onLogoutClick() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isUkrainian) "Вихід" else "Logout",
                    color = FitPulseColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun HomeListDetailExpandedLayout(
    reviews: LazyPagingItems<Review>,
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        when (state.selectedTab) {
            HomeTab.NETWORK -> {
                NetworkReviewListPane(
                    reviews = reviews,
                    selectedReviewId = state.selectedReview?.id,
                    savedReviewIds = state.savedReviewIds,
                    isUkrainian = state.isUkrainian,
                    onReviewClick = { onIntent(HomeIntent.SelectReview(it)) },
                    onToggleSave = { onIntent(HomeIntent.ToggleSaveReview(it)) },
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.42f)
                )
            }

            HomeTab.SAVED -> {
                SavedReviewListPane(
                    state = state,
                    selectedReviewId = state.selectedReview?.id,
                    onReviewClick = { onIntent(HomeIntent.SelectReview(it)) },
                    onToggleSave = { onIntent(HomeIntent.ToggleSaveReview(it)) },
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.42f)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(1.dp)
                .background(FitPulseColors.SurfaceContainerHighest.copy(alpha = 0.4f))
        )

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.58f)
        ) {
            val selected = state.selectedReview
            if (selected != null) {
                ReviewDetailPane(
                    review = selected,
                    isSaved = selected.id in state.savedReviewIds,
                    isUkrainian = state.isUkrainian,
                    showBackButton = false,
                    onBackClick = {},
                    onToggleSave = { onIntent(HomeIntent.ToggleSaveReview(selected)) }
                )
            } else {
                EmptyDetailPlaceholder(isUkrainian = state.isUkrainian)
            }
        }
    }
}

@Composable
private fun HomeListDetailSinglePaneLayout(
    reviews: LazyPagingItems<Review>,
    state: HomeState,
    isMedium: Boolean,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val selected = state.selectedReview
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val paneModifier = if (isMedium) {
            Modifier.widthIn(max = 620.dp).fillMaxSize()
        } else {
            Modifier.fillMaxSize()
        }

        if (selected != null) {
            ReviewDetailPane(
                review = selected,
                isSaved = selected.id in state.savedReviewIds,
                isUkrainian = state.isUkrainian,
                showBackButton = true,
                onBackClick = { onIntent(HomeIntent.ClearSelection) },
                onToggleSave = { onIntent(HomeIntent.ToggleSaveReview(selected)) },
                modifier = paneModifier
            )
        } else {
            when (state.selectedTab) {
                HomeTab.NETWORK -> {
                    NetworkReviewListPane(
                        reviews = reviews,
                        selectedReviewId = null,
                        savedReviewIds = state.savedReviewIds,
                        isUkrainian = state.isUkrainian,
                        onReviewClick = { onIntent(HomeIntent.SelectReview(it)) },
                        onToggleSave = { onIntent(HomeIntent.ToggleSaveReview(it)) },
                        modifier = paneModifier
                    )
                }

                HomeTab.SAVED -> {
                    SavedReviewListPane(
                        state = state,
                        selectedReviewId = null,
                        onReviewClick = { onIntent(HomeIntent.SelectReview(it)) },
                        onToggleSave = { onIntent(HomeIntent.ToggleSaveReview(it)) },
                        modifier = paneModifier
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkReviewListPane(
    reviews: LazyPagingItems<Review>,
    selectedReviewId: String?,
    savedReviewIds: Set<String>,
    isUkrainian: Boolean,
    onReviewClick: (Review) -> Unit,
    onToggleSave: (Review) -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshState = reviews.loadState.refresh

    Box(modifier = modifier.fillMaxSize()) {
        when (refreshState) {
            is LoadState.Loading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        color = FitPulseColors.PrimaryContainer,
                        strokeWidth = 3.dp
                    )
                    Text(
                        text = if (isUkrainian) "Завантаження відгуків..." else "Loading reviews...",
                        color = FitPulseColors.TextSecondary,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            is LoadState.Error -> {
                ErrorStateBlock(
                    message = refreshState.error.message
                        ?: if (isUkrainian) "Не вдалося завантажити відгуки" else "Failed to load reviews",
                    isUkrainian = isUkrainian,
                    onRetry = { reviews.retry() },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
            }

            is LoadState.NotLoading -> {
                if (reviews.itemCount == 0) {
                    EmptyListState(
                        isUkrainian = isUkrainian,
                        onRefresh = { reviews.refresh() },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "header_banner") {
                            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                                Text(
                                    text = if (isUkrainian) "ВІДГУКИ FITPULSE • HTTP API" else "FITPULSE REVIEWS • HTTP API",
                                    color = FitPulseColors.PrimaryContainer,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.2.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isUkrainian) {
                                        "Натисніть на закладку, щоб зберегти відгук локально в Room"
                                    } else {
                                        "Tap the bookmark icon to save a review locally in Room"
                                    },
                                    color = FitPulseColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        items(
                            count = reviews.itemCount,
                            key = reviews.itemKey { it.id }
                        ) { index ->
                            val review = reviews[index]
                            if (review != null) {
                                ReviewListItemCard(
                                    review = review,
                                    isUkrainian = isUkrainian,
                                    isSelected = review.id == selectedReviewId,
                                    isSaved = review.id in savedReviewIds,
                                    onClick = { onReviewClick(review) },
                                    onToggleSave = { onToggleSave(review) }
                                )
                            }
                        }

                        when (val appendState = reviews.loadState.append) {
                            is LoadState.Loading -> {
                                item(key = "append_loading") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            color = FitPulseColors.PrimaryContainer,
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    }
                                }
                            }

                            is LoadState.Error -> {
                                item(key = "append_error") {
                                    ErrorStateBlock(
                                        message = appendState.error.message
                                            ?: if (isUkrainian) "Помилка дозавантаження" else "Failed to load more",
                                        isUkrainian = isUkrainian,
                                        onRetry = { reviews.retry() },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            is LoadState.NotLoading -> {
                                if (appendState.endOfPaginationReached && reviews.itemCount > 0) {
                                    item(key = "append_end") {
                                        Text(
                                            text = if (isUkrainian) {
                                                "Усі відгуки завантажено (${reviews.itemCount})"
                                            } else {
                                                "All reviews loaded (${reviews.itemCount})"
                                            },
                                            color = FitPulseColors.TextTertiary,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedReviewListPane(
    state: HomeState,
    selectedReviewId: String?,
    onReviewClick: (Review) -> Unit,
    onToggleSave: (Review) -> Unit,
    modifier: Modifier = Modifier
) {
    val isUkrainian = state.isUkrainian
    Box(modifier = modifier.fillMaxSize()) {
        if (state.savedReviews.isEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FitPulseColors.SurfaceCard)
                    .border(
                        BorderStroke(1.dp, FitPulseColors.SurfaceContainerHighest.copy(alpha = 0.6f)),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = FitPulseIcons.BookmarkOutline,
                    contentDescription = null,
                    tint = FitPulseColors.PrimaryContainer,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = if (isUkrainian) "Немає збережених відгуків" else "No saved reviews yet",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isUkrainian) {
                        "Перейдіть на вкладку «Мережа» і натисніть іконку закладки на будь-якому відгуку, щоб зберегти його в SQLite (Room 3)."
                    } else {
                        "Go to the Network tab and tap the bookmark icon on any review to persist it in SQLite (Room 3)."
                    },
                    color = FitPulseColors.TextSecondary,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "saved_header") {
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        Text(
                            text = if (isUkrainian) "ЗБЕРЕЖЕНІ ВІДГУКИ • ROOM 3 SQL" else "SAVED REVIEWS • ROOM 3 SQL",
                            color = FitPulseColors.PrimaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isUkrainian) {
                                "Відгуків у БД: ${state.savedReviews.size} • Продуктів (1:N): ${state.savedProductGroups.size}"
                            } else {
                                "Reviews in DB: ${state.savedReviews.size} • Products (1:N): ${state.savedProductGroups.size}"
                            },
                            color = FitPulseColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                items(
                    items = state.savedReviews,
                    key = { it.review.id }
                ) { savedItem ->
                    ReviewListItemCard(
                        review = savedItem.review,
                        isUkrainian = isUkrainian,
                        isSelected = savedItem.review.id == selectedReviewId,
                        isSaved = true,
                        onClick = { onReviewClick(savedItem.review) },
                        onToggleSave = { onToggleSave(savedItem.review) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewListItemCard(
    review: Review,
    isUkrainian: Boolean,
    isSelected: Boolean,
    isSaved: Boolean,
    onClick: () -> Unit,
    onToggleSave: () -> Unit
) {
    val borderColor = if (isSelected) {
        FitPulseColors.PrimaryContainer
    } else {
        FitPulseColors.SurfaceContainerHighest.copy(alpha = 0.6f)
    }
    val cardBg = if (isSelected) {
        FitPulseColors.SurfaceContainerHigh
    } else {
        FitPulseColors.SurfaceCard
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cardBg)
            .border(BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = review.productName,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RatingBadge(rating = review.rating)

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) {
                            FitPulseIcons.BookmarkFilled
                        } else {
                            FitPulseIcons.BookmarkOutline
                        },
                        contentDescription = if (isSaved) {
                            if (isUkrainian) "Видалити зі збережених" else "Remove from saved"
                        } else {
                            if (isUkrainian) "Зберегти в БД" else "Save to DB"
                        },
                        tint = if (isSaved) FitPulseColors.PrimaryContainer else FitPulseColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (review.text.isNotBlank()) {
            Text(
                text = review.text,
                color = FitPulseColors.TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = review.authorName,
                color = FitPulseColors.SecondaryContainer,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )

            Text(
                text = if (isUkrainian) {
                    "Коментарів: ${review.commentsCount}"
                } else {
                    "Comments: ${review.commentsCount}"
                },
                color = FitPulseColors.TextTertiary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun RatingBadge(rating: Int) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(FitPulseColors.SurfaceContainerHighest)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = FitPulseIcons.Star,
            contentDescription = null,
            tint = FitPulseColors.PrimaryContainer,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = "$rating/5",
            color = FitPulseColors.PrimaryContainer,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun ReviewDetailPane(
    review: Review,
    isSaved: Boolean,
    isUkrainian: Boolean,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onToggleSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (showBackButton) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(FitPulseColors.SurfaceContainerHigh)
                    .clickable { onBackClick() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = FitPulseIcons.ArrowBack,
                    contentDescription = if (isUkrainian) "Назад" else "Back",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isUkrainian) "До списку" else "Back to list",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(FitPulseColors.SurfaceCard)
                .border(
                    BorderStroke(1.dp, FitPulseColors.SurfaceContainerHighest.copy(alpha = 0.6f)),
                    RoundedCornerShape(20.dp)
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRODUCT #${review.productId}",
                    color = FitPulseColors.SecondaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.8.sp
                )

                RatingBadge(rating = review.rating)
            }

            Text(
                text = review.productName,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 30.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(5) { starIndex ->
                    Icon(
                        imageVector = FitPulseIcons.Star,
                        contentDescription = null,
                        tint = if (starIndex < review.rating) {
                            FitPulseColors.PrimaryContainer
                        } else {
                            FitPulseColors.SurfaceContainerHighest
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = review.text.ifBlank {
                    if (isUkrainian) "Без текстового коментаря." else "No text comment provided."
                },
                color = FitPulseColors.TextPrimary,
                fontSize = 15.sp,
                lineHeight = 23.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                label = if (isUkrainian) "РЕЙТИНГ" else "RATING",
                value = "${review.rating} / 5",
                accent = FitPulseColors.PrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = if (isUkrainian) "КОМЕНТАРІ" else "COMMENTS",
                value = "${review.commentsCount}",
                accent = Color.White,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = if (isUkrainian) "ВЕРСІЯ" else "VERSION",
                value = "v${review.version}",
                accent = FitPulseColors.SecondaryContainer,
                modifier = Modifier.weight(1f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(FitPulseColors.SurfaceContainer)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailInfoRow(
                label = if (isUkrainian) "Автор" else "Author",
                value = review.authorName
            )
            DetailInfoRow(
                label = "ID",
                value = review.id,
                valueColor = FitPulseColors.TextSecondary
            )
            DetailInfoRow(
                label = if (isUkrainian) "ID продукту" else "Product ID",
                value = "#${review.productId}",
                valueColor = FitPulseColors.PrimaryContainer
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    if (isSaved) FitPulseColors.SurfaceContainerHigh else FitPulseColors.PrimaryContainer
                )
                .border(
                    BorderStroke(1.dp, if (isSaved) FitPulseColors.PrimaryContainer else Color.Transparent),
                    RoundedCornerShape(26.dp)
                )
                .clickable { onToggleSave() },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isSaved) FitPulseIcons.BookmarkFilled else FitPulseIcons.BookmarkOutline,
                    contentDescription = null,
                    tint = if (isSaved) FitPulseColors.PrimaryContainer else FitPulseColors.OnPrimaryFixed,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isSaved) {
                        if (isUkrainian) "Збережено в БД • Видалити" else "Saved in DB • Remove"
                    } else {
                        if (isUkrainian) "Зберегти в базу даних" else "Save to database"
                    },
                    color = if (isSaved) FitPulseColors.PrimaryContainer else FitPulseColors.OnPrimaryFixed,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(FitPulseColors.SurfaceContainer)
            .padding(vertical = 12.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = FitPulseColors.TextTertiary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = accent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String,
    valueColor: Color = FitPulseColors.TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = FitPulseColors.TextSecondary,
            fontSize = 13.sp,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            color = valueColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun EmptyDetailPlaceholder(
    isUkrainian: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(FitPulseColors.SurfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = FitPulseIcons.Star,
                contentDescription = null,
                tint = FitPulseColors.PrimaryContainer,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isUkrainian) "Деталі відгуку" else "Review details",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isUkrainian) {
                "Оберіть будь-який відгук зі списку ліворуч, щоб побачити повний текст, рейтинг та інформацію про автора."
            } else {
                "Select any review from the list on the left to inspect its full text, rating, and author details."
            },
            color = FitPulseColors.TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.widthIn(max = 360.dp)
        )
    }
}

@Composable
private fun EmptyListState(
    isUkrainian: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(FitPulseColors.SurfaceCard)
            .border(
                BorderStroke(1.dp, FitPulseColors.SurfaceContainerHighest.copy(alpha = 0.6f)),
                RoundedCornerShape(16.dp)
            )
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (isUkrainian) "Список відгуків порожній" else "No reviews yet",
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isUkrainian) {
                "Додайте відгуки через Reviews.WebApi (POST /api/reviews) і натисніть «Оновити»."
            } else {
                "Add reviews via Reviews.WebApi (POST /api/reviews) and tap Refresh."
            },
            color = FitPulseColors.TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(FitPulseColors.PrimaryContainer)
                .clickable { onRefresh() }
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = if (isUkrainian) "Оновити" else "Refresh",
                color = FitPulseColors.OnPrimaryFixed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ErrorStateBlock(
    message: String,
    isUkrainian: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(FitPulseColors.SurfaceCard)
            .border(
                BorderStroke(1.dp, FitPulseColors.Error.copy(alpha = 0.6f)),
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            color = FitPulseColors.Error,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(FitPulseColors.PrimaryContainer)
                .clickable { onRetry() }
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isUkrainian) "Повторити" else "Retry",
                color = FitPulseColors.OnPrimaryFixed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
