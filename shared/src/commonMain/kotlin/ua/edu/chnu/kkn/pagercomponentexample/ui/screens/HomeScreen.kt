package ua.edu.chnu.kkn.pagercomponentexample.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import kotlinx.coroutines.delay
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.Workout
import ua.edu.chnu.kkn.pagercomponentexample.domain.model.WorkoutCategory
import ua.edu.chnu.kkn.pagercomponentexample.theme.FitPulseColors
import ua.edu.chnu.kkn.pagercomponentexample.ui.FitPulseIcons
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeEffect
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeIntent
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeState
import ua.edu.chnu.kkn.pagercomponentexample.ui.home.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val workouts = viewModel.workoutsFlow.collectAsLazyPagingItems()
    var toastMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToAuth -> onNavigateToAuth()
                is HomeEffect.ShowToast -> toastMessage = effect.message
            }
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2500)
            toastMessage = null
        }
    }

    val windowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
    val widthClass = windowSizeClass.windowWidthSizeClass
    val isExpanded = widthClass == WindowWidthSizeClass.EXPANDED
    val isMedium = widthClass == WindowWidthSizeClass.MEDIUM

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(FitPulseColors.Background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeTopBar(
                isUkrainian = state.isUkrainian,
                onRefreshClick = { workouts.refresh() },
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
                    workouts = workouts,
                    state = state,
                    onIntent = viewModel::processIntent,
                    modifier = Modifier.weight(1f)
                )
            } else {
                HomeListDetailSinglePaneLayout(
                    workouts = workouts,
                    state = state,
                    isMedium = isMedium,
                    onIntent = viewModel::processIntent,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 68.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(FitPulseColors.SurfaceContainerHighest)
                    .border(
                        BorderStroke(1.dp, FitPulseColors.PrimaryContainer),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = toastMessage ?: "",
                    color = FitPulseColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    isUkrainian: Boolean,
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
    workouts: LazyPagingItems<Workout>,
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxSize()) {
        WorkoutListPane(
            workouts = workouts,
            selectedWorkoutId = state.selectedWorkout?.id,
            bookedWorkoutIds = state.bookedWorkoutIds,
            isUkrainian = state.isUkrainian,
            onWorkoutClick = { onIntent(HomeIntent.SelectWorkout(it)) },
            modifier = Modifier
                .fillMaxHeight()
                .weight(0.42f)
        )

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
            val selected = state.selectedWorkout
            if (selected != null) {
                WorkoutDetailPane(
                    workout = selected,
                    isUkrainian = state.isUkrainian,
                    isBooked = selected.id in state.bookedWorkoutIds,
                    showBackButton = false,
                    onBackClick = {},
                    onToggleBooking = { onIntent(HomeIntent.ToggleBooking(selected.id)) }
                )
            } else {
                EmptyDetailPlaceholder(isUkrainian = state.isUkrainian)
            }
        }
    }
}

@Composable
private fun HomeListDetailSinglePaneLayout(
    workouts: LazyPagingItems<Workout>,
    state: HomeState,
    isMedium: Boolean,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val selected = state.selectedWorkout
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
            WorkoutDetailPane(
                workout = selected,
                isUkrainian = state.isUkrainian,
                isBooked = selected.id in state.bookedWorkoutIds,
                showBackButton = true,
                onBackClick = { onIntent(HomeIntent.ClearSelection) },
                onToggleBooking = { onIntent(HomeIntent.ToggleBooking(selected.id)) },
                modifier = paneModifier
            )
        } else {
            WorkoutListPane(
                workouts = workouts,
                selectedWorkoutId = null,
                bookedWorkoutIds = state.bookedWorkoutIds,
                isUkrainian = state.isUkrainian,
                onWorkoutClick = { onIntent(HomeIntent.SelectWorkout(it)) },
                modifier = paneModifier
            )
        }
    }
}

@Composable
private fun WorkoutListPane(
    workouts: LazyPagingItems<Workout>,
    selectedWorkoutId: String?,
    bookedWorkoutIds: Set<String>,
    isUkrainian: Boolean,
    onWorkoutClick: (Workout) -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshState = workouts.loadState.refresh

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
                        text = if (isUkrainian) "Завантаження тренувань..." else "Loading workouts...",
                        color = FitPulseColors.TextSecondary,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            is LoadState.Error -> {
                ErrorStateBlock(
                    message = refreshState.error.message
                        ?: if (isUkrainian) "Не вдалося завантажити список" else "Failed to load workouts",
                    isUkrainian = isUkrainian,
                    onRetry = { workouts.retry() },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
            }

            is LoadState.NotLoading -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "header_banner") {
                        Column(modifier = Modifier.padding(bottom = 4.dp)) {
                            Text(
                                text = if (isUkrainian) "РОЗКЛАД ТРЕНУВАНЬ" else "WORKOUT SCHEDULE",
                                color = FitPulseColors.PrimaryContainer,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isUkrainian) {
                                    "Оберіть заняття для перегляду деталей"
                                } else {
                                    "Select a session to inspect details"
                                },
                                color = FitPulseColors.TextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    items(
                        count = workouts.itemCount,
                        key = workouts.itemKey { it.id }
                    ) { index ->
                        val workout = workouts[index]
                        if (workout != null) {
                            WorkoutListItemCard(
                                workout = workout,
                                isUkrainian = isUkrainian,
                                isSelected = workout.id == selectedWorkoutId,
                                isBooked = workout.id in bookedWorkoutIds,
                                onClick = { onWorkoutClick(workout) }
                            )
                        }
                    }

                    when (val appendState = workouts.loadState.append) {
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
                                    onRetry = { workouts.retry() },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        is LoadState.NotLoading -> {
                            if (appendState.endOfPaginationReached && workouts.itemCount > 0) {
                                item(key = "append_end") {
                                    Text(
                                        text = if (isUkrainian) {
                                            "Усі тренування завантажено (${workouts.itemCount})"
                                        } else {
                                            "All workouts loaded (${workouts.itemCount})"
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

@Composable
private fun WorkoutListItemCard(
    workout: Workout,
    isUkrainian: Boolean,
    isSelected: Boolean,
    isBooked: Boolean,
    onClick: () -> Unit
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(FitPulseColors.SurfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(workout.category),
                        contentDescription = null,
                        tint = FitPulseColors.PrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = if (isUkrainian) workout.category.labelUa.uppercase() else workout.category.labelEn.uppercase(),
                    color = FitPulseColors.SecondaryContainer,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.8.sp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isBooked) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(FitPulseColors.PrimaryContainer.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isUkrainian) "ЗАПИСАНО" else "BOOKED",
                            color = FitPulseColors.PrimaryContainer,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Text(
                    text = workout.startTime,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Text(
            text = if (isUkrainian) workout.titleUa else workout.titleEn,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = workout.trainerName,
                color = FitPulseColors.TextSecondary,
                fontSize = 12.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${workout.durationMinutes} ${if (isUkrainian) "хв" else "min"}",
                    color = FitPulseColors.TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${workout.calories} ${if (isUkrainian) "ккал" else "kcal"}",
                    color = FitPulseColors.PrimaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
private fun WorkoutDetailPane(
    workout: Workout,
    isUkrainian: Boolean,
    isBooked: Boolean,
    showBackButton: Boolean,
    onBackClick: () -> Unit,
    onToggleBooking: () -> Unit,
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
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(FitPulseColors.SurfaceContainerHigh)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = categoryIcon(workout.category),
                        contentDescription = null,
                        tint = FitPulseColors.PrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isUkrainian) workout.category.labelUa.uppercase() else workout.category.labelEn.uppercase(),
                        color = FitPulseColors.PrimaryContainer,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.8.sp
                    )
                }

                Text(
                    text = workout.hall,
                    color = FitPulseColors.SecondaryContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text(
                text = if (isUkrainian) workout.titleUa else workout.titleEn,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 30.sp
            )

            Text(
                text = if (isUkrainian) workout.descriptionUa else workout.descriptionEn,
                color = FitPulseColors.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricTile(
                label = if (isUkrainian) "ЧАС" else "TIME",
                value = workout.startTime,
                accent = Color.White,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = if (isUkrainian) "ТРИВАЛІСТЬ" else "DURATION",
                value = "${workout.durationMinutes} ${if (isUkrainian) "хв" else "min"}",
                accent = Color.White,
                modifier = Modifier.weight(1f)
            )
            MetricTile(
                label = if (isUkrainian) "КАЛОРІЇ" else "CALORIES",
                value = "${workout.calories} ${if (isUkrainian) "ккал" else "kcal"}",
                accent = FitPulseColors.PrimaryContainer,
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
                label = if (isUkrainian) "Тренер" else "Trainer",
                value = workout.trainerName
            )
            DetailInfoRow(
                label = if (isUkrainian) "Пульсова зона" else "Target BPM",
                value = workout.targetBpmZone,
                valueColor = FitPulseColors.PrimaryContainer
            )
            DetailInfoRow(
                label = if (isUkrainian) "Рівень складності" else "Difficulty",
                value = if (isUkrainian) workout.difficultyUa else workout.difficultyEn
            )
            DetailInfoRow(
                label = if (isUkrainian) "Вільні місця" else "Spots left",
                value = "${workout.spotsLeft} / ${workout.maxSpots}",
                valueColor = FitPulseColors.SecondaryContainer
            )
            DetailInfoRow(
                label = if (isUkrainian) "Інвентар" else "Equipment",
                value = if (isUkrainian) workout.equipmentUa else workout.equipmentEn
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(27.dp))
                .background(
                    if (isBooked) FitPulseColors.SurfaceContainerHigh else FitPulseColors.PrimaryContainer
                )
                .border(
                    BorderStroke(
                        1.dp,
                        if (isBooked) FitPulseColors.PrimaryContainer else Color.Transparent
                    ),
                    RoundedCornerShape(27.dp)
                )
                .clickable { onToggleBooking() },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isBooked) {
                    Icon(
                        imageVector = FitPulseIcons.Check,
                        contentDescription = null,
                        tint = FitPulseColors.PrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = if (isBooked) {
                        if (isUkrainian) "Записано • Скасувати" else "Booked • Cancel"
                    } else {
                        if (isUkrainian) "Записатися на тренування" else "Book this workout"
                    },
                    color = if (isBooked) FitPulseColors.PrimaryContainer else FitPulseColors.OnPrimaryFixed,
                    fontSize = 15.sp,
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
                imageVector = FitPulseIcons.Dumbbell,
                contentDescription = null,
                tint = FitPulseColors.PrimaryContainer,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isUkrainian) "Деталі тренування" else "Workout details",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isUkrainian) {
                "Оберіть будь-яке тренування зі списку ліворуч, щоб побачити опис, пульсову зону та записатися."
            } else {
                "Select any workout from the list on the left to inspect its telemetry zone, coach, and book a spot."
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

private fun categoryIcon(category: WorkoutCategory): ImageVector = when (category) {
    WorkoutCategory.HIIT -> FitPulseIcons.Bolt
    WorkoutCategory.STRENGTH -> FitPulseIcons.Dumbbell
    WorkoutCategory.CARDIO -> FitPulseIcons.Fire
    WorkoutCategory.SWIMMING -> FitPulseIcons.Pool
    WorkoutCategory.YOGA -> FitPulseIcons.Spa
    WorkoutCategory.CROSSFIT -> FitPulseIcons.Speedometer
    WorkoutCategory.RECOVERY -> FitPulseIcons.VitalSigns
}
