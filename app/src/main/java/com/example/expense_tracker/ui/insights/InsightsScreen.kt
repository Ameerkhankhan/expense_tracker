package com.example.expense_tracker.ui.insights

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expense_tracker.model.CategorySlice
import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.MonthPoint
import com.example.expense_tracker.ui.format
import com.example.expense_tracker.ui.theme.DarkChartColors
import com.example.expense_tracker.ui.theme.LightChartColors
import com.example.expense_tracker.ui.theme.LocalAppGradient

/**
 * Read-only analytics for the current month: a donut of spend-by-category with a
 * legend, plus a month-over-month trend bar chart. All charts are drawn with
 * Compose primitives, so the feature adds no third-party charting dependency.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    viewModel: InsightsViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dark = isSystemInDarkTheme()
    val palette = if (dark) DarkChartColors else LightChartColors
    // The dark scheme doesn't define onSurface, so default text falls back to a dim
    // grey on the dark gradient — force white in dark mode for legibility.
    val contentColor = if (dark) Color.White else MaterialTheme.colorScheme.onSurface

    Scaffold(
        modifier = Modifier.background(LocalAppGradient.current),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = contentColor,
                    navigationIconContentColor = contentColor,
                ),
                title = { Text("Insights", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        CompositionLocalProvider(LocalContentColor provides contentColor) {
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (!state.isLoading && state.categories.isEmpty() && state.trend.all { it.total == 0.0 }) {
                Text(
                    text = "No spending to analyse yet.\nAdd a few expenses to see your insights.",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                )
                return@Column
            }

            ChartCard(title = "${state.monthLabel} by category") {
                if (state.categories.isEmpty()) {
                    EmptyHint("Nothing spent this month yet.")
                } else {
                    CategoryDonut(
                        slices = state.categories,
                        total = state.monthTotal,
                        currency = state.currency,
                        colors = palette,
                    )
                    Spacer(Modifier.height(16.dp))
                    CategoryLegend(slices = state.categories, currency = state.currency, colors = palette)
                }
            }

            ChartCard(title = "Last ${state.trend.size} months") {
                TrendBars(points = state.trend, currency = state.currency)
            }
        }
        }
    }
}

// --- Building blocks -------------------------------------------------------

@Composable
private fun ChartCard(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
        tonalElevation = 2.dp,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(text, color = LocalContentColor.current.copy(alpha = 0.7f))
}

@Composable
private fun CategoryDonut(
    slices: List<CategorySlice>,
    total: Double,
    currency: Currency,
    colors: List<Color>,
) {
    val stroke = 36.dp
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        Canvas(modifier = Modifier.size(200.dp)) {
            val strokePx = stroke.toPx()
            val inset = strokePx / 2
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)
            var startAngle = -90f
            slices.forEachIndexed { index, slice ->
                val sweep = slice.fraction * 360f
                drawArc(
                    color = colors[index % colors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Butt),
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Total", style = MaterialTheme.typography.labelMedium)
            Text(
                currency.format(total),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun CategoryLegend(slices: List<CategorySlice>, currency: Currency, colors: List<Color>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        slices.forEachIndexed { index, slice ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(colors[index % colors.size]),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    slice.category,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.width(8.dp))
                Text("${(slice.fraction * 100).toInt()}%", color = LocalContentColor.current.copy(alpha = 0.7f))
                Spacer(Modifier.width(12.dp))
                Text(currency.format(slice.total), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun TrendBars(points: List<MonthPoint>, currency: Currency) {
    val maxTotal = points.maxOfOrNull { it.total } ?: 0.0
    val currentColor = MaterialTheme.colorScheme.primary
    // Dimmed-but-legible color for past months in both light and dark themes.
    val pastColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().height(160.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            points.forEach { point ->
                val fraction = if (maxTotal > 0) (point.total / maxTotal).toFloat() else 0f
                // Keep a sliver visible for non-zero months that round to nothing.
                val barFraction = if (point.total > 0) maxOf(fraction, 0.04f) else 0f
                val color = if (point.isCurrent) currentColor else pastColor
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(barFraction)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(color),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (point.isCurrent) FontWeight.Bold else FontWeight.Normal,
                )
            }
        }
    }
}

// --- Icon ------------------------------------------------------------------

/**
 * A small three-bar chart glyph, defined inline so the project doesn't need the
 * `material-icons-extended` artifact just for one icon. [Icon] tints it via
 * `LocalContentColor`, so the path fill below is only a placeholder.
 */
val BarChartIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BarChart",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 13f); lineTo(8f, 13f); lineTo(8f, 20f); lineTo(4f, 20f); close()
            moveTo(10f, 8f); lineTo(14f, 8f); lineTo(14f, 20f); lineTo(10f, 20f); close()
            moveTo(16f, 4f); lineTo(20f, 4f); lineTo(20f, 20f); lineTo(16f, 20f); close()
        }
    }.build()
}
