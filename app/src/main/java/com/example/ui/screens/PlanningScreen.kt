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
fun PlanningScreen(
    viewModel: WalletViewModel,
    modifier: Modifier = Modifier
) {
    val plannedTransactions by viewModel.plannedTransactions.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()

    var showAddPlannedDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero card summary or explanation
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pianificazione".t(language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Imposta transazioni future o ricorrenti. Budgie le registrerà automaticamente.".t(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Text(
                text = "Transazioni Pianificate".t(language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (plannedTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🦜", fontSize = 48.sp)
                        Text(
                            text = "Nessuna transazione pianificata.".t(language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(plannedTransactions) { planned ->
                        var expanded by remember { mutableStateOf(false) }
                        
                        val sourceAcc = accounts.find { it.id == planned.sourceAccountId }?.name ?: "Conto sconosciuto"
                        val destAcc = if (planned.type == "Transfer") {
                            accounts.find { it.id == planned.destinationAccountId }?.name ?: "Conto sconosciuto"
                        } else null
                        
                        val tempCategoryObj = categories.find { it.id == planned.categoryId }
                        val categoryObj = if (tempCategoryObj?.parentCategoryId != null) {
                            categories.find { it.id == tempCategoryObj.parentCategoryId }
                        } else {
                            tempCategoryObj
                        }
                        val categoryName = categoryObj?.name

                        val subCategoryObj = if (tempCategoryObj?.parentCategoryId != null) {
                            tempCategoryObj
                        } else {
                            categories.find { it.id == planned.subCategoryId }
                        }
                        val subCategoryName = if (subCategoryObj != null && subCategoryObj.id != categoryObj?.id) {
                            subCategoryObj.name
                        } else {
                            null
                        }
                        
                        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.ITALIAN)
                        val startDateStr = sdf.format(planned.startDate)
                        
                        val nextExecDate = if (planned.isRecurring) {
                            val nextTs = viewModel.calculateNextScheduledDate(
                                planned.startDate,
                                planned.lastExecutedDate,
                                planned.frequencyInterval ?: 1,
                                planned.frequencyUnit ?: "giorni"
                            )
                            sdf.format(nextTs)
                        } else {
                            if (planned.isActive) startDateStr else "Eseguito".t(language)
                        }

                        val emojiIcon = subCategoryObj?.iconEmoji
                            ?: categoryObj?.iconEmoji
                            ?: when (planned.type) {
                                "Income" -> "📈"
                                "Expense" -> "📉"
                                else -> "🔄"
                            }

                        val itemColor = when (planned.type) {
                            "Income" -> Color(0xFF2E7D32)
                            "Expense" -> Color(0xFFD32F2F)
                            else -> Color(0xFF1976D2)
                        }
                        val bgColor = itemColor.copy(alpha = 0.08f)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("planned_item_${planned.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (planned.isActive) {
                                    MaterialTheme.colorScheme.surface
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                }
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = itemColor.copy(alpha = 0.25f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically
                              ) {
                                // Left Accent Bar for visual type distinction (Income=Green, Expense=Red, Transfer=Blue)
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .fillMaxHeight()
                                        .background(itemColor)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    // Header Row (Always visible and clickable to expand/collapse)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { expanded = !expanded }
                                            .padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(bgColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = emojiIcon,
                                                    fontSize = 20.sp
                                                )
                                            }
                                            
                                            Column {
                                                Text(
                                                    text = if (planned.title.isNotBlank()) {
                                                        planned.title
                                                    } else {
                                                        when (planned.type) {
                                                            "Income" -> "Entrata".t(language)
                                                            "Expense" -> "Spesa".t(language)
                                                            else -> "Giroconto".t(language)
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                                )
                                                if (planned.isRecurring) {
                                                    Text(
                                                        text = "${"Ogni".t(language)} ${planned.frequencyInterval} ${planned.frequencyUnit.toString().t(language)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color.Gray
                                                    )
                                                } else {
                                                    Text(
                                                        text = "Programmato".t(language),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = planned.amount.formatEuro(),
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = when (planned.type) {
                                                    "Income" -> Color(0xFF006D43)
                                                    "Expense" -> Color(0xFFBA1A1A)
                                                    else -> MaterialTheme.colorScheme.primary
                                                }
                                            )
                                            
                                            if (expanded) {
                                                IconButton(
                                                    onClick = { viewModel.deletePlannedTransaction(planned) }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Elimina".t(language),
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                            
                                            Icon(
                                                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = if (expanded) "Collassa".t(language) else "Espandi".t(language),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            )
                                        }
                                    }

                                    // Expanded details section
                                    if (expanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                                        ) {
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
                                            Spacer(modifier = Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = "${"Conto sorgente:".t(language)} $sourceAcc",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                    if (destAcc != null) {
                                                        Text(
                                                            text = "${"Conto destinazione:".t(language)} $destAcc",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    if (categoryName != null) {
                                                        Column(
                                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                                            modifier = Modifier.padding(top = 4.dp)
                                                        ) {
                                                            // Category Badge
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(8.dp))
                                                                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    Text(categoryObj?.iconEmoji ?: "", fontSize = 12.sp)
                                                                    Text(
                                                                        text = categoryName,
                                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                                                    )
                                                                }
                                                            }

                                                            // Subcategory Badge if exists
                                                            if (subCategoryName != null) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                                    modifier = Modifier.padding(start = 8.dp)
                                                                ) {
                                                                    Text(
                                                                        text = "↳",
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                                                    )
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .clip(RoundedCornerShape(8.dp))
                                                                            .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f))
                                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                                    ) {
                                                                        Row(
                                                                            verticalAlignment = Alignment.CenterVertically,
                                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                        ) {
                                                                            Text(subCategoryObj?.iconEmoji ?: "", fontSize = 12.sp)
                                                                            Text(
                                                                                text = subCategoryName,
                                                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                Column(
                                                    horizontalAlignment = Alignment.End,
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Text(
                                                        text = "${"Data inizio:".t(language)} $startDateStr",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color.Gray
                                                    )
                                                    Text(
                                                        text = if (planned.isActive) {
                                                            "${"Prossimo:".t(language)} $nextExecDate"
                                                        } else {
                                                            "Eseguito/Inattivo".t(language)
                                                        },
                                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                        color = if (planned.isActive) MaterialTheme.colorScheme.primary else Color.Gray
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
        }

        // FAB to add new planned transaction
        FloatingActionButton(
            onClick = { showAddPlannedDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .testTag("add_planned_btn"),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Aggiungi Pianificazione".t(language))
        }
    }

    if (showAddPlannedDialog) {
        AddPlannedTransactionDialog(
            viewModel = viewModel,
            onDismiss = { showAddPlannedDialog = false }
        )
    }
}


