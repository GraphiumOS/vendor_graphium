package com.graphium.glauncher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val COLUMNS = 4
private const val ROWS = 5
private const val DOCK_SIZE = 4

@Composable
fun LauncherScreen(
    apps: List<AppEntry>,
    homePresses: Int,
    onLaunch: (AppEntry) -> Unit,
    onDetails: (AppEntry) -> Unit,
) {
    var drawerOpen by remember { mutableStateOf(false) }
    LaunchedEffect(homePresses) { drawerOpen = false }
    // Home has nothing to go back to, so back only ever closes the drawer.
    BackHandler { drawerOpen = false }

    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {
            var dragged = 0f
            detectVerticalDragGestures(
                onDragStart = { dragged = 0f },
                onDragEnd = { if (dragged < -80.dp.toPx()) drawerOpen = true },
            ) { _, amount -> dragged += amount }
        }
    ) {
        Home(apps, onLaunch, onDetails)
        AnimatedVisibility(
            visible = drawerOpen,
            enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it },
            exit = slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it },
        ) {
            Drawer(apps, onLaunch, onDetails)
        }
    }
}

@Composable
private fun Home(
    apps: List<AppEntry>,
    onLaunch: (AppEntry) -> Unit,
    onDetails: (AppEntry) -> Unit,
) {
    // Until a saved layout exists, the first apps fill the dock and the rest fill the pages.
    val dock = apps.take(DOCK_SIZE)
    val pages = remember(apps) { apps.drop(DOCK_SIZE).chunked(COLUMNS * ROWS) }
    val pager = rememberPagerState { pages.size }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        HorizontalPager(pager, Modifier.weight(1f)) { page ->
            Column(Modifier.fillMaxSize().padding(horizontal = 8.dp)) {
                val rows = pages[page].chunked(COLUMNS)
                repeat(ROWS) { row ->
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        repeat(COLUMNS) { column ->
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                rows.getOrNull(row)?.getOrNull(column)?.let {
                                    AppIcon(it, onLaunch, onDetails)
                                }
                            }
                        }
                    }
                }
            }
        }
        Row(
            Modifier.padding(12.dp)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(32.dp))
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            dock.forEach { AppIcon(it, onLaunch, onDetails, showLabel = false) }
        }
    }
}

@Composable
private fun Drawer(
    apps: List<AppEntry>,
    onLaunch: (AppEntry) -> Unit,
    onDetails: (AppEntry) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val shown = remember(apps, query) { apps.filter { it.label.contains(query.trim(), true) } }

    Column(
        Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .systemBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.search_apps)) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(COLUMNS),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(shown, key = { it.key }) { AppIcon(it, onLaunch, onDetails) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppIcon(
    app: AppEntry,
    onLaunch: (AppEntry) -> Unit,
    onDetails: (AppEntry) -> Unit,
    showLabel: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, spring(), label = "press")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
            Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onLongClick = { onDetails(app) },
                    onClick = { onLaunch(app) },
                ),
    ) {
        Image(app.icon, contentDescription = app.label, modifier = Modifier.size(56.dp))
        if (showLabel) {
            Text(
                text = app.label,
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, start = 2.dp, end = 2.dp),
            )
        }
    }
}
