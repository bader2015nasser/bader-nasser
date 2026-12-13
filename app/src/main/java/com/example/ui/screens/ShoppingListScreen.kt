package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ShoppingItemEntity
import com.example.data.util.DateFilterPreset
import com.example.data.util.FormatUtils
import com.example.data.util.LocalAppStrings
import com.example.ui.HesabUiState
import com.example.ui.components.BmSoftBrandText
import com.example.ui.components.CompactDateSearchBar
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LedgerExportActionBar
import com.example.ui.components.SectionCard
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HesabTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShoppingListScreen(
    uiState: HesabUiState,
    searchExpanded: Boolean = false,
    onDismissSearch: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onDatePresetChange: (DateFilterPreset, String) -> Unit = { _, _ -> },
    onClearSearchAndDate: () -> Unit = {},
    onAddItem: (name: String, qty: String, estimatedPriceRaw: String) -> Unit,
    onToggleItem: (id: String, done: Boolean) -> Unit,
    onDeleteItem: (id: String) -> Unit,
    onTransferDoneToPurchase: () -> Unit,
    onClearDoneItems: () -> Unit,
    onShareShoppingList: () -> Unit,
    onPreviewReport: () -> Unit = {},
    onPrintReport: () -> Unit = {},
    onSharePdf: () -> Unit = {},
    onShareText: () -> Unit = {}
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    val cur = uiState.settings.currency
    var name by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }
    var estimatedPrice by remember { mutableStateOf("") }

    var pendingDeleteItem by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var showConfirmClearDone by remember { mutableStateOf(false) }
    var showSummaryMenu by remember { mutableStateOf(false) }

    val sq = uiState.screenSearchQuery.trim().lowercase()
    val preset = uiState.dateFilterPreset
    val specificIso = uiState.specificDateIso
    val allPendingItems = remember(uiState.shoppingList) { uiState.shoppingList.filter { !it.done } }
    val allPurchasedItems = remember(uiState.shoppingList) { uiState.shoppingList.filter { it.done } }
    val pendingItems = remember(allPendingItems, sq, preset, specificIso) {
        allPendingItems.filter { item ->
            val matchesQ = sq.isEmpty() || item.name.lowercase().contains(sq) || item.qty.lowercase().contains(sq)
            val matchesD = preset == DateFilterPreset.ALL ||
                FormatUtils.matchesDatePreset(item.createdAt.take(10), preset, specificIso)
            matchesQ && matchesD
        }
    }
    val purchasedItems = remember(allPurchasedItems, sq, preset, specificIso) {
        allPurchasedItems.filter { item ->
            val matchesQ = sq.isEmpty() || item.name.lowercase().contains(sq) || item.qty.lowercase().contains(sq)
            val matchesD = preset == DateFilterPreset.ALL ||
                FormatUtils.matchesDatePreset(item.createdAt.take(10), preset, specificIso)
            matchesQ && matchesD
        }
    }
    val doneCount = allPurchasedItems.size
    val pendingEstimate = remember(allPendingItems) {
        FormatUtils.roundMoney(allPendingItems.sumOf { it.estimatedPrice })
    }
    val totalEstimate = remember(uiState.shoppingList) {
        FormatUtils.roundMoney(uiState.shoppingList.sumOf { it.estimatedPrice })
    }
    val quickUnits = remember(str.lang.code) {
        listOf(str.unitKg, str.unitPiece, str.unitCarton, str.unitPack)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(hc.bg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "shopping_search_bar") {
            AnimatedVisibility(
                visible = searchExpanded,
                enter = expandVertically(animationSpec = spring()) + fadeIn(),
                exit = shrinkVertically(animationSpec = spring()) + fadeOut()
            ) {
                CompactDateSearchBar(
                    query = uiState.screenSearchQuery,
                    onQueryChange = onSearchQueryChange,
                    datePreset = uiState.dateFilterPreset,
                    specificDateIso = uiState.specificDateIso,
                    onPresetChange = onDatePresetChange,
                    onClearAll = onClearSearchAndDate,
                    placeholder = str.searchScreenHint,
                    testTagPrefix = "shopping",
                    onDismissSearch = onDismissSearch
                )
            }
        }
        item(key = "shopping_export_bar") {
            LedgerExportActionBar(
                onPreviewPdf = onPreviewReport,
                onPrint = onPrintReport,
                onSharePdf = onSharePdf,
                onShareText = onShareText,
                testTagPrefix = "shopping_export"
            )
        }
        item {
            SectionCard(
                title = str.shoppingListTitle,
                trailing = {
                    if (uiState.shoppingList.isNotEmpty()) {
                        StatusBadgePill(
                            text = "$doneCount / ${uiState.shoppingList.size}",
                            containerColor = hc.greenBadgeBg,
                            contentColor = hc.green,
                            borderColor = hc.greenBadgeBorder
                        )
                    }
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(str.itemNameRequired) },
                            placeholder = { Text(str.itemNamePlaceholder) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.2f)
                                .heightIn(min = 52.dp)
                                .testTag("list_item_name_input")
                        )
                        OutlinedTextField(
                            value = qty,
                            onValueChange = { qty = it },
                            label = { Text(str.qtyLabel) },
                            placeholder = { Text(str.qtyPlaceholder) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            modifier = Modifier
                                .weight(0.8f)
                                .heightIn(min = 52.dp)
                        )
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickUnits.forEach { unit ->
                            FilterChip(
                                selected = qty.contains(unit),
                                onClick = {
                                    val baseNum = qty.trim().takeWhile { it.isDigit() || it in '٠'..'٩' || it == '.' || it == ',' }
                                    qty = if (baseNum.isNotBlank()) "$baseNum $unit" else "1 $unit"
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = hc.gold,
                                    selectedLabelColor = hc.onGold,
                                    containerColor = hc.surfaceElevated,
                                    labelColor = hc.textSecondary
                                ),
                                label = { Text(unit) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = estimatedPrice,
                        onValueChange = { estimatedPrice = it.filter { ch -> ch != '-' && ch != '−' } },
                        label = { Text(str.estimatedPriceLabel) },
                        placeholder = { Text("0") },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("list_item_price_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    onAddItem(name, qty, estimatedPrice)
                                    name = ""
                                    qty = ""
                                    estimatedPrice = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = hc.gold,
                                contentColor = hc.onGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("add_list_item_button")
                        ) {
                            Text(str.addToListBtn, fontWeight = FontWeight.Bold)
                        }

                        if (uiState.shoppingList.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onShareShoppingList,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("share_shopping_list_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(str.shareListBtn, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Text(
                        text = str.shoppingListHint,
                        fontSize = 12.sp,
                        color = hc.textSecondary
                    )
                }
            }
        }

        if (uiState.shoppingList.isNotEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = hc.card,
                    border = BorderStroke(1.dp, hc.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${str.pendingSectionLabel}: ${allPendingItems.size} · ${str.purchasedSectionLabel}: $doneCount",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = hc.textPrimary
                                )
                                if (totalEstimate > 0.0) {
                                    Text(
                                        text = "${str.estimatedTotalLabel}: ${FormatUtils.money(pendingEstimate, cur)} / ${FormatUtils.money(totalEstimate, cur)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = hc.red,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            if (doneCount > 0) {
                                Box {
                                    IconButton(
                                        onClick = { showSummaryMenu = true },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Rounded.MoreVert, contentDescription = str.clearPurchased, tint = hc.textSecondary)
                                    }
                                    DropdownMenu(
                                        expanded = showSummaryMenu,
                                        onDismissRequest = { showSummaryMenu = false },
                                        containerColor = hc.card
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "${str.clearPurchased} ($doneCount)",
                                                    color = hc.red,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            },
                                            onClick = {
                                                showSummaryMenu = false
                                                showConfirmClearDone = true
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        if (doneCount > 0) {
                            Button(
                                onClick = onTransferDoneToPurchase,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = hc.gold,
                                    contentColor = hc.onGold
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Text(
                                    "${str.transferToPurchase} ($doneCount)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.shoppingList.isEmpty()) {
            item {
                SectionCard {
                    EmptyStateBox(
                        icon = Icons.Rounded.Checklist,
                        message = str.emptyListMsg
                    )
                }
            }
        } else {
            if (pendingItems.isEmpty() && purchasedItems.isEmpty() && sq.isNotEmpty()) {
                item(key = "shopping_empty_search") {
                    SectionCard {
                        EmptyStateBox(
                            icon = Icons.Rounded.Search,
                            message = str.noSearchResults
                        )
                    }
                }
            }
            if (pendingItems.isNotEmpty()) {
                item(key = "header_pending") {
                    Text(
                        text = "${str.pendingSectionLabel} (${pendingItems.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = hc.gold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                items(pendingItems, key = { it.id }) { item ->
                    ShoppingListItemRow(
                        item = item,
                        currency = cur,
                        onToggle = { onToggleItem(item.id, it) },
                        onRequestDelete = { pendingDeleteItem = item }
                    )
                }
            }

            if (purchasedItems.isNotEmpty()) {
                item(key = "header_purchased") {
                    Text(
                        text = "${str.purchasedSectionLabel} (${purchasedItems.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = hc.green,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                items(purchasedItems, key = { it.id }) { item ->
                    ShoppingListItemRow(
                        item = item,
                        currency = cur,
                        onToggle = { onToggleItem(item.id, it) },
                        onRequestDelete = { pendingDeleteItem = item }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                BmSoftBrandText(prefix = "${str.appName} · ", fontSize = 12.sp)
            }
        }
    }

    pendingDeleteItem?.let { target ->
        ConfirmDialog(
            title = str.deleteItemDesc,
            message = "${target.name}\n${str.deleteConfirmMsg}",
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onDeleteItem(target.id)
                pendingDeleteItem = null
            },
            onDismiss = { pendingDeleteItem = null }
        )
    }

    if (showConfirmClearDone) {
        ConfirmDialog(
            title = "${str.clearPurchased} ($doneCount)",
            message = str.deleteConfirmMsg,
            confirmText = str.delete,
            isDestructive = true,
            onConfirm = {
                onClearDoneItems()
                showConfirmClearDone = false
            },
            onDismiss = { showConfirmClearDone = false }
        )
    }
}

@Composable
private fun ShoppingListItemRow(
    item: ShoppingItemEntity,
    currency: String,
    onToggle: (Boolean) -> Unit,
    onRequestDelete: () -> Unit
) {
    val str = LocalAppStrings.current
    val hc = HesabTheme.colors
    SectionCard(
        borderColor = if (item.done) hc.greenBadgeBorder else hc.cardBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.done,
                onCheckedChange = onToggle,
                colors = CheckboxDefaults.colors(
                    checkedColor = hc.green,
                    checkmarkColor = Color.White,
                    uncheckedColor = hc.textSecondary
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.done) hc.textSecondary else hc.textPrimary
                )
                val details = buildString {
                    if (item.qty.isNotBlank()) append(item.qty)
                    if (item.estimatedPrice > 0.0) {
                        if (isNotEmpty()) append(" · ")
                        append("~${FormatUtils.money(item.estimatedPrice, currency)}")
                    }
                }
                if (details.isNotBlank()) {
                    Text(
                        text = details,
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = if (item.estimatedPrice > 0.0) hc.red else hc.textSecondary
                    )
                }
            }
            IconButton(
                onClick = onRequestDelete,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = str.deleteItemDesc,
                    tint = hc.red
                )
            }
        }
    }
}
