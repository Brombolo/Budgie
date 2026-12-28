package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.*
import com.example.ui.translations.TranslationProvider
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*


@Composable
@kotlin.OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
fun ReportsScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val categoryBreakdown by viewModel.categoryBreakdown.collectAsStateWithLifecycle()
    val timeRange by viewModel.selectedTimeRange.collectAsStateWithLifecycle()
    val dailyTrend by viewModel.last7DaysTrend.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // A. Selettore Periodo
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Week", "Month", "Year").forEach { r ->
                val text = when (r) {
                    "Week" -> "Settimana".t(language)
                    "Month" -> "Mese".t(language)
                    else -> "Anno".t(language)
                }
                Button(
                    onClick = { viewModel.setTimeRange(r) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timeRange == r) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (timeRange == r) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // B. Pie/Doughnut Chart Card (Canvas centered donut drawing)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Spesa per Categoria".t(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(16.dp))

                val totalSpent = categoryBreakdown.sumOf { it.spentAmount }

                Box(
                    modifier = Modifier.size(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 32.dp.toPx()
                        val diameter = size.width - strokeWidth
                        val rectSize = Size(diameter, diameter)
                        val offset = strokeWidth / 2f
                        val rectOffset = Offset(offset, offset)

                        if (totalSpent == 0.0) {
                            // Draw empty grey circle
                            drawArc(
                                color = Color.LightGray.copy(alpha = 0.4f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = rectOffset,
                                size = rectSize,
                                style = Stroke(width = strokeWidth)
                            )
                        } else {
                            var startAngle = -90f
                            val colors = listOf(
                                Color(0xFFFF8B8B), // Food - Red-pink
                                Color(0xFF8BA4FF), // Housing - Indigo
                                Color(0xFF76D6A0), // Fun - Green
                                Color(0xFFFCD664), // Transport - Yellow
                                Color(0xFF86CCED)  // Other - Blue
                            )

                            categoryBreakdown.forEachIndexed { index, item ->
                                val sweepAngle = ((item.spentAmount / totalSpent) * 360f).toFloat()
                                drawArc(
                                    color = colors[index % colors.size],
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    topLeft = rectOffset,
                                    size = rectSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                startAngle += sweepAngle
                            }
                        }
                    }

                    // Centered Text - Punto 9 (Responsive font)
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Totale".t(language), style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        ResponsiveText(
                            text = totalSpent.formatEuro(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(100.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Color Legend Row Wrap
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val colors = listOf(Color(0xFFFF8B8B), Color(0xFF8BA4FF), Color(0xFF76D6A0), Color(0xFFFCD664), Color(0xFF86CCED))
                    categoryBreakdown.forEachIndexed { index, item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(colors[index % colors.size])
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(item.category.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // D. Category Breakdown details list
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Dettaglio Spese".t(language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            categoryBreakdown.forEach { breakdown ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                              ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(breakdown.category.iconEmoji, fontSize = 18.sp)
                                }
                                Column {
                                    Text(breakdown.category.name, fontWeight = FontWeight.Bold)
                                    Text("${breakdown.transactionCount} " + "transazioni".t(language), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(breakdown.spentAmount.formatEuro(), fontWeight = FontWeight.Bold)
                                Text("${breakdown.percentage}%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        // Linear Progress Bar representing category spent percentage
                        LinearProgressIndicator(
                            progress = { breakdown.percentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }

        // C. Grafico Personalizzabile sull'Andamento delle Spese
        val startOfWeek by viewModel.startOfWeek.collectAsStateWithLifecycle()
        val finMonthDay by viewModel.financialMonthStartDay.collectAsStateWithLifecycle()
        val categories by viewModel.categories.collectAsStateWithLifecycle()
        val transactions by viewModel.transactions.collectAsStateWithLifecycle()

        val trendRangeType by viewModel.trendRangeType.collectAsStateWithLifecycle()
        val trendRangeCount by viewModel.trendRangeCount.collectAsStateWithLifecycle()
        val trendCategoryFilterId by viewModel.trendCategoryFilterId.collectAsStateWithLifecycle()

        val selectedCategoryFilter = categories.find { it.id == trendCategoryFilterId }
        var textVal by remember(trendRangeCount) { mutableStateOf(trendRangeCount.toString()) }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Andamento Spese Personalizzato".t(language),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                // 1. Selector for Period Count (Input with max 2 digits) & Period Type (Giorni, Settimane, Mesi)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = textVal,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }
                            if (digits.length <= 2) {
                                textVal = digits
                                val parsed = digits.toIntOrNull()
                                if (parsed != null && parsed > 0) {
                                    viewModel.setTrendRangeCount(parsed)
                                }
                            }
                        },
                        label = { Text("N. Periodi".t(language)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        maxLines = 1,
                        modifier = Modifier.width(90.dp)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        listOf("Days" to "Giorni", "Weeks" to "Settimane", "Months" to "Mesi").forEach { (typeCode, label) ->
                            val isSelected = trendRangeType == typeCode
                            ElevatedFilterChip(
                                selected = isSelected,
                                onClick = { viewModel.setTrendRangeType(typeCode) },
                                label = { Text(label.t(language), style = MaterialTheme.typography.bodySmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Filter by Category Dropdown Menu
                var expandedCategoryDropdown by remember { mutableStateOf(false) }
                val categoryLabel = selectedCategoryFilter?.let { "${it.iconEmoji} ${it.name}" } ?: "Totale".t(language)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Filtra per Categoria:".t(language),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { expandedCategoryDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = categoryLabel, style = MaterialTheme.typography.bodyMedium)
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Seleziona Categoria"
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = expandedCategoryDropdown,
                            onDismissRequest = { expandedCategoryDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Totale".t(language)) },
                                onClick = {
                                    viewModel.setTrendCategoryFilterId(null)
                                    expandedCategoryDropdown = false
                                }
                            )
                            categories.filter { it.parentCategoryId == null && it.type == "Expense" }.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text("${category.iconEmoji} ${category.name}") },
                                    onClick = {
                                        viewModel.setTrendCategoryFilterId(category.id)
                                        expandedCategoryDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Calculations
                val locale = when (language) {
                    "English" -> Locale.ENGLISH
                    "Español" -> Locale("es")
                    "Català" -> Locale("ca")
                    "Français" -> Locale.FRENCH
                    "Deutsch" -> Locale.GERMAN
                    else -> Locale.ITALIAN
                }
                val sdfDays = remember(locale) { SimpleDateFormat("dd/MM", locale) }
                val sdfMonths = remember(locale) { SimpleDateFormat("MMM", locale) }

                val matchesCategory = { transactionCategoryId: Int? ->
                    if (selectedCategoryFilter == null) {
                        true
                    } else {
                        transactionCategoryId == selectedCategoryFilter.id ||
                        categories.find { c -> c.id == transactionCategoryId }?.parentCategoryId == selectedCategoryFilter.id
                    }
                }

                val trendPoints = (0 until trendRangeCount).map { i ->
                    val cal = Calendar.getInstance()
                    val label = when (trendRangeType) {
                        "Days" -> {
                            cal.add(Calendar.DAY_OF_YEAR, -i)
                            val startOfDay = cal.apply {
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                            val endOfDay = cal.apply {
                                set(Calendar.HOUR_OF_DAY, 23)
                                set(Calendar.MINUTE, 59)
                                set(Calendar.SECOND, 59)
                                set(Calendar.MILLISECOND, 999)
                            }.timeInMillis
                            val l = sdfDays.format(cal.time)
                            val amt = transactions.filter {
                                it.type == "Expense" &&
                                it.timestamp in startOfDay..endOfDay &&
                                matchesCategory(it.categoryId)
                            }.sumOf { it.amount }
                            l to amt
                        }
                        "Weeks" -> {
                            cal.add(Calendar.WEEK_OF_YEAR, -i)
                            // Standardize start and end based on user start of week setting
                            val startOfWeekTime = viewModel.getWeeklyPeriodBounds(cal.timeInMillis, startOfWeek).first
                            val endOfWeekTime = viewModel.getWeeklyPeriodBounds(cal.timeInMillis, startOfWeek).second
                            val l = "Set".t(language) + " " + cal.get(Calendar.WEEK_OF_YEAR)
                            val amt = transactions.filter {
                                it.type == "Expense" &&
                                it.timestamp in startOfWeekTime..endOfWeekTime &&
                                matchesCategory(it.categoryId)
                            }.sumOf { it.amount }
                            l to amt
                        }
                        else -> { // Months
                            cal.add(Calendar.MONTH, -i)
                            val startOfMonthTime = viewModel.getMonthlyPeriodBounds(cal.timeInMillis, finMonthDay).first
                            val endOfMonthTime = viewModel.getMonthlyPeriodBounds(cal.timeInMillis, finMonthDay).second
                            val l = sdfMonths.format(cal.time)
                            val amt = transactions.filter {
                                it.type == "Expense" &&
                                it.timestamp in startOfMonthTime..endOfMonthTime &&
                                matchesCategory(it.categoryId)
                            }.sumOf { it.amount }
                            l to amt
                        }
                    }
                    label
                }.reversed()

                // Render horizontal scrollable bar chart
                val maxAmount = trendPoints.maxOfOrNull { it.second } ?: 1.0
                val maxVal = if (maxAmount == 0.0) 1.0 else maxAmount

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    if (trendPoints.all { it.second == 0.0 }) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Nessuna spesa nel periodo selezionato".t(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            trendPoints.forEach { point ->
                                val barHeightFactor = (point.second / maxVal).toFloat().coerceIn(0.02f, 1.0f)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom,
                                    modifier = Modifier
                                        .width(52.dp)
                                        .fillMaxHeight()
                                ) {
                                    // Price above bar
                                    if (point.second > 0.0) {
                                        Text(
                                            text = point.second.formatEuro(),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }

                                    // Bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight(barHeightFactor * 0.75f) // Scale slightly to fit the price label
                                            .width(22.dp)
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                            .background(
                                                if (point.second == maxAmount && point.second > 0.0) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = point.first,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (point.second == maxAmount && point.second > 0.0) MaterialTheme.colorScheme.primary else Color.Gray,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

// --- SCREEN 4: BUDGETS LIMITS SCREEN ---

